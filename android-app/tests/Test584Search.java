package com.shirarabic.app;
import java.util.*;
// Search tests 58.4: hats/caps on the singer's name,
// closed uniformly in Net (gate/suggestions/albums/artist
// page) in every script, like shoes in 58.1, bags in
// 58.2 and watches in 58.3. رأس/شعر/ראש/שיער, a cappella,
// captions, caps lock and كآبة are song words, not a
// commercial hat.
public final class Test584Search {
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
        for (Song s : Net.hatArabicOnly(
                Arrays.asList(song(title)),
                arabicQuery, rawQuery)) {
            out.add(s.titleAr);
        }
        return out;
    }
    private static List<String> gateExplicit(String title,
                                             String raw) {
        return gate(title,
                Net.hatQueryToArabic(raw,
                        Logic.queryToArabic(raw)), raw);
    }

    public static int run() {
        count = 0;
        // כובעים על שם הזמר נדחים בכל כתב, כולל תחיליות
        // מחוברות, סמיכות قبعة فيروز וצורת صورة X
        String[] noise = {"فيروز قبعة",
         "فيروز قبعات", "قبعة فيروز", "قبعات فيروز",
         "فيروز قبعة رياضية", "فيروز صورة قبعة",
         "فيروز صور قبعات", "فيروز كاب", "فيروز كابات",
         "فيروز طاقية", "فيروز طاقيات", "فيروز طواقي",
         "فيروز بقبعة", "فيروز والقبعة",
         "فيروز للقبعات", "فيروز بالقبعات",
         "فيروز بالطاقية", "فيروز والكاب",
         "Fairuz hat", "Fairuz hats", "Fairuz cap",
         "Fairuz caps", "Fairuz baseball cap",
         "Fairuz baseball caps", "Fairuz hat photo",
         "Fairuz cap photo", "Fairuz baseball cap photo",
         "פיירוז כובע", "פיירוז כובעים",
         "פיירוז בכובעים", "פיירוז הכובעים",
         "פיירוז לכובעים", "פיירוז וכובעים",
         "פיירוז הכובע", "פיירוז בכובע",
         "פיירוז כובע מצחייה", "פיירוז כובעי מצחייה",
         "פיירוז תמונת כובע", "פיירוז תמונות כובעים"};
        for (String t : noise) {
            ok(Net.hatNoiseHit(t, "פיירוז"),
             "hat noise " + t);
            ok(Net.hatPlaylistNoise(t, "פיירוז"),
             "hat album " + t);
            eq(gate(t, "فيروز", "פיירוז"),
             Collections.emptyList(), "hat gate " + t);
        }
        eq(Net.hatCleanSuggestions(Arrays.asList(
         "فيروز قبعات", "Fairuz hat", "פיירוז כובעים",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("فيروز نسم علينا الهوى"),
         "hat suggestions");
        ok(Net.hatAwareScore(song("Fairuz hat"),
         "فيروز", "פיירוז") == -100, "hat score noise");
        ok(!Net.hatPlaylistBelongs(
         "ألبوم فيروز قبعات", "", "فيروز", "פיירוז",
         false), "hat artist album ar");
        ok(!Net.hatPlaylistBelongs(
         "אלבום פיירוז כובעים", "", "فيروز", "פיירוז",
         false), "hat artist album he");
        ok(!Net.hatPlaylistBelongs(
         "Fairuz hat album", "", "فيروز", "פיירוז",
         false), "hat artist album latin");
        ok(!Net.hatPlaylistBelongs(
         "ألبوم فيروز صورة قبعة", "", "فيروز",
         "פיירוז", false), "hat artist album photo");
        ok(Net.hatPlaylistBelongs(
         "ألبوم فيروز نسم علينا الهوى", "", "فيروز",
         "פיירוז", false), "hat artist album real kept");
        ok(Net.hatPlaylistBelongs(
         "ألبوم فيروز نسم تصميم القبعات", "", "فيروز",
         "פיירוז", false),
         "hat artist album credit kept");
        ok(Net.hatPlaylistBelongs(
         "אלבום פיירוז נסם עיצוב כובעים", "", "فيروز",
         "פיירוז", false),
         "hat artist album he credit kept");
        ok(!Net.hatPlaylistNoise(
         "ألبوم فيروز نسم تصميم القبعات", "فيروز"),
         "hat album credit not noise");
        ok(Net.hatPlaylistBelongs(
         "ألبوم فيروز شعر", "", "فيروز", "פיירוז",
         false), "hat artist album hair kept");

        // בקשה מפורשת בכל כתב נשמרת בין־כתבית
        String[][] explicit = {
         {"فيروز قبعة", "fairuz hat"},
         {"Fairuz hat", "פיירוז כובעים"},
         {"פיירוז כובעים", "فيروز قبعات"},
         {"فيروز صورة قبعة", "fairuz hat"},
         {"Fairuz hat photo", "פיירוז תמונת כובע"},
         {"فيروز قبعات", "פיירוז בכובעים"},
         {"פיירוז כובע מצחייה", "fairuz baseball cap"},
         {"فيروز قبعة رياضية", "פיירוז כובע מצחייה"},
         {"Fairuz caps", "فيروز كابات"},
         {"פיירוז כובע", "fairuz cap"},
         {"فيروز طاقية", "فيروز طاقية"},
         {"قبعة فيروز", "fairuz hats"}};
        for (String[] e : explicit) {
            ok(!Net.hatNoiseHit(e[0], e[1]),
             "hat explicit noise " + e[0] + " <- " + e[1]);
            eq(gateExplicit(e[0], e[1]),
             Arrays.asList(e[0]),
             "hat explicit gate " + e[0] + " <- " + e[1]);
        }
        eq(Net.hatCleanSuggestions(Arrays.asList(
         "فيروز صورة قبعة", "فيروز نسم علينا الهوى"),
         "fairuz hat"),
         Arrays.asList("فيروز صورة قبعة",
          "فيروز نسم علينا الهوى"),
         "hat explicit suggestions kept");
        // הצעות כשהקורא שלח רק שאילתה מומרת (هات/كوبعيم)
        eq(Net.hatCleanSuggestions(Arrays.asList(
         "فيروز قبعة", "فيروز نسم علينا الهوى"),
         "فيروز هات"),
         Arrays.asList("فيروز قبعة",
          "فيروز نسم علينا الهوى"),
         "hat converted suggestions kept");
        eq(Net.hatCleanSuggestions(Arrays.asList(
         "فيروز قبعات", "فيروز نسم علينا الهوى"),
         "فيروز كوبعيم"),
         Arrays.asList("فيروز قبعات",
          "فيروز نسم علينا الهوى"),
         "hat converted he suggestions kept");
        ok(!Net.hatPlaylistNoise(
         "ألبوم فيروز صورة قبعة", "fairuz hat"),
         "hat explicit album kept");
        // בקשה מפורשת לשתי משפחות שומרת את שתיהן
        eq(gate("Fairuz hat watch",
         Net.familyQueryToArabic("fairuz hat watch",
          Logic.queryToArabic("fairuz hat watch")),
         "fairuz hat watch"),
         Arrays.asList("Fairuz hat watch"),
         "hat+watch explicit both kept");
        eq(gate("Fairuz hat handbag",
         Net.familyQueryToArabic("fairuz hat handbag",
          Logic.queryToArabic("fairuz hat handbag")),
         "fairuz hat handbag"),
         Arrays.asList("Fairuz hat handbag"),
         "hat+bags explicit both kept");
        eq(gate("Fairuz hat shoes",
         Net.familyQueryToArabic("fairuz hat shoes",
          Logic.queryToArabic("fairuz hat shoes")),
         "fairuz hat shoes"),
         Arrays.asList("Fairuz hat shoes"),
         "hat+shoes explicit both kept");
        eq(gate("פיירוז כובעים שעונים",
         Net.familyQueryToArabic("פיירוז כובעים שעונים",
          Logic.queryToArabic("פיירוז כובעים שעונים")),
         "פיירוז כובעים שעונים"),
         Arrays.asList("פיירוז כובעים שעונים"),
         "hat+watch he explicit both kept");

        // לא מצילה רעש אחר ולהפך, כולל אחים
        // (שעונים/תיקים/נעליים/בושם/אופנה/ראיון)
        String[][] other = {
         {"فيروز ملصقات", "fairuz hat"},
         {"Fairuz hat", "fairuz sticker"},
         {"Fairuz wallpaper", "fairuz hat"},
         {"Fairuz hat", "fairuz wallpaper"},
         {"فيروز صور", "fairuz hat"},
         {"Fairuz hat", "fairuz photos"},
         {"فيروز صورة قبعة", "فيروز صور"},
         {"Fairuz design", "fairuz hat design"},
         {"فيروز تصميم", "فيروز تصميم القبعات"},
         {"פיירוז עיצוב", "פיירוז עיצוב כובעים"},
         {"فيروز قبعة مقابلة", "fairuz hat"},
         {"Fairuz hat", "fairuz interview"},
         {"فيروز قبعة ملصقات", "fairuz hat"},
         {"فيروز عطر", "fairuz hat"},
         {"Fairuz hat", "fairuz perfume"},
         {"فيروز أزياء", "fairuz hat"},
         {"Fairuz hat", "fairuz fashion"},
         {"فيروز أحذية", "fairuz hat"},
         {"Fairuz hat", "fairuz shoes"},
         {"فيروز حقائب", "fairuz hat"},
         {"Fairuz hat", "fairuz handbag"},
         {"فيروز ساعات", "fairuz hat"},
         {"Fairuz hat", "fairuz watch"},
         {"פיירוז נעליים", "פיירוז כובעים"},
         {"פיירוז כובעים", "פיירוז תיקים"},
         {"פיירוז כובעים", "פיירוז שעונים"}};
        for (String[] e : other) {
            eq(gateExplicit(e[0], e[1]),
             Collections.emptyList(),
             "hat other gate " + e[0] + " <- " + e[1]);
            eq(Net.hatCleanSuggestions(Arrays.asList(
             e[0], "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList("فيروز نسم علينا الهوى"),
             "hat other sugg " + e[0] + " <- " + e[1]);
        }

        // כוונות בלי ערבית מזויפת
        ok(Net.hatQueryToArabic("fairuz hat",
         Logic.queryToArabic("fairuz hat"))
         .contains("قبعة"), "hat intent hat");
        ok(!Net.hatQueryToArabic("fairuz hat",
         Logic.queryToArabic("fairuz hat"))
         .contains("هات"), "hat intent no fake latin");
        ok(Net.hatQueryToArabic("fairuz hats",
         Logic.queryToArabic("fairuz hats"))
         .contains("قبعات"), "hat intent hats");
        ok(Net.hatQueryToArabic("fairuz cap",
         Logic.queryToArabic("fairuz cap"))
         .contains("كاب"), "hat intent cap");
        ok(Net.hatQueryToArabic("fairuz caps",
         Logic.queryToArabic("fairuz caps"))
         .contains("كابات"), "hat intent caps");
        ok(!Net.hatQueryToArabic("fairuz caps",
         Logic.queryToArabic("fairuz caps"))
         .contains("كابس"), "hat intent caps no fake");
        ok(Net.hatQueryToArabic("fairuz baseball cap",
         Logic.queryToArabic("fairuz baseball cap"))
         .contains("قبعة رياضية"),
         "hat intent baseball cap");
        ok(!Net.hatQueryToArabic("fairuz baseball cap",
         Logic.queryToArabic("fairuz baseball cap"))
         .contains("باسيبالل"),
         "hat intent baseball no fake");
        ok(Net.hatQueryToArabic("fairuz hat photo",
         Logic.queryToArabic("fairuz hat photo"))
         .contains("صورة قبعة"), "hat intent photo");
        ok(Net.hatQueryToArabic("fairuz cap photo",
         Logic.queryToArabic("fairuz cap photo"))
         .contains("صورة كاب"), "hat intent cap photo");
        ok(Net.hatQueryToArabic("fairuz hat design",
         Logic.queryToArabic("fairuz hat design"))
         .contains("تصميم القبعات"),
         "hat intent design");
        ok(Net.hatQueryToArabic("פיירוז כובעים",
         Logic.queryToArabic("פיירוז כובעים"))
         .contains("قبعات"), "hat intent he");
        ok(!Net.hatQueryToArabic("פיירוז כובעים",
         Logic.queryToArabic("פיירוז כובעים"))
         .contains("كوبعيم"), "hat intent no fake he");
        ok(Net.hatQueryToArabic("פיירוז בכובעים",
         Logic.queryToArabic("פיירוז בכובעים"))
         .contains("قبعات"), "hat intent he prefixed");
        ok(Net.hatQueryToArabic("פיירוז הכובעים",
         Logic.queryToArabic("פיירוז הכובעים"))
         .contains("قبعات"), "hat intent he definite");
        ok(Net.hatQueryToArabic("פיירוז כובע",
         Logic.queryToArabic("פיירוז כובע"))
         .contains("قبعة"), "hat intent he singular");
        ok(Net.hatQueryToArabic("פיירוז כובע מצחייה",
         Logic.queryToArabic("פיירוז כובע מצחייה"))
         .contains("قبعة رياضية"), "hat intent he visor");
        ok(!Net.hatQueryToArabic("פיירוז כובע מצחייה",
         Logic.queryToArabic("פיירוז כובע מצחייה"))
         .contains("مصحييه"), "hat intent he visor no fake");
        ok(Net.hatQueryToArabic("פיירוז תמונת כובע",
         Logic.queryToArabic("פיירוז תמונת כובע"))
         .contains("صورة قبعة"), "hat intent he photo");
        ok(Net.hatQueryToArabic("פיירוז עיצוב כובעים",
         Logic.queryToArabic("פיירוז עיצוב כובעים"))
         .contains("تصميم القبعات"),
         "hat intent he design");
        ok(Net.hatQueryToArabic("فيروز طاقية",
         Logic.queryToArabic("فيروز طاقية"))
         .contains("طاقية"), "hat intent taqiya kept");
        ok(Net.familyQueryToArabic("fairuz hat watch",
         Logic.queryToArabic("fairuz hat watch"))
         .contains("قبعة"), "hat intent family hat");
        ok(Net.familyQueryToArabic("fairuz hat watch",
         Logic.queryToArabic("fairuz hat watch"))
         .contains("ساعة"), "hat intent family watch");

        // עוברים: שיר אמיתי, פריד חכאית גרמי, אקפלה,
        // שמע־בלבד, radio edit, קרדיט־עיצוב, מילה־בשיר
        String[] keep = {"فيروز نسم علينا الهوى",
         "فيروز نسم علينا الهوى بدون موسيقى",
         "فيروز صوت فقط", "Fairuz radio edit",
         "Fairuz a cappella", "פיירוז אקפלה",
         "فيروز نسم علينا الهوى تصميم القبعات",
         "Fairuz hat design", "פיירוז עיצוב כובעים",
         "فيروز رأس", "فيروز شعر", "فيروز كآبة",
         "פיירוז ראש", "פיירוז שיער",
         "Fairuz captions", "Fairuz caps lock"};
        for (String k : keep) {
            ok(!Net.hatNoiseHit(k, "פיירוז"),
             "hat keep noise " + k);
            eq(gate(k, "فيروز", "פיירוז"),
             Arrays.asList(k), "hat keep gate " + k);
        }
        // cap/hat כמילה אחרת אינם כובע מסחרי
        ok(!Net.hatNoiseHit("Fairuz hating",
         "פיירוז"), "hat keep hating verb");
        ok(!Net.hatNoiseHit("Fairuz capping",
         "פיירוז"), "hat keep capping verb");
        ok(!Net.hatNoiseHit("Fairuz caption",
         "פיירוז"), "hat keep caption not cap");
        eq(gate("فريد الأطرش حكاية غرامي",
         "فريد الأطرش", "פריד אל־אטרש"),
         Arrays.asList("فريد الأطرش حكاية غرامي"),
         "hat farid gate kept");
        eq(Net.hatCleanSuggestions(Arrays.asList(
         "Fairuz hat design",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("Fairuz hat design",
          "فيروز نسم علينا الهوى"),
         "hat credit suggestion kept");

        // מילה־בשיר/מילה אחרת בשאילתה לא מצילה כובע
        // מסחרי, ולהפך כובע מפורש לא הופך אותה לכובע
        eq(gateExplicit("فيروز قبعة", "פיירוז ראש"),
         Collections.emptyList(),
         "hat head query no rescue");
        eq(gateExplicit("פיירוז כובעים", "פיירוז שיער"),
         Collections.emptyList(),
         "hat hair query no rescue");
        eq(gate("فيروز قبعة",
         Logic.queryToArabic("فيروز شعر"), "فيروز شعر"),
         Collections.emptyList(),
         "hat ar hair query no rescue");
        eq(gateExplicit("Fairuz cap", "fairuz caps lock"),
         Collections.emptyList(),
         "hat caps lock query no rescue");
        eq(gateExplicit("Fairuz hat", "fairuz captions"),
         Collections.emptyList(),
         "hat captions query no rescue");
        eq(gateExplicit("Fairuz hat", "fairuz a cappella"),
         Collections.emptyList(),
         "hat cappella query no rescue");
        // هات כ"תן/הבא" במילות שיר אינה בקשת כובע,
        // וכותרת כזו אינה רעש
        ok(!Net.hatNoiseHit("فيروز هات القلب", "פיירוז"),
         "hat keep hat-verb title");
        eq(gate("فيروز قبعة", "فيروز هات القلب",
         "فيروز هات القلب"),
         Collections.emptyList(),
         "hat hat-verb query no rescue");
        eq(Net.hatQueryToArabic("فيروز هات القلب",
         "فيروز هات القلب"), "فيروز هات القلب",
         "hat hat-verb intent unchanged");

        // כובעים אינם גרסה קצרה
        ok(!Logic.hasShortVersionMarker(
         song("Fairuz hat")),
         "hat not short marker latin");
        ok(!Logic.hasShortVersionMarker(
         song("فيروز قبعات")),
         "hat not short marker ar");
        ok(!Logic.wantsShortVersionQuery("fairuz hat"),
         "hat not short query");
        ok(!Logic.wantsShortVersionQuery("fairuz cap"),
         "hat not short query cap");
        ok(!Logic.wantsShortVersionQuery("פיירוז כובעים"),
         "hat not short query he");
        ok(!Logic.wantsShortVersionQuery("فيروز قبعات"),
         "hat not short query ar");
        return count;
    }
}
