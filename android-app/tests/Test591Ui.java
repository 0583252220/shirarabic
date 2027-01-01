package com.shirarabic.app;
import java.util.*;
// UI מילים ומקורות: קודם שלושה אריחים מפוזרים
// בתפריט הנגן (זיהוי שמיעה מקומי ליד הערבית,
// ✎ הדבק מילים ו↻ חפש מילים שוב ליד הסנכרון)
// פעלו מיד בעיוורון, בלי לדעת מקור/ספירה/
// מתוזמן או משוער ומה כל הקשה תעשה; שמיעה
// בלי מילים שתקה. עכשיו אריח חי אחד ודיאלוג
// דק אחד עם מצב כן, תצוגה חיה מהשורה הנוכחית
// ויעד כן לפני כל הקשה. כיול נשאר
// בדיאלוג הסנכרון והכיול. כשר ורגיל נקי.
final class Test591Ui {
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
        int before591=TestMain.passed;
        // תזמון כן מהספירות האמיתיות, כל הצירופים
        eq(I18n.lyricsTimingText(42,42,0,0),"מתוזמן",
         "591ui timing timed");
        eq(I18n.lyricsTimingText(42,0,42,0),
         "תזמון משוער","591ui timing estimated");
        eq(I18n.lyricsTimingText(42,0,0,42),
         "בלי תזמון","591ui timing untimed");
        eq(I18n.lyricsTimingText(42,30,12,0),
         "מתוזמן חלקית · חלק משוער",
         "591ui timing timed estimated");
        eq(I18n.lyricsTimingText(42,30,0,12),
         "מתוזמן חלקית · חלק בלי תזמון",
         "591ui timing timed untimed");
        eq(I18n.lyricsTimingText(42,0,30,12),
         "חלק משוער · חלק בלי תזמון",
         "591ui timing estimated untimed");
        eq(I18n.lyricsTimingText(42,20,12,10),
         "מתוזמן חלקית · חלק משוער"
         +" · חלק בלי תזמון",
         "591ui timing all three");
        eq(I18n.lyricsTimingText(0,0,0,0),"",
         "591ui timing empty");
        eq(I18n.lyricsTimingText(3,-1,-2,-3),
         "בלי תזמון","591ui timing negative clamped");
        eq(I18n.lyricsTimingShort(42,42,0,0),"מתוזמן",
         "591ui timing short timed");
        eq(I18n.lyricsTimingShort(42,0,42,0),"משוער",
         "591ui timing short estimated");
        eq(I18n.lyricsTimingShort(42,0,0,42),
         "בלי תזמון","591ui timing short untimed");
        eq(I18n.lyricsTimingShort(42,30,12,0),"חלקית",
         "591ui timing short mixed");
        eq(I18n.lyricsTimingShort(0,0,0,0),"",
         "591ui timing short empty");
        // מקור אמיתי או כן־לא־ידוע, לא מנוחש
        eq(I18n.lyricsSourceText("כתוביות ידניות"),
         "כתוביות ידניות","591ui source real");
        eq(I18n.lyricsSourceText(""),"מקור לא ידוע",
         "591ui source empty");
        eq(I18n.lyricsSourceText(null),"מקור לא ידוע",
         "591ui source null");
        eq(I18n.lyricsSourceText("  מאגר  "),"מאגר",
         "591ui source trimmed");
        // מקור ממוזג אמיתי מהשורות עצמן
        java.util.List<Net.Line> merged591=
         java.util.Arrays.asList(
          new Net.Line("نسم علينا",65,
           "כתוביות ידניות+שמיעה",false),
          new Net.Line("يا ليل",80,"מאגר",true));
        eq(Logic.mergedSourceLabel(merged591),
         "כתוביות ידניות · שמיעה · מאגר",
         "591ui merged source real");
        // אריח חי אחד: מקור/ספירה/תזמון לפני
        // ההקשה, או כן כשמחפש/אין מילים עדיין
        eq(I18n.lyricsTileLabel("כתוביות ידניות",
          42,42,0,0,false),
         "א מילים ומקורות: כתוביות ידניות"
         +" · 42 שורות · מתוזמן",
         "591ui tile timed");
        eq(I18n.lyricsTileLabel("מאגר",42,0,42,0,false),
         "א מילים ומקורות: מאגר · 42 שורות"
         +" · תזמון משוער",
         "591ui tile estimated");
        eq(I18n.lyricsTileLabel(
          "כתוביות ידניות · שמיעה · מאגר",
          42,30,12,0,false),
         "א מילים ומקורות: כתוביות ידניות"
         +" · שמיעה · מאגר · 42 שורות"
         +" · מתוזמן חלקית · חלק משוער",
         "591ui tile merged mixed");
        eq(I18n.lyricsTileLabel("",7,0,0,7,false),
         "א מילים ומקורות: מקור לא ידוע"
         +" · 7 שורות · בלי תזמון",
         "591ui tile unknown untimed");
        eq(I18n.lyricsTileLabel("",0,0,0,0,true),
         "א מילים ומקורות: מחפש מילים אמינות…",
         "591ui tile searching");
        eq(I18n.lyricsTileLabel("",0,0,0,0,false),
         "א מילים ומקורות: אין מילים עדיין",
         "591ui tile no lyrics");
        eq(I18n.lyricsTileLabel("מאגר",42,42,0,0,true),
         "א מילים ומקורות: מאגר · 42 שורות · מתוזמן",
         "591ui tile searching with lines keeps state");
        eq(I18n.lyricsTileDisplay("כתוביות ידניות",
          42,42,0,0,false),
         "א מילים: כתוביות ידניות · 42 · מתוזמן",
         "591ui display timed");
        eq(I18n.lyricsTileDisplay(
          "כתוביות ידניות · שמיעה · מאגר",
          42,30,12,0,false),
         "א מילים: כתוביות ידניות · 42 · חלקית",
         "591ui display first source mixed");
        eq(I18n.lyricsTileDisplay(
          "מילים שהדבקת · תזמון משוער",
          10,0,10,0,false),
         "א מילים: מילים שהדבקת · 10 · משוער",
         "591ui display pasted estimated");
        eq(I18n.lyricsTileDisplay("",0,0,0,0,true),
         "א מילים: מחפש…","591ui display searching");
        eq(I18n.lyricsTileDisplay("",0,0,0,0,false),
         "א מילים: אין מילים","591ui display no lyrics");
        // מצב כן בראש הדיאלוג: חיפוש/מקור/ספירה/
        // תזמון/שורה/מיסוך, בלי שעון רץ
        eq(I18n.lyricsStateText("כתוביות ידניות",
          42,42,0,0,false,false,2),
         "כתוביות ידניות · 42 שורות · מתוזמן"
         +" · שורה 3","591ui state timed line");
        eq(I18n.lyricsStateText("כתוביות ידניות",
          42,42,0,0,false,true,2),
         "כתוביות ידניות · 42 שורות · מתוזמן"
         +" · שורה 3 · מוסתר לתרגול"
         +" — התצוגה ממוסכת",
         "591ui state hidden line");
        eq(I18n.lyricsStateText("מאגר",42,0,42,0,
          false,false,-1),
         "מאגר · 42 שורות · תזמון משוער"
         +" · עוד אין שורה נוכחית",
         "591ui state estimated no current");
        eq(I18n.lyricsStateText("מאגר",42,42,0,0,
          true,false,2),
         "מחפש מילים אמינות… · מאגר · 42 שורות"
         +" · מתוזמן · שורה 3",
         "591ui state searching with lines");
        eq(I18n.lyricsStateText("",0,0,0,0,
          true,false,-1),
         "מחפש מילים אמינות… · אין מילים עדיין",
         "591ui state searching empty");
        eq(I18n.lyricsStateText("",0,0,0,0,
          false,false,-1),
         "אין מילים עדיין · בחר דרך להביא מילים",
         "591ui state no lyrics");
        eq(I18n.lyricsStateText("",0,0,0,0,
          false,true,-1),
         "אין מילים עדיין · בחר דרך להביא מילים",
         "591ui state hidden no lyrics");
        // דרכים עם הסבר כן על הכותרת עצמה
        eq(I18n.lyricsOptionLabel(I18n.LYRICS_RETRY),
         "חיפוש מילים מחדש — כל המקורות לפי הסדר",
         "591ui option retry");
        eq(I18n.lyricsOptionLabel(I18n.LYRICS_PASTE),
         "הדבקת מילים — ידנית, שורה בכל שורה",
         "591ui option paste");
        eq(I18n.lyricsOptionLabel(I18n.LYRICS_HEARING),
         "זיהוי שמיעה מקומי — תיקון שורה מהקול שלך",
         "591ui option hearing");
        eq(I18n.lyricsButtonLabel(I18n.LYRICS_RETRY),
         "↻ חפש מילים שוב","591ui button retry");
        eq(I18n.lyricsButtonLabel(I18n.LYRICS_PASTE),
         "✎ הדבק מילים","591ui button paste");
        eq(I18n.lyricsButtonLabel(I18n.LYRICS_HEARING),
         "◉ זיהוי שמיעה מקומי","591ui button hearing");
        // סיבה כנה כפי שהקוד באמת: חיפוש בלי רשת,
        // הדבקה באורח, שמיעה בלי מילים; השאר זמין
        eq(I18n.lyricsOptionUnavailable(
          I18n.LYRICS_RETRY,true,false,true),"",
         "591ui retry available");
        eq(I18n.lyricsOptionUnavailable(
          I18n.LYRICS_RETRY,false,true,true),"",
         "591ui retry guest no lyrics available");
        eq(I18n.lyricsOptionUnavailable(
          I18n.LYRICS_RETRY,true,false,false),
         "אין אינטרנט כרגע","591ui retry offline");
        eq(I18n.lyricsOptionUnavailable(
          I18n.LYRICS_RETRY,false,true,false),
         "אין אינטרנט כרגע",
         "591ui retry offline guest no lyrics");
        eq(I18n.lyricsOptionUnavailable(
          I18n.LYRICS_PASTE,true,false,false),"",
         "591ui paste offline available");
        eq(I18n.lyricsOptionUnavailable(
          I18n.LYRICS_PASTE,false,false,true),"",
         "591ui paste no lyrics available");
        eq(I18n.lyricsOptionUnavailable(
          I18n.LYRICS_PASTE,true,true,true),
         "במצב אורח מילים שהודבקו לא נשמרות",
         "591ui paste guest");
        eq(I18n.lyricsOptionUnavailable(
          I18n.LYRICS_HEARING,true,false,false),"",
         "591ui hearing offline available");
        eq(I18n.lyricsOptionUnavailable(
          I18n.LYRICS_HEARING,true,true,true),"",
         "591ui hearing guest available");
        eq(I18n.lyricsOptionUnavailable(
          I18n.LYRICS_HEARING,false,false,true),
         "עוד אין מילים לשיר הזה",
         "591ui hearing no lyrics");
        eq(I18n.lyricsOptionUnavailable(
          I18n.LYRICS_HEARING,false,true,false),
         "עוד אין מילים לשיר הזה",
         "591ui hearing no lyrics guest offline");
        // יעד כן לפני הקשה בכל צירוף מרכזי: סדר
        // מקורות, מיזוג, כישלון לא מוחק, תיקון
        // אישי, אורח מוצג־לא־נשמר, אישור שמיעה
        String order591=" · כתוביות ערביות ביוטיוב"
         +" ← מאגר מתוזמן ← תיאור"
         +" · מקורות נוספים מתמזגים אם נמצאו";
        eq(I18n.lyricsOptionTarget(I18n.LYRICS_RETRY,
          true,false,true,false,false),
         "יחפש מחדש בלי המטמון"+order591
         +" · אם לא יימצאו מילים אמינות,"
         +" הנוכחיות נשארות"
         +" · תיקון אישי לא יידרס",
         "591ui target retry lines");
        eq(I18n.lyricsOptionTarget(I18n.LYRICS_RETRY,
          false,false,true,false,false),
         "יחפש מחדש בלי המטמון"+order591
         +" · אם לא יימצאו מילים אמינות,"
         +" השיר יישאר בלי מילים",
         "591ui target retry no lyrics");
        eq(I18n.lyricsOptionTarget(I18n.LYRICS_RETRY,
          true,true,true,true,false),
         "החיפוש הנוכחי יתחיל מחדש"
         +" · יחפש מחדש בלי המטמון"+order591
         +" · אם לא יימצאו מילים אמינות,"
         +" הנוכחיות נשארות"
         +" · תיקון אישי לא יידרס"
         +" · באורח המילים יוצגו אבל לא יישמרו",
         "591ui target retry searching guest");
        eq(I18n.lyricsOptionTarget(I18n.LYRICS_RETRY,
          true,false,false,false,false),
         "אין אינטרנט כרגע · אפשר לבחור דרך אחרת",
         "591ui target retry offline");
        eq(I18n.lyricsOptionTarget(I18n.LYRICS_PASTE,
          true,false,false,false,false),
         "ייפתח שדה להדבקת מילים בערבית,"
         +" שורה בכל שורה"
         +" · יחליף את המילים הנוכחיות"
         +" ויישמר לשיר הזה"
         +" · זמנים בשורות נשמרים, ובלי זמנים"
         +" התזמון משוער",
         "591ui target paste replace");
        eq(I18n.lyricsOptionTarget(I18n.LYRICS_PASTE,
          false,false,true,false,false),
         "ייפתח שדה להדבקת מילים בערבית,"
         +" שורה בכל שורה"
         +" · המילים יישמרו לשיר הזה"
         +" · זמנים בשורות נשמרים, ובלי זמנים"
         +" התזמון משוער",
         "591ui target paste new");
        eq(I18n.lyricsOptionTarget(I18n.LYRICS_PASTE,
          false,true,true,false,false),
         "במצב אורח מילים שהודבקו לא נשמרות"
         +" · אפשר לבחור דרך אחרת",
         "591ui target paste guest");
        eq(I18n.lyricsOptionTarget(
          I18n.LYRICS_HEARING,
          true,false,false,false,false),
         "ייפתח זיהוי שמיעה של המכשיר"
         +" עם העדפת אופליין"
         +" · שרים שורה בערבית"
         +" · השורה התואמת ביותר תוצע לתיקון"
         +" · לפני החלפה יוצג אישור",
         "591ui target hearing");
        eq(I18n.lyricsOptionTarget(
          I18n.LYRICS_HEARING,
          true,true,true,false,true),
         "ייפתח זיהוי שמיעה של המכשיר"
         +" עם העדפת אופליין"
         +" · שרים שורה בערבית"
         +" · השורה התואמת ביותר תוצע לתיקון"
         +" · לפני החלפה יוצג אישור"
         +" · אישור התיקון מראה את השורה"
         +" · באורח התיקון יוצג אבל לא יישמר",
         "591ui target hearing guest hidden");
        eq(I18n.lyricsOptionTarget(
          I18n.LYRICS_HEARING,
          false,false,true,false,false),
         "עוד אין מילים לשיר הזה"
         +" · אפשר לבחור דרך אחרת",
         "591ui target hearing no lyrics");
        // תצוגה חיה מהשורה הנוכחית, ממוסכת
        // בתרגול גם לקורא המסך בלי דליפה
        eq(I18n.lyricsPreviewText(2,42,false,false,
          "נסם עלינא","نسم علينا",65),
         "שורה 3 · 1:05\nנסם עלינא\nنسم علينا",
         "591ui preview line");
        String masked591=I18n.lyricsPreviewText(
         2,42,false,true,"נסם עלינא","نسم علينا",65);
        eq(masked591,"שורה 3 · 1:05\n••• •••••\n•••",
         "591ui preview masked");
        ok(!masked591.contains("נסם")
         &&!masked591.contains("עלינא")
         &&!masked591.contains("نسم")
         &&!masked591.contains("علينا"),
         "591ui preview masked no leak");
        eq(I18n.lyricsPreviewText(-1,42,false,false,
          "","",12),
         "עוד אין שורה נוכחית",
         "591ui preview no current");
        eq(I18n.lyricsPreviewText(-1,0,true,false,
          "","",0),
         "מחפש מילים אמינות…",
         "591ui preview searching");
        eq(I18n.lyricsPreviewText(-1,0,false,true,
          "","",0),
         "אין מילים עדיין","591ui preview no lyrics");
        eq(I18n.lyricsPreviewText(0,3,false,false,
          "נסם","",0),
         "שורה 1 · 0:00\nנסם",
         "591ui preview no arabic");
        eq(I18n.lyricsPreviewText(0,3,false,true,
          "","نسم",0),
         "שורה 1 · 0:00\n•••",
         "591ui preview masked arabic only");
        // בלי אזכור תמונות/וידאו ובלי רומנטי בשום
        // מחרוזת של האריח/הדיאלוג — כשר ורגיל נקי
        String[] clean591={
         I18n.lyricsTileLabel("כתוביות",42,42,0,0,false),
         I18n.lyricsTileLabel("",0,0,0,0,true),
         I18n.lyricsTileLabel("",0,0,0,0,false),
         I18n.lyricsTileDisplay("מאגר",42,0,42,0,false),
         I18n.lyricsTileDisplay("",0,0,0,0,true),
         I18n.lyricsTileDisplay("",0,0,0,0,false),
         I18n.lyricsStateText("תיאור",42,30,12,0,
          true,true,2),
         I18n.lyricsStateText("",0,0,0,0,
          false,false,-1),
         I18n.lyricsOptionLabel(I18n.LYRICS_RETRY),
         I18n.lyricsOptionLabel(I18n.LYRICS_PASTE),
         I18n.lyricsOptionLabel(I18n.LYRICS_HEARING),
         I18n.lyricsButtonLabel(I18n.LYRICS_RETRY),
         I18n.lyricsButtonLabel(I18n.LYRICS_PASTE),
         I18n.lyricsButtonLabel(I18n.LYRICS_HEARING),
         I18n.lyricsOptionTarget(I18n.LYRICS_RETRY,
          true,true,true,true,false),
         I18n.lyricsOptionTarget(I18n.LYRICS_PASTE,
          true,false,true,false,false),
         I18n.lyricsOptionTarget(I18n.LYRICS_HEARING,
          true,true,true,false,true)};
        for(String s591:clean591){
         ok(!s591.contains("תמונ")
          &&!s591.contains("וידאו")
          &&!s591.contains("רומנטי"),
          "591ui clean "+s591);
        }
        // תרגומי EN/AR מלאים, חלק־חלק כמו במסך
        String[] tr591={"א מילים ומקורות",
         "מה אפשר לעשות עם המילים","השורה הנוכחית",
         "חיפוש מילים מחדש — כל המקורות לפי הסדר",
         "הדבקת מילים — ידנית, שורה בכל שורה",
         "זיהוי שמיעה מקומי — תיקון שורה מהקול שלך",
         "↻ חפש מילים שוב","✎ הדבק מילים",
         "◉ זיהוי שמיעה מקומי",
         "עוד אין מילים לשיר הזה",
         "במצב אורח מילים שהודבקו לא נשמרות",
         "אין אינטרנט כרגע","לא זמין כרגע","סגור"};
        for(String s591:tr591){
         ok(!I18n.tr(s591,"en").equals(s591)
          &&noHebrew(I18n.tr(s591,"en")),
          "591ui en "+s591);
         ok(!I18n.tr(s591,"ar").equals(s591)
          &&noHebrew(I18n.tr(s591,"ar")),
          "591ui ar "+s591);
        }
        // וגם מחרוזות מורכבות שלמות כמו שהן מוצגות
        String[] composed591={
         I18n.lyricsTileLabel("כתוביות ידניות",
          42,42,0,0,false),
         I18n.lyricsTileLabel(
          "כתוביות ידניות · שמיעה · מאגר",
          42,30,12,0,false),
         I18n.lyricsTileLabel(
          "מילים שהדבקת · תזמון משוער",
          10,0,10,0,false),
         I18n.lyricsTileLabel("",7,0,0,7,false),
         I18n.lyricsTileLabel("",0,0,0,0,true),
         I18n.lyricsTileLabel("",0,0,0,0,false),
         I18n.lyricsTileDisplay("כתוביות ידניות",
          42,42,0,0,false),
         I18n.lyricsTileDisplay("מאגר",42,0,42,0,false),
         I18n.lyricsTileDisplay("",0,0,0,0,true),
         I18n.lyricsTileDisplay("",0,0,0,0,false),
         I18n.lyricsStateText("כתוביות ידניות",
          42,42,0,0,false,true,2),
         I18n.lyricsStateText("מאגר",42,0,42,0,
          true,false,-1),
         I18n.lyricsStateText("",0,0,0,0,
          true,false,-1),
         I18n.lyricsStateText("",0,0,0,0,
          false,false,-1),
         I18n.lyricsOptionTarget(I18n.LYRICS_RETRY,
          true,false,true,false,false),
         I18n.lyricsOptionTarget(I18n.LYRICS_RETRY,
          false,true,true,true,false),
         I18n.lyricsOptionTarget(I18n.LYRICS_RETRY,
          true,false,false,false,false),
         I18n.lyricsOptionTarget(I18n.LYRICS_PASTE,
          true,false,true,false,false),
         I18n.lyricsOptionTarget(I18n.LYRICS_PASTE,
          false,false,true,false,false),
         I18n.lyricsOptionTarget(I18n.LYRICS_PASTE,
          true,true,true,false,false),
         I18n.lyricsOptionTarget(I18n.LYRICS_HEARING,
          true,false,true,false,false),
         I18n.lyricsOptionTarget(I18n.LYRICS_HEARING,
          true,true,true,false,true),
         I18n.lyricsOptionTarget(I18n.LYRICS_HEARING,
          false,false,true,false,false),
         // כותרת התצוגה מתורגמת, גוף השורה לא
         "שורה 3 · 1:05"};
        for(String t591:composed591){
         StringBuilder en591=new StringBuilder();
         StringBuilder ar591=new StringBuilder();
         for(String part591:t591.split(" · ")){
          if(en591.length()>0)en591.append(" · ");
          if(ar591.length()>0)ar591.append(" · ");
          en591.append(I18n.tr(part591,"en"));
          ar591.append(I18n.tr(part591,"ar"));
         }
         ok(noHebrew(en591.toString()),
          "591ui composed en "+t591);
         ok(noHebrew(ar591.toString()),
          "591ui composed ar "+t591);
         ok(noHebrew(I18n.tr(t591,"en")),
          "591ui whole en "+t591);
         ok(noHebrew(I18n.tr(t591,"ar")),
          "591ui whole ar "+t591);
        }
        // אריח בקבוצת תעתיק ומילים, התפריט נשאר
        // פתוח מתחת לדיאלוג, לא אריח ישיר בראש
        // התפריט, אייקון וקיצור לא נופלים ל־•
        String[] labels591={
         I18n.lyricsTileLabel("כתוביות ידניות",
          42,42,0,0,false),
         I18n.lyricsTileLabel("מאגר",42,0,42,0,false),
         I18n.lyricsTileLabel("תיאור",42,30,12,0,false),
         I18n.lyricsTileLabel("שמיעה",42,42,0,0,false),
         I18n.lyricsTileLabel("",0,0,0,0,true),
         I18n.lyricsTileLabel("",0,0,0,0,false)};
        for(String label591:labels591){
         eq(Logic.playerMenuGroup(label591),2,
          "591ui group translit lyrics "+label591);
         ok(Logic.playerMenuStaysOpen(label591),
          "591ui menu stays open "+label591);
         eq(Logic.shortActionLabel(label591),
          "מילים ומקורות","591ui short label "+label591);
         eq(Logic.actionIcon(label591),"א",
          "591ui icon "+label591);
         for(String key591:
             Logic.PLAYER_MENU_DIRECT_KEYS){
          ok(!label591.contains(key591),
           "591ui tile not direct "+key591);
         }
        }
        ok(!Logic.playerMenuStaysOpen(
          "א תעתיק ומילים (9)"),
         "591ui group label not stays open");
        // המסך באמת מחובר: אריח חי אחד במקום
        // שלושה מפוזרים, סנכרון וכיול נשאר, תצוגה
        // חיה 48dp, לא זמין דהוי־קריא עם סיבה
        // בלי לסגור, מיקוד חוזר לאריח
        try{
            String main591=new String(
             java.nio.file.Files.readAllBytes(
              java.nio.file.Paths.get(
               "src/com/shirarabic/app/MainActivity.java")),
              java.nio.charset.StandardCharsets.UTF_8);
            String[] uses591={
             "private int[] lyricsTimingCounts()",
             "private String lyricsMenuLabel()",
             "private String lyricsTileDisplayNow()",
             "private String lyricsPreviewShown()",
             "private void focusLyricsTileInMenu()",
             "private void showLyricsDialog()",
             "labels.add(lyricsMenuLabel());",
             "actions.add(() -> showLyricsDialog());",
             "I18n.lyricsTileDisplay(",
             "I18n.lyricsStateText(",
             ".lyricsOptionTarget(kind,",
             "I18n.lyricsPreviewText(idx,",
             "Logic.mergedSourceLabel(",
             "if (label.contains(\"מילים ומקורות:\"))"
              +" return \"\";",
             "|| label.contains(\"מילים ומקורות:\")",
             "labels.add(syncMenuLabel());",
             "actions.add(() -> showSyncDialog());"};
            for(String u591:uses591)
                ok(main591.contains(u591),"591ui use "+u591);
            ok(main591.indexOf(
              "labels.add(lyricsMenuLabel());")
             ==main591.lastIndexOf(
                 "labels.add(lyricsMenuLabel());"),
             "591ui one lyrics tile only");
            ok(!main591.contains(
              "labels.add(\"זיהוי שמיעה מקומי\")")
             &&!main591.contains(
                 "labels.add(\"✎ הדבק מילים\")")
             &&!main591.contains(
                 "labels.add(\"↻ חפש מילים שוב\")"),
             "591ui three scattered tiles gone");
            int from591=main591.indexOf(
             "private int[] lyricsTimingCounts()");
            int to591=main591.indexOf(
             "תווית אריח חיה: המהירות",from591);
            String body591=from591>=0&&to591>from591
             ?main591.substring(from591,to591):"";
            ok(!body591.isEmpty()
             &&body591.contains(
                 "if (currentSong == null) return;")
             &&body591.contains("dp(48)")
             &&body591.contains("setContentDescription")
             &&body591.contains(
                 "ACCESSIBILITY_LIVE_REGION_POLITE")
             &&body591.contains("effectiveFontPercent()")
             &&body591.contains("unavailableTextAlpha()")
             &&body591.contains(
                 "targets[i].setText(targetText)")
             &&body591.contains(
                 "preview.setSingleLine(false)")
             &&body591.contains(
                 "target.setSingleLine(false)")
             &&!body591.contains("preview.setMaxLines")
             &&!body591.contains("target.setMaxLines")
             &&!body591.contains("preview.setEllipsize")
             &&!body591.contains("target.setEllipsize")
             &&body591.contains("toast(why, Toast.LENGTH_LONG)")
             &&body591.contains("retryLyrics();")
             &&body591.contains("askPasteLyrics();")
             &&body591.contains("startHearingCorrection();")
             &&!body591.contains("askAlignLine")
             &&body591.contains(
                 "uiHandler.postDelayed(tick, 500);")
             &&body591.contains(
                 "uiHandler.removeCallbacks(tick);")
             &&body591.contains(
                 "refreshPlayerMenuInPlace()")
             &&body591.contains("focusLyricsTileInMenu()")
             &&body591.contains("hideTranslitPractice")
             &&body591.contains("store.guestMode()")
             &&body591.contains("online()")
             &&!body591.contains("guestBlocked")
             &&!body591.contains("videoUnlocked")
             &&!body591.contains("תמונ")
             &&!body591.contains("וידאו")
             &&!body591.contains("רומנטי"),
             "591ui dialog 48dp kosher=regular");
        }catch(Exception e591){
            ok(false,"591ui read main "+e591);
        }
        return TestMain.passed-before591;
    }
}
