package com.shirarabic.app;
import java.util.*;
// UI מילון וחיפוש בשיר: קודם חמישה אריחים
// עיוורים נפרדים בתפריט הנגן בלי לדעת כמה
// שורות/מוכרות/לבדיקה יש, באיזו שורה נמצאים,
// אם המשך ידוע ומה יקרה באורח. עכשיו אריח
// חי אחד ודיאלוג דק אחד עם מצב, תצוגת שורה
// נוכחית ויעד כן לפני כל הקשה, קפיצה לפי
// חלק בזמן ישיר, ואורח כן. כשר ורגיל אותו
// נקי.
final class Test597Ui {
    static void eq(Object g,Object w,String n){TestMain.eq(g,w,n);}
    static void ok(boolean c,String n){TestMain.ok(c,n);}
    static boolean noHebrew(String s){
        // אייקון האות א נשאר גם ב־EN/AR כמו
        // בשאר אריחי התעתיק; השאר חייב להיות נקי
        String t=s.replace("א ","");
        for(int i=0;i<t.length();i++){
            char c=t.charAt(i);
            if(c>='א'&&c<='ת')return false;
        }
        return true;
    }
    static String joined(String he,String lang){
        StringBuilder out=new StringBuilder();
        for(String part:he.split(" · ")){
            if(out.length()>0)out.append(" · ");
            out.append(I18n.tr(part,lang));
        }
        return out.toString();
    }
    static void clean(String he,String n){
        ok(!he.contains("תמונות")&&!he.contains("וידאו")
         &&!he.contains("רומנטי"),n+" kosher clean");
        ok(noHebrew(joined(he,"en")),n+" en no hebrew: "
         +joined(he,"en"));
        ok(noHebrew(joined(he,"ar")),n+" ar no hebrew: "
         +joined(he,"ar"));
    }

