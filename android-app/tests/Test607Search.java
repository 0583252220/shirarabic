package com.shirarabic.app;
import java.util.*;
// Search tests 60.7 (search only, no version bump):
// windows (شباك/الشباك/شبابيك/الشبابيك/نافذة/
// النافذة/نوافذ/النوافذ/شباك زجاجي/صورة شباك,
// window/windows/glass window/window photo,
// חלון/חלונות/החלון/החלונות/בחלון/לחלון/
// חלון זכוכית/תמונת חלון) on the singer's name,
// closed uniformly in Net (gate/suggestions/
// albums/artist page) in every script, as a
// family separate from all 26 previous families
// up to doors: a window request does not rescue
// door/lock/key/flashlight/lamp/candles/magnets/
// makeup/umbrella/perfume etc. or vice versa,
// and a request for two families keeps both;
// door and window in separate words are two
// families. Song words stay: على الشباك/شباك
// الحبيب/شباك مفتوح, by the window/at the
// window/open window, על החלון/חלון פתוח;
// bare شباك/window/חלון are commercial forms.
public final class Test607Search {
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
        for (Song s : Net.windowsArabicOnly(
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
        // חלונות על שם הזמר נדחים בכל כתב, כולל
        // תחיליות מחוברות, סמיכות شباك فيروز/
        // חלונות פיירוז וצורת صورة شباك/תמונת
        // חלון; شباك زجاجي/glass window/חלון
        // זכוכית תת־צורה, ונافذة/نوافذ נרדפות
        String[] noise = {"فيروز شباك",
         "فيروز الشباك", "شباك فيروز",
         "فيروز شبابيك", "فيروز الشبابيك",
         "شبابيك فيروز", "فيروز نافذة",
         "فيروز النافذة", "نافذة فيروز",
         "فيروز نوافذ", "فيروز النوافذ",
         "فيروز شباك زجاجي",
         "فيروز الشباك الزجاجي",
         "شباك زجاجي فيروز",
         "فيروز شبابيك زجاجية",
         "فيروز الشبابيك الزجاجية",
         "فيروز نافذة زجاجية",
         "فيروز نوافذ زجاجية",
         "فيروز صورة شباك", "فيروز صور شباك",
         "فيروز صورة الشباك",
         "فيروز صورة شبابيك",
         "فيروز صورة نافذة",
         "فيروز صورة نوافذ",
         "فيروز صورة شباك زجاجي",
         "فيروز صورة شبابيك زجاجية",
         "فيروز بالشباك", "فيروز والشبابيك",
         "فيروز للشباك", "فيروز بشباك",
         "فيروز بشباك زجاجي",
         "فيروز وبشبابيك زجاجية",
         "فيروز بالنافذة", "فيروز شباك ذهبي",
         "فيروز شبابيك فضية",
         "Fairuz window", "Fairuz windows",
         "Fairuz glass window",
         "Fairuz glass windows",
         "Fairuz window photo",
         "Fairuz windows photo",
         "Fairuz glass window photo",
         "Fairuz glass windows photo",
         "Fairuz silver windows",
         "פיירוז חלון", "פיירוז חלונות",
         "פיירוז החלון", "פיירוז החלונות",
         "פיירוז בחלון", "פיירוז לחלון",
         "פיירוז בחלונות", "פיירוז והחלונות",
         "פיירוז ובהחלונות",
         "פיירוז חלון זכוכית",
         "פיירוז חלונות זכוכית",
         "פיירוז בחלון זכוכית",
         "פיירוז תמונת חלון",
         "פיירוז תמונות חלונות",
         "פיירוז תמונת החלונות",
         "פיירוז תמונת חלון זכוכית",
         "פיירוז תמונת חלונות זכוכית"};
        for (String t : noise) {
            ok(Net.windowsNoiseHit(t, "פיירוז"),
             "607 windows noise " + t);
            ok(Net.windowsPlaylistNoise(t, "פיירוז"),
             "607 windows album " + t);
            eq(gate(t, "فيروز", "פיירוז"),
             Collections.emptyList(),
             "607 windows gate " + t);
        }
        eq(Net.windowsCleanSuggestions(Arrays.asList(
         "فيروز شباك", "Fairuz windows",
         "פיירוז חלונות", "Fairuz glass window",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("فيروز نسم علينا الهوى"),
         "607 windows suggestions");
        ok(Net.windowsAwareScore(
         song("Fairuz glass window"),
         "فيروز", "פיירוז") == -100,
         "607 windows score noise");
        ok(Net.windowsAwareScore(
         song("Fairuz glass window"),
         "فيروز شباك زجاجي", "fairuz glass window")
         != -100,
         "607 windows score explicit kept");
        ok(!Net.windowsPlaylistBelongs(
         "ألبوم فيروز شباك", "", "فيروز", "פיירוז",
         false), "607 windows artist album ar");
        ok(!Net.windowsPlaylistBelongs(
         "אלבום פיירוז חלונות", "", "فيروز", "פיירוז",
         false), "607 windows artist album he");
        ok(!Net.windowsPlaylistBelongs(
         "Fairuz glass window album", "", "فيروز",
         "פיירוז", false),
         "607 windows artist album latin");
        ok(!Net.windowsPlaylistBelongs(
         "ألبوم فيروز صورة شباك", "", "فيروز",
         "פיירוז", false),
         "607 windows artist album photo");
        ok(!Net.windowsPlaylistBelongs(
         "אלבום פיירוז חלון זכוכית", "", "فيروز",
         "פיירוז", false),
         "607 windows artist album glass");
        ok(Net.windowsPlaylistBelongs(
         "ألبوم فيروز شباك", "", "فيروز", "פיירוז",
         true),
         "607 windows artist album explicit kept");
        ok(Net.windowsPlaylistBelongs(
         "אלבום פיירוז חלונות", "", "فيروز", "פיירוז",
         true),
         "607 windows artist album he explicit kept");
        ok(Net.windowsPlaylistBelongs(
         "ألبوم فيروز نسم علينا الهوى", "", "فيروز",
         "פיירוז", false),
         "607 windows artist album real kept");
        ok(Net.windowsPlaylistBelongs(
         "ألبום فيروز نسم تصميم الشباك", "",
         "فيروز", "פיירוז", false),
         "607 windows artist album credit kept");
        ok(Net.windowsPlaylistBelongs(
         "אלבום פיירוז נסם עיצוב חלונות", "",
         "فيروز", "פיירוז", false),
         "607 windows artist album he credit kept");
        ok(!Net.windowsPlaylistNoise(
         "ألبوم فيروز نسم تصميم الشباك", "فيروز"),
         "607 windows album credit not noise");
        ok(Net.windowsPlaylistNoise(
         "ألبوم فيروز شباك", "פיירוז דלת"),
         "607 windows album door not rescue");
        ok(Net.windowsPlaylistNoise(
         "ألبوم فيروز شباك", "fairuz door lock"),
         "607 windows album door-lock not rescue");
        ok(!Net.windowsPlaylistNoise(
         "ألبوم فيروز شباك", "פיירוז חלון"),
         "607 windows album explicit kept");
        ok(Net.windowsPlaylistNoise(
         "ألبوم فيروز باب", "פיירוז חלון"),
         "607 door album windows not rescue");
        ok(Net.windowsPlaylistNoise(
         "ألبوم فيروز قفل", "fairuz window"),
         "607 lock album windows not rescue");

        // בקשה מפורשת בכל כתב נשמרת בין־כתבית
        // ובין יחיד לרבים, כולל glass window/
        // חלון זכוכית, نافذة/نوافذ וצורת תמונה
        String[][] explicit = {
         {"فيروز شباك", "fairuz window"},
         {"Fairuz windows", "פיירוז חלונות"},
         {"פיירוז חלון", "فيروز شباك"},
         {"فيروز شبابيك", "פיירוז בחלונות"},
         {"فيروز صورة شباك", "fairuz window"},
         {"Fairuz window photo",
          "פיירוז תמונות חלונות"},
         {"פיירוז בחלונות", "fairuz windows"},
         {"شباك فيروز", "fairuz window"},
         {"פיירוז החלונות", "fairuz window"},
         {"Fairuz window", "פיירוז חלונות"},
         {"فيروز شباك", "fairuz windows"},
         {"פיירוז חלונות", "فيروز شباك"},
         {"فيروز نافذة", "fairuz window"},
         {"Fairuz windows", "فيروز نوافذ"},
         {"פיירוז חלון", "فيروز نافذة"},
         {"فيروز شباك زجاجي",
          "fairuz glass window"},
         {"Fairuz glass window",
          "פיירוז חלון זכוכית"},
         {"פיירוז חלון זכוכית",
          "فيروز شباك زجاجي"},
         {"فيروز شبابيك زجاجية",
          "fairuz glass windows"},
         {"Fairuz glass windows",
          "פיירוז חלונות זכוכית"},
         {"פיירוז חלונות זכוכית",
          "fairuz glass window"},
         {"فيروز صورة شباك زجاجي",
          "fairuz glass window photo"}};
        for (String[] e : explicit) {
            ok(!Net.windowsNoiseHit(e[0], e[1]),
             "607 windows explicit noise " + e[0]
             + " <- " + e[1]);
            eq(gateExplicit(e[0], e[1]),
             Arrays.asList(e[0]),
             "607 windows explicit gate " + e[0]
             + " <- " + e[1]);
        }
        eq(Net.windowsCleanSuggestions(Arrays.asList(
         "فيروز صورة شباك", "فيروز نسم علينا الهوى"),
         "fairuz window"),
         Arrays.asList("فيروز صورة شباك",
          "فيروز نسم علينا الهوى"),
         "607 windows explicit suggestions kept");
        // הצעות כשהקורא שלח רק שאילתה מומרת ישנה
        // (window→ويندوو, windows→ويندووس,
        // glass window→جلاسس ويندوو, חלון→حلون,
        // חלונות→حلونوت, החלון→هحلون, בחלון→
        // بحلون, לחלון→لحلون, חלון זכוכית→حلون
        // زكوكيت); צירוף־שיר מומר אינו מציל חלון
        String[][] converted = {
         {"فيروز شباك", "فيروز ويندوو"},
         {"Fairuz windows", "فيروز ويندووس"},
         {"فيروز شبابيك", "فيروز حلونوت"},
         {"פיירוז חלונות", "فيروز بحلون"},
         {"Fairuz window", "فيروز حلون"},
         {"فيروز صورة شباك", "فيروز ويندوو"},
         {"Fairuz glass window",
          "فيروز جلاسس ويندوو"},
         {"Fairuz glass windows",
          "فيروز جلاسس ويندووس"},
         {"פיירוז חלון", "فيروز هحلونوت"},
         {"فيروز شباك زجاجي",
          "فيروز حلون زكوكيت"},
         {"פיירוז חלונות", "فيروز لحلون"}};
        for (String[] e : converted) {
            eq(Net.windowsCleanSuggestions(
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"),
             "607 windows converted sugg " + e[0]
             + " <- " + e[1]);
        }
        String[][] convertedSong = {
         {"فيروز شباك", "فيروز ات ويندوو"},
         {"Fairuz window", "فيروز وبين ويندوو"},
         {"פיירוז חלונות", "فيروز على الشباك"},
         {"Fairuz glass window",
          "فيروز على هحلون"},
         {"Fairuz window", "فيروز حلون فتوح"},
         {"פיירוז חלונות", "فيروز شباك الحبيب"}};
        for (String[] e : convertedSong) {
            eq(Net.windowsCleanSuggestions(
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList("فيروز نسم علينا الهوى"),
             "607 windows converted song sugg "
             + e[0] + " <- " + e[1]);
        }
        ok(!Net.windowsPlaylistNoise(
         "ألبوم فيروز صورة شباك",
         "fairuz window"),
         "607 windows explicit album kept");
        // בקשה מפורשת לשתי משפחות שומרת את
        // שתיהן, כולל דלת/מפתח/מחזיק־מפתחות/
        // חולייה/טבעת/תכשיטים/פנס/מנורה/נרות/
        // פמוטים/מגנטים/איפור/מטרייה וכל
        // חלקי־הלבוש, וגם לבושם/אופנה; מנעול
        // במילים נפרדות (windows lock/lock
        // window) בנפרד למטה
        String[] otherFamily = {"door", "key",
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
            String q = "fairuz window " + f;
            eq(gate("Fairuz window " + f,
             Net.familyQueryToArabic(q,
              Logic.queryToArabic(q)), q),
             Arrays.asList("Fairuz window " + f),
             "607 windows+" + f
             + " explicit both kept");
        }
        eq(gateExplicit("Fairuz windows lock",
         "fairuz windows lock"),
         Arrays.asList("Fairuz windows lock"),
         "607 windows+lock explicit both kept");
        eq(gateExplicit("Fairuz lock window",
         "fairuz lock window"),
         Arrays.asList("Fairuz lock window"),
         "607 lock+windows explicit both kept");
        eq(gateExplicit("Fairuz door window",
         "fairuz door window"),
         Arrays.asList("Fairuz door window"),
         "607 door+window explicit both kept");
        eq(gateExplicit("Fairuz window door",
         "fairuz window door"),
         Arrays.asList("Fairuz window door"),
         "607 window+door explicit both kept");
        eq(gateExplicit("פיירוז חלון מפתח",
         "פיירוז חלון מפתח"),
         Arrays.asList("פיירוז חלון מפתח"),
         "607 windows+key he explicit both kept");
        eq(gateExplicit("פיירוז חלון פנס",
         "פיירוז חלון פנס"),
         Arrays.asList("פיירוז חלון פנס"),
         "607 windows+flashlight he explicit both kept");
        eq(gateExplicit("פיירוז חלון מנורה",
         "פיירוז חלון מנורה"),
         Arrays.asList("פיירוז חלון מנורה"),
         "607 windows+lamp he explicit both kept");
        eq(gateExplicit("פיירוז חלונות דלתות",
         "פיירוז חלונות דלתות"),
         Arrays.asList("פיירוז חלונות דלתות"),
         "607 windows+doors he explicit both kept");
        eq(gateExplicit("פיירוז דלת חלון",
         "פיירוז דלת חלון"),
         Arrays.asList("פיירוז דלת חלון"),
         "607 door+window he explicit both kept");
        eq(gateExplicit("فيروز شباك مفتاح",
         "فيروز شباك مفتاح"),
         Arrays.asList("فيروز شباك مفتاح"),
         "607 windows+key ar explicit both kept");
        eq(gateExplicit("فيروز شباك كشاف",
         "فيروز شباك كشاف"),
         Arrays.asList("فيروز شباك كشاف"),
         "607 windows+flashlight ar explicit both kept");
        eq(gateExplicit("فيروز شبابيك أبواب",
         "فيروز شبابيك أبواب"),
         Arrays.asList("فيروز شبابيك أبواب"),
         "607 windows+doors ar explicit both kept");
        eq(gateExplicit("Fairuz window perfume",
         "fairuz window perfume"),
         Arrays.asList("Fairuz window perfume"),
         "607 windows+perfume explicit both kept");
        eq(gateExplicit("Fairuz window fashion",
         "fairuz window fashion"),
         Arrays.asList("Fairuz window fashion"),
         "607 windows+fashion explicit both kept");

        // לא מצילה רעש אחר ולהפך, כולל דלתות
        // ומנעולים בשני הכיוונים, מפתח/פנס/
        // מנורה/נרות/פמוטים/מגנטים/איפור/בושם/
        // אופנה/תכשיטים/משקפי־שמש וכל המשפחות,
        // אחים ומילות־שיר
        String[][] other = {
         {"فيروز باب", "fairuz window"},
         {"Fairuz window", "fairuz door"},
         {"פיירוז דלת", "פיירוז חלון"},
         {"פיירוז חלון", "פיירוז דלת"},
         {"فيروز أبواب", "fairuz windows"},
         {"Fairuz windows", "fairuz doors"},
         {"فيروز قفل", "fairuz window"},
         {"Fairuz window", "fairuz lock"},
         {"פיירוז מנעול", "פיירוז חלון"},
         {"פיירוז חלון", "פיירוז מנעול"},
         {"فيروز قفل باب", "fairuz window"},
         {"Fairuz window", "fairuz door lock"},
         {"فيروز مفتاح", "fairuz window"},
         {"Fairuz window", "fairuz key"},
         {"פיירוז מפתח", "פיירוז חלון"},
         {"פיירוז חלון", "פיירוז מפתח"},
         {"فيروز سلسلة مفاتيح", "fairuz window"},
         {"Fairuz window", "fairuz keychain"},
         {"فيروز سلسلة", "fairuz window"},
         {"Fairuz window", "fairuz chain"},
         {"فيروز خاتم", "fairuz window"},
         {"Fairuz window", "fairuz ring"},
         {"فيروز كشاف", "fairuz window"},
         {"Fairuz window", "fairuz flashlight"},
         {"פיירוז פנסים", "פיירוז חלונות"},
         {"פיירוז חלונות", "פיירוז פנסים"},
         {"فيروز مصباح", "fairuz window"},
         {"Fairuz window", "fairuz lamp"},
         {"فيروز شمعة", "fairuz window"},
         {"Fairuz window", "fairuz candle"},
         {"פיירוז נרות", "פיירוז חלונות"},
         {"פיירוז חלונות", "פיירוז נרות"},
         {"فيروز شمعدان", "fairuz window"},
         {"Fairuz window", "fairuz candlestick"},
         {"فيروز مغناطيس", "fairuz window"},
         {"Fairuz window", "fairuz magnet"},
         {"פיירוז מגנטים", "פיירוז חלונות"},
         {"فيروز مكياج", "fairuz window"},
         {"Fairuz window", "fairuz makeup"},
         {"فيروز عطر", "fairuz window"},
         {"Fairuz window", "fairuz perfume"},
         {"فيروز أزياء", "fairuz windows"},
         {"Fairuz windows", "fairuz fashion"},
         {"פיירוז בושם", "פיירוז חלונות"},
         {"פיירוז חלונות", "פיירוז אופנה"},
         {"פיירוז איפור", "פיירוז חלון"},
         {"فيروز نظارات شمسية", "fairuz window"},
         {"Fairuz window", "fairuz sunglasses"},
         {"פיירוז משקפי שמש", "פיירוז חלונות"},
         {"فيروز ملصقات", "fairuz window"},
         {"Fairuz window", "fairuz sticker"},
         {"Fairuz wallpaper", "fairuz windows"},
         {"Fairuz windows", "fairuz wallpaper"},
         {"فيروز صور", "fairuz window"},
         {"Fairuz window", "fairuz photos"},
         {"فيروز صورة شباك", "فيروز صور"},
         {"Fairuz design", "fairuz window design"},
         {"فيروز تصميم", "فيروز تصميم الشباك"},
         {"פיירוז עיצוב", "פיירוז עיצוב חלונות"},
         {"فيروز شباك مقابلة", "fairuz window"},
         {"Fairuz window", "fairuz interview"},
         {"فيروز شباك ملصقات", "fairuz window"},
         {"فيروز مظلة", "fairuz window"},
         {"Fairuz window", "fairuz umbrella"},
         {"فيروز مجوهرات", "fairuz windows"},
         {"Fairuz windows", "fairuz jewelry"},
         {"فيروز أقراط", "fairuz window"},
         {"Fairuz window", "fairuz earrings"},
         {"فيروز أحذية", "fairuz window"},
         {"Fairuz window", "fairuz shoes"},
         {"فيروز حقائب", "fairuz windows"},
         {"Fairuz windows", "fairuz handbag"},
         {"فيروز ساعات", "fairuz window"},
         {"Fairuz window", "fairuz watch"},
         {"فيروز قبعات", "fairuz windows"},
         {"Fairuz windows", "fairuz hat"},
         {"فيروز قميص", "fairuz window"},
         {"Fairuz window", "fairuz shirt"},
         {"فيروز فستان", "fairuz windows"},
         {"Fairuz windows", "fairuz dress"},
         {"فيروز بناطيل", "fairuz window"},
         {"Fairuz window", "fairuz pants"},
         {"فيروز معاطف", "fairuz windows"},
         {"Fairuz windows", "fairuz coat"},
         {"فيروز أوشحة", "fairuz window"},
         {"Fairuz window", "fairuz scarf"},
         {"فيروز قفازات", "fairuz windows"},
         {"Fairuz windows", "fairuz gloves"},
         {"فيروز جوارب", "fairuz window"},
         {"Fairuz window", "fairuz socks"},
         {"فيروز أحزمة", "fairuz windows"},
         {"Fairuz windows", "fairuz belts"},
         {"فيروز ربطات عنق", "fairuz window"},
         {"Fairuz window", "fairuz ties"},
         {"فيروز محافظ", "fairuz windows"},
         {"Fairuz windows", "fairuz wallets"},
         {"פיירוז נעליים", "פיירוז חלונות"},
         {"פיירוז חלונות", "פיירוז תיקים"},
         {"פיירוז חלונות", "פיירוז שעונים"},
         {"פיירוז חלון", "פיירוז כובעים"},
         {"פיירוז חולצות", "פיירוז חלון"},
         {"פיירוז חלון", "פיירוז שמלות"},
         {"פיירוז מכנסיים", "פיירוז חלונות"},
         {"פיירוז חלונות", "פיירוז מעילים"},
         {"פיירוז צעיפים", "פיירוז חלון"},
         {"פיירוז חלון", "פיירוז כפפות"},
         {"פיירוז גרביים", "פיירוז חלונות"},
         {"פיירוז חלונות", "פיירוז חגורות"},
         {"פיירוז עניבות", "פיירוז חלון"},
         {"פיירוז חלון", "פיירוז ארנקים"},
         {"פיירוז מטרייה", "פיירוז חלונות"},
         {"פיירוז חלונות", "פיירוז תכשיטים"},
         {"פיירוז פמוטים", "פיירוז חלון"},
         {"פיירוז מנורה", "פיירוז חלונות"}};
        for (String[] e : other) {
            eq(gateExplicit(e[0], e[1]),
             Collections.emptyList(),
             "607 windows other gate " + e[0]
             + " <- " + e[1]);
            eq(Net.windowsCleanSuggestions(
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList("فيروز نسم علينا الهوى"),
             "607 windows other sugg " + e[0]
             + " <- " + e[1]);
        }

        // כוונות בלי ערבית מזויפת, לכל צורה בנפרד
        String[][] intent = {
         {"fairuz window", "شباك", "ويندوو"},
         {"fairuz windows", "شبابيك", "ويندووس"},
         {"fairuz glass window", "شباك زجاجي",
          "جلاسس"},
         {"fairuz glass windows", "شبابيك زجاجية",
          "جلاسس"},
         {"פיירוז חלון", "شباك", "حلون"},
         {"פיירוז חלונות", "شبابيك", "حلونوت"},
         {"פיירוז החלון", "شباك", "حلون"},
         {"פיירוז החלונות", "شبابيك", "حلونوت"},
         {"פיירוז בחלון", "شباك", "حلون"},
         {"פיירוז לחלון", "شباك", "حلون"},
         {"פיירוז חלון זכוכית", "شباك زجاجي",
          "زكوكيت"},
         {"פיירוז חלונות זכוכית", "شبابيك زجاجية",
          "زكوكيت"},
         {"fairuz window photo", "صورة شباك",
          "ويندوو"},
         {"fairuz windows photo", "صورة شبابيك",
          "ويندووس"},
         {"fairuz glass window photo",
          "صورة شباك زجاجي", "جلاسس"},
         {"פיירוז תמונת חלון", "صورة شباك",
          "حلون"},
         {"פיירוז תמונות חלונות", "صورة شبابيك",
          "حلونوت"},
         {"fairuz window design", "تصميم الشباك",
          "ويندوو"},
         {"fairuz windows design",
          "تصميم الشبابيك", "ويندووس"},
         {"fairuz glass window design",
          "تصميم الشباك الزجاجي", "جلاسس"},
         {"פיירוז עיצוב חלון", "تصميم الشباك",
          "حلون"},
         {"פיירוז עיצוב חלונות",
          "تصميم الشبابيك", "حلونوت"}};
        for (String[] e : intent) {
            String got = Net.windowsQueryToArabic(
             e[0], Logic.queryToArabic(e[0]));
            ok(got.contains(e[1]),
             "607 windows intent " + e[0]
             + " -> " + got);
            ok(!got.contains(e[2]),
             "607 windows intent no fake " + e[0]
             + " -> " + got);
            String fam = Net.familyQueryToArabic(
             e[0], Logic.queryToArabic(e[0]));
            ok(fam.contains(e[1]) && !fam.contains(e[2]),
             "607 windows family intent " + e[0]
             + " -> " + fam);
        }
        ok(Net.windowsQueryToArabic("فيروز شباك",
         Logic.queryToArabic("فيروز شباك"))
         .contains("شباك"),
         "607 windows intent arabic kept");
        ok(Net.windowsQueryToArabic(
         "فيروز شبابيك",
         Logic.queryToArabic("فيروز شبابيك"))
         .contains("شبابيك"),
         "607 windows intent arabic plural kept");
        ok(Net.windowsQueryToArabic("فيروز نافذة",
         Logic.queryToArabic("فيروز نافذة"))
         .contains("نافذة"),
         "607 windows intent nafidha kept");
        ok(Net.windowsQueryToArabic("فيروز نوافذ",
         Logic.queryToArabic("فيروز نوافذ"))
         .contains("نوافذ"),
         "607 windows intent nawafidh kept");
        ok(Net.windowsQueryToArabic(
         "فيروز نافذة زجاجية",
         Logic.queryToArabic("فيروز نافذة زجاجية"))
         .contains("نافذة زجاجية"),
         "607 windows intent nafidha glass kept");
        String doorAr = Net.familyQueryToArabic(
         "fairuz door",
         Logic.queryToArabic("fairuz door"));
        ok(doorAr.contains("باب")
         && !doorAr.contains("شباك"),
         "607 door intent not windows " + doorAr);
        String winAr = Net.familyQueryToArabic(
         "fairuz window",
         Logic.queryToArabic("fairuz window"));
        ok(winAr.contains("شباك")
         && !winAr.contains("باب"),
         "607 window intent not doors " + winAr);
        // שתי משפחות בכוונה אחת, כולל דלת
        // במילים נפרדות, בלי למחוק صورة של
        // משפחה אחרת
        String twoFam = Net.familyQueryToArabic(
         "fairuz window key",
         Logic.queryToArabic("fairuz window key"));
        ok(twoFam.contains("شباك")
         && twoFam.contains("مفتاح"),
         "607 windows intent two families " + twoFam);
        String twoDoor = Net.familyQueryToArabic(
         "fairuz door window",
         Logic.queryToArabic("fairuz door window"));
        ok(twoDoor.contains("باب")
         && twoDoor.contains("شباك"),
         "607 door window intent two " + twoDoor);
        String twoDoor2 = Net.familyQueryToArabic(
         "fairuz window door",
         Logic.queryToArabic("fairuz window door"));
        ok(twoDoor2.contains("شباك")
         && twoDoor2.contains("باب"),
         "607 window door intent two " + twoDoor2);
        String twoFamHe = Net.familyQueryToArabic(
         "פיירוז חלון מנורה",
         Logic.queryToArabic("פיירוז חלון מנורה"));
        ok(twoFamHe.contains("شباك")
         && twoFamHe.contains("مصباح"),
         "607 windows intent two families he "
         + twoFamHe);
        String twoFlash = Net.familyQueryToArabic(
         "fairuz window flashlight",
         Logic.queryToArabic(
          "fairuz window flashlight"));
        ok(twoFlash.contains("شباك")
         && twoFlash.contains("كشاف"),
         "607 windows intent flashlight " + twoFlash);
        String photoOther = Net.familyQueryToArabic(
         "fairuz chain photo window",
         Logic.queryToArabic(
          "fairuz chain photo window"));
        ok(photoOther.contains("صورة سلسلة")
         && photoOther.contains("شباك"),
         "607 windows intent chain photo kept "
         + photoOther);
        String photoOther2 = Net.familyQueryToArabic(
         "fairuz window photo chain",
         Logic.queryToArabic(
          "fairuz window photo chain"));
        ok(photoOther2.contains("صورة شباك")
         && photoOther2.contains("سلسلة"),
         "607 windows intent window photo kept "
         + photoOther2);
        // צירוף־שיר אינו כוונת חלון מסחרי
        String songAr = Net.familyQueryToArabic(
         "fairuz by the window",
         Logic.queryToArabic(
          "fairuz by the window"));
        ok(songAr.contains("على الشباك"),
         "607 windows intent song kept " + songAr);
        String atAr = Net.familyQueryToArabic(
         "fairuz at the window",
         Logic.queryToArabic("fairuz at the window"));
        ok(atAr.contains("عند الشباك"),
         "607 at-window intent kept " + atAr);
        String openAr = Net.familyQueryToArabic(
         "fairuz open window",
         Logic.queryToArabic("fairuz open window"));
        ok(openAr.contains("شباك مفتوح"),
         "607 open intent kept " + openAr);
        String songHe = Net.familyQueryToArabic(
         "פיירוז על החלון",
         Logic.queryToArabic("פיירוז על החלון"));
        ok(songHe.contains("على الشباك"),
         "607 windows intent song he kept " + songHe);
        String openHe = Net.familyQueryToArabic(
         "פיירוז חלון פתוח",
         Logic.queryToArabic("פיירוז חלון פתוח"));
        ok(openHe.contains("شباك مفتوح"),
         "607 open he intent kept " + openHe);

        // עוברים: שיר אמיתי, פריד חכאית גרמי,
        // אקפלה, שמע־בלבד, radio edit, קרדיט־עיצוב,
        // מילה־בשיר
        String[] keep = {"فيروز نسم علينا الهوى",
         "فيروز نسم علينا الهوى بدون موسيقى",
         "فيروز صوت فقط", "Fairuz radio edit",
         "Fairuz a cappella", "פיירוז אקפלה",
         "فيروز نسم علينا الهوى تصميم الشباك",
         "Fairuz window design",
         "Fairuz windows design",
         "Fairuz glass window design",
         "פיירוז עיצוב חלונות", "פיירוז עיצוב חלון",
         "فيروز على الشباك", "فيروز عند الشباك",
         "فيروز على الشبابيك",
         "فيروز شباك الحبيب",
         "فيروز شباك حبيبي",
         "فيروز على النافذة",
         "فيروز شباك مفتوح",
         "فيروز نافذة مفتوحة",
         "Fairuz by the window",
         "Fairuz at the window",
         "Fairuz open window",
         "Fairuz open windows",
         "פיירוז על החלון", "פיירוז ליד החלון",
         "פיירוז חלון פתוח",
         "פיירוז חלונות פתוחים",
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
            ok(!Net.windowsNoiseHit(k, "פיירוז"),
             "607 windows keep noise " + k);
            eq(gate(k, "فيروز", "פיירוז"),
             Arrays.asList(k),
             "607 windows keep gate " + k);
        }
        // windowsill/windowpane/شباكي אינם חלון
        // מסחרי (רעש אחר ב־Logic עדיין יכול
        // לדחות אותם בשער, אבל לא כמשפחת חלונות)
        ok(!Net.windowsNoiseHit("Fairuz windowsill",
         "פיירוז"), "607 windowsill not windows");
        ok(!Net.windowsNoiseHit("Fairuz windowpane",
         "פיירוז"), "607 windowpane not windows");
        ok(!Net.windowsNoiseHit("فيروز شباكي",
         "פיירוז"), "607 possessive not windows");
        ok(!Net.windowsExplicitQuery(
         "fairuz windowsill"),
         "607 windowsill not explicit");
        ok(!Net.windowsExplicitQuery("فيروز شباكي"),
         "607 possessive not explicit");
        eq(gateExplicit("فريد الأطرش حكاية غرامي",
         "פריד אל־אטרש"),
         Arrays.asList("فريد الأطرش حكاية غرامي"),
         "607 windows farid gate kept");
        eq(Net.windowsCleanSuggestions(Arrays.asList(
         "Fairuz window design",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("Fairuz window design",
          "فيروز نسم علينا الهوى"),
         "607 windows credit suggestion kept");
        eq(Net.windowsCleanSuggestions(Arrays.asList(
         "Fairuz by the window",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("Fairuz by the window",
          "فيروز نسم علينا الهوى"),
         "607 windows song suggestion kept");
        eq(Net.windowsCleanSuggestions(Arrays.asList(
         "فيروز على الشباك",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("فيروز على الشباك",
          "فيروز نسم علينا الهوى"),
         "607 windows song ar suggestion kept");
        eq(Net.windowsCleanSuggestions(Arrays.asList(
         "فيروز شباك الحبيب",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("فيروز شباك الحبيب",
          "فيروز نسم علينا الهوى"),
         "607 habib suggestion kept");

        // מילה־בשיר בשאילתה לא מצילה חלון
        // מסחרי, אבל שיר צירוף־השיר עצמו עובר
        // בשאילתה שלו, וצורה חשופה כן בקשה
        eq(gateExplicit("فيروز شباك",
         "فيروز على الشباك"),
         Collections.emptyList(),
         "607 windows song query no rescue ar");
        eq(gateExplicit("Fairuz window",
         "fairuz by the window"),
         Collections.emptyList(),
         "607 windows song query no rescue latin");
        eq(gateExplicit("Fairuz glass window",
         "fairuz open window"),
         Collections.emptyList(),
         "607 open query no rescue latin");
        eq(gateExplicit("פיירוז חלונות",
         "פיירוז על החלון"),
         Collections.emptyList(),
         "607 windows song query no rescue he");
        eq(gateExplicit("Fairuz window",
         "פיירוז חלון פתוח"),
         Collections.emptyList(),
         "607 open query no rescue he");
        eq(gateExplicit("فيروز على الشباك",
         "فيروز على الشباك"),
         Arrays.asList("فيروز على الشباك"),
         "607 windows song query own song ar");
        eq(gateExplicit("فيروز شباك الحبيب",
         "فيروز شباك الحبيب"),
         Arrays.asList("فيروز شباك الحبيب"),
         "607 habib query own song ar");
        eq(gateExplicit("Fairuz by the window",
         "fairuz by the window"),
         Arrays.asList("Fairuz by the window"),
         "607 windows song query own song latin");
        eq(gateExplicit("Fairuz at the window",
         "fairuz at the window"),
         Arrays.asList("Fairuz at the window"),
         "607 at-window query own song latin");
        eq(gateExplicit("Fairuz open window",
         "fairuz open window"),
         Arrays.asList("Fairuz open window"),
         "607 open query own song latin");
        eq(gateExplicit("פיירוז על החלון",
         "פיירוז על החלון"),
         Arrays.asList("פיירוז על החלון"),
         "607 windows song query own song he");
        eq(gateExplicit("פיירוז חלון פתוח",
         "פיירוז חלון פתוח"),
         Arrays.asList("פיירוז חלון פתוח"),
         "607 open query own song he");
        ok(!Net.windowsExplicitQuery(
         "فيروز على الشباك"),
         "607 windows song not explicit ar");
        ok(!Net.windowsExplicitQuery(
         "فيروز شباك الحبيب"),
         "607 habib not explicit ar");
        ok(!Net.windowsExplicitQuery(
         "fairuz by the window"),
         "607 windows song not explicit latin");
        ok(!Net.windowsExplicitQuery(
         "fairuz at the window"),
         "607 at-window not explicit latin");
        ok(!Net.windowsExplicitQuery(
         "fairuz open window"),
         "607 open not explicit latin");
        ok(!Net.windowsExplicitQuery("פיירוז על החלון"),
         "607 windows song not explicit he");
        ok(!Net.windowsExplicitQuery(
         "פיירוז חלון פתוח"),
         "607 open not explicit he");
        ok(Net.windowsExplicitQuery("فيروز شباك"),
         "607 windows bare ar explicit");
        ok(Net.windowsExplicitQuery("فيروز شبابيك"),
         "607 windows bare ar plural explicit");
        ok(Net.windowsExplicitQuery("فيروز نافذة"),
         "607 nafidha bare ar explicit");
        ok(Net.windowsExplicitQuery("فيروز نوافذ"),
         "607 nawafidh bare ar explicit");
        ok(Net.windowsExplicitQuery(
         "فيروز شباك زجاجي"),
         "607 glass ar explicit");
        ok(Net.windowsExplicitQuery("פיירוז חלונות"),
         "607 windows bare he explicit");
        ok(Net.windowsExplicitQuery("פיירוז בחלון"),
         "607 windows prefixed he explicit");
        ok(Net.windowsExplicitQuery("פיירוז לחלון"),
         "607 windows prefixed he sing explicit");
        ok(Net.windowsExplicitQuery(
         "פיירוז חלון זכוכית"),
         "607 glass he explicit");
        ok(Net.windowsExplicitQuery("fairuz window"),
         "607 windows bare latin explicit");
        ok(Net.windowsExplicitQuery("fairuz windows"),
         "607 windows bare latin plural explicit");
        ok(Net.windowsExplicitQuery(
         "fairuz glass window"),
         "607 glass bare latin explicit");
        // דלת וחלון במילים נפרדות הן שתי
        // משפחות; צירוף מנעול־דלת אינו בקשת
        // חלונות ולהפך, בכל כתב
        ok(Net.windowsExplicitQuery(
         "fairuz door window")
         && Net.doorsExplicitQuery(
          "fairuz door window"),
         "607 door window two families explicit");
        ok(Net.windowsExplicitQuery(
         "fairuz window door")
         && Net.doorsExplicitQuery(
          "fairuz window door"),
         "607 window door two families explicit");
        ok(Net.windowsExplicitQuery("פיירוז דלת חלון")
         && Net.doorsExplicitQuery("פיירוז דלת חלון"),
         "607 door window he two families explicit");
        ok(Net.windowsExplicitQuery("فيروز باب شباك")
         && Net.doorsExplicitQuery("فيروز باب شباك"),
         "607 door window ar two families explicit");
        ok(!Net.windowsExplicitQuery(
         "fairuz door lock"),
         "607 door-lock not windows explicit latin");
        ok(!Net.windowsExplicitQuery("פיירוז מנעול דלת"),
         "607 door-lock not windows explicit he");
        ok(!Net.doorsExplicitQuery("fairuz window"),
         "607 window not doors explicit latin");
        ok(!Net.windowsExplicitQuery("fairuz door"),
         "607 door not windows explicit latin");

        // חלונות אינם גרסה קצרה, גם חלון קצר
        // כמוצר
        String[] notShort = {"Fairuz window",
         "Fairuz windows", "Fairuz glass window",
         "Fairuz short window",
         "Fairuz short windows",
         "Fairuz short glass window",
         "فيروز شباك", "فيروز شباك قصير",
         "فيروز شبابيك قصيرة",
         "فيروز نافذة قصيرة",
         "فيروز نوافذ قصيرة",
         "فيروز شباك زجاجي قصير",
         "فيروز شبابيك زجاجية قصيرة",
         "פיירוז חלון", "פיירוז חלון קצר",
         "פיירוז חלונות קצרים",
         "פיירוז חלון זכוכית קצר",
         "פיירוז חלונות זכוכית קצרים"};
        for (String t : notShort) {
            ok(!Logic.hasShortVersionMarker(song(t)),
             "607 windows not short marker " + t);
        }
        ok(!Logic.wantsShortVersionQuery(
         "fairuz glass window"),
         "607 windows not short query");
        ok(!Logic.wantsShortVersionQuery("פיירוז חלונות"),
         "607 windows not short query he");
        ok(!Logic.wantsShortVersionQuery(
         "فيروز شباك زجاجي"),
         "607 glass not short query ar");
        return count;
    }
}
