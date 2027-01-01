package com.shirarabic.app;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.media.MediaMetadata;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;

import java.util.ArrayList;
import java.util.List;

/**
 * שירות רקע (foreground) + MediaSession:
 * מחזיק את מצב הניגון והתעתיק גם כשהמסך כבוי, מציג התראה עם בקרים,
 * ומקבל שליטת אוזניות ומסך נעילה. תזמון שינה עוצר הכול.
 */
public class PlayerService extends Service {
    static final String ACTION_PLAY = "com.shirarabic.app.PLAY";
    static final String ACTION_PAUSE = "com.shirarabic.app.PAUSE";
    static final String ACTION_NEXT = "com.shirarabic.app.NEXT_LINE";
    static final String ACTION_PREV = "com.shirarabic.app.PREV_LINE";
    static final String ACTION_STOP = "com.shirarabic.app.STOP";
    static final String ACTION_NEXT_SONG = "com.shirarabic.app.NEXT_SONG";
    static final String ACTION_PREV_SONG = "com.shirarabic.app.PREV_SONG";
    // 54.5: רענון תצוגה בלבד (שפת ממשק השתנתה): התראה/
    // מסך נעילה/ווידג'ט מתעדכנים מיד גם במושהה, בלי
    // לגעת בניגון ובלי לפתוח יוטיוב.
    static final String ACTION_REFRESH = "com.shirarabic.app.REFRESH";

    interface Listener {
        void onTick(double positionSec, int lineIndex, boolean playing);
    }

    static Listener listener;
    interface CommandListener {
        void onCommand(String action, double positionSec);
    }
    static CommandListener commandListener;
    static boolean desiredPlaying = false;
    static boolean engineAlive = false; // מנוע אמיתי מחובר מהמסך
    static Song currentSong;
    // שיר שנעצר במפורש (עצור/החלקת התראה): הווידג'ט חוזר
    // לסרק כן, אף שהשיר עדיין פתוח במסך הנגן/מיני־נגן.
    private static String stoppedSongId = "";
    static boolean widgetHasSong() {
        return currentSong != null
                && !currentSong.id.equals(stoppedSongId);
    }
    /** התראה חיה רק לשיר שלא נעצר במפורש: PAUSE מאוחר
        מהמסך לא מקים מחדש התראה אחרי "עצור"/החלקה. */
    private boolean notificationWanted() {
        return widgetHasSong();
    }
    static List<Net.Line> lines = new ArrayList<>();
    static double positionSec = 0;
    static boolean playing = false;
    static long sleepAtMs = 0;
    // 54.3 קצוות תור מהמסך: התראה/נעילה בלי פעולות מתות
    static volatile boolean hasPrevSong = true;
    static volatile boolean hasNextSong = true;
    static double syncOffsetSec = 0; // היסט כיול של השיר הנוכחי
    static float speedFactor = 1f; // מהירות ניגון
    static boolean externalClock = false; // זמן אמיתי מה־IFrame
    static int exactLineIdx = -1; // שורה שנלחצה במדויק
    static double exactLinePos = -1;
    static long exactLineAtMs = 0;

    private MediaSession session;
    private boolean sessionActive = false;
    private String lastNotificationKey = "";
    private final Handler handler = new Handler(Looper.getMainLooper());
    private long lastTickMs = 0;
    private long lastSkipNextMs = 0;
    private long lastSkipPrevMs = 0;
    private String lastPublishKey = "";
    private String lastMetadataKey = "";
    private String lastStateKey = "";
    private static java.util.List<Double> cachedTimes;
    private static java.util.List<Net.Line> cachedTimesFor;
    private static int cachedTimesSize = -1;
    private static boolean cachedTimed = false;
    private static double cachedFirstT = Double.NaN;
    private static double cachedLastT = Double.NaN;
    private static long cachedTimesHash = 0;
    private final Runnable ticker = new Runnable() {
        @Override public void run() {
            long now = android.os.SystemClock.elapsedRealtime();
            if (sleepAtMs > 0 && System.currentTimeMillis() >= sleepAtMs) {
                sleepAtMs = 0;
                // פג בהשהיה: הטיימר מולא, חידוש מאוחר לא יושהה מיד
                if (playing) {
                    pausePlayback();
                    notifyCommand(ACTION_PAUSE, positionSec);
                }
            }
            if (playing) {
                if (!Double.isFinite(positionSec) || positionSec < 0) {
                    positionSec = 0;
                }
                if (!externalClock && lastTickMs > 0) {
                    // 49.0: בלי חיתוך 2 שניות — handler מעוכב ברקע
                    // לא משאיר את התעתיק מפגר לצמיתות.
                    double delta = (now - lastTickMs) / 1000.0;
                    float sf = Float.isFinite(speedFactor)
                            ? Math.max(0.25f, Math.min(2f, speedFactor))
                            : 1f;
                    positionSec += delta * sf;
                }
                // שעון פנימי לא רץ מעבר לסוף לנצח (foreground תקוע
                // כשאין מסך שיטפל במעבר/עצירה בסוף שיר).
                if (!externalClock && currentSong != null
                        && currentSong.durationSec > 0
                        && positionSec >= currentSong.durationSec) {
                    positionSec = currentSong.durationSec;
                    publish();
                    if (listener == null && commandListener == null) {
                        pausePlayback();
                        notifyCommand(ACTION_PAUSE, positionSec);
                    }
                } else {
                    publish();
                }
            }
            lastTickMs = now;
            // שעון אחד: בהשהיה בלי שינוי לא מפרסמים ולא מעירים ממשק
            handler.postDelayed(this, playing ? 250 : 2000);
        }
    };

