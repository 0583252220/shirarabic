package com.shirarabic.app;
import java.util.*;
// UI מהירות: שני אריחים סובבו בעיוורון על אותו
// store.speed („מהירות: מהירות ×1.25“ בכפילות
// ו„האטה לתרגול“), בלי בחירה ישירה/✓/יעד, וחלק
// מהמהירויות לא נגישות מכל אריח. המחרוזות
// „האטה מדורגת לתרגול“/„מהירות רגילה“ היו
// מתורגמות בלי מסך.
final class Test581Ui {
    static void eq(Object g,Object w,String n){TestMain.eq(g,w,n);}
    static void ok(boolean c,String n){TestMain.ok(c,n);}

    static int run(){
        int before581=TestMain.passed;
        // איחוד כן: כל מהירות משני האריחים הישנים
        // נגישה עכשיו מאותו דיאלוג, בסדר עולה
        eq(Logic.SPEED_CHOICES.length,9,"581ui choices n");
        for(int i=1;i<Logic.SPEED_CHOICES.length;i++)
            ok(Logic.SPEED_CHOICES[i]
             >Logic.SPEED_CHOICES[i-1],"581ui ascending "+i);
        for(float s:Logic.SPEEDS)
            ok(I18n.speedIsChoice(s),"581ui old speed "+s);
        for(float s:Logic.PRACTICE_SPEEDS)
            ok(I18n.speedIsChoice(s),"581ui practice "+s);
        ok(!I18n.speedIsChoice(0.33f),"581ui custom not choice");
        ok(!I18n.speedIsChoice(2f),"581ui max not choice");
        // ערך כן, בלי אפסים מיותרים, טווח Store
        eq(I18n.speedValueText(1f),"×1","581ui v1");
        eq(I18n.speedValueText(0.75f),"×0.75","581ui v75");
        eq(I18n.speedValueText(0.6f),"×0.6","581ui v6");
        eq(I18n.speedValueText(1.25f),"×1.25","581ui v125");
        eq(I18n.speedValueText(1.5f),"×1.5","581ui v15");
        eq(I18n.speedValueText(0.5f),"×0.5","581ui v5");
        eq(I18n.speedValueText(0.33f),"×0.33","581ui v33");
        eq(I18n.speedValueText(Float.NaN),"×1","581ui v nan");
        eq(I18n.speedValueText(0f),"×0.25","581ui v floor");
        eq(I18n.speedValueText(3f),"×2","581ui v cap");
        eq(I18n.speedSane(Float.POSITIVE_INFINITY),1f,
         "581ui sane inf");
        // אריח חי בלי כפילות
        eq(I18n.speedTileLabel(1f),"מהירות: ×1",
         "581ui tile 1");
        eq(I18n.speedTileLabel(0.75f),"מהירות: ×0.75",
         "581ui tile 75");
        ok(!I18n.speedTileLabel(1.25f)
          .contains("מהירות: מהירות"),"581ui tile no dup");
        // סוג במילים
        eq(I18n.speedKindText(0.9f),"האטה לתרגול",
         "581ui kind slow");
        eq(I18n.speedKindText(1f),"מהירות רגילה",
         "581ui kind normal");
        eq(I18n.speedKindText(1.25f),"מהירות מוגברת",
         "581ui kind fast");
        // אפשרויות: תווית, נבחר־בדיוק, סיבה לפני הקשה
        eq(I18n.speedOptionLabel(1f),"×1 · רגילה",
         "581ui opt normal");
        eq(I18n.speedOptionLabel(0.75f),"×0.75",
         "581ui opt 75");
        ok(I18n.speedOptionSelected(0.75f,0.75f),
         "581ui sel exact");
        ok(!I18n.speedOptionSelected(0.75f,0.8f),
         "581ui sel other");
        ok(I18n.speedOptionSelected(0.33f,0.33f),
         "581ui sel custom kept");
        eq(I18n.speedOptionUnavailable(0.75f,0.75f),
         "כבר נבחר","581ui already reason");
        eq(I18n.speedOptionUnavailable(0.8f,0.75f),"",
         "581ui other ok");
        // שעון ויעד חי: מתי השיר ייגמר במהירות הזו
        eq(I18n.speedClockText(0),"","581ui clock zero");
        eq(I18n.speedClockText(65),"1:05","581ui clock");
        eq(I18n.speedClockText(3600),"1:00:00",
         "581ui clock hour");
        eq(I18n.speedClockText(3723),"1:02:03",
         "581ui clock hms");
        eq(I18n.speedOptionTargetText(0.5f,180),
         "ייגמר בעוד ~6:00","581ui target half");
        eq(I18n.speedOptionTargetText(1.5f,180),
         "ייגמר בעוד ~2:00","581ui target fast");
        eq(I18n.speedOptionTargetText(1f,201),
         "ייגמר בעוד ~3:21","581ui target normal");
        eq(I18n.speedOptionTargetText(0.75f,240),
         "ייגמר בעוד ~5:20","581ui target practice");
        eq(I18n.speedOptionTargetText(0.75f,0),
         "האטה לתרגול","581ui target unknown slow");
        eq(I18n.speedOptionTargetText(1.25f,0),
         "מהירות מוגברת","581ui target unknown fast");
        eq(I18n.speedOptionTargetText(1f,-5),
         "מהירות רגילה","581ui target unknown normal");
        // מצב כן בראש הדיאלוג
        eq(I18n.speedStateText(1f,0),
         "מהירות נוכחית: ×1 · מהירות רגילה",
         "581ui state normal");
        eq(I18n.speedStateText(0.75f,180),
         "מהירות נוכחית: ×0.75 · האטה לתרגול"
         + " · נשארו 3:00 · ייגמר בעוד ~4:00",
         "581ui state practice");
        eq(I18n.speedStateText(1.5f,180),
         "מהירות נוכחית: ×1.5 · מהירות מוגברת"
         + " · נשארו 3:00 · ייגמר בעוד ~2:00",
         "581ui state fast");
        eq(I18n.speedStateText(0.33f,0),
         "מהירות נוכחית: ×0.33 · האטה לתרגול",
         "581ui state custom honest");
        // תרגומי EN/AR מלאים, חלק־חלק כמו במסך
        String[] tr581={"◐ מהירות והאטה לתרגול","מהירות",
         "האטה לתרגול","מהירות רגילה","מהירות מוגברת",
         "כבר נבחר","לא נבחר","לא זמין כרגע",
         "×1 · רגילה","×0.75 · נוכחית"};
        for(String s581:tr581){
         ok(!I18n.tr(s581,"en").equals(s581),
          "581ui en "+s581);
         ok(!I18n.tr(s581,"ar").equals(s581),
          "581ui ar "+s581);
        }
        ok(!I18n.tr("מהירות: ×0.75","en")
          .contains("מהירות"),"581ui tile en");
        ok(!I18n.tr("מהירות: ×0.75","ar")
          .contains("מהירות"),"581ui tile ar");
        ok(!I18n.tr("מהירות נוכחית: ×0.75","en")
          .contains("מהירות"),"581ui state head en");
        ok(!I18n.tr("מהירות נוכחית: ×0.75","ar")
          .contains("נוכחית"),"581ui state head ar");
        ok(!I18n.tr("ייגמר בעוד ~4:00","en")
          .contains("ייגמר"),"581ui target en");
        ok(!I18n.tr("ייגמר בעוד ~4:00","ar")
          .contains("בעוד"),"581ui target ar");
        ok(!I18n.tr("נשארו 3:00","en")
          .contains("נשארו"),"581ui left en");
        // אריח בקבוצת נגינה ותרגול, מצב מהתווית,
        // התפריט נשאר מתחת לדיאלוג
        eq(Logic.playerMenuGroup("מהירות: ×0.75"),3,
         "581ui tile group");
        eq(Logic.menuTileState("מהירות: ×0.75"),"×0.75",
         "581ui tile state");
        ok(Logic.playerMenuStaysOpen("מהירות: ×0.75"),
         "581ui menu stays");
        // המסך באמת מחובר: אריח חי אחד, דיאלוג דק
        // 48dp, בלי שני מסובבים עיוורים
        try{
            String main581=new String(
             java.nio.file.Files.readAllBytes(
              java.nio.file.Paths.get(
               "src/com/shirarabic/app/MainActivity.java")),
              java.nio.charset.StandardCharsets.UTF_8);
            String[] uses581={
             "private void showSpeedDialog()",
             "private String speedMenuLabel()",
             "labels.add(speedMenuLabel());",
             "actions.add(() -> showSpeedDialog());",
             "Logic.SPEED_CHOICES",
             "I18n.speedIsChoice(store.speed())",
             "I18n.speedStateText(cur,",
             "I18n.speedOptionUnavailable(",
             ".speedOptionTargetText(v,",
             "addActionRow(box, btns[at], btns[at + 1],",
             "applySpeed(v);",
             "setSelectedState(btns[i], selected);",
             "else if (onlySpeed) showSpeedDialog();"};
            for(String u581:uses581)
                ok(main581.contains(u581),"581ui use "+u581);
            ok(!main581.contains("Logic.nextSpeed("),
             "581ui blind speed cycle gone");
            ok(!main581.contains("Logic.nextPracticeSpeed("),
             "581ui blind practice cycle gone");
            ok(!main581.contains(
             "labels.add(\"מהירות: \""),
             "581ui dup tile gone");
            int from581=main581.indexOf(
             "private void showSpeedDialog()");
            int to581=main581.indexOf(
             "private String sleepMenuLabel()",from581);
            String body581=from581>=0&&to581>from581
             ?main581.substring(from581,to581):"";
            ok(!body581.isEmpty()
             &&body581.contains("dp(48)")
             &&body581.contains("setContentDescription")
             &&body581.contains("effectiveFontPercent()")
             &&body581.contains("unavailableTextAlpha()")
             &&body581.contains("addActionRow")
             &&body581.contains("refreshPlayerMenuInPlace()")
             &&!body581.contains("ImageView")
             &&!body581.contains("videoUnlocked")
             &&!body581.contains("רומנטי"),
             "581ui dialog 48dp clean no images");
        }catch(Exception e581){
            ok(false,"581ui read main "+e581);
        }
        return TestMain.passed-before581;
    }
}
