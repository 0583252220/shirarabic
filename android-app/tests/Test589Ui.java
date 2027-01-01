package com.shirarabic.app;
import java.util.*;
// UI עצור אחרי השיר: קודם אריח אחד בתפריט הנגן
// התהפך בעיוורון („עצור אחרי השיר הנוכחי“ בלי
// כבוי ובלי זמן נותר, הקשה מדליקה/מכבה בלי
// בחירה ישירה ובלי ✓) וגלולת ⏹ בלבד פתחה תפריט
// שלם, בלי הסבר לפני הקשה — לא נאמר שחזרה על
// השיר גוברת והבחירה נשארת פעילה, ששינה בסוף
// שיר/תור היא מנגנון שני לאותה עצירה ונשארת
// פעילה גם אחריה, שלולאה מעכבת את הסוף, שמעבר
// ידני לא מבטל, שלא נשמר בסגירת האפליקציה,
// ובכשר בלי קובץ מקומי הבחירה לא נצרכה בסוף
// בכלל ונשארה פעילה לשיר מאוחר. עכשיו אריח חי
// אחד ודיאלוג דק עם בחירה ישירה ויעד כן לפני
// כל הקשה. כשר ורגיל אותו דיאלוג נקי.
final class Test589Ui {
    static void eq(Object g,Object w,String n){TestMain.eq(g,w,n);}
    static void ok(boolean c,String n){TestMain.ok(c,n);}
    static boolean noHebrew(String s){
        for(int i=0;i<s.length();i++){
            char c=s.charAt(i);
            if(c>='\u05D0'&&c<='\u05EA')return false;
        }
        return true;
    }
    // יעד פעיל רגיל: עצירה + מעבר ידני + לא נשמר
    static final String MANUAL589=" · מעבר ידני לשיר אחר"
     +" לא מבטל את הבחירה — היא תעצור בסוף השיר"
     +" שיתנגן אז · לא נשמר בסגירת האפליקציה";

