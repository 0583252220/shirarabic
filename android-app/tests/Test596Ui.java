package com.shirarabic.app;
import java.util.*;
// UI תור: קודם בתפריט הנגן לא היה שום אריח
// תור — מקום, מה הבא, קפיצה, הסרה, ערבוב,
// ניקוי ושמירה כרשימה היו רק בספרייה, ושם
// הכלים אייקונים בלי יעד לפני הקשה. עכשיו
// אריח חי אחד ודיאלוג דק אחד עם מצב, תצוגת
// נוכחי/הבא ויעד כן לפני כל הקשה, ביטול
// בתוך הדיאלוג, ואורח כן. כשר ורגיל אותו
// נקי.
final class Test596Ui {
    static void eq(Object g,Object w,String n){TestMain.eq(g,w,n);}
    static void ok(boolean c,String n){TestMain.ok(c,n);}
    static boolean noHebrew(String s){
        for(int i=0;i<s.length();i++){
            char c=s.charAt(i);
            if(c>='\u05D0'&&c<='\u05EA')return false;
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

    static int run(){
        int before596=TestMain.passed;
        // ספירות יחיד/רבים/אפס
        eq(I18n.queueCountPart(0),"התור ריק",
         "596ui count zero");
        eq(I18n.queueCountPart(1),"שיר אחד בתור",
         "596ui count one");
        eq(I18n.queueCountPart(20),"20 שירים בתור",
         "596ui count many");
        eq(I18n.queueCountPart(-3),"התור ריק",
         "596ui count clamped");
        eq(I18n.queueRestPart(0),"אין המשך בתור",
         "596ui rest zero");
        eq(I18n.queueRestPart(1),"שיר אחד בהמשך",
         "596ui rest one");
        eq(I18n.queueRestPart(17),
         "17 שירים בהמשך","596ui rest many");
        eq(I18n.queuePlayedPart(0),
         "עוד לא התנגנו שירים בתור",
         "596ui played zero");
        eq(I18n.queuePlayedPart(1),
         "שיר אחד כבר התנגן","596ui played one");
        eq(I18n.queuePlayedPart(2),
         "2 שירים כבר התנגנו","596ui played many");
        // מקום אמיתי או כן
        eq(I18n.queuePlacePart(2,20),"3 מתוך 20",
         "596ui place");
        eq(I18n.queuePlacePart(0,1),
         "שיר יחיד בתור","596ui place single");
        eq(I18n.queuePlacePart(-1,20),
         "השיר הנוכחי לא בתור","596ui place not in");
        eq(I18n.queuePlacePart(25,20),
         "השיר הנוכחי לא בתור",
         "596ui place out of range");
        eq(I18n.queuePlacePart(0,0),"התור ריק",
         "596ui place empty");
        // מה הבא באמת
        eq(I18n.queueNextPart(2,20,3,false,0),
         "הבא בתור","596ui next plain");
        eq(I18n.queueNextPart(2,20,-2,true,0),
         "הבא באקראי בערבוב","596ui next shuffle");
        eq(I18n.queueNextPart(19,20,0,false,2),
         "הבא מראש התור","596ui next wrap");
        eq(I18n.queueNextPart(19,20,-1,false,0),
         "סוף התור","596ui next end");
        eq(I18n.queueNextPart(0,1,-1,false,0),
         "שיר יחיד בתור","596ui next single");
        eq(I18n.queueNextPart(-1,20,-1,false,0),
         "אין הבא מהשיר הזה","596ui next not in");
        eq(I18n.queueNextPart(0,0,-1,false,0),
         "אין שיר הבא בתור","596ui next empty");
        // אריח חי אחד: מקום, כמה, מה הבא
        eq(I18n.queueTileLabel(2,20,3,false,0,false),
         "☰ תור: 3 מתוך 20 · הבא בתור",
         "596ui tile plain");
        eq(I18n.queueTileLabel(2,20,-2,true,0,false),
         "☰ תור: 3 מתוך 20 · הבא באקראי בערבוב",
         "596ui tile shuffle");
        eq(I18n.queueTileLabel(19,20,0,false,2,false),
         "☰ תור: 20 מתוך 20 · הבא מראש התור",
         "596ui tile wrap");
        eq(I18n.queueTileLabel(19,20,-1,false,0,false),
         "☰ תור: 20 מתוך 20 · סוף התור",
         "596ui tile end");
        eq(I18n.queueTileLabel(0,1,-1,false,0,false),
         "☰ תור: שיר יחיד בתור","596ui tile single");
        eq(I18n.queueTileLabel(0,0,-1,false,0,false),
         "☰ תור: התור ריק","596ui tile empty");
        eq(I18n.queueTileLabel(-1,20,-1,false,0,false),
         "☰ תור: השיר הנוכחי לא בתור"
         +" · 20 שירים בתור","596ui tile not in");
        eq(I18n.queueTileLabel(2,20,3,false,0,true),
         "☰ תור: 3 מתוך 20"
         +" · באורח התור לא נשמר לפעם הבאה"
         +" · הבא בתור","596ui tile guest honest");
        eq(I18n.queueTileLabel(0,0,-1,false,0,true),
         "☰ תור: התור ריק"
         +" · באורח התור לא נשמר לפעם הבאה",
         "596ui tile empty guest");
        // ערך קצר לאריח עצמו
        eq(I18n.queueTileDisplay(2,20,3,false,0),
         "☰ תור: 3/20 · הבא 4/20",
         "596ui display plain");
        eq(I18n.queueTileDisplay(19,20,0,false,2),
         "☰ תור: 20/20 · הבא 1/20",
         "596ui display wrap");
        eq(I18n.queueTileDisplay(2,20,-2,true,0),
         "☰ תור: 3/20 · ערבוב",
         "596ui display shuffle");
        eq(I18n.queueTileDisplay(19,20,-1,false,0),
         "☰ תור: 20/20 · סוף","596ui display end");
        eq(I18n.queueTileDisplay(0,1,-1,false,0),
         "☰ תור: 1/1","596ui display single");
        eq(I18n.queueTileDisplay(0,0,-1,false,0),
         "☰ תור: ריק","596ui display empty");
        eq(I18n.queueTileDisplay(-1,20,-1,false,0),
         "☰ תור (20) · לא בתור",
         "596ui display not in");
        // מצב כן בראש הדיאלוג
        eq(I18n.queueStateText(2,20,3,false,0,false,
          17,2),
         "3 מתוך 20 · הבא בתור"
         +" · 17 שירים בהמשך"
         +" · 2 שירים כבר התנגנו",
         "596ui state plain");
        eq(I18n.queueStateText(19,20,-1,false,1,
          false,0,19),
         "20 מתוך 20 · סוף התור · אין המשך בתור"
         +" · 19 שירים כבר התנגנו"
         +" · חזרה על השיר פעילה",
         "596ui state end repeat one");
        eq(I18n.queueStateText(2,20,-2,true,2,true,
          17,2),
         "3 מתוך 20 · הבא באקראי בערבוב"
         +" · 17 שירים בהמשך"
         +" · 2 שירים כבר התנגנו"
         +" · חזרה על התור פעילה"
         +" · באורח שינויי התור עובדים עכשיו"
         +" ולא נשמרים לפעם הבאה"
         +" · קריאת התור וקפיצה עובדות גם באורח",
         "596ui state guest shuffle repeat");
        eq(I18n.queueStateText(0,0,-1,false,0,false,
          0,0),
         "התור ריק"
         +" · אפשר להוסיף שירים או לפתוח את התור"
         +" המלא בספרייה","596ui state empty");
        eq(I18n.queueStateText(-1,20,-1,false,0,
          false,17,2),
         "השיר הנוכחי לא בתור · 20 שירים בתור"
         +" · 17 שירים בהמשך"
         +" · 2 שירים כבר התנגנו",
         "596ui state not in");
        // כותרות תצוגה ומצב שורה
        eq(I18n.queuePreviewHead(2,20),
         "השיר הנוכחי בתור — 3 מתוך 20",
         "596ui preview head");
        eq(I18n.queuePreviewHead(-1,20),
         "השיר הנוכחי לא בתור — 20 שירים בתור",
         "596ui preview head not in");
        eq(I18n.queuePreviewHead(0,0),
         "התור עכשיו — ריק","596ui preview empty");
        eq(I18n.queueNextHead(2,20,3,false,0),
         "הבא בתור","596ui next head");
        eq(I18n.queueRowState(2,2,3,true),
         "מתנגן עכשיו ✓","596ui row playing");
        eq(I18n.queueRowState(2,2,3,false),
         "השיר הנוכחי","596ui row current paused");
        eq(I18n.queueRowState(3,2,3,true),
         "הבא בתור","596ui row next");
        eq(I18n.queueRowState(5,2,3,true),"",
         "596ui row plain");
        // כותרות דרכים
        int[] kinds596={I18n.QUEUE_LIST,
         I18n.QUEUE_SHUFFLE_REST,
         I18n.QUEUE_REVERSE_REST,I18n.QUEUE_SORT_REST,
         I18n.QUEUE_DEDUPE_REST,
         I18n.QUEUE_CLEAR_PLAYED,
         I18n.QUEUE_SMART_ALL,I18n.QUEUE_SAVE_LIST,
         I18n.QUEUE_CLEAR_ALL,I18n.QUEUE_LIBRARY};
        String[] heads596={
         "השירים בתור — הקשה קופצת לשיר",
         "ערבוב ההמשך — בלי לגעת בנוכחי",
         "היפוך ההמשך — בלי לגעת בנוכחי",
         "סדר ההמשך — קצרים קודם",
         "כפילויות בהמשך — ניקוי בלי לגעת בנוכחי",
         "שירים שכבר התנגנו — ניקוי בלי לגעת בנוכחי",
         "ערבוב חכם — כל התור לפי טעם",
         "שמירת התור — רשימה חדשה",
         "ניקוי התור — כל השירים",
         "התור המלא — חיפוש והזזה בספרייה"};
        String[] btns596={
         "☰ השירים בתור (20)",
         "⇄ ערבב את ההמשך (17)",
         "⇅ הפוך את ההמשך (17)",
         "↕ קצרים קודם בהמשך (17)",
         "✂ נקה כפילויות בהמשך (2)",
         "⌫ נקה שכבר התנגן (2)",
         "⇄ ערבוב חכם של כל התור (20)",
         "▤ שמור את התור כרשימה (18)",
         "נקה תור (20)",
         "☰ פתח תור מלא בספרייה"};
        for(int i=0;i<kinds596.length;i++){
         eq(I18n.queueOptionLabel(kinds596[i],20,17,
           2,2,false,false,18),heads596[i],
          "596ui head "+kinds596[i]);
         eq(I18n.queueButtonLabel(kinds596[i],20,17,
           2,2,false,false,18),btns596[i],
          "596ui button "+kinds596[i]);
         eq(I18n.queueOptionUnavailable(kinds596[i],
           20,17,2,2,false,false,18),"",
          "596ui available "+kinds596[i]);
        }
        eq(I18n.queueOptionLabel(I18n.QUEUE_LIST,0,0,
          0,0,false,false,0),
         "השירים בתור — עוד אין שירים",
         "596ui head list empty");
        // יעדים כנים לפני הקשה
        eq(I18n.queueOptionTarget(I18n.QUEUE_LIST,20,
          17,2,2,false,false,18),
         "הקשה על שיר קופצת אליו וסוגרת את"
         +" הדיאלוג והתפריט · ✕ מסיר מהתור,"
         +" השיר הנוכחי ממשיך להתנגן"
         +" · אפשר לבטל כאן","596ui target list");
        eq(I18n.queueOptionTarget(
          I18n.QUEUE_SHUFFLE_REST,20,17,2,2,false,
          false,18),
         "ההמשך יתערבב · השיר הנוכחי ומה שכבר"
         +" התנגן לא זזים · הדיאלוג נשאר פתוח"
         +" ואפשר לבטל כאן","596ui target shuffle");
        eq(I18n.queueOptionTarget(
          I18n.QUEUE_REVERSE_REST,20,17,2,2,false,
          false,18),
         "סדר ההמשך יתהפך · השיר הנוכחי ומה"
         +" שכבר התנגן לא זזים · הדיאלוג נשאר"
         +" פתוח ואפשר לבטל כאן",
         "596ui target reverse");
        eq(I18n.queueOptionTarget(I18n.QUEUE_SORT_REST,
          20,17,2,2,false,false,18),
         "ההמשך יסודר מהקצר לארוך · משך לא ידוע"
         +" בסוף · השיר הנוכחי לא זז"
         +" · אפשר לבטל כאן","596ui target sort");
        eq(I18n.queueOptionTarget(
          I18n.QUEUE_DEDUPE_REST,20,17,2,2,false,
          false,18),
         "2 כפילויות יוסרו מההמשך · השיר הנוכחי"
         +" לא זז · אפשר לבטל כאן",
         "596ui target dedupe");
        eq(I18n.queueOptionTarget(
          I18n.QUEUE_DEDUPE_REST,20,17,2,1,false,
          false,18),
         "כפילות אחת תוסר מההמשך · השיר הנוכחי"
         +" לא זז · אפשר לבטל כאן",
         "596ui target dedupe one");
        eq(I18n.queueOptionTarget(
          I18n.QUEUE_CLEAR_PLAYED,20,17,2,2,false,
          false,18),
         "2 שירים שכבר התנגנו יוסרו · הנוכחי"
         +" וההמשך נשארים · אפשר לבטל כאן",
         "596ui target clear played");
        eq(I18n.queueOptionTarget(
          I18n.QUEUE_CLEAR_PLAYED,20,17,1,2,false,
          false,18),
         "שיר אחד שכבר התנגן יוסר · הנוכחי"
         +" וההמשך נשארים · אפשר לבטל כאן",
         "596ui target clear played one");
        eq(I18n.queueOptionTarget(
          I18n.QUEUE_SMART_ALL,20,17,2,2,false,
          false,18),
         "כל התור יתערבב חכם לפי טעם, בלי אותו"
         +" זמר ברצף כשאפשר · השיר הנוכחי ממשיך"
         +" להתנגן והמקום שלו יכול להשתנות"
         +" · אפשר לבטל כאן","596ui target smart");
        eq(I18n.queueOptionTarget(
          I18n.QUEUE_SAVE_LIST,20,17,2,2,false,
          false,18),
         "18 שירים יישמרו ברשימה חדשה, בלי"
         +" כפילויות · התור עצמו לא משתנה"
         +" · הדיאלוג נשאר פתוח",
         "596ui target save savable count");
        eq(I18n.queueOptionTarget(
          I18n.QUEUE_CLEAR_ALL,20,17,2,2,false,
          false,18),
         "הקשה תבקש אישור לפני ניקוי 20 שירים"
         +" · השירים עצמם לא נמחקים · השיר"
         +" הנוכחי ממשיך להתנגן · אחר כך אפשר"
         +" לבטל כאן","596ui target clear");
        eq(I18n.queueOptionTarget(
          I18n.QUEUE_LIBRARY,20,17,2,2,false,false,18),
         "ייפתח התור המלא בספרייה, עם חיפוש"
         +" בתור והזזת שירים למעלה ולמטה"
         +" · הדיאלוג והתפריט ייסגרו",
         "596ui target library");
        // לא־זמין דהוי־קריא עם סיבה
        eq(I18n.queueOptionUnavailable(
          I18n.QUEUE_LIST,0,0,0,0,false,false,0),
         "התור ריק","596ui unavail list empty");
        eq(I18n.queueOptionUnavailable(
          I18n.QUEUE_SHUFFLE_REST,20,0,19,0,false,
          false,20),"אין המשך בתור",
         "596ui unavail shuffle no rest");
        eq(I18n.queueOptionUnavailable(
          I18n.QUEUE_SHUFFLE_REST,20,1,18,0,false,
          false,20),"שיר אחד בהמשך, אין מה לערבב",
         "596ui unavail shuffle rest one");
        eq(I18n.queueOptionUnavailable(
          I18n.QUEUE_REVERSE_REST,20,1,18,0,false,
          false,20),"שיר אחד בהמשך, אין מה להפוך",
         "596ui unavail reverse rest one");
        eq(I18n.queueOptionUnavailable(
          I18n.QUEUE_SORT_REST,20,1,18,0,false,
          false,20),"שיר אחד בהמשך, אין מה לסדר",
         "596ui unavail sort rest one");
        eq(I18n.queueOptionUnavailable(
          I18n.QUEUE_SORT_REST,20,17,2,0,true,
          false,20),"ההמשך כבר מהקצר לארוך",
         "596ui unavail sort sorted");
        eq(I18n.queueOptionUnavailable(
          I18n.QUEUE_DEDUPE_REST,20,17,2,0,false,
          false,20),"אין כפילויות בהמשך",
         "596ui unavail dedupe none");
        eq(I18n.queueOptionUnavailable(
          I18n.QUEUE_CLEAR_PLAYED,20,19,0,0,false,
          false,20),"עוד לא התנגנו שירים בתור",
         "596ui unavail played none");
        eq(I18n.queueOptionUnavailable(
          I18n.QUEUE_SMART_ALL,1,0,0,0,false,false,1),
         "שיר אחד, אין מה לערבב",
         "596ui unavail smart single");
        eq(I18n.queueOptionUnavailable(
          I18n.QUEUE_SAVE_LIST,20,17,2,2,false,true,
          18),"במצב אורח רשימות לא נשמרות",
         "596ui unavail save guest");
        eq(I18n.queueOptionUnavailable(
          I18n.QUEUE_SAVE_LIST,20,17,2,2,false,false,
          0),"אין בתור שירים שאפשר לשמור ברשימה",
         "596ui unavail save none savable");
        eq(I18n.queueOptionUnavailable(
          I18n.QUEUE_CLEAR_ALL,0,0,0,0,false,false,0),
         "התור ריק","596ui unavail clear empty");
        eq(I18n.queueOptionUnavailable(
          I18n.QUEUE_LIBRARY,0,0,0,0,false,true,0),"",
         "596ui library always open guest empty");
        eq(I18n.queueOptionTarget(
          I18n.QUEUE_SAVE_LIST,20,17,2,2,false,true,
          18),
         "במצב אורח רשימות לא נשמרות"
         +" · אפשר לבחור דרך אחרת",
         "596ui target save guest reason visible");
        // נקי בכל מצב ודרך
        java.util.List<String> clean596=
         new ArrayList<>();
        for(int kind:kinds596){
         clean596.add(I18n.queueOptionLabel(kind,20,
          17,2,2,false,true,18));
         clean596.add(I18n.queueButtonLabel(kind,20,
          17,2,2,false,true,18));
         clean596.add(I18n.queueOptionTarget(kind,20,
          17,2,2,false,true,18));
         clean596.add(I18n.queueOptionTarget(kind,0,
          0,0,0,false,true,0));
        }
        clean596.add(I18n.queueTileLabel(2,20,3,
         false,0,true));
        clean596.add(I18n.queueStateText(2,20,-2,
         true,2,true,17,2));
        clean596.add(I18n.queuePreviewHead(2,20));
        for(String s596:clean596){
         ok(!s596.contains("תמונ")
          &&!s596.contains("וידאו")
          &&!s596.contains("רומנטי"),
          "596ui clean "+s596);
        }
        // תרגומי EN/AR מלאים, חלק־חלק כמו במסך
        String[] tr596={
         "☰ תור ניגון","התור עכשיו","דרכי התור",
         "ביטול — הפעולה האחרונה בתור",
         "התור יחזור למצב שלפני הפעולה האחרונה",
         "אין פעולה לבטל","הפעולה בוטלה","בטל",
         "התור ריק","שיר אחד בתור","אין המשך בתור",
         "שיר אחד בהמשך","עוד לא התנגנו שירים בתור",
         "שיר אחד כבר התנגן","השיר הנוכחי לא בתור",
         "שיר יחיד בתור","הבא בתור","סוף התור",
         "הבא באקראי בערבוב","הבא מראש התור",
         "אין הבא מהשיר הזה","אין שיר הבא בתור",
         "באורח התור לא נשמר לפעם הבאה",
         "חזרה על השיר פעילה","חזרה על התור פעילה",
         "התור עכשיו — ריק","מתנגן עכשיו ✓",
         "השיר הנוכחי","לא זמין כרגע","סגור",
         "קצרים קודם בהמשך","ערבוב חכם של כל התור",
         "הסר מהתור","נקה תור","לנקות את התור?",
         "במצב אורח רשימות לא נשמרות",
         "ההמשך כבר מהקצר לארוך",
         "אין כפילויות בהמשך",
         "אין בתור שירים שאפשר לשמור ברשימה"};
        for(String s596:tr596){
         ok(!I18n.tr(s596,"en").equals(s596)
          &&noHebrew(I18n.tr(s596,"en")),
          "596ui en "+s596);
         ok(!I18n.tr(s596,"ar").equals(s596)
          &&noHebrew(I18n.tr(s596,"ar")),
          "596ui ar "+s596);
        }
        for(String h596:heads596){
         ok(noHebrew(I18n.tr(h596,"en")),
          "596ui head en "+h596);
         ok(noHebrew(I18n.tr(h596,"ar")),
          "596ui head ar "+h596);
        }
        for(String b596:btns596){
         ok(noHebrew(I18n.tr(b596,"en")),
          "596ui button en "+b596);
         ok(noHebrew(I18n.tr(b596,"ar")),
          "596ui button ar "+b596);
        }
        // מחרוזות מורכבות שלמות כמו שהן מוצגות
        java.util.List<String> composed596=
         new ArrayList<>();
        composed596.add(I18n.queueTileLabel(2,20,3,
         false,0,false));
        composed596.add(I18n.queueTileLabel(2,20,-2,
         true,0,true));
        composed596.add(I18n.queueTileLabel(-1,20,-1,
         false,0,false));
        composed596.add(I18n.queueTileLabel(0,0,-1,
         false,0,true));
        composed596.add(I18n.queueTileDisplay(2,20,3,
         false,0));
        composed596.add(I18n.queueTileDisplay(-1,20,
         -1,false,0));
        composed596.add(I18n.queueStateText(2,20,3,
         false,0,false,17,2));
        composed596.add(I18n.queueStateText(2,20,-2,
         true,2,true,17,2));
        composed596.add(I18n.queueStateText(0,0,-1,
         false,0,false,0,0));
        composed596.add(I18n.queuePreviewHead(2,20));
        composed596.add(I18n.queuePreviewHead(-1,20));
        for(int kind:kinds596){
         composed596.add(I18n.queueOptionTarget(kind,
          20,17,2,2,false,false,18));
         composed596.add(I18n.queueOptionTarget(kind,
          0,0,0,0,false,true,0));
        }
        for(String t596:composed596){
         ok(noHebrew(joined(t596,"en")),
          "596ui composed en "+t596);
         ok(noHebrew(joined(t596,"ar")),
          "596ui composed ar "+t596);
         ok(noHebrew(I18n.tr(t596,"en")),
          "596ui whole en "+t596);
         ok(noHebrew(I18n.tr(t596,"ar")),
          "596ui whole ar "+t596);
        }
        // אריח לא ישיר בראש התפריט
        String[] labels596={
         I18n.queueTileLabel(2,20,3,false,0,false),
         I18n.queueTileLabel(2,20,-2,true,0,true),
         I18n.queueTileLabel(0,0,-1,false,0,false),
         I18n.queueTileLabel(-1,20,-1,false,0,false)};
        for(String label596:labels596){
         for(String key596:
             Logic.PLAYER_MENU_DIRECT_KEYS){
          ok(!label596.contains(key596),
           "596ui tile not direct "+label596);
         }
        }
        // המסך באמת מחובר: אריח חי אחד, דיאלוג
        // 48dp עם תצוגה חיה, לא זמין דהוי־קריא
        // עם סיבה בלי לסגור, ביטול בתוך הדיאלוג,
        // מיקוד חוזר לאריח, תפריט נשאר מתחת
        try{
            String main596=new String(
             java.nio.file.Files.readAllBytes(
              java.nio.file.Paths.get(
               "src/com/shirarabic/app/MainActivity.java")),
              java.nio.charset.StandardCharsets.UTF_8);
            String[] uses596={
             "private String queueMenuLabel()",
             "private String queueTileDisplayNow()",
             "private String queueTileDescShown()",
             "private String queuePreviewShown()",
             "private void focusQueueTileInMenu()",
             "private void showQueueDialog()",
             "labels.add(queueMenuLabel());",
             "actions.add(() -> showQueueDialog());",
             "queueTileDisplayNow()",
             "queueTileDescShown()",
             ".queueStateText(qi, size, next,",
             ".queueOptionTarget(kind, size,",
             "I18n.queuePreviewHead(qi, size)",
             "Logic.shuffleRemaining(queue,",
             "Logic.reverseRemaining(queue,",
             "Logic.sortRemainingByDuration(",
             "Logic.dedupeRemaining(queue,",
             ".clearPlayed(queue, tool)",
             "Logic.smartShuffle(queue,",
             "store.saveQueueAsPlaylist(queue)",
             ".queueIndexAfterRemove(",
             "playQueueAt(at);",
             "libraryTab = 1;",
             "showLibrary();"};
            for(String u596:uses596)
                ok(main596.contains(u596),
                 "596ui use "+u596);
            ok(main596.indexOf(
              "labels.add(queueMenuLabel());")
             ==main596.lastIndexOf(
                 "labels.add(queueMenuLabel());"),
             "596ui one queue tile only");
            int from596=main596.indexOf(
             "private int queueToolIndex()");
            int to596=main596.indexOf(
             "תפריט אפשרויות הנגן",from596);
            String body596=from596>=0&&to596>from596
             ?main596.substring(from596,to596):"";
            ok(!body596.isEmpty()
             &&body596.contains(
                 "if (currentSong == null) return;")
             &&body596.contains("dp(48)")
             &&body596.contains("setContentDescription")
             &&body596.contains(
                 "ACCESSIBILITY_LIVE_REGION_POLITE")
             &&body596.contains("effectiveFontPercent()")
             &&body596.contains("dlSaveApply(wayBtns[i],")
             &&body596.contains(
                 "preview.setSingleLine(false)")
             &&body596.contains(
                 "jump.setSingleLine(false)")
             &&!body596.contains("preview.setMaxLines")
             &&!body596.contains("preview.setEllipsize")
             &&body596.contains("setSelected(idx == qi)")
             &&body596.contains("toast(why,")
             &&body596.contains("undoQueue[0]")
             &&body596.contains(
                 "uiHandler.postDelayed(tick, 500);")
             &&body596.contains(
                 "uiHandler.removeCallbacks(tick);")
             &&body596.contains(
                 "refreshPlayerMenuInPlace()")
             &&body596.contains(
                 "focusQueueTileInMenu()")
             &&body596.contains("store.guestMode()")
             &&!body596.contains("guestBlocked")
             &&!body596.contains("תמונ")
             &&!body596.contains("וידאו")
             &&!body596.contains("רומנטי"),
             "596ui dialog 48dp kosher=regular");
            ok(main596.contains(
              "label.contains(\"☰ תור:\")"),
             "596ui menu queue tile wired");
        }catch(Exception e596){
            ok(false,"596ui read main "+e596);
        }
        return TestMain.passed-before596;
    }
}
