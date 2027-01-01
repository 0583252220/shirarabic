package com.shirarabic.app;
import java.util.*;
// UI תפריט רשימת השמעה בספרייה: קודם ⋮
// בשורת הרשימה היה עיוור („אפשרויות רשימה
// שם“) והתפריט רשימת setItems של נגן
// מעורבב/סדר אחר/שנה שם/שכפל/מזג/מיין
// ושמור/שתף/נקה כפילויות/מחק בלי מצב חי
// ובלי יעד כן לפני הקשה, פריטים מתים
// נעלמו, ובאורח רק סיומת „לא זמין כרגע“.
// עכשיו אריח ⋮ חי אחד ודיאלוג דק אחד עם
// ספירה/סינון, משך כולל, כפילויות,
// פתוחה/סגורה ויעד כן לפני כל הקשה.
final class Test606Ui {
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
        int before606=TestMain.passed;
        // ספירה אמיתית, עם סינון חיפוש כשיש
        eq(I18n.playlistCountPart(10,10,false),
         "10 שירים","606ui count");
        eq(I18n.playlistCountPart(10,3,true),
         "בחיפוש מוצגים 3 מתוך 10 שירים",
         "606ui count filtered");
        eq(I18n.playlistCountPart(0,0,false),
         "הרשימה ריקה","606ui count empty");
        // אריח ⋮ חי: ספירה, משך כולל,
        // כפילויות כשיש, פתוחה/סגורה, אורח
        eq(I18n.playlistTileLabel(
            10,10,"32:10",2,true,false,false),
         "אפשרויות רשימה: 10 שירים"
         +" · משך כולל 32:10 · 2 כפילויות"
         +" · פתוחה",
         "606ui tile full open");
        eq(I18n.playlistTileLabel(
            10,3,"32:10",0,false,true,false),
         "אפשרויות רשימה: בחיפוש מוצגים 3"
         +" מתוך 10 שירים · משך כולל 32:10"
         +" · סגורה",
         "606ui tile filtered closed");
        eq(I18n.playlistTileLabel(
            0,0,"",0,false,false,true),
         "אפשרויות רשימה: הרשימה ריקה"
         +" · סגורה"
         +" · באורח שינויי רשימה לא נשמרים",
         "606ui tile empty guest");
        eq(I18n.playlistTileLabel(
            1,1,"4:32",0,true,false,false),
         "אפשרויות רשימה: 1 שירים"
         +" · משך כולל 4:32 · פתוחה",
         "606ui tile single");
        eq(I18n.playlistTileLabel(
            5,5,"",0,false,false,false),
         "אפשרויות רשימה: 5 שירים · סגורה",
         "606ui tile no duration omits");
        // מצב כן בראש הדיאלוג
        eq(I18n.playlistStateText(
            10,10,"32:10",2,true,false,3,false),
         "10 שירים · משך כולל 32:10"
         +" · 2 כפילויות · פתוחה"
         +" · עוד 3 רשימות",
         "606ui state full");
        eq(I18n.playlistStateText(
            10,0,"",0,false,true,0,true),
         "בחיפוש מוצגים 0 מתוך 10 שירים"
         +" · משך כולל לא ידוע"
         +" · אין כפילויות · סגורה"
         +" · אין רשימה אחרת"
         +" · באורח שינויי רשימה לא נשמרים"
         +" · ניגון ושיתוף עובדים באורח",
         "606ui state filtered empty guest");
        eq(I18n.playlistStateText(
            0,0,"",0,false,false,1,false),
         "הרשימה ריקה · סגורה"
         +" · עוד רשימה אחת",
         "606ui state empty one other");
        eq(I18n.playlistStateText(
            1,1,"4:32",0,true,false,0,false),
         "1 שירים · משך כולל 4:32 · פתוחה"
         +" · אין רשימה אחרת",
         "606ui state single");
        // תצוגה חיה: שם ושיר ראשון/מסוננים
        eq(I18n.playlistPreviewText(
            "Morning","Song A",10,10,false),
         "Morning · שיר ראשון: Song A",
         "606ui preview first");
        eq(I18n.playlistPreviewText(
            "Morning","Song A",10,3,true),
         "Morning · מסוננים: 3 מתוך 10"
         +" · שיר ראשון מהמסוננים: Song A",
         "606ui preview filtered");
        eq(I18n.playlistPreviewText(
            "Morning","",0,0,false),
         "Morning · הרשימה ריקה",
         "606ui preview empty");
        eq(I18n.playlistPreviewText(
            "Morning","",10,0,true),
         "Morning · אין שירים מתאימים"
         +" לחיפוש ברשימה",
         "606ui preview filtered empty");
        // כותרות עם מצב אמיתי
        eq(I18n.playlistOptionLabel(
            I18n.PLIST_PLAY,10,10,10,0,2,1,
            false,"",false,0),
         "⇄ נגן מעורבב — 10 שירים",
         "606ui label play");
        eq(I18n.playlistOptionLabel(
            I18n.PLIST_PLAY,10,3,3,0,2,1,
            true,"",false,0),
         "⇄ נגן מעורבב — 3 מהמסוננים"
         +" מתוך 10 שירים",
         "606ui label play filtered");
        eq(I18n.playlistOptionLabel(
            I18n.PLIST_PLAY,1,1,1,0,0,1,
            false,"",false,0),
         "▶ נגן — שיר יחיד",
         "606ui label play single");
        eq(I18n.playlistOptionLabel(
            I18n.PLIST_PLAY,10,1,1,0,0,1,
            true,"",false,0),
         "▶ נגן — שיר יחיד מהמסוננים",
         "606ui label play single filtered");
        eq(I18n.playlistOptionLabel(
            I18n.PLIST_PLAY,0,0,0,0,0,1,
            false,"",false,0),
         "⇄ נגן מעורבב — הרשימה ריקה",
         "606ui label play empty");
        eq(I18n.playlistOptionLabel(
            I18n.PLIST_PLAY,10,0,0,0,0,1,
            true,"",false,0),
         "⇄ נגן מעורבב — אין שירים"
         +" מתאימים לחיפוש",
         "606ui label play filtered empty");
        eq(I18n.playlistOptionLabel(
            I18n.PLIST_PLAY,3,3,0,0,0,1,
            false,"",false,0),
         "⇄ נגן מעורבב — אין שירים"
         +" שאפשר לנגן מיד",
         "606ui label play unplayable");
        eq(I18n.playlistOptionLabel(
            I18n.PLIST_ORDER,10,10,9,0,2,1,
            false,"",false,0),
         "↕ נגן בסדר אחר… — 9 שירים"
         +" שאפשר לנגן",
         "606ui label order");
        eq(I18n.playlistOptionLabel(
            I18n.PLIST_ORDER,10,3,3,0,2,1,
            true,"",false,0),
         "↕ נגן בסדר אחר… — 3 מהמסוננים"
         +" שאפשר לנגן",
         "606ui label order filtered");
        eq(I18n.playlistOptionLabel(
            I18n.PLIST_ORDER,10,10,1,0,0,1,
            false,"",false,0),
         "↕ נגן בסדר אחר… — שיר יחיד,"
         +" אין סדר אחר",
         "606ui label order single");
        eq(I18n.playlistOptionLabel(
            I18n.PLIST_ORDER,0,0,0,0,0,1,
            false,"",false,0),
         "↕ נגן בסדר אחר… — הרשימה ריקה",
         "606ui label order empty");
        eq(I18n.playlistOptionLabel(
            I18n.PLIST_ORDER,10,0,0,0,0,1,
            true,"",false,0),
         "↕ נגן בסדר אחר… — אין שירים"
         +" מתאימים לחיפוש",
         "606ui label order filtered empty");
        eq(I18n.playlistOptionLabel(
            I18n.PLIST_RENAME,10,10,10,0,2,1,
            false,"",false,0),
         "✎ שנה שם — 10 שירים לא משתנים",
         "606ui label rename");
        eq(I18n.playlistOptionLabel(
            I18n.PLIST_RENAME,0,0,0,0,0,1,
            false,"",false,0),
         "✎ שנה שם — הרשימה ריקה",
         "606ui label rename empty");
        eq(I18n.playlistOptionLabel(
            I18n.PLIST_DUPLICATE,10,10,10,0,2,1,
            false,"",false,0),
         "⧉ שכפל — עותק עם 10 שירים",
         "606ui label duplicate");
        eq(I18n.playlistOptionLabel(
            I18n.PLIST_DUPLICATE,10,10,10,0,3,1,
            false,"Morning copy",false,0),
         "⧉ נוצר ״Morning copy״"
         +" — הקשה מוחקת אותו",
         "606ui label duplicate created");
        eq(I18n.playlistOptionLabel(
            I18n.PLIST_MERGE,10,10,10,0,3,1,
            false,"",false,0),
         "▤ מזג לתוך… — עוד 3 רשימות"
         +" לבחירה",
         "606ui label merge");
        eq(I18n.playlistOptionLabel(
            I18n.PLIST_MERGE,10,10,10,0,1,1,
            false,"",false,0),
         "▤ מזג לתוך… — רשימה אחרת"
         +" אחת לבחירה",
         "606ui label merge one");
        eq(I18n.playlistOptionLabel(
            I18n.PLIST_MERGE,10,10,10,0,0,1,
            false,"",false,0),
         "▤ מזג לתוך… — אין רשימה אחרת",
         "606ui label merge none");
        eq(I18n.playlistOptionLabel(
            I18n.PLIST_SORT,10,10,10,0,2,1,
            false,"",false,0),
         "↕ מיין ושמור — לפי שם,"
         +" כל 10 השירים",
         "606ui label sort name");
        eq(I18n.playlistOptionLabel(
            I18n.PLIST_SORT,10,3,3,0,2,2,
            true,"",false,0),
         "↕ מיין ושמור — מהקצר לארוך,"
         +" כל 10 השירים",
         "606ui label sort short filtered");
        eq(I18n.playlistOptionLabel(
            I18n.PLIST_SORT,10,10,10,0,2,3,
            false,"",false,0),
         "↕ מיין ושמור — מהארוך לקצר,"
         +" כל 10 השירים",
         "606ui label sort long");
        eq(I18n.playlistOptionLabel(
            I18n.PLIST_SORT,10,10,10,0,2,4,
            false,"",false,0),
         "↕ מיין ושמור — לפי ערוץ,"
         +" כל 10 השירים",
         "606ui label sort channel");
        eq(I18n.playlistOptionLabel(
            I18n.PLIST_SORT,10,10,10,0,2,1,
            false,"",true,0),
         "↕ מוין ונשמר — הקשה מחזירה"
         +" את הסדר הקודם",
         "606ui label sort undo");
        eq(I18n.playlistOptionLabel(
            I18n.PLIST_SORT,1,1,1,0,0,1,
            false,"",false,0),
         "↕ מיין ושמור — שיר יחיד,"
         +" אין מה למיין",
         "606ui label sort single");
        eq(I18n.playlistOptionLabel(
            I18n.PLIST_SORT,0,0,0,0,0,1,
            false,"",false,0),
         "↕ מיין ושמור — הרשימה ריקה",
         "606ui label sort empty");
        eq(I18n.playlistOptionLabel(
            I18n.PLIST_SHARE,10,10,10,0,2,1,
            false,"",false,0),
         "↗ שתף — שם הרשימה ו־10 שירים",
         "606ui label share");
        eq(I18n.playlistOptionLabel(
            I18n.PLIST_SHARE,0,0,0,0,0,1,
            false,"",false,0),
         "↗ שתף — הרשימה ריקה",
         "606ui label share empty");
        eq(I18n.playlistOptionLabel(
            I18n.PLIST_DEDUPE,10,10,10,2,2,1,
            false,"",false,0),
         "✂ נקה כפילויות — 2 כפילויות",
         "606ui label dedupe");
        eq(I18n.playlistOptionLabel(
            I18n.PLIST_DEDUPE,10,10,10,0,2,1,
            false,"",false,0),
         "✂ נקה כפילויות — אין כפילויות",
         "606ui label dedupe none");
        eq(I18n.playlistOptionLabel(
            I18n.PLIST_DEDUPE,8,8,8,0,2,1,
            false,"",false,2),
         "✂ הוסרו 2 כפילויות"
         +" — הקשה מחזירה אותן",
         "606ui label dedupe removed");
        eq(I18n.playlistOptionLabel(
            I18n.PLIST_DELETE,10,10,10,0,2,1,
            false,"",false,0),
         "⌫ מחק רשימה — 10 שירים ברשימה",
         "606ui label delete");
        eq(I18n.playlistOptionLabel(
            I18n.PLIST_DELETE,0,0,0,0,0,1,
            false,"",false,0),
         "⌫ מחק רשימה — הרשימה ריקה",
         "606ui label delete empty");
        // כפתורים עם ספירה ומצב היפוך
        eq(I18n.playlistOptionButtonLabel(
            I18n.PLIST_PLAY,10,false,0,"",
            false,0),
         "⇄ נגן מעורבב · 10","606ui button play");
        eq(I18n.playlistOptionButtonLabel(
            I18n.PLIST_PLAY,3,true,0,"",
            false,0),
         "⇄ נגן מעורבב · 3 מהמסוננים",
         "606ui button play filtered");
        eq(I18n.playlistOptionButtonLabel(
            I18n.PLIST_PLAY,1,false,0,"",
            false,0),
         "▶ נגן","606ui button play single");
        eq(I18n.playlistOptionButtonLabel(
            I18n.PLIST_PLAY,0,false,0,"",
            false,0),
         "▶ נגן","606ui button play empty");
        eq(I18n.playlistOptionButtonLabel(
            I18n.PLIST_ORDER,10,false,0,"",
            false,0),
         "↕ נגן בסדר אחר…","606ui button order");
        eq(I18n.playlistOptionButtonLabel(
            I18n.PLIST_RENAME,10,false,0,"",
            false,0),
         "✎ שנה שם","606ui button rename");
        eq(I18n.playlistOptionButtonLabel(
            I18n.PLIST_DUPLICATE,10,false,0,"",
            false,0),
         "⧉ שכפל","606ui button duplicate");
        eq(I18n.playlistOptionButtonLabel(
            I18n.PLIST_DUPLICATE,10,false,0,
            "Morning copy",false,0),
         "⌫ מחק את העותק שנוצר",
         "606ui button duplicate undo");
        eq(I18n.playlistOptionButtonLabel(
            I18n.PLIST_MERGE,10,false,0,"",
            false,0),
         "▤ מזג לתוך…","606ui button merge");
        eq(I18n.playlistOptionButtonLabel(
            I18n.PLIST_SORT,10,false,0,"",
            false,0),
         "↕ מיין ושמור","606ui button sort");
        eq(I18n.playlistOptionButtonLabel(
            I18n.PLIST_SORT,10,false,0,"",
            true,0),
         "↩ החזר סדר קודם",
         "606ui button sort undo");
        eq(I18n.playlistOptionButtonLabel(
            I18n.PLIST_SHARE,10,false,0,"",
            false,0),
         "↗ שתף","606ui button share");
        eq(I18n.playlistOptionButtonLabel(
            I18n.PLIST_DEDUPE,10,false,2,"",
            false,0),
         "✂ נקה כפילויות (2)",
         "606ui button dedupe");
        eq(I18n.playlistOptionButtonLabel(
            I18n.PLIST_DEDUPE,10,false,0,"",
            false,0),
         "✂ נקה כפילויות",
         "606ui button dedupe none");
        eq(I18n.playlistOptionButtonLabel(
            I18n.PLIST_DEDUPE,8,false,0,"",
            false,2),
         "↩ החזר כפילויות שהוסרו",
         "606ui button dedupe undo");
        eq(I18n.playlistOptionButtonLabel(
            I18n.PLIST_DELETE,10,false,0,"",
            false,0),
         "⌫ מחק רשימה","606ui button delete");
        // סיבה כנה לפני הקשה לכל דרך
        eq(I18n.playlistOptionUnavailable(
            I18n.PLIST_PLAY,10,10,10,0,2,
            false,false,0),"","606ui play ok");
        eq(I18n.playlistOptionUnavailable(
            I18n.PLIST_PLAY,10,10,10,0,2,
            true,false,0),"","606ui play guest ok");
        eq(I18n.playlistOptionUnavailable(
            I18n.PLIST_PLAY,0,0,0,0,0,
            false,false,0),
         "הרשימה ריקה","606ui play empty");
        eq(I18n.playlistOptionUnavailable(
            I18n.PLIST_PLAY,10,0,0,0,2,
            false,false,0),
         "אין שירים מתאימים לחיפוש ברשימה",
         "606ui play filtered empty");
        eq(I18n.playlistOptionUnavailable(
            I18n.PLIST_PLAY,3,3,0,0,0,
            false,false,0),
         "אין שירים שאפשר לנגן מיד",
         "606ui play unplayable");
        eq(I18n.playlistOptionUnavailable(
            I18n.PLIST_ORDER,10,10,10,0,2,
            true,false,0),"",
         "606ui order guest ok");
        eq(I18n.playlistOptionUnavailable(
            I18n.PLIST_ORDER,10,10,1,0,2,
            false,false,0),
         "שיר יחיד, אין סדר אחר",
         "606ui order single");
        eq(I18n.playlistOptionUnavailable(
            I18n.PLIST_ORDER,0,0,0,0,0,
            false,false,0),
         "הרשימה ריקה","606ui order empty");
        eq(I18n.playlistOptionUnavailable(
            I18n.PLIST_ORDER,10,0,0,0,2,
            false,false,0),
         "אין שירים מתאימים לחיפוש ברשימה",
         "606ui order filtered empty");
        eq(I18n.playlistOptionUnavailable(
            I18n.PLIST_ORDER,3,3,0,0,0,
            false,false,0),
         "אין שירים שאפשר לנגן מיד",
         "606ui order unplayable");
        eq(I18n.playlistOptionUnavailable(
            I18n.PLIST_RENAME,10,10,10,0,2,
            true,false,0),
         "במצב אורח שינוי שם לא נשמר",
         "606ui rename guest");
        eq(I18n.playlistOptionUnavailable(
            I18n.PLIST_RENAME,0,0,0,0,0,
            false,false,0),"",
         "606ui rename empty ok");
        eq(I18n.playlistOptionUnavailable(
            I18n.PLIST_DUPLICATE,10,10,10,0,2,
            true,false,0),
         "במצב אורח שכפול לא נשמר",
         "606ui duplicate guest");
        eq(I18n.playlistOptionUnavailable(
            I18n.PLIST_DUPLICATE,0,0,0,0,0,
            false,false,0),"",
         "606ui duplicate empty ok");
        eq(I18n.playlistOptionUnavailable(
            I18n.PLIST_MERGE,10,10,10,0,2,
            true,false,0),
         "במצב אורח מיזוג לא נשמר",
         "606ui merge guest");
        eq(I18n.playlistOptionUnavailable(
            I18n.PLIST_MERGE,10,10,10,0,0,
            false,false,0),
         "אין רשימה אחרת למזג לתוכה",
         "606ui merge none");
        eq(I18n.playlistOptionUnavailable(
            I18n.PLIST_MERGE,0,0,0,0,1,
            false,false,0),"",
         "606ui merge empty ok");
        eq(I18n.playlistOptionUnavailable(
            I18n.PLIST_SORT,10,10,10,0,2,
            true,false,0),
         "במצב אורח מיון לא נשמר",
         "606ui sort guest");
        eq(I18n.playlistOptionUnavailable(
            I18n.PLIST_SORT,1,1,1,0,0,
            false,false,0),
         "שיר יחיד, אין מה למיין",
         "606ui sort single");
        eq(I18n.playlistOptionUnavailable(
            I18n.PLIST_SORT,0,0,0,0,0,
            false,false,0),
         "הרשימה ריקה","606ui sort empty");
        eq(I18n.playlistOptionUnavailable(
            I18n.PLIST_SORT,1,1,1,0,0,
            false,true,0),"",
         "606ui sort undo ok");
        eq(I18n.playlistOptionUnavailable(
            I18n.PLIST_SORT,10,10,10,0,2,
            true,true,0),
         "במצב אורח מיון לא נשמר",
         "606ui sort undo guest");
        eq(I18n.playlistOptionUnavailable(
            I18n.PLIST_SHARE,0,0,0,0,0,
            false,false,0),
         "הרשימה ריקה, אין מה לשתף",
         "606ui share empty");
        eq(I18n.playlistOptionUnavailable(
            I18n.PLIST_SHARE,10,10,10,0,2,
            true,false,0),"",
         "606ui share guest ok");
        eq(I18n.playlistOptionUnavailable(
            I18n.PLIST_DEDUPE,10,10,10,0,2,
            false,false,0),
         "אין כפילויות","606ui dedupe none");
        eq(I18n.playlistOptionUnavailable(
            I18n.PLIST_DEDUPE,10,10,10,2,2,
            true,false,0),
         "במצב אורח ניקוי כפילויות לא נשמר",
         "606ui dedupe guest");
        eq(I18n.playlistOptionUnavailable(
            I18n.PLIST_DEDUPE,8,8,8,0,2,
            false,false,2),"",
         "606ui dedupe undo ok");
        eq(I18n.playlistOptionUnavailable(
            I18n.PLIST_DEDUPE,8,8,8,0,2,
            true,false,2),
         "במצב אורח ניקוי כפילויות לא נשמר",
         "606ui dedupe undo guest");
        eq(I18n.playlistOptionUnavailable(
            I18n.PLIST_DELETE,10,10,10,0,2,
            true,false,0),
         "במצב אורח מחיקה לא נשמרת",
         "606ui delete guest");
        eq(I18n.playlistOptionUnavailable(
            I18n.PLIST_DELETE,0,0,0,0,0,
            false,false,0),"",
         "606ui delete empty ok");
        // יעד כן לפני הקשה לכל דרך
        eq(I18n.playlistOptionTarget(
            I18n.PLIST_PLAY,10,10,10,0,2,1,
            false,false,"",false,0,""),
         "הדיאלוג ייסגר ו־10 שירים ייכנסו"
         +" לתור בסדר מעורבב"
         +" · הרשימה עצמה לא משתנה",
         "606ui target play");
        eq(I18n.playlistOptionTarget(
            I18n.PLIST_PLAY,10,3,3,0,2,1,
            true,true,"",false,0,""),
         "הדיאלוג ייסגר ו־3 שירים ייכנסו"
         +" לתור בסדר מעורבב"
         +" · רק המסוננים ייכנסו לתור"
         +" · הרשימה עצמה לא משתנה"
         +" · באורח ניגון עובד",
         "606ui target play filtered guest");
        eq(I18n.playlistOptionTarget(
            I18n.PLIST_PLAY,1,1,1,0,0,1,
            false,false,"",false,0,""),
         "הדיאלוג ייסגר והשיר ייפתח לנגינה"
         +" · הרשימה עצמה לא משתנה",
         "606ui target play single");
        eq(I18n.playlistOptionTarget(
            I18n.PLIST_ORDER,10,10,10,0,2,1,
            false,false,"",false,0,""),
         "הדיאלוג ייסגר וייפתח בחירת"
         +" סדר נגינה"
         +" · מהקצר, מהארוך או בתורות"
         +" לפי זמר"
         +" · הרשימה עצמה לא משתנה",
         "606ui target order");
        eq(I18n.playlistOptionTarget(
            I18n.PLIST_ORDER,10,3,3,0,2,1,
            true,true,"",false,0,""),
         "הדיאלוג ייסגר וייפתח בחירת"
         +" סדר נגינה"
         +" · מהקצר, מהארוך או בתורות"
         +" לפי זמר"
         +" · רק מהמסוננים"
         +" · הרשימה עצמה לא משתנה"
         +" · באורח ניגון עובד",
         "606ui target order filtered guest");
        eq(I18n.playlistOptionTarget(
            I18n.PLIST_RENAME,10,10,10,0,2,1,
            false,false,"",false,0,""),
         "הדיאלוג ייסגר וייפתח שם חדש"
         +" · השירים והסדר לא משתנים"
         +" · שם ריק או קיים לא יישמר",
         "606ui target rename");
        eq(I18n.playlistOptionTarget(
            I18n.PLIST_DUPLICATE,10,10,10,0,2,1,
            false,false,"",false,0,""),
         "עותק חדש עם כל השירים ייווצר"
         +" · הדיאלוג נשאר פתוח ואפשר"
         +" למחוק את העותק מיד כאן"
         +" · הרשימה הזו לא משתנה",
         "606ui target duplicate");
        eq(I18n.playlistOptionTarget(
            I18n.PLIST_DUPLICATE,10,10,10,0,3,1,
            false,false,"Morning copy",
            false,0,""),
         "העותק שנוצר יימחק"
         +" · הדיאלוג נשאר פתוח"
         +" · הרשימה הזו לא משתנה",
         "606ui target duplicate undo");
        eq(I18n.playlistOptionTarget(
            I18n.PLIST_MERGE,10,10,10,0,2,1,
            false,false,"",false,0,""),
         "הדיאלוג ייסגר וייפתח בחירת"
         +" רשימת יעד"
         +" · השירים יתווספו ליעד"
         +" בלי כפילויות"
         +" · הרשימה הזו נשארת כמו שהיא",
         "606ui target merge");
        eq(I18n.playlistOptionTarget(
            I18n.PLIST_SORT,10,10,10,0,2,1,
            false,false,"",false,0,""),
         "כל השירים ברשימה ימוינו לפי שם"
         +" ויישמרו"
         +" · הדיאלוג נשאר פתוח ואפשר"
         +" להחזיר את הסדר הקודם מיד כאן",
         "606ui target sort");
        eq(I18n.playlistOptionTarget(
            I18n.PLIST_SORT,10,3,3,0,2,2,
            true,false,"",false,0,""),
         "כל השירים ברשימה ימוינו"
         +" מהקצר לארוך ויישמרו"
         +" · גם שירים שהחיפוש הסתיר"
         +" · הדיאלוג נשאר פתוח ואפשר"
         +" להחזיר את הסדר הקודם מיד כאן",
         "606ui target sort filtered");
        eq(I18n.playlistOptionTarget(
            I18n.PLIST_SORT,10,10,10,0,2,1,
            false,false,"",true,0,""),
         "הסדר הקודם יחזור ויישמר"
         +" · הדיאלוג נשאר פתוח",
         "606ui target sort undo");
        eq(I18n.playlistOptionTarget(
            I18n.PLIST_SHARE,10,10,10,0,2,1,
            false,true,"",false,0,""),
         "הדיאלוג ייסגר וייפתח שיתוף"
         +" · שם הרשימה, כל השירים והקישור"
         +" · באורח שיתוף עובד",
         "606ui target share guest");
        eq(I18n.playlistOptionTarget(
            I18n.PLIST_SHARE,20,20,20,0,2,1,
            false,false,"",false,0,""),
         "הדיאלוג ייסגר וייפתח שיתוף"
         +" · שם הרשימה, 15 שירים ראשונים,"
         +" עוד 5 שירים והקישור",
         "606ui target share many");
        eq(I18n.playlistOptionTarget(
            I18n.PLIST_DEDUPE,10,10,10,2,2,1,
            false,false,"",false,0,""),
         "2 כפילויות יוסרו, הראשונה מכל"
         +" שיר נשארת"
         +" · הדיאלוג נשאר פתוח ואפשר"
         +" להחזיר אותן מיד כאן",
         "606ui target dedupe");
        eq(I18n.playlistOptionTarget(
            I18n.PLIST_DEDUPE,8,8,8,0,2,1,
            false,false,"",false,2,""),
         "הכפילויות שהוסרו יחזרו לרשימה"
         +" · הדיאלוג נשאר פתוח",
         "606ui target dedupe undo");
        eq(I18n.playlistOptionTarget(
            I18n.PLIST_DELETE,10,10,10,0,2,1,
            false,false,"",false,0,""),
         "הדיאלוג ייסגר וייפתח אישור מחיקה"
         +" · השירים עצמם לא יימחקו"
         +" · בלי אישור שום דבר לא נמחק",
         "606ui target delete");
        eq(I18n.playlistOptionTarget(
            I18n.PLIST_PLAY,0,0,0,0,0,1,
            false,false,"",false,0,
            "הרשימה ריקה"),
         "הרשימה ריקה · אפשר לבחור"
         +" דרך אחרת",
         "606ui target unavailable empty");
        // EN/AR מלא וכשר נקי בכל משטח
        String[] surfaces={
         I18n.playlistTileLabel(
          10,10,"32:10",2,true,false,false),
         I18n.playlistTileLabel(
          10,3,"32:10",0,false,true,false),
         I18n.playlistTileLabel(
          0,0,"",0,false,false,true),
         I18n.playlistStateText(
          10,10,"32:10",2,true,false,3,false),
         I18n.playlistStateText(
          10,0,"",0,false,true,0,true),
         I18n.playlistStateText(
          0,0,"",0,false,false,1,false),
         I18n.playlistPreviewText(
          "Morning","Song A",10,10,false),
         I18n.playlistPreviewText(
          "Morning","Song A",10,3,true),
         I18n.playlistPreviewText(
          "Morning","",10,0,true),
         "אפשרויות רשימה",
         "שם הרשימה והשיר הראשון",
         "דרכים מהרשימה",
        };
        for(int i=0;i<surfaces.length;i++)
            clean(surfaces[i],"606ui surface "+i);
        int[] kinds={I18n.PLIST_PLAY,
         I18n.PLIST_ORDER,I18n.PLIST_RENAME,
         I18n.PLIST_DUPLICATE,I18n.PLIST_MERGE,
         I18n.PLIST_SORT,I18n.PLIST_SHARE,
         I18n.PLIST_DEDUPE,I18n.PLIST_DELETE};
        for(int kind:kinds){
            clean(I18n.playlistOptionLabel(
             kind,10,10,10,2,3,1,false,"",
             false,0),
             "606ui label clean "+kind);
            clean(I18n.playlistOptionLabel(
             kind,0,0,0,0,0,2,false,"",
             false,0),
             "606ui label empty clean "+kind);
            clean(I18n.playlistOptionLabel(
             kind,10,0,0,0,0,4,true,"",
             false,0),
             "606ui label filtered clean "+kind);
            clean(I18n.playlistOptionLabel(
             kind,1,1,1,0,1,3,false,"Copy",
             true,2),
             "606ui label undo clean "+kind);
            clean(I18n.playlistOptionLabel(
             kind,10,3,2,1,2,2,true,"",
             false,0),
             "606ui label shown clean "+kind);
            clean(I18n.playlistOptionButtonLabel(
             kind,10,false,2,"",false,0),
             "606ui button clean "+kind);
            clean(I18n.playlistOptionButtonLabel(
             kind,3,true,0,"Copy",true,2),
             "606ui button undo clean "+kind);
            clean(I18n.playlistOptionButtonLabel(
             kind,0,false,0,"",false,0),
             "606ui button empty clean "+kind);
            clean(I18n.playlistOptionTarget(
             kind,10,10,10,2,3,1,false,false,
             "",false,0,""),
             "606ui target clean "+kind);
            clean(I18n.playlistOptionTarget(
             kind,20,3,3,2,3,2,true,true,
             "Copy",true,2,""),
             "606ui target undo clean "+kind);
            String why=I18n
             .playlistOptionUnavailable(
             kind,0,0,0,0,0,true,false,0);
            if(!why.isEmpty()){
                clean(why,"606ui why clean "+kind);
                clean(I18n.playlistOptionTarget(
                 kind,0,0,0,0,0,1,false,true,
                 "",false,0,why),
                 "606ui target why clean "+kind);
            }
            String why2=I18n
             .playlistOptionUnavailable(
             kind,1,1,1,0,0,false,false,0);
            if(!why2.isEmpty()){
                clean(why2,
                 "606ui why single clean "+kind);
            }
        }
        // מקור: אריח חי אחד, דיאלוג אחד,
        // מיקוד חוזר לאריח, רענון חי, בלי
        // הרשימה העיוורת של שורת הרשימה
        try{
            String main606=new String(
             java.nio.file.Files.readAllBytes(
             java.nio.file.Paths.get(
             "src/com/shirarabic/app/MainActivity.java")),
             java.nio.charset.StandardCharsets.UTF_8);
            String[] has606={
             "playlistMenu(name, menuPl)",
             "private void playlistMenu(String name,",
             "private List<Song> playlistShownSongs(",
             "private String playlistTileDesc(",
             "private String playlistWhyNow(int kind,",
             ".playlistTileLabel(",
             ".playlistStateText(",
             ".playlistPreviewText(",
             ".playlistOptionTarget(kind,",
             "playlistWhyNow(kind,",
             "playMix(Logic.shuffledCopy(shown,",
             "showPlayOrderDialog(shown, name)",
             ".renamePlaylist(",
             ".duplicatePlaylist(name)",
             ".mergePlaylists(",
             "store.replacePlaylistSongs(",
             "Logic.playlistShareText(",
             ".dedupePlaylistByTitle(",
             "store.deletePlaylist(copy)",
             "guestBlocked()",
             "restoreFocus(anchor);",
             "restoreFocusDesc(content,",
             "renderLibraryBody();",
             "uiHandler.removeCallbacks(tick);",
             "setMinimumHeight(dp(48));",
             "ACCESSIBILITY_LIVE_REGION_POLITE",
             "preview.setSingleLine(false);",
             "dlSaveButton(box,",
             "toast(why, Toast.LENGTH_LONG);",
             "visibleRowRefreshers.add(plRefresher[0]);",
             "syncIconTooltip(menuPl);",
             "createdCopy[0] = created;",
             "sortBefore[0] = null;",
             "dedupeRemoved[0] = 0;",
             "actionOpened[0] = true;",
             "dirty[0] = true;"};
            for(String u606:has606)
             ok(main606.contains(u606),
              "606ui source "+u606);
            ok(main606.indexOf(
             "playlistMenu(name, menuPl)")
             !=main606.lastIndexOf(
                 "playlistMenu(name, menuPl)"),
             "606ui tile and long press");
            String[] gone606={
             "tr(\"אפשרויות רשימה \" + name)",
             "java.util.List<String> actionList",
             "actionCodes"};
            for(String u606:gone606)
             ok(!main606.contains(u606),
              "606ui gone "+u606);
            int from606=main606.indexOf(
             "private List<Song> playlistShownSongs");
            int to606=main606.indexOf(
             "private void setArtSampled",from606);
            String body606=from606>=0&&to606>from606
             ?main606.substring(from606,to606):"";
            ok(!body606.isEmpty()
             &&body606.contains("dp(48)")
             &&body606.contains("setContentDescription")
             &&body606.contains("effectiveFontPercent()")
             &&body606.contains("dlSaveApply(")
             &&body606.contains("store.guestMode()")
             &&body606.contains("Logic.playableSongs(shown)")
             &&body606.contains("actionOpened[0] = true")
             &&body606.contains("dlgRef[0].dismiss()")
             &&body606.contains("dirty[0] = true")
             &&body606.contains("expandedPlaylist = \"\"")
             &&body606.split("setItems\\(",-1).length-1==0 // 60.9: merge picker also live dialog, no setItems left here
             &&!body606.contains("ImageView")
             &&!body606.contains("videoUnlocked")
             &&!body606.contains("\"תמונות\"")
             &&!body606.contains("\"וידאו\"")
             &&!body606.contains("\"רומנטי\""),
             "606ui dialog 48dp clean no images");
        }catch(Exception e606){
            ok(false,"606ui source "+e606);
        }
        return TestMain.passed-before606;
    }
}
