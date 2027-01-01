package com.shirarabic.app;
import java.util.*;
// UI מידע על השיר: קודם האריח בתפריט
// הנגן היה עיוור („ⓘ מידע על השיר“
// בלי משך/שורות/מקום בתור לפני הקשה)
// והדיאלוג היה רשימת פרטים בלי מצב חי
// ממוקד, בלי תצוגה חיה, ועם כפתור יחיד
// „עוד מאותו זמר“ בלי יעד כן לפני הקשה.
// עכשיו אריח חי אחד ודיאלוג דק אחד עם
// משך, שורות ומקור, מקום בתור, ויעד כן
// לפני כל הקשה.
final class Test603Ui {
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
        int before603=TestMain.passed;
        // אריח חי אחד: משך אמיתי, שורות
        // ומקורן ומקום בתור לפני ההקשה,
        // או כן כשחסר
        eq(I18n.songInfoTileLabel(
            "4:32",42,"כתוביות",3,20),
         "ⓘ מידע על השיר: 4:32"
         +" · 42 שורות · כתוביות"
         +" · מקום בתור 3/20",
         "603ui tile full");
        eq(I18n.songInfoTileLabel("",0,"",0,0),
         "ⓘ מידע על השיר: משך לא ידוע"
         +" · עוד אין שורות · התור ריק",
         "603ui tile missing");
        eq(I18n.songInfoTileLabel(
            "1:02:03",1,"שורות שמורות באפליקציה",
            1,1),
         "ⓘ מידע על השיר: 1:02:03"
         +" · 1 שורות"
         +" · שורות שמורות באפליקציה"
         +" · שיר יחיד בתור",
         "603ui tile single saved");
        eq(I18n.songInfoTileLabel(
            "3:10",0,"מחפש מילים אמינות…",0,5),
         "ⓘ מידע על השיר: 3:10"
         +" · מחפש מילים אמינות…"
         +" · השיר לא בתור הנוכחי",
         "603ui tile searching not queued");
        eq(I18n.songInfoTileDisplay("4:32",42),
         "ⓘ מידע: 4:32 · 42 שורות",
         "603ui display full");
        eq(I18n.songInfoTileDisplay("",0),
         "ⓘ מידע: משך לא ידוע · עוד אין שורות",
         "603ui display missing");
        eq(I18n.songInfoTileDisplay("4:32",0),
         "ⓘ מידע: 4:32 · עוד אין שורות",
         "603ui display no lines");
        // שורות ומקום בתור: סיבות כנות
        eq(I18n.songInfoLinesPart(42,"מאגר"),
         "42 שורות · מאגר","603ui lines source");
        eq(I18n.songInfoLinesPart(42,""),
         "42 שורות","603ui lines no source");
        eq(I18n.songInfoLinesPart(0,""),
         "עוד אין שורות","603ui lines none");
        eq(I18n.songInfoQueuePart(3,20),
         "מקום בתור 3/20","603ui queue place");
        eq(I18n.songInfoQueuePart(1,1),
         "שיר יחיד בתור","603ui queue single");
        eq(I18n.songInfoQueuePart(0,5),
         "השיר לא בתור הנוכחי",
         "603ui queue not in");
        eq(I18n.songInfoQueuePart(0,0),
         "התור ריק","603ui queue empty");
        // מצב כן בראש הדיאלוג
        eq(I18n.songInfoStateText(
            "4:32",42,"כתוביות",3,20,
            true,true,true,true),
         "משך 4:32 · 42 שורות · כתוביות"
         +" · מקום בתור 3/20"
         +" · השיר מתנגן עכשיו"
         +" · במצב אורח קריאה עובדת"
         +" · מוסתר לתרגול — התצוגה ממוסכת",
         "603ui state playing guest hidden");
        eq(I18n.songInfoStateText(
            "",0,"",0,0,false,false,false,false),
         "משך לא ידוע · עוד אין שורות"
         +" · התור ריק"
         +" · השיר הזה לא מתנגן עכשיו",
         "603ui state not current");
        eq(I18n.songInfoStateText(
            "4:32",42,"מאגר",1,1,
            true,false,false,false),
         "משך 4:32 · 42 שורות · מאגר"
         +" · שיר יחיד בתור"
         +" · השיר מושהה כרגע",
         "603ui state paused");
        // כותרות וכפתורים עם מצב אמיתי
        eq(I18n.songInfoOptionLabel(
            I18n.SONGINFO_MORE,-1,0,true),
         "עוד מאותו זמר"
         +" — חיפוש שם הזמר בבית",
         "603ui label more");
        eq(I18n.songInfoOptionLabel(
            I18n.SONGINFO_LINE,11,42,true),
         "לשורה הנוכחית — שורה 12 מתוך 42",
         "603ui label line");
        eq(I18n.songInfoOptionLabel(
            I18n.SONGINFO_LINE,-1,42,true),
         "לשורה הנוכחית — עוד אין שורה נוכחית",
         "603ui label line none");
        eq(I18n.songInfoOptionLabel(
            I18n.SONGINFO_LINE,-1,0,true),
         "לשורה הנוכחית — עוד אין שורות",
         "603ui label line empty");
        eq(I18n.songInfoOptionLabel(
            I18n.SONGINFO_LINE,11,42,false),
         "לשורה הנוכחית"
         +" — השיר הזה לא מתנגן עכשיו",
         "603ui label line other song");
        eq(I18n.songInfoOptionButtonLabel(
            I18n.SONGINFO_MORE,-1,0),
         "עוד מאותו זמר","603ui button more");
        eq(I18n.songInfoOptionButtonLabel(
            I18n.SONGINFO_LINE,11,42),
         "↪ לשורה 12","603ui button line");
        eq(I18n.songInfoOptionButtonLabel(
            I18n.SONGINFO_LINE,-1,42),
         "↪ לשורה הנוכחית",
         "603ui button line none");
        // סיבה כנה לפני הקשה לכל דרך
        eq(I18n.songInfoOptionUnavailable(
            I18n.SONGINFO_MORE,true,true,
            true,true,true,true),"",
         "603ui more ok");
        eq(I18n.songInfoOptionUnavailable(
            I18n.SONGINFO_MORE,false,true,
            true,true,true,true),
         "לא ידוע שם הזמר",
         "603ui more no singer");
        eq(I18n.songInfoOptionUnavailable(
            I18n.SONGINFO_MORE,true,false,
            true,true,true,true),
         "אין אינטרנט כרגע",
         "603ui more offline");
        eq(I18n.songInfoOptionUnavailable(
            I18n.SONGINFO_LINE,true,true,
            true,true,true,true),"",
         "603ui line ok");
        eq(I18n.songInfoOptionUnavailable(
            I18n.SONGINFO_LINE,true,true,
            false,true,true,true),
         "השיר הזה לא מתנגן עכשיו",
         "603ui line other song");
        eq(I18n.songInfoOptionUnavailable(
            I18n.SONGINFO_LINE,true,true,
            true,false,false,true),
         "עוד אין שורות","603ui line empty");
        eq(I18n.songInfoOptionUnavailable(
            I18n.SONGINFO_LINE,true,true,
            true,true,false,true),
         "עוד אין שורה נוכחית",
         "603ui line no current");
        eq(I18n.songInfoOptionUnavailable(
            I18n.SONGINFO_LINE,true,true,
            true,true,true,false),
         "במצב מיקוד או נהיגה"
         +" השורות לא מוצגות",
         "603ui line focus driving");
        // יעד כן לפני הקשה לכל דרך
        eq(I18n.songInfoOptionTarget(
            I18n.SONGINFO_MORE,-1,0,
            true,true,true,false,false,""),
         "הדיאלוג והתפריט ייסגרו"
         +" · מעבר לבית וחיפוש שם הזמר"
         +" · הניגון ממשיך כפי שהוא",
         "603ui target more playing");
        eq(I18n.songInfoOptionTarget(
            I18n.SONGINFO_MORE,-1,0,
            false,true,false,true,false,""),
         "הדיאלוג והתפריט ייסגרו"
         +" · מעבר לבית וחיפוש שם הזמר"
         +" · באורח החיפוש עובד"
         +" · השיר נשאר מושהה",
         "603ui target more guest paused");
        eq(I18n.songInfoOptionTarget(
            I18n.SONGINFO_MORE,-1,0,
            false,false,false,false,false,""),
         "הדיאלוג והתפריט ייסגרו"
         +" · מעבר לבית וחיפוש שם הזמר"
         +" · אין ניגון כרגע",
         "603ui target more idle");
        eq(I18n.songInfoOptionTarget(
            I18n.SONGINFO_LINE,11,42,
            true,true,true,false,false,""),
         "הדיאלוג והתפריט ייסגרו"
         +" · המסך יגלול לשורה 12 מתוך 42"
         +" · הניגון ממשיך כפי שהוא",
         "603ui target line player");
        eq(I18n.songInfoOptionTarget(
            I18n.SONGINFO_LINE,0,10,
            false,true,false,false,true,""),
         "הדיאלוג והתפריט ייסגרו"
         +" · ייפתח הנגן והמסך יגלול"
         +" לשורה 1 מתוך 10"
         +" · בתרגול הסתרה"
         +" השורה נשארת ממוסכת"
         +" · השיר נשאר מושהה",
         "603ui target line open hidden");
        eq(I18n.songInfoOptionTarget(
            I18n.SONGINFO_MORE,-1,0,
            false,true,true,false,false,
            "אין אינטרנט כרגע"),
         "אין אינטרנט כרגע"
         +" · אפשר לבחור דרך אחרת",
         "603ui target unavailable offline");
        eq(I18n.songInfoOptionTarget(
            I18n.SONGINFO_LINE,-1,0,
            false,false,false,false,false,
            "השיר הזה לא מתנגן עכשיו"),
         "השיר הזה לא מתנגן עכשיו"
         +" · אפשר לבחור דרך אחרת",
         "603ui target unavailable other");
        // קבוצה: מידע בקבוצת שיר והגדרות
        eq(Logic.playerMenuGroup(
            I18n.songInfoTileLabel(
             "4:32",42,"כתוביות",3,20)),
         5,"603ui group song settings");
        eq(Logic.playerMenuGroup(
            I18n.songInfoTileLabel("",0,"",0,0)),
         5,"603ui group missing");
        // EN/AR מלא וכשר נקי בכל משטח
        String[] surfaces={
         I18n.songInfoTileLabel(
          "4:32",42,"כתוביות",3,20),
         I18n.songInfoTileLabel("",0,"",0,0),
         I18n.songInfoTileLabel(
          "1:02:03",1,"שורות שמורות באפליקציה",
          1,1),
         I18n.songInfoTileLabel(
          "3:10",0,"מחפש מילים אמינות…",0,5),
         I18n.songInfoTileLabel(
          "4:32",42,"שמיעה",3,20),
         I18n.songInfoTileLabel(
          "4:32",42,"אתר מילים",3,20),
         I18n.songInfoTileDisplay("4:32",42),
         I18n.songInfoTileDisplay("",0),
         I18n.songInfoStateText(
          "4:32",42,"כתוביות",3,20,
          true,true,true,true),
         I18n.songInfoStateText(
          "",0,"",0,0,false,false,false,false),
         I18n.songInfoStateText(
          "4:32",42,"מאגר",1,1,
          true,false,false,false),
         "ⓘ מידע על השיר",
         "שם השיר והזמר",
         "פרטי השיר",
         "דרכים מהמידע",
         "לא ידוע שם הזמר",
        };
        for(int i=0;i<surfaces.length;i++)
            clean(surfaces[i],"603ui surface "+i);
        int[] kinds={I18n.SONGINFO_MORE,
         I18n.SONGINFO_LINE};
        for(int kind:kinds){
            clean(I18n.songInfoOptionLabel(
             kind,11,42,true),
             "603ui label clean "+kind);
            clean(I18n.songInfoOptionLabel(
             kind,-1,0,true),
             "603ui label empty clean "+kind);
            clean(I18n.songInfoOptionLabel(
             kind,11,42,false),
             "603ui label other clean "+kind);
            clean(I18n.songInfoOptionButtonLabel(
             kind,11,42),
             "603ui button clean "+kind);
            clean(I18n.songInfoOptionButtonLabel(
             kind,-1,0),
             "603ui button empty clean "+kind);
            clean(I18n.songInfoOptionTarget(
             kind,11,42,true,true,true,
             true,true,""),
             "603ui target clean "+kind);
            clean(I18n.songInfoOptionTarget(
             kind,0,10,false,true,false,
             false,true,""),
             "603ui target open clean "+kind);
            String why=I18n
             .songInfoOptionUnavailable(
             kind,false,false,false,false,
             false,false);
            if(!why.isEmpty()){
                clean(why,"603ui why clean "+kind);
                clean(I18n.songInfoOptionTarget(
                 kind,-1,0,false,false,false,
                 false,false,why),
                 "603ui target why clean "+kind);
            }
        }
        // מקור: אריח אחד, דיאלוג אחד, מיקוד
        // חוזר, רענון חי, בלי האריח העיוור,
        // ופריט שורת־השיר נשמר
        try{
            String main603=new String(
             java.nio.file.Files.readAllBytes(
             java.nio.file.Paths.get(
             "src/com/shirarabic/app/MainActivity.java")),
             java.nio.charset.StandardCharsets.UTF_8);
            String[] has603={
             "labels.add(songInfoMenuLabel());",
             "actions.add(() -> showSongInfo(currentSong));",
             "private void showSongInfo(Song song)",
             "private String songInfoMenuLabel()",
             "private String songInfoTileDisplayNow()",
             "private String songInfoPreviewShown(Song song,",
             "private void focusSongInfoTileInMenu()",
             "focusSongInfoTileInMenu();",
             "I18n.songInfoTileLabel(",
             ".songInfoStateText(",
             ".songInfoOptionTarget(kind,",
             "I18n.songInfoRows(",
             "jumpToCurrentLine();",
             "doSearch(channel);",
             "uiHandler.removeCallbacks(tick);",
             "refreshPlayerMenuInPlace();",
             "setMinimumHeight(dp(48));",
             "ACCESSIBILITY_LIVE_REGION_POLITE",
             "preview.setSingleLine(false);",
             "dlSaveButton(box,",
             "hideTranslitPractice",
             "toast(why, Toast.LENGTH_LONG);",
             "if (label.contains(\"מידע על השיר:\"))",
             "songInfoTileDisplayNow()",
             "trJoined(\n                                    songInfoMenuLabel())",
             "I18n.ROW_INFO};",
             "else showSongInfo(song);"};
            for(String u603:has603)
             ok(main603.contains(u603),
              "603ui source "+u603);
            ok(main603.indexOf(
             "labels.add(songInfoMenuLabel());")
             ==main603.lastIndexOf(
                 "labels.add(songInfoMenuLabel());"),
             "603ui one info tile only");
            String[] gone603={
             "labels.add(\"ⓘ מידע על השיר\");",
             "? \"ⓘ מידע\""};
            for(String u603:gone603)
             ok(!main603.contains(u603),
              "603ui gone "+u603);
            int from603=main603.indexOf(
             "private int songInfoQueuePos");
            int to603=main603.indexOf(
             "private static String ratingStars",
             from603);
            String body603=from603>=0&&to603>from603
             ?main603.substring(from603,to603):"";
            ok(!body603.isEmpty()
             &&body603.contains("dp(48)")
             &&body603.contains("setContentDescription")
             &&body603.contains("effectiveFontPercent()")
             &&body603.contains("dlSaveApply(")
             &&body603.contains("guestMode()")
             &&body603.contains("online()")
             &&body603.contains("openedCurrent")
             &&body603.contains("actionOpened[0] = true")
             &&body603.contains("playerMenuDialog.dismiss()")
             &&body603.contains("showHome()")
             &&body603.contains("showPlayer()")
             &&!body603.contains("ImageView")
             &&!body603.contains("videoUnlocked")
             &&!body603.contains("\"תמונות\"")
             &&!body603.contains("\"וידאו\"")
             &&!body603.contains("\"רומנטי\""),
             "603ui dialog 48dp clean no images");
        }catch(Exception e603){
            ok(false,"603ui source "+e603);
        }
        return TestMain.passed-before603;
    }
}
