package com.shirarabic.app;
import java.util.*;
// Search tests 58.3: watches/clocks on the singer's name,
// closed uniformly in Net (gate/suggestions/albums/artist
// page) in every script, like shoes in 58.1 and bags in
// 58.2. ساعة as "hour" in a time phrase, שעון חול and
// watch as a verb are song words, not a commercial watch.
public final class Test583Search {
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
        for (Song s : Net.watchArabicOnly(
                Arrays.asList(song(title)),
                arabicQuery, rawQuery)) {
            out.add(s.titleAr);
        }
        return out;
    }
    private static List<String> gateExplicit(String title,
                                             String raw) {
        return gate(title,
                Net.watchQueryToArabic(raw,
                        Logic.queryToArabic(raw)), raw);
    }

    public static int run() {
        count = 0;
        // שעונים על שם הזמר נדחים בכל כתב, כולל תחיליות
        // מחוברות וצורת صورة X
        String[] noise = {"فيروز ساعة",
         "فيروز ساعات", "فيروز ساعة يد",
         "فيروز ساعات يد", "فيروز ساعة ذكية",
         "فيروز ساعة حائط", "فيروز صورة ساعة",
         "فيروز صور ساعات", "فيروز بساعة",
         "فيروز والساعة", "فيروز للساعات",
         "فيروز بالساعات", "ساعات فيروز",
         "Fairuz watch", "Fairuz watches",
         "Fairuz wristwatch", "Fairuz smartwatch",
         "Fairuz smart watch", "Fairuz clock",
         "Fairuz clocks", "Fairuz watch photo",
         "Fairuz wristwatch photo",
         "פיירוז שעון", "פיירוז שעונים",
         "פיירוז שעון יד", "פיירוז שעוני יד",
         "פיירוז שעון חכם", "פיירוז שעון קיר",
         "פיירוז בשעונים", "פיירוז השעונים",
         "פיירוז לשעונים", "פיירוז ושעונים",
         "פיירוז השעון", "פיירוז בשעון",
         "פיירוז תמונת שעון", "פיירוז תמונות שעונים"};
        for (String t : noise) {
            ok(Net.watchNoiseHit(t, "פיירוז"),
             "watch noise " + t);
            ok(Net.watchPlaylistNoise(t, "פיירוז"),
             "watch album " + t);
            eq(gate(t, "فيروز", "פיירוז"),
             Collections.emptyList(), "watch gate " + t);
        }
        eq(Net.watchCleanSuggestions(Arrays.asList(
         "فيروز ساعات", "Fairuz watch", "פיירוז שעונים",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("فيروز نسم علينا الهوى"),
         "watch suggestions");
        ok(Net.watchAwareScore(song("Fairuz watch"),
         "فيروز", "פיירוז") == -100, "watch score noise");
        ok(!Net.watchPlaylistBelongs(
         "ألبوم فيروز ساعات", "", "فيروز", "פיירוז",
         false), "watch artist album ar");
        ok(!Net.watchPlaylistBelongs(
         "אלבום פיירוז שעונים", "", "فيروز", "פיירוז",
         false), "watch artist album he");
        ok(!Net.watchPlaylistBelongs(
         "Fairuz watch album", "", "فيروز", "פיירוז",
         false), "watch artist album latin");
        ok(!Net.watchPlaylistBelongs(
         "ألبوم فيروز صورة ساعة", "", "فيروز",
         "פיירוז", false), "watch artist album photo");
        ok(Net.watchPlaylistBelongs(
         "ألبوم فيروز نسم علينا الهوى", "", "فيروز",
         "פיירוז", false), "watch artist album real kept");
        ok(Net.watchPlaylistBelongs(
         "ألبوم فيروز نسم تصميم الساعات", "", "فيروز",
         "פיירוז", false),
         "watch artist album credit kept");
        ok(Net.watchPlaylistBelongs(
         "אלבום פיירוז נסם עיצוב שעונים", "", "فيروز",
         "פיירוז", false),
         "watch artist album he credit kept");
        ok(!Net.watchPlaylistNoise(
         "ألبوم فيروز نسم تصميم الساعات", "فيروز"),
         "watch album credit not noise");
        ok(Net.watchPlaylistBelongs(
         "ألبوم فيروز كل ساعة", "", "فيروز", "פיירוז",
         false), "watch artist album hour phrase kept");

        // בקשה מפורשת בכל כתב נשמרת בין־כתבית
        String[][] explicit = {
         {"فيروز ساعة يد", "fairuz watch"},
         {"Fairuz watch", "פיירוז שעונים"},
         {"פיירוז שעונים", "فيروز ساعات"},
         {"فيروز صورة ساعة", "fairuz watch"},
         {"Fairuz watch photo", "פיירוז תמונת שעון"},
         {"فيروز ساعات", "פיירוז בשעונים"},
         {"פיירוז שעון יד", "fairuz wristwatch"},
         {"فيروز ساعة ذكية", "fairuz smartwatch"},
         {"Fairuz watches", "فيروز ساعات"},
         {"פיירוז שעון", "fairuz clock"}};
        for (String[] e : explicit) {
            ok(!Net.watchNoiseHit(e[0], e[1]),
             "watch explicit noise " + e[0] + " <- " + e[1]);
            eq(gateExplicit(e[0], e[1]),
             Arrays.asList(e[0]),
             "watch explicit gate " + e[0] + " <- " + e[1]);
        }
        eq(Net.watchCleanSuggestions(Arrays.asList(
         "فيروز صورة ساعة", "فيروز نسم علينا الهوى"),
         "fairuz watch"),
         Arrays.asList("فيروز صورة ساعة",
          "فيروز نسم علينا الهوى"),
         "watch explicit suggestions kept");
        ok(!Net.watchPlaylistNoise(
         "ألبوم فيروز صورة ساعة", "fairuz watch"),
         "watch explicit album kept");
        // בקשה מפורשת לשתי משפחות שומרת את שתיהן
        eq(gate("Fairuz watch handbag",
         Net.familyQueryToArabic("fairuz watch handbag",
          Logic.queryToArabic("fairuz watch handbag")),
         "fairuz watch handbag"),
         Arrays.asList("Fairuz watch handbag"),
         "watch+bags explicit both kept");
        eq(gate("Fairuz watch shoes",
         Net.familyQueryToArabic("fairuz watch shoes",
          Logic.queryToArabic("fairuz watch shoes")),
         "fairuz watch shoes"),
         Arrays.asList("Fairuz watch shoes"),
         "watch+shoes explicit both kept");

        // לא מצילה רעש אחר ולהפך, כולל אחים
        // (נעליים/תיקים/בושם/אופנה/ראיון)
        String[][] other = {
         {"فيروز ملصقات", "fairuz watch"},
         {"Fairuz watch", "fairuz sticker"},
         {"Fairuz wallpaper", "fairuz watch"},
         {"Fairuz watch", "fairuz wallpaper"},
         {"فيروز صور", "fairuz watch"},
         {"Fairuz watch", "fairuz photos"},
         {"فيروز صورة ساعة", "فيروز صور"},
         {"Fairuz design", "fairuz watch design"},
         {"فيروز تصميم", "فيروز تصميم الساعات"},
         {"פיירוז עיצוב", "פיירוז עיצוב שעונים"},
         {"فيروز ساعة يد مقابلة", "fairuz watch"},
         {"Fairuz watch", "fairuz interview"},
         {"فيروز ساعة يد ملصقات", "fairuz watch"},
         {"فيروز عطر", "fairuz watch"},
         {"Fairuz watch", "fairuz perfume"},
         {"فيروز أزياء", "fairuz watch"},
         {"Fairuz watch", "fairuz fashion"},
         {"فيروز أحذية", "fairuz watch"},
         {"Fairuz watch", "fairuz shoes"},
         {"فيروز حقائب", "fairuz watch"},
         {"Fairuz watch", "fairuz handbag"},
         {"פיירוז נעליים", "פיירוז שעונים"},
         {"פיירוז שעונים", "פיירוז תיקים"}};
        for (String[] e : other) {
            eq(gateExplicit(e[0], e[1]),
             Collections.emptyList(),
             "watch other gate " + e[0] + " <- " + e[1]);
            eq(Net.watchCleanSuggestions(Arrays.asList(
             e[0], "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList("فيروز نسم علينا الهوى"),
             "watch other sugg " + e[0] + " <- " + e[1]);
        }

        // כוונות בלי ערבית מזויפת
        ok(Net.watchQueryToArabic("fairuz watch",
         Logic.queryToArabic("fairuz watch"))
         .contains("ساعة"), "watch intent watch");
        ok(!Net.watchQueryToArabic("fairuz watch",
         Logic.queryToArabic("fairuz watch"))
         .contains("واتتش"), "watch intent no fake latin");
        ok(Net.watchQueryToArabic("fairuz watches",
         Logic.queryToArabic("fairuz watches"))
         .contains("ساعات"), "watch intent watches");
        ok(Net.watchQueryToArabic("fairuz wristwatch",
         Logic.queryToArabic("fairuz wristwatch"))
         .contains("ساعة يد"), "watch intent wristwatch");
        ok(Net.watchQueryToArabic("fairuz smartwatch",
         Logic.queryToArabic("fairuz smartwatch"))
         .contains("ساعة ذكية"), "watch intent smartwatch");
        ok(Net.watchQueryToArabic("fairuz smart watch",
         Logic.queryToArabic("fairuz smart watch"))
         .contains("ساعة ذكية"),
         "watch intent smart watch");
        ok(Net.watchQueryToArabic("fairuz wall clock",
         Logic.queryToArabic("fairuz wall clock"))
         .contains("ساعة حائط"), "watch intent wall clock");
        ok(Net.watchQueryToArabic("fairuz watch photo",
         Logic.queryToArabic("fairuz watch photo"))
         .contains("صورة ساعة"), "watch intent photo");
        ok(Net.watchQueryToArabic("fairuz watch design",
         Logic.queryToArabic("fairuz watch design"))
         .contains("تصميم الساعات"),
         "watch intent design");
        ok(Net.watchQueryToArabic("פיירוז שעונים",
         Logic.queryToArabic("פיירוז שעונים"))
         .contains("ساعات"), "watch intent he");
        ok(!Net.watchQueryToArabic("פיירוז שעונים",
         Logic.queryToArabic("פיירוז שעונים"))
         .contains("شعونيم"), "watch intent no fake he");
        ok(Net.watchQueryToArabic("פיירוז בשעונים",
         Logic.queryToArabic("פיירוז בשעונים"))
         .contains("ساعات"), "watch intent he prefixed");
        ok(Net.watchQueryToArabic("פיירוז שעון",
         Logic.queryToArabic("פיירוז שעון"))
         .contains("ساعة"), "watch intent he singular");
        ok(Net.watchQueryToArabic("פיירוז שעון יד",
         Logic.queryToArabic("פיירוז שעון יד"))
         .contains("ساعة يد"), "watch intent he wrist");
        ok(Net.watchQueryToArabic("פיירוז שעון חכם",
         Logic.queryToArabic("פיירוז שעון חכם"))
         .contains("ساعة ذكية"), "watch intent he smart");
        ok(Net.watchQueryToArabic("פיירוז שעון קיר",
         Logic.queryToArabic("פיירוז שעון קיר"))
         .contains("ساعة حائط"), "watch intent he wall");
        ok(Net.watchQueryToArabic("פיירוז תמונת שעון",
         Logic.queryToArabic("פיירוז תמונת שעון"))
         .contains("صورة ساعة"), "watch intent he photo");
        ok(Net.watchQueryToArabic("פיירוז עיצוב שעונים",
         Logic.queryToArabic("פיירוז עיצוב שעונים"))
         .contains("تصميم الساعات"),
         "watch intent he design");
        // hour/שעה נשארים זמן, לא שעון מסחרי
        ok(Net.watchQueryToArabic("fairuz hour",
         Logic.queryToArabic("fairuz hour"))
         .contains("ساعة"), "watch intent hour is time");
        ok(!Net.watchQueryToArabic("fairuz hour",
         Logic.queryToArabic("fairuz hour"))
         .contains("ساعة يد"), "watch intent hour not wrist");

        // עוברים: שיר אמיתי, פריד חכאית גרמי, אקפלה,
        // שמע־בלבד, radio edit, קרדיט־עיצוב, מילה־בשיר
        String[] keep = {"فيروز نسم علينا الهوى",
         "فيروز نسم علينا الهوى بدون موسيقى",
         "فيروز صوت فقط", "Fairuz radio edit",
         "فيروز نسم علينا الهوى تصميم الساعات",
         "Fairuz watch design", "פיירוז עיצוב שעונים",
         "فيروز كل ساعة", "فيروز ساعة الفراق",
         "فيروز نصف ساعة", "فيروز وقت", "فيروز زمان",
         "פיירוז זמן", "פיירוז שעה", "פיירוז שעון חול"};
        for (String k : keep) {
            ok(!Net.watchNoiseHit(k, "פיירוז"),
             "watch keep noise " + k);
            eq(gate(k, "فيروز", "פיירוז"),
             Arrays.asList(k), "watch keep gate " + k);
        }
        // watch כפועל צפייה אינו שעון מסחרי
        ok(!Net.watchNoiseHit("Fairuz watch online",
         "פיירוז"), "watch keep verb online");
        ok(!Net.watchNoiseHit("Watching Fairuz",
         "פיירוז"), "watch keep watching verb");
        ok(!Net.watchNoiseHit("Fairuz watchlist",
         "פיירוז"), "watch keep watchlist not watch");
        eq(gate("فريد الأطرش حكاية غرامي",
         "فريد الأطرش", "פריד אל־אטרש"),
         Arrays.asList("فريد الأطرش حكاية غرامي"),
         "watch farid gate kept");
        eq(Net.watchCleanSuggestions(Arrays.asList(
         "Fairuz watch design",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("Fairuz watch design",
          "فيروز نسم علينا الهوى"),
         "watch credit suggestion kept");

        // צירוף־זמן/שיר בשאילתה לא מציל שעון מסחרי,
        // ולהפך שעון מפורש לא הופך זמן לשיר־שעון
        eq(gateExplicit("فيروز ساعة يد", "فيروز كل ساعة"),
         Collections.emptyList(),
         "watch hour phrase query no rescue");
        eq(gateExplicit("פיירוז שעונים", "פיירוז שעון חול"),
         Collections.emptyList(),
         "watch hourglass query no rescue");
        eq(gate("فيروز ساعة يد",
         Logic.queryToArabic("fairuz hour"), "fairuz hour"),
         Collections.emptyList(),
         "watch hour query no rescue");
        eq(gate("פיירוז שעונים",
         Logic.queryToArabic("פיירוז שעה"), "פיירוז שעה"),
         Collections.emptyList(),
         "watch he hour query no rescue");
        eq(gateExplicit("Fairuz watch", "fairuz watch online"),
         Collections.emptyList(),
         "watch verb query no rescue");
        eq(gate("فيروز كل ساعة",
         Logic.queryToArabic("fairuz hour"), "fairuz hour"),
         Arrays.asList("فيروز كل ساعة"),
         "watch hour song kept for hour query");

        // שעונים אינם גרסה קצרה
        ok(!Logic.hasShortVersionMarker(
         song("Fairuz watch")),
         "watch not short marker latin");
        ok(!Logic.hasShortVersionMarker(
         song("فيروز ساعات")),
         "watch not short marker ar");
        ok(!Logic.wantsShortVersionQuery("fairuz watch"),
         "watch not short query");
        ok(!Logic.wantsShortVersionQuery("פיירוז שעונים"),
         "watch not short query he");
        ok(!Logic.wantsShortVersionQuery("فيروز ساعات"),
         "watch not short query ar");
        return count;
    }
}
