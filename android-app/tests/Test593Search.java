package com.shirarabic.app;
import java.util.*;
// Search tests 59.3: ties on the singer's name,
// closed uniformly in Net (gate/suggestions/albums/
// artist page) in every script, like shoes in 58.1,
// bags in 58.2, watches in 58.3, hats in 58.4,
// shirts in 58.5, dresses/skirts in 58.6, pants/
// jeans in 58.7, coats/jackets in 58.8, scarves/
// headscarves in 58.9, gloves in 59.0, socks in
// 59.1 and belts in 59.2. عنق alone (neck) and tie
// as a verb/draw (tie me/ties that bind/tie game)
// are song words, not commercial ties.
public final class Test593Search {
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
        for (Song s : Net.tiesArabicOnly(
                Arrays.asList(song(title)),
                arabicQuery, rawQuery)) {
            out.add(s.titleAr);
        }
        return out;
    }
    private static List<String> gateExplicit(String title,
                                             String raw) {
        return gate(title,
                Net.tiesQueryToArabic(raw,
                        Logic.queryToArabic(raw)), raw);
    }

    public static int run() {
        count = 0;
        // עניבות על שם הזמר נדחות בכל כתב, כולל תחיליות
        // מחוברות, סמיכות ربطة عنق فيروز/עניבת משי
        // וצורת صورة X
        String[] noise = {"فيروز ربطة عنق",
         "فيروز ربطات عنق", "ربطة عنق فيروز",
         "ربطات عنق فيروز", "فيروز ربطة عنق حرير",
         "فيروز ربطة العنق", "فيروز كرافات",
         "فيروز صورة ربطة عنق", "فيروز صور ربطات عنق",
         "فيروز صورة ربطات عنق",
         "فيروز بربطة عنق", "فيروز والربطة العنق",
         "فيروز لربطات عنق", "فيروز بالكرافات",
         "فيروز والكرافات",
         "Fairuz tie", "Fairuz ties",
         "Fairuz necktie", "Fairuz neckties",
         "Fairuz bow tie", "Fairuz bow ties",
         "Fairuz tie photo", "Fairuz ties photo",
         "Fairuz necktie photo",
         "פיירוז עניבה", "פיירוז עניבות",
         "פיירוז בעניבות", "פיירוז העניבות",
         "פיירוז לעניבות", "פיירוז ועניבות",
         "פיירוז העניבה", "פיירוז בעניבה",
         "פיירוז עניבת משי", "פיירוז עניבות משי",
         "פיירוז תמונת עניבה", "פיירוז תמונות עניבות",
         "פיירוז תמונת עניבות", "פיירוז תמונות עניבה"};
        for (String t : noise) {
            ok(Net.tiesNoiseHit(t, "פיירוז"),
             "ties noise " + t);
            ok(Net.tiesPlaylistNoise(t, "פיירוז"),
             "ties album " + t);
            eq(gate(t, "فيروز", "פיירוז"),
             Collections.emptyList(), "ties gate " + t);
        }
        eq(Net.tiesCleanSuggestions(Arrays.asList(
         "فيروز ربطة عنق", "Fairuz ties", "פיירוז עניבות",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("فيروز نسم علينا الهوى"),
         "ties suggestions");
        ok(Net.tiesAwareScore(song("Fairuz ties"),
         "فيروز", "פיירוז") == -100, "ties score noise");
        ok(Net.tiesAwareScore(song("Fairuz ties"),
         "فيروز ربطات عنق", "fairuz ties") != -100,
         "ties score explicit kept");
        ok(!Net.tiesPlaylistBelongs(
         "ألبوم فيروز ربطة عنق", "", "فيروز", "פיירוז",
         false), "ties artist album ar");
        ok(!Net.tiesPlaylistBelongs(
         "אלבום פיירוז עניבות", "", "فيروز", "פיירוז",
         false), "ties artist album he");
        ok(!Net.tiesPlaylistBelongs(
         "Fairuz ties album", "", "فيروز", "פיירוז",
         false), "ties artist album latin");
        ok(!Net.tiesPlaylistBelongs(
         "ألبوم فيروز صورة ربطة عنق", "", "فيروز",
         "פיירוז", false), "ties artist album photo");
        ok(Net.tiesPlaylistBelongs(
         "ألبوم فيروز ربطة عنق", "", "فيروز", "פיירוז",
         true), "ties artist album explicit kept");
        ok(Net.tiesPlaylistBelongs(
         "ألبوم فيروز نسم علينا الهوى", "", "فيروز",
         "פיירוז", false), "ties artist album real kept");
        ok(Net.tiesPlaylistBelongs(
         "ألبوم فيروز نسم تصميم ربطة العنق", "", "فيروز",
         "פיירוז", false),
         "ties artist album credit kept");
        ok(Net.tiesPlaylistBelongs(
         "אלבום פיירוז נסם עיצוב עניבה", "", "فيروز",
         "פיירוז", false),
         "ties artist album he credit kept");
        ok(Net.tiesPlaylistBelongs(
         "ألبوم فيروز عنق", "", "فيروز",
         "פיירוז", false),
         "ties artist album neck kept");
        ok(!Net.tiesPlaylistNoise(
         "ألبوم فيروز نسم تصميم ربطة العنق", "فيروز"),
         "ties album credit not noise");

        // בקשה מפורשת בכל כתב נשמרת בין־כתבית
        String[][] explicit = {
         {"فيروز ربطة عنق", "fairuz tie"},
         {"Fairuz ties", "פיירוז עניבות"},
         {"פיירוז עניבות", "فيروز ربطات عنق"},
         {"فيروز صورة ربطة عنق", "fairuz tie"},
         {"Fairuz tie photo", "פיירוז תמונות עניבות"},
         {"فيروز ربطات عنق", "פיירוז בעניבות"},
         {"פיירוז עניבה", "fairuz tie"},
         {"فيروز ربطة عنق", "פיירוז עניבות"},
         {"Fairuz necktie", "فيروز ربطة عنق"},
         {"ربطة عنق فيروز", "fairuz tie"},
         {"פיירוז עניבת משי", "fairuz tie"},
         {"فيروز كرافات", "fairuz ties"}};
        for (String[] e : explicit) {
            ok(!Net.tiesNoiseHit(e[0], e[1]),
             "ties explicit noise " + e[0] + " <- " + e[1]);
            eq(gateExplicit(e[0], e[1]),
             Arrays.asList(e[0]),
             "ties explicit gate " + e[0] + " <- " + e[1]);
        }
        eq(Net.tiesCleanSuggestions(Arrays.asList(
         "فيروز صورة ربطة عنق", "فيروز نسم علينا الهوى"),
         "fairuz tie"),
         Arrays.asList("فيروز صورة ربطة عنق",
          "فيروز نسم علينا الهوى"),
         "ties explicit suggestions kept");
        // הצעות כשהקורא שלח רק שאילתה מומרת
        // (عنيبوت/عنيبة/تييس/تيي); عنق של צוואר ו־تيي مي
        // של שיר אינם מצילים עניבות
        eq(Net.tiesCleanSuggestions(Arrays.asList(
         "فيروز ربطات عنق", "فيروز نسم علينا الهوى"),
         "فيروز عنيبوت"),
         Arrays.asList("فيروز ربطات عنق",
          "فيروز نسم علينا الهوى"),
         "ties converted he suggestions kept");
        eq(Net.tiesCleanSuggestions(Arrays.asList(
         "فيروز ربطة عنق", "فيروز نسم علينا الهوى"),
         "فيروز عنيبة"),
         Arrays.asList("فيروز ربطة عنق",
          "فيروز نسم علينا الهوى"),
         "ties converted he tie sugg kept");
        eq(Net.tiesCleanSuggestions(Arrays.asList(
         "Fairuz ties", "فيروز نسم علينا الهوى"),
         "فيروز تييس"),
         Arrays.asList("Fairuz ties",
          "فيروز نسم علينا الهوى"),
         "ties converted latin suggestions kept");
        eq(Net.tiesCleanSuggestions(Arrays.asList(
         "فيروز ربطة عنق", "فيروز نسم علينا الهوى"),
         "فيروز تيي"),
         Arrays.asList("فيروز ربطة عنق",
          "فيروز نسم علينا الهوى"),
         "ties converted latin tie sugg kept");
        eq(Net.tiesCleanSuggestions(Arrays.asList(
         "فيروز ربطات عنق", "فيروز نسم علينا الهوى"),
         "فيروز عنق"),
         Arrays.asList("فيروز نسم علينا الهوى"),
         "ties converted neck no rescue");
        eq(Net.tiesCleanSuggestions(Arrays.asList(
         "Fairuz ties", "فيروز نسم علينا الهوى"),
         "فيروز تيي مي"),
         Arrays.asList("فيروز نسم علينا الهوى"),
         "ties converted tie-me no rescue");
        ok(!Net.tiesPlaylistNoise(
         "ألبوم فيروز صورة ربطة عنق", "fairuz tie"),
         "ties explicit album kept");
        // בקשה מפורשת לשתי משפחות שומרת את שתיהן
        String[] otherFamily = {"belts", "socks",
         "gloves", "scarf", "coat", "pants", "dress",
         "shirt", "hat", "watch", "handbag", "shoes"};
        for (String f : otherFamily) {
            String q = "fairuz ties " + f;
            eq(gate("Fairuz ties " + f,
             Net.familyQueryToArabic(q,
              Logic.queryToArabic(q)), q),
             Arrays.asList("Fairuz ties " + f),
             "ties+" + f + " explicit both kept");
        }
        eq(gate("פיירוז עניבות חגורות",
         Net.familyQueryToArabic("פיירוז עניבות חגורות",
          Logic.queryToArabic("פיירוז עניבות חגורות")),
         "פיירוז עניבות חגורות"),
         Arrays.asList("פיירוז עניבות חגורות"),
         "ties+belts he explicit both kept");
        eq(gate("פיירוז עניבות גרביים",
         Net.familyQueryToArabic("פיירוז עניבות גרביים",
          Logic.queryToArabic("פיירוז עניבות גרביים")),
         "פיירוז עניבות גרביים"),
         Arrays.asList("פיירוז עניבות גרביים"),
         "ties+socks he explicit both kept");

        // לא מצילה רעש אחר ולהפך, כולל אחים
        // (חגורות/גרביים/כפפות/צעיפים/מעילים/מכנסיים/
        // שמלות/חולצות/כובעים/שעונים/תיקים/נעליים/בושם/
        // אופנה/ראיון) ומילות־שיר (عنق/tie me/tie game)
        String[][] other = {
         {"فيروز ملصقات", "fairuz ties"},
         {"Fairuz ties", "fairuz sticker"},
         {"Fairuz wallpaper", "fairuz ties"},
         {"Fairuz ties", "fairuz wallpaper"},
         {"فيروز صور", "fairuz ties"},
         {"Fairuz ties", "fairuz photos"},
         {"فيروز صورة ربطة عنق", "فيروز صور"},
         {"Fairuz design", "fairuz tie design"},
         {"فيروز تصميم", "فيروز تصميم ربطة العنق"},
         {"פיירוז עיצוב", "פיירוז עיצוב עניבה"},
         {"فيروز ربطة عنق مقابلة", "fairuz tie"},
         {"Fairuz ties", "fairuz interview"},
         {"فيروز ربطة عنق ملصقات", "fairuz tie"},
         {"فيروز عطر", "fairuz ties"},
         {"Fairuz ties", "fairuz perfume"},
         {"فيروز أزياء", "fairuz ties"},
         {"Fairuz ties", "fairuz fashion"},
         {"فيروز أحذية", "fairuz ties"},
         {"Fairuz ties", "fairuz shoes"},
         {"فيروز حقائب", "fairuz ties"},
         {"Fairuz ties", "fairuz handbag"},
         {"فيروز ساعات", "fairuz ties"},
         {"Fairuz ties", "fairuz watch"},
         {"فيروز قبعات", "fairuz ties"},
         {"Fairuz ties", "fairuz hat"},
         {"فيروز قميص", "fairuz ties"},
         {"Fairuz ties", "fairuz shirt"},
         {"فيروز فستان", "fairuz ties"},
         {"Fairuz ties", "fairuz dress"},
         {"فيروز بناطيل", "fairuz ties"},
         {"Fairuz ties", "fairuz pants"},
         {"فيروز معاطف", "fairuz ties"},
         {"Fairuz ties", "fairuz coat"},
         {"فيروز أوشحة", "fairuz ties"},
         {"Fairuz ties", "fairuz scarf"},
         {"فيروز قفازات", "fairuz ties"},
         {"Fairuz ties", "fairuz gloves"},
         {"فيروز جوارب", "fairuz ties"},
         {"Fairuz ties", "fairuz socks"},
         {"فيروز أحزمة", "fairuz ties"},
         {"Fairuz ties", "fairuz belts"},
         {"פיירוז נעליים", "פיירוז עניבות"},
         {"פיירוז עניבות", "פיירוז תיקים"},
         {"פיירוז עניבות", "פיירוז שעונים"},
         {"פיירוז עניבות", "פיירוז כובעים"},
         {"פיירוז חולצות", "פיירוז עניבות"},
         {"פיירוז עניבות", "פיירוז חולצות"},
         {"פיירוז שמלות", "פיירוז עניבות"},
         {"פיירוז עניבות", "פיירוז שמלות"},
         {"פיירוז מכנסיים", "פיירוז עניבות"},
         {"פיירוז עניבות", "פיירוז מכנסיים"},
         {"פיירוז מעילים", "פיירוז עניבות"},
         {"פיירוז עניבות", "פיירוז מעילים"},
         {"פיירוז צעיפים", "פיירוז עניבות"},
         {"פיירוז עניבות", "פיירוז צעיפים"},
         {"פיירוז כפפות", "פיירוז עניבות"},
         {"פיירוז עניבות", "פיירוז כפפות"},
         {"פיירוז גרביים", "פיירוז עניבות"},
         {"פיירוז עניבות", "פיירוז גרביים"},
         {"פיירוז חגורות", "פיירוז עניבות"},
         {"פיירוז עניבות", "פיירוז חגורות"},
         {"Fairuz ties", "fairuz tie me"},
         {"فيروز ربطات عنق", "فيروز عنق"},
         {"Fairuz tie", "fairuz neck"},
         {"Fairuz ties", "fairuz tie game"}};
        for (String[] e : other) {
            eq(gateExplicit(e[0], e[1]),
             Collections.emptyList(),
             "ties other gate " + e[0] + " <- " + e[1]);
            eq(Net.tiesCleanSuggestions(Arrays.asList(
             e[0], "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList("فيروز نسم علينا الهوى"),
             "ties other sugg " + e[0] + " <- " + e[1]);
        }

        // כוונות בלי ערבית מזויפת
        ok(Net.tiesQueryToArabic("fairuz ties",
         Logic.queryToArabic("fairuz ties"))
         .contains("ربطات عنق"), "ties intent ties");
        ok(!Net.tiesQueryToArabic("fairuz ties",
         Logic.queryToArabic("fairuz ties"))
         .contains("تييس"),
         "ties intent no fake latin");
        ok(Net.tiesQueryToArabic("fairuz tie",
         Logic.queryToArabic("fairuz tie"))
         .contains("ربطة عنق"), "ties intent tie");
        ok(!Net.tiesQueryToArabic("fairuz tie",
         Logic.queryToArabic("fairuz tie"))
         .contains("تيي"), "ties intent tie no fake");
        ok(Net.tiesQueryToArabic("fairuz necktie",
         Logic.queryToArabic("fairuz necktie"))
         .contains("ربطة عنق"), "ties intent necktie");
        ok(Net.tiesQueryToArabic("fairuz neckties",
         Logic.queryToArabic("fairuz neckties"))
         .contains("ربطات عنق"),
         "ties intent neckties");
        ok(Net.tiesQueryToArabic("fairuz tie photo",
         Logic.queryToArabic("fairuz tie photo"))
         .contains("صورة ربطة عنق"),
         "ties intent photo");
        ok(Net.tiesQueryToArabic("fairuz ties photo",
         Logic.queryToArabic("fairuz ties photo"))
         .contains("صورة ربطات عنق"),
         "ties intent ties photo");
        ok(Net.tiesQueryToArabic("fairuz tie design",
         Logic.queryToArabic("fairuz tie design"))
         .contains("تصميم ربطة العنق"),
         "ties intent design");
        ok(Net.tiesQueryToArabic("fairuz ties design",
         Logic.queryToArabic("fairuz ties design"))
         .contains("تصميم ربطات العنق"),
         "ties intent ties design");
        ok(Net.tiesQueryToArabic("פיירוז עניבות",
         Logic.queryToArabic("פיירוז עניבות"))
         .contains("ربطات عنق"),
         "ties intent he plural");
        ok(!Net.tiesQueryToArabic("פיירוז עניבות",
         Logic.queryToArabic("פיירוז עניבות"))
         .contains("عنيبوت"),
         "ties intent he plural no fake");
        ok(Net.tiesQueryToArabic("פיירוז עניבה",
         Logic.queryToArabic("פיירוז עניבה"))
         .contains("ربطة عنق"), "ties intent he");
        ok(!Net.tiesQueryToArabic("פיירוז עניבה",
         Logic.queryToArabic("פיירוז עניבה"))
         .contains("عنيبة"), "ties intent no fake he");
        ok(Net.tiesQueryToArabic("פיירוז בעניבות",
         Logic.queryToArabic("פיירוז בעניבות"))
         .contains("ربطات عنق"),
         "ties intent he prefixed");
        ok(Net.tiesQueryToArabic("פיירוז העניבות",
         Logic.queryToArabic("פיירוז העניבות"))
         .contains("ربطات عنق"),
         "ties intent he definite");
        ok(Net.tiesQueryToArabic("פיירוז תמונות עניבות",
         Logic.queryToArabic("פיירוז תמונות עניבות"))
         .contains("صورة ربطات عنق"),
         "ties intent he photo");
        ok(Net.tiesQueryToArabic("פיירוז תמונת עניבה",
         Logic.queryToArabic("פיירוז תמונת עניבה"))
         .contains("صورة ربطة عنق"),
         "ties intent he tie photo");
        ok(Net.tiesQueryToArabic("פיירוז עיצוב עניבות",
         Logic.queryToArabic("פיירוז עיצוב עניבות"))
         .contains("تصميم ربطات العنق"),
         "ties intent he design");
        ok(Net.tiesQueryToArabic("פיירוז עיצוב עניבה",
         Logic.queryToArabic("פיירוז עיצוב עניבה"))
         .contains("تصميم ربطة العنق"),
         "ties intent he tie design");
        ok(Net.tiesQueryToArabic("فيروز ربطات عنق",
         Logic.queryToArabic("فيروز ربطات عنق"))
         .contains("ربطات عنق"),
         "ties intent arabic kept");
        ok(Net.tiesQueryToArabic("فيروز ربطة عنق",
         Logic.queryToArabic("فيروز ربطة عنق"))
         .contains("ربطة عنق"),
         "ties intent arabic tie kept");
        ok(Net.familyQueryToArabic("fairuz ties belts",
         Logic.queryToArabic("fairuz ties belts"))
         .contains("ربطات عنق"),
         "ties intent family ties");
        ok(Net.familyQueryToArabic("fairuz ties belts",
         Logic.queryToArabic("fairuz ties belts"))
         .contains("أحزمة"),
         "ties intent family belts");
        ok(Net.familyQueryToArabic("פיירוז עניבות חגורות",
         Logic.queryToArabic("פיירוז עניבות חגורות"))
         .contains("ربطات عنق"),
         "ties intent family he ties");
        ok(Net.familyQueryToArabic("פיירוז עניבות חגורות",
         Logic.queryToArabic("פיירוז עניבות חגורות"))
         .contains("أحزمة"),
         "ties intent family he belts");

        // עוברים: שיר אמיתי, פריד חכאית גרמי, אקפלה,
        // שמע־בלבד, radio edit, קרדיט־עיצוב, מילה־בשיר
        String[] keep = {"فيروز نسم علينا الهوى",
         "فيروز نسم علينا الهوى بدون موسيقى",
         "فيروز صوت فقط", "Fairuz radio edit",
         "Fairuz a cappella", "פיירוז אקפלה",
         "فيروز نسم علينا الهوى تصميم ربطة العنق",
         "Fairuz tie design", "פיירוז עיצוב עניבה",
         "فيروز عنق", "فيروز عنقها",
         "Fairuz tie me", "Fairuz ties that bind",
         "Fairuz tie game", "Fairuz tied",
         "פיירוז צוואר",
         "פיירוז חגור", "Fairuz belted",
         "فيروز حزام الأمان", "Fairuz seat belt",
         "פיירוז חגורת בטיחות",
         "فيروز جرب", "פיירוז מגרב",
         "Fairuz socked",
         "فيروز لوحي بطرف المنديل", "פיירוז קצה המטפחת",
         "فيروز فستان النوم", "פיירוז שמלת לילה",
         "Fairuz night dress", "فيروز قميص يوسف",
         "Fairuz pantsuit", "Fairuz coat of arms",
         "פיירוז כף יד", "فيروز كف", "Fairuz gloved"};
        for (String k : keep) {
            ok(!Net.tiesNoiseHit(k, "פיירוז"),
             "ties keep noise " + k);
            eq(gate(k, "فيروز", "פיירוז"),
             Arrays.asList(k), "ties keep gate " + k);
        }
        eq(gate("فريد الأطرش حكاية غرامي",
         "فريد الأطرش", "פריד אל־אטרש"),
         Arrays.asList("فريد الأطرش حكاية غرامي"),
         "ties farid gate kept");
        eq(Net.tiesCleanSuggestions(Arrays.asList(
         "Fairuz tie design",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("Fairuz tie design",
          "فيروز نسم علينا الهوى"),
         "ties credit suggestion kept");
        eq(Net.tiesCleanSuggestions(Arrays.asList(
         "فيروز عنق",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("فيروز عنق",
          "فيروز نسم علينا الهوى"),
         "ties neck suggestion kept");

        // מילה־בשיר בשאילתה לא מצילה עניבות מסחריות,
        // ולהפך עניבות מפורשות לא הופכות אותה לעניבות
        eq(gateExplicit("فيروز ربطات عنق", "فيروز عنق"),
         Collections.emptyList(),
         "ties neck ar query no rescue");
        eq(gateExplicit("Fairuz ties", "fairuz tie me"),
         Collections.emptyList(),
         "ties tie-me query no rescue");
        eq(gateExplicit("Fairuz ties", "fairuz tie game"),
         Collections.emptyList(),
         "ties tie-game query no rescue");
        eq(gateExplicit("פיירוז עניבות", "פיירוז צוואר"),
         Collections.emptyList(),
         "ties neck he query no rescue");
        ok(!Net.tiesNoiseHit("فيروز عنق", "פיירוז"),
         "ties ar neck title not noise");
        ok(!Net.tiesNoiseHit("Fairuz tie me", "פיירוז"),
         "ties tie-me title not noise");
        ok(!Net.tiesExplicitQuery("fairuz tie me"),
         "ties tie-me not explicit");
        ok(!Net.tiesExplicitQuery("فيروز عنق"),
         "ties neck ar not explicit");
        ok(!Net.tiesExplicitQuery("פיירוז צוואר"),
         "ties neck he not explicit");

        // עניבות אינן גרסה קצרה; עניבה קצרה/ربطة عنق
        // قصيرة/short tie כבגד אינן סמן קצר
        ok(!Logic.hasShortVersionMarker(
         song("Fairuz ties")),
         "ties not short marker latin");
        ok(!Logic.hasShortVersionMarker(
         song("Fairuz tie")),
         "ties not short marker tie");
        ok(!Logic.hasShortVersionMarker(
         song("Fairuz short tie")),
         "ties short-tie not short marker");
        ok(!Logic.hasShortVersionMarker(
         song("Fairuz short ties")),
         "ties short-ties not short marker");
        ok(!Logic.hasShortVersionMarker(
         song("Fairuz short necktie")),
         "ties short-necktie not short marker");
        ok(!Logic.hasShortVersionMarker(
         song("فيروز ربطات عنق")),
         "ties not short marker ar");
        ok(!Logic.hasShortVersionMarker(
         song("فيروز ربطة عنق")),
         "ties not short marker ar tie");
        ok(!Logic.hasShortVersionMarker(
         song("فيروز ربطة عنق قصيرة")),
         "ties short ar tie not short marker");
        ok(!Logic.hasShortVersionMarker(
         song("فيروز ربطات عنق قصيرة")),
         "ties short ar ties not short marker");
        ok(!Logic.hasShortVersionMarker(
         song("פיירוז עניבות קצרות")),
         "ties short-ties he not short marker");
        ok(!Logic.hasShortVersionMarker(
         song("פיירוז עניבה קצרה")),
         "ties short-tie he not short marker");
        ok(!Logic.wantsShortVersionQuery("fairuz ties"),
         "ties not short query");
        ok(!Logic.wantsShortVersionQuery("fairuz tie"),
         "ties not short query tie");
        ok(!Logic.wantsShortVersionQuery("פיירוז עניבות"),
         "ties not short query he");
        ok(!Logic.wantsShortVersionQuery("פיירוז עניבה"),
         "ties not short query he tie");
        ok(!Logic.wantsShortVersionQuery("فيروز ربطات عنق"),
         "ties not short query ar");
        return count;
    }
}
