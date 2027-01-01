package com.shirarabic.app;
// UI שמורים/קובץ מקומי: דיאלוג אחד חי וכן
// במקום שני setItems עיוורים.
final class Test608Ui {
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
        ok(noHebrew(I18n.tr(he,"en")),n+" en whole");
        ok(noHebrew(I18n.tr(he,"ar")),n+" ar whole");
    }
    static int run(){
        int before=TestMain.passed;
        int S=I18n.SAVEDLOCAL_SAVED,L=I18n.SAVEDLOCAL_LOCAL;
        int O=I18n.SAVEDLOCAL_OPEN,R=I18n.SAVEDLOCAL_REMOVE;
        eq(I18n.savedLocalStateText(S,42,true,false,false),
         "שמור באפליקציה ✓ · 42 שורות תעתיק אופליין","608ui saved state");
        eq(I18n.savedLocalStateText(S,0,true,false,false),
         "שמור באפליקציה ✓ · בלי מילים שמורות עדיין","608ui saved no lyrics");
        eq(I18n.savedLocalStateText(S,3,false,false,true),
         "כבר לא שמור באפליקציה · 3 שורות תעתיק אופליין"
         +" · באורח שמירות לא נשמרות · קריאת המצב עובדת גם באורח",
         "608ui saved gone guest");
        eq(I18n.savedLocalStateText(L,0,true,true,false),
         "קובץ שמע במכשיר · מתנגן עכשיו","608ui local playing");
        eq(I18n.savedLocalStateText(L,0,true,false,true),
         "קובץ שמע במכשיר · לא מתנגן עכשיו"
         +" · באורח אי אפשר למחוק קבצים · קריאת המצב עובדת גם באורח",
         "608ui local guest");
        eq(I18n.savedLocalStateText(L,0,false,false,false),
         "הקובץ כבר לא במכשיר","608ui local gone");
        eq(I18n.savedLocalOptionLabel(S,O,true,false),
         "▶ פתח שיר שמור — תעתיק בלי אינטרנט, ניגון דורש אינטרנט",
         "608ui saved open label");
        eq(I18n.savedLocalOptionLabel(S,R,false,false),
         "✕ הסר שמירה — כבר הוסר","608ui saved remove gone");
        eq(I18n.savedLocalOptionLabel(L,O,true,true),
         "▶ נגן קובץ — מתנגן עכשיו, הקשה מתחילה מההתחלה",
         "608ui local open playing");
        eq(I18n.savedLocalOptionLabel(L,R,true,false),
         "✕ מחק קובץ — יימחק מהמכשיר","608ui local delete label");
        eq(I18n.savedLocalButtonLabel(L,O,true,true),
         "▶ נגן מההתחלה","608ui local btn restart");
        eq(I18n.savedLocalUnavailable(S,R,true,true),
         "במצב אורח שמירות לא נשמרות","608ui guest remove saved");
        eq(I18n.savedLocalUnavailable(L,R,true,true),
         "במצב אורח אי אפשר למחוק קבצים","608ui guest delete");
        eq(I18n.savedLocalUnavailable(S,O,false,false),
         "","608ui saved open always");
        eq(I18n.savedLocalUnavailable(L,O,false,false),
         "הקובץ כבר לא במכשיר","608ui local open gone");
        eq(I18n.savedLocalUnavailable(S,R,false,false),
         "השיר כבר לא שמור באפליקציה","608ui saved remove gone why");
        ok(I18n.savedLocalOptionTarget(S,O,true,false,false)
         .contains("הניגון עצמו דורש אינטרנט"),"608ui saved open honest");
        ok(I18n.savedLocalOptionTarget(S,R,true,false,false)
         .contains("אפשר לבטל מיד אחר כך"),"608ui saved remove undo");
        ok(I18n.savedLocalOptionTarget(L,O,true,false,false)
         .contains("בלי רשת וגם במסך כבוי"),"608ui local open offline");
        ok(I18n.savedLocalOptionTarget(L,R,true,false,false)
         .contains("אי אפשר לבטל מחיקה"),"608ui local delete no undo");
        ok(I18n.savedLocalOptionTarget(L,R,true,false,true)
         .contains("פתיחה וניגון עובדים גם באורח"),"608ui guest target");
        for(int kind:new int[]{S,L})for(int act:new int[]{O,R})
         for(boolean ex:new boolean[]{true,false})
          for(boolean pl:new boolean[]{true,false})
           for(boolean gu:new boolean[]{true,false}){
            clean(I18n.savedLocalStateText(kind,5,ex,pl,gu),
             "608ui state "+kind+act+ex+pl+gu);
            clean(I18n.savedLocalOptionLabel(kind,act,ex,pl),
             "608ui label "+kind+act+ex+pl);
            clean(I18n.savedLocalButtonLabel(kind,act,ex,pl),
             "608ui btn "+kind+act+ex+pl);
            clean(I18n.savedLocalOptionTarget(kind,act,ex,pl,gu),
             "608ui target "+kind+act+ex+pl+gu);
            String why=I18n.savedLocalUnavailable(kind,act,ex,gu);
            if(!why.isEmpty())clean(why,"608ui why "+kind+act+ex+gu);
           }
        clean("⬇ שמור/קובץ מקומי","608ui title");
        clean("דרכים מהשמירה","608ui ways saved");
        clean("דרכים מהקובץ","608ui ways local");
        clean("הקובץ הזה","608ui this file");
        return TestMain.passed-before;
    }
}
