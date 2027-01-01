package com.shirarabic.app;
import java.util.*;
// UI סנכרון וכיול: קודם אריח הסנכרון החי
// הראה רק היסט, ולצדו אריח עיוור נפרד
// „כוון סנכרון לשורה“ שפעל מיד או היה
// דהוי בלי שורה נוכחית ובלי יעד לפני
// הקשה. עכשיו אריח חי אחד ודיאלוג דק
// אחד עם היסט, שורה, כיול זמין/לא ולמה,
// ויעד כן לפני כל הקשה.
final class Test602Ui {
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
        int before602=TestMain.passed;
        // אריח חי אחד: היסט, שורה נוכחית,
        // כיול זמין או לא ולמה לפני ההקשה
        eq(I18n.syncTileLabel(1.5,11,42,false,true),
         "◷ סנכרון וכיול: היסט +1.5 שנ׳"
         +" · שורה 12 מתוך 42 · כיול זמין",
         "602ui tile offset line cal");
        eq(I18n.syncTileLabel(0,0,42,false,true),
         "◷ סנכרון וכיול: ללא היסט"
         +" · שורה 1 מתוך 42 · כיול זמין",
         "602ui tile zero");
        eq(I18n.syncTileLabel(-2,-1,42,false,true),
         "◷ סנכרון וכיול: היסט −2 שנ׳"
         +" · עוד אין שורה נוכחית · כיול זמין",
         "602ui tile no current pick ok");
        eq(I18n.syncTileLabel(0,-1,0,false,false),
         "◷ סנכרון וכיול: ללא היסט"
         +" · עוד אין מילים לשיר הזה"
         +" · כיול לא זמין",
         "602ui tile no lines");
        eq(I18n.syncTileLabel(1.5,11,42,true,true),
         "◷ סנכרון וכיול: היסט +1.5 שנ׳"
         +" · שורה 12 מתוך 42"
         +" · כיול לא זמין:"
         +" במצב אורח סנכרון לא נשמר",
         "602ui tile guest");
        eq(I18n.syncTileLabel(0,3,10,false,false),
         "◷ סנכרון וכיול: ללא היסט"
         +" · שורה 4 מתוך 10"
         +" · כיול לא זמין: לשורות אין תזמון",
         "602ui tile untimed");
        eq(I18n.syncTileDisplay(1.5),
         "◷ סנכרון וכיול: +1.5 שנ׳",
         "602ui display offset");
        eq(I18n.syncTileDisplay(0),
         "◷ סנכרון וכיול: ללא היסט",
         "602ui display zero");
        // שורה וכיול: סיבות כנות לפני הקשה
        eq(I18n.syncLinePart(11,42),
         "שורה 12 מתוך 42","602ui line part");
        eq(I18n.syncLinePart(-1,42),
         "עוד אין שורה נוכחית",
         "602ui line part none");
        eq(I18n.syncLinePart(0,0),
         "עוד אין מילים לשיר הזה",
         "602ui line part empty");
        eq(I18n.syncCalCurrentUnavailable(
            false,true,true,true),"",
         "602ui cal current ok");
        eq(I18n.syncCalCurrentUnavailable(
            true,true,true,true),
         "במצב אורח סנכרון לא נשמר",
         "602ui cal current guest");
        eq(I18n.syncCalCurrentUnavailable(
            false,false,false,false),
         "עוד אין מילים לשיר הזה",
         "602ui cal current no lines");
        eq(I18n.syncCalCurrentUnavailable(
            false,true,false,false),
         "עוד אין שורה נוכחית",
         "602ui cal current no line");
        eq(I18n.syncCalCurrentUnavailable(
            false,true,true,false),
         "לשורה הנוכחית אין תזמון",
         "602ui cal current untimed");
        eq(I18n.syncCalPickUnavailable(
            false,true,true),"",
         "602ui cal pick ok");
        eq(I18n.syncCalPickUnavailable(
            true,true,true),
         "במצב אורח סנכרון לא נשמר",
         "602ui cal pick guest");
        eq(I18n.syncCalPickUnavailable(
            false,false,false),
         "עוד אין מילים לשיר הזה",
         "602ui cal pick no lines");
        eq(I18n.syncCalPickUnavailable(
            false,true,false),
         "לשורות אין תזמון",
         "602ui cal pick untimed");
        // מצב כן בראש הדיאלוג
        eq(I18n.syncStateText(1.5,11,42,
            false,true,true,false),
         "היסט נוכחי: +1.5 שנ׳"
         +" · הכיתוב מאוחר יותר"
         +" · שורה 12 מתוך 42 · כיול זמין"
         +" · השיר מתנגן עכשיו",
         "602ui state playing");
        eq(I18n.syncStateText(0,-1,0,
            true,false,false,false),
         "היסט נוכחי: ללא היסט"
         +" · הכיתוב בזמן המקורי"
         +" · עוד אין מילים לשיר הזה"
         +" · כיול לא זמין"
         +" · השיר מושהה כרגע",
         "602ui state empty guest");
        eq(I18n.syncStateText(-0.5,3,10,
            false,true,false,true),
         "היסט נוכחי: −0.5 שנ׳"
         +" · הכיתוב מוקדם יותר"
         +" · שורה 4 מתוך 10 · כיול זמין"
         +" · השיר מושהה כרגע"
         +" · מוסתר לתרגול — התצוגה ממוסכת",
         "602ui state hidden");
        // כותרות וכפתורים עם מצב אמיתי
        eq(I18n.syncOptionLabel(
            I18n.SYNC_EARLIER,11,42),
         "כיתוב מוקדם יותר — צעדי היסט אחורה",
         "602ui label earlier");
        eq(I18n.syncOptionLabel(
            I18n.SYNC_LATER,11,42),
         "כיתוב מאוחר יותר — צעדי היסט קדימה",
         "602ui label later");
        eq(I18n.syncOptionLabel(
            I18n.SYNC_RESET,11,42),
         "איפוס סנכרון — חזרה לזמן המקורי",
         "602ui label reset");
        eq(I18n.syncOptionLabel(
            I18n.SYNC_CAL_CURRENT,11,42),
         "כיול לשורה הנוכחית — שורה 12 מתוך 42",
         "602ui label cal current");
        eq(I18n.syncOptionLabel(
            I18n.SYNC_CAL_CURRENT,-1,42),
         "כיול לשורה הנוכחית"
         +" — עוד אין שורה נוכחית",
         "602ui label cal no line");
        eq(I18n.syncOptionLabel(
            I18n.SYNC_CAL_PICK,11,42),
         "כיול לפי בחירת שורה"
         +" — השורה שמתנגנת עכשיו",
         "602ui label cal pick");
        eq(I18n.syncOptionLabel(
            I18n.SYNC_RETRY,-1,0),
         "חיפוש מילים שוב"
         +" — סנכרון יופיע כשיהיו מילים",
         "602ui label retry");
        eq(I18n.syncOptionLabel(
            I18n.SYNC_PASTE,-1,0),
         "הדבקת מילים"
         +" — סנכרון יופיע כשיהיו מילים",
         "602ui label paste");
        eq(I18n.syncStepButtonLabel(-0.5),
         "מוקדם −0.5 שנ׳","602ui button earlier half");
        eq(I18n.syncStepButtonLabel(-1),
         "מוקדם −1 שנ׳","602ui button earlier full");
        eq(I18n.syncStepButtonLabel(0.5),
         "מאוחר +0.5 שנ׳","602ui button later half");
        eq(I18n.syncStepButtonLabel(1),
         "מאוחר +1 שנ׳","602ui button later full");
        eq(I18n.syncOptionButtonLabel(
            I18n.SYNC_RESET,11,42),
         "↺ אפס סנכרון","602ui button reset");
        eq(I18n.syncOptionButtonLabel(
            I18n.SYNC_CAL_CURRENT,11,42),
         "◷ כייל לשורה 12",
         "602ui button cal current");
        eq(I18n.syncOptionButtonLabel(
            I18n.SYNC_CAL_CURRENT,-1,42),
         "◷ כייל לשורה הנוכחית",
         "602ui button cal no line");
        eq(I18n.syncOptionButtonLabel(
            I18n.SYNC_CAL_PICK,11,42),
         "◷ בחר שורה לכיול",
         "602ui button cal pick");
        eq(I18n.syncOptionButtonLabel(
            I18n.SYNC_RETRY,-1,0),
         "↻ חפש מילים שוב","602ui button retry");
        eq(I18n.syncOptionButtonLabel(
            I18n.SYNC_PASTE,-1,0),
         "✎ הדבק מילים","602ui button paste");
        // סיבה כנה לפני הקשה לכל דרך
        eq(I18n.syncOptionUnavailable(
            I18n.SYNC_EARLIER,0,false,
            true,true,true,true,true),"",
         "602ui earlier ok");
        eq(I18n.syncOptionUnavailable(
            I18n.SYNC_EARLIER,-30,false,
            true,true,true,true,true),
         "ההיסט כבר במינימום −30 שנ׳",
         "602ui earlier min");
        eq(I18n.syncOptionUnavailable(
            I18n.SYNC_LATER,30,false,
            true,true,true,true,true),
         "ההיסט כבר במקסימום 30 שנ׳",
         "602ui later max");
        eq(I18n.syncOptionUnavailable(
            I18n.SYNC_LATER,0,true,
            true,true,true,true,true),
         "במצב אורח סנכרון לא נשמר",
         "602ui later guest");
        eq(I18n.syncOptionUnavailable(
            I18n.SYNC_RESET,0,false,
            true,true,true,true,true),
         "הסנכרון כבר מאופס",
         "602ui reset already");
        eq(I18n.syncOptionUnavailable(
            I18n.SYNC_RESET,1.5,false,
            true,true,true,true,true),"",
         "602ui reset ok");
        eq(I18n.syncOptionUnavailable(
            I18n.SYNC_CAL_CURRENT,0,false,
            true,false,false,true,true),
         "עוד אין שורה נוכחית",
         "602ui cal current why");
        eq(I18n.syncOptionUnavailable(
            I18n.SYNC_CAL_PICK,0,false,
            false,false,false,false,true),
         "עוד אין מילים לשיר הזה",
         "602ui cal pick why");
        eq(I18n.syncOptionUnavailable(
            I18n.SYNC_RETRY,0,false,
            false,false,false,false,false),
         "אין אינטרנט כרגע",
         "602ui retry offline");
        eq(I18n.syncOptionUnavailable(
            I18n.SYNC_RETRY,0,true,
            false,false,false,false,true),"",
         "602ui retry guest ok");
        eq(I18n.syncOptionUnavailable(
            I18n.SYNC_PASTE,0,true,
            false,false,false,false,true),
         "במצב אורח מילים שהודבקו לא נשמרות",
         "602ui paste guest");
        // יעד כן לפני הקשה לכל דרך
        eq(I18n.syncOptionTarget(
            I18n.SYNC_EARLIER,1.5,11,42,0,""),
         "חצי שניה מוקדם יותר: יהיה +1 שנ׳"
         +" · שניה מוקדם יותר: יהיה +0.5 שנ׳"
         +" · נשמר לשיר הזה"
         +" · הדיאלוג נשאר פתוח ומתעדכן",
         "602ui target earlier");
        eq(I18n.syncOptionTarget(
            I18n.SYNC_LATER,0,11,42,0,""),
         "חצי שניה מאוחר יותר: יהיה +0.5 שנ׳"
         +" · שניה מאוחר יותר: יהיה +1 שנ׳"
         +" · נשמר לשיר הזה"
         +" · הדיאלוג נשאר פתוח ומתעדכן",
         "602ui target later");
        eq(I18n.syncOptionTarget(
            I18n.SYNC_RESET,1.5,11,42,0,""),
         "ההיסט יהיה ללא היסט"
         +" · הכיתוב יחזור לזמן המקורי"
         +" · נשמר לשיר הזה"
         +" · הדיאלוג נשאר פתוח ומתעדכן",
         "602ui target reset");
        eq(I18n.syncOptionTarget(
            I18n.SYNC_CAL_CURRENT,0,11,42,2,""),
         "שורת היעד היא שורה 12 מתוך 42"
         +" · ההקשה אומרת שהשורה הזאת"
         +" מתחילה עכשיו"
         +" · ההיסט יהיה +2 שנ׳"
         +" · נשמר לשיר הזה"
         +" · הדיאלוג נשאר פתוח ומתעדכן",
         "602ui target cal current");
        eq(I18n.syncOptionTarget(
            I18n.SYNC_CAL_PICK,0,11,42,0,""),
         "ייפתח רשימת שורות קרובות"
         +" לשורה הנוכחית"
         +" · בחר את השורה שמתנגנת עכשיו"
         +" · ההיסט יישמר לשיר הזה"
         +" · ביטול חוזר לכאן"
         +" · הדיאלוג נשאר פתוח ומתעדכן",
         "602ui target cal pick");
        eq(I18n.syncOptionTarget(
            I18n.SYNC_RETRY,0,-1,0,0,""),
         "החיפוש יתחיל מיד"
         +" · הדיאלוג ייסגר והתפריט נשאר מתחת"
         +" · סנכרון יופיע כשיהיו מילים",
         "602ui target retry");
        eq(I18n.syncOptionTarget(
            I18n.SYNC_PASTE,0,-1,0,0,""),
         "ייפתח שדה הדבקת מילים"
         +" · הדיאלוג ייסגר והתפריט נשאר מתחת"
         +" · סנכרון יופיע כשיהיו מילים",
         "602ui target paste");
        eq(I18n.syncOptionTarget(
            I18n.SYNC_CAL_CURRENT,0,-1,42,0,
            "עוד אין שורה נוכחית"),
         "עוד אין שורה נוכחית"
         +" · אפשר לבחור דרך אחרת",
         "602ui target unavailable no line");
        eq(I18n.syncOptionTarget(
            I18n.SYNC_CAL_PICK,0,11,42,0,
            "במצב אורח סנכרון לא נשמר"),
         "במצב אורח סנכרון לא נשמר"
         +" · אפשר לבחור דרך אחרת",
         "602ui target unavailable guest");
        // קבוצה והישארות בתפריט: סנכרון
        // בקבוצת חזרה וסנכרון גם עם שורה/מילים
        eq(Logic.playerMenuGroup(
            I18n.syncTileLabel(1.5,11,42,
             false,true)),
         0,"602ui group line");
        eq(Logic.playerMenuGroup(
            I18n.syncTileLabel(0,-1,0,
             false,false)),
         0,"602ui group no lines");
        ok(Logic.playerMenuStaysOpen(
            I18n.syncTileLabel(1.5,11,42,
             false,true)),
         "602ui menu stays open");
        // EN/AR מלא וכשר נקי בכל משטח
        String[] surfaces={
         I18n.syncTileLabel(1.5,11,42,false,true),
         I18n.syncTileLabel(0,0,42,false,true),
         I18n.syncTileLabel(-2,-1,42,false,true),
         I18n.syncTileLabel(0,-1,0,false,false),
         I18n.syncTileLabel(1.5,11,42,true,true),
         I18n.syncTileLabel(0,3,10,false,false),
         I18n.syncTileDisplay(1.5),
         I18n.syncTileDisplay(0),
         I18n.syncStateText(1.5,11,42,
          false,true,true,false),
         I18n.syncStateText(0,-1,0,
          true,false,false,false),
         I18n.syncStateText(-0.5,3,10,
          false,true,false,true),
         "◷ סנכרון וכיול",
         "דרכי הסנכרון והכיול",
         "השיר עכשיו",
         "השיר התחלף, פתח את הסנכרון שוב",
         "איזו שורה מתנגנת עכשיו?",
         "הסנכרון כוון ונשמר לשיר הזה",
        };
        for(int i=0;i<surfaces.length;i++)
            clean(surfaces[i],"602ui surface "+i);
        int[] kinds={I18n.SYNC_EARLIER,
         I18n.SYNC_LATER,I18n.SYNC_RESET,
         I18n.SYNC_CAL_CURRENT,
         I18n.SYNC_CAL_PICK,I18n.SYNC_RETRY,
         I18n.SYNC_PASTE};
        for(int kind:kinds){
            clean(I18n.syncOptionLabel(kind,11,42),
             "602ui label clean "+kind);
            clean(I18n.syncOptionLabel(kind,-1,0),
             "602ui label empty clean "+kind);
            clean(I18n.syncOptionButtonLabel(
             kind,11,42),
             "602ui button clean "+kind);
            clean(I18n.syncOptionButtonLabel(
             kind,-1,0),
             "602ui button empty clean "+kind);
            clean(I18n.syncOptionTarget(
             kind,1.5,11,42,2,""),
             "602ui target clean "+kind);
            String why=I18n.syncOptionUnavailable(
             kind,0,true,false,false,false,
             false,false);
            if(!why.isEmpty()){
                clean(why,"602ui why clean "+kind);
                clean(I18n.syncOptionTarget(
                 kind,0,-1,0,0,why),
                 "602ui target why clean "+kind);
            }
        }
        for(double step:new double[]{-1,-0.5,0.5,1})
            clean(I18n.syncStepButtonLabel(step),
             "602ui step clean "+step);
        // מקור: אריח אחד, דיאלוג אחד, מיקוד
        // חוזר, רענון חי, בלי האריח העיוור
        try{
            String main602=new String(
             java.nio.file.Files.readAllBytes(
             java.nio.file.Paths.get(
             "src/com/shirarabic/app/MainActivity.java")),
             java.nio.charset.StandardCharsets.UTF_8);
            String[] has602={
             "labels.add(syncMenuLabel());",
             "actions.add(() -> showSyncDialog());",
             "private void showSyncDialog()",
             "private String syncMenuLabel()",
             "private String syncTileDisplayNow()",
             "private String syncPreviewShown()",
             "private void focusSyncTileInMenu()",
             "focusSyncTileInMenu();",
             "I18n.syncTileLabel(cur, idx,",
             ".syncStateText(cur, idx, total,",
             ".syncOptionTarget(kind, cur,",
             "askAlignLine(refresh);",
             "private void askAlignLine(Runnable afterPick)",
             "uiHandler.removeCallbacks(tick);",
             "refreshPlayerMenuInPlace();",
             "setMinimumHeight(dp(48));",
             "ACCESSIBILITY_LIVE_REGION_POLITE",
             "preview.setSingleLine(false);",
             "dlSaveButton(box,",
             "hideTranslitPractice",
             "toast(why, Toast.LENGTH_LONG);",
             "if (label.contains(\"סנכרון וכיול:\"))",
             "syncTileDisplayNow()",
             "trJoined(\n                                    syncMenuLabel())"};
            for(String u602:has602)
             ok(main602.contains(u602),
              "602ui source "+u602);
            ok(main602.indexOf(
             "labels.add(syncMenuLabel());")
             ==main602.lastIndexOf(
                 "labels.add(syncMenuLabel());"),
             "602ui one sync tile only");
            String[] gone602={
             "labels.add(\"כוון סנכרון לשורה\");",
             "actions.add(() -> askAlignLine());",
             "label.contains(\"סנכרון תעתיק:\")",
             "label.contains(\"כוון סנכרון\")"};
            for(String u602:gone602)
             ok(!main602.contains(u602),
              "602ui gone "+u602);
            int from602=main602.indexOf(
             "private boolean syncAnyTimed()");
            int to602=main602.indexOf(
             "private void applySyncOffset",from602);
            String body602=from602>=0&&to602>from602
             ?main602.substring(from602,to602):"";
            ok(!body602.isEmpty()
             &&body602.contains("dp(48)")
             &&body602.contains("setContentDescription")
             &&body602.contains("effectiveFontPercent()")
             &&body602.contains("dlSaveApply(")
             &&body602.contains("guestMode()")
             &&body602.contains("retryLyrics()")
             &&body602.contains("askPasteLyrics()")
             &&!body602.contains("ImageView")
             &&!body602.contains("videoUnlocked")
             &&!body602.contains("תמונות")
             &&!body602.contains("וידאו")
             &&!body602.contains("רומנטי"),
             "602ui dialog 48dp clean no images");
            int align602=main602.indexOf(
             "private void askAlignLine(Runnable");
            String alignBody602=align602>=0
             ?main602.substring(align602,
                 Math.min(main602.length(),
                     align602+3400)):"";
            ok(alignBody602.contains("guestBlocked()")
             &&alignBody602.contains(
                 "applySyncOffset(songId, offset);")
             &&alignBody602.contains("afterPick.run();")
             &&!alignBody602.contains("showPlayer();"),
             "602ui align returns to dialog");
        }catch(Exception e602){
            ok(false,"602ui source "+e602);
        }
        return TestMain.passed-before602;
    }
}
