package com.shirarabic.app;
// UI בחירת יעד מיזוג רשימה: דיאלוג אחד חי וכן
// במקום setItems עיוור של שמות בלבד.
final class Test609Ui {
    static void eq(Object g,Object w,String n){TestMain.eq(g,w,n);}
    static void ok(boolean c,String n){TestMain.ok(c,n);}
    static boolean noHebrew(String s){
        for(int i=0;i<s.length();i++){
            char c=s.charAt(i);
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
        ok(noHebrew(joined(he,"en")),n+" en: "+joined(he,"en"));
        ok(noHebrew(joined(he,"ar")),n+" ar: "+joined(he,"ar"));
        ok(noHebrew(I18n.tr(he,"en")),n+" en whole: "
         +I18n.tr(he,"en"));
        ok(noHebrew(I18n.tr(he,"ar")),n+" ar whole: "
         +I18n.tr(he,"ar"));
    }
    static int run(){
        int before=TestMain.passed;
        // שורת מצב: מקור, כמה שירים, כמה יעדים, אורח
        eq(I18n.mergePlStateText("",10,3,false,true),
         "מזג את ״״ · 10 שירים במקור"
         +" · 3 רשימות יעד לבחירה","609ui state");
        eq(I18n.mergePlStateText("",1,1,false,true),
         "מזג את ״״ · שיר אחד במקור"
         +" · רשימת יעד אחת לבחירה","609ui state one");
        eq(I18n.mergePlStateText("",0,0,false,true),
         "מזג את ״״ · רשימת המקור ריקה"
         +" · אין רשימת יעד","609ui state empty");
        eq(I18n.mergePlStateText("",5,2,true,false),
         "מזג את ״״ · רשימת המקור כבר לא קיימת"
         +" · 2 רשימות יעד לבחירה"
         +" · באורח מיזוג לא נשמר"
         +" · קריאת המצב עובדת גם באורח",
         "609ui state gone guest");
        // כמה באמת יתווספו / נוספו / כבר ביעד
        eq(I18n.mergePlAddPart(0),"לא יתווסף שיר",
         "609ui add none");
        eq(I18n.mergePlAddPart(1),"יתווסף שיר אחד",
         "609ui add one");
        eq(I18n.mergePlAddPart(7),"יתווספו 7 שירים",
         "609ui add many");
        eq(I18n.mergePlAddedPart(1),"נוסף שיר אחד",
         "609ui added one");
        eq(I18n.mergePlAddedPart(4),"נוספו 4 שירים",
         "609ui added many");
        eq(I18n.mergePlAlreadyPart(0),
         "אף שיר מהמקור עוד לא ביעד","609ui already none");
        eq(I18n.mergePlAlreadyPart(1),
         "שיר אחד מהמקור כבר ביעד","609ui already one");
        eq(I18n.mergePlAlreadyPart(3),
         "3 שירים מהמקור כבר ביעד","609ui already many");
        // כותרת יעד: ריק, זהה, רגיל, מוזג־כאן
        eq(I18n.mergePlOptionLabel(10,0,10,false,0),
         "▤ רשימת יעד ריקה — יתווספו 10 שירים",
         "609ui label empty target");
        eq(I18n.mergePlOptionLabel(10,12,0,false,0),
         "▤ רשימת יעד — כל שירי המקור כבר ביעד ✓",
         "609ui label identical");
        eq(I18n.mergePlOptionLabel(10,5,7,false,0),
         "▤ רשימת יעד — 5 שירים ברשימה"
         +" · יתווספו 7 שירים","609ui label normal");
        eq(I18n.mergePlOptionLabel(0,5,0,false,0),
         "▤ רשימת יעד — המקור ריק","609ui label src empty");
        eq(I18n.mergePlOptionLabel(10,12,0,true,7),
         "✓ מוזג לכאן — נוספו 7 שירים"
         +" · הקשה מבטלת את המיזוג","609ui label merged");
        // סיומת כפתור אחרי שם הרשימה
        eq(I18n.mergePlButtonSuffix(10,0,10,false,0),
         "יעד ריק · יתווספו 10 שירים","609ui btn empty");
        eq(I18n.mergePlButtonSuffix(10,1,1,false,0),
         "שיר אחד ברשימה · יתווסף שיר אחד",
         "609ui btn one");
        eq(I18n.mergePlButtonSuffix(10,12,0,false,0),
         "12 שירים ברשימה · כבר הכול ביעד ✓",
         "609ui btn identical");
        eq(I18n.mergePlButtonSuffix(10,12,0,true,7),
         "נוספו 7 שירים · הקשה מבטלת","609ui btn merged");
        // לא־זמין כן לפני הקשה
        eq(I18n.mergePlUnavailable(10,7,true,true,false),
         "במצב אורח מיזוג לא נשמר","609ui why guest");
        eq(I18n.mergePlUnavailable(10,7,true,true,true),
         "במצב אורח מיזוג לא נשמר","609ui why guest undo");
        eq(I18n.mergePlUnavailable(10,7,false,false,false),
         "רשימת המקור כבר לא קיימת","609ui why gone");
        eq(I18n.mergePlUnavailable(0,0,false,true,false),
         "רשימת המקור ריקה, אין מה למזג","609ui why empty");
        eq(I18n.mergePlUnavailable(10,0,false,true,false),
         "כל שירי המקור כבר ביעד","609ui why identical");
        eq(I18n.mergePlUnavailable(10,0,false,true,true),
         "","609ui undo available");
        eq(I18n.mergePlUnavailable(10,7,false,true,false),
         "","609ui merge available");
        // יעד כן: ספירה שאחרי, בלי כפילויות, ביטול
        ok(I18n.mergePlOptionTarget(10,5,7,3,12,
                false,true,false,0,0)
         .contains("יתווספו 7 שירים ליעד"),
         "609ui target add");
        ok(I18n.mergePlOptionTarget(10,5,7,3,12,
                false,true,false,0,0)
         .contains("3 שירים מהמקור כבר ביעד ולא יוכפלו"),
         "609ui target no dup");
        ok(I18n.mergePlOptionTarget(10,5,7,3,12,
                false,true,false,0,0)
         .contains("אחרי המיזוג: 12 שירים ברשימה"),
         "609ui target after");
        ok(I18n.mergePlOptionTarget(10,5,7,3,12,
                false,true,false,0,0)
         .contains("אפשר לבטל מיד כאן"),
         "609ui target undo");
        ok(I18n.mergePlOptionTarget(10,0,10,0,10,
                false,true,false,0,0)
         .contains("היעד ריק עכשיו"),
         "609ui target empty");
        ok(I18n.mergePlOptionTarget(1,0,1,0,1,
                false,true,false,0,0)
         .contains("יתווסף שיר אחד ליעד"),
         "609ui target one");
        ok(I18n.mergePlOptionTarget(10,12,0,10,12,
                false,true,true,7,5)
         .contains("היעד יחזור למצב שלפני המיזוג:"
                 +" 5 שירים ברשימה"),
         "609ui target undo restores");
        ok(I18n.mergePlOptionTarget(12,12,2,10,14,
                false,true,true,7,5)
         .contains("אחרי הביטול אפשר למזג שוב"),
         "609ui target merge again");
        ok(I18n.mergePlOptionTarget(10,12,0,10,12,
                false,true,false,0,0)
         .contains("אפשר לבחור יעד אחר"),
         "609ui target identical other");
        ok(I18n.mergePlOptionTarget(10,5,7,3,12,
                true,true,false,0,0)
         .contains("קריאת המצב עובדת גם באורח"),
         "609ui target guest");
        // מקטע יעדים
        eq(I18n.mergePlSectionTarget(10,3,false,true),
         "3 רשימות יעד · הקשה על יעד ממזגת אליו"
         +" בלי כפילויות","609ui section");
        eq(I18n.mergePlSectionTarget(10,0,false,true),
         "אין רשימה אחרת למזג לתוכה","609ui section none");
        eq(I18n.mergePlSectionTarget(0,3,false,true),
         "רשימת המקור ריקה, אין מה למזג",
         "609ui section empty src");
        // EN/AR מלא וכשר נקי בכל שילוב מצבים
        for(int src:new int[]{0,1,10})
         for(int dst:new int[]{0,1,5})
          for(int add:new int[]{0,1,7})
           for(boolean gu:new boolean[]{true,false})
            for(boolean ex:new boolean[]{true,false})
             for(boolean mg:new boolean[]{true,false}){
            String tag="609ui "+src+"/"+dst+"/"+add
             +gu+ex+mg;
            clean(I18n.mergePlStateText("",src,dst,gu,ex),
             tag+" state");
            clean(I18n.mergePlOptionLabel(src,dst,add,mg,7),
             tag+" label");
            clean(I18n.mergePlButtonSuffix(src,dst,add,mg,7),
             tag+" btn");
            clean(I18n.mergePlOptionTarget(src,dst,add,3,
             dst+add,gu,ex,mg,7,dst),tag+" target");
            clean(I18n.mergePlSectionTarget(src,dst,gu,ex),
             tag+" section");
            String why=I18n.mergePlUnavailable(src,add,gu,ex,mg);
            if(!why.isEmpty())clean(why,tag+" why");
           }
        clean("▤ מיזוג רשימה","609ui title");
        clean("רשימת המקור והשיר הראשון","609ui preview head");
        clean("רשימות יעד","609ui lists head");
        clean(I18n.playlistPreviewText("","",10,10,false),
         "609ui preview");
        clean("המיזוג בוטל: ״״ חזרה למצב שלפני המיזוג",
         "609ui toast undo");
        clean("נוספו 7 שירים ל״״","609ui toast added");
        return TestMain.passed-before;
    }
}
