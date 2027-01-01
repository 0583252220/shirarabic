package com.shirarabic.app;
import java.util.*;
// UI מועדפים, דירוג ורשימות: קודם שלושה
// מקומות מפוזרים בתפריט הנגן וסביבו פעלו בלי
// מצב אחד ובלי יעד לפני הקשה („+ הוסף
// לפלייליסט“ בלי לדעת באילו רשימות השיר כבר
// נמצא וכמה שירים בכל אחת, ובאורח האריח דהה
// בלי לפתוח ובשיר מקומי ההוספה נכשלה בשקט,
// אריח דירוג נפרד שסגר בכל הקשה, מועדפים רק
// בלב קטן ובדיאלוג ההורדה). עכשיו אריח חי
// אחד ודיאלוג דק אחד עם מצב, תצוגת שיר ויעד
// כן לפני כל הקשה. כשר ורגיל אותו נקי.
final class Test594Ui {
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
        int before594=TestMain.passed;
        // כוכבים מבוקרים 0–5, בלי חריגה מגיבוי
        eq(I18n.favRateStars(0),"☆☆☆☆☆",
         "594ui stars zero");
        eq(I18n.favRateStars(3),"★★★☆☆",
         "594ui stars three");
        eq(I18n.favRateStars(5),"★★★★★",
         "594ui stars five");
        eq(I18n.favRateStars(9),"★★★★★",
         "594ui stars clamped high");
        eq(I18n.favRateStars(-2),"☆☆☆☆☆",
         "594ui stars clamped low");
        // חלקי מצב מבוקרים, יחיד/רבים/אפס
        eq(I18n.favRateFavPart(true),"במועדפים ✓",
         "594ui fav part on");
        eq(I18n.favRateFavPart(false),
         "עוד לא במועדפים","594ui fav part off");
        eq(I18n.favRateRatingPart(4),"★★★★☆",
         "594ui rating part");
        eq(I18n.favRateRatingPart(0),"לא דורג",
         "594ui rating part none");
        eq(I18n.favRatePlaylistPart(0,0),
         "עוד אין פלייליסטים",
         "594ui playlist part no lists");
        eq(I18n.favRatePlaylistPart(0,3),
         "לא בפלייליסט",
         "594ui playlist part not in");
        eq(I18n.favRatePlaylistPart(1,3),
         "פלייליסט אחד עם השיר",
         "594ui playlist part one");
        eq(I18n.favRatePlaylistPart(2,3),
         "2 פלייליסטים עם השיר",
         "594ui playlist part two");
        eq(I18n.favRatePlaylistPart(-1,-2),
         "עוד אין פלייליסטים",
         "594ui playlist part clamped");
        // אריח חי אחד: מצב אמיתי, או כן באורח
        eq(I18n.favRateTileLabel(true,3,2,4,false),
         "♥ מועדפים, דירוג ורשימות: במועדפים ✓"
         +" · ★★★☆☆ · 2 פלייליסטים עם השיר",
         "594ui tile full");
        eq(I18n.favRateTileLabel(false,0,0,0,false),
         "♥ מועדפים, דירוג ורשימות:"
         +" עוד לא במועדפים · לא דורג"
         +" · עוד אין פלייליסטים",
         "594ui tile empty");
        eq(I18n.favRateTileLabel(false,0,0,2,true),
         "♥ מועדפים, דירוג ורשימות:"
         +" עוד לא במועדפים · לא דורג"
         +" · לא בפלייליסט"
         +" · באורח שמירות אישיות לא נשמרות",
         "594ui tile guest");
        eq(I18n.favRateTileLabel(true,5,1,1,true),
         "♥ מועדפים, דירוג ורשימות: במועדפים ✓"
         +" · ★★★★★ · פלייליסט אחד עם השיר"
         +" · באורח שמירות אישיות לא נשמרות",
         "594ui tile full guest");
        // ערך קצר לאריח עצמו
        eq(I18n.favRateTileDisplay(true,3,2,false),
         "♥ מועדפים ודירוג: ♥✓ · ★3 · רשימות 2",
         "594ui display full");
        eq(I18n.favRateTileDisplay(false,0,0,false),
         "♥ מועדפים ודירוג: אין עדיין",
         "594ui display empty");
        eq(I18n.favRateTileDisplay(false,0,0,true),
         "♥ מועדפים ודירוג: אורח",
         "594ui display guest");
        eq(I18n.favRateTileDisplay(true,0,0,true),
         "♥ מועדפים ודירוג: ♥✓ · אורח",
         "594ui display fav guest");
        eq(I18n.favRateTileDisplay(false,4,0,false),
         "♥ מועדפים ודירוג: ★4",
         "594ui display rating only");
        // מצב כן בראש הדיאלוג
        eq(I18n.favRateStateText(true,3,2,4,
          false,true),
         "במועדפים ✓ · הדירוג שלך: ★★★☆☆"
         +" · 2 פלייליסטים עם השיר",
         "594ui state full");
        eq(I18n.favRateStateText(false,0,0,0,
          false,true),
         "עוד לא במועדפים"
         +" · עוד לא דירגת את השיר הזה"
         +" · עוד אין פלייליסטים",
         "594ui state empty");
        eq(I18n.favRateStateText(false,0,0,2,
          true,true),
         "עוד לא במועדפים"
         +" · עוד לא דירגת את השיר הזה"
         +" · לא בפלייליסט"
         +" · באורח שמירות אישיות לא נשמרות"
         +" · קריאת המצב עובדת גם באורח",
         "594ui state guest");
        eq(I18n.favRateStateText(false,2,0,1,
          false,false),
         "עוד לא במועדפים · הדירוג שלך: ★★☆☆☆"
         +" · לא בפלייליסט"
         +" · השיר הזה לא נשמר במועדפים"
         +" וברשימות",
         "594ui state local song");
        // תצוגה חיה: מצב בכותרת, שמות רשימות
        // בגוף כפי שהם, או כן כשאין
        eq(I18n.favRatePreviewText(true,3,2,4,
          "טראב · בוקר"),
         "במועדפים ✓ · ★★★☆☆"
         +" · 2 פלייליסטים עם השיר\nטראב · בוקר",
         "594ui preview names");
        eq(I18n.favRatePreviewText(false,0,0,0,""),
         "עוד לא במועדפים · לא דורג"
         +" · עוד אין פלייליסטים"
         +"\nעוד אין פלייליסטים — אפשר ליצור"
         +" רשימה חדשה",
         "594ui preview no lists");
        eq(I18n.favRatePreviewText(false,0,0,3,""),
         "עוד לא במועדפים · לא דורג"
         +" · לא בפלייליסט"
         +"\nהשיר עוד לא בפלייליסט אחד",
         "594ui preview not in");
        eq(I18n.favRatePreviewText(true,5,1,2,
          "  ערב  "),
         "במועדפים ✓ · ★★★★★"
         +" · פלייליסט אחד עם השיר\nערב",
         "594ui preview trimmed name");
        // כותרות דרך עם מצב נראה לפני הקשה
        eq(I18n.favRateOptionLabel(I18n.FAVR_FAV,
          true,3,0,false),
         "מועדפים — השיר שמור ✓",
         "594ui label fav on");
        eq(I18n.favRateOptionLabel(I18n.FAVR_FAV,
          false,0,0,false),
         "מועדפים — שמירת השיר",
         "594ui label fav off");
        eq(I18n.favRateOptionLabel(I18n.FAVR_RATE,
          false,3,3,false),
         "דירוג — הדירוג שלך ✓",
         "594ui label rate current");
        eq(I18n.favRateOptionLabel(I18n.FAVR_RATE,
          false,3,5,false),
         "דירוג — בחירת כוכבים",
         "594ui label rate choose");
        eq(I18n.favRateOptionLabel(I18n.FAVR_CLEAR,
          false,3,0,false),
         "ניקוי דירוג — חזרה לבלי דירוג",
         "594ui label clear");
        eq(I18n.favRateOptionLabel(I18n.FAVR_NEW,
          false,0,0,false),
         "רשימה חדשה — יצירה והוספת השיר",
         "594ui label new");
        eq(I18n.favRateOptionLabel(I18n.FAVR_LIST,
          false,0,0,true),
         "פלייליסט — השיר בפנים ✓",
         "594ui label list in");
        eq(I18n.favRateOptionLabel(I18n.FAVR_LIST,
          false,0,0,false),
         "פלייליסט — הוספת השיר",
         "594ui label list out");
        // ספירת רשימה וכפתורים עם ✓/יעד
        eq(I18n.favRateListCountPart(0),
         "רשימה ריקה","594ui count empty");
        eq(I18n.favRateListCountPart(1),
         "שיר אחד ברשימה","594ui count one");
        eq(I18n.favRateListCountPart(12),
         "12 שירים ברשימה","594ui count many");
        eq(I18n.favRateButtonLabel(I18n.FAVR_FAV,
          true,3,0,"",0,false),
         "♥ במועדפים ✓ · הקשה מסירה",
         "594ui button fav on");
        eq(I18n.favRateButtonLabel(I18n.FAVR_FAV,
          false,0,0,"",0,false),
         "♡ הוסף למועדפים",
         "594ui button fav off");
        eq(I18n.favRateButtonLabel(I18n.FAVR_RATE,
          false,3,3,"",0,false),
         "★★★☆☆ · הדירוג שלך ✓",
         "594ui button rate current");
        eq(I18n.favRateButtonLabel(I18n.FAVR_RATE,
          false,3,5,"",0,false),
         "★★★★★ · דרג 5 כוכבים",
         "594ui button rate five");
        eq(I18n.favRateButtonLabel(I18n.FAVR_RATE,
          false,0,1,"",0,false),
         "★☆☆☆☆ · דרג 1 כוכבים",
         "594ui button rate one");
        eq(I18n.favRateButtonLabel(I18n.FAVR_CLEAR,
          false,3,0,"",0,false),
         "✕ נקה דירוג","594ui button clear");
        eq(I18n.favRateButtonLabel(I18n.FAVR_NEW,
          false,0,0,"",0,false),
         "＋ רשימה חדשה · השיר יתווסף אליה",
         "594ui button new");
        eq(I18n.favRateButtonLabel(I18n.FAVR_LIST,
          false,0,0,"טראב",12,true),
         "✓ ״טראב״ · 12 שירים ברשימה"
         +" · הקשה מסירה",
         "594ui button list in");
        eq(I18n.favRateButtonLabel(I18n.FAVR_LIST,
          false,0,0,"בוקר",1,false),
         "＋ ״בוקר״ · שיר אחד ברשימה"
         +" · הקשה מוסיפה",
         "594ui button list out");
        eq(I18n.favRateButtonLabel(I18n.FAVR_LIST,
          false,0,0,"חדשה",0,false),
         "＋ ״חדשה״ · רשימה ריקה · הקשה מוסיפה",
         "594ui button list empty");
        // סיבות כנות לפני הקשה
        eq(I18n.favRateOptionUnavailable(
          I18n.FAVR_FAV,0,0,true,true),
         "במצב אורח מועדפים לא נשמרים",
         "594ui why fav guest");
        eq(I18n.favRateOptionUnavailable(
          I18n.FAVR_FAV,0,0,false,false),
         "השיר הזה לא נשמר במועדפים וברשימות",
         "594ui why fav local");
        eq(I18n.favRateOptionUnavailable(
          I18n.FAVR_FAV,0,0,false,true),"",
         "594ui why fav ok");
        eq(I18n.favRateOptionUnavailable(
          I18n.FAVR_RATE,3,5,true,true),
         "במצב אורח דירוג לא נשמר",
         "594ui why rate guest");
        eq(I18n.favRateOptionUnavailable(
          I18n.FAVR_RATE,3,3,false,true),
         "זה כבר הדירוג שלך",
         "594ui why rate current");
        eq(I18n.favRateOptionUnavailable(
          I18n.FAVR_RATE,3,5,false,false),"",
         "594ui why rate local ok");
        eq(I18n.favRateOptionUnavailable(
          I18n.FAVR_CLEAR,0,0,false,true),
         "עוד לא דירגת את השיר הזה",
         "594ui why clear none");
        eq(I18n.favRateOptionUnavailable(
          I18n.FAVR_CLEAR,3,0,true,true),
         "במצב אורח דירוג לא נשמר",
         "594ui why clear guest");
        eq(I18n.favRateOptionUnavailable(
          I18n.FAVR_CLEAR,3,0,false,true),"",
         "594ui why clear ok");
        eq(I18n.favRateOptionUnavailable(
          I18n.FAVR_NEW,0,0,true,true),
         "במצב אורח רשימות לא נשמרות",
         "594ui why new guest");
        eq(I18n.favRateOptionUnavailable(
          I18n.FAVR_LIST,0,0,false,false),
         "השיר הזה לא נשמר במועדפים וברשימות",
         "594ui why list local");
        eq(I18n.favRateOptionUnavailable(
          I18n.FAVR_LIST,0,0,false,true),"",
         "594ui why list ok");
        // יעד כן לפני כל הקשה
        eq(I18n.favRateOptionTarget(I18n.FAVR_FAV,
          true,3,0,false,4,false,true),
         "השיר יוסר מהמועדפים"
         +" · הדיאלוג נשאר פתוח"
         +" ואפשר להחזיר מיד",
         "594ui target fav remove");
        eq(I18n.favRateOptionTarget(I18n.FAVR_FAV,
          false,0,0,false,0,false,true),
         "השיר יישמר במועדפים"
         +" · הדיאלוג נשאר פתוח",
         "594ui target fav add");
        eq(I18n.favRateOptionTarget(I18n.FAVR_RATE,
          false,3,5,false,4,false,true),
         "הדירוג יהיה 5 כוכבים"
         +" · משפיע על מיקס וגילוי"
         +" · הדיאלוג נשאר פתוח",
         "594ui target rate");
        eq(I18n.favRateOptionTarget(I18n.FAVR_CLEAR,
          false,3,0,false,4,false,true),
         "הכוכבים ★★★☆☆ יימחקו"
         +" · אפשר לדרג שוב מיד"
         +" · הדיאלוג נשאר פתוח",
         "594ui target clear");
        eq(I18n.favRateOptionTarget(I18n.FAVR_NEW,
          false,0,0,false,0,false,true),
         "ייפתח שם לרשימה הראשונה"
         +" · השיר יתווסף אליה מיד",
         "594ui target new first");
        eq(I18n.favRateOptionTarget(I18n.FAVR_NEW,
          false,0,0,false,3,false,true),
         "ייפתח שם לרשימה חדשה"
         +" · השיר יתווסף אליה מיד",
         "594ui target new");
        eq(I18n.favRateOptionTarget(I18n.FAVR_LIST,
          false,0,0,true,3,false,true),
         "השיר יוסר מהרשימה הזו"
         +" · הדיאלוג נשאר פתוח"
         +" ואפשר להחזיר מיד",
         "594ui target list remove");
        eq(I18n.favRateOptionTarget(I18n.FAVR_LIST,
          false,0,0,false,3,false,true),
         "השיר יתווסף לרשימה הזו"
         +" · הדיאלוג נשאר פתוח",
         "594ui target list add");
        eq(I18n.favRateOptionTarget(I18n.FAVR_FAV,
          false,0,0,false,3,true,true),
         "במצב אורח מועדפים לא נשמרים"
         +" · אפשר לבחור דרך אחרת",
         "594ui target fav guest");
        eq(I18n.favRateOptionTarget(I18n.FAVR_RATE,
          false,3,3,false,3,false,true),
         "זה כבר הדירוג שלך"
         +" · אפשר לבחור דרך אחרת",
         "594ui target rate current");
        // יעדי מקטעים
        eq(I18n.favRateRatingSectionTarget(3,false),
         "הדירוג שלך: ★★★☆☆"
         +" · הקשה על כוכב אחר משנה מיד",
         "594ui section rating");
        eq(I18n.favRateRatingSectionTarget(0,false),
         "עוד לא דירגת את השיר הזה"
         +" · הקשה על כוכבים מדרגת מיד",
         "594ui section rating none");
        eq(I18n.favRateRatingSectionTarget(0,true),
         "עוד לא דירגת את השיר הזה"
         +" · הקשה על כוכבים מדרגת מיד"
         +" · במצב אורח דירוג לא נשמר",
         "594ui section rating guest");
        eq(I18n.favRateListsSectionTarget(2,4,
          false,true),
         "2 פלייליסטים עם השיר"
         +" · הקשה על רשימה מוסיפה"
         +" או מסירה את השיר",
         "594ui section lists");
        eq(I18n.favRateListsSectionTarget(0,0,
          false,true),
         "עוד אין פלייליסטים"
         +" · אפשר ליצור רשימה חדשה"
         +" והשיר יתווסף אליה",
         "594ui section lists none");
        eq(I18n.favRateListsSectionTarget(0,2,
          true,true),
         "לא בפלייליסט"
         +" · הקשה על רשימה מוסיפה"
         +" או מסירה את השיר"
         +" · במצב אורח רשימות לא נשמרות",
         "594ui section lists guest");
        eq(I18n.favRateListsSectionTarget(0,2,
          false,false),
         "השיר הזה לא נשמר במועדפים וברשימות"
         +" · אפשר לבחור דרך אחרת",
         "594ui section lists local");
        // נקי: בלי תמונות/וידאו/רומנטי בכל דרך
        String[] clean594={
         I18n.favRateTileLabel(true,3,2,4,true),
         I18n.favRateTileDisplay(true,3,2,true),
         I18n.favRateStateText(true,3,2,4,true,
          false),
         I18n.favRateOptionLabel(I18n.FAVR_FAV,
          true,3,0,false),
         I18n.favRateOptionLabel(I18n.FAVR_RATE,
          false,3,3,false),
         I18n.favRateOptionLabel(I18n.FAVR_NEW,
          false,0,0,false),
         I18n.favRateButtonLabel(I18n.FAVR_LIST,
          false,0,0,"טראב",12,true),
         I18n.favRateOptionTarget(I18n.FAVR_FAV,
          true,3,0,false,4,false,true),
         I18n.favRateOptionTarget(I18n.FAVR_RATE,
          false,3,5,false,4,false,true),
         I18n.favRateListsSectionTarget(2,4,
          true,true)};
        for(String s594:clean594){
         ok(!s594.contains("תמונ")
          &&!s594.contains("וידאו")
          &&!s594.contains("רומנטי"),
          "594ui clean "+s594);
        }
        // תרגומי EN/AR מלאים, חלק־חלק כמו במסך
        String[] tr594={
         "♥ מועדפים, דירוג ורשימות",
         "מועדפים, דירוג ורשימות לשיר הזה",
         "השיר הזה","רשימות — הוספה והסרה",
         "מועדפים — השיר שמור ✓",
         "מועדפים — שמירת השיר",
         "דירוג — הדירוג שלך ✓",
         "דירוג — בחירת כוכבים",
         "ניקוי דירוג — חזרה לבלי דירוג",
         "רשימה חדשה — יצירה והוספת השיר",
         "פלייליסט — השיר בפנים ✓",
         "פלייליסט — הוספת השיר",
         "♥ במועדפים ✓ · הקשה מסירה",
         "♡ הוסף למועדפים","✕ נקה דירוג",
         "＋ רשימה חדשה","השיר יתווסף אליה",
         "הדירוג שלך ✓","עוד לא במועדפים",
         "לא דורג","עוד אין פלייליסטים",
         "לא בפלייליסט","פלייליסט אחד עם השיר",
         "רשימה ריקה","שיר אחד ברשימה",
         "השיר עוד לא בפלייליסט אחד",
         "לא זמין כרגע","סגור","נבחר"};
        for(String s594:tr594){
         ok(!I18n.tr(s594,"en").equals(s594)
          &&noHebrew(I18n.tr(s594,"en")),
          "594ui en "+s594);
         ok(!I18n.tr(s594,"ar").equals(s594)
          &&noHebrew(I18n.tr(s594,"ar")),
          "594ui ar "+s594);
        }
        // וגם מחרוזות מורכבות שלמות כמו שהן מוצגות
        String[] composed594={
         I18n.favRateTileLabel(true,3,2,4,false),
         I18n.favRateTileLabel(false,0,0,0,false),
         I18n.favRateTileLabel(false,0,0,2,true),
         I18n.favRateTileLabel(true,5,1,1,true),
         I18n.favRateTileDisplay(true,3,2,false),
         I18n.favRateTileDisplay(true,0,0,true),
         I18n.favRateTileDisplay(false,0,0,false),
         I18n.favRateTileDisplay(false,0,0,true),
         I18n.favRateStateText(true,3,2,4,false,
          true),
         I18n.favRateStateText(false,0,0,2,true,
          true),
         I18n.favRateStateText(false,2,0,1,false,
          false),
         I18n.favRateButtonLabel(I18n.FAVR_RATE,
          false,3,5,"",0,false),
         I18n.favRateButtonLabel(I18n.FAVR_RATE,
          false,3,3,"",0,false),
         I18n.favRateButtonLabel(I18n.FAVR_NEW,
          false,0,0,"",0,false),
         I18n.favRateOptionTarget(I18n.FAVR_FAV,
          true,3,0,false,4,false,true),
         I18n.favRateOptionTarget(I18n.FAVR_FAV,
          false,0,0,false,3,true,true),
         I18n.favRateOptionTarget(I18n.FAVR_RATE,
          false,3,5,false,4,false,true),
         I18n.favRateOptionTarget(I18n.FAVR_RATE,
          false,3,3,false,3,false,true),
         I18n.favRateOptionTarget(I18n.FAVR_CLEAR,
          false,3,0,false,4,false,true),
         I18n.favRateOptionTarget(I18n.FAVR_NEW,
          false,0,0,false,0,false,true),
         I18n.favRateOptionTarget(I18n.FAVR_LIST,
          false,0,0,true,3,false,true),
         I18n.favRateOptionTarget(I18n.FAVR_LIST,
          false,0,0,false,3,false,false),
         I18n.favRateRatingSectionTarget(3,false),
         I18n.favRateRatingSectionTarget(0,true),
         I18n.favRateListsSectionTarget(2,4,false,
          true),
         I18n.favRateListsSectionTarget(0,0,false,
          true),
         I18n.favRateListsSectionTarget(0,2,true,
          true),
         I18n.favRateListsSectionTarget(0,2,false,
          false)};
        for(String t594:composed594){
         StringBuilder en594=new StringBuilder();
         StringBuilder ar594=new StringBuilder();
         for(String part594:t594.split(" · ")){
          if(en594.length()>0)en594.append(" · ");
          if(ar594.length()>0)ar594.append(" · ");
          en594.append(I18n.tr(part594,"en"));
          ar594.append(I18n.tr(part594,"ar"));
         }
         ok(noHebrew(en594.toString()),
          "594ui composed en "+t594);
         ok(noHebrew(ar594.toString()),
          "594ui composed ar "+t594);
         ok(noHebrew(I18n.tr(t594,"en")),
          "594ui whole en "+t594);
         ok(noHebrew(I18n.tr(t594,"ar")),
          "594ui whole ar "+t594);
        }
        // כותרת תצוגה מורכבת מתורגמת חלק־חלק
        String head594=I18n.favRatePreviewText(
         true,3,2,4,"");
        ok(noHebrew(I18n.tr(head594,"en")),
         "594ui preview head en");
        ok(noHebrew(I18n.tr(head594,"ar")),
         "594ui preview head ar");
        // אריח בקבוצת שיתוף ושמירה, נשאר פתוח
        // מתחת לדיאלוג, לא אריח ישיר בראש התפריט
        String[] labels594={
         I18n.favRateTileLabel(true,3,2,4,false),
         I18n.favRateTileLabel(false,0,0,0,false),
         I18n.favRateTileLabel(false,0,0,2,true)};
        for(String label594:labels594){
         eq(Logic.playerMenuGroup(label594),4,
          "594ui group share save "+label594);
         ok(Logic.playerMenuStaysOpen(label594),
          "594ui stays open "+label594);
         for(String key594:
             Logic.PLAYER_MENU_DIRECT_KEYS){
          ok(!label594.contains(key594),
           "594ui tile not direct "+label594);
         }
        }
        // המסך באמת מחובר: אריח חי אחד במקום
        // פלייליסט/דירוג מפוזרים, דיאלוג 48dp עם
        // תצוגה חיה, לא זמין דהוי־קריא עם סיבה
        // בלי לסגור, מיקוד חוזר לאריח
        try{
            String main594=new String(
             java.nio.file.Files.readAllBytes(
              java.nio.file.Paths.get(
               "src/com/shirarabic/app/MainActivity.java")),
              java.nio.charset.StandardCharsets.UTF_8);
            String[] uses594={
             "private String favRateMenuLabel()",
             "private String favRateTileDisplayNow()",
             "private String favRatePreviewShown()",
             "private void focusFavRateTileInMenu()",
             "private void showFavRateDialog()",
             "labels.add(favRateMenuLabel());",
             "actions.add(() -> showFavRateDialog());",
             "favRateTileDisplayNow()",
             ".favRateStateText(fav, rating,",
             ".favRateOptionTarget(I18n.FAVR_FAV,",
             "I18n.favRatePreviewText(",
             "store.playlistNames()",
             "store.toggleFavorite(",
             "store.setRating(currentSong.id, stars);",
             "store.removeFromPlaylist(",
             "store.addToPlaylist(",
             "store.createPlaylist("};
            for(String u594:uses594)
                ok(main594.contains(u594),
                 "594ui use "+u594);
            ok(main594.indexOf(
              "labels.add(favRateMenuLabel());")
             ==main594.lastIndexOf(
                 "labels.add(favRateMenuLabel());"),
             "594ui one favrate tile only");
            ok(!main594.contains(
              "labels.add(\"+ הוסף לפלייליסט\");")
             &&!main594.contains(
                 "labels.add(ratingMenuLabel(currentSong));"),
             "594ui scattered tiles gone");
            int from594=main594.indexOf(
             "private int[] favRateCounts()");
            int to594=main594.indexOf(
             "תווית אריח חיה: המהירות",from594);
            String body594=from594>=0&&to594>from594
             ?main594.substring(from594,to594):"";
            ok(!body594.isEmpty()
             &&body594.contains(
                 "if (currentSong == null) return;")
             &&body594.contains("dp(48)")
             &&body594.contains("setContentDescription")
             &&body594.contains(
                 "ACCESSIBILITY_LIVE_REGION_POLITE")
             &&body594.contains("effectiveFontPercent()")
             &&body594.contains("unavailableTextAlpha()")
             &&body594.contains(
                 "preview.setSingleLine(false)")
             &&body594.contains(
                 "target.setSingleLine(false)")
             &&!body594.contains("preview.setMaxLines")
             &&!body594.contains("target.setMaxLines")
             &&!body594.contains("preview.setEllipsize")
             &&!body594.contains("target.setEllipsize")
             &&body594.contains("setSelected(fav)")
             &&body594.contains(
                 "setSelected(inList[i])")
             &&body594.contains("toast(why,")
             &&body594.contains(
                 "uiHandler.postDelayed(tick, 500);")
             &&body594.contains(
                 "uiHandler.removeCallbacks(tick);")
             &&body594.contains(
                 "refreshPlayerMenuInPlace()")
             &&body594.contains(
                 "focusFavRateTileInMenu()")
             &&body594.contains("store.guestMode()")
             &&body594.contains("Logic.savableSong(")
             &&!body594.contains("guestBlocked")
             &&!body594.contains("videoUnlocked")
             &&!body594.contains("תמונ")
             &&!body594.contains("וידאו")
             &&!body594.contains("רומנטי"),
             "594ui dialog 48dp kosher=regular");
        }catch(Exception e594){
            ok(false,"594ui read main "+e594);
        }
        return TestMain.passed-before594;
    }
}
