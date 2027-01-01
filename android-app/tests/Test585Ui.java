package com.shirarabic.app;
import java.util.*;
// UI חזרה וערבוב: ↻ סובב בעיוורון כבוי→שיר→תור
// ו־⇄ התהפך בלי הסבר, בלי אריח בתפריט ובלי לדעת
// לפני הקשה מה יקרה בסוף השיר. עכשיו אריח חי אחד
// ודיאלוג דק עם בחירה ישירה ויעד כן לפני כל הקשה.
final class Test585Ui {
    static void eq(Object g,Object w,String n){TestMain.eq(g,w,n);}
    static void ok(boolean c,String n){TestMain.ok(c,n);}
    static boolean noHebrew(String s){
        for(int i=0;i<s.length();i++){
            char c=s.charAt(i);
            if(c>='\u05D0'&&c<='\u05EA')return false;
        }
        return true;
    }
    // קיצור ליעד סוף־שיר בהקשר רגיל: נגינה
    // אוטומטית פועלת, מעבר לבד זמין, בלי מקומי/
    // עצור־אחרי/שינה
    static String end(int mode,boolean shuffle,
            int idx,int size){
        return I18n.repeatShuffleEndText(mode,shuffle,
         idx,size,true,true,false,false,0);
    }

    static int run(){
        int before585=TestMain.passed;
        // טווח כן כמו Store: 0 כבויה, 1 שיר, 2 תור
        eq(I18n.repeatModeSane(0),0,"585ui sane 0");
        eq(I18n.repeatModeSane(1),1,"585ui sane 1");
        eq(I18n.repeatModeSane(2),2,"585ui sane 2");
        eq(I18n.repeatModeSane(-1),0,"585ui sane low");
        eq(I18n.repeatModeSane(9),2,"585ui sane high");
        eq(I18n.repeatValueText(0),"כבויה",
         "585ui value off");
        eq(I18n.repeatValueText(1),"על השיר",
         "585ui value song");
        eq(I18n.repeatValueText(2),"על התור",
         "585ui value queue");
        // אריח חי אחד: שני המצבים לפני ההקשה
        eq(I18n.repeatShuffleTileLabel(0,false),
         "חזרה וערבוב: כבויה · ערבוב כבוי",
         "585ui tile both off");
        eq(I18n.repeatShuffleTileLabel(1,true),
         "חזרה וערבוב: על השיר · ערבוב פעיל",
         "585ui tile song shuffle");
        eq(I18n.repeatShuffleTileLabel(2,false),
         "חזרה וערבוב: על התור · ערבוב כבוי",
         "585ui tile queue");
        eq(I18n.repeatShuffleTileDisplay(0,false),
         "↻ כבויה · ⇄ כבוי","585ui display off");
        eq(I18n.repeatShuffleTileDisplay(1,true),
         "↻ על השיר · ⇄ פעיל","585ui display song");
        eq(I18n.repeatShuffleTileDisplay(2,true),
         "↻ על התור · ⇄ פעיל","585ui display queue");
        // מקום כן בתור, בלי מספר מנוחש
        eq(I18n.repeatShuffleQueueText(-1,0),"אין תור",
         "585ui queue none");
        eq(I18n.repeatShuffleQueueText(0,1),
         "שיר יחיד בתור","585ui queue single");
        eq(I18n.repeatShuffleQueueText(2,10),
         "3 מתוך 10 בתור","585ui queue pos");
        eq(I18n.repeatShuffleQueueText(-1,10),
         "תור של 10 שירים","585ui queue size only");
        eq(I18n.repeatShuffleQueueText(10,10),
         "תור של 10 שירים","585ui queue stale idx");
        // מה באמת יקרה בסוף השיר, לפי סדר הקוד
        eq(end(0,false,2,10),
         "בסוף השיר יעבור לשיר הבא בתור",
         "585ui end next");
        eq(end(0,false,9,10),
         "זה השיר האחרון בתור"
         + " — בסופו הניגון ייעצר","585ui end last");
        eq(end(0,false,0,1),
         "שיר יחיד בתור — בסופו הניגון ייעצר",
         "585ui end single off");
        eq(end(0,false,-1,0),
         "אין תור — בסוף השיר הניגון ייעצר",
         "585ui end no queue");
        eq(end(0,false,-1,10),
         "בסוף השיר יעבור לשיר הראשון בתור",
         "585ui end not in queue");
        eq(end(1,false,9,10),
         "בסוף השיר הוא יתחיל מחדש",
         "585ui end repeat song");
        eq(end(1,true,0,1),
         "בסוף השיר הוא יתחיל מחדש",
         "585ui end repeat song single");
        eq(end(2,false,9,10),
         "בסוף השיר התור יתחיל מחדש מהשיר הראשון",
         "585ui end repeat queue last");
        eq(end(2,false,2,10),
         "בסוף השיר יעבור לשיר הבא בתור",
         "585ui end repeat queue middle");
        eq(end(2,false,0,1),
         "בסוף השיר הוא יתחיל מחדש (שיר יחיד בתור)",
         "585ui end repeat queue single");
        eq(end(0,true,9,10),
         "בסוף השיר ייבחר שיר אחר באקראי מהתור",
         "585ui end shuffle last");
        eq(end(2,true,9,10),
         "בסוף השיר ייבחר שיר אחר באקראי מהתור"
         + " · כל עוד ערבוב פעיל התור לא מגיע לסוף",
         "585ui end repeat queue shuffle");
        eq(end(0,true,0,1),
         "שיר יחיד בתור — בסופו הניגון ייעצר",
         "585ui end shuffle single no effect");
        // עצור־אחרי/שינה עוצרים, חזרה על השיר גוברת
        eq(I18n.repeatShuffleEndText(0,false,2,10,
         true,true,false,true,0),
         "בסוף השיר הניגון ייעצר (עצור־אחרי־השיר)",
         "585ui end stop after");
        eq(I18n.repeatShuffleEndText(2,false,9,10,
         true,true,false,true,0),
         "בסוף השיר הניגון ייעצר (עצור־אחרי־השיר)",
         "585ui end stop beats queue");
        eq(I18n.repeatShuffleEndText(1,false,2,10,
         true,true,false,true,0),
         "בסוף השיר הוא יתחיל מחדש"
         + " · חזרה על השיר גוברת על עצור־אחרי־השיר"
         + " ושינה בסוף שיר/תור",
         "585ui end song beats stop");
        eq(I18n.repeatShuffleEndText(0,false,2,10,
         true,true,false,false,1),
         "בסוף השיר הניגון ייעצר (שינה בסוף השיר)",
         "585ui end sleep song");
        eq(I18n.repeatShuffleEndText(0,false,9,10,
         true,true,false,false,2),
         "בסוף השיר הניגון ייעצר (שינה בסוף התור)",
         "585ui end sleep queue last");
        eq(I18n.repeatShuffleEndText(0,false,2,10,
         true,true,false,false,2),
         "בסוף השיר יעבור לשיר הבא בתור",
         "585ui end sleep queue middle");
        eq(I18n.repeatShuffleEndText(1,false,2,10,
         true,true,false,false,2),
         "בסוף השיר הוא יתחיל מחדש"
         + " · חזרה על השיר גוברת על עצור־אחרי־השיר"
         + " ושינה בסוף שיר/תור",
         "585ui end song beats sleep");
        // קובץ מקומי הבא קודם לתור ולנגינה אוטומטית
        eq(I18n.repeatShuffleEndText(2,true,9,10,
         true,true,true,false,0),
         "בסוף הקובץ יעבור לקובץ המקומי הבא",
         "585ui end local next");
        eq(I18n.repeatShuffleEndText(0,false,2,10,
         false,true,true,false,0),
         "בסוף הקובץ יעבור לקובץ המקומי הבא",
         "585ui end local next autoplay off");
        eq(I18n.repeatShuffleEndText(1,false,2,10,
         true,true,true,false,0),
         "בסוף השיר הוא יתחיל מחדש",
         "585ui end repeat song local");
        // נגינה אוטומטית כבויה: אין מעבר לבד,
        // חזרה על השיר עדיין מתחילה מחדש
        eq(I18n.repeatShuffleEndText(0,false,2,10,
         false,true,false,false,0),
         "נגינה אוטומטית כבויה"
         + " — בסוף השיר לא יעבור לבד",
         "585ui end autoplay off");
        eq(I18n.repeatShuffleEndText(2,true,9,10,
         false,true,false,false,0),
         "נגינה אוטומטית כבויה"
         + " — בסוף השיר לא יעבור לבד",
         "585ui end autoplay off shuffle");
        eq(I18n.repeatShuffleEndText(1,false,2,10,
         false,true,false,false,0),
         "בסוף השיר הוא יתחיל מחדש",
         "585ui end autoplay off repeat song");
        // כשר בלי קובץ מקומי: אין מעבר לבד כלל,
        // גם לא חזרה על השיר, ונאמר כן לפני הקשה
        String kosher585="בסוף השיר הניגון ייעצר כאן"
         + " · מעבר לבד זמין בנגן הרגיל"
         + " או בקובץ מקומי";
        eq(I18n.repeatShuffleEndText(1,false,2,10,
         true,false,false,false,0),kosher585,
         "585ui end kosher repeat song");
        eq(I18n.repeatShuffleEndText(2,true,9,10,
         true,false,false,false,0),kosher585,
         "585ui end kosher shuffle queue");
        // מצב כן בראש הדיאלוג
        eq(I18n.repeatShuffleStateText(1,true,2,10,
         true,true,false,false,0),
         "חזרה: על השיר · ערבוב: פעיל"
         + " · 3 מתוך 10 בתור"
         + " · בסוף השיר הוא יתחיל מחדש",
         "585ui state song shuffle");
        eq(I18n.repeatShuffleStateText(0,false,-1,0,
         true,false,false,false,0),
         "חזרה: כבויה · ערבוב: כבוי · אין תור"
         + " · " + kosher585,"585ui state kosher empty");
        // אפשרויות עם הסבר על השורה, נבחר־כבר עם סיבה
        eq(I18n.repeatOptionLabel(0),
         "חזרה כבויה — בלי לחזור על שיר או תור",
         "585ui option repeat off");
        eq(I18n.repeatOptionLabel(1),
         "חזרה על השיר — אותו שיר שוב ושוב",
         "585ui option repeat song");
        eq(I18n.repeatOptionLabel(2),
         "חזרה על התור — מההתחלה בסוף התור",
         "585ui option repeat queue");
        eq(I18n.shuffleOptionLabel(false),
         "ערבוב כבוי — לפי סדר התור",
         "585ui option shuffle off");
        eq(I18n.shuffleOptionLabel(true),
         "ערבוב פעיל — שיר אחר באקראי מהתור",
         "585ui option shuffle on");
        ok(I18n.repeatOptionSelected(1,1)
         &&!I18n.repeatOptionSelected(2,1),
         "585ui repeat selected");
        eq(I18n.repeatOptionUnavailable(1,1),"כבר נבחר",
         "585ui repeat already");
        eq(I18n.repeatOptionUnavailable(2,1),"",
         "585ui repeat free");
        ok(I18n.shuffleOptionSelected(true,true)
         &&!I18n.shuffleOptionSelected(false,true),
         "585ui shuffle selected");
        eq(I18n.shuffleOptionUnavailable(true,true),
         "כבר נבחר","585ui shuffle already");
        eq(I18n.shuffleOptionUnavailable(false,true),"",
         "585ui shuffle free");
        // יעד כן לכל אפשרות עם ההגדרה השנייה הנוכחית
        eq(I18n.repeatOptionTarget(1,false,2,10,
         true,true,false,false,0),
         "בסוף השיר הוא יתחיל מחדש"
         + " · הבא ידני עדיין מתקדם",
         "585ui target repeat song manual");
        eq(I18n.repeatOptionTarget(2,true,9,10,
         true,true,false,false,0),
         end(2,true,9,10),"585ui target queue shuffle");
        eq(I18n.repeatOptionTarget(0,false,9,10,
         true,true,false,true,0),
         "בסוף השיר הניגון ייעצר (עצור־אחרי־השיר)",
         "585ui target off stop after");
        eq(I18n.shuffleOptionTarget(true,2,9,10,
         true,true,false,false,0),
         end(2,true,9,10),"585ui target shuffle queue");
        eq(I18n.shuffleOptionTarget(false,0,9,10,
         true,true,false,false,0),
         end(0,false,9,10),"585ui target shuffle off");
        eq(I18n.shuffleOptionTarget(true,0,0,1,
         true,true,false,false,0),
         end(0,true,0,1)
         + " · ערבוב לא משנה שיר יחיד",
         "585ui target shuffle single");
        eq(I18n.shuffleOptionTarget(true,0,-1,0,
         true,true,false,false,0),
         end(0,true,-1,0)
         + " · אין תור לערבב כרגע",
         "585ui target shuffle empty");
        // תרגומי EN/AR מלאים, חלק־חלק כמו במסך
        String[] tr585={"↻ חזרה וערבוב",
         "חזרה על שיר או תור","ערבוב התור",
         "הקשה פותחת בחירה ישירה",
         "חזרה כבויה — בלי לחזור על שיר או תור",
         "חזרה על השיר — אותו שיר שוב ושוב",
         "חזרה על התור — מההתחלה בסוף התור",
         "ערבוב כבוי — לפי סדר התור",
         "ערבוב פעיל — שיר אחר באקראי מהתור",
         "חזרה: על השיר","חזרה: על התור",
         "חזרה: כבויה","ערבוב: פעיל","ערבוב: כבוי",
         "אין תור","שיר יחיד בתור",
         "בסוף השיר הניגון ייעצר כאן",
         "מעבר לבד זמין בנגן הרגיל או בקובץ מקומי",
         "בסוף השיר הוא יתחיל מחדש",
         "הבא ידני עדיין מתקדם",
         "אין תור לערבב כרגע",
         "ערבוב לא משנה שיר יחיד",
         "כבר נבחר","לא זמין כרגע","סגור"};
        for(String s585:tr585){
         ok(!I18n.tr(s585,"en").equals(s585)
          &&noHebrew(I18n.tr(s585,"en")),
          "585ui en "+s585);
         ok(!I18n.tr(s585,"ar").equals(s585)
          &&noHebrew(I18n.tr(s585,"ar")),
          "585ui ar "+s585);
        }
        // וגם מחרוזות מורכבות שלמות כמו שהן מוצגות
        String[] composed585={
         I18n.repeatShuffleTileLabel(0,false),
         I18n.repeatShuffleTileLabel(1,true),
         I18n.repeatShuffleTileLabel(2,false),
         I18n.repeatShuffleTileLabel(2,true),
         I18n.repeatShuffleTileDisplay(0,false),
         I18n.repeatShuffleTileDisplay(1,true),
         I18n.repeatShuffleTileDisplay(2,true),
         I18n.repeatShuffleQueueText(2,10),
         I18n.repeatShuffleQueueText(-1,10),
         I18n.repeatShuffleStateText(1,true,2,10,
          true,true,false,false,0),
         I18n.repeatShuffleStateText(0,false,-1,0,
          true,false,false,false,0),
         I18n.repeatShuffleStateText(2,true,9,10,
          true,true,false,false,0),
         end(0,false,2,10),end(0,false,9,10),
         end(0,false,0,1),end(0,false,-1,0),
         end(0,false,-1,10),end(1,false,9,10),
         end(2,false,9,10),end(2,false,0,1),
         end(0,true,9,10),end(2,true,9,10),
         I18n.repeatShuffleEndText(0,false,2,10,
          true,true,false,true,0),
         I18n.repeatShuffleEndText(1,false,2,10,
          true,true,false,true,0),
         I18n.repeatShuffleEndText(0,false,2,10,
          true,true,false,false,1),
         I18n.repeatShuffleEndText(0,false,9,10,
          true,true,false,false,2),
         I18n.repeatShuffleEndText(2,true,9,10,
          true,true,true,false,0),
         I18n.repeatShuffleEndText(0,false,2,10,
          false,true,false,false,0),
         I18n.repeatOptionTarget(1,false,2,10,
          true,true,false,false,0),
         I18n.shuffleOptionTarget(true,0,0,1,
          true,true,false,false,0),
         I18n.shuffleOptionTarget(true,0,-1,0,
          true,true,false,false,0)};
        for(String t585:composed585){
         // כמו במסך: חלק־חלק על " · " וגם שלם
         StringBuilder en585=new StringBuilder();
         StringBuilder ar585=new StringBuilder();
         for(String part585:t585.split(" · ")){
          if(en585.length()>0)en585.append(" · ");
          if(ar585.length()>0)ar585.append(" · ");
          en585.append(I18n.tr(part585,"en"));
          ar585.append(I18n.tr(part585,"ar"));
         }
         ok(noHebrew(en585.toString()),
          "585ui composed en "+t585);
         ok(noHebrew(ar585.toString()),
          "585ui composed ar "+t585);
         ok(noHebrew(I18n.tr(t585,"en")),
          "585ui whole en "+t585);
         ok(noHebrew(I18n.tr(t585,"ar")),
          "585ui whole ar "+t585);
        }
        // אריח בקבוצת חזרה וסנכרון בכל מצב
        int[][] states585={{0,0},{1,1},{2,0},{2,1}};
        for(int[] st585:states585){
         eq(Logic.playerMenuGroup(
          I18n.repeatShuffleTileLabel(st585[0],
           st585[1]==1)),0,
          "585ui tile group "+st585[0]+"/"+st585[1]);
        }
        // המסך באמת מחובר: אריח חי אחד, דיאלוג דק
        // 48dp, אייקונים פותחים אותו, בלי סיבוב עיוור
        try{
            String main585=new String(
             java.nio.file.Files.readAllBytes(
              java.nio.file.Paths.get(
               "src/com/shirarabic/app/MainActivity.java")),
              java.nio.charset.StandardCharsets.UTF_8);
            String[] uses585={
             "private void showRepeatShuffleDialog()",
             "private String repeatShuffleMenuLabel()",
             "private void refreshRepeatShuffleIcons()",
             "labels.add(repeatShuffleMenuLabel());",
             "actions.add(() -> showRepeatShuffleDialog());",
             "v -> showRepeatShuffleDialog()",
             "I18n.repeatShuffleTileDisplay(",
             "I18n.repeatShuffleStateText(",
             "I18n.repeatOptionTarget(",
             "I18n.shuffleOptionTarget(",
             "addActionRow(box, repeatBtns[0], repeatBtns[1],",
             "addActionRow(box, shuffleBtns[0], shuffleBtns[1]);",
             "store.setRepeatMode(mode);",
             "store.setShuffle(on);",
             "refreshTransportEnds();",
             "refreshRepeatShuffleIcons();",
             "uiHandler.postDelayed(tick, 500);",
             "uiHandler.removeCallbacks(tick);",
             "rsDlg.setOnDismissListener(d -> {",
             "label.contains(\"חזרה וערבוב:\")"};
            for(String u585:uses585)
                ok(main585.contains(u585),"585ui use "+u585);
            ok(!main585.contains(
             "store.setRepeatMode((store.repeatMode() + 1) % 3)"),
             "585ui blind repeat cycle gone");
            ok(!main585.contains(
             "store.setShuffle(!store.shuffle())"),
             "585ui blind shuffle toggle gone");
            int from585=main585.indexOf(
             "private void showRepeatShuffleDialog()");
            int to585=main585.indexOf(
             "private String speedMenuLabel()",from585);
            String body585=from585>=0&&to585>from585
             ?main585.substring(from585,to585):"";
            ok(!body585.isEmpty()
             &&body585.contains("dp(48)")
             &&body585.contains("setContentDescription")
             &&body585.contains(
                 "ACCESSIBILITY_LIVE_REGION_POLITE")
             &&body585.contains("effectiveFontPercent()")
             &&body585.contains("unavailableTextAlpha()")
             &&body585.contains("setSelectedState")
             &&body585.contains("addActionRow")
             &&body585.contains("refreshPlayerMenuInPlace()")
             &&body585.contains("localNext")
             &&body585.contains("canAuto")
             &&!body585.contains("ImageView")
             &&!body585.contains("guestBlocked")
             &&!body585.contains("רומנטי"),
             "585ui dialog 48dp clean no images guest ok");
        }catch(Exception e585){
            ok(false,"585ui read main "+e585);
        }
        return TestMain.passed-before585;
    }
}
