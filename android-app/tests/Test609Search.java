package com.shirarabic.app;
import java.util.*;
// Search tests 60.9 (search only, no version bump):
// curtains (ستارة/الستارة/ستائر/الستائر/ستارة
// نافذة/صورة ستارة, curtain/curtains/window
// curtain/curtain photo, וילון/וילונות/הוילון/
// הוילונות/בוילונות/וילון חלון/תמונת וילון) on
// the singer's name, closed uniformly in Net
// (gate/suggestions/albums/artist page) in every
// script, as a family separate from all 28
// previous families up to mirrors: a curtain
// request does not rescue mirror/window/door/
// lock/key/flashlight/lamp/candles/magnets/
// makeup/umbrella/perfume etc. or vice versa,
// and a request for two families keeps both.
// Window curtain/וילון חלון/ستارة نافذة is one
// curtains subform, not a windows request;
// curtain and window in separate words in the
// other order (curtain window/חלון וילון/شباك
// ستارة) are two families. Song words stay:
// ستارة الليل/خلف الستارة, behind the curtain,
// וילון הלילה/מאחורי הוילון; bare ستارة/
// curtain/וילון are commercial forms.
public final class Test609Search {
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
        for (Song s : Net.curtainsArabicOnly(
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
        // וילונות על שם הזמר נדחים בכל כתב, כולל
        // תחיליות מחוברות, סמיכות ستارة فيروز/
        // וילונות פיירוז וצורת صورة ستارة/תמונת
        // וילון; ستارة نافذة/window curtain/וילון
        // חלון תת־צורה
        String[] noise = {"فيروز ستارة",
         "فيروز الستارة", "ستارة فيروز",
         "فيروز ستائر", "فيروز الستائر",
         "ستائر فيروز",
         "فيروز ستارة نافذة",
         "فيروز ستارة النافذة",
         "ستارة نافذة فيروز",
         "فيروز ستائر نافذة",
         "فيروز ستائر النوافذ",
         "فيروز صورة ستارة", "فيروز صور ستارة",
         "فيروز صورة الستارة",
         "فيروز صورة ستائر",
         "فيروز صورة ستارة نافذة",
         "فيروز صورة ستائر نافذة",
         "فيروز بالستارة", "فيروز والستائر",
         "فيروز للستارة", "فيروز بستارة",
         "فيروز بستارة نافذة",
         "فيروز وبستائر نافذة",
         "فيروز ستارة ذهبية",
         "فيروز ستائر فضية",
         "Fairuz curtain", "Fairuz curtains",
         "Fairuz window curtain",
         "Fairuz window curtains",
         "Fairuz curtain photo",
         "Fairuz curtains photo",
         "Fairuz window curtain photo",
         "Fairuz window curtains photo",
         "Fairuz silver curtains",
         "פיירוז וילון", "פיירוז וילונות",
         "פיירוז הוילון", "פיירוז הוילונות",
         "פיירוז בוילונות", "פיירוז לוילונות",
         "פיירוז והוילונות",
         "פיירוז ובהוילונות",
         "פיירוז וילון חלון",
         "פיירוז וילונות חלון",
         "פיירוז בוילון חלון",
         "פיירוז תמונת וילון",
         "פיירוז תמונות וילונות",
         "פיירוז תמונת הוילונות",
         "פיירוז תמונת וילון חלון",
         "פיירוז תמונת וילונות חלון"};
        for (String t : noise) {
            ok(Net.curtainsNoiseHit(t, "פיירוז"),
             "609 curtains noise " + t);
            ok(Net.curtainsPlaylistNoise(t, "פיירוז"),
             "609 curtains album " + t);
            eq(gate(t, "فيروز", "פיירוז"),
             Collections.emptyList(),
             "609 curtains gate " + t);
        }
        eq(Net.curtainsCleanSuggestions(Arrays.asList(
         "فيروز ستارة", "Fairuz curtains",
         "פיירוז וילונות", "Fairuz window curtain",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("فيروز نسم علينا الهوى"),
         "609 curtains suggestions");
        ok(Net.curtainsAwareScore(
         song("Fairuz window curtain"),
         "فيروز", "פיירוז") == -100,
         "609 curtains score noise");
        ok(Net.curtainsAwareScore(
         song("Fairuz window curtain"),
         "فيروز ستارة نافذة", "fairuz window curtain")
         != -100,
         "609 curtains score explicit kept");
        ok(!Net.curtainsPlaylistBelongs(
         "ألبوم فيروز ستارة", "", "فيروز", "פיירוז",
         false), "609 curtains artist album ar");
        ok(!Net.curtainsPlaylistBelongs(
         "אלבום פיירוז וילונות", "", "فيروز", "פיירוז",
         false), "609 curtains artist album he");
        ok(!Net.curtainsPlaylistBelongs(
         "Fairuz window curtain album", "", "فيروز",
         "פיירוז", false),
         "609 curtains artist album latin");
        ok(!Net.curtainsPlaylistBelongs(
         "ألبوم فيروز صورة ستارة", "", "فيروز",
         "פיירוז", false),
         "609 curtains artist album photo");
        ok(!Net.curtainsPlaylistBelongs(
         "אלבום פיירוז וילון חלון", "", "فيروز",
         "פיירוז", false),
         "609 curtains artist album window");
        ok(Net.curtainsPlaylistBelongs(
         "ألبوم فيروز ستارة", "", "فيروز", "פיירוז",
         true),
         "609 curtains artist album explicit kept");
        ok(Net.curtainsPlaylistBelongs(
         "אלבום פיירוז וילונות", "", "فيروز", "פיירוז",
         true),
         "609 curtains artist album he explicit kept");
        ok(Net.curtainsPlaylistBelongs(
         "ألبوم فيروز نسم علينا الهوى", "", "فيروز",
         "פיירוז", false),
         "609 curtains artist album real kept");
        ok(Net.curtainsPlaylistBelongs(
         "ألبوم فيروز نسم تصميم الستارة", "",
         "فيروز", "פיירוז", false),
         "609 curtains artist album credit kept");
        ok(Net.curtainsPlaylistBelongs(
         "אלבום פיירוז נסם עיצוב וילונות", "",
         "فيروز", "פיירוז", false),
         "609 curtains artist album he credit kept");
        ok(!Net.curtainsPlaylistNoise(
         "ألبوم فيروز نسم تصميم الستارة", "فيروز"),
         "609 curtains album credit not noise");
        ok(Net.curtainsPlaylistNoise(
         "ألبوم فيروز ستارة", "פיירוז מראה"),
         "609 curtains album mirror not rescue");
        ok(Net.curtainsPlaylistNoise(
         "ألبوم فيروز ستارة", "fairuz door lock"),
         "609 curtains album door-lock not rescue");
        ok(!Net.curtainsPlaylistNoise(
         "ألبوم فيروز ستارة", "פיירוז וילון"),
         "609 curtains album explicit kept");
        ok(Net.curtainsPlaylistNoise(
         "ألبوم فيروز مرآة", "פיירוז וילון"),
         "609 mirror album curtains not rescue");
        ok(Net.curtainsPlaylistNoise(
         "ألبوم فيروز شباك", "fairuz curtain"),
         "609 window album curtains not rescue");
        ok(Net.curtainsPlaylistNoise(
         "ألبوم فيروز قفل", "fairuz curtain"),
         "609 lock album curtains not rescue");

        // בקשה מפורשת בכל כתב נשמרת בין־כתבית
        // ובין יחיד לרבים, כולל window curtain/
        // וילון חלון וצורת תמונה
        String[][] explicit = {
         {"فيروز ستارة", "fairuz curtain"},
         {"Fairuz curtains", "פיירוז וילונות"},
         {"פיירוז וילון", "فيروز ستارة"},
         {"فيروز ستائر", "פיירוז בוילונות"},
         {"فيروز صورة ستارة", "fairuz curtain"},
         {"Fairuz curtain photo",
          "פיירוז תמונות וילונות"},
         {"פיירוז בוילונות", "fairuz curtains"},
         {"ستارة فيروز", "fairuz curtain"},
         {"פיירוז הוילונות", "fairuz curtain"},
         {"Fairuz curtain", "פיירוז וילונות"},
         {"فيروز ستارة", "fairuz curtains"},
         {"פיירוז וילונות", "فيروز ستارة"},
         {"فيروز ستارة نافذة",
          "fairuz window curtain"},
         {"Fairuz window curtain",
          "פיירוז וילון חלון"},
         {"פיירוז וילון חלון",
          "فيروز ستارة نافذة"},
         {"فيروز ستائر نافذة",
          "fairuz window curtains"},
         {"Fairuz window curtains",
          "פיירוז וילונות חלון"},
         {"פיירוז וילונות חלון",
          "fairuz window curtain"},
         {"فيروز ستارة نافذة", "fairuz curtain"},
         {"Fairuz curtain", "פיירוז וילון חלון"},
         {"فيروز صورة ستارة نافذة",
          "fairuz window curtain photo"}};
        for (String[] e : explicit) {
            ok(!Net.curtainsNoiseHit(e[0], e[1]),
             "609 curtains explicit noise " + e[0]
             + " <- " + e[1]);
            eq(gateExplicit(e[0], e[1]),
             Arrays.asList(e[0]),
             "609 curtains explicit gate " + e[0]
             + " <- " + e[1]);
        }
        eq(Net.curtainsCleanSuggestions(Arrays.asList(
         "فيروز صورة ستارة", "فيروز نسم علينا الهوى"),
         "fairuz curtain"),
         Arrays.asList("فيروز صورة ستارة",
          "فيروز نسم علينا الهوى"),
         "609 curtains explicit suggestions kept");
        // הצעות כשהקורא שלח רק שאילתה מומרת ישנה
        // (curtain→كورتاين, curtains→كورتاينس,
        // window curtain→شباك كورتاين, וילון→
        // ويلون, הוילון→هويلون, בוילונות→
        // بويلونوت, וילון חלון→ويلون شباك);
        // צירוף־שיר מומר אינו מציל וילון
        String[][] converted = {
         {"فيروز ستارة", "فيروز كورتاين"},
         {"Fairuz curtains", "فيروز كورتاينس"},
         {"فيروز ستائر", "فيروز ويلونوت"},
         {"פיירוז וילונות", "فيروز بويلونوت"},
         {"Fairuz curtain", "فيروز هويلون"},
         {"فيروز صورة ستارة", "فيروز كورتاين"},
         {"Fairuz window curtain",
          "فيروز شباك كورتاين"},
         {"פיירוז וילון", "فيروز هويلونوت"},
         {"فيروز ستارة نافذة",
          "فيروز ويلون شباك"},
         {"פיירוז וילונות", "فيروز لويلون"}};
        for (String[] e : converted) {
            eq(Net.curtainsCleanSuggestions(
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"),
             "609 curtains converted sugg " + e[0]
             + " <- " + e[1]);
        }
        String[][] convertedSong = {
         {"فيروز ستارة", "فيروز كواليس كورتاين"},
         {"Fairuz curtain", "فيروز خلف الستارة"},
         {"פיירוז וילונות", "فيروز ستارة الليل"},
         {"Fairuz window curtain",
          "فيروز ماحوري هويلون"},
         {"Fairuz curtain", "فيروز ويلون ليلة"}};
        for (String[] e : convertedSong) {
            eq(Net.curtainsCleanSuggestions(
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList("فيروز نسم علينا الهوى"),
             "609 curtains converted song sugg "
             + e[0] + " <- " + e[1]);
        }
        ok(!Net.curtainsPlaylistNoise(
         "ألبوم فيروز صورة ستارة",
         "fairuz curtain"),
         "609 curtains explicit album kept");
        // בקשה מפורשת לשתי משפחות שומרת את
        // שתיהן, כולל מראה/חלון/דלת/מנעול/מפתח/
        // מחזיק־מפתחות/חולייה/טבעת/תכשיטים/פנס/
        // מנורה/נרות/פמוטים/מגנטים/איפור/מטרייה
        // וכל חלקי־הלבוש, וגם לבושם/אופנה
        String[] otherFamily = {"mirror", "window",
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
            String q = "fairuz curtain " + f;
            eq(gate("Fairuz curtain " + f,
             Net.familyQueryToArabic(q,
              Logic.queryToArabic(q)), q),
             Arrays.asList("Fairuz curtain " + f),
             "609 curtains+" + f
             + " explicit both kept");
        }
        eq(gateExplicit("Fairuz curtain window",
         "fairuz curtain window"),
         Arrays.asList("Fairuz curtain window"),
         "609 curtain+window explicit both kept");
        eq(gateExplicit("Fairuz window curtain",
         "fairuz curtain window"),
         Arrays.asList("Fairuz window curtain"),
         "609 two-family query keeps subform title");
        eq(gateExplicit("פיירוז וילון מפתח",
         "פיירוז וילון מפתח"),
         Arrays.asList("פיירוז וילון מפתח"),
         "609 curtains+key he explicit both kept");
        eq(gateExplicit("פיירוז וילון פנס",
         "פיירוז וילון פנס"),
         Arrays.asList("פיירוז וילון פנס"),
         "609 curtains+flashlight he explicit both kept");
        eq(gateExplicit("פיירוז וילון מנורה",
         "פיירוז וילון מנורה"),
         Arrays.asList("פיירוז וילון מנורה"),
         "609 curtains+lamp he explicit both kept");
        eq(gateExplicit("פיירוז וילונות מראות",
         "פיירוז וילונות מראות"),
         Arrays.asList("פיירוז וילונות מראות"),
         "609 curtains+mirrors he explicit both kept");
        eq(gateExplicit("פיירוז חלון וילון",
         "פיירוז חלון וילון"),
         Arrays.asList("פיירוז חלון וילון"),
         "609 window+curtain he explicit both kept");
        eq(gateExplicit("فيروز ستارة مفتاح",
         "فيروز ستارة مفتاح"),
         Arrays.asList("فيروز ستارة مفتاح"),
         "609 curtains+key ar explicit both kept");
        eq(gateExplicit("فيروز ستارة كشاف",
         "فيروز ستارة كشاف"),
         Arrays.asList("فيروز ستارة كشاف"),
         "609 curtains+flashlight ar explicit both kept");
        eq(gateExplicit("فيروز ستائر مرايا",
         "فيروز ستائر مرايا"),
         Arrays.asList("فيروز ستائر مرايا"),
         "609 curtains+mirrors ar explicit both kept");
        eq(gateExplicit("Fairuz curtain perfume",
         "fairuz curtain perfume"),
         Arrays.asList("Fairuz curtain perfume"),
         "609 curtains+perfume explicit both kept");
        eq(gateExplicit("Fairuz curtain fashion",
         "fairuz curtain fashion"),
         Arrays.asList("Fairuz curtain fashion"),
         "609 curtains+fashion explicit both kept");

        // לא מצילה רעש אחר ולהפך, כולל מראות,
        // חלונות, דלתות ומנעולים בשני הכיוונים,
        // מפתח/פנס/מנורה/נרות/פמוטים/מגנטים/
        // איפור/בושם/אופנה/תכשיטים/משקפי־שמש
        // וכל המשפחות, אחים ומילות־שיר.
        // תת־צורת החלון אינה מצילה חלון חשוף
        // וחלון חשוף אינו מציל אותה
        String[][] other = {
         {"فيروز مرآة", "fairuz curtain"},
         {"Fairuz curtain", "fairuz mirror"},
         {"פיירוז מראה", "פיירוז וילון"},
         {"פיירוז וילון", "פיירוז מראה"},
         {"فيروز مرايا", "fairuz curtains"},
         {"Fairuz curtains", "fairuz mirrors"},
         {"فيروز شباك", "fairuz curtain"},
         {"Fairuz curtain", "fairuz window"},
         {"פיירוז חלון", "פיירוז וילון"},
         {"פיירוז וילון", "פיירוז חלון"},
         {"Fairuz window", "fairuz window curtain"},
         {"Fairuz window curtain", "fairuz window"},
         {"פיירוז חלון", "פיירוז וילון חלון"},
         {"פיירוז וילון חלון", "פיירוז חלון"},
         {"فيروز شباك", "فيروز ستارة نافذة"},
         {"فيروز ستارة نافذة", "فيروز شباك"},
         {"فيروز شبابيك", "fairuz curtains"},
         {"Fairuz curtains", "fairuz windows"},
         {"فيروز باب", "fairuz curtain"},
         {"Fairuz curtain", "fairuz door"},
         {"פיירוז דלת", "פיירוז וילון"},
         {"פיירוז וילון", "פיירוז דלת"},
         {"فيروز قفل", "fairuz curtain"},
         {"Fairuz curtain", "fairuz lock"},
         {"פיירוז מנעול", "פיירוז וילון"},
         {"פיירוז וילון", "פיירוז מנעול"},
         {"فيروز قفل باب", "fairuz curtain"},
         {"Fairuz curtain", "fairuz door lock"},
         {"فيروز مفتاح", "fairuz curtain"},
         {"Fairuz curtain", "fairuz key"},
         {"פיירוז מפתח", "פיירוז וילון"},
         {"פיירוז וילון", "פיירוז מפתח"},
         {"فيروز سلسلة مفاتيح", "fairuz curtain"},
         {"Fairuz curtain", "fairuz keychain"},
         {"فيروز سلسلة", "fairuz curtain"},
         {"Fairuz curtain", "fairuz chain"},
         {"فيروز خاتم", "fairuz curtain"},
         {"Fairuz curtain", "fairuz ring"},
         {"فيروز كشاف", "fairuz curtain"},
         {"Fairuz curtain", "fairuz flashlight"},
         {"פיירוז פנסים", "פיירוז וילונות"},
         {"פיירוז וילונות", "פיירוז פנסים"},
         {"فيروز مصباح", "fairuz curtain"},
         {"Fairuz curtain", "fairuz lamp"},
         {"فيروز شمعة", "fairuz curtain"},
         {"Fairuz curtain", "fairuz candle"},
         {"פיירוז נרות", "פיירוז וילונות"},
         {"פיירוז וילונות", "פיירוז נרות"},
         {"فيروز شمعدان", "fairuz curtain"},
         {"Fairuz curtain", "fairuz candlestick"},
         {"فيروز مغناطيس", "fairuz curtain"},
         {"Fairuz curtain", "fairuz magnet"},
         {"פיירוז מגנטים", "פיירוז וילונות"},
         {"فيروز مكياج", "fairuz curtain"},
         {"Fairuz curtain", "fairuz makeup"},
         {"فيروز عطر", "fairuz curtain"},
         {"Fairuz curtain", "fairuz perfume"},
         {"فيروز أزياء", "fairuz curtains"},
         {"Fairuz curtains", "fairuz fashion"},
         {"פיירוז בושם", "פיירוז וילונות"},
         {"פיירוז וילונות", "פיירוז אופנה"},
         {"פיירוז איפור", "פיירוז וילון"},
         {"فيروز نظارات شمسية", "fairuz curtain"},
         {"Fairuz curtain", "fairuz sunglasses"},
         {"פיירוז משקפי שמש", "פיירוז וילונות"},
         {"فيروز ملصقات", "fairuz curtain"},
         {"Fairuz curtain", "fairuz sticker"},
         {"Fairuz wallpaper", "fairuz curtains"},
         {"Fairuz curtains", "fairuz wallpaper"},
         {"فيروز صور", "fairuz curtain"},
         {"Fairuz curtain", "fairuz photos"},
         {"فيروز صورة ستارة", "فيروز صور"},
         {"Fairuz design", "fairuz curtain design"},
         {"فيروز تصميم", "فيروز تصميم الستارة"},
         {"פיירוז עיצוב", "פיירוז עיצוב וילונות"},
         {"فيروز ستارة مقابلة", "fairuz curtain"},
         {"Fairuz curtain", "fairuz interview"},
         {"فيروز ستارة ملصقات", "fairuz curtain"},
         {"فيروز مظلة", "fairuz curtain"},
         {"Fairuz curtain", "fairuz umbrella"},
         {"فيروز مجوهرات", "fairuz curtains"},
         {"Fairuz curtains", "fairuz jewelry"},
         {"فيروز أقراط", "fairuz curtain"},
         {"Fairuz curtain", "fairuz earrings"},
         {"فيروز أحذية", "fairuz curtain"},
         {"Fairuz curtain", "fairuz shoes"},
         {"فيروز حقائب", "fairuz curtains"},
         {"Fairuz curtains", "fairuz handbag"},
         {"فيروز ساعات", "fairuz curtain"},
         {"Fairuz curtain", "fairuz watch"},
         {"فيروز قبعات", "fairuz curtains"},
         {"Fairuz curtains", "fairuz hat"},
         {"فيروز قميص", "fairuz curtain"},
         {"Fairuz curtain", "fairuz shirt"},
         {"فيروز فستان", "fairuz curtains"},
         {"Fairuz curtains", "fairuz dress"},
         {"فيروز بناطيل", "fairuz curtain"},
         {"Fairuz curtain", "fairuz pants"},
         {"فيروز معاطف", "fairuz curtains"},
         {"Fairuz curtains", "fairuz coat"},
         {"فيروز أوشحة", "fairuz curtain"},
         {"Fairuz curtain", "fairuz scarf"},
         {"فيروز قفازات", "fairuz curtains"},
         {"Fairuz curtains", "fairuz gloves"},
         {"فيروز جوارب", "fairuz curtain"},
         {"Fairuz curtain", "fairuz socks"},
         {"فيروز أحزمة", "fairuz curtains"},
         {"Fairuz curtains", "fairuz belts"},
         {"فيروز ربطات عنق", "fairuz curtain"},
         {"Fairuz curtain", "fairuz ties"},
         {"فيروز محافظ", "fairuz curtains"},
         {"Fairuz curtains", "fairuz wallets"},
         {"פיירוז נעליים", "פיירוז וילונות"},
         {"פיירוז וילונות", "פיירוז תיקים"},
         {"פיירוז וילונות", "פיירוז שעונים"},
         {"פיירוז וילון", "פיירוז כובעים"},
         {"פיירוז חולצות", "פיירוז וילון"},
         {"פיירוז וילון", "פיירוז שמלות"},
         {"פיירוז מכנסיים", "פיירוז וילונות"},
         {"פיירוז וילונות", "פיירוז מעילים"},
         {"פיירוז צעיפים", "פיירוז וילון"},
         {"פיירוז וילון", "פיירוז כפפות"},
         {"פיירוז גרביים", "פיירוז וילונות"},
         {"פיירוז וילונות", "פיירוז חגורות"},
         {"פיירוז עניבות", "פיירוז וילון"},
         {"פיירוז וילון", "פיירוז ארנקים"},
         {"פיירוז מטרייה", "פיירוז וילונות"},
         {"פיירוז וילונות", "פיירוז תכשיטים"},
         {"פיירוז פמוטים", "פיירוז וילון"},
         {"פיירוז מנורה", "פיירוז וילונות"},
         {"פיירוז מראות", "פיירוז וילונות"},
         {"פיירוז וילונות", "פיירוז חלונות"}};
        for (String[] e : other) {
            eq(gateExplicit(e[0], e[1]),
             Collections.emptyList(),
             "609 curtains other gate " + e[0]
             + " <- " + e[1]);
            eq(Net.curtainsCleanSuggestions(
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList("فيروز نسم علينا الهوى"),
             "609 curtains other sugg " + e[0]
             + " <- " + e[1]);
        }

        // כוונות בלי ערבית מזויפת, לכל צורה בנפרד
        String[][] intent = {
         {"fairuz curtain", "ستارة", "كورتاين"},
         {"fairuz curtains", "ستائر", "كورتاينس"},
         {"fairuz window curtain", "ستارة نافذة",
          "كورتاين"},
         {"fairuz window curtains", "ستائر نافذة",
          "كورتاينس"},
         {"פיירוז וילון", "ستارة", "ويلون"},
         {"פיירוז וילונות", "ستائر", "ويلونوت"},
         {"פיירוז הוילון", "ستارة", "هويلون"},
         {"פיירוז הוילונות", "ستائر", "هويلونوت"},
         {"פיירוז בוילונות", "ستائر", "بويلونوت"},
         {"פיירוז וילון חלון", "ستارة نافذة",
          "ويلون"},
         {"פיירוז וילונות חלון", "ستائر نافذة",
          "ويلونوت"},
         {"fairuz curtain photo", "صورة ستارة",
          "كورتاين"},
         {"fairuz curtains photo", "صورة ستائر",
          "كورتاينس"},
         {"fairuz window curtain photo",
          "صورة ستارة نافذة", "كورتاين"},
         {"פיירוז תמונת וילון", "صورة ستارة",
          "ويلون"},
         {"פיירוז תמונות וילונות", "صورة ستائر",
          "ويلونوت"},
         {"fairuz curtain design", "تصميم الستارة",
          "كورتاين"},
         {"fairuz curtains design",
          "تصميم الستائر", "كورتاينس"},
         {"fairuz window curtain design",
          "تصميم ستارة النافذة", "كورتاين"},
         {"פיירוז עיצוב וילון", "تصميم الستارة",
          "ويلون"},
         {"פיירוז עיצוב וילונות",
          "تصميم الستائر", "ويلونوت"}};
        for (String[] e : intent) {
            String got = Net.curtainsQueryToArabic(
             e[0], Logic.queryToArabic(e[0]));
            ok(got.contains(e[1]),
             "609 curtains intent " + e[0]
             + " -> " + got);
            ok(!got.contains(e[2]),
             "609 curtains intent no fake " + e[0]
             + " -> " + got);
            String fam = Net.familyQueryToArabic(
             e[0], Logic.queryToArabic(e[0]));
            ok(fam.contains(e[1]) && !fam.contains(e[2]),
             "609 curtains family intent " + e[0]
             + " -> " + fam);
        }
        ok(Net.curtainsQueryToArabic("فيروز ستارة",
         Logic.queryToArabic("فيروز ستارة"))
         .contains("ستارة"),
         "609 curtains intent arabic kept");
        ok(Net.curtainsQueryToArabic(
         "فيروز ستائر",
         Logic.queryToArabic("فيروز ستائر"))
         .contains("ستائر"),
         "609 curtains intent arabic plural kept");
        ok(Net.curtainsQueryToArabic(
         "فيروز ستارة نافذة",
         Logic.queryToArabic("فيروز ستارة نافذة"))
         .contains("ستارة نافذة"),
         "609 curtains intent window kept");
        String mirAr = Net.familyQueryToArabic(
         "fairuz mirror",
         Logic.queryToArabic("fairuz mirror"));
        ok(mirAr.contains("مرآة")
         && !mirAr.contains("ستارة"),
         "609 mirror intent not curtains " + mirAr);
        String curAr = Net.familyQueryToArabic(
         "fairuz curtain",
         Logic.queryToArabic("fairuz curtain"));
        ok(curAr.contains("ستارة")
         && !curAr.contains("مرآة"),
         "609 curtain intent not mirrors " + curAr);
        String winAr = Net.familyQueryToArabic(
         "fairuz window",
         Logic.queryToArabic("fairuz window"));
        ok(winAr.contains("شباك")
         && !winAr.contains("ستارة"),
         "609 window intent not curtains " + winAr);
        // תת־צורת החלון אינה כוונת חלונות, ושתי
        // משפחות בכוונה אחת בלי למחוק صورة של
        // משפחה אחרת
        String subAr = Net.familyQueryToArabic(
         "fairuz window curtain",
         Logic.queryToArabic("fairuz window curtain"));
        ok(subAr.contains("ستارة نافذة")
         && !subAr.contains("شباك"),
         "609 window curtain intent subform " + subAr);
        String subHe = Net.familyQueryToArabic(
         "פיירוז וילון חלון",
         Logic.queryToArabic("פיירוז וילון חלון"));
        ok(subHe.contains("ستارة نافذة")
         && !subHe.contains("شباك"),
         "609 window curtain he intent subform "
         + subHe);
        String twoFam = Net.familyQueryToArabic(
         "fairuz curtain key",
         Logic.queryToArabic("fairuz curtain key"));
        ok(twoFam.contains("ستارة")
         && twoFam.contains("مفتاح"),
         "609 curtains intent two families " + twoFam);
        String twoWin = Net.familyQueryToArabic(
         "fairuz curtain window",
         Logic.queryToArabic("fairuz curtain window"));
        ok(twoWin.contains("ستارة")
         && twoWin.contains("شباك"),
         "609 curtain window intent two " + twoWin);
        String twoWinHe = Net.familyQueryToArabic(
         "פיירוז חלון וילון",
         Logic.queryToArabic("פיירוז חלון וילון"));
        ok(twoWinHe.contains("شباك")
         && twoWinHe.contains("ستارة"),
         "609 window curtain he intent two "
         + twoWinHe);
        String twoMir = Net.familyQueryToArabic(
         "fairuz curtain mirror",
         Logic.queryToArabic("fairuz curtain mirror"));
        ok(twoMir.contains("ستارة")
         && twoMir.contains("مرآة"),
         "609 curtain mirror intent two " + twoMir);
        String twoFamHe = Net.familyQueryToArabic(
         "פיירוז וילון מנורה",
         Logic.queryToArabic("פיירוז וילון מנורה"));
        ok(twoFamHe.contains("ستارة")
         && twoFamHe.contains("مصباح"),
         "609 curtains intent two families he "
         + twoFamHe);
        String photoOther = Net.familyQueryToArabic(
         "fairuz chain photo curtain",
         Logic.queryToArabic(
          "fairuz chain photo curtain"));
        ok(photoOther.contains("صورة سلسلة")
         && photoOther.contains("ستارة"),
         "609 curtains intent chain photo kept "
         + photoOther);
        String photoOther2 = Net.familyQueryToArabic(
         "fairuz curtain photo chain",
         Logic.queryToArabic(
          "fairuz curtain photo chain"));
        ok(photoOther2.contains("صورة ستارة")
         && photoOther2.contains("سلسلة"),
         "609 curtains intent curtain photo kept "
         + photoOther2);
        // צירוף־שיר אינו כוונת וילון מסחרית
        String songAr = Net.familyQueryToArabic(
         "fairuz behind the curtain",
         Logic.queryToArabic(
          "fairuz behind the curtain"));
        ok(songAr.contains("خلف الستارة"),
         "609 curtains intent song kept " + songAr);
        String nightAr = Net.familyQueryToArabic(
         "فيروز ستارة الليل",
         Logic.queryToArabic("فيروز ستارة الليل"));
        ok(nightAr.contains("ستارة الليل"),
         "609 night intent kept " + nightAr);
        String songHe = Net.familyQueryToArabic(
         "פיירוז מאחורי הוילון",
         Logic.queryToArabic("פיירוז מאחורי הוילון"));
        ok(songHe.contains("خلف الستارة"),
         "609 curtains intent song he kept " + songHe);
        String nightHe = Net.familyQueryToArabic(
         "פיירוז וילון הלילה",
         Logic.queryToArabic("פיירוז וילון הלילה"));
        ok(nightHe.contains("ستارة الليل"),
         "609 night he intent kept " + nightHe);

        // עוברים: שיר אמיתי, פריד חכאית גרמי,
        // אקפלה, שמע־בלבד, radio edit, קרדיט־עיצוב,
        // מילה־בשיר
        String[] keep = {"فيروز نسم علينا الهوى",
         "فيروز نسم علينا الهوى بدون موسيقى",
         "فيروز صوت فقط", "Fairuz radio edit",
         "Fairuz a cappella", "פיירוז אקפלה",
         "فيروز نسم علينا الهوى تصميم الستارة",
         "Fairuz curtain design",
         "Fairuz curtains design",
         "Fairuz window curtain design",
         "פיירוז עיצוב וילונות", "פיירוז עיצוב וילון",
         "فيروز ستارة الليل",
         "فيروز ستائر الليل",
         "فيروز خلف الستارة",
         "فيروز خلف الستائر",
         "Fairuz behind the curtain",
         "Fairuz behind the curtains",
         "פיירוז וילון הלילה",
         "פיירוז וילונות הלילה",
         "פיירוז מאחורי הוילון",
         "פיירוז מאחורי הוילונות",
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
            ok(!Net.curtainsNoiseHit(k, "פיירוז"),
             "609 curtains keep noise " + k);
            eq(gate(k, "فيروز", "פיירוז"),
             Arrays.asList(k),
             "609 curtains keep gate " + k);
        }
        // curtained/curtainless/ستارتي אינם
        // וילון מסחרי (רעש אחר ב־Logic עדיין יכול
        // לדחות אותם בשער, אבל לא כמשפחת וילונות)
        ok(!Net.curtainsNoiseHit("Fairuz curtained",
         "פיירוז"), "609 curtained not curtains");
        ok(!Net.curtainsNoiseHit("Fairuz curtainless",
         "פיירוז"), "609 curtainless not curtains");
        ok(!Net.curtainsNoiseHit("فيروز ستارتي",
         "פיירוז"), "609 possessive not curtains");
        ok(!Net.curtainsExplicitQuery(
         "fairuz curtained"),
         "609 curtained not explicit");
        ok(!Net.curtainsExplicitQuery("فيروز ستارتي"),
         "609 possessive not explicit");
        eq(gateExplicit("فريد الأطرش حكاية غرامي",
         "פריד אל־אטרש"),
         Arrays.asList("فريد الأطرش حكاية غرامي"),
         "609 curtains farid gate kept");
        eq(Net.curtainsCleanSuggestions(Arrays.asList(
         "Fairuz curtain design",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("Fairuz curtain design",
          "فيروز نسم علينا الهوى"),
         "609 curtains credit suggestion kept");
        eq(Net.curtainsCleanSuggestions(Arrays.asList(
         "Fairuz behind the curtain",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("Fairuz behind the curtain",
          "فيروز نسم علينا الهوى"),
         "609 curtains song suggestion kept");
        eq(Net.curtainsCleanSuggestions(Arrays.asList(
         "فيروز خلف الستارة",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("فيروز خلف الستارة",
          "فيروز نسم علينا الهوى"),
         "609 curtains song ar suggestion kept");
        eq(Net.curtainsCleanSuggestions(Arrays.asList(
         "فيروز ستارة الليل",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("فيروز ستارة الليل",
          "فيروز نسم علينا الهوى"),
         "609 night suggestion kept");
        eq(Net.curtainsCleanSuggestions(Arrays.asList(
         "פיירוז מאחורי הוילון",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("פיירוז מאחורי הוילון",
          "فيروز نسم علينا الهوى"),
         "609 behind he suggestion kept");

        // מילה־בשיר בשאילתה לא מצילה וילון
        // מסחרי, אבל שיר צירוף־השיר עצמו עובר
        // בשאילתה שלו, וצורה חשופה כן בקשה
        eq(gateExplicit("فيروز ستارة",
         "فيروز خلف الستارة"),
         Collections.emptyList(),
         "609 curtains song query no rescue ar");
        eq(gateExplicit("Fairuz curtain",
         "fairuz behind the curtain"),
         Collections.emptyList(),
         "609 curtains song query no rescue latin");
        eq(gateExplicit("Fairuz window curtain",
         "فيروز ستارة الليل"),
         Collections.emptyList(),
         "609 night query no rescue latin");
        eq(gateExplicit("פיירוז וילונות",
         "פיירוז מאחורי הוילון"),
         Collections.emptyList(),
         "609 curtains song query no rescue he");
        eq(gateExplicit("Fairuz curtain",
         "פיירוז וילון הלילה"),
         Collections.emptyList(),
         "609 night query no rescue he");
        eq(gateExplicit("فيروز خلف الستارة",
         "فيروز خلف الستارة"),
         Arrays.asList("فيروز خلف الستارة"),
         "609 curtains song query own song ar");
        eq(gateExplicit("فيروز ستارة الليل",
         "فيروز ستارة الليل"),
         Arrays.asList("فيروز ستارة الليل"),
         "609 night query own song ar");
        eq(gateExplicit("Fairuz behind the curtain",
         "fairuz behind the curtain"),
         Arrays.asList("Fairuz behind the curtain"),
         "609 curtains song query own song latin");
        eq(gateExplicit("פיירוז מאחורי הוילון",
         "פיירוז מאחורי הוילון"),
         Arrays.asList("פיירוז מאחורי הוילון"),
         "609 curtains song query own song he");
        eq(gateExplicit("פיירוז וילון הלילה",
         "פיירוז וילון הלילה"),
         Arrays.asList("פיירוז וילון הלילה"),
         "609 night query own song he");
        ok(!Net.curtainsExplicitQuery(
         "فيروز خلف الستارة"),
         "609 curtains song not explicit ar");
        ok(!Net.curtainsExplicitQuery(
         "فيروز ستارة الليل"),
         "609 night not explicit ar");
        ok(!Net.curtainsExplicitQuery(
         "fairuz behind the curtain"),
         "609 curtains song not explicit latin");
        ok(!Net.curtainsExplicitQuery(
         "פיירוז מאחורי הוילון"),
         "609 curtains song not explicit he");
        ok(!Net.curtainsExplicitQuery(
         "פיירוז וילון הלילה"),
         "609 night not explicit he");
        ok(Net.curtainsExplicitQuery("فيروز ستارة"),
         "609 curtains bare ar explicit");
        ok(Net.curtainsExplicitQuery("فيروز ستائر"),
         "609 curtains bare ar plural explicit");
        ok(Net.curtainsExplicitQuery(
         "فيروز ستارة نافذة"),
         "609 window ar explicit");
        ok(Net.curtainsExplicitQuery("פיירוז וילונות"),
         "609 curtains bare he explicit");
        ok(Net.curtainsExplicitQuery("פיירוז בוילונות"),
         "609 curtains prefixed he explicit");
        ok(Net.curtainsExplicitQuery(
         "פיירוז וילון חלון"),
         "609 window he explicit");
        ok(Net.curtainsExplicitQuery("fairuz curtain"),
         "609 curtains bare latin explicit");
        ok(Net.curtainsExplicitQuery("fairuz curtains"),
         "609 curtains bare latin plural explicit");
        ok(Net.curtainsExplicitQuery(
         "fairuz window curtain"),
         "609 window bare latin explicit");
        // וילון וחלון במילים נפרדות בסדר ההפוך
        // הן שתי משפחות; תת־צורת החלון היא
        // וילונות בלבד, בכל כתב, וצירוף
        // מנעול־דלת אינו בקשת וילונות
        ok(Net.curtainsExplicitQuery(
         "fairuz curtain window")
         && Net.windowsExplicitQuery(
          "fairuz curtain window"),
         "609 curtain window two families explicit");
        ok(Net.curtainsExplicitQuery("פיירוז חלון וילון")
         && Net.windowsExplicitQuery("פיירוז חלון וילון"),
         "609 window curtain he two families explicit");
        ok(Net.curtainsExplicitQuery("فيروز شباك ستارة")
         && Net.windowsExplicitQuery("فيروز شباك ستارة"),
         "609 window curtain ar two families explicit");
        ok(Net.curtainsExplicitQuery(
         "fairuz window curtain")
         && !Net.windowsExplicitQuery(
          "fairuz window curtain"),
         "609 window curtain subform only curtains");
        ok(Net.curtainsExplicitQuery("פיירוז וילון חלון")
         && !Net.windowsExplicitQuery("פיירוז וילון חלון"),
         "609 window curtain he subform only curtains");
        ok(Net.curtainsExplicitQuery("فيروز ستارة نافذة")
         && !Net.windowsExplicitQuery("فيروز ستارة نافذة"),
         "609 window curtain ar subform only curtains");
        ok(!Net.curtainsExplicitQuery(
         "fairuz door lock"),
         "609 door-lock not curtains explicit latin");
        ok(!Net.curtainsExplicitQuery("פיירוז מנעול דלת"),
         "609 door-lock not curtains explicit he");
        ok(!Net.windowsExplicitQuery("fairuz curtain"),
         "609 curtain not windows explicit latin");
        ok(!Net.curtainsExplicitQuery("fairuz window"),
         "609 window not curtains explicit latin");
        ok(!Net.mirrorsExplicitQuery("fairuz curtain"),
         "609 curtain not mirrors explicit latin");
        ok(!Net.curtainsExplicitQuery("fairuz mirror"),
         "609 mirror not curtains explicit latin");

        // וילונות אינן גרסה קצרה, גם וילון קצר
        // כמוצר
        String[] notShort = {"Fairuz curtain",
         "Fairuz curtains", "Fairuz window curtain",
         "Fairuz short curtain",
         "Fairuz short curtains",
         "Fairuz short window curtain",
         "فيروز ستارة", "فيروز ستارة قصيرة",
         "فيروز ستائر قصيرة",
         "فيروز ستارة نافذة قصيرة",
         "فيروز ستائر نافذة قصيرة",
         "פיירוז וילון", "פיירוז וילון קצר",
         "פיירוז וילונות קצרים",
         "פיירוז וילון חלון קצר",
         "פיירוז וילונות חלון קצרים"};
        for (String t : notShort) {
            ok(!Logic.hasShortVersionMarker(song(t)),
             "609 curtains not short marker " + t);
        }
        ok(!Logic.wantsShortVersionQuery(
         "fairuz window curtain"),
         "609 curtains not short query");
        ok(!Logic.wantsShortVersionQuery("פיירוז וילונות"),
         "609 curtains not short query he");
        ok(!Logic.wantsShortVersionQuery(
         "فيروز ستارة نافذة"),
         "609 window not short query ar");
        return count;
    }
}
