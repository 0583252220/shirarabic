package com.shirarabic.app;
import java.util.*;
// UI לולאת A-B: אריח אחד הסתובב בעיוורון סמן A
// כאן→סמן B כאן→לולאה (נקה), בלי לדעת לפני הקשה
// מה יקרה, בלי סימון A מחדש/ניקוי A בלבד/קפיצה
// ל־A/אורך קטע, ובכשר הקשה מחקה מצב קיים בשקט
// עם טוסט. עכשיו אריח חי אחד ודיאלוג דק עם יעד
// וסיבה לפני כל הקשה.
final class Test584Ui {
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
        int before584=TestMain.passed;
        // שפיות סימון/מיקום ותקפות בדיוק כמו validAb:
        // B אחרי A ביותר משנייה אחת, לא בדיוק שנייה
        eq(I18n.abLoopSaneMark(65),65.0,"584ui sane mark");
        eq(I18n.abLoopSaneMark(-1),-1.0,"584ui sane unset");
        eq(I18n.abLoopSaneMark(Double.NaN),-1.0,
         "584ui sane nan mark");
        eq(I18n.abLoopSanePos(-3),0.0,"584ui sane pos floor");
        eq(I18n.abLoopSanePos(Double.NaN),0.0,
         "584ui sane pos nan");
        ok(I18n.abLoopHasA(0)&&!I18n.abLoopHasA(-1),
         "584ui has a");
        ok(I18n.abLoopHasB(80)&&!I18n.abLoopHasB(Double.NaN),
         "584ui has b");
        ok(I18n.abLoopOn(65,80),"584ui on");
        ok(!I18n.abLoopOn(65,66),"584ui exactly 1s off");
        ok(I18n.abLoopOn(65,66.01),"584ui over 1s on");
        ok(!I18n.abLoopOn(-1,80),"584ui b only not on");
        ok(!I18n.abLoopOn(80,65),"584ui reversed off");
        eq(I18n.abLoopLengthSec(65,80),15.0,"584ui length");
        eq(I18n.abLoopLengthSec(65,66),-1.0,
         "584ui length invalid");
        eq(I18n.abLoopSpanText(15),"15 שנ׳","584ui span 15");
        eq(I18n.abLoopSpanText(1.24),"1.2 שנ׳",
         "584ui span short exact");
        eq(I18n.abLoopSpanText(2),"2 שנ׳","584ui span 2");
        eq(I18n.abLoopSpanText(9.96),"10 שנ׳",
         "584ui span rounds");
        eq(I18n.abLoopSpanText(0),"","584ui span zero");
        eq(I18n.abLoopLengthText(65,80),"15 שנ׳",
         "584ui length text");
        // אריח חי אחד: כבויה/A מחכה/B מחכה/קטע ואורכו,
        // וזוג לא־תקף נאמר כן ולא נראה פעיל
        eq(I18n.abLoopTileLabel(-1,-1),
         "לולאת A-B: כבויה","584ui tile off");
        eq(I18n.abLoopTileLabel(65,-1),
         "לולאת A-B: A 1:05 · מחכה ל-B",
         "584ui tile a waiting");
        eq(I18n.abLoopTileLabel(-1,80),
         "לולאת A-B: B 1:20 · מחכה ל-A",
         "584ui tile b waiting");
        eq(I18n.abLoopTileLabel(65,80),
         "לולאת A-B: 1:05 ← 1:20 · 15 שנ׳",
         "584ui tile on");
        eq(I18n.abLoopTileLabel(65,66),
         "לולאת A-B: A 1:05 · B 1:06 · כבויה",
         "584ui tile invalid honest");
        eq(I18n.abLoopTileDisplay(-1,-1),
         "◈ A-B: כבויה","584ui display off");
        eq(I18n.abLoopTileDisplay(65,-1),
         "◈ A 1:05 · מחכה ל-B","584ui display a");
        eq(I18n.abLoopTileDisplay(-1,80),
         "◈ B 1:20 · מחכה ל-A","584ui display b");
        eq(I18n.abLoopTileDisplay(65,80),
         "◈ 1:05 ← 1:20 · 15 שנ׳","584ui display on");
        // מצב כן בראש הדיאלוג, כולל סימון־חדש־לא־זמין
        eq(I18n.abLoopStateText(-1,-1,true),
         "לולאת A-B כבויה"
         + " · סמן A בתחילת הקטע ו־B בסופו,"
         + " והוא יחזור בלולאה","584ui state off");
        eq(I18n.abLoopStateText(-1,-1,false),
         "לולאת A-B כבויה"
         + " · סמן A בתחילת הקטע ו־B בסופו,"
         + " והוא יחזור בלולאה"
         + " · לולאת A-B זמינה בנגן הרגיל"
         + " או בקובץ מקומי","584ui state off kosher");
        eq(I18n.abLoopStateText(65,-1,true),
         "סומן A ב־1:05 · מחכה ל-B"
         + " · סמן B אחרי A ביותר משנייה אחת",
         "584ui state a");
        eq(I18n.abLoopStateText(-1,80,true),
         "סומן B ב־1:20 · מחכה ל-A"
         + " · סמן A לפני B ביותר משנייה אחת",
         "584ui state b");
        eq(I18n.abLoopStateText(65,80,true),
         "לולאת A-B פעילה · A 1:05 · B 1:20"
         + " · קטע של 15 שנ׳"
         + " · בהגעה ל-B חוזרים ל-A","584ui state on");
        eq(I18n.abLoopStateText(65,66,true),
         "A ו-B מסומנים אבל הלולאה לא פעילה"
         + " · B צריך להיות אחרי A ביותר משנייה אחת",
         "584ui state invalid");
        // יעד חי: מיקום עכשיו, שורה וזמן תחילתה אם יש
        eq(I18n.abLoopNowText(80,11,78),
         "עכשיו 1:20 · שורה 12 · תחילת השורה 1:18",
         "584ui now line");
        eq(I18n.abLoopNowText(80,-1,-1),
         "עכשיו 1:20 · עוד אין שורה נוכחית",
         "584ui now no line");
        // סיבה לפני הקשה: סימון חדש בכשר בלי קובץ
        // מקומי, B לא אחרי A בהפרש הנדרש, אין A,
        // כבר נקי; קפיצה וניקוי עובדים גם בכשר
        String kosher584="לולאת A-B זמינה בנגן הרגיל"
         + " או בקובץ מקומי";
        eq(I18n.abLoopMarkAUnavailable(false,65,-1),
         kosher584,"584ui mark a kosher");
        eq(I18n.abLoopMarkBUnavailable(false,80,65),
         kosher584,"584ui mark b kosher");
        eq(I18n.abLoopMarkAUnavailable(true,65,-1),"",
         "584ui mark a ok");
        eq(I18n.abLoopMarkAUnavailable(true,65,80),"",
         "584ui remark a ok");
        eq(I18n.abLoopMarkAUnavailable(true,79,80),
         "A צריך להיות לפני B ביותר משנייה אחת"
         + " (B ב־1:20)","584ui mark a too close");
        eq(I18n.abLoopMarkAUnavailable(true,78.99,80),"",
         "584ui mark a just fits");
        eq(I18n.abLoopMarkBUnavailable(true,80,-1),
         "סמן קודם את A","584ui mark b no a");
        eq(I18n.abLoopMarkBUnavailable(true,66,65),
         "B צריך להיות אחרי A ביותר משנייה אחת"
         + " (A ב־1:05)","584ui mark b exactly 1s");
        eq(I18n.abLoopMarkBUnavailable(true,66.01,65),"",
         "584ui mark b just fits");
        eq(I18n.abLoopMarkBUnavailable(true,80,65),"",
         "584ui remark b ok");
        eq(I18n.abLoopJumpAUnavailable(-1),
         "אין A לקפוץ אליו","584ui jump no a");
        eq(I18n.abLoopJumpAUnavailable(65),"",
         "584ui jump ok kosher too");
        eq(I18n.abLoopClearAUnavailable(-1),
         "אין A לנקות","584ui clear a none");
        eq(I18n.abLoopClearAUnavailable(65),"",
         "584ui clear a ok kosher too");
        eq(I18n.abLoopClearBUnavailable(-1),
         "אין B לנקות","584ui clear b none");
        eq(I18n.abLoopClearBUnavailable(80),"",
         "584ui clear b ok");
        eq(I18n.abLoopClearABUnavailable(-1,-1),
         "כבר נקי — אין A או B","584ui clear ab clean");
        eq(I18n.abLoopClearABUnavailable(65,-1),"",
         "584ui clear ab a only");
        eq(I18n.abLoopClearABUnavailable(-1,80),"",
         "584ui clear ab b only");
        // יעד כן לכל כפתור: לאן הסימון ילך, איזה קטע
        // ייווצר ואורכו, ומה יישאר אחרי ניקוי חלקי
        eq(I18n.abLoopMarkATarget(65,-1,-1),
         "A יסומן ב־1:05 · אחר כך סמן B",
         "584ui target mark a");
        eq(I18n.abLoopMarkATarget(65,60,80),
         "A יסומן מחדש ב־1:05"
         + " · קטע של 15 שנ׳ עד B ב־1:20",
         "584ui target remark a segment");
        eq(I18n.abLoopMarkATarget(79,-1,80),
         "A יסומן ב־1:19","584ui target mark a close");
        eq(I18n.abLoopMarkBTarget(80,65,-1),
         "B יסומן ב־1:20"
         + " · קטע של 15 שנ׳ מ-A ב־1:05"
         + " · בהגעה ל-B חוזרים ל-A",
         "584ui target mark b segment");
        eq(I18n.abLoopMarkBTarget(80,-1,70),
         "B יסומן מחדש ב־1:20 · אחר כך סמן A",
         "584ui target remark b");
        eq(I18n.abLoopJumpATarget(65,80),
         "קפיצה ל-A ב־1:05 · הלולאה נשארת פעילה",
         "584ui target jump on");
        eq(I18n.abLoopJumpATarget(65,-1),
         "קפיצה ל-A ב־1:05","584ui target jump waiting");
        eq(I18n.abLoopJumpATarget(-1,80),"",
         "584ui target jump none");
        eq(I18n.abLoopClearATarget(65,80),
         "מחיקת A ב־1:05 · B יישאר ב־1:20",
         "584ui target clear a keeps b");
        eq(I18n.abLoopClearATarget(65,-1),
         "מחיקת A ב־1:05 · הלולאה תהיה כבויה",
         "584ui target clear a off");
        eq(I18n.abLoopClearBTarget(65,80),
         "מחיקת B ב־1:20 · A יישאר ב־1:05",
         "584ui target clear b keeps a");
        eq(I18n.abLoopClearBTarget(-1,80),
         "מחיקת B ב־1:20 · הלולאה תהיה כבויה",
         "584ui target clear b off");
        eq(I18n.abLoopClearABTarget(65,80),
         "מחיקת A ו-B · הלולאה תהיה כבויה",
         "584ui target clear ab");
        eq(I18n.abLoopClearABTarget(65,-1),
         I18n.abLoopClearATarget(65,-1),
         "584ui target clear ab a only");
        eq(I18n.abLoopClearABTarget(-1,-1),"",
         "584ui target clear ab clean");
        // תרגומי EN/AR מלאים, חלק־חלק כמו במסך
        String[] tr584={"◈ לולאת A-B","סמן A כאן",
         "סמן B כאן","קפוץ ל-A","נקה A","נקה B",
         "נקה A-B","לולאת A-B כבויה",
         "לולאת A-B פעילה","בהגעה ל-B חוזרים ל-A",
         "סמן B אחרי A ביותר משנייה אחת",
         "סמן A לפני B ביותר משנייה אחת",
         "A ו-B מסומנים אבל הלולאה לא פעילה",
         "B צריך להיות אחרי A ביותר משנייה אחת",
         "אחר כך סמן B","אחר כך סמן A",
         "הלולאה נשארת פעילה","הלולאה תהיה כבויה",
         "אין A לקפוץ אליו","אין A לנקות",
         "אין B לנקות","כבר נקי — אין A או B",
         "מחיקת A ו-B","סמן קודם את A",
         "לולאת A-B זמינה בנגן הרגיל או בקובץ מקומי",
         "סמן A בתחילת הקטע ו־B בסופו,"
         + " והוא יחזור בלולאה",
         "לא זמין כרגע","סגור"};
        for(String s584:tr584){
         ok(!I18n.tr(s584,"en").equals(s584)
          &&noHebrew(I18n.tr(s584,"en")),
          "584ui en "+s584);
         ok(!I18n.tr(s584,"ar").equals(s584)
          &&noHebrew(I18n.tr(s584,"ar")),
          "584ui ar "+s584);
        }
        // וגם מחרוזות מורכבות שלמות כמו שהן מוצגות
        String[] composed584={
         I18n.abLoopTileLabel(-1,-1),
         I18n.abLoopTileLabel(65,-1),
         I18n.abLoopTileLabel(-1,80),
         I18n.abLoopTileLabel(65,80),
         I18n.abLoopTileLabel(65,66),
         I18n.abLoopTileDisplay(-1,-1),
         I18n.abLoopTileDisplay(65,-1),
         I18n.abLoopTileDisplay(-1,80),
         I18n.abLoopTileDisplay(65,80),
         I18n.abLoopStateText(-1,-1,true),
         I18n.abLoopStateText(-1,-1,false),
         I18n.abLoopStateText(65,-1,true),
         I18n.abLoopStateText(-1,80,false),
         I18n.abLoopStateText(65,80,true),
         I18n.abLoopStateText(65,66,true),
         I18n.abLoopNowText(80,11,78),
         I18n.abLoopNowText(80,-1,-1),
         I18n.abLoopMarkAUnavailable(true,79,80),
         I18n.abLoopMarkBUnavailable(true,66,65),
         I18n.abLoopMarkATarget(65,-1,-1),
         I18n.abLoopMarkATarget(65,60,80),
         I18n.abLoopMarkBTarget(80,65,-1),
         I18n.abLoopMarkBTarget(80,-1,70),
         I18n.abLoopJumpATarget(65,80),
         I18n.abLoopClearATarget(65,80),
         I18n.abLoopClearBTarget(65,80),
         I18n.abLoopClearABTarget(65,80)};
        for(String t584:composed584){
         ok(noHebrew(I18n.tr(t584,"en")),
          "584ui composed en "+t584);
         ok(noHebrew(I18n.tr(t584,"ar")),
          "584ui composed ar "+t584);
        }
        // אריח בקבוצת חזרה וסנכרון, התפריט נשאר
        // מתחת לדיאלוג בכל מצב
        double[][] states584={{-1,-1},{65,-1},{-1,80},
         {65,80},{65,66}};
        for(double[] st584:states584){
         eq(Logic.playerMenuGroup(
          I18n.abLoopTileLabel(st584[0],st584[1])),0,
          "584ui tile group "+st584[0]+"/"+st584[1]);
         ok(Logic.playerMenuStaysOpen(
          I18n.abLoopTileLabel(st584[0],st584[1])),
          "584ui menu stays "+st584[0]+"/"+st584[1]);
        }
        // המסך באמת מחובר: אריח חי אחד, דיאלוג דק
        // 48dp, בלי הסיבוב העיוור ובלי מחיקה שקטה
        try{
            String main584=new String(
             java.nio.file.Files.readAllBytes(
              java.nio.file.Paths.get(
               "src/com/shirarabic/app/MainActivity.java")),
              java.nio.charset.StandardCharsets.UTF_8);
            String[] uses584={
             "private void showAbLoopDialog()",
             "private String abLoopMenuLabel()",
             "private boolean abLoopCanMark()",
             "labels.add(abLoopMenuLabel());",
             "actions.add(() -> showAbLoopDialog());",
             "I18n.abLoopTileDisplay(abStart, abEnd)",
             "I18n.abLoopStateText(",
             "I18n.abLoopNowText(pos, cur,",
             "I18n.abLoopMarkAUnavailable(canMark, pos,",
             "I18n.abLoopMarkBUnavailable(canMark, pos,",
             "I18n.abLoopClearABUnavailable(abStart,",
             "addActionRow(box, btns[0], btns[1]);",
             "addActionRow(box, btns[2], btns[3]);",
             "addActionRow(box, btns[4], btns[5]);",
             "seekToSec(abStart);",
             "uiHandler.postDelayed(tick, 500);",
             "uiHandler.removeCallbacks(tick);",
             "abDlg.setOnDismissListener(d -> {"};
            for(String u584:uses584)
                ok(main584.contains(u584),"584ui use "+u584);
            ok(!main584.contains(
             "labels.add(Logic.validAb(abStart, abEnd)"),
             "584ui blind tile gone");
            ok(!main584.contains(
             ": \"סמן A כאן\");"),
             "584ui blind cycle gone");
            ok(!main584.contains(
             "toast(\"B צריך להיות אחרי A\""),
             "584ui blind b toast gone");
            int from584=main584.indexOf(
             "private void showAbLoopDialog()");
            int to584=main584.indexOf(
             "private String sleepMenuLabel()",from584);
            String body584=from584>=0&&to584>from584
             ?main584.substring(from584,to584):"";
            ok(!body584.isEmpty()
             &&body584.contains("dp(48)")
             &&body584.contains("setContentDescription")
             &&body584.contains(
                 "ACCESSIBILITY_LIVE_REGION_POLITE")
             &&body584.contains("effectiveFontPercent()")
             &&body584.contains("unavailableTextAlpha()")
             &&body584.contains("addActionRow")
             &&body584.contains("hideTranslitPractice")
             &&body584.contains("refreshPlayerStatePill()")
             &&body584.contains("refreshPlayerMenuInPlace()")
             &&body584.contains("בלי מחיקה שקטה")
             &&body584.contains("נקה רק A; B נשאר")
             &&!body584.contains("ImageView")
             &&!body584.contains("videoUnlocked")
             &&!body584.contains("guestBlocked")
             &&!body584.contains("רומנטי"),
             "584ui dialog 48dp clean no images guest ok");
        }catch(Exception e584){
            ok(false,"584ui read main "+e584);
        }
        return TestMain.passed-before584;
    }
}
