package com.shirarabic.app;
import java.util.*;
// Search tests 61.3 (search only, no version bump):
// tables (طاولة/الطاولة/طاولات/الطاولات/صورة
// طاولة, table/tables/table photo, שולחן/
// שולחנות/השולחן/השולחנות/בשולחנות/תמונת
// שולחן) on the singer's name, closed uniformly
// in Net (gate/suggestions/albums/artist page)
// in every script, as a family separate from all
// 32 previous families up to beds: a table
// request does not rescue chair/bed/sofa/curtain/
// mirror/window/door/lock/key/flashlight/lamp/
// candles/magnets/makeup/umbrella/perfume etc.
// or vice versa, and a request for two families
// in separate words (שולחן כיסא) keeps both.
// Song words stay: على الطاولة, طاولة القلب, on
// the table, על השולחן, שולחן הלב, possessives
// طاولتي/طاولتها and simile كالطاولة are not
// commercial tables and stay; bare طاولة/table/
// שולחן are commercial forms. table as board/
// chart is careful: table of contents and
// periodic table are another concept, not tables
// and not a tables request, שולחן ערוך is a book
// name and stays, and turn the tables is an
// idiom; but bare table next to a singer is a
// commercial table (no real song with bare table
// in another sense exists in the system).
// table lamp/مصباح طاولة/מנורת שולחן is lamps,
// not tables: a table request does not rescue it
// and a table-lamp request is not a tables
// request; table and lamp in separate words are
// two families.
public final class Test613Search {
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
        for (Song s : Net.tablesArabicOnly(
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
        // שולחנות על שם הזמר נדחים בכל כתב, כולל
        // תחיליות מחוברות, סמיכות طاولة فيروز/
        // שולחנות פיירוז וצורת صورة طاولة/תמונת
        // שולחן
        String[] noise = {"فيروز طاولة",
         "فيروز الطاولة", "طاولة فيروز",
         "فيروز طاولات", "فيروز الطاولات",
         "طاولات فيروز",
         "فيروز صورة طاولة", "فيروز صور طاولة",
         "فيروز صورة الطاولة",
         "فيروز صورة طاولات",
         "فيروز صور الطاولات",
         "فيروز بالطاولة", "فيروز والطاولة",
         "فيروز للطاولة", "فيروز بطاولة",
         "فيروز وبطاولة", "فيروز بالطاولات",
         "فيروز طاولة خشبية",
         "فيروز طاولات خشبية",
         "Fairuz table", "Fairuz tables",
         "Fairuz table photo",
         "Fairuz tables photo",
         "Fairuz silver tables",
         "Fairuz red table",
         "פיירוז שולחן", "פיירוז שולחנות",
         "פיירוז השולחן", "פיירוז השולחנות",
         "פיירוז בשולחנות", "פיירוז לשולחנות",
         "פיירוז והשולחנות",
         "פיירוז ובהשולחנות",
         "פיירוז לשולחן",
         "שולחנות פיירוז",
         "פיירוז תמונת שולחן",
         "פיירוז תמונות שולחנות",
         "פיירוז תמונת השולחנות"};
        for (String t : noise) {
            ok(Net.tablesNoiseHit(t, "פיירוז"),
             "613 tables noise " + t);
            ok(Net.tablesPlaylistNoise(t, "פיירוז"),
             "613 tables album " + t);
            eq(gate(t, "فيروز", "פיירוז"),
             Collections.emptyList(),
             "613 tables gate " + t);
        }
        eq(Net.tablesCleanSuggestions(Arrays.asList(
         "فيروز طاولة", "Fairuz tables",
         "פיירוז שולחנות",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("فيروز نسم علينا الهوى"),
         "613 tables suggestions");
        ok(Net.tablesAwareScore(
         song("Fairuz table"),
         "فيروز", "פיירוז") == -100,
         "613 tables score noise");
        ok(Net.tablesAwareScore(
         song("Fairuz table"),
         "فيروز طاولة", "fairuz table")
         != -100,
         "613 tables score explicit kept");
        ok(!Net.tablesPlaylistBelongs(
         "ألبوم فيروز طاولة", "", "فيروز", "פיירוז",
         false), "613 tables artist album ar");
        ok(!Net.tablesPlaylistBelongs(
         "אלבום פיירוז שולחנות", "", "فيروز", "פיירוז",
         false), "613 tables artist album he");
        ok(!Net.tablesPlaylistBelongs(
         "Fairuz table album", "", "فيروز",
         "פיירוז", false),
         "613 tables artist album latin");
        ok(!Net.tablesPlaylistBelongs(
         "ألبوم فيروز صورة طاولة", "", "فيروز",
         "פיירוז", false),
         "613 tables artist album photo");
        ok(Net.tablesPlaylistBelongs(
         "ألبوم فيروز طاولة", "", "فيروز", "פיירוז",
         true),
         "613 tables artist album explicit kept");
        ok(Net.tablesPlaylistBelongs(
         "אלבום פיירוז שולחנות", "", "فيروز", "פיירוז",
         true),
         "613 tables artist album he explicit kept");
        ok(Net.tablesPlaylistBelongs(
         "ألبום فيروز نسم علينا الهوى", "", "فيروز",
         "פיירוז", false),
         "613 tables artist album real kept");
        ok(Net.tablesPlaylistBelongs(
         "ألبום فيروز نسم تصميم الطاولة", "",
         "فيروز", "פיירוז", false),
         "613 tables artist album credit kept");
        ok(Net.tablesPlaylistBelongs(
         "אלבום פיירוז נסם עיצוב שולחנות", "",
         "فيروز", "פיירוז", false),
         "613 tables artist album he credit kept");
        ok(!Net.tablesPlaylistNoise(
         "ألبوم فيروز نسم تصميم الطاولة", "فيروز"),
         "613 tables album credit not noise");
        ok(Net.tablesPlaylistNoise(
         "ألبوم فيروز طاولة", "פיירוז כיסא"),
         "613 tables album chair not rescue");
        ok(Net.tablesPlaylistNoise(
         "ألبوم فيروز طاولة", "פיירוז מיטה"),
         "613 tables album bed not rescue");
        ok(Net.tablesPlaylistNoise(
         "ألبوم فيروز طاولة", "פיירוז ספה"),
         "613 tables album sofa not rescue");
        ok(Net.tablesPlaylistNoise(
         "ألبوم فيروز طاولة", "פיירוז מראה"),
         "613 tables album mirror not rescue");
        ok(Net.tablesPlaylistNoise(
         "ألبوم فيروز طاولة", "fairuz table lamp"),
         "613 tables album table-lamp not rescue");
        ok(!Net.tablesPlaylistNoise(
         "ألبوم فيروز طاولة", "פיירוז שולחן"),
         "613 tables album explicit kept");
        ok(Net.tablesPlaylistNoise(
         "ألبوم فيروز كرسي", "פיירוז שולחן"),
         "613 chair album tables not rescue");
        ok(Net.tablesPlaylistNoise(
         "ألبوم فيروز سرير", "פיירוז שולחן"),
         "613 bed album tables not rescue");
        ok(Net.tablesPlaylistNoise(
         "ألبوم فيروز كنبة", "פיירוז שולחן"),
         "613 sofa album tables not rescue");
        ok(Net.tablesPlaylistNoise(
         "ألبوم فيروز مرآة", "פיירוז שולחן"),
         "613 mirror album tables not rescue");
        ok(Net.tablesPlaylistNoise(
         "ألبوم فيروز ستارة", "fairuz table"),
         "613 curtain album tables not rescue");
        ok(Net.tablesPlaylistNoise(
         "ألبوم فيروز شباك", "fairuz table"),
         "613 window album tables not rescue");
        ok(Net.tablesPlaylistNoise(
         "ألبوم فيروز قفل", "fairuz table"),
         "613 lock album tables not rescue");
        ok(Net.tablesPlaylistNoise(
         "ألبوم فيروز مصباح طاولة", "fairuz table"),
         "613 table-lamp album tables not rescue");

        // בקשה מפורשת בכל כתב נשמרת בין־כתבית
        // ובין יחיד לרבים, כולל צורת תמונה
        String[][] explicit = {
         {"فيروز طاولة", "fairuz table"},
         {"Fairuz tables", "פיירוז שולחנות"},
         {"פיירוז שולחן", "فيروز طاولة"},
         {"فيروز طاولة", "פיירוז בשולחנות"},
         {"فيروز صورة طاولة", "fairuz table"},
         {"Fairuz table photo",
          "פיירוז תמונות שולחנות"},
         {"פיירוז בשולחנות", "fairuz tables"},
         {"طاولة فيروز", "fairuz table"},
         {"פיירוז השולחנות", "fairuz table"},
         {"Fairuz table", "פיירוז שולחנות"},
         {"فيروز طاولة", "fairuz tables"},
         {"פיירוז שולחנות", "فيروز طاولة"},
         {"שולחנות פיירוז", "fairuz table"},
         {"Fairuz tables photo",
          "פיירוז תמונת שולחן"},
         {"Fairuz tables", "فيروز طاولات"},
         {"פיירוז שולחנות", "فيروز الطاولات"},
         {"فيروز طاولات", "fairuz tables"},
         {"فيروز الطاولات", "פיירוז שולחנות"},
         {"فيروز صورة طاولات", "fairuz tables"},
         {"Fairuz table", "فيروز طاولات"}};
        for (String[] e : explicit) {
            ok(!Net.tablesNoiseHit(e[0], e[1]),
             "613 tables explicit noise " + e[0]
             + " <- " + e[1]);
            eq(gateExplicit(e[0], e[1]),
             Arrays.asList(e[0]),
             "613 tables explicit gate " + e[0]
             + " <- " + e[1]);
        }
        eq(Net.tablesCleanSuggestions(Arrays.asList(
         "فيروز صورة طاولة", "فيروز نسم علينا الهوى"),
         "fairuz table"),
         Arrays.asList("فيروز صورة طاولة",
          "فيروز نسم علينا الهوى"),
         "613 tables explicit suggestions kept");
        // הצעות כשהקורא שלח רק שאילתה מומרת ישנה
        // (table→تابلي, tables→تابليس, שולחן→
        // شولحن, השולחן→هشولحن, בשולחנות→
        // بشولحنوت); צירוף־שיר מומר אינו מציל
        // שולחן, ומנורת־שולחן מומרת אינה בקשת
        // שולחנות
        String[][] converted = {
         {"فيروز طاولة", "فيروز تابلي"},
         {"Fairuz tables", "فيروز تابليس"},
         {"فيروز طاولة", "فيروز شولحنوت"},
         {"פיירוז שולחנות", "فيروز بشولحنوت"},
         {"Fairuz table", "فيروز هشولحن"},
         {"فيروز صورة طاولة", "فيروز شولحن"},
         {"Fairuz table", "فيروز شولحن"},
         {"פיירוז שולחן", "فيروز هشولحنوت"},
         {"פיירוז שולחנות", "فيروز لشولحن"}};
        for (String[] e : converted) {
            eq(Net.tablesCleanSuggestions(
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"),
             "613 tables converted sugg " + e[0]
             + " <- " + e[1]);
        }
        String[][] convertedSong = {
         {"فيروز طاولة", "فيروز على تابلي"},
         {"Fairuz table", "فيروز على الطاولة"},
         {"פיירוז שולחנות", "פיירוז על השולחן"},
         {"Fairuz table", "فيروز على هشولحن"},
         {"Fairuz table", "פיירוז שיר השולחן"},
         {"Fairuz table", "فيروز طاولة القلب"},
         {"Fairuz table", "فيروز طاولتي"},
         {"Fairuz table", "فيروز كالطاولة"},
         {"Fairuz table", "fairuz table lamp"},
         {"Fairuz table", "فيروز مصباح طاولة"},
         {"Fairuz table", "פיירוז מנורת שולחן"}};
        for (String[] e : convertedSong) {
            eq(Net.tablesCleanSuggestions(
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList("فيروز نسم علينا الهوى"),
             "613 tables converted song sugg "
             + e[0] + " <- " + e[1]);
        }
        ok(!Net.tablesPlaylistNoise(
         "ألبوم فيروز صورة طاولة",
         "fairuz table"),
         "613 tables explicit album kept");
        // בקשה מפורשת לשתי משפחות במילים נפרדות
        // שומרת את שתיהן, כולל מיטות/כיסאות/
        // ספות/וילונות/מראה/חלון/דלת/מנעול/
        // מפתח/מחזיק־מפתחות/חולייה/טבעת/תכשיטים/
        // פנס/מנורה/נרות/פמוטים/מגנטים/איפור/
        // מטרייה וכל חלקי־הלבוש, וגם לבושם/אופנה.
        // lamp כאן הוא table lamp, מנורות, ונשמר
        // כבקשת מנורות מפורשת
        String[] otherFamily = {"bed", "beds",
         "chair", "chairs",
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
            String q = "fairuz table " + f;
            eq(gate("Fairuz table " + f,
             Net.familyQueryToArabic(q,
              Logic.queryToArabic(q)), q),
             Arrays.asList("Fairuz table " + f),
             "613 tables+" + f
             + " explicit both kept");
        }
        eq(gateExplicit("פיירוז שולחן כיסא",
         "פיירוז שולחן כיסא"),
         Arrays.asList("פיירוז שולחן כיסא"),
         "613 tables+chair he explicit both kept");
        eq(gateExplicit("פיירוז כיסא שולחן",
         "פיירוז כיסא שולחן"),
         Arrays.asList("פיירוז כיסא שולחן"),
         "613 chair+table he explicit both kept");
        eq(gateExplicit("פיירוז שולחן מיטה",
         "פיירוז שולחן מיטה"),
         Arrays.asList("פיירוז שולחן מיטה"),
         "613 tables+bed he explicit both kept");
        eq(gateExplicit("פיירוז מיטה שולחן",
         "פיירוז מיטה שולחן"),
         Arrays.asList("פיירוז מיטה שולחן"),
         "613 bed+table he explicit both kept");
        eq(gateExplicit("פיירוז שולחן ספה",
         "פיירוז שולחן ספה"),
         Arrays.asList("פיירוז שולחן ספה"),
         "613 tables+sofa he explicit both kept");
        eq(gateExplicit("פיירוז ספה שולחן",
         "פיירוז ספה שולחן"),
         Arrays.asList("פיירוז ספה שולחן"),
         "613 sofa+table he explicit both kept");
        eq(gateExplicit("פיירוז שולחן מפתח",
         "פיירוז שולחן מפתח"),
         Arrays.asList("פיירוז שולחן מפתח"),
         "613 tables+key he explicit both kept");
        eq(gateExplicit("פיירוז שולחן פנס",
         "פיירוז שולחן פנס"),
         Arrays.asList("פיירוז שולחן פנס"),
         "613 tables+flashlight he explicit both");
        eq(gateExplicit("פיירוז שולחן מנורה",
         "פיירוז שולחן מנורה"),
         Arrays.asList("פיירוז שולחן מנורה"),
         "613 tables+lamp he explicit both kept");
        eq(gateExplicit("פיירוז מנורה שולחן",
         "פיירוז מנורה שולחן"),
         Arrays.asList("פיירוז מנורה שולחן"),
         "613 lamp+table he explicit both kept");
        eq(gateExplicit("פיירוז שולחנות מראות",
         "פיירוז שולחנות מראות"),
         Arrays.asList("פיירוז שולחנות מראות"),
         "613 tables+mirrors he explicit both");
        eq(gateExplicit("פיירוז שולחן וילון",
         "פיירוז שולחן וילון"),
         Arrays.asList("פיירוז שולחן וילון"),
         "613 tables+curtain he explicit both");
        eq(gateExplicit("פיירוז חלון שולחן",
         "פיירוז חלון שולחן"),
         Arrays.asList("פיירוז חלון שולחן"),
         "613 window+table he explicit both");
        eq(gateExplicit("فيروز طاولة كرسي",
         "فيروز طاولة كرسي"),
         Arrays.asList("فيروز طاولة كرسي"),
         "613 tables+chair ar explicit both kept");
        eq(gateExplicit("فيروز طاولة سرير",
         "فيروز طاولة سرير"),
         Arrays.asList("فيروز طاولة سرير"),
         "613 tables+bed ar explicit both kept");
        eq(gateExplicit("فيروز طاولة كنبة",
         "فيروز طاولة كنبة"),
         Arrays.asList("فيروز طاولة كنبة"),
         "613 tables+sofa ar explicit both kept");
        eq(gateExplicit("فيروز طاولة مفتاح",
         "فيروز طاولة مفتاح"),
         Arrays.asList("فيروز طاولة مفتاح"),
         "613 tables+key ar explicit both kept");
        eq(gateExplicit("فيروز طاولة كشاف",
         "فيروز طاولة كشاف"),
         Arrays.asList("فيروز طاولة كشاف"),
         "613 tables+flashlight ar explicit both");
        eq(gateExplicit("فيروز طاولة مرايا",
         "فيروز طاولة مرايا"),
         Arrays.asList("فيروز طاولة مرايا"),
         "613 tables+mirrors ar explicit both");
        eq(gateExplicit("فيروز طاولة ستارة",
         "فيروز طاولة ستارة"),
         Arrays.asList("فيروز طاولة ستارة"),
         "613 tables+curtain ar explicit both");
        eq(gateExplicit("Fairuz table perfume",
         "fairuz table perfume"),
         Arrays.asList("Fairuz table perfume"),
         "613 tables+perfume explicit both kept");
        eq(gateExplicit("Fairuz table fashion",
         "fairuz table fashion"),
         Arrays.asList("Fairuz table fashion"),
         "613 tables+fashion explicit both kept");

        // לא מצילה רעש אחר ולהפך, כולל מיטות,
        // כיסאות, ספות, וילונות, מראות, חלונות,
        // דלתות, מנעולים ומנורת־שולחן בשני
        // הכיוונים, מפתח/פנס/מנורה/נרות/פמוטים/
        // מגנטים/איפור/בושם/אופנה/תכשיטים/
        // משקפי־שמש וכל המשפחות, אחים
        // ומילות־שיר
        String[][] other = {
         {"فيروز سرير", "fairuz table"},
         {"Fairuz table", "fairuz bed"},
         {"פיירוז מיטה", "פיירוז שולחן"},
         {"פיירוז שולחן", "פיירוז מיטה"},
         {"فيروز أسرة نوم", "fairuz tables"},
         {"Fairuz tables", "fairuz beds"},
         {"فيروز كرسي", "fairuz table"},
         {"Fairuz table", "fairuz chair"},
         {"פיירוז כיסא", "פיירוז שולחן"},
         {"פיירוז שולחן", "פיירוז כיסא"},
         {"فيروز كراسي", "fairuz tables"},
         {"Fairuz tables", "fairuz chairs"},
         {"فيروز كنبة", "fairuz table"},
         {"Fairuz table", "fairuz sofa"},
         {"פיירוז ספה", "פיירוז שולחן"},
         {"פיירוז שולחן", "פיירוז ספה"},
         {"فيروز كنبات", "fairuz tables"},
         {"Fairuz tables", "fairuz sofas"},
         {"Fairuz couch", "fairuz table"},
         {"Fairuz table", "fairuz couch"},
         {"Fairuz table lamp", "fairuz table"},
         {"Fairuz table", "fairuz table lamp"},
         {"فيروز مصباح طاولة", "fairuz table"},
         {"Fairuz table", "فيروز مصباح طاولة"},
         {"פיירוז מנורת שולחן", "פיירוז שולחן"},
         {"פיירוז שולחן", "פיירוז מנורת שולחן"},
         {"فيروز ستارة", "fairuz table"},
         {"Fairuz table", "fairuz curtain"},
         {"פיירוז וילון", "פיירוז שולחן"},
         {"פיירוז שולחן", "פיירוז וילון"},
         {"فيروز ستائر", "fairuz tables"},
         {"Fairuz tables", "fairuz curtains"},
         {"Fairuz window curtain", "fairuz table"},
         {"Fairuz table", "fairuz window curtain"},
         {"فيروز مرآة", "fairuz table"},
         {"Fairuz table", "fairuz mirror"},
         {"פיירוז מראה", "פיירוז שולחן"},
         {"פיירוז שולחן", "פיירוז מראה"},
         {"فيروز مرايا", "fairuz tables"},
         {"Fairuz tables", "fairuz mirrors"},
         {"فيروز شباك", "fairuz table"},
         {"Fairuz table", "fairuz window"},
         {"פיירוז חלון", "פיירוז שולחן"},
         {"פיירוז שולחן", "פיירוז חלון"},
         {"فيروز شبابيك", "fairuz tables"},
         {"Fairuz tables", "fairuz windows"},
         {"فيروز باب", "fairuz table"},
         {"Fairuz table", "fairuz door"},
         {"פיירוז דלת", "פיירוז שולחן"},
         {"פיירוז שולחן", "פיירוז דלת"},
         {"فيروز قفل", "fairuz table"},
         {"Fairuz table", "fairuz lock"},
         {"פיירוז מנעול", "פיירוז שולחן"},
         {"פיירוז שולחן", "פיירוז מנעול"},
         {"فيروز قفل باب", "fairuz table"},
         {"Fairuz table", "fairuz door lock"},
         {"فيروز مفتاح", "fairuz table"},
         {"Fairuz table", "fairuz key"},
         {"פיירוז מפתח", "פיירוז שולחן"},
         {"פיירוז שולחן", "פיירוז מפתח"},
         {"فيروز سلسلة مفاتيح", "fairuz table"},
         {"Fairuz table", "fairuz keychain"},
         {"فيروز سلسلة", "fairuz table"},
         {"Fairuz table", "fairuz chain"},
         {"فيروز خاتم", "fairuz table"},
         {"Fairuz table", "fairuz ring"},
         {"فيروز كشاف", "fairuz table"},
         {"Fairuz table", "fairuz flashlight"},
         {"פיירוז פנסים", "פיירוז שולחנות"},
         {"פיירוז שולחנות", "פיירוז פנסים"},
         {"فيروز مصباح", "fairuz table"},
         {"Fairuz table", "fairuz lamp"},
         {"فيروز شمعة", "fairuz table"},
         {"Fairuz table", "fairuz candle"},
         {"פיירוז נרות", "פיירוז שולחנות"},
         {"פיירוז שולחנות", "פיירוז נרות"},
         {"فيروز شمعدان", "fairuz table"},
         {"Fairuz table", "fairuz candlestick"},
         {"فيروز مغناطيس", "fairuz table"},
         {"Fairuz table", "fairuz magnet"},
         {"פיירוז מגנטים", "פיירוז שולחנות"},
         {"فيروز مكياج", "fairuz table"},
         {"Fairuz table", "fairuz makeup"},
         {"فيروز عطر", "fairuz table"},
         {"Fairuz table", "fairuz perfume"},
         {"فيروز أزياء", "fairuz tables"},
         {"Fairuz tables", "fairuz fashion"},
         {"פיירוז בושם", "פיירוז שולחנות"},
         {"פיירוז שולחנות", "פיירוז אופנה"},
         {"פיירוז איפור", "פיירוז שולחן"},
         {"فيروز نظارات شمسية", "fairuz table"},
         {"Fairuz table", "fairuz sunglasses"},
         {"פיירוז משקפי שמש", "פיירוז שולחנות"},
         {"فيروز ملصقات", "fairuz table"},
         {"Fairuz table", "fairuz sticker"},
         {"Fairuz wallpaper", "fairuz tables"},
         {"Fairuz tables", "fairuz wallpaper"},
         {"فيروز صور", "fairuz table"},
         {"Fairuz table", "fairuz photos"},
         {"فيروز صورة طاولة", "فيروز صور"},
         {"Fairuz design", "fairuz table design"},
         {"فيروز تصميم", "فيروز تصميم الطاولة"},
         {"פיירוז עיצוב", "פיירוז עיצוב שולחנות"},
         {"فيروز طاولة مقابلة", "fairuz table"},
         {"Fairuz table", "fairuz interview"},
         {"فيروز طاولة ملصقات", "fairuz table"},
         {"فيروز مظلة", "fairuz table"},
         {"Fairuz table", "fairuz umbrella"},
         {"فيروز مجوهرات", "fairuz tables"},
         {"Fairuz tables", "fairuz jewelry"},
         {"فيروز أقراط", "fairuz table"},
         {"Fairuz table", "fairuz earrings"},
         {"فيروز أحذية", "fairuz table"},
         {"Fairuz table", "fairuz shoes"},
         {"فيروز حقائب", "fairuz tables"},
         {"Fairuz tables", "fairuz handbag"},
         {"فيروز ساعات", "fairuz table"},
         {"Fairuz table", "fairuz watch"},
         {"فيروز قبعات", "fairuz tables"},
         {"Fairuz tables", "fairuz hat"},
         {"فيروز قميص", "fairuz table"},
         {"Fairuz table", "fairuz shirt"},
         {"فيروز فستان", "fairuz tables"},
         {"Fairuz tables", "fairuz dress"},
         {"فيروز بناطيل", "fairuz table"},
         {"Fairuz table", "fairuz pants"},
         {"فيروز معاطف", "fairuz tables"},
         {"Fairuz tables", "fairuz coat"},
         {"فيروز أوشحة", "fairuz table"},
         {"Fairuz table", "fairuz scarf"},
         {"فيروز قفازات", "fairuz tables"},
         {"Fairuz tables", "fairuz gloves"},
         {"فيروز جوارب", "fairuz table"},
         {"Fairuz table", "fairuz socks"},
         {"فيروز أحزمة", "fairuz tables"},
         {"Fairuz tables", "fairuz belts"},
         {"فيروز ربطات عنق", "fairuz table"},
         {"Fairuz table", "fairuz ties"},
         {"فيروز محافظ", "fairuz tables"},
         {"Fairuz tables", "fairuz wallets"},
         {"פיירוז נעליים", "פיירוז שולחנות"},
         {"פיירוז שולחנות", "פיירוז תיקים"},
         {"פיירוז שולחנות", "פיירוז שעונים"},
         {"פיירוז שולחן", "פיירוז כובעים"},
         {"פיירוז חולצות", "פיירוז שולחן"},
         {"פיירוז שולחן", "פיירוז שמלות"},
         {"פיירוז מכנסיים", "פיירוז שולחנות"},
         {"פיירוז שולחנות", "פיירוז מעילים"},
         {"פיירוז צעיפים", "פיירוז שולחן"},
         {"פיירוז שולחן", "פיירוז כפפות"},
         {"פיירוז גרביים", "פיירוז שולחנות"},
         {"פיירוז שולחנות", "פיירוז חגורות"},
         {"פיירוז עניבות", "פיירוז שולחן"},
         {"פיירוז שולחן", "פיירוז ארנקים"},
         {"פיירוז מטרייה", "פיירוז שולחנות"},
         {"פיירוז שולחנות", "פיירוז תכשיטים"},
         {"פיירוז פמוטים", "פיירוז שולחן"},
         {"פיירוז מנורה", "פיירוז שולחנות"},
         {"פיירוז כיסאות", "פיירוז שולחנות"},
         {"פיירוז שולחנות", "פיירוז כיסאות"},
         {"פיירוז ספות", "פיירוז שולחנות"},
         {"פיירוז שולחנות", "פיירוז ספות"},
         {"פיירוז מראות", "פיירוז שולחנות"},
         {"פיירוז שולחנות", "פיירוז חלונות"},
         {"פיירוז וילונות", "פיירוז שולחנות"},
         {"פיירוז שולחנות", "פיירוז וילונות"},
         {"פיירוז מיטות", "פיירוז שולחנות"},
         {"פיירוז שולחנות", "פיירוז מיטות"}};
        for (String[] e : other) {
            eq(gateExplicit(e[0], e[1]),
             Collections.emptyList(),
             "613 tables other gate " + e[0]
             + " <- " + e[1]);
            eq(Net.tablesCleanSuggestions(
             Arrays.asList(e[0],
              "فيروز نسم علينا الهوى"), e[1]),
             Arrays.asList("فيروز نسم علينا الهوى"),
             "613 tables other sugg " + e[0]
             + " <- " + e[1]);
        }

        // כוונות בלי ערבית מזויפת, לכל צורה בנפרד
        String[][] intent = {
         {"fairuz table", "طاولة", "تابلي"},
         {"fairuz tables", "طاولات", "تابليس"},
         {"פיירוז שולחן", "طاولة", "شولحن"},
         {"פיירוז שולחנות", "طاولات", "شولحنوت"},
         {"פיירוז השולחן", "طاولة", "هشولحن"},
         {"פיירוז השולחנות", "طاولات", "هشولحنوت"},
         {"פיירוז בשולחנות", "طاولات", "بشولحنوت"},
         {"fairuz table photo", "صورة طاولة",
          "تابلي"},
         {"fairuz tables photo", "صورة طاولات",
          "تابليس"},
         {"פיירוז תמונת שולחן", "صورة طاولة",
          "شولحن"},
         {"פיירוז תמונות שולחנות", "صورة طاولات",
          "شولحنوت"},
         {"fairuz table design", "تصميم الطاولة",
          "تابلي"},
         {"fairuz tables design",
          "تصميم الطاولات", "تابليس"},
         {"פיירוז עיצוב שולחן", "تصميم الطاولة",
          "شولحن"},
         {"פיירוז עיצוב שולחנות",
          "تصميم الطاولات", "شولحنوت"}};
        for (String[] e : intent) {
            String got = Net.tablesQueryToArabic(
             e[0], Logic.queryToArabic(e[0]));
            ok(got.contains(e[1]),
             "613 tables intent " + e[0]
             + " -> " + got);
            ok(!got.contains(e[2]),
             "613 tables intent no fake " + e[0]
             + " -> " + got);
            String fam = Net.familyQueryToArabic(
             e[0], Logic.queryToArabic(e[0]));
            ok(fam.contains(e[1]) && !fam.contains(e[2]),
             "613 tables family intent " + e[0]
             + " -> " + fam);
        }
        ok(Net.tablesQueryToArabic("فيروز طاولة",
         Logic.queryToArabic("فيروز طاولة"))
         .contains("طاولة"),
         "613 tables intent arabic kept");
        ok(Net.tablesQueryToArabic(
         "فيروز طاولات",
         Logic.queryToArabic("فيروز طاولات"))
         .contains("طاولات"),
         "613 tables intent arabic plural kept");
        String bedAr = Net.familyQueryToArabic(
         "fairuz bed",
         Logic.queryToArabic("fairuz bed"));
        ok(bedAr.contains("سرير")
         && !bedAr.contains("طاولة"),
         "613 bed intent not tables " + bedAr);
        String chairAr = Net.familyQueryToArabic(
         "fairuz chair",
         Logic.queryToArabic("fairuz chair"));
        ok(chairAr.contains("كرسي")
         && !chairAr.contains("طاولة"),
         "613 chair intent not tables " + chairAr);
        String tableAr = Net.familyQueryToArabic(
         "fairuz table",
         Logic.queryToArabic("fairuz table"));
        ok(tableAr.contains("طاولة")
         && !tableAr.contains("كرسي")
         && !tableAr.contains("سرير")
         && !tableAr.contains("كنبة")
         && !tableAr.contains("مصباح"),
         "613 table intent not others " + tableAr);
        String sofaAr = Net.familyQueryToArabic(
         "fairuz sofa",
         Logic.queryToArabic("fairuz sofa"));
        ok(sofaAr.contains("كنبة")
         && !sofaAr.contains("طاولة"),
         "613 sofa intent not tables " + sofaAr);
        String lampAr = Net.familyQueryToArabic(
         "fairuz table lamp",
         Logic.queryToArabic("fairuz table lamp"));
        ok(lampAr.contains("مصباح طاولة"),
         "613 table lamp intent lamps " + lampAr);
        String curAr = Net.familyQueryToArabic(
         "fairuz curtain",
         Logic.queryToArabic("fairuz curtain"));
        ok(curAr.contains("ستارة")
         && !curAr.contains("طاولة"),
         "613 curtain intent not tables " + curAr);
        String mirAr = Net.familyQueryToArabic(
         "fairuz mirror",
         Logic.queryToArabic("fairuz mirror"));
        ok(mirAr.contains("مرآة")
         && !mirAr.contains("طاولة"),
         "613 mirror intent not tables " + mirAr);
        // שתי משפחות בכוונה אחת בלי למחוק صورة
        // של משפחה אחרת
        String twoFam = Net.familyQueryToArabic(
         "fairuz table sofa",
         Logic.queryToArabic("fairuz table sofa"));
        ok(twoFam.contains("طاولة")
         && twoFam.contains("كنبة"),
         "613 tables intent two families " + twoFam);
        String twoFam2 = Net.familyQueryToArabic(
         "fairuz sofa table",
         Logic.queryToArabic("fairuz sofa table"));
        ok(twoFam2.contains("طاولة")
         && twoFam2.contains("كنبة"),
         "613 sofa table intent two " + twoFam2);
        String twoChair = Net.familyQueryToArabic(
         "fairuz table chair",
         Logic.queryToArabic("fairuz table chair"));
        ok(twoChair.contains("طاولة")
         && twoChair.contains("كرسي"),
         "613 table chair intent two " + twoChair);
        String twoBed = Net.familyQueryToArabic(
         "fairuz table bed",
         Logic.queryToArabic("fairuz table bed"));
        ok(twoBed.contains("طاولة")
         && twoBed.contains("سرير"),
         "613 table bed intent two " + twoBed);
        String twoCur = Net.familyQueryToArabic(
         "fairuz table curtain",
         Logic.queryToArabic("fairuz table curtain"));
        ok(twoCur.contains("طاولة")
         && twoCur.contains("ستارة"),
         "613 table curtain intent two " + twoCur);
        String twoCurHe = Net.familyQueryToArabic(
         "פיירוז שולחן וילון",
         Logic.queryToArabic("פיירוז שולחן וילון"));
        ok(twoCurHe.contains("طاولة")
         && twoCurHe.contains("ستارة"),
         "613 table curtain he intent two "
         + twoCurHe);
        String twoMir = Net.familyQueryToArabic(
         "fairuz table mirror",
         Logic.queryToArabic("fairuz table mirror"));
        ok(twoMir.contains("طاولة")
         && twoMir.contains("مرآة"),
         "613 table mirror intent two " + twoMir);
        String twoFamHe = Net.familyQueryToArabic(
         "פיירוז שולחן מנורה",
         Logic.queryToArabic("פיירוז שולחן מנורה"));
        ok(twoFamHe.contains("طاولة")
         && twoFamHe.contains("مصباح"),
         "613 tables intent two families he "
         + twoFamHe);
        String photoOther = Net.familyQueryToArabic(
         "fairuz chain photo table",
         Logic.queryToArabic(
          "fairuz chain photo table"));
        ok(photoOther.contains("صورة سلسلة")
         && photoOther.contains("طاولة"),
         "613 tables intent chain photo kept "
         + photoOther);
        String photoOther2 = Net.familyQueryToArabic(
         "fairuz table photo chain",
         Logic.queryToArabic(
          "fairuz table photo chain"));
        ok(photoOther2.contains("صورة طاولة")
         && photoOther2.contains("سلسلة"),
         "613 tables intent table photo kept "
         + photoOther2);
        // צירוף־שיר אינו כוונת שולחן מסחרי,
        // וכינוי/דימוי נשמרים כמות שהם, והמומר
        // מתוקן ל־على الطاولة בלי מזויף. table
        // כּלוח/טבלה אינו שולחנות
        String songAr = Net.familyQueryToArabic(
         "fairuz on the table",
         Logic.queryToArabic(
          "fairuz on the table"));
        ok(songAr.contains("على الطاولة")
         && !songAr.contains("تابلي"),
         "613 tables intent song kept " + songAr);
        String songHe = Net.familyQueryToArabic(
         "פיירוז על השולחן",
         Logic.queryToArabic("פיירוז על השולחן"));
        ok(songHe.contains("على الطاولة")
         && !songHe.contains("هشولحن"),
         "613 tables intent song he kept " + songHe);
        String poss = Net.familyQueryToArabic(
         "فيروز طاولتي",
         Logic.queryToArabic("فيروز طاولتي"));
        ok(poss.contains("طاولتي"),
         "613 possessive intent kept " + poss);
        String poss2 = Net.familyQueryToArabic(
         "فيروز طاولتها",
         Logic.queryToArabic("فيروز طاولتها"));
        ok(poss2.contains("طاولتها"),
         "613 possessive her intent kept " + poss2);
        String simile = Net.familyQueryToArabic(
         "فيروز كالطاولة",
         Logic.queryToArabic("فيروز كالطاولة"));
        ok(simile.contains("كالطاولة"),
         "613 simile intent kept " + simile);
        String contents = Net.familyQueryToArabic(
         "fairuz table of contents",
         Logic.queryToArabic(
          "fairuz table of contents"));
        ok(contents.contains("فهرس المحتويات")
         && !contents.contains("طاولة"),
         "613 contents intent not tables "
         + contents);
        String periodic = Net.familyQueryToArabic(
         "fairuz periodic table",
         Logic.queryToArabic(
          "fairuz periodic table"));
        ok(periodic.contains("الجدول الدوري")
         && !periodic.contains("طاولة"),
         "613 periodic intent not tables "
         + periodic);
        String shulchan = Net.familyQueryToArabic(
         "פיירוז שולחן ערוך",
         Logic.queryToArabic("פיירוז שולחן ערוך"));
        ok(!shulchan.contains("طاولة"),
         "613 shulchan aruch intent not tables "
         + shulchan);

        // עוברים: שיר אמיתי, פריד חכאית גרמי,
        // אקפלה, שמע־בלבד, radio edit, קרדיט־עיצוב,
        // מילה־בשיר, כינויי שייכות ודימוי
        String[] keep = {"فيروز نسم علينا الهوى",
         "فيروز نسم علينا الهوى بدون موسيقى",
         "فيروز صوت فقط", "Fairuz radio edit",
         "Fairuz a cappella", "פיירוז אקפלה",
         "فيروز نسم علينا الهوى تصميم الطاولة",
         "Fairuz table design",
         "Fairuz tables design",
         "פיירוז עיצוב שולחנות", "פיירוז עיצוב שולחן",
         "فيروز على الطاولة",
         "فيروز على طاولة",
         "فيروز طاولة القلب",
         "فيروز حول الطاولة",
         "Fairuz on the table",
         "Fairuz on the tables",
         "Fairuz table of my heart",
         "Fairuz turn the tables",
         "Fairuz table of contents",
         "Fairuz periodic table",
         "פיירוז על השולחן",
         "פיירוז על השולחנות",
         "פיירוז שולחן הלב",
         "פיירוז שולחן ערוך",
         "فيروز طاولتي", "فيروز طاولتك",
         "فيروز طاولتها", "فيروز طاولتنا",
         "فيروز طاولاتها", "فيروز وطاولتي",
         "فيروز كالطاولة", "فيروز مثل الطاولة",
         "فيروز على السرير",
         "Fairuz on the bed",
         "פיירוז על המיטה",
         "فيروز سريره", "فيروز أغنية الأسرة",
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
            ok(!Net.tablesNoiseHit(k, "פיירוז"),
             "613 tables keep noise " + k);
            eq(gate(k, "فيروز", "פיירוז"),
             Arrays.asList(k),
             "613 tables keep gate " + k);
        }
        // timetable/turntable אינם שולחן מסחרי
        // (רעש אחר ב־Logic עדיין יכול לדחות
        // אותם בשער, אבל לא כמשפחת שולחנות)
        ok(!Net.tablesNoiseHit("Fairuz timetable",
         "פיירוז"), "613 timetable not tables");
        ok(!Net.tablesNoiseHit("Fairuz turntable",
         "פיירוז"), "613 turntable not tables");
        ok(!Net.tablesExplicitQuery(
         "fairuz timetable"),
         "613 timetable not explicit");
        ok(!Net.tablesExplicitQuery(
         "fairuz turntable"),
         "613 turntable not explicit");
        ok(!Net.tablesExplicitQuery("فيروز طاولتي"),
         "613 possessive not explicit");
        ok(!Net.tablesExplicitQuery("فيروز طاولتها"),
         "613 possessive her not explicit");
        ok(!Net.tablesExplicitQuery("فيروز كالطاولة"),
         "613 simile not explicit");
        ok(!Net.tablesExplicitQuery(
         "fairuz table of contents"),
         "613 contents not explicit");
        ok(!Net.tablesExplicitQuery(
         "fairuz periodic table"),
         "613 periodic not explicit");
        ok(!Net.tablesExplicitQuery(
         "פיירוז שולחן ערוך"),
         "613 shulchan aruch not explicit");
        ok(!Net.tablesExplicitQuery(
         "fairuz table lamp"),
         "613 table lamp not tables explicit");
        ok(!Net.tablesNoiseHit("Fairuz table lamp",
         "פיירוז"), "613 table lamp not tables noise");
        eq(gateExplicit("فريد الأطرش حكاية غرامي",
         "פריד אל־אטרש"),
         Arrays.asList("فريد الأطرش حكاية غرامي"),
         "613 tables farid gate kept");
        eq(Net.tablesCleanSuggestions(Arrays.asList(
         "Fairuz table design",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("Fairuz table design",
          "فيروز نسم علينا الهوى"),
         "613 tables credit suggestion kept");
        eq(Net.tablesCleanSuggestions(Arrays.asList(
         "Fairuz on the table",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("Fairuz on the table",
          "فيروز نسم علينا الهوى"),
         "613 tables song suggestion kept");
        eq(Net.tablesCleanSuggestions(Arrays.asList(
         "فيروز على الطاولة",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("فيروز على الطاولة",
          "فيروز نسم علينا الهوى"),
         "613 tables song ar suggestion kept");
        eq(Net.tablesCleanSuggestions(Arrays.asList(
         "פיירוז על השולחן",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("פיירוז על השולחן",
          "فيروز نسم علينا الهوى"),
         "613 tables song he suggestion kept");
        eq(Net.tablesCleanSuggestions(Arrays.asList(
         "فيروز طاولتي",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("فيروز طاولتي",
          "فيروز نسم علينا الهوى"),
         "613 possessive suggestion kept");
        eq(Net.tablesCleanSuggestions(Arrays.asList(
         "فيروز كالطاولة",
         "فيروز نسم علينا الهوى"), "פיירוז"),
         Arrays.asList("فيروز كالطاولة",
          "فيروز نسم علينا الهوى"),
         "613 simile suggestion kept");

        // מילה־בשיר בשאילתה לא מצילה שולחן
        // מסחרי, אבל שיר צירוף־השיר עצמו עובר
        // בשאילתה שלו, וצורה חשופה כן בקשה
        eq(gateExplicit("فيروز طاولة",
         "فيروز على الطاولة"),
         Collections.emptyList(),
         "613 tables song query no rescue ar");
        eq(gateExplicit("Fairuz table",
         "fairuz on the table"),
         Collections.emptyList(),
         "613 tables song query no rescue latin");
        eq(gateExplicit("פיירוז שולחנות",
         "פיירוז על השולחן"),
         Collections.emptyList(),
         "613 tables song query no rescue he");
        eq(gateExplicit("Fairuz table",
         "فيروز طاولة القلب"),
         Collections.emptyList(),
         "613 heart song query no rescue latin");
        eq(gateExplicit("Fairuz table",
         "فيروز طاولتي"),
         Collections.emptyList(),
         "613 possessive query no rescue latin");
        eq(gateExplicit("Fairuz table",
         "فيروز كالطاولة"),
         Collections.emptyList(),
         "613 simile query no rescue");
        eq(gateExplicit("Fairuz table",
         "fairuz table of contents"),
         Collections.emptyList(),
         "613 contents query no rescue");
        eq(gateExplicit("فيروز على الطاولة",
         "فيروز على الطاولة"),
         Arrays.asList("فيروز على الطاولة"),
         "613 tables song query own song ar");
        eq(gateExplicit("Fairuz on the table",
         "fairuz on the table"),
         Arrays.asList("Fairuz on the table"),
         "613 tables song query own song latin");
        eq(gateExplicit("פיירוז על השולחן",
         "פיירוז על השולחן"),
         Arrays.asList("פיירוז על השולחן"),
         "613 tables song query own song he");
        eq(gateExplicit("فيروز طاولة القلب",
         "فيروز طاولة القلب"),
         Arrays.asList("فيروز طاولة القلب"),
         "613 heart song query own song ar");
        eq(gateExplicit("فيروز طاولتي",
         "فيروز طاولتي"),
         Arrays.asList("فيروز طاولتي"),
         "613 possessive query own song ar");
        eq(gateExplicit("פיירוז שולחן ערוך",
         "פיירוז שולחן ערוך"),
         Arrays.asList("פיירוז שולחן ערוך"),
         "613 shulchan aruch query own kept");
        ok(!Net.tablesExplicitQuery(
         "فيروز على الطاولة"),
         "613 tables song not explicit ar");
        ok(!Net.tablesExplicitQuery(
         "fairuz on the table"),
         "613 tables song not explicit latin");
        ok(!Net.tablesExplicitQuery(
         "פיירוז על השולחן"),
         "613 tables song not explicit he");
        ok(Net.tablesExplicitQuery("فيروز طاولة"),
         "613 tables bare ar explicit");
        ok(Net.tablesExplicitQuery("فيروز طاولات"),
         "613 tables bare ar plural explicit");
        ok(Net.tablesExplicitQuery("פיירוז שולחנות"),
         "613 tables bare he explicit");
        ok(Net.tablesExplicitQuery("פיירוז בשולחנות"),
         "613 tables prefixed he explicit");
        ok(Net.tablesExplicitQuery("fairuz table"),
         "613 tables bare latin explicit");
        ok(Net.tablesExplicitQuery("fairuz tables"),
         "613 tables bare latin plural explicit");
        ok(!Net.tablesExplicitQuery(
         "fairuz bed"),
         "613 bed not tables explicit latin");
        ok(!Net.bedsExplicitQuery("fairuz table"),
         "613 table not beds explicit latin");
        ok(!Net.tablesExplicitQuery(
         "fairuz chair"),
         "613 chair not tables explicit latin");
        ok(!Net.chairsExplicitQuery("fairuz table"),
         "613 table not chairs explicit latin");
        ok(!Net.tablesExplicitQuery(
         "fairuz sofa"),
         "613 sofa not tables explicit latin");
        ok(!Net.sofasExplicitQuery("fairuz table"),
         "613 table not sofas explicit latin");
        ok(!Net.tablesExplicitQuery(
         "fairuz curtain"),
         "613 curtain not tables explicit latin");
        ok(!Net.curtainsExplicitQuery("fairuz table"),
         "613 table not curtains explicit latin");
        ok(!Net.tablesExplicitQuery("fairuz mirror"),
         "613 mirror not tables explicit latin");
        ok(!Net.mirrorsExplicitQuery("fairuz table"),
         "613 table not mirrors explicit latin");
        ok(!Net.tablesExplicitQuery("פיירוז מיטה"),
         "613 bed not tables explicit he");
        ok(!Net.bedsExplicitQuery("פיירוז שולחן"),
         "613 table not beds explicit he");
        ok(!Net.tablesExplicitQuery("פיירוז כיסא"),
         "613 chair not tables explicit he");
        ok(!Net.chairsExplicitQuery("פיירוז שולחן"),
         "613 table not chairs explicit he");
        ok(!Net.tablesExplicitQuery("פיירוז ספה"),
         "613 sofa not tables explicit he");
        ok(!Net.sofasExplicitQuery("פיירוז שולחן"),
         "613 table not sofas explicit he");

        // שולחנות אינם גרסה קצרה, גם שולחן קצר
        // כמוצר
        String[] notShort = {"Fairuz table",
         "Fairuz tables",
         "Fairuz short table",
         "Fairuz short tables",
         "فيروز طاولة", "فيروز طاولة قصيرة",
         "فيروز طاولات قصيرة",
         "فيروز الطاولة القصيرة",
         "פיירוז שולחן", "פיירוז שולחן קצר",
         "פיירוז שולחנות קצרים",
         "פיירוז שולחנות קצרות",
         "פיירוז השולחן קצר",
         "פיירוז השולחנות קצרים"};
        for (String t : notShort) {
            ok(!Logic.hasShortVersionMarker(song(t)),
             "613 tables not short marker " + t);
        }
        ok(!Logic.wantsShortVersionQuery(
         "fairuz table"),
         "613 tables not short query");
        ok(!Logic.wantsShortVersionQuery("פיירוז שולחנות"),
         "613 tables not short query he");
        ok(!Logic.wantsShortVersionQuery(
         "فيروز طاولة"),
         "613 tables not short query ar");
        return count;
    }
}
