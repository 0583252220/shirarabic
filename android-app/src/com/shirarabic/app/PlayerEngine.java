package com.shirarabic.app;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.view.View;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

/**
 * שכבת נגן מופרדת וברורה.
 *
 * מגבלת יוטיוב: אין דרך מותרת לנגן שמע מיוטיוב בנגן נייטיב ישיר,
 * להסתיר את הווידאו, או לנגן ברקע/מסך כבוי מחוץ לאפליקציית יוטיוב
 * (זה שירות Premium). לכן לא עוקפים ולא מורידים זרמים.
 *
 * הדרכים המותרות שמיושמות כאן:
 * 1. מצב כשר (ברירת מחדל, שמע בלבד בלי תמונות): פתיחת השיר באפליקציית
 *    יוטיוב הרשמית, ובמקביל שירות רקע + MediaSession באפליקציה שלנו
 *    שמנהלים את תזמון התעתיק, ההתראה ושליטת האוזניות/מסך הנעילה.
 * 2. מצב וידאו (אחרי סיסמה): נגן יוטיוב הרשמי המוטמע (youtube-nocookie
 *    embed) בתוך מסך הנגן בלבד. שאר האפליקציה נייטיב לגמרי, בלי WebView.
 */
interface PlayerEngine {
    interface Listener {
        void onPosition(double sec, double durationSec, int state);
        default void onError(int code) {}
        default void onSwipe(int dir) {}
    }
    default void setListener(Listener listener) {}
    default void setQuality(int quality) {}
    default void setSpeed(float speed) {}
    /** מתחיל ניגון של שיר. מחזיר View להצגה במסך הנגן, או null אם אין. */
    View play(Activity activity, Song song);
    default View play(Activity activity, Song song, double startSec) {
        return play(activity, song);
    }
    void pause();
    void resume();
    void stop();
    default void seek(double sec) {}
    boolean isVideoSurface();
    default View view() { return null; }
}

/** מצב כשר: ניגון באפליקציית יוטיוב הרשמית, בלי שום תמונה אצלנו. */
final class OfficialAppEngine implements PlayerEngine {
    private double startSec = 0;
    private volatile Listener listener;
    @Override public void setListener(Listener listener) {
        this.listener = listener;
    }
    @Override public View play(Activity activity, Song song, double at) {
        startSec = Double.isFinite(at) ? Math.max(0, at) : 0;
        return play(activity, song);
    }
    @Override public View play(Activity activity, Song song) {
        if (song == null) {
            if (listener != null) listener.onError(Logic.PLAYER_OPEN_FAILED);
            return null;
        }
        if (!Logic.validVideoId(song.id)) {
            if (listener != null) listener.onError(Logic.PLAYER_OPEN_FAILED);
            return null;
        }
        Uri uri = Uri.parse("https://www.youtube.com/watch?v=" + song.id
                + (startSec > 1 ? "&t=" + (long) startSec + "s" : ""));
        // זמן פתיחה הוא חד־פעמי: שיר הבא בלי זמן מפורש לא ייפתח
        // מהשנייה של השיר הקודם.
        startSec = 0;
        Intent intent = new Intent(Intent.ACTION_VIEW, uri);
        intent.setPackage("com.google.android.youtube");
        try {
            activity.startActivity(intent);
        } catch (Exception e) {
            // אין אפליקציית יוטיוב: פתיחה בדפדפן
            try { activity.startActivity(new Intent(Intent.ACTION_VIEW, uri)); }
            catch (Exception ignored) {
                // לא בולעים כישלון: המסך מראה שגיאה, השעון לא רץ בשקט
                if (listener != null) {
                    listener.onError(Logic.PLAYER_OPEN_FAILED);
                }
            }
        }
        return null;
    }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void stop() {}
    @Override public void seek(double sec) {
        startSec = Double.isFinite(sec) ? Math.max(0, sec) : 0;
    }
    @Override public boolean isVideoSurface() { return false; }
}

/** מצב וידאו: נגן יוטיוב הרשמי המוטמע, רק אחרי פתיחה בסיסמה. */
final class EmbedEngine implements PlayerEngine {
    private WebView web;
    // הגשר נקרא מחוט JS והפקודות מחוט הממשק: volatile כדי שדור/
    // מזהה/כוונה לא ייקראו ישנים מהמטמון של החוט השני.
    private volatile Listener listener;
    private int quality = 1;
    private volatile float speed = 1f;
    private volatile boolean desiredPlaying = true;
    private volatile String loadedId = "";
    private String lastId = ""; // לניסיון חוזר אחרי שגיאה/timeout
    private volatile int generation = 0;
    private volatile double pendingSeek = -1;
    private volatile String pendingSeekId = "";
    private volatile int pendingSeekGen = -1;
    private volatile boolean playerReady = false;
    private volatile int readyGen = -1;
    private int watchdogGen = -1;
    private int watchdogToken = 0; // רק החימוש האחרון רשאי לדווח
    private volatile int errorReportedGen = -1;
    private volatile long lastSeekOrLoadMs = 0;
    private volatile double lastPositionSec = 0;
    private volatile boolean swallowSeekPause = false;

