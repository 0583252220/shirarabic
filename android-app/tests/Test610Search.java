package com.shirarabic.app;
import java.util.*;
// Search tests 61.0 (search only, no version bump):
// sofas (كنبة/الكنبة/كنب/الكنب/كنبات/الكنبات/
// صورة كنبة, sofa/sofas/couch/couches/sofa
// photo, ספה/ספות/הספה/הספות/בספות/תמונת
// ספה) on the singer's name, closed uniformly
// in Net (gate/suggestions/albums/artist page)
// in every script, as a family separate from
// all 29 previous families up to curtains: a
// sofa request does not rescue curtain/mirror/
// window/door/lock/key/flashlight/lamp/candles/
// magnets/makeup/umbrella/perfume etc. or vice
// versa, and a request for two families keeps
// both. Couch/couches are the same family as
// sofa/sofas in every script. Song words stay:
// على الكنبة, on the sofa/couch, על הספה, and
// Moroccan كنبغي/كنبغيك (I love) are not كنب
// and stay; bare كنبة/sofa/couch/ספה are
// commercial forms.
public final class Test610Search {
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
        for (Song s : Net.sofasArabicOnly(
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
        // ספות על שם הזמר נדחות בכל כתב, כולל
        // תחיליות מחוברות, סמיכות كنبة فيروز/
        // ספות פיירוז וצורת صورة كنبة/תמונת
        // ספה; couch אותה משפחה כמו sofa
        String[] noise = {"فيروز كنبة",
         "فيروز الكنبة", "كنبة فيروز",
         "فيروز كنب", "فيروز الكنب",
         "كنب فيروز",
         "فيروز كنبات", "فيروز الكنبات",
         "كنبات فيروز",
         "فيروز صورة كنبة", "فيروز صور كنبة",
         "فيروز صورة الكنبة",
         "فيروز صورة كنبات",
         "فيروز صورة كنب",
         "فيروز بالكنبة", "فيروز والكنبات",
         "فيروز للكنبة", "فيروز بكنبة",
         "فيروز وبكنبات",
         "فيروز كنبة ذهبية",
         "فيروز كنبات فضية",
         "Fairuz sofa", "Fairuz sofas",
         "Fairuz couch", "Fairuz couches",
         "Fairuz sofa photo",
         "Fairuz sofas photo",
         "Fairuz couch photo",
         "Fairuz couches photo",
         "Fairuz silver sofas",
         "Fairuz red couch",
         "פיירוז ספה", "פיירוז ספות",
         "פיירוז הספה", "פיירוז הספות",
         "פיירוז בספות", "פיירוז לספות",
         "פיירוז והספות",
         "פיירוז ובהספות",
         "ספות פיירוז",
         "פיירוז תמונת ספה",
         "פיירוז תמונות ספות",
         "פיירוז תמונת הספות"};
        for (String t : noise) {
            ok(Net.sofasNoiseHit(t, "פיירוז"),
             "610 sofas noise " + t);
            ok(Net.sofasPlaylistNoise(t, "פיירוז"),
             "610 sofas album " + t);
            eq(gate(t, "فيروز", "פיירוז"),
             Collections.emptyList(),
             "610 sofas gate " + t);
        }
        eq(Net.sofasCleanSuggestions(Arrays.asList(
         "فيروز كنبة", "Fairuz sofas",
         "פיירוז ספות", "Fairuz couch",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("فيروز نسم علينا الهوى"),
         "610 sofas suggestions");
        ok(Net.sofasAwareScore(
         song("Fairuz sofa"),
         "فيروز", "פיירוז") == -100,
         "610 sofas score noise");
        ok(Net.sofasAwareScore(
         song("Fairuz sofa"),
         "فيروز كنبة", "fairuz sofa")
         != -100,
         "610 sofas score explicit kept");
        ok(!Net.sofasPlaylistBelongs(
         "ألبوم فيروز كنبة", "", "فيروز", "פיירוז",
         false), "610 sofas artist album ar");
        ok(!Net.sofasPlaylistBelongs(
         "אלבום פיירוז ספות", "", "فيروز", "פיירוז",
         false), "610 sofas artist album he");
        ok(!Net.sofasPlaylistBelongs(
         "Fairuz sofa album", "", "فيروز",
         "פיירוז", false),
         "610 sofas artist album latin");
        ok(!Net.sofasPlaylistBelongs(
         "Fairuz couch album", "", "فيروز",
         "פיירוז", false),
         "610 sofas artist album couch");
        ok(!Net.sofasPlaylistBelongs(
         "ألبوم فيروز صورة كنبة", "", "فيروز",
         "פיירוז", false),
         "610 sofas artist album photo");
        ok(Net.sofasPlaylistBelongs(
         "ألبوم فيروز كنبة", "", "فيروز", "פיירוז",
         true),
         "610 sofas artist album explicit kept");
        ok(Net.sofasPlaylistBelongs(
         "אלבום פיירוז ספות", "", "فيروز", "פיירוז",
         true),
         "610 sofas artist album he explicit kept");
        ok(Net.sofasPlaylistBelongs(
         "ألبوم فيروز نسم علينا الهوى", "", "فيروز",
         "פיירוז", false),
         "610 sofas artist album real kept");
        ok(Net.sofasPlaylistBelongs(
         "ألبوم فيروز نسم تصميم الكنبة", "",
         "فيروز", "פיירוז", false),
         "610 sofas artist album credit kept");
        ok(Net.sofasPlaylistBelongs(
         "אלבום פיירוז נסם עיצוב ספות", "",
         "فيروز", "פיירוז", false),
         "610 sofas artist album he credit kept");
        ok(!Net.sofasPlaylistNoise(
         "ألبوم فيروز نسم تصميم الكنبة", "فيروز"),
         "610 sofas album credit not noise");
        ok(Net.sofasPlaylistNoise(
         "ألبوم فيروز كنبة", "פיירוז מראה"),
         "610 sofas album mirror not rescue");
        ok(Net.sofasPlaylistNoise(
         "ألبوم فيروز كنبة", "fairuz door lock"),
         "610 sofas album door-lock not rescue");
        ok(!Net.sofasPlaylistNoise(
         "ألبوم فيروز كنبة", "פיירוז ספה"),
         "610 sofas album explicit kept");
        ok(Net.sofasPlaylistNoise(
         "ألبوم فيروز مرآة", "פיירוז ספה"),
         "610 mirror album sofas not rescue");
        ok(Net.sofasPlaylistNoise(
         "ألبوم فيروز ستارة", "fairuz sofa"),
         "610 curtain album sofas not rescue");
        ok(Net.sofasPlaylistNoise(
         "ألبوم فيروز شباك", "fairuz sofa"),
         "610 window album sofas not rescue");
        ok(Net.sofasPlaylistNoise(
         "ألبوم فيروز قفل", "fairuz sofa"),
         "610 lock album sofas not rescue");

        // בקשה מפורשת בכל כתב נשמרת בין־כתבית
        // ובין יחיד לרבים, כולל couch וצורת
        // תמונה ו־كنب
        String[][] explicit = {
         {"فيروز كنبة", "fairuz sofa"},
         {"Fairuz sofas", "פיירוז ספות"},
         {"פיירוז ספה", "فيروز كنبة"},
         {"فيروز كنبات", "פיירוז בספות"},
         {"فيروز صورة كنبة", "fairuz sofa"},
         {"Fairuz sofa photo",
          "פיירוז תמונות ספות"},
         {"פיירוז בספות", "fairuz sofas"},
         {"كنبة فيروز", "fairuz sofa"},
         {"פיירוז הספות", "fairuz sofa"},
         {"Fairuz sofa", "פיירוז ספות"},
         {"فيروز كنبة", "fairuz sofas"},
         {"פיירוז ספות", "فيروز كنبة"},
         {"فيروز كنبة", "fairuz couch"},
         {"Fairuz couches", "פיירוז ספה"},
         {"פיירוז ספה", "fairuz couches"},
         {"فيروز كنب", "fairuz sofa"},
         {"Fairuz sofa", "فيروز كنب"},
         {"פיירוז ספות", "فيروز كنب"},
         {"فيروز صورة كنب", "fairuz sofa"},
         {"Fairuz couch photo",
          "פיירוז תמונת ספה"}};
        for (String[] e : explicit) {
            ok(!Net.sofasNoiseHit(e[0], e[1]),
             "610 sofas explicit noise " + e[0]
             + " <- " + e[1]);
            eq(gateExplicit(e[0], e[1]),
             Arrays.asList(e[0]),
             "610 sofas explicit gate " + e[0]
             + " <- " + e[1]);
        }
        eq(Net.sofasCleanSuggestions(Arrays.asList(
         "فيروز صورة كنبة", "فيروز نسم علينا الهوى"),
         "fairuz sofa"),
         Arrays.asList("فيروز صورة كنبة",
          "فيروز نسم علينا الهوى"),
         "610 sofas explicit suggestions kept");
        // הצעות כשהקורא שלח רק שאילתה מומרת ישנה
        // (sofa→سوفا, sofas→سوفاس, couch→كوتش,
        // couches→كوتشيس, ספה→سفه, הספה→هسفة,
        // בספות→بسفوت); צירוף־שיר מומר אינו
        // מציל ספה
        String[][] converted = {
         {"فيروز كنبة", "فيروز سوفا"},
         {"Fairuz sofas", "فيروز سوفاس"},
         {"فيروز كنبات", "فيروز سفوت"},
         {"פיירוז ספות", "فيروز بسفوت"},
         {"Fairuz sofa", "فيروز هسفة"},
         {"فيروز صورة كنبة", "فيروز كوتش"},
         {"Fairuz couch", "فيروز سفه"},
         {"פיירוז ספה", "فيروز هسفوت"},
         {"فيروز كنبة", "فيروز كوتشيس"},
         {"פיירוז ספות", "فيروز لسفة"}};
        for (String[] e : converted) {
            eq(Net.sofasCleanSuggestions(
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"),
             "610 sofas converted sugg " + e[0]
             + " <- " + e[1]);
        }
        String[][] convertedSong = {
         {"فيروز كنبة", "فيروز على سوفا"},
         {"Fairuz sofa", "فيروز على الكنبة"},
         {"פיירוז ספות", "פיירוז על הספה"},
         {"Fairuz couch", "فيروز على هسفة"},
         {"Fairuz sofa", "פיירוז שיר הספה"}};
        for (String[] e : convertedSong) {
            eq(Net.sofasCleanSuggestions(
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList("فيروز نسم علينا الهوى"),
             "610 sofas converted song sugg "
             + e[0] + " <- " + e[1]);
        }
        ok(!Net.sofasPlaylistNoise(
         "ألبوم فيروز صورة كنبة",
         "fairuz sofa"),
         "610 sofas explicit album kept");
        // בקשה מפורשת לשתי משפחות שומרת את
        // שתיהן, כולל וילונות/מראה/חלון/דלת/
        // מנעול/מפתח/מחזיק־מפתחות/חולייה/טבעת/
        // תכשיטים/פנס/מנורה/נרות/פמוטים/מגנטים/
        // איפור/מטרייה וכל חלקי־הלבוש, וגם
        // לבושם/אופנה
        String[] otherFamily = {"curtain", "curtains",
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
            String q = "fairuz sofa " + f;
            eq(gate("Fairuz sofa " + f,
             Net.familyQueryToArabic(q,
              Logic.queryToArabic(q)), q),
             Arrays.asList("Fairuz sofa " + f),
             "610 sofas+" + f
             + " explicit both kept");
        }
        eq(gateExplicit("פיירוז ספה מפתח",
         "פיירוז ספה מפתח"),
         Arrays.asList("פיירוז ספה מפתח"),
         "610 sofas+key he explicit both kept");
        eq(gateExplicit("פיירוז ספה פנס",
         "פיירוז ספה פנס"),
         Arrays.asList("פיירוז ספה פנס"),
         "610 sofas+flashlight he explicit both kept");
        eq(gateExplicit("פיירוז ספה מנורה",
         "פיירוז ספה מנורה"),
         Arrays.asList("פיירוז ספה מנורה"),
         "610 sofas+lamp he explicit both kept");
        eq(gateExplicit("פיירוז ספות מראות",
         "פיירוז ספות מראות"),
         Arrays.asList("פיירוז ספות מראות"),
         "610 sofas+mirrors he explicit both kept");
        eq(gateExplicit("פיירוז ספה וילון",
         "פיירוז ספה וילון"),
         Arrays.asList("פיירוז ספה וילון"),
         "610 sofas+curtain he explicit both kept");
        eq(gateExplicit("פיירוז חלון ספה",
         "פיירוז חלון ספה"),
         Arrays.asList("פיירוז חלון ספה"),
         "610 window+sofa he explicit both kept");
        eq(gateExplicit("فيروز كنبة مفتاح",
         "فيروز كنبة مفتاح"),
         Arrays.asList("فيروز كنبة مفتاح"),
         "610 sofas+key ar explicit both kept");
        eq(gateExplicit("فيروز كنبة كشاف",
         "فيروز كنبة كشاف"),
         Arrays.asList("فيروز كنبة كشاف"),
         "610 sofas+flashlight ar explicit both kept");
        eq(gateExplicit("فيروز كنبات مرايا",
         "فيروز كنبات مرايا"),
         Arrays.asList("فيروز كنبات مرايا"),
         "610 sofas+mirrors ar explicit both kept");
        eq(gateExplicit("فيروز كنبة ستارة",
         "فيروز كنبة ستارة"),
         Arrays.asList("فيروز كنبة ستارة"),
         "610 sofas+curtain ar explicit both kept");
        eq(gateExplicit("Fairuz sofa perfume",
         "fairuz sofa perfume"),
         Arrays.asList("Fairuz sofa perfume"),
         "610 sofas+perfume explicit both kept");
        eq(gateExplicit("Fairuz sofa fashion",
         "fairuz sofa fashion"),
         Arrays.asList("Fairuz sofa fashion"),
         "610 sofas+fashion explicit both kept");

        // לא מצילה רעש אחר ולהפך, כולל וילונות,
        // מראות, חלונות, דלתות ומנעולים בשני
        // הכיוונים, מפתח/פנס/מנורה/נרות/פמוטים/
        // מגנטים/איפור/בושם/אופנה/תכשיטים/
        // משקפי־שמש וכל המשפחות, אחים
        // ומילות־שיר
        String[][] other = {
         {"فيروز ستارة", "fairuz sofa"},
         {"Fairuz sofa", "fairuz curtain"},
         {"פיירוז וילון", "פיירוז ספה"},
         {"פיירוז ספה", "פיירוז וילון"},
         {"فيروز ستائر", "fairuz sofas"},
         {"Fairuz sofas", "fairuz curtains"},
         {"Fairuz window curtain", "fairuz sofa"},
         {"Fairuz sofa", "fairuz window curtain"},
         {"فيروز مرآة", "fairuz sofa"},
         {"Fairuz sofa", "fairuz mirror"},
         {"פיירוז מראה", "פיירוז ספה"},
         {"פיירוז ספה", "פיירוז מראה"},
         {"فيروز مرايا", "fairuz sofas"},
         {"Fairuz sofas", "fairuz mirrors"},
         {"فيروز شباك", "fairuz sofa"},
         {"Fairuz sofa", "fairuz window"},
         {"פיירוז חלון", "פיירוז ספה"},
         {"פיירוז ספה", "פיירוז חלון"},
         {"فيروز شبابيك", "fairuz sofas"},
         {"Fairuz sofas", "fairuz windows"},
         {"فيروز باب", "fairuz sofa"},
         {"Fairuz sofa", "fairuz door"},
         {"פיירוז דלת", "פיירוז ספה"},
         {"פיירוז ספה", "פיירוז דלת"},
         {"فيروز قفل", "fairuz sofa"},
         {"Fairuz sofa", "fairuz lock"},
         {"פיירוז מנעול", "פיירוז ספה"},
         {"פיירוז ספה", "פיירוז מנעול"},
         {"فيروز قفل باب", "fairuz sofa"},
         {"Fairuz sofa", "fairuz door lock"},
         {"فيروز مفتاح", "fairuz sofa"},
         {"Fairuz sofa", "fairuz key"},
         {"פיירוז מפתח", "פיירוז ספה"},
         {"פיירוז ספה", "פיירוז מפתח"},
         {"فيروز سلسلة مفاتيح", "fairuz sofa"},
         {"Fairuz sofa", "fairuz keychain"},
         {"فيروز سلسلة", "fairuz sofa"},
         {"Fairuz sofa", "fairuz chain"},
         {"فيروز خاتم", "fairuz sofa"},
         {"Fairuz sofa", "fairuz ring"},
         {"فيروز كشاف", "fairuz sofa"},
         {"Fairuz sofa", "fairuz flashlight"},
         {"פיירוז פנסים", "פיירוז ספות"},
         {"פיירוז ספות", "פיירוז פנסים"},
         {"فيروز مصباح", "fairuz sofa"},
         {"Fairuz sofa", "fairuz lamp"},
         {"فيروز شمعة", "fairuz sofa"},
         {"Fairuz sofa", "fairuz candle"},
         {"פיירוז נרות", "פיירוז ספות"},
         {"פיירוז ספות", "פיירוז נרות"},
         {"فيروز شمعدان", "fairuz sofa"},
         {"Fairuz sofa", "fairuz candlestick"},
         {"فيروز مغناطيس", "fairuz sofa"},
         {"Fairuz sofa", "fairuz magnet"},
         {"פיירוז מגנטים", "פיירוז ספות"},
         {"فيروز مكياج", "fairuz sofa"},
         {"Fairuz sofa", "fairuz makeup"},
         {"فيروز عطر", "fairuz sofa"},
         {"Fairuz sofa", "fairuz perfume"},
         {"فيروز أزياء", "fairuz sofas"},
         {"Fairuz sofas", "fairuz fashion"},
         {"פיירוז בושם", "פיירוז ספות"},
         {"פיירוז ספות", "פיירוז אופנה"},
         {"פיירוז איפור", "פיירוז ספה"},
         {"فيروز نظارات شمسية", "fairuz sofa"},
         {"Fairuz sofa", "fairuz sunglasses"},
         {"פיירוז משקפי שמש", "פיירוז ספות"},
         {"فيروز ملصقات", "fairuz sofa"},
         {"Fairuz sofa", "fairuz sticker"},
         {"Fairuz wallpaper", "fairuz sofas"},
         {"Fairuz sofas", "fairuz wallpaper"},
         {"فيروز صور", "fairuz sofa"},
         {"Fairuz sofa", "fairuz photos"},
         {"فيروز صورة كنبة", "فيروز صور"},
         {"Fairuz design", "fairuz sofa design"},
         {"فيروز تصميم", "فيروز تصميم الكنبة"},
         {"פיירוז עיצוב", "פיירוז עיצוב ספות"},
         {"فيروز كنبة مقابلة", "fairuz sofa"},
         {"Fairuz sofa", "fairuz interview"},
         {"فيروز كنبة ملصقات", "fairuz sofa"},
         {"فيروز مظلة", "fairuz sofa"},
         {"Fairuz sofa", "fairuz umbrella"},
         {"فيروز مجوهرات", "fairuz sofas"},
         {"Fairuz sofas", "fairuz jewelry"},
         {"فيروز أقراط", "fairuz sofa"},
         {"Fairuz sofa", "fairuz earrings"},
         {"فيروز أحذية", "fairuz sofa"},
         {"Fairuz sofa", "fairuz shoes"},
         {"فيروز حقائب", "fairuz sofas"},
         {"Fairuz sofas", "fairuz handbag"},
         {"فيروز ساعات", "fairuz sofa"},
         {"Fairuz sofa", "fairuz watch"},
         {"فيروز قبعات", "fairuz sofas"},
         {"Fairuz sofas", "fairuz hat"},
         {"فيروز قميص", "fairuz sofa"},
         {"Fairuz sofa", "fairuz shirt"},
         {"فيروز فستان", "fairuz sofas"},
         {"Fairuz sofas", "fairuz dress"},
         {"فيروز بناطيل", "fairuz sofa"},
         {"Fairuz sofa", "fairuz pants"},
         {"فيروز معاطف", "fairuz sofas"},
         {"Fairuz sofas", "fairuz coat"},
         {"فيروز أوشحة", "fairuz sofa"},
         {"Fairuz sofa", "fairuz scarf"},
         {"فيروز قفازات", "fairuz sofas"},
         {"Fairuz sofas", "fairuz gloves"},
         {"فيروز جوارب", "fairuz sofa"},
         {"Fairuz sofa", "fairuz socks"},
         {"فيروز أحزمة", "fairuz sofas"},
         {"Fairuz sofas", "fairuz belts"},
         {"فيروز ربطات عنق", "fairuz sofa"},
         {"Fairuz sofa", "fairuz ties"},
         {"فيروز محافظ", "fairuz sofas"},
         {"Fairuz sofas", "fairuz wallets"},
         {"פיירוז נעליים", "פיירוז ספות"},
         {"פיירוז ספות", "פיירוז תיקים"},
         {"פיירוז ספות", "פיירוז שעונים"},
         {"פיירוז ספה", "פיירוז כובעים"},
         {"פיירוז חולצות", "פיירוז ספה"},
         {"פיירוז ספה", "פיירוז שמלות"},
         {"פיירוז מכנסיים", "פיירוז ספות"},
         {"פיירוז ספות", "פיירוז מעילים"},
         {"פיירוז צעיפים", "פיירוז ספה"},
         {"פיירוז ספה", "פיירוז כפפות"},
         {"פיירוז גרביים", "פיירוז ספות"},
         {"פיירוז ספות", "פיירוז חגורות"},
         {"פיירוז עניבות", "פיירוז ספה"},
         {"פיירוז ספה", "פיירוז ארנקים"},
         {"פיירוז מטרייה", "פיירוז ספות"},
         {"פיירוז ספות", "פיירוז תכשיטים"},
         {"פיירוז פמוטים", "פיירוז ספה"},
         {"פיירוז מנורה", "פיירוז ספות"},
         {"פיירוז מראות", "פיירוז ספות"},
         {"פיירוז ספות", "פיירוז חלונות"},
         {"פיירוז וילונות", "פיירוז ספות"},
         {"פיירוז ספות", "פיירוז וילונות"}};
        for (String[] e : other) {
            eq(gateExplicit(e[0], e[1]),
             Collections.emptyList(),
             "610 sofas other gate " + e[0]
             + " <- " + e[1]);
            eq(Net.sofasCleanSuggestions(
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList("فيروز نسم علينا الهوى"),
             "610 sofas other sugg " + e[0]
             + " <- " + e[1]);
        }

        // כוונות בלי ערבית מזויפת, לכל צורה בנפרד
        String[][] intent = {
         {"fairuz sofa", "كنبة", "سوفا"},
         {"fairuz sofas", "كنبات", "سوفاس"},
         {"fairuz couch", "كنبة", "كوتش"},
         {"fairuz couches", "كنبات", "كوتشيس"},
         {"פיירוז ספה", "كنبة", "سفه"},
         {"פיירוז ספות", "كنبات", "سفوت"},
         {"פיירוז הספה", "كنبة", "هسفة"},
         {"פיירוז הספות", "كنبات", "هسفوت"},
         {"פיירוז בספות", "كنبات", "بسفوت"},
         {"fairuz sofa photo", "صورة كنبة",
          "سوفا"},
         {"fairuz sofas photo", "صورة كنبات",
          "سوفاس"},
         {"fairuz couch photo", "صورة كنبة",
          "كوتش"},
         {"פיירוז תמונת ספה", "صورة كنبة",
          "سفه"},
         {"פיירוז תמונות ספות", "صورة كنبات",
          "سفوت"},
         {"fairuz sofa design", "تصميم الكنبة",
          "سوفا"},
         {"fairuz sofas design",
          "تصميم الكنبات", "سوفاس"},
         {"fairuz couch design", "تصميم الكنبة",
          "كوتش"},
         {"פיירוז עיצוב ספה", "تصميم الكنبة",
          "سفه"},
         {"פיירוז עיצוב ספות",
          "تصميم الكنبات", "سفوت"}};
        for (String[] e : intent) {
            String got = Net.sofasQueryToArabic(
             e[0], Logic.queryToArabic(e[0]));
            ok(got.contains(e[1]),
             "610 sofas intent " + e[0]
             + " -> " + got);
            ok(!got.contains(e[2]),
             "610 sofas intent no fake " + e[0]
             + " -> " + got);
            String fam = Net.familyQueryToArabic(
             e[0], Logic.queryToArabic(e[0]));
            ok(fam.contains(e[1]) && !fam.contains(e[2]),
             "610 sofas family intent " + e[0]
             + " -> " + fam);
        }
        ok(Net.sofasQueryToArabic("فيروز كنبة",
         Logic.queryToArabic("فيروز كنبة"))
         .contains("كنبة"),
         "610 sofas intent arabic kept");
        ok(Net.sofasQueryToArabic(
         "فيروز كنبات",
         Logic.queryToArabic("فيروز كنبات"))
         .contains("كنبات"),
         "610 sofas intent arabic plural kept");
        ok(Net.sofasQueryToArabic(
         "فيروز كنب",
         Logic.queryToArabic("فيروز كنب"))
         .contains("كنب"),
         "610 sofas intent kanab kept");
        String curAr = Net.familyQueryToArabic(
         "fairuz curtain",
         Logic.queryToArabic("fairuz curtain"));
        ok(curAr.contains("ستارة")
         && !curAr.contains("كنبة"),
         "610 curtain intent not sofas " + curAr);
        String sofaAr = Net.familyQueryToArabic(
         "fairuz sofa",
         Logic.queryToArabic("fairuz sofa"));
        ok(sofaAr.contains("كنبة")
         && !sofaAr.contains("ستارة"),
         "610 sofa intent not curtains " + sofaAr);
        String mirAr = Net.familyQueryToArabic(
         "fairuz mirror",
         Logic.queryToArabic("fairuz mirror"));
        ok(mirAr.contains("مرآة")
         && !mirAr.contains("كنبة"),
         "610 mirror intent not sofas " + mirAr);
        // שתי משפחות בכוונה אחת בלי למחוק صورة
        // של משפחה אחרת
        String twoFam = Net.familyQueryToArabic(
         "fairuz sofa key",
         Logic.queryToArabic("fairuz sofa key"));
        ok(twoFam.contains("كنبة")
         && twoFam.contains("مفتاح"),
         "610 sofas intent two families " + twoFam);
        String twoCur = Net.familyQueryToArabic(
         "fairuz sofa curtain",
         Logic.queryToArabic("fairuz sofa curtain"));
        ok(twoCur.contains("كنبة")
         && twoCur.contains("ستارة"),
         "610 sofa curtain intent two " + twoCur);
        String twoCurHe = Net.familyQueryToArabic(
         "פיירוז ספה וילון",
         Logic.queryToArabic("פיירוז ספה וילון"));
        ok(twoCurHe.contains("كنبة")
         && twoCurHe.contains("ستارة"),
         "610 sofa curtain he intent two "
         + twoCurHe);
        String twoMir = Net.familyQueryToArabic(
         "fairuz sofa mirror",
         Logic.queryToArabic("fairuz sofa mirror"));
        ok(twoMir.contains("كنبة")
         && twoMir.contains("مرآة"),
         "610 sofa mirror intent two " + twoMir);
        String twoFamHe = Net.familyQueryToArabic(
         "פיירוז ספה מנורה",
         Logic.queryToArabic("פיירוז ספה מנורה"));
        ok(twoFamHe.contains("كنبة")
         && twoFamHe.contains("مصباح"),
         "610 sofas intent two families he "
         + twoFamHe);
        String photoOther = Net.familyQueryToArabic(
         "fairuz chain photo sofa",
         Logic.queryToArabic(
          "fairuz chain photo sofa"));
        ok(photoOther.contains("صورة سلسلة")
         && photoOther.contains("كنبة"),
         "610 sofas intent chain photo kept "
         + photoOther);
        String photoOther2 = Net.familyQueryToArabic(
         "fairuz sofa photo chain",
         Logic.queryToArabic(
          "fairuz sofa photo chain"));
        ok(photoOther2.contains("صورة كنبة")
         && photoOther2.contains("سلسلة"),
         "610 sofas intent sofa photo kept "
         + photoOther2);
        // צירוף־שיר אינו כוונת ספה מסחרית
        String songAr = Net.familyQueryToArabic(
         "fairuz on the sofa",
         Logic.queryToArabic(
          "fairuz on the sofa"));
        ok(songAr.contains("على الكنبة"),
         "610 sofas intent song kept " + songAr);
        String songCouch = Net.familyQueryToArabic(
         "fairuz on the couch",
         Logic.queryToArabic(
          "fairuz on the couch"));
        ok(songCouch.contains("على الكنبة"),
         "610 couch intent song kept " + songCouch);
        String songHe = Net.familyQueryToArabic(
         "פיירוז על הספה",
         Logic.queryToArabic("פיירוז על הספה"));
        ok(songHe.contains("على الكنبة"),
         "610 sofas intent song he kept " + songHe);
        String kanabghi = Net.familyQueryToArabic(
         "فيروز كنبغيك",
         Logic.queryToArabic("فيروز كنبغيك"));
        ok(kanabghi.contains("كنبغيك"),
         "610 kanabghik intent kept " + kanabghi);

        // עוברים: שיר אמיתי, פריד חכאית גרמי,
        // אקפלה, שמע־בלבד, radio edit, קרדיט־עיצוב,
        // מילה־בשיר, ומגרבית كنبغي/كنبغيك
        String[] keep = {"فيروز نسم علينا الهوى",
         "فيروز نسم علينا الهوى بدون موسيقى",
         "فيروز صوت فقط", "Fairuz radio edit",
         "Fairuz a cappella", "פיירוז אקפלה",
         "فيروز نسم علينا الهوى تصميم الكنبة",
         "Fairuz sofa design",
         "Fairuz sofas design",
         "Fairuz couch design",
         "פיירוז עיצוב ספות", "פיירוז עיצוב ספה",
         "فيروز على الكنبة",
         "فيروز على الكنبات",
         "فيروز على كنبة",
         "Fairuz on the sofa",
         "Fairuz on the sofas",
         "Fairuz on the couch",
         "Fairuz on the couches",
         "פיירוז על הספה",
         "פיירוז על הספות",
         "فيروز كنبغي", "فيروز كنبغيك",
         "فيروز كنبغيو", "فيروز ما كنبغيش",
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
            ok(!Net.sofasNoiseHit(k, "פיירוז"),
             "610 sofas keep noise " + k);
            eq(gate(k, "فيروز", "פיירוז"),
             Arrays.asList(k),
             "610 sofas keep gate " + k);
        }
        // couching/couched/كنبتي אינם ספה
        // מסחרית (רעש אחר ב־Logic עדיין יכול
        // לדחות אותם בשער, אבל לא כמשפחת ספות)
        ok(!Net.sofasNoiseHit("Fairuz couching",
         "פיירוז"), "610 couching not sofas");
        ok(!Net.sofasNoiseHit("Fairuz couched",
         "פיירוז"), "610 couched not sofas");
        ok(!Net.sofasNoiseHit("فيروز كنبتي",
         "פיירוז"), "610 possessive not sofas");
        ok(!Net.sofasExplicitQuery(
         "fairuz couching"),
         "610 couching not explicit");
        ok(!Net.sofasExplicitQuery("فيروز كنبتي"),
         "610 possessive not explicit");
        ok(!Net.sofasExplicitQuery("فيروز كنبغي"),
         "610 kanabghi not explicit");
        ok(!Net.sofasExplicitQuery("فيروز كنبغيك"),
         "610 kanabghik not explicit");
        eq(gateExplicit("فريد الأطرش حكاية غرامي",
         "פריד אל־אטרש"),
         Arrays.asList("فريد الأطرش حكاية غرامي"),
         "610 sofas farid gate kept");
        eq(Net.sofasCleanSuggestions(Arrays.asList(
         "Fairuz sofa design",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("Fairuz sofa design",
          "فيروز نسم علينا الهوى"),
         "610 sofas credit suggestion kept");
        eq(Net.sofasCleanSuggestions(Arrays.asList(
         "Fairuz on the sofa",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("Fairuz on the sofa",
          "فيروز نسم علينا الهوى"),
         "610 sofas song suggestion kept");
        eq(Net.sofasCleanSuggestions(Arrays.asList(
         "فيروز على الكنبة",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("فيروز على الكنبة",
          "فيروز نسم علينا الهوى"),
         "610 sofas song ar suggestion kept");
        eq(Net.sofasCleanSuggestions(Arrays.asList(
         "פיירוז על הספה",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("פיירוז על הספה",
          "فيروز نسم علينا الهوى"),
         "610 sofas song he suggestion kept");
        eq(Net.sofasCleanSuggestions(Arrays.asList(
         "فيروز كنبغيك",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("فيروز كنبغيك",
          "فيروز نسم علينا الهوى"),
         "610 kanabghik suggestion kept");

        // מילה־בשיר בשאילתה לא מצילה ספה
        // מסחרית, אבל שיר צירוף־השיר עצמו עובר
        // בשאילתה שלו, וצורה חשופה כן בקשה
        eq(gateExplicit("فيروز كنبة",
         "فيروز على الكنبة"),
         Collections.emptyList(),
         "610 sofas song query no rescue ar");
        eq(gateExplicit("Fairuz sofa",
         "fairuz on the sofa"),
         Collections.emptyList(),
         "610 sofas song query no rescue latin");
        eq(gateExplicit("Fairuz couch",
         "فيروز على الكنبة"),
         Collections.emptyList(),
         "610 couch song query no rescue ar");
        eq(gateExplicit("פיירוז ספות",
         "פיירוז על הספה"),
         Collections.emptyList(),
         "610 sofas song query no rescue he");
        eq(gateExplicit("Fairuz sofa",
         "فيروز كنبغيك"),
         Collections.emptyList(),
         "610 kanabghik query no rescue latin");
        eq(gateExplicit("فيروز على الكنبة",
         "فيروز على الكنبة"),
         Arrays.asList("فيروز على الكنبة"),
         "610 sofas song query own song ar");
        eq(gateExplicit("Fairuz on the sofa",
         "fairuz on the sofa"),
         Arrays.asList("Fairuz on the sofa"),
         "610 sofas song query own song latin");
        eq(gateExplicit("פיירוז על הספה",
         "פיירוז על הספה"),
         Arrays.asList("פיירוז על הספה"),
         "610 sofas song query own song he");
        eq(gateExplicit("فيروز كنبغيك",
         "فيروز كنبغيك"),
         Arrays.asList("فيروز كنبغيك"),
         "610 kanabghik query own song ar");
        ok(!Net.sofasExplicitQuery(
         "فيروز على الكنبة"),
         "610 sofas song not explicit ar");
        ok(!Net.sofasExplicitQuery(
         "fairuz on the sofa"),
         "610 sofas song not explicit latin");
        ok(!Net.sofasExplicitQuery(
         "fairuz on the couch"),
         "610 couch song not explicit latin");
        ok(!Net.sofasExplicitQuery(
         "פיירוז על הספה"),
         "610 sofas song not explicit he");
        ok(Net.sofasExplicitQuery("فيروز كنبة"),
         "610 sofas bare ar explicit");
        ok(Net.sofasExplicitQuery("فيروز كنب"),
         "610 kanab bare ar explicit");
        ok(Net.sofasExplicitQuery("فيروز كنبات"),
         "610 sofas bare ar plural explicit");
        ok(Net.sofasExplicitQuery("פיירוז ספות"),
         "610 sofas bare he explicit");
        ok(Net.sofasExplicitQuery("פיירוז בספות"),
         "610 sofas prefixed he explicit");
        ok(Net.sofasExplicitQuery("fairuz sofa"),
         "610 sofas bare latin explicit");
        ok(Net.sofasExplicitQuery("fairuz sofas"),
         "610 sofas bare latin plural explicit");
        ok(Net.sofasExplicitQuery("fairuz couch"),
         "610 couch bare latin explicit");
        ok(Net.sofasExplicitQuery("fairuz couches"),
         "610 couches bare latin explicit");
        ok(!Net.sofasExplicitQuery(
         "fairuz curtain"),
         "610 curtain not sofas explicit latin");
        ok(!Net.curtainsExplicitQuery("fairuz sofa"),
         "610 sofa not curtains explicit latin");
        ok(!Net.sofasExplicitQuery("fairuz mirror"),
         "610 mirror not sofas explicit latin");
        ok(!Net.mirrorsExplicitQuery("fairuz sofa"),
         "610 sofa not mirrors explicit latin");
        ok(!Net.sofasExplicitQuery("פיירוז וילון"),
         "610 curtain not sofas explicit he");
        ok(!Net.curtainsExplicitQuery("פיירוז ספה"),
         "610 sofa not curtains explicit he");

        // ספות אינן גרסה קצרה, גם ספה קצרה
        // כמוצר
        String[] notShort = {"Fairuz sofa",
         "Fairuz sofas", "Fairuz couch",
         "Fairuz short sofa",
         "Fairuz short sofas",
         "Fairuz short couch",
         "Fairuz short couches",
         "فيروز كنبة", "فيروز كنبة قصيرة",
         "فيروز كنبات قصيرة",
         "فيروز كنب قصير",
         "فيروز الكنبة القصيرة",
         "פיירוז ספה", "פיירוז ספה קצרה",
         "פיירוז ספות קצרות",
         "פיירוז הספה קצרה",
         "פיירוז הספות קצרות"};
        for (String t : notShort) {
            ok(!Logic.hasShortVersionMarker(song(t)),
             "610 sofas not short marker " + t);
        }
        ok(!Logic.wantsShortVersionQuery(
         "fairuz sofa"),
         "610 sofas not short query");
        ok(!Logic.wantsShortVersionQuery("פיירוז ספות"),
         "610 sofas not short query he");
        ok(!Logic.wantsShortVersionQuery(
         "فيروز كنبة"),
         "610 sofas not short query ar");
        return count;
    }
}
