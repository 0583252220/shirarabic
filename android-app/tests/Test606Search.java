package com.shirarabic.app;
import java.util.*;
// Search tests 60.6 (search only, no version bump):
// doors (باب/الباب/أبواب/الأبواب/باب خشبي/
// صورة باب, door/doors/wooden door/door photo,
// דלת/דלתות/בדלתות/הדלתות/לדלת/דלת עץ/
// דלתות עץ/תמונת דלת) on the singer's name,
// closed uniformly in Net (gate/suggestions/
// albums/artist page) in every script, as a
// family separate from all 25 previous families
// up to locks: a door request does not rescue
// lock/key/flashlight/lamp/candles/magnets/
// makeup/umbrella/perfume etc. or vice versa,
// and a request for two families keeps both.
// In particular מנעול דלת/قفل باب/door lock
// stay locks and are not a door request, and a
// door request does not rescue locks or vice
// versa; door and lock in separate words are
// two families. Song words stay: باب القلب/
// باب الحارة/على الباب, door of my heart/open
// door, דלת הלב/על הדלת; bare باب/door/דלת
// are commercial forms. Doorbell is existing
// Logic sound noise, not doors.
public final class Test606Search {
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
        for (Song s : Net.doorsArabicOnly(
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
        // דלתות על שם הזמר נדחות בכל כתב, כולל
        // תחיליות מחוברות, סמיכות باب فيروز/
        // דלתות פיירוז וצורת صورة باب/תמונת דלת;
        // باب خشبي/wooden door/דלת עץ תת־צורה
        String[] noise = {"فيروز باب",
         "فيروز الباب", "باب فيروز",
         "فيروز أبواب", "فيروز الأبواب",
         "أبواب فيروز", "فيروز ابواب",
         "فيروز باب خشبي", "فيروز الباب الخشبي",
         "باب خشبي فيروز", "فيروز أبواب خشبية",
         "فيروز الأبواب الخشبية",
         "فيروز صورة باب", "فيروز صور باب",
         "فيروز صورة الباب",
         "فيروز صورة أبواب",
         "فيروز صورة باب خشبي",
         "فيروز صورة أبواب خشبية",
         "فيروز بالباب", "فيروز والأبواب",
         "فيروز للباب", "فيروز بباب",
         "فيروز بباب خشبي",
         "فيروز وبأبواب خشبية",
         "فيروز باب ذهبي", "فيروز أبواب فضية",
         "Fairuz door", "Fairuz doors",
         "Fairuz wooden door", "Fairuz wooden doors",
         "Fairuz door photo", "Fairuz doors photo",
         "Fairuz wooden door photo",
         "Fairuz wooden doors photo",
         "Fairuz silver doors",
         "פיירוז דלת", "פיירוז דלתות",
         "פיירוז בדלתות", "פיירוז הדלתות",
         "פיירוז לדלת", "פיירוז והדלתות",
         "פיירוז ובהדלתות", "פיירוז הדלת",
         "פיירוז דלת עץ", "פיירוז דלתות עץ",
         "פיירוז בדלת עץ",
         "פיירוז תמונת דלת",
         "פיירוז תמונות דלתות",
         "פיירוז תמונת הדלתות",
         "פיירוז תמונת דלת עץ",
         "פיירוז תמונת דלתות עץ"};
        for (String t : noise) {
            ok(Net.doorsNoiseHit(t, "פיירוז"),
             "606 doors noise " + t);
            ok(Net.doorsPlaylistNoise(t, "פיירוז"),
             "606 doors album " + t);
            eq(gate(t, "فيروز", "פיירוז"),
             Collections.emptyList(),
             "606 doors gate " + t);
        }
        eq(Net.doorsCleanSuggestions(Arrays.asList(
         "فيروز باب", "Fairuz doors",
         "פיירוז דלתות", "Fairuz wooden door",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("فيروز نسم علينا الهوى"),
         "606 doors suggestions");
        ok(Net.doorsAwareScore(
         song("Fairuz wooden door"),
         "فيروز", "פיירוז") == -100,
         "606 doors score noise");
        ok(Net.doorsAwareScore(
         song("Fairuz wooden door"),
         "فيروز باب خشبي", "fairuz wooden door")
         != -100,
         "606 doors score explicit kept");
        ok(!Net.doorsPlaylistBelongs(
         "ألبوم فيروز باب", "", "فيروز", "פיירוז",
         false), "606 doors artist album ar");
        ok(!Net.doorsPlaylistBelongs(
         "אלבום פיירוז דלתות", "", "فيروز", "פיירוז",
         false), "606 doors artist album he");
        ok(!Net.doorsPlaylistBelongs(
         "Fairuz wooden door album", "", "فيروز",
         "פיירוז", false),
         "606 doors artist album latin");
        ok(!Net.doorsPlaylistBelongs(
         "ألبوم فيروز صورة باب", "", "فيروز",
         "פיירוז", false),
         "606 doors artist album photo");
        ok(!Net.doorsPlaylistBelongs(
         "אלבום פיירוז דלת עץ", "", "فيروز",
         "פיירוז", false),
         "606 doors artist album wooden");
        ok(Net.doorsPlaylistBelongs(
         "ألبوم فيروز باب", "", "فيروز", "פיירוז",
         true),
         "606 doors artist album explicit kept");
        ok(Net.doorsPlaylistBelongs(
         "אלבום פיירוז דלתות", "", "فيروز", "פיירוז",
         true),
         "606 doors artist album he explicit kept");
        ok(Net.doorsPlaylistBelongs(
         "ألبوم فيروز نسم علينا الهوى", "", "فيروز",
         "פיירוז", false),
         "606 doors artist album real kept");
        ok(Net.doorsPlaylistBelongs(
         "ألبوم فيروز نسم تصميم الباب", "",
         "فيروز", "פיירוז", false),
         "606 doors artist album credit kept");
        ok(Net.doorsPlaylistBelongs(
         "אלבום פיירוז נסם עיצוב דלתות", "",
         "فيروز", "פיירוז", false),
         "606 doors artist album he credit kept");
        ok(!Net.doorsPlaylistNoise(
         "ألبوم فيروز نسم تصميم الباب", "فيروز"),
         "606 doors album credit not noise");
        ok(Net.doorsPlaylistNoise(
         "ألبوم فيروز باب", "פיירוז מנעול"),
         "606 doors album lock not rescue");
        ok(Net.doorsPlaylistNoise(
         "ألبوم فيروز باب", "fairuz door lock"),
         "606 doors album door-lock not rescue");
        ok(!Net.doorsPlaylistNoise(
         "ألبوم فيروز باب", "פיירוז דלת"),
         "606 doors album explicit kept");
        ok(Net.doorsPlaylistNoise(
         "ألبوم فيروز قفل باب", "פיירוז דלת"),
         "606 lock-door album doors not rescue");
        ok(Net.doorsPlaylistNoise(
         "ألبوم فيروز قفل", "fairuz door"),
         "606 lock album doors not rescue");

        // בקשה מפורשת בכל כתב נשמרת בין־כתבית
        // ובין יחיד לרבים, כולל wooden door/
        // דלת עץ וצורת תמונה
        String[][] explicit = {
         {"فيروز باب", "fairuz door"},
         {"Fairuz doors", "פיירוז דלתות"},
         {"פיירוז דלת", "فيروز باب"},
         {"فيروز أبواب", "פיירוז בדלתות"},
         {"فيروز صورة باب", "fairuz door"},
         {"Fairuz door photo",
          "פיירוז תמונות דלתות"},
         {"פיירוז בדלתות", "fairuz doors"},
         {"باب فيروز", "fairuz door"},
         {"פיירוז הדלתות", "fairuz door"},
         {"Fairuz door", "פיירוז דלתות"},
         {"فيروز باب", "fairuz doors"},
         {"פיירוז דלתות", "فيروز باب"},
         {"فيروز باب خشبي", "fairuz wooden door"},
         {"Fairuz wooden door", "פיירוז דלת עץ"},
         {"פיירוז דלת עץ", "فيروز باب خشبي"},
         {"فيروز أبواب خشبية", "fairuz wooden doors"},
         {"Fairuz wooden doors", "פיירוז דלתות עץ"},
         {"פיירוז דלתות עץ", "fairuz wooden door"},
         {"فيروز صورة باب خشبي",
          "fairuz wooden door photo"}};
        for (String[] e : explicit) {
            ok(!Net.doorsNoiseHit(e[0], e[1]),
             "606 doors explicit noise " + e[0]
             + " <- " + e[1]);
            eq(gateExplicit(e[0], e[1]),
             Arrays.asList(e[0]),
             "606 doors explicit gate " + e[0]
             + " <- " + e[1]);
        }
        eq(Net.doorsCleanSuggestions(Arrays.asList(
         "فيروز صورة باب", "فيروز نسم علينا الهوى"),
         "fairuz door"),
         Arrays.asList("فيروز صورة باب",
          "فيروز نسم علينا الهوى"),
         "606 doors explicit suggestions kept");
        // הצעות כשהקורא שלח רק שאילתה מומרת ישנה
        // (door→دور, doors→دورس, wooden door→
        // وودين دور, דלת→دلت, דלתות→دلتوت,
        // בדלתות→بدلتوت, הדלתות→هدلتوت, לדלת→
        // لدلت, דלת עץ→دلت عص); צירוף־שיר/
        // מנעול־דלת/פעמון מומר אינו מציל דלת
        String[][] converted = {
         {"فيروز باب", "فيروز دور"},
         {"Fairuz doors", "فيروز دورس"},
         {"فيروز أبواب", "فيروز دلتوت"},
         {"פיירוז דלתות", "فيروز بدلتوت"},
         {"Fairuz door", "فيروز دلت"},
         {"فيروز صورة باب", "فيروز دور"},
         {"Fairuz wooden door", "فيروز وودين دور"},
         {"Fairuz wooden doors",
          "فيروز وودين دورس"},
         {"פיירוז דלת", "فيروز هدلتوت"},
         {"فيروز باب خشبي", "فيروز دلت عص"},
         {"פיירוז דלתות", "فيروز لدلت"}};
        for (String[] e : converted) {
            eq(Net.doorsCleanSuggestions(
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"),
             "606 doors converted sugg " + e[0]
             + " <- " + e[1]);
        }
        String[][] convertedSong = {
         {"فيروز باب", "فيروز دور من مي هيارت"},
         {"Fairuz door", "فيروز دلت هلب"},
         {"פיירוז דלתות", "فيروز باب القلب"},
         {"Fairuz wooden door", "فيروز وبين دور"},
         {"Fairuz door", "فيروز على هدلت"},
         {"فيروز باب", "فيروز دور لوكك"},
         {"Fairuz door", "فيروز منعول دلت"},
         {"פיירוז דלתות", "فيروز جرس الباب"}};
        for (String[] e : convertedSong) {
            eq(Net.doorsCleanSuggestions(
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList("فيروز نسم علينا الهوى"),
             "606 doors converted song sugg "
             + e[0] + " <- " + e[1]);
        }
        ok(!Net.doorsPlaylistNoise(
         "ألبوم فيروز صورة باب",
         "fairuz door"),
         "606 doors explicit album kept");
        // בקשה מפורשת לשתי משפחות שומרת את
        // שתיהן, כולל מפתח/מחזיק־מפתחות/חולייה/
        // טבעת/תכשיטים/פנס/מנורה/נרות/פמוטים/
        // מגנטים/איפור/מטרייה וכל חלקי־הלבוש,
        // וגם לבושם/אופנה; מנעול בשתי מילים
        // נפרדות (doors lock/lock door) בנפרד
        // למטה, כי door lock הוא צירוף־מנעולים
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
            String q = "fairuz door " + f;
            eq(gate("Fairuz door " + f,
             Net.familyQueryToArabic(q,
              Logic.queryToArabic(q)), q),
             Arrays.asList("Fairuz door " + f),
             "606 doors+" + f
             + " explicit both kept");
        }
        eq(gateExplicit("Fairuz doors lock",
         "fairuz doors lock"),
         Arrays.asList("Fairuz doors lock"),
         "606 doors+lock explicit both kept");
        eq(gateExplicit("Fairuz lock door",
         "fairuz lock door"),
         Arrays.asList("Fairuz lock door"),
         "606 lock+doors explicit both kept");
        eq(gateExplicit("פיירוז דלת מפתח",
         "פיירוז דלת מפתח"),
         Arrays.asList("פיירוז דלת מפתח"),
         "606 doors+key he explicit both kept");
        eq(gateExplicit("פיירוז דלת פנס",
         "פיירוז דלת פנס"),
         Arrays.asList("פיירוז דלת פנס"),
         "606 doors+flashlight he explicit both kept");
        eq(gateExplicit("פיירוז דלת מנורה",
         "פיירוז דלת מנורה"),
         Arrays.asList("פיירוז דלת מנורה"),
         "606 doors+lamp he explicit both kept");
        eq(gateExplicit("פיירוז דלתות מנעולים",
         "פיירוז דלתות מנעולים"),
         Arrays.asList("פיירוז דלתות מנעולים"),
         "606 doors+locks he explicit both kept");
        eq(gateExplicit("فيروز باب مفتاح",
         "فيروز باب مفتاح"),
         Arrays.asList("فيروز باب مفتاح"),
         "606 doors+key ar explicit both kept");
        eq(gateExplicit("فيروز باب كشاف",
         "فيروز باب كشاف"),
         Arrays.asList("فيروز باب كشاف"),
         "606 doors+flashlight ar explicit both kept");
        eq(gateExplicit("فيروز أبواب أقفال",
         "فيروز أبواب أقفال"),
         Arrays.asList("فيروز أبواب أقفال"),
         "606 doors+locks ar explicit both kept");
        eq(gateExplicit("Fairuz door perfume",
         "fairuz door perfume"),
         Arrays.asList("Fairuz door perfume"),
         "606 doors+perfume explicit both kept");
        eq(gateExplicit("Fairuz door fashion",
         "fairuz door fashion"),
         Arrays.asList("Fairuz door fashion"),
         "606 doors+fashion explicit both kept");

        // לא מצילה רעש אחר ולהפך, כולל מנעולים
        // בשני הכיוונים וצירוף מנעול־דלת, מפתח/
        // פנס/מנורה/נרות/פמוטים/מגנטים/איפור/
        // בושם/אופנה/תכשיטים/משקפי־שמש וכל
        // המשפחות, אחים ומילות־שיר
        String[][] other = {
         {"فيروز قفل", "fairuz door"},
         {"Fairuz door", "fairuz lock"},
         {"פיירוז מנעול", "פיירוז דלת"},
         {"פיירוז דלת", "פיירוז מנעול"},
         {"فيروز قفل باب", "fairuz door"},
         {"Fairuz door lock", "fairuz door"},
         {"פיירוז מנעול דלת", "פיירוז דלת"},
         {"فيروز باب", "فيروز قفل باب"},
         {"Fairuz door", "fairuz door lock"},
         {"פיירוז דלת", "פיירוז מנעול דלת"},
         {"فيروز أقفال أبواب", "fairuz doors"},
         {"Fairuz door locks", "fairuz doors"},
         {"فيروز مفتاح", "fairuz door"},
         {"Fairuz door", "fairuz key"},
         {"פיירוז מפתח", "פיירוז דלת"},
         {"פיירוז דלת", "פיירוז מפתח"},
         {"فيروز سلسلة مفاتيح", "fairuz door"},
         {"Fairuz door", "fairuz keychain"},
         {"فيروز سلسلة", "fairuz door"},
         {"Fairuz door", "fairuz chain"},
         {"فيروز خاتم", "fairuz door"},
         {"Fairuz door", "fairuz ring"},
         {"فيروز كشاف", "fairuz door"},
         {"Fairuz door", "fairuz flashlight"},
         {"פיירוז פנסים", "פיירוז דלתות"},
         {"פיירוז דלתות", "פיירוז פנסים"},
         {"فيروز مصباح", "fairuz door"},
         {"Fairuz door", "fairuz lamp"},
         {"فيروز شمعة", "fairuz door"},
         {"Fairuz door", "fairuz candle"},
         {"פיירוז נרות", "פיירוז דלתות"},
         {"פיירוז דלתות", "פיירוז נרות"},
         {"فيروز شمعدان", "fairuz door"},
         {"Fairuz door", "fairuz candlestick"},
         {"فيروز مغناطيس", "fairuz door"},
         {"Fairuz door", "fairuz magnet"},
         {"פיירוז מגנטים", "פיירוז דלתות"},
         {"فيروز مكياج", "fairuz door"},
         {"Fairuz door", "fairuz makeup"},
         {"فيروز عطر", "fairuz door"},
         {"Fairuz door", "fairuz perfume"},
         {"فيروز أزياء", "fairuz doors"},
         {"Fairuz doors", "fairuz fashion"},
         {"פיירוז בושם", "פיירוז דלתות"},
         {"פיירוז דלתות", "פיירוז אופנה"},
         {"פיירוז איפור", "פיירוז דלת"},
         {"فيروز نظارات شمسية", "fairuz door"},
         {"Fairuz door", "fairuz sunglasses"},
         {"פיירוז משקפי שמש", "פיירוז דלתות"},
         {"فيروز ملصقات", "fairuz door"},
         {"Fairuz door", "fairuz sticker"},
         {"Fairuz wallpaper", "fairuz doors"},
         {"Fairuz doors", "fairuz wallpaper"},
         {"فيروز صور", "fairuz door"},
         {"Fairuz door", "fairuz photos"},
         {"فيروز صورة باب", "فيروز صور"},
         {"Fairuz design", "fairuz door design"},
         {"فيروز تصميم", "فيروز تصميم الباب"},
         {"פיירוז עיצוב", "פיירוז עיצוב דלתות"},
         {"فيروز باب مقابلة", "fairuz door"},
         {"Fairuz door", "fairuz interview"},
         {"فيروز باب ملصقات", "fairuz door"},
         {"فيروز مظلة", "fairuz door"},
         {"Fairuz door", "fairuz umbrella"},
         {"فيروز مجوهرات", "fairuz doors"},
         {"Fairuz doors", "fairuz jewelry"},
         {"فيروز أقراط", "fairuz door"},
         {"Fairuz door", "fairuz earrings"},
         {"فيروز أحذية", "fairuz door"},
         {"Fairuz door", "fairuz shoes"},
         {"فيروز حقائب", "fairuz doors"},
         {"Fairuz doors", "fairuz handbag"},
         {"فيروز ساعات", "fairuz door"},
         {"Fairuz door", "fairuz watch"},
         {"فيروز قبعات", "fairuz doors"},
         {"Fairuz doors", "fairuz hat"},
         {"فيروز قميص", "fairuz door"},
         {"Fairuz door", "fairuz shirt"},
         {"فيروز فستان", "fairuz doors"},
         {"Fairuz doors", "fairuz dress"},
         {"فيروز بناطيل", "fairuz door"},
         {"Fairuz door", "fairuz pants"},
         {"فيروز معاطف", "fairuz doors"},
         {"Fairuz doors", "fairuz coat"},
         {"فيروز أوشحة", "fairuz door"},
         {"Fairuz door", "fairuz scarf"},
         {"فيروز قفازات", "fairuz doors"},
         {"Fairuz doors", "fairuz gloves"},
         {"فيروز جوارب", "fairuz door"},
         {"Fairuz door", "fairuz socks"},
         {"فيروز أحزمة", "fairuz doors"},
         {"Fairuz doors", "fairuz belts"},
         {"فيروز ربطات عنق", "fairuz door"},
         {"Fairuz door", "fairuz ties"},
         {"فيروز محافظ", "fairuz doors"},
         {"Fairuz doors", "fairuz wallets"},
         {"פיירוז נעליים", "פיירוז דלתות"},
         {"פיירוז דלתות", "פיירוז תיקים"},
         {"פיירוז דלתות", "פיירוז שעונים"},
         {"פיירוז דלת", "פיירוז כובעים"},
         {"פיירוז חולצות", "פיירוז דלת"},
         {"פיירוז דלת", "פיירוז שמלות"},
         {"פיירוז מכנסיים", "פיירוז דלתות"},
         {"פיירוז דלתות", "פיירוז מעילים"},
         {"פיירוז צעיפים", "פיירוז דלת"},
         {"פיירוז דלת", "פיירוז כפפות"},
         {"פיירוז גרביים", "פיירוז דלתות"},
         {"פיירוז דלתות", "פיירוז חגורות"},
         {"פיירוז עניבות", "פיירוז דלת"},
         {"פיירוז דלת", "פיירוז ארנקים"},
         {"פיירוז מטרייה", "פיירוז דלתות"},
         {"פיירוז דלתות", "פיירוז תכשיטים"},
         {"פיירוז פמוטים", "פיירוז דלת"},
         {"פיירוז מנורה", "פיירוז דלתות"}};
        for (String[] e : other) {
            eq(gateExplicit(e[0], e[1]),
             Collections.emptyList(),
             "606 doors other gate " + e[0]
             + " <- " + e[1]);
            eq(Net.doorsCleanSuggestions(
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList("فيروز نسم علينا الهوى"),
             "606 doors other sugg " + e[0]
             + " <- " + e[1]);
        }

        // כוונות בלי ערבית מזויפת, לכל צורה בנפרד
        String[][] intent = {
         {"fairuz door", "باب", "دور"},
         {"fairuz doors", "أبواب", "دورس"},
         {"fairuz wooden door", "باب خشبي",
          "وودين"},
         {"fairuz wooden doors", "أبواب خشبية",
          "وودين"},
         {"פיירוז דלת", "باب", "دلت"},
         {"פיירוז דלתות", "أبواب", "دلتوت"},
         {"פיירוז בדלתות", "أبواب", "دلتوت"},
         {"פיירוז הדלתות", "أبواب", "دلتوت"},
         {"פיירוז לדלת", "باب", "دلت"},
         {"פיירוז דלת עץ", "باب خشبي", "عص"},
         {"פיירוז דלתות עץ", "أبواب خشبية",
          "عص"},
         {"fairuz door photo", "صورة باب", "دور"},
         {"fairuz doors photo", "صورة أبواب",
          "دورس"},
         {"fairuz wooden door photo",
          "صورة باب خشبي", "وودين"},
         {"פיירוז תמונת דלת", "صورة باب",
          "دلت"},
         {"פיירוז תמונות דלתות", "صورة أبواب",
          "دلتوت"},
         {"fairuz door design", "تصميم الباب",
          "دور"},
         {"fairuz doors design", "تصميم الأبواب",
          "دورس"},
         {"fairuz wooden door design",
          "تصميم الباب الخشبي", "وودين"},
         {"פיירוז עיצוב דלת", "تصميم الباب",
          "دلت"},
         {"פיירוז עיצוב דלתות", "تصميم الأبواب",
          "دلتوت"}};
        for (String[] e : intent) {
            String got = Net.doorsQueryToArabic(
             e[0], Logic.queryToArabic(e[0]));
            ok(got.contains(e[1]),
             "606 doors intent " + e[0]
             + " -> " + got);
            ok(!got.contains(e[2]),
             "606 doors intent no fake " + e[0]
             + " -> " + got);
            String fam = Net.familyQueryToArabic(
             e[0], Logic.queryToArabic(e[0]));
            ok(fam.contains(e[1]) && !fam.contains(e[2]),
             "606 doors family intent " + e[0]
             + " -> " + fam);
        }
        ok(Net.doorsQueryToArabic("فيروز باب",
         Logic.queryToArabic("فيروز باب"))
         .contains("باب"),
         "606 doors intent arabic kept");
        ok(Net.doorsQueryToArabic(
         "فيروز أبواب",
         Logic.queryToArabic("فيروز أبواب"))
         .contains("أبواب"),
         "606 doors intent arabic plural kept");
        String lockAr = Net.familyQueryToArabic(
         "fairuz door lock",
         Logic.queryToArabic("fairuz door lock"));
        ok(lockAr.contains("قفل باب"),
         "606 door-lock intent locks " + lockAr);
        String doorAr = Net.familyQueryToArabic(
         "fairuz door",
         Logic.queryToArabic("fairuz door"));
        ok(doorAr.contains("باب")
         && !doorAr.contains("قفل"),
         "606 door intent not locks " + doorAr);
        String bellAr = Net.familyQueryToArabic(
         "fairuz doorbell",
         Logic.queryToArabic("fairuz doorbell"));
        ok(bellAr.contains("جرس الباب"),
         "606 doorbell intent kept " + bellAr);
        // שתי משפחות בכוונה אחת, כולל מנעול
        // במילים נפרדות, בלי למחוק صورة של
        // משפחה אחרת
        String twoFam = Net.familyQueryToArabic(
         "fairuz door key",
         Logic.queryToArabic("fairuz door key"));
        ok(twoFam.contains("باب")
         && twoFam.contains("مفتاح"),
         "606 doors intent two families " + twoFam);
        String twoLock = Net.familyQueryToArabic(
         "fairuz doors lock",
         Logic.queryToArabic("fairuz doors lock"));
        ok(twoLock.contains("أبواب")
         && twoLock.contains("قفل"),
         "606 doors intent lock two " + twoLock);
        String twoLock2 = Net.familyQueryToArabic(
         "fairuz lock door",
         Logic.queryToArabic("fairuz lock door"));
        ok(twoLock2.contains("باب")
         && twoLock2.contains("قفل"),
         "606 lock intent door two " + twoLock2);
        String twoFamHe = Net.familyQueryToArabic(
         "פיירוז דלת מנורה",
         Logic.queryToArabic("פיירוז דלת מנורה"));
        ok(twoFamHe.contains("باب")
         && twoFamHe.contains("مصباح"),
         "606 doors intent two families he "
         + twoFamHe);
        String twoFlash = Net.familyQueryToArabic(
         "fairuz door flashlight",
         Logic.queryToArabic(
          "fairuz door flashlight"));
        ok(twoFlash.contains("باب")
         && twoFlash.contains("كشاف"),
         "606 doors intent flashlight " + twoFlash);
        String photoOther = Net.familyQueryToArabic(
         "fairuz chain photo door",
         Logic.queryToArabic(
          "fairuz chain photo door"));
        ok(photoOther.contains("صورة سلسلة")
         && photoOther.contains("باب"),
         "606 doors intent chain photo kept "
         + photoOther);
        String photoOther2 = Net.familyQueryToArabic(
         "fairuz door photo chain",
         Logic.queryToArabic(
          "fairuz door photo chain"));
        ok(photoOther2.contains("صورة باب")
         && photoOther2.contains("سلسلة"),
         "606 doors intent door photo kept "
         + photoOther2);
        // צירוף־שיר אינו כוונת דלת מסחרית
        String songAr = Net.familyQueryToArabic(
         "fairuz door of my heart",
         Logic.queryToArabic(
          "fairuz door of my heart"));
        ok(songAr.contains("باب قلبي"),
         "606 doors intent song kept " + songAr);
        String openAr = Net.familyQueryToArabic(
         "fairuz open door",
         Logic.queryToArabic("fairuz open door"));
        ok(openAr.contains("باب مفتوح"),
         "606 open intent kept " + openAr);
        String songHe = Net.familyQueryToArabic(
         "פיירוז דלת הלב",
         Logic.queryToArabic("פיירוז דלת הלב"));
        ok(songHe.contains("باب القلب"),
         "606 doors intent song he kept " + songHe);
        String onAr = Net.familyQueryToArabic(
         "פיירוז על הדלת",
         Logic.queryToArabic("פיירוז על הדלת"));
        ok(onAr.contains("على الباب"),
         "606 on-door intent kept " + onAr);

        // עוברים: שיר אמיתי, פריד חכאית גרמי,
        // אקפלה, שמע־בלבד, radio edit, קרדיט־עיצוב,
        // מילה־בשיר
        String[] keep = {"فيروز نسم علينا الهوى",
         "فيروز نسم علينا الهوى بدون موسيقى",
         "فيروز صوت فقط", "Fairuz radio edit",
         "Fairuz a cappella", "פיירוז אקפלה",
         "فيروز نسم علينا الهوى تصميم الباب",
         "Fairuz door design",
         "Fairuz doors design",
         "Fairuz wooden door design",
         "פיירוז עיצוב דלתות", "פיירוז עיצוב דלת",
         "فيروز باب القلب", "فيروز باب قلبي",
         "فيروز أبواب القلب",
         "فيروز باب الحارة",
         "فيروز على الباب", "فيروز عند الباب",
         "فيروز باب مفتوح",
         "Fairuz door of my heart",
         "Fairuz doors of my heart",
         "Fairuz heart door",
         "Fairuz open door", "Fairuz open doors",
         "Fairuz at the door",
         "פיירוז דלת הלב", "פיירוז דלת ללב",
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
            ok(!Net.doorsNoiseHit(k, "פיירוז"),
             "606 doors keep noise " + k);
            eq(gate(k, "فيروز", "פיירוז"),
             Arrays.asList(k),
             "606 doors keep gate " + k);
        }
        // doorway/outdoor/بابي אינם דלת מסחרית
        // (רעש אחר ב־Logic עדיין יכול לדחות אותם
        // בשער, אבל לא כמשפחת דלתות)
        ok(!Net.doorsNoiseHit("Fairuz doorway",
         "פיירוז"), "606 doorway not doors");
        ok(!Net.doorsNoiseHit("Fairuz outdoor",
         "פיירוז"), "606 outdoor not doors");
        ok(!Net.doorsNoiseHit("فيروز بابي",
         "פיירוז"), "606 possessive not doors");
        ok(!Net.doorsExplicitQuery("fairuz doorway"),
         "606 doorway not explicit");
        ok(!Net.doorsExplicitQuery("فيروز بابي"),
         "606 possessive not explicit");
        // פעמון־דלת הוא רעש־צליל קיים ב־Logic,
        // לא דלתות ולא בקשת דלתות, ועדיין נדחה
        // בשער כרעש אחר
        ok(!Net.doorsNoiseHit("فيروز جرس الباب",
         "פיירוז"), "606 bell not doors ar");
        ok(!Net.doorsNoiseHit("Fairuz doorbell",
         "פיירוז"), "606 bell not doors latin");
        ok(!Net.doorsNoiseHit("פיירוז פעמון דלת",
         "פיירוז"), "606 bell not doors he");
        ok(!Net.doorsExplicitQuery("fairuz doorbell"),
         "606 bell not explicit latin");
        ok(!Net.doorsExplicitQuery("פיירוז פעמון דלת"),
         "606 bell not explicit he");
        ok(!Net.doorsExplicitQuery("فيروز جرس الباب"),
         "606 bell not explicit ar");
        eq(gate("فيروز جرس الباب", "فيروز", "פיירוז"),
         Collections.emptyList(),
         "606 bell gate logic noise ar");
        eq(gate("Fairuz doorbell", "فيروز", "פיירוז"),
         Collections.emptyList(),
         "606 bell gate logic noise latin");
        eq(gateExplicit("فريد الأطرش حكاية غرامي",
         "פריד אל־אטרש"),
         Arrays.asList("فريد الأطرش حكاية غرامي"),
         "606 doors farid gate kept");
        eq(Net.doorsCleanSuggestions(Arrays.asList(
         "Fairuz door design",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("Fairuz door design",
          "فيروز نسم علينا الهوى"),
         "606 doors credit suggestion kept");
        eq(Net.doorsCleanSuggestions(Arrays.asList(
         "Fairuz open door",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("Fairuz open door",
          "فيروز نسم علينا الهوى"),
         "606 doors song suggestion kept");
        eq(Net.doorsCleanSuggestions(Arrays.asList(
         "فيروز باب القلب",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("فيروز باب القلب",
          "فيروز نسم علينا الهوى"),
         "606 doors song ar suggestion kept");
        eq(Net.doorsCleanSuggestions(Arrays.asList(
         "فيروز باب الحارة",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("فيروز باب الحارة",
          "فيروز نسم علينا الهوى"),
         "606 doors hara suggestion kept");

        // מילה־בשיר בשאילתה לא מצילה דלת
        // מסחרית, אבל שיר צירוף־השיר עצמו עובר
        // בשאילתה שלו, וצורה חשופה כן בקשה
        eq(gateExplicit("فيروز باب",
         "فيروز باب القلب"),
         Collections.emptyList(),
         "606 doors song query no rescue ar");
        eq(gateExplicit("Fairuz door",
         "fairuz door of my heart"),
         Collections.emptyList(),
         "606 doors song query no rescue latin");
        eq(gateExplicit("Fairuz wooden door",
         "fairuz open door"),
         Collections.emptyList(),
         "606 open query no rescue latin");
        eq(gateExplicit("פיירוז דלתות",
         "פיירוז דלת הלב"),
         Collections.emptyList(),
         "606 doors song query no rescue he");
        eq(gateExplicit("Fairuz door",
         "פיירוז על הדלת"),
         Collections.emptyList(),
         "606 on-door query no rescue he");
        eq(gateExplicit("فيروز باب القلب",
         "فيروز باب القلب"),
         Arrays.asList("فيروز باب القلب"),
         "606 doors song query own song ar");
        eq(gateExplicit("فيروز باب الحارة",
         "فيروز باب الحارة"),
         Arrays.asList("فيروز باب الحارة"),
         "606 hara query own song ar");
        eq(gateExplicit("فيروز على الباب",
         "فيروز على الباب"),
         Arrays.asList("فيروز على الباب"),
         "606 on-door query own song ar");
        eq(gateExplicit("Fairuz door of my heart",
         "fairuz door of my heart"),
         Arrays.asList("Fairuz door of my heart"),
         "606 doors song query own song latin");
        eq(gateExplicit("Fairuz open door",
         "fairuz open door"),
         Arrays.asList("Fairuz open door"),
         "606 open query own song latin");
        eq(gateExplicit("פיירוז דלת הלב",
         "פיירוז דלת הלב"),
         Arrays.asList("פיירוז דלת הלב"),
         "606 doors song query own song he");
        eq(gateExplicit("פיירוז על הדלת",
         "פיירוז על הדלת"),
         Arrays.asList("פיירוז על הדלת"),
         "606 on-door query own song he");
        ok(!Net.doorsExplicitQuery(
         "فيروز باب القلب"),
         "606 doors song not explicit ar");
        ok(!Net.doorsExplicitQuery(
         "فيروز باب الحارة"),
         "606 hara not explicit ar");
        ok(!Net.doorsExplicitQuery(
         "فيروز على الباب"),
         "606 on-door not explicit ar");
        ok(!Net.doorsExplicitQuery(
         "fairuz door of my heart"),
         "606 doors song not explicit latin");
        ok(!Net.doorsExplicitQuery(
         "fairuz open door"),
         "606 open not explicit latin");
        ok(!Net.doorsExplicitQuery(
         "פיירוז דלת הלב"),
         "606 doors song not explicit he");
        ok(!Net.doorsExplicitQuery("פיירוז על הדלת"),
         "606 on-door not explicit he");
        ok(Net.doorsExplicitQuery("فيروز باب"),
         "606 doors bare ar explicit");
        ok(Net.doorsExplicitQuery("فيروز أبواب"),
         "606 doors bare ar plural explicit");
        ok(Net.doorsExplicitQuery(
         "فيروز باب خشبي"),
         "606 wooden ar explicit");
        ok(Net.doorsExplicitQuery("פיירוז דלתות"),
         "606 doors bare he explicit");
        ok(Net.doorsExplicitQuery("פיירוז בדלתות"),
         "606 doors prefixed he explicit");
        ok(Net.doorsExplicitQuery("פיירוז לדלת"),
         "606 doors prefixed he sing explicit");
        ok(Net.doorsExplicitQuery("פיירוז דלת עץ"),
         "606 wooden he explicit");
        ok(Net.doorsExplicitQuery("fairuz door"),
         "606 doors bare latin explicit");
        ok(Net.doorsExplicitQuery("fairuz doors"),
         "606 doors bare latin plural explicit");
        ok(Net.doorsExplicitQuery(
         "fairuz wooden door"),
         "606 wooden bare latin explicit");
        // צירוף מנעול־דלת אינו בקשת דלתות
        // ולהפך, בכל כתב וגם בצורה מזויפת
        ok(Net.locksExplicitQuery("فيروز قفل باب"),
         "606 lock-door locks explicit ar");
        ok(!Net.doorsExplicitQuery("فيروز قفل باب"),
         "606 lock-door not doors explicit ar");
        ok(Net.doorsExplicitQuery("فيروز باب"),
         "606 door doors explicit ar");
        ok(!Net.locksExplicitQuery("فيروز باب"),
         "606 door not locks explicit ar");
        ok(Net.locksExplicitQuery(
         "fairuz door lock"),
         "606 lock-door locks explicit latin");
        ok(!Net.doorsExplicitQuery(
         "fairuz door lock"),
         "606 lock-door not doors explicit latin");
        ok(Net.locksExplicitQuery(
         "fairuz door locks"),
         "606 lock-doors locks explicit latin");
        ok(!Net.doorsExplicitQuery(
         "fairuz door locks"),
         "606 lock-doors not doors explicit latin");
        ok(Net.locksExplicitQuery(
         "פיירוז מנעול דלת"),
         "606 lock-door locks explicit he");
        ok(!Net.doorsExplicitQuery(
         "פיירוז מנעול דלת"),
         "606 lock-door not doors explicit he");
        ok(Net.locksExplicitQuery("فيروز دور لوكك"),
         "606 lock-door locks explicit fake");
        ok(!Net.doorsExplicitQuery("فيروز دور لوكك"),
         "606 lock-door not doors explicit fake");
        ok(Net.locksExplicitQuery("فيروز منعول دلت"),
         "606 lock-door locks explicit fake he");
        ok(!Net.doorsExplicitQuery("فيروز منعول دلت"),
         "606 lock-door not doors explicit fake he");
        ok(Net.doorsExplicitQuery("fairuz doors lock")
         && Net.locksExplicitQuery(
          "fairuz doors lock"),
         "606 doors lock two families explicit");
        ok(Net.doorsExplicitQuery("fairuz lock door")
         && Net.locksExplicitQuery(
          "fairuz lock door"),
         "606 lock door two families explicit");

        // דלתות אינן גרסה קצרה, גם דלת קצרה
        // כמוצר
        String[] notShort = {"Fairuz door",
         "Fairuz doors", "Fairuz wooden door",
         "Fairuz short door",
         "Fairuz short doors",
         "Fairuz short wooden door",
         "فيروز باب", "فيروز باب قصير",
         "فيروز أبواب قصيرة",
         "فيروز باب خشبي قصير",
         "فيروز أبواب خشبية قصيرة",
         "פיירוז דלת", "פיירוז דלת קצרה",
         "פיירוז דלתות קצרות",
         "פיירוז דלת עץ קצרה",
         "פיירוז דלתות עץ קצרות"};
        for (String t : notShort) {
            ok(!Logic.hasShortVersionMarker(song(t)),
             "606 doors not short marker " + t);
        }
        ok(!Logic.wantsShortVersionQuery(
         "fairuz wooden door"),
         "606 doors not short query");
        ok(!Logic.wantsShortVersionQuery("פיירוז דלתות"),
         "606 doors not short query he");
        ok(!Logic.wantsShortVersionQuery(
         "فيروز باب خشبي"),
         "606 wooden not short query ar");
        return count;
    }
}
