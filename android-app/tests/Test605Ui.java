package com.shirarabic.app;
import java.util.*;
// UI תפריט שורת־תור: קודם ⋮ בשורת התור
// היה עיוור („אפשרויות בתור: שם“) והתפריט
// רשימה קצרה של נגן/הזזה/הסרה בלי מקום
// ומצב חיים, בלי שמור/מועדפים/שיתוף/מידע
// ובלי יעד כן לפני הקשה, וראשון/אחרון
// פשוט נעלמו ממנה. עכשיו אריח ⋮ חי אחד
// ודיאלוג דק אחד עם מקום, יחס לנוכחי ויעד
// כן לפני כל הקשה.
final class Test605Ui {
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
        int before605=TestMain.passed;
        // יחס אמיתי למקום הנוכחי בתור
        eq(I18n.queueRowRelationPart(2,20,2,true,true),
         "מתנגן עכשיו","605ui relation playing");
        eq(I18n.queueRowRelationPart(2,20,2,true,false),
         "השיר הנוכחי, מושהה","605ui relation paused");
        eq(I18n.queueRowRelationPart(3,20,2,false,false),
         "הבא בתור","605ui relation next");
        eq(I18n.queueRowRelationPart(0,20,2,false,true),
         "כבר התנגן","605ui relation played");
        eq(I18n.queueRowRelationPart(9,20,2,false,true),
         "בהמשך התור","605ui relation later");
        eq(I18n.queueRowRelationPart(2,20,2,false,false),
         "מסומן כנוכחי בתור","605ui relation marked");
        eq(I18n.queueRowRelationPart(0,20,-1,false,false),
         "הבא בתור","605ui relation first no current");
        eq(I18n.queueRowRelationPart(-1,19,2,false,true),
         "השיר כבר לא בתור","605ui relation removed");
        // מקום אמיתי, או הוסר והמקום שהיה
        eq(I18n.queueRowPlacePart(2,20,0),
         "מקום בתור 3/20","605ui place");
        eq(I18n.queueRowPlacePart(-1,19,3),
         "הוסר מהתור · היה מקום 3",
         "605ui place removed known");
        eq(I18n.queueRowPlacePart(-1,19,0),
         "השיר כבר לא בתור","605ui place removed");
        // אריח ⋮ חי: מקום ויחס תמיד, ושמור/
        // מועדפים/דירוג כשיש באמת
        eq(I18n.queueRowTileLabel(
            2,20,1,false,true,
            true,false,false,true,3,false),
         "אפשרויות בתור: מקום בתור 3/20"
         +" · הבא בתור · שמור באפליקציה ✓"
         +" · במועדפים ✓ · דירוג ★3",
         "605ui tile next full");
        eq(I18n.queueRowTileLabel(
            4,20,1,false,true,
            false,false,false,false,0,false),
         "אפשרויות בתור: מקום בתור 5/20"
         +" · בהמשך התור",
         "605ui tile plain omits missing");
        eq(I18n.queueRowTileLabel(
            1,20,1,true,true,
            true,true,false,false,0,true),
         "אפשרויות בתור: מקום בתור 2/20"
         +" · מתנגן עכשיו"
         +" · ממתין להשלמת המילים"
         +" · באורח שמירות אישיות לא נשמרות",
         "605ui tile playing pending guest");
        eq(I18n.queueRowTileLabel(
            0,4,2,false,true,
            false,false,true,true,5,false),
         "אפשרויות בתור: מקום בתור 1/4"
         +" · כבר התנגן"
         +" · משלים מילים לאופליין…"
         +" · במועדפים ✓ · דירוג ★5",
         "605ui tile played fetching");
        eq(I18n.queueRowTileLabel(
            0,1,0,true,false,
            false,false,false,false,0,false),
         "אפשרויות בתור: מקום בתור 1/1"
         +" · השיר הנוכחי, מושהה",
         "605ui tile paused single");
        // מצב כן בראש הדיאלוג
        eq(I18n.queueRowStateText(
            "4:32",2,20,1,false,true,
            true,false,false,true,3,false,0),
         "מקום בתור 3/20 · הבא בתור"
         +" · משך 4:32 · שמור באפליקציה ✓"
         +" · במועדפים ✓"
         +" · הדירוג שלך: ★★★☆☆",
         "605ui state full");
        eq(I18n.queueRowStateText(
            "",-1,19,1,false,true,
            false,false,false,false,0,true,3),
         "הוסר מהתור · היה מקום 3"
         +" · משך לא ידוע"
         +" · עוד לא שמור באפליקציה"
         +" · עוד לא במועדפים"
         +" · עוד לא דירגת את השיר הזה"
         +" · באורח שמירות אישיות לא נשמרות"
         +" · תור, ניגון ושיתוף עובדים באורח",
         "605ui state removed guest");
        eq(I18n.queueRowStateText(
            "1:02:03",0,4,2,false,true,
            false,false,false,false,0,false,0),
         "מקום בתור 1/4 · כבר התנגן"
         +" · משך 1:02:03"
         +" · עוד לא שמור באפליקציה"
         +" · עוד לא במועדפים"
         +" · עוד לא דירגת את השיר הזה",
         "605ui state played");
        // כותרות עם מצב ומקום יעד אמיתיים
        eq(I18n.queueRowOptionLabel(
            I18n.QROW_PLAY,4,20,1,false,true,
            true,false,false,false,false,0,"4:32"),
         "▶ נגן עכשיו — קפיצה למקום 5/20 בתור",
         "605ui label play jump");
        eq(I18n.queueRowOptionLabel(
            I18n.QROW_PLAY,1,20,1,true,true,
            true,false,false,false,false,0,"4:32"),
         "▶ נגן עכשיו — כבר מתנגן",
         "605ui label play playing");
        eq(I18n.queueRowOptionLabel(
            I18n.QROW_PLAY,1,20,1,true,false,
            true,false,false,false,false,0,"4:32"),
         "▶ נגן עכשיו — השיר הנוכחי, מושהה",
         "605ui label play paused");
        eq(I18n.queueRowOptionLabel(
            I18n.QROW_PLAY,-1,19,1,false,true,
            true,false,false,false,false,3,"4:32"),
         "▶ נגן עכשיו — השיר כבר לא בתור",
         "605ui label play removed");
        eq(I18n.queueRowOptionLabel(
            I18n.QROW_UP,2,20,1,false,true,
            true,false,false,false,false,0,""),
         "↑ הזז למעלה — למקום 2/20",
         "605ui label up");
        eq(I18n.queueRowOptionLabel(
            I18n.QROW_UP,0,20,1,false,true,
            true,false,false,false,false,0,""),
         "↑ הזז למעלה — כבר ראשון בתור",
         "605ui label up first");
        eq(I18n.queueRowOptionLabel(
            I18n.QROW_DOWN,2,20,1,false,true,
            true,false,false,false,false,0,""),
         "↓ הזז למטה — למקום 4/20",
         "605ui label down");
        eq(I18n.queueRowOptionLabel(
            I18n.QROW_DOWN,19,20,1,false,true,
            true,false,false,false,false,0,""),
         "↓ הזז למטה — כבר אחרון בתור",
         "605ui label down last");
        eq(I18n.queueRowOptionLabel(
            I18n.QROW_TOP,2,20,1,false,true,
            true,false,false,false,false,0,""),
         "⤒ העבר לראש התור — למקום 1/20",
         "605ui label top");
        eq(I18n.queueRowOptionLabel(
            I18n.QROW_BOTTOM,2,20,1,false,true,
            true,false,false,false,false,0,""),
         "⤓ העבר לסוף התור — למקום 20/20",
         "605ui label bottom");
        eq(I18n.queueRowOptionLabel(
            I18n.QROW_REMOVE,2,20,1,false,true,
            true,false,false,false,false,0,""),
         "✕ הסר מהתור — ממקום 3/20",
         "605ui label remove");
        eq(I18n.queueRowOptionLabel(
            I18n.QROW_REMOVE,-1,19,1,false,true,
            true,false,false,false,false,3,""),
         "↩ הוסר מהתור — הקשה מחזירה למקום 3",
         "605ui label restore place");
        eq(I18n.queueRowOptionLabel(
            I18n.QROW_REMOVE,-1,19,1,false,true,
            true,false,false,false,false,0,""),
         "↩ הוסר מהתור — הקשה מחזירה לסוף התור",
         "605ui label restore end");
        eq(I18n.queueRowOptionLabel(
            I18n.QROW_NEXT,4,20,1,false,true,
            true,false,false,false,false,0,""),
         "⏭ נגן הבא — יעבור בתור"
         +" למיד אחרי הנוכחי",
         "605ui label next move");
        eq(I18n.queueRowOptionLabel(
            I18n.QROW_NEXT,2,20,1,false,true,
            true,false,false,false,false,0,""),
         "⏭ נגן הבא — כבר הבא בתור",
         "605ui label next already");
        eq(I18n.queueRowOptionLabel(
            I18n.QROW_NEXT,-1,19,1,false,true,
            true,false,false,false,false,3,""),
         "⏭ נגן הבא — יחזור לתור"
         +" מיד אחרי הנוכחי",
         "605ui label next restore");
        eq(I18n.queueRowOptionLabel(
            I18n.QROW_NEXT,4,20,-1,false,false,
            false,false,false,false,false,0,""),
         "⏭ נגן הבא — יעבור לראש התור",
         "605ui label next no current");
        eq(I18n.queueRowOptionLabel(
            I18n.QROW_SAVE,2,20,1,false,true,
            true,true,false,false,true,0,"4:32"),
         "⬇ שמור ✓ · הסר מהשמורים"
         +" — הקשה מסירה",
         "605ui label save saved");
        eq(I18n.queueRowOptionLabel(
            I18n.QROW_FAV,2,20,1,false,true,
            true,false,false,false,false,0,""),
         "♡ הוסף למועדפים"
         +" — נשמר בספרייה שלך",
         "605ui label fav add");
        eq(I18n.queueRowOptionLabel(
            I18n.QROW_SHARE,2,20,1,false,true,
            true,false,false,false,false,0,""),
         "↗ שתף שיר — שם השיר והקישור",
         "605ui label share");
        eq(I18n.queueRowOptionLabel(
            I18n.QROW_INFO,2,20,1,false,true,
            true,false,false,false,false,0,"4:32"),
         "ⓘ מידע על השיר — משך 4:32",
         "605ui label info");
        // כפתורים עם מקום יעד אמיתי
        eq(I18n.queueRowOptionButtonLabel(
            I18n.QROW_PLAY,2,20,false,false,0),
         "▶ נגן עכשיו · מקום 3/20",
         "605ui button play");
        eq(I18n.queueRowOptionButtonLabel(
            I18n.QROW_UP,2,20,false,false,0),
         "↑ הזז למעלה · למקום 2",
         "605ui button up");
        eq(I18n.queueRowOptionButtonLabel(
            I18n.QROW_UP,0,20,false,false,0),
         "↑ הזז למעלה","605ui button up first");
        eq(I18n.queueRowOptionButtonLabel(
            I18n.QROW_DOWN,2,20,false,false,0),
         "↓ הזז למטה · למקום 4",
         "605ui button down");
        eq(I18n.queueRowOptionButtonLabel(
            I18n.QROW_TOP,2,20,false,false,0),
         "⤒ לראש התור · מקום 1",
         "605ui button top");
        eq(I18n.queueRowOptionButtonLabel(
            I18n.QROW_BOTTOM,2,20,false,false,0),
         "⤓ לסוף התור · מקום 20",
         "605ui button bottom");
        eq(I18n.queueRowOptionButtonLabel(
            I18n.QROW_REMOVE,2,20,false,false,0),
         "✕ הסר מהתור","605ui button remove");
        eq(I18n.queueRowOptionButtonLabel(
            I18n.QROW_REMOVE,-1,19,false,false,3),
         "↩ החזר לתור · מקום 3",
         "605ui button restore");
        eq(I18n.queueRowOptionButtonLabel(
            I18n.QROW_NEXT,2,20,false,false,0),
         "⏭ נגן הבא","605ui button next");
        eq(I18n.queueRowOptionButtonLabel(
            I18n.QROW_SAVE,2,20,true,false,0),
         "⬇ הסר מהשמורים","605ui button save rm");
        eq(I18n.queueRowOptionButtonLabel(
            I18n.QROW_FAV,2,20,false,true,0),
         "♥ הסר מהמועדפים","605ui button fav rm");
        eq(I18n.queueRowOptionButtonLabel(
            I18n.QROW_SHARE,2,20,false,false,0),
         "↗ שתף שיר","605ui button share");
        eq(I18n.queueRowOptionButtonLabel(
            I18n.QROW_INFO,2,20,false,false,0),
         "ⓘ מידע על השיר","605ui button info");
        // סיבה כנה לפני הקשה לכל דרך
        eq(I18n.queueRowOptionUnavailable(
            I18n.QROW_PLAY,4,20,1,false,true,
            false,false,false,true),"",
         "605ui play ok");
        eq(I18n.queueRowOptionUnavailable(
            I18n.QROW_PLAY,1,20,1,true,true,
            false,false,false,true),
         "השיר כבר מתנגן","605ui play playing");
        eq(I18n.queueRowOptionUnavailable(
            I18n.QROW_PLAY,1,20,1,true,false,
            false,false,false,true),"",
         "605ui play paused ok");
        eq(I18n.queueRowOptionUnavailable(
            I18n.QROW_PLAY,-1,19,1,false,true,
            false,false,false,true),
         "השיר כבר לא בתור","605ui play removed");
        eq(I18n.queueRowOptionUnavailable(
            I18n.QROW_UP,0,20,1,false,true,
            false,false,false,true),
         "כבר ראשון בתור","605ui up first");
        eq(I18n.queueRowOptionUnavailable(
            I18n.QROW_TOP,0,20,1,false,true,
            false,false,false,true),
         "כבר ראשון בתור","605ui top first");
        eq(I18n.queueRowOptionUnavailable(
            I18n.QROW_DOWN,19,20,1,false,true,
            false,false,false,true),
         "כבר אחרון בתור","605ui down last");
        eq(I18n.queueRowOptionUnavailable(
            I18n.QROW_BOTTOM,19,20,1,false,true,
            false,false,false,true),
         "כבר אחרון בתור","605ui bottom last");
        eq(I18n.queueRowOptionUnavailable(
            I18n.QROW_DOWN,-1,19,1,false,true,
            false,false,false,true),
         "השיר כבר לא בתור","605ui move removed");
        eq(I18n.queueRowOptionUnavailable(
            I18n.QROW_REMOVE,-1,19,1,false,true,
            false,false,true,true),"",
         "605ui restore guest ok");
        eq(I18n.queueRowOptionUnavailable(
            I18n.QROW_NEXT,2,20,1,false,true,
            false,false,false,true),
         "כבר הבא בתור","605ui next already");
        eq(I18n.queueRowOptionUnavailable(
            I18n.QROW_NEXT,1,20,1,true,false,
            false,false,false,true),
         "זה השיר הנוכחי","605ui next current");
        eq(I18n.queueRowOptionUnavailable(
            I18n.QROW_NEXT,-1,19,1,false,true,
            false,false,true,true),"",
         "605ui next removed guest ok");
        eq(I18n.queueRowOptionUnavailable(
            I18n.QROW_SAVE,2,20,1,false,true,
            false,false,true,true),
         "במצב אורח שמירה לא נשמרת",
         "605ui save guest");
        eq(I18n.queueRowOptionUnavailable(
            I18n.QROW_FAV,2,20,1,false,true,
            false,false,true,true),
         "במצב אורח מועדפים לא נשמרים",
         "605ui fav guest");
        eq(I18n.queueRowOptionUnavailable(
            I18n.QROW_SHARE,2,20,1,false,true,
            false,false,true,false),"",
         "605ui share guest ok");
        eq(I18n.queueRowOptionUnavailable(
            I18n.QROW_INFO,2,20,1,false,true,
            false,false,true,false),"",
         "605ui info guest ok");
        // יעד כן לפני הקשה לכל דרך
        eq(I18n.queueRowOptionTarget(
            I18n.QROW_PLAY,4,20,1,false,true,
            true,false,false,false,0,""),
         "הדיאלוג ייסגר והשיר ייפתח לנגינה"
         +" ממקום 5/20 בתור"
         +" · המקום בתור יעבור לשיר הזה"
         +" · סדר התור לא משתנה",
         "605ui target play jump");
        eq(I18n.queueRowOptionTarget(
            I18n.QROW_PLAY,1,20,1,true,false,
            true,false,false,false,0,""),
         "הדיאלוג ייסגר והשיר הנוכחי ייפתח"
         +" מהמקום שעצר · סדר התור לא משתנה",
         "605ui target play paused");
        eq(I18n.queueRowOptionTarget(
            I18n.QROW_UP,2,20,1,false,true,
            true,false,false,false,0,""),
         "השיר יעבור למקום 2/20 בתור"
         +" · הדיאלוג נשאר פתוח"
         +" ואפשר להחזיר מיד"
         +" · הניגון לא משתנה",
         "605ui target up");
        eq(I18n.queueRowOptionTarget(
            I18n.QROW_BOTTOM,2,20,1,false,true,
            true,false,false,false,0,""),
         "השיר יעבור למקום 20/20 בתור"
         +" · הדיאלוג נשאר פתוח"
         +" ואפשר להחזיר מיד"
         +" · הניגון לא משתנה",
         "605ui target bottom");
        eq(I18n.queueRowOptionTarget(
            I18n.QROW_REMOVE,2,20,1,false,true,
            true,false,false,false,0,""),
         "השיר יוסר מהתור"
         +" · הדיאלוג נשאר פתוח"
         +" ואפשר להחזיר מיד לאותו מקום"
         +" · הניגון לא משתנה",
         "605ui target remove");
        eq(I18n.queueRowOptionTarget(
            I18n.QROW_REMOVE,-1,19,1,false,true,
            true,false,false,false,3,""),
         "השיר יחזור לתור למקום 3"
         +" · הדיאלוג נשאר פתוח"
         +" · הניגון לא משתנה",
         "605ui target restore");
        eq(I18n.queueRowOptionTarget(
            I18n.QROW_NEXT,4,20,1,false,true,
            true,false,false,false,0,""),
         "השיר יעבור בתור למיד אחרי הנוכחי"
         +" · הדיאלוג נשאר פתוח"
         +" · הניגון ממשיך כפי שהוא",
         "605ui target next");
        eq(I18n.queueRowOptionTarget(
            I18n.QROW_NEXT,-1,19,1,false,false,
            true,false,false,false,3,""),
         "השיר יחזור לתור מיד אחרי הנוכחי"
         +" · הדיאלוג נשאר פתוח"
         +" · השיר הנוכחי נשאר מושהה",
         "605ui target next restore paused");
        eq(I18n.queueRowOptionTarget(
            I18n.QROW_SAVE,2,20,1,false,true,
            true,false,false,false,0,""),
         "השיר יישמר באפליקציה"
         +" · המילים והתעתיק יושלמו לשמירה"
         +" בלי אינטרנט"
         +" · הניגון עצמו דורש אינטרנט"
         +" · הדיאלוג נשאר פתוח"
         +" · הניגון לא משתנה",
         "605ui target save add");
        eq(I18n.queueRowOptionTarget(
            I18n.QROW_FAV,2,20,1,false,true,
            true,false,true,false,0,""),
         "השיר יוסר מהמועדפים"
         +" · הדיאלוג נשאר פתוח"
         +" ואפשר להחזיר מיד"
         +" · הניגון לא משתנה",
         "605ui target fav remove");
        eq(I18n.queueRowOptionTarget(
            I18n.QROW_SHARE,2,20,1,false,false,
            true,false,false,true,0,""),
         "הדיאלוג ייסגר וייפתח שיתוף"
         +" · שם השיר והקישור בלבד"
         +" · באורח שיתוף עובד"
         +" · השיר הנוכחי נשאר מושהה",
         "605ui target share guest");
        eq(I18n.queueRowOptionTarget(
            I18n.QROW_INFO,2,20,1,false,true,
            true,false,false,true,0,""),
         "הדיאלוג ייסגר וייפתח מידע על השיר"
         +" · משך, שורות ומקום בתור"
         +" · קריאה בלבד"
         +" · במצב אורח קריאה עובדת"
         +" · הניגון ממשיך כפי שהוא",
         "605ui target info guest");
        eq(I18n.queueRowOptionTarget(
            I18n.QROW_UP,0,20,1,false,true,
            true,false,false,false,0,
            "כבר ראשון בתור"),
         "כבר ראשון בתור · אפשר לבחור דרך אחרת",
         "605ui target unavailable first");
        // EN/AR מלא וכשר נקי בכל משטח
        String[] surfaces={
         I18n.queueRowTileLabel(
          2,20,1,false,true,
          true,false,false,true,3,false),
         I18n.queueRowTileLabel(
          4,20,1,false,true,
          false,false,false,false,0,false),
         I18n.queueRowTileLabel(
          1,20,1,true,true,
          true,true,false,false,0,true),
         I18n.queueRowTileLabel(
          0,4,2,false,true,
          false,false,true,true,5,false),
         I18n.queueRowStateText(
          "4:32",2,20,1,false,true,
          true,false,false,true,3,false,0),
         I18n.queueRowStateText(
          "",-1,19,1,false,true,
          false,false,false,false,0,true,3),
         I18n.queueRowStateText(
          "1:02:03",0,4,2,false,true,
          false,false,false,false,0,false,0),
         "אפשרויות בתור",
         "שם השיר והזמר",
         "דרכים מהתור",
        };
        for(int i=0;i<surfaces.length;i++)
            clean(surfaces[i],"605ui surface "+i);
        int[] kinds={I18n.QROW_PLAY,I18n.QROW_UP,
         I18n.QROW_DOWN,I18n.QROW_TOP,
         I18n.QROW_BOTTOM,I18n.QROW_REMOVE,
         I18n.QROW_NEXT,I18n.QROW_SAVE,
         I18n.QROW_FAV,I18n.QROW_SHARE,
         I18n.QROW_INFO};
        for(int kind:kinds){
            clean(I18n.queueRowOptionLabel(
             kind,2,20,1,false,true,true,
             true,true,false,true,0,"4:32"),
             "605ui label clean "+kind);
            clean(I18n.queueRowOptionLabel(
             kind,0,20,0,true,true,true,
             false,false,true,false,0,""),
             "605ui label first clean "+kind);
            clean(I18n.queueRowOptionLabel(
             kind,19,20,1,false,false,true,
             false,false,false,false,0,""),
             "605ui label last clean "+kind);
            clean(I18n.queueRowOptionLabel(
             kind,-1,19,1,false,false,false,
             false,false,false,false,3,""),
             "605ui label removed clean "+kind);
            clean(I18n.queueRowOptionLabel(
             kind,4,20,-1,false,false,false,
             false,false,false,false,0,""),
             "605ui label no current clean "+kind);
            clean(I18n.queueRowOptionButtonLabel(
             kind,2,20,true,true,0),
             "605ui button clean "+kind);
            clean(I18n.queueRowOptionButtonLabel(
             kind,-1,19,false,false,3),
             "605ui button removed clean "+kind);
            clean(I18n.queueRowOptionButtonLabel(
             kind,0,1,false,false,0),
             "605ui button single clean "+kind);
            clean(I18n.queueRowOptionTarget(
             kind,2,20,1,false,true,true,
             true,true,false,0,""),
             "605ui target clean "+kind);
            clean(I18n.queueRowOptionTarget(
             kind,-1,19,-1,false,false,false,
             false,false,true,0,""),
             "605ui target removed clean "+kind);
            String why=I18n
             .queueRowOptionUnavailable(
             kind,0,1,0,true,true,
             false,true,true,false);
            if(!why.isEmpty()){
                clean(why,"605ui why clean "+kind);
                clean(I18n.queueRowOptionTarget(
                 kind,0,1,0,true,true,true,
                 false,false,true,0,why),
                 "605ui target why clean "+kind);
            }
        }
        // מקור: אריח חי אחד, דיאלוג אחד,
        // מיקוד חוזר לאריח, רענון חי, בלי
        // הרשימה העיוורת של שורת התור
        try{
            String main605=new String(
             java.nio.file.Files.readAllBytes(
             java.nio.file.Paths.get(
             "src/com/shirarabic/app/MainActivity.java")),
             java.nio.charset.StandardCharsets.UTF_8);
            String[] has605={
             "queueRowMenu(s, idx, qMenu)",
             "private void queueRowMenu(Song song,",
             "private int queueRowIndexOf(Song song, int hint)",
             "private String queueRowTileDesc(Song song,",
             "private String queueRowWhyNow(int kind,",
             ".queueRowTileLabel(",
             ".queueRowStateText(",
             ".queueRowOptionTarget(kind,",
             "queueRowWhyNow(kind,",
             "playQueueAt(idx);",
             "Logic.moveQueueItem(",
             ".queueIndexAfterRemove(",
             "enqueueNext(song);",
             "toggleOfflineSong(song);",
             "toggleFavorite(song)",
             "shareBody(Logic.shareCard(",
             "showSongInfo(song);",
             "hideUndoBar();",
             "restoreFocus(anchor);",
             "restoreFocusDesc(content,",
             "renderLibraryBody();",
             "anchor",
             "uiHandler.removeCallbacks(tick);",
             "setMinimumHeight(dp(48));",
             "ACCESSIBILITY_LIVE_REGION_POLITE",
             "preview.setSingleLine(false);",
             "dlSaveButton(box,",
             "toast(why, Toast.LENGTH_LONG);",
             "visibleRowRefreshers.add(qRefresher[0]);",
             "syncIconTooltip(qMenu);",
             "hideTranslitPractice"};
            for(String u605:has605)
             ok(main605.contains(u605),
              "605ui source "+u605);
            ok(main605.indexOf(
             "queueRowMenu(s, idx, qMenu)")
             !=main605.lastIndexOf(
                 "queueRowMenu(s, idx, qMenu)"),
             "605ui tile and long press");
            String[] gone605={
             "אפשרויות בתור: \" + s.titleHe",
             "String[] allActs",
             "Logic.queueMenuActions(idx,"};
            for(String u605:gone605)
             ok(!main605.contains(u605),
              "605ui gone "+u605);
            int from605=main605.indexOf(
             "private int queueRowIndexOf");
            int to605=main605.indexOf(
             "private void playlistMenu",from605);
            String body605=from605>=0&&to605>from605
             ?main605.substring(from605,to605):"";
            ok(!body605.isEmpty()
             &&body605.contains("dp(48)")
             &&body605.contains("setContentDescription")
             &&body605.contains("effectiveFontPercent()")
             &&body605.contains("dlSaveApply(")
             &&body605.contains("store.guestMode()")
             &&body605.contains("Logic.savableSong(song)")
             &&body605.contains("actionOpened[0] = true")
             &&body605.contains("dlgRef[0].dismiss()")
             &&body605.contains("dirty[0] = true")
             &&body605.contains("queueShown = idx + 1")
             &&!body605.contains("setItems(")
             &&!body605.contains("ImageView")
             &&!body605.contains("videoUnlocked")
             &&!body605.contains("\"תמונות\"")
             &&!body605.contains("\"וידאו\"")
             &&!body605.contains("\"רומנטי\""),
             "605ui dialog 48dp clean no images");
        }catch(Exception e605){
            ok(false,"605ui source "+e605);
        }
        return TestMain.passed-before605;
    }
}
