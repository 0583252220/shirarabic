package com.shirarabic.app;
import java.util.*;
// Search tests 58.6: dresses/skirts on the singer's
// name, closed uniformly in Net (gate/suggestions/
// albums/artist page) in every script, like shoes in
// 58.1, bags in 58.2, watches in 58.3, hats in 58.4
// and shirts in 58.5. فستان النوم/שמלת לילה/night
// dress (like قميص النوم/חולצת לילה), ثوب/בגד and
// addressed/dressed are song words, not a commercial
// dress.
public final class Test586Search {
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
        for (Song s : Net.dressArabicOnly(
                Arrays.asList(song(title)),
                arabicQuery, rawQuery)) {
            out.add(s.titleAr);
        }
        return out;
    }
    private static List<String> gateExplicit(String title,
                                             String raw) {
        return gate(title,
                Net.dressQueryToArabic(raw,
                        Logic.queryToArabic(raw)), raw);
    }

    public static int run() {
        count = 0;
        // שמלות/חצאיות על שם הזמר נדחות בכל כתב, כולל
        // תחיליות מחוברות, סמיכות فستان فيروز/שמלת ערב
        // וצורת صورة X
        String[] noise = {"فيروز فستان",
         "فيروز فساتين", "فستان فيروز", "فساتين فيروز",
         "فيروز تنورة", "فيروز تنانير", "تنورة فيروز",
         "فيروز فستان سهرة", "فيروز صورة فستان",
         "فيروز صور فساتين", "فيروز صورة تنورة",
         "فيروز بفستان", "فيروز والفستان",
         "فيروز للفساتين", "فيروز بالفساتين",
         "فيروز بتنورة", "فيروز والتنورة",
         "فيروز للتنانير",
         "Fairuz dress", "Fairuz dresses",
         "Fairuz skirt", "Fairuz skirts",
         "Fairuz dress photo", "Fairuz dresses photo",
         "Fairuz skirt photo",
         "פיירוז שמלה", "פיירוז שמלות",
         "פיירוז בשמלות", "פיירוז השמלות",
         "פיירוז לשמלות", "פיירוז ושמלות",
         "פיירוז השמלה", "פיירוז בשמלה",
         "פיירוז שמלת ערב", "פיירוז חצאית",
         "פיירוז חצאיות", "פיירוז בחצאיות",
         "פיירוז החצאיות", "פיירוז תמונת שמלה",
         "פיירוז תמונות שמלות"};
        for (String t : noise) {
            ok(Net.dressNoiseHit(t, "פיירוז"),
             "dress noise " + t);
            ok(Net.dressPlaylistNoise(t, "פיירוז"),
             "dress album " + t);
            eq(gate(t, "فيروز", "פיירוז"),
             Collections.emptyList(), "dress gate " + t);
        }
        eq(Net.dressCleanSuggestions(Arrays.asList(
         "فيروز فساتين", "Fairuz dress", "פיירוז שמלות",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("فيروز نسم علينا الهوى"),
         "dress suggestions");
        ok(Net.dressAwareScore(song("Fairuz dress"),
         "فيروز", "פיירוז") == -100, "dress score noise");
        ok(!Net.dressPlaylistBelongs(
         "ألبوم فيروز فساتين", "", "فيروز", "פיירוז",
         false), "dress artist album ar");
        ok(!Net.dressPlaylistBelongs(
         "אלבום פיירוז שמלות", "", "فيروز", "פיירוז",
         false), "dress artist album he");
        ok(!Net.dressPlaylistBelongs(
         "Fairuz dress album", "", "فيروز", "פיירוז",
         false), "dress artist album latin");
        ok(!Net.dressPlaylistBelongs(
         "ألبوم فيروز صورة فستان", "", "فيروز",
         "פיירוז", false), "dress artist album photo");
        ok(Net.dressPlaylistBelongs(
         "ألبوم فيروز نسم علينا الهوى", "", "فيروز",
         "פיירוז", false), "dress artist album real kept");
        ok(Net.dressPlaylistBelongs(
         "ألبوم فيروز نسم تصميم الفستان", "", "فيروز",
         "פיירוז", false),
         "dress artist album credit kept");
        ok(Net.dressPlaylistBelongs(
         "אלבום פיירוז נסם עיצוב שמלה", "", "فيروز",
         "פיירוז", false),
         "dress artist album he credit kept");
        ok(!Net.dressPlaylistNoise(
         "ألبوم فيروز نسم تصميم الفستان", "فيروز"),
         "dress album credit not noise");
        ok(Net.dressPlaylistBelongs(
         "ألبوم فيروز فستان النوم", "", "فيروز",
         "פיירוז", false),
         "dress artist album song phrase kept");

        // בקשה מפורשת בכל כתב נשמרת בין־כתבית
        String[][] explicit = {
         {"فيروز فستان", "fairuz dress"},
         {"Fairuz dress", "פיירוז שמלות"},
         {"פיירוז שמלות", "فيروز فساتين"},
         {"فيروز صورة فستان", "fairuz dress"},
         {"Fairuz dress photo", "פיירוז תמונת שמלה"},
         {"فيروز فساتين", "פיירוז בשמלות"},
         {"פיירוז חצאית", "fairuz skirt"},
         {"فيروز تنورة", "פיירוז חצאיות"},
         {"Fairuz skirts", "فيروز تنانير"},
         {"פיירוז חצאיות", "fairuz skirt"},
         {"فيروز تنورة", "فيروز تنورة"},
         {"فستان فيروز", "fairuz dresses"}};
        for (String[] e : explicit) {
            ok(!Net.dressNoiseHit(e[0], e[1]),
             "dress explicit noise " + e[0] + " <- " + e[1]);
            eq(gateExplicit(e[0], e[1]),
             Arrays.asList(e[0]),
             "dress explicit gate " + e[0] + " <- " + e[1]);
        }
        eq(Net.dressCleanSuggestions(Arrays.asList(
         "فيروز صورة فستان", "فيروز نسم علينا الهوى"),
         "fairuz dress"),
         Arrays.asList("فيروز صورة فستان",
          "فيروز نسم علينا الهوى"),
         "dress explicit suggestions kept");
        // הצעות כשהקורא שלח רק שאילתה מומרת
        // (شملوت/حصايت/دريسسيس)
        eq(Net.dressCleanSuggestions(Arrays.asList(
         "فيروز فساتين", "فيروز نسم علينا الهوى"),
         "فيروز شملوت"),
         Arrays.asList("فيروز فساتين",
          "فيروز نسم علينا الهوى"),
         "dress converted he suggestions kept");
        eq(Net.dressCleanSuggestions(Arrays.asList(
         "فيروز تنورة", "فيروز نسم علينا الهوى"),
         "فيروز حصايت"),
         Arrays.asList("فيروز تنورة",
          "فيروز نسم علينا الهوى"),
         "dress converted skirt suggestions kept");
        eq(Net.dressCleanSuggestions(Arrays.asList(
         "Fairuz dresses", "فيروز نسم علينا الهوى"),
         "فيروز دريسسيس"),
         Arrays.asList("Fairuz dresses",
          "فيروز نسم علينا الهوى"),
         "dress converted latin suggestions kept");
        ok(!Net.dressPlaylistNoise(
         "ألبوم فيروز صورة فستان", "fairuz dress"),
         "dress explicit album kept");
        // בקשה מפורשת לשתי משפחות שומרת את שתיהן
        eq(gate("Fairuz dress shirt",
         Net.familyQueryToArabic("fairuz dress shirt",
          Logic.queryToArabic("fairuz dress shirt")),
         "fairuz dress shirt"),
         Arrays.asList("Fairuz dress shirt"),
         "dress+shirt explicit both kept");
        eq(gate("Fairuz dress hat",
         Net.familyQueryToArabic("fairuz dress hat",
          Logic.queryToArabic("fairuz dress hat")),
         "fairuz dress hat"),
         Arrays.asList("Fairuz dress hat"),
         "dress+hat explicit both kept");
        eq(gate("Fairuz dress watch",
         Net.familyQueryToArabic("fairuz dress watch",
          Logic.queryToArabic("fairuz dress watch")),
         "fairuz dress watch"),
         Arrays.asList("Fairuz dress watch"),
         "dress+watch explicit both kept");
        eq(gate("Fairuz dress handbag",
         Net.familyQueryToArabic("fairuz dress handbag",
          Logic.queryToArabic("fairuz dress handbag")),
         "fairuz dress handbag"),
         Arrays.asList("Fairuz dress handbag"),
         "dress+bags explicit both kept");
        eq(gate("Fairuz dress shoes",
         Net.familyQueryToArabic("fairuz dress shoes",
          Logic.queryToArabic("fairuz dress shoes")),
         "fairuz dress shoes"),
         Arrays.asList("Fairuz dress shoes"),
         "dress+shoes explicit both kept");
        eq(gate("פיירוז שמלות כובעים",
         Net.familyQueryToArabic("פיירוז שמלות כובעים",
          Logic.queryToArabic("פיירוז שמלות כובעים")),
         "פיירוז שמלות כובעים"),
         Arrays.asList("פיירוז שמלות כובעים"),
         "dress+hat he explicit both kept");
        eq(gate("פיירוז חולצות שמלות",
         Net.familyQueryToArabic("פיירוז חולצות שמלות",
          Logic.queryToArabic("פיירוז חולצות שמלות")),
         "פיירוז חולצות שמלות"),
         Arrays.asList("פיירוז חולצות שמלות"),
         "dress+shirt he explicit both kept");

        // לא מצילה רעש אחר ולהפך, כולל אחים
        // (חולצות/כובעים/שעונים/תיקים/נעליים/בושם/
        // אופנה/ראיון)
        String[][] other = {
         {"فيروز ملصقات", "fairuz dress"},
         {"Fairuz dress", "fairuz sticker"},
         {"Fairuz wallpaper", "fairuz dress"},
         {"Fairuz dress", "fairuz wallpaper"},
         {"فيروز صور", "fairuz dress"},
         {"Fairuz dress", "fairuz photos"},
         {"فيروز صورة فستان", "فيروز صور"},
         {"Fairuz design", "fairuz dress design"},
         {"فيروز تصميم", "فيروز تصميم الفستان"},
         {"פיירוז עיצוב", "פיירוז עיצוב שמלה"},
         {"فيروز فستان مقابلة", "fairuz dress"},
         {"Fairuz dress", "fairuz interview"},
         {"فيروز فستان ملصقات", "fairuz dress"},
         {"فيروز عطر", "fairuz dress"},
         {"Fairuz dress", "fairuz perfume"},
         {"فيروز أزياء", "fairuz dress"},
         {"Fairuz dress", "fairuz fashion"},
         {"فيروز أحذية", "fairuz dress"},
         {"Fairuz dress", "fairuz shoes"},
         {"فيروز حقائب", "fairuz dress"},
         {"Fairuz dress", "fairuz handbag"},
         {"فيروز ساعات", "fairuz dress"},
         {"Fairuz dress", "fairuz watch"},
         {"فيروز قبعات", "fairuz dress"},
         {"Fairuz dress", "fairuz hat"},
         {"فيروز قميص", "fairuz dress"},
         {"Fairuz dress", "fairuz shirt"},
         {"פיירוז נעליים", "פיירוז שמלות"},
         {"פיירוז שמלות", "פיירוז תיקים"},
         {"פיירוז שמלות", "פיירוז שעונים"},
         {"פיירוז שמלות", "פיירוז כובעים"},
         {"פיירוז חולצות", "פיירוז שמלות"},
         {"פיירוז שמלות", "פיירוז חולצות"}};
        for (String[] e : other) {
            eq(gateExplicit(e[0], e[1]),
             Collections.emptyList(),
             "dress other gate " + e[0] + " <- " + e[1]);
            eq(Net.dressCleanSuggestions(Arrays.asList(
             e[0], "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList("فيروز نسم علينا الهوى"),
             "dress other sugg " + e[0] + " <- " + e[1]);
        }

        // כוונות בלי ערבית מזויפת
        ok(Net.dressQueryToArabic("fairuz dress",
         Logic.queryToArabic("fairuz dress"))
         .contains("فستان"), "dress intent dress");
        ok(!Net.dressQueryToArabic("fairuz dress",
         Logic.queryToArabic("fairuz dress"))
         .contains("دريس"), "dress intent no fake latin");
        ok(Net.dressQueryToArabic("fairuz dresses",
         Logic.queryToArabic("fairuz dresses"))
         .contains("فساتين"), "dress intent dresses");
        ok(!Net.dressQueryToArabic("fairuz dresses",
         Logic.queryToArabic("fairuz dresses"))
         .contains("دريسسيس"),
         "dress intent dresses no fake");
        ok(Net.dressQueryToArabic("fairuz skirt",
         Logic.queryToArabic("fairuz skirt"))
         .contains("تنورة"), "dress intent skirt");
        ok(!Net.dressQueryToArabic("fairuz skirt",
         Logic.queryToArabic("fairuz skirt"))
         .contains("سكيرت"), "dress intent skirt no fake");
        ok(Net.dressQueryToArabic("fairuz skirts",
         Logic.queryToArabic("fairuz skirts"))
         .contains("تنانير"), "dress intent skirts");
        ok(!Net.dressQueryToArabic("fairuz skirts",
         Logic.queryToArabic("fairuz skirts"))
         .contains("سكيرتس"),
         "dress intent skirts no fake");
        ok(Net.dressQueryToArabic("fairuz dress photo",
         Logic.queryToArabic("fairuz dress photo"))
         .contains("صورة فستان"), "dress intent photo");
        ok(Net.dressQueryToArabic("fairuz skirt photo",
         Logic.queryToArabic("fairuz skirt photo"))
         .contains("صورة تنورة"),
         "dress intent skirt photo");
        ok(Net.dressQueryToArabic("fairuz dress design",
         Logic.queryToArabic("fairuz dress design"))
         .contains("تصميم الفستان"),
         "dress intent design");
        ok(Net.dressQueryToArabic("fairuz dresses design",
         Logic.queryToArabic("fairuz dresses design"))
         .contains("تصميم الفساتين"),
         "dress intent dresses design");
        ok(Net.dressQueryToArabic("fairuz skirt design",
         Logic.queryToArabic("fairuz skirt design"))
         .contains("تصميم التنورة"),
         "dress intent skirt design");
        ok(Net.dressQueryToArabic("פיירוז שמלות",
         Logic.queryToArabic("פיירוז שמלות"))
         .contains("فساتين"), "dress intent he");
        ok(!Net.dressQueryToArabic("פיירוז שמלות",
         Logic.queryToArabic("פיירוז שמלות"))
         .contains("شملوت"), "dress intent no fake he");
        ok(Net.dressQueryToArabic("פיירוז בשמלות",
         Logic.queryToArabic("פיירוז בשמלות"))
         .contains("فساتين"),
         "dress intent he prefixed");
        ok(Net.dressQueryToArabic("פיירוז השמלות",
         Logic.queryToArabic("פיירוז השמלות"))
         .contains("فساتين"), "dress intent he definite");
        ok(Net.dressQueryToArabic("פיירוז שמלה",
         Logic.queryToArabic("פיירוז שמלה"))
         .contains("فستان"), "dress intent he singular");
        ok(Net.dressQueryToArabic("פיירוז חצאית",
         Logic.queryToArabic("פיירוז חצאית"))
         .contains("تنورة"), "dress intent he skirt");
        ok(!Net.dressQueryToArabic("פיירוז חצאית",
         Logic.queryToArabic("פיירוז חצאית"))
         .contains("حصايت"),
         "dress intent he skirt no fake");
        ok(Net.dressQueryToArabic("פיירוז חצאיות",
         Logic.queryToArabic("פיירוז חצאיות"))
         .contains("تنانير"), "dress intent he skirts");
        ok(!Net.dressQueryToArabic("פיירוז חצאיות",
         Logic.queryToArabic("פיירוז חצאיות"))
         .contains("حصايوت"),
         "dress intent he skirts no fake");
        ok(Net.dressQueryToArabic("פיירוז תמונת שמלה",
         Logic.queryToArabic("פיירוז תמונת שמלה"))
         .contains("صورة فستان"),
         "dress intent he photo");
        ok(Net.dressQueryToArabic("פיירוז תמונת חצאית",
         Logic.queryToArabic("פיירוז תמונת חצאית"))
         .contains("صورة تنورة"),
         "dress intent he skirt photo");
        ok(Net.dressQueryToArabic("פיירוז עיצוב שמלה",
         Logic.queryToArabic("פיירוז עיצוב שמלה"))
         .contains("تصميم الفستان"),
         "dress intent he design");
        ok(Net.dressQueryToArabic("פיירוז עיצוב שמלות",
         Logic.queryToArabic("פיירוז עיצוב שמלות"))
         .contains("تصميم الفساتين"),
         "dress intent he dresses design");
        ok(Net.dressQueryToArabic("فيروز تنورة",
         Logic.queryToArabic("فيروز تنورة"))
         .contains("تنورة"), "dress intent skirt kept");
        ok(Net.familyQueryToArabic("fairuz dress hat",
         Logic.queryToArabic("fairuz dress hat"))
         .contains("فستان"), "dress intent family dress");
        ok(Net.familyQueryToArabic("fairuz dress hat",
         Logic.queryToArabic("fairuz dress hat"))
         .contains("قبعة"), "dress intent family hat");
        ok(Net.familyQueryToArabic("fairuz dress shirt",
         Logic.queryToArabic("fairuz dress shirt"))
         .contains("فستان"),
         "dress intent family dress shirt");
        ok(Net.familyQueryToArabic("fairuz dress shirt",
         Logic.queryToArabic("fairuz dress shirt"))
         .contains("قميص"),
         "dress intent family shirt");

        // עוברים: שיר אמיתי, פריד חכאית גרמי, אקפלה,
        // שמע־בלבד, radio edit, קרדיט־עיצוב, מילה־בשיר
        String[] keep = {"فيروز نسم علينا الهوى",
         "فيروز نسم علينا الهوى بدون موسيقى",
         "فيروز صوت فقط", "Fairuz radio edit",
         "Fairuz a cappella", "פיירוז אקפלה",
         "فيروز نسم علينا الهوى تصميم الفستان",
         "Fairuz dress design", "פיירוז עיצוב שמלה",
         "فيروز فستان النوم", "פיירוז שמלת לילה",
         "Fairuz night dress", "فيروز قميص يوسف",
         "פיירוז חולצת לילה", "فيروز ثوب",
         "פיירוז בגד", "Fairuz addressed",
         "Fairuz dressed"};
        for (String k : keep) {
            ok(!Net.dressNoiseHit(k, "פיירוז"),
             "dress keep noise " + k);
            eq(gate(k, "فيروز", "פיירוז"),
             Arrays.asList(k), "dress keep gate " + k);
        }
        eq(gate("فريد الأطرش حكاية غرامي",
         "فريد الأطرش", "פריד אל־אטרש"),
         Arrays.asList("فريد الأطرش حكاية غرامي"),
         "dress farid gate kept");
        eq(Net.dressCleanSuggestions(Arrays.asList(
         "Fairuz dress design",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("Fairuz dress design",
          "فيروز نسم علينا الهوى"),
         "dress credit suggestion kept");

        // מילה־בשיר/מילה אחרת בשאילתה לא מצילה שמלה
        // מסחרית, ולהפך שמלה מפורשת לא הופכת אותה
        // לשמלה
        eq(gateExplicit("فيروز فستان",
         "فيروز فستان النوم"),
         Collections.emptyList(),
         "dress night query no rescue");
        eq(gateExplicit("פיירוז שמלות",
         "פיירוז שמלת לילה"),
         Collections.emptyList(),
         "dress night he query no rescue");
        eq(gateExplicit("Fairuz dress",
         "fairuz night dress"),
         Collections.emptyList(),
         "dress night latin query no rescue");
        eq(gateExplicit("פיירוז שמלות", "פיירוז בגד"),
         Collections.emptyList(),
         "dress garment he query no rescue");
        eq(gateExplicit("Fairuz dress",
         "fairuz addressed"),
         Collections.emptyList(),
         "dress addressed query no rescue");
        eq(Net.dressQueryToArabic("فيروز فستان النوم",
         "فيروز فستان النوم"), "فيروز فستان النوم",
         "dress night intent unchanged");

        // שמלות אינן גרסה קצרה
        ok(!Logic.hasShortVersionMarker(
         song("Fairuz dress")),
         "dress not short marker latin");
        ok(!Logic.hasShortVersionMarker(
         song("فيروز فساتين")),
         "dress not short marker ar");
        ok(!Logic.hasShortVersionMarker(
         song("فيروز فستان قصير")),
         "dress short-dress not short marker");
        ok(!Logic.hasShortVersionMarker(
         song("Fairuz short dress")),
         "dress short latin not short marker");
        ok(!Logic.wantsShortVersionQuery("fairuz dress"),
         "dress not short query");
        ok(!Logic.wantsShortVersionQuery("fairuz dresses"),
         "dress not short query dresses");
        ok(!Logic.wantsShortVersionQuery("fairuz skirt"),
         "dress not short query skirt");
        ok(!Logic.wantsShortVersionQuery("פיירוז שמלות"),
         "dress not short query he");
        ok(!Logic.wantsShortVersionQuery("פיירוז חצאית"),
         "dress not short query he skirt");
        ok(!Logic.wantsShortVersionQuery("فيروز فساتين"),
         "dress not short query ar");
        return count;
    }
}
