package com.shirarabic.app;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.RemoteViews;

/**
 * ווידג'ט מסך בית: שם השיר, שורת התעתיק הנוכחית, שורה קודמת,
 * נגן/השהה ושורה הבאה. בלי תמונות (מתאים גם למצב כשר).
 * המצב נשמר בהעדפות כדי לשרוד סגירת תהליך.
 */
public class WidgetProvider extends AppWidgetProvider {

    static void saveState(Context ctx, String title, String line, boolean playing) {
        ctx.getSharedPreferences("shirarabic", Context.MODE_PRIVATE).edit()
                .putString("widget_title", title == null ? "" : title)
                .putString("widget_line", line == null ? "" : line)
                .putBoolean("widget_playing", playing)
                .apply();
        updateAll(ctx);
    }

    static void updateAll(Context ctx) {
        try {
            AppWidgetManager mgr = AppWidgetManager.getInstance(ctx);
            int[] ids = mgr.getAppWidgetIds(
                    new ComponentName(ctx, WidgetProvider.class));
            for (int id : ids) {
                mgr.updateAppWidget(id,
                        buildViews(ctx, mgr.getAppWidgetOptions(id)));
            }
        } catch (Exception ignored) {}
    }

    private static PendingIntent serviceIntent(Context ctx, String action, int code) {
        return serviceIntent(ctx, action, code, false);
    }
    private static PendingIntent serviceIntent(Context ctx, String action,
            int code, boolean explicitLine) {
        Intent i = new Intent(ctx, PlayerService.class).setAction(action);
        // 54.6: כפתור שורה מפורש — לחיצה כפולה מהירה היא
        // שתי שורות, לא קפיצה לשיר הבא
        if (explicitLine) i.putExtra("explicitLine", true);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT
                | (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0);
        if (Build.VERSION.SDK_INT >= 26) {
            return PendingIntent.getForegroundService(ctx, code, i, flags);
        }
        return PendingIntent.getService(ctx, code, i, flags);
    }

