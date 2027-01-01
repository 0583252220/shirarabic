package com.shirarabic.app;
import java.util.*;
// UI תעתיק וניקוד: קודם שני אריחים נפרדים בלי
// הסבר לפני הקשה — „הסתר תעתיק לתרגול“ אמר פעולה
// ולא מצב ולא מה ההסתרה ממסכת בכל המשטחים, ו„ניקוד
// בתעתיק“ בכבוי לא אמר כבוי ובהסתרת־תרגול התהפך
// בלי שום שינוי נראה בנגן. עכשיו אריח חי אחד
// ודיאלוג דק עם בחירה ישירה, תצוגה מהשורה ויעד כן
// לפני כל הקשה. כשר ורגיל אותו דיאלוג נקי.
final class Test587Ui {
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
        int before587=TestMain.passed;
        // ערכים קצרים כנים לשני המצבים
        eq(I18n.translitShownValueText(false),"מוצג",
         "587ui shown value");
        eq(I18n.translitShownValueText(true),
         "מוסתר לתרגול","587ui hidden value");
        eq(I18n.nikudValueText(true),"פעיל",
         "587ui nikud on value");
        eq(I18n.nikudValueText(false),"כבוי",
         "587ui nikud off value");
        // אריח חי אחד: שני המצבים לפני ההקשה,
        // בכל ארבעת הצירופים
        eq(I18n.translitNikudTileLabel(false,true),
         "תעתיק וניקוד: מוצג · ניקוד פעיל",
         "587ui tile shown on");
        eq(I18n.translitNikudTileLabel(false,false),
         "תעתיק וניקוד: מוצג · ניקוד כבוי",
         "587ui tile shown off");
        eq(I18n.translitNikudTileLabel(true,true),
         "תעתיק וניקוד: מוסתר לתרגול · ניקוד פעיל",
         "587ui tile hidden on");
        eq(I18n.translitNikudTileLabel(true,false),
         "תעתיק וניקוד: מוסתר לתרגול · ניקוד כבוי",
         "587ui tile hidden off");
        eq(I18n.translitNikudTileDisplay(false,true),
         "א מוצג · ניקוד ✓","587ui display shown on");
        eq(I18n.translitNikudTileDisplay(false,false),
         "א מוצג · ניקוד כבוי",
         "587ui display shown off");
        eq(I18n.translitNikudTileDisplay(true,true),
         "א מוסתר · ניקוד ✓","587ui display hidden on");
        eq(I18n.translitNikudTileDisplay(true,false),
         "א מוסתר · ניקוד כבוי",
         "587ui display hidden off");
        // מצב כן בראש הדיאלוג, כולל הסתרה/בלי מילים/
        // שכבה כבויה — בלי הבטחה מדומה
        eq(I18n.translitNikudStateText(false,true,
          true,true),
         "תעתיק: מוצג · ניקוד: פעיל",
         "587ui state shown on");
        eq(I18n.translitNikudStateText(false,false,
          true,true),
         "תעתיק: מוצג · ניקוד: כבוי",
         "587ui state shown off");
        eq(I18n.translitNikudStateText(true,true,
          true,true),
         "תעתיק: מוסתר לתרגול · ניקוד: פעיל"
         + " — נשמר, ייראה כשהתעתיק יוצג",
         "587ui state hidden on saved");
        eq(I18n.translitNikudStateText(true,false,
          true,true),
         "תעתיק: מוסתר לתרגול · ניקוד: כבוי"
         + " — נשמר, בלי ניקוד כשהתעתיק יוצג",
         "587ui state hidden off saved");
        eq(I18n.translitNikudStateText(false,true,
          false,true),
         "תעתיק: מוצג · ניקוד: פעיל"
         + " · אין מילים לשיר הזה כרגע"
         + " — הבחירה נשמרת גם לשירים הבאים",
         "587ui state no lines");
        eq(I18n.translitNikudStateText(true,false,
          false,false),
         "תעתיק: מוסתר לתרגול · ניקוד: כבוי"
         + " — נשמר, בלי ניקוד כשהתעתיק יוצג"
         + " · אין מילים לשיר הזה כרגע"
         + " — הבחירה נשמרת גם לשירים הבאים",
         "587ui state hidden no lines");
        eq(I18n.translitNikudStateText(false,true,
          true,false),
         "תעתיק: מוצג · ניקוד: פעיל"
         + " · שכבת התעתיק לא פעילה ברשימת השורות"
         + " — הכיתוב הרץ עדיין מראה את השורה",
         "587ui state layer off shown");
        eq(I18n.translitNikudStateText(true,true,
          true,false),
         "תעתיק: מוסתר לתרגול · ניקוד: פעיל"
         + " — נשמר, ייראה כשהתעתיק יוצג"
         + " · שכבת התעתיק לא פעילה ברשימת השורות",
         "587ui state layer off hidden");
        // אפשרויות עם הסבר כן על השורה עצמה
        eq(I18n.translitOptionLabel(false),
         "מוצג — רואים את התעתיק כפי ששרים",
         "587ui option shown");
        eq(I18n.translitOptionLabel(true),
         "מוסתר לתרגול — השורות ממוסכות,"
         + " בלי ערבית ומשמעות",
         "587ui option hidden");
        eq(I18n.nikudOptionLabel(true),
         "ניקוד פעיל — בסגנון פיוטים, כפי ששרים",
         "587ui option nikud on");
        eq(I18n.nikudOptionLabel(false),
         "ניקוד כבוי — אותיות בלבד,"
         + " בלי סימני ניקוד",
         "587ui option nikud off");
        ok(I18n.translitOptionSelected(true,true)
         &&!I18n.translitOptionSelected(false,true),
         "587ui translit selected");
        ok(I18n.nikudOptionSelected(false,false)
         &&!I18n.nikudOptionSelected(true,false),
         "587ui nikud selected");
        eq(I18n.translitOptionUnavailable(true,true),
         "כבר נבחר","587ui translit already");
        eq(I18n.translitOptionUnavailable(false,true),
         "","587ui translit free");
        eq(I18n.nikudOptionUnavailable(false,false),
         "כבר נבחר","587ui nikud already");
        eq(I18n.nikudOptionUnavailable(true,false),
         "","587ui nikud free");
        // יעד כן לפני הקשה בכל צירוף
        eq(I18n.translitOptionTarget(true,true),
         "השורות ימוסכו גם במיני, בחלון הצף"
         + " ובהתראה — בלי לגלות את התשובה",
         "587ui target hide");
        eq(I18n.translitOptionTarget(true,false),
         I18n.translitOptionTarget(true,true),
         "587ui target hide any nikud");
        eq(I18n.translitOptionTarget(false,true),
         "השורות והכיתוב יראו את התעתיק"
         + " עם ניקוד מיד","587ui target show nikud");
        eq(I18n.translitOptionTarget(false,false),
         "השורות והכיתוב יראו את התעתיק"
         + " בלי ניקוד מיד",
         "587ui target show plain");
        eq(I18n.nikudOptionTarget(true,false),
         "השורות והכיתוב יקבלו ניקוד מיד",
         "587ui target nikud on shown");
        eq(I18n.nikudOptionTarget(false,false),
         "הניקוד יוסר מהשורות ומהכיתוב מיד",
         "587ui target nikud off shown");
        eq(I18n.nikudOptionTarget(true,true),
         "הבחירה נשמרת — הניקוד ייראה"
         + " כשהתעתיק יוצג שוב",
         "587ui target nikud on hidden");
        eq(I18n.nikudOptionTarget(false,true),
         "הבחירה נשמרת — בלי ניקוד"
         + " כשהתעתיק יוצג שוב",
         "587ui target nikud off hidden");
        // בלי אזכור תמונות/וידאו ובלי רומנטי בשום
        // מחרוזת של הדיאלוג — כשר ורגיל אותו נקי
        String[] clean587={
         I18n.translitNikudTileLabel(false,true),
         I18n.translitNikudTileLabel(true,false),
         I18n.translitNikudTileDisplay(true,true),
         I18n.translitNikudStateText(true,true,
          false,false),
         I18n.translitNikudStateText(false,false,
          true,false),
         I18n.translitOptionLabel(true),
         I18n.nikudOptionLabel(true),
         I18n.translitOptionTarget(true,true),
         I18n.nikudOptionTarget(true,true)};
        for(String s587:clean587){
         ok(!s587.contains("תמונ")
          &&!s587.contains("וידאו")
          &&!s587.contains("רומנטי"),
          "587ui clean "+s587);
        }
        // תרגומי EN/AR מלאים, חלק־חלק כמו במסך
        String[] tr587={"א תעתיק וניקוד","תעתיק",
         "ניקוד בתעתיק העברי",
         "תצוגה מקדימה מהשורה הנוכחית",
         "תצוגה מקדימה מהשורה הראשונה",
         "מוצג — רואים את התעתיק כפי ששרים",
         "מוסתר לתרגול — השורות ממוסכות,"
          + " בלי ערבית ומשמעות",
         "ניקוד פעיל — בסגנון פיוטים, כפי ששרים",
         "ניקוד כבוי — אותיות בלבד,"
          + " בלי סימני ניקוד",
         "עוד אין מילים לשיר הזה",
         "שורה מוסתרת לתרגול",
         "כבר נבחר","לא זמין כרגע","סגור"};
        for(String s587:tr587){
         ok(!I18n.tr(s587,"en").equals(s587)
          &&noHebrew(I18n.tr(s587,"en")),
          "587ui en "+s587);
         ok(!I18n.tr(s587,"ar").equals(s587)
          &&noHebrew(I18n.tr(s587,"ar")),
          "587ui ar "+s587);
        }
        // וגם מחרוזות מורכבות שלמות כמו שהן מוצגות
        String[] composed587={
         I18n.translitNikudTileLabel(false,true),
         I18n.translitNikudTileLabel(false,false),
         I18n.translitNikudTileLabel(true,true),
         I18n.translitNikudTileLabel(true,false),
         I18n.translitNikudTileDisplay(false,true),
         I18n.translitNikudTileDisplay(false,false),
         I18n.translitNikudTileDisplay(true,true),
         I18n.translitNikudTileDisplay(true,false),
         I18n.translitNikudStateText(false,true,
          true,true),
         I18n.translitNikudStateText(false,false,
          true,true),
         I18n.translitNikudStateText(true,true,
          true,true),
         I18n.translitNikudStateText(true,false,
          true,true),
         I18n.translitNikudStateText(false,true,
          false,true),
         I18n.translitNikudStateText(true,false,
          false,false),
         I18n.translitNikudStateText(false,true,
          true,false),
         I18n.translitNikudStateText(true,true,
          true,false),
         I18n.translitOptionTarget(true,true),
         I18n.translitOptionTarget(false,true),
         I18n.translitOptionTarget(false,false),
         I18n.nikudOptionTarget(true,false),
         I18n.nikudOptionTarget(false,false),
         I18n.nikudOptionTarget(true,true),
         I18n.nikudOptionTarget(false,true)};
        for(String t587:composed587){
         // כמו במסך: חלק־חלק על " · " וגם שלם
         StringBuilder en587=new StringBuilder();
         StringBuilder ar587=new StringBuilder();
         for(String part587:t587.split(" · ")){
          if(en587.length()>0)en587.append(" · ");
          if(ar587.length()>0)ar587.append(" · ");
          en587.append(I18n.tr(part587,"en"));
          ar587.append(I18n.tr(part587,"ar"));
         }
         ok(noHebrew(en587.toString()),
          "587ui composed en "+t587);
         ok(noHebrew(ar587.toString()),
          "587ui composed ar "+t587);
         ok(noHebrew(I18n.tr(t587,"en")),
          "587ui whole en "+t587);
         ok(noHebrew(I18n.tr(t587,"ar")),
          "587ui whole ar "+t587);
        }
        // אריח בקבוצת תעתיק ומילים, נשאר ישיר בראש
        // התפריט (מפתח „ניקוד“) והתפריט נשאר פתוח
        // מתחת לדיאלוג בכל מצב — בלי שינוי ב־Logic
        boolean[][] states587={{false,true},
         {false,false},{true,true},{true,false}};
        for(boolean[] st587:states587){
         String label587=I18n.translitNikudTileLabel(
          st587[0],st587[1]);
         eq(Logic.playerMenuGroup(label587),2,
          "587ui tile group "+st587[0]+"/"+st587[1]);
         ok(Logic.playerMenuStaysOpen(label587),
          "587ui menu stays "+st587[0]+"/"+st587[1]);
         ok(label587.contains(
          Logic.PLAYER_MENU_DIRECT_KEYS[0]),
          "587ui tile direct "+st587[0]+"/"+st587[1]);
        }
        // המסך באמת מחובר: אריח חי אחד במקום שניים,
        // דיאלוג דק 48dp עם תצוגה ממוסכת בתרגול
        try{
            String main587=new String(
             java.nio.file.Files.readAllBytes(
              java.nio.file.Paths.get(
               "src/com/shirarabic/app/MainActivity.java")),
              java.nio.charset.StandardCharsets.UTF_8);
            String[] uses587={
             "private void showTranslitNikudDialog()",
             "private String translitNikudMenuLabel()",
             "labels.add(translitNikudMenuLabel());",
             "actions.add(() -> showTranslitNikudDialog());",
             "I18n.translitNikudTileDisplay(",
             "I18n.translitNikudStateText(",
             "I18n.translitOptionTarget(",
             "I18n.nikudOptionTarget(",
             "addActionRow(box, translitBtns[0],",
             "addActionRow(box, nikudBtns[0], nikudBtns[1]);",
             "store.setHideTranslitPractice(option);",
             "store.setTranslitNikud(option);",
             "Logic.maskTranslitLine(lineShown)",
             "uiHandler.postDelayed(tick, 500);",
             "uiHandler.removeCallbacks(tick);",
             "translitDlg.setOnDismissListener(d -> {",
             "label.contains(\"תעתיק וניקוד:\")"};
            for(String u587:uses587)
                ok(main587.contains(u587),"587ui use "+u587);
            ok(!main587.contains(
             "labels.add(Logic.nikudLabel("),
             "587ui blind nikud tile gone");
            ok(!main587.contains(
             "? \"הצג תעתיק\" : \"הסתר תעתיק לתרגול\""),
             "587ui blind hide tile gone");
            int from587=main587.indexOf(
             "private void showTranslitNikudDialog()");
            int to587=main587.indexOf(
             "טיימר שינה נגיש באמת",from587);
            String body587=from587>=0&&to587>from587
             ?main587.substring(from587,to587):"";
            ok(!body587.isEmpty()
             &&body587.contains(
                 "if (currentSong == null) return;")
             &&body587.contains("dp(48)")
             &&body587.contains("setContentDescription")
             &&body587.contains(
                 "ACCESSIBILITY_LIVE_REGION_POLITE")
             &&body587.contains("effectiveFontPercent()")
             &&body587.contains("unavailableTextAlpha()")
             &&body587.contains("setSelectedState")
             &&body587.contains("addActionRow")
             &&body587.contains("renderLines()")
             &&body587.contains("updateMiniBar(")
             &&body587.contains(
                 "refreshExternalLineSurfaces()")
             &&body587.contains(
                 "refreshPlayerMenuInPlace()")
             &&body587.contains("שורה מוסתרת לתרגול")
             &&!body587.contains("guestBlocked")
             &&!body587.contains("videoUnlocked")
             &&!body587.contains("תמונ")
             &&!body587.contains("וידאו")
             &&!body587.contains("רומנטי"),
             "587ui dialog 48dp kosher=regular guest ok");
        }catch(Exception e587){
            ok(false,"587ui read main "+e587);
        }
        return TestMain.passed-before587;
    }
}
