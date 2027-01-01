package com.shirarabic.app;
import java.util.*;
// Search tests 59.7: umbrellas/parasols (مظلة/مظلات/
// شمسية/شماسي/umbrella/umbrellas/parasol/parasols/
// מטרייה/מטריות/שמשייה/שמשיות) on the singer's
// name, closed uniformly in Net (gate/suggestions/
// albums/artist page) in every script, as a family
// separate from all previous families including
// sunglasses: نظارات شمسية/طاقة شمسية are not a
// parasol, and a sunglasses request does not rescue
// an umbrella or vice versa. Song/legit phrases
// stay: تحت المظلة/under my umbrella/מתחת
// למטרייה, مظلة سياسية/حماية/هبوط, umbrella
// term/organization; bare مظلة/umbrella/מטרייה
// are the commercial forms.
public final class Test597Search {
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
        for (Song s : Net.umbrellaArabicOnly(
                Arrays.asList(song(title)),
                arabicQuery, rawQuery)) {
            out.add(s.titleAr);
        }
        return out;
    }
    private static List<String> gateExplicit(String title,
                                             String raw) {
        return gate(title,
                Net.familyQueryToArabic(raw,
                        Logic.queryToArabic(raw)), raw);
    }

    public static int run() {
        count = 0;
        // מטריות/שמשיות על שם הזמר נדחים בכל כתב, כולל
        // תחיליות מחוברות, סמיכות مظلة مطر/מטריית גשם/
        // שמשיית חוף וצורת صورة مظلة
        String[] noise = {"فيروز مظلة", "فيروز مظلات",
         "مظلة فيروز", "فيروز مظلة مطر",
         "فيروز مظلة المطر", "فيروز مظلة شمس",
         "فيروز شمسية", "فيروز شماسي", "شمسية فيروز",
         "فيروز صورة مظلة", "فيروز صور مظلة",
         "فيروز صورة مظلات", "فيروز صورة شمسية",
         "فيروز صور شماسي",
         "فيروز بالمظلة", "فيروز والمظلات",
         "فيروز للمظلة", "فيروز بالشمسية",
         "فيروز والشماسي", "فيروز للشمسية",
         "Fairuz umbrella", "Fairuz umbrellas",
         "Fairuz parasol", "Fairuz parasols",
         "Fairuz umbrella photo",
         "Fairuz umbrellas photo",
         "Fairuz parasol photo",
         "Fairuz parasols photo",
         "פיירוז מטרייה", "פיירוז מטריה",
         "פיירוז מטריות", "פיירוז במטרייה",
         "פיירוז המטרייה", "פיירוז למטרייה",
         "פיירוז והמטריות", "פיירוז מטריית גשם",
         "פיירוז שמשייה", "פיירוז שמשיה",
         "פיירוז שמשיות", "פיירוז בשמשייה",
         "פיירוז השמשיות", "פיירוז לשמשייה",
         "פיירוז ושמשיות", "פיירוז ובהשמשיות",
         "פיירוז שמשיית חוף",
         "פיירוז תמונת מטרייה",
         "פיירוז תמונות מטריות",
         "פיירוז תמונת שמשייה",
         "פיירוז תמונות שמשיות"};
        for (String t : noise) {
            ok(Net.umbrellaNoiseHit(t, "פיירוז"),
             "umbrella noise " + t);
            ok(Net.umbrellaPlaylistNoise(t, "פיירוז"),
             "umbrella album " + t);
            eq(gate(t, "فيروز", "פיירוז"),
             Collections.emptyList(),
             "umbrella gate " + t);
        }
        eq(Net.umbrellaCleanSuggestions(Arrays.asList(
         "فيروز مظلة", "Fairuz parasol",
         "פיירוז מטריות", "فيروز نسم علينا الهوى"),
         "פיירוז"),
         Arrays.asList("فيروز نسم علينا الهوى"),
         "umbrella suggestions");
        ok(Net.umbrellaAwareScore(song("Fairuz umbrella"),
         "فيروز", "פיירוז") == -100,
         "umbrella score noise");
        ok(Net.umbrellaAwareScore(song("Fairuz umbrella"),
         "فيروز مظلة", "fairuz umbrella") != -100,
         "umbrella score explicit kept");
        ok(!Net.umbrellaPlaylistBelongs(
         "ألبوم فيروز مظلة", "", "فيروز", "פיירוז",
         false), "umbrella artist album ar");
        ok(!Net.umbrellaPlaylistBelongs(
         "אלבום פיירוז מטריות", "", "فيروز", "פיירוז",
         false), "umbrella artist album he");
        ok(!Net.umbrellaPlaylistBelongs(
         "Fairuz parasol album", "", "فيروز", "פיירוז",
         false), "umbrella artist album latin");
        ok(!Net.umbrellaPlaylistBelongs(
         "ألبوم فيروز صورة شمسية", "", "فيروز",
         "פיירוז", false),
         "umbrella artist album photo");
        ok(Net.umbrellaPlaylistBelongs(
         "ألبوم فيروز مظلة", "", "فيروز", "פיירוז",
         true), "umbrella artist album explicit kept");
        ok(Net.umbrellaPlaylistBelongs(
         "ألبوم فيروز نسم علينا الهوى", "", "فيروز",
         "פיירוז", false),
         "umbrella artist album real kept");
        ok(Net.umbrellaPlaylistBelongs(
         "ألبوم فيروز نسم تصميم المظلة", "", "فيروز",
         "פיירוז", false),
         "umbrella artist album credit kept");
        ok(Net.umbrellaPlaylistBelongs(
         "אלבום פיירוז נסם עיצוב מטרייה", "", "فيروز",
         "פיירוז", false),
         "umbrella artist album he credit kept");
        ok(Net.umbrellaPlaylistBelongs(
         "ألبوم فيروز تحت المظلة", "", "فيروز",
         "פיירוז", false),
         "umbrella artist album song phrase kept");
        ok(!Net.umbrellaPlaylistNoise(
         "ألبوم فيروز نسم تصميم الشمسية", "فيروز"),
         "umbrella album credit not noise");

        // בקשה מפורשת בכל כתב נשמרת בין־כתבית, וגם
        // בין שני החלקים באותה משפחה (שמשייה לבקשת
        // מטרייה ולהפך)
        String[][] explicit = {
         {"فيروز مظلة", "fairuz umbrella"},
         {"Fairuz parasol", "פיירוז שמשייה"},
         {"פיירוז מטריות", "فيروز مظلات"},
         {"فيروز شماسي", "פיירוז שמשיות"},
         {"فيروز صورة مظلة", "fairuz umbrella"},
         {"Fairuz parasol photo",
          "פיירוז תמונות שמשיות"},
         {"פיירוז במטרייה", "fairuz umbrella"},
         {"فيروز شمسية", "פיירוז בשמשייה"},
         {"مظلة فيروز", "fairuz umbrella"},
         {"פיירוז מטריית גשם", "fairuz umbrellas"},
         {"Fairuz parasol", "fairuz umbrella"},
         {"فيروز مظلة", "fairuz parasols"},
         {"פיירוז שמשיות", "فيروز مظلة"},
         {"Fairuz umbrellas", "פיירוז שמשייה"}};
        for (String[] e : explicit) {
            ok(!Net.umbrellaNoiseHit(e[0], e[1]),
             "umbrella explicit noise " + e[0]
             + " <- " + e[1]);
            eq(gateExplicit(e[0], e[1]),
             Arrays.asList(e[0]),
             "umbrella explicit gate " + e[0]
             + " <- " + e[1]);
        }
        eq(Net.umbrellaCleanSuggestions(Arrays.asList(
         "فيروز صورة مظلة", "فيروز نسم علينا الهوى"),
         "fairuz umbrella"),
         Arrays.asList("فيروز صورة مظلة",
          "فيروز نسم علينا الهوى"),
         "umbrella explicit suggestions kept");
        // הצעות כשהקורא שלח רק שאילתה מומרת
        // (ومبريللا/باراسول/مطرييه/شمشيوت); צירוף־שיר
        // מומר (وندير مي ومبريللا/متحت لمطرييه/تحت
        // المظلة) אינו מציל מטרייה
        String[][] converted = {
         {"فيروز مظلة", "فيروز ومبريللا"},
         {"فيروز مظلات", "فيروز ومبريللاس"},
         {"فيروز شمسية", "فيروز باراسول"},
         {"فيروز مظلة", "فيروز مطرييه"},
         {"فيروز مظلات", "فيروز مطريوت"},
         {"Fairuz parasol", "فيروز شمشييه"},
         {"Fairuz umbrella", "فيروز بمطرييه"}};
        for (String[] e : converted) {
            eq(Net.umbrellaCleanSuggestions(
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"),
             "umbrella converted sugg " + e[0]
             + " <- " + e[1]);
        }
        String[][] convertedSong = {
         {"فيروز مظلة", "فيروز وندير مي ومبريللا"},
         {"فيروز مظلة", "فيروز متحت لمطرييه"},
         {"فيروز شمسية", "فيروز نظارات شمسية"}};
        for (String[] e : convertedSong) {
            eq(Net.umbrellaCleanSuggestions(
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList("فيروز نسم علينا الهوى"),
             "umbrella converted song sugg " + e[0]
             + " <- " + e[1]);
        }
        ok(!Net.umbrellaPlaylistNoise(
         "ألبوم فيروز صورة مظلة", "fairuz umbrella"),
         "umbrella explicit album kept");
        // בקשה מפורשת לשתי משפחות שומרת את שתיהן,
        // כולל سلسلة/مجوهرات וחלקי־התכשיטים, וגם
        // לשני החלקים כאן
        String[] otherFamily = {"chain", "jewelry",
         "earrings", "necklace", "bracelet", "ring",
         "wallets", "ties", "belts", "socks",
         "gloves", "scarf", "coat", "pants", "dress",
         "shirt", "hat", "watch", "handbag", "shoes"};
        for (String f : otherFamily) {
            String q = "fairuz umbrella " + f;
            eq(gate("Fairuz umbrella " + f,
             Net.familyQueryToArabic(q,
              Logic.queryToArabic(q)), q),
             Arrays.asList("Fairuz umbrella " + f),
             "umbrella+" + f + " explicit both kept");
            String q2 = "fairuz parasol " + f;
            eq(gate("Fairuz parasol " + f,
             Net.familyQueryToArabic(q2,
              Logic.queryToArabic(q2)), q2),
             Arrays.asList("Fairuz parasol " + f),
             "parasol+" + f + " explicit both kept");
        }
        eq(gateExplicit("פיירוז מטרייה חולייה",
         "פיירוז מטרייה חולייה"),
         Arrays.asList("פיירוז מטרייה חולייה"),
         "umbrella+chain he explicit both kept");
        eq(gateExplicit("פיירוז שמשייה ארנקים",
         "פיירוז שמשייה ארנקים"),
         Arrays.asList("פיירוז שמשייה ארנקים"),
         "umbrella+wallets he explicit both kept");
        eq(gateExplicit("Fairuz umbrella parasol",
         "fairuz umbrella parasol"),
         Arrays.asList("Fairuz umbrella parasol"),
         "umbrella two parts explicit kept");
        eq(gateExplicit("פיירוז מטרייה שמשייה",
         "פיירוז מטרייה שמשייה"),
         Arrays.asList("פיירוז מטרייה שמשייה"),
         "umbrella two parts he explicit kept");

        // לא מצילה רעש אחר ולהפך, כולל משקפי־שמש
        // וסلسلة/مجوهرات בשני הכיוונים, אחים ומילות־שיר
        String[][] other = {
         {"فيروز نظارات شمسية", "fairuz umbrella"},
         {"Fairuz umbrella", "fairuz sunglasses"},
         {"فيروز مظلة", "فيروز نظارات شمسية"},
         {"Fairuz parasol", "פיירוז משקפי שמש"},
         {"פיירוז משקפי שמש", "פיירוז שמשייה"},
         {"فيروز سلسلة", "fairuz umbrella"},
         {"Fairuz umbrella", "fairuz chain"},
         {"فيروز مجوهرات", "fairuz parasol"},
         {"Fairuz parasol", "fairuz jewelry"},
         {"פיירוז חולייה", "פיירוז מטרייה"},
         {"פיירוז מטרייה", "פיירוז תכשיטים"},
         {"فيروز أقراط", "fairuz umbrella"},
         {"Fairuz umbrella", "fairuz earrings"},
         {"فيروز ملصقات", "fairuz umbrella"},
         {"Fairuz umbrella", "fairuz sticker"},
         {"Fairuz wallpaper", "fairuz parasol"},
         {"Fairuz parasol", "fairuz wallpaper"},
         {"فيروز صور", "fairuz umbrella"},
         {"Fairuz umbrella", "fairuz photos"},
         {"فيروز صورة مظلة", "فيروز صور"},
         {"Fairuz design", "fairuz umbrella design"},
         {"فيروز تصميم", "فيروز تصميم المظلة"},
         {"פיירוז עיצוב", "פיירוז עיצוב מטרייה"},
         {"فيروز مظلة مقابلة", "fairuz umbrella"},
         {"Fairuz parasol", "fairuz interview"},
         {"فيروز مظلة ملصقات", "fairuz umbrella"},
         {"فيروز عطر", "fairuz umbrella"},
         {"Fairuz umbrella", "fairuz perfume"},
         {"فيروز أزياء", "fairuz parasol"},
         {"Fairuz parasol", "fairuz fashion"},
         {"فيروز أحذية", "fairuz umbrella"},
         {"Fairuz umbrella", "fairuz shoes"},
         {"فيروز حقائب", "fairuz parasol"},
         {"Fairuz parasol", "fairuz handbag"},
         {"فيروز ساعات", "fairuz umbrella"},
         {"Fairuz umbrella", "fairuz watch"},
         {"فيروز قبعات", "fairuz parasol"},
         {"Fairuz parasol", "fairuz hat"},
         {"فيروز قميص", "fairuz umbrella"},
         {"Fairuz umbrella", "fairuz shirt"},
         {"فيروز فستان", "fairuz parasol"},
         {"Fairuz parasol", "fairuz dress"},
         {"فيروز بناطيل", "fairuz umbrella"},
         {"Fairuz umbrella", "fairuz pants"},
         {"فيروز معاطف", "fairuz parasol"},
         {"Fairuz parasol", "fairuz coat"},
         {"فيروز أوشحة", "fairuz umbrella"},
         {"Fairuz umbrella", "fairuz scarf"},
         {"فيروز قفازات", "fairuz parasol"},
         {"Fairuz parasol", "fairuz gloves"},
         {"فيروز جوارب", "fairuz umbrella"},
         {"Fairuz umbrella", "fairuz socks"},
         {"فيروز أحزمة", "fairuz parasol"},
         {"Fairuz parasol", "fairuz belts"},
         {"فيروز ربطات عنق", "fairuz umbrella"},
         {"Fairuz umbrella", "fairuz ties"},
         {"فيروز محافظ", "fairuz parasol"},
         {"Fairuz parasol", "fairuz wallets"},
         {"פיירוז נעליים", "פיירוז מטרייה"},
         {"פיירוז מטרייה", "פיירוז תיקים"},
         {"פיירוז מטרייה", "פיירוז שעונים"},
         {"פיירוז שמשייה", "פיירוז כובעים"},
         {"פיירוז חולצות", "פיירוז שמשייה"},
         {"פיירוז שמשייה", "פיירוז שמלות"},
         {"פיירוז מכנסיים", "פיירוז מטרייה"},
         {"פיירוז מטרייה", "פיירוז מעילים"},
         {"פיירוז צעיפים", "פיירוז שמשייה"},
         {"פיירוז שמשייה", "פיירוז כפפות"},
         {"פיירוז גרביים", "פיירוז מטרייה"},
         {"פיירוז מטרייה", "פיירוז חגורות"},
         {"פיירוז עניבות", "פיירוז שמשייה"},
         {"פיירוז שמשייה", "פיירוז ארנקים"},
         {"فيروز مظلة", "فيروز تحت المظلة"},
         {"Fairuz umbrella",
          "fairuz under my umbrella"},
         {"פיירוז מטרייה", "פיירוז מתחת למטרייה"}};
        for (String[] e : other) {
            eq(gateExplicit(e[0], e[1]),
             Collections.emptyList(),
             "umbrella other gate " + e[0]
             + " <- " + e[1]);
            eq(Net.umbrellaCleanSuggestions(
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList("فيروز نسم علينا الهوى"),
             "umbrella other sugg " + e[0]
             + " <- " + e[1]);
        }

        // כוונות בלי ערבית מזויפת, לכל חלק בנפרד
        String[][] intent = {
         {"fairuz umbrella", "مظلة", "ومبريللا"},
         {"fairuz umbrellas", "مظلات", "ومبريللاس"},
         {"fairuz parasol", "شمسية", "باراسول"},
         {"fairuz parasols", "شماسي", "باراسولس"},
         {"פיירוז מטרייה", "مظلة", "مطرييه"},
         {"פיירוז מטריות", "مظلات", "مطريوت"},
         {"פיירוז שמשייה", "شمسية", "شمشييه"},
         {"פיירוז שמשיות", "شماسي", "شمشيوت"},
         {"fairuz umbrella photo", "صورة مظلة",
          "ومبريللا"},
         {"פיירוז תמונת מטרייה", "صورة مظلة",
          "مطرييه"},
         {"fairuz parasol photo", "صورة شمسية",
          "باراسول"},
         {"פיירוז תמונת שמשייה", "صورة شمسية",
          "شمشييه"},
         {"fairuz umbrella design", "تصميم المظلة",
          "ومبريللا"},
         {"פיירוז עיצוב מטרייה", "تصميم المظلة",
          "مطرييه"},
         {"fairuz parasol design", "تصميم الشمسية",
          "باراسول"},
         {"פיירוז עיצוב שמשייה", "تصميم الشمسية",
          "شمشييه"},
         {"פיירוז במטרייה", "مظلة", "بمطرييه"},
         {"פיירוז המטריות", "مظلات", "همطريوت"}};
        for (String[] e : intent) {
            String got = Net.umbrellaQueryToArabic(
             e[0], Logic.queryToArabic(e[0]));
            ok(got.contains(e[1]),
             "umbrella intent " + e[0] + " -> " + got);
            ok(!got.contains(e[2]),
             "umbrella intent no fake " + e[0]
             + " -> " + got);
            String fam = Net.familyQueryToArabic(
             e[0], Logic.queryToArabic(e[0]));
            ok(fam.contains(e[1]) && !fam.contains(e[2]),
             "umbrella family intent " + e[0]
             + " -> " + fam);
        }
        ok(Net.umbrellaQueryToArabic("فيروز مظلة",
         Logic.queryToArabic("فيروز مظلة"))
         .contains("مظلة"),
         "umbrella intent arabic kept");
        ok(Net.umbrellaQueryToArabic("فيروز شمسية",
         Logic.queryToArabic("فيروز شمسية"))
         .contains("شمسية"),
         "umbrella intent arabic parasol kept");
        // שני חלקים ושתי משפחות בכוונה אחת, כולל
        // سلسلة, בלי למחוק صورة של משפחה אחרת
        String twoParts = Net.familyQueryToArabic(
         "fairuz umbrella parasol",
         Logic.queryToArabic("fairuz umbrella parasol"));
        ok(twoParts.contains("مظلة")
         && twoParts.contains("شمسية"),
         "umbrella intent two parts " + twoParts);
        String twoFam = Net.familyQueryToArabic(
         "fairuz chain umbrella",
         Logic.queryToArabic("fairuz chain umbrella"));
        ok(twoFam.contains("سلسلة")
         && twoFam.contains("مظلة"),
         "umbrella intent two families " + twoFam);
        String twoFamHe = Net.familyQueryToArabic(
         "פיירוז חולייה מטרייה",
         Logic.queryToArabic("פיירוז חולייה מטרייה"));
        ok(twoFamHe.contains("سلسلة")
         && twoFamHe.contains("مظلة"),
         "umbrella intent two families he " + twoFamHe);
        String photoOther = Net.familyQueryToArabic(
         "fairuz chain photo umbrella",
         Logic.queryToArabic(
          "fairuz chain photo umbrella"));
        ok(photoOther.contains("صورة سلسلة")
         && photoOther.contains("مظلة"),
         "umbrella intent chain photo kept "
         + photoOther);
        String photoOther2 = Net.familyQueryToArabic(
         "fairuz umbrella photo chain",
         Logic.queryToArabic(
          "fairuz umbrella photo chain"));
        ok(photoOther2.contains("صورة مظلة")
         && photoOther2.contains("سلسلة"),
         "umbrella intent umbrella photo kept "
         + photoOther2);
        // צירוף־שיר אינו כוונת מטרייה, ומשקפי־שמש
        // אינם שמשייה בכוונה
        eq(Net.umbrellaQueryToArabic(
         "فيروز تحت المظلة",
         Logic.queryToArabic("فيروز تحت المظلة")),
         Logic.queryToArabic("فيروز تحت المظلة"),
         "umbrella intent song phrase untouched");
        ok(!Net.familyQueryToArabic(
         "fairuz under my umbrella",
         Logic.queryToArabic("fairuz under my umbrella"))
         .contains("مظلة"),
         "umbrella intent under no umbrella");
        String sunGl = Net.familyQueryToArabic(
         "fairuz sunglasses",
         Logic.queryToArabic("fairuz sunglasses"));
        ok(sunGl.contains("نظارات شمسية"),
         "umbrella intent sunglasses kept " + sunGl);

        // עוברים: שיר אמיתי, פריד חכאית גרמי, אקפלה,
        // שמע־בלבד, radio edit, קרדיט־עיצוב, מילה־בשיר
        String[] keep = {"فيروز نسم علينا الهوى",
         "فيروز نسم علينا الهوى بدون موسيقى",
         "فيروز صوت فقط", "Fairuz radio edit",
         "Fairuz a cappella", "פיירוז אקפלה",
         "فيروز نسم علينا الهوى تصميم المظلة",
         "فيروز نسم علينا الهوى تصميم الشمسية",
         "Fairuz umbrella design",
         "Fairuz parasol design",
         "פיירוז עיצוב מטרייה", "פיירוז עיצוב שמשייה",
         "فيروز تحت المظلة", "فيروز تحت مظلة",
         "فيروز مظلة سياسية", "فيروز مظلة الحماية",
         "فيروز مظلة هبوط", "فيروز طاقة شمسية",
         "Fairuz under my umbrella",
         "Fairuz under the umbrella",
         "Fairuz umbrella term",
         "Fairuz umbrella organization",
         "פיירוז מתחת למטרייה",
         "פיירוז מתחת לשמשייה",
         "פיירוז תחת המטרייה",
         "فيروز سلسلة غذائية", "Fairuz food chain",
         "פיירוז חוליה בשרשרת",
         "فيروز خاتم الأنبياء", "Fairuz ring the bell",
         "فيروز محافظة", "Fairuz walletless",
         "فيروز حزام الأمان", "Fairuz seat belt",
         "Fairuz tie me", "فيروز فستان النوم",
         "פיירוז שמלת לילה", "فيروز قميص يوسف",
         "Fairuz pantsuit", "Fairuz coat of arms",
         "פיירוז כף יד", "فيروز حقيبة السفر",
         "Fairuz travel bag"};
        for (String k : keep) {
            ok(!Net.umbrellaNoiseHit(k, "פיירוז"),
             "umbrella keep noise " + k);
            eq(gate(k, "فيروز", "פיירוז"),
             Arrays.asList(k),
             "umbrella keep gate " + k);
        }
        // نظارات שمسية אינה שמשייה (נדחית כמשקפי־שמש
        // ב־Logic, לא כאן כמטרייה)
        ok(!Net.umbrellaNoiseHit("فيروز نظارات شمسية",
         "פיירוז"), "umbrella sunglasses not parasol");
        eq(gate("فريد الأطرش حكاية غرامي",
         "فريد الأطرش", "פריד אל־אטרש"),
         Arrays.asList("فريد الأطرش حكاية غرامي"),
         "umbrella farid gate kept");
        eq(Net.umbrellaCleanSuggestions(Arrays.asList(
         "Fairuz umbrella design",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("Fairuz umbrella design",
          "فيروز نسم علينا الهوى"),
         "umbrella credit suggestion kept");
        eq(Net.umbrellaCleanSuggestions(Arrays.asList(
         "فيروز تحت المظلة", "فيروز نسم علينا الهوى"),
         "פיירוז"),
         Arrays.asList("فيروز تحت المظلة",
          "فيروز نسم علينا الهوى"),
         "umbrella song phrase suggestion kept");

        // מילה־בשיר בשאילתה לא מצילה מטרייה מסחרית,
        // וצורה חשופה כן בקשה מפורשת
        eq(gateExplicit("فيروز مظلة",
         "فيروز تحت المظلة"),
         Collections.emptyList(),
         "umbrella song query no rescue ar");
        eq(gateExplicit("Fairuz umbrella",
         "fairuz under my umbrella"),
         Collections.emptyList(),
         "umbrella song query no rescue latin");
        eq(gateExplicit("פיירוז מטרייה",
         "פיירוז מתחת למטרייה"),
         Collections.emptyList(),
         "umbrella song query no rescue he");
        ok(!Net.umbrellaExplicitQuery(
         "فيروز تحت المظلة"),
         "umbrella song phrase not explicit");
        ok(!Net.umbrellaExplicitQuery(
         "fairuz under my umbrella"),
         "umbrella under not explicit");
        ok(!Net.umbrellaExplicitQuery(
         "פיירוז מתחת למטרייה"),
         "umbrella he under not explicit");
        ok(!Net.umbrellaExplicitQuery(
         "فيروز نظارات شمسية"),
         "umbrella sunglasses not explicit");
        ok(Net.umbrellaExplicitQuery("فيروز مظلة"),
         "umbrella bare ar explicit");
        ok(Net.umbrellaExplicitQuery("فيروز شمسية"),
         "umbrella bare parasol explicit");
        ok(Net.umbrellaExplicitQuery("פיירוז מטרייה"),
         "umbrella bare he explicit");
        ok(Net.umbrellaExplicitQuery("פיירוז שמשייה"),
         "umbrella bare he parasol explicit");
        ok(Net.umbrellaExplicitQuery("fairuz umbrella"),
         "umbrella bare latin explicit");
        ok(Net.umbrellaExplicitQuery("fairuz parasol"),
         "umbrella bare latin parasol explicit");

        // מטריות/שמשיות אינן גרסה קצרה
        String[] notShort = {"Fairuz umbrella",
         "Fairuz parasol", "فيروز مظلة",
         "فيروز شمسية", "פיירוז מטרייה",
         "פיירוז שמשייה", "פיירוז מטריות קצרות"};
        for (String t : notShort) {
            ok(!Logic.hasShortVersionMarker(song(t)),
             "umbrella not short marker " + t);
            ok(!Logic.wantsShortVersionQuery(
             t.toLowerCase().replace("פיירוז ", "")
              .replace("فيروز ", "")),
             "umbrella not short query " + t);
        }
        return count;
    }
}
