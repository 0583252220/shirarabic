package com.shirarabic.app;
import java.util.*;
// Search tests 61.2 (search only, no version bump):
// beds (سرير/السرير/أسرة/الأسرة/صورة سرير,
// bed/beds/bed photo, מיטה/מיטות/המיטה/
// המיטות/במיטות/תמונת מיטה) on the singer's
// name, closed uniformly in Net (gate/
// suggestions/albums/artist page) in every
// script, as a family separate from all 31
// previous families up to chairs: a bed
// request does not rescue chair/sofa/curtain/
// mirror/window/door/lock/key/flashlight/lamp/
// candles/magnets/makeup/umbrella/perfume etc.
// or vice versa, and a request for two families
// keeps both. Song words stay: على السرير, on
// the bed, על המיטה, במיטה, and possessives
// سريره/سريري/سريرنا are not commercial beds
// and stay; bare سرير/bed/מיטה are commercial
// forms. أسرة is careful: bare فيروز أسرة/
// الأسرة is family (أُسرة), not beds
// (أَسِرّة), so a real family song is not
// killed (أغنية الأسرة/عن الأسرة/الأسرة
// العربية/أسرتي/أسرته stay too); أسرة in a
// title is beds only in a commercial phrase
// (صورة أسرة/أسرة نوم/أسرة خشبية), while an
// explicit أسرة query is a beds request and
// beds/מיטות intent searches real أسرة.
public final class Test612Search {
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
        for (Song s : Net.bedsArabicOnly(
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
        // מיטות על שם הזמר נדחות בכל כתב, כולל
        // תחיליות מחוברות, סמיכות سرير فيروز/
        // מיטות פיירוז, צורת صورة سرير/תמונת
        // מיטה ו־أسرة בצירוף מסחרי בלבד
        String[] noise = {"فيروز سرير",
         "فيروز السرير", "سرير فيروز",
         "فيروز صورة سرير", "فيروز صور سرير",
         "فيروز صورة السرير",
         "فيروز صورة أسرة",
         "فيروز صور الأسرة",
         "فيروز أسرة نوم",
         "فيروز أسرة خشبية",
         "فيروز أسرة معدنية",
         "فيروز بالسرير", "فيروز والسرير",
         "فيروز للسرير", "فيروز بسرير",
         "فيروز وبسرير",
         "فيروز سرير ذهبي",
         "فيروز سرير طبي",
         "Fairuz bed", "Fairuz beds",
         "Fairuz bed photo",
         "Fairuz beds photo",
         "Fairuz silver beds",
         "Fairuz red bed",
         "פיירוז מיטה", "פיירוז מיטות",
         "פיירוז המיטה", "פיירוז המיטות",
         "פיירוז במיטות", "פיירוז למיטות",
         "פיירוז והמיטות",
         "פיירוז ובהמיטות",
         "מיטות פיירוז",
         "פיירוז תמונת מיטה",
         "פיירוז תמונות מיטות",
         "פיירוז תמונת המיטות"};
        for (String t : noise) {
            ok(Net.bedsNoiseHit(t, "פיירוז"),
             "612 beds noise " + t);
            ok(Net.bedsPlaylistNoise(t, "פיירוז"),
             "612 beds album " + t);
            eq(gate(t, "فيروز", "פיירוז"),
             Collections.emptyList(),
             "612 beds gate " + t);
        }
        eq(Net.bedsCleanSuggestions(Arrays.asList(
         "فيروز سرير", "Fairuz beds",
         "פיירוז מיטות",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("فيروز نسم علينا الهوى"),
         "612 beds suggestions");
        ok(Net.bedsAwareScore(
         song("Fairuz bed"),
         "فيروز", "פיירוז") == -100,
         "612 beds score noise");
        ok(Net.bedsAwareScore(
         song("Fairuz bed"),
         "فيروز سرير", "fairuz bed")
         != -100,
         "612 beds score explicit kept");
        ok(!Net.bedsPlaylistBelongs(
         "ألبوم فيروز سرير", "", "فيروز", "פיירוז",
         false), "612 beds artist album ar");
        ok(!Net.bedsPlaylistBelongs(
         "אלבום פיירוז מיטות", "", "فيروز", "פיירוז",
         false), "612 beds artist album he");
        ok(!Net.bedsPlaylistBelongs(
         "Fairuz bed album", "", "فيروز",
         "פיירוז", false),
         "612 beds artist album latin");
        ok(!Net.bedsPlaylistBelongs(
         "ألبوم فيروز صورة سرير", "", "فيروز",
         "פיירוז", false),
         "612 beds artist album photo");
        ok(!Net.bedsPlaylistBelongs(
         "ألبوم فيروز صورة أسرة", "", "فيروز",
         "פיירוז", false),
         "612 beds artist album asra photo");
        ok(Net.bedsPlaylistBelongs(
         "ألبوم فيروز سرير", "", "فيروز", "פיירוז",
         true),
         "612 beds artist album explicit kept");
        ok(Net.bedsPlaylistBelongs(
         "אלבום פיירוז מיטות", "", "فيروز", "פיירוז",
         true),
         "612 beds artist album he explicit kept");
        ok(Net.bedsPlaylistBelongs(
         "ألبوم فيروز نسم علينا الهوى", "", "فيروز",
         "פיירוז", false),
         "612 beds artist album real kept");
        ok(Net.bedsPlaylistBelongs(
         "ألبوم فيروز نسم تصميم السرير", "",
         "فيروز", "פיירוז", false),
         "612 beds artist album credit kept");
        ok(Net.bedsPlaylistBelongs(
         "אלבום פיירוז נסם עיצוב מיטות", "",
         "فيروز", "פיירוז", false),
         "612 beds artist album he credit kept");
        // אלבום משפחה אמיתי לא נהרג: أسرة חשופה
        ok(Net.bedsPlaylistBelongs(
         "ألبوم فيروز الأسرة", "", "فيروز", "פיירוז",
         false),
         "612 family album asra kept");
        ok(!Net.bedsPlaylistNoise(
         "ألبوم فيروز الأسرة", "فيروز"),
         "612 family album asra not noise");
        ok(!Net.bedsPlaylistNoise(
         "ألبوم فيروز نسم تصميم السرير", "فيروز"),
         "612 beds album credit not noise");
        ok(Net.bedsPlaylistNoise(
         "ألبوم فيروز سرير", "פיירוז כיסא"),
         "612 beds album chair not rescue");
        ok(Net.bedsPlaylistNoise(
         "ألبوم فيروز سرير", "פיירוז ספה"),
         "612 beds album sofa not rescue");
        ok(Net.bedsPlaylistNoise(
         "ألبوم فيروز سرير", "פיירוז מראה"),
         "612 beds album mirror not rescue");
        ok(Net.bedsPlaylistNoise(
         "ألبوم فيروز سرير", "fairuz door lock"),
         "612 beds album door-lock not rescue");
        ok(!Net.bedsPlaylistNoise(
         "ألبوم فيروز سرير", "פיירוז מיטה"),
         "612 beds album explicit kept");
        ok(Net.bedsPlaylistNoise(
         "ألبوم فيروز كرسي", "פיירוז מיטה"),
         "612 chair album beds not rescue");
        ok(Net.bedsPlaylistNoise(
         "ألبوم فيروز كنبة", "פיירוז מיטה"),
         "612 sofa album beds not rescue");
        ok(Net.bedsPlaylistNoise(
         "ألبوم فيروز مرآة", "פיירוז מיטה"),
         "612 mirror album beds not rescue");
        ok(Net.bedsPlaylistNoise(
         "ألبوم فيروز ستارة", "fairuz bed"),
         "612 curtain album beds not rescue");
        ok(Net.bedsPlaylistNoise(
         "ألبوم فيروز شباك", "fairuz bed"),
         "612 window album beds not rescue");
        ok(Net.bedsPlaylistNoise(
         "ألبوم فيروز قفل", "fairuz bed"),
         "612 lock album beds not rescue");

        // בקשה מפורשת בכל כתב נשמרת בין־כתבית
        // ובין יחיד לרבים, כולל צורת תמונה
        // ו־أسرة מפורשת בשאילתה
        String[][] explicit = {
         {"فيروز سرير", "fairuz bed"},
         {"Fairuz beds", "פיירוז מיטות"},
         {"פיירוז מיטה", "فيروز سرير"},
         {"فيروز سرير", "פיירוז במיטות"},
         {"فيروز صورة سرير", "fairuz bed"},
         {"Fairuz bed photo",
          "פיירוז תמונות מיטות"},
         {"פיירוז במיטות", "fairuz beds"},
         {"سرير فيروز", "fairuz bed"},
         {"פיירוז המיטות", "fairuz bed"},
         {"Fairuz bed", "פיירוז מיטות"},
         {"فيروز سرير", "fairuz beds"},
         {"פיירוז מיטות", "فيروز سرير"},
         {"מיטות פיירוז", "fairuz bed"},
         {"Fairuz beds photo",
          "פיירוז תמונת מיטה"},
         {"Fairuz beds", "فيروز أسرة"},
         {"פיירוז מיטות", "فيروز الأسرة"},
         {"فيروز أسرة", "fairuz beds"},
         {"فيروز الأسرة", "פיירוז מיטות"},
         {"فيروز صورة أسرة", "fairuz beds"},
         {"Fairuz bed", "فيروز أسرة"}};
        for (String[] e : explicit) {
            ok(!Net.bedsNoiseHit(e[0], e[1]),
             "612 beds explicit noise " + e[0]
             + " <- " + e[1]);
            eq(gateExplicit(e[0], e[1]),
             Arrays.asList(e[0]),
             "612 beds explicit gate " + e[0]
             + " <- " + e[1]);
        }
        eq(Net.bedsCleanSuggestions(Arrays.asList(
         "فيروز صورة سرير", "فيروز نسم علينا الهوى"),
         "fairuz bed"),
         Arrays.asList("فيروز صورة سرير",
          "فيروز نسم علينا الهوى"),
         "612 beds explicit suggestions kept");
        eq(Net.bedsCleanSuggestions(Arrays.asList(
         "فيروز أسرة", "فيروز نسم علينا الهوى"),
         "fairuz beds"),
         Arrays.asList("فيروز أسرة",
          "فيروز نسم علينا الهوى"),
         "612 beds explicit asra sugg kept");
        // הצעות כשהקורא שלח רק שאילתה מומרת ישנה
        // (bed→בيد, beds→בيدس, מיטה→ميطة,
        // המיטה→هميطة, במיטות→بميطوت);
        // צירוף־שיר מומר אינו מציל מיטה
        String[][] converted = {
         {"فيروز سرير", "فيروز بيد"},
         {"Fairuz beds", "فيروز بيدس"},
         {"فيروز سرير", "فيروز ميطوت"},
         {"פיירוז מיטות", "فيروز بميطوت"},
         {"Fairuz bed", "فيروز هميطة"},
         {"فيروز صورة سرير", "فيروز ميطة"},
         {"Fairuz bed", "فيروز ميطة"},
         {"פיירוז מיטה", "فيروز هميطوت"},
         {"פיירוז מיטות", "فيروز لميطة"}};
        for (String[] e : converted) {
            eq(Net.bedsCleanSuggestions(
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"),
             "612 beds converted sugg " + e[0]
             + " <- " + e[1]);
        }
        String[][] convertedSong = {
         {"فيروز سرير", "فيروز على بيد"},
         {"Fairuz bed", "فيروز على السرير"},
         {"פיירוז מיטות", "פיירוז על המיטה"},
         {"Fairuz bed", "فيروز على هميطة"},
         {"Fairuz bed", "פיירוז שיר המיטה"},
         {"Fairuz bed", "فيروز أغنية الأسرة"},
         {"Fairuz bed", "فيروز سريره"},
         {"Fairuz bed", "فيروز أسرتي"}};
        for (String[] e : convertedSong) {
            eq(Net.bedsCleanSuggestions(
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList("فيروز نسم علينا الهوى"),
             "612 beds converted song sugg "
             + e[0] + " <- " + e[1]);
        }
        ok(!Net.bedsPlaylistNoise(
         "ألبوم فيروز صورة سرير",
         "fairuz bed"),
         "612 beds explicit album kept");
        // בקשה מפורשת לשתי משפחות שומרת את
        // שתיהן, כולל כיסאות/ספות/וילונות/מראה/
        // חלון/דלת/מנעול/מפתח/מחזיק־מפתחות/
        // חולייה/טבעת/תכשיטים/פנס/מנורה/נרות/
        // פמוטים/מגנטים/איפור/מטרייה וכל
        // חלקי־הלבוש, וגם לבושם/אופנה
        String[] otherFamily = {"chair", "chairs",
         "sofa", "sofas",
         "couch", "curtain", "curtains",
         "mirror", "window",
         "door", "lock", "key",
         "keychain", "chain", "ring",
         "jewelry", "earrings", "necklace",
         "bracelet", "flashlight", "torch",
         "lamp", "candle", "candlestick",
         "magnet", "makeup", "lipstick",
         "umbrella", "parasol",
         "wallets", "ties", "belts", "socks",
         "gloves", "scarf", "coat", "pants",
         "dress", "shirt", "hat", "watch",
         "handbag", "shoes"};
        for (String f : otherFamily) {
            String q = "fairuz bed " + f;
            eq(gate("Fairuz bed " + f,
             Net.familyQueryToArabic(q,
              Logic.queryToArabic(q)), q),
             Arrays.asList("Fairuz bed " + f),
             "612 beds+" + f
             + " explicit both kept");
        }
        eq(gateExplicit("פיירוז מיטה כיסא",
         "פיירוז מיטה כיסא"),
         Arrays.asList("פיירוז מיטה כיסא"),
         "612 beds+chair he explicit both kept");
        eq(gateExplicit("פיירוז כיסא מיטה",
         "פיירוז כיסא מיטה"),
         Arrays.asList("פיירוז כיסא מיטה"),
         "612 chair+bed he explicit both kept");
        eq(gateExplicit("פיירוז מיטה ספה",
         "פיירוז מיטה ספה"),
         Arrays.asList("פיירוז מיטה ספה"),
         "612 beds+sofa he explicit both kept");
        eq(gateExplicit("פיירוז ספה מיטה",
         "פיירוז ספה מיטה"),
         Arrays.asList("פיירוז ספה מיטה"),
         "612 sofa+bed he explicit both kept");
        eq(gateExplicit("פיירוז מיטה מפתח",
         "פיירוז מיטה מפתח"),
         Arrays.asList("פיירוז מיטה מפתח"),
         "612 beds+key he explicit both kept");
        eq(gateExplicit("פיירוז מיטה פנס",
         "פיירוז מיטה פנס"),
         Arrays.asList("פיירוז מיטה פנס"),
         "612 beds+flashlight he explicit both kept");
        eq(gateExplicit("פיירוז מיטה מנורה",
         "פיירוז מיטה מנורה"),
         Arrays.asList("פיירוז מיטה מנורה"),
         "612 beds+lamp he explicit both kept");
        eq(gateExplicit("פיירוז מיטות מראות",
         "פיירוז מיטות מראות"),
         Arrays.asList("פיירוז מיטות מראות"),
         "612 beds+mirrors he explicit both kept");
        eq(gateExplicit("פיירוז מיטה וילון",
         "פיירוז מיטה וילון"),
         Arrays.asList("פיירוז מיטה וילון"),
         "612 beds+curtain he explicit both kept");
        eq(gateExplicit("פיירוז חלון מיטה",
         "פיירוז חלון מיטה"),
         Arrays.asList("פיירוז חלון מיטה"),
         "612 window+bed he explicit both kept");
        eq(gateExplicit("فيروز سرير كرسي",
         "فيروز سرير كرسي"),
         Arrays.asList("فيروز سرير كرسي"),
         "612 beds+chair ar explicit both kept");
        eq(gateExplicit("فيروز سرير كنبة",
         "فيروز سرير كنبة"),
         Arrays.asList("فيروز سرير كنبة"),
         "612 beds+sofa ar explicit both kept");
        eq(gateExplicit("فيروز سرير مفتاح",
         "فيروز سرير مفتاح"),
         Arrays.asList("فيروز سرير مفتاح"),
         "612 beds+key ar explicit both kept");
        eq(gateExplicit("فيروز سرير كشاف",
         "فيروز سرير كشاف"),
         Arrays.asList("فيروز سرير كشاف"),
         "612 beds+flashlight ar explicit both kept");
        eq(gateExplicit("فيروز سرير مرايا",
         "فيروز سرير مرايا"),
         Arrays.asList("فيروز سرير مرايا"),
         "612 beds+mirrors ar explicit both kept");
        eq(gateExplicit("فيروز سرير ستارة",
         "فيروز سرير ستارة"),
         Arrays.asList("فيروز سرير ستارة"),
         "612 beds+curtain ar explicit both kept");
        eq(gateExplicit("Fairuz bed perfume",
         "fairuz bed perfume"),
         Arrays.asList("Fairuz bed perfume"),
         "612 beds+perfume explicit both kept");
        eq(gateExplicit("Fairuz bed fashion",
         "fairuz bed fashion"),
         Arrays.asList("Fairuz bed fashion"),
         "612 beds+fashion explicit both kept");

        // לא מצילה רעש אחר ולהפך, כולל כיסאות,
        // ספות, וילונות, מראות, חלונות, דלתות
        // ומנעולים בשני הכיוונים, מפתח/פנס/
        // מנורה/נרות/פמוטים/מגנטים/איפור/בושם/
        // אופנה/תכשיטים/משקפי־שמש וכל
        // המשפחות, אחים ומילות־שיר
        String[][] other = {
         {"فيروز كرسي", "fairuz bed"},
         {"Fairuz bed", "fairuz chair"},
         {"פיירוז כיסא", "פיירוז מיטה"},
         {"פיירוז מיטה", "פיירוז כיסא"},
         {"فيروز كراسي", "fairuz beds"},
         {"Fairuz beds", "fairuz chairs"},
         {"فيروز كنبة", "fairuz bed"},
         {"Fairuz bed", "fairuz sofa"},
         {"פיירוז ספה", "פיירוז מיטה"},
         {"פיירוז מיטה", "פיירוז ספה"},
         {"فيروز كنبات", "fairuz beds"},
         {"Fairuz beds", "fairuz sofas"},
         {"Fairuz couch", "fairuz bed"},
         {"Fairuz bed", "fairuz couch"},
         {"فيروز ستارة", "fairuz bed"},
         {"Fairuz bed", "fairuz curtain"},
         {"פיירוז וילון", "פיירוז מיטה"},
         {"פיירוז מיטה", "פיירוז וילון"},
         {"فيروز ستائر", "fairuz beds"},
         {"Fairuz beds", "fairuz curtains"},
         {"Fairuz window curtain", "fairuz bed"},
         {"Fairuz bed", "fairuz window curtain"},
         {"فيروز مرآة", "fairuz bed"},
         {"Fairuz bed", "fairuz mirror"},
         {"פיירוז מראה", "פיירוז מיטה"},
         {"פיירוז מיטה", "פיירוז מראה"},
         {"فيروز مرايا", "fairuz beds"},
         {"Fairuz beds", "fairuz mirrors"},
         {"فيروز شباك", "fairuz bed"},
         {"Fairuz bed", "fairuz window"},
         {"פיירוז חלון", "פיירוז מיטה"},
         {"פיירוז מיטה", "פיירוז חלון"},
         {"فيروز شبابيك", "fairuz beds"},
         {"Fairuz beds", "fairuz windows"},
         {"فيروز باب", "fairuz bed"},
         {"Fairuz bed", "fairuz door"},
         {"פיירוז דלת", "פיירוז מיטה"},
         {"פיירוז מיטה", "פיירוז דלת"},
         {"فيروز قفل", "fairuz bed"},
         {"Fairuz bed", "fairuz lock"},
         {"פיירוז מנעול", "פיירוז מיטה"},
         {"פיירוז מיטה", "פיירוז מנעול"},
         {"فيروز قفل باب", "fairuz bed"},
         {"Fairuz bed", "fairuz door lock"},
         {"فيروز مفتاح", "fairuz bed"},
         {"Fairuz bed", "fairuz key"},
         {"פיירוז מפתח", "פיירוז מיטה"},
         {"פיירוז מיטה", "פיירוז מפתח"},
         {"فيروز سلسلة مفاتيح", "fairuz bed"},
         {"Fairuz bed", "fairuz keychain"},
         {"فيروز سلسلة", "fairuz bed"},
         {"Fairuz bed", "fairuz chain"},
         {"فيروز خاتم", "fairuz bed"},
         {"Fairuz bed", "fairuz ring"},
         {"فيروز كشاف", "fairuz bed"},
         {"Fairuz bed", "fairuz flashlight"},
         {"פיירוז פנסים", "פיירוז מיטות"},
         {"פיירוז מיטות", "פיירוז פנסים"},
         {"فيروز مصباح", "fairuz bed"},
         {"Fairuz bed", "fairuz lamp"},
         {"فيروز شمعة", "fairuz bed"},
         {"Fairuz bed", "fairuz candle"},
         {"פיירוז נרות", "פיירוז מיטות"},
         {"פיירוז מיטות", "פיירוז נרות"},
         {"فيروز شمعدان", "fairuz bed"},
         {"Fairuz bed", "fairuz candlestick"},
         {"فيروز مغناطيس", "fairuz bed"},
         {"Fairuz bed", "fairuz magnet"},
         {"פיירוז מגנטים", "פיירוז מיטות"},
         {"فيروز مكياج", "fairuz bed"},
         {"Fairuz bed", "fairuz makeup"},
         {"فيروز عطر", "fairuz bed"},
         {"Fairuz bed", "fairuz perfume"},
         {"فيروز أزياء", "fairuz beds"},
         {"Fairuz beds", "fairuz fashion"},
         {"פיירוז בושם", "פיירוז מיטות"},
         {"פיירוז מיטות", "פיירוז אופנה"},
         {"פיירוז איפור", "פיירוז מיטה"},
         {"فيروز نظارات شمسية", "fairuz bed"},
         {"Fairuz bed", "fairuz sunglasses"},
         {"פיירוז משקפי שמש", "פיירוז מיטות"},
         {"فيروز ملصقات", "fairuz bed"},
         {"Fairuz bed", "fairuz sticker"},
         {"Fairuz wallpaper", "fairuz beds"},
         {"Fairuz beds", "fairuz wallpaper"},
         {"فيروز صور", "fairuz bed"},
         {"Fairuz bed", "fairuz photos"},
         {"فيروز صورة سرير", "فيروز صور"},
         {"Fairuz design", "fairuz bed design"},
         {"فيروز تصميم", "فيروز تصميم السرير"},
         {"פיירוז עיצוב", "פיירוז עיצוב מיטות"},
         {"فيروز سرير مقابلة", "fairuz bed"},
         {"Fairuz bed", "fairuz interview"},
         {"فيروز سرير ملصقات", "fairuz bed"},
         {"فيروز مظلة", "fairuz bed"},
         {"Fairuz bed", "fairuz umbrella"},
         {"فيروز مجوهرات", "fairuz beds"},
         {"Fairuz beds", "fairuz jewelry"},
         {"فيروز أقراط", "fairuz bed"},
         {"Fairuz bed", "fairuz earrings"},
         {"فيروز أحذية", "fairuz bed"},
         {"Fairuz bed", "fairuz shoes"},
         {"فيروز حقائب", "fairuz beds"},
         {"Fairuz beds", "fairuz handbag"},
         {"فيروز ساعات", "fairuz bed"},
         {"Fairuz bed", "fairuz watch"},
         {"فيروز قبعات", "fairuz beds"},
         {"Fairuz beds", "fairuz hat"},
         {"فيروز قميص", "fairuz bed"},
         {"Fairuz bed", "fairuz shirt"},
         {"فيروز فستان", "fairuz beds"},
         {"Fairuz beds", "fairuz dress"},
         {"فيروز بناطيل", "fairuz bed"},
         {"Fairuz bed", "fairuz pants"},
         {"فيروز معاطف", "fairuz beds"},
         {"Fairuz beds", "fairuz coat"},
         {"فيروز أوشحة", "fairuz bed"},
         {"Fairuz bed", "fairuz scarf"},
         {"فيروز قفازات", "fairuz beds"},
         {"Fairuz beds", "fairuz gloves"},
         {"فيروز جوارب", "fairuz bed"},
         {"Fairuz bed", "fairuz socks"},
         {"فيروز أحزمة", "fairuz beds"},
         {"Fairuz beds", "fairuz belts"},
         {"فيروز ربطات عنق", "fairuz bed"},
         {"Fairuz bed", "fairuz ties"},
         {"فيروز محافظ", "fairuz beds"},
         {"Fairuz beds", "fairuz wallets"},
         {"פיירוז נעליים", "פיירוז מיטות"},
         {"פיירוז מיטות", "פיירוז תיקים"},
         {"פיירוז מיטות", "פיירוז שעונים"},
         {"פיירוז מיטה", "פיירוז כובעים"},
         {"פיירוז חולצות", "פיירוז מיטה"},
         {"פיירוז מיטה", "פיירוז שמלות"},
         {"פיירוז מכנסיים", "פיירוז מיטות"},
         {"פיירוז מיטות", "פיירוז מעילים"},
         {"פיירוז צעיפים", "פיירוז מיטה"},
         {"פיירוז מיטה", "פיירוז כפפות"},
         {"פיירוז גרביים", "פיירוז מיטות"},
         {"פיירוז מיטות", "פיירוז חגורות"},
         {"פיירוז עניבות", "פיירוז מיטה"},
         {"פיירוז מיטה", "פיירוז ארנקים"},
         {"פיירוז מטרייה", "פיירוז מיטות"},
         {"פיירוז מיטות", "פיירוז תכשיטים"},
         {"פיירוז פמוטים", "פיירוז מיטה"},
         {"פיירוז מנורה", "פיירוז מיטות"},
         {"פיירוז כיסאות", "פיירוז מיטות"},
         {"פיירוז מיטות", "פיירוז כיסאות"},
         {"פיירוז ספות", "פיירוז מיטות"},
         {"פיירוז מיטות", "פיירוז ספות"},
         {"פיירוז מראות", "פיירוז מיטות"},
         {"פיירוז מיטות", "פיירוז חלונות"},
         {"פיירוז וילונות", "פיירוז מיטות"},
         {"פיירוז מיטות", "פיירוז וילונות"}};
        for (String[] e : other) {
            eq(gateExplicit(e[0], e[1]),
             Collections.emptyList(),
             "612 beds other gate " + e[0]
             + " <- " + e[1]);
            eq(Net.bedsCleanSuggestions(
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList("فيروز نسم علينا الهوى"),
             "612 beds other sugg " + e[0]
             + " <- " + e[1]);
        }

        // כוונות בלי ערבית מזויפת, לכל צורה בנפרד
        String[][] intent = {
         {"fairuz bed", "سرير", "بيد"},
         {"fairuz beds", "أسرة", "بيدس"},
         {"פיירוז מיטה", "سرير", "ميطة"},
         {"פיירוז מיטות", "أسرة", "ميطوت"},
         {"פיירוז המיטה", "سرير", "هميطة"},
         {"פיירוז המיטות", "أسرة", "هميطوت"},
         {"פיירוז במיטות", "أسرة", "بميطوت"},
         {"fairuz bed photo", "صورة سرير",
          "بيد"},
         {"fairuz beds photo", "صورة أسرة",
          "بيدس"},
         {"פיירוז תמונת מיטה", "صورة سرير",
          "ميطة"},
         {"פיירוז תמונות מיטות", "صورة أسرة",
          "ميطوت"},
         {"fairuz bed design", "تصميم السرير",
          "بيد"},
         {"fairuz beds design",
          "تصميم الأسرة", "بيدس"},
         {"פיירוז עיצוב מיטה", "تصميم السرير",
          "ميطة"},
         {"פיירוז עיצוב מיטות",
          "تصميم الأسرة", "ميطوت"}};
        for (String[] e : intent) {
            String got = Net.bedsQueryToArabic(
             e[0], Logic.queryToArabic(e[0]));
            ok(got.contains(e[1]),
             "612 beds intent " + e[0]
             + " -> " + got);
            ok(!got.contains(e[2]),
             "612 beds intent no fake " + e[0]
             + " -> " + got);
            String fam = Net.familyQueryToArabic(
             e[0], Logic.queryToArabic(e[0]));
            ok(fam.contains(e[1]) && !fam.contains(e[2]),
             "612 beds family intent " + e[0]
             + " -> " + fam);
        }
        ok(Net.bedsQueryToArabic("فيروز سرير",
         Logic.queryToArabic("فيروز سرير"))
         .contains("سرير"),
         "612 beds intent arabic kept");
        ok(Net.bedsQueryToArabic(
         "فيروز أسرة",
         Logic.queryToArabic("فيروز أسرة"))
         .contains("أسرة"),
         "612 beds intent arabic plural kept");
        String chairAr = Net.familyQueryToArabic(
         "fairuz chair",
         Logic.queryToArabic("fairuz chair"));
        ok(chairAr.contains("كرسي")
         && !chairAr.contains("سرير"),
         "612 chair intent not beds " + chairAr);
        String bedAr = Net.familyQueryToArabic(
         "fairuz bed",
         Logic.queryToArabic("fairuz bed"));
        ok(bedAr.contains("سرير")
         && !bedAr.contains("كرسي")
         && !bedAr.contains("كنبة"),
         "612 bed intent not chairs/sofas " + bedAr);
        String sofaAr = Net.familyQueryToArabic(
         "fairuz sofa",
         Logic.queryToArabic("fairuz sofa"));
        ok(sofaAr.contains("كنبة")
         && !sofaAr.contains("سرير"),
         "612 sofa intent not beds " + sofaAr);
        String curAr = Net.familyQueryToArabic(
         "fairuz curtain",
         Logic.queryToArabic("fairuz curtain"));
        ok(curAr.contains("ستارة")
         && !curAr.contains("سرير"),
         "612 curtain intent not beds " + curAr);
        String mirAr = Net.familyQueryToArabic(
         "fairuz mirror",
         Logic.queryToArabic("fairuz mirror"));
        ok(mirAr.contains("مرآة")
         && !mirAr.contains("سرير"),
         "612 mirror intent not beds " + mirAr);
        // שתי משפחות בכוונה אחת בלי למחוק صورة
        // של משפחה אחרת
        String twoFam = Net.familyQueryToArabic(
         "fairuz bed sofa",
         Logic.queryToArabic("fairuz bed sofa"));
        ok(twoFam.contains("سرير")
         && twoFam.contains("كنبة"),
         "612 beds intent two families " + twoFam);
        String twoFam2 = Net.familyQueryToArabic(
         "fairuz sofa bed",
         Logic.queryToArabic("fairuz sofa bed"));
        ok(twoFam2.contains("سرير")
         && twoFam2.contains("كنبة"),
         "612 sofa bed intent two " + twoFam2);
        String twoChair = Net.familyQueryToArabic(
         "fairuz bed chair",
         Logic.queryToArabic("fairuz bed chair"));
        ok(twoChair.contains("سرير")
         && twoChair.contains("كرسي"),
         "612 bed chair intent two " + twoChair);
        String twoCur = Net.familyQueryToArabic(
         "fairuz bed curtain",
         Logic.queryToArabic("fairuz bed curtain"));
        ok(twoCur.contains("سرير")
         && twoCur.contains("ستارة"),
         "612 bed curtain intent two " + twoCur);
        String twoCurHe = Net.familyQueryToArabic(
         "פיירוז מיטה וילון",
         Logic.queryToArabic("פיירוז מיטה וילון"));
        ok(twoCurHe.contains("سرير")
         && twoCurHe.contains("ستارة"),
         "612 bed curtain he intent two "
         + twoCurHe);
        String twoMir = Net.familyQueryToArabic(
         "fairuz bed mirror",
         Logic.queryToArabic("fairuz bed mirror"));
        ok(twoMir.contains("سرير")
         && twoMir.contains("مرآة"),
         "612 bed mirror intent two " + twoMir);
        String twoFamHe = Net.familyQueryToArabic(
         "פיירוז מיטה מנורה",
         Logic.queryToArabic("פיירוז מיטה מנורה"));
        ok(twoFamHe.contains("سرير")
         && twoFamHe.contains("مصباح"),
         "612 beds intent two families he "
         + twoFamHe);
        String photoOther = Net.familyQueryToArabic(
         "fairuz chain photo bed",
         Logic.queryToArabic(
          "fairuz chain photo bed"));
        ok(photoOther.contains("صورة سلسلة")
         && photoOther.contains("سرير"),
         "612 beds intent chain photo kept "
         + photoOther);
        String photoOther2 = Net.familyQueryToArabic(
         "fairuz bed photo chain",
         Logic.queryToArabic(
          "fairuz bed photo chain"));
        ok(photoOther2.contains("صورة سرير")
         && photoOther2.contains("سلسلة"),
         "612 beds intent bed photo kept "
         + photoOther2);
        // צירוף־שיר אינו כוונת מיטה מסחרית,
        // וכינוי/משפחה נשמרים כמות שהם, והמומר
        // מתוקן ל־على السرير בלי מזויף
        String songAr = Net.familyQueryToArabic(
         "fairuz on the bed",
         Logic.queryToArabic(
          "fairuz on the bed"));
        ok(songAr.contains("على السرير")
         && !songAr.contains("بيد"),
         "612 beds intent song kept " + songAr);
        String songHe = Net.familyQueryToArabic(
         "פיירוז על המיטה",
         Logic.queryToArabic("פיירוז על המיטה"));
        ok(songHe.contains("على السرير")
         && !songHe.contains("هميطة"),
         "612 beds intent song he kept " + songHe);
        String songIn = Net.familyQueryToArabic(
         "fairuz in bed",
         Logic.queryToArabic("fairuz in bed"));
        ok(songIn.contains("في السرير")
         && !songIn.contains("بيد"),
         "612 beds intent in bed kept " + songIn);
        String poss = Net.familyQueryToArabic(
         "فيروز سريره",
         Logic.queryToArabic("فيروز سريره"));
        ok(poss.contains("سريره"),
         "612 possessive intent kept " + poss);
        String poss2 = Net.familyQueryToArabic(
         "فيروز سريري",
         Logic.queryToArabic("فيروز سريري"));
        ok(poss2.contains("سريري"),
         "612 possessive my intent kept " + poss2);
        String famSong = Net.familyQueryToArabic(
         "فيروز أغنية الأسرة",
         Logic.queryToArabic("فيروز أغنية الأسرة"));
        ok(famSong.contains("أغنية الأسرة"),
         "612 family song intent kept " + famSong);
        String famPoss = Net.familyQueryToArabic(
         "فيروز أسرتي",
         Logic.queryToArabic("فيروز أسرتي"));
        ok(famPoss.contains("أسرتي"),
         "612 family possessive intent kept "
         + famPoss);

        // עוברים: שיר אמיתי, פריד חכאית גרמי,
        // אקפלה, שמע־בלבד, radio edit, קרדיט־עיצוב,
        // מילה־בשיר, כינויי שייכות ו־أسرة־משפחה
        String[] keep = {"فيروز نسم علينا الهوى",
         "فيروز نسم علينا الهوى بدون موسيقى",
         "فيروز صوت فقط", "Fairuz radio edit",
         "Fairuz a cappella", "פיירוז אקפלה",
         "فيروز نسم علينا الهوى تصميم السرير",
         "Fairuz bed design",
         "Fairuz beds design",
         "פיירוז עיצוב מיטות", "פיירוז עיצוב מיטה",
         "فيروز على السرير",
         "فيروز في السرير",
         "فيروز على سرير",
         "Fairuz on the bed",
         "Fairuz on the beds",
         "Fairuz in bed",
         "פיירוז על המיטה",
         "פיירוז על המיטות",
         "פיירוז במיטה",
         "فيروز سريره", "فيروز سريري",
         "فيروز سريرها", "فيروز سريرنا",
         "فيروز سريركم",
         "فيروز أسرة", "فيروز الأسرة",
         "فيروز أغنية الأسرة",
         "فيروز عن الأسرة",
         "فيروز الأسرة العربية",
         "فيروز حب الأسرة",
         "فيروز أسرتي", "فيروز أسرته",
         "فيروز أسرتها", "فيروز أسرتنا",
         "فيروز على الكرسي",
         "Fairuz on the chair",
         "פיירוז על הכיסא",
         "فيروز آية الكرسي",
         "فيروز كرسيه",
         "فيروز على الكنبة",
         "Fairuz on the sofa",
         "פיירוז על הספה",
         "فيروز كنبغيك",
         "فيروز ستارة الليل",
         "فيروز خلف الستارة",
         "Fairuz behind the curtain",
         "פיירוז מאחורי הוילון",
         "فيروز مرآة القلب",
         "فيروز في المرآة",
         "Fairuz in the mirror",
         "פיירוז מראת הלב",
         "פיירוז במראה",
         "فيروز على الشباك", "فيروز شباك الحبيب",
         "Fairuz by the window",
         "Fairuz open window",
         "פיירוז על החלון", "פיירוז חלון פתוח",
         "فيروز باب القلب", "Fairuz open door",
         "פיירוז על הדלת", "פיירוז דלת פתוחה",
         "فيروز قفل القلب", "Fairuz heart lock",
         "פיירוז מנעול הלב", "فيروز مقفول",
         "فيروز مفتاح القلب",
         "Fairuz key to my heart",
         "פיירוז מפתח הלב", "فيروز مفتاح موسيقي",
         "فيروز ضوء الكشاف", "Fairuz torch song",
         "פיירוז אור הפנס", "פיירוז לפיד",
         "فيروز نور المصباح", "Fairuz lamp light",
         "פיירוז אור המנורה", "פיירוז מנורת שמן",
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
            ok(!Net.bedsNoiseHit(k, "פיירוז"),
             "612 beds keep noise " + k);
            eq(gate(k, "فيروز", "פיירוז"),
             Arrays.asList(k),
             "612 beds keep gate " + k);
        }
        // bedroom/bedtime אינם מיטה מסחרית
        // (רעש אחר ב־Logic עדיין יכול לדחות
        // אותם בשער, אבל לא כמשפחת מיטות)
        ok(!Net.bedsNoiseHit("Fairuz bedroom",
         "פיירוז"), "612 bedroom not beds");
        ok(!Net.bedsNoiseHit("Fairuz bedtime",
         "פיירוז"), "612 bedtime not beds");
        ok(!Net.bedsExplicitQuery(
         "fairuz bedroom"),
         "612 bedroom not explicit");
        ok(!Net.bedsExplicitQuery(
         "fairuz bedtime"),
         "612 bedtime not explicit");
        ok(!Net.bedsExplicitQuery("فيروز سريره"),
         "612 possessive not explicit");
        ok(!Net.bedsExplicitQuery("فيروز سريري"),
         "612 possessive my not explicit");
        ok(!Net.bedsExplicitQuery("فيروز أسرتي"),
         "612 family possessive not explicit");
        ok(!Net.bedsExplicitQuery(
         "فيروز أغنية الأسرة"),
         "612 family song not explicit");
        ok(Net.bedsExplicitQuery("فيروز أسرة"),
         "612 asra bare query explicit");
        ok(!Net.bedsNoiseHit("فيروز أسرة",
         "פיירוז"), "612 asra bare title not noise");
        ok(!Net.bedsNoiseHit("فيروز الأسرة",
         "פיירוז"), "612 alasra bare title not noise");
        eq(gateExplicit("فريد الأطرش حكاية غرامي",
         "פריד אל־אטרש"),
         Arrays.asList("فريد الأطرش حكاية غرامي"),
         "612 beds farid gate kept");
        eq(Net.bedsCleanSuggestions(Arrays.asList(
         "Fairuz bed design",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("Fairuz bed design",
          "فيروز نسم علينا الهوى"),
         "612 beds credit suggestion kept");
        eq(Net.bedsCleanSuggestions(Arrays.asList(
         "Fairuz on the bed",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("Fairuz on the bed",
          "فيروز نسم علينا الهوى"),
         "612 beds song suggestion kept");
        eq(Net.bedsCleanSuggestions(Arrays.asList(
         "فيروز على السرير",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("فيروز على السرير",
          "فيروز نسم علينا الهوى"),
         "612 beds song ar suggestion kept");
        eq(Net.bedsCleanSuggestions(Arrays.asList(
         "פיירוז על המיטה",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("פיירוז על המיטה",
          "فيروز نسم علينا الهوى"),
         "612 beds song he suggestion kept");
        eq(Net.bedsCleanSuggestions(Arrays.asList(
         "فيروز سريره",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("فيروز سريره",
          "فيروز نسم علينا الهوى"),
         "612 possessive suggestion kept");
        eq(Net.bedsCleanSuggestions(Arrays.asList(
         "فيروز الأسرة",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("فيروز الأسرة",
          "فيروز نسم علينا الهوى"),
         "612 family asra suggestion kept");
        eq(Net.bedsCleanSuggestions(Arrays.asList(
         "فيروز أغنية الأسرة",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("فيروز أغنية الأسرة",
          "فيروز نسم علينا الهوى"),
         "612 family song suggestion kept");
        eq(Net.bedsCleanSuggestions(Arrays.asList(
         "فيروز أسرتي",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("فيروز أسرتي",
          "فيروز نسم علينا الهوى"),
         "612 family possessive sugg kept");

        // מילה־בשיר בשאילתה לא מצילה מיטה
        // מסחרית, אבל שיר צירוף־השיר עצמו עובר
        // בשאילתה שלו, וצורה חשופה כן בקשה
        eq(gateExplicit("فيروز سرير",
         "فيروز على السرير"),
         Collections.emptyList(),
         "612 beds song query no rescue ar");
        eq(gateExplicit("Fairuz bed",
         "fairuz on the bed"),
         Collections.emptyList(),
         "612 beds song query no rescue latin");
        eq(gateExplicit("פיירוז מיטות",
         "פיירוז על המיטה"),
         Collections.emptyList(),
         "612 beds song query no rescue he");
        eq(gateExplicit("Fairuz bed",
         "فيروز أغنية الأسرة"),
         Collections.emptyList(),
         "612 family song query no rescue latin");
        eq(gateExplicit("Fairuz bed",
         "فيروز سريره"),
         Collections.emptyList(),
         "612 possessive query no rescue latin");
        eq(gateExplicit("Fairuz bed",
         "فيروز أسرتي"),
         Collections.emptyList(),
         "612 family poss query no rescue");
        eq(gateExplicit("فيروز على السرير",
         "فيروز على السرير"),
         Arrays.asList("فيروز على السرير"),
         "612 beds song query own song ar");
        eq(gateExplicit("Fairuz on the bed",
         "fairuz on the bed"),
         Arrays.asList("Fairuz on the bed"),
         "612 beds song query own song latin");
        eq(gateExplicit("פיירוז על המיטה",
         "פיירוז על המיטה"),
         Arrays.asList("פיירוז על המיטה"),
         "612 beds song query own song he");
        eq(gateExplicit("فيروز أغنية الأسرة",
         "فيروز أغنية الأسرة"),
         Arrays.asList("فيروز أغنية الأسرة"),
         "612 family song query own song ar");
        eq(gateExplicit("فيروز سريره",
         "فيروز سريره"),
         Arrays.asList("فيروز سريره"),
         "612 possessive query own song ar");
        eq(gateExplicit("فيروز أسرتي",
         "فيروز أسرتي"),
         Arrays.asList("فيروز أسرتي"),
         "612 family poss query own song ar");
        ok(!Net.bedsExplicitQuery(
         "فيروز على السرير"),
         "612 beds song not explicit ar");
        ok(!Net.bedsExplicitQuery(
         "fairuz on the bed"),
         "612 beds song not explicit latin");
        ok(!Net.bedsExplicitQuery(
         "פיירוז על המיטה"),
         "612 beds song not explicit he");
        ok(Net.bedsExplicitQuery("فيروز سرير"),
         "612 beds bare ar explicit");
        ok(Net.bedsExplicitQuery("فيروز أسرة"),
         "612 beds bare ar plural explicit");
        ok(Net.bedsExplicitQuery("פיירוז מיטות"),
         "612 beds bare he explicit");
        ok(Net.bedsExplicitQuery("פיירוז במיטות"),
         "612 beds prefixed he explicit");
        ok(Net.bedsExplicitQuery("fairuz bed"),
         "612 beds bare latin explicit");
        ok(Net.bedsExplicitQuery("fairuz beds"),
         "612 beds bare latin plural explicit");
        ok(!Net.bedsExplicitQuery(
         "fairuz chair"),
         "612 chair not beds explicit latin");
        ok(!Net.chairsExplicitQuery("fairuz bed"),
         "612 bed not chairs explicit latin");
        ok(!Net.bedsExplicitQuery(
         "fairuz sofa"),
         "612 sofa not beds explicit latin");
        ok(!Net.sofasExplicitQuery("fairuz bed"),
         "612 bed not sofas explicit latin");
        ok(!Net.bedsExplicitQuery(
         "fairuz curtain"),
         "612 curtain not beds explicit latin");
        ok(!Net.curtainsExplicitQuery("fairuz bed"),
         "612 bed not curtains explicit latin");
        ok(!Net.bedsExplicitQuery("fairuz mirror"),
         "612 mirror not beds explicit latin");
        ok(!Net.mirrorsExplicitQuery("fairuz bed"),
         "612 bed not mirrors explicit latin");
        ok(!Net.bedsExplicitQuery("פיירוז כיסא"),
         "612 chair not beds explicit he");
        ok(!Net.chairsExplicitQuery("פיירוז מיטה"),
         "612 bed not chairs explicit he");
        ok(!Net.bedsExplicitQuery("פיירוז ספה"),
         "612 sofa not beds explicit he");
        ok(!Net.sofasExplicitQuery("פיירוז מיטה"),
         "612 bed not sofas explicit he");

        // מיטות אינן גרסה קצרה, גם מיטה קצרה
        // כמוצר
        String[] notShort = {"Fairuz bed",
         "Fairuz beds",
         "Fairuz short bed",
         "Fairuz short beds",
         "فيروز سرير", "فيروز سرير قصير",
         "فيروز أسرة قصيرة",
         "فيروز السرير القصير",
         "פיירוז מיטה", "פיירוז מיטה קצרה",
         "פיירוז מיטות קצרות",
         "פיירוז מיטות קצרים",
         "פיירוז המיטה קצרה",
         "פיירוז המיטות קצרות"};
        for (String t : notShort) {
            ok(!Logic.hasShortVersionMarker(song(t)),
             "612 beds not short marker " + t);
        }
        ok(!Logic.wantsShortVersionQuery(
         "fairuz bed"),
         "612 beds not short query");
        ok(!Logic.wantsShortVersionQuery("פיירוז מיטות"),
         "612 beds not short query he");
        ok(!Logic.wantsShortVersionQuery(
         "فيروز سرير"),
         "612 beds not short query ar");
        return count;
    }
}
