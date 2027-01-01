package com.shirarabic.app;
import java.util.*;
// Search tests 60.4 (search only, no version bump):
// keys/keychains (مفتاح/المفتاح/مفاتيح/
// سلسلة مفاتيح/حلقة مفاتيح/صورة مفتاح,
// key/keys/keychain/keychains/key ring/
// key photo, מפתח/מפתחות/מחזיק מפתחות/
// מחזיקי מפתחות/תמונת מפתח) on the singer's
// name, closed uniformly in Net (gate/
// suggestions/albums/artist page) in every
// script, as a family separate from all 23
// previous families up to flashlights: a key
// request does not rescue chain/ring/jewelry/
// flashlight/lamp/candles/magnets/makeup/
// umbrella/perfume etc. or vice versa, and a
// request for two families keeps both. In
// particular سلسلة مفاتيح is not a chain
// request and key ring is not a ring. Song
// words stay: مفتاح القلب/مفتاح قلبي, key to
// my heart, מפתח הלב/מפתח ללב, مفتاح موسيقي/
// מפתח מוזיקלי, مقام; bare مفتاح/key/מפתח
// are commercial forms.
public final class Test604Search {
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
        for (Song s : Net.keysArabicOnly(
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
        // מפתחות על שם הזמר נדחים בכל כתב, כולל
        // תחיליות מחוברות, סמיכות مفتاح فيروز/
        // מפתחות פיירוז וצורת صورة مفتاح/תמונת
        // מפתח; سلسلة مفاتيح/key ring הם מחזיק,
        // לא חולייה/טבעת
        String[] noise = {"فيروز مفتاح",
         "فيروز المفتاح", "مفتاح فيروز",
         "فيروز مفاتيح", "فيروز المفاتيح",
         "مفاتيح فيروز",
         "فيروز سلسلة مفاتيح",
         "فيروز سلسلة المفاتيح",
         "سلسلة مفاتيح فيروز",
         "فيروز سلاسل مفاتيح",
         "فيروز حلقة مفاتيح",
         "فيروز حلقة المفاتيح",
         "فيروز حلقات مفاتيح",
         "فيروز صورة مفتاح", "فيروز صور مفتاح",
         "فيروز صورة المفتاح",
         "فيروز صورة مفاتيح",
         "فيروز صورة سلسلة مفاتيح",
         "فيروز صورة حلقة مفاتيح",
         "فيروز بالمفتاح", "فيروز والمفاتيح",
         "فيروز للمفتاح", "فيروز بمفتاح",
         "فيروز بسلسلة مفاتيح",
         "فيروز وبحلقة مفاتيح",
         "فيروز مفتاح ذهبي", "فيروز مفاتيح فضية",
         "Fairuz key", "Fairuz keys",
         "Fairuz keychain", "Fairuz keychains",
         "Fairuz key ring", "Fairuz key rings",
         "Fairuz key chain",
         "Fairuz key photo", "Fairuz keys photo",
         "Fairuz keychain photo",
         "Fairuz key ring photo",
         "Fairuz silver keys",
         "פיירוז מפתח", "פיירוז מפתחות",
         "פיירוז במפתחות", "פיירוז המפתחות",
         "פיירוז למפתח", "פיירוז והמפתחות",
         "פיירוז ובהמפתחות",
         "פיירוז מחזיק מפתחות",
         "פיירוז מחזיקי מפתחות",
         "פיירוז במחזיק מפתחות",
         "פיירוז תמונת מפתח", "פיירוז תמונות מפתחות",
         "פיירוז תמונת המפתחות",
         "פיירוז תמונת מחזיק מפתחות"};
        for (String t : noise) {
            ok(Net.keysNoiseHit(t, "פיירוז"),
             "604 keys noise " + t);
            ok(Net.keysPlaylistNoise(t, "פיירוז"),
             "604 keys album " + t);
            eq(gate(t, "فيروز", "פיירוז"),
             Collections.emptyList(),
             "604 keys gate " + t);
        }
        eq(Net.keysCleanSuggestions(Arrays.asList(
         "فيروز مفتاح", "Fairuz keys",
         "פיירוז מפתחות", "Fairuz keychain",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("فيروز نسم علينا الهوى"),
         "604 keys suggestions");
        ok(Net.keysAwareScore(
         song("Fairuz keychain"),
         "فيروز", "פיירוז") == -100,
         "604 keys score noise");
        ok(Net.keysAwareScore(
         song("Fairuz keychain"),
         "فيروز سلسلة مفاتيح", "fairuz keychain")
         != -100,
         "604 keys score explicit kept");
        ok(!Net.keysPlaylistBelongs(
         "ألبوم فيروز مفتاح", "", "فيروز", "פיירוז",
         false), "604 keys artist album ar");
        ok(!Net.keysPlaylistBelongs(
         "אלבום פיירוז מפתחות", "", "فيروز", "פיירוז",
         false), "604 keys artist album he");
        ok(!Net.keysPlaylistBelongs(
         "Fairuz keychain album", "", "فيروز",
         "פיירוז", false),
         "604 keys artist album latin");
        ok(!Net.keysPlaylistBelongs(
         "ألبوم فيروز صورة مفتاح", "", "فيروز",
         "פיירוז", false),
         "604 keys artist album photo");
        ok(!Net.keysPlaylistBelongs(
         "אלבום פיירוז מחזיק מפתחות", "", "فيروز",
         "פיירוז", false),
         "604 keys artist album holder");
        ok(Net.keysPlaylistBelongs(
         "ألبوم فيروز مفتاح", "", "فيروز", "פיירוז",
         true),
         "604 keys artist album explicit kept");
        ok(Net.keysPlaylistBelongs(
         "אלבום פיירוז מפתחות", "", "فيروز", "פיירוז",
         true),
         "604 keys artist album he explicit kept");
        ok(Net.keysPlaylistBelongs(
         "ألبوم فيروز نسم علينا الهوى", "", "فيروز",
         "פיירוז", false),
         "604 keys artist album real kept");
        ok(Net.keysPlaylistBelongs(
         "ألبوم فيروز نسم تصميم المفتاح", "",
         "فيروز", "פיירוז", false),
         "604 keys artist album credit kept");
        ok(Net.keysPlaylistBelongs(
         "אלבום פיירוז נסם עיצוב מפתחות", "",
         "فيروز", "פיירוז", false),
         "604 keys artist album he credit kept");
        ok(!Net.keysPlaylistNoise(
         "ألبوم فيروز نسم تصميم المفتاح", "فيروز"),
         "604 keys album credit not noise");
        ok(Net.keysPlaylistNoise(
         "ألبوم فيروز مفتاح", "פיירוז חולייה"),
         "604 keys album chain not rescue");
        ok(!Net.keysPlaylistNoise(
         "ألبوم فيروز مفتاح", "פיירוז מפתח"),
         "604 keys album explicit kept");
        ok(Net.keysPlaylistNoise(
         "ألبوم فيروز سلسلة", "פיירוז מחזיק מפתחות"),
         "604 chain album keys not rescue");
        ok(Net.keysPlaylistNoise(
         "ألبوم فيروز خاتم", "fairuz key ring"),
         "604 ring album key ring not rescue");

        // בקשה מפורשת בכל כתב נשמרת בין־כתבית
        // ובין יחיד לרבים, כולל سلسلة مفاتيح/
        // מחזיק מפתחות ו־key ring
        String[][] explicit = {
         {"فيروز مفتاح", "fairuz key"},
         {"Fairuz keys", "פיירוז מפתחות"},
         {"פיירוז מפתח", "فيروز مفتاح"},
         {"فيروز مفاتيح", "פיירוז במפתחות"},
         {"فيروز صورة مفتاح", "fairuz key"},
         {"Fairuz key photo",
          "פיירוז תמונות מפתחות"},
         {"פיירוז במפתחות", "fairuz keys"},
         {"مفتاح فيروز", "fairuz key"},
         {"פיירוז המפתחות", "fairuz key"},
         {"Fairuz key", "פיירוז מפתחות"},
         {"فيروز مفتاح", "fairuz keys"},
         {"פיירוז מפתחות", "فيروز مفتاح"},
         {"فيروز سلسلة مفاتيح", "fairuz keychain"},
         {"Fairuz keychain", "פיירוז מחזיק מפתחות"},
         {"פיירוז מחזיק מפתחות", "فيروز سلسلة مفاتيح"},
         {"فيروز حلقة مفاتيح", "fairuz key ring"},
         {"Fairuz key ring", "פיירוז מחזיק מפתחות"},
         {"פיירוז מחזיקי מפתחות", "fairuz keychains"},
         {"فيروز سلاسل مفاتيح", "fairuz keychain"},
         {"Fairuz keychains", "فيروز مفتاح"}};
        for (String[] e : explicit) {
            ok(!Net.keysNoiseHit(e[0], e[1]),
             "604 keys explicit noise " + e[0]
             + " <- " + e[1]);
            eq(gateExplicit(e[0], e[1]),
             Arrays.asList(e[0]),
             "604 keys explicit gate " + e[0]
             + " <- " + e[1]);
        }
        eq(Net.keysCleanSuggestions(Arrays.asList(
         "فيروز صورة مفتاح", "فيروز نسم علينا الهوى"),
         "fairuz key"),
         Arrays.asList("فيروز صورة مفتاح",
          "فيروز نسم علينا الهوى"),
         "604 keys explicit suggestions kept");
        // הצעות כשהקורא שלח רק שאילתה מומרת ישנה
        // (key→كيي, keys→كييس, keychain→كييتشاين,
        // key ring→كيي رينج, מפתח→مفتح,
        // מפתחות→مفتحوت, במפתחות→بمفتحوت,
        // מחזיק מפתחות→محزيق مفتحوت); צירוף־שיר
        // מומר אינו מציל מפתח
        String[][] converted = {
         {"فيروز مفتاح", "فيروز كيي"},
         {"Fairuz keys", "فيروز كييس"},
         {"فيروز مفاتيح", "فيروز مفتحوت"},
         {"פיירוז מפתחות", "فيروز بمفتحوت"},
         {"Fairuz key", "فيروز مفتح"},
         {"فيروز صورة مفتاح", "فيروز كيي"},
         {"Fairuz keychain", "فيروز كييتشاين"},
         {"Fairuz keychains", "فيروز كييتشاينس"},
         {"Fairuz key ring", "فيروز كيي رينج"},
         {"פיירוז מפתח", "فيروز همفتحوت"},
         {"فيروز سلسلة مفاتيح",
          "فيروز محزيق مفتحوت"}};
        for (String[] e : converted) {
            eq(Net.keysCleanSuggestions(
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"),
             "604 keys converted sugg " + e[0]
             + " <- " + e[1]);
        }
        String[][] convertedSong = {
         {"فيروز مفتاح", "فيروز كيي مي هيارت"},
         {"Fairuz key", "فيروز مفتح هلب"},
         {"פיירוז מפתחות", "فيروز مفتاح القلب"},
         {"Fairuz keychain", "فيروز مفتاح قلبي"}};
        for (String[] e : convertedSong) {
            eq(Net.keysCleanSuggestions(
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList("فيروز نسم علينا الهوى"),
             "604 keys converted song sugg "
             + e[0] + " <- " + e[1]);
        }
        ok(!Net.keysPlaylistNoise(
         "ألبوم فيروز صورة مفتاح",
         "fairuz key"),
         "604 keys explicit album kept");
        // בקשה מפורשת לשתי משפחות שומרת את
        // שתיהן, כולל חולייה/טבעת/תכשיטים/פנס/
        // מנורה/נרות/פמוטים/מגנטים/איפור/מטרייה
        // וכל חלקי־הלבוש, וגם לבושם/אופנה
        String[] otherFamily = {"chain", "ring",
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
            String q = "fairuz keychain " + f;
            eq(gate("Fairuz keychain " + f,
             Net.familyQueryToArabic(q,
              Logic.queryToArabic(q)), q),
             Arrays.asList("Fairuz keychain " + f),
             "604 keys+" + f
             + " explicit both kept");
        }
        eq(gateExplicit("פיירוז מחזיק מפתחות חולייה",
         "פיירוז מחזיק מפתחות חולייה"),
         Arrays.asList("פיירוז מחזיק מפתחות חולייה"),
         "604 keys+chain he explicit both kept");
        eq(gateExplicit("פיירוז מפתח טבעת",
         "פיירוז מפתח טבעת"),
         Arrays.asList("פיירוז מפתח טבעת"),
         "604 keys+ring he explicit both kept");
        eq(gateExplicit("פיירוז מפתחות פנס",
         "פיירוז מפתחות פנס"),
         Arrays.asList("פיירוז מפתחות פנס"),
         "604 keys+flashlight he explicit both kept");
        eq(gateExplicit("فيروز سلسلة مفاتيح سلسلة",
         "فيروز سلسلة مفاتيح سلسلة"),
         Arrays.asList("فيروز سلسلة مفاتيح سلسلة"),
         "604 keys+chain ar explicit both kept");
        eq(gateExplicit("Fairuz keychain perfume",
         "fairuz keychain perfume"),
         Arrays.asList("Fairuz keychain perfume"),
         "604 keys+perfume explicit both kept");
        eq(gateExplicit("Fairuz keychain fashion",
         "fairuz keychain fashion"),
         Arrays.asList("Fairuz keychain fashion"),
         "604 keys+fashion explicit both kept");

        // לא מצילה רעש אחר ולהפך, כולל חולייה
        // (سلسلة مفاتيح אינה חולייה ולהפך), טבעת
        // (key ring אינו טבעת ולהפך), פנס/מנורה/
        // נרות/פמוטים/מגנטים/איפור/בושם/אופנה/
        // תכשיטים/משקפי־שמש וכל המשפחות,
        // אחים ומילות־שיר
        String[][] other = {
         {"فيروز سلسلة", "fairuz keychain"},
         {"Fairuz keychain", "fairuz chain"},
         {"פיירוז חולייה", "פיירוז מחזיק מפתחות"},
         {"פיירוז מחזיק מפתחות", "פיירוז חולייה"},
         {"فيروز سلسلة مفاتيح", "fairuz chain"},
         {"فيروز سلسلة", "فيروز سلسلة مفاتيح"},
         {"Fairuz chain", "fairuz key chain"},
         {"Fairuz key chain", "fairuz chain"},
         {"فيروز خاتم", "fairuz key ring"},
         {"Fairuz key ring", "fairuz ring"},
         {"פיירוז טבעת", "פיירוז מפתח"},
         {"פיירוז מפתח", "פיירוז טבעת"},
         {"Fairuz ring", "fairuz key"},
         {"Fairuz key", "fairuz ring"},
         {"فيروز كشاف", "fairuz keychain"},
         {"Fairuz keychain", "fairuz flashlight"},
         {"פיירוז פנסים", "פיירוז מפתחות"},
         {"פיירוז מפתחות", "פיירוז פנסים"},
         {"فيروز مصباح", "fairuz key"},
         {"Fairuz key", "fairuz lamp"},
         {"فيروز شمعة", "fairuz keychain"},
         {"Fairuz keychain", "fairuz candle"},
         {"פיירוז נרות", "פיירוז מפתחות"},
         {"פיירוז מפתחות", "פיירוז נרות"},
         {"فيروز شمعدان", "fairuz key"},
         {"Fairuz key", "fairuz candlestick"},
         {"فيروز مغناطيس", "fairuz keychain"},
         {"Fairuz keychain", "fairuz magnet"},
         {"פיירוז מגנטים", "פיירוז מפתחות"},
         {"فيروز مكياج", "fairuz key"},
         {"Fairuz key", "fairuz makeup"},
         {"فيروز عطر", "fairuz keychain"},
         {"Fairuz keychain", "fairuz perfume"},
         {"فيروز أزياء", "fairuz keys"},
         {"Fairuz keys", "fairuz fashion"},
         {"פיירוז בושם", "פיירוז מפתחות"},
         {"פיירוז מפתחות", "פיירוז אופנה"},
         {"פיירוז איפור", "פיירוז מפתח"},
         {"فيروز نظارات شمسية", "fairuz key"},
         {"Fairuz key", "fairuz sunglasses"},
         {"פיירוז משקפי שמש", "פיירוז מפתחות"},
         {"فيروز ملصقات", "fairuz keychain"},
         {"Fairuz keychain", "fairuz sticker"},
         {"Fairuz wallpaper", "fairuz keys"},
         {"Fairuz keys", "fairuz wallpaper"},
         {"فيروز صور", "fairuz key"},
         {"Fairuz key", "fairuz photos"},
         {"فيروز صورة مفتاح", "فيروز صور"},
         {"Fairuz design", "fairuz key design"},
         {"فيروز تصميم", "فيروز تصميم المفتاح"},
         {"פיירוז עיצוב", "פיירוז עיצוב מפתחות"},
         {"فيروز مفتاح مقابلة", "fairuz key"},
         {"Fairuz key", "fairuz interview"},
         {"فيروز مفتاح ملصقات", "fairuz key"},
         {"فيروز مظلة", "fairuz keychain"},
         {"Fairuz keychain", "fairuz umbrella"},
         {"فيروز مجوهرات", "fairuz keys"},
         {"Fairuz keys", "fairuz jewelry"},
         {"فيروز أقراط", "fairuz key"},
         {"Fairuz key", "fairuz earrings"},
         {"فيروز أحذية", "fairuz keychain"},
         {"Fairuz keychain", "fairuz shoes"},
         {"فيروز حقائب", "fairuz keys"},
         {"Fairuz keys", "fairuz handbag"},
         {"فيروز ساعات", "fairuz key"},
         {"Fairuz key", "fairuz watch"},
         {"فيروز قبعات", "fairuz keys"},
         {"Fairuz keys", "fairuz hat"},
         {"فيروز قميص", "fairuz keychain"},
         {"Fairuz keychain", "fairuz shirt"},
         {"فيروز فستان", "fairuz keys"},
         {"Fairuz keys", "fairuz dress"},
         {"فيروز بناطيل", "fairuz key"},
         {"Fairuz key", "fairuz pants"},
         {"فيروز معاطف", "fairuz keys"},
         {"Fairuz keys", "fairuz coat"},
         {"فيروز أوشحة", "fairuz keychain"},
         {"Fairuz keychain", "fairuz scarf"},
         {"فيروز قفازات", "fairuz keys"},
         {"Fairuz keys", "fairuz gloves"},
         {"فيروز جوارب", "fairuz key"},
         {"Fairuz key", "fairuz socks"},
         {"فيروز أحزمة", "fairuz keys"},
         {"Fairuz keys", "fairuz belts"},
         {"فيروز ربطات عنق", "fairuz keychain"},
         {"Fairuz keychain", "fairuz ties"},
         {"فيروز محافظ", "fairuz keys"},
         {"Fairuz keys", "fairuz wallets"},
         {"פיירוז נעליים", "פיירוז מפתחות"},
         {"פיירוז מפתחות", "פיירוז תיקים"},
         {"פיירוז מפתחות", "פיירוז שעונים"},
         {"פיירוז מפתח", "פיירוז כובעים"},
         {"פיירוז חולצות", "פיירוז מפתח"},
         {"פיירוז מפתח", "פיירוז שמלות"},
         {"פיירוז מכנסיים", "פיירוז מפתחות"},
         {"פיירוז מפתחות", "פיירוז מעילים"},
         {"פיירוז צעיפים", "פיירוז מפתח"},
         {"פיירוז מפתח", "פיירוז כפפות"},
         {"פיירוז גרביים", "פיירוז מפתחות"},
         {"פיירוז מפתחות", "פיירוז חגורות"},
         {"פיירוז עניבות", "פיירוז מפתח"},
         {"פיירוז מפתח", "פיירוז ארנקים"},
         {"פיירוז מטרייה", "פיירוז מפתחות"},
         {"פיירוז מפתחות", "פיירוז תכשיטים"},
         {"פיירוז פמוטים", "פיירוז מפתח"},
         {"פיירוז מנורה", "פיירוז מפתחות"}};
        for (String[] e : other) {
            eq(gateExplicit(e[0], e[1]),
             Collections.emptyList(),
             "604 keys other gate " + e[0]
             + " <- " + e[1]);
            eq(Net.keysCleanSuggestions(
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList("فيروز نسم علينا الهوى"),
             "604 keys other sugg " + e[0]
             + " <- " + e[1]);
        }

        // כוונות בלי ערבית מזויפת, לכל צורה בנפרד
        String[][] intent = {
         {"fairuz key", "مفتاح", "كيي"},
         {"fairuz keys", "مفاتيح", "كييس"},
         {"fairuz keychain", "سلسلة مفاتيح",
          "كييتشاين"},
         {"fairuz keychains", "سلاسل مفاتيح",
          "كييتشاينس"},
         {"fairuz key ring", "حلقة مفاتيح", "رينج"},
         {"fairuz key rings", "حلقات مفاتيح",
          "رينج"},
         {"פיירוז מפתח", "مفتاح", "مفتح"},
         {"פיירוז מפתחות", "مفاتيح", "مفتحوت"},
         {"פיירוז במפתחות", "مفاتيح", "مفتحوت"},
         {"פיירוז המפתחות", "مفاتيح", "مفتحوت"},
         {"פיירוז למפתח", "مفتاح", "مفتح"},
         {"פיירוז מחזיק מפתחות", "سلسلة مفاتيح",
          "محزيق"},
         {"פיירוז מחזיקי מפתחות", "سلاسل مفاتيح",
          "محزيقي"},
         {"fairuz key photo", "صورة مفتاح", "كيي"},
         {"fairuz keys photo", "صورة مفاتيح",
          "كييس"},
         {"fairuz keychain photo",
          "صورة سلسلة مفاتيح", "كييتشاين"},
         {"פיירוז תמונת מפתח", "صورة مفتاح",
          "مفتح"},
         {"פיירוז תמונת מפתחות", "صورة مفاتيح",
          "مفتحوت"},
         {"fairuz key design", "تصميم المفتاح",
          "كيي"},
         {"fairuz keys design", "تصميم المفاتيح",
          "كييس"},
         {"fairuz keychain design",
          "تصميم سلسلة المفاتيح", "كييتشاين"},
         {"פיירוז עיצוב מפתח", "تصميم المفتاح",
          "مفتح"},
         {"פיירוז עיצוב מפתחות", "تصميم المفاتيح",
          "مفتحوت"}};
        for (String[] e : intent) {
            String got = Net.keysQueryToArabic(
             e[0], Logic.queryToArabic(e[0]));
            ok(got.contains(e[1]),
             "604 keys intent " + e[0]
             + " -> " + got);
            ok(!got.contains(e[2]),
             "604 keys intent no fake " + e[0]
             + " -> " + got);
            String fam = Net.familyQueryToArabic(
             e[0], Logic.queryToArabic(e[0]));
            ok(fam.contains(e[1]) && !fam.contains(e[2]),
             "604 keys family intent " + e[0]
             + " -> " + fam);
        }
        ok(Net.keysQueryToArabic("فيروز مفتاح",
         Logic.queryToArabic("فيروز مفتاح"))
         .contains("مفتاح"),
         "604 keys intent arabic kept");
        ok(Net.keysQueryToArabic(
         "فيروز مفاتيح",
         Logic.queryToArabic("فيروز مفاتيح"))
         .contains("مفاتيح"),
         "604 keys intent arabic plural kept");
        String holderAr = Net.familyQueryToArabic(
         "فيروز سلسلة مفاتيح",
         Logic.queryToArabic("فيروز سلسلة مفاتيح"));
        ok(holderAr.contains("سلسلة مفاتيح"),
         "604 keys intent holder kept " + holderAr);
        String chainAr = Net.familyQueryToArabic(
         "fairuz chain",
         Logic.queryToArabic("fairuz chain"));
        ok(chainAr.contains("سلسلة")
         && !chainAr.contains("مفاتيح"),
         "604 chain intent not keys " + chainAr);
        String ringAr = Net.familyQueryToArabic(
         "fairuz ring",
         Logic.queryToArabic("fairuz ring"));
        ok(ringAr.contains("خاتم")
         && !ringAr.contains("مفتاح"),
         "604 ring intent not keys " + ringAr);
        // שתי משפחות בכוונה אחת, כולל חולייה/טבעת,
        // בלי למחוק صورة של משפחה אחרת
        String twoFam = Net.familyQueryToArabic(
         "fairuz keychain chain",
         Logic.queryToArabic("fairuz keychain chain"));
        ok(twoFam.contains("سلسلة مفاتيح")
         && twoFam.contains("سلسلة"),
         "604 keys intent two families " + twoFam);
        String twoRing = Net.familyQueryToArabic(
         "fairuz keychain ring",
         Logic.queryToArabic("fairuz keychain ring"));
        ok(twoRing.contains("سلسلة مفاتيح")
         && twoRing.contains("خاتم"),
         "604 keys intent ring " + twoRing);
        String twoFamHe = Net.familyQueryToArabic(
         "פיירוז מפתח מנורה",
         Logic.queryToArabic("פיירוז מפתח מנורה"));
        ok(twoFamHe.contains("مفتاح")
         && twoFamHe.contains("مصباح"),
         "604 keys intent two families he "
         + twoFamHe);
        String twoFlash = Net.familyQueryToArabic(
         "fairuz key flashlight",
         Logic.queryToArabic(
          "fairuz key flashlight"));
        ok(twoFlash.contains("مفتاح")
         && twoFlash.contains("كشاف"),
         "604 keys intent flashlight " + twoFlash);
        String photoOther = Net.familyQueryToArabic(
         "fairuz chain photo keychain",
         Logic.queryToArabic(
          "fairuz chain photo keychain"));
        ok(photoOther.contains("صورة سلسلة")
         && photoOther.contains("سلسلة مفاتيح"),
         "604 keys intent chain photo kept "
         + photoOther);
        String photoOther2 = Net.familyQueryToArabic(
         "fairuz key photo chain",
         Logic.queryToArabic(
          "fairuz key photo chain"));
        ok(photoOther2.contains("صورة مفتاح")
         && photoOther2.contains("سلسلة"),
         "604 keys intent key photo kept "
         + photoOther2);
        // צירוף־שיר אינו כוונת מפתח מסחרי,
        // ומקאם אינו מפתח בכוונה
        String songAr = Net.familyQueryToArabic(
         "fairuz key to my heart",
         Logic.queryToArabic("fairuz key to my heart"));
        ok(songAr.contains("مفتاح قلبي"),
         "604 keys intent song kept " + songAr);
        String songHe = Net.familyQueryToArabic(
         "פיירוז מפתח הלב",
         Logic.queryToArabic("פיירוז מפתח הלב"));
        ok(songHe.contains("مفتاح القلب"),
         "604 keys intent song he kept " + songHe);
        String musicHe = Net.familyQueryToArabic(
         "פיירוז מפתח מוזיקלי",
         Logic.queryToArabic("פיירוז מפתח מוזיקלי"));
        ok(musicHe.contains("مفتاح موسيقي"),
         "604 keys intent musical he kept "
         + musicHe);
        String maqamAr = Net.familyQueryToArabic(
         "فيروز مقام حجاز",
         Logic.queryToArabic("فيروز مقام حجاز"));
        ok(maqamAr.contains("مقام")
         && !maqamAr.contains("مفتاح"),
         "604 maqam intent kept " + maqamAr);

        // עוברים: שיר אמיתי, פריד חכאית גרמי,
        // אקפלה, שמע־בלבד, radio edit, קרדיט־עיצוב,
        // מילה־בשיר
        String[] keep = {"فيروز نسم علينا الهوى",
         "فيروز نسم علينا الهوى بدون موسيقى",
         "فيروز صوت فقط", "Fairuz radio edit",
         "Fairuz a cappella", "פיירוז אקפלה",
         "فيروز نسم علينا الهوى تصميم المفتاح",
         "Fairuz key design",
         "Fairuz keys design",
         "Fairuz keychain design",
         "פיירוז עיצוב מפתחות", "פיירוז עיצוב מפתח",
         "فيروز مفتاح القلب", "فيروز مفتاح قلبي",
         "فيروز مفاتيح القلب",
         "Fairuz key to my heart",
         "פיירוז מפתח הלב", "פיירוז מפתח ללב",
         "فيروز مفتاح موسيقي", "فيروز مفتاح صول",
         "Fairuz musical key",
         "פיירוז מפתח מוזיקלי", "פיירוז מפתח סול",
         "فيروز مقام حجاز", "פיירוז מקאם",
         "فيروز مفتاحي", "فيروز كالمفتاح",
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
            ok(!Net.keysNoiseHit(k, "פיירוז"),
             "604 keys keep noise " + k);
            eq(gate(k, "فيروز", "פיירוז"),
             Arrays.asList(k),
             "604 keys keep gate " + k);
        }
        // keyboard/chroma key אינם מפתח מסחרי
        // (רעש אחר ב־Logic עדיין יכול לדחות אותם
        // בשער, אבל לא כמשפחת מפתחות)
        ok(!Net.keysNoiseHit("Fairuz keyboard",
         "פיירוז"), "604 keyboard not keys");
        ok(!Net.keysNoiseHit("Fairuz chroma key",
         "פיירוז"), "604 chroma key not keys");
        ok(!Net.keysExplicitQuery("fairuz chroma key"),
         "604 chroma key not explicit");
        ok(!Net.keysExplicitQuery("fairuz keyboard"),
         "604 keyboard not explicit");
        eq(gate("فريد الأطرش حكاية غرامي",
         "فريد الأطرش", "פריד אל־אטרש"),
         Arrays.asList("فريد الأطرش حكاية غرامي"),
         "604 keys farid gate kept");
        eq(Net.keysCleanSuggestions(Arrays.asList(
         "Fairuz key design",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("Fairuz key design",
          "فيروز نسم علينا الهوى"),
         "604 keys credit suggestion kept");
        eq(Net.keysCleanSuggestions(Arrays.asList(
         "Fairuz key to my heart",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("Fairuz key to my heart",
          "فيروز نسم علينا الهوى"),
         "604 keys song suggestion kept");
        eq(Net.keysCleanSuggestions(Arrays.asList(
         "فيروز مفتاح القلب",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("فيروز مفتاح القلب",
          "فيروز نسم علينا الهوى"),
         "604 keys song ar suggestion kept");

        // מילה־בשיר בשאילתה לא מצילה מפתח מסחרי,
        // אבל שיר צירוף־השיר עצמו עובר בשאילתה
        // שלו, וצורה חשופה כן בקשה
        eq(gateExplicit("فيروز مفتاح",
         "فيروز مفتاح القلب"),
         Collections.emptyList(),
         "604 keys song query no rescue ar");
        eq(gateExplicit("Fairuz key",
         "fairuz key to my heart"),
         Collections.emptyList(),
         "604 keys song query no rescue latin");
        eq(gateExplicit("Fairuz keychain",
         "fairuz musical key"),
         Collections.emptyList(),
         "604 musical query no rescue latin");
        eq(gateExplicit("פיירוז מפתחות",
         "פיירוז מפתח הלב"),
         Collections.emptyList(),
         "604 keys song query no rescue he");
        eq(gateExplicit("فيروز مفتاح القلب",
         "فيروز مفتاح القلب"),
         Arrays.asList("فيروز مفتاح القلب"),
         "604 keys song query own song ar");
        eq(gateExplicit("Fairuz key to my heart",
         "fairuz key to my heart"),
         Arrays.asList("Fairuz key to my heart"),
         "604 keys song query own song latin");
        eq(gateExplicit("פיירוז מפתח הלב",
         "פיירוז מפתח הלב"),
         Arrays.asList("פיירוז מפתח הלב"),
         "604 keys song query own song he");
        eq(gateExplicit("פיירוז מפתח מוזיקלי",
         "פיירוז מפתח מוזיקלי"),
         Arrays.asList("פיירוז מפתח מוזיקלי"),
         "604 musical query own song he");
        ok(!Net.keysExplicitQuery(
         "فيروز مفتاح القلب"),
         "604 keys song not explicit ar");
        ok(!Net.keysExplicitQuery(
         "fairuz key to my heart"),
         "604 keys song not explicit latin");
        ok(!Net.keysExplicitQuery(
         "fairuz musical key"),
         "604 musical not explicit latin");
        ok(!Net.keysExplicitQuery(
         "פיירוז מפתח הלב"),
         "604 keys song not explicit he");
        ok(!Net.keysExplicitQuery("פיירוז מפתח מוזיקלי"),
         "604 musical not explicit he");
        ok(!Net.keysExplicitQuery("فيروز مفتاحي"),
         "604 keys possessive not explicit");
        ok(Net.keysExplicitQuery("فيروز مفتاح"),
         "604 keys bare ar explicit");
        ok(Net.keysExplicitQuery("فيروز مفاتيح"),
         "604 keys bare ar plural explicit");
        ok(Net.keysExplicitQuery(
         "فيروز سلسلة مفاتيح"),
         "604 keys holder ar explicit");
        ok(Net.keysExplicitQuery("פיירוז מפתחות"),
         "604 keys bare he explicit");
        ok(Net.keysExplicitQuery("פיירוז במפתחות"),
         "604 keys prefixed he explicit");
        ok(Net.keysExplicitQuery("פיירוז מחזיק מפתחות"),
         "604 keys holder he explicit");
        ok(Net.keysExplicitQuery("fairuz key"),
         "604 keys bare latin explicit");
        ok(Net.keysExplicitQuery("fairuz keys"),
         "604 keys bare latin plural explicit");
        ok(Net.keysExplicitQuery("fairuz keychain"),
         "604 keychain bare latin explicit");
        ok(Net.keysExplicitQuery("fairuz key ring"),
         "604 key ring bare latin explicit");
        ok(!Net.chainJewelryExplicitQuery(
         "فيروز سلسلة مفاتيح"),
         "604 holder not chain explicit");
        ok(!Net.keysExplicitQuery("فيروز سلسلة"),
         "604 chain not keys explicit");
        ok(Net.chainJewelryExplicitQuery("فيروز سلسلة"),
         "604 chain bare ar explicit");
        ok(!Net.jewelryExplicitQuery(
         "fairuz key ring"),
         "604 key ring not ring explicit");
        ok(!Net.keysExplicitQuery("fairuz ring"),
         "604 ring not keys explicit");

        // מפתחות אינם גרסה קצרה, גם מפתח קצר כמוצר
        String[] notShort = {"Fairuz key",
         "Fairuz keys", "Fairuz keychain",
         "Fairuz short key",
         "Fairuz short keys",
         "Fairuz short keychain",
         "Fairuz short key ring",
         "فيروز مفتاح", "فيروز مفتاح قصير",
         "فيروز مفاتيح قصيرة",
         "فيروز سلسلة مفاتيح قصيرة",
         "فيروز حلقة مفاتيح قصيرة",
         "פיירוז מפתח", "פיירוז מפתח קצר",
         "פיירוז מפתחות קצרים",
         "פיירוז מחזיק מפתחות קצר"};
        for (String t : notShort) {
            ok(!Logic.hasShortVersionMarker(song(t)),
             "604 keys not short marker " + t);
        }
        ok(!Logic.wantsShortVersionQuery(
         "fairuz keychain"),
         "604 keys not short query");
        ok(!Logic.wantsShortVersionQuery("פיירוז מפתחות"),
         "604 keys not short query he");
        ok(!Logic.wantsShortVersionQuery(
         "فيروز سلسلة مفاتيح"),
         "604 holder not short query ar");
        return count;
    }
}
