package com.shirarabic.app;
// UI שורת בחירה בהגדרות: דיאלוג אחד דק חי
// וכן במקום setItems עיוור בלי מצב, בלי יעד
// לפני הקשה ובלי חזרה לערך הקודם.
final class Test611Ui {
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
        // שורת מצב: הגדרה, נוכחי, קודם כשיש
        eq(I18n.choiceDlgStateText("x","y",""),
         "x · הערך הנוכחי: y","611ui state");
        eq(I18n.choiceDlgStateText("x","y","z"),
         "x · הערך הנוכחי: y"
         +" · הערך הקודם: z"
         +" · אפשר לחזור לערך הקודם כאן",
         "611ui state previous");
        eq(I18n.choiceDlgStateText("","y",null),
         "הערך הנוכחי: y","611ui state no label");
        eq(I18n.choiceDlgStateText(null,null,null),
         "הערך הנוכחי: ","611ui state nulls");
        // תצוגה בלי חיתוך: הגדרה: ערך
        eq(I18n.choiceDlgPreviewText("x","y"),"x: y",
         "611ui preview");
        eq(I18n.choiceDlgPreviewText("","y"),"y",
         "611ui preview no label");
        eq(I18n.choiceDlgPreviewText(null,null),"",
         "611ui preview nulls");
        // ספירת אפשרויות ויעד מקטע
        eq(I18n.choiceDlgCountPart(0),"0 אפשרויות",
         "611ui count zero");
        eq(I18n.choiceDlgCountPart(1),"אפשרות אחת",
         "611ui count one");
        eq(I18n.choiceDlgCountPart(3),"3 אפשרויות",
         "611ui count three");
        eq(I18n.choiceDlgCountPart(5),"5 אפשרויות",
         "611ui count five");
        eq(I18n.choiceDlgSectionTarget(3),
         "3 אפשרויות"
         +" · הקשה על אפשרות מחילה מיד"
         +" · הדיאלוג נשאר פתוח","611ui section");
        // כותרת אפשרות: ✓ לנוכחי בלבד
        eq(I18n.choiceDlgOptionLabel(1,1,"y"),
         "✓ y — הערך הנוכחי","611ui label current");
        eq(I18n.choiceDlgOptionLabel(0,1,"y"),"y",
         "611ui label other");
        eq(I18n.choiceDlgOptionLabel(0,0,null),
         "✓  — הערך הנוכחי","611ui label null name");
        // סיומת כפתור
        eq(I18n.choiceDlgButtonSuffix(1,1),
         "הערך הנוכחי ✓","611ui btn current");
        eq(I18n.choiceDlgButtonSuffix(0,1),
         "הקשה מחילה מיד","611ui btn other");
        // יעד כן לפני הקשה
        eq(I18n.choiceDlgOptionTarget(1,1,"y","y"),
         "זה הערך הנוכחי ✓"
         +" · הקשה עליו לא משנה כלום",
         "611ui target current");
        eq(I18n.choiceDlgOptionTarget(0,1,"y","z"),
         "עכשיו: z · הערך יהיה: y"
         +" · הדיאלוג נשאר פתוח ואפשר לחזור"
         +" לערך הקודם כאן","611ui target other");
        eq(I18n.choiceDlgOptionTarget(0,1,"y",""),
         "הערך יהיה: y"
         +" · הדיאלוג נשאר פתוח ואפשר לחזור"
         +" לערך הקודם כאן","611ui target no current");
        // חזרה לערך הקודם והודעת שינוי
        eq(I18n.choiceDlgUndoLabel("z"),
         "↩ חזרה לערך הקודם: z","611ui undo label");
        eq(I18n.choiceDlgUndoLabel(null),
         "↩ חזרה לערך הקודם: ","611ui undo label null");
        eq(I18n.choiceDlgUndoTarget("z"),
         "הערך יהיה: z · הדיאלוג נשאר פתוח",
         "611ui undo target");
        eq(I18n.choiceDlgChangedText("x","y"),"x: y",
         "611ui changed");
        eq(I18n.choiceDlgChangedText("","y"),
         "הערך עכשיו: y","611ui changed no label");
        // EN/AR מלא וכשר נקי בכל שילוב מצבים;
        // שם הגדרה ושמות ערך מצייני מקום x/y/z
        for(int count:new int[]{0,1,3,5})
         for(int idx:new int[]{0,1,2})
          for(int cur:new int[]{0,1,2}){
            String tag="611ui "+count+"/"+idx+"/"+cur;
            clean(I18n.choiceDlgStateText("x","y","z"),
             tag+" state prev");
            clean(I18n.choiceDlgStateText("x","y",""),
             tag+" state");
            clean(I18n.choiceDlgPreviewText("x","y"),
             tag+" preview");
            clean(I18n.choiceDlgCountPart(count),
             tag+" count");
            clean(I18n.choiceDlgSectionTarget(count),
             tag+" section");
            clean(I18n.choiceDlgOptionLabel(idx,cur,"y"),
             tag+" label");
            clean(I18n.choiceDlgButtonSuffix(idx,cur),
             tag+" btn");
            clean(I18n.choiceDlgOptionTarget(idx,cur,
             "y","z"),tag+" target");
            clean(I18n.choiceDlgUndoLabel("z"),
             tag+" undo label");
            clean(I18n.choiceDlgUndoTarget("z"),
             tag+" undo target");
            clean(I18n.choiceDlgChangedText("x","y"),
             tag+" changed");
            clean(I18n.choiceDlgChangedText("","y"),
             tag+" changed bare");
           }
        clean("הערך עכשיו","611ui preview head");
        clean("אפשרויות","611ui options head");
        clean("זה כבר הערך הנוכחי","611ui toast current");
        clean("הקשה מבטלת","611ui undo tap");
        clean("סגור","611ui close");
        // מקור: דיאלוג אחד לשורת הבחירה, טוגל
        // לשתיים ומטה, בלי הרשימה העיוורת, עם
        // כל חלקי UI61.0 ובנייה־מחדש שלא מאבדת מצב
        try{
            String main611=new String(
             java.nio.file.Files.readAllBytes(
              java.nio.file.Paths.get(
               "src/com/shirarabic/app/MainActivity.java")),
             java.nio.charset.StandardCharsets.UTF_8);
            String[] has611={
             "choiceRowCurrent(value, options)",
             "private int choiceRowCurrent(String value,",
             "if (options.length <= 2) {",
             "showChoiceDialog(label, options, action, b,",
             "private void showChoiceDialog(String label,",
             ".choiceDlgStateText(",
             ".choiceDlgPreviewText(",
             ".choiceDlgSectionTarget(",
             ".choiceDlgOptionLabel(",
             ".choiceDlgOptionTarget(",
             ".choiceDlgButtonSuffix(",
             ".choiceDlgUndoLabel(",
             ".choiceDlgUndoTarget(",
             ".choiceDlgChangedText(",
             "dlSaveHead(box,",
             "dlSaveTargetView(box);",
             "dlSaveButton(box,",
             "dlSaveApplyText(optionsTarget,",
             "dlSaveApply(optBtns[i], btnText, desc,",
             "syncIconTooltip(optBtns[i]);",
             "toast(\"זה כבר הערך הנוכחי\",",
             "choiceRowPicked(rowBtn, label,",
             "restoreFocus(rowBtn);",
             "suppressDismiss[0] = true;",
             "pendingFocusDesc = \"\";",
             "showChoiceDialog(label, options, action,\n"
              +"                    newAnchor, current, previous, idx);",
             "setMinimumHeight(dp(48));",
             "ACCESSIBILITY_LIVE_REGION_POLITE",
             "preview.setSingleLine(false);"};
            for(String u611:has611)
             ok(main611.contains(u611),
              "611ui source "+u611);
            String[] gone611={
             "setItems(shown",
             "String[] shown = new String[options.length];"};
            for(String u611:gone611)
             ok(!main611.contains(u611),
              "611ui gone "+u611);
            int from611=main611.indexOf(
             "private void showChoiceDialog");
            int to611=main611.indexOf(
             "private void choiceRowPicked",
             from611);
            String body611=from611>=0&&to611>from611
             ?main611.substring(from611,to611):"";
            ok(!body611.isEmpty()
             &&body611.contains("dp(48)")
             &&body611.contains("setContentDescription")
             &&body611.contains("effectiveFontPercent()")
             &&body611.contains("dlSaveApply(")
             &&body611.contains("dlSaveApplyText(")
             &&body611.contains("previous[0]")
             &&body611.contains("current[0]")
             &&body611.contains("restoreFocus(focusBtn);")
             &&!body611.contains("setItems(")
             &&!body611.contains("setSingleChoiceItems(")
             &&!body611.contains("ImageView")
             &&!body611.contains("\"תמונות\"")
             &&!body611.contains("\"וידאו\"")
             &&!body611.contains("\"רומנטי\""),
             "611ui dialog 48dp clean no images");
        }catch(Exception e611){
            ok(false,"611ui source "+e611);
        }
        return TestMain.passed-before;
    }
}
