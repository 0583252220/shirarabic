package com.shirarabic.app;
// UI הצעות חיפוש: עברית מודגשת בצד אחד וערבית
// בצד ממול כמו באתרים, החיפוש עצמו בערבית.
// רשת לא מאבדת את הערבית המקורית בהמרה לעברית.
final class Test612Ui {
    static void eq(Object g,Object w,String n){TestMain.eq(g,w,n);}
    static void ok(boolean c,String n){TestMain.ok(c,n);}
    static boolean hasHebrew(String s){
        for(int i=0;i<s.length();i++){
            char c=s.charAt(i);
            if(c>='א'&&c<='ת')return true;
        }
        return false;
    }
    static boolean hasArabic(String s){
        for(int i=0;i<s.length();i++){
            char c=s.charAt(i);
            if(c>='؀'&&c<='ۿ')return true;
        }
        return false;
    }
    static void pair(String[] p,String he,String ar,String n){
        eq(p[0],he,n+" he");
        eq(p[1],ar,n+" ar");
        ok(hasHebrew(p[0])&&!hasArabic(p[0]),
         n+" he side hebrew only");
        ok(hasArabic(p[1])&&!hasHebrew(p[1]),
         n+" ar side arabic only");
        clean(I18n.suggestionDesc(p),n+" desc");
        eq(I18n.suggestionSearchQuery(p),ar,
         n+" search in arabic");
    }
    static void clean(String s,String n){
        ok(!s.contains("תמונות")&&!s.contains("וידאו")
         &&!s.contains("רומנטי"),n+" kosher clean");
    }
    static int run(){
        int before=TestMain.passed;
        // מקומי עברי: עברית כפי שהיא, ערבית מולה;
        // זמר מוכר מקבל ערבית מדויקת מהקטלוג
        pair(I18n.suggestionPair("פיירוז",false),
         "פיירוז","فيروز","612ui local fairuz");
        pair(I18n.suggestionPair("אום כולתום",false),
         "אום כולתום","أم كلثوم","612ui local umm");
        pair(I18n.suggestionPair(
         "פריד אלאטרש חכאית גרמי",false),
         "פריד אלאטרש חכאית גרמי",
         "فريد الأطرش حكاية غرامي","612ui local chip");
        pair(I18n.suggestionPair(
         "פיירוז נסם עלינא אלהווא",false),
         "פיירוז נסם עלינא אלהווא",
         "فيروز نسم علينا الهوى","612ui local song");
        // מקומי מהיסטוריה בערבית/לטינית: תעתיק עברי
        // כפי ששרים מול הערבית, לא צד ריק
        pair(I18n.suggestionPair("فيروز",false),
         "פיירוז","فيروز","612ui local arabic hist");
        pair(I18n.suggestionPair("Fairuz",false),
         "פיירוז","فيروز","612ui local latin hist");
        // מצב־רוח מקומי: ערבית אמיתית מול העברית
        String[] mood=I18n.suggestionPair("ערב של טרב",false);
        eq(mood[0],"ערב של טרב","612ui mood he");
        ok(hasArabic(mood[1])&&!hasHebrew(mood[1]),
         "612ui mood ar: "+mood[1]);
        // רשת: ערבית מקורית נשמרת בדיוק, עברית תעתיק
        pair(I18n.suggestionPair("حكاية غرامي",true),
         "חכאית גרמי","حكاية غرامي","612ui net song");
        pair(I18n.suggestionPair("أم كلثوم انت عمري",true),
         "אום כולתום אינתה עומרי","أم كلثوم انت عمري",
         "612ui net umm");
        pair(I18n.suggestionPair("فيروز نسم علينا الهوى",true),
         "פיירוז נסם עלינא אלהווא",
         "فيروز نسم علينا الهوى","612ui net fairuz");
        // רשת שחזרה לטינית/עברית לא מאבדת צד
        pair(I18n.suggestionPair("fairuz",true),
         "פיירוז","فيروز","612ui net latin");
        pair(I18n.suggestionPair("פיירוז",true),
         "פיירוז","فيروز","612ui net hebrew");
        // ריקים לא ממציאים הצעה
        eq(I18n.suggestionPair(null,false)[0],"",
         "612ui null he");
        eq(I18n.suggestionPair("  ",true)[1],"",
         "612ui blank ar");
        // מיזוג: מקומי קודם, כפילות עברית/ערבית
        // נופלת, תקרה נשמרת
        java.util.List<String[]> merged=
         I18n.suggestionPairs(
          java.util.Arrays.asList("פיירוז"),
          java.util.Arrays.asList("فيروز",
           "فيروز نسم علينا الهوى","حكاية غرامي",
           "أم كلثوم","صباح فخري"),
          Logic.SUGGESTIONS_MAX);
        eq(merged.size(),Logic.SUGGESTIONS_MAX,
         "612ui merged cap");
        eq(merged.get(0)[0],"פיירוז","612ui merged local first");
        eq(merged.get(1)[1],"فيروز نسم علينا الهوى",
         "612ui merged net kept");
        int fairuzCount=0;
        for(String[] p:merged)
            if("فيروز".equals(p[1]))fairuzCount++;
        eq(fairuzCount,1,"612ui merged dedup arabic");
        eq(I18n.suggestionPairs(null,null,4).size(),0,
         "612ui merged nulls");
        eq(I18n.suggestionPairs(
         java.util.Arrays.asList("פיירוז"),null,0).size(),0,
         "612ui merged zero cap");
        // TalkBack קורא שתיהן, חיפוש בערבית, נפילה
        // כנה לעברית כשאין ערבית
        eq(I18n.suggestionDesc(
         new String[]{"פיירוז","فيروز"}),
         "פיירוז — فيروز","612ui desc both");
        eq(I18n.suggestionDesc(
         new String[]{"פיירוז",""}),"פיירוז",
         "612ui desc he only");
        eq(I18n.suggestionDesc(null),"","612ui desc null");
        eq(I18n.suggestionSearchQuery(
         new String[]{"פיירוז",""}),"פיירוז",
         "612ui search fallback he");
        eq(I18n.suggestionSearchQuery(null),"",
         "612ui search null");
        // EN/AR לא נשבר: התחלה ימין בעברית/ערבית,
        // שמאל באנגלית, עברית תמיד בצד התחלה
        ok(I18n.suggestionStartIsRight("he"),
         "612ui start right he");
        ok(I18n.suggestionStartIsRight("ar"),
         "612ui start right ar");
        ok(!I18n.suggestionStartIsRight("en"),
         "612ui start left en");
        // מקור: שורה דקה 48dp, עברית התחלה מודגשת,
        // ערבית ממול, בלי חיתוך, לחיצה סוגרת מיד
        // ומחפשת בערבית בלי לברוח חזרה
        try{
            String main612=new String(
             java.nio.file.Files.readAllBytes(
              java.nio.file.Paths.get(
               "src/com/shirarabic/app/MainActivity.java")),
             java.nio.charset.StandardCharsets.UTF_8);
            String[] has612={
             "I18n.suggestionPairs(",
             "renderSuggestions(List<String[]> sug)",
             "I18n.suggestionStartIsRight(lang())",
             "row.setMinimumHeight(dp(48));",
             "translitTypeface(true)",
             "Gravity.START",
             "Gravity.END",
             "View.TEXT_DIRECTION_RTL",
             "heView.setSingleLine(false);",
             "arView.setSingleLine(false);",
             "I18n.suggestionDesc(pair)",
             "IMPORTANT_FOR_ACCESSIBILITY_NO",
             "pressableRow(row);",
             "uiHandler.removeCallbacks(pendingSearch);",
             "activeSuggestionControl.cancel();",
             "renderSuggestions(new ArrayList<>());",
             "doSearch(I18n.suggestionSearchQuery(picked));"};
            for(String u612:has612)
             ok(main612.contains(u612),
              "612ui source "+u612);
            String[] gone612={
             "renderSuggestions(List<String> sug)",
             "String he = Translit.arabicToHebrew(v);",
             "button(\"⌕ \" + v"};
            for(String u612:gone612)
             ok(!main612.contains(u612),
              "612ui gone "+u612);
            int from612=main612.indexOf(
             "private void fetchSuggestions");
            int to612=main612.indexOf(
             "private void setSearchStatus",from612);
            String body612=from612>=0&&to612>from612
             ?main612.substring(from612,to612):"";
            ok(!body612.isEmpty()
             &&body612.contains("dp(48)")
             &&body612.contains("suggestionPairs(")
             &&body612.contains("pendingSearch = null;")
             &&body612.contains(
              "activeSuggestionControl = null;")
             &&!body612.contains("ImageView")
             &&!body612.contains("HorizontalScrollView")
             &&!body612.contains("\"תמונות\"")
             &&!body612.contains("\"וידאו\"")
             &&!body612.contains("\"רומנטי\"")
             &&!body612.contains("setEllipsize"),
             "612ui rows 48dp clean no images");
            // סגירה לפני חיפוש בתוך הלחיצה עצמה
            int click612=body612.indexOf(
             "row.setOnClickListener");
            String clickBody=click612>=0
             ?body612.substring(click612):"";
            ok(clickBody.indexOf(
              "renderSuggestions(new ArrayList<>());")>=0
             &&clickBody.indexOf(
              "renderSuggestions(new ArrayList<>());")
              <clickBody.indexOf("doSearch("),
             "612ui click closes before search");
        }catch(Exception e612){
            ok(false,"612ui source "+e612);
        }
        return TestMain.passed-before;
    }
}
