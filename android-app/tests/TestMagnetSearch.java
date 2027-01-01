package com.shirarabic.app;
import java.util.*;
// Search tests (search only, no version bump):
// magnets (مغناطيس/مغناطيسات/المغناطيس/صورة
// مغناطيس, magnet/magnets/magnet photo, מגנט/
// מגנטים/במגנטים/המגנטים/תמונת מגנט) on the
// singer's name, closed uniformly in Net
// (gate/suggestions/albums/artist page) in every
// script, as a family separate from all 18 previous
// families and from perfume/fashion/sunglasses
// siblings: a magnet request does not rescue
// makeup/umbrella/jewelry/perfume etc. or vice
// versa, and a request for two families keeps
// both. Song words stay: مغناطيسي/مغناطيسية,
// magnetic/magnetism, מגנטי/מגנטית; bare
// مغناطيس/magnet/מגנט are the commercial forms.
public final class TestMagnetSearch {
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
        for (Song s : Net.magnetArabicOnly(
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
        // מגנטים על שם הזמר נדחים בכל כתב, כולל
        // תחיליות מחוברות, סמיכות مغناطيس فيروز/
        // מגנט מקרר וצורת صورة مغناطيس/תמונת מגנט
        String[] noise = {"فيروز مغناطيس",
         "فيروز المغناطيس", "مغناطيس فيروز",
         "فيروز مغناطيسات", "فيروز المغناطيسات",
         "فيروز صورة مغناطيس", "فيروز صور مغناطيس",
         "فيروز صورة المغناطيس",
         "فيروز صورة مغناطيسات",
         "فيروز بالمغناطيس", "فيروز والمغناطيس",
         "فيروز للمغناطيس", "فيروز بالمغناطيسات",
         "فيروز مغناطيس ثلاجة",
         "Fairuz magnet", "Fairuz magnets",
         "Fairuz magnet photo", "Fairuz magnets photo",
         "Fairuz fridge magnet",
         "פיירוז מגנט", "פיירוז מגנטים",
         "פיירוז במגנטים", "פיירוז המגנטים",
         "פיירוז למגנט", "פיירוז והמגנטים",
         "פיירוז ובהמגנטים", "פיירוז מגנט מקרר",
         "פיירוז תמונת מגנט", "פיירוז תמונות מגנטים",
         "פיירוז תמונת המגנטים"};
        for (String t : noise) {
            ok(Net.magnetNoiseHit(t, "פיירוז"),
             "magnet noise " + t);
            ok(Net.magnetPlaylistNoise(t, "פיירוז"),
             "magnet album " + t);
            eq(gate(t, "فيروز", "פיירוז"),
             Collections.emptyList(),
             "magnet gate " + t);
        }
        eq(Net.magnetCleanSuggestions(Arrays.asList(
         "فيروز مغناطيس", "Fairuz magnets",
         "פיירוז מגנטים", "فيروز نسم علينا الهوى"),
         "פיירוז"),
         Arrays.asList("فيروز نسم علينا الهوى"),
         "magnet suggestions");
        ok(Net.magnetAwareScore(song("Fairuz magnet"),
         "فيروز", "פיירוז") == -100,
         "magnet score noise");
        ok(Net.magnetAwareScore(song("Fairuz magnet"),
         "فيروز مغناطيس", "fairuz magnet") != -100,
         "magnet score explicit kept");
        ok(!Net.magnetPlaylistBelongs(
         "ألبوم فيروز مغناطيس", "", "فيروز", "פיירוז",
         false), "magnet artist album ar");
        ok(!Net.magnetPlaylistBelongs(
         "אלבום פיירוז מגנטים", "", "فيروز", "פיירוז",
         false), "magnet artist album he");
        ok(!Net.magnetPlaylistBelongs(
         "Fairuz magnet album", "", "فيروز", "פיירוז",
         false), "magnet artist album latin");
        ok(!Net.magnetPlaylistBelongs(
         "ألبوم فيروز صورة مغناطيس", "", "فيروز",
         "פיירוז", false),
         "magnet artist album photo");
        ok(Net.magnetPlaylistBelongs(
         "ألبوم فيروز مغناطيس", "", "فيروز", "פיירוז",
         true), "magnet artist album explicit kept");
        ok(Net.magnetPlaylistBelongs(
         "אלבום פיירוז מגנטים", "", "فيروز", "פיירוז",
         true), "magnet artist album he explicit kept");
        ok(Net.magnetPlaylistBelongs(
         "ألبوم فيروز نسم علينا الهوى", "", "فيروز",
         "פיירוז", false),
         "magnet artist album real kept");
        ok(Net.magnetPlaylistBelongs(
         "ألبوم فيروز نسم تصميم المغناطيس", "",
         "فيروز", "פיירוז", false),
         "magnet artist album credit kept");
        ok(Net.magnetPlaylistBelongs(
         "אלבום פיירוז נסם עיצוב מגנטים", "",
         "فيروز", "פיירוז", false),
         "magnet artist album he credit kept");
        ok(!Net.magnetPlaylistNoise(
         "ألبوم فيروز نسم تصميم المغناطيس", "فيروز"),
         "magnet album credit not noise");

        // בקשה מפורשת בכל כתב נשמרת בין־כתבית, וגם
        // בין יחיד לרבים באותה משפחה
        String[][] explicit = {
         {"فيروز مغناطيس", "fairuz magnet"},
         {"Fairuz magnets", "פיירוז מגנטים"},
         {"פיירוז מגנט", "فيروز مغناطيس"},
         {"فيروز مغناطيسات", "פיירוז במגנטים"},
         {"فيروز صورة مغناطيس", "fairuz magnet"},
         {"Fairuz magnet photo",
          "פיירוז תמונות מגנטים"},
         {"פיירוז במגנטים", "fairuz magnets"},
         {"مغناطيس فيروز", "fairuz magnet"},
         {"פיירוז המגנטים", "fairuz magnet"},
         {"Fairuz magnet", "פיירוז מגנטים"},
         {"فيروز مغناطيس", "fairuz magnets"},
         {"פיירוז מגנטים", "فيروز مغناطيس"}};
        for (String[] e : explicit) {
            ok(!Net.magnetNoiseHit(e[0], e[1]),
             "magnet explicit noise " + e[0]
             + " <- " + e[1]);
            eq(gateExplicit(e[0], e[1]),
             Arrays.asList(e[0]),
             "magnet explicit gate " + e[0]
             + " <- " + e[1]);
        }
        eq(Net.magnetCleanSuggestions(Arrays.asList(
         "فيروز صورة مغناطيس", "فيروز نسم علينا الهوى"),
         "fairuz magnet"),
         Arrays.asList("فيروز صورة مغناطيس",
          "فيروز نسم علينا الهوى"),
         "magnet explicit suggestions kept");
        // הצעות כשהקורא שלח רק שאילתה מומרת ישנה
        // (magnet→ماجنيت, מגנטים→مجنطيم, במגנטים→
        // بمجنطيم); תואר מומר (ماجنيتيك/مجنطي) אינו
        // מציל מגנטים
        String[][] converted = {
         {"فيروز مغناطيس", "فيروز ماجنيت"},
         {"Fairuz magnets", "فيروز ماجنيتس"},
         {"فيروز مغناطيسات", "فيروز مجنطيم"},
         {"פיירוז מגנטים", "فيروز بمجنطيم"},
         {"Fairuz magnet", "فيروز مجنط"},
         {"فيروز صورة مغناطيس", "فيروز ماجنيت"}};
        for (String[] e : converted) {
            eq(Net.magnetCleanSuggestions(
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"),
             "magnet converted sugg " + e[0]
             + " <- " + e[1]);
        }
        String[][] convertedSong = {
         {"فيروز مغناطيس", "فيروز ماجنيتيك"},
         {"Fairuz magnet", "فيروز مجنطي"}};
        for (String[] e : convertedSong) {
            eq(Net.magnetCleanSuggestions(
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList("فيروز نسم علينا الهوى"),
             "magnet converted song sugg " + e[0]
             + " <- " + e[1]);
        }
        ok(!Net.magnetPlaylistNoise(
         "ألبوم فيروز صورة مغناطيس", "fairuz magnet"),
         "magnet explicit album kept");
        // בקשה מפורשת לשתי משפחות שומרת את שתיהן,
        // כולל איפור/מטרייה/سلسلة/مجوهرات וחלקי־
        // התכשיטים, וגם לבושם/אופנה
        String[] otherFamily = {"makeup", "lipstick",
         "umbrella", "parasol",
         "chain", "jewelry", "earrings", "necklace",
         "bracelet", "ring", "wallets", "ties",
         "belts", "socks", "gloves", "scarf", "coat",
         "pants", "dress", "shirt", "hat", "watch",
         "handbag", "shoes"};
        for (String f : otherFamily) {
            String q = "fairuz magnet " + f;
            eq(gate("Fairuz magnet " + f,
             Net.familyQueryToArabic(q,
              Logic.queryToArabic(q)), q),
             Arrays.asList("Fairuz magnet " + f),
             "magnet+" + f + " explicit both kept");
        }
        eq(gateExplicit("פיירוז מגנטים מטרייה",
         "פיירוז מגנטים מטרייה"),
         Arrays.asList("פיירוז מגנטים מטרייה"),
         "magnet+umbrella he explicit both kept");
        eq(gateExplicit("פיירוז מגנט איפור",
         "פיירוז מגנט איפור"),
         Arrays.asList("פיירוז מגנט איפור"),
         "magnet+makeup he explicit both kept");
        eq(gateExplicit("Fairuz magnet perfume",
         "fairuz magnet perfume"),
         Arrays.asList("Fairuz magnet perfume"),
         "magnet+perfume explicit both kept");
        eq(gateExplicit("Fairuz magnet fashion",
         "fairuz magnet fashion"),
         Arrays.asList("Fairuz magnet fashion"),
         "magnet+fashion explicit both kept");

        // לא מצילה רעש אחר ולהפך, כולל איפור/בושם/
        // אופנה/תכשיטים/משקפי־שמש וכל המשפחות,
        // אחים ומילות־שיר
        String[][] other = {
         {"فيروز مكياج", "fairuz magnet"},
         {"Fairuz magnet", "fairuz makeup"},
         {"فيروز عطر", "fairuz magnet"},
         {"Fairuz magnet", "fairuz perfume"},
         {"فيروز أزياء", "fairuz magnets"},
         {"Fairuz magnets", "fairuz fashion"},
         {"פיירוז בושם", "פיירוז מגנטים"},
         {"פיירוז מגנטים", "פיירוז אופנה"},
         {"פיירוז איפור", "פיירוז מגנט"},
         {"فيروز نظارات شمسية", "fairuz magnet"},
         {"Fairuz magnet", "fairuz sunglasses"},
         {"פיירוז משקפי שמש", "פיירוז מגנטים"},
         {"فيروز ملصقات", "fairuz magnet"},
         {"Fairuz magnet", "fairuz sticker"},
         {"Fairuz wallpaper", "fairuz magnets"},
         {"Fairuz magnets", "fairuz wallpaper"},
         {"فيروز صور", "fairuz magnet"},
         {"Fairuz magnet", "fairuz photos"},
         {"فيروز صورة مغناطيس", "فيروز صور"},
         {"Fairuz design", "fairuz magnet design"},
         {"فيروز تصميم", "فيروز تصميم المغناطيس"},
         {"פיירוז עיצוב", "פיירוז עיצוב מגנטים"},
         {"فيروز مغناطيس مقابلة", "fairuz magnet"},
         {"Fairuz magnet", "fairuz interview"},
         {"فيروز مغناطيس ملصقات", "fairuz magnet"},
         {"فيروز مظلة", "fairuz magnet"},
         {"Fairuz magnet", "fairuz umbrella"},
         {"فيروز سلسلة", "fairuz magnet"},
         {"Fairuz magnet", "fairuz chain"},
         {"فيروز مجوهرات", "fairuz magnets"},
         {"Fairuz magnets", "fairuz jewelry"},
         {"فيروز أقراط", "fairuz magnet"},
         {"Fairuz magnet", "fairuz earrings"},
         {"فيروز أحذية", "fairuz magnet"},
         {"Fairuz magnet", "fairuz shoes"},
         {"فيروز حقائب", "fairuz magnets"},
         {"Fairuz magnets", "fairuz handbag"},
         {"فيروز ساعات", "fairuz magnet"},
         {"Fairuz magnet", "fairuz watch"},
         {"فيروز قبعات", "fairuz magnets"},
         {"Fairuz magnets", "fairuz hat"},
         {"فيروز قميص", "fairuz magnet"},
         {"Fairuz magnet", "fairuz shirt"},
         {"فيروز فستان", "fairuz magnets"},
         {"Fairuz magnets", "fairuz dress"},
         {"فيروز بناطيل", "fairuz magnet"},
         {"Fairuz magnet", "fairuz pants"},
         {"فيروز معاطف", "fairuz magnets"},
         {"Fairuz magnets", "fairuz coat"},
         {"فيروز أوشحة", "fairuz magnet"},
         {"Fairuz magnet", "fairuz scarf"},
         {"فيروز قفازات", "fairuz magnets"},
         {"Fairuz magnets", "fairuz gloves"},
         {"فيروز جوارب", "fairuz magnet"},
         {"Fairuz magnet", "fairuz socks"},
         {"فيروز أحزمة", "fairuz magnets"},
         {"Fairuz magnets", "fairuz belts"},
         {"فيروز ربطات عنق", "fairuz magnet"},
         {"Fairuz magnet", "fairuz ties"},
         {"فيروز محافظ", "fairuz magnets"},
         {"Fairuz magnets", "fairuz wallets"},
         {"פיירוז נעליים", "פיירוז מגנטים"},
         {"פיירוז מגנטים", "פיירוז תיקים"},
         {"פיירוז מגנטים", "פיירוז שעונים"},
         {"פיירוז מגנט", "פיירוז כובעים"},
         {"פיירוז חולצות", "פיירוז מגנט"},
         {"פיירוז מגנט", "פיירוז שמלות"},
         {"פיירוז מכנסיים", "פיירוז מגנטים"},
         {"פיירוז מגנטים", "פיירוז מעילים"},
         {"פיירוז צעיפים", "פיירוז מגנט"},
         {"פיירוז מגנט", "פיירוז כפפות"},
         {"פיירוז גרביים", "פיירוז מגנטים"},
         {"פיירוז מגנטים", "פיירוז חגורות"},
         {"פיירוז עניבות", "פיירוז מגנט"},
         {"פיירוז מגנט", "פיירוז ארנקים"},
         {"פיירוז מטרייה", "פיירוז מגנטים"},
         {"פיירוז מגנטים", "פיירוז תכשיטים"},
         {"פיירוז חולייה", "פיירוז מגנט"},
         {"פיירוז איפור", "פיירוז מגנטים"}};
        for (String[] e : other) {
            eq(gateExplicit(e[0], e[1]),
             Collections.emptyList(),
             "magnet other gate " + e[0]
             + " <- " + e[1]);
            eq(Net.magnetCleanSuggestions(
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList("فيروز نسم علينا الهوى"),
             "magnet other sugg " + e[0]
             + " <- " + e[1]);
        }

        // כוונות בלי ערבית מזויפת, לכל צורה בנפרד
        String[][] intent = {
         {"fairuz magnet", "مغناطيس", "ماجنيت"},
         {"fairuz magnets", "مغناطيسات", "ماجنيتس"},
         {"פיירוז מגנט", "مغناطيس", "مجنط"},
         {"פיירוז מגנטים", "مغناطيسات", "مجنطيم"},
         {"פיירוז במגנטים", "مغناطيسات", "مجنطيم"},
         {"פיירוז המגנטים", "مغناطيسات", "مجنطيم"},
         {"fairuz magnet photo", "صورة مغناطيس",
          "ماجنيت"},
         {"fairuz magnets photo", "صورة مغناطيسات",
          "ماجنيتس"},
         {"פיירוז תמונת מגנט", "صورة مغناطيس",
          "مجنط"},
         {"פיירוז תמונת מגנטים", "صورة مغناطيسات",
          "مجنطيم"},
         {"fairuz magnet design", "تصميم المغناطيس",
          "ماجنيت"},
         {"fairuz magnets design", "تصميم المغناطيسات",
          "ماجنيتس"},
         {"פיירוז עיצוב מגנט", "تصميم المغناطيس",
          "مجنط"},
         {"פיירוז עיצוב מגנטים", "تصميم المغناطيسات",
          "مجنطيم"}};
        for (String[] e : intent) {
            String got = Net.magnetQueryToArabic(
             e[0], Logic.queryToArabic(e[0]));
            ok(got.contains(e[1]),
             "magnet intent " + e[0] + " -> " + got);
            ok(!got.contains(e[2]),
             "magnet intent no fake " + e[0]
             + " -> " + got);
            String fam = Net.familyQueryToArabic(
             e[0], Logic.queryToArabic(e[0]));
            ok(fam.contains(e[1]) && !fam.contains(e[2]),
             "magnet family intent " + e[0]
             + " -> " + fam);
        }
        ok(Net.magnetQueryToArabic("فيروز مغناطيس",
         Logic.queryToArabic("فيروز مغناطيس"))
         .contains("مغناطيس"),
         "magnet intent arabic kept");
        ok(Net.magnetQueryToArabic("فيروز مغناطيسات",
         Logic.queryToArabic("فيروز مغناطيسات"))
         .contains("مغناطيسات"),
         "magnet intent arabic plural kept");
        // שתי משפחות בכוונה אחת, כולל איפור/מטרייה,
        // בלי למחוק صورة של משפחה אחרת
        String twoFam = Net.familyQueryToArabic(
         "fairuz umbrella magnet",
         Logic.queryToArabic("fairuz umbrella magnet"));
        ok(twoFam.contains("مظلة")
         && twoFam.contains("مغناطيس"),
         "magnet intent two families " + twoFam);
        String twoFamHe = Net.familyQueryToArabic(
         "פיירוז חולייה מגנטים",
         Logic.queryToArabic("פיירוז חולייה מגנטים"));
        ok(twoFamHe.contains("سلسلة")
         && twoFamHe.contains("مغناطيسات"),
         "magnet intent two families he " + twoFamHe);
        String photoOther = Net.familyQueryToArabic(
         "fairuz chain photo magnet",
         Logic.queryToArabic(
          "fairuz chain photo magnet"));
        ok(photoOther.contains("صورة سلسلة")
         && photoOther.contains("مغناطيس"),
         "magnet intent chain photo kept "
         + photoOther);
        String photoOther2 = Net.familyQueryToArabic(
         "fairuz magnet photo chain",
         Logic.queryToArabic(
          "fairuz magnet photo chain"));
        ok(photoOther2.contains("صورة مغناطيس")
         && photoOther2.contains("سلسلة"),
         "magnet intent magnet photo kept "
         + photoOther2);
        // תואר אינו כוונת מגנטים, ומשקפי־שמש אינם
        // מגנטים בכוונה
        ok(!Net.familyQueryToArabic(
         "fairuz magnetic",
         Logic.queryToArabic("fairuz magnetic"))
         .contains("مغناطيس"),
         "magnet intent magnetic no magnet");
        String sunGl = Net.familyQueryToArabic(
         "fairuz sunglasses",
         Logic.queryToArabic("fairuz sunglasses"));
        ok(sunGl.contains("نظارات شمسية"),
         "magnet intent sunglasses kept " + sunGl);

        // עוברים: שיר אמיתי, פריד חכאית גרמי, אקפלה,
        // שמע־בלבד, radio edit, קרדיט־עיצוב, מילה־בשיר
        String[] keep = {"فيروز نسم علينا الهوى",
         "فيروز نسم علينا الهوى بدون موسيقى",
         "فيروز صوت فقط", "Fairuz radio edit",
         "Fairuz a cappella", "פיירוז אקפלה",
         "فيروز نسم علينا الهوى تصميم المغناطيس",
         "Fairuz magnet design",
         "Fairuz magnets design",
         "פיירוז עיצוב מגנטים", "פיירוז עיצוב מגנט",
         "فيروز مغناطيسي", "فيروز جاذبية مغناطيسية",
         "فيروز مجال مغناطيسي",
         "Fairuz magnetic", "Fairuz magnetism",
         "פיירוז מגנטי", "פיירוז מגנטית",
         "فيروز بدون مكياج", "Fairuz without makeup",
         "פיירוז בלי איפור", "فيروز تحت المظلة",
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
            ok(!Net.magnetNoiseHit(k, "פיירוז"),
             "magnet keep noise " + k);
            eq(gate(k, "فيروز", "פיירוז"),
             Arrays.asList(k),
             "magnet keep gate " + k);
        }
        eq(gate("فريد الأطرش حكاية غرامي",
         "فريد الأطرش", "פריד אל־אטרש"),
         Arrays.asList("فريد الأطرش حكاية غرامي"),
         "magnet farid gate kept");
        eq(Net.magnetCleanSuggestions(Arrays.asList(
         "Fairuz magnet design",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("Fairuz magnet design",
          "فيروز نسم علينا الهوى"),
         "magnet credit suggestion kept");

        // מילה־בשיר בשאילתה לא מצילה מגנט מסחרי,
        // וצורה חשופה כן בקשה מפורשת
        eq(gateExplicit("فيروز مغناطيس",
         "فيروز مغناطيسي"),
         Collections.emptyList(),
         "magnet song query no rescue ar");
        eq(gateExplicit("Fairuz magnet",
         "fairuz magnetic"),
         Collections.emptyList(),
         "magnet song query no rescue latin");
        eq(gateExplicit("פיירוז מגנטים",
         "פיירוז מגנטי"),
         Collections.emptyList(),
         "magnet song query no rescue he");
        ok(!Net.magnetExplicitQuery("فيروز مغناطيسي"),
         "magnet adjective not explicit ar");
        ok(!Net.magnetExplicitQuery("fairuz magnetic"),
         "magnet magnetic not explicit");
        ok(!Net.magnetExplicitQuery("פיירוז מגנטי"),
         "magnet adjective not explicit he");
        ok(Net.magnetExplicitQuery("فيروز مغناطيس"),
         "magnet bare ar explicit");
        ok(Net.magnetExplicitQuery("فيروز مغناطيسات"),
         "magnet bare ar plural explicit");
        ok(Net.magnetExplicitQuery("פיירוז מגנטים"),
         "magnet bare he explicit");
        ok(Net.magnetExplicitQuery("פיירוז במגנטים"),
         "magnet prefixed he explicit");
        ok(Net.magnetExplicitQuery("fairuz magnet"),
         "magnet bare latin explicit");
        ok(Net.magnetExplicitQuery("fairuz magnets"),
         "magnet bare latin plural explicit");

        // מגנטים אינם גרסה קצרה, גם מגנט קצר כחפץ
        String[] notShort = {"Fairuz magnet",
         "Fairuz magnets", "Fairuz short magnet",
         "Fairuz short magnets",
         "فيروز مغناطيس", "فيروز مغناطيس قصير",
         "فيروز مغناطيسات قصيرة",
         "פיירוז מגנט", "פיירוז מגנט קצר",
         "פיירוז מגנטים קצרים"};
        for (String t : notShort) {
            ok(!Logic.hasShortVersionMarker(song(t)),
             "magnet not short marker " + t);
        }
        ok(!Logic.wantsShortVersionQuery("fairuz magnet"),
         "magnet not short query");
        ok(!Logic.wantsShortVersionQuery("פיירוז מגנטים"),
         "magnet not short query he");
        return count;
    }
}
