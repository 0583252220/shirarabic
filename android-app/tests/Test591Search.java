package com.shirarabic.app;
import java.util.*;
// Search tests 59.1: socks on the singer's name,
// closed uniformly in Net (gate/suggestions/albums/
// artist page) in every script, like shoes in 58.1,
// bags in 58.2, watches in 58.3, hats in 58.4,
// shirts in 58.5, dresses/skirts in 58.6, pants/
// jeans in 58.7, coats/jackets in 58.8, scarves/
// headscarves in 58.9 and gloves in 59.0. جرب/מגרב/
// מגרבי and socked are song words, not commercial
// socks; شراب is a drink word, not closed here.
public final class Test591Search {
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
        for (Song s : Net.socksArabicOnly(
                Arrays.asList(song(title)),
                arabicQuery, rawQuery)) {
            out.add(s.titleAr);
        }
        return out;
    }
    private static List<String> gateExplicit(String title,
                                             String raw) {
        return gate(title,
                Net.socksQueryToArabic(raw,
                        Logic.queryToArabic(raw)), raw);
    }

    public static int run() {
        count = 0;
        // גרביים על שם הזמר נדחים בכל כתב, כולל תחיליות
        // מחוברות, סמיכות جوارب فيروز/גרבי חורף
        // וצורת صورة X
        String[] noise = {"فيروز جوارب",
         "فيروز جورب", "جوارب فيروز", "جورب فيروز",
         "فيروز صورة جوارب", "فيروز صور جوارب",
         "فيروز صورة جورب",
         "فيروز بجوارب", "فيروز والجوارب",
         "فيروز للجوارب", "فيروز بالجوارب",
         "فيروز بجورب", "فيروز والجورب",
         "Fairuz socks", "Fairuz sock",
         "Fairuz socks photo", "Fairuz sock photo",
         "פיירוז גרביים", "פיירוז גרב",
         "פיירוז בגרביים", "פיירוז הגרביים",
         "פיירוז לגרביים", "פיירוז וגרביים",
         "פיירוז הגרב", "פיירוז בגרב",
         "פיירוז גרבי חורף", "פיירוז גרביי חורף",
         "פיירוז תמונת גרביים", "פיירוז תמונות גרביים",
         "פיירוז תמונת גרב", "פיירוז תמונות גרב"};
        for (String t : noise) {
            ok(Net.socksNoiseHit(t, "פיירוז"),
             "socks noise " + t);
            ok(Net.socksPlaylistNoise(t, "פיירוז"),
             "socks album " + t);
            eq(gate(t, "فيروز", "פיירוז"),
             Collections.emptyList(), "socks gate " + t);
        }
        eq(Net.socksCleanSuggestions(Arrays.asList(
         "فيروز جوارب", "Fairuz socks", "פיירוז גרביים",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("فيروز نسم علينا الهوى"),
         "socks suggestions");
        ok(Net.socksAwareScore(song("Fairuz socks"),
         "فيروز", "פיירוז") == -100, "socks score noise");
        ok(Net.socksAwareScore(song("Fairuz socks"),
         "فيروز جوارب", "fairuz socks") != -100,
         "socks score explicit kept");
        ok(!Net.socksPlaylistBelongs(
         "ألبوم فيروز جوارب", "", "فيروز", "פיירוז",
         false), "socks artist album ar");
        ok(!Net.socksPlaylistBelongs(
         "אלבום פיירוז גרביים", "", "فيروز", "פיירוז",
         false), "socks artist album he");
        ok(!Net.socksPlaylistBelongs(
         "Fairuz socks album", "", "فيروز", "פיירוז",
         false), "socks artist album latin");
        ok(!Net.socksPlaylistBelongs(
         "ألبوم فيروز صورة جوارب", "", "فيروز",
         "פיירוז", false), "socks artist album photo");
        ok(Net.socksPlaylistBelongs(
         "ألبوم فيروز جوارب", "", "فيروز", "פיירוז",
         true), "socks artist album explicit kept");
        ok(Net.socksPlaylistBelongs(
         "ألبوم فيروز نسم علينا الهوى", "", "فيروز",
         "פיירוז", false), "socks artist album real kept");
        ok(Net.socksPlaylistBelongs(
         "ألبوم فيروز نسم تصميم الجوارب", "", "فيروز",
         "פיירוז", false),
         "socks artist album credit kept");
        ok(Net.socksPlaylistBelongs(
         "אלבום פיירוז נסם עיצוב גרביים", "", "فيروز",
         "פיירוז", false),
         "socks artist album he credit kept");
        ok(!Net.socksPlaylistNoise(
         "ألبوم فيروز نسم تصميم الجوارب", "فيروز"),
         "socks album credit not noise");

        // בקשה מפורשת בכל כתב נשמרת בין־כתבית
        String[][] explicit = {
         {"فيروز جوارب", "fairuz socks"},
         {"Fairuz socks", "פיירוז גרביים"},
         {"פיירוז גרביים", "فيروز جوارب"},
         {"فيروز صورة جوارب", "fairuz socks"},
         {"Fairuz socks photo", "פיירוז תמונת גרביים"},
         {"فيروز جوارب", "פיירוז בגרביים"},
         {"פיירוז גרב", "fairuz sock"},
         {"فيروز جورب", "פיירוז גרביים"},
         {"Fairuz sock", "فيروز جورب"},
         {"جوارب فيروز", "fairuz socks"}};
        for (String[] e : explicit) {
            ok(!Net.socksNoiseHit(e[0], e[1]),
             "socks explicit noise " + e[0] + " <- " + e[1]);
            eq(gateExplicit(e[0], e[1]),
             Arrays.asList(e[0]),
             "socks explicit gate " + e[0] + " <- " + e[1]);
        }
        eq(Net.socksCleanSuggestions(Arrays.asList(
         "فيروز صورة جوارب", "فيروز نسم علينا الهوى"),
         "fairuz socks"),
         Arrays.asList("فيروز صورة جوارب",
          "فيروز نسم علينا الهوى"),
         "socks explicit suggestions kept");
        // הצעות כשהקורא שלח רק שאילתה מומרת
        // (جربييم/سوككس/سوكك); جرب של גרב היא מילה
        // אמיתית בשיר ואינה מצילה גרביים
        eq(Net.socksCleanSuggestions(Arrays.asList(
         "فيروز جوارب", "فيروز نسم علينا الهوى"),
         "فيروز جربييم"),
         Arrays.asList("فيروز جوارب",
          "فيروز نسم علينا الهوى"),
         "socks converted he suggestions kept");
        eq(Net.socksCleanSuggestions(Arrays.asList(
         "Fairuz socks", "فيروز نسم علينا الهوى"),
         "فيروز سوككس"),
         Arrays.asList("Fairuz socks",
          "فيروز نسم علينا الهوى"),
         "socks converted latin suggestions kept");
        eq(Net.socksCleanSuggestions(Arrays.asList(
         "فيروز جورب", "فيروز نسم علينا الهوى"),
         "فيروز سوكك"),
         Arrays.asList("فيروز جورب",
          "فيروز نسم علينا الهوى"),
         "socks converted latin sock sugg kept");
        eq(Net.socksCleanSuggestions(Arrays.asList(
         "فيروز جوارب", "فيروز نسم علينا الهوى"),
         "فيروز جرب"),
         Arrays.asList("فيروز نسم علينا الهوى"),
         "socks converted he sock no rescue");
        ok(!Net.socksPlaylistNoise(
         "ألبوم فيروز صورة جوارب", "fairuz socks"),
         "socks explicit album kept");
        // בקשה מפורשת לשתי משפחות שומרת את שתיהן
        eq(gate("Fairuz socks gloves",
         Net.familyQueryToArabic("fairuz socks gloves",
          Logic.queryToArabic("fairuz socks gloves")),
         "fairuz socks gloves"),
         Arrays.asList("Fairuz socks gloves"),
         "socks+gloves explicit both kept");
        eq(gate("Fairuz socks scarf",
         Net.familyQueryToArabic("fairuz socks scarf",
          Logic.queryToArabic("fairuz socks scarf")),
         "fairuz socks scarf"),
         Arrays.asList("Fairuz socks scarf"),
         "socks+scarf explicit both kept");
        eq(gate("Fairuz socks coat",
         Net.familyQueryToArabic("fairuz socks coat",
          Logic.queryToArabic("fairuz socks coat")),
         "fairuz socks coat"),
         Arrays.asList("Fairuz socks coat"),
         "socks+coat explicit both kept");
        eq(gate("Fairuz socks pants",
         Net.familyQueryToArabic("fairuz socks pants",
          Logic.queryToArabic("fairuz socks pants")),
         "fairuz socks pants"),
         Arrays.asList("Fairuz socks pants"),
         "socks+pants explicit both kept");
        eq(gate("Fairuz socks dress",
         Net.familyQueryToArabic("fairuz socks dress",
          Logic.queryToArabic("fairuz socks dress")),
         "fairuz socks dress"),
         Arrays.asList("Fairuz socks dress"),
         "socks+dress explicit both kept");
        eq(gate("Fairuz socks shirt",
         Net.familyQueryToArabic("fairuz socks shirt",
          Logic.queryToArabic("fairuz socks shirt")),
         "fairuz socks shirt"),
         Arrays.asList("Fairuz socks shirt"),
         "socks+shirt explicit both kept");
        eq(gate("Fairuz socks hat",
         Net.familyQueryToArabic("fairuz socks hat",
          Logic.queryToArabic("fairuz socks hat")),
         "fairuz socks hat"),
         Arrays.asList("Fairuz socks hat"),
         "socks+hat explicit both kept");
        eq(gate("Fairuz socks watch",
         Net.familyQueryToArabic("fairuz socks watch",
          Logic.queryToArabic("fairuz socks watch")),
         "fairuz socks watch"),
         Arrays.asList("Fairuz socks watch"),
         "socks+watch explicit both kept");
        eq(gate("Fairuz socks handbag",
         Net.familyQueryToArabic("fairuz socks handbag",
          Logic.queryToArabic("fairuz socks handbag")),
         "fairuz socks handbag"),
         Arrays.asList("Fairuz socks handbag"),
         "socks+bags explicit both kept");
        eq(gate("Fairuz socks shoes",
         Net.familyQueryToArabic("fairuz socks shoes",
          Logic.queryToArabic("fairuz socks shoes")),
         "fairuz socks shoes"),
         Arrays.asList("Fairuz socks shoes"),
         "socks+shoes explicit both kept");
        eq(gate("פיירוז גרביים כפפות",
         Net.familyQueryToArabic("פיירוז גרביים כפפות",
          Logic.queryToArabic("פיירוז גרביים כפפות")),
         "פיירוז גרביים כפפות"),
         Arrays.asList("פיירוז גרביים כפפות"),
         "socks+gloves he explicit both kept");
        eq(gate("פיירוז גרביים צעיפים",
         Net.familyQueryToArabic("פיירוז גרביים צעיפים",
          Logic.queryToArabic("פיירוז גרביים צעיפים")),
         "פיירוז גרביים צעיפים"),
         Arrays.asList("פיירוז גרביים צעיפים"),
         "socks+scarf he explicit both kept");

        // לא מצילה רעש אחר ולהפך, כולל אחים
        // (כפפות/צעיפים/מעילים/מכנסיים/שמלות/חולצות/
        // כובעים/שעונים/תיקים/נעליים/בושם/אופנה/ראיון)
        String[][] other = {
         {"فيروز ملصقات", "fairuz socks"},
         {"Fairuz socks", "fairuz sticker"},
         {"Fairuz wallpaper", "fairuz socks"},
         {"Fairuz socks", "fairuz wallpaper"},
         {"فيروز صور", "fairuz socks"},
         {"Fairuz socks", "fairuz photos"},
         {"فيروز صورة جوارب", "فيروز صور"},
         {"Fairuz design", "fairuz socks design"},
         {"فيروز تصميم", "فيروز تصميم الجوارب"},
         {"פיירוז עיצוב", "פיירוז עיצוב גרביים"},
         {"فيروز جوارب مقابلة", "fairuz socks"},
         {"Fairuz socks", "fairuz interview"},
         {"فيروز جوارب ملصقات", "fairuz socks"},
         {"فيروز عطر", "fairuz socks"},
         {"Fairuz socks", "fairuz perfume"},
         {"فيروز أزياء", "fairuz socks"},
         {"Fairuz socks", "fairuz fashion"},
         {"فيروز أحذية", "fairuz socks"},
         {"Fairuz socks", "fairuz shoes"},
         {"فيروز حقائب", "fairuz socks"},
         {"Fairuz socks", "fairuz handbag"},
         {"فيروز ساعات", "fairuz socks"},
         {"Fairuz socks", "fairuz watch"},
         {"فيروز قبعات", "fairuz socks"},
         {"Fairuz socks", "fairuz hat"},
         {"فيروز قميص", "fairuz socks"},
         {"Fairuz socks", "fairuz shirt"},
         {"فيروز فستان", "fairuz socks"},
         {"Fairuz socks", "fairuz dress"},
         {"فيروز بناطيل", "fairuz socks"},
         {"Fairuz socks", "fairuz pants"},
         {"فيروز معاطف", "fairuz socks"},
         {"Fairuz socks", "fairuz coat"},
         {"فيروز أوشحة", "fairuz socks"},
         {"Fairuz socks", "fairuz scarf"},
         {"فيروز قفازات", "fairuz socks"},
         {"Fairuz socks", "fairuz gloves"},
         {"פיירוז נעליים", "פיירוז גרביים"},
         {"פיירוז גרביים", "פיירוז תיקים"},
         {"פיירוז גרביים", "פיירוז שעונים"},
         {"פיירוז גרביים", "פיירוז כובעים"},
         {"פיירוז חולצות", "פיירוז גרביים"},
         {"פיירוז גרביים", "פיירוז חולצות"},
         {"פיירוז שמלות", "פיירוז גרביים"},
         {"פיירוז גרביים", "פיירוז שמלות"},
         {"פיירוז מכנסיים", "פיירוז גרביים"},
         {"פיירוז גרביים", "פיירוז מכנסיים"},
         {"פיירוז מעילים", "פיירוז גרביים"},
         {"פיירוז גרביים", "פיירוז מעילים"},
         {"פיירוז צעיפים", "פיירוז גרביים"},
         {"פיירוז גרביים", "פיירוז צעיפים"},
         {"פיירוז כפפות", "פיירוז גרביים"},
         {"פיירוז גרביים", "פיירוז כפפות"}};
        for (String[] e : other) {
            eq(gateExplicit(e[0], e[1]),
             Collections.emptyList(),
             "socks other gate " + e[0] + " <- " + e[1]);
            eq(Net.socksCleanSuggestions(Arrays.asList(
             e[0], "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList("فيروز نسم علينا الهوى"),
             "socks other sugg " + e[0] + " <- " + e[1]);
        }

        // כוונות בלי ערבית מזויפת
        ok(Net.socksQueryToArabic("fairuz socks",
         Logic.queryToArabic("fairuz socks"))
         .contains("جوارب"), "socks intent socks");
        ok(!Net.socksQueryToArabic("fairuz socks",
         Logic.queryToArabic("fairuz socks"))
         .contains("سوككس"),
         "socks intent no fake latin");
        ok(Net.socksQueryToArabic("fairuz sock",
         Logic.queryToArabic("fairuz sock"))
         .contains("جورب"), "socks intent sock");
        ok(!Net.socksQueryToArabic("fairuz sock",
         Logic.queryToArabic("fairuz sock"))
         .contains("سوكك"),
         "socks intent sock no fake");
        ok(Net.socksQueryToArabic("fairuz socks photo",
         Logic.queryToArabic("fairuz socks photo"))
         .contains("صورة جوارب"), "socks intent photo");
        ok(Net.socksQueryToArabic("fairuz sock photo",
         Logic.queryToArabic("fairuz sock photo"))
         .contains("صورة جورب"),
         "socks intent sock photo");
        ok(Net.socksQueryToArabic("fairuz socks design",
         Logic.queryToArabic("fairuz socks design"))
         .contains("تصميم الجوارب"),
         "socks intent design");
        ok(Net.socksQueryToArabic("fairuz sock design",
         Logic.queryToArabic("fairuz sock design"))
         .contains("تصميم الجورب"),
         "socks intent sock design");
        ok(Net.socksQueryToArabic("פיירוז גרביים",
         Logic.queryToArabic("פיירוז גרביים"))
         .contains("جوارب"), "socks intent he plural");
        ok(!Net.socksQueryToArabic("פיירוז גרביים",
         Logic.queryToArabic("פיירוז גרביים"))
         .contains("جربييم"),
         "socks intent he plural no fake");
        ok(Net.socksQueryToArabic("פיירוז גרב",
         Logic.queryToArabic("פיירוז גרב"))
         .contains("جورب"), "socks intent he");
        ok(!Net.socksQueryToArabic("פיירוז גרב",
         Logic.queryToArabic("פיירוז גרב"))
         .contains("جرب"), "socks intent no fake he");
        ok(Net.socksQueryToArabic("פיירוז בגרביים",
         Logic.queryToArabic("פיירוז בגרביים"))
         .contains("جوارب"),
         "socks intent he prefixed");
        ok(Net.socksQueryToArabic("פיירוז הגרביים",
         Logic.queryToArabic("פיירוז הגרביים"))
         .contains("جوارب"), "socks intent he definite");
        ok(Net.socksQueryToArabic("פיירוז תמונת גרביים",
         Logic.queryToArabic("פיירוז תמונת גרביים"))
         .contains("صورة جوارب"),
         "socks intent he photo");
        ok(Net.socksQueryToArabic("פיירוז תמונת גרב",
         Logic.queryToArabic("פיירוז תמונת גרב"))
         .contains("صورة جورب"),
         "socks intent he sock photo");
        ok(Net.socksQueryToArabic("פיירוז עיצוב גרביים",
         Logic.queryToArabic("פיירוז עיצוב גרביים"))
         .contains("تصميم الجوارب"),
         "socks intent he design");
        ok(Net.socksQueryToArabic("פיירוז עיצוב גרב",
         Logic.queryToArabic("פיירוז עיצוב גרב"))
         .contains("تصميم الجورب"),
         "socks intent he sock design");
        ok(Net.socksQueryToArabic("فيروز جوارب",
         Logic.queryToArabic("فيروز جوارب"))
         .contains("جوارب"),
         "socks intent arabic kept");
        ok(Net.socksQueryToArabic("فيروز جورب",
         Logic.queryToArabic("فيروز جورب"))
         .contains("جورب"),
         "socks intent arabic sock kept");
        ok(Net.familyQueryToArabic("fairuz socks gloves",
         Logic.queryToArabic("fairuz socks gloves"))
         .contains("جوارب"),
         "socks intent family socks");
        ok(Net.familyQueryToArabic("fairuz socks gloves",
         Logic.queryToArabic("fairuz socks gloves"))
         .contains("قفازات"),
         "socks intent family gloves");
        ok(Net.familyQueryToArabic("פיירוז גרביים כפפות",
         Logic.queryToArabic("פיירוז גרביים כפפות"))
         .contains("جوارب"),
         "socks intent family he socks");
        ok(Net.familyQueryToArabic("פיירוז גרביים כפפות",
         Logic.queryToArabic("פיירוז גרביים כפפות"))
         .contains("قفازات"),
         "socks intent family he gloves");

        // עוברים: שיר אמיתי, פריד חכאית גרמי, אקפלה,
        // שמע־בלבד, radio edit, קרדיט־עיצוב, מילה־בשיר
        String[] keep = {"فيروز نسم علينا الهوى",
         "فيروز نسم علينا الهوى بدون موسيقى",
         "فيروز صوت فقط", "Fairuz radio edit",
         "Fairuz a cappella", "פיירוז אקפלה",
         "فيروز نسم علينا الهوى تصميم الجوارب",
         "Fairuz socks design", "פיירוז עיצוב גרביים",
         "فيروز جرب", "פיירוז מגרב", "פיירוז מגרבי",
         "Fairuz socked",
         "فيروز لوحي بطرف المنديل", "פיירוז קצה המטפחת",
         "فيروز فستان النوم", "פיירוז שמלת לילה",
         "Fairuz night dress", "فيروز قميص يوسف",
         "פיירוז חולצת לילה", "Fairuz pantsuit",
         "Fairuz coat of arms", "פיירוז כף יד",
         "فيروز كف", "Fairuz gloved"};
        for (String k : keep) {
            ok(!Net.socksNoiseHit(k, "פיירוז"),
             "socks keep noise " + k);
            eq(gate(k, "فيروز", "פיירוז"),
             Arrays.asList(k), "socks keep gate " + k);
        }
        // شراب הוא משקה/מילה בשיר, לא גרביים כאן
        ok(!Net.socksNoiseHit("فيروز شراب", "פיירוז"),
         "socks sharab title not noise");
        eq(gate("فريد الأطرش حكاية غرامي",
         "فريد الأطرش", "פריד אל־אטרש"),
         Arrays.asList("فريد الأطرش حكاية غرامي"),
         "socks farid gate kept");
        eq(Net.socksCleanSuggestions(Arrays.asList(
         "Fairuz socks design",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("Fairuz socks design",
          "فيروز نسم علينا الهوى"),
         "socks credit suggestion kept");

        // מילה־בשיר בשאילתה לא מצילה גרביים מסחריים,
        // ולהפך גרביים מפורשים לא הופכים אותה לגרביים
        eq(gateExplicit("فيروز جوارب", "فيروز جرب"),
         Collections.emptyList(),
         "socks song word ar query no rescue");
        eq(gateExplicit("Fairuz socks", "fairuz socked"),
         Collections.emptyList(),
         "socks socked query no rescue");
        eq(gateExplicit("פיירוז גרביים", "פיירוז מגרב"),
         Collections.emptyList(),
         "socks maghreb query no rescue");
        eq(gateExplicit("פיירוז גרביים", "פיירוז מגרבי"),
         Collections.emptyList(),
         "socks maghrebi query no rescue");
        ok(!Net.socksNoiseHit("פיירוז מגרב", "פיירוז"),
         "socks he maghreb title not noise");
        ok(!Net.socksNoiseHit("فيروز جرب", "פיירוז"),
         "socks ar jarrab title not noise");

        // גרביים אינם גרסה קצרה, גם גרביים קצרים כבגד
        ok(!Logic.hasShortVersionMarker(
         song("Fairuz socks")),
         "socks not short marker latin");
        ok(!Logic.hasShortVersionMarker(
         song("Fairuz sock")),
         "socks not short marker sock");
        ok(!Logic.hasShortVersionMarker(
         song("Fairuz short socks")),
         "socks short-socks latin not short marker");
        ok(!Logic.hasShortVersionMarker(
         song("Fairuz short sock")),
         "socks short-sock latin not short marker");
        ok(!Logic.hasShortVersionMarker(
         song("فيروز جوارب")),
         "socks not short marker ar");
        ok(!Logic.hasShortVersionMarker(
         song("فيروز جوارب قصيرة")),
         "socks short-socks ar not short marker");
        ok(!Logic.hasShortVersionMarker(
         song("فيروز جورب قصير")),
         "socks short-sock ar not short marker");
        ok(!Logic.hasShortVersionMarker(
         song("פיירוז גרביים קצרים")),
         "socks short-socks he not short marker");
        ok(!Logic.hasShortVersionMarker(
         song("פיירוז גרב קצר")),
         "socks short-sock he not short marker");
        ok(!Logic.wantsShortVersionQuery("fairuz socks"),
         "socks not short query");
        ok(!Logic.wantsShortVersionQuery("fairuz sock"),
         "socks not short query sock");
        ok(!Logic.wantsShortVersionQuery("פיירוז גרביים"),
         "socks not short query he");
        ok(!Logic.wantsShortVersionQuery("פיירוז גרב"),
         "socks not short query he sock");
        ok(!Logic.wantsShortVersionQuery("فيروز جوارب"),
         "socks not short query ar");
        return count;
    }
}
