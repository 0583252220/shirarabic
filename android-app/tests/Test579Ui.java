package com.shirarabic.app;
import java.util.*;
// 57.9 UI tests split out like Test578Ui:
// שני אריחי „סנכרון ±0.5“ היו עיוורים — ההיסט
// הנוכחי לא נראה בשום מסך, בלי איפוס ובלי סיבה
// באורח/בלי מילים/בגבול.
final class Test579Ui {
    static void eq(Object g,Object w,String n){TestMain.eq(g,w,n);}
    static void ok(boolean c,String n){TestMain.ok(c,n);}

    static int run(){
        int before579=TestMain.passed;
        // תצוגת היסט כנה: בלי 0 מדומה, עשירית, גבול ±30
        eq(I18n.syncOffsetText(0),"ללא היסט","579ui zero");
        eq(I18n.syncOffsetText(0.04),"ללא היסט",
         "579ui tiny zero");
        eq(I18n.syncOffsetText(1.5),"+1.5 שנ׳","579ui plus");
        eq(I18n.syncOffsetText(-2),"−2 שנ׳","579ui minus");
        eq(I18n.syncOffsetText(1.24),"+1.2 שנ׳",
         "579ui tenth");
        eq(I18n.syncOffsetText(99),"+30 שנ׳","579ui clamp hi");
        eq(I18n.syncOffsetText(-99),"−30 שנ׳",
         "579ui clamp lo");
        eq(I18n.syncOffsetText(Double.NaN),"ללא היסט",
         "579ui nan");
        eq(I18n.syncOffsetText(Double.POSITIVE_INFINITY),
         "ללא היסט","579ui inf");
        // מצב עם כיוון הכיתוב, לא רק מספר
        eq(I18n.syncOffsetStateText(0),
         "היסט נוכחי: ללא היסט · הכיתוב בזמן המקורי",
         "579ui state zero");
        eq(I18n.syncOffsetStateText(1.5),
         "היסט נוכחי: +1.5 שנ׳ · הכיתוב מאוחר יותר",
         "579ui state later");
        eq(I18n.syncOffsetStateText(-0.5),
         "היסט נוכחי: −0.5 שנ׳ · הכיתוב מוקדם יותר",
         "579ui state earlier");
        eq(I18n.syncStepLabel(0.5),"כיתוב מאוחר יותר",
         "579ui step later label");
        eq(I18n.syncStepLabel(-1),"כיתוב מוקדם יותר",
         "579ui step earlier label");
        // סיבות לפני הקשה: אורח, בלי מילים, גבולות
        eq(I18n.syncStepUnavailable(0,0.5,false,true),"",
         "579ui step ok");
        eq(I18n.syncStepUnavailable(0,0.5,true,true),
         "במצב אורח סנכרון לא נשמר","579ui step guest");
        eq(I18n.syncStepUnavailable(0,0.5,false,false),
         "עוד אין מילים לשיר הזה","579ui step no lines");
        eq(I18n.syncStepUnavailable(30,0.5,false,true),
         "ההיסט כבר במקסימום 30 שנ׳","579ui step max");
        eq(I18n.syncStepUnavailable(-30,-0.5,false,true),
         "ההיסט כבר במינימום −30 שנ׳","579ui step min");
        eq(I18n.syncStepUnavailable(30,-0.5,false,true),"",
         "579ui step down from max ok");
        eq(I18n.syncStepUnavailable(-30,1,false,true),"",
         "579ui step up from min ok");
        eq(I18n.syncStepUnavailable(29.8,0.5,false,true),"",
         "579ui step near max ok");
        // איפוס: נראה תמיד, דהוי עם סיבה כשאין מה לאפס
        eq(I18n.syncResetUnavailable(1.5,false,true),"",
         "579ui reset ok");
        eq(I18n.syncResetUnavailable(0,false,true),
         "הסנכרון כבר מאופס","579ui reset already");
        eq(I18n.syncResetUnavailable(1.5,true,true),
         "במצב אורח סנכרון לא נשמר","579ui reset guest");
        eq(I18n.syncResetUnavailable(1.5,false,false),
         "עוד אין מילים לשיר הזה","579ui reset no lines");
        // תרגומי EN/AR מלאים, חלק־חלק כמו במסך
        String[] tr579={"סנכרון תעתיק","ללא היסט",
         "הכיתוב בזמן המקורי","הכיתוב מאוחר יותר",
         "הכיתוב מוקדם יותר","↺ אפס סנכרון",
         "במצב אורח סנכרון לא נשמר",
         "ההיסט כבר במקסימום 30 שנ׳",
         "ההיסט כבר במינימום −30 שנ׳",
         "הסנכרון כבר מאופס","יהיה",
         "סנכרון יופיע כשיהיו מילים לשיר הזה",
         "מוקדם −0.5","מאוחר +1",
         "◷ סנכרון: +1.5 שנ׳","◷ סנכרון: ללא היסט"};
        for(String s579:tr579){
         ok(!I18n.tr(s579,"en").equals(s579),
          "579ui en "+s579);
         ok(!I18n.tr(s579,"ar").equals(s579),
          "579ui ar "+s579);
        }
        ok(!I18n.tr("היסט נוכחי: +1.5 שנ׳","en")
          .contains("היסט"),"579ui state en");
        ok(!I18n.tr("היסט נוכחי: +1.5 שנ׳","ar")
          .contains("היסט"),"579ui state ar");
        ok(!I18n.tr("סנכרון תעתיק: +1.5 שנ׳","en")
          .contains("סנכרון"),"579ui tile en");
        ok(!I18n.tr("סנכרון תעתיק: ללא היסט","ar")
          .contains("היסט"),"579ui tile ar");
        // אריח בקבוצת חזרה וסנכרון, תפריט נשאר מתחת
        // לדיאלוג, מצב האריח הוא ההיסט עצמו
        eq(Logic.playerMenuGroup("סנכרון תעתיק: +1.5 שנ׳"),0,
         "579ui tile group sync");
        ok(Logic.playerMenuStaysOpen(
         "סנכרון תעתיק: +1.5 שנ׳"),"579ui tile stays");
        eq(Logic.menuTileState("סנכרון תעתיק: +1.5 שנ׳"),
         "+1.5 שנ׳","579ui tile state");
        eq(Logic.menuTileState("סנכרון תעתיק: ללא היסט"),
         "ללא היסט","579ui tile state zero");
        // המסך באמת מחובר: אריח חי אחד במקום שני
        // עיוורים, דיאלוג 48dp, מצב ריק עם פעולה,
        // אורח דהוי עם סיבה, בלי תמונות/רומנטי
        try{
            String main579=new String(
             java.nio.file.Files.readAllBytes(
              java.nio.file.Paths.get(
               "src/com/shirarabic/app/MainActivity.java")),
              java.nio.charset.StandardCharsets.UTF_8);
            String[] uses579={
             "private void showSyncDialog()",
             "private String syncMenuLabel()",
             "labels.add(syncMenuLabel());",
             "actions.add(() -> showSyncDialog());",
             "label.contains(\"סנכרון וכיול:\")",
             "syncTileDisplayNow()",
             "I18n.syncStepUnavailable(",
             "I18n.syncOptionUnavailable(",
             ".syncStateText(cur, idx, total,",
             "dlSaveButton(box,",
             "dlSaveApply(stepBtns[s],",
             "I18n.syncOptionButtonLabel(",
             "askAlignLine(refresh);",
             "focusSyncTileInMenu();",
             "private void applySyncOffset(String songId"};
            for(String u579:uses579)
                ok(main579.contains(u579),"579ui use "+u579);
            ok(!main579.contains(
             "labels.add(\"סנכרון −0.5 שנ׳\");"),
             "579ui blind tile minus gone");
            ok(!main579.contains(
             "labels.add(\"סנכרון +0.5 שנ׳\");"),
             "579ui blind tile plus gone");
            int from579=main579.indexOf(
             "private void showSyncDialog()");
            int to579=main579.indexOf(
             "private void refreshLineNotesOnPlayer",from579);
            String body579=from579>=0&&to579>from579
             ?main579.substring(from579,to579):"";
            ok(!body579.isEmpty()
             &&body579.contains("dp(48)")
             &&body579.contains("setContentDescription")
             &&body579.contains("effectiveFontPercent()")
             &&body579.contains("dlSaveApply(")
             &&body579.contains("guestMode()")
             &&body579.contains("retryLyrics()")
             &&body579.contains("askPasteLyrics()")
             &&!body579.contains("ImageView")
             &&!body579.contains("videoUnlocked")
             &&!body579.contains("רומנטי"),
             "579ui dialog 48dp clean no images");
            int align579=main579.indexOf(
             "private void askAlignLine(Runnable");
            String alignBody579=align579>=0
             ?main579.substring(align579,
                 Math.min(main579.length(),align579+2600))
             :"";
            ok(alignBody579.contains("guestBlocked()")
             &&alignBody579.contains(
                 "applySyncOffset(songId, offset);"),
             "579ui align guest honest clamped");
        }catch(Exception e579){
            ok(false,"579ui read main "+e579);
        }
        return TestMain.passed-before579;
    }
}
