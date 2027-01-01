package com.shirarabic.app;
import java.util.*;
// Search tests 60.1 (search only, no version bump):
// candlesticks (شمعدان/شمعدانات/الشمعدان/صورة
// شمعدان/حامل الشموع, candlestick/candlesticks/
// candleholder/candle holder/candlestick photo,
// פמוט/פמוטים/בפמוטים/הפמוטים/פמוטי שבת/תמונת
// פמוט) on the singer's name, closed uniformly in
// Net (gate/suggestions/albums/artist page) in
// every script, as a family separate from all 20
// previous families up to candles and from
// perfume/fashion/sunglasses siblings: a
// candlestick request does not rescue candles/
// magnets/makeup/umbrella/jewelry/perfume etc. or
// vice versa, and a request for two families keeps
// both. Song words stay: صانع الشمعدان/
// candlestick maker/יצרן פמוטים, شمعداني/
// شمعدانها, كالشمعدان; bare شمعدان/candlestick/
// פמוט are the commercial forms.
public final class Test601Search {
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
        for (Song s : Net.candlestickArabicOnly(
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
        // פמוטים על שם הזמר נדחים בכל כתב, כולל
        // תחיליות מחוברות, סמיכות شمعدان فيروز/
        // شمعدان فضة/פמוטי שבת וצורת صورة شمعدان/
        // תמונת פמוט
        String[] noise = {"فيروز شمعدان",
         "فيروز الشمعدان", "شمعدان فيروز",
         "فيروز شمعدانات", "فيروز الشمعدانات",
         "فيروز صورة شمعدان", "فيروز صور شمعدان",
         "فيروز صورة الشمعدان",
         "فيروز صورة شمعدانات",
         "فيروز بالشمعدان", "فيروز والشمعدانات",
         "فيروز للشمعدان", "فيروز بالشمعدانات",
         "فيروز شمعدان فضة", "فيروز حامل الشموع",
         "فيروز حاملات الشموع",
         "فيروز صورة حامل الشموع",
         "Fairuz candlestick", "Fairuz candlesticks",
         "Fairuz candleholder",
         "Fairuz candleholders",
         "Fairuz candle holder",
         "Fairuz candle holders",
         "Fairuz candle stick",
         "Fairuz candle sticks",
         "Fairuz candlestick photo",
         "Fairuz candlesticks photo",
         "Fairuz silver candlesticks",
         "פיירוז פמוט", "פיירוז פמוטים",
         "פיירוז בפמוטים", "פיירוז הפמוטים",
         "פיירוז לפמוט", "פיירוז והפמוטים",
         "פיירוז ובהפמוטים", "פיירוז פמוטי שבת",
         "פיירוז פמוטי כסף",
         "פיירוז תמונת פמוט", "פיירוז תמונות פמוטים",
         "פיירוז תמונת הפמוטים"};
        for (String t : noise) {
            ok(Net.candlestickNoiseHit(t, "פיירוז"),
             "601 candlestick noise " + t);
            ok(Net.candlestickPlaylistNoise(t, "פיירוז"),
             "601 candlestick album " + t);
            eq(gate(t, "فيروز", "פיירוז"),
             Collections.emptyList(),
             "601 candlestick gate " + t);
        }
        eq(Net.candlestickCleanSuggestions(Arrays.asList(
         "فيروز شمعدان", "Fairuz candlesticks",
         "פיירוז פמוטים", "فيروز نسم علينا الهوى"),
         "פיירוז"),
         Arrays.asList("فيروز نسم علينا الهوى"),
         "601 candlestick suggestions");
        ok(Net.candlestickAwareScore(
         song("Fairuz candlestick"),
         "فيروز", "פיירוז") == -100,
         "601 candlestick score noise");
        ok(Net.candlestickAwareScore(
         song("Fairuz candlestick"),
         "فيروز شمعدان", "fairuz candlestick") != -100,
         "601 candlestick score explicit kept");
        ok(!Net.candlestickPlaylistBelongs(
         "ألبوم فيروز شمعدان", "", "فيروز", "פיירוז",
         false), "601 candlestick artist album ar");
        ok(!Net.candlestickPlaylistBelongs(
         "אלבום פיירוז פמוטים", "", "فيروز", "פיירוז",
         false), "601 candlestick artist album he");
        ok(!Net.candlestickPlaylistBelongs(
         "Fairuz candlestick album", "", "فيروز",
         "פיירוז", false),
         "601 candlestick artist album latin");
        ok(!Net.candlestickPlaylistBelongs(
         "ألبوم فيروز صورة شمعدان", "", "فيروز",
         "פיירוז", false),
         "601 candlestick artist album photo");
        ok(Net.candlestickPlaylistBelongs(
         "ألبوم فيروز شمعدان", "", "فيروز", "פיירוז",
         true),
         "601 candlestick artist album explicit kept");
        ok(Net.candlestickPlaylistBelongs(
         "אלבום פיירוז פמוטים", "", "فيروز", "פיירוז",
         true),
         "601 candlestick artist album he explicit kept");
        ok(Net.candlestickPlaylistBelongs(
         "ألبوم فيروز نسم علينا الهوى", "", "فيروز",
         "פיירוז", false),
         "601 candlestick artist album real kept");
        ok(Net.candlestickPlaylistBelongs(
         "ألبوم فيروز نسم تصميم الشمعدان", "",
         "فيروز", "פיירוז", false),
         "601 candlestick artist album credit kept");
        ok(Net.candlestickPlaylistBelongs(
         "אלבום פיירוז נסם עיצוב פמוטים", "",
         "فيروز", "פיירוז", false),
         "601 candlestick artist album he credit kept");
        ok(!Net.candlestickPlaylistNoise(
         "ألبوم فيروز نسم تصميم الشمعدان", "فيروز"),
         "601 candlestick album credit not noise");

        // בקשה מפורשת בכל כתב נשמרת בין־כתבית, וגם
        // בין יחיד לרבים באותה משפחה
        String[][] explicit = {
         {"فيروز شمعدان", "fairuz candlestick"},
         {"Fairuz candlesticks", "פיירוז פמוטים"},
         {"פיירוז פמוט", "فيروز شمعدان"},
         {"فيروز شمعدانات", "פיירוז בפמוטים"},
         {"فيروز صورة شمعدان", "fairuz candlestick"},
         {"Fairuz candlestick photo",
          "פיירוז תמונות פמוטים"},
         {"פיירוז בפמוטים", "fairuz candlesticks"},
         {"شمعدان فيروز", "fairuz candlestick"},
         {"פיירוז הפמוטים", "fairuz candlestick"},
         {"Fairuz candlestick", "פיירוז פמוטים"},
         {"فيروز شمعدان", "fairuz candlesticks"},
         {"פיירוז פמוטים", "فيروز شمعدان"},
         {"فيروز حامل الشموع", "fairuz candlestick"},
         {"فيروز حاملات الشموع", "fairuz candlesticks"},
         {"Fairuz candle holder", "פיירוז פמוטים"},
         {"Fairuz candle sticks", "فيروز شمعدانات"},
         {"פיירוז פמוטי שבת", "fairuz candlesticks"}};
        for (String[] e : explicit) {
            ok(!Net.candlestickNoiseHit(e[0], e[1]),
             "601 candlestick explicit noise " + e[0]
             + " <- " + e[1]);
            eq(gateExplicit(e[0], e[1]),
             Arrays.asList(e[0]),
             "601 candlestick explicit gate " + e[0]
             + " <- " + e[1]);
        }
        eq(Net.candlestickCleanSuggestions(Arrays.asList(
         "فيروز صورة شمعدان", "فيروز نسم علينا الهوى"),
         "fairuz candlestick"),
         Arrays.asList("فيروز صورة شمعدان",
          "فيروز نسم علينا الهوى"),
         "601 candlestick explicit suggestions kept");
        // הצעות כשהקורא שלח רק שאילתה מומרת ישנה
        // (candlestick→كاندليستيكك, פמוטים→فموطيم,
        // בפמוטים→بفموطيم, candle holder→شمعة
        // هولدير); צירוף־שיר מומר (كاندليستيكك
        // ماكير/يصرن فموطيم) אינו מציל פמוטים
        String[][] converted = {
         {"فيروز شمعدان", "فيروز كاندليستيكك"},
         {"Fairuz candlesticks",
          "فيروز كاندليستيككس"},
         {"فيروز شمعدانات", "فيروز فموطيم"},
         {"פיירוז פמוטים", "فيروز بفموطيم"},
         {"Fairuz candlestick", "فيروز فموط"},
         {"فيروز صورة شمعدان", "فيروز كاندليستيكك"},
         {"Fairuz candle holder",
          "فيروز شمعة هولدير"}};
        for (String[] e : converted) {
            eq(Net.candlestickCleanSuggestions(
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"),
             "601 candlestick converted sugg " + e[0]
             + " <- " + e[1]);
        }
        String[][] convertedSong = {
         {"فيروز شمعدان", "فيروز كاندليستيكك ماكير"},
         {"Fairuz candlestick", "فيروز يصرن فموطيم"},
         {"פיירוז פמוטים", "فيروز صانع الشمعدان"}};
        for (String[] e : convertedSong) {
            eq(Net.candlestickCleanSuggestions(
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList("فيروز نسم علينا الهوى"),
             "601 candlestick converted song sugg "
             + e[0] + " <- " + e[1]);
        }
        ok(!Net.candlestickPlaylistNoise(
         "ألبوم فيروز صورة شمعدان",
         "fairuz candlestick"),
         "601 candlestick explicit album kept");
        // בקשה מפורשת לשתי משפחות שומרת את שתיהן,
        // כולל נרות/מגנטים/איפור/מטרייה/سلسلة/
        // مجوهرات וחלקי־התכשיטים, וגם לבושם/אופנה
        String[] otherFamily = {"candle", "candles",
         "magnet", "magnets", "makeup", "lipstick",
         "umbrella", "parasol",
         "chain", "jewelry", "earrings", "necklace",
         "bracelet", "ring", "wallets", "ties",
         "belts", "socks", "gloves", "scarf", "coat",
         "pants", "dress", "shirt", "hat", "watch",
         "handbag", "shoes"};
        for (String f : otherFamily) {
            String q = "fairuz candlestick " + f;
            eq(gate("Fairuz candlestick " + f,
             Net.familyQueryToArabic(q,
              Logic.queryToArabic(q)), q),
             Arrays.asList("Fairuz candlestick " + f),
             "601 candlestick+" + f
             + " explicit both kept");
        }
        eq(gateExplicit("פיירוז פמוטים נרות",
         "פיירוז פמוטים נרות"),
         Arrays.asList("פיירוז פמוטים נרות"),
         "601 candlestick+candle he explicit both kept");
        eq(gateExplicit("פיירוז פמוט איפור",
         "פיירוז פמוט איפור"),
         Arrays.asList("פיירוז פמוט איפור"),
         "601 candlestick+makeup he explicit both kept");
        eq(gateExplicit("Fairuz candlestick perfume",
         "fairuz candlestick perfume"),
         Arrays.asList("Fairuz candlestick perfume"),
         "601 candlestick+perfume explicit both kept");
        eq(gateExplicit("Fairuz candlestick fashion",
         "fairuz candlestick fashion"),
         Arrays.asList("Fairuz candlestick fashion"),
         "601 candlestick+fashion explicit both kept");

        // לא מצילה רעש אחר ולהפך, כולל נרות/
        // מגנטים/איפור/בושם/אופנה/תכשיטים/
        // משקפי־שמש וכל המשפחות, אחים ומילות־שיר
        String[][] other = {
         {"فيروز شمعة", "fairuz candlestick"},
         {"Fairuz candlestick", "fairuz candle"},
         {"פיירוז נרות", "פיירוז פמוטים"},
         {"פיירוז פמוטים", "פיירוז נרות"},
         {"فيروز مغناطيس", "fairuz candlestick"},
         {"Fairuz candlestick", "fairuz magnet"},
         {"פיירוז מגנטים", "פיירוז פמוטים"},
         {"פיירוז פמוטים", "פיירוז מגנטים"},
         {"فيروز مكياج", "fairuz candlestick"},
         {"Fairuz candlestick", "fairuz makeup"},
         {"فيروز عطر", "fairuz candlestick"},
         {"Fairuz candlestick", "fairuz perfume"},
         {"فيروز أزياء", "fairuz candlesticks"},
         {"Fairuz candlesticks", "fairuz fashion"},
         {"פיירוז בושם", "פיירוז פמוטים"},
         {"פיירוז פמוטים", "פיירוז אופנה"},
         {"פיירוז איפור", "פיירוז פמוט"},
         {"فيروز نظارات شمسية", "fairuz candlestick"},
         {"Fairuz candlestick", "fairuz sunglasses"},
         {"פיירוז משקפי שמש", "פיירוז פמוטים"},
         {"فيروز ملصقات", "fairuz candlestick"},
         {"Fairuz candlestick", "fairuz sticker"},
         {"Fairuz wallpaper", "fairuz candlesticks"},
         {"Fairuz candlesticks", "fairuz wallpaper"},
         {"فيروز صور", "fairuz candlestick"},
         {"Fairuz candlestick", "fairuz photos"},
         {"فيروز صورة شمعدان", "فيروز صور"},
         {"Fairuz design", "fairuz candlestick design"},
         {"فيروز تصميم", "فيروز تصميم الشمعدان"},
         {"פיירוז עיצוב", "פיירוז עיצוב פמוטים"},
         {"فيروز شمعدان مقابلة", "fairuz candlestick"},
         {"Fairuz candlestick", "fairuz interview"},
         {"فيروز شمعدان ملصقات", "fairuz candlestick"},
         {"فيروز مظلة", "fairuz candlestick"},
         {"Fairuz candlestick", "fairuz umbrella"},
         {"فيروز سلسلة", "fairuz candlestick"},
         {"Fairuz candlestick", "fairuz chain"},
         {"فيروز مجوهرات", "fairuz candlesticks"},
         {"Fairuz candlesticks", "fairuz jewelry"},
         {"فيروز أقراط", "fairuz candlestick"},
         {"Fairuz candlestick", "fairuz earrings"},
         {"فيروز أحذية", "fairuz candlestick"},
         {"Fairuz candlestick", "fairuz shoes"},
         {"فيروز حقائب", "fairuz candlesticks"},
         {"Fairuz candlesticks", "fairuz handbag"},
         {"فيروز ساعات", "fairuz candlestick"},
         {"Fairuz candlestick", "fairuz watch"},
         {"فيروز قبعات", "fairuz candlesticks"},
         {"Fairuz candlesticks", "fairuz hat"},
         {"فيروز قميص", "fairuz candlestick"},
         {"Fairuz candlestick", "fairuz shirt"},
         {"فيروز فستان", "fairuz candlesticks"},
         {"Fairuz candlesticks", "fairuz dress"},
         {"فيروز بناطيل", "fairuz candlestick"},
         {"Fairuz candlestick", "fairuz pants"},
         {"فيروز معاطف", "fairuz candlesticks"},
         {"Fairuz candlesticks", "fairuz coat"},
         {"فيروز أوشحة", "fairuz candlestick"},
         {"Fairuz candlestick", "fairuz scarf"},
         {"فيروز قفازات", "fairuz candlesticks"},
         {"Fairuz candlesticks", "fairuz gloves"},
         {"فيروز جوارب", "fairuz candlestick"},
         {"Fairuz candlestick", "fairuz socks"},
         {"فيروز أحزمة", "fairuz candlesticks"},
         {"Fairuz candlesticks", "fairuz belts"},
         {"فيروز ربطات عنق", "fairuz candlestick"},
         {"Fairuz candlestick", "fairuz ties"},
         {"فيروز محافظ", "fairuz candlesticks"},
         {"Fairuz candlesticks", "fairuz wallets"},
         {"פיירוז נעליים", "פיירוז פמוטים"},
         {"פיירוז פמוטים", "פיירוז תיקים"},
         {"פיירוז פמוטים", "פיירוז שעונים"},
         {"פיירוז פמוט", "פיירוז כובעים"},
         {"פיירוז חולצות", "פיירוז פמוט"},
         {"פיירוז פמוט", "פיירוז שמלות"},
         {"פיירוז מכנסיים", "פיירוז פמוטים"},
         {"פיירוז פמוטים", "פיירוז מעילים"},
         {"פיירוז צעיפים", "פיירוז פמוט"},
         {"פיירוז פמוט", "פיירוז כפפות"},
         {"פיירוז גרביים", "פיירוז פמוטים"},
         {"פיירוז פמוטים", "פיירוז חגורות"},
         {"פיירוז עניבות", "פיירוז פמוט"},
         {"פיירוז פמוט", "פיירוז ארנקים"},
         {"פיירוז מטרייה", "פיירוז פמוטים"},
         {"פיירוז פמוטים", "פיירוז תכשיטים"},
         {"פיירוז חולייה", "פיירוז פמוט"},
         {"פיירוז איפור", "פיירוז פמוטים"}};
        for (String[] e : other) {
            eq(gateExplicit(e[0], e[1]),
             Collections.emptyList(),
             "601 candlestick other gate " + e[0]
             + " <- " + e[1]);
            eq(Net.candlestickCleanSuggestions(
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList("فيروز نسم علينا الهوى"),
             "601 candlestick other sugg " + e[0]
             + " <- " + e[1]);
        }

        // כוונות בלי ערבית מזויפת, לכל צורה בנפרד
        String[][] intent = {
         {"fairuz candlestick", "شمعدان",
          "كاندليستيكك"},
         {"fairuz candlesticks", "شمعدانات",
          "كاندليستيككس"},
         {"fairuz candleholder", "شمعدان",
          "كاندليهولدير"},
         {"fairuz candleholders", "شمعدانات",
          "كاندليهولديرس"},
         {"fairuz candle holder", "شمعدان",
          "هولدير"},
         {"fairuz candle holders", "شمعدانات",
          "هولديرس"},
         {"פיירוז פמוט", "شمعدان", "فموط"},
         {"פיירוז פמוטים", "شمعدانات", "فموطيم"},
         {"פיירוז בפמוטים", "شمعدانات", "فموطيم"},
         {"פיירוז הפמוטים", "شمعدانات", "فموطيم"},
         {"fairuz candlestick photo", "صورة شمعدان",
          "كاندليستيكك"},
         {"fairuz candlesticks photo",
          "صورة شمعدانات", "كاندليستيككس"},
         {"פיירוז תמונת פמוט", "صورة شمعدان",
          "فموط"},
         {"פיירוז תמונת פמוטים", "صورة شمعدانات",
          "فموطيم"},
         {"fairuz candlestick design",
          "تصميم الشمعدان", "كاندليستيكك"},
         {"fairuz candlesticks design",
          "تصميم الشمعدانات", "كاندليستيككس"},
         {"פיירוז עיצוב פמוט", "تصميم الشمعدان",
          "فموط"},
         {"פיירוז עיצוב פמוטים", "تصميم الشمعدانات",
          "فموطيم"}};
        for (String[] e : intent) {
            String got = Net.candlestickQueryToArabic(
             e[0], Logic.queryToArabic(e[0]));
            ok(got.contains(e[1]),
             "601 candlestick intent " + e[0]
             + " -> " + got);
            ok(!got.contains(e[2]),
             "601 candlestick intent no fake " + e[0]
             + " -> " + got);
            String fam = Net.familyQueryToArabic(
             e[0], Logic.queryToArabic(e[0]));
            ok(fam.contains(e[1]) && !fam.contains(e[2]),
             "601 candlestick family intent " + e[0]
             + " -> " + fam);
        }
        ok(Net.candlestickQueryToArabic("فيروز شمعدان",
         Logic.queryToArabic("فيروز شمعدان"))
         .contains("شمعدان"),
         "601 candlestick intent arabic kept");
        ok(Net.candlestickQueryToArabic(
         "فيروز شمعدانات",
         Logic.queryToArabic("فيروز شمعدانات"))
         .contains("شمعدانات"),
         "601 candlestick intent arabic plural kept");
        String holderAr = Net.familyQueryToArabic(
         "فيروز حامل الشموع",
         Logic.queryToArabic("فيروز حامل الشموع"));
        ok(holderAr.contains("شمعدان")
         && !holderAr.contains("شموع"),
         "601 candlestick intent holder ar " + holderAr);
        // שתי משפחות בכוונה אחת, כולל נרות/חולייה,
        // בלי למחוק صورة של משפחה אחרת
        String twoFam = Net.familyQueryToArabic(
         "fairuz candle candlestick",
         Logic.queryToArabic("fairuz candle candlestick"));
        ok(twoFam.contains("شمعة")
         && twoFam.contains("شمعدان"),
         "601 candlestick intent two families "
         + twoFam);
        String twoFamHe = Net.familyQueryToArabic(
         "פיירוז חולייה פמוטים",
         Logic.queryToArabic("פיירוז חולייה פמוטים"));
        ok(twoFamHe.contains("سلسلة")
         && twoFamHe.contains("شمعدانات"),
         "601 candlestick intent two families he "
         + twoFamHe);
        String photoOther = Net.familyQueryToArabic(
         "fairuz chain photo candlestick",
         Logic.queryToArabic(
          "fairuz chain photo candlestick"));
        ok(photoOther.contains("صورة سلسلة")
         && photoOther.contains("شمعدان"),
         "601 candlestick intent chain photo kept "
         + photoOther);
        String photoOther2 = Net.familyQueryToArabic(
         "fairuz candlestick photo chain",
         Logic.queryToArabic(
          "fairuz candlestick photo chain"));
        ok(photoOther2.contains("صورة شمعدان")
         && photoOther2.contains("سلسلة"),
         "601 candlestick intent candlestick photo kept "
         + photoOther2);
        // צירוף־שיר אינו כוונת פמוטים מסחריים,
        // ומשקפי־שמש אינם פמוטים בכוונה
        String maker = Net.familyQueryToArabic(
         "fairuz candlestick maker",
         Logic.queryToArabic("fairuz candlestick maker"));
        ok(maker.contains("صانع الشمعدان"),
         "601 candlestick intent maker kept " + maker);
        String makerHe = Net.familyQueryToArabic(
         "פיירוז יצרן פמוטים",
         Logic.queryToArabic("פיירוז יצרן פמוטים"));
        ok(makerHe.contains("صانع الشمعدانات"),
         "601 candlestick intent maker he kept "
         + makerHe);
        String sunGl = Net.familyQueryToArabic(
         "fairuz sunglasses",
         Logic.queryToArabic("fairuz sunglasses"));
        ok(sunGl.contains("نظارات شمسية"),
         "601 candlestick intent sunglasses kept "
         + sunGl);

        // עוברים: שיר אמיתי, פריד חכאית גרמי,
        // אקפלה, שמע־בלבד, radio edit, קרדיט־עיצוב,
        // מילה־בשיר
        String[] keep = {"فيروز نسم علينا الهوى",
         "فيروز نسم علينا الهوى بدون موسيقى",
         "فيروز صوت فقط", "Fairuz radio edit",
         "Fairuz a cappella", "פיירוז אקפלה",
         "فيروز نسم علينا الهوى تصميم الشمعدان",
         "Fairuz candlestick design",
         "Fairuz candlesticks design",
         "פיירוז עיצוב פמוטים", "פיירוז עיצוב פמוט",
         "فيروز صانع الشمعدان",
         "Fairuz candlestick maker",
         "פיירוז יצרן פמוטים",
         "فيروز شمعداني", "فيروز شمعدانها",
         "فيروز كالشمعدان",
         "فيروز ضوء الشمعة", "Fairuz candlelight",
         "פיירוז לאור הנרות", "فيروز شمع العسل",
         "פיירוז נרי",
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
            ok(!Net.candlestickNoiseHit(k, "פיירוז"),
             "601 candlestick keep noise " + k);
            eq(gate(k, "فيروز", "פיירוז"),
             Arrays.asList(k),
             "601 candlestick keep gate " + k);
        }
        eq(gate("فريد الأطرش حكاية غرامي",
         "فريد الأطرش", "פריד אל־אטרש"),
         Arrays.asList("فريد الأطرش حكاية غرامي"),
         "601 candlestick farid gate kept");
        eq(Net.candlestickCleanSuggestions(Arrays.asList(
         "Fairuz candlestick design",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("Fairuz candlestick design",
          "فيروز نسم علينا الهوى"),
         "601 candlestick credit suggestion kept");
        eq(Net.candlestickCleanSuggestions(Arrays.asList(
         "Fairuz candlestick maker",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("Fairuz candlestick maker",
          "فيروز نسم علينا الهوى"),
         "601 candlestick song suggestion kept");

        // מילה־בשיר בשאילתה לא מצילה פמוט מסחרי,
        // אבל שיר צירוף־השיר עצמו עובר בשאילתה שלו,
        // וצורה חשופה כן בקשה מפורשת
        eq(gateExplicit("فيروز شمعدان",
         "فيروز صانع الشمعدان"),
         Collections.emptyList(),
         "601 candlestick song query no rescue ar");
        eq(gateExplicit("Fairuz candlestick",
         "fairuz candlestick maker"),
         Collections.emptyList(),
         "601 candlestick song query no rescue latin");
        eq(gateExplicit("פיירוז פמוטים",
         "פיירוז יצרן פמוטים"),
         Collections.emptyList(),
         "601 candlestick song query no rescue he");
        eq(gateExplicit("فيروز صانع الشمعدان",
         "فيروز صانع الشمعدان"),
         Arrays.asList("فيروز صانع الشمعدان"),
         "601 candlestick song query own song ar");
        eq(gateExplicit("Fairuz candlestick maker",
         "fairuz candlestick maker"),
         Arrays.asList("Fairuz candlestick maker"),
         "601 candlestick song query own song latin");
        ok(!Net.candlestickExplicitQuery(
         "فيروز صانع الشمعدان"),
         "601 candlestick maker not explicit ar");
        ok(!Net.candlestickExplicitQuery(
         "fairuz candlestick maker"),
         "601 candlestick maker not explicit latin");
        ok(!Net.candlestickExplicitQuery(
         "פיירוז יצרן פמוטים"),
         "601 candlestick maker not explicit he");
        ok(!Net.candlestickExplicitQuery(
         "فيروز شمعداني"),
         "601 candlestick possessive not explicit");
        ok(Net.candlestickExplicitQuery("فيروز شمعدان"),
         "601 candlestick bare ar explicit");
        ok(Net.candlestickExplicitQuery(
         "فيروز شمعدانات"),
         "601 candlestick bare ar plural explicit");
        ok(Net.candlestickExplicitQuery("פיירוז פמוטים"),
         "601 candlestick bare he explicit");
        ok(Net.candlestickExplicitQuery(
         "פיירוז בפמוטים"),
         "601 candlestick prefixed he explicit");
        ok(Net.candlestickExplicitQuery(
         "fairuz candlestick"),
         "601 candlestick bare latin explicit");
        ok(Net.candlestickExplicitQuery(
         "fairuz candlesticks"),
         "601 candlestick bare latin plural explicit");
        ok(Net.candlestickExplicitQuery(
         "fairuz candle holder"),
         "601 candlestick holder explicit");

        // פמוטים אינם גרסה קצרה, גם פמוט קצר כמוצר
        String[] notShort = {"Fairuz candlestick",
         "Fairuz candlesticks",
         "Fairuz short candlestick",
         "Fairuz short candlesticks",
         "Fairuz short candleholder",
         "فيروز شمعدان", "فيروز شمعدان قصير",
         "فيروز شمعدانات قصيرة",
         "פיירוז פמוט", "פיירוז פמוט קצר",
         "פיירוז פמוטים קצרים"};
        for (String t : notShort) {
            ok(!Logic.hasShortVersionMarker(song(t)),
             "601 candlestick not short marker " + t);
        }
        ok(!Logic.wantsShortVersionQuery(
         "fairuz candlestick"),
         "601 candlestick not short query");
        ok(!Logic.wantsShortVersionQuery("פיירוז פמוטים"),
         "601 candlestick not short query he");
        return count;
    }
}
