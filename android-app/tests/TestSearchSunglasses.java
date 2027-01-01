package com.shirarabic.app;
import java.util.*;
// Search tests: sunglasses/glasses on the singer's name.
final class TestSearchSunglasses {
    static void eq(Object g,Object w,String n){TestMain.eq(g,w,n);}
    static void ok(boolean c,String n){TestMain.ok(c,n);}

    static int run(){
        int failedBefore=TestMain.failed;
        // משקפי שמש/משקפיים על שם הזמר
        String[] noise={"فيروز نظارات شمسية",
         "فيروز بنظارات شمسية","فيروز والنظارات الشمسية",
         "فيروز للنظارات","فيروز بالنظارات",
         "فيروز نظارة شمسية","نظارات شمسية فيروز",
         "فيروز نظارات","فيروز صورة نظارات شمسية",
         "فيروز صور نظارات",
         "Fairuz sunglasses","Fairuz glasses",
         "Fairuz eyewear","Fairuz sunglasses photo",
         "פיירוז משקפי שמש","פיירוז במשקפי שמש",
         "פיירוז למשקפי שמש","פיירוז המשקפיים",
         "פיירוז משקפיים","פיירוז במשקפיים",
         "פיירוז תמונת משקפי שמש"};
        for(String t:noise){
         ok(Logic.noise54Hit(t,"פיירוז"),
          "sun noise "+t);
         ok(Logic.playlistNoiseTitle(t,"פיירוז"),
          "sun album "+t);
         ok(!Logic.isArabicSong(new Song("x",t,"قناة",240),
          "فيروز","פיירוז"),"sun gate "+t);
        }
        eq(Logic.cleanSuggestions(Arrays.asList(
         "فيروز نظارات شمسية","Fairuz sunglasses",
         "פיירוז משקפי שמש","فيروز نسم علينا الهوى"),
         "פיירוז"),
         Arrays.asList("فيروز نسم علينا الهوى"),
         "sun suggestions");
        ok(!Logic.playlistBelongsToArtist(
         "ألبوم فيروز نظارات شمسية","","فيروز","פיירוז"),
         "sun artist album ar sunglasses");
        ok(!Logic.playlistBelongsToArtist(
         "אלבום פיירוז משקפי שמש","","فيروز","פיירוז"),
         "sun artist album he sunglasses");
        ok(!Logic.playlistBelongsToArtist(
         "Fairuz sunglasses album","","فيروز","פיירוז"),
         "sun artist album latin sunglasses");
        ok(!Logic.playlistBelongsToArtist(
         "ألبوم فيروز صورة نظارات شمسية","","فيروز","פיירוז"),
         "sun artist album sunglasses photo");
        ok(Logic.playlistBelongsToArtist(
         "ألبوم فيروز نسم علينا الهوى","","فيروز","פיירוז"),
         "sun artist album real kept");
        ok(Logic.playlistBelongsToArtist(
         "ألبوم فيروز نسم تصميم النظارات الشمسية",
         "","فيروز","פיירוז"),
         "sun artist album credit kept");
        ok(Logic.playlistBelongsToArtist(
         "אלבום פיירוז נסם עיצוב משקפי שמש",
         "","فيروز","פיירוז"),
         "sun artist album he credit kept");
        // בקשה מפורשת בכל כתב נשמרת בין־כתבית
        ok(!Logic.noise54Hit("فيروز نظارات شمسية",
         "fairuz sunglasses"),"sun explicit latin saves ar");
        ok(!Logic.noise54Hit("Fairuz sunglasses",
         "פיירוז משקפי שמש"),"sun explicit he saves latin");
        ok(!Logic.noise54Hit("פיירוז משקפי שמש",
         "فيروز نظارات شمسية"),"sun explicit ar saves he");
        ok(!Logic.noise54Hit("فيروز صورة نظارات شمسية",
         "fairuz sunglasses"),
         "sun explicit sunglasses saves photo title");
        ok(!Logic.noise54Hit("Fairuz sunglasses photo",
         "פיירוז תמונת משקפי שמש"),
         "sun explicit he photo saves latin photo");
        ok(!Logic.noise54Hit("فيروز نظارات شمسية",
         "פיירוז במשקפי שמש"),
         "sun explicit he prefixed saves ar");
        ok(Logic.isArabicSong(new Song("x",
         "Fairuz sunglasses","قناة",240),
         Logic.queryToArabic("fairuz sunglasses"),
         "fairuz sunglasses"),"sun explicit gate kept");
        ok(Logic.isArabicSong(new Song("x",
         "فيروز نظارات شمسية","قناة",240),
         Logic.queryToArabic("fairuz sunglasses"),
         "fairuz sunglasses"),
         "sun explicit gate ar title latin query");
        ok(Logic.isArabicSong(new Song("x",
         "فيروز صورة نظارات شمسية","قناة",240),
         Logic.queryToArabic("fairuz sunglasses"),
         "fairuz sunglasses"),
         "sun explicit gate photo title kept");
        ok(Logic.isArabicSong(new Song("x",
         "فيروز نظارات شمسية","قناة",240),
         Logic.queryToArabic("פיירוז משקפי שמש"),
         "פיירוז משקפי שמש"),
         "sun explicit gate ar title he query");
        ok(!Logic.playlistNoiseTitle("Fairuz sunglasses",
         "fairuz sunglasses"),"sun explicit album kept");
        eq(Logic.cleanSuggestions(Arrays.asList(
         "فيروز نظارات شمسية","فيروز نسم علينا الهوى"),
         "fairuz sunglasses"),
         Arrays.asList("فيروز نظارات شمسية",
          "فيروز نسم علينا الهوى"),
         "sun explicit suggestions kept");
        // לא מצילה רעש אחר ולהפך
        ok(Logic.noise54Hit("فيروز ملصقات",
         "fairuz sunglasses"),
         "sun sunglasses does not save stickers");
        ok(Logic.noise54Hit("Fairuz sunglasses",
         "fairuz sticker"),
         "sun sticker does not save sunglasses");
        ok(Logic.playlistNoiseTitle("Fairuz wallpaper",
         "fairuz sunglasses"),
         "sun sunglasses does not save wallpaper");
        ok(Logic.noise54Hit("Fairuz sunglasses",
         "fairuz wallpaper"),
         "sun wallpaper does not save sunglasses");
        ok(Logic.noise54Hit("فيروز صور",
         "fairuz sunglasses"),
         "sun sunglasses does not save photos");
        ok(Logic.noise54Hit("Fairuz sunglasses",
         "fairuz photos"),
         "sun photos does not save sunglasses");
        ok(Logic.noise54Hit("فيروز عطر",
         "fairuz sunglasses"),
         "sun sunglasses does not save perfume");
        ok(Logic.noise54Hit("Fairuz sunglasses",
         "fairuz perfume"),
         "sun perfume does not save sunglasses");
        ok(Logic.noise54Hit("فيروز أزياء",
         "fairuz sunglasses"),
         "sun sunglasses does not save fashion");
        ok(Logic.noise54Hit("Fairuz sunglasses",
         "fairuz fashion"),
         "sun fashion does not save sunglasses");
        ok(Logic.playlistNoiseTitle("Fairuz makeup",
         "fairuz sunglasses"),
         "sun sunglasses does not save makeup");
        ok(Logic.noise54Hit("Fairuz sunglasses",
         "fairuz makeup"),
         "sun makeup does not save sunglasses");
        ok(Logic.noise54Hit("Fairuz design",
         "fairuz sunglasses design"),
         "sun credit query not design request");
        ok(Logic.noise54Hit("فيروز تصميم",
         "فيروز تصميم النظارات الشمسية"),
         "sun credit ar not design request");
        ok(Logic.noise54Hit("פיירוז עיצוב",
         "פיירוז עיצוב משקפי שמש"),
         "sun credit he not design request");
        ok(Logic.noise54Hit("فيروز صور",
         "فيروز صورة نظارات شمسية"),
         "sun photo query not photos request");
        ok(Logic.noise54Hit("Fairuz photos",
         "fairuz sunglasses photo"),
         "sun photo query not photos latin");
        ok(Logic.noise54Hit("فيروز صورة نظارات شمسية",
         "فيروز صور"),
         "sun photos does not save sunglasses photo");
        ok(!Logic.isArabicSong(new Song("x",
         "فيروز نظارات شمسية مقابلة","قناة",240),
         Logic.queryToArabic("fairuz sunglasses"),
         "fairuz sunglasses"),
         "sun sunglasses does not save interview");
        // כוונות בלי ערבית מזויפת
        ok(Logic.queryToArabic("fairuz sunglasses")
         .contains("نظارات شمسية"),"sun intent latin sunglasses");
        ok(Logic.queryToArabic("fairuz glasses")
         .contains("نظارات"),"sun intent latin glasses");
        ok(Logic.queryToArabic("fairuz sunglasses photo")
         .contains("صورة نظارات شمسية"),
         "sun intent sunglasses photo");
        ok(Logic.queryToArabic("fairuz sunglasses design")
         .contains("تصميم النظارات الشمسية"),
         "sun intent sunglasses design");
        ok(Logic.queryToArabic("פיירוז משקפי שמש")
         .contains("نظارات شمسية"),"sun intent he sunglasses");
        ok(Logic.queryToArabic("פיירוז במשקפי שמש")
         .contains("نظارات شمسية"),
         "sun intent he prefixed sunglasses");
        ok(Logic.queryToArabic("פיירוז משקפיים")
         .contains("نظارات"),"sun intent he glasses");
        ok(Logic.queryToArabic("פיירוז עיצוב משקפי שמש")
         .contains("تصميم النظارات الشمسية"),
         "sun intent he sunglasses design");
        ok(Logic.queryToArabic("פיירוז תמונת משקפי שמש")
         .contains("صورة نظارات شمسية"),
         "sun intent he sunglasses photo");
        // עוברים
        String[] keep={"فيروز نسم علينا الهوى",
         "فريد الأطرش حكاية غرامي",
         "فيروز نسم علينا الهوى بدون موسيقى",
         "فيروز صوت فقط","Fairuz radio edit",
         "فيروز نسم علينا الهوى تصميم النظارات الشمسية",
         "Fairuz sunglasses design",
         "פיירוז עיצוב משקפי שמש",
         "فيروز نظرة","فيروز عيون","فيروز الشمس",
         "Fairuz eyes","פיירוז עיניים"};
        for(String k:keep)
         ok(!Logic.noise54Hit(k,"פיירוז"),
          "sun keep "+k);
        ok(Logic.isArabicSong(new Song("x",
         "فريد الأطرش حكاية غرامي","قناة",240),
         "فريد الأطرش","פריד אל־אטרש"),
         "sun farid gate kept");
        ok(!Logic.hasShortVersionMarker(
         new Song("x","Fairuz sunglasses","c",240)),
         "sun sunglasses not short marker");
        ok(!Logic.hasShortVersionMarker(
         new Song("x","فيروز نظارات شمسية","c",240)),
         "sun sunglasses ar not short marker");
        ok(!Logic.wantsShortVersionQuery("fairuz sunglasses"),
         "sun sunglasses not short query");
        return TestMain.failed-failedBefore;
    }
}
