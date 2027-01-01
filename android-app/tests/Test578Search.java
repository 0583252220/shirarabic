package com.shirarabic.app;
import java.util.*;
// 57.8 search tests: fashion on the singer's name.
final class Test578Search {
    static void eq(Object g,Object w,String n){TestMain.eq(g,w,n);}
    static void ok(boolean c,String n){TestMain.ok(c,n);}

    static int run(){
        int failedBefore=TestMain.failed;
        // SEARCH57.8: אופנה/תצוגת־אופנה על שם הזמר
        String[] noise578={"فيروز أزياء",
         "فيروز بأزياء","فيروز والأزياء",
         "فيروز للأزياء","أزياء فيروز",
         "فيروز موضة","فيروز عرض أزياء",
         "فيروز عروض أزياء","فيروز صورة أزياء",
         "Fairuz fashion","Fairuz fashion show",
         "Fairuz fashion photo",
         "פיירוז אופנה","פיירוז באופנה",
         "פיירוז לאופנה","פיירוז האופנה",
         "פיירוז תצוגת אופנה"};
        for(String t578:noise578){
         ok(Logic.noise54Hit(t578,"פיירוז"),
          "578 noise "+t578);
         ok(Logic.playlistNoiseTitle(t578,"פיירוז"),
          "578 album "+t578);
         ok(!Logic.isArabicSong(new Song("x",t578,"قناة",240),
          "فيروز","פיירוז"),"578 gate "+t578);
        }
        eq(Logic.cleanSuggestions(Arrays.asList(
         "فيروز أزياء","Fairuz fashion",
         "פיירוז אופנה","فيروز نسم علينا الهوى"),
         "פיירוז"),
         Arrays.asList("فيروز نسم علينا الهوى"),
         "578 suggestions");
        ok(!Logic.playlistBelongsToArtist(
         "ألبوم فيروز أزياء","","فيروز","פיירוז"),
         "578 artist album ar fashion");
        ok(!Logic.playlistBelongsToArtist(
         "אלבום פיירוז אופנה","","فيروز","פיירוז"),
         "578 artist album he fashion");
        ok(!Logic.playlistBelongsToArtist(
         "Fairuz fashion album","","فيروز","פיירוז"),
         "578 artist album latin fashion");
        ok(!Logic.playlistBelongsToArtist(
         "ألبوم فيروز عرض أزياء","","فيروز","פיירוז"),
         "578 artist album fashion show");
        ok(Logic.playlistBelongsToArtist(
         "ألبوم فيروز نسم علينا الهوى","","فيروز","פיירוז"),
         "578 artist album real kept");
        ok(Logic.playlistBelongsToArtist(
         "ألبوم فيروز نسم تصميم الأزياء","","فيروز","פיירוז"),
         "578 artist album credit kept");
        // בקשה מפורשת בכל כתב נשמרת בין־כתבית
        ok(!Logic.noise54Hit("فيروز أزياء",
         "fairuz fashion"),"578 explicit latin saves ar");
        ok(!Logic.noise54Hit("Fairuz fashion",
         "פיירוז אופנה"),"578 explicit he saves latin");
        ok(!Logic.noise54Hit("פיירוז אופנה",
         "فيروز أزياء"),"578 explicit ar saves he");
        ok(!Logic.noise54Hit("فيروز صورة أزياء",
         "fairuz fashion"),
         "578 explicit fashion saves photo title");
        ok(!Logic.noise54Hit("فيروز عرض أزياء",
         "fairuz fashion"),
         "578 explicit fashion saves show title");
        ok(!Logic.noise54Hit("Fairuz fashion show",
         "פיירוז תצוגת אופנה"),
         "578 explicit he show saves latin show");
        ok(!Logic.noise54Hit("فيروز أزياء",
         "פיירוז באופנה"),
         "578 explicit he prefixed saves ar");
        ok(Logic.isArabicSong(new Song("x",
         "Fairuz fashion","قناة",240),
         Logic.queryToArabic("fairuz fashion"),
         "fairuz fashion"),"578 explicit gate kept");
        ok(Logic.isArabicSong(new Song("x",
         "فيروز أزياء","قناة",240),
         Logic.queryToArabic("fairuz fashion"),
         "fairuz fashion"),
         "578 explicit gate ar title latin query");
        ok(!Logic.playlistNoiseTitle("Fairuz fashion",
         "fairuz fashion"),"578 explicit album kept");
        eq(Logic.cleanSuggestions(Arrays.asList(
         "فيروز أزياء","فيروز نسم علينا الهوى"),
         "fairuz fashion"),
         Arrays.asList("فيروز أزياء",
          "فيروز نسم علينا الهوى"),
         "578 explicit suggestions kept");
        // לא מצילה רעש אחר ולהפך
        ok(Logic.noise54Hit("فيروز ملصقات",
         "fairuz fashion"),
         "578 fashion does not save stickers");
        ok(Logic.noise54Hit("Fairuz fashion",
         "fairuz sticker"),
         "578 sticker does not save fashion");
        ok(Logic.playlistNoiseTitle("Fairuz wallpaper",
         "fairuz fashion"),
         "578 fashion does not save wallpaper");
        ok(Logic.noise54Hit("Fairuz fashion",
         "fairuz wallpaper"),
         "578 wallpaper does not save fashion");
        ok(Logic.noise54Hit("فيروز صور",
         "fairuz fashion"),
         "578 fashion does not save photos");
        ok(Logic.noise54Hit("Fairuz fashion",
         "fairuz photos"),
         "578 photos does not save fashion");
        ok(Logic.noise54Hit("فيروز مجوهرات",
         "fairuz fashion"),
         "578 fashion does not save jewelry");
        ok(Logic.noise54Hit("Fairuz fashion",
         "fairuz jewelry"),
         "578 jewelry does not save fashion");
        ok(Logic.playlistNoiseTitle("Fairuz makeup",
         "fairuz fashion"),
         "578 fashion does not save makeup");
        ok(Logic.noise54Hit("Fairuz fashion",
         "fairuz makeup"),
         "578 makeup does not save fashion");
        ok(Logic.noise54Hit("Fairuz design",
         "fairuz fashion design"),
         "578 fashion credit query not design request");
        ok(Logic.noise54Hit("فيروز تصميم",
         "فيروز تصميم الأزياء"),
         "578 fashion credit ar not design request");
        ok(Logic.noise54Hit("פיירוז עיצוב",
         "פיירוז עיצוב אופנה"),
         "578 fashion credit he not design request");
        ok(Logic.noise54Hit("فيروز صور",
         "فيروز صورة أزياء"),
         "578 fashion photo query not photos request");
        ok(Logic.noise54Hit("Fairuz photos",
         "fairuz fashion photo"),
         "578 fashion photo query not photos latin");
        ok(Logic.noise54Hit("فيروز صورة أزياء",
         "فيروز صور"),
         "578 photos does not save fashion photo");
        ok(!Logic.isArabicSong(new Song("x",
         "فيروز أزياء مقابلة","قناة",240),
         Logic.queryToArabic("fairuz fashion"),
         "fairuz fashion"),
         "578 fashion does not save interview");
        // כוונות בלי ערבית מזויפת
        ok(Logic.queryToArabic("fairuz fashion")
         .contains("أزياء"),"578 intent latin fashion");
        ok(Logic.queryToArabic("fairuz fashion show")
         .contains("عرض أزياء"),"578 intent fashion show");
        ok(Logic.queryToArabic("fairuz fashion design")
         .contains("تصميم الأزياء"),
         "578 intent fashion design");
        ok(Logic.queryToArabic("פיירוז אופנה")
         .contains("أزياء"),"578 intent he fashion");
        ok(Logic.queryToArabic("פיירוז באופנה")
         .contains("أزياء"),
         "578 intent he prefixed fashion");
        ok(Logic.queryToArabic("פיירוז תצוגת אופנה")
         .contains("عرض أزياء"),
         "578 intent he fashion show");
        // עוברים
        String[] keep578={"فيروز نسم علينا الهوى",
         "فريد الأطرش حكاية غرامي",
         "فيروز نسم علينا الهوى بدون موسيقى",
         "فيروز صوت فقط","Fairuz radio edit",
         "فيروز نسم علينا الهوى تصميم الأزياء",
         "Fairuz fashion design",
         "פיירוז עיצוב אופנה",
         "فيروز أناقة","Fairuz elegant",
         "פיירוז אלגנטי","Fairuz fashionable"};
        for(String k578:keep578)
         ok(!Logic.noise54Hit(k578,"פיירוז"),
          "578 keep "+k578);
        ok(Logic.isArabicSong(new Song("x",
         "فريد الأطرش حكاية غرامي","قناة",240),
         "فريد الأطرش","פריד אל־אטרש"),
         "578 farid gate kept");
        ok(!Logic.hasShortVersionMarker(
         new Song("x","Fairuz fashion","c",240)),
         "578 fashion not short marker");
        ok(!Logic.hasShortVersionMarker(
         new Song("x","فيروز أزياء","c",240)),
         "578 fashion ar not short marker");
        ok(!Logic.wantsShortVersionQuery("fairuz fashion"),
         "578 fashion not short query");
        return TestMain.failed-failedBefore;
    }
}
