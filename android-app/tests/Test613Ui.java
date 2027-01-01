package com.shirarabic.app;
// UI תפריט שורה בלחיצה ארוכה בנגן: דיאלוג
// אחד דק חי וכן במקום setItems עיוור —
// העתקה/לולאה/מילים בעמודים עם מצב חי,
// יעד כן לפני הקשה, לא־זמין עם סיבה, ובלי
// סגירה בהקשה על לולאה/העתקה/עמוד.
final class Test613Ui {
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
        // ספירת מילים ועמוד: יחיד/רבים/אפס/מוסתר
        eq(I18n.lineDlgWordCountPart(0,false),
         "אין מילים ערביות בשורה זו","613ui words zero");
        eq(I18n.lineDlgWordCountPart(1,false),
         "מילה ערבית אחת","613ui words one");
        eq(I18n.lineDlgWordCountPart(8,false),
         "8 מילים ערביות","613ui words many");
        eq(I18n.lineDlgWordCountPart(8,true),
         "מילים מוסתרות לתרגול","613ui words practice");
        eq(I18n.lineDlgPagePart(1,1),"עמוד 1 מתוך 1",
         "613ui page single");
        eq(I18n.lineDlgPagePart(2,3),"עמוד 2 מתוך 3",
         "613ui page mid");
        eq(I18n.lineDlgPagePart(9,3),"עמוד 3 מתוך 3",
         "613ui page clamp");
        // שורת מצב חיה: שורה, לולאה, מילים, עמוד
        eq(I18n.lineDlgStateText(3,
          I18n.LINEDLG_LOOP_OFF,-1,8,false,1,2,false),
         "שורה 3 · לולאה כבויה · 8 מילים ערביות"
         +" · עמוד 1 מתוך 2","613ui state off");
        eq(I18n.lineDlgStateText(3,
          I18n.LINEDLG_LOOP_THIS,3,8,false,2,2,true),
         "שורה 3 · לולאה פעילה על שורה זו"
         +" · 8 מילים ערביות · עמוד 2 מתוך 2"
         +" · השורה הועתקה ✓","613ui state this copied");
        eq(I18n.lineDlgStateText(3,
          I18n.LINEDLG_LOOP_OTHER,5,0,false,1,1,false),
         "שורה 3 · לולאה פעילה על שורה 5"
         +" · אין מילים ערביות בשורה זו"
         +" · עמוד 1 מתוך 1","613ui state other");
        eq(I18n.lineDlgStateText(1,
          I18n.LINEDLG_LOOP_OFF,-1,8,true,1,1,false),
         "שורה 1 · לולאה כבויה"
         +" · מילים מוסתרות לתרגול"
         +" · עמוד 1 מתוך 1","613ui state practice");
        // תצוגת שורה בלי חיתוך, ממוסכת בתרגול
        eq(I18n.lineDlgPreviewText("x","y",false),
         "x · y","613ui preview both");
        eq(I18n.lineDlgPreviewText("x","",false),"x",
         "613ui preview he");
        eq(I18n.lineDlgPreviewText("","y",false),"y",
         "613ui preview ar");
        eq(I18n.lineDlgPreviewText("x","x",false),"x",
         "613ui preview same");
        eq(I18n.lineDlgPreviewText("","",false),
         "אין טקסט בשורה זו","613ui preview empty");
        eq(I18n.lineDlgPreviewText(null,null,false),
         "אין טקסט בשורה זו","613ui preview nulls");
        eq(I18n.lineDlgPreviewText("x","y",true),
         "שורה מוסתרת לתרגול","613ui preview practice");
        ok(!I18n.lineDlgPreviewText("חביבי","حبيبي",true)
         .contains("חביבי")
         &&!I18n.lineDlgPreviewText("חביבי","حبيبي",true)
         .contains("حبيبي"),"613ui preview no leak");
        // העתקה: סיבה כנה לכל לא־זמין, יעד כן
        eq(I18n.lineDlgCopyUnavailable(true,true,true,true),
         "בתרגול מוסתר לא מעתיקים ולא מגלים את השורה",
         "613ui copy why practice");
        eq(I18n.lineDlgCopyUnavailable(false,false,true,false),
         "אין תעתיק להעתיק והערבית לא מוצגת",
         "613ui copy why hidden ar");
        eq(I18n.lineDlgCopyUnavailable(false,false,false,true),
         "אין מה להעתיק בשורה זו","613ui copy why empty");
        eq(I18n.lineDlgCopyUnavailable(false,true,false,false),
         "","613ui copy ok he");
        eq(I18n.lineDlgCopyUnavailable(false,false,true,true),
         "","613ui copy ok ar layer");
        eq(I18n.lineDlgCopyLabel(true,false),
         "⧉ העתק שורה","613ui copy label");
        eq(I18n.lineDlgCopyLabel(true,true),
         "✓ השורה הועתקה","613ui copy label copied");
        eq(I18n.lineDlgCopyLabel(false,false),
         "⧉ העתק שורה — לא זמין כרגע",
         "613ui copy label unavailable");
        eq(I18n.lineDlgCopyButtonSuffix(true,false),
         "הקשה מעתיקה","613ui copy btn");
        eq(I18n.lineDlgCopyButtonSuffix(true,true),
         "הועתקה ✓","613ui copy btn copied");
        eq(I18n.lineDlgCopyButtonSuffix(false,false),
         "לא זמין כרגע","613ui copy btn unavailable");
        eq(I18n.lineDlgCopyTarget("x",false,true,true,true,false),
         "יועתק: x · הדיאלוג נשאר פתוח",
         "613ui copy target");
        eq(I18n.lineDlgCopyTarget("x",false,true,true,true,true),
         "הועתקה ✓ · יועתק: x · הקשה מעתיקה שוב"
         +" · הדיאלוג נשאר פתוח","613ui copy target copied");
        eq(I18n.lineDlgCopyTarget("",true,true,true,true,false),
         "בתרגול מוסתר לא מעתיקים ולא מגלים את השורה"
         +" · הקשה מסבירה בלי לסגור",
         "613ui copy target practice");
        // לולאה: כותרת/סיומת/יעד לפי מצב אמיתי
        eq(I18n.lineDlgLoopLabel(I18n.LINEDLG_LOOP_OFF),
         "↻ לולאה על שורה זו","613ui loop label off");
        eq(I18n.lineDlgLoopLabel(I18n.LINEDLG_LOOP_THIS),
         "↻ כבה לולאה על שורה זו","613ui loop label this");
        eq(I18n.lineDlgLoopLabel(I18n.LINEDLG_LOOP_OTHER),
         "↻ העבר לולאה לשורה זו","613ui loop label other");
        eq(I18n.lineDlgLoopButtonSuffix(I18n.LINEDLG_LOOP_OFF),
         "הקשה מדליקה","613ui loop btn off");
        eq(I18n.lineDlgLoopButtonSuffix(I18n.LINEDLG_LOOP_THIS),
         "הקשה מכבה","613ui loop btn this");
        eq(I18n.lineDlgLoopButtonSuffix(I18n.LINEDLG_LOOP_OTHER),
         "הקשה מעבירה לכאן","613ui loop btn other");
        eq(I18n.lineDlgLoopTarget(I18n.LINEDLG_LOOP_OFF,-1,3),
         "הלולאה כבויה · הקשה מדליקה לולאה על שורה 3"
         +" · הדיאלוג נשאר פתוח ואפשר לכבות כאן",
         "613ui loop target off");
        eq(I18n.lineDlgLoopTarget(I18n.LINEDLG_LOOP_THIS,3,3),
         "הלולאה פעילה על שורה זו · הקשה מכבה אותה"
         +" · הדיאלוג נשאר פתוח ואפשר להדליק שוב כאן",
         "613ui loop target this");
        eq(I18n.lineDlgLoopTarget(I18n.LINEDLG_LOOP_OTHER,5,3),
         "הלולאה פעילה עכשיו על שורה 5"
         +" · הקשה מעבירה אותה לשורה 3"
         +" · הדיאלוג נשאר פתוח ואפשר לכבות כאן",
         "613ui loop target other");
        eq(I18n.lineDlgLoopChangedText(true),
         "לולאה על שורה זו","613ui loop changed on");
        eq(I18n.lineDlgLoopChangedText(false),
         "הלולאה כובתה","613ui loop changed off");
        // מקטע מילים ומילה: יעד כן, לא־זמין עם סיבה
        eq(I18n.lineDlgWordsSectionTarget(8,false,1,2,0,6),
         "8 מילים ערביות · מוצגות 1–6"
         +" · עמוד 1 מתוך 2 · הקשה על מילה פותחת אותה",
         "613ui words section");
        eq(I18n.lineDlgWordsSectionTarget(8,false,2,2,6,8),
         "8 מילים ערביות · מוצגות 7–8"
         +" · עמוד 2 מתוך 2 · הקשה על מילה פותחת אותה",
         "613ui words section p2");
        eq(I18n.lineDlgWordsSectionTarget(0,false,1,1,0,0),
         "אין מילים ערביות בשורה זו"
         +" · הקשה על מילים מסבירה בלי לסגור",
         "613ui words section empty");
        eq(I18n.lineDlgWordsSectionTarget(8,true,1,1,0,0),
         "בתרגול מוסתר לא מגלים מילים"
         +" · הקשה על מילים מסבירה בלי לסגור",
         "613ui words section practice");
        eq(I18n.lineDlgWordsUnavailableLabel(),
         "מילים בשורה — לא זמין כרגע",
         "613ui words unavailable label");
        eq(I18n.lineDlgWordsUnavailableTarget(false),
         "אין מילים ערביות בשורה זו"
         +" · הקשה מסבירה בלי לסגור",
         "613ui words unavailable target");
        eq(I18n.lineDlgWordsUnavailableTarget(true),
         "בתרגול מוסתר לא מגלים מילים"
         +" · הקשה מסבירה בלי לסגור",
         "613ui words unavailable practice");
        eq(I18n.lineDlgWordLabel("x","y"),"x · y",
         "613ui word label");
        eq(I18n.lineDlgWordLabel("","y"),"y",
         "613ui word label ar");
        eq(I18n.lineDlgWordLabel("x",""),"x",
         "613ui word label he");
        eq(I18n.lineDlgWordTarget("x"),
         "הקשה פותחת את המילה: x"
         +" · דיאלוג המילה ייפתח מעל וחזרה תחזיר לכאן",
         "613ui word target");
        // עמודי מילים: סיבה בקצוות, יעד במעבר
        eq(I18n.lineDlgPageUnavailable(true,1,2,8,false),
         "","613ui page next ok");
        eq(I18n.lineDlgPageUnavailable(false,2,2,8,false),
         "","613ui page prev ok");
        eq(I18n.lineDlgPageUnavailable(true,2,2,8,false),
         "זה העמוד האחרון","613ui page last");
        eq(I18n.lineDlgPageUnavailable(false,1,2,8,false),
         "זה העמוד הראשון","613ui page first");
        eq(I18n.lineDlgPageUnavailable(true,1,1,4,false),
         "יש עמוד מילים אחד בלבד","613ui page single");
        eq(I18n.lineDlgPageUnavailable(true,1,1,0,false),
         "אין מילים ערביות בשורה זו","613ui page no words");
        eq(I18n.lineDlgPageUnavailable(false,1,1,8,true),
         "בתרגול מוסתר לא מגלים מילים",
         "613ui page practice");
        eq(I18n.lineDlgPageLabel(true,true),"עוד מילים ›",
         "613ui page label next");
        eq(I18n.lineDlgPageLabel(false,true),
         "‹ מילים קודמות","613ui page label prev");
        eq(I18n.lineDlgPageLabel(true,false),
         "עוד מילים › — לא זמין כרגע",
         "613ui page label next unavailable");
        eq(I18n.lineDlgPageButtonSuffix(true),
         "הקשה עוברת עמוד","613ui page btn");
        eq(I18n.lineDlgPageButtonSuffix(false),
         "לא זמין כרגע","613ui page btn unavailable");
        eq(I18n.lineDlgPageTarget(true,1,2,8,false),
         "הקשה עוברת לעמוד 2 מתוך 2"
         +" · הדיאלוג נשאר פתוח · מצב הלולאה נשמר",
         "613ui page target next");
        eq(I18n.lineDlgPageTarget(false,2,2,8,false),
         "הקשה עוברת לעמוד 1 מתוך 2"
         +" · הדיאלוג נשאר פתוח · מצב הלולאה נשמר",
         "613ui page target prev");
        eq(I18n.lineDlgPageTarget(true,2,2,8,false),
         "זה העמוד האחרון · הקשה מסבירה בלי לסגור",
         "613ui page target last");
        // EN/AR מלא וכשר נקי בכל שילוב מצבים;
        // טקסט שיר ומילה מצייני מקום x/y
        for(int loop:new int[]{0,1,2})
         for(int words:new int[]{0,1,8})
          for(boolean practice:new boolean[]{false,true})
           for(boolean copied:new boolean[]{false,true}){
            String tag="613ui "+loop+"/"+words
             +"/"+practice+"/"+copied;
            clean(I18n.lineDlgStateText(3,loop,5,words,
             practice,1,2,copied),tag+" state");
            clean(I18n.lineDlgPreviewText("x","y",
             practice),tag+" preview");
            clean(I18n.lineDlgPreviewText("","",
             practice),tag+" preview empty");
            clean(I18n.lineDlgCopyUnavailable(practice,
             words>0,words>0,false),tag+" copy why");
            clean(I18n.lineDlgCopyLabel(words>0,copied),
             tag+" copy label");
            clean(I18n.lineDlgCopyButtonSuffix(
             words>0,copied),tag+" copy btn");
            clean(I18n.lineDlgCopyTarget("x",practice,
             true,true,true,copied),tag+" copy target");
            clean(I18n.lineDlgLoopLabel(loop),
             tag+" loop label");
            clean(I18n.lineDlgLoopButtonSuffix(loop),
             tag+" loop btn");
            clean(I18n.lineDlgLoopTarget(loop,5,3),
             tag+" loop target");
            clean(I18n.lineDlgLoopChangedText(copied),
             tag+" loop changed");
            clean(I18n.lineDlgWordsSectionTarget(words,
             practice,1,2,0,6),tag+" words section");
            clean(I18n.lineDlgWordsUnavailableLabel(),
             tag+" words unavailable label");
            clean(I18n.lineDlgWordsUnavailableTarget(
             practice),tag+" words unavailable");
            clean(I18n.lineDlgWordTarget("x"),
             tag+" word target");
            clean(I18n.lineDlgPageUnavailable(true,1,2,
             words,practice),tag+" page why next");
            clean(I18n.lineDlgPageUnavailable(false,1,2,
             words,practice),tag+" page why prev");
            clean(I18n.lineDlgPageLabel(true,copied),
             tag+" page label next");
            clean(I18n.lineDlgPageLabel(false,copied),
             tag+" page label prev");
            clean(I18n.lineDlgPageButtonSuffix(copied),
             tag+" page btn");
            clean(I18n.lineDlgPageTarget(true,1,2,
             words,practice),tag+" page target next");
            clean(I18n.lineDlgPageTarget(false,2,2,
             words,practice),tag+" page target prev");
           }
        clean("השורה הזו","613ui preview head");
        clean("פעולות לשורה","613ui actions head");
        clean("העתקה ולולאה נשארות בדיאלוג",
         "613ui actions target");
        clean("מילים בשורה","613ui words head");
        clean("הקשה פותחת","613ui word btn");
        clean("שורה: העתקה, לולאה או מילה",
         "613ui title");
        clean("סגור","613ui close");
        clean("לא זמין כרגע","613ui unavailable");
        // מקור: דיאלוג אחד לתפריט שורה, בלי
        // הרשימה העיוורת, עם כל חלקי UI61.0/61.1
        // ולולאה/העתקה/עמוד שנשארים בדיאלוג
        try{
            String main613=new String(
             java.nio.file.Files.readAllBytes(
              java.nio.file.Paths.get(
               "src/com/shirarabic/app/MainActivity.java")),
             java.nio.charset.StandardCharsets.UTF_8);
            String[] has613={
             "showLineMenu(line, idx, shownPlain, 0);",
             "private void showLineMenu(Net.Line line, int idx,",
             ".lineDlgStateText(",
             ".lineDlgPreviewText(",
             ".lineDlgCopyUnavailable(",
             ".lineDlgCopyLabel(",
             ".lineDlgCopyTarget(",
             ".lineDlgLoopLabel(",
             ".lineDlgLoopTarget(",
             ".lineDlgLoopChangedText(",
             ".lineDlgWordsSectionTarget(",
             ".lineDlgWordsUnavailableLabel(",
             ".lineDlgWordsUnavailableTarget(",
             ".lineDlgWordLabel(",
             ".lineDlgWordTarget(",
             ".lineDlgPageUnavailable(",
             ".lineDlgPageLabel(",
             ".lineDlgPageTarget(",
             "dlSaveHead(box,",
             "dlSaveTargetView(box);",
             "dlSaveButton(box,",
             "dlSaveApply(copyBtn,",
             "dlSaveApply(loopBtn,",
             "dlSaveApply(noWordsBtn,",
             "dlSaveApply(wordBtns[i],",
             "syncIconTooltip(copyBtn);",
             "syncIconTooltip(loopBtn);",
             "copyLineToClipboard(shown, arLine);",
             "copied[0] = true;",
             "loopLine = loopLine == idx ? -1 : idx;",
             "refreshLoopMark();",
             "pageState[0] += delta;",
             "showWord(arW[wi],",
             "restoreFocus(row);",
             "setMinimumHeight(dp(48));",
             "ACCESSIBILITY_LIVE_REGION_POLITE",
             "preview.setSingleLine(false);"};
            for(String u613:has613)
             ok(main613.contains(u613),
              "613ui source "+u613);
            int from613=main613.indexOf(
             "private void showLineMenu");
            int to613=main613.indexOf(
             "private void copyLineToClipboard",
             from613);
            String body613=from613>=0&&to613>from613
             ?main613.substring(from613,to613):"";
            ok(!body613.isEmpty()
             &&body613.contains("dp(48)")
             &&body613.contains("setContentDescription")
             &&body613.contains("effectiveFontPercent()")
             &&body613.contains("dlSaveApply(")
             &&body613.contains("dlSaveApplyText(")
             &&body613.contains("pageState[0]")
             &&body613.contains("copied[0]")
             &&body613.contains("hideTranslitPractice")
             &&body613.contains("Logic.lineMenuWordRange(")
             &&body613.contains("Logic.copyLineText(")
             &&!body613.contains("setItems(")
             &&!body613.contains("setSingleChoiceItems(")
             &&!body613.contains("showLineMenu(line, idx, shownPlain, page")
             &&!body613.contains("ImageView")
             &&!body613.contains("\"תמונות\"")
             &&!body613.contains("\"וידאו\"")
             &&!body613.contains("\"רומנטי\""),
             "613ui dialog 48dp clean no images");
            // לולאה/העתקה/עמוד לא סוגרים דיאלוג:
            // אין dismiss בגוף, מילה נפתחת מעל
            ok(!body613.contains(".dismiss()")
             &&body613.contains("showWord(arW[wi],"),
             "613ui stays open word above");
        }catch(Exception e613){
            ok(false,"613ui source "+e613);
        }
        return TestMain.passed-before;
    }
}
