package com.shirarabic.app;
import java.util.*;
// Search tests 58.2: bags/handbags on the singer's name,
// closed uniformly in Net (gate/suggestions/albums/artist
// page) in every script, like shoes in 58.1.
public final class Test582Search {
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
        for (Song s : Net.bagsArabicOnly(
                Arrays.asList(song(title)),
                arabicQuery, rawQuery)) {
            out.add(s.titleAr);
        }
        return out;
    }
    private static List<String> gateExplicit(String title,
                                             String raw) {
        return gate(title,
                Net.bagsQueryToArabic(raw,
                        Logic.queryToArabic(raw)), raw);
    }

    public static int run() {
        count = 0;
        // תיקים על שם הזמר נדחים בכל כתב, כולל תחיליות
        // מחוברות וצורת صورة X
        String[] noise = {"فيروز حقيبة",
         "فيروز حقائب", "فيروز حقيبة يد",
         "فيروز شنطة", "فيروز شنط",
         "فيروز صورة حقيبة", "فيروز صور حقائب",
         "فيروز بحقيبة", "فيروز والحقيبة",
         "فيروز للحقائب", "فيروز بالحقائب",
         "فيروز والشنطة", "حقائب فيروز",
         "Fairuz handbag", "Fairuz handbags",
         "Fairuz bag", "Fairuz bags", "Fairuz purse",
         "Fairuz handbag photo", "Fairuz bag photo",
         "פיירוז תיק", "פיירוז תיקים",
         "פיירוז תיק יד", "פיירוז בתיקים",
         "פיירוז התיקים", "פיירוז לתיקים",
         "פיירוז ותיקים", "פיירוז התיק",
         "פיירוז בתיק", "פיירוז תמונת תיק",
         "פיירוז תמונות תיקים"};
        for (String t : noise) {
            ok(Net.bagsNoiseHit(t, "פיירוז"),
             "bags noise " + t);
            ok(Net.bagsPlaylistNoise(t, "פיירוז"),
             "bags album " + t);
            eq(gate(t, "فيروز", "פיירוז"),
             Collections.emptyList(), "bags gate " + t);
        }
        eq(Net.bagsCleanSuggestions(Arrays.asList(
         "فيروز حقائب", "Fairuz handbag", "פיירוז תיקים",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("فيروز نسم علينا الهوى"),
         "bags suggestions");
        ok(Net.bagsAwareScore(song("Fairuz handbag"),
         "فيروز", "פיירוז") == -100, "bags score noise");
        ok(!Net.bagsPlaylistBelongs(
         "ألبوم فيروز حقائب", "", "فيروز", "פיירוז",
         false), "bags artist album ar");
        ok(!Net.bagsPlaylistBelongs(
         "אלבום פיירוז תיקים", "", "فيروز", "פיירוז",
         false), "bags artist album he");
        ok(!Net.bagsPlaylistBelongs(
         "Fairuz handbag album", "", "فيروز", "פיירוז",
         false), "bags artist album latin");
        ok(!Net.bagsPlaylistBelongs(
         "ألبوم فيروز صورة حقيبة", "", "فيروز",
         "פיירוז", false), "bags artist album photo");
        ok(Net.bagsPlaylistBelongs(
         "ألبوم فيروز نسم علينا الهوى", "", "فيروز",
         "פיירוז", false), "bags artist album real kept");
        ok(Net.bagsPlaylistBelongs(
         "ألبوم فيروز نسم تصميم الحقائب", "", "فيروز",
         "פיירוז", false),
         "bags artist album credit kept");
        ok(Net.bagsPlaylistBelongs(
         "אלבום פיירוז נסם עיצוב תיקים", "", "فيروز",
         "פיירוז", false),
         "bags artist album he credit kept");
        ok(!Net.bagsPlaylistNoise(
         "ألبوم فيروز نسم تصميم الحقائب", "فيروز"),
         "bags album credit not noise");

        // בקשה מפורשת בכל כתב נשמרת בין־כתבית
        String[][] explicit = {
         {"فيروز حقيبة يد", "fairuz handbag"},
         {"Fairuz handbag", "פיירוז תיקים"},
         {"פיירוז תיקים", "فيروز حقائب"},
         {"فيروز صورة حقيبة", "fairuz handbag"},
         {"Fairuz handbag photo", "פיירוז תמונת תיק"},
         {"فيروز حقائب", "פיירוז בתיקים"},
         {"פיירוז תיק יד", "fairuz purse"},
         {"فيروز شنطة", "fairuz bag"},
         {"Fairuz bags", "فيروز حقائب"},
         {"פיירוז תיק", "fairuz bag"}};
        for (String[] e : explicit) {
            ok(!Net.bagsNoiseHit(e[0], e[1]),
             "bags explicit noise " + e[0] + " <- " + e[1]);
            eq(gateExplicit(e[0], e[1]),
             Arrays.asList(e[0]),
             "bags explicit gate " + e[0] + " <- " + e[1]);
        }
        eq(Net.bagsCleanSuggestions(Arrays.asList(
         "فيروز صورة حقيبة", "فيروز نسم علينا الهوى"),
         "fairuz handbag"),
         Arrays.asList("فيروز صورة حقيبة",
          "فيروز نسم علينا الهوى"),
         "bags explicit suggestions kept");
        ok(!Net.bagsPlaylistNoise(
         "ألبوم فيروز صورة حقيبة", "fairuz handbag"),
         "bags explicit album kept");
        // בקשה מפורשת לשתי המשפחות שומרת את שתיהן
        eq(gate("Fairuz shoes handbag",
         Net.familyQueryToArabic("fairuz shoes handbag",
          Logic.queryToArabic("fairuz shoes handbag")),
         "fairuz shoes handbag"),
         Arrays.asList("Fairuz shoes handbag"),
         "bags+shoes explicit both kept");

        // לא מצילה רעש אחר ולהפך, כולל אחים
        // (נעליים/בושם/אופנה/ראיון)
        String[][] other = {
         {"فيروز ملصقات", "fairuz handbag"},
         {"Fairuz handbag", "fairuz sticker"},
         {"Fairuz wallpaper", "fairuz handbag"},
         {"Fairuz handbag", "fairuz wallpaper"},
         {"فيروز صور", "fairuz handbag"},
         {"Fairuz handbag", "fairuz photos"},
         {"فيروز صورة حقيبة", "فيروز صور"},
         {"Fairuz design", "fairuz handbag design"},
         {"فيروز تصميم", "فيروز تصميم الحقائب"},
         {"פיירוז עיצוב", "פיירוז עיצוב תיקים"},
         {"فيروز حقيبة مقابلة", "fairuz handbag"},
         {"Fairuz handbag", "fairuz interview"},
         {"فيروز حقيبة ملصقات", "fairuz handbag"},
         {"فيروز عطر", "fairuz handbag"},
         {"Fairuz handbag", "fairuz perfume"},
         {"فيروز أزياء", "fairuz handbag"},
         {"Fairuz handbag", "fairuz fashion"},
         {"فيروز أحذية", "fairuz handbag"},
         {"Fairuz handbag", "fairuz shoes"},
         {"פיירוז נעליים", "פיירוז תיקים"},
         {"פיירוז תיקים", "פיירוז נעליים"}};
        for (String[] e : other) {
            eq(gateExplicit(e[0], e[1]),
             Collections.emptyList(),
             "bags other gate " + e[0] + " <- " + e[1]);
            eq(Net.bagsCleanSuggestions(Arrays.asList(
             e[0], "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList("فيروز نسم علينا الهوى"),
             "bags other sugg " + e[0] + " <- " + e[1]);
        }

        // כוונות בלי ערבית מזויפת
        ok(Net.bagsQueryToArabic("fairuz handbag",
         Logic.queryToArabic("fairuz handbag"))
         .contains("حقيبة يد"), "bags intent handbag");
        ok(!Net.bagsQueryToArabic("fairuz handbag",
         Logic.queryToArabic("fairuz handbag"))
         .contains("هاندباج"), "bags intent no fake latin");
        ok(Net.bagsQueryToArabic("fairuz handbags",
         Logic.queryToArabic("fairuz handbags"))
         .contains("حقائب يد"), "bags intent handbags");
        ok(Net.bagsQueryToArabic("fairuz bag",
         Logic.queryToArabic("fairuz bag"))
         .contains("حقيبة"), "bags intent bag");
        ok(Net.bagsQueryToArabic("fairuz bags",
         Logic.queryToArabic("fairuz bags"))
         .contains("حقائب"), "bags intent bags");
        ok(Net.bagsQueryToArabic("fairuz purse",
         Logic.queryToArabic("fairuz purse"))
         .contains("حقيبة يد"), "bags intent purse");
        ok(Net.bagsQueryToArabic("fairuz handbag photo",
         Logic.queryToArabic("fairuz handbag photo"))
         .contains("صورة حقيبة يد"),
         "bags intent photo");
        ok(Net.bagsQueryToArabic("fairuz handbag design",
         Logic.queryToArabic("fairuz handbag design"))
         .contains("تصميم الحقائب"),
         "bags intent design");
        ok(Net.bagsQueryToArabic("fairuz travel bag",
         Logic.queryToArabic("fairuz travel bag"))
         .contains("حقيبة السفر"),
         "bags intent travel");
        ok(Net.bagsQueryToArabic("פיירוז תיקים",
         Logic.queryToArabic("פיירוז תיקים"))
         .contains("حقائب"), "bags intent he");
        ok(!Net.bagsQueryToArabic("פיירוז תיקים",
         Logic.queryToArabic("פיירוז תיקים"))
         .contains("تيقيم"), "bags intent no fake he");
        ok(Net.bagsQueryToArabic("פיירוז בתיקים",
         Logic.queryToArabic("פיירוז בתיקים"))
         .contains("حقائب"),
         "bags intent he prefixed");
        ok(Net.bagsQueryToArabic("פיירוז תיק",
         Logic.queryToArabic("פיירוז תיק"))
         .contains("حقيبة"), "bags intent he singular");
        ok(Net.bagsQueryToArabic("פיירוז תיק יד",
         Logic.queryToArabic("פיירוז תיק יד"))
         .contains("حقيبة يد"),
         "bags intent he handbag");
        ok(Net.bagsQueryToArabic("פיירוז תמונת תיק",
         Logic.queryToArabic("פיירוז תמונת תיק"))
         .contains("صورة حقيبة"),
         "bags intent he photo");
        ok(Net.bagsQueryToArabic("פיירוז עיצוב תיקים",
         Logic.queryToArabic("פיירוז עיצוב תיקים"))
         .contains("تصميم الحقائب"),
         "bags intent he design");

        // עוברים: שיר אמיתי, פריד חכאית גרמי, אקפלה,
        // שמע־בלבד, radio edit, קרדיט־עיצוב, מילה־בשיר
        String[] keep = {"فيروز نسم علينا الهوى",
         "فيروز نسم علينا الهوى بدون موسيقى",
         "فيروز صوت فقط", "Fairuz radio edit",
         "فيروز نسم علينا الهوى تصميم الحقائب",
         "Fairuz handbag design", "פיירוז עיצוב תיקים",
         "فيروز حقيبة السفر", "فيروز سفر",
         "فيروز طريق", "Fairuz travel bag",
         "פיירוז מסע", "פיירוז דרך",
         "Fairuz Baghdad", "فيروز حقيقة"};
        for (String k : keep) {
            ok(!Net.bagsNoiseHit(k, "פיירוז"),
             "bags keep noise " + k);
            eq(gate(k, "فيروز", "פיירוז"),
             Arrays.asList(k), "bags keep gate " + k);
        }
        // מילה דומה אינה תיק: תיקון/תעתיקים/עتيق
        ok(!Net.bagsNoiseHit("פיירוז תיקון", "פיירוז"),
         "bags keep tikun not bag");
        ok(!Net.bagsNoiseHit("פיירוז תעתיקים", "פיירוז"),
         "bags keep taatikim not bag");
        ok(!Net.bagsNoiseHit("فيروز عتيق", "פיירוז"),
         "bags keep atiq not bag");
        eq(gate("فريد الأطرش حكاية غرامي",
         "فريد الأطرش", "פריד אל־אטרש"),
         Arrays.asList("فريد الأطرش حكاية غرامي"),
         "bags farid gate kept");
        eq(Net.bagsCleanSuggestions(Arrays.asList(
         "Fairuz handbag design",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("Fairuz handbag design",
          "فيروز نسم علينا الهوى"),
         "bags credit suggestion kept");

        // תיקים אינם גרסה קצרה
        ok(!Logic.hasShortVersionMarker(
         song("Fairuz handbag")),
         "bags not short marker latin");
        ok(!Logic.hasShortVersionMarker(
         song("فيروز حقائب")),
         "bags not short marker ar");
        ok(!Logic.wantsShortVersionQuery("fairuz handbag"),
         "bags not short query");
        ok(!Logic.wantsShortVersionQuery("פיירוז תיקים"),
         "bags not short query he");
        ok(!Logic.wantsShortVersionQuery("فيروز حقائب"),
         "bags not short query ar");
        return count;
    }
}
