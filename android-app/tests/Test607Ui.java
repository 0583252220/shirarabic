package com.shirarabic.app;
import java.util.*;
// UI הוספה לרשימת השמעה: קודם זו הייתה
// רשימת setItems עיוורת („＋ רשימה חדשה“
// ושמות בלבד, בלי כמה שירים בכל רשימה
// ובלי יעד כן לפני הקשה, ובאורח הדיאלוג
// בכלל לא נפתח). עכשיו דיאלוג דק אחד חי
// כמו תפריט הרשימה של 60.6: מצב חי, תצוגת
// שיר וזמר, רשימה חדשה וכל רשימה קיימת
// עם ספירה, ✓ ויעד כן לפני כל הקשה.
final class Test607Ui {
    static void eq(Object g,Object w,String n){TestMain.eq(g,w,n);}
    static void ok(boolean c,String n){TestMain.ok(c,n);}
    static boolean noHebrew(String s){
        String t=s.replace("א ","");
        for(int i=0;i<t.length();i++){
            char c=t.charAt(i);
            if(c>='א'&&c<='ת')return false;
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
    static void clean(String he,String n){
        ok(!he.contains("תמונות")&&!he.contains("וידאו")
         &&!he.contains("רומנטי"),n+" kosher clean");
        ok(noHebrew(joined(he,"en")),n+" en no hebrew: "
         +joined(he,"en"));
        ok(noHebrew(joined(he,"ar")),n+" ar no hebrew: "
         +joined(he,"ar"));
        ok(noHebrew(I18n.tr(he,"en")),n+" en whole: "
         +I18n.tr(he,"en"));
        ok(noHebrew(I18n.tr(he,"ar")),n+" ar whole: "
         +I18n.tr(he,"ar"));
    }

    static int run(){
        int before607=TestMain.passed;
        // חלק רשימות: בכמה השיר נמצא מתוך
        // כמה קיימות, או כן כשאין בכלל
        eq(I18n.addPlListsPart(0,0),
         "עוד אין רשימות","607ui lists none");
        eq(I18n.addPlListsPart(0,1),
         "רשימה אחת לבחירה"
         +" · השיר עוד לא בה",
         "607ui lists one not in");
        eq(I18n.addPlListsPart(0,4),
         "4 רשימות לבחירה"
         +" · השיר עוד לא באף אחת",
         "607ui lists many not in");
        eq(I18n.addPlListsPart(1,1),
         "השיר ברשימה היחידה ✓",
         "607ui lists only in");
        eq(I18n.addPlListsPart(3,3),
         "השיר בכל 3 הרשימות ✓",
         "607ui lists all in");
        eq(I18n.addPlListsPart(2,5),
         "השיר ב־2 מתוך 5 רשימות",
         "607ui lists some in");
        eq(I18n.addPlListsPart(-1,-2),
         "עוד אין רשימות","607ui lists clamped");
        // מצב כן בראש הדיאלוג
        eq(I18n.addPlStateText(2,5,false,true),
         "השיר ב־2 מתוך 5 רשימות",
         "607ui state some");
        eq(I18n.addPlStateText(0,0,false,true),
         "עוד אין רשימות","607ui state none");
        eq(I18n.addPlStateText(1,3,true,true),
         "השיר ב־1 מתוך 3 רשימות"
         +" · באורח רשימות לא נשמרות"
         +" · קריאת המצב עובדת גם באורח",
         "607ui state guest");
        eq(I18n.addPlStateText(0,2,false,false),
         "2 רשימות לבחירה"
         +" · השיר עוד לא באף אחת"
         +" · השיר הזה לא נשמר"
         +" במועדפים וברשימות",
         "607ui state unsavable");
        eq(I18n.addPlStateText(3,3,true,false),
         "השיר בכל 3 הרשימות ✓"
         +" · השיר הזה לא נשמר"
         +" במועדפים וברשימות"
         +" · באורח רשימות לא נשמרות"
         +" · קריאת המצב עובדת גם באורח",
         "607ui state guest unsavable");
        // כותרות עם מצב אמיתי
        eq(I18n.addPlOptionLabel(
            I18n.ADDPL_NEW,false,0,0),
         "＋ רשימה חדשה — הרשימה הראשונה,"
         +" השיר יתווסף אליה",
         "607ui label new first");
        eq(I18n.addPlOptionLabel(
            I18n.ADDPL_NEW,false,0,3),
         "＋ רשימה חדשה — יצירה"
         +" והוספת השיר מיד",
         "607ui label new");
        eq(I18n.addPlOptionLabel(
            I18n.ADDPL_LIST,false,0,3),
         "▤ רשימה — הוספת השיר"
         +" · רשימה ריקה",
         "607ui label list empty");
        eq(I18n.addPlOptionLabel(
            I18n.ADDPL_LIST,false,1,3),
         "▤ רשימה — הוספת השיר"
         +" · שיר אחד ברשימה",
         "607ui label list single");
        eq(I18n.addPlOptionLabel(
            I18n.ADDPL_LIST,true,7,3),
         "▤ רשימה — השיר בפנים ✓"
         +" · 7 שירים ברשימה",
         "607ui label list in");
        // כפתורים עם ✓ וספירה אמיתיים
        eq(I18n.addPlButtonLabel(
            I18n.ADDPL_NEW,"",0,false),
         "＋ רשימה חדשה · השיר יתווסף אליה",
         "607ui button new");
        eq(I18n.addPlButtonLabel(
            I18n.ADDPL_LIST,"Morning",5,false),
         "＋ ״Morning״ · 5 שירים ברשימה"
         +" · הקשה מוסיפה",
         "607ui button list add");
        eq(I18n.addPlButtonLabel(
            I18n.ADDPL_LIST,"Morning",6,true),
         "✓ ״Morning״ · 6 שירים ברשימה"
         +" · כבר בפנים",
         "607ui button list in");
        eq(I18n.addPlButtonLabel(
            I18n.ADDPL_LIST,"Morning",0,false),
         "＋ ״Morning״ · רשימה ריקה"
         +" · הקשה מוסיפה",
         "607ui button list empty");
        eq(I18n.addPlButtonLabel(
            I18n.ADDPL_LIST,null,1,true),
         "✓ ״״ · שיר אחד ברשימה"
         +" · כבר בפנים",
         "607ui button list null name");
        // סיבות כנות לפני הקשה
        eq(I18n.addPlOptionUnavailable(
            I18n.ADDPL_NEW,false,false,true),
         "","607ui why new ok");
        eq(I18n.addPlOptionUnavailable(
            I18n.ADDPL_LIST,false,false,true),
         "","607ui why list ok");
        eq(I18n.addPlOptionUnavailable(
            I18n.ADDPL_LIST,true,false,true),
         "השיר כבר ברשימה הזו",
         "607ui why already in");
        eq(I18n.addPlOptionUnavailable(
            I18n.ADDPL_NEW,false,true,true),
         "במצב אורח רשימות לא נשמרות",
         "607ui why new guest");
        eq(I18n.addPlOptionUnavailable(
            I18n.ADDPL_LIST,true,true,true),
         "במצב אורח רשימות לא נשמרות",
         "607ui why list guest first");
        eq(I18n.addPlOptionUnavailable(
            I18n.ADDPL_LIST,false,false,false),
         "השיר הזה לא נשמר"
         +" במועדפים וברשימות",
         "607ui why unsavable");
        eq(I18n.addPlOptionUnavailable(
            I18n.ADDPL_NEW,false,true,false),
         "במצב אורח רשימות לא נשמרות",
         "607ui why guest before unsavable");
        // יעד כן לפני הקשה
        eq(I18n.addPlOptionTarget(
            I18n.ADDPL_NEW,false,0,0,false,true),
         "ייפתח שם לרשימה הראשונה"
         +" · השיר יתווסף אליה מיד"
         +" · הדיאלוג הזה נשאר פתוח מתחת",
         "607ui target new first");
        eq(I18n.addPlOptionTarget(
            I18n.ADDPL_NEW,false,0,3,false,true),
         "ייפתח שם לרשימה חדשה"
         +" · השיר יתווסף אליה מיד"
         +" · הדיאלוג הזה נשאר פתוח מתחת",
         "607ui target new");
        eq(I18n.addPlOptionTarget(
            I18n.ADDPL_LIST,false,0,3,false,true),
         "השיר יתווסף לרשימה הזו"
         +" · אחרי ההוספה: שיר אחד ברשימה"
         +" · הדיאלוג נשאר פתוח"
         +" ואפשר להוסיף לעוד רשימה",
         "607ui target list empty");
        eq(I18n.addPlOptionTarget(
            I18n.ADDPL_LIST,false,5,3,false,true),
         "השיר יתווסף לרשימה הזו"
         +" · אחרי ההוספה: 6 שירים ברשימה"
         +" · הדיאלוג נשאר פתוח"
         +" ואפשר להוסיף לעוד רשימה",
         "607ui target list add");
        eq(I18n.addPlOptionTarget(
            I18n.ADDPL_LIST,true,6,3,false,true),
         "השיר כבר ברשימה הזו"
         +" · אפשר לבחור רשימה אחרת"
         +" או ליצור חדשה",
         "607ui target already in");
        eq(I18n.addPlOptionTarget(
            I18n.ADDPL_LIST,false,5,3,true,true),
         "במצב אורח רשימות לא נשמרות"
         +" · קריאת המצב עובדת גם באורח",
         "607ui target guest");
        eq(I18n.addPlOptionTarget(
            I18n.ADDPL_NEW,false,0,3,false,false),
         "השיר הזה לא נשמר"
         +" במועדפים וברשימות",
         "607ui target unsavable");
        // יעד מקטע הרשימות הקיימות
        eq(I18n.addPlListsSectionTarget(
            0,0,false,true),
         "עוד אין רשימות קיימות"
         +" · אפשר ליצור אחת למעלה",
         "607ui section none");
        eq(I18n.addPlListsSectionTarget(
            0,0,true,true),
         "עוד אין רשימות קיימות"
         +" · אפשר ליצור אחת למעלה"
         +" · במצב אורח רשימות לא נשמרות",
         "607ui section none guest");
        eq(I18n.addPlListsSectionTarget(
            3,3,false,true),
         "השיר כבר בכל הרשימות"
         +" · אפשר ליצור רשימה חדשה למעלה",
         "607ui section all in");
        eq(I18n.addPlListsSectionTarget(
            1,4,false,true),
         "השיר ב־1 מתוך 4 רשימות"
         +" · הקשה על רשימה מוסיפה"
         +" את השיר אליה",
         "607ui section some in");
        eq(I18n.addPlListsSectionTarget(
            0,2,false,false),
         "השיר הזה לא נשמר"
         +" במועדפים וברשימות",
         "607ui section unsavable");
        // EN/AR מלא וכשר נקי בכל משטח
        String[] surfaces={
         I18n.addPlListsPart(0,0),
         I18n.addPlListsPart(0,1),
         I18n.addPlListsPart(0,4),
         I18n.addPlListsPart(1,1),
         I18n.addPlListsPart(3,3),
         I18n.addPlListsPart(2,5),
         I18n.addPlStateText(2,5,false,true),
         I18n.addPlStateText(1,3,true,true),
         I18n.addPlStateText(0,2,false,false),
         "▤ הוסף לרשימה",
         "שם השיר והזמר",
         "דרכים מהשיר",
         "רשימות קיימות",
        };
        for(int i=0;i<surfaces.length;i++)
            clean(surfaces[i],"607ui surface "+i);
        int[] kinds={I18n.ADDPL_NEW,
         I18n.ADDPL_LIST};
        for(int kind:kinds){
            clean(I18n.addPlOptionLabel(
             kind,false,0,0),
             "607ui label first clean "+kind);
            clean(I18n.addPlOptionLabel(
             kind,false,5,3),
             "607ui label add clean "+kind);
            clean(I18n.addPlOptionLabel(
             kind,true,6,3),
             "607ui label in clean "+kind);
            clean(I18n.addPlOptionLabel(
             kind,false,1,1),
             "607ui label single clean "+kind);
            clean(I18n.addPlButtonLabel(
             kind,"Morning",5,false),
             "607ui button add clean "+kind);
            clean(I18n.addPlButtonLabel(
             kind,"Morning",6,true),
             "607ui button in clean "+kind);
            clean(I18n.addPlButtonLabel(
             kind,"Morning",0,false),
             "607ui button empty clean "+kind);
            clean(I18n.addPlOptionTarget(
             kind,false,0,0,false,true),
             "607ui target first clean "+kind);
            clean(I18n.addPlOptionTarget(
             kind,false,5,3,false,true),
             "607ui target add clean "+kind);
            clean(I18n.addPlOptionTarget(
             kind,true,6,3,false,true),
             "607ui target in clean "+kind);
            clean(I18n.addPlOptionTarget(
             kind,false,5,3,true,true),
             "607ui target guest clean "+kind);
            clean(I18n.addPlOptionTarget(
             kind,false,5,3,false,false),
             "607ui target unsavable clean "
             +kind);
            String why=I18n
             .addPlOptionUnavailable(
             kind,true,true,true);
            if(!why.isEmpty())
                clean(why,"607ui why clean "+kind);
            String why2=I18n
             .addPlOptionUnavailable(
             kind,true,false,true);
            if(!why2.isEmpty())
                clean(why2,
                 "607ui why in clean "+kind);
        }
        clean(I18n.addPlListsSectionTarget(
         0,0,false,true),"607ui section clean 0");
        clean(I18n.addPlListsSectionTarget(
         0,0,true,true),"607ui section clean 1");
        clean(I18n.addPlListsSectionTarget(
         3,3,false,true),"607ui section clean 2");
        clean(I18n.addPlListsSectionTarget(
         1,4,false,true),"607ui section clean 3");
        clean(I18n.addPlListsSectionTarget(
         0,2,false,false),
         "607ui section clean 4");
        // מקור: דיאלוג חי אחד, מיקוד חוזר
        // לאריח ⋮, רענון חי, בלי הרשימה
        // העיוורת ובלי חסימת אורח בפתיחה
        try{
            String main607=new String(
             java.nio.file.Files.readAllBytes(
             java.nio.file.Paths.get(
             "src/com/shirarabic/app/MainActivity.java")),
             java.nio.charset.StandardCharsets.UTF_8);
            String[] has607={
             "askAddToPlaylist(song, anchor);",
             "private void askAddToPlaylist(Song song,",
             ".addPlStateText(inCount,",
             ".addPlOptionLabel(",
             ".addPlOptionTarget(",
             ".addPlListsSectionTarget(inCount,",
             ".addPlOptionUnavailable(",
             "store.playlistContains(",
             "store.playlistSize(",
             "store.addToPlaylist(",
             "store.createPlaylist(",
             "songInfoPreviewShown(song,",
             "dlSaveButton(box,",
             "dlSaveButton(listsBox,",
             "dlSaveApply(newBtn, newBtnText, newDesc,",
             "syncIconTooltip(newBtn);",
             "syncIconTooltip(b);",
             "toast(why,",
             "restoreFocus(anchor);",
             "restoreFocus(target);",
             "uiHandler.removeCallbacks(tick);",
             "setMinimumHeight(dp(48));",
             "ACCESSIBILITY_LIVE_REGION_POLITE",
             "preview.setSingleLine(false);",
             "visibleRowRefreshers"};
            for(String u607:has607)
             ok(main607.contains(u607),
              "607ui source "+u607);
            String[] gone607={
             "askAddToPlaylist(song);",
             "items.add(\"＋ רשימה חדשה\")",
             ".setTitle(\"הוסף לפלייליסט\")"};
            for(String u607:gone607)
             ok(!main607.contains(u607),
              "607ui gone "+u607);
            int from607=main607.indexOf(
             "private void askAddToPlaylist");
            int to607=main607.indexOf(
             "private void styleHighlightRow",
             from607);
            String body607=from607>=0&&to607>from607
             ?main607.substring(from607,to607):"";
            ok(!body607.isEmpty()
             &&body607.contains("dp(48)")
             &&body607.contains("setContentDescription")
             &&body607.contains("effectiveFontPercent()")
             &&body607.contains("dlSaveApply(")
             &&body607.contains("store.guestMode()")
             &&body607.contains("Logic.savableSong(")
             &&body607.contains("toast(why,")
             &&body607.contains("restoreFocus(anchor)")
             &&!body607.contains("setItems(")
             &&!body607.contains("guestBlocked()")
             &&!body607.contains("ImageView")
             &&!body607.contains("videoUnlocked")
             &&!body607.contains("\"תמונות\"")
             &&!body607.contains("\"וידאו\"")
             &&!body607.contains("\"רומנטי\""),
             "607ui dialog 48dp clean no images");
        }catch(Exception e607){
            ok(false,"607ui source "+e607);
        }
        return TestMain.passed-before607;
    }
}
