package com.shirarabic.app;
import java.util.*;
// UI מראה הנגן: ארבעה אריחים מפוזרים סובבו/
// התהפכו בעיוורון („א גודל כיתוב: N“ סובב
// 18/22/26/30 וערך מהגדרות 14–34 שאינו ברשימה
// התאפס בשקט ל־22, כיתוב חזק, מצב מיקוד,
// „מצב נגן“ סובב בלי לדעת מה הבא ובלי הסבר).
// עכשיו אריח חי אחד ודיאלוג דק לבחירה ישירה.
final class Test582Ui {
    static void eq(Object g,Object w,String n){TestMain.eq(g,w,n);}
    static void ok(boolean c,String n){TestMain.ok(c,n);}

    static int run(){
        int before582=TestMain.passed;
        // טווח כן כמו Store: מצב 0–2, גודל 14–34
        eq(I18n.playerModeSane(0),0,"582ui mode 0");
        eq(I18n.playerModeSane(1),1,"582ui mode 1");
        eq(I18n.playerModeSane(2),2,"582ui mode 2");
        eq(I18n.playerModeSane(3),0,"582ui mode over");
        eq(I18n.playerModeSane(-1),0,"582ui mode under");
        eq(I18n.captionSizeSane(14),14,"582ui size min");
        eq(I18n.captionSizeSane(34),34,"582ui size max");
        eq(I18n.captionSizeSane(9),14,"582ui size floor");
        eq(I18n.captionSizeSane(99),34,"582ui size cap");
        // אפשרויות הגודל הישנות נשמרות, בסדר עולה;
        // ערך חריג מהגדרות אינו אפשרות אבל כן
        eq(Logic.CAPTION_SIZES.length,4,"582ui choices n");
        for(int i=1;i<Logic.CAPTION_SIZES.length;i++)
            ok(Logic.CAPTION_SIZES[i]
             >Logic.CAPTION_SIZES[i-1],"582ui ascending "+i);
        for(int s:Logic.CAPTION_SIZES)
            ok(I18n.captionSizeIsChoice(s),"582ui choice "+s);
        ok(!I18n.captionSizeIsChoice(20),"582ui custom 20");
        ok(!I18n.captionSizeIsChoice(34),"582ui custom 34");
        ok(!I18n.captionSizeIsChoice(14),"582ui custom 14");
        // אריח חי אחד: מצב וגודל תמיד, חזק/מיקוד
        // רק כשהם באמת פעילים
        eq(I18n.playerLookTileLabel(0,22,false,false),
         "מראה הנגן: רגיל · כיתוב 22","582ui tile plain");
        eq(I18n.playerLookTileLabel(1,26,false,false),
         "מראה הנגן: במה · כיתוב 26","582ui tile stage");
        eq(I18n.playerLookTileLabel(2,20,true,true),
         "מראה הנגן: נהיגה · כיתוב 20 · כיתוב חזק"
         + " · מצב מיקוד","582ui tile all on");
        eq(I18n.playerLookTileLabel(0,34,true,false),
         "מראה הנגן: רגיל · כיתוב 34 · כיתוב חזק",
         "582ui tile custom kept");
        eq(I18n.playerLookTileLabel(9,99,false,false),
         "מראה הנגן: רגיל · כיתוב 34","582ui tile sane");
        eq(I18n.playerLookTileDisplay(0,22,false,false),
         "א מראה: רגיל · כיתוב 22","582ui display plain");
        eq(I18n.playerLookTileDisplay(2,20,true,true),
         "א מראה: נהיגה · כיתוב 20 · חזק · מיקוד",
         "582ui display all on");
        // מצב כן בראש הדיאלוג: גם כבויים נאמרים
        eq(I18n.playerLookStateText(0,22,false,false),
         "מראה נוכחי: רגיל · גודל כיתוב 22"
         + " · כיתוב חזק כבוי · מצב מיקוד כבוי",
         "582ui state plain");
        eq(I18n.playerLookStateText(1,20,true,true),
         "מראה נוכחי: במה · גודל כיתוב 20"
         + " · כיתוב חזק פעיל · מצב מיקוד פעיל",
         "582ui state all on");
        // הסבר כן לפני הקשה, רק מה שהקוד עושה:
        // במה תעתיק גדול+מסך דלוק, נהיגה כפתורים
        // גדולים בלי הקלדה/תפריט+מסך דלוק
        eq(I18n.playerModeExplain(0),
         "כיתוב קטן רץ למעלה","582ui explain regular");
        eq(I18n.playerModeExplain(1),
         "תעתיק גדול, המסך נשאר דלוק",
         "582ui explain stage");
        eq(I18n.playerModeExplain(2),
         "כפתורים גדולים, בלי הקלדה ובלי תפריט,"
         + " המסך נשאר דלוק","582ui explain driving");
        eq(I18n.playerModeOptionLabel(1),
         "במה — תעתיק גדול, המסך נשאר דלוק",
         "582ui option stage");
        eq(I18n.playerModeOptionLabel(2),
         "נהיגה — כפתורים גדולים, בלי הקלדה"
         + " ובלי תפריט, המסך נשאר דלוק",
         "582ui option driving");
        // נבחר־בדיוק וסיבה לפני הקשה, מצב וגודל;
        // ערך חריג נבחר כמות שהוא ולא נדרס
        ok(I18n.playerModeSelected(1,1),"582ui mode sel");
        ok(!I18n.playerModeSelected(1,2),"582ui mode other");
        eq(I18n.playerModeUnavailable(1,1),
         "כבר נבחר","582ui mode already");
        eq(I18n.playerModeUnavailable(2,1),"",
         "582ui mode ok");
        ok(I18n.captionSizeSelected(20,20),
         "582ui size custom sel");
        ok(!I18n.captionSizeSelected(22,20),
         "582ui size other");
        eq(I18n.captionSizeUnavailable(34,34),
         "כבר נבחר","582ui size already");
        eq(I18n.captionSizeUnavailable(18,34),"",
         "582ui size ok");
        eq(I18n.captionSizeOptionLabel(26),"26",
         "582ui size label");
        // מתגים עם הסבר כן על השורה
        eq(I18n.strongCaptionOptionLabel(),
         "כיתוב חזק וקריא — לבן על שחור, גם באור חזק",
         "582ui strong label");
        eq(I18n.focusModeOptionLabel(),
         "מצב מיקוד — בלי עומס מול העיניים",
         "582ui focus label");
        // תרגומי EN/AR מלאים, חלק־חלק כמו במסך
        String[] tr582={"א מראה הנגן","מצב נגן",
         "גודל כיתוב","כיתוב חזק פעיל","כיתוב חזק כבוי",
         "מצב מיקוד פעיל","מצב מיקוד כבוי",
         "רגיל — כיתוב קטן רץ למעלה",
         "במה — תעתיק גדול, המסך נשאר דלוק",
         "נהיגה — כפתורים גדולים, בלי הקלדה"
         + " ובלי תפריט, המסך נשאר דלוק",
         "כיתוב חזק וקריא — לבן על שחור, גם באור חזק",
         "מצב מיקוד — בלי עומס מול העיניים",
         "כבר נבחר","לא נבחר","לא זמין כרגע","פעיל",
         "כבוי","תצוגת גודל תעתיק"};
        for(String s582:tr582){
         ok(!I18n.tr(s582,"en").equals(s582),
          "582ui en "+s582);
         ok(!I18n.tr(s582,"ar").equals(s582),
          "582ui ar "+s582);
        }
        String[] tiles582={
         I18n.playerLookTileLabel(0,22,false,false),
         I18n.playerLookTileLabel(1,26,true,false),
         I18n.playerLookTileLabel(2,20,true,true),
         I18n.playerLookTileDisplay(0,22,false,false),
         I18n.playerLookTileDisplay(2,20,true,true),
         I18n.playerLookStateText(0,22,false,false),
         I18n.playerLookStateText(1,20,true,true)};
        for(String t582:tiles582){
         ok(!I18n.tr(t582,"en").contains("מראה")
          &&!I18n.tr(t582,"en").contains("כיתוב")
          &&!I18n.tr(t582,"en").contains("מיקוד")
          &&!I18n.tr(t582,"en").contains("רגיל")
          &&!I18n.tr(t582,"en").contains("במה")
          &&!I18n.tr(t582,"en").contains("נהיגה"),
          "582ui tile en "+t582);
         ok(!I18n.tr(t582,"ar").contains("מראה")
          &&!I18n.tr(t582,"ar").contains("כיתוב")
          &&!I18n.tr(t582,"ar").contains("מיקוד")
          &&!I18n.tr(t582,"ar").contains("רגיל")
          &&!I18n.tr(t582,"ar").contains("במה")
          &&!I18n.tr(t582,"ar").contains("נהיגה"),
          "582ui tile ar "+t582);
        }
        // אריח בקבוצת תעתיק ומילים, התפריט נשאר
        // מתחת לדיאלוג, גם עם חזק/מיקוד פעילים
        eq(Logic.playerMenuGroup(
         I18n.playerLookTileLabel(0,22,false,false)),2,
         "582ui tile group");
        eq(Logic.playerMenuGroup(
         I18n.playerLookTileLabel(2,20,true,true)),2,
         "582ui tile group on");
        ok(Logic.playerMenuStaysOpen(
         I18n.playerLookTileLabel(0,22,false,false)),
         "582ui menu stays");
        ok(Logic.playerMenuStaysOpen(
         I18n.playerLookTileLabel(2,20,true,true)),
         "582ui menu stays on");
        // המסך באמת מחובר: אריח חי אחד, דיאלוג דק
        // 48dp, בלי ארבעת המסובבים העיוורים
        try{
            String main582=new String(
             java.nio.file.Files.readAllBytes(
              java.nio.file.Paths.get(
               "src/com/shirarabic/app/MainActivity.java")),
              java.nio.charset.StandardCharsets.UTF_8);
            String[] uses582={
             "private void showPlayerLookDialog()",
             "private String playerLookMenuLabel()",
             "labels.add(playerLookMenuLabel());",
             "actions.add(() -> showPlayerLookDialog());",
             "I18n.playerLookTileDisplay(",
             "I18n.playerLookStateText(",
             "I18n.playerModeOptionLabel(i)",
             "I18n.playerModeUnavailable(",
             "I18n.captionSizeIsChoice(",
             "I18n.captionSizeUnavailable(",
             "Logic.translitPreviewSp(size)",
             "store.setPlayerMode(m);",
             "store.setTranslitSizeSp(v);",
             "store.setStrongCaption(!store.strongCaption());",
             "focusMode = !focusMode;",
             "addActionRow(box, sizeBtns[at], sizeBtns[at + 1],",
             "addActionRow(box, strongBtn, focusBtn);",
             "setSelectedState(modeBtns[i], selected);",
             "setSelectedState(sizeBtns[i], selected);",
             "setSelectedState(strongBtn, strong);",
             "setSelectedState(focusBtn, focusMode);",
             "lookDlg.setOnDismissListener(d ->"};
            for(String u582:uses582)
                ok(main582.contains(u582),"582ui use "+u582);
            ok(!main582.contains("Logic.nextTranslitSizeSp("),
             "582ui blind size cycle gone");
            ok(!main582.contains("Logic.captionSizeLabel("),
             "582ui blind size tile gone");
            ok(!main582.contains("Logic.strongCaptionLabel("),
             "582ui blind strong tile gone");
            ok(!main582.contains("Logic.focusModeLabel("),
             "582ui blind focus tile gone");
            ok(!main582.contains(
             "labels.add(\"מצב נגן: \""),
             "582ui blind mode tile gone");
            int from582=main582.indexOf(
             "private void showPlayerLookDialog()");
            int to582=main582.indexOf(
             "private String sleepMenuLabel()",from582);
            String body582=from582>=0&&to582>from582
             ?main582.substring(from582,to582):"";
            ok(!body582.isEmpty()
             &&body582.contains("dp(48)")
             &&body582.contains("setContentDescription")
             &&body582.contains("effectiveFontPercent()")
             &&body582.contains("unavailableTextAlpha()")
             &&body582.contains("addActionRow")
             &&body582.contains("showPlayer();")
             &&body582.contains("refreshPlayerMenuInPlace()")
             &&body582.contains("חַבִּיבִּי יָא נוּר עֵינִי")
             &&!body582.contains("ImageView")
             &&!body582.contains("videoUnlocked")
             &&!body582.contains("guestBlocked")
             &&!body582.contains("רומנטי"),
             "582ui dialog 48dp clean no images guest ok");
        }catch(Exception e582){
            ok(false,"582ui read main "+e582);
        }
        return TestMain.passed-before582;
    }
}
