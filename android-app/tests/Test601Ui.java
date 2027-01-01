package com.shirarabic.app;
import java.util.*;
// UI הגדרות ומצב: קודם שני האריחים
// העיוורים האחרונים בתפריט הנגן —
// „⚙ הגדרות“ עזב מיד למסך מלא בלי מצב
// ובלי לומר אם השיר ממשיך ואיך חוזרים,
// ואריח המעבר בין מצב כשר לנגן הרגיל
// פעל מיד: חזרה לכשר עצרה שיר בלי
// אזהרה ומעבר לרגיל פתח סיסמה בלי יעד.
// עכשיו אריח חי אחד ודיאלוג דק אחד עם
// מצב, תצוגת שיר ושורה ויעד כן לפני
// כל הקשה.
final class Test601Ui {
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
        int before601=TestMain.passed;
        // אריח חי אחד: מצב, ערכה או סיסמה,
        // הסתרה ואורח לפני ההקשה
        eq(I18n.settingsModeTileLabel(true,true,
            false,true,false),
         "⚙ הגדרות ומצב: נגן רגיל פעיל"
         +" · ערכה כהה",
         "601ui tile regular dark");
        eq(I18n.settingsModeTileLabel(true,false,
            true,false,false),
         "⚙ הגדרות ומצב: נגן רגיל פעיל"
         +" · ערכה בהירה · מצב אורח",
         "601ui tile regular light guest");
        eq(I18n.settingsModeTileLabel(false,true,
            false,true,false),
         "⚙ הגדרות ומצב: מצב כשר · שמע בלבד"
         +" · סיסמה מוגדרת",
         "601ui tile kosher password");
        eq(I18n.settingsModeTileLabel(false,false,
            true,false,true),
         "⚙ הגדרות ומצב: מצב כשר · שמע בלבד"
         +" · אין סיסמה עדיין"
         +" · המעבר לנגן הרגיל מוסתר"
         +" · מצב אורח",
         "601ui tile kosher hidden guest");
        eq(I18n.settingsModeTileDisplay(true,false),
         "⚙ הגדרות: רגיל","601ui display regular");
        eq(I18n.settingsModeTileDisplay(false,false),
         "⚙ הגדרות: כשר","601ui display kosher");
        eq(I18n.settingsModeTileDisplay(false,true),
         "⚙ הגדרות: כשר · אורח",
         "601ui display kosher guest");
        eq(I18n.settingsModeTileDisplay(true,true),
         "⚙ הגדרות: רגיל · אורח",
         "601ui display regular guest");
        // פתיחה הבאה כפי שהקוד באמת
        eq(I18n.settingsModeNextOpenPart(true,false),
         "נגן רגיל נפתח קודם בלי סיסמה",
         "601ui next regular no password");
        eq(I18n.settingsModeNextOpenPart(true,true),
         "בפתיחה הבאה תידרש סיסמה לנגן הרגיל",
         "601ui next regular password");
        eq(I18n.settingsModeNextOpenPart(false,true),
         "מצב כשר נפתח קודם",
         "601ui next kosher password");
        eq(I18n.settingsModeNextOpenPart(false,false),
         "מצב כשר נפתח קודם",
         "601ui next kosher no password");
        // מצב כן בראש הדיאלוג
        eq(I18n.settingsModeStateText(true,true,
            false,true,true,15,false,true,true,true),
         "נגן רגיל פעיל עכשיו · ערכה כהה"
         +" · סיסמה מוגדרת · שאלת שחזור מוגדרת"
         +" · נעילה אוטומטית אחרי 15 דקות"
         +" · נעילה חוזרת ביציאה מהנגן פעילה"
         +" · בפתיחה הבאה תידרש סיסמה לנגן הרגיל"
         +" · השיר מתנגן עכשיו",
         "601ui state regular");
        eq(I18n.settingsModeStateText(false,false,
            true,false,false,0,true,false,true,false),
         "מצב כשר עכשיו · שמע בלבד · ערכה בהירה"
         +" · אין סיסמה עדיין"
         +" · בלי נעילה אוטומטית"
         +" · המעבר לנגן הרגיל מוסתר מהתפריט"
         +" · נגן רגיל נפתח קודם בלי סיסמה"
         +" · השיר מושהה כרגע"
         +" · באורח הגדרות נפתחות"
         +" וסיסמה חדשה לא נקבעת",
         "601ui state kosher guest");
        eq(I18n.settingsModeStateText(false,true,
            false,true,false,1,false,false,false,true),
         "מצב כשר עכשיו · שמע בלבד · ערכה כהה"
         +" · סיסמה מוגדרת"
         +" · נעילה אוטומטית מיד ביציאה"
         +" · מצב כשר נפתח קודם"
         +" · השיר מתנגן עכשיו",
         "601ui state kosher autolock");
        // כותרות וכפתורים עם מצב אמיתי
        eq(I18n.settingsModeOptionLabel(
            I18n.SETMODE_ALL,false,false),
         "כל ההגדרות — חיפוש הגדרה וכל המקטעים",
         "601ui label all");
        eq(I18n.settingsModeOptionLabel(
            I18n.SETMODE_PLAY,false,false),
         "הגדרות ניגון — איכות, שינה וניגון אוטומטי",
         "601ui label play");
        eq(I18n.settingsModeOptionLabel(
            I18n.SETMODE_LOOK,true,true),
         "מראה ותעתיק — ערכה, גופן ושכבות",
         "601ui label look");
        eq(I18n.settingsModeOptionLabel(
            I18n.SETMODE_PRIVACY,false,true),
         "פרטיות ובטיחות — אורח, נעילה ומחיקה",
         "601ui label privacy");
        eq(I18n.settingsModeOptionLabel(
            I18n.SETMODE_STORAGE,false,false),
         "אחסון — מטמון, אופליין וגיבוי",
         "601ui label storage");
        eq(I18n.settingsModeOptionLabel(
            I18n.SETMODE_MANAGE,true,true),
         "מצב כשר וסיסמה — נעילה, הסתרה ושחזור",
         "601ui label manage");
        eq(I18n.settingsModeOptionLabel(
            I18n.SETMODE_SWITCH,true,true),
         "חזור למצב כשר — שמע בלבד",
         "601ui label switch regular");
        eq(I18n.settingsModeOptionLabel(
            I18n.SETMODE_SWITCH,false,true),
         "עבור לנגן הרגיל — עם סיסמה",
         "601ui label switch password");
        eq(I18n.settingsModeOptionLabel(
            I18n.SETMODE_SWITCH,false,false),
         "עבור לנגן הרגיל — קביעת סיסמה",
         "601ui label switch new password");
        eq(I18n.settingsModeButtonLabel(
            I18n.SETMODE_ALL,false,false),
         "⚙ פתח את כל ההגדרות","601ui button all");
        eq(I18n.settingsModeButtonLabel(
            I18n.SETMODE_PLAY,false,false),
         "⚙ פתח הגדרות ניגון","601ui button play");
        eq(I18n.settingsModeButtonLabel(
            I18n.SETMODE_LOOK,false,false),
         "א פתח מראה ותעתיק","601ui button look");
        eq(I18n.settingsModeButtonLabel(
            I18n.SETMODE_PRIVACY,false,false),
         "⚙ פתח פרטיות ובטיחות",
         "601ui button privacy");
        eq(I18n.settingsModeButtonLabel(
            I18n.SETMODE_STORAGE,false,false),
         "⚙ פתח אחסון וגיבוי",
         "601ui button storage");
        eq(I18n.settingsModeButtonLabel(
            I18n.SETMODE_MANAGE,false,false),
         "⚙ פתח מצב כשר וסיסמה",
         "601ui button manage");
        eq(I18n.settingsModeButtonLabel(
            I18n.SETMODE_SWITCH,true,true),
         "חזור למצב כשר","601ui button back kosher");
        eq(I18n.settingsModeButtonLabel(
            I18n.SETMODE_SWITCH,false,true),
         "עבור לנגן הרגיל","601ui button to regular");
        eq(I18n.settingsModeButtonLabel(
            I18n.SETMODE_SWITCH,false,false),
         "קבע סיסמה ועבור לנגן הרגיל",
         "601ui button set password");
        // סיבה כנה לפני הקשה
        eq(I18n.settingsModeOptionUnavailable(
            I18n.SETMODE_SWITCH,false,false,true,true),
         "המעבר לנגן הרגיל מוסתר בהגדרות",
         "601ui switch hidden");
        eq(I18n.settingsModeOptionUnavailable(
            I18n.SETMODE_SWITCH,false,true,false,false),
         "במצב אורח לא קובעים סיסמה חדשה",
         "601ui switch guest no password");
        eq(I18n.settingsModeOptionUnavailable(
            I18n.SETMODE_SWITCH,false,true,true,false),
         "","601ui switch guest with password");
        eq(I18n.settingsModeOptionUnavailable(
            I18n.SETMODE_SWITCH,true,true,false,true),
         "","601ui switch back always");
        eq(I18n.settingsModeOptionUnavailable(
            I18n.SETMODE_ALL,false,true,false,true),
         "","601ui settings always open");
        eq(I18n.settingsModeOptionUnavailable(
            I18n.SETMODE_MANAGE,false,true,false,true),
         "","601ui manage always open");
        // יעד כן לפני הקשה לכל דרך
        eq(I18n.settingsModeOptionTarget(
            I18n.SETMODE_ALL,false,true,true,false,
            false,false,false,""),
         "ייפתח מסך ההגדרות עם חיפוש הגדרה למעלה"
         +" · השיר ממשיך כפי שהוא"
         +" · הדיאלוג והתפריט ייסגרו"
         +" · אפשר לחזור לנגן בכפתור החזרה",
         "601ui target all");
        eq(I18n.settingsModeOptionTarget(
            I18n.SETMODE_PLAY,true,true,false,false,
            true,true,true,""),
         "ייפתח מסך ההגדרות ומקטע הניגון יהיה פתוח"
         +" · חיפוש ההגדרות ינוקה"
         +" · השיר נשאר מושהה"
         +" · הדיאלוג והתפריט ייסגרו"
         +" · חזרה לנגן תנעל למצב כשר",
         "601ui target play relock query");
        eq(I18n.settingsModeOptionTarget(
            I18n.SETMODE_LOOK,false,false,true,false,
            false,true,false,""),
         "ייפתח מסך ההגדרות ומקטע המראה"
         +" והתעתיק יהיה פתוח"
         +" · השיר ממשיך כפי שהוא"
         +" · הדיאלוג והתפריט ייסגרו"
         +" · אפשר לחזור לנגן בכפתור החזרה",
         "601ui target look");
        eq(I18n.settingsModeOptionTarget(
            I18n.SETMODE_PRIVACY,false,true,false,
            false,false,false,false,""),
         "ייפתח מסך ההגדרות ומקטע הפרטיות"
         +" והבטיחות יהיה פתוח"
         +" · השיר נשאר מושהה"
         +" · הדיאלוג והתפריט ייסגרו"
         +" · אפשר לחזור לנגן בכפתור החזרה",
         "601ui target privacy");
        eq(I18n.settingsModeOptionTarget(
            I18n.SETMODE_STORAGE,true,false,true,true,
            false,true,false,""),
         "ייפתח מסך ההגדרות ומקטע האחסון יהיה פתוח"
         +" · השיר ממשיך כפי שהוא"
         +" · הדיאלוג והתפריט ייסגרו"
         +" · אפשר לחזור לנגן בכפתור החזרה",
         "601ui target storage");
        eq(I18n.settingsModeOptionTarget(
            I18n.SETMODE_MANAGE,false,true,true,false,
            false,false,false,""),
         "ייפתח מסך ההגדרות ואפשרויות המצב"
         +" והסיסמה יהיו פתוחות למעלה"
         +" · השיר ממשיך כפי שהוא"
         +" · הדיאלוג והתפריט ייסגרו"
         +" · אפשר לחזור לנגן בכפתור החזרה",
         "601ui target manage");
        eq(I18n.settingsModeOptionTarget(
            I18n.SETMODE_SWITCH,true,true,true,false,
            false,true,false,""),
         "השיר ייעצר כאן והמקום בשיר נשמר"
         +" · הנגן ייבנה מחדש במצב כשר"
         +" · שמע בלבד"
         +" · בפתיחה הבאה תידרש סיסמה לנגן הרגיל"
         +" · הדיאלוג והתפריט ייסגרו",
         "601ui target back playing");
        eq(I18n.settingsModeOptionTarget(
            I18n.SETMODE_SWITCH,true,false,false,false,
            false,true,false,""),
         "השיר נשאר מושהה באותו מקום"
         +" · הנגן ייבנה מחדש במצב כשר"
         +" · שמע בלבד"
         +" · נגן רגיל נפתח קודם בלי סיסמה"
         +" · הדיאלוג והתפריט ייסגרו",
         "601ui target back paused");
        eq(I18n.settingsModeOptionTarget(
            I18n.SETMODE_SWITCH,true,true,true,true,
            false,false,false,""),
         "הקובץ המקומי ממשיך להתנגן"
         +" · הנגן ייבנה מחדש במצב כשר"
         +" · שמע בלבד"
         +" · מצב כשר נפתח קודם"
         +" · הדיאלוג והתפריט ייסגרו",
         "601ui target back local");
        eq(I18n.settingsModeOptionTarget(
            I18n.SETMODE_SWITCH,false,true,true,false,
            false,true,false,""),
         "ייפתח שדה סיסמה"
         +" · אחרי האישור הניגון ימשיך מיד"
         +" בנגן הרגיל"
         +" · אם שמע נשמע ממקום אחר, עצור אותו שם"
         +" · הדיאלוג והתפריט ייסגרו",
         "601ui target to regular playing");
        eq(I18n.settingsModeOptionTarget(
            I18n.SETMODE_SWITCH,false,false,false,false,
            false,true,false,""),
         "ייפתח שדה לקביעת סיסמה חדשה"
         +" · סיסמה של 4 תווים לפחות"
         +" · מעכשיו המעבר לנגן הרגיל ידרוש אותה"
         +" · אחרי האישור השיר נשאר מושהה"
         +" עד לחיצת ניגון"
         +" · הדיאלוג והתפריט ייסגרו",
         "601ui target new password paused");
        eq(I18n.settingsModeOptionTarget(
            I18n.SETMODE_SWITCH,false,true,false,true,
            false,false,false,
            "המעבר לנגן הרגיל מוסתר בהגדרות"),
         "המעבר לנגן הרגיל מוסתר בהגדרות"
         +" · אפשר לבחור דרך אחרת",
         "601ui target unavailable hidden");
        eq(I18n.settingsModeOptionTarget(
            I18n.SETMODE_SWITCH,false,false,true,false,
            false,true,false,
            "במצב אורח לא קובעים סיסמה חדשה"),
         "במצב אורח לא קובעים סיסמה חדשה"
         +" · אפשר לבחור דרך אחרת",
         "601ui target unavailable guest");
        // קבוצה והישארות בתפריט
        eq(Logic.playerMenuGroup(
            I18n.settingsModeTileLabel(
             false,true,false,true,false)),
         5,"601ui group kosher");
        eq(Logic.playerMenuGroup(
            I18n.settingsModeTileLabel(
             true,true,true,false,true)),
         5,"601ui group regular");
        ok(Logic.playerMenuStaysOpen(
            I18n.settingsModeTileLabel(
             false,false,false,false,false)),
         "601ui menu stays open");
        // EN/AR מלא וכשר נקי בכל משטח
        String[] surfaces={
         I18n.settingsModeTileLabel(true,true,
          false,true,false),
         I18n.settingsModeTileLabel(true,false,
          true,false,false),
         I18n.settingsModeTileLabel(false,true,
          false,true,false),
         I18n.settingsModeTileLabel(false,false,
          true,false,true),
         I18n.settingsModeTileDisplay(true,false),
         I18n.settingsModeTileDisplay(false,false),
         I18n.settingsModeTileDisplay(false,true),
         I18n.settingsModeTileDisplay(true,true),
         I18n.settingsModeStateText(true,true,
          false,true,true,15,false,true,true,true),
         I18n.settingsModeStateText(false,false,
          true,false,false,0,true,false,true,false),
         I18n.settingsModeStateText(false,true,
          false,true,false,1,false,false,false,true),
         "⚙ הגדרות ומצב",
         "דרכי ההגדרות והמצב",
         "השיר עכשיו",
         "פתיחת הנגן הרגיל",
         "הגדרת סיסמה לנגן הרגיל",
         "הזן את הסיסמה שבחרת כדי לעבור לנגן הרגיל.",
         "בחר סיסמה. מעבר לנגן הרגיל ידרוש אותה מעכשיו.",
         "סיסמה חדשה לנגן הרגיל",
         "סיסמת הנגן הרגיל",
         "הנגן הרגיל ננעל אוטומטית, מצב כשר פעיל",
        };
        for(int i=0;i<surfaces.length;i++)
            clean(surfaces[i],"601ui surface "+i);
        int[] kinds={I18n.SETMODE_ALL,
         I18n.SETMODE_PLAY,I18n.SETMODE_LOOK,
         I18n.SETMODE_PRIVACY,I18n.SETMODE_STORAGE,
         I18n.SETMODE_MANAGE,I18n.SETMODE_SWITCH};
        for(int kind:kinds){
            clean(I18n.settingsModeOptionLabel(
             kind,false,false),
             "601ui label clean "+kind);
            clean(I18n.settingsModeOptionLabel(
             kind,true,true),
             "601ui label regular clean "+kind);
            clean(I18n.settingsModeButtonLabel(
             kind,false,false),
             "601ui button clean "+kind);
            clean(I18n.settingsModeButtonLabel(
             kind,true,true),
             "601ui button regular clean "+kind);
            clean(I18n.settingsModeOptionTarget(
             kind,true,true,true,false,true,true,
             true,""),
             "601ui target regular clean "+kind);
            clean(I18n.settingsModeOptionTarget(
             kind,false,false,false,true,false,
             true,false,""),
             "601ui target kosher clean "+kind);
            String why=I18n
             .settingsModeOptionUnavailable(
              kind,false,true,false,true);
            if(!why.isEmpty())
                clean(why,"601ui why clean "+kind);
        }
        // מקור: אריח אחד, דיאלוג אחד, מיקוד
        // חוזר, רענון חי, בלי שני הישנים
        try{
            String main601=new String(
             java.nio.file.Files.readAllBytes(
             java.nio.file.Paths.get(
             "src/com/shirarabic/app/MainActivity.java")),
             java.nio.charset.StandardCharsets.UTF_8);
            String[] has601={
             "labels.add(settingsModeMenuLabel())",
             "actions.add(() -> showSettingsModeDialog())",
             "private void showSettingsModeDialog()",
             "focusSettingsModeTileInMenu()",
             "settingsModeTileDisplayNow()",
             "openSettingsFromModeDialog(kind)",
             "settingsOpenSections.add",
             "settingsKosherExtraOpen = true",
             "lockVideo()",
             "askUnlockVideo()",
             "uiHandler.removeCallbacks(tick)",
             "refreshPlayerMenuInPlace()",
             "setMinimumHeight(dp(48))",
             "ACCESSIBILITY_LIVE_REGION_POLITE",
             "preview.setSingleLine(false)",
             "dlSaveButton(box,",
             "hideTranslitPractice",
             "store.guestMode()"};
            for(String u601:has601)
             ok(main601.contains(u601),
              "601ui source "+u601);
            String[] gone601={
             "labels.add(\"⚙ הגדרות\")",
             "מצב וידאו (סיסמה)",
             "פתיחת מצב וידאו",
             "הגדרת סיסמה למצב וידאו",
             "סיסמה חדשה למצב וידאו",
             "סיסמת מצב וידאו"};
            for(String u601:gone601)
             ok(!main601.contains(u601),
              "601ui gone "+u601);
        }catch(Exception e601){
            ok(false,"601ui source "+e601);
        }
        return TestMain.passed-before601;
    }
}
