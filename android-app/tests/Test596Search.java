package com.shirarabic.app;
import java.util.*;
// Search tests 59.6: chain/link (سلسلة/سلاسل/جنزير/
// chain/chains/חולייה/חוליות) and jewelry in general
// (مجوهرات/jewelry/jewellery/תכשיטים/תכשיט) on the
// singer's name, closed uniformly in Net (gate/
// suggestions/albums/artist page) in every script,
// as a family separate from the 59.5 jewelry parts
// (earrings/necklaces/bracelets/rings): a request
// for one does not rescue the other, a request for
// both keeps both. Song/legit phrases stay: سلسلة
// غذائية/جبال/أحداث/مطاعم, food chain/chain
// reaction/chain gang, חוליה בשרשרת/החוליה החלשה;
// bare سلسلة/chain/חולייה/مجوهرات/jewelry/תכשיטים
// are the commercial forms.
public final class Test596Search {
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
        for (Song s : Net.chainJewelryArabicOnly(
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
        // سلسلة/مجوهرات על שם הזמר נדחים בכל כתב, כולל
        // תחיליות מחוברות, סמיכות سلسلة ذهب/مجوهرات
        // فيروز/חוליית זהב/תכשיטי זהב וצורת صورة سلسلة
        String[] noise = {"فيروز سلسلة", "فيروز سلاسل",
         "سلسلة فيروز", "فيروز سلسلة ذهب",
         "فيروز جنزير", "فيروز جنازير", "جنزير فيروز",
         "فيروز مجوهرات", "مجوهرات فيروز",
         "فيروز المجوهرات", "فيروز مجوهرات ذهب",
         "فيروز صورة سلسلة", "فيروز صور سلسلة",
         "فيروز صورة سلاسل", "فيروز صورة مجوهرات",
         "فيروز صور مجوهرات", "فيروز صورة جنزير",
         "فيروز بالسلسلة", "فيروز والسلاسل",
         "فيروز للسلسلة", "فيروز بجنزير",
         "فيروز بالمجوهرات", "فيروز والمجوهرات",
         "فيروز للمجوهرات",
         "Fairuz chain", "Fairuz chains",
         "Fairuz gold chain", "Fairuz jewelry",
         "Fairuz jewellery", "Fairuz chain photo",
         "Fairuz chains photo", "Fairuz jewelry photo",
         "Fairuz jewellery photo",
         "פיירוז חולייה", "פיירוז חוליה",
         "פיירוז חוליות", "פיירוז בחולייה",
         "פיירוז החולייה", "פיירוז לחולייה",
         "פיירוז והחוליות", "פיירוז חוליית זהב",
         "פיירוז תכשיטים", "פיירוז תכשיט",
         "פיירוז בתכשיטים", "פיירוז התכשיטים",
         "פיירוז לתכשיטים", "פיירוז ותכשיטים",
         "פיירוז ובהתכשיטים", "פיירוז תכשיטי זהב",
         "פיירוז תמונת חולייה", "פיירוז תמונות חוליות",
         "פיירוז תמונת תכשיטים",
         "פיירוז תמונות תכשיטים"};
        for (String t : noise) {
            ok(Net.chainJewelryNoiseHit(t, "פיירוז"),
             "chainjewelry noise " + t);
            ok(Net.chainJewelryPlaylistNoise(t, "פיירוז"),
             "chainjewelry album " + t);
            eq(gate(t, "فيروز", "פיירוז"),
             Collections.emptyList(),
             "chainjewelry gate " + t);
        }
        eq(Net.chainJewelryCleanSuggestions(Arrays.asList(
         "فيروز سلسلة", "Fairuz jewelry",
         "פיירוז תכשיטים", "فيروز نسم علينا الهوى"),
         "פיירוז"),
         Arrays.asList("فيروز نسم علينا الهوى"),
         "chainjewelry suggestions");
        ok(Net.chainJewelryAwareScore(song("Fairuz chain"),
         "فيروز", "פיירוז") == -100,
         "chainjewelry score noise");
        ok(Net.chainJewelryAwareScore(song("Fairuz chain"),
         "فيروز سلسلة", "fairuz chain") != -100,
         "chainjewelry score explicit kept");
        ok(!Net.chainJewelryPlaylistBelongs(
         "ألبوم فيروز سلسلة", "", "فيروز", "פיירוז",
         false), "chainjewelry artist album ar");
        ok(!Net.chainJewelryPlaylistBelongs(
         "אלבום פיירוז תכשיטים", "", "فيروز", "פיירוז",
         false), "chainjewelry artist album he");
        ok(!Net.chainJewelryPlaylistBelongs(
         "Fairuz jewelry album", "", "فيروز", "פיירוז",
         false), "chainjewelry artist album latin");
        ok(!Net.chainJewelryPlaylistBelongs(
         "ألبوم فيروز صورة مجوهرات", "", "فيروز",
         "פיירוז", false),
         "chainjewelry artist album photo");
        ok(Net.chainJewelryPlaylistBelongs(
         "ألبوم فيروز سلسلة", "", "فيروز", "פיירוז",
         true), "chainjewelry artist album explicit kept");
        ok(Net.chainJewelryPlaylistBelongs(
         "ألبوم فيروز نسم علينا الهوى", "", "فيروز",
         "פיירוז", false),
         "chainjewelry artist album real kept");
        ok(Net.chainJewelryPlaylistBelongs(
         "ألبوم فيروز نسم تصميم المجوهرات", "", "فيروز",
         "פיירוז", false),
         "chainjewelry artist album credit kept");
        ok(Net.chainJewelryPlaylistBelongs(
         "אלבום פיירוז נסם עיצוב תכשיטים", "", "فيروز",
         "פיירוז", false),
         "chainjewelry artist album he credit kept");
        ok(Net.chainJewelryPlaylistBelongs(
         "ألبوم فيروز سلسلة غذائية", "", "فيروز",
         "פיירוז", false),
         "chainjewelry artist album song phrase kept");
        ok(!Net.chainJewelryPlaylistNoise(
         "ألبوم فيروز نسم تصميم السلسلة", "فيروز"),
         "chainjewelry album credit not noise");

        // בקשה מפורשת בכל כתב נשמרת בין־כתבית, וגם
        // בין שני החלקים באותה משפחה (תכשיטים לבקשת
        // חולייה ולהפך)
        String[][] explicit = {
         {"فيروز سلسلة", "fairuz chain"},
         {"Fairuz jewelry", "פיירוז תכשיטים"},
         {"פיירוז חוליות", "فيروز سلاسل"},
         {"فيروز مجوهرات", "פיירוז תכשיט"},
         {"فيروز صورة سلسلة", "fairuz chain"},
         {"Fairuz jewelry photo", "פיירוז תמונות תכשיטים"},
         {"فيروز جنزير", "פיירוז בחולייה"},
         {"פיירוז חולייה", "fairuz chain"},
         {"فيروز سلاسل", "פיירוז חוליות"},
         {"سلسلة فيروز", "fairuz chain"},
         {"פיירוז חוליית זהב", "fairuz chains"},
         {"Fairuz jewelry", "fairuz chain"},
         {"فيروز سلسلة", "fairuz jewellery"},
         {"פיירוז תכשיטים", "فيروز سلسلة"},
         {"Fairuz chains", "פיירוז תכשיטים"}};
        for (String[] e : explicit) {
            ok(!Net.chainJewelryNoiseHit(e[0], e[1]),
             "chainjewelry explicit noise " + e[0]
             + " <- " + e[1]);
            eq(gateExplicit(e[0], e[1]),
             Arrays.asList(e[0]),
             "chainjewelry explicit gate " + e[0]
             + " <- " + e[1]);
        }
        eq(Net.chainJewelryCleanSuggestions(Arrays.asList(
         "فيروز صورة سلسلة", "فيروز نسم علينا الهوى"),
         "fairuz chain"),
         Arrays.asList("فيروز صورة سلسلة",
          "فيروز نسم علينا الهوى"),
         "chainjewelry explicit suggestions kept");
        // הצעות כשהקורא שלח רק שאילתה מומרת
        // (تشاين/حولييه/حوليوت/تكشيط/جيويليري);
        // צירוף־שיר מומר (فود تشاين/حوليه بشرشرت/
        // سلسلة غذائية) אינו מציל תכשיטים
        String[][] converted = {
         {"فيروز سلسلة", "فيروز تشاين"},
         {"فيروز سلاسل", "فيروز تشاينس"},
         {"فيروز سلسلة", "فيروز حولييه"},
         {"فيروز سلاسل", "فيروز حوليوت"},
         {"فيروز مجوهرات", "فيروز تكشيط"},
         {"Fairuz jewelry", "فيروز جيويليري"},
         {"Fairuz chain", "فيروز بحولييه"}};
        for (String[] e : converted) {
            eq(Net.chainJewelryCleanSuggestions(
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"),
             "chainjewelry converted sugg " + e[0]
             + " <- " + e[1]);
        }
        String[][] convertedSong = {
         {"فيروز سلسلة", "فيروز فود تشاين"},
         {"فيروز سلسلة", "فيروز حوليه بشرشرت"},
         {"فيروز مجوهرات", "فيروز سلسلة غذائية"}};
        for (String[] e : convertedSong) {
            eq(Net.chainJewelryCleanSuggestions(
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList("فيروز نسم علينا الهوى"),
             "chainjewelry converted song sugg " + e[0]
             + " <- " + e[1]);
        }
        ok(!Net.chainJewelryPlaylistNoise(
         "ألبوم فيروز صورة مجوهرات", "fairuz jewelry"),
         "chainjewelry explicit album kept");
        // בקשה מפורשת לשתי משפחות שומרת את שתיהן,
        // כולל חלקי־התכשיטים של 59.5, וגם לשני
        // החלקים כאן
        String[] otherFamily = {"earrings", "necklace",
         "bracelet", "ring", "wallets", "ties",
         "belts", "socks", "gloves", "scarf", "coat",
         "pants", "dress", "shirt", "hat", "watch",
         "handbag", "shoes"};
        for (String f : otherFamily) {
            String q = "fairuz chain " + f;
            eq(gate("Fairuz chain " + f,
             Net.familyQueryToArabic(q,
              Logic.queryToArabic(q)), q),
             Arrays.asList("Fairuz chain " + f),
             "chainjewelry+" + f + " explicit both kept");
            String q2 = "fairuz jewelry " + f;
            eq(gate("Fairuz jewelry " + f,
             Net.familyQueryToArabic(q2,
              Logic.queryToArabic(q2)), q2),
             Arrays.asList("Fairuz jewelry " + f),
             "jewelrygen+" + f + " explicit both kept");
        }
        eq(gateExplicit("פיירוז תכשיטים עגילים",
         "פיירוז תכשיטים עגילים"),
         Arrays.asList("פיירוז תכשיטים עגילים"),
         "chainjewelry+parts he explicit both kept");
        eq(gateExplicit("פיירוז חולייה ארנקים",
         "פיירוז חולייה ארנקים"),
         Arrays.asList("פיירוז חולייה ארנקים"),
         "chainjewelry+wallets he explicit both kept");
        eq(gateExplicit("Fairuz chain jewelry",
         "fairuz chain jewelry"),
         Arrays.asList("Fairuz chain jewelry"),
         "chainjewelry two parts explicit kept");
        eq(gateExplicit("פיירוז חולייה תכשיטים",
         "פיירוז חולייה תכשיטים"),
         Arrays.asList("פיירוז חולייה תכשיטים"),
         "chainjewelry two parts he explicit kept");

        // לא מצילה רעש אחר ולהפך, כולל חלקי־התכשיטים
        // של 59.5 בשני הכיוונים, אחים ומילות־שיר
        String[][] other = {
         {"فيروز أقراط", "fairuz chain"},
         {"Fairuz chain", "fairuz earrings"},
         {"فيروز قلادة", "fairuz jewelry"},
         {"Fairuz jewelry", "fairuz necklace"},
         {"פיירוז עגילים", "פיירוז תכשיטים"},
         {"פיירוז תכשיטים", "פיירוז עגילים"},
         {"פיירוז שרשרת", "פיירוז חולייה"},
         {"פיירוז חולייה", "פיירוז שרשרת"},
         {"فيروز ملصقات", "fairuz chain"},
         {"Fairuz chain", "fairuz sticker"},
         {"Fairuz wallpaper", "fairuz jewelry"},
         {"Fairuz jewelry", "fairuz wallpaper"},
         {"فيروز صور", "fairuz chain"},
         {"Fairuz chain", "fairuz photos"},
         {"فيروز صورة سلسلة", "فيروز صور"},
         {"Fairuz design", "fairuz chain design"},
         {"فيروز تصميم", "فيروز تصميم المجوهرات"},
         {"פיירוז עיצוב", "פיירוז עיצוב תכשיטים"},
         {"فيروز سلسلة مقابلة", "fairuz chain"},
         {"Fairuz jewelry", "fairuz interview"},
         {"فيروز مجوهرات ملصقات", "fairuz jewelry"},
         {"فيروز عطر", "fairuz jewelry"},
         {"Fairuz jewelry", "fairuz perfume"},
         {"فيروز أزياء", "fairuz jewelry"},
         {"Fairuz jewelry", "fairuz fashion"},
         {"فيروز أحذية", "fairuz chain"},
         {"Fairuz chain", "fairuz shoes"},
         {"فيروز حقائب", "fairuz jewelry"},
         {"Fairuz jewelry", "fairuz handbag"},
         {"فيروز ساعات", "fairuz chain"},
         {"Fairuz chain", "fairuz watch"},
         {"فيروز قبعات", "fairuz jewelry"},
         {"Fairuz jewelry", "fairuz hat"},
         {"فيروز قميص", "fairuz chain"},
         {"Fairuz chain", "fairuz shirt"},
         {"فيروز فستان", "fairuz jewelry"},
         {"Fairuz jewelry", "fairuz dress"},
         {"فيروز بناطيل", "fairuz chain"},
         {"Fairuz chain", "fairuz pants"},
         {"فيروز معاطف", "fairuz jewelry"},
         {"Fairuz jewelry", "fairuz coat"},
         {"فيروز أوشحة", "fairuz chain"},
         {"Fairuz chain", "fairuz scarf"},
         {"فيروز قفازات", "fairuz jewelry"},
         {"Fairuz jewelry", "fairuz gloves"},
         {"فيروز جوارب", "fairuz chain"},
         {"Fairuz chain", "fairuz socks"},
         {"فيروز أحزمة", "fairuz jewelry"},
         {"Fairuz jewelry", "fairuz belts"},
         {"فيروز ربطات عنق", "fairuz chain"},
         {"Fairuz chain", "fairuz ties"},
         {"فيروز محافظ", "fairuz jewelry"},
         {"Fairuz jewelry", "fairuz wallets"},
         {"פיירוז נעליים", "פיירוז חולייה"},
         {"פיירוז חולייה", "פיירוז תיקים"},
         {"פיירוז חולייה", "פיירוז שעונים"},
         {"פיירוז תכשיטים", "פיירוז כובעים"},
         {"פיירוז חולצות", "פיירוז תכשיטים"},
         {"פיירוז תכשיטים", "פיירוז שמלות"},
         {"פיירוז מכנסיים", "פיירוז חולייה"},
         {"פיירוז חולייה", "פיירוז מעילים"},
         {"פיירוז צעיפים", "פיירוז תכשיטים"},
         {"פיירוז תכשיטים", "פיירוז כפפות"},
         {"פיירוז גרביים", "פיירוז חולייה"},
         {"פיירוז חולייה", "פיירוז חגורות"},
         {"פיירוז עניבות", "פיירוז תכשיטים"},
         {"פיירוז תכשיטים", "פיירוז ארנקים"},
         {"فيروز سلسلة", "فيروز سلسلة غذائية"},
         {"Fairuz chain", "fairuz food chain"},
         {"פיירוז חולייה", "פיירוז חוליה בשרשרת"}};
        for (String[] e : other) {
            eq(gateExplicit(e[0], e[1]),
             Collections.emptyList(),
             "chainjewelry other gate " + e[0]
             + " <- " + e[1]);
            eq(Net.chainJewelryCleanSuggestions(
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList("فيروز نسم علينا الهوى"),
             "chainjewelry other sugg " + e[0]
             + " <- " + e[1]);
        }

        // כוונות בלי ערבית מזויפת, לכל חלק בנפרד
        String[][] intent = {
         {"fairuz chain", "سلسلة", "تشاين"},
         {"fairuz chains", "سلاسل", "تشاينس"},
         {"פיירוז חולייה", "سلسلة", "حولييه"},
         {"פיירוז חוליה", "سلسلة", "حوليه"},
         {"פיירוז חוליות", "سلاسل", "حوليوت"},
         {"fairuz jewelry", "مجوهرات", "جيويليري"},
         {"fairuz jewellery", "مجوهرات", "جيويليري"},
         {"פיירוז תכשיטים", "مجوهرات", "تكشيط"},
         {"פיירוז תכשיט", "مجوهرات", "تكشيط"},
         {"fairuz chain photo", "صورة سلسلة", "تشاين"},
         {"פיירוז תמונת חולייה", "صورة سلسلة",
          "حولييه"},
         {"fairuz jewelry photo", "صورة مجوهرات",
          "جيويليري"},
         {"פיירוז תמונת תכשיטים", "صورة مجوهرات",
          "تكشيط"},
         {"fairuz chain design", "تصميم السلسلة",
          "تشاين"},
         {"פיירוז עיצוב חולייה", "تصميم السلسلة",
          "حولييه"},
         {"fairuz jewelry design", "تصميم المجوهرات",
          "جيويليري"},
         {"פיירוז עיצוב תכשיטים", "تصميم المجوهرات",
          "تكشيط"},
         {"פיירוז בחולייה", "سلسلة", "بحولييه"},
         {"פיירוז התכשיטים", "مجوهرات", "התכשיטים"}};
        for (String[] e : intent) {
            String got = Net.chainJewelryQueryToArabic(
             e[0], Logic.queryToArabic(e[0]));
            ok(got.contains(e[1]),
             "chainjewelry intent " + e[0] + " -> " + got);
            ok(!got.contains(e[2]),
             "chainjewelry intent no fake " + e[0]
             + " -> " + got);
        }
        ok(Net.chainJewelryQueryToArabic("فيروز سلسلة",
         Logic.queryToArabic("فيروز سلسلة"))
         .contains("سلسلة"),
         "chainjewelry intent arabic kept");
        ok(Net.chainJewelryQueryToArabic("فيروز مجوهرات",
         Logic.queryToArabic("فيروز مجوهرات"))
         .contains("مجوهرات"),
         "chainjewelry intent arabic jewelry kept");
        // שני חלקים ושתי משפחות בכוונה אחת, כולל
        // חלקי־התכשיטים, בלי למחוק صورة של משפחה אחרת
        String twoParts = Net.familyQueryToArabic(
         "fairuz chain jewelry",
         Logic.queryToArabic("fairuz chain jewelry"));
        ok(twoParts.contains("سلسلة")
         && twoParts.contains("مجوهرات"),
         "chainjewelry intent two parts " + twoParts);
        String twoFam = Net.familyQueryToArabic(
         "fairuz earrings chain",
         Logic.queryToArabic("fairuz earrings chain"));
        ok(twoFam.contains("أقراط")
         && twoFam.contains("سلسلة"),
         "chainjewelry intent two families " + twoFam);
        String twoFamHe = Net.familyQueryToArabic(
         "פיירוז עגילים תכשיטים",
         Logic.queryToArabic("פיירוז עגילים תכשיטים"));
        ok(twoFamHe.contains("أقراط")
         && twoFamHe.contains("مجوهرات"),
         "chainjewelry intent two families he "
         + twoFamHe);
        String photoOther = Net.familyQueryToArabic(
         "fairuz earrings photo jewelry",
         Logic.queryToArabic(
          "fairuz earrings photo jewelry"));
        ok(photoOther.contains("صورة أقراط")
         && photoOther.contains("مجوهرات"),
         "chainjewelry intent earrings photo kept "
         + photoOther);
        String photoOther2 = Net.familyQueryToArabic(
         "fairuz jewelry photo earrings",
         Logic.queryToArabic(
          "fairuz jewelry photo earrings"));
        ok(photoOther2.contains("صورة مجوهرات")
         && photoOther2.contains("أقراط"),
         "chainjewelry intent jewelry photo kept "
         + photoOther2);
        // צירוף־שיר אינו כוונת תכשיטים
        eq(Net.chainJewelryQueryToArabic(
         "فيروز سلسلة غذائية",
         Logic.queryToArabic("فيروز سلسلة غذائية")),
         "فيروز سلسلة غذائية",
         "chainjewelry intent song phrase untouched");
        ok(!Net.familyQueryToArabic("fairuz food chain",
         Logic.queryToArabic("fairuz food chain"))
         .contains("سلسلة"),
         "chainjewelry intent food chain no chain");
        String linkHe = Net.familyQueryToArabic(
         "פיירוז חוליה בשרשרת",
         Logic.queryToArabic("פיירוז חוליה בשרשרת"));
        ok(!linkHe.contains("سلسلة")
         && !linkHe.contains("قلادة"),
         "chainjewelry intent link no necklace "
         + linkHe);

        // עוברים: שיר אמיתי, פריד חכאית גרמי, אקפלה,
        // שמע־בלבד, radio edit, קרדיט־עיצוב, מילה־בשיר
        String[] keep = {"فيروز نسم علينا الهوى",
         "فيروز نسم علينا الهوى بدون موسيقى",
         "فيروز صوت فقط", "Fairuz radio edit",
         "Fairuz a cappella", "פיירוז אקפלה",
         "فيروز نسم علينا الهوى تصميم المجوهرات",
         "فيروز نسم علينا الهوى تصميم السلسلة",
         "Fairuz jewelry design", "Fairuz chain design",
         "פיירוז עיצוב תכשיטים", "פיירוז עיצוב חולייה",
         "فيروز سلسلة غذائية", "فيروز سلسلة جبال",
         "فيروز سلسلة أحداث", "فيروز سلسلة مطاعم",
         "فيروز سلسلة التوريد", "فيروز سلسلة الإسناد",
         "فيروز جنزير الدراجة",
         "Fairuz food chain", "Fairuz chain reaction",
         "Fairuz chain of events", "Fairuz supply chain",
         "Fairuz chain gang", "Fairuz break the chain",
         "Fairuz chains of love", "Fairuz unchained",
         "Fairuz blockchain", "Fairuz jewel",
         "פיירוז חוליה בשרשרת", "פיירוז החוליה החלשה",
         "פיירוז חוליה חסרה", "פיירוז שרשרת אירועים",
         "פיירוז שרשרת מזון", "فيروز خاتم الأنبياء",
         "Fairuz ring the bell", "فيروز محافظة",
         "Fairuz walletless", "فيروز حزام الأمان",
         "Fairuz seat belt", "Fairuz tie me",
         "فيروز فستان النوم", "פיירוז שמלת לילה",
         "فيروز قميص يوسف", "Fairuz pantsuit",
         "Fairuz coat of arms", "פיירוז כף יד",
         "فيروز حقيبة السفر", "Fairuz travel bag"};
        for (String k : keep) {
            ok(!Net.chainJewelryNoiseHit(k, "פיירוז"),
             "chainjewelry keep noise " + k);
            eq(gate(k, "فيروز", "פיירוז"),
             Arrays.asList(k),
             "chainjewelry keep gate " + k);
        }
        // مسلسل אינו سلسلة (נדחה ב־Logic כסדרה, לא כאן)
        ok(!Net.chainJewelryNoiseHit("فيروز مسلسل",
         "פיירוז"), "chainjewelry series not chain");
        eq(gate("فريد الأطرش حكاية غرامي",
         "فريد الأطرش", "פריד אל־אטרש"),
         Arrays.asList("فريد الأطرش حكاية غرامي"),
         "chainjewelry farid gate kept");
        eq(Net.chainJewelryCleanSuggestions(Arrays.asList(
         "Fairuz jewelry design",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("Fairuz jewelry design",
          "فيروز نسم علينا الهوى"),
         "chainjewelry credit suggestion kept");
        eq(Net.chainJewelryCleanSuggestions(Arrays.asList(
         "فيروز سلسلة غذائية", "فيروز نسم علينا الهوى"),
         "פיירוז"),
         Arrays.asList("فيروز سلسلة غذائية",
          "فيروز نسم علينا الهوى"),
         "chainjewelry song phrase suggestion kept");

        // מילה־בשיר בשאילתה לא מצילה תכשיטים מסחריים,
        // וצורה חשופה כן בקשה מפורשת
        eq(gateExplicit("فيروز سلسلة",
         "فيروز سلسلة غذائية"),
         Collections.emptyList(),
         "chainjewelry song query no rescue ar");
        eq(gateExplicit("Fairuz chain",
         "fairuz food chain"),
         Collections.emptyList(),
         "chainjewelry song query no rescue latin");
        eq(gateExplicit("פיירוז חולייה",
         "פיירוז חוליה בשרשרת"),
         Collections.emptyList(),
         "chainjewelry song query no rescue he");
        ok(!Net.chainJewelryExplicitQuery(
         "فيروز سلسلة غذائية"),
         "chainjewelry song phrase not explicit");
        ok(!Net.chainJewelryExplicitQuery(
         "fairuz food chain"),
         "chainjewelry food chain not explicit");
        ok(!Net.chainJewelryExplicitQuery(
         "פיירוז חוליה בשרשרת"),
         "chainjewelry link phrase not explicit");
        ok(Net.chainJewelryExplicitQuery("فيروز سلسلة"),
         "chainjewelry bare chain explicit");
        ok(Net.chainJewelryExplicitQuery("فيروز مجوهرات"),
         "chainjewelry bare jewelry explicit");
        ok(Net.chainJewelryExplicitQuery("פיירוז חולייה"),
         "chainjewelry bare he chain explicit");
        ok(Net.chainJewelryExplicitQuery("פיירוז תכשיטים"),
         "chainjewelry bare he jewelry explicit");
        ok(Net.chainJewelryExplicitQuery("fairuz chain"),
         "chainjewelry bare latin chain explicit");
        ok(Net.chainJewelryExplicitQuery("fairuz jewelry"),
         "chainjewelry bare latin jewelry explicit");

        // سلسلة/مجوهرات אינם גרסה קצרה
        String[] notShort = {"Fairuz chain",
         "Fairuz jewelry", "فيروز سلسلة",
         "فيروز مجوهرات", "פיירוז חולייה",
         "פיירוז תכשיטים", "פיירוז תכשיטים קצרים"};
        for (String t : notShort) {
            ok(!Logic.hasShortVersionMarker(song(t)),
             "chainjewelry not short marker " + t);
            ok(!Logic.wantsShortVersionQuery(
             t.toLowerCase().replace("פיירוז ", "")
              .replace("فيروز ", "")),
             "chainjewelry not short query " + t);
        }
        return count;
    }
}
