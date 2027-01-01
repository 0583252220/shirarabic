package com.shirarabic.app;
import java.util.*;
// Search tests 59.8: makeup (مكياج/المكياج/أحمر
// شفاه/روج/صورة مكياج, makeup/make-up/lipstick/
// makeup photo, איפור/באיפור/האיפור/אודם/תמונת
// איפור) on the singer's name, closed uniformly
// in Net (gate/suggestions/albums/artist page) in
// every script, as a family separate from all 17
// previous families and from perfume/fashion/
// sunglasses siblings: a makeup request does not
// rescue perfume/fashion/jewelry/umbrella etc. or
// vice versa, a request for two families keeps
// both, and makeup<->lipstick are two parts of one
// family. Song/legit phrases stay: بدون مكياج/
// without makeup/בלי איפור, אבן אודם, أحمر/شفاه
// alone; bare مكياج/makeup/איפור are the
// commercial forms. Canonical form in the gate is
// روج, because مكياج itself is Logic noise.
public final class Test598Search {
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
        for (Song s : Net.makeupArabicOnly(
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
        // איפור על שם הזמר נדחה בכל כתב, כולל תחיליות
        // מחוברות, סמיכות مكياج فيروز/אחמר שפאה
        // וצורת صورة مكياج/תמונת איפור
        String[] noise = {"فيروز مكياج", "فيروز المكياج",
         "مكياج فيروز", "فيروز أحمر شفاه",
         "فيروز أحمر الشفاه", "أحمر شفاه فيروز",
         "فيروز روج", "فيروز الروج", "روج فيروز",
         "فيروز صورة مكياج", "فيروز صور مكياج",
         "فيروز صورة المكياج",
         "فيروز صورة أحمر شفاه", "فيروز صورة روج",
         "فيروز بالمكياج", "فيروز والمكياج",
         "فيروز للمكياج", "فيروز بالروج",
         "فيروز والروج", "فيروز للروج",
         "فيروز بأحمر شفاه", "فيروز وأحمر الشفاه",
         "فيروز مكياج سهرة",
         "Fairuz makeup", "Fairuz make-up",
         "Fairuz lipstick", "Fairuz lipsticks",
         "Fairuz makeup photo", "Fairuz make-up photo",
         "Fairuz lipstick photo",
         "פיירוז איפור", "פיירוז באיפור",
         "פיירוז האיפור", "פיירוז לאיפור",
         "פיירוז והאיפור", "פיירוז ובהאיפור",
         "פיירוז אודם", "פיירוז באודם",
         "פיירוז האודם", "פיירוז לאודם",
         "פיירוז והאודם", "פיירוז תמונת איפור",
         "פיירוז תמונות איפור", "פיירוז תמונת האיפור",
         "פיירוז תמונת אודם"};
        for (String t : noise) {
            ok(Net.makeupNoiseHit(t, "פיירוז"),
             "makeup noise " + t);
            ok(Net.makeupPlaylistNoise(t, "פיירוז"),
             "makeup album " + t);
            eq(gate(t, "فيروز", "פיירוז"),
             Collections.emptyList(),
             "makeup gate " + t);
        }
        eq(Net.makeupCleanSuggestions(Arrays.asList(
         "فيروز مكياج", "Fairuz lipstick",
         "פיירוז איפור", "فيروز نسم علينا الهوى"),
         "פיירוז"),
         Arrays.asList("فيروز نسم علينا الهوى"),
         "makeup suggestions");
        ok(Net.makeupAwareScore(song("Fairuz makeup"),
         "فيروز", "פיירוז") == -100,
         "makeup score noise");
        ok(Net.makeupAwareScore(song("Fairuz makeup"),
         "فيروز مكياج", "fairuz makeup") != -100,
         "makeup score explicit kept");
        ok(!Net.makeupPlaylistBelongs(
         "ألبوم فيروز مكياج", "", "فيروز", "פיירוז",
         false), "makeup artist album ar");
        ok(!Net.makeupPlaylistBelongs(
         "אלבום פיירוז איפור", "", "فيروز", "פיירוז",
         false), "makeup artist album he");
        ok(!Net.makeupPlaylistBelongs(
         "Fairuz lipstick album", "", "فيروز", "פיירוז",
         false), "makeup artist album latin");
        ok(!Net.makeupPlaylistBelongs(
         "ألبوم فيروز صورة مكياج", "", "فيروز",
         "פיירוז", false),
         "makeup artist album photo");
        ok(Net.makeupPlaylistBelongs(
         "ألبوم فيروز مكياج", "", "فيروز", "פיירוז",
         true), "makeup artist album explicit kept");
        ok(Net.makeupPlaylistBelongs(
         "אלבום פיירוז איפור", "", "فيروز", "פיירוז",
         true), "makeup artist album he explicit kept");
        ok(Net.makeupPlaylistBelongs(
         "ألبوم فيروز نسم علينا الهوى", "", "فيروز",
         "פיירוז", false),
         "makeup artist album real kept");
        ok(Net.makeupPlaylistBelongs(
         "ألبوم فيروز نسم تصميم المكياج", "", "فيروز",
         "פיירוז", false),
         "makeup artist album credit kept");
        ok(Net.makeupPlaylistBelongs(
         "אלבום פיירוז נסם עיצוב איפור", "", "فيروز",
         "פיירוז", false),
         "makeup artist album he credit kept");
        ok(Net.makeupPlaylistBelongs(
         "ألبوم فيروز بدون مكياج", "", "فيروز",
         "פיירוז", false),
         "makeup artist album song phrase kept");
        ok(!Net.makeupPlaylistNoise(
         "ألبوم فيروز نسم تصميم المكياج", "فيروز"),
         "makeup album credit not noise");

        // בקשה מפורשת בכל כתב נשמרת בין־כתבית, וגם
        // בין שני החלקים באותה משפחה (אודם לבקשת
        // איפור ולהפך)
        String[][] explicit = {
         {"فيروز مكياج", "fairuz makeup"},
         {"Fairuz lipstick", "פיירוז אודם"},
         {"פיירוז איפור", "فيروز مكياج"},
         {"فيروز روج", "פיירוז איפור"},
         {"فيروز صورة مكياج", "fairuz makeup"},
         {"Fairuz makeup photo",
          "פיירוז תמונות איפור"},
         {"פיירוז באיפור", "fairuz make-up"},
         {"فيروز أحمر شفاه", "פיירוז באודם"},
         {"مكياج فيروز", "fairuz makeup"},
         {"פיירוז האודם", "fairuz lipsticks"},
         {"Fairuz lipstick", "fairuz makeup"},
         {"فيروز مكياج", "fairuz lipstick"},
         {"פיירוז אודם", "فيروز مكياج"},
         {"Fairuz makeup", "פיירוז אודם"}};
        for (String[] e : explicit) {
            ok(!Net.makeupNoiseHit(e[0], e[1]),
             "makeup explicit noise " + e[0]
             + " <- " + e[1]);
            eq(gateExplicit(e[0], e[1]),
             Arrays.asList(e[0]),
             "makeup explicit gate " + e[0]
             + " <- " + e[1]);
        }
        eq(Net.makeupCleanSuggestions(Arrays.asList(
         "فيروز صورة مكياج", "فيروز نسم علينا الهوى"),
         "fairuz makeup"),
         Arrays.asList("فيروز صورة مكياج",
          "فيروز نسم علينا الهوى"),
         "makeup explicit suggestions kept");
        // הצעות כשהקורא שלח רק שאילתה מומרת
        // (ليبستيكك/ماكي وب/אודם→أودم/האודם→هاودم);
        // צירוף־שיר מומר (بدون مكياج/بدون ليبستيكك)
        // אינו מציל איפור
        String[][] converted = {
         {"فيروز أحمر شفاه", "فيروز ليبستيكك"},
         {"Fairuz lipstick", "فيروز ليبستيككس"},
         {"فيروز مكياج", "فيروز ماكي وب"},
         {"פיירוז אודם", "فيروز أودم"},
         {"Fairuz makeup", "فيروز هاودم"},
         {"فيروز صورة مكياج", "فيروز ليبستيكك"}};
        for (String[] e : converted) {
            eq(Net.makeupCleanSuggestions(
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"),
             "makeup converted sugg " + e[0]
             + " <- " + e[1]);
        }
        String[][] convertedSong = {
         {"فيروز مكياج", "فيروز بدون مكياج"},
         {"فيروز مكياج", "فيروز بدون ليبستيكك"},
         {"Fairuz makeup", "فيروز بدون أودم"}};
        for (String[] e : convertedSong) {
            eq(Net.makeupCleanSuggestions(
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList("فيروز نسم علينا الهوى"),
             "makeup converted song sugg " + e[0]
             + " <- " + e[1]);
        }
        ok(!Net.makeupPlaylistNoise(
         "ألبوم فيروز صورة مكياج", "fairuz makeup"),
         "makeup explicit album kept");
        // בקשה מפורשת לשתי משפחות שומרת את שתיהן,
        // כולל מטרייה/سلسلة/مجوهرات וחלקי־התכשיטים,
        // וגם לשני החלקים כאן ולבושם/אופנה
        String[] otherFamily = {"umbrella", "parasol",
         "chain", "jewelry", "earrings", "necklace",
         "bracelet", "ring", "wallets", "ties",
         "belts", "socks", "gloves", "scarf", "coat",
         "pants", "dress", "shirt", "hat", "watch",
         "handbag", "shoes"};
        for (String f : otherFamily) {
            String q = "fairuz makeup " + f;
            eq(gate("Fairuz makeup " + f,
             Net.familyQueryToArabic(q,
              Logic.queryToArabic(q)), q),
             Arrays.asList("Fairuz makeup " + f),
             "makeup+" + f + " explicit both kept");
            String q2 = "fairuz lipstick " + f;
            eq(gate("Fairuz lipstick " + f,
             Net.familyQueryToArabic(q2,
              Logic.queryToArabic(q2)), q2),
             Arrays.asList("Fairuz lipstick " + f),
             "lipstick+" + f + " explicit both kept");
        }
        eq(gateExplicit("פיירוז איפור מטרייה",
         "פיירוז איפור מטרייה"),
         Arrays.asList("פיירוז איפור מטרייה"),
         "makeup+umbrella he explicit both kept");
        eq(gateExplicit("פיירוז אודם ארנקים",
         "פיירוז אודם ארנקים"),
         Arrays.asList("פיירוז אודם ארנקים"),
         "makeup+wallets he explicit both kept");
        eq(gateExplicit("Fairuz makeup lipstick",
         "fairuz makeup lipstick"),
         Arrays.asList("Fairuz makeup lipstick"),
         "makeup two parts explicit kept");
        eq(gateExplicit("פיירוז איפור אודם",
         "פיירוז איפור אודם"),
         Arrays.asList("פיירוז איפור אודם"),
         "makeup two parts he explicit kept");
        eq(gateExplicit("Fairuz makeup perfume",
         "fairuz makeup perfume"),
         Arrays.asList("Fairuz makeup perfume"),
         "makeup+perfume explicit both kept");
        eq(gateExplicit("Fairuz makeup fashion",
         "fairuz makeup fashion"),
         Arrays.asList("Fairuz makeup fashion"),
         "makeup+fashion explicit both kept");

        // לא מצילה רעש אחר ולהפך, כולל בושם/אופנה/
        // תכשיטים/משקפי־שמש וכל המשפחות, אחים
        // ומילות־שיר
        String[][] other = {
         {"فيروز عطر", "fairuz makeup"},
         {"Fairuz makeup", "fairuz perfume"},
         {"فيروز أزياء", "fairuz lipstick"},
         {"Fairuz lipstick", "fairuz fashion"},
         {"פיירוז בושם", "פיירוז איפור"},
         {"פיירוז איפור", "פיירוז אופנה"},
         {"فيروز نظارات شمسية", "fairuz makeup"},
         {"Fairuz makeup", "fairuz sunglasses"},
         {"פיירוז משקפי שמש", "פיירוז איפור"},
         {"فيروز ملصقات", "fairuz makeup"},
         {"Fairuz makeup", "fairuz sticker"},
         {"Fairuz wallpaper", "fairuz lipstick"},
         {"Fairuz lipstick", "fairuz wallpaper"},
         {"فيروز صور", "fairuz makeup"},
         {"Fairuz makeup", "fairuz photos"},
         {"فيروز صورة مكياج", "فيروز صور"},
         {"Fairuz design", "fairuz makeup design"},
         {"فيروز تصميم", "فيروز تصميم المكياج"},
         {"פיירוז עיצוב", "פיירוז עיצוב איפור"},
         {"فيروز مكياج مقابلة", "fairuz makeup"},
         {"Fairuz makeup", "fairuz interview"},
         {"فيروز مكياج ملصقات", "fairuz makeup"},
         {"فيروز مظلة", "fairuz makeup"},
         {"Fairuz makeup", "fairuz umbrella"},
         {"فيروز شمسية", "fairuz lipstick"},
         {"Fairuz lipstick", "fairuz parasol"},
         {"فيروز سلسلة", "fairuz makeup"},
         {"Fairuz makeup", "fairuz chain"},
         {"فيروز مجوهرات", "fairuz lipstick"},
         {"Fairuz lipstick", "fairuz jewelry"},
         {"فيروز أقراط", "fairuz makeup"},
         {"Fairuz makeup", "fairuz earrings"},
         {"فيروز أحذية", "fairuz makeup"},
         {"Fairuz makeup", "fairuz shoes"},
         {"فيروز حقائب", "fairuz lipstick"},
         {"Fairuz lipstick", "fairuz handbag"},
         {"فيروز ساعات", "fairuz makeup"},
         {"Fairuz makeup", "fairuz watch"},
         {"فيروز قبعات", "fairuz lipstick"},
         {"Fairuz lipstick", "fairuz hat"},
         {"فيروز قميص", "fairuz makeup"},
         {"Fairuz makeup", "fairuz shirt"},
         {"فيروز فستان", "fairuz lipstick"},
         {"Fairuz lipstick", "fairuz dress"},
         {"فيروز بناطيل", "fairuz makeup"},
         {"Fairuz makeup", "fairuz pants"},
         {"فيروز معاطف", "fairuz lipstick"},
         {"Fairuz lipstick", "fairuz coat"},
         {"فيروز أوشحة", "fairuz makeup"},
         {"Fairuz makeup", "fairuz scarf"},
         {"فيروز قفازات", "fairuz lipstick"},
         {"Fairuz lipstick", "fairuz gloves"},
         {"فيروز جوارب", "fairuz makeup"},
         {"Fairuz makeup", "fairuz socks"},
         {"فيروز أحزمة", "fairuz lipstick"},
         {"Fairuz lipstick", "fairuz belts"},
         {"فيروز ربطات عنق", "fairuz makeup"},
         {"Fairuz makeup", "fairuz ties"},
         {"فيروز محافظ", "fairuz lipstick"},
         {"Fairuz lipstick", "fairuz wallets"},
         {"פיירוז נעליים", "פיירוז איפור"},
         {"פיירוז איפור", "פיירוז תיקים"},
         {"פיירוז איפור", "פיירוז שעונים"},
         {"פיירוז אודם", "פיירוז כובעים"},
         {"פיירוז חולצות", "פיירוז אודם"},
         {"פיירוז אודם", "פיירוז שמלות"},
         {"פיירוז מכנסיים", "פיירוז איפור"},
         {"פיירוז איפור", "פיירוז מעילים"},
         {"פיירוז צעיפים", "פיירוז אודם"},
         {"פיירוז אודם", "פיירוז כפפות"},
         {"פיירוז גרביים", "פיירוז איפור"},
         {"פיירוז איפור", "פיירוז חגורות"},
         {"פיירוז עניבות", "פיירוז אודם"},
         {"פיירוז אודם", "פיירוז ארנקים"},
         {"פיירוז מטרייה", "פיירוז איפור"},
         {"פיירוז איפור", "פיירוז תכשיטים"},
         {"פיירוז חולייה", "פיירוז אודם"},
         {"فيروز مكياج", "فيروز بدون مكياج"},
         {"Fairuz makeup", "fairuz without makeup"},
         {"פיירוז איפור", "פיירוז בלי איפור"}};
        for (String[] e : other) {
            eq(gateExplicit(e[0], e[1]),
             Collections.emptyList(),
             "makeup other gate " + e[0]
             + " <- " + e[1]);
            eq(Net.makeupCleanSuggestions(
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList("فيروز نسم علينا الهوى"),
             "makeup other sugg " + e[0]
             + " <- " + e[1]);
        }

        // כוונות בלי ערבית מזויפת, לכל חלק בנפרד
        String[][] intent = {
         {"fairuz makeup", "مكياج", "ماكي"},
         {"fairuz make-up", "مكياج", "ماكي"},
         {"fairuz lipstick", "أحمر شفاه", "ليبستيكك"},
         {"fairuz lipsticks", "أحمر شفاه",
          "ليبستيككس"},
         {"פיירוז איפור", "مكياج", "أيفور"},
         {"פיירוז באיפור", "مكياج", "أيفور"},
         {"פיירוז האיפור", "مكياج", "أيفور"},
         {"פיירוז אודם", "أحمر شفاه", "أودم"},
         {"פיירוז האודם", "أحمر شفاه", "هاودم"},
         {"fairuz makeup photo", "صورة مكياج",
          "ماكي"},
         {"פיירוז תמונת איפור", "صورة مكياج",
          "أيفور"},
         {"fairuz lipstick photo", "صورة أحمر شفاه",
          "ليبستيكك"},
         {"fairuz makeup design", "تصميم المكياج",
          "ماكي"},
         {"פיירוז עיצוב איפור", "تصميم المكياج",
          "أيفור"},
         {"fairuz lipstick design",
          "تصميم أحمر الشفاه", "ليبستيكك"},
         {"פיירוז עיצוב אודם", "تصميم أحمر الشفاه",
          "أودم"}};
        for (String[] e : intent) {
            String got = Net.makeupQueryToArabic(
             e[0], Logic.queryToArabic(e[0]));
            ok(got.contains(e[1]),
             "makeup intent " + e[0] + " -> " + got);
            ok(!got.contains(e[2]),
             "makeup intent no fake " + e[0]
             + " -> " + got);
            String fam = Net.familyQueryToArabic(
             e[0], Logic.queryToArabic(e[0]));
            ok(fam.contains(e[1]) && !fam.contains(e[2]),
             "makeup family intent " + e[0]
             + " -> " + fam);
        }
        ok(Net.makeupQueryToArabic("فيروز مكياج",
         Logic.queryToArabic("فيروز مكياج"))
         .contains("مكياج"),
         "makeup intent arabic kept");
        ok(Net.makeupQueryToArabic("فيروز أحمر شفاه",
         Logic.queryToArabic("فيروز أحمر شفاه"))
         .contains("أحمر شفاه"),
         "makeup intent arabic lipstick kept");
        // שני חלקים ושתי משפחות בכוונה אחת, כולל
        // מטרייה, בלי למחוק صورة של משפחה אחרת
        String twoParts = Net.familyQueryToArabic(
         "fairuz makeup lipstick",
         Logic.queryToArabic("fairuz makeup lipstick"));
        ok(twoParts.contains("مكياج")
         && twoParts.contains("أحمر شفاه"),
         "makeup intent two parts " + twoParts);
        String twoFam = Net.familyQueryToArabic(
         "fairuz umbrella makeup",
         Logic.queryToArabic("fairuz umbrella makeup"));
        ok(twoFam.contains("مظلة")
         && twoFam.contains("مكياج"),
         "makeup intent two families " + twoFam);
        String twoFamHe = Net.familyQueryToArabic(
         "פיירוז חולייה איפור",
         Logic.queryToArabic("פיירוז חולייה איפור"));
        ok(twoFamHe.contains("سلسلة")
         && twoFamHe.contains("مكياج"),
         "makeup intent two families he " + twoFamHe);
        String photoOther = Net.familyQueryToArabic(
         "fairuz chain photo makeup",
         Logic.queryToArabic(
          "fairuz chain photo makeup"));
        ok(photoOther.contains("صورة سلسلة")
         && photoOther.contains("مكياج"),
         "makeup intent chain photo kept "
         + photoOther);
        String photoOther2 = Net.familyQueryToArabic(
         "fairuz makeup photo chain",
         Logic.queryToArabic(
          "fairuz makeup photo chain"));
        ok(photoOther2.contains("صورة مكياج")
         && photoOther2.contains("سلسلة"),
         "makeup intent makeup photo kept "
         + photoOther2);
        // צירוף־שיר אינו כוונת איפור, ומשקפי־שמש
        // אינם איפור בכוונה
        eq(Net.makeupQueryToArabic(
         "فيروز بدون مكياج",
         Logic.queryToArabic("فيروز بدون مكياج")),
         Logic.queryToArabic("فيروز بدون مكياج"),
         "makeup intent song phrase untouched");
        ok(!Net.familyQueryToArabic(
         "fairuz without makeup",
         Logic.queryToArabic("fairuz without makeup"))
         .contains("مكياج"),
         "makeup intent without no makeup");
        String sunGl = Net.familyQueryToArabic(
         "fairuz sunglasses",
         Logic.queryToArabic("fairuz sunglasses"));
        ok(sunGl.contains("نظارات شمسية"),
         "makeup intent sunglasses kept " + sunGl);

        // עוברים: שיר אמיתי, פריד חכאית גרמי, אקפלה,
        // שמע־בלבד, radio edit, קרדיט־עיצוב, מילה־בשיר
        String[] keep = {"فيروز نسم علينا الهوى",
         "فيروز نسم علينا الهوى بدون موسيقى",
         "فيروز صوت فقط", "Fairuz radio edit",
         "Fairuz a cappella", "פיירוז אקפלה",
         "فيروز نسم علينا الهوى تصميم المكياج",
         "فيروز نسم علينا الهوى تصميم أحمر الشفاه",
         "Fairuz makeup design",
         "Fairuz lipstick design",
         "פיירוז עיצוב איפור", "פיירוז עיצוב אודם",
         "فيروز بدون مكياج", "فيروز بلا مكياج",
         "Fairuz without makeup", "Fairuz no makeup",
         "פיירוז בלי איפור", "פיירוז ללא איפור",
         "פיירוז אבן אודם", "فيروز أحمر",
         "فيروز شفاه", "فيروز شفاه حمراء",
         "فيروز تحت المظلة", "فيروز سلسلة غذائية",
         "Fairuz food chain", "פיירוז חוליה בשרשרת",
         "فيروز خاتم الأنبياء", "Fairuz ring the bell",
         "فيروز محافظة", "Fairuz walletless",
         "فيروز حزام الأمان", "Fairuz seat belt",
         "Fairuz tie me", "فيروز فستان النوم",
         "פיירוז שמלת לילה", "فيروز قميص يوسف",
         "Fairuz pantsuit", "Fairuz coat of arms",
         "פיירוז כף יד", "فيروز حقيبة السفر",
         "Fairuz travel bag"};
        for (String k : keep) {
            ok(!Net.makeupNoiseHit(k, "פיירוז"),
             "makeup keep noise " + k);
            eq(gate(k, "فيروز", "פיירוז"),
             Arrays.asList(k),
             "makeup keep gate " + k);
        }
        eq(gate("فريد الأطرش حكاية غرامي",
         "فريد الأطرش", "פריד אל־אטרש"),
         Arrays.asList("فريد الأطرش حكاية غرامي"),
         "makeup farid gate kept");
        eq(Net.makeupCleanSuggestions(Arrays.asList(
         "Fairuz makeup design",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("Fairuz makeup design",
          "فيروز نسم علينا الهوى"),
         "makeup credit suggestion kept");
        eq(Net.makeupCleanSuggestions(Arrays.asList(
         "فيروز بدون مكياج", "فيروز نسم علينا الهوى"),
         "פיירוז"),
         Arrays.asList("فيروز بدون مكياج",
          "فيروز نسم علينا الهوى"),
         "makeup song phrase suggestion kept");
        eq(Net.makeupCleanSuggestions(Arrays.asList(
         "פיירוז בלי איפור", "فيروز نسم علينا الهوى"),
         "פיירוז"),
         Arrays.asList("פיירוז בלי איפור",
          "فيروز نسم علينا الهوى"),
         "makeup he song phrase suggestion kept");

        // מילה־בשיר בשאילתה לא מצילה איפור מסחרי,
        // וצורה חשופה כן בקשה מפורשת
        eq(gateExplicit("فيروز مكياج",
         "فيروز بدون مكياج"),
         Collections.emptyList(),
         "makeup song query no rescue ar");
        eq(gateExplicit("Fairuz makeup",
         "fairuz without makeup"),
         Collections.emptyList(),
         "makeup song query no rescue latin");
        eq(gateExplicit("פיירוז איפור",
         "פיירוז בלי איפור"),
         Collections.emptyList(),
         "makeup song query no rescue he");
        ok(!Net.makeupExplicitQuery(
         "فيروز بدون مكياج"),
         "makeup song phrase not explicit");
        ok(!Net.makeupExplicitQuery(
         "fairuz without makeup"),
         "makeup without not explicit");
        ok(!Net.makeupExplicitQuery(
         "פיירוז בלי איפור"),
         "makeup he without not explicit");
        ok(Net.makeupExplicitQuery("فيروز مكياج"),
         "makeup bare ar explicit");
        ok(Net.makeupExplicitQuery("فيروز أحمر شفاه"),
         "makeup bare lipstick explicit");
        ok(Net.makeupExplicitQuery("פיירוז איפור"),
         "makeup bare he explicit");
        ok(Net.makeupExplicitQuery("פיירוז באיפור"),
         "makeup prefixed he explicit");
        ok(Net.makeupExplicitQuery("פיירוז אודם"),
         "makeup bare he lipstick explicit");
        ok(Net.makeupExplicitQuery("fairuz makeup"),
         "makeup bare latin explicit");
        ok(Net.makeupExplicitQuery("fairuz make-up"),
         "makeup make-up explicit");
        ok(Net.makeupExplicitQuery("fairuz lipstick"),
         "makeup bare latin lipstick explicit");

        // איפור אינו גרסה קצרה
        String[] notShort = {"Fairuz makeup",
         "Fairuz lipstick", "فيروز مكياج",
         "فيروز أحمر شفاه", "פיירוז איפור",
         "פיירוז אודם"};
        for (String t : notShort) {
            ok(!Logic.hasShortVersionMarker(song(t)),
             "makeup not short marker " + t);
            ok(!Logic.wantsShortVersionQuery(
             t.toLowerCase().replace("פיירוז ", "")
              .replace("فيروز ", "")),
             "makeup not short query " + t);
        }
        return count;
    }
}
