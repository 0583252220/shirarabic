package com.shirarabic.app;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * שפות ממשק: עברית (ברירת מחדל), English, العربية.
 * התרגום מרכזי: כל טקסט ממשק עובר דרך tr() ב־MainActivity
 * (text/button/toast/dialog/hint), כך ששינוי שפה חל על כל המסכים
 * בלי לשבור עברית. כותרות שירים ושמות זמרים (שמות פרטיים בתעתיק)
 * אינם מתורגמים — רק מחרוזות ממשק מוכרות וביטויי ממשק מובהקים.
 * אנגלית = LTR, עברית וערבית = RTL.
 */
final class I18n {
    private I18n() {}

    /** קוד שפה מהערך השמור, כולל ערכים ישנים "(בקרוב)/(soon)". */
    static String langOf(String stored) {
        if (stored == null) return "he";
        String s = stored.trim().toLowerCase();
        if (s.startsWith("english") || s.equals("en")) return "en";
        if (s.startsWith("ערבית") || s.startsWith("العربية") || s.equals("ar")) {
            return "ar";
        }
        return "he";
    }

    static boolean isRtl(String lang) { return !"en".equals(lang); }

    /** 53.8: אותו כפתור מיון לפני/אחרי בחירה, כשהערך
     *  בתיאור השתנה ("מיון ספרייה: מקורי" ← "מיון ספרייה: שם").
     *  רק קידומות מיון מוכרות בכל שפות הממשק — "נגן: X"
     *  מול "נגן: Y" הם שירים שונים ולא מתאימים. בלי זה
     *  מיקוד TalkBack/מקלדת נפל לראש הספרייה אחרי מיון. */
    static boolean sameSortControlDesc(String a, String b) {
        if (a == null || b == null) return false;
        String x = a.trim(), y = b.trim();
        String[] prefixes = {"מיון ספרייה", "מיון תוצאות",
                "Sort library", "Sort results",
                "ترتيب المكتبة", "ترتيب النتائج"};
        for (String p : prefixes) {
            if ((x.equals(p) || x.startsWith(p + ":")
                    || x.startsWith(p + " :"))
                    && (y.equals(p) || y.startsWith(p + ":")
                    || y.startsWith(p + " :"))) {
                return true;
            }
        }
        return false;
    }

    /** 54.8: לאן לחיצה חיצונית באמת הולכת — ווידג'ט/
     *  התראה/מסך־נעילה/חלון־צף מבטיחים "פתח את הנגן",
     *  אז בלי שיר נוחתים בבית לבחירת שיר ולא במסך
     *  האחרון שהיה פתוח (הגדרות/ספרייה). */
    static String openIntentTarget(String extra, boolean hasSong) {
        if ("player".equals(extra)) return hasSong ? "player" : "home";
        if ("home".equals(extra)) return "home";
        return "";
    }

    /** 54.8: כפתור שורה מפורש (ווידג'ט/התראה/צף) בקצה
     *  או בלי מילים הוא דהוי־קריא עם סיבה — ולחיצה עליו
     *  לא מחזירה את השיר לתחילת השורה האחרונה/הראשונה
     *  בניגוד לתיאור "סוף/תחילת השורות". */
    static boolean explicitLineBlocked(int idx, int lineCount,
            int delta) {
        if (lineCount <= 0) return true;
        if (delta > 0) return idx >= lineCount - 1;
        if (delta < 0) return idx <= 0;
        return true;
    }

    /** 54.8: הקשה קצרה ויציבה על החלון הצף = פתח נגן;
     *  גרירה (גם איטית) נשארת גרירה ולא קופצת לאפליקציה. */
    static boolean floatingTap(long downMs, long upMs,
            float dxPx, float dyPx, float slopPx) {
        long dt = upMs - downMs;
        return dt >= 0 && dt <= 350
                && Math.abs(dxPx) <= slopPx
                && Math.abs(dyPx) <= slopPx;
    }

    /** 57.3: מקטעי הבית הקצר הנוכחי, בסדר בנייה קבוע.
     *  סדר־הבית נשמר ב־Store ומוגדר ב־Logic.HOME_ORDER_NAMES,
     *  אבל עד עכשיו שום מסך לא כתב או קרא אותו — ההגדרה
     *  הייתה סוף־דרך. כאן המיפוי למקטעים שבאמת נבנים:
     *  0 זמרים, 1 המשך להאזין, 2 שירים מוכנים,
     *  3 פעולות מהירות (מיקס/גילוי/ערבוב/שמורים),
     *  4 חיפושים אחרונים, 5 גלה (מצבי רוח ואוספים).
     *  ברירת המחדל (0, „רגיל“) היא בדיוק הסדר הנוכחי —
     *  חיפוש, גריד זמרים נראה כולו, המשך, שירים מוכנים —
     *  בלי שינוי למי שלא בחר. שאר הסדרים עוקבים אחרי
     *  Logic.homeSections, כשמקטע ההצעות הישן ממוזג
     *  לתוך „גלה“. כל סדר הוא תמורה מלאה: שום מקטע
     *  לא נעלם ולא מוכפל, וסדר TalkBack/מקלדת הוא
     *  סדר התצוגה כי המכלים נוספים באותו סדר. */
    static final int HOME_BLOCK_ARTISTS = 0;
    static final int HOME_BLOCK_CONTINUE = 1;
    static final int HOME_BLOCK_READY = 2;
    static final int HOME_BLOCK_QUICK = 3;
    static final int HOME_BLOCK_RECENT = 4;
    static final int HOME_BLOCK_DISCOVER = 5;
    static int[] homeBlockOrder(int order) {
        switch (order) {
            case 1: // מיקסים ומצבי רוח קודם
                return new int[]{HOME_BLOCK_QUICK,
                        HOME_BLOCK_DISCOVER, HOME_BLOCK_CONTINUE,
                        HOME_BLOCK_RECENT, HOME_BLOCK_READY,
                        HOME_BLOCK_ARTISTS};
            case 2: // זמרים קודם, ואחריהם שירים מוכנים
                return new int[]{HOME_BLOCK_ARTISTS,
                        HOME_BLOCK_READY, HOME_BLOCK_CONTINUE,
                        HOME_BLOCK_QUICK, HOME_BLOCK_RECENT,
                        HOME_BLOCK_DISCOVER};
            case 3: // שירים מוכנים קודם
                return new int[]{HOME_BLOCK_READY,
                        HOME_BLOCK_CONTINUE, HOME_BLOCK_QUICK,
                        HOME_BLOCK_RECENT, HOME_BLOCK_DISCOVER,
                        HOME_BLOCK_ARTISTS};
            default: // רגיל: הסדר הנוכחי, בלי שינוי
                return new int[]{HOME_BLOCK_ARTISTS,
                        HOME_BLOCK_CONTINUE, HOME_BLOCK_READY,
                        HOME_BLOCK_QUICK, HOME_BLOCK_RECENT,
                        HOME_BLOCK_DISCOVER};
        }
    }

    /** UI57.4: הסימנייה הקודמת לפני המיקום הנוכחי,
     *  מראה של Logic.nextBookmark הקיים (שעד עכשיו
     *  שום מסך לא קרא לו): בלי סיבוב להתחלה/לסוף,
     *  חצי שנייה של מרווח כדי שהסימנייה שעליה עומדים
     *  לא תיחשב „הבאה“/„קודמת“, וערכים פגומים
     *  (null/שלילי/NaN מגיבוי) מדולגים. -1 כשאין. */
    static double prevBookmarkSec(
            java.util.List<Double> marks, double pos) {
        if (marks == null || !Double.isFinite(pos)) return -1;
        double best = -1;
        for (Double m : marks) {
            if (m == null || !Double.isFinite(m) || m < 0) {
                continue;
            }
            if (m < pos - 0.5 && m > best) best = m;
        }
        return best;
    }

    /** UI57.4: למה קפיצה לסימנייה הבאה לא זמינה,
     *  או "" כשהיא זמינה — הסיבה נראית באריח
     *  הדהוי־קריא לפני ההקשה, לא רק בטוסט אחריה.
     *  „אין בכלל“ ו„אין אחרי המקום הזה“ הן סיבות
     *  שונות: השנייה אומרת שהסימניות מאחוריך. */
    static String nextBookmarkUnavailable(int count,
            double nextSec) {
        if (count <= 0) return "עוד אין סימניות בשיר הזה";
        if (!(nextSec >= 0)) {
            return "אין סימנייה אחרי המקום הזה";
        }
        return "";
    }

    /** UI57.4: אותו דבר לקפיצה לסימנייה הקודמת
     *  בדיאלוג הסימניות. */
    static String prevBookmarkUnavailable(int count,
            double prevSec) {
        if (count <= 0) return "עוד אין סימניות בשיר הזה";
        if (!(prevSec >= 0)) {
            return "אין סימנייה לפני המקום הזה";
        }
        return "";
    }

    /** UI57.5: שניית שורה אהובה תקינה לקפיצה — ערך
     *  פגום מגיבוי (שלילי/NaN/אינסוף) לא הופך ליעד
     *  מדומה, כמו בסימניות. */
    static boolean favLineSecValid(double sec) {
        return Double.isFinite(sec) && sec >= 0;
    }

    /** UI57.5: למה קפיצה לשורה אהובה (קודמת/קרובה/
     *  הבאה, עם סיבוב כמו Logic.nextFavLineSec) לא
     *  זמינה, או "" כשהיא זמינה. „אין בכלל“ ו„כולן
     *  פגומות“ הן סיבות שונות. */
    static String favLineJumpUnavailable(int count,
            double targetSec) {
        if (count <= 0) {
            return "עוד אין שורות אהובות בשיר הזה";
        }
        if (!favLineSecValid(targetSec)) {
            return "אין שורה אהובה תקינה בשיר הזה";
        }
        return "";
    }

    /** UI57.5: תווית דקה לכפתור קודמת/קרובה/הבאה
     *  בראש דיאלוג השורות האהובות, עם זמן היעד
     *  האמיתי לפני ההקשה; בלי יעד — בלי זמן מנחש. */
    static String favLineHeaderLabel(String kind,
            String when) {
        String base = "prev".equals(kind) ? "♥ הקודמת"
                : "nearest".equals(kind) ? "♥ הקרובה"
                : "♥ הבאה";
        return when == null || when.isEmpty()
                ? base : base + " · " + when;
    }

    /** UI57.5: שורת רשימה זמן · תעתיק, אבל בתרגול
     *  הסתרת תעתיק הרשימה לא מגלה את השורה — רק
     *  הזמן, כמו שהערות לא מגלות תעתיק. */
    static String favLineRowLabel(String when, String line,
            boolean hideLine) {
        String w = when == null ? "" : when;
        if (hideLine || line == null || line.isEmpty()) {
            return w;
        }
        return w.isEmpty() ? line : w + " · " + line;
    }

    /** UI57.6: מבנה השיר היה חישוב בלי מסך —
     *  Logic.sectionStarts/sectionLabelAt/structureSummary
     *  לא נקראו משום מקום, ואריחי פזמון/מקטע קפצו
     *  בלי יעד נראה ועם סיבוב שקט להתחלה/לסוף
     *  (Logic.nextChorusStart/nextSectionStart חוזרים
     *  לראשון, prevSectionStart לאחרון), כך ש„מקטע
     *  הבא“ בסוף השיר זרק לתחילתו בלי אזהרה והסיבה
     *  „אין מקטע הבא“ לא הופיעה מעולם. כאן יעדים
     *  קפדניים בלי סיבוב, כמו סימנייה הבאה: -1
     *  כשאין יעד באותו כיוון, והאריח דהוי־קריא
     *  עם סיבה לפני ההקשה. */
    static int strictNextChorusStart(int[] structure,
            int current) {
        if (structure == null) return -1;
        for (int i = Math.max(0, current + 1);
                i < structure.length; i++) {
            if (structure[i] == 1
                    && (i == 0 || structure[i - 1] == 0)) {
                return i;
            }
        }
        return -1;
    }

    /** UI57.6: תחילת המקטע הבא ממש, בלי סיבוב
     *  למקטע הראשון בסוף השיר. */
    static int strictNextSectionStart(int[] structure,
            int current) {
        if (structure == null || structure.length == 0) {
            return -1;
        }
        if (current < 0) return 0;
        for (int i = Math.max(1, current + 1);
                i < structure.length; i++) {
            if (structure[i] != structure[i - 1]) return i;
        }
        return -1;
    }

    /** UI57.6: תחילת המקטע הקודם (או תחילת המקטע
     *  הנוכחי כשנמצאים באמצעו), בלי סיבוב למקטע
     *  האחרון בתחילת השיר. */
    static int strictPrevSectionStart(int[] structure,
            int current) {
        if (structure == null || structure.length == 0
                || current <= 0) {
            return -1;
        }
        int cur = Math.min(current, structure.length - 1);
        // תחילת המקטע הגדולה ביותר שלפני cur ממש:
        // באמצע מקטע זו תחילתו, ובתחילת מקטע זו
        // תחילת הקודם — לא cur עצמו.
        for (int i = cur - 1; i >= 1; i--) {
            if (structure[i] != structure[i - 1]) return i;
        }
        return 0;
    }

    /** UI57.6: למה קפיצת פזמון/מקטע לא זמינה, או ""
     *  כשהיא זמינה. „לא זוהה פזמון“ ו„אין פזמון אחרי
     *  המקום הזה“ הן סיבות שונות, כמו בסימניות. */
    static String sectionJumpUnavailable(String kind,
            int lineCount, int target, boolean hasChorus) {
        if (lineCount <= 0) return "עוד אין מילים לשיר הזה";
        if (target >= 0) return "";
        if ("chorus".equals(kind)) {
            return hasChorus
                    ? "אין פזמון אחרי המקום הזה"
                    : "לא זוהה פזמון בשיר הזה";
        }
        return "prev".equals(kind)
                ? "אין מקטע קודם בשיר הזה"
                : "אין מקטע הבא בשיר הזה";
    }

    /** UI57.6: אריח מבנה חי עם מספר המקטעים האמיתי;
     *  בלי מילים בלי מספר מנחש, והאריח עדיין נפתח
     *  למצב ריק עם דרך להביא מילים. */
    static String structureMenuLabel(int sectionCount) {
        return sectionCount > 0
                ? "≣ מבנה השיר (" + sectionCount + ")"
                : "≣ מבנה השיר";
    }

    /** UI57.6: סיכום מבנה דק לראש הדיאלוג, מהמספרים
     *  האמיתיים של השיר הזה בלבד. */
    static String structureSummaryText(int chorusBlocks,
            int totalLines) {
        if (totalLines <= 0) return "";
        if (chorusBlocks <= 0) {
            return "שורות בלי חזרה ברורה";
        }
        return "פזמון חוזר " + chorusBlocks
                + " פעמים · " + totalLines + " שורות";
    }

    /** UI57.6: זמן יעד כן — שורה בלי תזמון תקין לא
     *  מקבלת 0:00 מנחש, וזמן משוער מסומן ב־~. */
    static String sectionWhen(double sec, boolean estimated,
            String formatted) {
        if (!Double.isFinite(sec) || sec < 0
                || formatted == null || formatted.isEmpty()) {
            return "";
        }
        return estimated ? "~" + formatted : formatted;
    }

    /** UI57.7: האם שני סדרי נגינה זהים שיר־שיר
     *  לפי מזהה. */
    static boolean sameSongOrder(List<Song> a,
            List<Song> b) {
        if (a == null || b == null) return a == b;
        if (a.size() != b.size()) return false;
        for (int i = 0; i < a.size(); i++) {
            Song x = a.get(i), y = b.get(i);
            String xi = x == null ? null : x.id;
            String yi = y == null ? null : y.id;
            if (xi == null ? yi != null : !xi.equals(yi)) {
                return false;
            }
        }
        return true;
    }

    /** UI57.7: למה סדר־נגינה לא ישנה כלום, או ""
     *  כשהוא באמת מסדר מחדש. kind: 0 מהקצר לארוך,
     *  1 מהארוך לקצר, 2 בתורות לפי זמר. הסיבה כן
     *  לפני ההקשה — לא כפתור מלא שרק אחריו מתברר
     *  שהרשימה כבר בסדר הזה או שאין מה לסדר. */
    static String playOrderUnavailable(int kind,
            List<Song> songs, List<Song> ordered) {
        if (songs == null || songs.isEmpty()) {
            return "אין שירים לנגן";
        }
        if (songs.size() < 2) return "שיר אחד, אין מה לסדר";
        if (!sameSongOrder(songs, ordered)) return "";
        if (kind == 2) {
            java.util.Set<String> channels =
                    new java.util.HashSet<>();
            for (Song s : songs) {
                if (s != null && s.channel != null
                        && !s.channel.trim().isEmpty()) {
                    channels.add(s.channel.trim()
                            .toLowerCase());
                }
            }
            return channels.size() <= 1
                    ? "כל השירים מאותו זמר"
                    : "הרשימה כבר בתורות לפי זמר";
        }
        java.util.Set<Long> durations =
                new java.util.HashSet<>();
        for (Song s : songs) {
            if (s != null && s.durationSec > 0) {
                durations.add(s.durationSec);
            }
        }
        if (durations.size() < 2) {
            return "אין משכים שונים לסדר לפיהם";
        }
        return kind == 1 ? "הרשימה כבר מהארוך לקצר"
                : "הרשימה כבר מהקצר לארוך";
    }

    /** UI57.9: היסט סנכרון התעתיק לשיר אחד, כפי שהוא
     *  באמת נשמר (מוגבל ±30 שנ׳ כמו Logic.clampSyncOffset):
     *  עד עכשיו שני אריחי „סנכרון ±0.5“ היו עיוורים —
     *  ההיסט הנוכחי לא נראה בשום מסך, לא היה איפוס,
     *  ובאורח ההקשה שתקה (Store חוסם כתיבה) בלי סיבה.
     *  היסט חיובי = הכיתוב מתחלף מאוחר יותר (השורה
     *  נבחרת לפי pos-offset), שלילי = מוקדם יותר. */
    static double syncClamp(double sec) {
        if (Double.isNaN(sec) || Double.isInfinite(sec)) {
            return 0;
        }
        return Math.max(-30, Math.min(30, sec));
    }
    /** „+1.5 שנ׳“ / „−2 שנ׳“ / „ללא היסט“ — בלי 0 מדומה. */
    static String syncOffsetText(double sec) {
        double v = syncClamp(sec);
        double tenth = Math.round(Math.abs(v) * 10) / 10.0;
        if (tenth < 0.05) return "ללא היסט";
        String num = tenth == Math.floor(tenth)
                ? String.valueOf((long) tenth)
                : String.valueOf(tenth);
        return (v > 0 ? "+" : "−") + num + " שנ׳";
    }
    /** מצב כן לפני כל הקשה: היסט + מה הוא עושה לכיתוב. */
    static String syncOffsetStateText(double sec) {
        double v = syncClamp(sec);
        String dir = Math.abs(v) < 0.05
                ? "הכיתוב בזמן המקורי"
                : v > 0 ? "הכיתוב מאוחר יותר"
                        : "הכיתוב מוקדם יותר";
        return "היסט נוכחי: " + syncOffsetText(v)
                + " · " + dir;
    }
    /** כיוון צעד במילים של המשתמש, לא רק סימן: + = מאוחר. */
    static String syncStepLabel(double step) {
        return step > 0 ? "כיתוב מאוחר יותר"
                : "כיתוב מוקדם יותר";
    }
    /** סיבה כנה לפני הקשה לצעד סנכרון, "" כשאפשר:
     *  אורח (כתיבה חסומה ב־Store), בלי מילים, או גבול. */
    static String syncStepUnavailable(double cur, double step,
            boolean guest, boolean hasLines) {
        if (guest) return "במצב אורח סנכרון לא נשמר";
        if (!hasLines) return "עוד אין מילים לשיר הזה";
        double v = syncClamp(cur);
        if (step > 0 && v >= 30) {
            return "ההיסט כבר במקסימום 30 שנ׳";
        }
        if (step < 0 && v <= -30) {
            return "ההיסט כבר במינימום −30 שנ׳";
        }
        return "";
    }
    /** איפוס דהוי־קריא עם סיבה כשכבר מאופס/אורח/בלי
     *  מילים — לא נעלם מהדיאלוג. */
    static String syncResetUnavailable(double cur,
            boolean guest, boolean hasLines) {
        if (guest) return "במצב אורח סנכרון לא נשמר";
        if (!hasLines) return "עוד אין מילים לשיר הזה";
        if (Math.abs(syncClamp(cur)) < 0.05) {
            return "הסנכרון כבר מאופס";
        }
        return "";
    }

    /** טיימר שינה נגיש באמת: עד עכשיו האריח היה
     *  „טיימר שינה“ עיוור בלי מצב, הדיאלוג מהנגן הציע
     *  רק דקות בלי ✓ על הנבחר ובלי זמן נותר, ומצבי
     *  סוף־שיר/סוף־תור (Store.sleepMode) חיו רק
     *  בהגדרות — מהנגן אי אפשר היה לראות או לבחור
     *  אותם, ובחירת דקות כשהמצב החכם פעיל התחברה
     *  אליו בשקט. קוד אפשרות: 0 כבוי, 15/30/45/60
     *  דקות, 101 סוף השיר, 102 סוף התור. בחירה
     *  בדיאלוג היא בדיוק אפשרות אחת; שילוב שנקבע
     *  בהגדרות מוצג כן כמות שהוא. */
    static final int SLEEP_OFF = 0;
    static final int SLEEP_END_SONG = 101;
    static final int SLEEP_END_QUEUE = 102;
    static int sleepMinutesSane(int minutes) {
        return Math.max(0, Math.min(600, minutes));
    }
    static int sleepModeSane(int mode) {
        return mode == 1 || mode == 2 ? mode : 0;
    }
    /** „כבוי“/„30 דקות“/„סוף השיר“/שילוב כן מההגדרות. */
    static String sleepValueText(int minutes, int mode) {
        int m = sleepMinutesSane(minutes);
        int md = sleepModeSane(mode);
        if (m == 0 && md == 0) return "כבוי";
        StringBuilder b = new StringBuilder();
        if (m > 0) b.append(m).append(" דקות");
        if (md > 0) {
            if (b.length() > 0) b.append(" · ");
            b.append(md == 1 ? "סוף השיר" : "סוף התור");
        }
        return b.toString();
    }
    /** ערך קצר לאריח עצמו, בלי לחתוך את המצב. */
    static String sleepShortValueText(int minutes, int mode) {
        int m = sleepMinutesSane(minutes);
        int md = sleepModeSane(mode);
        if (m == 0 && md == 0) return "כבוי";
        StringBuilder b = new StringBuilder();
        if (m > 0) b.append(m).append(" דק׳");
        if (md > 0) {
            if (b.length() > 0) b.append("+");
            b.append(md == 1 ? "סוף שיר" : "סוף תור");
        }
        return b.toString();
    }
    /** תווית אריח חיה: המצב האמיתי לפני ההקשה. */
    static String sleepTileLabel(int minutes, int mode) {
        return "טיימר שינה: " + sleepValueText(minutes, mode);
    }
    /** שעון דקות:שניות לזמן נותר, בלי 0:00 מדומה. */
    static String sleepClockText(long sec) {
        if (sec <= 0) return "";
        return (sec / 60) + ":"
                + String.format("%02d", sec % 60);
    }
    /** מצב כן לפני כל הקשה: מה פעיל ומתי יעצור.
     *  remainingSec>0 רק כשהספירה באמת רצה. */
    static String sleepStateText(int minutes, int mode,
            long remainingSec) {
        int m = sleepMinutesSane(minutes);
        int md = sleepModeSane(mode);
        if (m == 0 && md == 0) {
            return "טיימר שינה: כבוי · הניגון ממשיך כרגיל";
        }
        StringBuilder b = new StringBuilder("טיימר שינה: ")
                .append(sleepValueText(m, md));
        if (m > 0) {
            b.append(remainingSec > 0
                    ? " · עוצר בעוד "
                            + sleepClockText(remainingSec)
                    : " · הספירה תתחיל עם הניגון");
        }
        if (md == 1) b.append(" · עוצר בסוף השיר");
        if (md == 2) b.append(" · עוצר בסוף התור");
        return b.toString();
    }
    static String sleepOptionLabel(int code) {
        if (code == SLEEP_END_SONG) return "עצור בסוף השיר";
        if (code == SLEEP_END_QUEUE) return "עצור בסוף התור";
        if (code > 0) return sleepMinutesSane(code) + " דקות";
        return "כבוי";
    }
    /** נבחר בדיוק כמות שהוא, בלי רכיב שני מההגדרות. */
    static boolean sleepOptionSelected(int code,
            int minutes, int mode) {
        int m = sleepMinutesSane(minutes);
        int md = sleepModeSane(mode);
        if (code == SLEEP_END_SONG) return m == 0 && md == 1;
        if (code == SLEEP_END_QUEUE) return m == 0 && md == 2;
        if (code > 0) return m == code && md == 0;
        return m == 0 && md == 0;
    }
    /** סיבה כנה לפני הקשה: כבר נבחר = דהוי־קריא
     *  עם סיבה, לא הקשה שקטה שלא משנה כלום. */
    static String sleepOptionUnavailable(int code,
            int minutes, int mode) {
        return sleepOptionSelected(code, minutes, mode)
                ? "כבר נבחר" : "";
    }
    /** יעד חי לפני ההקשה: מתי באמת יעצור, לפי
     *  השיר/התור הנוכחיים. queueLeft כולל את
     *  הנוכחי; בלי תור סוף־תור הוא סוף השיר הזה
     *  (Logic.sleepStopAtSongEnd), ונאמר כן. */
    static String sleepOptionTargetText(int code,
            int queueLeft, long songLeftSec) {
        if (code == SLEEP_END_SONG) {
            return songLeftSec > 0
                    ? "עוצר בסוף השיר · נשארו "
                            + sleepClockText(songLeftSec)
                    : "עוצר בסוף השיר";
        }
        if (code == SLEEP_END_QUEUE) {
            if (queueLeft > 1) {
                return "עוצר בסוף התור · נשארו "
                        + queueLeft + " שירים בתור";
            }
            return queueLeft == 1
                    ? "זה השיר האחרון בתור"
                    : "אין תור — עוצר בסוף השיר הזה";
        }
        if (code > 0) {
            return "עוצר בעוד " + sleepMinutesSane(code)
                    + " דקות";
        }
        return "הניגון ממשיך כרגיל";
    }

    /** UI58.1: מהירות נגישה באמת — קודם שני אריחים
     *  („מהירות: מהירות ×1.25“ בכפילות ו„האטה
     *  לתרגול“) סובבו בעיוורון על אותו ערך: בלי
     *  בחירה ישירה, בלי ✓, בלי לדעת מה ההקשה הבאה
     *  תעשה, וחלק מהמהירויות לא נגישות מכל אריח.
     *  המחרוזות „האטה מדורגת לתרגול“/„מהירות רגילה“
     *  היו מתורגמות בלי שום מסך. כאן מצב/אפשרות/יעד
     *  טהורים לדיאלוג דק אחד. טווח כן כמו Store:
     *  0.25–2, ערך פגום חוזר ל־×1. */
    static float speedSane(float speed) {
        if (!Float.isFinite(speed)) return 1f;
        return Math.max(0.25f, Math.min(2f, speed));
    }
    /** „×1“/„×0.75“/„×0.6“ — בלי אפסים מיותרים. */
    static String speedValueText(float speed) {
        float s = speedSane(speed);
        String num = String.format(java.util.Locale.US,
                "%.2f", s);
        if (num.contains(".")) {
            num = num.replaceAll("0+$", "")
                    .replaceAll("\\.$", "");
        }
        return "×" + num;
    }
    /** תווית אריח חיה בלי כפילות: „מהירות: ×0.75“. */
    static String speedTileLabel(float speed) {
        return "מהירות: " + speedValueText(speed);
    }
    /** סוג המהירות במילים: תרגול/רגילה/מוגברת. */
    static String speedKindText(float speed) {
        float s = speedSane(speed);
        if (s < 0.995f) return "האטה לתרגול";
        if (s > 1.005f) return "מהירות מוגברת";
        return "מהירות רגילה";
    }
    /** האם הערך הוא אחת האפשרויות בדיאלוג. */
    static boolean speedIsChoice(float speed) {
        float s = speedSane(speed);
        for (float c : Logic.SPEED_CHOICES) {
            if (Math.abs(c - s) < 0.005f) return true;
        }
        return false;
    }
    static boolean speedOptionSelected(float option,
            float current) {
        return Math.abs(speedSane(option)
                - speedSane(current)) < 0.005f;
    }
    /** סיבה כנה לפני הקשה: כבר נבחר = דהוי־קריא. */
    static String speedOptionUnavailable(float option,
            float current) {
        return speedOptionSelected(option, current)
                ? "כבר נבחר" : "";
    }
    static String speedOptionLabel(float option) {
        return Math.abs(speedSane(option) - 1f) < 0.005f
                ? "×1 · רגילה" : speedValueText(option);
    }
    /** שעון לזמן־שיר, כולל שעות בשיר ארוך. */
    static String speedClockText(long sec) {
        if (sec <= 0) return "";
        if (sec < 3600) return sleepClockText(sec);
        return (sec / 3600) + ":"
                + String.format("%02d", (sec % 3600) / 60)
                + ":" + String.format("%02d", sec % 60);
    }
    /** יעד חי לפני ההקשה: מתי השיר באמת ייגמר
     *  במהירות הזו, לפי הזמן שנשאר בו עכשיו.
     *  בלי משך ידוע — רק סוג המהירות, בלי ניחוש. */
    static String speedOptionTargetText(float option,
            long songLeftSec) {
        float s = speedSane(option);
        if (songLeftSec > 0) {
            long realLeft = Math.max(1,
                    Math.round(songLeftSec / s));
            return "ייגמר בעוד ~" + speedClockText(realLeft);
        }
        return speedKindText(s);
    }
    /** מצב כן בראש הדיאלוג: מהירות נוכחית, סוגה,
     *  ומתי השיר ייגמר בה. songLeftSec<=0 = לא ידוע. */
    static String speedStateText(float current,
            long songLeftSec) {
        float s = speedSane(current);
        StringBuilder b = new StringBuilder(
                "מהירות נוכחית: ").append(speedValueText(s))
                .append(" · ").append(speedKindText(s));
        if (songLeftSec > 0) {
            b.append(" · נשארו ")
                    .append(speedClockText(songLeftSec))
                    .append(" · ")
                    .append(speedOptionTargetText(s,
                            songLeftSec));
        }
        return b.toString();
    }

    /** UI58.2: מראה הנגן נגיש באמת — קודם ארבעה
     *  אריחים מפוזרים סובבו/התהפכו בעיוורון:
     *  „א גודל כיתוב: N“ סובב 18/22/26/30 וערך
     *  מהגדרות (14–34) שאינו ברשימה התאפס בשקט
     *  ל־22 בהקשה הבאה, „מצב נגן“ סובב רגיל/במה/
     *  נהיגה בלי לדעת מה הבא ובלי הסבר לפני הקשה,
     *  וכיתוב חזק ומצב מיקוד חיו באריחים נפרדים.
     *  כאן מצב/אפשרות/הסבר טהורים לדיאלוג דק אחד.
     *  ההסברים כנים לפי הקוד: במה = כיתוב גדול
     *  (Logic.captionSizeSp) + מסך דלוק, נהיגה =
     *  בקרים גדולים בלי תפריט/שורות/הקלדה + מסך
     *  דלוק, רגיל = כיתוב קטן רץ למעלה. טווח כן
     *  כמו Store: מצב 0–2, גודל 14–34. */
    static int playerModeSane(int mode) {
        return mode == 1 || mode == 2 ? mode : 0;
    }
    static int captionSizeSane(int sp) {
        return Math.max(14, Math.min(34, sp));
    }
    /** האם הגודל הוא אחת האפשרויות בדיאלוג. */
    static boolean captionSizeIsChoice(int sp) {
        for (int c : Logic.CAPTION_SIZES) {
            if (c == sp) return true;
        }
        return false;
    }
    /** תווית אריח חיה: „מראה הנגן: רגיל · כיתוב
     *  22“, עם חזק/מיקוד רק כשהם באמת פעילים. */
    static String playerLookTileLabel(int mode, int size,
            boolean strong, boolean focus) {
        StringBuilder b = new StringBuilder("מראה הנגן: ")
                .append(Logic.PLAYER_MODES[
                        playerModeSane(mode)])
                .append(" · כיתוב ")
                .append(captionSizeSane(size));
        if (strong) b.append(" · כיתוב חזק");
        if (focus) b.append(" · מצב מיקוד");
        return b.toString();
    }
    /** ערך קצר לאריח עצמו, בלי לחתוך את המצב. */
    static String playerLookTileDisplay(int mode, int size,
            boolean strong, boolean focus) {
        StringBuilder b = new StringBuilder("א מראה: ")
                .append(Logic.PLAYER_MODES[
                        playerModeSane(mode)])
                .append(" · כיתוב ")
                .append(captionSizeSane(size));
        if (strong) b.append(" · חזק");
        if (focus) b.append(" · מיקוד");
        return b.toString();
    }
    /** מצב כן בראש הדיאלוג: מצב, גודל, חזק ומיקוד
     *  — גם כבויים נאמרים, לא רק פעילים. */
    static String playerLookStateText(int mode, int size,
            boolean strong, boolean focus) {
        return "מראה נוכחי: "
                + Logic.PLAYER_MODES[playerModeSane(mode)]
                + " · גודל כיתוב " + captionSizeSane(size)
                + " · " + (strong ? "כיתוב חזק פעיל"
                        : "כיתוב חזק כבוי")
                + " · " + (focus ? "מצב מיקוד פעיל"
                        : "מצב מיקוד כבוי");
    }
    /** הסבר כן לפני הקשה, רק מה שהקוד באמת עושה. */
    static String playerModeExplain(int mode) {
        switch (playerModeSane(mode)) {
            case 1:
                return "תעתיק גדול, המסך נשאר דלוק";
            case 2:
                return "כפתורים גדולים, בלי הקלדה"
                        + " ובלי תפריט, המסך נשאר דלוק";
            default:
                return "כיתוב קטן רץ למעלה";
        }
    }
    static String playerModeOptionLabel(int mode) {
        return Logic.PLAYER_MODES[playerModeSane(mode)]
                + " — " + playerModeExplain(mode);
    }
    static boolean playerModeSelected(int option,
            int current) {
        return playerModeSane(option)
                == playerModeSane(current);
    }
    /** סיבה כנה לפני הקשה: כבר נבחר = דהוי־קריא. */
    static String playerModeUnavailable(int option,
            int current) {
        return playerModeSelected(option, current)
                ? "כבר נבחר" : "";
    }
    static boolean captionSizeSelected(int option,
            int current) {
        return captionSizeSane(option)
                == captionSizeSane(current);
    }
    static String captionSizeUnavailable(int option,
            int current) {
        return captionSizeSelected(option, current)
                ? "כבר נבחר" : "";
    }
    static String captionSizeOptionLabel(int sp) {
        return String.valueOf(captionSizeSane(sp));
    }
    /** מתגים עם הסבר כן על השורה עצמה. */
    static String strongCaptionOptionLabel() {
        return "כיתוב חזק וקריא — לבן על שחור,"
                + " גם באור חזק";
    }
    static String focusModeOptionLabel() {
        return "מצב מיקוד — בלי עומס מול העיניים";
    }

    /** UI58.3: לולאת שורה וחזרותיה נגישות באמת —
     *  קודם שני אריחים: „↺ לולאת שורה: פעיל“ בלי
     *  איזו שורה וכמה נשאר, ו„חזרות שורה: N“ שסובב
     *  בעיוורון 0(ללא הגבלה)→2→3→5→10→0, בלי
     *  בחירה ישירה ובלי ✓, וערך שמור שאינו ברשימה
     *  (1/4/6–9, Store מתיר 0–10) התאפס בשקט
     *  לללא־הגבלה בהקשה הבאה. גם לא היה ברור אם N
     *  הוא חזרות נוספות או סך הכול: לפי
     *  Logic.shouldLoopAgain המספר הוא סך הפעמים
     *  שהשורה נשמעת (2 = חזרה אחת), ושינוי המספר
     *  כשהלולאה כבויה לא הראה שום דבר. כאן מצב/
     *  אפשרות/יעד טהורים לדיאלוג דק אחד. טווח כן
     *  כמו Store: 0–10, ו־0 = ללא הגבלה. */
    static int lineRepeatSane(int limit) {
        return Math.max(0, Math.min(10, limit));
    }
    /** האם הערך הוא אחת האפשרויות בדיאלוג. */
    static boolean lineRepeatIsChoice(int limit) {
        for (int c : Logic.LINE_REPEAT_LIMITS) {
            if (c == limit) return true;
        }
        return false;
    }
    /** הערך במילים כנים: סך הכול, לא חזרות נוספות. */
    static String lineRepeatValueText(int limit) {
        int v = lineRepeatSane(limit);
        if (v == 0) return "ללא הגבלה";
        if (v == 1) return "פעם אחת בסך הכול";
        return v + " פעמים בסך הכול";
    }
    static String lineRepeatOptionLabel(int limit) {
        return lineRepeatValueText(limit);
    }
    /** הסבר כן לפני הקשה: כמה חזרות המספר באמת
     *  נותן, ומה קורה בללא־הגבלה/פעם־אחת. */
    static String lineRepeatOptionExplain(int limit) {
        int v = lineRepeatSane(limit);
        if (v == 0) {
            return "ללא הגבלה — עד שתכבה את הלולאה";
        }
        if (v == 1) {
            return "פעם אחת בסך הכול — בלי חזרה";
        }
        if (v == 2) {
            return "2 פעמים בסך הכול — חזרה אחת";
        }
        return v + " פעמים בסך הכול — "
                + (v - 1) + " חזרות";
    }
    static boolean lineRepeatSelected(int option,
            int current) {
        return lineRepeatSane(option)
                == lineRepeatSane(current);
    }
    /** סיבה כנה לפני הקשה: כבר נבחר = דהוי־קריא. */
    static String lineRepeatUnavailable(int option,
            int current) {
        return lineRepeatSelected(option, current)
                ? "כבר נבחר" : "";
    }
    /** חזרות שנשארו מהמקום הזה: ‎-1 = ללא הגבלה,
     *  0 = זו הפעם האחרונה. done = חזרות שכבר נעשו. */
    static int lineRepeatRemaining(int limit, int done) {
        int v = lineRepeatSane(limit);
        if (v == 0) return -1;
        return Math.max(0, v - 1 - Math.max(0, done));
    }
    static String lineRepeatRemainingText(int limit,
            int done) {
        int left = lineRepeatRemaining(limit, done);
        if (left < 0) return "ללא הגבלה";
        if (left == 0) return "זו הפעם האחרונה";
        if (left == 1) return "נשארה חזרה אחת";
        return "נשארו " + left + " חזרות";
    }
    /** תווית אריח חיה: כבויה עם המספר שנבחר, או
     *  פעילה עם השורה וכמה חזרות נשארו בה. */
    static String lineLoopTileLabel(int loopLine,
            int limit, int done) {
        int v = lineRepeatSane(limit);
        if (loopLine < 0) {
            return "לולאת שורה: כבויה · "
                    + (v == 0 ? "ללא הגבלה"
                            : v == 1 ? "פעם אחת"
                            : v + " פעמים");
        }
        int left = lineRepeatRemaining(v, done);
        return "לולאת שורה: שורה " + (loopLine + 1)
                + " · " + (left < 0 ? "ללא הגבלה"
                        : left == 0 ? "פעם אחרונה"
                        : left == 1 ? "נשארה חזרה אחת"
                        : "נשארו " + left + " חזרות");
    }
    /** ערך קצר לאריח עצמו, בלי לחתוך את המצב. */
    static String lineLoopTileDisplay(int loopLine,
            int limit, int done) {
        int v = lineRepeatSane(limit);
        if (loopLine < 0) {
            return "↺ לולאה כבויה · "
                    + (v == 0 ? "∞" : v + "×");
        }
        int left = lineRepeatRemaining(v, done);
        return "↺ לולאה שורה " + (loopLine + 1)
                + " · " + (left < 0 ? "∞"
                        : left == 0 ? "אחרונה"
                        : "עוד " + left);
    }
    /** מצב כן בראש הדיאלוג: פעילה על איזו שורה וכמה
     *  נשאר, או כבויה עם השורה הנוכחית והמספר. */
    static String lineLoopStateText(int loopLine,
            int currentLine, int limit, int done) {
        int v = lineRepeatSane(limit);
        if (loopLine >= 0) {
            if (v == 0) {
                return "לולאה פעילה על שורה "
                        + (loopLine + 1)
                        + " · ללא הגבלה — עד שתכבה";
            }
            return "לולאה פעילה על שורה "
                    + (loopLine + 1) + " · "
                    + lineRepeatRemainingText(v, done)
                    + " · " + lineRepeatValueText(v);
        }
        return "לולאה כבויה · "
                + (currentLine >= 0
                        ? "השורה הנוכחית "
                                + (currentLine + 1)
                        : "עוד אין שורה נוכחית")
                + " · חזרות: " + lineRepeatValueText(v);
    }
    /** כפתור ההפעלה/כיבוי עם היעד האמיתי לפני הקשה. */
    static String lineLoopToggleLabel(int loopLine,
            int currentLine) {
        if (loopLine >= 0) {
            return "כבה את הלולאה (שורה "
                    + (loopLine + 1) + ")";
        }
        return currentLine >= 0
                ? "הפעל לולאה על שורה "
                        + (currentLine + 1)
                : "הפעל לולאה על השורה הנוכחית";
    }
    /** סיבה כנה לפני הקשה: כיבוי תמיד עובד, הפעלה
     *  צריכה שורה נוכחית; בחירת מספר עובדת גם בלי. */
    static String lineLoopToggleUnavailable(int loopLine,
            int currentLine) {
        return loopLine < 0 && currentLine < 0
                ? "עוד אין שורה נוכחית ללולאה" : "";
    }

    /** UI58.4: לולאת A-B נגישה באמת — קודם אריח אחד
     *  סובב בעיוורון סמן A כאן→סמן B כאן→לולאה
     *  (נקה), בלי לדעת לפני הקשה מה יקרה, בלי סימון
     *  A מחדש, בלי ניקוי A בלבד, בלי קפיצה ל־A ובלי
     *  אורך קטע; ובכשר בלי קובץ מקומי הקשה מחקה
     *  מצב קיים בשקט עם טוסט. כאן מצב/יעד/סיבה
     *  טהורים לדיאלוג דק אחד. תקף בדיוק כמו
     *  Logic.validAb: B אחרי A ביותר משנייה אחת.
     *  ניקוי A בלבד משאיר את B (ולהפך), ולכן גם
     *  „B מחכה ל־A“ הוא מצב כן שמוצג כמו שהוא.
     *  canMark = נגן רגיל או קובץ מקומי; קפיצה
     *  וניקוי עובדים גם בלעדיו, בלי מחיקה שקטה. */
    static double abLoopSaneMark(double sec) {
        return Double.isFinite(sec) && sec >= 0 ? sec : -1;
    }
    static double abLoopSanePos(double sec) {
        return Double.isFinite(sec) ? Math.max(0, sec) : 0;
    }
    static boolean abLoopHasA(double a) {
        return abLoopSaneMark(a) >= 0;
    }
    static boolean abLoopHasB(double b) {
        return abLoopSaneMark(b) >= 0;
    }
    static boolean abLoopOn(double a, double b) {
        return Logic.validAb(abLoopSaneMark(a),
                abLoopSaneMark(b));
    }
    /** אורך קטע בשניות, או ‎-1 כשאין לולאה פעילה. */
    static double abLoopLengthSec(double a, double b) {
        return abLoopOn(a, b) ? b - a : -1;
    }
    /** „15 שנ׳“/„1.2 שנ׳“ — קצר בדיוק, ארוך מעוגל. */
    static String abLoopSpanText(double sec) {
        if (!Double.isFinite(sec) || sec <= 0) return "";
        if (sec >= 9.95) {
            return Math.round(sec) + " שנ׳";
        }
        String num = String.format(java.util.Locale.US,
                "%.1f", sec);
        if (num.endsWith(".0")) {
            num = num.substring(0, num.length() - 2);
        }
        return num + " שנ׳";
    }
    static String abLoopLengthText(double a, double b) {
        return abLoopSpanText(abLoopLengthSec(a, b));
    }
    /** תווית אריח חיה: כבויה, A/B מחכה, או קטע
     *  פעיל עם הזמנים ואורכו לפני ההקשה. */
    static String abLoopTileLabel(double a, double b) {
        double ma = abLoopSaneMark(a);
        double mb = abLoopSaneMark(b);
        if (abLoopOn(ma, mb)) {
            return "לולאת A-B: " + Logic.formatTime(ma)
                    + " ← " + Logic.formatTime(mb)
                    + " · " + abLoopLengthText(ma, mb);
        }
        if (ma >= 0 && mb >= 0) {
            return "לולאת A-B: A " + Logic.formatTime(ma)
                    + " · B " + Logic.formatTime(mb)
                    + " · כבויה";
        }
        if (ma >= 0) {
            return "לולאת A-B: A " + Logic.formatTime(ma)
                    + " · מחכה ל-B";
        }
        if (mb >= 0) {
            return "לולאת A-B: B " + Logic.formatTime(mb)
                    + " · מחכה ל-A";
        }
        return "לולאת A-B: כבויה";
    }
    /** ערך קצר לאריח עצמו, בלי לחתוך את המצב. */
    static String abLoopTileDisplay(double a, double b) {
        double ma = abLoopSaneMark(a);
        double mb = abLoopSaneMark(b);
        if (abLoopOn(ma, mb)) {
            return "◈ " + Logic.formatTime(ma)
                    + " ← " + Logic.formatTime(mb)
                    + " · " + abLoopLengthText(ma, mb);
        }
        if (ma >= 0 && mb >= 0) {
            return "◈ A " + Logic.formatTime(ma)
                    + " · B " + Logic.formatTime(mb)
                    + " · כבויה";
        }
        if (ma >= 0) {
            return "◈ A " + Logic.formatTime(ma)
                    + " · מחכה ל-B";
        }
        if (mb >= 0) {
            return "◈ B " + Logic.formatTime(mb)
                    + " · מחכה ל-A";
        }
        return "◈ A-B: כבויה";
    }
    /** מצב כן בראש הדיאלוג: מה מסומן, מה חסר, מה
     *  אורך הקטע ומה קורה בהגעה ל־B. בלי canMark
     *  נאמר כן שסימון חדש לא זמין כאן. */
    static String abLoopStateText(double a, double b,
            boolean canMark) {
        double ma = abLoopSaneMark(a);
        double mb = abLoopSaneMark(b);
        String state;
        if (abLoopOn(ma, mb)) {
            state = "לולאת A-B פעילה"
                    + " · A " + Logic.formatTime(ma)
                    + " · B " + Logic.formatTime(mb)
                    + " · קטע של " + abLoopLengthText(ma, mb)
                    + " · בהגעה ל-B חוזרים ל-A";
        } else if (ma >= 0 && mb >= 0) {
            state = "A ו-B מסומנים אבל הלולאה לא פעילה"
                    + " · B צריך להיות אחרי A"
                    + " ביותר משנייה אחת";
        } else if (ma >= 0) {
            state = "סומן A ב־" + Logic.formatTime(ma)
                    + " · מחכה ל-B"
                    + " · סמן B אחרי A ביותר משנייה אחת";
        } else if (mb >= 0) {
            state = "סומן B ב־" + Logic.formatTime(mb)
                    + " · מחכה ל-A"
                    + " · סמן A לפני B ביותר משנייה אחת";
        } else {
            state = "לולאת A-B כבויה"
                    + " · סמן A בתחילת הקטע ו־B בסופו,"
                    + " והוא יחזור בלולאה";
        }
        if (!canMark) {
            state += " · לולאת A-B זמינה בנגן הרגיל"
                    + " או בקובץ מקומי";
        }
        return state;
    }
    /** יעד חי לפני הקשה: המיקום עכשיו והשורה שלו,
     *  אם יש שורה. line<0 = עוד אין שורה נוכחית. */
    static String abLoopNowText(double pos, int line,
            double lineTime) {
        String now = "עכשיו "
                + Logic.formatTime(abLoopSanePos(pos));
        if (line < 0) {
            return now + " · עוד אין שורה נוכחית";
        }
        return now + " · שורה " + (line + 1)
                + " · תחילת השורה "
                + Logic.formatTime(abLoopSanePos(lineTime));
    }
    /** סיבות כנות לפני הקשה. סימון חדש צריך נגן
     *  רגיל/קובץ מקומי; קפיצה וניקוי לא, ולכן מצב
     *  קיים לא נמחק בשקט בהקשה בכשר. */
    static String abLoopMarkAUnavailable(boolean canMark,
            double pos, double b) {
        if (!canMark) {
            return "לולאת A-B זמינה בנגן הרגיל"
                    + " או בקובץ מקומי";
        }
        double mb = abLoopSaneMark(b);
        if (mb >= 0
                && !Logic.validAb(abLoopSanePos(pos), mb)) {
            return "A צריך להיות לפני B ביותר"
                    + " משנייה אחת (B ב־"
                    + Logic.formatTime(mb) + ")";
        }
        return "";
    }
    static String abLoopMarkBUnavailable(boolean canMark,
            double pos, double a) {
        if (!canMark) {
            return "לולאת A-B זמינה בנגן הרגיל"
                    + " או בקובץ מקומי";
        }
        double ma = abLoopSaneMark(a);
        if (ma < 0) return "סמן קודם את A";
        if (!Logic.validAb(ma, abLoopSanePos(pos))) {
            return "B צריך להיות אחרי A ביותר"
                    + " משנייה אחת (A ב־"
                    + Logic.formatTime(ma) + ")";
        }
        return "";
    }
    static String abLoopJumpAUnavailable(double a) {
        return abLoopHasA(a) ? "" : "אין A לקפוץ אליו";
    }
    static String abLoopClearAUnavailable(double a) {
        return abLoopHasA(a) ? "" : "אין A לנקות";
    }
    static String abLoopClearBUnavailable(double b) {
        return abLoopHasB(b) ? "" : "אין B לנקות";
    }
    static String abLoopClearABUnavailable(double a,
            double b) {
        return abLoopHasA(a) || abLoopHasB(b) ? ""
                : "כבר נקי — אין A או B";
    }
    /** יעד כן לכל כפתור לפני ההקשה: לאן הסימון
     *  ילך, איזה קטע ייווצר, ומה יישאר אחרי ניקוי. */
    static String abLoopMarkATarget(double pos, double a,
            double b) {
        double p = abLoopSanePos(pos);
        double mb = abLoopSaneMark(b);
        String target = (abLoopHasA(a)
                ? "A יסומן מחדש ב־" : "A יסומן ב־")
                + Logic.formatTime(p);
        if (mb >= 0 && Logic.validAb(p, mb)) {
            target += " · קטע של "
                    + abLoopSpanText(mb - p)
                    + " עד B ב־" + Logic.formatTime(mb);
        } else if (mb < 0) {
            target += " · אחר כך סמן B";
        }
        return target;
    }
    static String abLoopMarkBTarget(double pos, double a,
            double b) {
        double p = abLoopSanePos(pos);
        double ma = abLoopSaneMark(a);
        String target = (abLoopHasB(b)
                ? "B יסומן מחדש ב־" : "B יסומן ב־")
                + Logic.formatTime(p);
        if (ma >= 0 && Logic.validAb(ma, p)) {
            target += " · קטע של "
                    + abLoopSpanText(p - ma)
                    + " מ-A ב־" + Logic.formatTime(ma)
                    + " · בהגעה ל-B חוזרים ל-A";
        } else if (ma < 0) {
            target += " · אחר כך סמן A";
        }
        return target;
    }
    static String abLoopJumpATarget(double a, double b) {
        double ma = abLoopSaneMark(a);
        if (ma < 0) return "";
        return "קפיצה ל-A ב־" + Logic.formatTime(ma)
                + (abLoopOn(ma, b)
                        ? " · הלולאה נשארת פעילה" : "");
    }
    static String abLoopClearATarget(double a, double b) {
        double ma = abLoopSaneMark(a);
        if (ma < 0) return "";
        double mb = abLoopSaneMark(b);
        return "מחיקת A ב־" + Logic.formatTime(ma)
                + (mb >= 0
                        ? " · B יישאר ב־"
                                + Logic.formatTime(mb)
                        : " · הלולאה תהיה כבויה");
    }
    static String abLoopClearBTarget(double a, double b) {
        double mb = abLoopSaneMark(b);
        if (mb < 0) return "";
        double ma = abLoopSaneMark(a);
        return "מחיקת B ב־" + Logic.formatTime(mb)
                + (ma >= 0
                        ? " · A יישאר ב־"
                                + Logic.formatTime(ma)
                        : " · הלולאה תהיה כבויה");
    }
    static String abLoopClearABTarget(double a, double b) {
        if (abLoopHasA(a) && abLoopHasB(b)) {
            return "מחיקת A ו-B · הלולאה תהיה כבויה";
        }
        if (abLoopHasA(a)) return abLoopClearATarget(a, -1);
        if (abLoopHasB(b)) return abLoopClearBTarget(-1, b);
        return "";
    }

    /** UI58.5: חזרה וערבוב נגישים באמת — קודם שני
     *  אייקונים קטנים בנגן: ↻ סובב בעיוורון כבוי→
     *  שיר→תור→כבוי בלי בחירה ישירה ובלי לדעת מה
     *  ההקשה הבאה תעשה, ו־⇄ התהפך בלי הסבר מה
     *  יקרה בסוף השיר; בתפריט לא היה להם אריח כלל.
     *  גם לא נאמר כן: חזרה על השיר גוברת על
     *  עצור־אחרי־השיר ועל שינה בסוף שיר/תור אבל
     *  הבא ידני עדיין מתקדם, חזרה על התור פועלת
     *  רק בסוף התור ולא מגיעה לשם כל עוד ערבוב
     *  פעיל (הבא נבחר באקראי, לא לפי הסדר, ויכול
     *  לחזור שיר שכבר נשמע), ערבוב לא משנה תור של
     *  שיר אחד, נגינה אוטומטית כבויה עוצרת מעבר
     *  לבד, ובכשר בלי קובץ מקומי השיר לא מתחיל
     *  מחדש ולא עובר לבד בסופו (הבא ידני כן עובד
     *  לפי ערבוב/חזרה על התור). כאן מצב/יעד/סיבה
     *  טהורים לדיאלוג דק אחד ואריח חי אחד. טווח
     *  כן כמו Store: חזרה 0 כבויה, 1 שיר, 2 תור.
     *  canAuto = נגן רגיל או קובץ מקומי; localNext
     *  = יש קובץ מקומי הבא, והוא קודם לתור. */
    static int repeatModeSane(int mode) {
        return Math.max(0, Math.min(2, mode));
    }
    /** ערך חזרה קצר לאריח/מצב: כבויה/על השיר/תור. */
    static String repeatValueText(int mode) {
        switch (repeatModeSane(mode)) {
            case 1: return "על השיר";
            case 2: return "על התור";
            default: return "כבויה";
        }
    }
    /** תווית אריח חיה: שני המצבים לפני ההקשה. */
    static String repeatShuffleTileLabel(int mode,
            boolean shuffle) {
        return "חזרה וערבוב: " + repeatValueText(mode)
                + " · ערבוב " + (shuffle ? "פעיל" : "כבוי");
    }
    /** ערך קצר לאריח עצמו, בלי לחתוך את המצב. */
    static String repeatShuffleTileDisplay(int mode,
            boolean shuffle) {
        return "↻ " + repeatValueText(mode)
                + " · ⇄ " + (shuffle ? "פעיל" : "כבוי");
    }
    /** מקום כן בתור: יחיד/אין/מספר מתוך/גודל בלבד. */
    static String repeatShuffleQueueText(int queueIndex,
            int queueSize) {
        int size = Math.max(0, queueSize);
        if (size == 0) return "אין תור";
        if (size == 1) return "שיר יחיד בתור";
        if (queueIndex >= 0 && queueIndex < size) {
            return (queueIndex + 1)
                    + " מתוך " + size + " בתור";
        }
        return "תור של " + size + " שירים";
    }
    /** מה באמת יקרה בסוף השיר הזה בהגדרות האלה,
     *  לפי סדר הקוד: עצור־אחרי/שינה (אלא אם חזרה
     *  על השיר גוברת), חזרה על השיר, קובץ מקומי
     *  הבא, נגינה אוטומטית כבויה, ערבוב, הבא בתור,
     *  סוף תור. בלי canAuto אין מעבר לבד כלל. */
    static String repeatShuffleEndText(int mode,
            boolean shuffle, int queueIndex, int queueSize,
            boolean autoplay, boolean canAuto,
            boolean localNext, boolean stopAfter,
            int sleepMode) {
        int m = repeatModeSane(mode);
        int size = Math.max(0, queueSize);
        if (!canAuto) {
            return "בסוף השיר הניגון ייעצר כאן"
                    + " · מעבר לבד זמין בנגן הרגיל"
                    + " או בקובץ מקומי";
        }
        if (m != 1 && stopAfter) {
            return "בסוף השיר הניגון ייעצר"
                    + " (עצור־אחרי־השיר)";
        }
        if (m != 1 && sleepMode == 1) {
            return "בסוף השיר הניגון ייעצר"
                    + " (שינה בסוף השיר)";
        }
        if (m != 1 && sleepMode == 2
                && (size <= 0 || queueIndex >= size - 1)) {
            return "בסוף השיר הניגון ייעצר"
                    + " (שינה בסוף התור)";
        }
        if (m == 1) {
            String end = "בסוף השיר הוא יתחיל מחדש";
            if (stopAfter || sleepMode == 1
                    || sleepMode == 2) {
                end += " · חזרה על השיר גוברת על"
                        + " עצור־אחרי־השיר ושינה בסוף שיר/תור";
            }
            return end;
        }
        if (localNext) {
            return "בסוף הקובץ יעבור"
                    + " לקובץ המקומי הבא";
        }
        if (!autoplay) {
            return "נגינה אוטומטית כבויה"
                    + " — בסוף השיר לא יעבור לבד";
        }
        if (shuffle && size > 1) {
            String end = "בסוף השיר ייבחר שיר אחר"
                    + " באקראי מהתור";
            if (m == 2) {
                end += " · כל עוד ערבוב פעיל"
                        + " התור לא מגיע לסוף";
            }
            return end;
        }
        if (size <= 0) {
            return "אין תור — בסוף השיר הניגון ייעצר";
        }
        if (queueIndex < 0) {
            return "בסוף השיר יעבור"
                    + " לשיר הראשון בתור";
        }
        if (queueIndex < size - 1) {
            return "בסוף השיר יעבור לשיר הבא בתור";
        }
        if (m == 2) {
            return size == 1
                    ? "בסוף השיר הוא יתחיל מחדש"
                            + " (שיר יחיד בתור)"
                    : "בסוף השיר התור יתחיל מחדש"
                            + " מהשיר הראשון";
        }
        return size == 1
                ? "שיר יחיד בתור — בסופו הניגון ייעצר"
                : "זה השיר האחרון בתור"
                        + " — בסופו הניגון ייעצר";
    }
    /** מצב כן בראש הדיאלוג: חזרה, ערבוב, מקום
     *  בתור ומה יקרה בסוף השיר הזה. */
    static String repeatShuffleStateText(int mode,
            boolean shuffle, int queueIndex, int queueSize,
            boolean autoplay, boolean canAuto,
            boolean localNext, boolean stopAfter,
            int sleepMode) {
        return "חזרה: " + repeatValueText(mode)
                + " · ערבוב: " + (shuffle ? "פעיל" : "כבוי")
                + " · " + repeatShuffleQueueText(
                        queueIndex, queueSize)
                + " · " + repeatShuffleEndText(mode,
                        shuffle, queueIndex, queueSize,
                        autoplay, canAuto, localNext,
                        stopAfter, sleepMode);
    }
    /** אפשרות חזרה עם הסבר כן על השורה עצמה. */
    static String repeatOptionLabel(int mode) {
        switch (repeatModeSane(mode)) {
            case 1:
                return "חזרה על השיר"
                        + " — אותו שיר שוב ושוב";
            case 2:
                return "חזרה על התור"
                        + " — מההתחלה בסוף התור";
            default:
                return "חזרה כבויה"
                        + " — בלי לחזור על שיר או תור";
        }
    }
    /** אפשרות ערבוב עם הסבר כן על השורה עצמה. */
    static String shuffleOptionLabel(boolean on) {
        return on
                ? "ערבוב פעיל"
                        + " — שיר אחר באקראי מהתור"
                : "ערבוב כבוי — לפי סדר התור";
    }
    static boolean repeatOptionSelected(int option,
            int current) {
        return repeatModeSane(option)
                == repeatModeSane(current);
    }
    /** סיבה כנה לפני הקשה: כבר נבחר = דהוי־קריא. */
    static String repeatOptionUnavailable(int option,
            int current) {
        return repeatOptionSelected(option, current)
                ? "כבר נבחר" : "";
    }
    static boolean shuffleOptionSelected(boolean option,
            boolean current) {
        return option == current;
    }
    static String shuffleOptionUnavailable(boolean option,
            boolean current) {
        return shuffleOptionSelected(option, current)
                ? "כבר נבחר" : "";
    }
    /** יעד כן לפני הקשה: מה יקרה בסוף השיר אם
     *  בוחרים את החזרה הזו, עם הערבוב הנוכחי. */
    static String repeatOptionTarget(int option,
            boolean shuffle, int queueIndex, int queueSize,
            boolean autoplay, boolean canAuto,
            boolean localNext, boolean stopAfter,
            int sleepMode) {
        String end = repeatShuffleEndText(option, shuffle,
                queueIndex, queueSize, autoplay, canAuto,
                localNext, stopAfter, sleepMode);
        if (repeatModeSane(option) == 1) {
            end += " · הבא ידני עדיין מתקדם";
        }
        return end;
    }
    /** יעד כן לפני הקשה: מה יקרה בסוף השיר אם
     *  בוחרים את הערבוב הזה, עם החזרה הנוכחית.
     *  תור של שיר אחד/אין תור נאמר כן, והבחירה
     *  עדיין נשמרת לתור הבא. */
    static String shuffleOptionTarget(boolean on,
            int mode, int queueIndex, int queueSize,
            boolean autoplay, boolean canAuto,
            boolean localNext, boolean stopAfter,
            int sleepMode) {
        String end = repeatShuffleEndText(mode, on,
                queueIndex, queueSize, autoplay, canAuto,
                localNext, stopAfter, sleepMode);
        if (on && queueSize <= 0) {
            end += " · אין תור לערבב כרגע";
        } else if (on && queueSize == 1) {
            end += " · ערבוב לא משנה שיר יחיד";
        }
        return end;
    }

    /** UI58.6: איכות ורקע נגישים באמת, ברגיל בלבד —
     *  קודם שני אריחים עיוורים בתפריט הנגן: „▣ איכות
     *  תמונה“ סובב מקסימלית→מאוזנת→חסכונית בלי בחירה
     *  ישירה ובלי לדעת מה הבא, ו„ש▦ רקע אמנות הבא ·
     *  2560×1440“ קידם artShift בלי מספר רקע נוכחי,
     *  בלי אחורה ובלי איפוס לרקע של השיר. כאן מצב/
     *  יעד/סיבה טהורים לאריח חי אחד ולדיאלוג דק.
     *  ההסברים כנים לפי Logic.thumbUrls בלבד, בלי
     *  גדלים מומצאים: מקסימלית maxres ואם אין sd ואז
     *  hq, מאוזנת sd ואם אין hq, חסכונית hq ואם אין
     *  mq. תמונות שירים נטענות רק ברגיל ובלי חיסכון
     *  סוללה/נתונים (Logic.shouldLoadThumb), והרקע
     *  מוצג במשטח הנגן רק כשאין וידאו עליו ובלי
     *  חיסכון סוללה — כשלא נראה, נאמר כן לפני הקשה
     *  והבחירה עדיין נשמרת. ההיסט חל על כל השירים;
     *  איפוס מחזיר כל שיר לרקע שלו. בכשר אין אריח
     *  והדיאלוג לא נפתח, בלי שום אזכור תמונות/וידאו
     *  שם. טווח כן כמו Store: איכות 0–2, רקע
     *  0–575 מתוך Logic.ART_COUNT, מספר מוצג 1–576. */
    static int imageQualitySane(int quality) {
        return Math.max(0, Math.min(2, quality));
    }
    /** ערך איכות קצר לאריח/מצב. */
    static String imageQualityValueText(int quality) {
        switch (imageQualitySane(quality)) {
            case 1: return "מאוזנת";
            case 2: return "חסכונית";
            default: return "מקסימלית";
        }
    }
    /** אינדקס רקע תקין תמיד, גם מהיסט ישן/חריג. */
    static int artBackgroundIndexSane(int index) {
        return Math.floorMod(index, Logic.ART_COUNT);
    }
    /** מספר רקע לאדם: 1–576, לא אינדקס 0–575. */
    static int artBackgroundNumber(int index) {
        return artBackgroundIndexSane(index) + 1;
    }
    static String artBackgroundText(int index) {
        return "רקע " + artBackgroundNumber(index)
                + " מתוך " + Logic.ART_COUNT;
    }
    /** האם ההיסט הוא בדיוק הרקע של השיר עצמו,
     *  גם כשהיסט ישן הוא כפולה שלמה של 576. */
    static boolean artShiftIsSongBackground(int shift) {
        return Math.floorMod(shift, Logic.ART_COUNT) == 0;
    }
    /** היסט הבא/קודם מנורמל 0–575: אותו רקע בדיוק
     *  כמו +1/−1 בלי גבול, בלי לגדול לנצח ב־Store. */
    static int artShiftStepped(int shift, int delta) {
        return Math.floorMod(shift + delta,
                Logic.ART_COUNT);
    }
    /** יעד רקע קודם/הבא עם סיבוב בקצוות 1↔576. */
    static int artStepTargetIndex(int index, boolean next) {
        return artBackgroundIndexSane(index + (next ? 1 : -1));
    }
    /** תווית אריח חיה: איכות ומספר רקע לפני ההקשה. */
    static String imageArtTileLabel(int quality,
            int artIndex) {
        return "איכות ורקע: "
                + imageQualityValueText(quality)
                + " · " + artBackgroundText(artIndex);
    }
    /** ערך קצר לאריח עצמו, בלי לחתוך את המצב. */
    static String imageArtTileDisplay(int quality,
            int artIndex) {
        return "▣ " + imageQualityValueText(quality)
                + " · ▦ " + artBackgroundNumber(artIndex)
                + "/" + Logic.ART_COUNT;
    }
    /** למה הרקע לא נראה כרגע, או "" כשהוא נראה:
     *  חיסכון סוללה מסתיר אותו, וידאו על המשטח
     *  מחליף אותו. הבחירה נשמרת בשני המקרים. */
    static String artVisibilityNote(boolean batterySaver,
            boolean videoShowing) {
        if (batterySaver) {
            return "חיסכון סוללה פעיל — הרקע לא מוצג"
                    + " כרגע, הבחירה נשמרת";
        }
        if (videoShowing) {
            return "הווידאו מוצג עכשיו — הרקע ייראה"
                    + " כשהווידאו לא מוצג על המשטח";
        }
        return "";
    }
    /** מצב כן בראש הדיאלוג: איכות, מספר רקע, האם
     *  זה הרקע של השיר או היסט שחל על כל השירים,
     *  ומה לא נטען/לא נראה כרגע בגלל חיסכון/וידאו. */
    static String imageArtStateText(int quality,
            int artIndex, int shift, boolean batterySaver,
            boolean dataSaver, boolean videoShowing) {
        StringBuilder b = new StringBuilder("איכות תמונה: ")
                .append(imageQualityValueText(quality))
                .append(" · ").append(artBackgroundText(artIndex))
                .append(" · ").append(
                        artShiftIsSongBackground(shift)
                        ? "זה הרקע של השיר"
                        : "מוסט מהרקע של השיר,"
                                + " חל על כל השירים");
        if (batterySaver) {
            b.append(" · חיסכון סוללה פעיל — תמונות"
                    + " השירים והרקע לא מוצגים כרגע,"
                    + " הבחירה נשמרת");
        } else {
            if (dataSaver) {
                b.append(" · חיסכון נתונים פעיל — תמונות"
                        + " השירים לא נטענות כרגע,"
                        + " הבחירה נשמרת");
            }
            String note = artVisibilityNote(false,
                    videoShowing);
            if (!note.isEmpty()) b.append(" · ").append(note);
        }
        return b.toString();
    }
    /** אפשרות איכות עם שרשרת הנפילה האמיתית של
     *  Logic.thumbUrls על השורה עצמה, בלי גדלים. */
    static String imageQualityOptionLabel(int option) {
        switch (imageQualitySane(option)) {
            case 1:
                return "מאוזנת — sd, ואם אין hq";
            case 2:
                return "חסכונית — hq, ואם אין mq";
            default:
                return "מקסימלית — maxres,"
                        + " ואם אין sd ואז hq";
        }
    }
    static boolean imageQualitySelected(int option,
            int current) {
        return imageQualitySane(option)
                == imageQualitySane(current);
    }
    /** סיבה כנה לפני הקשה: כבר נבחר = דהוי־קריא. */
    static String imageQualityUnavailable(int option,
            int current) {
        return imageQualitySelected(option, current)
                ? "כבר נבחר" : "";
    }
    /** יעד כן לפני הקשה: תמונות השירים ברשימות
     *  ייטענו באיכות הזו, או שהבחירה רק נשמרת
     *  כשחיסכון סוללה/נתונים עוצר טעינה כרגע. */
    static String imageQualityOptionTarget(int option,
            boolean batterySaver, boolean dataSaver) {
        if (batterySaver || dataSaver) {
            return "הבחירה נשמרת — תמונות השירים"
                    + " לא נטענות כרגע";
        }
        return "תמונות השירים ברשימות"
                + " ייטענו באיכות הזו";
    }
    /** כפתור רקע קודם/הבא עם מספר היעד לפני הקשה. */
    static String artStepLabel(boolean next,
            int targetIndex) {
        return (next ? "▦ רקע הבא · " : "▦ רקע קודם · ")
                + artBackgroundNumber(targetIndex)
                + " מתוך " + Logic.ART_COUNT;
    }
    /** יעד כן לפני הקשה: איזה רקע משטח הנגן יראה,
     *  ומתי הוא לא נראה כרגע אף שהבחירה נשמרת. */
    static String artStepTargetText(boolean next,
            int targetIndex, boolean batterySaver,
            boolean videoShowing) {
        String end = "משטח הנגן יראה "
                + artBackgroundText(targetIndex);
        String note = artVisibilityNote(batterySaver,
                videoShowing);
        return note.isEmpty() ? end : end + " · " + note;
    }
    /** כפתור איפוס עם מספר רקע השיר לפני הקשה. */
    static String artResetLabel(int songIndex) {
        return "איפוס לרקע השיר · "
                + artBackgroundNumber(songIndex)
                + " מתוך " + Logic.ART_COUNT;
    }
    /** סיבה כנה לפני הקשה: כבר ברקע השיר = דהוי־קריא. */
    static String artResetUnavailable(int shift) {
        return artShiftIsSongBackground(shift)
                ? "כבר ברקע של השיר" : "";
    }
    /** יעד כן לפני הקשה: חזרה לרקע של השיר הזה
     *  (וכל שיר לרקע שלו), עם מספרו ועם הסתייגות
     *  נראות כנה כשחיסכון/וידאו מסתירים אותו. */
    static String artResetTargetText(int songIndex,
            boolean batterySaver, boolean videoShowing) {
        String end = "יחזור לרקע של השיר · "
                + artBackgroundText(songIndex);
        String note = artVisibilityNote(batterySaver,
                videoShowing);
        return note.isEmpty() ? end : end + " · " + note;
    }

    /** UI58.7: תעתיק וניקוד נגישים באמת — עד עכשיו
     *  שני אריחים נפרדים בתפריט הנגן בלי הסבר לפני
     *  הקשה: „הסתר תעתיק לתרגול“/„הצג תעתיק“ אמר
     *  פעולה ולא מצב, ולא נאמר שההסתרה ממסכת גם
     *  מיני/חלון־צף/התראה/ווידג׳ט ומורידה ערבית,
     *  משמעות והערה מהשורות; ו„ניקוד בתעתיק“ בכבוי
     *  לא אמר כבוי, ובהסתרת־תרגול התהפך בלי שום
     *  שינוי נראה בנגן (רק טוסט) — אי אפשר היה לדעת
     *  מה נשמר ומתי ייראה. כאן מצב/יעד/סיבה טהורים
     *  לאריח חי אחד ולדיאלוג דק אחד עם תצוגה חיה
     *  מהשורה הנוכחית (ממוסכת בתרגול, בלי דליפה).
     *  העדפת מראה/תרגול כמו שאריותיה: עובדת גם
     *  באורח. כשר ורגיל אותו דיאלוג נקי, בלי שום
     *  אזכור תמונות/וידאו; בלי רומנטי. */
    /** ערך תעתיק קצר לאריח/מצב: מוצג/מוסתר. */
    static String translitShownValueText(boolean hidden) {
        return hidden ? "מוסתר לתרגול" : "מוצג";
    }
    /** ערך ניקוד קצר לאריח/מצב: פעיל/כבוי. */
    static String nikudValueText(boolean on) {
        return on ? "פעיל" : "כבוי";
    }
    /** תווית אריח חיה: שני המצבים לפני ההקשה. */
    static String translitNikudTileLabel(boolean hidden,
            boolean nikudOn) {
        return "תעתיק וניקוד: "
                + translitShownValueText(hidden)
                + " · ניקוד " + nikudValueText(nikudOn);
    }
    /** ערך קצר לאריח עצמו, בלי לחתוך את המצב. */
    static String translitNikudTileDisplay(boolean hidden,
            boolean nikudOn) {
        return "א " + (hidden ? "מוסתר" : "מוצג")
                + " · ניקוד " + (nikudOn ? "✓" : "כבוי");
    }
    /** מצב כן בראש הדיאלוג: תעתיק, ניקוד (ובהסתרה
     *  — נשמר וייראה כשיוצג), בלי מילים עדיין, ושכבת
     *  תעתיק כבויה ברשימת השורות כשהיא כבויה. */
    static String translitNikudStateText(boolean hidden,
            boolean nikudOn, boolean hasLines,
            boolean layerOn) {
        StringBuilder b = new StringBuilder("תעתיק: ")
                .append(translitShownValueText(hidden))
                .append(" · ניקוד: ")
                .append(nikudValueText(nikudOn));
        if (hidden) {
            b.append(nikudOn
                    ? " — נשמר, ייראה כשהתעתיק יוצג"
                    : " — נשמר, בלי ניקוד"
                            + " כשהתעתיק יוצג");
        }
        if (!hasLines) {
            b.append(" · אין מילים לשיר הזה כרגע"
                    + " — הבחירה נשמרת גם לשירים הבאים");
        } else if (!layerOn) {
            b.append(hidden
                    ? " · שכבת התעתיק לא פעילה"
                            + " ברשימת השורות"
                    : " · שכבת התעתיק לא פעילה"
                            + " ברשימת השורות — הכיתוב"
                            + " הרץ עדיין מראה את השורה");
        }
        return b.toString();
    }
    /** אפשרות תעתיק עם הסבר כן על השורה עצמה. */
    static String translitOptionLabel(boolean hidden) {
        return hidden
                ? "מוסתר לתרגול — השורות ממוסכות,"
                        + " בלי ערבית ומשמעות"
                : "מוצג — רואים את התעתיק כפי ששרים";
    }
    /** אפשרות ניקוד עם הסבר כן על השורה עצמה. */
    static String nikudOptionLabel(boolean on) {
        return on
                ? "ניקוד פעיל — בסגנון פיוטים,"
                        + " כפי ששרים"
                : "ניקוד כבוי — אותיות בלבד,"
                        + " בלי סימני ניקוד";
    }
    static boolean translitOptionSelected(boolean option,
            boolean current) {
        return option == current;
    }
    /** סיבה כנה לפני הקשה: כבר נבחר = דהוי־קריא. */
    static String translitOptionUnavailable(boolean option,
            boolean current) {
        return translitOptionSelected(option, current)
                ? "כבר נבחר" : "";
    }
    static boolean nikudOptionSelected(boolean option,
            boolean current) {
        return option == current;
    }
    /** סיבה כנה לפני הקשה: כבר נבחר = דהוי־קריא. */
    static String nikudOptionUnavailable(boolean option,
            boolean current) {
        return nikudOptionSelected(option, current)
                ? "כבר נבחר" : "";
    }
    /** יעד כן לפני הקשה: מה ההסתרה/ההצגה עושה בכל
     *  המשטחים, ועם איזה ניקוד התעתיק יחזור. */
    static String translitOptionTarget(boolean hidden,
            boolean nikudOn) {
        if (hidden) {
            return "השורות ימוסכו גם במיני, בחלון"
                    + " הצף ובהתראה — בלי לגלות"
                    + " את התשובה";
        }
        return nikudOn
                ? "השורות והכיתוב יראו את התעתיק"
                        + " עם ניקוד מיד"
                : "השורות והכיתוב יראו את התעתיק"
                        + " בלי ניקוד מיד";
    }
    /** יעד כן לפני הקשה: ניקוד נראה מיד כשהתעתיק
     *  מוצג, ובהסתרת־תרגול הבחירה נשמרת בגלוי
     *  במקום להתהפך בשקט בלי שינוי נראה. */
    static String nikudOptionTarget(boolean on,
            boolean hidden) {
        if (hidden) {
            return on
                    ? "הבחירה נשמרת — הניקוד ייראה"
                            + " כשהתעתיק יוצג שוב"
                    : "הבחירה נשמרת — בלי ניקוד"
                            + " כשהתעתיק יוצג שוב";
        }
        return on
                ? "השורות והכיתוב יקבלו ניקוד מיד"
                : "הניקוד יוסר מהשורות ומהכיתוב מיד";
    }

    /** UI58.8: שכבות ערבית ומשמעות נגישות באמת — עד
     *  עכשיו שני צ'יפים עיוורים מעל השורות („ערבית“/
     *  „משמעות“ בלי ✓ בכבוי ובלי המילה כבוי, הקשה
     *  מהפכת בשקט) ועוד שני מתגים מפוזרים בהגדרות,
     *  בלי אריח בתפריט הנגן ובלי שום הסבר לפני הקשה:
     *  לא נאמר שהערבית נכנסת גם לתיאור קורא המסך,
     *  להעתקת שורה ולתרגול שמיעה, שהמשמעות נכנסת
     *  לתיאור קורא המסך, שהכיתוב/המיני/הצף/ההתראה/
     *  הווידג׳ט נשארים בתעתיק בלבד, ושבזמן הסתרת־
     *  תרגול שתי השכבות מוסתרות וההיפוך לא נראה
     *  בשום מקום. כאן מצב/יעד/סיבה טהורים לצ'יפ חי
     *  אחד מעל השורות, לאריח חי אחד בתפריט ולדיאלוג
     *  דק אחד עם תצוגה חיה מהשורה הנוכחית (מוסתרת
     *  בתרגול, בלי דליפת תשובה). העדפת מראה כמו
     *  שאריותיה: עובדת גם באורח, על אותו Store כמו
     *  מתגי ההגדרות. כשר ורגיל אותו דיאלוג נקי, בלי
     *  שום אזכור תמונות/וידאו; בלי רומנטי. */
    /** ערך שכבה קצר לאריח/מצב: פעיל/כבוי. */
    static String layerValueText(boolean on) {
        return on ? "פעיל" : "כבוי";
    }
    /** תווית אריח חיה: שני המצבים לפני ההקשה. */
    static String arabicMeaningTileLabel(boolean arabicOn,
            boolean meaningOn) {
        return "ערבית ומשמעות: ערבית "
                + layerValueText(arabicOn)
                + " · משמעות " + layerValueText(meaningOn);
    }
    /** ערך קצר לצ'יפ מעל השורות, בלי לחתוך מצב. */
    static String arabicMeaningChipDisplay(
            boolean arabicOn, boolean meaningOn) {
        return "ערבית " + (arabicOn ? "✓" : "כבוי")
                + " · משמעות " + (meaningOn ? "✓" : "כבוי");
    }
    /** ערך קצר לאריח עצמו בתפריט הנגן. */
    static String arabicMeaningTileDisplay(
            boolean arabicOn, boolean meaningOn) {
        return "א " + arabicMeaningChipDisplay(
                arabicOn, meaningOn);
    }
    /** מצב כן בראש הדיאלוג: ערבית, משמעות, הסתרת־
     *  תרגול (הבחירה נשמרת ותיראה כשיוצג), בלי מילים
     *  עדיין, כל השכבות כבויות, שכבת תעתיק כבויה,
     *  והגבול הכן: שאר המשטחים בתעתיק בלבד. */
    static String arabicMeaningStateText(boolean arabicOn,
            boolean meaningOn, boolean hasLines,
            boolean hidden, boolean translitLayerOn) {
        StringBuilder b = new StringBuilder("ערבית: ")
                .append(layerValueText(arabicOn))
                .append(" · משמעות: ")
                .append(layerValueText(meaningOn));
        if (hidden) {
            b.append(" · מוסתר לתרגול כרגע"
                    + " — הבחירה נשמרת, תיראה"
                    + " כשהתעתיק יוצג שוב");
        }
        if (!hasLines) {
            b.append(" · אין מילים לשיר הזה כרגע"
                    + " — הבחירה נשמרת גם לשירים הבאים");
        } else if (!translitLayerOn && !arabicOn
                && !meaningOn) {
            b.append(" · כל השכבות כבויות"
                    + " — מוצג תעתיק");
        } else if (!translitLayerOn) {
            b.append(" · שכבת התעתיק לא פעילה"
                    + " ברשימת השורות");
        }
        b.append(" · הכיתוב, המיני, הצף, ההתראה"
                + " והווידג׳ט בתעתיק בלבד");
        return b.toString();
    }
    /** אפשרות ערבית עם הסבר כן על השורה עצמה. */
    static String arabicOptionLabel(boolean on) {
        return on
                ? "ערבית פעיל — המילים בערבית"
                        + " מתחת לכל שורה"
                : "ערבית כבוי — בלי מילים בערבית"
                        + " מתחת לשורה";
    }
    /** אפשרות משמעות עם הסבר כן על השורה עצמה. */
    static String meaningOptionLabel(boolean on) {
        return on
                ? "משמעות פעיל — פירוש בעברית"
                        + " מתחת לשורה, כשיש"
                : "משמעות כבוי — בלי פירוש"
                        + " מתחת לשורה";
    }
    static boolean arabicOptionSelected(boolean option,
            boolean current) {
        return option == current;
    }
    /** סיבה כנה לפני הקשה: כבר נבחר = דהוי־קריא. */
    static String arabicOptionUnavailable(boolean option,
            boolean current) {
        return arabicOptionSelected(option, current)
                ? "כבר נבחר" : "";
    }
    static boolean meaningOptionSelected(boolean option,
            boolean current) {
        return option == current;
    }
    /** סיבה כנה לפני הקשה: כבר נבחר = דהוי־קריא. */
    static String meaningOptionUnavailable(boolean option,
            boolean current) {
        return meaningOptionSelected(option, current)
                ? "כבר נבחר" : "";
    }
    /** יעד כן לפני הקשה: הערבית חיה בשורות, בתיאור
     *  קורא המסך, בהעתקת שורה ובתרגול שמיעה; בהסתרת־
     *  תרגול הבחירה נשמרת בגלוי במקום להתהפך בשקט. */
    static String arabicOptionTarget(boolean on,
            boolean hidden) {
        if (hidden) {
            return on
                    ? "הבחירה נשמרת — הערבית תיראה"
                            + " מתחת לשורות כשהתעתיק"
                            + " יוצג שוב"
                    : "הבחירה נשמרת — בלי ערבית"
                            + " מתחת לשורות כשהתעתיק"
                            + " יוצג שוב";
        }
        return on
                ? "הערבית תופיע מיד מתחת לשורות"
                        + " ובתיאור קורא המסך, ותיכלל"
                        + " בהעתקת שורה ובתרגול שמיעה"
                : "הערבית תוסר מיד מהשורות"
                        + " ומתיאור קורא המסך, ולא תיכלל"
                        + " בהעתקת שורה ובתרגול שמיעה";
    }
    /** יעד כן לפני הקשה: המשמעות חיה בשורות ובתיאור
     *  קורא המסך; בהסתרת־תרגול הבחירה נשמרת בגלוי. */
    static String meaningOptionTarget(boolean on,
            boolean hidden) {
        if (hidden) {
            return on
                    ? "הבחירה נשמרת — המשמעות תיראה"
                            + " מתחת לשורות כשהתעתיק"
                            + " יוצג שוב"
                    : "הבחירה נשמרת — בלי משמעות"
                            + " מתחת לשורות כשהתעתיק"
                            + " יוצג שוב";
        }
        return on
                ? "המשמעות תופיע מיד מתחת לשורות"
                        + " ובתיאור קורא המסך"
                : "המשמעות תוסר מיד מהשורות"
                        + " ומתיאור קורא המסך";
    }

    /** UI58.9: עצור אחרי השיר נגיש באמת — עד עכשיו
     *  אריח אחד בתפריט הנגן התהפך בעיוורון („עצור
     *  אחרי השיר הנוכחי“ בלי כבוי, הקשה מדליקה/
     *  מכבה בלי בחירה ישירה ובלי ✓), בלי שום הסבר
     *  לפני הקשה: לא נאמר שחזרה על השיר גוברת
     *  והבחירה נשארת פעילה, ששינה בסוף שיר/תור היא
     *  מנגנון שני לאותה עצירה ונשארת פעילה גם
     *  אחריה, שלולאה פעילה מעכבת את הסוף, שמעבר
     *  ידני לשיר אחר לא מבטל, שהבחירה לא נשמרת
     *  בסגירת האפליקציה, ובמצב בלי מעבר לבד הניגון
     *  נעצר בסוף גם בלעדיה והבחירה לא הייתה נצרכת
     *  שם בכלל. כאן מצב/יעד/סיבה טהורים לאריח חי
     *  אחד ולדיאלוג דק אחד עם בחירה ישירה. העדפת
     *  ניגון כמו מהירות/שינה: עובדת גם באורח.
     *  canAuto = נגן רגיל או קובץ מקומי (מעבר לבד
     *  אפשרי); sleepStopsHere = שינה עוצרת בדיוק
     *  בסוף הזה לפי Logic.sleepStopAtSongEnd;
     *  nextKind: 0 אין הבא, 1 הבא בתור, 2 אחר
     *  באקראי בערבוב, 3 התור מההתחלה, 4 שיר יחיד
     *  מחדש. כשר ורגיל אותו דיאלוג נקי, בלי שום
     *  אזכור תמונות/וידאו; בלי רומנטי. */
    /** ערך קצר לאריח/מצב: פעיל/כבוי. */
    static String stopAfterValueText(boolean on) {
        return on ? "פעיל" : "כבוי";
    }
    /** שעון דקות:שניות לזמן נותר, גם 0:00 כן. */
    static String stopAfterClockText(long sec) {
        long v = Math.max(0, sec);
        return (v / 60) + ":"
                + String.format("%02d", v % 60);
    }
    /** תווית אריח חיה: מצב וזמן נותר לפני ההקשה.
     *  remainingSec<0 = משך לא ידוע, לא ניחוש. */
    static String stopAfterTileLabel(boolean on,
            long remainingSec) {
        String base = "⏹ עצור אחרי השיר: "
                + stopAfterValueText(on);
        if (!on) return base;
        return remainingSec >= 0
                ? base + " · נשארו "
                        + stopAfterClockText(remainingSec)
                : base + " · משך השיר לא ידוע";
    }
    /** ערך קצר לאריח עצמו, בלי לחתוך את המצב. */
    static String stopAfterTileDisplay(boolean on,
            long remainingSec) {
        if (!on) return "⏹ עצור אחרי כבוי";
        return remainingSec >= 0
                ? "⏹ עצור אחרי ✓ · "
                        + stopAfterClockText(remainingSec)
                : "⏹ עצור אחרי ✓";
    }
    /** מצב כן בראש הדיאלוג: פעיל/כבוי, זמן נותר או
     *  משך לא ידוע, ומה מעכב/גובר/כפול כרגע —
     *  לולאה, חזרה על השיר, שינה בסוף שיר/תור,
     *  השהיה, וסוף לא מזוהה בלי משך במצב בלי
     *  מעבר לבד. */
    static String stopAfterStateText(boolean on,
            long remainingSec, int repeatMode,
            int sleepMode, boolean canAuto,
            boolean loopActive, boolean playing) {
        StringBuilder b = new StringBuilder(
                "עצור אחרי השיר: ")
                .append(stopAfterValueText(on));
        b.append(remainingSec >= 0
                ? " · נשארו "
                        + stopAfterClockText(remainingSec)
                : " · משך השיר לא ידוע");
        if (loopActive) {
            b.append(" · לולאה פעילה — הסוף מתעכב"
                    + " כל עוד היא פעילה");
        }
        if (repeatModeSane(repeatMode) == 1 && canAuto) {
            b.append(" · חזרה על השיר פעילה"
                    + " וגוברת כאן");
        } else if (repeatModeSane(repeatMode) == 1) {
            b.append(" · במצב הזה השיר לא מתחיל"
                    + " מחדש לבד בסופו");
        }
        if (sleepMode == 1) {
            b.append(" · גם שינה בסוף השיר פעילה");
        } else if (sleepMode == 2) {
            b.append(" · שינה בסוף התור פעילה");
        }
        if (!playing) b.append(" · מושהה כרגע");
        if (on && remainingSec < 0 && !canAuto) {
            b.append(" · הסוף לא מזוהה כאן בלי משך"
                    + " ידוע — הבחירה תישאר פעילה");
        }
        return b.toString();
    }
    /** אפשרות עם הסבר כן על השורה עצמה. */
    static String stopAfterOptionLabel(boolean on) {
        return on
                ? "פעיל — עוצר בסוף השיר הזה"
                : "כבוי — בלי עצירה מיוחדת בסוף השיר";
    }
    static boolean stopAfterOptionSelected(
            boolean option, boolean current) {
        return option == current;
    }
    /** סיבה כנה לפני הקשה: כבר נבחר = דהוי־קריא. */
    static String stopAfterOptionUnavailable(
            boolean option, boolean current) {
        return stopAfterOptionSelected(option, current)
                ? "כבר נבחר" : "";
    }
    /** יעד כן לפני הקשה, לפי סדר הקוד בסוף שיר:
     *  לולאה מעכבת את הסוף, שינה עוצרת בדיוק כאן,
     *  חזרה על השיר גוברת בנגן הרגיל/מקומי, קובץ
     *  מקומי הבא, מצב בלי מעבר לבד, נגינה אוטומטית
     *  כבויה, הבא בתור/ערבוב/חזרת תור, סוף תור.
     *  בפעיל נאמר גם מה כפול (שינה), מה מיותר
     *  (אין הבא/אוטומטית כבויה/בלי מעבר לבד),
     *  שמעבר ידני לא מבטל ושלא נשמר בסגירה. */
    static String stopAfterOptionTarget(boolean on,
            long remainingSec, int repeatMode,
            int sleepMode, boolean sleepStopsHere,
            boolean autoplay, boolean canAuto,
            boolean localNext, int nextKind,
            boolean loopActive) {
        StringBuilder b = new StringBuilder();
        if (loopActive) {
            b.append(on
                    ? "הלולאה פעילה — העצירה תהיה"
                            + " בסוף השיר אחרי"
                            + " שהלולאה תסתיים"
                    : "לולאה פעילה — הסוף מתעכב"
                            + " כל עוד היא פעילה");
        }
        boolean repeatOne = repeatModeSane(repeatMode) == 1;
        if (on) {
            if (b.length() > 0) b.append(" · ");
            if (repeatOne && canAuto) {
                b.append("חזרה על השיר גוברת — השיר"
                        + " יתחיל מחדש בסופו והבחירה"
                        + " תישאר פעילה");
            } else if (remainingSec < 0 && !canAuto) {
                b.append("משך השיר לא ידוע והסוף לא"
                        + " מזוהה כאן — הבחירה תישאר"
                        + " פעילה ולא תתבטל לבד");
            } else {
                b.append("הניגון ייעצר בסוף השיר הזה");
                if (remainingSec >= 0) {
                    b.append(" · נשארו ")
                            .append(stopAfterClockText(
                                    remainingSec));
                }
            }
            if (sleepMode == 1) {
                b.append(" · גם שינה בסוף השיר פעילה"
                        + " — היא תישאר פעילה גם"
                        + " אחרי העצירה הזו");
            } else if (sleepMode == 2
                    && sleepStopsHere) {
                b.append(" · גם שינה בסוף התור פעילה"
                        + " כאן — היא תישאר פעילה"
                        + " גם אחרי העצירה הזו");
            }
            if (!(repeatOne && canAuto)
                    && remainingSec >= 0) {
                if (!canAuto) {
                    b.append(" · במצב הזה אין מעבר לבד"
                            + " לשיר הבא — הניגון היה"
                            + " נעצר בסוף גם בלי זה"
                            + " · אם תעבור לנגן הרגיל"
                            + " או לקובץ מקומי לפני"
                            + " הסוף, הבחירה תעצור שם");
                } else if (!localNext && nextKind == 0
                        && !sleepStopsHere) {
                    b.append(" · אין שיר הבא בתור"
                            + " — הניגון היה נעצר"
                            + " בסוף גם בלי זה");
                } else if (!autoplay && !localNext
                        && nextKind != 0) {
                    b.append(" · נגינה אוטומטית כבויה"
                            + " — הניגון היה נעצר"
                            + " בסוף גם בלי זה");
                }
            }
            b.append(" · מעבר ידני לשיר אחר לא מבטל"
                    + " את הבחירה — היא תעצור בסוף"
                    + " השיר שיתנגן אז");
            b.append(" · לא נשמר בסגירת האפליקציה");
            return b.toString();
        }
        if (b.length() > 0) b.append(" · ");
        if (sleepStopsHere) {
            b.append(sleepMode == 2
                    ? "הניגון עדיין ייעצר בסוף התור"
                            + " בגלל שינה בסוף התור"
                    : "הניגון עדיין ייעצר בסוף השיר"
                            + " בגלל שינה בסוף השיר");
        } else if (repeatOne && canAuto) {
            b.append("השיר יתחיל מחדש בסופו בגלל"
                    + " חזרה על השיר");
        } else if (remainingSec < 0 && !canAuto) {
            b.append("משך השיר לא ידוע והסוף לא"
                    + " מזוהה כאן");
        } else if (!canAuto) {
            b.append("במצב הזה הניגון ייעצר בסוף"
                    + " השיר ולא יעבור לבד לשיר הבא");
        } else if (localNext) {
            b.append("בסוף הקובץ יעבור לקובץ"
                    + " המקומי הבא");
        } else if (!autoplay) {
            b.append("נגינה אוטומטית כבויה — הניגון"
                    + " ייעצר בסוף השיר ולא יעבור"
                    + " לבד לשיר הבא");
        } else if (nextKind == 2) {
            b.append("בסוף השיר ייבחר שיר אחר"
                    + " באקראי מהתור");
        } else if (nextKind == 3) {
            b.append("בסוף השיר התור יתחיל מחדש"
                    + " מהשיר הראשון");
        } else if (nextKind == 4) {
            b.append("בסוף השיר הוא יתחיל מחדש"
                    + " (שיר יחיד בתור)");
        } else if (nextKind == 1) {
            b.append("בסוף השיר יעבור לשיר הבא בתור");
        } else {
            b.append("אין שיר הבא בתור — הניגון"
                    + " ייעצר בסוף השיר");
        }
        return b.toString();
    }

    /** UI59.0: שיתוף נגיש באמת — עד עכשיו שלושה
     *  אריחים נפרדים בתפריט הנגן (שורה/סטטוס/שיר)
     *  שלחו מיד בלי תצוגה מקדימה ובלי לדעת מה
     *  בדיוק יישלח, איזו שורה ובאיזה זמן, ואם
     *  הקישור לבדו בשורה; בלי מילים שיתוף שורה
     *  שלח בשקט את שם השיר במקום שורה, ובכשר
     *  התוויות הזכירו תמונות וברגיל וידאו. כאן
     *  מצב/יעד/סיבה טהורים לאריח חי אחד ולדיאלוג
     *  דק אחד עם תצוגה חיה של הטקסט המדויק לכל
     *  אפשרות (שיר/שורה עם זמן/סטטוס), הקישור
     *  תמיד לבדו בשורה האחרונה, ובהסתרת־תרגול
     *  התצוגה ממוסכת גם לקורא המסך בלי דליפת
     *  תשובה — אבל נאמר כן שהשיתוף עצמו שולח
     *  את השורה המלאה. קריאה בלבד: עובד גם
     *  באורח. כשר ורגיל אותו דיאלוג נקי, בלי
     *  שום אזכור תמונות/וידאו; בלי רומנטי. */
    static final int SHARE_SONG = 0;
    static final int SHARE_LINE = 1;
    static final int SHARE_STATUS = 2;
    /** שעון כמו בנגן עצמו, גם מעל שעה (1:02:05). */
    static String shareClockText(double sec) {
        return Logic.formatTime(sec);
    }
    /** תווית אריח חיה: שורה וזמן לפני ההקשה, או
     *  כן כשאין שורה נוכחית/אין מילים עדיין. */
    static String shareTileLabel(boolean hasLines,
            int lineIdx, double posSec) {
        if (!hasLines) return "↗ שיתוף: אין מילים עדיין";
        if (lineIdx < 0) {
            return "↗ שיתוף: עוד אין שורה נוכחית";
        }
        return "↗ שיתוף: שורה " + (lineIdx + 1)
                + " · " + shareClockText(posSec);
    }
    /** ערך קצר לאריח עצמו, בלי לחתוך את המצב. */
    static String shareTileDisplay(boolean hasLines,
            int lineIdx, double posSec) {
        if (!hasLines) return "↗ שיתוף: אין מילים";
        if (lineIdx < 0) return "↗ שיתוף: אין שורה נוכחית";
        return shareTileLabel(true, lineIdx, posSec);
    }
    /** מצב כן בראש הדיאלוג, בלי שעון רץ שמכריז
     *  כל שנייה לקורא המסך: השורה, מה אפשר בכל
     *  זאת, הקישור לבדו, והמיסוך בתרגול. הזמן
     *  המדויק בתצוגה וביעד של כל אפשרות. */
    static String shareStateText(boolean hasLines,
            int lineIdx, boolean hidden) {
        StringBuilder b = new StringBuilder();
        if (!hasLines) {
            b.append("אין מילים עדיין"
                    + " · אפשר לשתף את השיר");
        } else if (lineIdx < 0) {
            b.append("עוד אין שורה נוכחית"
                    + " · אפשר לשתף את השיר");
        } else {
            b.append("שורה ").append(lineIdx + 1);
        }
        if (hidden && hasLines) {
            b.append(" · מוסתר לתרגול"
                    + " — התצוגה ממוסכת");
        }
        b.append(" · הקישור לבדו בשורה האחרונה");
        return b.toString();
    }
    /** אפשרות עם הסבר כן על הכותרת עצמה. */
    static String shareOptionLabel(int kind) {
        if (kind == SHARE_LINE) {
            return "שיתוף שורה — השורה הנוכחית עם הזמן";
        }
        if (kind == SHARE_STATUS) {
            return "שיתוף לסטטוס — שורה קצרה לסטטוס";
        }
        return "שיתוף שיר — שם השיר והקישור";
    }
    /** כפתור השליחה עצמו, קצר וברור. */
    static String shareButtonLabel(int kind) {
        if (kind == SHARE_LINE) return "↗ שתף שורה";
        if (kind == SHARE_STATUS) return "↗ שתף לסטטוס";
        return "↗ שתף שיר";
    }
    /** סיבה כנה לפני הקשה: שיר תמיד אפשר, שורה
     *  וסטטוס רק כשיש מילים ושורה נוכחית. */
    static String shareOptionUnavailable(int kind,
            boolean hasLines, int lineIdx) {
        if (kind == SHARE_SONG) return "";
        if (!hasLines) return "עוד אין מילים לשיר הזה";
        if (lineIdx < 0) return "עוד אין שורה נוכחית";
        return "";
    }
    /** יעד כן לפני הקשה: מה בדיוק יישלח, לאן
     *  הקישור פותח (שיר מההתחלה/שורה עם זמן
     *  רגע ההקשה), ולאן השיתוף נפתח באמת —
     *  וואטסאפ אם מותקן, אחרת בחירת אפליקציה,
     *  כמו shareBody/shareText הקיימים. בתרגול
     *  נאמר כן שהתצוגה ממוסכת אבל השליחה מלאה. */
    static String shareOptionTarget(int kind,
            boolean hasLines, int lineIdx,
            double posSec, boolean hidden) {
        String why = shareOptionUnavailable(kind,
                hasLines, lineIdx);
        if (!why.isEmpty()) {
            return why + " · אפשר לשתף את השיר בינתיים";
        }
        StringBuilder b = new StringBuilder();
        if (hidden && kind != SHARE_SONG) {
            b.append("התצוגה ממוסכת לתרגול, אבל"
                    + " השיתוף שולח את השורה המלאה");
        } else {
            b.append("יישלח בדיוק הטקסט שבתצוגה");
        }
        if (kind == SHARE_SONG) {
            b.append(" · הקישור פותח את השיר מההתחלה");
        } else {
            if (kind == SHARE_STATUS) {
                b.append(" · טקסט קצר שאפשר"
                        + " לשים בסטטוס");
            }
            b.append(" · הקישור פותח בשורה ")
                    .append(lineIdx + 1)
                    .append(" · ")
                    .append(shareClockText(posSec))
                    .append(" עם זמן רגע ההקשה");
        }
        b.append(" · נפתח בוואטסאפ אם מותקן,"
                + " אחרת בחירת אפליקציה");
        return b.toString();
    }
    /** תצוגת שורה ממוסכת לתרגול: אותה מבנה כמו
     *  Logic.shareCard (שם שיר וקישור לבדו בסוף),
     *  אבל התעתיק ממוסך כמו בשורות הנגן, והערבית
     *  והמשמעות רק ••• בלי צורה ובלי תוכן — גם
     *  קורא המסך לא שומע תשובה מהתצוגה. */
    static String shareMaskedLinePreview(String titleHe,
            String lineHe, String lineAr,
            String meaning, String link) {
        return Logic.shareCard(titleHe,
                Logic.maskTranslitLine(lineHe),
                lineAr == null || lineAr.trim().isEmpty()
                        ? "" : "•••",
                meaning == null || meaning.trim().isEmpty()
                        ? "" : "•••",
                link);
    }
    /** תצוגת סטטוס ממוסכת לתרגול, באותו מבנה
     *  כמו Logic.statusShareText. */
    static String shareMaskedStatusPreview(String titleHe,
            String lineHe, String link) {
        return Logic.statusShareText(titleHe,
                Logic.maskTranslitLine(lineHe), link);
    }

    /** UI59.1: מילים ומקורות נגישים באמת — עד
     *  עכשיו שלושה אריחים מפוזרים בתפריט הנגן
     *  („זיהוי שמיעה מקומי“ ליד הערבית, „✎ הדבק
     *  מילים“ ו„מחפש מילים שוב“ ליד הסנכרון)
     *  פעלו מיד בעיוורון: בלי לדעת מאיזה מקור
     *  המילים הנוכחיות, כמה שורות, מתוזמן או
     *  משוער, ומה כל הקשה תעשה; שמיעה בלי מילים
     *  שתקה, הדבקה באורח ובלי רשת חיפוש־שוב
     *  התגלו רק אחרי הקשה. כאן מצב/יעד/סיבה
     *  טהורים לאריח חי אחד ולדיאלוג דק אחד עם
     *  תצוגה חיה מהשורה הנוכחית (ממוסכת גם
     *  לקורא המסך בהסתרת־תרגול) ושלוש דרכים
     *  עם יעד כן לפני הקשה. כיול לא נכנס
     *  לכאן — יש לו דיאלוג סנכרון וכיול משלו.
     *  כשר ורגיל אותו דיאלוג נקי, בלי שום אזכור
     *  תמונות/וידאו; בלי רומנטי. */
    static final int LYRICS_RETRY = 0;
    static final int LYRICS_PASTE = 1;
    static final int LYRICS_HEARING = 2;
    /** תזמון כן מהספירות האמיתיות: מתוזמן,
     *  משוער, בלי תזמון, או חלקית עם החלקים. */
    static String lyricsTimingText(int count, int timed,
            int estimated, int untimed) {
        if (count <= 0) return "";
        int t = Math.max(0, timed);
        int e = Math.max(0, estimated);
        int u = Math.max(0, untimed);
        if (t >= count) return "מתוזמן";
        if (e >= count) return "תזמון משוער";
        if (u >= count) return "בלי תזמון";
        StringBuilder b = new StringBuilder();
        if (t > 0) b.append("מתוזמן חלקית");
        if (e > 0) {
            if (b.length() > 0) b.append(" · ");
            b.append("חלק משוער");
        }
        if (u > 0) {
            if (b.length() > 0) b.append(" · ");
            b.append("חלק בלי תזמון");
        }
        return b.length() == 0 ? "בלי תזמון" : b.toString();
    }
    /** תזמון קצר לאריח עצמו, בלי לחתוך מצב. */
    static String lyricsTimingShort(int count, int timed,
            int estimated, int untimed) {
        if (count <= 0) return "";
        if (timed >= count) return "מתוזמן";
        if (estimated >= count) return "משוער";
        if (untimed >= count) return "בלי תזמון";
        return "חלקית";
    }
    /** מקור אמיתי או כן־לא־ידוע, לא מקור מנוחש. */
    static String lyricsSourceText(String source) {
        String s = source == null ? "" : source.trim();
        return s.isEmpty() ? "מקור לא ידוע" : s;
    }
    /** תווית אריח חיה: מקור, ספירת שורות ותזמון
     *  לפני ההקשה, או כן כשמחפש/אין מילים עדיין. */
    static String lyricsTileLabel(String source, int count,
            int timed, int estimated, int untimed,
            boolean searching) {
        if (count <= 0) {
            return searching
                    ? "א מילים ומקורות: מחפש מילים אמינות…"
                    : "א מילים ומקורות: אין מילים עדיין";
        }
        return "א מילים ומקורות: "
                + lyricsSourceText(source)
                + " · " + count + " שורות · "
                + lyricsTimingText(count, timed,
                        estimated, untimed);
    }
    /** ערך קצר לאריח עצמו: מקור ראשון, ספירה
     *  ותזמון קצר; המקורות כולם בתווית/במצב. */
    static String lyricsTileDisplay(String source, int count,
            int timed, int estimated, int untimed,
            boolean searching) {
        if (count <= 0) {
            return searching ? "א מילים: מחפש…"
                    : "א מילים: אין מילים";
        }
        String src = lyricsSourceText(source);
        int cut = src.indexOf(" · ");
        if (cut > 0) src = src.substring(0, cut);
        return "א מילים: " + src + " · " + count
                + " · " + lyricsTimingShort(count, timed,
                        estimated, untimed);
    }
    /** מצב כן בראש הדיאלוג: חיפוש רץ, מקור,
     *  ספירה, תזמון, שורה נוכחית ומיסוך תרגול.
     *  בלי שעון רץ שמכריז כל שנייה לקורא המסך. */
    static String lyricsStateText(String source, int count,
            int timed, int estimated, int untimed,
            boolean searching, boolean hidden, int lineIdx) {
        if (count <= 0) {
            return searching
                    ? "מחפש מילים אמינות…"
                            + " · אין מילים עדיין"
                    : "אין מילים עדיין"
                            + " · בחר דרך להביא מילים";
        }
        StringBuilder b = new StringBuilder();
        if (searching) {
            b.append("מחפש מילים אמינות… · ");
        }
        b.append(lyricsSourceText(source))
                .append(" · ").append(count)
                .append(" שורות · ")
                .append(lyricsTimingText(count, timed,
                        estimated, untimed));
        if (lineIdx >= 0) {
            b.append(" · שורה ").append(lineIdx + 1);
        } else {
            b.append(" · עוד אין שורה נוכחית");
        }
        if (hidden) {
            b.append(" · מוסתר לתרגול"
                    + " — התצוגה ממוסכת");
        }
        return b.toString();
    }
    /** דרך עם הסבר כן על הכותרת עצמה. */
    static String lyricsOptionLabel(int kind) {
        if (kind == LYRICS_PASTE) {
            return "הדבקת מילים — ידנית, שורה בכל שורה";
        }
        if (kind == LYRICS_HEARING) {
            return "זיהוי שמיעה מקומי"
                    + " — תיקון שורה מהקול שלך";
        }
        return "חיפוש מילים מחדש"
                + " — כל המקורות לפי הסדר";
    }
    /** כפתור הפעולה עצמו, כמו האריחים הישנים. */
    static String lyricsButtonLabel(int kind) {
        if (kind == LYRICS_PASTE) return "✎ הדבק מילים";
        if (kind == LYRICS_HEARING) {
            return "◉ זיהוי שמיעה מקומי";
        }
        return "↻ חפש מילים שוב";
    }
    /** סיבה כנה לפני הקשה, כפי שהקוד באמת:
     *  חיפוש־שוב בלי רשת לא מוצא מקור חדש,
     *  הדבקה באורח לא נשמרת, שמיעה בלי מילים
     *  אין שורה לתקן. השאר זמין גם באורח —
     *  התוצאה מוצגת, ורק השמירה לא, כמו שנאמר
     *  ביעד. */
    static String lyricsOptionUnavailable(int kind,
            boolean hasLines, boolean guest,
            boolean online) {
        if (kind == LYRICS_RETRY) {
            return online ? "" : "אין אינטרנט כרגע";
        }
        if (kind == LYRICS_PASTE) {
            return guest
                    ? "במצב אורח מילים שהודבקו"
                            + " לא נשמרות" : "";
        }
        return hasLines ? "" : "עוד אין מילים לשיר הזה";
    }
    /** יעד כן לפני הקשה: מה יקרה באמת בכל דרך.
     *  חיפוש־שוב בלי מטמון, בסדר העדיפות
     *  כתוביות ערביות ביוטיוב ← מאגר מתוזמן ←
     *  תיאור, מקורות נוספים מתמזגים, תיקון אישי
     *  לא נידרס וכישלון לא מוחק מילים קיימות;
     *  הדבקה ידנית מחליפה ושומרת, זמנים נשמרים
     *  ובלעדיהם התזמון משוער; שמיעה מקומית עם
     *  העדפת אופליין ואישור לפני החלפה. באורח
     *  נאמר כן שהתוצאה מוצגת אבל לא נשמרת. */
    static String lyricsOptionTarget(int kind,
            boolean hasLines, boolean guest,
            boolean online, boolean searching,
            boolean hidden) {
        String why = lyricsOptionUnavailable(kind,
                hasLines, guest, online);
        if (!why.isEmpty()) {
            return why + " · אפשר לבחור דרך אחרת";
        }
        StringBuilder b = new StringBuilder();
        if (kind == LYRICS_RETRY) {
            if (searching) {
                b.append("החיפוש הנוכחי יתחיל מחדש · ");
            }
            b.append("יחפש מחדש בלי המטמון")
                    .append(" · כתוביות ערביות ביוטיוב"
                            + " ← מאגר מתוזמן ← תיאור")
                    .append(" · מקורות נוספים"
                            + " מתמזגים אם נמצאו");
            if (hasLines) {
                b.append(" · אם לא יימצאו מילים"
                        + " אמינות, הנוכחיות נשארות")
                        .append(" · תיקון אישי לא יידרס");
            } else {
                b.append(" · אם לא יימצאו מילים"
                        + " אמינות, השיר יישאר"
                        + " בלי מילים");
            }
            if (guest) {
                b.append(" · באורח המילים יוצגו"
                        + " אבל לא יישמרו");
            }
        } else if (kind == LYRICS_PASTE) {
            b.append("ייפתח שדה להדבקת מילים"
                    + " בערבית, שורה בכל שורה");
            if (hasLines) {
                b.append(" · יחליף את המילים"
                        + " הנוכחיות ויישמר לשיר הזה");
            } else {
                b.append(" · המילים יישמרו לשיר הזה");
            }
            b.append(" · זמנים בשורות נשמרים,"
                    + " ובלי זמנים התזמון משוער");
        } else {
            b.append("ייפתח זיהוי שמיעה של המכשיר"
                    + " עם העדפת אופליין")
                    .append(" · שרים שורה בערבית")
                    .append(" · השורה התואמת ביותר"
                            + " תוצע לתיקון")
                    .append(" · לפני החלפה יוצג אישור");
            if (hidden) {
                b.append(" · אישור התיקון"
                        + " מראה את השורה");
            }
            if (guest) {
                b.append(" · באורח התיקון יוצג"
                        + " אבל לא יישמר");
            }
        }
        return b.toString();
    }
    /** תצוגה חיה מהשורה הנוכחית: מספר וזמן,
     *  תעתיק וערבית; בהסתרת־תרגול התעתיק ממוסך
     *  והערבית רק •••, גם לקורא המסך, בלי
     *  דליפת תשובה. בלי שורה/מילים — כן, לא
     *  שורה מדומה. */
    static String lyricsPreviewText(int lineIdx, int count,
            boolean searching, boolean hidden,
            String lineHe, String lineAr, double posSec) {
        if (count <= 0) {
            return searching ? "מחפש מילים אמינות…"
                    : "אין מילים עדיין";
        }
        if (lineIdx < 0) return "עוד אין שורה נוכחית";
        StringBuilder b = new StringBuilder();
        b.append("שורה ").append(lineIdx + 1)
                .append(" · ")
                .append(shareClockText(posSec));
        String he = lineHe == null ? "" : lineHe.trim();
        if (!he.isEmpty()) {
            b.append("\n").append(hidden
                    ? Logic.maskTranslitLine(he) : he);
        }
        String ar = lineAr == null ? "" : lineAr.trim();
        if (!ar.isEmpty()) {
            b.append("\n").append(hidden ? "•••" : ar);
        }
        return b.toString();
    }

    /** UI59.2: גלה מהשיר נגיש באמת — עד עכשיו
     *  שלושה אריחים מפוזרים בתפריט הנגן פעלו מיד
     *  בעיוורון („גרסאות קצרות לשיר“ עזב את הנגן
     *  לחיפוש, „רדיו מהשיר“ החליף את התור כולו בלי
     *  לומר זאת ובלי לדעת מה הבא בתור עכשיו,
     *  „שירים דומים“ טען מתחת לנגן בלי לומר כמה
     *  ואם התור משתנה), וצ'יפ „קצרה“ בנגן עזב
     *  לחיפוש מיד. כאן מצב/יעד/סיבה טהורים לאריח
     *  חי אחד ולדיאלוג דק אחד: מקום אמיתי בתור ומה
     *  הבא (באקראי בערבוב, מראש התור בחזרת תור,
     *  סוף התור בלי חזרה), משך ושיר ארוך, ויעד כן
     *  לפני כל הקשה. שם השיר הבא לא נכנס לתווית
     *  האריח — שם חופשי היה נתפס במפתחות קבוצה/
     *  ישיר של התפריט — רק לתצוגה בדיאלוג. בלי
     *  אינטרנט שלוש הדרכים דהויות־קריאות עם סיבה
     *  והדיאלוג עדיין נפתח להסביר; באורח רדיו עובד
     *  אבל התור לא נשמר לפעם הבאה, ונאמר כן.
     *  כשר ורגיל אותו דיאלוג נקי, בלי שום אזכור
     *  תמונות/וידאו; בלי רומנטי. */
    static final int DISCOVER_RADIO = 0;
    static final int DISCOVER_SIMILAR = 1;
    static final int DISCOVER_SHORT = 2;
    /** שיר ארוך כמו בצ'יפ הקצרה בנגן: מעל 15 דקות. */
    static boolean discoverLongSong(long durationSec) {
        return durationSec > 900;
    }
    /** מה הבא בתור, במילים מבוקרות בלבד (בלי שם
     *  שיר חופשי): הבא, באקראי, מראש התור, סוף. */
    static String discoverNextText(int queueIndex,
            int queueSize, boolean shuffle,
            int repeatMode) {
        int next = Logic.discoverNextIndex(queueIndex,
                queueSize, shuffle, repeatMode);
        if (next == -2) return "הבא באקראי בערבוב";
        if (next == 0 && queueIndex > 0) {
            return "הבא מראש התור";
        }
        if (next >= 0) return "הבא בתור";
        return "סוף התור";
    }
    /** תווית אריח חיה: מקום בתור ומה הבא, או משך
     *  ושיר ארוך, או כן כשאין אינטרנט. */
    static String discoverTileLabel(int queueIndex,
            int queueSize, boolean shuffle,
            int repeatMode, long durationSec,
            boolean online) {
        if (!online) {
            return "◎ גלה מהשיר: אין אינטרנט כרגע";
        }
        int size = Math.max(0, queueSize);
        boolean inQueue = queueIndex >= 0
                && queueIndex < size;
        if (inQueue && size > 1) {
            return "◎ גלה מהשיר: בתור "
                    + (queueIndex + 1) + "/" + size
                    + " · " + discoverNextText(queueIndex,
                            size, shuffle, repeatMode);
        }
        if (inQueue) {
            String label = "◎ גלה מהשיר: שיר יחיד בתור";
            if (discoverLongSong(durationSec)) {
                label += " · שיר ארוך · "
                        + shareClockText(durationSec);
            }
            return label;
        }
        if (size > 1) {
            return "◎ גלה מהשיר: השיר לא בתור הנוכחי"
                    + " · תור של " + size + " שירים";
        }
        if (discoverLongSong(durationSec)) {
            return "◎ גלה מהשיר: שיר ארוך · "
                    + shareClockText(durationSec);
        }
        if (durationSec > 0) {
            return "◎ גלה מהשיר: משך "
                    + shareClockText(durationSec)
                    + " · רדיו ודומים";
        }
        return "◎ גלה מהשיר: רדיו · דומים"
                + " · גרסה קצרה";
    }
    /** ערך קצר לאריח עצמו, בלי לחתוך את המצב. */
    static String discoverTileDisplay(int queueIndex,
            int queueSize, boolean shuffle,
            int repeatMode, long durationSec,
            boolean online) {
        if (!online) return "◎ גלה: אין אינטרנט";
        int size = Math.max(0, queueSize);
        boolean inQueue = queueIndex >= 0
                && queueIndex < size;
        if (inQueue && size > 1) {
            return "◎ גלה: " + (queueIndex + 1)
                    + "/" + size;
        }
        if (inQueue) return "◎ גלה: שיר יחיד";
        if (size > 1) return "◎ גלה: לא בתור";
        if (discoverLongSong(durationSec)) {
            return "◎ גלה: ארוך · "
                    + shareClockText(durationSec);
        }
        if (durationSec > 0) {
            return "◎ גלה: "
                    + shareClockText(durationSec);
        }
        return "◎ גלה מהשיר";
    }
    /** מצב כן בראש הדיאלוג: אינטרנט, תור ומה הבא,
     *  משך, ואורח — בלי שעון רץ לקורא המסך. */
    static String discoverStateText(int queueIndex,
            int queueSize, boolean shuffle,
            int repeatMode, long durationSec,
            boolean online, boolean guest) {
        java.util.List<String> parts =
                new ArrayList<>();
        if (!online) parts.add("אין אינטרנט כרגע");
        int size = Math.max(0, queueSize);
        boolean inQueue = queueIndex >= 0
                && queueIndex < size;
        if (inQueue && size > 1) {
            parts.add("מקום בתור " + (queueIndex + 1)
                    + "/" + size);
            parts.add(discoverNextText(queueIndex,
                    size, shuffle, repeatMode));
        } else if (inQueue) {
            parts.add("שיר יחיד בתור");
        } else if (size > 1) {
            parts.add("השיר לא בתור הנוכחי");
            parts.add("תור של " + size + " שירים");
        } else {
            parts.add("אין תור כרגע");
        }
        if (durationSec > 0) {
            parts.add("משך "
                    + shareClockText(durationSec));
            if (discoverLongSong(durationSec)) {
                parts.add("שיר ארוך");
            }
        } else {
            parts.add("משך לא ידוע");
        }
        if (guest) {
            parts.add("באורח התור לא יישמר"
                    + " לפעם הבאה");
        }
        return String.join(" · ", parts);
    }
    /** תצוגה חיה של הבא בתור: כותרת מבוקרת ושם
     *  השיר הבא כפי שהוא (שם פרטי, לא מתורגם),
     *  או כן כשאקראי/סוף/יחיד/לא בתור/אין תור. */
    static String discoverPreviewText(int queueIndex,
            int queueSize, boolean shuffle,
            int repeatMode, String nextTitle) {
        int size = Math.max(0, queueSize);
        boolean inQueue = queueIndex >= 0
                && queueIndex < size;
        String title = nextTitle == null ? ""
                : nextTitle.trim();
        if (inQueue && size > 1) {
            int next = Logic.discoverNextIndex(
                    queueIndex, size, shuffle,
                    repeatMode);
            if (next == -2) {
                return "הבא באקראי בערבוב"
                        + "\nייבחר שיר אחר מהתור";
            }
            if (next >= 0) {
                String head = next == 0
                        && queueIndex > 0
                        ? "הבא מראש התור"
                        : "הבא בתור";
                return title.isEmpty() ? head
                        : head + "\n" + title;
            }
            return "סוף התור\nאין שיר הבא בתור";
        }
        if (inQueue) {
            return "שיר יחיד בתור"
                    + "\nאין שיר הבא בתור";
        }
        if (size > 1) {
            return "השיר לא בתור הנוכחי"
                    + "\nתור של " + size + " שירים";
        }
        return "אין תור כרגע"
                + "\nרדיו יבנה תור מהשיר הזה";
    }
    /** דרך עם הסבר כן על הכותרת עצמה. */
    static String discoverOptionLabel(int kind) {
        if (kind == DISCOVER_SIMILAR) {
            return "שירים דומים"
                    + " — מתחת לנגן, בלי לעצור";
        }
        if (kind == DISCOVER_SHORT) {
            return "גרסאות קצרות"
                    + " — חיפוש גרסה קצרה קיימת";
        }
        return "רדיו מהשיר"
                + " — תור חדש מהשיר הזה";
    }
    /** כפתור הפעולה עצמו, כמו האריחים הישנים. */
    static String discoverButtonLabel(int kind) {
        if (kind == DISCOVER_SIMILAR) {
            return "♫ שירים דומים";
        }
        if (kind == DISCOVER_SHORT) {
            return "⏱ גרסאות קצרות לשיר";
        }
        return "◎ רדיו מהשיר";
    }
    /** סיבה כנה לפני הקשה, כפי שהקוד באמת: שלוש
     *  הדרכים מחפשות ברשת, ובלי אינטרנט אין מה
     *  לחפש. השאר זמין גם באורח — התוצאה מוצגת,
     *  ורק שמירת התור לא, כמו שנאמר ביעד. */
    static String discoverOptionUnavailable(int kind,
            boolean online) {
        return online ? "" : "אין אינטרנט כרגע";
    }
    /** יעד כן לפני הקשה: מה יקרה באמת בכל דרך.
     *  רדיו בונה תור חדש של עד 25 עם השיר הזה
     *  ראשון ומחליף את התור הנוכחי (כישלון לא
     *  מחליף כלום); דומים מציגים עד 6 מתחת לנגן
     *  בלי לשנות שיר/תור (במיקוד יוצאים ממנו);
     *  קצרות עוזב לחיפוש גרסה קיימת בלי לשנות
     *  תור, גם כשהשיר לא ארוך. באורח נאמר כן
     *  שהתור החדש לא יישמר לפעם הבאה. */
    static String discoverOptionTarget(int kind,
            int queueSize, long durationSec,
            boolean online, boolean guest,
            boolean focusMode) {
        String why = discoverOptionUnavailable(kind,
                online);
        if (!why.isEmpty()) {
            return why + " · אפשר לסגור ולנסות"
                    + " שוב כשיש חיבור";
        }
        java.util.List<String> parts =
                new ArrayList<>();
        int size = Math.max(0, queueSize);
        if (kind == DISCOVER_RADIO) {
            parts.add("יבנה תור חדש של עד 25"
                    + " שירים קשורים");
            parts.add("השיר הזה ראשון בתור החדש");
            if (size > 1) {
                parts.add("התור הנוכחי של " + size
                        + " שירים יוחלף");
            } else if (size == 1) {
                parts.add("התור הנוכחי של שיר אחד"
                        + " יוחלף");
            } else {
                parts.add("אין תור נוכחי שיוחלף");
            }
            parts.add("אם לא יימצאו שירים קשורים,"
                    + " התור הנוכחי נשאר");
            if (guest) {
                parts.add("באורח התור החדש לא"
                        + " יישמר לפעם הבאה");
            }
        } else if (kind == DISCOVER_SIMILAR) {
            parts.add("יוצגו עד 6 שירים קשורים"
                    + " מתחת לנגן");
            parts.add("השיר והתור לא משתנים");
            if (focusMode) {
                parts.add("יוצאים ממצב מיקוד"
                        + " כדי לראות אותם");
            }
        } else {
            parts.add("ייפתח חיפוש גרסאות קצרות"
                    + " קיימות");
            if (discoverLongSong(durationSec)) {
                parts.add("השיר ארוך");
                parts.add(shareClockText(durationSec));
            } else if (durationSec > 0) {
                parts.add("השיר לא ארוך");
                parts.add(shareClockText(durationSec));
                parts.add("החיפוש עדיין אפשרי");
            } else {
                parts.add("משך השיר לא ידוע");
            }
            parts.add("עוזבים את הנגן לחיפוש");
            parts.add("התור לא משתנה");
        }
        return String.join(" · ", parts);
    }

    /** UI59.3: שמירות מהשיר נגישות באמת — עד
     *  עכשיו שבעה אריחים מפוזרים בשתי קבוצות
     *  בתפריט הנגן („סימנייה כאן“ עם תווית מצב
     *  ארוכה בלי זמן ובלי שורה, „סימניות בשיר
     *  (n)“, „סימנייה הבאה“, מתג שורה אהובה בלי
     *  איזו שורה/זמן, „שורות אהובות (n)“ בקבוצת
     *  הקפיצה, ו„הערה לשורה“/„הערות בשיר (n)“
     *  בקבוצת התעתיק) פעלו מיד בעיוורון: שמירה
     *  בלי לדעת לאן, הערה בלי לדעת לאיזו שורה
     *  (ובלי שורה נוכחית היא נכתבה בשקט לשורה
     *  הראשונה), וספירות מפוזרות. כאן מצב/יעד/
     *  סיבה טהורים לאריח חי אחד ולדיאלוג דק
     *  אחד: ספירות אמיתיות, שורה וזמן לפני כל
     *  הקשה, ✓ לשורה אהובה מסומנת, ויעד כן לכל
     *  דרך. באורח כתיבה חסומה עם סיבה כנה
     *  ורשימות/קפיצות עובדות, כמו שהקוד באמת.
     *  כשר ורגיל אותו דיאלוג נקי, בלי שום אזכור
     *  תמונות/וידאו; בלי רומנטי. */
    static final int SAVES_BOOKMARK = 0;
    static final int SAVES_BOOKMARKS = 1;
    static final int SAVES_NEXT = 2;
    static final int SAVES_FAV = 3;
    static final int SAVES_FAVS = 4;
    static final int SAVES_NOTE = 5;
    static final int SAVES_NOTES = 6;
    /** סך כל השמירות בשיר, בלי ספירה שלילית
     *  מגיבוי פגום. */
    static int savesTotal(int bookmarks, int favs,
            int notes) {
        return Math.max(0, bookmarks)
                + Math.max(0, favs)
                + Math.max(0, notes);
    }
    /** חלק ספירה מבוקר אחד, יחיד/רבים כפי
     *  שהעברית באמת. */
    static String savesCountPart(int kind, int count) {
        int n = Math.max(0, count);
        if (kind == SAVES_BOOKMARKS) {
            return n == 1 ? "סימנייה אחת"
                    : "סימניות " + n;
        }
        if (kind == SAVES_FAVS) {
            return n == 1 ? "שורה אהובה אחת"
                    : "שורות אהובות " + n;
        }
        return n == 1 ? "הערה אחת" : "הערות " + n;
    }
    /** תווית אריח חיה: ספירות אמיתיות לפני
     *  ההקשה, או כן כשאין שמירות/באורח. */
    static String savesTileLabel(int bookmarks,
            int favs, int notes, boolean guest) {
        java.util.List<String> parts =
                new ArrayList<>();
        if (bookmarks > 0) {
            parts.add(savesCountPart(
                    SAVES_BOOKMARKS, bookmarks));
        }
        if (favs > 0) {
            parts.add(savesCountPart(
                    SAVES_FAVS, favs));
        }
        if (notes > 0) {
            parts.add(savesCountPart(
                    SAVES_NOTES, notes));
        }
        if (parts.isEmpty()) {
            parts.add(guest
                    ? "באורח שמירות חדשות לא נשמרות"
                    : "עוד אין שמירות בשיר הזה");
        } else if (guest) {
            parts.add("באורח שמירות חדשות לא נשמרות");
        }
        return "⚑ שמירות מהשיר: "
                + String.join(" · ", parts);
    }
    /** ערך קצר לאריח עצמו, בלי לחתוך את המצב. */
    static String savesTileDisplay(int bookmarks,
            int favs, int notes, boolean guest) {
        int total = savesTotal(bookmarks, favs, notes);
        if (total > 0) {
            return "⚑ שמירות: " + total
                    + (guest ? " · אורח" : "");
        }
        return guest ? "⚑ שמירות: אורח"
                : "⚑ שמירות: אין עדיין";
    }
    /** מצב כן בראש הדיאלוג: ספירות, שורה
     *  נוכחית ואורח — בלי שעון רץ לקורא המסך. */
    static String savesStateText(int bookmarks,
            int favs, int notes, boolean hasLines,
            int lineIdx, boolean guest) {
        java.util.List<String> parts =
                new ArrayList<>();
        if (savesTotal(bookmarks, favs, notes) == 0) {
            parts.add("עוד אין שמירות בשיר הזה");
        } else {
            if (bookmarks > 0) {
                parts.add(savesCountPart(
                        SAVES_BOOKMARKS, bookmarks));
            }
            if (favs > 0) {
                parts.add(savesCountPart(
                        SAVES_FAVS, favs));
            }
            if (notes > 0) {
                parts.add(savesCountPart(
                        SAVES_NOTES, notes));
            }
        }
        if (!hasLines) {
            parts.add("אין מילים עדיין");
        } else if (lineIdx < 0) {
            parts.add("עוד אין שורה נוכחית");
        } else {
            parts.add("שורה " + (lineIdx + 1));
        }
        if (guest) {
            parts.add("באורח שמירות חדשות לא נשמרות");
            parts.add("רשימות וקפיצות עובדות גם באורח");
        }
        return String.join(" · ", parts);
    }
    /** תצוגה חיה מהמקום הנוכחי: שורה וזמן
     *  וסימוני אהובה/הערה בכותרת מבוקרת, שורת
     *  תעתיק כפי שהיא בגוף וממוסכת בהסתרת־
     *  תרגול גם לקורא המסך, או כן כשאין שורה. */
    static String savesPreviewText(boolean hasLines,
            int lineIdx, boolean hidden,
            String lineHe, double posSec,
            boolean favActive, boolean hasNote) {
        java.util.List<String> head =
                new ArrayList<>();
        if (!hasLines) {
            head.add("אין מילים עדיין");
        } else if (lineIdx < 0) {
            head.add("עוד אין שורה נוכחית");
        } else {
            head.add("שורה " + (lineIdx + 1));
        }
        head.add(shareClockText(posSec));
        if (favActive) head.add("♥ שורה אהובה ✓");
        if (hasNote) head.add("✎ יש הערה לשורה הזו");
        String headText = String.join(" · ", head);
        String he = lineHe == null ? ""
                : lineHe.trim();
        if (hasLines && lineIdx >= 0
                && !he.isEmpty()) {
            return headText + "\n" + (hidden
                    ? Logic.maskTranslitLine(he) : he);
        }
        if (!hasLines || lineIdx < 0) {
            return headText + "\n"
                    + "אפשר לשמור סימנייה לפי"
                    + " המקום הנוכחי";
        }
        return headText;
    }
    /** דרך עם הסבר כן על הכותרת עצמה, ומצב
     *  מסומן/קיים נראה לפני ההקשה. */
    static String savesOptionLabel(int kind,
            boolean favActive, boolean hasNote) {
        if (kind == SAVES_BOOKMARKS) {
            return "סימניות בשיר — רשימה וקפיצה";
        }
        if (kind == SAVES_NEXT) {
            return "סימנייה הבאה — קפיצה קדימה";
        }
        if (kind == SAVES_FAV) {
            return favActive
                    ? "שורה אהובה — מסומנת ✓"
                    : "שורה אהובה — סימון המקום הזה";
        }
        if (kind == SAVES_FAVS) {
            return "שורות אהובות — רשימה וקפיצה";
        }
        if (kind == SAVES_NOTE) {
            return hasNote
                    ? "הערה לשורה — עריכת ההערה הקיימת"
                    : "הערה לשורה — כתיבת הערה אישית";
        }
        if (kind == SAVES_NOTES) {
            return "הערות בשיר — רשימה ועריכה";
        }
        return "סימנייה כאן — שמירת המקום הזה";
    }
    /** כפתור הפעולה עצמו, כמו האריחים הישנים
     *  ועם ספירה/יעד/✓ אמיתיים. */
    static String savesButtonLabel(int kind,
            int bookmarks, int favs, int notes,
            double nextSec, boolean favActive,
            boolean hasNote) {
        if (kind == SAVES_BOOKMARKS) {
            return "⚑ סימניות בשיר ("
                    + Math.max(0, bookmarks) + ")";
        }
        if (kind == SAVES_NEXT) {
            return nextSec >= 0
                    ? "⚑ סימנייה הבאה: "
                            + shareClockText(nextSec)
                    : "⚑ סימנייה הבאה";
        }
        if (kind == SAVES_FAV) {
            return favActive ? "♥ שורה אהובה ✓"
                    : "♡ סמן שורה אהובה";
        }
        if (kind == SAVES_FAVS) {
            return "♥ שורות אהובות ("
                    + Math.max(0, favs) + ")";
        }
        if (kind == SAVES_NOTE) {
            return hasNote ? "✎ ערוך הערה לשורה"
                    : "✎ הערה לשורה";
        }
        if (kind == SAVES_NOTES) {
            return "✎ הערות בשיר ("
                    + Math.max(0, notes) + ")";
        }
        return "⚑ סימנייה כאן";
    }
    /** סיבה כנה לפני הקשה, כפי שהקוד באמת:
     *  כתיבה באורח לא נשמרת ב־Store, הערה
     *  דורשת מילים, קפיצה הבאה דורשת יעד
     *  קדימה; רשימות תמיד נפתחות לקריאה. */
    static String savesOptionUnavailable(int kind,
            int bookmarks, double nextSec,
            boolean hasLines, boolean guest) {
        if (kind == SAVES_BOOKMARK && guest) {
            return "במצב אורח סימניות לא נשמרות";
        }
        if (kind == SAVES_NEXT) {
            return nextBookmarkUnavailable(
                    bookmarks, nextSec);
        }
        if (kind == SAVES_FAV && guest) {
            return "במצב אורח שורות אהובות"
                    + " לא נשמרות";
        }
        if (kind == SAVES_NOTE) {
            if (!hasLines) {
                return "עוד אין מילים לשיר הזה";
            }
            if (guest) {
                return "במצב אורח הערות לא נשמרות";
            }
        }
        return "";
    }
    /** יעד כן לפני הקשה: מה יקרה באמת בכל
     *  דרך — שמירה לפי המקום והזמן הנוכחיים
     *  (קרובה באותה שנייה מוחלפת), רשימה עם
     *  קפיצה/מחיקה, קפיצה הבאה שנשארת בדיאלוג
     *  לקפיצה נוספת, מתג אהובה, ועורך הערה
     *  לשורה האמיתית (בלי שורה נוכחית — לשורה
     *  הראשונה, ונאמר כן). באורח נאמר מה
     *  עובד ומה לא נשמר. */
    static String savesOptionTarget(int kind,
            int bookmarks, int favs, int notes,
            boolean hasLines, int lineIdx,
            double posSec, double nextSec,
            boolean favActive, boolean hasNote,
            boolean guest) {
        String why = savesOptionUnavailable(kind,
                bookmarks, nextSec, hasLines, guest);
        if (!why.isEmpty()) {
            return why + " · אפשר לבחור דרך אחרת";
        }
        java.util.List<String> parts =
                new ArrayList<>();
        String linePart = !hasLines
                ? "אין מילים עדיין"
                : lineIdx < 0
                        ? "עוד אין שורה נוכחית"
                        : "שורה " + (lineIdx + 1);
        if (kind == SAVES_BOOKMARK) {
            parts.add("יישמר המקום הנוכחי");
            parts.add(shareClockText(posSec));
            parts.add(linePart);
            parts.add("סימנייה קרובה באותה שנייה"
                    + " תוחלף");
            parts.add("הדיאלוג נשאר פתוח");
        } else if (kind == SAVES_BOOKMARKS) {
            if (bookmarks > 0) {
                parts.add("הרשימה תיפתח");
                parts.add(savesCountPart(
                        SAVES_BOOKMARKS, bookmarks));
                parts.add("הקשה קופצת בדיוק לשם");
                parts.add("מחיקה עם ביטול");
                if (guest) {
                    parts.add("באורח מחיקה לא נשמרת");
                }
            } else {
                parts.add("עוד אין סימניות בשיר הזה");
                parts.add(guest
                        ? "באורח שמירה חדשה לא נשמרת"
                        : "ברשימה אפשר לשמור"
                                + " סימנייה כאן");
            }
        } else if (kind == SAVES_NEXT) {
            parts.add("קפיצה לסימנייה ב־"
                    + shareClockText(nextSec));
            parts.add("הדיאלוג נשאר פתוח"
                    + " לקפיצה הבאה");
        } else if (kind == SAVES_FAV) {
            parts.add(favActive
                    ? "הסימון יוסר מהמקום הזה"
                    : "המקום הזה יסומן באהובות");
            parts.add(shareClockText(posSec));
            parts.add(linePart);
            parts.add("הדיאלוג נשאר פתוח");
        } else if (kind == SAVES_FAVS) {
            if (favs > 0) {
                parts.add("הרשימה תיפתח");
                parts.add(savesCountPart(
                        SAVES_FAVS, favs));
                parts.add("הקשה קופצת בדיוק לשם");
                parts.add("מחיקה עם ביטול");
                if (guest) {
                    parts.add("באורח מחיקה לא נשמרת");
                }
            } else {
                parts.add("עוד אין שורות אהובות"
                        + " בשיר הזה");
                parts.add(guest
                        ? "באורח סימון חדש לא נשמר"
                        : "ברשימה אפשר לסמן"
                                + " את המקום הזה");
            }
        } else if (kind == SAVES_NOTE) {
            int noteLine = lineIdx >= 0 ? lineIdx : 0;
            parts.add(hasNote
                    ? "ייפתח עורך ההערה הקיימת"
                    : "ייפתח עורך הערה אישית");
            parts.add("שורה " + (noteLine + 1));
            if (lineIdx < 0) {
                parts.add("עוד אין שורה נוכחית");
            }
            parts.add(hasNote
                    ? "ריק מוחק את ההערה"
                    : "ההערה תופיע מתחת לשורה");
        } else {
            if (notes > 0) {
                parts.add("הרשימה תיפתח");
                parts.add(savesCountPart(
                        SAVES_NOTES, notes));
                parts.add("הקשה קופצת לשורה");
                parts.add("עריכה ומחיקה עם ביטול");
                if (guest) {
                    parts.add("באורח עריכה ומחיקה"
                            + " לא נשמרות");
                }
            } else {
                parts.add("עוד אין הערות בשיר הזה");
                parts.add(guest
                        ? "באורח הערה חדשה לא נשמרת"
                        : "אפשר לכתוב הערה"
                                + " לשורה הנוכחית");
            }
        }
        return String.join(" · ", parts);
    }

    /** UI59.4: מועדפים, דירוג ורשימות נגישים באמת —
     *  עד עכשיו שלושה מקומות מפוזרים בתפריט הנגן
     *  וסביבו פעלו בלי מצב אחד ובלי יעד לפני הקשה:
     *  „+ הוסף לפלייליסט“ בלי לדעת באילו רשימות
     *  השיר כבר נמצא וכמה שירים בכל רשימה (ובאורח
     *  האריח דהה בלי לפתוח כלום, ובשיר מקומי
     *  ההוספה נכשלה בשקט ונקראה „כבר בפלייליסט“),
     *  אריח דירוג נפרד שסגר את הדיאלוג בכל הקשה,
     *  ומועדפים רק בלב קטן בנגן ובתוך דיאלוג
     *  ההורדה. כאן מצב/יעד/סיבה טהורים לאריח חי
     *  אחד ולדיאלוג דק אחד: מועדפים ✓/עוד־לא,
     *  כוכבי הדירוג או „לא דורג“, ובכמה פלייליסטים
     *  השיר נמצא — לפני כל הקשה. באורח קריאת
     *  המצב עובדת וכתיבה חסומה עם סיבה כנה, כמו
     *  ש־Store באמת; שיר שלא נשמר במועדפים
     *  וברשימות (קובץ מקומי) נאמר כן, והדירוג
     *  עדיין עובד עליו. כשר ורגיל אותו דיאלוג
     *  נקי, בלי שום אזכור תמונות/וידאו; בלי
     *  רומנטי. */
    static final int FAVR_FAV = 0;
    static final int FAVR_RATE = 1;
    static final int FAVR_CLEAR = 2;
    static final int FAVR_NEW = 3;
    static final int FAVR_LIST = 4;
    /** כוכבי דירוג מלאים/ריקים, 0–5, בלי תמונות —
     *  כשר ורגיל אותו סימון נקי. */
    static String favRateStars(int rating) {
        int n = Math.max(0, Math.min(5, rating));
        StringBuilder b = new StringBuilder();
        for (int i = 1; i <= 5; i++) {
            b.append(i <= n ? "★" : "☆");
        }
        return b.toString();
    }
    /** חלק מועדפים מבוקר אחד, ✓ כששמור. */
    static String favRateFavPart(boolean favorite) {
        return favorite ? "במועדפים ✓"
                : "עוד לא במועדפים";
    }
    /** חלק דירוג מבוקר אחד, „לא דורג“ כן במקום
     *  כוכבים ריקים מנחשים. */
    static String favRateRatingPart(int rating) {
        return rating > 0 ? favRateStars(rating)
                : "לא דורג";
    }
    /** חלק פלייליסטים מבוקר אחד: בכמה רשימות
     *  השיר נמצא, או כן כשאין רשימות בכלל. */
    static String favRatePlaylistPart(int inCount,
            int totalLists) {
        int in = Math.max(0, inCount);
        int total = Math.max(0, totalLists);
        if (total <= 0) return "עוד אין פלייליסטים";
        if (in <= 0) return "לא בפלייליסט";
        if (in == 1) {
            return "פלייליסט אחד עם השיר";
        }
        return in + " פלייליסטים עם השיר";
    }
    /** תווית אריח חיה: מועדפים, דירוג ורשימות
     *  אמיתיים לפני ההקשה, או כן באורח. */
    static String favRateTileLabel(boolean favorite,
            int rating, int inCount, int totalLists,
            boolean guest) {
        java.util.List<String> parts =
                new ArrayList<>();
        parts.add(favRateFavPart(favorite));
        parts.add(favRateRatingPart(rating));
        parts.add(favRatePlaylistPart(inCount,
                totalLists));
        if (guest) {
            parts.add("באורח שמירות אישיות"
                    + " לא נשמרות");
        }
        return "♥ מועדפים, דירוג ורשימות: "
                + String.join(" · ", parts);
    }
    /** ערך קצר לאריח עצמו, בלי לחתוך את המצב. */
    static String favRateTileDisplay(boolean favorite,
            int rating, int inCount, boolean guest) {
        java.util.List<String> parts =
                new ArrayList<>();
        if (favorite) parts.add("♥✓");
        int r = Math.max(0, Math.min(5, rating));
        if (r > 0) parts.add("★" + r);
        if (inCount > 0) {
            parts.add("רשימות " + inCount);
        }
        if (parts.isEmpty()) {
            return guest
                    ? "♥ מועדפים ודירוג: אורח"
                    : "♥ מועדפים ודירוג: אין עדיין";
        }
        return "♥ מועדפים ודירוג: "
                + String.join(" · ", parts)
                + (guest ? " · אורח" : "");
    }
    /** מצב כן בראש הדיאלוג: מועדפים, דירוג,
     *  רשימות, שיר שלא נשמר ואורח. */
    static String favRateStateText(boolean favorite,
            int rating, int inCount, int totalLists,
            boolean guest, boolean savable) {
        java.util.List<String> parts =
                new ArrayList<>();
        parts.add(favRateFavPart(favorite));
        parts.add(rating > 0
                ? "הדירוג שלך: " + favRateStars(rating)
                : "עוד לא דירגת את השיר הזה");
        parts.add(favRatePlaylistPart(inCount,
                totalLists));
        if (!savable) {
            parts.add("השיר הזה לא נשמר במועדפים"
                    + " וברשימות");
        }
        if (guest) {
            parts.add("באורח שמירות אישיות"
                    + " לא נשמרות");
            parts.add("קריאת המצב עובדת גם באורח");
        }
        return String.join(" · ", parts);
    }
    /** תצוגה חיה של השיר הזה: מצב מבוקר בכותרת,
     *  שמות הרשימות שהשיר בהן בגוף כפי שהם
     *  (שמות משתמש, לא עוברים tr), או כן כשאין. */
    static String favRatePreviewText(boolean favorite,
            int rating, int inCount, int totalLists,
            String namesJoined) {
        String head = favRateFavPart(favorite)
                + " · " + favRateRatingPart(rating)
                + " · " + favRatePlaylistPart(inCount,
                        totalLists);
        String names = namesJoined == null ? ""
                : namesJoined.trim();
        if (inCount > 0 && !names.isEmpty()) {
            return head + "\n" + names;
        }
        return head + "\n" + (totalLists <= 0
                ? "עוד אין פלייליסטים — אפשר ליצור"
                        + " רשימה חדשה"
                : "השיר עוד לא בפלייליסט אחד");
    }
    /** דרך עם הסבר כן על הכותרת עצמה, ומצב
     *  מסומן/קיים נראה לפני ההקשה. */
    static String favRateOptionLabel(int kind,
            boolean favorite, int rating, int stars,
            boolean inList) {
        if (kind == FAVR_RATE) {
            return stars == rating && rating > 0
                    ? "דירוג — הדירוג שלך ✓"
                    : "דירוג — בחירת כוכבים";
        }
        if (kind == FAVR_CLEAR) {
            return "ניקוי דירוג — חזרה לבלי דירוג";
        }
        if (kind == FAVR_NEW) {
            return "רשימה חדשה — יצירה והוספת השיר";
        }
        if (kind == FAVR_LIST) {
            return inList
                    ? "פלייליסט — השיר בפנים ✓"
                    : "פלייליסט — הוספת השיר";
        }
        return favorite
                ? "מועדפים — השיר שמור ✓"
                : "מועדפים — שמירת השיר";
    }
    /** ספירת שירים ברשימה אחת, יחיד/רבים/ריקה
     *  כפי שהעברית באמת. */
    static String favRateListCountPart(int count) {
        int n = Math.max(0, count);
        if (n <= 0) return "רשימה ריקה";
        if (n == 1) return "שיר אחד ברשימה";
        return n + " שירים ברשימה";
    }
    /** כפתור הפעולה עצמו, עם ✓/ספירה/יעד
     *  אמיתיים; שם רשימה הוא שם משתמש כפי שהוא. */
    static String favRateButtonLabel(int kind,
            boolean favorite, int rating, int stars,
            String listName, int listCount,
            boolean inList) {
        if (kind == FAVR_RATE) {
            int s = Math.max(1, Math.min(5, stars));
            return favRateStars(s) + " · "
                    + (s == rating
                            ? "הדירוג שלך ✓"
                            : "דרג " + s + " כוכבים");
        }
        if (kind == FAVR_CLEAR) {
            return "✕ נקה דירוג";
        }
        if (kind == FAVR_NEW) {
            return "＋ רשימה חדשה"
                    + " · השיר יתווסף אליה";
        }
        if (kind == FAVR_LIST) {
            String name = listName == null ? ""
                    : listName.trim();
            return (inList ? "✓ " : "＋ ")
                    + "״" + name + "״ · "
                    + favRateListCountPart(listCount)
                    + " · " + (inList
                            ? "הקשה מסירה"
                            : "הקשה מוסיפה");
        }
        return favorite
                ? "♥ במועדפים ✓ · הקשה מסירה"
                : "♡ הוסף למועדפים";
    }
    /** סיבה כנה לפני הקשה, כפי שהקוד באמת:
     *  כתיבה באורח לא נשמרת ב־Store, שיר מקומי
     *  לא נכנס למועדפים/רשימות, כוכב נבחר־כבר
     *  וניקוי בלי דירוג הם לא פעולה. */
    static String favRateOptionUnavailable(int kind,
            int rating, int stars, boolean guest,
            boolean savable) {
        if (kind == FAVR_FAV) {
            if (guest) {
                return "במצב אורח מועדפים לא נשמרים";
            }
            if (!savable) {
                return "השיר הזה לא נשמר במועדפים"
                        + " וברשימות";
            }
            return "";
        }
        if (kind == FAVR_RATE) {
            if (guest) {
                return "במצב אורח דירוג לא נשמר";
            }
            if (stars == rating && rating > 0) {
                return "זה כבר הדירוג שלך";
            }
            return "";
        }
        if (kind == FAVR_CLEAR) {
            if (guest) {
                return "במצב אורח דירוג לא נשמר";
            }
            if (rating <= 0) {
                return "עוד לא דירגת את השיר הזה";
            }
            return "";
        }
        if (guest) {
            return "במצב אורח רשימות לא נשמרות";
        }
        if (!savable) {
            return "השיר הזה לא נשמר במועדפים"
                    + " וברשימות";
        }
        return "";
    }
    /** יעד כן לפני הקשה: מה יקרה באמת בכל דרך,
     *  והדיאלוג נשאר פתוח להחזרה מיד במקום
     *  סגירה בכל הקשה כמו הדיאלוגים הישנים. */
    static String favRateOptionTarget(int kind,
            boolean favorite, int rating, int stars,
            boolean inList, int totalLists,
            boolean guest, boolean savable) {
        String why = favRateOptionUnavailable(kind,
                rating, stars, guest, savable);
        if (!why.isEmpty()) {
            return why + " · אפשר לבחור דרך אחרת";
        }
        if (kind == FAVR_RATE) {
            int s = Math.max(1, Math.min(5, stars));
            return "הדירוג יהיה " + s + " כוכבים"
                    + " · משפיע על מיקס וגילוי"
                    + " · הדיאלוג נשאר פתוח";
        }
        if (kind == FAVR_CLEAR) {
            return "הכוכבים " + favRateStars(rating)
                    + " יימחקו · אפשר לדרג שוב מיד"
                    + " · הדיאלוג נשאר פתוח";
        }
        if (kind == FAVR_NEW) {
            return totalLists <= 0
                    ? "ייפתח שם לרשימה הראשונה"
                            + " · השיר יתווסף אליה מיד"
                    : "ייפתח שם לרשימה חדשה"
                            + " · השיר יתווסף אליה מיד";
        }
        if (kind == FAVR_LIST) {
            return inList
                    ? "השיר יוסר מהרשימה הזו"
                            + " · הדיאלוג נשאר פתוח"
                            + " ואפשר להחזיר מיד"
                    : "השיר יתווסף לרשימה הזו"
                            + " · הדיאלוג נשאר פתוח";
        }
        return favorite
                ? "השיר יוסר מהמועדפים"
                        + " · הדיאלוג נשאר פתוח"
                        + " ואפשר להחזיר מיד"
                : "השיר יישמר במועדפים"
                        + " · הדיאלוג נשאר פתוח";
    }
    /** יעד מקטע הדירוג: הדירוג הנוכחי ומה
     *  הקשה על כוכב עושה, לפני ההקשה. */
    static String favRateRatingSectionTarget(
            int rating, boolean guest) {
        String base = rating > 0
                ? "הדירוג שלך: " + favRateStars(rating)
                        + " · הקשה על כוכב אחר"
                        + " משנה מיד"
                : "עוד לא דירגת את השיר הזה"
                        + " · הקשה על כוכבים"
                        + " מדרגת מיד";
        return guest
                ? base + " · במצב אורח דירוג לא נשמר"
                : base;
    }
    /** יעד מקטע הרשימות: בכמה רשימות השיר
     *  נמצא ומה הקשה על רשימה עושה. */
    static String favRateListsSectionTarget(
            int inCount, int totalLists,
            boolean guest, boolean savable) {
        if (!savable) {
            return "השיר הזה לא נשמר במועדפים"
                    + " וברשימות"
                    + " · אפשר לבחור דרך אחרת";
        }
        String base = totalLists <= 0
                ? "עוד אין פלייליסטים"
                        + " · אפשר ליצור רשימה חדשה"
                        + " והשיר יתווסף אליה"
                : favRatePlaylistPart(inCount,
                        totalLists)
                        + " · הקשה על רשימה מוסיפה"
                        + " או מסירה את השיר";
        return guest
                ? base + " · במצב אורח רשימות"
                        + " לא נשמרות"
                : base;
    }

    /** UI59.5: הורדה ושמירה נגישות באמת — עד
     *  עכשיו אריח התפריט היה „⬇ הורדה ושמירה“
     *  עיוור בלי מצב (שמור/ממתין/משלים/מקומי/
     *  איכות/WiFi) וסגר את התפריט, ובדיאלוג
     *  ההורדה לא הייתה שורת מצב חיה לקורא מסך,
     *  לא תצוגה חיה, ולא כותרת+יעד כן לפני כל
     *  הקשה: „איכות“ בלי מה היא עושה, מתג WiFi
     *  בלי מצב נבחר ובלי רשת נוכחית, מועדפים
     *  כפולים מהדיאלוג של UI59.4, ובשיר מקומי
     *  שמירה נכשלה בשקט ונקראה „הוסר מהשמורים“.
     *  כאן מצב/יעד/סיבה טהורים לאריח חי אחד
     *  ולדיאלוג דק אחד. כנות מוחלטת: אין הורדת
     *  או עקיפת יוטיוב — שמור הוא שיר+מילים+
     *  תעתיק באפליקציה, וקובץ מקומי/מותר בלבד
     *  מתנגן אופליין וגם במסך כבוי; ניגון שיר
     *  שמור דורש אינטרנט. באורח קריאת מצב
     *  עובדת, שמירה/ייבוא חסומים עם סיבה כנה,
     *  ואיכות/WiFi הן העדפות שנשמרות. כשר ורגיל
     *  אותו דיאלוג נקי, בלי שום אזכור תמונות/
     *  וידאו; בלי רומנטי. */
    static final int DLS_SAVE = 0;
    static final int DLS_QUALITY = 1;
    static final int DLS_WIFI = 2;
    static final int DLS_LIBRARY = 3;
    static final int DLS_IMPORT = 4;
    /** שמות איכות הורדה, כמו Logic, מבוקרים 0–2. */
    static String dlSaveQualityName(int quality) {
        int q = Math.max(0, Math.min(2, quality));
        return q == 0 ? "חיסכון"
                : q == 1 ? "בינונית" : "גבוהה";
    }
    /** חלק שמור מבוקר אחד: משלים/ממתין אינם
     *  „שמור ✓“ עד שהמילים באמת במכשיר. */
    static String dlSaveSavedPart(boolean saved,
            boolean pending, boolean fetching,
            boolean local) {
        if (fetching) return "משלים מילים לאופליין…";
        if (saved && pending) {
            return "ממתין להשלמת המילים";
        }
        if (saved) return "שמור באפליקציה ✓";
        if (local) return "קובץ מקומי במכשיר ✓";
        return "עוד לא שמור באפליקציה";
    }
    /** חלק איכות מבוקר אחד. */
    static String dlSaveQualityPart(int quality) {
        return "איכות " + dlSaveQualityName(quality);
    }
    /** חלק רשת מבוקר אחד. */
    static String dlSaveWifiPart(boolean wifiOnly) {
        return wifiOnly ? "WiFi בלבד" : "גם סלולרי";
    }
    /** חלק רשת נוכחית כן: WiFi/לא־WiFi/בלי
     *  אינטרנט, בלי לנחש סלולרי. */
    static String dlSaveNetworkPart(boolean online,
            boolean onWifi) {
        if (!online) return "עכשיו בלי אינטרנט";
        return onWifi ? "עכשיו ב־WiFi"
                : "עכשיו לא ב־WiFi";
    }
    /** ספירת שירים שמורים, יחיד/רבים/אפס. */
    static String dlSaveSavedCountPart(int count) {
        int n = Math.max(0, count);
        if (n <= 0) return "עוד אין שירים שמורים";
        if (n == 1) return "שיר שמור אחד";
        return n + " שירים שמורים";
    }
    /** ספירת קבצי שמע במכשיר, יחיד/רבים/אפס. */
    static String dlSaveLocalCountPart(int count) {
        int n = Math.max(0, count);
        if (n <= 0) {
            return "עוד אין קבצי שמע במכשיר";
        }
        if (n == 1) return "קובץ שמע אחד במכשיר";
        return n + " קבצי שמע במכשיר";
    }
    /** תווית אריח חיה: שמור/ממתין/משלים/מקומי,
     *  איכות ורשת אמיתיות לפני ההקשה, או כן
     *  באורח. */
    static String dlSaveTileLabel(boolean saved,
            boolean pending, boolean fetching,
            boolean local, int quality,
            boolean wifiOnly, boolean guest) {
        java.util.List<String> parts =
                new ArrayList<>();
        parts.add(dlSaveSavedPart(saved, pending,
                fetching, local));
        parts.add(dlSaveQualityPart(quality));
        parts.add(dlSaveWifiPart(wifiOnly));
        if (guest) {
            parts.add("באורח שמירה לא נשמרת");
        }
        return "⬇ הורדה ושמירה: "
                + String.join(" · ", parts);
    }
    /** ערך קצר לאריח עצמו, בלי לחתוך את המצב. */
    static String dlSaveTileDisplay(boolean saved,
            boolean pending, boolean fetching,
            boolean local, boolean guest) {
        if (fetching) return "⬇ הורדה: משלים מילים";
        if (saved && pending) {
            return "⬇ הורדה: ממתין למילים";
        }
        if (saved) return "⬇ הורדה: שמור ✓";
        if (local) return "⬇ הורדה: מקומי ✓";
        if (guest) return "⬇ הורדה: אורח";
        return "⬇ הורדה: עוד לא שמור";
    }
    /** מצב כן בראש הדיאלוג: שמור, איכות, רשת
     *  נוכחית, גבול הניגון ואורח. */
    static String dlSaveStateText(boolean saved,
            boolean pending, boolean fetching,
            boolean local, int quality,
            boolean wifiOnly, boolean online,
            boolean onWifi, boolean guest,
            boolean savable) {
        java.util.List<String> parts =
                new ArrayList<>();
        parts.add(dlSaveSavedPart(saved, pending,
                fetching, local));
        parts.add(dlSaveQualityPart(quality));
        parts.add(dlSaveWifiPart(wifiOnly));
        parts.add(dlSaveNetworkPart(online, onWifi));
        if (local) {
            parts.add("מתנגן אופליין וגם במסך כבוי");
        } else {
            parts.add("ניגון השיר דורש אינטרנט");
            if (!savable && !saved) {
                parts.add("השיר הזה לא נשמר"
                        + " באפליקציה");
            }
        }
        if (guest) {
            parts.add("באורח שמירה לא נשמרת");
            parts.add("קריאת המצב עובדת גם באורח");
        }
        return String.join(" · ", parts);
    }
    /** תצוגה חיה של השיר הזה: מצב מבוקר
     *  בכותרת, ספירות שמורים/קבצים בגוף, או כן
     *  כשאין עדיין כלום. */
    static String dlSavePreviewText(boolean saved,
            boolean pending, boolean fetching,
            boolean local, boolean haveLyrics,
            int savedCount, int localCount) {
        String head = dlSaveSavedPart(saved, pending,
                fetching, local)
                + " · " + (local
                        ? "מתנגן אופליין וגם במסך כבוי"
                        : saved && haveLyrics
                        ? "מילים ותעתיק במכשיר"
                        : saved && pending
                        ? "המילים יושלמו כשיהיה"
                                + " חיבור מתאים"
                        : haveLyrics
                        ? "מילים ותעתיק זמינים לשמירה"
                        : "עוד אין מילים לשיר הזה");
        return head + "\n"
                + dlSaveSavedCountPart(savedCount)
                + " · "
                + dlSaveLocalCountPart(localCount);
    }
    /** דרך עם הסבר כן על הכותרת עצמה, ומצב
     *  נבחר/קיים נראה לפני ההקשה. */
    static String dlSaveOptionLabel(int kind,
            boolean saved, boolean pending,
            boolean fetching, boolean local,
            int quality, boolean wifiOnly) {
        if (kind == DLS_QUALITY) {
            return "איכות הורדה ושמירה — "
                    + dlSaveQualityName(quality)
                    + " ✓";
        }
        if (kind == DLS_WIFI) {
            return "רשת להשלמה — "
                    + dlSaveWifiPart(wifiOnly)
                    + " ✓";
        }
        if (kind == DLS_LIBRARY) {
            return "ספריית שמורים — שירים וקבצים";
        }
        if (kind == DLS_IMPORT) {
            return "קובץ שמע שלי — שמירה מהמכשיר";
        }
        if (fetching) {
            return "שמירה באפליקציה — משלים מילים";
        }
        if (saved) {
            return "שמירה באפליקציה — השיר שמור ✓";
        }
        if (local) {
            return "שמירה באפליקציה — קובץ מקומי";
        }
        return "שמירה באפליקציה — שיר, מילים"
                + " ותעתיק";
    }
    /** כפתור הפעולה עצמו, עם ✓/ספירה/יעד
     *  אמיתיים; choice הוא איכות 0–2 או רשת
     *  1=WiFi בלבד, 0=גם סלולרי. */
    static String dlSaveButtonLabel(int kind,
            boolean saved, boolean pending,
            boolean fetching, int quality,
            int choice, boolean wifiOnly) {
        if (kind == DLS_QUALITY) {
            int q = Math.max(0, Math.min(2, choice));
            return (q == Math.max(0,
                    Math.min(2, quality)) ? "✓ " : "")
                    + dlSaveQualityName(q) + " · "
                    + (q == 0
                            ? "מילים ותעתיק בלבד"
                            : q == 1
                            ? "איזון איכות וחיסכון"
                            : "איכות מרבית וטעינה מראש");
        }
        if (kind == DLS_WIFI) {
            boolean only = choice != 0;
            return (only ? "WiFi בלבד"
                    : "גם בנתונים סלולריים")
                    + (only == wifiOnly ? " ✓" : "")
                    + " · " + (only
                            ? "השלמה רק ב־WiFi"
                            : "השלמה בכל רשת");
        }
        if (kind == DLS_LIBRARY) {
            return "⬇ ספריית שמורים";
        }
        if (kind == DLS_IMPORT) {
            return "⬇ שמור קובץ שמע שלי";
        }
        if (fetching) {
            return "◐ משלים מילים לאופליין…";
        }
        if (saved && pending) {
            return "◐ ממתין להשלמת המילים"
                    + " · הקשה מסירה מהשמורים";
        }
        if (saved) {
            return "⬇ שמור באפליקציה ✓"
                    + " · הקשה מסירה";
        }
        return "⬇ שמור שיר, מילים ותעתיק"
                + " באפליקציה";
    }
    /** סיבה כנה לפני הקשה, כפי שהקוד באמת:
     *  שמירה/ייבוא באורח לא נשמרים, השלמה
     *  באמצע לא מתבטלת, קובץ מקומי כבר במכשיר,
     *  שיר שלא נשמר, נבחר־כבר ומכסת קבצים. */
    static String dlSaveOptionUnavailable(int kind,
            boolean saved, boolean fetching,
            boolean guest, boolean savable,
            boolean local, int quality, int choice,
            boolean wifiOnly, int localCount) {
        if (kind == DLS_QUALITY) {
            return Math.max(0, Math.min(2, choice))
                    == Math.max(0,
                            Math.min(2, quality))
                    ? "זו כבר האיכות הנבחרת" : "";
        }
        if (kind == DLS_WIFI) {
            return (choice != 0) == wifiOnly
                    ? "זו כבר בחירת הרשת הנוכחית"
                    : "";
        }
        if (kind == DLS_LIBRARY) return "";
        if (kind == DLS_IMPORT) {
            if (guest) {
                return "במצב אורח קבצים לא נשמרים";
            }
            if (localCount >= 300) {
                return "הגעת למספר הקבצים המרבי"
                        + " במכשיר";
            }
            return "";
        }
        if (fetching) {
            return "משלים מילים לאופליין…";
        }
        if (guest) {
            return "במצב אורח שמירה לא נשמרת";
        }
        if (!saved && local) {
            return "קובץ מקומי כבר במכשיר";
        }
        if (!saved && !savable) {
            return "השיר הזה לא נשמר באפליקציה";
        }
        return "";
    }
    /** יעד כן לפני הקשה: מה יקרה באמת בכל דרך,
     *  כולל גבול יוטיוב ומסך כבוי, והדיאלוג
     *  נשאר פתוח להחזרה מיד. */
    static String dlSaveOptionTarget(int kind,
            boolean saved, boolean pending,
            boolean fetching, boolean guest,
            boolean savable, boolean local,
            boolean haveLyrics, boolean online,
            boolean onWifi, boolean wifiOnly,
            int quality, int choice,
            int savedCount, int localCount) {
        String why = dlSaveOptionUnavailable(kind,
                saved, fetching, guest, savable,
                local, quality, choice, wifiOnly,
                localCount);
        if (!why.isEmpty()) {
            return why + " · אפשר לבחור דרך אחרת";
        }
        if (kind == DLS_QUALITY) {
            int q = Math.max(0, Math.min(2, choice));
            if (q == 0) {
                return "חיסכון בנתונים"
                        + " · מילים ותעתיק בלבד"
                        + " · בלי טעינה מוקדמת של"
                        + " מילות השיר הבא";
            }
            if (q == 1) {
                return "איזון בין איכות לחיסכון"
                        + " · מילים ותעתיק"
                        + " · בלי טעינה מוקדמת של"
                        + " מילות השיר הבא";
            }
            return "איכות מרבית"
                    + " · מילות השיר הבא נטענות"
                    + " מראש כשמותר ברשת";
        }
        if (kind == DLS_WIFI) {
            return choice != 0
                    ? "השלמת מילים וטעינה מראש"
                            + " רק ב־WiFi"
                            + " · בלי WiFi השמירה"
                            + " ממתינה"
                    : "השלמת מילים וטעינה מראש"
                            + " גם בנתונים סלולריים"
                            + " · עלול לצרוך נתונים";
        }
        if (kind == DLS_LIBRARY) {
            return dlSaveSavedCountPart(savedCount)
                    + " · "
                    + dlSaveLocalCountPart(localCount)
                    + " · ייפתחו השמורים בספרייה"
                    + " · הדיאלוג ייסגר";
        }
        if (kind == DLS_IMPORT) {
            return "ייפתח בוחר קבצים מהמכשיר"
                    + " · הקובץ יישמר באפליקציה"
                    + " עם התקדמות"
                    + " · מתנגן אופליין וגם"
                    + " במסך כבוי";
        }
        if (saved && pending) {
            return "השיר יוסר מהשמורים"
                    + " וההמתנה תבוטל"
                    + " · הדיאלוג נשאר פתוח"
                    + " ואפשר להחזיר מיד";
        }
        if (saved) {
            return "השיר יוסר מרשימת השמורים"
                    + " · הדיאלוג נשאר פתוח"
                    + " ואפשר להחזיר מיד";
        }
        String tail = " · ניגון השיר דורש אינטרנט"
                + " · שמע מיוטיוב לא מורד"
                + " ולא נעקף";
        if (haveLyrics) {
            return "השיר, המילים והתעתיק"
                    + " יישמרו באפליקציה" + tail;
        }
        if (!online) {
            return "השיר יישמר והמילים יושלמו"
                    + " כשיהיה אינטרנט" + tail;
        }
        if (wifiOnly && !onWifi) {
            return "השיר יישמר וימתין ל־WiFi"
                    + " להשלמת המילים" + tail;
        }
        return "השיר יישמר והמילים יושלמו"
                + " עכשיו מהרשת" + tail;
    }
    /** יעד מקטע האיכות: על מה היא חלה ומה
     *  היא לא עושה, לפני ההקשה. */
    static String dlSaveQualitySectionTarget(
            int quality, boolean guest) {
        String base = dlSaveQualityPart(quality)
                + " · האיכות חלה על שמירה"
                + " וטעינה מראש"
                + " · לא מורידה שמע מיוטיוב";
        return guest
                ? base + " · באורח זו העדפה שנשמרת"
                : base;
    }
    /** יעד מקטע הרשת: בחירה נוכחית ורשת
     *  נוכחית אמיתיות לפני ההקשה. */
    static String dlSaveWifiSectionTarget(
            boolean wifiOnly, boolean online,
            boolean onWifi, boolean guest) {
        String base = dlSaveWifiPart(wifiOnly)
                + " · "
                + dlSaveNetworkPart(online, onWifi);
        return guest
                ? base + " · באורח זו העדפה שנשמרת"
                : base;
    }

    /** UI59.6: תור ניגון נגיש באמת — עד עכשיו
     *  בתפריט הנגן לא היה שום אריח תור: כדי לראות
     *  מקום בתור, מה הבא, לקפוץ לשיר, להסיר,
     *  לערבב או לנקות היה צריך לצאת לספרייה,
     *  ושם הכלים היו אייקונים בלי יעד לפני הקשה.
     *  כאן מצב/יעד/סיבה טהורים לאריח חי אחד
     *  ולדיאלוג דק אחד, רק ממה שהקוד באמת תומך:
     *  צפייה וקפיצה, הסרה, ערבוב/היפוך/מיון/
     *  כפילויות/ניקוי־התנגן בהמשך בלי לגעת
     *  בנוכחי, ערבוב חכם של כל התור, שמירת התור
     *  כרשימה חדשה, ניקוי עם אישור, ותור מלא
     *  בספרייה עם חיפוש והזזה. באורח שינויי
     *  התור עובדים עכשיו ולא נשמרים לפעם הבאה,
     *  ושמירת רשימה חסומה עם סיבה. כשר ורגיל
     *  אותו דיאלוג נקי; בלי רומנטי. */
    static final int QUEUE_LIST = 0;
    static final int QUEUE_SHUFFLE_REST = 1;
    static final int QUEUE_REVERSE_REST = 2;
    static final int QUEUE_SORT_REST = 3;
    static final int QUEUE_DEDUPE_REST = 4;
    static final int QUEUE_CLEAR_PLAYED = 5;
    static final int QUEUE_SMART_ALL = 6;
    static final int QUEUE_SAVE_LIST = 7;
    static final int QUEUE_CLEAR_ALL = 8;
    static final int QUEUE_LIBRARY = 9;
    /** ספירת שירים בתור, יחיד/רבים/אפס. */
    static String queueCountPart(int size) {
        int n = Math.max(0, size);
        if (n <= 0) return "התור ריק";
        if (n == 1) return "שיר אחד בתור";
        return n + " שירים בתור";
    }
    /** כמה נשאר אחרי הנוכחי, יחיד/רבים/אפס. */
    static String queueRestPart(int rest) {
        int n = Math.max(0, rest);
        if (n <= 0) return "אין המשך בתור";
        if (n == 1) return "שיר אחד בהמשך";
        return n + " שירים בהמשך";
    }
    /** כמה כבר התנגנו לפני הנוכחי. */
    static String queuePlayedPart(int played) {
        int n = Math.max(0, played);
        if (n <= 0) return "עוד לא התנגנו שירים בתור";
        if (n == 1) return "שיר אחד כבר התנגן";
        return n + " שירים כבר התנגנו";
    }
    /** מקום אמיתי בתור, או כן כשריק/לא בתור. */
    static String queuePlacePart(int index, int size) {
        int n = Math.max(0, size);
        if (n <= 0) return "התור ריק";
        if (index < 0 || index >= n) {
            return "השיר הנוכחי לא בתור";
        }
        if (n == 1) return "שיר יחיד בתור";
        return (index + 1) + " מתוך " + n;
    }
    /** מה הבא באמת: next הוא אינדקס הבא, -2
     *  כשערבוב יבחר באקראי, -1 כשאין הבא. */
    static String queueNextPart(int index, int size,
            int next, boolean shuffle, int repeatMode) {
        int n = Math.max(0, size);
        if (n <= 0) return "אין שיר הבא בתור";
        if (index < 0 || index >= n) {
            return "אין הבא מהשיר הזה";
        }
        if (n == 1) return "שיר יחיד בתור";
        if (shuffle || next == -2) {
            return "הבא באקראי בערבוב";
        }
        if (next == 0 && index == n - 1) {
            return "הבא מראש התור";
        }
        if (next >= 0) return "הבא בתור";
        return "סוף התור";
    }
    /** תווית אריח חיה: מקום, כמה שירים ומה
     *  הבא לפני ההקשה, או כן באורח/ריק/לא־בתור.
     *  שם השיר הבא עצמו מתווסף בתיאור האריח
     *  ובתצוגת הדיאלוג, לא עובר תרגום. */
    static String queueTileLabel(int index, int size,
            int next, boolean shuffle, int repeatMode,
            boolean guest) {
        int n = Math.max(0, size);
        java.util.List<String> parts =
                new ArrayList<>();
        parts.add(queuePlacePart(index, n));
        if (n > 0 && (index < 0 || index >= n)) {
            parts.add(queueCountPart(n));
        }
        if (guest) {
            parts.add("באורח התור לא נשמר לפעם הבאה");
        }
        if (n > 1 && index >= 0 && index < n) {
            parts.add(queueNextPart(index, n, next,
                    shuffle, repeatMode));
        }
        return "☰ תור: "
                + String.join(" · ", parts);
    }
    /** ערך קצר לאריח עצמו: מקום ומה הבא. */
    static String queueTileDisplay(int index, int size,
            int next, boolean shuffle, int repeatMode) {
        int n = Math.max(0, size);
        if (n <= 0) return "☰ תור: ריק";
        if (index < 0 || index >= n) {
            return "☰ תור (" + n + ") · לא בתור";
        }
        String base = "☰ תור: " + (index + 1)
                + "/" + n;
        if (n == 1) return base;
        if (shuffle || next == -2) {
            return base + " · ערבוב";
        }
        if (next >= 0) {
            return base + " · הבא " + (next + 1)
                    + "/" + n;
        }
        return base + " · סוף";
    }
    /** מצב כן בראש הדיאלוג: מקום, הבא, המשך,
     *  מה שהתנגן, חזרה ואורח. */
    static String queueStateText(int index, int size,
            int next, boolean shuffle, int repeatMode,
            boolean guest, int rest, int played) {
        int n = Math.max(0, size);
        java.util.List<String> parts =
                new ArrayList<>();
        parts.add(queuePlacePart(index, n));
        if (n > 0 && (index < 0 || index >= n)) {
            parts.add(queueCountPart(n));
        }
        if (n > 1 && index >= 0 && index < n) {
            parts.add(queueNextPart(index, n, next,
                    shuffle, repeatMode));
        }
        if (n > 0) {
            parts.add(queueRestPart(rest));
            if (played > 0) {
                parts.add(queuePlayedPart(played));
            }
        }
        if (repeatMode == 1) {
            parts.add("חזרה על השיר פעילה");
        } else if (repeatMode == 2) {
            parts.add("חזרה על התור פעילה");
        }
        if (guest) {
            parts.add("באורח שינויי התור עובדים"
                    + " עכשיו ולא נשמרים לפעם הבאה");
            parts.add("קריאת התור וקפיצה עובדות"
                    + " גם באורח");
        }
        if (n <= 0) {
            parts.add("אפשר להוסיף שירים או לפתוח"
                    + " את התור המלא בספרייה");
        }
        return String.join(" · ", parts);
    }
    /** כותרת תצוגה חיה של הנוכחי, בלי שם שיר. */
    static String queuePreviewHead(int index,
            int size) {
        int n = Math.max(0, size);
        if (n <= 0) return "התור עכשיו — ריק";
        if (index < 0 || index >= n) {
            return "השיר הנוכחי לא בתור — "
                    + queueCountPart(n);
        }
        return "השיר הנוכחי בתור — "
                + queuePlacePart(index, n);
    }
    /** כותרת תצוגה חיה של הבא, בלי שם שיר. */
    static String queueNextHead(int index, int size,
            int next, boolean shuffle, int repeatMode) {
        return queueNextPart(index, size, next,
                shuffle, repeatMode);
    }
    /** מצב שורה בתור: נוכחי/הבא/רגיל. */
    static String queueRowState(int row, int index,
            int next, boolean playing) {
        if (row >= 0 && row == index) {
            return playing ? "מתנגן עכשיו ✓"
                    : "השיר הנוכחי";
        }
        if (row >= 0 && row == next) {
            return "הבא בתור";
        }
        return "";
    }
    /** דרך עם הסבר כן על הכותרת עצמה. */
    static String queueOptionLabel(int kind, int size,
            int rest, int played, int dupes,
            boolean sorted, boolean guest,
            int savable) {
        switch (kind) {
            case QUEUE_SHUFFLE_REST:
                return "ערבוב ההמשך — בלי לגעת"
                        + " בנוכחי";
            case QUEUE_REVERSE_REST:
                return "היפוך ההמשך — בלי לגעת"
                        + " בנוכחי";
            case QUEUE_SORT_REST:
                return "סדר ההמשך — קצרים קודם";
            case QUEUE_DEDUPE_REST:
                return "כפילויות בהמשך — ניקוי בלי"
                        + " לגעת בנוכחי";
            case QUEUE_CLEAR_PLAYED:
                return "שירים שכבר התנגנו — ניקוי"
                        + " בלי לגעת בנוכחי";
            case QUEUE_SMART_ALL:
                return "ערבוב חכם — כל התור לפי טעם";
            case QUEUE_SAVE_LIST:
                return "שמירת התור — רשימה חדשה";
            case QUEUE_CLEAR_ALL:
                return "ניקוי התור — כל השירים";
            case QUEUE_LIBRARY:
                return "התור המלא — חיפוש והזזה"
                        + " בספרייה";
            default:
                return size > 0
                        ? "השירים בתור — הקשה קופצת"
                                + " לשיר"
                        : "השירים בתור — עוד אין"
                                + " שירים";
        }
    }
    /** כפתור הפעולה עצמו, עם ספירה אמיתית. */
    static String queueButtonLabel(int kind, int size,
            int rest, int played, int dupes,
            boolean sorted, boolean guest,
            int savable) {
        int n = Math.max(0, size);
        switch (kind) {
            case QUEUE_SHUFFLE_REST:
                return "⇄ ערבב את ההמשך ("
                        + Math.max(0, rest) + ")";
            case QUEUE_REVERSE_REST:
                return "⇅ הפוך את ההמשך ("
                        + Math.max(0, rest) + ")";
            case QUEUE_SORT_REST:
                return "↕ קצרים קודם בהמשך ("
                        + Math.max(0, rest) + ")";
            case QUEUE_DEDUPE_REST:
                return "✂ נקה כפילויות בהמשך ("
                        + Math.max(0, dupes) + ")";
            case QUEUE_CLEAR_PLAYED:
                return "⌫ נקה שכבר התנגן ("
                        + Math.max(0, played) + ")";
            case QUEUE_SMART_ALL:
                return "⇄ ערבוב חכם של כל התור ("
                        + n + ")";
            case QUEUE_SAVE_LIST:
                return "▤ שמור את התור כרשימה ("
                        + Math.max(0, savable) + ")";
            case QUEUE_CLEAR_ALL:
                return "נקה תור (" + n + ")";
            case QUEUE_LIBRARY:
                return "☰ פתח תור מלא בספרייה";
            default:
                return "☰ השירים בתור (" + n + ")";
        }
    }
    /** סיבה כנה לפני הקשה, כפי שהקוד באמת. */
    static String queueOptionUnavailable(int kind,
            int size, int rest, int played, int dupes,
            boolean sorted, boolean guest,
            int savable) {
        int n = Math.max(0, size);
        if (kind == QUEUE_LIBRARY) return "";
        if (kind == QUEUE_SAVE_LIST && guest) {
            return "במצב אורח רשימות לא נשמרות";
        }
        if (n <= 0) return "התור ריק";
        switch (kind) {
            case QUEUE_SHUFFLE_REST:
                if (rest <= 0) return "אין המשך בתור";
                return rest == 1
                        ? "שיר אחד בהמשך, אין מה"
                                + " לערבב" : "";
            case QUEUE_REVERSE_REST:
                if (rest <= 0) return "אין המשך בתור";
                return rest == 1
                        ? "שיר אחד בהמשך, אין מה"
                                + " להפוך" : "";
            case QUEUE_SORT_REST:
                if (rest <= 0) return "אין המשך בתור";
                if (rest == 1) {
                    return "שיר אחד בהמשך, אין מה"
                            + " לסדר";
                }
                return sorted
                        ? "ההמשך כבר מהקצר לארוך" : "";
            case QUEUE_DEDUPE_REST:
                return dupes <= 0
                        ? "אין כפילויות בהמשך" : "";
            case QUEUE_CLEAR_PLAYED:
                return played <= 0
                        ? "עוד לא התנגנו שירים בתור"
                        : "";
            case QUEUE_SMART_ALL:
                return n == 1
                        ? "שיר אחד, אין מה לערבב" : "";
            case QUEUE_SAVE_LIST:
                return savable <= 0
                        ? "אין בתור שירים שאפשר לשמור"
                                + " ברשימה" : "";
            default:
                return "";
        }
    }
    /** יעד כן לפני הקשה: מה יקרה באמת בכל דרך,
     *  והדיאלוג נשאר פתוח עם ביטול כאן. */
    static String queueOptionTarget(int kind, int size,
            int rest, int played, int dupes,
            boolean sorted, boolean guest,
            int savable) {
        String why = queueOptionUnavailable(kind,
                size, rest, played, dupes, sorted,
                guest, savable);
        if (!why.isEmpty()) {
            return why + " · אפשר לבחור דרך אחרת";
        }
        int n = Math.max(0, size);
        switch (kind) {
            case QUEUE_SHUFFLE_REST:
                return "ההמשך יתערבב · השיר הנוכחי"
                        + " ומה שכבר התנגן לא זזים"
                        + " · הדיאלוג נשאר פתוח ואפשר"
                        + " לבטל כאן";
            case QUEUE_REVERSE_REST:
                return "סדר ההמשך יתהפך · השיר"
                        + " הנוכחי ומה שכבר התנגן לא"
                        + " זזים · הדיאלוג נשאר פתוח"
                        + " ואפשר לבטל כאן";
            case QUEUE_SORT_REST:
                return "ההמשך יסודר מהקצר לארוך"
                        + " · משך לא ידוע בסוף · השיר"
                        + " הנוכחי לא זז · אפשר לבטל"
                        + " כאן";
            case QUEUE_DEDUPE_REST:
                return (dupes == 1
                        ? "כפילות אחת תוסר מההמשך"
                        : dupes + " כפילויות יוסרו"
                                + " מההמשך")
                        + " · השיר הנוכחי לא זז"
                        + " · אפשר לבטל כאן";
            case QUEUE_CLEAR_PLAYED:
                return (played == 1
                        ? "שיר אחד שכבר התנגן יוסר"
                        : played + " שירים שכבר"
                                + " התנגנו יוסרו")
                        + " · הנוכחי וההמשך נשארים"
                        + " · אפשר לבטל כאן";
            case QUEUE_SMART_ALL:
                return "כל התור יתערבב חכם לפי טעם,"
                        + " בלי אותו זמר ברצף כשאפשר"
                        + " · השיר הנוכחי ממשיך להתנגן"
                        + " והמקום שלו יכול להשתנות"
                        + " · אפשר לבטל כאן";
            case QUEUE_SAVE_LIST:
                return Math.max(0, savable)
                        + " שירים יישמרו ברשימה חדשה,"
                        + " בלי כפילויות · התור עצמו"
                        + " לא משתנה · הדיאלוג נשאר"
                        + " פתוח";
            case QUEUE_CLEAR_ALL:
                return "הקשה תבקש אישור לפני ניקוי "
                        + n + " שירים · השירים עצמם"
                        + " לא נמחקים · השיר הנוכחי"
                        + " ממשיך להתנגן · אחר כך אפשר"
                        + " לבטל כאן";
            case QUEUE_LIBRARY:
                return "ייפתח התור המלא בספרייה, עם"
                        + " חיפוש בתור והזזת שירים"
                        + " למעלה ולמטה · הדיאלוג"
                        + " והתפריט ייסגרו";
            default:
                return "הקשה על שיר קופצת אליו"
                        + " וסוגרת את הדיאלוג והתפריט"
                        + " · ✕ מסיר מהתור, השיר"
                        + " הנוכחי ממשיך להתנגן"
                        + " · אפשר לבטל כאן";
        }
    }

    /** UI59.7: מילון וחיפוש בשיר נגישים באמת —
     *  עד עכשיו חמישה אריחים עיוורים נפרדים
     *  בתפריט הנגן („מילון השיר“, „מילים
     *  לבדיקה“, „קפוץ לשורה“, „חפש במילים“,
     *  „קפוץ לחלק מהשיר“) בלי לדעת לפני ההקשה
     *  כמה שורות/מילים מוכרות/מילים לבדיקה יש,
     *  באיזו שורה נמצאים, אם המשך ידוע, ומה
     *  יקרה באורח; חלקם דהו בלי לפתוח כלום
     *  והקפיצה לפי חלק פתחה רשימה נוספת. כאן
     *  מצב/יעד/סיבה טהורים לאריח חי אחד
     *  ולדיאלוג דק אחד, רק ממה שהקוד באמת
     *  תומך: מילון עד 15 מילים מוכרות עם
     *  שמירה למילים שלי, מילים לבדיקה עד 15
     *  עם תיקון אישי, קפיצה לפי מספר שורה,
     *  חיפוש מילה בתעתיק/ערבית עם עד 15
     *  תוצאות, וקפיצה לרבע/אמצע/שלושה רבעים
     *  בזמן האמיתי שעל הכפתור. באורח קריאה
     *  וקפיצה עובדות ושמירת מילה/תיקון לא
     *  נשמרים, וזה נאמר לפני ההקשה. כשר ורגיל
     *  אותו דיאלוג נקי; בלי רומנטי. */
    static final int SONG_TOOLS_VOCAB = 0;
    static final int SONG_TOOLS_UNKNOWN = 1;
    static final int SONG_TOOLS_JUMP_LINE = 2;
    static final int SONG_TOOLS_SEARCH = 3;
    static final int SONG_TOOLS_JUMP_PART = 4;
    /** כמה שורות מילים באמת, יחיד/רבים/אפס. */
    static String songToolsLinesPart(int lines) {
        int n = Math.max(0, lines);
        if (n <= 0) return "עוד אין מילים לשיר הזה";
        if (n == 1) return "שורה אחת במילים";
        return n + " שורות במילים";
    }
    /** כמה מילים מוכרות ברשימת המילון (עד 15). */
    static String songToolsKnownPart(int known) {
        int n = Math.max(0, known);
        if (n <= 0) {
            return "עוד אין מילים מוכרות מהשיר הזה";
        }
        if (n == 1) {
            return "מילה מוכרת אחת ברשימת המילון";
        }
        return n + " מילים מוכרות ברשימת המילון";
    }
    /** כמה מילים לבדיקה (עד 15), או כן כשאין. */
    static String songToolsUnknownPart(int unknown) {
        int n = Math.max(0, unknown);
        if (n <= 0) {
            return "כל המילים בשיר מוכרות מהמילון";
        }
        if (n == 1) return "מילה אחת לבדיקה";
        return n + " מילים לבדיקה";
    }
    /** כמה מהרשימה כבר שמורות אצל המשתמש. */
    static String songToolsSavedPart(int saved) {
        int n = Math.max(0, saved);
        if (n <= 0) {
            return "אף מילה מהרשימה עוד לא שמורה אצלך";
        }
        if (n == 1) {
            return "מילה אחת מהרשימה כבר שמורה אצלך";
        }
        return n + " מילים מהרשימה כבר שמורות אצלך";
    }
    /** שורה נוכחית אמיתית, או כן כשאין. */
    static String songToolsCurrentPart(int cur,
            int lines) {
        int n = Math.max(0, lines);
        if (n <= 0) return "עוד אין שורה נוכחית";
        if (cur < 0 || cur >= n) {
            return "עוד לא בשורה מהמילים";
        }
        return "שורה " + (cur + 1) + " מתוך " + n;
    }
    /** משך ידוע/לא ידוע לקפיצה לפי חלק. */
    static String songToolsDurationPart(
            boolean durationKnown) {
        return durationKnown
                ? "משך השיר ידוע, אפשר לקפוץ לפי חלק"
                : "משך השיר לא ידוע, אי אפשר לקפוץ לפי חלק";
    }
    /** תווית אריח חיה: שורות, מוכרות, לבדיקה
     *  ושורה נוכחית לפני ההקשה, או כן בלי
     *  מילים/באורח. */
    static String songToolsTileLabel(int lines,
            int known, int unknown, int cur,
            boolean durationKnown, boolean guest) {
        int n = Math.max(0, lines);
        java.util.List<String> parts =
                new ArrayList<>();
        if (n <= 0) {
            parts.add("עוד אין מילים לשיר הזה");
            parts.add(durationKnown
                    ? "אפשר לקפוץ לפי חלק"
                    : "משך השיר לא ידוע");
        } else {
            parts.add(songToolsLinesPart(n));
            parts.add(songToolsKnownPart(known));
            parts.add(songToolsUnknownPart(unknown));
            parts.add(songToolsCurrentPart(cur, n));
        }
        if (guest) {
            parts.add("באורח שמירת מילה ותיקון"
                    + " לא נשמרים");
        }
        return "א מילון וחיפוש בשיר: "
                + String.join(" · ", parts);
    }
    /** ערך קצר לאריח עצמו: שורות ולבדיקה. */
    static String songToolsTileDisplay(int lines,
            int known, int unknown) {
        int n = Math.max(0, lines);
        if (n <= 0) return "א מילון וחיפוש: אין מילים";
        String base = "א מילון וחיפוש: " + n
                + " שורות";
        return unknown > 0
                ? base + " · לבדיקה " + unknown
                : base;
    }
    /** מצב כן בראש הדיאלוג: שורות, מוכרות,
     *  לבדיקה, שמורות, שורה נוכחית, משך כשצריך,
     *  אורח והסתרת־תרגול. */
    static String songToolsStateText(int lines,
            int known, int unknown, int savedKnown,
            int cur, boolean durationKnown,
            boolean guest, boolean hidePractice) {
        int n = Math.max(0, lines);
        java.util.List<String> parts =
                new ArrayList<>();
        parts.add(songToolsLinesPart(n));
        if (n > 0) {
            parts.add(songToolsKnownPart(known));
            parts.add(songToolsUnknownPart(unknown));
            if (known > 0 && !guest) {
                parts.add(songToolsSavedPart(
                        savedKnown));
            }
        }
        parts.add(songToolsCurrentPart(cur, n));
        if (n <= 0 || !durationKnown) {
            parts.add(songToolsDurationPart(
                    durationKnown));
        }
        if (guest) {
            parts.add("באורח קריאה וקפיצה עובדות,"
                    + " שמירת מילה ותיקון לא נשמרים");
        }
        if (hidePractice && n > 0) {
            parts.add("בתרגול הסתרת תעתיק השורה"
                    + " הנוכחית לא מוצגת כאן");
        }
        return String.join(" · ", parts);
    }
    /** כותרת תצוגה חיה של השורה הנוכחית. */
    static String songToolsPreviewHead(int lines,
            int cur) {
        int n = Math.max(0, lines);
        if (n <= 0) return "עוד אין שורה נוכחית";
        if (cur < 0 || cur >= n) {
            return "עוד לא בשורה מהמילים";
        }
        return "השורה הנוכחית";
    }
    /** דרך עם הסבר כן על הכותרת עצמה. */
    static String songToolsOptionLabel(int kind) {
        switch (kind) {
            case SONG_TOOLS_UNKNOWN:
                return "מילים לבדיקה — מילים שעוד"
                        + " לא במילון";
            case SONG_TOOLS_JUMP_LINE:
                return "קפוץ לשורה — לפי מספר שורה";
            case SONG_TOOLS_SEARCH:
                return "חפש במילים — מילה בתעתיק"
                        + " או בערבית";
            case SONG_TOOLS_JUMP_PART:
                return "קפוץ לחלק מהשיר — רבע, אמצע"
                        + " או שלושה רבעים";
            default:
                return "מילון השיר — מילים מוכרות"
                        + " מהשיר";
        }
    }
    /** כפתור הפעולה עצמו, עם ספירה אמיתית. */
    static String songToolsButtonLabel(int kind,
            int lines, int known, int unknown) {
        int n = Math.max(0, lines);
        switch (kind) {
            case SONG_TOOLS_UNKNOWN:
                return "✎ מילים לבדיקה ("
                        + Math.max(0, unknown) + ")";
            case SONG_TOOLS_JUMP_LINE:
                return "קפוץ לשורה (1–" + n + ")";
            case SONG_TOOLS_SEARCH:
                return "חפש במילים (" + n + " שורות)";
            case SONG_TOOLS_JUMP_PART:
                return "⏩ קפוץ לחלק מהשיר";
            default:
                return "א מילון השיר ("
                        + Math.max(0, known) + ")";
        }
    }
    /** סיבה כנה לפני הקשה, כפי שהקוד באמת.
     *  באורח מילון/לבדיקה נפתחים לקריאה — רק
     *  שמירה/תיקון בתוכם לא נשמרים. */
    static String songToolsOptionUnavailable(
            int kind, int lines, int known,
            int unknown, boolean durationKnown) {
        int n = Math.max(0, lines);
        if (kind == SONG_TOOLS_JUMP_PART) {
            return durationKnown ? ""
                    : "משך השיר לא ידוע, אי אפשר"
                            + " לקפוץ לפי חלק";
        }
        if (n <= 0) return "עוד אין מילים לשיר הזה";
        if (kind == SONG_TOOLS_VOCAB
                && known <= 0) {
            return "עוד אין מילים מוכרות מהשיר הזה";
        }
        if (kind == SONG_TOOLS_UNKNOWN
                && unknown <= 0) {
            return "כל המילים בשיר מוכרות מהמילון";
        }
        return "";
    }
    /** יעד כן לפני הקשה: מה יקרה באמת בכל דרך,
     *  מה נשאר פתוח ומה נסגר בקפיצה. */
    static String songToolsOptionTarget(int kind,
            int lines, int known, int unknown,
            int cur, boolean durationKnown,
            boolean guest) {
        String why = songToolsOptionUnavailable(
                kind, lines, known, unknown,
                durationKnown);
        if (!why.isEmpty()) {
            return why + " · אפשר לבחור דרך אחרת";
        }
        int n = Math.max(0, lines);
        java.util.List<String> parts =
                new ArrayList<>();
        switch (kind) {
            case SONG_TOOLS_UNKNOWN:
                parts.add("ייפתחו עד 15 מילים שעוד"
                        + " לא במילון");
                parts.add(guest
                        ? "באורח אפשר לקרוא, תיקון"
                                + " לא נשמר"
                        : "הקשה על מילה פותחת תיקון"
                                + " תעתיק אישי");
                parts.add("הדיאלוג נשאר מתחת לרשימה");
                break;
            case SONG_TOOLS_JUMP_LINE:
                parts.add("ייפתח שדה מספר שורה מ־1"
                        + " עד " + n);
                if (cur >= 0 && cur < n) {
                    parts.add("עכשיו "
                            + songToolsCurrentPart(
                                    cur, n));
                }
                parts.add("הקפיצה סוגרת את הדיאלוג"
                        + " והתפריט");
                break;
            case SONG_TOOLS_SEARCH:
                parts.add("ייפתח שדה חיפוש מילה"
                        + " בעברית, בתעתיק או בערבית");
                parts.add("תוצאות עד 15 שורות");
                parts.add("הקשה על תוצאה קופצת אליה"
                        + " וסוגרת את הדיאלוג והתפריט");
                break;
            case SONG_TOOLS_JUMP_PART:
                parts.add("בחירת רבע, אמצע או שלושה"
                        + " רבעים קופצת מיד לזמן"
                        + " שעל הכפתור");
                parts.add("הקפיצה סוגרת את הדיאלוג"
                        + " והתפריט");
                break;
            default:
                parts.add("ייפתחו עד 15 מילים מוכרות"
                        + " מהשיר");
                parts.add(guest
                        ? "באורח אפשר לקרוא, שמירת"
                                + " מילה לא נשמרת"
                        : "הקשה על מילה שומרת אותה"
                                + " למילים שלי");
                if (!guest) {
                    parts.add("מילה שכבר שמורה מסומנת");
                }
                parts.add("הדיאלוג נשאר מתחת לרשימה");
                break;
        }
        return String.join(" · ", parts);
    }

    /** UI59.8: כותרת נקייה אחת לתת־דיאלוגי
     *  מילון/לבדיקה — קודם הכותרת השתנתה לפי
     *  מצב הנגן והזכירה את מצבו במקום את
     *  הרשימה עצמה. עכשיו אותה כותרת בכשר
     *  וברגיל, עם ספירה אמיתית ומה ההקשה
     *  עושה (או כן באורח), בלי שום אזכור
     *  של מצב הנגן. */
    static String songVocabDialogTitle(int count,
            boolean guest) {
        return "א מילון השיר ("
                + Math.max(0, count) + ") · "
                + (guest
                        ? "באורח שמירת מילה לא נשמרת"
                        : "הקשה שומרת למילים שלי");
    }
    /** כותרת מילים־לבדיקה נקייה אחת, כנ״ל. */
    static String wordsCheckDialogTitle(int count,
            boolean guest) {
        return "✎ מילים לבדיקה ("
                + Math.max(0, count) + ") · "
                + (guest ? "באורח תיקון לא נשמר"
                        : "הקש לתיקון");
    }

    /** UI59.8: צליל ואקולייזר נגישים באמת —
     *  עד עכשיו אריח „אקולייזר“ עיוור אחד
     *  בתפריט הנגן פתח מיד פאנל של המכשיר
     *  בלי לדעת לפני ההקשה אם בכלל יש פאנל
     *  כזה (הכישלון נאמר רק אחרי ההקשה),
     *  בלי עוצמת המוזיקה האמיתית במכשיר
     *  ובלי דרך להשתיק/להחזיר צליל מהנגן,
     *  והמטרונום חי בנפרד בלי הקשר צליל.
     *  כאן מצב/יעד/סיבה טהורים לאריח חי אחד
     *  ולדיאלוג דק אחד, רק ממה שהקוד באמת
     *  תומך: עוצמת מוזיקה של המכשיר בצעדים
     *  אמיתיים עם אחוז יעד לפני הקשה,
     *  השתקה/החזרה בלי לעצור את השיר, פאנל
     *  אקולייזר של המכשיר רק כשהוא באמת
     *  נמצא במכשיר, ומטרונום עם טמפו ומצב.
     *  באורח צליל ואקולייזר עובדים וטמפו
     *  מטרונום לא נשמר, וזה נאמר לפני ההקשה.
     *  כשר ורגיל אותו דיאלוג נקי; בלי רומנטי. */
    static final int SOUND_VOL_DOWN = 0;
    static final int SOUND_VOL_UP = 1;
    static final int SOUND_MUTE = 2;
    static final int SOUND_EQUALIZER = 3;
    static final int SOUND_METRONOME = 4;
    /** אחוז עוצמה אמיתי מצעד/מקסימום של המכשיר. */
    static int soundVolumePercent(int vol, int max) {
        if (max <= 0) return 0;
        int v = Math.max(0, Math.min(max, vol));
        return (v * 100 + max / 2) / max;
    }
    /** עוצמה כן: מושתק, או אחוז עם צעד אמיתי. */
    static String soundVolumePart(int vol, int max,
            boolean muted) {
        if (muted) return "הצליל מושתק";
        if (max <= 0) {
            return "לא ניתן לקרוא את עוצמת המכשיר";
        }
        int v = Math.max(0, Math.min(max, vol));
        return "עוצמת מוזיקה "
                + soundVolumePercent(v, max)
                + "% (צעד " + v + " מתוך " + max + ")";
    }
    /** מטרונום כן: פעיל/כבוי עם טמפו אמיתי. */
    static String soundMetronomePart(int bpm,
            boolean metronomeOn) {
        return (metronomeOn ? "מטרונום פעיל, "
                : "מטרונום כבוי, ")
                + Math.max(0, bpm) + " פעימות לדקה";
    }
    /** תווית אריח חיה: עוצמה/מושתק, מטרונום,
     *  והיעדר פאנל אקולייזר לפני ההקשה. */
    static String soundTileLabel(int vol, int max,
            boolean muted, boolean equalizerAvailable,
            int bpm, boolean metronomeOn) {
        java.util.List<String> parts =
                new ArrayList<>();
        parts.add(muted ? "מושתק"
                : max <= 0
                        ? "לא ניתן לקרוא את עוצמת המכשיר"
                        : "עוצמה "
                                + soundVolumePercent(
                                        vol, max) + "%");
        parts.add(soundMetronomePart(bpm,
                metronomeOn));
        if (!equalizerAvailable) {
            parts.add("אין פאנל אקולייזר במכשיר");
        }
        return "♪ צליל ואקולייזר: "
                + String.join(" · ", parts);
    }
    /** ערך קצר לאריח עצמו: עוצמה או מושתק. */
    static String soundTileDisplay(int vol, int max,
            boolean muted) {
        if (muted) return "♪ צליל: מושתק";
        if (max <= 0) return "♪ צליל: לא ידוע";
        return "♪ צליל: "
                + soundVolumePercent(vol, max) + "%";
    }
    /** מצב כן בראש הדיאלוג: עוצמה, פאנל
     *  אקולייזר, מטרונום, ניגון ואורח. */
    static String soundStateText(int vol, int max,
            boolean muted, boolean equalizerAvailable,
            int bpm, boolean metronomeOn,
            boolean playing, boolean guest) {
        java.util.List<String> parts =
                new ArrayList<>();
        parts.add(soundVolumePart(vol, max, muted));
        parts.add(equalizerAvailable
                ? "פאנל אקולייזר של המכשיר זמין"
                : "במכשיר הזה אין פאנל אקולייזר"
                        + " זמין לאפליקציה");
        parts.add(soundMetronomePart(bpm,
                metronomeOn));
        parts.add(playing ? "השיר מתנגן עכשיו"
                : "השיר מושהה כרגע");
        if (guest) {
            parts.add("באורח צליל ואקולייזר עובדים,"
                    + " טמפו מטרונום לא נשמר");
        }
        return String.join(" · ", parts);
    }
    /** דרך עם הסבר כן על הכותרת עצמה. */
    static String soundOptionLabel(int kind,
            boolean muted) {
        switch (kind) {
            case SOUND_VOL_UP:
                return "הגבר עוצמה — צעד אחד במכשיר";
            case SOUND_MUTE:
                return muted
                        ? "החזר צליל — ביטול ההשתקה"
                        : "השתק — בלי לעצור את השיר";
            case SOUND_EQUALIZER:
                return "אקולייזר — פאנל הצליל"
                        + " של המכשיר";
            case SOUND_METRONOME:
                return "מטרונום — טמפו לתרגול";
            default:
                return "הנמך עוצמה — צעד אחד במכשיר";
        }
    }
    /** כפתור הפעולה עצמו, עם אחוז/טמפו יעד. */
    static String soundButtonLabel(int kind,
            int vol, int max, boolean muted,
            int bpm, boolean metronomeOn) {
        int v = max <= 0 ? 0
                : Math.max(0, Math.min(max, vol));
        switch (kind) {
            case SOUND_VOL_UP:
                return "🔊 הגבר עוצמה (ל־"
                        + soundVolumePercent(
                                Math.min(max, v + 1),
                                max) + "%)";
            case SOUND_MUTE:
                return muted ? "🔊 החזר צליל"
                        : "🔇 השתק";
            case SOUND_EQUALIZER:
                return "אקולייזר";
            case SOUND_METRONOME:
                return "♩ מטרונום "
                        + Math.max(0, bpm)
                        + (metronomeOn ? " ✓" : "");
            default:
                return "🔉 הנמך עוצמה (ל־"
                        + soundVolumePercent(
                                Math.max(0, v - 1),
                                max) + "%)";
        }
    }
    /** סיבה כנה לפני הקשה, כפי שהקוד באמת:
     *  קצה עוצמה, מושתק, או אין פאנל במכשיר. */
    static String soundOptionUnavailable(int kind,
            int vol, int max, boolean muted,
            boolean equalizerAvailable) {
        if (kind == SOUND_EQUALIZER) {
            return equalizerAvailable ? ""
                    : "במכשיר הזה אין פאנל אקולייזר"
                            + " זמין לאפליקציה";
        }
        if (kind == SOUND_METRONOME) return "";
        if (max <= 0) {
            return "לא ניתן לקרוא את עוצמת המכשיר";
        }
        int v = Math.max(0, Math.min(max, vol));
        if (kind == SOUND_MUTE) {
            return !muted && v <= 0
                    ? "העוצמה כבר ב־0%, אין מה להשתיק"
                    : "";
        }
        if (muted) {
            return "הצליל מושתק, החזר צליל קודם";
        }
        if (kind == SOUND_VOL_UP && v >= max) {
            return "העוצמה כבר במקסימום";
        }
        if (kind == SOUND_VOL_DOWN && v <= 0) {
            return "העוצמה כבר ב־0%";
        }
        return "";
    }
    /** יעד כן לפני הקשה: מה יקרה באמת בכל דרך,
     *  מה נשאר פתוח ומה נפתח מעליו. */
    static String soundOptionTarget(int kind,
            int vol, int max, boolean muted,
            boolean equalizerAvailable, int bpm,
            boolean metronomeOn, boolean guest) {
        String why = soundOptionUnavailable(kind,
                vol, max, muted, equalizerAvailable);
        if (!why.isEmpty()) {
            return why + " · אפשר לבחור דרך אחרת";
        }
        int v = max <= 0 ? 0
                : Math.max(0, Math.min(max, vol));
        java.util.List<String> parts =
                new ArrayList<>();
        switch (kind) {
            case SOUND_VOL_UP:
                parts.add("עוצמת המוזיקה במכשיר תעלה"
                        + " ל־" + soundVolumePercent(
                                Math.min(max, v + 1),
                                max) + "%");
                parts.add("השיר ממשיך להתנגן");
                parts.add("הדיאלוג נשאר פתוח");
                break;
            case SOUND_MUTE:
                if (muted) {
                    parts.add("הצליל יחזור לעוצמה"
                            + " שלפני ההשתקה");
                } else {
                    parts.add("המוזיקה תושתק במכשיר");
                    parts.add("השיר ממשיך להתנגן"
                            + " בלי צליל");
                    parts.add("אפשר להחזיר צליל"
                            + " כאן מיד");
                }
                parts.add("הדיאלוג נשאר פתוח");
                break;
            case SOUND_EQUALIZER:
                parts.add("ייפתח פאנל האקולייזר של"
                        + " המכשיר מעל האפליקציה");
                parts.add("השינויים שם הם של המכשיר,"
                        + " לא של השיר");
                parts.add("בחזרה הדיאלוג והתפריט"
                        + " נשארים כאן");
                break;
            case SOUND_METRONOME:
                parts.add("ייפתח דיאלוג מטרונום מעל"
                        + " הדיאלוג הזה");
                parts.add(soundMetronomePart(bpm,
                        metronomeOn));
                parts.add(guest
                        ? "באורח הפעלה עובדת, טמפו"
                                + " לא נשמר"
                        : "הדיאלוג נשאר מתחתיו");
                break;
            default:
                parts.add("עוצמת המוזיקה במכשיר תרד"
                        + " ל־" + soundVolumePercent(
                                Math.max(0, v - 1),
                                max) + "%");
                parts.add("השיר ממשיך להתנגן");
                parts.add("הדיאלוג נשאר פתוח");
                break;
        }
        return String.join(" · ", parts);
    }

    /** UI59.9: חלון צף נגיש באמת — עד עכשיו
     *  אריח אחד עיוור בתפריט הנגן התחלף לפי
     *  מצב בלי לומר לפני ההקשה מה יקרה: בכשר
     *  „⧉ תעתיק צף“ הקשה אחת הוציאה להגדרות
     *  ההרשאה של המכשיר בלי אזהרה, בפעיל לא
     *  נאמר שהקשה סוגרת, וברגיל „⧉ נגן צף
     *  (PiP)“ נכשל רק אחרי ההקשה במכשיר לא
     *  נתמך ותעתיק צף לא היה זמין בכלל. כאן
     *  מצב/יעד/סיבה טהורים לאריח חי אחד
     *  ולדיאלוג דק אחד עם שלוש דרכים: נגן
     *  צף (ברגיל ובמכשיר נתמך בלבד, ובכשר
     *  דהוי־קריא עם סיבה נקייה), תעתיק צף
     *  הפעלה/סגירה, והרשאת הצגה מעל
     *  אפליקציות עם אזהרה שהיא יוצאת
     *  להגדרות המכשיר. באורח חלון צף עובד.
     *  כשר ורגיל אותו דיאלוג נקי; בלי רומנטי. */
    static final int FLOAT_PIP = 0;
    static final int FLOAT_TRANSLIT = 1;
    static final int FLOAT_PERMISSION = 2;
    /** תעתיק צף כן: פעיל עם ✓, או כבוי. */
    static String floatTranslitPart(boolean floatingOn) {
        return floatingOn ? "תעתיק צף פעיל ✓"
                : "תעתיק צף כבוי";
    }
    /** הרשאה כן: מאושרת, או צריך לאשר קודם. */
    static String floatPermissionPart(boolean canDraw) {
        return canDraw
                ? "הרשאת הצגה מעל אפליקציות מאושרת"
                : "צריך הרשאת הצגה מעל אפליקציות";
    }
    /** תווית אריח חיה: תעתיק צף, נגן צף ברגיל,
     *  והרשאה חסרה לפני ההקשה. */
    static String floatTileLabel(boolean videoUnlocked,
            boolean pipSupported, boolean floatingOn,
            boolean canDraw) {
        java.util.List<String> parts =
                new ArrayList<>();
        parts.add(floatTranslitPart(floatingOn));
        if (videoUnlocked) {
            parts.add(pipSupported
                    ? "נגן צף זמין"
                    : "נגן צף לא נתמך במכשיר");
        }
        if (!canDraw && !floatingOn) {
            parts.add(floatPermissionPart(false));
        }
        return "⧉ חלון צף: "
                + String.join(" · ", parts);
    }
    /** ערך קצר לאריח עצמו: פעיל, צריך הרשאה,
     *  נגן ותעתיק ברגיל, או כבוי בכשר. */
    static String floatTileDisplay(boolean videoUnlocked,
            boolean floatingOn, boolean canDraw) {
        if (floatingOn) return "⧉ צף: פעיל ✓";
        if (!canDraw) return "⧉ צף: צריך הרשאה";
        if (videoUnlocked) return "⧉ צף: נגן ותעתיק";
        return "⧉ צף: כבוי";
    }
    /** מצב כן בראש הדיאלוג: תעתיק צף, הרשאה,
     *  נגן צף, ניגון ואורח. */
    static String floatStateText(boolean videoUnlocked,
            boolean pipSupported, boolean floatingOn,
            boolean canDraw, boolean playing,
            boolean guest) {
        java.util.List<String> parts =
                new ArrayList<>();
        parts.add(floatingOn
                ? "תעתיק צף פעיל עכשיו"
                : "תעתיק צף כבוי");
        parts.add(canDraw
                ? "הרשאת הצגה מעל אפליקציות מאושרת"
                : "אין עדיין הרשאת הצגה מעל אפליקציות");
        if (videoUnlocked) {
            parts.add(pipSupported
                    ? "נגן צף נתמך במכשיר"
                    : "המכשיר לא תומך בנגן צף");
        }
        parts.add(playing ? "השיר מתנגן עכשיו"
                : "השיר מושהה כרגע");
        if (guest) {
            parts.add("באורח חלון צף עובד");
        }
        return String.join(" · ", parts);
    }
    /** דרך עם הסבר כן על הכותרת עצמה. */
    static String floatOptionLabel(int kind,
            boolean floatingOn, boolean canDraw) {
        switch (kind) {
            case FLOAT_TRANSLIT:
                return floatingOn
                        ? "סגור תעתיק צף — החלון ייעלם"
                        : "תעתיק צף — השורה הנוכחית"
                                + " מעל אפליקציות אחרות";
            case FLOAT_PERMISSION:
                return canDraw
                        ? "הרשאת הצגה מעל אפליקציות"
                                + " — כבר מאושרת"
                        : "הרשאת הצגה מעל אפליקציות"
                                + " — אישור בהגדרות המכשיר";
            default:
                return "נגן צף — הנגן בחלון קטן"
                        + " מעל אפליקציות אחרות";
        }
    }
    /** כפתור הפעולה עצמו, עם ✓ לפעיל/מאושר. */
    static String floatButtonLabel(int kind,
            boolean floatingOn, boolean canDraw) {
        switch (kind) {
            case FLOAT_TRANSLIT:
                return floatingOn
                        ? "⧉ סגור תעתיק צף ✓"
                        : "⧉ הפעל תעתיק צף";
            case FLOAT_PERMISSION:
                return canDraw
                        ? "הרשאה מאושרת ✓"
                        : "פתח הגדרות הרשאה";
            default:
                return "⧉ פתח נגן צף";
        }
    }
    /** סיבה כנה לפני הקשה, כפי שהקוד באמת:
     *  כשר/מכשיר לא נתמך/קובץ מקומי לנגן צף,
     *  הרשאה חסרה לתעתיק צף, מאושרת כבר. */
    static String floatOptionUnavailable(int kind,
            boolean videoUnlocked,
            boolean pipSupported, boolean floatingOn,
            boolean canDraw, boolean localFile) {
        switch (kind) {
            case FLOAT_TRANSLIT:
                return !floatingOn && !canDraw
                        ? "צריך קודם הרשאת הצגה"
                                + " מעל אפליקציות"
                        : "";
            case FLOAT_PERMISSION:
                return canDraw
                        ? "ההרשאה כבר מאושרת, אין מה לאשר"
                        : "";
            default:
                if (!videoUnlocked) {
                    return "במצב כשר אין נגן צף,"
                            + " אפשר תעתיק צף";
                }
                if (!pipSupported) {
                    return "המכשיר לא תומך בנגן צף";
                }
                if (localFile) {
                    return "בקובץ מקומי אין נגן צף,"
                            + " אפשר תעתיק צף";
                }
                return "";
        }
    }
    /** יעד כן לפני הקשה: מה יקרה באמת בכל דרך,
     *  מה נשאר פתוח ומתי יוצאים מהאפליקציה. */
    static String floatOptionTarget(int kind,
            boolean videoUnlocked,
            boolean pipSupported, boolean floatingOn,
            boolean canDraw, boolean localFile) {
        String why = floatOptionUnavailable(kind,
                videoUnlocked, pipSupported,
                floatingOn, canDraw, localFile);
        if (!why.isEmpty()) {
            return why + " · אפשר לבחור דרך אחרת";
        }
        java.util.List<String> parts =
                new ArrayList<>();
        switch (kind) {
            case FLOAT_TRANSLIT:
                if (floatingOn) {
                    parts.add("החלון הצף ייסגר");
                    parts.add("השיר ממשיך");
                } else {
                    parts.add("ייפתח חלון קטן עם"
                            + " השורה הנוכחית מעל"
                            + " אפליקציות אחרות");
                    parts.add("אפשר לגרור אותו");
                    parts.add("✕ עליו סוגר אותו");
                }
                parts.add("הדיאלוג נשאר פתוח");
                break;
            case FLOAT_PERMISSION:
                parts.add("ייפתח מסך ההרשאה"
                        + " בהגדרות המכשיר");
                parts.add("האפליקציה תישאר מאחור");
                parts.add("אחרי האישור חוזרים לכאן"
                        + " ומפעילים תעתיק צף");
                break;
            default:
                parts.add("הנגן יעבור לחלון קטן מעל"
                        + " אפליקציות אחרות");
                parts.add("השיר ממשיך");
                parts.add("אפשר לחזור לכאן"
                        + " מהחלון הצף");
                parts.add("הדיאלוג והתפריט ייסגרו");
                break;
        }
        return String.join(" · ", parts);
    }

    /** UI60.0: קפיצות ומבנה נגישים באמת — עד
     *  עכשיו שישה אריחים נפרדים בתפריט הנגן
     *  (חזור 3, פזמון, דלג הקדמה, מקטע קודם,
     *  מקטע הבא, מבנה השיר) קפצו מיד בהקשה
     *  אחת בלי תצוגת מקום נוכחי, בלי לדעת אם
     *  הניגון ימשיך או ימתין ללחיצת ניגון,
     *  והמבנה נפתח בדיאלוג נפרד שסגר את
     *  התפריט. כאן מצב/יעד/סיבה טהורים לאריח
     *  חי אחד ולדיאלוג דק אחד עם חמש דרכי
     *  קפיצה, כל מקטעי השיר כדרכים, ובלי
     *  מילים חיפוש־שוב/הדבקה. באורח קפיצות
     *  עובדות. כשר ורגיל אותו דיאלוג נקי;
     *  בלי רומנטי. */
    static final int JUMP_BACK3 = 0;
    static final int JUMP_CHORUS = 1;
    static final int JUMP_INTRO = 2;
    static final int JUMP_PREV = 3;
    static final int JUMP_NEXT = 4;
    static final int JUMP_RETRY = 5;
    static final int JUMP_PASTE = 6;
    /** מקטעים כן: אחד, או מספר, בלי מספר מנחש. */
    static String jumpSectionsPart(int sectionCount) {
        if (sectionCount <= 0) return "";
        return sectionCount == 1 ? "מקטע אחד"
                : sectionCount + " מקטעים";
    }
    /** תווית אריח חיה: שורה נוכחית מתוך כלל
     *  השורות, סוג המקטע, מקטעים ופזמון חוזר,
     *  או כן כשאין מילים/שורה נוכחית. */
    static String jumpTileLabel(int curIdx, int total,
            String sectionKind, int sectionCount,
            int chorusBlocks) {
        if (total <= 0) {
            return "⏩ קפיצות ומבנה:"
                    + " עוד אין מילים לשיר הזה";
        }
        java.util.List<String> parts =
                new ArrayList<>();
        if (curIdx >= 0 && curIdx < total) {
            parts.add("שורה " + (curIdx + 1)
                    + " מתוך " + total);
            if (sectionKind != null
                    && !sectionKind.isEmpty()) {
                parts.add("מקטע נוכחי: "
                        + sectionKind);
            }
        } else {
            parts.add("עוד אין שורה נוכחית");
            parts.add(total + " שורות");
        }
        String sections =
                jumpSectionsPart(sectionCount);
        if (!sections.isEmpty()) parts.add(sections);
        if (chorusBlocks > 0) {
            parts.add("פזמון חוזר " + chorusBlocks
                    + " פעמים");
        }
        return "⏩ קפיצות ומבנה: "
                + String.join(" · ", parts);
    }
    /** ערך קצר לאריח עצמו: שורה נוכחית,
     *  מקטעים, או אין מילים. */
    static String jumpTileDisplay(int curIdx,
            int total, int sectionCount) {
        if (total <= 0) {
            return "⏩ קפיצה: אין מילים";
        }
        if (curIdx >= 0 && curIdx < total) {
            return "⏩ קפיצה: שורה " + (curIdx + 1);
        }
        String sections =
                jumpSectionsPart(sectionCount);
        return sections.isEmpty()
                ? "⏩ קפיצה: " + total + " שורות"
                : "⏩ קפיצה: " + sections;
    }
    /** מצב כן בראש הדיאלוג: מקום, מקטע,
     *  פזמון, ניגון, הסתרה ואורח. */
    static String jumpStateText(int curIdx, int total,
            String sectionKind, int sectionCount,
            int chorusBlocks, boolean playing,
            boolean guest, boolean hidePractice) {
        java.util.List<String> parts =
                new ArrayList<>();
        if (total <= 0) {
            parts.add("עוד אין מילים לשיר הזה");
        } else if (curIdx >= 0 && curIdx < total) {
            parts.add("שורה " + (curIdx + 1)
                    + " מתוך " + total);
            if (sectionKind != null
                    && !sectionKind.isEmpty()) {
                parts.add("מקטע נוכחי: "
                        + sectionKind);
            }
        } else {
            parts.add("עוד אין שורה נוכחית");
            parts.add(total + " שורות");
        }
        String sections =
                jumpSectionsPart(sectionCount);
        if (!sections.isEmpty()) parts.add(sections);
        if (chorusBlocks > 0) {
            parts.add("פזמון חוזר " + chorusBlocks
                    + " פעמים");
        } else if (total > 0) {
            parts.add("לא זוהה פזמון בשיר הזה");
        }
        parts.add(playing ? "השיר מתנגן עכשיו"
                : "השיר מושהה כרגע");
        if (hidePractice) {
            parts.add("מוסתר לתרגול"
                    + " — התצוגה ממוסכת");
        }
        if (guest) {
            parts.add("באורח קפיצות עובדות");
        }
        return String.join(" · ", parts);
    }
    /** דרך עם הסבר כן על הכותרת עצמה. */
    static String jumpOptionLabel(int kind) {
        switch (kind) {
            case JUMP_CHORUS:
                return "קפוץ לפזמון — הפזמון הבא";
            case JUMP_INTRO:
                return "דלג הקדמה — לשורה הראשונה";
            case JUMP_PREV:
                return "מקטע קודם"
                        + " — אחורה למקטע";
            case JUMP_NEXT:
                return "מקטע הבא"
                        + " — לתחילת המקטע הבא";
            case JUMP_RETRY:
                return "חיפוש מילים מחדש"
                        + " — כל המקורות לפי הסדר";
            case JUMP_PASTE:
                return "הדבקת מילים"
                        + " — ידנית, שורה בכל שורה";
            default:
                return "חזור 3 שורות"
                        + " — אחורה בשיר";
        }
    }
    /** כפתור הפעולה עצמו, עם שורת/זמן היעד
     *  האמיתיים כמו האריחים הישנים. */
    static String jumpButtonLabel(int kind,
            int targetLine, String when,
            String sectionKind) {
        String at = targetLine >= 1
                ? "שורה " + targetLine : "";
        String time = when == null ? "" : when;
        switch (kind) {
            case JUMP_CHORUS:
                return at.isEmpty()
                        ? "♪ קפוץ לפזמון"
                        : "♪ קפוץ לפזמון: " + at
                                + (time.isEmpty() ? ""
                                        : " · " + time);
            case JUMP_INTRO:
                if (!time.isEmpty()) {
                    return "⏩ דלג הקדמה: " + time;
                }
                return at.isEmpty()
                        ? "⏩ דלג הקדמה"
                        : "⏩ דלג הקדמה: " + at;
            case JUMP_PREV:
                return at.isEmpty()
                        ? "⏮ מקטע קודם"
                        : "⏮ מקטע קודם: "
                                + (sectionKind == null
                                        || sectionKind
                                                .isEmpty()
                                        ? "בית"
                                        : sectionKind)
                                + " · " + at
                                + (time.isEmpty() ? ""
                                        : " · " + time);
            case JUMP_NEXT:
                return at.isEmpty()
                        ? "מקטע הבא ⏭"
                        : "מקטע הבא ⏭: "
                                + (sectionKind == null
                                        || sectionKind
                                                .isEmpty()
                                        ? "בית"
                                        : sectionKind)
                                + " · " + at
                                + (time.isEmpty() ? ""
                                        : " · " + time);
            case JUMP_RETRY:
                return "↻ חפש מילים שוב";
            case JUMP_PASTE:
                return "✎ הדבק מילים";
            default:
                return at.isEmpty()
                        ? "↩ חזור 3 שורות"
                        : "↩ חזור 3 שורות: " + at
                                + (time.isEmpty() ? ""
                                        : " · " + time);
        }
    }
    /** סיבה כנה לפני הקשה, כפי שהקוד באמת:
     *  בלי מילים/בתחילת השיר/בלי פזמון או
     *  מקטע באותו כיוון/בלי הקדמה/בלי רשת/
     *  הדבקה באורח. */
    static String jumpOptionUnavailable(int kind,
            int total, int curIdx, int targetIdx,
            boolean hasChorus, double firstLineSec,
            boolean online, boolean guest) {
        switch (kind) {
            case JUMP_CHORUS:
                return sectionJumpUnavailable(
                        "chorus", total, targetIdx,
                        hasChorus);
            case JUMP_PREV:
                return sectionJumpUnavailable(
                        "prev", total, targetIdx,
                        false);
            case JUMP_NEXT:
                return sectionJumpUnavailable(
                        "next", total, targetIdx,
                        false);
            case JUMP_INTRO:
                if (total <= 0) {
                    return "עוד אין מילים לשיר הזה";
                }
                return firstLineSec > 5 ? ""
                        : "אין הקדמה לדלג";
            case JUMP_RETRY:
                if (total > 0) {
                    return "כבר יש מילים לשיר הזה";
                }
                return online ? ""
                        : "אין אינטרנט כרגע";
            case JUMP_PASTE:
                if (total > 0) {
                    return "כבר יש מילים לשיר הזה";
                }
                return guest
                        ? "במצב אורח מילים שהודבקו"
                                + " לא נשמרות" : "";
            default:
                if (total <= 0) {
                    return "עוד אין מילים לשיר הזה";
                }
                return curIdx <= 0
                        ? "כבר בתחילת השיר" : "";
        }
    }
    /** יעד כן לפני הקשה: לאן בדיוק קופצים,
     *  אם הניגון ממשיך או המקום ממתין ללחיצת
     *  ניגון, ושהדיאלוג נשאר ומתעדכן. */
    static String jumpOptionTarget(int kind,
            int targetLine, String when,
            String sectionKind, String unavailable,
            boolean seekWaitsForPlay) {
        if (unavailable != null
                && !unavailable.isEmpty()) {
            return unavailable
                    + " · אפשר לבחור דרך אחרת";
        }
        java.util.List<String> parts =
                new ArrayList<>();
        if (kind == JUMP_RETRY) {
            parts.add("יחפש מחדש בלי המטמון");
            parts.add("הדיאלוג ייסגר");
            parts.add("התפריט נשאר מתחת");
            return String.join(" · ", parts);
        }
        if (kind == JUMP_PASTE) {
            parts.add("ייפתח שדה להדבקת מילים"
                    + " בערבית, שורה בכל שורה");
            parts.add("הדיאלוג ייסגר");
            parts.add("התפריט נשאר מתחת");
            return String.join(" · ", parts);
        }
        parts.add("השיר יקפוץ לשורה "
                + Math.max(1, targetLine));
        if (sectionKind != null
                && !sectionKind.isEmpty()) {
            parts.add("מקטע: " + sectionKind);
        }
        if (when != null && !when.isEmpty()) {
            parts.add(when);
        }
        parts.add(seekWaitsForPlay
                ? "המקום החדש ממתין ללחיצת ניגון"
                : "הניגון ימשיך מהמקום החדש");
        parts.add("הדיאלוג נשאר פתוח ומתעדכן");
        return String.join(" · ", parts);
    }

    /** UI60.1: הגדרות ומצב נגישים באמת — עד
     *  עכשיו שני אריחים עיוורים אחרונים בתפריט
     *  הנגן: „⚙ הגדרות“ עזב מיד למסך מלא בלי
     *  מצב (מצב נוכחי, ערכה, סיסמה, אורח) ובלי
     *  לומר אם השיר ממשיך ואיך חוזרים, ואריח
     *  המעבר בין מצב כשר לנגן הרגיל פעל מיד
     *  בהקשה אחת — חזרה לכשר עצרה שיר מתנגן
     *  בלי אזהרה, ומעבר לרגיל פתח שדה סיסמה
     *  בלי לומר לפני ההקשה אם יש סיסמה, אם
     *  קובעים חדשה, מה קורה באורח או כשהמעבר
     *  מוסתר, ומה יקרה בפתיחה הבאה. כאן מצב/
     *  יעד/סיבה טהורים לאריח חי אחד ולדיאלוג
     *  דק אחד: כל ההגדרות, ארבעה מקטעים
     *  שנפתחים במקום, ניהול מצב וסיסמה, ומעבר
     *  מצב עם יעד כן. כשר ורגיל אותו דיאלוג
     *  נקי, בלי אזכור תמונות/וידאו; בלי רומנטי. */
    static final int SETMODE_ALL = 0;
    static final int SETMODE_PLAY = 1;
    static final int SETMODE_LOOK = 2;
    static final int SETMODE_PRIVACY = 3;
    static final int SETMODE_STORAGE = 4;
    static final int SETMODE_MANAGE = 5;
    static final int SETMODE_SWITCH = 6;
    /** מה יקרה בפתיחה הבאה, כפי שהקוד באמת:
     *  רגיל־קודם בלי סיסמה נפתח לבד, עם סיסמה
     *  תידרש סיסמה, אחרת כשר קודם. */
    static String settingsModeNextOpenPart(
            boolean regularFirst, boolean hasPassword) {
        if (regularFirst && !hasPassword) {
            return "נגן רגיל נפתח קודם בלי סיסמה";
        }
        if (regularFirst) {
            return "בפתיחה הבאה תידרש סיסמה"
                    + " לנגן הרגיל";
        }
        return "מצב כשר נפתח קודם";
    }
    /** תווית אריח חיה: מצב נוכחי, ערכה או
     *  סיסמה, הסתרה ואורח לפני ההקשה. */
    static String settingsModeTileLabel(
            boolean regular, boolean dark,
            boolean guest, boolean hasPassword,
            boolean hideEntry) {
        java.util.List<String> parts =
                new ArrayList<>();
        if (regular) {
            parts.add("נגן רגיל פעיל");
            parts.add(dark ? "ערכה כהה"
                    : "ערכה בהירה");
        } else {
            parts.add("מצב כשר");
            parts.add("שמע בלבד");
            parts.add(hasPassword
                    ? "סיסמה מוגדרת"
                    : "אין סיסמה עדיין");
            if (hideEntry) {
                parts.add("המעבר לנגן הרגיל מוסתר");
            }
        }
        if (guest) parts.add("מצב אורח");
        return "⚙ הגדרות ומצב: "
                + String.join(" · ", parts);
    }
    /** ערך קצר לאריח עצמו: רגיל או כשר,
     *  ואורח כשיש. */
    static String settingsModeTileDisplay(
            boolean regular, boolean guest) {
        return "⚙ הגדרות: "
                + (regular ? "רגיל" : "כשר")
                + (guest ? " · אורח" : "");
    }
    /** מצב כן בראש הדיאלוג: מצב, ערכה,
     *  סיסמה ושחזור, נעילה אוטומטית, הסתרה,
     *  נעילה חוזרת, פתיחה הבאה, ניגון ואורח. */
    static String settingsModeStateText(
            boolean regular, boolean dark,
            boolean guest, boolean hasPassword,
            boolean hasRecovery, int autoLockMin,
            boolean hideEntry, boolean relock,
            boolean regularFirst, boolean playing) {
        java.util.List<String> parts =
                new ArrayList<>();
        if (regular) {
            parts.add("נגן רגיל פעיל עכשיו");
        } else {
            parts.add("מצב כשר עכשיו");
            parts.add("שמע בלבד");
        }
        parts.add(dark ? "ערכה כהה" : "ערכה בהירה");
        parts.add(hasPassword ? "סיסמה מוגדרת"
                : "אין סיסמה עדיין");
        if (hasRecovery) {
            parts.add("שאלת שחזור מוגדרת");
        }
        if (autoLockMin <= 0) {
            parts.add("בלי נעילה אוטומטית");
        } else if (autoLockMin == 1) {
            parts.add("נעילה אוטומטית מיד ביציאה");
        } else {
            parts.add("נעילה אוטומטית אחרי "
                    + autoLockMin + " דקות");
        }
        if (hideEntry && !regular) {
            parts.add("המעבר לנגן הרגיל"
                    + " מוסתר מהתפריט");
        }
        if (relock && regular) {
            parts.add("נעילה חוזרת ביציאה"
                    + " מהנגן פעילה");
        }
        parts.add(settingsModeNextOpenPart(
                regularFirst, hasPassword));
        parts.add(playing ? "השיר מתנגן עכשיו"
                : "השיר מושהה כרגע");
        if (guest) {
            parts.add("באורח הגדרות נפתחות"
                    + " וסיסמה חדשה לא נקבעת");
        }
        return String.join(" · ", parts);
    }
    /** דרך עם הסבר כן על הכותרת עצמה. */
    static String settingsModeOptionLabel(int kind,
            boolean regular, boolean hasPassword) {
        switch (kind) {
            case SETMODE_PLAY:
                return "הגדרות ניגון"
                        + " — איכות, שינה"
                        + " וניגון אוטומטי";
            case SETMODE_LOOK:
                return "מראה ותעתיק"
                        + " — ערכה, גופן ושכבות";
            case SETMODE_PRIVACY:
                return "פרטיות ובטיחות"
                        + " — אורח, נעילה ומחיקה";
            case SETMODE_STORAGE:
                return "אחסון"
                        + " — מטמון, אופליין וגיבוי";
            case SETMODE_MANAGE:
                return "מצב כשר וסיסמה"
                        + " — נעילה, הסתרה ושחזור";
            case SETMODE_SWITCH:
                if (regular) {
                    return "חזור למצב כשר"
                            + " — שמע בלבד";
                }
                return hasPassword
                        ? "עבור לנגן הרגיל"
                                + " — עם סיסמה"
                        : "עבור לנגן הרגיל"
                                + " — קביעת סיסמה";
            default:
                return "כל ההגדרות"
                        + " — חיפוש הגדרה"
                        + " וכל המקטעים";
        }
    }
    /** כפתור הפעולה עצמו, עם המצב האמיתי. */
    static String settingsModeButtonLabel(int kind,
            boolean regular, boolean hasPassword) {
        switch (kind) {
            case SETMODE_PLAY:
                return "⚙ פתח הגדרות ניגון";
            case SETMODE_LOOK:
                return "א פתח מראה ותעתיק";
            case SETMODE_PRIVACY:
                return "⚙ פתח פרטיות ובטיחות";
            case SETMODE_STORAGE:
                return "⚙ פתח אחסון וגיבוי";
            case SETMODE_MANAGE:
                return "⚙ פתח מצב כשר וסיסמה";
            case SETMODE_SWITCH:
                if (regular) return "חזור למצב כשר";
                return hasPassword
                        ? "עבור לנגן הרגיל"
                        : "קבע סיסמה ועבור"
                                + " לנגן הרגיל";
            default:
                return "⚙ פתח את כל ההגדרות";
        }
    }
    /** סיבה כנה לפני הקשה, כפי שהקוד באמת:
     *  מעבר מוסתר מהתפריט, ובאורח בלי סיסמה
     *  לא קובעים סיסמה חדשה. הגדרות עצמן
     *  נפתחות תמיד, גם באורח. */
    static String settingsModeOptionUnavailable(
            int kind, boolean regular,
            boolean guest, boolean hasPassword,
            boolean hideEntry) {
        if (kind != SETMODE_SWITCH || regular) {
            return "";
        }
        if (hideEntry) {
            return "המעבר לנגן הרגיל"
                    + " מוסתר בהגדרות";
        }
        if (guest && !hasPassword) {
            return "במצב אורח לא קובעים"
                    + " סיסמה חדשה";
        }
        return "";
    }
    /** יעד כן לפני הקשה: לאן בדיוק הולכים,
     *  מה קורה לשיר, שהדיאלוג והתפריט נסגרים,
     *  ואיך חוזרים או מה יקרה בפתיחה הבאה. */
    static String settingsModeOptionTarget(
            int kind, boolean regular,
            boolean hasPassword, boolean playing,
            boolean localFile, boolean relock,
            boolean regularFirst,
            boolean queryActive,
            String unavailable) {
        if (unavailable != null
                && !unavailable.isEmpty()) {
            return unavailable
                    + " · אפשר לבחור דרך אחרת";
        }
        java.util.List<String> parts =
                new ArrayList<>();
        if (kind == SETMODE_SWITCH && regular) {
            if (localFile) {
                parts.add(playing
                        ? "הקובץ המקומי ממשיך"
                                + " להתנגן"
                        : "הקובץ המקומי נשאר"
                                + " מושהה");
            } else if (playing) {
                parts.add("השיר ייעצר כאן"
                        + " והמקום בשיר נשמר");
            } else {
                parts.add("השיר נשאר מושהה"
                        + " באותו מקום");
            }
            parts.add("הנגן ייבנה מחדש"
                    + " במצב כשר");
            parts.add("שמע בלבד");
            parts.add(settingsModeNextOpenPart(
                    regularFirst, hasPassword));
            parts.add("הדיאלוג והתפריט ייסגרו");
            return String.join(" · ", parts);
        }
        if (kind == SETMODE_SWITCH) {
            if (hasPassword) {
                parts.add("ייפתח שדה סיסמה");
            } else {
                parts.add("ייפתח שדה לקביעת"
                        + " סיסמה חדשה");
                parts.add("סיסמה של 4 תווים לפחות");
                parts.add("מעכשיו המעבר לנגן"
                        + " הרגיל ידרוש אותה");
            }
            if (playing) {
                parts.add("אחרי האישור הניגון"
                        + " ימשיך מיד בנגן הרגיל");
                if (!localFile) {
                    parts.add("אם שמע נשמע ממקום"
                            + " אחר, עצור אותו שם");
                }
            } else {
                parts.add("אחרי האישור השיר"
                        + " נשאר מושהה עד"
                        + " לחיצת ניגון");
            }
            parts.add("הדיאלוג והתפריט ייסגרו");
            return String.join(" · ", parts);
        }
        switch (kind) {
            case SETMODE_PLAY:
                parts.add("ייפתח מסך ההגדרות"
                        + " ומקטע הניגון"
                        + " יהיה פתוח");
                break;
            case SETMODE_LOOK:
                parts.add("ייפתח מסך ההגדרות"
                        + " ומקטע המראה והתעתיק"
                        + " יהיה פתוח");
                break;
            case SETMODE_PRIVACY:
                parts.add("ייפתח מסך ההגדרות"
                        + " ומקטע הפרטיות"
                        + " והבטיחות יהיה פתוח");
                break;
            case SETMODE_STORAGE:
                parts.add("ייפתח מסך ההגדרות"
                        + " ומקטע האחסון"
                        + " יהיה פתוח");
                break;
            case SETMODE_MANAGE:
                parts.add("ייפתח מסך ההגדרות"
                        + " ואפשרויות המצב"
                        + " והסיסמה יהיו"
                        + " פתוחות למעלה");
                break;
            default:
                parts.add("ייפתח מסך ההגדרות"
                        + " עם חיפוש הגדרה למעלה");
                break;
        }
        if (queryActive) {
            parts.add("חיפוש ההגדרות ינוקה");
        }
        parts.add(playing ? "השיר ממשיך כפי שהוא"
                : "השיר נשאר מושהה");
        parts.add("הדיאלוג והתפריט ייסגרו");
        parts.add(regular && relock
                ? "חזרה לנגן תנעל למצב כשר"
                : "אפשר לחזור לנגן"
                        + " בכפתור החזרה");
        return String.join(" · ", parts);
    }

    /** UI60.2: סנכרון וכיול נגישים באמת — עד
     *  עכשיו אריח הסנכרון החי (57.9) הראה רק
     *  היסט, ולצדו נשאר אריח עיוור נפרד „כוון
     *  סנכרון לשורה“ שפעל מיד או היה דהוי בלי
     *  שורה נוכחית ובלי לומר לפני ההקשה אם
     *  הכיול זמין ולמה לא. כאן מצב/יעד/סיבה
     *  טהורים לאריח חי אחד ולדיאלוג דק אחד:
     *  היסט, שורה נוכחית וזמינות כיול על
     *  האריח, ובדיאלוג היסט מוקדם/מאוחר,
     *  איפוס, כיול לשורה הנוכחית עם שורת
     *  היעד האמיתית, כיול לפי בחירת שורה,
     *  ובלי מילים חיפוש־שוב/הדבקה. כשר ורגיל
     *  אותו דיאלוג נקי, בלי אזכור תמונות/וידאו;
     *  בלי רומנטי. */
    static final int SYNC_EARLIER = 0;
    static final int SYNC_LATER = 1;
    static final int SYNC_RESET = 2;
    static final int SYNC_CAL_CURRENT = 3;
    static final int SYNC_CAL_PICK = 4;
    static final int SYNC_RETRY = 5;
    static final int SYNC_PASTE = 6;
    /** שורה נוכחית כנה: מספר מתוך כלל, או
     *  כן כשאין מילים/אין שורה עדיין. */
    static String syncLinePart(int curIdx,
            int total) {
        if (total <= 0) {
            return "עוד אין מילים לשיר הזה";
        }
        if (curIdx < 0 || curIdx >= total) {
            return "עוד אין שורה נוכחית";
        }
        return "שורה " + (curIdx + 1)
                + " מתוך " + total;
    }
    /** סיבה שכיול לשורה הנוכחית לא זמין,
     *  "" כשאפשר: אורח לא נשמר, בלי מילים,
     *  בלי שורה נוכחית, או שורה בלי תזמון. */
    static String syncCalCurrentUnavailable(
            boolean guest, boolean hasLines,
            boolean hasCurrent,
            boolean currentTimed) {
        if (guest) {
            return "במצב אורח סנכרון לא נשמר";
        }
        if (!hasLines) {
            return "עוד אין מילים לשיר הזה";
        }
        if (!hasCurrent) {
            return "עוד אין שורה נוכחית";
        }
        if (!currentTimed) {
            return "לשורה הנוכחית אין תזמון";
        }
        return "";
    }
    /** סיבה שכיול לפי בחירת שורה לא זמין:
     *  בחירה עובדת גם לפני השורה הראשונה,
     *  אבל לא באורח, בלי מילים או כשאין
     *  שום שורה מתוזמנת לבחור. */
    static String syncCalPickUnavailable(
            boolean guest, boolean hasLines,
            boolean anyTimed) {
        if (guest) {
            return "במצב אורח סנכרון לא נשמר";
        }
        if (!hasLines) {
            return "עוד אין מילים לשיר הזה";
        }
        if (!anyTimed) {
            return "לשורות אין תזמון";
        }
        return "";
    }
    /** זמינות כיול על האריח ובמצב, עם
     *  הסיבה כשהוא לא זמין. */
    static String syncCalPart(boolean guest,
            boolean hasLines, boolean anyTimed) {
        String why = syncCalPickUnavailable(
                guest, hasLines, anyTimed);
        if (why.isEmpty()) return "כיול זמין";
        if (!hasLines) return "כיול לא זמין";
        return "כיול לא זמין: " + why;
    }
    /** תווית אריח חיה: היסט נוכחי, שורה
     *  נוכחית, וכיול זמין או לא ולמה. */
    static String syncTileLabel(double offset,
            int curIdx, int total, boolean guest,
            boolean anyTimed) {
        String offsetPart =
                Math.abs(syncClamp(offset)) < 0.05
                        ? syncOffsetText(offset)
                        : "היסט "
                                + syncOffsetText(offset);
        return "◷ סנכרון וכיול: " + offsetPart
                + " · " + syncLinePart(curIdx, total)
                + " · " + syncCalPart(guest,
                        total > 0, anyTimed);
    }
    /** ערך קצר לאריח עצמו: ההיסט האמיתי. */
    static String syncTileDisplay(double offset) {
        return "◷ סנכרון וכיול: "
                + syncOffsetText(offset);
    }
    /** מצב כן בראש הדיאלוג: היסט וכיוון
     *  הכיתוב, שורה, כיול, ניגון והסתרה. */
    static String syncStateText(double offset,
            int curIdx, int total, boolean guest,
            boolean anyTimed, boolean playing,
            boolean hideLine) {
        java.util.List<String> parts =
                new ArrayList<>();
        parts.add(syncOffsetStateText(offset));
        parts.add(syncLinePart(curIdx, total));
        parts.add(syncCalPart(guest,
                total > 0, anyTimed));
        parts.add(playing ? "השיר מתנגן עכשיו"
                : "השיר מושהה כרגע");
        if (hideLine && total > 0) {
            parts.add("מוסתר לתרגול"
                    + " — התצוגה ממוסכת");
        }
        return String.join(" · ", parts);
    }
    /** דרך עם הסבר כן על הכותרת עצמה;
     *  בכיול־נוכחית גם מספר שורת היעד. */
    static String syncOptionLabel(int kind,
            int curIdx, int total) {
        switch (kind) {
            case SYNC_EARLIER:
                return "כיתוב מוקדם יותר"
                        + " — צעדי היסט אחורה";
            case SYNC_LATER:
                return "כיתוב מאוחר יותר"
                        + " — צעדי היסט קדימה";
            case SYNC_RESET:
                return "איפוס סנכרון"
                        + " — חזרה לזמן המקורי";
            case SYNC_CAL_CURRENT:
                return "כיול לשורה הנוכחית — "
                        + syncLinePart(curIdx, total);
            case SYNC_CAL_PICK:
                return "כיול לפי בחירת שורה"
                        + " — השורה שמתנגנת עכשיו";
            case SYNC_RETRY:
                return "חיפוש מילים שוב"
                        + " — סנכרון יופיע"
                        + " כשיהיו מילים";
            default:
                return "הדבקת מילים"
                        + " — סנכרון יופיע"
                        + " כשיהיו מילים";
        }
    }
    /** כפתור צעד היסט עם הכיוון והגודל. */
    static String syncStepButtonLabel(
            double step) {
        String amount = step == Math.floor(step)
                ? String.valueOf(
                        (long) Math.abs(step))
                : String.valueOf(Math.abs(step));
        return (step < 0 ? "מוקדם −" : "מאוחר +")
                + amount + " שנ׳";
    }
    /** כפתור הפעולה עצמו, עם שורת היעד
     *  האמיתית בכיול־נוכחית כשיש שורה. */
    static String syncOptionButtonLabel(int kind,
            int curIdx, int total) {
        switch (kind) {
            case SYNC_RESET:
                return "↺ אפס סנכרון";
            case SYNC_CAL_CURRENT:
                if (curIdx >= 0
                        && curIdx < total) {
                    return "◷ כייל לשורה "
                            + (curIdx + 1);
                }
                return "◷ כייל לשורה הנוכחית";
            case SYNC_CAL_PICK:
                return "◷ בחר שורה לכיול";
            case SYNC_RETRY:
                return "↻ חפש מילים שוב";
            default:
                return "✎ הדבק מילים";
        }
    }
    /** סיבה כנה לפני הקשה לכל דרך, כפי
     *  שהקוד באמת: אורח, בלי מילים, בלי
     *  שורה נוכחית, בלי תזמון, גבול היסט,
     *  כבר מאופס, או בלי אינטרנט. */
    static String syncOptionUnavailable(int kind,
            double offset, boolean guest,
            boolean hasLines, boolean hasCurrent,
            boolean currentTimed,
            boolean anyTimed, boolean online) {
        switch (kind) {
            case SYNC_EARLIER:
                return syncStepUnavailable(offset,
                        -0.5, guest, hasLines);
            case SYNC_LATER:
                return syncStepUnavailable(offset,
                        0.5, guest, hasLines);
            case SYNC_RESET:
                return syncResetUnavailable(offset,
                        guest, hasLines);
            case SYNC_CAL_CURRENT:
                return syncCalCurrentUnavailable(
                        guest, hasLines, hasCurrent,
                        currentTimed);
            case SYNC_CAL_PICK:
                return syncCalPickUnavailable(
                        guest, hasLines, anyTimed);
            case SYNC_RETRY:
                return online ? ""
                        : "אין אינטרנט כרגע";
            default:
                return guest
                        ? "במצב אורח מילים"
                                + " שהודבקו לא נשמרות"
                        : "";
        }
    }
    /** יעד כן לפני הקשה: ההיסט שיהיה אחרי
     *  כל צעד, שורת היעד בכיול־נוכחית, לאן
     *  הולכים בבחירת שורה/חיפוש/הדבקה, ומה
     *  קורה לדיאלוג ולתפריט. */
    static String syncOptionTarget(int kind,
            double offset, int curIdx, int total,
            double resultOffset,
            String unavailable) {
        if (unavailable != null
                && !unavailable.isEmpty()) {
            return unavailable
                    + " · אפשר לבחור דרך אחרת";
        }
        java.util.List<String> parts =
                new ArrayList<>();
        switch (kind) {
            case SYNC_EARLIER:
                parts.add("חצי שניה מוקדם יותר"
                        + ": יהיה "
                        + syncOffsetText(
                                offset - 0.5));
                parts.add("שניה מוקדם יותר"
                        + ": יהיה "
                        + syncOffsetText(offset - 1));
                parts.add("נשמר לשיר הזה");
                parts.add("הדיאלוג נשאר פתוח"
                        + " ומתעדכן");
                break;
            case SYNC_LATER:
                parts.add("חצי שניה מאוחר יותר"
                        + ": יהיה "
                        + syncOffsetText(
                                offset + 0.5));
                parts.add("שניה מאוחר יותר"
                        + ": יהיה "
                        + syncOffsetText(offset + 1));
                parts.add("נשמר לשיר הזה");
                parts.add("הדיאלוג נשאר פתוח"
                        + " ומתעדכן");
                break;
            case SYNC_RESET:
                parts.add("ההיסט יהיה ללא היסט");
                parts.add("הכיתוב יחזור"
                        + " לזמן המקורי");
                parts.add("נשמר לשיר הזה");
                parts.add("הדיאלוג נשאר פתוח"
                        + " ומתעדכן");
                break;
            case SYNC_CAL_CURRENT:
                parts.add("שורת היעד היא "
                        + syncLinePart(curIdx, total));
                parts.add("ההקשה אומרת"
                        + " שהשורה הזאת"
                        + " מתחילה עכשיו");
                parts.add("ההיסט יהיה "
                        + syncOffsetText(resultOffset));
                parts.add("נשמר לשיר הזה");
                parts.add("הדיאלוג נשאר פתוח"
                        + " ומתעדכן");
                break;
            case SYNC_CAL_PICK:
                parts.add("ייפתח רשימת שורות"
                        + " קרובות לשורה הנוכחית");
                parts.add("בחר את השורה"
                        + " שמתנגנת עכשיו");
                parts.add("ההיסט יישמר לשיר הזה");
                parts.add("ביטול חוזר לכאן");
                parts.add("הדיאלוג נשאר פתוח"
                        + " ומתעדכן");
                break;
            case SYNC_RETRY:
                parts.add("החיפוש יתחיל מיד");
                parts.add("הדיאלוג ייסגר"
                        + " והתפריט נשאר מתחת");
                parts.add("סנכרון יופיע"
                        + " כשיהיו מילים");
                break;
            default:
                parts.add("ייפתח שדה"
                        + " הדבקת מילים");
                parts.add("הדיאלוג ייסגר"
                        + " והתפריט נשאר מתחת");
                parts.add("סנכרון יופיע"
                        + " כשיהיו מילים");
                break;
        }
        return String.join(" · ", parts);
    }

    /** UI57.8: סיכום אישי כן לשיר אחד — רק מה שבאמת
     *  קיים אצל המשתמש (האזנות/דירוג/מועדף/שמור/
     *  סימניות/שורות אהובות/הערות), "" כשאין כלום,
     *  בלי שורת „0“ שמבטיחה מידע שאין. באורח הקורא
     *  לא מבקש את השורה בכלל: שמירות אישיות אינן
     *  נכתבות באורח, והצגת ערכים ישנים הייתה מטעה. */
    static String songInfoPersonal(int plays, int skips,
            int rating, boolean favorite, boolean offlineSaved,
            int bookmarks, int favLines, int notes) {
        java.util.List<String> parts = new ArrayList<>();
        if (plays > 0) parts.add(plays + " האזנות");
        if (skips > 0) parts.add(skips + " דילוגים");
        int r = Math.max(0, Math.min(5, rating));
        if (r > 0) parts.add("★" + r);
        if (favorite) parts.add("♥ במועדפים");
        if (offlineSaved) parts.add("⬇ שמור באפליקציה");
        if (bookmarks > 0) parts.add("⚑ סימניות בשיר (" + bookmarks + ")");
        if (favLines > 0) {
            parts.add("♥ שורות אהובות (" + favLines + ")");
        }
        if (notes > 0) parts.add("✎ הערות בשיר (" + notes + ")");
        return String.join(" · ", parts);
    }

    /** UI57.8: שורות „מידע על השיר“ — המחרוזת הייתה
     *  מתורגמת EN/AR בלי שום מסך, ופרטי השיר היו
     *  מפוזרים: שם מקורי רק בחיפוש, מקור שורות רק
     *  בכותרת השכבה, דירוג/האזנות/סימניות רק בתפריטים
     *  נפרדים. כאן שורה דקה אחת לכל פרט אמיתי, בסדר
     *  קריאה קבוע; פרט חסר/לא־ידוע נאמר כן („משך לא
     *  ידוע“/„עוד אין שורות“) או מושמט כשהוא אופציונלי
     *  (גרסה/תור/אישי), לא מנוחש. ערכי שם/זמר חוזרים
     *  כפי שהם — הקורא לא מתרגם שמות פרטיים. */
    static java.util.List<String[]> songInfoRows(
            String titleHe, String titleAr, String channelHe,
            String durationText, String versionBadge,
            int lineCount, String lyricsSource,
            int queuePos, int queueSize, String personal) {
        java.util.List<String[]> rows = new ArrayList<>();
        String he = titleHe == null ? "" : titleHe.trim();
        String ar = titleAr == null ? "" : titleAr.trim();
        if (!he.isEmpty() || !ar.isEmpty()) {
            rows.add(new String[]{"שם השיר",
                    he.isEmpty() ? ar : he});
        }
        if (!he.isEmpty() && !ar.isEmpty()
                && !ar.equals(he)) {
            rows.add(new String[]{"שם מקורי", ar});
        }
        String ch = channelHe == null ? "" : channelHe.trim();
        if (!ch.isEmpty()) rows.add(new String[]{"זמר", ch});
        String dur = durationText == null
                ? "" : durationText.trim();
        rows.add(new String[]{"משך",
                dur.isEmpty() ? "משך לא ידוע" : dur});
        String badge = versionBadge == null
                ? "" : versionBadge.trim();
        if (!badge.isEmpty()) {
            rows.add(new String[]{"גרסה", badge});
        }
        String src = lyricsSource == null
                ? "" : lyricsSource.trim();
        String lines = lineCount > 0
                ? lineCount + " שורות"
                        + (src.isEmpty() ? "" : " · " + src)
                : src.isEmpty() ? "עוד אין שורות" : src;
        rows.add(new String[]{"שורות ומקור", lines});
        if (queueSize > 1 && queuePos >= 1
                && queuePos <= queueSize) {
            rows.add(new String[]{"בתור",
                    queuePos + "/" + queueSize});
        }
        String mine = personal == null ? "" : personal.trim();
        if (!mine.isEmpty()) {
            rows.add(new String[]{"אצלך", mine});
        }
        return rows;
    }

    /** UI60.3: מידע על השיר נגיש באמת — עד
     *  עכשיו האריח בתפריט הנגן היה עיוור
     *  („ⓘ מידע על השיר“ בלי משך, שורות או
     *  מקום בתור לפני ההקשה) והדיאלוג היה
     *  רשימת פרטים בלי שורת מצב חיה ממוקדת,
     *  בלי תצוגה חיה, ועם כפתור יחיד „עוד
     *  מאותו זמר“ בלי יעד כן לפני ההקשה.
     *  כאן מצב/יעד/סיבה טהורים לאריח חי אחד
     *  ולדיאלוג דק אחד: משך אמיתי, שורות
     *  ומקורן ומקום בתור על האריח, ובדיאלוג
     *  עוד מאותו זמר וקפיצה לשורה הנוכחית.
     *  כשר ורגיל אותו דיאלוג נקי; בלי רומנטי.
     *  באורח קריאה וחיפוש עובדים. */
    static final int SONGINFO_MORE = 0;
    static final int SONGINFO_LINE = 1;
    /** שורות ומקורן, או כן כשעוד אין שורות
     *  או כשהמקור אומר שמחפשים עכשיו. */
    static String songInfoLinesPart(int lineCount,
            String source) {
        String src = source == null
                ? "" : source.trim();
        if (lineCount > 0) {
            return lineCount + " שורות"
                    + (src.isEmpty() ? ""
                            : " · " + src);
        }
        return src.isEmpty()
                ? "עוד אין שורות" : src;
    }
    /** מקום אמיתי בתור, או כן כשיחיד, לא
     *  בתור או כשהתור ריק. */
    static String songInfoQueuePart(int queuePos,
            int queueSize) {
        int size = Math.max(0, queueSize);
        if (size <= 0) return "התור ריק";
        if (queuePos < 1 || queuePos > size) {
            return "השיר לא בתור הנוכחי";
        }
        if (size == 1) return "שיר יחיד בתור";
        return "מקום בתור " + queuePos
                + "/" + size;
    }
    /** תווית אריח חיה: משך אמיתי, שורות
     *  ומקורן ומקום בתור לפני ההקשה, או
     *  כן כשמשך/שורות/תור חסרים. */
    static String songInfoTileLabel(
            String durationText, int lineCount,
            String source, int queuePos,
            int queueSize) {
        String dur = durationText == null
                ? "" : durationText.trim();
        return "ⓘ מידע על השיר: "
                + (dur.isEmpty()
                        ? "משך לא ידוע" : dur)
                + " · " + songInfoLinesPart(
                        lineCount, source)
                + " · " + songInfoQueuePart(
                        queuePos, queueSize);
    }
    /** ערך קצר לאריח עצמו: משך ושורות. */
    static String songInfoTileDisplay(
            String durationText, int lineCount) {
        String dur = durationText == null
                ? "" : durationText.trim();
        return "ⓘ מידע: "
                + (dur.isEmpty()
                        ? "משך לא ידוע" : dur)
                + " · " + (lineCount > 0
                        ? lineCount + " שורות"
                        : "עוד אין שורות");
    }
    /** מצב כן בראש הדיאלוג: משך, שורות
     *  ומקור, מקום בתור, ניגון, אורח
     *  והסתרת תרגול. */
    static String songInfoStateText(
            String durationText, int lineCount,
            String source, int queuePos,
            int queueSize, boolean isCurrent,
            boolean playing, boolean guest,
            boolean hideLine) {
        String dur = durationText == null
                ? "" : durationText.trim();
        java.util.List<String> parts =
                new ArrayList<>();
        parts.add(dur.isEmpty()
                ? "משך לא ידוע" : "משך " + dur);
        parts.add(songInfoLinesPart(
                lineCount, source));
        parts.add(songInfoQueuePart(
                queuePos, queueSize));
        parts.add(!isCurrent
                ? "השיר הזה לא מתנגן עכשיו"
                : playing
                        ? "השיר מתנגן עכשיו"
                        : "השיר מושהה כרגע");
        if (guest) {
            parts.add("במצב אורח קריאה עובדת");
        }
        if (hideLine && isCurrent
                && lineCount > 0) {
            parts.add("מוסתר לתרגול"
                    + " — התצוגה ממוסכת");
        }
        return String.join(" · ", parts);
    }
    /** דרך עם הסבר כן על הכותרת עצמה;
     *  בקפיצה גם מספר שורת היעד. */
    static String songInfoOptionLabel(int kind,
            int curIdx, int total,
            boolean isCurrent) {
        if (kind == SONGINFO_MORE) {
            return "עוד מאותו זמר"
                    + " — חיפוש שם הזמר בבית";
        }
        if (!isCurrent) {
            return "לשורה הנוכחית — "
                    + "השיר הזה לא מתנגן עכשיו";
        }
        if (total <= 0) {
            return "לשורה הנוכחית"
                    + " — עוד אין שורות";
        }
        if (curIdx < 0 || curIdx >= total) {
            return "לשורה הנוכחית"
                    + " — עוד אין שורה נוכחית";
        }
        return "לשורה הנוכחית — שורה "
                + (curIdx + 1) + " מתוך " + total;
    }
    /** כפתור הפעולה עצמו, עם שורת היעד
     *  האמיתית בקפיצה כשיש שורה. */
    static String songInfoOptionButtonLabel(
            int kind, int curIdx, int total) {
        if (kind == SONGINFO_MORE) {
            return "עוד מאותו זמר";
        }
        if (curIdx >= 0 && curIdx < total) {
            return "↪ לשורה " + (curIdx + 1);
        }
        return "↪ לשורה הנוכחית";
    }
    /** סיבה כנה לפני הקשה לכל דרך, כפי
     *  שהקוד באמת: בלי שם זמר, בלי
     *  אינטרנט, שיר לא מתנגן, בלי שורות,
     *  בלי שורה נוכחית, או שורות שלא
     *  מוצגות במיקוד/נהיגה. */
    static String songInfoOptionUnavailable(
            int kind, boolean hasSinger,
            boolean online, boolean isCurrent,
            boolean hasLines, boolean hasCurrent,
            boolean linesShown) {
        if (kind == SONGINFO_MORE) {
            if (!hasSinger) {
                return "לא ידוע שם הזמר";
            }
            return online ? ""
                    : "אין אינטרנט כרגע";
        }
        if (!isCurrent) {
            return "השיר הזה לא מתנגן עכשיו";
        }
        if (!hasLines) return "עוד אין שורות";
        if (!hasCurrent) {
            return "עוד אין שורה נוכחית";
        }
        if (!linesShown) {
            return "במצב מיקוד או נהיגה"
                    + " השורות לא מוצגות";
        }
        return "";
    }
    /** יעד כן לפני הקשה: מה ייסגר, לאן
     *  עוברים ומה מחפשים בעוד־מאותו־זמר,
     *  ולאיזו שורה גוללים בקפיצה, ומה
     *  קורה לניגון. שם הזמר עצמו מתווסף
     *  אצל הקורא כפי שהוא, בלי תרגום. */
    static String songInfoOptionTarget(int kind,
            int curIdx, int total,
            boolean playing, boolean isCurrent,
            boolean onPlayerScreen, boolean guest,
            boolean hideLine, String unavailable) {
        if (unavailable != null
                && !unavailable.isEmpty()) {
            return unavailable
                    + " · אפשר לבחור דרך אחרת";
        }
        java.util.List<String> parts =
                new ArrayList<>();
        parts.add("הדיאלוג והתפריט ייסגרו");
        if (kind == SONGINFO_MORE) {
            parts.add("מעבר לבית"
                    + " וחיפוש שם הזמר");
            if (guest) {
                parts.add("באורח החיפוש עובד");
            }
            parts.add(playing
                    ? "הניגון ממשיך כפי שהוא"
                    : isCurrent
                            ? "השיר נשאר מושהה"
                            : "אין ניגון כרגע");
        } else {
            parts.add((onPlayerScreen
                    ? "המסך יגלול לשורה "
                    : "ייפתח הנגן והמסך"
                            + " יגלול לשורה ")
                    + (curIdx + 1)
                    + " מתוך " + total);
            if (hideLine) {
                parts.add("בתרגול הסתרה"
                        + " השורה נשארת ממוסכת");
            }
            parts.add(playing
                    ? "הניגון ממשיך כפי שהוא"
                    : "השיר נשאר מושהה");
        }
        return String.join(" · ", parts);
    }

    /** UI60.4: תפריט שורת־שיר (⋮ בכל שורה בבית,
     *  חיפוש, ספרייה ודף זמר) נגיש באמת — עד
     *  עכשיו הכפתור היה עיוור („אפשרויות: שם“)
     *  והתפריט היה רשימת setItems אחת: שמונה
     *  פעולות בלי מצב חי ממוקד, בלי תצוגה חיה,
     *  ובלי יעד כן לפני הקשה (מה נשמר באמת?
     *  הדיאלוג נסגר? לאן בתור? מה באורח?),
     *  ולא־זמין רק דהוי עם טוסט אחרי שהתפריט
     *  כבר נסגר. כאן מצב/יעד/סיבה טהורים
     *  לאריח ⋮ חי אחד ולדיאלוג דק אחד: שמור/
     *  ממתין/משלים, מועדפים, דירוג, מקום בתור
     *  ורשימות על האריח ובמצב, ולכל דרך כותרת,
     *  יעד כן וכפתור. שמירה/מועדפים/נגן־הבא/
     *  תור נשארים בדיאלוג וניתנים להיפוך מיד;
     *  דירוג/רשימה/שיתוף/מידע סוגרים ופותחים
     *  את שלהם, וזה נאמר לפני ההקשה. כנות:
     *  שמור הוא שיר+מילים+תעתיק באפליקציה,
     *  הניגון עצמו דורש אינטרנט. כשר ורגיל
     *  אותו דיאלוג נקי; בלי רומנטי. */
    static final int ROW_SAVE = 0;
    static final int ROW_FAV = 1;
    static final int ROW_RATE = 2;
    static final int ROW_NEXT = 3;
    static final int ROW_QUEUE = 4;
    static final int ROW_PLAYLIST = 5;
    static final int ROW_SHARE = 6;
    static final int ROW_INFO = 7;
    /** מקום אמיתי בתור לשורת־שיר, עם נוכחי/
     *  הבא־בתור קודם למספר היבש. */
    static String rowMenuQueuePart(boolean isCurrent,
            boolean playing, boolean alreadyNext,
            int queuePos, int queueSize) {
        if (isCurrent) {
            return playing ? "מתנגן עכשיו"
                    : "השיר הנוכחי, מושהה";
        }
        if (alreadyNext) return "כבר הבא בתור";
        return songInfoQueuePart(queuePos, queueSize);
    }
    /** תווית אריח ⋮ חיה: שמור, מועדפים,
     *  דירוג ומקום בתור לפני ההקשה, או כן
     *  כשעוד אין כלום ובאורח. שם השיר עצמו
     *  מתווסף אצל הקורא כפי שהוא. */
    static String rowMenuTileLabel(boolean saved,
            boolean pending, boolean fetching,
            boolean favorite, int rating,
            boolean isCurrent, boolean playing,
            boolean alreadyNext, int queuePos,
            int queueSize, boolean guest) {
        java.util.List<String> parts =
                new ArrayList<>();
        parts.add(dlSaveSavedPart(saved, pending,
                fetching, false));
        parts.add(favRateFavPart(favorite));
        parts.add(rating > 0
                ? "דירוג ★"
                        + Math.max(0,
                                Math.min(5, rating))
                : "לא דורג");
        parts.add(rowMenuQueuePart(isCurrent,
                playing, alreadyNext, queuePos,
                queueSize));
        if (guest) {
            parts.add("באורח שמירות אישיות"
                    + " לא נשמרות");
        }
        return "אפשרויות שיר: "
                + String.join(" · ", parts);
    }
    /** מצב כן בראש הדיאלוג: משך, שמור,
     *  מועדפים, דירוג מלא, תור, רשימות
     *  ואורח — מה שבאמת יש, לא מנוחש. */
    static String rowMenuStateText(
            String durationText, boolean saved,
            boolean pending, boolean fetching,
            boolean favorite, int rating,
            boolean isCurrent, boolean playing,
            boolean alreadyNext, int queuePos,
            int queueSize, int inLists,
            int totalLists, boolean guest) {
        String dur = durationText == null
                ? "" : durationText.trim();
        java.util.List<String> parts =
                new ArrayList<>();
        parts.add(dur.isEmpty()
                ? "משך לא ידוע" : "משך " + dur);
        parts.add(dlSaveSavedPart(saved, pending,
                fetching, false));
        parts.add(favRateFavPart(favorite));
        parts.add(rating > 0
                ? "הדירוג שלך: "
                        + favRateStars(rating)
                : "עוד לא דירגת את השיר הזה");
        parts.add(rowMenuQueuePart(isCurrent,
                playing, alreadyNext, queuePos,
                queueSize));
        parts.add(favRatePlaylistPart(inLists,
                totalLists));
        if (guest) {
            parts.add("באורח שמירות אישיות"
                    + " לא נשמרות");
            parts.add("קריאה, תור ושיתוף"
                    + " עובדים באורח");
        }
        return String.join(" · ", parts);
    }
    /** דרך עם המצב האמיתי על הכותרת עצמה:
     *  מה שמור/מדורג/בתור עכשיו, לפני הקשה. */
    static String rowMenuOptionLabel(int kind,
            boolean saved, boolean pending,
            boolean fetching, boolean favorite,
            int rating, boolean isCurrent,
            boolean alreadyNext, int queuePos,
            int queueSize, int totalLists,
            String durationText) {
        if (kind == ROW_SAVE) {
            if (fetching) {
                return "⬇ משלים מילים לאופליין…"
                        + " — חכה להשלמה";
            }
            if (saved && pending) {
                return "⬇ שמור ✓ · ממתין להשלמת"
                        + " המילים — הקשה מסירה";
            }
            return saved
                    ? "⬇ שמור ✓ · הסר מהשמורים"
                            + " — הקשה מסירה"
                    : "⬇ הורדה ושמירה"
                            + " — מילים ותעתיק"
                            + " באפליקציה";
        }
        if (kind == ROW_FAV) {
            return favorite
                    ? "♥ במועדפים ✓ · הסר"
                            + " — הקשה מסירה"
                    : "♡ הוסף למועדפים"
                            + " — נשמר בספרייה שלך";
        }
        if (kind == ROW_RATE) {
            return "★ דירוג: "
                    + favRateRatingPart(rating)
                    + " — הקשה פותחת כוכבים";
        }
        if (kind == ROW_NEXT) {
            if (isCurrent) {
                return "⏭ נגן הבא — כבר מתנגן";
            }
            if (alreadyNext) {
                return "⏭ נגן הבא — כבר הבא בתור";
            }
            return queuePos >= 1
                    ? "⏭ נגן הבא — יעבור בתור"
                            + " למיד אחרי הנוכחי"
                    : "⏭ נגן הבא — מיד אחרי"
                            + " השיר הנוכחי";
        }
        if (kind == ROW_QUEUE) {
            return queuePos >= 1
                    ? "＋ הוסף לתור — כבר בתור,"
                            + " מקום " + queuePos
                            + "/" + Math.max(
                                    queuePos, queueSize)
                    : "＋ הוסף לתור — לסוף התור,"
                            + " מקום "
                            + (Math.max(0, queueSize)
                                    + 1);
        }
        if (kind == ROW_PLAYLIST) {
            return totalLists > 0
                    ? "▤ הוסף לרשימה — "
                            + totalLists
                            + " רשימות לבחירה"
                    : "▤ הוסף לרשימה — עוד אין"
                            + " רשימות, אפשר ליצור";
        }
        if (kind == ROW_SHARE) {
            return "↗ שתף שיר — שם השיר והקישור";
        }
        String dur = durationText == null
                ? "" : durationText.trim();
        return "ⓘ מידע על השיר — "
                + (dur.isEmpty()
                        ? "משך לא ידוע"
                        : "משך " + dur);
    }
    /** כפתור הפעולה עצמו, עם היעד האמיתי
     *  בתור כשמוסיפים לסופו. */
    static String rowMenuOptionButtonLabel(int kind,
            boolean saved, boolean favorite,
            int rating, int queueSize) {
        if (kind == ROW_SAVE) {
            return saved ? "⬇ הסר מהשמורים"
                    : "⬇ הורדה ושמירה";
        }
        if (kind == ROW_FAV) {
            return favorite ? "♥ הסר מהמועדפים"
                    : "♡ הוסף למועדפים";
        }
        if (kind == ROW_RATE) {
            return rating > 0 ? "★ שנה דירוג"
                    : "★ דרג בכוכבים";
        }
        if (kind == ROW_NEXT) return "⏭ נגן הבא";
        if (kind == ROW_QUEUE) {
            return "＋ לסוף התור · מקום "
                    + (Math.max(0, queueSize) + 1);
        }
        if (kind == ROW_PLAYLIST) {
            return "▤ הוסף לרשימה";
        }
        if (kind == ROW_SHARE) return "↗ שתף שיר";
        return "ⓘ מידע על השיר";
    }
    /** סיבה כנה לפני הקשה לכל דרך, כפי
     *  שהקוד באמת: אורח לא שומר שמירות
     *  אישיות, משלים־מילים לא מתהפך באמצע,
     *  מזהה לא־תקין לא נשמר, ונוכחי/הבא/
     *  כבר־בתור הם לא פעולה. שיתוף ומידע
     *  הם קריאה ועובדים גם באורח. */
    static String rowMenuOptionUnavailable(int kind,
            boolean saved, boolean fetching,
            boolean guest, boolean savable,
            boolean isCurrent, boolean alreadyNext,
            int queuePos) {
        if (kind == ROW_SAVE) {
            if (guest) {
                return "במצב אורח שמירה לא נשמרת";
            }
            if (fetching) {
                return "משלים מילים לאופליין…";
            }
            if (!saved && !savable) {
                return "השיר הזה לא נשמר"
                        + " באפליקציה";
            }
            return "";
        }
        if (kind == ROW_FAV) {
            if (guest) {
                return "במצב אורח מועדפים"
                        + " לא נשמרים";
            }
            if (!savable) {
                return "השיר הזה לא נשמר"
                        + " במועדפים וברשימות";
            }
            return "";
        }
        if (kind == ROW_RATE) {
            return guest
                    ? "במצב אורח דירוג לא נשמר"
                    : "";
        }
        if (kind == ROW_NEXT) {
            if (isCurrent) {
                return "השיר כבר מתנגן";
            }
            if (alreadyNext) {
                return "כבר הבא בתור";
            }
            return "";
        }
        if (kind == ROW_QUEUE) {
            return queuePos >= 1 ? "כבר בתור" : "";
        }
        if (kind == ROW_PLAYLIST) {
            if (guest) {
                return "במצב אורח רשימות"
                        + " לא נשמרות";
            }
            if (!savable) {
                return "השיר הזה לא נשמר"
                        + " במועדפים וברשימות";
            }
            return "";
        }
        return "";
    }
    /** מה קורה לניגון, כן לפי המצב האמיתי. */
    static String rowMenuPlaybackPart(
            boolean playing, boolean hasCurrent) {
        if (playing && hasCurrent) {
            return "הניגון ממשיך כפי שהוא";
        }
        return hasCurrent
                ? "השיר הנוכחי נשאר מושהה"
                : "אין ניגון כרגע";
    }
    /** יעד כן לפני הקשה: מה נשאר פתוח וניתן
     *  להיפוך מיד, מה סוגר ופותח דיאלוג אחר,
     *  לאיזה מקום בתור, ומה קורה לניגון. */
    static String rowMenuOptionTarget(int kind,
            boolean saved, boolean favorite,
            int rating, boolean playing,
            boolean hasCurrent, int queuePos,
            int queueSize, int totalLists,
            boolean guest, String unavailable) {
        if (unavailable != null
                && !unavailable.isEmpty()) {
            return unavailable
                    + " · אפשר לבחור דרך אחרת";
        }
        java.util.List<String> parts =
                new ArrayList<>();
        if (kind == ROW_SAVE) {
            if (saved) {
                parts.add("השיר יוסר מהשמורים");
                parts.add("הדיאלוג נשאר פתוח"
                        + " ואפשר להחזיר מיד");
            } else {
                parts.add("השיר יישמר באפליקציה");
                parts.add("המילים והתעתיק"
                        + " יושלמו לשמירה"
                        + " בלי אינטרנט");
                parts.add("הניגון עצמו"
                        + " דורש אינטרנט");
                parts.add("הדיאלוג נשאר פתוח");
            }
            parts.add("הניגון לא משתנה");
        } else if (kind == ROW_FAV) {
            parts.add(favorite
                    ? "השיר יוסר מהמועדפים"
                    : "השיר יישמר במועדפים");
            parts.add(favorite
                    ? "הדיאלוג נשאר פתוח"
                            + " ואפשר להחזיר מיד"
                    : "הדיאלוג נשאר פתוח");
            parts.add("הניגון לא משתנה");
        } else if (kind == ROW_RATE) {
            parts.add("הדיאלוג ייסגר"
                    + " וייפתחו כוכבי הדירוג");
            parts.add(rating > 0
                    ? "הדירוג שלך: "
                            + favRateStars(rating)
                    : "עוד לא דירגת את השיר הזה");
            parts.add(rowMenuPlaybackPart(playing,
                    hasCurrent));
        } else if (kind == ROW_NEXT) {
            if (!hasCurrent && queueSize <= 0) {
                parts.add("השיר ייכנס לתור"
                        + " כראשון");
            } else if (queuePos >= 1) {
                parts.add("השיר יעבור בתור"
                        + " למיד אחרי הנוכחי");
            } else {
                parts.add("השיר ייכנס מיד"
                        + " אחרי הנוכחי בתור");
            }
            parts.add("הדיאלוג נשאר פתוח");
            parts.add(rowMenuPlaybackPart(playing,
                    hasCurrent));
        } else if (kind == ROW_QUEUE) {
            parts.add("השיר יתווסף לסוף התור");
            parts.add("מקום "
                    + (Math.max(0, queueSize) + 1)
                    + " מתוך "
                    + (Math.max(0, queueSize) + 1));
            parts.add("הדיאלוג נשאר פתוח");
            parts.add("הניגון לא משתנה");
        } else if (kind == ROW_PLAYLIST) {
            if (totalLists > 0) {
                parts.add("הדיאלוג ייסגר וייפתחו "
                        + totalLists
                        + " רשימות לבחירה");
                parts.add("אפשר גם ליצור"
                        + " רשימה חדשה");
            } else {
                parts.add("הדיאלוג ייסגר"
                        + " וייפתח יצירת"
                        + " רשימה ראשונה");
                parts.add("השיר יתווסף אליה");
            }
            parts.add(rowMenuPlaybackPart(playing,
                    hasCurrent));
        } else if (kind == ROW_SHARE) {
            parts.add("הדיאלוג ייסגר"
                    + " וייפתח שיתוף");
            parts.add("שם השיר והקישור בלבד");
            if (guest) {
                parts.add("באורח שיתוף עובד");
            }
            parts.add(rowMenuPlaybackPart(playing,
                    hasCurrent));
        } else {
            parts.add("הדיאלוג ייסגר וייפתח"
                    + " מידע על השיר");
            parts.add("משך, שורות ומקום בתור");
            parts.add("קריאה בלבד");
            if (guest) {
                parts.add("במצב אורח קריאה עובדת");
            }
            parts.add(rowMenuPlaybackPart(playing,
                    hasCurrent));
        }
        return String.join(" · ", parts);
    }

    /** UI60.5: תפריט ⋮ של שורת־תור נגיש באמת —
     *  עד עכשיו האריח היה עיוור („אפשרויות בתור:
     *  שם“) והתפריט רשימה קצרה של נגן/הזזה/הסרה
     *  בלי מקום ומצב חיים, בלי שמור/מועדפים/
     *  שיתוף/מידע, ובלי יעד כן לפני הקשה. כאן
     *  מצב/יעד/סיבה טהורים לאריח חי אחד
     *  (מקום n/N, מתנגן/הבא/כבר התנגן, ושמור/
     *  מועדפים/דירוג כשיש) ולדיאלוג דק אחד:
     *  נגן עכשיו בקפיצה בתור, הזזה למעלה/למטה/
     *  לראש/לסוף, הסרה והחזרה לאותו מקום, נגן
     *  הבא, שמור/מועדפים, שיתוף ומידע — רק מה
     *  שקיים באמת. פעולות התור והשמירה נשארות
     *  בדיאלוג ומתעדכנות חיים; נגן/שיתוף/מידע
     *  סוגרים ופותחים את שלהם, וזה נאמר מראש.
     *  לא־זמין (מתנגן עכשיו, ראשון/אחרון להזזה,
     *  כבר הבא, הוסר מהתור, אורח לשמירות) עם
     *  סיבה לפני ההקשה. כשר ורגיל אותו דיאלוג
     *  נקי; בלי רומנטי. */
    static final int QROW_PLAY = 0;
    static final int QROW_UP = 1;
    static final int QROW_DOWN = 2;
    static final int QROW_TOP = 3;
    static final int QROW_BOTTOM = 4;
    static final int QROW_REMOVE = 5;
    static final int QROW_NEXT = 6;
    static final int QROW_SAVE = 7;
    static final int QROW_FAV = 8;
    static final int QROW_SHARE = 9;
    static final int QROW_INFO = 10;
    /** יחס השורה למקום הנוכחי בתור, במילים
     *  אמיתיות: מתנגן/מושהה רק כשהשורה היא גם
     *  המקום הנוכחי וגם השיר הנוכחי, הבא הוא
     *  מיד אחרי המקום הנוכחי, ולפניו כבר התנגן. */
    static String queueRowRelationPart(int idx,
            int queueSize, int queueIndex,
            boolean isCurrent, boolean playing) {
        if (idx < 0 || queueSize <= 0) {
            return "השיר כבר לא בתור";
        }
        int qi = Math.min(queueIndex, queueSize - 1);
        if (isCurrent && idx == qi) {
            return playing ? "מתנגן עכשיו"
                    : "השיר הנוכחי, מושהה";
        }
        if (qi >= 0 && idx < qi) return "כבר התנגן";
        if (idx == qi + 1) return "הבא בתור";
        if (idx == qi) return "מסומן כנוכחי בתור";
        return "בהמשך התור";
    }
    /** מקום אמיתי בתור, או הוסר והמקום שהיה. */
    static String queueRowPlacePart(int idx,
            int queueSize, int removedPlace) {
        if (idx >= 0 && queueSize > 0) {
            return "מקום בתור " + (idx + 1)
                    + "/" + queueSize;
        }
        if (removedPlace > 0) {
            return "הוסר מהתור · היה מקום "
                    + removedPlace;
        }
        return "השיר כבר לא בתור";
    }
    static boolean queueRowAlreadyNext(int idx,
            int queueIndex, boolean isCurrent) {
        return idx >= 0 && !isCurrent
                && idx == queueIndex + 1;
    }
    /** תווית אריח ⋮ חיה: מקום ויחס תמיד,
     *  ושמור/מועדפים/דירוג כשיש באמת. שם
     *  השיר עצמו מתווסף אצל הקורא כפי שהוא. */
    static String queueRowTileLabel(int idx,
            int queueSize, int queueIndex,
            boolean isCurrent, boolean playing,
            boolean saved, boolean pending,
            boolean fetching, boolean favorite,
            int rating, boolean guest) {
        java.util.List<String> parts =
                new ArrayList<>();
        parts.add(queueRowPlacePart(idx,
                queueSize, 0));
        parts.add(queueRowRelationPart(idx,
                queueSize, queueIndex, isCurrent,
                playing));
        if (saved || pending || fetching) {
            parts.add(dlSaveSavedPart(saved,
                    pending, fetching, false));
        }
        if (favorite) {
            parts.add(favRateFavPart(true));
        }
        if (rating > 0) {
            parts.add("דירוג ★" + Math.max(0,
                    Math.min(5, rating)));
        }
        if (guest) {
            parts.add("באורח שמירות אישיות"
                    + " לא נשמרות");
        }
        return "אפשרויות בתור: "
                + String.join(" · ", parts);
    }
    /** מצב כן בראש הדיאלוג: מקום, יחס, משך,
     *  שמור, מועדפים, דירוג ואורח. */
    static String queueRowStateText(
            String durationText, int idx,
            int queueSize, int queueIndex,
            boolean isCurrent, boolean playing,
            boolean saved, boolean pending,
            boolean fetching, boolean favorite,
            int rating, boolean guest,
            int removedPlace) {
        String dur = durationText == null
                ? "" : durationText.trim();
        java.util.List<String> parts =
                new ArrayList<>();
        parts.add(queueRowPlacePart(idx,
                queueSize, removedPlace));
        if (idx >= 0) {
            parts.add(queueRowRelationPart(idx,
                    queueSize, queueIndex,
                    isCurrent, playing));
        }
        parts.add(dur.isEmpty()
                ? "משך לא ידוע" : "משך " + dur);
        parts.add(dlSaveSavedPart(saved, pending,
                fetching, false));
        parts.add(favRateFavPart(favorite));
        parts.add(rating > 0
                ? "הדירוג שלך: "
                        + favRateStars(rating)
                : "עוד לא דירגת את השיר הזה");
        if (guest) {
            parts.add("באורח שמירות אישיות"
                    + " לא נשמרות");
            parts.add("תור, ניגון ושיתוף"
                    + " עובדים באורח");
        }
        return String.join(" · ", parts);
    }
    /** דרך עם המצב האמיתי על הכותרת עצמה:
     *  מקום נוכחי ומקום יעד לפני הקשה. שמור/
     *  מועדפים/שיתוף/מידע באותן מילים בדיוק
     *  כמו בתפריט שורת־השיר. */
    static String queueRowOptionLabel(int kind,
            int idx, int queueSize, int queueIndex,
            boolean isCurrent, boolean playing,
            boolean hasCurrent, boolean saved,
            boolean pending, boolean fetching,
            boolean favorite, int removedPlace,
            String durationText) {
        if (kind == QROW_PLAY) {
            if (idx < 0) {
                return "▶ נגן עכשיו — השיר"
                        + " כבר לא בתור";
            }
            if (isCurrent) {
                return playing
                        ? "▶ נגן עכשיו — כבר מתנגן"
                        : "▶ נגן עכשיו — השיר"
                                + " הנוכחי, מושהה";
            }
            return "▶ נגן עכשיו — קפיצה למקום "
                    + (idx + 1) + "/" + queueSize
                    + " בתור";
        }
        if (kind == QROW_UP) {
            if (idx < 0) {
                return "↑ הזז למעלה — השיר"
                        + " כבר לא בתור";
            }
            return idx == 0
                    ? "↑ הזז למעלה — כבר"
                            + " ראשון בתור"
                    : "↑ הזז למעלה — למקום "
                            + idx + "/" + queueSize;
        }
        if (kind == QROW_DOWN) {
            if (idx < 0) {
                return "↓ הזז למטה — השיר"
                        + " כבר לא בתור";
            }
            return idx >= queueSize - 1
                    ? "↓ הזז למטה — כבר"
                            + " אחרון בתור"
                    : "↓ הזז למטה — למקום "
                            + (idx + 2) + "/"
                            + queueSize;
        }
        if (kind == QROW_TOP) {
            if (idx < 0) {
                return "⤒ העבר לראש התור — השיר"
                        + " כבר לא בתור";
            }
            return idx == 0
                    ? "⤒ העבר לראש התור — כבר"
                            + " ראשון בתור"
                    : "⤒ העבר לראש התור — למקום"
                            + " 1/" + queueSize;
        }
        if (kind == QROW_BOTTOM) {
            if (idx < 0) {
                return "⤓ העבר לסוף התור — השיר"
                        + " כבר לא בתור";
            }
            return idx >= queueSize - 1
                    ? "⤓ העבר לסוף התור — כבר"
                            + " אחרון בתור"
                    : "⤓ העבר לסוף התור — למקום "
                            + queueSize + "/"
                            + queueSize;
        }
        if (kind == QROW_REMOVE) {
            if (idx >= 0) {
                return "✕ הסר מהתור — ממקום "
                        + (idx + 1) + "/"
                        + queueSize;
            }
            return removedPlace > 0
                    ? "↩ הוסר מהתור — הקשה"
                            + " מחזירה למקום "
                            + removedPlace
                    : "↩ הוסר מהתור — הקשה"
                            + " מחזירה לסוף התור";
        }
        if (kind == QROW_NEXT) {
            if (isCurrent) {
                return playing
                        ? "⏭ נגן הבא — כבר מתנגן"
                        : "⏭ נגן הבא — זה השיר"
                                + " הנוכחי";
            }
            if (queueRowAlreadyNext(idx,
                    queueIndex, isCurrent)) {
                return "⏭ נגן הבא — כבר הבא בתור";
            }
            if (idx < 0) {
                if (hasCurrent) {
                    return "⏭ נגן הבא — יחזור לתור"
                            + " מיד אחרי הנוכחי";
                }
                return queueIndex < 0
                        ? "⏭ נגן הבא — יחזור"
                                + " לראש התור"
                        : "⏭ נגן הבא — יחזור לתור"
                                + " אחרי המקום הנוכחי";
            }
            if (hasCurrent) {
                return "⏭ נגן הבא — יעבור בתור"
                        + " למיד אחרי הנוכחי";
            }
            return queueIndex < 0
                    ? "⏭ נגן הבא — יעבור לראש התור"
                    : "⏭ נגן הבא — יעבור בתור"
                            + " אחרי המקום הנוכחי";
        }
        if (kind == QROW_SAVE) {
            return rowMenuOptionLabel(ROW_SAVE,
                    saved, pending, fetching,
                    favorite, 0, isCurrent, false,
                    idx + 1, queueSize, 0,
                    durationText);
        }
        if (kind == QROW_FAV) {
            return rowMenuOptionLabel(ROW_FAV,
                    saved, pending, fetching,
                    favorite, 0, isCurrent, false,
                    idx + 1, queueSize, 0,
                    durationText);
        }
        if (kind == QROW_SHARE) {
            return rowMenuOptionLabel(ROW_SHARE,
                    saved, pending, fetching,
                    favorite, 0, isCurrent, false,
                    idx + 1, queueSize, 0,
                    durationText);
        }
        return rowMenuOptionLabel(ROW_INFO,
                saved, pending, fetching,
                favorite, 0, isCurrent, false,
                idx + 1, queueSize, 0,
                durationText);
    }
    /** כפתור הפעולה עצמו, עם מקום היעד
     *  האמיתי כשיש לאן לזוז. */
    static String queueRowOptionButtonLabel(
            int kind, int idx, int queueSize,
            boolean saved, boolean favorite,
            int removedPlace) {
        if (kind == QROW_PLAY) {
            return idx >= 0
                    ? "▶ נגן עכשיו · מקום "
                            + (idx + 1) + "/"
                            + queueSize
                    : "▶ נגן עכשיו";
        }
        if (kind == QROW_UP) {
            return idx > 0
                    ? "↑ הזז למעלה · למקום " + idx
                    : "↑ הזז למעלה";
        }
        if (kind == QROW_DOWN) {
            return idx >= 0 && idx < queueSize - 1
                    ? "↓ הזז למטה · למקום "
                            + (idx + 2)
                    : "↓ הזז למטה";
        }
        if (kind == QROW_TOP) {
            return idx > 0
                    ? "⤒ לראש התור · מקום 1"
                    : "⤒ לראש התור";
        }
        if (kind == QROW_BOTTOM) {
            return idx >= 0 && idx < queueSize - 1
                    ? "⤓ לסוף התור · מקום "
                            + queueSize
                    : "⤓ לסוף התור";
        }
        if (kind == QROW_REMOVE) {
            if (idx >= 0) return "✕ הסר מהתור";
            return removedPlace > 0
                    ? "↩ החזר לתור · מקום "
                            + removedPlace
                    : "↩ החזר לסוף התור";
        }
        if (kind == QROW_NEXT) return "⏭ נגן הבא";
        if (kind == QROW_SAVE) {
            return rowMenuOptionButtonLabel(
                    ROW_SAVE, saved, favorite,
                    0, queueSize);
        }
        if (kind == QROW_FAV) {
            return rowMenuOptionButtonLabel(
                    ROW_FAV, saved, favorite,
                    0, queueSize);
        }
        if (kind == QROW_SHARE) {
            return rowMenuOptionButtonLabel(
                    ROW_SHARE, saved, favorite,
                    0, queueSize);
        }
        return rowMenuOptionButtonLabel(
                ROW_INFO, saved, favorite,
                0, queueSize);
    }
    /** סיבה כנה לפני הקשה לכל דרך, כפי
     *  שהקוד באמת: מתנגן עכשיו לא קופץ לעצמו,
     *  ראשון/אחרון לא זז החוצה, הוסר לא זז
     *  ולא מתנגן מהתור, ואורח לא שומר שמירות
     *  אישיות. הסרה/החזרה, שיתוף ומידע תמיד
     *  עובדים, גם באורח. */
    static String queueRowOptionUnavailable(
            int kind, int idx, int queueSize,
            int queueIndex, boolean isCurrent,
            boolean playing, boolean saved,
            boolean fetching, boolean guest,
            boolean savable) {
        if (kind == QROW_PLAY) {
            if (idx < 0) {
                return "השיר כבר לא בתור";
            }
            return isCurrent && playing
                    ? "השיר כבר מתנגן" : "";
        }
        if (kind == QROW_UP || kind == QROW_TOP) {
            if (idx < 0) {
                return "השיר כבר לא בתור";
            }
            return idx == 0
                    ? "כבר ראשון בתור" : "";
        }
        if (kind == QROW_DOWN
                || kind == QROW_BOTTOM) {
            if (idx < 0) {
                return "השיר כבר לא בתור";
            }
            return idx >= queueSize - 1
                    ? "כבר אחרון בתור" : "";
        }
        if (kind == QROW_NEXT) {
            if (isCurrent) {
                return playing
                        ? "השיר כבר מתנגן"
                        : "זה השיר הנוכחי";
            }
            return queueRowAlreadyNext(idx,
                    queueIndex, isCurrent)
                    ? "כבר הבא בתור" : "";
        }
        if (kind == QROW_SAVE) {
            return rowMenuOptionUnavailable(
                    ROW_SAVE, saved, fetching,
                    guest, savable, isCurrent,
                    false, idx + 1);
        }
        if (kind == QROW_FAV) {
            return rowMenuOptionUnavailable(
                    ROW_FAV, saved, fetching,
                    guest, savable, isCurrent,
                    false, idx + 1);
        }
        return "";
    }
    /** יעד כן לפני הקשה: מה נשאר פתוח וניתן
     *  להיפוך מיד כאן, מה סוגר ופותח את שלו,
     *  לאיזה מקום בדיוק, ומה קורה לניגון. */
    static String queueRowOptionTarget(int kind,
            int idx, int queueSize, int queueIndex,
            boolean isCurrent, boolean playing,
            boolean hasCurrent, boolean saved,
            boolean favorite, boolean guest,
            int removedPlace, String unavailable) {
        if (unavailable != null
                && !unavailable.isEmpty()) {
            return unavailable
                    + " · אפשר לבחור דרך אחרת";
        }
        java.util.List<String> parts =
                new ArrayList<>();
        if (kind == QROW_PLAY) {
            if (isCurrent) {
                parts.add("הדיאלוג ייסגר והשיר"
                        + " הנוכחי ייפתח מהמקום"
                        + " שעצר");
            } else {
                parts.add("הדיאלוג ייסגר והשיר"
                        + " ייפתח לנגינה ממקום "
                        + (idx + 1) + "/"
                        + queueSize + " בתור");
                parts.add("המקום בתור יעבור"
                        + " לשיר הזה");
            }
            parts.add("סדר התור לא משתנה");
        } else if (kind == QROW_UP
                || kind == QROW_DOWN
                || kind == QROW_TOP
                || kind == QROW_BOTTOM) {
            int dest = kind == QROW_UP ? idx
                    : kind == QROW_DOWN ? idx + 2
                    : kind == QROW_TOP ? 1
                    : queueSize;
            parts.add("השיר יעבור למקום "
                    + dest + "/" + queueSize
                    + " בתור");
            parts.add("הדיאלוג נשאר פתוח"
                    + " ואפשר להחזיר מיד");
            parts.add("הניגון לא משתנה");
        } else if (kind == QROW_REMOVE) {
            if (idx >= 0) {
                parts.add("השיר יוסר מהתור");
                parts.add("הדיאלוג נשאר פתוח"
                        + " ואפשר להחזיר מיד"
                        + " לאותו מקום");
            } else {
                parts.add(removedPlace > 0
                        ? "השיר יחזור לתור למקום "
                                + removedPlace
                        : "השיר יחזור לסוף התור");
                parts.add("הדיאלוג נשאר פתוח");
            }
            parts.add("הניגון לא משתנה");
        } else if (kind == QROW_NEXT) {
            if (idx < 0) {
                if (hasCurrent) {
                    parts.add("השיר יחזור לתור"
                            + " מיד אחרי הנוכחי");
                } else if (queueIndex < 0) {
                    parts.add("השיר יחזור"
                            + " לראש התור");
                } else {
                    parts.add("השיר יחזור לתור"
                            + " אחרי המקום הנוכחי");
                }
            } else if (hasCurrent) {
                parts.add("השיר יעבור בתור"
                        + " למיד אחרי הנוכחי");
            } else if (queueIndex < 0) {
                parts.add("השיר יעבור לראש התור");
            } else {
                parts.add("השיר יעבור בתור"
                        + " אחרי המקום הנוכחי");
            }
            parts.add("הדיאלוג נשאר פתוח");
            parts.add(rowMenuPlaybackPart(playing,
                    hasCurrent));
        } else if (kind == QROW_SAVE) {
            return rowMenuOptionTarget(ROW_SAVE,
                    saved, favorite, 0, playing,
                    hasCurrent, idx + 1, queueSize,
                    0, guest, "");
        } else if (kind == QROW_FAV) {
            return rowMenuOptionTarget(ROW_FAV,
                    saved, favorite, 0, playing,
                    hasCurrent, idx + 1, queueSize,
                    0, guest, "");
        } else if (kind == QROW_SHARE) {
            return rowMenuOptionTarget(ROW_SHARE,
                    saved, favorite, 0, playing,
                    hasCurrent, idx + 1, queueSize,
                    0, guest, "");
        } else {
            return rowMenuOptionTarget(ROW_INFO,
                    saved, favorite, 0, playing,
                    hasCurrent, idx + 1, queueSize,
                    0, guest, "");
        }
        return String.join(" · ", parts);
    }

    /** UI60.6: תפריט ⋮ של רשימת השמעה בספרייה
     *  נגיש באמת — עד עכשיו האריח היה עיוור
     *  („אפשרויות רשימה שם“) והתפריט רשימת
     *  setItems של נגן מעורבב/סדר אחר/שנה שם/
     *  שכפל/מזג/מיין ושמור/שתף/נקה כפילויות/
     *  מחק בלי מצב חי ובלי יעד כן לפני הקשה,
     *  פריטים מתים נעלמו, ובאורח רק סיומת
     *  „לא זמין כרגע“. כאן מצב/יעד/סיבה טהורים
     *  לאריח חי אחד (שם אצל הקורא, מספר שירים,
     *  משך כולל, כפילויות כשיש, פתוחה/סגורה,
     *  חיפוש מסנן כשיש, אורח) ולדיאלוג דק אחד
     *  עם כל הדרכים תמיד: נגן מעורבב (או נגן
     *  לשיר יחיד), נגן בסדר אחר, שנה שם, שכפל,
     *  מזג לתוך, מיין ושמור, שתף, נקה כפילויות
     *  ומחק רשימה. שכפל/מיין/נקה כפילויות
     *  נשארים בדיאלוג, מתעדכנים חיים וניתנים
     *  להיפוך מיד כאן (מחיקת העותק, החזרת
     *  הסדר הקודם, החזרת הכפילויות); ניגון/
     *  סדר/שם/מיזוג/שיתוף/מחיקה סוגרים ופותחים
     *  את שלהם, וזה נאמר מראש. לא־זמין (ריקה/
     *  מסוננת־ריקה לניגון, שיר יחיד לסדר/מיון,
     *  אין רשימה אחרת למיזוג, אין כפילויות,
     *  אורח לשינויים) עם סיבה לפני ההקשה.
     *  כשר ורגיל אותו דיאלוג נקי; בלי רומנטי. */
    static final int PLIST_PLAY = 0;
    static final int PLIST_ORDER = 1;
    static final int PLIST_RENAME = 2;
    static final int PLIST_DUPLICATE = 3;
    static final int PLIST_MERGE = 4;
    static final int PLIST_SORT = 5;
    static final int PLIST_SHARE = 6;
    static final int PLIST_DEDUPE = 7;
    static final int PLIST_DELETE = 8;
    /** ספירה אמיתית: מסוננים מתוך הכול כשהחיפוש
     *  מסנן, ריקה במילים, אחרת כל השירים. */
    static String playlistCountPart(int total,
            int shown, boolean filtering) {
        if (filtering) {
            return "בחיפוש מוצגים " + shown
                    + " מתוך " + total + " שירים";
        }
        if (total <= 0) return "הרשימה ריקה";
        return total + " שירים";
    }
    /** תווית אריח ⋮ חיה: ספירה, משך כולל כשידוע,
     *  כפילויות כשיש, פתוחה/סגורה ואורח. שם
     *  הרשימה עצמו מתווסף אצל הקורא כפי שהוא. */
    static String playlistTileLabel(int total,
            int shown, String durationText, int dup,
            boolean expanded, boolean filtering,
            boolean guest) {
        String dur = durationText == null
                ? "" : durationText.trim();
        java.util.List<String> parts =
                new ArrayList<>();
        parts.add(playlistCountPart(total, shown,
                filtering));
        if (!dur.isEmpty()) {
            parts.add("משך כולל " + dur);
        }
        if (dup > 0) {
            parts.add(dup + " כפילויות");
        }
        parts.add(expanded ? "פתוחה" : "סגורה");
        if (guest) {
            parts.add("באורח שינויי רשימה"
                    + " לא נשמרים");
        }
        return "אפשרויות רשימה: "
                + String.join(" · ", parts);
    }
    /** מצב כן בראש הדיאלוג: ספירה/סינון, משך
     *  כולל, כפילויות, פתוחה/סגורה, רשימות
     *  אחרות ואורח. */
    static String playlistStateText(int total,
            int shown, String durationText, int dup,
            boolean expanded, boolean filtering,
            int otherCount, boolean guest) {
        String dur = durationText == null
                ? "" : durationText.trim();
        java.util.List<String> parts =
                new ArrayList<>();
        parts.add(playlistCountPart(total, shown,
                filtering));
        if (total > 0) {
            parts.add(dur.isEmpty()
                    ? "משך כולל לא ידוע"
                    : "משך כולל " + dur);
        }
        if (dup > 0) {
            parts.add(dup + " כפילויות");
        } else if (total > 1) {
            parts.add("אין כפילויות");
        }
        parts.add(expanded ? "פתוחה" : "סגורה");
        parts.add(otherCount > 1
                ? "עוד " + otherCount + " רשימות"
                : otherCount == 1
                        ? "עוד רשימה אחת"
                        : "אין רשימה אחרת");
        if (guest) {
            parts.add("באורח שינויי רשימה"
                    + " לא נשמרים");
            parts.add("ניגון ושיתוף עובדים באורח");
        }
        return String.join(" · ", parts);
    }
    /** תצוגה חיה בלי חיתוך: שם הרשימה והשיר
     *  הראשון, או המסוננים והראשון מהם, או
     *  ריקה/מסוננת־ריקה במילים. שם ושיר כפי
     *  שהם, כמו שם שיר בתפריט שורת־השיר. */
    static String playlistPreviewText(String name,
            String firstTitle, int total, int shown,
            boolean filtering) {
        String listName = name == null ? "" : name;
        String first = firstTitle == null
                ? "" : firstTitle.trim();
        if (total <= 0) {
            return listName + " · הרשימה ריקה";
        }
        if (shown <= 0) {
            return listName
                    + " · אין שירים מתאימים"
                    + " לחיפוש ברשימה";
        }
        if (filtering) {
            return listName + " · מסוננים: "
                    + shown + " מתוך " + total
                    + (first.isEmpty() ? ""
                            : " · שיר ראשון"
                                    + " מהמסוננים: "
                                    + first);
        }
        return listName
                + (first.isEmpty() ? ""
                        : " · שיר ראשון: " + first);
    }
    /** איך המיון־ושמירה ממיין באמת, לפי מיון
     *  הספרייה הנוכחי (מקורי נשמר כמיון שם,
     *  כמו בקוד הקיים). */
    static String playlistSortPart(int sortMode) {
        if (sortMode == 2) return "מהקצר לארוך";
        if (sortMode == 3) return "מהארוך לקצר";
        if (sortMode == 4) return "לפי ערוץ";
        return "לפי שם";
    }
    /** דרך עם המצב האמיתי על הכותרת עצמה:
     *  כמה יתנגנו/מהמסוננים, כפילויות, רשימות
     *  אחרות, ומצב היפוך כשפעולה כבר נעשתה
     *  כאן בדיאלוג. */
    static String playlistOptionLabel(int kind,
            int total, int shown, int playableShown,
            int dup, int otherCount, int sortMode,
            boolean filtering, String createdCopy,
            boolean sortUndo, int dedupeRemoved) {
        if (kind == PLIST_PLAY) {
            if (shown <= 0) {
                return total <= 0
                        ? "⇄ נגן מעורבב — הרשימה ריקה"
                        : "⇄ נגן מעורבב — אין שירים"
                                + " מתאימים לחיפוש";
            }
            if (playableShown <= 0) {
                return "⇄ נגן מעורבב — אין שירים"
                        + " שאפשר לנגן מיד";
            }
            if (shown == 1) {
                return filtering
                        ? "▶ נגן — שיר יחיד"
                                + " מהמסוננים"
                        : "▶ נגן — שיר יחיד";
            }
            return filtering
                    ? "⇄ נגן מעורבב — " + shown
                            + " מהמסוננים מתוך "
                            + total + " שירים"
                    : "⇄ נגן מעורבב — " + shown
                            + " שירים";
        }
        if (kind == PLIST_ORDER) {
            if (shown <= 0) {
                return total <= 0
                        ? "↕ נגן בסדר אחר…"
                                + " — הרשימה ריקה"
                        : "↕ נגן בסדר אחר…"
                                + " — אין שירים"
                                + " מתאימים לחיפוש";
            }
            if (playableShown <= 0) {
                return "↕ נגן בסדר אחר…"
                        + " — אין שירים"
                        + " שאפשר לנגן מיד";
            }
            if (playableShown == 1) {
                return "↕ נגן בסדר אחר…"
                        + " — שיר יחיד, אין סדר אחר";
            }
            return filtering
                    ? "↕ נגן בסדר אחר… — "
                            + playableShown
                            + " מהמסוננים שאפשר לנגן"
                    : "↕ נגן בסדר אחר… — "
                            + playableShown
                            + " שירים שאפשר לנגן";
        }
        if (kind == PLIST_RENAME) {
            return total <= 0
                    ? "✎ שנה שם — הרשימה ריקה"
                    : "✎ שנה שם — " + total
                            + " שירים לא משתנים";
        }
        if (kind == PLIST_DUPLICATE) {
            if (createdCopy != null
                    && !createdCopy.isEmpty()) {
                return "⧉ נוצר ״" + createdCopy
                        + "״ — הקשה מוחקת אותו";
            }
            return "⧉ שכפל — עותק עם " + total
                    + " שירים";
        }
        if (kind == PLIST_MERGE) {
            if (otherCount <= 0) {
                return "▤ מזג לתוך…"
                        + " — אין רשימה אחרת";
            }
            return otherCount == 1
                    ? "▤ מזג לתוך… — רשימה"
                            + " אחרת אחת לבחירה"
                    : "▤ מזג לתוך… — עוד "
                            + otherCount
                            + " רשימות לבחירה";
        }
        if (kind == PLIST_SORT) {
            if (sortUndo) {
                return "↕ מוין ונשמר — הקשה"
                        + " מחזירה את הסדר הקודם";
            }
            if (total <= 0) {
                return "↕ מיין ושמור"
                        + " — הרשימה ריקה";
            }
            if (total == 1) {
                return "↕ מיין ושמור — שיר"
                        + " יחיד, אין מה למיין";
            }
            return "↕ מיין ושמור — "
                    + playlistSortPart(sortMode)
                    + ", כל " + total + " השירים";
        }
        if (kind == PLIST_SHARE) {
            return total <= 0
                    ? "↗ שתף — הרשימה ריקה"
                    : "↗ שתף — שם הרשימה ו־"
                            + total + " שירים";
        }
        if (kind == PLIST_DEDUPE) {
            if (dedupeRemoved > 0) {
                return "✂ הוסרו " + dedupeRemoved
                        + " כפילויות — הקשה"
                        + " מחזירה אותן";
            }
            return dup > 0
                    ? "✂ נקה כפילויות — " + dup
                            + " כפילויות"
                    : "✂ נקה כפילויות"
                            + " — אין כפילויות";
        }
        return total <= 0
                ? "⌫ מחק רשימה — הרשימה ריקה"
                : "⌫ מחק רשימה — " + total
                        + " שירים ברשימה";
    }
    /** כפתור הפעולה עצמו, עם הספירה האמיתית
     *  ומצב ההיפוך כשפעולה כבר נעשתה כאן. */
    static String playlistOptionButtonLabel(
            int kind, int shown, boolean filtering,
            int dup, String createdCopy,
            boolean sortUndo, int dedupeRemoved) {
        if (kind == PLIST_PLAY) {
            if (shown < 2) return "▶ נגן";
            return filtering
                    ? "⇄ נגן מעורבב · " + shown
                            + " מהמסוננים"
                    : "⇄ נגן מעורבב · " + shown;
        }
        if (kind == PLIST_ORDER) {
            return "↕ נגן בסדר אחר…";
        }
        if (kind == PLIST_RENAME) return "✎ שנה שם";
        if (kind == PLIST_DUPLICATE) {
            return createdCopy != null
                    && !createdCopy.isEmpty()
                    ? "⌫ מחק את העותק שנוצר"
                    : "⧉ שכפל";
        }
        if (kind == PLIST_MERGE) {
            return "▤ מזג לתוך…";
        }
        if (kind == PLIST_SORT) {
            return sortUndo
                    ? "↩ החזר סדר קודם"
                    : "↕ מיין ושמור";
        }
        if (kind == PLIST_SHARE) return "↗ שתף";
        if (kind == PLIST_DEDUPE) {
            if (dedupeRemoved > 0) {
                return "↩ החזר כפילויות שהוסרו";
            }
            return dup > 0
                    ? "✂ נקה כפילויות (" + dup + ")"
                    : "✂ נקה כפילויות";
        }
        return "⌫ מחק רשימה";
    }
    /** סיבה כנה לפני הקשה לכל דרך, כפי שהקוד
     *  באמת: ריקה/מסוננת־ריקה לא מתנגנת, שיר
     *  יחיד בלי סדר אחר ובלי מיון, בלי רשימה
     *  אחרת אין מיזוג, בלי כפילויות אין ניקוי,
     *  ואורח לא שומר שינויי רשימה. ניגון ושיתוף
     *  עובדים באורח. היפוך של פעולה שנעשתה
     *  כאן זמין תמיד, חוץ מאורח. */
    static String playlistOptionUnavailable(
            int kind, int total, int shown,
            int playableShown, int dup,
            int otherCount, boolean guest,
            boolean sortUndo, int dedupeRemoved) {
        if (guest) {
            if (kind == PLIST_RENAME) {
                return "במצב אורח שינוי שם"
                        + " לא נשמר";
            }
            if (kind == PLIST_DUPLICATE) {
                return "במצב אורח שכפול לא נשמר";
            }
            if (kind == PLIST_MERGE) {
                return "במצב אורח מיזוג לא נשמר";
            }
            if (kind == PLIST_SORT) {
                return "במצב אורח מיון לא נשמר";
            }
            if (kind == PLIST_DEDUPE) {
                return "במצב אורח ניקוי"
                        + " כפילויות לא נשמר";
            }
            if (kind == PLIST_DELETE) {
                return "במצב אורח מחיקה"
                        + " לא נשמרת";
            }
        }
        if (kind == PLIST_PLAY) {
            if (shown <= 0) {
                return total <= 0
                        ? "הרשימה ריקה"
                        : "אין שירים מתאימים"
                                + " לחיפוש ברשימה";
            }
            return playableShown <= 0
                    ? "אין שירים שאפשר לנגן מיד"
                    : "";
        }
        if (kind == PLIST_ORDER) {
            if (shown <= 0) {
                return total <= 0
                        ? "הרשימה ריקה"
                        : "אין שירים מתאימים"
                                + " לחיפוש ברשימה";
            }
            if (playableShown <= 0) {
                return "אין שירים שאפשר לנגן מיד";
            }
            return playableShown == 1
                    ? "שיר יחיד, אין סדר אחר" : "";
        }
        if (kind == PLIST_MERGE) {
            return otherCount <= 0
                    ? "אין רשימה אחרת למזג לתוכה"
                    : "";
        }
        if (kind == PLIST_SORT) {
            if (sortUndo) return "";
            if (total <= 0) return "הרשימה ריקה";
            return total == 1
                    ? "שיר יחיד, אין מה למיין" : "";
        }
        if (kind == PLIST_SHARE) {
            return total <= 0
                    ? "הרשימה ריקה, אין מה לשתף"
                    : "";
        }
        if (kind == PLIST_DEDUPE) {
            if (dedupeRemoved > 0) return "";
            return dup <= 0 ? "אין כפילויות" : "";
        }
        return "";
    }
    /** יעד כן לפני הקשה: מה נשאר פתוח וניתן
     *  להיפוך מיד כאן, מה סוגר ופותח את שלו,
     *  מה בדיוק ייכנס לתור/יישלח/יימחק, ומה
     *  לא משתנה. */
    static String playlistOptionTarget(int kind,
            int total, int shown, int playableShown,
            int dup, int otherCount, int sortMode,
            boolean filtering, boolean guest,
            String createdCopy, boolean sortUndo,
            int dedupeRemoved, String unavailable) {
        if (unavailable != null
                && !unavailable.isEmpty()) {
            return unavailable
                    + " · אפשר לבחור דרך אחרת";
        }
        java.util.List<String> parts =
                new ArrayList<>();
        if (kind == PLIST_PLAY) {
            if (playableShown == 1) {
                parts.add("הדיאלוג ייסגר והשיר"
                        + " ייפתח לנגינה");
            } else {
                parts.add("הדיאלוג ייסגר ו־"
                        + playableShown
                        + " שירים ייכנסו לתור"
                        + " בסדר מעורבב");
            }
            if (filtering) {
                parts.add("רק המסוננים"
                        + " ייכנסו לתור");
            }
            parts.add("הרשימה עצמה לא משתנה");
            if (guest) {
                parts.add("באורח ניגון עובד");
            }
        } else if (kind == PLIST_ORDER) {
            parts.add("הדיאלוג ייסגר וייפתח"
                    + " בחירת סדר נגינה");
            parts.add("מהקצר, מהארוך או"
                    + " בתורות לפי זמר");
            if (filtering) {
                parts.add("רק מהמסוננים");
            }
            parts.add("הרשימה עצמה לא משתנה");
            if (guest) {
                parts.add("באורח ניגון עובד");
            }
        } else if (kind == PLIST_RENAME) {
            parts.add("הדיאלוג ייסגר וייפתח"
                    + " שם חדש");
            parts.add("השירים והסדר לא משתנים");
            parts.add("שם ריק או קיים לא יישמר");
        } else if (kind == PLIST_DUPLICATE) {
            if (createdCopy != null
                    && !createdCopy.isEmpty()) {
                parts.add("העותק שנוצר יימחק");
                parts.add("הדיאלוג נשאר פתוח");
            } else {
                parts.add("עותק חדש עם כל"
                        + " השירים ייווצר");
                parts.add("הדיאלוג נשאר פתוח"
                        + " ואפשר למחוק את העותק"
                        + " מיד כאן");
            }
            parts.add("הרשימה הזו לא משתנה");
        } else if (kind == PLIST_MERGE) {
            parts.add("הדיאלוג ייסגר וייפתח"
                    + " בחירת רשימת יעד");
            parts.add("השירים יתווספו ליעד"
                    + " בלי כפילויות");
            parts.add("הרשימה הזו נשארת"
                    + " כמו שהיא");
        } else if (kind == PLIST_SORT) {
            if (sortUndo) {
                parts.add("הסדר הקודם יחזור"
                        + " ויישמר");
                parts.add("הדיאלוג נשאר פתוח");
            } else {
                parts.add("כל השירים ברשימה"
                        + " ימוינו "
                        + playlistSortPart(sortMode)
                        + " ויישמרו");
                if (filtering) {
                    parts.add("גם שירים שהחיפוש"
                            + " הסתיר");
                }
                parts.add("הדיאלוג נשאר פתוח"
                        + " ואפשר להחזיר את הסדר"
                        + " הקודם מיד כאן");
            }
        } else if (kind == PLIST_SHARE) {
            parts.add("הדיאלוג ייסגר"
                    + " וייפתח שיתוף");
            if (total <= 15) {
                parts.add("שם הרשימה, כל"
                        + " השירים והקישור");
            } else {
                parts.add("שם הרשימה, 15 שירים"
                        + " ראשונים, עוד "
                        + (total - 15)
                        + " שירים והקישור");
            }
            if (guest) {
                parts.add("באורח שיתוף עובד");
            }
        } else if (kind == PLIST_DEDUPE) {
            if (dedupeRemoved > 0) {
                parts.add("הכפילויות שהוסרו"
                        + " יחזרו לרשימה");
                parts.add("הדיאלוג נשאר פתוח");
            } else {
                parts.add(dup + " כפילויות"
                        + " יוסרו, הראשונה מכל"
                        + " שיר נשארת");
                parts.add("הדיאלוג נשאר פתוח"
                        + " ואפשר להחזיר אותן"
                        + " מיד כאן");
            }
        } else {
            parts.add("הדיאלוג ייסגר וייפתח"
                    + " אישור מחיקה");
            parts.add("השירים עצמם לא יימחקו");
            parts.add("בלי אישור שום דבר"
                    + " לא נמחק");
        }
        return String.join(" · ", parts);
    }

    /** UI60.7: הוספה לרשימת השמעה נגישה באמת —
     *  עד עכשיו זו הייתה רשימת setItems עיוורת
     *  („＋ רשימה חדשה“ ושמות בלבד, בלי כמה שירים
     *  בכל רשימה ובלי יעד כן לפני הקשה, ובאורח
     *  הדיאלוג בכלל לא נפתח). כאן מצב/יעד/סיבה
     *  טהורים לדיאלוג דק אחד כמו תפריט הרשימה
     *  של UI60.6: באילו רשימות השיר כבר נמצא
     *  מתוך כמה קיימות, רשימה חדשה עם הוספת
     *  השיר מיד, וכל רשימה קיימת עם ספירתה
     *  ומה ההקשה תעשה. הוספה בלבד, כמו קודם:
     *  רשימה שהשיר כבר בה היא לא־זמינה עם סיבה,
     *  לא הסרה מוסווית. הדיאלוג נשאר פתוח אחרי
     *  הוספה ומתעדכן חי, ואפשר להוסיף לעוד
     *  רשימה. באורח קריאת המצב עובדת וכתיבה
     *  חסומה עם סיבה, כמו ש־Store באמת; שיר
     *  שלא נשמר ברשימות נאמר כן. כשר ורגיל
     *  אותו דיאלוג נקי; בלי רומנטי. */
    static final int ADDPL_NEW = 0;
    static final int ADDPL_LIST = 1;
    /** חלק רשימות מבוקר אחד: בכמה רשימות
     *  השיר נמצא מתוך כמה קיימות, או כן
     *  כשאין רשימות בכלל. */
    static String addPlListsPart(int inCount,
            int totalLists) {
        int in = Math.max(0, inCount);
        int total = Math.max(0, totalLists);
        if (total <= 0) return "עוד אין רשימות";
        if (in <= 0) {
            return total == 1
                    ? "רשימה אחת לבחירה"
                            + " · השיר עוד לא בה"
                    : total + " רשימות לבחירה"
                            + " · השיר עוד לא"
                            + " באף אחת";
        }
        if (in >= total) {
            return total == 1
                    ? "השיר ברשימה היחידה ✓"
                    : "השיר בכל " + total
                            + " הרשימות ✓";
        }
        return "השיר ב־" + in + " מתוך "
                + total + " רשימות";
    }
    /** מצב כן בראש הדיאלוג: רשימות עם השיר
     *  מתוך הקיימות, שיר שלא נשמר ואורח. */
    static String addPlStateText(int inCount,
            int totalLists, boolean guest,
            boolean savable) {
        java.util.List<String> parts =
                new ArrayList<>();
        parts.add(addPlListsPart(inCount,
                totalLists));
        if (!savable) {
            parts.add("השיר הזה לא נשמר"
                    + " במועדפים וברשימות");
        }
        if (guest) {
            parts.add("באורח רשימות"
                    + " לא נשמרות");
            parts.add("קריאת המצב עובדת"
                    + " גם באורח");
        }
        return String.join(" · ", parts);
    }
    /** דרך עם המצב האמיתי על הכותרת עצמה:
     *  רשימה ראשונה או חדשה, והשיר בפנים
     *  או הוספה, עם ספירת הרשימה. */
    static String addPlOptionLabel(int kind,
            boolean inList, int listCount,
            int totalLists) {
        if (kind == ADDPL_NEW) {
            return totalLists <= 0
                    ? "＋ רשימה חדשה — הרשימה"
                            + " הראשונה, השיר"
                            + " יתווסף אליה"
                    : "＋ רשימה חדשה — יצירה"
                            + " והוספת השיר מיד";
        }
        return (inList
                ? "▤ רשימה — השיר בפנים ✓"
                : "▤ רשימה — הוספת השיר")
                + " · " + favRateListCountPart(
                        listCount);
    }
    /** כפתור הפעולה עצמו, עם ✓/ספירה אמיתיים;
     *  שם רשימה הוא שם משתמש כפי שהוא. */
    static String addPlButtonLabel(int kind,
            String listName, int listCount,
            boolean inList) {
        if (kind == ADDPL_NEW) {
            return "＋ רשימה חדשה"
                    + " · השיר יתווסף אליה";
        }
        String name = listName == null ? ""
                : listName.trim();
        return (inList ? "✓ " : "＋ ")
                + "״" + name + "״ · "
                + favRateListCountPart(listCount)
                + " · " + (inList
                        ? "כבר בפנים"
                        : "הקשה מוסיפה");
    }
    /** סיבה כנה לפני הקשה, כפי שהקוד באמת:
     *  כתיבה באורח לא נשמרת ב־Store, שיר
     *  שלא נשמר לא נכנס לרשימות, ורשימה
     *  שהשיר כבר בה היא לא פעולת הוספה. */
    static String addPlOptionUnavailable(int kind,
            boolean inList, boolean guest,
            boolean savable) {
        if (guest) {
            return "במצב אורח רשימות"
                    + " לא נשמרות";
        }
        if (!savable) {
            return "השיר הזה לא נשמר"
                    + " במועדפים וברשימות";
        }
        if (kind == ADDPL_LIST && inList) {
            return "השיר כבר ברשימה הזו";
        }
        return "";
    }
    /** יעד כן לפני הקשה: שם חדש נפתח מעל
     *  הדיאלוג והשיר מתווסף מיד, הוספה
     *  לרשימה קיימת נשארת בדיאלוג עם
     *  הספירה שאחריה, ולא־זמין אומר למה
     *  ומה כן אפשר. */
    static String addPlOptionTarget(int kind,
            boolean inList, int listCount,
            int totalLists, boolean guest,
            boolean savable) {
        String why = addPlOptionUnavailable(kind,
                inList, guest, savable);
        if (!why.isEmpty()) {
            if (guest) {
                return why + " · קריאת המצב"
                        + " עובדת גם באורח";
            }
            if (!savable) return why;
            return why + " · אפשר לבחור"
                    + " רשימה אחרת או ליצור"
                    + " חדשה";
        }
        if (kind == ADDPL_NEW) {
            return (totalLists <= 0
                    ? "ייפתח שם לרשימה הראשונה"
                    : "ייפתח שם לרשימה חדשה")
                    + " · השיר יתווסף אליה מיד"
                    + " · הדיאלוג הזה נשאר"
                    + " פתוח מתחת";
        }
        return "השיר יתווסף לרשימה הזו"
                + " · אחרי ההוספה: "
                + favRateListCountPart(
                        Math.max(0, listCount) + 1)
                + " · הדיאלוג נשאר פתוח"
                + " ואפשר להוסיף לעוד רשימה";
    }
    /** יעד מקטע הרשימות הקיימות: כמה יש,
     *  האם השיר כבר בכולן, ומה הקשה עושה;
     *  בלי רשימות הרשימה החדשה למעלה היא
     *  הדרך, ובאורח גם היא לא נשמרת. */
    static String addPlListsSectionTarget(
            int inCount, int totalLists,
            boolean guest, boolean savable) {
        if (!savable) {
            return "השיר הזה לא נשמר"
                    + " במועדפים וברשימות";
        }
        String base;
        if (totalLists <= 0) {
            base = "עוד אין רשימות קיימות"
                    + " · אפשר ליצור אחת למעלה";
        } else if (inCount >= totalLists) {
            base = "השיר כבר בכל הרשימות"
                    + " · אפשר ליצור רשימה"
                    + " חדשה למעלה";
        } else {
            base = addPlListsPart(inCount,
                    totalLists)
                    + " · הקשה על רשימה"
                    + " מוסיפה את השיר אליה";
        }
        return guest
                ? base + " · במצב אורח רשימות"
                        + " לא נשמרות"
                : base;
    }

    /** UI60.8: שמורים וקובץ מקומי סוף־סוף
     *  דיאלוג אחד חי וכן — עד עכשיו ⋮ בשורת
     *  שמור ובשורת קובץ מקומי היה עיוור
     *  והתפריט רשימת setItems של פתח/הסר או
     *  נגן/מחק בלי מצב חי (כמה שורות תעתיק,
     *  גודל, מתנגן עכשיו), בלי יעד כן לפני
     *  הקשה, הסרת שמירה בלי ביטול, ומחיקת
     *  קובץ בלי לומר שאי אפשר לבטל. כאן
     *  מצב/יעד/סיבה טהורים לדיאלוג דק אחד:
     *  פתיחת שמור אומרת שתעתיק בלי אינטרנט
     *  והניגון דורש אינטרנט, קובץ מקומי
     *  מתנגן בלי רשת וגם במסך כבוי, הסרה
     *  עם ביטול מיד, מחיקה רק אחרי אישור
     *  ובלי ביטול. באורח קריאה/פתיחה/ניגון
     *  עובדים וכתיבה/מחיקה חסומות עם סיבה.
     *  כשר ורגיל אותו דיאלוג נקי; בלי רומנטי. */
    static final int SAVEDLOCAL_SAVED = 0;
    static final int SAVEDLOCAL_LOCAL = 1;
    static final int SAVEDLOCAL_OPEN = 0;
    static final int SAVEDLOCAL_REMOVE = 1;
    static String savedLocalStateText(int kind,
            int lineCount, boolean exists,
            boolean playing, boolean guest) {
        java.util.List<String> parts =
                new ArrayList<>();
        if (kind == SAVEDLOCAL_LOCAL) {
            parts.add(exists
                    ? "קובץ שמע במכשיר"
                    : "הקובץ כבר לא במכשיר");
            if (exists) {
                parts.add(playing
                        ? "מתנגן עכשיו"
                        : "לא מתנגן עכשיו");
            }
            if (guest) {
                parts.add("באורח אי אפשר"
                        + " למחוק קבצים");
                parts.add("קריאת המצב עובדת"
                        + " גם באורח");
            }
        } else {
            parts.add(exists
                    ? "שמור באפליקציה ✓"
                    : "כבר לא שמור באפליקציה");
            parts.add(lineCount > 0
                    ? lineCount
                            + " שורות תעתיק אופליין"
                    : "בלי מילים שמורות עדיין");
            if (guest) {
                parts.add("באורח שמירות"
                        + " לא נשמרות");
                parts.add("קריאת המצב עובדת"
                        + " גם באורח");
            }
        }
        return String.join(" · ", parts);
    }
    static String savedLocalOptionLabel(int kind,
            int action, boolean exists,
            boolean playing) {
        if (kind == SAVEDLOCAL_LOCAL) {
            if (action == SAVEDLOCAL_OPEN) {
                return playing
                        ? "▶ נגן קובץ — מתנגן"
                                + " עכשיו, הקשה"
                                + " מתחילה מההתחלה"
                        : "▶ נגן קובץ — בלי רשת"
                                + " וגם במסך כבוי";
            }
            return exists
                    ? "✕ מחק קובץ — יימחק"
                            + " מהמכשיר"
                    : "✕ מחק קובץ — כבר נמחק";
        }
        if (action == SAVEDLOCAL_OPEN) {
            return "▶ פתח שיר שמור — תעתיק"
                    + " בלי אינטרנט, ניגון"
                    + " דורש אינטרנט";
        }
        return exists
                ? "✕ הסר שמירה — השיר ייצא"
                        + " מהשמורים"
                : "✕ הסר שמירה — כבר הוסר";
    }
    static String savedLocalButtonLabel(int kind,
            int action, boolean exists,
            boolean playing) {
        if (kind == SAVEDLOCAL_LOCAL) {
            return action == SAVEDLOCAL_OPEN
                    ? (playing
                            ? "▶ נגן מההתחלה"
                            : "▶ נגן קובץ")
                    : "✕ מחק קובץ";
        }
        return action == SAVEDLOCAL_OPEN
                ? "▶ פתח שיר שמור"
                : "✕ הסר שמירה";
    }
    static String savedLocalUnavailable(int kind,
            int action, boolean exists,
            boolean guest) {
        if (action == SAVEDLOCAL_REMOVE
                && guest) {
            return kind == SAVEDLOCAL_LOCAL
                    ? "במצב אורח אי אפשר"
                            + " למחוק קבצים"
                    : "במצב אורח שמירות"
                            + " לא נשמרות";
        }
        if (!exists
                && (kind == SAVEDLOCAL_LOCAL
                        || action
                                == SAVEDLOCAL_REMOVE)) {
            return kind == SAVEDLOCAL_LOCAL
                    ? "הקובץ כבר לא במכשיר"
                    : "השיר כבר לא שמור"
                            + " באפליקציה";
        }
        return "";
    }
    static String savedLocalOptionTarget(int kind,
            int action, boolean exists,
            boolean playing, boolean guest) {
        String why = savedLocalUnavailable(kind,
                action, exists, guest);
        if (!why.isEmpty()) {
            if (guest
                    && action
                            == SAVEDLOCAL_REMOVE) {
                return why + " · פתיחה וניגון"
                        + " עובדים גם באורח";
            }
            return why;
        }
        if (kind == SAVEDLOCAL_LOCAL) {
            return action == SAVEDLOCAL_OPEN
                    ? "הדיאלוג ייסגר והקובץ"
                            + " יתנגן מיד"
                            + " · בלי רשת וגם"
                            + " במסך כבוי"
                    : "ייפתח אישור מחיקה מעל"
                            + " הדיאלוג"
                            + " · הקובץ יימחק"
                            + " מהמכשיר רק אחרי"
                            + " אישור"
                            + " · אי אפשר לבטל"
                            + " מחיקה";
        }
        return action == SAVEDLOCAL_OPEN
                ? "הדיאלוג ייסגר והשיר"
                        + " ייפתח בנגן"
                        + " · מילים ותעתיק בלי"
                        + " אינטרנט"
                        + " · הניגון עצמו דורש"
                        + " אינטרנט"
                : "השמירה תוסר מיד"
                        + " · אפשר לבטל מיד"
                        + " אחר כך"
                        + " · הדיאלוג נשאר פתוח"
                        + " ומתעדכן";
    }

    /** UI60.9: בחירת יעד מיזוג רשימת השמעה
     *  סוף־סוף דיאלוג אחד חי וכן — עד עכשיו זו
     *  הייתה רשימת setItems עיוורת של שמות בלבד,
     *  בלי כמה שירים בכל יעד, בלי כמה באמת
     *  יתווספו בלי כפילויות שכבר ביעד, ובלי
     *  ביטול. כאן מצב/יעד/סיבה טהורים לדיאלוג
     *  דק אחד כמו הוספה לרשימה של UI60.7: מקור
     *  וכמה שירים בו וכמה יעדים, כל יעד עם
     *  ספירתו וכמה יתווספו באמת והספירה שאחרי,
     *  יעד ריק ויעד שכבר מכיל הכול מסומנים כן,
     *  מיזוג נשאר בדיאלוג וניתן לביטול מיד כאן
     *  (היעד חוזר למצב שלפני), והמקור נשאר כמו
     *  שהוא. באורח קריאת המצב עובדת ומיזוג
     *  חסום עם סיבה, כמו ש־Store באמת. שם
     *  רשימה הוא שם משתמש כפי שהוא, אצל הקורא.
     *  כשר ורגיל אותו דיאלוג נקי; בלי רומנטי. */
    /** מצב כן בראש הדיאלוג: שם המקור כפי
     *  שהוא, כמה שירים בו, כמה יעדים ואורח. */
    static String mergePlStateText(String sourceName,
            int sourceCount, int targetCount,
            boolean guest, boolean sourceExists) {
        java.util.List<String> parts =
                new ArrayList<>();
        parts.add("מזג את ״"
                + (sourceName == null
                        ? "" : sourceName) + "״");
        if (!sourceExists) {
            parts.add("רשימת המקור כבר לא קיימת");
        } else if (sourceCount <= 0) {
            parts.add("רשימת המקור ריקה");
        } else if (sourceCount == 1) {
            parts.add("שיר אחד במקור");
        } else {
            parts.add(sourceCount + " שירים במקור");
        }
        if (targetCount <= 0) {
            parts.add("אין רשימת יעד");
        } else if (targetCount == 1) {
            parts.add("רשימת יעד אחת לבחירה");
        } else {
            parts.add(targetCount
                    + " רשימות יעד לבחירה");
        }
        if (guest) {
            parts.add("באורח מיזוג לא נשמר");
            parts.add("קריאת המצב עובדת גם באורח");
        }
        return String.join(" · ", parts);
    }
    /** כמה באמת יתווספו, יחיד/רבים/אפס כפי
     *  שהעברית באמת. */
    static String mergePlAddPart(int willAdd) {
        int n = Math.max(0, willAdd);
        if (n <= 0) return "לא יתווסף שיר";
        if (n == 1) return "יתווסף שיר אחד";
        return "יתווספו " + n + " שירים";
    }
    /** כמה נוספו במיזוג שכבר נעשה כאן. */
    static String mergePlAddedPart(int added) {
        int n = Math.max(0, added);
        if (n <= 0) return "לא נוסף שיר";
        if (n == 1) return "נוסף שיר אחד";
        return "נוספו " + n + " שירים";
    }
    /** כמה משירי המקור כבר ביעד ולא יוכפלו. */
    static String mergePlAlreadyPart(int already) {
        int n = Math.max(0, already);
        if (n <= 0) {
            return "אף שיר מהמקור עוד לא ביעד";
        }
        if (n == 1) {
            return "שיר אחד מהמקור כבר ביעד";
        }
        return n + " שירים מהמקור כבר ביעד";
    }
    /** כותרת יעד עם המצב האמיתי עליה עצמה:
     *  ספירת היעד, כמה יתווספו, יעד ריק, יעד
     *  שכבר מכיל הכול, או מיזוג שנעשה כאן
     *  והקשה מבטלת אותו. */
    static String mergePlOptionLabel(int sourceCount,
            int targetCount, int willAdd,
            boolean mergedHere, int mergedAdded) {
        if (mergedHere) {
            return "✓ מוזג לכאן — "
                    + mergePlAddedPart(mergedAdded)
                    + " · הקשה מבטלת את המיזוג";
        }
        if (sourceCount <= 0) {
            return "▤ רשימת יעד — המקור ריק";
        }
        if (targetCount <= 0) {
            return "▤ רשימת יעד ריקה — "
                    + mergePlAddPart(willAdd);
        }
        if (willAdd <= 0) {
            return "▤ רשימת יעד — כל שירי"
                    + " המקור כבר ביעד ✓";
        }
        return "▤ רשימת יעד — "
                + favRateListCountPart(targetCount)
                + " · " + mergePlAddPart(willAdd);
    }
    /** סיומת כפתור היעד אחרי שם הרשימה, עם
     *  ספירה וכמה יתווספו באמת; שם הרשימה
     *  עצמו שם משתמש כפי שהוא, אצל הקורא. */
    static String mergePlButtonSuffix(int sourceCount,
            int targetCount, int willAdd,
            boolean mergedHere, int mergedAdded) {
        if (mergedHere) {
            return mergePlAddedPart(mergedAdded)
                    + " · הקשה מבטלת";
        }
        if (targetCount <= 0) {
            return "יעד ריק · "
                    + mergePlAddPart(willAdd);
        }
        String count =
                favRateListCountPart(targetCount);
        if (sourceCount <= 0) {
            return count + " · המקור ריק";
        }
        if (willAdd <= 0) {
            return count + " · כבר הכול ביעד ✓";
        }
        return count + " · "
                + mergePlAddPart(willAdd);
    }
    /** סיבה כנה לפני הקשה, כפי שהקוד באמת:
     *  מיזוג באורח לא נשמר ב־Store, מקור שנמחק
     *  או ריק אין מה למזג ממנו, ויעד שכבר מכיל
     *  את כל המקור לא יקבל שיר חדש. ביטול של
     *  מיזוג שנעשה כאן זמין תמיד, חוץ מאורח. */
    static String mergePlUnavailable(int sourceCount,
            int willAdd, boolean guest,
            boolean sourceExists, boolean mergedHere) {
        if (guest) {
            return "במצב אורח מיזוג לא נשמר";
        }
        if (!sourceExists) {
            return "רשימת המקור כבר לא קיימת";
        }
        if (mergedHere) return "";
        if (sourceCount <= 0) {
            return "רשימת המקור ריקה, אין מה למזג";
        }
        if (willAdd <= 0) {
            return "כל שירי המקור כבר ביעד";
        }
        return "";
    }
    /** יעד כן לפני הקשה: כמה יתווספו באמת,
     *  כמה כבר ביעד ולא יוכפלו, הספירה שאחרי
     *  המיזוג, המקור נשאר, והדיאלוג נשאר פתוח
     *  עם ביטול מיד כאן. במיזוג שנעשה כאן:
     *  הקשה מחזירה את היעד למצב שלפני. */
    static String mergePlOptionTarget(int sourceCount,
            int targetCount, int willAdd, int already,
            int afterCount, boolean guest,
            boolean sourceExists, boolean mergedHere,
            int mergedAdded, int beforeCount) {
        String why = mergePlUnavailable(sourceCount,
                willAdd, guest, sourceExists,
                mergedHere);
        if (!why.isEmpty()) {
            if (guest) {
                return why + " · קריאת המצב"
                        + " עובדת גם באורח";
            }
            if (sourceExists && sourceCount > 0
                    && willAdd <= 0) {
                return why
                        + " · אפשר לבחור יעד אחר";
            }
            return why;
        }
        java.util.List<String> parts =
                new ArrayList<>();
        if (mergedHere) {
            parts.add("הקשה מבטלת את המיזוג");
            parts.add("היעד יחזור למצב שלפני"
                    + " המיזוג: "
                    + favRateListCountPart(
                            beforeCount));
            if (willAdd > 0) {
                parts.add("יש שירים חדשים במקור"
                        + " מאז המיזוג");
                parts.add("אחרי הביטול אפשר"
                        + " למזג שוב");
            }
            parts.add("הדיאלוג נשאר פתוח");
            return String.join(" · ", parts);
        }
        parts.add(willAdd == 1
                ? "יתווסף שיר אחד ליעד"
                : "יתווספו " + Math.max(0, willAdd)
                        + " שירים ליעד");
        if (targetCount <= 0) {
            parts.add("היעד ריק עכשיו");
        } else if (already > 0) {
            parts.add(mergePlAlreadyPart(already)
                    + " ולא יוכפלו");
        } else {
            parts.add(mergePlAlreadyPart(0));
        }
        parts.add("אחרי המיזוג: "
                + favRateListCountPart(afterCount));
        parts.add("הרשימה הזו נשארת כמו שהיא");
        parts.add("הדיאלוג נשאר פתוח ואפשר"
                + " לבטל מיד כאן");
        return String.join(" · ", parts);
    }
    /** יעד מקטע היעדים: כמה יעדים יש ומה
     *  הקשה עושה, או כן כשאין יעד/המקור נמחק
     *  או ריק, ובאורח מיזוג לא נשמר. */
    static String mergePlSectionTarget(int sourceCount,
            int targetCount, boolean guest,
            boolean sourceExists) {
        String base;
        if (!sourceExists) {
            base = "רשימת המקור כבר לא קיימת"
                    + " · אפשר לסגור את הדיאלוג";
        } else if (targetCount <= 0) {
            base = "אין רשימה אחרת למזג לתוכה";
        } else if (sourceCount <= 0) {
            base = "רשימת המקור ריקה, אין מה למזג";
        } else {
            base = (targetCount == 1
                    ? "רשימת יעד אחת"
                    : targetCount + " רשימות יעד")
                    + " · הקשה על יעד ממזגת אליו"
                    + " בלי כפילויות";
        }
        return guest
                ? base + " · במצב אורח מיזוג"
                        + " לא נשמר"
                : base;
    }

    /** UI61.0: מיון תוצאות חיפוש ומיון ספרייה
     *  סוף־סוף דיאלוג אחד דק חי וכן — עד עכשיו
     *  מיון התוצאות היה setSingleChoiceItems עיוור
     *  ומיון הספרייה setItems עיוור, בלי כמה
     *  תוצאות/שירים יש, בלי מי הראשון אחרי כל
     *  מיון, ובלי ביטול. כאן מצב/תצוגה/יעד/סיבה
     *  טהורים לדיאלוג אחד כמו UI60.7–60.9: ספירה
     *  ומיון נוכחי וקודם, הראשון עכשיו בלי חיתוך,
     *  כל אפשרות עם ✓ לנוכחי ויעד כן לפני הקשה
     *  (מי יהיה ראשון, או שהסדר לא משתנה — גם
     *  כשמסנן הגרסה הקצרה קובע את הסדר עכשיו
     *  והבחירה תחול כשהמסנן ישתנה), רשימה ריקה
     *  או שיר אחד לא־זמינים עם סיבה, והקשה
     *  נשארת בדיאלוג עם חזרה למיון הקודם כאן.
     *  בספרייה ברשימות בלי רשימה פתוחה המיון
     *  מסדר שירים בתוך כל רשימה, ונאמר כן שאין
     *  ראשון אחד להראות. שם מיון ושם שיר הם
     *  מצייני מקום אצל הקורא, לא מתורגמים מתוך
     *  שם. כשר ורגיל אותו דיאלוג נקי; בלי
     *  רומנטי. */
    static final int SORTDLG_SEARCH = 0;
    static final int SORTDLG_LIBRARY = 1;
    /** רשימה אחת קונקרטית עם ראשון אמיתי. */
    static final int SORTDLG_CTX_LIST = 0;
    /** לשונית רשימות בלי רשימה פתוחה: המיון
     *  מסדר בתוך כל רשימה, אין ראשון אחד. */
    static final int SORTDLG_CTX_PLAYLISTS = 1;
    static int sortDlgOptionCount(int kind) {
        return kind == SORTDLG_LIBRARY ? 5 : 4;
    }
    /** שם אפשרות כפי שהוא על כפתור ↕ עצמו,
     *  כדי שה־✓ בדיאלוג יתאים לתיאור הכפתור. */
    static String sortDlgOptionName(int kind, int idx) {
        String[] names = kind == SORTDLG_LIBRARY
                ? new String[]{"מקורי", "שם", "קצר",
                        "ארוך", "ערוץ"}
                : new String[]{"רלוונטיות", "קצר קודם",
                        "ארוך קודם", "שם"};
        int i = Math.max(0, Math.min(names.length - 1, idx));
        return names[i];
    }
    /** כמה באמת ממיינים עכשיו, יחיד/רבים/אפס
     *  כפי שהעברית באמת. ברשימות הספירה היא
     *  רשימות, לא שירים. */
    static String sortDlgCountPart(int kind, int count,
            int ctx) {
        int n = Math.max(0, count);
        if (ctx == SORTDLG_CTX_PLAYLISTS) {
            if (n <= 0) return "אין רשימות השמעה כרגע";
            if (n == 1) return "רשימת השמעה אחת";
            return n + " רשימות השמעה";
        }
        if (kind == SORTDLG_SEARCH) {
            if (n <= 0) return "אין תוצאות כרגע";
            if (n == 1) return "תוצאה אחת";
            return n + " תוצאות";
        }
        if (n <= 0) return "אין שירים כרגע";
        if (n == 1) return "שיר אחד";
        return n + " שירים";
    }
    /** מצב כן בראש הדיאלוג: ספירה, מיון נוכחי,
     *  מיון קודם כשיש חזרה, מסנן קצרה שקובע
     *  סדר, ושירי ספרייה שנשארים למעלה בחיפוש.
     *  שמות המיון מצייני מקום אצל הקורא. */
    static String sortDlgStateText(int kind, int count,
            String currentName, String previousName,
            int ctx, boolean fixedOrder,
            boolean localAbove) {
        java.util.List<String> parts =
                new ArrayList<>();
        parts.add(sortDlgCountPart(kind, count, ctx));
        if (ctx == SORTDLG_CTX_PLAYLISTS) {
            parts.add("המיון מסדר שירים בתוך"
                    + " כל רשימה");
        }
        parts.add("מיון נוכחי: "
                + (currentName == null
                        ? "" : currentName));
        if (previousName != null
                && !previousName.isEmpty()) {
            parts.add("המיון הקודם: " + previousName);
            parts.add("אפשר לחזור למיון הקודם כאן");
        }
        if (fixedOrder) {
            parts.add("מסנן הגרסה הקצרה קובע"
                    + " את הסדר עכשיו");
        }
        if (localAbove) {
            parts.add("מהספרייה שלך נשאר למעלה"
                    + " בלי מיון");
        }
        if (!sortDlgUnavailable(kind, count, ctx)
                .isEmpty()) {
            parts.add("אין מה למיין");
        }
        return String.join(" · ", parts);
    }
    /** תצוגה חיה: הראשון עכשיו בלי חיתוך, או
     *  כן כשאין רשימה אחת/אין שירים. שם השיר
     *  מציין מקום אצל הקורא. */
    static String sortDlgPreviewText(int kind, int count,
            int ctx, String firstTitle,
            boolean localAbove) {
        if (ctx == SORTDLG_CTX_PLAYLISTS) {
            return "המיון מסדר שירים בתוך כל רשימה"
                    + " · פתח רשימה כדי לראות"
                    + " את הראשון";
        }
        String base = sortDlgCountPart(kind, count, ctx);
        if (count <= 0 || firstTitle == null
                || firstTitle.isEmpty()) {
            return base;
        }
        return base + (localAbove
                ? " · ראשון בתוצאות: "
                : " · ראשון עכשיו: ") + firstTitle;
    }
    /** סיבה כנה לפני הקשה: רשימה ריקה או שיר
     *  אחד אין מה למיין בהם. ברשימות רק אפס
     *  רשימות חוסם — בתוך רשימה אחת יכול
     *  להיות הרבה למיין. */
    static String sortDlgUnavailable(int kind, int count,
            int ctx) {
        if (ctx == SORTDLG_CTX_PLAYLISTS) {
            return count <= 0
                    ? "אין רשימות השמעה, אין מה למיין"
                    : "";
        }
        if (count <= 0) {
            return kind == SORTDLG_SEARCH
                    ? "אין תוצאות, אין מה למיין"
                    : "אין שירים, אין מה למיין";
        }
        if (count == 1) {
            return kind == SORTDLG_SEARCH
                    ? "תוצאה אחת, אין מה למיין"
                    : "שיר אחד, אין מה למיין";
        }
        return "";
    }
    /** כותרת אפשרות עם המצב האמיתי עליה עצמה:
     *  ✓ לנוכחי, סדר שלא ישתנה, או לא־זמין.
     *  שם המיון מציין מקום אצל הקורא. */
    static String sortDlgOptionLabel(int kind, int idx,
            int current, int count, int ctx,
            boolean sameOrder, String name) {
        String base = (idx == current ? "✓ " : "↕ ")
                + (name == null ? "" : name);
        if (!sortDlgUnavailable(kind, count, ctx)
                .isEmpty()) {
            return base + " — לא זמין כרגע";
        }
        if (idx == current) {
            return base + " — המיון הנוכחי";
        }
        if (ctx != SORTDLG_CTX_PLAYLISTS && sameOrder) {
            return base + " — הסדר לא ישתנה";
        }
        return base;
    }
    /** סיומת כפתור האפשרות אחרי שם המיון:
     *  נוכחי, אין מה למיין, סדר שלא משתנה,
     *  או הראשון שמשתנה/נשאר. */
    static String sortDlgButtonSuffix(int kind, int idx,
            int current, int count, int ctx,
            boolean sameOrder, boolean sameFirst) {
        if (!sortDlgUnavailable(kind, count, ctx)
                .isEmpty()) {
            return "אין מה למיין";
        }
        if (idx == current) return "המיון הנוכחי ✓";
        if (ctx == SORTDLG_CTX_PLAYLISTS) {
            return "בתוך כל רשימה";
        }
        if (sameOrder) return "הסדר לא ישתנה";
        return sameFirst
                ? "הראשון נשאר, הסדר משתנה"
                : "הראשון ישתנה";
    }
    /** יעד כן לפני הקשה: מי יהיה ראשון, או
     *  שהסדר לא משתנה ולמה, והדיאלוג נשאר
     *  פתוח עם חזרה למיון הקודם כאן. שם השיר
     *  הראשון מציין מקום אצל הקורא. */
    static String sortDlgOptionTarget(int kind, int idx,
            int current, int count, int ctx,
            boolean fixedOrder, boolean sameOrder,
            boolean sameFirst, String firstTitle,
            boolean localAbove) {
        String why = sortDlgUnavailable(kind, count, ctx);
        if (!why.isEmpty()) {
            return why + " · אפשר לסגור את הדיאלוג";
        }
        String first = firstTitle == null
                ? "" : firstTitle;
        java.util.List<String> parts =
                new ArrayList<>();
        if (idx == current) {
            parts.add("זה המיון הנוכחי ✓");
            if (fixedOrder) {
                parts.add("מסנן הגרסה הקצרה קובע"
                        + " את הסדר עכשיו");
            }
            if (ctx == SORTDLG_CTX_PLAYLISTS) {
                parts.add("המיון מסדר שירים בתוך"
                        + " כל רשימה");
            } else if (!first.isEmpty()) {
                parts.add((localAbove
                        ? "ראשון בתוצאות עכשיו: "
                        : "ראשון עכשיו: ") + first);
            }
            parts.add("הקשה עליו לא משנה את הסדר");
            return String.join(" · ", parts);
        }
        if (ctx == SORTDLG_CTX_PLAYLISTS) {
            parts.add("המיון מסדר שירים בתוך"
                    + " כל רשימה");
            parts.add("הסדר ייראה בפתיחת רשימה");
        } else if (fixedOrder) {
            parts.add("מסנן הגרסה הקצרה קובע"
                    + " את הסדר עכשיו");
            parts.add("הסדר לא ישתנה עכשיו");
            parts.add("הבחירה תחול כשהמסנן ישתנה");
            if (!first.isEmpty()) {
                parts.add((localAbove
                        ? "ראשון בתוצאות יישאר: "
                        : "ראשון יישאר: ") + first);
            }
        } else if (sameOrder) {
            parts.add("הסדר לא ישתנה");
            if (!first.isEmpty()) {
                parts.add((localAbove
                        ? "ראשון בתוצאות יישאר: "
                        : "ראשון יישאר: ") + first);
            }
            parts.add("הבחירה תישמר");
        } else {
            if (!first.isEmpty()) {
                parts.add((localAbove
                        ? "ראשון בתוצאות יהיה: "
                        : "ראשון יהיה: ") + first);
            }
            parts.add(sameFirst
                    ? "הראשון לא משתנה, שאר הסדר"
                            + " משתנה"
                    : "הסדר ישתנה מיד");
        }
        parts.add("הדיאלוג נשאר פתוח ואפשר לחזור"
                + " למיון הקודם כאן");
        return String.join(" · ", parts);
    }
    /** יעד מקטע האפשרויות: מה הקשה עושה, או
     *  כן כשאין מה למיין/המסנן קובע סדר. */
    static String sortDlgSectionTarget(int kind, int count,
            int ctx, boolean fixedOrder) {
        String why = sortDlgUnavailable(kind, count, ctx);
        if (!why.isEmpty()) return why;
        if (fixedOrder) {
            return "מסנן הגרסה הקצרה קובע את הסדר"
                    + " עכשיו · הבחירה תחול כשהמסנן"
                    + " ישתנה · הדיאלוג נשאר פתוח";
        }
        if (ctx == SORTDLG_CTX_PLAYLISTS) {
            return "המיון מסדר שירים בתוך כל רשימה"
                    + " · הקשה על מיון מסדרת מיד"
                    + " · הדיאלוג נשאר פתוח";
        }
        return "הקשה על מיון מסדרת מיד"
                + " · הדיאלוג נשאר פתוח";
    }
    /** כותרת/כפתור חזרה למיון הקודם; שם המיון
     *  מציין מקום אצל הקורא. */
    static String sortDlgUndoLabel(String previousName) {
        return "↩ חזרה למיון הקודם: "
                + (previousName == null
                        ? "" : previousName);
    }
    /** יעד כן לחזרה: הסדר חוזר ומי יהיה ראשון,
     *  והדיאלוג נשאר פתוח. */
    static String sortDlgUndoTarget(int kind, int count,
            int ctx, String firstTitle) {
        java.util.List<String> parts =
                new ArrayList<>();
        parts.add("הסדר יחזור למיון הקודם");
        if (ctx == SORTDLG_CTX_PLAYLISTS) {
            parts.add("המיון מסדר שירים בתוך"
                    + " כל רשימה");
            parts.add("הסדר ייראה בפתיחת רשימה");
        } else if (firstTitle != null
                && !firstTitle.isEmpty()) {
            parts.add("ראשון יהיה: " + firstTitle);
        }
        parts.add("הדיאלוג נשאר פתוח");
        return String.join(" · ", parts);
    }
    /** הודעת שינוי כן: המיון עכשיו ומי ראשון,
     *  או שהסדר לא השתנה. שמות מצייני מקום
     *  אצל הקורא. */
    static String sortDlgChangedText(String name,
            String firstTitle, int count, int ctx,
            boolean sameOrder, boolean localAbove) {
        String base = "המיון עכשיו: "
                + (name == null ? "" : name);
        if (ctx == SORTDLG_CTX_PLAYLISTS) {
            return base + " · המיון מסדר שירים בתוך"
                    + " כל רשימה";
        }
        if (sameOrder) {
            return base + " · הסדר לא השתנה";
        }
        if (firstTitle != null && !firstTitle.isEmpty()
                && count > 0) {
            return base + (localAbove
                    ? " · ראשון בתוצאות: "
                    : " · ראשון: ") + firstTitle;
        }
        return base;
    }

    /** UI61.1: שורת בחירה בהגדרות עם יותר משתי
     *  אפשרויות סוף־סוף דיאלוג אחד דק חי וכן כמו
     *  מיון UI61.0 — עד עכשיו setItems עיוור בלי
     *  מצב חי, בלי יעד לפני הקשה ובלי חזרה לערך
     *  הקודם (ביטול רק סגר, הערך כבר הוחל). כאן
     *  מצב/תצוגה/יעד טהורים: הגדרה, ערך נוכחי
     *  וקודם כשיש חזרה, תצוגת "הגדרה: ערך" בלי
     *  חיתוך, כל אפשרות עם ✓ לנוכחי ויעד כן לפני
     *  הקשה (מה הערך עכשיו, מה יהיה, הדיאלוג
     *  נשאר פתוח עם חזרה כאן), והקשה על הנוכחי
     *  לא משנה כלום ונאמר כן. שם הגדרה ושם ערך
     *  הם מצייני מקום אצל הקורא, לא מתורגמים
     *  מתוך שם. כשר ורגיל אותו דיאלוג נקי; בלי
     *  רומנטי. */
    /** מצב כן בראש הדיאלוג: הגדרה, ערך נוכחי,
     *  וערך קודם עם חזרה כאן כשיש. שמות מצייני
     *  מקום אצל הקורא. */
    static String choiceDlgStateText(String label,
            String currentName, String previousName) {
        java.util.List<String> parts =
                new ArrayList<>();
        if (label != null && !label.isEmpty()) {
            parts.add(label);
        }
        parts.add("הערך הנוכחי: "
                + (currentName == null
                        ? "" : currentName));
        if (previousName != null
                && !previousName.isEmpty()) {
            parts.add("הערך הקודם: " + previousName);
            parts.add("אפשר לחזור לערך הקודם כאן");
        }
        return String.join(" · ", parts);
    }
    /** תצוגה חיה בלי חיתוך: "הגדרה: ערך נוכחי".
     *  שמות מצייני מקום אצל הקורא. */
    static String choiceDlgPreviewText(String label,
            String currentName) {
        String name = currentName == null
                ? "" : currentName;
        if (label == null || label.isEmpty()) {
            return name;
        }
        return label + ": " + name;
    }
    /** כמה אפשרויות באמת יש, יחיד/רבים כפי
     *  שהעברית באמת. */
    static String choiceDlgCountPart(int count) {
        int n = Math.max(0, count);
        if (n == 1) return "אפשרות אחת";
        return n + " אפשרויות";
    }
    /** יעד מקטע האפשרויות: כמה יש ומה הקשה
     *  עושה, והדיאלוג נשאר פתוח. */
    static String choiceDlgSectionTarget(int count) {
        return choiceDlgCountPart(count)
                + " · הקשה על אפשרות מחילה מיד"
                + " · הדיאלוג נשאר פתוח";
    }
    /** כותרת אפשרות עם המצב האמיתי עליה עצמה:
     *  ✓ לנוכחי. שם הערך מציין מקום אצל הקורא. */
    static String choiceDlgOptionLabel(int idx,
            int current, String name) {
        String base = (idx == current ? "✓ " : "")
                + (name == null ? "" : name);
        if (idx == current) {
            return base + " — הערך הנוכחי";
        }
        return base;
    }
    /** סיומת כפתור האפשרות אחרי שם הערך:
     *  נוכחי, או הקשה שמחילה מיד. */
    static String choiceDlgButtonSuffix(int idx,
            int current) {
        return idx == current
                ? "הערך הנוכחי ✓"
                : "הקשה מחילה מיד";
    }
    /** יעד כן לפני הקשה: מה הערך עכשיו, מה
     *  יהיה אחרי הקשה, והדיאלוג נשאר פתוח עם
     *  חזרה לערך הקודם כאן; על הנוכחי הקשה לא
     *  משנה כלום. שמות מצייני מקום אצל הקורא. */
    static String choiceDlgOptionTarget(int idx,
            int current, String name,
            String currentName) {
        java.util.List<String> parts =
                new ArrayList<>();
        if (idx == current) {
            parts.add("זה הערך הנוכחי ✓");
            parts.add("הקשה עליו לא משנה כלום");
            return String.join(" · ", parts);
        }
        if (currentName != null
                && !currentName.isEmpty()) {
            parts.add("עכשיו: " + currentName);
        }
        parts.add("הערך יהיה: "
                + (name == null ? "" : name));
        parts.add("הדיאלוג נשאר פתוח ואפשר לחזור"
                + " לערך הקודם כאן");
        return String.join(" · ", parts);
    }
    /** כותרת/כפתור חזרה לערך הקודם; שם הערך
     *  מציין מקום אצל הקורא. */
    static String choiceDlgUndoLabel(
            String previousName) {
        return "↩ חזרה לערך הקודם: "
                + (previousName == null
                        ? "" : previousName);
    }
    /** יעד כן לחזרה: מה הערך יהיה, והדיאלוג
     *  נשאר פתוח. שם הערך מציין מקום אצל הקורא. */
    static String choiceDlgUndoTarget(
            String previousName) {
        return "הערך יהיה: "
                + (previousName == null
                        ? "" : previousName)
                + " · הדיאלוג נשאר פתוח";
    }
    /** הודעת שינוי כנה: "הגדרה: ערך" כמו
     *  בתצוגה, או הערך עכשיו בלי הגדרה. שמות
     *  מצייני מקום אצל הקורא. */
    static String choiceDlgChangedText(String label,
            String name) {
        String value = name == null ? "" : name;
        if (label == null || label.isEmpty()) {
            return "הערך עכשיו: " + value;
        }
        return label + ": " + value;
    }

    /** UI61.3: תפריט שורה בלחיצה ארוכה בנגן
     *  סוף־סוף דיאלוג אחד דק חי וכן כמו מיון
     *  UI61.0 ובחירת הגדרות UI61.1 — עד עכשיו
     *  setItems עיוור: העתקה/לולאה רק בעמוד
     *  הראשון, מילים בעמודים בלי מצב, פריט
     *  מת פשוט נעלם, וכל הקשה סגרה את התפריט
     *  (לולאה/עמוד נפתחו מחדש מאפס). כאן
     *  מצב/תצוגה/יעד/סיבה טהורים: מספר שורה,
     *  מצב לולאה (כבויה/על שורה זו/על שורה
     *  אחרת), כמה מילים ערביות, עמוד מתוך
     *  כמה, והעתקה שכבר נעשתה; תצוגת השורה
     *  בלי חיתוך ובתרגול מוסתר ממוסכת גם כאן;
     *  כל פעולה ומילה עם יעד כן לפני הקשה
     *  (מה יועתק, לולאה תידלק/תכבה/תעבור,
     *  מילה תיפתח מעל), לא־זמין עם סיבה
     *  והקשה מסבירה בלי לסגור (אין מה להעתיק,
     *  אין מילים ערביות, תרגול מוסתר לא מגלה
     *  מילים, עמוד ראשון/אחרון). לולאה, העתקה
     *  ועמודי מילים נשארים בדיאלוג ומתעדכנים
     *  חיים בלי לאבד מצב. טקסט השורה והמילים
     *  מצייני מקום אצל הקורא, לא מתורגמים
     *  מתוך שיר. כשר ורגיל אותו דיאלוג נקי;
     *  בלי רומנטי. */
    static final int LINEDLG_LOOP_OFF = 0;
    static final int LINEDLG_LOOP_THIS = 1;
    static final int LINEDLG_LOOP_OTHER = 2;
    /** כמה מילים ערביות באמת יש בשורה, או כן
     *  כשאין/מוסתרות לתרגול. */
    static String lineDlgWordCountPart(int wordCount,
            boolean practiceHidden) {
        if (practiceHidden) {
            return "מילים מוסתרות לתרגול";
        }
        int n = Math.max(0, wordCount);
        if (n <= 0) return "אין מילים ערביות בשורה זו";
        if (n == 1) return "מילה ערבית אחת";
        return n + " מילים ערביות";
    }
    /** עמוד מילים נוכחי מתוך כמה, תמיד נאמר
     *  גם כשיש עמוד אחד בלבד. */
    static String lineDlgPagePart(int page, int pages) {
        int q = Math.max(1, pages);
        int p = Math.max(1, Math.min(q, page));
        return "עמוד " + p + " מתוך " + q;
    }
    /** מצב כן בראש הדיאלוג: מספר שורה, לולאה,
     *  מילים, עמוד, והעתקה שכבר נעשתה כאן. */
    static String lineDlgStateText(int lineNo,
            int loopState, int loopLineNo,
            int wordCount, boolean practiceHidden,
            int page, int pages, boolean copied) {
        java.util.List<String> parts =
                new ArrayList<>();
        parts.add("שורה " + Math.max(1, lineNo));
        if (loopState == LINEDLG_LOOP_THIS) {
            parts.add("לולאה פעילה על שורה זו");
        } else if (loopState == LINEDLG_LOOP_OTHER) {
            parts.add("לולאה פעילה על שורה "
                    + Math.max(1, loopLineNo));
        } else {
            parts.add("לולאה כבויה");
        }
        parts.add(lineDlgWordCountPart(wordCount,
                practiceHidden));
        parts.add(lineDlgPagePart(page, pages));
        if (copied) parts.add("השורה הועתקה ✓");
        return String.join(" · ", parts);
    }
    /** תצוגת השורה בלי חיתוך: תעתיק וערבית
     *  כפי שהם, בתרגול מוסתר ממוסכת, וכן כשאין
     *  טקסט. טקסט השיר לא מתורגם אצל הקורא. */
    static String lineDlgPreviewText(String he,
            String ar, boolean practiceHidden) {
        if (practiceHidden) {
            return "שורה מוסתרת לתרגול";
        }
        String h = he == null ? "" : he.trim();
        String a = ar == null ? "" : ar.trim();
        if (h.isEmpty() && a.isEmpty()) {
            return "אין טקסט בשורה זו";
        }
        if (a.isEmpty() || a.equals(h)) return h;
        if (h.isEmpty()) return a;
        return h + " · " + a;
    }
    /** סיבה כנה לפני הקשה על העתקה: תרגול
     *  מוסתר לא מגלה, אין תעתיק והערבית לא
     *  מוצגת, או אין מה להעתיק בכלל. ריק =
     *  אפשר להעתיק. */
    static String lineDlgCopyUnavailable(
            boolean practiceHidden, boolean hasHe,
            boolean hasAr, boolean arabicLayer) {
        if (practiceHidden) {
            return "בתרגול מוסתר לא מעתיקים"
                    + " ולא מגלים את השורה";
        }
        if (hasHe || (hasAr && arabicLayer)) return "";
        if (hasAr) {
            return "אין תעתיק להעתיק"
                    + " והערבית לא מוצגת";
        }
        return "אין מה להעתיק בשורה זו";
    }
    /** כותרת העתקה עם המצב האמיתי עליה:
     *  הועתקה, לא־זמין, או רגילה. */
    static String lineDlgCopyLabel(boolean canCopy,
            boolean copied) {
        if (!canCopy) {
            return "⧉ העתק שורה — לא זמין כרגע";
        }
        return copied
                ? "✓ השורה הועתקה" : "⧉ העתק שורה";
    }
    /** סיומת כפתור ההעתקה אחרי הכותרת. */
    static String lineDlgCopyButtonSuffix(
            boolean canCopy, boolean copied) {
        if (!canCopy) return "לא זמין כרגע";
        return copied ? "הועתקה ✓" : "הקשה מעתיקה";
    }
    /** יעד כן לפני הקשה על העתקה: מה בדיוק
     *  יועתק (מציין מקום אצל הקורא), או הסיבה
     *  והקשה מסבירה בלי לסגור. */
    static String lineDlgCopyTarget(String copyText,
            boolean practiceHidden, boolean hasHe,
            boolean hasAr, boolean arabicLayer,
            boolean copied) {
        String why = lineDlgCopyUnavailable(
                practiceHidden, hasHe, hasAr,
                arabicLayer);
        if (!why.isEmpty()) {
            return why
                    + " · הקשה מסבירה בלי לסגור";
        }
        java.util.List<String> parts =
                new ArrayList<>();
        if (copied) parts.add("הועתקה ✓");
        parts.add("יועתק: "
                + (copyText == null ? "" : copyText));
        if (copied) parts.add("הקשה מעתיקה שוב");
        parts.add("הדיאלוג נשאר פתוח");
        return String.join(" · ", parts);
    }
    /** כותרת לולאה עם המצב האמיתי: כבה על
     *  שורה זו, העבר לכאן, או הדלק כאן. */
    static String lineDlgLoopLabel(int loopState) {
        if (loopState == LINEDLG_LOOP_THIS) {
            return "↻ כבה לולאה על שורה זו";
        }
        if (loopState == LINEDLG_LOOP_OTHER) {
            return "↻ העבר לולאה לשורה זו";
        }
        return "↻ לולאה על שורה זו";
    }
    /** סיומת כפתור הלולאה אחרי הכותרת. */
    static String lineDlgLoopButtonSuffix(
            int loopState) {
        if (loopState == LINEDLG_LOOP_THIS) {
            return "הקשה מכבה";
        }
        if (loopState == LINEDLG_LOOP_OTHER) {
            return "הקשה מעבירה לכאן";
        }
        return "הקשה מדליקה";
    }
    /** יעד כן לפני הקשה על לולאה: מה המצב
     *  עכשיו, מה הקשה עושה, והדיאלוג נשאר
     *  פתוח עם היפוך מיד כאן. */
    static String lineDlgLoopTarget(int loopState,
            int loopLineNo, int lineNo) {
        java.util.List<String> parts =
                new ArrayList<>();
        if (loopState == LINEDLG_LOOP_THIS) {
            parts.add("הלולאה פעילה על שורה זו");
            parts.add("הקשה מכבה אותה");
            parts.add("הדיאלוג נשאר פתוח"
                    + " ואפשר להדליק שוב כאן");
        } else if (loopState == LINEDLG_LOOP_OTHER) {
            parts.add("הלולאה פעילה עכשיו על שורה "
                    + Math.max(1, loopLineNo));
            parts.add("הקשה מעבירה אותה לשורה "
                    + Math.max(1, lineNo));
            parts.add("הדיאלוג נשאר פתוח"
                    + " ואפשר לכבות כאן");
        } else {
            parts.add("הלולאה כבויה");
            parts.add("הקשה מדליקה לולאה על שורה "
                    + Math.max(1, lineNo));
            parts.add("הדיאלוג נשאר פתוח"
                    + " ואפשר לכבות כאן");
        }
        return String.join(" · ", parts);
    }
    /** הודעת שינוי לולאה כנה אחרי הקשה. */
    static String lineDlgLoopChangedText(
            boolean loopOnThis) {
        return loopOnThis
                ? "לולאה על שורה זו" : "הלולאה כובתה";
    }
    /** יעד מקטע המילים: כמה יש, מה מוצג
     *  בעמוד הזה, ומה הקשה על מילה עושה; או
     *  כן כשאין מילים/מוסתרות לתרגול. */
    static String lineDlgWordsSectionTarget(
            int wordCount, boolean practiceHidden,
            int page, int pages, int rangeStart,
            int rangeEnd) {
        if (practiceHidden) {
            return "בתרגול מוסתר לא מגלים מילים"
                    + " · הקשה על מילים מסבירה"
                    + " בלי לסגור";
        }
        if (wordCount <= 0) {
            return "אין מילים ערביות בשורה זו"
                    + " · הקשה על מילים מסבירה"
                    + " בלי לסגור";
        }
        return lineDlgWordCountPart(wordCount, false)
                + " · מוצגות "
                + (Math.max(0, rangeStart) + 1)
                + "–" + Math.max(0, rangeEnd)
                + " · " + lineDlgPagePart(page, pages)
                + " · הקשה על מילה פותחת אותה";
    }
    /** כותרת מילים לא־זמינות עם המצב עליה. */
    static String lineDlgWordsUnavailableLabel() {
        return "מילים בשורה — לא זמין כרגע";
    }
    /** יעד מילים לא־זמינות: הסיבה והקשה
     *  מסבירה בלי לסגור. */
    static String lineDlgWordsUnavailableTarget(
            boolean practiceHidden) {
        return (practiceHidden
                ? "בתרגול מוסתר לא מגלים מילים"
                : "אין מילים ערביות בשורה זו")
                + " · הקשה מסבירה בלי לסגור";
    }
    /** תווית מילה כפי שהיא: תעתיק וערבית,
     *  בלי תרגום מתוך שיר אצל הקורא. */
    static String lineDlgWordLabel(String he,
            String ar) {
        String h = he == null ? "" : he.trim();
        String a = ar == null ? "" : ar.trim();
        if (a.isEmpty() || a.equals(h)) return h;
        if (h.isEmpty()) return a;
        return h + " · " + a;
    }
    /** יעד כן לפני הקשה על מילה: היא תיפתח
     *  מעל וחזרה תחזיר לדיאלוג השורה. המילה
     *  מציין מקום אצל הקורא. */
    static String lineDlgWordTarget(String word) {
        return "הקשה פותחת את המילה: "
                + (word == null ? "" : word)
                + " · דיאלוג המילה ייפתח מעל"
                + " וחזרה תחזיר לכאן";
    }
    /** סיבה כנה לפני הקשה על עמוד מילים:
     *  תרגול/אין מילים/עמוד אחד/ראשון/אחרון.
     *  ריק = אפשר לעבור עמוד. */
    static String lineDlgPageUnavailable(
            boolean next, int page, int pages,
            int wordCount, boolean practiceHidden) {
        if (practiceHidden) {
            return "בתרגול מוסתר לא מגלים מילים";
        }
        if (wordCount <= 0) {
            return "אין מילים ערביות בשורה זו";
        }
        int q = Math.max(1, pages);
        int p = Math.max(1, Math.min(q, page));
        if (q <= 1) return "יש עמוד מילים אחד בלבד";
        if (next && p >= q) return "זה העמוד האחרון";
        if (!next && p <= 1) return "זה העמוד הראשון";
        return "";
    }
    /** כותרת עמוד קודם/הבא עם המצב עליה. */
    static String lineDlgPageLabel(boolean next,
            boolean available) {
        String base = next
                ? "עוד מילים ›" : "‹ מילים קודמות";
        return available
                ? base : base + " — לא זמין כרגע";
    }
    /** סיומת כפתור העמוד אחרי הכותרת. */
    static String lineDlgPageButtonSuffix(
            boolean available) {
        return available
                ? "הקשה עוברת עמוד" : "לא זמין כרגע";
    }
    /** יעד כן לפני הקשה על עמוד: לאיזה עמוד
     *  עוברים והמצב נשמר, או הסיבה והקשה
     *  מסבירה בלי לסגור. */
    static String lineDlgPageTarget(boolean next,
            int page, int pages, int wordCount,
            boolean practiceHidden) {
        String why = lineDlgPageUnavailable(next,
                page, pages, wordCount,
                practiceHidden);
        if (!why.isEmpty()) {
            return why
                    + " · הקשה מסבירה בלי לסגור";
        }
        int target = Math.max(1, Math.min(
                Math.max(1, pages),
                page + (next ? 1 : -1)));
        return "הקשה עוברת לעמוד " + target
                + " מתוך " + Math.max(1, pages)
                + " · הדיאלוג נשאר פתוח"
                + " · מצב הלולאה נשמר";
    }

    /** 61.2-ui: זוג הצעת חיפוש {עברית, ערבית} כמו
     *  באתרים: עברית מודגשת בצד התחלה, ערבית בצד
     *  ממול, והחיפוש עצמו בערבית. מקומי עברי נשאר
     *  כפי שהוא והערבית מ־queryToArabic (זמר מוכר:
     *  הערבית המדויקת מהקטלוג); מקומי ערבי/לטיני
     *  מהיסטוריה מקבל תעתיק עברי כפי ששרים. רשת
     *  נשאלת בערבית: הערבית המקורית נשמרת כמו
     *  שהיא, בלי לאבד אותה בהמרה לעברית וחזרה. */
    static String[] suggestionPair(String raw,
            boolean network) {
        String s = raw == null ? "" : raw.trim();
        if (s.isEmpty()) return new String[]{"", ""};
        String script = Logic.queryScript(s);
        if ("ערבית".equals(script)) {
            String he = Translit.arabicToHebrew(s);
            return new String[]{
                    he.isEmpty() ? s : he, s};
        }
        if (!network && ("עברית".equals(script)
                || "מעורב".equals(script))) {
            String ar = "";
            for (String[] a : Catalog.ARTIST_PAGES) {
                if (a[0].equals(s)) { ar = a[1]; break; }
            }
            if (ar.isEmpty()) {
                ar = Logic.queryToArabic(s);
            }
            return new String[]{s, ar};
        }
        String ar = Logic.queryToArabic(s);
        String he = "עברית".equals(script)
                ? s : Translit.arabicToHebrew(ar);
        return new String[]{he.isEmpty() ? s : he, ar};
    }
    /** מיזוג הצעות מקומיות ואז רשת לזוגות, בלי
     *  כפילות באותה עברית או אותה ערבית, עד התקרה. */
    static List<String[]> suggestionPairs(
            List<String> local, List<String> network,
            int max) {
        List<String[]> out = new ArrayList<>();
        java.util.Set<String> seenHe =
                new java.util.HashSet<>();
        java.util.Set<String> seenAr =
                new java.util.HashSet<>();
        List<List<String>> sources = new ArrayList<>();
        sources.add(local);
        sources.add(network);
        for (int si = 0; si < sources.size(); si++) {
            List<String> src = sources.get(si);
            if (src == null) continue;
            for (String raw : src) {
                if (out.size() >= Math.max(0, max)) {
                    return out;
                }
                String[] pair = suggestionPair(raw, si == 1);
                String heKey = Logic.normalizeQuery(pair[0]);
                String arKey = Logic.normalizeQuery(pair[1]);
                if (heKey.isEmpty() && arKey.isEmpty()) {
                    continue;
                }
                if ((!heKey.isEmpty()
                        && seenHe.contains(heKey))
                        || (!arKey.isEmpty()
                        && seenAr.contains(arKey))) {
                    continue;
                }
                if (!heKey.isEmpty()) seenHe.add(heKey);
                if (!arKey.isEmpty()) seenAr.add(arKey);
                out.add(pair);
            }
        }
        return out;
    }
    /** TalkBack קורא את שני הצדדים, עברית ואז ערבית. */
    static String suggestionDesc(String[] pair) {
        if (pair == null || pair.length < 2) return "";
        String he = pair[0] == null ? "" : pair[0].trim();
        String ar = pair[1] == null ? "" : pair[1].trim();
        if (he.isEmpty()) return ar;
        if (ar.isEmpty() || ar.equals(he)) return he;
        return he + " — " + ar;
    }
    /** החיפוש עצמו בערבית המקורית; בלי ערבית
     *  נופלים לעברית, שהחיפוש ממיר לערבית כרגיל. */
    static String suggestionSearchQuery(String[] pair) {
        if (pair == null || pair.length < 2) return "";
        String ar = pair[1] == null ? "" : pair[1].trim();
        if (!ar.isEmpty()) return ar;
        return pair[0] == null ? "" : pair[0].trim();
    }
    /** צד התחלה של שורת ההצעה: ימין בעברית/ערבית,
     *  שמאל באנגלית — העברית תמיד בהתחלה והערבית
     *  ממול, בכל שפת ממשק. */
    static boolean suggestionStartIsRight(String lang) {
        return isRtl(lang);
    }

    /** UI57.6: שורת מקטע בדיאלוג המבנה: סוג · שורה ·
     *  זמן · תעתיק, עם ● למקטע שמתנגן עכשיו; בתרגול
     *  הסתרת תעתיק רק סוג/שורה/זמן, בלי לגלות שורה. */
    static String structureRowLabel(String kind, int lineNo,
            String when, String line, boolean hideLine,
            boolean current) {
        StringBuilder b = new StringBuilder();
        if (current) b.append("● ");
        b.append(kind == null || kind.isEmpty()
                ? "בית" : kind);
        b.append(" · שורה ").append(Math.max(1, lineNo));
        if (when != null && !when.isEmpty()) {
            b.append(" · ").append(when);
        }
        if (!hideLine && line != null && !line.isEmpty()) {
            b.append(" · ").append(line);
        }
        return b.toString();
    }

    /** UI57.6: תצוגת אריח קפיצה דקה עם היעד האמיתי
     *  (זמן, ובמקטע גם סוגו) לפני ההקשה, או "" לאריח
     *  אחר. בלי יעד — „לא זמין כרגע“, לא זמן מנחש. */
    static String jumpTileDisplay(String label,
            boolean unavailable) {
        if (label == null) return "";
        String target = "";
        int colon = label.indexOf(": ");
        if (colon >= 0) {
            target = label.substring(colon + 2).trim();
        }
        String when = "";
        int dot = target.lastIndexOf(" · ");
        String tail = dot >= 0
                ? target.substring(dot + 3).trim() : target;
        if (tail.matches("~?\\d+:\\d\\d(:\\d\\d)?")) {
            when = tail;
        }
        String base;
        if (label.contains("מבנה השיר")) {
            base = "≣ מבנה";
            int open = label.indexOf('(');
            int close = label.indexOf(')', open);
            if (open >= 0 && close > open + 1) {
                base += " " + label.substring(open + 1, close);
            }
            return base;
        } else if (label.contains("קפוץ לפזמון")) {
            base = "♪ פזמון";
        } else if (label.contains("מקטע קודם")) {
            base = "› מקטע";
            if (target.startsWith("פזמון")
                    || target.startsWith("בית")) {
                base += " · " + target.split(" ")[0];
            }
        } else if (label.contains("מקטע הבא")) {
            base = "מקטע ‹";
            if (target.startsWith("פזמון")
                    || target.startsWith("בית")) {
                base += " · " + target.split(" ")[0];
            }
        } else if (label.contains("חזור 3")) {
            base = "↩ חזור 3";
        } else {
            return "";
        }
        if (unavailable) return base + " · לא זמין כרגע";
        return when.isEmpty() ? base : base + " · " + when;
    }

    /** UI56.2: רוחב תא מינימלי לכפתור פעולה בשורת
     *  2–3 כפתורים: חצי התווית המוצגת הארוכה (נכנסת
     *  ב־2 שורות) ב־13sp מותאם־גופן + ריפוד, רצפת 48dp.
     *  התווית כוללת תרגום וסיומת "· לא זמין כרגע". */
    static int actionRowCellNeedDp(int fontPercent,
            int longestLabelLen) {
        int half = Math.max(1,
                (Math.max(1, longestLabelLen) + 1) / 2);
        return Math.max(48, (int) Math.ceil(half * 0.55 * 13
                * Math.max(50, fontPercent) / 100.0) + 20);
    }

    /** UI56.2: כמה כפתורי פעולה נכנסים בשורה אחת בלי
     *  שהתווית תיחתך באליפסיס; השאר עוטפים לשורה הבאה
     *  באותו סדר. בטלפון רגיל כולם בשורה דקה אחת. */
     // UI56.8: כותרת שורת־שיר הייתה קבועה ב־2 שורות
    // (3 רק בגופן מעל 150%) בלי קשר לאורך המוצג ולטור
    // שנשאר לה: בטלפון רגיל 360dp הטור הוא ~188dp
    // אחרי תמונה/הורדה/⋮ (בכשר ~214dp בלי תמונה),
    // וכותרת יוטיוב מתועתקת של 50+ תווים נחתכה
    // באליפסיס כבר בגופן 100% — המטא תוקן כך ב־56.7,
    // הכותרת עצמה לא. אותה תקרה קבועה חתכה גם
    // "המשך להאזין", תור, שיר ברשימה, שמורים/קובץ
    // מקומי ושורת־פגיעה בחיפוש לפי שורה. עכשיו מספר
    // השורות נגזר מהטקסט המוצג באמת (כולל קידומת
    // ▶/מספר/⬇), מהטור ומהגופן: כותרת רגילה נשארת
    // 2 שורות דקות כמו Musicolet, ארוכה מקבלת שלישית,
    // ובגופן מעל 150% רביעית, במקום חיתוך. אותו סדר
    // מגע/TalkBack ויעדי 48dp; שום שורה לא מתקצרת.
    /** שורות לכותרת/מטא בשורת רשימה: לפחות baseLines
     *  כמו קודם, ויותר רק כשהמוצג באמת לא נכנס בהן
     *  בטור שנשאר לו. sp הוא גודל הטקסט בשורה. */
    static int rowTextMaxLines(int textColDp, int fontPercent,
            int textLen, float sp, int baseLines) {
        int base = Math.max(1, baseLines);
        if (textColDp <= 0 || textLen <= 0 || sp <= 0) return base;
        double effSp = Math.max(12.0,
                sp * Math.max(50, fontPercent) / 100.0);
        double needDp = textLen * 0.54 * effSp;
        int lines = (int) Math.ceil(needDp / textColDp);
        int cap = fontPercent > 150 ? 4 : 3;
        return Math.max(base, Math.min(cap, lines));
    }
   static int actionRowColumns(int widthDp, int fontPercent,
            int longestLabelLen, int count) {
        if (count <= 1) return 1;
        int usable = Math.max(48, widthDp - 28);
        int need = actionRowCellNeedDp(fontPercent,
                longestLabelLen);
        return Math.max(1, Math.min(count, usable / need));
    }

    /** שם השפה להצגה בבחירת שפה. */
    static String displayName(String lang) {
        if ("en".equals(lang)) return "English";
        if ("ar".equals(lang)) return "العربية";
        return "עברית";
    }

    static String tr(String s, String lang) {
        if (s == null || s.isEmpty() || lang == null || "he".equals(lang)) {
            return s;
        }
        int col = "en".equals(lang) ? 1 : 2;
        String[] row = EXACT.get(s);
        if (row != null) return row[col];
        String out = s;
        for (String[] r : PHRASES) {
            out = replacePhraseBoundary(out, r[0], r[col]);
        }
        return out;
    }

    /** 53.7: ביטוי מתחלף רק בגבול־מילה — "מילה " לא משחית
     *  את "גרסאות" ל־"גרסLetter" ואת "איזו מילה חסרה?" באמצע. */
    private static String replacePhraseBoundary(String out,
            String from, String to) {
        if (from == null || from.isEmpty()
                || !out.contains(from)) return out;
        StringBuilder sb = new StringBuilder();
        int pos = 0;
        while (true) {
            int at = out.indexOf(from, pos);
            if (at < 0) { sb.append(out.substring(pos)); break; }
            boolean boundary = at == 0
                    || !(from.charAt(0) >= '\u05D0'
                        && from.charAt(0) <= '\u05EA')
                    || !(out.charAt(at - 1) >= '\u05D0'
                        && out.charAt(at - 1) <= '\u05EA');
            sb.append(out, pos, at);
            sb.append(boundary ? to : from);
            pos = at + from.length();
        }
        return sb.toString();
    }

    private static final Map<String, String[]> EXACT = new HashMap<>();
    private static final List<String[]> PHRASES = new ArrayList<>();

    private static void put(String he, String en, String ar) {
        EXACT.put(he, new String[]{he, en, ar});
    }

    private static void phrase(String he, String en, String ar) {
        PHRASES.add(new String[]{he, en, ar});
    }

    static {
        // --- ניווט ובסיס ---
        put("גרסאות קצרות לשיר הארוך הזה",
                "Short versions of this long song",
                "نسخ قصيرة من هذه الأغنية الطويلة");
        put("הצג עוד שירים", "Show more songs",
                "عرض المزيد من الأغاني");
        // 53.8: כפתורי מיון לא נשארים בעברית ב־EN/AR
        put("מיון", "Sort", "الترتيب");
        put("מיון ספרייה", "Sort library", "ترتيب المكتبة");
        put("מיון תוצאות", "Sort results", "ترتيب النتائج");
        put("סומן A, מחכה ל־B", "A marked, waiting for B",
                "تم تحديد A، بانتظار B");
        put("איזו מילה חסרה?", "Which word is missing?",
                "ما الكلمة الناقصة؟");
        put("בית", "Home", "الرئيسية");
        put("ספרייה", "Library", "المكتبة");
        put("זמרים", "Singers", "المطربون");
        put("לימוד", "Learn", "تعلّم");
        put("הגדרות", "Settings", "الإعدادات");
        put("שירים בערבית", "Arabic Songs", "أغانٍ عربية");
        // 54.4: התראה/ווידג'ט/צף באותה שפת ממשק
        put("שיר קודם", "Previous song", "الأغنية السابقة");
        put("שורה קודמת", "Previous line", "السطر السابق");
        put("שורה הבאה", "Next line", "السطر التالي");
        put("שיר הבא", "Next song", "الأغنية التالية");
        put("סגור תעתיק צף", "Close floating transliteration",
                "إغلاق النقل الصوتي العائم");
        put("תעתיק צף. גרור להזזה",
                "Floating transliteration. Drag to move",
                "نقل صوتي عائم. اسحب للتحريك");
        put("גרור להזזה · ✕ לסגירה", "Drag to move · ✕ to close",
                "اسحب للتحريك · ✕ للإغلاق");
        // 54.6: שורה קודמת/הבאה גם מהחלון הצף מעל יוטיוב
        put("גרור להזזה · ⏮⏭ שורה · ✕ לסגירה",
                "Drag to move · ⏮⏭ line · ✕ to close",
                "اسحب للتحريك · ⏮⏭ سطر · ✕ للإغلاق");
        // 54.8: הקשה על הצף פותחת נגן; תיאור ווידג'ט סרק
        // לא נשאר בעברית ב־EN/AR
        put("לחיצה לנגן · גרור להזזה · ⏮⏭ שורה · ✕ לסגירה",
                "Tap for player · drag to move · ⏮⏭ line · ✕ to close",
                "اضغط للمشغّل · اسحب للتحريك · ⏮⏭ سطر · ✕ للإغلاق");
        // 55.1: חלון צף צר בלי ⏮/⏭, ותפריט שורה בעמודים
        put("לחיצה לנגן · גרור להזזה · ✕ לסגירה",
                "Tap for player · drag to move · ✕ to close",
                "اضغط للمشغّل · اسحب للتحريك · ✕ للإغلاق");
        // חלון צף עם ▶/⏸ באמצע, כמו ווידג'ט/התראה
        put("לחיצה לנגן · גרור להזזה · ⏮▶⏭ שורה ונגן · ✕ לסגירה",
                "Tap for player · drag to move · ⏮▶⏭ line and play · ✕ to close",
                "اضغط للمشغّل · اسحب للتحريك · ⏮▶⏭ سطر وتشغيل · ✕ للإغلاق");
        put("לחיצה לנגן · גרור להזזה · ▶ נגן · ✕ לסגירה",
                "Tap for player · drag to move · ▶ play · ✕ to close",
                "اضغط للمشغّل · اسحب للتحريك · ▶ تشغيل · ✕ للإغلاق");
        put("עוד מילים", "More words", "كلمات أخرى");
        put("מילים קודמות", "Previous words", "الكلمات السابقة");
        put("תעתיק צף. לחיצה לנגן, גרור להזזה",
                "Floating transliteration. Tap for player, drag to move",
                "نقل صوتي عائم. اضغط للمشغّل، واسحب للتحريك");
        put("פתח את שירים בערבית לבחירת שיר",
                "Open Arabic Songs to pick a song",
                "افتح أغانٍ عربية لاختيار أغنية");
        put("בחר שיר באפליקציה", "Pick a song in the app",
                "اختر أغنية في التطبيق");
        put("פתח את האפליקציה לבחירת שיר",
                "Open the app to pick a song",
                "افتح التطبيق لاختيار أغنية");
        put("⧉ תעתיק צף: פעיל",
                "⧉ Floating transliteration: on",
                "⧉ النقل الصوتي العائم: يعمل");
        put("תצוגת גודל תעתיק", "Transliteration size preview",
                "معاينة حجم النقل الصوتي");
        put("⏮ שורה קודמת", "⏮ Previous line",
                "⏮ السطر السابق");
        put("שורה הבאה ⏭", "Next line ⏭", "السطر التالي ⏭");
        put("פתח את הנגן: ", "Open player: ", "افتح المشغّل: ");
        put("תחילת השורות", "Start of lines", "بداية الأسطر");
        put("סוף השורות", "End of lines", "نهاية الأسطر");
        // 54.5: תיאור מיני־נגן מתורגם בחלקיו, בלי לגעת
        // בכותרת/שורה מושרת שבאמצע
        put("מיני־נגן · וידאו פתוח",
                "Mini player · video open",
                "مشغّل مصغر · الفيديو مفتوح");
        put("מיני־נגן · גרסה כשרה עם שמע בלבד בלי תמונות",
                "Mini player · kosher audio-only version, no images",
                "مشغّل مصغر · نسخة كوشر بصوت فقط دون صور");
        put("לחיצה לנגן, לחיצה ארוכה לסגירה",
                "Tap to open player, long press to close",
                "اضغط لفتح المشغّل، واضغط مطولًا للإغلاق");
        put("שירים בערבית, בתעתיק עברי",
                "Arabic songs, in Hebrew transliteration",
                "أغانٍ عربية، بنقل صوتي عبري");
        put("סגור", "Close", "إغلاق");
        put("✚ נגישות מוגברת בלחיצה אחת", "✚ Enhanced accessibility in one tap", "✚ إمكانية وصول معززة بنقرة واحدة");
        put("השורה הבאה", "Next line", "السطر التالي");
        put("◎ מצב מיקוד נקי", "◎ Clean focus mode", "◎ وضع تركيز نظيف");
        put("◉ מצב מיקוד: פעיל", "◉ Focus mode: on", "◉ وضع التركيز: يعمل");
        put("הכי דחופות קודם", "Most urgent first", "الأكثر إلحاحًا أولًا");
        put("⏩ קפוץ לחלק מהשיר", "⏩ Jump to part of the song", "⏩ اقفز إلى جزء من الأغنية");
        put("רבע השיר", "Quarter of the song", "ربع الأغنية");
        put("אמצע השיר", "Middle of the song", "منتصف الأغنية");
        put("שלושה רבעים", "Three quarters", "ثلاثة أرباع");
        put("⇅ הפוך את ההמשך", "⇅ Reverse what is next", "⇅ اعكس ما يلي");
        put("↕ קצרים קודם בתור", "↕ Shortest first in queue", "↕ الأقصر أولًا في القائمة");
        put("◎ ניקוד בתעתיק העברי", "◎ Nikud in Hebrew transliteration", "◎ تشكيل النطق العبري");
        put("◉ ניקוד בתעתיק: פעיל", "◉ Nikud in transliteration: on", "◉ تشكيل النطق: يعمل");
        put("ניקוד בתעתיק העברי", "Nikud in Hebrew transliteration", "تشكيل النطق العبري");
        put("◎ כיתוב חזק וקריא", "◎ Strong readable caption", "◎ تعليق قوي ومقروء");
        put("◉ כיתוב חזק וקריא: פעיל", "◉ Strong caption: on", "◉ التعليق القوي: يعمل");
        put("קפוץ לשורה", "Jump to line", "اقفز إلى سطر");
        put("מספר שורה…", "Line number…", "رقم السطر…");
        put("א גודל כיתוב: 18", "א Caption size: 18", "א حجم التعليق: 18");
        put("א גודל כיתוב: 22", "א Caption size: 22", "א حجم التعليق: 22");
        put("א גודל כיתוב: 26", "א Caption size: 26", "א حجم التعليق: 26");
        put("א גודל כיתוב: 30", "א Caption size: 30", "א حجم التعليق: 30");
        put("נקה כפילויות בהמשך", "Remove duplicates ahead", "امسح التكرارات في التالي");
        put("כיתוב מותאם למסך: בלי חיתוך, קריא גם במסך צר", "Caption fits the screen: no clipping, readable even when narrow", "تعليق يناسب الشاشة: بلا قص، مقروء حتى في الشاشة الضيقة");
        put("כל הביצועים", "All performances", "كل الأداءات");
        put("הופעות חיות", "Live performances", "حفلات حية");
        put("אלבומים מלאים", "Full albums", "ألبومات كاملة");
        put("רשימות מהערוץ", "Playlists from the channel", "قوائم من القناة");
        put("⇄ ערבב את ההמשך", "⇄ Shuffle what is next", "⇄ اخلط ما يلي");
        put("נקה שכבר התנגן", "Clear already played", "امسح ما تم تشغيله");
        put("חפש במילים", "Search in lyrics", "ابحث في الكلمات");
        put("מילה בעברית, בתעתיק או בערבית…", "A word in Hebrew, transliteration or Arabic…", "كلمة بالعبرية أو النقل الصوتي أو العربية…");
        put("כל השירים", "All songs", "كل الأغاني");
        put("נוספו לאחרונה", "Recently added", "أضيف مؤخرًا");
        put("התנגן לאחרונה", "Recently played", "شُغّل مؤخرًا");
        put("הכי מושמעים", "Most played", "الأكثر تشغيلًا");
        put("רשימות", "Playlists", "قوائم التشغيل");
        put("חפש בתור…", "Search in queue…", "ابحث في القائمة…");
        put("חפש הגדרה…", "Search settings…", "ابحث في الإعدادات…");
        put("אקולייזר", "Equalizer", "المعادل");
        put("טיימר שינה", "Sleep timer", "مؤقت النوم");
        put("מצב פעיל", "Active", "مفعّل");
        put("לולאת A-B פעילה", "A-B loop on", "تكرار A-B يعمل");
        put("השורה הנוכחית", "Current line", "السطر الحالي");
        put("חזרה לשורה הנוכחית", "Back to current line", "العودة إلى السطر الحالي");
        put("⚙ הגדרות", "⚙ Settings", "⚙ الإعدادات");
        put("מידע על השיר", "Song info", "معلومات الأغنية");
        put("שחור נקי", "Clean black", "أسود نظيف");
        put("◎ אתגר יומי", "◎ Daily challenge", "◎ تحدي اليوم");
        put("✓ האתגר של היום הושלם — כל הכבוד!", "✓ Today's challenge done — well done!", "✓ أُنجز تحدي اليوم — أحسنت!");
        put("⏹ עצור אחרי השיר הנוכחי", "⏹ Stop after this song", "⏹ توقف بعد هذه الأغنية");
        put("⏹ עצור אחרי השיר: פעיל", "⏹ Stop after song: on", "⏹ التوقف بعد الأغنية: يعمل");
        put("▤ שמור תור כפלייליסט", "▤ Save queue as playlist", "▤ احفظ القائمة كقائمة تشغيل");
        put("מילון השיר", "Song vocabulary", "مفردات الأغنية");
        put("עוד אין מילים מוכרות מהשיר הזה", "No known words from this song yet", "لا كلمات معروفة من هذه الأغنية بعد");
        put("ביטול", "Cancel", "إلغاء");
        put("שמירה", "Save", "حفظ");
        put("מחק", "Delete", "حذف");
        put("פתח", "Open", "افتح");
        put("▶ פתח", "▶ Open", "▶ افتح");
        put("הכול", "All", "الكل");
        put("שיתוף", "Share", "مشاركة");
        put("שתף", "Share", "شارك");
        put("נקה", "Clear", "مسح");
        put("הבנתי", "Got it", "فهمت");
        put("המשך", "Continue", "تابع");
        put("אישור", "OK", "موافق");
        put("עברית", "Hebrew", "العبرية");
        put("ערבית", "Arabic", "العربية");
        put("שפת ממשק", "Interface language", "لغة الواجهة");

        // --- נגן ---
        put("▶ נגן", "▶ Play", "▶ تشغيل");
        put("⏸ השהה", "⏸ Pause", "⏸ إيقاف مؤقت");
        put("נגן", "Play", "تشغيل");
        put("נגן או השהה", "Play or pause", "تشغيل أو إيقاف مؤقت");
        put("השיר הבא בתור", "Next song in queue", "الأغنية التالية في القائمة");
        put("הבא בתור", "Up next", "التالي");
        put("אין עוד שירים בתור.", "No more songs in the queue.",
                "لا توجد أغانٍ أخرى في القائمة.");
        put("סוף התור", "End of queue", "نهاية القائمة");
        put("תחילת התור", "Start of queue", "بداية القائمة");
        put("השיר הבא", "Next song", "الأغنية التالية");
        put("השיר הקודם", "Previous song", "الأغنية السابقة");
        put("זמן נותר", "Time remaining", "الوقت المتبقي");
        put("משך השיר", "Song duration", "مدة الأغنية");
        put("זמן נותר. לחיצה מציגה את המשך המלא",
                "Time remaining. Tap to show full duration",
                "الوقت المتبقي. اضغط لعرض المدة الكاملة");
        put("משך השיר. לחיצה מציגה זמן נותר",
                "Song duration. Tap to show time remaining",
                "مدة الأغنية. اضغط لعرض الوقت المتبقي");
        put("מצב: פתוח", "Expanded", "مفتوح");
        put("מצב: סגור", "Collapsed", "مغلق");
        put("משך לא ידוע", "Duration unknown", "المدة غير معروفة");
        put("התקדמות השיר, משך לא ידוע",
                "Song progress, duration unknown",
                "تقدّم الأغنية، المدة غير معروفة");
        put("כבר בתור", "Already in queue", "موجودة في القائمة");
        put("התור ריק — הוסף שירים או הפעל רדיו",
                "Queue is empty — add songs or start radio",
                "القائمة فارغة — أضف أغاني أو شغّل الراديو");
        put("+ תור", "+ Queue", "+ قائمة");
        put("◎ רדיו", "◎ Radio", "◎ راديو");
        put("רדיו מהשיר", "Radio from this song", "راديو من الأغنية");
        put("בונה רדיו מהשיר…", "Building radio from this song…",
                "جارٍ بناء راديو من الأغنية…");
        put("לא נמצאו שירים קשורים לרדיו",
                "No related songs found for radio",
                "لم تُوجد أغانٍ مرتبطة للراديو");
        put("⏮ שורה", "⏮ Line", "⏮ سطر");
        put("שורה ⏭", "Line ⏭", "سطر ⏭");
        put("⏮ שיר", "⏮ Song", "⏮ أغنية");
        put("שיר ⏭", "Song ⏭", "أغنية ⏭");
        put("−10 שנ׳", "−10s", "−10 ث");
        put("+10 שנ׳", "+10s", "+10 ث");
        put("אחורה 10 שניות", "Back 10 seconds", "رجوع 10 ثوانٍ");
        put("קדימה 10 שניות", "Forward 10 seconds", "تقديم 10 ثوانٍ");
        put("♥ במועדפים", "♥ In favorites", "♥ في المفضلة");
        put("♡ מועדפים", "♡ Favorites", "♡ المفضلة");
        put("מועדפים", "Favorites", "المفضلة");
        put("נוסף למועדפים", "Added to favorites", "أُضيفت إلى المفضلة");
        put("הוסר מהמועדפים", "Removed from favorites", "أُزيلت من المفضلة");
        put("חזור למצב כשר", "Back to kosher mode", "عودة إلى الوضع النقي");
        put("מצב וידאו (סיסמה)", "Video mode (password)", "وضع الفيديو (كلمة سر)");
        put("מצב וידאו", "Video mode", "وضع الفيديو");
        put("מצב וידאו פתוח", "Video mode is open", "وضع الفيديو مفتوح");
        put("מצב כשר: שמע בלבד, בלי תמונות",
                "Kosher mode: audio only, no images",
                "الوضع النقي: صوت فقط، بدون صور");
        put("⇄ ערבוב: פעיל", "⇄ Shuffle: on", "⇄ الخلط: يعمل");
        put("⇄ ערבוב", "⇄ Shuffle", "⇄ خلط");
        put("ערבוב חכם", "Smart shuffle", "خلط ذكي");
        put("⇄ ערבוב חכם", "⇄ Smart shuffle", "⇄ خلط ذكي");
        put("↻ חזרה: כבוי", "↻ Repeat: off", "↻ التكرار: متوقف");
        put("↻ חזרה: שיר", "↻ Repeat: song", "↻ التكرار: أغنية");
        put("↻ חזרה: תור", "↻ Repeat: queue", "↻ التكرار: قائمة");
        put("התקדמות השיר", "Song progress", "تقدّم الأغنية");
        put("+ פלייליסט", "+ Playlist", "+ قائمة تشغيل");
        put("שיתוף שיר", "Share song", "مشاركة الأغنية");
        put("שיתוף שורה", "Share line", "مشاركة السطر");
        put("⧉ נגן צף (PiP)", "⧉ Floating player (PiP)", "⧉ مشغّل عائم (PiP)");
        put("⧉ תעתיק צף", "⧉ Floating transliteration", "⧉ نقل صوتي عائم");
        put("↺ לולאת שורה: פעיל", "↺ Line loop: on", "↺ تكرار السطر: يعمل");
        put("↺ לולאת שורה", "↺ Line loop", "↺ تكرار السطر");
        put("לולאה על השורה הנוכחית", "Looping the current line",
                "تكرار السطر الحالي");
        put("הלולאה כובתה", "Loop off", "أُوقف التكرار");
        put("לולאה על שורה זו", "Loop this line", "كرّر هذا السطر");
        put("⚑ סימנייה כאן", "⚑ Bookmark here", "⚑ علامة هنا");
        put("✎ הערה לשורה", "✎ Line note", "✎ ملاحظة على السطر");
        put("סימניות בשיר (לחיצה ארוכה מוחקת)",
                "Song bookmarks (long-press deletes)",
                "علامات الأغنية (الضغط المطوّل يحذف)");
        put("הערה אישית לשורה הזו…", "Personal note for this line…",
                "ملاحظة شخصية على هذا السطر…");
        put("♪ קפוץ לפזמון", "♪ Jump to chorus", "♪ اقفز إلى اللازمة");
        put("קפיצה לתחילת הפזמון הבא", "Jump to the next chorus",
                "القفز إلى بداية اللازمة التالية");
        put("♪ פזמון", "♪ Chorus", "♪ لازمة");
        // UI57.6: מבנה השיר ויעדי קפיצה חיים
        put("מבנה השיר", "Song structure", "بنية الأغنية");
        put("≣ מבנה השיר", "≣ Song structure", "≣ بنية الأغنية");
        put("≣ מבנה", "≣ Structure", "≣ البنية");
        put("אין פזמון אחרי המקום הזה",
                "No chorus after this point",
                "لا لازمة بعد هذا الموضع");
        put("שורות בלי חזרה ברורה",
                "Lines with no clear repeat",
                "أسطر بلا تكرار واضح");
        put("מבנה השיר יופיע כשיהיו מילים לשיר הזה",
                "The song structure will appear once this song has lyrics",
                "ستظهر بنية الأغنية عندما تكون لهذه الأغنية كلمات");
        put("השיר התחלף — פתח את מבנה השיר מהשיר הנוכחי",
                "The song changed — open the structure from the current song",
                "تغيّرت الأغنية — افتح البنية من الأغنية الحالية");
        put("מקטע נוכחי", "Current section", "القسم الحالي");
        put("תעתיק", "Transliteration", "النقل الصوتي");
        put("ערבית ✓", "Arabic ✓", "العربية ✓");
        put("משמעות", "Meaning", "المعنى");
        put("משמעות ✓", "Meaning ✓", "المعنى ✓");
        put("הקש על מילה כדי לראות משמעות ולשמור אותה",
                "Tap a word to see its meaning and save it",
                "انقر على كلمة لترى معناها وتحفظها");
        put("שירים דומים", "Similar songs", "أغانٍ مشابهة");
        put("עוד מאותו זמר", "More from this singer", "المزيد من هذا المطرب");
        put("מחפש שירים דומים…", "Searching similar songs…",
                "جارٍ البحث عن أغانٍ مشابهة…");
        put("לא נמצאו שירים דומים כרגע.", "No similar songs right now.",
                "لا توجد أغانٍ مشابهة الآن.");
        put("כוון לשורה", "Align to line", "مزامنة مع السطر");
        put("איזו שורה מתנגנת עכשיו?", "Which line is playing now?",
                "أي سطر يُشغَّل الآن؟");
        put("לשורה זו אין תזמון", "This line has no timing",
                "هذا السطر بلا توقيت");
        put("הסנכרון כוון ונשמר לשיר הזה",
                "Sync aligned and saved for this song",
                "تمت المزامنة وحُفظت لهذه الأغنية");
        put("שמור למילים שלי", "Save to my words", "احفظ في كلماتي");
        put("נשמר — יופיע בחזרה היומית בלימוד",
                "Saved — it will appear in daily review",
                "حُفظت — ستظهر في المراجعة اليومية");
        put("המילה כבר שמורה", "Word already saved", "الكلمة محفوظة أصلًا");
        put("צור קודם פלייליסט בספרייה",
                "First create a playlist in the library",
                "أنشئ أولًا قائمة تشغيل في المكتبة");
        put("הוסף לפלייליסט", "Add to playlist", "أضف إلى قائمة التشغيل");
        put("השיר כבר בפלייליסט", "Song already in playlist",
                "الأغنية موجودة في القائمة أصلًا");
        put("🎤 במה", "🎤 Stage", "🎤 مسرح");
        put("🚗 נהיגה", "🚗 Driving", "🚗 قيادة");
        put("נגן רגיל", "Regular player", "مشغّل عادي");
        put("מצב במה: תעתיק ענק, המסך נשאר דלוק",
                "Stage mode: giant transliteration, screen stays on",
                "وضع المسرح: نقل صوتي ضخم، الشاشة تبقى مضيئة");
        put("מצב נהיגה: כפתורים ענקיים, בלי הקלדה",
                "Driving mode: giant buttons, no typing",
                "وضع القيادة: أزرار ضخمة، بدون كتابة");
        put("בחר שיר מהבית או מהמועדפים.",
                "Choose a song from Home or Favorites.",
                "اختر أغنية من الرئيسية أو المفضلة.");
        put("תמונה־בתוך־תמונה לא נתמכת במכשיר הזה",
                "Picture-in-picture is not supported on this device",
                "صورة داخل صورة غير مدعومة على هذا الجهاز");
        put("אשר הצגה מעל אפליקציות, ואז לחץ שוב על תעתיק צף",
                "Allow display over apps, then tap floating transliteration again",
                "اسمح بالعرض فوق التطبيقات، ثم انقر النقل العائم مجددًا");
        put("לא ניתן לפתוח הגדרת הרשאה", "Could not open permission settings",
                "تعذّر فتح إعدادات الإذن");
        put("תעתיק צף פעיל — לחיצה ארוכה עליו סוגרת",
                "Floating transliteration on — long-press it to close",
                "النقل العائم يعمل — الضغط المطوّل يغلقه");
        put("תרגול מוזיקאי", "Musician practice", "تدرّب الموسيقي");
        put("סמן A כאן", "Mark A here", "علّم A هنا");
        put("סמן B כאן", "Mark B here", "علّم B هنا");
        put("סמן קודם את A", "Mark A first", "علّم A أولًا");
        put("B צריך להיות אחרי A", "B must be after A", "يجب أن يكون B بعد A");
        put("נקה A-B", "Clear A-B", "مسح A-B");
        put("סמן A בתחילת הקטע ו־B בסופו, והוא יחזור בלולאה",
                "Mark A at the start and B at the end; it will loop",
                "علّم A في البداية وB في النهاية وسيتكرر المقطع");
        put("האטה מדורגת לתרגול", "Gradual slow-down for practice",
                "إبطاء تدريجي للتدرّب");
        put("מהירות רגילה", "Normal speed", "سرعة عادية");
        put("הקש לטמפו", "Tap tempo", "انقر للإيقاع");
        put("מטרונום לפי השיר", "Metronome from song", "مترونوم حسب الأغنية");
        put("הפעל או עצור מטרונום", "Start or stop metronome",
                "تشغيل أو إيقاف المترونوم");
        put("תזמון שינה: נעצר בסוף השיר", "Sleep timer: stopped at song end",
                "مؤقّت النوم: توقّف في نهاية الأغنية");
        put("תזמון שינה: נעצר בסוף התור", "Sleep timer: stopped at queue end",
                "مؤقّت النوم: توقّف في نهاية القائمة");

        // --- בית וחיפוש ---
        put("חפש בעברית, בערבית או באנגלית…",
                "Search in Hebrew, Arabic or English…",
                "ابحث بالعبرية أو العربية أو الإنجليزية…");
        put("חפש את השיר", "Search the song", "ابحث عن الأغنية");
        put("◉ דבר", "◉ Speak", "◉ تحدّث");
        put("חיפוש קולי", "Voice search", "بحث صوتي");
        put("אמור שם שיר או זמר", "Say a song or singer name",
                "قل اسم أغنية أو مطرب");
        put("חיפוש קולי לא זמין במכשיר הזה",
                "Voice search is not available on this device",
                "البحث الصوتي غير متاح على هذا الجهاز");
        put("המשך להאזין", "Continue listening", "تابع الاستماع");
        put("מיקס יומי", "Daily mix", "مزيج يومي");
        put("☀ מיקס יומי", "☀ Daily mix", "☀ مزيج يومي");
        put("גילוי שבועי", "Weekly discovery", "اكتشاف أسبوعي");
        put("✦ גילוי שבועי", "✦ Weekly discovery", "✦ اكتشاف أسبوعي");
        put("חיפושים שלך", "Your searches", "عمليات بحثك");
        put("נקה היסטוריית חיפוש", "Clear search history", "مسح سجل البحث");
        put("לפי מצב רוח", "By mood", "حسب المزاج");
        put("הצעות", "Suggestions", "اقتراحات");
        put("שירים מוכנים", "Ready songs", "أغانٍ جاهزة");
        put("אוספים ומסלולים", "Collections and paths", "مجموعات ومسارات");
        put("פתח אוסף", "Open collection", "افتح المجموعة");
        put("מסלולי האזנה מודרכים", "Guided listening paths",
                "مسارات استماع موجّهة");
        put("קצר", "Short", "قصير");
        put("גרסה קצרה", "Short version", "نسخة قصيرة");
        put("שמור שיר ותעתיק באפליקציה (אופליין)", "Save song and transliteration in app (offline)", "حفظ الأغنية والنطق في التطبيق");
        put("גרסאות קצרות לשיר", "Short versions of this song", "نسخ قصيرة لهذه الأغنية");
        put("ארוך", "Long", "طويل");
        put("משך ידוע", "Known duration", "مدة معروفة");
        put("רלוונטיות", "Relevance", "الصلة");
        put("קצר קודם", "Shortest first", "الأقصر أولًا");
        put("ארוך קודם", "Longest first", "الأطول أولًا");
        put("שם", "Name", "الاسم");
        put("אין אינטרנט כרגע", "No internet right now", "لا يوجد إنترنت الآن");
        put("אין אינטרנט כרגע — מציג מהספרייה שלך",
                "No internet — showing your library",
                "لا يوجد إنترنت — نعرض مكتبتك");
        put("לא נמצאו תוצאות. נסה ניסוח אחר או בדוק חיבור.",
                "No results. Try other wording or check connection.",
                "لا نتائج. جرّب صياغة أخرى أو تحقق من الاتصال.");
        put("טוען עוד תוצאות…", "Loading more results…", "جارٍ تحميل نتائج أخرى…");
        put("טוען עוד שירים…", "Loading more songs…", "جارٍ تحميل أغانٍ أخرى…");
        put("מסך נגן", "Player", "المشغّل");
        put("משלים מילים לאופליין…", "Completing lyrics for offline…",
                "نُكمل الكلمات دون اتصال…");
        put("הצג עוד תוצאות", "Show more results", "عرض نتائج أخرى");
        put("מהספרייה שלך (גם אופליין)", "From your library (also offline)",
                "من مكتبتك (أيضًا دون اتصال)");
        put("שורה מתוך שיר מוכן", "Line from a ready song",
                "سطر من أغنية جاهزة");
        put("מהאינטרנט", "From the internet", "من الإنترنت");
        put("מחפש", "Searching", "جارٍ البحث");

        // --- ספרייה ---
        put("חפש בספרייה: שיר, זמר או ערוץ…",
                "Search library: song, singer or channel…",
                "ابحث في المكتبة: أغنية أو مطرب أو قناة…");
        put("מקורי", "Original", "الأصلي");
        put("ערוץ", "Channel", "القناة");
        put("ההאזנה שלך", "Your listening", "استماعك");
        put("סיכום שבועי", "Weekly summary", "ملخص أسبوعي");
        put("סיכום שנתי", "Yearly summary", "ملخص سنوي");
        put("השבוע", "This week", "هذا الأسبوع");
        put("השנה", "This year", "هذه السنة");
        put("התור ריק. הוסף שירים עם ‎+ תור, או הפעל רדיו/מיקס.",
                "Queue is empty. Add songs with + Queue, or start radio/mix.",
                "القائمة فارغة. أضف أغاني بـ + قائمة، أو شغّل راديو/مزيجًا.");
        put("הזז למעלה בתור", "Move up in queue", "نقل إلى الأعلى في القائمة");
        put("הסר מהתור", "Remove from queue", "إزالة من القائمة");
        put("נקה תור", "Clear queue", "مسح القائمة");
        put("פלייליסטים", "Playlists", "قوائم التشغيل");
        put("+ פלייליסט חדש", "+ New playlist", "+ قائمة تشغيل جديدة");
        put("שם הפלייליסט", "Playlist name", "اسم قائمة التشغيل");
        put("פלייליסט חדש", "New playlist", "قائمة تشغيل جديدة");
        put("צור", "Create", "أنشئ");
        put("שם ריק או כבר קיים", "Name is empty or already exists",
                "الاسم فارغ أو موجود أصلًا");
        put("▶ נגן הכול", "▶ Play all", "▶ تشغيل الكل");
        put("נגן את כל השירים", "Play all songs", "تشغيل كل الأغاني");
        put("ערבב ונגן", "Shuffle and play", "خلط وتشغيل");
        put("שירים מוכנים", "Ready songs", "أغان جاهزة");
        put("תוצאות החיפוש", "Search results", "نتائج البحث");
        put("מחק פלייליסט", "Delete playlist", "حذف قائمة التشغيل");
        put("שכפל", "Duplicate", "تكرار");
        put("השכפול נכשל", "Duplication failed", "فشل التكرار");
        put("מזג לתוך…", "Merge into…", "دمج في…");
        put("אין פלייליסט אחר למזג לתוכו", "No other playlist to merge into",
                "لا توجد قائمة أخرى للدمج فيها");
        put("שנה שם", "Rename", "إعادة تسمية");
        put("שם חדש", "New name", "اسم جديد");
        put("השם שונה", "Renamed", "تمت إعادة التسمية");
        put("מיין ושמור", "Sort and save", "رتّب واحفظ");
        put("הפלייליסט מוין ונשמר", "Playlist sorted and saved",
                "رُتّبت القائمة وحُفظت");
        put("אופליין — קבצים במכשיר", "Offline — files on device",
                "دون اتصال — ملفات على الجهاز");
        put("ייבא קובץ שמע מהמכשיר", "Import audio file from device",
                "استيراد ملف صوتي من الجهاز");
        put("לא נמצא בוחר קבצים", "No file picker found", "لم يُوجد منتقي ملفات");
        put("חיסכון", "Saver", "توفير");
        put("בינונית", "Medium", "متوسطة");
        put("גבוהה", "High", "عالية");
        put("עוד אין מועדפים. לחץ ♡ על שיר.",
                "No favorites yet. Tap ♡ on a song.",
                "لا مفضلة بعد. انقر ♡ على أغنية.");
        put("היסטוריית האזנה", "Listening history", "سجل الاستماع");
        put("עוד לא האזנת לשירים.", "You have not listened yet.",
                "لم تستمع بعد.");
        put("אופליין", "Offline", "دون اتصال");
        put("נפתח מהקישור המשותף", "Opened from shared link",
                "فُتح من الرابط المشترك");

        // --- זמרים ---
        put("כל הגדולים", "All the greats", "كل الكبار");
        put("42 זמרים — לחץ על שם לשירים ורדיו",
                "42 singers — tap a name for songs and radio",
                "42 مطربًا — انقر اسمًا للأغاني والراديو");
        put("42 זמרים, בשמות בלבד (מצב כשר)",
                "42 singers, names only (kosher mode)",
                "42 مطربًا، بالأسماء فقط (الوضع النقي)");
        put("שירים", "Songs", "أغانٍ");
        put("שירים מובילים", "Top songs", "أشهر الأغاني");
        put("זמרים דומים", "Similar singers", "مطربون مشابهون");
        put("טוען שירים…", "Loading songs…", "جارٍ تحميل الأغاني…");
        put("לא נמצאו שירים. בדוק חיבור ונסה שוב.",
                "No songs found. Check connection and retry.",
                "لم تُوجد أغانٍ. تحقق من الاتصال وحاول مجددًا.");
        put("מצרי", "Egyptian", "مصري");
        put("לבנטיני", "Levantine", "شامي");
        put("עיראקי", "Iraqi", "عراقي");
        put("מפרצי", "Gulf", "خليجي");
        put("מגרבי", "Maghrebi", "مغاربي");
        put("טורקי", "Turkish", "تركي");
        put("סורי", "Syrian", "سوري");
        put("לבנוני", "Lebanese", "لبناني");
        put("קלאסי", "Classic", "كلاسيكي");
        put("זהב", "Golden", "ذهبي");
        put("מודרני", "Modern", "حديث");

        // --- מצבי רוח, אוספים, מסלולים ---
        put("ערב של טרב", "Tarab evening", "سهرة طرب");
        put("קלאסיקה של פעם", "Old classics", "كلاسيكيات قديمة");
        put("שירי בוקר", "Morning songs", "أغاني الصباح");
        put("רגוע לערב", "Calm evening", "مساء هادئ");
        put("חגיגי ומשמח", "Festive and joyful", "احتفالي ومبهج");
        put("מצרי קלאסי", "Classic Egyptian", "مصري كلاسيكي");
        put("שירים מגרביים", "Maghrebi songs", "أغانٍ مغاربية");
        put("שירים חלביים", "Aleppine songs", "أغانٍ حلبية");
        put("שירים בגדאדיים", "Baghdadi songs", "أغانٍ بغدادية");
        put("נגינת עוד", "Oud playing", "عزف عود");
        put("מקאם וטרב", "Maqam and tarab", "مقام وطرب");
        put("שירי ים", "Sea songs", "أغاني البحر");
        put("שירי מדבר", "Desert songs", "أغاني الصحراء");
        put("שמחה וחתונה", "Joy and wedding", "فرح وزفاف");
        put("בוקר רגוע", "Calm morning", "صباح هادئ");
        put("ערב עם חברים", "Evening with friends", "سهرة مع الأصدقاء");
        put("מואל", "Mawwal", "موال");
        put("קצידה", "Qasida", "قصيدة");
        put("התחל כאן", "Start here", "ابدأ هنا");
        put("השירים שהכי קל להתחיל איתם", "The easiest songs to start with",
                "أسهل الأغاني للبداية");
        put("אום כולתום הגדולה", "The great Umm Kulthum", "أم كلثوم العظيمة");
        put("פסגת הטרב עם תזמורת גדולה", "Peak tarab with a large orchestra",
                "قمة الطرب مع فرقة كبيرة");
        put("שירי בוקר של פיירוז", "Fairuz morning songs", "أغاني فيروز الصباحية");
        put("קצר, צלול ורגוע לבוקר", "Short, clear and calm for morning",
                "قصيرة وصافية وهادئة للصباح");
        put("קלאסיקה מצרית", "Egyptian classics", "كلاسيكيات مصرية");
        put("תקופת הזהב של קהיר", "Cairo's golden era", "العصر الذهبي للقاهرة");
        put("לבנון וסוריה", "Lebanon and Syria", "لبنان وسوريا");
        put("לבנטיני קלאסי ומודרני", "Classic and modern Levantine",
                "شامي كلاسيكي وحديث");
        put("חלבי וקודוד", "Aleppine and qudud", "حلبي وقدود");
        put("סבאח פח׳רי והקודוד החלביה", "Sabah Fakhri and Aleppine qudud",
                "صباح فخري والقدود الحلبية");
        put("בגדאד והמקאם העיראקי", "Baghdad and Iraqi maqam",
                "بغداد والمقام العراقي");
        put("נאזם אלע׳זאלי וקאזם אסאהר", "Nazem al-Ghazali and Kazem al-Saher",
                "ناظم الغزالي وكاظم الساهر");
        put("המפרץ", "The Gulf", "الخليج");
        put("חוסיין אלג׳סמי וזמרי המפרץ", "Hussain al-Jassmi and Gulf singers",
                "حسين الجسمي ومطربو الخليج");
        put("מגרב", "Maghreb", "المغرب العربي");
        put("מרוקו ואלג׳יריה", "Morocco and Algeria", "المغرب والجزائر");
        put("פריד אלאטרש וריאד אסונבאטי", "Farid al-Atrash and Riad al-Sunbati",
                "فريد الأطرش ورياض السنباطي");
        put("קאנון וכינור", "Qanun and violin", "قانون وكمان");
        put("כלי התזמורת הערבית", "Arabic orchestra instruments",
                "آلات الفرقة العربية");
        put("מואל וקצידה", "Mawwal and qasida", "موال وقصيدة");
        put("שירה חופשית ושירה מולחנת", "Free singing and composed poetry",
                "غناء حر وشعر ملحّن");
        put("שעבי מצרי", "Egyptian shaabi", "شعبي مصري");
        put("מקצב עממי מהרחוב המצרי", "Popular rhythm from Egyptian streets",
                "إيقاع شعبي من الشارع المصري");
        put("פופ ערבי מודרני", "Modern Arabic pop", "بوب عربي حديث");
        put("עמר דיאב ותאמר חוסני", "Amr Diab and Tamer Hosny",
                "عمرو دياب وتامر حسني");
        put("מסלול מתחילים", "Beginners path", "مسار المبتدئين");
        put("ארבעה שירים, מהקל אל העמוק", "Four songs, easy to deep",
                "أربع أغانٍ، من السهل إلى العميق");
        put("מסלול טרב קלאסי", "Classic tarab path", "مسار الطرب الكلاسيكي");
        put("הגדולים של תקופת הזהב", "Greats of the golden era",
                "كبار العصر الذهبي");
        put("מסלול לפי אזורים", "By regions path", "مسار حسب المناطق");
        put("סיבוב במפה המוזיקלית", "A tour of the musical map",
                "جولة في الخريطة الموسيقية");
        put("מסלול מוזיקאי", "Musician path", "مسار الموسيقي");
        put("להקשיב לכלי ולמקאם", "Listen to instrument and maqam",
                "الاستماع إلى الآلة والمقام");

        // --- לימוד ---
        put("לימוד ערבית מהשירים", "Learn Arabic from songs",
                "تعلّم العربية من الأغاني");
        put("התקדמות לרמה הבאה", "Progress to next level", "التقدّم للمستوى التالي");
        put("מסלול לימוד מדורג", "Gradual learning path", "مسار تعلّم متدرّج");
        put("סיימתי את השיעור", "I finished the lesson", "أنهيت الدرس");
        put("תרגול מהשירים שלך", "Practice from your songs", "تدرّب من أغانيك");
        put("שורה מהשיר שמתנגן עכשיו, עם מילה חסרה — נחש אותה.",
                "A line from the playing song, one word missing — guess it.",
                "سطر من الأغنية الحالية، كلمة ناقصة — خمّنها.");
        put("◎ תרגול שמיעה", "◎ Listening practice", "◎ تدرّب استماع");
        put("מבחן מילים", "Word quiz", "اختبار كلمات");
        put("חזרה יומית על מילים", "Daily word review", "مراجعة كلمات يومية");
        put("עוד אין מילים שמורות. הקש על מילה בתעתיק כדי לשמור.",
                "No saved words yet. Tap a transliterated word to save it.",
                "لا كلمات محفوظة بعد. انقر كلمة في النقل الصوتي لحفظها.");
        put("ידעתי ✓", "I knew it ✓", "عرفتها ✓");
        put("עוד לא", "Not yet", "ليس بعد");
        put("חידון אותיות", "Letter quiz", "اختبار الحروف");
        put("האותיות", "The letters", "الحروف");
        put("ממיר תעתיק", "Transliteration converter", "محوّل النقل الصوتي");
        put("כתוב ערבית או עברית…", "Write Arabic or Hebrew…",
                "اكتب عربية أو عبرية…");
        put("המר", "Convert", "حوّل");
        put("נגן קודם שיר עם מילים, ואז חזור לתרגול",
                "Play a song with lyrics first, then return to practice",
                "شغّل أغنية بكلمات أولًا، ثم عد للتدرّب");
        put("איזו מילה חסרה?", "Which word is missing?", "ما الكلمة الناقصة؟");
        put("נכון! +5 נקודות", "Correct! +5 points", "صحيح! +5 نقاط");
        put("מתחיל", "Beginner", "مبتدئ");
        put("מאזין", "Listener", "مستمع");
        put("קורא תעתיק", "Transliteration reader", "قارئ النقل الصوتي");
        put("מבין שורות", "Line understander", "فاهم الأسطر");
        put("מכיר דיאלקטים", "Dialect knower", "عارف اللهجات");
        put("מוזיקאי", "Musician", "موسيقي");
        put("אלוף הטרב", "Tarab champion", "بطل الطرب");
        put("1 · האותיות הראשונות", "1 · First letters", "1 · الحروف الأولى");
        put("אליף עד ח׳א — קוראים שמות זמרים",
                "Alif to kha — reading singer names",
                "من الألف إلى الخاء — قراءة أسماء المطربين");
        put("2 · אותיות השמש", "2 · Sun letters", "2 · الحروف الشمسية");
        put("הטמעת ה״א הידיעה: אשמס, אסלאם",
                "Sun-letter assimilation: ash-shams, as-salam",
                "إدغام ال الشمسية: الشمس، السلام");
        put("3 · ד וז כמו ששרים", "3 · Dal and zay as sung",
                "3 · الدال والزاي كما تُغنّى");
        put("ض=ד, ظ=ז בכל מילה", "ض=dal, ظ=zay in every word",
                "ض=د، ظ=ز في كل كلمة");
        put("4 · מילות השיר", "4 · Song words", "4 · كلمات الأغنية");
        put("לב, לילה, שמש, ירח — מילים שחוזרות בכל שיר",
                "Heart, night, sun, moon — words in every song",
                "قلب، ليل، شمس، قمر — كلمات في كل أغنية");
        put("5 · דיאלקטים", "5 · Dialects", "5 · اللهجات");
        put("מצרי, לבנטיני, מפרצי ומגרבי באוזן",
                "Egyptian, Levantine, Gulf and Maghrebi by ear",
                "مصري وشامي وخليجي ومغاربي بالأذن");
        put("6 · שורה שלמה", "6 · A whole line", "6 · سطر كامل");
        put("קוראים שורה מתוזמנת בלי לעצור",
                "Reading a timed line without stopping",
                "قراءة سطر موقوت دون توقف");
        put("7 · טרמינולוגיית טרב", "7 · Tarab terms", "7 · مصطلحات الطرب");
        put("מקאם, מואל, קצידה, עוד וקאנון",
                "Maqam, mawwal, qasida, oud and qanun",
                "مقام، موال، قصيدة، عود وقانون");

        // --- הגדרות, כשר, סיסמה ---
        put("מצב כשר", "Kosher mode", "الوضع النقي");
        put("הסתר כפתור וידאו", "Hide video button", "إخفاء زر الفيديو");
        put("נעילה אוטומטית של וידאו", "Video auto-lock", "قفل الفيديو التلقائي");
        put("מיד ביציאה", "Immediately on exit", "فورًا عند الخروج");
        put("אחרי 5 דקות", "After 5 minutes", "بعد 5 دقائق");
        put("אחרי 15 דקות", "After 15 minutes", "بعد 15 دقيقة");
        put("אחרי 30 דקות", "After 30 minutes", "بعد 30 دقيقة");
        put("אף פעם", "Never", "أبدًا");
        put("שינוי סיסמה", "Change password", "تغيير كلمة السر");
        put("הגדרת סיסמה", "Set password", "تعيين كلمة سر");
        put("שאלת שחזור סיסמה: מוגדרת", "Password recovery question: set",
                "سؤال استعادة كلمة السر: مُعيّن");
        put("הגדר שאלת שחזור סיסמה", "Set password recovery question",
                "تعيين سؤال استعادة كلمة السر");
        put("נעילה חוזרת ביציאה מהנגן", "Relock when leaving player",
                "إعادة القفل عند مغادرة المشغّل");
        put("ניגון", "Playback", "التشغيل");
        put("איכות ניגון והורדה", "Playback and download quality",
                "جودة التشغيل والتنزيل");
        put("איכות הורדה (ברירת מחדל)", "Download quality (default)",
                "جودة التنزيل (افتراضي)");
        put("הורדות ב־WiFi בלבד", "Downloads on WiFi only",
                "التنزيل عبر WiFi فقط");
        put("חיסכון נתונים", "Data saver", "توفير البيانات");
        put("ניגון אוטומטי של הבא בתור", "Autoplay next in queue",
                "تشغيل تلقائي للتالي");
        put("תזמון שינה", "Sleep timer", "مؤقّت النوم");
        put("כבוי", "Off", "متوقف");
        put("15 דקות", "15 minutes", "15 دقيقة");
        put("30 דקות", "30 minutes", "30 دقيقة");
        put("45 דקות", "45 minutes", "45 دقيقة");
        put("60 דקות", "60 minutes", "60 دقيقة");
        put("תזמון שינה חכם", "Smart sleep timer", "مؤقّت نوم ذكي");
        put("לפי דקות בלבד", "Minutes only", "بالدقائق فقط");
        put("עצור בסוף השיר", "Stop at song end", "توقف في نهاية الأغنية");
        put("עצור בסוף התור/הפלייליסט", "Stop at queue/playlist end",
                "توقف في نهاية القائمة");
        put("מצב נגן", "Player mode", "وضع المشغّل");
        put("רגיל", "Regular", "عادي");
        put("במה", "Stage", "مسرح");
        put("נהיגה", "Driving", "قيادة");
        put("מראה ותעתיק", "Look and transliteration", "المظهر والنقل الصوتي");
        put("ערכה כהה", "Dark theme", "مظهر داكن");
        put("ערכת צבע", "Color theme", "لون المظهر");
        put("ירוק וזהב", "Green and gold", "أخضر وذهبي");
        put("כחול לילה", "Night blue", "أزرق ليلي");
        put("חול חם", "Warm sand", "رمل دافئ");
        put("סגול עמוק", "Deep purple", "بنفسجي عميق");
        put("צפיפות ממשק", "Interface density", "كثافة الواجهة");
        put("צפוף", "Compact", "مضغوط");
        put("מרווח", "Spacious", "واسع");
        put("גופן תעתיק", "Transliteration font", "خط النقل الصوتي");
        put("מודגש", "Bold", "عريض");
        put("סדר מסך הבית", "Home screen order", "ترتيب الشاشة الرئيسية");
        put("מיקסים ומצבי רוח קודם", "Mixes and moods first",
                "المزيجات والمزاجات أولًا");
        put("זמרים קודם", "Singers first", "المطربون أولًا");
        put("שירים מוכנים קודם", "Ready songs first", "الأغاني الجاهزة أولًا");
        put("גודל גופן הממשק", "Interface font size", "حجم خط الواجهة");
        put("ניגודיות גבוהה", "High contrast", "تباين عالٍ");
        put("שכבת ערבית בתעתיק", "Arabic layer in transliteration",
                "طبقة العربية في النقل الصوتي");
        put("שכבת משמעות בתעתיק", "Meaning layer in transliteration",
                "طبقة المعنى في النقل الصوتي");
        put("סיסמה", "Password", "كلمة السر");
        put("בחר סיסמה חדשה", "Choose a new password", "اختر كلمة سر جديدة");
        put("פתיחת מצב וידאו", "Open video mode", "فتح وضع الفيديو");
        put("הגדרת סיסמה למצב וידאו", "Set video mode password",
                "تعيين كلمة سر وضع الفيديو");
        put("הזן את הסיסמה שבחרת כדי לעבור לווידאו.",
                "Enter your password to switch to video.",
                "أدخل كلمة السر للانتقال إلى الفيديو.");
        put("בחר סיסמה. מעבר לווידאו ידרוש אותה מעכשיו.",
                "Choose a password. Video will require it from now on.",
                "اختر كلمة سر. سيطلبها الفيديو من الآن.");
        put("סיסמה של 4 תווים לפחות", "Password of at least 4 characters",
                "كلمة سر من 4 أحرف على الأقل");
        put("סיסמה שגויה", "Wrong password", "كلمة سر خاطئة");
        put("שכחתי סיסמה", "Forgot password", "نسيت كلمة السر");
        put("מצב וידאו ננעל אוטומטית", "Video mode auto-locked",
                "قُفل وضع الفيديو تلقائيًا");
        put("סיסמה חדשה", "New password", "كلمة سر جديدة");
        put("סיסמה חדשה למצב וידאו", "New video mode password",
                "كلمة سر جديدة لوضع الفيديو");
        put("הסיסמה אופסה ונשמרה", "Password reset and saved",
                "أُعيد تعيين كلمة السر وحُفظت");
        put("סיסמה נוכחית", "Current password", "كلمة السر الحالية");
        put("סיסמת מצב וידאו", "Video mode password", "كلمة سر وضع الفيديو");
        put("סיסמה נוכחית שגויה", "Current password is wrong",
                "كلمة السر الحالية خاطئة");
        put("הסיסמה נשמרה", "Password saved", "حُفظت كلمة السر");
        put("שחזור סיסמה", "Password recovery", "استعادة كلمة السر");
        put("תשובה", "Answer", "الإجابة");
        put("תשובה שגויה", "Wrong answer", "إجابة خاطئة");
        put("מלא שאלה ותשובה", "Fill question and answer", "املأ السؤال والإجابة");
        put("שאלת השחזור נשמרה", "Recovery question saved",
                "حُفظ سؤال الاستعادة");
        put("לא הוגדרה שאלת שחזור. אפשר להגדיר בהגדרות.",
                "No recovery question set. You can set one in Settings.",
                "لا يوجد سؤال استعادة. يمكنك تعيينه في الإعدادات.");
        put("אם תשכח את סיסמת הווידאו, תוכל לאפס אותה עם התשובה.",
                "If you forget the video password, reset it with the answer.",
                "إذا نسيت كلمة سر الفيديو، أعد تعيينها بالإجابة.");
        put("שאלת שחזור, למשל: שם העיר שגדלת בה",
                "Recovery question, e.g. the city you grew up in",
                "سؤال استعادة، مثل: المدينة التي نشأت فيها");
        put("תשובה (רק אתה יודע)", "Answer (only you know)", "الإجابة (أنت فقط تعرف)");

        // --- פרטיות, אחסון, גיבוי, על האפליקציה ---
        put("פרטיות ובטיחות", "Privacy and safety", "الخصوصية والأمان");
        put("נעילת אפליקציה: פעילה — שנה קוד או כבה",
                "App lock: on — change code or turn off",
                "قفل التطبيق: يعمل — غيّر الرمز أو أوقفه");
        put("הפעל נעילת אפליקציה", "Turn on app lock", "تشغيل قفل التطبيق");
        put("מצב אורח (לא שומר היסטוריה וחיפושים)",
                "Guest mode (saves no history or searches)",
                "وضع الضيف (لا يحفظ سجلًا ولا بحثًا)");
        put("מצב אורח פעיל: לא נשמרת היסטוריה",
                "Guest mode on: history is not saved",
                "وضع الضيف يعمل: لا يُحفظ السجل");
        put("מצב אורח כובה", "Guest mode off", "أُوقف وضع الضيف");
        put("מחיקת כל הנתונים מהמכשיר", "Delete all data from device",
                "حذف كل البيانات من الجهاز");
        put("מחיקת כל הנתונים", "Delete all data", "حذف كل البيانات");
        put("בטוח לגמרי?", "Completely sure?", "متأكد تمامًا؟");
        put("זו מחיקה מלאה וסופית מהמכשיר.",
                "This is a full, final deletion from the device.",
                "هذا حذف كامل ونهائي من الجهاز.");
        put("מחק הכול", "Delete everything", "احذف الكل");
        put("כל הנתונים נמחקו מהמכשיר", "All data deleted from device",
                "حُذفت كل البيانات من الجهاز");
        put("אחסון", "Storage", "التخزين");
        put("ניקוי מטמון", "Clear cache", "مسح الذاكرة المؤقتة");
        put("המטמון והיסטוריית החיפוש נוקו", "Cache and search history cleared",
                "مُسحت الذاكرة المؤقتة وسجل البحث");
        put("מחיקת כל קבצי האופליין", "Delete all offline files",
                "حذف كل ملفات دون اتصال");
        put("מחיקת אופליין", "Delete offline", "حذف دون اتصال");
        put("למחוק את כל הקבצים שיובאו למכשיר?",
                "Delete all files imported to the device?",
                "حذف كل الملفات المستوردة إلى الجهاز؟");
        put("גיבוי והעברה למכשיר חדש", "Backup and move to a new device",
                "نسخ احتياطي ونقل إلى جهاز جديد");
        put("ייצוא גיבוי", "Export backup", "تصدير النسخة الاحتياطية");
        put("על האפליקציה", "About the app", "حول التطبيق");
        put("בדוק עדכון גרסה מהאתר", "Check for update from site",
                "التحقق من تحديث من الموقع");
        put("בדיקת עדכון", "Update check", "التحقق من التحديث");
        put("בודק עדכון…", "Checking for update…", "جارٍ التحقق من التحديث…");
        put("פתח אתר", "Open site", "افتح الموقع");
        put("שתף יומן תקלה", "Share crash log", "مشاركة سجل الأعطال");
        put("מחק יומן", "Delete log", "حذف السجل");
        put("האפליקציה נסגרה בפעם הקודמת", "The app closed last time",
                "أُغلق التطبيق في المرة السابقة");
        put("הגיבוי נשמר (בלי סיסמה)", "Backup saved (without password)",
                "حُفظت النسخة الاحتياطية (بدون كلمة سر)");
        put("שמירת הגיבוי נכשלה", "Backup saving failed", "فشل حفظ النسخة الاحتياطية");
        put("זה לא קובץ גיבוי של shirarabic", "This is not a shirarabic backup file",
                "هذا ليس ملف نسخ احتياطي من shirarabic");
        put("ייבוא גיבוי", "Import backup", "استيراد النسخة الاحتياطية");
        put("ייבא", "Import", "استيراد");
        put("הייבוא נכשל", "Import failed", "فشل الاستيراد");
        put("מייבא…", "Importing…", "جارٍ الاستيراد…");
        put("האפליקציה נעולה. הזן את הקוד שבחרת.",
                "The app is locked. Enter your code.",
                "التطبيق مقفل. أدخل رمزك.");
        put("קוד נעילה", "Lock code", "رمز القفل");
        put("קוד נעילת אפליקציה", "App lock code", "رمز قفل التطبيق");
        put("קוד שגוי", "Wrong code", "رمز خاطئ");
        put("קוד נוכחי", "Current code", "الرمز الحالي");
        put("קוד חדש, 4 ספרות לפחות", "New code, at least 4 digits",
                "رمز جديد، 4 أرقام على الأقل");
        put("נעילת אפליקציה", "App lock", "قفل التطبيق");
        put("קוד נוכחי שגוי", "Current code is wrong", "الرمز الحالي خاطئ");
        put("קוד של 4 ספרות לפחות", "Code of at least 4 digits",
                "رمز من 4 أرقام على الأقل");
        put("נעילת האפליקציה הופעלה", "App lock turned on", "شُغّل قفل التطبيق");
        put("כבה נעילה", "Turn off lock", "إيقاف القفل");
        put("הנעילה כובתה", "Lock turned off", "أُوقف القفل");

        put("⏭ הבא", "⏭ Next", "⏭ التالي");
        put("נגן הבא בתור", "Play next in queue", "تشغيل التالي في القائمة");
        put("השיר כבר מתנגן", "Song is already playing", "الأغنية تُشغَّل أصلًا");
        put("+ סוף", "+ End", "+ النهاية");
        put("הוסף לסוף התור", "Add to end of queue", "أضف إلى نهاية القائمة");
        put("✦ תור חכם לפי טעם", "✦ Smart queue by taste",
                "✦ قائمة ذكية حسب ذوقك");
        put("תור חכם לפי הטעם שלך", "Smart queue by your taste",
                "قائمة ذكية حسب ذوقك");
        put("אין עדיין מספיק שירים לתור חכם",
                "Not enough songs yet for a smart queue",
                "لا توجد أغانٍ كافية بعد لقائمة ذكية");
        put("התור לומד מהדילוגים שלך: שיר שמדלגים עליו מוקדם יופיע פחות.",
                "The queue learns from your skips: early-skipped songs appear less.",
                "تتعلّم القائمة من تخطّياتك: الأغاني المتخطّاة مبكرًا تظهر أقل.");
        put("כרטיסיות מילים מהשיר", "Word flashcards from the song",
                "بطاقات كلمات من الأغنية");
        put("הקש על הכרטיס כדי לגלות את המשמעות.",
                "Tap the card to reveal the meaning.",
                "انقر البطاقة لإظهار المعنى.");
        put("עוד אין מילים לכרטיסיות. שמור מילה מהתעתיק או נגן שיר עם מילים.",
                "No words for flashcards yet. Save a word or play a song with lyrics.",
                "لا كلمات للبطاقات بعد. احفظ كلمة أو شغّل أغنية بكلمات.");
        put("♪ הגייה", "♪ Pronounce", "♪ النطق");
        put("הגייה בערבית לא זמינה במכשיר הזה",
                "Arabic pronunciation is not available on this device",
                "النطق بالعربية غير متاح على هذا الجهاز");
        put("הבא ›", "Next ›", "التالي ›");
        put("ערבב כרטיסיות", "Shuffle flashcards", "اخلط البطاقات");
        put("מבחן שבועי", "Weekly test", "اختبار أسبوعي");
        put("מבחן שבועי (10 שאלות)", "Weekly test (10 questions)",
                "اختبار أسبوعي (10 أسئلة)");
        put("הגיע זמן המבחן השבועי!", "Time for the weekly test!",
                "حان وقت الاختبار الأسبوعي!");
        put("סיום מבחן שבועי", "Weekly test finished", "انتهى الاختبار الأسبوعي");
        put("כל הכבוד! בונוס +20 נקודות", "Well done! Bonus +20 points",
                "أحسنت! مكافأة +20 نقطة");
        put("בוקר טוב", "Good morning", "صباح الخير");
        put("צהריים טובים", "Good afternoon", "نهارك سعيد");
        put("ערב טוב", "Good evening", "مساء الخير");
        put("לילה טוב", "Good night", "ليلة سعيدة");
        put("המשך בדיוק מהמקום", "Continue exactly where you left",
                "تابع من حيث توقفت بالضبط");
        put("הצעה יומית אחת בשבילך", "One daily suggestion for you",
                "اقتراح يومي واحد لك");
        put("נגן את ההצעה", "Play the suggestion", "شغّل الاقتراح");
        put("▶ המשך בדיוק מהמקום", "▶ Continue exactly where you left",
                "▶ تابع من حيث توقفت بالضبط");
        put("▶ נגן את ההצעה", "▶ Play the suggestion", "▶ شغّل الاقتراح");
        // --- 53.9: ממשק EN/AR לא נשאר בעברית ולא מתורגם
        // חלק־חלק משחית ("נעצר After השיר", "Show more
        // songs בספרייה", "הושלם at WiFi"): תיאורי TalkBack,
        // רמזי חיפוש, טוסטים, דיאלוגים והגדרות שהיו חסרים
        // במילון. ביטויים ספציפיים לפני הגנריים הקיימים,
        // אחרת " שירים" בולע את " שירים שכבר התנגנו". ---
        put("השיר הקודם בתור", "Previous song in queue", "الأغنية السابقة في القائمة");
        put("סגור מיני־נגן ועצור ניגון", "Close mini player and stop playback", "أغلق المشغّل المصغر وأوقف التشغيل");
        put("מיני־נגן. לחיצה לנגן, לחיצה ארוכה לסגירה ועצירת ניגון", "Mini player. Tap to open player, long press to close and stop playback", "مشغّل مصغر. اضغط لفتح المشغّل، واضغط مطولًا للإغلاق وإيقاف التشغيل");
        put("חזרה", "Back", "رجوع");
        put("השיר הסתיים", "The song ended", "انتهت الأغنية");
        put("נעצר אחרי השיר, כפי שביקשת", "Stopped after the song, as you asked", "توقف بعد الأغنية، كما طلبت");
        put("ההשהיה עצמה ביוטיוב הרשמית", "Pause itself is in the official YouTube", "الإيقاف نفسه في يوتيوب الرسمي");
        put("בכשר פותחים מהנגן בלחיצת ▶", "In kosher mode, open from the player with ▶", "في وضع كوشر افتح من المشغّل بزر ▶");
        put("קוד שגוי — נסה שוב", "Wrong code — try again", "رمز خاطئ — حاول مجددًا");
        put("מחפש גרסאות קצרות קיימות", "Searching for existing short versions", "نبحث عن نسخ قصيرة موجودة");
        put("השהה", "Pause", "إيقاف مؤقت");
        put("טוען", "Loading", "جارٍ التحميل");
        put("הצג עוד", "Show more", "اعرض المزيد");
        put("טוען עוד", "Loading more", "جارٍ تحميل المزيد");
        put("לשורה הנוכחית", "To current line", "إلى السطر الحالي");
        put("במצב אורח לא מייבאים גיבוי", "Backup is not imported in guest mode", "لا تُستورد النسخة الاحتياطية في وضع الضيف");
        put("זיהוי שמיעה לא זמין במכשיר הזה", "Speech recognition is not available on this device", "التعرف على الكلام غير متاح على هذا الجهاز");
        put("תיקון מהשמיעה", "Correction from listening", "تصحيح من الاستماع");
        put("החלף", "Replace", "استبدل");
        put("השיר התחלף — התיקון לא הוחל על שיר אחר", "The song changed — the correction was not applied to another song", "تغيرت الأغنية — لم يُطبق التصحيح على أغنية أخرى");
        put("המילים התעדכנו — נסה שוב את התיקון", "The lyrics updated — try the correction again", "تحدثت الكلمات — جرّب التصحيح مجددًا");
        put("השורה תוקנה מהשמיעה", "The line was corrected from listening", "صُحح السطر من الاستماع");
        put("שר את השורה בערבית", "Sing the line in Arabic", "غنِّ السطر بالعربية");
        put("התעתיק הצף נסגר", "Floating transliteration closed", "أُغلق النقل الصوتي العائم");
        put("תעתיק צף פעיל — ✕ עליו או לחיצה נוספת כאן סוגרים", "Floating transliteration is on — its ✕ or another tap here closes it", "النقل الصوتي العائم يعمل — زر ✕ عليه أو ضغطة أخرى هنا يغلقه");
        put("חפש שיר, זמר או שורה…", "Search a song, singer or line…", "ابحث عن أغنية أو مطرب أو سطر…");
        put("▶ רגיל · מעבר לכשר", "▶ Regular · switch to kosher", "▶ عادي · الانتقال إلى كوشر");
        put("לנקות חיפושים אחרונים?", "Clear recent searches?", "مسح عمليات البحث الأخيرة؟");
        put("גילוי", "Discovery", "اكتشاف");
        put("ערבוב", "Shuffle", "خلط");
        put("שמורים", "Saved", "المحفوظة");
        put("מצב אורח פעיל — כבה אותו בהגדרות כדי לשמור", "Guest mode is on — turn it off in settings to save", "وضع الضيف يعمل — أوقفه في الإعدادات للحفظ");
        put("נשמר — המילים יושלמו כשיהיה חיבור מתאים", "Saved — lyrics will complete when there is a suitable connection", "حُفظ — ستكتمل الكلمات عند توفر اتصال مناسب");
        put("נשמר: מילים ותעתיק בלי אינטרנט", "Saved: lyrics and transliteration offline", "حُفظ: الكلمات والنقل الصوتي دون اتصال");
        put("⬇ שמור ✓ · הסר מהשמורים", "⬇ Saved ✓ · remove from saved", "⬇ محفوظة ✓ · إزالة من المحفوظة");
        put("♥ במועדפים ✓ · הסר", "♥ In favorites ✓ · remove", "♥ في المفضلة ✓ · إزالة");
        put("♡ הוסף למועדפים", "♡ Add to favorites", "♡ أضف إلى المفضلة");
        put("מחפש…", "Searching…", "جارٍ البحث…");
        put("מציג תוצאות קודמות", "Showing previous results", "عرض النتائج السابقة");
        put("טעינת עוד נכשלה · אפשר לנסות שוב", "Loading more failed · you can try again", "فشل تحميل المزيد · يمكنك المحاولة مجددًا");
        put("לא נמצאו תוצאות לחיפוש הזה.", "No results for this search.", "لا نتائج لهذا البحث.");
        put("נסה שוב לטעון עוד תוצאות", "Try loading more results again", "حاول تحميل نتائج أخرى مجددًا");
        put("שם הרשימה", "Playlist name", "اسم القائمة");
        put("השם ריק או כבר קיים", "The name is empty or already exists", "الاسم فارغ أو موجود بالفعل");
        put("חפש שיר…", "Search a song…", "ابحث عن أغنية…");
        put("אין כאן שירים עדיין.", "No songs here yet.", "لا أغانٍ هنا بعد.");
        put("אין שירים שמתאימים לחיפוש בספרייה.", "No songs match the library search.", "لا أغانٍ تطابق بحث المكتبة.");
        put("נגן הכל", "Play all", "شغّل الكل");
        put("ערבב", "Shuffle", "اخلط");
        put("הוסף הכל לתור", "Add all to queue", "أضف الكل إلى القائمة");
        put("נקה היסטוריית האזנה", "Clear listening history", "امسح سجل الاستماع");
        put("לנקות היסטוריית האזנה?", "Clear listening history?", "مسح سجل الاستماع؟");
        put("נקה כפילויות במועדפים", "Remove duplicates in favorites", "احذف المكرر في المفضلة");
        put("הצג עוד שירים בספרייה", "Show more songs in library", "اعرض المزيد من أغاني المكتبة");
        put("חיפוש בתור", "Search in queue", "بحث في القائمة");
        put("נקה חיפוש בתור", "Clear queue search", "امسح بحث القائمة");
        put("ההמשך עורבב, השיר הנוכחי לא זז", "The rest was shuffled, the current song did not move", "خُلط الباقي، والأغنية الحالية لم تتحرك");
        put("ההמשך התהפך, השיר הנוכחי לא זז", "The rest was reversed, the current song did not move", "قُلب الباقي، والأغنية الحالية لم تتحرك");
        put("ההמשך סודר מהקצר לארוך", "The rest was sorted shortest first", "رُتب الباقي من الأقصر إلى الأطول");
        put("אין כפילויות בהמשך", "No duplicates in the rest", "لا مكرر في الباقي");
        put("↑ הזז למעלה", "↑ Move up", "↑ حرّك لأعلى");
        put("↓ הזז למטה", "↓ Move down", "↓ حرّك لأسفل");
        put("⤒ העבר לראש התור", "⤒ Move to top of queue", "⤒ انقل إلى أول القائمة");
        put("⤓ העבר לסוף התור", "⤓ Move to end of queue", "⤓ انقل إلى آخر القائمة");
        put("✕ הסר מהתור", "✕ Remove from queue", "✕ إزالة من القائمة");
        put("התור ריק", "The queue is empty", "القائمة فارغة");
        put("לנקות את התור?", "Clear the queue?", "مسح القائمة؟");
        put("השירים עצמם לא נמחקים.", "The songs themselves are not deleted.", "الأغاني نفسها لا تُحذف.");
        put("אין רשימה אחרת למזג לתוכה", "No other playlist to merge into", "لا قائمة أخرى للدمج فيها");
        put("הרשימה מוינה ונשמרה", "The playlist was sorted and saved", "رُتبت القائمة وحُفظت");
        put("אין כפילויות", "No duplicates", "لا مكرر");
        put("מחק רשימה?", "Delete playlist?", "حذف القائمة؟");
        put("עוד אין שירים שמורים באפליקציה. פתח שיר ולחץ ⬇.", "No songs saved in the app yet. Open a song and tap ⬇.", "لا أغانٍ محفوظة في التطبيق بعد. افتح أغنية واضغط ⬇.");
        put("בלי מילים שמורות עדיין", "No saved lyrics yet", "لا كلمات محفوظة بعد");
        put("הוסר מהשמורים באפליקציה", "Removed from saved in the app", "أُزيل من المحفوظة في التطبيق");
        put("למחוק את הקובץ?", "Delete the file?", "حذف الملف؟");
        put("לא ניתן להמשיך את הקובץ המקומי", "Cannot continue the local file", "لا يمكن متابعة الملف المحلي");
        put("במצב כשר השמע ביוטיוב הרשמית והתעתיק כאן. לחץ לפתיחה מההתחלה.", "In kosher mode the audio is in the official YouTube and the transliteration is here. Tap to open from the start.", "في وضع كوشر الصوت في يوتيوب الرسمي والنقل الصوتي هنا. اضغط للفتح من البداية.");
        put("▶ פתח ביוטיוב הרשמית", "▶ Open in official YouTube", "▶ افتح في يوتيوب الرسمي");
        put("הישאר בתעתיק", "Stay in transliteration", "ابقَ في النقل الصوتي");
        put("הניגון עצמו דורש חיבור.", "Playback itself needs a connection.", "التشغيل نفسه يحتاج اتصالًا.");
        put("נפתח בדיוק מהמקום", "Opened exactly from the place", "فُتح من المكان بالضبط");
        put("מהירות ביוטיוב הרשמית; התעתיק נשאר בזמן אמת", "Speed in the official YouTube; transliteration stays in real time", "السرعة في يوتيوب الرسمي؛ والنقل الصوتي يبقى في الوقت الحقيقي");
        put("♪ פתיח מוזיקלי…", "♪ Musical intro…", "♪ مقدمة موسيقية…");
        put("שמור במכשיר: מתנגן אופליין וגם כשהמסך כבוי.", "Saved on device: plays offline and with screen off.", "محفوظة على الجهاز: تُشغَّل دون اتصال ومع إطفاء الشاشة.");
        put("שמירת מילים ותעתיק לאופליין. ניגון דורש אינטרנט.", "Saving lyrics and transliteration offline. Playback needs internet.", "حفظ الكلمات والنقل الصوتي دون اتصال. التشغيل يحتاج إنترنت.");
        put("שומר ומשלים מילים לאופליין…", "Saving and completing lyrics offline…", "جارٍ الحفظ وإكمال الكلمات دون اتصال…");
        put("נשמר וממתין ל־WiFi להשלמת המילים", "Saved and waiting for WiFi to complete lyrics", "حُفظ وبانتظار WiFi لإكمال الكلمات");
        put("נשמר: מילים ותעתיק בלי אינטרנט · ניגון דורש אינטרנט", "Saved: lyrics and transliteration offline · playback needs internet", "حُفظ: الكلمات والنقل الصوتي دون اتصال · التشغيل يحتاج إنترنت");
        put("במכשיר הזה אין פאנל אקולייזר זמין לאפליקציה", "No equalizer panel is available to the app on this device", "لا لوحة معادل متاحة للتطبيق على هذا الجهاز");
        put("טיימר שינה כבוי", "Sleep timer off", "مؤقت النوم مطفأ");
        put("הנגינה תיעצר בסוף השיר הזה", "Playback will stop at the end of this song", "سيتوقف التشغيل في نهاية هذه الأغنية");
        put("בוטל — הניגון ימשיך כרגיל", "Cancelled — playback will continue as usual", "أُلغي — سيستمر التشغيل كالمعتاد");
        put("↩ חזור 3 שורות", "↩ Back 3 lines", "↩ رجوع 3 أسطر");
        put("⏩ דלג הקדמה", "⏩ Skip intro", "⏩ تخطَّ المقدمة");
        put("דילגנו הקדמה", "Skipped the intro", "تخطينا المقدمة");
        put("⏮ מקטע קודם", "⏮ Previous section", "⏮ المقطع السابق");
        put("מקטע הבא ⏭", "Next section ⏭", "المقطع التالي ⏭");
        put("ניקוד בתעתיק פעיל — כפי ששרים", "Nikud in transliteration on — as sung", "التشكيل في النقل الصوتي يعمل — كما يُغنّى");
        put("ניקוד בתעתיק כבוי", "Nikud in transliteration off", "التشكيل في النقل الصوتي مطفأ");
        put("+ הוסף לפלייליסט", "+ Add to playlist", "+ أضف إلى قائمة");
        put("השורה נשמרה באהובות", "The line was saved in favorites", "حُفظ السطر في المفضلة");
        put("השורה הוסרה מהאהובות", "The line was removed from favorites", "أُزيل السطر من المفضلة");
        put("הקרובה ביותר", "Nearest", "الأقرب");
        put("סנכרון −0.5 שנ׳", "Sync −0.5s", "مزامنة −0.5 ث");
        put("סנכרון +0.5 שנ׳", "Sync +0.5s", "مزامنة +0.5 ث");
        put("כוון סנכרון לשורה", "Adjust sync to line", "اضبط المزامنة على السطر");
        put("כיתוב חזק וקריא, גם באור חזק", "Strong readable captions, even in bright light", "ترجمة قوية مقروءة، حتى في ضوء ساطع");
        put("כיתוב רגיל", "Regular captions", "ترجمة عادية");
        put("מצב מיקוד: בלי עומס מול העיניים", "Focus mode: no clutter before your eyes", "وضع التركيز: بلا ازدحام أمام عينيك");
        put("חזרה לנגן המלא", "Back to full player", "رجوع إلى المشغّل الكامل");
        put("מצב במה: תעתיק גדול, המסך נשאר דלוק", "Stage mode: large transliteration, screen stays on", "وضع المسرح: نقل صوتي كبير، والشاشة تبقى مضيئة");
        put("איכות תמונה נשמרה במכשיר", "Image quality saved on device", "حُفظت جودة الصورة على الجهاز");
        put("↗ שיתוף שיר", "↗ Share song", "↗ مشاركة الأغنية");
        put("אפשרויות נגן", "Player options", "خيارات المشغّل");
        put("מספר שורה", "Line number", "رقم السطر");
        put("קפוץ", "Jump", "اقفز");
        put("מספר שורה לא תקין", "Invalid line number", "رقم سطر غير صالح");
        put("חפש", "Search", "ابحث");
        put("לא נמצאה שורה עם המילה הזאת", "No line with this word was found", "لم يُوجد سطر بهذه الكلمة");
        put("מילים שהדבקת · תזמון משוער", "Lyrics you pasted · estimated timing", "كلمات لصقتها · توقيت تقريبي");
        put("מילים שהדבקת", "Lyrics you pasted", "كلمات لصقتها");
        put("הרענון לא שמר את התיקון שלך — נשאר כפי שהיה", "The refresh did not keep your correction — it stayed as it was", "لم يحفظ التحديث تصحيحك — بقي كما كان");
        put("מחפש מילים…", "Searching lyrics…", "جارٍ البحث عن الكلمات…");
        put("שורה מוסתרת לתרגול", "Line hidden for practice", "سطر مخفي للتدرب");
        put("⧉ העתק שורה", "⧉ Copy line", "⧉ انسخ السطر");
        put("↻ כבה לולאה על שורה זו", "↻ Turn off loop on this line", "↻ أوقف التكرار على هذا السطر");
        put("שורה: העתקה, לולאה או מילה", "Line: copy, loop or word", "سطر: نسخ أو تكرار أو كلمة");
        put("השורה הועתקה", "The line was copied", "نُسخ السطر");
        put("השיר הזה עוד לא נמצא לביצוע ישיר — חפש אותו מהבית", "This song was not found yet for direct play — search it from home", "لم تُوجد هذه الأغنية بعد للتشغيل المباشر — ابحث عنها من الرئيسية");
        put("הנגן הרשמי לא הצליח לנגן — פתח את הנגן לנסות שוב", "The official player could not play — open the player to try again", "لم يستطع المشغّل الرسمي التشغيل — افتح المشغّل للمحاولة مجددًا");
        put("הנגן הרשמי לא הצליח לנגן", "The official player could not play", "لم يستطع المشغّل الرسمي التشغيل");
        put("אפשר לנסות שוב, לעבור לשיר הבא, או לפתוח ביוטיוב הרשמית בלחיצה מפורשת.", "You can try again, go to the next song, or open in the official YouTube with an explicit tap.", "يمكنك المحاولة مجددًا، أو الانتقال إلى الأغنية التالية، أو الفتح في يوتيوب الرسمي بضغطة صريحة.");
        put("פתח ביוטיוב הרשמית", "Open in official YouTube", "افتح في يوتيوب الرسمي");
        put("התעתיק מושהה כאן — ההשהיה עצמה ביוטיוב הרשמית", "Transliteration is paused here — pause itself is in the official YouTube", "النقل الصوتي موقوف هنا — الإيقاف نفسه في يوتيوب الرسمي");
        put("מצב אורח: לא קובעים סיסמה חדשה", "Guest mode: no new password is set", "وضع الضيف: لا تُعيَّن كلمة سر جديدة");
        put("אם יוטיוב הרשמית עדיין מנגנת, עצור אותה שם כדי שלא יישמעו שני שירים יחד", "If the official YouTube is still playing, stop it there so two songs do not play together", "إذا كان يوتيوب الرسمي ما زال يشغّل، أوقفه هناك حتى لا تُسمع أغنيتان معًا");
        put("זה הקובץ הראשון", "This is the first file", "هذا هو الملف الأول");
        put("חפש זמר…", "Search a singer…", "ابحث عن مطرب…");
        put("לא נמצאו שירים ברשימה הזאת", "No songs found in this playlist", "لا أغانٍ في هذه القائمة");
        put("לא נמצאו", "None found", "لا توجد نتائج");
        put("לא נטענו", "Not loaded", "لم تُحمَّل");
        put("לזמר הזה.", "for this singer.", "لهذا المطرب.");
        put("סיימתי את האתגר (+15 נק׳)", "I finished the challenge (+15 pts)", "أنهيت التحدي (+15 نقطة)");
        put("תרגול שמיעה — נגן קודם שיר עם מילים", "Listening practice — play a song with lyrics first", "تدرّب الاستماع — شغّل أغنية مع كلمات أولًا");
        put("הכתבת תעתיק — נגן קודם שיר עם מילים", "Transliteration dictation — play a song with lyrics first", "إملاء النطق — شغّل أغنية مع كلمات أولًا");
        put("בדוק את המשמעות, ואז ידעתי", "Check the meaning, then I knew it", "تحقق من المعنى، ثم عرفته");
        put("למחוק את המילה?", "Delete the word?", "حذف الكلمة؟");
        put("כתוב קודם את התעתיק", "Write the transliteration first", "اكتب النقل الصوتي أولًا");
        put("חיפוש הגדרות", "Settings search", "بحث الإعدادات");
        put("פחות אפשרויות כשר, פתוח", "Fewer kosher options, open", "خيارات كوشر أقل، مفتوح");
        put("עוד אפשרויות כשר, סגור", "More kosher options, closed", "خيارات كوشر أخرى، مغلق");
        put("נקה חיפוש הגדרות", "Clear settings search", "امسح بحث الإعدادات");
        put("אין הגדרה כזאת", "No such setting", "لا إعداد كهذا");
        put("נגן רגיל קודם, עם תמונות ווידאו. מצב כשר: שמע בלבד, בלי תמונות ובלי וידאו.", "Regular player first, with images and video. Kosher mode: audio only, no images and no video.", "المشغّل العادي أولًا، مع صور وفيديو. وضع كوشر: صوت فقط، بلا صور وبلا فيديو.");
        put("נגן רגיל קודם", "Regular player first", "المشغّل العادي أولًا");
        put("הנגן הרגיל פתוח קודם", "The regular player opens first", "المشغّل العادي يفتح أولًا");
        put("המצב הכשר פתוח קודם", "Kosher mode opens first", "وضع كوشر يفتح أولًا");
        put("איכות ניגון", "Playback quality", "جودة التشغيل");
        put("איכות הורדה ושמירה", "Download and save quality", "جودة التنزيل والحفظ");
        put("הגיית ג׳ / ג", "Pronunciation of ג׳ / ג", "نطق ג׳ / ג");
        put("אוטומטי לפי זמר", "Automatic by singer", "تلقائي حسب المطرب");
        put("מצרי: ג", "Egyptian: ג", "مصري: ג");
        put("לבנטיני: ג׳", "Levantine: ג׳", "شامي: ג׳");
        put("נגישות מוגברת: ניגודיות גבוהה, טקסט גדול, מרווח נוח", "Enhanced accessibility: high contrast, large text, comfortable spacing", "إمكانية وصول معززة: تباين عالٍ، نص كبير، تباعد مريح");
        put("סיסמה או קוד נעילה", "Password or lock code", "كلمة سر أو رمز قفل");
        put("יציאה ממצב אורח", "Exit guest mode", "الخروج من وضع الضيف");
        put("רגיל קודם עם תמונות ווידאו; גרסה כשרה עם שמע בלבד בלי תמונות.", "Regular first with images and video; kosher audio-only version with no images.", "العادي أولًا مع صور وفيديو؛ نسخة كوشر بالصوت فقط بلا صور.");
        put("נעילת אפליקציה: פעילה", "App lock: on", "قفل التطبيق: يعمل");
        put("מלא שאלה", "Fill in a question", "املأ سؤالًا");
        put("מלא תשובה", "Fill in an answer", "املأ جوابًا");
        put("לולאת שורה", "Line loop", "تكرار السطر");
        put("חזור 3", "Back 3", "رجوع 3");
        put("קפוץ לפזמון", "Jump to chorus", "اقفز إلى اللازمة");
        put("דלג הקדמה", "Skip intro", "تخطَّ المقدمة");
        put("מקטע קודם", "Previous section", "المقطع السابق");
        put("מקטע הבא", "Next section", "المقطع التالي");
        put("סמן A", "Mark A", "علّم A");
        put("סמן B", "Mark B", "علّم B");
        put("שורות אהובות", "Favorite lines", "الأسطر المفضلة");
        put("קפוץ לחלק", "Jump to part", "اقفز إلى جزء");
        put("כוון סנכרון", "Adjust sync", "اضبط المزامنة");
        put("הערה לשורה", "Note for line", "ملاحظة على السطر");
        put("סימנייה כאן", "Bookmark here", "علامة هنا");
        put("סמן שורה אהובה", "Mark favorite line", "علّم سطرًا مفضلًا");
        put("שורה אהובה:", "Favorite line:", "سطر مفضل:");
        put("גרסאות קצרות", "Short versions", "نسخ قصيرة");
        put("חפש מילים שוב", "Search lyrics again", "ابحث عن الكلمات مجددًا");
        // UI58.4: דיאלוג לולאת A-B אחד — אריח חי,
        // מצב, יעד לכל כפתור וסיבה לפני הקשה;
        // חלק־חלק כמו במסך (split על " · " במצב),
        // ולפני הביטויים הגנריים („ ב־“/„אחרי “/
        // „ · עוד “) שהיו אוכלים אותם. רק „כבויה“
        // הגנרי נשאר בסוף, אחרי ביטויי 58.3.
        // ביטויים ארוכים קודם: קצר („כבויה“/„מחכה“)
        // שהיה רץ לפניהם היה אוכל אותם.
        phrase("A צריך להיות לפני B ביותר"
                        + " משנייה אחת (B ב־",
                "A must be more than one second"
                        + " before B (B at ",
                "يجب أن يكون A قبل B بأكثر"
                        + " من ثانية واحدة (B عند ");
        phrase("B צריך להיות אחרי A ביותר"
                        + " משנייה אחת (A ב־",
                "B must be more than one second"
                        + " after A (A at ",
                "يجب أن يكون B بعد A بأكثر"
                        + " من ثانية واحدة (A عند ");
        put("◈ לולאת A-B", "◈ A-B loop", "◈ تكرار A-B");
        put("קפוץ ל-A", "Jump to A", "اقفز إلى A");
        put("נקה A", "Clear A", "مسح A");
        put("נקה B", "Clear B", "مسح B");
        phrase("לולאת A-B כבויה", "A-B loop off",
                "تكرار A-B متوقف");
        phrase("בהגעה ל-B חוזרים ל-A",
                "At B it returns to A",
                "عند B يعود إلى A");
        phrase("סמן B אחרי A ביותר משנייה אחת",
                "Mark B more than one second after A",
                "علّم B بعد A بأكثر من ثانية واحدة");
        phrase("סמן A לפני B ביותר משנייה אחת",
                "Mark A more than one second before B",
                "علّم A قبل B بأكثر من ثانية واحدة");
        phrase("A ו-B מסומנים אבל הלולאה לא פעילה",
                "A and B are marked but the loop"
                        + " is not on",
                "تم تحديد A وB لكن التكرار لا يعمل");
        phrase("B צריך להיות אחרי A ביותר משנייה אחת",
                "B must be more than one second after A",
                "يجب أن يكون B بعد A بأكثر"
                        + " من ثانية واحدة");
        phrase("אחר כך סמן B", "Then mark B",
                "ثم علّم B");
        phrase("אחר כך סמן A", "Then mark A",
                "ثم علّم A");
        phrase("הלולאה נשארת פעילה", "The loop stays on",
                "يبقى التكرار يعمل");
        phrase("הלולאה תהיה כבויה", "The loop will be off",
                "سيتوقف التكرار");
        put("אין A לקפוץ אליו", "No A to jump to",
                "لا يوجد A للقفز إليه");
        put("אין A לנקות", "No A to clear",
                "لا يوجد A لمسحه");
        put("אין B לנקות", "No B to clear",
                "لا يوجد B لمسحه");
        put("כבר נקי — אין A או B",
                "Already clear — no A or B",
                "نظيف بالفعل — لا A ولا B");
        phrase("מחיקת A ו-B", "Clear A and B",
                "مسح A وB");
        phrase("לולאת A-B פעילה", "A-B loop on",
                "تكرار A-B يعمل");
        phrase("לולאת A-B זמינה בנגן הרגיל"
                        + " או בקובץ מקומי",
                "A-B loop is available in the regular"
                        + " player or a local file",
                "تكرار A-B متاح في المشغّل العادي"
                        + " أو ملف محلي");
        phrase("סמן קודם את A", "Mark A first",
                "علّم A أولًا");
        phrase("סמן A בתחילת הקטע ו־B בסופו,"
                        + " והוא יחזור בלולאה",
                "Mark A at the start and B at the end;"
                        + " it will loop",
                "علّم A في البداية وB في النهاية"
                        + " وسيتكرر المقطع");
        phrase("סומן A ב־", "A marked at ",
                "تم تحديد A عند ");
        phrase("סומן B ב־", "B marked at ",
                "تم تحديد B عند ");
        phrase("A יסומן מחדש ב־",
                "A will be marked again at ",
                "سيُعلَّم A مجددًا عند ");
        phrase("B יסומן מחדש ב־",
                "B will be marked again at ",
                "سيُعلَّم B مجددًا عند ");
        phrase("A יסומן ב־", "A will be marked at ",
                "سيُعلَّم A عند ");
        phrase("B יסומן ב־", "B will be marked at ",
                "سيُعلَّم B عند ");
        phrase("קטע של ", "a segment of ",
                "مقطع مدته ");
        phrase(" עד B ב־", " until B at ",
                " حتى B عند ");
        phrase(" מ-A ב־", " from A at ",
                " من A عند ");
        phrase("קפיצה ל-A ב־", "Jump to A at ",
                "القفز إلى A عند ");
        phrase("מחיקת A ב־", "Clear A at ",
                "مسح A عند ");
        phrase("מחיקת B ב־", "Clear B at ",
                "مسح B عند ");
        phrase("A יישאר ב־", "A stays at ",
                "يبقى A عند ");
        phrase("B יישאר ב־", "B stays at ",
                "يبقى B عند ");
        phrase("עוד אין שורה נוכחית",
                "No current line yet",
                "لا سطر حالي بعد");
        phrase("מחכה ל-B", "waiting for B",
                "بانتظار B");
        phrase("מחכה ל-A", "waiting for A",
                "بانتظار A");
        phrase("תחילת השורה ", "line starts at ",
                "بداية السطر ");
        // UI59.0: דיאלוג שיתוף אחד — אריח חי, מצב,
        // תצוגה מדויקת ויעד לפני הקשה; חלק־חלק כמו
        // במסך (split על " · " במצב/יעד). ארוכים
        // קודם, לפני הקצרים שהם תחילית שלהם, והבלוק
        // כולו לפני הגנריים („שורה “ בסוף) ששוברים
        // ביטוי ארוך באמצע התרגום. גוף התצוגה עצמו
        // (שם שיר/שורה/קישור) לא עובר tr בכלל —
        // זה בדיוק הטקסט שיישלח.
        put("↗ שיתוף", "↗ Share", "↗ مشاركة");
        put("מה יישלח בדיוק",
                "Exactly what will be sent",
                "ما سيُرسل بالضبط");
        put("שיתוף שיר — שם השיר והקישור",
                "Share song — song name and link",
                "مشاركة الأغنية — اسم الأغنية والرابط");
        put("שיתוף שורה — השורה הנוכחית עם הזמן",
                "Share line — the current line"
                        + " with its time",
                "مشاركة السطر — السطر الحالي مع وقته");
        put("שיתוף לסטטוס — שורה קצרה לסטטוס",
                "Share to status — a short line"
                        + " for status",
                "مشاركة للحالة — سطر قصير للحالة");
        put("↗ שתף שורה", "↗ Share line",
                "↗ شارك السطر");
        put("↗ שתף לסטטוס", "↗ Share to status",
                "↗ شارك للحالة");
        phrase("התצוגה ממוסכת לתרגול, אבל השיתוף"
                        + " שולח את השורה המלאה",
                "The preview is masked for practice,"
                        + " but sharing sends the full"
                        + " line",
                "المعاينة مخفية للتدرب، لكن المشاركة"
                        + " ترسل السطر الكامل");
        phrase("יישלח בדיוק הטקסט שבתצוגה",
                "Exactly the text in the preview"
                        + " will be sent",
                "سيُرسل نص المعاينة بالضبط");
        phrase("הקישור פותח את השיר מההתחלה",
                "The link opens the song from"
                        + " the start",
                "الرابط يفتح الأغنية من البداية");
        phrase("הקישור פותח בשורה ",
                "The link opens at line ",
                "الرابط يفتح عند السطر ");
        phrase(" עם זמן רגע ההקשה",
                " with the time of the tap",
                " مع وقت الضغطة");
        phrase("טקסט קצר שאפשר לשים בסטטוס",
                "Short text you can put in a status",
                "نص قصير يمكن وضعه في الحالة");
        phrase("נפתח בוואטסאפ אם מותקן, אחרת"
                        + " בחירת אפליקציה",
                "Opens in WhatsApp if installed,"
                        + " otherwise an app chooser",
                "يُفتح في واتساب إن كان مثبتًا،"
                        + " وإلا اختيار تطبيق");
        phrase("הקישור לבדו בשורה האחרונה",
                "The link is alone on the last line",
                "الرابط وحده في السطر الأخير");
        phrase("מוסתר לתרגול — התצוגה ממוסכת",
                "Hidden for practice — the preview"
                        + " is masked",
                "مخفي للتدرب — المعاينة مخفية");
        phrase("אפשר לשתף את השיר בינתיים",
                "You can share the song meanwhile",
                "يمكن مشاركة الأغنية في هذه الأثناء");
        phrase("אפשר לשתף את השיר",
                "You can share the song",
                "يمكن مشاركة الأغنية");
        phrase("עוד אין מילים לשיר הזה",
                "No lyrics for this song yet",
                "لا كلمات لهذه الأغنية بعد");
        phrase("אין מילים עדיין",
                "No lyrics yet",
                "لا كلمات بعد");
        phrase("אין שורה נוכחית",
                "No current line",
                "لا سطر حالي");
        // מדויק לאריח בלבד: ביטוי קצר „אין מילים“
        // היה שובר ביטויים ארוכים קיימים בהמשך
        // („אין מילים לשיר הזה כרגע — …“)
        put("↗ שיתוף: אין מילים",
                "↗ Share: no lyrics",
                "↗ مشاركة: لا كلمات");
        phrase("↗ שיתוף: ", "↗ Share: ",
                "↗ مشاركة: ");
        // UI59.1: דיאלוג מילים ומקורות אחד — אריח
        // חי, מצב, תצוגה ויעד לפני הקשה; חלק־חלק
        // כמו במסך (split על " · " במצב/יעד).
        // ארוכים קודם, לפני הקצרים שהם תחילית
        // שלהם, והבלוק כולו לפני הגנריים („שורה “
        // בסוף) ששוברים ביטוי ארוך באמצע. גוף
        // התצוגה (תעתיק/ערבית של השורה) לא עובר
        // tr — רק כותרת השורה והזמן.
        put("א מילים ומקורות", "♪ Lyrics and sources",
                "♪ الكلمات والمصادر");
        put("מה אפשר לעשות עם המילים",
                "What you can do with the lyrics",
                "ما يمكن فعله بالكلمات");
        put("השורה הנוכחית", "Current line",
                "السطر الحالي");
        put("חיפוש מילים מחדש — כל המקורות לפי הסדר",
                "Search lyrics again — all sources"
                        + " in order",
                "البحث عن الكلمات مجددًا — كل"
                        + " المصادر بالترتيب");
        put("הדבקת מילים — ידנית, שורה בכל שורה",
                "Paste lyrics — manually, one line"
                        + " per line",
                "لصق الكلمات — يدويًا، سطرًا في"
                        + " كل سطر");
        put("זיהוי שמיעה מקומי — תיקון שורה מהקול שלך",
                "Local hearing recognition — fix a"
                        + " line with your voice",
                "تعرّف سمعي محلي — تصحيح سطر"
                        + " بصوتك");
        put("◉ זיהוי שמיעה מקומי",
                "◉ Local hearing recognition",
                "◉ تعرّف سمعي محلي");
        phrase("א מילים ומקורות: ",
                "♪ Lyrics and sources: ",
                "♪ الكلمات والمصادر: ");
        phrase("א מילים: מחפש…",
                "♪ Lyrics: searching…",
                "♪ الكلمات: جارٍ البحث…");
        phrase("א מילים: אין מילים",
                "♪ Lyrics: no lyrics",
                "♪ الكلمات: لا كلمات");
        phrase("א מילים: ", "♪ Lyrics: ",
                "♪ الكلمات: ");
        phrase("אין אינטרנט כרגע",
                "No internet right now",
                "لا يوجد إنترنت الآن");
        phrase("מחפש מילים אמינות…",
                "Searching for trustworthy lyrics…",
                "نبحث عن كلمات موثوقة…");
        phrase("בחר דרך להביא מילים",
                "Choose a way to get lyrics",
                "اختر طريقة لجلب الكلمات");
        phrase(" שורות", " lines", " أسطر");
        phrase("מתוזמן חלקית", "Partly timed",
                "موقّت جزئيًا");
        phrase("חלק בלי תזמון", "part untimed",
                "جزء بلا توقيت");
        phrase("חלק משוער", "part estimated",
                "جزء تقريبي");
        phrase("תזמון משוער", "Estimated timing",
                "توقيت تقريبي");
        phrase("בלי תזמון", "Untimed", "بلا توقيت");
        phrase("מתוזמן", "Timed", "موقّت");
        phrase("משוער", "Estimated", "تقريبي");
        phrase("חלקית", "Partly", "جزئيًا");
        phrase("החיפוש הנוכחי יתחיל מחדש",
                "The current search will restart",
                "سيبدأ البحث الحالي من جديد");
        phrase("יחפש מחדש בלי המטמון",
                "Searches again without the cache",
                "يبحث مجددًا بلا ذاكرة مؤقتة");
        phrase("כתוביות ערביות ביוטיוב"
                        + " ← מאגר מתוזמן ← תיאור",
                "Arabic captions on YouTube"
                        + " → timed database"
                        + " → description",
                "ترجمة عربية في يوتيوب"
                        + " ← قاعدة موقّتة ← وصف");
        phrase("מקורות נוספים מתמזגים אם נמצאו",
                "More sources are merged if found",
                "تُدمج مصادر أخرى إن وُجدت");
        phrase("אם לא יימצאו מילים אמינות,"
                        + " הנוכחיות נשארות",
                "If no trustworthy lyrics are"
                        + " found, the current ones stay",
                "إن لم توجد كلمات موثوقة تبقى"
                        + " الحالية");
        phrase("אם לא יימצאו מילים אמינות,"
                        + " השיר יישאר בלי מילים",
                "If no trustworthy lyrics are"
                        + " found, the song stays"
                        + " without lyrics",
                "إن لم توجد كلمات موثوقة تبقى"
                        + " الأغنية بلا كلمات");
        phrase("תיקון אישי לא יידרס",
                "Your correction will not be"
                        + " overwritten",
                "لن يُكتب فوق تصحيحك");
        phrase("באורח המילים יוצגו אבל לא יישמרו",
                "In guest mode the lyrics are shown"
                        + " but not saved",
                "في وضع الضيف تُعرض الكلمات"
                        + " ولا تُحفظ");
        phrase("ייפתח שדה להדבקת מילים בערבית,"
                        + " שורה בכל שורה",
                "Opens a field to paste Arabic"
                        + " lyrics, one line per line",
                "يُفتح حقل للصق الكلمات بالعربية،"
                        + " سطرًا في كل سطر");
        phrase("יחליף את המילים הנוכחיות"
                        + " ויישמר לשיר הזה",
                "Replaces the current lyrics and"
                        + " is saved for this song",
                "يستبدل الكلمات الحالية ويُحفظ"
                        + " لهذه الأغنية");
        phrase("המילים יישמרו לשיר הזה",
                "The lyrics will be saved for"
                        + " this song",
                "ستُحفظ الكلمات لهذه الأغنية");
        phrase("זמנים בשורות נשמרים, ובלי זמנים"
                        + " התזמון משוער",
                "Times in the lines are kept;"
                        + " without times the timing"
                        + " is estimated",
                "تُحفظ الأوقات في الأسطر، وبلا"
                        + " أوقات يكون التوقيت تقريبيًا");
        phrase("ייפתח זיהוי שמיעה של המכשיר"
                        + " עם העדפת אופליין",
                "Opens the device hearing"
                        + " recognition, preferring"
                        + " offline",
                "يُفتح تعرّف الجهاز السمعي مع"
                        + " تفضيل عدم الاتصال");
        phrase("שרים שורה בערבית",
                "Sing a line in Arabic",
                "غنِّ سطرًا بالعربية");
        phrase("השורה התואמת ביותר תוצע לתיקון",
                "The best-matching line will be"
                        + " offered for correction",
                "سيُعرض السطر الأقرب للتصحيح");
        phrase("לפני החלפה יוצג אישור",
                "A confirmation is shown before"
                        + " replacing",
                "يُعرض تأكيد قبل الاستبدال");
        phrase("אישור התיקון מראה את השורה",
                "The correction confirmation shows"
                        + " the line",
                "تأكيد التصحيح يُظهر السطر");
        phrase("באורח התיקון יוצג אבל לא יישמר",
                "In guest mode the correction is"
                        + " shown but not saved",
                "في وضع الضيف يُعرض التصحيح"
                        + " ولا يُحفظ");
        phrase("אפשר לבחור דרך אחרת",
                "You can choose another way",
                "يمكن اختيار طريقة أخرى");
        phrase("במצב אורח מילים שהודבקו לא נשמרות",
                "Pasted lyrics are not saved in"
                        + " guest mode",
                "لا تُحفظ الكلمات الملصقة في"
                        + " وضع الضيف");
        // UI59.2: דיאלוג גלה־מהשיר אחד — אריח חי,
        // מצב, תצוגת הבא־בתור ויעד לפני הקשה;
        // חלק־חלק כמו במסך (split על " · " במצב/
        // יעד). ארוכים קודם, לפני הקצרים שהם תחילית
        // שלהם; בלי ביטוי גנרי „הבא בתור“/„בתור “
        // שהיה שובר ביטויים ארוכים קיימים בהמשך
        // („אין שיר הבא בתור — …“) — רק בהקשר אריח/
        // מצב. שם השיר הבא בתצוגה לא עובר tr.
        put("◎ גלה מהשיר", "◎ Discover from this song",
                "◎ اكتشف من هذه الأغنية");
        put("מה אפשר לגלות מהשיר",
                "What you can discover from this song",
                "ما يمكن اكتشافه من هذه الأغنية");
        put("רדיו מהשיר — תור חדש מהשיר הזה",
                "Radio from this song — a new queue"
                        + " from this song",
                "راديو من الأغنية — قائمة جديدة"
                        + " من هذه الأغنية");
        put("שירים דומים — מתחת לנגן, בלי לעצור",
                "Similar songs — under the player,"
                        + " without stopping",
                "أغانٍ مشابهة — تحت المشغّل،"
                        + " بلا إيقاف");
        put("גרסאות קצרות — חיפוש גרסה קצרה קיימת",
                "Short versions — search for an"
                        + " existing short version",
                "نسخ قصيرة — البحث عن نسخة قصيرة"
                        + " موجودة");
        put("◎ רדיו מהשיר", "◎ Radio from this song",
                "◎ راديو من الأغنية");
        put("♫ שירים דומים", "♫ Similar songs",
                "♫ أغانٍ مشابهة");
        put("⏱ גרסאות קצרות לשיר",
                "⏱ Short versions of this song",
                "⏱ نسخ قصيرة لهذه الأغنية");
        put("שיר יחיד בתור", "Only song in queue",
                "الأغنية الوحيدة في القائمة");
        put("◎ גלה: שיר יחיד", "◎ Discover: only song",
                "◎ اكتشف: أغنية واحدة");
        put("◎ גלה: לא בתור",
                "◎ Discover: not in queue",
                "◎ اكتشف: ليست في القائمة");
        put("◎ גלה: אין אינטרנט",
                "◎ Discover: no internet",
                "◎ اكتشف: لا يوجد إنترنت");
        put("◎ גלה מהשיר: רדיו",
                "◎ Discover from this song: radio",
                "◎ اكتشف من هذه الأغنية: راديو");
        put("◎ גלה: ארוך", "◎ Discover: long",
                "◎ اكتشف: طويلة");
        put("הבא מראש התור",
                "Up next from the start of the queue",
                "التالي من بداية القائمة");
        put("הבא באקראי בערבוב",
                "Up next at random on shuffle",
                "التالي عشوائيًا في الخلط");
        put("אין שיר הבא בתור", "No next song in queue",
                "لا أغنية تالية في القائمة");
        put("ייבחר שיר אחר מהתור",
                "Another song will be picked"
                        + " from the queue",
                "ستُختار أغنية أخرى من القائمة");
        put("רדיו יבנה תור מהשיר הזה",
                "Radio will build a queue"
                        + " from this song",
                "سيبني الراديو قائمة من هذه الأغنية");
        phrase("◎ גלה מהשיר: בתור ",
                "◎ Discover from this song: in queue ",
                "◎ اكتشف من هذه الأغنية: في القائمة ");
        phrase("◎ גלה מהשיר: ",
                "◎ Discover from this song: ",
                "◎ اكتشف من هذه الأغنية: ");
        phrase("◎ גלה: ארוך · ",
                "◎ Discover: long · ",
                "◎ اكتشف: طويلة · ");
        phrase("◎ גלה: ", "◎ Discover: ",
                "◎ اكتشف: ");
        phrase("מקום בתור ", "Place in queue ",
                "المكان في القائمة ");
        phrase("· הבא בתור", "· Up next",
                "· التالي");
        phrase("הבא באקראי בערבוב",
                "Up next at random on shuffle",
                "التالي عشوائيًا في الخلط");
        phrase("הבא מראש התור",
                "Up next from the start of the queue",
                "التالي من بداية القائمة");
        phrase("שיר יחיד בתור · ",
                "Only song in queue · ",
                "الأغنية الوحيدة في القائمة · ");
        phrase(": שיר יחיד בתור",
                ": only song in queue",
                ": الأغنية الوحيدة في القائمة");
        phrase("השיר לא בתור הנוכחי",
                "This song is not in the current queue",
                "هذه الأغنية ليست في القائمة الحالية");
        phrase("אין תור כרגע", "No queue right now",
                "لا قائمة الآن");
        phrase("שיר ארוך", "Long song", "أغنية طويلة");
        phrase("רדיו ודומים", "Radio and similar",
                "راديو ومشابهة");
        phrase("דומים", "Similar", "مشابهة");
        phrase("גרסה קצרה", "Short version",
                "نسخة قصيرة");
        // בלי ביטוי גנרי „משך “ שהיה שובר ביטויים
        // ארוכים קיימים בהמשך („משך השיר לא ידוע
        // והסוף…“) — רק בהקשר מצב/אריח. „משך לא
        // ידוע“ כבר מדויק במילון.
        phrase("· משך לא ידוע", "· Length unknown",
                "· المدة غير معروفة");
        phrase("· משך ", "· Length ", "· المدة ");
        phrase(": משך ", ": length ", ": المدة ");
        phrase("באורח התור לא יישמר לפעם הבאה",
                "In guest mode the queue will not"
                        + " be saved for next time",
                "في وضع الضيف لن تُحفظ القائمة"
                        + " للمرة القادمة");
        phrase("יבנה תור חדש של עד 25 שירים קשורים",
                "Builds a new queue of up to 25"
                        + " related songs",
                "يبني قائمة جديدة من حتى 25"
                        + " أغنية مرتبطة");
        phrase("השיר הזה ראשון בתור החדש",
                "This song is first in the new queue",
                "هذه الأغنية أولى في القائمة الجديدة");
        phrase("התור הנוכחי של שיר אחד יוחלף",
                "The current one-song queue"
                        + " will be replaced",
                "ستُستبدل القائمة الحالية"
                        + " ذات الأغنية الواحدة");
        phrase("התור הנוכחי של ",
                "The current queue of ",
                "القائمة الحالية من ");
        phrase(" שירים יוחלף", " songs will be replaced",
                " أغانٍ ستُستبدل");
        phrase("אין תור נוכחי שיוחלף",
                "There is no current queue"
                        + " to replace",
                "لا قائمة حالية لاستبدالها");
        phrase("אם לא יימצאו שירים קשורים,"
                        + " התור הנוכחי נשאר",
                "If no related songs are found,"
                        + " the current queue stays",
                "إن لم توجد أغانٍ مرتبطة تبقى"
                        + " القائمة الحالية");
        phrase("באורח התור החדש לא יישמר"
                        + " לפעם הבאה",
                "In guest mode the new queue will"
                        + " not be saved for next time",
                "في وضع الضيف لن تُحفظ القائمة"
                        + " الجديدة للمرة القادمة");
        phrase("יוצגו עד 6 שירים קשורים מתחת לנגן",
                "Up to 6 related songs will show"
                        + " under the player",
                "ستظهر حتى 6 أغانٍ مرتبطة"
                        + " تحت المشغّل");
        phrase("השיר והתור לא משתנים",
                "The song and queue do not change",
                "الأغنية والقائمة لا تتغيران");
        phrase("יוצאים ממצב מיקוד כדי לראות אותם",
                "Leaves focus mode so you can"
                        + " see them",
                "يخرج من وضع التركيز لرؤيتها");
        phrase("ייפתח חיפוש גרסאות קצרות קיימות",
                "Opens a search for existing"
                        + " short versions",
                "يُفتح بحث عن نسخ قصيرة موجودة");
        phrase("השיר לא ארוך", "The song is not long",
                "الأغنية ليست طويلة");
        phrase("השיר ארוך", "The song is long",
                "الأغنية طويلة");
        phrase("החיפוש עדיין אפשרי",
                "Searching is still possible",
                "البحث ما زال ممكنًا");
        phrase("משך השיר לא ידוע",
                "The song length is unknown",
                "مدة الأغنية غير معروفة");
        phrase("עוזבים את הנגן לחיפוש",
                "Leaves the player for search",
                "يغادر المشغّل إلى البحث");
        phrase("התור לא משתנה",
                "The queue does not change",
                "القائمة لا تتغير");
        phrase("אפשר לסגור ולנסות שוב כשיש חיבור",
                "You can close and try again"
                        + " when connected",
                "يمكن الإغلاق والمحاولة مجددًا"
                        + " عند الاتصال");
        // UI59.3: דיאלוג שמירות־מהשיר אחד — אריח
        // חי, מצב, תצוגת מקום ויעד לפני הקשה;
        // חלק־חלק כמו במסך (split על " · " במצב/
        // יעד). ארוכים קודם, לפני הקצרים שהם
        // תחילית שלהם („סימניות בשיר (“ לפני
        // „סימניות “). שורת התעתיק בתצוגה לא
        // עוברת tr.
        put("⚑ שמירות מהשיר",
                "⚑ Saved from this song",
                "⚑ محفوظات من هذه الأغنية");
        put("מה אפשר לשמור מהשיר",
                "What you can save from this song",
                "ما يمكن حفظه من هذه الأغنية");
        put("המקום הנוכחי", "Current place",
                "المكان الحالي");
        put("סימנייה כאן — שמירת המקום הזה",
                "Bookmark here — save this place",
                "علامة هنا — حفظ هذا المكان");
        put("סימניות בשיר — רשימה וקפיצה",
                "Song bookmarks — list and jump",
                "علامات الأغنية — قائمة وقفز");
        put("סימנייה הבאה — קפיצה קדימה",
                "Next bookmark — jump forward",
                "العلامة التالية — قفز إلى الأمام");
        put("שורה אהובה — מסומנת ✓",
                "Favorite line — marked ✓",
                "سطر مفضل — مُعلَّم ✓");
        put("שורה אהובה — סימון המקום הזה",
                "Favorite line — mark this place",
                "سطر مفضل — تعليم هذا المكان");
        put("שורות אהובות — רשימה וקפיצה",
                "Favorite lines — list and jump",
                "الأسطر المفضلة — قائمة وقفز");
        put("הערה לשורה — עריכת ההערה הקיימת",
                "Line note — edit the existing note",
                "ملاحظة على السطر — تحرير"
                        + " الملاحظة الحالية");
        put("הערה לשורה — כתיבת הערה אישית",
                "Line note — write a personal note",
                "ملاحظة على السطر — كتابة"
                        + " ملاحظة شخصية");
        put("הערות בשיר — רשימה ועריכה",
                "Song notes — list and edit",
                "ملاحظات الأغنية — قائمة وتحرير");
        put("⚑ סימנייה כאן", "⚑ Bookmark here",
                "⚑ علامة هنا");
        put("♥ שורה אהובה ✓", "♥ Favorite line ✓",
                "♥ سطر مفضل ✓");
        put("✎ ערוך הערה לשורה",
                "✎ Edit line note",
                "✎ تحرير ملاحظة السطر");
        put("✎ הערה לשורה", "✎ Line note",
                "✎ ملاحظة على السطر");
        put("⚑ שמירות: אין עדיין",
                "⚑ Saved: none yet",
                "⚑ محفوظات: لا شيء بعد");
        put("⚑ שמירות: אורח", "⚑ Saved: guest",
                "⚑ محفوظات: ضيف");
        put("סימנייה אחת", "One bookmark",
                "علامة واحدة");
        put("שורה אהובה אחת", "One favorite line",
                "سطر مفضل واحد");
        put("הערה אחת", "One note", "ملاحظة واحدة");
        put("עוד אין שמירות בשיר הזה",
                "Nothing saved from this song yet",
                "لا محفوظات من هذه الأغنية بعد");
        put("באורח שמירות חדשות לא נשמרות",
                "In guest mode new saves are"
                        + " not kept",
                "في وضع الضيف لا تُحفظ"
                        + " محفوظات جديدة");
        put("רשימות וקפיצות עובדות גם באורח",
                "Lists and jumps work in"
                        + " guest mode too",
                "القوائم والقفز تعمل في"
                        + " وضع الضيف أيضًا");
        put("✎ יש הערה לשורה הזו",
                "✎ This line has a note",
                "✎ لهذا السطر ملاحظة");
        put("אפשר לשמור סימנייה לפי המקום הנוכחי",
                "You can save a bookmark at"
                        + " the current place",
                "يمكن حفظ علامة في المكان الحالي");
        phrase("⚑ שמירות מהשיר: ",
                "⚑ Saved from this song: ",
                "⚑ محفوظات من هذه الأغنية: ");
        phrase("⚑ שמירות: ", "⚑ Saved: ",
                "⚑ محفوظات: ");
        phrase("⚑ סימניות בשיר (",
                "⚑ Song bookmarks (",
                "⚑ علامات الأغنية (");
        phrase("⚑ סימנייה הבאה: ",
                "⚑ Next bookmark: ",
                "⚑ العلامة التالية: ");
        put("⚑ סימנייה הבאה", "⚑ Next bookmark",
                "⚑ العلامة التالية");
        phrase("♥ שורות אהובות (",
                "♥ Favorite lines (",
                "♥ الأسطر المفضلة (");
        phrase("✎ הערות בשיר (", "✎ Song notes (",
                "✎ ملاحظات الأغنية (");
        phrase("עוד אין סימניות בשיר הזה",
                "No bookmarks in this song yet",
                "لا علامات في هذه الأغنية بعد");
        phrase("עוד אין שורות אהובות בשיר הזה",
                "No favorite lines in this"
                        + " song yet",
                "لا أسطر مفضلة في هذه الأغنية بعد");
        phrase("עוד אין הערות בשיר הזה",
                "No notes in this song yet",
                "لا ملاحظات في هذه الأغنية بعد");
        phrase("סימניות ", "Bookmarks ", "علامات ");
        phrase("שורות אהובות ", "Favorite lines ",
                "أسطر مفضلة ");
        phrase("הערות ", "Notes ", "ملاحظات ");
        phrase(" · אורח", " · guest", " · ضيف");
        put("אורח", "guest", "ضيف");
        phrase("יישמר המקום הנוכחי",
                "The current place will be saved",
                "سيُحفظ المكان الحالي");
        phrase("סימנייה קרובה באותה שנייה תוחלף",
                "A nearby bookmark in the same"
                        + " second will be replaced",
                "ستُستبدل علامة قريبة في"
                        + " الثانية نفسها");
        phrase("הדיאלוג נשאר פתוח לקפיצה הבאה",
                "The dialog stays open for"
                        + " the next jump",
                "يبقى الحوار مفتوحًا للقفزة"
                        + " التالية");
        phrase("הדיאלוג נשאר פתוח",
                "The dialog stays open",
                "يبقى الحوار مفتوحًا");
        phrase("הרשימה תיפתח", "The list will open",
                "ستُفتح القائمة");
        phrase("הקשה קופצת בדיוק לשם",
                "A tap jumps exactly there",
                "النقر يقفز إلى هناك بالضبط");
        phrase("הקשה קופצת לשורה",
                "A tap jumps to the line",
                "النقر يقفز إلى السطر");
        phrase("עריכה ומחיקה עם ביטול",
                "Edit and delete with undo",
                "تحرير وحذف مع تراجع");
        phrase("מחיקה עם ביטול",
                "Delete with undo",
                "حذف مع تراجع");
        phrase("באורח עריכה ומחיקה לא נשמרות",
                "In guest mode edits and deletes"
                        + " are not kept",
                "في وضع الضيف لا تُحفظ"
                        + " التعديلات والحذف");
        phrase("באורח מחיקה לא נשמרת",
                "In guest mode deletes are"
                        + " not kept",
                "في وضع الضيف لا يُحفظ الحذف");
        phrase("ברשימה אפשר לשמור סימנייה כאן",
                "In the list you can save a"
                        + " bookmark here",
                "في القائمة يمكن حفظ علامة هنا");
        phrase("באורח שמירה חדשה לא נשמרת",
                "In guest mode a new save is"
                        + " not kept",
                "في وضع الضيف لا يُحفظ حفظ جديد");
        phrase("קפיצה לסימנייה ב־",
                "Jump to the bookmark at ",
                "قفز إلى العلامة عند ");
        phrase("הסימון יוסר מהמקום הזה",
                "The mark will be removed"
                        + " from this place",
                "ستُزال العلامة من هذا المكان");
        phrase("המקום הזה יסומן באהובות",
                "This place will be marked"
                        + " as favorite",
                "سيُعلَّم هذا المكان كمفضل");
        phrase("ברשימה אפשר לסמן את המקום הזה",
                "In the list you can mark"
                        + " this place",
                "في القائمة يمكن تعليم هذا المكان");
        phrase("באורח סימון חדש לא נשמר",
                "In guest mode a new mark is"
                        + " not kept",
                "في وضع الضيف لا تُحفظ علامة"
                        + " جديدة");
        phrase("ייפתח עורך ההערה הקיימת",
                "The existing note editor"
                        + " will open",
                "سيُفتح محرر الملاحظة الحالية");
        phrase("ייפתח עורך הערה אישית",
                "A personal note editor"
                        + " will open",
                "سيُفتح محرر ملاحظة شخصية");
        phrase("ריק מוחק את ההערה",
                "Empty deletes the note",
                "الفراغ يحذف الملاحظة");
        phrase("ההערה תופיע מתחת לשורה",
                "The note will show under"
                        + " the line",
                "ستظهر الملاحظة تحت السطر");
        phrase("אפשר לכתוב הערה לשורה הנוכחית",
                "You can write a note for"
                        + " the current line",
                "يمكن كتابة ملاحظة للسطر الحالي");
        phrase("באורח הערה חדשה לא נשמרת",
                "In guest mode a new note is"
                        + " not kept",
                "في وضع الضيف لا تُحفظ"
                        + " ملاحظة جديدة");
        // אותם חלקים גם בתוך מחרוזת מורכבת שלמה
        // (תווית אריח/יעד), לא רק כחלק מדויק
        phrase("באורח שמירות חדשות לא נשמרות",
                "In guest mode new saves are"
                        + " not kept",
                "في وضع الضيف لا تُحفظ"
                        + " محفوظات جديدة");
        phrase("רשימות וקפיצות עובדות גם באורח",
                "Lists and jumps work in"
                        + " guest mode too",
                "القوائم والقفز تعمل في"
                        + " وضع الضيف أيضًا");
        phrase("עוד אין שמירות בשיר הזה",
                "Nothing saved from this song yet",
                "لا محفوظات من هذه الأغنية بعد");
        phrase("במצב אורח סימניות לא נשמרות",
                "Bookmarks are not saved in"
                        + " guest mode",
                "لا تُحفظ العلامات في وضع الضيف");
        phrase("במצב אורח שורות אהובות לא נשמרות",
                "Favorite lines are not saved"
                        + " in guest mode",
                "لا تُحفظ الأسطر المفضلة في"
                        + " وضع الضيف");
        phrase("במצב אורח הערות לא נשמרות",
                "Notes are not saved in guest mode",
                "لا تُحفظ الملاحظات في وضع الضيف");
        phrase("אין סימנייה אחרי המקום הזה",
                "No bookmark after this place",
                "لا علامة بعد هذا المكان");
        phrase("✎ יש הערה לשורה הזו",
                "✎ This line has a note",
                "✎ لهذا السطر ملاحظة");
        phrase("♥ שורה אהובה ✓",
                "♥ Favorite line ✓",
                "♥ سطر مفضل ✓");
        phrase("סימנייה אחת", "One bookmark",
                "علامة واحدة");
        phrase("שורה אהובה אחת",
                "One favorite line",
                "سطر مفضل واحد");
        phrase("הערה אחת", "One note",
                "ملاحظة واحدة");
        // UI59.4: דיאלוג מועדפים/דירוג/רשימות אחד —
        // אריח חי, מצב, תצוגת שיר ויעד לפני הקשה;
        // חלק־חלק כמו במסך (split על " · " במצב/
        // יעד). ארוכים קודם, לפני הקצרים שהם
        // תחילית שלהם. שמות רשימות הם שמות משתמש
        // ולא עוברים tr.
        put("♥ מועדפים, דירוג ורשימות",
                "♥ Favorites, rating and playlists",
                "♥ المفضلة والتقييم والقوائم");
        put("מועדפים, דירוג ורשימות לשיר הזה",
                "Favorites, rating and playlists"
                        + " for this song",
                "المفضلة والتقييم والقوائم"
                        + " لهذه الأغنية");
        put("השיר הזה", "This song", "هذه الأغنية");
        put("רשימות — הוספה והסרה",
                "Playlists — add and remove",
                "القوائم — إضافة وإزالة");
        put("מועדפים — השיר שמור ✓",
                "Favorites — song saved ✓",
                "المفضلة — الأغنية محفوظة ✓");
        put("מועדפים — שמירת השיר",
                "Favorites — save this song",
                "المفضلة — حفظ هذه الأغنية");
        put("דירוג — הדירוג שלך ✓",
                "Rating — your rating ✓",
                "التقييم — تقييمك ✓");
        put("דירוג — בחירת כוכבים",
                "Rating — choose stars",
                "التقييم — اختيار النجوم");
        put("ניקוי דירוג — חזרה לבלי דירוג",
                "Clear rating — back to no rating",
                "مسح التقييم — عودة إلى بلا تقييم");
        put("רשימה חדשה — יצירה והוספת השיר",
                "New playlist — create and add"
                        + " this song",
                "قائمة جديدة — إنشاء وإضافة"
                        + " هذه الأغنية");
        put("פלייליסט — השיר בפנים ✓",
                "Playlist — song is in ✓",
                "قائمة — الأغنية فيها ✓");
        put("פלייליסט — הוספת השיר",
                "Playlist — add this song",
                "قائمة — إضافة هذه الأغنية");
        put("♥ במועדפים ✓ · הקשה מסירה",
                "♥ In favorites ✓ · tap removes",
                "♥ في المفضلة ✓ · النقر يزيل");
        put("הקשה מסירה", "Tap removes",
                "النقر يزيل");
        put("הקשה מוסיפה", "Tap adds",
                "النقر يضيف");
        put("＋ רשימה חדשה", "＋ New playlist",
                "＋ قائمة جديدة");
        put("השיר יתווסף אליה",
                "This song will be added to it",
                "ستُضاف هذه الأغنية إليها");
        put("הדירוג שלך ✓", "Your rating ✓",
                "تقييمك ✓");
        put("♥ מועדפים ודירוג: אין עדיין",
                "♥ Favorites and rating: none yet",
                "♥ المفضلة والتقييم: لا شيء بعد");
        put("♥ מועדפים ודירוג: אורח",
                "♥ Favorites and rating: guest",
                "♥ المفضلة والتقييم: ضيف");
        put("עוד לא במועדפים",
                "Not in favorites yet",
                "ليست في المفضلة بعد");
        put("לא דורג", "Not rated", "بلا تقييم");
        put("עוד אין פלייליסטים",
                "No playlists yet",
                "لا قوائم بعد");
        put("לא בפלייליסט", "Not in a playlist",
                "ليست في قائمة");
        put("פלייליסט אחד עם השיר",
                "One playlist with this song",
                "قائمة واحدة فيها هذه الأغنية");
        put("רשימה ריקה", "Empty playlist",
                "قائمة فارغة");
        put("שיר אחד ברשימה",
                "One song in the playlist",
                "أغنية واحدة في القائمة");
        put("השיר עוד לא בפלייליסט אחד",
                "This song is not in any"
                        + " playlist yet",
                "هذه الأغنية ليست في أي"
                        + " قائمة بعد");
        put("עוד אין פלייליסטים — אפשר ליצור"
                        + " רשימה חדשה",
                "No playlists yet — you can"
                        + " create a new one",
                "لا قوائم بعد — يمكن إنشاء"
                        + " قائمة جديدة");
        phrase("♥ מועדפים, דירוג ורשימות: ",
                "♥ Favorites, rating and"
                        + " playlists: ",
                "♥ المفضلة والتقييم والقوائم: ");
        phrase("♥ מועדפים ודירוג: ",
                "♥ Favorites and rating: ",
                "♥ المفضلة والتقييم: ");
        phrase("באורח שמירות אישיות לא נשמרות",
                "In guest mode personal saves"
                        + " are not kept",
                "في وضع الضيف لا تُحفظ"
                        + " المحفوظات الشخصية");
        phrase("קריאת המצב עובדת גם באורח",
                "Reading the state works in"
                        + " guest mode too",
                "قراءة الحالة تعمل في وضع"
                        + " الضيف أيضًا");
        phrase("השיר הזה לא נשמר במועדפים"
                        + " וברשימות",
                "This song is not saved in"
                        + " favorites and playlists",
                "هذه الأغنية لا تُحفظ في"
                        + " المفضلة والقوائم");
        phrase("במצב אורח מועדפים לא נשמרים",
                "Favorites are not saved in"
                        + " guest mode",
                "لا تُحفظ المفضلة في وضع الضيف");
        phrase("במצב אורח רשימות לא נשמרות",
                "Playlists are not saved in"
                        + " guest mode",
                "لا تُحفظ القوائم في وضع الضيف");
        phrase("זה כבר הדירוג שלך",
                "That is already your rating",
                "هذا هو تقييمك الحالي");
        phrase("השיר יוסר מהמועדפים",
                "The song will be removed"
                        + " from favorites",
                "ستُزال الأغنية من المفضلة");
        phrase("השיר יישמר במועדפים",
                "The song will be saved"
                        + " in favorites",
                "ستُحفظ الأغنية في المفضلة");
        phrase("הדירוג יהיה ",
                "The rating will be ",
                "سيكون التقييم ");
        phrase("משפיע על מיקס וגילוי",
                "Affects mix and discovery",
                "يؤثر في المزيج والاكتشاف");
        phrase("הכוכבים ", "The stars ",
                "النجوم ");
        phrase(" יימחקו", " will be deleted",
                " ستُمسح");
        phrase("אפשר לדרג שוב מיד",
                "You can rate again right away",
                "يمكن التقييم مجددًا فورًا");
        phrase("ייפתח שם לרשימה הראשונה",
                "A name field for the first"
                        + " playlist will open",
                "سيُفتح حقل اسم للقائمة الأولى");
        phrase("ייפתח שם לרשימה חדשה",
                "A name field for a new"
                        + " playlist will open",
                "سيُفتح حقل اسم لقائمة جديدة");
        phrase("השיר יתווסף אליה מיד",
                "This song will be added to it"
                        + " right away",
                "ستُضاف هذه الأغنية إليها فورًا");
        phrase("השיר יוסר מהרשימה הזו",
                "The song will be removed"
                        + " from this playlist",
                "ستُزال الأغنية من هذه القائمة");
        phrase("השיר יתווסף לרשימה הזו",
                "The song will be added"
                        + " to this playlist",
                "ستُضاف الأغنية إلى هذه القائمة");
        phrase("הדיאלוג נשאר פתוח ואפשר"
                        + " להחזיר מיד",
                "The dialog stays open and you"
                        + " can undo right away",
                "يبقى الحوار مفتوحًا ويمكن"
                        + " التراجع فورًا");
        phrase("הקשה על כוכב אחר משנה מיד",
                "Tapping another star changes"
                        + " it right away",
                "النقر على نجمة أخرى يغيّره"
                        + " فورًا");
        phrase("הקשה על כוכבים מדרגת מיד",
                "Tapping stars rates right away",
                "النقر على النجوم يقيّم فورًا");
        phrase("אפשר ליצור רשימה חדשה"
                        + " והשיר יתווסף אליה",
                "You can create a new playlist"
                        + " and this song will be"
                        + " added to it",
                "يمكن إنشاء قائمة جديدة"
                        + " وستُضاف هذه الأغنية إليها");
        phrase("הקשה על רשימה מוסיפה או"
                        + " מסירה את השיר",
                "Tapping a playlist adds or"
                        + " removes this song",
                "النقر على قائمة يضيف هذه"
                        + " الأغنية أو يزيلها");
        phrase(" פלייליסטים עם השיר",
                " playlists with this song",
                " قوائم فيها هذه الأغنية");
        phrase(" שירים ברשימה",
                " songs in the playlist",
                " أغانٍ في القائمة");
        phrase("רשימות ", "Playlists ",
                "قوائم ");
        phrase("עוד לא דירגת את השיר הזה",
                "You have not rated this song yet",
                "لم تقيّم هذه الأغنية بعد");
        phrase("במצב אורח דירוג לא נשמר",
                "Ratings are not saved in"
                        + " guest mode",
                "لا يُحفظ التقييم في وضع الضيف");
        phrase("הדירוג שלך ✓", "Your rating ✓",
                "تقييمك ✓");
        phrase("＋ רשימה חדשה", "＋ New playlist",
                "＋ قائمة جديدة");
        phrase("השיר יתווסף אליה",
                "This song will be added to it",
                "ستُضاف هذه الأغنية إليها");
        phrase("השיר עוד לא בפלייליסט אחד",
                "This song is not in any"
                        + " playlist yet",
                "هذه الأغنية ليست في أي"
                        + " قائمة بعد");
        phrase("במועדפים ✓", "In favorites ✓",
                "في المفضلة ✓");
        phrase("עוד לא במועדפים",
                "Not in favorites yet",
                "ليست في المفضلة بعد");
        phrase("לא דורג", "not rated",
                "بلا تقييم");
        phrase("עוד אין פלייליסטים",
                "No playlists yet",
                "لا قوائم بعد");
        phrase("לא בפלייליסט",
                "Not in a playlist",
                "ليست في قائمة");
        phrase("פלייליסט אחד עם השיר",
                "One playlist with this song",
                "قائمة واحدة فيها هذه الأغنية");
        phrase("הקשה מסירה", "Tap removes",
                "النقر يزيل");
        phrase("הקשה מוסיפה", "Tap adds",
                "النقر يضيف");
        // UI59.6: ביטויי תור ארוכים וספציפיים
        // לפני הגנריים („ שירים“/„ בתור“/
        // „ כפילויות“) ששוברים אותם באמצע;
        // הביטויים הקצרים של התור נשארים בסוף,
        // אחרי חזרה־וערבוב ועצור־אחרי.
        phrase("☰ השירים בתור (",
                "☰ Songs in the queue (",
                "☰ أغانٍ في القائمة (");
        phrase("השיר הנוכחי לא בתור — ",
                "The current song is not in the queue — ",
                "الأغنية الحالية ليست في القائمة — ");
        phrase("השיר הנוכחי לא בתור",
                "The current song is not in the queue",
                "الأغنية الحالية ليست في القائمة");
        phrase("השיר הנוכחי בתור — ",
                "The current song in the queue — ",
                "الأغنية الحالية في القائمة — ");
        phrase(" שירים יישמרו ברשימה חדשה, בלי כפילויות",
                " songs will be saved in a new playlist, without duplicates",
                " أغانٍ ستُحفظ في قائمة جديدة، دون تكرار");
        phrase(" כפילויות יוסרו מההמשך",
                " duplicates will be removed from what is next",
                " تكرارات ستُزال مما يلي");
        phrase(" שירים שכבר התנגנו יוסרו",
                " already-played songs will be removed",
                " أغانٍ تم تشغيلها ستُزال");
        phrase(" שירים בהמשך",
                " songs after this",
                " أغانٍ بعد هذا");
        phrase(" שירים כבר התנגנו",
                " songs already played",
                " أغانٍ تم تشغيلها");
        phrase("אפשר להוסיף שירים או לפתוח את התור המלא בספרייה",
                "You can add songs or open the full queue in the library",
                "يمكنك إضافة أغانٍ أو فتح القائمة الكاملة في المكتبة");
        phrase("ההמשך יתערבב",
                "What is next will be shuffled",
                "سيُخلط ما يلي");
        phrase("סדר ההמשך יתהפך",
                "The order of what is next will be reversed",
                "سيُعكس ترتيب ما يلي");
        phrase("השיר הנוכחי ומה שכבר התנגן לא זזים",
                "The current song and what already played do not move",
                "الأغنية الحالية وما تم تشغيله لا يتحركان");
        phrase(") · לא בתור",
                ") · not in queue",
                ") · ليست في القائمة");
        phrase("✂ נקה כפילויות בהמשך (",
                "✂ Remove duplicates ahead (",
                "✂ امسح التكرارات في التالي (");
        phrase("באורח שינויי התור עובדים עכשיו ולא נשמרים לפעם הבאה",
                "In guest mode queue changes work now and are not saved for next time",
                "في وضع الضيف تغييرات القائمة تعمل الآن ولا تُحفظ للمرة التالية");
        phrase("קריאת התור וקפיצה עובדות גם באורח",
                "Reading the queue and jumping work in guest mode too",
                "قراءة القائمة والقفز يعملان في وضع الضيف أيضًا");
        phrase("הדיאלוג נשאר פתוח ואפשר לבטל כאן",
                "The dialog stays open and you can undo here",
                "يبقى الحوار مفتوحًا ويمكنك التراجع هنا");
        phrase("ההמשך יסודר מהקצר לארוך",
                "What is next will be sorted shortest first",
                "سيُرتب ما يلي من الأقصر إلى الأطول");
        phrase("משך לא ידוע בסוף",
                "Unknown length at the end",
                "المدة غير المعروفة في النهاية");
        phrase("חזרה על התור פעילה",
                "Repeat queue is on",
                "تكرار القائمة يعمل");
        phrase("ייפתח התור המלא בספרייה, עם חיפוש בתור והזזת שירים למעלה ולמטה",
                "The full queue will open in the library, with queue search and moving songs up and down",
                "ستُفتح القائمة الكاملة في المكتبة، مع بحث في القائمة ونقل الأغاني لأعلى وأسفل");
        // UI59.5: דיאלוג הורדה ושמירה אחד —
        // אריח חי, מצב, תצוגה ויעד לפני הקשה;
        // חלק־חלק כמו במסך (split על " · "
        // במצב/יעד). ארוכים קודם, לפני הקצרים
        // שהם תחילית שלהם.
        put("הורדה ושמירה לשיר הזה",
                "Download and save for this song",
                "التنزيل والحفظ لهذه الأغنية");
        put("שמירה באפליקציה — שיר, מילים ותעתיק",
                "Save in the app — song, lyrics and transliteration",
                "الحفظ في التطبيق — الأغنية والكلمات والنقل الصوتي");
        put("שמירה באפליקציה — השיר שמור ✓",
                "Save in the app — song saved ✓",
                "الحفظ في التطبيق — الأغنية محفوظة ✓");
        put("שמירה באפליקציה — משלים מילים",
                "Save in the app — completing lyrics",
                "الحفظ في التطبيق — إكمال الكلمات");
        put("שמירה באפליקציה — קובץ מקומי",
                "Save in the app — local file",
                "الحفظ في التطبيق — ملف محلي");
        put("ספריית שמורים — שירים וקבצים",
                "Saved library — songs and files",
                "مكتبة المحفوظة — أغانٍ وملفات");
        put("קובץ שמע שלי — שמירה מהמכשיר",
                "My audio file — save from device",
                "ملف الصوت الخاص بي — الحفظ من الجهاز");
        put("⬇ הורדה: ממתין למילים",
                "⬇ Download: waiting for lyrics",
                "⬇ تنزيل: بانتظار الكلمات");
        put("⬇ הורדה: משלים מילים",
                "⬇ Download: completing lyrics",
                "⬇ تنزيل: إكمال الكلمات");
        put("⬇ הורדה: עוד לא שמור",
                "⬇ Download: not saved yet",
                "⬇ تنزيل: لم يُحفظ بعد");
        put("⬇ הורדה: שמור ✓",
                "⬇ Download: saved ✓",
                "⬇ تنزيل: محفوظ ✓");
        put("⬇ הורדה: מקומי ✓",
                "⬇ Download: local ✓",
                "⬇ تنزيل: محلي ✓");
        put("⬇ הורדה: אורח",
                "⬇ Download: guest",
                "⬇ تنزيل: ضيف");
        put("⬇ שמור שיר, מילים ותעתיק באפליקציה",
                "⬇ Save song, lyrics and transliteration in the app",
                "⬇ احفظ الأغنية والكلمات والنقل الصوتي في التطبيق");
        put("⬇ שמור באפליקציה ✓",
                "⬇ Saved in the app ✓",
                "⬇ محفوظ في التطبيق ✓");
        put("◐ ממתין להשלמת המילים",
                "◐ Waiting to complete lyrics",
                "◐ بانتظار إكمال الكلمات");
        phrase("◐ ממתין להשלמת המילים",
                "◐ Waiting to complete lyrics",
                "◐ بانتظار إكمال الكلمات");
        put("הקשה מסירה מהשמורים",
                "Tap removes from saved",
                "النقر يزيل من المحفوظة");
        phrase("הקשה מסירה מהשמורים",
                "Tap removes from saved",
                "النقر يزيل من المحفوظة");
        put("איכות מרבית וטעינה מראש",
                "Highest quality and preloading",
                "أعلى جودة وتحميل مسبق");
        phrase("איכות מרבית וטעינה מראש",
                "Highest quality and preloading",
                "أعلى جودة وتحميل مسبق");
        put("איזון איכות וחיסכון",
                "Balance of quality and saving",
                "توازن بين الجودة والتوفير");
        phrase("איזון איכות וחיסכון",
                "Balance of quality and saving",
                "توازن بين الجودة والتوفير");
        put("מילים ותעתיק בלבד",
                "Lyrics and transliteration only",
                "الكلمات والنقل الصوتي فقط");
        phrase("מילים ותעתיק בלבד",
                "Lyrics and transliteration only",
                "الكلمات والنقل الصوتي فقط");
        put("השלמה רק ב־WiFi",
                "Completing only on WiFi",
                "الإكمال على WiFi فقط");
        phrase("השלמה רק ב־WiFi",
                "Completing only on WiFi",
                "الإكمال على WiFi فقط");
        put("השלמה בכל רשת",
                "Completing on any network",
                "الإكمال على أي شبكة");
        phrase("השלמה בכל רשת",
                "Completing on any network",
                "الإكمال على أي شبكة");
        put("השלמת מילים וטעינה מראש גם בנתונים סלולריים",
                "Completing lyrics and preloading also on mobile data",
                "إكمال الكلمات والتحميل المسبق على بيانات الهاتف أيضًا");
        phrase("השלמת מילים וטעינה מראש גם בנתונים סלולריים",
                "Completing lyrics and preloading also on mobile data",
                "إكمال الكلمات والتحميل المسبق على بيانات الهاتف أيضًا");
        put("השלמת מילים וטעינה מראש רק ב־WiFi",
                "Completing lyrics and preloading only on WiFi",
                "إكمال الكلمات والتحميل المسبق على WiFi فقط");
        phrase("השלמת מילים וטעינה מראש רק ב־WiFi",
                "Completing lyrics and preloading only on WiFi",
                "إكمال الكلمات والتحميل المسبق على WiFi فقط");
        put("בלי WiFi השמירה ממתינה",
                "Without WiFi saving waits",
                "دون WiFi ينتظر الحفظ");
        phrase("בלי WiFi השמירה ממתינה",
                "Without WiFi saving waits",
                "دون WiFi ينتظر الحفظ");
        put("עלול לצרוך נתונים",
                "May use mobile data",
                "قد يستهلك بيانات الهاتف");
        phrase("עלול לצרוך נתונים",
                "May use mobile data",
                "قد يستهلك بيانات الهاتف");
        put("גם בנתונים סלולריים",
                "Also on mobile data",
                "على بيانات الهاتف أيضًا");
        phrase("גם בנתונים סלולריים",
                "Also on mobile data",
                "على بيانات الهاتف أيضًا");
        put("חיסכון בנתונים",
                "Data saving",
                "توفير البيانات");
        phrase("חיסכון בנתונים",
                "Data saving",
                "توفير البيانات");
        put("איזון בין איכות לחיסכון",
                "Balance between quality and saving",
                "توازن بين الجودة والتوفير");
        phrase("איזון בין איכות לחיסכון",
                "Balance between quality and saving",
                "توازن بين الجودة والتوفير");
        put("בלי טעינה מוקדמת של מילות השיר הבא",
                "No preloading of the next song's lyrics",
                "بلا تحميل مسبق لكلمات الأغنية التالية");
        phrase("בלי טעינה מוקדמת של מילות השיר הבא",
                "No preloading of the next song's lyrics",
                "بلا تحميل مسبق لكلمات الأغنية التالية");
        put("מילות השיר הבא נטענות מראש כשמותר ברשת",
                "Next song's lyrics preload when the network allows",
                "تُحمَّل كلمات الأغنية التالية مسبقًا عندما تسمح الشبكة");
        phrase("מילות השיר הבא נטענות מראש כשמותר ברשת",
                "Next song's lyrics preload when the network allows",
                "تُحمَّل كلمات الأغنية التالية مسبقًا عندما تسمح الشبكة");
        put("איכות מרבית",
                "Highest quality",
                "أعلى جودة");
        phrase("איכות מרבית",
                "Highest quality",
                "أعلى جودة");
        put("מילים ותעתיק",
                "Lyrics and transliteration",
                "الكلمات والنقل الصوتي");
        phrase("מילים ותעתיק",
                "Lyrics and transliteration",
                "الكلمات والنقل الصوتي");
        put("האיכות חלה על שמירה וטעינה מראש",
                "Quality applies to saving and preloading",
                "الجودة تنطبق على الحفظ والتحميل المسبق");
        phrase("האיכות חלה על שמירה וטעינה מראש",
                "Quality applies to saving and preloading",
                "الجودة تنطبق على الحفظ والتحميل المسبق");
        put("לא מורידה שמע מיוטיוב",
                "Does not download YouTube audio",
                "لا تنزّل صوت يوتيوب");
        phrase("לא מורידה שמע מיוטיוב",
                "Does not download YouTube audio",
                "لا تنزّل صوت يوتيوب");
        put("באורח זו העדפה שנשמרת",
                "In guest mode this preference is kept",
                "في وضع الضيف يُحفظ هذا التفضيل");
        phrase("באורח זו העדפה שנשמרת",
                "In guest mode this preference is kept",
                "في وضع الضيف يُحفظ هذا التفضيل");
        put("ייפתחו השמורים בספרייה",
                "Saved items will open in the library",
                "ستُفتح المحفوظة في المكتبة");
        phrase("ייפתחו השמורים בספרייה",
                "Saved items will open in the library",
                "ستُفتح المحفوظة في المكتبة");
        put("הדיאלוג ייסגר",
                "The dialog will close",
                "سيُغلق الحوار");
        phrase("הדיאלוג ייסגר",
                "The dialog will close",
                "سيُغلق الحوار");
        put("ייפתח בוחר קבצים מהמכשיר",
                "A file picker from the device will open",
                "سيُفتح منتقي ملفات من الجهاز");
        phrase("ייפתח בוחר קבצים מהמכשיר",
                "A file picker from the device will open",
                "سيُفتح منتقي ملفات من الجهاز");
        put("הקובץ יישמר באפליקציה עם התקדמות",
                "The file will be saved in the app with progress",
                "سيُحفظ الملف في التطبيق مع التقدم");
        phrase("הקובץ יישמר באפליקציה עם התקדמות",
                "The file will be saved in the app with progress",
                "سيُحفظ الملف في التطبيق مع التقدم");
        put("השיר יוסר מהשמורים וההמתנה תבוטל",
                "The song will be removed from saved and waiting will cancel",
                "ستُزال الأغنية من المحفوظة ويُلغى الانتظار");
        phrase("השיר יוסר מהשמורים וההמתנה תבוטל",
                "The song will be removed from saved and waiting will cancel",
                "ستُزال الأغنية من المحفوظة ويُلغى الانتظار");
        put("השיר יוסר מרשימת השמורים",
                "The song will be removed from the saved list",
                "ستُزال الأغنية من قائمة المحفوظة");
        phrase("השיר יוסר מרשימת השמורים",
                "The song will be removed from the saved list",
                "ستُزال الأغنية من قائمة المحفوظة");
        put("השיר, המילים והתעתיק יישמרו באפליקציה",
                "The song, lyrics and transliteration will be saved in the app",
                "ستُحفظ الأغنية والكلمات والنقل الصوتي في التطبيق");
        phrase("השיר, המילים והתעתיק יישמרו באפליקציה",
                "The song, lyrics and transliteration will be saved in the app",
                "ستُحفظ الأغنية والكلمات والنقل الصوتي في التطبيق");
        put("השיר יישמר והמילים יושלמו כשיהיה אינטרנט",
                "The song will be saved and lyrics completed when there is internet",
                "ستُحفظ الأغنية وتُكمل الكلمات عند توفر الإنترنت");
        phrase("השיר יישמר והמילים יושלמו כשיהיה אינטרנט",
                "The song will be saved and lyrics completed when there is internet",
                "ستُحفظ الأغنية وتُكمل الكلمات عند توفر الإنترنت");
        put("השיר יישמר וימתין ל־WiFi להשלמת המילים",
                "The song will be saved and wait for WiFi to complete lyrics",
                "ستُحفظ الأغنية وتنتظر WiFi لإكمال الكلمات");
        phrase("השיר יישמר וימתין ל־WiFi להשלמת המילים",
                "The song will be saved and wait for WiFi to complete lyrics",
                "ستُحفظ الأغنية وتنتظر WiFi لإكمال الكلمات");
        put("השיר יישמר והמילים יושלמו עכשיו מהרשת",
                "The song will be saved and lyrics completed now from the network",
                "ستُحفظ الأغنية وتُكمل الكلمات الآن من الشبكة");
        phrase("השיר יישמר והמילים יושלמו עכשיו מהרשת",
                "The song will be saved and lyrics completed now from the network",
                "ستُحفظ الأغنية وتُكمل الكلمات الآن من الشبكة");
        put("שמע מיוטיוב לא מורד ולא נעקף",
                "YouTube audio is not downloaded or bypassed",
                "صوت يوتيوب لا يُنزَّل ولا يُتجاوز");
        phrase("שמע מיוטיוב לא מורד ולא נעקף",
                "YouTube audio is not downloaded or bypassed",
                "صوت يوتيوب لا يُنزَّل ولا يُتجاوز");
        put("ניגון השיר דורש אינטרנט",
                "Playing the song needs internet",
                "تشغيل الأغنية يحتاج إنترنت");
        phrase("ניגון השיר דורש אינטרנט",
                "Playing the song needs internet",
                "تشغيل الأغنية يحتاج إنترنت");
        put("מתנגן אופליין וגם במסך כבוי",
                "Plays offline and with screen off",
                "يُشغَّل دون اتصال ومع إطفاء الشاشة");
        phrase("מתנגן אופליין וגם במסך כבוי",
                "Plays offline and with screen off",
                "يُشغَّل دون اتصال ومع إطفاء الشاشة");
        put("מילים ותעתיק במכשיר",
                "Lyrics and transliteration on device",
                "الكلمات والنقل الصوتي على الجهاز");
        phrase("מילים ותעתיק במכשיר",
                "Lyrics and transliteration on device",
                "الكلمات والنقل الصوتي على الجهاز");
        put("המילים יושלמו כשיהיה חיבור מתאים",
                "Lyrics will be completed when there is a suitable connection",
                "ستُكمل الكلمات عند توفر اتصال مناسب");
        phrase("המילים יושלמו כשיהיה חיבור מתאים",
                "Lyrics will be completed when there is a suitable connection",
                "ستُكمل الكلمات عند توفر اتصال مناسب");
        put("מילים ותעתיק זמינים לשמירה",
                "Lyrics and transliteration available to save",
                "الكلمات والنقل الصوتي متاحة للحفظ");
        phrase("מילים ותעתיק זמינים לשמירה",
                "Lyrics and transliteration available to save",
                "الكلمات والنقل الصوتي متاحة للحفظ");
        put("עוד אין מילים לשיר הזה",
                "No lyrics for this song yet",
                "لا كلمات لهذه الأغنية بعد");
        phrase("עוד אין מילים לשיר הזה",
                "No lyrics for this song yet",
                "لا كلمات لهذه الأغنية بعد");
        put("עוד אין שירים שמורים",
                "No saved songs yet",
                "لا أغانٍ محفوظة بعد");
        phrase("עוד אין שירים שמורים",
                "No saved songs yet",
                "لا أغانٍ محفوظة بعد");
        put("שיר שמור אחד",
                "One saved song",
                "أغنية محفوظة واحدة");
        phrase("שיר שמור אחד",
                "One saved song",
                "أغنية محفوظة واحدة");
        put("עוד אין קבצי שמע במכשיר",
                "No audio files on device yet",
                "لا ملفات صوت على الجهاز بعد");
        phrase("עוד אין קבצי שמע במכשיר",
                "No audio files on device yet",
                "لا ملفات صوت على الجهاز بعد");
        put("קובץ שמע אחד במכשיר",
                "One audio file on device",
                "ملف صوت واحد على الجهاز");
        phrase("קובץ שמע אחד במכשיר",
                "One audio file on device",
                "ملف صوت واحد على الجهاز");
        put("זו כבר האיכות הנבחרת",
                "That is already the chosen quality",
                "هذه هي الجودة المختارة حاليًا");
        phrase("זו כבר האיכות הנבחרת",
                "That is already the chosen quality",
                "هذه هي الجودة المختارة حاليًا");
        put("זו כבר בחירת הרשת הנוכחית",
                "That is already the current network choice",
                "هذا هو اختيار الشبكة الحالي");
        phrase("זו כבר בחירת הרשת הנוכחית",
                "That is already the current network choice",
                "هذا هو اختيار الشبكة الحالي");
        put("במצב אורח קבצים לא נשמרים",
                "Files are not saved in guest mode",
                "لا تُحفظ الملفات في وضع الضيف");
        phrase("במצב אורח קבצים לא נשמרים",
                "Files are not saved in guest mode",
                "لا تُحفظ الملفات في وضع الضيف");
        put("הגעת למספר הקבצים המרבי במכשיר",
                "You reached the maximum number of files on device",
                "وصلت إلى الحد الأقصى لعدد الملفات على الجهاز");
        phrase("הגעת למספר הקבצים המרבי במכשיר",
                "You reached the maximum number of files on device",
                "وصلت إلى الحد الأقصى لعدد الملفات على الجهاز");
        put("במצב אורח שמירה לא נשמרת",
                "Saving is not kept in guest mode",
                "لا يُحفظ الحفظ في وضع الضيف");
        phrase("במצב אורח שמירה לא נשמרת",
                "Saving is not kept in guest mode",
                "لا يُحفظ الحفظ في وضع الضيف");
        put("קובץ מקומי כבר במכשיר",
                "Local file is already on device",
                "الملف المحلي موجود على الجهاز");
        phrase("קובץ מקומי כבר במכשיר",
                "Local file is already on device",
                "الملف المحلي موجود على الجهاز");
        put("השיר הזה לא נשמר באפליקציה",
                "This song is not saved in the app",
                "هذه الأغنية لا تُحفظ في التطبيق");
        phrase("השיר הזה לא נשמר באפליקציה",
                "This song is not saved in the app",
                "هذه الأغنية لا تُحفظ في التطبيق");
        put("באורח שמירה לא נשמרת",
                "In guest mode saving is not kept",
                "في وضع الضيف لا يُحفظ الحفظ");
        phrase("באורח שמירה לא נשמרת",
                "In guest mode saving is not kept",
                "في وضع الضيف لا يُحفظ الحفظ");
        put("שמור באפליקציה ✓",
                "Saved in the app ✓",
                "محفوظ في التطبيق ✓");
        phrase("שמור באפליקציה ✓",
                "Saved in the app ✓",
                "محفوظ في التطبيق ✓");
        put("עוד לא שמור באפליקציה",
                "Not saved in the app yet",
                "لم يُحفظ في التطبيق بعد");
        phrase("עוד לא שמור באפליקציה",
                "Not saved in the app yet",
                "لم يُحفظ في التطبيق بعد");
        put("ממתין להשלמת המילים",
                "Waiting to complete lyrics",
                "بانتظار إكمال الكلمات");
        phrase("ממתין להשלמת המילים",
                "Waiting to complete lyrics",
                "بانتظار إكمال الكلمات");
        put("קובץ מקומי במכשיר ✓",
                "Local file on device ✓",
                "ملف محلي على الجهاز ✓");
        phrase("קובץ מקומי במכשיר ✓",
                "Local file on device ✓",
                "ملف محلي على الجهاز ✓");
        put("איכות חיסכון",
                "Saver quality",
                "جودة التوفير");
        phrase("איכות חיסכון",
                "Saver quality",
                "جودة التوفير");
        put("איכות בינונית",
                "Medium quality",
                "جودة متوسطة");
        phrase("איכות בינונית",
                "Medium quality",
                "جودة متوسطة");
        put("איכות גבוהה",
                "High quality",
                "جودة عالية");
        phrase("איכות גבוהה",
                "High quality",
                "جودة عالية");
        put("עכשיו לא ב־WiFi",
                "Now not on WiFi",
                "الآن ليس على WiFi");
        phrase("עכשיו לא ב־WiFi",
                "Now not on WiFi",
                "الآن ليس على WiFi");
        put("עכשיו ב־WiFi",
                "Now on WiFi",
                "الآن على WiFi");
        phrase("עכשיו ב־WiFi",
                "Now on WiFi",
                "الآن على WiFi");
        put("עכשיו בלי אינטרנט",
                "Now without internet",
                "الآن دون إنترنت");
        phrase("עכשיו בלי אינטרנט",
                "Now without internet",
                "الآن دون إنترنت");
        put("WiFi בלבד",
                "WiFi only",
                "WiFi فقط");
        phrase("WiFi בלבד",
                "WiFi only",
                "WiFi فقط");
        put("גם סלולרי",
                "Also mobile",
                "الهاتف أيضًا");
        phrase("גם סלולרי",
                "Also mobile",
                "الهاتف أيضًا");
        phrase("⬇ הורדה ושמירה: ",
                "⬇ Download and save: ",
                "⬇ تنزيل وحفظ: ");
        phrase("איכות הורדה ושמירה — ",
                "Download and save quality — ",
                "جودة التنزيل والحفظ — ");
        phrase("רשת להשלמה — ",
                "Network for completing — ",
                "شبكة الإكمال — ");
        phrase(" שירים שמורים",
                " saved songs",
                " أغانٍ محفوظة");
        phrase(" קבצי שמע במכשיר",
                " audio files on device",
                " ملفات صوت على الجهاز");
        phrase("משלים מילים לאופליין…",
                "Completing lyrics for offline…",
                "إكمال الكلمات دون اتصال…");
        // בלי ביטוי גנרי „חיסכון“/„גבוהה“: הוא
        // שבר „חיסכון סוללה/נתונים“ של UI58.6
        put("חיסכון · מילים ותעתיק בלבד",
                "Saver · Lyrics and transliteration only",
                "توفير · الكلمات والنقل الصوتي فقط");
        put("✓ חיסכון · מילים ותעתיק בלבד",
                "✓ Saver · Lyrics and transliteration only",
                "✓ توفير · الكلمات والنقل الصوتي فقط");
        put("בינונית · איזון איכות וחיסכון",
                "Medium · Balance of quality and saving",
                "متوسطة · توازن بين الجودة والتوفير");
        put("✓ בינונית · איזון איכות וחיסכון",
                "✓ Medium · Balance of quality and saving",
                "✓ متوسطة · توازن بين الجودة والتوفير");
        put("גבוהה · איכות מרבית וטעינה מראש",
                "High · Highest quality and preloading",
                "عالية · أعلى جودة وتحميل مسبق");
        put("✓ גבוהה · איכות מרבית וטעינה מראש",
                "✓ High · Highest quality and preloading",
                "✓ عالية · أعلى جودة وتحميل مسبق");
        put("✓ חיסכון", "✓ Saver", "✓ توفير");
        put("✓ בינונית", "✓ Medium", "✓ متوسطة");
        put("✓ גבוהה", "✓ High", "✓ عالية");
        put("איכות הורדה ושמירה — חיסכון ✓",
                "Download and save quality — Saver ✓",
                "جودة التنزيل والحفظ — توفير ✓");
        put("איכות הורדה ושמירה — בינונית ✓",
                "Download and save quality — Medium ✓",
                "جودة التنزيل والحفظ — متوسطة ✓");
        put("איכות הורדה ושמירה — גבוהה ✓",
                "Download and save quality — High ✓",
                "جودة التنزيل والحفظ — عالية ✓");
        // UI58.9: דיאלוג עצור־אחרי־השיר אחד — אריח
        // חי, מצב, יעד לפני הקשה; חלק־חלק כמו במסך
        // (split על " · " במצב/יעד). ארוכים קודם,
        // לפני הקצרים שהם תחילית שלהם, והבלוק כולו
        // לפני הגנריים („אחרי “/„ היא “) ששוברים
        // ביטוי ארוך באמצע התרגום.
        put("⏹ עצור אחרי השיר",
                "⏹ Stop after this song",
                "⏹ التوقف بعد هذه الأغنية");
        put("מה יקרה בסוף השיר",
                "What happens at the song's end",
                "ماذا يحدث في نهاية الأغنية");
        put("פעיל — עוצר בסוף השיר הזה",
                "On — stops at the end of this song",
                "يعمل — يتوقف في نهاية هذه الأغنية");
        put("כבוי — בלי עצירה מיוחדת בסוף השיר",
                "Off — no special stop at the"
                        + " song's end",
                "متوقف — بلا توقف خاص في نهاية"
                        + " الأغنية");
        phrase("גם שינה בסוף השיר פעילה — היא תישאר"
                        + " פעילה גם אחרי העצירה הזו",
                "Sleep at song end is also on"
                        + " — it stays on after this"
                        + " stop too",
                "النوم في نهاية الأغنية يعمل أيضًا"
                        + " — يبقى يعمل بعد هذا التوقف"
                        + " أيضًا");
        phrase("גם שינה בסוף התור פעילה כאן — היא"
                        + " תישאר פעילה גם אחרי"
                        + " העצירה הזו",
                "Sleep at queue end is also on"
                        + " here — it stays on after"
                        + " this stop too",
                "النوم في نهاية القائمة يعمل هنا"
                        + " أيضًا — يبقى يعمل بعد هذا"
                        + " التوقف أيضًا");
        phrase("משך השיר לא ידוע והסוף לא מזוהה כאן"
                        + " — הבחירה תישאר פעילה ולא"
                        + " תתבטל לבד",
                "The song's length is unknown"
                        + " and its end is not detected"
                        + " here — the choice stays on"
                        + " and will not cancel itself",
                "مدة الأغنية غير معروفة ونهايتها"
                        + " لا تُكتشف هنا — يبقى الاختيار"
                        + " يعمل ولن يلغي نفسه");
        phrase("משך השיר לא ידוע והסוף לא מזוהה כאן",
                "The song's length is unknown"
                        + " and its end is not detected"
                        + " here",
                "مدة الأغنية غير معروفة ونهايتها"
                        + " لا تُكتشف هنا");
        phrase("הסוף לא מזוהה כאן בלי משך ידוע"
                        + " — הבחירה תישאר פעילה",
                "The end is not detected here"
                        + " without a known length"
                        + " — the choice stays on",
                "النهاية لا تُكتشف هنا بلا مدة"
                        + " معروفة — يبقى الاختيار يعمل");
        phrase("הלולאה פעילה — העצירה תהיה בסוף"
                        + " השיר אחרי שהלולאה תסתיים",
                "A loop is on — the stop will be"
                        + " at the song's end after the"
                        + " loop finishes",
                "التكرار يعمل — سيكون التوقف في"
                        + " نهاية الأغنية بعد انتهاء"
                        + " التكرار");
        phrase("לולאה פעילה — הסוף מתעכב כל עוד"
                        + " היא פעילה",
                "A loop is on — the end is delayed"
                        + " while it is on",
                "التكرار يعمل — تتأخر النهاية ما"
                        + " دام يعمل");
        phrase("חזרה על השיר גוברת — השיר יתחיל"
                        + " מחדש בסופו והבחירה תישאר"
                        + " פעילה",
                "Repeat song overrides — the song"
                        + " starts again at its end and"
                        + " the choice stays on",
                "تكرار الأغنية يتغلب — تبدأ الأغنية"
                        + " من جديد في نهايتها ويبقى"
                        + " الاختيار يعمل");
        phrase("חזרה על השיר פעילה וגוברת כאן",
                "Repeat song is on and overrides"
                        + " here",
                "تكرار الأغنية يعمل ويتغلب هنا");
        phrase("השיר יתחיל מחדש בסופו בגלל חזרה"
                        + " על השיר",
                "The song starts again at its end"
                        + " because repeat song is on",
                "تبدأ الأغنية من جديد في نهايتها"
                        + " لأن تكرار الأغنية يعمل");
        phrase("במצב הזה השיר לא מתחיל מחדש לבד"
                        + " בסופו",
                "In this mode the song does not"
                        + " start again by itself at"
                        + " its end",
                "في هذا الوضع لا تبدأ الأغنية من"
                        + " جديد وحدها في نهايتها");
        phrase("במצב הזה אין מעבר לבד לשיר הבא"
                        + " — הניגון היה נעצר בסוף גם"
                        + " בלי זה",
                "In this mode there is no"
                        + " auto-advance to the next song"
                        + " — playback would stop at the"
                        + " end even without this",
                "في هذا الوضع لا انتقال تلقائي"
                        + " للأغنية التالية — كان التشغيل"
                        + " سيتوقف في النهاية حتى بدون"
                        + " هذا");
        phrase("אם תעבור לנגן הרגיל או לקובץ מקומי"
                        + " לפני הסוף, הבחירה תעצור שם",
                "If you switch to the regular"
                        + " player or a local file before"
                        + " the end, the choice will stop"
                        + " there",
                "إذا انتقلت إلى المشغّل العادي أو"
                        + " ملف محلي قبل النهاية، سيوقف"
                        + " الاختيار هناك");
        phrase("במצב הזה הניגון ייעצר בסוף השיר"
                        + " ולא יעבור לבד לשיר הבא",
                "In this mode playback stops at"
                        + " the song's end and does not"
                        + " advance by itself to the next"
                        + " song",
                "في هذا الوضع يتوقف التشغيل في"
                        + " نهاية الأغنية ولا ينتقل وحده"
                        + " للأغنية التالية");
        phrase("אין שיר הבא בתור — הניגון היה נעצר"
                        + " בסוף גם בלי זה",
                "There is no next song in the"
                        + " queue — playback would stop"
                        + " at the end even without this",
                "لا أغنية تالية في القائمة — كان"
                        + " التشغيل سيتوقف في النهاية حتى"
                        + " بدون هذا");
        phrase("נגינה אוטומטית כבויה — הניגון היה"
                        + " נעצר בסוף גם בלי זה",
                "Autoplay is off — playback would"
                        + " stop at the end even without"
                        + " this",
                "التشغيل التلقائي متوقف — كان"
                        + " التشغيل سيتوقف في النهاية حتى"
                        + " بدون هذا");
        phrase("נגינה אוטומטית כבויה — הניגון ייעצר"
                        + " בסוף השיר ולא יעבור לבד"
                        + " לשיר הבא",
                "Autoplay is off — playback stops"
                        + " at the song's end and does not"
                        + " advance by itself to the next"
                        + " song",
                "التشغيل التلقائي متوقف — يتوقف"
                        + " التشغيل في نهاية الأغنية ولا"
                        + " ينتقل وحده للأغنية التالية");
        phrase("מעבר ידני לשיר אחר לא מבטל את"
                        + " הבחירה — היא תעצור בסוף השיר"
                        + " שיתנגן אז",
                "Moving manually to another song"
                        + " does not cancel the choice"
                        + " — it will stop at the end of"
                        + " the song playing then",
                "الانتقال اليدوي لأغنية أخرى لا"
                        + " يلغي الاختيار — سيوقف في"
                        + " نهاية الأغنية التي تعمل عندها");
        phrase("הניגון עדיין ייעצר בסוף השיר בגלל"
                        + " שינה בסוף השיר",
                "Playback will still stop at the"
                        + " song's end because of sleep"
                        + " at song end",
                "سيتوقف التشغيل في نهاية الأغنية"
                        + " رغم ذلك بسبب النوم في نهاية"
                        + " الأغنية");
        phrase("הניגון עדיין ייעצר בסוף התור בגלל"
                        + " שינה בסוף התור",
                "Playback will still stop at the"
                        + " queue's end because of sleep"
                        + " at queue end",
                "سيتوقف التشغيل في نهاية القائمة"
                        + " رغم ذلك بسبب النوم في نهاية"
                        + " القائمة");
        phrase("אין שיר הבא בתור — הניגון ייעצר"
                        + " בסוף השיר",
                "There is no next song in the"
                        + " queue — playback stops at the"
                        + " song's end",
                "لا أغنية تالية في القائمة — يتوقف"
                        + " التشغيل في نهاية الأغنية");
        phrase("הניגון ייעצר בסוף השיר הזה",
                "Playback will stop at the end of"
                        + " this song",
                "سيتوقف التشغيل في نهاية هذه"
                        + " الأغنية");
        phrase("גם שינה בסוף השיר פעילה",
                "Sleep at song end is also on",
                "النوم في نهاية الأغنية يعمل أيضًا");
        phrase("שינה בסוף התור פעילה",
                "Sleep at queue end is on",
                "النوم في نهاية القائمة يعمل");
        phrase("לא נשמר בסגירת האפליקציה",
                "Not saved when the app closes",
                "لا يُحفظ عند إغلاق التطبيق");
        phrase("משך השיר לא ידוע",
                "Song length unknown",
                "مدة الأغنية غير معروفة");
        phrase("מושהה כרגע", "Paused right now",
                "موقوف مؤقتًا الآن");
        phrase("⏹ עצור אחרי השיר: פעיל",
                "⏹ Stop after song: on",
                "⏹ التوقف بعد الأغنية: يعمل");
        phrase("⏹ עצור אחרי השיר: כבוי",
                "⏹ Stop after song: off",
                "⏹ التوقف بعد الأغنية: متوقف");
        phrase("עצור אחרי השיר: פעיל",
                "Stop after song: on",
                "التوقف بعد الأغنية: يعمل");
        phrase("עצור אחרי השיר: כבוי",
                "Stop after song: off",
                "التوقف بعد الأغنية: متوقف");
        phrase("⏹ עצור אחרי ✓", "⏹ Stop after ✓",
                "⏹ التوقف بعدها ✓");
        phrase("⏹ עצור אחרי כבוי",
                "⏹ Stop after off",
                "⏹ التوقف بعدها متوقف");
        // UI58.6: הביטוי הארוך לפני "עכשיו " הגנרי,
        // אחרת הגנרי שובר אותו באמצע התרגום
        phrase("הווידאו מוצג עכשיו — הרקע ייראה כשהווידאו"
                        + " לא מוצג על המשטח",
                "Video is showing now — the background"
                        + " will show when video is not"
                        + " on the surface",
                "الفيديو يظهر الآن — ستظهر الخلفية"
                        + " عندما لا يظهر الفيديو"
                        + " على السطح");
        phrase("עכשיו ", "Now ", "الآن ");
        phrase("♪ כשר · פתח נגן רגיל ", "♪ Kosher · open regular player ", "♪ كوشر · افتح المشغّل العادي ");
        phrase("ממתין ל־Wi-Fi להשלמת המילים. הסר מהשמורים: ", "Waiting for Wi-Fi to complete lyrics. Remove from saved: ", "بانتظار Wi-Fi لإكمال الكلمات. إزالة من المحفوظة: ");
        phrase("שמור באפליקציה. הסר מהשמורים: ", "Saved in the app. Remove from saved: ", "محفوظة في التطبيق. إزالة من المحفوظة: ");
        phrase("הורדה ושמירה: ", "Download and save: ", "تنزيل وحفظ: ");
        phrase(" · מתנגן אופליין וגם במסך כבוי", " · plays offline and with screen off", " · تُشغَّل دون اتصال ومع إطفاء الشاشة");
        phrase(" · מתנגן עכשיו", " · playing now", " · تُشغَّل الآن");
        phrase(". מתנגן עכשיו", ". Playing now", ". تُشغَّل الآن");
        phrase(" · השיר הנוכחי, מושהה", " · current song, paused", " · الأغنية الحالية، موقوفة");
        phrase(". השיר הנוכחי, מושהה", ". Current song, paused", ". الأغنية الحالية، موقوفة");
        phrase(". במועדפים", ". In favorites", ". في المفضلة");
        phrase(" תוצאות קודמות · מרענן… · ", " previous results · refreshing… · ", " نتائج سابقة · جارٍ التحديث… · ");
        phrase(" תוצאות קודמות · ", " previous results · ", " نتائج سابقة · ");
        phrase(" תוצאות ראשונות · ממשיך לחפש בכל המקורות …", " first results · still searching all sources …", " نتائج أولى · ما زال البحث في كل المصادر …");
        phrase("אין חיבור כרגע — ", "No connection right now — ", "لا اتصال الآن — ");
        phrase("נגן מהשורה: ", "Play from line: ", "شغّل من السطر: ");
        phrase("הצג עוד (", "Show more (", "اعرض المزيد (");
        phrase("הושלם ב־WiFi: ", "Completed on WiFi: ", "اكتمل عبر WiFi: ");
        phrase(" כפילויות מההמשך", " duplicates from the rest", " مكرر من الباقي");
        phrase(" שירים שכבר התנגנו", " already-played songs", " أغانٍ سُمعت بالفعل");
        phrase("נגן מהתור: ", "Play from queue: ", "شغّل من القائمة: ");
        phrase("אפשרויות בתור: ", "Queue options: ", "خيارات القائمة: ");
        phrase("נשמר כפלייליסט: ", "Saved as playlist: ", "حُفظت كقائمة: ");
        phrase(" שירים יוסרו מהתור. ", " songs will be removed from the queue. ", " أغانٍ ستُزال من القائمة. ");
        phrase(", פתוחה", ", open", "، مفتوحة");
        phrase(", סגורה", ", closed", "، مغلقة");
        phrase("אין שירים מתאימים לחיפוש ברשימה ", "No songs match the search in playlist ", "لا أغانٍ تطابق البحث في قائمة ");
        phrase("נגן רשימה ", "Play playlist ", "شغّل قائمة ");
        phrase("אפשרויות רשימה ", "Playlist options ", "خيارات قائمة ");
        phrase("למחוק את ״", "Delete \"", "حذف \"");
        phrase("״? השירים עצמם לא יימחקו.", "\"? The songs themselves will not be deleted.", "\"؟ الأغاني نفسها لن تُحذف.");
        phrase("הסר מהרשימה ", "Remove from playlist ", "إزالة من قائمة ");
        phrase("הצג עוד שירים ברשימה ", "Show more songs in playlist ", "اعرض المزيد من أغاني قائمة ");
        phrase(" שורות תעתיק אופליין", " offline transliteration lines", " أسطر نقل صوتي دون اتصال");
        phrase("פתח שיר שמור ", "Open saved song ", "افتح أغنية محفوظة ");
        phrase(". בלי מילים שמורות עדיין", ". No saved lyrics yet", ". لا كلمات محفوظة بعد");
        phrase("אפשרויות שמור ", "Saved options ", "خيارات المحفوظة ");
        phrase("▶ נגן את כל קבצי השמע השמורים (", "▶ Play all saved audio files (", "▶ شغّل كل ملفات الصوت المحفوظة (");
        phrase(" · אופליין", " · offline", " · دون اتصال");
        phrase("אפשרויות קובץ ", "File options ", "خيارات ملف ");
        phrase(" יימחק מהמכשיר.", " will be deleted from the device.", " سيُحذف من الجهاز.");
        phrase("בלי אינטרנט: מציג את שורות השיר מהאפליקציה. ", "Offline: showing the song lines from the app. ", "دون اتصال: عرض أسطر الأغنية من التطبيق. ");
        phrase(". השמע ביוטיוב הרשמית, התעתיק כאן. ", ". Audio in the official YouTube, transliteration here. ", ". الصوت في يوتيوب الرسمي، والنقل الصوتي هنا. ");
        phrase("הקשה מנגנת או משהה, החלקה עוברת שיר", "Tap plays or pauses, swipe changes song", "الضغطة تشغّل أو توقف، والتمرير يغيّر الأغنية");
        phrase("איכות הורדה: ", "Download quality: ", "جودة التنزيل: ");
        phrase("הנגינה תיעצר בעוד ", "Playback will stop in ", "سيتوقف التشغيل بعد ");
        phrase("מהירות: ", "Speed: ", "السرعة: ");
        phrase("פזמון, שורה ", "Chorus, line ", "لازمة، سطر ");
        // UI57.6: תוויות יעד חיות ודיאלוג מבנה — ביטויים
        // ארוכים לפני הקצרים מהם, שורת התעתיק עצמה
        // לא עוברת tr ולכן לא נשברת כאן.
        phrase("♪ קפוץ לפזמון: שורה ", "♪ Jump to chorus: line ",
                "♪ اقفز إلى اللازمة: سطر ");
        phrase("⏮ מקטע קודם: פזמון · שורה ",
                "⏮ Previous section: chorus · line ",
                "⏮ القسم السابق: لازمة · سطر ");
        phrase("⏮ מקטע קודם: בית · שורה ",
                "⏮ Previous section: verse · line ",
                "⏮ القسم السابق: مقطع · سطر ");
        phrase("מקטע הבא ⏭: פזמון · שורה ",
                "Next section ⏭: chorus · line ",
                "القسم التالي ⏭: لازمة · سطر ");
        phrase("מקטע הבא ⏭: בית · שורה ",
                "Next section ⏭: verse · line ",
                "القسم التالي ⏭: مقطع · سطر ");
        phrase("↩ חזור 3 שורות: שורה ", "↩ Back 3 lines: line ",
                "↩ رجوع 3 أسطر: سطر ");
        phrase("⏩ דלג הקדמה: ", "⏩ Skip intro: ",
                "⏩ تخطَّ المقدمة: ");
        phrase("≣ מבנה השיר (", "≣ Song structure (",
                "≣ بنية الأغنية (");
        phrase("≣ מבנה ", "≣ Structure ", "≣ البنية ");
        phrase("♪ פזמון · ", "♪ Chorus · ", "♪ لازمة · ");
        phrase("› מקטע · פזמון · ", "› Section · chorus · ",
                "› القسم · لازمة · ");
        phrase("› מקטע · בית · ", "› Section · verse · ",
                "› القسم · مقطع · ");
        phrase("מקטע ‹ · פזמון · ", "Section ‹ · chorus · ",
                "القسم ‹ · لازمة · ");
        phrase("מקטע ‹ · בית · ", "Section ‹ · verse · ",
                "القسم ‹ · مقطع · ");
        phrase("› מקטע · פזמון", "› Section · chorus",
                "› القسم · لازمة");
        phrase("› מקטע · בית", "› Section · verse",
                "› القسم · مقطع");
        phrase("מקטע ‹ · פזמון", "Section ‹ · chorus",
                "القسم ‹ · لازمة");
        phrase("מקטע ‹ · בית", "Section ‹ · verse",
                "القسم ‹ · مقطع");
        phrase("↩ חזור 3 · ", "↩ Back 3 · ", "↩ رجوع 3 · ");
        phrase("פזמון · שורה ", "Chorus · line ", "لازمة · سطر ");
        phrase("בית · שורה ", "Verse · line ", "مقطع · سطر ");
        phrase("בית, שורה ", "Verse, line ", "مقطع، سطر ");
        phrase("קפוץ למקטע: ", "Jump to section: ",
                "اقفز إلى القسم: ");
        phrase("פזמון חוזר ", "Chorus repeats ",
                "اللازمة تتكرر ");
        phrase(" פעמים · ", " times · ", " مرات · ");
        phrase(" שורות", " lines", " أسطر");
        phrase("לולאת A-B: ", "A-B loop: ", "تكرار A-B: ");
        phrase(" (נקה)", " (clear)", " (مسح)");
        phrase("סמן B כאן (A ב־", "Mark B here (A at ", "علّم B هنا (A عند ");
        phrase("סימנייה נשמרה ב־", "Bookmark saved at ", "حُفظت العلامة عند ");
        phrase("גודל כיתוב ", "Caption size ", "حجم الترجمة ");
        phrase(" — נשמר במכשיר", " — saved on device", " — حُفظ على الجهاز");
        phrase("מצב נגן: ", "Player mode: ", "وضع المشغّل: ");
        phrase("נשמרה למילים שלי: ", "Saved to my words: ", "حُفظت في كلماتي: ");
        phrase(" — הקש לתיקון", " — tap to fix", " — اضغط للتصحيح");
        phrase("שורה נוכחית. ", "Current line. ", "السطر الحالي. ");
        phrase(". הקשה קופצת בדיוק לשורה, לחיצה ארוכה למילה, לולאה והעתקה", ". Tap jumps exactly to the line, long press for word, loop and copy", ". الضغطة تقفز إلى السطر بالضبط، والضغط المطول لكلمة وتكرار ونسخ");
        phrase("פזמון. ", "Chorus. ", "لازمة. ");
        phrase("בית. ", "Verse. ", "مقطع. ");
        phrase("לולאה פעילה. ", "Loop active. ", "التكرار يعمل. ");
        phrase("\nמשמעות: ", "\nMeaning: ", "\nالمعنى: ");
        phrase("\nהמשמעות עוד לא במילון שלנו", "\nThe meaning is not in our dictionary yet", "\nالمعنى ليس في قاموسنا بعد");
        phrase("תקן תעתיק: ", "Fix transliteration: ", "صحح النقل الصوتي: ");
        phrase(" זמרים", " singers", " مطربين");
        phrase("טוען את שירי הרשימה: ", "Loading playlist songs: ", "جارٍ تحميل أغاني القائمة: ");
        phrase("הרשימה בתור: ", "Playlist in queue: ", "القائمة في الانتظار: ");
        phrase("הצג עוד שירים של ", "Show more songs by ", "اعرض المزيد من أغاني ");
        phrase("יעד שבועי: ", "Weekly goal: ", "الهدف الأسبوعي: ");
        phrase("/3 ימי לימוד (", "/3 learning days (", "/3 أيام تعلم (");
        phrase("נעול · ", "Locked · ", "مقفل · ");
        phrase("הגיית הביטוי: ", "Phrase pronunciation: ", "نطق العبارة: ");
        phrase(". משמעות: ", ". Meaning: ", ". المعنى: ");
        phrase(". הקש להסתרה", ". Tap to hide", ". اضغط للإخفاء");
        phrase(". הקש לגילוי המשמעות", ". Tap to reveal the meaning", ". اضغط لكشف المعنى");
        phrase("מחק מילה: ", "Delete word: ", "احذف كلمة: ");
        phrase(" יחכו אחרי אלה — בלי עומס.", " will wait after these — no overload.", " ستنتظر بعد هذه — بلا ازدحام.");
        phrase(", תשובה שגויה", ", wrong answer", "، إجابة خاطئة");
        phrase(". דוגמה: ", ". Example: ", ". مثال: ");
        phrase("נכון! +5 נקודות · ", "Correct! +5 points · ", "صحيح! +5 نقاط · ");
        phrase("המילה היא ״", "The word is \"", "الكلمة هي \"");
        phrase("\nכל הכבוד! בונוס +20 נקודות", "\nWell done! Bonus +20 points", "\nأحسنت! مكافأة +20 نقطة");
        phrase(" · שמורים באפליקציה ", " · saved in the app ", " · محفوظة في التطبيق ");
        phrase(" · מילים שמורות ", " · saved words ", " · كلمات محفوظة ");
        phrase("shirarabic, גרסה ", "shirarabic, version ", "shirarabic، إصدار ");
        phrase(". שירים בערבית עם תעתיק עברי כפי ששרים, עם ניקוד.", ". Arabic songs with Hebrew transliteration as sung, with nikud.", ". أغانٍ عربية بنقل صوتي عبري كما تُغنّى، مع تشكيل.");
        phrase(" — שנה קוד או כבה", " — change code or turn off", " — غيّر الرمز أو أوقف");
        phrase("נשמר במכשיר: ", "Saved on device: ", "حُفظ على الجهاز: ");
        phrase("השמירה נכשלה: ", "Saving failed: ", "فشل الحفظ: ");
        phrase("שמעתי: ", "I heard: ", "سمعت: ");
        phrase(" — לא נמצאה שורה תואמת לתיקון", " — no matching line for the correction", " — لا سطر مطابق للتصحيح");
        phrase("היה:\n", "Was:\n", "كان:\n");
        phrase("\n\nשמעתי:\n", "\n\nI heard:\n", "\n\nسمعت:\n");
        phrase("\n\nלהחליף את השורה? הזיהוי של המכשיר, ", "\n\nReplace the line? Device recognition, ", "\n\nاستبدال السطر؟ تعرف الجهاز، ");
        phrase("עם העדפת אופליין.", "with offline preference.", "مع تفضيل دون اتصال.");
        phrase("המשך: ", "Continue: ", "تابع: ");
        phrase("המשך להאזין: ", "Continue listening: ", "تابع الاستماع: ");
        phrase("אפשרויות: ", "Options: ", "خيارات: ");
        phrase(". משטח נגן: הקשה מנגנת או משהה, החלקה עוברת שיר", ". Player surface: tap plays or pauses, swipe changes song", ". سطح المشغّل: الضغطة تشغّل أو توقف، والتمرير يغيّر الأغنية");
        phrase("נגן: ", "Play: ", "شغّل: ");
        phrase("חפש: ", "Search: ", "ابحث: ");
        // --- ביטויי ממשק בתוך משפטים מורכבים (ארוך קודם) ---
        phrase("איזו מילה חסרה?", "Which word is missing?",
                "ما الكلمة الناقصة؟");
        phrase("גרסאות קצרות לשיר הארוך הזה",
                "Short versions of this long song",
                "نسخ قصيرة من هذه الأغنية الطويلة");
        phrase("הצג עוד שירים", "Show more songs",
                "عرض المزيد من الأغاني");
        phrase("ברירת המחדל: שמע בלבד, בלי תמונות ובלי וידאו. ",
                "Default: audio only, no images and no video. ",
                "الافتراضي: صوت فقط، بدون صور وبدون فيديو. ");
        phrase("מעבר לווידאו רק בסיסמה שאתה בוחר.",
                "Video only with a password you choose.",
                "الفيديو فقط بكلمة سر تختارها.");
        phrase("הכול נשמר במכשיר בלבד. נעילת אפליקציה ",
                "Everything stays on the device. App lock ",
                "كل شيء يبقى على الجهاز. قفل التطبيق ");
        phrase("אופציונלית, מצב אורח בלי היסטוריה, ומחיקה מלאה.",
                "is optional, guest mode without history, and full deletion.",
                "اختياري، وضع ضيف بدون سجل، وحذف كامل.");
        phrase("יימחקו מועדפים, פלייליסטים, היסטוריה, מילים, ",
                "Favorites, playlists, history, words, ",
                "ستُحذف المفضلة وقوائم التشغيل والسجل والكلمات، ");
        phrase("הגדרות, סיסמאות וקבצי אופליין. אי אפשר לשחזר ",
                "settings, passwords and offline files will be deleted. Cannot restore ",
                "والإعدادات وكلمات السر وملفات دون اتصال. لا يمكن الاستعادة ");
        phrase("בלי גיבוי שייצאת קודם. להמשיך?",
                "without a backup you exported first. Continue?",
                "بدون نسخة احتياطية صدّرتها أولًا. متابعة؟");
        phrase("ייצוא שומר מועדפים, פלייליסטים, היסטוריה, מילים ",
                "Export saves favorites, playlists, history, words ",
                "التصدير يحفظ المفضلة وقوائم التشغيل والسجل والكلمات ");
        phrase("והגדרות לקובץ אחד (בלי סיסמה). ייבוא משחזר אותם.",
                "and settings to one file (no password). Import restores them.",
                "والإعدادات في ملف واحد (بدون كلمة سر). الاستيراد يستعيدها.");
        phrase("הייבוא יחליף מועדפים, פלייליסטים, ",
                "Import will replace favorites, playlists, ",
                "سيستبدل الاستيراد المفضلة وقوائم التشغيل، ");
        phrase("היסטוריה, מילים והגדרות. הסיסמה לא תשתנה. להמשיך?",
                "history, words and settings. Password stays. Continue?",
                "والسجل والكلمات والإعدادات. كلمة السر تبقى. متابعة؟");
        phrase("המושב האחרון שוחזר. נשמר יומן תקלה מקומי ",
                "Last session restored. A local crash log was saved ",
                "استُعيدت الجلسة الأخيرة. حُفظ سجل أعطال محلي ");
        phrase("במכשיר בלבד — אפשר לשלוח אותו ידנית מההגדרות ",
                "on the device only — you can send it manually from Settings ",
                "على الجهاز فقط — يمكنك إرساله يدويًا من الإعدادات ");
        phrase("כדי לעזור לתקן, או למחוק אותו.",
                "to help fix it, or delete it.",
                "للمساعدة في الإصلاح، أو حذفه.");
        phrase("אוספים לפי אזור, תקופה וכלי — ומסלול מודרך ",
                "Collections by region, era and instrument — and a guided path ",
                "مجموعات حسب المنطقة والعصر والآلة — ومسار موجّه ");
        phrase("למי שמתחיל.", "for beginners.", "للمبتدئين.");
        phrase("ייבא קבצי שמע שלך לניגון בלי אינטרנט. ",
                "Import your audio files for offline playing. ",
                "استورد ملفاتك الصوتية للتشغيل دون اتصال. ");
        phrase("הורדה מיוטיוב חסומה בתנאי יוטיוב, אז לא מורידים משם.",
                "YouTube downloads are blocked by YouTube terms, so we do not download from there.",
                "تنزيل يوتيوب محظور بشروط يوتيوب، فلا ننزّل منه.");
        phrase("נגן שיר ואז חזור לכאן לתרגול שמיעה מהשורה עצמה. ",
                "Play a song, then return here for listening practice from the line itself. ",
                "شغّل أغنية ثم عد هنا لتدرّب الاستماع من السطر نفسه. ");
        phrase("בינתיים אפשר מבחן מילים מהמועדפים והמילים השמורות.",
                "Meanwhile, try a word quiz from favorites and saved words.",
                "في هذه الأثناء جرّب اختبار كلمات من المفضلة والكلمات المحفوظة.");
        phrase("האזן לשירים והסטטיסטיקה שלך תופיע כאן, ",
                "Listen to songs and your statistics will appear here, ",
                "استمع إلى الأغاني وستظهر إحصاءاتك هنا، ");
        phrase("עם סיכום שבועי ושנתי לשיתוף.",
                "with weekly and yearly summaries to share.",
                "مع ملخص أسبوعي وسنوي للمشاركة.");
        phrase("בקבצים מקומיים ההאטה שומרת על גובה הצליל. ",
                "For local files, slow-down keeps the pitch. ",
                "في الملفات المحلية يحافظ الإبطاء على طبقة الصوت. ");
        phrase("ביוטיוב המהירות משנה את התעתיק והבקרים אצלנו.",
                "On YouTube, speed changes our transliteration and controls.",
                "في يوتيوب تغيّر السرعة النقل الصوتي والتحكم عندنا.");
        phrase("הקוד יידרש בפתיחת האפליקציה ואחרי שהייה ",
                "The code will be required when opening the app and after time ",
                "سيُطلب الرمز عند فتح التطبيق وبعد البقاء ");
        phrase("ברקע. הוא נשמר כגיבוב בלבד ולא נכנס לגיבוי.",
                "in background. Stored as hash only, never in backup.",
                "في الخلفية. يُحفظ كتجزئة فقط ولا يدخل النسخة الاحتياطية.");
        phrase(" · מצב אורח: לא נשמרת היסטוריה",
                " · Guest mode: history not saved",
                " · وضع الضيف: لا يُحفظ السجل");
        phrase("לא נמצאו תוצאות. התכוונת ל״",
                "No results. Did you mean \"", "لا نتائج. هل تقصد \"");
        phrase("יש גרסה חדשה: ", "New version available: ", "توجد نسخة جديدة: ");
        phrase(" (אצלך ", " (yours ", " (عندك ");
        phrase("). הורד מהאתר והתקן מעל הקיימת.",
                "). Download from the site and install over the current one.",
                "). نزّل من الموقع وثبّت فوق الحالية.");
        phrase("אתה על הגרסה האחרונה (", "You are on the latest version (",
                "أنت على أحدث نسخة (");
        phrase(". הגרסה אצלך: ", ". Your version: ", ". نسختك: ");
        phrase("עוד לא פורסם קובץ גרסה באתר",
                "No version file published on the site yet",
                "لم يُنشر ملف نسخة على الموقع بعد");
        phrase("לא ניתן לבדוק כרגע", "Cannot check right now",
                "لا يمكن التحقق الآن");
        phrase("המשך מאותו זמר: ", "More from this singer: ",
                "المزيد من هذا المطرب: ");
        phrase("פתח אוסף ", "Open collection ", "افتح مجموعة ");
        phrase(". וידאו רשמי. הקשה מנגנת או משהה, הבקרים מתחתיו",
                ". Official video. Tap to play or pause, controls below",
                ". فيديو رسمي. انقر للتشغيل أو الإيقاف، عناصر التحكم بالأسفل");
        phrase(". השמע ביוטיוב הרשמית, התעתיק כאן. הקשה מנגנת או משהה, החלקה עוברת שיר",
                ". Audio on official YouTube, transliteration here. Tap to play or pause, swipe for another song",
                ". الصوت في يوتيوب الرسمي، والنقل الصوتي هنا. انقر للتشغيل أو الإيقاف، واسحب لأغنية أخرى");
        phrase(". משטח נגן: הקשה מנגנת או משהה, החלקה עוברת שיר",
                ". Player surface: tap to play or pause, swipe for another song",
                ". سطح المشغّل: انقر للتشغيل أو الإيقاف، واسحب لأغنية أخرى");
        phrase(", הקשה כפולה בצדדים קופצת 10 שניות",
                ", double-tap the sides to jump 10 seconds",
                "، انقر مرتين على الجانبين للقفز 10 ثوانٍ");
        phrase("מסלול ", "Path ", "مسار ");
        phrase("\nבחר שלב כדי להתחיל להאזין.",
                "\nChoose a step to start listening.",
                "\nاختر خطوة لبدء الاستماع.");
        phrase(" שלבים", " steps", " خطوات");
        phrase("מועדפים: ", "Favorites: ", "المفضلة: ");
        phrase(" — בתעתיק עברי", " — in Hebrew transliteration",
                " — بنقل صوتي عبري");
        phrase(" בתעתיק עברי", " in Hebrew transliteration", " بنقل صوتي عبري");
        phrase(" (זוהתה שאילתה ב", " (detected query in", " (اكتُشف بحث بـ");
        phrase(" בערבית: ", " in Arabic: ", " بالعربية: ");
        phrase(" תוצאות (מהמטמון) · ", " results (cached) · ", " نتيجة (من الذاكرة) · ");
        phrase(" תוצאות · ", " results · ", " نتيجة · ");
        phrase(" תוצאות", " results", " نتيجة");
        phrase(" · יש עוד", " · more available", " · يوجد المزيد");
        phrase(" · הגעת לסוף", " · you reached the end", " · وصلت إلى النهاية");
        phrase("הצג עוד מהרשימה (", "Show more from list (", "عرض المزيد من القائمة (");
        phrase(" שלך בערבית", " yours in Arabic", " لك بالعربية");
        phrase("נקה סינון: ״", "Clear filter: \"", "مسح التصفية: \"");
        phrase("האזנות: ", "Plays: ", "مرات الاستماع: ");
        phrase(" · זמן האזנה: כ־", " · Listening time: about ",
                " · وقت الاستماع: نحو ");
        phrase(" דקות", " minutes", " دقيقة");
        phrase(" · מועדפים: ", " · Favorites: ", " · المفضلة: ");
        phrase("השבוע: ", "This week: ", "هذا الأسبوع: ");
        phrase(" האזנות · ", " plays · ", " استماع · ");
        phrase(" ימים פעילים", " active days", " أيام نشطة");
        phrase("הזמר המוביל: ", "Top singer: ", "المطرب الأول: ");
        phrase(" · אחריו: ", " · then: ", " · ثم: ");
        phrase("השיר המוביל: ", "Top song: ", "الأغنية الأولى: ");
        phrase("מילים שמורות: ", "Saved words: ", "كلمات محفوظة: ");
        phrase(" · רצף לימוד: ", " · Learning streak: ", " · سلسلة التعلّم: ");
        phrase(" ימים", " days", " أيام");
        phrase(" · שיעורים: ", " · Lessons: ", " · دروس: ");
        phrase("תור ניגון (", "Play queue (", "قائمة التشغيل (");
        phrase(" מתוך ", " of ", " من ");
        phrase("נוצר ״", "Created \"", "أُنشئت \"");
        phrase("מזג את ״", "Merge \"", "دمج \"");
        phrase("״ לתוך", "\" into", "\" في");
        phrase("נוספו ", "Added ", "أُضيفت ");
        phrase(" שירים ל״", " songs to \"", " أغانٍ إلى \"");
        phrase("תפוס: ", "Used: ", "المستخدم: ");
        phrase(" · איכות הורדה: ", " · Download quality: ", " · جودة التنزيل: ");
        phrase(" · WiFi בלבד", " · WiFi only", " · WiFi فقط");
        phrase("נגן אופליין ", "Play offline ", "تشغيل دون اتصال ");
        phrase("אין תוצאות בספרייה ל״", "No library results for \"",
                "لا نتائج في المكتبة لـ\"");
        phrase("מנגן אופליין: ", "Playing offline: ", "يُشغَّل دون اتصال: ");
        phrase("לא ניתן לנגן את הקובץ: ", "Cannot play the file: ",
                "لا يمكن تشغيل الملف: ");
        phrase(" ב־", " at ", " في ");
        phrase(", שורה ", ", line ", "، سطر ");
        phrase("מצב נגן ", "Player mode ", "وضع المشغّل ");
        phrase("סימנייה נשמרה ב־", "Bookmark saved at ", "حُفظت العلامة في ");
        phrase("לולאת קטע: ", "Section loop: ", "تكرار المقطع: ");
        phrase("נקודת A ב־", "Point A at ", "نقطة A في ");
        phrase(" — סמן B אחריה", " — mark B after it", " — علّم B بعدها");
        phrase("האטה לתרגול: ", "Practice slow-down: ", "إبطاء التدرّب: ");
        phrase("טמפו משוער מהשורות: כ־", "Estimated tempo from lines: about ",
                "الإيقاع المقدّر من الأسطر: نحو ");
        phrase(" פעימות לדקה (", " bpm (", " نبضة/دقيقة (");
        phrase(") — הערכה בלבד", ") — estimate only", ") — تقدير فقط");
        phrase("טמפו: ", "Tempo: ", "الإيقاع: ");
        phrase(" פעימות לדקה", " bpm", " نبضة/دقيقة");
        phrase("מטרונום: פעיל ", "Metronome: on ", "المترونوم: يعمل ");
        phrase("מטרונום ", "Metronome ", "المترونوم ");
        phrase("המטרונום כוון לכ־", "Metronome set to about ",
                "ضُبط المترونوم على نحو ");
        phrase("הדירוג שלך: ", "Your rating: ", "تقييمك: ");
        phrase("דרג ", "Rate ", "قيّم ");
        phrase(" כוכבים", " stars", " نجوم");
        phrase("סנכרון תעתיק: ", "Transliteration sync: ", "مزامنة النقل الصوتي: ");
        phrase(" שנ׳", "s", " ث");
        phrase("פזמון, שורה ", "Chorus, line ", "لازمة، سطر ");
        phrase("מילה ", "Word ", "كلمة ");
        phrase(" מילים מתורגמות)", " words translated)", " كلمات مترجمة)");
        phrase("הערה לשורה ", "Note for line ", "ملاحظة على السطر ");
        phrase("נוסף ל״", "Added to \"", "أُضيفت إلى \"");
        phrase("נוסף לסוף התור (", "Added to end of queue (", "أُضيفت إلى نهاية القائمة (");
        phrase("נוסף לתור (", "Added to queue (", "أُضيفت إلى القائمة (");
        phrase("רדיו: ", "Radio: ", "راديو: ");
        phrase(" שירים בתור", " songs in queue", " أغانٍ في القائمة");
        phrase("אין עדיין מספיק שירים ל", "Not enough songs yet for ",
                "لا توجد أغانٍ كافية بعد لـ");
        phrase(" שירים", " songs", " أغانٍ");
        phrase("◎ רדיו ", "◎ Radio ", "◎ راديو ");
        phrase("בונה רדיו ", "Building radio ", "جارٍ بناء راديو ");
        phrase("רדיו ", "Radio ", "راديو ");
        phrase("שירי ", "Songs of ", "أغاني ");
        phrase("רמה ", "Level ", "المستوى ");
        phrase(" נקודות · עוד ", " points · ", " نقطة · ");
        phrase(" לרמה הבאה · רצף יומי: ", " to next level · Daily streak: ",
                " للمستوى التالي · السلسلة اليومية: ");
        phrase(" · דיוק מבחנים: ", " · Quiz accuracy: ", " · دقة الاختبارات: ");
        phrase(" נק׳)", " pts)", " نقطة)");
        phrase("כל הכבוד! +", "Well done! +", "أحسنت! +");
        phrase(" נקודות, רצף ", " points, streak ", " نقطة، سلسلة ");
        phrase(" מילים לחזרה היום, מתוך ", " words to review today, of ",
                " كلمات للمراجعة اليوم، من ");
        phrase(" שמורות", " saved", " محفوظة");
        phrase("איך קוראים את האות ", "How is the letter read: ",
                "كيف يُقرأ الحرف ");
        phrase("נכון! ", "Correct! ", "صحيح! ");
        phrase(" היא ", " is ", " هو ");
        phrase(", כמו ב", ", as in ", "، كما في ");
        phrase("לא. ", "No. ", "لا. ");
        phrase("אות ", "Letter ", "حرف ");
        phrase("נכון! +5 נקודות · ", "Correct! +5 points · ",
                "صحيح! +5 نقاط · ");
        phrase("המילה היא ״", "The word is \"", "الكلمة هي \"");
        phrase("מה המשמעות של ״", "What does \"", "ما معنى \"");
        phrase("המשמעות: ", "Meaning: ", "المعنى: ");
        phrase("גודל תעתיק: ", "Transliteration size: ", "حجم النقل الصوتي: ");
        phrase("אופליין: ", "Offline: ", "دون اتصال: ");
        phrase(" · מועדפים ", " · Favorites ", " · المفضلة ");
        phrase(" · מילים שמורות ", " · Saved words ", " · كلمات محفوظة ");
        phrase("shirarabic נייטיב, גרסה ", "shirarabic native, version ",
                "shirarabic الأصلي، النسخة ");
        phrase("יומן תקלה מקומי נשמר במכשיר (",
                "A local crash log is saved on the device (",
                "سجل أعطال محلي محفوظ على الجهاز (");
        phrase(" תקלות). הוא לא נשלח לשום מקום ",
                " crashes). It is not sent anywhere ",
                " أعطال). لا يُرسل إلى أي مكان ");
        phrase("בלי שתבחר לשתף אותו.", "unless you choose to share it.",
                "إلا إذا اخترت مشاركته.");
        phrase("אחרי ", "After ", "بعد ");
        phrase("יובאו ", "Imported ", "استُوردت ");
        phrase(" ערכים מהגיבוי", " values from backup", " قيم من النسخة الاحتياطية");
        phrase("נשמר אופליין: ", "Saved offline: ", "حُفظ دون اتصال: ");
        phrase("הייבוא נכשל: ", "Import failed: ", "فشل الاستيراد: ");
        phrase("רצף לימוד: ", "Learning streak: ", "سلسلة التعلّم: ");
        phrase("כרטיס ", "Card ", "بطاقة ");
        phrase("שאלה ", "Question ", "سؤال ");
        phrase("הציון האחרון: ", "Last score: ", "آخر نتيجة: ");
        phrase("הציון: ", "Score: ", "النتيجة: ");

        // UI59.8: צליל ואקולייזר + כותרות
        // מילון/לבדיקה נקיות — כל חלק EN/AR
        put("הקשה שומרת למילים שלי",
                "Tapping saves to my words",
                "النقر يحفظ في كلماتي");
        phrase("הקשה שומרת למילים שלי",
                "Tapping saves to my words",
                "النقر يحفظ في كلماتي");
        put("באורח תיקון לא נשמר",
                "In guest mode a fix is not saved",
                "في وضع الضيف لا يُحفظ التصحيح");
        phrase("באורח תיקון לא נשמר",
                "In guest mode a fix is not saved",
                "في وضع الضيف لا يُحفظ التصحيح");
        put("הקש לתיקון",
                "Tap to fix",
                "اضغط للتصحيح");
        phrase("הקש לתיקון",
                "Tap to fix",
                "اضغط للتصحيح");
        put("♪ צליל ואקולייזר: ",
                "♪ Sound and equalizer: ",
                "♪ الصوت والمعادل: ");
        phrase("♪ צליל ואקולייזר: ",
                "♪ Sound and equalizer: ",
                "♪ الصوت والمعادل: ");
        put("♪ צליל ואקולייזר",
                "♪ Sound and equalizer",
                "♪ الصوت والمعادل");
        phrase("♪ צליל ואקולייזר",
                "♪ Sound and equalizer",
                "♪ الصوت والمعادل");
        put("דרכי הצליל",
                "Sound ways",
                "طرق الصوت");
        phrase("דרכי הצליל",
                "Sound ways",
                "طرق الصوت");
        put("הצליל עכשיו",
                "Sound now",
                "الصوت الآن");
        phrase("הצליל עכשיו",
                "Sound now",
                "الصوت الآن");
        put("במכשיר הזה אין פאנל אקולייזר זמין לאפליקציה",
                "No equalizer panel is available to the app on this device",
                "لا لوحة معادل متاحة للتطبيق على هذا الجهاز");
        phrase("במכשיר הזה אין פאנל אקולייזר זמין לאפליקציה",
                "No equalizer panel is available to the app on this device",
                "لا لوحة معادل متاحة للتطبيق على هذا الجهاز");
        put("פאנל אקולייזר של המכשיר זמין",
                "The device equalizer panel is available",
                "لوحة معادل الجهاز متاحة");
        phrase("פאנל אקולייזר של המכשיר זמין",
                "The device equalizer panel is available",
                "لوحة معادل الجهاز متاحة");
        put("אין פאנל אקולייזר במכשיר",
                "No equalizer panel on the device",
                "لا لوحة معادل في الجهاز");
        phrase("אין פאנל אקולייזר במכשיר",
                "No equalizer panel on the device",
                "لا لوحة معادل في الجهاز");
        put("לא ניתן לקרוא את עוצמת המכשיר",
                "Cannot read the device volume",
                "لا يمكن قراءة مستوى صوت الجهاز");
        phrase("לא ניתן לקרוא את עוצמת המכשיר",
                "Cannot read the device volume",
                "لا يمكن قراءة مستوى صوت الجهاز");
        put("באורח צליל ואקולייזר עובדים, טמפו מטרונום לא נשמר",
                "In guest mode sound and equalizer work, metronome tempo is not saved",
                "في وضع الضيف يعمل الصوت والمعادل، ولا يُحفظ إيقاع المترونوم");
        phrase("באורח צליל ואקולייזר עובדים, טמפו מטרונום לא נשמר",
                "In guest mode sound and equalizer work, metronome tempo is not saved",
                "في وضع الضيف يعمل الصوت والمعادل، ولا يُحفظ إيقاع المترونوم");
        put("העוצמה כבר ב־0%, אין מה להשתיק",
                "Volume is already 0%, nothing to mute",
                "مستوى الصوت 0% بالفعل، لا شيء لكتمه");
        phrase("העוצמה כבר ב־0%, אין מה להשתיק",
                "Volume is already 0%, nothing to mute",
                "مستوى الصوت 0% بالفعل، لا شيء لكتمه");
        put("הצליל מושתק, החזר צליל קודם",
                "Sound is muted, restore sound first",
                "الصوت مكتوم، أعد الصوت أولًا");
        phrase("הצליל מושתק, החזר צליל קודם",
                "Sound is muted, restore sound first",
                "الصوت مكتوم، أعد الصوت أولًا");
        put("העוצמה כבר במקסימום",
                "Volume is already at maximum",
                "مستوى الصوت في الحد الأقصى بالفعل");
        phrase("העוצמה כבר במקסימום",
                "Volume is already at maximum",
                "مستوى الصوت في الحد الأقصى بالفعل");
        put("העוצמה כבר ב־0%",
                "Volume is already 0%",
                "مستوى الصوت 0% بالفعل");
        phrase("העוצמה כבר ב־0%",
                "Volume is already 0%",
                "مستوى الصوت 0% بالفعل");
        put("עוצמת המוזיקה במכשיר תעלה ל־",
                "Device music volume will rise to ",
                "سيرتفع مستوى موسيقى الجهاز إلى ");
        phrase("עוצמת המוזיקה במכשיר תעלה ל־",
                "Device music volume will rise to ",
                "سيرتفع مستوى موسيقى الجهاز إلى ");
        put("עוצמת המוזיקה במכשיר תרד ל־",
                "Device music volume will fall to ",
                "سينخفض مستوى موسيقى الجهاز إلى ");
        phrase("עוצמת המוזיקה במכשיר תרד ל־",
                "Device music volume will fall to ",
                "سينخفض مستوى موسيقى الجهاز إلى ");
        put("השיר ממשיך להתנגן בלי צליל",
                "The song keeps playing with no sound",
                "تستمر الأغنية دون صوت");
        phrase("השיר ממשיך להתנגן בלי צליל",
                "The song keeps playing with no sound",
                "تستمر الأغنية دون صوت");
        put("השיר ממשיך להתנגן",
                "The song keeps playing",
                "تستمر الأغنية في التشغيل");
        phrase("השיר ממשיך להתנגן",
                "The song keeps playing",
                "تستمر الأغنية في التشغيل");
        put("הצליל יחזור לעוצמה שלפני ההשתקה",
                "Sound will return to the volume from before muting",
                "سيعود الصوت إلى المستوى قبل الكتم");
        phrase("הצליל יחזור לעוצמה שלפני ההשתקה",
                "Sound will return to the volume from before muting",
                "سيعود الصوت إلى المستوى قبل الكتم");
        put("המוזיקה תושתק במכשיר",
                "Music will be muted on the device",
                "ستُكتم الموسيقى في الجهاز");
        phrase("המוזיקה תושתק במכשיר",
                "Music will be muted on the device",
                "ستُكتم الموسيقى في الجهاز");
        put("אפשר להחזיר צליל כאן מיד",
                "You can restore sound here at once",
                "يمكنك إعادة الصوت هنا فورًا");
        phrase("אפשר להחזיר צליל כאן מיד",
                "You can restore sound here at once",
                "يمكنك إعادة الصوت هنا فورًا");
        put("ייפתח פאנל האקולייזר של המכשיר מעל האפליקציה",
                "The device equalizer panel will open over the app",
                "ستُفتح لوحة معادل الجهاز فوق التطبيق");
        phrase("ייפתח פאנל האקולייזר של המכשיר מעל האפליקציה",
                "The device equalizer panel will open over the app",
                "ستُفتح لوحة معادل الجهاز فوق التطبيق");
        put("השינויים שם הם של המכשיר, לא של השיר",
                "Changes there belong to the device, not the song",
                "التغييرات هناك للجهاز، لا للأغنية");
        phrase("השינויים שם הם של המכשיר, לא של השיר",
                "Changes there belong to the device, not the song",
                "التغييرات هناك للجهاز، لا للأغنية");
        put("בחזרה הדיאלוג והתפריט נשארים כאן",
                "On return the dialog and menu stay here",
                "عند العودة يبقى الحوار والقائمة هنا");
        phrase("בחזרה הדיאלוג והתפריט נשארים כאן",
                "On return the dialog and menu stay here",
                "عند العودة يبقى الحوار والقائمة هنا");
        put("ייפתח דיאלוג מטרונום מעל הדיאלוג הזה",
                "A metronome dialog will open over this dialog",
                "سيُفتح حوار مترونوم فوق هذا الحوار");
        phrase("ייפתח דיאלוג מטרונום מעל הדיאלוג הזה",
                "A metronome dialog will open over this dialog",
                "سيُفتح حوار مترونوم فوق هذا الحوار");
        put("באורח הפעלה עובדת, טמפו לא נשמר",
                "In guest mode starting works, tempo is not saved",
                "في وضع الضيف يعمل التشغيل، ولا يُحفظ الإيقاع");
        phrase("באורח הפעלה עובדת, טמפו לא נשמר",
                "In guest mode starting works, tempo is not saved",
                "في وضع الضيف يعمل التشغيل، ولا يُحفظ الإيقاع");
        put("הדיאלוג נשאר מתחתיו",
                "The dialog stays under it",
                "يبقى الحوار تحته");
        phrase("הדיאלוג נשאר מתחתיו",
                "The dialog stays under it",
                "يبقى الحوار تحته");
        put("הגבר עוצמה — צעד אחד במכשיר",
                "Raise volume — one device step",
                "ارفع الصوت — خطوة واحدة في الجهاز");
        phrase("הגבר עוצמה — צעד אחד במכשיר",
                "Raise volume — one device step",
                "ارفع الصوت — خطوة واحدة في الجهاز");
        put("הנמך עוצמה — צעד אחד במכשיר",
                "Lower volume — one device step",
                "اخفض الصوت — خطوة واحدة في الجهاز");
        phrase("הנמך עוצמה — צעד אחד במכשיר",
                "Lower volume — one device step",
                "اخفض الصوت — خطوة واحدة في الجهاز");
        put("החזר צליל — ביטול ההשתקה",
                "Restore sound — undo muting",
                "أعد الصوت — إلغاء الكتم");
        phrase("החזר צליל — ביטול ההשתקה",
                "Restore sound — undo muting",
                "أعد الصوت — إلغاء الكتم");
        put("השתק — בלי לעצור את השיר",
                "Mute — without stopping the song",
                "اكتم — دون إيقاف الأغنية");
        phrase("השתק — בלי לעצור את השיר",
                "Mute — without stopping the song",
                "اكتم — دون إيقاف الأغنية");
        put("אקולייזר — פאנל הצליל של המכשיר",
                "Equalizer — the device sound panel",
                "المعادل — لوحة صوت الجهاز");
        phrase("אקולייזר — פאנל הצליל של המכשיר",
                "Equalizer — the device sound panel",
                "المعادل — لوحة صوت الجهاز");
        put("מטרונום — טמפו לתרגול",
                "Metronome — tempo for practice",
                "المترونوم — إيقاع للتدريب");
        phrase("מטרונום — טמפו לתרגול",
                "Metronome — tempo for practice",
                "المترونوم — إيقاع للتدريب");
        put("🔊 הגבר עוצמה (ל־",
                "🔊 Raise volume (to ",
                "🔊 ارفع الصوت (إلى ");
        phrase("🔊 הגבר עוצמה (ל־",
                "🔊 Raise volume (to ",
                "🔊 ارفع الصوت (إلى ");
        put("🔉 הנמך עוצמה (ל־",
                "🔉 Lower volume (to ",
                "🔉 اخفض الصوت (إلى ");
        phrase("🔉 הנמך עוצמה (ל־",
                "🔉 Lower volume (to ",
                "🔉 اخفض الصوت (إلى ");
        put("🔊 החזר צליל",
                "🔊 Restore sound",
                "🔊 أعد الصوت");
        phrase("🔊 החזר צליל",
                "🔊 Restore sound",
                "🔊 أعد الصوت");
        put("🔇 השתק",
                "🔇 Mute",
                "🔇 اكتم");
        phrase("🔇 השתק",
                "🔇 Mute",
                "🔇 اكتم");
        put("♩ מטרונום ",
                "♩ Metronome ",
                "♩ المترونوم ");
        phrase("♩ מטרונום ",
                "♩ Metronome ",
                "♩ المترونوم ");
        put("השיר מתנגן עכשיו",
                "The song is playing now",
                "الأغنية تعمل الآن");
        phrase("השיר מתנגן עכשיו",
                "The song is playing now",
                "الأغنية تعمل الآن");
        put("השיר מושהה כרגע",
                "The song is paused now",
                "الأغنية متوقفة مؤقتًا الآن");
        phrase("השיר מושהה כרגע",
                "The song is paused now",
                "الأغنية متوقفة مؤقتًا الآن");
        put("מטרונום פעיל, ",
                "Metronome on, ",
                "المترونوم يعمل، ");
        phrase("מטרונום פעיל, ",
                "Metronome on, ",
                "المترونوم يعمل، ");
        put("מטרונום כבוי, ",
                "Metronome off, ",
                "المترونوم متوقف، ");
        phrase("מטרונום כבוי, ",
                "Metronome off, ",
                "المترونوم متوقف، ");
        put(" פעימות לדקה",
                " beats per minute",
                " نبضة في الدقيقة");
        phrase(" פעימות לדקה",
                " beats per minute",
                " نبضة في الدقيقة");
        put("עוצמת מוזיקה ",
                "Music volume ",
                "مستوى الموسيقى ");
        phrase("עוצמת מוזיקה ",
                "Music volume ",
                "مستوى الموسيقى ");
        put("% (צעד ",
                "% (step ",
                "% (خطوة ");
        phrase("% (צעד ",
                "% (step ",
                "% (خطوة ");
        put("♪ צליל: מושתק",
                "♪ Sound: muted",
                "♪ الصوت: مكتوم");
        phrase("♪ צליל: מושתק",
                "♪ Sound: muted",
                "♪ الصوت: مكتوم");
        put("♪ צליל: לא ידוע",
                "♪ Sound: unknown",
                "♪ الصوت: غير معروف");
        phrase("♪ צליל: לא ידוע",
                "♪ Sound: unknown",
                "♪ الصوت: غير معروف");
        put("♪ צליל: ",
                "♪ Sound: ",
                "♪ الصوت: ");
        phrase("♪ צליל: ",
                "♪ Sound: ",
                "♪ الصوت: ");
        put("הצליל מושתק",
                "Sound is muted",
                "الصوت مكتوم");
        phrase("הצליל מושתק",
                "Sound is muted",
                "الصوت مكتوم");
        put("עוצמה ",
                "Volume ",
                "مستوى الصوت ");
        phrase("עוצמה ",
                "Volume ",
                "مستوى الصوت ");
        put("מושתק",
                "muted",
                "مكتوم");
        phrase("מושתק",
                "muted",
                "مكتوم");
        put("באורח שמירת מילה לא נשמרת",
                "In guest mode saving a word is not saved",
                "في وضع الضيف لا يُحفظ حفظ كلمة");
        phrase("באורח שמירת מילה לא נשמרת",
                "In guest mode saving a word is not saved",
                "في وضع الضيف لا يُحفظ حفظ كلمة");
        // UI60.1: הגדרות ומצב — כל חלק EN/AR
        put("⚙ הגדרות ומצב: ",
                "⚙ Settings and mode: ",
                "⚙ الإعدادات والوضع: ");
        phrase("⚙ הגדרות ומצב: ",
                "⚙ Settings and mode: ",
                "⚙ الإعدادات والوضع: ");
        put("⚙ הגדרות ומצב",
                "⚙ Settings and mode",
                "⚙ الإعدادات والوضع");
        phrase("⚙ הגדרות ומצב",
                "⚙ Settings and mode",
                "⚙ الإعدادات والوضع");
        put("הגדרות ומצב",
                "Settings and mode",
                "الإعدادات والوضع");
        phrase("הגדרות ומצב",
                "Settings and mode",
                "الإعدادات والوضع");
        put("דרכי ההגדרות והמצב",
                "Settings and mode ways",
                "طرق الإعدادات والوضع");
        phrase("דרכי ההגדרות והמצב",
                "Settings and mode ways",
                "طرق الإعدادات والوضع");
        put("השיר עכשיו",
                "The song now",
                "الأغنية الآن");
        phrase("השיר עכשיו",
                "The song now",
                "الأغنية الآن");
        put("נגן רגיל פעיל",
                "Regular player active",
                "المشغّل العادي فعّال");
        phrase("נגן רגיל פעיל",
                "Regular player active",
                "المشغّل العادي فعّال");
        put("נגן רגיל פעיל עכשיו",
                "Regular player active now",
                "المشغّل العادي فعّال الآن");
        phrase("נגן רגיל פעיל עכשיו",
                "Regular player active now",
                "المشغّل العادي فعّال الآن");
        put("ערכה בהירה",
                "Light theme",
                "مظهر فاتح");
        phrase("ערכה בהירה",
                "Light theme",
                "مظهر فاتح");
        put("שמע בלבד",
                "Audio only",
                "صوت فقط");
        phrase("שמע בלבד",
                "Audio only",
                "صوت فقط");
        put("סיסמה מוגדרת",
                "Password set",
                "كلمة السر مُعدّة");
        phrase("סיסמה מוגדרת",
                "Password set",
                "كلمة السر مُعدّة");
        put("אין סיסמה עדיין",
                "No password yet",
                "لا كلمة سر بعد");
        phrase("אין סיסמה עדיין",
                "No password yet",
                "لا كلمة سر بعد");
        put("המעבר לנגן הרגיל מוסתר",
                "Switching to the regular player is hidden",
                "الانتقال إلى المشغّل العادي مخفي");
        phrase("המעבר לנגן הרגיל מוסתר",
                "Switching to the regular player is hidden",
                "الانتقال إلى المشغّل العادي مخفي");
        put("המעבר לנגן הרגיל מוסתר מהתפריט",
                "Switching to the regular player is hidden from the menu",
                "الانتقال إلى المشغّل العادي مخفي من القائمة");
        phrase("המעבר לנגן הרגיל מוסתר מהתפריט",
                "Switching to the regular player is hidden from the menu",
                "الانتقال إلى المشغّل العادي مخفي من القائمة");
        put("המעבר לנגן הרגיל מוסתר בהגדרות",
                "Switching to the regular player is hidden in settings",
                "الانتقال إلى المشغّل العادي مخفي في الإعدادات");
        phrase("המעבר לנגן הרגיל מוסתר בהגדרות",
                "Switching to the regular player is hidden in settings",
                "الانتقال إلى المشغّل العادي مخفي في الإعدادات");
        put("מצב אורח",
                "Guest mode",
                "وضع الضيف");
        phrase("מצב אורח",
                "Guest mode",
                "وضع الضيف");
        put("⚙ הגדרות: רגיל",
                "⚙ Settings: regular",
                "⚙ الإعدادات: عادي");
        phrase("⚙ הגדרות: רגיל",
                "⚙ Settings: regular",
                "⚙ الإعدادات: عادي");
        put("⚙ הגדרות: כשר",
                "⚙ Settings: kosher",
                "⚙ الإعدادات: نقي");
        phrase("⚙ הגדרות: כשר",
                "⚙ Settings: kosher",
                "⚙ الإعدادات: نقي");
        put("⚙ הגדרות: ",
                "⚙ Settings: ",
                "⚙ الإعدادات: ");
        phrase("⚙ הגדרות: ",
                "⚙ Settings: ",
                "⚙ الإعدادات: ");
        put("רגיל",
                "regular",
                "عادي");
        phrase("רגיל",
                "regular",
                "عادي");
        put("כשר",
                "kosher",
                "نقي");
        phrase("כשר",
                "kosher",
                "نقي");
        put("אורח",
                "guest",
                "ضيف");
        phrase("אורח",
                "guest",
                "ضيف");
        put("מצב כשר עכשיו",
                "Kosher mode now",
                "الوضع النقي الآن");
        phrase("מצב כשר עכשיו",
                "Kosher mode now",
                "الوضع النقي الآن");
        put("שאלת שחזור מוגדרת",
                "Recovery question set",
                "سؤال الاسترداد مُعدّ");
        phrase("שאלת שחזור מוגדרת",
                "Recovery question set",
                "سؤال الاسترداد مُعدّ");
        put("בלי נעילה אוטומטית",
                "No auto-lock",
                "بدون قفل تلقائي");
        phrase("בלי נעילה אוטומטית",
                "No auto-lock",
                "بدون قفل تلقائي");
        put("נעילה אוטומטית מיד ביציאה",
                "Auto-lock immediately on exit",
                "قفل تلقائي فورًا عند الخروج");
        phrase("נעילה אוטומטית מיד ביציאה",
                "Auto-lock immediately on exit",
                "قفل تلقائي فورًا عند الخروج");
        put("נעילה אוטומטית אחרי ",
                "Auto-lock after ",
                "قفل تلقائي بعد ");
        phrase("נעילה אוטומטית אחרי ",
                "Auto-lock after ",
                "قفل تلقائي بعد ");
        put(" דקות",
                " minutes",
                " دقائق");
        phrase(" דקות",
                " minutes",
                " دقائق");
        put("נעילה חוזרת ביציאה מהנגן פעילה",
                "Relock on leaving the player is active",
                "إعادة القفل عند مغادرة المشغّل فعّالة");
        phrase("נעילה חוזרת ביציאה מהנגן פעילה",
                "Relock on leaving the player is active",
                "إعادة القفل عند مغادرة المشغّل فعّالة");
        put("נגן רגיל נפתח קודם בלי סיסמה",
                "The regular player opens first without a password",
                "يُفتح المشغّل العادي أولًا بدون كلمة سر");
        phrase("נגן רגיל נפתח קודם בלי סיסמה",
                "The regular player opens first without a password",
                "يُفتح المشغّل العادي أولًا بدون كلمة سر");
        put("בפתיחה הבאה תידרש סיסמה לנגן הרגיל",
                "Next time a password will be required for the regular player",
                "في المرة القادمة ستُطلب كلمة سر للمشغّل العادي");
        phrase("בפתיחה הבאה תידרש סיסמה לנגן הרגיל",
                "Next time a password will be required for the regular player",
                "في المرة القادمة ستُطلب كلمة سر للمشغّل العادي");
        put("מצב כשר נפתח קודם",
                "Kosher mode opens first",
                "يُفتح الوضع النقي أولًا");
        phrase("מצב כשר נפתח קודם",
                "Kosher mode opens first",
                "يُفتح الوضع النقي أولًا");
        put("באורח הגדרות נפתחות וסיסמה חדשה לא נקבעת",
                "In guest mode settings open and a new password is not set",
                "في وضع الضيف تُفتح الإعدادات ولا تُعيَّن كلمة سر جديدة");
        phrase("באורח הגדרות נפתחות וסיסמה חדשה לא נקבעת",
                "In guest mode settings open and a new password is not set",
                "في وضع الضيف تُفتح الإعدادات ولا تُعيَّن كلمة سر جديدة");
        put("כל ההגדרות — חיפוש הגדרה וכל המקטעים",
                "All settings — settings search and every section",
                "كل الإعدادات — بحث الإعدادات وكل الأقسام");
        phrase("כל ההגדרות — חיפוש הגדרה וכל המקטעים",
                "All settings — settings search and every section",
                "كل الإعدادات — بحث الإعدادات وكل الأقسام");
        put("הגדרות ניגון — איכות, שינה וניגון אוטומטי",
                "Playback settings — quality, sleep and autoplay",
                "إعدادات التشغيل — الجودة والنوم والتشغيل التلقائي");
        phrase("הגדרות ניגון — איכות, שינה וניגון אוטומטי",
                "Playback settings — quality, sleep and autoplay",
                "إعدادات التشغيل — الجودة والنوم والتشغيل التلقائي");
        put("מראה ותעתיק — ערכה, גופן ושכבות",
                "Look and transliteration — theme, font and layers",
                "المظهر والنقل الصوتي — المظهر والخط والطبقات");
        phrase("מראה ותעתיק — ערכה, גופן ושכבות",
                "Look and transliteration — theme, font and layers",
                "المظهر والنقل الصوتي — المظهر والخط والطبقات");
        put("פרטיות ובטיחות — אורח, נעילה ומחיקה",
                "Privacy and safety — guest, lock and deletion",
                "الخصوصية والأمان — الضيف والقفل والحذف");
        phrase("פרטיות ובטיחות — אורח, נעילה ומחיקה",
                "Privacy and safety — guest, lock and deletion",
                "الخصوصية والأمان — الضيف والقفل والحذف");
        put("אחסון — מטמון, אופליין וגיבוי",
                "Storage — cache, offline and backup",
                "التخزين — ذاكرة مؤقتة وغير متصل ونسخ احتياطي");
        phrase("אחסון — מטמון, אופליין וגיבוי",
                "Storage — cache, offline and backup",
                "التخزين — ذاكرة مؤقتة وغير متصل ونسخ احتياطي");
        put("מצב כשר וסיסמה — נעילה, הסתרה ושחזור",
                "Kosher mode and password — lock, hiding and recovery",
                "الوضع النقي وكلمة السر — القفل والإخفاء والاسترداد");
        phrase("מצב כשר וסיסמה — נעילה, הסתרה ושחזור",
                "Kosher mode and password — lock, hiding and recovery",
                "الوضع النقي وكلمة السر — القفل والإخفاء والاسترداد");
        put("חזור למצב כשר — שמע בלבד",
                "Back to kosher mode — audio only",
                "عودة إلى الوضع النقي — صوت فقط");
        phrase("חזור למצב כשר — שמע בלבד",
                "Back to kosher mode — audio only",
                "عودة إلى الوضع النقي — صوت فقط");
        put("עבור לנגן הרגיל — עם סיסמה",
                "Switch to the regular player — with a password",
                "انتقل إلى المشغّل العادي — بكلمة سر");
        phrase("עבור לנגן הרגיל — עם סיסמה",
                "Switch to the regular player — with a password",
                "انتقل إلى المشغّل العادي — بكلمة سر");
        put("עבור לנגן הרגיל — קביעת סיסמה",
                "Switch to the regular player — set a password",
                "انتقل إلى المشغّل العادي — تعيين كلمة سر");
        phrase("עבור לנגן הרגיל — קביעת סיסמה",
                "Switch to the regular player — set a password",
                "انتقل إلى المشغّل العادي — تعيين كلمة سر");
        put("⚙ פתח את כל ההגדרות",
                "⚙ Open all settings",
                "⚙ افتح كل الإعدادات");
        phrase("⚙ פתח את כל ההגדרות",
                "⚙ Open all settings",
                "⚙ افتح كل الإعدادات");
        put("⚙ פתח הגדרות ניגון",
                "⚙ Open playback settings",
                "⚙ افتح إعدادات التشغيل");
        phrase("⚙ פתח הגדרות ניגון",
                "⚙ Open playback settings",
                "⚙ افتح إعدادات التشغيل");
        put("א פתח מראה ותעתיק",
                "א Open look and transliteration",
                "א افتح المظهر والنقل الصوتي");
        phrase("א פתח מראה ותעתיק",
                "א Open look and transliteration",
                "א افتح المظهر والنقل الصوتي");
        put("⚙ פתח פרטיות ובטיחות",
                "⚙ Open privacy and safety",
                "⚙ افتح الخصوصية والأمان");
        phrase("⚙ פתח פרטיות ובטיחות",
                "⚙ Open privacy and safety",
                "⚙ افتح الخصوصية والأمان");
        put("⚙ פתח אחסון וגיבוי",
                "⚙ Open storage and backup",
                "⚙ افتح التخزين والنسخ الاحتياطي");
        phrase("⚙ פתח אחסון וגיבוי",
                "⚙ Open storage and backup",
                "⚙ افتح التخزين والنسخ الاحتياطي");
        put("⚙ פתח מצב כשר וסיסמה",
                "⚙ Open kosher mode and password",
                "⚙ افتح الوضع النقي وكلمة السر");
        phrase("⚙ פתח מצב כשר וסיסמה",
                "⚙ Open kosher mode and password",
                "⚙ افتح الوضع النقي وكلمة السر");
        put("עבור לנגן הרגיל",
                "Switch to the regular player",
                "انتقل إلى المشغّل العادي");
        phrase("עבור לנגן הרגיל",
                "Switch to the regular player",
                "انتقل إلى المشغّل العادي");
        put("קבע סיסמה ועבור לנגן הרגיל",
                "Set a password and switch to the regular player",
                "عيّن كلمة سر وانتقل إلى المشغّل العادي");
        phrase("קבע סיסמה ועבור לנגן הרגיל",
                "Set a password and switch to the regular player",
                "عيّن كلمة سر وانتقل إلى المشغّل العادي");
        put("במצב אורח לא קובעים סיסמה חדשה",
                "In guest mode a new password is not set",
                "في وضع الضيف لا تُعيَّن كلمة سر جديدة");
        phrase("במצב אורח לא קובעים סיסמה חדשה",
                "In guest mode a new password is not set",
                "في وضع الضيف لا تُعيَّن كلمة سر جديدة");
        put("הקובץ המקומי ממשיך להתנגן",
                "The local file keeps playing",
                "يستمر الملف المحلي في التشغيل");
        phrase("הקובץ המקומי ממשיך להתנגן",
                "The local file keeps playing",
                "يستمر الملف المحلي في التشغيل");
        put("הקובץ המקומי נשאר מושהה",
                "The local file stays paused",
                "يبقى الملف المحلي متوقفًا مؤقتًا");
        phrase("הקובץ המקומי נשאר מושהה",
                "The local file stays paused",
                "يبقى الملف المحلي متوقفًا مؤقتًا");
        put("השיר ייעצר כאן והמקום בשיר נשמר",
                "The song will stop here and its place is kept",
                "ستتوقف الأغنية هنا ويُحفظ موضعها");
        phrase("השיר ייעצר כאן והמקום בשיר נשמר",
                "The song will stop here and its place is kept",
                "ستتوقف الأغنية هنا ويُحفظ موضعها");
        put("השיר נשאר מושהה באותו מקום",
                "The song stays paused at the same place",
                "تبقى الأغنية متوقفة مؤقتًا في الموضع نفسه");
        phrase("השיר נשאר מושהה באותו מקום",
                "The song stays paused at the same place",
                "تبقى الأغنية متوقفة مؤقتًا في الموضع نفسه");
        put("הנגן ייבנה מחדש במצב כשר",
                "The player will rebuild in kosher mode",
                "سيُعاد بناء المشغّل في الوضع النقي");
        phrase("הנגן ייבנה מחדש במצב כשר",
                "The player will rebuild in kosher mode",
                "سيُعاد بناء المشغّل في الوضع النقي");
        put("ייפתח שדה סיסמה",
                "A password field will open",
                "سيُفتح حقل كلمة سر");
        phrase("ייפתח שדה סיסמה",
                "A password field will open",
                "سيُفتح حقل كلمة سر");
        put("ייפתח שדה לקביעת סיסמה חדשה",
                "A field will open to set a new password",
                "سيُفتح حقل لتعيين كلمة سر جديدة");
        phrase("ייפתח שדה לקביעת סיסמה חדשה",
                "A field will open to set a new password",
                "سيُفتح حقل لتعيين كلمة سر جديدة");
        put("מעכשיו המעבר לנגן הרגיל ידרוש אותה",
                "From now on switching to the regular player will require it",
                "من الآن سيتطلب الانتقال إلى المشغّل العادي كلمة السر");
        phrase("מעכשיו המעבר לנגן הרגיל ידרוש אותה",
                "From now on switching to the regular player will require it",
                "من الآن سيتطلب الانتقال إلى المشغّل العادي كلمة السر");
        put("אחרי האישור הניגון ימשיך מיד בנגן הרגיל",
                "After approval playback will continue at once in the regular player",
                "بعد الموافقة سيستمر التشغيل فورًا في المشغّل العادي");
        phrase("אחרי האישור הניגון ימשיך מיד בנגן הרגיל",
                "After approval playback will continue at once in the regular player",
                "بعد الموافقة سيستمر التشغيل فورًا في المشغّل العادي");
        put("אם שמע נשמע ממקום אחר, עצור אותו שם",
                "If audio is heard from elsewhere, stop it there",
                "إذا سُمع صوت من مكان آخر، أوقفه هناك");
        phrase("אם שמע נשמע ממקום אחר, עצור אותו שם",
                "If audio is heard from elsewhere, stop it there",
                "إذا سُمع صوت من مكان آخر، أوقفه هناك");
        put("אחרי האישור השיר נשאר מושהה עד לחיצת ניגון",
                "After approval the song stays paused until a play tap",
                "بعد الموافقة تبقى الأغنية متوقفة مؤقتًا حتى ضغطة تشغيل");
        phrase("אחרי האישור השיר נשאר מושהה עד לחיצת ניגון",
                "After approval the song stays paused until a play tap",
                "بعد الموافقة تبقى الأغنية متوقفة مؤقتًا حتى ضغطة تشغيل");
        put("ייפתח מסך ההגדרות ומקטע הניגון יהיה פתוח",
                "The settings screen will open with the playback section open",
                "ستُفتح شاشة الإعدادات وقسم التشغيل مفتوح");
        phrase("ייפתח מסך ההגדרות ומקטע הניגון יהיה פתוח",
                "The settings screen will open with the playback section open",
                "ستُفتح شاشة الإعدادات وقسم التشغيل مفتوح");
        put("ייפתח מסך ההגדרות ומקטע המראה והתעתיק יהיה פתוח",
                "The settings screen will open with the look and transliteration section open",
                "ستُفتح شاشة الإعدادات وقسم المظهر والنقل الصوتي مفتوح");
        phrase("ייפתח מסך ההגדרות ומקטע המראה והתעתיק יהיה פתוח",
                "The settings screen will open with the look and transliteration section open",
                "ستُفتح شاشة الإعدادات وقسم المظهر والنقل الصوتي مفتوح");
        put("ייפתח מסך ההגדרות ומקטע הפרטיות והבטיחות יהיה פתוח",
                "The settings screen will open with the privacy and safety section open",
                "ستُفتح شاشة الإعدادات وقسم الخصوصية والأمان مفتوح");
        phrase("ייפתח מסך ההגדרות ומקטע הפרטיות והבטיחות יהיה פתוח",
                "The settings screen will open with the privacy and safety section open",
                "ستُفتح شاشة الإعدادات وقسم الخصوصية والأمان مفتوح");
        put("ייפתח מסך ההגדרות ומקטע האחסון יהיה פתוח",
                "The settings screen will open with the storage section open",
                "ستُفتح شاشة الإعدادات وقسم التخزين مفتوح");
        phrase("ייפתח מסך ההגדרות ומקטע האחסון יהיה פתוח",
                "The settings screen will open with the storage section open",
                "ستُفتح شاشة الإعدادات وقسم التخزين مفتوح");
        put("ייפתח מסך ההגדרות ואפשרויות המצב והסיסמה יהיו פתוחות למעלה",
                "The settings screen will open with mode and password options open at the top",
                "ستُفتح شاشة الإعدادات وخيارات الوضع وكلمة السر مفتوحة في الأعلى");
        phrase("ייפתח מסך ההגדרות ואפשרויות המצב והסיסמה יהיו פתוחות למעלה",
                "The settings screen will open with mode and password options open at the top",
                "ستُفتح شاشة الإعدادات وخيارات الوضع وكلمة السر مفتوحة في الأعلى");
        put("ייפתח מסך ההגדרות עם חיפוש הגדרה למעלה",
                "The settings screen will open with settings search at the top",
                "ستُفتح شاشة الإعدادات وبحث الإعدادات في الأعلى");
        phrase("ייפתח מסך ההגדרות עם חיפוש הגדרה למעלה",
                "The settings screen will open with settings search at the top",
                "ستُفتح شاشة الإعدادات وبحث الإعدادات في الأعلى");
        put("חיפוש ההגדרות ינוקה",
                "The settings search will be cleared",
                "سيُمسح بحث الإعدادات");
        phrase("חיפוש ההגדרות ינוקה",
                "The settings search will be cleared",
                "سيُمسح بحث الإعدادات");
        put("השיר ממשיך כפי שהוא",
                "The song continues as it is",
                "تستمر الأغنية كما هي");
        phrase("השיר ממשיך כפי שהוא",
                "The song continues as it is",
                "تستمر الأغنية كما هي");
        put("השיר נשאר מושהה",
                "The song stays paused",
                "تبقى الأغنية متوقفة مؤقتًا");
        phrase("השיר נשאר מושהה",
                "The song stays paused",
                "تبقى الأغنية متوقفة مؤقتًا");
        put("חזרה לנגן תנעל למצב כשר",
                "Returning to the player will lock to kosher mode",
                "العودة إلى المشغّل ستقفل إلى الوضع النقي");
        phrase("חזרה לנגן תנעל למצב כשר",
                "Returning to the player will lock to kosher mode",
                "العودة إلى المشغّل ستقفل إلى الوضع النقي");
        put("אפשר לחזור לנגן בכפתור החזרה",
                "You can return to the player with the back button",
                "يمكن العودة إلى المشغّل بزر الرجوع");
        phrase("אפשר לחזור לנגן בכפתור החזרה",
                "You can return to the player with the back button",
                "يمكن العودة إلى المشغّل بزر الرجوع");
        put("פתיחת הנגן הרגיל",
                "Opening the regular player",
                "فتح المشغّل العادي");
        phrase("פתיחת הנגן הרגיל",
                "Opening the regular player",
                "فتح المشغّل العادي");
        put("הגדרת סיסמה לנגן הרגיל",
                "Setting a password for the regular player",
                "تعيين كلمة سر للمشغّل العادي");
        phrase("הגדרת סיסמה לנגן הרגיל",
                "Setting a password for the regular player",
                "تعيين كلمة سر للمشغّل العادي");
        put("הזן את הסיסמה שבחרת כדי לעבור לנגן הרגיל.",
                "Enter the password you chose to switch to the regular player.",
                "أدخل كلمة السر التي اخترتها للانتقال إلى المشغّل العادي.");
        phrase("הזן את הסיסמה שבחרת כדי לעבור לנגן הרגיל.",
                "Enter the password you chose to switch to the regular player.",
                "أدخل كلمة السر التي اخترتها للانتقال إلى المشغّل العادي.");
        put("בחר סיסמה. מעבר לנגן הרגיל ידרוש אותה מעכשיו.",
                "Choose a password. Switching to the regular player will require it from now on.",
                "اختر كلمة سر. سيتطلب الانتقال إلى المشغّل العادي كلمة السر من الآن.");
        phrase("בחר סיסמה. מעבר לנגן הרגיל ידרוש אותה מעכשיו.",
                "Choose a password. Switching to the regular player will require it from now on.",
                "اختر كلمة سر. سيتطلب الانتقال إلى المشغّل العادي كلمة السر من الآن.");
        put("סיסמה חדשה לנגן הרגיל",
                "New password for the regular player",
                "كلمة سر جديدة للمشغّل العادي");
        phrase("סיסמה חדשה לנגן הרגיל",
                "New password for the regular player",
                "كلمة سر جديدة للمشغّل العادي");
        put("סיסמת הנגן הרגיל",
                "Regular player password",
                "كلمة سر المشغّل العادي");
        phrase("סיסמת הנגן הרגיל",
                "Regular player password",
                "كلمة سر المشغّل العادي");
        put("הנגן הרגיל ננעל אוטומטית, מצב כשר פעיל",
                "The regular player locked automatically, kosher mode is active",
                "قُفل المشغّل العادي تلقائيًا، الوضع النقي فعّال");
        phrase("הנגן הרגיל ננעל אוטומטית, מצב כשר פעיל",
                "The regular player locked automatically, kosher mode is active",
                "قُفل المشغّل العادي تلقائيًا، الوضع النقي فعّال");
        phrase("לא זמין כרגע",
                "Not available now",
                "غير متاح الآن");
        phrase("סיסמה של 4 תווים לפחות",
                "Password of at least 4 characters",
                "كلمة سر من 4 أحرف على الأقل");
        phrase("חזור למצב כשר",
                "Back to kosher mode",
                "عودة إلى الوضع النقي");
        phrase("ערכה כהה",
                "Dark theme",
                "مظهر داكن");
        phrase("מצב כשר",
                "Kosher mode",
                "الوضع النقي");
        // UI60.0: קפיצות ומבנה — כל חלק EN/AR
        put("⏮ מקטע קודם: בית",
                "⏮ Previous section: verse",
                "⏮ القسم السابق: مقطع");
        phrase("⏮ מקטע קודם: בית",
                "⏮ Previous section: verse",
                "⏮ القسم السابق: مقطع");
        put("⏮ מקטע קודם: פזמון",
                "⏮ Previous section: chorus",
                "⏮ القسم السابق: لازمة");
        phrase("⏮ מקטע קודם: פזמון",
                "⏮ Previous section: chorus",
                "⏮ القسم السابق: لازمة");
        put("מקטע הבא ⏭: בית",
                "Next section ⏭: verse",
                "القسم التالي ⏭: مقطع");
        phrase("מקטע הבא ⏭: בית",
                "Next section ⏭: verse",
                "القسم التالي ⏭: مقطع");
        put("מקטע הבא ⏭: פזמון",
                "Next section ⏭: chorus",
                "القسم التالي ⏭: لازمة");
        phrase("מקטע הבא ⏭: פזמון",
                "Next section ⏭: chorus",
                "القسم التالي ⏭: لازمة");
        put("ייפתח שדה להדבקת מילים בערבית, שורה בכל שורה",
                "A field will open to paste Arabic lyrics, one line per line",
                "سيُفتح حقل للصق كلمات عربية، سطر في كل سطر");
        phrase("ייפתח שדה להדבקת מילים בערבית, שורה בכל שורה",
                "A field will open to paste Arabic lyrics, one line per line",
                "سيُفتح حقل للصق كلمات عربية، سطر في كل سطر");
        put("⏩ קפיצות ומבנה: ",
                "⏩ Jumps and structure: ",
                "⏩ القفزات والبنية: ");
        phrase("⏩ קפיצות ומבנה: ",
                "⏩ Jumps and structure: ",
                "⏩ القفزات والبنية: ");
        put("⏩ קפיצות ומבנה",
                "⏩ Jumps and structure",
                "⏩ القفزات والبنية");
        phrase("⏩ קפיצות ומבנה",
                "⏩ Jumps and structure",
                "⏩ القفزات والبنية");
        put("קפיצות ומבנה",
                "Jumps and structure",
                "القفزات والبنية");
        phrase("קפיצות ומבנה",
                "Jumps and structure",
                "القفزات والبنية");
        put("המקום בשיר עכשיו",
                "Place in the song now",
                "الموضع في الأغنية الآن");
        phrase("המקום בשיר עכשיו",
                "Place in the song now",
                "الموضع في الأغنية الآن");
        put("דרכי הקפיצה",
                "Jump ways",
                "طرق القفز");
        phrase("דרכי הקפיצה",
                "Jump ways",
                "طرق القفز");
        put("מקטעי השיר",
                "Song sections",
                "أقسام الأغنية");
        phrase("מקטעי השיר",
                "Song sections",
                "أقسام الأغنية");
        put("⏩ קפיצה: אין מילים",
                "⏩ Jump: no lyrics",
                "⏩ قفز: لا كلمات");
        phrase("⏩ קפיצה: אין מילים",
                "⏩ Jump: no lyrics",
                "⏩ قفز: لا كلمات");
        put("⏩ קפיצה: שורה ",
                "⏩ Jump: line ",
                "⏩ قفز: سطر ");
        phrase("⏩ קפיצה: שורה ",
                "⏩ Jump: line ",
                "⏩ قفز: سطر ");
        put("⏩ קפיצה: מקטע אחד",
                "⏩ Jump: one section",
                "⏩ قفز: قسم واحد");
        phrase("⏩ קפיצה: מקטע אחד",
                "⏩ Jump: one section",
                "⏩ قفز: قسم واحد");
        put("⏩ קפיצה: ",
                "⏩ Jump: ",
                "⏩ قفز: ");
        phrase("⏩ קפיצה: ",
                "⏩ Jump: ",
                "⏩ قفز: ");
        put("מקטע נוכחי: פזמון",
                "Current section: chorus",
                "القسم الحالي: لازمة");
        phrase("מקטע נוכחי: פזמון",
                "Current section: chorus",
                "القسم الحالي: لازمة");
        put("מקטע נוכחי: בית",
                "Current section: verse",
                "القسم الحالي: مقطع");
        phrase("מקטע נוכחי: בית",
                "Current section: verse",
                "القسم الحالي: مقطع");
        put("מקטע: פזמון",
                "Section: chorus",
                "القسم: لازمة");
        phrase("מקטע: פזמון",
                "Section: chorus",
                "القسم: لازمة");
        put("מקטע: בית",
                "Section: verse",
                "القسم: مقطع");
        phrase("מקטע: בית",
                "Section: verse",
                "القسم: مقطع");
        put("מקטע אחד",
                "One section",
                "قسم واحد");
        phrase("מקטע אחד",
                "One section",
                "قسم واحد");
        put(" מקטעים",
                " sections",
                " أقسام");
        phrase(" מקטעים",
                " sections",
                " أقسام");
        put("שורה ",
                "Line ",
                "سطر ");
        phrase("שורה ",
                "Line ",
                "سطر ");
        put(" מתוך ",
                " of ",
                " من ");
        phrase(" מתוך ",
                " of ",
                " من ");
        put(" פעמים",
                " times",
                " مرات");
        phrase(" פעמים",
                " times",
                " مرات");
        put("עוד אין שורה נוכחית",
                "No current line yet",
                "لا سطر حاليًا بعد");
        phrase("עוד אין שורה נוכחית",
                "No current line yet",
                "لا سطر حاليًا بعد");
        put("באורח קפיצות עובדות",
                "In guest mode jumps work",
                "في وضع الضيف تعمل القفزات");
        phrase("באורח קפיצות עובדות",
                "In guest mode jumps work",
                "في وضع الضيف تعمل القفزات");
        put("חזור 3 שורות — אחורה בשיר",
                "Back 3 lines — earlier in the song",
                "رجوع 3 أسطر — إلى موضع أبكر في الأغنية");
        phrase("חזור 3 שורות — אחורה בשיר",
                "Back 3 lines — earlier in the song",
                "رجوع 3 أسطر — إلى موضع أبكر في الأغنية");
        put("קפוץ לפזמון — הפזמון הבא",
                "Jump to chorus — the next chorus",
                "اقفز إلى اللازمة — اللازمة التالية");
        phrase("קפוץ לפזמון — הפזמון הבא",
                "Jump to chorus — the next chorus",
                "اقفز إلى اللازمة — اللازمة التالية");
        put("דלג הקדמה — לשורה הראשונה",
                "Skip intro — to the first line",
                "تخطَّ المقدمة — إلى السطر الأول");
        phrase("דלג הקדמה — לשורה הראשונה",
                "Skip intro — to the first line",
                "تخطَّ المقدمة — إلى السطر الأول");
        put("מקטע קודם — אחורה למקטע",
                "Previous section — back to a section",
                "القسم السابق — رجوعًا إلى قسم");
        phrase("מקטע קודם — אחורה למקטע",
                "Previous section — back to a section",
                "القسم السابق — رجوعًا إلى قسم");
        put("מקטע הבא — לתחילת המקטע הבא",
                "Next section — to the start of the next section",
                "القسم التالي — إلى بداية القسم التالي");
        phrase("מקטע הבא — לתחילת המקטע הבא",
                "Next section — to the start of the next section",
                "القسم التالي — إلى بداية القسم التالي");
        put("השיר יקפוץ לשורה ",
                "The song will jump to line ",
                "ستقفز الأغنية إلى السطر ");
        phrase("השיר יקפוץ לשורה ",
                "The song will jump to line ",
                "ستقفز الأغنية إلى السطر ");
        put("המקום החדש ממתין ללחיצת ניגון",
                "The new place waits for a play tap",
                "الموضع الجديد ينتظر ضغطة تشغيل");
        phrase("המקום החדש ממתין ללחיצת ניגון",
                "The new place waits for a play tap",
                "الموضع الجديد ينتظر ضغطة تشغيل");
        put("הניגון ימשיך מהמקום החדש",
                "Playback will continue from the new place",
                "سيستمر التشغيل من الموضع الجديد");
        phrase("הניגון ימשיך מהמקום החדש",
                "Playback will continue from the new place",
                "سيستمر التشغيل من الموضع الجديد");
        put("הדיאלוג נשאר פתוח ומתעדכן",
                "The dialog stays open and updates",
                "يبقى مربع الحوار مفتوحًا ويتحدّث");
        phrase("הדיאלוג נשאר פתוח ומתעדכן",
                "The dialog stays open and updates",
                "يبقى مربع الحوار مفتوحًا ويتحدّث");
        put("הדיאלוג ייסגר",
                "The dialog will close",
                "سيُغلق مربع الحوار");
        phrase("הדיאלוג ייסגר",
                "The dialog will close",
                "سيُغلق مربع الحوار");
        put("התפריט נשאר מתחת",
                "The menu stays underneath",
                "تبقى القائمة أسفله");
        phrase("התפריט נשאר מתחת",
                "The menu stays underneath",
                "تبقى القائمة أسفله");
        put("כבר יש מילים לשיר הזה",
                "This song already has lyrics",
                "لهذه الأغنية كلمات بالفعل");
        phrase("כבר יש מילים לשיר הזה",
                "This song already has lyrics",
                "لهذه الأغنية كلمات بالفعل");
        put("כבר בתחילת השיר",
                "Already at the start of the song",
                "في بداية الأغنية بالفعل");
        phrase("כבר בתחילת השיר",
                "Already at the start of the song",
                "في بداية الأغنية بالفعل");
        put("אין הקדמה לדלג",
                "No intro to skip",
                "لا مقدمة لتخطّيها");
        phrase("אין הקדמה לדלג",
                "No intro to skip",
                "لا مقدمة لتخطّيها");
        put("מקטע נוכחי",
                "Current section",
                "القسم الحالي");
        phrase("מקטע נוכחי",
                "Current section",
                "القسم الحالي");
        // UI59.9: חלון צף — כל חלק EN/AR
        put("⧉ חלון צף: ",
                "⧉ Floating window: ",
                "⧉ نافذة عائمة: ");
        phrase("⧉ חלון צף: ",
                "⧉ Floating window: ",
                "⧉ نافذة عائمة: ");
        put("⧉ חלון צף",
                "⧉ Floating window",
                "⧉ نافذة عائمة");
        phrase("⧉ חלון צף",
                "⧉ Floating window",
                "⧉ نافذة عائمة");
        put("החלון הצף עכשיו",
                "Floating window now",
                "النافذة العائمة الآن");
        phrase("החלון הצף עכשיו",
                "Floating window now",
                "النافذة العائمة الآن");
        put("דרכי החלון הצף",
                "Floating window ways",
                "طرق النافذة العائمة");
        phrase("דרכי החלון הצף",
                "Floating window ways",
                "طرق النافذة العائمة");
        put("תעתיק צף פעיל ✓",
                "Floating transliteration on ✓",
                "النقل الصوتي العائم يعمل ✓");
        phrase("תעתיק צף פעיל ✓",
                "Floating transliteration on ✓",
                "النقل الصوتي العائم يعمل ✓");
        put("תעתיק צף פעיל עכשיו",
                "Floating transliteration is on now",
                "النقل الصوتي العائم يعمل الآن");
        phrase("תעתיק צף פעיל עכשיו",
                "Floating transliteration is on now",
                "النقل الصوتي العائم يعمل الآن");
        put("תעתיק צף כבוי",
                "Floating transliteration off",
                "النقل الصوتي العائم متوقف");
        phrase("תעתיק צף כבוי",
                "Floating transliteration off",
                "النقل الصوتي العائم متوقف");
        put("הרשאת הצגה מעל אפליקציות מאושרת",
                "Display-over-apps permission granted",
                "إذن العرض فوق التطبيقات ممنوح");
        phrase("הרשאת הצגה מעל אפליקציות מאושרת",
                "Display-over-apps permission granted",
                "إذن العرض فوق التطبيقات ممنوح");
        put("צריך הרשאת הצגה מעל אפליקציות",
                "Display-over-apps permission needed",
                "يلزم إذن العرض فوق التطبيقات");
        phrase("צריך הרשאת הצגה מעל אפליקציות",
                "Display-over-apps permission needed",
                "يلزم إذن العرض فوق التطبيقات");
        put("אין עדיין הרשאת הצגה מעל אפליקציות",
                "No display-over-apps permission yet",
                "لا إذن عرض فوق التطبيقات بعد");
        phrase("אין עדיין הרשאת הצגה מעל אפליקציות",
                "No display-over-apps permission yet",
                "لا إذن عرض فوق التطبيقات بعد");
        put("נגן צף זמין",
                "Floating player available",
                "المشغّل العائم متاح");
        phrase("נגן צף זמין",
                "Floating player available",
                "المشغّل العائم متاح");
        put("נגן צף לא נתמך במכשיר",
                "Floating player not supported on device",
                "المشغّل العائم غير مدعوم في الجهاز");
        phrase("נגן צף לא נתמך במכשיר",
                "Floating player not supported on device",
                "المشغّل العائم غير مدعوم في الجهاز");
        put("נגן צף נתמך במכשיר",
                "Floating player supported on device",
                "المشغّل العائم مدعوم في الجهاز");
        phrase("נגן צף נתמך במכשיר",
                "Floating player supported on device",
                "المشغّل العائم مدعوم في الجهاز");
        put("המכשיר לא תומך בנגן צף",
                "This device does not support a floating player",
                "هذا الجهاز لا يدعم مشغّلًا عائمًا");
        phrase("המכשיר לא תומך בנגן צף",
                "This device does not support a floating player",
                "هذا الجهاز لا يدعم مشغّلًا عائمًا");
        put("⧉ צף: פעיל ✓",
                "⧉ Floating: on ✓",
                "⧉ عائم: يعمل ✓");
        phrase("⧉ צף: פעיל ✓",
                "⧉ Floating: on ✓",
                "⧉ عائم: يعمل ✓");
        put("⧉ צף: צריך הרשאה",
                "⧉ Floating: permission needed",
                "⧉ عائم: يلزم إذن");
        phrase("⧉ צף: צריך הרשאה",
                "⧉ Floating: permission needed",
                "⧉ عائم: يلزم إذن");
        put("⧉ צף: נגן ותעתיק",
                "⧉ Floating: player and transliteration",
                "⧉ عائم: مشغّل ونقل صوتي");
        phrase("⧉ צף: נגן ותעתיק",
                "⧉ Floating: player and transliteration",
                "⧉ عائم: مشغّل ونقل صوتي");
        put("⧉ צף: כבוי",
                "⧉ Floating: off",
                "⧉ عائم: متوقف");
        phrase("⧉ צף: כבוי",
                "⧉ Floating: off",
                "⧉ عائم: متوقف");
        put("באורח חלון צף עובד",
                "In guest mode the floating window works",
                "في وضع الضيف تعمل النافذة العائمة");
        phrase("באורח חלון צף עובד",
                "In guest mode the floating window works",
                "في وضع الضيف تعمل النافذة العائمة");
        put("סגור תעתיק צף — החלון ייעלם",
                "Close floating transliteration — the window will disappear",
                "أغلق النقل الصوتي العائم — ستختفي النافذة");
        phrase("סגור תעתיק צף — החלון ייעלם",
                "Close floating transliteration — the window will disappear",
                "أغلق النقل الصوتي العائم — ستختفي النافذة");
        put("תעתיק צף — השורה הנוכחית מעל אפליקציות אחרות",
                "Floating transliteration — the current line over other apps",
                "نقل صوتي عائم — السطر الحالي فوق تطبيقات أخرى");
        phrase("תעתיק צף — השורה הנוכחית מעל אפליקציות אחרות",
                "Floating transliteration — the current line over other apps",
                "نقل صوتي عائم — السطر الحالي فوق تطبيقات أخرى");
        put("הרשאת הצגה מעל אפליקציות — כבר מאושרת",
                "Display-over-apps permission — already granted",
                "إذن العرض فوق التطبيقات — ممنوح بالفعل");
        phrase("הרשאת הצגה מעל אפליקציות — כבר מאושרת",
                "Display-over-apps permission — already granted",
                "إذن العرض فوق التطبيقات — ممنوح بالفعل");
        put("הרשאת הצגה מעל אפליקציות — אישור בהגדרות המכשיר",
                "Display-over-apps permission — approve in device settings",
                "إذن العرض فوق التطبيقات — الموافقة في إعدادات الجهاز");
        phrase("הרשאת הצגה מעל אפליקציות — אישור בהגדרות המכשיר",
                "Display-over-apps permission — approve in device settings",
                "إذن العرض فوق التطبيقات — الموافقة في إعدادات الجهاز");
        put("נגן צף — הנגן בחלון קטן מעל אפליקציות אחרות",
                "Floating player — the player in a small window over other apps",
                "مشغّل عائم — المشغّل في نافذة صغيرة فوق تطبيقات أخرى");
        phrase("נגן צף — הנגן בחלון קטן מעל אפליקציות אחרות",
                "Floating player — the player in a small window over other apps",
                "مشغّل عائم — المشغّل في نافذة صغيرة فوق تطبيقات أخرى");
        put("⧉ סגור תעתיק צף ✓",
                "⧉ Close floating transliteration ✓",
                "⧉ أغلق النقل الصوتي العائم ✓");
        phrase("⧉ סגור תעתיק צף ✓",
                "⧉ Close floating transliteration ✓",
                "⧉ أغلق النقل الصوتي العائم ✓");
        put("⧉ הפעל תעתיק צף",
                "⧉ Turn on floating transliteration",
                "⧉ شغّل النقل الصوتي العائم");
        phrase("⧉ הפעל תעתיק צף",
                "⧉ Turn on floating transliteration",
                "⧉ شغّل النقل الصوتي العائم");
        put("הרשאה מאושרת ✓",
                "Permission granted ✓",
                "الإذن ممنوح ✓");
        phrase("הרשאה מאושרת ✓",
                "Permission granted ✓",
                "الإذن ممنوح ✓");
        put("פתח הגדרות הרשאה",
                "Open permission settings",
                "افتح إعدادات الإذن");
        phrase("פתח הגדרות הרשאה",
                "Open permission settings",
                "افتح إعدادات الإذن");
        put("⧉ פתח נגן צף",
                "⧉ Open floating player",
                "⧉ افتح المشغّل العائم");
        phrase("⧉ פתח נגן צף",
                "⧉ Open floating player",
                "⧉ افتح المشغّل العائم");
        put("צריך קודם הרשאת הצגה מעל אפליקציות",
                "Display-over-apps permission is needed first",
                "يلزم أولًا إذن العرض فوق التطبيقات");
        phrase("צריך קודם הרשאת הצגה מעל אפליקציות",
                "Display-over-apps permission is needed first",
                "يلزم أولًا إذن العرض فوق التطبيقات");
        put("ההרשאה כבר מאושרת, אין מה לאשר",
                "Permission is already granted, nothing to approve",
                "الإذن ممنوح بالفعل، لا شيء للموافقة عليه");
        phrase("ההרשאה כבר מאושרת, אין מה לאשר",
                "Permission is already granted, nothing to approve",
                "الإذن ممنوح بالفعل، لا شيء للموافقة عليه");
        put("במצב כשר אין נגן צף, אפשר תעתיק צף",
                "In kosher mode there is no floating player, floating transliteration is available",
                "في الوضع الكوشير لا مشغّل عائم، والنقل الصوتي العائم متاح");
        phrase("במצב כשר אין נגן צף, אפשר תעתיק צף",
                "In kosher mode there is no floating player, floating transliteration is available",
                "في الوضع الكوشير لا مشغّل عائم، والنقل الصوتي العائم متاح");
        put("בקובץ מקומי אין נגן צף, אפשר תעתיק צף",
                "For a local file there is no floating player, floating transliteration is available",
                "لملف محلي لا مشغّل عائم، والنقل الصوتي العائم متاح");
        phrase("בקובץ מקומי אין נגן צף, אפשר תעתיק צף",
                "For a local file there is no floating player, floating transliteration is available",
                "لملف محلي لا مشغّل عائم، والنقل الصوتي العائم متاح");
        put("החלון הצף ייסגר",
                "The floating window will close",
                "ستُغلق النافذة العائمة");
        phrase("החלון הצף ייסגר",
                "The floating window will close",
                "ستُغلق النافذة العائمة");
        put("השיר ממשיך",
                "The song continues",
                "تستمر الأغنية");
        phrase("השיר ממשיך",
                "The song continues",
                "تستمر الأغنية");
        put("ייפתח חלון קטן עם השורה הנוכחית מעל אפליקציות אחרות",
                "A small window with the current line will open over other apps",
                "ستُفتح نافذة صغيرة بالسطر الحالي فوق تطبيقات أخرى");
        phrase("ייפתח חלון קטן עם השורה הנוכחית מעל אפליקציות אחרות",
                "A small window with the current line will open over other apps",
                "ستُفتح نافذة صغيرة بالسطر الحالي فوق تطبيقات أخرى");
        put("אפשר לגרור אותו",
                "You can drag it",
                "يمكن سحبها");
        phrase("אפשר לגרור אותו",
                "You can drag it",
                "يمكن سحبها");
        put("✕ עליו סוגר אותו",
                "Its ✕ closes it",
                "زر ✕ عليها يغلقها");
        phrase("✕ עליו סוגר אותו",
                "Its ✕ closes it",
                "زر ✕ عليها يغلقها");
        put("ייפתח מסך ההרשאה בהגדרות המכשיר",
                "The permission screen will open in device settings",
                "ستُفتح شاشة الإذن في إعدادات الجهاز");
        phrase("ייפתח מסך ההרשאה בהגדרות המכשיר",
                "The permission screen will open in device settings",
                "ستُفتح شاشة الإذن في إعدادات الجهاز");
        put("האפליקציה תישאר מאחור",
                "The app will stay behind",
                "سيبقى التطبيق في الخلف");
        phrase("האפליקציה תישאר מאחור",
                "The app will stay behind",
                "سيبقى التطبيق في الخلف");
        put("אחרי האישור חוזרים לכאן ומפעילים תעתיק צף",
                "After approving, come back here and turn on floating transliteration",
                "بعد الموافقة عد إلى هنا وشغّل النقل الصوتي العائم");
        phrase("אחרי האישור חוזרים לכאן ומפעילים תעתיק צף",
                "After approving, come back here and turn on floating transliteration",
                "بعد الموافقة عد إلى هنا وشغّل النقل الصوتي العائم");
        put("הנגן יעבור לחלון קטן מעל אפליקציות אחרות",
                "The player will move to a small window over other apps",
                "سينتقل المشغّل إلى نافذة صغيرة فوق تطبيقات أخرى");
        phrase("הנגן יעבור לחלון קטן מעל אפליקציות אחרות",
                "The player will move to a small window over other apps",
                "سينتقل المشغّل إلى نافذة صغيرة فوق تطبيقات أخرى");
        put("אפשר לחזור לכאן מהחלון הצף",
                "You can come back here from the floating window",
                "يمكنك العودة إلى هنا من النافذة العائمة");
        phrase("אפשר לחזור לכאן מהחלון הצף",
                "You can come back here from the floating window",
                "يمكنك العودة إلى هنا من النافذة العائمة");
        put("הדיאלוג והתפריט ייסגרו",
                "The dialog and menu will close",
                "سيُغلق الحوار والقائمة");
        phrase("הדיאלוג והתפריט ייסגרו",
                "The dialog and menu will close",
                "سيُغلق الحوار والقائمة");
        put("עוד לא נמצאו מילים אמינות לשיר הזה", "No trustworthy lyrics found for this song yet", "لم نجد كلمات موثوقة لهذه الأغنية بعد");
        put("מילים מהקטלוג", "Lyrics from the catalog", "الكلمات من الفهرس");
        phrase("מקור מילים: ", "Lyrics source: ", "مصدر الكلمات: ");
        put("תקן תעתיק", "Fix transliteration", "صحّح النطق");
        put("איך שרים את זה?", "How is it sung?", "كيف تُغنّى؟");
        put("התיקון נשמר ומוחל בכל מקום", "Correction saved and applied everywhere", "حُفظ التصحيح ويُطبّق في كل مكان");
        put("התיקון נמחק", "Correction removed", "حُذف التصحيح");
        put("במצב אורח תיקונים לא נשמרים", "Corrections are not saved in guest mode", "لا تُحفظ التصحيحات في وضع الضيف");
        put("אין מילה ערבית לתקן", "No Arabic word to fix", "لا توجد كلمة عربية لتصحيحها");

        put("✎ הדבק מילים", "✎ Paste lyrics", "✎ الصق الكلمات");
        put("הדבק מילים", "Paste lyrics", "الصق الكلمات");
        put("↻ חפש מילים שוב", "↻ Search lyrics again", "↻ ابحث عن الكلمات مجددًا");
        put("הדבק כאן את מילות השיר בערבית, שורה בכל שורה…", "Paste the Arabic lyrics here, one line per line…", "الصق كلمات الأغنية بالعربية هنا، سطرًا في كل سطر…");
        put("המילים נשמרו לשיר הזה", "Lyrics saved for this song", "حُفظت الكلمات لهذه الأغنية");
        put("לא נמצאו שורות מילים", "No lyric lines found", "لم نجد أسطر كلمات");
        put("במצב אורח מילים שהודבקו לא נשמרות", "Pasted lyrics are not saved in guest mode", "لا تُحفظ الكلمات الملصقة في وضع الضيف");
        put("מחפש מילים אמינות…", "Searching for trustworthy lyrics…", "نبحث عن كلمات موثوقة…");
        put("עוד לא נמצאו מילים אמינות — אפשר להדביק מילים", "No trustworthy lyrics yet — you can paste lyrics", "لا كلمات موثوقة بعد — يمكنك لصق الكلمات");
        phrase(" גרסאות בתוצאות", " versions in results", " نسخ في النتائج");
        phrase("נמצאו מילים: ", "Lyrics found: ", "وُجدت الكلمات: ");

        put("פלייליסטים חכמים", "Smart playlists", "قوائم ذكية");
        put("★ הכי מדורגים", "★ Top rated", "★ الأعلى تقييمًا");
        put("↻ הכי מושמעים", "↻ Most played", "↻ الأكثر استماعًا");
        put("♥ מועדפים שנשכחו", "♥ Forgotten favorites", "♥ مفضلات منسية");
        put("♫ ארוכים לטרב", "♫ Long tarab", "♫ طرب طويل");
        put("◔ קצרים לדרך", "◔ Short for the road", "◔ قصيرة للطريق");
        put("דרג שירים בכוכבים והוסף מועדפים — הפלייליסטים החכמים ייבנו לבד.", "Rate songs and add favorites — smart playlists will build themselves.", "قيّم الأغاني وأضف المفضلات — ستُبنى القوائم الذكية وحدها.");
        phrase("נקה כפילויות", "Remove duplicates", "احذف المكرر");
        phrase(" כפילויות", " duplicates", " مكررات");
        phrase("הוסרו ", "Removed ", "حُذف ");

        put("✎ הכתבת תעתיק", "✎ Transliteration dictation", "✎ إملاء النطق");
        put("הכתבת תעתיק", "Transliteration dictation", "إملاء النطق");
        put("כתוב כאן את התעתיק כפי ששרים…", "Write the transliteration as sung here…", "اكتب النطق كما يُغنّى هنا…");
        put("בדיקה", "Check", "تحقق");
        put("יפה מאוד!", "Very good!", "أحسنت!");
        put("עוד ניסיון", "Try again", "حاول مجددًا");
        put("המשך", "Continue", "متابعة");
        put("נגן קודם שיר עם מילים, ואז חזור להכתבה", "Play a song with lyrics first, then come back for dictation", "شغّل أغنية مع كلمات أولًا ثم عد للإملاء");
        put("שיחון דיאלקטים", "Dialect phrasebook", "عبارات اللهجات");
        put("הגיית הביטוי", "Pronounce the phrase", "انطق العبارة");
        phrase("ציון: ", "Score: ", "النتيجة: ");
        phrase(" · תעתיק מוכר ", " · known transliteration ", " · نطق معروف ");
        phrase("מחפש: ", "Searching: ", "نبحث عن: ");
        put("גם ככה: ", "Also as: ", "وأيضًا: ");
        put("חיפושים קרובים: ", "Related searches: ", "عمليات بحث قريبة: ");
        put("חיסכון סוללה", "Battery saver", "توفير البطارية");
        put("מילים לבדיקה", "words to check", "كلمات للمراجعة");
        put("הופעה חיה", "Live performance", "حفلة حية");
        put("מקטע", "Section", "مقطع");
        put("יעד שבועי", "Weekly goal", "هدف أسبوعي");
        put("ימי לימוד", "learning days", "أيام تعلّم");
        put("ארוכים לטרב", "long for tarab", "طويلة للطرب");
        put("חיסכון סוללה: חיפוש חי איטי יותר, פחות תוצאות בבת אחת, בלי תמונות ממוזערות.",
                "Battery saver: slower live search, fewer results at once, no thumbnails.",
                "توفير البطارية: بحث حي أبطأ، نتائج أقل دفعة واحدة، بلا صور مصغرة.");
        put("✓ בדיקת ספרייה", "✓ Library check", "✓ فحص المكتبة");
        put("בדיקת ספרייה", "Library check", "فحص المكتبة");
        put("ביטוי היום", "Phrase of the day", "عبارة اليوم");
        put("♪ שמע", "♪ Listen", "♪ استمع");
        phrase("שירים ייחודיים: ", "Unique songs: ", "أغانٍ فريدة: ");
        phrase("כפילויות בין הרשימות: ", "Duplicates across lists: ", "مكررات بين القوائم: ");
        phrase("בלי משך ידוע: ", "Unknown duration: ", "مدة غير معروفة: ");
        phrase("זמן האזנה כולל: ", "Total listening time: ", "وقت الاستماع الكلي: ");
        put("חזרות שורה: ללא הגבלה", "Line repeats: unlimited", "تكرار السطر: بلا حد");
        phrase("חזרות שורה: ", "Line repeats: ", "تكرار السطر: ");
        put("החזרות על השורה הסתיימו", "Line repeats finished", "انتهى تكرار السطر");
        put("↩ 3 שורות", "↩ 3 lines", "↩ 3 أسطر");
        put("התאמה חזקה", "Strong match", "تطابق قوي");
        put("התאמה טובה", "Good match", "تطابق جيد");
        put("מאותו זמר", "Same singer", "من المطرب نفسه");
        put("שורה מהשיר", "A line from a song", "سطر من أغنية");
        put("מצב רוח", "Mood", "مزاج");
        put("מילה מהמילון כפי ששרים", "Dictionary word, as sung", "كلمة من القاموس كما تُغنّى");
        put("תעתיק לפי כללי הגייה — אפשר לתקן", "Transliteration by pronunciation rules — you can fix it", "نطق بقواعد اللفظ — يمكنك تصحيحه");
        phrase("התעתיק: ", "Transliteration: ", "النطق: ");
        put("מילים לבדיקה", "Words to check", "كلمات للمراجعة");
        put("מילים לבדיקה — הקש לתיקון", "Words to check — tap to fix", "كلمات للمراجعة — اضغط للتصحيح");
        put("כל המילים בשיר מוכרות מהמילון", "Every word in this song is in the dictionary", "كل كلمات الأغنية في القاموس");
        put("הסתר תעתיק לתרגול", "Hide transliteration to practice", "إخفاء النطق للتدريب");
        put("הצג תעתיק", "Show transliteration", "إظهار النطق");
        put("התעתיק מוסתר — שיר מהשמיעה, הקש על מילה להצצה", "Transliteration hidden — sing by ear, tap a word to peek", "النطق مخفي — غنِّ بالسمع، اضغط كلمة للاطّلاع");
        put("התעתיק חזר", "Transliteration is back", "عاد النطق");
        put("הסתר את התעתיק כדי לשיר מהשמיעה", "Hide the transliteration to sing by ear", "إخفاء النطق للغناء بالسمع");
        put("הורדה ושמירה לאופליין", "Download and save offline", "تنزيل وحفظ دون اتصال");
        // תווית כפתור ההורדה בנגן עצמו (לא רק בתפריט):
        // קודם נשארה בעברית בממשק English/العربية
        put("⬇ הורדה", "⬇ Download", "⬇ تنزيل");
        put("✓ שמור", "✓ Saved", "✓ محفوظة");
        put("◐ ממתין Wi-Fi", "◐ Waiting Wi-Fi", "◐ بانتظار Wi-Fi");
        put("◐ משלים מילים", "◐ Completing lyrics", "◐ إكمال الكلمات");
        phrase("הורדה ושמירה לאופליין · ",
                "Download and save offline · ",
                "تنزيل وحفظ دون اتصال · ");
        phrase("⬇ הורדה", "⬇ Download", "⬇ تنزيل");
        phrase("✓ שמור", "✓ Saved", "✓ محفوظة");
        phrase("◐ ממתין Wi-Fi", "◐ Waiting Wi-Fi",
                "◐ بانتظار Wi-Fi");
        phrase("◐ משלים מילים", "◐ Completing lyrics",
                "◐ إكمال الكلمات");
        // טעינה בווידג'ט מסך־הבית, לא עברית תקועה
        put("… טוען", "… Loading", "… جارٍ التحميل");
        put("⬇ הורדה / שמירה לאופליין", "⬇ Download / save offline", "⬇ تنزيل / حفظ دون اتصال");
        put("⬇ הורדה ושמירה", "⬇ Download and save", "⬇ تنزيل وحفظ");
        put("ייבא קובץ שמע שלי", "Import my audio file", "استيراد ملف صوت خاص بي");
        put("שמור במועדפים", "Save to favorites", "حفظ في المفضلة");
        put("במועדפים ✓", "In favorites ✓", "في المفضلة ✓");
        put("נשמר בספרייה שלך", "Saved in your library", "حُفظ في مكتبتك");
        put("השיר ממשיך להתנגן — המיני־נגן למטה", "The song keeps playing — mini player below", "الأغنية تستمر — المشغّل المصغّر في الأسفل");
        put("תפריט אפשרויות הנגן", "Player options menu", "قائمة خيارات المشغّل");
        put("סימניות (לחיצה ארוכה מוחקת)", "Bookmarks (long-press deletes)", "علامات (الضغط المطوّل يحذف)");
        phrase("פתח או סגור: ", "Open or close: ", "افتح أو أغلق: ");
        put("בינוני", "Medium", "متوسط");
        phrase("הופעות חיות", "live performances", "حفلات حية");
        put("מילים שעוד לא במילון, לתיקון", "Words not yet in the dictionary, to fix", "كلمات ليست في القاموس بعد، للتصحيح");
        put("↻ חזרות וערבוב", "↻ Repeat and shuffle", "↻ التكرار والخلط");
        put("♪ שורה ותעתיק", "♪ Line and transliteration", "♪ السطر والنطق");
        put("▶ נגינה ותרגול", "▶ Playback and practice", "▶ التشغيل والتمرين");
        put("⬇ שיתוף והורדה", "⬇ Share and download", "⬇ المشاركة والتنزيل");
        put("⚙ השיר והגדרות", "⚙ Song and settings", "⚙ الأغنية والإعدادات");
        put("♥ שורה אהובה: פעיל", "♥ Favorite line: on", "♥ سطر مفضل: مفعّل");
        put("♡ סמן שורה אהובה", "♡ Mark favorite line", "♡ علّم سطرًا مفضلًا");
        put("♥ שורות אהובות", "♥ Favorite lines", "♥ الأسطر المفضلة");
        phrase("♥ שורות אהובות (", "♥ Favorite lines (", "♥ الأسطر المفضلة (");
        // UI56.9: רשימת סימניות השיר נראית באמת
        put("סימניות בשיר", "Song bookmarks", "علامات الأغنية");
        phrase("⚑ סימניות בשיר (", "⚑ Song bookmarks (",
                "⚑ علامات الأغنية (");
        phrase("⚑ סימניות ", "⚑ Bookmarks ", "⚑ علامات ");
        put("קפוץ לסימנייה", "Jump to bookmark",
                "اقفز إلى العلامة");
        put("מחק סימנייה", "Delete bookmark", "احذف العلامة");
        // UI57.4: קפיצה לסימנייה הבאה/קודמת נגישה —
        // Logic.nextBookmark היה קיים ונבדק בלי קורא
        // במסך, והרשימה הייתה הדרך היחידה לזוז בין
        // סימניות. בלי אזכור תמונות/וידאו: כשר ורגיל
        // אותה תווית נקייה.
        put("⚑ סימנייה הבאה", "⚑ Next bookmark",
                "⚑ العلامة التالية");
        phrase("⚑ סימנייה הבאה: ", "⚑ Next bookmark: ",
                "⚑ العلامة التالية: ");
        put("⚑ סימנייה קודמת", "⚑ Previous bookmark",
                "⚑ العلامة السابقة");
        phrase("⚑ סימנייה קודמת: ",
                "⚑ Previous bookmark: ",
                "⚑ العلامة السابقة: ");
        put("⚑ הבאה", "⚑ Next", "⚑ التالية");
        phrase("⚑ הבאה ", "⚑ Next ", "⚑ التالية ");
        put("⚑ הבאה · לא זמין כרגע",
                "⚑ Next · Not available now",
                "⚑ التالية · غير متاح الآن");
        put("⚑ הקודמת", "⚑ Previous", "⚑ السابقة");
        phrase("⚑ הקודמת ", "⚑ Previous ", "⚑ السابقة ");
        put("קפוץ לסימנייה הבאה", "Jump to next bookmark",
                "اقفز إلى العلامة التالية");
        put("קפוץ לסימנייה קודמת",
                "Jump to previous bookmark",
                "اقفز إلى العلامة السابقة");
        put("אין סימנייה אחרי המקום הזה",
                "No bookmark after this point",
                "لا علامة بعد هذا الموضع");
        put("אין סימנייה לפני המקום הזה",
                "No bookmark before this point",
                "لا علامة قبل هذا الموضع");
        // בלי phrase „סימנייה: “: הוא היה תופס בתוך
        // „הוסרה סימנייה: “ שלמטה ושובר את תרגומו.
        // טוסט הקפיצה משתמש ב„⚑ סימנייה הבאה: “.
        // UI57.5: שורות אהובות נגישות באמת — עד עכשיו
        // מצב ריק היה טוסט סוף־דרך, קודמת/קרובה/הבאה
        // בלי זמן יעד, ושורה רחוקה בלי מחיקה. כשר
        // ורגיל אותה תווית נקייה, בלי אזכור תמונות/
        // וידאו בכשר (הכותרת הישנה הזכירה אותם).
        put("♥ הקודמת", "♥ Previous", "♥ السابقة");
        phrase("♥ הקודמת · ", "♥ Previous · ",
                "♥ السابقة · ");
        put("♥ הקרובה", "♥ Nearest", "♥ الأقرب");
        phrase("♥ הקרובה · ", "♥ Nearest · ",
                "♥ الأقرب · ");
        put("♥ הבאה", "♥ Next", "♥ التالية");
        phrase("♥ הבאה · ", "♥ Next · ", "♥ التالية · ");
        put("קפוץ לשורה אהובה", "Jump to favorite line",
                "اقفز إلى السطر المفضل");
        put("מחק שורה אהובה", "Delete favorite line",
                "احذف السطر المفضل");
        phrase("הוסרה שורה אהובה: ",
                "Favorite line removed: ",
                "أُزيل السطر المفضل: ");
        put("אין שורה אהובה תקינה בשיר הזה",
                "No valid favorite line in this song",
                "لا سطر مفضل صالح في هذه الأغنية");
        put("השיר התחלף — פתח את השורות האהובות מהשיר הנוכחי",
                "The song changed — open the favorite lines from the current song",
                "تغيّرت الأغنية — افتح الأسطر المفضلة من الأغنية الحالية");
        // הערות אישיות בשיר: רשימה עם קפיצה/עריכה/מחיקה
        // לכל שורה, לא רק לנוכחית. טקסט ההערה עצמו הוא
        // של המשתמש ואינו עובר tr — רק כותרות/פעולות כאן.
        put("הערות בשיר", "Song notes", "ملاحظات الأغنية");
        phrase("✎ הערות בשיר (", "✎ Song notes (",
                "✎ ملاحظات الأغنية (");
        phrase("✎ הערות בשיר ", "✎ Song notes ",
                "✎ ملاحظات الأغنية ");
        put("עוד אין הערות בשיר הזה", "No notes in this song yet",
                "لا ملاحظات في هذه الأغنية بعد");
        put("ערוך הערה לשורה", "Edit note for line",
                "حرّر ملاحظة السطر");
        put("מחק הערה לשורה", "Delete note for line",
                "احذف ملاحظة السطر");
        phrase("הוסרה ההערה משורה ", "Note removed from line ",
                "أُزيلت الملاحظة من السطر ");
        phrase("ההערה חזרה לשורה ", "Note restored to line ",
                "عادت الملاحظة إلى السطر ");
        phrase("ההערה נשמרה לשורה ", "Note saved for line ",
                "حُفظت الملاحظة للسطر ");
        put("השורה הזו לא נמצאת במילים הנוכחיות",
                "This line is not in the current lyrics",
                "هذا السطر ليس في الكلمات الحالية");
        put("השיר התחלף — פתח את ההערות מהשיר הנוכחי",
                "The song changed — open the notes from the current song",
                "تغيّرت الأغنية — افتح الملاحظات من الأغنية الحالية");
        // דירוג כוכבים נגיש (UI57.1): אריח/פריט עם מצב
        // חי, דיאלוג כוכבים וניקוי עם ביטול. „הדירוג
        // שלך: “/„דרג “/„ כוכבים“ כבר קיימים למעלה.
        phrase("★ דירוג: ", "★ Rating: ", "★ التقييم: ");
        phrase("★ דירוג ", "★ Rating ", "★ التقييم ");
        phrase("לא דורג", "not rated", "بلا تقييم");
        put("עוד לא דירגת את השיר הזה",
                "You have not rated this song yet",
                "لم تقيّم هذه الأغنية بعد");
        put("✕ נקה דירוג", "✕ Clear rating", "✕ امسح التقييم");
        put("הדירוג נוקה", "Rating cleared", "مُسح التقييم");
        put("במצב אורח דירוג לא נשמר",
                "Ratings are not saved in guest mode",
                "لا يُحفظ التقييم في وضع الضيف");
        // UI57.2: מטרונום נגיש — דיאלוג טמפו דק.
        // „הקש לטמפו“/„מטרונום לפי השיר“/„הפעל או עצור
        // מטרונום“ וביטויי הטמפו למעלה סוף־סוף בשימוש.
        // phrase „מטרונום: “ אחרי „מטרונום: פעיל “ שלמעלה,
        // כדי שהארוך יתפוס ראשון.
        put("מטרונום", "Metronome", "المترونوم");
        phrase("מטרונום: ", "Metronome: ", "المترونوم: ");
        put("הפעל מטרונום", "Start metronome",
                "تشغيل المترونوم");
        put("עצור מטרונום", "Stop metronome",
                "إيقاف المترونوم");
        put("הורד טמפו", "Decrease tempo", "خفض الإيقاع");
        put("העלה טמפו", "Increase tempo", "رفع الإيقاع");
        put("פעיל", "On", "يعمل");
        phrase("✓ פעיל", "✓ on", "✓ يعمل");
        phrase("טמפו איטי", "slow tempo", "إيقاع بطيء");
        phrase("טמפו בינוני", "medium tempo", "إيقاع متوسط");
        phrase("טמפו ער", "lively tempo", "إيقاع نشيط");
        phrase("טמפו מהיר", "fast tempo", "إيقاع سريع");
        put("↺ חזור ל־90 פעימות לדקה", "↺ Back to 90 bpm",
                "↺ العودة إلى 90 نبضة/دقيقة");
        put("במצב אורח טמפו לא נשמר",
                "Tempo is not saved in guest mode",
                "لا يُحفظ الإيقاع في وضع الضيف");
        put("עוד אין שורות מתוזמנות לשיר הזה",
                "No timed lines for this song yet",
                "لا أسطر موقوتة لهذه الأغنية بعد");
        put("הטמפו כבר במינימום 40",
                "Tempo is already at the minimum 40",
                "الإيقاع عند الحد الأدنى 40");
        put("הטמפו כבר במקסימום 208",
                "Tempo is already at the maximum 208",
                "الإيقاع عند الحد الأقصى 208");
        put("＋ הוסף הכל לתור", "＋ Add all to queue", "＋ أضف الكل إلى القائمة");
        put("כל השירים כבר בתור", "All songs are already in the queue", "كل الأغاني في القائمة أصلًا");
        phrase("נוספו ", "Added ", "أُضيفت ");
        phrase(" שירים לתור", " songs to the queue", " أغانٍ إلى القائمة");
        put("▣ איכות תמונה: מקסימלית", "▣ Image quality: maximum", "▣ جودة الصورة: قصوى");
        put("▣ איכות תמונה: מאוזנת", "▣ Image quality: balanced", "▣ جودة الصورة: متوازنة");
        put("▣ איכות תמונה: חסכונית", "▣ Image quality: saver", "▣ جودة الصورة: موفرة");
        put("▦ רקע אמנות הבא", "▦ Next artwork background", "▦ خلفية فنية تالية");
        put("♥ קפוץ לשורה אהובה הבאה", "♥ Jump to next favorite line", "♥ اقفز إلى السطر المفضل التالي");
        put("▶ נגן הכל", "▶ Play all", "▶ شغّل الكل");
        put("⇄ נגן מעורבב", "⇄ Play shuffled", "⇄ شغّل مخلوطًا");
        put("✓ חיפוש נקי: רק שירים בערבית, בלי תוצאות לא קשורות", "✓ Clean search: Arabic songs only, no unrelated results", "✓ بحث نظيف: أغانٍ عربية فقط، بلا نتائج غير ذات صلة");
        put("▦ רקע אמנות הבא · 2560×1440", "▦ Next artwork background · 2560×1440", "▦ خلفية فنية تالية · 2560×1440");
        phrase("♥ קפוץ לשורה אהובה קודמת (", "♥ Jump to previous favorite line (", "♥ اقفز إلى السطر المفضل السابق (");
        phrase("♥ קפוץ לשורה אהובה הבאה (", "♥ Jump to next favorite line (", "♥ اقفز إلى السطر المفضل التالي (");
        phrase("↕ נגן מהקצר לארוך (", "↕ Play shortest first (", "↕ شغّل الأقصر أولًا (");
        put("קלאסיקות", "Classics", "كلاسيكيات");
        phrase("♥ קפוץ לשורה אהובה קרובה (", "♥ Jump to nearest favorite line (", "♥ اقفز إلى أقرب سطر مفضل (");
        phrase("↕ נגן מהארוך לקצר (", "↕ Play longest first (", "↕ شغّل الأطول أولًا (");
        put("דואטים", "Duets", "دويتوهات");
        phrase("התאמת מכשיר: ", "Device fit: ", "ملاءمة الجهاز: ");
        phrase("טלפון צר", "narrow phone", "هاتف ضيق");
        phrase("טלפון גדול", "large phone", "هاتف كبير");
        phrase("מתקפל / טלפון לרוחב", "foldable / landscape phone", "قابل للطي / هاتف أفقي");
        phrase("טאבלט / מתקפל לרוחב", "tablet / landscape foldable", "لوحي / قابل للطي أفقي");
        phrase("טאבלט גדול", "large tablet", "لوحي كبير");
        phrase(" טורים", " columns", " أعمدة");
        phrase(" · נתמך", " · supported", " · مدعوم");
        put("הפריסה מתאימה את עצמה לטלפון צר וגדול, מתקפל, טאבלט ולרוחב, בלי חיתוך כותרות או ניווט.", "Layout adapts to narrow and large phones, foldables, tablets and landscape, with no cut titles or navigation.", "يتكيف التخطيط مع الهواتف الضيقة والكبيرة والقابلة للطي والألواح والأفقي، بلا قص للعناوين أو التنقل.");
        put("לא הושמע", "Not played", "لم يُشغَّل");
        put("＋ רשימה חדשה", "＋ New playlist", "＋ قائمة جديدة");
        put("רשימה חדשה", "New playlist", "قائمة جديدة");
        put("🔍 חפש שיר…", "🔍 Search a song…", "🔍 ابحث عن أغنية…");
        put("לחיצה ארוכה על חיפוש מסירה אותו מההיסטוריה",
            "Long-press a search to remove it from history",
            "الضغط المطوّل على بحث يزيله من السجل");
        put("הוסר מההיסטוריה", "Removed from history",
            "أُزيل من السجل");
        phrase("⇄ נגן בתורות לפי זמר (",
            "⇄ Play in turns by artist (",
            "⇄ شغّل بالتناوب حسب الفنان (");
        put("⬇ הורדה ושמירה", "⬇ Download & save", "⬇ تنزيل وحفظ");
        put("⬇ שמור קובץ שמע שלי", "⬇ Save my audio file",
            "⬇ احفظ ملف الصوت الخاص بي");
        put("⬇ שמור קובץ שמע מהמכשיר", "⬇ Save an audio file from device",
            "⬇ احفظ ملف صوت من الجهاز");
        put("⬇ שמורים במכשיר — אופליין", "⬇ Saved on device — offline",
            "⬇ محفوظة على الجهاز — دون اتصال");
        put("⬇ שומר במכשיר", "⬇ Saving on device", "⬇ جارٍ الحفظ على الجهاز");
        put("ספריית שמורים", "Saved library", "مكتبة المحفوظة");
        put("הורדות ב־WiFi בלבד: פעיל", "Downloads on WiFi only: on",
            "التنزيل عبر WiFi فقط: مفعّل");
        put("הורדות ב־WiFi בלבד: כבוי", "Downloads on WiFi only: off",
            "التنزيل عبر WiFi فقط: متوقف");
        put("איכות הורדה (ברירת מחדל)", "Download quality (default)",
            "جودة التنزيل (الافتراضية)");
        put("חפש שיר", "Search song", "ابحث عن أغنية");
        put("↻ נסה שוב", "↻ Try again", "↻ حاول مجددًا");
        put("לא נטענו שירים. בדוק חיבור ונסה שוב.",
            "Songs did not load. Check connection and try again.",
            "لم تُحمَّل الأغاني. تحقق من الاتصال وحاول مجددًا.");
        put("בטל", "Undo", "تراجع");
        put("חזרה למעלה", "Back to top", "العودة إلى الأعلى");
        put("נבחר", "selected", "مختار");
        put("בטל את ההסרה האחרונה", "Undo the last removal",
            "تراجع عن آخر إزالة");
        phrase("הוסר מהרשימה: ", "Removed from playlist: ",
            "أُزيل من القائمة: ");
        phrase("הוסר מהתור: ", "Removed from queue: ",
            "أُزيل من قائمة الانتظار: ");
        phrase("הוסר מהשמורים: ", "Removed from saved: ",
            "أُزيل من المحفوظة: ");
        phrase("הוסר מהמועדפים: ", "Removed from favorites: ",
            "أُزيلت من المفضلة: ");
        phrase("הוסרה סימנייה: ", "Bookmark removed: ",
            "أُزيلت العلامة: ");
        phrase("הוסר מההיסטוריה: ", "Removed from history: ",
            "أُزيل من السجل: ");
        phrase("מנגן עכשיו: ", "Now playing: ", "يُشغَّل الآن: ");
        phrase("מהירות ×", "Speed ×", "السرعة ×");
        put("גודל תעתיק", "Transliteration size",
            "حجم النقل الصوتي");
        put("הקטן גודל תעתיק", "Decrease transliteration size",
            "تصغير حجم النقل الصوتي");
        put("הגדל גודל תעתיק", "Increase transliteration size",
            "تكبير حجم النقل الصوتي");
        put("הקטן גודל תעתיק · מינימום",
            "Decrease transliteration size · minimum",
            "تصغير حجم النقل الصوتي · الحد الأدنى");
        put("הגדל גודל תעתיק · מקסימום",
            "Increase transliteration size · maximum",
            "تكبير حجم النقل الصوتي · الحد الأقصى");
        put("הייבוא בוטל כי נמחקו הקבצים השמורים",
            "Import cancelled because saved files were deleted",
            "أُلغي الاستيراد لأن الملفات المحفوظة حُذفت");

        // 52.5: חצים/מסננים/תוויות בלי אימוג'י
        put("כולם", "All", "الكل");
        put("כל הזמרים", "All singers", "كل المطربين");
        put("הבא", "Next", "التالي");
        put("הבאה", "Next", "التالية");
        put("הקודמת", "Previous", "السابقة");
        put("עד 4 דק׳", "Up to 4 min", "حتى 4 دقائق");
        put("10+ דק׳", "10+ min", "10+ دقائق");
        put("עוד אפשרויות כשר", "More kosher options",
            "خيارات كوشر إضافية");
        put("פחות אפשרויות כשר", "Fewer kosher options",
            "خيارات كوشر أقل");
        put("זיהוי שמיעה מקומי", "Local hearing recognition",
            "تعرّف سمعي محلي");
        put("קפוץ למספר שורה…", "Jump to line number…",
            "اقفز إلى رقم سطر…");
        put("מהתחלה", "From start", "من البداية");
        put("הכרטיס הבא", "Next card", "البطاقة التالية");
        put("חזרה לכרטיס הראשון", "Back to first card",
            "عودة إلى البطاقة الأولى");
        // 52.8: פריטים מתים/דיאלוגים/תוויות נראות
        put("אין תוצאות במסנן הזה", "No results in this filter", "لا نتائج في هذا المرشح");
        put("⏭ נגן הבא", "⏭ Play next", "⏭ شغّل التالي");
        put("＋ הוסף לתור", "＋ Add to queue", "＋ أضف إلى قائمة الانتظار");
        put("▤ הוסף לרשימה", "▤ Add to playlist", "▤ أضف إلى قائمة تشغيل");
        put("↗ שתף שיר", "↗ Share song", "↗ شارك الأغنية");
        put("✎ שנה שם", "✎ Rename", "✎ إعادة تسمية");
        put("⧉ שכפל", "⧉ Duplicate", "⧉ تكرار");
        put("▤ מזג לתוך…", "▤ Merge into…", "▤ دمج في…");
        put("↕ מיין ושמור", "↕ Sort and save", "↕ رتّب واحفظ");
        put("↗ שתף", "↗ Share", "↗ شارك");
        put("⌫ מחק רשימה", "⌫ Delete playlist", "⌫ احذف القائمة");
        put("כבר בנגן הרגיל", "Already in the regular player", "أنت في المشغّل العادي بالفعل");
        put("כבר בגרסה כשרה עם שמע בלבד בלי תמונות", "Already in the kosher audio-only version, no images", "أنت في النسخة الكوشر الصوتية فقط، بلا صور");
        put("יציאה ממצב מיקוד", "Exit focus mode", "الخروج من وضع التركيز");
        put("יציאה מנהיגה", "Exit driving mode", "الخروج من وضع القيادة");
        put("עוד אין שורה נוכחית ללולאה", "No current line to loop yet", "لا سطر حالي للتكرار بعد");
        put("כבר בתחילת השיר", "Already at the start of the song", "أنت في بداية الأغنية بالفعل");
        put("אין מקטע קודם בשיר הזה", "No previous section in this song", "لا قسم سابق في هذه الأغنية");
        put("אין מקטע הבא בשיר הזה", "No next section in this song", "لا قسم تالٍ في هذه الأغنية");
        put("כל השיעורים", "All lessons", "كل الدروس");
        put("הצג רק את השיעור הבא", "Show only the next lesson", "اعرض الدرس التالي فقط");
        put("כל הביטויים", "All phrases", "كل العبارات");
        put("הצג פחות", "Show less", "اعرض أقل");
        put("הקש להגיית הדוגמה", "Tap to hear the example", "اضغط لسماع المثال");
        put("כתוב מילה קודם, ואז המר", "Type a word first, then convert", "اكتب كلمة أولًا ثم حوّل");
        put("שיר אחד, אין מה לערבב", "One song, nothing to shuffle", "أغنية واحدة، لا شيء لخلطه");
        put("חיפושים אחרונים", "Recent searches", "عمليات بحث أخيرة");
        put("גלה", "Discover", "اكتشف");
        put("תור חכם וכלים", "Smart queue and tools", "قائمة ذكية وأدوات");
        put("▤ שמור כרשימה", "▤ Save as playlist", "▤ احفظ كقائمة تشغيل");
        put("♪ בחר שיר", "♪ Pick a song", "♪ اختر أغنية");
        put("♪ השמע ביוטיוב הרשמית · התעתיק כאן", "♪ Audio in official YouTube · transliteration here", "♪ الصوت في يوتيوب الرسمي · النقل الصوتي هنا");
        put("⏱ קצרה", "⏱ Short", "⏱ قصيرة");
        put("♪ נגן שמע נקי · התעתיק רץ למעלה", "♪ Clean audio player · transliteration runs above", "♪ مشغّل صوت نظيف · النقل الصوتي في الأعلى");
        put("איכות", "Quality", "الجودة");
        put("⬇ ספריית שמורים", "⬇ Saved library", "⬇ مكتبة المحفوظة");
        put("↻ לולאה על שורה זו", "↻ Loop on this line", "↻ تكرار على هذا السطر");
        put("▶ רגיל", "▶ Regular", "▶ عادي");
        put("✓ ▶ רגיל", "✓ ▶ Regular", "✓ ▶ عادي");
        put("♪ כשר", "♪ Kosher", "♪ كوشر");
        put("✓ ♪ כשר", "✓ ♪ Kosher", "✓ ♪ كوشر");
        put("חלון", "Window", "نافذة");
        put("כל השורות", "All lines", "كل الأسطر");
        put("הצג חלון שורות קצר", "Show a short line window", "اعرض نافذة أسطر قصيرة");
        put("הצג את כל שורות התעתיק", "Show all transliteration lines", "اعرض كل أسطر النقل الصوتي");
        put("תעתיק ✓", "Transliteration ✓", "النقل الصوتي ✓");
        put("שכבת תעתיק, פעיל ✓", "Transliteration layer, on ✓", "طبقة النقل الصوتي، مفعّلة ✓");
        put("שכבת תעתיק, כבוי", "Transliteration layer, off", "طبقة النقل الصوتي، متوقفة");
        put("שכבת ערבית, פעיל ✓", "Arabic layer, on ✓", "طبقة العربية، مفعّلة ✓");
        put("שכבת ערבית, כבוי", "Arabic layer, off", "طبقة العربية، متوقفة");
        put("שכבת משמעות, פעיל ✓", "Meaning layer, on ✓", "طبقة المعنى، مفعّلة ✓");
        put("שכבת משמעות, כבוי", "Meaning layer, off", "طبقة المعنى، متوقفة");
        put("כל השכבות כבויות — מוצג תעתיק", "All layers off — showing transliteration", "كل الطبقات متوقفة — يُعرض النقل الصوتي");
        put("הוסף למועדפים", "Add to favorites", "أضف إلى المفضلة");
        put("ערבוב פעיל ✓", "Shuffle on ✓", "الخلط مفعّل ✓");
        put("ערבוב כבוי", "Shuffle off", "الخلط متوقف");
        put("חזרה על השיר ✓", "Repeat song ✓", "تكرار الأغنية ✓");
        put("חזרה על התור ✓", "Repeat queue ✓", "تكرار القائمة ✓");
        put("חזרה כבויה", "Repeat off", "التكرار متوقف");
        put("♥ במועדפים ✓", "♥ In favorites ✓", "♥ في المفضلة ✓");
        put("♡ שמור במועדפים", "♡ Save to favorites", "♡ احفظ في المفضلة");
        put("חיפוש שיר", "Song search", "بحث عن أغنية");
        put("נקה חיפוש", "Clear search", "امسح البحث");
        put("חיפוש בספרייה", "Library search", "بحث في المكتبة");
        put("נקה חיפוש בספרייה", "Clear library search", "امسح بحث المكتبة");
        put("חיפוש זמרים", "Singer search", "بحث عن مطربين");
        put("נקה חיפוש זמרים", "Clear singer search", "امسح بحث المطربين");
        put("הצג עוד זמרים", "Show more singers", "اعرض المزيد من المطربين");
        put("הצג את כל האזורים", "Show all regions", "اعرض كل المناطق");
        put("אין זמר כזה. נסה שם אחר.", "No such singer. Try another name.", "لا مطرب بهذا الاسم. جرّب اسمًا آخر.");
        put("המסנן מסתיר את כל התוצאות.", "The filter hides all results.", "المرشح يخفي كل النتائج.");
        put("↻ נסה שוב לטעון עוד", "↻ Retry loading more", "↻ حاول تحميل المزيد مجددًا");
        put("טען עוד כדי למצוא במסנן", "Load more to find in this filter", "حمّل المزيد للبحث في هذا المرشح");
        put("הרשימה ריקה עדיין.", "This playlist is still empty.", "هذه القائمة ما زالت فارغة.");
        put("עוד אין רשימות.", "No playlists yet.", "لا قوائم تشغيل بعد.");
        put("אין רשימה שמתאימה לחיפוש.", "No playlist matches the search.", "لا قائمة تطابق البحث.");
        put("אין שמורים שמתאימים לחיפוש בספרייה.", "No saved songs match the library search.", "لا محفوظة تطابق بحث المكتبة.");
        put("✕ הסר שמירה", "✕ Remove saved", "✕ أزل المحفوظة");
        put("✕ מחק קובץ", "✕ Delete file", "✕ احذف الملف");
        put("הצג עוד שמורים", "Show more saved", "اعرض المزيد من المحفوظة");
        put("הצג עוד קבצים מקומיים", "Show more local files", "اعرض المزيد من الملفات المحلية");
        put("הצג עוד בתור", "Show more in queue", "اعرض المزيد في القائمة");
        put("אין שיר בתור שמתאים לחיפוש.", "No song in the queue matches the search.", "لا أغنية في القائمة تطابق البحث.");
        put("תור חכם לפי טעם", "Smart queue by taste", "قائمة ذكية حسب الذوق");
        put("ערבב את ההמשך", "Shuffle what is next", "اخلط ما يلي");
        put("הפוך את ההמשך", "Reverse what is next", "اعكس ما يلي");
        put("קצרים קודם בתור", "Shortest first in queue", "الأقصر أولًا في القائمة");
        put("נגן רגיל, נבחר", "Regular player, selected", "المشغّل العادي، مختار");
        put("גרסה כשרה עם שמע בלבד בלי תמונות", "Kosher version, audio only, no images", "نسخة كوشر، صوت فقط، بلا صور");
        put("גרסה כשרה עם שמע בלבד בלי תמונות, נבחרת", "Kosher version, audio only, no images, selected", "نسخة كوشر، صوت فقط، بلا صور، مختارة");
        phrase("הרשימה ריקה: ", "Playlist is empty: ", "القائمة فارغة: ");
        phrase("אין שירים מתאימים לחיפוש ברשימה ", "No songs match the search in playlist ", "لا أغانٍ تطابق البحث في قائمة ");
        phrase("✂ נקה כפילויות (", "✂ Remove duplicates (", "✂ امسح التكرارات (");
        put("לא זמין כרגע", "Not available now", "غير متاح الآن");
        // סיומות בתוך תווית מורכבת (תפריט שיר/רשימה באורח,
        // כבר בתור): בלי phrase הן נשארו עברית בממשק
        // English/العربية, כי EXACT מתאים רק למחרוזת כולה.
        phrase(" · לא זמין כרגע", " · Not available now",
                " · غير متاح الآن");
        phrase(" · כבר בתור", " · Already in queue",
                " · موجودة في القائمة");
        phrase(" · כבר הבא בתור", " · Already up next",
                " · التالية أصلًا");
        put("כבר הבא בתור", "Already up next", "التالية أصلًا");
        phrase(" · כבר מתנגן", " · Already playing",
                " · تُشغَّل أصلًا");
        phrase(" · כבר שמורה", " · Already saved",
                " · محفوظة أصلًا");
        phrase(" · כבר בפלייליסט", " · Already in playlist",
                " · في القائمة أصلًا");
        put("תחילת השיר", "Start of the song", "بداية الأغنية");
        put("סוף השיר", "End of the song", "نهاية الأغنية");
        put("לא זוהה פזמון בשיר הזה", "No chorus detected in this song", "لم يُكتشف مقطع مكرر في هذه الأغنية");
        put("אין הקדמה לדלג", "No intro to skip", "لا مقدمة لتخطيها");
        put("עוד אין שורות אהובות בשיר הזה", "No favorite lines in this song yet", "لا أسطر مفضلة في هذه الأغنية بعد");
        put("עוד אין סימניות בשיר הזה", "No bookmarks in this song yet", "لا علامات في هذه الأغنية بعد");
        put("משך השיר לא ידוע, אי אפשר לקפוץ לפי חלק", "Song length is unknown, cannot jump by part", "مدة الأغنية غير معروفة، لا يمكن القفز حسب الجزء");
        put("עוד אין מילים לשיר הזה", "No lyrics for this song yet", "لا كلمات لهذه الأغنية بعد");
        put("מנגן", "Playing", "يُشغَّل");
        put("מושהה", "Paused", "موقوف مؤقتًا");
        put("לולאת A-B זמינה בנגן הרגיל או בקובץ מקומי", "A-B loop is available in the regular player or a local file", "تكرار A-B متاح في المشغّل العادي أو ملف محلي");
        put("אין שירים לנגן", "No songs to play", "لا أغانٍ لتشغيلها");
        phrase("נוקו ", "Cleared ", "تم مسح ");
        phrase(" שירים שכבר התנגנו", " already-played songs", " أغانٍ سُمعت بالفعل");
        put("מצב אורח פעיל — כבה אותו בהגדרות כדי להמשיך", "Guest mode is on — turn it off in Settings to continue", "وضع الضيف يعمل — أوقفه في الإعدادات للمتابعة");
        put("מצב אורח: לא קובעים קוד נעילה חדש", "Guest mode: no new lock code", "وضع الضيف: لا يُعيَّن رمز قفل جديد");
        put("במצב אורח סימניות לא נשמרות", "Bookmarks are not saved in guest mode", "لا تُحفظ العلامات في وضع الضيف");
        put("במצב אורח שורות אהובות לא נשמרות", "Favorite lines are not saved in guest mode", "لا تُحفظ الأسطر المفضلة في وضع الضيف");
        put("במצב אורח הערות לא נשמרות", "Notes are not saved in guest mode", "لا تُحفظ الملاحظات في وضع الضيف");
        put("גודל תעתיק במינימום", "Transliteration size is at the minimum", "حجم النقل الصوتي عند الحد الأدنى");
        put("גודל תעתיק במקסימום", "Transliteration size is at the maximum", "حجم النقل الصوتي عند الحد الأقصى");
        put("טוען את שירי הרשימה…", "Loading the playlist songs…", "جارٍ تحميل أغاني القائمة…");
        put("אין קבצי אופליין במכשיר", "No offline files on this device", "لا ملفات دون اتصال على هذا الجهاز");
        put("נקה חיפושים אחרונים", "Clear recent searches", "امسح عمليات البحث الأخيرة");
        put("במצב אורח רשימות לא נשמרות", "Playlists are not saved in guest mode", "لا تُحفظ القوائم في وضع الضيف");
        put("משך השיר לא ידוע", "Song length is unknown", "مدة الأغنية غير معروفة");
        put("✚ נגישות מוגברת: פעילה", "✚ Enhanced accessibility: on", "✚ إمكانية الوصول المعززة: تعمل");
        put("נגישות מוגברת כבר פעילה", "Enhanced accessibility is already on", "إمكانية الوصول المعززة تعمل بالفعل");
        put("עוד אין מילים למבחן", "No words for a test yet", "لا كلمات للاختبار بعد");
        put("השורות בשיר הנוכחי קצרות מדי לתרגול. בינתיים אפשר מבחן מילים מהמועדפים והמילים השמורות.",
                "The lines in this song are too short for practice. Meanwhile, try the word test from favorites and saved words.",
                "سطور هذه الأغنية قصيرة جدًا للتدريب. في هذه الأثناء جرّب اختبار الكلمات من المفضلة والكلمات المحفوظة.");
        put("תרגול שמיעה — לא זמין כרגע · השורות בשיר קצרות מדי לתרגול",
                "Listening practice — not available now · the song lines are too short for practice",
                "تدرّب الاستماع — غير متاح الآن · سطور الأغنية قصيرة جدًا للتدريب");
        put("הכתבת תעתיק — לא זמין כרגע · השורות בשיר קצרות מדי לתרגול",
                "Transliteration dictation — not available now · the song lines are too short for practice",
                "إملاء النطق — غير متاح الآن · سطور الأغنية قصيرة جدًا للتدريب");
        phrase("מבחן שבועי (", "Weekly test (", "اختبار أسبوعي (");
        phrase(" שאלות)", " questions)", " أسئلة)");
        phrase("חזרה לבקרי הנגן: ", "Back to player controls: ",
                "العودة إلى عناصر تحكم المشغّل: ");
        put("✓ שמור במילים שלי", "✓ Saved in my words",
                "✓ محفوظة في كلماتي");
        put("עוד אין האזנות בתקופה הזאת",
                "No listening in this period yet",
                "لا استماع في هذه الفترة بعد");
        put("תרגול שמיעה מהשיר הנוכחי",
                "Listening practice from the current song",
                "تدرّب الاستماع من الأغنية الحالية");
        put("הכתבת תעתיק מהשיר הנוכחי",
                "Transliteration dictation from the current song",
                "إملاء النطق من الأغنية الحالية");
        put("נגן רגיל, נבחר. מעבר לגרסה כשרה עם שמע בלבד בלי תמונות",
                "Regular player, selected. Switch to the kosher audio-only version with no images",
                "المشغّل العادي، مختار. الانتقال إلى النسخة الكوشر بالصوت فقط بلا صور");
        put("מצב כשר. פתח נגן רגיל עם תמונות ווידאו",
                "Kosher mode. Open the regular player with images and video",
                "وضع كوشر. افتح المشغّل العادي مع الصور والفيديو");
        put("נגן רגיל, נבחר. מעבר למצב כשר",
                "Regular player, selected. Switch to kosher mode",
                "المشغّل العادي، مختار. الانتقال إلى وضع كوشر");
        put("מצב כשר, נבחר. פתח נגן רגיל",
                "Kosher mode, selected. Open the regular player",
                "وضع كوشر، مختار. افتح المشغّل العادي");
        // UI57.7: סדר־נגינה לרשימה — מהקצר/מהארוך/
        // בתורות לפי זמר, עם שיר פתיחה וסיבות כנות
        put("↕ סדר נגינה", "↕ Play order",
                "↕ ترتيب التشغيل");
        put("סדר נגינה", "Play order", "ترتيب التشغيل");
        put("↕ נגן בסדר אחר…", "↕ Play in another order…",
                "↕ شغّل بترتيب آخر…");
        put("מתחיל ב־", "Starts with ", "يبدأ بـ");
        put("שיר אחד, אין מה לסדר",
                "One song, nothing to order",
                "أغنية واحدة، لا شيء لترتيبه");
        put("אין משכים שונים לסדר לפיהם",
                "No different durations to order by",
                "لا مدد مختلفة للترتيب حسبها");
        put("הרשימה כבר מהקצר לארוך",
                "The list is already shortest first",
                "القائمة مرتبة أصلًا من الأقصر إلى الأطول");
        put("הרשימה כבר מהארוך לקצר",
                "The list is already longest first",
                "القائمة مرتبة أصلًا من الأطول إلى الأقصر");
        put("כל השירים מאותו זמר",
                "All songs are by the same singer",
                "كل الأغاني من المطرب نفسه");
        put("הרשימה כבר בתורות לפי זמר",
                "The list already takes turns by singer",
                "القائمة تتناوب أصلًا حسب المطرب");
        // UI57.8: מידע על השיר — שורות דקות מהנגן
        // ומתפריט שורת־שיר, עם עוד מאותו זמר
        put("ⓘ מידע על השיר", "ⓘ Song info",
                "ⓘ معلومات الأغنية");
        put("ⓘ מידע", "ⓘ Info", "ⓘ معلومات");
        put("שם השיר", "Song title", "اسم الأغنية");
        put("שם מקורי", "Original title", "الاسم الأصلي");
        put("זמר", "Singer", "المطرب");
        put("משך", "Duration", "المدة");
        put("גרסה", "Version", "النسخة");
        put("שורות ומקור", "Lines and source",
                "الأسطر والمصدر");
        put("בתור", "In queue", "في القائمة");
        put("אצלך", "Yours", "عندك");
        put("עוד אין שורות", "No lines yet",
                "لا أسطر بعد");
        put("שורות שמורות באפליקציה",
                "Lines saved in the app",
                "أسطر محفوظة في التطبيق");
        put("♥ במועדפים", "♥ In favorites",
                "♥ في المفضلة");
        put("⬇ שמור באפליקציה", "⬇ Saved in the app",
                "⬇ محفوظة في التطبيق");
        phrase(" האזנות", " plays", " استماع");
        phrase(" דילוגים", " skips", " تخطيات");
        // UI57.9: סנכרון תעתיק — אריח חי ודיאלוג דק
        // במקום שני אריחי ±0.5 עיוורים בלי מצב ואיפוס
        put("סנכרון תעתיק", "Transliteration sync",
                "مزامنة النقل الصوتي");
        phrase("◷ סנכרון: ", "◷ Sync: ", "◷ مزامنة: ");
        phrase("ללא היסט", "No offset", "بلا إزاحة");
        phrase("היסט נוכחי: ", "Current offset: ",
                "الإزاحة الحالية: ");
        put("הכיתוב בזמן המקורי",
                "Captions at the original time",
                "النص في وقته الأصلي");
        put("הכיתוב מאוחר יותר", "Captions later",
                "النص لاحقًا");
        put("הכיתוב מוקדם יותר", "Captions earlier",
                "النص أبكر");
        put("↺ אפס סנכרון", "↺ Reset sync",
                "↺ إعادة ضبط المزامنة");
        put("במצב אורח סנכרון לא נשמר",
                "In guest mode sync is not saved",
                "في وضع الضيف لا تُحفظ المزامنة");
        put("ההיסט כבר במקסימום 30 שנ׳",
                "Offset is already at the 30s maximum",
                "الإزاحة عند الحد الأقصى 30 ث أصلًا");
        put("ההיסט כבר במינימום −30 שנ׳",
                "Offset is already at the −30s minimum",
                "الإزاحة عند الحد الأدنى −30 ث أصلًا");
        put("הסנכרון כבר מאופס", "Sync is already reset",
                "المزامنة مضبوطة أصلًا");
        put("יהיה", "Will be", "سيصبح");
        phrase("מוקדם ", "Earlier ", "أبكر ");
        phrase("מאוחר ", "Later ", "لاحقًا ");
        put("סנכרון יופיע כשיהיו מילים לשיר הזה",
                "Sync will appear once this song has lyrics",
                "ستظهر المزامنة عندما تكون لهذه الأغنية كلمات");
        // טיימר שינה: אריח חי ודיאלוג דק אחד לדקות
        // ולסוף־שיר/סוף־תור, אותו דיאלוג נקי בכשר
        // וברגיל בלי אזכור תמונות/וידאו בכותרת
        put("☾ טיימר שינה", "☾ Sleep timer", "☾ مؤقت النوم");
        phrase("☾ שינה: ", "☾ Sleep: ", "☾ النوم: ");
        phrase("טיימר שינה: ", "Sleep timer: ",
                "مؤقت النوم: ");
        phrase("סוף השיר", "Song end", "نهاية الأغنية");
        phrase("סוף התור", "Queue end", "نهاية القائمة");
        phrase("סוף שיר", "song end", "نهاية الأغنية");
        phrase("סוף תור", "queue end", "نهاية القائمة");
        phrase(" דק׳", " min", " دقيقة");
        put("הניגון ממשיך כרגיל",
                "Playback continues as usual",
                "يستمر التشغيل كالمعتاد");
        phrase("עוצר בעוד ", "Stops in ", "يتوقف بعد ");
        put("הספירה תתחיל עם הניגון",
                "The countdown starts with playback",
                "يبدأ العدّ مع التشغيل");
        put("עוצר בסוף השיר", "Stops at song end",
                "يتوقف في نهاية الأغنية");
        put("עוצר בסוף התור", "Stops at queue end",
                "يتوقف في نهاية القائمة");
        put("עצור בסוף התור", "Stop at queue end",
                "توقف في نهاية القائمة");
        put("כבר נבחר", "Already selected", "مختار أصلًا");
        put("לא נבחר", "Not selected", "غير مختار");
        phrase("נשארו ", "Left ", "تبقّى ");
        phrase(" שירים בתור", " songs in queue",
                " أغانٍ في القائمة");
        put("זה השיר האחרון בתור",
                "This is the last song in the queue",
                "هذه آخر أغنية في القائمة");
        put("אין תור — עוצר בסוף השיר הזה",
                "No queue — stops at this song's end",
                "لا قائمة — يتوقف في نهاية هذه الأغنية");
        put("יחליף את המצב הנוכחי",
                "Replaces the current setting",
                "يستبدل الإعداد الحالي");
        // UI58.1: דיאלוג מהירות אחד — כותרת, מצב, סוג,
        // יעד חי; חלק־חלק כמו במסך (split על " · ")
        put("◐ מהירות והאטה לתרגול",
                "◐ Speed and practice slow-down",
                "◐ السرعة وإبطاء التدرّب");
        put("מהירות", "Speed", "السرعة");
        phrase("מהירות נוכחית: ", "Current speed: ",
                "السرعة الحالية: ");
        put("האטה לתרגול", "Practice slow-down",
                "إبطاء التدرّب");
        put("מהירות מוגברת", "Faster speed",
                "سرعة أسرع");
        phrase("ייגמר בעוד ~", "Ends in ~",
                "ينتهي بعد ~");
        phrase(" · רגילה", " · normal", " · عادية");
        phrase(" · נוכחית", " · current", " · الحالية");
        // UI58.2: דיאלוג מראה הנגן אחד — אריח חי,
        // מצב, הסברי מצב, גודל ומתגים; חלק־חלק
        // כמו במסך (split על " · " בשורת המצב)
        put("א מראה הנגן", "א Player look",
                "א مظهر المشغّل");
        phrase("מראה הנגן: רגיל", "Player look: Regular",
                "مظهر المشغّل: عادي");
        phrase("מראה הנגן: במה", "Player look: Stage",
                "مظهر المشغّل: مسرح");
        phrase("מראה הנגן: נהיגה", "Player look: Driving",
                "مظهر المشغّل: قيادة");
        phrase("א מראה: רגיל", "א Look: Regular",
                "א المظهر: عادي");
        phrase("א מראה: במה", "א Look: Stage",
                "א المظهر: مسرح");
        phrase("א מראה: נהיגה", "א Look: Driving",
                "א المظهر: قيادة");
        phrase("מראה נוכחי: רגיל", "Current look: Regular",
                "المظهر الحالي: عادي");
        phrase("מראה נוכחי: במה", "Current look: Stage",
                "المظهر الحالي: مسرح");
        phrase("מראה נוכחי: נהיגה", "Current look: Driving",
                "المظهر الحالي: قيادة");
        phrase(" · כיתוב חזק", " · strong caption",
                " · تعليق قوي");
        phrase(" · מצב מיקוד", " · focus mode",
                " · وضع التركيز");
        phrase(" · כיתוב ", " · caption ", " · تعليق ");
        phrase(" · חזק", " · strong", " · قوي");
        phrase(" · מיקוד", " · focus", " · تركيز");
        put("כיתוב חזק פעיל", "Strong caption on",
                "التعليق القوي يعمل");
        put("כיתוב חזק כבוי", "Strong caption off",
                "التعليق القوي متوقف");
        put("מצב מיקוד פעיל", "Focus mode on",
                "وضع التركيز يعمل");
        put("מצב מיקוד כבוי", "Focus mode off",
                "وضع التركيز متوقف");
        put("רגיל — כיתוב קטן רץ למעלה",
                "Regular — small running caption on top",
                "عادي — تعليق صغير جارٍ في الأعلى");
        put("במה — תעתיק גדול, המסך נשאר דלוק",
                "Stage — large transliteration,"
                        + " screen stays on",
                "مسرح — نقل صوتي كبير،"
                        + " والشاشة تبقى مضيئة");
        put("נהיגה — כפתורים גדולים, בלי הקלדה"
                        + " ובלי תפריט, המסך נשאר דלוק",
                "Driving — large buttons, no typing"
                        + " and no menu, screen stays on",
                "قيادة — أزرار كبيرة، بلا كتابة"
                        + " وبلا قائمة، والشاشة تبقى مضيئة");
        put("גודל כיתוב", "Caption size", "حجم التعليق");
        put("כיתוב חזק וקריא — לבן על שחור,"
                        + " גם באור חזק",
                "Strong readable caption — white on"
                        + " black, even in bright light",
                "تعليق قوي ومقروء — أبيض على أسود،"
                        + " حتى في ضوء ساطع");
        put("מצב מיקוד — בלי עומס מול העיניים",
                "Focus mode — no clutter before"
                        + " your eyes",
                "وضع التركيز — بلا ازدحام أمام عينيك");
        // UI58.3: דיאלוג לולאת שורה וחזרות אחד —
        // אריח חי, מצב, יעד הפעלה, מספר בסך הכול;
        // חלק־חלק כמו במסך (split על " · " במצב).
        // ביטויי מצב ארוכים קודם: הם אחרי נקודת
        // המיון, וביטוי קצר („· עוד“/„· ללא הגבלה“)
        // שהיה רץ לפניהם היה אוכל אותם.
        phrase("לולאה כבויה · ", "Loop off · ",
                "التكرار متوقف · ");
        phrase("עוד אין שורה נוכחית · ",
                "No current line yet · ",
                "لا سطر حالي بعد · ");
        phrase("נשארה חזרה אחת · ", "One repeat left · ",
                "تبقّى تكرار واحد · ");
        phrase(" · ללא הגבלה — עד שתכבה",
                " · unlimited — until you turn it off",
                " · بلا حد — حتى توقفه");
        phrase("חזרות: ללא הגבלה", "Repeats: unlimited",
                "التكرار: بلا حد");
        put("↺ לולאת שורה וחזרות",
                "↺ Line loop and repeats",
                "↺ تكرار السطر وعدد المرات");
        put("כמה פעמים השורה תישמע בסך הכול",
                "How many times the line plays"
                        + " in total",
                "كم مرة يُسمع السطر في المجموع");
        phrase("לולאת שורה: כבויה",
                "Line loop: off", "تكرار السطر: متوقف");
        phrase("לולאת שורה: שורה ",
                "Line loop: line ", "تكرار السطر: سطر ");
        phrase("↺ לולאה כבויה", "↺ Loop off",
                "↺ التكرار متوقف");
        phrase("↺ לולאה שורה ", "↺ Loop line ",
                "↺ تكرار سطر ");
        phrase(" · עוד ", " · left ", " · تبقّى ");
        put("אחרונה", "last time", "الأخيرة");
        put("ללא הגבלה", "Unlimited", "بلا حد");
        phrase(" · ללא הגבלה", " · unlimited",
                " · بلا حد");
        put("פעם אחת", "Once", "مرة واحدة");
        put("פעם אחת בסך הכול", "Once in total",
                "مرة واحدة في المجموع");
        phrase(" פעמים בסך הכול", " times in total",
                " مرات في المجموع");
        phrase(" פעמים", " times", " مرات");
        put("פעם אחרונה", "Last time", "المرة الأخيرة");
        put("זו הפעם האחרונה", "This is the last time",
                "هذه المرة الأخيرة");
        put("נשארה חזרה אחת", "One repeat left",
                "تبقّى تكرار واحد");
        phrase(" חזרות", " repeats", " تكرارات");
        put("לולאה כבויה", "Loop off", "التكرار متوقف");
        phrase("השורה הנוכחית ", "Current line ",
                "السطر الحالي ");
        put("עוד אין שורה נוכחית",
                "No current line yet",
                "لا سطر حالي بعد");
        phrase("חזרות: ", "Repeats: ", "التكرار: ");
        phrase("לולאה פעילה על שורה ",
                "Loop on line ", "التكرار يعمل على سطر ");
        put("ללא הגבלה — עד שתכבה",
                "Unlimited — until you turn it off",
                "بلا حد — حتى توقفه");
        put("ללא הגבלה — עד שתכבה את הלולאה",
                "Unlimited — until you turn"
                        + " the loop off",
                "بلا حد — حتى توقف التكرار");
        put("פעם אחת בסך הכול — בלי חזרה",
                "Once in total — no repeat",
                "مرة واحدة في المجموع — بلا تكرار");
        phrase(" — חזרה אחת", " — one repeat",
                " — تكرار واحد");
        phrase("הפעל לולאה על שורה ", "Loop line ",
                "كرّر السطر ");
        put("הפעל לולאה על השורה הנוכחית",
                "Loop the current line",
                "كرّر السطر الحالي");
        phrase("כבה את הלולאה (שורה ",
                "Turn off the loop (line ",
                "أوقف التكرار (السطر ");
        put("השורה בלולאה", "Line in the loop",
                "السطر في التكرار");
        // UI58.5: דיאלוג חזרה וערבוב אחד — אריח חי,
        // מצב, יעד סוף־שיר לכל אפשרות וסיבה לפני
        // הקשה; חלק־חלק כמו במסך (split על " · "
        // במצב וביעד). ביטויים ארוכים קודם, לפני
        // „כבויה“/„שורה “ הגנריים שבסוף.
        put("↻ חזרה וערבוב", "↻ Repeat and shuffle",
                "↻ التكرار والخلط");
        put("חזרה על שיר או תור",
                "Repeat song or queue",
                "تكرار الأغنية أو القائمة");
        put("ערבוב התור", "Shuffle the queue",
                "خلط القائمة");
        put("הקשה פותחת בחירה ישירה",
                "Tap to choose directly",
                "اضغط للاختيار مباشرة");
        phrase("בסוף השיר הניגון ייעצר כאן",
                "At the song's end playback stops here",
                "في نهاية الأغنية يتوقف التشغيل هنا");
        phrase("מעבר לבד זמין בנגן הרגיל או בקובץ מקומי",
                "Auto-advance is available in the"
                        + " regular player or a local file",
                "الانتقال التلقائي متاح في المشغّل"
                        + " العادي أو ملف محلي");
        phrase("בסוף השיר הניגון ייעצר (עצור־אחרי־השיר)",
                "At the song's end playback stops"
                        + " (stop after song)",
                "في نهاية الأغنية يتوقف التشغيل"
                        + " (التوقف بعد الأغنية)");
        phrase("בסוף השיר הניגון ייעצר (שינה בסוף השיר)",
                "At the song's end playback stops"
                        + " (sleep at song end)",
                "في نهاية الأغنية يتوقف التشغيل"
                        + " (النوم في نهاية الأغنية)");
        phrase("בסוף השיר הניגון ייעצר (שינה בסוף התור)",
                "At the song's end playback stops"
                        + " (sleep at queue end)",
                "في نهاية الأغنية يتوقف التشغيل"
                        + " (النوم في نهاية القائمة)");
        phrase("בסוף השיר הוא יתחיל מחדש (שיר יחיד בתור)",
                "At the song's end it starts again"
                        + " (one song in the queue)",
                "في نهاية الأغنية تبدأ من جديد"
                        + " (أغنية واحدة في القائمة)");
        phrase("בסוף השיר הוא יתחיל מחדש",
                "At the song's end it starts again",
                "في نهاية الأغنية تبدأ من جديد");
        phrase("חזרה על השיר גוברת על עצור־אחרי־השיר"
                        + " ושינה בסוף שיר/תור",
                "Repeat song overrides stop-after"
                        + " and sleep at song/queue end",
                "تكرار الأغنية يتغلب على التوقف"
                        + " بعدها والنوم في نهاية"
                        + " الأغنية/القائمة");
        phrase("בסוף הקובץ יעבור לקובץ המקומי הבא",
                "At the file's end it moves to the"
                        + " next local file",
                "في نهاية الملف ينتقل إلى الملف"
                        + " المحلي التالي");
        phrase("נגינה אוטומטית כבויה"
                        + " — בסוף השיר לא יעבור לבד",
                "Autoplay is off — it will not"
                        + " advance by itself at song end",
                "التشغيل التلقائي متوقف — لن ينتقل"
                        + " وحده في نهاية الأغنية");
        phrase("בסוף השיר ייבחר שיר אחר באקראי מהתור",
                "At the song's end another song is"
                        + " picked at random from the queue",
                "في نهاية الأغنية تُختار أغنية أخرى"
                        + " عشوائيًا من القائمة");
        phrase("כל עוד ערבוב פעיל התור לא מגיע לסוף",
                "While shuffle is on the queue"
                        + " never reaches its end",
                "ما دام الخلط يعمل لا تصل القائمة"
                        + " إلى نهايتها");
        phrase("אין תור — בסוף השיר הניגון ייעצר",
                "No queue — playback stops at"
                        + " the song's end",
                "لا قائمة — يتوقف التشغيل في"
                        + " نهاية الأغنية");
        phrase("בסוף השיר יעבור לשיר הראשון בתור",
                "At the song's end it moves to the"
                        + " first song in the queue",
                "في نهاية الأغنية ينتقل إلى أول"
                        + " أغنية في القائمة");
        phrase("בסוף השיר יעבור לשיר הבא בתור",
                "At the song's end it moves to the"
                        + " next song in the queue",
                "في نهاية الأغنية ينتقل إلى الأغنية"
                        + " التالية في القائمة");
        phrase("בסוף השיר התור יתחיל מחדש מהשיר הראשון",
                "At the song's end the queue starts"
                        + " again from the first song",
                "في نهاية الأغنية تبدأ القائمة من"
                        + " جديد من الأغنية الأولى");
        phrase("שיר יחיד בתור — בסופו הניגון ייעצר",
                "One song in the queue — playback"
                        + " stops at its end",
                "أغنية واحدة في القائمة — يتوقف"
                        + " التشغيل في نهايتها");
        phrase("זה השיר האחרון בתור — בסופו הניגון ייעצר",
                "This is the last song in the queue"
                        + " — playback stops at its end",
                "هذه آخر أغنية في القائمة — يتوقف"
                        + " التشغيل في نهايتها");
        phrase("הבא ידני עדיין מתקדם",
                "Manual next still advances",
                "التالي اليدوي ما زال يتقدم");
        phrase("אין תור לערבב כרגע",
                "No queue to shuffle right now",
                "لا قائمة لخلطها الآن");
        phrase("ערבוב לא משנה שיר יחיד",
                "Shuffle does not change a single song",
                "الخلط لا يغيّر أغنية واحدة");
        phrase("חזרה וערבוב: ", "Repeat and shuffle: ",
                "التكرار والخلط: ");
        phrase("↻ על השיר", "↻ Song", "↻ الأغنية");
        phrase("↻ על התור", "↻ Queue", "↻ القائمة");
        phrase("↻ כבויה", "↻ Off", "↻ متوقف");
        phrase("⇄ פעיל", "⇄ On", "⇄ يعمل");
        phrase("⇄ כבוי", "⇄ Off", "⇄ متوقف");
        phrase("חזרה: על השיר", "Repeat: song",
                "التكرار: الأغنية");
        phrase("חזרה: על התור", "Repeat: queue",
                "التكرار: القائمة");
        phrase("חזרה: כבויה", "Repeat: off",
                "التكرار: متوقف");
        phrase("ערבוב פעיל", "Shuffle on",
                "الخلط يعمل");
        phrase("ערבוב: פעיל", "Shuffle: on",
                "الخلط: يعمل");
        phrase("ערבוב: כבוי", "Shuffle: off",
                "الخلط: متوقف");
        put("על השיר", "Song", "الأغنية");
        put("על התור", "Queue", "القائمة");
        phrase("על השיר", "song", "الأغنية");
        phrase("על התור", "queue", "القائمة");
        phrase("ערבוב כבוי", "shuffle off",
                "الخلط متوقف");
        phrase("אין תור", "No queue", "لا قائمة");
        put("שיר יחיד בתור", "One song in the queue",
                "أغنية واحدة في القائمة");
        phrase(" מתוך ", " of ", " من ");
        phrase(" בתור", " in queue", " في القائمة");
        phrase("תור של ", "Queue of ", "قائمة من ");
        phrase(" שירים", " songs", " أغانٍ");
        put("חזרה על השיר — אותו שיר שוב ושוב",
                "Repeat song — the same song"
                        + " again and again",
                "تكرار الأغنية — الأغنية نفسها"
                        + " مرارًا وتكرارًا");
        put("חזרה על התור — מההתחלה בסוף התור",
                "Repeat queue — from the start"
                        + " at the queue's end",
                "تكرار القائمة — من البداية في"
                        + " نهاية القائمة");
        put("חזרה כבויה — בלי לחזור על שיר או תור",
                "Repeat off — no song or queue repeat",
                "التكرار متوقف — بلا تكرار أغنية"
                        + " أو قائمة");
        put("ערבוב פעיל — שיר אחר באקראי מהתור",
                "Shuffle on — another song at"
                        + " random from the queue",
                "الخلط يعمل — أغنية أخرى عشوائيًا"
                        + " من القائمة");
        put("ערבוב כבוי — לפי סדר התור",
                "Shuffle off — in queue order",
                "الخلط متوقف — حسب ترتيب القائمة");
        phrase("כבויה", "off", "متوقفة");
        // UI58.6: דיאלוג איכות ורקע אחד, ברגיל בלבד —
        // אריח חי, מצב, שרשרת איכות ויעד רקע לפני
        // הקשה; חלק־חלק כמו במסך (split על " · "
        // במצב וביעד). ביטויים ארוכים קודם, לפני
        // „שורה “/„רשימה “ הגנריים שבסוף.
        put("▣ איכות ורקע", "▣ Image quality and background",
                "▣ جودة الصورة والخلفية");
        put("איכות תמונת השיר", "Song image quality",
                "جودة صورة الأغنية");
        put("רקע אמנות מקורי · 2560×1440",
                "Original artwork background · 2560×1440",
                "خلفية فنية أصلية · 2560×1440");
        put("▦ רקע הבא", "▦ Next background",
                "▦ الخلفية التالية");
        put("▦ רקע קודם", "▦ Previous background",
                "▦ الخلفية السابقة");
        put("איפוס לרקע השיר",
                "Reset to the song's background",
                "إعادة إلى خلفية الأغنية");
        put("מקסימלית — maxres, ואם אין sd ואז hq",
                "Maximum — maxres, then sd, then hq",
                "قصوى — maxres، ثم sd، ثم hq");
        put("מאוזנת — sd, ואם אין hq",
                "Balanced — sd, then hq",
                "متوازنة — sd، ثم hq");
        put("חסכונית — hq, ואם אין mq",
                "Saver — hq, then mq",
                "موفرة — hq، ثم mq");
        phrase("חיסכון סוללה פעיל — תמונות השירים והרקע"
                        + " לא מוצגים כרגע, הבחירה נשמרת",
                "Battery saver is on — song images and"
                        + " the background are not shown"
                        + " now, the choice is saved",
                "توفير البطارية يعمل — صور الأغاني"
                        + " والخلفية لا تظهر الآن،"
                        + " والاختيار محفوظ");
        phrase("חיסכון סוללה פעיל — הרקע לא מוצג כרגע,"
                        + " הבחירה נשמרת",
                "Battery saver is on — the background"
                        + " is not shown now,"
                        + " the choice is saved",
                "توفير البطارية يعمل — الخلفية لا تظهر"
                        + " الآن، والاختيار محفوظ");
        phrase("חיסכון נתונים פעיל — תמונות השירים"
                        + " לא נטענות כרגע, הבחירה נשמרת",
                "Data saver is on — song images are"
                        + " not loaded now,"
                        + " the choice is saved",
                "توفير البيانات يعمل — صور الأغاني"
                        + " لا تُحمَّل الآن،"
                        + " والاختيار محفوظ");
        phrase("הווידאו מוצג עכשיו — הרקע ייראה כשהווידאו"
                        + " לא מוצג על המשטח",
                "Video is showing now — the background"
                        + " will show when video is not"
                        + " on the surface",
                "الفيديو يظهر الآن — ستظهر الخلفية"
                        + " عندما لا يظهر الفيديو"
                        + " على السطح");
        phrase("הבחירה נשמרת — תמונות השירים לא נטענות כרגע",
                "The choice is saved — song images"
                        + " are not loaded now",
                "الاختيار محفوظ — صور الأغاني"
                        + " لا تُحمَّل الآن");
        phrase("תמונות השירים ברשימות ייטענו באיכות הזו",
                "Song images in lists will load"
                        + " at this quality",
                "ستُحمَّل صور الأغاني في القوائم"
                        + " بهذه الجودة");
        phrase("מוסט מהרקע של השיר, חל על כל השירים",
                "Shifted from the song's background,"
                        + " applies to all songs",
                "مزاحة عن خلفية الأغنية،"
                        + " وتنطبق على كل الأغاني");
        phrase("זה הרקע של השיר",
                "This is the song's background",
                "هذه خلفية الأغنية");
        phrase("כבר ברקע של השיר",
                "Already the song's background",
                "هي خلفية الأغنية أصلًا");
        phrase("יחזור לרקע של השיר",
                "Back to the song's background",
                "عودة إلى خلفية الأغنية");
        phrase("משטח הנגן יראה רקע ",
                "The player surface will show background ",
                "سيظهر سطح المشغّل الخلفية ");
        phrase("איפוס לרקע השיר · ",
                "Reset to the song's background · ",
                "إعادة إلى خلفية الأغنية · ");
        phrase("▦ רקע הבא · ", "▦ Next background · ",
                "▦ الخلفية التالية · ");
        phrase("▦ רקע קודם · ", "▦ Previous background · ",
                "▦ الخلفية السابقة · ");
        phrase("איכות ורקע: ",
                "Image quality and background: ",
                "جودة الصورة والخلفية: ");
        phrase("איכות תמונה: מקסימלית",
                "Image quality: maximum",
                "جودة الصورة: قصوى");
        phrase("איכות תמונה: מאוזנת",
                "Image quality: balanced",
                "جودة الصورة: متوازنة");
        phrase("איכות תמונה: חסכונית",
                "Image quality: saver",
                "جودة الصورة: موفرة");
        phrase("▣ מקסימלית", "▣ Maximum", "▣ قصوى");
        phrase("▣ מאוזנת", "▣ Balanced", "▣ متوازنة");
        phrase("▣ חסכונית", "▣ Saver", "▣ موفرة");
        phrase("מקסימלית", "maximum", "قصوى");
        phrase("מאוזנת", "balanced", "متوازنة");
        phrase("חסכונית", "saver", "موفرة");
        phrase("רקע ", "Background ", "الخلفية ");
        // UI58.7: דיאלוג תעתיק וניקוד אחד — אריח חי,
        // מצב, תצוגה מהשורה ויעד לפני הקשה; חלק־חלק
        // כמו במסך (split על " · " במצב). ביטויים
        // ארוכים קודם, לפני „שורה “ הגנרי שבסוף.
        put("א תעתיק וניקוד",
                "א Transliteration and nikud",
                "א النقل الصوتي والتشكيل");
        put("תצוגה מקדימה מהשורה הנוכחית",
                "Preview from the current line",
                "معاينة من السطر الحالي");
        put("תצוגה מקדימה מהשורה הראשונה",
                "Preview from the first line",
                "معاينة من السطر الأول");
        put("מוצג — רואים את התעתיק כפי ששרים",
                "Shown — see the transliteration"
                        + " as sung",
                "ظاهر — ترى النقل الصوتي كما يُغنّى");
        put("מוסתר לתרגול — השורות ממוסכות,"
                        + " בלי ערבית ומשמעות",
                "Hidden for practice — lines are"
                        + " masked, no Arabic or meaning",
                "مخفي للتدرب — الأسطر مقنّعة،"
                        + " بلا عربية أو معنى");
        put("ניקוד פעיל — בסגנון פיוטים, כפי ששרים",
                "Nikud on — piyutim style, as sung",
                "التشكيل يعمل — بأسلوب البيوتيم،"
                        + " كما يُغنّى");
        put("ניקוד כבוי — אותיות בלבד,"
                        + " בלי סימני ניקוד",
                "Nikud off — letters only,"
                        + " no vowel marks",
                "التشكيل متوقف — حروف فقط،"
                        + " بلا علامات تشكيل");
        phrase("תעתיק וניקוד: מוסתר לתרגול",
                "Transliteration and nikud:"
                        + " hidden for practice",
                "النقل الصوتي والتشكيل: مخفي للتدرب");
        phrase("תעתיק וניקוד: מוצג",
                "Transliteration and nikud: shown",
                "النقل الصوتي والتشكيل: ظاهر");
        phrase("תעתיק: מוסתר לתרגול",
                "Transliteration: hidden for practice",
                "النقل الصوتي: مخفي للتدرب");
        phrase("תעתיק: מוצג",
                "Transliteration: shown",
                "النقل الصوتي: ظاهر");
        phrase("ניקוד: פעיל — נשמר, ייראה כשהתעתיק יוצג",
                "Nikud: on — saved, will show when"
                        + " the transliteration is shown",
                "التشكيل: يعمل — محفوظ، سيظهر عندما"
                        + " يظهر النقل الصوتي");
        phrase("ניקוד: כבוי — נשמר, בלי ניקוד"
                        + " כשהתעתיק יוצג",
                "Nikud: off — saved, no nikud when"
                        + " the transliteration is shown",
                "التشكيل: متوقف — محفوظ، بلا تشكيل"
                        + " عندما يظهر النقل الصوتي");
        phrase("ניקוד: פעיל", "Nikud: on",
                "التشكيل: يعمل");
        phrase("ניקוד: כבוי", "Nikud: off",
                "التشكيل: متوقف");
        phrase("ניקוד ✓", "Nikud ✓", "التشكيل ✓");
        phrase("ניקוד פעיל", "Nikud on",
                "التشكيل يعمل");
        phrase("ניקוד כבוי", "Nikud off",
                "التشكيل متوقف");
        phrase("א מוסתר", "א Hidden", "א مخفي");
        phrase("א מוצג", "א Shown", "א ظاهر");
        phrase("אין מילים לשיר הזה כרגע — הבחירה"
                        + " נשמרת גם לשירים הבאים",
                "No lyrics for this song yet — the"
                        + " choice is saved for later"
                        + " songs too",
                "لا كلمات لهذه الأغنية بعد — الاختيار"
                        + " محفوظ للأغاني التالية أيضًا");
        phrase("שכבת התעתיק לא פעילה ברשימת השורות"
                        + " — הכיתוב הרץ עדיין מראה"
                        + " את השורה",
                "The transliteration layer is off"
                        + " in the line list — the running"
                        + " caption still shows the line",
                "طبقة النقل الصوتي متوقفة في قائمة"
                        + " الأسطر — التسمية الجارية ما زالت"
                        + " تُظهر السطر");
        phrase("שכבת התעתיק לא פעילה ברשימת השורות",
                "The transliteration layer is off"
                        + " in the line list",
                "طبقة النقل الصوتي متوقفة في قائمة"
                        + " الأسطر");
        phrase("השורות ימוסכו גם במיני, בחלון הצף"
                        + " ובהתראה — בלי לגלות את התשובה",
                "Lines will be masked in the mini"
                        + " player, floating window and"
                        + " notification too — without"
                        + " revealing the answer",
                "ستُقنّع الأسطر في المشغّل المصغّر"
                        + " والنافذة العائمة والإشعار أيضًا"
                        + " — دون كشف الإجابة");
        phrase("השורות והכיתוב יראו את התעתיק"
                        + " עם ניקוד מיד",
                "Lines and caption will show the"
                        + " transliteration with nikud"
                        + " right away",
                "ستُظهر الأسطر والتسمية النقل الصوتي"
                        + " مع التشكيل فورًا");
        phrase("השורות והכיתוב יראו את התעתיק"
                        + " בלי ניקוד מיד",
                "Lines and caption will show the"
                        + " transliteration without nikud"
                        + " right away",
                "ستُظهر الأسطر والتسمية النقل الصوتي"
                        + " بلا تشكيل فورًا");
        phrase("הבחירה נשמרת — הניקוד ייראה"
                        + " כשהתעתיק יוצג שוב",
                "The choice is saved — nikud will"
                        + " show when the transliteration"
                        + " is shown again",
                "الاختيار محفوظ — سيظهر التشكيل عندما"
                        + " يظهر النقل الصوتي مجددًا");
        phrase("הבחירה נשמרת — בלי ניקוד"
                        + " כשהתעתיק יוצג שוב",
                "The choice is saved — no nikud when"
                        + " the transliteration is shown"
                        + " again",
                "الاختيار محفوظ — بلا تشكيل عندما"
                        + " يظهر النقل الصوتي مجددًا");
        phrase("השורות והכיתוב יקבלו ניקוד מיד",
                "Lines and caption will get nikud"
                        + " right away",
                "ستحصل الأسطر والتسمية على التشكيل"
                        + " فورًا");
        phrase("הניקוד יוסר מהשורות ומהכיתוב מיד",
                "Nikud will be removed from lines"
                        + " and caption right away",
                "سيُزال التشكيل من الأسطر والتسمية"
                        + " فورًا");
        // UI58.8: דיאלוג ערבית ומשמעות אחד — צ'יפ חי,
        // אריח חי, מצב, תצוגה מהשורה ויעד לפני הקשה;
        // חלק־חלק כמו במסך (split על " · " במצב).
        // ביטויים ארוכים קודם, לפני „שורה “ הגנרי.
        put("א ערבית ומשמעות",
                "א Arabic and meaning",
                "א العربية والمعنى");
        put("שכבת ערבית", "Arabic layer",
                "طبقة العربية");
        put("שכבת משמעות", "Meaning layer",
                "طبقة المعنى");
        put("ערבית פעיל — המילים בערבית"
                        + " מתחת לכל שורה",
                "Arabic on — the Arabic words"
                        + " under every line",
                "العربية تعمل — الكلمات بالعربية"
                        + " تحت كل سطر");
        put("ערבית כבוי — בלי מילים בערבית"
                        + " מתחת לשורה",
                "Arabic off — no Arabic words"
                        + " under the line",
                "العربية متوقفة — بلا كلمات"
                        + " بالعربية تحت السطر");
        put("משמעות פעיל — פירוש בעברית"
                        + " מתחת לשורה, כשיש",
                "Meaning on — a Hebrew gloss"
                        + " under the line, when there"
                        + " is one",
                "المعنى يعمل — شرح بالعبرية تحت"
                        + " السطر، عندما يوجد");
        put("משמעות כבוי — בלי פירוש"
                        + " מתחת לשורה",
                "Meaning off — no gloss under"
                        + " the line",
                "المعنى متوقف — بلا شرح تحت السطر");
        put("בלי ערבית ובלי משמעות מתחת לשורה",
                "No Arabic and no meaning under"
                        + " the line",
                "بلا عربية وبلا معنى تحت السطر");
        put("לשורה הזו אין ערבית להציג",
                "This line has no Arabic to show",
                "لا عربية لهذا السطر لعرضها");
        phrase("ערבית ומשמעות:",
                "Arabic and meaning:",
                "العربية والمعنى:");
        phrase("ערבית: פעיל", "Arabic: on",
                "العربية: تعمل");
        phrase("ערבית: כבוי", "Arabic: off",
                "العربية: متوقفة");
        phrase("משמעות: פעיל", "Meaning: on",
                "المعنى: يعمل");
        phrase("משמעות: כבוי", "Meaning: off",
                "المعنى: متوقف");
        phrase("ערבית פעיל", "Arabic on",
                "العربية تعمل");
        phrase("ערבית כבוי", "Arabic off",
                "العربية متوقفة");
        phrase("משמעות פעיל", "Meaning on",
                "المعنى يعمل");
        phrase("משמעות כבוי", "Meaning off",
                "المعنى متوقف");
        phrase("ערבית ✓", "Arabic ✓", "العربية ✓");
        phrase("משמעות ✓", "Meaning ✓", "المعنى ✓");
        phrase("מוסתר לתרגול כרגע — הבחירה נשמרת,"
                        + " תיראה כשהתעתיק יוצג שוב",
                "Hidden for practice right now"
                        + " — the choice is saved and"
                        + " will show when the"
                        + " transliteration is shown"
                        + " again",
                "مخفي للتدرب الآن — الاختيار محفوظ"
                        + " وسيظهر عندما يظهر النقل"
                        + " الصوتي مجددًا");
        phrase("כל השכבות כבויות — מוצג תעתיק",
                "All layers off — showing"
                        + " transliteration",
                "كل الطبقات متوقفة — يُعرض النقل"
                        + " الصوتي");
        phrase("הכיתוב, המיני, הצף, ההתראה"
                        + " והווידג׳ט בתעתיק בלבד",
                "Caption, mini player, floating"
                        + " window, notification and"
                        + " widget stay in"
                        + " transliteration only",
                "التسمية والمشغّل المصغّر والنافذة"
                        + " العائمة والإشعار والأداة"
                        + " تبقى بالنقل الصوتي فقط");
        phrase("הבחירה נשמרת — הערבית תיראה מתחת"
                        + " לשורות כשהתעתיק יוצג שוב",
                "The choice is saved — Arabic"
                        + " will show under the lines"
                        + " when the transliteration is"
                        + " shown again",
                "الاختيار محفوظ — ستظهر العربية"
                        + " تحت الأسطر عندما يظهر النقل"
                        + " الصوتي مجددًا");
        phrase("הבחירה נשמרת — בלי ערבית מתחת"
                        + " לשורות כשהתעתיק יוצג שוב",
                "The choice is saved — no Arabic"
                        + " under the lines when the"
                        + " transliteration is shown"
                        + " again",
                "الاختيار محفوظ — بلا عربية تحت"
                        + " الأسطر عندما يظهر النقل"
                        + " الصوتي مجددًا");
        phrase("הערבית תופיע מיד מתחת לשורות"
                        + " ובתיאור קורא המסך, ותיכלל"
                        + " בהעתקת שורה ובתרגול שמיעה",
                "Arabic will appear right away"
                        + " under the lines and in the"
                        + " screen-reader description,"
                        + " and will be included when"
                        + " copying a line and in the"
                        + " listening exercise",
                "ستظهر العربية فورًا تحت الأسطر وفي"
                        + " وصف قارئ الشاشة، وستُضمّن عند"
                        + " نسخ سطر وفي تمرين الاستماع");
        phrase("הערבית תוסר מיד מהשורות ומתיאור"
                        + " קורא המסך, ולא תיכלל בהעתקת"
                        + " שורה ובתרגול שמיעה",
                "Arabic will be removed right"
                        + " away from the lines and the"
                        + " screen-reader description,"
                        + " and will not be included"
                        + " when copying a line or in"
                        + " the listening exercise",
                "ستُزال العربية فورًا من الأسطر ومن"
                        + " وصف قارئ الشاشة، ولن تُضمّن عند"
                        + " نسخ سطر أو في تمرين الاستماع");
        phrase("הבחירה נשמרת — המשמעות תיראה מתחת"
                        + " לשורות כשהתעתיק יוצג שוב",
                "The choice is saved — meaning"
                        + " will show under the lines"
                        + " when the transliteration is"
                        + " shown again",
                "الاختيار محفوظ — سيظهر المعنى تحت"
                        + " الأسطر عندما يظهر النقل"
                        + " الصوتي مجددًا");
        phrase("הבחירה נשמרת — בלי משמעות מתחת"
                        + " לשורות כשהתעתיק יוצג שוב",
                "The choice is saved — no meaning"
                        + " under the lines when the"
                        + " transliteration is shown"
                        + " again",
                "الاختيار محفوظ — بلا معنى تحت"
                        + " الأسطر عندما يظهر النقل"
                        + " الصوتي مجددًا");
        phrase("המשמעות תופיע מיד מתחת לשורות"
                        + " ובתיאור קורא המסך",
                "Meaning will appear right away"
                        + " under the lines and in the"
                        + " screen-reader description",
                "سيظهر المعنى فورًا تحت الأسطر وفي"
                        + " وصف قارئ الشاشة");
        phrase("המשמעות תוסר מיד מהשורות ומתיאור"
                        + " קורא המסך",
                "Meaning will be removed right"
                        + " away from the lines and the"
                        + " screen-reader description",
                "سيُزال المعنى فورًا من الأسطر ومن"
                        + " وصف قارئ الشاشة");
        // UI59.2: „משך 4:12“ כחלק־מצב בודד, אחרי
        // הביטויים הארוכים שמכילים משך („משך השיר
        // לא ידוע והסוף…“) — כאן הוא כבר לא שובר אותם
        phrase("משך ", "Length ", "المدة ");
        // UI59.1: שמות מקור מילים אחרונים, אחרי
        // ביטויים ארוכים שמכילים שמיעה/תיאור
        // (58.8) — בבלוק הממוין הם שברו אותם באמצע
        phrase("כתוביות ידניות", "Manual captions",
                "ترجمة يدوية");
        phrase("כתוביות אוטומטיות",
                "Automatic captions", "ترجمة تلقائية");
        phrase("מילים שהדבקת", "Lyrics you pasted",
                "كلمات لصقتها");
        phrase("מקור לא ידוע", "Unknown source",
                "مصدر غير معروف");
        phrase("אתר מילים", "Lyrics site",
                "موقع كلمات");
        phrase("תיקון אישי", "Your correction",
                "تصحيحك");
        phrase("כתוביות", "Captions", "ترجمة");
        phrase("מאגר", "Database", "قاعدة بيانات");
        phrase("קטלוג", "Catalog", "فهرس");
        phrase("שמיעה", "Hearing", "سمع");
        phrase("תיאור", "Description", "وصف");
        // UI59.6: דיאלוג תור אחד — אריח חי,
        // מצב, תצוגה ויעד לפני הקשה; חלק־חלק
        // כמו במסך. הבלוק אחרי הביטויים הארוכים
        // של חזרה־וערבוב ועצור־אחרי, כדי שביטוי
        // קצר כמו „הבא בתור“ לא ישבור אותם.
        put("הקשה על שיר קופצת אליו וסוגרת את הדיאלוג והתפריט",
                "Tapping a song jumps to it and closes the dialog and menu",
                "النقر على أغنية يقفز إليها ويغلق الحوار والقائمة");
        phrase("הקשה על שיר קופצת אליו וסוגרת את הדיאלוג והתפריט",
                "Tapping a song jumps to it and closes the dialog and menu",
                "النقر على أغنية يقفز إليها ويغلق الحوار والقائمة");
        put("✕ מסיר מהתור, השיר הנוכחי ממשיך להתנגן",
                "✕ removes from the queue, the current song keeps playing",
                "✕ يزيل من القائمة، والأغنية الحالية تستمر");
        phrase("✕ מסיר מהתור, השיר הנוכחי ממשיך להתנגן",
                "✕ removes from the queue, the current song keeps playing",
                "✕ يزيل من القائمة، والأغنية الحالية تستمر");
        put("ההמשך יתערבב",
                "What is next will be shuffled",
                "سيُخلط ما يلي");
        phrase("ההמשך יתערבב",
                "What is next will be shuffled",
                "سيُخلط ما يلي");
        put("השיר הנוכחי ומה שכבר התנגן לא זזים",
                "The current song and what already played do not move",
                "الأغنية الحالية وما تم تشغيله لا يتحركان");
        phrase("השיר הנוכחי ומה שכבר התנגן לא זזים",
                "The current song and what already played do not move",
                "الأغنية الحالية وما تم تشغيله لا يتحركان");
        put("סדר ההמשך יתהפך",
                "The order of what is next will be reversed",
                "سيُعكس ترتيب ما يلي");
        phrase("סדר ההמשך יתהפך",
                "The order of what is next will be reversed",
                "سيُعكس ترتيب ما يلي");
        put("ההמשך יסודר מהקצר לארוך",
                "What is next will be sorted shortest first",
                "سيُرتب ما يلي من الأقصر إلى الأطول");
        phrase("ההמשך יסודר מהקצר לארוך",
                "What is next will be sorted shortest first",
                "سيُرتب ما يلي من الأقصر إلى الأطول");
        put("משך לא ידוע בסוף",
                "Unknown length at the end",
                "المدة غير المعروفة في النهاية");
        phrase("משך לא ידוע בסוף",
                "Unknown length at the end",
                "المدة غير المعروفة في النهاية");
        put("השיר הנוכחי לא זז",
                "The current song does not move",
                "الأغنية الحالية لا تتحرك");
        phrase("השיר הנוכחי לא זז",
                "The current song does not move",
                "الأغنية الحالية لا تتحرك");
        put("כפילות אחת תוסר מההמשך",
                "One duplicate will be removed from what is next",
                "سيُزال تكرار واحد مما يلي");
        phrase("כפילות אחת תוסר מההמשך",
                "One duplicate will be removed from what is next",
                "سيُزال تكرار واحد مما يلي");
        put("שיר אחד שכבר התנגן יוסר",
                "One already-played song will be removed",
                "ستُزال أغنية واحدة تم تشغيلها");
        phrase("שיר אחד שכבר התנגן יוסר",
                "One already-played song will be removed",
                "ستُزال أغنية واحدة تم تشغيلها");
        put("הנוכחי וההמשך נשארים",
                "The current song and what is next stay",
                "الحالية وما يلي يبقيان");
        phrase("הנוכחי וההמשך נשארים",
                "The current song and what is next stay",
                "الحالية وما يلي يبقيان");
        put("כל התור יתערבב חכם לפי טעם, בלי אותו זמר ברצף כשאפשר",
                "The whole queue will be smart-shuffled by taste, without the same singer in a row when possible",
                "ستُخلط القائمة كلها بذكاء حسب الذوق، دون نفس المطرب متتاليًا عند الإمكان");
        phrase("כל התור יתערבב חכם לפי טעם, בלי אותו זמר ברצף כשאפשר",
                "The whole queue will be smart-shuffled by taste, without the same singer in a row when possible",
                "ستُخلط القائمة كلها بذكاء حسب الذوق، دون نفس المطرب متتاليًا عند الإمكان");
        put("השיר הנוכחי ממשיך להתנגן והמקום שלו יכול להשתנות",
                "The current song keeps playing and its place may change",
                "الأغنية الحالية تستمر وقد يتغير مكانها");
        phrase("השיר הנוכחי ממשיך להתנגן והמקום שלו יכול להשתנות",
                "The current song keeps playing and its place may change",
                "الأغنية الحالية تستمر وقد يتغير مكانها");
        put("התור עצמו לא משתנה",
                "The queue itself does not change",
                "القائمة نفسها لا تتغير");
        phrase("התור עצמו לא משתנה",
                "The queue itself does not change",
                "القائمة نفسها لا تتغير");
        put("השירים עצמם לא נמחקים",
                "The songs themselves are not deleted",
                "الأغاني نفسها لا تُحذف");
        phrase("השירים עצמם לא נמחקים",
                "The songs themselves are not deleted",
                "الأغاني نفسها لا تُحذف");
        put("השיר הנוכחי ממשיך להתנגן",
                "The current song keeps playing",
                "الأغنية الحالية تستمر");
        phrase("השיר הנוכחי ממשיך להתנגן",
                "The current song keeps playing",
                "الأغنية الحالية تستمر");
        put("אחר כך אפשר לבטל כאן",
                "Afterwards you can undo here",
                "بعد ذلك يمكنك التراجع هنا");
        phrase("אחר כך אפשר לבטל כאן",
                "Afterwards you can undo here",
                "بعد ذلك يمكنك التراجع هنا");
        put("ייפתח התור המלא בספרייה, עם חיפוש בתור והזזת שירים למעלה ולמטה",
                "The full queue will open in the library, with queue search and moving songs up and down",
                "ستُفتح القائمة الكاملة في المكتبة، مع بحث في القائمة ونقل الأغاني لأعلى وأسفل");
        phrase("ייפתח התור המלא בספרייה, עם חיפוש בתור והזזת שירים למעלה ולמטה",
                "The full queue will open in the library, with queue search and moving songs up and down",
                "ستُفتح القائمة الكاملة في المكتبة، مع بحث في القائمة ونقل الأغاني لأعلى وأسفل");
        put("הדיאלוג והתפריט ייסגרו",
                "The dialog and menu will close",
                "سيُغلق الحوار والقائمة");
        phrase("הדיאלוג והתפריט ייסגרו",
                "The dialog and menu will close",
                "سيُغلق الحوار والقائمة");
        put("אפשר לבטל כאן",
                "You can undo here",
                "يمكنك التراجع هنا");
        phrase("אפשר לבטל כאן",
                "You can undo here",
                "يمكنك التراجع هنا");
        put("הדיאלוג נשאר פתוח ואפשר לבטל כאן",
                "The dialog stays open and you can undo here",
                "يبقى الحوار مفتوحًا ويمكنك التراجع هنا");
        phrase("הדיאלוג נשאר פתוח ואפשר לבטל כאן",
                "The dialog stays open and you can undo here",
                "يبقى الحوار مفتوحًا ويمكنك التراجع هنا");
        put("באורח שינויי התור עובדים עכשיו ולא נשמרים לפעם הבאה",
                "In guest mode queue changes work now and are not saved for next time",
                "في وضع الضيف تغييرات القائمة تعمل الآن ولا تُحفظ للمرة التالية");
        phrase("באורח שינויי התור עובדים עכשיו ולא נשמרים לפעם הבאה",
                "In guest mode queue changes work now and are not saved for next time",
                "في وضع الضيف تغييرات القائمة تعمل الآن ولا تُحفظ للمرة التالية");
        put("קריאת התור וקפיצה עובדות גם באורח",
                "Reading the queue and jumping work in guest mode too",
                "قراءة القائمة والقفز يعملان في وضع الضيف أيضًا");
        phrase("קריאת התור וקפיצה עובדות גם באורח",
                "Reading the queue and jumping work in guest mode too",
                "قراءة القائمة والقفز يعملان في وضع الضيف أيضًا");
        put("אפשר להוסיף שירים או לפתוח את התור המלא בספרייה",
                "You can add songs or open the full queue in the library",
                "يمكنك إضافة أغانٍ أو فتح القائمة الكاملة في المكتبة");
        phrase("אפשר להוסיף שירים או לפתוח את התור המלא בספרייה",
                "You can add songs or open the full queue in the library",
                "يمكنك إضافة أغانٍ أو فتح القائمة الكاملة في المكتبة");
        put("באורח התור לא נשמר לפעם הבאה",
                "In guest mode the queue is not saved for next time",
                "في وضع الضيف لا تُحفظ القائمة للمرة التالية");
        phrase("באורח התור לא נשמר לפעם הבאה",
                "In guest mode the queue is not saved for next time",
                "في وضع الضيف لا تُحفظ القائمة للمرة التالية");
        put("השיר הנוכחי לא בתור",
                "The current song is not in the queue",
                "الأغنية الحالية ليست في القائمة");
        phrase("השיר הנוכחי לא בתור",
                "The current song is not in the queue",
                "الأغنية الحالية ليست في القائمة");
        put("אין הבא מהשיר הזה",
                "There is no next from this song",
                "لا تالي من هذه الأغنية");
        phrase("אין הבא מהשיר הזה",
                "There is no next from this song",
                "لا تالي من هذه الأغنية");
        put("הבא באקראי בערבוב",
                "Next is random in shuffle",
                "التالي عشوائي في الخلط");
        phrase("הבא באקראי בערבוב",
                "Next is random in shuffle",
                "التالي عشوائي في الخلط");
        put("הבא מראש התור",
                "Next is from the start of the queue",
                "التالي من بداية القائمة");
        phrase("הבא מראש התור",
                "Next is from the start of the queue",
                "التالي من بداية القائمة");
        put("אין שיר הבא בתור",
                "There is no next song in the queue",
                "لا أغنية تالية في القائمة");
        phrase("אין שיר הבא בתור",
                "There is no next song in the queue",
                "لا أغنية تالية في القائمة");
        put("שיר יחיד בתור",
                "Only song in the queue",
                "الأغنية الوحيدة في القائمة");
        phrase("שיר יחיד בתור",
                "Only song in the queue",
                "الأغنية الوحيدة في القائمة");
        put("שיר אחד בתור",
                "One song in the queue",
                "أغنية واحدة في القائمة");
        phrase("שיר אחד בתור",
                "One song in the queue",
                "أغنية واحدة في القائمة");
        put("אין המשך בתור",
                "Nothing after this in the queue",
                "لا شيء بعد هذا في القائمة");
        phrase("אין המשך בתור",
                "Nothing after this in the queue",
                "لا شيء بعد هذا في القائمة");
        put("שיר אחד בהמשך",
                "One song after this",
                "أغنية واحدة بعد هذا");
        phrase("שיר אחד בהמשך",
                "One song after this",
                "أغنية واحدة بعد هذا");
        put("עוד לא התנגנו שירים בתור",
                "No queue songs have played yet",
                "لم تُشغَّل أغانٍ من القائمة بعد");
        phrase("עוד לא התנגנו שירים בתור",
                "No queue songs have played yet",
                "لم تُشغَّل أغانٍ من القائمة بعد");
        put("שיר אחד כבר התנגן",
                "One song already played",
                "أغنية واحدة تم تشغيلها");
        phrase("שיר אחד כבר התנגן",
                "One song already played",
                "أغنية واحدة تم تشغيلها");
        put("חזרה על השיר פעילה",
                "Repeat song is on",
                "تكرار الأغنية يعمل");
        phrase("חזרה על השיר פעילה",
                "Repeat song is on",
                "تكرار الأغنية يعمل");
        put("חזרה על התור פעילה",
                "Repeat queue is on",
                "تكرار القائمة يعمل");
        phrase("חזרה על התור פעילה",
                "Repeat queue is on",
                "تكرار القائمة يعمل");
        put("התור עכשיו — ריק",
                "The queue now — empty",
                "القائمة الآن — فارغة");
        phrase("התור עכשיו — ריק",
                "The queue now — empty",
                "القائمة الآن — فارغة");
        put("מתנגן עכשיו ✓",
                "Playing now ✓",
                "تُشغَّل الآن ✓");
        phrase("מתנגן עכשיו ✓",
                "Playing now ✓",
                "تُشغَّل الآن ✓");
        put("השיר הנוכחי",
                "The current song",
                "الأغنية الحالية");
        phrase("השיר הנוכחי",
                "The current song",
                "الأغنية الحالية");
        put("השירים בתור — הקשה קופצת לשיר",
                "Songs in the queue — tap jumps to a song",
                "أغانٍ في القائمة — النقر يقفز إلى أغنية");
        phrase("השירים בתור — הקשה קופצת לשיר",
                "Songs in the queue — tap jumps to a song",
                "أغانٍ في القائمة — النقر يقفز إلى أغنية");
        put("השירים בתור — עוד אין שירים",
                "Songs in the queue — no songs yet",
                "أغانٍ في القائمة — لا أغانٍ بعد");
        phrase("השירים בתור — עוד אין שירים",
                "Songs in the queue — no songs yet",
                "أغانٍ في القائمة — لا أغانٍ بعد");
        put("ערבוב ההמשך — בלי לגעת בנוכחי",
                "Shuffle what is next — without touching the current song",
                "خلط ما يلي — دون لمس الحالية");
        phrase("ערבוב ההמשך — בלי לגעת בנוכחי",
                "Shuffle what is next — without touching the current song",
                "خلط ما يلي — دون لمس الحالية");
        put("היפוך ההמשך — בלי לגעת בנוכחי",
                "Reverse what is next — without touching the current song",
                "عكس ما يلي — دون لمس الحالية");
        phrase("היפוך ההמשך — בלי לגעת בנוכחי",
                "Reverse what is next — without touching the current song",
                "عكس ما يلي — دون لمس الحالية");
        put("סדר ההמשך — קצרים קודם",
                "Order what is next — shortest first",
                "ترتيب ما يلي — الأقصر أولًا");
        phrase("סדר ההמשך — קצרים קודם",
                "Order what is next — shortest first",
                "ترتيب ما يلي — الأقصر أولًا");
        put("כפילויות בהמשך — ניקוי בלי לגעת בנוכחי",
                "Duplicates ahead — cleanup without touching the current song",
                "التكرارات في التالي — تنظيف دون لمس الحالية");
        phrase("כפילויות בהמשך — ניקוי בלי לגעת בנוכחי",
                "Duplicates ahead — cleanup without touching the current song",
                "التكرارات في التالي — تنظيف دون لمس الحالية");
        put("שירים שכבר התנגנו — ניקוי בלי לגעת בנוכחי",
                "Already-played songs — cleanup without touching the current song",
                "الأغاني التي تم تشغيلها — تنظيف دون لمس الحالية");
        phrase("שירים שכבר התנגנו — ניקוי בלי לגעת בנוכחי",
                "Already-played songs — cleanup without touching the current song",
                "الأغاني التي تم تشغيلها — تنظيف دون لمس الحالية");
        put("ערבוב חכם — כל התור לפי טעם",
                "Smart shuffle — whole queue by taste",
                "خلط ذكي — القائمة كلها حسب الذوق");
        phrase("ערבוב חכם — כל התור לפי טעם",
                "Smart shuffle — whole queue by taste",
                "خلط ذكي — القائمة كلها حسب الذوق");
        put("שמירת התור — רשימה חדשה",
                "Save the queue — a new playlist",
                "حفظ القائمة — قائمة جديدة");
        phrase("שמירת התור — רשימה חדשה",
                "Save the queue — a new playlist",
                "حفظ القائمة — قائمة جديدة");
        put("ניקוי התור — כל השירים",
                "Clear the queue — all songs",
                "مسح القائمة — كل الأغاني");
        phrase("ניקוי התור — כל השירים",
                "Clear the queue — all songs",
                "مسح القائمة — كل الأغاني");
        put("התור המלא — חיפוש והזזה בספרייה",
                "Full queue — search and move in the library",
                "القائمة الكاملة — بحث ونقل في المكتبة");
        phrase("התור המלא — חיפוש והזזה בספרייה",
                "Full queue — search and move in the library",
                "القائمة الكاملة — بحث ونقل في المكتبة");
        put("☰ פתח תור מלא בספרייה",
                "☰ Open full queue in the library",
                "☰ افتح القائمة الكاملة في المكتبة");
        phrase("☰ פתח תור מלא בספרייה",
                "☰ Open full queue in the library",
                "☰ افتح القائمة الكاملة في المكتبة");
        put("☰ תור ניגון",
                "☰ Play queue",
                "☰ قائمة التشغيل");
        phrase("☰ תור ניגון",
                "☰ Play queue",
                "☰ قائمة التشغيل");
        put("התור עכשיו",
                "The queue now",
                "القائمة الآن");
        phrase("התור עכשיו",
                "The queue now",
                "القائمة الآن");
        put("דרכי התור",
                "Queue ways",
                "طرق القائمة");
        phrase("דרכי התור",
                "Queue ways",
                "طرق القائمة");
        put("ביטול — הפעולה האחרונה בתור",
                "Undo — the last queue action",
                "تراجع — آخر إجراء في القائمة");
        phrase("ביטול — הפעולה האחרונה בתור",
                "Undo — the last queue action",
                "تراجع — آخر إجراء في القائمة");
        put("התור יחזור למצב שלפני הפעולה האחרונה",
                "The queue will return to before the last action",
                "ستعود القائمة إلى ما قبل الإجراء الأخير");
        phrase("התור יחזור למצב שלפני הפעולה האחרונה",
                "The queue will return to before the last action",
                "ستعود القائمة إلى ما قبل الإجراء الأخير");
        put("אין פעולה לבטל",
                "There is no action to undo",
                "لا إجراء للتراجع عنه");
        phrase("אין פעולה לבטל",
                "There is no action to undo",
                "لا إجراء للتراجع عنه");
        put("הפעולה בוטלה",
                "The action was undone",
                "تم التراجع عن الإجراء");
        phrase("הפעולה בוטלה",
                "The action was undone",
                "تم التراجع عن الإجراء");
        put("במצב אורח רשימות לא נשמרות",
                "In guest mode playlists are not saved",
                "في وضع الضيف لا تُحفظ القوائم");
        phrase("במצב אורח רשימות לא נשמרות",
                "In guest mode playlists are not saved",
                "في وضع الضيف لا تُحفظ القوائم");
        put("שיר אחד בהמשך, אין מה לערבב",
                "One song after this, nothing to shuffle",
                "أغنية واحدة بعد هذا، لا شيء لخلطه");
        phrase("שיר אחד בהמשך, אין מה לערבב",
                "One song after this, nothing to shuffle",
                "أغنية واحدة بعد هذا، لا شيء لخلطه");
        put("שיר אחד בהמשך, אין מה להפוך",
                "One song after this, nothing to reverse",
                "أغنية واحدة بعد هذا، لا شيء لعكسه");
        phrase("שיר אחד בהמשך, אין מה להפוך",
                "One song after this, nothing to reverse",
                "أغنية واحدة بعد هذا، لا شيء لعكسه");
        put("שיר אחד בהמשך, אין מה לסדר",
                "One song after this, nothing to order",
                "أغنية واحدة بعد هذا، لا شيء لترتيبه");
        phrase("שיר אחד בהמשך, אין מה לסדר",
                "One song after this, nothing to order",
                "أغنية واحدة بعد هذا، لا شيء لترتيبه");
        put("ההמשך כבר מהקצר לארוך",
                "What is next is already shortest first",
                "ما يلي مرتب من الأقصر إلى الأطول بالفعل");
        phrase("ההמשך כבר מהקצר לארוך",
                "What is next is already shortest first",
                "ما يلي مرتب من الأقصر إلى الأطول بالفعل");
        put("אין כפילויות בהמשך",
                "There are no duplicates ahead",
                "لا تكرارات في التالي");
        phrase("אין כפילויות בהמשך",
                "There are no duplicates ahead",
                "لا تكرارات في التالي");
        put("אין בתור שירים שאפשר לשמור ברשימה",
                "There are no queue songs that can be saved in a playlist",
                "لا أغانٍ في القائمة يمكن حفظها في قائمة تشغيل");
        phrase("אין בתור שירים שאפשר לשמור ברשימה",
                "There are no queue songs that can be saved in a playlist",
                "لا أغانٍ في القائمة يمكن حفظها في قائمة تشغيل");
        put("התור ריק",
                "The queue is empty",
                "القائمة فارغة");
        phrase("התור ריק",
                "The queue is empty",
                "القائمة فارغة");
        put("התור עורבב חכם, השיר הנוכחי ממשיך להתנגן",
                "The queue was smart-shuffled, the current song keeps playing",
                "خُلطت القائمة بذكاء، والأغنية الحالية تستمر");
        phrase("התור עורבב חכם, השיר הנוכחי ממשיך להתנגן",
                "The queue was smart-shuffled, the current song keeps playing",
                "خُلطت القائمة بذكاء، والأغنية الحالية تستمر");
        put("נוקו כפילויות מההמשך",
                "Duplicates ahead were removed",
                "أُزيلت التكرارات من التالي");
        phrase("נוקו כפילויות מההמשך",
                "Duplicates ahead were removed",
                "أُزيلت التكرارات من التالي");
        put("נוקו שירים שכבר התנגנו",
                "Already-played songs were removed",
                "أُزيلت الأغاني التي تم تشغيلها");
        phrase("נוקו שירים שכבר התנגנו",
                "Already-played songs were removed",
                "أُزيلت الأغاني التي تم تشغيلها");
        put("התור נוקה",
                "The queue was cleared",
                "مُسحت القائمة");
        phrase("התור נוקה",
                "The queue was cleared",
                "مُسحت القائمة");
        put("מתוך",
                "of",
                "من");
        phrase("מתוך",
                "of",
                "من");
        put("הבא בתור",
                "Up next",
                "التالي");
        phrase("הבא בתור",
                "Up next",
                "التالي");
        put("סוף התור",
                "End of queue",
                "نهاية القائمة");
        phrase("סוף התור",
                "End of queue",
                "نهاية القائمة");
        phrase("הקשה תבקש אישור לפני ניקוי ",
                "Tapping will ask for confirmation before clearing ",
                "النقر سيطلب تأكيدًا قبل مسح ");
        phrase(" שירים יישמרו ברשימה חדשה, בלי כפילויות",
                " songs will be saved in a new playlist, without duplicates",
                " أغانٍ ستُحفظ في قائمة جديدة، دون تكرار");
        phrase(" כפילויות יוסרו מההמשך",
                " duplicates will be removed from what is next",
                " تكرارات ستُزال مما يلي");
        phrase(" שירים שכבר התנגנו יוסרו",
                " already-played songs will be removed",
                " أغانٍ تم تشغيلها ستُزال");
        phrase("נשארו ",
                "",
                "بقي ");
        phrase(" שירים בהמשך",
                " songs after this",
                " أغانٍ بعد هذا");
        phrase(" שירים כבר התנגנו",
                " songs already played",
                " أغانٍ تم تشغيلها");
        phrase(" שירים בתור",
                " songs in the queue",
                " أغانٍ في القائمة");
        phrase("השיר הנוכחי בתור — ",
                "The current song in the queue — ",
                "الأغنية الحالية في القائمة — ");
        phrase("השיר הנוכחי לא בתור — ",
                "The current song is not in the queue — ",
                "الأغنية الحالية ليست في القائمة — ");
        phrase("☰ תור: ",
                "☰ Queue: ",
                "☰ القائمة: ");
        phrase("☰ תור (",
                "☰ Queue (",
                "☰ القائمة (");
        phrase(") · לא בתור",
                ") · not in queue",
                ") · ليست في القائمة");
        phrase(" · הבא ",
                " · next ",
                " · التالي ");
        phrase("☰ תור: ריק",
                "☰ Queue: empty",
                "☰ القائمة: فارغة");
        phrase("⇄ ערבב את ההמשך (",
                "⇄ Shuffle what is next (",
                "⇄ اخلط ما يلي (");
        phrase("⇅ הפוך את ההמשך (",
                "⇅ Reverse what is next (",
                "⇅ اعكس ما يلي (");
        phrase("↕ קצרים קודם בהמשך (",
                "↕ Shortest first ahead (",
                "↕ الأقصر أولًا في التالي (");
        phrase("✂ נקה כפילויות בהמשך (",
                "✂ Remove duplicates ahead (",
                "✂ امسح التكرارات في التالي (");
        phrase("⌫ נקה שכבר התנגן (",
                "⌫ Clear already played (",
                "⌫ امسح ما تم تشغيله (");
        phrase("⇄ ערבוב חכם של כל התור (",
                "⇄ Smart shuffle the whole queue (",
                "⇄ خلط ذكي للقائمة كلها (");
        phrase("▤ שמור את התור כרשימה (",
                "▤ Save the queue as a playlist (",
                "▤ احفظ القائمة كقائمة تشغيل (");
        phrase("נקה תור (",
                "Clear queue (",
                "مسح القائمة (");
        phrase("☰ השירים בתור (",
                "☰ Songs in the queue (",
                "☰ أغانٍ في القائمة (");
        phrase("הסר מהתור: ",
                "Remove from queue: ",
                "إزالة من القائمة: ");
        phrase("הוסר מהתור: ",
                "Removed from queue: ",
                "أُزيلت من القائمة: ");
        phrase("התור נוקה (",
                "The queue was cleared (",
                "مُسحت القائمة (");
        phrase(" שירים)",
                " songs)",
                " أغانٍ)");
        phrase("בטל: ",
                "Undo: ",
                "تراجع: ");
        phrase(" · ערבוב",
                " · shuffle",
                " · خلط");
        phrase(" · סוף",
                " · end",
                " · النهاية");
        phrase(" מתוך ",
                " of ",
                " من ");
        put("קצרים קודם בהמשך",
                "Shortest first ahead",
                "الأقصر أولًا في التالي");
        phrase("קצרים קודם בהמשך",
                "Shortest first ahead",
                "الأقصر أولًا في التالي");
        put("ערבוב חכם של כל התור",
                "Smart shuffle the whole queue",
                "خلط ذكي للقائمة كلها");
        phrase("ערבוב חכם של כל התור",
                "Smart shuffle the whole queue",
                "خلط ذكي للقائمة كلها");
        put("שירים יוסרו מהתור. ",
                "songs will be removed from the queue. ",
                "أغانٍ ستُزال من القائمة. ");
        phrase("שירים יוסרו מהתור. ",
                "songs will be removed from the queue. ",
                "أغانٍ ستُزال من القائمة. ");
        put("לא בתור", "not in queue",
                "ليست في القائمة");
        phrase("לא בתור", "not in queue",
                "ليست في القائمة");
        phrase("הבא ", "next ", "التالي ");
        // UI59.7: מילון וחיפוש בשיר — כל חלק
        // מתורגם EN/AR, בלי עברית שנשארת
        put("שורה אחת במילים",
                "One line in the lyrics",
                "سطر واحد في الكلمات");
        phrase("שורה אחת במילים",
                "One line in the lyrics",
                "سطر واحد في الكلمات");
        phrase(" שורות במילים",
                " lines in the lyrics",
                " أسطر في الكلمات");
        phrase(" במילים",
                " in the lyrics",
                " في الكلمات");
        put("מילה מוכרת אחת ברשימת המילון",
                "One known word in the vocabulary list",
                "كلمة معروفة واحدة في قائمة المفردات");
        phrase("מילה מוכרת אחת ברשימת המילון",
                "One known word in the vocabulary list",
                "كلمة معروفة واحدة في قائمة المفردات");
        phrase(" מילים מוכרות ברשימת המילון",
                " known words in the vocabulary list",
                " كلمات معروفة في قائمة المفردات");
        put("מילה אחת לבדיקה",
                "One word to check",
                "كلمة واحدة للمراجعة");
        phrase("מילה אחת לבדיקה",
                "One word to check",
                "كلمة واحدة للمراجعة");
        phrase(" מילים לבדיקה",
                " words to check",
                " كلمات للمراجعة");
        put("אף מילה מהרשימה עוד לא שמורה אצלך",
                "No word from the list is saved by you yet",
                "لا كلمة من القائمة محفوظة لديك بعد");
        phrase("אף מילה מהרשימה עוד לא שמורה אצלך",
                "No word from the list is saved by you yet",
                "لا كلمة من القائمة محفوظة لديك بعد");
        put("מילה אחת מהרשימה כבר שמורה אצלך",
                "One word from the list is already saved by you",
                "كلمة واحدة من القائمة محفوظة لديك بالفعل");
        phrase("מילה אחת מהרשימה כבר שמורה אצלך",
                "One word from the list is already saved by you",
                "كلمة واحدة من القائمة محفوظة لديك بالفعل");
        phrase(" מילים מהרשימה כבר שמורות אצלך",
                " words from the list are already saved by you",
                " كلمات من القائمة محفوظة لديك بالفعل");
        put("עוד אין שורה נוכחית",
                "No current line yet",
                "لا سطر حالي بعد");
        phrase("עוד אין שורה נוכחית",
                "No current line yet",
                "لا سطر حالي بعد");
        put("עוד לא בשורה מהמילים",
                "Not on a lyrics line yet",
                "لست على سطر من الكلمات بعد");
        phrase("עוד לא בשורה מהמילים",
                "Not on a lyrics line yet",
                "لست على سطر من الكلمات بعد");
        put("משך השיר ידוע, אפשר לקפוץ לפי חלק",
                "Song length is known, you can jump by part",
                "مدة الأغنية معروفة، يمكنك القفز حسب الجزء");
        phrase("משך השיר ידוע, אפשר לקפוץ לפי חלק",
                "Song length is known, you can jump by part",
                "مدة الأغنية معروفة، يمكنك القفز حسب الجزء");
        put("אפשר לקפוץ לפי חלק",
                "You can jump by part",
                "يمكنك القفز حسب الجزء");
        phrase("אפשר לקפוץ לפי חלק",
                "You can jump by part",
                "يمكنك القفز حسب الجزء");
        put("משך השיר לא ידוע",
                "Song length is unknown",
                "مدة الأغنية غير معروفة");
        phrase("משך השיר לא ידוע",
                "Song length is unknown",
                "مدة الأغنية غير معروفة");
        put("באורח שמירת מילה ותיקון לא נשמרים",
                "In guest mode saving a word and fixing are not saved",
                "في وضع الضيف لا يُحفظ حفظ كلمة ولا تصحيح");
        phrase("באורח שמירת מילה ותיקון לא נשמרים",
                "In guest mode saving a word and fixing are not saved",
                "في وضع الضيف لا يُحفظ حفظ كلمة ولا تصحيح");
        put("באורח קריאה וקפיצה עובדות, שמירת מילה ותיקון לא נשמרים",
                "In guest mode reading and jumping work, saving a word and fixing are not saved",
                "في وضع الضيف تعمل القراءة والقفز، ولا يُحفظ حفظ كلمة ولا تصحيح");
        phrase("באורח קריאה וקפיצה עובדות, שמירת מילה ותיקון לא נשמרים",
                "In guest mode reading and jumping work, saving a word and fixing are not saved",
                "في وضع الضيف تعمل القراءة والقفز، ولا يُحفظ حفظ كلمة ولا تصحيح");
        put("בתרגול הסתרת תעתיק השורה הנוכחית לא מוצגת כאן",
                "In hide-transliteration practice the current line is not shown here",
                "في تدريب إخفاء النقل الصوتي لا يُعرض السطر الحالي هنا");
        phrase("בתרגול הסתרת תעתיק השורה הנוכחית לא מוצגת כאן",
                "In hide-transliteration practice the current line is not shown here",
                "في تدريب إخفاء النقل الصوتي لا يُعرض السطر الحالي هنا");
        phrase("א מילון וחיפוש בשיר: ",
                "א Song vocabulary and search: ",
                "א مفردات الأغنية والبحث: ");
        put("א מילון וחיפוש: אין מילים",
                "א Vocabulary and search: no lyrics",
                "א المفردات والبحث: لا كلمات");
        phrase("א מילון וחיפוש: אין מילים",
                "א Vocabulary and search: no lyrics",
                "א المفردات والبحث: لا كلمات");
        phrase("א מילון וחיפוש: ",
                "א Vocabulary and search: ",
                "א المفردات والبحث: ");
        phrase(" · לבדיקה ",
                " · to check ",
                " · للمراجعة ");
        put("מילון השיר — מילים מוכרות מהשיר",
                "Song vocabulary — known words from the song",
                "مفردات الأغنية — كلمات معروفة من الأغنية");
        phrase("מילון השיר — מילים מוכרות מהשיר",
                "Song vocabulary — known words from the song",
                "مفردات الأغنية — كلمات معروفة من الأغنية");
        put("מילים לבדיקה — מילים שעוד לא במילון",
                "Words to check — words not in the dictionary yet",
                "كلمات للمراجعة — كلمات ليست في القاموس بعد");
        phrase("מילים לבדיקה — מילים שעוד לא במילון",
                "Words to check — words not in the dictionary yet",
                "كلمات للمراجعة — كلمات ليست في القاموس بعد");
        put("קפוץ לשורה — לפי מספר שורה",
                "Jump to line — by line number",
                "اقفز إلى سطر — برقم السطر");
        phrase("קפוץ לשורה — לפי מספר שורה",
                "Jump to line — by line number",
                "اقفز إلى سطر — برقم السطر");
        put("חפש במילים — מילה בתעתיק או בערבית",
                "Search in lyrics — a word in transliteration or Arabic",
                "ابحث في الكلمات — كلمة بالنقل الصوتي أو العربية");
        phrase("חפש במילים — מילה בתעתיק או בערבית",
                "Search in lyrics — a word in transliteration or Arabic",
                "ابحث في الكلمات — كلمة بالنقل الصوتي أو العربية");
        put("קפוץ לחלק מהשיר — רבע, אמצע או שלושה רבעים",
                "Jump to part of the song — quarter, middle or three quarters",
                "اقفز إلى جزء من الأغنية — الربع أو المنتصف أو ثلاثة أرباع");
        phrase("קפוץ לחלק מהשיר — רבע, אמצע או שלושה רבעים",
                "Jump to part of the song — quarter, middle or three quarters",
                "اقفز إلى جزء من الأغنية — الربع أو المنتصف أو ثلاثة أرباع");
        phrase("א מילון השיר (",
                "א Song vocabulary (",
                "א مفردات الأغنية (");
        phrase("✎ מילים לבדיקה (",
                "✎ Words to check (",
                "✎ كلمات للمراجعة (");
        phrase("קפוץ לשורה (1–",
                "Jump to line (1–",
                "اقفز إلى سطر (1–");
        phrase("חפש במילים (",
                "Search in lyrics (",
                "ابحث في الكلمات (");
        put("ייפתחו עד 15 מילים מוכרות מהשיר",
                "Up to 15 known words from the song will open",
                "ستُفتح حتى 15 كلمة معروفة من الأغنية");
        phrase("ייפתחו עד 15 מילים מוכרות מהשיר",
                "Up to 15 known words from the song will open",
                "ستُفتح حتى 15 كلمة معروفة من الأغنية");
        put("הקשה על מילה שומרת אותה למילים שלי",
                "Tapping a word saves it to my words",
                "النقر على كلمة يحفظها في كلماتي");
        phrase("הקשה על מילה שומרת אותה למילים שלי",
                "Tapping a word saves it to my words",
                "النقر على كلمة يحفظها في كلماتي");
        put("באורח אפשר לקרוא, שמירת מילה לא נשמרת",
                "In guest mode you can read, saving a word is not saved",
                "في وضع الضيف يمكنك القراءة، وحفظ كلمة لا يُحفظ");
        phrase("באורח אפשר לקרוא, שמירת מילה לא נשמרת",
                "In guest mode you can read, saving a word is not saved",
                "في وضع الضيف يمكنك القراءة، وحفظ كلمة لا يُحفظ");
        put("מילה שכבר שמורה מסומנת",
                "A word already saved is marked",
                "الكلمة المحفوظة بالفعل مُعلّمة");
        phrase("מילה שכבר שמורה מסומנת",
                "A word already saved is marked",
                "الكلمة المحفوظة بالفعل مُعلّمة");
        put("הדיאלוג נשאר מתחת לרשימה",
                "The dialog stays under the list",
                "يبقى الحوار تحت القائمة");
        phrase("הדיאלוג נשאר מתחת לרשימה",
                "The dialog stays under the list",
                "يبقى الحوار تحت القائمة");
        put("ייפתחו עד 15 מילים שעוד לא במילון",
                "Up to 15 words not in the dictionary yet will open",
                "ستُفتح حتى 15 كلمة ليست في القاموس بعد");
        phrase("ייפתחו עד 15 מילים שעוד לא במילון",
                "Up to 15 words not in the dictionary yet will open",
                "ستُفتح حتى 15 كلمة ليست في القاموس بعد");
        put("הקשה על מילה פותחת תיקון תעתיק אישי",
                "Tapping a word opens a personal transliteration fix",
                "النقر على كلمة يفتح تصحيح نقل صوتي شخصي");
        phrase("הקשה על מילה פותחת תיקון תעתיק אישי",
                "Tapping a word opens a personal transliteration fix",
                "النقر على كلمة يفتح تصحيح نقل صوتي شخصي");
        put("באורח אפשר לקרוא, תיקון לא נשמר",
                "In guest mode you can read, a fix is not saved",
                "في وضع الضيف يمكنك القراءة، والتصحيح لا يُحفظ");
        phrase("באורח אפשר לקרוא, תיקון לא נשמר",
                "In guest mode you can read, a fix is not saved",
                "في وضع الضيف يمكنك القراءة، والتصحيح لا يُحفظ");
        phrase("ייפתח שדה מספר שורה מ־1 עד ",
                "A line-number field from 1 to ",
                "سيُفتح حقل رقم سطر من 1 إلى ");
        phrase("עכשיו שורה ",
                "Now line ",
                "الآن سطر ");
        put("הקפיצה סוגרת את הדיאלוג והתפריט",
                "The jump closes the dialog and the menu",
                "القفز يغلق الحوار والقائمة");
        phrase("הקפיצה סוגרת את הדיאלוג והתפריט",
                "The jump closes the dialog and the menu",
                "القفز يغلق الحوار والقائمة");
        put("ייפתח שדה חיפוש מילה בעברית, בתעתיק או בערבית",
                "A word search field in Hebrew, transliteration or Arabic will open",
                "سيُفتح حقل بحث كلمة بالعبرية أو النقل الصوتي أو العربية");
        phrase("ייפתח שדה חיפוש מילה בעברית, בתעתיק או בערבית",
                "A word search field in Hebrew, transliteration or Arabic will open",
                "سيُفتح حقل بحث كلمة بالعبرية أو النقل الصوتي أو العربية");
        put("תוצאות עד 15 שורות",
                "Results up to 15 lines",
                "نتائج حتى 15 سطرًا");
        phrase("תוצאות עד 15 שורות",
                "Results up to 15 lines",
                "نتائج حتى 15 سطرًا");
        put("הקשה על תוצאה קופצת אליה וסוגרת את הדיאלוג והתפריט",
                "Tapping a result jumps to it and closes the dialog and the menu",
                "النقر على نتيجة يقفز إليها ويغلق الحوار والقائمة");
        phrase("הקשה על תוצאה קופצת אליה וסוגרת את הדיאלוג והתפריט",
                "Tapping a result jumps to it and closes the dialog and the menu",
                "النقر على نتيجة يقفز إليها ويغلق الحوار والقائمة");
        put("בחירת רבע, אמצע או שלושה רבעים קופצת מיד לזמן שעל הכפתור",
                "Choosing quarter, middle or three quarters jumps at once to the time on the button",
                "اختيار الربع أو المنتصف أو ثلاثة أرباع يقفز فورًا إلى الوقت على الزر");
        phrase("בחירת רבע, אמצע או שלושה רבעים קופצת מיד לזמן שעל הכפתור",
                "Choosing quarter, middle or three quarters jumps at once to the time on the button",
                "اختيار الربع أو المنتصف أو ثلاثة أرباع يقفز فورًا إلى الوقت على الزر");
        put("א מילון וחיפוש בשיר",
                "א Song vocabulary and search",
                "א مفردات الأغنية والبحث");
        phrase("א מילון וחיפוש בשיר",
                "א Song vocabulary and search",
                "א مفردات الأغنية والبحث");
        put("דרכי המילון והחיפוש",
                "Vocabulary and search ways",
                "طرق المفردات والبحث");
        phrase("דרכי המילון והחיפוש",
                "Vocabulary and search ways",
                "طرق المفردات والبحث");
        // UI60.2: סנכרון וכיול — כל חלק EN/AR
        put("◷ סנכרון וכיול: היסט ",
                "◷ Sync and calibration: offset ",
                "◷ المزامنة والمعايرة: إزاحة ");
        phrase("◷ סנכרון וכיול: היסט ",
                "◷ Sync and calibration: offset ",
                "◷ المزامنة والمعايرة: إزاحة ");
        put("◷ סנכרון וכיול: ",
                "◷ Sync and calibration: ",
                "◷ المزامنة والمعايرة: ");
        phrase("◷ סנכרון וכיול: ",
                "◷ Sync and calibration: ",
                "◷ المزامنة والمعايرة: ");
        put("◷ סנכרון וכיול",
                "◷ Sync and calibration",
                "◷ المزامنة والمعايرة");
        phrase("◷ סנכרון וכיול",
                "◷ Sync and calibration",
                "◷ المزامنة والمعايرة");
        put("סנכרון וכיול",
                "Sync and calibration",
                "المزامنة والمعايرة");
        phrase("סנכרון וכיול",
                "Sync and calibration",
                "المزامنة والمعايرة");
        put("דרכי הסנכרון והכיול",
                "Sync and calibration ways",
                "طرق المزامنة والمعايرة");
        phrase("דרכי הסנכרון והכיול",
                "Sync and calibration ways",
                "طرق المزامنة والمعايرة");
        put("כיול זמין",
                "Calibration available",
                "المعايرة متاحة");
        phrase("כיול זמין",
                "Calibration available",
                "المعايرة متاحة");
        put("כיול לא זמין",
                "Calibration unavailable",
                "المعايرة غير متاحة");
        phrase("כיול לא זמין",
                "Calibration unavailable",
                "المعايرة غير متاحة");
        put("כיול לא זמין: ",
                "Calibration unavailable: ",
                "المعايرة غير متاحة: ");
        phrase("כיול לא זמין: ",
                "Calibration unavailable: ",
                "المعايرة غير متاحة: ");
        put("לשורות אין תזמון",
                "The lines have no timing",
                "الأسطر بلا توقيت");
        phrase("לשורות אין תזמון",
                "The lines have no timing",
                "الأسطر بلا توقيت");
        put("לשורה הנוכחית אין תזמון",
                "The current line has no timing",
                "السطر الحالي بلا توقيت");
        phrase("לשורה הנוכחית אין תזמון",
                "The current line has no timing",
                "السطر الحالي بلا توقيت");
        put("כיתוב מוקדם יותר — צעדי היסט אחורה",
                "Earlier captions — offset steps back",
                "نص أبكر — خطوات إزاحة إلى الوراء");
        phrase("כיתוב מוקדם יותר — צעדי היסט אחורה",
                "Earlier captions — offset steps back",
                "نص أبكر — خطوات إزاحة إلى الوراء");
        put("כיתוב מאוחר יותר — צעדי היסט קדימה",
                "Later captions — offset steps forward",
                "نص لاحقًا — خطوات إزاحة إلى الأمام");
        phrase("כיתוב מאוחר יותר — צעדי היסט קדימה",
                "Later captions — offset steps forward",
                "نص لاحقًا — خطوات إزاحة إلى الأمام");
        put("איפוס סנכרון — חזרה לזמן המקורי",
                "Reset sync — back to the original time",
                "إعادة ضبط المزامنة — عودة إلى الوقت الأصلي");
        phrase("איפוס סנכרון — חזרה לזמן המקורי",
                "Reset sync — back to the original time",
                "إعادة ضبط المزامنة — عودة إلى الوقت الأصلي");
        put("כיול לשורה הנוכחית — ",
                "Calibrate to the current line — ",
                "المعايرة على السطر الحالي — ");
        phrase("כיול לשורה הנוכחית — ",
                "Calibrate to the current line — ",
                "المعايرة على السطر الحالي — ");
        put("כיול לפי בחירת שורה — השורה שמתנגנת עכשיו",
                "Calibrate by choosing a line — the line playing now",
                "المعايرة باختيار سطر — السطر الذي يُعزف الآن");
        phrase("כיול לפי בחירת שורה — השורה שמתנגנת עכשיו",
                "Calibrate by choosing a line — the line playing now",
                "المعايرة باختيار سطر — السطر الذي يُعزف الآن");
        put("חיפוש מילים שוב — סנכרון יופיע כשיהיו מילים",
                "Search lyrics again — sync will appear once there are lyrics",
                "البحث عن الكلمات مجددًا — ستظهر المزامنة عندما توجد كلمات");
        phrase("חיפוש מילים שוב — סנכרון יופיע כשיהיו מילים",
                "Search lyrics again — sync will appear once there are lyrics",
                "البحث عن الكلمات مجددًا — ستظهر المزامنة عندما توجد كلمات");
        put("הדבקת מילים — סנכרון יופיע כשיהיו מילים",
                "Paste lyrics — sync will appear once there are lyrics",
                "لصق الكلمات — ستظهر المزامنة عندما توجد كلمات");
        phrase("הדבקת מילים — סנכרון יופיע כשיהיו מילים",
                "Paste lyrics — sync will appear once there are lyrics",
                "لصق الكلمات — ستظهر المزامنة عندما توجد كلمات");
        put("◷ כייל לשורה ",
                "◷ Calibrate to line ",
                "◷ عايِر على السطر ");
        phrase("◷ כייל לשורה ",
                "◷ Calibrate to line ",
                "◷ عايِر على السطر ");
        put("◷ כייל לשורה הנוכחית",
                "◷ Calibrate to the current line",
                "◷ عايِر على السطر الحالي");
        phrase("◷ כייל לשורה הנוכחית",
                "◷ Calibrate to the current line",
                "◷ عايِر على السطر الحالي");
        put("◷ בחר שורה לכיול",
                "◷ Choose a line to calibrate",
                "◷ اختر سطرًا للمعايرة");
        phrase("◷ בחר שורה לכיול",
                "◷ Choose a line to calibrate",
                "◷ اختر سطرًا للمعايرة");
        put("חצי שניה מוקדם יותר: יהיה ",
                "Half a second earlier: will be ",
                "نصف ثانية أبكر: سيصبح ");
        phrase("חצי שניה מוקדם יותר: יהיה ",
                "Half a second earlier: will be ",
                "نصف ثانية أبكر: سيصبح ");
        put("שניה מוקדם יותר: יהיה ",
                "A second earlier: will be ",
                "ثانية أبكر: سيصبح ");
        phrase("שניה מוקדם יותר: יהיה ",
                "A second earlier: will be ",
                "ثانية أبكر: سيصبح ");
        put("חצי שניה מאוחר יותר: יהיה ",
                "Half a second later: will be ",
                "نصف ثانية لاحقًا: سيصبح ");
        phrase("חצי שניה מאוחר יותר: יהיה ",
                "Half a second later: will be ",
                "نصف ثانية لاحقًا: سيصبح ");
        put("שניה מאוחר יותר: יהיה ",
                "A second later: will be ",
                "ثانية لاحقًا: سيصبح ");
        phrase("שניה מאוחר יותר: יהיה ",
                "A second later: will be ",
                "ثانية لاحقًا: سيصبح ");
        put("נשמר לשיר הזה",
                "Saved for this song",
                "يُحفظ لهذه الأغنية");
        phrase("נשמר לשיר הזה",
                "Saved for this song",
                "يُحفظ لهذه الأغنية");
        put("ההיסט יהיה ללא היסט",
                "The offset will be no offset",
                "ستصبح الإزاحة بلا إزاحة");
        phrase("ההיסט יהיה ללא היסט",
                "The offset will be no offset",
                "ستصبح الإزاحة بلا إزاحة");
        put("ההיסט יהיה ",
                "The offset will be ",
                "ستصبح الإزاحة ");
        phrase("ההיסט יהיה ",
                "The offset will be ",
                "ستصبح الإزاحة ");
        put("הכיתוב יחזור לזמן המקורי",
                "Captions will return to the original time",
                "سيعود النص إلى الوقت الأصلي");
        phrase("הכיתוב יחזור לזמן המקורי",
                "Captions will return to the original time",
                "سيعود النص إلى الوقت الأصلي");
        put("שורת היעד היא ",
                "The target line is ",
                "السطر الهدف هو ");
        phrase("שורת היעד היא ",
                "The target line is ",
                "السطر الهدف هو ");
        put("ההקשה אומרת שהשורה הזאת מתחילה עכשיו",
                "Tapping says this line starts now",
                "النقر يعني أن هذا السطر يبدأ الآن");
        phrase("ההקשה אומרת שהשורה הזאת מתחילה עכשיו",
                "Tapping says this line starts now",
                "النقر يعني أن هذا السطر يبدأ الآن");
        put("ייפתח רשימת שורות קרובות לשורה הנוכחית",
                "A list of lines near the current line will open",
                "ستُفتح قائمة أسطر قريبة من السطر الحالي");
        phrase("ייפתח רשימת שורות קרובות לשורה הנוכחית",
                "A list of lines near the current line will open",
                "ستُفتح قائمة أسطر قريبة من السطر الحالي");
        put("בחר את השורה שמתנגנת עכשיו",
                "Choose the line playing now",
                "اختر السطر الذي يُعزف الآن");
        phrase("בחר את השורה שמתנגנת עכשיו",
                "Choose the line playing now",
                "اختر السطر الذي يُعزف الآن");
        put("ההיסט יישמר לשיר הזה",
                "The offset will be saved for this song",
                "ستُحفظ الإزاحة لهذه الأغنية");
        phrase("ההיסט יישמר לשיר הזה",
                "The offset will be saved for this song",
                "ستُحفظ الإزاحة لهذه الأغنية");
        put("ביטול חוזר לכאן",
                "Cancel returns here",
                "الإلغاء يعود إلى هنا");
        phrase("ביטול חוזר לכאן",
                "Cancel returns here",
                "الإلغاء يعود إلى هنا");
        put("החיפוש יתחיל מיד",
                "The search will start at once",
                "سيبدأ البحث فورًا");
        phrase("החיפוש יתחיל מיד",
                "The search will start at once",
                "سيبدأ البحث فورًا");
        put("הדיאלוג ייסגר והתפריט נשאר מתחת",
                "The dialog will close and the menu stays below",
                "سيُغلق الحوار وتبقى القائمة أسفل");
        phrase("הדיאלוג ייסגר והתפריט נשאר מתחת",
                "The dialog will close and the menu stays below",
                "سيُغلق الحوار وتبقى القائمة أسفل");
        put("סנכרון יופיע כשיהיו מילים",
                "Sync will appear once there are lyrics",
                "ستظهر المزامنة عندما توجد كلمات");
        phrase("סנכרון יופיע כשיהיו מילים",
                "Sync will appear once there are lyrics",
                "ستظهر المزامنة عندما توجد كلمات");
        put("ייפתח שדה הדבקת מילים",
                "A paste-lyrics field will open",
                "سيُفتح حقل لصق الكلمات");
        phrase("ייפתח שדה הדבקת מילים",
                "A paste-lyrics field will open",
                "سيُفتح حقل لصق الكلمات");
        put("השיר התחלף, פתח את הסנכרון שוב",
                "The song changed, open sync again",
                "تغيّرت الأغنية، افتح المزامنة مجددًا");
        phrase("השיר התחלף, פתח את הסנכרון שוב",
                "The song changed, open sync again",
                "تغيّرت الأغنية، افتح المزامنة مجددًا");
        phrase("במצב אורח סנכרון לא נשמר",
                "In guest mode sync is not saved",
                "في وضع الضيف لا تُحفظ المزامنة");
        phrase("הסנכרון כבר מאופס",
                "Sync is already reset",
                "المزامنة مضبوطة أصلًا");
        phrase("ההיסט כבר במקסימום 30 שנ׳",
                "Offset is already at the 30s maximum",
                "الإزاحة عند الحد الأقصى 30 ث أصلًا");
        phrase("ההיסט כבר במינימום −30 שנ׳",
                "Offset is already at the −30s minimum",
                "الإزاحة عند الحد الأدنى −30 ث أصلًا");
        phrase("הכיתוב מאוחר יותר",
                "Captions later",
                "النص لاحقًا");
        phrase("הכיתוב מוקדם יותר",
                "Captions earlier",
                "النص أبكر");
        phrase("הכיתוב בזמן המקורי",
                "Captions at the original time",
                "النص في وقته الأصلي");
        phrase("↺ אפס סנכרון",
                "↺ Reset sync",
                "↺ إعادة ضبط المزامنة");
        phrase("↻ חפש מילים שוב",
                "↻ Search lyrics again",
                "↻ ابحث عن الكلمات مجددًا");
        phrase("✎ הדבק מילים",
                "✎ Paste lyrics",
                "✎ الصق الكلمات");
        // שברי ביטויים אחרי המרות קודמות בתוך
        // מחרוזת שלמה (תיאור אריח/כפתור)
        phrase("לבדיקה ",
                "to check ",
                "للمراجعة ");
        phrase("מילים מהרשימה כבר",
                "words from the list are already",
                "كلمات من القائمة بالفعل");
        phrase("אצלך",
                "by you",
                "لديك");
        phrase("חפש ",
                "Search ",
                "ابحث ");
        phrase("באורח שמירת",
                "In guest mode saving",
                "في وضع الضيف حفظ");
        phrase("ותיקון לא נשמרים",
                "and fixing are not saved",
                "والتصحيح لا يُحفظ");
        // 53.9: ביטויים קצרים אחרונים, אחרי הספציפיים
        phrase("שורה ", "Line ", "سطر ");
        phrase("רשימה ", "Playlist ", "قائمة ");
        phrase("ועוד ", "And ", "و");
        phrase(" חזור", " Back", " رجوع");
        // UI60.3: מידע על השיר — כל חלק EN/AR
        put("שורות שמורות באפליקציה",
                "Lines saved in the app",
                "أسطر محفوظة في التطبيق");
        phrase("שורות שמורות באפליקציה",
                "Lines saved in the app",
                "أسطر محفوظة في التطبيق");
        phrase("משך לא ידוע",
                "Duration unknown",
                "المدة غير معروفة");
        put("ⓘ מידע על השיר: ",
                "ⓘ Song info: ",
                "ⓘ معلومات الأغنية: ");
        phrase("ⓘ מידע על השיר: ",
                "ⓘ Song info: ",
                "ⓘ معلومات الأغنية: ");
        put("ⓘ מידע על השיר",
                "ⓘ Song info",
                "ⓘ معلومات الأغنية");
        phrase("ⓘ מידע על השיר",
                "ⓘ Song info",
                "ⓘ معلومات الأغنية");
        put("ⓘ מידע: ",
                "ⓘ Info: ",
                "ⓘ معلومات: ");
        phrase("ⓘ מידע: ",
                "ⓘ Info: ",
                "ⓘ معلومات: ");
        put("ⓘ מידע",
                "ⓘ Info",
                "ⓘ معلومات");
        phrase("ⓘ מידע",
                "ⓘ Info",
                "ⓘ معلومات");
        put("שם השיר והזמר",
                "Song title and singer",
                "اسم الأغنية والمطرب");
        phrase("שם השיר והזמר",
                "Song title and singer",
                "اسم الأغنية والمطرب");
        put("פרטי השיר",
                "Song details",
                "تفاصيل الأغنية");
        phrase("פרטי השיר",
                "Song details",
                "تفاصيل الأغنية");
        put("דרכים מהמידע",
                "Ways from the info",
                "طرق من المعلومات");
        phrase("דרכים מהמידע",
                "Ways from the info",
                "طرق من المعلومات");
        put("עוד אין שורות",
                "No lines yet",
                "لا أسطر بعد");
        phrase("עוד אין שורות",
                "No lines yet",
                "لا أسطر بعد");
        put("מקום בתור ",
                "Place in queue ",
                "المكان في القائمة ");
        phrase("מקום בתור ",
                "Place in queue ",
                "المكان في القائمة ");
        put("השיר לא בתור הנוכחי",
                "This song is not in the current queue",
                "هذه الأغنية ليست في القائمة الحالية");
        phrase("השיר לא בתור הנוכחי",
                "This song is not in the current queue",
                "هذه الأغنية ليست في القائمة الحالية");
        put("השיר הזה לא מתנגן עכשיו",
                "This song is not playing now",
                "هذه الأغنية لا تُعزف الآن");
        phrase("השיר הזה לא מתנגן עכשיו",
                "This song is not playing now",
                "هذه الأغنية لا تُعزف الآن");
        put("במצב אורח קריאה עובדת",
                "In guest mode reading works",
                "في وضع الضيف القراءة تعمل");
        phrase("במצב אורח קריאה עובדת",
                "In guest mode reading works",
                "في وضع الضيف القراءة تعمل");
        put("עוד מאותו זמר — חיפוש שם הזמר בבית",
                "More from this singer — search the singer name at home",
                "المزيد من هذا المطرب — بحث اسم المطرب في الرئيسية");
        phrase("עוד מאותו זמר — חיפוש שם הזמר בבית",
                "More from this singer — search the singer name at home",
                "المزيد من هذا المطرب — بحث اسم المطرب في الرئيسية");
        put("עוד מאותו זמר",
                "More from this singer",
                "المزيد من هذا المطرب");
        phrase("עוד מאותו זמר",
                "More from this singer",
                "المزيد من هذا المطرب");
        put("לשורה הנוכחית — ",
                "To the current line — ",
                "إلى السطر الحالي — ");
        phrase("לשורה הנוכחית — ",
                "To the current line — ",
                "إلى السطر الحالي — ");
        put("עוד אין שורה נוכחית",
                "No current line yet",
                "لا سطر حالي بعد");
        phrase("עוד אין שורה נוכחית",
                "No current line yet",
                "لا سطر حالي بعد");
        put("↪ לשורה הנוכחית",
                "↪ To the current line",
                "↪ إلى السطر الحالي");
        phrase("↪ לשורה הנוכחית",
                "↪ To the current line",
                "↪ إلى السطر الحالي");
        put("↪ לשורה ",
                "↪ To line ",
                "↪ إلى السطر ");
        phrase("↪ לשורה ",
                "↪ To line ",
                "↪ إلى السطر ");
        put("לא ידוע שם הזמר",
                "The singer name is not known",
                "اسم المطرب غير معروف");
        phrase("לא ידוע שם הזמר",
                "The singer name is not known",
                "اسم المطرب غير معروف");
        put("במצב מיקוד או נהיגה השורות לא מוצגות",
                "In focus or driving mode the lines are not shown",
                "في وضع التركيز أو القيادة لا تُعرض الأسطر");
        phrase("במצב מיקוד או נהיגה השורות לא מוצגות",
                "In focus or driving mode the lines are not shown",
                "في وضع التركيز أو القيادة لا تُعرض الأسطر");
        put("אפשר לבחור דרך אחרת",
                "You can choose another way",
                "يمكنك اختيار طريقة أخرى");
        phrase("אפשר לבחור דרך אחרת",
                "You can choose another way",
                "يمكنك اختيار طريقة أخرى");
        put("הדיאלוג והתפריט ייסגרו",
                "The dialog and the menu will close",
                "سيُغلق الحوار والقائمة");
        phrase("הדיאלוג והתפריט ייסגרו",
                "The dialog and the menu will close",
                "سيُغلق الحوار والقائمة");
        put("מעבר לבית וחיפוש שם הזמר",
                "Go home and search the singer name",
                "الانتقال إلى الرئيسية وبحث اسم المطرب");
        phrase("מעבר לבית וחיפוש שם הזמר",
                "Go home and search the singer name",
                "الانتقال إلى الرئيسية وبحث اسم المطرب");
        put("באורח החיפוש עובד",
                "In guest mode search works",
                "في وضع الضيف البحث يعمل");
        phrase("באורח החיפוש עובד",
                "In guest mode search works",
                "في وضع الضيف البحث يعمل");
        put("הניגון ממשיך כפי שהוא",
                "Playback continues as it is",
                "التشغيل يستمر كما هو");
        phrase("הניגון ממשיך כפי שהוא",
                "Playback continues as it is",
                "التشغيل يستمر كما هو");
        put("השיר נשאר מושהה",
                "The song stays paused",
                "تبقى الأغنية موقوفة");
        phrase("השיר נשאר מושהה",
                "The song stays paused",
                "تبقى الأغنية موقوفة");
        put("אין ניגון כרגע",
                "Nothing is playing right now",
                "لا تشغيل الآن");
        phrase("אין ניגון כרגע",
                "Nothing is playing right now",
                "لا تشغيل الآن");
        put("ייפתח הנגן והמסך יגלול לשורה ",
                "The player will open and the screen will scroll to line ",
                "سيُفتح المشغّل وستمرّر الشاشة إلى السطر ");
        phrase("ייפתח הנגן והמסך יגלול לשורה ",
                "The player will open and the screen will scroll to line ",
                "سيُفتح المشغّل وستمرّر الشاشة إلى السطر ");
        put("המסך יגלול לשורה ",
                "The screen will scroll to line ",
                "ستمرّر الشاشة إلى السطر ");
        phrase("המסך יגלול לשורה ",
                "The screen will scroll to line ",
                "ستمرّر الشاشة إلى السطر ");
        put("בתרגול הסתרה השורה נשארת ממוסכת",
                "In hide practice the line stays masked",
                "في تمرين الإخفاء يبقى السطر مخفيًا");
        phrase("בתרגול הסתרה השורה נשארת ממוסכת",
                "In hide practice the line stays masked",
                "في تمرين الإخفاء يبقى السطر مخفيًا");
        // UI60.4: תפריט שורת־שיר — כל חלק EN/AR
        put("אפשרויות שיר: ",
                "Song options: ",
                "خيارات الأغنية: ");
        phrase("אפשרויות שיר: ",
                "Song options: ",
                "خيارات الأغنية: ");
        put("אפשרויות שיר",
                "Song options",
                "خيارات الأغنية");
        phrase("אפשרויות שיר",
                "Song options",
                "خيارات الأغنية");
        put("דרכים מהשורה",
                "Ways from this row",
                "طرق من هذا السطر");
        phrase("דרכים מהשורה",
                "Ways from this row",
                "طرق من هذا السطر");
        put("דירוג ★",
                "Rating ★",
                "التقييم ★");
        phrase("דירוג ★",
                "Rating ★",
                "التقييم ★");
        put("מתנגן עכשיו",
                "Playing now",
                "تُعزف الآن");
        phrase("מתנגן עכשיו",
                "Playing now",
                "تُعزف الآن");
        put("השיר הנוכחי, מושהה",
                "The current song, paused",
                "الأغنية الحالية، موقوفة");
        phrase("השיר הנוכחי, מושהה",
                "The current song, paused",
                "الأغنية الحالية، موقوفة");
        put("כבר הבא בתור",
                "Already up next",
                "التالية أصلًا");
        phrase("כבר הבא בתור",
                "Already up next",
                "التالية أصلًا");
        put("קריאה, תור ושיתוף עובדים באורח",
                "Reading, queue and sharing work in guest mode",
                "القراءة والقائمة والمشاركة تعمل في وضع الضيف");
        phrase("קריאה, תור ושיתוף עובדים באורח",
                "Reading, queue and sharing work in guest mode",
                "القراءة والقائمة والمشاركة تعمل في وضع الضيف");
        put("⬇ משלים מילים לאופליין… — חכה להשלמה",
                "⬇ Completing lyrics for offline… — wait for it to finish",
                "⬇ إكمال الكلمات دون اتصال… — انتظر الإكمال");
        phrase("⬇ משלים מילים לאופליין… — חכה להשלמה",
                "⬇ Completing lyrics for offline… — wait for it to finish",
                "⬇ إكمال الكلمات دون اتصال… — انتظر الإكمال");
        put("⬇ שמור ✓",
                "⬇ Saved ✓",
                "⬇ محفوظة ✓");
        phrase("⬇ שמור ✓",
                "⬇ Saved ✓",
                "⬇ محفوظة ✓");
        put("ממתין להשלמת המילים — הקשה מסירה",
                "Waiting to complete the lyrics — tap removes",
                "بانتظار إكمال الكلمات — الضغط يزيل");
        phrase("ממתין להשלמת המילים — הקשה מסירה",
                "Waiting to complete the lyrics — tap removes",
                "بانتظار إكمال الكلمات — الضغط يزيل");
        put("הסר מהשמורים — הקשה מסירה",
                "Remove from saved — tap removes",
                "إزالة من المحفوظة — الضغط يزيل");
        phrase("הסר מהשמורים — הקשה מסירה",
                "Remove from saved — tap removes",
                "إزالة من المحفوظة — الضغط يزيل");
        put("⬇ הורדה ושמירה — מילים ותעתיק באפליקציה",
                "⬇ Download and save — lyrics and transliteration in the app",
                "⬇ تنزيل وحفظ — الكلمات والنقل الصوتي في التطبيق");
        phrase("⬇ הורדה ושמירה — מילים ותעתיק באפליקציה",
                "⬇ Download and save — lyrics and transliteration in the app",
                "⬇ تنزيل وحفظ — الكلمات والنقل الصوتي في التطبيق");
        put("♥ במועדפים ✓",
                "♥ In favorites ✓",
                "♥ في المفضلة ✓");
        phrase("♥ במועדפים ✓",
                "♥ In favorites ✓",
                "♥ في المفضلة ✓");
        put("הסר — הקשה מסירה",
                "Remove — tap removes",
                "إزالة — الضغط يزيل");
        phrase("הסר — הקשה מסירה",
                "Remove — tap removes",
                "إزالة — الضغط يزيل");
        put("♡ הוסף למועדפים — נשמר בספרייה שלך",
                "♡ Add to favorites — saved in your library",
                "♡ أضف إلى المفضلة — تُحفظ في مكتبتك");
        phrase("♡ הוסף למועדפים — נשמר בספרייה שלך",
                "♡ Add to favorites — saved in your library",
                "♡ أضف إلى المفضلة — تُحفظ في مكتبتك");
        put("★ דירוג: ",
                "★ Rating: ",
                "★ التقييم: ");
        phrase("★ דירוג: ",
                "★ Rating: ",
                "★ التقييم: ");
        put(" — הקשה פותחת כוכבים",
                " — tap opens the stars",
                " — الضغط يفتح النجوم");
        phrase(" — הקשה פותחת כוכבים",
                " — tap opens the stars",
                " — الضغط يفتح النجوم");
        put("⏭ נגן הבא — כבר מתנגן",
                "⏭ Play next — already playing",
                "⏭ شغّل التالي — تُعزف بالفعل");
        phrase("⏭ נגן הבא — כבר מתנגן",
                "⏭ Play next — already playing",
                "⏭ شغّل التالي — تُعزف بالفعل");
        put("⏭ נגן הבא — כבר הבא בתור",
                "⏭ Play next — already up next",
                "⏭ شغّل التالي — التالية في القائمة بالفعل");
        phrase("⏭ נגן הבא — כבר הבא בתור",
                "⏭ Play next — already up next",
                "⏭ شغّل التالي — التالية في القائمة بالفعل");
        put("⏭ נגן הבא — יעבור בתור למיד אחרי הנוכחי",
                "⏭ Play next — will move in the queue to right after the current song",
                "⏭ شغّل التالي — ستنتقل في القائمة إلى ما بعد الحالية مباشرة");
        phrase("⏭ נגן הבא — יעבור בתור למיד אחרי הנוכחי",
                "⏭ Play next — will move in the queue to right after the current song",
                "⏭ شغّل التالي — ستنتقل في القائمة إلى ما بعد الحالية مباشرة");
        put("⏭ נגן הבא — מיד אחרי השיר הנוכחי",
                "⏭ Play next — right after the current song",
                "⏭ شغّل التالي — بعد الأغنية الحالية مباشرة");
        phrase("⏭ נגן הבא — מיד אחרי השיר הנוכחי",
                "⏭ Play next — right after the current song",
                "⏭ شغّل التالي — بعد الأغنية الحالية مباشرة");
        put("＋ הוסף לתור — כבר בתור, מקום ",
                "＋ Add to queue — already in queue, place ",
                "＋ أضف إلى القائمة — موجودة في القائمة، المكان ");
        phrase("＋ הוסף לתור — כבר בתור, מקום ",
                "＋ Add to queue — already in queue, place ",
                "＋ أضف إلى القائمة — موجودة في القائمة، المكان ");
        put("＋ הוסף לתור — לסוף התור, מקום ",
                "＋ Add to queue — to the end of the queue, place ",
                "＋ أضف إلى القائمة — إلى نهاية القائمة، المكان ");
        phrase("＋ הוסף לתור — לסוף התור, מקום ",
                "＋ Add to queue — to the end of the queue, place ",
                "＋ أضف إلى القائمة — إلى نهاية القائمة، المكان ");
        put("▤ הוסף לרשימה — ",
                "▤ Add to playlist — ",
                "▤ أضف إلى قائمة تشغيل — ");
        phrase("▤ הוסף לרשימה — ",
                "▤ Add to playlist — ",
                "▤ أضف إلى قائمة تشغيل — ");
        put(" רשימות לבחירה",
                " playlists to choose from",
                " قوائم للاختيار");
        phrase(" רשימות לבחירה",
                " playlists to choose from",
                " قوائم للاختيار");
        put("▤ הוסף לרשימה — עוד אין רשימות, אפשר ליצור",
                "▤ Add to playlist — no playlists yet, you can create one",
                "▤ أضف إلى قائمة تشغيل — لا قوائم بعد، يمكنك إنشاء واحدة");
        phrase("▤ הוסף לרשימה — עוד אין רשימות, אפשר ליצור",
                "▤ Add to playlist — no playlists yet, you can create one",
                "▤ أضف إلى قائمة تشغيل — لا قوائم بعد، يمكنك إنشاء واحدة");
        put("↗ שתף שיר — שם השיר והקישור",
                "↗ Share song — the song title and the link",
                "↗ شارك الأغنية — اسم الأغنية والرابط");
        phrase("↗ שתף שיר — שם השיר והקישור",
                "↗ Share song — the song title and the link",
                "↗ شارك الأغنية — اسم الأغنية والرابط");
        put("ⓘ מידע על השיר — משך ",
                "ⓘ Song info — duration ",
                "ⓘ معلومات الأغنية — المدة ");
        phrase("ⓘ מידע על השיר — משך ",
                "ⓘ Song info — duration ",
                "ⓘ معلومات الأغنية — المدة ");
        put("ⓘ מידע על השיר — משך לא ידוע",
                "ⓘ Song info — duration unknown",
                "ⓘ معلومات الأغنية — المدة غير معروفة");
        phrase("ⓘ מידע על השיר — משך לא ידוע",
                "ⓘ Song info — duration unknown",
                "ⓘ معلومات الأغنية — المدة غير معروفة");
        put("⬇ הסר מהשמורים",
                "⬇ Remove from saved",
                "⬇ إزالة من المحفوظة");
        phrase("⬇ הסר מהשמורים",
                "⬇ Remove from saved",
                "⬇ إزالة من المحفوظة");
        put("♥ הסר מהמועדפים",
                "♥ Remove from favorites",
                "♥ إزالة من المفضلة");
        phrase("♥ הסר מהמועדפים",
                "♥ Remove from favorites",
                "♥ إزالة من المفضلة");
        put("★ שנה דירוג",
                "★ Change rating",
                "★ غيّر التقييم");
        phrase("★ שנה דירוג",
                "★ Change rating",
                "★ غيّر التقييم");
        put("★ דרג בכוכבים",
                "★ Rate with stars",
                "★ قيّم بالنجوم");
        phrase("★ דרג בכוכבים",
                "★ Rate with stars",
                "★ قيّم بالنجوم");
        put("⏭ נגן הבא",
                "⏭ Play next",
                "⏭ شغّل التالي");
        phrase("⏭ נגן הבא",
                "⏭ Play next",
                "⏭ شغّل التالي");
        put("＋ לסוף התור · מקום ",
                "＋ To the end of the queue · place ",
                "＋ إلى نهاية القائمة · المكان ");
        phrase("＋ לסוף התור · מקום ",
                "＋ To the end of the queue · place ",
                "＋ إلى نهاية القائمة · المكان ");
        put("השיר הזה לא נשמר באפליקציה",
                "This song is not saved in the app",
                "هذه الأغنية لا تُحفظ في التطبيق");
        phrase("השיר הזה לא נשמר באפליקציה",
                "This song is not saved in the app",
                "هذه الأغنية لا تُحفظ في التطبيق");
        put("השיר כבר מתנגן",
                "The song is already playing",
                "الأغنية تُعزف بالفعل");
        phrase("השיר כבר מתנגן",
                "The song is already playing",
                "الأغنية تُعزف بالفعل");
        put("השיר הנוכחי נשאר מושהה",
                "The current song stays paused",
                "تبقى الأغنية الحالية موقوفة");
        phrase("השיר הנוכחי נשאר מושהה",
                "The current song stays paused",
                "تبقى الأغنية الحالية موقوفة");
        put("השיר יוסר מהשמורים",
                "The song will be removed from saved",
                "ستُزال الأغنية من المحفوظة");
        phrase("השיר יוסר מהשמורים",
                "The song will be removed from saved",
                "ستُزال الأغنية من المحفوظة");
        put("הדיאלוג נשאר פתוח ואפשר להחזיר מיד",
                "The dialog stays open and you can bring it back right away",
                "يبقى الحوار مفتوحًا ويمكنك إعادتها فورًا");
        phrase("הדיאלוג נשאר פתוח ואפשר להחזיר מיד",
                "The dialog stays open and you can bring it back right away",
                "يبقى الحوار مفتوحًا ويمكنك إعادتها فورًا");
        put("השיר יישמר באפליקציה",
                "The song will be saved in the app",
                "ستُحفظ الأغنية في التطبيق");
        phrase("השיר יישמר באפליקציה",
                "The song will be saved in the app",
                "ستُحفظ الأغنية في التطبيق");
        put("המילים והתעתיק יושלמו לשמירה בלי אינטרנט",
                "The lyrics and transliteration will be completed for offline saving",
                "ستُكمل الكلمات والنقل الصوتي للحفظ دون اتصال");
        phrase("המילים והתעתיק יושלמו לשמירה בלי אינטרנט",
                "The lyrics and transliteration will be completed for offline saving",
                "ستُكمل الكلمات والنقل الصوتي للحفظ دون اتصال");
        put("הניגון עצמו דורש אינטרנט",
                "Playback itself needs internet",
                "التشغيل نفسه يحتاج إلى إنترنت");
        phrase("הניגון עצמו דורש אינטרנט",
                "Playback itself needs internet",
                "التشغيل نفسه يحتاج إلى إنترنت");
        put("הניגון לא משתנה",
                "Playback does not change",
                "التشغيل لا يتغير");
        phrase("הניגון לא משתנה",
                "Playback does not change",
                "التشغيل لا يتغير");
        put("השיר יוסר מהמועדפים",
                "The song will be removed from favorites",
                "ستُزال الأغنية من المفضلة");
        phrase("השיר יוסר מהמועדפים",
                "The song will be removed from favorites",
                "ستُزال الأغنية من المفضلة");
        put("השיר יישמר במועדפים",
                "The song will be saved in favorites",
                "ستُحفظ الأغنية في المفضلة");
        phrase("השיר יישמר במועדפים",
                "The song will be saved in favorites",
                "ستُحفظ الأغنية في المفضلة");
        put("הדיאלוג ייסגר וייפתחו כוכבי הדירוג",
                "The dialog will close and the rating stars will open",
                "سيُغلق الحوار وستُفتح نجوم التقييم");
        phrase("הדיאלוג ייסגר וייפתחו כוכבי הדירוג",
                "The dialog will close and the rating stars will open",
                "سيُغلق الحوار وستُفتح نجوم التقييم");
        put("השיר ייכנס לתור כראשון",
                "The song will enter the queue first",
                "ستدخل الأغنية القائمة أولًا");
        phrase("השיר ייכנס לתור כראשון",
                "The song will enter the queue first",
                "ستدخل الأغنية القائمة أولًا");
        put("השיר יעבור בתור למיד אחרי הנוכחי",
                "The song will move in the queue to right after the current song",
                "ستنتقل الأغنية في القائمة إلى ما بعد الحالية مباشرة");
        phrase("השיר יעבור בתור למיד אחרי הנוכחי",
                "The song will move in the queue to right after the current song",
                "ستنتقل الأغنية في القائمة إلى ما بعد الحالية مباشرة");
        put("השיר ייכנס מיד אחרי הנוכחי בתור",
                "The song will enter right after the current song in the queue",
                "ستدخل الأغنية بعد الحالية مباشرة في القائمة");
        phrase("השיר ייכנס מיד אחרי הנוכחי בתור",
                "The song will enter right after the current song in the queue",
                "ستدخل الأغنية بعد الحالية مباشرة في القائمة");
        put("השיר יתווסף לסוף התור",
                "The song will be added to the end of the queue",
                "ستُضاف الأغنية إلى نهاية القائمة");
        phrase("השיר יתווסף לסוף התור",
                "The song will be added to the end of the queue",
                "ستُضاف الأغنية إلى نهاية القائمة");
        put("מקום ",
                "Place ",
                "المكان ");
        phrase("מקום ",
                "Place ",
                "المكان ");
        put(" מתוך ",
                " of ",
                " من ");
        phrase(" מתוך ",
                " of ",
                " من ");
        put("הדיאלוג ייסגר וייפתחו ",
                "The dialog will close and ",
                "سيُغلق الحوار وستُفتح ");
        phrase("הדיאלוג ייסגר וייפתחו ",
                "The dialog will close and ",
                "سيُغلق الحوار وستُفتح ");
        put("אפשר גם ליצור רשימה חדשה",
                "You can also create a new playlist",
                "يمكنك أيضًا إنشاء قائمة جديدة");
        phrase("אפשר גם ליצור רשימה חדשה",
                "You can also create a new playlist",
                "يمكنك أيضًا إنشاء قائمة جديدة");
        put("הדיאלוג ייסגר וייפתח יצירת רשימה ראשונה",
                "The dialog will close and creating the first playlist will open",
                "سيُغلق الحوار وسيُفتح إنشاء القائمة الأولى");
        phrase("הדיאלוג ייסגר וייפתח יצירת רשימה ראשונה",
                "The dialog will close and creating the first playlist will open",
                "سيُغلق الحوار وسيُفتح إنشاء القائمة الأولى");
        put("השיר יתווסף אליה",
                "The song will be added to it",
                "ستُضاف الأغنية إليها");
        phrase("השיר יתווסף אליה",
                "The song will be added to it",
                "ستُضاف الأغنية إليها");
        put("הדיאלוג ייסגר וייפתח שיתוף",
                "The dialog will close and sharing will open",
                "سيُغلق الحوار وستُفتح المشاركة");
        phrase("הדיאלוג ייסגר וייפתח שיתוף",
                "The dialog will close and sharing will open",
                "سيُغلق الحوار وستُفتح المشاركة");
        put("שם השיר והקישור בלבד",
                "The song title and the link only",
                "اسم الأغنية والرابط فقط");
        phrase("שם השיר והקישור בלבד",
                "The song title and the link only",
                "اسم الأغنية والرابط فقط");
        put("באורח שיתוף עובד",
                "In guest mode sharing works",
                "في وضع الضيف المشاركة تعمل");
        phrase("באורח שיתוף עובד",
                "In guest mode sharing works",
                "في وضع الضيف المشاركة تعمل");
        put("הדיאלוג ייסגר וייפתח מידע על השיר",
                "The dialog will close and song info will open",
                "سيُغلق الحوار وستُفتح معلومات الأغنية");
        phrase("הדיאלוג ייסגר וייפתח מידע על השיר",
                "The dialog will close and song info will open",
                "سيُغلق الحوار وستُفتح معلومات الأغنية");
        put("משך, שורות ומקום בתור",
                "Duration, lines and place in queue",
                "المدة والأسطر والمكان في القائمة");
        phrase("משך, שורות ומקום בתור",
                "Duration, lines and place in queue",
                "المدة والأسطر والمكان في القائمة");
        put("קריאה בלבד",
                "Reading only",
                "قراءة فقط");
        phrase("קריאה בלבד",
                "Reading only",
                "قراءة فقط");
        put("＋ לסוף התור",
                "＋ To the end of the queue",
                "＋ إلى نهاية القائمة");
        phrase("＋ לסוף התור",
                "＋ To the end of the queue",
                "＋ إلى نهاية القائمة");
        phrase("כבר בתור",
                "Already in queue",
                "موجودة في القائمة");
        // UI60.5: תפריט שורת־תור — כל חלק EN/AR
        put("דרכים מהתור",
                "Ways from the queue",
                "طرق من القائمة");
        phrase("דרכים מהתור",
                "Ways from the queue",
                "طرق من القائمة");
        put("כבר התנגן",
                "Already played",
                "تم تشغيلها");
        phrase("כבר התנגן",
                "Already played",
                "تم تشغيلها");
        put("מסומן כנוכחי בתור",
                "Marked as current in the queue",
                "محددة كحالية في القائمة");
        phrase("מסומן כנוכחי בתור",
                "Marked as current in the queue",
                "محددة كحالية في القائمة");
        put("בהמשך התור",
                "Later in the queue",
                "لاحقًا في القائمة");
        phrase("בהמשך התור",
                "Later in the queue",
                "لاحقًا في القائمة");
        put("השיר כבר לא בתור",
                "The song is no longer in the queue",
                "الأغنية لم تعد في القائمة");
        phrase("השיר כבר לא בתור",
                "The song is no longer in the queue",
                "الأغنية لم تعد في القائمة");
        put("הוסר מהתור",
                "Removed from the queue",
                "أُزيلت من القائمة");
        phrase("הוסר מהתור",
                "Removed from the queue",
                "أُزيلت من القائمة");
        put("היה מקום ",
                "Was place ",
                "كان المكان ");
        phrase("היה מקום ",
                "Was place ",
                "كان المكان ");
        put("תור, ניגון ושיתוף עובדים באורח",
                "Queue, playback and sharing work in guest mode",
                "القائمة والتشغيل والمشاركة تعمل في وضع الضيف");
        phrase("תור, ניגון ושיתוף עובדים באורח",
                "Queue, playback and sharing work in guest mode",
                "القائمة والتشغيل والمشاركة تعمل في وضع الضيف");
        put("▶ נגן עכשיו — השיר כבר לא בתור",
                "▶ Play now — the song is no longer in the queue",
                "▶ شغّل الآن — الأغنية لم تعد في القائمة");
        phrase("▶ נגן עכשיו — השיר כבר לא בתור",
                "▶ Play now — the song is no longer in the queue",
                "▶ شغّل الآن — الأغنية لم تعد في القائمة");
        put("▶ נגן עכשיו — כבר מתנגן",
                "▶ Play now — already playing",
                "▶ شغّل الآن — تُعزف بالفعل");
        phrase("▶ נגן עכשיו — כבר מתנגן",
                "▶ Play now — already playing",
                "▶ شغّل الآن — تُعزف بالفعل");
        put("▶ נגן עכשיו — השיר הנוכחי, מושהה",
                "▶ Play now — the current song, paused",
                "▶ شغّل الآن — الأغنية الحالية، موقوفة");
        phrase("▶ נגן עכשיו — השיר הנוכחי, מושהה",
                "▶ Play now — the current song, paused",
                "▶ شغّل الآن — الأغنية الحالية، موقوفة");
        put("▶ נגן עכשיו — קפיצה למקום ",
                "▶ Play now — jump to place ",
                "▶ شغّل الآن — قفزة إلى المكان ");
        phrase("▶ נגן עכשיו — קפיצה למקום ",
                "▶ Play now — jump to place ",
                "▶ شغّل الآن — قفزة إلى المكان ");
        put("↑ הזז למעלה — השיר כבר לא בתור",
                "↑ Move up — the song is no longer in the queue",
                "↑ حرّك لأعلى — الأغنية لم تعد في القائمة");
        phrase("↑ הזז למעלה — השיר כבר לא בתור",
                "↑ Move up — the song is no longer in the queue",
                "↑ حرّك لأعلى — الأغنية لم تعد في القائمة");
        put("↑ הזז למעלה — כבר ראשון בתור",
                "↑ Move up — already first in the queue",
                "↑ حرّك لأعلى — الأولى في القائمة أصلًا");
        phrase("↑ הזז למעלה — כבר ראשון בתור",
                "↑ Move up — already first in the queue",
                "↑ حرّك لأعلى — الأولى في القائمة أصلًا");
        put("↑ הזז למעלה — למקום ",
                "↑ Move up — to place ",
                "↑ حرّك لأعلى — إلى المكان ");
        phrase("↑ הזז למעלה — למקום ",
                "↑ Move up — to place ",
                "↑ حرّك لأعلى — إلى المكان ");
        put("↓ הזז למטה — השיר כבר לא בתור",
                "↓ Move down — the song is no longer in the queue",
                "↓ حرّك لأسفل — الأغنية لم تعد في القائمة");
        phrase("↓ הזז למטה — השיר כבר לא בתור",
                "↓ Move down — the song is no longer in the queue",
                "↓ حرّك لأسفل — الأغنية لم تعد في القائمة");
        put("↓ הזז למטה — כבר אחרון בתור",
                "↓ Move down — already last in the queue",
                "↓ حرّك لأسفل — الأخيرة في القائمة أصلًا");
        phrase("↓ הזז למטה — כבר אחרון בתור",
                "↓ Move down — already last in the queue",
                "↓ حرّك لأسفل — الأخيرة في القائمة أصلًا");
        put("↓ הזז למטה — למקום ",
                "↓ Move down — to place ",
                "↓ حرّك لأسفل — إلى المكان ");
        phrase("↓ הזז למטה — למקום ",
                "↓ Move down — to place ",
                "↓ حرّك لأسفل — إلى المكان ");
        put("⤒ העבר לראש התור — השיר כבר לא בתור",
                "⤒ Move to the head of the queue — the song is no longer in the queue",
                "⤒ انقل إلى أول القائمة — الأغنية لم تعد في القائمة");
        phrase("⤒ העבר לראש התור — השיר כבר לא בתור",
                "⤒ Move to the head of the queue — the song is no longer in the queue",
                "⤒ انقل إلى أول القائمة — الأغنية لم تعد في القائمة");
        put("⤒ העבר לראש התור — כבר ראשון בתור",
                "⤒ Move to the head of the queue — already first in the queue",
                "⤒ انقل إلى أول القائمة — الأولى في القائمة أصلًا");
        phrase("⤒ העבר לראש התור — כבר ראשון בתור",
                "⤒ Move to the head of the queue — already first in the queue",
                "⤒ انقل إلى أول القائمة — الأولى في القائمة أصلًا");
        put("⤒ העבר לראש התור — למקום ",
                "⤒ Move to the head of the queue — to place ",
                "⤒ انقل إلى أول القائمة — إلى المكان ");
        phrase("⤒ העבר לראש התור — למקום ",
                "⤒ Move to the head of the queue — to place ",
                "⤒ انقل إلى أول القائمة — إلى المكان ");
        put("⤓ העבר לסוף התור — השיר כבר לא בתור",
                "⤓ Move to the end of the queue — the song is no longer in the queue",
                "⤓ انقل إلى نهاية القائمة — الأغنية لم تعد في القائمة");
        phrase("⤓ העבר לסוף התור — השיר כבר לא בתור",
                "⤓ Move to the end of the queue — the song is no longer in the queue",
                "⤓ انقل إلى نهاية القائمة — الأغنية لم تعد في القائمة");
        put("⤓ העבר לסוף התור — כבר אחרון בתור",
                "⤓ Move to the end of the queue — already last in the queue",
                "⤓ انقل إلى نهاية القائمة — الأخيرة في القائمة أصلًا");
        phrase("⤓ העבר לסוף התור — כבר אחרון בתור",
                "⤓ Move to the end of the queue — already last in the queue",
                "⤓ انقل إلى نهاية القائمة — الأخيرة في القائمة أصلًا");
        put("⤓ העבר לסוף התור — למקום ",
                "⤓ Move to the end of the queue — to place ",
                "⤓ انقل إلى نهاية القائمة — إلى المكان ");
        phrase("⤓ העבר לסוף התור — למקום ",
                "⤓ Move to the end of the queue — to place ",
                "⤓ انقل إلى نهاية القائمة — إلى المكان ");
        put("✕ הסר מהתור — ממקום ",
                "✕ Remove from queue — from place ",
                "✕ إزالة من القائمة — من المكان ");
        phrase("✕ הסר מהתור — ממקום ",
                "✕ Remove from queue — from place ",
                "✕ إزالة من القائمة — من المكان ");
        put("↩ הוסר מהתור — הקשה מחזירה למקום ",
                "↩ Removed from the queue — tap brings it back to place ",
                "↩ أُزيلت من القائمة — الضغط يعيدها إلى المكان ");
        phrase("↩ הוסר מהתור — הקשה מחזירה למקום ",
                "↩ Removed from the queue — tap brings it back to place ",
                "↩ أُزيلت من القائمة — الضغط يعيدها إلى المكان ");
        put("↩ הוסר מהתור — הקשה מחזירה לסוף התור",
                "↩ Removed from the queue — tap brings it back to the end of the queue",
                "↩ أُزيلت من القائمة — الضغط يعيدها إلى نهاية القائمة");
        phrase("↩ הוסר מהתור — הקשה מחזירה לסוף התור",
                "↩ Removed from the queue — tap brings it back to the end of the queue",
                "↩ أُزيلت من القائمة — الضغط يعيدها إلى نهاية القائمة");
        put("⏭ נגן הבא — זה השיר הנוכחי",
                "⏭ Play next — this is the current song",
                "⏭ شغّل التالي — هذه هي الأغنية الحالية");
        phrase("⏭ נגן הבא — זה השיר הנוכחי",
                "⏭ Play next — this is the current song",
                "⏭ شغّل التالي — هذه هي الأغنية الحالية");
        put("⏭ נגן הבא — יחזור לתור מיד אחרי הנוכחי",
                "⏭ Play next — will return to the queue right after the current song",
                "⏭ شغّل التالي — ستعود إلى القائمة بعد الحالية مباشرة");
        phrase("⏭ נגן הבא — יחזור לתור מיד אחרי הנוכחי",
                "⏭ Play next — will return to the queue right after the current song",
                "⏭ شغّل التالي — ستعود إلى القائمة بعد الحالية مباشرة");
        put("⏭ נגן הבא — יחזור לראש התור",
                "⏭ Play next — will return to the head of the queue",
                "⏭ شغّل التالي — ستعود إلى أول القائمة");
        phrase("⏭ נגן הבא — יחזור לראש התור",
                "⏭ Play next — will return to the head of the queue",
                "⏭ شغّل التالي — ستعود إلى أول القائمة");
        put("⏭ נגן הבא — יחזור לתור אחרי המקום הנוכחי",
                "⏭ Play next — will return to the queue after the current place",
                "⏭ شغّل التالي — ستعود إلى القائمة بعد المكان الحالي");
        phrase("⏭ נגן הבא — יחזור לתור אחרי המקום הנוכחי",
                "⏭ Play next — will return to the queue after the current place",
                "⏭ شغّل التالي — ستعود إلى القائمة بعد المكان الحالي");
        put("⏭ נגן הבא — יעבור לראש התור",
                "⏭ Play next — will move to the head of the queue",
                "⏭ شغّل التالي — ستنتقل إلى أول القائمة");
        phrase("⏭ נגן הבא — יעבור לראש התור",
                "⏭ Play next — will move to the head of the queue",
                "⏭ شغّل التالي — ستنتقل إلى أول القائمة");
        put("⏭ נגן הבא — יעבור בתור אחרי המקום הנוכחי",
                "⏭ Play next — will move in the queue to after the current place",
                "⏭ شغّل التالي — ستنتقل في القائمة إلى ما بعد المكان الحالي");
        phrase("⏭ נגן הבא — יעבור בתור אחרי המקום הנוכחי",
                "⏭ Play next — will move in the queue to after the current place",
                "⏭ شغّل التالي — ستنتقل في القائمة إلى ما بعد المكان الحالي");
        put("▶ נגן עכשיו · מקום ",
                "▶ Play now · place ",
                "▶ شغّل الآن · المكان ");
        phrase("▶ נגן עכשיו · מקום ",
                "▶ Play now · place ",
                "▶ شغّل الآن · المكان ");
        put("▶ נגן עכשיו",
                "▶ Play now",
                "▶ شغّل الآن");
        phrase("▶ נגן עכשיו",
                "▶ Play now",
                "▶ شغّل الآن");
        put("↑ הזז למעלה · למקום ",
                "↑ Move up · to place ",
                "↑ حرّك لأعلى · إلى المكان ");
        phrase("↑ הזז למעלה · למקום ",
                "↑ Move up · to place ",
                "↑ حرّك لأعلى · إلى المكان ");
        put("↑ הזז למעלה",
                "↑ Move up",
                "↑ حرّك لأعلى");
        phrase("↑ הזז למעלה",
                "↑ Move up",
                "↑ حرّك لأعلى");
        put("↓ הזז למטה · למקום ",
                "↓ Move down · to place ",
                "↓ حرّك لأسفل · إلى المكان ");
        phrase("↓ הזז למטה · למקום ",
                "↓ Move down · to place ",
                "↓ حرّك لأسفل · إلى المكان ");
        put("↓ הזז למטה",
                "↓ Move down",
                "↓ حرّك لأسفل");
        phrase("↓ הזז למטה",
                "↓ Move down",
                "↓ حرّك لأسفل");
        put("⤒ לראש התור · מקום 1",
                "⤒ To the head of the queue · place 1",
                "⤒ إلى أول القائمة · المكان 1");
        phrase("⤒ לראש התור · מקום 1",
                "⤒ To the head of the queue · place 1",
                "⤒ إلى أول القائمة · المكان 1");
        put("⤒ לראש התור",
                "⤒ To the head of the queue",
                "⤒ إلى أول القائمة");
        phrase("⤒ לראש התור",
                "⤒ To the head of the queue",
                "⤒ إلى أول القائمة");
        put("⤓ לסוף התור · מקום ",
                "⤓ To the end of the queue · place ",
                "⤓ إلى نهاية القائمة · المكان ");
        phrase("⤓ לסוף התור · מקום ",
                "⤓ To the end of the queue · place ",
                "⤓ إلى نهاية القائمة · المكان ");
        put("⤓ לסוף התור",
                "⤓ To the end of the queue",
                "⤓ إلى نهاية القائمة");
        phrase("⤓ לסוף התור",
                "⤓ To the end of the queue",
                "⤓ إلى نهاية القائمة");
        put("✕ הסר מהתור",
                "✕ Remove from queue",
                "✕ إزالة من القائمة");
        phrase("✕ הסר מהתור",
                "✕ Remove from queue",
                "✕ إزالة من القائمة");
        put("↩ החזר לתור · מקום ",
                "↩ Bring back to the queue · place ",
                "↩ أعد إلى القائمة · المكان ");
        phrase("↩ החזר לתור · מקום ",
                "↩ Bring back to the queue · place ",
                "↩ أعد إلى القائمة · المكان ");
        put("↩ החזר לסוף התור",
                "↩ Bring back to the end of the queue",
                "↩ أعد إلى نهاية القائمة");
        phrase("↩ החזר לסוף התור",
                "↩ Bring back to the end of the queue",
                "↩ أعد إلى نهاية القائمة");
        put("כבר ראשון בתור",
                "Already first in the queue",
                "الأولى في القائمة أصلًا");
        phrase("כבר ראשון בתור",
                "Already first in the queue",
                "الأولى في القائمة أصلًا");
        put("כבר אחרון בתור",
                "Already last in the queue",
                "الأخيرة في القائمة أصلًا");
        phrase("כבר אחרון בתור",
                "Already last in the queue",
                "الأخيرة في القائمة أصلًا");
        put("זה השיר הנוכחי",
                "This is the current song",
                "هذه هي الأغنية الحالية");
        phrase("זה השיר הנוכחי",
                "This is the current song",
                "هذه هي الأغنية الحالية");
        put("למקום ",
                "To place ",
                "إلى المكان ");
        phrase("למקום ",
                "To place ",
                "إلى المكان ");
        put("הדיאלוג ייסגר והשיר הנוכחי ייפתח מהמקום שעצר",
                "The dialog will close and the current song will open from where it stopped",
                "سيُغلق الحوار وستُفتح الأغنية الحالية من حيث توقفت");
        phrase("הדיאלוג ייסגר והשיר הנוכחי ייפתח מהמקום שעצר",
                "The dialog will close and the current song will open from where it stopped",
                "سيُغلق الحوار وستُفتح الأغنية الحالية من حيث توقفت");
        put("הדיאלוג ייסגר והשיר ייפתח לנגינה ממקום ",
                "The dialog will close and the song will open for playback from place ",
                "سيُغلق الحوار وستُفتح الأغنية للتشغيل من المكان ");
        phrase("הדיאלוג ייסגר והשיר ייפתח לנגינה ממקום ",
                "The dialog will close and the song will open for playback from place ",
                "سيُغلق الحوار وستُفتح الأغنية للتشغيل من المكان ");
        put("המקום בתור יעבור לשיר הזה",
                "The place in the queue will move to this song",
                "سينتقل المكان في القائمة إلى هذه الأغنية");
        phrase("המקום בתור יעבור לשיר הזה",
                "The place in the queue will move to this song",
                "سينتقل المكان في القائمة إلى هذه الأغنية");
        put("סדר התור לא משתנה",
                "The queue order does not change",
                "ترتيب القائمة لا يتغير");
        phrase("סדר התור לא משתנה",
                "The queue order does not change",
                "ترتيب القائمة لا يتغير");
        put("השיר יעבור למקום ",
                "The song will move to place ",
                "ستنتقل الأغنية إلى المكان ");
        phrase("השיר יעבור למקום ",
                "The song will move to place ",
                "ستنتقل الأغنية إلى المكان ");
        put("השיר יוסר מהתור",
                "The song will be removed from the queue",
                "ستُزال الأغنية من القائمة");
        phrase("השיר יוסר מהתור",
                "The song will be removed from the queue",
                "ستُزال الأغنية من القائمة");
        put("הדיאלוג נשאר פתוח ואפשר להחזיר מיד לאותו מקום",
                "The dialog stays open and you can bring it back right away to the same place",
                "يبقى الحوار مفتوحًا ويمكنك إعادتها فورًا إلى نفس المكان");
        phrase("הדיאלוג נשאר פתוח ואפשר להחזיר מיד לאותו מקום",
                "The dialog stays open and you can bring it back right away to the same place",
                "يبقى الحوار مفتوحًا ويمكنك إعادتها فورًا إلى نفس المكان");
        put("השיר יחזור לתור למקום ",
                "The song will return to the queue at place ",
                "ستعود الأغنية إلى القائمة في المكان ");
        phrase("השיר יחזור לתור למקום ",
                "The song will return to the queue at place ",
                "ستعود الأغنية إلى القائمة في المكان ");
        put("השיר יחזור לסוף התור",
                "The song will return to the end of the queue",
                "ستعود الأغنية إلى نهاية القائمة");
        phrase("השיר יחזור לסוף התור",
                "The song will return to the end of the queue",
                "ستعود الأغنية إلى نهاية القائمة");
        put("השיר יחזור לתור מיד אחרי הנוכחי",
                "The song will return to the queue right after the current song",
                "ستعود الأغنية إلى القائمة بعد الحالية مباشرة");
        phrase("השיר יחזור לתור מיד אחרי הנוכחי",
                "The song will return to the queue right after the current song",
                "ستعود الأغنية إلى القائمة بعد الحالية مباشرة");
        put("השיר יחזור לראש התור",
                "The song will return to the head of the queue",
                "ستعود الأغنية إلى أول القائمة");
        phrase("השיר יחזור לראש התור",
                "The song will return to the head of the queue",
                "ستعود الأغنية إلى أول القائمة");
        put("השיר יחזור לתור אחרי המקום הנוכחי",
                "The song will return to the queue after the current place",
                "ستعود الأغنية إلى القائمة بعد المكان الحالي");
        phrase("השיר יחזור לתור אחרי המקום הנוכחי",
                "The song will return to the queue after the current place",
                "ستعود الأغنية إلى القائمة بعد المكان الحالي");
        put("השיר יעבור לראש התור",
                "The song will move to the head of the queue",
                "ستنتقل الأغنية إلى أول القائمة");
        phrase("השיר יעבור לראש התור",
                "The song will move to the head of the queue",
                "ستنتقل الأغنية إلى أول القائمة");
        put("השיר יעבור בתור אחרי המקום הנוכחי",
                "The song will move in the queue to after the current place",
                "ستنتقل الأغنية في القائمة إلى ما بعد المكان الحالي");
        phrase("השיר יעבור בתור אחרי המקום הנוכחי",
                "The song will move in the queue to after the current place",
                "ستنتقل الأغنية في القائمة إلى ما بعد المكان الحالي");
        put("הוחזר לתור: ",
                "Brought back to the queue: ",
                "أُعيدت إلى القائمة: ");
        phrase("הוחזר לתור: ",
                "Brought back to the queue: ",
                "أُعيدت إلى القائمة: ");
        put(". הבא בתור",
                ". Up next",
                ". التالية في القائمة");
        phrase(". הבא בתור",
                ". Up next",
                ". التالية في القائمة");
        put(". כבר התנגן",
                ". Already played",
                ". تم تشغيلها");
        phrase(". כבר התנגן",
                ". Already played",
                ". تم تشغيلها");
        put("אפשרויות בתור",
                "Queue options",
                "خيارات القائمة");
        phrase("אפשרויות בתור",
                "Queue options",
                "خيارات القائمة");
        put("↩ החזר לתור",
                "↩ Bring back to the queue",
                "↩ أعد إلى القائمة");
        phrase("↩ החזר לתור",
                "↩ Bring back to the queue",
                "↩ أعد إلى القائمة");
        // UI60.6: תפריט רשימת השמעה — כל חלק EN/AR
        put("שם הרשימה והשיר הראשון",
                "Playlist name and first song",
                "اسم القائمة والأغنية الأولى");
        phrase("שם הרשימה והשיר הראשון",
                "Playlist name and first song",
                "اسم القائمة والأغنية الأولى");
        put("דרכים מהרשימה",
                "Ways from the playlist",
                "طرق من القائمة");
        phrase("דרכים מהרשימה",
                "Ways from the playlist",
                "طرق من القائمة");
        put("אפשרויות רשימה: ",
                "Playlist options: ",
                "خيارات القائمة: ");
        phrase("אפשרויות רשימה: ",
                "Playlist options: ",
                "خيارات القائمة: ");
        put("בחיפוש מוצגים ",
                "In search, showing ",
                "في البحث تظهر ");
        phrase("בחיפוש מוצגים ",
                "In search, showing ",
                "في البحث تظهر ");
        put(" מתוך ",
                "out of ",
                "من أصل ");
        phrase(" מתוך ",
                "out of ",
                "من أصل ");
        put(" שירים",
                " songs",
                " أغانٍ");
        phrase(" שירים",
                " songs",
                " أغانٍ");
        put("הרשימה ריקה",
                "The playlist is empty",
                "القائمة فارغة");
        phrase("הרשימה ריקה",
                "The playlist is empty",
                "القائمة فارغة");
        put("משך כולל ",
                "Total length ",
                "المدة الكلية ");
        phrase("משך כולל ",
                "Total length ",
                "المدة الكلية ");
        put("משך כולל לא ידוע",
                "Total length unknown",
                "المدة الكلية غير معروفة");
        phrase("משך כולל לא ידוע",
                "Total length unknown",
                "المدة الكلية غير معروفة");
        put(" כפילויות",
                " duplicates",
                " مكررات");
        phrase(" כפילויות",
                " duplicates",
                " مكررات");
        put("פתוחה",
                "Open",
                "مفتوحة");
        phrase("פתוחה",
                "Open",
                "مفتوحة");
        put("סגורה",
                "Closed",
                "مغلقة");
        phrase("סגורה",
                "Closed",
                "مغلقة");
        put("באורח שינויי רשימה לא נשמרים",
                "In guest mode playlist changes are not saved",
                "في وضع الضيف لا تُحفظ تغييرات القائمة");
        phrase("באורח שינויי רשימה לא נשמרים",
                "In guest mode playlist changes are not saved",
                "في وضع الضيف لا تُحفظ تغييرات القائمة");
        put("ניגון ושיתוף עובדים באורח",
                "Playback and sharing work in guest mode",
                "التشغيل والمشاركة يعملان في وضع الضيف");
        phrase("ניגון ושיתוף עובדים באורח",
                "Playback and sharing work in guest mode",
                "التشغيل والمشاركة يعملان في وضع الضيف");
        put("אין כפילויות",
                "No duplicates",
                "لا مكررات");
        phrase("אין כפילויות",
                "No duplicates",
                "لا مكررات");
        put("עוד ",
                "Another ",
                "قوائم أخرى: ");
        phrase("עוד ",
                "Another ",
                "قوائم أخرى: ");
        put(" רשימות",
                " playlists",
                " قوائم");
        phrase(" רשימות",
                " playlists",
                " قوائم");
        put("אין רשימה אחרת",
                "No other playlist",
                "لا قائمة أخرى");
        phrase("אין רשימה אחרת",
                "No other playlist",
                "لا قائمة أخرى");
        put("אין שירים מתאימים לחיפוש ברשימה",
                "No songs match the search in this playlist",
                "لا أغانٍ تطابق البحث في هذه القائمة");
        phrase("אין שירים מתאימים לחיפוש ברשימה",
                "No songs match the search in this playlist",
                "لا أغانٍ تطابق البحث في هذه القائمة");
        put("מסוננים: ",
                "Filtered: ",
                "المصفاة: ");
        phrase("מסוננים: ",
                "Filtered: ",
                "المصفاة: ");
        put("שיר ראשון מהמסוננים: ",
                "First of the filtered: ",
                "الأولى من المصفاة: ");
        phrase("שיר ראשון מהמסוננים: ",
                "First of the filtered: ",
                "الأولى من المصفاة: ");
        put("שיר ראשון: ",
                "First song: ",
                "الأغنية الأولى: ");
        phrase("שיר ראשון: ",
                "First song: ",
                "الأغنية الأولى: ");
        put("מהקצר לארוך",
                "from shortest to longest",
                "من الأقصر إلى الأطول");
        phrase("מהקצר לארוך",
                "from shortest to longest",
                "من الأقصر إلى الأطول");
        put("מהארוך לקצר",
                "from longest to shortest",
                "من الأطول إلى الأقصر");
        phrase("מהארוך לקצר",
                "from longest to shortest",
                "من الأطول إلى الأقصر");
        put("לפי ערוץ",
                "by channel",
                "حسب القناة");
        phrase("לפי ערוץ",
                "by channel",
                "حسب القناة");
        put("לפי שם",
                "by name",
                "حسب الاسم");
        phrase("לפי שם",
                "by name",
                "حسب الاسم");
        put("⇄ נגן מעורבב — הרשימה ריקה",
                "⇄ Play shuffled — the playlist is empty",
                "⇄ شغّل مخلوطة — القائمة فارغة");
        phrase("⇄ נגן מעורבב — הרשימה ריקה",
                "⇄ Play shuffled — the playlist is empty",
                "⇄ شغّل مخلوطة — القائمة فارغة");
        put("⇄ נגן מעורבב — אין שירים מתאימים לחיפוש",
                "⇄ Play shuffled — no songs match the search",
                "⇄ شغّل مخلوطة — لا أغانٍ تطابق البحث");
        phrase("⇄ נגן מעורבב — אין שירים מתאימים לחיפוש",
                "⇄ Play shuffled — no songs match the search",
                "⇄ شغّل مخلوطة — لا أغانٍ تطابق البحث");
        put("⇄ נגן מעורבב — אין שירים שאפשר לנגן מיד",
                "⇄ Play shuffled — no songs can play right away",
                "⇄ شغّل مخلوطة — لا أغانٍ يمكن تشغيلها فورًا");
        phrase("⇄ נגן מעורבב — אין שירים שאפשר לנגן מיד",
                "⇄ Play shuffled — no songs can play right away",
                "⇄ شغّل مخلوطة — لا أغانٍ يمكن تشغيلها فورًا");
        put("▶ נגן — שיר יחיד מהמסוננים",
                "▶ Play — a single song from the filtered",
                "▶ شغّل — أغنية واحدة من المصفاة");
        phrase("▶ נגן — שיר יחיד מהמסוננים",
                "▶ Play — a single song from the filtered",
                "▶ شغّل — أغنية واحدة من المصفاة");
        put("▶ נגן — שיר יחיד",
                "▶ Play — a single song",
                "▶ شغّل — أغنية واحدة");
        phrase("▶ נגן — שיר יחיד",
                "▶ Play — a single song",
                "▶ شغّل — أغنية واحدة");
        put("⇄ נגן מעורבב — ",
                "⇄ Play shuffled — ",
                "⇄ شغّل مخلوطة — ");
        phrase("⇄ נגן מעורבב — ",
                "⇄ Play shuffled — ",
                "⇄ شغّل مخلوطة — ");
        put(" מהמסוננים מתוך ",
                "from the filtered out of ",
                "من المصفاة من أصل ");
        phrase(" מהמסוננים מתוך ",
                "from the filtered out of ",
                "من المصفاة من أصل ");
        put("↕ נגן בסדר אחר… — הרשימה ריקה",
                "↕ Play in another order… — the playlist is empty",
                "↕ شغّل بترتيب آخر… — القائمة فارغة");
        phrase("↕ נגן בסדר אחר… — הרשימה ריקה",
                "↕ Play in another order… — the playlist is empty",
                "↕ شغّل بترتيب آخر… — القائمة فارغة");
        put("↕ נגן בסדר אחר… — אין שירים מתאימים לחיפוש",
                "↕ Play in another order… — no songs match the search",
                "↕ شغّل بترتيب آخر… — لا أغانٍ تطابق البحث");
        phrase("↕ נגן בסדר אחר… — אין שירים מתאימים לחיפוש",
                "↕ Play in another order… — no songs match the search",
                "↕ شغّل بترتيب آخر… — لا أغانٍ تطابق البحث");
        put("↕ נגן בסדר אחר… — אין שירים שאפשר לנגן מיד",
                "↕ Play in another order… — no songs can play right away",
                "↕ شغّل بترتيب آخر… — لا أغانٍ يمكن تشغيلها فورًا");
        phrase("↕ נגן בסדר אחר… — אין שירים שאפשר לנגן מיד",
                "↕ Play in another order… — no songs can play right away",
                "↕ شغّل بترتيب آخر… — لا أغانٍ يمكن تشغيلها فورًا");
        put("↕ נגן בסדר אחר… — שיר יחיד, אין סדר אחר",
                "↕ Play in another order… — a single song, no other order",
                "↕ شغّل بترتيب آخر… — أغنية واحدة، لا ترتيب آخر");
        phrase("↕ נגן בסדר אחר… — שיר יחיד, אין סדר אחר",
                "↕ Play in another order… — a single song, no other order",
                "↕ شغّل بترتيب آخر… — أغنية واحدة، لا ترتيب آخر");
        put("↕ נגן בסדר אחר… — ",
                "↕ Play in another order… — ",
                "↕ شغّل بترتيب آخر… — ");
        phrase("↕ נגן בסדר אחר… — ",
                "↕ Play in another order… — ",
                "↕ شغّل بترتيب آخر… — ");
        put(" מהמסוננים שאפשר לנגן",
                "from the filtered that can play",
                "من المصفاة يمكن تشغيلها");
        phrase(" מהמסוננים שאפשר לנגן",
                "from the filtered that can play",
                "من المصفاة يمكن تشغيلها");
        put(" שירים שאפשר לנגן",
                " songs that can play",
                " أغانٍ يمكن تشغيلها");
        phrase(" שירים שאפשר לנגן",
                " songs that can play",
                " أغانٍ يمكن تشغيلها");
        put("✎ שנה שם — הרשימה ריקה",
                "✎ Rename — the playlist is empty",
                "✎ أعد التسمية — القائمة فارغة");
        phrase("✎ שנה שם — הרשימה ריקה",
                "✎ Rename — the playlist is empty",
                "✎ أعد التسمية — القائمة فارغة");
        put("✎ שנה שם — ",
                "✎ Rename — ",
                "✎ أعد التسمية — ");
        phrase("✎ שנה שם — ",
                "✎ Rename — ",
                "✎ أعد التسمية — ");
        put(" שירים לא משתנים",
                " songs do not change",
                " أغانٍ لا تتغير");
        phrase(" שירים לא משתנים",
                " songs do not change",
                " أغانٍ لا تتغير");
        put("⧉ נוצר ״",
                "⧉ Created “",
                "⧉ أُنشئت «");
        phrase("⧉ נוצר ״",
                "⧉ Created “",
                "⧉ أُنشئت «");
        put("״ — הקשה מוחקת אותו",
                "” — tap deletes it",
                "» — الضغط يحذفها");
        phrase("״ — הקשה מוחקת אותו",
                "” — tap deletes it",
                "» — الضغط يحذفها");
        put("⧉ שכפל — עותק עם ",
                "⧉ Duplicate — a copy with ",
                "⧉ كرّر — نسخة فيها ");
        phrase("⧉ שכפל — עותק עם ",
                "⧉ Duplicate — a copy with ",
                "⧉ كرّر — نسخة فيها ");
        put("▤ מזג לתוך… — אין רשימה אחרת",
                "▤ Merge into… — no other playlist",
                "▤ ادمج في… — لا قائمة أخرى");
        phrase("▤ מזג לתוך… — אין רשימה אחרת",
                "▤ Merge into… — no other playlist",
                "▤ ادمج في… — لا قائمة أخرى");
        put("▤ מזג לתוך… — רשימה אחרת אחת לבחירה",
                "▤ Merge into… — one other playlist to choose",
                "▤ ادمج في… — قائمة أخرى واحدة للاختيار");
        phrase("▤ מזג לתוך… — רשימה אחרת אחת לבחירה",
                "▤ Merge into… — one other playlist to choose",
                "▤ ادمج في… — قائمة أخرى واحدة للاختيار");
        put("▤ מזג לתוך… — עוד ",
                "▤ Merge into… — another ",
                "▤ ادمج في… — قوائم أخرى: ");
        phrase("▤ מזג לתוך… — עוד ",
                "▤ Merge into… — another ",
                "▤ ادمج في… — قوائم أخرى: ");
        put(" רשימות לבחירה",
                " playlists to choose from",
                " قوائم للاختيار");
        phrase(" רשימות לבחירה",
                " playlists to choose from",
                " قوائم للاختيار");
        put("↕ מוין ונשמר — הקשה מחזירה את הסדר הקודם",
                "↕ Sorted and saved — tap brings back the previous order",
                "↕ رُتبت وحُفظت — الضغط يعيد الترتيب السابق");
        phrase("↕ מוין ונשמר — הקשה מחזירה את הסדר הקודם",
                "↕ Sorted and saved — tap brings back the previous order",
                "↕ رُتبت وحُفظت — الضغط يعيد الترتيب السابق");
        put("↕ מיין ושמור — הרשימה ריקה",
                "↕ Sort and save — the playlist is empty",
                "↕ رتّب واحفظ — القائمة فارغة");
        phrase("↕ מיין ושמור — הרשימה ריקה",
                "↕ Sort and save — the playlist is empty",
                "↕ رتّب واحفظ — القائمة فارغة");
        put("↕ מיין ושמור — שיר יחיד, אין מה למיין",
                "↕ Sort and save — a single song, nothing to sort",
                "↕ رتّب واحفظ — أغنية واحدة، لا شيء لترتيبه");
        phrase("↕ מיין ושמור — שיר יחיד, אין מה למיין",
                "↕ Sort and save — a single song, nothing to sort",
                "↕ رتّب واحفظ — أغنية واحدة، لا شيء لترتيبه");
        put("↕ מיין ושמור — ",
                "↕ Sort and save — ",
                "↕ رتّب واحفظ — ");
        phrase("↕ מיין ושמור — ",
                "↕ Sort and save — ",
                "↕ رتّب واحفظ — ");
        put(", כל ",
                ", all ",
                "، كل ");
        phrase(", כל ",
                ", all ",
                "، كل ");
        put(" השירים",
                " songs",
                " الأغاني");
        phrase(" השירים",
                " songs",
                " الأغاني");
        put("↗ שתף — הרשימה ריקה",
                "↗ Share — the playlist is empty",
                "↗ شارك — القائمة فارغة");
        phrase("↗ שתף — הרשימה ריקה",
                "↗ Share — the playlist is empty",
                "↗ شارك — القائمة فارغة");
        put("↗ שתף — שם הרשימה ו־",
                "↗ Share — the playlist name and ",
                "↗ شارك — اسم القائمة و");
        phrase("↗ שתף — שם הרשימה ו־",
                "↗ Share — the playlist name and ",
                "↗ شارك — اسم القائمة و");
        put("✂ הוסרו ",
                "✂ Removed ",
                "✂ حُذف ");
        phrase("✂ הוסרו ",
                "✂ Removed ",
                "✂ حُذف ");
        put(" כפילויות — הקשה מחזירה אותן",
                " duplicates — tap brings them back",
                " مكررات — الضغط يعيدها");
        phrase(" כפילויות — הקשה מחזירה אותן",
                " duplicates — tap brings them back",
                " مكررات — الضغط يعيدها");
        put("✂ נקה כפילויות — ",
                "✂ Remove duplicates — ",
                "✂ احذف المكررات — ");
        phrase("✂ נקה כפילויות — ",
                "✂ Remove duplicates — ",
                "✂ احذف المكررات — ");
        put("✂ נקה כפילויות — אין כפילויות",
                "✂ Remove duplicates — no duplicates",
                "✂ احذف المكررات — لا مكررات");
        phrase("✂ נקה כפילויות — אין כפילויות",
                "✂ Remove duplicates — no duplicates",
                "✂ احذف المكررات — لا مكررات");
        put("⌫ מחק רשימה — הרשימה ריקה",
                "⌫ Delete playlist — the playlist is empty",
                "⌫ احذف القائمة — القائمة فارغة");
        phrase("⌫ מחק רשימה — הרשימה ריקה",
                "⌫ Delete playlist — the playlist is empty",
                "⌫ احذف القائمة — القائمة فارغة");
        put("⌫ מחק רשימה — ",
                "⌫ Delete playlist — ",
                "⌫ احذف القائمة — ");
        phrase("⌫ מחק רשימה — ",
                "⌫ Delete playlist — ",
                "⌫ احذف القائمة — ");
        put(" שירים ברשימה",
                " songs in the playlist",
                " أغانٍ في القائمة");
        phrase(" שירים ברשימה",
                " songs in the playlist",
                " أغانٍ في القائمة");
        put("▶ נגן",
                "▶ Play",
                "▶ شغّل");
        phrase("▶ נגן",
                "▶ Play",
                "▶ شغّل");
        put("⇄ נגן מעורבב · ",
                "⇄ Play shuffled · ",
                "⇄ شغّل مخلوطة · ");
        phrase("⇄ נגן מעורבב · ",
                "⇄ Play shuffled · ",
                "⇄ شغّل مخلوطة · ");
        put(" מהמסוננים",
                "from the filtered",
                "من المصفاة");
        phrase(" מהמסוננים",
                "from the filtered",
                "من المصفاة");
        put("↕ נגן בסדר אחר…",
                "↕ Play in another order…",
                "↕ شغّل بترتيب آخر…");
        phrase("↕ נגן בסדר אחר…",
                "↕ Play in another order…",
                "↕ شغّل بترتيب آخر…");
        put("✎ שנה שם",
                "✎ Rename",
                "✎ أعد التسمية");
        phrase("✎ שנה שם",
                "✎ Rename",
                "✎ أعد التسمية");
        put("⌫ מחק את העותק שנוצר",
                "⌫ Delete the copy that was created",
                "⌫ احذف النسخة التي أُنشئت");
        phrase("⌫ מחק את העותק שנוצר",
                "⌫ Delete the copy that was created",
                "⌫ احذف النسخة التي أُنشئت");
        put("⧉ שכפל",
                "⧉ Duplicate",
                "⧉ كرّر");
        phrase("⧉ שכפל",
                "⧉ Duplicate",
                "⧉ كرّر");
        put("▤ מזג לתוך…",
                "▤ Merge into…",
                "▤ ادمج في…");
        phrase("▤ מזג לתוך…",
                "▤ Merge into…",
                "▤ ادمج في…");
        put("↩ החזר סדר קודם",
                "↩ Bring back the previous order",
                "↩ أعد الترتيب السابق");
        phrase("↩ החזר סדר קודם",
                "↩ Bring back the previous order",
                "↩ أعد الترتيب السابق");
        put("↕ מיין ושמור",
                "↕ Sort and save",
                "↕ رتّب واحفظ");
        phrase("↕ מיין ושמור",
                "↕ Sort and save",
                "↕ رتّب واحفظ");
        put("↗ שתף",
                "↗ Share",
                "↗ شارك");
        phrase("↗ שתף",
                "↗ Share",
                "↗ شارك");
        put("↩ החזר כפילויות שהוסרו",
                "↩ Bring back the removed duplicates",
                "↩ أعد المكررات المحذوفة");
        phrase("↩ החזר כפילויות שהוסרו",
                "↩ Bring back the removed duplicates",
                "↩ أعد المكررات المحذوفة");
        put("✂ נקה כפילויות",
                "✂ Remove duplicates",
                "✂ احذف المكررات");
        phrase("✂ נקה כפילויות",
                "✂ Remove duplicates",
                "✂ احذف المكررات");
        put("⌫ מחק רשימה",
                "⌫ Delete playlist",
                "⌫ احذف القائمة");
        phrase("⌫ מחק רשימה",
                "⌫ Delete playlist",
                "⌫ احذف القائمة");
        put("במצב אורח שינוי שם לא נשמר",
                "In guest mode renaming is not saved",
                "في وضع الضيف لا تُحفظ إعادة التسمية");
        phrase("במצב אורח שינוי שם לא נשמר",
                "In guest mode renaming is not saved",
                "في وضع الضيف لا تُحفظ إعادة التسمية");
        put("במצב אורח שכפול לא נשמר",
                "In guest mode duplicating is not saved",
                "في وضع الضيف لا يُحفظ التكرار");
        phrase("במצב אורח שכפול לא נשמר",
                "In guest mode duplicating is not saved",
                "في وضع الضيف لا يُحفظ التكرار");
        put("במצב אורח מיזוג לא נשמר",
                "In guest mode merging is not saved",
                "في وضع الضيف لا يُحفظ الدمج");
        phrase("במצב אורח מיזוג לא נשמר",
                "In guest mode merging is not saved",
                "في وضع الضيف لا يُحفظ الدمج");
        put("במצב אורח מיון לא נשמר",
                "In guest mode sorting is not saved",
                "في وضع الضيف لا يُحفظ الترتيب");
        phrase("במצב אורח מיון לא נשמר",
                "In guest mode sorting is not saved",
                "في وضع الضيف لا يُحفظ الترتيب");
        put("במצב אורח ניקוי כפילויות לא נשמר",
                "In guest mode removing duplicates is not saved",
                "في وضع الضيف لا يُحفظ حذف المكررات");
        phrase("במצב אורח ניקוי כפילויות לא נשמר",
                "In guest mode removing duplicates is not saved",
                "في وضع الضيف لا يُحفظ حذف المكررات");
        put("במצב אורח מחיקה לא נשמרת",
                "In guest mode deleting is not saved",
                "في وضع الضيف لا يُحفظ الحذف");
        phrase("במצב אורח מחיקה לא נשמרת",
                "In guest mode deleting is not saved",
                "في وضع الضيف لا يُحفظ الحذف");
        put("אין שירים שאפשר לנגן מיד",
                "No songs can play right away",
                "لا أغانٍ يمكن تشغيلها فورًا");
        phrase("אין שירים שאפשר לנגן מיד",
                "No songs can play right away",
                "لا أغانٍ يمكن تشغيلها فورًا");
        put("שיר יחיד, אין סדר אחר",
                "A single song, no other order",
                "أغنية واحدة، لا ترتيب آخر");
        phrase("שיר יחיד, אין סדר אחר",
                "A single song, no other order",
                "أغنية واحدة، لا ترتيب آخر");
        put("אין רשימה אחרת למזג לתוכה",
                "No other playlist to merge into",
                "لا قائمة أخرى للدمج فيها");
        phrase("אין רשימה אחרת למזג לתוכה",
                "No other playlist to merge into",
                "لا قائمة أخرى للدمج فيها");
        put("שיר יחיד, אין מה למיין",
                "A single song, nothing to sort",
                "أغنية واحدة، لا شيء لترتيبه");
        phrase("שיר יחיד, אין מה למיין",
                "A single song, nothing to sort",
                "أغنية واحدة، لا شيء لترتيبه");
        put("הרשימה ריקה, אין מה לשתף",
                "The playlist is empty, nothing to share",
                "القائمة فارغة، لا شيء لمشاركته");
        phrase("הרשימה ריקה, אין מה לשתף",
                "The playlist is empty, nothing to share",
                "القائمة فارغة، لا شيء لمشاركته");
        put("הדיאלוג ייסגר והשיר ייפתח לנגינה",
                "The dialog will close and the song will open for playback",
                "سيُغلق الحوار وستُفتح الأغنية للتشغيل");
        phrase("הדיאלוג ייסגר והשיר ייפתח לנגינה",
                "The dialog will close and the song will open for playback",
                "سيُغلق الحوار وستُفتح الأغنية للتشغيل");
        put("הדיאלוג ייסגר ו־",
                "The dialog will close and ",
                "سيُغلق الحوار و");
        phrase("הדיאלוג ייסגר ו־",
                "The dialog will close and ",
                "سيُغلق الحوار و");
        put(" שירים ייכנסו לתור בסדר מעורבב",
                " songs will enter the queue in shuffled order",
                " أغانٍ ستدخل القائمة بترتيب مخلوط");
        phrase(" שירים ייכנסו לתור בסדר מעורבב",
                " songs will enter the queue in shuffled order",
                " أغانٍ ستدخل القائمة بترتيب مخلوط");
        put("רק המסוננים ייכנסו לתור",
                "Only the filtered songs will enter the queue",
                "المصفاة فقط ستدخل القائمة");
        phrase("רק המסוננים ייכנסו לתור",
                "Only the filtered songs will enter the queue",
                "المصفاة فقط ستدخل القائمة");
        put("הרשימה עצמה לא משתנה",
                "The playlist itself does not change",
                "القائمة نفسها لا تتغير");
        phrase("הרשימה עצמה לא משתנה",
                "The playlist itself does not change",
                "القائمة نفسها لا تتغير");
        put("באורח ניגון עובד",
                "In guest mode playback works",
                "في وضع الضيف يعمل التشغيل");
        phrase("באורח ניגון עובד",
                "In guest mode playback works",
                "في وضع الضيف يعمل التشغيل");
        put("הדיאלוג ייסגר וייפתח בחירת סדר נגינה",
                "The dialog will close and play-order choices will open",
                "سيُغلق الحوار وستُفتح خيارات ترتيب التشغيل");
        phrase("הדיאלוג ייסגר וייפתח בחירת סדר נגינה",
                "The dialog will close and play-order choices will open",
                "سيُغلق الحوار وستُفتح خيارات ترتيب التشغيل");
        put("מהקצר, מהארוך או בתורות לפי זמר",
                "Shortest first, longest first, or taking turns by singer",
                "الأقصر أولًا، أو الأطول أولًا، أو بالتناوب حسب المطرب");
        phrase("מהקצר, מהארוך או בתורות לפי זמר",
                "Shortest first, longest first, or taking turns by singer",
                "الأقصر أولًا، أو الأطول أولًا، أو بالتناوب حسب المطرب");
        put("רק מהמסוננים",
                "Only from the filtered",
                "من المصفاة فقط");
        phrase("רק מהמסוננים",
                "Only from the filtered",
                "من المصفاة فقط");
        put("הדיאלוג ייסגר וייפתח שם חדש",
                "The dialog will close and a new-name field will open",
                "سيُغلق الحوار وسيُفتح حقل اسم جديد");
        phrase("הדיאלוג ייסגר וייפתח שם חדש",
                "The dialog will close and a new-name field will open",
                "سيُغلق الحوار وسيُفتح حقل اسم جديد");
        put("השירים והסדר לא משתנים",
                "The songs and the order do not change",
                "الأغاني والترتيب لا يتغيران");
        phrase("השירים והסדר לא משתנים",
                "The songs and the order do not change",
                "الأغاني والترتيب لا يتغيران");
        put("שם ריק או קיים לא יישמר",
                "An empty or existing name will not be saved",
                "الاسم الفارغ أو الموجود لن يُحفظ");
        phrase("שם ריק או קיים לא יישמר",
                "An empty or existing name will not be saved",
                "الاسم الفارغ أو الموجود لن يُحفظ");
        put("העותק שנוצר יימחק",
                "The copy that was created will be deleted",
                "النسخة التي أُنشئت ستُحذف");
        phrase("העותק שנוצר יימחק",
                "The copy that was created will be deleted",
                "النسخة التي أُنشئت ستُحذف");
        put("הדיאלוג נשאר פתוח",
                "The dialog stays open",
                "يبقى الحوار مفتوحًا");
        phrase("הדיאלוג נשאר פתוח",
                "The dialog stays open",
                "يبقى الحوار مفتوحًا");
        put("עותק חדש עם כל השירים ייווצר",
                "A new copy with all the songs will be created",
                "ستُنشأ نسخة جديدة بكل الأغاني");
        phrase("עותק חדש עם כל השירים ייווצר",
                "A new copy with all the songs will be created",
                "ستُنشأ نسخة جديدة بكل الأغاني");
        put("הדיאלוג נשאר פתוח ואפשר למחוק את העותק מיד כאן",
                "The dialog stays open and you can delete the copy right away here",
                "يبقى الحوار مفتوحًا ويمكنك حذف النسخة فورًا هنا");
        phrase("הדיאלוג נשאר פתוח ואפשר למחוק את העותק מיד כאן",
                "The dialog stays open and you can delete the copy right away here",
                "يبقى الحوار مفتوحًا ويمكنك حذف النسخة فورًا هنا");
        put("הרשימה הזו לא משתנה",
                "This playlist does not change",
                "هذه القائمة لا تتغير");
        phrase("הרשימה הזו לא משתנה",
                "This playlist does not change",
                "هذه القائمة لا تتغير");
        put("הדיאלוג ייסגר וייפתח בחירת רשימת יעד",
                "The dialog will close and a target-playlist choice will open",
                "سيُغلق الحوار وسيُفتح اختيار قائمة الهدف");
        phrase("הדיאלוג ייסגר וייפתח בחירת רשימת יעד",
                "The dialog will close and a target-playlist choice will open",
                "سيُغلق الحوار وسيُفتح اختيار قائمة الهدف");
        put("השירים יתווספו ליעד בלי כפילויות",
                "The songs will be added to the target without duplicates",
                "ستُضاف الأغاني إلى الهدف بلا مكررات");
        phrase("השירים יתווספו ליעד בלי כפילויות",
                "The songs will be added to the target without duplicates",
                "ستُضاف الأغاني إلى الهدف بلا مكررات");
        put("הרשימה הזו נשארת כמו שהיא",
                "This playlist stays as it is",
                "هذه القائمة تبقى كما هي");
        phrase("הרשימה הזו נשארת כמו שהיא",
                "This playlist stays as it is",
                "هذه القائمة تبقى كما هي");
        put("הסדר הקודם יחזור ויישמר",
                "The previous order will return and be saved",
                "سيعود الترتيب السابق ويُحفظ");
        phrase("הסדר הקודם יחזור ויישמר",
                "The previous order will return and be saved",
                "سيعود الترتيب السابق ويُحفظ");
        put("כל השירים ברשימה ימוינו ",
                "All the songs in the playlist will be sorted ",
                "كل الأغاني في القائمة ستُرتب ");
        phrase("כל השירים ברשימה ימוינו ",
                "All the songs in the playlist will be sorted ",
                "كل الأغاني في القائمة ستُرتب ");
        put(" ויישמרו",
                " and saved",
                " وتُحفظ");
        phrase(" ויישמרו",
                " and saved",
                " وتُحفظ");
        put("גם שירים שהחיפוש הסתיר",
                "Including songs the search hid",
                "بما فيها الأغاني التي أخفاها البحث");
        phrase("גם שירים שהחיפוש הסתיר",
                "Including songs the search hid",
                "بما فيها الأغاني التي أخفاها البحث");
        put("הדיאלוג נשאר פתוח ואפשר להחזיר את הסדר הקודם מיד כאן",
                "The dialog stays open and you can bring back the previous order right away here",
                "يبقى الحوار مفتوحًا ويمكنك إعادة الترتيب السابق فورًا هنا");
        phrase("הדיאלוג נשאר פתוח ואפשר להחזיר את הסדר הקודם מיד כאן",
                "The dialog stays open and you can bring back the previous order right away here",
                "يبقى الحوار مفتوحًا ويمكنك إعادة الترتيب السابق فورًا هنا");
        put("הדיאלוג ייסגר וייפתח שיתוף",
                "The dialog will close and sharing will open",
                "سيُغلق الحوار وستُفتح المشاركة");
        phrase("הדיאלוג ייסגר וייפתח שיתוף",
                "The dialog will close and sharing will open",
                "سيُغلق الحوار وستُفتح المشاركة");
        put("שם הרשימה, כל השירים והקישור",
                "The playlist name, all the songs and the link",
                "اسم القائمة، وكل الأغاني، والرابط");
        phrase("שם הרשימה, כל השירים והקישור",
                "The playlist name, all the songs and the link",
                "اسم القائمة، وكل الأغاني، والرابط");
        put("שם הרשימה, 15 שירים ראשונים, עוד ",
                "The playlist name, the first 15 songs, another ",
                "اسم القائمة، وأول 15 أغنية، و");
        phrase("שם הרשימה, 15 שירים ראשונים, עוד ",
                "The playlist name, the first 15 songs, another ",
                "اسم القائمة، وأول 15 أغنية، و");
        put(" שירים והקישור",
                " songs and the link",
                " أغانٍ أخرى والرابط");
        phrase(" שירים והקישור",
                " songs and the link",
                " أغانٍ أخرى والرابط");
        put("באורח שיתוף עובד",
                "In guest mode sharing works",
                "في وضع الضيف تعمل المشاركة");
        phrase("באורח שיתוף עובד",
                "In guest mode sharing works",
                "في وضع الضيف تعمل المشاركة");
        put("הכפילויות שהוסרו יחזרו לרשימה",
                "The removed duplicates will return to the playlist",
                "المكررات المحذوفة ستعود إلى القائمة");
        phrase("הכפילויות שהוסרו יחזרו לרשימה",
                "The removed duplicates will return to the playlist",
                "المكررات المحذوفة ستعود إلى القائمة");
        put(" כפילויות יוסרו, הראשונה מכל שיר נשארת",
                " duplicates will be removed, the first of each song stays",
                " مكررات ستُحذف، والأولى من كل أغنية تبقى");
        phrase(" כפילויות יוסרו, הראשונה מכל שיר נשארת",
                " duplicates will be removed, the first of each song stays",
                " مكررات ستُحذف، والأولى من كل أغنية تبقى");
        put("הדיאלוג נשאר פתוח ואפשר להחזיר אותן מיד כאן",
                "The dialog stays open and you can bring them back right away here",
                "يبقى الحوار مفتوحًا ويمكنك إعادتها فورًا هنا");
        phrase("הדיאלוג נשאר פתוח ואפשר להחזיר אותן מיד כאן",
                "The dialog stays open and you can bring them back right away here",
                "يبقى الحوار مفتوحًا ويمكنك إعادتها فورًا هنا");
        put("הדיאלוג ייסגר וייפתח אישור מחיקה",
                "The dialog will close and a delete confirmation will open",
                "سيُغلق الحوار وسيُفتح تأكيد الحذف");
        phrase("הדיאלוג ייסגר וייפתח אישור מחיקה",
                "The dialog will close and a delete confirmation will open",
                "سيُغلق الحوار وسيُفتح تأكيد الحذف");
        put("השירים עצמם לא יימחקו",
                "The songs themselves will not be deleted",
                "الأغاني نفسها لن تُحذف");
        phrase("השירים עצמם לא יימחקו",
                "The songs themselves will not be deleted",
                "الأغاني نفسها لن تُحذف");
        put("בלי אישור שום דבר לא נמחק",
                "Without confirmation nothing is deleted",
                "بلا تأكيد لا يُحذف شيء");
        phrase("בלי אישור שום דבר לא נמחק",
                "Without confirmation nothing is deleted",
                "بلا تأكيد لا يُحذف شيء");
        put("העותק נמחק: ",
                "The copy was deleted: ",
                "حُذفت النسخة: ");
        phrase("העותק נמחק: ",
                "The copy was deleted: ",
                "حُذفت النسخة: ");
        put("הסדר הקודם חזר",
                "The previous order is back",
                "عاد الترتيب السابق");
        phrase("הסדר הקודם חזר",
                "The previous order is back",
                "عاد الترتيب السابق");
        put("הכפילויות חזרו לרשימה",
                "The duplicates are back in the playlist",
                "عادت المكررات إلى القائمة");
        phrase("הכפילויות חזרו לרשימה",
                "The duplicates are back in the playlist",
                "عادت المكررات إلى القائمة");
        put(" שירים ל״",
                " songs to “",
                " أغانٍ إلى «");
        phrase(" שירים ל״",
                " songs to “",
                " أغانٍ إلى «");
        put("״ לתוך",
                "” into",
                "» في");
        phrase("״ לתוך",
                "” into",
                "» في");
        put("למחוק את ״",
                "Delete “",
                "حذف «");
        phrase("למחוק את ״",
                "Delete “",
                "حذف «");
        put("״? השירים עצמם לא יימחקו.",
                "”? The songs themselves will not be deleted.",
                "»؟ الأغاني نفسها لن تُحذف.");
        phrase("״? השירים עצמם לא יימחקו.",
                "”? The songs themselves will not be deleted.",
                "»؟ الأغاني نفسها لن تُحذف.");
        put("עוד רשימה אחת",
                "One more playlist",
                "قائمة أخرى واحدة");
        phrase("עוד רשימה אחת",
                "One more playlist",
                "قائمة أخرى واحدة");
        put("אפשרויות רשימה",
                "Playlist options",
                "خيارات القائمة");
        phrase("אפשרויות רשימה",
                "Playlist options",
                "خيارات القائمة");
        // UI60.7: הוספה לרשימה — מצב/יעד/סיבה
        put("דרכים מהשיר",
                "Ways from this song",
                "طرق من هذه الأغنية");
        phrase("דרכים מהשיר",
                "Ways from this song",
                "طرق من هذه الأغنية");
        put("רשימות קיימות",
                "Existing playlists",
                "القوائم الموجودة");
        phrase("רשימות קיימות",
                "Existing playlists",
                "القوائم الموجودة");
        put("עוד אין רשימות",
                "No playlists yet",
                "لا قوائم بعد");
        phrase("עוד אין רשימות",
                "No playlists yet",
                "لا قوائم بعد");
        put("רשימה אחת לבחירה",
                "One playlist to choose from",
                "قائمة واحدة للاختيار");
        phrase("רשימה אחת לבחירה",
                "One playlist to choose from",
                "قائمة واحدة للاختيار");
        put("השיר עוד לא בה",
                "The song is not in it yet",
                "الأغنية ليست فيها بعد");
        phrase("השיר עוד לא בה",
                "The song is not in it yet",
                "الأغنية ليست فيها بعد");
        put(" רשימות לבחירה",
                " playlists to choose from",
                " قوائم للاختيار");
        phrase(" רשימות לבחירה",
                " playlists to choose from",
                " قوائم للاختيار");
        put("השיר עוד לא באף אחת",
                "The song is in none of them yet",
                "الأغنية ليست في أي منها بعد");
        phrase("השיר עוד לא באף אחת",
                "The song is in none of them yet",
                "الأغنية ليست في أي منها بعد");
        put("השיר ברשימה היחידה ✓",
                "The song is in the only playlist ✓",
                "الأغنية في القائمة الوحيدة ✓");
        phrase("השיר ברשימה היחידה ✓",
                "The song is in the only playlist ✓",
                "الأغنية في القائمة الوحيدة ✓");
        put("השיר בכל ",
                "The song is in all ",
                "الأغنية في كل ");
        phrase("השיר בכל ",
                "The song is in all ",
                "الأغنية في كل ");
        put(" הרשימות ✓",
                " playlists ✓",
                " القوائم ✓");
        phrase(" הרשימות ✓",
                " playlists ✓",
                " القوائم ✓");
        put("השיר ב־",
                "The song is in ",
                "الأغنية في ");
        phrase("השיר ב־",
                "The song is in ",
                "الأغنية في ");
        put(" מתוך ",
                " of ",
                " من ");
        phrase(" מתוך ",
                " of ",
                " من ");
        put(" רשימות",
                " playlists",
                " قوائم");
        phrase(" רשימות",
                " playlists",
                " قوائم");
        put("באורח רשימות לא נשמרות",
                "In guest mode playlists are not saved",
                "في وضع الضيف لا تُحفظ القوائم");
        phrase("באורח רשימות לא נשמרות",
                "In guest mode playlists are not saved",
                "في وضع الضيف لا تُحفظ القوائم");
        put("＋ רשימה חדשה — הרשימה הראשונה, השיר יתווסף אליה",
                "＋ New playlist — the first one, the song will be added to it",
                "＋ قائمة جديدة — الأولى، وستُضاف الأغنية إليها");
        phrase("＋ רשימה חדשה — הרשימה הראשונה, השיר יתווסף אליה",
                "＋ New playlist — the first one, the song will be added to it",
                "＋ قائمة جديدة — الأولى، وستُضاف الأغنية إليها");
        put("＋ רשימה חדשה — יצירה והוספת השיר מיד",
                "＋ New playlist — create it and add the song right away",
                "＋ قائمة جديدة — إنشاؤها وإضافة الأغنية فورًا");
        phrase("＋ רשימה חדשה — יצירה והוספת השיר מיד",
                "＋ New playlist — create it and add the song right away",
                "＋ قائمة جديدة — إنشاؤها وإضافة الأغنية فورًا");
        put("▤ רשימה — השיר בפנים ✓",
                "▤ Playlist — the song is in it ✓",
                "▤ قائمة — الأغنية فيها ✓");
        phrase("▤ רשימה — השיר בפנים ✓",
                "▤ Playlist — the song is in it ✓",
                "▤ قائمة — الأغنية فيها ✓");
        put("▤ רשימה — הוספת השיר",
                "▤ Playlist — add the song",
                "▤ قائمة — إضافة الأغنية");
        phrase("▤ רשימה — הוספת השיר",
                "▤ Playlist — add the song",
                "▤ قائمة — إضافة الأغنية");
        put("כבר בפנים",
                "Already in it",
                "فيها بالفعل");
        phrase("כבר בפנים",
                "Already in it",
                "فيها بالفعل");
        put("השיר כבר ברשימה הזו",
                "The song is already in this playlist",
                "الأغنية في هذه القائمة بالفعل");
        phrase("השיר כבר ברשימה הזו",
                "The song is already in this playlist",
                "الأغنية في هذه القائمة بالفعل");
        put("אפשר לבחור רשימה אחרת או ליצור חדשה",
                "You can choose another playlist or create a new one",
                "يمكنك اختيار قائمة أخرى أو إنشاء جديدة");
        phrase("אפשר לבחור רשימה אחרת או ליצור חדשה",
                "You can choose another playlist or create a new one",
                "يمكنك اختيار قائمة أخرى أو إنشاء جديدة");
        put("הדיאלוג הזה נשאר פתוח מתחת",
                "This dialog stays open underneath",
                "يبقى هذا الحوار مفتوحًا في الأسفل");
        phrase("הדיאלוג הזה נשאר פתוח מתחת",
                "This dialog stays open underneath",
                "يبقى هذا الحوار مفتوحًا في الأسفل");
        put("השיר יתווסף לרשימה הזו",
                "The song will be added to this playlist",
                "ستُضاف الأغنية إلى هذه القائمة");
        phrase("השיר יתווסף לרשימה הזו",
                "The song will be added to this playlist",
                "ستُضاف الأغنية إلى هذه القائمة");
        put("אחרי ההוספה: ",
                "After adding: ",
                "بعد الإضافة: ");
        phrase("אחרי ההוספה: ",
                "After adding: ",
                "بعد الإضافة: ");
        put("הדיאלוג נשאר פתוח ואפשר להוסיף לעוד רשימה",
                "The dialog stays open and you can add it to another playlist",
                "يبقى الحوار مفتوحًا ويمكنك إضافتها إلى قائمة أخرى");
        phrase("הדיאלוג נשאר פתוח ואפשר להוסיף לעוד רשימה",
                "The dialog stays open and you can add it to another playlist",
                "يبقى الحوار مفتوحًا ويمكنك إضافتها إلى قائمة أخرى");
        put("עוד אין רשימות קיימות",
                "No existing playlists yet",
                "لا قوائم موجودة بعد");
        phrase("עוד אין רשימות קיימות",
                "No existing playlists yet",
                "لا قوائم موجودة بعد");
        put("אפשר ליצור אחת למעלה",
                "You can create one above",
                "يمكنك إنشاء واحدة في الأعلى");
        phrase("אפשר ליצור אחת למעלה",
                "You can create one above",
                "يمكنك إنشاء واحدة في الأعلى");
        put("השיר כבר בכל הרשימות",
                "The song is already in every playlist",
                "الأغنية في كل القوائم بالفعل");
        phrase("השיר כבר בכל הרשימות",
                "The song is already in every playlist",
                "الأغنية في كل القوائم بالفعل");
        put("אפשר ליצור רשימה חדשה למעלה",
                "You can create a new playlist above",
                "يمكنك إنشاء قائمة جديدة في الأعلى");
        phrase("אפשר ליצור רשימה חדשה למעלה",
                "You can create a new playlist above",
                "يمكنك إنشاء قائمة جديدة في الأعلى");
        put("הקשה על רשימה מוסיפה את השיר אליה",
                "Tapping a playlist adds the song to it",
                "الضغط على قائمة يضيف الأغنية إليها");
        phrase("הקשה על רשימה מוסיפה את השיר אליה",
                "Tapping a playlist adds the song to it",
                "الضغط على قائمة يضيف الأغنية إليها");
        put("קובץ שמע במכשיר",
                "An audio file on the device",
                "ملف صوتي على الجهاز");
        phrase("קובץ שמע במכשיר",
                "An audio file on the device",
                "ملف صوتي على الجهاز");
        put("הקובץ כבר לא במכשיר",
                "The file is no longer on the device",
                "الملف لم يعد على الجهاز");
        phrase("הקובץ כבר לא במכשיר",
                "The file is no longer on the device",
                "الملف لم يعد على الجهاز");
        put("מתנגן עכשיו",
                "Playing now",
                "يُشغَّل الآن");
        phrase("מתנגן עכשיו",
                "Playing now",
                "يُشغَّل الآن");
        put("לא מתנגן עכשיו",
                "Not playing now",
                "لا يُشغَّل الآن");
        phrase("לא מתנגן עכשיו",
                "Not playing now",
                "لا يُشغَّل الآن");
        put("באורח אי אפשר למחוק קבצים",
                "In guest mode files cannot be deleted",
                "في وضع الضيف لا يمكن حذف الملفات");
        phrase("באורח אי אפשר למחוק קבצים",
                "In guest mode files cannot be deleted",
                "في وضع الضيف لا يمكن حذف الملفات");
        put("שמור באפליקציה ✓",
                "Saved in the app ✓",
                "محفوظ في التطبيق ✓");
        phrase("שמור באפליקציה ✓",
                "Saved in the app ✓",
                "محفوظ في التطبيق ✓");
        put("כבר לא שמור באפליקציה",
                "No longer saved in the app",
                "لم يعد محفوظًا في التطبيق");
        phrase("כבר לא שמור באפליקציה",
                "No longer saved in the app",
                "لم يعد محفوظًا في التطبيق");
        put(" שורות תעתיק אופליין",
                " offline transliteration lines",
                " سطور نقل صوتي دون اتصال");
        phrase(" שורות תעתיק אופליין",
                " offline transliteration lines",
                " سطور نقل صوتي دون اتصال");
        put("בלי מילים שמורות עדיין",
                "No saved lyrics yet",
                "لا كلمات محفوظة بعد");
        phrase("בלי מילים שמורות עדיין",
                "No saved lyrics yet",
                "لا كلمات محفوظة بعد");
        put("באורח שמירות לא נשמרות",
                "In guest mode saves are not kept",
                "في وضع الضيف لا تُحفظ المحفوظات");
        phrase("באורח שמירות לא נשמרות",
                "In guest mode saves are not kept",
                "في وضع الضيف لا تُحفظ المحفوظات");
        put("▶ נגן קובץ — מתנגן עכשיו, הקשה מתחילה מההתחלה",
                "▶ Play file — playing now, tapping starts it over",
                "▶ تشغيل الملف — يُشغَّل الآن، والضغط يبدأ من البداية");
        phrase("▶ נגן קובץ — מתנגן עכשיו, הקשה מתחילה מההתחלה",
                "▶ Play file — playing now, tapping starts it over",
                "▶ تشغيل الملف — يُشغَّل الآن، والضغط يبدأ من البداية");
        put("▶ נגן קובץ — בלי רשת וגם במסך כבוי",
                "▶ Play file — no network, also with the screen off",
                "▶ تشغيل الملف — دون شبكة وأيضًا مع إطفاء الشاشة");
        phrase("▶ נגן קובץ — בלי רשת וגם במסך כבוי",
                "▶ Play file — no network, also with the screen off",
                "▶ تشغيل الملف — دون شبكة وأيضًا مع إطفاء الشاشة");
        put("✕ מחק קובץ — יימחק מהמכשיר",
                "✕ Delete file — it will be deleted from the device",
                "✕ حذف الملف — سيُحذف من الجهاز");
        phrase("✕ מחק קובץ — יימחק מהמכשיר",
                "✕ Delete file — it will be deleted from the device",
                "✕ حذف الملف — سيُحذف من الجهاز");
        put("✕ מחק קובץ — כבר נמחק",
                "✕ Delete file — already deleted",
                "✕ حذف الملف — حُذف بالفعل");
        phrase("✕ מחק קובץ — כבר נמחק",
                "✕ Delete file — already deleted",
                "✕ حذف الملف — حُذف بالفعل");
        put("▶ פתח שיר שמור — תעתיק בלי אינטרנט, ניגון דורש אינטרנט",
                "▶ Open saved song — transliteration offline, playback needs internet",
                "▶ فتح أغنية محفوظة — النقل دون اتصال، والتشغيل يحتاج إلى إنترنت");
        phrase("▶ פתח שיר שמור — תעתיק בלי אינטרנט, ניגון דורש אינטרנט",
                "▶ Open saved song — transliteration offline, playback needs internet",
                "▶ فتح أغنية محفوظة — النقل دون اتصال، والتشغيل يحتاج إلى إنترنت");
        put("✕ הסר שמירה — השיר ייצא מהשמורים",
                "✕ Remove save — the song will leave the saved list",
                "✕ إزالة الحفظ — ستخرج الأغنية من المحفوظة");
        phrase("✕ הסר שמירה — השיר ייצא מהשמורים",
                "✕ Remove save — the song will leave the saved list",
                "✕ إزالة الحفظ — ستخرج الأغنية من المحفوظة");
        put("✕ הסר שמירה — כבר הוסר",
                "✕ Remove save — already removed",
                "✕ إزالة الحفظ — أُزيل بالفعل");
        phrase("✕ הסר שמירה — כבר הוסר",
                "✕ Remove save — already removed",
                "✕ إزالة الحفظ — أُزيل بالفعل");
        put("▶ נגן מההתחלה",
                "▶ Play from the start",
                "▶ التشغيل من البداية");
        phrase("▶ נגן מההתחלה",
                "▶ Play from the start",
                "▶ التشغيل من البداية");
        put("▶ נגן קובץ",
                "▶ Play file",
                "▶ تشغيل الملف");
        phrase("▶ נגן קובץ",
                "▶ Play file",
                "▶ تشغيل الملف");
        put("✕ מחק קובץ",
                "✕ Delete file",
                "✕ حذف الملف");
        phrase("✕ מחק קובץ",
                "✕ Delete file",
                "✕ حذف الملف");
        put("▶ פתח שיר שמור",
                "▶ Open saved song",
                "▶ فتح أغنية محفوظة");
        phrase("▶ פתח שיר שמור",
                "▶ Open saved song",
                "▶ فتح أغنية محفوظة");
        put("✕ הסר שמירה",
                "✕ Remove save",
                "✕ إزالة الحفظ");
        phrase("✕ הסר שמירה",
                "✕ Remove save",
                "✕ إزالة الحفظ");
        put("במצב אורח אי אפשר למחוק קבצים",
                "In guest mode files cannot be deleted",
                "في وضع الضيف لا يمكن حذف الملفات");
        phrase("במצב אורח אי אפשר למחוק קבצים",
                "In guest mode files cannot be deleted",
                "في وضع الضيف لا يمكن حذف الملفات");
        put("במצב אורח שמירות לא נשמרות",
                "In guest mode saves are not kept",
                "في وضع الضيف لا تُحفظ المحفوظات");
        phrase("במצב אורח שמירות לא נשמרות",
                "In guest mode saves are not kept",
                "في وضع الضيف لا تُحفظ المحفوظات");
        put("השיר כבר לא שמור באפליקציה",
                "The song is no longer saved in the app",
                "الأغنية لم تعد محفوظة في التطبيق");
        phrase("השיר כבר לא שמור באפליקציה",
                "The song is no longer saved in the app",
                "الأغنية لم تعد محفوظة في التطبيق");
        put("פתיחה וניגון עובדים גם באורח",
                "Opening and playback work in guest mode too",
                "الفتح والتشغيل يعملان في وضع الضيف أيضًا");
        phrase("פתיחה וניגון עובדים גם באורח",
                "Opening and playback work in guest mode too",
                "الفتح والتشغيل يعملان في وضع الضيف أيضًا");
        put("הדיאלוג ייסגר והקובץ יתנגן מיד",
                "The dialog will close and the file will play right away",
                "سيُغلق الحوار وسيُشغَّل الملف فورًا");
        phrase("הדיאלוג ייסגר והקובץ יתנגן מיד",
                "The dialog will close and the file will play right away",
                "سيُغلق الحوار وسيُشغَّل الملف فورًا");
        put("בלי רשת וגם במסך כבוי",
                "No network, also with the screen off",
                "دون شبكة وأيضًا مع إطفاء الشاشة");
        phrase("בלי רשת וגם במסך כבוי",
                "No network, also with the screen off",
                "دون شبكة وأيضًا مع إطفاء الشاشة");
        put("ייפתח אישור מחיקה מעל הדיאלוג",
                "A delete confirmation will open above the dialog",
                "سيُفتح تأكيد حذف فوق الحوار");
        phrase("ייפתח אישור מחיקה מעל הדיאלוג",
                "A delete confirmation will open above the dialog",
                "سيُفتح تأكيد حذف فوق الحوار");
        put("הקובץ יימחק מהמכשיר רק אחרי אישור",
                "The file will be deleted from the device only after confirmation",
                "سيُحذف الملف من الجهاز فقط بعد التأكيد");
        phrase("הקובץ יימחק מהמכשיר רק אחרי אישור",
                "The file will be deleted from the device only after confirmation",
                "سيُحذف الملف من الجهاز فقط بعد التأكيد");
        put("אי אפשר לבטל מחיקה",
                "Deletion cannot be undone",
                "لا يمكن التراجع عن الحذف");
        phrase("אי אפשר לבטל מחיקה",
                "Deletion cannot be undone",
                "لا يمكن التراجع عن الحذف");
        put("הדיאלוג ייסגר והשיר ייפתח בנגן",
                "The dialog will close and the song will open in the player",
                "سيُغلق الحوار وستُفتح الأغنية في المشغّل");
        phrase("הדיאלוג ייסגר והשיר ייפתח בנגן",
                "The dialog will close and the song will open in the player",
                "سيُغلق الحوار وستُفتح الأغنية في المشغّل");
        put("מילים ותעתיק בלי אינטרנט",
                "Lyrics and transliteration offline",
                "الكلمات والنقل دون اتصال");
        phrase("מילים ותעתיק בלי אינטרנט",
                "Lyrics and transliteration offline",
                "الكلمات والنقل دون اتصال");
        put("הניגון עצמו דורש אינטרנט",
                "Playback itself needs internet",
                "التشغيل نفسه يحتاج إلى إنترنت");
        phrase("הניגון עצמו דורש אינטרנט",
                "Playback itself needs internet",
                "التشغيل نفسه يحتاج إلى إنترنت");
        put("השמירה תוסר מיד",
                "The save will be removed right away",
                "ستُزال المحفوظة فورًا");
        phrase("השמירה תוסר מיד",
                "The save will be removed right away",
                "ستُزال المحفوظة فورًا");
        put("אפשר לבטל מיד אחר כך",
                "You can undo right after",
                "يمكنك التراجع فورًا بعد ذلك");
        phrase("אפשר לבטל מיד אחר כך",
                "You can undo right after",
                "يمكنك التراجع فورًا بعد ذلك");
        put("הדיאלוג נשאר פתוח ומתעדכן",
                "The dialog stays open and updates",
                "يبقى الحوار مفتوحًا ويتحدّث");
        phrase("הדיאלוג נשאר פתוח ומתעדכן",
                "The dialog stays open and updates",
                "يبقى الحوار مفتوحًا ويتحدّث");
        put("⬇ שמור/קובץ מקומי",
                "⬇ Saved / local file",
                "⬇ محفوظ / ملف محلي");
        phrase("⬇ שמור/קובץ מקומי",
                "⬇ Saved / local file",
                "⬇ محفوظ / ملف محلي");
        put("דרכים מהשמירה",
                "Ways from this save",
                "طرق من هذا الحفظ");
        phrase("דרכים מהשמירה",
                "Ways from this save",
                "طرق من هذا الحفظ");
        put("דרכים מהקובץ",
                "Ways from this file",
                "طرق من هذا الملف");
        phrase("דרכים מהקובץ",
                "Ways from this file",
                "طرق من هذا الملف");
        put("הוסר מהשמורים באפליקציה",
                "Removed from the saved list in the app",
                "أُزيل من المحفوظة في التطبيق");
        phrase("הוסר מהשמורים באפליקציה",
                "Removed from the saved list in the app",
                "أُزيل من المحفوظة في التطبيق");
        put("הקובץ הזה", "This file", "هذا الملف");
        phrase("הקובץ הזה", "This file", "هذا الملف");
        put("יימחק מהמכשיר.", "will be deleted from the device.", "سيُحذف من الجهاز.");
        phrase("יימחק מהמכשיר.", "will be deleted from the device.", "سيُحذف من الجهاز.");
        phrase("רשימה ריקה",
                "Empty playlist",
                "قائمة فارغة");
        phrase("שיר אחד ברשימה",
                "One song in the playlist",
                "أغنية واحدة في القائمة");
        // UI60.9: בחירת יעד מיזוג רשימה
        put("רשימת המקור ריקה",
                "The source playlist is empty",
                "قائمة المصدر فارغة");
        phrase("רשימת המקור ריקה",
                "The source playlist is empty",
                "قائمة المصدر فارغة");
        put("שיר אחד במקור",
                "One song in the source",
                "أغنية واحدة في المصدر");
        phrase("שיר אחד במקור",
                "One song in the source",
                "أغنية واحدة في المصدر");
        put(" שירים במקור",
                " songs in the source",
                " أغانٍ في المصدر");
        phrase(" שירים במקור",
                " songs in the source",
                " أغانٍ في المصدر");
        put("אין רשימת יעד",
                "No target playlist",
                "لا قائمة هدف");
        phrase("אין רשימת יעד",
                "No target playlist",
                "لا قائمة هدف");
        put("רשימת יעד אחת לבחירה",
                "One target playlist to choose",
                "قائمة هدف واحدة للاختيار");
        phrase("רשימת יעד אחת לבחירה",
                "One target playlist to choose",
                "قائمة هدف واحدة للاختيار");
        put(" רשימות יעד לבחירה",
                " target playlists to choose",
                " قوائم هدف للاختيار");
        phrase(" רשימות יעד לבחירה",
                " target playlists to choose",
                " قوائم هدف للاختيار");
        put("רשימת המקור כבר לא קיימת",
                "The source playlist no longer exists",
                "قائمة المصدر لم تعد موجودة");
        phrase("רשימת המקור כבר לא קיימת",
                "The source playlist no longer exists",
                "قائمة المصدر لم تعد موجودة");
        put("באורח מיזוג לא נשמר",
                "As a guest, merging is not saved",
                "كضيف، الدمج لا يُحفظ");
        phrase("באורח מיזוג לא נשמר",
                "As a guest, merging is not saved",
                "كضيف، الدمج لا يُحفظ");
        put("לא יתווסף שיר",
                "No song will be added",
                "لن تُضاف أي أغنية");
        phrase("לא יתווסף שיר",
                "No song will be added",
                "لن تُضاف أي أغنية");
        put("יתווסף שיר אחד",
                "One song will be added",
                "ستُضاف أغنية واحدة");
        phrase("יתווסף שיר אחד",
                "One song will be added",
                "ستُضاف أغنية واحدة");
        put("יתווספו ",
                "Will add ",
                "ستُضاف ");
        phrase("יתווספו ",
                "Will add ",
                "ستُضاف ");
        put("אף שיר מהמקור עוד לא ביעד",
                "No source song is in the target yet",
                "لا أغنية من المصدر في الهدف بعد");
        phrase("אף שיר מהמקור עוד לא ביעד",
                "No source song is in the target yet",
                "لا أغنية من المصدر في الهدف بعد");
        put("שיר אחד מהמקור כבר ביעד",
                "One source song is already in the target",
                "أغنية واحدة من المصدر في الهدف أصلًا");
        phrase("שיר אחד מהמקור כבר ביעד",
                "One source song is already in the target",
                "أغنية واحدة من المصدر في الهدف أصلًا");
        put(" שירים מהמקור כבר ביעד",
                " source songs are already in the target",
                " أغانٍ من المصدر في الهدف أصلًا");
        phrase(" שירים מהמקור כבר ביעד",
                " source songs are already in the target",
                " أغانٍ من المصدر في الهدف أصلًا");
        put("לא נוסף שיר",
                "No song was added",
                "لم تُضف أي أغنية");
        phrase("לא נוסף שיר",
                "No song was added",
                "لم تُضف أي أغنية");
        put("נוסף שיר אחד",
                "One song was added",
                "أُضيفت أغنية واحدة");
        phrase("נוסף שיר אחד",
                "One song was added",
                "أُضيفت أغنية واحدة");
        put("נוספו ",
                "Added ",
                "أُضيفت ");
        phrase("נוספו ",
                "Added ",
                "أُضيفت ");
        put("✓ מוזג לכאן — ",
                "✓ Merged here — ",
                "✓ دُمج هنا — ");
        phrase("✓ מוזג לכאן — ",
                "✓ Merged here — ",
                "✓ دُمج هنا — ");
        put(" · הקשה מבטלת את המיזוג",
                " · tap to undo the merge",
                " · اضغط للتراجع عن الدمج");
        phrase(" · הקשה מבטלת את המיזוג",
                " · tap to undo the merge",
                " · اضغط للتراجع عن الدمج");
        put("▤ רשימת יעד ריקה — ",
                "▤ Empty target playlist — ",
                "▤ قائمة هدف فارغة — ");
        phrase("▤ רשימת יעד ריקה — ",
                "▤ Empty target playlist — ",
                "▤ قائمة هدف فارغة — ");
        put("▤ רשימת יעד — המקור ריק",
                "▤ Target playlist — the source is empty",
                "▤ قائمة هدف — المصدر فارغ");
        phrase("▤ רשימת יעד — המקור ריק",
                "▤ Target playlist — the source is empty",
                "▤ قائمة هدف — المصدر فارغ");
        put("▤ רשימת יעד — כל שירי המקור כבר ביעד ✓",
                "▤ Target playlist — all source songs are already in the target ✓",
                "▤ قائمة هدف — كل أغاني المصدر في الهدف أصلًا ✓");
        phrase("▤ רשימת יעד — כל שירי המקור כבר ביעד ✓",
                "▤ Target playlist — all source songs are already in the target ✓",
                "▤ قائمة هدف — كل أغاني المصدر في الهدف أصلًا ✓");
        put("▤ רשימת יעד — ",
                "▤ Target playlist — ",
                "▤ قائمة هدف — ");
        phrase("▤ רשימת יעד — ",
                "▤ Target playlist — ",
                "▤ قائمة هدف — ");
        put("יעד ריק",
                "Empty target",
                "هدف فارغ");
        phrase("יעד ריק",
                "Empty target",
                "هدف فارغ");
        put(" · הקשה מבטלת",
                " · tap to undo",
                " · اضغط للتراجع");
        phrase(" · הקשה מבטלת",
                " · tap to undo",
                " · اضغط للتراجع");
        put("כבר הכול ביעד ✓",
                "Everything is already in the target ✓",
                "الكل في الهدف أصلًا ✓");
        phrase("כבר הכול ביעד ✓",
                "Everything is already in the target ✓",
                "الكل في الهدف أصلًا ✓");
        put("המקור ריק",
                "The source is empty",
                "المصدر فارغ");
        phrase("המקור ריק",
                "The source is empty",
                "المصدر فارغ");
        put("רשימת המקור ריקה, אין מה למזג",
                "The source playlist is empty, nothing to merge",
                "قائمة المصدر فارغة، لا شيء للدمج");
        phrase("רשימת המקור ריקה, אין מה למזג",
                "The source playlist is empty, nothing to merge",
                "قائمة المصدر فارغة، لا شيء للدمج");
        put("כל שירי המקור כבר ביעד",
                "All source songs are already in the target",
                "كل أغاني المصدر في الهدف أصلًا");
        phrase("כל שירי המקור כבר ביעד",
                "All source songs are already in the target",
                "كل أغاني المصدر في الهدف أصلًا");
        put("אפשר לבחור יעד אחר",
                "You can choose another target",
                "يمكنك اختيار هدف آخر");
        phrase("אפשר לבחור יעד אחר",
                "You can choose another target",
                "يمكنك اختيار هدف آخر");
        put("הקשה מבטלת את המיזוג",
                "Tap to undo the merge",
                "اضغط للتراجع عن الدمج");
        phrase("הקשה מבטלת את המיזוג",
                "Tap to undo the merge",
                "اضغط للتراجع عن الدمج");
        put("היעד יחזור למצב שלפני המיזוג: ",
                "The target will return to how it was before the merge: ",
                "سيعود الهدف إلى ما كان عليه قبل الدمج: ");
        phrase("היעד יחזור למצב שלפני המיזוג: ",
                "The target will return to how it was before the merge: ",
                "سيعود الهدف إلى ما كان عليه قبل الدمج: ");
        put("יש שירים חדשים במקור מאז המיזוג",
                "There are new songs in the source since the merge",
                "هناك أغانٍ جديدة في المصدر منذ الدمج");
        phrase("יש שירים חדשים במקור מאז המיזוג",
                "There are new songs in the source since the merge",
                "هناك أغانٍ جديدة في المصدر منذ الدمج");
        put("אחרי הביטול אפשר למזג שוב",
                "After undoing you can merge again",
                "بعد التراجع يمكنك الدمج مجددًا");
        phrase("אחרי הביטול אפשר למזג שוב",
                "After undoing you can merge again",
                "بعد التراجع يمكنك الدمج مجددًا");
        put("יתווסף שיר אחד ליעד",
                "One song will be added to the target",
                "ستُضاف أغنية واحدة إلى الهدف");
        phrase("יתווסף שיר אחד ליעד",
                "One song will be added to the target",
                "ستُضاف أغنية واحدة إلى الهدف");
        put(" שירים ליעד",
                " songs to the target",
                " أغانٍ إلى الهدف");
        phrase(" שירים ליעד",
                " songs to the target",
                " أغانٍ إلى الهدف");
        put(" ולא יוכפלו",
                " and will not be duplicated",
                " ولن تُكرَّر");
        phrase(" ולא יוכפלו",
                " and will not be duplicated",
                " ولن تُكرَّر");
        put("היעד ריק עכשיו",
                "The target is empty now",
                "الهدف فارغ الآن");
        phrase("היעד ריק עכשיו",
                "The target is empty now",
                "الهدف فارغ الآن");
        put("אחרי המיזוג: ",
                "After the merge: ",
                "بعد الدمج: ");
        phrase("אחרי המיזוג: ",
                "After the merge: ",
                "بعد الدمج: ");
        put("הדיאלוג נשאר פתוח ואפשר לבטל מיד כאן",
                "The dialog stays open and you can undo right here",
                "يبقى الحوار مفتوحًا ويمكنك التراجع هنا فورًا");
        phrase("הדיאלוג נשאר פתוח ואפשר לבטל מיד כאן",
                "The dialog stays open and you can undo right here",
                "يبقى الحوار مفتوحًا ويمكنك التراجع هنا فورًا");
        put("אפשר לסגור את הדיאלוג",
                "You can close the dialog",
                "يمكنك إغلاق الحوار");
        phrase("אפשר לסגור את הדיאלוג",
                "You can close the dialog",
                "يمكنك إغلاق الحوار");
        put("רשימת יעד אחת",
                "One target playlist",
                "قائمة هدف واحدة");
        phrase("רשימת יעד אחת",
                "One target playlist",
                "قائمة هدف واحدة");
        put(" רשימות יעד",
                " target playlists",
                " قوائم هدف");
        phrase(" רשימות יעד",
                " target playlists",
                " قوائم هدف");
        put("הקשה על יעד ממזגת אליו בלי כפילויות",
                "Tap a target to merge into it without duplicates",
                "اضغط على هدف للدمج فيه دون تكرار");
        phrase("הקשה על יעד ממזגת אליו בלי כפילויות",
                "Tap a target to merge into it without duplicates",
                "اضغط على هدف للدمج فيه دون تكرار");
        put("▤ מיזוג רשימה",
                "▤ Merge playlist",
                "▤ دمج قائمة");
        phrase("▤ מיזוג רשימה",
                "▤ Merge playlist",
                "▤ دمج قائمة");
        put("רשימת המקור והשיר הראשון",
                "Source playlist and first song",
                "قائمة المصدر والأغنية الأولى");
        phrase("רשימת המקור והשיר הראשון",
                "Source playlist and first song",
                "قائمة المصدر والأغنية الأولى");
        put("רשימות יעד",
                "Target playlists",
                "قوائم الهدف");
        phrase("רשימות יעד",
                "Target playlists",
                "قوائم الهدف");
        put("המיזוג בוטל: ״",
                "Merge undone: \"",
                "تم التراجع عن الدمج: \"");
        phrase("המיזוג בוטל: ״",
                "Merge undone: \"",
                "تم التراجع عن الدمج: \"");
        put("״ חזרה למצב שלפני המיזוג",
                "\" is back to how it was before the merge",
                "\" عادت إلى ما كانت عليه قبل الدمج");
        phrase("״ חזרה למצב שלפני המיזוג",
                "\" is back to how it was before the merge",
                "\" عادت إلى ما كانت عليه قبل الدمج");
        put(" שירים ל״",
                " songs to \"",
                " أغانٍ إلى \"");
        phrase(" שירים ל״",
                " songs to \"",
                " أغانٍ إلى \"");
        put("הקשה מבטלת",
                "Tap to undo",
                "اضغط للتراجع");
        phrase("הקשה מבטלת",
                "Tap to undo",
                "اضغط للتراجع");
        // UI61.0: מיון תוצאות וספרייה
        put("רלוונטיות",
                "Relevance",
                "الصلة");
        phrase("רלוונטיות",
                "Relevance",
                "الصلة");
        put("קצר קודם",
                "Shortest first",
                "الأقصر أولًا");
        phrase("קצר קודם",
                "Shortest first",
                "الأقصر أولًا");
        put("ארוך קודם",
                "Longest first",
                "الأطول أولًا");
        phrase("ארוך קודם",
                "Longest first",
                "الأطول أولًا");
        put("אין תוצאות כרגע",
                "No results right now",
                "لا نتائج الآن");
        phrase("אין תוצאות כרגע",
                "No results right now",
                "لا نتائج الآن");
        put("תוצאה אחת",
                "One result",
                "نتيجة واحدة");
        phrase("תוצאה אחת",
                "One result",
                "نتيجة واحدة");
        put("אין שירים כרגע",
                "No songs right now",
                "لا أغانٍ الآن");
        phrase("אין שירים כרגע",
                "No songs right now",
                "لا أغانٍ الآن");
        put("שיר אחד",
                "One song",
                "أغنية واحدة");
        phrase("שיר אחד",
                "One song",
                "أغنية واحدة");
        put("אין רשימות השמעה כרגע",
                "No playlists right now",
                "لا قوائم تشغيل الآن");
        phrase("אין רשימות השמעה כרגע",
                "No playlists right now",
                "لا قوائم تشغيل الآن");
        put("רשימת השמעה אחת",
                "One playlist",
                "قائمة تشغيل واحدة");
        phrase("רשימת השמעה אחת",
                "One playlist",
                "قائمة تشغيل واحدة");
        put(" רשימות השמעה",
                " playlists",
                " قوائم تشغيل");
        phrase(" רשימות השמעה",
                " playlists",
                " قوائم تشغيل");
        put("המיון מסדר שירים בתוך כל רשימה",
                "Sorting orders the songs inside each playlist",
                "الترتيب يرتّب الأغاني داخل كل قائمة");
        phrase("המיון מסדר שירים בתוך כל רשימה",
                "Sorting orders the songs inside each playlist",
                "الترتيب يرتّب الأغاني داخل كل قائمة");
        put("מיון נוכחי: ",
                "Current sort: ",
                "الترتيب الحالي: ");
        phrase("מיון נוכחי: ",
                "Current sort: ",
                "الترتيب الحالي: ");
        put("המיון הקודם: ",
                "Previous sort: ",
                "الترتيب السابق: ");
        phrase("המיון הקודם: ",
                "Previous sort: ",
                "الترتيب السابق: ");
        put("אפשר לחזור למיון הקודם כאן",
                "You can return to the previous sort here",
                "يمكنك العودة إلى الترتيب السابق هنا");
        phrase("אפשר לחזור למיון הקודם כאן",
                "You can return to the previous sort here",
                "يمكنك العودة إلى الترتيب السابق هنا");
        put("מסנן הגרסה הקצרה קובע את הסדר עכשיו",
                "The short-version filter sets the order right now",
                "مرشّح النسخة القصيرة يحدّد الترتيب الآن");
        phrase("מסנן הגרסה הקצרה קובע את הסדר עכשיו",
                "The short-version filter sets the order right now",
                "مرشّح النسخة القصيرة يحدّد الترتيب الآن");
        put("מהספרייה שלך נשאר למעלה בלי מיון",
                "Songs from your library stay on top, unsorted",
                "أغاني مكتبتك تبقى في الأعلى دون ترتيب");
        phrase("מהספרייה שלך נשאר למעלה בלי מיון",
                "Songs from your library stay on top, unsorted",
                "أغاني مكتبتك تبقى في الأعلى دون ترتيب");
        put("אין מה למיין",
                "Nothing to sort",
                "لا شيء لترتيبه");
        phrase("אין מה למיין",
                "Nothing to sort",
                "لا شيء لترتيبه");
        put("הראשון עכשיו",
                "First right now",
                "الأول الآن");
        phrase("הראשון עכשיו",
                "First right now",
                "الأول الآن");
        put("ראשון עכשיו: ",
                "First right now: ",
                "الأول الآن: ");
        phrase("ראשון עכשיו: ",
                "First right now: ",
                "الأول الآن: ");
        put("פתח רשימה כדי לראות את הראשון",
                "Open a playlist to see the first song",
                "افتح قائمة لرؤية الأغنية الأولى");
        phrase("פתח רשימה כדי לראות את הראשון",
                "Open a playlist to see the first song",
                "افتح قائمة لرؤية الأغنية الأولى");
        put("אין תוצאות, אין מה למיין",
                "No results, nothing to sort",
                "لا نتائج، لا شيء لترتيبه");
        phrase("אין תוצאות, אין מה למיין",
                "No results, nothing to sort",
                "لا نتائج، لا شيء لترتيبه");
        put("תוצאה אחת, אין מה למיין",
                "One result, nothing to sort",
                "نتيجة واحدة، لا شيء لترتيبها");
        phrase("תוצאה אחת, אין מה למיין",
                "One result, nothing to sort",
                "نتيجة واحدة، لا شيء لترتيبها");
        put("אין שירים, אין מה למיין",
                "No songs, nothing to sort",
                "لا أغانٍ، لا شيء لترتيبها");
        phrase("אין שירים, אין מה למיין",
                "No songs, nothing to sort",
                "لا أغانٍ، لا شيء لترتيبها");
        put("שיר אחד, אין מה למיין",
                "One song, nothing to sort",
                "أغنية واحدة، لا شيء لترتيبها");
        phrase("שיר אחד, אין מה למיין",
                "One song, nothing to sort",
                "أغنية واحدة، لا شيء لترتيبها");
        put("אין רשימות השמעה, אין מה למיין",
                "No playlists, nothing to sort",
                "لا قوائم تشغيل، لا شيء لترتيبه");
        phrase("אין רשימות השמעה, אין מה למיין",
                "No playlists, nothing to sort",
                "لا قوائم تشغيل، لا شيء لترتيبه");
        put(" — המיון הנוכחי",
                " — current sort",
                " — الترتيب الحالي");
        phrase(" — המיון הנוכחי",
                " — current sort",
                " — الترتيب الحالي");
        put(" — הסדר לא ישתנה",
                " — the order will not change",
                " — لن يتغيّر الترتيب");
        phrase(" — הסדר לא ישתנה",
                " — the order will not change",
                " — لن يتغيّر الترتيب");
        put(" — לא זמין כרגע",
                " — not available now",
                " — غير متاح الآن");
        phrase(" — לא זמין כרגע",
                " — not available now",
                " — غير متاح الآن");
        put("המיון הנוכחי ✓",
                "Current sort ✓",
                "الترتيب الحالي ✓");
        phrase("המיון הנוכחי ✓",
                "Current sort ✓",
                "الترتيب الحالي ✓");
        put("הסדר לא ישתנה",
                "The order will not change",
                "لن يتغيّر الترتيب");
        phrase("הסדר לא ישתנה",
                "The order will not change",
                "لن يتغيّر الترتيب");
        put("בתוך כל רשימה",
                "Inside each playlist",
                "داخل كل قائمة");
        phrase("בתוך כל רשימה",
                "Inside each playlist",
                "داخل كل قائمة");
        put("הראשון ישתנה",
                "The first song will change",
                "ستتغيّر الأغنية الأولى");
        phrase("הראשון ישתנה",
                "The first song will change",
                "ستتغيّر الأغنية الأولى");
        put("הראשון נשאר, הסדר משתנה",
                "The first song stays, the order changes",
                "تبقى الأغنية الأولى ويتغيّر الترتيب");
        phrase("הראשון נשאר, הסדר משתנה",
                "The first song stays, the order changes",
                "تبقى الأغنية الأولى ويتغيّر الترتيب");
        put("זה המיון הנוכחי ✓",
                "This is the current sort ✓",
                "هذا هو الترتيب الحالي ✓");
        phrase("זה המיון הנוכחי ✓",
                "This is the current sort ✓",
                "هذا هو الترتيب الحالي ✓");
        put("הקשה עליו לא משנה את הסדר",
                "Tapping it does not change the order",
                "الضغط عليه لا يغيّر الترتيب");
        phrase("הקשה עליו לא משנה את הסדר",
                "Tapping it does not change the order",
                "الضغط عليه لا يغيّر الترتيب");
        put("הסדר ייראה בפתיחת רשימה",
                "The order will show when you open a playlist",
                "سيظهر الترتيب عند فتح قائمة");
        phrase("הסדר ייראה בפתיחת רשימה",
                "The order will show when you open a playlist",
                "سيظهر الترتيب عند فتح قائمة");
        put("הסדר לא ישתנה עכשיו",
                "The order will not change right now",
                "لن يتغيّر الترتيب الآن");
        phrase("הסדר לא ישתנה עכשיו",
                "The order will not change right now",
                "لن يتغيّر الترتيب الآن");
        put("הבחירה תחול כשהמסנן ישתנה",
                "The choice will apply when the filter changes",
                "سيُطبَّق الاختيار عند تغيير المرشّح");
        phrase("הבחירה תחול כשהמסנן ישתנה",
                "The choice will apply when the filter changes",
                "سيُطبَّق الاختيار عند تغيير المرشّح");
        put("ראשון יישאר: ",
                "First will stay: ",
                "سيبقى الأول: ");
        phrase("ראשון יישאר: ",
                "First will stay: ",
                "سيبقى الأول: ");
        put("הבחירה תישמר",
                "The choice will be kept",
                "سيُحفَظ الاختيار");
        phrase("הבחירה תישמר",
                "The choice will be kept",
                "سيُحفَظ الاختيار");
        put("ראשון יהיה: ",
                "First will be: ",
                "سيكون الأول: ");
        phrase("ראשון יהיה: ",
                "First will be: ",
                "سيكون الأول: ");
        put("הראשון לא משתנה, שאר הסדר משתנה",
                "The first song does not change, the rest of the order does",
                "لا تتغيّر الأغنية الأولى ويتغيّر باقي الترتيب");
        phrase("הראשון לא משתנה, שאר הסדר משתנה",
                "The first song does not change, the rest of the order does",
                "لا تتغيّر الأغنية الأولى ويتغيّر باقي الترتيب");
        put("הסדר ישתנה מיד",
                "The order will change right away",
                "سيتغيّر الترتيب فورًا");
        phrase("הסדר ישתנה מיד",
                "The order will change right away",
                "سيتغيّر الترتيب فورًا");
        put("הדיאלוג נשאר פתוח ואפשר לחזור למיון הקודם כאן",
                "The dialog stays open and you can return to the previous sort here",
                "يبقى الحوار مفتوحًا ويمكنك العودة إلى الترتيب السابق هنا");
        phrase("הדיאלוג נשאר פתוח ואפשר לחזור למיון הקודם כאן",
                "The dialog stays open and you can return to the previous sort here",
                "يبقى الحوار مفتوحًا ويمكنك العودة إلى الترتيب السابق هنا");
        put("אפשרויות מיון",
                "Sort options",
                "خيارات الترتيب");
        phrase("אפשרויות מיון",
                "Sort options",
                "خيارات الترتيب");
        put("הקשה על מיון מסדרת מיד",
                "Tap a sort to reorder right away",
                "اضغط على ترتيب لإعادة الترتيب فورًا");
        phrase("הקשה על מיון מסדרת מיד",
                "Tap a sort to reorder right away",
                "اضغط على ترتيب لإعادة الترتيب فورًا");
        put("↩ חזרה למיון הקודם: ",
                "↩ Back to the previous sort: ",
                "↩ العودة إلى الترتيب السابق: ");
        phrase("↩ חזרה למיון הקודם: ",
                "↩ Back to the previous sort: ",
                "↩ العودة إلى الترتيب السابق: ");
        put("הסדר יחזור למיון הקודם",
                "The order will return to the previous sort",
                "سيعود الترتيب إلى الترتيب السابق");
        phrase("הסדר יחזור למיון הקודם",
                "The order will return to the previous sort",
                "سيعود الترتيب إلى الترتيب السابق");
        put("המיון עכשיו: ",
                "Sort now: ",
                "الترتيب الآن: ");
        phrase("המיון עכשיו: ",
                "Sort now: ",
                "الترتيب الآن: ");
        put("ראשון: ",
                "First: ",
                "الأول: ");
        phrase("ראשון: ",
                "First: ",
                "الأول: ");
        put("הסדר לא השתנה",
                "The order did not change",
                "لم يتغيّر الترتيب");
        phrase("הסדר לא השתנה",
                "The order did not change",
                "لم يتغيّر الترتيب");
        put("זה כבר המיון הנוכחי",
                "This is already the current sort",
                "هذا هو الترتيب الحالي أصلًا");
        phrase("זה כבר המיון הנוכחי",
                "This is already the current sort",
                "هذا هو الترتيب الحالي أصلًا");
        put("ראשון בתוצאות: ",
                "First in the results: ",
                "الأول في النتائج: ");
        phrase("ראשון בתוצאות: ",
                "First in the results: ",
                "الأول في النتائج: ");
        put("ראשון בתוצאות עכשיו: ",
                "First in the results right now: ",
                "الأول في النتائج الآن: ");
        phrase("ראשון בתוצאות עכשיו: ",
                "First in the results right now: ",
                "الأول في النتائج الآن: ");
        put("ראשון בתוצאות יישאר: ",
                "First in the results will stay: ",
                "سيبقى الأول في النتائج: ");
        phrase("ראשון בתוצאות יישאר: ",
                "First in the results will stay: ",
                "سيبقى الأول في النتائج: ");
        put("ראשון בתוצאות יהיה: ",
                "First in the results will be: ",
                "سيكون الأول في النتائج: ");
        phrase("ראשון בתוצאות יהיה: ",
                "First in the results will be: ",
                "سيكون الأول في النتائج: ");
        // UI61.1: דיאלוג בחירה בהגדרות
        put("הערך הנוכחי: ",
                "Current value: ",
                "القيمة الحالية: ");
        phrase("הערך הנוכחי: ",
                "Current value: ",
                "القيمة الحالية: ");
        put("הערך הקודם: ",
                "Previous value: ",
                "القيمة السابقة: ");
        phrase("הערך הקודם: ",
                "Previous value: ",
                "القيمة السابقة: ");
        put("אפשר לחזור לערך הקודם כאן",
                "You can return to the previous value here",
                "يمكنك العودة إلى القيمة السابقة هنا");
        phrase("אפשר לחזור לערך הקודם כאן",
                "You can return to the previous value here",
                "يمكنك العودة إلى القيمة السابقة هنا");
        put("הערך עכשיו",
                "Value right now",
                "القيمة الآن");
        phrase("הערך עכשיו",
                "Value right now",
                "القيمة الآن");
        put("הערך עכשיו: ",
                "Value now: ",
                "القيمة الآن: ");
        phrase("הערך עכשיו: ",
                "Value now: ",
                "القيمة الآن: ");
        put("אפשרויות",
                "Options",
                "الخيارات");
        phrase("אפשרויות",
                "Options",
                "الخيارات");
        put(" אפשרויות",
                " options",
                " خيارات");
        phrase(" אפשרויות",
                " options",
                " خيارات");
        put("אפשרות אחת",
                "One option",
                "خيار واحد");
        phrase("אפשרות אחת",
                "One option",
                "خيار واحد");
        put("הקשה על אפשרות מחילה מיד",
                "Tap an option to apply it right away",
                "اضغط على خيار لتطبيقه فورًا");
        phrase("הקשה על אפשרות מחילה מיד",
                "Tap an option to apply it right away",
                "اضغط على خيار لتطبيقه فورًا");
        put(" — הערך הנוכחי",
                " — current value",
                " — القيمة الحالية");
        phrase(" — הערך הנוכחי",
                " — current value",
                " — القيمة الحالية");
        put("הערך הנוכחי ✓",
                "Current value ✓",
                "القيمة الحالية ✓");
        phrase("הערך הנוכחי ✓",
                "Current value ✓",
                "القيمة الحالية ✓");
        put("הקשה מחילה מיד",
                "Tap to apply right away",
                "اضغط للتطبيق فورًا");
        phrase("הקשה מחילה מיד",
                "Tap to apply right away",
                "اضغط للتطبيق فورًا");
        put("זה הערך הנוכחי ✓",
                "This is the current value ✓",
                "هذه هي القيمة الحالية ✓");
        phrase("זה הערך הנוכחי ✓",
                "This is the current value ✓",
                "هذه هي القيمة الحالية ✓");
        put("הקשה עליו לא משנה כלום",
                "Tapping it changes nothing",
                "الضغط عليه لا يغيّر شيئًا");
        phrase("הקשה עליו לא משנה כלום",
                "Tapping it changes nothing",
                "الضغط عليه لا يغيّر شيئًا");
        put("עכשיו: ",
                "Now: ",
                "الآن: ");
        phrase("עכשיו: ",
                "Now: ",
                "الآن: ");
        put("הערך יהיה: ",
                "The value will be: ",
                "ستكون القيمة: ");
        phrase("הערך יהיה: ",
                "The value will be: ",
                "ستكون القيمة: ");
        put("הדיאלוג נשאר פתוח ואפשר לחזור לערך הקודם כאן",
                "The dialog stays open and you can return to the previous value here",
                "يبقى الحوار مفتوحًا ويمكنك العودة إلى القيمة السابقة هنا");
        phrase("הדיאלוג נשאר פתוח ואפשר לחזור לערך הקודם כאן",
                "The dialog stays open and you can return to the previous value here",
                "يبقى الحوار مفتوحًا ويمكنك العودة إلى القيمة السابقة هنا");
        put("↩ חזרה לערך הקודם: ",
                "↩ Back to the previous value: ",
                "↩ العودة إلى القيمة السابقة: ");
        phrase("↩ חזרה לערך הקודם: ",
                "↩ Back to the previous value: ",
                "↩ العودة إلى القيمة السابقة: ");
        put("זה כבר הערך הנוכחי",
                "This is already the current value",
                "هذه هي القيمة الحالية أصلًا");
        phrase("זה כבר הערך הנוכחי",
                "This is already the current value",
                "هذه هي القيمة الحالية أصلًا");
        // UI61.3: דיאלוג שורה בלחיצה ארוכה בנגן
        put("השורה הזו", "This line", "هذا السطر");
        phrase("השורה הזו", "This line", "هذا السطر");
        put("פעולות לשורה", "Actions for this line",
                "إجراءات لهذا السطر");
        phrase("פעולות לשורה", "Actions for this line",
                "إجراءات لهذا السطر");
        put("העתקה ולולאה נשארות בדיאלוג",
                "Copy and loop stay in the dialog",
                "النسخ والتكرار يبقيان في الحوار");
        phrase("העתקה ולולאה נשארות בדיאלוג",
                "Copy and loop stay in the dialog",
                "النسخ والتكرار يبقيان في الحوار");
        put("מילים בשורה", "Words in this line",
                "كلمات في هذا السطر");
        phrase("מילים בשורה", "Words in this line",
                "كلمات في هذا السطر");
        put("לולאה פעילה על שורה זו",
                "Loop is on for this line",
                "التكرار يعمل على هذا السطر");
        phrase("לולאה פעילה על שורה זו",
                "Loop is on for this line",
                "التكرار يعمل على هذا السطر");
        phrase("לולאה כבויה", "Loop off",
                "التكرار متوقف");
        put("מילים מוסתרות לתרגול",
                "Words hidden for practice",
                "الكلمات مخفية للتدرب");
        phrase("מילים מוסתרות לתרגול",
                "Words hidden for practice",
                "الكلمات مخفية للتدرب");
        put("אין מילים ערביות בשורה זו",
                "No Arabic words in this line",
                "لا كلمات عربية في هذا السطر");
        phrase("אין מילים ערביות בשורה זו",
                "No Arabic words in this line",
                "لا كلمات عربية في هذا السطر");
        put("מילה ערבית אחת", "One Arabic word",
                "كلمة عربية واحدة");
        phrase("מילה ערבית אחת", "One Arabic word",
                "كلمة عربية واحدة");
        phrase(" מילים ערביות", " Arabic words",
                " كلمات عربية");
        phrase("עמוד ", "Page ", "صفحة ");
        put("השורה הועתקה ✓", "The line was copied ✓",
                "نُسخ السطر ✓");
        phrase("השורה הועתקה ✓",
                "The line was copied ✓", "نُسخ السطر ✓");
        phrase("שורה מוסתרת לתרגול",
                "Line hidden for practice",
                "سطر مخفي للتدرب");
        put("אין טקסט בשורה זו",
                "No text in this line",
                "لا نص في هذا السطر");
        phrase("אין טקסט בשורה זו",
                "No text in this line",
                "لا نص في هذا السطر");
        put("בתרגול מוסתר לא מעתיקים ולא מגלים את השורה",
                "In hidden practice the line is not copied or revealed",
                "في التدرب المخفي لا يُنسخ السطر ولا يُكشف");
        phrase("בתרגול מוסתר לא מעתיקים ולא מגלים את השורה",
                "In hidden practice the line is not copied or revealed",
                "في التدرب المخفي لا يُنسخ السطر ولا يُكشف");
        put("אין תעתיק להעתיק והערבית לא מוצגת",
                "No transliteration to copy and the Arabic is not shown",
                "لا نقل صوتي للنسخ والعربية غير معروضة");
        phrase("אין תעתיק להעתיק והערבית לא מוצגת",
                "No transliteration to copy and the Arabic is not shown",
                "لا نقل صوتي للنسخ والعربية غير معروضة");
        put("אין מה להעתיק בשורה זו",
                "Nothing to copy in this line",
                "لا شيء للنسخ في هذا السطر");
        phrase("אין מה להעתיק בשורה זו",
                "Nothing to copy in this line",
                "لا شيء للنسخ في هذا السطر");
        phrase("⧉ העתק שורה", "⧉ Copy line",
                "⧉ انسخ السطر");
        put("✓ השורה הועתקה", "✓ The line was copied",
                "✓ نُسخ السطر");
        phrase("✓ השורה הועתקה", "✓ The line was copied",
                "✓ نُسخ السطر");
        put("הקשה מעתיקה", "Tap to copy",
                "اضغط للنسخ");
        phrase("הקשה מעתיקה", "Tap to copy",
                "اضغط للنسخ");
        put("הועתקה ✓", "Copied ✓", "نُسخت ✓");
        phrase("הועתקה ✓", "Copied ✓", "نُسخت ✓");
        phrase("לא זמין כרגע", "Not available now",
                "غير متاح الآن");
        put("יועתק: ", "Will copy: ", "سيُنسخ: ");
        phrase("יועתק: ", "Will copy: ", "سيُنسخ: ");
        put("הקשה מעתיקה שוב", "Tap to copy again",
                "اضغط للنسخ مرة أخرى");
        phrase("הקשה מעתיקה שוב", "Tap to copy again",
                "اضغط للنسخ مرة أخرى");
        put("הקשה מסבירה בלי לסגור",
                "Tap explains without closing",
                "الضغط يشرح دون إغلاق");
        phrase("הקשה מסבירה בלי לסגור",
                "Tap explains without closing",
                "الضغط يشرح دون إغلاق");
        phrase("↻ כבה לולאה על שורה זו",
                "↻ Turn off loop on this line",
                "↻ أوقف التكرار على هذا السطر");
        put("↻ העבר לולאה לשורה זו",
                "↻ Move the loop to this line",
                "↻ انقل التكرار إلى هذا السطر");
        phrase("↻ העבר לולאה לשורה זו",
                "↻ Move the loop to this line",
                "↻ انقل التكرار إلى هذا السطر");
        phrase("↻ לולאה על שורה זו",
                "↻ Loop on this line",
                "↻ تكرار على هذا السطر");
        put("הקשה מכבה", "Tap to turn it off",
                "اضغط للإيقاف");
        phrase("הקשה מכבה", "Tap to turn it off",
                "اضغط للإيقاف");
        put("הקשה מעבירה לכאן", "Tap to move it here",
                "اضغط لنقله إلى هنا");
        phrase("הקשה מעבירה לכאן", "Tap to move it here",
                "اضغط لنقله إلى هنا");
        put("הקשה מדליקה", "Tap to turn it on",
                "اضغط للتشغيل");
        phrase("הקשה מדליקה", "Tap to turn it on",
                "اضغط للتشغيل");
        put("הלולאה פעילה על שורה זו",
                "The loop is on for this line",
                "التكرار يعمل على هذا السطر");
        phrase("הלולאה פעילה על שורה זו",
                "The loop is on for this line",
                "التكرار يعمل على هذا السطر");
        put("הקשה מכבה אותה", "Tap to turn it off",
                "اضغط لإيقافه");
        phrase("הקשה מכבה אותה", "Tap to turn it off",
                "اضغط لإيقافه");
        put("הדיאלוג נשאר פתוח ואפשר להדליק שוב כאן",
                "The dialog stays open and you can turn it on again here",
                "يبقى الحوار مفتوحًا ويمكنك تشغيله مرة أخرى هنا");
        phrase("הדיאלוג נשאר פתוח ואפשר להדליק שוב כאן",
                "The dialog stays open and you can turn it on again here",
                "يبقى الحوار مفتوحًا ويمكنك تشغيله مرة أخرى هنا");
        phrase("הלולאה פעילה עכשיו על שורה ",
                "The loop is now on line ",
                "التكرار يعمل الآن على سطر ");
        phrase("הקשה מעבירה אותה לשורה ",
                "Tap moves it to line ",
                "الضغط ينقله إلى سطر ");
        put("הדיאלוג נשאר פתוח ואפשר לכבות כאן",
                "The dialog stays open and you can turn it off here",
                "يبقى الحوار مفتوحًا ويمكنك إيقافه هنا");
        phrase("הדיאלוג נשאר פתוח ואפשר לכבות כאן",
                "The dialog stays open and you can turn it off here",
                "يبقى الحوار مفتوحًا ويمكنك إيقافه هنا");
        put("הלולאה כבויה", "The loop is off",
                "التكرار متوقف");
        phrase("הלולאה כבויה", "The loop is off",
                "التكرار متوقف");
        phrase("הקשה מדליקה לולאה על שורה ",
                "Tap turns on a loop on line ",
                "الضغط يشغّل التكرار على سطر ");
        phrase("לולאה על שורה זו", "Loop this line",
                "كرّر هذا السطر");
        phrase("הלולאה כובתה", "Loop off",
                "أُوقف التكرار");
        put("בתרגול מוסתר לא מגלים מילים",
                "In hidden practice words are not revealed",
                "في التدرب المخفي لا تُكشف الكلمات");
        phrase("בתרגול מוסתר לא מגלים מילים",
                "In hidden practice words are not revealed",
                "في التدرب المخفي لا تُكشف الكلمات");
        put("הקשה על מילים מסבירה בלי לסגור",
                "Tap on words explains without closing",
                "الضغط على الكلمات يشرح دون إغلاق");
        phrase("הקשה על מילים מסבירה בלי לסגור",
                "Tap on words explains without closing",
                "الضغط على الكلمات يشرح دون إغلاق");
        phrase("מוצגות ", "Showing ", "يُعرض ");
        put("הקשה על מילה פותחת אותה",
                "Tap a word to open it",
                "اضغط على كلمة لفتحها");
        phrase("הקשה על מילה פותחת אותה",
                "Tap a word to open it",
                "اضغط على كلمة لفتحها");
        phrase("הקשה פותחת את המילה: ",
                "Tap opens the word: ",
                "الضغط يفتح الكلمة: ");
        put("דיאלוג המילה ייפתח מעל וחזרה תחזיר לכאן",
                "The word dialog will open above and back returns here",
                "سيُفتح حوار الكلمة فوقه والرجوع يعيد إلى هنا");
        phrase("דיאלוג המילה ייפתח מעל וחזרה תחזיר לכאן",
                "The word dialog will open above and back returns here",
                "سيُفتح حوار الكلمة فوقه والرجوع يعيد إلى هنا");
        put("הקשה פותחת", "Tap to open", "اضغط للفتح");
        phrase("הקשה פותחת", "Tap to open",
                "اضغط للفتح");
        put("יש עמוד מילים אחד בלבד",
                "There is only one page of words",
                "توجد صفحة كلمات واحدة فقط");
        phrase("יש עמוד מילים אחד בלבד",
                "There is only one page of words",
                "توجد صفحة كلمات واحدة فقط");
        put("זה העמוד האחרון", "This is the last page",
                "هذه الصفحة الأخيرة");
        phrase("זה העמוד האחרון",
                "This is the last page",
                "هذه الصفحة الأخيرة");
        put("זה העמוד הראשון", "This is the first page",
                "هذه الصفحة الأولى");
        phrase("זה העמוד הראשון",
                "This is the first page",
                "هذه الصفحة الأولى");
        phrase("עוד מילים", "More words", "كلمات أخرى");
        phrase("מילים קודמות", "Previous words",
                "الكلمات السابقة");
        put("הקשה עוברת עמוד", "Tap to change page",
                "اضغط لتغيير الصفحة");
        phrase("הקשה עוברת עמוד", "Tap to change page",
                "اضغط لتغيير الصفحة");
        phrase("הקשה עוברת לעמוד ",
                "Tap goes to page ", "الضغط ينتقل إلى صفحة ");
        put("מצב הלולאה נשמר", "The loop state is kept",
                "حالة التكرار محفوظة");
        phrase("מצב הלולאה נשמר", "The loop state is kept",
                "حالة التكرار محفوظة");
        // ארוך קודם, כדי שביטוי ארוך יתורגם לפני חלקיו —
        // המיון בסוף הבלוק, אחרי כל ה-phrase (UI60.0:
        // מיון באמצע שבר ביטויים ארוכים שנוספו אחריו).
        Collections.sort(PHRASES,
                (a, b) -> Integer.compare(b[0].length(), a[0].length()));
    }
}
