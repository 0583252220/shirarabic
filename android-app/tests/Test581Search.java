package com.shirarabic.app;
import java.util.*;
// Search tests 58.1: shoes on the singer's name, closed
// uniformly in Net (gate/suggestions/albums/artist page)
// in every script, like sunglasses in 58.0.
public final class Test581Search {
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
        for (Song s : Net.shoesArabicOnly(
                Arrays.asList(song(title)),
                arabicQuery, rawQuery)) {
            out.add(s.titleAr);
        }
        return out;
    }
    private static List<String> gateExplicit(String title,
                                             String raw) {
        return gate(title,
                Net.shoesQueryToArabic(raw,
                        Logic.queryToArabic(raw)), raw);
    }

    public static int run() {
        count = 0;
        // נעליים על שם הזמר נדחות בכל כתב, כולל תחיליות
        // מחוברות וצורת صورة X
        String[] noise = {"فيروز أحذية",
         "فيروز بالأحذية", "فيروز والأحذية",
         "فيروز للأحذية", "فيروز حذاء", "فيروز الحذاء",
         "فيروز بحذاء", "أحذية فيروز",
         "فيروز صورة أحذية", "فيروز صور حذاء",
         "فيروز حذاء رياضي", "فيروز أحذية رياضية",
         "فيروز كوتشي", "فيروز جزمة",
         "Fairuz shoes", "Fairuz shoe",
         "Fairuz sneakers", "Fairuz footwear",
         "Fairuz shoes photo",
         "פיירוז נעליים", "פיירוז בנעליים",
         "פיירוז לנעליים", "פיירוז הנעליים",
         "פיירוז ובנעליים", "פיירוז נעלי ספורט",
         "פיירוז סניקרס", "פיירוז תמונת נעליים",
         "פיירוז נעל"};
        for (String t : noise) {
            ok(Net.shoesNoiseHit(t, "פיירוז"),
             "shoes noise " + t);
            ok(Net.shoesPlaylistNoise(t, "פיירוז"),
             "shoes album " + t);
            eq(gate(t, "فيروز", "פיירוז"),
             Collections.emptyList(), "shoes gate " + t);
        }
        eq(Net.shoesCleanSuggestions(Arrays.asList(
         "فيروز أحذية", "Fairuz shoes", "פיירוז נעליים",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("فيروز نسم علينا الهوى"),
         "shoes suggestions");
        ok(!Net.shoesPlaylistBelongs(
         "ألبوم فيروز أحذية", "", "فيروز", "פיירוז",
         false), "shoes artist album ar");
        ok(!Net.shoesPlaylistBelongs(
         "אלבום פיירוז נעליים", "", "فيروز", "פיירוז",
         false), "shoes artist album he");
        ok(!Net.shoesPlaylistBelongs(
         "Fairuz shoes album", "", "فيروز", "פיירוז",
         false), "shoes artist album latin");
        ok(!Net.shoesPlaylistBelongs(
         "ألبوم فيروز صورة أحذية", "", "فيروز",
         "פיירוז", false), "shoes artist album photo");
        ok(Net.shoesPlaylistBelongs(
         "ألبوم فيروز نسم علينا الهوى", "", "فيروز",
         "פיירוז", false), "shoes artist album real kept");
        ok(Net.shoesPlaylistBelongs(
         "ألبوم فيروز نسم تصميم الأحذية", "", "فيروز",
         "פיירוז", false),
         "shoes artist album credit kept");
        ok(Net.shoesPlaylistBelongs(
         "אלבום פיירוז נסם עיצוב נעליים", "", "فيروز",
         "פיירוז", false),
         "shoes artist album he credit kept");
        ok(!Net.shoesPlaylistNoise(
         "ألبوم فيروز نسم تصميم الأحذية", "فيروز"),
         "shoes album credit not noise");

        // בקשה מפורשת בכל כתב נשמרת בין־כתבית
        String[][] explicit = {
         {"فيروز أحذية", "fairuz shoes"},
         {"Fairuz shoes", "פיירוז נעליים"},
         {"פיירוז נעליים", "فيروز أحذية"},
         {"فيروز صورة أحذية", "fairuz shoes"},
         {"Fairuz shoes photo", "פיירוז תמונת נעליים"},
         {"فيروز أحذية", "פיירוז בנעליים"},
         {"פיירוז נעלי ספורט", "fairuz sneakers"},
         {"فيروز أحذية رياضية", "פיירוז נעלי ספורט"}};
        for (String[] e : explicit) {
            ok(!Net.shoesNoiseHit(e[0], e[1]),
             "shoes explicit noise " + e[0] + " <- " + e[1]);
            eq(gateExplicit(e[0], e[1]),
             Arrays.asList(e[0]),
             "shoes explicit gate " + e[0] + " <- " + e[1]);
        }
        eq(Net.shoesCleanSuggestions(Arrays.asList(
         "فيروز صورة أحذية", "فيروز نسم علينا الهوى"),
         "fairuz shoes"),
         Arrays.asList("فيروز صورة أحذية",
          "فيروز نسم علينا الهوى"),
         "shoes explicit suggestions kept");
        ok(!Net.shoesPlaylistNoise(
         "ألبوم فيروز صورة أحذية", "fairuz shoes"),
         "shoes explicit album kept");

        // לא מצילה רעש אחר ולהפך
        String[][] other = {
         {"فيروز ملصقات", "fairuz shoes"},
         {"Fairuz shoes", "fairuz sticker"},
         {"Fairuz wallpaper", "fairuz shoes"},
         {"Fairuz shoes", "fairuz wallpaper"},
         {"فيروز صور", "fairuz shoes"},
         {"Fairuz shoes", "fairuz photos"},
         {"فيروز صورة أحذية", "فيروز صور"},
         {"Fairuz design", "fairuz shoes design"},
         {"فيروز تصميم", "فيروز تصميم الأحذية"},
         {"פיירוז עיצוב", "פיירוז עיצוב נעליים"},
         {"فيروز أحذية مقابلة", "fairuz shoes"},
         {"فيروز أحذية ملصقات", "fairuz shoes"},
         {"فيروز عطر", "fairuz shoes"},
         {"Fairuz shoes", "fairuz perfume"},
         {"فيروز أزياء", "fairuz shoes"},
         {"Fairuz shoes", "fairuz fashion"}};
        for (String[] e : other) {
            eq(gateExplicit(e[0], e[1]),
             Collections.emptyList(),
             "shoes other gate " + e[0] + " <- " + e[1]);
            eq(Net.shoesCleanSuggestions(Arrays.asList(
             e[0], "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList("فيروز نسم علينا الهوى"),
             "shoes other sugg " + e[0] + " <- " + e[1]);
        }

        // כוונות בלי ערבית מזויפת
        ok(Net.shoesQueryToArabic("fairuz shoes",
         Logic.queryToArabic("fairuz shoes"))
         .contains("أحذية"), "shoes intent latin");
        ok(!Net.shoesQueryToArabic("fairuz shoes",
         Logic.queryToArabic("fairuz shoes"))
         .contains("شويس"), "shoes intent no fake latin");
        ok(Net.shoesQueryToArabic("fairuz sneakers",
         Logic.queryToArabic("fairuz sneakers"))
         .contains("أحذية رياضية"),
         "shoes intent sneakers");
        ok(Net.shoesQueryToArabic("fairuz shoes photo",
         Logic.queryToArabic("fairuz shoes photo"))
         .contains("صورة أحذية"), "shoes intent photo");
        ok(Net.shoesQueryToArabic("fairuz shoes design",
         Logic.queryToArabic("fairuz shoes design"))
         .contains("تصميم الأحذية"),
         "shoes intent design");
        ok(Net.shoesQueryToArabic("פיירוז נעליים",
         Logic.queryToArabic("פיירוז נעליים"))
         .contains("أحذية"), "shoes intent he");
        ok(!Net.shoesQueryToArabic("פיירוז נעליים",
         Logic.queryToArabic("פיירוז נעליים"))
         .contains("نعلييم"), "shoes intent no fake he");
        ok(Net.shoesQueryToArabic("פיירוז בנעליים",
         Logic.queryToArabic("פיירוז בנעליים"))
         .contains("أحذية"), "shoes intent he prefixed");
        ok(Net.shoesQueryToArabic("פיירוז נעלי ספורט",
         Logic.queryToArabic("פיירוז נעלי ספורט"))
         .contains("أحذية رياضية"),
         "shoes intent he sneakers");
        ok(Net.shoesQueryToArabic("פיירוז תמונת נעליים",
         Logic.queryToArabic("פיירוז תמונת נעליים"))
         .contains("صورة أحذية"),
         "shoes intent he photo");
        ok(Net.shoesQueryToArabic("פיירוז עיצוב נעליים",
         Logic.queryToArabic("פיירוז עיצוב נעליים"))
         .contains("تصميم الأحذية"),
         "shoes intent he design");

        // עוברים: שיר אמיתי, פריד חכאית גרמי, אקפלה,
        // שמע־בלבד, radio edit, קרדיט־עיצוב, מילה־בשיר
        String[] keep = {"فيروز نسم علينا الهوى",
         "فيروز نسم علينا الهوى بدون موسيقى",
         "فيروز صوت فقط", "Fairuz radio edit",
         "فيروز نسم علينا الهوى تصميم الأحذية",
         "Fairuz shoes design", "פיירוז עיצוב נעליים",
         "فيروز قدم", "فيروز خطوة", "Fairuz feet",
         "Fairuz steps", "פיירוז רגליים",
         "פיירוז צעדים"};
        for (String k : keep) {
            ok(!Net.shoesNoiseHit(k, "פיירוז"),
             "shoes keep noise " + k);
            eq(gate(k, "فيروز", "פיירוז"),
             Arrays.asList(k), "shoes keep gate " + k);
        }
        eq(gate("فريد الأطرش حكاية غرامي",
         "فريد الأطرش", "פריד אל־אטרש"),
         Arrays.asList("فريد الأطرش حكاية غرامي"),
         "shoes farid gate kept");
        eq(Net.shoesCleanSuggestions(Arrays.asList(
         "Fairuz shoes design", "فيروز نسم علينا الهوى"),
         "פיירוז"),
         Arrays.asList("Fairuz shoes design",
          "فيروز نسم علينا الهوى"),
         "shoes credit suggestion kept");

        // נעליים אינן גרסה קצרה
        ok(!Logic.hasShortVersionMarker(
         song("Fairuz shoes")),
         "shoes not short marker latin");
        ok(!Logic.hasShortVersionMarker(
         song("فيروز أحذية")),
         "shoes not short marker ar");
        ok(!Logic.wantsShortVersionQuery("fairuz shoes"),
         "shoes not short query");
        ok(!Logic.wantsShortVersionQuery("פיירוז נעליים"),
         "shoes not short query he");
        return count;
    }
}
