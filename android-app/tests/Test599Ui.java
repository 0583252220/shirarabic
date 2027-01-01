package com.shirarabic.app;
import java.util.*;
// UI חלון צף: קודם אריח עיוור אחד בתפריט
// הנגן התחלף לפי מצב בלי לומר לפני ההקשה
// מה יקרה — בכשר הקשה הוציאה להגדרות
// ההרשאה בלי אזהרה, בפעיל לא נאמר שהקשה
// סוגרת, וברגיל נגן צף נכשל רק אחרי
// ההקשה ותעתיק צף לא היה זמין. עכשיו
// אריח חי אחד ודיאלוג דק אחד עם מצב,
// תצוגת שיר ושורה ויעד כן לפני כל הקשה.
final class Test599Ui {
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
    }

    static int run(){
        int before599=TestMain.passed;
        // אריח חי אחד: תעתיק, נגן ברגיל, הרשאה
        eq(I18n.floatTileLabel(false,true,false,true),
         "⧉ חלון צף: תעתיק צף כבוי",
         "599ui tile kosher off");
        eq(I18n.floatTileLabel(false,true,true,false),
         "⧉ חלון צף: תעתיק צף פעיל ✓",
         "599ui tile kosher on");
        eq(I18n.floatTileLabel(false,true,false,false),
         "⧉ חלון צף: תעתיק צף כבוי"
         +" · צריך הרשאת הצגה מעל אפליקציות",
         "599ui tile kosher no permission");
        eq(I18n.floatTileLabel(true,true,false,true),
         "⧉ חלון צף: תעתיק צף כבוי"
         +" · נגן צף זמין",
         "599ui tile regular");
        eq(I18n.floatTileLabel(true,false,true,true),
         "⧉ חלון צף: תעתיק צף פעיל ✓"
         +" · נגן צף לא נתמך במכשיר",
         "599ui tile regular unsupported");
        eq(I18n.floatTileDisplay(false,true,false),
         "⧉ צף: פעיל ✓","599ui display on");
        eq(I18n.floatTileDisplay(false,false,false),
         "⧉ צף: צריך הרשאה",
         "599ui display permission");
        eq(I18n.floatTileDisplay(true,false,true),
         "⧉ צף: נגן ותעתיק",
         "599ui display regular");
        eq(I18n.floatTileDisplay(false,false,true),
         "⧉ צף: כבוי","599ui display kosher off");
        // מצב כן בראש הדיאלוג
        eq(I18n.floatStateText(false,true,false,true,
            true,false),
         "תעתיק צף כבוי"
         +" · הרשאת הצגה מעל אפליקציות מאושרת"
         +" · השיר מתנגן עכשיו",
         "599ui state kosher");
        eq(I18n.floatStateText(true,false,true,false,
            false,true),
         "תעתיק צף פעיל עכשיו"
         +" · אין עדיין הרשאת הצגה מעל אפליקציות"
         +" · המכשיר לא תומך בנגן צף"
         +" · השיר מושהה כרגע"
         +" · באורח חלון צף עובד",
         "599ui state regular guest");
        // כותרות וכפתורים עם מצב אמיתי
        eq(I18n.floatOptionLabel(I18n.FLOAT_PIP,
            false,true),
         "נגן צף — הנגן בחלון קטן"
         +" מעל אפליקציות אחרות",
         "599ui label pip");
        eq(I18n.floatOptionLabel(I18n.FLOAT_TRANSLIT,
            false,true),
         "תעתיק צף — השורה הנוכחית"
         +" מעל אפליקציות אחרות",
         "599ui label translit off");
        eq(I18n.floatOptionLabel(I18n.FLOAT_TRANSLIT,
            true,true),
         "סגור תעתיק צף — החלון ייעלם",
         "599ui label translit on");
        eq(I18n.floatOptionLabel(
            I18n.FLOAT_PERMISSION,false,false),
         "הרשאת הצגה מעל אפליקציות"
         +" — אישור בהגדרות המכשיר",
         "599ui label permission needed");
        eq(I18n.floatOptionLabel(
            I18n.FLOAT_PERMISSION,false,true),
         "הרשאת הצגה מעל אפליקציות"
         +" — כבר מאושרת",
         "599ui label permission granted");
        eq(I18n.floatButtonLabel(I18n.FLOAT_PIP,
            false,true),
         "⧉ פתח נגן צף","599ui button pip");
        eq(I18n.floatButtonLabel(I18n.FLOAT_TRANSLIT,
            false,true),
         "⧉ הפעל תעתיק צף",
         "599ui button translit off");
        eq(I18n.floatButtonLabel(I18n.FLOAT_TRANSLIT,
            true,true),
         "⧉ סגור תעתיק צף ✓",
         "599ui button translit on");
        eq(I18n.floatButtonLabel(
            I18n.FLOAT_PERMISSION,false,false),
         "פתח הגדרות הרשאה",
         "599ui button permission needed");
        eq(I18n.floatButtonLabel(
            I18n.FLOAT_PERMISSION,false,true),
         "הרשאה מאושרת ✓",
         "599ui button permission granted");
        // סיבה כנה לפני הקשה
        eq(I18n.floatOptionUnavailable(I18n.FLOAT_PIP,
            false,true,false,true,false),
         "במצב כשר אין נגן צף, אפשר תעתיק צף",
         "599ui pip kosher");
        eq(I18n.floatOptionUnavailable(I18n.FLOAT_PIP,
            true,false,false,true,false),
         "המכשיר לא תומך בנגן צף",
         "599ui pip unsupported");
        eq(I18n.floatOptionUnavailable(I18n.FLOAT_PIP,
            true,true,false,true,true),
         "בקובץ מקומי אין נגן צף, אפשר תעתיק צף",
         "599ui pip local");
        eq(I18n.floatOptionUnavailable(I18n.FLOAT_PIP,
            true,true,false,true,false),
         "","599ui pip available");
        eq(I18n.floatOptionUnavailable(
            I18n.FLOAT_TRANSLIT,
            false,true,false,false,false),
         "צריך קודם הרשאת הצגה מעל אפליקציות",
         "599ui translit no permission");
        eq(I18n.floatOptionUnavailable(
            I18n.FLOAT_TRANSLIT,
            false,true,true,false,false),
         "","599ui translit close always");
        eq(I18n.floatOptionUnavailable(
            I18n.FLOAT_TRANSLIT,
            true,true,false,true,false),
         "","599ui translit regular available");
        eq(I18n.floatOptionUnavailable(
            I18n.FLOAT_PERMISSION,
            false,true,false,true,false),
         "ההרשאה כבר מאושרת, אין מה לאשר",
         "599ui permission granted");
        eq(I18n.floatOptionUnavailable(
            I18n.FLOAT_PERMISSION,
            false,true,false,false,false),
         "","599ui permission available");
        // יעד כן לפני הקשה לכל דרך
        eq(I18n.floatOptionTarget(I18n.FLOAT_PIP,
            true,true,false,true,false),
         "הנגן יעבור לחלון קטן מעל"
         +" אפליקציות אחרות"
         +" · השיר ממשיך"
         +" · אפשר לחזור לכאן מהחלון הצף"
         +" · הדיאלוג והתפריט ייסגרו",
         "599ui target pip");
        eq(I18n.floatOptionTarget(I18n.FLOAT_TRANSLIT,
            false,true,false,true,false),
         "ייפתח חלון קטן עם השורה הנוכחית"
         +" מעל אפליקציות אחרות"
         +" · אפשר לגרור אותו"
         +" · ✕ עליו סוגר אותו"
         +" · הדיאלוג נשאר פתוח",
         "599ui target translit on");
        eq(I18n.floatOptionTarget(I18n.FLOAT_TRANSLIT,
            false,true,true,true,false),
         "החלון הצף ייסגר"
         +" · השיר ממשיך"
         +" · הדיאלוג נשאר פתוח",
         "599ui target translit off");
        eq(I18n.floatOptionTarget(
            I18n.FLOAT_PERMISSION,
            false,true,false,false,false),
         "ייפתח מסך ההרשאה בהגדרות המכשיר"
         +" · האפליקציה תישאר מאחור"
         +" · אחרי האישור חוזרים לכאן"
         +" ומפעילים תעתיק צף",
         "599ui target permission");
        eq(I18n.floatOptionTarget(I18n.FLOAT_PIP,
            false,true,false,true,false),
         "במצב כשר אין נגן צף, אפשר תעתיק צף"
         +" · אפשר לבחור דרך אחרת",
         "599ui target unavailable pip");
        eq(I18n.floatOptionTarget(
            I18n.FLOAT_TRANSLIT,
            false,true,false,false,false),
         "צריך קודם הרשאת הצגה מעל אפליקציות"
         +" · אפשר לבחור דרך אחרת",
         "599ui target unavailable translit");
        // קבוצה והישארות בתפריט
        eq(Logic.playerMenuGroup(
            I18n.floatTileLabel(false,true,false,false)),
         3,"599ui group kosher");
        eq(Logic.playerMenuGroup(
            I18n.floatTileLabel(true,true,true,true)),
         3,"599ui group regular");
        ok(Logic.playerMenuStaysOpen(
            I18n.floatTileLabel(false,true,false,true)),
         "599ui menu stays open");
        // EN/AR מלא וכשר נקי בכל משטח
        String[] surfaces={
         I18n.floatTileLabel(false,true,false,true),
         I18n.floatTileLabel(false,true,true,false),
         I18n.floatTileLabel(false,true,false,false),
         I18n.floatTileLabel(true,true,false,true),
         I18n.floatTileLabel(true,false,true,true),
         I18n.floatTileDisplay(false,true,false),
         I18n.floatTileDisplay(false,false,false),
         I18n.floatTileDisplay(true,false,true),
         I18n.floatTileDisplay(false,false,true),
         I18n.floatStateText(false,true,false,true,
          true,false),
         I18n.floatStateText(true,false,true,false,
          false,true),
         I18n.floatStateText(true,true,false,true,
          true,true),
        };
        for(int i=0;i<surfaces.length;i++)
            clean(surfaces[i],"599ui surface "+i);
        int[] kinds={I18n.FLOAT_PIP,
         I18n.FLOAT_TRANSLIT,I18n.FLOAT_PERMISSION};
        for(int kind:kinds){
            clean(I18n.floatOptionLabel(kind,false,false),
             "599ui label clean "+kind);
            clean(I18n.floatOptionLabel(kind,true,true),
             "599ui label on clean "+kind);
            clean(I18n.floatButtonLabel(kind,false,false),
             "599ui button clean "+kind);
            clean(I18n.floatButtonLabel(kind,true,true),
             "599ui button on clean "+kind);
            clean(I18n.floatOptionTarget(kind,
             true,true,false,true,false),
             "599ui target clean "+kind);
            clean(I18n.floatOptionTarget(kind,
             false,true,true,false,false),
             "599ui target kosher clean "+kind);
            clean(I18n.floatOptionTarget(kind,
             true,false,false,false,true),
             "599ui target empty clean "+kind);
            String why=I18n.floatOptionUnavailable(
             kind,false,false,false,false,true);
            if(!why.isEmpty())
                clean(why,"599ui why clean "+kind);
        }
        clean("⧉ חלון צף","599ui title");
        clean("דרכי החלון הצף","599ui ways head");
        clean("החלון הצף עכשיו","599ui preview head");
        // תווית אריח ומצב שלמים מתורגמים גם בלי פירוק
        ok(noHebrew(I18n.tr(
         I18n.floatTileLabel(false,true,false,false),
         "en")),"599ui tile whole en: "+I18n.tr(
         I18n.floatTileLabel(false,true,false,false),
         "en"));
        ok(noHebrew(I18n.tr(
         I18n.floatTileLabel(true,false,true,true),
         "ar")),"599ui tile whole ar: "+I18n.tr(
         I18n.floatTileLabel(true,false,true,true),
         "ar"));
        ok(noHebrew(I18n.tr(
         I18n.floatStateText(true,false,true,false,
          false,true),"en")),
         "599ui state whole en");
        ok(noHebrew(I18n.tr(
         I18n.floatStateText(false,true,false,false,
          true,true),"ar")),
         "599ui state whole ar");
        return TestMain.passed-before599;
    }
}
