package com.shirarabic.app;
import java.util.*;
// Search tests 61.1 (search only, no version bump):
// chairs (كرسي/الكرسي/كراسي/الكراسي/صورة كرسي,
// chair/chairs/chair photo, כיסא/כיסאות/הכיסא/
// הכיסאות/בכיסאות/תמונת כיסא) on the singer's
// name, closed uniformly in Net (gate/
// suggestions/albums/artist page) in every
// script, as a family separate from all 30
// previous families up to sofas: a chair
// request does not rescue sofa/curtain/mirror/
// window/door/lock/key/flashlight/lamp/candles/
// magnets/makeup/umbrella/perfume etc. or vice
// versa, and a request for two families keeps
// both. Song words stay: على الكرسي, on the
// chair, על הכיסא, آية الكرسي, כיסא הכבוד,
// and possessives كرسيّ/كرسيه/كراسيكم are not
// commercial chairs and stay; bare
// كرسي/chair/כיסא are commercial forms.
public final class Test611Search {
    private static int count;
    private static void ok(boolean c, String name) {
        count++;
        if (!c) throw new AssertionError(name);
    }
    private static void eq(Object got, Object want,
                           String name) {
        count++;
        if (!Objects.equals(got, want)) {
            throw new AssertionError(name + ": got=" + got
                    + " want=" + want);
        }
    }
    private static Song song(String title) {
        return new Song("x", title, "قناة", 240);
    }
    private static List<String> gate(String title,
            String arabicQuery, String rawQuery) {
        List<String> out = new ArrayList<>();
        for (Song s : Net.chairsArabicOnly(
                Arrays.asList(song(title)),
                arabicQuery, rawQuery)) {
            out.add(s.titleAr);
        }
        return out;
    }
    private static List<String> gateExplicit(String title,
                                             String raw) {
        return gate(title,
                Net.familyQueryToArabic(raw,
                        Logic.queryToArabic(raw)), raw);
    }

