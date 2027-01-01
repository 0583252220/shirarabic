package com.shirarabic.app;
import java.util.*;
// Search tests 58.5: shirts/t-shirts/hoodies on the
// singer's name, closed uniformly in Net (gate/
// suggestions/albums/artist page) in every script,
// like shoes in 58.1, bags in 58.2, watches in 58.3
// and hats in 58.4. قميص يوسف/قميص النوم/חולצת
// לילה, שמלה/فستان/dress and shirtless are song
// words, not a commercial shirt.
public final class Test585Search {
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
        for (Song s : Net.shirtArabicOnly(
                Arrays.asList(song(title)),
                arabicQuery, rawQuery)) {
            out.add(s.titleAr);
        }
        return out;
    }
    private static List<String> gateExplicit(String title,
                                             String raw) {
        return gate(title,
                Net.shirtQueryToArabic(raw,
                        Logic.queryToArabic(raw)), raw);
    }

    public static int run() {
        count = 0;
        // חולצות על שם הזמר נדחות בכל כתב, כולל תחיליות
        // מחוברות, סמיכות قميص فيروز וצורת صورة X
        String[] noise = {"فيروز قميص",
         "فيروز قمصان", "قميص فيروز", "قمصان فيروز",
         "فيروز تيشيرت", "فيروز تيشيرتات",
         "فيروز هودي", "فيروز هوديز",
         "فيروز سويتشيرت", "فيروز صورة قميص",
         "فيروز صور قمصان", "فيروز صورة تيشيرت",
         "فيروز بقميص", "فيروز والقميص",
         "فيروز للقمصان", "فيروز بالقمصان",
         "فيروز بالتيشيرت", "فيروز والهودي",
         "Fairuz shirt", "Fairuz shirts",
         "Fairuz t-shirt", "Fairuz t-shirts",
         "Fairuz tshirt", "Fairuz hoodie",
         "Fairuz hoodies", "Fairuz sweatshirt",
         "Fairuz shirt photo", "Fairuz t-shirt photo",
         "Fairuz hoodie photo",
         "פיירוז חולצה", "פיירוז חולצות",
         "פיירוז בחולצות", "פיירוז החולצות",
         "פיירוז לחולצות", "פיירוז וחולצות",
         "פיירוז החולצה", "פיירוז בחולצה",
         "פיירוז טישירט", "פיירוז טי-שירט",
         "פיירוז קפוצון", "פיירוז סווטשירט",
         "פיירוז תמונת חולצה",
         "פיירוז תמונות חולצות"};
        for (String t : noise) {
            ok(Net.shirtNoiseHit(t, "פיירוז"),
             "shirt noise " + t);
            ok(Net.shirtPlaylistNoise(t, "פיירוז"),
             "shirt album " + t);
            eq(gate(t, "فيروز", "פיירוז"),
             Collections.emptyList(), "shirt gate " + t);
        }
        eq(Net.shirtCleanSuggestions(Arrays.asList(
         "فيروز قمصان", "Fairuz shirt", "פיירוז חולצות",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("فيروز نسم علينا الهوى"),
         "shirt suggestions");
        ok(Net.shirtAwareScore(song("Fairuz shirt"),
         "فيروز", "פיירוז") == -100, "shirt score noise");
        ok(!Net.shirtPlaylistBelongs(
         "ألبوم فيروز قمصان", "", "فيروز", "פיירוז",
         false), "shirt artist album ar");
        ok(!Net.shirtPlaylistBelongs(
         "אלבום פיירוז חולצות", "", "فيروز", "פיירוז",
         false), "shirt artist album he");
        ok(!Net.shirtPlaylistBelongs(
         "Fairuz shirt album", "", "فيروز", "פיירוז",
         false), "shirt artist album latin");
        ok(!Net.shirtPlaylistBelongs(
         "ألبوم فيروز صورة قميص", "", "فيروز",
         "פיירוז", false), "shirt artist album photo");
        ok(Net.shirtPlaylistBelongs(
         "ألبوم فيروز نسم علينا الهوى", "", "فيروز",
         "פיירוז", false), "shirt artist album real kept");
        ok(Net.shirtPlaylistBelongs(
         "ألبوم فيروز نسم تصميم القمصان", "", "فيروز",
         "פיירוז", false),
         "shirt artist album credit kept");
        ok(Net.shirtPlaylistBelongs(
         "אלבום פיירוז נסם עיצוב חולצות", "", "فيروز",
         "פיירוז", false),
         "shirt artist album he credit kept");
        ok(!Net.shirtPlaylistNoise(
         "ألبوم فيروز نسم تصميم القمصان", "فيروز"),
         "shirt album credit not noise");
        ok(Net.shirtPlaylistBelongs(
         "ألبوم فيروز قميص يوسف", "", "فيروز",
         "פיירוז", false),
         "shirt artist album song phrase kept");

        // בקשה מפורשת בכל כתב נשמרת בין־כתבית
        String[][] explicit = {
         {"فيروز قميص", "fairuz shirt"},
         {"Fairuz shirt", "פיירוז חולצות"},
         {"פיירוז חולצות", "فيروز قمصان"},
         {"فيروز صورة قميص", "fairuz shirt"},
         {"Fairuz shirt photo", "פיירוז תמונת חולצה"},
         {"فيروز قمصان", "פיירוז בחולצות"},
         {"פיירוז טישירט", "fairuz t-shirt"},
         {"فيروز تيشيرت", "פיירוז טי-שירט"},
         {"Fairuz hoodies", "فيروز هوديز"},
         {"פיירוז קפוצון", "fairuz hoodie"},
         {"فيروز هودي", "فيروز هودي"},
         {"قميص فيروز", "fairuz shirts"}};
        for (String[] e : explicit) {
            ok(!Net.shirtNoiseHit(e[0], e[1]),
             "shirt explicit noise " + e[0] + " <- " + e[1]);
            eq(gateExplicit(e[0], e[1]),
             Arrays.asList(e[0]),
             "shirt explicit gate " + e[0] + " <- " + e[1]);
        }
        eq(Net.shirtCleanSuggestions(Arrays.asList(
         "فيروز صورة قميص", "فيروز نسم علينا الهوى"),
         "fairuz shirt"),
         Arrays.asList("فيروز صورة قميص",
          "فيروز نسم علينا الهوى"),
         "shirt explicit suggestions kept");
        // הצעות כשהקורא שלח רק שאילתה מומרת
        // (شيرت/حولصوت)
        eq(Net.shirtCleanSuggestions(Arrays.asList(
         "فيروز قميص", "فيروز نسم علينا الهوى"),
         "فيروز شيرت"),
         Arrays.asList("فيروز قميص",
          "فيروز نسم علينا الهوى"),
         "shirt converted suggestions kept");
        eq(Net.shirtCleanSuggestions(Arrays.asList(
         "فيروز قمصان", "فيروز نسم علينا الهوى"),
         "فيروز حولصوت"),
         Arrays.asList("فيروز قمصان",
          "فيروز نسم علينا الهوى"),
         "shirt converted he suggestions kept");
        ok(!Net.shirtPlaylistNoise(
         "ألبوم فيروز صورة قميص", "fairuz shirt"),
         "shirt explicit album kept");
        // בקשה מפורשת לשתי משפחות שומרת את שתיהן
        eq(gate("Fairuz shirt hat",
         Net.familyQueryToArabic("fairuz shirt hat",
          Logic.queryToArabic("fairuz shirt hat")),
         "fairuz shirt hat"),
         Arrays.asList("Fairuz shirt hat"),
         "shirt+hat explicit both kept");
        eq(gate("Fairuz shirt watch",
         Net.familyQueryToArabic("fairuz shirt watch",
          Logic.queryToArabic("fairuz shirt watch")),
         "fairuz shirt watch"),
         Arrays.asList("Fairuz shirt watch"),
         "shirt+watch explicit both kept");
        eq(gate("Fairuz shirt handbag",
         Net.familyQueryToArabic("fairuz shirt handbag",
          Logic.queryToArabic("fairuz shirt handbag")),
         "fairuz shirt handbag"),
         Arrays.asList("Fairuz shirt handbag"),
         "shirt+bags explicit both kept");
        eq(gate("Fairuz shirt shoes",
         Net.familyQueryToArabic("fairuz shirt shoes",
          Logic.queryToArabic("fairuz shirt shoes")),
         "fairuz shirt shoes"),
         Arrays.asList("Fairuz shirt shoes"),
         "shirt+shoes explicit both kept");
        eq(gate("פיירוז חולצות כובעים",
         Net.familyQueryToArabic("פיירוז חולצות כובעים",
          Logic.queryToArabic("פיירוז חולצות כובעים")),
         "פיירוז חולצות כובעים"),
         Arrays.asList("פיירוז חולצות כובעים"),
         "shirt+hat he explicit both kept");

        // לא מצילה רעש אחר ולהפך, כולל אחים
        // (כובעים/שעונים/תיקים/נעליים/בושם/אופנה/ראיון)
        String[][] other = {
         {"فيروز ملصقات", "fairuz shirt"},
         {"Fairuz shirt", "fairuz sticker"},
         {"Fairuz wallpaper", "fairuz shirt"},
         {"Fairuz shirt", "fairuz wallpaper"},
         {"فيروز صور", "fairuz shirt"},
         {"Fairuz shirt", "fairuz photos"},
         {"فيروز صورة قميص", "فيروز صور"},
         {"Fairuz design", "fairuz shirt design"},
         {"فيروز تصميم", "فيروز تصميم القمصان"},
         {"פיירוז עיצוב", "פיירוז עיצוב חולצות"},
         {"فيروز قميص مقابلة", "fairuz shirt"},
         {"Fairuz shirt", "fairuz interview"},
         {"فيروز قميص ملصقات", "fairuz shirt"},
         {"فيروز عطر", "fairuz shirt"},
         {"Fairuz shirt", "fairuz perfume"},
         {"فيروز أزياء", "fairuz shirt"},
         {"Fairuz shirt", "fairuz fashion"},
         {"فيروز أحذية", "fairuz shirt"},
         {"Fairuz shirt", "fairuz shoes"},
         {"فيروز حقائب", "fairuz shirt"},
         {"Fairuz shirt", "fairuz handbag"},
         {"فيروز ساعات", "fairuz shirt"},
         {"Fairuz shirt", "fairuz watch"},
         {"فيروز قبعات", "fairuz shirt"},
         {"Fairuz shirt", "fairuz hat"},
         {"פיירוז נעליים", "פיירוז חולצות"},
         {"פיירוז חולצות", "פיירוז תיקים"},
         {"פיירוז חולצות", "פיירוז שעונים"},
         {"פיירוז חולצות", "פיירוז כובעים"}};
        for (String[] e : other) {
            eq(gateExplicit(e[0], e[1]),
             Collections.emptyList(),
             "shirt other gate " + e[0] + " <- " + e[1]);
            eq(Net.shirtCleanSuggestions(Arrays.asList(
             e[0], "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList("فيروز نسم علينا الهوى"),
             "shirt other sugg " + e[0] + " <- " + e[1]);
        }

        // כוונות בלי ערבית מזויפת
        ok(Net.shirtQueryToArabic("fairuz shirt",
         Logic.queryToArabic("fairuz shirt"))
         .contains("قميص"), "shirt intent shirt");
        ok(!Net.shirtQueryToArabic("fairuz shirt",
         Logic.queryToArabic("fairuz shirt"))
         .contains("شيرت"), "shirt intent no fake latin");
        ok(Net.shirtQueryToArabic("fairuz shirts",
         Logic.queryToArabic("fairuz shirts"))
         .contains("قمصان"), "shirt intent shirts");
        ok(!Net.shirtQueryToArabic("fairuz shirts",
         Logic.queryToArabic("fairuz shirts"))
         .contains("شيرتس"), "shirt intent shirts no fake");
        ok(Net.shirtQueryToArabic("fairuz t-shirt",
         Logic.queryToArabic("fairuz t-shirt"))
         .contains("تيشيرت"), "shirt intent t-shirt");
        ok(Net.shirtQueryToArabic("fairuz t-shirts",
         Logic.queryToArabic("fairuz t-shirts"))
         .contains("تيشيرتات"),
         "shirt intent t-shirts");
        ok(Net.shirtQueryToArabic("fairuz hoodie",
         Logic.queryToArabic("fairuz hoodie"))
         .contains("هودي"), "shirt intent hoodie");
        ok(!Net.shirtQueryToArabic("fairuz hoodie",
         Logic.queryToArabic("fairuz hoodie"))
         .contains("هوديي"), "shirt intent hoodie no fake");
        ok(Net.shirtQueryToArabic("fairuz hoodies",
         Logic.queryToArabic("fairuz hoodies"))
         .contains("هوديز"), "shirt intent hoodies");
        ok(Net.shirtQueryToArabic("fairuz sweatshirt",
         Logic.queryToArabic("fairuz sweatshirt"))
         .contains("سويتشيرت"),
         "shirt intent sweatshirt");
        ok(!Net.shirtQueryToArabic("fairuz sweatshirt",
         Logic.queryToArabic("fairuz sweatshirt"))
         .contains("سوياتشيرت"),
         "shirt intent sweatshirt no fake");
        ok(Net.shirtQueryToArabic("fairuz shirt photo",
         Logic.queryToArabic("fairuz shirt photo"))
         .contains("صورة قميص"), "shirt intent photo");
        ok(Net.shirtQueryToArabic("fairuz t-shirt photo",
         Logic.queryToArabic("fairuz t-shirt photo"))
         .contains("صورة تيشيرت"),
         "shirt intent t-shirt photo");
        ok(Net.shirtQueryToArabic("fairuz shirt design",
         Logic.queryToArabic("fairuz shirt design"))
         .contains("تصميم القمصان"),
         "shirt intent design");
        ok(Net.shirtQueryToArabic("פיירוז חולצות",
         Logic.queryToArabic("פיירוז חולצות"))
         .contains("قمصان"), "shirt intent he");
        ok(!Net.shirtQueryToArabic("פיירוז חולצות",
         Logic.queryToArabic("פיירוז חולצות"))
         .contains("حولصوت"), "shirt intent no fake he");
        ok(Net.shirtQueryToArabic("פיירוז בחולצות",
         Logic.queryToArabic("פיירוז בחולצות"))
         .contains("قمصان"),
         "shirt intent he prefixed");
        ok(Net.shirtQueryToArabic("פיירוז החולצות",
         Logic.queryToArabic("פיירוז החולצות"))
         .contains("قمصان"), "shirt intent he definite");
        ok(Net.shirtQueryToArabic("פיירוז חולצה",
         Logic.queryToArabic("פיירוז חולצה"))
         .contains("قميص"), "shirt intent he singular");
        ok(Net.shirtQueryToArabic("פיירוז טישירט",
         Logic.queryToArabic("פיירוז טישירט"))
         .contains("تيشيرت"), "shirt intent he tshirt");
        ok(!Net.shirtQueryToArabic("פיירוז טישירט",
         Logic.queryToArabic("פיירוז טישירט"))
         .contains("طيشيرط"),
         "shirt intent he tshirt no fake");
        ok(Net.shirtQueryToArabic("פיירוז קפוצון",
         Logic.queryToArabic("פיירוז קפוצון"))
         .contains("هودي"), "shirt intent he hoodie");
        ok(!Net.shirtQueryToArabic("פיירוז קפוצון",
         Logic.queryToArabic("פיירוז קפוצון"))
         .contains("قفوصون"),
         "shirt intent he hoodie no fake");
        ok(Net.shirtQueryToArabic("פיירוז תמונת חולצה",
         Logic.queryToArabic("פיירוז תמונת חולצה"))
         .contains("صورة قميص"),
         "shirt intent he photo");
        ok(Net.shirtQueryToArabic("פיירוז עיצוב חולצות",
         Logic.queryToArabic("פיירוז עיצוב חולצות"))
         .contains("تصميم القمصان"),
         "shirt intent he design");
        ok(Net.shirtQueryToArabic("فيروز تيشيرت",
         Logic.queryToArabic("فيروز تيشيرت"))
         .contains("تيشيرت"), "shirt intent tee kept");
        ok(Net.familyQueryToArabic("fairuz shirt hat",
         Logic.queryToArabic("fairuz shirt hat"))
         .contains("قميص"), "shirt intent family shirt");
        ok(Net.familyQueryToArabic("fairuz shirt hat",
         Logic.queryToArabic("fairuz shirt hat"))
         .contains("قبعة"), "shirt intent family hat");

        // עוברים: שיר אמיתי, פריד חכאית גרמי, אקפלה,
        // שמע־בלבד, radio edit, קרדיט־עיצוב, מילה־בשיר
        String[] keep = {"فيروز نسم علينا الهوى",
         "فيروز نسم علينا الهوى بدون موسيقى",
         "فيروز صوت فقط", "Fairuz radio edit",
         "Fairuz a cappella", "פיירוז אקפלה",
         "فيروز نسم علينا الهوى تصميم القمصان",
         "Fairuz shirt design", "פיירוז עיצוב חולצות",
         "فيروز قميص يوسف", "فيروز قميص النوم",
         "פיירוז חולצת לילה",
         "Fairuz shirtless"};
        for (String k : keep) {
            ok(!Net.shirtNoiseHit(k, "פיירוז"),
             "shirt keep noise " + k);
            eq(gate(k, "فيروز", "פיירוז"),
             Arrays.asList(k), "shirt keep gate " + k);
        }
        eq(gate("فريد الأطرش حكاية غرامي",
         "فريد الأطرش", "פריד אל־אטרש"),
         Arrays.asList("فريد الأطرش حكاية غرامي"),
         "shirt farid gate kept");
        eq(Net.shirtCleanSuggestions(Arrays.asList(
         "Fairuz shirt design",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("Fairuz shirt design",
          "فيروز نسم علينا الهوى"),
         "shirt credit suggestion kept");

        // מילה־בשיר/מילה אחרת בשאילתה לא מצילה חולצה
        // מסחרית, ולהפך חולצה מפורשת לא הופכת אותה
        // לחולצה
        eq(gateExplicit("فيروز قميص", "فيروز قميص يوسف"),
         Collections.emptyList(),
         "shirt yusuf query no rescue");
        eq(gateExplicit("פיירוז חולצות", "פיירוז שמלה"),
         Collections.emptyList(),
         "shirt dress he query no rescue");
        eq(gate("فيروز قميص",
         Logic.queryToArabic("fairuz dress"),
         "fairuz dress"),
         Collections.emptyList(),
         "shirt dress query no rescue");
        eq(gateExplicit("Fairuz shirt",
         "fairuz shirtless"),
         Collections.emptyList(),
         "shirt shirtless query no rescue");
        eq(Net.shirtQueryToArabic("فيروز قميص يوسف",
         "فيروز قميص يوسف"), "فيروز قميص يوسف",
         "shirt yusuf intent unchanged");

        // חולצות אינן גרסה קצרה
        ok(!Logic.hasShortVersionMarker(
         song("Fairuz shirt")),
         "shirt not short marker latin");
        ok(!Logic.hasShortVersionMarker(
         song("فيروز قمصان")),
         "shirt not short marker ar");
        ok(!Logic.hasShortVersionMarker(
         song("فيروز قميص قصير")),
         "shirt short-sleeve not short marker");
        ok(!Logic.wantsShortVersionQuery("fairuz shirt"),
         "shirt not short query");
        ok(!Logic.wantsShortVersionQuery(
         "fairuz t-shirt"), "shirt not short query tee");
        ok(!Logic.wantsShortVersionQuery("פיירוז חולצות"),
         "shirt not short query he");
        ok(!Logic.wantsShortVersionQuery("فيروز قمصان"),
         "shirt not short query ar");
        return count;
    }
}
