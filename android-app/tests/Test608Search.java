package com.shirarabic.app;
import java.util.*;
// Search tests 60.8 (search only, no version bump):
// mirrors (مرآة/المرآة/مرايا/المرايا/مرآة حائط/
// صورة مرآة, mirror/mirrors/wall mirror/mirror
// photo, מראה/מראות/המראה/המראות/במראות/מראת
// קיר/תמונת מראה) on the singer's name, closed
// uniformly in Net (gate/suggestions/albums/
// artist page) in every script, as a family
// separate from all 27 previous families up to
// windows: a mirror request does not rescue
// window/door/lock/key/flashlight/lamp/candles/
// magnets/makeup/umbrella/perfume etc. or vice
// versa, and a request for two families keeps
// both; window and mirror in separate words are
// two families. Song words stay: مرآة القلب/في
// المرآة, in the mirror, מראת הלב/במראה; bare
// مرآة/mirror/מראה are commercial forms, and
// مرأة (woman) is not a mirror.
public final class Test608Search {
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
        for (Song s : Net.mirrorsArabicOnly(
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
        // מראות על שם הזמר נדחות בכל כתב, כולל
        // תחיליות מחוברות, סמיכות مرآة فيروز/
        // מראות פיירוז וצורת صورة مرآة/תמונת
        // מראה; مرآة حائط/wall mirror/מראת קיר
        // תת־צורה, וכתיב مراه בלי همزة
        String[] noise = {"فيروز مرآة",
         "فيروز المرآة", "مرآة فيروز",
         "فيروز مرايا", "فيروز المرايا",
         "مرايا فيروز", "فيروز مراه",
         "فيروز المراه",
         "فيروز مرآة حائط",
         "فيروز مرآة الحائط",
         "مرآة حائط فيروز",
         "فيروز مرايا حائط",
         "فيروز مرايا الحائط",
         "فيروز صورة مرآة", "فيروز صور مرآة",
         "فيروز صورة المرآة",
         "فيروز صورة مرايا",
         "فيروز صورة مرآة حائط",
         "فيروز صورة مرايا حائط",
         "فيروز بالمرآة", "فيروز والمرايا",
         "فيروز للمرآة", "فيروز بمرآة",
         "فيروز بمرآة حائط",
         "فيروز وبمرايا حائط",
         "فيروز مرآة ذهبية",
         "فيروز مرايا فضية",
         "Fairuz mirror", "Fairuz mirrors",
         "Fairuz wall mirror",
         "Fairuz wall mirrors",
         "Fairuz mirror photo",
         "Fairuz mirrors photo",
         "Fairuz wall mirror photo",
         "Fairuz wall mirrors photo",
         "Fairuz silver mirrors",
         "פיירוז מראה", "פיירוז מראות",
         "פיירוז המראה", "פיירוז המראות",
         "פיירוז במראות", "פיירוז למראות",
         "פיירוז והמראות",
         "פיירוז ובהמראות",
         "פיירוז מראת קיר",
         "פיירוז מראות קיר",
         "פיירוז במראת קיר",
         "פיירוז תמונת מראה",
         "פיירוז תמונות מראות",
         "פיירוז תמונת המראות",
         "פיירוז תמונת מראת קיר",
         "פיירוז תמונת מראות קיר"};
        for (String t : noise) {
            ok(Net.mirrorsNoiseHit(t, "פיירוז"),
             "608 mirrors noise " + t);
            ok(Net.mirrorsPlaylistNoise(t, "פיירוז"),
             "608 mirrors album " + t);
            eq(gate(t, "فيروز", "פיירוז"),
             Collections.emptyList(),
             "608 mirrors gate " + t);
        }
        eq(Net.mirrorsCleanSuggestions(Arrays.asList(
         "فيروز مرآة", "Fairuz mirrors",
         "פיירוז מראות", "Fairuz wall mirror",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("فيروز نسم علينا الهوى"),
         "608 mirrors suggestions");
        ok(Net.mirrorsAwareScore(
         song("Fairuz wall mirror"),
         "فيروز", "פיירוז") == -100,
         "608 mirrors score noise");
        ok(Net.mirrorsAwareScore(
         song("Fairuz wall mirror"),
         "فيروز مرآة حائط", "fairuz wall mirror")
         != -100,
         "608 mirrors score explicit kept");
        ok(!Net.mirrorsPlaylistBelongs(
         "ألبوم فيروز مرآة", "", "فيروز", "פיירוז",
         false), "608 mirrors artist album ar");
        ok(!Net.mirrorsPlaylistBelongs(
         "אלבום פיירוז מראות", "", "فيروز", "פיירוז",
         false), "608 mirrors artist album he");
        ok(!Net.mirrorsPlaylistBelongs(
         "Fairuz wall mirror album", "", "فيروز",
         "פיירוז", false),
         "608 mirrors artist album latin");
        ok(!Net.mirrorsPlaylistBelongs(
         "ألبوم فيروز صورة مرآة", "", "فيروز",
         "פיירוז", false),
         "608 mirrors artist album photo");
        ok(!Net.mirrorsPlaylistBelongs(
         "אלבום פיירוז מראת קיר", "", "فيروز",
         "פיירוז", false),
         "608 mirrors artist album wall");
        ok(Net.mirrorsPlaylistBelongs(
         "ألبوم فيروز مرآة", "", "فيروز", "פיירוז",
         true),
         "608 mirrors artist album explicit kept");
        ok(Net.mirrorsPlaylistBelongs(
         "אלבום פיירוז מראות", "", "فيروز", "פיירוז",
         true),
         "608 mirrors artist album he explicit kept");
        ok(Net.mirrorsPlaylistBelongs(
         "ألبوم فيروز نسم علينا الهوى", "", "فيروز",
         "פיירוז", false),
         "608 mirrors artist album real kept");
        ok(Net.mirrorsPlaylistBelongs(
         "ألبום فيروز نسم تصميم المرآة", "",
         "فيروز", "פיירוז", false),
         "608 mirrors artist album credit kept");
        ok(Net.mirrorsPlaylistBelongs(
         "אלבום פיירוז נסם עיצוב מראות", "",
         "فيروز", "פיירוז", false),
         "608 mirrors artist album he credit kept");
        ok(!Net.mirrorsPlaylistNoise(
         "ألبوم فيروز نسم تصميم المرآة", "فيروز"),
         "608 mirrors album credit not noise");
        ok(Net.mirrorsPlaylistNoise(
         "ألبوم فيروز مرآة", "פיירוז חלון"),
         "608 mirrors album window not rescue");
        ok(Net.mirrorsPlaylistNoise(
         "ألبوم فيروز مرآة", "fairuz door lock"),
         "608 mirrors album door-lock not rescue");
        ok(!Net.mirrorsPlaylistNoise(
         "ألبوم فيروز مرآة", "פיירוז מראה"),
         "608 mirrors album explicit kept");
        ok(Net.mirrorsPlaylistNoise(
         "ألبوم فيروز شباك", "פיירוז מראה"),
         "608 window album mirrors not rescue");
        ok(Net.mirrorsPlaylistNoise(
         "ألبوم فيروز قفل", "fairuz mirror"),
         "608 lock album mirrors not rescue");

        // בקשה מפורשת בכל כתב נשמרת בין־כתבית
        // ובין יחיד לרבים, כולל wall mirror/
        // מראת קיר וצורת תמונה
        String[][] explicit = {
         {"فيروز مرآة", "fairuz mirror"},
         {"Fairuz mirrors", "פיירוז מראות"},
         {"פיירוז מראה", "فيروز مرآة"},
         {"فيروز مرايا", "פיירוז במראות"},
         {"فيروز صورة مرآة", "fairuz mirror"},
         {"Fairuz mirror photo",
          "פיירוז תמונות מראות"},
         {"פיירוז במראות", "fairuz mirrors"},
         {"مرآة فيروز", "fairuz mirror"},
         {"פיירוז המראות", "fairuz mirror"},
         {"Fairuz mirror", "פיירוז מראות"},
         {"فيروز مرآة", "fairuz mirrors"},
         {"פיירוז מראות", "فيروز مرآة"},
         {"فيروز مرآة حائط",
          "fairuz wall mirror"},
         {"Fairuz wall mirror",
          "פיירוז מראת קיר"},
         {"פיירוז מראת קיר",
          "فيروز مرآة حائط"},
         {"فيروز مرايا حائط",
          "fairuz wall mirrors"},
         {"Fairuz wall mirrors",
          "פיירוז מראות קיר"},
         {"פיירוז מראות קיר",
          "fairuz wall mirror"},
         {"فيروز صورة مرآة حائط",
          "fairuz wall mirror photo"}};
        for (String[] e : explicit) {
            ok(!Net.mirrorsNoiseHit(e[0], e[1]),
             "608 mirrors explicit noise " + e[0]
             + " <- " + e[1]);
            eq(gateExplicit(e[0], e[1]),
             Arrays.asList(e[0]),
             "608 mirrors explicit gate " + e[0]
             + " <- " + e[1]);
        }
        eq(Net.mirrorsCleanSuggestions(Arrays.asList(
         "فيروز صورة مرآة", "فيروز نسم علينا الهوى"),
         "fairuz mirror"),
         Arrays.asList("فيروز صورة مرآة",
          "فيروز نسم علينا الهوى"),
         "608 mirrors explicit suggestions kept");
        // הצעות כשהקורא שלח רק שאילתה מומרת ישנה
        // (mirror→ميررور, mirrors→ميررورس,
        // wall mirror→والل ميررور, מראות→مراوت,
        // המראות→همراوت, במראות→بمراوت, המראה→
        // همراه, מראת קיר→مرات قير); צירוף־שיר
        // מומר אינו מציל מראה
        String[][] converted = {
         {"فيروز مرآة", "فيروز ميررور"},
         {"Fairuz mirrors", "فيروز ميررورس"},
         {"فيروز مرايا", "فيروز مراوت"},
         {"פיירוז מראות", "فيروز بمراوت"},
         {"Fairuz mirror", "فيروز همراه"},
         {"فيروز صورة مرآة", "فيروز ميررور"},
         {"Fairuz wall mirror",
          "فيروز والل ميررور"},
         {"פיירוז מראה", "فيروز همراوت"},
         {"فيروز مرآة حائط",
          "فيروز مرات قير"},
         {"פיירוז מראות", "فيروز لمراه"}};
        for (String[] e : converted) {
            eq(Net.mirrorsCleanSuggestions(
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"),
             "608 mirrors converted sugg " + e[0]
             + " <- " + e[1]);
        }
        String[][] convertedSong = {
         {"فيروز مرآة", "فيروز ين ثي ميررور"},
         {"Fairuz mirror", "فيروز في المرآة"},
         {"פיירוז מראות", "فيروز مرآة القلب"},
         {"Fairuz wall mirror",
          "فيروز بمراه"},
         {"Fairuz mirror", "فيروز مرات هلب"}};
        for (String[] e : convertedSong) {
            eq(Net.mirrorsCleanSuggestions(
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList("فيروز نسم علينا الهوى"),
             "608 mirrors converted song sugg "
             + e[0] + " <- " + e[1]);
        }
        ok(!Net.mirrorsPlaylistNoise(
         "ألبوم فيروز صورة مرآة",
         "fairuz mirror"),
         "608 mirrors explicit album kept");
        // בקשה מפורשת לשתי משפחות שומרת את
        // שתיהן, כולל חלון/דלת/מנעול/מפתח/
        // מחזיק־מפתחות/חולייה/טבעת/תכשיטים/פנס/
        // מנורה/נרות/פמוטים/מגנטים/איפור/מטרייה
        // וכל חלקי־הלבוש, וגם לבושם/אופנה
        String[] otherFamily = {"window", "door",
         "lock", "key",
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
            String q = "fairuz mirror " + f;
            eq(gate("Fairuz mirror " + f,
             Net.familyQueryToArabic(q,
              Logic.queryToArabic(q)), q),
             Arrays.asList("Fairuz mirror " + f),
             "608 mirrors+" + f
             + " explicit both kept");
        }
        eq(gateExplicit("Fairuz window mirror",
         "fairuz window mirror"),
         Arrays.asList("Fairuz window mirror"),
         "608 window+mirror explicit both kept");
        eq(gateExplicit("Fairuz mirror window",
         "fairuz mirror window"),
         Arrays.asList("Fairuz mirror window"),
         "608 mirror+window explicit both kept");
        eq(gateExplicit("פיירוז מראה מפתח",
         "פיירוז מראה מפתח"),
         Arrays.asList("פיירוז מראה מפתח"),
         "608 mirrors+key he explicit both kept");
        eq(gateExplicit("פיירוז מראה פנס",
         "פיירוז מראה פנס"),
         Arrays.asList("פיירוז מראה פנס"),
         "608 mirrors+flashlight he explicit both kept");
        eq(gateExplicit("פיירוז מראה מנורה",
         "פיירוז מראה מנורה"),
         Arrays.asList("פיירוז מראה מנורה"),
         "608 mirrors+lamp he explicit both kept");
        eq(gateExplicit("פיירוז מראות חלונות",
         "פיירוז מראות חלונות"),
         Arrays.asList("פיירוז מראות חלונות"),
         "608 mirrors+windows he explicit both kept");
        eq(gateExplicit("פיירוז חלון מראה",
         "פיירוז חלון מראה"),
         Arrays.asList("פיירוז חלון מראה"),
         "608 window+mirror he explicit both kept");
        eq(gateExplicit("فيروز مرآة مفتاح",
         "فيروز مرآة مفتاح"),
         Arrays.asList("فيروز مرآة مفتاح"),
         "608 mirrors+key ar explicit both kept");
        eq(gateExplicit("فيروز مرآة كشاف",
         "فيروز مرآة كشاف"),
         Arrays.asList("فيروز مرآة كشاف"),
         "608 mirrors+flashlight ar explicit both kept");
        eq(gateExplicit("فيروز مرايا شبابيك",
         "فيروز مرايا شبابيك"),
         Arrays.asList("فيروز مرايا شبابيك"),
         "608 mirrors+windows ar explicit both kept");
        eq(gateExplicit("Fairuz mirror perfume",
         "fairuz mirror perfume"),
         Arrays.asList("Fairuz mirror perfume"),
         "608 mirrors+perfume explicit both kept");
        eq(gateExplicit("Fairuz mirror fashion",
         "fairuz mirror fashion"),
         Arrays.asList("Fairuz mirror fashion"),
         "608 mirrors+fashion explicit both kept");

        // לא מצילה רעש אחר ולהפך, כולל חלונות,
        // דלתות ומנעולים בשני הכיוונים, מפתח/פנס/
        // מנורה/נרות/פמוטים/מגנטים/איפור/בושם/
        // אופנה/תכשיטים/משקפי־שמש וכל המשפחות,
        // אחים ומילות־שיר
        String[][] other = {
         {"فيروز شباك", "fairuz mirror"},
         {"Fairuz mirror", "fairuz window"},
         {"פיירוז חלון", "פיירוז מראה"},
         {"פיירוז מראה", "פיירוז חלון"},
         {"فيروز شبابيك", "fairuz mirrors"},
         {"Fairuz mirrors", "fairuz windows"},
         {"فيروز باب", "fairuz mirror"},
         {"Fairuz mirror", "fairuz door"},
         {"פיירוז דלת", "פיירוז מראה"},
         {"פיירוז מראה", "פיירוז דלת"},
         {"فيروز قفل", "fairuz mirror"},
         {"Fairuz mirror", "fairuz lock"},
         {"פיירוז מנעול", "פיירוז מראה"},
         {"פיירוז מראה", "פיירוז מנעול"},
         {"فيروز قفل باب", "fairuz mirror"},
         {"Fairuz mirror", "fairuz door lock"},
         {"فيروز مفتاح", "fairuz mirror"},
         {"Fairuz mirror", "fairuz key"},
         {"פיירוז מפתח", "פיירוז מראה"},
         {"פיירוז מראה", "פיירוז מפתח"},
         {"فيروز سلسلة مفاتيح", "fairuz mirror"},
         {"Fairuz mirror", "fairuz keychain"},
         {"فيروز سلسلة", "fairuz mirror"},
         {"Fairuz mirror", "fairuz chain"},
         {"فيروز خاتم", "fairuz mirror"},
         {"Fairuz mirror", "fairuz ring"},
         {"فيروز كشاف", "fairuz mirror"},
         {"Fairuz mirror", "fairuz flashlight"},
         {"פיירוז פנסים", "פיירוז מראות"},
         {"פיירוז מראות", "פיירוז פנסים"},
         {"فيروز مصباح", "fairuz mirror"},
         {"Fairuz mirror", "fairuz lamp"},
         {"فيروز شمعة", "fairuz mirror"},
         {"Fairuz mirror", "fairuz candle"},
         {"פיירוז נרות", "פיירוז מראות"},
         {"פיירוז מראות", "פיירוז נרות"},
         {"فيروز شمعدان", "fairuz mirror"},
         {"Fairuz mirror", "fairuz candlestick"},
         {"فيروز مغناطيس", "fairuz mirror"},
         {"Fairuz mirror", "fairuz magnet"},
         {"פיירוז מגנטים", "פיירוז מראות"},
         {"فيروز مكياج", "fairuz mirror"},
         {"Fairuz mirror", "fairuz makeup"},
         {"فيروز عطر", "fairuz mirror"},
         {"Fairuz mirror", "fairuz perfume"},
         {"فيروز أزياء", "fairuz mirrors"},
         {"Fairuz mirrors", "fairuz fashion"},
         {"פיירוז בושם", "פיירוז מראות"},
         {"פיירוז מראות", "פיירוז אופנה"},
         {"פיירוז איפור", "פיירוז מראה"},
         {"فيروز نظارات شمسية", "fairuz mirror"},
         {"Fairuz mirror", "fairuz sunglasses"},
         {"פיירוז משקפי שמש", "פיירוז מראות"},
         {"فيروز ملصقات", "fairuz mirror"},
         {"Fairuz mirror", "fairuz sticker"},
         {"Fairuz wallpaper", "fairuz mirrors"},
         {"Fairuz mirrors", "fairuz wallpaper"},
         {"فيروز صور", "fairuz mirror"},
         {"Fairuz mirror", "fairuz photos"},
         {"فيروز صورة مرآة", "فيروز صور"},
         {"Fairuz design", "fairuz mirror design"},
         {"فيروز تصميم", "فيروز تصميم المرآة"},
         {"פיירוז עיצוב", "פיירוז עיצוב מראות"},
         {"فيروز مرآة مقابلة", "fairuz mirror"},
         {"Fairuz mirror", "fairuz interview"},
         {"فيروز مرآة ملصقات", "fairuz mirror"},
         {"فيروز مظلة", "fairuz mirror"},
         {"Fairuz mirror", "fairuz umbrella"},
         {"فيروز مجوهرات", "fairuz mirrors"},
         {"Fairuz mirrors", "fairuz jewelry"},
         {"فيروز أقراط", "fairuz mirror"},
         {"Fairuz mirror", "fairuz earrings"},
         {"فيروز أحذية", "fairuz mirror"},
         {"Fairuz mirror", "fairuz shoes"},
         {"فيروز حقائب", "fairuz mirrors"},
         {"Fairuz mirrors", "fairuz handbag"},
         {"فيروز ساعات", "fairuz mirror"},
         {"Fairuz mirror", "fairuz watch"},
         {"فيروز قبعات", "fairuz mirrors"},
         {"Fairuz mirrors", "fairuz hat"},
         {"فيروز قميص", "fairuz mirror"},
         {"Fairuz mirror", "fairuz shirt"},
         {"فيروز فستان", "fairuz mirrors"},
         {"Fairuz mirrors", "fairuz dress"},
         {"فيروز بناطيل", "fairuz mirror"},
         {"Fairuz mirror", "fairuz pants"},
         {"فيروز معاطف", "fairuz mirrors"},
         {"Fairuz mirrors", "fairuz coat"},
         {"فيروز أوشحة", "fairuz mirror"},
         {"Fairuz mirror", "fairuz scarf"},
         {"فيروز قفازات", "fairuz mirrors"},
         {"Fairuz mirrors", "fairuz gloves"},
         {"فيروز جوارب", "fairuz mirror"},
         {"Fairuz mirror", "fairuz socks"},
         {"فيروز أحزمة", "fairuz mirrors"},
         {"Fairuz mirrors", "fairuz belts"},
         {"فيروز ربطات عنق", "fairuz mirror"},
         {"Fairuz mirror", "fairuz ties"},
         {"فيروز محافظ", "fairuz mirrors"},
         {"Fairuz mirrors", "fairuz wallets"},
         {"פיירוז נעליים", "פיירוז מראות"},
         {"פיירוז מראות", "פיירוז תיקים"},
         {"פיירוז מראות", "פיירוז שעונים"},
         {"פיירוז מראה", "פיירוז כובעים"},
         {"פיירוז חולצות", "פיירוז מראה"},
         {"פיירוז מראה", "פיירוז שמלות"},
         {"פיירוז מכנסיים", "פיירוז מראות"},
         {"פיירוז מראות", "פיירוז מעילים"},
         {"פיירוז צעיפים", "פיירוז מראה"},
         {"פיירוז מראה", "פיירוז כפפות"},
         {"פיירוז גרביים", "פיירוז מראות"},
         {"פיירוז מראות", "פיירוז חגורות"},
         {"פיירוז עניבות", "פיירוז מראה"},
         {"פיירוז מראה", "פיירוז ארנקים"},
         {"פיירוז מטרייה", "פיירוז מראות"},
         {"פיירוז מראות", "פיירוז תכשיטים"},
         {"פיירוז פמוטים", "פיירוז מראה"},
         {"פיירוז מנורה", "פיירוז מראות"}};
        for (String[] e : other) {
            eq(gateExplicit(e[0], e[1]),
             Collections.emptyList(),
             "608 mirrors other gate " + e[0]
             + " <- " + e[1]);
            eq(Net.mirrorsCleanSuggestions(
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList("فيروز نسم علينا الهوى"),
             "608 mirrors other sugg " + e[0]
             + " <- " + e[1]);
        }

        // כוונות בלי ערבית מזויפת, לכל צורה בנפרד
        String[][] intent = {
         {"fairuz mirror", "مرآة", "ميررور"},
         {"fairuz mirrors", "مرايا", "ميررورس"},
         {"fairuz wall mirror", "مرآة حائط",
          "والل"},
         {"fairuz wall mirrors", "مرايا حائط",
          "والل"},
         {"פיירוז מראה", "مرآة", "مراوت"},
         {"פיירוז מראות", "مرايا", "مراوت"},
         {"פיירוז המראה", "مرآة", "همراوت"},
         {"פיירוז המראות", "مرايا", "همراوت"},
         {"פיירוז במראות", "مرايا", "بمراوت"},
         {"פיירוז מראת קיר", "مرآة حائط",
          "قير"},
         {"פיירוז מראות קיר", "مرايا حائط",
          "قير"},
         {"fairuz mirror photo", "صورة مرآة",
          "ميررور"},
         {"fairuz mirrors photo", "صورة مرايا",
          "ميررورس"},
         {"fairuz wall mirror photo",
          "صورة مرآة حائط", "والل"},
         {"פיירוז תמונת מראה", "صورة مرآة",
          "مراوت"},
         {"פיירוז תמונות מראות", "صورة مرايا",
          "مراوت"},
         {"fairuz mirror design", "تصميم المرآة",
          "ميررور"},
         {"fairuz mirrors design",
          "تصميم المرايا", "ميررورس"},
         {"fairuz wall mirror design",
          "تصميم مرآة الحائط", "والل"},
         {"פיירוז עיצוב מראה", "تصميم المرآة",
          "مراوت"},
         {"פיירוז עיצוב מראות",
          "تصميم المرايا", "مراوت"}};
        for (String[] e : intent) {
            String got = Net.mirrorsQueryToArabic(
             e[0], Logic.queryToArabic(e[0]));
            ok(got.contains(e[1]),
             "608 mirrors intent " + e[0]
             + " -> " + got);
            ok(!got.contains(e[2]),
             "608 mirrors intent no fake " + e[0]
             + " -> " + got);
            String fam = Net.familyQueryToArabic(
             e[0], Logic.queryToArabic(e[0]));
            ok(fam.contains(e[1]) && !fam.contains(e[2]),
             "608 mirrors family intent " + e[0]
             + " -> " + fam);
        }
        ok(Net.mirrorsQueryToArabic("فيروز مرآة",
         Logic.queryToArabic("فيروز مرآة"))
         .contains("مرآة"),
         "608 mirrors intent arabic kept");
        ok(Net.mirrorsQueryToArabic(
         "فيروز مرايا",
         Logic.queryToArabic("فيروز مرايا"))
         .contains("مرايا"),
         "608 mirrors intent arabic plural kept");
        ok(Net.mirrorsQueryToArabic(
         "فيروز مرآة حائط",
         Logic.queryToArabic("فيروز مرآة حائط"))
         .contains("مرآة حائط"),
         "608 mirrors intent wall kept");
        String winAr = Net.familyQueryToArabic(
         "fairuz window",
         Logic.queryToArabic("fairuz window"));
        ok(winAr.contains("شباك")
         && !winAr.contains("مرآة"),
         "608 window intent not mirrors " + winAr);
        String mirAr = Net.familyQueryToArabic(
         "fairuz mirror",
         Logic.queryToArabic("fairuz mirror"));
        ok(mirAr.contains("مرآة")
         && !mirAr.contains("شباك"),
         "608 mirror intent not windows " + mirAr);
        // שתי משפחות בכוונה אחת, כולל חלון
        // במילים נפרדות, בלי למחוק صورة של
        // משפחה אחרת
        String twoFam = Net.familyQueryToArabic(
         "fairuz mirror key",
         Logic.queryToArabic("fairuz mirror key"));
        ok(twoFam.contains("مرآة")
         && twoFam.contains("مفتاح"),
         "608 mirrors intent two families " + twoFam);
        String twoWin = Net.familyQueryToArabic(
         "fairuz window mirror",
         Logic.queryToArabic("fairuz window mirror"));
        ok(twoWin.contains("شباك")
         && twoWin.contains("مرآة"),
         "608 window mirror intent two " + twoWin);
        String twoWin2 = Net.familyQueryToArabic(
         "fairuz mirror window",
         Logic.queryToArabic("fairuz mirror window"));
        ok(twoWin2.contains("مرآة")
         && twoWin2.contains("شباك"),
         "608 mirror window intent two " + twoWin2);
        String twoFamHe = Net.familyQueryToArabic(
         "פיירוז מראה מנורה",
         Logic.queryToArabic("פיירוז מראה מנורה"));
        ok(twoFamHe.contains("مرآة")
         && twoFamHe.contains("مصباح"),
         "608 mirrors intent two families he "
         + twoFamHe);
        String twoFlash = Net.familyQueryToArabic(
         "fairuz mirror flashlight",
         Logic.queryToArabic(
          "fairuz mirror flashlight"));
        ok(twoFlash.contains("مرآة")
         && twoFlash.contains("كشاف"),
         "608 mirrors intent flashlight " + twoFlash);
        String photoOther = Net.familyQueryToArabic(
         "fairuz chain photo mirror",
         Logic.queryToArabic(
          "fairuz chain photo mirror"));
        ok(photoOther.contains("صورة سلسلة")
         && photoOther.contains("مرآة"),
         "608 mirrors intent chain photo kept "
         + photoOther);
        String photoOther2 = Net.familyQueryToArabic(
         "fairuz mirror photo chain",
         Logic.queryToArabic(
          "fairuz mirror photo chain"));
        ok(photoOther2.contains("صورة مرآة")
         && photoOther2.contains("سلسلة"),
         "608 mirrors intent mirror photo kept "
         + photoOther2);
        // צירוף־שיר אינו כוונת מראה מסחרית
        String songAr = Net.familyQueryToArabic(
         "fairuz in the mirror",
         Logic.queryToArabic(
          "fairuz in the mirror"));
        ok(songAr.contains("في المرآة"),
         "608 mirrors intent song kept " + songAr);
        String heartAr = Net.familyQueryToArabic(
         "fairuz mirror of my heart",
         Logic.queryToArabic(
          "fairuz mirror of my heart"));
        ok(heartAr.contains("مرآة قلبي"),
         "608 heart intent kept " + heartAr);
        String songHe = Net.familyQueryToArabic(
         "פיירוז במראה",
         Logic.queryToArabic("פיירוז במראה"));
        ok(songHe.contains("في المرآة"),
         "608 mirrors intent song he kept " + songHe);
        String heartHe = Net.familyQueryToArabic(
         "פיירוז מראת הלב",
         Logic.queryToArabic("פיירוז מראת הלב"));
        ok(heartHe.contains("مرآة القلب"),
         "608 heart he intent kept " + heartHe);

        // עוברים: שיר אמיתי, פריד חכאית גרמי,
        // אקפלה, שמע־בלבד, radio edit, קרדיט־עיצוב,
        // מילה־בשיר
        String[] keep = {"فيروز نسم علينا الهوى",
         "فيروز نسم علينا الهوى بدون موسيقى",
         "فيروز صوت فقط", "Fairuz radio edit",
         "Fairuz a cappella", "פיירוז אקפלה",
         "فيروز نسم علينا الهوى تصميم المرآة",
         "Fairuz mirror design",
         "Fairuz mirrors design",
         "Fairuz wall mirror design",
         "פיירוז עיצוב מראות", "פיירוז עיצוב מראה",
         "فيروز مرآة القلب",
         "فيروز مرايا القلب",
         "فيروز في المرآة",
         "فيروز في المرايا",
         "Fairuz in the mirror",
         "Fairuz in the mirrors",
         "Fairuz mirror of my heart",
         "פיירוז מראת הלב",
         "פיירוז מראות הלב",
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
            ok(!Net.mirrorsNoiseHit(k, "פיירוז"),
             "608 mirrors keep noise " + k);
            eq(gate(k, "فيروز", "פיירוז"),
             Arrays.asList(k),
             "608 mirrors keep gate " + k);
        }
        // mirrored/mirrorless/مرآتي/مرأة אינם
        // מראה מסחרית (רעש אחר ב־Logic עדיין יכול
        // לדחות אותם בשער, אבל לא כמשפחת מראות)
        ok(!Net.mirrorsNoiseHit("Fairuz mirrored",
         "פיירוז"), "608 mirrored not mirrors");
        ok(!Net.mirrorsNoiseHit("Fairuz mirrorless",
         "פיירוז"), "608 mirrorless not mirrors");
        ok(!Net.mirrorsNoiseHit("فيروز مرآتي",
         "פיירוז"), "608 possessive not mirrors");
        ok(!Net.mirrorsNoiseHit("فيروز مرأة",
         "פיירוז"), "608 woman not mirrors");
        ok(!Net.mirrorsNoiseHit("فيروز المرأة",
         "פיירוז"), "608 the woman not mirrors");
        ok(!Net.mirrorsExplicitQuery(
         "fairuz mirrored"),
         "608 mirrored not explicit");
        ok(!Net.mirrorsExplicitQuery("فيروز مرآتي"),
         "608 possessive not explicit");
        ok(!Net.mirrorsExplicitQuery("فيروز مرأة"),
         "608 woman not explicit");
        eq(gateExplicit("فريد الأطرش حكاية غرامي",
         "פריד אל־אטרש"),
         Arrays.asList("فريد الأطرش حكاية غرامي"),
         "608 mirrors farid gate kept");
        eq(Net.mirrorsCleanSuggestions(Arrays.asList(
         "Fairuz mirror design",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("Fairuz mirror design",
          "فيروز نسم علينا الهوى"),
         "608 mirrors credit suggestion kept");
        eq(Net.mirrorsCleanSuggestions(Arrays.asList(
         "Fairuz in the mirror",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("Fairuz in the mirror",
          "فيروز نسم علينا الهوى"),
         "608 mirrors song suggestion kept");
        eq(Net.mirrorsCleanSuggestions(Arrays.asList(
         "فيروز في المرآة",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("فيروز في المرآة",
          "فيروز نسم علينا الهوى"),
         "608 mirrors song ar suggestion kept");
        eq(Net.mirrorsCleanSuggestions(Arrays.asList(
         "فيروز مرآة القلب",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("فيروز مرآة القلب",
          "فيروز نسم علينا الهوى"),
         "608 heart suggestion kept");
        eq(Net.mirrorsCleanSuggestions(Arrays.asList(
         "פיירוז במראה",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("פיירוז במראה",
          "فيروز نسم علينا الهوى"),
         "608 bemara suggestion kept");

        // מילה־בשיר בשאילתה לא מצילה מראה
        // מסחרית, אבל שיר צירוף־השיר עצמו עובר
        // בשאילתה שלו, וצורה חשופה כן בקשה
        eq(gateExplicit("فيروز مرآة",
         "فيروز في المرآة"),
         Collections.emptyList(),
         "608 mirrors song query no rescue ar");
        eq(gateExplicit("Fairuz mirror",
         "fairuz in the mirror"),
         Collections.emptyList(),
         "608 mirrors song query no rescue latin");
        eq(gateExplicit("Fairuz wall mirror",
         "fairuz mirror of my heart"),
         Collections.emptyList(),
         "608 heart query no rescue latin");
        eq(gateExplicit("פיירוז מראות",
         "פיירוז במראה"),
         Collections.emptyList(),
         "608 mirrors song query no rescue he");
        eq(gateExplicit("Fairuz mirror",
         "פיירוז מראת הלב"),
         Collections.emptyList(),
         "608 heart query no rescue he");
        eq(gateExplicit("فيروز في المرآة",
         "فيروز في المرآة"),
         Arrays.asList("فيروز في المرآة"),
         "608 mirrors song query own song ar");
        eq(gateExplicit("فيروز مرآة القلب",
         "فيروز مرآة القلب"),
         Arrays.asList("فيروز مرآة القلب"),
         "608 heart query own song ar");
        eq(gateExplicit("Fairuz in the mirror",
         "fairuz in the mirror"),
         Arrays.asList("Fairuz in the mirror"),
         "608 mirrors song query own song latin");
        eq(gateExplicit("פיירוז במראה",
         "פיירוז במראה"),
         Arrays.asList("פיירוז במראה"),
         "608 mirrors song query own song he");
        eq(gateExplicit("פיירוז מראת הלב",
         "פיירוז מראת הלב"),
         Arrays.asList("פיירוז מראת הלב"),
         "608 heart query own song he");
        ok(!Net.mirrorsExplicitQuery(
         "فيروز في المرآة"),
         "608 mirrors song not explicit ar");
        ok(!Net.mirrorsExplicitQuery(
         "فيروز مرآة القلب"),
         "608 heart not explicit ar");
        ok(!Net.mirrorsExplicitQuery(
         "fairuz in the mirror"),
         "608 mirrors song not explicit latin");
        ok(!Net.mirrorsExplicitQuery("פיירוז במראה"),
         "608 mirrors song not explicit he");
        ok(!Net.mirrorsExplicitQuery(
         "פיירוז מראת הלב"),
         "608 heart not explicit he");
        ok(Net.mirrorsExplicitQuery("فيروز مرآة"),
         "608 mirrors bare ar explicit");
        ok(Net.mirrorsExplicitQuery("فيروز مرايا"),
         "608 mirrors bare ar plural explicit");
        ok(Net.mirrorsExplicitQuery(
         "فيروز مرآة حائط"),
         "608 wall ar explicit");
        ok(Net.mirrorsExplicitQuery("פיירוז מראות"),
         "608 mirrors bare he explicit");
        ok(Net.mirrorsExplicitQuery("פיירוז במראות"),
         "608 mirrors prefixed he explicit");
        ok(Net.mirrorsExplicitQuery(
         "פיירוז מראת קיר"),
         "608 wall he explicit");
        ok(Net.mirrorsExplicitQuery("fairuz mirror"),
         "608 mirrors bare latin explicit");
        ok(Net.mirrorsExplicitQuery("fairuz mirrors"),
         "608 mirrors bare latin plural explicit");
        ok(Net.mirrorsExplicitQuery(
         "fairuz wall mirror"),
         "608 wall bare latin explicit");
        // חלון ומראה במילים נפרדות הן שתי
        // משפחות; צירוף מנעול־דלת אינו בקשת
        // מראות ולהפך, בכל כתב
        ok(Net.mirrorsExplicitQuery(
         "fairuz window mirror")
         && Net.windowsExplicitQuery(
          "fairuz window mirror"),
         "608 window mirror two families explicit");
        ok(Net.mirrorsExplicitQuery(
         "fairuz mirror window")
         && Net.windowsExplicitQuery(
          "fairuz mirror window"),
         "608 mirror window two families explicit");
        ok(Net.mirrorsExplicitQuery("פיירוז חלון מראה")
         && Net.windowsExplicitQuery("פיירוז חלון מראה"),
         "608 window mirror he two families explicit");
        ok(Net.mirrorsExplicitQuery("فيروز شباك مرآة")
         && Net.windowsExplicitQuery("فيروز شباك مرآة"),
         "608 window mirror ar two families explicit");
        ok(!Net.mirrorsExplicitQuery(
         "fairuz door lock"),
         "608 door-lock not mirrors explicit latin");
        ok(!Net.mirrorsExplicitQuery("פיירוז מנעול דלת"),
         "608 door-lock not mirrors explicit he");
        ok(!Net.windowsExplicitQuery("fairuz mirror"),
         "608 mirror not windows explicit latin");
        ok(!Net.mirrorsExplicitQuery("fairuz window"),
         "608 window not mirrors explicit latin");

        // מראות אינן גרסה קצרה, גם מראה קצרה
        // כמוצר
        String[] notShort = {"Fairuz mirror",
         "Fairuz mirrors", "Fairuz wall mirror",
         "Fairuz short mirror",
         "Fairuz short mirrors",
         "Fairuz short wall mirror",
         "فيروز مرآة", "فيروز مرآة قصيرة",
         "فيروز مرايا قصيرة",
         "فيروز مرآة حائط قصيرة",
         "فيروز مرايا حائط قصيرة",
         "פיירוז מראה", "פיירוז מראה קצרה",
         "פיירוז מראות קצרות",
         "פיירוז מראת קיר קצרה",
         "פיירוז מראות קיר קצרות"};
        for (String t : notShort) {
            ok(!Logic.hasShortVersionMarker(song(t)),
             "608 mirrors not short marker " + t);
        }
        ok(!Logic.wantsShortVersionQuery(
         "fairuz wall mirror"),
         "608 mirrors not short query");
        ok(!Logic.wantsShortVersionQuery("פיירוז מראות"),
         "608 mirrors not short query he");
        ok(!Logic.wantsShortVersionQuery(
         "فيروز مرآة حائط"),
         "608 wall not short query ar");
        return count;
    }
}
