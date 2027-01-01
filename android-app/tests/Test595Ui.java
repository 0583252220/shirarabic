package com.shirarabic.app;
import java.util.*;
// UI הורדה ושמירה: קודם אריח תפריט עיוור
// „⬇ הורדה ושמירה“ בלי מצב שסגר את התפריט,
// ובדיאלוג ההורדה לא היו מצב חי לקורא מסך,
// תצוגה חיה או כותרת+יעד כן לפני הקשה
// („איכות“ בלי מה היא עושה, מתג WiFi בלי מצב
// נבחר ובלי רשת נוכחית, מועדפים כפולים
// מהדיאלוג של 59.4, ובשיר מקומי שמירה נכשלה
// בשקט ונקראה „הוסר מהשמורים“). עכשיו אריח
// חי אחד ודיאלוג דק אחד עם מצב, תצוגת שיר
// ויעד כן לפני כל הקשה. כנות: אין הורדת או
// עקיפת יוטיוב, מסך כבוי רק לקובץ מקומי.
// כשר ורגיל אותו נקי.
final class Test595Ui {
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
        int before595=TestMain.passed;
        // שמות איכות מבוקרים, כמו Logic
        for(int q=0;q<3;q++){
            eq(I18n.dlSaveQualityName(q),
             Logic.downloadQualityName(q),
             "595ui quality name "+q);
        }
        eq(I18n.dlSaveQualityName(9),"גבוהה",
         "595ui quality clamped high");
        eq(I18n.dlSaveQualityName(-2),"חיסכון",
         "595ui quality clamped low");
        // חלקי מצב מבוקרים
        eq(I18n.dlSaveSavedPart(true,false,false,
          false),"שמור באפליקציה ✓",
         "595ui saved part");
        eq(I18n.dlSaveSavedPart(true,true,false,
          false),"ממתין להשלמת המילים",
         "595ui pending part not saved check");
        eq(I18n.dlSaveSavedPart(true,false,true,
          false),"משלים מילים לאופליין…",
         "595ui fetching part");
        eq(I18n.dlSaveSavedPart(false,false,false,
          true),"קובץ מקומי במכשיר ✓",
         "595ui local part");
        eq(I18n.dlSaveSavedPart(false,false,false,
          false),"עוד לא שמור באפליקציה",
         "595ui unsaved part");
        eq(I18n.dlSaveQualityPart(1),
         "איכות בינונית","595ui quality part");
        eq(I18n.dlSaveWifiPart(true),"WiFi בלבד",
         "595ui wifi part on");
        eq(I18n.dlSaveWifiPart(false),"גם סלולרי",
         "595ui wifi part off");
        eq(I18n.dlSaveNetworkPart(true,true),
         "עכשיו ב־WiFi","595ui network wifi");
        eq(I18n.dlSaveNetworkPart(true,false),
         "עכשיו לא ב־WiFi",
         "595ui network not wifi honest");
        eq(I18n.dlSaveNetworkPart(false,false),
         "עכשיו בלי אינטרנט",
         "595ui network offline");
        eq(I18n.dlSaveNetworkPart(false,true),
         "עכשיו בלי אינטרנט",
         "595ui network offline wins");
        // ספירות יחיד/רבים/אפס
        eq(I18n.dlSaveSavedCountPart(0),
         "עוד אין שירים שמורים",
         "595ui saved count zero");
        eq(I18n.dlSaveSavedCountPart(1),
         "שיר שמור אחד","595ui saved count one");
        eq(I18n.dlSaveSavedCountPart(3),
         "3 שירים שמורים","595ui saved count many");
        eq(I18n.dlSaveSavedCountPart(-2),
         "עוד אין שירים שמורים",
         "595ui saved count clamped");
        eq(I18n.dlSaveLocalCountPart(0),
         "עוד אין קבצי שמע במכשיר",
         "595ui local count zero");
        eq(I18n.dlSaveLocalCountPart(1),
         "קובץ שמע אחד במכשיר",
         "595ui local count one");
        eq(I18n.dlSaveLocalCountPart(2),
         "2 קבצי שמע במכשיר",
         "595ui local count many");
        // אריח חי אחד: מצב אמיתי, או כן באורח
        eq(I18n.dlSaveTileLabel(true,false,false,
          false,1,true,false),
         "⬇ הורדה ושמירה: שמור באפליקציה ✓"
         +" · איכות בינונית · WiFi בלבד",
         "595ui tile saved");
        eq(I18n.dlSaveTileLabel(false,false,false,
          false,0,false,false),
         "⬇ הורדה ושמירה: עוד לא שמור באפליקציה"
         +" · איכות חיסכון · גם סלולרי",
         "595ui tile unsaved");
        eq(I18n.dlSaveTileLabel(true,true,false,
          false,2,true,false),
         "⬇ הורדה ושמירה: ממתין להשלמת המילים"
         +" · איכות גבוהה · WiFi בלבד",
         "595ui tile pending");
        eq(I18n.dlSaveTileLabel(true,false,true,
          false,1,true,true),
         "⬇ הורדה ושמירה: משלים מילים לאופליין…"
         +" · איכות בינונית · WiFi בלבד"
         +" · באורח שמירה לא נשמרת",
         "595ui tile fetching guest");
        eq(I18n.dlSaveTileLabel(false,false,false,
          true,1,false,false),
         "⬇ הורדה ושמירה: קובץ מקומי במכשיר ✓"
         +" · איכות בינונית · גם סלולרי",
         "595ui tile local");
        // ערך קצר לאריח עצמו
        eq(I18n.dlSaveTileDisplay(true,false,false,
          false,false),"⬇ הורדה: שמור ✓",
         "595ui display saved");
        eq(I18n.dlSaveTileDisplay(true,true,false,
          false,false),"⬇ הורדה: ממתין למילים",
         "595ui display pending");
        eq(I18n.dlSaveTileDisplay(true,false,true,
          false,false),"⬇ הורדה: משלים מילים",
         "595ui display fetching");
        eq(I18n.dlSaveTileDisplay(false,false,false,
          true,false),"⬇ הורדה: מקומי ✓",
         "595ui display local");
        eq(I18n.dlSaveTileDisplay(false,false,false,
          false,true),"⬇ הורדה: אורח",
         "595ui display guest");
        eq(I18n.dlSaveTileDisplay(false,false,false,
          false,false),"⬇ הורדה: עוד לא שמור",
         "595ui display unsaved");
        // מצב כן בראש הדיאלוג
        eq(I18n.dlSaveStateText(true,false,false,
          false,1,true,true,true,false,true),
         "שמור באפליקציה ✓ · איכות בינונית"
         +" · WiFi בלבד · עכשיו ב־WiFi"
         +" · ניגון השיר דורש אינטרנט",
         "595ui state saved wifi");
        eq(I18n.dlSaveStateText(false,false,false,
          true,2,false,true,false,false,false),
         "קובץ מקומי במכשיר ✓ · איכות גבוהה"
         +" · גם סלולרי · עכשיו לא ב־WiFi"
         +" · מתנגן אופליין וגם במסך כבוי",
         "595ui state local screen off");
        eq(I18n.dlSaveStateText(false,false,false,
          false,0,true,false,false,true,true),
         "עוד לא שמור באפליקציה · איכות חיסכון"
         +" · WiFi בלבד · עכשיו בלי אינטרנט"
         +" · ניגון השיר דורש אינטרנט"
         +" · באורח שמירה לא נשמרת"
         +" · קריאת המצב עובדת גם באורח",
         "595ui state guest offline");
        eq(I18n.dlSaveStateText(false,false,false,
          false,1,true,true,false,false,false),
         "עוד לא שמור באפליקציה · איכות בינונית"
         +" · WiFi בלבד · עכשיו לא ב־WiFi"
         +" · ניגון השיר דורש אינטרנט"
         +" · השיר הזה לא נשמר באפליקציה",
         "595ui state unsavable");
        // תצוגה חיה: מצב בכותרת, ספירות בגוף
        eq(I18n.dlSavePreviewText(true,false,false,
          false,true,3,2),
         "שמור באפליקציה ✓"
         +" · מילים ותעתיק במכשיר"
         +"\n3 שירים שמורים"
         +" · 2 קבצי שמע במכשיר",
         "595ui preview saved");
        eq(I18n.dlSavePreviewText(true,true,false,
          false,false,1,0),
         "ממתין להשלמת המילים"
         +" · המילים יושלמו כשיהיה חיבור מתאים"
         +"\nשיר שמור אחד"
         +" · עוד אין קבצי שמע במכשיר",
         "595ui preview pending");
        eq(I18n.dlSavePreviewText(false,false,false,
          false,true,0,0),
         "עוד לא שמור באפליקציה"
         +" · מילים ותעתיק זמינים לשמירה"
         +"\nעוד אין שירים שמורים"
         +" · עוד אין קבצי שמע במכשיר",
         "595ui preview empty honest");
        eq(I18n.dlSavePreviewText(false,false,false,
          false,false,0,1),
         "עוד לא שמור באפליקציה"
         +" · עוד אין מילים לשיר הזה"
         +"\nעוד אין שירים שמורים"
         +" · קובץ שמע אחד במכשיר",
         "595ui preview no lyrics");
        eq(I18n.dlSavePreviewText(false,false,false,
          true,false,0,1),
         "קובץ מקומי במכשיר ✓"
         +" · מתנגן אופליין וגם במסך כבוי"
         +"\nעוד אין שירים שמורים"
         +" · קובץ שמע אחד במכשיר",
         "595ui preview local");
        // כותרות דרך עם מצב נראה לפני הקשה
        eq(I18n.dlSaveOptionLabel(I18n.DLS_SAVE,
          true,false,false,false,1,true),
         "שמירה באפליקציה — השיר שמור ✓",
         "595ui label save saved");
        eq(I18n.dlSaveOptionLabel(I18n.DLS_SAVE,
          false,false,false,false,1,true),
         "שמירה באפליקציה — שיר, מילים ותעתיק",
         "595ui label save unsaved");
        eq(I18n.dlSaveOptionLabel(I18n.DLS_SAVE,
          true,false,true,false,1,true),
         "שמירה באפליקציה — משלים מילים",
         "595ui label save fetching");
        eq(I18n.dlSaveOptionLabel(I18n.DLS_SAVE,
          false,false,false,true,1,true),
         "שמירה באפליקציה — קובץ מקומי",
         "595ui label save local");
        eq(I18n.dlSaveOptionLabel(I18n.DLS_QUALITY,
          false,false,false,false,2,true),
         "איכות הורדה ושמירה — גבוהה ✓",
         "595ui label quality");
        eq(I18n.dlSaveOptionLabel(I18n.DLS_WIFI,
          false,false,false,false,1,true),
         "רשת להשלמה — WiFi בלבד ✓",
         "595ui label wifi on");
        eq(I18n.dlSaveOptionLabel(I18n.DLS_WIFI,
          false,false,false,false,1,false),
         "רשת להשלמה — גם סלולרי ✓",
         "595ui label wifi off");
        eq(I18n.dlSaveOptionLabel(I18n.DLS_LIBRARY,
          false,false,false,false,1,true),
         "ספריית שמורים — שירים וקבצים",
         "595ui label library");
        eq(I18n.dlSaveOptionLabel(I18n.DLS_IMPORT,
          false,false,false,false,1,true),
         "קובץ שמע שלי — שמירה מהמכשיר",
         "595ui label import");
        // כפתורים עם ✓/יעד אמיתיים
        eq(I18n.dlSaveButtonLabel(I18n.DLS_SAVE,
          true,false,false,1,0,true),
         "⬇ שמור באפליקציה ✓ · הקשה מסירה",
         "595ui button save saved");
        eq(I18n.dlSaveButtonLabel(I18n.DLS_SAVE,
          true,true,false,1,0,true),
         "◐ ממתין להשלמת המילים"
         +" · הקשה מסירה מהשמורים",
         "595ui button save pending");
        eq(I18n.dlSaveButtonLabel(I18n.DLS_SAVE,
          true,false,true,1,0,true),
         "◐ משלים מילים לאופליין…",
         "595ui button save fetching");
        eq(I18n.dlSaveButtonLabel(I18n.DLS_SAVE,
          false,false,false,1,0,true),
         "⬇ שמור שיר, מילים ותעתיק באפליקציה",
         "595ui button save unsaved");
        eq(I18n.dlSaveButtonLabel(I18n.DLS_QUALITY,
          false,false,false,1,1,true),
         "✓ בינונית · איזון איכות וחיסכון",
         "595ui button quality chosen");
        eq(I18n.dlSaveButtonLabel(I18n.DLS_QUALITY,
          false,false,false,1,0,true),
         "חיסכון · מילים ותעתיק בלבד",
         "595ui button quality saver");
        eq(I18n.dlSaveButtonLabel(I18n.DLS_QUALITY,
          false,false,false,1,2,true),
         "גבוהה · איכות מרבית וטעינה מראש",
         "595ui button quality high");
        eq(I18n.dlSaveButtonLabel(I18n.DLS_WIFI,
          false,false,false,1,1,true),
         "WiFi בלבד ✓ · השלמה רק ב־WiFi",
         "595ui button wifi chosen");
        eq(I18n.dlSaveButtonLabel(I18n.DLS_WIFI,
          false,false,false,1,0,true),
         "גם בנתונים סלולריים · השלמה בכל רשת",
         "595ui button wifi cellular");
        eq(I18n.dlSaveButtonLabel(I18n.DLS_WIFI,
          false,false,false,1,0,false),
         "גם בנתונים סלולריים ✓ · השלמה בכל רשת",
         "595ui button wifi cellular chosen");
        eq(I18n.dlSaveButtonLabel(I18n.DLS_LIBRARY,
          false,false,false,1,0,true),
         "⬇ ספריית שמורים","595ui button library");
        eq(I18n.dlSaveButtonLabel(I18n.DLS_IMPORT,
          false,false,false,1,0,true),
         "⬇ שמור קובץ שמע שלי",
         "595ui button import");
        // סיבות כנות לפני הקשה
        eq(I18n.dlSaveOptionUnavailable(
          I18n.DLS_SAVE,false,false,true,true,
          false,1,0,true,0),
         "במצב אורח שמירה לא נשמרת",
         "595ui why save guest");
        eq(I18n.dlSaveOptionUnavailable(
          I18n.DLS_SAVE,true,true,false,true,
          false,1,0,true,0),
         "משלים מילים לאופליין…",
         "595ui why save fetching");
        eq(I18n.dlSaveOptionUnavailable(
          I18n.DLS_SAVE,false,false,false,false,
          true,1,0,true,1),
         "קובץ מקומי כבר במכשיר",
         "595ui why save local");
        eq(I18n.dlSaveOptionUnavailable(
          I18n.DLS_SAVE,false,false,false,false,
          false,1,0,true,0),
         "השיר הזה לא נשמר באפליקציה",
         "595ui why save unsavable");
        eq(I18n.dlSaveOptionUnavailable(
          I18n.DLS_SAVE,true,false,false,false,
          false,1,0,true,0),"",
         "595ui why save remove legacy ok");
        eq(I18n.dlSaveOptionUnavailable(
          I18n.DLS_SAVE,false,false,false,true,
          false,1,0,true,0),"",
         "595ui why save ok");
        eq(I18n.dlSaveOptionUnavailable(
          I18n.DLS_QUALITY,false,false,true,true,
          false,1,1,true,0),
         "זו כבר האיכות הנבחרת",
         "595ui why quality chosen guest pref");
        eq(I18n.dlSaveOptionUnavailable(
          I18n.DLS_QUALITY,false,false,true,true,
          false,1,2,true,0),"",
         "595ui why quality guest pref ok");
        eq(I18n.dlSaveOptionUnavailable(
          I18n.DLS_WIFI,false,false,false,true,
          false,1,1,true,0),
         "זו כבר בחירת הרשת הנוכחית",
         "595ui why wifi chosen");
        eq(I18n.dlSaveOptionUnavailable(
          I18n.DLS_WIFI,false,false,true,true,
          false,1,0,true,0),"",
         "595ui why wifi guest pref ok");
        eq(I18n.dlSaveOptionUnavailable(
          I18n.DLS_LIBRARY,false,false,true,false,
          true,1,0,true,0),"",
         "595ui why library guest reading ok");
        eq(I18n.dlSaveOptionUnavailable(
          I18n.DLS_IMPORT,false,false,true,true,
          false,1,0,true,0),
         "במצב אורח קבצים לא נשמרים",
         "595ui why import guest");
        eq(I18n.dlSaveOptionUnavailable(
          I18n.DLS_IMPORT,false,false,false,true,
          false,1,0,true,300),
         "הגעת למספר הקבצים המרבי במכשיר",
         "595ui why import quota");
        eq(I18n.dlSaveOptionUnavailable(
          I18n.DLS_IMPORT,false,false,false,true,
          false,1,0,true,299),"",
         "595ui why import ok");
        // יעד כן לפני כל הקשה, כולל גבול יוטיוב
        eq(I18n.dlSaveOptionTarget(I18n.DLS_SAVE,
          false,false,false,false,true,false,
          true,true,false,true,1,0,0,0),
         "השיר, המילים והתעתיק יישמרו באפליקציה"
         +" · ניגון השיר דורש אינטרנט"
         +" · שמע מיוטיוב לא מורד ולא נעקף",
         "595ui target save have lyrics");
        eq(I18n.dlSaveOptionTarget(I18n.DLS_SAVE,
          false,false,false,false,true,false,
          false,true,true,true,1,0,0,0),
         "השיר יישמר והמילים יושלמו עכשיו מהרשת"
         +" · ניגון השיר דורש אינטרנט"
         +" · שמע מיוטיוב לא מורד ולא נעקף",
         "595ui target save fetch now");
        eq(I18n.dlSaveOptionTarget(I18n.DLS_SAVE,
          false,false,false,false,true,false,
          false,true,false,true,1,0,0,0),
         "השיר יישמר וימתין ל־WiFi להשלמת המילים"
         +" · ניגון השיר דורש אינטרנט"
         +" · שמע מיוטיוב לא מורד ולא נעקף",
         "595ui target save wait wifi");
        eq(I18n.dlSaveOptionTarget(I18n.DLS_SAVE,
          false,false,false,false,true,false,
          false,false,false,false,1,0,0,0),
         "השיר יישמר והמילים יושלמו כשיהיה אינטרנט"
         +" · ניגון השיר דורש אינטרנט"
         +" · שמע מיוטיוב לא מורד ולא נעקף",
         "595ui target save offline");
        eq(I18n.dlSaveOptionTarget(I18n.DLS_SAVE,
          true,false,false,false,true,false,
          true,true,true,true,1,0,1,0),
         "השיר יוסר מרשימת השמורים"
         +" · הדיאלוג נשאר פתוח ואפשר להחזיר מיד",
         "595ui target save remove");
        eq(I18n.dlSaveOptionTarget(I18n.DLS_SAVE,
          true,true,false,false,true,false,
          false,true,false,true,1,0,1,0),
         "השיר יוסר מהשמורים וההמתנה תבוטל"
         +" · הדיאלוג נשאר פתוח ואפשר להחזיר מיד",
         "595ui target save remove pending");
        eq(I18n.dlSaveOptionTarget(I18n.DLS_SAVE,
          false,false,false,true,true,false,
          true,true,true,true,1,0,0,0),
         "במצב אורח שמירה לא נשמרת"
         +" · אפשר לבחור דרך אחרת",
         "595ui target save guest");
        eq(I18n.dlSaveOptionTarget(I18n.DLS_SAVE,
          false,false,false,false,false,true,
          false,true,false,false,1,0,0,1),
         "קובץ מקומי כבר במכשיר"
         +" · אפשר לבחור דרך אחרת",
         "595ui target save local");
        eq(I18n.dlSaveOptionTarget(I18n.DLS_QUALITY,
          false,false,false,false,true,false,
          true,true,true,true,1,0,0,0),
         "חיסכון בנתונים · מילים ותעתיק בלבד"
         +" · בלי טעינה מוקדמת של מילות השיר הבא",
         "595ui target quality saver");
        eq(I18n.dlSaveOptionTarget(I18n.DLS_QUALITY,
          false,false,false,false,true,false,
          true,true,true,true,0,1,0,0),
         "איזון בין איכות לחיסכון"
         +" · מילים ותעתיק"
         +" · בלי טעינה מוקדמת של מילות השיר הבא",
         "595ui target quality medium");
        eq(I18n.dlSaveOptionTarget(I18n.DLS_QUALITY,
          false,false,false,false,true,false,
          true,true,true,true,1,2,0,0),
         "איכות מרבית"
         +" · מילות השיר הבא נטענות מראש"
         +" כשמותר ברשת",
         "595ui target quality high");
        eq(I18n.dlSaveOptionTarget(I18n.DLS_QUALITY,
          false,false,false,false,true,false,
          true,true,true,true,1,1,0,0),
         "זו כבר האיכות הנבחרת"
         +" · אפשר לבחור דרך אחרת",
         "595ui target quality chosen");
        eq(I18n.dlSaveOptionTarget(I18n.DLS_WIFI,
          false,false,false,false,true,false,
          true,true,false,false,1,1,0,0),
         "השלמת מילים וטעינה מראש רק ב־WiFi"
         +" · בלי WiFi השמירה ממתינה",
         "595ui target wifi only");
        eq(I18n.dlSaveOptionTarget(I18n.DLS_WIFI,
          false,false,false,false,true,false,
          true,true,false,true,1,0,0,0),
         "השלמת מילים וטעינה מראש"
         +" גם בנתונים סלולריים"
         +" · עלול לצרוך נתונים",
         "595ui target wifi cellular");
        eq(I18n.dlSaveOptionTarget(I18n.DLS_LIBRARY,
          true,false,false,false,true,false,
          true,true,true,true,1,0,3,2),
         "3 שירים שמורים · 2 קבצי שמע במכשיר"
         +" · ייפתחו השמורים בספרייה"
         +" · הדיאלוג ייסגר",
         "595ui target library counts");
        eq(I18n.dlSaveOptionTarget(I18n.DLS_LIBRARY,
          false,false,false,true,true,false,
          false,true,false,true,1,0,0,0),
         "עוד אין שירים שמורים"
         +" · עוד אין קבצי שמע במכשיר"
         +" · ייפתחו השמורים בספרייה"
         +" · הדיאלוג ייסגר",
         "595ui target library empty guest");
        eq(I18n.dlSaveOptionTarget(I18n.DLS_IMPORT,
          false,false,false,false,true,false,
          true,true,true,true,1,0,0,0),
         "ייפתח בוחר קבצים מהמכשיר"
         +" · הקובץ יישמר באפליקציה עם התקדמות"
         +" · מתנגן אופליין וגם במסך כבוי",
         "595ui target import progress");
        eq(I18n.dlSaveOptionTarget(I18n.DLS_IMPORT,
          false,false,false,true,true,false,
          true,true,true,true,1,0,0,0),
         "במצב אורח קבצים לא נשמרים"
         +" · אפשר לבחור דרך אחרת",
         "595ui target import guest");
        // יעדי מקטעים
        eq(I18n.dlSaveQualitySectionTarget(1,false),
         "איכות בינונית"
         +" · האיכות חלה על שמירה וטעינה מראש"
         +" · לא מורידה שמע מיוטיוב",
         "595ui section quality");
        eq(I18n.dlSaveQualitySectionTarget(2,true),
         "איכות גבוהה"
         +" · האיכות חלה על שמירה וטעינה מראש"
         +" · לא מורידה שמע מיוטיוב"
         +" · באורח זו העדפה שנשמרת",
         "595ui section quality guest");
        eq(I18n.dlSaveWifiSectionTarget(true,true,
          false,false),
         "WiFi בלבד · עכשיו לא ב־WiFi",
         "595ui section wifi waiting");
        eq(I18n.dlSaveWifiSectionTarget(false,false,
          false,true),
         "גם סלולרי · עכשיו בלי אינטרנט"
         +" · באורח זו העדפה שנשמרת",
         "595ui section wifi guest offline");
        // נקי: בלי תמונות/וידאו/רומנטי בכל דרך
        String[] clean595={
         I18n.dlSaveTileLabel(true,false,false,
          false,1,true,true),
         I18n.dlSaveTileDisplay(true,false,false,
          false,true),
         I18n.dlSaveStateText(false,false,false,
          true,2,false,true,false,true,false),
         I18n.dlSaveOptionLabel(I18n.DLS_SAVE,
          true,false,false,false,1,true),
         I18n.dlSaveOptionLabel(I18n.DLS_QUALITY,
          false,false,false,false,2,true),
         I18n.dlSaveOptionLabel(I18n.DLS_IMPORT,
          false,false,false,false,1,true),
         I18n.dlSaveButtonLabel(I18n.DLS_WIFI,
          false,false,false,1,0,true),
         I18n.dlSaveOptionTarget(I18n.DLS_SAVE,
          false,false,false,false,true,false,
          true,true,true,true,1,0,0,0),
         I18n.dlSaveOptionTarget(I18n.DLS_QUALITY,
          false,false,false,false,true,false,
          true,true,true,true,1,2,0,0),
         I18n.dlSaveOptionTarget(I18n.DLS_IMPORT,
          false,false,false,false,true,false,
          true,true,true,true,1,0,0,0),
         I18n.dlSaveQualitySectionTarget(1,true)};
        for(String s595:clean595){
         ok(!s595.contains("תמונ")
          &&!s595.contains("וידאו")
          &&!s595.contains("רומנטי"),
          "595ui clean "+s595);
        }
        // תרגומי EN/AR מלאים, חלק־חלק כמו במסך
        String[] tr595={
         "⬇ הורדה ושמירה","הורדה ושמירה לשיר הזה",
         "השיר הזה",
         "שמירה באפליקציה — השיר שמור ✓",
         "שמירה באפליקציה — שיר, מילים ותעתיק",
         "שמירה באפליקציה — משלים מילים",
         "שמירה באפליקציה — קובץ מקומי",
         "ספריית שמורים — שירים וקבצים",
         "קובץ שמע שלי — שמירה מהמכשיר",
         "⬇ הורדה: שמור ✓","⬇ הורדה: ממתין למילים",
         "⬇ הורדה: משלים מילים","⬇ הורדה: מקומי ✓",
         "⬇ הורדה: אורח","⬇ הורדה: עוד לא שמור",
         "⬇ שמור באפליקציה ✓ · הקשה מסירה",
         "⬇ שמור שיר, מילים ותעתיק באפליקציה",
         "⬇ ספריית שמורים","⬇ שמור קובץ שמע שלי",
         "שמור באפליקציה ✓","עוד לא שמור באפליקציה",
         "ממתין להשלמת המילים","קובץ מקומי במכשיר ✓",
         "איכות חיסכון","איכות בינונית","איכות גבוהה",
         "WiFi בלבד","גם סלולרי",
         "עכשיו ב־WiFi","עכשיו לא ב־WiFi",
         "עכשיו בלי אינטרנט",
         "עוד אין שירים שמורים","שיר שמור אחד",
         "עוד אין קבצי שמע במכשיר",
         "קובץ שמע אחד במכשיר",
         "לא זמין כרגע","סגור","נבחר"};
        for(String s595:tr595){
         ok(!I18n.tr(s595,"en").equals(s595)
          &&noHebrew(I18n.tr(s595,"en")),
          "595ui en "+s595);
         ok(!I18n.tr(s595,"ar").equals(s595)
          &&noHebrew(I18n.tr(s595,"ar")),
          "595ui ar "+s595);
        }
        // וגם מחרוזות מורכבות שלמות כמו שהן מוצגות
        String[] composed595={
         I18n.dlSaveTileLabel(true,false,false,
          false,1,true,false),
         I18n.dlSaveTileLabel(false,false,false,
          false,0,false,false),
         I18n.dlSaveTileLabel(true,true,false,
          false,2,true,false),
         I18n.dlSaveTileLabel(true,false,true,
          false,1,true,true),
         I18n.dlSaveTileLabel(false,false,false,
          true,1,false,false),
         I18n.dlSaveStateText(true,false,false,
          false,1,true,true,true,false,true),
         I18n.dlSaveStateText(false,false,false,
          true,2,false,true,false,false,false),
         I18n.dlSaveStateText(false,false,false,
          false,0,true,false,false,true,true),
         I18n.dlSaveStateText(false,false,false,
          false,1,true,true,false,false,false),
         I18n.dlSaveButtonLabel(I18n.DLS_QUALITY,
          false,false,false,1,1,true),
         I18n.dlSaveButtonLabel(I18n.DLS_QUALITY,
          false,false,false,1,2,true),
         I18n.dlSaveButtonLabel(I18n.DLS_WIFI,
          false,false,false,1,1,true),
         I18n.dlSaveButtonLabel(I18n.DLS_WIFI,
          false,false,false,1,0,false),
         I18n.dlSaveOptionLabel(I18n.DLS_QUALITY,
          false,false,false,false,2,true),
         I18n.dlSaveOptionLabel(I18n.DLS_WIFI,
          false,false,false,false,1,false),
         I18n.dlSaveOptionTarget(I18n.DLS_SAVE,
          false,false,false,false,true,false,
          true,true,false,true,1,0,0,0),
         I18n.dlSaveOptionTarget(I18n.DLS_SAVE,
          false,false,false,false,true,false,
          false,true,false,true,1,0,0,0),
         I18n.dlSaveOptionTarget(I18n.DLS_SAVE,
          true,true,false,false,true,false,
          false,true,false,true,1,0,1,0),
         I18n.dlSaveOptionTarget(I18n.DLS_SAVE,
          false,false,false,true,true,false,
          true,true,true,true,1,0,0,0),
         I18n.dlSaveOptionTarget(I18n.DLS_QUALITY,
          false,false,false,false,true,false,
          true,true,true,true,1,0,0,0),
         I18n.dlSaveOptionTarget(I18n.DLS_QUALITY,
          false,false,false,false,true,false,
          true,true,true,true,1,2,0,0),
         I18n.dlSaveOptionTarget(I18n.DLS_WIFI,
          false,false,false,false,true,false,
          true,true,false,false,1,1,0,0),
         I18n.dlSaveOptionTarget(I18n.DLS_WIFI,
          false,false,false,false,true,false,
          true,true,false,true,1,0,0,0),
         I18n.dlSaveOptionTarget(I18n.DLS_LIBRARY,
          true,false,false,false,true,false,
          true,true,true,true,1,0,3,2),
         I18n.dlSaveOptionTarget(I18n.DLS_IMPORT,
          false,false,false,false,true,false,
          true,true,true,true,1,0,0,0),
         I18n.dlSaveQualitySectionTarget(2,true),
         I18n.dlSaveWifiSectionTarget(false,false,
          false,true)};
        for(String t595:composed595){
         StringBuilder en595=new StringBuilder();
         StringBuilder ar595=new StringBuilder();
         for(String part595:t595.split(" · ")){
          if(en595.length()>0)en595.append(" · ");
          if(ar595.length()>0)ar595.append(" · ");
          en595.append(I18n.tr(part595,"en"));
          ar595.append(I18n.tr(part595,"ar"));
         }
         ok(noHebrew(en595.toString()),
          "595ui composed en "+t595);
         ok(noHebrew(ar595.toString()),
          "595ui composed ar "+t595);
         ok(noHebrew(I18n.tr(t595,"en")),
          "595ui whole en "+t595);
         ok(noHebrew(I18n.tr(t595,"ar")),
          "595ui whole ar "+t595);
        }
        // כותרת וגוף תצוגה מורכבים מתורגמים חלק־חלק
        String preview595=I18n.dlSavePreviewText(
         true,false,false,false,true,3,2);
        for(String line595:preview595.split("\n")){
         ok(noHebrew(I18n.tr(line595,"en")),
          "595ui preview en "+line595);
         ok(noHebrew(I18n.tr(line595,"ar")),
          "595ui preview ar "+line595);
        }
        // אריח בקבוצת שיתוף ושמירה, לא אריח ישיר
        // בראש התפריט; התפריט נשאר מתחת לדיאלוג
        // דרך MainActivity כמו במועדפים
        String[] labels595={
         I18n.dlSaveTileLabel(true,false,false,
          false,1,true,false),
         I18n.dlSaveTileLabel(true,true,false,
          false,2,true,false),
         I18n.dlSaveTileLabel(true,false,true,
          false,1,true,true),
         I18n.dlSaveTileLabel(false,false,false,
          true,1,false,false)};
        for(String label595:labels595){
         eq(Logic.playerMenuGroup(label595),4,
          "595ui group share save "+label595);
         for(String key595:
             Logic.PLAYER_MENU_DIRECT_KEYS){
          ok(!label595.contains(key595),
           "595ui tile not direct "+label595);
         }
        }
        // המסך באמת מחובר: אריח חי אחד במקום
        // אריח עיוור ומועדפים כפולים, דיאלוג
        // 48dp עם תצוגה חיה, לא זמין דהוי־קריא
        // עם סיבה בלי לסגור, מיקוד חוזר לאריח
        try{
            String main595=new String(
             java.nio.file.Files.readAllBytes(
              java.nio.file.Paths.get(
               "src/com/shirarabic/app/MainActivity.java")),
              java.nio.charset.StandardCharsets.UTF_8);
            String[] uses595={
             "private String downloadMenuLabel()",
             "private String downloadTileDisplayNow()",
             "private String downloadPreviewShown()",
             "private void refreshPlayerDlBtn()",
             "private void focusDownloadTileInMenu()",
             "private void showDownloadOptions()",
             "labels.add(downloadMenuLabel());",
             "actions.add(() -> showDownloadOptions());",
             "downloadTileDisplayNow()",
             ".dlSaveStateText(saved, pending,",
             ".dlSaveOptionTarget(I18n.DLS_SAVE,",
             "I18n.dlSavePreviewText(",
             "store.toggleOfflineSaved(",
             "store.setDownloadQuality(q);",
             "store.setWifiOnlyDownloads(",
             "completePendingOffline();",
             "Downloads.list(this).size()",
             "startActivityForResult(intent, 42);"};
            for(String u595:uses595)
                ok(main595.contains(u595),
                 "595ui use "+u595);
            ok(main595.indexOf(
              "labels.add(downloadMenuLabel());")
             ==main595.lastIndexOf(
                 "labels.add(downloadMenuLabel());"),
             "595ui one download tile only");
            ok(!main595.contains(
              "labels.add(\"⬇ הורדה ושמירה\");"),
             "595ui blind tile gone");
            int from595=main595.indexOf(
             "private String downloadMenuLabel()");
            int to595=main595.indexOf(
             "תפריט אפשרויות הנגן",from595);
            String body595=from595>=0&&to595>from595
             ?main595.substring(from595,to595):"";
            ok(!body595.isEmpty()
             &&body595.contains(
                 "if (currentSong == null) return;")
             &&body595.contains("dp(48)")
             &&body595.contains("setContentDescription")
             &&body595.contains(
                 "ACCESSIBILITY_LIVE_REGION_POLITE")
             &&body595.contains("effectiveFontPercent()")
             &&body595.contains("unavailableTextAlpha()")
             &&body595.contains(
                 "preview.setSingleLine(false)")
             &&body595.contains(
                 "target.setSingleLine(false)")
             &&!body595.contains("preview.setMaxLines")
             &&!body595.contains("target.setMaxLines")
             &&!body595.contains("preview.setEllipsize")
             &&!body595.contains("target.setEllipsize")
             &&body595.contains("setSelected(selected)")
             &&body595.contains("toast(why,")
             &&body595.contains(
                 "uiHandler.postDelayed(tick, 500);")
             &&body595.contains(
                 "uiHandler.removeCallbacks(tick);")
             &&body595.contains(
                 "refreshPlayerMenuInPlace()")
             &&body595.contains(
                 "focusDownloadTileInMenu()")
             &&body595.contains("store.guestMode()")
             &&body595.contains("Logic.savableSong(")
             &&!body595.contains("guestBlocked")
             &&!body595.contains("favRow")
             &&!body595.contains("תמונ")
             &&!body595.contains("וידאו")
             &&!body595.contains("רומנטי"),
             "595ui dialog 48dp kosher=regular");
        }catch(Exception e595){
            ok(false,"595ui read main "+e595);
        }
        return TestMain.passed-before595;
    }
}
