package com.shirarabic.app;
import java.util.*;
// Search tests 59.4: wallets on the singer's name,
// closed uniformly in Net (gate/suggestions/albums/
// artist page) in every script, like shoes in 58.1,
// bags in 58.2, watches in 58.3, hats in 58.4,
// shirts in 58.5, dresses/skirts in 58.6, pants/
// jeans in 58.7, coats/jackets in 58.8, scarves/
// headscarves in 58.9, gloves in 59.0, socks in
// 59.1, belts in 59.2 and ties in 59.3. محفظة
// مدرسية/محافظ المدرسة are a school bag in dialects
// and belong to bags, not wallets; محافظة/محافظات
// (province) and حافظ/حفظ are song words, and purse
// stays in bags.
public final class Test594Search {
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
        for (Song s : Net.walletsArabicOnly(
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
        // ארנקים על שם הזמר נדחים בכל כתב, כולל תחיליות
        // מחוברות, סמיכות محفظة فيروز/ארנקי עור
        // וצורת صورة X
        String[] noise = {"فيروز محفظة",
         "فيروز محافظ", "محفظة فيروز", "محافظ فيروز",
         "فيروز محفظة جلد", "فيروز محافظ جلد",
         "فيروز صورة محفظة", "فيروز صور محافظ",
         "فيروز صورة محافظ",
         "فيروز بمحفظة", "فيروز والمحفظة",
         "فيروز للمحافظ", "فيروز بالمحافظ",
         "فيروز جزدان", "فيروز جزادين",
         "فيروز بالجزدان",
         "Fairuz wallet", "Fairuz wallets",
         "Fairuz wallet photo", "Fairuz wallets photo",
         "פיירוז ארנק", "פיירוז ארנקים",
         "פיירוז בארנקים", "פיירוז הארנקים",
         "פיירוז לארנקים", "פיירוז וארנקים",
         "פיירוז הארנק", "פיירוז בארנק",
         "פיירוז ובהארנקים", "פיירוז מהארנקים",
         "פיירוז ארנקי עור", "פיירוז ארנק עור",
         "פיירוז תמונת ארנק", "פיירוז תמונות ארנקים",
         "פיירוז תמונת ארנקים", "פיירוז תמונות ארנק"};
        for (String t : noise) {
            ok(Net.walletsNoiseHit(t, "פיירוז"),
             "wallets noise " + t);
            ok(Net.walletsPlaylistNoise(t, "פיירוז"),
             "wallets album " + t);
            eq(gate(t, "فيروز", "פיירוז"),
             Collections.emptyList(), "wallets gate " + t);
        }
        eq(Net.walletsCleanSuggestions(Arrays.asList(
         "فيروز محفظة", "Fairuz wallets", "פיירוז ארנקים",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("فيروز نسم علينا الهوى"),
         "wallets suggestions");
        ok(Net.walletsAwareScore(song("Fairuz wallets"),
         "فيروز", "פיירוז") == -100, "wallets score noise");
        ok(Net.walletsAwareScore(song("Fairuz wallets"),
         "فيروز محافظ", "fairuz wallets") != -100,
         "wallets score explicit kept");
        ok(!Net.walletsPlaylistBelongs(
         "ألبوم فيروز محفظة", "", "فيروز", "פיירוז",
         false), "wallets artist album ar");
        ok(!Net.walletsPlaylistBelongs(
         "אלבום פיירוז ארנקים", "", "فيروز", "פיירוז",
         false), "wallets artist album he");
        ok(!Net.walletsPlaylistBelongs(
         "Fairuz wallets album", "", "فيروز", "פיירוז",
         false), "wallets artist album latin");
        ok(!Net.walletsPlaylistBelongs(
         "ألبوم فيروز صورة محفظة", "", "فيروز",
         "פיירוז", false), "wallets artist album photo");
        ok(Net.walletsPlaylistBelongs(
         "ألبوم فيروز محفظة", "", "فيروز", "פיירוז",
         true), "wallets artist album explicit kept");
        ok(Net.walletsPlaylistBelongs(
         "ألبوم فيروز نسم علينا الهوى", "", "فيروز",
         "פיירוז", false), "wallets artist album real kept");
        ok(Net.walletsPlaylistBelongs(
         "ألبوم فيروز نسم تصميم المحافظ", "", "فيروز",
         "פיירוז", false),
         "wallets artist album credit kept");
        ok(Net.walletsPlaylistBelongs(
         "אלבום פיירוז נסם עיצוב ארנקים", "", "فيروز",
         "פיירוז", false),
         "wallets artist album he credit kept");
        ok(Net.walletsPlaylistBelongs(
         "ألبوم فيروز محافظة", "", "فيروز",
         "פיירוז", false),
         "wallets artist album province kept");
        ok(!Net.walletsPlaylistNoise(
         "ألبوم فيروز نسم تصميم المحافظ", "فيروز"),
         "wallets album credit not noise");

        // חפיפת תיקים: ילקוט הוא תיקים, לא ארנקים —
        // בקשת תיקים שומרת אותו, בקשת ארנקים לא, ולהפך
        // محفظة חשופה ו־purse אינם ניצלים מהמשפחה השנייה
        ok(Net.bagsNoiseHit("فيروز محفظة مدرسية", "פיירוז"),
         "schoolbag is bags noise");
        ok(!Net.walletsNoiseHit(
         "فيروز محفظة مدرسية", "פיירוז"),
         "schoolbag is not wallets noise");
        ok(!Net.walletsExplicitQuery(
         "فيروز محفظة مدرسية"),
         "schoolbag query not wallets explicit");
        ok(Net.bagsExplicitQuery("فيروز محفظة مدرسية"),
         "schoolbag query bags explicit");
        eq(gateExplicit("فيروز محفظة مدرسية", "פיירוז"),
         Collections.emptyList(), "schoolbag gate plain");
        eq(gateExplicit("فيروز محفظة مدرسية",
         "פיירוז תיקים"),
         Arrays.asList("فيروز محفظة مدرسية"),
         "schoolbag gate bags kept");
        eq(gateExplicit("فيروز محافظ المدرسة",
         "פיירוז תיקים"),
         Arrays.asList("فيروز محافظ المدرسة"),
         "schoolbags gate bags kept");
        eq(gateExplicit("فيروز محفظة مدرسية",
         "فيروز محفظة مدرسية"),
         Arrays.asList("فيروز محفظة مدرسية"),
         "schoolbag gate own query kept");
        eq(gateExplicit("فيروز محفظة مدرسية",
         "fairuz wallet"),
         Collections.emptyList(),
         "schoolbag gate wallet no rescue");
        eq(gateExplicit("فيروز محفظة", "פיירוז תיקים"),
         Collections.emptyList(),
         "wallet gate bags no rescue");
        eq(gateExplicit("فيروز حقيبة", "fairuz wallet"),
         Collections.emptyList(),
         "bag gate wallet no rescue");
        eq(gateExplicit("Fairuz purse", "fairuz wallet"),
         Collections.emptyList(),
         "purse gate wallet no rescue");
        eq(gateExplicit("Fairuz wallet", "fairuz purse"),
         Collections.emptyList(),
         "wallet gate purse no rescue");
        eq(Net.walletsCleanSuggestions(Arrays.asList(
         "فيروز محفظة مدرسية", "فيروز نسم علينا الهوى"),
         "פיירוז תיקים"),
         Arrays.asList("فيروز محفظة مدرسية",
          "فيروز نسم علينا الهوى"),
         "schoolbag suggestions bags kept");
        eq(Net.walletsCleanSuggestions(Arrays.asList(
         "فيروز محفظة مدرسية", "فيروز نسم علينا الهوى"),
         "fairuz wallet"),
         Arrays.asList("فيروز نسم علينا الهوى"),
         "schoolbag suggestions wallet no rescue");
        ok(Net.walletsPlaylistNoise(
         "ألبوم فيروز محفظة مدرسية", "פיירוז"),
         "schoolbag album noise");
        ok(!Net.walletsPlaylistNoise(
         "ألبوم فيروز محفظة مدرسية", "פיירוז תיקים"),
         "schoolbag album bags kept");
        ok(!Net.walletsPlaylistBelongs(
         "ألبوم فيروز محفظة مدرسية", "", "فيروز",
         "פיירוז", true),
         "schoolbag album wallets explicit not kept");
        ok(Net.bagsPlaylistBelongs(
         "ألبوم فيروز محفظة مدرسية", "", "فيروز",
         "פיירוז", true),
         "schoolbag album bags explicit kept");
        ok(Net.familyQueryToArabic("فيروز محفظة مدرسية",
         Logic.queryToArabic("فيروز محفظة مدرسية"))
         .contains("حقيبة"), "schoolbag intent bag");
        ok(!Net.familyQueryToArabic("فيروز محفظة مدرسية",
         Logic.queryToArabic("فيروز محفظة مدرسية"))
         .contains("محافظ"), "schoolbag intent no wallet");
        ok(Net.familyQueryToArabic("فيروز محافظ المدرسة",
         Logic.queryToArabic("فيروز محافظ المدرسة"))
         .contains("حقائب"), "schoolbags intent bags");

        // בקשה מפורשת בכל כתב נשמרת בין־כתבית
        String[][] explicit = {
         {"فيروز محفظة", "fairuz wallet"},
         {"Fairuz wallets", "פיירוז ארנקים"},
         {"פיירוז ארנקים", "فيروز محافظ"},
         {"فيروز صورة محفظة", "fairuz wallet"},
         {"Fairuz wallet photo", "פיירוז תמונות ארנקים"},
         {"فيروز محافظ", "פיירוז בארנקים"},
         {"פיירוז ארנק", "fairuz wallet"},
         {"فيروز محفظة", "פיירוז ארנקים"},
         {"فيروز جزدان", "fairuz wallet"},
         {"فيروز جزادين", "fairuz wallets"},
         {"محفظة فيروز", "fairuz wallet"},
         {"פיירוז ארנקי עור", "fairuz wallets"}};
        for (String[] e : explicit) {
            ok(!Net.walletsNoiseHit(e[0], e[1]),
             "wallets explicit noise " + e[0] + " <- " + e[1]);
            eq(gateExplicit(e[0], e[1]),
             Arrays.asList(e[0]),
             "wallets explicit gate " + e[0] + " <- " + e[1]);
        }
        eq(Net.walletsCleanSuggestions(Arrays.asList(
         "فيروز صورة محفظة", "فيروز نسم علينا الهوى"),
         "fairuz wallet"),
         Arrays.asList("فيروز صورة محفظة",
          "فيروز نسم علينا الهوى"),
         "wallets explicit suggestions kept");
        // הצעות כשהקורא שלח רק שאילתה מומרת
        // (ارنقيم/ارنق/والليتس/والليت); محافظة של מחוז
        // וילקוט אינם מצילים ארנקים
        eq(Net.walletsCleanSuggestions(Arrays.asList(
         "فيروز محافظ", "فيروز نسم علينا الهوى"),
         "فيروز ارنقيم"),
         Arrays.asList("فيروز محافظ",
          "فيروز نسم علينا الهوى"),
         "wallets converted he suggestions kept");
        eq(Net.walletsCleanSuggestions(Arrays.asList(
         "فيروز محفظة", "فيروز نسم علينا الهوى"),
         "فيروز ارنق"),
         Arrays.asList("فيروز محفظة",
          "فيروز نسم علينا الهوى"),
         "wallets converted he wallet sugg kept");
        eq(Net.walletsCleanSuggestions(Arrays.asList(
         "Fairuz wallets", "فيروز نسم علينا الهوى"),
         "فيروز والليتس"),
         Arrays.asList("Fairuz wallets",
          "فيروز نسم علينا الهوى"),
         "wallets converted latin suggestions kept");
        eq(Net.walletsCleanSuggestions(Arrays.asList(
         "فيروز محفظة", "فيروز نسم علينا الهوى"),
         "فيروز والليت"),
         Arrays.asList("فيروز محفظة",
          "فيروز نسم علينا الهوى"),
         "wallets converted latin wallet sugg kept");
        eq(Net.walletsCleanSuggestions(Arrays.asList(
         "فيروز محافظ", "فيروز نسم علينا الهوى"),
         "فيروز محافظة"),
         Arrays.asList("فيروز نسم علينا الهوى"),
         "wallets converted province no rescue");
        eq(Net.walletsCleanSuggestions(Arrays.asList(
         "فيروز محافظ", "فيروز نسم علينا الهوى"),
         "فيروز محفظة مدرسية"),
         Arrays.asList("فيروز نسم علينا الهوى"),
         "wallets converted schoolbag no rescue");
        ok(!Net.walletsPlaylistNoise(
         "ألبوم فيروز صورة محفظة", "fairuz wallet"),
         "wallets explicit album kept");
        // בקשה מפורשת לשתי משפחות שומרת את שתיהן
        String[] otherFamily = {"ties", "belts", "socks",
         "gloves", "scarf", "coat", "pants", "dress",
         "shirt", "hat", "watch", "handbag", "shoes"};
        for (String f : otherFamily) {
            String q = "fairuz wallets " + f;
            eq(gate("Fairuz wallets " + f,
             Net.familyQueryToArabic(q,
              Logic.queryToArabic(q)), q),
             Arrays.asList("Fairuz wallets " + f),
             "wallets+" + f + " explicit both kept");
        }
        eq(gateExplicit("פיירוז ארנקים חגורות",
         "פיירוז ארנקים חגורות"),
         Arrays.asList("פיירוז ארנקים חגורות"),
         "wallets+belts he explicit both kept");
        eq(gateExplicit("פיירוז ארנקים תיקים",
         "פיירוז ארנקים תיקים"),
         Arrays.asList("פיירוז ארנקים תיקים"),
         "wallets+bags he explicit both kept");

        // לא מצילה רעש אחר ולהפך, כולל אחים
        // (עניבות/חגורות/גרביים/כפפות/צעיפים/מעילים/
        // מכנסיים/שמלות/חולצות/כובעים/שעונים/תיקים/
        // נעליים/בושם/אופנה/ראיון) ומילות־שיר
        // (محافظة/ילקוט/purse)
        String[][] other = {
         {"فيروز ملصقات", "fairuz wallets"},
         {"Fairuz wallets", "fairuz sticker"},
         {"Fairuz wallpaper", "fairuz wallets"},
         {"Fairuz wallets", "fairuz wallpaper"},
         {"فيروز صور", "fairuz wallets"},
         {"Fairuz wallets", "fairuz photos"},
         {"فيروز صورة محفظة", "فيروز صور"},
         {"Fairuz design", "fairuz wallet design"},
         {"فيروز تصميم", "فيروز تصميم المحافظ"},
         {"פיירוז עיצוב", "פיירוז עיצוב ארנקים"},
         {"فيروز محفظة مقابلة", "fairuz wallet"},
         {"Fairuz wallets", "fairuz interview"},
         {"فيروز محفظة ملصقات", "fairuz wallet"},
         {"فيروز عطر", "fairuz wallets"},
         {"Fairuz wallets", "fairuz perfume"},
         {"فيروز أزياء", "fairuz wallets"},
         {"Fairuz wallets", "fairuz fashion"},
         {"فيروز أحذية", "fairuz wallets"},
         {"Fairuz wallets", "fairuz shoes"},
         {"فيروز حقائب", "fairuz wallets"},
         {"Fairuz wallets", "fairuz handbag"},
         {"فيروز ساعات", "fairuz wallets"},
         {"Fairuz wallets", "fairuz watch"},
         {"فيروز قبعات", "fairuz wallets"},
         {"Fairuz wallets", "fairuz hat"},
         {"فيروز قميص", "fairuz wallets"},
         {"Fairuz wallets", "fairuz shirt"},
         {"فيروز فستان", "fairuz wallets"},
         {"Fairuz wallets", "fairuz dress"},
         {"فيروز بناطيل", "fairuz wallets"},
         {"Fairuz wallets", "fairuz pants"},
         {"فيروز معاطف", "fairuz wallets"},
         {"Fairuz wallets", "fairuz coat"},
         {"فيروز أوشحة", "fairuz wallets"},
         {"Fairuz wallets", "fairuz scarf"},
         {"فيروز قفازات", "fairuz wallets"},
         {"Fairuz wallets", "fairuz gloves"},
         {"فيروز جوارب", "fairuz wallets"},
         {"Fairuz wallets", "fairuz socks"},
         {"فيروز أحزمة", "fairuz wallets"},
         {"Fairuz wallets", "fairuz belts"},
         {"فيروز ربطات عنق", "fairuz wallets"},
         {"Fairuz wallets", "fairuz ties"},
         {"פיירוז נעליים", "פיירוז ארנקים"},
         {"פיירוז ארנקים", "פיירוז תיקים"},
         {"פיירוז ארנקים", "פיירוז שעונים"},
         {"פיירוז ארנקים", "פיירוז כובעים"},
         {"פיירוז חולצות", "פיירוז ארנקים"},
         {"פיירוז ארנקים", "פיירוז חולצות"},
         {"פיירוז שמלות", "פיירוז ארנקים"},
         {"פיירוז ארנקים", "פיירוז שמלות"},
         {"פיירוז מכנסיים", "פיירוז ארנקים"},
         {"פיירוז ארנקים", "פיירוז מכנסיים"},
         {"פיירוז מעילים", "פיירוז ארנקים"},
         {"פיירוז ארנקים", "פיירוז מעילים"},
         {"פיירוז צעיפים", "פיירוז ארנקים"},
         {"פיירוז ארנקים", "פיירוז צעיפים"},
         {"פיירוז כפפות", "פיירוז ארנקים"},
         {"פיירוז ארנקים", "פיירוז כפפות"},
         {"פיירוז גרביים", "פיירוז ארנקים"},
         {"פיירוז ארנקים", "פיירוז גרביים"},
         {"פיירוז חגורות", "פיירוז ארנקים"},
         {"פיירוז ארנקים", "פיירוז חגורות"},
         {"פיירוז עניבות", "פיירוז ארנקים"},
         {"פיירוז ארנקים", "פיירוז עניבות"},
         {"Fairuz wallets", "fairuz purse"},
         {"Fairuz purse", "fairuz wallets"},
         {"فيروز محافظ", "فيروز محافظة"},
         {"فيروز محافظ", "فيروز محفظة مدرسية"},
         {"فيروز محفظة مدرسية", "fairuz wallets"}};
        for (String[] e : other) {
            eq(gateExplicit(e[0], e[1]),
             Collections.emptyList(),
             "wallets other gate " + e[0] + " <- " + e[1]);
            eq(Net.walletsCleanSuggestions(Arrays.asList(
             e[0], "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList("فيروز نسم علينا الهوى"),
             "wallets other sugg " + e[0] + " <- " + e[1]);
        }

        // כוונות בלי ערבית מזויפת
        ok(Net.walletsQueryToArabic("fairuz wallets",
         Logic.queryToArabic("fairuz wallets"))
         .contains("محافظ"), "wallets intent wallets");
        ok(!Net.walletsQueryToArabic("fairuz wallets",
         Logic.queryToArabic("fairuz wallets"))
         .contains("والليتس"),
         "wallets intent no fake latin");
        ok(Net.walletsQueryToArabic("fairuz wallet",
         Logic.queryToArabic("fairuz wallet"))
         .contains("محفظة"), "wallets intent wallet");
        ok(!Net.walletsQueryToArabic("fairuz wallet",
         Logic.queryToArabic("fairuz wallet"))
         .contains("والليت"),
         "wallets intent wallet no fake");
        ok(Net.walletsQueryToArabic("fairuz wallet photo",
         Logic.queryToArabic("fairuz wallet photo"))
         .contains("صورة محفظة"),
         "wallets intent photo");
        ok(Net.walletsQueryToArabic("fairuz wallets photo",
         Logic.queryToArabic("fairuz wallets photo"))
         .contains("صورة محافظ"),
         "wallets intent wallets photo");
        ok(Net.walletsQueryToArabic("fairuz wallet design",
         Logic.queryToArabic("fairuz wallet design"))
         .contains("تصميم المحفظة"),
         "wallets intent design");
        ok(Net.walletsQueryToArabic("fairuz wallets design",
         Logic.queryToArabic("fairuz wallets design"))
         .contains("تصميم المحافظ"),
         "wallets intent wallets design");
        ok(Net.walletsQueryToArabic("פיירוז ארנקים",
         Logic.queryToArabic("פיירוז ארנקים"))
         .contains("محافظ"),
         "wallets intent he plural");
        ok(!Net.walletsQueryToArabic("פיירוז ארנקים",
         Logic.queryToArabic("פיירוז ארנקים"))
         .contains("ارنقيم"),
         "wallets intent he plural no fake");
        ok(Net.walletsQueryToArabic("פיירוז ארנק",
         Logic.queryToArabic("פיירוז ארנק"))
         .contains("محفظة"), "wallets intent he");
        ok(!Net.walletsQueryToArabic("פיירוז ארנק",
         Logic.queryToArabic("פיירוז ארנק"))
         .contains("ارنق"), "wallets intent no fake he");
        ok(Net.walletsQueryToArabic("פיירוז בארנקים",
         Logic.queryToArabic("פיירוז בארנקים"))
         .contains("محافظ"),
         "wallets intent he prefixed");
        ok(Net.walletsQueryToArabic("פיירוז הארנקים",
         Logic.queryToArabic("פיירוז הארנקים"))
         .contains("محافظ"),
         "wallets intent he definite");
        ok(Net.walletsQueryToArabic("פיירוז תמונות ארנקים",
         Logic.queryToArabic("פיירוז תמונות ארנקים"))
         .contains("صورة محافظ"),
         "wallets intent he photo");
        ok(Net.walletsQueryToArabic("פיירוז תמונת ארנק",
         Logic.queryToArabic("פיירוז תמונת ארנק"))
         .contains("صورة محفظة"),
         "wallets intent he wallet photo");
        ok(Net.walletsQueryToArabic("פיירוז עיצוב ארנקים",
         Logic.queryToArabic("פיירוז עיצוב ארנקים"))
         .contains("تصميم المحافظ"),
         "wallets intent he design");
        ok(Net.walletsQueryToArabic("פיירוז עיצוב ארנק",
         Logic.queryToArabic("פיירוז עיצוב ארנק"))
         .contains("تصميم المحفظة"),
         "wallets intent he wallet design");
        ok(Net.walletsQueryToArabic("فيروز محافظ",
         Logic.queryToArabic("فيروز محافظ"))
         .contains("محافظ"),
         "wallets intent arabic kept");
        ok(Net.walletsQueryToArabic("فيروز محفظة",
         Logic.queryToArabic("فيروز محفظة"))
         .contains("محفظة"),
         "wallets intent arabic wallet kept");
        ok(Net.walletsQueryToArabic("فيروز جزدان",
         Logic.queryToArabic("فيروز جزدان"))
         .contains("محفظة"),
         "wallets intent jizdan");
        ok(Net.walletsQueryToArabic("فيروز جزادين",
         Logic.queryToArabic("فيروز جزادين"))
         .contains("محافظ"),
         "wallets intent jazadin");
        eq(Net.walletsQueryToArabic("فيروز محافظة",
         Logic.queryToArabic("فيروز محافظة")),
         "فيروز محافظة",
         "wallets intent province untouched");
        ok(Net.familyQueryToArabic("fairuz wallets belts",
         Logic.queryToArabic("fairuz wallets belts"))
         .contains("محافظ"),
         "wallets intent family wallets");
        ok(Net.familyQueryToArabic("fairuz wallets belts",
         Logic.queryToArabic("fairuz wallets belts"))
         .contains("أحزمة"),
         "wallets intent family belts");
        ok(Net.familyQueryToArabic("פיירוז ארנקים חגורות",
         Logic.queryToArabic("פיירוז ארנקים חגורות"))
         .contains("محافظ"),
         "wallets intent family he wallets");
        ok(Net.familyQueryToArabic("פיירוז ארנקים חגורות",
         Logic.queryToArabic("פיירוז ארנקים חגורות"))
         .contains("أحزمة"),
         "wallets intent family he belts");
        ok(Net.familyQueryToArabic("פיירוז ארנקים תיקים",
         Logic.queryToArabic("פיירוז ארנקים תיקים"))
         .contains("حقائب"),
         "wallets intent family he bags");

        // עוברים: שיר אמיתי, פריד חכאית גרמי, אקפלה,
        // שמע־בלבד, radio edit, קרדיט־עיצוב, מילה־בשיר
        String[] keep = {"فيروز نسم علينا الهوى",
         "فيروز نسم علينا الهوى بدون موسيقى",
         "فيروز صوت فقط", "Fairuz radio edit",
         "Fairuz a cappella", "פיירוז אקפלה",
         "فيروز نسم علينا الهوى تصميم المحافظ",
         "Fairuz wallets design", "פיירוז עיצוב ארנקים",
         "فيروز محافظة", "فيروز محافظات",
         "فيروز محافظون", "فيروز حافظ", "فيروز حفظ",
         "فيروز يحفظ", "Fairuz walletless", "פיירוז מחוז",
         "פיירוז חגור", "Fairuz belted",
         "فيروز حزام الأمان", "Fairuz seat belt",
         "פיירוז חגורת בטיחות",
         "فيروز عنق", "Fairuz tie me", "Fairuz tie game",
         "فيروز جرب", "פיירוז מגרב", "Fairuz socked",
         "فيروز لوحي بطرف المنديل", "פיירוז קצה המטפחת",
         "فيروز فستان النوم", "פיירוז שמלת לילה",
         "Fairuz night dress", "فيروز قميص يوسف",
         "Fairuz pantsuit", "Fairuz coat of arms",
         "פיירוז כף יד", "فيروز كف", "Fairuz gloved",
         "فيروز حقيبة السفر", "Fairuz travel bag"};
        for (String k : keep) {
            ok(!Net.walletsNoiseHit(k, "פיירוז"),
             "wallets keep noise " + k);
            eq(gate(k, "فيروز", "פיירוז"),
             Arrays.asList(k), "wallets keep gate " + k);
        }
        eq(gate("فريد الأطرش حكاية غرامي",
         "فريد الأطرش", "פריד אל־אטרש"),
         Arrays.asList("فريد الأطرش حكاية غرامي"),
         "wallets farid gate kept");
        eq(Net.walletsCleanSuggestions(Arrays.asList(
         "Fairuz wallets design",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("Fairuz wallets design",
          "فيروز نسم علينا الهوى"),
         "wallets credit suggestion kept");
        eq(Net.walletsCleanSuggestions(Arrays.asList(
         "فيروز محافظة",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("فيروز محافظة",
          "فيروز نسم علينا الهوى"),
         "wallets province suggestion kept");

        // מילה־בשיר בשאילתה לא מצילה ארנקים מסחריים
        eq(gateExplicit("فيروز محافظ", "فيروز محافظة"),
         Collections.emptyList(),
         "wallets province query no rescue");
        eq(gateExplicit("فيروز محافظ",
         "فيروز محفظة مدرسية"),
         Collections.emptyList(),
         "wallets schoolbag query no rescue");
        ok(!Net.walletsNoiseHit("فيروز محافظة", "פיירוז"),
         "wallets province title not noise");
        ok(!Net.walletsExplicitQuery("فيروز محافظة"),
         "wallets province not explicit");
        ok(!Net.walletsExplicitQuery(
         "فيروز محفظة مدرسية"),
         "wallets schoolbag not explicit");
        ok(!Net.walletsExplicitQuery("פיירוז מחוז"),
         "wallets province he not explicit");

        // ארנקים אינם גרסה קצרה
        ok(!Logic.hasShortVersionMarker(
         song("Fairuz wallets")),
         "wallets not short marker latin");
        ok(!Logic.hasShortVersionMarker(
         song("Fairuz wallet")),
         "wallets not short marker wallet");
        ok(!Logic.hasShortVersionMarker(
         song("فيروز محافظ")),
         "wallets not short marker ar");
        ok(!Logic.hasShortVersionMarker(
         song("فيروز محفظة")),
         "wallets not short marker ar wallet");
        ok(!Logic.hasShortVersionMarker(
         song("פיירוז ארנקים קצרים")),
         "wallets short-wallets he not short marker");
        ok(!Logic.hasShortVersionMarker(
         song("פיירוז ארנק קצר")),
         "wallets short-wallet he not short marker");
        ok(!Logic.wantsShortVersionQuery("fairuz wallets"),
         "wallets not short query");
        ok(!Logic.wantsShortVersionQuery("fairuz wallet"),
         "wallets not short query wallet");
        ok(!Logic.wantsShortVersionQuery("פיירוז ארנקים"),
         "wallets not short query he");
        ok(!Logic.wantsShortVersionQuery("פיירוז ארנק"),
         "wallets not short query he wallet");
        ok(!Logic.wantsShortVersionQuery("فيروز محافظ"),
         "wallets not short query ar");
        return count;
    }
}