    static int lineIndexAt(double pos) {
        if (lines.isEmpty()) return -1;
        if (!Double.isFinite(pos) || pos < 0) pos = 0;
        // זמני שורות במטמון: לא מקצים רשימה בכל טיק רבע־שנייה.
        // טביעה על כל הזמנים תופסת גם שינוי זמן באמצע אותה
        // רשימה באותו גודל ועם אותם ראש/סוף.
        double firstT = lines.get(0).t;
        double lastT = lines.get(lines.size() - 1).t;
        long timesHash = lines.size();
        for (Net.Line line : lines) {
            timesHash = timesHash * 31
                    + Double.doubleToLongBits(line.t);
        }
        if (cachedTimesFor != lines || cachedTimesSize != lines.size()
                || cachedTimes == null
                || timesHash != cachedTimesHash
                || Double.compare(firstT, cachedFirstT) != 0
                || Double.compare(lastT, cachedLastT) != 0) {
            cachedTimes = new ArrayList<>(lines.size());
            cachedTimed = false;
            for (Net.Line line : lines) {
                cachedTimes.add(line.t);
                if (line.t >= 0) cachedTimed = true;
            }
            cachedTimesFor = lines;
            cachedTimesSize = lines.size();
            cachedFirstT = firstT;
            cachedLastT = lastT;
            cachedTimesHash = timesHash;
        }
        if (cachedTimed) {
            long age = exactLineAtMs > 0
                    ? android.os.SystemClock.elapsedRealtime()
                            - exactLineAtMs : 0;
            return Logic.exactLineIndexAt(cachedTimes, pos, syncOffsetSec,
                    exactLineIdx, exactLinePos, age);
        }
        // 54.3: בלי זמנים אין מעקב פרופורציונלי כוזב על שעה
        return -1;
    }

    static void setLines(List<Net.Line> newLines) {
        // עוגן לפי טקסט/זמן, לא אינדקס עיוור: חלוקת שורות חדשה
        // לא מקפיצה את ההדגשה לשורה אחרת.
        int keepIdx = exactLineIdx;
        String keepAr = keepIdx >= 0 && keepIdx < lines.size()
                ? lines.get(keepIdx).ar : "";
        double keepT = keepIdx >= 0 && keepIdx < lines.size()
                ? lines.get(keepIdx).t : exactLinePos;
        long keepAt = exactLineAtMs;
        lines = newLines == null ? new ArrayList<>() : newLines;
        cachedTimesFor = null; // זמנים ייבנו מחדש מהשורות החדשות
        cachedTimes = null;
        cachedTimesSize = -1;
        int mapped = keepIdx >= 0
                ? Logic.mapAnchorLine(lines, keepAr, keepT) : -1;
        if (mapped >= 0) {
            exactLineIdx = mapped;
            exactLinePos = positionSec;
            exactLineAtMs = keepAt;
        } else {
            clearExactLine();
        }
    }
    static void clearExactLine() {
        exactLineIdx = -1;
        exactLinePos = -1;
        exactLineAtMs = 0;
    }
    /** עוגן שורה בלי להזיז את שעון הניגון (הגעת מילים באמצע שורה). */
    static void anchorLine(int idx) {
        exactLineIdx = idx;
        exactLinePos = positionSec;
        exactLineAtMs = android.os.SystemClock.elapsedRealtime();
    }
    static void markExactLine(int idx, double pos) {
        exactLineIdx = idx;
        exactLinePos = pos;
        exactLineAtMs = android.os.SystemClock.elapsedRealtime();
        positionSec = pos;
    }

    /** 54.6: שם ערוץ ההתראה בשפת הממשק הנוכחית, גם
        בהגדרות המערכת/לחיצה ארוכה על ההתראה — לא עברית
        תקועה אחרי מעבר ל־EN/AR. יצירה חוזרת של אותו
        ערוץ מעדכנת שם בלבד, לא את בחירות המשתמש. */
    private void ensurePlaybackChannel() {
        if (Build.VERSION.SDK_INT < 26) return;
        NotificationManager nm =
                getSystemService(NotificationManager.class);
        if (nm != null) {
            nm.createNotificationChannel(new NotificationChannel(
                    "playback", tr("ניגון"),
                    NotificationManager.IMPORTANCE_LOW));
        }
    }

