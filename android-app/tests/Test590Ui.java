package com.shirarabic.app;
import java.util.*;
// UI שיתוף: קודם שלושה אריחים נפרדים בתפריט
// הנגן (שורה/סטטוס/שיר) שלחו מיד בלי תצוגה
// מקדימה ובלי לדעת מה בדיוק יישלח, איזו שורה
// ובאיזה זמן, ואם הקישור לבדו בשורה; בלי מילים
// שיתוף שורה שלח בשקט את שם השיר במקום שורה,
// התוויות בכשר הזכירו תמונות וברגיל וידאו, וגם
// ↗ בנגן שלח שיר מיד בעיוורון. עכשיו אריח חי
// אחד ודיאלוג דק אחד עם תצוגה חיה מדויקת לכל
// אפשרות ויעד כן לפני כל הקשה. כשר ורגיל אותו
// דיאלוג נקי, אורח יכול לשתף.
final class Test590Ui {
    static void eq(Object g,Object w,String n){TestMain.eq(g,w,n);}
    static void ok(boolean c,String n){TestMain.ok(c,n);}
    static boolean noHebrew(String s){
        for(int i=0;i<s.length();i++){
            char c=s.charAt(i);
            if(c>='\u05D0'&&c<='\u05EA')return false;
        }
        return true;
    }
    // יעד שליחה כן: וואטסאפ אם מותקן, אחרת בחירה
    static final String DEST590=" · נפתח בוואטסאפ אם"
     +" מותקן, אחרת בחירת אפליקציה";