    static int run(){
        int before589=TestMain.passed;
        // ערכים קצרים כנים לשני המצבים ושעון נותר
        eq(I18n.stopAfterValueText(true),"פעיל",
         "589ui value on");
        eq(I18n.stopAfterValueText(false),"כבוי",
         "589ui value off");
        eq(I18n.stopAfterClockText(0),"0:00",
         "589ui clock zero");
        eq(I18n.stopAfterClockText(65),"1:05",
         "589ui clock 65");
        eq(I18n.stopAfterClockText(3725),"62:05",
         "589ui clock long");
        eq(I18n.stopAfterClockText(-5),"0:00",
         "589ui clock negative clamped");
        // אריח חי אחד: מצב וזמן נותר לפני ההקשה,
        // כבוי אומר כבוי, משך לא ידוע נאמר כן
        eq(I18n.stopAfterTileLabel(true,180),
         "⏹ עצור אחרי השיר: פעיל · נשארו 3:00",
         "589ui tile on remaining");
        eq(I18n.stopAfterTileLabel(true,-1),
         "⏹ עצור אחרי השיר: פעיל · משך השיר לא ידוע",
         "589ui tile on unknown");
        eq(I18n.stopAfterTileLabel(false,180),
         "⏹ עצור אחרי השיר: כבוי",
         "589ui tile off says off");
        eq(I18n.stopAfterTileLabel(false,-1),
         "⏹ עצור אחרי השיר: כבוי",
         "589ui tile off unknown");
        eq(I18n.stopAfterTileDisplay(true,180),
         "⏹ עצור אחרי ✓ · 3:00",
         "589ui display on remaining");
        eq(I18n.stopAfterTileDisplay(true,-1),
         "⏹ עצור אחרי ✓","589ui display on unknown");
        eq(I18n.stopAfterTileDisplay(false,180),
         "⏹ עצור אחרי כבוי","589ui display off");
        // מצב כן בראש הדיאלוג: זמן/לא־ידוע/לולאה/
        // חזרה גוברת/חזרה בלי מעבר לבד/שינה/השהיה/
        // סוף לא מזוהה — בלי הבטחה מדומה
        eq(I18n.stopAfterStateText(true,180,0,0,
          true,false,true),
         "עצור אחרי השיר: פעיל · נשארו 3:00",
         "589ui state on");
        eq(I18n.stopAfterStateText(false,180,0,0,
          true,false,true),
         "עצור אחרי השיר: כבוי · נשארו 3:00",
         "589ui state off");
        eq(I18n.stopAfterStateText(true,-1,0,0,
          true,false,true),
         "עצור אחרי השיר: פעיל · משך השיר לא ידוע",
         "589ui state unknown canauto");
        eq(I18n.stopAfterStateText(true,-1,0,0,
          false,false,true),
         "עצור אחרי השיר: פעיל · משך השיר לא ידוע"
         +" · הסוף לא מזוהה כאן בלי משך ידוע"
         +" — הבחירה תישאר פעילה",
         "589ui state unknown noauto on");
        eq(I18n.stopAfterStateText(false,-1,0,0,
          false,false,true),
         "עצור אחרי השיר: כבוי · משך השיר לא ידוע",
         "589ui state unknown noauto off");
        eq(I18n.stopAfterStateText(true,180,0,0,
          true,true,true),
         "עצור אחרי השיר: פעיל · נשארו 3:00"
         +" · לולאה פעילה — הסוף מתעכב כל עוד"
         +" היא פעילה","589ui state loop");
        eq(I18n.stopAfterStateText(true,180,1,0,
          true,false,true),
         "עצור אחרי השיר: פעיל · נשארו 3:00"
         +" · חזרה על השיר פעילה וגוברת כאן",
         "589ui state repeat wins");
        eq(I18n.stopAfterStateText(true,180,1,0,
          false,false,true),
         "עצור אחרי השיר: פעיל · נשארו 3:00"
         +" · במצב הזה השיר לא מתחיל מחדש לבד"
         +" בסופו","589ui state repeat noauto");
        eq(I18n.stopAfterStateText(true,180,0,1,
          true,false,true),
         "עצור אחרי השיר: פעיל · נשארו 3:00"
         +" · גם שינה בסוף השיר פעילה",
         "589ui state sleep song");
        eq(I18n.stopAfterStateText(false,180,0,2,
          true,false,true),
         "עצור אחרי השיר: כבוי · נשארו 3:00"
         +" · שינה בסוף התור פעילה",
         "589ui state sleep queue");
        eq(I18n.stopAfterStateText(true,180,0,0,
          true,false,false),
         "עצור אחרי השיר: פעיל · נשארו 3:00"
         +" · מושהה כרגע","589ui state paused");
        eq(I18n.stopAfterStateText(true,0,2,2,
          true,true,false),
         "עצור אחרי השיר: פעיל · נשארו 0:00"
         +" · לולאה פעילה — הסוף מתעכב כל עוד"
         +" היא פעילה · שינה בסוף התור פעילה"
         +" · מושהה כרגע","589ui state combined");
        // אפשרויות עם הסבר כן על השורה עצמה
        eq(I18n.stopAfterOptionLabel(true),
         "פעיל — עוצר בסוף השיר הזה",
         "589ui option on");
        eq(I18n.stopAfterOptionLabel(false),
         "כבוי — בלי עצירה מיוחדת בסוף השיר",
         "589ui option off");
        ok(I18n.stopAfterOptionSelected(true,true)
         &&!I18n.stopAfterOptionSelected(false,true),
         "589ui selected");
        eq(I18n.stopAfterOptionUnavailable(true,true),
         "כבר נבחר","589ui already on");
        eq(I18n.stopAfterOptionUnavailable(false,true),
         "","589ui free off");
        eq(I18n.stopAfterOptionUnavailable(false,false),
         "כבר נבחר","589ui already off");
        eq(I18n.stopAfterOptionUnavailable(true,false),
         "","589ui free on");
        // יעד פעיל כן לפני הקשה בכל צירוף מרכזי:
        // רגיל/לא־ידוע/חזרה גוברת/לולאה/שינה כפולה/
        // מיותר בלי מעבר לבד, בלי הבא, אוטומטית כבויה
        eq(I18n.stopAfterOptionTarget(true,180,0,0,
          false,true,true,false,1,false),
         "הניגון ייעצר בסוף השיר הזה · נשארו 3:00"
         +MANUAL589,"589ui target on normal");
        eq(I18n.stopAfterOptionTarget(true,-1,0,0,
          false,true,true,false,1,false),
         "הניגון ייעצר בסוף השיר הזה"+MANUAL589,
         "589ui target on unknown canauto");
        eq(I18n.stopAfterOptionTarget(true,-1,0,0,
          false,true,false,false,1,false),
         "משך השיר לא ידוע והסוף לא מזוהה כאן"
         +" — הבחירה תישאר פעילה ולא תתבטל לבד"
         +MANUAL589,"589ui target on unknown noauto");
        eq(I18n.stopAfterOptionTarget(true,180,1,0,
          false,true,true,false,1,false),
         "חזרה על השיר גוברת — השיר יתחיל מחדש"
         +" בסופו והבחירה תישאר פעילה"+MANUAL589,
         "589ui target on repeat wins");
        eq(I18n.stopAfterOptionTarget(true,180,1,0,
          false,true,false,false,1,false),
         "הניגון ייעצר בסוף השיר הזה · נשארו 3:00"
         +" · במצב הזה אין מעבר לבד לשיר הבא"
         +" — הניגון היה נעצר בסוף גם בלי זה"
         +" · אם תעבור לנגן הרגיל או לקובץ מקומי"
         +" לפני הסוף, הבחירה תעצור שם"+MANUAL589,
         "589ui target on repeat noauto");
        eq(I18n.stopAfterOptionTarget(true,180,0,0,
          false,true,true,false,1,true),
         "הלולאה פעילה — העצירה תהיה בסוף השיר"
         +" אחרי שהלולאה תסתיים"
         +" · הניגון ייעצר בסוף השיר הזה"
         +" · נשארו 3:00"+MANUAL589,
         "589ui target on loop");
        eq(I18n.stopAfterOptionTarget(true,180,0,1,
          true,true,true,false,1,false),
         "הניגון ייעצר בסוף השיר הזה · נשארו 3:00"
         +" · גם שינה בסוף השיר פעילה — היא תישאר"
         +" פעילה גם אחרי העצירה הזו"+MANUAL589,
         "589ui target on sleep song dup");
        eq(I18n.stopAfterOptionTarget(true,180,0,2,
          true,true,true,false,0,false),
         "הניגון ייעצר בסוף השיר הזה · נשארו 3:00"
         +" · גם שינה בסוף התור פעילה כאן — היא"
         +" תישאר פעילה גם אחרי העצירה הזו"
         +MANUAL589,"589ui target on sleep queue dup");
        eq(I18n.stopAfterOptionTarget(true,180,0,2,
          false,true,true,false,1,false),
         "הניגון ייעצר בסוף השיר הזה · נשארו 3:00"
         +MANUAL589,"589ui target on sleep queue later");
        eq(I18n.stopAfterOptionTarget(true,180,0,0,
          false,true,false,false,1,false),
         "הניגון ייעצר בסוף השיר הזה · נשארו 3:00"
         +" · במצב הזה אין מעבר לבד לשיר הבא"
         +" — הניגון היה נעצר בסוף גם בלי זה"
         +" · אם תעבור לנגן הרגיל או לקובץ מקומי"
         +" לפני הסוף, הבחירה תעצור שם"+MANUAL589,
         "589ui target on noauto redundant");
        eq(I18n.stopAfterOptionTarget(true,180,0,0,
          false,true,true,false,0,false),
         "הניגון ייעצר בסוף השיר הזה · נשארו 3:00"
         +" · אין שיר הבא בתור — הניגון היה נעצר"
         +" בסוף גם בלי זה"+MANUAL589,
         "589ui target on no next redundant");
        eq(I18n.stopAfterOptionTarget(true,180,0,0,
          false,false,true,false,1,false),
         "הניגון ייעצר בסוף השיר הזה · נשארו 3:00"
         +" · נגינה אוטומטית כבויה — הניגון היה"
         +" נעצר בסוף גם בלי זה"+MANUAL589,
         "589ui target on autoplay off redundant");
        eq(I18n.stopAfterOptionTarget(true,180,0,0,
          false,false,true,true,0,false),
         "הניגון ייעצר בסוף השיר הזה · נשארו 3:00"
         +MANUAL589,"589ui target on local next real");
        // יעד כבוי כן: שינה עדיין עוצרת, חזרה מתחילה
        // מחדש, מקומי הבא, אוטומטית כבויה, ערבוב,
        // חזרת תור, שיר יחיד, הבא, סוף תור, לולאה
        eq(I18n.stopAfterOptionTarget(false,180,0,1,
          true,true,true,false,1,false),
         "הניגון עדיין ייעצר בסוף השיר בגלל שינה"
         +" בסוף השיר","589ui target off sleep song");
        eq(I18n.stopAfterOptionTarget(false,180,0,2,
          true,true,true,false,0,false),
         "הניגון עדיין ייעצר בסוף התור בגלל שינה"
         +" בסוף התור","589ui target off sleep queue");
        eq(I18n.stopAfterOptionTarget(false,180,1,1,
          false,true,true,false,1,false),
         "השיר יתחיל מחדש בסופו בגלל חזרה על השיר",
         "589ui target off repeat wins sleep");
        eq(I18n.stopAfterOptionTarget(false,-1,0,0,
          false,true,false,false,1,false),
         "משך השיר לא ידוע והסוף לא מזוהה כאן",
         "589ui target off unknown noauto");
        eq(I18n.stopAfterOptionTarget(false,180,0,0,
          false,true,false,false,1,false),
         "במצב הזה הניגון ייעצר בסוף השיר ולא"
         +" יעבור לבד לשיר הבא",
         "589ui target off noauto");
        eq(I18n.stopAfterOptionTarget(false,180,0,0,
          false,false,true,true,0,false),
         "בסוף הקובץ יעבור לקובץ המקומי הבא",
         "589ui target off local next autoplay off");
        eq(I18n.stopAfterOptionTarget(false,180,0,0,
          false,false,true,false,1,false),
         "נגינה אוטומטית כבויה — הניגון ייעצר"
         +" בסוף השיר ולא יעבור לבד לשיר הבא",
         "589ui target off autoplay off");
        eq(I18n.stopAfterOptionTarget(false,180,0,0,
          false,true,true,false,2,false),
         "בסוף השיר ייבחר שיר אחר באקראי מהתור",
         "589ui target off shuffle");
        eq(I18n.stopAfterOptionTarget(false,180,2,0,
          false,true,true,false,3,false),
         "בסוף השיר התור יתחיל מחדש מהשיר הראשון",
         "589ui target off repeat queue");
        eq(I18n.stopAfterOptionTarget(false,180,2,0,
          false,true,true,false,4,false),
         "בסוף השיר הוא יתחיל מחדש (שיר יחיד בתור)",
         "589ui target off single repeat");
        eq(I18n.stopAfterOptionTarget(false,180,0,0,
          false,true,true,false,1,false),
         "בסוף השיר יעבור לשיר הבא בתור",
         "589ui target off next");
        eq(I18n.stopAfterOptionTarget(false,180,0,0,
          false,true,true,false,0,false),
         "אין שיר הבא בתור — הניגון ייעצר בסוף השיר",
         "589ui target off no next");
        eq(I18n.stopAfterOptionTarget(false,180,0,0,
          false,true,true,false,1,true),
         "לולאה פעילה — הסוף מתעכב כל עוד היא"
         +" פעילה · בסוף השיר יעבור לשיר הבא בתור",
         "589ui target off loop");
        // בלי אזכור תמונות/וידאו ובלי רומנטי בשום
        // מחרוזת של הדיאלוג — כשר ורגיל אותו נקי
        String[] clean589={
         I18n.stopAfterTileLabel(true,180),
         I18n.stopAfterTileLabel(true,-1),
         I18n.stopAfterTileLabel(false,180),
         I18n.stopAfterTileDisplay(true,180),
         I18n.stopAfterStateText(true,-1,1,1,
          false,true,false),
         I18n.stopAfterStateText(false,180,0,2,
          true,false,true),
         I18n.stopAfterOptionLabel(true),
         I18n.stopAfterOptionLabel(false),
         I18n.stopAfterOptionTarget(true,180,0,1,
          true,true,false,false,1,true),
         I18n.stopAfterOptionTarget(false,180,0,0,
          false,true,false,false,1,false)};
        for(String s589:clean589){
         ok(!s589.contains("תמונ")
          &&!s589.contains("וידאו")
          &&!s589.contains("רומנטי"),
          "589ui clean "+s589);
        }
        // תרגומי EN/AR מלאים, חלק־חלק כמו במסך
        String[] tr589={"⏹ עצור אחרי השיר",
         "מה יקרה בסוף השיר",
         "פעיל — עוצר בסוף השיר הזה",
         "כבוי — בלי עצירה מיוחדת בסוף השיר",
         "הקשה פותחת בחירה ישירה",
         "כבר נבחר","לא זמין כרגע","סגור"};
        for(String s589:tr589){
         ok(!I18n.tr(s589,"en").equals(s589)
          &&noHebrew(I18n.tr(s589,"en")),
          "589ui en "+s589);
         ok(!I18n.tr(s589,"ar").equals(s589)
          &&noHebrew(I18n.tr(s589,"ar")),
          "589ui ar "+s589);
        }
        // וגם מחרוזות מורכבות שלמות כמו שהן מוצגות
        String[] composed589={
         I18n.stopAfterTileLabel(true,180),
         I18n.stopAfterTileLabel(true,-1),
         I18n.stopAfterTileLabel(false,180),
         I18n.stopAfterTileDisplay(true,180),
         I18n.stopAfterTileDisplay(true,-1),
         I18n.stopAfterTileDisplay(false,180),
         I18n.stopAfterStateText(true,180,0,0,
          true,false,true),
         I18n.stopAfterStateText(false,-1,1,2,
          false,true,false),
         I18n.stopAfterStateText(true,-1,0,1,
          false,false,false),
         I18n.stopAfterOptionTarget(true,180,0,0,
          false,true,true,false,1,false),
         I18n.stopAfterOptionTarget(true,-1,0,0,
          false,true,false,false,1,false),
         I18n.stopAfterOptionTarget(true,180,1,0,
          false,true,true,false,1,true),
         I18n.stopAfterOptionTarget(true,180,0,1,
          true,true,false,false,1,false),
         I18n.stopAfterOptionTarget(true,180,0,2,
          true,true,true,false,0,false),
         I18n.stopAfterOptionTarget(true,180,0,0,
          false,false,true,false,1,false),
         I18n.stopAfterOptionTarget(false,180,0,1,
          true,true,true,false,1,true),
         I18n.stopAfterOptionTarget(false,180,1,0,
          false,true,true,false,1,false),
         I18n.stopAfterOptionTarget(false,-1,0,0,
          false,true,false,false,1,false),
         I18n.stopAfterOptionTarget(false,180,0,0,
          false,true,false,false,1,false),
         I18n.stopAfterOptionTarget(false,180,0,0,
          false,false,true,true,0,false),
         I18n.stopAfterOptionTarget(false,180,0,0,
          false,false,true,false,1,false),
         I18n.stopAfterOptionTarget(false,180,0,0,
          false,true,true,false,2,false),
         I18n.stopAfterOptionTarget(false,180,2,0,
          false,true,true,false,3,false),
         I18n.stopAfterOptionTarget(false,180,2,0,
          false,true,true,false,4,false),
         I18n.stopAfterOptionTarget(false,180,0,0,
          false,true,true,false,1,false),
         I18n.stopAfterOptionTarget(false,180,0,0,
          false,true,true,false,0,false)};
        for(String t589:composed589){
         // כמו במסך: חלק־חלק על " · " וגם שלם
         StringBuilder en589=new StringBuilder();
         StringBuilder ar589=new StringBuilder();
         for(String part589:t589.split(" · ")){
          if(en589.length()>0)en589.append(" · ");
          if(ar589.length()>0)ar589.append(" · ");
          en589.append(I18n.tr(part589,"en"));
          ar589.append(I18n.tr(part589,"ar"));
         }
         ok(noHebrew(en589.toString()),
          "589ui composed en "+t589);
         ok(noHebrew(ar589.toString()),
          "589ui composed ar "+t589);
         ok(noHebrew(I18n.tr(t589,"en")),
          "589ui whole en "+t589);
         ok(noHebrew(I18n.tr(t589,"ar")),
          "589ui whole ar "+t589);
        }
        // אריח בקבוצת חזרה וסנכרון כמו קודם, התפריט
        // נשאר פתוח מתחת לדיאלוג, לא אריח ישיר בראש
        // התפריט — בלי שינוי ב־Logic
        boolean[] states589={true,false};
        for(boolean on589:states589){
         String label589=I18n.stopAfterTileLabel(
          on589,180);
         eq(Logic.playerMenuGroup(label589),0,
          "589ui group repeat sync "+on589);
         ok(Logic.playerMenuStaysOpen(label589),
          "589ui menu stays open "+on589);
         for(String key589:
             Logic.PLAYER_MENU_DIRECT_KEYS){
          ok(!label589.contains(key589),
           "589ui tile not direct "+key589);
         }
        }
        // המסך באמת מחובר: אריח חי אחד, דיאלוג דק
        // 48dp, גלולת ⏹ בלבד פותחת אותו, ובכשר
        // הסוף נוצר/נצרך באמת במקום להישאר פעיל
        try{
            String main589=new String(
             java.nio.file.Files.readAllBytes(
              java.nio.file.Paths.get(
               "src/com/shirarabic/app/MainActivity.java")),
              java.nio.charset.StandardCharsets.UTF_8);
            String[] uses589={
             "private void showStopAfterDialog()",
             "private String stopAfterMenuLabel()",
             "private long stopAfterRemainingSec()",
             "private int stopAfterNextKind()",
             "labels.add(stopAfterMenuLabel());",
             "actions.add(() -> showStopAfterDialog());",
             "else if (onlyStop) showStopAfterDialog();",
             "I18n.stopAfterTileDisplay(",
             "I18n.stopAfterStateText(",
             ".stopAfterOptionTarget(option,",
             "addActionRow(box, btns[0], btns[1]);",
             "stopAfterCurrent = option;",
             "uiHandler.postDelayed(tick, 500);",
             "uiHandler.removeCallbacks(tick);",
             "stopDlg.setOnDismissListener(d -> {",
             "label.contains(\"עצור אחרי השיר:\")"};
            for(String u589:uses589)
                ok(main589.contains(u589),"589ui use "+u589);
            ok(!main589.contains(
             "stopAfterCurrent = !stopAfterCurrent"),
             "589ui blind flip gone");
            ok(!main589.contains(
             "⏹ עצור אחרי השיר הנוכחי"),
             "589ui blind tile label gone");
            int from589=main589.indexOf(
             "private void showStopAfterDialog()");
            int to589=main589.indexOf(
             "תווית אריח חיה: המהירות",from589);
            String body589=from589>=0&&to589>from589
             ?main589.substring(from589,to589):"";
            ok(!body589.isEmpty()
             &&body589.contains(
                 "if (currentSong == null) return;")
             &&body589.contains("dp(48)")
             &&body589.contains("setContentDescription")
             &&body589.contains(
                 "ACCESSIBILITY_LIVE_REGION_POLITE")
             &&body589.contains("effectiveFontPercent()")
             &&body589.contains("unavailableTextAlpha()")
             &&body589.contains("setSelectedState")
             &&body589.contains("addActionRow")
             &&body589.contains(
                 "refreshPlayerStatePill()")
             &&body589.contains(
                 "refreshPlayerMenuInPlace()")
             &&body589.contains(
                 "Logic.sleepStopAtSongEnd(")
             &&!body589.contains("guestBlocked")
             &&!body589.contains("תמונ")
             &&!body589.contains("וידאו")
             &&!body589.contains("רומנטי"),
             "589ui dialog 48dp kosher=regular guest ok");
            // צריכת כשר: בנתיב tickerEndsSong הבחירה
            // מתבטלת עם טוסט כפי שביקשת, לא נשארת
            int tick589=main589.indexOf(
             "Logic.tickerEndsSong(videoUnlocked,");
            String tickBody589=tick589>=0
             ?main589.substring(tick589,
                 Math.min(main589.length(),
                     tick589+1600)):"";
            ok(tickBody589.contains(
                 "if (stopAfterCurrent) {")
             &&tickBody589.contains(
                 "stopAfterCurrent = false;")
             &&tickBody589.contains(
                 "נעצר אחרי השיר, כפי שביקשת"),
             "589ui kosher end consumes stop");
        }catch(Exception e589){
            ok(false,"589ui read main "+e589);
        }
        return TestMain.passed-before589;
    }
}
