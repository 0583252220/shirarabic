package com.shirarabic.app;
import java.util.*;
// UI תפריט שורת־שיר: קודם ⋮ בכל שורה
// בבית/חיפוש/ספרייה/דף־זמר היה עיוור
// („אפשרויות: שם“) והתפריט רשימת
// setItems של שמונה פעולות בלי מצב חי
// ממוקד, בלי תצוגה חיה ובלי יעד כן לפני
// הקשה, ולא־זמין נסגר עם טוסט אחריה.
// עכשיו אריח ⋮ חי אחד ודיאלוג דק אחד עם
// שמור/מועדפים/דירוג/תור/רשימות ויעד כן
// לפני כל הקשה.
final class Test604Ui {
    static void eq(Object g,Object w,String n){TestMain.eq(g,w,n);}
    static void ok(boolean c,String n){TestMain.ok(c,n);}
    static boolean noHebrew(String s){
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
        ok(noHebrew(I18n.tr(he,"en")),n+" en whole: "
         +I18n.tr(he,"en"));
        ok(noHebrew(I18n.tr(he,"ar")),n+" ar whole: "
         +I18n.tr(he,"ar"));
    }

    static int run(){
        int before604=TestMain.passed;
        // אריח ⋮ חי אחד: שמור, מועדפים,
        // דירוג ומקום בתור לפני ההקשה,
        // או כן כשעוד אין כלום ובאורח
        eq(I18n.rowMenuTileLabel(
            true,false,false,true,3,
            false,false,false,3,20,false),
         "אפשרויות שיר: שמור באפליקציה ✓"
         +" · במועדפים ✓ · דירוג ★3"
         +" · מקום בתור 3/20",
         "604ui tile full");
        eq(I18n.rowMenuTileLabel(
            false,false,false,false,0,
            false,false,false,0,0,false),
         "אפשרויות שיר: עוד לא שמור באפליקציה"
         +" · עוד לא במועדפים · לא דורג"
         +" · התור ריק",
         "604ui tile missing");
        eq(I18n.rowMenuTileLabel(
            true,true,false,false,0,
            false,false,true,2,5,true),
         "אפשרויות שיר: ממתין להשלמת המילים"
         +" · עוד לא במועדפים · לא דורג"
         +" · כבר הבא בתור"
         +" · באורח שמירות אישיות לא נשמרות",
         "604ui tile pending guest next");
        eq(I18n.rowMenuTileLabel(
            false,false,true,true,5,
            true,true,false,1,1,false),
         "אפשרויות שיר: משלים מילים לאופליין…"
         +" · במועדפים ✓ · דירוג ★5"
         +" · מתנגן עכשיו",
         "604ui tile fetching playing");
        eq(I18n.rowMenuTileLabel(
            true,false,false,false,0,
            true,false,false,1,4,false),
         "אפשרויות שיר: שמור באפליקציה ✓"
         +" · עוד לא במועדפים · לא דורג"
         +" · השיר הנוכחי, מושהה",
         "604ui tile current paused");
        // מקום בתור: נוכחי/הבא קודם למספר
        eq(I18n.rowMenuQueuePart(
            true,true,false,1,4),
         "מתנגן עכשיו","604ui queue playing");
        eq(I18n.rowMenuQueuePart(
            true,false,false,1,4),
         "השיר הנוכחי, מושהה",
         "604ui queue paused");
        eq(I18n.rowMenuQueuePart(
            false,false,true,2,4),
         "כבר הבא בתור","604ui queue next");
        eq(I18n.rowMenuQueuePart(
            false,false,false,3,4),
         "מקום בתור 3/4","604ui queue place");
        eq(I18n.rowMenuQueuePart(
            false,false,false,0,4),
         "השיר לא בתור הנוכחי",
         "604ui queue not in");
        // מצב כן בראש הדיאלוג
        eq(I18n.rowMenuStateText(
            "4:32",true,false,false,true,3,
            false,false,false,3,20,1,4,false),
         "משך 4:32 · שמור באפליקציה ✓"
         +" · במועדפים ✓"
         +" · הדירוג שלך: ★★★☆☆"
         +" · מקום בתור 3/20"
         +" · פלייליסט אחד עם השיר",
         "604ui state full");
        eq(I18n.rowMenuStateText(
            "",false,false,false,false,0,
            false,false,false,0,0,0,0,true),
         "משך לא ידוע"
         +" · עוד לא שמור באפליקציה"
         +" · עוד לא במועדפים"
         +" · עוד לא דירגת את השיר הזה"
         +" · התור ריק · עוד אין פלייליסטים"
         +" · באורח שמירות אישיות לא נשמרות"
         +" · קריאה, תור ושיתוף עובדים באורח",
         "604ui state guest empty");
        eq(I18n.rowMenuStateText(
            "1:02:03",true,true,false,false,0,
            true,false,false,1,1,2,2,false),
         "משך 1:02:03 · ממתין להשלמת המילים"
         +" · עוד לא במועדפים"
         +" · עוד לא דירגת את השיר הזה"
         +" · השיר הנוכחי, מושהה"
         +" · 2 פלייליסטים עם השיר",
         "604ui state pending lists");
        // כותרות עם מצב אמיתי לכל דרך
        eq(I18n.rowMenuOptionLabel(
            I18n.ROW_SAVE,true,false,false,
            false,0,false,false,0,0,0,"4:32"),
         "⬇ שמור ✓ · הסר מהשמורים"
         +" — הקשה מסירה",
         "604ui label save saved");
        eq(I18n.rowMenuOptionLabel(
            I18n.ROW_SAVE,true,true,false,
            false,0,false,false,0,0,0,"4:32"),
         "⬇ שמור ✓ · ממתין להשלמת המילים"
         +" — הקשה מסירה",
         "604ui label save pending");
        eq(I18n.rowMenuOptionLabel(
            I18n.ROW_SAVE,false,false,true,
            false,0,false,false,0,0,0,"4:32"),
         "⬇ משלים מילים לאופליין…"
         +" — חכה להשלמה",
         "604ui label save fetching");
        eq(I18n.rowMenuOptionLabel(
            I18n.ROW_SAVE,false,false,false,
            false,0,false,false,0,0,0,"4:32"),
         "⬇ הורדה ושמירה"
         +" — מילים ותעתיק באפליקציה",
         "604ui label save new");
        eq(I18n.rowMenuOptionLabel(
            I18n.ROW_FAV,false,false,false,
            true,0,false,false,0,0,0,""),
         "♥ במועדפים ✓ · הסר — הקשה מסירה",
         "604ui label fav in");
        eq(I18n.rowMenuOptionLabel(
            I18n.ROW_FAV,false,false,false,
            false,0,false,false,0,0,0,""),
         "♡ הוסף למועדפים"
         +" — נשמר בספרייה שלך",
         "604ui label fav add");
        eq(I18n.rowMenuOptionLabel(
            I18n.ROW_RATE,false,false,false,
            false,3,false,false,0,0,0,""),
         "★ דירוג: ★★★☆☆"
         +" — הקשה פותחת כוכבים",
         "604ui label rate rated");
        eq(I18n.rowMenuOptionLabel(
            I18n.ROW_RATE,false,false,false,
            false,0,false,false,0,0,0,""),
         "★ דירוג: לא דורג"
         +" — הקשה פותחת כוכבים",
         "604ui label rate none");
        eq(I18n.rowMenuOptionLabel(
            I18n.ROW_NEXT,false,false,false,
            false,0,true,false,1,4,0,""),
         "⏭ נגן הבא — כבר מתנגן",
         "604ui label next current");
        eq(I18n.rowMenuOptionLabel(
            I18n.ROW_NEXT,false,false,false,
            false,0,false,true,2,4,0,""),
         "⏭ נגן הבא — כבר הבא בתור",
         "604ui label next already");
        eq(I18n.rowMenuOptionLabel(
            I18n.ROW_NEXT,false,false,false,
            false,0,false,false,4,4,0,""),
         "⏭ נגן הבא — יעבור בתור"
         +" למיד אחרי הנוכחי",
         "604ui label next move");
        eq(I18n.rowMenuOptionLabel(
            I18n.ROW_NEXT,false,false,false,
            false,0,false,false,0,4,0,""),
         "⏭ נגן הבא — מיד אחרי השיר הנוכחי",
         "604ui label next new");
        eq(I18n.rowMenuOptionLabel(
            I18n.ROW_QUEUE,false,false,false,
            false,0,false,false,3,20,0,""),
         "＋ הוסף לתור — כבר בתור, מקום 3/20",
         "604ui label queue in");
        eq(I18n.rowMenuOptionLabel(
            I18n.ROW_QUEUE,false,false,false,
            false,0,false,false,0,20,0,""),
         "＋ הוסף לתור — לסוף התור, מקום 21",
         "604ui label queue end");
        eq(I18n.rowMenuOptionLabel(
            I18n.ROW_PLAYLIST,false,false,false,
            false,0,false,false,0,0,4,""),
         "▤ הוסף לרשימה — 4 רשימות לבחירה",
         "604ui label playlist some");
        eq(I18n.rowMenuOptionLabel(
            I18n.ROW_PLAYLIST,false,false,false,
            false,0,false,false,0,0,0,""),
         "▤ הוסף לרשימה — עוד אין רשימות,"
         +" אפשר ליצור",
         "604ui label playlist none");
        eq(I18n.rowMenuOptionLabel(
            I18n.ROW_SHARE,false,false,false,
            false,0,false,false,0,0,0,""),
         "↗ שתף שיר — שם השיר והקישור",
         "604ui label share");
        eq(I18n.rowMenuOptionLabel(
            I18n.ROW_INFO,false,false,false,
            false,0,false,false,0,0,0,"4:32"),
         "ⓘ מידע על השיר — משך 4:32",
         "604ui label info");
        eq(I18n.rowMenuOptionLabel(
            I18n.ROW_INFO,false,false,false,
            false,0,false,false,0,0,0,""),
         "ⓘ מידע על השיר — משך לא ידוע",
         "604ui label info unknown");
        // כפתורים עם מצב/יעד אמיתי
        eq(I18n.rowMenuOptionButtonLabel(
            I18n.ROW_SAVE,true,false,0,0),
         "⬇ הסר מהשמורים","604ui button save rm");
        eq(I18n.rowMenuOptionButtonLabel(
            I18n.ROW_SAVE,false,false,0,0),
         "⬇ הורדה ושמירה","604ui button save add");
        eq(I18n.rowMenuOptionButtonLabel(
            I18n.ROW_FAV,false,true,0,0),
         "♥ הסר מהמועדפים","604ui button fav rm");
        eq(I18n.rowMenuOptionButtonLabel(
            I18n.ROW_FAV,false,false,0,0),
         "♡ הוסף למועדפים","604ui button fav add");
        eq(I18n.rowMenuOptionButtonLabel(
            I18n.ROW_RATE,false,false,3,0),
         "★ שנה דירוג","604ui button rate change");
        eq(I18n.rowMenuOptionButtonLabel(
            I18n.ROW_RATE,false,false,0,0),
         "★ דרג בכוכבים","604ui button rate new");
        eq(I18n.rowMenuOptionButtonLabel(
            I18n.ROW_NEXT,false,false,0,4),
         "⏭ נגן הבא","604ui button next");
        eq(I18n.rowMenuOptionButtonLabel(
            I18n.ROW_QUEUE,false,false,0,20),
         "＋ לסוף התור · מקום 21",
         "604ui button queue place");
        eq(I18n.rowMenuOptionButtonLabel(
            I18n.ROW_PLAYLIST,false,false,0,0),
         "▤ הוסף לרשימה","604ui button playlist");
        eq(I18n.rowMenuOptionButtonLabel(
            I18n.ROW_SHARE,false,false,0,0),
         "↗ שתף שיר","604ui button share");
        eq(I18n.rowMenuOptionButtonLabel(
            I18n.ROW_INFO,false,false,0,0),
         "ⓘ מידע על השיר","604ui button info");
        // סיבה כנה לפני הקשה לכל דרך
        eq(I18n.rowMenuOptionUnavailable(
            I18n.ROW_SAVE,false,false,
            false,true,false,false,0),"",
         "604ui save ok");
        eq(I18n.rowMenuOptionUnavailable(
            I18n.ROW_SAVE,false,false,
            true,true,false,false,0),
         "במצב אורח שמירה לא נשמרת",
         "604ui save guest");
        eq(I18n.rowMenuOptionUnavailable(
            I18n.ROW_SAVE,false,true,
            false,true,false,false,0),
         "משלים מילים לאופליין…",
         "604ui save fetching");
        eq(I18n.rowMenuOptionUnavailable(
            I18n.ROW_SAVE,false,false,
            false,false,false,false,0),
         "השיר הזה לא נשמר באפליקציה",
         "604ui save unsavable");
        eq(I18n.rowMenuOptionUnavailable(
            I18n.ROW_SAVE,true,false,
            false,false,false,false,0),"",
         "604ui save remove unsavable ok");
        eq(I18n.rowMenuOptionUnavailable(
            I18n.ROW_FAV,false,false,
            true,true,false,false,0),
         "במצב אורח מועדפים לא נשמרים",
         "604ui fav guest");
        eq(I18n.rowMenuOptionUnavailable(
            I18n.ROW_FAV,false,false,
            false,false,false,false,0),
         "השיר הזה לא נשמר במועדפים וברשימות",
         "604ui fav unsavable");
        eq(I18n.rowMenuOptionUnavailable(
            I18n.ROW_RATE,false,false,
            true,true,false,false,0),
         "במצב אורח דירוג לא נשמר",
         "604ui rate guest");
        eq(I18n.rowMenuOptionUnavailable(
            I18n.ROW_NEXT,false,false,
            false,true,true,false,1),
         "השיר כבר מתנגן",
         "604ui next current");
        eq(I18n.rowMenuOptionUnavailable(
            I18n.ROW_NEXT,false,false,
            false,true,false,true,2),
         "כבר הבא בתור",
         "604ui next already");
        eq(I18n.rowMenuOptionUnavailable(
            I18n.ROW_NEXT,false,false,
            true,true,false,false,4),"",
         "604ui next guest ok");
        eq(I18n.rowMenuOptionUnavailable(
            I18n.ROW_QUEUE,false,false,
            false,true,false,false,3),
         "כבר בתור","604ui queue already");
        eq(I18n.rowMenuOptionUnavailable(
            I18n.ROW_QUEUE,false,false,
            true,true,false,false,0),"",
         "604ui queue guest ok");
        eq(I18n.rowMenuOptionUnavailable(
            I18n.ROW_PLAYLIST,false,false,
            true,true,false,false,0),
         "במצב אורח רשימות לא נשמרות",
         "604ui playlist guest");
        eq(I18n.rowMenuOptionUnavailable(
            I18n.ROW_PLAYLIST,false,false,
            false,false,false,false,0),
         "השיר הזה לא נשמר במועדפים וברשימות",
         "604ui playlist unsavable");
        eq(I18n.rowMenuOptionUnavailable(
            I18n.ROW_SHARE,false,false,
            true,false,false,false,0),"",
         "604ui share guest ok");
        eq(I18n.rowMenuOptionUnavailable(
            I18n.ROW_INFO,false,false,
            true,false,false,false,0),"",
         "604ui info guest ok");
        // יעד כן לפני הקשה לכל דרך
        eq(I18n.rowMenuOptionTarget(
            I18n.ROW_SAVE,false,false,0,
            true,true,0,20,0,false,""),
         "השיר יישמר באפליקציה"
         +" · המילים והתעתיק יושלמו לשמירה"
         +" בלי אינטרנט"
         +" · הניגון עצמו דורש אינטרנט"
         +" · הדיאלוג נשאר פתוח"
         +" · הניגון לא משתנה",
         "604ui target save add");
        eq(I18n.rowMenuOptionTarget(
            I18n.ROW_SAVE,true,false,0,
            false,true,0,20,0,false,""),
         "השיר יוסר מהשמורים"
         +" · הדיאלוג נשאר פתוח"
         +" ואפשר להחזיר מיד"
         +" · הניגון לא משתנה",
         "604ui target save remove");
        eq(I18n.rowMenuOptionTarget(
            I18n.ROW_FAV,false,true,0,
            false,false,0,0,0,false,""),
         "השיר יוסר מהמועדפים"
         +" · הדיאלוג נשאר פתוח"
         +" ואפשר להחזיר מיד"
         +" · הניגון לא משתנה",
         "604ui target fav remove");
        eq(I18n.rowMenuOptionTarget(
            I18n.ROW_FAV,false,false,0,
            false,false,0,0,0,false,""),
         "השיר יישמר במועדפים"
         +" · הדיאלוג נשאר פתוח"
         +" · הניגון לא משתנה",
         "604ui target fav add");
        eq(I18n.rowMenuOptionTarget(
            I18n.ROW_RATE,false,false,3,
            true,true,0,4,0,false,""),
         "הדיאלוג ייסגר וייפתחו כוכבי הדירוג"
         +" · הדירוג שלך: ★★★☆☆"
         +" · הניגון ממשיך כפי שהוא",
         "604ui target rate rated");
        eq(I18n.rowMenuOptionTarget(
            I18n.ROW_RATE,false,false,0,
            false,true,0,4,0,false,""),
         "הדיאלוג ייסגר וייפתחו כוכבי הדירוג"
         +" · עוד לא דירגת את השיר הזה"
         +" · השיר הנוכחי נשאר מושהה",
         "604ui target rate none paused");
        eq(I18n.rowMenuOptionTarget(
            I18n.ROW_NEXT,false,false,0,
            true,true,0,4,0,false,""),
         "השיר ייכנס מיד אחרי הנוכחי בתור"
         +" · הדיאלוג נשאר פתוח"
         +" · הניגון ממשיך כפי שהוא",
         "604ui target next new");
        eq(I18n.rowMenuOptionTarget(
            I18n.ROW_NEXT,false,false,0,
            false,true,4,4,0,false,""),
         "השיר יעבור בתור למיד אחרי הנוכחי"
         +" · הדיאלוג נשאר פתוח"
         +" · השיר הנוכחי נשאר מושהה",
         "604ui target next move");
        eq(I18n.rowMenuOptionTarget(
            I18n.ROW_NEXT,false,false,0,
            false,false,0,0,0,false,""),
         "השיר ייכנס לתור כראשון"
         +" · הדיאלוג נשאר פתוח"
         +" · אין ניגון כרגע",
         "604ui target next first");
        eq(I18n.rowMenuOptionTarget(
            I18n.ROW_QUEUE,false,false,0,
            true,true,0,20,0,false,""),
         "השיר יתווסף לסוף התור"
         +" · מקום 21 מתוך 21"
         +" · הדיאלוג נשאר פתוח"
         +" · הניגון לא משתנה",
         "604ui target queue end");
        eq(I18n.rowMenuOptionTarget(
            I18n.ROW_PLAYLIST,false,false,0,
            true,true,0,4,4,false,""),
         "הדיאלוג ייסגר וייפתחו 4 רשימות לבחירה"
         +" · אפשר גם ליצור רשימה חדשה"
         +" · הניגון ממשיך כפי שהוא",
         "604ui target playlist some");
        eq(I18n.rowMenuOptionTarget(
            I18n.ROW_PLAYLIST,false,false,0,
            false,false,0,0,0,false,""),
         "הדיאלוג ייסגר וייפתח יצירת"
         +" רשימה ראשונה"
         +" · השיר יתווסף אליה"
         +" · אין ניגון כרגע",
         "604ui target playlist first");
        eq(I18n.rowMenuOptionTarget(
            I18n.ROW_SHARE,false,false,0,
            false,true,0,4,0,true,""),
         "הדיאלוג ייסגר וייפתח שיתוף"
         +" · שם השיר והקישור בלבד"
         +" · באורח שיתוף עובד"
         +" · השיר הנוכחי נשאר מושהה",
         "604ui target share guest");
        eq(I18n.rowMenuOptionTarget(
            I18n.ROW_INFO,false,false,0,
            true,true,0,4,0,true,""),
         "הדיאלוג ייסגר וייפתח מידע על השיר"
         +" · משך, שורות ומקום בתור"
         +" · קריאה בלבד"
         +" · במצב אורח קריאה עובדת"
         +" · הניגון ממשיך כפי שהוא",
         "604ui target info guest");
        eq(I18n.rowMenuOptionTarget(
            I18n.ROW_SAVE,false,false,0,
            false,false,0,0,0,true,
            "במצב אורח שמירה לא נשמרת"),
         "במצב אורח שמירה לא נשמרת"
         +" · אפשר לבחור דרך אחרת",
         "604ui target unavailable guest");
        eq(I18n.rowMenuOptionTarget(
            I18n.ROW_QUEUE,false,false,0,
            false,false,3,4,0,false,"כבר בתור"),
         "כבר בתור · אפשר לבחור דרך אחרת",
         "604ui target unavailable queue");
        // EN/AR מלא וכשר נקי בכל משטח
        String[] surfaces={
         I18n.rowMenuTileLabel(
          true,false,false,true,3,
          false,false,false,3,20,false),
         I18n.rowMenuTileLabel(
          false,false,false,false,0,
          false,false,false,0,0,false),
         I18n.rowMenuTileLabel(
          true,true,false,false,0,
          false,false,true,2,5,true),
         I18n.rowMenuTileLabel(
          false,false,true,true,5,
          true,true,false,1,1,false),
         I18n.rowMenuStateText(
          "4:32",true,false,false,true,3,
          false,false,false,3,20,1,4,false),
         I18n.rowMenuStateText(
          "",false,false,false,false,0,
          false,false,false,0,0,0,0,true),
         I18n.rowMenuStateText(
          "1:02:03",true,true,false,false,0,
          true,false,false,1,1,2,2,false),
         "אפשרויות שיר",
         "שם השיר והזמר",
         "דרכים מהשורה",
        };
        for(int i=0;i<surfaces.length;i++)
            clean(surfaces[i],"604ui surface "+i);
        int[] kinds={I18n.ROW_SAVE,I18n.ROW_FAV,
         I18n.ROW_RATE,I18n.ROW_NEXT,
         I18n.ROW_QUEUE,I18n.ROW_PLAYLIST,
         I18n.ROW_SHARE,I18n.ROW_INFO};
        for(int kind:kinds){
            clean(I18n.rowMenuOptionLabel(
             kind,true,true,false,true,3,
             false,false,3,20,4,"4:32"),
             "604ui label clean "+kind);
            clean(I18n.rowMenuOptionLabel(
             kind,false,false,true,false,0,
             true,true,2,4,0,""),
             "604ui label alt clean "+kind);
            clean(I18n.rowMenuOptionLabel(
             kind,false,false,false,false,0,
             false,false,0,0,0,""),
             "604ui label empty clean "+kind);
            clean(I18n.rowMenuOptionButtonLabel(
             kind,true,true,3,20),
             "604ui button clean "+kind);
            clean(I18n.rowMenuOptionButtonLabel(
             kind,false,false,0,0),
             "604ui button empty clean "+kind);
            clean(I18n.rowMenuOptionTarget(
             kind,true,true,3,true,true,
             3,20,4,true,""),
             "604ui target clean "+kind);
            clean(I18n.rowMenuOptionTarget(
             kind,false,false,0,false,false,
             0,0,0,false,""),
             "604ui target empty clean "+kind);
            String why=I18n
             .rowMenuOptionUnavailable(
             kind,false,true,true,false,
             true,true,3);
            if(!why.isEmpty()){
                clean(why,"604ui why clean "+kind);
                clean(I18n.rowMenuOptionTarget(
                 kind,false,false,0,false,false,
                 0,0,0,true,why),
                 "604ui target why clean "+kind);
            }
        }
        // מקור: אריח חי אחד, דיאלוג אחד,
        // מיקוד חוזר ל־⋮, רענון חי, בלי
        // רשימת setItems העיוורת של השורה
        try{
            String main604=new String(
             java.nio.file.Files.readAllBytes(
             java.nio.file.Paths.get(
             "src/com/shirarabic/app/MainActivity.java")),
             java.nio.charset.StandardCharsets.UTF_8);
            String[] has604={
             "songRowMenu(song, refreshRow, moreBtn)",
             "private void songRowMenu(Song song,",
             "private boolean rowMenuAlreadyNext(Song song)",
             "private String rowMenuWhyNow(int kind, Song song)",
             ".rowMenuTileLabel(",
             ".rowMenuStateText(",
             ".rowMenuOptionTarget(kind,",
             "rowMenuWhyNow(kind, song)",
             "toggleOfflineSong(song);",
             "toggleFavorite(song)",
             "enqueueNext(song);",
             "enqueue(song, false);",
             "showRatingDialog(song,",
             "askAddToPlaylist(song, anchor);",
             "shareBody(Logic.shareCard(",
             "showSongInfo(song);",
             "hideUndoBar();",
             "restoreFocus(anchor);",
             "anchor.isAttachedToWindow()",
             "uiHandler.removeCallbacks(tick);",
             "setMinimumHeight(dp(48));",
             "ACCESSIBILITY_LIVE_REGION_POLITE",
             "preview.setSingleLine(false);",
             "dlSaveButton(box,",
             "toast(why, Toast.LENGTH_LONG);",
             "visibleRowRefreshers",
             "hideTranslitPractice"};
            for(String u604:has604)
             ok(main604.contains(u604),
              "604ui source "+u604);
            ok(main604.indexOf(
             "songRowMenu(song, refreshRow, moreBtn)")
             !=main604.lastIndexOf(
                 "songRowMenu(song, refreshRow, moreBtn)"),
             "604ui tile and long press");
            String[] gone604={
             "תפריט שורת שיר קצר",
             "אפשרויות: \" + song.titleHe",
             "private void songRowMenu(Song song, Runnable refreshRow) {"};
            for(String u604:gone604)
             ok(!main604.contains(u604),
              "604ui gone "+u604);
            int from604=main604.indexOf(
             "private boolean rowMenuAlreadyNext");
            int to604=main604.indexOf(
             "private void playlistMenu",from604);
            String body604=from604>=0&&to604>from604
             ?main604.substring(from604,to604):"";
            ok(!body604.isEmpty()
             &&body604.contains("dp(48)")
             &&body604.contains("setContentDescription")
             &&body604.contains("effectiveFontPercent()")
             &&body604.contains("dlSaveApply(")
             &&body604.contains("store.guestMode()")
             &&body604.contains("Logic.savableSong(song)")
             &&body604.contains("actionOpened[0] = true")
             &&body604.contains("dlgRef[0].dismiss()")
             &&body604.contains("refresh.run();")
             &&!body604.contains("setItems(")
             &&!body604.contains("ImageView")
             &&!body604.contains("videoUnlocked")
             &&!body604.contains("\"תמונות\"")
             &&!body604.contains("\"וידאו\"")
             &&!body604.contains("\"רומנטי\""),
             "604ui dialog 48dp clean no images");
        }catch(Exception e604){
            ok(false,"604ui source "+e604);
        }
        return TestMain.passed-before604;
    }
}