    static int run(){
        int before590=TestMain.passed;
        // שעון כמו בנגן, גם מעל שעה וגם שלילי
        eq(I18n.shareClockText(0),"0:00",
         "590ui clock zero");
        eq(I18n.shareClockText(65),"1:05",
         "590ui clock 65");
        eq(I18n.shareClockText(3725),"1:02:05",
         "590ui clock hour");
        eq(I18n.shareClockText(-5),"0:00",
         "590ui clock negative clamped");
        // אריח חי אחד: שורה וזמן לפני ההקשה, או כן
        // כשאין שורה נוכחית/אין מילים עדיין
        eq(I18n.shareTileLabel(true,2,65),
         "↗ שיתוף: שורה 3 · 1:05",
         "590ui tile line time");
        eq(I18n.shareTileLabel(true,0,0),
         "↗ שיתוף: שורה 1 · 0:00",
         "590ui tile first line");
        eq(I18n.shareTileLabel(true,-1,12),
         "↗ שיתוף: עוד אין שורה נוכחית",
         "590ui tile no current");
        eq(I18n.shareTileLabel(false,-1,12),
         "↗ שיתוף: אין מילים עדיין",
         "590ui tile no lyrics");
        eq(I18n.shareTileLabel(false,2,65),
         "↗ שיתוף: אין מילים עדיין",
         "590ui tile no lyrics wins");
        eq(I18n.shareTileDisplay(true,2,65),
         "↗ שיתוף: שורה 3 · 1:05",
         "590ui display line time");
        eq(I18n.shareTileDisplay(true,-1,12),
         "↗ שיתוף: אין שורה נוכחית",
         "590ui display no current");
        eq(I18n.shareTileDisplay(false,-1,12),
         "↗ שיתוף: אין מילים",
         "590ui display no lyrics");
        // מצב כן בראש הדיאלוג: שורה/אין שורה/אין
        // מילים, מיסוך בתרגול, קישור לבדו תמיד
        eq(I18n.shareStateText(true,2,false),
         "שורה 3 · הקישור לבדו בשורה האחרונה",
         "590ui state line");
        eq(I18n.shareStateText(true,2,true),
         "שורה 3 · מוסתר לתרגול — התצוגה ממוסכת"
         +" · הקישור לבדו בשורה האחרונה",
         "590ui state hidden line");
        eq(I18n.shareStateText(true,-1,false),
         "עוד אין שורה נוכחית · אפשר לשתף את השיר"
         +" · הקישור לבדו בשורה האחרונה",
         "590ui state no current");
        eq(I18n.shareStateText(true,-1,true),
         "עוד אין שורה נוכחית · אפשר לשתף את השיר"
         +" · מוסתר לתרגול — התצוגה ממוסכת"
         +" · הקישור לבדו בשורה האחרונה",
         "590ui state hidden no current");
        eq(I18n.shareStateText(false,-1,false),
         "אין מילים עדיין · אפשר לשתף את השיר"
         +" · הקישור לבדו בשורה האחרונה",
         "590ui state no lyrics");
        eq(I18n.shareStateText(false,-1,true),
         "אין מילים עדיין · אפשר לשתף את השיר"
         +" · הקישור לבדו בשורה האחרונה",
         "590ui state hidden no lyrics");
        // אפשרויות עם הסבר כן על הכותרת עצמה
        eq(I18n.shareOptionLabel(I18n.SHARE_SONG),
         "שיתוף שיר — שם השיר והקישור",
         "590ui option song");
        eq(I18n.shareOptionLabel(I18n.SHARE_LINE),
         "שיתוף שורה — השורה הנוכחית עם הזמן",
         "590ui option line");
        eq(I18n.shareOptionLabel(I18n.SHARE_STATUS),
         "שיתוף לסטטוס — שורה קצרה לסטטוס",
         "590ui option status");
        eq(I18n.shareButtonLabel(I18n.SHARE_SONG),
         "↗ שתף שיר","590ui button song");
        eq(I18n.shareButtonLabel(I18n.SHARE_LINE),
         "↗ שתף שורה","590ui button line");
        eq(I18n.shareButtonLabel(I18n.SHARE_STATUS),
         "↗ שתף לסטטוס","590ui button status");
        // שיר תמיד אפשר; שורה/סטטוס רק עם מילים
        // ושורה נוכחית, עם סיבה כנה לפני הקשה
        int[] kinds590={I18n.SHARE_SONG,
         I18n.SHARE_LINE,I18n.SHARE_STATUS};
        eq(I18n.shareOptionUnavailable(
          I18n.SHARE_SONG,false,-1),"",
         "590ui song always no lyrics");
        eq(I18n.shareOptionUnavailable(
          I18n.SHARE_SONG,true,-1),"",
         "590ui song always no current");
        for(int k590:new int[]{I18n.SHARE_LINE,
                I18n.SHARE_STATUS}){
         eq(I18n.shareOptionUnavailable(k590,true,2),
          "","590ui available "+k590);
         eq(I18n.shareOptionUnavailable(k590,true,-1),
          "עוד אין שורה נוכחית",
          "590ui unavailable no current "+k590);
         eq(I18n.shareOptionUnavailable(k590,false,-1),
          "עוד אין מילים לשיר הזה",
          "590ui unavailable no lyrics "+k590);
         eq(I18n.shareOptionUnavailable(k590,false,2),
          "עוד אין מילים לשיר הזה",
          "590ui unavailable no lyrics wins "+k590);
        }
        // יעד כן לפני הקשה בכל צירוף מרכזי: בדיוק
        // מהתצוגה, לאן הקישור פותח, זמן רגע ההקשה,
        // לאן נפתח באמת, מיסוך מול שליחה מלאה
        eq(I18n.shareOptionTarget(I18n.SHARE_SONG,
          true,2,65,false),
         "יישלח בדיוק הטקסט שבתצוגה"
         +" · הקישור פותח את השיר מההתחלה"+DEST590,
         "590ui target song");
        eq(I18n.shareOptionTarget(I18n.SHARE_SONG,
          false,-1,0,true),
         "יישלח בדיוק הטקסט שבתצוגה"
         +" · הקישור פותח את השיר מההתחלה"+DEST590,
         "590ui target song hidden no lyrics");
        eq(I18n.shareOptionTarget(I18n.SHARE_LINE,
          true,2,65,false),
         "יישלח בדיוק הטקסט שבתצוגה"
         +" · הקישור פותח בשורה 3 · 1:05"
         +" עם זמן רגע ההקשה"+DEST590,
         "590ui target line");
        eq(I18n.shareOptionTarget(I18n.SHARE_STATUS,
          true,2,65,false),
         "יישלח בדיוק הטקסט שבתצוגה"
         +" · טקסט קצר שאפשר לשים בסטטוס"
         +" · הקישור פותח בשורה 3 · 1:05"
         +" עם זמן רגע ההקשה"+DEST590,
         "590ui target status");
        eq(I18n.shareOptionTarget(I18n.SHARE_LINE,
          true,2,65,true),
         "התצוגה ממוסכת לתרגול, אבל השיתוף שולח"
         +" את השורה המלאה"
         +" · הקישור פותח בשורה 3 · 1:05"
         +" עם זמן רגע ההקשה"+DEST590,
         "590ui target line hidden honest");
        eq(I18n.shareOptionTarget(I18n.SHARE_STATUS,
          true,2,65,true),
         "התצוגה ממוסכת לתרגול, אבל השיתוף שולח"
         +" את השורה המלאה"
         +" · טקסט קצר שאפשר לשים בסטטוס"
         +" · הקישור פותח בשורה 3 · 1:05"
         +" עם זמן רגע ההקשה"+DEST590,
         "590ui target status hidden honest");
        eq(I18n.shareOptionTarget(I18n.SHARE_LINE,
          false,-1,0,false),
         "עוד אין מילים לשיר הזה"
         +" · אפשר לשתף את השיר בינתיים",
         "590ui target line no lyrics");
        eq(I18n.shareOptionTarget(I18n.SHARE_STATUS,
          true,-1,12,false),
         "עוד אין שורה נוכחית"
         +" · אפשר לשתף את השיר בינתיים",
         "590ui target status no current");
        // גופים מדויקים מהפונקציות הקיימות, הקישור
        // תמיד לבדו בשורה האחרונה בלי עברית סביבו
        String link590=Logic.shareLink(
         "abc12345678",2,65.7);
        eq(link590,Logic.SITE
         +"?v=abc12345678&t=65&line=2",
         "590ui link line time");
        String songLink590=Logic.shareLink(
         "abc12345678",-1,0);
        eq(Logic.shareSongText("פיירוז",songLink590),
         "פיירוז — בתעתיק עברי\n"+songLink590,
         "590ui song body exact old");
        String lineBody590=Logic.shareCard("פיירוז",
         "נסם עלינא","نسم علينا","משב רוח",link590);
        eq(lineBody590,"נסם עלינא\nنسم علينا\n"
         +"משמעות: משב רוח\n"
         +"— פיירוז, בתעתיק עברי כפי ששרים\n"+link590,
         "590ui line body exact");
        String statusBody590=Logic.statusShareText(
         "פיירוז","נסם עלינא",link590);
        eq(statusBody590,"♪ נסם עלינא\n"
         +"פיירוז — בתעתיק עברי כפי ששרים\n"+link590,
         "590ui status body exact");
        for(String body590:new String[]{
                Logic.shareSongText("פיירוז",songLink590),
                lineBody590,statusBody590}){
         String lk590=body590.substring(
          body590.lastIndexOf('\n')+1);
         ok(Logic.shareLinkAloneLastLine(body590,lk590),
          "590ui link alone "+lk590);
         ok(!lk590.contains(" ")
          &&noHebrew(lk590),
          "590ui link no hebrew around "+lk590);
        }
        ok(!Logic.shareLinkAloneLastLine(
          "פיירוז "+songLink590,songLink590),
         "590ui link not alone same line");
        ok(!Logic.shareLinkAloneLastLine(
          songLink590+"\nפיירוז",songLink590),
         "590ui link not last");
        ok(!Logic.shareLinkAloneLastLine(
          songLink590+"\n"+songLink590,songLink590),
         "590ui link twice");
        ok(!Logic.shareLinkAloneLastLine(null,songLink590)
         &&!Logic.shareLinkAloneLastLine("x",null)
         &&!Logic.shareLinkAloneLastLine("x",""),
         "590ui link alone nulls");
        // תצוגה ממוסכת בתרגול: אותו מבנה, בלי שום
        // דליפת תעתיק/ערבית/משמעות, קישור לבדו
        String maskedLine590=
         I18n.shareMaskedLinePreview("פיירוז",
          "נסם עלינא","نسم علينا","משב רוח",link590);
        eq(maskedLine590,"••• •••••\n•••\n"
         +"משמעות: •••\n"
         +"— פיירוז, בתעתיק עברי כפי ששרים\n"+link590,
         "590ui masked line preview");
        ok(!maskedLine590.contains("נסם")
         &&!maskedLine590.contains("עלינא")
         &&!maskedLine590.contains("نسم")
         &&!maskedLine590.contains("علينا")
         &&!maskedLine590.contains("משב"),
         "590ui masked line no leak");
        ok(Logic.shareLinkAloneLastLine(
          maskedLine590,link590),
         "590ui masked line link alone");
        String maskedStatus590=
         I18n.shareMaskedStatusPreview("פיירוז",
          "נסם עלינא",link590);
        eq(maskedStatus590,"♪ ••• •••••\n"
         +"פיירוז — בתעתיק עברי כפי ששרים\n"+link590,
         "590ui masked status preview");
        ok(!maskedStatus590.contains("נסם")
         &&!maskedStatus590.contains("עלינא"),
         "590ui masked status no leak");
        eq(I18n.shareMaskedLinePreview("פיירוז",
          "נסם","","",link590),
         "•••\n— פיירוז, בתעתיק עברי כפי ששרים\n"
         +link590,
         "590ui masked line no ar meaning");
        // בלי אזכור תמונות/וידאו ובלי רומנטי בשום
        // מחרוזת של האריח/הדיאלוג — כשר ורגיל נקי
        String[] clean590={
         I18n.shareTileLabel(true,2,65),
         I18n.shareTileLabel(true,-1,12),
         I18n.shareTileLabel(false,-1,12),
         I18n.shareTileDisplay(true,2,65),
         I18n.shareTileDisplay(true,-1,12),
         I18n.shareTileDisplay(false,-1,12),
         I18n.shareStateText(true,2,true),
         I18n.shareStateText(false,-1,false),
         I18n.shareOptionLabel(I18n.SHARE_SONG),
         I18n.shareOptionLabel(I18n.SHARE_LINE),
         I18n.shareOptionLabel(I18n.SHARE_STATUS),
         I18n.shareButtonLabel(I18n.SHARE_SONG),
         I18n.shareButtonLabel(I18n.SHARE_LINE),
         I18n.shareButtonLabel(I18n.SHARE_STATUS),
         I18n.shareOptionTarget(I18n.SHARE_SONG,
          true,2,65,false),
         I18n.shareOptionTarget(I18n.SHARE_LINE,
          true,2,65,true),
         I18n.shareOptionTarget(I18n.SHARE_STATUS,
          false,-1,0,false)};
        for(String s590:clean590){
         ok(!s590.contains("תמונ")
          &&!s590.contains("וידאו")
          &&!s590.contains("רומנטי"),
          "590ui clean "+s590);
        }
        // תרגומי EN/AR מלאים, חלק־חלק כמו במסך
        String[] tr590={"↗ שיתוף","מה יישלח בדיוק",
         "שיתוף שיר — שם השיר והקישור",
         "שיתוף שורה — השורה הנוכחית עם הזמן",
         "שיתוף לסטטוס — שורה קצרה לסטטוס",
         "↗ שתף שיר","↗ שתף שורה","↗ שתף לסטטוס",
         "עוד אין מילים לשיר הזה",
         "עוד אין שורה נוכחית",
         "לא זמין כרגע","סגור"};
        for(String s590:tr590){
         ok(!I18n.tr(s590,"en").equals(s590)
          &&noHebrew(I18n.tr(s590,"en")),
          "590ui en "+s590);
         ok(!I18n.tr(s590,"ar").equals(s590)
          &&noHebrew(I18n.tr(s590,"ar")),
          "590ui ar "+s590);
        }
        // וגם מחרוזות מורכבות שלמות כמו שהן מוצגות
        String[] composed590={
         I18n.shareTileLabel(true,2,65),
         I18n.shareTileLabel(true,-1,12),
         I18n.shareTileLabel(false,-1,12),
         I18n.shareTileDisplay(true,2,65),
         I18n.shareTileDisplay(true,-1,12),
         I18n.shareTileDisplay(false,-1,12),
         I18n.shareStateText(true,2,false),
         I18n.shareStateText(true,2,true),
         I18n.shareStateText(true,-1,true),
         I18n.shareStateText(false,-1,false),
         I18n.shareOptionTarget(I18n.SHARE_SONG,
          true,2,65,false),
         I18n.shareOptionTarget(I18n.SHARE_LINE,
          true,2,65,false),
         I18n.shareOptionTarget(I18n.SHARE_STATUS,
          true,2,65,false),
         I18n.shareOptionTarget(I18n.SHARE_LINE,
          true,2,65,true),
         I18n.shareOptionTarget(I18n.SHARE_STATUS,
          true,2,65,true),
         I18n.shareOptionTarget(I18n.SHARE_LINE,
          false,-1,0,false),
         I18n.shareOptionTarget(I18n.SHARE_STATUS,
          true,-1,12,false)};
        for(String t590:composed590){
         // כמו במסך: חלק־חלק על " · " וגם שלם
         StringBuilder en590=new StringBuilder();
         StringBuilder ar590=new StringBuilder();
         for(String part590:t590.split(" · ")){
          if(en590.length()>0)en590.append(" · ");
          if(ar590.length()>0)ar590.append(" · ");
          en590.append(I18n.tr(part590,"en"));
          ar590.append(I18n.tr(part590,"ar"));
         }
         ok(noHebrew(en590.toString()),
          "590ui composed en "+t590);
         ok(noHebrew(ar590.toString()),
          "590ui composed ar "+t590);
         ok(noHebrew(I18n.tr(t590,"en")),
          "590ui whole en "+t590);
         ok(noHebrew(I18n.tr(t590,"ar")),
          "590ui whole ar "+t590);
        }
        // אריח בקבוצת שיתוף ושמירה, התפריט נשאר
        // פתוח מתחת לדיאלוג, לא אריח ישיר בראש
        // התפריט, אייקון וקיצור לא נופלים ל־•
        String[] labels590={
         I18n.shareTileLabel(true,2,65),
         I18n.shareTileLabel(true,-1,12),
         I18n.shareTileLabel(false,-1,12)};
        for(String label590:labels590){
         eq(Logic.playerMenuGroup(label590),4,
          "590ui group share save "+label590);
         ok(Logic.playerMenuStaysOpen(label590),
          "590ui menu stays open "+label590);
         eq(Logic.shortActionLabel(label590),"שיתוף",
          "590ui short label "+label590);
         eq(Logic.actionIcon(label590),"↗",
          "590ui icon "+label590);
         for(String key590:
             Logic.PLAYER_MENU_DIRECT_KEYS){
          ok(!label590.contains(key590),
           "590ui tile not direct "+key590);
         }
        }
        ok(!Logic.playerMenuStaysOpen("↗ שיתוף ושמירה (4)"),
         "590ui group label not stays open");
        // המסך באמת מחובר: אריח חי אחד במקום שלושה,
        // ↗ בנגן פותח אותו דיאלוג, תצוגה חיה מלאה
        // 48dp, לא זמין דהוי־קריא עם סיבה בלי לסגור
        try{
            String main590=new String(
             java.nio.file.Files.readAllBytes(
              java.nio.file.Paths.get(
               "src/com/shirarabic/app/MainActivity.java")),
              java.nio.charset.StandardCharsets.UTF_8);
            String[] uses590={
             "private String shareMenuLabel()",
             "private String shareOptionBody(int kind)",
             "private String shareOptionPreview(int kind)",
             "private void showShareDialog()",
             "labels.add(shareMenuLabel());",
             "actions.add(() -> showShareDialog());",
             "shareBtn2.setOnClickListener("
              +"v -> showShareDialog());",
             "I18n.shareTileDisplay(",
             "I18n.shareStateText(",
             ".shareOptionTarget(kind,",
             "I18n.shareMaskedLinePreview(",
             "I18n.shareMaskedStatusPreview(",
             "Logic.shareSongText(",
             "Logic.shareCard(currentSong.titleHe,",
             "Logic.statusShareText(currentSong.titleHe,",
             "Logic.shareLink(currentSong.id, idx,",
             "songLink(currentSong)",
             "if (label.contains(\"שיתוף:\")) return \"\";",
             "|| label.contains(\"שיתוף:\")"};
            for(String u590:uses590)
                ok(main590.contains(u590),"590ui use "+u590);
            ok(main590.indexOf("labels.add(shareMenuLabel());")
             ==main590.lastIndexOf(
                 "labels.add(shareMenuLabel());"),
             "590ui one share tile only");
            ok(!main590.contains("Logic.shareLineModeLabel")
             &&!main590.contains(
                 "Logic.statusShareModeLabel")
             &&!main590.contains(
                 "labels.add(\"↗ שיתוף שיר\")"),
             "590ui three blind tiles gone");
            int from590=main590.indexOf(
             "private String shareMenuLabel()");
            int to590=main590.indexOf(
             "תווית אריח חיה: המהירות",from590);
            String body590=from590>=0&&to590>from590
             ?main590.substring(from590,to590):"";
            ok(!body590.isEmpty()
             &&body590.contains(
                 "if (currentSong == null) return;")
             &&body590.contains("dp(48)")
             &&body590.contains("setContentDescription")
             &&body590.contains(
                 "ACCESSIBILITY_LIVE_REGION_POLITE")
             &&body590.contains("effectiveFontPercent()")
             &&body590.contains("unavailableTextAlpha()")
             &&body590.contains(
                 "previews[i].setText(previewText)")
             &&body590.contains("preview.setSingleLine(false)")
             &&!body590.contains("preview.setMaxLines")
             &&!body590.contains("preview.setEllipsize")
             &&body590.contains("toast(why, Toast.LENGTH_LONG)")
             &&body590.contains("shareBody(body);")
             &&body590.contains(
                 "uiHandler.postDelayed(tick, 500);")
             &&body590.contains(
                 "uiHandler.removeCallbacks(tick);")
             &&body590.contains(
                 "refreshPlayerMenuInPlace()")
             &&body590.contains("hideTranslitPractice")
             &&!body590.contains("guestBlocked")
             &&!body590.contains("videoUnlocked")
             &&!body590.contains("תמונ")
             &&!body590.contains("וידאו")
             &&!body590.contains("רומנטי"),
             "590ui dialog 48dp kosher=regular guest ok");
        }catch(Exception e590){
            ok(false,"590ui read main "+e590);
        }
        return TestMain.passed-before590;
    }
}
