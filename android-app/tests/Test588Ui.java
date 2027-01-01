package com.shirarabic.app;
import java.util.*;
// UI ערבית ומשמעות: קודם שני צ'יפים עיוורים מעל
// השורות („ערבית“/„משמעות“ בלי כבוי, הקשה מהפכת
// בשקט ובהסתרת־תרגול בלי שינוי נראה) ועוד שני
// מתגים מפוזרים בהגדרות, בלי אריח בתפריט הנגן
// ובלי הסבר לפני הקשה — לא נאמר שהערבית נכנסת
// לתיאור קורא המסך, להעתקת שורה ולתרגול שמיעה,
// שהמשמעות נכנסת לתיאור קורא המסך, ושאר המשטחים
// נשארים בתעתיק בלבד. עכשיו צ'יפ חי אחד, אריח חי
// אחד ודיאלוג דק עם בחירה ישירה, תצוגה מהשורה
// ויעד כן לפני כל הקשה. כשר ורגיל אותו דיאלוג נקי.
final class Test588Ui {
    static void eq(Object g,Object w,String n){TestMain.eq(g,w,n);}
    static void ok(boolean c,String n){TestMain.ok(c,n);}
    static boolean noHebrew(String s){
        // אייקון „א“ בתחילת כותרת/אריח נשאר כמו
        // בקבוצת „א תעתיק ומילים“ גם ב־EN/AR
        if(s.startsWith("א "))s=s.substring(2);
        for(int i=0;i<s.length();i++){
            char c=s.charAt(i);
            if(c>='\u05D0'&&c<='\u05EA')return false;
        }
        return true;
    }