    static int run(){
        int before597=TestMain.passed;
        // ספירות יחיד/רבים/אפס
        eq(I18n.songToolsLinesPart(0),
         "עוד אין מילים לשיר הזה","597ui lines zero");
        eq(I18n.songToolsLinesPart(1),
         "שורה אחת במילים","597ui lines one");
        eq(I18n.songToolsLinesPart(42),
         "42 שורות במילים","597ui lines many");
        eq(I18n.songToolsLinesPart(-2),
         "עוד אין מילים לשיר הזה","597ui lines clamped");
        eq(I18n.songToolsKnownPart(0),
         "עוד אין מילים מוכרות מהשיר הזה",
         "597ui known zero");
        eq(I18n.songToolsKnownPart(1),
         "מילה מוכרת אחת ברשימת המילון",
         "597ui known one");
        eq(I18n.songToolsKnownPart(15),
         "15 מילים מוכרות ברשימת המילון",
         "597ui known many");
        eq(I18n.songToolsUnknownPart(0),
         "כל המילים בשיר מוכרות מהמילון",
         "597ui unknown zero");
        eq(I18n.songToolsUnknownPart(1),
         "מילה אחת לבדיקה","597ui unknown one");
        eq(I18n.songToolsUnknownPart(3),
         "3 מילים לבדיקה","597ui unknown many");
        eq(I18n.songToolsSavedPart(0),
         "אף מילה מהרשימה עוד לא שמורה אצלך",
         "597ui saved zero");
        eq(I18n.songToolsSavedPart(1),
         "מילה אחת מהרשימה כבר שמורה אצלך",
         "597ui saved one");
        eq(I18n.songToolsSavedPart(4),
         "4 מילים מהרשימה כבר שמורות אצלך",
         "597ui saved many");
        // שורה נוכחית אמיתית או כנה
        eq(I18n.songToolsCurrentPart(4,42),
         "שורה 5 מתוך 42","597ui current");
        eq(I18n.songToolsCurrentPart(0,1),
         "שורה 1 מתוך 1","597ui current single");
        eq(I18n.songToolsCurrentPart(-1,42),
         "עוד לא בשורה מהמילים","597ui current before");
        eq(I18n.songToolsCurrentPart(42,42),
         "עוד לא בשורה מהמילים","597ui current past");
        eq(I18n.songToolsCurrentPart(0,0),
         "עוד אין שורה נוכחית","597ui current empty");
        eq(I18n.songToolsDurationPart(true),
         "משך השיר ידוע, אפשר לקפוץ לפי חלק",
         "597ui duration known");
        eq(I18n.songToolsDurationPart(false),
         "משך השיר לא ידוע, אי אפשר לקפוץ לפי חלק",
         "597ui duration unknown");
        // אריח חי אחד: שורות, מוכרות, לבדיקה, שורה
        eq(I18n.songToolsTileLabel(42,15,3,4,true,false),
         "א מילון וחיפוש בשיר: 42 שורות במילים"
         +" · 15 מילים מוכרות ברשימת המילון"
         +" · 3 מילים לבדיקה · שורה 5 מתוך 42",
         "597ui tile plain");
        eq(I18n.songToolsTileLabel(42,15,0,4,true,false),
         "א מילון וחיפוש בשיר: 42 שורות במילים"
         +" · 15 מילים מוכרות ברשימת המילון"
         +" · כל המילים בשיר מוכרות מהמילון"
         +" · שורה 5 מתוך 42","597ui tile all known");
        eq(I18n.songToolsTileLabel(0,0,0,-1,true,false),
         "א מילון וחיפוש בשיר: עוד אין מילים לשיר הזה"
         +" · אפשר לקפוץ לפי חלק","597ui tile no lines");
        eq(I18n.songToolsTileLabel(0,0,0,-1,false,false),
         "א מילון וחיפוש בשיר: עוד אין מילים לשיר הזה"
         +" · משך השיר לא ידוע",
         "597ui tile no lines no duration");
        eq(I18n.songToolsTileLabel(42,15,3,4,true,true),
         "א מילון וחיפוש בשיר: 42 שורות במילים"
         +" · 15 מילים מוכרות ברשימת המילון"
         +" · 3 מילים לבדיקה · שורה 5 מתוך 42"
         +" · באורח שמירת מילה ותיקון לא נשמרים",
         "597ui tile guest honest");
        eq(I18n.songToolsTileLabel(1,1,1,0,true,false),
         "א מילון וחיפוש בשיר: שורה אחת במילים"
         +" · מילה מוכרת אחת ברשימת המילון"
         +" · מילה אחת לבדיקה · שורה 1 מתוך 1",
         "597ui tile singulars");
        // ערך קצר לאריח עצמו
        eq(I18n.songToolsTileDisplay(42,15,3),
         "א מילון וחיפוש: 42 שורות · לבדיקה 3",
         "597ui display plain");
        eq(I18n.songToolsTileDisplay(42,15,0),
         "א מילון וחיפוש: 42 שורות",
         "597ui display no unknown");
        eq(I18n.songToolsTileDisplay(0,0,0),
         "א מילון וחיפוש: אין מילים",
         "597ui display empty");
        // מצב כן בראש הדיאלוג
        eq(I18n.songToolsStateText(42,15,3,4,4,
            true,false,false),
         "42 שורות במילים"
         +" · 15 מילים מוכרות ברשימת המילון"
         +" · 3 מילים לבדיקה"
         +" · 4 מילים מהרשימה כבר שמורות אצלך"
         +" · שורה 5 מתוך 42","597ui state plain");
        eq(I18n.songToolsStateText(42,15,3,4,4,
            true,true,false),
         "42 שורות במילים"
         +" · 15 מילים מוכרות ברשימת המילון"
         +" · 3 מילים לבדיקה · שורה 5 מתוך 42"
         +" · באורח קריאה וקפיצה עובדות, שמירת"
         +" מילה ותיקון לא נשמרים",
         "597ui state guest no saved part");
        eq(I18n.songToolsStateText(42,15,3,4,4,
            false,false,true),
         "42 שורות במילים"
         +" · 15 מילים מוכרות ברשימת המילון"
         +" · 3 מילים לבדיקה"
         +" · 4 מילים מהרשימה כבר שמורות אצלך"
         +" · שורה 5 מתוך 42"
         +" · משך השיר לא ידוע, אי אפשר לקפוץ לפי חלק"
         +" · בתרגול הסתרת תעתיק השורה הנוכחית"
         +" לא מוצגת כאן",
         "597ui state no duration hide practice");
        eq(I18n.songToolsStateText(0,0,0,0,-1,
            true,false,false),
         "עוד אין מילים לשיר הזה"
         +" · עוד אין שורה נוכחית"
         +" · משך השיר ידוע, אפשר לקפוץ לפי חלק",
         "597ui state empty");
        eq(I18n.songToolsPreviewHead(42,4),
         "השורה הנוכחית","597ui preview head");
        eq(I18n.songToolsPreviewHead(42,-1),
         "עוד לא בשורה מהמילים",
         "597ui preview head before");
        eq(I18n.songToolsPreviewHead(0,-1),
         "עוד אין שורה נוכחית","597ui preview head empty");
        // כותרות וכפתורים עם ספירה אמיתית
        eq(I18n.songToolsOptionLabel(
            I18n.SONG_TOOLS_VOCAB),
         "מילון השיר — מילים מוכרות מהשיר",
         "597ui label vocab");
        eq(I18n.songToolsOptionLabel(
            I18n.SONG_TOOLS_UNKNOWN),
         "מילים לבדיקה — מילים שעוד לא במילון",
         "597ui label unknown");
        eq(I18n.songToolsOptionLabel(
            I18n.SONG_TOOLS_JUMP_LINE),
         "קפוץ לשורה — לפי מספר שורה",
         "597ui label jump line");
        eq(I18n.songToolsOptionLabel(
            I18n.SONG_TOOLS_SEARCH),
         "חפש במילים — מילה בתעתיק או בערבית",
         "597ui label search");
        eq(I18n.songToolsOptionLabel(
            I18n.SONG_TOOLS_JUMP_PART),
         "קפוץ לחלק מהשיר — רבע, אמצע או שלושה רבעים",
         "597ui label jump part");
        eq(I18n.songToolsButtonLabel(
            I18n.SONG_TOOLS_VOCAB,42,15,3),
         "א מילון השיר (15)","597ui button vocab");
        eq(I18n.songToolsButtonLabel(
            I18n.SONG_TOOLS_UNKNOWN,42,15,3),
         "✎ מילים לבדיקה (3)","597ui button unknown");
        eq(I18n.songToolsButtonLabel(
            I18n.SONG_TOOLS_JUMP_LINE,42,15,3),
         "קפוץ לשורה (1–42)","597ui button jump line");
        eq(I18n.songToolsButtonLabel(
            I18n.SONG_TOOLS_SEARCH,42,15,3),
         "חפש במילים (42 שורות)","597ui button search");
        eq(I18n.songToolsButtonLabel(
            I18n.SONG_TOOLS_JUMP_PART,42,15,3),
         "⏩ קפוץ לחלק מהשיר","597ui button jump part");
        // סיבה כנה לפני הקשה; באורח קריאה נפתחת
        eq(I18n.songToolsOptionUnavailable(
            I18n.SONG_TOOLS_VOCAB,42,15,3,true),
         "","597ui vocab available");
        eq(I18n.songToolsOptionUnavailable(
            I18n.SONG_TOOLS_VOCAB,42,0,3,true),
         "עוד אין מילים מוכרות מהשיר הזה",
         "597ui vocab none known");
        eq(I18n.songToolsOptionUnavailable(
            I18n.SONG_TOOLS_UNKNOWN,42,15,0,true),
         "כל המילים בשיר מוכרות מהמילון",
         "597ui unknown none");
        eq(I18n.songToolsOptionUnavailable(
            I18n.SONG_TOOLS_JUMP_LINE,0,0,0,true),
         "עוד אין מילים לשיר הזה",
         "597ui jump line no lines");
        eq(I18n.songToolsOptionUnavailable(
            I18n.SONG_TOOLS_SEARCH,0,0,0,true),
         "עוד אין מילים לשיר הזה",
         "597ui search no lines");
        eq(I18n.songToolsOptionUnavailable(
            I18n.SONG_TOOLS_JUMP_PART,0,0,0,true),
         "","597ui jump part works without lines");
        eq(I18n.songToolsOptionUnavailable(
            I18n.SONG_TOOLS_JUMP_PART,42,15,3,false),
         "משך השיר לא ידוע, אי אפשר לקפוץ לפי חלק",
         "597ui jump part no duration");
        // יעד כן לפני הקשה לכל דרך
        eq(I18n.songToolsOptionTarget(
            I18n.SONG_TOOLS_VOCAB,42,15,3,4,true,false),
         "ייפתחו עד 15 מילים מוכרות מהשיר"
         +" · הקשה על מילה שומרת אותה למילים שלי"
         +" · מילה שכבר שמורה מסומנת"
         +" · הדיאלוג נשאר מתחת לרשימה",
         "597ui target vocab");
        eq(I18n.songToolsOptionTarget(
            I18n.SONG_TOOLS_VOCAB,42,15,3,4,true,true),
         "ייפתחו עד 15 מילים מוכרות מהשיר"
         +" · באורח אפשר לקרוא, שמירת מילה לא נשמרת"
         +" · הדיאלוג נשאר מתחת לרשימה",
         "597ui target vocab guest");
        eq(I18n.songToolsOptionTarget(
            I18n.SONG_TOOLS_UNKNOWN,42,15,3,4,true,false),
         "ייפתחו עד 15 מילים שעוד לא במילון"
         +" · הקשה על מילה פותחת תיקון תעתיק אישי"
         +" · הדיאלוג נשאר מתחת לרשימה",
         "597ui target unknown");
        eq(I18n.songToolsOptionTarget(
            I18n.SONG_TOOLS_UNKNOWN,42,15,3,4,true,true),
         "ייפתחו עד 15 מילים שעוד לא במילון"
         +" · באורח אפשר לקרוא, תיקון לא נשמר"
         +" · הדיאלוג נשאר מתחת לרשימה",
         "597ui target unknown guest");
        eq(I18n.songToolsOptionTarget(
            I18n.SONG_TOOLS_JUMP_LINE,42,15,3,4,true,false),
         "ייפתח שדה מספר שורה מ־1 עד 42"
         +" · עכשיו שורה 5 מתוך 42"
         +" · הקפיצה סוגרת את הדיאלוג והתפריט",
         "597ui target jump line");
        eq(I18n.songToolsOptionTarget(
            I18n.SONG_TOOLS_JUMP_LINE,42,15,3,-1,true,false),
         "ייפתח שדה מספר שורה מ־1 עד 42"
         +" · הקפיצה סוגרת את הדיאלוג והתפריט",
         "597ui target jump line no current");
        eq(I18n.songToolsOptionTarget(
            I18n.SONG_TOOLS_SEARCH,42,15,3,4,true,false),
         "ייפתח שדה חיפוש מילה בעברית, בתעתיק או בערבית"
         +" · תוצאות עד 15 שורות"
         +" · הקשה על תוצאה קופצת אליה וסוגרת"
         +" את הדיאלוג והתפריט",
         "597ui target search");
        eq(I18n.songToolsOptionTarget(
            I18n.SONG_TOOLS_JUMP_PART,42,15,3,4,true,false),
         "בחירת רבע, אמצע או שלושה רבעים קופצת"
         +" מיד לזמן שעל הכפתור"
         +" · הקפיצה סוגרת את הדיאלוג והתפריט",
         "597ui target jump part");
        eq(I18n.songToolsOptionTarget(
            I18n.SONG_TOOLS_VOCAB,0,0,0,-1,true,false),
         "עוד אין מילים לשיר הזה"
         +" · אפשר לבחור דרך אחרת",
         "597ui target unavailable vocab");
        eq(I18n.songToolsOptionTarget(
            I18n.SONG_TOOLS_JUMP_PART,42,15,3,4,false,false),
         "משך השיר לא ידוע, אי אפשר לקפוץ לפי חלק"
         +" · אפשר לבחור דרך אחרת",
         "597ui target unavailable jump part");
        // EN/AR מלא וכשר נקי בכל משטח
        String[] surfaces={
         I18n.songToolsTileLabel(42,15,3,4,true,false),
         I18n.songToolsTileLabel(42,15,3,4,true,true),
         I18n.songToolsTileLabel(0,0,0,-1,true,false),
         I18n.songToolsTileLabel(0,0,0,-1,false,true),
         I18n.songToolsTileLabel(1,1,1,0,true,false),
         I18n.songToolsTileDisplay(42,15,3),
         I18n.songToolsTileDisplay(42,15,0),
         I18n.songToolsTileDisplay(0,0,0),
         I18n.songToolsStateText(42,15,3,4,4,true,false,false),
         I18n.songToolsStateText(42,15,3,4,4,false,true,true),
         I18n.songToolsStateText(0,0,0,0,-1,false,true,false),
         I18n.songToolsStateText(1,1,1,1,0,true,false,false),
         I18n.songToolsPreviewHead(42,4),
         I18n.songToolsPreviewHead(42,-1),
         I18n.songToolsPreviewHead(0,-1),
        };
        for(int i=0;i<surfaces.length;i++)
            clean(surfaces[i],"597ui surface "+i);
        int[] kinds={I18n.SONG_TOOLS_VOCAB,
         I18n.SONG_TOOLS_UNKNOWN,
         I18n.SONG_TOOLS_JUMP_LINE,
         I18n.SONG_TOOLS_SEARCH,
         I18n.SONG_TOOLS_JUMP_PART};
        for(int kind:kinds){
            clean(I18n.songToolsOptionLabel(kind),
             "597ui label clean "+kind);
            clean(I18n.songToolsButtonLabel(kind,42,15,3),
             "597ui button clean "+kind);
            clean(I18n.songToolsOptionTarget(kind,
             42,15,3,4,true,false),
             "597ui target clean "+kind);
            clean(I18n.songToolsOptionTarget(kind,
             42,15,3,4,true,true),
             "597ui target guest clean "+kind);
            clean(I18n.songToolsOptionTarget(kind,
             0,0,0,-1,false,false),
             "597ui target empty clean "+kind);
            String why=I18n.songToolsOptionUnavailable(
             kind,0,0,0,false);
            if(!why.isEmpty())
                clean(why,"597ui why clean "+kind);
        }
        clean("א מילון וחיפוש בשיר","597ui title");
        clean("דרכי המילון והחיפוש","597ui ways head");
        // תווית אריח שלמה מתורגמת גם בלי פירוק
        ok(noHebrew(I18n.tr(
         I18n.songToolsTileLabel(42,15,3,4,true,true),
         "en")),"597ui tile whole en: "+I18n.tr(
         I18n.songToolsTileLabel(42,15,3,4,true,true),
         "en"));
        ok(noHebrew(I18n.tr(
         I18n.songToolsTileLabel(42,15,3,4,true,true),
         "ar")),"597ui tile whole ar: "+I18n.tr(
         I18n.songToolsTileLabel(42,15,3,4,true,true),
         "ar"));
        return TestMain.passed-before597;
    }
}
