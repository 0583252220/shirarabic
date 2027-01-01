package com.shirarabic.app;
import java.util.*;
// 57.9 search tests: perfume on the singer's name.
final class Test579Search {
    static void eq(Object g,Object w,String n){TestMain.eq(g,w,n);}
    static void ok(boolean c,String n){TestMain.ok(c,n);}

    static int run(){
        int failedBefore=TestMain.failed;
        // SEARCH57.9: בושם/פרפיום על שם הזמר
        String[] noise579={"فيروز عطر",
         "فيروز بعطر","فيروز والعطر",
         "فيروز للعطر","فيروز بالعطر",
         "فيروز عطور","عطر فيروز",
         "فيروز صورة عطر","فيروز صور عطر",
         "Fairuz perfume","Fairuz perfumes",
         "Fairuz perfume photo",
         "פיירוז בושם","פיירוז בבושם",
         "פיירוז לבושם","פיירוז הבושם",
         "פיירוז בשמים","פיירוז פרפיום",
         "פיירוז תמונת בושם"};
        for(String t579:noise579){
         ok(Logic.noise54Hit(t579,"פיירוז"),
          "579 noise "+t579);
         ok(Logic.playlistNoiseTitle(t579,"פיירוז"),
          "579 album "+t579);
         ok(!Logic.isArabicSong(new Song("x",t579,"قناة",240),
          "فيروز","פיירוז"),"579 gate "+t579);
        }
        eq(Logic.cleanSuggestions(Arrays.asList(
         "فيروز عطر","Fairuz perfume",
         "פיירוז בושם","فيروز نسم علينا الهوى"),
         "פיירוז"),
         Arrays.asList("فيروز نسم علينا الهوى"),
         "579 suggestions");
        ok(!Logic.playlistBelongsToArtist(
         "ألبوم فيروز عطر","","فيروز","פיירוז"),
         "579 artist album ar perfume");
        ok(!Logic.playlistBelongsToArtist(
         "אלבום פיירוז בושם","","فيروز","פיירוז"),
         "579 artist album he perfume");
        ok(!Logic.playlistBelongsToArtist(
         "Fairuz perfume album","","فيروز","פיירוז"),
         "579 artist album latin perfume");
        ok(!Logic.playlistBelongsToArtist(
         "ألبوم فيروز صورة عطر","","فيروز","פיירוז"),
         "579 artist album perfume photo");
        ok(Logic.playlistBelongsToArtist(
         "ألبوم فيروز نسم علينا الهوى","","فيروز","פיירוז"),
         "579 artist album real kept");
        ok(Logic.playlistBelongsToArtist(
         "ألبوم فيروز نسم تصميم العطر","","فيروز","פיירוז"),
         "579 artist album credit kept");
        ok(Logic.playlistBelongsToArtist(
         "ألبوم فيروز عطر الحبيب","","فيروز","פיירוז"),
         "579 artist album lyric kept");
        // בקשה מפורשת בכל כתב נשמרת בין־כתבית
        ok(!Logic.noise54Hit("فيروز عطر",
         "fairuz perfume"),"579 explicit latin saves ar");
        ok(!Logic.noise54Hit("Fairuz perfume",
         "פיירוז בושם"),"579 explicit he saves latin");
        ok(!Logic.noise54Hit("פיירוז בושם",
         "فيروز عطر"),"579 explicit ar saves he");
        ok(!Logic.noise54Hit("فيروز صورة عطر",
         "fairuz perfume"),
         "579 explicit perfume saves photo title");
        ok(!Logic.noise54Hit("Fairuz perfume photo",
         "פיירוז תמונת בושם"),
         "579 explicit he photo saves latin photo");
        ok(!Logic.noise54Hit("فيروز عطر",
         "פיירוז בבושם"),
         "579 explicit he prefixed saves ar");
        ok(Logic.isArabicSong(new Song("x",
         "Fairuz perfume","قناة",240),
         Logic.queryToArabic("fairuz perfume"),
         "fairuz perfume"),"579 explicit gate kept");
        ok(Logic.isArabicSong(new Song("x",
         "فيروز عطر","قناة",240),
         Logic.queryToArabic("fairuz perfume"),
         "fairuz perfume"),
         "579 explicit gate ar title latin query");
        ok(Logic.isArabicSong(new Song("x",
         "فيروز صورة عطر","قناة",240),
         Logic.queryToArabic("fairuz perfume"),
         "fairuz perfume"),
         "579 explicit gate photo title kept");
        ok(!Logic.playlistNoiseTitle("Fairuz perfume",
         "fairuz perfume"),"579 explicit album kept");
        eq(Logic.cleanSuggestions(Arrays.asList(
         "فيروز عطر","فيروز نسم علينا الهوى"),
         "fairuz perfume"),
         Arrays.asList("فيروز عطر",
          "فيروز نسم علينا الهوى"),
         "579 explicit suggestions kept");
        // לא מצילה רעש אחר ולהפך
        ok(Logic.noise54Hit("فيروز ملصقات",
         "fairuz perfume"),
         "579 perfume does not save stickers");
        ok(Logic.noise54Hit("Fairuz perfume",
         "fairuz sticker"),
         "579 sticker does not save perfume");
        ok(Logic.playlistNoiseTitle("Fairuz wallpaper",
         "fairuz perfume"),
         "579 perfume does not save wallpaper");
        ok(Logic.noise54Hit("Fairuz perfume",
         "fairuz wallpaper"),
         "579 wallpaper does not save perfume");
        ok(Logic.noise54Hit("فيروز صور",
         "fairuz perfume"),
         "579 perfume does not save photos");
        ok(Logic.noise54Hit("Fairuz perfume",
         "fairuz photos"),
         "579 photos does not save perfume");
        ok(Logic.noise54Hit("فيروز أزياء",
         "fairuz perfume"),
         "579 perfume does not save fashion");
        ok(Logic.noise54Hit("Fairuz perfume",
         "fairuz fashion"),
         "579 fashion does not save perfume");
        ok(Logic.noise54Hit("فيروز مجوهرات",
         "fairuz perfume"),
         "579 perfume does not save jewelry");
        ok(Logic.noise54Hit("Fairuz perfume",
         "fairuz jewelry"),
         "579 jewelry does not save perfume");
        ok(Logic.playlistNoiseTitle("Fairuz makeup",
         "fairuz perfume"),
         "579 perfume does not save makeup");
        ok(Logic.noise54Hit("Fairuz perfume",
         "fairuz makeup"),
         "579 makeup does not save perfume");
        ok(Logic.noise54Hit("Fairuz design",
         "fairuz perfume design"),
         "579 perfume credit query not design request");
        ok(Logic.noise54Hit("فيروز تصميم",
         "فيروز تصميم العطر"),
         "579 perfume credit ar not design request");
        ok(Logic.noise54Hit("פיירוז עיצוב",
         "פיירוז עיצוב בושם"),
         "579 perfume credit he not design request");
        ok(Logic.noise54Hit("فيروز صور",
         "فيروز صورة عطر"),
         "579 perfume photo query not photos request");
        ok(Logic.noise54Hit("Fairuz photos",
         "fairuz perfume photo"),
         "579 perfume photo query not photos latin");
        ok(Logic.noise54Hit("فيروز صورة عطر",
         "فيروز صور"),
         "579 photos does not save perfume photo");
        ok(!Logic.isArabicSong(new Song("x",
         "فيروز عطر مقابلة","قناة",240),
         Logic.queryToArabic("fairuz perfume"),
         "fairuz perfume"),
         "579 perfume does not save interview");
        // כוונות בלי ערבית מזויפת
        ok(Logic.queryToArabic("fairuz perfume")
         .contains("عطر"),"579 intent latin perfume");
        ok(Logic.queryToArabic("fairuz perfumes")
         .contains("عطور"),"579 intent latin perfumes");
        ok(Logic.queryToArabic("fairuz perfume photo")
         .contains("صورة عطر"),"579 intent perfume photo");
        ok(Logic.queryToArabic("fairuz perfume design")
         .contains("تصميم العطر"),
         "579 intent perfume design");
        ok(Logic.queryToArabic("פיירוז בושם")
         .contains("عطر"),"579 intent he perfume");
        ok(Logic.queryToArabic("פיירוז בבושם")
         .contains("عطر"),
         "579 intent he prefixed perfume");
        ok(Logic.queryToArabic("פיירוז בשמים")
         .contains("عطور"),"579 intent he perfumes");
        ok(Logic.queryToArabic("פיירוז פרפיום")
         .contains("عطر"),"579 intent he parfum");
        ok(Logic.queryToArabic("פיירוז עיצוב בושם")
         .contains("تصميم العطر"),
         "579 intent he perfume design");
        ok(Logic.queryToArabic("פיירוז תמונת בושם")
         .contains("صورة عطر"),
         "579 intent he perfume photo");
        // עוברים
        String[] keep579={"فيروز نسم علينا الهوى",
         "فريد الأطرش حكاية غرامي",
         "فيروز نسم علينا الهوى بدون موسيقى",
         "فيروز صوت فقط","Fairuz radio edit",
         "فيروز نسم علينا الهوى تصميم العطر",
         "Fairuz perfume design",
         "פיירוז עיצוב בושם",
         "فيروز عطر الحبيب",
         "فيروز مسك","Fairuz scent",
         "פיירוז ניחוח"};
        for(String k579:keep579)
         ok(!Logic.noise54Hit(k579,"פיירוז"),
          "579 keep "+k579);
        ok(Logic.isArabicSong(new Song("x",
         "فريد الأطرش حكاية غرامي","قناة",240),
         "فريد الأطرش","פריד אל־אטרש"),
         "579 farid gate kept");
        ok(Logic.isArabicSong(new Song("x",
         "فيروز عطر الحبيب","قناة",240),
         "فيروز عطر الحبيب","פיירוז"),
         "579 lyric gate kept");
        ok(!Logic.hasShortVersionMarker(
         new Song("x","Fairuz perfume","c",240)),
         "579 perfume not short marker");
        ok(!Logic.hasShortVersionMarker(
         new Song("x","فيروز عطر","c",240)),
         "579 perfume ar not short marker");
        ok(!Logic.wantsShortVersionQuery("fairuz perfume"),
         "579 perfume not short query");
        return TestMain.failed-failedBefore;
    }
}