    static int run(){
        int before588=TestMain.passed;
        // ערכים קצרים כנים לשני המצבים
        eq(I18n.layerValueText(true),"פעיל",
         "588ui layer on value");
        eq(I18n.layerValueText(false),"כבוי",
         "588ui layer off value");
        // אריח חי אחד: שני המצבים לפני ההקשה,
        // בכל ארבעת הצירופים
        eq(I18n.arabicMeaningTileLabel(true,true),
         "ערבית ומשמעות: ערבית פעיל · משמעות פעיל",
         "588ui tile on on");
        eq(I18n.arabicMeaningTileLabel(true,false),
         "ערבית ומשמעות: ערבית פעיל · משמעות כבוי",
         "588ui tile on off");
        eq(I18n.arabicMeaningTileLabel(false,true),
         "ערבית ומשמעות: ערבית כבוי · משמעות פעיל",
         "588ui tile off on");
        eq(I18n.arabicMeaningTileLabel(false,false),
         "ערבית ומשמעות: ערבית כבוי · משמעות כבוי",
         "588ui tile off off");
        eq(I18n.arabicMeaningTileDisplay(true,true),
         "א ערבית ✓ · משמעות ✓",
         "588ui display on on");
        eq(I18n.arabicMeaningTileDisplay(true,false),
         "א ערבית ✓ · משמעות כבוי",
         "588ui display on off");
        eq(I18n.arabicMeaningTileDisplay(false,true),
         "א ערבית כבוי · משמעות ✓",
         "588ui display off on");
        eq(I18n.arabicMeaningTileDisplay(false,false),
         "א ערבית כבוי · משמעות כבוי",
         "588ui display off off");
        // צ'יפ חי אחד מעל השורות במקום שני עיוורים
        eq(I18n.arabicMeaningChipDisplay(true,false),
         "ערבית ✓ · משמעות כבוי",
         "588ui chip on off");
        eq(I18n.arabicMeaningChipDisplay(false,true),
         "ערבית כבוי · משמעות ✓",
         "588ui chip off on");
        eq(I18n.arabicMeaningChipDisplay(false,false),
         "ערבית כבוי · משמעות כבוי",
         "588ui chip off off");
        // מצב כן בראש הדיאלוג, כולל הסתרה/בלי מילים/
        // כל השכבות כבויות/שכבת תעתיק כבויה וגבול
        // המשטחים — בלי הבטחה מדומה
        String surfaces588=" · הכיתוב, המיני, הצף,"
         + " ההתראה והווידג׳ט בתעתיק בלבד";
        eq(I18n.arabicMeaningStateText(true,false,
          true,false,true),
         "ערבית: פעיל · משמעות: כבוי"+surfaces588,
         "588ui state on off");
        eq(I18n.arabicMeaningStateText(false,true,
          true,false,true),
         "ערבית: כבוי · משמעות: פעיל"+surfaces588,
         "588ui state off on");
        eq(I18n.arabicMeaningStateText(true,true,
          true,true,true),
         "ערבית: פעיל · משמעות: פעיל"
         + " · מוסתר לתרגול כרגע — הבחירה נשמרת,"
         + " תיראה כשהתעתיק יוצג שוב"+surfaces588,
         "588ui state hidden saved");
        eq(I18n.arabicMeaningStateText(true,false,
          false,false,true),
         "ערבית: פעיל · משמעות: כבוי"
         + " · אין מילים לשיר הזה כרגע"
         + " — הבחירה נשמרת גם לשירים הבאים"
         + surfaces588,
         "588ui state no lines");
        eq(I18n.arabicMeaningStateText(false,false,
          false,true,false),
         "ערבית: כבוי · משמעות: כבוי"
         + " · מוסתר לתרגול כרגע — הבחירה נשמרת,"
         + " תיראה כשהתעתיק יוצג שוב"
         + " · אין מילים לשיר הזה כרגע"
         + " — הבחירה נשמרת גם לשירים הבאים"
         + surfaces588,
         "588ui state hidden no lines");
        eq(I18n.arabicMeaningStateText(false,false,
          true,false,false),
         "ערבית: כבוי · משמעות: כבוי"
         + " · כל השכבות כבויות — מוצג תעתיק"
         + surfaces588,
         "588ui state all layers off");
        eq(I18n.arabicMeaningStateText(true,false,
          true,false,false),
         "ערבית: פעיל · משמעות: כבוי"
         + " · שכבת התעתיק לא פעילה ברשימת השורות"
         + surfaces588,
         "588ui state translit layer off");
        // אפשרויות עם הסבר כן על השורה עצמה
        eq(I18n.arabicOptionLabel(true),
         "ערבית פעיל — המילים בערבית מתחת לכל שורה",
         "588ui option arabic on");
        eq(I18n.arabicOptionLabel(false),
         "ערבית כבוי — בלי מילים בערבית מתחת לשורה",
         "588ui option arabic off");
        eq(I18n.meaningOptionLabel(true),
         "משמעות פעיל — פירוש בעברית מתחת לשורה, כשיש",
         "588ui option meaning on");
        eq(I18n.meaningOptionLabel(false),
         "משמעות כבוי — בלי פירוש מתחת לשורה",
         "588ui option meaning off");
        ok(I18n.arabicOptionSelected(true,true)
         &&!I18n.arabicOptionSelected(false,true),
         "588ui arabic selected");
        ok(I18n.meaningOptionSelected(false,false)
         &&!I18n.meaningOptionSelected(true,false),
         "588ui meaning selected");
        eq(I18n.arabicOptionUnavailable(true,true),
         "כבר נבחר","588ui arabic already");
        eq(I18n.arabicOptionUnavailable(false,true),
         "","588ui arabic free");
        eq(I18n.meaningOptionUnavailable(false,false),
         "כבר נבחר","588ui meaning already");
        eq(I18n.meaningOptionUnavailable(true,false),
         "","588ui meaning free");
        // יעד כן לפני הקשה בכל צירוף, כולל הסתרה
        eq(I18n.arabicOptionTarget(true,false),
         "הערבית תופיע מיד מתחת לשורות ובתיאור"
         + " קורא המסך, ותיכלל בהעתקת שורה"
         + " ובתרגול שמיעה",
         "588ui target arabic on");
        eq(I18n.arabicOptionTarget(false,false),
         "הערבית תוסר מיד מהשורות ומתיאור"
         + " קורא המסך, ולא תיכלל בהעתקת שורה"
         + " ובתרגול שמיעה",
         "588ui target arabic off");
        eq(I18n.arabicOptionTarget(true,true),
         "הבחירה נשמרת — הערבית תיראה מתחת"
         + " לשורות כשהתעתיק יוצג שוב",
         "588ui target arabic on hidden");
        eq(I18n.arabicOptionTarget(false,true),
         "הבחירה נשמרת — בלי ערבית מתחת"
         + " לשורות כשהתעתיק יוצג שוב",
         "588ui target arabic off hidden");
        eq(I18n.meaningOptionTarget(true,false),
         "המשמעות תופיע מיד מתחת לשורות ובתיאור"
         + " קורא המסך",
         "588ui target meaning on");
        eq(I18n.meaningOptionTarget(false,false),
         "המשמעות תוסר מיד מהשורות ומתיאור"
         + " קורא המסך",
         "588ui target meaning off");
        eq(I18n.meaningOptionTarget(true,true),
         "הבחירה נשמרת — המשמעות תיראה מתחת"
         + " לשורות כשהתעתיק יוצג שוב",
         "588ui target meaning on hidden");
        eq(I18n.meaningOptionTarget(false,true),
         "הבחירה נשמרת — בלי משמעות מתחת"
         + " לשורות כשהתעתיק יוצג שוב",
         "588ui target meaning off hidden");
        // בלי אזכור תמונות/וידאו ובלי רומנטי בשום
        // מחרוזת של הדיאלוג — כשר ורגיל אותו נקי
        String[] clean588={
         I18n.arabicMeaningTileLabel(true,false),
         I18n.arabicMeaningTileLabel(false,false),
         I18n.arabicMeaningTileDisplay(false,true),
         I18n.arabicMeaningChipDisplay(true,true),
         I18n.arabicMeaningStateText(true,true,
          false,true,false),
         I18n.arabicMeaningStateText(false,false,
          true,false,false),
         I18n.arabicOptionLabel(true),
         I18n.meaningOptionLabel(true),
         I18n.arabicOptionTarget(true,false),
         I18n.meaningOptionTarget(false,true)};
        for(String s588:clean588){
         ok(!s588.contains("תמונ")
          &&!s588.contains("וידאו")
          &&!s588.contains("רומנטי"),
          "588ui clean "+s588);
        }
        // תרגומי EN/AR מלאים, חלק־חלק כמו במסך
        String[] tr588={"א ערבית ומשמעות","שכבת ערבית",
         "שכבת משמעות",
         "ערבית פעיל — המילים בערבית מתחת לכל שורה",
         "ערבית כבוי — בלי מילים בערבית מתחת לשורה",
         "משמעות פעיל — פירוש בעברית מתחת לשורה, כשיש",
         "משמעות כבוי — בלי פירוש מתחת לשורה",
         "בלי ערבית ובלי משמעות מתחת לשורה",
         "לשורה הזו אין ערבית להציג",
         "תצוגה מקדימה מהשורה הנוכחית",
         "תצוגה מקדימה מהשורה הראשונה",
         "עוד אין מילים לשיר הזה",
         "שורה מוסתרת לתרגול",
         "הקשה פותחת בחירה ישירה",
         "כבר נבחר","לא זמין כרגע","סגור"};
        for(String s588:tr588){
         ok(!I18n.tr(s588,"en").equals(s588)
          &&noHebrew(I18n.tr(s588,"en")),
          "588ui en "+s588);
         ok(!I18n.tr(s588,"ar").equals(s588)
          &&noHebrew(I18n.tr(s588,"ar")),
          "588ui ar "+s588);
        }
        // וגם מחרוזות מורכבות שלמות כמו שהן מוצגות
        String[] composed588={
         I18n.arabicMeaningTileLabel(true,true),
         I18n.arabicMeaningTileLabel(true,false),
         I18n.arabicMeaningTileLabel(false,true),
         I18n.arabicMeaningTileLabel(false,false),
         I18n.arabicMeaningTileDisplay(true,true),
         I18n.arabicMeaningTileDisplay(true,false),
         I18n.arabicMeaningTileDisplay(false,true),
         I18n.arabicMeaningTileDisplay(false,false),
         I18n.arabicMeaningChipDisplay(true,true),
         I18n.arabicMeaningChipDisplay(true,false),
         I18n.arabicMeaningChipDisplay(false,true),
         I18n.arabicMeaningChipDisplay(false,false),
         I18n.arabicMeaningStateText(true,false,
          true,false,true),
         I18n.arabicMeaningStateText(false,true,
          true,false,true),
         I18n.arabicMeaningStateText(true,true,
          true,true,true),
         I18n.arabicMeaningStateText(true,false,
          false,false,true),
         I18n.arabicMeaningStateText(false,false,
          false,true,false),
         I18n.arabicMeaningStateText(false,false,
          true,false,false),
         I18n.arabicMeaningStateText(true,false,
          true,false,false),
         I18n.arabicOptionTarget(true,false),
         I18n.arabicOptionTarget(false,false),
         I18n.arabicOptionTarget(true,true),
         I18n.arabicOptionTarget(false,true),
         I18n.meaningOptionTarget(true,false),
         I18n.meaningOptionTarget(false,false),
         I18n.meaningOptionTarget(true,true),
         I18n.meaningOptionTarget(false,true)};
        for(String t588:composed588){
         // כמו במסך: חלק־חלק על " · " וגם שלם
         StringBuilder en588=new StringBuilder();
         StringBuilder ar588=new StringBuilder();
         for(String part588:t588.split(" · ")){
          if(en588.length()>0)en588.append(" · ");
          if(ar588.length()>0)ar588.append(" · ");
          en588.append(I18n.tr(part588,"en"));
          ar588.append(I18n.tr(part588,"ar"));
         }
         ok(noHebrew(en588.toString()),
          "588ui composed en "+t588);
         ok(noHebrew(ar588.toString()),
          "588ui composed ar "+t588);
         ok(noHebrew(I18n.tr(t588,"en")),
          "588ui whole en "+t588);
         ok(noHebrew(I18n.tr(t588,"ar")),
          "588ui whole ar "+t588);
        }
        // אריח בקבוצת תעתיק ומילים ליד תעתיק־וניקוד
        // (עקיפת playerMenuGroupOf ב־MainActivity,
        // כי Logic לא תופס „ערבית ומשמעות“), לא אריח
        // ישיר בראש התפריט, והתפריט נשאר פתוח מתחת
        // לדיאלוג — בלי שינוי ב־Logic
        eq(Logic.playerMenuGroup("מילון השיר"),2,
         "588ui group anchor is translit group");
        boolean[][] states588={{true,true},
         {true,false},{false,true},{false,false}};
        for(boolean[] st588:states588){
         String label588=I18n.arabicMeaningTileLabel(
          st588[0],st588[1]);
         for(String key588:
             Logic.PLAYER_MENU_DIRECT_KEYS){
          ok(!label588.contains(key588),
           "588ui tile not direct "+key588);
         }
        }
        // המסך באמת מחובר: צ'יפ חי אחד במקום שניים,
        // אריח חי אחד, דיאלוג דק 48dp עם תצוגה
        // מוסתרת בתרגול, מתגי הגדרות על אותו Store
        try{
            String main588=new String(
             java.nio.file.Files.readAllBytes(
              java.nio.file.Paths.get(
               "src/com/shirarabic/app/MainActivity.java")),
              java.nio.charset.StandardCharsets.UTF_8);
            String[] uses588={
             "private void showArabicMeaningDialog()",
             "private String arabicMeaningMenuLabel()",
             "private void refreshArabicMeaningChip()",
             "labels.add(arabicMeaningMenuLabel());",
             "actions.add(() -> showArabicMeaningDialog());",
             "I18n.arabicMeaningTileDisplay(",
             "I18n.arabicMeaningChipDisplay(",
             "I18n.arabicMeaningStateText(",
             "I18n.arabicOptionTarget(",
             "I18n.meaningOptionTarget(",
             "addActionRow(box, arabicBtns[0], arabicBtns[1]);",
             "addActionRow(box, meaningBtns[0], meaningBtns[1]);",
             "store.setShowArabicLayer(option);",
             "store.setShowMeaningLayer(option);",
             "Learn.lineMeaningFull(line.ar)",
             "uiHandler.postDelayed(tick, 500);",
             "uiHandler.removeCallbacks(tick);",
             "layerDlg.setOnDismissListener(d -> {",
             "label.contains(\"ערבית ומשמעות:\")",
             "Button[] layerBtnsUI563 = {layerHe, layerArMean,",
             "switchRow(\"שכבת ערבית בתעתיק\"",
             "switchRow(\"שכבת משמעות בתעתיק\""};
            for(String u588:uses588)
                ok(main588.contains(u588),"588ui use "+u588);
            ok(!main588.contains("Button layerMean"),
             "588ui blind meaning chip gone");
            ok(!main588.contains(
             "store.setShowArabicLayer(!store.showArabicLayer())"),
             "588ui blind arabic flip gone");
            ok(!main588.contains(
             "store.setShowMeaningLayer(!store.showMeaningLayer())"),
             "588ui blind meaning flip gone");
            int from588=main588.indexOf(
             "private void showArabicMeaningDialog()");
            int to588=main588.indexOf(
             "טיימר שינה נגיש באמת",from588);
            String body588=from588>=0&&to588>from588
             ?main588.substring(from588,to588):"";
            ok(!body588.isEmpty()
             &&body588.contains(
                 "if (currentSong == null) return;")
             &&body588.contains("dp(48)")
             &&body588.contains("setContentDescription")
             &&body588.contains(
                 "ACCESSIBILITY_LIVE_REGION_POLITE")
             &&body588.contains("effectiveFontPercent()")
             &&body588.contains("unavailableTextAlpha()")
             &&body588.contains("setSelectedState")
             &&body588.contains("addActionRow")
             &&body588.contains("renderLines()")
             &&body588.contains(
                 "refreshArabicMeaningChip()")
             &&body588.contains(
                 "refreshPlayerMenuInPlace()")
             &&body588.contains("שורה מוסתרת לתרגול")
             &&!body588.contains("guestBlocked")
             &&!body588.contains("videoUnlocked")
             &&!body588.contains("תמונ")
             &&!body588.contains("וידאו")
             &&!body588.contains("רומנטי"),
             "588ui dialog 48dp kosher=regular guest ok");
        }catch(Exception e588){
            ok(false,"588ui read main "+e588);
        }
        return TestMain.passed-before588;
    }
}
