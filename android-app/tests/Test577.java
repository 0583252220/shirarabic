package com.shirarabic.app;
import java.util.*;
// 57.7 tests split out: TestMain hit the class-file constant limit.
final class Test577 {
    static void eq(Object g,Object w,String n){TestMain.eq(g,w,n);}
    static void ok(boolean c,String n){TestMain.ok(c,n);}

    static void tests577ui(){
        // UI57.7: סדרי נגינה לרשימה היו לוגיקה
        // ותרגומים בלי שום מסך; עכשיו דיאלוג סדר
        // נגינה עם שיר פתיחה וסיבות כנות לפני הקשה.
        Song a577=new Song("a","أ","Fairuz",300);
        Song b577=new Song("b","ب","Fairuz",100);
        Song a2_577=new Song("a","أ","Fairuz",300);
        ok(I18n.sameSongOrder(null,null),"577ui same null");
        ok(!I18n.sameSongOrder(null,
         Arrays.asList(a577)),"577ui same null list");
        ok(I18n.sameSongOrder(Arrays.asList(a577,b577),
         Arrays.asList(a2_577,b577)),"577ui same ids");
        ok(!I18n.sameSongOrder(Arrays.asList(a577,b577),
         Arrays.asList(b577,a577)),"577ui swapped");
        ok(!I18n.sameSongOrder(Arrays.asList(a577),
         Arrays.asList(a577,b577)),"577ui size differs");
        ok(!I18n.sameSongOrder(
         Arrays.asList(a577,(Song)null),
         Arrays.asList(a577,b577)),"577ui null element");
        eq(I18n.playOrderUnavailable(0,null,null),
         "אין שירים לנגן","577ui empty null");
        eq(I18n.playOrderUnavailable(0,
         new ArrayList<Song>(),null),
         "אין שירים לנגן","577ui empty list");
        eq(I18n.playOrderUnavailable(0,
         Arrays.asList(a577),Arrays.asList(a577)),
         "שיר אחד, אין מה לסדר","577ui one song");
        eq(I18n.playOrderUnavailable(2,
         Arrays.asList(a577),Arrays.asList(a577)),
         "שיר אחד, אין מה לסדר","577ui one song turns");
        eq(I18n.playOrderUnavailable(0,
         Arrays.asList(a577,b577),
         Arrays.asList(b577,a577)),"",
         "577ui shortest changes");
        eq(I18n.playOrderUnavailable(0,
         Arrays.asList(b577,a577),
         Arrays.asList(b577,a577)),
         "הרשימה כבר מהקצר לארוך","577ui already shortest");
        eq(I18n.playOrderUnavailable(1,
         Arrays.asList(a577,b577),
         Arrays.asList(a577,b577)),
         "הרשימה כבר מהארוך לקצר","577ui already longest");
        eq(I18n.playOrderUnavailable(1,
         Arrays.asList(b577,a577),
         Arrays.asList(a577,b577)),"",
         "577ui longest changes");
        Song c577=new Song("c","ج","Fairuz",200);
        Song d577=new Song("d","د","Fairuz",200);
        eq(I18n.playOrderUnavailable(0,
         Arrays.asList(c577,d577),
         Arrays.asList(c577,d577)),
         "אין משכים שונים לסדר לפיהם","577ui same durations");
        Song e577=new Song("e","ه","Fairuz",0);
        Song f577=new Song("f","و","Fairuz",0);
        eq(I18n.playOrderUnavailable(0,
         Arrays.asList(e577,f577),
         Arrays.asList(e577,f577)),
         "אין משכים שונים לסדר לפיהם","577ui unknown durations");
        eq(I18n.playOrderUnavailable(0,
         Arrays.asList(b577,e577),
         Arrays.asList(b577,e577)),
         "אין משכים שונים לסדר לפיהם","577ui one known duration");
        Song g577=new Song("g","ز"," fairuz ",200);
        eq(I18n.playOrderUnavailable(2,
         Arrays.asList(c577,g577),
         Arrays.asList(c577,g577)),
         "כל השירים מאותו זמר","577ui same singer");
        Song h577=new Song("h","ح","",200);
        Song i577=new Song("i","ط"," ",200);
        eq(I18n.playOrderUnavailable(2,
         Arrays.asList(h577,i577),
         Arrays.asList(h577,i577)),
         "כל השירים מאותו זמר","577ui empty channels");
        Song j577=new Song("j","ي","Umm Kulthum",200);
        eq(I18n.playOrderUnavailable(2,
         Arrays.asList(c577,j577),
         Arrays.asList(c577,j577)),
         "הרשימה כבר בתורות לפי זמר","577ui already turns");
        eq(I18n.playOrderUnavailable(2,
         Arrays.asList(c577,j577),
         Arrays.asList(j577,c577)),"",
         "577ui turns changes");
        String[] tr577={"סדר נגינה","↕ סדר נגינה",
         "↕ נגן בסדר אחר…","מתחיל ב־",
         "שיר אחד, אין מה לסדר","אין שירים לנגן",
         "אין משכים שונים לסדר לפיהם",
         "הרשימה כבר מהקצר לארוך",
         "הרשימה כבר מהארוך לקצר",
         "כל השירים מאותו זמר",
         "הרשימה כבר בתורות לפי זמר"};
        for(String s577:tr577){
         ok(!I18n.tr(s577,"en").equals(s577),
          "577ui en "+s577);
         ok(!I18n.tr(s577,"ar").equals(s577),
          "577ui ar "+s577);
        }
    }
    static void tests577search(){
        // SEARCH57.7: תכשיטים על שם הזמר
        String[] noise577={"فيروز مجوهرات",
         "فيروز بمجوهرات","فيروز والمجوهرات",
         "مجوهرات فيروز","فيروز صورة مجوهرات",
         "Fairuz jewelry","Fairuz jewellery",
         "Fairuz jewelry photo",
         "פיירוז תכשיטים","פיירוז בתכשיטים",
         "פיירוז לתכשיטים","פיירוז התכשיטים"};
        for(String t577:noise577){
         ok(Logic.noise54Hit(t577,"פיירוז"),
          "577 noise "+t577);
         ok(Logic.playlistNoiseTitle(t577,"פיירוז"),
          "577 album "+t577);
         ok(!Logic.isArabicSong(new Song("x",t577,"قناة",240),
          "فيروز","פיירוז"),"577 gate "+t577);
        }
        eq(Logic.cleanSuggestions(Arrays.asList(
         "فيروز مجوهرات","Fairuz jewelry",
         "פיירוז תכשיטים","فيروز نسم علينا الهوى"),
         "פיירוז"),
         Arrays.asList("فيروز نسم علينا الهوى"),
         "577 suggestions");
        ok(!Logic.playlistBelongsToArtist(
         "ألبوم فيروز مجوهرات","","فيروز","פיירוז"),
         "577 artist album ar jewelry");
        ok(!Logic.playlistBelongsToArtist(
         "אלבום פיירוז תכשיטים","","فيروز","פיירוז"),
         "577 artist album he jewelry");
        ok(!Logic.playlistBelongsToArtist(
         "Fairuz jewelry album","","فيروز","פיירוז"),
         "577 artist album latin jewelry");
        ok(Logic.playlistBelongsToArtist(
         "ألبوم فيروز نسم علينا الهوى","","فيروز","פיירוז"),
         "577 artist album real kept");
        ok(Logic.playlistBelongsToArtist(
         "ألبوم فيروز نسم تصميم المجوهرات","","فيروز","פיירוז"),
         "577 artist album credit kept");
        // בקשה מפורשת בכל כתב נשמרת בין־כתבית
        ok(!Logic.noise54Hit("فيروز مجوهرات",
         "fairuz jewelry"),"577 explicit latin saves ar");
        ok(!Logic.noise54Hit("Fairuz jewelry",
         "פיירוז תכשיטים"),"577 explicit he saves latin");
        ok(!Logic.noise54Hit("פיירוז תכשיטים",
         "فيروز مجوهرات"),"577 explicit ar saves he");
        ok(!Logic.noise54Hit("فيروز صورة مجوهرات",
         "fairuz jewelry"),
         "577 explicit jewelry saves photo title");
        ok(!Logic.noise54Hit("Fairuz jewellery",
         "fairuz jewelry"),"577 explicit saves jewellery");
        ok(!Logic.noise54Hit("فيروز مجوهرات",
         "פיירוז בתכשיטים"),
         "577 explicit he prefixed saves ar");
        ok(Logic.isArabicSong(new Song("x",
         "Fairuz jewelry","قناة",240),
         Logic.queryToArabic("fairuz jewelry"),
         "fairuz jewelry"),"577 explicit gate kept");
        ok(Logic.isArabicSong(new Song("x",
         "فيروز مجوهرات","قناة",240),
         Logic.queryToArabic("fairuz jewelry"),
         "fairuz jewelry"),
         "577 explicit gate ar title latin query");
        ok(!Logic.playlistNoiseTitle("Fairuz jewelry",
         "fairuz jewelry"),"577 explicit album kept");
        eq(Logic.cleanSuggestions(Arrays.asList(
         "فيروز مجوهرات","فيروز نسم علينا الهوى"),
         "fairuz jewelry"),
         Arrays.asList("فيروز مجوهرات",
          "فيروز نسم علينا الهوى"),
         "577 explicit suggestions kept");
        // לא מצילה רעש אחר ולהפך
        ok(Logic.noise54Hit("فيروز ملصقات",
         "fairuz jewelry"),
         "577 jewelry does not save stickers");
        ok(Logic.noise54Hit("Fairuz jewelry",
         "fairuz sticker"),
         "577 sticker does not save jewelry");
        ok(Logic.playlistNoiseTitle("Fairuz wallpaper",
         "fairuz jewelry"),
         "577 jewelry does not save wallpaper");
        ok(Logic.noise54Hit("Fairuz jewelry",
         "fairuz wallpaper"),
         "577 wallpaper does not save jewelry");
        ok(Logic.noise54Hit("فيروز صور",
         "fairuz jewelry"),
         "577 jewelry does not save photos");
        ok(Logic.noise54Hit("Fairuz jewelry",
         "fairuz photos"),
         "577 photos does not save jewelry");
        ok(Logic.noise54Hit("فيروز وشم",
         "fairuz jewelry"),
         "577 jewelry does not save tattoo");
        ok(Logic.noise54Hit("Fairuz jewelry",
         "fairuz tattoo"),
         "577 tattoo does not save jewelry");
        ok(Logic.noise54Hit("Fairuz jewelry",
         "fairuz henna"),
         "577 henna does not save jewelry");
        ok(Logic.noise54Hit("فيروز صور",
         "فيروز صورة مجوهرات"),
         "577 jewelry photo query not photos request");
        ok(Logic.noise54Hit("Fairuz photos",
         "fairuz jewelry photo"),
         "577 jewelry photo query not photos latin");
        ok(Logic.noise54Hit("فيروز صورة مجوهرات",
         "فيروز صور"),
         "577 photos does not save jewelry photo");
        ok(!Logic.isArabicSong(new Song("x",
         "فيروز مجوهرات مقابلة","قناة",240),
         Logic.queryToArabic("fairuz jewelry"),
         "fairuz jewelry"),
         "577 jewelry does not save interview");
        // כוונות בלי ערבית מזויפת
        ok(Logic.queryToArabic("fairuz jewelry")
         .contains("مجوهرات"),"577 intent latin jewelry");
        ok(Logic.queryToArabic("fairuz jewellery")
         .contains("مجوهرات"),"577 intent jewellery");
        ok(Logic.queryToArabic("פיירוז תכשיטים")
         .contains("مجوهرات"),"577 intent he jewelry");
        ok(Logic.queryToArabic("פיירוז בתכשיטים")
         .contains("مجوهرات"),
         "577 intent he prefixed jewelry");
        // עוברים
        String[] keep577={"فيروز نسم علينا الهوى",
         "فريد الأطرش حكاية غرامي",
         "فيروز نسم علينا الهوى بدون موسيقى",
         "فيروز صوت فقط","Fairuz radio edit",
         "فيروز نسم علينا الهوى تصميم المجوهرات",
         "Fairuz jewelry design",
         "פיירוז עיצוב תכשיטים",
         "فيروز ذهب","Fairuz gold","פיירוז זהב",
         "فيروز حنة"};
        for(String k577:keep577)
         ok(!Logic.noise54Hit(k577,"פיירוז"),
          "577 keep "+k577);
        ok(Logic.isArabicSong(new Song("x",
         "فريد الأطرش حكاية غرامي","قناة",240),
         "فريد الأطرش","פריד אל־אטרש"),
         "577 farid gate kept");
        ok(!Logic.hasShortVersionMarker(
         new Song("x","Fairuz jewelry","c",240)),
         "577 jewelry not short marker");
        ok(!Logic.hasShortVersionMarker(
         new Song("x","فيروز مجوهرات","c",240)),
         "577 jewelry ar not short marker");
        ok(!Logic.wantsShortVersionQuery("fairuz jewelry"),
         "577 jewelry not short query");
    }
    static void tests577translit(){
        String[][] dun577={
         {"دون","דון","דוּן"},
         {"دوني","דוני","דוּנִי"},
         {"دونى","דוני","דוּנִי"},
         {"دونك","דונך","דוּנַךְ"},
         {"دونكي","דונכי","דוּנִכִי"},
         {"دونه","דונו","דוּנוּ"},
         {"دونو","דונו","דוּנוּ"},
         {"دونهو","דונו","דוּנוּ"},
         {"دونها","דונהא","דוּנְהָא"},
         {"دوننا","דוננא","דוּנְנָא"},
         {"دونكم","דונכום","דוּנְכּוּם"},
         {"دونكن","דונכון","דוּנְכּוּן"},
         {"دونكو","דונכו","דוּנְכּוּ"},
         {"دونكوا","דונכו","דוּנְכּוּ"},
         {"دونهم","דונהום","דוּנְהוּם"},
         {"دونهن","דונהון","דוּנְהוּן"},
         {"دونكما","דונכומא","דוּנְכּוּמָא"},
         {"دونهما","דונהומא","דוּנְהוּמָא"},
         {"دونچ","דונצ׳","דוּנִצ׳"},
         {"دونج","דונצ׳","דוּנִצ׳"},
         {"دونما","דונמא","דוּנַמָא"},
         {"بدون","בידון","בִּדוּן"},
         {"بدوني","בידוני","בִּדוּנִי"},
         {"بدونى","בידוני","בִּדוּנִי"},
         {"بدونك","בידונך","בִּדוּנַךְ"},
         {"بدونكي","בידונכי","בִּדוּנִכִי"},
         {"بدونه","בידונו","בִּדוּנוּ"},
         {"بدونو","בידונו","בִּדוּנוּ"},
         {"بدونهو","בידונו","בִּדוּנוּ"},
         {"بدونها","בידונהא","בִּדוּנְהָא"},
         {"بدوننا","בידוננא","בִּדוּנְנָא"},
         {"بدونكم","בידונכום","בִּדוּנְכּוּם"},
         {"بدونكن","בידונכון","בִּדוּנְכּוּן"},
         {"بدونكو","בידונכו","בִּדוּנְכּוּ"},
         {"بدونكوا","בידונכו","בִּדוּנְכּוּ"},
         {"بدونهم","בידונהום","בִּדוּנְהוּם"},
         {"بدونهن","בידונהון","בִּדוּנְהוּן"},
         {"بدونكما","בידונכומא","בִּדוּנְכּוּמָא"},
         {"بدونهما","בידונהומא","בִּדוּנְהוּמָא"},
         {"بدونچ","בידונצ׳","בִּדוּנִצ׳"},
         {"بدونج","בידונצ׳","בִּדוּנִצ׳"},
         {"بدونما","בידונמא","בִּדוּנַמָא"},
         {"ودونك","ודונך","וַדוּנַךְ"},
         {"فدونها","פדונהא","פַדוּנְהָא"},
         {"فدوني","פדוני","פַדוּנִי"},
         {"لدونك","לדונך","לַדוּנַךְ"},
         {"كدونك","כדונך","כַּדוּנַךְ"},
         {"لدونها","לדונהא","לַדוּנְהָא"},
         {"كدونها","כדונהא","כַּדוּנְהָא"},
         {"لدون","לדון","לַדוּן"},
         {"كدون","כדון","כַּדוּן"},
         {"ودون","ודון","וַדוּן"},
         {"فدون","פדון","פַדוּן"},
         {"وبدونك","ובידונך","וּבִדוּנַךְ"},
         {"وبدونها","ובידונהא","וּבִדוּנְהָא"},
         {"فبدونها","פבידונהא","פַבִדוּנְהָא"},
         {"لبدونك","לבידונך","לַבִדוּנַךְ"},
         {"كبدونك","כבידונך","כַּבִדוּנַךְ"},
         {"لبدون","לבידון","לַבִדוּן"},
         {"كبدون","כבידון","כַּבִדוּן"},
         {"وبدون","ובידון","וּבִדוּן"},
         {"فبدون","פבידון","פַבִדוּן"},
         {"ولدونك","ולדונך","וַלַדוּנַךְ"},
         {"وكدونك","וכדונך","וַכַדוּנַךְ"},
         {"فلدونها","פלדונהא","פַלַדוּנְהָא"},
         {"فكدونها","פכדונהא","פַכַדוּנְהָא"},
         {"ولبدونك","ולבידונך","וַלַבִדוּנַךְ"},
         {"وكبدونك","וכבידונך","וַכַבִדוּנַךְ"},
         {"فلبدونها","פלבידונהא","פַלַבִדוּנְהָא"},
         {"فكبدونها","פכבידונהא","פַכַבִדוּנְהָא"},
         {"ودوني","ודוני","וַדוּנִי"},
         {"وبدوني","ובידוני","וּבִדוּנִי"},
         {"فبدوني","פבידוני","פַבִדוּנִי"},
         {"دُونَكَ","דונך","דוּנַךְ"},
         {"بِدُونِك","בידונך","בִּדוּנַךְ"},
         {"دونّك","דונך","דוּנַךְ"},
         {"بدونّك","בידונך","בִּדוּנַךְ"}};
        for(String[] c577:dun577){
         eq(Translit.arabicToHebrew(c577[0]),c577[1],
          "577 dun "+c577[0]);
         eq(Translit.arabicToHebrewNikud(c577[0]),c577[2],
          "577 dun nikud "+c577[0]);
        }
        String[][] dunKeep577={
         {"الدون","אדון","אַדּוּן"},
         {"بالدون","בדון","בַּדוּן"},
         {"مدون","מדון","מַדוּן"},
         {"مدونة","מדונה","מַדוּנָה"},
         {"دونية","דוניה","דוּנִיה"},
         {"دونات","דונאת","דוּנָאת"},
         {"دوناتس","דונאתס","דוּנָאתִס"},
         {"بدوي","בדוי","בִּדּוִֹי"},
         {"بدوية","בדויה","בִּדּוִֹיָה"},
         {"بدو","בדו","בִּדּוֹ"},
         {"بدور","בדור","בַּדוּר"},
         {"دونكش","דונכש","דוּנַכְש"},
         {"بدونكش","בדונכש","בַּדוּנַכְש"},
         {"غيره","ע׳ירו","עֵ׳ירוּ"},
         {"بيننا","ביננא","בֵּינְנָא"},
         {"حكاية غرامي","חכאית גרמי","חִכַאיִת גַּרְמִי"}};
        for(String[] k577:dunKeep577){
         eq(Translit.arabicToHebrew(k577[0]),k577[1],
          "577 dun keep "+k577[0]);
         eq(Translit.arabicToHebrewNikud(k577[0]),k577[2],
          "577 dun keep nikud "+k577[0]);
        }
        String[][] dunLine577={
         {"ما بقدر أعيش بدونك","מא בקדר אעיש בידונך",
          "מָא בַּקְדְּר אַעִיש בִּדוּנַךְ"},
         {"من دونك ما في حب","מן דונך מא פי חוב",
          "מִן דוּנַךְ מָא פִי חוּבּ"},
         {"بدونك وغيرك","בידונך וע׳ירך",
          "בִּדוּנַךְ וַעֵ׳ירַךְ"},
         {"عايش بدونك","עאיש בידונך","עָאיש בִּדוּנַךְ"},
         {"ليلة بدونكي","ליילה בידונכי",
          "לַיְלָה בִּדוּנִכִי"},
         {"ساعة دونك","סאעה דונך","סַאעָה דוּנַךְ"},
         {"كلمة دونك","כלמה דונך","כִּלְמָה דוּנַךְ"},
         {"ليلة بدونما","ליילה בידונמא",
          "לַיְלָה בִּדוּנַמָא"}};
        for(String[] l577:dunLine577){
         eq(Translit.arabicToHebrew(l577[0]),l577[1],
          "577 dun line "+l577[0]);
         eq(Translit.arabicToHebrewNikud(l577[0]),l577[2],
          "577 dun line nikud "+l577[0]);
        }
        eq(Translit.arabicToHebrew("انت عمري"),"אינתה עומרי",
         "577 inta omri kept");
        eq(Translit.arabicToHebrewNikud("انت عمري"),
         "אִינְתָה עוּמְרִי","577 inta omri nikud kept");
        eq(Translit.arabicToHebrew("ست الحبايب"),"סית אלחבאיב",
         "577 sitt kept");
        eq(Translit.arabicToHebrewNikud("ست الحبايب"),
         "סִיתּ אַלְחַבָּאיִב","577 sitt nikud kept");
    }


}