    @Override public void setListener(Listener listener) {
        this.listener = listener;
    }
    @Override public void setQuality(int quality) {
        this.quality = quality;
        js("if(window.shirQuality)shirQuality('"
                + Logic.embedPlaybackQuality(quality) + "');");
    }
    @Override public void setSpeed(float speed) {
        // ערך פגום (NaN/אפס/ענק) לא נשלח ל־JS ולא שובר ניגון
        this.speed = Float.isFinite(speed)
                ? Math.max(0.25f, Math.min(2f, speed)) : 1f;
        js("if(window.shirSpeed)shirSpeed(" + this.speed + ");");
    }
    /** גשר IFrame API: זמן ומצב אמיתיים מהנגן הרשמי. */
    public final class Bridge {
        @android.webkit.JavascriptInterface
        public void onState(final double sec, final double dur,
                final int state, final String id, final int gen) {
            // דיווח של שיר/דור קודם לא דורס את השיר החדש
            if (id == null || !id.equals(loadedId) || gen != generation) {
                return;
            }
            if (Double.isFinite(sec) && sec >= 0) lastPositionSec = sec;
            // ready רק כשהנגן באמת מנגן/מושהה; דיווח טוען/בתור
            // לא מנטרל את ה-watchdog ולא משאיר "מנגן" שקט.
            if (state == 1 || state == 2) {
                if (!playerReady) {
                    // מהירות/איכות שנבחרו בזמן טעינה לא אובדות:
                    // מוחלות ברגע שהנגן באמת מוכן.
                    js("if(window.shirSpeed)shirSpeed(" + speed + ");");
                    js("if(window.shirQuality)shirQuality('"
                            + Logic.embedPlaybackQuality(quality)
                            + "');");
                }
                playerReady = true;
                readyGen = gen;
            }
            // כוונת המשתמש לא נדרסת מדיווח נגן: state==1 רגעי אחרי
            // seek במושהה לא הופך את השיר למנגן מעצמו. רק פקודת
            // משתמש מפורשת (resume/pause/play) משנה desiredPlaying,
            // והשהיה ידנית מאומתת בפקדי יוטיוב אחרי חלון ה־seek.
            long sinceSeek = System.currentTimeMillis() - lastSeekOrLoadMs;
            if (state == 2) {
                // בולעים את כל דיווחי ה-paused בחלון ה-seek (דיווח
                // כל 250ms); השהיה ידנית אחרי החלון מכבה כוונה.
                if (!(swallowSeekPause && sinceSeek <= 2500)) {
                    desiredPlaying = false;
                }
            }
            if (state == 1) swallowSeekPause = false;
            // seek ממתין לפי דור+מזהה, מוחל רק ב־playing/cued של אותו שיר
            if (pendingSeek >= 0 && (state == 1 || state == 2 || state == 5)
                    && pendingSeekId.equals(loadedId)
                    && pendingSeekGen == generation) {
                double at = pendingSeek; pendingSeek = -1;
                lastSeekOrLoadMs = System.currentTimeMillis();
                js("if(window.shirSeek){shirSeek(" + at
                        + "," + desiredPlaying + ");}");
                if (!desiredPlaying) pause();
            }
            // כוונת המשתמש היא מקור האמת: מושהה לא מתחיל מעצמו
            if (!desiredPlaying && state == 1) {
                js("if(window.shirPause)shirPause();");
            }
            Listener l = listener;
            if (l != null) l.onPosition(sec, dur, state);
        }
        @android.webkit.JavascriptInterface
        public void onError(final int code, final String id,
                final int gen) {
            if (id == null || !id.equals(loadedId) || gen != generation) {
                return;
            }
            if (errorReportedGen == gen) return;
            errorReportedGen = gen;
            playerReady = false;
            loadedId = "";
            pendingSeek = -1;
            Listener l = listener;
            if (l != null) l.onError(code);
        }
    }