    private static String tr(Context ctx, String he) {
        String lang = ctx.getSharedPreferences("shirarabic",
                Context.MODE_PRIVATE).getString("lang", "עברית");
        return I18n.tr(he, I18n.langOf(lang));
    }
    private static RemoteViews buildViews(Context ctx) {
        return buildViews(ctx, null);
    }
    private static RemoteViews buildViews(Context ctx,
            Bundle options) {
        SharedPreferences p = ctx.getSharedPreferences("shirarabic",
                Context.MODE_PRIVATE);
        // 54.2: בלי שיר חי בתהליך (אחרי מות תהליך/עצירה)
        // הווידג'ט לא מציג שיר ישן כ"מנגן" עם כפתורים
        // מתים שמקימים התראה ריקה. מצב סרק כן: "פתח"
        // פותח את האפליקציה, שורה־קודמת/הבאה דהויות־קריאות
        // עם הסיבה בתיאור, וגם הן פותחות לבחירת שיר.
        boolean hasSong = PlayerService.widgetHasSong();
        String title = hasSong
                ? PlayerService.currentSong.titleHe
                : tr(ctx, "שירים בערבית");
        int idx = PlayerService.lineIndexAt(PlayerService.positionSec);
        // 55.4: פתיח ארוך/בלי מילים אומר זאת, לא ♪ סתמי
        String introLabel = Logic.introLineLabel(hasSong, idx,
                PlayerService.lines.size(),
                PlayerService.lines.isEmpty() ? -1
                        : PlayerService.lines.get(0).t,
                PlayerService.positionSec);
        String line = introLabel.isEmpty() ? "♪" : introLabel;
        if (hasSong && idx >= 0 && idx < PlayerService.lines.size()) {
            // אותה שורה כמו בנגן/בהתראה: ניקוד והגיית ג׳ מצרית,
            // לא תעתיק גולמי בלי ניקוד רק בווידג'ט.
            Net.Line ln = PlayerService.lines.get(idx);
            int jeem = p.getInt("jeemMode", 0);
            boolean eg = jeem == 1 || (jeem == 0
                    && Translit.isEgyptianJeemContext(
                            PlayerService.currentSong.titleAr,
                            PlayerService.currentSong.channel));
            line = p.getBoolean("translitNikud", true)
                    ? Translit.hebrewWithNikud(ln.he, ln.ar, eg)
                    : (eg ? Translit.egyptianJeem(ln.he) : ln.he);
            // תרגול הסתרת־תעתיק ממוסך גם במסך הבית,
            // כמו במיני־נגן — לא תשובה גלויה בווידג'ט
            line = Logic.practiceMaskedLine(line,
                    p.getBoolean("hideTranslitPractice", false));
        }
        boolean playing = hasSong && PlayerService.playing;

        RemoteViews v = new RemoteViews(ctx.getPackageName(), R.layout.widget);
        String lang = I18n.langOf(p.getString("lang", "עברית"));
        v.setInt(R.id.widget_root, "setLayoutDirection",
                I18n.isRtl(lang) ? View.LAYOUT_DIRECTION_RTL
                        : View.LAYOUT_DIRECTION_LTR);
        int heightDp = 148;
        int widthDp = 0;
        if (options != null) {
            int minH = options.getInt(
                    AppWidgetManager.OPTION_APPWIDGET_MIN_HEIGHT, 0);
            int maxH = options.getInt(
                    AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 0);
            boolean portrait = ctx.getResources()
                    .getConfiguration().orientation
                    != android.content.res.Configuration
                            .ORIENTATION_LANDSCAPE;
            heightDp = Logic.widgetHeightDp(minH, maxH, portrait);
            if (heightDp <= 0) heightDp = 148;
            widthDp = Logic.widgetWidthDp(options.getInt(
                    AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 0),
                    options.getInt(
                            AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, 0),
                    portrait);
        }
        int maxLines = Logic.widgetTextMaxLines(
                ctx.getResources().getConfiguration().fontScale,
                heightDp);
        // 54.9: לכותרת שליש מהגובה — maxLines משלה,
        // לא של השורה, כדי לא להיחתך באמצע שורה
        v.setInt(R.id.widget_title, "setMaxLines",
                Logic.widgetTitleMaxLines(ctx.getResources()
                        .getConfiguration().fontScale, heightDp));
        // 55.1: כותרת בגודל שמתאים לחריץ שלה בגובה
        // מינימלי, וריפוד אנכי קטן — בלי חיתוך אותיות
        // ובלי לגעת בכפתורי 48dp.
        v.setTextViewTextSize(R.id.widget_title,
                android.util.TypedValue.COMPLEX_UNIT_SP,
                Logic.widgetTitleSp(heightDp, ctx.getResources()
                        .getConfiguration().fontScale));
        if (Build.VERSION.SDK_INT >= 31) {
            float density = ctx.getResources()
                    .getDisplayMetrics().density;
            int side = Math.round(12 * density);
            int vert = Math.round(Logic
                    .widgetVerticalPaddingDp(heightDp) * density);
            v.setViewPadding(R.id.widget_root,
                    side, vert, side, vert);
        }
        v.setInt(R.id.widget_line, "setMaxLines", maxLines);
        // שורה בגודל שמתאים לחריץ שלה: בגופן מערכת גדול
        // ובגובה מינימלי 17sp קבוע חתך ניקוד מלמעלה/למטה,
        // ובווידג'ט גבוה השורה גדלה במקום להישאר קטנה.
        v.setTextViewTextSize(R.id.widget_line,
                android.util.TypedValue.COMPLEX_UNIT_SP,
                Logic.widgetLineSp(heightDp, ctx.getResources()
                        .getConfiguration().fontScale));
        v.setTextViewText(R.id.widget_title,
                title == null || title.isEmpty()
                        ? tr(ctx, "שירים בערבית") : title);
        // 54.5: שורה מושרת לא עוברת תרגום ממשק — רק
        // נפילת־המצב ("בחר שיר…") מתורגמת.
        String widgetLine = Logic.widgetLineText(hasSong, line);
        v.setTextViewText(R.id.widget_line,
                !introLabel.isEmpty() && hasSong
                        ? tr(ctx, widgetLine)
                        : Logic.lineTextNeedsTranslation(hasSong, line, "")
                                ? tr(ctx, widgetLine) : widgetLine);
        // 54.6: ווידג'ט צר/גופן גדול — סמלים נקיים במקום
        // תוויות חתוכות באליפסיס; התיאור המלא נשאר למטה
        // 55.4: טעינה נראית "… טוען", לא ▶ כמו מושהה
        boolean desired = hasSong && PlayerService.desiredPlaying;
        int widgetLabelLen = Math.max(
                tr(ctx, Logic.widgetPrevLabel(false)).length(),
                Math.max(tr(ctx, Logic.widgetNextLabel(false)).length(),
                        tr(ctx, Logic.widgetPlayLabel554(hasSong,
                                playing, desired, false)).length()));
        boolean compact = Logic.widgetCompactButtons(widthDp,
                ctx.getResources().getConfiguration().fontScale,
                widgetLabelLen);
        v.setTextViewText(R.id.widget_play,
                tr(ctx, Logic.widgetPlayLabel554(hasSong, playing,
                        desired, compact)));
        v.setTextViewText(R.id.widget_prev,
                tr(ctx, Logic.widgetPrevLabel(compact)));
        v.setTextViewText(R.id.widget_next,
                tr(ctx, Logic.widgetNextLabel(compact)));
        // דהוי־קריא בסרק (0xFFB9C4B4 על הרקע הכהה ≈7.5:1),
        // מלא כשיש שיר; התיאור אומר למה לפני הלחיצה.
        int edge = Logic.widgetLineEdge(hasSong, idx,
                PlayerService.lines.size());
        // 54.5: edge=2 (שורה אחת) דהוי בשני הצדדים, לא לבן
        int prevColor = hasSong && !Logic.widgetPrevFaded(edge)
                ? 0xFFFFFFFF : 0xFFB9C4B4;
        int nextColor = hasSong && !Logic.widgetNextFaded(edge)
                ? 0xFFFFFFFF : 0xFFB9C4B4;
        v.setTextColor(R.id.widget_prev, prevColor);
        v.setTextColor(R.id.widget_next, nextColor);
        boolean noLyrics = hasSong
                && PlayerService.lines.isEmpty();
        v.setContentDescription(R.id.widget_prev, hasSong
                ? tr(ctx, noLyrics ? "עוד אין מילים לשיר הזה"
                        : (edge == -1 || edge == 2)
                                ? "תחילת השורות" : "שורה קודמת")
                : tr(ctx, Logic.widgetButtonDesc(
                        "שורה קודמת", false)));
        v.setContentDescription(R.id.widget_next, hasSong
                ? tr(ctx, noLyrics ? "עוד אין מילים לשיר הזה"
                        : (edge == 1 || edge == 2)
                                ? "סוף השורות" : "שורה הבאה")
                : tr(ctx, Logic.widgetButtonDesc(
                        "שורה הבאה", false)));
        v.setContentDescription(R.id.widget_play, hasSong
                ? tr(ctx, Logic.playPauseLabelHe(playing, desired))
                : tr(ctx, "פתח את האפליקציה לבחירת שיר"));
        v.setContentDescription(R.id.widget_root, hasSong
                ? tr(ctx, "פתח את הנגן: ") + title
                : tr(ctx, "פתח את שירים בערבית לבחירת שיר"));
        int flags = PendingIntent.FLAG_UPDATE_CURRENT
                | (Build.VERSION.SDK_INT >= 23 ? PendingIntent.FLAG_IMMUTABLE : 0);
        // 54.8: לחיצה על הווידג'ט הולכת לאן שהתיאור מבטיח —
        // שיר חי לנגן, סרק לבית לבחירת שיר — ולא למסך
        // האחרון. action נפרד לכל יעד: זהות PendingIntent
        // מתעלמת מ־extras, ובלעדיו יעד אחד דורס את השני.
        PendingIntent openHome = PendingIntent.getActivity(ctx, 13,
                new Intent(ctx, MainActivity.class)
                        .setAction("com.shirarabic.app.OPEN_HOME")
                        .putExtra("openTarget", "home")
                        .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP
                                | Intent.FLAG_ACTIVITY_CLEAR_TOP),
                flags);
        PendingIntent openPlayer = PendingIntent.getActivity(ctx, 16,
                new Intent(ctx, MainActivity.class)
                        .setAction("com.shirarabic.app.OPEN_PLAYER")
                        .putExtra("openTarget", "player")
                        .addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP
                                | Intent.FLAG_ACTIVITY_CLEAR_TOP),
                flags);
        if (hasSong) {
            v.setOnClickPendingIntent(R.id.widget_prev,
                    serviceIntent(ctx, PlayerService.ACTION_PREV, 14, true));
            v.setOnClickPendingIntent(R.id.widget_play, serviceIntent(ctx,
                    Logic.playPauseIsPause(playing, desired)
                            ? PlayerService.ACTION_PAUSE
                            : PlayerService.ACTION_PLAY, 11));
            v.setOnClickPendingIntent(R.id.widget_next,
                    serviceIntent(ctx, PlayerService.ACTION_NEXT, 12, true));
        } else {
            v.setOnClickPendingIntent(R.id.widget_prev, openHome);
            v.setOnClickPendingIntent(R.id.widget_play, openHome);
            v.setOnClickPendingIntent(R.id.widget_next, openHome);
        }
        v.setOnClickPendingIntent(R.id.widget_root,
                hasSong ? openPlayer : openHome);
        return v;
    }

    @Override public void onUpdate(Context ctx, AppWidgetManager mgr, int[] ids) {
        for (int id : ids) {
            mgr.updateAppWidget(id,
                    buildViews(ctx, mgr.getAppWidgetOptions(id)));
        }
    }
    @Override public void onAppWidgetOptionsChanged(Context ctx,
            AppWidgetManager mgr, int id, Bundle options) {
        mgr.updateAppWidget(id, buildViews(ctx, options));
    }
}
