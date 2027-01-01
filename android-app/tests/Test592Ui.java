package com.shirarabic.app;
import java.util.*;
// UI גלה מהשיר: קודם שלושה אריחים מפוזרים
// בתפריט הנגן (גרסאות קצרות עזב לחיפוש, רדיו
// החליף תור בשקט, שירים דומים טען מתחת לנגן)
// וצ'יפ קצרה בנגן פעלו מיד בעיוורון, בלי לדעת
// מקום בתור, מה הבא, משך ומה כל הקשה תעשה.
// עכשיו אריח חי אחד ודיאלוג דק אחד עם מצב כן,
// תצוגת הבא־בתור ויעד כן לפני כל הקשה.
// כשר ורגיל אותו נקי.
final class Test592Ui {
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
        int before592=TestMain.passed;
        // הבא בתור טהור, כמו הבא ידני בנגן:
        // רגיל, אקראי בערבוב, מראש בחזרת תור,
        // סוף בלי חזרה, יחיד/לא־בתור/ריק אין הבא
        eq(Logic.discoverNextIndex(2,20,false,0),3,
         "592ui next regular");
        eq(Logic.discoverNextIndex(0,20,false,0),1,
         "592ui next first");
        eq(Logic.discoverNextIndex(19,20,false,2),0,
         "592ui next wrap repeat queue");
        eq(Logic.discoverNextIndex(19,20,false,0),-1,
         "592ui next end no repeat");
        eq(Logic.discoverNextIndex(19,20,false,1),-1,
         "592ui next end repeat song manual");
        eq(Logic.discoverNextIndex(2,20,false,1),3,
         "592ui next repeat song advances");
        eq(Logic.discoverNextIndex(2,20,true,0),-2,
         "592ui next shuffle random");
        eq(Logic.discoverNextIndex(19,20,true,2),-2,
         "592ui next shuffle beats wrap");
        eq(Logic.discoverNextIndex(0,1,false,2),-1,
         "592ui next single");
        eq(Logic.discoverNextIndex(0,1,true,0),-1,
         "592ui next single shuffle");
        eq(Logic.discoverNextIndex(-1,20,false,0),-1,
         "592ui next not in queue");
        eq(Logic.discoverNextIndex(20,20,false,0),-1,
         "592ui next index past end");
        eq(Logic.discoverNextIndex(0,0,false,0),-1,
         "592ui next empty");
        eq(Logic.discoverNextIndex(0,-3,false,0),-1,
         "592ui next negative size");
        // שיר ארוך כמו בצ'יפ הקצרה: מעל 15 דקות
        ok(!I18n.discoverLongSong(900),
         "592ui long boundary 900 not long");
        ok(I18n.discoverLongSong(901),
         "592ui long boundary 901 long");
        ok(!I18n.discoverLongSong(0),
         "592ui long unknown not long");
        ok(!I18n.discoverLongSong(-5),
         "592ui long negative not long");
        // מה הבא במילים מבוקרות, בלי שם שיר חופשי
        eq(I18n.discoverNextText(2,20,false,0),
         "הבא בתור","592ui next text regular");
        eq(I18n.discoverNextText(19,20,false,2),
         "הבא מראש התור","592ui next text wrap");
        eq(I18n.discoverNextText(19,20,false,0),
         "סוף התור","592ui next text end");
        eq(I18n.discoverNextText(2,20,true,0),
         "הבא באקראי בערבוב",
         "592ui next text shuffle");
        // אריח חי אחד: מקום בתור ומה הבא, או
        // משך/שיר ארוך, או כן כשאין אינטרנט
        eq(I18n.discoverTileLabel(2,20,false,0,252,true),
         "◎ גלה מהשיר: בתור 3/20 · הבא בתור",
         "592ui tile queue next");
        eq(I18n.discoverTileLabel(19,20,false,2,252,true),
         "◎ גלה מהשיר: בתור 20/20"
         +" · הבא מראש התור","592ui tile wrap");
        eq(I18n.discoverTileLabel(19,20,false,0,252,true),
         "◎ גלה מהשיר: בתור 20/20 · סוף התור",
         "592ui tile end");
        eq(I18n.discoverTileLabel(2,20,true,0,252,true),
         "◎ גלה מהשיר: בתור 3/20"
         +" · הבא באקראי בערבוב",
         "592ui tile shuffle");
        eq(I18n.discoverTileLabel(0,1,false,0,1930,true),
         "◎ גלה מהשיר: שיר יחיד בתור"
         +" · שיר ארוך · 32:10",
         "592ui tile single long");
        eq(I18n.discoverTileLabel(0,1,false,0,252,true),
         "◎ גלה מהשיר: שיר יחיד בתור",
         "592ui tile single");
        eq(I18n.discoverTileLabel(-1,20,false,0,252,true),
         "◎ גלה מהשיר: השיר לא בתור הנוכחי"
         +" · תור של 20 שירים",
         "592ui tile not in queue");
        eq(I18n.discoverTileLabel(-1,0,false,0,1930,true),
         "◎ גלה מהשיר: שיר ארוך · 32:10",
         "592ui tile long no queue");
        eq(I18n.discoverTileLabel(-1,0,false,0,252,true),
         "◎ גלה מהשיר: משך 4:12 · רדיו ודומים",
         "592ui tile known duration");
        eq(I18n.discoverTileLabel(-1,0,false,0,0,true),
         "◎ גלה מהשיר: רדיו · דומים · גרסה קצרה",
         "592ui tile unknown duration");
        eq(I18n.discoverTileLabel(2,20,false,0,252,false),
         "◎ גלה מהשיר: אין אינטרנט כרגע",
         "592ui tile offline honest");
        eq(I18n.discoverTileLabel(-1,-3,false,0,-5,true),
         "◎ גלה מהשיר: רדיו · דומים · גרסה קצרה",
         "592ui tile negative clamped");
        // ערך קצר לאריח עצמו
        eq(I18n.discoverTileDisplay(2,20,false,0,252,true),
         "◎ גלה: 3/20","592ui display queue");
        eq(I18n.discoverTileDisplay(0,1,false,0,252,true),
         "◎ גלה: שיר יחיד","592ui display single");
        eq(I18n.discoverTileDisplay(-1,20,false,0,252,true),
         "◎ גלה: לא בתור",
         "592ui display not in queue");
        eq(I18n.discoverTileDisplay(-1,0,false,0,1930,true),
         "◎ גלה: ארוך · 32:10",
         "592ui display long");
        eq(I18n.discoverTileDisplay(-1,0,false,0,252,true),
         "◎ גלה: 4:12","592ui display duration");
        eq(I18n.discoverTileDisplay(-1,0,false,0,0,true),
         "◎ גלה מהשיר","592ui display unknown");
        eq(I18n.discoverTileDisplay(2,20,false,0,252,false),
         "◎ גלה: אין אינטרנט",
         "592ui display offline");
        // מצב כן בראש הדיאלוג: אינטרנט, תור ומה
        // הבא, משך, אורח — בלי שעון רץ
        eq(I18n.discoverStateText(2,20,false,0,252,
          true,false),
         "מקום בתור 3/20 · הבא בתור · משך 4:12",
         "592ui state queue");
        eq(I18n.discoverStateText(2,20,true,0,1930,
          true,true),
         "מקום בתור 3/20 · הבא באקראי בערבוב"
         +" · משך 32:10 · שיר ארוך"
         +" · באורח התור לא יישמר לפעם הבאה",
         "592ui state shuffle long guest");
        eq(I18n.discoverStateText(19,20,false,2,252,
          false,false),
         "אין אינטרנט כרגע · מקום בתור 20/20"
         +" · הבא מראש התור · משך 4:12",
         "592ui state offline wrap");
        eq(I18n.discoverStateText(0,1,false,0,0,
          true,false),
         "שיר יחיד בתור · משך לא ידוע",
         "592ui state single unknown");
        eq(I18n.discoverStateText(-1,20,false,0,252,
          true,false),
         "השיר לא בתור הנוכחי · תור של 20 שירים"
         +" · משך 4:12","592ui state not in queue");
        eq(I18n.discoverStateText(-1,0,false,0,0,
          true,true),
         "אין תור כרגע · משך לא ידוע"
         +" · באורח התור לא יישמר לפעם הבאה",
         "592ui state empty guest");
        // תצוגה חיה של הבא בתור: שם אמיתי רק
        // בדיאלוג, או כן כשאקראי/סוף/יחיד/אין תור
        eq(I18n.discoverPreviewText(2,20,false,0,
          "אינתה עומרי"),
         "הבא בתור\nאינתה עומרי",
         "592ui preview next title");
        eq(I18n.discoverPreviewText(19,20,false,2,
          "חכאית גרמי"),
         "הבא מראש התור\nחכאית גרמי",
         "592ui preview wrap title");
        eq(I18n.discoverPreviewText(2,20,true,0,
          "אינתה עומרי"),
         "הבא באקראי בערבוב\nייבחר שיר אחר מהתור",
         "592ui preview shuffle no fake title");
        eq(I18n.discoverPreviewText(19,20,false,0,""),
         "סוף התור\nאין שיר הבא בתור",
         "592ui preview end");
        eq(I18n.discoverPreviewText(0,1,false,2,""),
         "שיר יחיד בתור\nאין שיר הבא בתור",
         "592ui preview single");
        eq(I18n.discoverPreviewText(-1,20,false,0,""),
         "השיר לא בתור הנוכחי\nתור של 20 שירים",
         "592ui preview not in queue");
        eq(I18n.discoverPreviewText(-1,0,false,0,null),
         "אין תור כרגע\nרדיו יבנה תור מהשיר הזה",
         "592ui preview empty");
        eq(I18n.discoverPreviewText(2,20,false,0,"  "),
         "הבא בתור","592ui preview blank title head");
        // דרכים עם הסבר כן על הכותרת וכפתור כמו
        // האריחים הישנים
        eq(I18n.discoverOptionLabel(I18n.DISCOVER_RADIO),
         "רדיו מהשיר — תור חדש מהשיר הזה",
         "592ui option radio");
        eq(I18n.discoverOptionLabel(I18n.DISCOVER_SIMILAR),
         "שירים דומים — מתחת לנגן, בלי לעצור",
         "592ui option similar");
        eq(I18n.discoverOptionLabel(I18n.DISCOVER_SHORT),
         "גרסאות קצרות — חיפוש גרסה קצרה קיימת",
         "592ui option short");
        eq(I18n.discoverButtonLabel(I18n.DISCOVER_RADIO),
         "◎ רדיו מהשיר","592ui button radio");
        eq(I18n.discoverButtonLabel(I18n.DISCOVER_SIMILAR),
         "♫ שירים דומים","592ui button similar");
        eq(I18n.discoverButtonLabel(I18n.DISCOVER_SHORT),
         "⏱ גרסאות קצרות לשיר",
         "592ui button short");
        // סיבה כנה לפני הקשה: שלוש הדרכים מחפשות
        // ברשת; באורח כולן זמינות, רק שמירת התור לא
        for(int kind592=0;kind592<3;kind592++){
         eq(I18n.discoverOptionUnavailable(kind592,true),
          "","592ui available online "+kind592);
         eq(I18n.discoverOptionUnavailable(kind592,false),
          "אין אינטרנט כרגע",
          "592ui unavailable offline "+kind592);
        }
        // יעד כן לפני הקשה, כפי שהקוד באמת:
        // רדיו מחליף תור, כישלון לא מחליף, אורח
        // לא שומר; דומים לא משנים; קצרות עוזב
        eq(I18n.discoverOptionTarget(I18n.DISCOVER_RADIO,
          20,252,true,false,false),
         "יבנה תור חדש של עד 25 שירים קשורים"
         +" · השיר הזה ראשון בתור החדש"
         +" · התור הנוכחי של 20 שירים יוחלף"
         +" · אם לא יימצאו שירים קשורים,"
         +" התור הנוכחי נשאר",
         "592ui target radio replaces queue");
        eq(I18n.discoverOptionTarget(I18n.DISCOVER_RADIO,
          1,252,true,true,false),
         "יבנה תור חדש של עד 25 שירים קשורים"
         +" · השיר הזה ראשון בתור החדש"
         +" · התור הנוכחי של שיר אחד יוחלף"
         +" · אם לא יימצאו שירים קשורים,"
         +" התור הנוכחי נשאר"
         +" · באורח התור החדש לא יישמר לפעם הבאה",
         "592ui target radio single guest");
        eq(I18n.discoverOptionTarget(I18n.DISCOVER_RADIO,
          0,252,true,false,false),
         "יבנה תור חדש של עד 25 שירים קשורים"
         +" · השיר הזה ראשון בתור החדש"
         +" · אין תור נוכחי שיוחלף"
         +" · אם לא יימצאו שירים קשורים,"
         +" התור הנוכחי נשאר",
         "592ui target radio no queue");
        eq(I18n.discoverOptionTarget(
          I18n.DISCOVER_SIMILAR,20,252,true,false,true),
         "יוצגו עד 6 שירים קשורים מתחת לנגן"
         +" · השיר והתור לא משתנים"
         +" · יוצאים ממצב מיקוד כדי לראות אותם",
         "592ui target similar focus");
        eq(I18n.discoverOptionTarget(
          I18n.DISCOVER_SIMILAR,20,252,true,true,false),
         "יוצגו עד 6 שירים קשורים מתחת לנגן"
         +" · השיר והתור לא משתנים",
         "592ui target similar guest same");
        eq(I18n.discoverOptionTarget(I18n.DISCOVER_SHORT,
          20,1930,true,false,false),
         "ייפתח חיפוש גרסאות קצרות קיימות"
         +" · השיר ארוך · 32:10"
         +" · עוזבים את הנגן לחיפוש"
         +" · התור לא משתנה",
         "592ui target short long");
        eq(I18n.discoverOptionTarget(I18n.DISCOVER_SHORT,
          20,252,true,false,false),
         "ייפתח חיפוש גרסאות קצרות קיימות"
         +" · השיר לא ארוך · 4:12"
         +" · החיפוש עדיין אפשרי"
         +" · עוזבים את הנגן לחיפוש"
         +" · התור לא משתנה",
         "592ui target short not long honest");
        eq(I18n.discoverOptionTarget(I18n.DISCOVER_SHORT,
          20,0,true,false,false),
         "ייפתח חיפוש גרסאות קצרות קיימות"
         +" · משך השיר לא ידוע"
         +" · עוזבים את הנגן לחיפוש"
         +" · התור לא משתנה",
         "592ui target short unknown");
        for(int kind592=0;kind592<3;kind592++){
         eq(I18n.discoverOptionTarget(kind592,20,252,
           false,false,false),
          "אין אינטרנט כרגע · אפשר לסגור ולנסות"
          +" שוב כשיש חיבור",
          "592ui target offline "+kind592);
        }
        // כל מחרוזת של האריח/הדיאלוג — כשר ורגיל
        // נקי, בלי אזכור תמונות/וידאו ובלי רומנטי
        String[] clean592={
         I18n.discoverTileLabel(2,20,false,0,252,true),
         I18n.discoverTileLabel(-1,0,false,0,1930,true),
         I18n.discoverTileLabel(2,20,false,0,252,false),
         I18n.discoverTileDisplay(2,20,false,0,252,true),
         I18n.discoverTileDisplay(-1,0,false,0,0,true),
         I18n.discoverStateText(2,20,true,0,1930,
          true,true),
         I18n.discoverStateText(-1,0,false,0,0,
          false,true),
         I18n.discoverPreviewText(2,20,true,0,""),
         I18n.discoverPreviewText(-1,0,false,0,""),
         I18n.discoverOptionLabel(I18n.DISCOVER_RADIO),
         I18n.discoverOptionLabel(I18n.DISCOVER_SIMILAR),
         I18n.discoverOptionLabel(I18n.DISCOVER_SHORT),
         I18n.discoverButtonLabel(I18n.DISCOVER_RADIO),
         I18n.discoverButtonLabel(I18n.DISCOVER_SIMILAR),
         I18n.discoverButtonLabel(I18n.DISCOVER_SHORT),
         I18n.discoverOptionTarget(I18n.DISCOVER_RADIO,
          20,252,true,true,false),
         I18n.discoverOptionTarget(
          I18n.DISCOVER_SIMILAR,20,252,true,false,true),
         I18n.discoverOptionTarget(I18n.DISCOVER_SHORT,
          20,1930,true,false,false)};
        for(String s592:clean592){
         ok(!s592.contains("תמונ")
          &&!s592.contains("וידאו")
          &&!s592.contains("רומנטי"),
          "592ui clean "+s592);
        }
        // תרגומי EN/AR מלאים, חלק־חלק כמו במסך
        String[] tr592={"◎ גלה מהשיר",
         "מה אפשר לגלות מהשיר",
         "רדיו מהשיר — תור חדש מהשיר הזה",
         "שירים דומים — מתחת לנגן, בלי לעצור",
         "גרסאות קצרות — חיפוש גרסה קצרה קיימת",
         "◎ רדיו מהשיר","♫ שירים דומים",
         "⏱ גרסאות קצרות לשיר",
         "הבא בתור","הבא מראש התור",
         "הבא באקראי בערבוב","סוף התור",
         "שיר יחיד בתור","אין שיר הבא בתור",
         "ייבחר שיר אחר מהתור",
         "השיר לא בתור הנוכחי","אין תור כרגע",
         "רדיו יבנה תור מהשיר הזה",
         "אין אינטרנט כרגע","לא זמין כרגע","סגור",
         "הקשה פותחת בחירה ישירה",
         "גרסאות קצרות לשיר הארוך הזה"};
        for(String s592:tr592){
         ok(!I18n.tr(s592,"en").equals(s592)
          &&noHebrew(I18n.tr(s592,"en")),
          "592ui en "+s592);
         ok(!I18n.tr(s592,"ar").equals(s592)
          &&noHebrew(I18n.tr(s592,"ar")),
          "592ui ar "+s592);
        }
        // וגם מחרוזות מורכבות שלמות כמו שהן מוצגות
        String[] composed592={
         I18n.discoverTileLabel(2,20,false,0,252,true),
         I18n.discoverTileLabel(19,20,false,2,252,true),
         I18n.discoverTileLabel(19,20,false,0,252,true),
         I18n.discoverTileLabel(2,20,true,0,252,true),
         I18n.discoverTileLabel(0,1,false,0,1930,true),
         I18n.discoverTileLabel(0,1,false,0,252,true),
         I18n.discoverTileLabel(-1,20,false,0,252,true),
         I18n.discoverTileLabel(-1,0,false,0,1930,true),
         I18n.discoverTileLabel(-1,0,false,0,252,true),
         I18n.discoverTileLabel(-1,0,false,0,0,true),
         I18n.discoverTileLabel(2,20,false,0,252,false),
         I18n.discoverTileDisplay(2,20,false,0,252,true),
         I18n.discoverTileDisplay(0,1,false,0,252,true),
         I18n.discoverTileDisplay(-1,20,false,0,252,true),
         I18n.discoverTileDisplay(-1,0,false,0,1930,true),
         I18n.discoverTileDisplay(-1,0,false,0,252,true),
         I18n.discoverTileDisplay(-1,0,false,0,0,true),
         I18n.discoverTileDisplay(2,20,false,0,252,false),
         I18n.discoverStateText(2,20,false,0,252,
          true,false),
         I18n.discoverStateText(2,20,true,0,1930,
          true,true),
         I18n.discoverStateText(19,20,false,2,252,
          false,false),
         I18n.discoverStateText(0,1,false,0,0,
          true,false),
         I18n.discoverStateText(-1,20,false,0,252,
          true,false),
         I18n.discoverStateText(-1,0,false,0,0,
          true,true),
         I18n.discoverOptionTarget(I18n.DISCOVER_RADIO,
          20,252,true,false,false),
         I18n.discoverOptionTarget(I18n.DISCOVER_RADIO,
          1,252,true,true,false),
         I18n.discoverOptionTarget(I18n.DISCOVER_RADIO,
          0,252,true,false,false),
         I18n.discoverOptionTarget(
          I18n.DISCOVER_SIMILAR,20,252,true,false,true),
         I18n.discoverOptionTarget(I18n.DISCOVER_SHORT,
          20,1930,true,false,false),
         I18n.discoverOptionTarget(I18n.DISCOVER_SHORT,
          20,252,true,false,false),
         I18n.discoverOptionTarget(I18n.DISCOVER_SHORT,
          20,0,true,false,false),
         I18n.discoverOptionTarget(I18n.DISCOVER_RADIO,
          20,252,false,false,false)};
        for(String t592:composed592){
         StringBuilder en592=new StringBuilder();
         StringBuilder ar592=new StringBuilder();
         for(String part592:t592.split(" · ")){
          if(en592.length()>0)en592.append(" · ");
          if(ar592.length()>0)ar592.append(" · ");
          en592.append(I18n.tr(part592,"en"));
          ar592.append(I18n.tr(part592,"ar"));
         }
         ok(noHebrew(en592.toString()),
          "592ui composed en "+t592);
         ok(noHebrew(ar592.toString()),
          "592ui composed ar "+t592);
         ok(noHebrew(I18n.tr(t592,"en")),
          "592ui whole en "+t592);
         ok(noHebrew(I18n.tr(t592,"ar")),
          "592ui whole ar "+t592);
        }
        // אריח בקבוצת נגינה ותרגול, התפריט נשאר
        // פתוח מתחת לדיאלוג, אריח ישיר בראש
        // התפריט במקום גרסאות קצרות, אייקון וקיצור
        // לא נופלים ל־•
        String[] labels592={
         I18n.discoverTileLabel(2,20,false,0,252,true),
         I18n.discoverTileLabel(19,20,false,2,252,true),
         I18n.discoverTileLabel(0,1,false,0,1930,true),
         I18n.discoverTileLabel(-1,20,false,0,252,true),
         I18n.discoverTileLabel(-1,0,false,0,1930,true),
         I18n.discoverTileLabel(-1,0,false,0,0,true),
         I18n.discoverTileLabel(2,20,false,0,252,false)};
        for(String label592:labels592){
         eq(Logic.playerMenuGroup(label592),3,
          "592ui group play practice "+label592);
         ok(Logic.playerMenuStaysOpen(label592),
          "592ui menu stays open "+label592);
         eq(Logic.shortActionLabel(label592),
          "גלה מהשיר","592ui short label "+label592);
         eq(Logic.actionIcon(label592),"◎",
          "592ui icon "+label592);
        }
        eq(Logic.PLAYER_MENU_DIRECT_KEYS.length,3,
         "592ui direct three");
        eq(Logic.PLAYER_MENU_DIRECT_KEYS[1],"גלה מהשיר",
         "592ui direct discover replaces short");
        for(String label592:labels592){
         ok(label592.contains(
          Logic.PLAYER_MENU_DIRECT_KEYS[1]),
          "592ui tile is direct "+label592);
         ok(!label592.contains(
          Logic.PLAYER_MENU_DIRECT_KEYS[0])
          &&!label592.contains(
          Logic.PLAYER_MENU_DIRECT_KEYS[2]),
          "592ui tile not other direct "+label592);
        }
        ok(!Logic.playerMenuStaysOpen(
          "▶ נגינה ותרגול (9)"),
         "592ui group label not stays open");
        // המסך באמת מחובר: אריח חי אחד במקום
        // שלושה מפוזרים, צ'יפ קצרה פותח אותו
        // דיאלוג, תצוגה חיה 48dp, לא זמין דהוי־
        // קריא עם סיבה בלי לסגור, מיקוד חוזר לאריח
        try{
            String main592=new String(
             java.nio.file.Files.readAllBytes(
              java.nio.file.Paths.get(
               "src/com/shirarabic/app/MainActivity.java")),
              java.nio.charset.StandardCharsets.UTF_8);
            String[] uses592={
             "private int discoverQueueIndex()",
             "private String discoverMenuLabel()",
             "private String discoverTileDisplayNow()",
             "private String discoverPreviewShown()",
             "private void focusDiscoverTileInMenu()",
             "private void showDiscoverDialog()",
             "labels.add(discoverMenuLabel());",
             "actions.add(() -> showDiscoverDialog());",
             "I18n.discoverTileDisplay(",
             ".discoverStateText(",
             ".discoverOptionTarget(kind,",
             "I18n.discoverPreviewText(qi,",
             "Logic.discoverNextIndex(qi, size,",
             "if (label.contains(\"גלה מהשיר:\"))"
              +" return \"\";",
             "|| label.contains(\"גלה מהשיר:\")",
             "v -> showDiscoverDialog());"};
            for(String u592:uses592)
                ok(main592.contains(u592),
                 "592ui use "+u592);
            ok(main592.indexOf(
              "labels.add(discoverMenuLabel());")
             ==main592.lastIndexOf(
                 "labels.add(discoverMenuLabel());"),
             "592ui one discover tile only");
            ok(!main592.contains(
              "labels.add(\"גרסאות קצרות לשיר\")")
             &&!main592.contains(
                 "labels.add(\"רדיו מהשיר\")")
             &&!main592.contains(
                 "labels.add(\"שירים דומים\")"),
             "592ui three scattered tiles gone");
            ok(!main592.contains(
              "shortChip.setOnClickListener("
              +"v -> searchShortVersions())"),
             "592ui short chip no blind search");
            int from592=main592.indexOf(
             "private int discoverQueueIndex()");
            int to592=main592.indexOf(
             "תווית אריח חיה: המהירות",from592);
            String body592=from592>=0&&to592>from592
             ?main592.substring(from592,to592):"";
            ok(!body592.isEmpty()
             &&body592.contains(
                 "if (currentSong == null) return;")
             &&body592.contains("dp(48)")
             &&body592.contains("setContentDescription")
             &&body592.contains(
                 "ACCESSIBILITY_LIVE_REGION_POLITE")
             &&body592.contains("effectiveFontPercent()")
             &&body592.contains("unavailableTextAlpha()")
             &&body592.contains(
                 "targets[i].setText(targetText)")
             &&body592.contains(
                 "preview.setSingleLine(false)")
             &&body592.contains(
                 "target.setSingleLine(false)")
             &&!body592.contains("preview.setMaxLines")
             &&!body592.contains("target.setMaxLines")
             &&!body592.contains("preview.setEllipsize")
             &&!body592.contains("target.setEllipsize")
             &&body592.contains("toast(why, Toast.LENGTH_LONG)")
             &&body592.contains("startRadio(currentSong);")
             &&body592.contains("loadSimilar(similarBoxView);")
             &&body592.contains("searchShortVersions();")
             &&body592.contains(
                 "uiHandler.postDelayed(tick, 500);")
             &&body592.contains(
                 "uiHandler.removeCallbacks(tick);")
             &&body592.contains(
                 "refreshPlayerMenuInPlace()")
             &&body592.contains("focusDiscoverTileInMenu()")
             &&body592.contains("store.guestMode()")
             &&body592.contains("online()")
             &&body592.contains("focusMode")
             &&!body592.contains("guestBlocked")
             &&!body592.contains("videoUnlocked")
             &&!body592.contains("תמונ")
             &&!body592.contains("וידאו")
             &&!body592.contains("רומנטי"),
             "592ui dialog 48dp kosher=regular");
        }catch(Exception e592){
            ok(false,"592ui read main "+e592);
        }
        return TestMain.passed-before592;
    }
}
