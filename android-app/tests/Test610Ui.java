package com.shirarabic.app;
// UI מיון תוצאות וספרייה: דיאלוג אחד דק חי
// וכן במקום setSingleChoiceItems/setItems
// עיוורים בלי ספירה, בלי ראשון ובלי ביטול.
final class Test610Ui {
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
        int S=I18n.SORTDLG_SEARCH, L=I18n.SORTDLG_LIBRARY;
        int LIST=I18n.SORTDLG_CTX_LIST;
        int PLS=I18n.SORTDLG_CTX_PLAYLISTS;
        // שמות אפשרויות כמו על כפתור ↕ עצמו
        eq(I18n.sortDlgOptionCount(S),4,"610ui search options");
        eq(I18n.sortDlgOptionCount(L),5,"610ui library options");
        eq(I18n.sortDlgOptionName(S,0),"רלוונטיות",
         "610ui name relevance");
        eq(I18n.sortDlgOptionName(S,1),"קצר קודם",
         "610ui name short first");
        eq(I18n.sortDlgOptionName(S,3),"שם","610ui name name");
        eq(I18n.sortDlgOptionName(L,0),"מקורי",
         "610ui name original");
        eq(I18n.sortDlgOptionName(L,4),"ערוץ",
         "610ui name channel");
        eq(I18n.sortDlgOptionName(L,99),"ערוץ",
         "610ui name clamp");
        // שורת מצב: ספירה, נוכחי, קודם, מסנן, מקומי
        eq(I18n.sortDlgStateText(S,10,"רלוונטיות","",
                LIST,false,false),
         "10 תוצאות · מיון נוכחי: רלוונטיות",
         "610ui state search");
        eq(I18n.sortDlgStateText(S,1,"שם","קצר קודם",
                LIST,false,true),
         "תוצאה אחת · מיון נוכחי: שם"
         +" · המיון הקודם: קצר קודם"
         +" · אפשר לחזור למיון הקודם כאן"
         +" · מהספרייה שלך נשאר למעלה בלי מיון"
         +" · אין מה למיין","610ui state one prev local");
        eq(I18n.sortDlgStateText(L,0,"מקורי","",
                LIST,false,false),
         "אין שירים כרגע · מיון נוכחי: מקורי"
         +" · אין מה למיין","610ui state empty");
        eq(I18n.sortDlgStateText(S,7,"קצר קודם","",
                LIST,true,false),
         "7 תוצאות · מיון נוכחי: קצר קודם"
         +" · מסנן הגרסה הקצרה קובע את הסדר עכשיו",
         "610ui state fixed");
        eq(I18n.sortDlgStateText(L,3,"שם","",PLS,
                false,false),
         "3 רשימות השמעה"
         +" · המיון מסדר שירים בתוך כל רשימה"
         +" · מיון נוכחי: שם","610ui state playlists");
        // תצוגת הראשון בלי חיתוך / כן כשאין
        eq(I18n.sortDlgPreviewText(S,10,LIST,"",false),
         "10 תוצאות","610ui preview no title");
        eq(I18n.sortDlgPreviewText(L,10,LIST,"y",false),
         "10 שירים · ראשון עכשיו: y",
         "610ui preview songs first");
        eq(I18n.sortDlgPreviewText(S,10,LIST,"y",true),
         "10 תוצאות · ראשון בתוצאות: y",
         "610ui preview local above");
        eq(I18n.sortDlgPreviewText(L,0,LIST,"",false),
         "אין שירים כרגע","610ui preview empty");
        eq(I18n.sortDlgPreviewText(L,3,PLS,"",false),
         "המיון מסדר שירים בתוך כל רשימה"
         +" · פתח רשימה כדי לראות את הראשון",
         "610ui preview playlists");
        // לא־זמין כן: ריק / שיר אחד / רשימות
        eq(I18n.sortDlgUnavailable(S,0,LIST),
         "אין תוצאות, אין מה למיין","610ui why no results");
        eq(I18n.sortDlgUnavailable(S,1,LIST),
         "תוצאה אחת, אין מה למיין","610ui why one result");
        eq(I18n.sortDlgUnavailable(L,0,LIST),
         "אין שירים, אין מה למיין","610ui why no songs");
        eq(I18n.sortDlgUnavailable(L,1,LIST),
         "שיר אחד, אין מה למיין","610ui why one song");
        eq(I18n.sortDlgUnavailable(L,2,LIST),"",
         "610ui two available");
        eq(I18n.sortDlgUnavailable(L,0,PLS),
         "אין רשימות השמעה, אין מה למיין",
         "610ui why no playlists");
        eq(I18n.sortDlgUnavailable(L,1,PLS),"",
         "610ui one playlist available");
        // כותרת אפשרות: ✓ נוכחי / לא משתנה / לא זמין
        eq(I18n.sortDlgOptionLabel(S,1,1,10,LIST,
                false,"קצר קודם"),
         "✓ קצר קודם — המיון הנוכחי","610ui label current");
        eq(I18n.sortDlgOptionLabel(S,3,0,10,LIST,
                true,"שם"),
         "↕ שם — הסדר לא ישתנה","610ui label same");
        eq(I18n.sortDlgOptionLabel(L,2,0,1,LIST,
                false,"קצר"),
         "↕ קצר — לא זמין כרגע","610ui label unavailable");
        eq(I18n.sortDlgOptionLabel(L,1,0,3,PLS,
                true,"שם"),
         "↕ שם","610ui label playlists");
        // סיומת כפתור
        eq(I18n.sortDlgButtonSuffix(S,0,0,10,LIST,
                false,true),
         "המיון הנוכחי ✓","610ui btn current");
        eq(I18n.sortDlgButtonSuffix(S,1,0,10,LIST,
                false,false),
         "הראשון ישתנה","610ui btn first changes");
        eq(I18n.sortDlgButtonSuffix(S,1,0,10,LIST,
                false,true),
         "הראשון נשאר, הסדר משתנה","610ui btn first stays");
        eq(I18n.sortDlgButtonSuffix(S,1,0,10,LIST,
                true,true),
         "הסדר לא ישתנה","610ui btn same");
        eq(I18n.sortDlgButtonSuffix(L,1,0,1,LIST,
                false,false),
         "אין מה למיין","610ui btn unavailable");
        eq(I18n.sortDlgButtonSuffix(L,1,0,3,PLS,
                false,false),
         "בתוך כל רשימה","610ui btn playlists");
        // יעד כן לפני הקשה
        ok(I18n.sortDlgOptionTarget(S,1,0,10,LIST,
                false,false,false,"y",false)
         .contains("ראשון יהיה: y"),
         "610ui target first will be");
        ok(I18n.sortDlgOptionTarget(S,1,0,10,LIST,
                false,false,false,"",false)
         .contains("הסדר ישתנה מיד"),
         "610ui target changes now");
        ok(I18n.sortDlgOptionTarget(S,1,0,10,LIST,
                false,false,true,"",false)
         .contains("הראשון לא משתנה, שאר הסדר משתנה"),
         "610ui target rest changes");
        ok(I18n.sortDlgOptionTarget(S,1,0,10,LIST,
                false,false,false,"",false)
         .contains("אפשר לחזור למיון הקודם כאן"),
         "610ui target undo here");
        ok(I18n.sortDlgOptionTarget(S,0,0,10,LIST,
                false,true,true,"",false)
         .contains("זה המיון הנוכחי ✓"),
         "610ui target current");
        ok(I18n.sortDlgOptionTarget(S,0,0,10,LIST,
                false,true,true,"",false)
         .contains("הקשה עליו לא משנה את הסדר"),
         "610ui target current tap");
        ok(I18n.sortDlgOptionTarget(S,3,0,10,LIST,
                false,true,true,"",false)
         .contains("הסדר לא ישתנה"),
         "610ui target same order");
        ok(I18n.sortDlgOptionTarget(S,3,0,10,LIST,
                false,true,true,"",false)
         .contains("הבחירה תישמר"),
         "610ui target choice kept");
        ok(I18n.sortDlgOptionTarget(S,3,0,10,LIST,
                true,true,true,"",false)
         .contains("הבחירה תחול כשהמסנן ישתנה"),
         "610ui target fixed applies later");
        ok(I18n.sortDlgOptionTarget(S,3,0,10,LIST,
                true,true,true,"",false)
         .contains("הסדר לא ישתנה עכשיו"),
         "610ui target fixed now");
        ok(I18n.sortDlgOptionTarget(L,1,0,3,PLS,
                false,false,false,"",false)
         .contains("הסדר ייראה בפתיחת רשימה"),
         "610ui target playlists");
        ok(I18n.sortDlgOptionTarget(L,1,0,1,LIST,
                false,false,false,"",false)
         .contains("שיר אחד, אין מה למיין"),
         "610ui target unavailable why");
        // מקטע, חזרה, הודעת שינוי
        eq(I18n.sortDlgSectionTarget(S,10,LIST,false),
         "הקשה על מיון מסדרת מיד"
         +" · הדיאלוג נשאר פתוח","610ui section");
        ok(I18n.sortDlgSectionTarget(S,10,LIST,true)
         .contains("הבחירה תחול כשהמסנן ישתנה"),
         "610ui section fixed");
        eq(I18n.sortDlgSectionTarget(L,0,LIST,false),
         "אין שירים, אין מה למיין","610ui section empty");
        eq(I18n.sortDlgUndoLabel("שם"),
         "↩ חזרה למיון הקודם: שם","610ui undo label");
        ok(I18n.sortDlgUndoTarget(L,10,LIST,"")
         .contains("הסדר יחזור למיון הקודם"),
         "610ui undo target");
        ok(I18n.sortDlgUndoTarget(L,10,LIST,"y")
         .contains("ראשון יהיה: y"),
         "610ui undo first");
        eq(I18n.sortDlgChangedText("שם","",10,LIST,
                true,false),
         "המיון עכשיו: שם · הסדר לא השתנה",
         "610ui changed same");
        ok(I18n.sortDlgChangedText("שם","y",10,LIST,
                false,false).contains("ראשון: y"),
         "610ui changed first");
        ok(I18n.sortDlgChangedText("שם","",3,PLS,
                false,false).contains("בתוך כל רשימה"),
         "610ui changed playlists");
        // EN/AR מלא וכשר נקי בכל שילוב מצבים;
        // שם מיון ושם שיר מצייני מקום x/y
        for(int kind:new int[]{S,L})
         for(int count:new int[]{0,1,2,10})
          for(int ctx:new int[]{LIST,PLS})
           for(boolean fixed:new boolean[]{true,false})
            for(boolean same:new boolean[]{true,false})
             for(boolean sameFirst:new boolean[]{true,false})
              for(int idx:new int[]{0,1})
               for(int cur:new int[]{0,1}){
            String tag="610ui "+kind+"/"+count+"/"+ctx
             +fixed+same+sameFirst+idx+cur;
            clean(I18n.sortDlgStateText(kind,count,"x",
             "y",ctx,fixed,true),tag+" state");
            clean(I18n.sortDlgPreviewText(kind,count,
             ctx,"y",fixed),tag+" preview");
            clean(I18n.sortDlgOptionLabel(kind,idx,cur,
             count,ctx,same,"x"),tag+" label");
            clean(I18n.sortDlgButtonSuffix(kind,idx,cur,
             count,ctx,same,sameFirst),tag+" btn");
            clean(I18n.sortDlgOptionTarget(kind,idx,cur,
             count,ctx,fixed,same,sameFirst,"y",sameFirst),
             tag+" target");
            clean(I18n.sortDlgSectionTarget(kind,count,
             ctx,fixed),tag+" section");
            clean(I18n.sortDlgUndoLabel("x"),
             tag+" undo label");
            clean(I18n.sortDlgUndoTarget(kind,count,ctx,
             "y"),tag+" undo target");
            clean(I18n.sortDlgChangedText("x","y",count,
             ctx,same,fixed),tag+" changed");
            String why=I18n.sortDlgUnavailable(kind,
             count,ctx);
            if(!why.isEmpty())clean(why,tag+" why");
           }
        for(int kind:new int[]{S,L})
         for(int i=0;i<I18n.sortDlgOptionCount(kind);i++)
          clean(I18n.sortDlgOptionName(kind,i),
           "610ui name "+kind+"/"+i);
        clean("הראשון עכשיו","610ui preview head");
        clean("אפשרויות מיון","610ui options head");
        clean("מיון תוצאות","610ui title search");
        clean("מיון ספרייה","610ui title library");
        clean("זה כבר המיון הנוכחי","610ui toast current");
        clean("לא זמין כרגע","610ui unavailable suffix");
        clean("הקשה מבטלת","610ui undo tap");
        // מקור: דיאלוג אחד לשני הכפתורים, בלי
        // הרשימות העיוורות, עם כל חלקי UI60.7-60.9
        try{
            String main610=new String(
             java.nio.file.Files.readAllBytes(
              java.nio.file.Paths.get(
               "src/com/shirarabic/app/MainActivity.java")),
             java.nio.charset.StandardCharsets.UTF_8);
            String[] has610={
             "showSortDialog(false, v));",
             "showSortDialog(true, v));",
             "private void showSortDialog(boolean library,",
             "private SortDlgSnap sortDlgSnap(boolean library)",
             "Logic.filterSort(base,",
             "Logic.rankSongs(out, lastQuery,",
             "libraryCategoryPool()",
             "Logic.sortSongs(\n                Logic.filterSongs(allSaved, libraryQuery),",
             ".sortDlgStateText(kind, snap.count,",
             ".sortDlgPreviewText(kind, snap.count,",
             ".sortDlgOptionLabel(kind, i,",
             ".sortDlgOptionTarget(kind, i,",
             ".sortDlgButtonSuffix(",
             ".sortDlgUnavailable(",
             ".sortDlgUndoLabel(",
             ".sortDlgUndoTarget(kind,",
             ".sortDlgChangedText(",
             "dlSaveHead(box,",
             "dlSaveTargetView(box);",
             "dlSaveButton(box,",
             "dlSaveApplyText(optionsTarget,",
             "dlSaveApply(optBtns[i], btnText, desc,",
             "syncIconTooltip(optBtns[i]);",
             "toast(why, Toast.LENGTH_LONG);",
             "renderResults(lastResults);",
             "renderLibraryBody();",
             "restoreFocus(sortBtn);",
             "uiHandler.removeCallbacks(tick);",
             "setMinimumHeight(dp(48));",
             "ACCESSIBILITY_LIVE_REGION_POLITE",
             "preview.setSingleLine(false);"};
            for(String u610:has610)
             ok(main610.contains(u610),
              "610ui source "+u610);
            String[] gone610={
             ".setSingleChoiceItems(sorts",
             "String[] sorts =",
             "String[] sortLabels =",
             "dlg().setTitle(\"מיון\")"};
            for(String u610:gone610)
             ok(!main610.contains(u610),
              "610ui gone "+u610);
            int from610=main610.indexOf(
             "private void showSortDialog");
            int to610=main610.indexOf(
             "private void showDownloadOptions",
             from610);
            String body610=from610>=0&&to610>from610
             ?main610.substring(from610,to610):"";
            ok(!body610.isEmpty()
             &&body610.contains("dp(48)")
             &&body610.contains("setContentDescription")
             &&body610.contains("effectiveFontPercent()")
             &&body610.contains("dlSaveApply(")
             &&body610.contains("dlSaveApplyText(")
             &&body610.contains("toast(why,")
             &&body610.contains("restoreFocus(")
             &&body610.contains("sortPrevious[0]")
             &&!body610.contains("setItems(")
             &&!body610.contains("setSingleChoiceItems(")
             &&!body610.contains("ImageView")
             &&!body610.contains("\"תמונות\"")
             &&!body610.contains("\"וידאו\"")
             &&!body610.contains("\"רומנטי\""),
             "610ui dialog 48dp clean no images");
        }catch(Exception e610){
            ok(false,"610ui source "+e610);
        }
        return TestMain.passed-before;
    }
}
