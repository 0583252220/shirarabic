package com.shirarabic.app;

import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.provider.Settings;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

/**
 * חלון תעתיק צף מעל אפליקציות אחרות (בהרשאת המשתמש בלבד):
 * במצב כשר השמע ביוטיוב הרשמית והתעתיק צף כאן, בלי שום תמונה.
 * גרירה להזזה, לחיצה ארוכה לסגירה.
 */
public class FloatingService extends Service {
    static volatile boolean running = false;
    private WindowManager wm;
    private LinearLayout box;
    private TextView lineText;
    private TextView nextLineText;
    private TextView titleText;
    private TextView hintText;
    private Button closeBtn;
    private Button prevLineBtn;
    private Button playBtn;
    private Button nextLineBtn;
    private boolean lineButtonsVisible = true;
    private WindowManager.LayoutParams lp;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private Store cachedStore;
    private GradientDrawable floatBg;
    private boolean lastHighContrast;
    private int lastFontPercent = -1;
    private String lastLineKey = "";
    private String lastLineText = "♪";
    private String lastNextKey = "";
    private String lastNextText = "";
    private String lastLang = "";
    private final Runnable updater = new Runnable() {
        @Override public void run() {
            if (!canDraw(FloatingService.this)
                    || !PlayerService.widgetHasSong()) {
                // הרשאה בוטלה או השיר נעצר: לא נשארים יתומים
                stopSelf();
                return;
            }
            String langNow = I18n.langOf(getSharedPreferences(
                    "shirarabic", MODE_PRIVATE)
                    .getString("lang", "עברית"));
            if (!langNow.equals(lastLang)) applyLanguage();
            // ניגודיות/גופן שהשתנו בהגדרות כשהחלון פתוח
            // חלים מיד, כמו שפה — לא נשארים ישנים עד סיבוב
            // או סגירה ופתיחה מחדש מעל יוטיוב הרשמית.
            if (cachedStore == null) {
                cachedStore = new Store(FloatingService.this);
            }
            if (cachedStore.highContrast() != lastHighContrast
                    || cachedStore.fontScalePercent()
                            != lastFontPercent) {
                lastHighContrast = cachedStore.highContrast();
                lastFontPercent = cachedStore.fontScalePercent();
                if (floatBg != null) {
                    floatBg.setColor(lastHighContrast
                            ? 0xFF000000 : 0xFF14332A);
                }
                float sysFont = getResources()
                        .getConfiguration().fontScale;
                float fs = lastFontPercent / 100f
                        * (sysFont > 0
                                ? Math.min(sysFont, 1.5f) / sysFont
                                : 1f);
                if (lineText != null) lineText.setTextSize(
                        Logic.floatingFontSp(20, fs, 16));
                if (nextLineText != null) nextLineText.setTextSize(
                        Logic.floatingFontSp(14, fs, 12));
                if (titleText != null) titleText.setTextSize(
                        Logic.floatingFontSp(13, fs, 12));
                if (hintText != null) hintText.setTextSize(
                        Logic.floatingFontSp(12, fs, 12));
                if (lineText != null) lineText.setMaxLines(
                        Logic.floatingLineMaxLines(
                                Math.round(getResources()
                                        .getDisplayMetrics()
                                        .heightPixels
                                        / getResources()
                                                .getDisplayMetrics()
                                                .density),
                                floatingFontPercent()));
                if (prevLineBtn != null) prevLineBtn.setTextSize(
                        Logic.floatingFontSp(15, fs, 14));
                if (playBtn != null) playBtn.setTextSize(
                        Logic.floatingFontSp(15, fs, 14));
                if (nextLineBtn != null) nextLineBtn.setTextSize(
                        Logic.floatingFontSp(15, fs, 14));
                if (closeBtn != null) closeBtn.setTextSize(
                        Logic.floatingFontSp(15, fs, 14));
            }
            if (lineText != null) {
                int idx = PlayerService.lineIndexAt(PlayerService.positionSec);
                String t = "♪";
                if (idx >= 0 && idx < PlayerService.lines.size()) {
                    Net.Line ln = PlayerService.lines.get(idx);
                    if (cachedStore == null) {
                        cachedStore = new Store(FloatingService.this);
                    }
                    // ניקוד מחושב רק כשהשורה/ההגדרות השתנו, לא
                    // בכל רבע־שנייה על אותה שורה.
                    String key = (PlayerService.currentSong == null
                            ? "" : PlayerService.currentSong.id)
                            + "|" + idx + "|" + ln.ar + "|" + ln.he
                            + "|" + cachedStore.jeemMode()
                            + "|" + cachedStore.translitNikud();
                    if (!key.equals(lastLineKey)) {
                        lastLineKey = key;
                        // אותה הגייה כמו בנגן: ג'ים מצרי לפי ההגדרה/השיר
                        boolean eg = cachedStore.jeemMode() == 1
                                || (cachedStore.jeemMode() == 0
                                && PlayerService.currentSong != null
                                && Translit.isEgyptianJeemContext(
                                        PlayerService.currentSong.titleAr,
                                        PlayerService.currentSong.channel));
                        lastLineText = cachedStore.translitNikud()
                                ? Translit.hebrewWithNikud(ln.he, ln.ar, eg)
                                : (eg ? Translit.egyptianJeem(ln.he)
                                        : ln.he);
                    }
                    // תרגול הסתרת־תעתיק ממוסך גם בחלון
                    // הצף בכשר, מעל יוטיוב הרשמית
                    t = Logic.practiceMaskedLine(lastLineText,
                            cachedStore != null && cachedStore
                                    .hideTranslitPractice());
                } else {
                    lastLineKey = "";
                    // 55.4: פתיח ארוך/בלי מילים אומר זאת גם
                    // בצף בכשר, לא ♪ סתמי מעל יוטיוב הרשמית
                    String introLabel = Logic.introLineLabel(true,
                            idx, PlayerService.lines.size(),
                            PlayerService.lines.isEmpty() ? -1
                                    : PlayerService.lines.get(0).t,
                            PlayerService.positionSec);
                    if (!introLabel.isEmpty()) t = tr(introLabel);
                }
                if (!t.contentEquals(lineText.getText())) {
                    lineText.setText(t);
                }
                if (nextLineText != null) {
                    // 55.4: שורה הבאה קטנה מתחת לנוכחית —
                    // שרים קדימה בכשר בלי לחזור לאפליקציה;
                    // במסך נמוך יורדת ולא מכסה את שמתחת.
                    int nextIdx = Logic.captionNextIndex(idx,
                            PlayerService.lines.size());
                    String next = "";
                    if (nextIdx >= 0) {
                        Net.Line nln = PlayerService.lines.get(nextIdx);
                        if (cachedStore == null) {
                            cachedStore = new Store(
                                    FloatingService.this);
                        }
                        String nkey = (PlayerService.currentSong == null
                                ? "" : PlayerService.currentSong.id)
                                + "|" + nextIdx + "|" + nln.ar
                                + "|" + nln.he + "|"
                                + cachedStore.jeemMode() + "|"
                                + cachedStore.translitNikud();
                        if (!nkey.equals(lastNextKey)) {
                            lastNextKey = nkey;
                            boolean eg = cachedStore.jeemMode() == 1
                                    || (cachedStore.jeemMode() == 0
                                    && PlayerService.currentSong != null
                                    && Translit.isEgyptianJeemContext(
                                            PlayerService.currentSong
                                                    .titleAr,
                                            PlayerService.currentSong
                                                    .channel));
                            lastNextText = cachedStore.translitNikud()
                                    ? Translit.hebrewWithNikud(
                                            nln.he, nln.ar, eg)
                                    : (eg ? Translit.egyptianJeem(nln.he)
                                            : nln.he);
                        }
                        // גם השורה הבאה לא מדליפה את התשובה
                        next = Logic.practiceMaskedLine(
                                lastNextText,
                                cachedStore != null && cachedStore
                                        .hideTranslitPractice());
                    } else {
                        lastNextKey = "";
                        lastNextText = "";
                    }
                    if (!next.contentEquals(nextLineText.getText())) {
                        nextLineText.setText(next);
                    }
                    float dens = getResources().getDisplayMetrics()
                            .density;
                    int hDp = Math.round(getResources()
                            .getDisplayMetrics().heightPixels / dens);
                    nextLineText.setVisibility(
                            Logic.floatingNextLineVisible(hDp,
                                    !next.isEmpty(),
                                    floatingFontPercent())
                                    ? View.VISIBLE : View.GONE);
                }
                if (titleText != null) {
                    String title = PlayerService.currentSong != null
                            ? PlayerService.currentSong.titleHe
                            : tr("שירים בערבית");
                    if (!title.contentEquals(titleText.getText())) {
                        titleText.setText(title);
                    }
                }
                refreshLineButtons(idx);
            }
            // 55.7: החלון גדל כלפי מטה כששורה מתארכת/שורה־באה
            // מופיעה/גופן גדל — מהדקים לתחתית המסך אחרי פריסה,
            // אחרת בדיוק התעתיק נחתך מתחת לקצה מעל יוטיוב.
            if (box != null && lp != null && wm != null) {
                box.post(() -> {
                    if (box == null || lp == null || wm == null) return;
                    int sh = getResources().getDisplayMetrics()
                            .heightPixels;
                    int y = Logic.floatingClampY(lp.y, sh,
                            box.getHeight());
                    if (y != lp.y) {
                        lp.y = y;
                        try { wm.updateViewLayout(box, lp); }
                        catch (Exception ignored) {}
                    }
                });
            }
            // רבע־שנייה כמו בנגן: שורה לא מאחרת; במושהה חצי שנייה
            // כדי שקפיצת שורה תיראה מיד גם בלי ניגון.
            handler.postDelayed(this,
                    PlayerService.playing ? 250 : 500);
        }
    };

