package com.shirarabic.app;
import java.util.*;
// Search tests 60.2 (search only, no version bump):
// candle stand + lamp (مصباح/مصابيح/فانوس/فوانيس/
// صورة مصباح/قاعدة الشموع, lamp/lamps/table lamp/
// lantern/lamp photo/candle stand/candle holder
// stand, מנורה/מנורות/במנורה/המנורות/מנורת
// שולחן/תמונת מנורה/מעמד נרות/מעמד לנרות) on
// the singer's name, closed uniformly in Net
// (gate/suggestions/albums/artist page) in every
// script, as a family separate from all 21
// previous families up to candlesticks: a lamp/
// stand request does not rescue candles/
// candlesticks/magnets/makeup/umbrella/jewelry/
// perfume etc. or vice versa, and a request for
// two families keeps both. حامل الشموع stays
// candlesticks as a title, but an explicit stand
// request keeps it without rescuing شمعدان.
// Song words stay: نور المصباح/مصباح علاء الدين/
// مصباح الزيت/lamp light/אור המנורה/מנורת שמן,
// مصباحي/فانوسها/كالمصباح/מנורתי; bare مصباح/
// lamp/מנורה are the commercial forms.
public final class Test602Search {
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
        for (Song s : Net.lampArabicOnly(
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
        // מנורה/מעמד־נרות על שם הזמר נדחים בכל
        // כתב, כולל תחיליות מחוברות, סמיכות مصباح
        // فيروز/مصباح طاولة/מנורת שולחן וצורת
        // صورة مصباح/תמונת מנורה
        String[] noise = {"فيروز مصباح",
         "فيروز المصباح", "مصباح فيروز",
         "فيروز مصابيح", "فيروز المصابيح",
         "فيروز فانوس", "فيروز الفانوس",
         "فيروز فوانيس", "فيروز الفوانيس",
         "فيروز صورة مصباح", "فيروز صور مصباح",
         "فيروز صورة المصباح",
         "فيروز صورة مصابيح",
         "فيروز صورة فانوس", "فيروز صورة فوانيس",
         "فيروز بالمصباح", "فيروز والمصابيح",
         "فيروز للمصباح", "فيروز بالفانوس",
         "فيروز مصباح طاولة", "فيروز فانوس رمضان",
         "فيروز مصابيح الشارع",
         "فيروز قاعدة الشموع", "فيروز قواعد الشموع",
         "فيروز صورة قاعدة الشموع",
         "Fairuz lamp", "Fairuz lamps",
         "Fairuz table lamp", "Fairuz table lamps",
         "Fairuz lantern", "Fairuz lanterns",
         "Fairuz lamp photo", "Fairuz lamps photo",
         "Fairuz table lamp photo",
         "Fairuz candle stand",
         "Fairuz candle stands",
         "Fairuz candle holder stand",
         "Fairuz candle holder stands",
         "Fairuz candle stand photo",
         "Fairuz silver lamps",
         "פיירוז מנורה", "פיירוז מנורות",
         "פיירוז במנורה", "פיירוז המנורות",
         "פיירוז למנורה", "פיירוז והמנורות",
         "פיירוז ובהמנורות", "פיירוז מנורת שולחן",
         "פיירוז מנורת לילה", "פיירוז מנורת חנוכה",
         "פיירוז תמונת מנורה", "פיירוז תמונות מנורות",
         "פיירוז תמונת המנורות",
         "פיירוז מעמד נרות", "פיירוז מעמד לנרות",
         "פיירוז במעמד נרות", "פיירוז מעמדי נרות",
         "פיירוז תמונת מעמד נרות"};
        for (String t : noise) {
            ok(Net.lampNoiseHit(t, "פיירוז"),
             "602 lamp noise " + t);
            ok(Net.lampPlaylistNoise(t, "פיירוז"),
             "602 lamp album " + t);
            eq(gate(t, "فيروز", "פיירוז"),
             Collections.emptyList(),
             "602 lamp gate " + t);
        }
        eq(Net.lampCleanSuggestions(Arrays.asList(
         "فيروز مصباح", "Fairuz lamps",
         "פיירוז מנורות", "פיירוז מעמד נרות",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("فيروز نسم علينا الهوى"),
         "602 lamp suggestions");
        ok(Net.lampAwareScore(
         song("Fairuz lamp"),
         "فيروز", "פיירוז") == -100,
         "602 lamp score noise");
        ok(Net.lampAwareScore(
         song("Fairuz lamp"),
         "فيروز مصباح", "fairuz lamp") != -100,
         "602 lamp score explicit kept");
        ok(!Net.lampPlaylistBelongs(
         "ألبوم فيروز مصباح", "", "فيروز", "פיירוז",
         false), "602 lamp artist album ar");
        ok(!Net.lampPlaylistBelongs(
         "אלבום פיירוז מנורות", "", "فيروز", "פיירוז",
         false), "602 lamp artist album he");
        ok(!Net.lampPlaylistBelongs(
         "Fairuz lamp album", "", "فيروز",
         "פיירוז", false),
         "602 lamp artist album latin");
        ok(!Net.lampPlaylistBelongs(
         "ألبום فيروز صورة مصباح", "", "فيروز",
         "פיירוז", false),
         "602 lamp artist album photo");
        ok(!Net.lampPlaylistBelongs(
         "אלבום פיירוז מעמד נרות", "", "فيروز",
         "פיירוז", false),
         "602 lamp artist album stand");
        ok(Net.lampPlaylistBelongs(
         "ألبوم فيروز مصباح", "", "فيروز", "פיירוז",
         true),
         "602 lamp artist album explicit kept");
        ok(Net.lampPlaylistBelongs(
         "אלבום פיירוז מנורות", "", "فيروز", "פיירוז",
         true),
         "602 lamp artist album he explicit kept");
        ok(Net.lampPlaylistBelongs(
         "ألبوم فيروز نسم علينا الهوى", "", "فيروز",
         "פיירוז", false),
         "602 lamp artist album real kept");
        ok(Net.lampPlaylistBelongs(
         "ألبوم فيروز نسم تصميم المصباح", "",
         "فيروز", "פיירוז", false),
         "602 lamp artist album credit kept");
        ok(Net.lampPlaylistBelongs(
         "אלבום פיירוז נסם עיצוב מנורות", "",
         "فيروز", "פיירוז", false),
         "602 lamp artist album he credit kept");
        ok(!Net.lampPlaylistNoise(
         "ألبوم فيروز نسم تصميم المصباح", "فيروز"),
         "602 lamp album credit not noise");
        ok(Net.lampPlaylistNoise(
         "ألبوم فيروز حامل الشموع", "פיירוז מנורה"),
         "602 holder album lamp alone not rescue");
        ok(!Net.lampPlaylistNoise(
         "ألبوم فيروز حامل الشموع", "פיירוז מעמד נרות"),
         "602 holder album stand explicit kept");

        // בקשה מפורשת בכל כתב נשמרת בין־כתבית,
        // בין יחיד לרבים ובין חלקי המשפחה, כולל
        // حامل الشموع בבקשת מעמד מפורשת
        String[][] explicit = {
         {"فيروز مصباح", "fairuz lamp"},
         {"Fairuz lamps", "פיירוז מנורות"},
         {"פיירוז מנורה", "فيروز مصباح"},
         {"فيروز مصابيح", "פיירוז במנורות"},
         {"فيروز صورة مصباح", "fairuz lamp"},
         {"Fairuz lamp photo", "פיירוז תמונות מנורות"},
         {"פיירוז במנורה", "fairuz lamps"},
         {"مصباح فيروز", "fairuz lamp"},
         {"פיירוז המנורות", "fairuz lamp"},
         {"Fairuz lamp", "פיירוז מנורות"},
         {"فيروز مصباح", "fairuz lamps"},
         {"פיירוז מנורות", "فيروز مصباح"},
         {"فيروز فانوس", "fairuz lamp"},
         {"Fairuz lanterns", "פיירוז מנורה"},
         {"פיירוז מעמד נרות", "fairuz candle stand"},
         {"Fairuz candle holder stand",
          "פיירוז מעמד לנרות"},
         {"فيروز قاعدة الشموع", "פיירוז מעמד נרות"},
         {"فيروز حامل الشموع", "פיירוז מעמד נרות"},
         {"فيروز حامل الشموع", "fairuz candle stand"},
         {"Fairuz candle stand", "fairuz lamp"},
         {"פיירוז מנורה", "fairuz candle stand"},
         {"Fairuz table lamp", "פיירוז מנורת שולחן"},
         {"פיירוז מנורת שולחן", "fairuz lamp"}};
        for (String[] e : explicit) {
            ok(!Net.lampNoiseHit(e[0], e[1]),
             "602 lamp explicit noise " + e[0]
             + " <- " + e[1]);
            eq(gateExplicit(e[0], e[1]),
             Arrays.asList(e[0]),
             "602 lamp explicit gate " + e[0]
             + " <- " + e[1]);
        }
        eq(Net.lampCleanSuggestions(Arrays.asList(
         "فيروز صورة مصباح", "فيروز نسم علينا الهوى"),
         "fairuz lamp"),
         Arrays.asList("فيروز صورة مصباح",
          "فيروز نسم علينا الهوى"),
         "602 lamp explicit suggestions kept");
        eq(Net.lampCleanSuggestions(Arrays.asList(
         "فيروز حامل الشموع", "فيروز نسم علينا الهوى"),
         "פיירוז מעמד נרות"),
         Arrays.asList("فيروز حامل الشموع",
          "فيروز نسم علينا الهوى"),
         "602 lamp stand holder suggestions kept");
        // הצעות כשהקורא שלח רק שאילתה מומרת ישנה
        // (lamp→لامب, מנורה→منورة, במנורה→بمنورة,
        // candle stand→شمعة ستاند, מעמד נרות→معمد
        // شموع); צירוף־שיר מומר (لامب ليغت/منورت
        // شمن) אינו מציל מנורה
        String[][] converted = {
         {"فيروز مصباح", "فيروز لامب"},
         {"Fairuz lamps", "فيروز لامبس"},
         {"فيروز مصابيح", "فيروز منوروت"},
         {"פיירוז מנורות", "فيروز بمنورة"},
         {"Fairuz lamp", "فيروز منورة"},
         {"فيروز صورة مصباح", "فيروز لامب"},
         {"Fairuz candle stand", "فيروز شمعة ستاند"},
         {"פיירוז מעמד נרות", "فيروز معمد شموع"},
         {"فيروز حامل الشموع", "فيروز معمد شموع"}};
        for (String[] e : converted) {
            eq(Net.lampCleanSuggestions(
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"),
             "602 lamp converted sugg " + e[0]
             + " <- " + e[1]);
        }
        String[][] convertedSong = {
         {"فيروز مصباح", "فيروز لامب ليغت"},
         {"Fairuz lamp", "فيروز منورت شمن"},
         {"פיירוז מנורות", "فيروز نور المصباح"},
         {"Fairuz candle stand", "فيروز نور المصباح"}};
        for (String[] e : convertedSong) {
            eq(Net.lampCleanSuggestions(
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList("فيروز نسم علينا الهوى"),
             "602 lamp converted song sugg "
             + e[0] + " <- " + e[1]);
        }
        ok(!Net.lampPlaylistNoise(
         "ألبوم فيروز صورة مصباح",
         "fairuz lamp"),
         "602 lamp explicit album kept");
        // בקשה מפורשת לשתי משפחות שומרת את
        // שתיהן, כולל נרות/פמוטים/מגנטים/איפור/
        // מטרייה/سلسلة/مجوهرات וחלקי־התכשיטים,
        // וגם לבושם/אופנה
        String[] otherFamily = {"candle", "candles",
         "candlestick", "candlesticks",
         "magnet", "magnets", "makeup", "lipstick",
         "umbrella", "parasol",
         "chain", "jewelry", "earrings", "necklace",
         "bracelet", "ring", "wallets", "ties",
         "belts", "socks", "gloves", "scarf", "coat",
         "pants", "dress", "shirt", "hat", "watch",
         "handbag", "shoes"};
        for (String f : otherFamily) {
            String q = "fairuz lamp " + f;
            eq(gate("Fairuz lamp " + f,
             Net.familyQueryToArabic(q,
              Logic.queryToArabic(q)), q),
             Arrays.asList("Fairuz lamp " + f),
             "602 lamp+" + f
             + " explicit both kept");
        }
        eq(gateExplicit("פיירוז מנורה נרות",
         "פיירוז מנורה נרות"),
         Arrays.asList("פיירוז מנורה נרות"),
         "602 lamp+candle he explicit both kept");
        eq(gateExplicit("פיירוז מנורה איפור",
         "פיירוז מנורה איפור"),
         Arrays.asList("פיירוז מנורה איפור"),
         "602 lamp+makeup he explicit both kept");
        eq(gateExplicit("פיירוז מעמד נרות פמוטים",
         "פיירוז מעמד נרות פמוטים"),
         Arrays.asList("פיירוז מעמד נרות פמוטים"),
         "602 stand+candlestick he explicit both kept");
        eq(gateExplicit("Fairuz lamp candles",
         "fairuz lamp candles"),
         Arrays.asList("Fairuz lamp candles"),
         "602 lamp+candles explicit both kept");
        eq(gateExplicit("Fairuz candle stand candles",
         "fairuz candle stand candles"),
         Arrays.asList("Fairuz candle stand candles"),
         "602 stand+candles explicit both kept");
        eq(gateExplicit("Fairuz lamp perfume",
         "fairuz lamp perfume"),
         Arrays.asList("Fairuz lamp perfume"),
         "602 lamp+perfume explicit both kept");
        eq(gateExplicit("Fairuz lamp fashion",
         "fairuz lamp fashion"),
         Arrays.asList("Fairuz lamp fashion"),
         "602 lamp+fashion explicit both kept");

        // לא מצילה רעש אחר ולהפך, כולל נרות/
        // פמוטים/מגנטים/איפור/בושם/אופנה/
        // תכשיטים/משקפי־שמש וכל המשפחות,
        // אחים ומילות־שיר; מנורה בלבד לא מצילה
        // حامل الشموع ומעמד לא מציל شمعدان
        String[][] other = {
         {"فيروز شمعة", "fairuz lamp"},
         {"Fairuz lamp", "fairuz candle"},
         {"פיירוז נרות", "פיירוז מנורות"},
         {"פיירוז מנורות", "פיירוז נרות"},
         {"فيروز شمعدان", "fairuz lamp"},
         {"Fairuz lamp", "fairuz candlestick"},
         {"פיירוז פמוטים", "פיירוז מנורה"},
         {"פיירוז מנורה", "פיירוז פמוטים"},
         {"فيروز شمعدان", "פיירוז מעמד נרות"},
         {"Fairuz candle stand", "fairuz candlestick"},
         {"פיירוז פמוטים", "פיירוז מעמד נרות"},
         {"פיירוז מעמד נרות", "פיירוז פמוטים"},
         {"فيروز شمعة", "fairuz candle stand"},
         {"Fairuz candle stand", "fairuz candles"},
         {"פיירוז נרות", "פיירוז מעמד נרות"},
         {"פיירוז מעמד נרות", "פיירוז נרות"},
         {"فيروز حامل الشموع", "fairuz lamp"},
         {"فيروز حامل الشموع", "פיירוז מנורה"},
         {"فيروز مغناطيس", "fairuz lamp"},
         {"Fairuz lamp", "fairuz magnet"},
         {"פיירוז מגנטים", "פיירוז מנורות"},
         {"פיירוז מנורות", "פיירוז מגנטים"},
         {"فيروز مكياج", "fairuz lamp"},
         {"Fairuz lamp", "fairuz makeup"},
         {"فيروز عطر", "fairuz lamp"},
         {"Fairuz lamp", "fairuz perfume"},
         {"فيروز أزياء", "fairuz lamps"},
         {"Fairuz lamps", "fairuz fashion"},
         {"פיירוז בושם", "פיירוז מנורות"},
         {"פיירוז מנורות", "פיירוז אופנה"},
         {"פיירוז איפור", "פיירוז מנורה"},
         {"فيروز نظارات شمسية", "fairuz lamp"},
         {"Fairuz lamp", "fairuz sunglasses"},
         {"פיירוז משקפי שמש", "פיירוז מנורות"},
         {"فيروز ملصقات", "fairuz lamp"},
         {"Fairuz lamp", "fairuz sticker"},
         {"Fairuz wallpaper", "fairuz lamps"},
         {"Fairuz lamps", "fairuz wallpaper"},
         {"فيروز صور", "fairuz lamp"},
         {"Fairuz lamp", "fairuz photos"},
         {"فيروز صورة مصباح", "فيروز صور"},
         {"Fairuz design", "fairuz lamp design"},
         {"فيروز تصميم", "فيروز تصميم المصباح"},
         {"פיירוז עיצוב", "פיירוז עיצוב מנורות"},
         {"فيروز مصباح مقابلة", "fairuz lamp"},
         {"Fairuz lamp", "fairuz interview"},
         {"فيروز مصباح ملصقات", "fairuz lamp"},
         {"فيروز مظلة", "fairuz lamp"},
         {"Fairuz lamp", "fairuz umbrella"},
         {"فيروز سلسلة", "fairuz lamp"},
         {"Fairuz lamp", "fairuz chain"},
         {"فيروز مجوهرات", "fairuz lamps"},
         {"Fairuz lamps", "fairuz jewelry"},
         {"فيروز أقراط", "fairuz lamp"},
         {"Fairuz lamp", "fairuz earrings"},
         {"فيروز أحذية", "fairuz lamp"},
         {"Fairuz lamp", "fairuz shoes"},
         {"فيروز حقائب", "fairuz lamps"},
         {"Fairuz lamps", "fairuz handbag"},
         {"فيروز ساعات", "fairuz lamp"},
         {"Fairuz lamp", "fairuz watch"},
         {"فيروز قبعات", "fairuz lamps"},
         {"Fairuz lamps", "fairuz hat"},
         {"فيروز قميص", "fairuz lamp"},
         {"Fairuz lamp", "fairuz shirt"},
         {"فيروز فستان", "fairuz lamps"},
         {"Fairuz lamps", "fairuz dress"},
         {"فيروز بناطيل", "fairuz lamp"},
         {"Fairuz lamp", "fairuz pants"},
         {"فيروز معاطف", "fairuz lamps"},
         {"Fairuz lamps", "fairuz coat"},
         {"فيروز أوشحة", "fairuz lamp"},
         {"Fairuz lamp", "fairuz scarf"},
         {"فيروز قفازات", "fairuz lamps"},
         {"Fairuz lamps", "fairuz gloves"},
         {"فيروز جوارب", "fairuz lamp"},
         {"Fairuz lamp", "fairuz socks"},
         {"فيروز أحزمة", "fairuz lamps"},
         {"Fairuz lamps", "fairuz belts"},
         {"فيروز ربطات عنق", "fairuz lamp"},
         {"Fairuz lamp", "fairuz ties"},
         {"فيروز محافظ", "fairuz lamps"},
         {"Fairuz lamps", "fairuz wallets"},
         {"פיירוז נעליים", "פיירוז מנורות"},
         {"פיירוז מנורות", "פיירוז תיקים"},
         {"פיירוז מנורות", "פיירוז שעונים"},
         {"פיירוז מנורה", "פיירוז כובעים"},
         {"פיירוז חולצות", "פיירוז מנורה"},
         {"פיירוז מנורה", "פיירוז שמלות"},
         {"פיירוז מכנסיים", "פיירוז מנורות"},
         {"פיירוז מנורות", "פיירוז מעילים"},
         {"פיירוז צעיפים", "פיירוז מנורה"},
         {"פיירוז מנורה", "פיירוז כפפות"},
         {"פיירוז גרביים", "פיירוז מנורות"},
         {"פיירוז מנורות", "פיירוז חגורות"},
         {"פיירוז עניבות", "פיירוז מנורה"},
         {"פיירוז מנורה", "פיירוז ארנקים"},
         {"פיירוז מטרייה", "פיירוז מנורות"},
         {"פיירוז מנורות", "פיירוז תכשיטים"},
         {"פיירוז חולייה", "פיירוז מנורה"},
         {"פיירוז איפור", "פיירוז מנורות"}};
        for (String[] e : other) {
            eq(gateExplicit(e[0], e[1]),
             Collections.emptyList(),
             "602 lamp other gate " + e[0]
             + " <- " + e[1]);
            eq(Net.lampCleanSuggestions(
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList("فيروز نسم علينا الهوى"),
             "602 lamp other sugg " + e[0]
             + " <- " + e[1]);
        }

        // כוונות בלי ערבית מזויפת, לכל צורה בנפרד
        String[][] intent = {
         {"fairuz lamp", "مصباح", "لامب"},
         {"fairuz lamps", "مصابيح", "لامبس"},
         {"fairuz table lamp", "مصباح طاولة",
          "تابلي"},
         {"fairuz table lamps", "مصابيح طاولة",
          "تابلي"},
         {"fairuz lantern", "فانوس", "لانتيرن"},
         {"fairuz lanterns", "فوانيس", "لانتيرنس"},
         {"fairuz candle stand", "قاعدة الشموع",
          "ستاند"},
         {"fairuz candle holder stand",
          "قاعدة الشموع", "ستاند"},
         {"פיירוז מנורה", "مصباح", "منورة"},
         {"פיירוז מנורות", "مصابيح", "منوروت"},
         {"פיירוז במנורה", "مصباح", "منورة"},
         {"פיירוז המנורות", "مصابيح", "منوروت"},
         {"פיירוז מעמד נרות", "قاعدة الشموع",
          "معمد"},
         {"פיירוז מעמד לנרות", "قاعدة الشموع",
          "معمد"},
         {"fairuz lamp photo", "صورة مصباح",
          "لامب"},
         {"fairuz lamps photo", "صورة مصابيح",
          "لامبس"},
         {"פיירוז תמונת מנורה", "صورة مصباح",
          "منورة"},
         {"פיירוז תמונת מנורות", "صورة مصابيح",
          "منوروت"},
         {"fairuz lamp design", "تصميم المصباح",
          "لامب"},
         {"fairuz lamps design", "تصميم المصابيح",
          "لامبس"},
         {"פיירוז עיצוב מנורה", "تصميم المصباح",
          "منورة"},
         {"פיירוז עיצוב מנורות", "تصميم المصابيح",
          "منوروت"},
         {"fairuz candle stand photo",
          "صورة قاعدة الشموع", "ستاند"},
         {"פיירוז תמונת מעמד נרות",
          "صورة قاعدة الشموع", "معمد"}};
        for (String[] e : intent) {
            String got = Net.lampQueryToArabic(
             e[0], Logic.queryToArabic(e[0]));
            ok(got.contains(e[1]),
             "602 lamp intent " + e[0]
             + " -> " + got);
            ok(!got.contains(e[2]),
             "602 lamp intent no fake " + e[0]
             + " -> " + got);
            String fam = Net.familyQueryToArabic(
             e[0], Logic.queryToArabic(e[0]));
            ok(fam.contains(e[1]) && !fam.contains(e[2]),
             "602 lamp family intent " + e[0]
             + " -> " + fam);
        }
        ok(Net.lampQueryToArabic("فيروز مصباح",
         Logic.queryToArabic("فيروز مصباح"))
         .contains("مصباح"),
         "602 lamp intent arabic kept");
        ok(Net.lampQueryToArabic(
         "فيروز مصابيح",
         Logic.queryToArabic("فيروز مصابيح"))
         .contains("مصابيح"),
         "602 lamp intent arabic plural kept");
        ok(Net.lampQueryToArabic("فيروز فانوس",
         Logic.queryToArabic("فيروز فانوس"))
         .contains("فانوس"),
         "602 lamp intent fanus kept");
        String holderAr = Net.familyQueryToArabic(
         "فيروز حامل الشموع",
         Logic.queryToArabic("فيروز حامل الشموع"));
        ok(holderAr.contains("شمعدان")
         && !holderAr.contains("شموع"),
         "602 lamp intent holder stays candlestick "
         + holderAr);
        // שתי משפחות בכוונה אחת, כולל נרות/חולייה,
        // בלי למחוק صورة של משפחה אחרת
        String twoFam = Net.familyQueryToArabic(
         "fairuz lamp candles",
         Logic.queryToArabic("fairuz lamp candles"));
        ok(twoFam.contains("مصباح")
         && twoFam.contains("شموع"),
         "602 lamp intent two families "
         + twoFam);
        String twoFamHe = Net.familyQueryToArabic(
         "פיירוז חולייה מנורות",
         Logic.queryToArabic("פיירוז חולייה מנורות"));
        ok(twoFamHe.contains("سلسلة")
         && twoFamHe.contains("مصابيح"),
         "602 lamp intent two families he "
         + twoFamHe);
        String photoOther = Net.familyQueryToArabic(
         "fairuz chain photo lamp",
         Logic.queryToArabic(
          "fairuz chain photo lamp"));
        ok(photoOther.contains("صورة سلسلة")
         && photoOther.contains("مصباح"),
         "602 lamp intent chain photo kept "
         + photoOther);
        String photoOther2 = Net.familyQueryToArabic(
         "fairuz lamp photo chain",
         Logic.queryToArabic(
          "fairuz lamp photo chain"));
        ok(photoOther2.contains("صورة مصباح")
         && photoOther2.contains("سلسلة"),
         "602 lamp intent lamp photo kept "
         + photoOther2);
        // צירוף־שיר אינו כוונת מנורה מסחרית,
        // ומשקפי־שמש אינם מנורה בכוונה
        String songAr = Net.familyQueryToArabic(
         "fairuz lamp light",
         Logic.queryToArabic("fairuz lamp light"));
        ok(songAr.contains("نور المصباح"),
         "602 lamp intent song kept " + songAr);
        String songHe = Net.familyQueryToArabic(
         "פיירוז אור המנורה",
         Logic.queryToArabic("פיירוז אור המנורה"));
        ok(songHe.contains("ضوء المصباح"),
         "602 lamp intent song he kept " + songHe);
        String oilHe = Net.familyQueryToArabic(
         "פיירוז מנורת שמן",
         Logic.queryToArabic("פיירוז מנורת שמן"));
        ok(oilHe.contains("مصباح الزيت"),
         "602 lamp intent oil kept " + oilHe);
        String sunGl = Net.familyQueryToArabic(
         "fairuz sunglasses",
         Logic.queryToArabic("fairuz sunglasses"));
        ok(sunGl.contains("نظارات شمسية"),
         "602 lamp intent sunglasses kept "
         + sunGl);

        // עוברים: שיר אמיתי, פריד חכאית גרמי,
        // אקפלה, שמע־בלבד, radio edit, קרדיט־עיצוב,
        // מילה־בשיר
        String[] keep = {"فيروز نسم علينا الهوى",
         "فيروز نسم علينا الهوى بدون موسيقى",
         "فيروز صوت فقط", "Fairuz radio edit",
         "Fairuz a cappella", "פיירוז אקפלה",
         "فيروز نسم علينا الهوى تصميم المصباح",
         "Fairuz lamp design",
         "Fairuz lamps design",
         "פיירוז עיצוב מנורות", "פיירוז עיצוב מנורה",
         "فيروز نور المصباح", "فيروز ضوء المصباح",
         "فيروز مصباح علاء الدين",
         "فيروز مصباح الزيت",
         "Fairuz lamp light", "Fairuz lamplight",
         "פיירוז אור המנורה", "פיירוז לאור המנורה",
         "פיירוז מנורת שמן",
         "فيروز مصباحي", "فيروز فانوسها",
         "فيروز كالمصباح", "פיירוז מנורתי",
         "فيروز ضوء الشمعة", "Fairuz candlelight",
         "פיירוז לאור הנרות",
         "فيروز صانع الشمعدان",
         "Fairuz candlestick maker",
         "פיירוז יצרן פמוטים",
         "فيروز بدون مكياج", "Fairuz without makeup",
         "פיירוז בלי איפור", "فيروز تحت المظلة",
         "فيروز مغناطيسي", "Fairuz magnetic",
         "פיירוז מגנטי",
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
            ok(!Net.lampNoiseHit(k, "פיירוז"),
             "602 lamp keep noise " + k);
            eq(gate(k, "فيروز", "פיירוז"),
             Arrays.asList(k),
             "602 lamp keep gate " + k);
        }
        eq(gate("فريد الأطرش حكاية غرامي",
         "فريد الأطرش", "פריד אל־אטרש"),
         Arrays.asList("فريد الأطرش حكاية غرامي"),
         "602 lamp farid gate kept");
        eq(Net.lampCleanSuggestions(Arrays.asList(
         "Fairuz lamp design",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("Fairuz lamp design",
          "فيروز نسم علينا الهوى"),
         "602 lamp credit suggestion kept");
        eq(Net.lampCleanSuggestions(Arrays.asList(
         "Fairuz lamp light",
         "فيروز نسم علينا الهوى"),
         "פיירוז"),
         Arrays.asList("Fairuz lamp light",
          "فيروز نسم علينا الهوى"),
         "602 lamp song suggestion kept");

        // מילה־בשיר בשאילתה לא מצילה מנורה
        // מסחרית, אבל שיר צירוף־השיר עצמו עובר
        // בשאילתה שלו, וצורה חשופה כן בקשה
        eq(gateExplicit("فيروز مصباح",
         "فيروز نور المصباح"),
         Collections.emptyList(),
         "602 lamp song query no rescue ar");
        eq(gateExplicit("Fairuz lamp",
         "fairuz lamp light"),
         Collections.emptyList(),
         "602 lamp song query no rescue latin");
        eq(gateExplicit("פיירוז מנורות",
         "פיירוז אור המנורה"),
         Collections.emptyList(),
         "602 lamp song query no rescue he");
        eq(gateExplicit("Fairuz candle stand",
         "fairuz lamp light"),
         Collections.emptyList(),
         "602 stand song query no rescue latin");
        eq(gateExplicit("فيروز نور المصباح",
         "فيروز نور المصباح"),
         Arrays.asList("فيروز نور المصباح"),
         "602 lamp song query own song ar");
        eq(gateExplicit("Fairuz lamp light",
         "fairuz lamp light"),
         Arrays.asList("Fairuz lamp light"),
         "602 lamp song query own song latin");
        eq(gateExplicit("פיירוז אור המנורה",
         "פיירוז אור המנורה"),
         Arrays.asList("פיירוז אור המנורה"),
         "602 lamp song query own song he");
        ok(!Net.lampExplicitQuery(
         "فيروز نور المصباح"),
         "602 lamp song not explicit ar");
        ok(!Net.lampExplicitQuery(
         "fairuz lamp light"),
         "602 lamp song not explicit latin");
        ok(!Net.lampExplicitQuery(
         "פיירוז אור המנורה"),
         "602 lamp song not explicit he");
        ok(!Net.lampExplicitQuery(
         "פיירוז מנורת שמן"),
         "602 lamp oil not explicit he");
        ok(!Net.lampExplicitQuery("فيروز مصباحي"),
         "602 lamp possessive not explicit");
        ok(Net.lampExplicitQuery("فيروز مصباح"),
         "602 lamp bare ar explicit");
        ok(Net.lampExplicitQuery("فيروز مصابيح"),
         "602 lamp bare ar plural explicit");
        ok(Net.lampExplicitQuery("פיירוז מנורות"),
         "602 lamp bare he explicit");
        ok(Net.lampExplicitQuery("פיירוז במנורה"),
         "602 lamp prefixed he explicit");
        ok(Net.lampExplicitQuery("fairuz lamp"),
         "602 lamp bare latin explicit");
        ok(Net.lampExplicitQuery("fairuz lamps"),
         "602 lamp bare latin plural explicit");
        ok(Net.lampExplicitQuery(
         "fairuz candle stand"),
         "602 lamp stand explicit");
        ok(Net.lampStandExplicitQuery(
         "פיירוז מעמד נרות"),
         "602 stand he explicit");
        ok(Net.lampStandExplicitQuery(
         "فيروز حامل الشموع"),
         "602 stand holder explicit");
        ok(!Net.lampStandExplicitQuery(
         "fairuz lamp"),
         "602 lamp alone not stand explicit");
        ok(!Net.lampStandExplicitQuery(
         "פיירוז מנורה"),
         "602 lamp he alone not stand explicit");

        // מנורה/מעמד אינם גרסה קצרה, גם מנורה
        // קצרה כמוצר
        String[] notShort = {"Fairuz lamp",
         "Fairuz lamps",
         "Fairuz short lamp",
         "Fairuz short lamps",
         "Fairuz short lantern",
         "Fairuz short table lamp",
         "فيروز مصباح", "فيروز مصباح قصير",
         "فيروز مصابيح قصيرة",
         "فيروز فانوس قصير",
         "פיירוז מנורה", "פיירוז מנורה קצרה",
         "פיירוז מנורות קצרות",
         "פיירוז מעמד קצר"};
        for (String t : notShort) {
            ok(!Logic.hasShortVersionMarker(song(t)),
             "602 lamp not short marker " + t);
        }
        ok(!Logic.wantsShortVersionQuery(
         "fairuz lamp"),
         "602 lamp not short query");
        ok(!Logic.wantsShortVersionQuery("פיירוז מנורות"),
         "602 lamp not short query he");
        ok(!Logic.wantsShortVersionQuery(
         "פיירוז מעמד נרות"),
         "602 stand not short query he");
        return count;
    }
}
