package com.shirarabic.app;
import java.util.*;
// UI טיימר שינה: האריח היה „טיימר שינה“ עיוור בלי
// מצב, הדיאלוג מהנגן הציע רק דקות בלי ✓ ובלי זמן
// נותר, סוף־שיר/סוף־תור חיו רק בהגדרות, בחירת
// דקות התחברה למצב החכם בשקט, והכותרת בכשר
// הזכירה תמונות.
final class Test580Ui {
    static void eq(Object g,Object w,String n){TestMain.eq(g,w,n);}
    static void ok(boolean c,String n){TestMain.ok(c,n);}

    static int run(){
        int before580=TestMain.passed;
        // ערך כן: כבוי/דקות/סוף־שיר/סוף־תור/שילוב
        eq(I18n.sleepValueText(0,0),"כבוי","580ui off");
        eq(I18n.sleepValueText(30,0),"30 דקות",
         "580ui minutes");
        eq(I18n.sleepValueText(0,1),"סוף השיר",
         "580ui end song");
        eq(I18n.sleepValueText(0,2),"סוף התור",
         "580ui end queue");
        eq(I18n.sleepValueText(30,1),
         "30 דקות · סוף השיר","580ui combined honest");
        eq(I18n.sleepValueText(-5,9),"כבוי",
         "580ui sane junk");
        eq(I18n.sleepValueText(20,0),"20 דקות",
         "580ui stored other minutes kept");
        // אריח חי + ערך קצר על האריח עצמו
        eq(I18n.sleepTileLabel(0,0),"טיימר שינה: כבוי",
         "580ui tile off");
        eq(I18n.sleepTileLabel(45,0),
         "טיימר שינה: 45 דקות","580ui tile minutes");
        eq(I18n.sleepTileLabel(0,2),
         "טיימר שינה: סוף התור","580ui tile queue");
        eq(I18n.sleepShortValueText(0,0),"כבוי",
         "580ui short off");
        eq(I18n.sleepShortValueText(30,0),"30 דק׳",
         "580ui short minutes");
        eq(I18n.sleepShortValueText(0,1),"סוף שיר",
         "580ui short song");
        eq(I18n.sleepShortValueText(30,2),
         "30 דק׳+סוף תור","580ui short combined");
        // מצב כן: זמן נותר רק כשהספירה באמת רצה
        eq(I18n.sleepStateText(0,0,0),
         "טיימר שינה: כבוי · הניגון ממשיך כרגיל",
         "580ui state off");
        eq(I18n.sleepStateText(30,0,754),
         "טיימר שינה: 30 דקות · עוצר בעוד 12:34",
         "580ui state remaining");
        eq(I18n.sleepStateText(30,0,0),
         "טיימר שינה: 30 דקות · הספירה תתחיל עם הניגון",
         "580ui state not started");
        eq(I18n.sleepStateText(0,1,0),
         "טיימר שינה: סוף השיר · עוצר בסוף השיר",
         "580ui state end song");
        eq(I18n.sleepStateText(0,2,0),
         "טיימר שינה: סוף התור · עוצר בסוף התור",
         "580ui state end queue");
        eq(I18n.sleepStateText(15,2,61),
         "טיימר שינה: 15 דקות · סוף התור"
         + " · עוצר בעוד 1:01 · עוצר בסוף התור",
         "580ui state combined");
        eq(I18n.sleepClockText(0),"","580ui clock zero");
        eq(I18n.sleepClockText(-3),"","580ui clock neg");
        eq(I18n.sleepClockText(65),"1:05","580ui clock");
        eq(I18n.sleepClockText(3600),"60:00",
         "580ui clock hour");
        // אפשרויות: תווית, נבחר־בדיוק, סיבה לפני הקשה
        eq(I18n.sleepOptionLabel(I18n.SLEEP_OFF),"כבוי",
         "580ui opt off");
        eq(I18n.sleepOptionLabel(15),"15 דקות",
         "580ui opt 15");
        eq(I18n.sleepOptionLabel(I18n.SLEEP_END_SONG),
         "עצור בסוף השיר","580ui opt song");
        eq(I18n.sleepOptionLabel(I18n.SLEEP_END_QUEUE),
         "עצור בסוף התור","580ui opt queue");
        ok(I18n.sleepOptionSelected(0,0,0),
         "580ui sel off");
        ok(I18n.sleepOptionSelected(30,30,0),
         "580ui sel minutes");
        ok(!I18n.sleepOptionSelected(30,30,1),
         "580ui combined not exact minutes");
        ok(!I18n.sleepOptionSelected(
         I18n.SLEEP_END_SONG,30,1),
         "580ui combined not exact song");
        ok(I18n.sleepOptionSelected(
         I18n.SLEEP_END_QUEUE,0,2),"580ui sel queue");
        eq(I18n.sleepOptionUnavailable(30,30,0),
         "כבר נבחר","580ui already chosen reason");
        eq(I18n.sleepOptionUnavailable(45,30,0),"",
         "580ui other minutes ok");
        eq(I18n.sleepOptionUnavailable(0,0,0),
         "כבר נבחר","580ui off already");
        eq(I18n.sleepOptionUnavailable(0,30,1),"",
         "580ui off from combined ok");
        // יעד חי לפני ההקשה לפי שיר/תור אמיתיים
        eq(I18n.sleepOptionTargetText(0,5,100),
         "הניגון ממשיך כרגיל","580ui target off");
        eq(I18n.sleepOptionTargetText(45,5,100),
         "עוצר בעוד 45 דקות","580ui target minutes");
        eq(I18n.sleepOptionTargetText(
         I18n.SLEEP_END_SONG,5,201),
         "עוצר בסוף השיר · נשארו 3:21",
         "580ui target song left");
        eq(I18n.sleepOptionTargetText(
         I18n.SLEEP_END_SONG,5,0),
         "עוצר בסוף השיר","580ui target song unknown");
        eq(I18n.sleepOptionTargetText(
         I18n.SLEEP_END_QUEUE,4,100),
         "עוצר בסוף התור · נשארו 4 שירים בתור",
         "580ui target queue left");
        eq(I18n.sleepOptionTargetText(
         I18n.SLEEP_END_QUEUE,1,100),
         "זה השיר האחרון בתור","580ui target last");
        eq(I18n.sleepOptionTargetText(
         I18n.SLEEP_END_QUEUE,0,100),
         "אין תור — עוצר בסוף השיר הזה",
         "580ui target no queue honest");
        // תרגומי EN/AR מלאים, חלק־חלק כמו במסך
        String[] tr580={"☾ טיימר שינה","כבוי","15 דקות",
         "עצור בסוף השיר","עצור בסוף התור","כבר נבחר",
         "לא נבחר","הניגון ממשיך כרגיל",
         "הספירה תתחיל עם הניגון","עוצר בסוף השיר",
         "עוצר בסוף התור","זה השיר האחרון בתור",
         "אין תור — עוצר בסוף השיר הזה",
         "יחליף את המצב הנוכחי","לא זמין כרגע",
         "☾ שינה: כבוי","☾ שינה: 30 דק׳",
         "☾ שינה: סוף תור"};
        for(String s580:tr580){
         ok(!I18n.tr(s580,"en").equals(s580),
          "580ui en "+s580);
         ok(!I18n.tr(s580,"ar").equals(s580),
          "580ui ar "+s580);
        }
        ok(!I18n.tr("טיימר שינה: 30 דקות","en")
          .contains("טיימר"),"580ui tile en");
        ok(!I18n.tr("טיימר שינה: סוף התור","ar")
          .contains("טיימר"),"580ui tile ar");
        ok(!I18n.tr("טיימר שינה: 30 דקות · סוף השיר",
          "en").contains("סוף"),"580ui combined en");
        ok(!I18n.tr("עוצר בעוד 12:34","en")
          .contains("עוצר"),"580ui remaining en");
        ok(!I18n.tr("עוצר בסוף השיר · נשארו 3:21",
          "ar").contains("נשארו"),"580ui song left ar");
        ok(!I18n.tr("עוצר בסוף התור · נשארו 4 שירים בתור",
          "en").contains("שירים"),"580ui queue left en");
        // אריח בקבוצת נגינה ותרגול, מצב מהתווית
        eq(Logic.playerMenuGroup("טיימר שינה: כבוי"),3,
         "580ui tile group");
        eq(Logic.menuTileState("טיימר שינה: כבוי"),
         "כבוי","580ui tile state off");
        eq(Logic.menuTileState("טיימר שינה: 30 דקות"),
         "30 דקות","580ui tile state minutes");
        // המסך באמת מחובר: אריח חי, דיאלוג דק 48dp,
        // בלי כותרת שמזכירה תמונות/וידאו בכשר
        try{
            String main580=new String(
             java.nio.file.Files.readAllBytes(
              java.nio.file.Paths.get(
               "src/com/shirarabic/app/MainActivity.java")),
              java.nio.charset.StandardCharsets.UTF_8);
            String[] uses580={
             "private void askSleepTimer()",
             "private String sleepMenuLabel()",
             "labels.add(sleepMenuLabel());",
             "actions.add(() -> askSleepTimer());",
             "label.contains(\"טיימר שינה:\")",
             "\"☾ שינה: \" + I18n.sleepShortValueText(",
             "I18n.sleepStateText(mins, mode,",
             "I18n.sleepOptionUnavailable(",
             "I18n.sleepOptionTargetText(",
             "addActionRow(box, btns[1], btns[2],"
                 + " btns[3], btns[4]);",
             "store.setSleepMode(1);",
             "store.setSleepMode(2);",
             "setSelectedState(btns[i], selected);",
             "store.sleepMode() > 0"};
            for(String u580:uses580)
                ok(main580.contains(u580),"580ui use "+u580);
            ok(!main580.contains(
             "labels.add(\"טיימר שינה\");"),
             "580ui blind tile gone");
            ok(!main580.contains(
             "sleepTimerModeLabel(videoUnlocked)"),
             "580ui kosher title mention gone");
            int from580=main580.indexOf(
             "private void askSleepTimer()");
            int to580=main580.indexOf(
             "private void showPlayerMenu()",from580);
            String body580=from580>=0&&to580>from580
             ?main580.substring(from580,to580):"";
            ok(!body580.isEmpty()
             &&body580.contains("dp(48)")
             &&body580.contains("setContentDescription")
             &&body580.contains("effectiveFontPercent()")
             &&body580.contains("unavailableTextAlpha()")
             &&body580.contains("addActionRow")
             &&body580.contains("refreshPlayerStatePill()")
             &&!body580.contains("ImageView")
             &&!body580.contains("videoUnlocked")
             &&!body580.contains("רומנטי"),
             "580ui dialog 48dp clean no images");
        }catch(Exception e580){
            ok(false,"580ui read main "+e580);
        }
        return TestMain.passed-before580;
    }
}