    private String tr(String he) {
        String lang = getSharedPreferences("shirarabic",
                MODE_PRIVATE).getString("lang", "עברית");
        return I18n.tr(he, I18n.langOf(lang));
    }
    /** 54.6: שורה קודמת/הבאה מהחלון הצף עצמו — בכשר
        מעל יוטיוב הרשמית לא צריך לחזור לאפליקציה כדי
        לקפוץ שורה. כפתור מפורש: לחיצה כפולה מהירה היא
        שתי שורות, לא שיר הבא. קצוות דהויים־קריאים עם
        הסיבה בתיאור לפני הלחיצה. */
    private void refreshLineButtons(int idx) {
        // ▶/⏸/… באמצע החלון הצף, כמו ווידג'ט/התראה:
        // בכשר מעל יוטיוב הרשמית לא מחפשים את בקרי
        // יוטיוב מתחת לחלון כדי להשהות. בטעינה הקשה
        // מבטלת אותה, לא שולחת נגן שוב.
        if (playBtn != null) {
            String glyph = Logic.playGlyph(PlayerService.playing,
                    PlayerService.desiredPlaying);
            if (!glyph.contentEquals(playBtn.getText())) {
                playBtn.setText(glyph);
            }
            playBtn.setContentDescription(tr(
                    Logic.playPauseLabelHe(PlayerService.playing,
                            PlayerService.desiredPlaying)));
        }
        int count = PlayerService.lines.size();
        if (prevLineBtn != null) {
            boolean faded = Logic.floatingPrevFaded(idx, count);
            prevLineBtn.setTextColor(faded
                    ? 0xFFB9C4B4 : Color.WHITE);
            prevLineBtn.setContentDescription(tr(count <= 0
                    ? "עוד אין מילים לשיר הזה"
                    : faded ? "תחילת השורות" : "שורה קודמת"));
        }
        if (nextLineBtn != null) {
            boolean faded = Logic.floatingNextFaded(idx, count);
            nextLineBtn.setTextColor(faded
                    ? 0xFFB9C4B4 : Color.WHITE);
            nextLineBtn.setContentDescription(tr(count <= 0
                    ? "עוד אין מילים לשיר הזה"
                    : faded ? "סוף השורות" : "שורה הבאה"));
        }
    }
    /** 54.8: הקשה על החלון הצף חוזרת לנגן בלחיצה אחת —
     *  בכשר מעל יוטיוב הרשמית לא צריך לחפש את האפליקציה
     *  במגירת היישומים כדי לחזור לבקרים/שורות. */
    private void openPlayer() {
        try {
            startActivity(new Intent(this, MainActivity.class)
                    .setAction("com.shirarabic.app.OPEN_PLAYER")
                    .putExtra("openTarget", "player")
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                            | Intent.FLAG_ACTIVITY_SINGLE_TOP
                            | Intent.FLAG_ACTIVITY_CLEAR_TOP));
        } catch (Exception ignored) {}
    }
    private void sendLineCommand(String action) {
        sendServiceCommand(action, true);
    }
    private void sendServiceCommand(String action,
            boolean explicitLine) {
        try {
            Intent i = new Intent(this, PlayerService.class)
                    .setAction(action);
            if (explicitLine) i.putExtra("explicitLine", true);
            if (Build.VERSION.SDK_INT >= 26) {
                startForegroundService(i);
            } else {
                startService(i);
            }
        } catch (Exception ignored) {}
    }
    /** כפתור אייקון דק 48dp עם טבעת מיקוד לבנה, כמו ✕. */
    private Button floatingIconButton(String glyph, float fontScale) {
        float density = getResources().getDisplayMetrics().density;
        Button b = new Button(this);
        b.setText(glyph);
        b.setTextColor(Color.WHITE);
        b.setTextSize(Logic.floatingFontSp(15, fontScale, 14));
        GradientDrawable focus = new GradientDrawable();
        focus.setCornerRadius(Math.round(24 * density));
        focus.setStroke(Math.round(2 * density), Color.WHITE);
        GradientDrawable pressed = new GradientDrawable();
        pressed.setCornerRadius(Math.round(24 * density));
        pressed.setColor(0x33FFFFFF);
        android.graphics.drawable.StateListDrawable bg =
                new android.graphics.drawable.StateListDrawable();
        bg.addState(new int[]{android.R.attr.state_focused}, focus);
        bg.addState(new int[]{android.R.attr.state_pressed}, pressed);
        bg.addState(new int[]{},
                new android.graphics.drawable.ColorDrawable(0));
        b.setBackground(bg);
        b.setPadding(0, 0, 0, 0);
        b.setMinWidth(0);
        b.setMinHeight(0);
        return b;
    }
    /** 55.1: רוחב חלון בפועל קובע אם ⏮/⏭ נכנסים בלי
        לחתוך את ✕; הרמז אומר רק מה שבאמת נראה. */
    private void applyFloatingWidth(int screenDp) {
        int boxDp = Logic.floatingWidthDp(screenDp);
        // עם ▶ באמצע: ⏮/⏭ רק כשארבעת הכפתורים נכנסים
        // שלמים; ▶ ו־✕ תמיד נשארים.
        lineButtonsVisible =
                Logic.floatingLineButtonsVisibleWithPlay(boxDp);
        int vis = lineButtonsVisible ? View.VISIBLE : View.GONE;
        if (prevLineBtn != null) prevLineBtn.setVisibility(vis);
        if (nextLineBtn != null) nextLineBtn.setVisibility(vis);
        if (titleText != null) {
            titleText.setVisibility(
                    Logic.floatingTitleVisibleWithPlay(boxDp)
                            ? View.VISIBLE : View.GONE);
        }
        if (hintText != null) {
            hintText.setText(tr(Logic.floatingHintTextWithPlay(
                    lineButtonsVisible)));
        }
    }
    /** גופן אפקטיבי באחוזים כפי שהוא נראה באמת בחלון:
        הגדרת האפליקציה × גופן מערכת (עד 1.5). */
    private int floatingFontPercent() {
        if (cachedStore == null) {
            cachedStore = new Store(FloatingService.this);
        }
        float sys = getResources().getConfiguration().fontScale;
        float capped = sys > 0 ? Math.min(sys, 1.5f) : 1f;
        return Math.round(cachedStore.fontScalePercent() * capped);
    }
    /** 54.5: שפת ממשק שהשתנתה כשהחלון פתוח חלה מיד על
        הכותרת/רמז/✕ וכיוון הפריסה — לא נשארת עברית
        תקועה מעל יוטיוב עד סגירה ופתיחה מחדש. */
    private void applyLanguage() {
        String lang = I18n.langOf(getSharedPreferences(
                "shirarabic", MODE_PRIVATE)
                .getString("lang", "עברית"));
        lastLang = lang;
        int dir = I18n.isRtl(lang)
                ? View.LAYOUT_DIRECTION_RTL
                : View.LAYOUT_DIRECTION_LTR;
        if (box != null) {
            box.setLayoutDirection(dir);
            box.setContentDescription(
                    tr("תעתיק צף. לחיצה לנגן, גרור להזזה"));
        }
        if (closeBtn != null) {
            closeBtn.setContentDescription(tr("סגור תעתיק צף"));
        }
        if (hintText != null) {
            hintText.setText(tr(Logic.floatingHintTextWithPlay(
                    lineButtonsVisible)));
        }
        refreshLineButtons(PlayerService.lineIndexAt(
                PlayerService.positionSec));
        if (titleText != null
                && PlayerService.currentSong == null) {
            titleText.setText(tr("שירים בערבית"));
        }
    }
    static boolean canDraw(android.content.Context ctx) {
        return Build.VERSION.SDK_INT < 23 || Settings.canDrawOverlays(ctx);
    }

    @Override public void onCreate() {
        super.onCreate();
        if (!canDraw(this)) { running = false; stopSelf(); return; }
        running = true;
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
        final float density = getResources().getDisplayMetrics().density;
        java.util.function.IntFunction<Integer> dp =
                v -> Math.round(v * density);
        Store store = new Store(FloatingService.this);
        float sysFont = getResources().getConfiguration().fontScale;
        float fontScale = store.fontScalePercent() / 100f
                * (sysFont > 0 ? Math.min(sysFont, 1.5f) / sysFont : 1f);
        box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        // 54.1: מעוגל ואטום לגמרי כמו שאר המשטחים —
        // בכשר מה שמתחת לחלון לא מבצבץ דרך הרקע
        floatBg = new GradientDrawable();
        lastHighContrast = store.highContrast();
        lastFontPercent = store.fontScalePercent();
        floatBg.setColor(lastHighContrast
                ? 0xFF000000 : 0xFF14332A);
        floatBg.setCornerRadius(dp.apply(16));
        floatBg.setStroke(dp.apply(1), 0xFF3A453E);
        box.setBackground(floatBg);
        box.setPadding(dp.apply(14), dp.apply(8), dp.apply(14), dp.apply(8));
        box.setContentDescription(
                tr("תעתיק צף. לחיצה לנגן, גרור להזזה"));
        // 54.8: תפקיד כפתור ל־TalkBack — הקשה כפולה על
        // החלון פותחת נגן, הכפתורים בפנים נשארים נפרדים
        box.setClickable(true);
        box.setOnClickListener(v -> openPlayer());
        titleText = new TextView(this);
        titleText.setText(PlayerService.currentSong != null
                ? PlayerService.currentSong.titleHe : tr("שירים בערבית"));
        titleText.setTextColor(0xFFC9A227);
        titleText.setTextSize(Logic.floatingFontSp(13, fontScale, 12));
        // כותרת ארוכה לא נחתכת בשורה אחת; לרוחב נמוך
        // שורה אחת שהחלון לא יכסה את מה שמתחתיו
        titleText.setMaxLines(Logic.floatingTitleMaxLines(Math.round(
                getResources().getDisplayMetrics().heightPixels
                        / density)));
        titleText.setVisibility(
                Logic.floatingTitleVisibleWithPlay(
                        Logic.floatingWidthDp(Math.round(
                                getResources()
                                        .getDisplayMetrics()
                                        .widthPixels / density)))
                        ? View.VISIBLE : View.GONE);
        titleText.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout head = new LinearLayout(this);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.addView(titleText, new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
        Button close = new Button(this);
        closeBtn = close;
        close.setText("✕");
        close.setTextColor(Color.WHITE);
        close.setTextSize(Logic.floatingFontSp(15, fontScale, 14));
        // 54.2: רקע שקוף לגמרי מחק את מצב המיקוד — מקלדת/
        // TalkBack לא ראו שה־✕ ממוקד. טבעת לבנה במיקוד
        // ומשטח בהיר בלחיצה, עדיין דק ובלי ריבוע.
        android.graphics.drawable.GradientDrawable closeFocus =
                new android.graphics.drawable.GradientDrawable();
        closeFocus.setCornerRadius(dp.apply(24));
        closeFocus.setStroke(dp.apply(2), Color.WHITE);
        android.graphics.drawable.GradientDrawable closePressed =
                new android.graphics.drawable.GradientDrawable();
        closePressed.setCornerRadius(dp.apply(24));
        closePressed.setColor(0x33FFFFFF);
        android.graphics.drawable.StateListDrawable closeBg =
                new android.graphics.drawable.StateListDrawable();
        closeBg.addState(new int[]{android.R.attr.state_focused},
                closeFocus);
        closeBg.addState(new int[]{android.R.attr.state_pressed},
                closePressed);
        closeBg.addState(new int[]{},
                new android.graphics.drawable.ColorDrawable(0));
        close.setBackground(closeBg);
        close.setContentDescription(tr("סגור תעתיק צף"));
        close.setPadding(0, 0, 0, 0);
        close.setMinWidth(0);
        close.setMinHeight(0);
        close.setOnClickListener(v -> stopSelf());
        // 54.6: ⏮/⏭ דקים בשורת הכותרת, בלי שורה נוספת
        // ובלי לכסות עוד מהמסך שמתחת לחלון
        prevLineBtn = floatingIconButton("⏮", fontScale);
        prevLineBtn.setOnClickListener(v ->
                sendLineCommand(PlayerService.ACTION_PREV));
        head.addView(prevLineBtn, new LinearLayout.LayoutParams(
                dp.apply(48), dp.apply(48)));
        playBtn = floatingIconButton(
                Logic.playGlyph(PlayerService.playing,
                        PlayerService.desiredPlaying), fontScale);
        playBtn.setOnClickListener(v -> sendServiceCommand(
                Logic.playPauseIsPause(PlayerService.playing,
                        PlayerService.desiredPlaying)
                        ? PlayerService.ACTION_PAUSE
                        : PlayerService.ACTION_PLAY, false));
        head.addView(playBtn, new LinearLayout.LayoutParams(
                dp.apply(48), dp.apply(48)));
        nextLineBtn = floatingIconButton("⏭", fontScale);
        nextLineBtn.setOnClickListener(v ->
                sendLineCommand(PlayerService.ACTION_NEXT));
        head.addView(nextLineBtn, new LinearLayout.LayoutParams(
                dp.apply(48), dp.apply(48)));
        head.addView(close, new LinearLayout.LayoutParams(
                dp.apply(48), dp.apply(48)));
        box.addView(head);
        lineText = new TextView(this);
        lineText.setTextColor(Color.WHITE);
        lineText.setTextSize(Logic.floatingFontSp(20, fontScale, 16));
        // לרוחב נמוך/גופן גדול: פחות שורות, הצף לא מכסה את המסך
        int heightDp = Math.round(getResources().getDisplayMetrics()
                .heightPixels / density);
        lineText.setMaxLines(Logic.floatingLineMaxLines(heightDp,
                floatingFontPercent()));
        lineText.setEllipsize(android.text.TextUtils.TruncateAt.END);
        // 54.2: כתובית חיה ל־TalkBack — משתמש עיוור במצב
        // כשר שומע את שורת התעתיק כשהיא מתחלפת, לא רק
        // רואה חלון צף שאינו נגיש לו. מנומס, לא חותך דיבור.
        lineText.setAccessibilityLiveRegion(
                View.ACCESSIBILITY_LIVE_REGION_POLITE);
        lineText.setImportantForAccessibility(
                View.IMPORTANT_FOR_ACCESSIBILITY_YES);
        lineText.setText("♪");
        box.addView(lineText);
        // 55.4: שורה הבאה דקה ודהויה־קריאה, שורה אחת —
        // לא עצירת TalkBack כפולה (הנוכחית כבר live-region)
        nextLineText = new TextView(this);
        nextLineText.setTextColor(0xFFB9C4B4);
        nextLineText.setTextSize(
                Logic.floatingFontSp(14, fontScale, 12));
        nextLineText.setMaxLines(1);
        nextLineText.setEllipsize(
                android.text.TextUtils.TruncateAt.END);
        nextLineText.setImportantForAccessibility(
                View.IMPORTANT_FOR_ACCESSIBILITY_NO);
        nextLineText.setVisibility(View.GONE);
        box.addView(nextLineText);
        TextView hint = new TextView(this);
        hintText = hint;
        hint.setText(tr(Logic.floatingHintTextWithPlay(
                lineButtonsVisible)));
        // 54.7: רמז לא גדל בלי גבול בחלון צר/גופן גדול
        hint.setMaxLines(2);
        hint.setEllipsize(android.text.TextUtils.TruncateAt.END);
        hint.setTextColor(0xFFB9C4B4);
        hint.setTextSize(Logic.floatingFontSp(12, fontScale, 12));
        android.content.SharedPreferences fp = getSharedPreferences(
                "floating", MODE_PRIVATE);
        // 54.7: מפתח חדש — מי שראה את הרמז הישן עוד לא
        // יודע ש־⏮⏭ קופצים שורה, לא שיר.
        // 54.8: וגם מי שראה אותו עוד לא יודע שהקשה פותחת
        // נגן — הרמז חוזר פעם אחת עם הטקסט החדש.
        if (!fp.getBoolean("hintShownLineButtons", false)
                || !fp.getBoolean("hintShownTapPlayer", false)
                || !fp.getBoolean("hintShownPlayBtn", false)) {
            box.addView(hint);
            fp.edit().putBoolean("hintShownLineButtons", true)
                    .putBoolean("hintShownTapPlayer", true)
                    .putBoolean("hintShownPlayBtn", true)
                    .apply();
        }
        applyFloatingWidth(Math.round(
                getResources().getDisplayMetrics().widthPixels
                        / density));
        applyLanguage();

        int type = Build.VERSION.SDK_INT >= 26
                ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
                : WindowManager.LayoutParams.TYPE_PHONE;
        int screenW = getResources().getDisplayMetrics().widthPixels;
        lp = new WindowManager.LayoutParams(
                dp.apply(Logic.floatingWidthDp(
                        Math.round(screenW / density))),
                WindowManager.LayoutParams.WRAP_CONTENT, type,
                // 54.3: NOT_FOCUSABLE — מקלדת/חזרה/חיצים נשארים
                // באפליקציה שמתחת (יוטיוב רשמית בכשר); מגע ונגישות ל✕ עובדים
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
                        | WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT);
        lp.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        // 54.3: מיקום שמור מהגרירה האחרונה, נחתך למסך הנוכחי
        int[] savedPos = Logic.floatingClampPosition(
                fp.getInt("floatX", 0), fp.getInt("floatY", dp.apply(64)),
                screenW, getResources().getDisplayMetrics().heightPixels,
                lp.width, dp.apply(96));
        lp.x = savedPos[0]; lp.y = savedPos[1];
        final float[] touch = new float[5];
        final Runnable[] longPress = new Runnable[1];
        final boolean[] multiTouch = new boolean[1];
        box.setOnTouchListener((v, e) -> {
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    multiTouch[0] = false;
                    touch[0] = e.getRawX(); touch[1] = e.getRawY();
                    touch[2] = lp.x; touch[3] = lp.y;
                    touch[4] = e.getEventTime();
                    // סגירה רק ב✕: לחיצה ארוכה בגרירה איטית לא סוגרת
                    return true;
                case MotionEvent.ACTION_POINTER_DOWN:
                    // אצבע שנייה באמצע גרירה: בלי ביטול, שחרור
                    // האצבע הראשונה הקפיץ את החלון למיקום
                    // האצבע השנייה וההקשה פתחה נגן בטעות.
                    // הגרירה נעצרת במקום ונשמרת, בלי קפיצה.
                    multiTouch[0] = true;
                    getSharedPreferences("floating", MODE_PRIVATE)
                            .edit().putInt("floatX", lp.x)
                            .putInt("floatY", lp.y).apply();
                    return true;
                case MotionEvent.ACTION_POINTER_UP:
                    return true;
                case MotionEvent.ACTION_MOVE:
                    if (multiTouch[0]) return true;
                    if (Math.abs(e.getRawX() - touch[0]) > dp.apply(12)
                            || Math.abs(e.getRawY() - touch[1])
                                    > dp.apply(12)) {
                        if (longPress[0] != null) {
                            handler.removeCallbacks(longPress[0]);
                        }
                    }
                    int sw = getResources().getDisplayMetrics().widthPixels;
                    int sh = getResources().getDisplayMetrics().heightPixels;
                    int maxX = Math.max(0, (sw - lp.width) / 2);
                    lp.x = Math.max(-maxX, Math.min(maxX,
                            (int) (touch[2] + e.getRawX() - touch[0])));
                    int boxH = box.getHeight() > 0
                            ? box.getHeight() : dp.apply(96);
                    lp.y = Math.max(0, Math.min(
                            Math.max(0, sh - boxH),
                            (int) (touch[3] + e.getRawY() - touch[1])));
                    wm.updateViewLayout(box, lp);
                    return true;
                case MotionEvent.ACTION_UP:
                    if (multiTouch[0]) {
                        multiTouch[0] = false;
                        return true;
                    }
                    // 54.8: הקשה קצרה ויציבה = נגן; גרירה
                    // (גם קטנה ואיטית) נשארת גרירה בלבד
                    if (I18n.floatingTap((long) touch[4],
                            e.getEventTime(),
                            e.getRawX() - touch[0],
                            e.getRawY() - touch[1], dp.apply(10))) {
                        openPlayer();
                        return true;
                    }
                    // fall through: שמירת מיקום גרירה
                case MotionEvent.ACTION_CANCEL:
                    multiTouch[0] = false;
                    // ביטול מגע (שיחה/מחוות מערכת) לא מאבד
                    // את מיקום הגרירה שכבר נראה על המסך
                    getSharedPreferences("floating", MODE_PRIVATE)
                            .edit().putInt("floatX", lp.x)
                            .putInt("floatY", lp.y).apply();
                    return true;
                default:
                    if (longPress[0] != null) {
                        handler.removeCallbacks(longPress[0]);
                    }
                    return true;
            }
        });
        wm.addView(box, lp);
        handler.post(updater);
    }

    @Override public void onConfigurationChanged(
            android.content.res.Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        // סיבוב: רוחב ומיקום מחושבים מחדש, ✕ לא יוצא מהמסך
        if (wm == null || box == null || lp == null) return;
        float density = getResources().getDisplayMetrics().density;
        int screenW = getResources().getDisplayMetrics().widthPixels;
        int screenH = getResources().getDisplayMetrics().heightPixels;
        // 54.2: אותו כלל רוחב כמו ביצירה — סיבוב לטאבלט/
        // לרוחב לא מכווץ חזרה ל־320dp של טלפון.
        lp.width = Math.round(Logic.floatingWidthDp(
                Math.round(screenW / density)) * density);
        applyFloatingWidth(Math.round(screenW / density));
        int maxX = Math.max(0, (screenW - lp.width) / 2);
        lp.x = Math.max(-maxX, Math.min(maxX, lp.x));
        try {
            Store st = new Store(this);
            float sysFont = newConfig.fontScale;
            float fs = st.fontScalePercent() / 100f
                    * (sysFont > 0 ? Math.min(sysFont, 1.5f) / sysFont : 1f);
            if (lineText != null) {
                lineText.setTextSize(
                        Logic.floatingFontSp(20, fs, 16));
                int hDp = Math.round(screenH / density);
                lineText.setMaxLines(Logic.floatingLineMaxLines(
                        hDp, floatingFontPercent()));
                if (nextLineText != null) {
                    nextLineText.setTextSize(
                            Logic.floatingFontSp(14, fs, 12));
                }
            }
            if (titleText != null) {
                titleText.setTextSize(
                        Logic.floatingFontSp(13, fs, 12));
                titleText.setMaxLines(Logic.floatingTitleMaxLines(
                        Math.round(screenH / density)));
                titleText.setVisibility(
                        Logic.floatingTitleVisibleWithPlay(
                                Logic.floatingWidthDp(
                                        Math.round(screenW
                                                / density)))
                                ? View.VISIBLE : View.GONE);
            }
            if (prevLineBtn != null) {
                prevLineBtn.setTextSize(
                        Logic.floatingFontSp(15, fs, 14));
            }
            if (playBtn != null) {
                playBtn.setTextSize(
                        Logic.floatingFontSp(15, fs, 14));
            }
            if (nextLineBtn != null) {
                nextLineBtn.setTextSize(
                        Logic.floatingFontSp(15, fs, 14));
            }
            if (hintText != null) {
                hintText.setTextSize(
                        Logic.floatingFontSp(12, fs, 12));
            }
            if (closeBtn != null) {
                closeBtn.setTextSize(
                        Logic.floatingFontSp(15, fs, 14));
            }
        } catch (Exception ignored) {}
        int boxH = box.getHeight() > 0 ? box.getHeight()
                : Math.round(96 * density);
        lp.y = Math.max(0, Math.min(Math.max(0, screenH - boxH), lp.y));
        try { wm.updateViewLayout(box, lp); } catch (Exception ignored) {}
        // אחרי פריסה מחדש בסיבוב הגובה האמיתי ידוע: מהדקים שוב
        box.post(() -> {
            if (wm == null || box == null || lp == null) return;
            int sh = getResources().getDisplayMetrics().heightPixels;
            int h = box.getHeight() > 0 ? box.getHeight()
                    : Math.round(96 * density);
            lp.y = Math.max(0, Math.min(Math.max(0, sh - h), lp.y));
            try { wm.updateViewLayout(box, lp); }
            catch (Exception ignored) {}
        });
    }

    @Override public void onDestroy() {
        running = false;
        handler.removeCallbacks(updater);
        if (wm != null && box != null) {
            try { wm.removeView(box); } catch (Exception ignored) {}
        }
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent intent) { return null; }
}
