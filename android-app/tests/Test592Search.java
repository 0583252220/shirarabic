package com.shirarabic.app;
import java.util.*;
// Search tests 59.2: belts on the singer's name,
// closed uniformly in Net (gate/suggestions/albums/
// artist page) in every script, like shoes in 58.1,
// bags in 58.2, watches in 58.3, hats in 58.4,
// shirts in 58.5, dresses/skirts in 58.6, pants/
// jeans in 58.7, coats/jackets in 58.8, scarves/
// headscarves in 58.9, gloves in 59.0 and socks in
// 59.1. חגור/belted and the safety phrase
// حزام الأمان/seat belt/חגורת בטיחות are song words,
// not commercial belts.
public final class Test592Search {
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
        for (Song s : Net.beltsArabicOnly(
                Arrays.asList(song(title)),
                arabicQuery, rawQuery)) {
            out.add(s.titleAr);
        }
        return out;
    }
    private static List<String> gateExplicit(String title,
                                             String raw) {
        return gate(title,
                Net.beltsQueryToArabic(raw,
                        Logic.queryToArabic(raw)), raw);
    }

    public static int run() {
        count = 0;
        // חגורות על שם הזמר נדחות בכל כתב, כולל תחיליות
        // מחוברות, סמיכות أحزمة فيروز/חגורת עור
        // וצורת صورة X
        String[] noise = {"فيروز أحزمة",
         "فيروز حزام", "أحزمة فيروز", "حزام فيروز",
         "فيروز حزام جلد",
         "فيروز صورة أحزمة", "فيروز صور أحزمة",
         "فيروز صورة حزام",
         "فيروز بحزام", "فيروز والحزام",
         "فيروز للأحزمة", "فيروز بالأحزمة",
         "فيروز بأحزمة", "فيروز والأحزمة",
         "Fairuz belts", "Fairuz belt",
         "Fairuz belts photo", "Fairuz belt photo",
         "פיירוז חגורות", "פיירוז חגורה",
         "פיירוז בחגורות", "פיירוז החגורות",
         "פיירוז לחגורות", "פיירוז וחגורות",
         "פיירוז החגורה", "פיירוז בחגורה",
         "פיירוז חגורת עור", "פיירוז חגורות עור",
         "פיירוז תמונת חגורה", "פיירוז תמונות חגורות",
         "פיירוז תמונת חגורות", "פיירוז תמונות חגורה"};
        for (String t : noise) {
            ok(Net.beltsNoiseHit(t, "פיירוז"),
             "belts noise " + t);
            ok(Net.beltsPlaylistNoise(t, "פיירוז"),
             "belts album " + t);
            eq(gate(t, "فيروز", "פיירוז"),
             Collections.emptyList(), "belts gate " + t);
        }
        eq(Net.beltsCleanSuggestions(Arrays.asList(
         "فيروز أحزمة", "Fairuz belts", "פיירוז חגורות",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("فيروز نسم علينا الهوى"),
         "belts suggestions");
        ok(Net.beltsAwareScore(song("Fairuz belts"),
         "فيروز", "פיירוז") == -100, "belts score noise");
        ok(Net.beltsAwareScore(song("Fairuz belts"),
         "فيروز أحزمة", "fairuz belts") != -100,
         "belts score explicit kept");
        ok(!Net.beltsPlaylistBelongs(
         "ألبوم فيروز أحزمة", "", "فيروز", "פיירוז",
         false), "belts artist album ar");
        ok(!Net.beltsPlaylistBelongs(
         "אלבום פיירוז חגורות", "", "فيروز", "פיירוז",
         false), "belts artist album he");
        ok(!Net.beltsPlaylistBelongs(
         "Fairuz belts album", "", "فيروز", "פיירוז",
         false), "belts artist album latin");
        ok(!Net.beltsPlaylistBelongs(
         "ألبوم فيروز صورة أحزمة", "", "فيروز",
         "פיירוז", false), "belts artist album photo");
        ok(Net.beltsPlaylistBelongs(
         "ألبوم فيروز أحزمة", "", "فيروز", "פיירוז",
         true), "belts artist album explicit kept");
        ok(Net.beltsPlaylistBelongs(
         "ألبوم فيروز نسم علينا الهوى", "", "فيروز",
         "פיירוז", false), "belts artist album real kept");
        ok(Net.beltsPlaylistBelongs(
         "ألبوم فيروز نسم تصميم الأحزمة", "", "فيروز",
         "פיירוז", false),
         "belts artist album credit kept");
        ok(Net.beltsPlaylistBelongs(
         "אלבום פיירוז נסם עיצוב חגורות", "", "فيروز",
         "פיירוז", false),
         "belts artist album he credit kept");
        ok(Net.beltsPlaylistBelongs(
         "ألبوم فيروز حزام الأمان", "", "فيروز",
         "פיירוז", false),
         "belts artist album seat kept");
        ok(!Net.beltsPlaylistNoise(
         "ألبوم فيروز نسم تصميم الأحزمة", "فيروز"),
         "belts album credit not noise");

        // בקשה מפורשת בכל כתב נשמרת בין־כתבית
        String[][] explicit = {
         {"فيروز أحزمة", "fairuz belts"},
         {"Fairuz belts", "פיירוז חגורות"},
         {"פיירוז חגורות", "فيروز أحزمة"},
         {"فيروز صورة أحزمة", "fairuz belts"},
         {"Fairuz belts photo", "פיירוז תמונות חגורות"},
         {"فيروز أحزمة", "פיירוז בחגורות"},
         {"פיירוז חגורה", "fairuz belt"},
         {"فيروز حزام", "פיירוז חגורות"},
         {"Fairuz belt", "فيروز حزام"},
         {"أحزمة فيروز", "fairuz belts"},
         {"פיירוז חגורת עור", "fairuz belt"}};
        for (String[] e : explicit) {
            ok(!Net.beltsNoiseHit(e[0], e[1]),
             "belts explicit noise " + e[0] + " <- " + e[1]);
            eq(gateExplicit(e[0], e[1]),
             Arrays.asList(e[0]),
             "belts explicit gate " + e[0] + " <- " + e[1]);
        }
        eq(Net.beltsCleanSuggestions(Arrays.asList(
         "فيروز صورة أحزمة", "فيروز نسم علينا الهوى"),
         "fairuz belts"),
         Arrays.asList("فيروز صورة أحزمة",
          "فيروز نسم علينا الهوى"),
         "belts explicit suggestions kept");
        // הצעות כשהקורא שלח רק שאילתה מומרת
        // (حجوروت/حجورة/بيلتس/بيلت); حجور של חגור היא
        // מילה אמיתית בשיר ואינה מצילה חגורות
        eq(Net.beltsCleanSuggestions(Arrays.asList(
         "فيروز أحزمة", "فيروز نسم علينا الهوى"),
         "فيروز حجوروت"),
         Arrays.asList("فيروز أحزمة",
          "فيروز نسم علينا الهوى"),
         "belts converted he suggestions kept");
        eq(Net.beltsCleanSuggestions(Arrays.asList(
         "فيروز حزام", "فيروز نسم علينا الهوى"),
         "فيروز حجورة"),
         Arrays.asList("فيروز حزام",
          "فيروز نسم علينا الهوى"),
         "belts converted he belt sugg kept");
        eq(Net.beltsCleanSuggestions(Arrays.asList(
         "Fairuz belts", "فيروز نسم علينا الهوى"),
         "فيروز بيلتس"),
         Arrays.asList("Fairuz belts",
          "فيروز نسم علينا الهوى"),
         "belts converted latin suggestions kept");
        eq(Net.beltsCleanSuggestions(Arrays.asList(
         "فيروز حزام", "فيروز نسم علينا الهوى"),
         "فيروز بيلت"),
         Arrays.asList("فيروز حزام",
          "فيروز نسم علينا الهوى"),
         "belts converted latin belt sugg kept");
        eq(Net.beltsCleanSuggestions(Arrays.asList(
         "فيروز أحزمة", "فيروز نسم علينا الهوى"),
         "فيروز حجور"),
         Arrays.asList("فيروز نسم علينا الهوى"),
         "belts converted he hagur no rescue");
        ok(!Net.beltsPlaylistNoise(
         "ألبوم فيروز صورة أحزمة", "fairuz belts"),
         "belts explicit album kept");
        // בקשה מפורשת לשתי משפחות שומרת את שתיהן
        String[] otherFamily = {"socks", "gloves",
         "scarf", "coat", "pants", "dress", "shirt",
         "hat", "watch", "handbag", "shoes"};
        for (String f : otherFamily) {
            String q = "fairuz belts " + f;
            eq(gate("Fairuz belts " + f,
             Net.familyQueryToArabic(q,
              Logic.queryToArabic(q)), q),
             Arrays.asList("Fairuz belts " + f),
             "belts+" + f + " explicit both kept");
        }
        eq(gate("פיירוז חגורות גרביים",
         Net.familyQueryToArabic("פיירוז חגורות גרביים",
          Logic.queryToArabic("פיירוז חגורות גרביים")),
         "פיירוז חגורות גרביים"),
         Arrays.asList("פיירוז חגורות גרביים"),
         "belts+socks he explicit both kept");
        eq(gate("פיירוז חגורות כפפות",
         Net.familyQueryToArabic("פיירוז חגורות כפפות",
          Logic.queryToArabic("פיירוז חגורות כפפות")),
         "פיירוז חגורות כפפות"),
         Arrays.asList("פיירוז חגורות כפפות"),
         "belts+gloves he explicit both kept");

        // לא מצילה רעש אחר ולהפך, כולל אחים
        // (גרביים/כפפות/צעיפים/מעילים/מכנסיים/שמלות/
        // חולצות/כובעים/שעונים/תיקים/נעליים/בושם/אופנה/
        // ראיון) ומילות־שיר (חגור/belted/חגורת בטיחות)
        String[][] other = {
         {"فيروز ملصقات", "fairuz belts"},
         {"Fairuz belts", "fairuz sticker"},
         {"Fairuz wallpaper", "fairuz belts"},
         {"Fairuz belts", "fairuz wallpaper"},
         {"فيروز صور", "fairuz belts"},
         {"Fairuz belts", "fairuz photos"},
         {"فيروز صورة أحزمة", "فيروز صور"},
         {"Fairuz design", "fairuz belts design"},
         {"فيروز تصميم", "فيروز تصميم الأحزمة"},
         {"פיירוז עיצוב", "פיירוז עיצוב חגורות"},
         {"فيروز أحزمة مقابلة", "fairuz belts"},
         {"Fairuz belts", "fairuz interview"},
         {"فيروز أحزمة ملصقات", "fairuz belts"},
         {"فيروز عطر", "fairuz belts"},
         {"Fairuz belts", "fairuz perfume"},
         {"فيروز أزياء", "fairuz belts"},
         {"Fairuz belts", "fairuz fashion"},
         {"فيروز أحذية", "fairuz belts"},
         {"Fairuz belts", "fairuz shoes"},
         {"فيروز حقائب", "fairuz belts"},
         {"Fairuz belts", "fairuz handbag"},
         {"فيروز ساعات", "fairuz belts"},
         {"Fairuz belts", "fairuz watch"},
         {"فيروز قبعات", "fairuz belts"},
         {"Fairuz belts", "fairuz hat"},
         {"فيروز قميص", "fairuz belts"},
         {"Fairuz belts", "fairuz shirt"},
         {"فيروز فستان", "fairuz belts"},
         {"Fairuz belts", "fairuz dress"},
         {"فيروز بناطيل", "fairuz belts"},
         {"Fairuz belts", "fairuz pants"},
         {"فيروز معاطف", "fairuz belts"},
         {"Fairuz belts", "fairuz coat"},
         {"فيروز أوشحة", "fairuz belts"},
         {"Fairuz belts", "fairuz scarf"},
         {"فيروز قفازات", "fairuz belts"},
         {"Fairuz belts", "fairuz gloves"},
         {"فيروز جوارب", "fairuz belts"},
         {"Fairuz belts", "fairuz socks"},
         {"פיירוז נעליים", "פיירוז חגורות"},
         {"פיירוז חגורות", "פיירוז תיקים"},
         {"פיירוז חגורות", "פיירוז שעונים"},
         {"פיירוז חגורות", "פיירוז כובעים"},
         {"פיירוז חולצות", "פיירוז חגורות"},
         {"פיירוז חגורות", "פיירוז חולצות"},
         {"פיירוז שמלות", "פיירוז חגורות"},
         {"פיירוז חגורות", "פיירוז שמלות"},
         {"פיירוז מכנסיים", "פיירוז חגורות"},
         {"פיירוז חגורות", "פיירוז מכנסיים"},
         {"פיירוז מעילים", "פיירוז חגורות"},
         {"פיירוז חגורות", "פיירוז מעילים"},
         {"פיירוז צעיפים", "פיירוז חגורות"},
         {"פיירוז חגורות", "פיירוז צעיפים"},
         {"פיירוז כפפות", "פיירוז חגורות"},
         {"פיירוז חגורות", "פיירוז כפפות"},
         {"פיירוז גרביים", "פיירוז חגורות"},
         {"פיירוז חגורות", "פיירוז גרביים"},
         {"Fairuz belts", "fairuz seat belt"},
         {"فيروز أحزمة", "فيروز حزام الأمان"},
         {"פיירוז חגורות", "פיירוז חגורת בטיחות"},
         {"Fairuz belts", "fairuz belted"},
         {"פיירוז חגורות", "פיירוז חגור"}};
        for (String[] e : other) {
            eq(gateExplicit(e[0], e[1]),
             Collections.emptyList(),
             "belts other gate " + e[0] + " <- " + e[1]);
            eq(Net.beltsCleanSuggestions(Arrays.asList(
             e[0], "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList("فيروز نسم علينا الهوى"),
             "belts other sugg " + e[0] + " <- " + e[1]);
        }

        // כוונות בלי ערבית מזויפת
        ok(Net.beltsQueryToArabic("fairuz belts",
         Logic.queryToArabic("fairuz belts"))
         .contains("أحزمة"), "belts intent belts");
        ok(!Net.beltsQueryToArabic("fairuz belts",
         Logic.queryToArabic("fairuz belts"))
         .contains("بيلتس"),
         "belts intent no fake latin");
        ok(Net.beltsQueryToArabic("fairuz belt",
         Logic.queryToArabic("fairuz belt"))
         .contains("حزام"), "belts intent belt");
        ok(!Net.beltsQueryToArabic("fairuz belt",
         Logic.queryToArabic("fairuz belt"))
         .contains("بيلت"),
         "belts intent belt no fake");
        ok(Net.beltsQueryToArabic("fairuz belts photo",
         Logic.queryToArabic("fairuz belts photo"))
         .contains("صورة أحزمة"), "belts intent photo");
        ok(Net.beltsQueryToArabic("fairuz belt photo",
         Logic.queryToArabic("fairuz belt photo"))
         .contains("صورة حزام"),
         "belts intent belt photo");
        ok(Net.beltsQueryToArabic("fairuz belts design",
         Logic.queryToArabic("fairuz belts design"))
         .contains("تصميم الأحزمة"),
         "belts intent design");
        ok(Net.beltsQueryToArabic("fairuz belt design",
         Logic.queryToArabic("fairuz belt design"))
         .contains("تصميم الحزام"),
         "belts intent belt design");
        ok(Net.beltsQueryToArabic("פיירוז חגורות",
         Logic.queryToArabic("פיירוז חגורות"))
         .contains("أحزمة"), "belts intent he plural");
        ok(!Net.beltsQueryToArabic("פיירוז חגורות",
         Logic.queryToArabic("פיירוז חגורות"))
         .contains("حجوروت"),
         "belts intent he plural no fake");
        ok(Net.beltsQueryToArabic("פיירוז חגורה",
         Logic.queryToArabic("פיירוז חגורה"))
         .contains("حزام"), "belts intent he");
        ok(!Net.beltsQueryToArabic("פיירוז חגורה",
         Logic.queryToArabic("פיירוז חגורה"))
         .contains("حجورة"), "belts intent no fake he");
        ok(Net.beltsQueryToArabic("פיירוז בחגורות",
         Logic.queryToArabic("פיירוז בחגורות"))
         .contains("أحزمة"),
         "belts intent he prefixed");
        ok(Net.beltsQueryToArabic("פיירוז החגורות",
         Logic.queryToArabic("פיירוז החגורות"))
         .contains("أحزمة"), "belts intent he definite");
        ok(Net.beltsQueryToArabic("פיירוז תמונות חגורות",
         Logic.queryToArabic("פיירוז תמונות חגורות"))
         .contains("صورة أحزمة"),
         "belts intent he photo");
        ok(Net.beltsQueryToArabic("פיירוז תמונת חגורה",
         Logic.queryToArabic("פיירוז תמונת חגורה"))
         .contains("صورة حزام"),
         "belts intent he belt photo");
        ok(Net.beltsQueryToArabic("פיירוז עיצוב חגורות",
         Logic.queryToArabic("פיירוז עיצוב חגורות"))
         .contains("تصميم الأحزمة"),
         "belts intent he design");
        ok(Net.beltsQueryToArabic("פיירוז עיצוב חגורה",
         Logic.queryToArabic("פיירוז עיצוב חגורה"))
         .contains("تصميم الحزام"),
         "belts intent he belt design");
        ok(Net.beltsQueryToArabic("فيروز أحزمة",
         Logic.queryToArabic("فيروز أحزمة"))
         .contains("أحزمة"),
         "belts intent arabic kept");
        ok(Net.beltsQueryToArabic("فيروز حزام",
         Logic.queryToArabic("فيروز حزام"))
         .contains("حزام"),
         "belts intent arabic belt kept");
        ok(Net.familyQueryToArabic("fairuz belts socks",
         Logic.queryToArabic("fairuz belts socks"))
         .contains("أحزمة"),
         "belts intent family belts");
        ok(Net.familyQueryToArabic("fairuz belts socks",
         Logic.queryToArabic("fairuz belts socks"))
         .contains("جوارب"),
         "belts intent family socks");
        ok(Net.familyQueryToArabic("פיירוז חגורות גרביים",
         Logic.queryToArabic("פיירוז חגורות גרביים"))
         .contains("أحزمة"),
         "belts intent family he belts");
        ok(Net.familyQueryToArabic("פיירוז חגורות גרביים",
         Logic.queryToArabic("פיירוז חגורות גרביים"))
         .contains("جوارب"),
         "belts intent family he socks");

        // עוברים: שיר אמיתי, פריד חכאית גרמי, אקפלה,
        // שמע־בלבד, radio edit, קרדיט־עיצוב, מילה־בשיר
        String[] keep = {"فيروز نسم علينا الهوى",
         "فيروز نسم علينا الهوى بدون موسيقى",
         "فيروز صوت فقط", "Fairuz radio edit",
         "Fairuz a cappella", "פיירוז אקפלה",
         "فيروز نسم علينا الهوى تصميم الأحزمة",
         "Fairuz belts design", "פיירוז עיצוב חגורות",
         "פיירוז חגור", "Fairuz belted",
         "فيروز حزام الأمان", "Fairuz seat belt",
         "פיירוז חגורת בטיחות",
         "فيروز جرب", "פיירוז מגרב", "פיירוז מגרבי",
         "Fairuz socked",
         "فيروز لوحي بطرف المنديل", "פיירוז קצה המטפחת",
         "فيروز فستان النوم", "פיירוז שמלת לילה",
         "Fairuz night dress", "فيروز قميص يوسف",
         "פיירוז חולצת לילה", "Fairuz pantsuit",
         "Fairuz coat of arms", "פיירוז כף יד",
         "فيروز كف", "Fairuz gloved"};
        for (String k : keep) {
            ok(!Net.beltsNoiseHit(k, "פיירוז"),
             "belts keep noise " + k);
            eq(gate(k, "فيروز", "פיירוז"),
             Arrays.asList(k), "belts keep gate " + k);
        }
        eq(gate("فريد الأطرش حكاية غرامي",
         "فريد الأطرش", "פריד אל־אטרש"),
         Arrays.asList("فريد الأطرش حكاية غرامي"),
         "belts farid gate kept");
        eq(Net.beltsCleanSuggestions(Arrays.asList(
         "Fairuz belts design",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("Fairuz belts design",
          "فيروز نسم علينا الهوى"),
         "belts credit suggestion kept");
        eq(Net.beltsCleanSuggestions(Arrays.asList(
         "فيروز حزام الأمان",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("فيروز حزام الأمان",
          "فيروز نسم علينا الهوى"),
         "belts seat suggestion kept");

        // מילה־בשיר בשאילתה לא מצילה חגורות מסחריות,
        // ולהפך חגורות מפורשות לא הופכות אותה לחגורות
        eq(gateExplicit("فيروز أحزمة", "فيروز حزام الأمان"),
         Collections.emptyList(),
         "belts seat ar query no rescue");
        eq(gateExplicit("Fairuz belts", "fairuz seat belt"),
         Collections.emptyList(),
         "belts seat query no rescue");
        eq(gateExplicit("Fairuz belts", "fairuz belted"),
         Collections.emptyList(),
         "belts belted query no rescue");
        eq(gateExplicit("פיירוז חגורות", "פיירוז חגור"),
         Collections.emptyList(),
         "belts hagur query no rescue");
        eq(gateExplicit("פיירוז חגורות",
         "פיירוז חגורת בטיחות"),
         Collections.emptyList(),
         "belts seat he query no rescue");
        ok(!Net.beltsNoiseHit("פיירוז חגור", "פיירוז"),
         "belts he hagur title not noise");
        ok(!Net.beltsNoiseHit("فيروز حزام الأمان", "פיירוז"),
         "belts ar seat title not noise");
        ok(!Net.beltsExplicitQuery("fairuz seat belt"),
         "belts seat not explicit");
        ok(!Net.beltsExplicitQuery("فيروز حزام الأمان"),
         "belts seat ar not explicit");
        ok(!Net.beltsExplicitQuery("פיירוז חגור"),
         "belts hagur not explicit");

        // חגורות אינן גרסה קצרה; חגורות קצרות כבגד
        // אינן סמן קצר. גבול כן: חגורה קצרה/حزام قصير/
        // short belt עדיין מסומנים ב־Logic (חריג־בגד שם
        // שייך ל־Logic, לא נגעתי בו בסבב זה) — בשער כאן
        // הם נדחים כרעש־חגורות בלי בקשה מפורשת.
        ok(!Logic.hasShortVersionMarker(
         song("Fairuz belts")),
         "belts not short marker latin");
        ok(!Logic.hasShortVersionMarker(
         song("Fairuz belt")),
         "belts not short marker belt");
        ok(!Logic.hasShortVersionMarker(
         song("فيروز أحزمة")),
         "belts not short marker ar");
        ok(!Logic.hasShortVersionMarker(
         song("فيروز حزام")),
         "belts not short marker ar belt");
        ok(!Logic.hasShortVersionMarker(
         song("פיירוז חגורות קצרות")),
         "belts short-belts he not short marker");
        ok(!Logic.wantsShortVersionQuery("fairuz belts"),
         "belts not short query");
        ok(!Logic.wantsShortVersionQuery("fairuz belt"),
         "belts not short query belt");
        ok(!Logic.wantsShortVersionQuery("פיירוז חגורות"),
         "belts not short query he");
        ok(!Logic.wantsShortVersionQuery("פיירוז חגורה"),
         "belts not short query he belt");
        ok(!Logic.wantsShortVersionQuery("فيروز أحزمة"),
         "belts not short query ar");
        return count;
    }
}
