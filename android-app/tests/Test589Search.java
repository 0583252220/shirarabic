package com.shirarabic.app;
import java.util.*;
// Search tests 58.9: scarves/headscarves on the
// singer's name, closed uniformly in Net (gate/
// suggestions/albums/artist page) in every script,
// like shoes in 58.1, bags in 58.2, watches in 58.3,
// hats in 58.4, shirts in 58.5, dresses/skirts in
// 58.6, pants/jeans in 58.7 and coats/jackets in
// 58.8. طرف المنديل/קצה המטפחת and the Hebrew verb
// שאל are song words, not commercial scarves.
public final class Test589Search {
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
        for (Song s : Net.scarfArabicOnly(
                Arrays.asList(song(title)),
                arabicQuery, rawQuery)) {
            out.add(s.titleAr);
        }
        return out;
    }
    private static List<String> gateExplicit(String title,
                                             String raw) {
        return gate(title,
                Net.scarfQueryToArabic(raw,
                        Logic.queryToArabic(raw)), raw);
    }

    public static int run() {
        count = 0;
        // צעיפים/מטפחות על שם הזמר נדחים בכל כתב, כולל
        // תחיליות מחוברות, סמיכות وشاح فيروز/צעיפי חורף
        // וצורת صورة X
        String[] noise = {"فيروز وشاح",
         "فيروز أوشحة", "وشاح فيروز", "أوشحة فيروز",
         "فيروز شال", "فيروز شالات", "شال فيروز",
         "فيروز منديل", "فيروز مناديل", "منديل فيروز",
         "فيروز طرحة", "فيروز طرحات", "طرحة فيروز",
         "فيروز صورة وشاح", "فيروز صور أوشحة",
         "فيروز صورة شال", "فيروز صورة منديل",
         "فيروز صورة طرحة",
         "فيروز بوشاح", "فيروز والوشاح",
         "فيروز للأوشحة", "فيروز بالأوشحة",
         "فيروز بالشال", "فيروز والشالات",
         "فيروز بمنديل", "فيروز للمناديل",
         "فيروز بالطرحة", "فيروز للطرحات",
         "Fairuz scarf", "Fairuz scarves",
         "Fairuz shawl", "Fairuz shawls",
         "Fairuz headscarf", "Fairuz headscarves",
         "Fairuz kerchief",
         "Fairuz scarf photo", "Fairuz scarves photo",
         "Fairuz shawl photo", "Fairuz headscarf photo",
         "פיירוז צעיף", "פיירוז צעיפים",
         "פיירוז בצעיפים", "פיירוז הצעיפים",
         "פיירוז לצעיפים", "פיירוז וצעיפים",
         "פיירוז הצעיף", "פיירוז בצעיף",
         "פיירוז צעיפי חורף",
         "פיירוז מטפחת", "פיירוז מטפחות",
         "פיירוז במטפחות", "פיירוז המטפחות",
         "פיירוז למטפחות", "פיירוז המטפחת",
         "פיירוז במטפחת",
         "פיירוז תמונת צעיף", "פיירוז תמונות צעיפים",
         "פיירוז תמונת מטפחת", "פיירוז תמונות מטפחות"};
        for (String t : noise) {
            ok(Net.scarfNoiseHit(t, "פיירוז"),
             "scarf noise " + t);
            ok(Net.scarfPlaylistNoise(t, "פיירוז"),
             "scarf album " + t);
            eq(gate(t, "فيروز", "פיירוז"),
             Collections.emptyList(), "scarf gate " + t);
        }
        eq(Net.scarfCleanSuggestions(Arrays.asList(
         "فيروز أوشحة", "Fairuz scarf", "פיירוז צעיפים",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("فيروز نسم علينا الهوى"),
         "scarf suggestions");
        ok(Net.scarfAwareScore(song("Fairuz scarf"),
         "فيروز", "פיירוז") == -100, "scarf score noise");
        ok(!Net.scarfPlaylistBelongs(
         "ألبوم فيروز أوشحة", "", "فيروز", "פיירוז",
         false), "scarf artist album ar");
        ok(!Net.scarfPlaylistBelongs(
         "אלבום פיירוז צעיפים", "", "فيروز", "פיירוז",
         false), "scarf artist album he");
        ok(!Net.scarfPlaylistBelongs(
         "Fairuz scarf album", "", "فيروز", "פיירוז",
         false), "scarf artist album latin");
        ok(!Net.scarfPlaylistBelongs(
         "ألبوم فيروز صورة وشاح", "", "فيروز",
         "פיירוז", false), "scarf artist album photo");
        ok(Net.scarfPlaylistBelongs(
         "ألبوم فيروز نسم علينا الهوى", "", "فيروز",
         "פיירוז", false), "scarf artist album real kept");
        ok(Net.scarfPlaylistBelongs(
         "ألبوم فيروز نسم تصميم الوشاح", "", "فيروز",
         "פיירוז", false),
         "scarf artist album credit kept");
        ok(Net.scarfPlaylistBelongs(
         "אלבום פיירוז נסם עיצוב צעיף", "", "فيروز",
         "פיירוז", false),
         "scarf artist album he credit kept");
        ok(!Net.scarfPlaylistNoise(
         "ألبوم فيروز نسم تصميم الوشاح", "فيروز"),
         "scarf album credit not noise");

        // בקשה מפורשת בכל כתב נשמרת בין־כתבית
        String[][] explicit = {
         {"فيروز وشاح", "fairuz scarf"},
         {"Fairuz scarf", "פיירוז צעיף"},
         {"פיירוז צעיפים", "فيروز أوشحة"},
         {"فيروز صورة وشاح", "fairuz scarf"},
         {"Fairuz scarf photo", "פיירוז תמונת צעיף"},
         {"فيروز أوشحة", "פיירוז בצעיפים"},
         {"פיירוז מטפחת", "fairuz headscarf"},
         {"فيروز طرحة", "פיירוז צעיפים"},
         {"Fairuz shawl", "فيروز شال"},
         {"فيروز منديل", "fairuz kerchief"},
         {"פיירוז מטפחות", "فيروز طرحات"},
         {"وشاح فيروز", "fairuz scarves"}};
        for (String[] e : explicit) {
            ok(!Net.scarfNoiseHit(e[0], e[1]),
             "scarf explicit noise " + e[0] + " <- " + e[1]);
            eq(gateExplicit(e[0], e[1]),
             Arrays.asList(e[0]),
             "scarf explicit gate " + e[0] + " <- " + e[1]);
        }
        eq(Net.scarfCleanSuggestions(Arrays.asList(
         "فيروز صورة وشاح", "فيروز نسم علينا الهوى"),
         "fairuz scarf"),
         Arrays.asList("فيروز صورة وشاح",
          "فيروز نسم علينا الهوى"),
         "scarf explicit suggestions kept");
        // הצעות כשהקורא שלח רק שאילתה מומרת
        // (صعيفيم/سكارف/سكارفيس/مطفحوت)
        eq(Net.scarfCleanSuggestions(Arrays.asList(
         "فيروز أوشحة", "فيروز نسم علينا الهوى"),
         "فيروز صعيفيم"),
         Arrays.asList("فيروز أوشحة",
          "فيروز نسم علينا الهوى"),
         "scarf converted he suggestions kept");
        eq(Net.scarfCleanSuggestions(Arrays.asList(
         "Fairuz scarf", "فيروز نسم علينا الهوى"),
         "فيروز سكارف"),
         Arrays.asList("Fairuz scarf",
          "فيروز نسم علينا الهوى"),
         "scarf converted latin suggestions kept");
        eq(Net.scarfCleanSuggestions(Arrays.asList(
         "فيروز أوشحة", "فيروز نسم علينا الهوى"),
         "فيروز سكارفيس"),
         Arrays.asList("فيروز أوشحة",
          "فيروز نسم علينا الهوى"),
         "scarf converted scarves suggestions kept");
        eq(Net.scarfCleanSuggestions(Arrays.asList(
         "فيروز طرحات", "فيروز نسم علينا الهوى"),
         "فيروز مطفحوت"),
         Arrays.asList("فيروز طرحات",
          "فيروز نسم علينا الهوى"),
         "scarf converted he headscarves sugg kept");
        ok(!Net.scarfPlaylistNoise(
         "ألبوم فيروز صورة وشاح", "fairuz scarf"),
         "scarf explicit album kept");
        // בקשה מפורשת לשתי משפחות שומרת את שתיהן
        eq(gate("Fairuz scarf coat",
         Net.familyQueryToArabic("fairuz scarf coat",
          Logic.queryToArabic("fairuz scarf coat")),
         "fairuz scarf coat"),
         Arrays.asList("Fairuz scarf coat"),
         "scarf+coat explicit both kept");
        eq(gate("Fairuz scarf pants",
         Net.familyQueryToArabic("fairuz scarf pants",
          Logic.queryToArabic("fairuz scarf pants")),
         "fairuz scarf pants"),
         Arrays.asList("Fairuz scarf pants"),
         "scarf+pants explicit both kept");
        eq(gate("Fairuz scarf dress",
         Net.familyQueryToArabic("fairuz scarf dress",
          Logic.queryToArabic("fairuz scarf dress")),
         "fairuz scarf dress"),
         Arrays.asList("Fairuz scarf dress"),
         "scarf+dress explicit both kept");
        eq(gate("Fairuz scarf shirt",
         Net.familyQueryToArabic("fairuz scarf shirt",
          Logic.queryToArabic("fairuz scarf shirt")),
         "fairuz scarf shirt"),
         Arrays.asList("Fairuz scarf shirt"),
         "scarf+shirt explicit both kept");
        eq(gate("Fairuz scarf hat",
         Net.familyQueryToArabic("fairuz scarf hat",
          Logic.queryToArabic("fairuz scarf hat")),
         "fairuz scarf hat"),
         Arrays.asList("Fairuz scarf hat"),
         "scarf+hat explicit both kept");
        eq(gate("Fairuz scarf watch",
         Net.familyQueryToArabic("fairuz scarf watch",
          Logic.queryToArabic("fairuz scarf watch")),
         "fairuz scarf watch"),
         Arrays.asList("Fairuz scarf watch"),
         "scarf+watch explicit both kept");
        eq(gate("Fairuz scarf handbag",
         Net.familyQueryToArabic("fairuz scarf handbag",
          Logic.queryToArabic("fairuz scarf handbag")),
         "fairuz scarf handbag"),
         Arrays.asList("Fairuz scarf handbag"),
         "scarf+bags explicit both kept");
        eq(gate("Fairuz scarf shoes",
         Net.familyQueryToArabic("fairuz scarf shoes",
          Logic.queryToArabic("fairuz scarf shoes")),
         "fairuz scarf shoes"),
         Arrays.asList("Fairuz scarf shoes"),
         "scarf+shoes explicit both kept");
        eq(gate("פיירוז צעיפים מעילים",
         Net.familyQueryToArabic("פיירוז צעיפים מעילים",
          Logic.queryToArabic("פיירוז צעיפים מעילים")),
         "פיירוז צעיפים מעילים"),
         Arrays.asList("פיירוז צעיפים מעילים"),
         "scarf+coat he explicit both kept");
        eq(gate("פיירוז מטפחות מכנסיים",
         Net.familyQueryToArabic("פיירוז מטפחות מכנסיים",
          Logic.queryToArabic("פיירוז מטפחות מכנסיים")),
         "פיירוז מטפחות מכנסיים"),
         Arrays.asList("פיירוז מטפחות מכנסיים"),
         "scarf+pants he explicit both kept");

        // לא מצילה רעש אחר ולהפך, כולל אחים
        // (מעילים/מכנסיים/שמלות/חולצות/כובעים/שעונים/
        // תיקים/נעליים/בושם/אופנה/ראיון)
        String[][] other = {
         {"فيروز ملصقات", "fairuz scarf"},
         {"Fairuz scarf", "fairuz sticker"},
         {"Fairuz wallpaper", "fairuz scarf"},
         {"Fairuz scarf", "fairuz wallpaper"},
         {"فيروز صور", "fairuz scarf"},
         {"Fairuz scarf", "fairuz photos"},
         {"فيروز صورة وشاح", "فيروز صور"},
         {"Fairuz design", "fairuz scarf design"},
         {"فيروز تصميم", "فيروز تصميم الوشاح"},
         {"פיירוז עיצוב", "פיירוז עיצוב צעיף"},
         {"فيروز وشاح مقابلة", "fairuz scarf"},
         {"Fairuz scarf", "fairuz interview"},
         {"فيروز وشاح ملصقات", "fairuz scarf"},
         {"فيروز عطر", "fairuz scarf"},
         {"Fairuz scarf", "fairuz perfume"},
         {"فيروز أزياء", "fairuz scarf"},
         {"Fairuz scarf", "fairuz fashion"},
         {"فيروز أحذية", "fairuz scarf"},
         {"Fairuz scarf", "fairuz shoes"},
         {"فيروز حقائب", "fairuz scarf"},
         {"Fairuz scarf", "fairuz handbag"},
         {"فيروز ساعات", "fairuz scarf"},
         {"Fairuz scarf", "fairuz watch"},
         {"فيروز قبعات", "fairuz scarf"},
         {"Fairuz scarf", "fairuz hat"},
         {"فيروز قميص", "fairuz scarf"},
         {"Fairuz scarf", "fairuz shirt"},
         {"فيروز فستان", "fairuz scarf"},
         {"Fairuz scarf", "fairuz dress"},
         {"فيروز بناطيل", "fairuz scarf"},
         {"Fairuz scarf", "fairuz pants"},
         {"فيروز معاطف", "fairuz scarf"},
         {"Fairuz scarf", "fairuz coat"},
         {"פיירוז נעליים", "פיירוז צעיפים"},
         {"פיירוז צעיפים", "פיירוז תיקים"},
         {"פיירוז צעיפים", "פיירוז שעונים"},
         {"פיירוז צעיפים", "פיירוז כובעים"},
         {"פיירוז חולצות", "פיירוז צעיפים"},
         {"פיירוז צעיפים", "פיירוז חולצות"},
         {"פיירוז שמלות", "פיירוז צעיפים"},
         {"פיירוז צעיפים", "פיירוז שמלות"},
         {"פיירוז מכנסיים", "פיירוז צעיפים"},
         {"פיירוז צעיפים", "פיירוז מכנסיים"},
         {"פיירוז מעילים", "פיירוז צעיפים"},
         {"פיירוז צעיפים", "פיירוז מעילים"}};
        for (String[] e : other) {
            eq(gateExplicit(e[0], e[1]),
             Collections.emptyList(),
             "scarf other gate " + e[0] + " <- " + e[1]);
            eq(Net.scarfCleanSuggestions(Arrays.asList(
             e[0], "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList("فيروز نسم علينا الهوى"),
             "scarf other sugg " + e[0] + " <- " + e[1]);
        }

        // כוונות בלי ערבית מזויפת
        ok(Net.scarfQueryToArabic("fairuz scarf",
         Logic.queryToArabic("fairuz scarf"))
         .contains("وشاح"), "scarf intent scarf");
        ok(!Net.scarfQueryToArabic("fairuz scarf",
         Logic.queryToArabic("fairuz scarf"))
         .contains("سكارف"), "scarf intent no fake latin");
        ok(Net.scarfQueryToArabic("fairuz scarves",
         Logic.queryToArabic("fairuz scarves"))
         .contains("أوشحة"), "scarf intent scarves");
        ok(!Net.scarfQueryToArabic("fairuz scarves",
         Logic.queryToArabic("fairuz scarves"))
         .contains("سكارفيس"),
         "scarf intent scarves no fake");
        ok(Net.scarfQueryToArabic("fairuz shawl",
         Logic.queryToArabic("fairuz shawl"))
         .contains("شال"), "scarf intent shawl");
        ok(!Net.scarfQueryToArabic("fairuz shawl",
         Logic.queryToArabic("fairuz shawl"))
         .contains("شاول"), "scarf intent shawl no fake");
        ok(Net.scarfQueryToArabic("fairuz shawls",
         Logic.queryToArabic("fairuz shawls"))
         .contains("شالات"), "scarf intent shawls");
        ok(Net.scarfQueryToArabic("fairuz headscarf",
         Logic.queryToArabic("fairuz headscarf"))
         .contains("طرحة"), "scarf intent headscarf");
        ok(!Net.scarfQueryToArabic("fairuz headscarf",
         Logic.queryToArabic("fairuz headscarf"))
         .contains("هيادسكارف"),
         "scarf intent headscarf no fake");
        ok(Net.scarfQueryToArabic("fairuz headscarves",
         Logic.queryToArabic("fairuz headscarves"))
         .contains("طرحات"), "scarf intent headscarves");
        ok(Net.scarfQueryToArabic("fairuz kerchief",
         Logic.queryToArabic("fairuz kerchief"))
         .contains("منديل"), "scarf intent kerchief");
        ok(Net.scarfQueryToArabic("fairuz scarf photo",
         Logic.queryToArabic("fairuz scarf photo"))
         .contains("صورة وشاح"), "scarf intent photo");
        ok(Net.scarfQueryToArabic("fairuz shawl photo",
         Logic.queryToArabic("fairuz shawl photo"))
         .contains("صورة شال"),
         "scarf intent shawl photo");
        ok(Net.scarfQueryToArabic("fairuz scarf design",
         Logic.queryToArabic("fairuz scarf design"))
         .contains("تصميم الوشاح"),
         "scarf intent design");
        ok(Net.scarfQueryToArabic("fairuz headscarf design",
         Logic.queryToArabic("fairuz headscarf design"))
         .contains("تصميم الطرحة"),
         "scarf intent headscarf design");
        ok(Net.scarfQueryToArabic("פיירוז צעיף",
         Logic.queryToArabic("פיירוז צעיף"))
         .contains("وشاح"), "scarf intent he");
        ok(!Net.scarfQueryToArabic("פיירוז צעיף",
         Logic.queryToArabic("פיירוז צעיף"))
         .contains("صعيف"), "scarf intent no fake he");
        ok(Net.scarfQueryToArabic("פיירוז צעיפים",
         Logic.queryToArabic("פיירוז צעיפים"))
         .contains("أوشحة"), "scarf intent he plural");
        ok(!Net.scarfQueryToArabic("פיירוז צעיפים",
         Logic.queryToArabic("פיירוז צעיפים"))
         .contains("صعيفيم"),
         "scarf intent he plural no fake");
        ok(Net.scarfQueryToArabic("פיירוז בצעיפים",
         Logic.queryToArabic("פיירוז בצעיפים"))
         .contains("أوشحة"),
         "scarf intent he prefixed");
        ok(Net.scarfQueryToArabic("פיירוז הצעיפים",
         Logic.queryToArabic("פיירוז הצעיפים"))
         .contains("أوشحة"), "scarf intent he definite");
        ok(Net.scarfQueryToArabic("פיירוז מטפחת",
         Logic.queryToArabic("פיירוז מטפחת"))
         .contains("طرحة"), "scarf intent he headscarf");
        ok(!Net.scarfQueryToArabic("פיירוז מטפחת",
         Logic.queryToArabic("פיירוז מטפחת"))
         .contains("مطفحت"),
         "scarf intent he headscarf no fake");
        ok(Net.scarfQueryToArabic("פיירוז מטפחות",
         Logic.queryToArabic("פיירוז מטפחות"))
         .contains("طرحات"),
         "scarf intent he headscarves");
        ok(Net.scarfQueryToArabic("פיירוז תמונת צעיף",
         Logic.queryToArabic("פיירוז תמונת צעיף"))
         .contains("صورة وشاح"),
         "scarf intent he photo");
        ok(Net.scarfQueryToArabic("פיירוז תמונת מטפחת",
         Logic.queryToArabic("פיירוז תמונת מטפחת"))
         .contains("صورة طرحة"),
         "scarf intent he headscarf photo");
        ok(Net.scarfQueryToArabic("פיירוז עיצוב צעיף",
         Logic.queryToArabic("פיירוז עיצוב צעיף"))
         .contains("تصميم الوشاح"),
         "scarf intent he design");
        ok(Net.scarfQueryToArabic("פיירוז עיצוב מטפחת",
         Logic.queryToArabic("פיירוז עיצוב מטפחת"))
         .contains("تصميم الطرحة"),
         "scarf intent he headscarf design");
        ok(Net.scarfQueryToArabic("فيروز منديل",
         Logic.queryToArabic("فيروز منديل"))
         .contains("منديل"), "scarf intent mandil kept");
        ok(Net.scarfQueryToArabic("فيروز مناديل",
         Logic.queryToArabic("فيروز مناديل"))
         .contains("مناديل"),
         "scarf intent mandil plural kept");
        ok(Net.familyQueryToArabic("fairuz scarf coat",
         Logic.queryToArabic("fairuz scarf coat"))
         .contains("وشاح"), "scarf intent family scarf");
        ok(Net.familyQueryToArabic("fairuz scarf coat",
         Logic.queryToArabic("fairuz scarf coat"))
         .contains("معطف"), "scarf intent family coat");
        ok(Net.familyQueryToArabic("פיירוז צעיפים מעילים",
         Logic.queryToArabic("פיירוז צעיפים מעילים"))
         .contains("أوشحة"),
         "scarf intent family he scarf");
        ok(Net.familyQueryToArabic("פיירוז צעיפים מעילים",
         Logic.queryToArabic("פיירוז צעיפים מעילים"))
         .contains("معاطف"),
         "scarf intent family he coat");

        // עוברים: שיר אמיתי, פריד חכאית גרמי, אקפלה,
        // שמע־בלבד, radio edit, קרדיט־עיצוב, מילה־בשיר
        String[] keep = {"فيروز نسم علينا الهوى",
         "فيروز نسم علينا الهوى بدون موسيقى",
         "فيروز صوت فقط", "Fairuz radio edit",
         "Fairuz a cappella", "פיירוז אקפלה",
         "فيروز نسم علينا الهوى تصميم الوشاح",
         "Fairuz scarf design", "פיירוז עיצוב צעיף",
         "فيروز لوحي بطرف المنديل",
         "فيروز طرف المنديل", "פיירוז קצה המטפחת",
         "فيروز فستان النوم", "פיירוז שמלת לילה",
         "Fairuz night dress", "فيروز قميص يوسف",
         "פיירוז חולצת לילה", "Fairuz pantsuit",
         "فيروز برد الشتاء", "פיירוז חורף",
         "Fairuz winter", "Fairuz coat of arms"};
        for (String k : keep) {
            ok(!Net.scarfNoiseHit(k, "פיירוז"),
             "scarf keep noise " + k);
            eq(gate(k, "فيروز", "פיירוז"),
             Arrays.asList(k), "scarf keep gate " + k);
        }
        // שיר طرف المنديل נמצא גם בחיפוש הצירוף עצמו
        eq(gateExplicit("فيروز لوحي بطرف المنديل",
         "فيروز طرف المنديل"),
         Arrays.asList("فيروز لوحي بطرف المنديل"),
         "scarf song phrase ar search kept");
        eq(gateExplicit("فيروز لوحي بطرف المنديل",
         "פיירוז קצה המטפחת"),
         Arrays.asList("فيروز لوحي بطرف المنديل"),
         "scarf song phrase he search kept");
        ok(Net.scarfQueryToArabic("פיירוז קצה המטפחת",
         Logic.queryToArabic("פיירוז קצה המטפחת"))
         .contains("طرف المنديل"),
         "scarf song phrase he intent real arabic");
        eq(gate("فريد الأطرش حكاية غرامي",
         "فريد الأطرش", "פריד אל־אטרש"),
         Arrays.asList("فريد الأطرش حكاية غرامي"),
         "scarf farid gate kept");
        eq(Net.scarfCleanSuggestions(Arrays.asList(
         "Fairuz scarf design",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("Fairuz scarf design",
          "فيروز نسم علينا الهوى"),
         "scarf credit suggestion kept");

        // מילה־בשיר/פועל בשאילתה לא מצילים צעיפים
        // מסחריים, ולהפך צעיפים מפורשים לא הופכים אותה
        // לצעיפים
        eq(gateExplicit("فيروز وشاح",
         "فيروز طرف المنديل"),
         Collections.emptyList(),
         "scarf song phrase ar query no rescue");
        eq(gateExplicit("Fairuz scarf",
         "פיירוז קצה המטפחת"),
         Collections.emptyList(),
         "scarf song phrase he query no rescue");
        eq(gateExplicit("فيروز شال", "פיירוז שאל"),
         Collections.emptyList(),
         "scarf he verb query no rescue");
        ok(!Net.scarfNoiseHit("פיירוז שאל", "פיירוז"),
         "scarf he verb title not noise");

        // צעיפים אינם גרסה קצרה, גם צעיף קצר כבגד
        ok(!Logic.hasShortVersionMarker(
         song("Fairuz scarf")),
         "scarf not short marker latin");
        ok(!Logic.hasShortVersionMarker(
         song("Fairuz shawl")),
         "scarf not short marker shawl");
        ok(!Logic.hasShortVersionMarker(
         song("Fairuz short scarf")),
         "scarf short-scarf latin not short marker");
        ok(!Logic.hasShortVersionMarker(
         song("Fairuz short shawl")),
         "scarf short-shawl latin not short marker");
        ok(!Logic.hasShortVersionMarker(
         song("Fairuz short headscarf")),
         "scarf short-headscarf not short marker");
        ok(!Logic.hasShortVersionMarker(
         song("فيروز أوشحة")),
         "scarf not short marker ar");
        ok(!Logic.hasShortVersionMarker(
         song("فيروز وشاح قصير")),
         "scarf short-scarf ar not short marker");
        ok(!Logic.hasShortVersionMarker(
         song("فيروز طرحة قصيرة")),
         "scarf short-headscarf ar not short marker");
        ok(!Logic.hasShortVersionMarker(
         song("פיירוז צעיף קצר")),
         "scarf short-scarf he not short marker");
        ok(!Logic.hasShortVersionMarker(
         song("פיירוז מטפחת קצרה")),
         "scarf short-headscarf he not short marker");
        ok(!Logic.wantsShortVersionQuery("fairuz scarf"),
         "scarf not short query");
        ok(!Logic.wantsShortVersionQuery("fairuz scarves"),
         "scarf not short query scarves");
        ok(!Logic.wantsShortVersionQuery("fairuz shawl"),
         "scarf not short query shawl");
        ok(!Logic.wantsShortVersionQuery("פיירוז צעיפים"),
         "scarf not short query he");
        ok(!Logic.wantsShortVersionQuery("פיירוז מטפחת"),
         "scarf not short query he headscarf");
        ok(!Logic.wantsShortVersionQuery("فيروز أوشحة"),
         "scarf not short query ar");
        return count;
    }
}
