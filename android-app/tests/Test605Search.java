package com.shirarabic.app;
import java.util.*;
// Search tests 60.5 (search only, no version bump):
// locks (قفل/القفل/أقفال/قفل باب/قفل معلق/
// صورة قفل, lock/locks/padlock/padlocks/
// door lock/lock photo, מנעול/מנעולים/
// מנעול דלת/מנעול תלייה/תמונת מנעול) on the
// singer's name, closed uniformly in Net (gate/
// suggestions/albums/artist page) in every
// script, as a family separate from all 24
// previous families up to keys: a lock request
// does not rescue key/keychain/flashlight/lamp/
// candles/magnets/makeup/umbrella/perfume etc.
// or vice versa, and a request for two families
// keeps both. In particular قفل ومفتاح/lock
// and key/מנעול ומפתח is a locks compound and
// not a key request, and vice versa مفتاح
// وقفل/key and lock/מפתח ומנעול is a keys
// compound and not a lock request; lock key
// in two separate words is two families. Song
// words stay: قفل القلب, lock my heart/heart
// lock, מנעול הלב, مقفول/مقفل, locked; bare
// قفل/lock/מנעול are commercial forms.
public final class Test605Search {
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
        for (Song s : Net.locksArabicOnly(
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
        // מנעולים על שם הזמר נדחים בכל כתב, כולל
        // תחיליות מחוברות, סמיכות قفل فيروز/
        // מנעולים פיירוז וצורת صورة قفل/תמונת
        // מנעול; قفل باب/door lock/מנעול דלת
        // ו־padlock/מנעול תלייה הם תת־צורות,
        // ו־قفل ومفتاح צירוף־מנעולים לא מפתח
        String[] noise = {"فيروز قفل",
         "فيروز القفل", "قفل فيروز",
         "فيروز أقفال", "فيروز الأقفال",
         "أقفال فيروز", "فيروز اقفال",
         "فيروز قفل باب", "فيروز قفل الباب",
         "قفل باب فيروز", "فيروز أقفال أبواب",
         "فيروز أقفال الباب",
         "فيروز قفل معلق", "فيروز القفل المعلق",
         "فيروز أقفال معلقة",
         "فيروز صورة قفل", "فيروز صور قفل",
         "فيروز صورة القفل",
         "فيروز صورة أقفال",
         "فيروز صورة قفل باب",
         "فيروز صورة قفل معلق",
         "فيروز صورة قفل ومفتاح",
         "فيروز قفل ومفتاح",
         "فيروز أقفال ومفاتيح",
         "فيروز بالقفل", "فيروز والأقفال",
         "فيروز للقفل", "فيروز بقفل",
         "فيروز بقفل باب",
         "فيروز وبقفل معلق",
         "فيروز قفل ذهبي", "فيروز أقفال فضية",
         "Fairuz lock", "Fairuz locks",
         "Fairuz padlock", "Fairuz padlocks",
         "Fairuz door lock", "Fairuz door locks",
         "Fairuz lock photo", "Fairuz locks photo",
         "Fairuz padlock photo",
         "Fairuz door lock photo",
         "Fairuz lock and key",
         "Fairuz locks and keys",
         "Fairuz silver locks",
         "פיירוז מנעול", "פיירוז מנעולים",
         "פיירוז במנעולים", "פיירוז המנעולים",
         "פיירוז למנעול", "פיירוז והמנעולים",
         "פיירוז ובהמנעולים",
         "פיירוז מנעול דלת", "פיירוז מנעולי דלת",
         "פיירוז מנעול תלייה",
         "פיירוז מנעולי תלייה",
         "פיירוז במנעול דלת",
         "פיירוז מנעול ומפתח",
         "פיירוז מנעולים ומפתחות",
         "פיירוז תמונת מנעול",
         "פיירוז תמונות מנעולים",
         "פיירוז תמונת המנעולים",
         "פיירוז תמונת מנעול דלת",
         "פיירוז תמונת מנעול תלייה"};
        for (String t : noise) {
            ok(Net.locksNoiseHit(t, "פיירוז"),
             "605 locks noise " + t);
            ok(Net.locksPlaylistNoise(t, "פיירוז"),
             "605 locks album " + t);
            eq(gate(t, "فيروز", "פיירוז"),
             Collections.emptyList(),
             "605 locks gate " + t);
        }
        eq(Net.locksCleanSuggestions(Arrays.asList(
         "فيروز قفل", "Fairuz locks",
         "פיירוז מנעולים", "Fairuz padlock",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("فيروز نسم علينا الهوى"),
         "605 locks suggestions");
        ok(Net.locksAwareScore(
         song("Fairuz padlock"),
         "فيروز", "פיירוז") == -100,
         "605 locks score noise");
        ok(Net.locksAwareScore(
         song("Fairuz padlock"),
         "فيروز قفل معلق", "fairuz padlock")
         != -100,
         "605 locks score explicit kept");
        ok(!Net.locksPlaylistBelongs(
         "ألبوم فيروز قفل", "", "فيروز", "פיירוז",
         false), "605 locks artist album ar");
        ok(!Net.locksPlaylistBelongs(
         "אלבום פיירוז מנעולים", "", "فيروز", "פיירוז",
         false), "605 locks artist album he");
        ok(!Net.locksPlaylistBelongs(
         "Fairuz padlock album", "", "فيروز",
         "פיירוז", false),
         "605 locks artist album latin");
        ok(!Net.locksPlaylistBelongs(
         "ألبوم فيروز صورة قفل", "", "فيروز",
         "פיירוז", false),
         "605 locks artist album photo");
        ok(!Net.locksPlaylistBelongs(
         "אלבום פיירוז מנעול דלת", "", "فيروز",
         "פיירוז", false),
         "605 locks artist album door");
        ok(Net.locksPlaylistBelongs(
         "ألبום فيروز قفل", "", "فيروز", "פיירוז",
         true),
         "605 locks artist album explicit kept");
        ok(Net.locksPlaylistBelongs(
         "אלבום פיירוז מנעולים", "", "فيروز", "פיירוז",
         true),
         "605 locks artist album he explicit kept");
        ok(Net.locksPlaylistBelongs(
         "ألبوم فيروز نسم علينا الهوى", "", "فيروز",
         "פיירוז", false),
         "605 locks artist album real kept");
        ok(Net.locksPlaylistBelongs(
         "ألبوم فيروز نسم تصميم القفل", "",
         "فيروز", "פיירוז", false),
         "605 locks artist album credit kept");
        ok(Net.locksPlaylistBelongs(
         "אלבום פיירוז נסם עיצוב מנעולים", "",
         "فيروز", "פיירוז", false),
         "605 locks artist album he credit kept");
        ok(!Net.locksPlaylistNoise(
         "ألبوم فيروز نسم تصميم القفل", "فيروز"),
         "605 locks album credit not noise");
        ok(Net.locksPlaylistNoise(
         "ألبوم فيروز قفل", "פיירוז מפתח"),
         "605 locks album key not rescue");
        ok(!Net.locksPlaylistNoise(
         "ألبوم فيروز قفل", "פיירוז מנעול"),
         "605 locks album explicit kept");
        ok(Net.locksPlaylistNoise(
         "ألبوم فيروز مفتاح", "פיירוז מנעול"),
         "605 key album locks not rescue");
        ok(Net.locksPlaylistNoise(
         "ألبوم فيروز قفل ومفتاح", "fairuz key"),
         "605 lock-key album key not rescue");
        ok(Net.locksPlaylistNoise(
         "ألبوم فيروز مفتاح وقفل", "fairuz lock"),
         "605 key-lock album lock not rescue");

        // בקשה מפורשת בכל כתב נשמרת בין־כתבית
        // ובין יחיד לרבים, כולל padlock/מנעול
        // תלייה, door lock/מנעול דלת וצירוף
        // מנעול־ומפתח
        String[][] explicit = {
         {"فيروز قفل", "fairuz lock"},
         {"Fairuz locks", "פיירוז מנעולים"},
         {"פיירוז מנעול", "فيروز قفل"},
         {"فيروز أقفال", "פיירוז במנעולים"},
         {"فيروز صورة قفل", "fairuz lock"},
         {"Fairuz lock photo",
          "פיירוז תמונות מנעולים"},
         {"פיירוז במנעולים", "fairuz locks"},
         {"قفل فيروز", "fairuz lock"},
         {"פיירוז המנעולים", "fairuz lock"},
         {"Fairuz lock", "פיירוז מנעולים"},
         {"فيروز قفل", "fairuz locks"},
         {"פיירוז מנעולים", "فيروز قفل"},
         {"فيروز قفل معلق", "fairuz padlock"},
         {"Fairuz padlock", "פיירוז מנעול תלייה"},
         {"פיירוז מנעול תלייה", "فيروز قفل معلق"},
         {"فيروز قفل باب", "fairuz door lock"},
         {"Fairuz door lock", "פיירוז מנעול דלת"},
         {"פיירוז מנעולי דלת", "fairuz door locks"},
         {"فيروز أقفال معلقة", "fairuz padlock"},
         {"Fairuz padlocks", "فيروز قفل"},
         {"فيروز قفل ومفتاح", "fairuz lock and key"},
         {"Fairuz lock and key",
          "פיירוז מנעול ומפתח"},
         {"פיירוז מנעול ומפתח", "فيروز قفل ومفتاح"}};
        for (String[] e : explicit) {
            ok(!Net.locksNoiseHit(e[0], e[1]),
             "605 locks explicit noise " + e[0]
             + " <- " + e[1]);
            eq(gateExplicit(e[0], e[1]),
             Arrays.asList(e[0]),
             "605 locks explicit gate " + e[0]
             + " <- " + e[1]);
        }
        eq(Net.locksCleanSuggestions(Arrays.asList(
         "فيروز صورة قفل", "فيروز نسم علينا الهوى"),
         "fairuz lock"),
         Arrays.asList("فيروز صورة قفل",
          "فيروز نسم علينا الهوى"),
         "605 locks explicit suggestions kept");
        // הצעות כשהקורא שלח רק שאילתה מומרת ישנה
        // (lock→لوكك, locks→لوككس, padlock→
        // بادلوكك, door lock→دور لوكك, מנעול→
        // منعول, מנעולים→منعوليم, במנעולים→
        // بمنعوليم, מנעול דלת→منعول دلت, מנעול
        // תלייה→منعول تلييه, lock and key→
        // لوكك مفتاح); צירוף־שיר מומר אינו מציל
        // מנעול
        String[][] converted = {
         {"فيروز قفل", "فيروز لوكك"},
         {"Fairuz locks", "فيروز لوككس"},
         {"فيروز أقفال", "فيروز منعوليم"},
         {"פיירוז מנעולים", "فيروز بمنعوليم"},
         {"Fairuz lock", "فيروز منعول"},
         {"فيروز صورة قفل", "فيروز لوكك"},
         {"Fairuz padlock", "فيروز بادلوكك"},
         {"Fairuz padlocks", "فيروز بادلوككس"},
         {"Fairuz door lock", "فيروز دور لوكك"},
         {"פיירוז מנעול", "فيروز همنعوليم"},
         {"فيروز قفل باب", "فيروز منعول دلت"},
         {"فيروز قفل معلق", "فيروز منعول تلييه"},
         {"Fairuz lock and key",
          "فيروز لوكك مفتاح"},
         {"فيروز قفل ومفتاح", "فيروز منعول مفتاح"}};
        for (String[] e : converted) {
            eq(Net.locksCleanSuggestions(
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"),
             "605 locks converted sugg " + e[0]
             + " <- " + e[1]);
        }
        String[][] convertedSong = {
         {"فيروز قفل", "فيروز لوكك مي هيارت"},
         {"Fairuz lock", "فيروز منعول هلب"},
         {"פיירוז מנעולים", "فيروز قفل القلب"},
         {"Fairuz padlock", "فيروز هيارت لوكك"},
         {"Fairuz lock", "فيروز لوككيد"}};
        for (String[] e : convertedSong) {
            eq(Net.locksCleanSuggestions(
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList("فيروز نسم علينا الهوى"),
             "605 locks converted song sugg "
             + e[0] + " <- " + e[1]);
        }
        ok(!Net.locksPlaylistNoise(
         "ألبوم فيروز صورة قفل",
         "fairuz lock"),
         "605 locks explicit album kept");
        // בקשה מפורשת לשתי משפחות שומרת את
        // שתיהן, כולל מפתח/מחזיק־מפתחות/חולייה/
        // טבעת/תכשיטים/פנס/מנורה/נרות/פמוטים/
        // מגנטים/איפור/מטרייה וכל חלקי־הלבוש,
        // וגם לבושם/אופנה
        String[] otherFamily = {"key", "keychain",
         "chain", "ring",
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
            String q = "fairuz lock " + f;
            eq(gate("Fairuz lock " + f,
             Net.familyQueryToArabic(q,
              Logic.queryToArabic(q)), q),
             Arrays.asList("Fairuz lock " + f),
             "605 locks+" + f
             + " explicit both kept");
        }
        eq(gateExplicit("פיירוז מנעול מפתח",
         "פיירוז מנעול מפתח"),
         Arrays.asList("פיירוז מנעול מפתח"),
         "605 locks+key he explicit both kept");
        eq(gateExplicit("פיירוז מנעול פנס",
         "פיירוז מנעול פנס"),
         Arrays.asList("פיירוז מנעול פנס"),
         "605 locks+flashlight he explicit both kept");
        eq(gateExplicit("פיירוז מנעול מנורה",
         "פיירוז מנעול מנורה"),
         Arrays.asList("פיירוז מנעול מנורה"),
         "605 locks+lamp he explicit both kept");
        eq(gateExplicit("فيروز قفل مفتاح",
         "فيروز قفل مفتاح"),
         Arrays.asList("فيروز قفل مفتاح"),
         "605 locks+key ar explicit both kept");
        eq(gateExplicit("فيروز قفل كشاف",
         "فيروز قفل كشاف"),
         Arrays.asList("فيروز قفل كشاف"),
         "605 locks+flashlight ar explicit both kept");
        eq(gateExplicit("Fairuz lock perfume",
         "fairuz lock perfume"),
         Arrays.asList("Fairuz lock perfume"),
         "605 locks+perfume explicit both kept");
        eq(gateExplicit("Fairuz lock fashion",
         "fairuz lock fashion"),
         Arrays.asList("Fairuz lock fashion"),
         "605 locks+fashion explicit both kept");

        // לא מצילה רעש אחר ולהפך, כולל מפתחות
        // בשני הכיוונים וצירופי מנעול־ומפתח/
        // מפתח־ומנעול, פנס/מנורה/נרות/פמוטים/
        // מגנטים/איפור/בושם/אופנה/תכשיטים/
        // משקפי־שמש וכל המשפחות, אחים
        // ומילות־שיר
        String[][] other = {
         {"فيروز مفتاح", "fairuz lock"},
         {"Fairuz lock", "fairuz key"},
         {"פיירוז מפתח", "פיירוז מנעול"},
         {"פיירוז מנעול", "פיירוז מפתח"},
         {"فيروز سلسلة مفاتيح", "fairuz lock"},
         {"Fairuz lock", "fairuz keychain"},
         {"فيروز قفل ومفتاح", "fairuz key"},
         {"Fairuz lock and key", "fairuz key"},
         {"פיירוז מנעול ומפתח", "פיירוז מפתח"},
         {"فيروز مفتاح", "فيروز قفل ومفتاح"},
         {"Fairuz key", "fairuz lock and key"},
         {"فيروز مفتاح وقفل", "fairuz lock"},
         {"Fairuz key and lock", "fairuz lock"},
         {"פיירוז מפתח ומנעול", "פיירוז מנעול"},
         {"فيروز قفل", "فيروز مفتاح وقفل"},
         {"Fairuz lock", "fairuz key and lock"},
         {"فيروز سلسلة", "fairuz lock"},
         {"Fairuz lock", "fairuz chain"},
         {"فيروز خاتم", "fairuz lock"},
         {"Fairuz lock", "fairuz ring"},
         {"فيروز كشاف", "fairuz lock"},
         {"Fairuz lock", "fairuz flashlight"},
         {"פיירוז פנסים", "פיירוז מנעולים"},
         {"פיירוז מנעולים", "פיירוז פנסים"},
         {"فيروز مصباح", "fairuz lock"},
         {"Fairuz lock", "fairuz lamp"},
         {"فيروز شمعة", "fairuz lock"},
         {"Fairuz lock", "fairuz candle"},
         {"פיירוז נרות", "פיירוז מנעולים"},
         {"פיירוז מנעולים", "פיירוז נרות"},
         {"فيروز شمعدان", "fairuz lock"},
         {"Fairuz lock", "fairuz candlestick"},
         {"فيروز مغناطيس", "fairuz lock"},
         {"Fairuz lock", "fairuz magnet"},
         {"פיירוז מגנטים", "פיירוז מנעולים"},
         {"فيروز مكياج", "fairuz lock"},
         {"Fairuz lock", "fairuz makeup"},
         {"فيروز عطر", "fairuz lock"},
         {"Fairuz lock", "fairuz perfume"},
         {"فيروز أزياء", "fairuz locks"},
         {"Fairuz locks", "fairuz fashion"},
         {"פיירוז בושם", "פיירוז מנעולים"},
         {"פיירוז מנעולים", "פיירוז אופנה"},
         {"פיירוז איפור", "פיירוז מנעול"},
         {"فيروز نظارات شمسية", "fairuz lock"},
         {"Fairuz lock", "fairuz sunglasses"},
         {"פיירוז משקפי שמש", "פיירוז מנעולים"},
         {"فيروز ملصقات", "fairuz lock"},
         {"Fairuz lock", "fairuz sticker"},
         {"Fairuz wallpaper", "fairuz locks"},
         {"Fairuz locks", "fairuz wallpaper"},
         {"فيروز صور", "fairuz lock"},
         {"Fairuz lock", "fairuz photos"},
         {"فيروز صورة قفل", "فيروز صور"},
         {"Fairuz design", "fairuz lock design"},
         {"فيروز تصميم", "فيروز تصميم القفل"},
         {"פיירוז עיצוב", "פיירוז עיצוב מנעולים"},
         {"فيروز قفل مقابلة", "fairuz lock"},
         {"Fairuz lock", "fairuz interview"},
         {"فيروز قفل ملصقات", "fairuz lock"},
         {"فيروز مظلة", "fairuz lock"},
         {"Fairuz lock", "fairuz umbrella"},
         {"فيروز مجوهرات", "fairuz locks"},
         {"Fairuz locks", "fairuz jewelry"},
         {"فيروز أقراط", "fairuz lock"},
         {"Fairuz lock", "fairuz earrings"},
         {"فيروز أحذية", "fairuz lock"},
         {"Fairuz lock", "fairuz shoes"},
         {"فيروز حقائب", "fairuz locks"},
         {"Fairuz locks", "fairuz handbag"},
         {"فيروز ساعات", "fairuz lock"},
         {"Fairuz lock", "fairuz watch"},
         {"فيروز قبعات", "fairuz locks"},
         {"Fairuz locks", "fairuz hat"},
         {"فيروز قميص", "fairuz lock"},
         {"Fairuz lock", "fairuz shirt"},
         {"فيروز فستان", "fairuz locks"},
         {"Fairuz locks", "fairuz dress"},
         {"فيروز بناطيل", "fairuz lock"},
         {"Fairuz lock", "fairuz pants"},
         {"فيروز معاطف", "fairuz locks"},
         {"Fairuz locks", "fairuz coat"},
         {"فيروز أوشحة", "fairuz lock"},
         {"Fairuz lock", "fairuz scarf"},
         {"فيروز قفازات", "fairuz locks"},
         {"Fairuz locks", "fairuz gloves"},
         {"فيروز جوارب", "fairuz lock"},
         {"Fairuz lock", "fairuz socks"},
         {"فيروز أحزمة", "fairuz locks"},
         {"Fairuz locks", "fairuz belts"},
         {"فيروز ربطات عنق", "fairuz lock"},
         {"Fairuz lock", "fairuz ties"},
         {"فيروز محافظ", "fairuz locks"},
         {"Fairuz locks", "fairuz wallets"},
         {"פיירוז נעליים", "פיירוז מנעולים"},
         {"פיירוז מנעולים", "פיירוז תיקים"},
         {"פיירוז מנעולים", "פיירוז שעונים"},
         {"פיירוז מנעול", "פיירוז כובעים"},
         {"פיירוז חולצות", "פיירוז מנעול"},
         {"פיירוז מנעול", "פיירוז שמלות"},
         {"פיירוז מכנסיים", "פיירוז מנעולים"},
         {"פיירוז מנעולים", "פיירוז מעילים"},
         {"פיירוז צעיפים", "פיירוז מנעול"},
         {"פיירוז מנעול", "פיירוז כפפות"},
         {"פיירוז גרביים", "פיירוז מנעולים"},
         {"פיירוז מנעולים", "פיירוז חגורות"},
         {"פיירוז עניבות", "פיירוז מנעול"},
         {"פיירוז מנעול", "פיירוז ארנקים"},
         {"פיירוז מטרייה", "פיירוז מנעולים"},
         {"פיירוז מנעולים", "פיירוז תכשיטים"},
         {"פיירוז פמוטים", "פיירוז מנעול"},
         {"פיירוז מנורה", "פיירוז מנעולים"}};
        for (String[] e : other) {
            eq(gateExplicit(e[0], e[1]),
             Collections.emptyList(),
             "605 locks other gate " + e[0]
             + " <- " + e[1]);
            eq(Net.locksCleanSuggestions(
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList("فيروز نسم علينا الهوى"),
             "605 locks other sugg " + e[0]
             + " <- " + e[1]);
        }

        // כוונות בלי ערבית מזויפת, לכל צורה בנפרד
        String[][] intent = {
         {"fairuz lock", "قفل", "لوكك"},
         {"fairuz locks", "أقفال", "لوككس"},
         {"fairuz padlock", "قفل معلق", "بادلوكك"},
         {"fairuz padlocks", "أقفال معلقة",
          "بادلوككس"},
         {"fairuz door lock", "قفل باب", "دور"},
         {"fairuz door locks", "أقفال أبواب", "دور"},
         {"פיירוז מנעול", "قفل", "منعول"},
         {"פיירוז מנעולים", "أقفال", "منعوليم"},
         {"פיירוז במנעולים", "أقفال", "منعوليم"},
         {"פיירוז המנעולים", "أقفال", "منعوليم"},
         {"פיירוז למנעול", "قفل", "منعول"},
         {"פיירוז מנעול דלת", "قفل باب", "دلت"},
         {"פיירוז מנעולי דלת", "أقفال أبواب", "دلت"},
         {"פיירוז מנעול תלייה", "قفل معلق",
          "تلييه"},
         {"פיירוז מנעולי תלייה", "أقفال معلقة",
          "تلييه"},
         {"fairuz lock photo", "صورة قفل", "لوكك"},
         {"fairuz locks photo", "صورة أقفال",
          "لوككس"},
         {"fairuz padlock photo", "صورة قفل معلق",
          "بادلوكك"},
         {"fairuz door lock photo", "صورة قفل باب",
          "دور"},
         {"פיירוז תמונת מנעול", "صورة قفل",
          "منعول"},
         {"פיירוז תמונות מנעולים", "صورة أقفال",
          "منعوليم"},
         {"fairuz lock design", "تصميم القفل",
          "لوكك"},
         {"fairuz locks design", "تصميم الأقفال",
          "لوككس"},
         {"fairuz padlock design",
          "تصميم القفل المعلق", "بادلوكك"},
         {"פיירוז עיצוב מנעול", "تصميم القفل",
          "منعول"},
         {"פיירוז עיצוב מנעולים", "تصميم الأقفال",
          "منعوليم"}};
        for (String[] e : intent) {
            String got = Net.locksQueryToArabic(
             e[0], Logic.queryToArabic(e[0]));
            ok(got.contains(e[1]),
             "605 locks intent " + e[0]
             + " -> " + got);
            ok(!got.contains(e[2]),
             "605 locks intent no fake " + e[0]
             + " -> " + got);
            String fam = Net.familyQueryToArabic(
             e[0], Logic.queryToArabic(e[0]));
            ok(fam.contains(e[1]) && !fam.contains(e[2]),
             "605 locks family intent " + e[0]
             + " -> " + fam);
        }
        ok(Net.locksQueryToArabic("فيروز قفل",
         Logic.queryToArabic("فيروز قفل"))
         .contains("قفل"),
         "605 locks intent arabic kept");
        ok(Net.locksQueryToArabic(
         "فيروز أقفال",
         Logic.queryToArabic("فيروز أقفال"))
         .contains("أقفال"),
         "605 locks intent arabic plural kept");
        String compoundAr = Net.familyQueryToArabic(
         "فيروز قفل ومفتاح",
         Logic.queryToArabic("فيروز قفل ومفتاح"));
        ok(compoundAr.contains("قفل ومفتاح"),
         "605 locks intent compound kept "
         + compoundAr);
        String keyAr = Net.familyQueryToArabic(
         "fairuz key",
         Logic.queryToArabic("fairuz key"));
        ok(keyAr.contains("مفتاح")
         && !keyAr.contains("قفل"),
         "605 key intent not locks " + keyAr);
        String lockAr = Net.familyQueryToArabic(
         "fairuz lock",
         Logic.queryToArabic("fairuz lock"));
        ok(lockAr.contains("قفل")
         && !lockAr.contains("مفتاح"),
         "605 lock intent not keys " + lockAr);
        // שתי משפחות בכוונה אחת, כולל מפתח,
        // בלי למחוק صورة של משפחה אחרת
        String twoFam = Net.familyQueryToArabic(
         "fairuz lock key",
         Logic.queryToArabic("fairuz lock key"));
        ok(twoFam.contains("قفل")
         && twoFam.contains("مفتاح"),
         "605 locks intent two families " + twoFam);
        String twoFamHe = Net.familyQueryToArabic(
         "פיירוז מנעול מנורה",
         Logic.queryToArabic("פיירוז מנעול מנורה"));
        ok(twoFamHe.contains("قفل")
         && twoFamHe.contains("مصباح"),
         "605 locks intent two families he "
         + twoFamHe);
        String twoFlash = Net.familyQueryToArabic(
         "fairuz lock flashlight",
         Logic.queryToArabic(
          "fairuz lock flashlight"));
        ok(twoFlash.contains("قفل")
         && twoFlash.contains("كشاف"),
         "605 locks intent flashlight " + twoFlash);
        String photoOther = Net.familyQueryToArabic(
         "fairuz chain photo lock",
         Logic.queryToArabic(
          "fairuz chain photo lock"));
        ok(photoOther.contains("صورة سلسلة")
         && photoOther.contains("قفل"),
         "605 locks intent chain photo kept "
         + photoOther);
        String photoOther2 = Net.familyQueryToArabic(
         "fairuz lock photo chain",
         Logic.queryToArabic(
          "fairuz lock photo chain"));
        ok(photoOther2.contains("صورة قفل")
         && photoOther2.contains("سلسلة"),
         "605 locks intent lock photo kept "
         + photoOther2);
        // צירוף־שיר אינו כוונת מנעול מסחרי
        String songAr = Net.familyQueryToArabic(
         "fairuz lock my heart",
         Logic.queryToArabic("fairuz lock my heart"));
        ok(songAr.contains("قفل قلبي"),
         "605 locks intent song kept " + songAr);
        String heartAr = Net.familyQueryToArabic(
         "fairuz heart lock",
         Logic.queryToArabic("fairuz heart lock"));
        ok(heartAr.contains("قفل القلب"),
         "605 locks intent heart kept " + heartAr);
        String songHe = Net.familyQueryToArabic(
         "פיירוז מנעול הלב",
         Logic.queryToArabic("פיירוז מנעול הלב"));
        ok(songHe.contains("قفل القلب"),
         "605 locks intent song he kept " + songHe);
        String lockedAr = Net.familyQueryToArabic(
         "fairuz locked",
         Logic.queryToArabic("fairuz locked"));
        ok(lockedAr.contains("مقفول"),
         "605 locked intent kept " + lockedAr);

        // עוברים: שיר אמיתי, פריד חכאית גרמי,
        // אקפלה, שמע־בלבד, radio edit, קרדיט־עיצוב,
        // מילה־בשיר
        String[] keep = {"فيروز نسم علينا الهوى",
         "فيروز نسم علينا الهوى بدون موسيقى",
         "فيروز صوت فقط", "Fairuz radio edit",
         "Fairuz a cappella", "פיירוז אקפלה",
         "فيروز نسم علينا الهوى تصميم القفل",
         "Fairuz lock design",
         "Fairuz locks design",
         "Fairuz padlock design",
         "פיירוז עיצוב מנעולים", "פיירוז עיצוב מנעול",
         "فيروز قفل القلب", "فيروز قفل قلبي",
         "فيروز أقفال القلب",
         "Fairuz lock my heart",
         "Fairuz heart lock",
         "פיירוז מנעול הלב", "פיירוז מנעול ללב",
         "فيروز مقفول", "فيروز مقفل",
         "Fairuz locked", "פיירוז נעול",
         "فيروز قفلي", "فيروز كالقفل",
         "فيروز مفتاح القلب", "Fairuz key to my heart",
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
            ok(!Net.locksNoiseHit(k, "פיירוז"),
             "605 locks keep noise " + k);
            eq(gate(k, "فيروز", "פיירוז"),
             Arrays.asList(k),
             "605 locks keep gate " + k);
        }
        // clock/padlocked אינם מנעול מסחרי
        // (רעש אחר ב־Logic עדיין יכול לדחות אותם
        // בשער, אבל לא כמשפחת מנעולים)
        ok(!Net.locksNoiseHit("Fairuz clock",
         "פיירוז"), "605 clock not locks");
        ok(!Net.locksNoiseHit("Fairuz padlocked",
         "פיירוז"), "605 padlocked not locks");
        ok(!Net.locksExplicitQuery("fairuz locked"),
         "605 locked not explicit");
        ok(!Net.locksExplicitQuery("fairuz clock"),
         "605 clock not explicit");
        // caps lock הוא מקש מקלדת, לא מנעול
        ok(!Net.locksNoiseHit("Fairuz caps lock",
         "פיירוז"), "605 caps lock not locks");
        ok(!Net.locksExplicitQuery("fairuz caps lock"),
         "605 caps lock not explicit");
        eq(gate("فريد الأطرش حكاية غرامي",
         "فريد الأطرش", "פריד אל־אטרש"),
         Arrays.asList("فريد الأطرش حكاية غرامي"),
         "605 locks farid gate kept");
        eq(Net.locksCleanSuggestions(Arrays.asList(
         "Fairuz lock design",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("Fairuz lock design",
          "فيروز نسم علينا الهوى"),
         "605 locks credit suggestion kept");
        eq(Net.locksCleanSuggestions(Arrays.asList(
         "Fairuz heart lock",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("Fairuz heart lock",
          "فيروز نسم علينا الهوى"),
         "605 locks song suggestion kept");
        eq(Net.locksCleanSuggestions(Arrays.asList(
         "فيروز قفل القلب",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("فيروز قفل القلب",
          "فيروز نسم علينا الهوى"),
         "605 locks song ar suggestion kept");
        eq(Net.locksCleanSuggestions(Arrays.asList(
         "Fairuz locked",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("Fairuz locked",
          "فيروز نسم علينا الهوى"),
         "605 locked suggestion kept");

        // מילה־בשיר בשאילתה לא מצילה מנעול
        // מסחרי, אבל שיר צירוף־השיר עצמו עובר
        // בשאילתה שלו, וצורה חשופה כן בקשה
        eq(gateExplicit("فيروز قفل",
         "فيروز قفل القلب"),
         Collections.emptyList(),
         "605 locks song query no rescue ar");
        eq(gateExplicit("Fairuz lock",
         "fairuz lock my heart"),
         Collections.emptyList(),
         "605 locks song query no rescue latin");
        eq(gateExplicit("Fairuz padlock",
         "fairuz heart lock"),
         Collections.emptyList(),
         "605 heart query no rescue latin");
        eq(gateExplicit("פיירוז מנעולים",
         "פיירוז מנעול הלב"),
         Collections.emptyList(),
         "605 locks song query no rescue he");
        eq(gateExplicit("Fairuz lock",
         "fairuz locked"),
         Collections.emptyList(),
         "605 locked query no rescue latin");
        eq(gateExplicit("فيروز قفل القلب",
         "فيروز قفل القلب"),
         Arrays.asList("فيروز قفل القلب"),
         "605 locks song query own song ar");
        eq(gateExplicit("Fairuz lock my heart",
         "fairuz lock my heart"),
         Arrays.asList("Fairuz lock my heart"),
         "605 locks song query own song latin");
        eq(gateExplicit("Fairuz heart lock",
         "fairuz heart lock"),
         Arrays.asList("Fairuz heart lock"),
         "605 heart query own song latin");
        eq(gateExplicit("פיירוז מנעול הלב",
         "פיירוז מנעול הלב"),
         Arrays.asList("פיירוז מנעול הלב"),
         "605 locks song query own song he");
        eq(gateExplicit("Fairuz locked",
         "fairuz locked"),
         Arrays.asList("Fairuz locked"),
         "605 locked query own song latin");
        ok(!Net.locksExplicitQuery(
         "فيروز قفل القلب"),
         "605 locks song not explicit ar");
        ok(!Net.locksExplicitQuery(
         "fairuz lock my heart"),
         "605 locks song not explicit latin");
        ok(!Net.locksExplicitQuery(
         "fairuz heart lock"),
         "605 heart not explicit latin");
        ok(!Net.locksExplicitQuery(
         "פיירוז מנעול הלב"),
         "605 locks song not explicit he");
        ok(!Net.locksExplicitQuery("فيروز مقفول"),
         "605 مقفول not explicit");
        ok(!Net.locksExplicitQuery("فيروز قفلي"),
         "605 locks possessive not explicit");
        ok(Net.locksExplicitQuery("فيروز قفل"),
         "605 locks bare ar explicit");
        ok(Net.locksExplicitQuery("فيروز أقفال"),
         "605 locks bare ar plural explicit");
        ok(Net.locksExplicitQuery(
         "فيروز قفل باب"),
         "605 door ar explicit");
        ok(Net.locksExplicitQuery(
         "فيروز قفل معلق"),
         "605 padlock ar explicit");
        ok(Net.locksExplicitQuery("פיירוז מנעולים"),
         "605 locks bare he explicit");
        ok(Net.locksExplicitQuery("פיירוז במנעולים"),
         "605 locks prefixed he explicit");
        ok(Net.locksExplicitQuery("פיירוז מנעול דלת"),
         "605 door he explicit");
        ok(Net.locksExplicitQuery("פיירוז מנעול תלייה"),
         "605 padlock he explicit");
        ok(Net.locksExplicitQuery("fairuz lock"),
         "605 locks bare latin explicit");
        ok(Net.locksExplicitQuery("fairuz locks"),
         "605 locks bare latin plural explicit");
        ok(Net.locksExplicitQuery("fairuz padlock"),
         "605 padlock bare latin explicit");
        ok(Net.locksExplicitQuery("fairuz door lock"),
         "605 door lock bare latin explicit");
        // צירוף מנעול־ומפתח אינו בקשת מפתח
        // ולהפך, בכל כתב וגם בצורה מזויפת
        ok(Net.locksExplicitQuery("فيروز قفل ومفتاح"),
         "605 lock-key locks explicit ar");
        ok(!Net.keysExplicitQuery("فيروز قفل ومفتاح"),
         "605 lock-key not keys explicit ar");
        ok(Net.keysExplicitQuery("فيروز مفتاح وقفل"),
         "605 key-lock keys explicit ar");
        ok(!Net.locksExplicitQuery("فيروز مفتاح وقفل"),
         "605 key-lock not locks explicit ar");
        ok(Net.locksExplicitQuery(
         "fairuz lock and key"),
         "605 lock-key locks explicit latin");
        ok(!Net.keysExplicitQuery(
         "fairuz lock and key"),
         "605 lock-key not keys explicit latin");
        ok(Net.keysExplicitQuery(
         "fairuz key and lock"),
         "605 key-lock keys explicit latin");
        ok(!Net.locksExplicitQuery(
         "fairuz key and lock"),
         "605 key-lock not locks explicit latin");
        ok(Net.locksExplicitQuery(
         "פיירוז מנעול ומפתח"),
         "605 lock-key locks explicit he");
        ok(!Net.keysExplicitQuery(
         "פיירוז מנעול ומפתח"),
         "605 lock-key not keys explicit he");
        ok(Net.keysExplicitQuery(
         "פיירוז מפתח ומנעול"),
         "605 key-lock keys explicit he");
        ok(!Net.locksExplicitQuery(
         "פיירוז מפתח ומנעול"),
         "605 key-lock not locks explicit he");
        ok(Net.locksExplicitQuery("فيروز لوكك مفتاح"),
         "605 lock-key locks explicit fake");
        ok(!Net.keysExplicitQuery("فيروز لوكك مفتاح"),
         "605 lock-key not keys explicit fake");
        ok(Net.keysExplicitQuery("فيروز مفتاح لوكك"),
         "605 key-lock keys explicit fake");
        ok(!Net.locksExplicitQuery("فيروز مفتاح لوكك"),
         "605 key-lock not locks explicit fake");
        ok(Net.locksExplicitQuery("fairuz lock key")
         && Net.keysExplicitQuery("fairuz lock key"),
         "605 lock key two families explicit");

        // מנעולים אינם גרסה קצרה, גם מנעול קצר
        // כמוצר
        String[] notShort = {"Fairuz lock",
         "Fairuz locks", "Fairuz padlock",
         "Fairuz short lock",
         "Fairuz short locks",
         "Fairuz short padlock",
         "Fairuz short door lock",
         "فيروز قفل", "فيروز قفل قصير",
         "فيروز أقفال قصيرة",
         "فيروز قفل باب قصير",
         "فيروز قفل معلق قصير",
         "פיירוז מנעול", "פיירוז מנעול קצר",
         "פיירוז מנעולים קצרים",
         "פיירוז מנעול דלת קצר",
         "פיירוז מנעול תלייה קצר"};
        for (String t : notShort) {
            ok(!Logic.hasShortVersionMarker(song(t)),
             "605 locks not short marker " + t);
        }
        ok(!Logic.wantsShortVersionQuery(
         "fairuz padlock"),
         "605 locks not short query");
        ok(!Logic.wantsShortVersionQuery("פיירוז מנעולים"),
         "605 locks not short query he");
        ok(!Logic.wantsShortVersionQuery(
         "فيروز قفل باب"),
         "605 door not short query ar");
        return count;
    }
}
