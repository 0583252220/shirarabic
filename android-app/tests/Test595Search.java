package com.shirarabic.app;
import java.util.*;
// Search tests 59.5: earrings/necklaces/bracelets/
// rings (jewelry parts) on the singer's name, closed
// uniformly in Net (gate/suggestions/albums/artist
// page) in every script, like shoes in 58.1, bags in
// 58.2, watches in 58.3, hats in 58.4, shirts in
// 58.5, dresses/skirts in 58.6, pants/jeans in 58.7,
// coats/jackets in 58.8, scarves/headscarves in 58.9,
// gloves in 59.0, socks in 59.1, belts in 59.2, ties
// in 59.3 and wallets in 59.4. Song phrases stay:
// خاتم الأنبياء/خاتمة, ring as a bell (ring the bell/
// ring of fire/lord of the rings) and שרשרת אירועים/
// מזון; bare قرط/سوار/قلادة/خاتم/טבעת/ring are the
// commercial forms.
public final class Test595Search {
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
        for (Song s : Net.jewelryArabicOnly(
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
        // תכשיטים־חלקים על שם הזמר נדחים בכל כתב, כולל
        // תחיליות מחוברות, סמיכות أقراط فيروز/قلادة ذهب/
        // עגילי זהב וצורת صورة أقراط
        String[] noise = {"فيروز أقراط", "فيروز قرط",
         "أقراط فيروز", "قرط فيروز", "فيروز أقراط ذهب",
         "فيروز قلادة", "فيروز قلائد", "قلادة فيروز",
         "فيروز قلادة ذهب", "فيروز سوار", "فيروز أساور",
         "سوار فيروز", "فيروز خاتم", "فيروز خواتم",
         "خاتم فيروز", "فيروز خاتم ذهب",
         "فيروز صورة أقراط", "فيروز صور أقراط",
         "فيروز صورة قلادة", "فيروز صورة سوار",
         "فيروز صورة خاتم",
         "فيروز بأقراط", "فيروز والأقراط",
         "فيروز للقلائد", "فيروز بالقلادة",
         "فيروز بسوار", "فيروز والأساور",
         "فيروز بخاتم", "فيروز والخواتم",
         "Fairuz earrings", "Fairuz earring",
         "Fairuz necklace", "Fairuz necklaces",
         "Fairuz bracelet", "Fairuz bracelets",
         "Fairuz ring", "Fairuz rings",
         "Fairuz earrings photo", "Fairuz necklace photo",
         "Fairuz bracelet photo", "Fairuz ring photo",
         "פיירוז עגילים", "פיירוז עגיל",
         "פיירוז בעגילים", "פיירוז העגילים",
         "פיירוז לעגילים", "פיירוז ועגילים",
         "פיירוז העגיל", "פיירוז בעגיל",
         "פיירוז ובהעגילים", "פיירוז מהעגילים",
         "פיירוז עגילי זהב", "פיירוז עגיל זהב",
         "פיירוז שרשרת", "פיירוז שרשראות",
         "פיירוז בשרשרת", "פיירוז השרשרת",
         "פיירוז השרשראות", "פיירוז שרשרת זהב",
         "פיירוז צמיד", "פיירוז צמידים",
         "פיירוז בצמידים", "פיירוז הצמידים",
         "פיירוז הצמיד", "פיירוז צמידי זהב",
         "פיירוז טבעת", "פיירוז טבעות",
         "פיירוז בטבעת", "פיירוז הטבעת",
         "פיירוז הטבעות", "פיירוז טבעת זהב",
         "פיירוז תמונת עגילים", "פיירוז תמונות עגילים",
         "פיירוז תמונת שרשרת", "פיירוז תמונת צמיד",
         "פיירוז תמונת טבעת"};
        for (String t : noise) {
            ok(Net.jewelryNoiseHit(t, "פיירוז"),
             "jewelry noise " + t);
            ok(Net.jewelryPlaylistNoise(t, "פיירוז"),
             "jewelry album " + t);
            eq(gate(t, "فيروز", "פיירוז"),
             Collections.emptyList(), "jewelry gate " + t);
        }
        eq(Net.jewelryCleanSuggestions(Arrays.asList(
         "فيروز أقراط", "Fairuz necklace", "פיירוז צמידים",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("فيروز نسم علينا الهوى"),
         "jewelry suggestions");
        ok(Net.jewelryAwareScore(song("Fairuz earrings"),
         "فيروز", "פיירוז") == -100, "jewelry score noise");
        ok(Net.jewelryAwareScore(song("Fairuz earrings"),
         "فيروز أقراط", "fairuz earrings") != -100,
         "jewelry score explicit kept");
        ok(!Net.jewelryPlaylistBelongs(
         "ألبوم فيروز أقراط", "", "فيروز", "פיירוז",
         false), "jewelry artist album ar");
        ok(!Net.jewelryPlaylistBelongs(
         "אלבום פיירוז עגילים", "", "فيروز", "פיירוז",
         false), "jewelry artist album he");
        ok(!Net.jewelryPlaylistBelongs(
         "Fairuz earrings album", "", "فيروز", "פיירוז",
         false), "jewelry artist album latin");
        ok(!Net.jewelryPlaylistBelongs(
         "ألبوم فيروز صورة أقراط", "", "فيروز",
         "פיירוז", false), "jewelry artist album photo");
        ok(Net.jewelryPlaylistBelongs(
         "ألبوم فيروز أقراط", "", "فيروز", "פיירוז",
         true), "jewelry artist album explicit kept");
        ok(Net.jewelryPlaylistBelongs(
         "ألبوم فيروز نسم علينا الهوى", "", "فيروز",
         "פיירוז", false), "jewelry artist album real kept");
        ok(Net.jewelryPlaylistBelongs(
         "ألبوم فيروز نسم تصميم الأقراط", "", "فيروز",
         "פיירוז", false),
         "jewelry artist album credit kept");
        ok(Net.jewelryPlaylistBelongs(
         "אלבום פיירוז נסם עיצוב עגילים", "", "فيروز",
         "פיירוז", false),
         "jewelry artist album he credit kept");
        ok(Net.jewelryPlaylistBelongs(
         "ألبوم فيروز خاتم الأنبياء", "", "فيروز",
         "פיירוז", false),
         "jewelry artist album song phrase kept");
        ok(!Net.jewelryPlaylistNoise(
         "ألبوم فيروز نسم تصميم الأقراط", "فيروز"),
         "jewelry album credit not noise");

        // בקשה מפורשת בכל כתב נשמרת בין־כתבית, וגם
        // בין חלקים באותה משפחה (טבעת לבקשת עגילים)
        String[][] explicit = {
         {"فيروز أقراط", "fairuz earrings"},
         {"Fairuz necklace", "פיירוז שרשרת"},
         {"פיירוז צמידים", "فيروز أساور"},
         {"فيروز خاتم", "פיירוז טבעת"},
         {"فيروز صورة أقراط", "fairuz earrings"},
         {"Fairuz earrings photo", "פיירוז תמונות עגילים"},
         {"فيروز قلائد", "פיירוז בשרשראות"},
         {"פיירוז עגיל", "fairuz earring"},
         {"فيروز سوار", "פיירוז צמידים"},
         {"أقراط فيروز", "fairuz earrings"},
         {"פיירוז עגילי זהב", "fairuz earrings"},
         {"Fairuz ring", "fairuz earrings"},
         {"فيروز قلادة", "fairuz bracelet"},
         {"פיירוז טבעות", "فيروز أقراط"},
         {"Fairuz bracelets", "פיירוז שרשרת"}};
        for (String[] e : explicit) {
            ok(!Net.jewelryNoiseHit(e[0], e[1]),
             "jewelry explicit noise " + e[0] + " <- " + e[1]);
            eq(gateExplicit(e[0], e[1]),
             Arrays.asList(e[0]),
             "jewelry explicit gate " + e[0] + " <- " + e[1]);
        }
        eq(Net.jewelryCleanSuggestions(Arrays.asList(
         "فيروز صورة أقراط", "فيروز نسم علينا الهوى"),
         "fairuz earrings"),
         Arrays.asList("فيروز صورة أقراط",
          "فيروز نسم علينا الهوى"),
         "jewelry explicit suggestions kept");
        // הצעות כשהקורא שלח רק שאילתה מומרת
        // (عجيليم/شرشرت/صميديم/طبعوت/ياررينجس/
        // نيككلاكي/براكيليتس/رينج); צירוף־שיר מומר
        // (رينج جرس/شرشرت إيروعيم/خاتم الأنبياء)
        // אינו מציל תכשיטים
        String[][] converted = {
         {"فيروز أقراط", "فيروز عجيليم"},
         {"فيروز قرط", "فيروز عجيل"},
         {"فيروز قلادة", "فيروز شرشرت"},
         {"فيروز أساور", "فيروز صميديم"},
         {"فيروز خواتم", "فيروز طبعوت"},
         {"Fairuz earrings", "فيروز ياررينجس"},
         {"Fairuz necklace", "فيروز نيككلاكي"},
         {"Fairuz bracelets", "فيروز براكيليتس"},
         {"Fairuz ring", "فيروز رينج"}};
        for (String[] e : converted) {
            eq(Net.jewelryCleanSuggestions(Arrays.asList(
             e[0], "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList(e[0], "فيروز نسم علينا الهوى"),
             "jewelry converted sugg " + e[0] + " <- " + e[1]);
        }
        String[][] convertedSong = {
         {"فيروز خاتم", "فيروز رينج جرس"},
         {"فيروز قلادة", "فيروز شرشرت إيروعيم"},
         {"فيروز أقراط", "فيروز خاتم الأنبياء"}};
        for (String[] e : convertedSong) {
            eq(Net.jewelryCleanSuggestions(Arrays.asList(
             e[0], "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList("فيروز نسم علينا الهوى"),
             "jewelry converted song sugg " + e[0]
             + " <- " + e[1]);
        }
        ok(!Net.jewelryPlaylistNoise(
         "ألبوم فيروز صورة أقراط", "fairuz earrings"),
         "jewelry explicit album kept");
        // בקשה מפורשת לשתי משפחות שומרת את שתיהן,
        // וגם לשני חלקים באותה משפחה
        String[] otherFamily = {"wallets", "ties",
         "belts", "socks", "gloves", "scarf", "coat",
         "pants", "dress", "shirt", "hat", "watch",
         "handbag", "shoes"};
        for (String f : otherFamily) {
            String q = "fairuz earrings " + f;
            eq(gate("Fairuz earrings " + f,
             Net.familyQueryToArabic(q,
              Logic.queryToArabic(q)), q),
             Arrays.asList("Fairuz earrings " + f),
             "jewelry+" + f + " explicit both kept");
        }
        eq(gateExplicit("פיירוז עגילים ארנקים",
         "פיירוז עגילים ארנקים"),
         Arrays.asList("פיירוז עגילים ארנקים"),
         "jewelry+wallets he explicit both kept");
        eq(gateExplicit("Fairuz earrings necklace",
         "fairuz earrings necklace"),
         Arrays.asList("Fairuz earrings necklace"),
         "jewelry two parts explicit kept");
        eq(gateExplicit("פיירוז עגילים שרשרת",
         "פיירוז עגילים שרשרת"),
         Arrays.asList("פיירוז עגילים שרשרת"),
         "jewelry two parts he explicit kept");

        // לא מצילה רעש אחר ולהפך, כולל אחים
        // (ארנקים/עניבות/חגורות/גרביים/כפפות/צעיפים/
        // מעילים/מכנסיים/שמלות/חולצות/כובעים/שעונים/
        // תיקים/נעליים/בושם/אופנה/ראיון) ומילות־שיר
        String[][] other = {
         {"فيروز ملصقات", "fairuz earrings"},
         {"Fairuz earrings", "fairuz sticker"},
         {"Fairuz wallpaper", "fairuz earrings"},
         {"Fairuz earrings", "fairuz wallpaper"},
         {"فيروز صور", "fairuz earrings"},
         {"Fairuz earrings", "fairuz photos"},
         {"فيروز صورة أقراط", "فيروز صور"},
         {"Fairuz design", "fairuz earrings design"},
         {"فيروز تصميم", "فيروز تصميم الأقراط"},
         {"פיירוז עיצוב", "פיירוז עיצוב עגילים"},
         {"فيروز أقراط مقابلة", "fairuz earrings"},
         {"Fairuz earrings", "fairuz interview"},
         {"فيروز أقراط ملصقات", "fairuz earrings"},
         {"فيروز عطر", "fairuz earrings"},
         {"Fairuz earrings", "fairuz perfume"},
         {"فيروز أزياء", "fairuz earrings"},
         {"Fairuz earrings", "fairuz fashion"},
         {"فيروز أحذية", "fairuz earrings"},
         {"Fairuz earrings", "fairuz shoes"},
         {"فيروز حقائب", "fairuz earrings"},
         {"Fairuz earrings", "fairuz handbag"},
         {"فيروز ساعات", "fairuz earrings"},
         {"Fairuz earrings", "fairuz watch"},
         {"فيروز قبعات", "fairuz earrings"},
         {"Fairuz earrings", "fairuz hat"},
         {"فيروز قميص", "fairuz earrings"},
         {"Fairuz earrings", "fairuz shirt"},
         {"فيروز فستان", "fairuz earrings"},
         {"Fairuz earrings", "fairuz dress"},
         {"فيروز بناطيل", "fairuz earrings"},
         {"Fairuz earrings", "fairuz pants"},
         {"فيروز معاطف", "fairuz earrings"},
         {"Fairuz earrings", "fairuz coat"},
         {"فيروز أوشحة", "fairuz earrings"},
         {"Fairuz earrings", "fairuz scarf"},
         {"فيروز قفازات", "fairuz earrings"},
         {"Fairuz earrings", "fairuz gloves"},
         {"فيروز جوارب", "fairuz earrings"},
         {"Fairuz earrings", "fairuz socks"},
         {"فيروز أحزمة", "fairuz earrings"},
         {"Fairuz earrings", "fairuz belts"},
         {"فيروز ربطات عنق", "fairuz earrings"},
         {"Fairuz earrings", "fairuz ties"},
         {"فيروز محافظ", "fairuz earrings"},
         {"Fairuz earrings", "fairuz wallets"},
         {"פיירוז נעליים", "פיירוז עגילים"},
         {"פיירוז עגילים", "פיירוז תיקים"},
         {"פיירוז עגילים", "פיירוז שעונים"},
         {"פיירוז עגילים", "פיירוז כובעים"},
         {"פיירוז חולצות", "פיירוז עגילים"},
         {"פיירוז עגילים", "פיירוז שמלות"},
         {"פיירוז מכנסיים", "פיירוז עגילים"},
         {"פיירוז עגילים", "פיירוז מעילים"},
         {"פיירוז צעיפים", "פיירוז עגילים"},
         {"פיירוז עגילים", "פיירוז כפפות"},
         {"פיירוז גרביים", "פיירוז עגילים"},
         {"פיירוז עגילים", "פיירוז חגורות"},
         {"פיירוז עניבות", "פיירוז עגילים"},
         {"פיירוז עגילים", "פיירוז ארנקים"},
         {"فيروز أقراط", "فيروز خاتم الأنبياء"},
         {"Fairuz ring", "fairuz ring the bell"},
         {"פיירוז שרשרת", "פיירוז שרשרת אירועים"}};
        for (String[] e : other) {
            eq(gateExplicit(e[0], e[1]),
             Collections.emptyList(),
             "jewelry other gate " + e[0] + " <- " + e[1]);
            eq(Net.jewelryCleanSuggestions(Arrays.asList(
             e[0], "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList("فيروز نسم علينا الهوى"),
             "jewelry other sugg " + e[0] + " <- " + e[1]);
        }

        // כוונות בלי ערבית מזויפת, לכל חלק בנפרד
        String[][] intent = {
         {"fairuz earrings", "أقراط", "ياررينجس"},
         {"fairuz earring", "قرط", "ياررينج"},
         {"פיירוז עגילים", "أقراط", "عجيليم"},
         {"פיירוז עגיל", "قرط", "عجيل"},
         {"fairuz necklace", "قلادة", "نيككلاكي"},
         {"fairuz necklaces", "قلائد", "نيككلاكيس"},
         {"פיירוז שרשרת", "قلادة", "شرشرت"},
         {"פיירוז שרשראות", "قلائد", "شرشراوت"},
         {"fairuz bracelet", "سوار", "براكيليت"},
         {"fairuz bracelets", "أساور", "براكيليتس"},
         {"פיירוז צמיד", "سوار", "صميد"},
         {"פיירוז צמידים", "أساور", "صميديم"},
         {"fairuz ring", "خاتم", "رينج"},
         {"fairuz rings", "خواتم", "رينجس"},
         {"פיירוז טבעת", "خاتم", "طبعت"},
         {"פיירוז טבעות", "خواتم", "طبعوت"},
         {"fairuz earrings photo", "صورة أقراط",
          "ياررينجس"},
         {"פיירוז תמונת עגילים", "صورة أقراط", "عجيليم"},
         {"fairuz necklace photo", "صورة قلادة",
          "نيككلاكي"},
         {"פיירוז תמונת טבעת", "صورة خاتم", "طبعت"},
         {"fairuz earrings design", "تصميم الأقراط",
          "ياررينجس"},
         {"פיירוז עיצוב עגילים", "تصميم الأقراط",
          "عجيليم"},
         {"פיירוז בעגילים", "أقراط", "بعجيليم"},
         {"פיירוז העגילים", "أقراط", "העגילים"}};
        for (String[] e : intent) {
            String got = Net.jewelryQueryToArabic(e[0],
             Logic.queryToArabic(e[0]));
            ok(got.contains(e[1]),
             "jewelry intent " + e[0] + " -> " + got);
            ok(!got.contains(e[2]),
             "jewelry intent no fake " + e[0]
             + " -> " + got);
        }
        ok(Net.jewelryQueryToArabic("فيروز أقراط",
         Logic.queryToArabic("فيروز أقراط"))
         .contains("أقراط"), "jewelry intent arabic kept");
        ok(Net.jewelryQueryToArabic("فيروز خاتم",
         Logic.queryToArabic("فيروز خاتم"))
         .contains("خاتم"), "jewelry intent arabic ring kept");
        // שני חלקים ושתי משפחות בכוונה אחת
        String twoParts = Net.familyQueryToArabic(
         "fairuz earrings necklace",
         Logic.queryToArabic("fairuz earrings necklace"));
        ok(twoParts.contains("أقراط")
         && twoParts.contains("قلادة"),
         "jewelry intent two parts " + twoParts);
        String twoFam = Net.familyQueryToArabic(
         "fairuz wallets earrings",
         Logic.queryToArabic("fairuz wallets earrings"));
        ok(twoFam.contains("محافظ")
         && twoFam.contains("أقراط"),
         "jewelry intent two families " + twoFam);
        String twoFamHe = Net.familyQueryToArabic(
         "פיירוז ארנקים עגילים",
         Logic.queryToArabic("פיירוז ארנקים עגילים"));
        ok(twoFamHe.contains("محافظ")
         && twoFamHe.contains("أقراط"),
         "jewelry intent two families he " + twoFamHe);
        String photoOther = Net.familyQueryToArabic(
         "fairuz wallets photo earrings",
         Logic.queryToArabic(
          "fairuz wallets photo earrings"));
        ok(photoOther.contains("صورة محافظ")
         && photoOther.contains("أقراط"),
         "jewelry intent wallet photo kept " + photoOther);
        // צירוף־שיר אינו כוונת תכשיטים
        eq(Net.jewelryQueryToArabic("فيروز خاتم الأنبياء",
         Logic.queryToArabic("فيروز خاتم الأنبياء")),
         "فيروز خاتم الأنبياء",
         "jewelry intent song phrase untouched");
        ok(!Net.familyQueryToArabic("fairuz ring the bell",
         Logic.queryToArabic("fairuz ring the bell"))
         .contains("خاتم"),
         "jewelry intent ring bell no ring");
        ok(!Net.familyQueryToArabic("פיירוז שרשרת אירועים",
         Logic.queryToArabic("פיירוז שרשרת אירועים"))
         .contains("قلادة"),
         "jewelry intent chain events no necklace");

        // עוברים: שיר אמיתי, פריד חכאית גרמי, אקפלה,
        // שמע־בלבד, radio edit, קרדיט־עיצוב, מילה־בשיר
        String[] keep = {"فيروز نسم علينا الهوى",
         "فيروز نسم علينا الهوى بدون موسيقى",
         "فيروز صوت فقط", "Fairuz radio edit",
         "Fairuz a cappella", "פיירוז אקפלה",
         "فيروز نسم علينا الهوى تصميم الأقراط",
         "Fairuz earrings design", "פיירוז עיצוב עגילים",
         "فيروز خاتم الأنبياء", "فيروز الخاتمة",
         "فيروز قرطبة", "فيروز أسوار",
         "Fairuz ring the bell", "Fairuz ring of fire",
         "Fairuz lord of the rings", "Fairuz string",
         "Fairuz ringing",
         "פיירוז שרשרת אירועים", "פיירוז שרשרת מזון",
         "فيروز محافظة", "Fairuz walletless",
         "فيروز حزام الأمان", "Fairuz seat belt",
         "Fairuz tie me", "Fairuz tie game",
         "فيروز فستان النوم", "פיירוז שמלת לילה",
         "فيروز قميص يوسف", "Fairuz pantsuit",
         "Fairuz coat of arms", "פיירוז כף יד",
         "فيروز حقيبة السفر", "Fairuz travel bag"};
        for (String k : keep) {
            ok(!Net.jewelryNoiseHit(k, "פיירוז"),
             "jewelry keep noise " + k);
            eq(gate(k, "فيروز", "פיירוז"),
             Arrays.asList(k), "jewelry keep gate " + k);
        }
        eq(gate("فريد الأطرش حكاية غرامي",
         "فريد الأطرش", "פריד אל־אטרש"),
         Arrays.asList("فريد الأطرش حكاية غرامي"),
         "jewelry farid gate kept");
        eq(Net.jewelryCleanSuggestions(Arrays.asList(
         "Fairuz earrings design",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("Fairuz earrings design",
          "فيروز نسم علينا الهوى"),
         "jewelry credit suggestion kept");
        eq(Net.jewelryCleanSuggestions(Arrays.asList(
         "فيروز خاتم الأنبياء",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("فيروز خاتم الأنبياء",
          "فيروز نسم علينا الهوى"),
         "jewelry song phrase suggestion kept");

        // מילה־בשיר בשאילתה לא מצילה תכשיטים מסחריים,
        // וצורה חשופה כן בקשה מפורשת
        eq(gateExplicit("فيروز خاتم",
         "فيروز خاتم الأنبياء"),
         Collections.emptyList(),
         "jewelry song query no rescue ar");
        eq(gateExplicit("Fairuz ring",
         "fairuz ring the bell"),
         Collections.emptyList(),
         "jewelry song query no rescue latin");
        eq(gateExplicit("פיירוז שרשרת",
         "פיירוז שרשרת אירועים"),
         Collections.emptyList(),
         "jewelry song query no rescue he");
        ok(!Net.jewelryExplicitQuery("فيروز خاتم الأنبياء"),
         "jewelry song phrase not explicit");
        ok(!Net.jewelryExplicitQuery("fairuz ring the bell"),
         "jewelry ring bell not explicit");
        ok(!Net.jewelryExplicitQuery("פיירוז שרשרת אירועים"),
         "jewelry chain events not explicit");
        ok(Net.jewelryExplicitQuery("فيروز خاتم"),
         "jewelry bare ring explicit");
        ok(Net.jewelryExplicitQuery("פיירוז טבעת"),
         "jewelry bare he ring explicit");
        ok(Net.jewelryExplicitQuery("fairuz ring"),
         "jewelry bare latin ring explicit");
        ok(Net.jewelryExplicitQuery("فيروز قرط"),
         "jewelry bare earring explicit");
        ok(Net.jewelryExplicitQuery("فيروز سوار"),
         "jewelry bare bracelet explicit");
        ok(Net.jewelryExplicitQuery("فيروز قلادة"),
         "jewelry bare necklace explicit");

        // תכשיטים־חלקים אינם גרסה קצרה
        String[] notShort = {"Fairuz earrings",
         "Fairuz necklace", "Fairuz bracelet",
         "Fairuz ring", "فيروز أقراط", "فيروز قلادة",
         "فيروز سوار", "فيروز خاتم", "פיירוז עגילים",
         "פיירוז שרשרת", "פיירוז צמיד", "פיירוז טבעת",
         "פיירוז עגילים קצרים"};
        for (String t : notShort) {
            ok(!Logic.hasShortVersionMarker(song(t)),
             "jewelry not short marker " + t);
            ok(!Logic.wantsShortVersionQuery(
             t.toLowerCase().replace("פיירוז ", "")
              .replace("فيروز ", "")),
             "jewelry not short query " + t);
        }
        return count;
    }
}
