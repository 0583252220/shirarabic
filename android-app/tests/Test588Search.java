package com.shirarabic.app;
import java.util.*;
// Search tests 58.8: coats/jackets on the singer's
// name, closed uniformly in Net (gate/suggestions/
// albums/artist page) in every script, like shoes in
// 58.1, bags in 58.2, watches in 58.3, hats in 58.4,
// shirts in 58.5, dresses/skirts in 58.6 and
// pants/jeans in 58.7. coat of arms and winter/cold
// words are song words, not commercial coats.
public final class Test588Search {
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
        for (Song s : Net.coatArabicOnly(
                Arrays.asList(song(title)),
                arabicQuery, rawQuery)) {
            out.add(s.titleAr);
        }
        return out;
    }
    private static List<String> gateExplicit(String title,
                                             String raw) {
        return gate(title,
                Net.coatQueryToArabic(raw,
                        Logic.queryToArabic(raw)), raw);
    }

    public static int run() {
        count = 0;
        // מעילים/ז'קטים על שם הזמר נדחים בכל כתב, כולל
        // תחיליות מחוברות, סמיכות معطف فيروز/מעילי חורף
        // וצורת صورة X
        String[] noise = {"فيروز معطف",
         "فيروز معاطف", "معطف فيروز", "معاطف فيروز",
         "فيروز جاكيت", "فيروز جاكيتات", "جاكيت فيروز",
         "فيروز سترة", "فيروز سترات", "سترة فيروز",
         "فيروز صورة معطف", "فيروز صور معاطف",
         "فيروز صورة جاكيت", "فيروز صورة سترة",
         "فيروز بمعطف", "فيروز والمعطف",
         "فيروز للمعاطف", "فيروز بالمعاطف",
         "فيروز بجاكيت", "فيروز والجاكيتات",
         "فيروز بالسترة", "فيروز للسترات",
         "Fairuz coat", "Fairuz coats",
         "Fairuz jacket", "Fairuz jackets",
         "Fairuz coat photo", "Fairuz coats photo",
         "Fairuz jacket photo",
         "פיירוז מעיל", "פיירוז מעילים",
         "פיירוז במעילים", "פיירוז המעילים",
         "פיירוז למעילים", "פיירוז ומעילים",
         "פיירוז המעיל", "פיירוז במעיל",
         "פיירוז מעילי חורף",
         "פיירוז ז׳קט", "פיירוז ז׳קטים",
         "פיירוז בז׳קט", "פיירוז הז׳קטים",
         "פיירוז ג׳קט", "פיירוז ג׳קטים",
         "פיירוז בג׳קט", "פיירוז הג׳קט",
         "פיירוז תמונת מעיל", "פיירוז תמונות מעילים",
         "פיירוז תמונת ז׳קט"};
        for (String t : noise) {
            ok(Net.coatNoiseHit(t, "פיירוז"),
             "coat noise " + t);
            ok(Net.coatPlaylistNoise(t, "פיירוז"),
             "coat album " + t);
            eq(gate(t, "فيروز", "פיירוז"),
             Collections.emptyList(), "coat gate " + t);
        }
        eq(Net.coatCleanSuggestions(Arrays.asList(
         "فيروز معاطف", "Fairuz coat", "פיירוז מעילים",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("فيروز نسم علينا الهوى"),
         "coat suggestions");
        ok(Net.coatAwareScore(song("Fairuz coat"),
         "فيروز", "פיירוז") == -100, "coat score noise");
        ok(!Net.coatPlaylistBelongs(
         "ألبوم فيروز معاطف", "", "فيروز", "פיירוז",
         false), "coat artist album ar");
        ok(!Net.coatPlaylistBelongs(
         "אלבום פיירוז מעילים", "", "فيروز", "פיירוז",
         false), "coat artist album he");
        ok(!Net.coatPlaylistBelongs(
         "Fairuz coat album", "", "فيروز", "פיירוז",
         false), "coat artist album latin");
        ok(!Net.coatPlaylistBelongs(
         "ألبوم فيروز صورة معطف", "", "فيروز",
         "פיירוז", false), "coat artist album photo");
        ok(Net.coatPlaylistBelongs(
         "ألبوم فيروز نسم علينا الهوى", "", "فيروز",
         "פיירוז", false), "coat artist album real kept");
        ok(Net.coatPlaylistBelongs(
         "ألبوم فيروز نسم تصميم المعطف", "", "فيروز",
         "פיירוז", false),
         "coat artist album credit kept");
        ok(Net.coatPlaylistBelongs(
         "אלבום פיירוז נסם עיצוב מעיל", "", "فيروز",
         "פיירוז", false),
         "coat artist album he credit kept");
        ok(!Net.coatPlaylistNoise(
         "ألبوم فيروز نسم تصميم المعطف", "فيروز"),
         "coat album credit not noise");

        // בקשה מפורשת בכל כתב נשמרת בין־כתבית
        String[][] explicit = {
         {"فيروز معطف", "fairuz coat"},
         {"Fairuz coat", "פיירוז מעיל"},
         {"פיירוז מעילים", "فيروز معاطف"},
         {"فيروز صورة معطف", "fairuz coat"},
         {"Fairuz coat photo", "פיירוז תמונת מעיל"},
         {"فيروز معاطف", "פיירוז במעילים"},
         {"פיירוז ז׳קט", "fairuz jacket"},
         {"فيروز جاكيت", "פיירוז מעילים"},
         {"Fairuz jacket", "فيروز جاكيت"},
         {"פיירוז ג׳קט", "fairuz jacket"},
         {"فيروز سترة", "فيروز سترة"},
         {"معطف فيروز", "fairuz coats"}};
        for (String[] e : explicit) {
            ok(!Net.coatNoiseHit(e[0], e[1]),
             "coat explicit noise " + e[0] + " <- " + e[1]);
            eq(gateExplicit(e[0], e[1]),
             Arrays.asList(e[0]),
             "coat explicit gate " + e[0] + " <- " + e[1]);
        }
        eq(Net.coatCleanSuggestions(Arrays.asList(
         "فيروز صورة معطف", "فيروز نسم علينا الهوى"),
         "fairuz coat"),
         Arrays.asList("فيروز صورة معطف",
          "فيروز نسم علينا الهوى"),
         "coat explicit suggestions kept");
        // הצעות כשהקורא שלח רק שאילתה מומרת
        // (معيليم/كوات/جاكيتس)
        eq(Net.coatCleanSuggestions(Arrays.asList(
         "فيروز معاطف", "فيروز نسم علينا الهوى"),
         "فيروز معيليم"),
         Arrays.asList("فيروز معاطف",
          "فيروز نسم علينا الهوى"),
         "coat converted he suggestions kept");
        eq(Net.coatCleanSuggestions(Arrays.asList(
         "Fairuz coat", "فيروز نسم علينا الهوى"),
         "فيروز كوات"),
         Arrays.asList("Fairuz coat",
          "فيروز نسم علينا الهوى"),
         "coat converted latin suggestions kept");
        eq(Net.coatCleanSuggestions(Arrays.asList(
         "فيروز جاكيتات", "فيروز نسم علينا الهوى"),
         "فيروز جاكيتس"),
         Arrays.asList("فيروز جاكيتات",
          "فيروز نسم علينا الهوى"),
         "coat converted jackets suggestions kept");
        ok(!Net.coatPlaylistNoise(
         "ألبوم فيروز صورة معطف", "fairuz coat"),
         "coat explicit album kept");
        // בקשה מפורשת לשתי משפחות שומרת את שתיהן
        eq(gate("Fairuz coat pants",
         Net.familyQueryToArabic("fairuz coat pants",
          Logic.queryToArabic("fairuz coat pants")),
         "fairuz coat pants"),
         Arrays.asList("Fairuz coat pants"),
         "coat+pants explicit both kept");
        eq(gate("Fairuz coat dress",
         Net.familyQueryToArabic("fairuz coat dress",
          Logic.queryToArabic("fairuz coat dress")),
         "fairuz coat dress"),
         Arrays.asList("Fairuz coat dress"),
         "coat+dress explicit both kept");
        eq(gate("Fairuz coat shirt",
         Net.familyQueryToArabic("fairuz coat shirt",
          Logic.queryToArabic("fairuz coat shirt")),
         "fairuz coat shirt"),
         Arrays.asList("Fairuz coat shirt"),
         "coat+shirt explicit both kept");
        eq(gate("Fairuz coat hat",
         Net.familyQueryToArabic("fairuz coat hat",
          Logic.queryToArabic("fairuz coat hat")),
         "fairuz coat hat"),
         Arrays.asList("Fairuz coat hat"),
         "coat+hat explicit both kept");
        eq(gate("Fairuz coat watch",
         Net.familyQueryToArabic("fairuz coat watch",
          Logic.queryToArabic("fairuz coat watch")),
         "fairuz coat watch"),
         Arrays.asList("Fairuz coat watch"),
         "coat+watch explicit both kept");
        eq(gate("Fairuz coat handbag",
         Net.familyQueryToArabic("fairuz coat handbag",
          Logic.queryToArabic("fairuz coat handbag")),
         "fairuz coat handbag"),
         Arrays.asList("Fairuz coat handbag"),
         "coat+bags explicit both kept");
        eq(gate("Fairuz coat shoes",
         Net.familyQueryToArabic("fairuz coat shoes",
          Logic.queryToArabic("fairuz coat shoes")),
         "fairuz coat shoes"),
         Arrays.asList("Fairuz coat shoes"),
         "coat+shoes explicit both kept");
        eq(gate("פיירוז מעילים מכנסיים",
         Net.familyQueryToArabic("פיירוז מעילים מכנסיים",
          Logic.queryToArabic("פיירוז מעילים מכנסיים")),
         "פיירוז מעילים מכנסיים"),
         Arrays.asList("פיירוז מעילים מכנסיים"),
         "coat+pants he explicit both kept");
        eq(gate("פיירוז חולצות מעילים",
         Net.familyQueryToArabic("פיירוז חולצות מעילים",
          Logic.queryToArabic("פיירוז חולצות מעילים")),
         "פיירוז חולצות מעילים"),
         Arrays.asList("פיירוז חולצות מעילים"),
         "coat+shirt he explicit both kept");

        // לא מצילה רעש אחר ולהפך, כולל אחים
        // (מכנסיים/שמלות/חולצות/כובעים/שעונים/תיקים/
        // נעליים/בושם/אופנה/ראיון)
        String[][] other = {
         {"فيروز ملصقات", "fairuz coat"},
         {"Fairuz coat", "fairuz sticker"},
         {"Fairuz wallpaper", "fairuz coat"},
         {"Fairuz coat", "fairuz wallpaper"},
         {"فيروز صور", "fairuz coat"},
         {"Fairuz coat", "fairuz photos"},
         {"فيروز صورة معطف", "فيروز صور"},
         {"Fairuz design", "fairuz coat design"},
         {"فيروز تصميم", "فيروز تصميم المعطف"},
         {"פיירוז עיצוב", "פיירוז עיצוב מעיל"},
         {"فيروز معطف مقابلة", "fairuz coat"},
         {"Fairuz coat", "fairuz interview"},
         {"فيروز معطف ملصقات", "fairuz coat"},
         {"فيروز عطر", "fairuz coat"},
         {"Fairuz coat", "fairuz perfume"},
         {"فيروز أزياء", "fairuz coat"},
         {"Fairuz coat", "fairuz fashion"},
         {"فيروز أحذية", "fairuz coat"},
         {"Fairuz coat", "fairuz shoes"},
         {"فيروز حقائب", "fairuz coat"},
         {"Fairuz coat", "fairuz handbag"},
         {"فيروز ساعات", "fairuz coat"},
         {"Fairuz coat", "fairuz watch"},
         {"فيروز قبعات", "fairuz coat"},
         {"Fairuz coat", "fairuz hat"},
         {"فيروز قميص", "fairuz coat"},
         {"Fairuz coat", "fairuz shirt"},
         {"فيروز فستان", "fairuz coat"},
         {"Fairuz coat", "fairuz dress"},
         {"فيروز بناطيل", "fairuz coat"},
         {"Fairuz coat", "fairuz pants"},
         {"פיירוז נעליים", "פיירוז מעילים"},
         {"פיירוז מעילים", "פיירוז תיקים"},
         {"פיירוז מעילים", "פיירוז שעונים"},
         {"פיירוז מעילים", "פיירוז כובעים"},
         {"פיירוז חולצות", "פיירוז מעילים"},
         {"פיירוז מעילים", "פיירוז חולצות"},
         {"פיירוז שמלות", "פיירוז מעילים"},
         {"פיירוז מעילים", "פיירוז שמלות"},
         {"פיירוז מכנסיים", "פיירוז מעילים"},
         {"פיירוז מעילים", "פיירוז מכנסיים"}};
        for (String[] e : other) {
            eq(gateExplicit(e[0], e[1]),
             Collections.emptyList(),
             "coat other gate " + e[0] + " <- " + e[1]);
            eq(Net.coatCleanSuggestions(Arrays.asList(
             e[0], "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList("فيروز نسم علينا الهوى"),
             "coat other sugg " + e[0] + " <- " + e[1]);
        }

        // כוונות בלי ערבית מזויפת
        ok(Net.coatQueryToArabic("fairuz coat",
         Logic.queryToArabic("fairuz coat"))
         .contains("معطف"), "coat intent coat");
        ok(!Net.coatQueryToArabic("fairuz coat",
         Logic.queryToArabic("fairuz coat"))
         .contains("كوات"), "coat intent no fake latin");
        ok(Net.coatQueryToArabic("fairuz coats",
         Logic.queryToArabic("fairuz coats"))
         .contains("معاطف"), "coat intent coats");
        ok(Net.coatQueryToArabic("fairuz jacket",
         Logic.queryToArabic("fairuz jacket"))
         .contains("جاكيت"), "coat intent jacket");
        ok(Net.coatQueryToArabic("fairuz jackets",
         Logic.queryToArabic("fairuz jackets"))
         .contains("جاكيتات"), "coat intent jackets");
        ok(!Net.coatQueryToArabic("fairuz jackets",
         Logic.queryToArabic("fairuz jackets"))
         .contains("جاكيتس"),
         "coat intent jackets no fake");
        ok(Net.coatQueryToArabic("fairuz coat photo",
         Logic.queryToArabic("fairuz coat photo"))
         .contains("صورة معطف"), "coat intent photo");
        ok(Net.coatQueryToArabic("fairuz jacket photo",
         Logic.queryToArabic("fairuz jacket photo"))
         .contains("صورة جاكيت"),
         "coat intent jacket photo");
        ok(Net.coatQueryToArabic("fairuz coat design",
         Logic.queryToArabic("fairuz coat design"))
         .contains("تصميم المعطف"),
         "coat intent design");
        ok(Net.coatQueryToArabic("fairuz jacket design",
         Logic.queryToArabic("fairuz jacket design"))
         .contains("تصميم الجاكيت"),
         "coat intent jacket design");
        ok(Net.coatQueryToArabic("פיירוז מעיל",
         Logic.queryToArabic("פיירוז מעיל"))
         .contains("معطف"), "coat intent he");
        ok(!Net.coatQueryToArabic("פיירוז מעיל",
         Logic.queryToArabic("פיירוז מעיל"))
         .contains("معيل"), "coat intent no fake he");
        ok(Net.coatQueryToArabic("פיירוז מעילים",
         Logic.queryToArabic("פיירוז מעילים"))
         .contains("معاطف"), "coat intent he plural");
        ok(!Net.coatQueryToArabic("פיירוז מעילים",
         Logic.queryToArabic("פיירוז מעילים"))
         .contains("معيليم"),
         "coat intent he plural no fake");
        ok(Net.coatQueryToArabic("פיירוז במעילים",
         Logic.queryToArabic("פיירוז במעילים"))
         .contains("معاطف"),
         "coat intent he prefixed");
        ok(Net.coatQueryToArabic("פיירוז המעילים",
         Logic.queryToArabic("פיירוז המעילים"))
         .contains("معاطف"), "coat intent he definite");
        ok(Net.coatQueryToArabic("פיירוז ז׳קט",
         Logic.queryToArabic("פיירוז ז׳קט"))
         .contains("جاكيت"), "coat intent he jacket");
        ok(Net.coatQueryToArabic("פיירוז ג׳קט",
         Logic.queryToArabic("פיירוז ג׳קט"))
         .contains("جاكيت"), "coat intent he gjacket");
        ok(Net.coatQueryToArabic("פיירוז ז׳קטים",
         Logic.queryToArabic("פיירוז ז׳קטים"))
         .contains("جاكيتات"),
         "coat intent he jackets");
        ok(Net.coatQueryToArabic("פיירוז תמונת מעיל",
         Logic.queryToArabic("פיירוז תמונת מעיל"))
         .contains("صورة معطف"),
         "coat intent he photo");
        ok(Net.coatQueryToArabic("פיירוז תמונת ז׳קט",
         Logic.queryToArabic("פיירוז תמונת ז׳קט"))
         .contains("صورة جاكيت"),
         "coat intent he jacket photo");
        ok(Net.coatQueryToArabic("פיירוז עיצוב מעיל",
         Logic.queryToArabic("פיירוז עיצוב מעיל"))
         .contains("تصميم المعطف"),
         "coat intent he design");
        ok(Net.coatQueryToArabic("פיירוז עיצוב ז׳קט",
         Logic.queryToArabic("פיירוז עיצוב ז׳קט"))
         .contains("تصميم الجاكيت"),
         "coat intent he jacket design");
        ok(Net.coatQueryToArabic("فيروز سترة",
         Logic.queryToArabic("فيروز سترة"))
         .contains("سترة"), "coat intent sitra kept");
        ok(Net.coatQueryToArabic("فيروز سترات",
         Logic.queryToArabic("فيروز سترات"))
         .contains("سترات"),
         "coat intent sitra plural kept");
        ok(Net.familyQueryToArabic("fairuz coat pants",
         Logic.queryToArabic("fairuz coat pants"))
         .contains("معطف"), "coat intent family coat");
        ok(Net.familyQueryToArabic("fairuz coat pants",
         Logic.queryToArabic("fairuz coat pants"))
         .contains("بناطيل"), "coat intent family pants");
        ok(Net.familyQueryToArabic("פיירוז מעילים מכנסיים",
         Logic.queryToArabic("פיירוז מעילים מכנסיים"))
         .contains("معاطف"),
         "coat intent family he coat");
        ok(Net.familyQueryToArabic("פיירוז מעילים מכנסיים",
         Logic.queryToArabic("פיירוז מעילים מכנסיים"))
         .contains("بناطيل"),
         "coat intent family he pants");

        // עוברים: שיר אמיתי, פריד חכאית גרמי, אקפלה,
        // שמע־בלבד, radio edit, קרדיט־עיצוב, מילה־בשיר
        String[] keep = {"فيروز نسم علينا الهوى",
         "فيروز نسم علينا الهوى بدون موسيقى",
         "فيروز صوت فقط", "Fairuz radio edit",
         "Fairuz a cappella", "פיירוז אקפלה",
         "فيروز نسم علينا الهوى تصميم المعطف",
         "Fairuz coat design", "פיירוז עיצוב מעיל",
         "فيروز فستان النوم", "פיירוז שמלת לילה",
         "Fairuz night dress", "فيروز قميص يوسف",
         "פיירוז חולצת לילה", "Fairuz pantsuit",
         "فيروز برد الشتاء", "פיירוז חורף",
         "Fairuz winter", "Fairuz coat of arms"};
        for (String k : keep) {
            ok(!Net.coatNoiseHit(k, "פיירוז"),
             "coat keep noise " + k);
            eq(gate(k, "فيروز", "פיירוז"),
             Arrays.asList(k), "coat keep gate " + k);
        }
        eq(gate("فريد الأطرش حكاية غرامي",
         "فريد الأطرش", "פריד אל־אטרש"),
         Arrays.asList("فريد الأطرش حكاية غرامي"),
         "coat farid gate kept");
        eq(Net.coatCleanSuggestions(Arrays.asList(
         "Fairuz coat design",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("Fairuz coat design",
          "فيروز نسم علينا الهوى"),
         "coat credit suggestion kept");

        // מילה־בשיר/מילה אחרת בשאילתה לא מצילה מעילים
        // מסחריים, ולהפך מעילים מפורשים לא הופכים אותה
        // למעילים
        eq(gateExplicit("فيروز معطف", "פיירוז חורף"),
         Collections.emptyList(),
         "coat winter he query no rescue");
        eq(gateExplicit("Fairuz coat",
         "fairuz coat of arms"),
         Collections.emptyList(),
         "coat arms query no rescue");
        eq(gateExplicit("Fairuz jacket", "fairuz winter"),
         Collections.emptyList(),
         "coat winter query no rescue");

        // מעילים אינם גרסה קצרה
        ok(!Logic.hasShortVersionMarker(
         song("Fairuz coat")),
         "coat not short marker latin");
        ok(!Logic.hasShortVersionMarker(
         song("Fairuz jacket")),
         "coat not short marker jacket");
        ok(!Logic.hasShortVersionMarker(
         song("فيروز معاطف")),
         "coat not short marker ar");
        ok(!Logic.hasShortVersionMarker(
         song("فيروز معطف قصير")),
         "coat short-coat ar not short marker");
        ok(!Logic.wantsShortVersionQuery("fairuz coat"),
         "coat not short query");
        ok(!Logic.wantsShortVersionQuery("fairuz coats"),
         "coat not short query coats");
        ok(!Logic.wantsShortVersionQuery("fairuz jackets"),
         "coat not short query jackets");
        ok(!Logic.wantsShortVersionQuery("פיירוז מעילים"),
         "coat not short query he");
        ok(!Logic.wantsShortVersionQuery("פיירוז ז׳קט"),
         "coat not short query he jacket");
        ok(!Logic.wantsShortVersionQuery("فيروز معاطف"),
         "coat not short query ar");
        return count;
    }
}