    public static int run() {
        count = 0;
        // כיסאות על שם הזמר נדחים בכל כתב, כולל
        // תחיליות מחוברות, סמיכות كرسي فيروز/
        // כיסאות פיירוז וצורת صورة كرسي/תמונת
        // כיסא
        String[] noise = {"فيروز كرسي",
         "فيروز الكرسي", "كرسي فيروز",
         "فيروز كراسي", "فيروز الكراسي",
         "كراسي فيروز",
         "فيروز صورة كرسي", "فيروز صور كرسي",
         "فيروز صورة الكرسي",
         "فيروز صورة كراسي",
         "فيروز بالكرسي", "فيروز والكراسي",
         "فيروز للكرسي", "فيروز بكرسي",
         "فيروز وبكراسي",
         "فيروز كرسي ذهبي",
         "فيروز كراسي فضية",
         "Fairuz chair", "Fairuz chairs",
         "Fairuz chair photo",
         "Fairuz chairs photo",
         "Fairuz silver chairs",
         "Fairuz red chair",
         "פיירוז כיסא", "פיירוז כיסאות",
         "פיירוז הכיסא", "פיירוז הכיסאות",
         "פיירוז בכיסאות", "פיירוז לכיסאות",
         "פיירוז והכיסאות",
         "פיירוז ובהכיסאות",
         "כיסאות פיירוז",
         "פיירוז כסא", "פיירוז כסאות",
         "פיירוז הכסאות", "כסאות פיירוז",
         "פיירוז תמונת כסא",
         "פיירוז תמונת כיסא",
         "פיירוז תמונות כיסאות",
         "פיירוז תמונת הכיסאות"};
        for (String t : noise) {
            ok(Net.chairsNoiseHit(t, "פיירוז"),
             "611 chairs noise " + t);
            ok(Net.chairsPlaylistNoise(t, "פיירוז"),
             "611 chairs album " + t);
            eq(gate(t, "فيروز", "פיירוז"),
             Collections.emptyList(),
             "611 chairs gate " + t);
        }
        eq(Net.chairsCleanSuggestions(Arrays.asList(
         "فيروز كرسي", "Fairuz chairs",
         "פיירוז כיסאות",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("فيروز نسم علينا الهوى"),
         "611 chairs suggestions");
        ok(Net.chairsAwareScore(
         song("Fairuz chair"),
         "فيروز", "פיירוז") == -100,
         "611 chairs score noise");
        ok(Net.chairsAwareScore(
         song("Fairuz chair"),
         "فيروز كرسي", "fairuz chair")
         != -100,
         "611 chairs score explicit kept");
        ok(!Net.chairsPlaylistBelongs(
         "ألبوم فيروز كرسي", "", "فيروز", "פיירוז",
         false), "611 chairs artist album ar");
        ok(!Net.chairsPlaylistBelongs(
         "אלבום פיירוז כיסאות", "", "فيروز", "פיירוז",
         false), "611 chairs artist album he");
        ok(!Net.chairsPlaylistBelongs(
         "Fairuz chair album", "", "فيروز",
         "פיירוז", false),
         "611 chairs artist album latin");
        ok(!Net.chairsPlaylistBelongs(
         "ألبوم فيروز صورة كرسي", "", "فيروز",
         "פיירוז", false),
         "611 chairs artist album photo");
        ok(Net.chairsPlaylistBelongs(
         "ألبوم فيروز كرسي", "", "فيروز", "פיירוז",
         true),
         "611 chairs artist album explicit kept");
        ok(Net.chairsPlaylistBelongs(
         "אלבום פיירוז כיסאות", "", "فيروز", "פיירוז",
         true),
         "611 chairs artist album he explicit kept");
        ok(Net.chairsPlaylistBelongs(
         "ألبوم فيروز نسم علينا الهوى", "", "فيروز",
         "פיירוז", false),
         "611 chairs artist album real kept");
        ok(Net.chairsPlaylistBelongs(
         "ألبوم فيروز نسم تصميم الكرسي", "",
         "فيروز", "פיירוז", false),
         "611 chairs artist album credit kept");
        ok(Net.chairsPlaylistBelongs(
         "אלבום פיירוז נסם עיצוב כיסאות", "",
         "فيروز", "פיירוז", false),
         "611 chairs artist album he credit kept");
        ok(!Net.chairsPlaylistNoise(
         "ألبوم فيروز نسم تصميم الكرسي", "فيروز"),
         "611 chairs album credit not noise");
        ok(Net.chairsPlaylistNoise(
         "ألبوم فيروز كرسي", "פיירוז ספה"),
         "611 chairs album sofa not rescue");
        ok(Net.chairsPlaylistNoise(
         "ألبوم فيروز كرسي", "פיירוז מראה"),
         "611 chairs album mirror not rescue");
        ok(Net.chairsPlaylistNoise(
         "ألبوم فيروز كرسي", "fairuz door lock"),
         "611 chairs album door-lock not rescue");
        ok(!Net.chairsPlaylistNoise(
         "ألبوم فيروز كرسي", "פיירוז כיסא"),
         "611 chairs album explicit kept");
        ok(Net.chairsPlaylistNoise(
         "ألبوم فيروز كنبة", "פיירוז כיסא"),
         "611 sofa album chairs not rescue");
        ok(Net.chairsPlaylistNoise(
         "ألبوم فيروز مرآة", "פיירוז כיסא"),
         "611 mirror album chairs not rescue");
        ok(Net.chairsPlaylistNoise(
         "ألبوم فيروز ستارة", "fairuz chair"),
         "611 curtain album chairs not rescue");
        ok(Net.chairsPlaylistNoise(
         "ألبوم فيروز شباك", "fairuz chair"),
         "611 window album chairs not rescue");
        ok(Net.chairsPlaylistNoise(
         "ألبوم فيروز قفل", "fairuz chair"),
         "611 lock album chairs not rescue");

        // בקשה מפורשת בכל כתב נשמרת בין־כתבית
        // ובין יחיד לרבים, כולל צורת תמונה
        String[][] explicit = {
         {"فيروز كرسي", "fairuz chair"},
         {"Fairuz chairs", "פיירוז כיסאות"},
         {"פיירוז כיסא", "فيروز كرسي"},
         {"فيروز كراسي", "פיירוז בכיסאות"},
         {"فيروز صورة كرسي", "fairuz chair"},
         {"Fairuz chair photo",
          "פיירוז תמונות כיסאות"},
         {"פיירוז בכיסאות", "fairuz chairs"},
         {"كرسي فيروز", "fairuz chair"},
         {"פיירוז הכיסאות", "fairuz chair"},
         {"Fairuz chair", "פיירוז כיסאות"},
         {"فيروز كرسي", "fairuz chairs"},
         {"פיירוז כיסאות", "فيروز كرسي"},
         {"כיסאות פיירוז", "fairuz chair"},
         {"פיירוז כסאות", "fairuz chair"},
         {"Fairuz chairs", "פיירוז כסא"},
         {"Fairuz chairs photo",
          "פיירוז תמונת כיסא"}};
        for (String[] e : explicit) {
            ok(!Net.chairsNoiseHit(e[0], e[1]),
             "611 chairs explicit noise " + e[0]
             + " <- " + e[1]);
            eq(gateExplicit(e[0], e[1]),
             Arrays.asList(e[0]),
             "611 chairs explicit gate " + e[0]
             + " <- " + e[1]);
        }
        eq(Net.chairsCleanSuggestions(Arrays.asList(
         "فيروز صورة كرسي", "فيروز نسم علينا الهوى"),
         "fairuz chair"),
         Arrays.asList("فيروز صورة كرسي",
          "فيروز نسم علينا الهوى"),
         "611 chairs explicit suggestions kept");
        // הצעות כשהקורא שלח רק שאילתה מומרת ישנה
        // (chair→تشاير, chairs→تشايرس,
        // כיסא→كيسا, הכיסא→هكيسا,
        // בכיסאות→بكيساوت); צירוף־שיר מומר אינו
        // מציל כיסא
        String[][] converted = {
         {"فيروز كرسي", "فيروز تشاير"},
         {"Fairuz chairs", "فيروز تشايرس"},
         {"فيروز كراسي", "فيروز كيساوت"},
         {"פיירוז כיסאות", "فيروز بكيساوت"},
         {"Fairuz chair", "فيروز هكيسا"},
         {"فيروز صورة كرسي", "فيروز كيسا"},
         {"Fairuz chair", "فيروز كيسا"},
         {"פיירוז כיסא", "فيروز هكيساوت"},
         {"פיירוז כיסאות", "فيروز لكيسا"}};
        for (String[] e : converted) {
            eq(Net.chairsCleanSuggestions(
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"),
             "611 chairs converted sugg " + e[0]
             + " <- " + e[1]);
        }
        String[][] convertedSong = {
         {"فيروز كرسي", "فيروز على تشاير"},
         {"Fairuz chair", "فيروز على الكرسي"},
         {"פיירוז כיסאות", "פיירוז על הכיסא"},
         {"Fairuz chair", "فيروز على هكيسا"},
         {"Fairuz chair", "פיירוז שיר הכיסא"},
         {"Fairuz chair", "فيروز آية الكرسي"},
         {"Fairuz chair", "فيروز كرسيه"}};
        for (String[] e : convertedSong) {
            eq(Net.chairsCleanSuggestions(
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList("فيروز نسم علينا الهوى"),
             "611 chairs converted song sugg "
             + e[0] + " <- " + e[1]);
        }
        ok(!Net.chairsPlaylistNoise(
         "ألبوم فيروز صورة كرسي",
         "fairuz chair"),
         "611 chairs explicit album kept");
        // בקשה מפורשת לשתי משפחות שומרת את
        // שתיהן, כולל ספות/וילונות/מראה/חלון/
        // דלת/מנעול/מפתח/מחזיק־מפתחות/חולייה/
        // טבעת/תכשיטים/פנס/מנורה/נרות/פמוטים/
        // מגנטים/איפור/מטרייה וכל חלקי־הלבוש,
        // וגם לבושם/אופנה
        String[] otherFamily = {"sofa", "sofas",
         "couch", "curtain", "curtains",
         "mirror", "window",
         "door", "lock", "key",
         "keychain", "chain", "ring",
         "jewelry", "earrings", "necklace",
         "bracelet", "flashlight", "torch",
         "lamp", "candle", "candlestick",
         "magnet", "makeup", "lipstick",
         "umbrella", "parasol",
         "wallets", "ties", "belts", "socks",
         "gloves", "scarf", "coat", "pants",
         "dress", "shirt", "hat", "watch",
         "handbag", "shoes"};
        for (String f : otherFamily) {
            String q = "fairuz chair " + f;
            eq(gate("Fairuz chair " + f,
             Net.familyQueryToArabic(q,
              Logic.queryToArabic(q)), q),
             Arrays.asList("Fairuz chair " + f),
             "611 chairs+" + f
             + " explicit both kept");
        }
        eq(gateExplicit("פיירוז כיסא ספה",
         "פיירוז כיסא ספה"),
         Arrays.asList("פיירוז כיסא ספה"),
         "611 chairs+sofa he explicit both kept");
        eq(gateExplicit("פיירוז ספה כיסא",
         "פיירוז ספה כיסא"),
         Arrays.asList("פיירוז ספה כיסא"),
         "611 sofa+chair he explicit both kept");
        eq(gateExplicit("פיירוז כיסא מפתח",
         "פיירוז כיסא מפתח"),
         Arrays.asList("פיירוז כיסא מפתח"),
         "611 chairs+key he explicit both kept");
        eq(gateExplicit("פיירוז כיסא פנס",
         "פיירוז כיסא פנס"),
         Arrays.asList("פיירוז כיסא פנס"),
         "611 chairs+flashlight he explicit both kept");
        eq(gateExplicit("פיירוז כיסא מנורה",
         "פיירוז כיסא מנורה"),
         Arrays.asList("פיירוז כיסא מנורה"),
         "611 chairs+lamp he explicit both kept");
        eq(gateExplicit("פיירוז כיסאות מראות",
         "פיירוז כיסאות מראות"),
         Arrays.asList("פיירוז כיסאות מראות"),
         "611 chairs+mirrors he explicit both kept");
        eq(gateExplicit("פיירוז כיסא וילון",
         "פיירוז כיסא וילון"),
         Arrays.asList("פיירוז כיסא וילון"),
         "611 chairs+curtain he explicit both kept");
        eq(gateExplicit("פיירוז חלון כיסא",
         "פיירוז חלון כיסא"),
         Arrays.asList("פיירוז חלון כיסא"),
         "611 window+chair he explicit both kept");
        eq(gateExplicit("فيروز كرسي كنبة",
         "فيروز كرسي كنبة"),
         Arrays.asList("فيروز كرسي كنبة"),
         "611 chairs+sofa ar explicit both kept");
        eq(gateExplicit("فيروز كرسي مفتاح",
         "فيروز كرسي مفتاح"),
         Arrays.asList("فيروز كرسي مفتاح"),
         "611 chairs+key ar explicit both kept");
        eq(gateExplicit("فيروز كرسي كشاف",
         "فيروز كرسي كشاف"),
         Arrays.asList("فيروز كرسي كشاف"),
         "611 chairs+flashlight ar explicit both kept");
        eq(gateExplicit("فيروز كراسي مرايا",
         "فيروز كراسي مرايا"),
         Arrays.asList("فيروز كراسي مرايا"),
         "611 chairs+mirrors ar explicit both kept");
        eq(gateExplicit("فيروز كرسي ستارة",
         "فيروز كرسي ستارة"),
         Arrays.asList("فيروز كرسي ستارة"),
         "611 chairs+curtain ar explicit both kept");
        eq(gateExplicit("Fairuz chair perfume",
         "fairuz chair perfume"),
         Arrays.asList("Fairuz chair perfume"),
         "611 chairs+perfume explicit both kept");
        eq(gateExplicit("Fairuz chair fashion",
         "fairuz chair fashion"),
         Arrays.asList("Fairuz chair fashion"),
         "611 chairs+fashion explicit both kept");

        // לא מצילה רעש אחר ולהפך, כולל ספות,
        // וילונות, מראות, חלונות, דלתות
        // ומנעולים בשני הכיוונים, מפתח/פנס/
        // מנורה/נרות/פמוטים/מגנטים/איפור/בושם/
        // אופנה/תכשיטים/משקפי־שמש וכל
        // המשפחות, אחים ומילות־שיר
        String[][] other = {
         {"فيروز كنبة", "fairuz chair"},
         {"Fairuz chair", "fairuz sofa"},
         {"פיירוז ספה", "פיירוז כיסא"},
         {"פיירוז כיסא", "פיירוז ספה"},
         {"فيروز كنبات", "fairuz chairs"},
         {"Fairuz chairs", "fairuz sofas"},
         {"Fairuz couch", "fairuz chair"},
         {"Fairuz chair", "fairuz couch"},
         {"فيروز ستارة", "fairuz chair"},
         {"Fairuz chair", "fairuz curtain"},
         {"פיירוז וילון", "פיירוז כיסא"},
         {"פיירוז כיסא", "פיירוז וילון"},
         {"فيروز ستائر", "fairuz chairs"},
         {"Fairuz chairs", "fairuz curtains"},
         {"Fairuz window curtain", "fairuz chair"},
         {"Fairuz chair", "fairuz window curtain"},
         {"فيروز مرآة", "fairuz chair"},
         {"Fairuz chair", "fairuz mirror"},
         {"פיירוז מראה", "פיירוז כיסא"},
         {"פיירוז כיסא", "פיירוז מראה"},
         {"فيروز مرايا", "fairuz chairs"},
         {"Fairuz chairs", "fairuz mirrors"},
         {"فيروز شباك", "fairuz chair"},
         {"Fairuz chair", "fairuz window"},
         {"פיירוז חלון", "פיירוז כיסא"},
         {"פיירוז כיסא", "פיירוז חלון"},
         {"فيروز شبابيك", "fairuz chairs"},
         {"Fairuz chairs", "fairuz windows"},
         {"فيروز باب", "fairuz chair"},
         {"Fairuz chair", "fairuz door"},
         {"פיירוז דלת", "פיירוז כיסא"},
         {"פיירוז כיסא", "פיירוז דלת"},
         {"فيروز قفل", "fairuz chair"},
         {"Fairuz chair", "fairuz lock"},
         {"פיירוז מנעול", "פיירוז כיסא"},
         {"פיירוז כיסא", "פיירוז מנעול"},
         {"فيروز قفل باب", "fairuz chair"},
         {"Fairuz chair", "fairuz door lock"},
         {"فيروز مفتاح", "fairuz chair"},
         {"Fairuz chair", "fairuz key"},
         {"פיירוז מפתח", "פיירוז כיסא"},
         {"פיירוז כיסא", "פיירוז מפתח"},
         {"فيروز سلسلة مفاتيح", "fairuz chair"},
         {"Fairuz chair", "fairuz keychain"},
         {"فيروز سلسلة", "fairuz chair"},
         {"Fairuz chair", "fairuz chain"},
         {"فيروز خاتم", "fairuz chair"},
         {"Fairuz chair", "fairuz ring"},
         {"فيروز كشاف", "fairuz chair"},
         {"Fairuz chair", "fairuz flashlight"},
         {"פיירוז פנסים", "פיירוז כיסאות"},
         {"פיירוז כיסאות", "פיירוז פנסים"},
         {"فيروز مصباح", "fairuz chair"},
         {"Fairuz chair", "fairuz lamp"},
         {"فيروز شمعة", "fairuz chair"},
         {"Fairuz chair", "fairuz candle"},
         {"פיירוז נרות", "פיירוז כיסאות"},
         {"פיירוז כיסאות", "פיירוז נרות"},
         {"فيروز شمعدان", "fairuz chair"},
         {"Fairuz chair", "fairuz candlestick"},
         {"فيروز مغناطيس", "fairuz chair"},
         {"Fairuz chair", "fairuz magnet"},
         {"פיירוז מגנטים", "פיירוז כיסאות"},
         {"فيروز مكياج", "fairuz chair"},
         {"Fairuz chair", "fairuz makeup"},
         {"فيروز عطر", "fairuz chair"},
         {"Fairuz chair", "fairuz perfume"},
         {"فيروز أزياء", "fairuz chairs"},
         {"Fairuz chairs", "fairuz fashion"},
         {"פיירוז בושם", "פיירוז כיסאות"},
         {"פיירוז כיסאות", "פיירוז אופנה"},
         {"פיירוז איפור", "פיירוז כיסא"},
         {"فيروز نظارات شمسية", "fairuz chair"},
         {"Fairuz chair", "fairuz sunglasses"},
         {"פיירוז משקפי שמש", "פיירוז כיסאות"},
         {"فيروز ملصقات", "fairuz chair"},
         {"Fairuz chair", "fairuz sticker"},
         {"Fairuz wallpaper", "fairuz chairs"},
         {"Fairuz chairs", "fairuz wallpaper"},
         {"فيروز صور", "fairuz chair"},
         {"Fairuz chair", "fairuz photos"},
         {"فيروز صورة كرسي", "فيروز صور"},
         {"Fairuz design", "fairuz chair design"},
         {"فيروز تصميم", "فيروز تصميم الكرسي"},
         {"פיירוז עיצוב", "פיירוז עיצוב כיסאות"},
         {"فيروز كرسي مقابلة", "fairuz chair"},
         {"Fairuz chair", "fairuz interview"},
         {"فيروز كرسي ملصقات", "fairuz chair"},
         {"فيروز مظلة", "fairuz chair"},
         {"Fairuz chair", "fairuz umbrella"},
         {"فيروز مجوهرات", "fairuz chairs"},
         {"Fairuz chairs", "fairuz jewelry"},
         {"فيروز أقراط", "fairuz chair"},
         {"Fairuz chair", "fairuz earrings"},
         {"فيروز أحذية", "fairuz chair"},
         {"Fairuz chair", "fairuz shoes"},
         {"فيروز حقائب", "fairuz chairs"},
         {"Fairuz chairs", "fairuz handbag"},
         {"فيروز ساعات", "fairuz chair"},
         {"Fairuz chair", "fairuz watch"},
         {"فيروز قبعات", "fairuz chairs"},
         {"Fairuz chairs", "fairuz hat"},
         {"فيروز قميص", "fairuz chair"},
         {"Fairuz chair", "fairuz shirt"},
         {"فيروز فستان", "fairuz chairs"},
         {"Fairuz chairs", "fairuz dress"},
         {"فيروز بناطيل", "fairuz chair"},
         {"Fairuz chair", "fairuz pants"},
         {"فيروز معاطف", "fairuz chairs"},
         {"Fairuz chairs", "fairuz coat"},
         {"فيروز أوشحة", "fairuz chair"},
         {"Fairuz chair", "fairuz scarf"},
         {"فيروز قفازات", "fairuz chairs"},
         {"Fairuz chairs", "fairuz gloves"},
         {"فيروز جوارب", "fairuz chair"},
         {"Fairuz chair", "fairuz socks"},
         {"فيروز أحزمة", "fairuz chairs"},
         {"Fairuz chairs", "fairuz belts"},
         {"فيروز ربطات عنق", "fairuz chair"},
         {"Fairuz chair", "fairuz ties"},
         {"فيروز محافظ", "fairuz chairs"},
         {"Fairuz chairs", "fairuz wallets"},
         {"פיירוז נעליים", "פיירוז כיסאות"},
         {"פיירוז כיסאות", "פיירוז תיקים"},
         {"פיירוז כיסאות", "פיירוז שעונים"},
         {"פיירוז כיסא", "פיירוז כובעים"},
         {"פיירוז חולצות", "פיירוז כיסא"},
         {"פיירוז כיסא", "פיירוז שמלות"},
         {"פיירוז מכנסיים", "פיירוז כיסאות"},
         {"פיירוז כיסאות", "פיירוז מעילים"},
         {"פיירוז צעיפים", "פיירוז כיסא"},
         {"פיירוז כיסא", "פיירוז כפפות"},
         {"פיירוז גרביים", "פיירוז כיסאות"},
         {"פיירוז כיסאות", "פיירוז חגורות"},
         {"פיירוז עניבות", "פיירוז כיסא"},
         {"פיירוז כיסא", "פיירוז ארנקים"},
         {"פיירוז מטרייה", "פיירוז כיסאות"},
         {"פיירוז כיסאות", "פיירוז תכשיטים"},
         {"פיירוז פמוטים", "פיירוז כיסא"},
         {"פיירוז מנורה", "פיירוז כיסאות"},
         {"פיירוז ספות", "פיירוז כיסאות"},
         {"פיירוז כיסאות", "פיירוז ספות"},
         {"פיירוז מראות", "פיירוז כיסאות"},
         {"פיירוז כיסאות", "פיירוז חלונות"},
         {"פיירוז וילונות", "פיירוז כיסאות"},
         {"פיירוז כיסאות", "פיירוז וילונות"}};
        for (String[] e : other) {
            eq(gateExplicit(e[0], e[1]),
             Collections.emptyList(),
             "611 chairs other gate " + e[0]
             + " <- " + e[1]);
            eq(Net.chairsCleanSuggestions(
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList("فيروز نسم علينا الهوى"),
             "611 chairs other sugg " + e[0]
             + " <- " + e[1]);
        }

        // כוונות בלי ערבית מזויפת, לכל צורה בנפרד
        String[][] intent = {
         {"fairuz chair", "كرسي", "تشاير"},
         {"fairuz chairs", "كراسي", "تشايرس"},
         {"פיירוז כיסא", "كرسي", "كيسا"},
         {"פיירוז כיסאות", "كراسي", "كيساوت"},
         {"פיירוז הכיסא", "كرسي", "هكيسا"},
         {"פיירוז הכיסאות", "كراسي", "هكيساوت"},
         {"פיירוז בכיסאות", "كراسي", "بكيساوت"},
         {"פיירוז כסא", "كرسي", "كسا"},
         {"פיירוז כסאות", "كراسي", "كساوت"},
         {"fairuz chair photo", "صورة كرسي",
          "تشاير"},
         {"fairuz chairs photo", "صورة كراسي",
          "تشايرس"},
         {"פיירוז תמונת כיסא", "صورة كرسي",
          "كيسا"},
         {"פיירוז תמונות כיסאות", "صورة كراسي",
          "كيساوت"},
         {"fairuz chair design", "تصميم الكرسي",
          "تشاير"},
         {"fairuz chairs design",
          "تصميم الكراسي", "تشايرس"},
         {"פיירוז עיצוב כיסא", "تصميم الكرسي",
          "كيسا"},
         {"פיירוז עיצוב כיסאות",
          "تصميم الكراسي", "كيساوت"}};
        for (String[] e : intent) {
            String got = Net.chairsQueryToArabic(
             e[0], Logic.queryToArabic(e[0]));
            ok(got.contains(e[1]),
             "611 chairs intent " + e[0]
             + " -> " + got);
            ok(!got.contains(e[2]),
             "611 chairs intent no fake " + e[0]
             + " -> " + got);
            String fam = Net.familyQueryToArabic(
             e[0], Logic.queryToArabic(e[0]));
            ok(fam.contains(e[1]) && !fam.contains(e[2]),
             "611 chairs family intent " + e[0]
             + " -> " + fam);
        }
        ok(Net.chairsQueryToArabic("فيروز كرسي",
         Logic.queryToArabic("فيروز كرسي"))
         .contains("كرسي"),
         "611 chairs intent arabic kept");
        ok(Net.chairsQueryToArabic(
         "فيروز كراسي",
         Logic.queryToArabic("فيروز كراسي"))
         .contains("كراسي"),
         "611 chairs intent arabic plural kept");
        String sofaAr = Net.familyQueryToArabic(
         "fairuz sofa",
         Logic.queryToArabic("fairuz sofa"));
        ok(sofaAr.contains("كنبة")
         && !sofaAr.contains("كرسي"),
         "611 sofa intent not chairs " + sofaAr);
        String chairAr = Net.familyQueryToArabic(
         "fairuz chair",
         Logic.queryToArabic("fairuz chair"));
        ok(chairAr.contains("كرسي")
         && !chairAr.contains("كنبة"),
         "611 chair intent not sofas " + chairAr);
        String curAr = Net.familyQueryToArabic(
         "fairuz curtain",
         Logic.queryToArabic("fairuz curtain"));
        ok(curAr.contains("ستارة")
         && !curAr.contains("كرسي"),
         "611 curtain intent not chairs " + curAr);
        String mirAr = Net.familyQueryToArabic(
         "fairuz mirror",
         Logic.queryToArabic("fairuz mirror"));
        ok(mirAr.contains("مرآة")
         && !mirAr.contains("كرسي"),
         "611 mirror intent not chairs " + mirAr);
        // שתי משפחות בכוונה אחת בלי למחוק صورة
        // של משפחה אחרת
        String twoFam = Net.familyQueryToArabic(
         "fairuz chair sofa",
         Logic.queryToArabic("fairuz chair sofa"));
        ok(twoFam.contains("كرسي")
         && twoFam.contains("كنبة"),
         "611 chairs intent two families " + twoFam);
        String twoFam2 = Net.familyQueryToArabic(
         "fairuz sofa chair",
         Logic.queryToArabic("fairuz sofa chair"));
        ok(twoFam2.contains("كرسي")
         && twoFam2.contains("كنبة"),
         "611 sofa chair intent two " + twoFam2);
        String twoCur = Net.familyQueryToArabic(
         "fairuz chair curtain",
         Logic.queryToArabic("fairuz chair curtain"));
        ok(twoCur.contains("كرسي")
         && twoCur.contains("ستارة"),
         "611 chair curtain intent two " + twoCur);
        String twoCurHe = Net.familyQueryToArabic(
         "פיירוז כיסא וילון",
         Logic.queryToArabic("פיירוז כיסא וילון"));
        ok(twoCurHe.contains("كرسي")
         && twoCurHe.contains("ستارة"),
         "611 chair curtain he intent two "
         + twoCurHe);
        String twoMir = Net.familyQueryToArabic(
         "fairuz chair mirror",
         Logic.queryToArabic("fairuz chair mirror"));
        ok(twoMir.contains("كرسي")
         && twoMir.contains("مرآة"),
         "611 chair mirror intent two " + twoMir);
        String twoFamHe = Net.familyQueryToArabic(
         "פיירוז כיסא מנורה",
         Logic.queryToArabic("פיירוז כיסא מנורה"));
        ok(twoFamHe.contains("كرسي")
         && twoFamHe.contains("مصباح"),
         "611 chairs intent two families he "
         + twoFamHe);
        String photoOther = Net.familyQueryToArabic(
         "fairuz chain photo chair",
         Logic.queryToArabic(
          "fairuz chain photo chair"));
        ok(photoOther.contains("صورة سلسلة")
         && photoOther.contains("كرسي"),
         "611 chairs intent chain photo kept "
         + photoOther);
        String photoOther2 = Net.familyQueryToArabic(
         "fairuz chair photo chain",
         Logic.queryToArabic(
          "fairuz chair photo chain"));
        ok(photoOther2.contains("صورة كرسي")
         && photoOther2.contains("سلسلة"),
         "611 chairs intent chair photo kept "
         + photoOther2);
        // צירוף־שיר אינו כוונת כיסא מסחרית,
        // וכינוי/آية الكرسي נשמרים כמות שהם
        String songAr = Net.familyQueryToArabic(
         "fairuz on the chair",
         Logic.queryToArabic(
          "fairuz on the chair"));
        ok(songAr.contains("على الكرسي"),
         "611 chairs intent song kept " + songAr);
        String songHe = Net.familyQueryToArabic(
         "פיירוז על הכיסא",
         Logic.queryToArabic("פיירוז על הכיסא"));
        ok(songHe.contains("على الكرسي"),
         "611 chairs intent song he kept " + songHe);
        String aya = Net.familyQueryToArabic(
         "فيروز آية الكرسي",
         Logic.queryToArabic("فيروز آية الكرسي"));
        ok(aya.contains("آية الكرسي"),
         "611 aya intent kept " + aya);
        String poss = Net.familyQueryToArabic(
         "فيروز كرسيه",
         Logic.queryToArabic("فيروز كرسيه"));
        ok(poss.contains("كرسيه"),
         "611 possessive intent kept " + poss);
        String poss2 = Net.familyQueryToArabic(
         "فيروز كراسيكم",
         Logic.queryToArabic("فيروز كراسيكم"));
        ok(poss2.contains("كراسيكم"),
         "611 possessive plural intent kept "
         + poss2);

        // עוברים: שיר אמיתי, פריד חכאית גרמי,
        // אקפלה, שמע־בלבד, radio edit, קרדיט־עיצוב,
        // מילה־בשיר, آية الكرسي, כיסא הכבוד
        // וכינויי שייכות
        String[] keep = {"فيروز نسم علينا الهوى",
         "فيروز نسم علينا الهوى بدون موسيقى",
         "فيروز صوت فقط", "Fairuz radio edit",
         "Fairuz a cappella", "פיירוז אקפלה",
         "فيروز نسم علينا الهوى تصميم الكرسي",
         "Fairuz chair design",
         "Fairuz chairs design",
         "פיירוז עיצוב כיסאות", "פיירוז עיצוב כיסא",
         "فيروز على الكرسي",
         "فيروز على الكراسي",
         "فيروز على كرسي",
         "Fairuz on the chair",
         "Fairuz on the chairs",
         "פיירוז על הכיסא",
         "פיירוז על הכיסאות",
         "فيروز آية الكرسي",
         "פיירוז כיסא הכבוד",
         "פיירוז כסא הכבוד",
         "פיירוז על הכסא",
         "فيروز كرسيّ", "فيروز كرسيه",
         "فيروز كراسيكم", "فيروز كراسيها",
         "فيروز كرسينا", "فيروز كرسيها",
         "فيروز على الكنبة",
         "Fairuz on the sofa",
         "פיירוז על הספה",
         "فيروز كنبغيك",
         "فيروز ستارة الليل",
         "فيروز خلف الستارة",
         "Fairuz behind the curtain",
         "פיירוז מאחורי הוילון",
         "فيروز مرآة القلب",
         "فيروز في المرآة",
         "Fairuz in the mirror",
         "פיירוז מראת הלב",
         "פיירוז במראה",
         "فيروز على الشباك", "فيروز شباك الحبيب",
         "Fairuz by the window",
         "Fairuz open window",
         "פיירוז על החלון", "פיירוז חלון פתוח",
         "فيروز باب القلب", "Fairuz open door",
         "פיירוז על הדלת", "פיירוז דלת פתוחה",
         "فيروز قفل القلب", "Fairuz heart lock",
         "פיירוז מנעול הלב", "فيروز مقفول",
         "فيروز مفتاح القلب",
         "Fairuz key to my heart",
         "פיירוז מפתח הלב", "فيروز مفتاح موسيقي",
         "فيروز ضوء الكشاف", "Fairuz torch song",
         "פיירוז אור הפנס", "פיירוז לפיד",
         "فيروز نور المصباح", "Fairuz lamp light",
         "פיירוז אור המנורה", "פיירוז מנורת שמן",
         "فيروز ضوء الشمعة", "Fairuz candlelight",
         "פיירוז לאור הנרות",
         "فيروز صانع الشمعدان",
         "Fairuz candlestick maker",
         "פיירוז יצרן פמוטים",
         "فيروز بدون مكياج", "Fairuz without makeup",
         "פיירוז בלי איפור", "فيروز تحت المظلة",
         "فيروز مغناطيسي", "Fairuz magnetic",
         "פיירוז מגנטי",
         "فيروز سلسلة غذائية", "Fairuz food chain",
         "פיירוז חוליה בשרשרת",
         "فيروز خاتم الأنبياء", "Fairuz ring the bell",
         "فيروز محافظة", "Fairuz walletless",
         "فيروز حزام الأمان", "Fairuz seat belt",
         "Fairuz tie me", "فيروز فستان النوم",
         "פיירוז שמלת לילה", "فيروز قميص يوسف",
         "Fairuz pantsuit", "Fairuz coat of arms",
         "פיירוז כף יד", "فيروز حقيبة السفر",
         "Fairuz travel bag"};
        for (String k : keep) {
            ok(!Net.chairsNoiseHit(k, "פיירוז"),
             "611 chairs keep noise " + k);
            eq(gate(k, "فيروز", "פיירוז"),
             Arrays.asList(k),
             "611 chairs keep gate " + k);
        }
        // chairman/chairing אינם כיסא מסחרי
        // (רעש אחר ב־Logic עדיין יכול לדחות
        // אותם בשער, אבל לא כמשפחת כיסאות)
        ok(!Net.chairsNoiseHit("Fairuz chairman",
         "פיירוז"), "611 chairman not chairs");
        ok(!Net.chairsNoiseHit("Fairuz chairing",
         "פיירוז"), "611 chairing not chairs");
        ok(!Net.chairsExplicitQuery(
         "fairuz chairman"),
         "611 chairman not explicit");
        ok(!Net.chairsExplicitQuery("فيروز كرسيّ"),
         "611 possessive shadda not explicit");
        ok(!Net.chairsExplicitQuery("فيروز كرسيه"),
         "611 possessive not explicit");
        ok(!Net.chairsExplicitQuery("فيروز كراسيكم"),
         "611 possessive plural not explicit");
        ok(!Net.chairsExplicitQuery(
         "فيروز آية الكرسي"),
         "611 aya not explicit");
        eq(gateExplicit("فريد الأطرش حكاية غرامي",
         "פריד אל־אטרש"),
         Arrays.asList("فريد الأطرش حكاية غرامي"),
         "611 chairs farid gate kept");
        eq(Net.chairsCleanSuggestions(Arrays.asList(
         "Fairuz chair design",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("Fairuz chair design",
          "فيروز نسم علينا الهوى"),
         "611 chairs credit suggestion kept");
        eq(Net.chairsCleanSuggestions(Arrays.asList(
         "Fairuz on the chair",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("Fairuz on the chair",
          "فيروز نسم علينا الهوى"),
         "611 chairs song suggestion kept");
        eq(Net.chairsCleanSuggestions(Arrays.asList(
         "فيروز على الكرسي",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("فيروز على الكرسي",
          "فيروز نسم علينا الهوى"),
         "611 chairs song ar suggestion kept");
        eq(Net.chairsCleanSuggestions(Arrays.asList(
         "פיירוז על הכיסא",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("פיירוז על הכיסא",
          "فيروز نسم علينا الهوى"),
         "611 chairs song he suggestion kept");
        eq(Net.chairsCleanSuggestions(Arrays.asList(
         "فيروز آية الكرسي",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("فيروز آية الكرسي",
          "فيروز نسم علينا الهوى"),
         "611 aya suggestion kept");
        eq(Net.chairsCleanSuggestions(Arrays.asList(
         "فيروز كرسيه",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("فيروز كرسيه",
          "فيروز نسم علينا الهوى"),
         "611 possessive suggestion kept");
        eq(Net.chairsCleanSuggestions(Arrays.asList(
         "فيروز كرسيّ",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("فيروز كرسيّ",
          "فيروز نسم علينا الهوى"),
         "611 possessive shadda suggestion kept");

        // מילה־בשיר בשאילתה לא מצילה כיסא
        // מסחרי, אבל שיר צירוף־השיר עצמו עובר
        // בשאילתה שלו, וצורה חשופה כן בקשה
        eq(gateExplicit("فيروز كرسي",
         "فيروز على الكرسي"),
         Collections.emptyList(),
         "611 chairs song query no rescue ar");
        eq(gateExplicit("Fairuz chair",
         "fairuz on the chair"),
         Collections.emptyList(),
         "611 chairs song query no rescue latin");
        eq(gateExplicit("פיירוז כיסאות",
         "פיירוז על הכיסא"),
         Collections.emptyList(),
         "611 chairs song query no rescue he");
        eq(gateExplicit("Fairuz chair",
         "فيروز آية الكرسي"),
         Collections.emptyList(),
         "611 aya query no rescue latin");
        eq(gateExplicit("Fairuz chair",
         "فيروز كرسيه"),
         Collections.emptyList(),
         "611 possessive query no rescue latin");
        eq(gateExplicit("Fairuz chair",
         "فيروز كراسيكم"),
         Collections.emptyList(),
         "611 possessive plural query no rescue");
        eq(gateExplicit("فيروز على الكرسي",
         "فيروز على الكرسي"),
         Arrays.asList("فيروز على الكرسي"),
         "611 chairs song query own song ar");
        eq(gateExplicit("Fairuz on the chair",
         "fairuz on the chair"),
         Arrays.asList("Fairuz on the chair"),
         "611 chairs song query own song latin");
        eq(gateExplicit("פיירוז על הכיסא",
         "פיירוז על הכיסא"),
         Arrays.asList("פיירוז על הכיסא"),
         "611 chairs song query own song he");
        eq(gateExplicit("فيروز آية الكرسي",
         "فيروز آية الكرسي"),
         Arrays.asList("فيروز آية الكرسي"),
         "611 aya query own song ar");
        eq(gateExplicit("فيروز كرسيه",
         "فيروز كرسيه"),
         Arrays.asList("فيروز كرسيه"),
         "611 possessive query own song ar");
        eq(gateExplicit("فيروز كرسيّ",
         "فيروز كرسيّ"),
         Arrays.asList("فيروز كرسيّ"),
         "611 possessive shadda query own song ar");
        ok(!Net.chairsExplicitQuery(
         "فيروز على الكرسي"),
         "611 chairs song not explicit ar");
        ok(!Net.chairsExplicitQuery(
         "fairuz on the chair"),
         "611 chairs song not explicit latin");
        ok(!Net.chairsExplicitQuery(
         "פיירוז על הכיסא"),
         "611 chairs song not explicit he");
        ok(Net.chairsExplicitQuery("فيروز كرسي"),
         "611 chairs bare ar explicit");
        ok(Net.chairsExplicitQuery("فيروز كراسي"),
         "611 chairs bare ar plural explicit");
        ok(Net.chairsExplicitQuery("פיירוז כיסאות"),
         "611 chairs bare he explicit");
        ok(Net.chairsExplicitQuery("פיירוז בכיסאות"),
         "611 chairs prefixed he explicit");
        ok(Net.chairsExplicitQuery("fairuz chair"),
         "611 chairs bare latin explicit");
        ok(Net.chairsExplicitQuery("fairuz chairs"),
         "611 chairs bare latin plural explicit");
        ok(!Net.chairsExplicitQuery(
         "fairuz sofa"),
         "611 sofa not chairs explicit latin");
        ok(!Net.sofasExplicitQuery("fairuz chair"),
         "611 chair not sofas explicit latin");
        ok(!Net.chairsExplicitQuery(
         "fairuz curtain"),
         "611 curtain not chairs explicit latin");
        ok(!Net.curtainsExplicitQuery("fairuz chair"),
         "611 chair not curtains explicit latin");
        ok(!Net.chairsExplicitQuery("fairuz mirror"),
         "611 mirror not chairs explicit latin");
        ok(!Net.mirrorsExplicitQuery("fairuz chair"),
         "611 chair not mirrors explicit latin");
        ok(!Net.chairsExplicitQuery("פיירוז ספה"),
         "611 sofa not chairs explicit he");
        ok(!Net.sofasExplicitQuery("פיירוז כיסא"),
         "611 chair not sofas explicit he");

        // כיסאות אינם גרסה קצרה, גם כיסא קצר
        // כמוצר
        String[] notShort = {"Fairuz chair",
         "Fairuz chairs",
         "Fairuz short chair",
         "Fairuz short chairs",
         "فيروز كرسي", "فيروز كرسي قصير",
         "فيروز كراسي قصيرة",
         "فيروز الكرسي القصير",
         "פיירוז כיסא", "פיירוז כיסא קצר",
         "פיירוז כיסאות קצרים",
         "פיירוז כיסאות קצרות",
         "פיירוז הכיסא קצר",
         "פיירוז הכיסאות קצרות",
         "פיירוז כסא קצר",
         "פיירוז כסאות קצרים"};
        for (String t : notShort) {
            ok(!Logic.hasShortVersionMarker(song(t)),
             "611 chairs not short marker " + t);
        }
        ok(!Logic.wantsShortVersionQuery(
         "fairuz chair"),
         "611 chairs not short query");
        ok(!Logic.wantsShortVersionQuery("פיירוז כיסאות"),
         "611 chairs not short query he");
        ok(!Logic.wantsShortVersionQuery(
         "فيروز كرسي"),
         "611 chairs not short query ar");
        return count;
    }
}
