package com.shirarabic.app;
import java.util.*;
// Search tests 58.10: gloves on the singer's name,
// closed uniformly in Net (gate/suggestions/albums/
// artist page) in every script, like shoes in 58.1,
// bags in 58.2, watches in 58.3, hats in 58.4,
// shirts in 58.5, dresses/skirts in 58.6, pants/
// jeans in 58.7, coats/jackets in 58.8 and scarves/
// headscarves in 58.9. כף יד/كف and gloved are song
// words, not commercial gloves.
public final class Test590Search {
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
        for (Song s : Net.glovesArabicOnly(
                Arrays.asList(song(title)),
                arabicQuery, rawQuery)) {
            out.add(s.titleAr);
        }
        return out;
    }
    private static List<String> gateExplicit(String title,
                                             String raw) {
        return gate(title,
                Net.glovesQueryToArabic(raw,
                        Logic.queryToArabic(raw)), raw);
    }

    public static int run() {
        count = 0;
        // כפפות על שם הזמר נדחות בכל כתב, כולל תחיליות
        // מחוברות, סמיכות قفازات فيروز/כפפות חורף
        // וצורת صورة X
        String[] noise = {"فيروز قفازات",
         "فيروز قفاز", "قفازات فيروز", "قفاز فيروز",
         "فيروز صورة قفازات", "فيروز صور قفازات",
         "فيروز صورة قفاز",
         "فيروز بقفازات", "فيروز والقفازات",
         "فيروز للقفازات", "فيروز بالقفازات",
         "فيروز بقفاز", "فيروز والقفاز",
         "Fairuz gloves", "Fairuz glove",
         "Fairuz gloves photo", "Fairuz glove photo",
         "פיירוז כפפות", "פיירוז כפפה",
         "פיירוז בכפפות", "פיירוז הכפפות",
         "פיירוז לכפפות", "פיירוז וכפפות",
         "פיירוז הכפפה", "פיירוז בכפפה",
         "פיירוז כפפות חורף", "פיירוז כפפת חורף",
         "פיירוז תמונת כפפות", "פיירוז תמונות כפפות",
         "פיירוז תמונת כפפה", "פיירוז תמונות כפפה"};
        for (String t : noise) {
            ok(Net.glovesNoiseHit(t, "פיירוז"),
             "gloves noise " + t);
            ok(Net.glovesPlaylistNoise(t, "פיירוז"),
             "gloves album " + t);
            eq(gate(t, "فيروز", "פיירוז"),
             Collections.emptyList(), "gloves gate " + t);
        }
        eq(Net.glovesCleanSuggestions(Arrays.asList(
         "فيروز قفازات", "Fairuz gloves", "פיירוז כפפות",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("فيروز نسم علينا الهوى"),
         "gloves suggestions");
        ok(Net.glovesAwareScore(song("Fairuz gloves"),
         "فيروز", "פיירוז") == -100, "gloves score noise");
        ok(!Net.glovesPlaylistBelongs(
         "ألبوم فيروز قفازات", "", "فيروز", "פיירוז",
         false), "gloves artist album ar");
        ok(!Net.glovesPlaylistBelongs(
         "אלבום פיירוז כפפות", "", "فيروز", "פיירוז",
         false), "gloves artist album he");
        ok(!Net.glovesPlaylistBelongs(
         "Fairuz gloves album", "", "فيروز", "פיירוז",
         false), "gloves artist album latin");
        ok(!Net.glovesPlaylistBelongs(
         "ألبوم فيروز صورة قفازات", "", "فيروز",
         "פיירוז", false), "gloves artist album photo");
        ok(Net.glovesPlaylistBelongs(
         "ألبوم فيروز نسم علينا الهوى", "", "فيروز",
         "פיירוז", false), "gloves artist album real kept");
        ok(Net.glovesPlaylistBelongs(
         "ألبوم فيروز نسم تصميم القفازات", "", "فيروز",
         "פיירוז", false),
         "gloves artist album credit kept");
        ok(Net.glovesPlaylistBelongs(
         "אלבום פיירוז נסם עיצוב כפפות", "", "فيروز",
         "פיירוז", false),
         "gloves artist album he credit kept");
        ok(!Net.glovesPlaylistNoise(
         "ألبوم فيروز نسم تصميم القفازات", "فيروز"),
         "gloves album credit not noise");

        // בקשה מפורשת בכל כתב נשמרת בין־כתבית
        String[][] explicit = {
         {"فيروز قفازات", "fairuz gloves"},
         {"Fairuz gloves", "פיירוז כפפות"},
         {"פיירוז כפפות", "فيروز قفازات"},
         {"فيروز صورة قفازات", "fairuz gloves"},
         {"Fairuz gloves photo", "פיירוז תמונת כפפות"},
         {"فيروز قفازات", "פיירוז בכפפות"},
         {"פיירוז כפפה", "fairuz glove"},
         {"فيروز قفاز", "פיירוז כפפות"},
         {"Fairuz glove", "فيروز قفاز"},
         {"قفازات فيروز", "fairuz gloves"}};
        for (String[] e : explicit) {
            ok(!Net.glovesNoiseHit(e[0], e[1]),
             "gloves explicit noise " + e[0] + " <- " + e[1]);
            eq(gateExplicit(e[0], e[1]),
             Arrays.asList(e[0]),
             "gloves explicit gate " + e[0] + " <- " + e[1]);
        }
        eq(Net.glovesCleanSuggestions(Arrays.asList(
         "فيروز صورة قفازات", "فيروز نسم علينا الهوى"),
         "fairuz gloves"),
         Arrays.asList("فيروز صورة قفازات",
          "فيروز نسم علينا الهوى"),
         "gloves explicit suggestions kept");
        // הצעות כשהקורא שלח רק שאילתה מומרת
        // (كففوت/جلوفيس/كففة/جلوفي)
        eq(Net.glovesCleanSuggestions(Arrays.asList(
         "فيروز قفازات", "فيروز نسم علينا الهوى"),
         "فيروز كففوت"),
         Arrays.asList("فيروز قفازات",
          "فيروز نسم علينا الهوى"),
         "gloves converted he suggestions kept");
        eq(Net.glovesCleanSuggestions(Arrays.asList(
         "Fairuz gloves", "فيروز نسم علينا الهوى"),
         "فيروز جلوفيس"),
         Arrays.asList("Fairuz gloves",
          "فيروز نسم علينا الهوى"),
         "gloves converted latin suggestions kept");
        eq(Net.glovesCleanSuggestions(Arrays.asList(
         "فيروز قفاز", "فيروز نسم علينا الهوى"),
         "فيروز كففة"),
         Arrays.asList("فيروز قفاز",
          "فيروز نسم علينا الهوى"),
         "gloves converted he glove sugg kept");
        eq(Net.glovesCleanSuggestions(Arrays.asList(
         "فيروز قفاز", "فيروز نسم علينا الهوى"),
         "فيروز جلوفي"),
         Arrays.asList("فيروز قفاز",
          "فيروز نسم علينا الهوى"),
         "gloves converted latin glove sugg kept");
        ok(!Net.glovesPlaylistNoise(
         "ألبوم فيروز صورة قفازات", "fairuz gloves"),
         "gloves explicit album kept");
        // בקשה מפורשת לשתי משפחות שומרת את שתיהן
        eq(gate("Fairuz gloves scarf",
         Net.familyQueryToArabic("fairuz gloves scarf",
          Logic.queryToArabic("fairuz gloves scarf")),
         "fairuz gloves scarf"),
         Arrays.asList("Fairuz gloves scarf"),
         "gloves+scarf explicit both kept");
        eq(gate("Fairuz gloves coat",
         Net.familyQueryToArabic("fairuz gloves coat",
          Logic.queryToArabic("fairuz gloves coat")),
         "fairuz gloves coat"),
         Arrays.asList("Fairuz gloves coat"),
         "gloves+coat explicit both kept");
        eq(gate("Fairuz gloves pants",
         Net.familyQueryToArabic("fairuz gloves pants",
          Logic.queryToArabic("fairuz gloves pants")),
         "fairuz gloves pants"),
         Arrays.asList("Fairuz gloves pants"),
         "gloves+pants explicit both kept");
        eq(gate("Fairuz gloves dress",
         Net.familyQueryToArabic("fairuz gloves dress",
          Logic.queryToArabic("fairuz gloves dress")),
         "fairuz gloves dress"),
         Arrays.asList("Fairuz gloves dress"),
         "gloves+dress explicit both kept");
        eq(gate("Fairuz gloves shirt",
         Net.familyQueryToArabic("fairuz gloves shirt",
          Logic.queryToArabic("fairuz gloves shirt")),
         "fairuz gloves shirt"),
         Arrays.asList("Fairuz gloves shirt"),
         "gloves+shirt explicit both kept");
        eq(gate("Fairuz gloves hat",
         Net.familyQueryToArabic("fairuz gloves hat",
          Logic.queryToArabic("fairuz gloves hat")),
         "fairuz gloves hat"),
         Arrays.asList("Fairuz gloves hat"),
         "gloves+hat explicit both kept");
        eq(gate("Fairuz gloves watch",
         Net.familyQueryToArabic("fairuz gloves watch",
          Logic.queryToArabic("fairuz gloves watch")),
         "fairuz gloves watch"),
         Arrays.asList("Fairuz gloves watch"),
         "gloves+watch explicit both kept");
        eq(gate("Fairuz gloves handbag",
         Net.familyQueryToArabic("fairuz gloves handbag",
          Logic.queryToArabic("fairuz gloves handbag")),
         "fairuz gloves handbag"),
         Arrays.asList("Fairuz gloves handbag"),
         "gloves+bags explicit both kept");
        eq(gate("Fairuz gloves shoes",
         Net.familyQueryToArabic("fairuz gloves shoes",
          Logic.queryToArabic("fairuz gloves shoes")),
         "fairuz gloves shoes"),
         Arrays.asList("Fairuz gloves shoes"),
         "gloves+shoes explicit both kept");
        eq(gate("פיירוז כפפות צעיפים",
         Net.familyQueryToArabic("פיירוז כפפות צעיפים",
          Logic.queryToArabic("פיירוז כפפות צעיפים")),
         "פיירוז כפפות צעיפים"),
         Arrays.asList("פיירוז כפפות צעיפים"),
         "gloves+scarf he explicit both kept");
        eq(gate("פיירוז כפפות מעילים",
         Net.familyQueryToArabic("פיירוז כפפות מעילים",
          Logic.queryToArabic("פיירוז כפפות מעילים")),
         "פיירוז כפפות מעילים"),
         Arrays.asList("פיירוז כפפות מעילים"),
         "gloves+coat he explicit both kept");

        // לא מצילה רעש אחר ולהפך, כולל אחים
        // (צעיפים/מעילים/מכנסיים/שמלות/חולצות/כובעים/
        // שעונים/תיקים/נעליים/בושם/אופנה/ראיון)
        String[][] other = {
         {"فيروز ملصقات", "fairuz gloves"},
         {"Fairuz gloves", "fairuz sticker"},
         {"Fairuz wallpaper", "fairuz gloves"},
         {"Fairuz gloves", "fairuz wallpaper"},
         {"فيروز صور", "fairuz gloves"},
         {"Fairuz gloves", "fairuz photos"},
         {"فيروز صورة قفازات", "فيروز صور"},
         {"Fairuz design", "fairuz gloves design"},
         {"فيروز تصميم", "فيروز تصميم القفازات"},
         {"פיירוז עיצוב", "פיירוז עיצוב כפפות"},
         {"فيروز قفازات مقابلة", "fairuz gloves"},
         {"Fairuz gloves", "fairuz interview"},
         {"فيروز قفازات ملصقات", "fairuz gloves"},
         {"فيروز عطر", "fairuz gloves"},
         {"Fairuz gloves", "fairuz perfume"},
         {"فيروز أزياء", "fairuz gloves"},
         {"Fairuz gloves", "fairuz fashion"},
         {"فيروز أحذية", "fairuz gloves"},
         {"Fairuz gloves", "fairuz shoes"},
         {"فيروز حقائب", "fairuz gloves"},
         {"Fairuz gloves", "fairuz handbag"},
         {"فيروز ساعات", "fairuz gloves"},
         {"Fairuz gloves", "fairuz watch"},
         {"فيروز قبعات", "fairuz gloves"},
         {"Fairuz gloves", "fairuz hat"},
         {"فيروز قميص", "fairuz gloves"},
         {"Fairuz gloves", "fairuz shirt"},
         {"فيروز فستان", "fairuz gloves"},
         {"Fairuz gloves", "fairuz dress"},
         {"فيروز بناطيل", "fairuz gloves"},
         {"Fairuz gloves", "fairuz pants"},
         {"فيروز معاطف", "fairuz gloves"},
         {"Fairuz gloves", "fairuz coat"},
         {"فيروز أوشحة", "fairuz gloves"},
         {"Fairuz gloves", "fairuz scarf"},
         {"פיירוז נעליים", "פיירוז כפפות"},
         {"פיירוז כפפות", "פיירוז תיקים"},
         {"פיירוז כפפות", "פיירוז שעונים"},
         {"פיירוז כפפות", "פיירוז כובעים"},
         {"פיירוז חולצות", "פיירוז כפפות"},
         {"פיירוז כפפות", "פיירוז חולצות"},
         {"פיירוז שמלות", "פיירוז כפפות"},
         {"פיירוז כפפות", "פיירוז שמלות"},
         {"פיירוז מכנסיים", "פיירוז כפפות"},
         {"פיירוז כפפות", "פיירוז מכנסיים"},
         {"פיירוז מעילים", "פיירוז כפפות"},
         {"פיירוז כפפות", "פיירוז מעילים"},
         {"פיירוז צעיפים", "פיירוז כפפות"},
         {"פיירוז כפפות", "פיירוז צעיפים"}};
        for (String[] e : other) {
            eq(gateExplicit(e[0], e[1]),
             Collections.emptyList(),
             "gloves other gate " + e[0] + " <- " + e[1]);
            eq(Net.glovesCleanSuggestions(Arrays.asList(
             e[0], "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList("فيروز نسم علينا الهوى"),
             "gloves other sugg " + e[0] + " <- " + e[1]);
        }

        // כוונות בלי ערבית מזויפת
        ok(Net.glovesQueryToArabic("fairuz gloves",
         Logic.queryToArabic("fairuz gloves"))
         .contains("قفازات"), "gloves intent gloves");
        ok(!Net.glovesQueryToArabic("fairuz gloves",
         Logic.queryToArabic("fairuz gloves"))
         .contains("جلوفيس"),
         "gloves intent no fake latin");
        ok(Net.glovesQueryToArabic("fairuz glove",
         Logic.queryToArabic("fairuz glove"))
         .contains("قفاز"), "gloves intent glove");
        ok(!Net.glovesQueryToArabic("fairuz glove",
         Logic.queryToArabic("fairuz glove"))
         .contains("جلوفي"),
         "gloves intent glove no fake");
        ok(Net.glovesQueryToArabic("fairuz gloves photo",
         Logic.queryToArabic("fairuz gloves photo"))
         .contains("صورة قفازات"), "gloves intent photo");
        ok(Net.glovesQueryToArabic("fairuz glove photo",
         Logic.queryToArabic("fairuz glove photo"))
         .contains("صورة قفاز"),
         "gloves intent glove photo");
        ok(Net.glovesQueryToArabic("fairuz gloves design",
         Logic.queryToArabic("fairuz gloves design"))
         .contains("تصميم القفازات"),
         "gloves intent design");
        ok(Net.glovesQueryToArabic("fairuz glove design",
         Logic.queryToArabic("fairuz glove design"))
         .contains("تصميم القفاز"),
         "gloves intent glove design");
        ok(Net.glovesQueryToArabic("פיירוז כפפות",
         Logic.queryToArabic("פיירוז כפפות"))
         .contains("قفازات"), "gloves intent he plural");
        ok(!Net.glovesQueryToArabic("פיירוז כפפות",
         Logic.queryToArabic("פיירוז כפפות"))
         .contains("كففوت"),
         "gloves intent he plural no fake");
        ok(Net.glovesQueryToArabic("פיירוז כפפה",
         Logic.queryToArabic("פיירוז כפפה"))
         .contains("قفاز"), "gloves intent he");
        ok(!Net.glovesQueryToArabic("פיירוז כפפה",
         Logic.queryToArabic("פיירוז כפפה"))
         .contains("كففة"), "gloves intent no fake he");
        ok(Net.glovesQueryToArabic("פיירוז בכפפות",
         Logic.queryToArabic("פיירוז בכפפות"))
         .contains("قفازات"),
         "gloves intent he prefixed");
        ok(Net.glovesQueryToArabic("פיירוז הכפפות",
         Logic.queryToArabic("פיירוז הכפפות"))
         .contains("قفازات"), "gloves intent he definite");
        ok(Net.glovesQueryToArabic("פיירוז תמונת כפפות",
         Logic.queryToArabic("פיירוז תמונת כפפות"))
         .contains("صورة قفازات"),
         "gloves intent he photo");
        ok(Net.glovesQueryToArabic("פיירוז תמונת כפפה",
         Logic.queryToArabic("פיירוז תמונת כפפה"))
         .contains("صورة قفاز"),
         "gloves intent he glove photo");
        ok(Net.glovesQueryToArabic("פיירוז עיצוב כפפות",
         Logic.queryToArabic("פיירוז עיצוב כפפות"))
         .contains("تصميم القفازات"),
         "gloves intent he design");
        ok(Net.glovesQueryToArabic("פיירוז עיצוב כפפה",
         Logic.queryToArabic("פיירוז עיצוב כפפה"))
         .contains("تصميم القفاز"),
         "gloves intent he glove design");
        ok(Net.glovesQueryToArabic("فيروز قفازات",
         Logic.queryToArabic("فيروز قفازات"))
         .contains("قفازات"),
         "gloves intent arabic kept");
        ok(Net.glovesQueryToArabic("فيروز قفاز",
         Logic.queryToArabic("فيروز قفاز"))
         .contains("قفاز"),
         "gloves intent arabic glove kept");
        ok(Net.familyQueryToArabic("fairuz gloves scarf",
         Logic.queryToArabic("fairuz gloves scarf"))
         .contains("قفازات"),
         "gloves intent family gloves");
        ok(Net.familyQueryToArabic("fairuz gloves scarf",
         Logic.queryToArabic("fairuz gloves scarf"))
         .contains("وشاح"), "gloves intent family scarf");
        ok(Net.familyQueryToArabic("פיירוז כפפות צעיפים",
         Logic.queryToArabic("פיירוז כפפות צעיפים"))
         .contains("قفازات"),
         "gloves intent family he gloves");
        ok(Net.familyQueryToArabic("פיירוז כפפות צעיפים",
         Logic.queryToArabic("פיירוז כפפות צעיפים"))
         .contains("أوشحة"),
         "gloves intent family he scarf");

        // עוברים: שיר אמיתי, פריד חכאית גרמי, אקפלה,
        // שמע־בלבד, radio edit, קרדיט־עיצוב, מילה־בשיר
        String[] keep = {"فيروز نسم علينا الهوى",
         "فيروز نسم علينا الهوى بدون موسيقى",
         "فيروز صوت فقط", "Fairuz radio edit",
         "Fairuz a cappella", "פיירוז אקפלה",
         "فيروز نسم علينا الهوى تصميم القفازات",
         "Fairuz gloves design", "פיירוז עיצוב כפפות",
         "פיירוז כף יד", "فيروز كف", "Fairuz gloved",
         "فيروز لوحي بطرف المنديل", "פיירוז קצה המטפחת",
         "فيروز فستان النوم", "פיירוז שמלת לילה",
         "Fairuz night dress", "فيروز قميص يوسف",
         "פיירוז חולצת לילה", "Fairuz pantsuit",
         "Fairuz coat of arms"};
        for (String k : keep) {
            ok(!Net.glovesNoiseHit(k, "פיירוז"),
             "gloves keep noise " + k);
            eq(gate(k, "فيروز", "פיירוז"),
             Arrays.asList(k), "gloves keep gate " + k);
        }
        eq(gate("فريد الأطرش حكاية غرامي",
         "فريد الأطرش", "פריד אל־אטרש"),
         Arrays.asList("فريد الأطرش حكاية غرامي"),
         "gloves farid gate kept");
        eq(Net.glovesCleanSuggestions(Arrays.asList(
         "Fairuz gloves design",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("Fairuz gloves design",
          "فيروز نسم علينا الهوى"),
         "gloves credit suggestion kept");

        // מילה־בשיר בשאילתה לא מצילה כפפות מסחריות,
        // ולהפך כפפות מפורשות לא הופכות אותה לכפפות
        eq(gateExplicit("فيروز قفازات", "פיירוז כף יד"),
         Collections.emptyList(),
         "gloves song word he query no rescue");
        eq(gateExplicit("Fairuz gloves", "fairuz gloved"),
         Collections.emptyList(),
         "gloves gloved query no rescue");
        ok(!Net.glovesNoiseHit("פיירוז כף יד", "פיירוז"),
         "gloves he palm title not noise");

        // כפפות אינן גרסה קצרה, גם כפפות קצרות כבגד
        ok(!Logic.hasShortVersionMarker(
         song("Fairuz gloves")),
         "gloves not short marker latin");
        ok(!Logic.hasShortVersionMarker(
         song("Fairuz glove")),
         "gloves not short marker glove");
        ok(!Logic.hasShortVersionMarker(
         song("Fairuz short gloves")),
         "gloves short-gloves latin not short marker");
        ok(!Logic.hasShortVersionMarker(
         song("Fairuz short glove")),
         "gloves short-glove latin not short marker");
        ok(!Logic.hasShortVersionMarker(
         song("فيروز قفازات")),
         "gloves not short marker ar");
        ok(!Logic.hasShortVersionMarker(
         song("فيروز قفازات قصيرة")),
         "gloves short-gloves ar not short marker");
        ok(!Logic.hasShortVersionMarker(
         song("فيروز قفاز قصير")),
         "gloves short-glove ar not short marker");
        ok(!Logic.hasShortVersionMarker(
         song("פיירוז כפפות קצרות")),
         "gloves short-gloves he not short marker");
        ok(!Logic.hasShortVersionMarker(
         song("פיירוז כפפה קצרה")),
         "gloves short-glove he not short marker");
        ok(!Logic.wantsShortVersionQuery("fairuz gloves"),
         "gloves not short query");
        ok(!Logic.wantsShortVersionQuery("fairuz glove"),
         "gloves not short query glove");
        ok(!Logic.wantsShortVersionQuery("פיירוז כפפות"),
         "gloves not short query he");
        ok(!Logic.wantsShortVersionQuery("פיירוז כפפה"),
         "gloves not short query he glove");
        ok(!Logic.wantsShortVersionQuery("فيروز قفازات"),
         "gloves not short query ar");
        return count;
    }
}
