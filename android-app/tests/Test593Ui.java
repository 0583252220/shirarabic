package com.shirarabic.app;
import java.util.*;
// UI שמירות מהשיר: קודם שבעה אריחים מפוזרים
// בשתי קבוצות בתפריט הנגן פעלו מיד בעיוורון
// (סימנייה כאן בלי זמן/שורה, סימניות (n),
// סימנייה הבאה, מתג שורה אהובה בלי איזו שורה,
// שורות אהובות (n), הערה לשורה בלי לאיזו שורה
// ובלי שורה נוכחית נכתבה לשורה הראשונה,
// הערות (n)). עכשיו אריח חי אחד ודיאלוג דק
// אחד עם ספירות, תצוגת מקום ויעד כן לפני כל
// הקשה. כשר ורגיל אותו נקי.
final class Test593Ui {
    static void eq(Object g,Object w,String n){TestMain.eq(g,w,n);}
    static void ok(boolean c,String n){TestMain.ok(c,n);}
    static boolean noHebrew(String s){
        for(int i=0;i<s.length();i++){
            char c=s.charAt(i);
            if(c>='\u05D0'&&c<='\u05EA')return false;
        }
        return true;
    }

    static int run(){
        int before593=TestMain.passed;
        // סך וספירות מבוקרות, יחיד/רבים/אפס,
        // בלי שלילי מגיבוי פגום
        eq(I18n.savesTotal(2,1,3),6,"593ui total");
        eq(I18n.savesTotal(0,0,0),0,"593ui total zero");
        eq(I18n.savesTotal(-2,-1,3),3,
         "593ui total clamped");
        eq(I18n.savesCountPart(I18n.SAVES_BOOKMARKS,1),
         "סימנייה אחת","593ui count bookmark one");
        eq(I18n.savesCountPart(I18n.SAVES_BOOKMARKS,2),
         "סימניות 2","593ui count bookmarks");
        eq(I18n.savesCountPart(I18n.SAVES_BOOKMARKS,0),
         "סימניות 0","593ui count bookmarks zero");
        eq(I18n.savesCountPart(I18n.SAVES_FAVS,1),
         "שורה אהובה אחת","593ui count fav one");
        eq(I18n.savesCountPart(I18n.SAVES_FAVS,4),
         "שורות אהובות 4","593ui count favs");
        eq(I18n.savesCountPart(I18n.SAVES_NOTES,1),
         "הערה אחת","593ui count note one");
        eq(I18n.savesCountPart(I18n.SAVES_NOTES,3),
         "הערות 3","593ui count notes");
        // אריח חי אחד: ספירות אמיתיות, או כן
        // כשאין שמירות/באורח
        eq(I18n.savesTileLabel(2,1,3,false),
         "⚑ שמירות מהשיר: סימניות 2"
         +" · שורה אהובה אחת · הערות 3",
         "593ui tile counts");
        eq(I18n.savesTileLabel(1,0,0,false),
         "⚑ שמירות מהשיר: סימנייה אחת",
         "593ui tile one");
        eq(I18n.savesTileLabel(0,0,0,false),
         "⚑ שמירות מהשיר: עוד אין שמירות"
         +" בשיר הזה","593ui tile empty");
        eq(I18n.savesTileLabel(0,0,0,true),
         "⚑ שמירות מהשיר: באורח שמירות חדשות"
         +" לא נשמרות","593ui tile empty guest");
        eq(I18n.savesTileLabel(2,0,1,true),
         "⚑ שמירות מהשיר: סימניות 2 · הערה אחת"
         +" · באורח שמירות חדשות לא נשמרות",
         "593ui tile counts guest");
        eq(I18n.savesTileLabel(-1,-2,-3,false),
         "⚑ שמירות מהשיר: עוד אין שמירות"
         +" בשיר הזה","593ui tile negative clamped");
        // ערך קצר לאריח עצמו
        eq(I18n.savesTileDisplay(2,1,3,false),
         "⚑ שמירות: 6","593ui display total");
        eq(I18n.savesTileDisplay(2,1,3,true),
         "⚑ שמירות: 6 · אורח",
         "593ui display total guest");
        eq(I18n.savesTileDisplay(0,0,0,false),
         "⚑ שמירות: אין עדיין",
         "593ui display empty");
        eq(I18n.savesTileDisplay(0,0,0,true),
         "⚑ שמירות: אורח","593ui display guest");
        // מצב כן בראש הדיאלוג: ספירות, שורה,
        // אורח — בלי שעון רץ
        eq(I18n.savesStateText(2,1,3,true,4,false),
         "סימניות 2 · שורה אהובה אחת · הערות 3"
         +" · שורה 5","593ui state counts line");
        eq(I18n.savesStateText(1,0,0,true,-1,false),
         "סימנייה אחת · עוד אין שורה נוכחית",
         "593ui state no current line");
        eq(I18n.savesStateText(0,0,0,false,-1,true),
         "עוד אין שמירות בשיר הזה"
         +" · אין מילים עדיין"
         +" · באורח שמירות חדשות לא נשמרות"
         +" · רשימות וקפיצות עובדות גם באורח",
         "593ui state empty guest");
        eq(I18n.savesStateText(0,2,0,true,0,false),
         "שורות אהובות 2 · שורה 1",
         "593ui state favs first line");
        // תצוגה חיה מהמקום: שורה/זמן/✓/הערה
        // בכותרת, תעתיק בגוף, ממוסך בתרגול
        eq(I18n.savesPreviewText(true,4,false,
          "אינתה עומרי",83,true,true),
         "שורה 5 · 1:23 · ♥ שורה אהובה ✓"
         +" · ✎ יש הערה לשורה הזו"
         +"\nאינתה עומרי","593ui preview line");
        String masked593=I18n.savesPreviewText(
         true,4,true,"אינתה עומרי",83,false,false);
        ok(masked593.startsWith("שורה 5 · 1:23\n")
         &&!masked593.contains("אינתה עומרי"),
         "593ui preview masked practice");
        eq(I18n.savesPreviewText(false,-1,false,
          "",83,false,false),
         "אין מילים עדיין · 1:23"
         +"\nאפשר לשמור סימנייה לפי המקום הנוכחי",
         "593ui preview no lines");
        eq(I18n.savesPreviewText(true,-1,false,
          "",5,false,false),
         "עוד אין שורה נוכחית · 0:05"
         +"\nאפשר לשמור סימנייה לפי המקום הנוכחי",
         "593ui preview no current");
        eq(I18n.savesPreviewText(true,4,false,
          "  ",83,false,false),
         "שורה 5 · 1:23","593ui preview blank he");
        eq(I18n.savesPreviewText(true,4,false,
          null,83,true,false),
         "שורה 5 · 1:23 · ♥ שורה אהובה ✓",
         "593ui preview null he fav");
        // דרכים עם הסבר כן על הכותרת ומצב נראה
        eq(I18n.savesOptionLabel(
          I18n.SAVES_BOOKMARK,false,false),
         "סימנייה כאן — שמירת המקום הזה",
         "593ui option bookmark");
        eq(I18n.savesOptionLabel(
          I18n.SAVES_BOOKMARKS,false,false),
         "סימניות בשיר — רשימה וקפיצה",
         "593ui option bookmarks");
        eq(I18n.savesOptionLabel(
          I18n.SAVES_NEXT,false,false),
         "סימנייה הבאה — קפיצה קדימה",
         "593ui option next");
        eq(I18n.savesOptionLabel(
          I18n.SAVES_FAV,true,false),
         "שורה אהובה — מסומנת ✓",
         "593ui option fav on");
        eq(I18n.savesOptionLabel(
          I18n.SAVES_FAV,false,false),
         "שורה אהובה — סימון המקום הזה",
         "593ui option fav off");
        eq(I18n.savesOptionLabel(
          I18n.SAVES_FAVS,false,false),
         "שורות אהובות — רשימה וקפיצה",
         "593ui option favs");
        eq(I18n.savesOptionLabel(
          I18n.SAVES_NOTE,false,true),
         "הערה לשורה — עריכת ההערה הקיימת",
         "593ui option note edit");
        eq(I18n.savesOptionLabel(
          I18n.SAVES_NOTE,false,false),
         "הערה לשורה — כתיבת הערה אישית",
         "593ui option note new");
        eq(I18n.savesOptionLabel(
          I18n.SAVES_NOTES,false,false),
         "הערות בשיר — רשימה ועריכה",
         "593ui option notes");
        // כפתורים כמו האריחים הישנים, עם ספירה,
        // יעד ו־✓ אמיתיים
        eq(I18n.savesButtonLabel(
          I18n.SAVES_BOOKMARK,2,1,3,130,false,false),
         "⚑ סימנייה כאן","593ui button bookmark");
        eq(I18n.savesButtonLabel(
          I18n.SAVES_BOOKMARKS,2,1,3,130,false,false),
         "⚑ סימניות בשיר (2)",
         "593ui button bookmarks");
        eq(I18n.savesButtonLabel(
          I18n.SAVES_NEXT,2,1,3,130,false,false),
         "⚑ סימנייה הבאה: 2:10",
         "593ui button next target");
        eq(I18n.savesButtonLabel(
          I18n.SAVES_NEXT,0,0,0,-1,false,false),
         "⚑ סימנייה הבאה","593ui button next none");
        eq(I18n.savesButtonLabel(
          I18n.SAVES_FAV,2,1,3,130,true,false),
         "♥ שורה אהובה ✓","593ui button fav on");
        eq(I18n.savesButtonLabel(
          I18n.SAVES_FAV,2,1,3,130,false,false),
         "♡ סמן שורה אהובה","593ui button fav off");
        eq(I18n.savesButtonLabel(
          I18n.SAVES_FAVS,2,1,3,130,false,false),
         "♥ שורות אהובות (1)","593ui button favs");
        eq(I18n.savesButtonLabel(
          I18n.SAVES_NOTE,2,1,3,130,false,true),
         "✎ ערוך הערה לשורה","593ui button note edit");
        eq(I18n.savesButtonLabel(
          I18n.SAVES_NOTE,2,1,3,130,false,false),
         "✎ הערה לשורה","593ui button note new");
        eq(I18n.savesButtonLabel(
          I18n.SAVES_NOTES,2,1,3,130,false,false),
         "✎ הערות בשיר (3)","593ui button notes");
        // סיבה כנה לפני הקשה: כתיבה באורח לא
        // נשמרת, הערה דורשת מילים, הבאה דורשת
        // יעד; רשימות תמיד נפתחות
        eq(I18n.savesOptionUnavailable(
          I18n.SAVES_BOOKMARK,2,130,true,false),
         "","593ui bookmark available");
        eq(I18n.savesOptionUnavailable(
          I18n.SAVES_BOOKMARK,2,130,false,true),
         "במצב אורח סימניות לא נשמרות",
         "593ui bookmark guest");
        eq(I18n.savesOptionUnavailable(
          I18n.SAVES_BOOKMARKS,0,-1,false,true),
         "","593ui bookmarks list guest read");
        eq(I18n.savesOptionUnavailable(
          I18n.SAVES_NEXT,2,130,true,true),
         "","593ui next guest jump works");
        eq(I18n.savesOptionUnavailable(
          I18n.SAVES_NEXT,0,-1,true,false),
         "עוד אין סימניות בשיר הזה",
         "593ui next none");
        eq(I18n.savesOptionUnavailable(
          I18n.SAVES_NEXT,2,-1,true,false),
         "אין סימנייה אחרי המקום הזה",
         "593ui next all behind");
        eq(I18n.savesOptionUnavailable(
          I18n.SAVES_FAV,2,130,true,true),
         "במצב אורח שורות אהובות לא נשמרות",
         "593ui fav guest");
        eq(I18n.savesOptionUnavailable(
          I18n.SAVES_FAV,2,130,false,false),
         "","593ui fav no lines by time");
        eq(I18n.savesOptionUnavailable(
          I18n.SAVES_FAVS,0,-1,false,true),
         "","593ui favs list guest read");
        eq(I18n.savesOptionUnavailable(
          I18n.SAVES_NOTE,2,130,false,false),
         "עוד אין מילים לשיר הזה",
         "593ui note no lines");
        eq(I18n.savesOptionUnavailable(
          I18n.SAVES_NOTE,2,130,true,true),
         "במצב אורח הערות לא נשמרות",
         "593ui note guest");
        eq(I18n.savesOptionUnavailable(
          I18n.SAVES_NOTE,2,130,false,true),
         "עוד אין מילים לשיר הזה",
         "593ui note no lines before guest");
        eq(I18n.savesOptionUnavailable(
          I18n.SAVES_NOTES,0,-1,false,true),
         "","593ui notes list guest read");
        // יעד כן לפני הקשה, כפי שהקוד באמת
        eq(I18n.savesOptionTarget(
          I18n.SAVES_BOOKMARK,2,1,3,true,4,83,130,
          false,false,false),
         "יישמר המקום הנוכחי · 1:23 · שורה 5"
         +" · סימנייה קרובה באותה שנייה תוחלף"
         +" · הדיאלוג נשאר פתוח",
         "593ui target bookmark");
        eq(I18n.savesOptionTarget(
          I18n.SAVES_BOOKMARK,0,0,0,true,-1,83,-1,
          false,false,false),
         "יישמר המקום הנוכחי · 1:23"
         +" · עוד אין שורה נוכחית"
         +" · סימנייה קרובה באותה שנייה תוחלף"
         +" · הדיאלוג נשאר פתוח",
         "593ui target bookmark no current");
        eq(I18n.savesOptionTarget(
          I18n.SAVES_BOOKMARK,0,0,0,false,-1,83,-1,
          false,false,false),
         "יישמר המקום הנוכחי · 1:23"
         +" · אין מילים עדיין"
         +" · סימנייה קרובה באותה שנייה תוחלף"
         +" · הדיאלוג נשאר פתוח",
         "593ui target bookmark no lines");
        eq(I18n.savesOptionTarget(
          I18n.SAVES_BOOKMARKS,2,1,3,true,4,83,130,
          false,false,false),
         "הרשימה תיפתח · סימניות 2"
         +" · הקשה קופצת בדיוק לשם"
         +" · מחיקה עם ביטול",
         "593ui target bookmarks");
        eq(I18n.savesOptionTarget(
          I18n.SAVES_BOOKMARKS,2,1,3,true,4,83,130,
          false,false,true),
         "הרשימה תיפתח · סימניות 2"
         +" · הקשה קופצת בדיוק לשם"
         +" · מחיקה עם ביטול"
         +" · באורח מחיקה לא נשמרת",
         "593ui target bookmarks guest");
        eq(I18n.savesOptionTarget(
          I18n.SAVES_BOOKMARKS,0,0,0,true,4,83,-1,
          false,false,false),
         "עוד אין סימניות בשיר הזה"
         +" · ברשימה אפשר לשמור סימנייה כאן",
         "593ui target bookmarks empty");
        eq(I18n.savesOptionTarget(
          I18n.SAVES_BOOKMARKS,0,0,0,true,4,83,-1,
          false,false,true),
         "עוד אין סימניות בשיר הזה"
         +" · באורח שמירה חדשה לא נשמרת",
         "593ui target bookmarks empty guest");
        eq(I18n.savesOptionTarget(
          I18n.SAVES_NEXT,2,1,3,true,4,83,130,
          false,false,true),
         "קפיצה לסימנייה ב־2:10"
         +" · הדיאלוג נשאר פתוח לקפיצה הבאה",
         "593ui target next guest works");
        eq(I18n.savesOptionTarget(
          I18n.SAVES_FAV,2,1,3,true,4,83,130,
          false,false,false),
         "המקום הזה יסומן באהובות · 1:23"
         +" · שורה 5 · הדיאלוג נשאר פתוח",
         "593ui target fav mark");
        eq(I18n.savesOptionTarget(
          I18n.SAVES_FAV,2,1,3,true,4,83,130,
          true,false,false),
         "הסימון יוסר מהמקום הזה · 1:23"
         +" · שורה 5 · הדיאלוג נשאר פתוח",
         "593ui target fav unmark");
        eq(I18n.savesOptionTarget(
          I18n.SAVES_FAVS,2,1,3,true,4,83,130,
          false,false,false),
         "הרשימה תיפתח · שורה אהובה אחת"
         +" · הקשה קופצת בדיוק לשם"
         +" · מחיקה עם ביטול",
         "593ui target favs");
        eq(I18n.savesOptionTarget(
          I18n.SAVES_FAVS,0,0,0,true,4,83,-1,
          false,false,false),
         "עוד אין שורות אהובות בשיר הזה"
         +" · ברשימה אפשר לסמן את המקום הזה",
         "593ui target favs empty");
        eq(I18n.savesOptionTarget(
          I18n.SAVES_FAVS,0,0,0,true,4,83,-1,
          false,false,true),
         "עוד אין שורות אהובות בשיר הזה"
         +" · באורח סימון חדש לא נשמר",
         "593ui target favs empty guest");
        eq(I18n.savesOptionTarget(
          I18n.SAVES_NOTE,2,1,3,true,4,83,130,
          false,true,false),
         "ייפתח עורך ההערה הקיימת · שורה 5"
         +" · ריק מוחק את ההערה",
         "593ui target note edit");
        eq(I18n.savesOptionTarget(
          I18n.SAVES_NOTE,2,1,3,true,4,83,130,
          false,false,false),
         "ייפתח עורך הערה אישית · שורה 5"
         +" · ההערה תופיע מתחת לשורה",
         "593ui target note new");
        eq(I18n.savesOptionTarget(
          I18n.SAVES_NOTE,0,0,0,true,-1,83,-1,
          false,false,false),
         "ייפתח עורך הערה אישית · שורה 1"
         +" · עוד אין שורה נוכחית"
         +" · ההערה תופיע מתחת לשורה",
         "593ui target note first line honest");
        eq(I18n.savesOptionTarget(
          I18n.SAVES_NOTES,2,1,3,true,4,83,130,
          false,false,true),
         "הרשימה תיפתח · הערות 3"
         +" · הקשה קופצת לשורה"
         +" · עריכה ומחיקה עם ביטול"
         +" · באורח עריכה ומחיקה לא נשמרות",
         "593ui target notes guest");
        eq(I18n.savesOptionTarget(
          I18n.SAVES_NOTES,0,0,0,true,4,83,-1,
          false,false,false),
         "עוד אין הערות בשיר הזה"
         +" · אפשר לכתוב הערה לשורה הנוכחית",
         "593ui target notes empty");
        eq(I18n.savesOptionTarget(
          I18n.SAVES_NOTES,0,0,0,true,4,83,-1,
          false,false,true),
         "עוד אין הערות בשיר הזה"
         +" · באורח הערה חדשה לא נשמרת",
         "593ui target notes empty guest");
        eq(I18n.savesOptionTarget(
          I18n.SAVES_BOOKMARK,2,1,3,true,4,83,130,
          false,false,true),
         "במצב אורח סימניות לא נשמרות"
         +" · אפשר לבחור דרך אחרת",
         "593ui target bookmark guest why");
        eq(I18n.savesOptionTarget(
          I18n.SAVES_NEXT,2,1,3,true,4,83,-1,
          false,false,false),
         "אין סימנייה אחרי המקום הזה"
         +" · אפשר לבחור דרך אחרת",
         "593ui target next why");
        eq(I18n.savesOptionTarget(
          I18n.SAVES_NOTE,2,1,3,false,-1,83,-1,
          false,false,false),
         "עוד אין מילים לשיר הזה"
         +" · אפשר לבחור דרך אחרת",
         "593ui target note why");
        // כל מחרוזת של האריח/הדיאלוג — כשר ורגיל
        // נקי, בלי אזכור תמונות/וידאו ובלי רומנטי
        String[] clean593={
         I18n.savesTileLabel(2,1,3,false),
         I18n.savesTileLabel(0,0,0,true),
         I18n.savesTileDisplay(2,1,3,true),
         I18n.savesStateText(2,1,3,true,4,true),
         I18n.savesPreviewText(true,4,false,"",83,
          true,true),
         I18n.savesOptionLabel(I18n.SAVES_BOOKMARK,
          false,false),
         I18n.savesOptionLabel(I18n.SAVES_FAV,
          true,false),
         I18n.savesOptionLabel(I18n.SAVES_NOTE,
          false,true),
         I18n.savesButtonLabel(I18n.SAVES_NEXT,
          2,1,3,130,false,false),
         I18n.savesOptionTarget(I18n.SAVES_BOOKMARK,
          2,1,3,true,4,83,130,false,false,false),
         I18n.savesOptionTarget(I18n.SAVES_NOTES,
          2,1,3,true,4,83,130,false,false,true)};
        for(String s593:clean593){
         ok(!s593.contains("תמונ")
          &&!s593.contains("וידאו")
          &&!s593.contains("רומנטי"),
          "593ui clean "+s593);
        }
        // תרגומי EN/AR מלאים, חלק־חלק כמו במסך
        String[] tr593={"⚑ שמירות מהשיר",
         "מה אפשר לשמור מהשיר","המקום הנוכחי",
         "סימנייה כאן — שמירת המקום הזה",
         "סימניות בשיר — רשימה וקפיצה",
         "סימנייה הבאה — קפיצה קדימה",
         "שורה אהובה — מסומנת ✓",
         "שורה אהובה — סימון המקום הזה",
         "שורות אהובות — רשימה וקפיצה",
         "הערה לשורה — עריכת ההערה הקיימת",
         "הערה לשורה — כתיבת הערה אישית",
         "הערות בשיר — רשימה ועריכה",
         "⚑ סימנייה כאן","♥ שורה אהובה ✓",
         "♡ סמן שורה אהובה","✎ ערוך הערה לשורה",
         "✎ הערה לשורה","⚑ סימנייה הבאה",
         "אפשר לשמור סימנייה לפי המקום הנוכחי",
         "לא זמין כרגע","סגור","נבחר"};
        for(String s593:tr593){
         ok(!I18n.tr(s593,"en").equals(s593)
          &&noHebrew(I18n.tr(s593,"en")),
          "593ui en "+s593);
         ok(!I18n.tr(s593,"ar").equals(s593)
          &&noHebrew(I18n.tr(s593,"ar")),
          "593ui ar "+s593);
        }
        // וגם מחרוזות מורכבות שלמות כמו שהן מוצגות
        String[] composed593={
         I18n.savesTileLabel(2,1,3,false),
         I18n.savesTileLabel(1,0,0,false),
         I18n.savesTileLabel(0,0,0,false),
         I18n.savesTileLabel(0,0,0,true),
         I18n.savesTileLabel(2,0,1,true),
         I18n.savesTileDisplay(2,1,3,false),
         I18n.savesTileDisplay(2,1,3,true),
         I18n.savesTileDisplay(0,0,0,false),
         I18n.savesTileDisplay(0,0,0,true),
         I18n.savesStateText(2,1,3,true,4,false),
         I18n.savesStateText(1,0,0,true,-1,false),
         I18n.savesStateText(0,0,0,false,-1,true),
         I18n.savesButtonLabel(I18n.SAVES_BOOKMARKS,
          2,1,3,130,false,false),
         I18n.savesButtonLabel(I18n.SAVES_NEXT,
          2,1,3,130,false,false),
         I18n.savesButtonLabel(I18n.SAVES_FAVS,
          2,1,3,130,false,false),
         I18n.savesButtonLabel(I18n.SAVES_NOTES,
          2,1,3,130,false,false),
         I18n.savesOptionTarget(I18n.SAVES_BOOKMARK,
          2,1,3,true,4,83,130,false,false,false),
         I18n.savesOptionTarget(I18n.SAVES_BOOKMARKS,
          2,1,3,true,4,83,130,false,false,true),
         I18n.savesOptionTarget(I18n.SAVES_BOOKMARKS,
          0,0,0,true,4,83,-1,false,false,true),
         I18n.savesOptionTarget(I18n.SAVES_NEXT,
          2,1,3,true,4,83,130,false,false,true),
         I18n.savesOptionTarget(I18n.SAVES_FAV,
          2,1,3,true,4,83,130,true,false,false),
         I18n.savesOptionTarget(I18n.SAVES_FAVS,
          0,0,0,true,4,83,-1,false,false,true),
         I18n.savesOptionTarget(I18n.SAVES_NOTE,
          2,1,3,true,4,83,130,false,true,false),
         I18n.savesOptionTarget(I18n.SAVES_NOTE,
          0,0,0,true,-1,83,-1,false,false,false),
         I18n.savesOptionTarget(I18n.SAVES_NOTES,
          2,1,3,true,4,83,130,false,false,true),
         I18n.savesOptionTarget(I18n.SAVES_BOOKMARK,
          2,1,3,true,4,83,130,false,false,true),
         I18n.savesOptionTarget(I18n.SAVES_NEXT,
          2,1,3,true,4,83,-1,false,false,false)};
        for(String t593:composed593){
         StringBuilder en593=new StringBuilder();
         StringBuilder ar593=new StringBuilder();
         for(String part593:t593.split(" · ")){
          if(en593.length()>0)en593.append(" · ");
          if(ar593.length()>0)ar593.append(" · ");
          en593.append(I18n.tr(part593,"en"));
          ar593.append(I18n.tr(part593,"ar"));
         }
         ok(noHebrew(en593.toString()),
          "593ui composed en "+t593);
         ok(noHebrew(ar593.toString()),
          "593ui composed ar "+t593);
         ok(noHebrew(I18n.tr(t593,"en")),
          "593ui whole en "+t593);
         ok(noHebrew(I18n.tr(t593,"ar")),
          "593ui whole ar "+t593);
        }
        // כותרת תצוגה מורכבת מתורגמת חלק־חלק
        String head593=I18n.savesPreviewText(
         true,4,false,"",83,true,true);
        ok(noHebrew(I18n.tr(head593,"en")),
         "593ui preview head en");
        ok(noHebrew(I18n.tr(head593,"ar")),
         "593ui preview head ar");
        // אריח בקבוצת שיתוף ושמירה דרך עוגן
        // הפלייליסט, לא אריח ישיר בראש התפריט
        eq(Logic.playerMenuGroup("+ הוסף לפלייליסט"),4,
         "593ui group share save anchor");
        String[] labels593={
         I18n.savesTileLabel(2,1,3,false),
         I18n.savesTileLabel(0,0,0,false),
         I18n.savesTileLabel(0,0,0,true)};
        for(String label593:labels593){
         ok(label593.contains("שמירות מהשיר:"),
          "593ui tile key "+label593);
         for(String key593:
             Logic.PLAYER_MENU_DIRECT_KEYS){
          ok(!label593.contains(key593),
           "593ui tile not direct "+label593);
         }
        }
        // המסך באמת מחובר: אריח חי אחד במקום
        // שבעה מפוזרים, דיאלוג 48dp עם תצוגה
        // חיה, לא זמין דהוי־קריא עם סיבה בלי
        // לסגור, מיקוד חוזר לאריח
        try{
            String main593=new String(
             java.nio.file.Files.readAllBytes(
              java.nio.file.Paths.get(
               "src/com/shirarabic/app/MainActivity.java")),
              java.nio.charset.StandardCharsets.UTF_8);
            String[] uses593={
             "private String savesMenuLabel()",
             "private String savesTileDisplayNow()",
             "private String savesPreviewShown()",
             "private void focusSavesTileInMenu()",
             "private void showSavesDialog()",
             "labels.add(savesMenuLabel());",
             "actions.add(() -> showSavesDialog());",
             "if (label.contains(\"שמירות מהשיר:\"))"
              +" return \"\";",
             "|| label.contains(\"שמירות מהשיר:\")",
             "savesTileDisplayNow()",
             ".savesStateText(bookmarks, favs,",
             ".savesOptionTarget(kind,",
             "I18n.savesPreviewText(",
             "store.lineNotes(currentSong.id).size()"};
            for(String u593:uses593)
                ok(main593.contains(u593),
                 "593ui use "+u593);
            ok(main593.indexOf(
              "labels.add(savesMenuLabel());")
             ==main593.lastIndexOf(
                 "labels.add(savesMenuLabel());"),
             "593ui one saves tile only");
            ok(!main593.contains(
              "labels.add(Logic.bookmarkModeLabel")
             &&!main593.contains(
                 "labels.add(\"⚑ סימניות בשיר (\"")
             &&!main593.contains(
                 "labels.add(nextBookmarkMenuLabel())")
             &&!main593.contains(
                 "labels.add(Logic.favLineMenuLabel")
             &&!main593.contains(
                 "labels.add(Logic.favLinesMenuLabel")
             &&!main593.contains(
                 "labels.add(\"✎ הערה לשורה\")")
             &&!main593.contains(
                 "labels.add(\"✎ הערות בשיר (\""),
             "593ui seven scattered tiles gone");
            int from593=main593.indexOf(
             "private String savesMenuLabel()");
            int to593=main593.indexOf(
             "תווית אריח חיה: המהירות",from593);
            String body593=from593>=0&&to593>from593
             ?main593.substring(from593,to593):"";
            ok(!body593.isEmpty()
             &&body593.contains(
                 "if (currentSong == null) return;")
             &&body593.contains("dp(48)")
             &&body593.contains("setContentDescription")
             &&body593.contains(
                 "ACCESSIBILITY_LIVE_REGION_POLITE")
             &&body593.contains("effectiveFontPercent()")
             &&body593.contains("unavailableTextAlpha()")
             &&body593.contains(
                 "targets[i].setText(targetText)")
             &&body593.contains(
                 "preview.setSingleLine(false)")
             &&body593.contains(
                 "target.setSingleLine(false)")
             &&!body593.contains("preview.setMaxLines")
             &&!body593.contains("target.setMaxLines")
             &&!body593.contains("preview.setEllipsize")
             &&!body593.contains("target.setEllipsize")
             &&body593.contains("setSelected(favActive)")
             &&body593.contains("toast(why, Toast.LENGTH_LONG)")
             &&body593.contains("store.addBookmark(")
             &&body593.contains("store.toggleFavLine(")
             &&body593.contains("seekToSec(next);")
             &&body593.contains("showBookmarks();")
             &&body593.contains("showFavLines();")
             &&body593.contains("askLineNote();")
             &&body593.contains("showLineNotes();")
             &&body593.contains(
                 "uiHandler.postDelayed(tick, 500);")
             &&body593.contains(
                 "uiHandler.removeCallbacks(tick);")
             &&body593.contains(
                 "refreshPlayerMenuInPlace()")
             &&body593.contains("focusSavesTileInMenu()")
             &&body593.contains("store.guestMode()")
             &&body593.contains("hideTranslitPractice")
             &&!body593.contains("guestBlocked")
             &&!body593.contains("videoUnlocked")
             &&!body593.contains("תמונ")
             &&!body593.contains("וידאו")
             &&!body593.contains("רומנטי"),
             "593ui dialog 48dp kosher=regular");
        }catch(Exception e593){
            ok(false,"593ui read main "+e593);
        }
        return TestMain.passed-before593;
    }
}