    @Override public View play(Activity activity, Song song) {
        return play(activity, song, 0);
    }
    @Override public View play(Activity activity, Song song, double startSec) {
        if (song == null || !Logic.validVideoId(song.id)) {
            // מזהה פסול: השיר הקודם לא ממשיך מתחת למסך חדש
            desiredPlaying = false;
            loadedId = "";
            lastId = "";
            playerReady = false;
            pendingSeek = -1;
            js("if(window.shirPause)shirPause();");
            if (listener != null) listener.onError(Logic.PLAYER_OPEN_FAILED);
            return web;
        }
        if (web == null) {
            web = new WebView(activity);
            WebSettings s = web.getSettings();
            s.setJavaScriptEnabled(true);
            s.setDomStorageEnabled(true);
            s.setMediaPlaybackRequiresUserGesture(false);
            web.addJavascriptInterface(new Bridge(), "ShirBridge");
            web.setWebViewClient(new WebViewClient() {
                @Override public boolean shouldOverrideUrlLoading(
                        WebView view, android.webkit.WebResourceRequest req) {
                    String url = req == null || req.getUrl() == null
                            ? "" : req.getUrl().toString();
                    // לא פותחים דף YouTube בתוך האפליקציה: נשארים בנגן הנקי
                    return !Logic.isAllowedEmbedUrl(url, loadedId);
                }
                @Override public boolean shouldOverrideUrlLoading(
                        WebView view, String url) {
                    return !Logic.isAllowedEmbedUrl(url, loadedId);
                }
            });
            web.setWebChromeClient(new WebChromeClient());
            web.setContentDescription("נגן וידאו רשמי");
            // 49.0: TalkBack לא נכנס לפקדי YouTube באנגלית בנוסף
            // לפקדים העצמיים; המשטח מתואר בנגן.
            web.setImportantForAccessibility(
                    android.view.View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
            // מגע WebView מוגדר: צופה בלבד, לא בולע פקדי יוטיוב;
            // החלקה אופקית ברורה מדווחת, גלילה אנכית לא עושה כלום.
            final float[] down = new float[2];
            final long[] downAt = new long[1];
            web.setOnTouchListener((v, e) -> {
                float density = v.getResources().getDisplayMetrics().density;
                if (e.getAction() == android.view.MotionEvent.ACTION_DOWN) {
                    down[0] = e.getX(); down[1] = e.getY();
                    downAt[0] = System.currentTimeMillis();
                } else if (e.getAction()
                        == android.view.MotionEvent.ACTION_UP) {
                    int g = Logic.surfaceGesture(
                            (e.getX() - down[0]) / density,
                            (e.getY() - down[1]) / density,
                            System.currentTimeMillis() - downAt[0]);
                    if ((g == 2 || g == 3) && listener != null) {
                        listener.onSwipe(g);
                    }
                }
                return false;
            });
        }
        desiredPlaying = true;
        lastSeekOrLoadMs = System.currentTimeMillis();
        lastId = song.id;
        if (!Double.isFinite(startSec)) startSec = 0;
        // אותו שיר אחרי timeout של ready: הנגן לא חי, seek/resume
        // לא יחיו אותו — טוענים מחדש בדור חדש.
        if (loadedId.equals(song.id) && !playerReady
                && errorReportedGen == generation) {
            generation++;
            errorReportedGen = -1;
            armReadyWatchdog(generation);
            loadHtml(song.id, startSec);
            return web;
        }
        // אותו שיר: לא מעלים דור, אחרת דיווחי JS נזרקים והמיקום קופא
        if (loadedId.equals(song.id) && web != null) {
            seek(startSec);
            resume();
            return web;
        }
        final int gen = ++generation;
        armReadyWatchdog(gen);
        if (pendingSeek >= 0 && !pendingSeekId.equals(song.id)) {
            pendingSeek = -1; // seek של שיר קודם לא קופץ לשיר חדש
        }
        if (!loadedId.isEmpty() && !loadedId.equals(song.id)) {
            // אותו נגן רשמי, שיר חדש מיד בלי לבנות WebView מחדש.
            // אם דף ה־API עוד לא נטען, נטען HTML חדש באותו WebView.
            final String id = song.id;
            final double at = Math.max(0, startSec);
            // שיר חדש באותו WebView: לא ready עד דיווח ראשון שלו,
            // אחרת seek לשורה נשלחת לנגן שעוד טוען ואובדת.
            playerReady = false;
            // 49.4: בלי pause מקדים בתור UI — הוא עלול לנחות
            // אחרי ה־load ולעצור את השיר החדש. loadVideoById
            // ממילא מחליף; ה־load עצמו עובר באותו תור.
            try {
                final WebView target = web;
                target.post(() -> target.evaluateJavascript("window.shirLoad?shirLoad('"
                        + id + "'," + at + "," + desiredPlaying
                        + "," + gen + "):false",
                        value -> {
                    if (gen != generation) return;
                    if (!"true".equals(value)) loadHtml(id, at);
                    else loadedId = id;
                }));
                loadedId = id;
                return web;
            } catch (Exception ignored) {}
        }
        if (loadedId.equals(song.id)) {
            seek(startSec);
            resume();
            return web;
        }
        loadHtml(song.id, startSec);
        return web;
    }

    /** אם ה־IFrame לא דיווח ready (חסום/אין רשת/הטמעה אסורה),
     *  לא נשארים עם "מנגן" שקט: שגיאה עם חלופות במסך הנגן. */
    private void armReadyWatchdog(final int gen) {
        if (web == null) return;
        // 49.0: חידוש אחרי השהיה בטעינה חמוש מחדש — לא נתקעים
        // ב"…" לנצח כי ה-watchdog כבר נרשם פעם אחת לדור.
        watchdogGen = gen;
        // חימוש חוזר (השהיה בטעינה ואז חידוש) מבטל את הקודם:
        // בלי זה הישן יורה מיד אחרי החידוש ומדווח timeout כוזב.
        final int token = ++watchdogToken;
        web.postDelayed(() -> {
            if (token == watchdogToken && gen == generation
                    && readyGen != gen
                    && desiredPlaying && listener != null
                    && errorReportedGen != gen) {
                errorReportedGen = gen;
                listener.onError(Logic.PLAYER_READY_TIMEOUT);
            }
        }, Logic.PLAYER_READY_TIMEOUT_MS);
    }

    private void loadHtml(String id, double startSec) {
        String html = Logic.iframePlayerHtml(id, startSec, quality,
                desiredPlaying, generation);
        if (html.isEmpty() || web == null) return;
        playerReady = false;
        loadedId = id;
        web.loadDataWithBaseURL("https://www.youtube-nocookie.com", html,
                "text/html", "UTF-8", null);
        if (speed != 1f) web.postDelayed(() -> setSpeed(speed), 1200);
    }
    private void js(String code) {
        if (web == null) return;
        // גשר JS נקרא מחוט אחר: כל פקודה עוברת לחוט הממשק
        final WebView target = web;
        target.post(() -> {
            try { target.evaluateJavascript(code, null); }
            catch (Exception ignored) {}
        });
    }
    @Override public void seek(double sec) {
        double at = Double.isFinite(sec) ? Math.max(0, sec) : 0;
        lastPositionSec = at;
        lastSeekOrLoadMs = System.currentTimeMillis();
        swallowSeekPause = desiredPlaying;
        if (playerReady) {
            pendingSeek = -1;
            js("if(window.shirSeek){shirSeek(" + at
                    + "," + desiredPlaying + ");}");
        } else {
            pendingSeek = at;
            pendingSeekId = loadedId;
            pendingSeekGen = generation;
        }
    }
    @Override public void pause() {
        desiredPlaying = false;
        js("if(window.shirPause)shirPause();");
    }
    @Override public void resume() {
        desiredPlaying = true;
        // אחרי שגיאת נגן loadedId נוקה: ▶ מפורש טוען את אותו שיר
        // מחדש במקום לשלוח PLAY לנגן מת ולהיתקע בלי watchdog.
        if (loadedId.isEmpty() && !lastId.isEmpty() && web != null
                && errorReportedGen == generation) {
            generation++;
            errorReportedGen = -1;
            armReadyWatchdog(generation);
            loadHtml(lastId, pendingSeek >= 0
                    ? pendingSeek : lastPositionSec);
            pendingSeek = -1;
            return;
        }
        if (!playerReady) armReadyWatchdog(generation);
        js("if(window.shirPlay)shirPlay();");
    }
    @Override public void stop() {
        generation++;
        watchdogGen = -1;
        watchdogToken++; // watchdog ממתין לא יורה אחרי עצירה
        errorReportedGen = -1;
        lastId = "";
        lastPositionSec = 0;
        listener = null;
        desiredPlaying = false;
        pendingSeek = -1;
        playerReady = false;
        if (web != null) {
            try { web.stopLoading(); } catch (Exception ignored) {}
            try {
                web.loadUrl("about:blank");
                if (web.getParent() instanceof android.view.ViewGroup) {
                    ((android.view.ViewGroup) web.getParent()).removeView(web);
                }
                web.destroy();
            } catch (Exception ignored) {}
            web = null;
            loadedId = "";
        }
    }
    @Override public boolean isVideoSurface() { return true; }
    @Override public View view() { return web; }
}
