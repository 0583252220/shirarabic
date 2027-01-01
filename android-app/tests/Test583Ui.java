package com.shirarabic.app;
import java.util.*;
// UI לולאת שורה וחזרות: שני אריחים — „פעיל“ בלי
// איזו שורה וכמה נשאר, ו„חזרות שורה: N“ שסובב
// בעיוורון ללא־הגבלה/2/3/5/10 וערך חריג (1/4/6–9)
// התאפס בשקט לללא־הגבלה, בלי לדעת אם N הוא חזרות
// נוספות או סך הכול (בקוד: סך הכול). עכשיו אריח
// חי אחד ודיאלוג דק לבחירה ישירה.
final class Test583Ui {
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
        int before583=TestMain.passed;
        // טווח כן כמו Store: 0–10, ו־0 = ללא הגבלה
        eq(I18n.lineRepeatSane(0),0,"583ui sane 0");
        eq(I18n.lineRepeatSane(10),10,"583ui sane max");
        eq(I18n.lineRepeatSane(-3),0,"583ui sane floor");
        eq(I18n.lineRepeatSane(99),10,"583ui sane cap");
        // אפשרויות ישנות נשמרות, בסדר עולה; ערך חריג
        // מהגיבוי אינו אפשרות אבל כן ולא נדרס
        eq(Logic.LINE_REPEAT_LIMITS.length,5,
         "583ui choices n");
        for(int i=1;i<Logic.LINE_REPEAT_LIMITS.length;i++)
            ok(Logic.LINE_REPEAT_LIMITS[i]
             >Logic.LINE_REPEAT_LIMITS[i-1],
             "583ui ascending "+i);
        for(int v:Logic.LINE_REPEAT_LIMITS)
            ok(I18n.lineRepeatIsChoice(v),"583ui choice "+v);
        ok(!I18n.lineRepeatIsChoice(1),"583ui custom 1");
        ok(!I18n.lineRepeatIsChoice(4),"583ui custom 4");
        ok(!I18n.lineRepeatIsChoice(9),"583ui custom 9");
        // המספר הוא סך הכול, כפי שהקוד באמת עושה:
        // 2 = חזרה אחת, 1 = בלי חזרה, 0 = בלי סוף
        eq(I18n.lineRepeatValueText(0),"ללא הגבלה",
         "583ui value unlimited");
        eq(I18n.lineRepeatValueText(1),
         "פעם אחת בסך הכול","583ui value once");
        eq(I18n.lineRepeatValueText(3),
         "3 פעמים בסך הכול","583ui value 3");
        eq(I18n.lineRepeatOptionLabel(5),
         "5 פעמים בסך הכול","583ui option 5");
        eq(I18n.lineRepeatOptionExplain(0),
         "ללא הגבלה — עד שתכבה את הלולאה",
         "583ui explain unlimited");
        eq(I18n.lineRepeatOptionExplain(1),
         "פעם אחת בסך הכול — בלי חזרה",
         "583ui explain once");
        eq(I18n.lineRepeatOptionExplain(2),
         "2 פעמים בסך הכול — חזרה אחת",
         "583ui explain 2");
        eq(I18n.lineRepeatOptionExplain(5),
         "5 פעמים בסך הכול — 4 חזרות",
         "583ui explain 5");
        ok(Logic.shouldLoopAgain(0,2)
         &&!Logic.shouldLoopAgain(1,2),
         "583ui code total 2");
        ok(!Logic.shouldLoopAgain(0,1),
         "583ui code once no repeat");
        ok(Logic.shouldLoopAgain(99,0),
         "583ui code unlimited");
        // נותר מהמקום הזה, עקבי עם shouldLoopAgain
        eq(I18n.lineRepeatRemaining(0,99),-1,
         "583ui left unlimited");
        eq(I18n.lineRepeatRemaining(3,0),2,
         "583ui left start");
        eq(I18n.lineRepeatRemaining(3,1),1,
         "583ui left mid");
        eq(I18n.lineRepeatRemaining(3,2),0,
         "583ui left last");
        eq(I18n.lineRepeatRemaining(3,9),0,
         "583ui left over");
        eq(I18n.lineRepeatRemaining(1,0),0,
         "583ui left once");
        eq(I18n.lineRepeatRemainingText(0,0),
         "ללא הגבלה","583ui left text unlimited");
        eq(I18n.lineRepeatRemainingText(3,2),
         "זו הפעם האחרונה","583ui left text last");
        eq(I18n.lineRepeatRemainingText(3,1),
         "נשארה חזרה אחת","583ui left text one");
        eq(I18n.lineRepeatRemainingText(5,1),
         "נשארו 3 חזרות","583ui left text many");
        // נבחר־בדיוק וסיבה לפני הקשה; חריג נבחר כמות
        // שהוא ולא נדרס
        ok(I18n.lineRepeatSelected(4,4),
         "583ui custom selected");
        ok(!I18n.lineRepeatSelected(3,4),
         "583ui other not selected");
        eq(I18n.lineRepeatUnavailable(4,4),
         "כבר נבחר","583ui already reason");
        eq(I18n.lineRepeatUnavailable(3,4),"",
         "583ui other ok");
        // אריח חי אחד: כבויה עם המספר, פעילה עם
        // השורה והנותר
        eq(I18n.lineLoopTileLabel(-1,0,0),
         "לולאת שורה: כבויה · ללא הגבלה",
         "583ui tile off unlimited");
        eq(I18n.lineLoopTileLabel(-1,3,0),
         "לולאת שורה: כבויה · 3 פעמים",
         "583ui tile off 3");
        eq(I18n.lineLoopTileLabel(-1,1,0),
         "לולאת שורה: כבויה · פעם אחת",
         "583ui tile off once");
        eq(I18n.lineLoopTileLabel(11,3,0),
         "לולאת שורה: שורה 12 · נשארו 2 חזרות",
         "583ui tile on");
        eq(I18n.lineLoopTileLabel(11,3,1),
         "לולאת שורה: שורה 12 · נשארה חזרה אחת",
         "583ui tile on one");
        eq(I18n.lineLoopTileLabel(11,3,2),
         "לולאת שורה: שורה 12 · פעם אחרונה",
         "583ui tile on last");
        eq(I18n.lineLoopTileLabel(11,0,7),
         "לולאת שורה: שורה 12 · ללא הגבלה",
         "583ui tile on unlimited");
        eq(I18n.lineLoopTileDisplay(-1,3,0),
         "↺ לולאה כבויה · 3×","583ui display off");
        eq(I18n.lineLoopTileDisplay(-1,0,0),
         "↺ לולאה כבויה · ∞",
         "583ui display off unlimited");
        eq(I18n.lineLoopTileDisplay(11,3,0),
         "↺ לולאה שורה 12 · עוד 2",
         "583ui display on");
        eq(I18n.lineLoopTileDisplay(11,3,2),
         "↺ לולאה שורה 12 · אחרונה",
         "583ui display last");
        // מצב כן בראש הדיאלוג
        eq(I18n.lineLoopStateText(-1,11,3,0),
         "לולאה כבויה · השורה הנוכחית 12"
         + " · חזרות: 3 פעמים בסך הכול",
         "583ui state off");
        eq(I18n.lineLoopStateText(-1,-1,0,0),
         "לולאה כבויה · עוד אין שורה נוכחית"
         + " · חזרות: ללא הגבלה",
         "583ui state no line");
        eq(I18n.lineLoopStateText(11,11,3,1),
         "לולאה פעילה על שורה 12 · נשארה חזרה אחת"
         + " · 3 פעמים בסך הכול",
         "583ui state on");
        eq(I18n.lineLoopStateText(11,20,0,7),
         "לולאה פעילה על שורה 12"
         + " · ללא הגבלה — עד שתכבה",
         "583ui state on unlimited");
        // יעד וסיבה לפני הקשה: כיבוי תמיד, הפעלה
        // צריכה שורה נוכחית
        eq(I18n.lineLoopToggleLabel(-1,11),
         "הפעל לולאה על שורה 12","583ui toggle on");
        eq(I18n.lineLoopToggleLabel(11,20),
         "כבה את הלולאה (שורה 12)","583ui toggle off");
        eq(I18n.lineLoopToggleLabel(-1,-1),
         "הפעל לולאה על השורה הנוכחית",
         "583ui toggle no line");
        eq(I18n.lineLoopToggleUnavailable(-1,-1),
         "עוד אין שורה נוכחית ללולאה",
         "583ui toggle reason");
        eq(I18n.lineLoopToggleUnavailable(-1,11),"",
         "583ui toggle ok");
        eq(I18n.lineLoopToggleUnavailable(11,-1),"",
         "583ui toggle off always");
        // תרגומי EN/AR מלאים, חלק־חלק כמו במסך
        String[] tr583={"↺ לולאת שורה וחזרות",
         "כמה פעמים השורה תישמע בסך הכול",
         "ללא הגבלה","פעם אחת","פעם אחת בסך הכול",
         "3 פעמים בסך הכול","פעם אחרונה",
         "זו הפעם האחרונה","נשארה חזרה אחת",
         "נשארו 2 חזרות","לולאה כבויה",
         "השורה הנוכחית 12","עוד אין שורה נוכחית",
         "חזרות: 3 פעמים בסך הכול",
         "לולאה פעילה על שורה 12",
         "ללא הגבלה — עד שתכבה",
         "ללא הגבלה — עד שתכבה את הלולאה",
         "פעם אחת בסך הכול — בלי חזרה",
         "2 פעמים בסך הכול — חזרה אחת",
         "5 פעמים בסך הכול — 4 חזרות",
         "הפעל לולאה על שורה 12",
         "הפעל לולאה על השורה הנוכחית",
         "כבה את הלולאה (שורה 12)",
         "השורה בלולאה","השורה הנוכחית",
         "עוד אין שורה נוכחית ללולאה",
         "כבר נבחר","לא נבחר","לא זמין כרגע"};
        for(String s583:tr583){
         ok(!I18n.tr(s583,"en").equals(s583)
          &&noHebrew(I18n.tr(s583,"en")),
          "583ui en "+s583);
         ok(!I18n.tr(s583,"ar").equals(s583)
          &&noHebrew(I18n.tr(s583,"ar")),
          "583ui ar "+s583);
        }
        String[] tiles583={
         I18n.lineLoopTileLabel(-1,0,0),
         I18n.lineLoopTileLabel(-1,3,0),
         I18n.lineLoopTileLabel(11,3,0),
         I18n.lineLoopTileLabel(11,0,7),
         I18n.lineLoopTileDisplay(-1,3,0),
         I18n.lineLoopTileDisplay(11,3,0),
         I18n.lineLoopStateText(-1,11,3,0),
         I18n.lineLoopStateText(-1,-1,0,0),
         I18n.lineLoopStateText(11,11,3,1),
         I18n.lineLoopStateText(11,20,0,7)};
        for(String t583:tiles583){
         ok(noHebrew(I18n.tr(t583,"en")),
          "583ui tile en "+t583);
         ok(noHebrew(I18n.tr(t583,"ar")),
          "583ui tile ar "+t583);
        }
        // אריח בקבוצת חזרה וסנכרון, התפריט נשאר
        // מתחת לדיאלוג, גם כשהלולאה פעילה
        eq(Logic.playerMenuGroup(
         I18n.lineLoopTileLabel(-1,3,0)),0,
         "583ui tile group");
        eq(Logic.playerMenuGroup(
         I18n.lineLoopTileLabel(11,3,0)),0,
         "583ui tile group on");
        ok(Logic.playerMenuStaysOpen(
         I18n.lineLoopTileLabel(-1,3,0)),
         "583ui menu stays");
        ok(Logic.playerMenuStaysOpen(
         I18n.lineLoopTileLabel(11,0,7)),
         "583ui menu stays on");
        // המסך באמת מחובר: אריח חי אחד, דיאלוג דק
        // 48dp, בלי שני האריחים העיוורים
        try{
            String main583=new String(
             java.nio.file.Files.readAllBytes(
              java.nio.file.Paths.get(
               "src/com/shirarabic/app/MainActivity.java")),
              java.nio.charset.StandardCharsets.UTF_8);
            String[] uses583={
             "private void showLineLoopDialog()",
             "private String lineLoopMenuLabel()",
             "labels.add(lineLoopMenuLabel());",
             "actions.add(() -> showLineLoopDialog());",
             "I18n.lineLoopTileDisplay(loopLine,",
             "I18n.lineLoopStateText(",
             "I18n.lineLoopToggleUnavailable(",
             "I18n.lineRepeatIsChoice(",
             "I18n.lineRepeatUnavailable(",
             "I18n.lineRepeatOptionExplain(v)",
             "store.setLineRepeatLimit(v);",
             "addActionRow(box, btns[at], btns[at + 1],",
             "setSelectedState(toggleBtn, loopLine >= 0);",
             "setSelectedState(btns[i], selected);",
             "loopDlg.setOnDismissListener(d ->"};
            for(String u583:uses583)
                ok(main583.contains(u583),"583ui use "+u583);
            ok(!main583.contains("Logic.nextLineRepeatLimit("),
             "583ui blind cycle gone");
            ok(!main583.contains("Logic.lineRepeatLabel("),
             "583ui blind tile gone");
            ok(!main583.contains(
             "labels.add(loopLine >= 0 ? \"↺ לולאת שורה: פעיל\""),
             "583ui blind loop tile gone");
            int from583=main583.indexOf(
             "private void showLineLoopDialog()");
            int to583=main583.indexOf(
             "private String sleepMenuLabel()",from583);
            String body583=from583>=0&&to583>from583
             ?main583.substring(from583,to583):"";
            ok(!body583.isEmpty()
             &&body583.contains("dp(48)")
             &&body583.contains("setContentDescription")
             &&body583.contains("effectiveFontPercent()")
             &&body583.contains("unavailableTextAlpha()")
             &&body583.contains("addActionRow")
             &&body583.contains("hideTranslitPractice")
             &&body583.contains("refreshLoopMark()")
             &&body583.contains("refreshPlayerMenuInPlace()")
             &&body583.contains("בלי איפוס ספירה שקט")
             &&!body583.contains("ImageView")
             &&!body583.contains("videoUnlocked")
             &&!body583.contains("guestBlocked")
             &&!body583.contains("רומנטי"),
             "583ui dialog 48dp clean no images guest ok");
        }catch(Exception e583){
            ok(false,"583ui read main "+e583);
        }
        return TestMain.passed-before583;
    }
}