    @Override public void onCreate() {
        super.onCreate();
        ensurePlaybackChannel();
        session = new MediaSession(this, "shirarabic");
        session.setCallback(new MediaSession.Callback() {
            @Override public void onPlay() {
                if (currentSong == null) return;
                resumePlayback(); notifyCommand(ACTION_PLAY, positionSec);
            }
            @Override public void onPause() {
                // 54.8: בלי שיר חי (נעצר/אין שיר) פקודת
                // מסך־נעילה לא מקפיצה טוסט/מנוע בלי קשר
                if (!widgetHasSong()) return;
                pausePlayback(); notifyCommand(ACTION_PAUSE, positionSec);
            }
            @Override public void onStop() {
                if (!widgetHasSong()) return;
                stopPlayback(); notifyCommand(ACTION_STOP, 0);
            }
            @Override public void onSkipToNext() {
                if (!widgetHasSong()) return;
                long now = android.os.SystemClock.elapsedRealtime();
                if (Logic.isDoubleSkip(lastSkipNextMs, now)) {
                    lastSkipNextMs = 0;
                    notifyCommand(ACTION_NEXT_SONG, positionSec);
                } else {
                    lastSkipNextMs = now;
                    jumpLine(1); notifyCommand(ACTION_NEXT, positionSec);
                }
            }
            @Override public void onSkipToPrevious() {
                if (!widgetHasSong()) return;
                long now = android.os.SystemClock.elapsedRealtime();
                if (Logic.isDoubleSkip(lastSkipPrevMs, now)) {
                    lastSkipPrevMs = 0;
                    notifyCommand(ACTION_PREV_SONG, positionSec);
                } else {
                    lastSkipPrevMs = now;
                    jumpLine(-1); notifyCommand(ACTION_PREV, positionSec);
                }
            }
            @Override public boolean onMediaButtonEvent(
                    android.content.Intent intent) {
                android.view.KeyEvent ev = intent == null ? null
                        : (android.view.KeyEvent) intent.getParcelableExtra(
                                android.content.Intent.EXTRA_KEY_EVENT);
                if (ev != null && ev.getAction()
                        == android.view.KeyEvent.ACTION_DOWN
                        && Logic.longPressSkipDue(
                                ev.getRepeatCount())) {
                    // 54.6: לחיצה ארוכה על דילוג = שיר אחד,
                    // לא שיר אחרי שיר בכל חזרת מקש מוחזק
                    if (ev.getKeyCode()
                            == android.view.KeyEvent.KEYCODE_MEDIA_NEXT) {
                        notifyCommand(ACTION_NEXT_SONG, positionSec);
                        return true;
                    }
                    if (ev.getKeyCode()
                            == android.view.KeyEvent.KEYCODE_MEDIA_PREVIOUS) {
                        notifyCommand(ACTION_PREV_SONG, positionSec);
                        return true;
                    }
                }
                return super.onMediaButtonEvent(intent);
            }
            @Override public void onSeekTo(long pos) {
                if (!widgetHasSong()) return;
                double dur = currentSong != null
                        ? currentSong.durationSec : 0;
                positionSec = Math.max(0, pos / 1000.0);
                if (dur > 0) positionSec = Math.min(dur, positionSec);
                clearExactLine();
                notifyCommand(ACTION_NEXT, positionSec);
                publish();
            }
            @Override public void onFastForward() {
                if (!widgetHasSong()) return;
                positionSec = Logic.clampSeek(positionSec, 10,
                        currentSong != null ? currentSong.durationSec : 0);
                clearExactLine();
                notifyCommand(ACTION_NEXT, positionSec);
                publish();
            }
            @Override public void onRewind() {
                if (!widgetHasSong()) return;
                positionSec = Logic.clampSeek(positionSec, -10,
                        currentSong != null ? currentSong.durationSec : 0);
                clearExactLine();
                notifyCommand(ACTION_NEXT, positionSec);
                publish();
            }
        });
        // 54.8: לחיצה על כרטיס המדיה במסך נעילה/רכב פותחת
        // את הנגן עצמו (setSessionActivity חסר קודם), והמושב
        // פעיל רק כשיש שיר חי — בלי שיר אין כרטיס ריק
        // שמדליק משהו מהכיס.
        int piFlags = PendingIntent.FLAG_UPDATE_CURRENT
                | (Build.VERSION.SDK_INT >= 23
                        ? PendingIntent.FLAG_IMMUTABLE : 0);
        session.setSessionActivity(PendingIntent.getActivity(this, 8,
                new Intent(this, MainActivity.class)
                        .setAction("com.shirarabic.app.OPEN_PLAYER")
                        .putExtra("openTarget", "player")
                        .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP
                                | Intent.FLAG_ACTIVITY_CLEAR_TOP),
                piFlags));
        sessionActive = widgetHasSong();
        session.setActive(sessionActive);
        handler.post(ticker);
    }

    private void notifyCommand(String action, double pos) {
        CommandListener c = commandListener;
        if (c != null) c.onCommand(action, pos);
    }

    @Override public int onStartCommand(Intent intent, int flags, int startId) {
        if (Logic.shouldStopRestartedService(intent != null,
                engineAlive)) {
            playing = false;
            desiredPlaying = false;
            stopSelf();
            return START_NOT_STICKY;
        }
        String action = intent == null ? null : intent.getAction();
        boolean internal = intent != null
                && intent.getBooleanExtra("internal", false);
        // 54.6: כפתור "שורה הבאה/קודמת" מפורש בהתראה/
        // ווידג'ט/צף — שתי לחיצות מהירות הן שתי שורות,
        // לא קפיצה לשיר הבא בניגוד לתווית. המנוע עדיין
        // מקבל את הפקודה (לא internal).
        boolean explicitLine = intent != null
                && intent.getBooleanExtra("explicitLine", false);
        if (action != null && currentSong == null) {
            // 54.2: לחיצת ווידג'ט/התראה ישנה אחרי מות תהליך
            // לא מקימה התראה ריקה "שירים בערבית" עם כפתורים
            // מתים. עומדים בחובת foreground רגעית של
            // startForegroundService ומסירים מיד הכול.
            playing = false;
            desiredPlaying = false;
            try { startForegroundWithNotification(); }
            catch (Exception ignored) {}
            try { stopForeground(true); } catch (Exception ignored) {}
            NotificationManager nm0 =
                    getSystemService(NotificationManager.class);
            if (nm0 != null) nm0.cancel(7);
            WidgetProvider.saveState(this, "שירים בערבית",
                    "בחר שיר באפליקציה", false);
            stopSelf();
            return START_NOT_STICKY;
        }
        if (action != null) {
            try { startForegroundWithNotification(); }
            catch (Exception ignored) {}
        }
        // 54.8: כפתור שורה מפורש בקצה/בלי מילים דהוי עם
        // סיבה — לחיצה עליו לא מחזירה לתחילת השורה ולא
        // שולחת פקודה למנוע. וגם לא מחמשת את טיימר
        // הדילוג־הכפול: לחיצת ווידג'ט ואז אוזניות מהר
        // הן שורה ואז שורה, לא קפיצה לשיר הבא.
        boolean suppressCommand = false;
        if (ACTION_PLAY.equals(action)) resumePlayback();
        else if (ACTION_PAUSE.equals(action)) pausePlayback();
        else if (ACTION_NEXT.equals(action)) {
            long now = android.os.SystemClock.elapsedRealtime();
            if (explicitLine && I18n.explicitLineBlocked(
                    lineIndexAt(positionSec), lines.size(), 1)) {
                suppressCommand = true;
            } else if (Logic.doubleSkipApplies(internal, explicitLine)
                    && Logic.isDoubleSkip(lastSkipNextMs, now)) {
                lastSkipNextMs = 0;
                action = ACTION_NEXT_SONG;
            } else {
                if (Logic.doubleSkipApplies(internal, explicitLine)) {
                    lastSkipNextMs = now;
                }
                jumpLine(1);
            }
        } else if (ACTION_PREV.equals(action)) {
            long now = android.os.SystemClock.elapsedRealtime();
            if (explicitLine && I18n.explicitLineBlocked(
                    lineIndexAt(positionSec), lines.size(), -1)) {
                suppressCommand = true;
            } else if (Logic.doubleSkipApplies(internal, explicitLine)
                    && Logic.isDoubleSkip(lastSkipPrevMs, now)) {
                lastSkipPrevMs = 0;
                action = ACTION_PREV_SONG;
            } else {
                if (Logic.doubleSkipApplies(internal, explicitLine)) {
                    lastSkipPrevMs = now;
                }
                jumpLine(-1);
            }
        }
        else if (ACTION_REFRESH.equals(action)) {
            // שפה/תצוגה השתנו: בלי מפתחות ישנים שמשאירים
            // התראה בשפה הקודמת עד השורה הבאה
            lastPublishKey = "";
            lastNotificationKey = "";
            lastMetadataKey = "";
            lastStateKey = "";
            publish();
        }
        else if (ACTION_STOP.equals(action)) stopPlayback();
        else publish();
        if (!playing && !ACTION_STOP.equals(action)) {
            try {
                stopForeground(false);
                NotificationManager nm =
                        getSystemService(NotificationManager.class);
                if (nm != null && notificationWanted()) {
                    nm.notify(7, buildNotification());
                }
            } catch (Exception ignored) {}
        }
        if (!internal && action != null && !suppressCommand
                && !ACTION_REFRESH.equals(action)) {
            notifyCommand(action, positionSec);
        }
        return START_STICKY;
    }

    private void resumePlayback() {
        if (currentSong == null) return;
        stoppedSongId = ""; // ניגון מפורש מחזיר ווידג'ט חי
        if (!engineAlive && commandListener == null) {
            // אין מנוע: לא מריצים שעון/התראה כ"מנגן" בלי שמע
            playing = false;
            desiredPlaying = false;
            publish();
            try { stopForeground(false); } catch (Exception ignored) {}
            return;
        }
        playing = true;
        desiredPlaying = true;
        try { startForegroundWithNotification(); }
        catch (Exception ignored) {}
        publish();
    }

    private void pausePlayback() {
        playing = false;
        desiredPlaying = false;
        lastNotificationKey = "";
        publish();
        // ההתראה נשארת עם כפתור נגן, בלי להחזיק foreground בהשהיה
        try {
            stopForeground(false);
            NotificationManager nm = getSystemService(NotificationManager.class);
            if (nm != null && notificationWanted()) {
                nm.notify(7, buildNotification());
            }
        } catch (Exception ignored) {}
    }

    private void stopPlayback() {
        playing = false;
        desiredPlaying = false;
        positionSec = 0;
        sleepAtMs = 0;
        clearExactLine();
        lastNotificationKey = "";
        stoppedSongId = currentSong != null ? currentSong.id : "";
        WidgetProvider.saveState(this, "שירים בערבית",
                "בחר שיר באפליקציה", false);
        // 54.2: בהשהיה ההתראה היא רגילה (לא foreground),
        // ו־stopForeground לא מסיר אותה — נשארה התראה
        // מתה עם ▶ אחרי "עצור". מבטלים במפורש.
        NotificationManager nm =
                getSystemService(NotificationManager.class);
        if (nm != null) nm.cancel(7);
        // 54.8: עצירה מכבה גם את כרטיס המדיה במסך נעילה
        if (session != null) {
            sessionActive = false;
            session.setActive(false);
        }
        stopForeground(true);
        stopSelf();
    }

    private void jumpLine(int delta) {
        if (lines.isEmpty()) return;
        int idx = lineIndexAt(positionSec);
        // בפתיח מוזיקלי (idx=-1) "קודם" נשאר בפתיח, לא קופץ קדימה
        if (idx < 0 && delta < 0) return;
        int target = Math.max(0, Math.min(lines.size() - 1, idx + delta));
        // 50.3: אותו יעד כמו הקשה על שורה — אינטרפולציה בזנב
        // לא־מתוזמן וחיתוך לפני סוף השיר, לא פרופורציית אינדקס.
        java.util.List<Double> times = new java.util.ArrayList<>();
        for (Net.Line l : lines) times.add(l.t);
        double dur = currentSong != null && currentSong.durationSec > 0
                ? currentSong.durationSec : 240;
        markExactLine(target, Logic.nextLineTargetSec(times, idx,
                delta, dur, syncOffsetSec));
        publish();
    }

    private PendingIntent serviceIntent(String action, int code) {
        return serviceIntent(action, code, false);
    }
    private PendingIntent serviceIntent(String action, int code,
            boolean explicitLine) {
        Intent i = new Intent(this, PlayerService.class).setAction(action);
        if (explicitLine) i.putExtra("explicitLine", true);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT
                | (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0);
        return PendingIntent.getService(this, code, i, flags);
    }

    /** שורת תעתיק להתראה/ווידג'ט: אותה הגיית ג׳ וניקוד כמו בנגן. */
    private String lineDisplayText(int idx) {
        if (idx < 0 || idx >= lines.size()) return "";
        Net.Line ln = lines.get(idx);
        android.content.SharedPreferences prefs =
                getSharedPreferences("shirarabic", MODE_PRIVATE);
        int jeem = prefs.getInt("jeemMode", 0);
        boolean eg = jeem == 1 || (jeem == 0 && currentSong != null
                && Translit.isEgyptianJeemContext(currentSong.titleAr,
                        currentSong.channel));
        String shown = prefs.getBoolean("translitNikud", true)
                ? Translit.hebrewWithNikud(ln.he, ln.ar, eg)
                : (eg ? Translit.egyptianJeem(ln.he) : ln.he);
        // תרגול הסתרת־תעתיק ממוסך גם בהתראה/מסך נעילה
        return Logic.practiceMaskedLine(shown,
                prefs.getBoolean("hideTranslitPractice", false));
    }

    private String tr(String he) {
        String lang = getSharedPreferences("shirarabic",
                MODE_PRIVATE).getString("lang", "עברית");
        return I18n.tr(he, I18n.langOf(lang));
    }
    private Notification buildNotification() {
        ensurePlaybackChannel();
        String title = currentSong != null ? currentSong.titleHe
                : tr("שירים בערבית");
        int idx = lineIndexAt(positionSec);
        String text = lineDisplayText(idx);
        // 54.8: לחיצה על ההתראה פותחת את הנגן, לא את
        // המסך האחרון שהיה פתוח באפליקציה
        Intent open = new Intent(this, MainActivity.class)
                .setAction("com.shirarabic.app.OPEN_PLAYER")
                .putExtra("openTarget", "player")
                .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP
                        | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT
                | (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0);
        Notification.Builder b = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(this, "playback")
                : new Notification.Builder(this);
        String channelText = Logic.notificationChannelText(
                currentSong != null && currentSong.channel != null
                        ? currentSong.channel : "");
        // 54.5: שורה מושרת/ערוץ מתועתק לא עוברים תרגום
        // ממשק; רק נפילת־מצב ("מנגן"/"בחר שיר") מתורגמת.
        // 55.4: פתיח ארוך/בלי מילים אומר זאת בתוכן, והערוץ
        // עובר לתת־הכותרת — לא ערוץ לבדו שנראה כמו שורה.
        String introLabel = Logic.introLineLabel(
                currentSong != null, idx, lines.size(),
                lines.isEmpty() ? -1 : lines.get(0).t, positionSec);
        String rawContent = !introLabel.isEmpty() ? introLabel
                : Logic.notificationLineText(
                        text, channelText, playing,
                        currentSong != null);
        String contentText = !introLabel.isEmpty()
                || Logic.lineTextNeedsTranslation(
                        currentSong != null, text, channelText)
                ? tr(rawContent) : rawContent;
        // 54.7: מסך נעילה לא חושף שם שיר/שורה נגד בחירת
        // המשתמש; גרסה ציבורית כללית, בקרים נשארים.
        Notification.Builder pub = Build.VERSION.SDK_INT >= 26
                ? new Notification.Builder(this, "playback")
                : new Notification.Builder(this);
        Notification publicVersion = pub
                .setContentTitle(tr("שירים בערבית"))
                .setContentText(tr(playing ? "מנגן"
                        : desiredPlaying ? "טוען" : "מושהה"))
                .setSmallIcon(Logic.playPauseIsPause(playing,
                                desiredPlaying)
                        ? android.R.drawable.ic_media_pause
                        : android.R.drawable.ic_media_play)
                .setContentIntent(PendingIntent.getActivity(
                        this, 0, open, flags))
                .setOnlyAlertOnce(true)
                .setShowWhen(false)
                .build();
        b.setContentTitle(title)
                .setContentText(contentText)
                .setSmallIcon(Logic.playPauseIsPause(playing,
                                desiredPlaying)
                        ? android.R.drawable.ic_media_pause
                        : android.R.drawable.ic_media_play)
                .setContentIntent(PendingIntent.getActivity(this, 0, open, flags))
                // החלקת ההתראה = עצירה מלאה ונקייה, כמו
                // בנגנים מקצועיים; בלי פעולה שישית שנחתכת.
                .setDeleteIntent(serviceIntent(ACTION_STOP, 4))
                .setOngoing(playing)
                .setVisibility(Notification.VISIBILITY_PRIVATE)
                .setPublicVersion(publicVersion)
                // ערוץ בתת־כותרת רק כשהשורה עצמה בתוכן,
                // אחרת אותו טקסט מופיע פעמיים בהתראה.
                .setSubText((text != null && !text.trim().isEmpty())
                                || !introLabel.isEmpty()
                        ? channelText : "")
                .setColor(0xFFC9A227)
                .setOnlyAlertOnce(true)
                .setShowWhen(false);
        // 54.2: חמש פעולות לכל היותר ב־MediaStyle. קודם
        // היו שש ו"עצור" נחתך בשקט ולא היה נגיש בכלל.
        // סדר: שיר קודם, שורה קודמת, נגן/השהה, שורה הבאה,
        // שיר הבא; במכווץ: שיר קודם/נגן/שיר הבא.
        int curIdx = lineIndexAt(positionSec);
        boolean hasPrevLine = Logic.notificationHasPrevLine(
                curIdx, lines.size());
        // 54.5: גם בפתיח מוזיקלי (curIdx=-1) יש שורה הבאה
        boolean hasNextLine = Logic.notificationHasNextLine(
                curIdx, lines.size());
        int[] codes = Logic.notificationActions(hasPrevSong,
                hasPrevLine, hasNextLine, hasNextSong);
        for (int code : codes) {
            switch (code) {
                case 0:
                    b.addAction(android.R.drawable.ic_media_previous,
                            tr("שיר קודם"),
                            serviceIntent(ACTION_PREV_SONG, 6));
                    break;
                case 1:
                    b.addAction(android.R.drawable.ic_media_rew,
                            tr("שורה קודמת"),
                            serviceIntent(ACTION_PREV, 1, true));
                    break;
                case 2:
                    // 55.4: בטעינה "טוען" והקשה מבטלת אותה
                    b.addAction(Logic.playPauseIsPause(playing,
                                            desiredPlaying)
                                    ? android.R.drawable.ic_media_pause
                                    : android.R.drawable.ic_media_play,
                            tr(Logic.playPauseLabelHe(playing,
                                    desiredPlaying)),
                            serviceIntent(Logic.playPauseIsPause(
                                            playing, desiredPlaying)
                                    ? ACTION_PAUSE : ACTION_PLAY, 2));
                    break;
                case 3:
                    b.addAction(android.R.drawable.ic_media_ff,
                            tr("שורה הבאה"),
                            serviceIntent(ACTION_NEXT, 3, true));
                    break;
                default:
                    b.addAction(android.R.drawable.ic_media_next,
                            tr("שיר הבא"),
                            serviceIntent(ACTION_NEXT_SONG, 5));
                    break;
            }
        }
        return b.setStyle(new Notification.MediaStyle()
                        .setMediaSession(session.getSessionToken())
                        .setShowActionsInCompactView(
                                Logic.notificationCompactActions(codes)))
                .build();
    }

    private void startForegroundWithNotification() {
        Notification n = buildNotification();
        if (Build.VERSION.SDK_INT >= 29) {
            startForeground(7, n,
                    android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK);
        } else {
            startForeground(7, n);
        }
    }

    private void publish() {
        // 54.8: מושב מדיה פעיל רק עם שיר חי, גם כשהפרסום
        // עצמו מדולג כי שום דבר לא השתנה
        if (session != null && sessionActive != widgetHasSong()) {
            sessionActive = widgetHasSong();
            session.setActive(sessionActive);
        }
        int idxEarly = lineIndexAt(positionSec);
        android.content.SharedPreferences pp =
                getSharedPreferences("shirarabic", MODE_PRIVATE);
        String publishKey = Logic.publishKey(
                currentSong != null ? currentSong.id : "",
                currentSong != null ? currentSong.titleHe : "",
                currentSong != null ? currentSong.channel : "",
                idxEarly,
                idxEarly >= 0 && idxEarly < lines.size()
                        ? lineDisplayText(idxEarly) : "",
                playing, pp.getBoolean("translitNikud", true),
                pp.getInt("jeemMode", 0) != 0)
                + "|" + desiredPlaying + "|" + (long) (positionSec * 20)
                + "|" + hasPrevSong + "|" + hasNextSong
                + "|" + pp.getString("lang", "עברית");
        if (publishKey.equals(lastPublishKey) && !playing) return;
        lastPublishKey = publishKey;
        if (session != null) {
            long durMs = currentSong != null && currentSong.durationSec > 0
                    ? currentSong.durationSec * 1000 : -1;
            String metadataKey = (currentSong != null
                    ? currentSong.id + "|" + currentSong.titleHe + "|"
                            + currentSong.channel : "") + "|" + durMs
                    + "|" + pp.getString("lang", "עברית");
            if (!metadataKey.equals(lastMetadataKey)) {
                lastMetadataKey = metadataKey;
                session.setMetadata(new MediaMetadata.Builder()
                        .putString(MediaMetadata.METADATA_KEY_TITLE,
                                currentSong != null ? currentSong.titleHe
                                        : tr("שירים בערבית"))
                        // 54.2: גם במסך נעילה/רכב הערוץ מתועתק
                        // לעברית כמו בנגן, לא ערבית גולמית.
                        .putString(MediaMetadata.METADATA_KEY_ARTIST,
                                Logic.notificationChannelText(
                                        currentSong != null
                                                && currentSong.channel != null
                                                ? currentSong.channel : ""))
                        .putString(
                                MediaMetadata.METADATA_KEY_DISPLAY_SUBTITLE,
                                Logic.notificationChannelText(
                                        currentSong != null
                                                && currentSong.channel != null
                                                ? currentSong.channel : ""))
                        .putLong(MediaMetadata.METADATA_KEY_DURATION, durMs)
                        .build());
            }
            boolean hasPrevLine = Logic.notificationHasPrevLine(
                    idxEarly, lines.size());
            boolean hasNextLine = Logic.notificationHasNextLine(
                    idxEarly, lines.size());
            String stateKey = playing + "|" + desiredPlaying + "|"
                    + idxEarly + "|" + (long) positionSec + "|"
                    + speedFactor + "|" + (currentSong == null)
                    + "|" + hasPrevSong + "|" + hasNextSong
                    + "|" + hasPrevLine + "|" + hasNextLine;
            if (!stateKey.equals(lastStateKey)) {
                lastStateKey = stateKey;
                // 54.5: דילוג־שורה נשאר במסך נעילה גם בקצה תור
                int mask = Logic.mediaActionsMask(currentSong != null,
                        hasPrevSong, hasNextSong,
                        hasPrevLine, hasNextLine);
                long actions = 0;
                if ((mask & 1) != 0) actions |= PlaybackState.ACTION_PLAY;
                if ((mask & 2) != 0) actions |= PlaybackState.ACTION_PAUSE;
                if ((mask & 4) != 0) {
                    actions |= PlaybackState.ACTION_PLAY_PAUSE;
                }
                if ((mask & 8) != 0) actions |= PlaybackState.ACTION_STOP;
                if ((mask & 16) != 0) {
                    actions |= PlaybackState.ACTION_SKIP_TO_NEXT;
                }
                if ((mask & 32) != 0) {
                    actions |= PlaybackState.ACTION_SKIP_TO_PREVIOUS;
                }
                if ((mask & 64) != 0) {
                    actions |= PlaybackState.ACTION_SEEK_TO;
                }
                if ((mask & 128) != 0) {
                    actions |= PlaybackState.ACTION_FAST_FORWARD;
                }
                if ((mask & 256) != 0) {
                    actions |= PlaybackState.ACTION_REWIND;
                }
                session.setPlaybackState(new PlaybackState.Builder()
                        .setState(currentSong == null
                                        ? PlaybackState.STATE_STOPPED
                                        : playing
                                                ? PlaybackState.STATE_PLAYING
                                                : desiredPlaying
                                                        ? PlaybackState
                                                                .STATE_BUFFERING
                                                        : PlaybackState
                                                                .STATE_PAUSED,
                                (long) (positionSec * 1000),
                                playing ? speedFactor : 0f)
                        .setActions(actions)
                        .build());
            }
        }
        // התראה מתעדכנת רק כשמשהו השתנה (לא בכל טיק)
        int idx = lineIndexAt(positionSec);
        android.content.SharedPreferences prefs =
                getSharedPreferences("shirarabic", MODE_PRIVATE);
        String key = Logic.publishKey(
                currentSong != null ? currentSong.id : "",
                currentSong != null ? currentSong.titleHe : "",
                currentSong != null ? currentSong.channel : "",
                idx, idx >= 0 && idx < lines.size()
                        ? lineDisplayText(idx) : "",
                playing, prefs.getBoolean("translitNikud", true),
                prefs.getInt("jeemMode", 0) != 0)
                + "|" + hasPrevSong + "|" + hasNextSong
                + "|" + lineIndexAt(positionSec) + "|" + lines.size()
                // 55.4: מעבר לטעינה/ממנה מרענן התראה וווידג'ט
                + "|" + desiredPlaying
                + "|" + prefs.getString("lang", "עברית");
        if (!key.equals(lastNotificationKey)) {
            lastNotificationKey = key;
            if (widgetHasSong()) {
                String introLabel = Logic.introLineLabel(true, idx,
                        lines.size(),
                        lines.isEmpty() ? -1 : lines.get(0).t,
                        positionSec);
                WidgetProvider.saveState(this, currentSong.titleHe,
                        idx >= 0 && idx < lines.size()
                                ? lineDisplayText(idx)
                                : introLabel.isEmpty() ? "♪" : introLabel,
                        playing);
            } else {
                WidgetProvider.saveState(this, "שירים בערבית",
                        "בחר שיר באפליקציה", false);
            }
            try {
                if (playing) startForegroundWithNotification();
                else {
                    // בהשהיה לא מחזיקים foreground: התראה רגילה נשארת
                    stopForeground(false);
                    NotificationManager nm =
                            getSystemService(NotificationManager.class);
                    if (nm != null && notificationWanted()) {
                        nm.notify(7, buildNotification());
                    } else if (nm != null) {
                        nm.cancel(7);
                    }
                }
            } catch (Exception ignored) {}
        }
        Listener l = listener;
        if (l != null) l.onTick(positionSec, idx, playing);
    }

    @Override public void onDestroy() {
        handler.removeCallbacks(ticker);
        if (!playing) {
            // שירות שנסגר בהשהיה לא משאיר ווידג'ט "מנגן"
            // של שיר שכבר אין לו מנוע.
            try {
                WidgetProvider.saveState(this, "שירים בערבית",
                        "בחר שיר באפליקציה", false);
            } catch (Exception ignored) {}
        }
        if (session != null) { session.setActive(false); session.release(); }
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent intent) { return null; }
}
