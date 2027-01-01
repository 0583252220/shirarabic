package com.shirarabic.app;
import java.util.*;
// Search tests 58.7: pants/jeans on the singer's name,
// closed uniformly in Net (gate/suggestions/albums/
// artist page) in every script, like shoes in 58.1,
// bags in 58.2, watches in 58.3, hats in 58.4, shirts
// in 58.5 and dresses/skirts in 58.6. pantsuit and
// panting/jean and ثوب/בגד are song words, not
// commercial pants.
public final class Test587Search {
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
        for (Song s : Net.pantsArabicOnly(
                Arrays.asList(song(title)),
                arabicQuery, rawQuery)) {
            out.add(s.titleAr);
        }
        return out;
    }
    private static List<String> gateExplicit(String title,
                                             String raw) {
        return gate(title,
                Net.pantsQueryToArabic(raw,
                        Logic.queryToArabic(raw)), raw);
    }

    public static int run() {
        count = 0;
        // מכנסיים/ג'ינס על שם הזמר נדחים בכל כתב, כולל
        // תחיליות מחוברות, סמיכות بنطلون فيروز/מכנסי
        // ג'ינס וצורת صورة X
        String[] noise = {"فيروز بنطلون",
         "فيروز بناطيل", "بنطلون فيروز", "بناطيل فيروز",
         "فيروز سروال", "فيروز سراويل", "سروال فيروز",
         "فيروز جينز", "جينز فيروز",
         "فيروز صورة بنطلون", "فيروز صور بناطيل",
         "فيروز صورة جينز",
         "فيروز ببنطلون", "فيروز والبنطلون",
         "فيروز للبناطيل", "فيروز بالبناطيل",
         "فيروز بجينز", "فيروز والجينز",
         "فيروز للسراويل",
         "Fairuz pants", "Fairuz trousers",
         "Fairuz jeans", "Fairuz pants photo",
         "Fairuz trousers photo", "Fairuz jeans photo",
         "פיירוז מכנסיים", "פיירוז מכנסים",
         "פיירוז במכנסיים", "פיירוז המכנסיים",
         "פיירוז למכנסיים", "פיירוז ומכנסיים",
         "פיירוז המכנס", "פיירוז במכנס",
         "פיירוז מכנסי ג'ינס", "פיירוז ג'ינס",
         "פיירוז בג'ינס", "פיירוז הג'ינס",
         "פיירוז גינס", "פיירוז תמונת מכנסיים",
         "פיירוז תמונות מכנסיים", "פיירוז תמונת ג'ינס"};
        for (String t : noise) {
            ok(Net.pantsNoiseHit(t, "פיירוז"),
             "pants noise " + t);
            ok(Net.pantsPlaylistNoise(t, "פיירוז"),
             "pants album " + t);
            eq(gate(t, "فيروز", "פיירוז"),
             Collections.emptyList(), "pants gate " + t);
        }
        eq(Net.pantsCleanSuggestions(Arrays.asList(
         "فيروز بناطيل", "Fairuz pants", "פיירוז מכנסיים",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("فيروز نسم علينا الهوى"),
         "pants suggestions");
        ok(Net.pantsAwareScore(song("Fairuz pants"),
         "فيروز", "פיירוז") == -100, "pants score noise");
        ok(!Net.pantsPlaylistBelongs(
         "ألبوم فيروز بناطيل", "", "فيروز", "פיירוז",
         false), "pants artist album ar");
        ok(!Net.pantsPlaylistBelongs(
         "אלבום פיירוז מכנסיים", "", "فيروز", "פיירוז",
         false), "pants artist album he");
        ok(!Net.pantsPlaylistBelongs(
         "Fairuz pants album", "", "فيروز", "פיירוז",
         false), "pants artist album latin");
        ok(!Net.pantsPlaylistBelongs(
         "ألبوم فيروز صورة بنطلون", "", "فيروز",
         "פיירוז", false), "pants artist album photo");
        ok(Net.pantsPlaylistBelongs(
         "ألبوم فيروز نسم علينا الهوى", "", "فيروز",
         "פיירוז", false), "pants artist album real kept");
        ok(Net.pantsPlaylistBelongs(
         "ألبوم فيروز نسم تصميم البناطيل", "", "فيروز",
         "פיירוז", false),
         "pants artist album credit kept");
        ok(Net.pantsPlaylistBelongs(
         "אלבום פיירוז נסם עיצוב מכנסיים", "", "فيروز",
         "פיירוז", false),
         "pants artist album he credit kept");
        ok(!Net.pantsPlaylistNoise(
         "ألبوم فيروز نسم تصميم البناطيل", "فيروز"),
         "pants album credit not noise");

        // בקשה מפורשת בכל כתב נשמרת בין־כתבית
        String[][] explicit = {
         {"فيروز بنطلون", "fairuz pants"},
         {"Fairuz pants", "פיירוז מכנסיים"},
         {"פיירוז מכנסיים", "فيروز بناطيل"},
         {"فيروز صورة بنطلون", "fairuz pants"},
         {"Fairuz pants photo", "פיירוז תמונת מכנסיים"},
         {"فيروز بناطيل", "פיירוז במכנסיים"},
         {"פיירוז ג'ינס", "fairuz jeans"},
         {"فيروز جينز", "פיירוז מכנסיים"},
         {"Fairuz jeans", "فيروز جينز"},
         {"פיירוז מכנסיים", "fairuz trousers"},
         {"فيروز سروال", "فيروز سروال"},
         {"بنطلون فيروز", "fairuz trousers"}};
        for (String[] e : explicit) {
            ok(!Net.pantsNoiseHit(e[0], e[1]),
             "pants explicit noise " + e[0] + " <- " + e[1]);
            eq(gateExplicit(e[0], e[1]),
             Arrays.asList(e[0]),
             "pants explicit gate " + e[0] + " <- " + e[1]);
        }
        eq(Net.pantsCleanSuggestions(Arrays.asList(
         "فيروز صورة بنطلون", "فيروز نسم علينا الهوى"),
         "fairuz pants"),
         Arrays.asList("فيروز صورة بنطلون",
          "فيروز نسم علينا الهوى"),
         "pants explicit suggestions kept");
        // הצעות כשהקורא שלח רק שאילתה מומרת
        // (مكنسييم/بانتس/جينس)
        eq(Net.pantsCleanSuggestions(Arrays.asList(
         "فيروز بناطيل", "فيروز نسم علينا الهوى"),
         "فيروز مكنسييم"),
         Arrays.asList("فيروز بناطيل",
          "فيروز نسم علينا الهوى"),
         "pants converted he suggestions kept");
        eq(Net.pantsCleanSuggestions(Arrays.asList(
         "Fairuz pants", "فيروز نسم علينا الهوى"),
         "فيروز بانتس"),
         Arrays.asList("Fairuz pants",
          "فيروز نسم علينا الهوى"),
         "pants converted latin suggestions kept");
        eq(Net.pantsCleanSuggestions(Arrays.asList(
         "فيروز جينز", "فيروز نسم علينا الهوى"),
         "فيروز جينس"),
         Arrays.asList("فيروز جينز",
          "فيروز نسم علينا الهوى"),
         "pants converted jeans suggestions kept");
        ok(!Net.pantsPlaylistNoise(
         "ألبوم فيروز صورة بنطلون", "fairuz pants"),
         "pants explicit album kept");
        // בקשה מפורשת לשתי משפחות שומרת את שתיהן
        eq(gate("Fairuz pants dress",
         Net.familyQueryToArabic("fairuz pants dress",
          Logic.queryToArabic("fairuz pants dress")),
         "fairuz pants dress"),
         Arrays.asList("Fairuz pants dress"),
         "pants+dress explicit both kept");
        eq(gate("Fairuz pants shirt",
         Net.familyQueryToArabic("fairuz pants shirt",
          Logic.queryToArabic("fairuz pants shirt")),
         "fairuz pants shirt"),
         Arrays.asList("Fairuz pants shirt"),
         "pants+shirt explicit both kept");
        eq(gate("Fairuz pants hat",
         Net.familyQueryToArabic("fairuz pants hat",
          Logic.queryToArabic("fairuz pants hat")),
         "fairuz pants hat"),
         Arrays.asList("Fairuz pants hat"),
         "pants+hat explicit both kept");
        eq(gate("Fairuz pants watch",
         Net.familyQueryToArabic("fairuz pants watch",
          Logic.queryToArabic("fairuz pants watch")),
         "fairuz pants watch"),
         Arrays.asList("Fairuz pants watch"),
         "pants+watch explicit both kept");
        eq(gate("Fairuz pants handbag",
         Net.familyQueryToArabic("fairuz pants handbag",
          Logic.queryToArabic("fairuz pants handbag")),
         "fairuz pants handbag"),
         Arrays.asList("Fairuz pants handbag"),
         "pants+bags explicit both kept");
        eq(gate("Fairuz pants shoes",
         Net.familyQueryToArabic("fairuz pants shoes",
          Logic.queryToArabic("fairuz pants shoes")),
         "fairuz pants shoes"),
         Arrays.asList("Fairuz pants shoes"),
         "pants+shoes explicit both kept");
        eq(gate("פיירוז מכנסיים שמלות",
         Net.familyQueryToArabic("פיירוז מכנסיים שמלות",
          Logic.queryToArabic("פיירוז מכנסיים שמלות")),
         "פיירוז מכנסיים שמלות"),
         Arrays.asList("פיירוז מכנסיים שמלות"),
         "pants+dress he explicit both kept");
        eq(gate("פיירוז חולצות מכנסיים",
         Net.familyQueryToArabic("פיירוז חולצות מכנסיים",
          Logic.queryToArabic("פיירוז חולצות מכנסיים")),
         "פיירוז חולצות מכנסיים"),
         Arrays.asList("פיירוז חולצות מכנסיים"),
         "pants+shirt he explicit both kept");

        // לא מצילה רעש אחר ולהפך, כולל אחים
        // (שמלות/חולצות/כובעים/שעונים/תיקים/נעליים/
        // בושם/אופנה/ראיון)
        String[][] other = {
         {"فيروز ملصقات", "fairuz pants"},
         {"Fairuz pants", "fairuz sticker"},
         {"Fairuz wallpaper", "fairuz pants"},
         {"Fairuz pants", "fairuz wallpaper"},
         {"فيروز صور", "fairuz pants"},
         {"Fairuz pants", "fairuz photos"},
         {"فيروز صورة بنطلون", "فيروز صور"},
         {"Fairuz design", "fairuz pants design"},
         {"فيروز تصميم", "فيروز تصميم البناطيل"},
         {"פיירוז עיצוב", "פיירוז עיצוב מכנסיים"},
         {"فيروز بنطلون مقابلة", "fairuz pants"},
         {"Fairuz pants", "fairuz interview"},
         {"فيروز بنطلون ملصقات", "fairuz pants"},
         {"فيروز عطر", "fairuz pants"},
         {"Fairuz pants", "fairuz perfume"},
         {"فيروز أزياء", "fairuz pants"},
         {"Fairuz pants", "fairuz fashion"},
         {"فيروز أحذية", "fairuz pants"},
         {"Fairuz pants", "fairuz shoes"},
         {"فيروز حقائب", "fairuz pants"},
         {"Fairuz pants", "fairuz handbag"},
         {"فيروز ساعات", "fairuz pants"},
         {"Fairuz pants", "fairuz watch"},
         {"فيروز قبعات", "fairuz pants"},
         {"Fairuz pants", "fairuz hat"},
         {"فيروز قميص", "fairuz pants"},
         {"Fairuz pants", "fairuz shirt"},
         {"فيروز فستان", "fairuz pants"},
         {"Fairuz pants", "fairuz dress"},
         {"פיירוז נעליים", "פיירוז מכנסיים"},
         {"פיירוז מכנסיים", "פיירוז תיקים"},
         {"פיירוז מכנסיים", "פיירוז שעונים"},
         {"פיירוז מכנסיים", "פיירוז כובעים"},
         {"פיירוז חולצות", "פיירוז מכנסיים"},
         {"פיירוז מכנסיים", "פיירוז חולצות"},
         {"פיירוז שמלות", "פיירוז מכנסיים"},
         {"פיירוז מכנסיים", "פיירוז שמלות"}};
        for (String[] e : other) {
            eq(gateExplicit(e[0], e[1]),
             Collections.emptyList(),
             "pants other gate " + e[0] + " <- " + e[1]);
            eq(Net.pantsCleanSuggestions(Arrays.asList(
             e[0], "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList("فيروز نسم علينا الهوى"),
             "pants other sugg " + e[0] + " <- " + e[1]);
        }

        // כוונות בלי ערבית מזויפת
        ok(Net.pantsQueryToArabic("fairuz pants",
         Logic.queryToArabic("fairuz pants"))
         .contains("بناطيل"), "pants intent pants");
        ok(!Net.pantsQueryToArabic("fairuz pants",
         Logic.queryToArabic("fairuz pants"))
         .contains("بانتس"), "pants intent no fake latin");
        ok(Net.pantsQueryToArabic("fairuz trousers",
         Logic.queryToArabic("fairuz trousers"))
         .contains("بناطيل"), "pants intent trousers");
        ok(!Net.pantsQueryToArabic("fairuz trousers",
         Logic.queryToArabic("fairuz trousers"))
         .contains("تروسيرس"),
         "pants intent trousers no fake");
        ok(Net.pantsQueryToArabic("fairuz jeans",
         Logic.queryToArabic("fairuz jeans"))
         .contains("جينز"), "pants intent jeans");
        ok(!Net.pantsQueryToArabic("fairuz jeans",
         Logic.queryToArabic("fairuz jeans"))
         .contains("جيانس"), "pants intent jeans no fake");
        ok(Net.pantsQueryToArabic("fairuz pants photo",
         Logic.queryToArabic("fairuz pants photo"))
         .contains("صورة بناطيل"), "pants intent photo");
        ok(Net.pantsQueryToArabic("fairuz jeans photo",
         Logic.queryToArabic("fairuz jeans photo"))
         .contains("صورة جينز"),
         "pants intent jeans photo");
        ok(Net.pantsQueryToArabic("fairuz pants design",
         Logic.queryToArabic("fairuz pants design"))
         .contains("تصميم البناطيل"),
         "pants intent design");
        ok(Net.pantsQueryToArabic("fairuz jeans design",
         Logic.queryToArabic("fairuz jeans design"))
         .contains("تصميم الجينز"),
         "pants intent jeans design");
        ok(Net.pantsQueryToArabic("פיירוז מכנסיים",
         Logic.queryToArabic("פיירוז מכנסיים"))
         .contains("بناطيل"), "pants intent he");
        ok(!Net.pantsQueryToArabic("פיירוז מכנסיים",
         Logic.queryToArabic("פיירוז מכנסיים"))
         .contains("مكنسييم"), "pants intent no fake he");
        ok(Net.pantsQueryToArabic("פיירוז במכנסיים",
         Logic.queryToArabic("פיירוז במכנסיים"))
         .contains("بناطيل"),
         "pants intent he prefixed");
        ok(Net.pantsQueryToArabic("פיירוז המכנסיים",
         Logic.queryToArabic("פיירוז המכנסיים"))
         .contains("بناطيل"), "pants intent he definite");
        ok(Net.pantsQueryToArabic("פיירוז מכנס",
         Logic.queryToArabic("פיירוז מכנס"))
         .contains("بنطلون"), "pants intent he singular");
        ok(Net.pantsQueryToArabic("פיירוז ג'ינס",
         Logic.queryToArabic("פיירוז ג'ינס"))
         .contains("جينز"), "pants intent he jeans");
        ok(!Net.pantsQueryToArabic("פיירוז ג'ינס",
         Logic.queryToArabic("פיירוז ג'ינס"))
         .contains("جينس"),
         "pants intent he jeans no fake");
        ok(Net.pantsQueryToArabic("פיירוז תמונת מכנסיים",
         Logic.queryToArabic("פיירוז תמונת מכנסיים"))
         .contains("صورة بناطيل"),
         "pants intent he photo");
        ok(Net.pantsQueryToArabic("פיירוז תמונת ג'ינס",
         Logic.queryToArabic("פיירוז תמונת ג'ינס"))
         .contains("صورة جينز"),
         "pants intent he jeans photo");
        ok(Net.pantsQueryToArabic("פיירוז עיצוב מכנסיים",
         Logic.queryToArabic("פיירוז עיצוב מכנסיים"))
         .contains("تصميم البناطيل"),
         "pants intent he design");
        ok(Net.pantsQueryToArabic("פיירוז עיצוב ג'ינס",
         Logic.queryToArabic("פיירוז עיצוב ג'ינס"))
         .contains("تصميم الجينز"),
         "pants intent he jeans design");
        ok(Net.pantsQueryToArabic("فيروز سروال",
         Logic.queryToArabic("فيروز سروال"))
         .contains("سروال"), "pants intent sirwal kept");
        ok(Net.pantsQueryToArabic("فيروز سراويل",
         Logic.queryToArabic("فيروز سراويل"))
         .contains("سراويل"),
         "pants intent sirwal plural kept");
        ok(Net.familyQueryToArabic("fairuz pants dress",
         Logic.queryToArabic("fairuz pants dress"))
         .contains("بناطيل"), "pants intent family pants");
        ok(Net.familyQueryToArabic("fairuz pants dress",
         Logic.queryToArabic("fairuz pants dress"))
         .contains("فستان"), "pants intent family dress");
        ok(Net.familyQueryToArabic("fairuz pants shirt",
         Logic.queryToArabic("fairuz pants shirt"))
         .contains("بناطيل"),
         "pants intent family pants shirt");
        ok(Net.familyQueryToArabic("fairuz pants shirt",
         Logic.queryToArabic("fairuz pants shirt"))
         .contains("قميص"),
         "pants intent family shirt");

        // עוברים: שיר אמיתי, פריד חכאית גרמי, אקפלה,
        // שמע־בלבד, radio edit, קרדיט־עיצוב, מילה־בשיר
        String[] keep = {"فيروز نسم علينا الهوى",
         "فيروز نسم علينا الهوى بدون موسيقى",
         "فيروز صوت فقط", "Fairuz radio edit",
         "Fairuz a cappella", "פיירוז אקפלה",
         "فيروز نسم علينا الهوى تصميم البناطيل",
         "Fairuz pants design", "פיירוז עיצוב מכנסיים",
         "فيروز فستان النوم", "פיירוז שמלת לילה",
         "Fairuz night dress", "فيروز قميص يوسف",
         "פיירוז חולצת לילה", "فيروز ثوب",
         "פיירוז בגד", "Fairuz pantsuit",
         "Fairuz panting", "Fairuz jean"};
        for (String k : keep) {
            ok(!Net.pantsNoiseHit(k, "פיירוז"),
             "pants keep noise " + k);
            eq(gate(k, "فيروز", "פיירוז"),
             Arrays.asList(k), "pants keep gate " + k);
        }
        eq(gate("فريد الأطرش حكاية غرامي",
         "فريد الأطرش", "פריד אל־אטרש"),
         Arrays.asList("فريد الأطرش حكاية غرامي"),
         "pants farid gate kept");
        eq(Net.pantsCleanSuggestions(Arrays.asList(
         "Fairuz pants design",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("Fairuz pants design",
          "فيروز نسم علينا الهوى"),
         "pants credit suggestion kept");

        // מילה־בשיר/מילה אחרת בשאילתה לא מצילה מכנסיים
        // מסחריים, ולהפך מכנסיים מפורשים לא הופכים אותה
        // למכנסיים
        eq(gateExplicit("فيروز بنطلون", "פיירוז בגד"),
         Collections.emptyList(),
         "pants garment he query no rescue");
        eq(gateExplicit("Fairuz pants",
         "fairuz pantsuit"),
         Collections.emptyList(),
         "pants pantsuit query no rescue");
        eq(gateExplicit("Fairuz jeans", "fairuz jean"),
         Collections.emptyList(),
         "pants jean query no rescue");

        // מכנסיים אינם גרסה קצרה
        ok(!Logic.hasShortVersionMarker(
         song("Fairuz pants")),
         "pants not short marker latin");
        ok(!Logic.hasShortVersionMarker(
         song("Fairuz jeans")),
         "pants not short marker jeans");
        ok(!Logic.hasShortVersionMarker(
         song("فيروز بناطيل")),
         "pants not short marker ar");
        ok(!Logic.hasShortVersionMarker(
         song("فيروز بنطلون قصير")),
         "pants short-pants ar not short marker");
        ok(!Logic.wantsShortVersionQuery("fairuz pants"),
         "pants not short query");
        ok(!Logic.wantsShortVersionQuery("fairuz trousers"),
         "pants not short query trousers");
        ok(!Logic.wantsShortVersionQuery("fairuz jeans"),
         "pants not short query jeans");
        ok(!Logic.wantsShortVersionQuery("פיירוז מכנסיים"),
         "pants not short query he");
        ok(!Logic.wantsShortVersionQuery("פיירוז ג'ינס"),
         "pants not short query he jeans");
        ok(!Logic.wantsShortVersionQuery("فيروز بناطيل"),
         "pants not short query ar");
        return count;
    }
}
