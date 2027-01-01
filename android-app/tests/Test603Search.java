package com.shirarabic.app;
import java.util.*;
// Search tests 60.3 (search only, no version bump):
// flashlights (كشاف/الكشاف/كشافات/مصباح يدوي/
// صورة كشاف, flashlight/flashlights/flashlight
// photo/torch, פנס/פנסים/בפנסים/הפנסים/לפנס/
// פנס יד/תמונת פנס) on the singer's name, closed
// uniformly in Net (gate/suggestions/albums/
// artist page) in every script, as a family
// separate from all 22 previous families up to
// lamp/candle stand: a flashlight request does
// not rescue lamp/candles/candlesticks/magnets/
// makeup/umbrella/jewelry/perfume etc. or vice
// versa, and a request for two families keeps
// both. In particular مصباح يدوي is a flashlight,
// not a lamp request, and lamp is not flashlight.
// Song words stay: ضوء الكشاف/flashlight song/
// אור הפנס, torch song/singer, carry/passing the
// torch, Olympic torch, לפיד, كشافي/كالكشاف; bare
// كشاف/flashlight/torch/פנס are commercial forms.
public final class Test603Search {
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
        for (Song s : Net.flashlightArabicOnly(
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
        // פנסים על שם הזמר נדחים בכל כתב, כולל
        // תחיליות מחוברות, סמיכות كشاف فيروز/פנסי
        // רחוב וצורת صورة كشاف/תמונת פנס; torch
        // חשוף הוא פנס בריטי
        String[] noise = {"فيروز كشاف",
         "فيروز الكشاف", "كشاف فيروز",
         "فيروز كشافات", "فيروز الكشافات",
         "فيروز مصباح يدوي",
         "فيروز المصباح اليدوي",
         "فيروز مصابيح يدوية",
         "فيروز صورة كشاف", "فيروز صور كشاف",
         "فيروز صورة الكشاف",
         "فيروز صورة كشافات",
         "فيروز صورة مصباح يدوي",
         "فيروز بالكشاف", "فيروز والكشافات",
         "فيروز للكشاف", "فيروز بكشاف",
         "فيروز بالمصباح اليدوي",
         "فيروز كشاف يدوي", "فيروز كشافات الشارع",
         "Fairuz flashlight", "Fairuz flashlights",
         "Fairuz flashlight photo",
         "Fairuz flashlights photo",
         "Fairuz torch", "Fairuz torches",
         "Fairuz torch photo",
         "Fairuz hand flashlight",
         "Fairuz silver flashlights",
         "פיירוז פנס", "פיירוז פנסים",
         "פיירוז בפנסים", "פיירוז הפנסים",
         "פיירוז לפנס", "פיירוז והפנסים",
         "פיירוז ובהפנסים", "פיירוז פנס יד",
         "פיירוז פנס ידני", "פיירוז פנסי רחוב",
         "פיירוז תמונת פנס", "פיירוז תמונות פנסים",
         "פיירוז תמונת הפנסים",
         "פיירוז תמונת פנס יד"};
        for (String t : noise) {
            ok(Net.flashlightNoiseHit(t, "פיירוז"),
             "603 flashlight noise " + t);
            ok(Net.flashlightPlaylistNoise(t, "פיירוז"),
             "603 flashlight album " + t);
            eq(gate(t, "فيروز", "פיירוז"),
             Collections.emptyList(),
             "603 flashlight gate " + t);
        }
        eq(Net.flashlightCleanSuggestions(Arrays.asList(
         "فيروز كشاف", "Fairuz flashlights",
         "פיירוז פנסים", "Fairuz torch",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("فيروز نسم علينا الهوى"),
         "603 flashlight suggestions");
        ok(Net.flashlightAwareScore(
         song("Fairuz flashlight"),
         "فيروز", "פיירוז") == -100,
         "603 flashlight score noise");
        ok(Net.flashlightAwareScore(
         song("Fairuz flashlight"),
         "فيروز كشاف", "fairuz flashlight") != -100,
         "603 flashlight score explicit kept");
        ok(!Net.flashlightPlaylistBelongs(
         "ألبوم فيروز كشاف", "", "فيروز", "פיירוז",
         false), "603 flashlight artist album ar");
        ok(!Net.flashlightPlaylistBelongs(
         "אלבום פיירוז פנסים", "", "فيروز", "פיירוז",
         false), "603 flashlight artist album he");
        ok(!Net.flashlightPlaylistBelongs(
         "Fairuz flashlight album", "", "فيروز",
         "פיירוז", false),
         "603 flashlight artist album latin");
        ok(!Net.flashlightPlaylistBelongs(
         "ألبوم فيروز صورة كشاف", "", "فيروز",
         "פיירוז", false),
         "603 flashlight artist album photo");
        ok(!Net.flashlightPlaylistBelongs(
         "אלבום פיירוז פנס יד", "", "فيروز",
         "פיירוז", false),
         "603 flashlight artist album hand");
        ok(Net.flashlightPlaylistBelongs(
         "ألبوم فيروز كشاف", "", "فيروز", "פיירוז",
         true),
         "603 flashlight artist album explicit kept");
        ok(Net.flashlightPlaylistBelongs(
         "אלבום פיירוז פנסים", "", "فيروز", "פיירוז",
         true),
         "603 flashlight artist album he explicit kept");
        ok(Net.flashlightPlaylistBelongs(
         "ألبوم فيروز نسم علينا الهوى", "", "فيروز",
         "פיירוז", false),
         "603 flashlight artist album real kept");
        ok(Net.flashlightPlaylistBelongs(
         "ألبوم فيروز نسم تصميم الكشاف", "",
         "فيروز", "פיירוז", false),
         "603 flashlight artist album credit kept");
        ok(Net.flashlightPlaylistBelongs(
         "אלבום פיירוז נסם עיצוב פנסים", "",
         "فيروز", "פיירוז", false),
         "603 flashlight artist album he credit kept");
        ok(!Net.flashlightPlaylistNoise(
         "ألبوم فيروز نسم تصميم الكشاف", "فيروز"),
         "603 flashlight album credit not noise");
        ok(Net.flashlightPlaylistNoise(
         "ألبوم فيروز كشاف", "פיירוז מנורה"),
         "603 flashlight album lamp not rescue");
        ok(!Net.flashlightPlaylistNoise(
         "ألبوم فيروز كشاف", "פיירוז פנס"),
         "603 flashlight album explicit kept");
        ok(Net.flashlightPlaylistNoise(
         "ألبوم فيروز مصباح", "פיירוז פנס"),
         "603 lamp album flashlight not rescue");

        // בקשה מפורשת בכל כתב נשמרת בין־כתבית
        // ובין יחיד לרבים, כולל مصباح يدوي/פנס יד
        // ו־torch
        String[][] explicit = {
         {"فيروز كشاف", "fairuz flashlight"},
         {"Fairuz flashlights", "פיירוז פנסים"},
         {"פיירוז פנס", "فيروز كشاف"},
         {"فيروز كشافات", "פיירוז בפנסים"},
         {"فيروز صورة كشاف", "fairuz flashlight"},
         {"Fairuz flashlight photo",
          "פיירוז תמונות פנסים"},
         {"פיירוז בפנסים", "fairuz flashlights"},
         {"كشاف فيروز", "fairuz flashlight"},
         {"פיירוז הפנסים", "fairuz flashlight"},
         {"Fairuz flashlight", "פיירוז פנסים"},
         {"فيروز كشاف", "fairuz flashlights"},
         {"פיירוז פנסים", "فيروز كشاف"},
         {"فيروز مصباح يدوي", "fairuz flashlight"},
         {"Fairuz flashlight", "פיירוז פנס יד"},
         {"פיירוז פנס יד", "فيروز مصباح يدوي"},
         {"Fairuz torch", "פיירוז פנס"},
         {"פיירוז פנסים", "fairuz torch"},
         {"فيروز كشافات", "fairuz torches"}};
        for (String[] e : explicit) {
            ok(!Net.flashlightNoiseHit(e[0], e[1]),
             "603 flashlight explicit noise " + e[0]
             + " <- " + e[1]);
            eq(gateExplicit(e[0], e[1]),
             Arrays.asList(e[0]),
             "603 flashlight explicit gate " + e[0]
             + " <- " + e[1]);
        }
        eq(Net.flashlightCleanSuggestions(Arrays.asList(
         "فيروز صورة كشاف", "فيروز نسم علينا الهوى"),
         "fairuz flashlight"),
         Arrays.asList("فيروز صورة كشاف",
          "فيروز نسم علينا الهوى"),
         "603 flashlight explicit suggestions kept");
        // הצעות כשהקורא שלח רק שאילתה מומרת ישנה
        // (flashlight→פלاشليغت, torch→تورتش,
        // פנס→فنس, פנסים→فنسيم, בפנסים→بفنسيم);
        // צירוף־שיר מומר אינו מציל פנס
        String[][] converted = {
         {"فيروز كشاف", "فيروز فلاشليغت"},
         {"Fairuz flashlights", "فيروز فلاشليغتس"},
         {"فيروز كشافات", "فيروز فنسيم"},
         {"פיירוז פנסים", "فيروز بفنسيم"},
         {"Fairuz flashlight", "فيروز فنس"},
         {"فيروز صورة كشاف", "فيروز فلاشليغت"},
         {"Fairuz torch", "فيروز تورتش"},
         {"פיירוז פנס", "فيروز هفنسيم"},
         {"فيروز مصباح يدوي", "فيروز فنس"}};
        for (String[] e : converted) {
            eq(Net.flashlightCleanSuggestions(
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"),
             "603 flashlight converted sugg " + e[0]
             + " <- " + e[1]);
        }
        String[][] convertedSong = {
         {"فيروز كشاف", "فيروز فلاشليغت أغنية"},
         {"Fairuz flashlight", "فيروز تورتش أغنية"},
         {"פיירוז פנסים", "فيروز أور هفنس"},
         {"Fairuz torch", "فيروز ضوء الكشاف"}};
        for (String[] e : convertedSong) {
            eq(Net.flashlightCleanSuggestions(
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList("فيروز نسم علينا الهوى"),
             "603 flashlight converted song sugg "
             + e[0] + " <- " + e[1]);
        }
        ok(!Net.flashlightPlaylistNoise(
         "ألبوم فيروز صورة كشاف",
         "fairuz flashlight"),
         "603 flashlight explicit album kept");
        // בקשה מפורשת לשתי משפחות שומרת את
        // שתיהן, כולל מנורה/נרות/פמוטים/מגנטים/
        // איפור/מטרייה/سلسلة/مجوهرات וחלקי־
        // התכשיטים, וגם לבושם/אופנה
        String[] otherFamily = {"lamp", "lamps",
         "candle", "candles",
         "candlestick", "candlesticks",
         "magnet", "magnets", "makeup", "lipstick",
         "umbrella", "parasol",
         "chain", "jewelry", "earrings", "necklace",
         "bracelet", "ring", "wallets", "ties",
         "belts", "socks", "gloves", "scarf", "coat",
         "pants", "dress", "shirt", "hat", "watch",
         "handbag", "shoes"};
        for (String f : otherFamily) {
            String q = "fairuz flashlight " + f;
            eq(gate("Fairuz flashlight " + f,
             Net.familyQueryToArabic(q,
              Logic.queryToArabic(q)), q),
             Arrays.asList("Fairuz flashlight " + f),
             "603 flashlight+" + f
             + " explicit both kept");
        }
        eq(gateExplicit("פיירוז פנס מנורה",
         "פיירוז פנס מנורה"),
         Arrays.asList("פיירוז פנס מנורה"),
         "603 flashlight+lamp he explicit both kept");
        eq(gateExplicit("פיירוז פנס נרות",
         "פיירוז פנס נרות"),
         Arrays.asList("פיירוז פנס נרות"),
         "603 flashlight+candle he explicit both kept");
        eq(gateExplicit("פיירוז פנס איפור",
         "פיירוז פנס איפור"),
         Arrays.asList("פיירוז פנס איפור"),
         "603 flashlight+makeup he explicit both kept");
        eq(gateExplicit("Fairuz flashlight lamp",
         "fairuz flashlight lamp"),
         Arrays.asList("Fairuz flashlight lamp"),
         "603 flashlight+lamp explicit both kept");
        eq(gateExplicit("Fairuz flashlight perfume",
         "fairuz flashlight perfume"),
         Arrays.asList("Fairuz flashlight perfume"),
         "603 flashlight+perfume explicit both kept");
        eq(gateExplicit("Fairuz flashlight fashion",
         "fairuz flashlight fashion"),
         Arrays.asList("Fairuz flashlight fashion"),
         "603 flashlight+fashion explicit both kept");

        // לא מצילה רעש אחר ולהפך, כולל מנורה
        // (مصباح يدوي אינו מנורה ולהפך), נרות/
        // פמוטים/מגנטים/איפור/בושם/אופנה/
        // תכשיטים/משקפי־שמש וכל המשפחות,
        // אחים ומילות־שיר
        String[][] other = {
         {"فيروز مصباح", "fairuz flashlight"},
         {"Fairuz flashlight", "fairuz lamp"},
         {"פיירוז מנורות", "פיירוז פנסים"},
         {"פיירוז פנסים", "פיירוז מנורות"},
         {"فيروز مصباح يدوي", "fairuz lamp"},
         {"فيروز مصباح يدوي", "פיירוז מנורה"},
         {"فيروز مصباح", "فيروز مصباح يدوي"},
         {"Fairuz lamp", "fairuz torch"},
         {"Fairuz torch", "fairuz lamp"},
         {"فيروز شمعة", "fairuz flashlight"},
         {"Fairuz flashlight", "fairuz candle"},
         {"פיירוז נרות", "פיירוז פנסים"},
         {"פיירוז פנסים", "פיירוז נרות"},
         {"فيروز شمعدان", "fairuz flashlight"},
         {"Fairuz flashlight", "fairuz candlestick"},
         {"פיירוז פמוטים", "פיירוז פנס"},
         {"פיירוז פנס", "פיירוז פמוטים"},
         {"فيروز مغناطيس", "fairuz flashlight"},
         {"Fairuz flashlight", "fairuz magnet"},
         {"פיירוז מגנטים", "פיירוז פנסים"},
         {"פיירוז פנסים", "פיירוז מגנטים"},
         {"فيروز مكياج", "fairuz flashlight"},
         {"Fairuz flashlight", "fairuz makeup"},
         {"فيروز عطر", "fairuz flashlight"},
         {"Fairuz flashlight", "fairuz perfume"},
         {"فيروز أزياء", "fairuz flashlights"},
         {"Fairuz flashlights", "fairuz fashion"},
         {"פיירוז בושם", "פיירוז פנסים"},
         {"פיירוז פנסים", "פיירוז אופנה"},
         {"פיירוז איפור", "פיירוז פנס"},
         {"فيروز نظارات شمسية", "fairuz flashlight"},
         {"Fairuz flashlight", "fairuz sunglasses"},
         {"פיירוז משקפי שמש", "פיירוז פנסים"},
         {"فيروز ملصقات", "fairuz flashlight"},
         {"Fairuz flashlight", "fairuz sticker"},
         {"Fairuz wallpaper", "fairuz flashlights"},
         {"Fairuz flashlights", "fairuz wallpaper"},
         {"فيروز صور", "fairuz flashlight"},
         {"Fairuz flashlight", "fairuz photos"},
         {"فيروز صورة كشاف", "فيروز صور"},
         {"Fairuz design", "fairuz flashlight design"},
         {"فيروز تصميم", "فيروز تصميم الكشاف"},
         {"פיירוז עיצוב", "פיירוז עיצוב פנסים"},
         {"فيروز كشاف مقابلة", "fairuz flashlight"},
         {"Fairuz flashlight", "fairuz interview"},
         {"فيروز كشاف ملصقات", "fairuz flashlight"},
         {"فيروز مظلة", "fairuz flashlight"},
         {"Fairuz flashlight", "fairuz umbrella"},
         {"فيروز سلسلة", "fairuz flashlight"},
         {"Fairuz flashlight", "fairuz chain"},
         {"فيروز مجوهرات", "fairuz flashlights"},
         {"Fairuz flashlights", "fairuz jewelry"},
         {"فيروز أقراط", "fairuz flashlight"},
         {"Fairuz flashlight", "fairuz earrings"},
         {"فيروز أحذية", "fairuz flashlight"},
         {"Fairuz flashlight", "fairuz shoes"},
         {"فيروز حقائب", "fairuz flashlights"},
         {"Fairuz flashlights", "fairuz handbag"},
         {"فيروز ساعات", "fairuz flashlight"},
         {"Fairuz flashlight", "fairuz watch"},
         {"فيروز قبعات", "fairuz flashlights"},
         {"Fairuz flashlights", "fairuz hat"},
         {"فيروز قميص", "fairuz flashlight"},
         {"Fairuz flashlight", "fairuz shirt"},
         {"فيروز فستان", "fairuz flashlights"},
         {"Fairuz flashlights", "fairuz dress"},
         {"فيروز بناطيل", "fairuz flashlight"},
         {"Fairuz flashlight", "fairuz pants"},
         {"فيروز معاطف", "fairuz flashlights"},
         {"Fairuz flashlights", "fairuz coat"},
         {"فيروز أوشحة", "fairuz flashlight"},
         {"Fairuz flashlight", "fairuz scarf"},
         {"فيروز قفازات", "fairuz flashlights"},
         {"Fairuz flashlights", "fairuz gloves"},
         {"فيروز جوارب", "fairuz flashlight"},
         {"Fairuz flashlight", "fairuz socks"},
         {"فيروز أحزمة", "fairuz flashlights"},
         {"Fairuz flashlights", "fairuz belts"},
         {"فيروز ربطات عنق", "fairuz flashlight"},
         {"Fairuz flashlight", "fairuz ties"},
         {"فيروز محافظ", "fairuz flashlights"},
         {"Fairuz flashlights", "fairuz wallets"},
         {"פיירוז נעליים", "פיירוז פנסים"},
         {"פיירוז פנסים", "פיירוז תיקים"},
         {"פיירוז פנסים", "פיירוז שעונים"},
         {"פיירוז פנס", "פיירוז כובעים"},
         {"פיירוז חולצות", "פיירוז פנס"},
         {"פיירוז פנס", "פיירוז שמלות"},
         {"פיירוז מכנסיים", "פיירוז פנסים"},
         {"פיירוז פנסים", "פיירוז מעילים"},
         {"פיירוז צעיפים", "פיירוז פנס"},
         {"פיירוז פנס", "פיירוז כפפות"},
         {"פיירוז גרביים", "פיירוז פנסים"},
         {"פיירוז פנסים", "פיירוז חגורות"},
         {"פיירוז עניבות", "פיירוז פנס"},
         {"פיירוז פנס", "פיירוז ארנקים"},
         {"פיירוז מטרייה", "פיירוז פנסים"},
         {"פיירוז פנסים", "פיירוז תכשיטים"},
         {"פיירוז חולייה", "פיירוז פנס"},
         {"פיירוז איפור", "פיירוז פנסים"}};
        for (String[] e : other) {
            eq(gateExplicit(e[0], e[1]),
             Collections.emptyList(),
             "603 flashlight other gate " + e[0]
             + " <- " + e[1]);
            eq(Net.flashlightCleanSuggestions(
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList("فيروز نسم علينا الهوى"),
             "603 flashlight other sugg " + e[0]
             + " <- " + e[1]);
        }

        // כוונות בלי ערבית מזויפת, לכל צורה בנפרד
        String[][] intent = {
         {"fairuz flashlight", "كشاف", "فلاشليغت"},
         {"fairuz flashlights", "كشافات",
          "فلاشليغتس"},
         {"fairuz torch", "كشاف", "تورتش"},
         {"fairuz torches", "كشافات", "تورتشيس"},
         {"fairuz hand flashlight", "مصباح يدوي",
          "فلاشليغت"},
         {"פיירוז פנס", "كشاف", "فنس"},
         {"פיירוז פנסים", "كشافات", "فنسيم"},
         {"פיירוז בפנסים", "كشافات", "فنسيم"},
         {"פיירוז הפנסים", "كشافات", "فنسيم"},
         {"פיירוז לפנס", "كشاف", "فنس"},
         {"פיירוז פנס יד", "مصباح يدوي", "فنس"},
         {"fairuz flashlight photo", "صورة كشاف",
          "فلاشليغت"},
         {"fairuz flashlights photo", "صورة كشافات",
          "فلاشليغتس"},
         {"פיירוז תמונת פנס", "صورة كشاف", "فنس"},
         {"פיירוז תמונת פנסים", "صورة كشافات",
          "فنسيم"},
         {"fairuz flashlight design", "تصميم الكشاف",
          "فلاشليغت"},
         {"fairuz flashlights design",
          "تصميم الكشافات", "فلاشليغتس"},
         {"פיירוז עיצוב פנס", "تصميم الكشاف", "فنس"},
         {"פיירוז עיצוב פנסים", "تصميم الكشافات",
          "فنسيم"}};
        for (String[] e : intent) {
            String got = Net.flashlightQueryToArabic(
             e[0], Logic.queryToArabic(e[0]));
            ok(got.contains(e[1]),
             "603 flashlight intent " + e[0]
             + " -> " + got);
            ok(!got.contains(e[2]),
             "603 flashlight intent no fake " + e[0]
             + " -> " + got);
            String fam = Net.familyQueryToArabic(
             e[0], Logic.queryToArabic(e[0]));
            ok(fam.contains(e[1]) && !fam.contains(e[2]),
             "603 flashlight family intent " + e[0]
             + " -> " + fam);
        }
        ok(Net.flashlightQueryToArabic("فيروز كشاف",
         Logic.queryToArabic("فيروز كشاف"))
         .contains("كشاف"),
         "603 flashlight intent arabic kept");
        ok(Net.flashlightQueryToArabic(
         "فيروز كشافات",
         Logic.queryToArabic("فيروز كشافات"))
         .contains("كشافات"),
         "603 flashlight intent arabic plural kept");
        String handAr = Net.familyQueryToArabic(
         "فيروز مصباح يدوي",
         Logic.queryToArabic("فيروز مصباح يدوي"));
        ok(handAr.contains("مصباح يدوي"),
         "603 flashlight intent hand kept " + handAr);
        String lampAr = Net.familyQueryToArabic(
         "fairuz lamp",
         Logic.queryToArabic("fairuz lamp"));
        ok(lampAr.contains("مصباح")
         && !lampAr.contains("كشاف"),
         "603 lamp intent not flashlight " + lampAr);
        String lampHe = Net.familyQueryToArabic(
         "פיירוז מנורה",
         Logic.queryToArabic("פיירוז מנורה"));
        ok(lampHe.contains("مصباح")
         && !lampHe.contains("كشاف"),
         "603 lamp he intent not flashlight " + lampHe);
        // שתי משפחות בכוונה אחת, כולל מנורה/נרות,
        // בלי למחוק صورة של משפחה אחרת
        String twoFam = Net.familyQueryToArabic(
         "fairuz flashlight lamp",
         Logic.queryToArabic("fairuz flashlight lamp"));
        ok(twoFam.contains("كشاف")
         && twoFam.contains("مصباح"),
         "603 flashlight intent two families "
         + twoFam);
        String twoFamHe = Net.familyQueryToArabic(
         "פיירוז מנורה פנסים",
         Logic.queryToArabic("פיירוז מנורה פנסים"));
        ok(twoFamHe.contains("مصباح")
         && twoFamHe.contains("كشافات"),
         "603 flashlight intent two families he "
         + twoFamHe);
        String twoCandle = Net.familyQueryToArabic(
         "fairuz flashlight candles",
         Logic.queryToArabic(
          "fairuz flashlight candles"));
        ok(twoCandle.contains("كشاف")
         && twoCandle.contains("شموع"),
         "603 flashlight intent candle " + twoCandle);
        String photoOther = Net.familyQueryToArabic(
         "fairuz chain photo flashlight",
         Logic.queryToArabic(
          "fairuz chain photo flashlight"));
        ok(photoOther.contains("صورة سلسلة")
         && photoOther.contains("كشاف"),
         "603 flashlight intent chain photo kept "
         + photoOther);
        String photoOther2 = Net.familyQueryToArabic(
         "fairuz flashlight photo chain",
         Logic.queryToArabic(
          "fairuz flashlight photo chain"));
        ok(photoOther2.contains("صورة كشاف")
         && photoOther2.contains("سلسلة"),
         "603 flashlight intent flashlight photo kept "
         + photoOther2);
        // צירוף־שיר אינו כוונת פנס מסחרי,
        // ומנורה אינה פנס בכוונה
        String songAr = Net.familyQueryToArabic(
         "fairuz flashlight song",
         Logic.queryToArabic("fairuz flashlight song"));
        ok(songAr.contains("أغنية الكشاف"),
         "603 flashlight intent song kept " + songAr);
        String torchSongAr = Net.familyQueryToArabic(
         "fairuz torch song",
         Logic.queryToArabic("fairuz torch song"));
        ok(torchSongAr.contains("أغنية الشعلة")
         && !torchSongAr.contains("كشاف"),
         "603 torch song intent kept " + torchSongAr);
        String songHe = Net.familyQueryToArabic(
         "פיירוז אור הפנס",
         Logic.queryToArabic("פיירוז אור הפנס"));
        ok(songHe.contains("ضوء الكشاف"),
         "603 flashlight intent song he kept " + songHe);
        String lapidHe = Net.familyQueryToArabic(
         "פיירוז לפיד",
         Logic.queryToArabic("פיירוז לפיד"));
        ok(lapidHe.contains("شعلة")
         && !lapidHe.contains("كشاف"),
         "603 lapid intent kept " + lapidHe);

        // עוברים: שיר אמיתי, פריד חכאית גרמי,
        // אקפלה, שמע־בלבד, radio edit, קרדיט־עיצוב,
        // מילה־בשיר
        String[] keep = {"فيروز نسم علينا الهوى",
         "فيروز نسم علينا الهوى بدون موسيقى",
         "فيروز صوت فقط", "Fairuz radio edit",
         "Fairuz a cappella", "פיירוז אקפלה",
         "فيروز نسم علينا الهوى تصميم الكشاف",
         "Fairuz flashlight design",
         "Fairuz flashlights design",
         "פיירוז עיצוב פנסים", "פיירוז עיצוב פנס",
         "فيروز ضوء الكشاف", "فيروز نور الكشاف",
         "Fairuz flashlight song",
         "Fairuz torch song", "Fairuz torch singer",
         "Fairuz carry the torch",
         "Fairuz passing the torch",
         "Fairuz Olympic torch",
         "פיירוז אור הפנס", "פיירוז לאור הפנס",
         "פיירוז לפיד", "فيروز شعلة",
         "فيروز كشافي", "فيروز كشافها",
         "فيروز كالكشاف",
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
            ok(!Net.flashlightNoiseHit(k, "פיירוז"),
             "603 flashlight keep noise " + k);
            eq(gate(k, "فيروز", "פיירוז"),
             Arrays.asList(k),
             "603 flashlight keep gate " + k);
        }
        eq(gate("فريد الأطرش حكاية غرامي",
         "فريد الأطرش", "פריד אל־אטרש"),
         Arrays.asList("فريد الأطرش حكاية غرامي"),
         "603 flashlight farid gate kept");
        eq(Net.flashlightCleanSuggestions(Arrays.asList(
         "Fairuz flashlight design",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("Fairuz flashlight design",
          "فيروز نسم علينا الهوى"),
         "603 flashlight credit suggestion kept");
        eq(Net.flashlightCleanSuggestions(Arrays.asList(
         "Fairuz flashlight song",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("Fairuz flashlight song",
          "فيروز نسم علينا الهوى"),
         "603 flashlight song suggestion kept");
        eq(Net.flashlightCleanSuggestions(Arrays.asList(
         "Fairuz torch song",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("Fairuz torch song",
          "فيروز نسم علينا الهوى"),
         "603 torch song suggestion kept");

        // מילה־בשיר בשאילתה לא מצילה פנס מסחרי,
        // אבל שיר צירוף־השיר עצמו עובר בשאילתה
        // שלו, וצורה חשופה כן בקשה
        eq(gateExplicit("فيروز كشاف",
         "فيروز ضوء الكشاف"),
         Collections.emptyList(),
         "603 flashlight song query no rescue ar");
        eq(gateExplicit("Fairuz flashlight",
         "fairuz flashlight song"),
         Collections.emptyList(),
         "603 flashlight song query no rescue latin");
        eq(gateExplicit("Fairuz torch",
         "fairuz torch song"),
         Collections.emptyList(),
         "603 torch song query no rescue latin");
        eq(gateExplicit("פיירוז פנסים",
         "פיירוז אור הפנס"),
         Collections.emptyList(),
         "603 flashlight song query no rescue he");
        eq(gateExplicit("فيروز ضوء الكشاف",
         "فيروز ضوء الكشاف"),
         Arrays.asList("فيروز ضوء الكشاف"),
         "603 flashlight song query own song ar");
        eq(gateExplicit("Fairuz flashlight song",
         "fairuz flashlight song"),
         Arrays.asList("Fairuz flashlight song"),
         "603 flashlight song query own song latin");
        eq(gateExplicit("Fairuz torch song",
         "fairuz torch song"),
         Arrays.asList("Fairuz torch song"),
         "603 torch song query own song latin");
        eq(gateExplicit("פיירוז אור הפנס",
         "פיירוז אור הפנס"),
         Arrays.asList("פיירוז אור הפנס"),
         "603 flashlight song query own song he");
        ok(!Net.flashlightExplicitQuery(
         "فيروز ضوء الكشاف"),
         "603 flashlight song not explicit ar");
        ok(!Net.flashlightExplicitQuery(
         "fairuz flashlight song"),
         "603 flashlight song not explicit latin");
        ok(!Net.flashlightExplicitQuery(
         "fairuz torch song"),
         "603 torch song not explicit latin");
        ok(!Net.flashlightExplicitQuery(
         "פיירוז אור הפנס"),
         "603 flashlight song not explicit he");
        ok(!Net.flashlightExplicitQuery("פיירוז לפיד"),
         "603 lapid not explicit he");
        ok(!Net.flashlightExplicitQuery("فيروز كشافي"),
         "603 flashlight possessive not explicit");
        ok(Net.flashlightExplicitQuery("فيروز كشاف"),
         "603 flashlight bare ar explicit");
        ok(Net.flashlightExplicitQuery("فيروز كشافات"),
         "603 flashlight bare ar plural explicit");
        ok(Net.flashlightExplicitQuery(
         "فيروز مصباح يدوي"),
         "603 flashlight hand ar explicit");
        ok(Net.flashlightExplicitQuery("פיירוז פנסים"),
         "603 flashlight bare he explicit");
        ok(Net.flashlightExplicitQuery("פיירוז בפנסים"),
         "603 flashlight prefixed he explicit");
        ok(Net.flashlightExplicitQuery(
         "fairuz flashlight"),
         "603 flashlight bare latin explicit");
        ok(Net.flashlightExplicitQuery(
         "fairuz flashlights"),
         "603 flashlight bare latin plural explicit");
        ok(Net.flashlightExplicitQuery("fairuz torch"),
         "603 torch bare latin explicit");
        ok(!Net.lampExplicitQuery("فيروز مصباح يدوي"),
         "603 hand lamp not lamp explicit");
        ok(!Net.flashlightExplicitQuery("فيروز مصباح"),
         "603 lamp not flashlight explicit");
        ok(Net.lampExplicitQuery("فيروز مصباح"),
         "603 lamp bare ar explicit");

        // פנסים אינם גרסה קצרה, גם פנס קצר כמוצר
        String[] notShort = {"Fairuz flashlight",
         "Fairuz flashlights",
         "Fairuz short flashlight",
         "Fairuz short flashlights",
         "Fairuz short torch",
         "فيروز كشاف", "فيروز كشاف قصير",
         "فيروز كشافات قصيرة",
         "فيروز مصباح يدوي قصير",
         "פיירוז פנס", "פיירוז פנס קצר",
         "פיירוז פנסים קצרים",
         "פיירוז פנס יד קצר"};
        for (String t : notShort) {
            ok(!Logic.hasShortVersionMarker(song(t)),
             "603 flashlight not short marker " + t);
        }
        ok(!Logic.wantsShortVersionQuery(
         "fairuz flashlight"),
         "603 flashlight not short query");
        ok(!Logic.wantsShortVersionQuery("פיירוז פנסים"),
         "603 flashlight not short query he");
        ok(!Logic.wantsShortVersionQuery(
         "فيروز مصباح يدوي"),
         "603 hand lamp not short query ar");
        return count;
    }
}
