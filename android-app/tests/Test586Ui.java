package com.shirarabic.app;
import java.util.*;
// UI איכות ורקע: ברגיל בלבד שני אריחים עיוורים —
// „▣ איכות תמונה“ סובב בלי בחירה ישירה ובלי לדעת
// מה הבא, ו„ש▦ רקע אמנות הבא“ קידם בלי מספר רקע
// נוכחי, בלי אחורה ובלי איפוס. עכשיו אריח חי אחד
// ודיאלוג דק עם בחירה ישירה ויעד כן לפני כל הקשה.
// בכשר אין אריח והדיאלוג לא נפתח.
final class Test586Ui {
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
        int before586=TestMain.passed;
        // טווח כן כמו Store: 0 מקסימלית, 1 מאוזנת,
        // 2 חסכונית; רקע 0–575, מספר מוצג 1–576
        eq(I18n.imageQualitySane(0),0,"586ui sane 0");
        eq(I18n.imageQualitySane(1),1,"586ui sane 1");
        eq(I18n.imageQualitySane(2),2,"586ui sane 2");
        eq(I18n.imageQualitySane(-1),0,"586ui sane low");
        eq(I18n.imageQualitySane(9),2,"586ui sane high");
        eq(I18n.imageQualityValueText(0),"מקסימלית",
         "586ui value max");
        eq(I18n.imageQualityValueText(1),"מאוזנת",
         "586ui value balanced");
        eq(I18n.imageQualityValueText(2),"חסכונית",
         "586ui value saver");
        eq(Logic.ART_COUNT,576,"586ui art count");
        eq(I18n.artBackgroundIndexSane(0),0,
         "586ui index 0");
        eq(I18n.artBackgroundIndexSane(575),575,
         "586ui index last");
        eq(I18n.artBackgroundIndexSane(576),0,
         "586ui index wrap");
        eq(I18n.artBackgroundIndexSane(-1),575,
         "586ui index negative");
        eq(I18n.artBackgroundNumber(0),1,
         "586ui number first");
        eq(I18n.artBackgroundNumber(575),576,
         "586ui number last");
        eq(I18n.artBackgroundText(4),"רקע 5 מתוך 576",
         "586ui background text");
        // היסט: רקע השיר גם בכפולה שלמה, צעד מנורמל
        ok(I18n.artShiftIsSongBackground(0),
         "586ui shift zero is song");
        ok(I18n.artShiftIsSongBackground(576),
         "586ui shift full turn is song");
        ok(I18n.artShiftIsSongBackground(-576),
         "586ui shift negative turn is song");
        ok(!I18n.artShiftIsSongBackground(1),
         "586ui shift one is shifted");
        eq(I18n.artShiftStepped(0,1),1,"586ui step next");
        eq(I18n.artShiftStepped(0,-1),575,
         "586ui step prev wraps");
        eq(I18n.artShiftStepped(575,1),0,
         "586ui step next wraps");
        eq(I18n.artShiftStepped(576,1),1,
         "586ui step old shift normalized");
        eq(I18n.artStepTargetIndex(4,true),5,
         "586ui target next");
        eq(I18n.artStepTargetIndex(4,false),3,
         "586ui target prev");
        eq(I18n.artStepTargetIndex(575,true),0,
         "586ui target next wraps");
        eq(I18n.artStepTargetIndex(0,false),575,
         "586ui target prev wraps");
        // מספר היעד תואם את Logic.artIndex האמיתי
        int base586=Logic.artIndex("song586");
        eq(I18n.artStepTargetIndex(
         Logic.artIndex("song586",7),true),
         Logic.artIndex("song586",8),
         "586ui target matches logic next");
        eq(I18n.artStepTargetIndex(
         Logic.artIndex("song586",7),false),
         Logic.artIndex("song586",6),
         "586ui target matches logic prev");
        ok(base586>=0&&base586<576,"586ui base in range");
        // אריח חי אחד: איכות ומספר רקע לפני ההקשה
        eq(I18n.imageArtTileLabel(0,4),
         "איכות ורקע: מקסימלית · רקע 5 מתוך 576",
         "586ui tile max");
        eq(I18n.imageArtTileLabel(1,575),
         "איכות ורקע: מאוזנת · רקע 576 מתוך 576",
         "586ui tile balanced last");
        eq(I18n.imageArtTileLabel(2,0),
         "איכות ורקע: חסכונית · רקע 1 מתוך 576",
         "586ui tile saver first");
        eq(I18n.imageArtTileDisplay(0,4),
         "▣ מקסימלית · ▦ 5/576","586ui display max");
        eq(I18n.imageArtTileDisplay(1,575),
         "▣ מאוזנת · ▦ 576/576",
         "586ui display balanced");
        eq(I18n.imageArtTileDisplay(2,0),
         "▣ חסכונית · ▦ 1/576","586ui display saver");
        // הסבר איכות כן לפי Logic.thumbUrls בלבד
        String[] max586=Logic.thumbUrls("vid586",0);
        ok(max586.length==3
         &&max586[0].endsWith("maxresdefault.jpg")
         &&max586[1].endsWith("sddefault.jpg")
         &&max586[2].endsWith("hqdefault.jpg"),
         "586ui chain max logic");
        String[] bal586=Logic.thumbUrls("vid586",1);
        ok(bal586.length==2
         &&bal586[0].endsWith("sddefault.jpg")
         &&bal586[1].endsWith("hqdefault.jpg"),
         "586ui chain balanced logic");
        String[] sav586=Logic.thumbUrls("vid586",2);
        ok(sav586.length==2
         &&sav586[0].endsWith("hqdefault.jpg")
         &&sav586[1].endsWith("mqdefault.jpg"),
         "586ui chain saver logic");
        eq(I18n.imageQualityOptionLabel(0),
         "מקסימלית — maxres, ואם אין sd ואז hq",
         "586ui option max");
        eq(I18n.imageQualityOptionLabel(1),
         "מאוזנת — sd, ואם אין hq",
         "586ui option balanced");
        eq(I18n.imageQualityOptionLabel(2),
         "חסכונית — hq, ואם אין mq",
         "586ui option saver");
        ok(I18n.imageQualitySelected(1,1)
         &&!I18n.imageQualitySelected(2,1),
         "586ui quality selected");
        eq(I18n.imageQualityUnavailable(1,1),"כבר נבחר",
         "586ui quality already");
        eq(I18n.imageQualityUnavailable(2,1),"",
         "586ui quality free");
        // יעד כן: רשימות, או נשמר בלבד בחיסכון
        eq(I18n.imageQualityOptionTarget(0,false,false),
         "תמונות השירים ברשימות ייטענו באיכות הזו",
         "586ui quality target lists");
        eq(I18n.imageQualityOptionTarget(2,true,false),
         "הבחירה נשמרת — תמונות השירים"
         + " לא נטענות כרגע",
         "586ui quality target battery");
        eq(I18n.imageQualityOptionTarget(1,false,true),
         "הבחירה נשמרת — תמונות השירים"
         + " לא נטענות כרגע",
         "586ui quality target data");
        // למה הרקע לא נראה כרגע, בלי הבטחה מדומה
        eq(I18n.artVisibilityNote(false,false),"",
         "586ui visible note empty");
        eq(I18n.artVisibilityNote(true,false),
         "חיסכון סוללה פעיל — הרקע לא מוצג כרגע,"
         + " הבחירה נשמרת","586ui note battery");
        eq(I18n.artVisibilityNote(false,true),
         "הווידאו מוצג עכשיו — הרקע ייראה כשהווידאו"
         + " לא מוצג על המשטח","586ui note video");
        eq(I18n.artVisibilityNote(true,true),
         I18n.artVisibilityNote(true,false),
         "586ui note battery first");
        // מצב כן בראש הדיאלוג
        eq(I18n.imageArtStateText(0,4,0,
         false,false,false),
         "איכות תמונה: מקסימלית · רקע 5 מתוך 576"
         + " · זה הרקע של השיר","586ui state song bg");
        eq(I18n.imageArtStateText(1,575,3,
         false,false,false),
         "איכות תמונה: מאוזנת · רקע 576 מתוך 576"
         + " · מוסט מהרקע של השיר, חל על כל השירים",
         "586ui state shifted");
        eq(I18n.imageArtStateText(2,0,576,
         false,false,false),
         "איכות תמונה: חסכונית · רקע 1 מתוך 576"
         + " · זה הרקע של השיר",
         "586ui state full turn song");
        eq(I18n.imageArtStateText(0,4,0,
         true,false,false),
         "איכות תמונה: מקסימלית · רקע 5 מתוך 576"
         + " · זה הרקע של השיר"
         + " · חיסכון סוללה פעיל — תמונות השירים"
         + " והרקע לא מוצגים כרגע, הבחירה נשמרת",
         "586ui state battery");
        eq(I18n.imageArtStateText(0,4,0,
         false,true,false),
         "איכות תמונה: מקסימלית · רקע 5 מתוך 576"
         + " · זה הרקע של השיר"
         + " · חיסכון נתונים פעיל — תמונות השירים"
         + " לא נטענות כרגע, הבחירה נשמרת",
         "586ui state data");
        eq(I18n.imageArtStateText(0,4,0,
         false,false,true),
         "איכות תמונה: מקסימלית · רקע 5 מתוך 576"
         + " · זה הרקע של השיר"
         + " · הווידאו מוצג עכשיו — הרקע ייראה"
         + " כשהווידאו לא מוצג על המשטח",
         "586ui state video");
        eq(I18n.imageArtStateText(0,4,0,
         true,false,true),
         I18n.imageArtStateText(0,4,0,
          true,false,false),
         "586ui state battery no duplicate video");
        eq(I18n.imageArtStateText(0,4,0,
         false,true,true),
         "איכות תמונה: מקסימלית · רקע 5 מתוך 576"
         + " · זה הרקע של השיר"
         + " · חיסכון נתונים פעיל — תמונות השירים"
         + " לא נטענות כרגע, הבחירה נשמרת"
         + " · הווידאו מוצג עכשיו — הרקע ייראה"
         + " כשהווידאו לא מוצג על המשטח",
         "586ui state data and video");
        // רקע קודם/הבא/איפוס עם מספר יעד לפני הקשה
        eq(I18n.artStepLabel(true,5),
         "▦ רקע הבא · 6 מתוך 576","586ui step label next");
        eq(I18n.artStepLabel(false,3),
         "▦ רקע קודם · 4 מתוך 576",
         "586ui step label prev");
        eq(I18n.artStepLabel(true,0),
         "▦ רקע הבא · 1 מתוך 576",
         "586ui step label next wrap");
        eq(I18n.artStepLabel(false,575),
         "▦ רקע קודם · 576 מתוך 576",
         "586ui step label prev wrap");
        eq(I18n.artStepTargetText(true,5,false,false),
         "משטח הנגן יראה רקע 6 מתוך 576",
         "586ui step target next");
        eq(I18n.artStepTargetText(false,575,false,true),
         "משטח הנגן יראה רקע 576 מתוך 576"
         + " · הווידאו מוצג עכשיו — הרקע ייראה"
         + " כשהווידאו לא מוצג על המשטח",
         "586ui step target video");
        eq(I18n.artStepTargetText(true,5,true,false),
         "משטח הנגן יראה רקע 6 מתוך 576"
         + " · חיסכון סוללה פעיל — הרקע לא מוצג"
         + " כרגע, הבחירה נשמרת",
         "586ui step target battery");
        eq(I18n.artResetLabel(4),
         "איפוס לרקע השיר · 5 מתוך 576",
         "586ui reset label");
        eq(I18n.artResetUnavailable(0),
         "כבר ברקע של השיר","586ui reset already");
        eq(I18n.artResetUnavailable(576),
         "כבר ברקע של השיר","586ui reset already turn");
        eq(I18n.artResetUnavailable(3),"",
         "586ui reset free");
        eq(I18n.artResetTargetText(4,false,false),
         "יחזור לרקע של השיר · רקע 5 מתוך 576",
         "586ui reset target");
        eq(I18n.artResetTargetText(4,false,true),
         "יחזור לרקע של השיר · רקע 5 מתוך 576"
         + " · הווידאו מוצג עכשיו — הרקע ייראה"
         + " כשהווידאו לא מוצג על המשטח",
         "586ui reset target video");
        // תרגומי EN/AR מלאים, חלק־חלק כמו במסך
        String[] tr586={"▣ איכות ורקע",
         "איכות תמונת השיר",
         "רקע אמנות מקורי · 2560×1440",
         "מקסימלית — maxres, ואם אין sd ואז hq",
         "מאוזנת — sd, ואם אין hq",
         "חסכונית — hq, ואם אין mq",
         "זה הרקע של השיר",
         "מוסט מהרקע של השיר, חל על כל השירים",
         "כבר ברקע של השיר","כבר נבחר",
         "לא זמין כרגע","סגור"};
        for(String s586:tr586){
         ok(!I18n.tr(s586,"en").equals(s586)
          &&noHebrew(I18n.tr(s586,"en")),
          "586ui en "+s586);
         ok(!I18n.tr(s586,"ar").equals(s586)
          &&noHebrew(I18n.tr(s586,"ar")),
          "586ui ar "+s586);
        }
        // וגם מחרוזות מורכבות שלמות כמו שהן מוצגות
        String[] composed586={
         I18n.imageArtTileLabel(0,4),
         I18n.imageArtTileLabel(1,575),
         I18n.imageArtTileLabel(2,0),
         I18n.imageArtTileDisplay(0,4),
         I18n.imageArtTileDisplay(1,575),
         I18n.imageArtTileDisplay(2,0),
         I18n.artBackgroundText(4),
         I18n.imageArtStateText(0,4,0,
          false,false,false),
         I18n.imageArtStateText(1,575,3,
          false,false,false),
         I18n.imageArtStateText(0,4,0,
          true,false,false),
         I18n.imageArtStateText(0,4,0,
          false,true,false),
         I18n.imageArtStateText(0,4,0,
          false,false,true),
         I18n.imageArtStateText(0,4,0,
          false,true,true),
         I18n.imageQualityOptionTarget(0,false,false),
         I18n.imageQualityOptionTarget(2,true,false),
         I18n.artVisibilityNote(true,false),
         I18n.artVisibilityNote(false,true),
         I18n.artStepLabel(true,5),
         I18n.artStepLabel(false,575),
         I18n.artStepTargetText(true,5,false,false),
         I18n.artStepTargetText(false,575,false,true),
         I18n.artStepTargetText(true,5,true,false),
         I18n.artResetLabel(4),
         I18n.artResetTargetText(4,false,false),
         I18n.artResetTargetText(4,false,true)};
        for(String t586:composed586){
         // כמו במסך: חלק־חלק על " · " וגם שלם
         StringBuilder en586=new StringBuilder();
         StringBuilder ar586=new StringBuilder();
         for(String part586:t586.split(" · ")){
          if(en586.length()>0)en586.append(" · ");
          if(ar586.length()>0)ar586.append(" · ");
          en586.append(I18n.tr(part586,"en"));
          ar586.append(I18n.tr(part586,"ar"));
         }
         ok(noHebrew(en586.toString()),
          "586ui composed en "+t586);
         ok(noHebrew(ar586.toString()),
          "586ui composed ar "+t586);
         ok(noHebrew(I18n.tr(t586,"en")),
          "586ui whole en "+t586);
         ok(noHebrew(I18n.tr(t586,"ar")),
          "586ui whole ar "+t586);
        }
        // אריח בקבוצת שיר והגדרות כמו שני קודמיו,
        // והתפריט נשאר פתוח מתחת לדיאלוג בכל מצב
        int[][] states586={{0,4},{1,575},{2,0}};
        for(int[] st586:states586){
         String label586=I18n.imageArtTileLabel(
          st586[0],st586[1]);
         eq(Logic.playerMenuGroup(label586),5,
          "586ui tile group "+st586[0]+"/"+st586[1]);
         ok(Logic.playerMenuStaysOpen(label586),
          "586ui menu stays "+st586[0]+"/"+st586[1]);
        }
        // המסך באמת מחובר: אריח חי אחד ברגיל בלבד,
        // דיאלוג דק 48dp, בלי שני הסיבובים העיוורים
        try{
            String main586=new String(
             java.nio.file.Files.readAllBytes(
              java.nio.file.Paths.get(
               "src/com/shirarabic/app/MainActivity.java")),
              java.nio.charset.StandardCharsets.UTF_8);
            String[] uses586={
             "private void showImageArtDialog()",
             "private String imageArtMenuLabel()",
             "labels.add(imageArtMenuLabel());",
             "actions.add(() -> showImageArtDialog());",
             "I18n.imageArtTileDisplay(",
             "I18n.imageArtStateText(",
             "I18n.imageQualityOptionTarget(",
             "I18n.artStepTargetText(",
             "I18n.artResetTargetText(",
             "addActionRow(box, qualityBtns[0], qualityBtns[1],",
             "addActionRow(box, prevBtn, nextBtn);",
             "addActionRow(box, resetBtn);",
             "store.setImageQuality(option);",
             "store.setArtShift(I18n.artShiftStepped(",
             "store.setArtShift(0);",
             "uiHandler.postDelayed(tick, 500);",
             "uiHandler.removeCallbacks(tick);",
             "artDlg.setOnDismissListener(d -> {",
             "label.contains(\"איכות ורקע:\")"};
            for(String u586:uses586)
                ok(main586.contains(u586),"586ui use "+u586);
            ok(!main586.contains("nextImageQuality"),
             "586ui blind quality cycle gone");
            ok(!main586.contains("ART_QUALITY_LABEL"),
             "586ui blind art tile gone");
            ok(!main586.contains("imageQualityLabel("),
             "586ui blind quality tile gone");
            ok(!main586.contains(
             "store.setArtShift(store.artShift() + 1)"),
             "586ui blind art step gone");
            int from586=main586.indexOf(
             "private void showImageArtDialog()");
            int to586=main586.indexOf(
             "private void showTranslitNikudDialog()",
             from586);
            if(to586<0)to586=main586.indexOf(
             "private void askSleepTimer()",from586);
            String body586=from586>=0&&to586>from586
             ?main586.substring(from586,to586):"";
            ok(!body586.isEmpty()
             &&body586.contains(
                 "if (!videoUnlocked || currentSong == null)")
             &&body586.contains("dp(48)")
             &&body586.contains("setContentDescription")
             &&body586.contains(
                 "ACCESSIBILITY_LIVE_REGION_POLITE")
             &&body586.contains("effectiveFontPercent()")
             &&body586.contains("unavailableTextAlpha()")
             &&body586.contains("setSelectedState")
             &&body586.contains("addActionRow")
             &&body586.contains("showPlayer()")
             &&body586.contains("refreshPlayerMenuInPlace()")
             &&body586.contains("videoShowing")
             &&body586.contains("store.batterySaver()")
             &&body586.contains("store.dataSaver()")
             &&!body586.contains("guestBlocked")
             &&!body586.contains("רומנטי"),
             "586ui dialog 48dp regular only guest ok");
        }catch(Exception e586){
            ok(false,"586ui read main "+e586);
        }
        return TestMain.passed-before586;
    }
}
