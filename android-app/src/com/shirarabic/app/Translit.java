package com.shirarabic.app;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * תעתיק ערבית -> עברית כפי שמושר (ض=ד, ظ=ז תמיד).
 *
 * עקרונות ההגייה שמיושמים כאן:
 * - מילון מילים נפוצות/חריגות קודם לכל (Dicts.WORDS), כולל דיאלקטים
 *   מצרי, לבנטיני, מפרצי, עיראקי ומגרבי כפי שהם מושרים.
 * - ה״א הידיעה לפני אות שמש נטמעת: الشمس -> אשמס, والشمس -> ושמס,
 *   للشمس -> לשמס; לפני אות ירח נשמרת: القمر -> אלקמר.
 * - תחיליות و/ف/ب/ל/ك וסיומות כינוי (ها/هم/نا/ني/ك/י/ه) מתפרקות
 *   מול המילון, כך שגם צורות מורכבות מקבלות את ההגייה הנכונה.
 * - ة בסוף מילה נהגית ה, אבל בסמיכות (לפני ال) או עם תנוין נהגית ת:
 *   مدرسة -> מדרסה, مدرسة المدينة -> מדרסת אלמדינה.
 * - ه כינוי בסוף מילה נהגית ו (كتابه -> כתאבו), חוץ מאחרי י/ו ארוכות.
 * - ניקוד חלקי/מלא: דמה -> ו, כסרה -> י, פתחה סופית -> א, שדה מכפילה,
 *   תנוין -> ן/ון/ין, אליף קטנה (ٰ) -> א, סוכון וטטוויל נופלים.
 * - אליף פארקה אחרי واو الجماعة נופלת: كتبوا -> כתבו.
 * - וגם עברית -> ערבית לחיפוש.
 */
final class Translit {
    private static final Map<Character, String> AR2HE = new HashMap<>();
    private static final Map<Character, Character> FINALS = new HashMap<>();
    private static final String SUN = "تثدذرزسشصضطظلن";
    private static final Set<String> NOT_ARTICLE = new HashSet<>();

    static {
        String[][] m = {
            {"ا","א"},{"أ","א"},{"إ","א"},{"آ","א"},{"ٱ","א"},{"ء","א"},{"ؤ","ו"},{"ئ","י"},
            {"ب","ב"},{"ت","ת"},{"ث","ת׳"},{"ج","ג׳"},{"ح","ח"},{"خ","ח׳"},{"د","ד"},{"ذ","ד׳"},
            {"ر","ר"},{"ز","ז"},{"س","ס"},{"ش","ש"},{"ص","צ"},{"ض","ד"},{"ط","ט"},{"ظ","ז"},
            {"ع","ע"},{"غ","ע׳"},{"ف","פ"},{"ق","ק"},{"ك","כ"},{"ل","ל"},{"م","מ"},{"ن","נ"},
            {"ه","ה"},{"ة","ה"},{"و","ו"},{"ي","י"},{"ى","א"},{"پ","פ"},{"چ","צ׳"},{"گ","ג"},{"ڤ","ו׳"},
            {"؟","?"},{"،",","},{"؛",";"},{"٪","%"}
        };
        for (String[] p : m) AR2HE.put(p[0].charAt(0), p[1]);
        FINALS.put('מ','ם'); FINALS.put('נ','ן'); FINALS.put('פ','ף');
        FINALS.put('צ','ץ'); FINALS.put('כ','ך');
        // מילים שמתחילות ב־ال אבל זו לא ה״א הידיעה (בניין افتعل וכדומה)
        String[] na = {"التقى","التقيت","التفت","التزم","التمس","التحق","التصق","التهب",
            "التهم","التقط","التوى","التبس","التحم","التخبط","التف","التحف","التجأ",
            "الذي","التي","الذين","اللذين","اللاتي","اللواتي","الآن","الله","اللهم",
            "التزام","التفات","التحاق","التماس","التقاء","التواء","التهاب","التصاق",
            "التقاط","التباس","التحام","التجاء","التفاف","التحاف","التهام"};
        for (String s : na) NOT_ARTICLE.add(s);
    }

    private Translit() {}

    /** תיקוני משתמש: מילון חריגים אישי שגובר על הכללים והמילון. */
    private static final Map<String, String> CUSTOM = new HashMap<>();
    static void setCustomTranslit(Map<String, String> custom) {
        CUSTOM.clear();
        if (custom == null) return;
        for (Map.Entry<String, String> e : custom.entrySet()) {
            if (e.getKey() != null && e.getValue() != null
                    && !e.getValue().trim().isEmpty()) {
                CUSTOM.put(stripMarks(e.getKey().trim()),
                        e.getValue().trim().replace("ץ׳", "ד")
                                .replace("ט׳", "ז"));
            }
        }
    }
    static int customTranslitCount() { return CUSTOM.size(); }

    private static final java.util.List<Map.Entry<String, String>> PHRASE_LIST =
            new java.util.ArrayList<>();
    static {
        PHRASE_LIST.addAll(Dicts.PHRASES.entrySet());
        PHRASE_LIST.sort((a, b) -> b.getKey().length() - a.getKey().length());
    }

    private static boolean isMark(char c) {
        return (c >= '\u064B' && c <= '\u0652') || c == '\u0670' || c == '\u0640'
                || (c >= '\u0653' && c <= '\u0655') || c == '\u0674';
    }

    static String stripMarks(String s) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < s.length(); i++) if (!isMark(s.charAt(i))) b.append(s.charAt(i));
        return b.toString();
    }

    /** צורות חלופיות לחיפוש במילון: همزة/ى/ة כפי שכותבים בלי הקפדה. */
    private static String dictLookup(String clean) {
        String hit = CUSTOM.get(clean);
        if (hit != null) return hit;
        hit = Dicts.WORDS.get(clean);
        if (hit != null) return hit;
        String v = clean.replace('أ', 'ا').replace('إ', 'ا').replace('آ', 'ا')
                .replace('ٱ', 'ا');
        hit = Dicts.WORDS.get(v);
        if (hit != null) return hit;
        v = v.replace('ى', 'ي');
        hit = Dicts.WORDS.get(v);
        if (hit != null) return hit;
        if (v.endsWith("ه")) {
            hit = Dicts.WORDS.get(v.substring(0, v.length() - 1) + "ة");
            if (hit != null) return hit;
        }
        if (v.endsWith("ة")) {
            hit = Dicts.WORDS.get(v.substring(0, v.length() - 1) + "ه");
            if (hit != null) return hit;
        }
        return null;
    }

    private static String applyFinals(String word) {
        if (word.isEmpty()) return word;
        // 53.7: ك שורשית בסוף שם (شباك שבאכ) לא הופכת ל־ך
        // של כינוי ـك; هناك הינאך נשמר ככינוי אמיתי.
        // 54.0: دومينيك דומיניק — ק סופית של שם, לא ך.
        if (word.equals("שבאכ") || word.equals("דומיניק")) return word;
        // 54.0: עיראקי צ׳ סופית (هواچ הואצ׳, عينيچ עיניצ׳,
        // وينچ וינצ׳) — צ לפני גרש אינה הופכת ל־ץ.
        if (word.endsWith("צ׳")) return word;
        char[] chars = word.toCharArray();
        for (int i = chars.length - 1; i >= 0; i--) {
            if (chars[i] == '׳') continue;
            // סופיות גם כשהאות האחרונה מנוקדת: عَلَيْكُمْ -> ...כֻם
            if (chars[i] >= '\u05B0' && chars[i] <= '\u05C7') continue;
            Character f = FINALS.get(chars[i]);
            if (f != null) chars[i] = f;
            break;
        }
        return new String(chars);
    }

    private static String unfinal(String word) {
        if (word == null || word.isEmpty()) return word;
        char last = word.charAt(word.length() - 1);
        String open = null;
        switch (last) {
            case 'ם': open = "מ"; break;
            case 'ן': open = "נ"; break;
            case 'ף': open = "פ"; break;
            case 'ץ': open = "צ"; break;
            case 'ך': open = "כ"; break;
            default: break;
        }
        return open == null ? word
                : word.substring(0, word.length() - 1) + open;
    }

    /** הטמעת ה״א הידיעה לפני אות שמש: الشمس -> אשמס, والشمس -> ושמס. */
    private static String assimilateArticle(String raw, String clean) {
        int lamIndex = -1;
        if (clean.length() >= 3 && clean.startsWith("ال")) {
            lamIndex = 1;
        } else if (clean.length() >= 5 && "وف".indexOf(clean.charAt(0)) >= 0
                && "بكل".indexOf(clean.charAt(1)) >= 0
                && clean.substring(2).startsWith("ال")) {
            lamIndex = 3; // وبالشمس -> ובשמס (תחילית כפולה)
        } else if (clean.length() >= 4 && "وفبكل".indexOf(clean.charAt(0)) >= 0
                && clean.substring(1).startsWith("ال")) {
            lamIndex = 2;
        } else if (clean.length() >= 3 && clean.startsWith("لل")) {
            lamIndex = 1;
        }
        if (lamIndex < 0) return raw;
        int sunIndex = lamIndex + 1;
        if (sunIndex >= clean.length()) return raw;
        char sun = clean.charAt(sunIndex);
        if (SUN.indexOf(sun) < 0 || sun == 'ل') return raw;
        // 54.1: שמות מיודעים שמתנגשים בגזע VIII כן
        // מקבלים הטמעת שמש: التفاح אתפאח (לא אלתפאח),
        // التمساح/التهمة/التحف/التبسم/التفاؤل/التفاصيل.
        // פועלי VIII (التزم/التفت/التقى) נשארים בלי הטמעה.
        {
            String artStem = clean;
            if (artStem.length() >= 5
                    && "وف".indexOf(artStem.charAt(0)) >= 0
                    && "بكل".indexOf(artStem.charAt(1)) >= 0) {
                artStem = artStem.substring(2);
            } else if (artStem.length() >= 4
                    && "وفبكل".indexOf(artStem.charAt(0)) >= 0
                    && artStem.substring(1).startsWith("ال")) {
                artStem = artStem.substring(1);
            }
            boolean sunNoun = false;
            for (String sn : new String[]{"التفاح", "التفاحة",
                    "التمساح", "التهمة", "التهم", "التحف",
                    "التحفة", "التبسم", "التفاؤل", "التفاهم",
                    "التفاني", "التفاصيل", "التفاسير"}) {
                if (artStem.equals(sn)) sunNoun = true;
            }
            if (!sunNoun && NOT_ARTICLE.contains(clean)) {
                return raw;
            }
            if (sunNoun) {
                StringBuilder outN = new StringBuilder();
                int baseN = 0;
                for (int i = 0; i < raw.length(); i++) {
                    char ch = raw.charAt(i);
                    if (isMark(ch)) { outN.append(ch); continue; }
                    if (baseN == lamIndex
                            || (lamIndex >= 2
                                && baseN == lamIndex - 1)) {
                        baseN++; continue;
                    }
                    baseN++; outN.append(ch);
                }
                return outN.toString();
            }
        }
        // גזע אחרי תחילית: والتهب/التزمت/للذي אינם ה״א הידיעה
        String stem = lamIndex >= 2 ? clean.substring(lamIndex - 1) : clean;
        if (NOT_ARTICLE.contains(stem)) return raw;
        // ה״א הידיעה על שם־פעולה VIII: الالتزام, לא הטמעה כפולה
        if (clean.startsWith("ال")
                && NOT_ARTICLE.contains(clean.substring(2))) return raw;
        for (String na : NOT_ARTICLE) {
            if (na.equals("الذي") || na.equals("التي")
                    || na.equals("الذين")) continue;
            if (stem.startsWith(na) && stem.length() > na.length()) {
                return raw;
            }
        }
        // الذي/التي רק כמילה/כינוי, לא תחילית של التين/التيار
        for (String rel : new String[]{"الذي", "التي", "الذين"}) {
            if (stem.equals(rel)) return raw;
            if (stem.startsWith(rel)) {
                String rest = stem.substring(rel.length());
                if (rest.matches("ها|هم|نا|كم|كن|ك|ه|ي")) return raw;
            }
        }
        if (clean.length() - (lamIndex + 1) < 2) return raw;
        StringBuilder out = new StringBuilder();
        int base = 0;
        for (int i = 0; i < raw.length(); i++) {
            char ch = raw.charAt(i);
            if (isMark(ch)) { out.append(ch); continue; }
            // עם תחילית גם האליף של ה״א הידיעה נופלת: والشمس -> ושמס,
            // וبالشمس -> ובשמס. השדה נשמרת: בניקוד היא דגש (אַשַּׁמְס).
            if (base == lamIndex || (lamIndex >= 2 && base == lamIndex - 1)) {
                base++; continue;
            }
            base++; out.append(ch);
        }
        return out.toString();
    }

    // 50.7: כו מצרי (بحبكو/عيونكو/شفتكو) כינוי־רבים, לפני ك.
    // מاكو/שكو לא נשברים: מא+כו=מאכו, גזע ש קצר מדי לפירוק.
    private static final String[] SUFFIXES = {"هما", "كما", "ها", "هم", "هن", "نا", "ني", "كم", "كن", "كو", "ك", "ي", "ه"};
    private static final String[] SUFFIX_HE = {"הומא", "כומא", "הא", "הום", "הון", "נא", "ני", "כום", "כון", "כו", "ך", "י", "ו"};

    /**
     * פירוק תחילית/סיומת מול המילון: وحبيبي -> וחביבי, بالحب -> באלחוב,
     * قلبه -> קל בו בלי רווח, حياتك -> חייאתך (ة הופכת ת לפני כינוי).
     * מחזיר null אם אין פירוק בטוח.
     */
    private static String decompose(String clean) {
        // חריגים שהפירוק שובר: כינוי לא נדבק, ל־+אללה/אשר, שלילה קצרה
        switch (clean) {
            case "رضاه": return "רדאה";
            case "أنده": case "انده": return "אנדה";
            case "للذي": return "ללד׳י";
            case "للتي": return "ללתי";
            case "لليلة": return "ללילה";
            case "معرفش": return "מערפש";
            case "مقدرش": return "מאדרש";
            case "بحبش": return "בחיבש";
            case "لليل": case "للليل": return "לליל";
            case "بالليل": return "בליל";
            case "قبله": return "קבלו";
            case "نحوه": return "נחוו";
            case "والليالي": return "ולליאלי";
            case "بالليالي": return "בלליאלי";
            // 59.1: لديني אינו لدي+ني, נשמר כמקודם
            case "لديني": return "לדיני";
            case "كالقمر": return "כלקמר";
            case "كالشمس": return "כשמס";
            case "كالليل": return "כלליל";
            case "كالحب": return "כלחוב";
            default: break;
        }
        // 56.3: ضي/ضو (אור) עם כינוי/תחילית כפי ששרים,
        // בלי לאבד את ההכפלה: ضيك דייך (לא דיך), ضوك
        // דווך (לא דוך), ضوها דווהא, عالضو עאדו.
        String[] dayy = dayyForms(clean);
        if (dayy != null) return dayy[0];
        // 56.5: כינוי־שייכות דיאלקטי بتاع/تبع/ديال/مالت
        // עם כינוי/תחילית כפי ששרים: بتاعتنا בתאעתנא
        // (לא בתאעתינא), مالتنا מאלתנא, ديالتنا דיאלתנא.
        String[] poss = possessiveForms(clean);
        if (poss != null) return poss[0];
        // 56.6: "לבד + כינוי" לוحدي/بوحدي/وحدي/لحالي/
        // بروحي وحال/روح עם כינוי כפי ששרים: وحدهما
        // וחדהומא, لوحدهم לוחדהום, لحالك לחאלך.
        String[] alone = aloneForms(clean);
        if (alone != null) return alone[0];
        // ضلّ/ظلّ לבנטיני (נשאר/המשיך) כפי ששרים:
        // ضليت דלית, بيضل בידל, بظل בזל (לא בזיל של צל).
        String[] stay = stayForms(clean);
        if (stay != null) return stay[0];
        // 56.8: زي/إزي + כינוי כפי ששרים: زيه זיו
        // (לא זייה), زيكم זייכום (לא זיכום), وزيك
        // וזייך (לא וזיך), ازيها איזייהא (לא אזיהא).
        String[] zayy = zayyForms(clean);
        if (zayy != null) return zayy[0];
        // 56.9: سوى (siwā, מלבד) + כינוי כפי ששרים:
        // سواك סיואך (לא סוואך), سوايا סיואיא,
        // وسواك וסיואך; ואחותה سوا (sawā, יחד) סווא.
        String[] siwa = siwaForms(clean);
        if (siwa != null) return siwa[0];
        // يا ريت/ياريت + כינוי כפי ששרים (yā rēt):
        // ياريتنا יאריתנא (לא יאריתינא), ريتني ריתני,
        // وياريت ויארית; يا ريتني שתי מילים, ריתני לבדה.
        String[] reet = reetForms(clean);
        if (reet != null) return reet[0];
        // علشان/عشان/مشان (בשביל) + כינוי נדבק כפי
        // ששרים: علشانها עלשאנהא, علشانكي עלשאנכי,
        // וعلشانك ועלשאנך, فعلشانها פעלשאנהא.
        String[] ashan = ashanForms(clean);
        if (ashan != null) return ashan[0];
        // نفس (נפש/עצמי) + כינוי נדבק כפי ששרים:
        // نفسها נפסהא, نفسكي נפסכי, بنفسي בנפסי,
        // ونفسها ונפסהא, لنفسك לנפסך.
        String[] nafs = nafsForms(clean);
        if (nafs != null) return nafs[0];
        // عمر (חיים/גיל) + כינוי נדבק כפי ששרים:
        // عمركي עומריכי (לא עמרכי), عمركو עומריכו,
        // بعمري בעומרי, لعمرك לעומרך, وعمرها ועומרהא.
        String[] umr = umrForms(clean);
        if (umr != null) return umr[0];
        // 57.4: مع (עם) + כינוי נדבק כפי ששרים:
        // معنا מענא (לא מעאנא של معانا), معاك מעאך,
        // ومعك ומעך, فمعايا פמעאיא, بمعنا במענא.
        String[] maa = maaForms(clean);
        if (maa != null) return maa[0];
        // 57.5: غير (מלבד/אחר) + כינוי נדבק כפי ששרים:
        // غيره ע׳ירו (לא ע׳ירה של غيرة), غيرها ע׳ירהא,
        // وغيرك וע׳ירך, بغيرنا בע׳ירנא, لغيرها לע׳ירהא.
        String[] ghayr = ghayrForms(clean);
        if (ghayr != null) return ghayr[0];
        // בין/בינאת (בין) + כינוי נדבק כפי ששרים:
        // بيني ביני, بينك בינך, بيناتنا בינאתנא,
        // ובينك ובינך, לבيناتنا לבינאתנא; بينا (يلا
        // بينا) ובينما נשמרים, אינם כינוי.
        String[] bayn = baynForms(clean);
        if (bayn != null) return bayn[0];
        // دون/بدون (בלי/מלבד) + כינוי נדבק כפי ששרים:
        // دونك דונך, دونها דונהא, بدوني בידוני (לא
        // בדוני), וبدونك ובידונך, לדونك לדונך; دونما/
        // بدونما דונמא/בידונמא, الدون/بدوي נשמרים.
        String[] dun = dunForms(clean);
        if (dun != null) return dun[0];
        // 57.8: قدام (לפני/מול) + כינוי נדבק כפי
        // ששרים: قدامكي קודאמכי (לא קדאמכי), قدامو
        // קודאמו, וקדאמך וקודאמך, לבקדאמהא; قدامى
        // (קדומים) ואקדאם (רגליים) נשמרים.
        String[] quddam = quddamForms(clean);
        if (quddam != null) return quddam[0];
        // 57.9: عند (אצל/יש ל־) + כינוי נדבק כפי
        // ששרים: عندي עינדי (לא ענדי בלי חיריק),
        // عندكي עינדכי, عندهו עינדו, وعندك ועינדך;
        // عندما (כאשר) וعندليب (זמיר) נשמרים.
        String[] ind = indForms(clean);
        if (ind != null) return ind[0];
        // تحت (מתחת) + כינוי נדבק כפי ששרים:
        // تحتنا תחתנא (לא תחתינא בי״וד מדומה),
        // تحتكي תחתכי, تحتهו תחתו, ותחתك ותחתך;
        // فتحت (פתחתי) ותחתاج נשמרים, אינם המשפחה.
        String[] taht = tahtForms(clean);
        if (taht != null) return taht[0];
        // فوق (מעל) + כינוי נדבק כפי ששרים:
        // فوقكي פוקכי, فوقهو פוקו, فوقى פוקי,
        // وفوقك ופוקך; تفوق/يفوقك פועל נשמרים.
        String[] fawq = fawqForms(clean);
        if (fawq != null) return fawq[0];
        // 58.2: جنب (ליד/בצד) + כינוי נדבק כפי
        // ששרים: جنبكي ג׳נבכי, جنبهו ג׳נבו,
        // וג׳נבך; الجنوب/أجنبي/تجنب נשמרים.
        String[] janb = janbForms(clean);
        if (janb != null) return janb[0];
        // 58.3: ضد (נגד) + כינוי נדבק כפי ששרים:
        // ضدك דידך, ضدكي דידכי, ضدهו דידו,
        // ודידך; ضد חשופה/الضد/يضد נשמרים.
        String[] didd = diddForms(clean);
        if (didd != null) return didd[0];
        // 58.4: ورا (מאחורי/אחרי) + כינוי נדבק כפי
        // ששרים: وراها וראהא, وراكي וראכי, ווראך;
        // فورا (מיד) ו־وراء/ورق/ورد נשמרים.
        String[] wara = waraForms(clean);
        if (wara != null) return wara[0];
        // 58.5: قبل (לפני) + כינוי נדבק כפי ששרים:
        // قبلي קבלי, قبلهו קבלו, וקבلكי וקבלכי;
        // قبلة (נשיקה)/مستقبل/قبلما נשמרים.
        String[] qabl = qablForms(clean);
        if (qabl != null) return qabl[0];
        // 58.6: بعد (אחרי) + כינוי נדבק כפי ששרים:
        // بعدي בעדי, بعدهו בעדו, ובعدكي ובעדכי;
        // بعدين (אחר־כך)/بعدما/بعيد נשמרים.
        String[] baad = baadForms(clean);
        if (baad != null) return baad[0];
        // 58.7: حول/حوالي (סביב) + כינוי נדבק כפי
        // ששרים: حولي חולי, حولهو חולו, וحواليكي
        // וחואליכי, حواليا חואליא; أحوال/تحول/حولين
        // נשמרים.
        String[] hawl = hawlForms(clean);
        if (hawl != null) return hawl[0];
        // 58.8: خلف (מאחורי) + כינוי נדבק כפי
        // ששרים: خلفي ח׳לפי, خلفهו ח׳לפו,
        // וخلפכי וח׳לפכי; خلفية/الخلف/خليفة
        // נשמרים.
        String[] khalf = khalfForms(clean);
        if (khalf != null) return khalf[0];
        // 58.9: أمام (לפני/מול) + כינוי נדבק כפי
        // ששרים: أمامي אמאמי, أمامهו אמאמו,
        // ואמאמכי ואמאמכי; إمام (מנהיג)/أمامة/
        // إمامة נשמרים, אינם המשפחה.
        String[] amam = amamForms(clean);
        if (amam != null) return amam[0];
        // 59.0: وسط (באמצע/בתוך) + כינוי נדבק כפי
        // ששרים: وسطكي וסטכי, وسطهو וסטו,
        // וوسطك ווסטך; وسطاء/وسيط/توسط נשמרים.
        // 59.0: الوسطى עם תחילית היא התואר
        // (האמצעית), לא وسط+ى: والوسطى ולוסטא,
        // بالوسطى בלוסטא, للوسطى ללוסטא,
        // وبالوسطى ובלוסטא (לא ולוסטי).
        if (clean.matches("[وف]?[بكل]?الوسطى")
                || clean.matches("[وف]?للوسطى")) {
            StringBuilder preW = new StringBuilder();
            int iW = 0;
            while (iW < clean.length()
                    && "وفبكل".indexOf(clean.charAt(iW)) >= 0
                    && !clean.substring(iW)
                        .startsWith("الوسطى")
                    && !clean.substring(iW)
                        .startsWith("للوسطى")) {
                char cW = clean.charAt(iW++);
                preW.append(cW == 'و' ? "ו"
                        : cW == 'ف' ? "פ"
                        : cW == 'ب' ? "ב"
                        : cW == 'ك' ? "כ" : "ל");
            }
            return preW + (clean.substring(iW)
                    .startsWith("لل") ? "ללוסטא" : "לוסטא");
        }
        String[] wast = wastForms(clean);
        if (wast != null) return wast[0];
        // 59.1: لدى (אצל/יש ל־) + כינוי נדבק כפי
        // ששרים: لديك לדיך, لديكي לדיכי, لديه
        // לדיה, ולדיך ולדיך; والدي/بلدي/لديكش
        // נשמרים, אינם המשפחה.
        String[] lada = ladaForms(clean);
        if (lada != null) return lada[0];
        // 59.2: تجاه (מול/כלפי) + כינוי נדבק כפי
        // ששרים: تجاهكي תג׳אהכי, تجاههما
        // תג׳אההומא, וتجاهك ותג׳אהך; اتجاه
        // (כיוון)/تجاهل (התעלם) נשמרים.
        String[] tijah = tijahForms(clean);
        if (tijah != null) return tijah[0];
        // نحو (כלפי/לעבר) + כינוי נדבק כפי
        // ששרים, גזע נחו־/נַחְוּ־ כמו حذو:
        // نحوكي נחוכי, نحوهما נחוהומא,
        // ונحوك ונחוך; نحو חשופה/النحو
        // (דקדוק)/نحوي/ينحو נשמרים כמקודם.
        String[] nahw = nahwForms(clean);
        if (nahw != null) return nahw[0];
        // حيال (מול/לעומת) + כינוי נדבק כפי
        // ששרים: حيالكي חיאלכי, حيالهما חיאלהומא,
        // וحيالك וחיאלך; حيال חשופה/الحيل/حيلة
        // נשמרים, אינם המשפחה.
        String[] hiyal = hiyalForms(clean);
        if (hiyal != null) return hiyal[0];
        // 59.5: صوب (לעבר/כלפי) + כינוי נדבק כפי
        // ששרים: صوبكي צובכי, صوبهما צובהומא,
        // וصوبك וצובך; الصوب/صواب/أصاب/يصوب
        // נשמרים, אינם המשפחה.
        String[] sawb = sawbForms(clean);
        if (sawb != null) return sawb[0];
        // 59.6: قبال (מול/נגד) + כינוי נדבק כפי
        // ששרים: قبالكي קבאלכי, قبالهما קבאלהומא,
        // וקבאלך וקבאלך; إقبال/القبال/قابل/مقابل
        // נשמרים, אינם המשפחה.
        String[] qibal = qibalForms(clean);
        if (qibal != null) return qibal[0];
        // 59.7: شطر (לעבר/כלפי) + כינוי נדבק כפי
        // ששרים: شطركي שטרכי, شطرهما שטרהומא,
        // ושטרך ושטרך; الشطر/شاطر/شطرنج
        // נשמרים, אינם המשפחה.
        String[] shatr = shatrForms(clean);
        if (shatr != null) return shatr[0];
        // 59.8: إزاء (מול/לעומת) + כינוי נדבק כפי
        // ששרים: إزاءكي איזאכי, إزاءهما איזאהומא,
        // ואיזאך ואיזאך; أزياء/إزار/إزالة
        // נשמרים, אינם המשפחה.
        String[] iza = izaForms(clean);
        if (iza != null) return iza[0];
        // تلقاء (מול/נגד) + כינוי נדבק כפי
        // ששרים: تلقاءكي תלקאכי, تلقاءهما
        // תלקאהומא, וتلقاءك ותלקאך;
        // التلقاء/تلقائية/لقاء נשמרים,
        // אינם המשפחה.
        String[] tilqa = tilqaForms(clean);
        if (tilqa != null) return tilqa[0];
        // لدن (אצל/ליד) + כינוי נדבק כפי
        // ששרים: لدنكي לדונכי, لدنهما
        // לדונהומא, ولدنك ולדונך; لدن חשופה/
        // لدى/لدينا/الدنيا נשמרים, אינם המשפחה.
        String[] ladun = ladunForms(clean);
        if (ladun != null) return ladun[0];
        // قرب (קרבה/ליד) + כינוי נדבק כפי
        // ששרים: قربكي קרבכי, قربهما קרבהומא,
        // וקורבך וקרבך; قرب חשופה/قريب/القرب/
        // قربني פועל נשמרים, אינם המשפחה.
        String[] qurb = qurbForms(clean);
        if (qurb != null) return qurb[0];
        // حسب (די/מספיק ל־, حسبي الله) + כינוי
        // נדבק כפי ששרים: حسبكي חסבכי,
        // حسبهما חסבהומא, وحسبك וחסבך; حسب
        // חשופה/حساب/يحسب/حسبني פועל נשמרים,
        // אינם המשפחה.
        String[] hasb = hasbForms(clean);
        if (hasb != null) return hasb[0];
        // خلال (במהלך/דרך) + כינוי נדבק כפי
        // ששרים: خلالكي ח׳לאלכי, خلالهما
        // ח׳לאלהומא, وخلالك וח׳לאלך; خلال
        // חשופה/خليل/يتخلل נשמרים, אינם המשפחה.
        String[] khilal = khilalForms(clean);
        if (khilal != null) return khilal[0];
        // عبر (דרך/מעבר) + כינוי נדבק כפי
        // ששרים: عبركي עברכי, عبرهما עברהומא,
        // ועברך ועברך; عبر חשופה/عبرة/عابر/
        // معبر/عبور/العبر וצורות פועל מובהקות
        // عبرني/عبرت/يعبر/اعبر נשמרים, אינם
        // המשפחה.
        String[] abr = abrForms(clean);
        if (abr != null) return abr[0];
        // إثر (בעקבות/אחרי) + כינוי נדבק כפי
        // ששרים: إثركي אית׳רכי, إثرهما
        // אית׳רהומא, ואית׳רך ואית׳רך; إثر
        // חשופה/أثر/آثار/تأثير/مؤثر/الإثر
        // נשמרים, אינם המשפחה.
        String[] ithr = ithrForms(clean);
        if (ithr != null) return ithr[0];
        // حذو (ליד/מול) + כינוי נדבק כפי
        // ששרים: حذوكي חד׳וכי, حذوهما
        // חד׳והומא, וחד׳וך וחד׳וך; حذو
        // חשופה/الحذو/حذوة/يحذو נשמרים,
        // אינם המשפחה.
        String[] hadhw = hadhwForms(clean);
        if (hadhw != null) return hadhw[0];
        // 60.9: رغم (למרות) + כינוי נדבק כפי
        // ששרים: رغمكي רע׳מכי, رغمهما
        // רע׳מהומא, וברע׳מך וברע׳מך; رغم
        // חשופה/الرغم/رغمة/يرغم נשמרים,
        // אינם המשפחה.
        String[] raghm = raghmForms(clean);
        if (raghm != null) return raghm[0];
        // 61.0: بدل (במקום/תמורת) + כינוי נדבק
        // כפי ששרים: بدلكي בדלכי, بدلهما
        // בדלהומא, וبدلها ובדלהא; بدل חשופה/
        // البدل/بدلة חליפה/يبدل נשמרים, אינם
        // המשפחה.
        String[] badal = badalForms(clean);
        if (badal != null) return badal[0];
        // 61.0: عيون (עיניים) + כינוי נדבק כפי
        // ששרים: عيونكي עיונכי, عيونهما
        // עיונהומא, וعيونها ועיונהא; عيون
        // חשופה/العيون/عينيه נשמרים, אינם
        // המשפחה.
        String[] uyun = uyunForms(clean);
        if (uyun != null) return uyun[0];
        // 61.1: قلب (לב) + כינוי נדבק כפי
        // ששרים: قلبكي קלבכי, قلبهו קלבו,
        // וقلبها וקלבהא; قلب חשופה/القلب/
        // قلبة/يقلب נשמרים, אינם המשפחה.
        String[] qalb = qalbForms(clean);
        if (qalb != null) return qalb[0];
        // 61.2: حياة (חיים) + כינוי נדבק כפי
        // ששרים: حياتكي חייאתכי, حياتهو
        // חייאתו, ولحياتك ולחייאתך; حياة
        // חשופה/الحياة/حيات נשמרים, אינם
        // המשפחה.
        String[] hayah = hayahForms(clean);
        if (hayah != null) return hayah[0];
        // 61.3: روح (נפש) + כינוי נדבק כפי
        // ששרים: روحكي רוחכי, روحهو רוחו,
        // وروحها ורוחהא; روح חשופה/الروح/
        // يروح פועל נשמרים, אינם המשפחה.
        String[] ruh = ruhForms(clean);
        if (ruh != null) return ruh[0];
        // כינוי נדבק לגזע בלי לאבד את תנועת הגזע:
        // بال + כינוי הוא שם (bāl = לב/דעת), לא ב+אלי:
        // بالي באלי (לא באילי), بالها באלהא (לא בילהא),
        // بالنا באלנא (לא בילנא), بالهن באלהון, بالكن
        // באלכון, وبالي ובאלי, فبالها פבאלהא. רק כינוי
        // מדויק אחרי بال: باليوم/بالهنا/بالحب נשמרים.
        {
            String preB = "";
            String bodyB = clean;
            if (clean.length() > 4
                    && "وفبلك".indexOf(clean.charAt(0)) >= 0
                    && clean.substring(1).startsWith("بال")) {
                preB = clean.charAt(0) == 'و' ? "ו"
                        : clean.charAt(0) == 'ف' ? "פ"
                        : clean.charAt(0) == 'ب' ? "ב"
                        : clean.charAt(0) == 'ل' ? "ל" : "כ";
                bodyB = clean.substring(1);
            }
            if (bodyB.startsWith("بال")) {
                String restB = bodyB.substring(3);
                String[][] balPron = {{"ي", "באלי"}, {"كي", "באלכי"},
                    {"ها", "באלהא"}, {"نا", "באלנא"},
                    {"هم", "באלהום"}, {"هن", "באלהון"},
                    {"كم", "באלכום"}, {"كن", "באלכון"},
                    {"كو", "באלכו"}, {"ك", "באלך"}, {"ه", "באלו"}};
                for (String[] prB : balPron) {
                    if (restB.equals(prB[0])) return preB + prB[1];
                }
            }
        }
        // כינוי־רבים על גזע עבר ـت מהמילון, תנועת הגזע
        // נשמרת כפי ששרים (כמו كنتوش כונתוש ו־قلتوا
        // קולתו שכבר נכונים): كنتو כונתו (לא כנתו),
        // قلتو קולתו, خفتوا ח׳ופתו, نمتو נימתו, عشتو
        // עישתו, رحتو רוחתו, كنتم כונתום, خفنا ח׳ופנא,
        // نمنا נימנא, صرنا צירנא, وخفنا וח׳ופנא.
        // רק גזע ـت במילון עם אם־קריאה לפני ת (חלול),
        // כדי שפועל/שם רגיל לא ישתנה: كتبتو כתבתו,
        // بيتنا ביתנא, وحشتنا וחשתינא, كلمتنا כלמתינא,
        // حبنا חובנא. سيتم/ماتم אינם כינוי־רבים.
        {
            String preP = "";
            String bodyP = clean;
            if (clean.length() > 4 && (clean.charAt(0) == 'و'
                    || clean.charAt(0) == 'ف')) {
                preP = clean.charAt(0) == 'و' ? "ו" : "פ";
                bodyP = clean.substring(1);
            }
            String stemT = null;
            String sufP = null;
            boolean dropT = false;
            if (bodyP.length() >= 5 && bodyP.endsWith("توا")) {
                stemT = bodyP.substring(0, bodyP.length() - 2);
                sufP = "ו";
            } else if (bodyP.length() >= 4 && bodyP.endsWith("تو")) {
                stemT = bodyP.substring(0, bodyP.length() - 1);
                sufP = "ו";
            } else if (bodyP.length() >= 4 && bodyP.endsWith("تم")
                    && !bodyP.equals("سيتم")
                    && !bodyP.equals("ماتم")) {
                stemT = bodyP.substring(0, bodyP.length() - 1);
                sufP = "ום";
            } else if (bodyP.length() == 4 && bodyP.endsWith("نا")) {
                stemT = bodyP.substring(0, 2) + "ت";
                sufP = "נא";
                dropT = true;
            }
            if (stemT != null) {
                // הגזע עצמו מתועתק בכללים (كنت כונת אינו
                // בהכרח ערך מילון), ורק אם־קריאה בגזע
                // (כונת/ח׳ופת/עריפת/חבית/סית) מוכיחה גזע
                // חלול/־ית. حاتم/قاتم שם/בינוני, לא כינוי:
                // גזע בן 3 ב־את אינו נכנס ב־تم.
                String hitP = translitWord(stemT);
                if (hitP != null && hitP.length() >= 3
                        && hitP.endsWith("ת")
                        && ("ויא".indexOf(hitP.charAt(
                                hitP.length() - 2)) >= 0
                            || (hitP.length() >= 4
                                && "ויא".indexOf(hitP.charAt(
                                    hitP.length() - 3)) >= 0))
                        && !(sufP.equals("ום")
                            && stemT.length() == 3
                            && hitP.endsWith("את"))) {
                    String baseP = dropT
                            ? hitP.substring(0, hitP.length() - 1)
                            : hitP;
                    return applyFinals(preP + unfinal(baseP) + sufP);
                }
            }
        }
        // 55.4: תנוין פתחה לא מנוקד על שם־המזה ـاءا כפי ששרים:
        // سماءا סמאן, لقاءا לקאן, أصدقاءا אצדקאן, أشياءا אשיאן
        // (לא סמא/לקא בלי ן, כמו سماءً/لقاءً מנוקדים).
        // جاءا/شاءا זוגי־פועל קצר אינו נכנס, מاءا במילון,
        // וכינוי ـها/ـنا/ـيا אינו ـاءا (قالها/حبينا נשמרים).
        if (clean.length() >= 5 && clean.endsWith("اءا")) {
            String stemTw = clean.substring(0, clean.length() - 1);
            String baseTw = translitWord(stemTw);
            if (baseTw.endsWith("א")) return baseTw + "ן";
        }
        // 54.5: עתיד ס־ + חב/כלם + כינוי כפי ששרים בטרב:
        // سيحبك סיוחיבך (כמו سأحبك סאוחיבך), ستحبني
        // סתוחיבני, سنحبهم סנוחיבהום, سأكلمك סאכלימך
        // (כמו تكلم תכלים), سيكلمني סיכלימני. שם ב־ס
        // (سلام/سنة/سيارة) אינו נכנס: רק גזע חב/כלם.
        if (clean.length() >= 4 && clean.charAt(0) == 'س'
                && "يتنأا".indexOf(clean.charAt(1)) >= 0) {
            String restS = clean.substring(2);
            String[][] sStems = {{"حب", "וחיב"}, {"كلم", "כלים"}};
            String[][] sPron = {{"ها", "הא"}, {"هم", "הום"},
                {"هن", "הון"}, {"نا", "נא"}, {"ني", "ני"},
                {"كم", "כום"}, {"كن", "כון"}, {"كو", "כו"},
                {"كي", "כי"}, {"ك", "ך"}, {"ه", "ו"}};
            for (String[] st : sStems) {
                if (!restS.startsWith(st[0])) continue;
                String sufS = restS.substring(st[0].length());
                String preS = "ס" + (clean.charAt(1) == 'ي' ? "י"
                        : clean.charAt(1) == 'ت' ? "ת"
                        : clean.charAt(1) == 'ن' ? "נ" : "א");
                if (sufS.isEmpty()) return preS + st[1];
                for (String[] pr : sPron) {
                    if (sufS.equals(pr[0])) {
                        return applyFinals(preS + unfinal(st[1])
                                + pr[1]);
                    }
                }
            }
        }
        // 54.6: עתיד/הווה + כינוי כפי ששרים, בלי קריסת
        // היי־ ל־הי־ ובלי איבוד תנועת הגזע: هيكتبك
        // הייכתיבך (לא היכתבך), هيكلمني הייכלימני,
        // هيسيبك הייסיבך, هيروحلك היירוחלך, هيجيلك
        // הייג׳ילך, هينساك היינסאך, هيستناك הייסתנאך,
        // هيقابلك הייאבלך (ق->א כמו بيقابلك ביאבלך),
        // هيزورك הייזורך, هيعرفك הייערפך, هيفهمك
        // הייפיהםך, هيصدقك הייצדקך, هيقرالك הייקראלך;
        // هكتبك האכתיבך, هزورك האזורך, هصدقك האצדקך;
        // هنكتبك הנכתיבך; بيفهمك ביפיהםך (לא ביפהומך).
        // רק גזע־פועל מוכר + כינוי/דטיב או בלי סיומת;
        // שם ב־ה/ב אינו נכנס. צורות שכבר נכונות נשמרות:
        // هيحبك הייחיבך, هيشوفك היישופך, هيقولك הייאולך,
        // هيكتبها הייכתיבהא, هيسمعها הייסמעהא.
        {
            String[][] futPre = {{"هي", "היי"}, {"هت", "הת"},
                {"هن", "הנ"}, {"بي", "בי"}, {"بت", "בת"},
                {"بن", "בנ"}, {"ه", "הא"}, {"ب", "ב"}};
            String[][] futStems = {{"استنا", "סתנא"},
                {"ستنا", "סתנא"}, {"افتكر", "פתיכר"},
                {"فتكر", "פתיכר"}, {"قابل", "אבל"},
                {"كتب", "כתיב"}, {"سيب", "סיב"},
                {"كلم", "כלים"}, {"نسا", "נסא"},
                {"زور", "זור"}, {"عرف", "ערף"},
                {"فهم", "פהם"}, {"صدق", "צדק"},
                {"قرا", "קרא"}, {"روح", "רוח"},
                {"سمع", "סמע"}, {"شوف", "שוף"},
                {"حب", "חיב"}, {"قول", "אול"},
                // 54.9: עתיד בניין II+כינוי כפי ששרים:
                // هيوديني הייואדיני (לא היודיני), هيطمني
                // הייטמני, هيخوفني הייח׳ופני, هيفرحني
                // הייפרחני, هيزعلني הייזעלני, هيبعدني
                // הייבעדני, هيجرحني הייג׳רחני.
                {"ودي", "ואדי"}, {"طمن", "טמן"},
                {"خوف", "ח׳וף"}, {"ريح", "ריח"},
                {"عذب", "עד׳ב"}, {"بعد", "בעד"},
                {"شغل", "שע׳ל"}, {"كره", "כרה"},
                {"فرح", "פרח"}, {"زعل", "זעל"},
                {"تعب", "תעב"}, {"وجع", "וג׳ע"},
                {"بكي", "בכי"}, {"ضحك", "דחק"},
                {"سهر", "סהר"}, {"جرح", "ג׳רח"},
                {"ظلم", "זלם"}, {"سامح", "סאמח"},
                {"عذر", "עד׳ר"}, {"غفر", "ע׳פר"},
                {"رحم", "רחם"}, {"عشق", "עשק"},
                {"هوى", "הוא"},
                // 55.2: اخد/اكل בעתיד־הווה+כינוי כפי ששרים:
                // هياخدني הייאח׳ודני (לא היאח׳דני), هاخدك
                // האח׳ודך, هياكلني הייאכולני, بياكل ביאכול
                // (לא ביאכל), כמו ياخد יאח׳וד.
                {"اخد", "אח׳וד"}, {"اكل", "אכול"},
                {"جي", "ג׳י"}};
            String[][] futPron = {{"لها", "להא"}, {"لهم", "להום"},
                {"لنا", "לנא"}, {"لكم", "לכום"}, {"لكي", "לכי"},
                {"لكو", "לכו"}, {"لك", "לך"}, {"لي", "לי"},
                {"له", "לו"}, {"ها", "הא"}, {"هم", "הום"},
                {"هن", "הון"}, {"نا", "נא"}, {"ني", "ני"},
                {"كم", "כום"}, {"كن", "כון"}, {"كو", "כו"},
                {"كي", "כי"}, {"ك", "ך"}, {"ه", "ו"}};
            for (String[] pre : futPre) {
                if (!clean.startsWith(pre[0])) continue;
                String restF = clean.substring(pre[0].length());
                for (String[] st : futStems) {
                    if (!restF.startsWith(st[0])) continue;
                    String sufF = restF.substring(st[0].length());
                    // كتب בלי כינוי נשאר כתב כפי ששרים
                    // (بكتب בכתב, بكتبج בכתבצ׳), עם כינוי כתיבך.
                    if (sufF.isEmpty() && !st[0].equals("كتب")) {
                        // هاخد האח׳וד/هاكل האכול, לא האאח׳וד
                        String stemHe0 = pre[1].equals("הא")
                                && (" قول اخد اكل ").contains(
                                    " " + st[0] + " ")
                                ? st[1].substring(1) : st[1];
                        return applyFinals(pre[1] + stemHe0);
                    }
                    for (String[] pr : futPron) {
                        if (sufF.equals(pr[0])) {
                            // هقولكو האולכו, לא האאולכו:
                            // הא+אול מתכווצות לאליף אחת, וגם
                            // هاخدك האח׳ודך/هاكل האכול.
                            String stemHe = pre[1].equals("הא")
                                    && (" قول اخد اكل ").contains(
                                        " " + st[0] + " ")
                                    ? st[1].substring(1) : st[1];
                            return applyFinals(pre[1]
                                    + unfinal(stemHe) + pr[1]);
                        }
                    }
                }
            }
        }
        // 54.5: שלילת בינוני ـانش/ـينش מגזע מוכר, בלי ן
        // סופית באמצע מילה: زعلانش זעלאנש (לא זעלאןש),
        // فرحانش פרחאנש, سهرانش סהראנש, فاكرينش
        // פאכרינש, عايزينش עאיזינש. שם ב־ש (وحش/جيوش)
        // אינו נכנס: הגזע חייב ـان/ـين מוכר.
        if (clean.length() >= 5 && clean.endsWith("ش")) {
            String stemSh = clean.substring(0, clean.length() - 1);
            if (stemSh.endsWith("ان") || stemSh.endsWith("ين")) {
                String hitSh = dictLookup(stemSh);
                if (hitSh != null) {
                    return applyFinals(unfinal(hitSh) + "ש");
                }
            }
        }
        // 53.4: תחילית על צורה שלמה מוכרת אינה מפרקת אותה מחדש:
        // ومعاها ומעאהא (לא ומענהא מ־معاً), ومعاك ומעאך,
        // وهوا והווא (לא והו), وچنتي וצ׳ינתי (לא וצ׳יניתי),
        // وهشوفه והאשופו/وهعرفه והאערפו (עתיד הַ־+ה, לא והשופו).
        if (clean.length() >= 4
                && "وفبكل".indexOf(clean.charAt(0)) >= 0) {
            String restP = clean.substring(1);
            boolean whole = (" معاك معاكي معاكم معاكن معاه معاها "
                    + "معاهم معاهن معانا معايا هوا چنت چنتي چنا چنتوا إنته انته "
                    // אחרי 53.4: תחילית ו/פ על צורה שלמה נוספת
                    // אינה מפרקת אותה: فليه פליה (לא פוליה),
                    // ومستنيك ומסתניך (לא ומסתיניך), وهناك
                    // והינאך (לא והינהך), ولسه/ودلوقتي/وامبارح/
                    // وبكرة/وكده/وعشان/وازاي/وامتى/وفين/وايه/
                    // ومين/ودايما/ولازم/وممكن/وعايز/وعارف/وناسي/
                    // وفاكر/وهو/وهي/وهنا כפי ששרים.
                    + "ليه ليها ليك لينا ليهم ليا مستني مستنيك مستنيها "
                    + "مستنيين مستنية هناك هنا لسه لسا دلوقتي امبارح "
                    + "بكرة بكره كده عشان علشان ازاي امتى فين ايه مين "
                    + "دايما ابدا لازم ممكن عايز عاوز عارف ناسي فاكر "
                    + "هو هي ")
                    .contains(" " + restP + " ");
            // هنساه/هتقوله אינם הַ־+מדבר־א: והנסאה נשמר
            if (!whole && restP.length() >= 4
                    && restP.charAt(0) == 'ه'
                    && "نت".indexOf(restP.charAt(1)) < 0
                    && restP.endsWith("ه")) {
                String fut = decompose(restP);
                whole = fut != null && fut.startsWith("הא");
            }
            // תחילית ו/פ על استنى+כינוי שלמה אינה מפרקת אותה:
            // وهستناك והאסתנאך (לא והסתינאך), وبستناها
            // ובסתנאהא, فهستناكו פהאסתנאכו, وحستناك וחסתנאך,
            // וגם وبنستناك/והنستناك כמו بنستناك/هنستناك לבדן.
            if (!whole && restP.matches(
                    "[هحب][نتي]?ستنا(كي|كو|ها|هم|هن|نا|كم|كن|ني|ك|ه)")) {
                whole = true;
            }
            if (whole) {
                return applyFinals(AR2HE.get(clean.charAt(0))
                        + unfinal(translitWord(restP)));
            }
        }
        // הווה استنى ברבים/נקבה + כינוי כפי ששרים:
        // بنستناك בנסתנאך (לא בנסתינאך), بتستناها בתסתנאהא.
        // بستناك/هستناك/هنستناك/بيستناك נשמרים כמו שהיו.
        if (clean.matches("ب[تن]ستنا(كي|كو|ها|هم|هن|نا|كم|كن|ني|ك|ه)")) {
            String[][] stnaPron = {{"كي", "כי"}, {"كو", "כו"},
                {"ها", "הא"}, {"هم", "הום"}, {"هن", "הון"},
                {"نا", "נא"}, {"كم", "כום"}, {"كن", "כון"},
                {"ني", "ני"}, {"ك", "ך"}, {"ه", "ו"}};
            for (String[] pr : stnaPron) {
                if (clean.endsWith(pr[0])) {
                    return applyFinals("ב"
                            + (clean.charAt(1) == 'ن' ? "נ" : "ת")
                            + "סתנא" + pr[1]);
                }
            }
        }
        // ى מצרית בסוף כינוי: حكايتى -> חכאיתי
        if (clean.endsWith("ى") && clean.length() > 3
                && clean.charAt(clean.length() - 2) == 'ت') {
            String hit = decompose(clean.substring(0,
                    clean.length() - 1) + "ي");
            if (hit != null) return hit;
        }
        // 49.2: הַאל־ הפגנתי: هالشمس האשמס, هالحب האלחוב
        if (clean.startsWith("هال") && clean.length() > 4) {
            String rest = clean.substring(3);
            String hit = dictLookup(rest);
            if (hit == null) hit = decompose(rest);
            if (hit != null && rest.length() >= 2) {
                return SUN.indexOf(rest.charAt(0)) >= 0 && rest.charAt(0) != 'ل'
                        ? "הא" + hit : "האל" + hit;
            }
        }
        // 49.2: כַּאל־ כללי: كالشمس כאשמס, كالقمر כאלקמר, كالليل כאלליל
        if (clean.length() > 5
                && (clean.charAt(0) == 'و' || clean.charAt(0) == 'ف')
                && clean.substring(1).startsWith("كال")) {
            String inner = decompose(clean.substring(1));
            if (inner != null) {
                return (clean.charAt(0) == 'و' ? "ו" : "פ") + inner;
            }
        }
        if (clean.startsWith("كال") && clean.length() > 4) {
            String rest = clean.substring(3);
            String hit = dictLookup(rest);
            if (hit == null) hit = decompose(rest);
            if (hit != null && rest.length() >= 2) {
                return SUN.indexOf(rest.charAt(0)) >= 0 && rest.charAt(0) != 'ل'
                        ? "כ" + hit : "כל" + hit;
            }
        }
        // עַאל־ (على+ال) כפי ששרים: שמש נטמעת, ירח נשמר,
        // תנועת הגזע נשמרת: عالضيعة עאדייעה, عالشمس עאשמס,
        // عالقمر עאלקמר, عالحب עאלחוב, عالدنيا עאדוניא.
        if (clean.startsWith("عال") && clean.length() > 4) {
            String rest = clean.substring(3);
            String hit = dictLookup(rest);
            if (hit == null) hit = decompose(rest);
            if (hit != null && rest.length() >= 2) {
                boolean sun = SUN.indexOf(rest.charAt(0)) >= 0;
                return applyFinals((sun ? "עא" : "עאל") + unfinal(hit));
            }
        }
        if (clean.length() > 5 && "وف".indexOf(clean.charAt(0)) >= 0
                && clean.substring(1).startsWith("عال")) {
            String rest = clean.substring(4);
            String hit = dictLookup(rest);
            if (hit == null) hit = decompose(rest);
            if (hit != null && rest.length() >= 2) {
                boolean sun = SUN.indexOf(rest.charAt(0)) >= 0;
                return applyFinals(AR2HE.get(clean.charAt(0))
                        + (sun ? "עא" : "עאל") + unfinal(hit));
            }
        }
        // 51.1: לבנטיני عم מחוברת בכתוביות: عمبحبك עמבחיבך,
        // عمبفكر עמבפכר, عمبتغني עמבתע׳ני, عمتغني עמתע׳ני.
        // רק גזע פועל מוכר; عمري/عملت/عمبكر אינם נכנסים.
        if (clean.startsWith("عم") && clean.length() > 5) {
            String rest = clean.substring(2);
            if (rest.equals("بغني")) return "עמבע׳ני";
            if (rest.equals("ببكي")) return "עמבבכי";
            if (rest.length() >= 4
                    && "بيتن".indexOf(rest.charAt(0)) >= 0
                    && !(" بيت بنت باب بحر بلد بدر برج بستان "
                            .contains(" " + rest + " "))) {
                String hit = dictLookup(rest);
                if (hit == null) hit = decompose(rest);
                if (hit != null) {
                    return applyFinals("עמ" + unfinal(hit));
                }
            }
        }
        // 49.2: עתיד מצרי הַ־/חַ־ על פעלים מוכרים בלבד
        if (clean.length() > 2
                && (clean.charAt(0) == 'ه' || clean.charAt(0) == 'ح')) {
            String rest = clean.substring(1);
            // עתיד לבנטיני חַ־ + פועל י־ כמראה צורת הַ־ המצרית:
            // حيحبك חייחיבך כמו هيحبك הייחיבך, حيكلمك חייכלימך,
            // حيشوفك חיישופך, حيسمعك חייסמעך (לא חיחבך/חיכלמך).
            // حيا־ בחוץ: حياتي/حياة אינם עתיד.
            if (clean.charAt(0) == 'ح' && rest.length() >= 4
                    && rest.charAt(0) == 'ي'
                    && !clean.startsWith("حيا")) {
                String ha = translitWord("ه" + rest);
                if (ha != null && ha.startsWith("היי")) {
                    return "ח" + ha.substring(1);
                }
            }
            // 50.8: עתיד נקבה/רבים הַתְ־/הַנְ־ (וחַתְ־/חַנְ־) על
            // גזע ת/נ מוכר, גם עם כינוי: هتقول התאול (לא התכול),
            // هتقابلها התאבלהא, هنقول הנאול, حتحب חתחיב.
            // هندسة/هناء/هتاف אינם נכנסים: אין גזע ת/נ במילון.
            // גזע בן 3 רק تحب/نحب/تجي/نجي: هنام נשאר האנאם
            // هنساهم האנסאהום הוא ه+نسا+هم, לא هن+ساهم:
            // כמו هنساك האנסאך/هنساها האנסאהא. هنقول הנאול
            // (אנחנו) נשמר: אין גזע نسا+כינוי־רבים.
            boolean hansaPron = (rest.startsWith("نسا")
                    || rest.startsWith("نسي"))
                    && (" هم هن كم كن كو ها ك ه "
                        .contains(" " + rest.substring(3) + " "));
            if (!hansaPron && (rest.length() >= 4
                    || rest.equals("تحب") || rest.equals("نحب")
                    || rest.equals("تجي") || rest.equals("نجي"))
                    && (rest.charAt(0) == 'ت' || rest.charAt(0) == 'ن')) {
                String hit = dictLookup(rest);
                if (hit == null) hit = decompose(rest);
                if (hit != null) {
                    return (clean.charAt(0) == 'ه' ? "ה" : "ח")
                            + applyFinals(hit);
                }
            }
            // 51.1: גזעי עתיד כפי ששרים גם בלי כינוי:
            // هكلم האכלים (לא האכלם), هقدر האדר, هقابل האאבל.
            String[][] future = {
                {"روح", "רוח"}, {"شوف", "שוף"}, {"سمع", "סמע"},
                {"عرف", "ערף"}, {"كلم", "כלים"}, {"ضحك", "דחק"},
                {"لعب", "לעב"}, {"نام", "נאם"}, {"صحى", "צחא"},
                {"كتب", "כתב"}, {"غني", "ע׳ני"}, {"بكى", "בכא"},
                {"مشي", "משי"}, {"رجع", "רג׳ע"}, {"قابل", "אאבל"},
                {"سيب", "סיב"}, {"نسا", "נסא"}, {"نسى", "נסא"},
                {"جي", "ג׳י"}, {"احب", "אחיב"}, {"احبك", "אחיבך"},
                {"احبها", "אחיבהא"}, {"اشوف", "אשוף"},
                {"اشوفك", "אשופך"}, {"اقول", "אול"},
                {"اكتب", "אכתב"}, {"اسمع", "אסמע"},
                {"اعرف", "אערף"}, {"انسى", "אנסא"},
                {"انساك", "אנסאך"}, {"اسيب", "אסיב"},
                {"اسيبك", "אסיבך"}, {"اجي", "אג׳י"},
                {"اجيلك", "אג׳ילך"}, {"امشي", "אמשי"},
                {"ابكي", "אבכי"}, {"اغني", "אע׳ני"},
                {"اسافر", "אסאפר"}, {"افضل", "אפדל"},
                {"اسهر", "אסהר"}, {"اروح", "ארוח"},
                {"حب", "חיב"}, {"قول", "אול"}, {"افتكر", "פתיקר"},
                {"عيش", "עיש"}, {"موت", "מות"}, {"بكي", "בכי"},
                {"كتبلك", "כתבלך"}, {"رجعلك", "רג׳עלך"},
                {"سافر", "סאפר"}, {"استنى", "אסתנא"},
                {"ستنى", "סתנא"}, {"ستناك", "סתנאך"},
                // هستناه האסתנאו, هستناهم האסתנאהום:
                // גזע ستنا + כינוי, לא הסתנאה/הסתנאהום.
                {"ستنا", "סתנא"},
                {"فضل", "פדל"}, {"سهر", "סהר"}, {"فكر", "פכר"},
                {"حلم", "חלם"}, {"قدر", "אדר"}, {"استناك", "אסתנאך"},
                // 52.8: גזעי עתיד חסרים כפי ששרים: هكون האכון
                // (לא הכון), هبقى האבקא, هعدي האעדי, هطير האטיר,
                // هجيب האג׳יב, هبعت האבעת — כמו هروح הארוח.
                {"كون", "כון"}, {"بقى", "בקא"}, {"عدي", "עדי"},
                {"طير", "טיר"}, {"جيب", "ג׳יב"}, {"بعت", "בעת"},
                // אחרי 53.4: גזעי עתיד נוספים כפי ששרים:
                // هوصلك האוצלך (לא הוצלך), هاخدك האח׳ודך,
                // هاديك האדיך, هوريك האוריך, هيحصل/هفرح/
                // هحزن/هتعب/هكبر/هخاف/هزعل/هوجع.
                {"وصل", "וצל"}, {"اخد", "אח׳וד"},
                {"آخد", "אח׳וד"}, {"اكل", "אכול"},
                {"ادي", "אדי"}, {"وري", "אורי"}, {"حصل", "חצל"},
                {"فرح", "פרח"}, {"حزن", "חזן"}, {"تعب", "תעב"},
                {"كبر", "כבר"}, {"خاف", "ח׳אף"}, {"زعل", "זעל"},
                {"وجع", "וג׳ע"},
                // עתיד מצרי הַ־ על גזעי פועל יומיומיים שטרם
                // היו בטבלה איבד את האליף כפי ששרים: هقوم
                // האקום (לא הקום), هقعد האקעד, هوقف האוקף,
                // هطلع האטלע, هنزل האנזל, هدخل האדח׳ל,
                // هخرج האח׳רג׳, هفتح האפתח, هسكر האסכר,
                // هشرب האשרב, هطبخ האטבח׳, هغسل האע׳סל,
                // هلبس האלבס, هركب הארכב, هسوق האסוק,
                // هشتغل האשתע׳ל, هعيد האעיד, هجري האג׳רי,
                // هرمي הארמי, هقضي האקדי, همضي האמדי,
                // هرضى הארדא, هلقى האלקא, هشقى האשקא,
                // هحيا האחיא, هسكن האסכן, هغيب האע׳יב,
                // هحضر האחדר, هسأل האסאל, هجاوب האג׳אוב,
                // هرد הארד, هسكت האסכת, هصرخ האצרח׳,
                // ههمس האהמס, هرقص הארקץ, هعزف האעזף,
                // هلحن האלחן, هرسم הארסם, هصور האצור,
                // ههدم האהדם, هصلح האצלח, هخرب האח׳רב,
                // هنضف האנדף, هقلع האקלע, هقفل האקפל,
                // هجوع האג׳וע, هعطش האעטש, هشبع האשבע,
                // هقع האקע, هسقط האסקט, هنهض האנהד,
                // هجلس האג׳לס, هثبت האת׳בת, והדטיב המקוצר
                // هقلك האולך (כמו هقولك, לא הקלך). חַ־
                // לבנטינית נשארת קצרה בלי אליף: حقوم חקום,
                // حقعد חקעד, حسوق חסוק. שם עם הַאל־ אינו
                // נכנס: هالقوم האלקום, هالعيد האלעיד,
                // هالسوق האלסוק, וגם هو/هي/هنا/هناك/هذا/
                // هندسة/هناء/هتاف/هاجر/هدى/هشام/هلال נשמרים.
                // ארוך לפני קצר: قعد לפני قع.
                {"شتغل", "שתע׳ל"}, {"قعد", "קעד"},
                {"قوم", "קום"}, {"وقف", "וקף"},
                {"طلع", "טלע"}, {"نزل", "נזל"},
                {"دخل", "דח׳ל"}, {"خرج", "ח׳רג׳"},
                {"فتح", "פתח"}, {"سكر", "סכר"},
                {"شرب", "שרב"}, {"طبخ", "טבח׳"},
                {"غسل", "ע׳סל"}, {"لبس", "לבס"},
                {"ركب", "רכב"}, {"سوق", "סוק"},
                {"عيد", "עיד"}, {"جري", "ג׳רי"},
                {"رمي", "רמי"}, {"قضي", "קדי"},
                {"مضي", "מדי"}, {"رضى", "רדא"},
                {"رضا", "רדא"}, {"لقى", "לקא"},
                {"لقا", "לקא"}, {"شقى", "שקא"},
                {"شقا", "שקא"}, {"حيا", "חיא"},
                {"سكن", "סכן"}, {"غيب", "ע׳יב"},
                {"حضر", "חדר"}, {"سأل", "סאל"},
                {"سال", "סאל"}, {"جاوب", "ג׳אוב"},
                {"سكت", "סכת"}, {"صرخ", "צרח׳"},
                {"همس", "המס"}, {"رقص", "רקץ"},
                {"عزف", "עזף"}, {"لحن", "לחן"},
                {"رسم", "רסם"}, {"صور", "צור"},
                {"هدم", "הדם"}, {"صلح", "צלח"},
                {"خرب", "ח׳רב"}, {"نضف", "נדף"},
                {"قلع", "קלע"}, {"قفل", "קפל"},
                {"جوع", "ג׳וע"}, {"عطش", "עטש"},
                {"شبع", "שבע"}, {"سقط", "סקט"},
                {"نهض", "נהד"}, {"جلس", "ג׳לס"},
                {"ثبت", "ת׳בת"}, {"رد", "רד"},
                {"قع", "קע"},
                {"قلك", "אולך"}, {"قلها", "אולהא"},
                {"قلهم", "אולהום"}, {"قلنا", "אולנא"},
                {"قلكم", "אולכום"}, {"قله", "אולו"},
                {"قلي", "אולי"}
            };
            for (String[] f : future) {
                // הַא־ לפני אליף גזע: האסתנאך/האחיבך, לא האא־
                // עתיד חַ־ לבנטיני קצר: حروح חרוח, حشوفك חשופך
                String pre = f[1].startsWith("א")
                        ? (clean.charAt(0) == 'ه' ? "ה" : "ח")
                        : (clean.charAt(0) == 'ه' ? "הא" : "ח");
                if (rest.equals(f[0])) {
                    return pre + f[1];
                }
                if (rest.startsWith(f[0]) && rest.length() > f[0].length()) {
                    // 50.7: עתיד+כינוי מגזע העתיד, לא מפירוק שם:
                    // هحبهم האחיבהום (לא האחובהום), حقولك חאאולך
                    // (לא חקולך), هكلمكو האכלימכו (לא הכלמכו).
                    String rem = rest.substring(f[0].length());
                    // 52.8: עתיד+כינוי+דטיב כפי ששרים:
                    // هقولهالك האולהאלך (לא הקולהאלך),
                    // هحبهالك האחיבהאלך, هجيبهالك האג׳יבהאלך,
                    // هسمعهالك האסמעהאלך, هكتبهالك האכתבהאלך,
                    // هقولهولك האולהולך, هكتبلك האכתבלך.
                    String[][] pron = {{"هالك","האלך"},
                        {"هالها","האלהא"},{"هاله","האלו"},
                        {"هالي","האלי"},{"هالنا","האלנא"},
                        {"هالهم","האלהום"},{"هالكم","האלכום"},
                        {"هالكو","האלכו"},{"هولك","הולך"},
                        {"هولها","הולהא"},{"هوله","הולו"},
                        {"هولي","הולי"},{"هولنا","הולנא"},
                        {"هولهم","הולהום"},
                        {"لك","לך"},{"لي","לי"},{"لها","להא"},
                        {"له","לו"},{"لنا","לנא"},{"لهم","להום"},
                        {"لكم","לכום"},{"لكو","לכו"},
                        {"ها","הא"},{"هم","הום"},
                        {"كم","כום"},{"كو","כו"},{"كن","כון"},
                        {"هن","הון"},
                        // עתיד+כינוי נקבה/מדבר כפי ששרים:
                        // هحبكي האחיבכי (לא האחבכי), هعرفكي
                        // האערפכי, هحبني האחיבני (לא האחובני),
                        // هكلمني האכלימני, هسيبني האסיבני.
                        {"كي","כי"},{"ني","ני"},
                        {"ك","ך"},{"ه","ו"}};
                    for (String[] pr : pron) {
                        if (rem.equals(pr[0])) {
                            String stemHe = f[0].equals("كلم")
                                    ? "כלים" : f[1];
                            return pre + applyFinals(
                                    unfinal(stemHe) + pr[1]);
                        }
                    }
                    String tail = decompose(rest);
                    if (tail != null) {
                        String tp = tail.startsWith("א")
                                ? (clean.charAt(0) == 'ه' ? "ה" : "ח")
                                : (clean.charAt(0) == 'ه' ? "הא" : "ח");
                        return tp + tail;
                    }
                }
            }
        }
        // 54.8: ו/פ + שלילה מחוברת כפי ששרים:
        // وماتعلمش ומתעלמש (לא ומאתעלמש), فماستعملش
        // פמסתעמלש, ومانكسرش ומנכסרש, وماتكلمش ומתכלימש
        // — כמו הצורה המופרדת وما اتعلمش. وماستناش
        // ומאסתנאש נשמרת כמקודם.
        if (clean.length() >= 7
                && (clean.charAt(0) == 'و' || clean.charAt(0) == 'ف')
                && clean.substring(1).startsWith("ما")
                && clean.endsWith("ش")
                && !clean.substring(1).startsWith("ماستنا")
                && !clean.substring(1).startsWith("ماستني")) {
            return (clean.charAt(0) == 'و' ? "ו" : "פ")
                    + translitWord(clean.substring(1));
        }
        // שלילה מצרית ما...ش: مابحبش מבחיבש, ماكتبش מכתבש.
        // צורות עם מא־ נשארות במילון (מאולתש/מאדרש/מאשופתוש).
        if (clean.startsWith("ما") && clean.endsWith("ش")
                && clean.length() >= 5) {
            // 55.3: צורה מחוברת עם אליף = אותה צורה
            // מופרדת: ماقالوش מאלוש כמו ما قالوش,
            // מاحبوش מחבוש, مابيقولوش מביאולוש.
            // רק רבים/דטיב ـوش: ماكلمش אינו ما كلمش
            // (מה اكلمش מכלמש נשמר), مالوش מאלוש נשמר
            String phrase55 = clean.substring(2).matches(
                    ".*و(ش|هاش|همش|هنش|ناش|كمش|كنش|كش|هش|"
                    + "ليش|لهاش|لهمش|لناش|لكش)$")
                    ? Dicts.PHRASES.get(
                            "ما " + clean.substring(2)) : null;
            if (phrase55 != null) return phrase55;
            String stem = clean.substring(2, clean.length() - 1);
            if (stem.length() >= 3
                    && !stem.equals("لهو")
                    && stem.matches(".*و(ها|هم|هن|نا|كم|كن|كو|كي|ك|ه|"
                    + "لي|لها|لهم|لنا|لك|ليكي)?$")
                    && !(" وح جي عر نق رم ").contains(
                            " " + stem.substring(0,
                                    stem.length() - 1) + " ")) {
                String merged55 = translitWord(
                        "م" + clean.substring(2));
                if (merged55 != null && !merged55.isEmpty()
                        && !merged55.startsWith("מא")) {
                    return merged55;
                }
            }
            String hit = dictLookup(stem);
            if (hit == null) hit = decompose(stem);
            // 54.8: גזע اتـ/استـ/انـ בלי ערך מילון מתועתק
            // כפי שהוא: تعلم תעלם, ستعمل סתעמל, نكسر נכסר.
            if (hit == null && (stem.startsWith("ت")
                    || (stem.startsWith("ن")
                        && !stem.startsWith("نسا")
                        && !stem.startsWith("نسي"))
                    || stem.startsWith("ست"))) {
                hit = translitWord(stem);
            }
            // 54.8: שלילת اتـ/استـ/انـ כפי ששרים בלי אליף
            // מדומה: ماتعلمش מתעלמש (לא מאתעלמש), ماستعملش
            // מסתעמלש, مانكسرش מנכסרש, ماتغيرش מתע׳ירש,
            // مانبسطش מנבסטש, ماننساش מננסאש — כמו ما اتكلمش
            // מתכלימש. ما استناش מאסתנאש נשמרת, וגם
            // ما اقولش מאקולש/ما أقدرش מאקדרש (גזע לא ת/נ/סט).
            if (hit != null && hit.startsWith("א")
                    && (stem.startsWith("ت")
                        || (stem.startsWith("ن")
                            && !stem.startsWith("نسا")
                            && !stem.startsWith("نسي"))
                        || stem.startsWith("ست"))
                    && !stem.startsWith("ستنا")
                    && !stem.startsWith("ستني")) {
                hit = hit.substring(1);
            }
            // 54.8: ما انساش מאנסאש נשמרת (מדבר־א أنسى,
            // לא انفعل): הגזע نسا/نسي אינו מקבל מ־ בלי אליף.
            if (hit != null && !stem.startsWith("نسا")
                    && !stem.startsWith("نسي")) {
                return applyFinals("מ" + unfinal(hit) + "ש");
            }
        }
        // 51.9: שלילת הווה מחוברת מ־+בـ[יתנ]...ش כפי ששרים:
        // مبيحبش מביחיבש (לא מביחבש), مبينساش מבינסאש,
        // مبيقدرش מביקדרש, مبيعرفش מביערפש, مبيشوفش מבישופש,
        // مبنحبش מבנחיבש, مبتحبش מבתחיבש, مبيحبنيش מביחיבניש.
        // רק גזע הווה מוכר; مبسوطش/مبين אינם נכנסים.
        if (clean.length() >= 6 && clean.startsWith("مب")
                && clean.endsWith("ش")
                && "يتن".indexOf(clean.charAt(2)) >= 0) {
            String rest = clean.substring(1);
            String hit = dictLookup(rest);
            if (hit == null) hit = decompose(rest);
            if (hit != null) {
                return applyFinals("מ" + unfinal(hit));
            }
        }
        // שלילת הווה מדבר־א מ־+בـ...ش כפי ששרים, גם עם כינוי:
        // مبحبش מבחיבש (לא מבחבש), مبحبكش מבחיבכש כמו
        // ما بحبكش, مبكلمكش מבכלימכש, مبحبهمش מבחיבהומש,
        // مبحبنيش מבחיבניש. רק גזע הווה מוכר מהמילון/פירוק;
        // مبسوطش מבסוטש ו־مبينش מבינש נשמרים כמו שהיו.
        if (clean.length() >= 5 && clean.startsWith("مب")
                && clean.endsWith("ش")) {
            String rest = clean.substring(1, clean.length() - 1);
            String hit = dictLookup(rest);
            if (hit == null) hit = decompose(rest);
            if (hit != null) {
                return applyFinals("מ" + unfinal(hit) + "ש");
            }
        }
        // 50.8: שלילת עבר ـتش/ـتيش/ـتوش מגזע ـت במילון, גם
        // מחוברת ב־م וגם חשופה: فهمتش פהימתש, مفهمتش מפהימתש,
        // ما عرفتيش מעריפתיש, قلتوش קולתוש, منسيتوش מנסיתוש.
        // ביטויי ما קבועים במילון גוברים (ما سمعتش מסמעתש).
        if (clean.length() >= 4 && clean.endsWith("ش")) {
            String[][] negs = {{"تيش", "יש"}, {"توش", "וש"},
                {"تش", "ש"}};
            for (String[] neg : negs) {
                if (!clean.endsWith(neg[0])) continue;
                String stem = clean.substring(0,
                        clean.length() - neg[0].length() + 1);
                String pre = "";
                if (stem.startsWith("ما") && stem.length() > 4
                        && dictLookup(stem.substring(2)) != null) {
                    pre = "מא";
                    stem = stem.substring(2);
                } else if (stem.startsWith("م") && stem.length() > 3
                        && dictLookup(stem) == null
                        && dictLookup(stem.substring(1)) != null) {
                    pre = "מ";
                    stem = stem.substring(1);
                }
                String hit = stem.endsWith("ت") && stem.length() >= 3
                        ? dictLookup(stem) : null;
                if (hit != null) {
                    return applyFinals(pre + unfinal(hit) + neg[1]);
                }
                break;
            }
        }
        // 51.1: שלילת עבר+כינוי+ش מגזע ـت במילון, מחוברת
        // ב־م וגם חשופה אחרי ما מופרדת: محبيتهمش מחביתהומש,
        // مشفتهمش משופתהומש, ما عرفتهمش מערפתהומש,
        // محبيتكش מחביתכש, محبيتهش מחביתוש.
        if (clean.length() >= 6 && clean.endsWith("ش")) {
            boolean maPre = clean.startsWith("م")
                    && !clean.startsWith("ما");
            String body = clean.substring(maPre ? 1 : 0,
                    clean.length() - 1);
            // 54.9: שלילת־דטיב ـتليش/ـتلوش כפי ששרים:
            // مقلتليش מקולתליש, معملتليش מעמלתליש,
            // مكتبتليش מכתבתליש, مغنيتليش מע׳ניתליש.
            String[][] pronNeg = {{"ليها", "ליהא"},
                {"ليهم", "ליהום"}, {"لينا", "לינא"},
                {"ليكم", "ליכום"}, {"ليكو", "ליכו"},
                {"ليكي", "ליכי"}, {"ليك", "ליך"},
                {"لها", "להא"}, {"لهم", "להום"},
                {"لنا", "לנא"}, {"لكم", "לכום"},
                {"لكو", "לכו"}, {"لكي", "לכי"},
                {"لك", "לך"}, {"لي", "לי"}, {"لو", "לו"},
                {"هم", "הומ"}, {"هن", "הונ"},
                {"كم", "כומ"}, {"كن", "כונ"}, {"كو", "כו"},
                {"كي", "כי"}, {"ها", "הא"}, {"نا", "נא"},
                {"ني", "ני"}, {"ك", "כ"}, {"ه", "ו"}};
            for (String[] pr : pronNeg) {
                if (!body.endsWith(pr[0])) continue;
                String stem = body.substring(0,
                        body.length() - pr[0].length());
                if (stem.length() < 3 || !stem.endsWith("ت")) {
                    continue;
                }
                String hit = dictLookup(stem);
                if (hit != null) {
                    // גזע+כינוי במילון גובר על גזע לבדו:
                    // عرفتك ערפתך (לא עריפת+ך), حبيتهم חביתהום.
                    String full = dictLookup(body);
                    return applyFinals((maPre ? "מ" : "")
                            + (full != null ? unfinal(full)
                                    : unfinal(hit) + pr[1]) + "ש");
                }
            }
        }
        // 50.7: צ׳ עיראקית נקבה (روحج/عمرج/ايدج/وجهج/كلبج) רק
        // בגזעי־שייכות חסומים; برج/درج/علاج/زواج/منهج נשארים ג׳.
        // 50.8: גם اسمج/صوتج/حبج/عشقج/عليج/ابيج/فديتج/عساج/
        // يخليج/ابغاج/قلبج, ושמות ـة בסמיכות: دمعتج/حكايتج/ليلتج.
        if (clean.length() >= 3
                && (clean.endsWith("ج") || clean.endsWith("چ"))) {
            String stem = clean.substring(0, clean.length() - 1);
            if ((" روح عمر ايد وجه حبيب عين شعر خد رجل ضحكت كلب "
                    + "اسم صوت حب عشق علي أبي ابي فديت عسا يخلي "
                    + "ابغا قلب "
                    // 51.1: يد/פעלים/שמות שיר בצ׳ עיראקית:
                    // يدج ידצ׳, أحبج אחיבצ׳, أريدج ארידצ׳,
                    // وينج וינצ׳, شبيج שביצ׳, نورج/قمرج/ليلج.
                    + "يد أحب احب أريد اريد أشوف اشوف أعرف اعرف "
                    + "أكتب اكتب أسمع اسمع وين شبي نور قمر ليل "
                    + "نهار صباح سلام كلام دنيا هوى غرام "
                    // 51.2: اشلونج/اخبارج/شخبارج/عيونج בצ׳ עיראקית
                    + "اشلون اخبار شخبار عيون "
                    // 51.4: סיומת נקבה עיראקית בכתיב ج על גזעי
                    // שיר נוספים: פעלים (احبج/اريدج בלי همزة,
                    // حبيتج/شفتج), דטיב ـلج (اشتاقلج/اشوفلج),
                    // יחס (عندج/وياج/معاج/منج/بيج), שמות
                    // (حياتج/اخوج/امج/بيتج/شمسج/وفاج/زعلج/
                    // حلمج/دينج/ربج, أرضج ض=ד, ظنج ظ=ז).
                    // רק גזעים חסומים: برج/درج/علاج/زواج/منهج/
                    // فرج/موج/زوج/سراج/مزاج/دجاج/زجاج/برامج/
                    // نتائج/مساج/هاج/تاج/عاج נשארים ג׳.
                    + "أذكر اذكر أنسا انسا انتظر أنتظر اشتاق "
                    + "اكره أكره اعشق أعشق احترم أحترم اساعد "
                    + "أساعد اخدم أخدم اطيع أطيع حبيت شفت سمعت "
                    + "عرفت نسيت ذكرت كتبت قريت غنيت اشتاقل "
                    + "اشوفل اروحل اجيل اكتبل اغنيل ابجيل اضحكل "
                    + "عند الي إلي من بي ويا معا يم كدام قدام "
                    + "ورا حيات اخو أخو ابو أبو ام أم اخت أخت "
                    + "بنت ولد بيت كتاب قلم باب طريق بلد ارض "
                    + "أرض سما سماء نجوم شمس شوق حنين وفا وفاء "
                    + "اخلاص إخلاص صدق كذب زعل فرح حزن الم ألم "
                    + "وجع تعب سهر نوم حلم جمال حسن كرم بخل شك "
                    + "ظن يقين ايمان إيمان دين رب اله إله نبي "
                    + "امام إمام شيخ استاذ أستاذ معلم طالب بحر "
                    + "نهر جبل وادي صديق ضعف ود اكول اقول "
                    // הווה+צ׳ עיראקית כפי ששרים: بحبج בחיבצ׳,
                    // بشوفج בשופצ׳, بكتبج בכתבצ׳, بسمعج
                    // בסמעצ׳, بعرفج בערפצ׳, بنحبج בנחיבצ׳,
                    // يحبج יחיבצ׳ — לא בחבג׳/בשופג׳.
                    // برج/درج/علاج/زواج/منهج נשארים ג׳.
                    + "بحب بشوف بكتب بسمع بعرف بغني ببكي "
                    + "بمشي برجع بنام بلعب بضحك بقابل بسيب "
                    + "بنسى بسافر بفضل بسهر بفكر بحلم بقدر "
                    + "بستنى بصحى بتكلم بكون بجي بروح بنحب "
                    + "بتحب يحب تحب نحب يشوف تشوف نشوف "
                    + "يكتب تكتب نكتب يسمع تسمع نسمع يعرف "
                    + "تعرف نعرف يغني تغني نغني يبكي تبكي "
                    + "نبكي يمشي تمشي نمشي يرجع ترجع نرجع "
                    + "ينام تنام ننام يلعب تلعب نلعب يضحك "
                    + "تضحك نضحك يقابل تقابل نقابل يسيب "
                    + "تسيب نسيب ينسى تنسى ننسى يسافر تسافر "
                    + "نسافر يفضل تفضل نفضل يسهر تسهر نسهر "
                    + "يفكر تفكر نفكر يحلم تحلم نحلم يقدر "
                    + "تقدر نقدر يستنى تستنى نستنى يصحى تصحى "
                    + "نصحى يتكلم تتكلم نتكلم يكون تكون نكون "
                    + "يجي تجي نجي يروح تروح نروح "
                    + "بنسا بستنا بصحا ينسا يستنا يصحا "
                    + "تنسا تستنا تصحا ننسا نستنا نصحا ")
                    .contains(" " + stem + " ")) {
                String hit;
                switch (stem) {
                    case "كلب": case "قلب": hit = "קלב"; break;
                    case "ضحكت": hit = "דחקת"; break;
                    case "صوت": hit = "צות"; break;
                    case "أشوف": case "اشوف": hit = "אשוף"; break;
                    case "أعرف": case "اعرف": hit = "אערף"; break;
                    case "أكتب": case "اكتب": hit = "אכתב"; break;
                    case "أسمع": case "اسمع": hit = "אסמע"; break;
                    case "شبي": hit = "שבי"; break;
                    // גזע בלי همزة לא במילון (أحب/أريد בלבד):
                    // احبج אחיבצ׳, اريدج ארידצ׳ כפי ששרים.
                    case "أحب": case "احب": hit = "אחיב"; break;
                    case "أريد": case "اريد": hit = "אריד"; break;
                    case "أذكر": case "اذكر": hit = "אד׳כר"; break;
                    case "اكره": case "أكره": hit = "אכרה"; break;
                    case "اعشق": case "أعشق": hit = "אעשק"; break;
                    case "احترم": case "أحترم": hit = "אחתרם"; break;
                    case "اساعد": case "أساعد": hit = "אסאעד"; break;
                    case "اخدم": case "أخدم": hit = "אח׳דם"; break;
                    case "اطيع": case "أطيع": hit = "אטיע"; break;
                    case "حبيت": hit = "חבית"; break;
                    case "شفت": hit = "שופת"; break;
                    case "سمعت": hit = "סמיעת"; break;
                    case "عرفت": hit = "עריפת"; break;
                    case "نسيت": hit = "נסית"; break;
                    case "ذكرت": hit = "ד׳כרת"; break;
                    case "كتبت": hit = "כתבת"; break;
                    case "قريت": hit = "קרית"; break;
                    case "غنيت": hit = "ע׳נית"; break;
                    case "اشتاقل": hit = "אישתאקל"; break;
                    case "اشوفل": hit = "אשופל"; break;
                    case "اروحل": hit = "ארוחל"; break;
                    case "اجيل": hit = "אג׳יל"; break;
                    case "اكتبل": hit = "אכתבל"; break;
                    case "اغنيل": hit = "אע׳ניל"; break;
                    case "ابجيل": hit = "אבג׳יל"; break;
                    case "اضحكل": hit = "אדחכל"; break;
                    case "الي": case "إلي": hit = "אלי"; break;
                    case "بي": hit = "בי"; break;
                    case "ويا": hit = "ויא"; break;
                    // معا במילון מען (معاً); לפני כינוי מעא־.
                    case "معا": hit = "מעא"; break;
                    case "يم": hit = "ים"; break;
                    case "كدام": hit = "כדאם"; break;
                    case "حيات": hit = "חייאת"; break;
                    case "اخو": case "أخو": hit = "אח׳ו"; break;
                    case "ابو": hit = "אבו"; break;
                    case "اخت": hit = "אוח׳ת"; break;
                    // ولد במילון ולאד; ولدج עיראקי ולדצ׳.
                    case "ولد": hit = "ולד"; break;
                    case "قلم": hit = "קלם"; break;
                    case "ارض": hit = "ארד"; break;
                    case "سما": hit = "סמא"; break;
                    case "وفا": hit = "ופא"; break;
                    case "اخلاص": case "إخلاص": hit = "אח׳לאץ"; break;
                    case "كذب": hit = "כד׳ב"; break;
                    case "زعل": hit = "זעל"; break;
                    case "الم": hit = "אלם"; break;
                    case "نوم": hit = "נום"; break;
                    case "حسن": hit = "חסן"; break;
                    case "بخل": hit = "בח׳ל"; break;
                    case "شك": hit = "שך"; break;
                    case "ظن": hit = "זן"; break;
                    case "يقين": hit = "יקין"; break;
                    case "ايمان": hit = "אימאן"; break;
                    case "دين": hit = "דין"; break;
                    case "رب": hit = "רב"; break;
                    case "نبي": hit = "נבי"; break;
                    case "امام": case "إمام": hit = "אימאם"; break;
                    case "شيخ": hit = "שייח׳"; break;
                    case "استاذ": hit = "אסתאד׳"; break;
                    case "معلم": hit = "מעלם"; break;
                    case "طالب": hit = "טאלב"; break;
                    case "ضعف": hit = "דעף"; break;
                    // ود במילון ווד; ودج עיראקי ודצ׳.
                    case "ود": hit = "וד"; break;
                    case "اله": case "إله": hit = "אילה"; break;
                    // اكولج/اقولج עיראקי אגולצ׳ (ق=ג, ج=צ׳).
                    case "اكول": case "اقول": hit = "אגול"; break;
                    case "بتكلم": hit = "בתכלם"; break;
                    case "يتكلم": hit = "יתכלם"; break;
                    case "تتكلم": hit = "תתכלם"; break;
                    case "نتكلم": hit = "נתכלם"; break;
                    case "بصحى": case "بصحا": hit = "בצחא"; break;
                    case "يصحى": case "يصحا": hit = "יצחא"; break;
                    case "تصحى": case "تصحا": hit = "תצחא"; break;
                    case "نصحى": case "نصحا": hit = "נצחא"; break;
                    case "تقابل": hit = "תקאבל"; break;
                    case "نقابل": hit = "נקאבל"; break;
                    case "بستنا": hit = "בסתנא"; break;
                    case "نستنا": hit = "נסתנא"; break;
                    default: hit = dictLookup(stem); break;
                }
                if (hit == null) hit = decompose(stem);
                // גזע הווה חסום בלי ערך מילון: ببكيج בבכיצ׳,
                // بلعبج בלעבצ׳, بسيبج בסיבצ׳, بسافرج
                // בסאפרצ׳, بكونج בכונצ׳, بجيج בג׳יצ׳.
                if (hit == null) hit = translitWord(stem);
                if (hit != null) return unfinal(hit) + "צ׳";
            }
            // שם ـة + צ׳: הגזע ב־ت והשם במילון עם ة.
            // 51.4: גם גזע בן 3 (قوتج/مرتج/رقتج); منتج/محتج/
            // ناتج בחוץ כי منة/ناة אינן במילון.
            if (stem.length() >= 3 && stem.endsWith("ت")
                    && !stem.equals("منت") && !stem.equals("محتج")
                    && !stem.equals("نات")) {
                String hit = dictLookup(stem.substring(0,
                        stem.length() - 1) + "ة");
                if (hit != null && hit.endsWith("ה")) {
                    // ليلتج לילתצ׳, לא ליילתצ׳
                    String base = hit.endsWith("יילה")
                            ? hit.substring(0, hit.length() - 4)
                                    + "ילת"
                            : hit.substring(0, hit.length() - 1)
                                    + "ת";
                    return unfinal(base) + "צ׳";
                }
            }
        }
        // סיומות כינוי על גזע מהמילון
        for (int i = 0; i < SUFFIXES.length; i++) {
            String suf = SUFFIXES[i];
            String stem0 = clean.endsWith(suf)
                    ? clean.substring(0, clean.length() - suf.length()) : "";
            // גזע קצר حب + כינוי: חבה->חובו, חבי->חובי (בלי לשבור מנוקד)
            boolean shortHub = stem0.equals("حب");
            boolean shortKnown = stem0.length() == 2
                    && (dictLookup(stem0) != null
                        || stem0.equals("لي"));
            if (clean.endsWith(suf) && (clean.length() > suf.length() + 2
                    || shortHub || shortKnown)) {
                String stem = stem0;
                // 56.4: שורש ـكن/ـهن שאינו כינוי לא מתפרק
                // כגזע+כינוי גם אם הגזע במילון: مساكن
                // מסאכן (לא מסאכון מגזע مسا ערב), مرتهن
                // מרתהן, يبرهن יברהן, גם בתחילית ומסאכן.
                if ("كن".equals(suf) || "هن".equals(suf)) {
                    String stem564 = stem;
                    if (stem564.length() >= 3 && "وفبكل"
                            .indexOf(stem564.charAt(0)) >= 0) {
                        stem564 = stem564.substring(1);
                    }
                    if (("كن".equals(suf) && (" اما أما مسا يسا تسا نسا أسا اسا سما سا الس السا هالس هالسا والس فالس بالس لالس كالس مس هالمس ")
                                .contains(" " + stem564 + " "))
                            || ("هن".equals(suf) && (" مرت ممت يبر تبر نبر أبر ابر يست ")
                                .contains(" " + stem564 + " "))) {
                        continue;
                    }
                }
                String hit = dictLookup(stem);
                if (stem.equals("أحب") || stem.equals("احب")) hit = "אחיב";
                if (stem.equals("ظلم")) hit = "זלם"; // ظلمني, לא זולמני
                if (stem.equals("قرب")) hit = "קרב"; // قربك קרבך, לא קורבך
                if (stem.equals("لي")) hit = "לי";
                // 50.7: معا+כינוי מעא־, לא מען של معاً: معاكو/معاكن
                if (stem.equals("معا")) hit = "מעא";
                if (hit == null && stem.length() >= 3
                        && "وفبكل".indexOf(stem.charAt(0)) >= 0) {
                    // תחילית+כינוי: وحبها/وعمرها — הגזע עם התחילית
                    // מתפרק קודם, תנועת הגזע לא נופלת
                    hit = decompose(stem);
                }
                if (hit == null && stem.endsWith("ت")
                        && (suf.equals("ني") || suf.equals("نا"))) {
                    // 50.2: ـتيني/ـتنا כללי גם לגזע לא במילון
                    hit = decompose(stem);
                    if (hit == null) {
                        StringBuilder sb = new StringBuilder();
                        for (int k = 0; k < stem.length(); k++) {
                            String h = AR2HE.get(stem.charAt(k));
                            if (h != null) sb.append(h);
                        }
                        if (sb.length() >= 3) hit = sb.toString();
                    }
                }
                if (hit == null && stem.length() >= 3
                        && ("هم".equals(suf) || "هن".equals(suf)
                            || "كم".equals(suf) || "كن".equals(suf)
                            || "كو".equals(suf))) {
                    // כינוי רבים תמיד הום/הון/כום/כון/כו:
                    // كلماتهم/لوحدهم, ו־51.1 גם גזע ـات לא במילון:
                    // حكاياتهم חכאיאתהום, حكاياتكم חכאיאתכום,
                    // ذكرياتهم ד׳כריאתהום (לא חכאיאתהם).
                    String sh = dictLookup(stem);
                    if (sh == null) sh = decompose(stem);
                    if (sh == null && stem.endsWith("ات")
                            && stem.length() >= 5) {
                        sh = translitWord(stem);
                    }
                    // כינוי רבים هم/كم על גזע לא במילון כפי ששרים:
                    // اهلكم אהלכום, حبايبهم חבאיבהום,
                    // اصحابكم אצחאבכום, خليكم ח׳ליכום,
                    // وحشاهم וחשאהום (לא אהלכם/חבאיבהם).
                    // 56.4: גם هن/كن על אותו גזע כפי ששרים
                    // הון/כון, כמו هم/كم הום/כום: هواهن
                    // הואהון (לא הואהן), شافوهن שאפוהון,
                    // قالولكن קאלולכון, نظرهن נזרהון,
                    // خدودكن ח׳דודכון, عيدكن עידכון.
                    // שורש שאינו כינוי נשמר: اماكن/مساكن/
                    // يساكن אמאכן/מסאכן/יסאכן, يبرهن/ممتهن/
                    // يستهن יברהן/ממתהן/יסתהן, גם בתחילית
                    // ואמאכן/באמאכן. لكن לאכן (אבל) כמקודם.
                    String stem564 = stem;
                    if (stem564.length() >= 3
                            && "وفبكل".indexOf(stem564.charAt(0)) >= 0) {
                        stem564 = stem564.substring(1);
                    }
                    boolean root564 =
                        ("كن".equals(suf) && (" اما أما مسا يسا تسا نسا أسا اسا سما سا الس السا هالس هالسا والس فالس بالس لالس كالس مس هالمس ")
                            .contains(" " + stem564 + " "))
                        || ("هن".equals(suf) && (" مرت ممت يبر تبر نبر أبر ابر يست ")
                            .contains(" " + stem564 + " "));
                    // مسا במילון (ערב) אינו גזע של مساكن
                    if (root564) sh = null;
                    if (sh == null && !root564 && ("هم".equals(suf)
                            || "كم".equals(suf) || "هن".equals(suf)
                            || "كن".equals(suf))) {
                        sh = translitWord(stem);
                    }
                    if (sh != null) hit = sh;
                }
                if (stem.equals("ليلت") || stem.equals("ليلة")) {
                    hit = "לילת"; // ليلتي -> לילתי, לא ליילתי
                }
                if (hit == null && stem.endsWith("ت")) {
                    // حياة + ك נכתב حياتك: הגזע במילון עם ة
                    hit = dictLookup(stem.substring(0, stem.length() - 1) + "ة");
                    if (hit != null && hit.endsWith("ה")) {
                        hit = hit.substring(0, hit.length() - 1) + "ת";
                    } else if (hit != null && hit.endsWith("א")) {
                        // حياة+כינוי: חייאת־, לא חייא־ (חייאתו)
                        hit = hit + "ת";
                    }
                }
                if (hit == null && stem.endsWith("ات")
                        && stem.length() >= 5
                        && !suf.equals("ني")) {
                    // 51.2: גזע ـات מוכר + כל כינוי, לא רק רבים:
                    // كلماتك כלימאתך (לא כלמאתך), حكاياتي חכאיאתי,
                    // بناتها בנאתהא, أخواتي אח׳וואתי.
                    hit = translitWord(stem);
                }
                if (hit != null) {
                    // 56.2: תנוין לעולם לא לפני כינוי נדבק.
                    // גזע שמסתיים ב־ا וערך המילון שלו הוא
                    // צורת תנוין ـاً (عينا עינן, قلبا קלבן,
                    // ليلا לילן, لقاءا לקאן) — לפני כינוי
                    // ה־ا היא א ארוכה של זוגי/مقصور, בלי נ
                    // מדומה: عيناه עינאה (לא עיננה), عيناي
                    // עינאי (לא עינני), ليلاها לילאהא,
                    // قلباهم קלבאהום, لقاءاه לקאאה, בעינאה
                    // בתחילית. תנוין בסוף מילה נשמר: عينا
                    // עינן, قلبا קלבן, معا מען ומעאך כמקודם.
                    if (stem.endsWith("ا") && hit.endsWith("ן")) {
                        hit = hit.substring(0, hit.length() - 1)
                                + "א";
                    }
                    hit = unfinal(hit);
                    // גזע שמסתיים ב־ה וסיומת מתחילה ב־ה: לא מכפילים,
                    // אבל ה״א שורשית נשמרת: وجهها -> וג׳ההא
                    if (hit.endsWith("ה") && SUFFIX_HE[i].startsWith("ה")
                            && !stem.endsWith("ه")) {
                        hit = hit.substring(0, hit.length() - 1);
                    }
                    // כינוי ه אחרי ي/ו/א ארוכה נשאר ה: ولياليه -> וליאליה
                    String sufHe = SUFFIX_HE[i];
                    // זמן+نا: נ׳ הגזע והכינוי מתמזגות, לא זמאננא;
                    // 50.4: רק زمان — عيوننا/مكاننا שומרות נ׳ כפולה
                    if (suf.equals("نا") && hit.endsWith("נ")
                            && (stem.equals("زمان")
                                || stem.equals("زمن"))) {
                        sufHe = "א";
                    }
                    // 50.1: עבר ـت + ني נהגה תיני, לא תני:
                    // كلمتني כלמתיני, عرفتني עריפתיני, كتبتني כתבתיני
                    if (suf.equals("ني") && stem.endsWith("ت")
                            && !stem.endsWith("ات")
                            && !stem.equals("ريت") && !stem.equals("ليت")
                            && hit.endsWith("ת")) {
                        sufHe = "יני";
                    }
                    // שם ـة/بيت/وقت + نا אינו עבר ـتنا: ביתנא,
                    // קצתנא, סאעתנא — לא ביתינא/קצתינא.
                    // עבר ـتنا נשמר: כלמתינא, עריפתינא.
                    // גזע עבר במילון (كلمتنا כלמתינא) אינו שם ـة
                    boolean nounTaNa = (dictLookup(stem) == null
                                && dictLookup(stem.substring(0,
                                    stem.length() - 1) + "ة") != null)
                            || (" بيت وقت صوت موت بنت أخت زيت قوت "
                                + "حيات ليلت حكايت دنيت ").contains(
                                    " " + stem + " ");
                    if (suf.equals("نا") && stem.endsWith("ت")
                            && !stem.endsWith("ات")
                            && !stem.equals("ليلت")
                            && !nounTaNa
                            && hit.endsWith("ת")) {
                        sufHe = "ינא";
                    }
                    if (suf.equals("ه") && stem.length() > 0
                            && "يوا".indexOf(stem.charAt(
                                    stem.length() - 1)) >= 0) {
                        sufHe = "ה";
                    }
                    // פועל בהווה/עתיד ב־ي + ه נהגה ו כפי ששרים:
                    // بناديه בנאדיו, بحكيه בחכיו, بغنيه ביע׳ניו,
                    // بشتريه בשתריו, بخليه בח׳ליו, بنسيه בנסיו,
                    // هخليه הח׳ליו, بستناه בסתנאו. שם ב־ي/ا
                    // נשאר ה: لياليه וליאליה, فيه פיה, عليه עליה.
                    if (suf.equals("ه")
                            && (" بنادي بحكي بغني بشتري بخلي بنسي "
                                + "هخلي تخلي يخلي نخلي بستنا بستنى "
                                + "بيحكي بيغني بيشتري بيخلي بينسى "
                                + "بتحكي بتغني بتشتري بتخلي بتنسى "
                                + "بنحكي بنغني بنشتري بنخلي بننسى "
                                + "يحكي يغني يشتري يخلي ينسى ينادي "
                                + "تحكي تغني تشتري تخلي تنسى تنادي "
                                + "نحكي نغني نشتري نخلي ننسى ننادي "
                                + "هحكي هغني هشتري هنسي هنادي "
                                + "هستني تستني يستني هبني هنبني "
                                + "ههدي هطفي هنطفي هصحي هنصحي "
                                + "هوري هنوري "
                                + "بحب بيشوف ")
                                .contains(" " + stem + " ")) {
                        sufHe = "ו";
                    }
                    return applyFinals(hit + sufHe);
                }
            }
        }
        // ה״א הידיעה על גזע מהמילון: ירח אל־, שמש נטמעת אבל
        // תנועת הגזע נשמרת: الظلم -> אזולם, النجوم -> אנג׳ום.
        if (clean.startsWith("ال") && clean.length() > 3
                && !NOT_ARTICLE.contains(clean)) {
            String stem = clean.substring(2);
            String hit = dictLookup(stem);
            if (hit == null) hit = decompose(stem);
            if (hit != null) {
                return applyFinals(SUN.indexOf(stem.charAt(0)) >= 0
                        && stem.charAt(0) != 'ل'
                        ? "א" + unfinal(hit) : "אל" + hit);
            }
        }
        // للحب -> ללחוב, للنهاية -> ללנהאיה: ל + ה״א בלי אליף
        if (clean.startsWith("لل") && clean.length() > 3) {
            String stem = clean.substring(2);
            String hit = dictLookup(stem);
            if (hit == null) hit = decompose(stem);
            if (hit != null) {
                boolean sun = SUN.indexOf(stem.charAt(0)) >= 0
                        && stem.charAt(0) != 'ل'
                        && !stem.equals("نهاية");
                return applyFinals((sun ? "ל" : "לל") + unfinal(hit));
            }
        }
        // 51.9: תחילית + ה״א ירח על גזע לא־מילוני: אליף הה״א
        // נופלת כפי ששרים גם בלי גזע במילון — والغيوم ולע׳יום,
        // والخيول ולח׳יול, والكرز ולכרז, بالليمون בללימון,
        // فالبرتقال פלברתקאל, كالخوخ כלח׳וח׳ (לא ואלע׳יום).
        // שורש والدة/والدين/بالونة/بالوعة/فالحة/كالحة אינו
        // ה״א הידיעה: גזע בן 2 ב־ة, גזע ו+עיצור+ة, ומילון
        // والد/والدة גוברים קודם. والتهاب/الالتزام בחוץ.
        if (clean.length() >= 5 && "وفبك".indexOf(clean.charAt(0)) >= 0
                && clean.substring(1).startsWith("ال")) {
            String stem = clean.substring(3);
            String rest = clean.substring(1);
            // والليمون/واللبن/واللوز: ל שמשית אבל הה״א נשמרת
            // כ־ל לפני הגזע (וללימון), חוץ מ־الليل/الليالي.
            boolean lamStem = stem.length() >= 3
                    && stem.charAt(0) == 'ل'
                    && !(" ليل ليالي ليلة لذي لتي لذين لاتي لواتي "
                        .contains(" " + stem + " "));
            boolean moon = stem.length() >= 2
                    && (SUN.indexOf(stem.charAt(0)) < 0 || lamStem)
                    && !stem.startsWith("ال")
                    && !NOT_ARTICLE.contains(rest)
                    && !clean.startsWith("والد")
                    && !(stem.length() == 2
                        && (stem.endsWith("ة") || stem.endsWith("ه")
                            || stem.startsWith("و")
                            || " ها هم نا كم كن كو كي "
                                .contains(" " + stem + " ")))
                    && !(stem.length() == 3 && stem.startsWith("و")
                        && stem.endsWith("ة"));
            if (moon) {
                String hit = dictLookup(stem);
                if (hit == null) hit = decompose(stem);
                if (hit == null) hit = translitWord(stem);
                if (hit != null && !hit.isEmpty()) {
                    return applyFinals(AR2HE.get(clean.charAt(0))
                            + "ל" + unfinal(hit));
                }
            }
        }
        // תחילית + ה״א שמש: والشمس -> ושמס, وبالظلم -> ובזולם
        if (clean.length() >= 5 && "وفبكل".indexOf(clean.charAt(0)) >= 0
                && clean.substring(1).startsWith("ال")
                && SUN.indexOf(clean.charAt(3)) >= 0
                && clean.charAt(3) != 'ل') {
            String stem = clean.substring(3);
            String hit = dictLookup(stem);
            if (hit == null) hit = decompose(stem);
            if (hit != null) {
                return applyFinals(AR2HE.get(clean.charAt(0))
                        + unfinal(hit));
            }
        }
        if (clean.length() >= 6 && "وف".indexOf(clean.charAt(0)) >= 0
                && "بكل".indexOf(clean.charAt(1)) >= 0
                && clean.substring(2).startsWith("ال")
                && SUN.indexOf(clean.charAt(4)) >= 0
                && clean.charAt(4) != 'ل') {
            String stem = clean.substring(4);
            String hit = dictLookup(stem);
            if (hit == null) hit = decompose(stem);
            if (hit != null) {
                return applyFinals(AR2HE.get(clean.charAt(0))
                        + AR2HE.get(clean.charAt(1)) + unfinal(hit));
            }
        }
        // תחילית על גזע מהמילון; גם גזע קצר (وكل -> וכול, وحب -> וחוב)
        // ותחילית כפולה (وبالحب -> ובאלחוב) בפירוק רקורסיבי.
        if (clean.length() >= 3 && "وفبكل".indexOf(clean.charAt(0)) >= 0) {
            String rest = clean.substring(1);
            String hit = dictLookup(rest);
            if (hit == null && (rest.startsWith("كال")
                    || rest.startsWith("هال"))) {
                hit = decompose(rest);
            }
            if (hit == null && rest.length() >= 3
                    && "وف".indexOf(clean.charAt(0)) >= 0
                    && "بكل".indexOf(rest.charAt(0)) >= 0) {
                hit = decompose(rest);
            }
            if (rest.startsWith("ال") && rest.length() > 3
                    && hit != null && hit.startsWith("א")) {
                hit = hit.substring(1);
                if (hit.startsWith("לל") && !rest.equals("الليالي")) {
                    hit = hit.substring(1);
                }
            }
            if (hit == null && rest.startsWith("ال") && rest.length() > 3) {
                hit = decompose(rest);
                // תחילית+ה״א: אליף הה״א נופלת בשמש ובירח כאחד
                // والكتاب->ולכתאב, بالحب->בלחוב, والليل->וליל
                if (hit != null && hit.startsWith("א")) {
                    hit = hit.substring(1);
                    if (hit.startsWith("לל")
                            && !rest.equals("الليالي")) {
                        hit = hit.substring(1);
                    }
                }
            }
            if (hit != null && (clean.length() > 3 || rest.length() == 2)) {
                String pre = AR2HE.get(clean.charAt(0));
                return applyFinals(pre + unfinal(hit));
            }
        }
        return null;
    }

    /** האם המילה מוכרת מהמילון/פירוק/תיקון אישי, לא רק מכללי אותיות. */
    static boolean isKnownWord(String raw) {
        if (raw == null) return false;
        String clean = stripMarks(raw.trim())
                .replaceAll("^[\\u060C\\u061B\\u061F.,!?;:()\\[\\]{}'\"«»]+", "")
                .replaceAll("[\\u060C\\u061B\\u061F.,!?;:()\\[\\]{}'\"«»]+$", "");
        if (clean.isEmpty()) return true;
        if (dictLookup(clean) != null) return true;
        if (decompose(clean) != null) return true;
        // ה״א הידיעה על גזע מוכר, כולל הטמעת שמש
        if (clean.startsWith("ال") && clean.length() > 3
                && !NOT_ARTICLE.contains(clean)) {
            String stem = clean.substring(2);
            if (dictLookup(stem) != null || decompose(stem) != null) return true;
        }
        // תחילית אחת על צורה מוכרת
        if (clean.length() > 3 && "وفبكل".indexOf(clean.charAt(0)) >= 0) {
            String rest = clean.substring(1);
            if (dictLookup(rest) != null || decompose(rest) != null
                    || isKnownWord(rest)) return true;
        }
        return false;
    }

    /** אחוז מילים מוכרות בשורות ערביות; ‎-1 אם אין מילים. */
    static int knownCoveragePercent(java.util.List<String> arLines) {
        if (arLines == null) return -1;
        int total = 0, known = 0;
        for (String line : arLines) {
            if (line == null) continue;
            for (String w : line.trim().split("\\s+")) {
                if (w.isEmpty()) continue;
                boolean arabic = false;
                for (int i = 0; i < w.length(); i++) {
                    char c = w.charAt(i);
                    if (c >= '\u0600' && c <= '\u06FF') { arabic = true; break; }
                }
                if (!arabic) continue;
                total++;
                if (isKnownWord(w)) known++;
            }
        }
        if (total == 0) return -1;
        return (int) Math.round(100.0 * known / total);
    }

    /** מילון השיר: מילים מוכרות ייחודיות עם תעתיק, ללימוד מהשיר. */
    static java.util.List<String[]> songVocabulary(
            java.util.List<String> arLines, int limit) {
        java.util.List<String[]> out = new java.util.ArrayList<>();
        if (arLines == null || limit <= 0) return out;
        java.util.Set<String> seen = new java.util.HashSet<>();
        for (String line : arLines) {
            if (line == null) continue;
            for (String w : line.trim().split("\\s+")) {
                String clean = stripMarks(w.trim());
                if (clean.length() < 2 || !seen.add(clean)) continue;
                if (isKnownWord(clean)) {
                    out.add(new String[]{clean, translitWord(clean)});
                    if (out.size() >= limit) return out;
                }
            }
        }
        return out;
    }

    /** מילים שעוד לא במילון, בלי כפילויות, עד גבול — לתיקון ולימוד. */
    static java.util.List<String> unknownWords(
            java.util.List<String> arLines, int limit) {
        java.util.List<String> out = new java.util.ArrayList<>();
        if (arLines == null || limit <= 0) return out;
        java.util.Set<String> seen = new java.util.HashSet<>();
        for (String line : arLines) {
            if (line == null) continue;
            for (String w : line.trim().split("\\s+")) {
                String clean = stripMarks(w.trim());
                if (clean.isEmpty() || !seen.add(clean)) continue;
                if (!isKnownWord(clean)) {
                    out.add(clean);
                    if (out.size() >= limit) return out;
                }
            }
        }
        return out;
    }

    private static boolean hasTanwin(String raw) {
        return raw != null && (raw.indexOf('\u064B') >= 0
                || raw.indexOf('\u064C') >= 0
                || raw.indexOf('\u064D') >= 0);
    }
    static String translitWord(String raw) {
        return translitWord(raw, false);
    }
    /** כתוביות מאריכות אותיות: حبيييبي/ليييييل/آآآه = מילה אחת. */
    private static String collapseElongations(String clean) {
        if (clean == null || clean.length() < 3) return clean;
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < clean.length();) {
            char c = clean.charAt(i);
            int j = i + 1;
            while (j < clean.length() && clean.charAt(j) == c) j++;
            int run = j - i;
            // הארכת ל בכתוביות (لييللل/مواللل) קורסת, אבל
            // للليل בתחילת מילה (ל+ליל) נשמר.
            if (run >= 3 && !(c == 'ل' && i == 0)) b.append(c);
            else for (int k = 0; k < run; k++) b.append(c);
            i = j;
        }
        return b.toString();
    }

    /**
     * @param construct true אם המילה הבאה מתחילה ב־ال (סמיכות: ة נהגית ת)
     */
    static String translitWord(String raw, boolean construct) {
        String clean = collapseElongations(stripMarks(raw));
        if (!clean.equals(stripMarks(raw))) raw = clean;
        // 59.1: لديّ בשדה מפורשת היא לדַיّ, גם
        // בתחילית שבלי שדה היא מילה אחרת:
        // ولديّ ולדַיّ (לא ולדי בני), بلديّ
        // בלדַיّ (לא בלדי ארצי), للديّ ללדַיّ.
        if (raw.contains("ي\u0651")) {
            String[] ladaSh = ladaForms(clean, true);
            if (ladaSh != null) return ladaSh[0];
        }
        // 59.1: لدى/ولدى/فلدى ב־ى מפורשת היא
        // היחס לדא/ולדא/פלדא, לא ولدي בני
        // שהמילון מוצא בהחלפת ى ב־ي.
        if (clean.equals("لدى") || clean.equals("ولدى")
                || clean.equals("فلدى")) {
            return ladaForms(clean)[0];
        }
        // 55.7: כינוי ـيّ סופי (عليّ/ليّ/فيّ) נהגה ייא,
        // לא נופל עם השדה: עליא/ליא/פיא כמו כתיב ـيّا.
        // שדה לפני כינוי אחר (عليّك עליך) נשמר כרגיל.
        // لديّ אינה כאן מ־59.1: לדַיّ, לא לדיא.
        if (raw.indexOf('\u0651') >= 0) {
            String[][] yaPron = {{"علي", "עליא"},
                {"إلي", "איליא"}, {"الي", "איליא"},
                {"لي", "ליא"},
                {"في", "פיא"}};
            for (String[] yp : yaPron) {
                for (String pre : new String[]{"", "و", "ف"}) {
                    if (clean.equals(pre + yp[0])) {
                        // השדה חייב להיות על ה־ي הסופית
                        int lastY = raw.lastIndexOf('ي');
                        if (lastY >= 0 && raw.substring(lastY)
                                .indexOf('\u0651') >= 0) {
                            return (pre.equals("و") ? "ו"
                                    : pre.equals("ف") ? "פ" : "")
                                    + yp[1];
                        }
                    }
                }
            }
        }
        // 49.4: إنتِ מנוקדת נקבה — כסרה גוברת על מילון إنت
        if ((clean.equals("إنت") || clean.equals("انت")
                || clean.equals("أنت"))
                && raw.indexOf('\u0650') >= 0) {
            return "אינתי";
        }
        // חראכאת גוברות על מילון כשהן משנות תנועה: ظَلْم=זלם, לא זולם
        if (clean.equals("ظلم") && raw.indexOf('\u064E') >= 0) {
            return "זלם";
        }
        if ((clean.equals("الظلم") || clean.equals("بالظلم"))
                && raw.indexOf('\u064E') >= 0) {
            return clean.startsWith("بال") ? "בזלם" : "אזלם";
        }
        if (clean.equals("حب") && raw.indexOf('\u064E') >= 0
                && raw.indexOf('\u0651') >= 0) {
            return "חב";
        }
        // 49.3: תנוין על גזע מדויק, לא תוספת עיוורת למילון
        if (hasTanwin(raw)) {
            String tw = null;
            if (clean.equals("ليلا")) tw = "לילן";
            else if (clean.equals("يوما")) tw = "יומן";
            else if (clean.equals("عفوا")) tw = "עפון";
            else if (clean.equals("مساء")) tw = "מסאאן";
            else if (clean.equals("ليلة")) tw = "לילתן";
            else if (clean.equals("هوى")) tw = "הון";
            else if (clean.equals("كتاب")
                    && raw.indexOf('\u064D') >= 0) tw = "כתאבין";
            if (tw != null) return tw;
            // لدناً בתנוין כתיבו לדنا כמו لدنا
            // (לַדוּנָּא) אבל הוא תנוין: לדנן,
            // ועם תחילית ולדנן/בלדנן, לא לדונא
            if (clean.endsWith("لدنا")) {
                String[] lf = ladunForms(clean);
                if (lf != null) {
                    return lf[0].replace("לדונא", "לדנן");
                }
            }
        }
        // 50.3: حياة כראש סמיכות — وحياة عينيك וחייאת עיניך
        if (construct && (clean.equals("حياة")
                || clean.equals("وحياة") || clean.equals("فحياة"))) {
            return (clean.startsWith("و") ? "ו"
                    : clean.startsWith("ف") ? "פ" : "") + "חייאת";
        }
        // מנוקד إنَّ/إنَّا = אינא (שדה), לא אין/אנא של המילון:
        // إِنَّ اللهَ مَعَ الصَّابِرِينَ אינא אללה מע אצאברין
        if ((clean.equals("إن") || clean.equals("ان")
                || clean.equals("إنا") || clean.equals("انا"))
                && raw.indexOf('\u0651') >= 0) {
            return "אינא";
        }
        // 56.9: שדה על ה־و היא פועל سوّى (עשה, sawwā),
        // לא سوى (siwā, מלבד): سوّى סווא, سوّاك סוואך
        if (raw.contains("و\u0651")) {
            String[] sawwa = siwaForms(clean);
            if (sawwa != null) {
                return sawwa[0].replace("סיוא", "סווא");
            }
        }
        // 61.0: عيون+כינוי כפי ששרים גובר על
        // המילון (عيونكي עיונכי, לא עיוניכי;
        // لعيونها לעיונהא, לא לַעְיוּנְהָא)
        String[] uyunW = uyunForms(clean);
        if (uyunW != null) return uyunW[0];
        // 61.1: قلب+כינוי כפי ששרים גובר על
        // המילון (قلبكي קלבכי, לא קלביכי;
        // قلبكی קלבכי, לא קלבך בלי כי),
        // אבל תיקון אישי של המשתמש גובר
        // על המשפחה (قلبي אישי נשמר).
        if (!CUSTOM.containsKey(clean)) {
            String[] qalbW = qalbForms(clean);
            if (qalbW != null) return qalbW[0];
        }
        // 61.2: حياة+כינוי כפי ששרים גובר על
        // המילון (حياتكي חייאתכי, לא חייאתיכי;
        // حياتكی חייאתכי, לא חיאתך בלי כי),
        // אבל תיקון אישי של המשתמש גובר
        // על המשפחה (حياتي אישי נשמר).
        if (!CUSTOM.containsKey(clean)) {
            String[] hayahW = hayahForms(clean);
            if (hayahW != null) return hayahW[0];
        }
        // 61.3: روح+כינוי כפי ששרים גובר על
        // המילון (روحكي רוחכי, לא רוחיכי;
        // روحكی רוחכי, לא רוחך בלי כי),
        // אבל תיקון אישי של המשתמש גובר
        // על המשפחה (روحي אישי נשמר).
        if (!CUSTOM.containsKey(clean)) {
            String[] ruhW = ruhForms(clean);
            if (ruhW != null) return ruhW[0];
        }
        String hit = dictLookup(clean);
        if (hit != null) {
            // ה״א שורשית אינה ة: وجه القمر וג׳ה, كره الحب כרה
            boolean rootHe = (" وجه كره شبه فقه وله نبيه فقيه سفيه كريه "
                    .contains(" " + clean + " "));
            if ((construct || hasTanwin(raw))
                    && (clean.endsWith("ة")
                        || (construct && clean.endsWith("ه") && !rootHe
                            && dictLookup(clean.substring(0,
                                    clean.length() - 1) + "ة") != null))
                    && hit.endsWith("ה")) {
                // ليلة -> לילת בסמיכות, לא ליילת
                hit = hit.endsWith("יילה")
                        ? hit.substring(0, hit.length() - 4) + "ילת"
                        : hit.substring(0, hit.length() - 1) + "ת";
            }
            // תנוין נשמע: مدرسةٌ -> מדרסתון, سلامٌ -> סלאמון
            if (hasTanwin(raw) && !hit.endsWith("ן")) {
                // תנוין פתחה בלי הכפלת אליף: كتاباً -> כתאבן, سلاماً -> סלאמן
                hit = unfinal(hit) + (raw.indexOf('\u064C') >= 0 ? "ון"
                        : raw.indexOf('\u064D') >= 0 ? "ין" : "ן");
            }
            return applyFinals(hit);
        }
        hit = Dicts.WORDS.get(raw);
        if (hit != null) return hit;
        String dec = decompose(clean);
        if (dec != null) {
            // 50.1: סמיכות גם בכתיב מצרי בה״א ועם תחילית:
            // وحكايه غرامي וחכאית, وليله عمرك ולילת
            String taBase = clean.length() > 3
                    && (clean.charAt(0) == 'و'
                        || clean.charAt(0) == 'ف')
                    ? clean.substring(1) : clean;
            if (construct && dec.endsWith("ה")
                    && (clean.endsWith("ة")
                        || (clean.endsWith("ه")
                            && dictLookup(taBase.substring(0,
                                    taBase.length() - 1)
                                    + "ة") != null))) {
                dec = dec.endsWith("יילה")
                        ? dec.substring(0, dec.length() - 4) + "ילת"
                        : dec.substring(0, dec.length() - 1) + "ת";
            }
            return dec;
        }
        raw = assimilateArticle(raw, clean);
        // מיקום האות הבסיסית האחרונה, לפתחה סופית ול־ة/ه סופיות
        int lastBase = -1;
        for (int i = 0; i < raw.length(); i++) {
            if (!isMark(raw.charAt(i))) lastBase = i;
        }
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < raw.length(); i++) {
            char ch = raw.charAt(i);
            if (ch == '\u0651') { // שדה: לא מכפילים אות בתעתיק מושר
                // ظِلَّك -> זילך, حُبُّك -> חובוך (הדגש בניקוד בלבד)
                continue;
            }
            if (ch == '\u064B') { out.append('ן'); continue; }   // פתחה־תנוין
            if (ch == '\u064C') { out.append("ון"); continue; }  // דמה־תנוין
            if (ch == '\u064D') { out.append("ין"); continue; }  // כסרה־תנוין
            if (ch == '\u064F') { // דמה -> ו, חוץ מסופית/שדה: חובך, אשמס
                boolean fin = true;
                for (int j = i + 1; j < raw.length(); j++) {
                    if (!isMark(raw.charAt(j))) { fin = false; break; }
                }
                boolean shadda = (i > 0 && raw.charAt(i - 1) == '\u0651')
                        || (i + 1 < raw.length()
                            && raw.charAt(i + 1) == '\u0651');
                // דמה לפני ו ארוכה אינה מכפילה: رَسُولُ רסול
                boolean nextWaw = false;
                for (int j = i + 1; j < raw.length(); j++) {
                    if (!isMark(raw.charAt(j))) {
                        nextWaw = raw.charAt(j) == 'و';
                        break;
                    }
                }
                if (!fin && !shadda && !nextWaw && (out.length() == 0
                        || out.charAt(out.length() - 1) != 'ו')) out.append('ו');
                continue;
            }
            if (ch == '\u0650') { // כסרה קצרה לא נדבקת: שרבא, זלך
                continue;
            }
            if (ch == '\u064E') { // פתחה: נשמעת א רק בסוף מילה
                boolean finalPos = true;
                for (int j = i + 1; j < raw.length(); j++) {
                    if (!isMark(raw.charAt(j))) { finalPos = false; break; }
                }
                boolean kafPronoun = i > 0 && raw.charAt(i - 1) == 'ك';
                // פתחה סופית היא יחסה, נופלת בשירה: الصَّابِرِينَ
                // אצאברין (לא אצאברינא), سَلَّمَ סלם (לא סלמא)
                boolean pausal = clean.endsWith("ين")
                        || clean.endsWith("ون")
                        || raw.indexOf('\u0651') >= 0;
                if (finalPos && !kafPronoun && !pausal
                        && (out.length() == 0
                        || out.charAt(out.length() - 1) != 'א')) out.append('א');
                continue;
            }
            if (ch == '\u0670') { // אליף קטנה -> א (رحمٰن -> רחמאן)
                if (out.length() == 0 || out.charAt(out.length() - 1) != 'א') out.append('א');
                continue;
            }
            if (isMark(ch)) continue; // סוכון, טטוויל, מדה וכו׳
            if (ch >= '\u0660' && ch <= '\u0669') { out.append((char) ('0' + ch - '\u0660')); continue; }
            if (ch >= '\u06F0' && ch <= '\u06F9') { out.append((char) ('0' + ch - '\u06F0')); continue; }
            if (ch == 'ة' && i == lastBase) {
                boolean tanwin = raw.indexOf('\u064B') >= 0
                        || raw.indexOf('\u064C') >= 0 || raw.indexOf('\u064D') >= 0;
                out.append(construct || tanwin ? 'ת' : 'ה');
                continue;
            }
            if (ch == 'ه' && i == lastBase && clean.length() > 3) {
                // ه כינוי: كتابه -> כתאבו; אחרי ي/و ארוכות נשארת ה (فيه, عليه)
                char prev = clean.charAt(clean.length() - 2);
                out.append(prev == 'ي' || prev == 'و' || prev == 'ا' ? 'ה' : 'ו');
                continue;
            }
            // 54.7: כיסא המזה לפני אותה אם־קריאה הוא
            // תנועה מושרת אחת: لقائي לקאי (לא לקאיי),
            // هناؤه הנאו, يقرؤون יקרון. سائل/مؤمن נשמרים.
            if (ch == 'ئ' || ch == 'ؤ') {
                char nextBase = 0;
                for (int j = i + 1; j < raw.length(); j++) {
                    if (!isMark(raw.charAt(j))) {
                        nextBase = raw.charAt(j); break;
                    }
                }
                if ((ch == 'ئ' && nextBase == 'ي')
                        || (ch == 'ؤ' && nextBase == 'و')) {
                    continue;
                }
                // هناؤه/دعاؤه/رجاؤه: ؤ+ה־כינוי = או אחד
                if (ch == 'ؤ' && nextBase == 'ه') {
                    boolean pronounIsLast = true;
                    boolean seenPronoun = false;
                    for (int j = i + 1; j < raw.length(); j++) {
                        char cj = raw.charAt(j);
                        if (isMark(cj)) continue;
                        if (!seenPronoun) { seenPronoun = true; continue; }
                        pronounIsLast = false; break;
                    }
                    if (pronounIsLast) continue;
                }
            }
            // 55.7: המזה סופית אחרי עיצור/־י אינה אליף־
            // תנועה מדומה: بدء בד, بريء ברי, شيء שי;
            // ـاء (سماء סמא) נשמרת
            if (ch == 'ء' && i == lastBase
                    && clean.length() > 1
                    && clean.charAt(clean.length() - 2) != 'ا'
                    && clean.charAt(clean.length() - 2) != 'و') {
                continue;
            }
            String he = AR2HE.get(ch);
            if (he != null) out.append(he);
            else if (ch < '\u0600' || ch > '\u06FF') out.append(ch);
        }
        String s = out.toString().replaceAll("אא+", "א").replaceAll("ןא$", "ן");
        if (raw.indexOf('\u064B') >= 0) s = s.replaceAll("אן$", "ן");
        // אליף פארקה: كتبوا -> כתבו, قالوا -> קאלו (אבל هوى/سوا במילון)
        if (clean.endsWith("وا") && clean.length() >= 4 && s.endsWith("וא")) {
            s = s.substring(0, s.length() - 1);
        }
        // מנוקד: كَتَبُوا -> כתבו (דמה הוסיפה ו, אליף פארקה נופלת)
        if (clean.endsWith("وا") && clean.length() >= 4
                && s.endsWith("וו" + "א")) {
            s = s.substring(0, s.length() - 2);
        }
        if (clean.endsWith("وا") && clean.length() >= 4
                && s.endsWith("וו")) {
            s = s.substring(0, s.length() - 1);
        }
        return applyFinals(s);
    }

    /* --- שלב 427: ניקוד בתעתיק, בסגנון פיוטים, כפי ששרים --- */
    private static final java.util.Map<String,String> NIKUD_WORDS =
            new java.util.HashMap<>();
    static {
        NIKUD_WORDS.put("יא", "יָא");
        // 55.7: ניקוד פיוטים למשפחות שתוקנו בתעתיק
        NIKUD_WORDS.put("ליס", "לַיְס");
        NIKUD_WORDS.put("וליס", "וַלַיְס");
        NIKUD_WORDS.put("פליס", "פַלַיְס");
        NIKUD_WORDS.put("ליסת", "לַיְסַת");
        NIKUD_WORDS.put("וליסת", "וַלַיְסַת");
        NIKUD_WORDS.put("לסת", "לַסְת");
        NIKUD_WORDS.put("לסנא", "לַסְנָא");
        NIKUD_WORDS.put("לסתום", "לַסְתּוּם");
        NIKUD_WORDS.put("ליסו", "לַיְסוּ");
        NIKUD_WORDS.put("אליס", "אַלַיְס");
        NIKUD_WORDS.put("עליא", "עַלַיָּא");
        NIKUD_WORDS.put("זמאני", "זַמָאנִי");
        NIKUD_WORDS.put("ועליא", "וַעַלַיָּא");
        NIKUD_WORDS.put("פעליא", "פַעַלַיָּא");
        NIKUD_WORDS.put("לדיא", "לַדַיָּא");
        NIKUD_WORDS.put("וללי", "וַלִּי");
        NIKUD_WORDS.put("פללי", "פַלִּי");
        NIKUD_WORDS.put("בללי", "בִּלִּי");
        NIKUD_WORDS.put("אכלים", "אַכַלִּים");
        NIKUD_WORDS.put("יכלים", "יַכַלִּים");
        NIKUD_WORDS.put("אכלימך", "אַכַלִּימְךָ");
        NIKUD_WORDS.put("יכלימך", "יַכַלִּימְךָ");
        NIKUD_WORDS.put("אכלימהא", "אַכַלִּימַהָא");
        NIKUD_WORDS.put("יכלימהא", "יַכַלִּימַהָא");
        NIKUD_WORDS.put("אלחייאה", "אַלְחַיָּאה");
        NIKUD_WORDS.put("וחייאה", "וַחַיָּאה");
        NIKUD_WORDS.put("בחייאה", "בִּחַיָּאה");
        NIKUD_WORDS.put("פחייאה", "פַחַיָּאה");
        NIKUD_WORDS.put("תיתה", "תִּיתָה");
        NIKUD_WORDS.put("נהארדה", "נַהָארַדָה");
        NIKUD_WORDS.put("כולהון", "כֻּלְּהוּן");
        NIKUD_WORDS.put("כולכון", "כֻּלְּכוּן");
        // ـية נקבית מסתיימת ־יָּה כמו مصرية
        NIKUD_WORDS.put("אג׳נביה", "אַגַ׳נְבִּיָּה");
        NIKUD_WORDS.put("טביעיה", "טַבִיעִיָּה");
        NIKUD_WORDS.put("חקיקיה", "חַקִיקִיָּה");
        NIKUD_WORDS.put("שרקיה", "שַׁרְקִיָּה");
        NIKUD_WORDS.put("ע׳רביה", "עַ׳רְבִּיָּה");
        NIKUD_WORDS.put("בלדיה", "בַּלַדִיָּה");
        NIKUD_WORDS.put("נפסהון", "נַפְסְהוּן");
        NIKUD_WORDS.put("בינהון", "בִּינְהוּן");
        // 54.3 ניקוד מושר בלי דגש כוזב
        NIKUD_WORDS.put("אסית", "אַסִּיתּ"); NIKUD_WORDS.put("סית", "סִיתּ");
        NIKUD_WORDS.put("סווף", "סַוְף"); NIKUD_WORDS.put("וסווף", "וַסַוְף");
        NIKUD_WORDS.put("ג׳ידן", "גִּדַּן"); NIKUD_WORDS.put("להווי", "לַהְוִי");
        NIKUD_WORDS.put("מהאדרש", "מַהַאדַרְש");
                NIKUD_WORDS.put("אסם", "אִסְם");
                NIKUD_WORDS.put("צותו", "צוֹטוּ");
        // 54.4 ניקוד כפי ששרים
        NIKUD_WORDS.put("ורדת", "וַרְדַת");
        NIKUD_WORDS.put("אולאדי", "אוּלָאדִי");
        NIKUD_WORDS.put("אוולהא", "אַוְּלַהָא");
        NIKUD_WORDS.put("ח׳דיג׳ה", "חַ׳דִיגָ׳ה");
        NIKUD_WORDS.put("אלוער", "אַלְוַעְר");
        NIKUD_WORDS.put("מסאבניש", "מַסַאבְנִישׁ");
        NIKUD_WORDS.put("מבחבהאש", "מַבְחִבְּהָאשׁ");
        NIKUD_WORDS.put("כלית", "כֻּלִּיַּת");
        NIKUD_WORDS.put("אלאדאב", "אַלְאָדָאב");
        NIKUD_WORDS.put("צוטהום", "צוֹטְהוּם");
        NIKUD_WORDS.put("אצוט", "אַצּוֹט");
        NIKUD_WORDS.put("וצוט", "וַצּוֹט");
        NIKUD_WORDS.put("אלמנור", "אַלְמֻנַוַּר");
        NIKUD_WORDS.put("סאוחיבך", "סָאוּחִבְּךָ");
        NIKUD_WORDS.put("לייתני", "לַיְתַנִּי"); NIKUD_WORDS.put("רית", "רֵית");
        NIKUD_WORDS.put("ואח׳א", "וָאחָ׳א");
        NIKUD_WORDS.put("שינהו", "שִׁנְהוּ");
        NIKUD_WORDS.put("לעד", "לַעַד"); NIKUD_WORDS.put("הייפא", "הַיְפָא"); NIKUD_WORDS.put("חילוה", "חִלְוָה");
        NIKUD_WORDS.put("מוסאפר", "מוּסָאפֵר");
        NIKUD_WORDS.put("לו", "לוֹ"); NIKUD_WORDS.put("בו", "בּוֹ");
        NIKUD_WORDS.put("להא", "לַהָא"); NIKUD_WORDS.put("לנא", "לִנָא");
        NIKUD_WORDS.put("יללי", "יַלִּי"); 
        NIKUD_WORDS.put("בדהא", "בִּדְּהָא"); NIKUD_WORDS.put("בדנא", "בִּדְּנָא");
        NIKUD_WORDS.put("אליסה", "אֵלִיסָה"); NIKUD_WORDS.put("נאנסי", "נַאנְסִי");
        NIKUD_WORDS.put("זלמתיני", "זַלַמְתִּינִי");
        NIKUD_WORDS.put("שופתיני", "שׁוּפְתִּינִי");
        NIKUD_WORDS.put("בנאדי", "בַּנָאדִי");
        NIKUD_WORDS.put("ח׳יאלי", "חַ׳יָאלִי");
        NIKUD_WORDS.put("זהרה", "זַהְרָה");
        
        NIKUD_WORDS.put("המסה", "הַמְסָה");
        NIKUD_WORDS.put("ואנזלמנא", "וַאנְזַלַמְנָא");
        NIKUD_WORDS.put("וחרמאני", "וַחִרְמָאנִי");
        
        NIKUD_WORDS.put("אלליאלי", "אַלְלַיָאלִי");
        NIKUD_WORDS.put("ד׳כרא", "דִ׳כְרָא");
        NIKUD_WORDS.put("בדאיתאה", "בִּדַאיִתְהָא");
        
        NIKUD_WORDS.put("אנחרמנא", "אַנְחַרַמְנָא");
        NIKUD_WORDS.put("ואנחרמנא", "וַאנְחַרַמְנָא");
        NIKUD_WORDS.put("ג׳מילה", "גַ׳מִילָה");
        NIKUD_WORDS.put("אלחוב", "אַלְחוּבּ");
        
        NIKUD_WORDS.put("חכאיה", "חִכַאיָה");
        NIKUD_WORDS.put("גרמי", "גַּרְמִי");
        NIKUD_WORDS.put("מניח", "מְנִיח"); NIKUD_WORDS.put("ג׳ת", "גַ׳ת");
        NIKUD_WORDS.put("בסיוני", "בַּסְיוּנִי"); NIKUD_WORDS.put("דחלאן", "דַחְלָאן");
        NIKUD_WORDS.put("אלח׳וג׳ה", "אַלְח׳וּגָ׳ה");
        // 52.4: ניקוד כפי ששרים, בלי דגש מדומה: أنسى אַנְסָה
        // (לא אַנַּסָה), חתפדל/חנפדל, בהיית אלמסאכן,
        // אליתנין, ע׳נויתין, מיינתהיש, בלהווא.
        NIKUD_WORDS.put("אנסה", "אַנְסָה");
        NIKUD_WORDS.put("חתפדל", "חַתִפְדַל");
        NIKUD_WORDS.put("חנפדל", "חַנִפְדַל");
        NIKUD_WORDS.put("בהיית", "בַּהִיִּת");
        NIKUD_WORDS.put("עזיזת", "עַזִיזַת");
        NIKUD_WORDS.put("סמירת", "סַמִירַת");
        NIKUD_WORDS.put("חלימת", "חַלִימַת");
        NIKUD_WORDS.put("האלת", "הָאלַת");
        NIKUD_WORDS.put("אליתנין", "אַלִיתְנֵין");
        NIKUD_WORDS.put("ע׳נויתין", "עַ׳נְוִיתֵין");
        NIKUD_WORDS.put("ע׳נוואת", "עַ׳נְוָואת");
        NIKUD_WORDS.put("אלע׳נוואת", "אַלְעַ׳נְוָואת");
        NIKUD_WORDS.put("יינתהיש", "יִנְתְהִישׁ");
        NIKUD_WORDS.put("מיינתהיש", "מַיִנְתְהִישׁ");
        NIKUD_WORDS.put("עאלהווא", "עָאלְהַוָא");
        NIKUD_WORDS.put("בת׳אניה", "בַּתָ׳אנִיָה");
        NIKUD_WORDS.put("בלחכאיה", "בִּלְחִכַאיָה");
        // אחרי 53.0: גזעי ירח חסרים לניקוד תחילית+ה״א:
        // بالامان בִּלְאַמָאן, بالاخير בִּלְאַחִ׳יר,
        // بالحرية בִּלְחוּרִיה, بالاغنية בִּלְאוּעַ׳נִיה
        // (לא בַּלָאמָאן/בַּלְחוּרִיה/בַּלָאוּעַ׳נִיה).
        NIKUD_WORDS.put("אמאן", "אַמָאן");
        NIKUD_WORDS.put("אח׳יר", "אַחִ׳יר");
        NIKUD_WORDS.put("חוריה", "חוּרִיָּה");
        NIKUD_WORDS.put("אוע׳ניה", "אוּעַ׳נִיָּה");
        NIKUD_WORDS.put("דיאע", "דִיאע");
        NIKUD_WORDS.put("ללכלמה", "לִלְכִּלְמָה");
        NIKUD_WORDS.put("לזהרה", "לַזַּהְרָה");
        NIKUD_WORDS.put("בדיעת", "בַּדִיעַת");
        NIKUD_WORDS.put("אנסתינא", "אָנַסְתִּינָא");
        // 52.3: ניקוד כפי ששרים — חילה של פריד, ـائي, مثل,
        // מספרים, בניין VIII/X, ריבוי שבור, שם+ך, דואל,
        // ة+ها וגזעי שמש. ض=ד, ظ=ז.
        NIKUD_WORDS.put("חילה", "חִילָה");
        NIKUD_WORDS.put("פדאי", "פִדָאאִי");
        NIKUD_WORDS.put("ע׳נאי", "עִ׳נָאאִי");
        NIKUD_WORDS.put("אבתדאי", "אִבְתִדָאאִי");
        NIKUD_WORDS.put("אנתהאי", "אִנְתִהָאאִי");
        NIKUD_WORDS.put("אסתת׳נאי", "אִסְתִתְ׳נָאאִי");
        NIKUD_WORDS.put("ופאי", "וַפָאאִי");
        NIKUD_WORDS.put("מתל", "מִתְל");
        NIKUD_WORDS.put("מתלך", "מִתְלַךְ");
        NIKUD_WORDS.put("מתלהא", "מִתְלַהָא");
        NIKUD_WORDS.put("מתלהום", "מִתְלַהוּם");
        NIKUD_WORDS.put("מתלנא", "מִתְלַנָא");
        NIKUD_WORDS.put("מתלי", "מִתְלִי");
        NIKUD_WORDS.put("מית", "מִית");
        NIKUD_WORDS.put("ועשרין", "וַעִשְׁרִין");
        NIKUD_WORDS.put("ארבעין", "אַרְבְּעִין");
        NIKUD_WORDS.put("תמאנין", "תַמָאנִין");
        NIKUD_WORDS.put("אחתרת", "אִחְתִרְת");
        NIKUD_WORDS.put("איבתסמת", "אִבְתַסַמְת");
        NIKUD_WORDS.put("אנתקית", "אִנְתַקֵית");
        NIKUD_WORDS.put("אילתקית", "אִלְתַקֵית");
        NIKUD_WORDS.put("אשתהית", "אִשְׁתַהֵית");
        NIKUD_WORDS.put("חכי", "חִכִי");
        NIKUD_WORDS.put("משי", "מִשִי");
        NIKUD_WORDS.put("בכי", "בִּכִי");
        NIKUD_WORDS.put("ג׳רי", "גִ׳רִי");
        NIKUD_WORDS.put("סרי", "סִרִי");
        NIKUD_WORDS.put("דרי", "דִרִי");
        NIKUD_WORDS.put("אבואב", "אַבְוָאב");
        NIKUD_WORDS.put("וג׳וה", "וֻג׳וּה");
        NIKUD_WORDS.put("ודיאן", "וִדְיָאן");
        NIKUD_WORDS.put("ורוד", "וֻרוּד");
        NIKUD_WORDS.put("בחור", "בֻּחוּר");
        NIKUD_WORDS.put("ג׳באל", "גִ׳בָּאל");
        NIKUD_WORDS.put("ליאלי", "לַיָאלִי");
        NIKUD_WORDS.put("וג׳הך", "וַגְ׳הַךְ");
        NIKUD_WORDS.put("דרבך", "דַּרְבַּךְ");
        NIKUD_WORDS.put("נג׳מך", "נַגְ׳מַךְ");
        NIKUD_WORDS.put("צבחך", "צֻבְחַךְ");
        NIKUD_WORDS.put("ענברך", "עַנְבַּרַךְ");
        NIKUD_WORDS.put("קהותך", "קַהְוִתַךְ");
        NIKUD_WORDS.put("ח׳בזך", "חֻ׳בְּזַךְ");
        NIKUD_WORDS.put("מלחך", "מִלְחַךְ");
        NIKUD_WORDS.put("עסלך", "עַסַלַךְ");
        NIKUD_WORDS.put("עשקך", "עִשְׁקַךְ");
        NIKUD_WORDS.put("שערך", "שַׁעְרַךְ");
        NIKUD_WORDS.put("צותך", "צוֹטַךְ");
        NIKUD_WORDS.put("באבך", "בָּאבַּךְ");
        NIKUD_WORDS.put("ואדיך", "וָאדִיךְ");
        NIKUD_WORDS.put("עאמין", "עָאמֵין");
        NIKUD_WORDS.put("זהרתהא", "זַהְרִתְהָא");
        NIKUD_WORDS.put("פרחתהא", "פַרְחִתְהָא");
        NIKUD_WORDS.put("דמעתהא", "דַמְעִתְהָא");
        NIKUD_WORDS.put("אזהר", "אַזַּהַר");
        NIKUD_WORDS.put("אזלף", "אַזַּלַף");
        NIKUD_WORDS.put("אזעל", "אַזַּעַל");
        NIKUD_WORDS.put("אזית", "אַזַּיְת");
        NIKUD_WORDS.put("אזואג׳", "אַזַּוָאג׳");
        NIKUD_WORDS.put("אדח׳אן", "אַדֻּחָ׳אן");
        NIKUD_WORDS.put("אניל", "אַנִּיל");
        NIKUD_WORDS.put("אנאר", "אַנָּאר");
        NIKUD_WORDS.put("אנום", "אַנַּוְם");
        NIKUD_WORDS.put("ארב", "אַרַּבּ");
        NIKUD_WORDS.put("ארזק", "אַרִּזְק");
        NIKUD_WORDS.put("אראס", "אַרָּאס");
        NIKUD_WORDS.put("ארמל", "אַרַּמְל");
        NIKUD_WORDS.put("ארקץ", "אַרַּקְץ");
        // 52.2: ניקוד ציווי/המתנה בלי דגש מדומה
        NIKUD_WORDS.put("בוס", "בּוּס");
        NIKUD_WORDS.put("בוסו", "בּוּסוּ");
        NIKUD_WORDS.put("טול", "טוּל");
        NIKUD_WORDS.put("טולו", "טוּלוּ");
        NIKUD_WORDS.put("איסתנונא", "אִיסְתַנּוּנָא");
        NIKUD_WORDS.put("איסתנו", "אִיסְתַנּוּ");
        NIKUD_WORDS.put("איסתנאה", "אִיסְתַנָּאה");
        NIKUD_WORDS.put("איסתנאהא", "אִיסְתַנָּאהָא");
        NIKUD_WORDS.put("מושתאקלך", "מוּשְׁתָאקְלַךְ");
        NIKUD_WORDS.put("היאמך", "הֻיָאמַךְ");
        
        // 50.3: ניקוד צורות שכיחות, בלי דגש מדומה
        
        NIKUD_WORDS.put("וחייאת","וַחַיָּאת");
        NIKUD_WORDS.put("מבקאש","מַבְקָאש");
        NIKUD_WORDS.put("מחדיש","מַחַדִּישׁ");
        NIKUD_WORDS.put("מפדלש","מַפְדִּלְשׁ");
        NIKUD_WORDS.put("זייך","זַיָּךְ"); NIKUD_WORDS.put("זיי","זַיִּי");
        NIKUD_WORDS.put("זייהא","זַיָּהָא"); NIKUD_WORDS.put("זיינא","זַיָּנָא");
        // 56.8: زي/إزي + כינוי כפי ששרים, בלי חיריק/
        // דגש־שמש מדומה (זַיּוּ לא זַיִּיָה, אִיזַיָּהָא
        // לא אַזִּיהַא)
        NIKUD_WORDS.put("זייכי","זַיִּיכִי");
        NIKUD_WORDS.put("זייכום","זַיָּכוּם");
        NIKUD_WORDS.put("זייכו","זַיָּכוּ");
        NIKUD_WORDS.put("זייכון","זַיָּכוּן");
        NIKUD_WORDS.put("זייהום","זַיּוּהוּם");
        NIKUD_WORDS.put("זייהון","זַיּוּהוּן");
        NIKUD_WORDS.put("זייהומא","זַיִּיהוּמָא");
        NIKUD_WORDS.put("זייכומא","זַיִּיכוּמָא");
        NIKUD_WORDS.put("איזייכי","אִיזַיִּיכִי");
        NIKUD_WORDS.put("איזיו","אִיזַיּוּ");
        NIKUD_WORDS.put("איזייהא","אִיזַיָּהָא");
        NIKUD_WORDS.put("איזיינא","אִיזַיָּנָא");
        NIKUD_WORDS.put("איזייכום","אִיזַיָּכוּם");
        NIKUD_WORDS.put("איזייכו","אִיזַיָּכוּ");
        NIKUD_WORDS.put("איזייכון","אִיזַיָּכוּן");
        NIKUD_WORDS.put("איזייהום","אִיזַיּוּהוּם");
        NIKUD_WORDS.put("איזייהון","אִיזַיּוּהוּן");
        NIKUD_WORDS.put("איזייהומא","אִיזַיִּיהוּמָא");
        NIKUD_WORDS.put("איזייכומא","אִיזַיִּיכוּמָא");
        NIKUD_WORDS.put("כאם","כַּאם"); NIKUD_WORDS.put("הינה","הִינָה");
        NIKUD_WORDS.put("הינאך","הִינָאךְ"); NIKUD_WORDS.put("ברא","בַּרָּה");
        NIKUD_WORDS.put("ג׳ווא","גֻּוָּה");
        NIKUD_WORDS.put("ביחיבוך","בִּיחִבּוּךְ");
        NIKUD_WORDS.put("ביכתיבו","בִּיכְתִבוּ");
        NIKUD_WORDS.put("בנכתיב","בְּנִכְתִב");
        NIKUD_WORDS.put("ביכתיבולך","בִּיכְתִבוּלַךְ");
        NIKUD_WORDS.put("בתחיביה","בִּתְחִיבִּיה");
        NIKUD_WORDS.put("כתבתילך","כַּתַבְתִלַךְ");
        NIKUD_WORDS.put("ע׳ניתילך","עַ׳נִּיתִלַךְ");
        NIKUD_WORDS.put("קולתילו","קוּלְתִלוּ");
        NIKUD_WORDS.put("עמלתילו","עַמַלְתִלוּ");
        NIKUD_WORDS.put("כתבתלו","כַּתַבְתִלוּ");
        NIKUD_WORDS.put("עמלתלך","עַמַלְתִלַךְ");
        NIKUD_WORDS.put("איסטע׳נה","אִסְתַעְ׳נָה");
        NIKUD_WORDS.put("איסטחמל","אִסְתַחְמִל");
        NIKUD_WORDS.put("איתכלמת","אִתְכַּלַּמְת");
        NIKUD_WORDS.put("איתמנה","אִתְמַנָּה");
        NIKUD_WORDS.put("איפתכרתך","אִפְתַכַרְתַךְ");
        NIKUD_WORDS.put("איסטניתך","אִסְתַנֵּיתַךְ");
        NIKUD_WORDS.put("ביפתיכר","בִּיפְתִכִר");
        NIKUD_WORDS.put("אינסה","אִנְסָה"); NIKUD_WORDS.put("אימשו","אִמְשׁוּ");
        NIKUD_WORDS.put("אוקעוד","אֻקְעֻד"); NIKUD_WORDS.put("ארג׳ע","אִרְגַ׳ע");
        NIKUD_WORDS.put("אסמעו","אִסְמַעוּ");
        NIKUD_WORDS.put("אחסן","אַחְסַן"); NIKUD_WORDS.put("אקרב","אַקְרַב");
        // 54.7: أفعل צבע/עדיפות — שווא על העיצור השני,
        // בלי דגש־שמש מדומה ובלי תנועה עליו
        NIKUD_WORDS.put("אחמר", "אַחְמַר");
        NIKUD_WORDS.put("אח׳דר", "אַחְ׳דַר");
        NIKUD_WORDS.put("אזרק", "אַזְרַק");
        NIKUD_WORDS.put("אצפר", "אַצְפַר");
        NIKUD_WORDS.put("אסוד", "אַסְוַד");
        NIKUD_WORDS.put("אשקר", "אַשְׁקַר");
        NIKUD_WORDS.put("אכת׳ר", "אַכְתַ׳ר");
        NIKUD_WORDS.put("אפדל", "אַפְדַל");
        NIKUD_WORDS.put("אסהל", "אַסְהַל");
        NIKUD_WORDS.put("אצעב", "אַצְעַב");
        NIKUD_WORDS.put("אפקר", "אַפְקַר");
        NIKUD_WORDS.put("אשרף", "אַשְׁרַף");
        NIKUD_WORDS.put("אטהר", "אַטְהַר");
        NIKUD_WORDS.put("אע׳נא", "אַעְ׳נָא");
        NIKUD_WORDS.put("אעלא", "אַעְלָא");
        NIKUD_WORDS.put("אנקא", "אַנְקָא");
        NIKUD_WORDS.put("אצפא", "אַצְפָא");
        NIKUD_WORDS.put("אבקא", "אַבְקָא");
        NIKUD_WORDS.put("ארקא", "אַרְקָא");
        // 54.7: כיסא המזה + אם־קריאה בניקוד אחד
        NIKUD_WORDS.put("לקאי", "לִקָאִי");
        NIKUD_WORDS.put("הנאי", "הַנָאִי");
        NIKUD_WORDS.put("צפאי", "צַפָאִי");
        NIKUD_WORDS.put("נדאי", "נִדָאִי");
        NIKUD_WORDS.put("בהאי", "בַּהָאִי");
        NIKUD_WORDS.put("עלאי", "עַלָאִי");
        NIKUD_WORDS.put("דיאי", "דִיאִי");
        NIKUD_WORDS.put("סנאי", "סַנָאִי");
        NIKUD_WORDS.put("ת׳נאי", "תַ׳נָאִי");
        NIKUD_WORDS.put("הנאו", "הַנָאוּ");
        NIKUD_WORDS.put("דעאו", "דַעָאוּ");
        NIKUD_WORDS.put("רג׳או", "רַגָ׳אוּ");
        NIKUD_WORDS.put("יקרון", "יַקְרוֹן");
        NIKUD_WORDS.put("יבדון", "יַבְדוֹן");
        NIKUD_WORDS.put("ינשון", "יַנְשׁוֹן");
        NIKUD_WORDS.put("יג׳רון", "יַגְ׳רוֹן");
        NIKUD_WORDS.put("ילג׳ון", "יַלְגָ׳אוּן");
        NIKUD_WORDS.put("יהדון", "יַהְדוֹן");
        NIKUD_WORDS.put("יברון", "יַבְרוֹן");
        // 54.8: ניקוד פיוטים בלי דגש מדומה — שמות/מקומות,
        // أفعل/فعلاء/أفعلاء, המזה בציווי/تأـ, תנוין, ציווי
        // רבים+כינוי. ض=ד, ظ=ז בכל מקום.
        NIKUD_WORDS.put("אסיוט", "אַסְיוּט");
        NIKUD_WORDS.put("אסואן", "אַסְוָאן");
        NIKUD_WORDS.put("אדלב", "אִדְלִב");
        NIKUD_WORDS.put("ארביד", "אִרְבִיד");
        NIKUD_WORDS.put("אריחא", "אַרִיחָא");
        NIKUD_WORDS.put("פהד", "פַהְד");
        NIKUD_WORDS.put("אציל", "אַצִיל");
        NIKUD_WORDS.put("סייף", "סַיְף");
        NIKUD_WORDS.put("מעין", "מֻעִין");
        NIKUD_WORDS.put("עיאש", "עַיָּאש");
        NIKUD_WORDS.put("חדאד", "חַדָּאד");
        NIKUD_WORDS.put("אקצר", "אַקְצַר");
        NIKUD_WORDS.put("אשג׳ע", "אַשְׁגַ׳ע");
        NIKUD_WORDS.put("את׳קל", "אַתְ׳קַל");
        NIKUD_WORDS.put("אזרף", "אַזְרַף");
        NIKUD_WORDS.put("אח׳ף", "אַחַ׳ףּ");
        NIKUD_WORDS.put("אשד", "אַשַׁדּ");
        NIKUD_WORDS.put("אחר", "אַחַרּ");
        NIKUD_WORDS.put("אברד", "אַבְרַד");
        NIKUD_WORDS.put("אדפא", "אַדְפַא");
        NIKUD_WORDS.put("אהדא", "אַהְדַא");
        NIKUD_WORDS.put("צפרא", "צַפְרָא");
        NIKUD_WORDS.put("זרקא", "זַרְקָא");
        NIKUD_WORDS.put("חסנא", "חַסְנָא");
        NIKUD_WORDS.put("שקרא", "שַׁקְרָא");
        NIKUD_WORDS.put("סמרא", "סַמְרָא");
        NIKUD_WORDS.put("עד׳רא", "עַדְ׳רָא");
        NIKUD_WORDS.put("עמיא", "עַמְיָא");
        NIKUD_WORDS.put("ערג׳א", "עַרְגָ׳א");
        NIKUD_WORDS.put("וזרא", "וֻזַרָא");
        NIKUD_WORDS.put("פקרא", "פֻקַרָא");
        NIKUD_WORDS.put("עלמא", "עֻלַמָא");
        NIKUD_WORDS.put("חכמא", "חֻכַמָא");
        NIKUD_WORDS.put("אנביא", "אַנְבִיָא");
        NIKUD_WORDS.put("אטבא", "אַטִבָּא");
        NIKUD_WORDS.put("איקרא", "אִקְרַא");
        NIKUD_WORDS.put("איבדא", "אִבְדַא");
        NIKUD_WORDS.put("אימלא", "אִמְלַא");
        NIKUD_WORDS.put("איהדא", "אִהְדַא");
        NIKUD_WORDS.put("איטמאין", "אִטְמַאִן");
        NIKUD_WORDS.put("תאמל", "תַאַמַּל");
        NIKUD_WORDS.put("תאלם", "תַאַלַּם");
        NIKUD_WORDS.put("תאת׳ר", "תַאַתַּ׳ר");
        NIKUD_WORDS.put("תאח׳ר", "תַאַחַּ׳ר");
        NIKUD_WORDS.put("תאכד", "תַאַכַּד");
        NIKUD_WORDS.put("אוולן", "אַוַּלַן");
        NIKUD_WORDS.put("אידן", "אַיְדַן");
        NIKUD_WORDS.put("שופוה", "שׁוּפוּה");
        NIKUD_WORDS.put("שופוהא", "שׁוּפוּהָא");
        NIKUD_WORDS.put("אסמעוה", "אִסְמַעוּה");
        NIKUD_WORDS.put("אסמעוהא", "אִסְמַעוּהָא");
        NIKUD_WORDS.put("כלמוה", "כַּלִּמוּה");
        NIKUD_WORDS.put("כלמוהא", "כַּלִּמוּהָא");
        NIKUD_WORDS.put("אבעד","אַבְעַד"); NIKUD_WORDS.put("אטוול","אַטְוַל");
        NIKUD_WORDS.put("אע׳לא","אַעְ׳לַא"); NIKUD_WORDS.put("אג׳מל","אַגְ׳מַל");
        NIKUD_WORDS.put("ד׳כריאתי","דִ׳כְרַיַאתִי");
        NIKUD_WORDS.put("חכאיאתנא","חִכַאיַאתְנָא");
        NIKUD_WORDS.put("עאשקין","עַאשְׁקִין");
        NIKUD_WORDS.put("חילווין","חִלְוִין");
        NIKUD_WORDS.put("ע׳אלין","עַ׳אלִין");
        NIKUD_WORDS.put("בלהג׳ר","בִּלְהַגְ׳ר");
        NIKUD_WORDS.put("בלפרח","בִּלְפַרַח");
        NIKUD_WORDS.put("מכתבתש","מַכְתַבְתִּש"); NIKUD_WORDS.put("מחביתש","מַחַבֵּיתִש");
        NIKUD_WORDS.put("מאקדרש","מַאקְדַרְש"); NIKUD_WORDS.put("היירוח","הַיְרוּח");
        NIKUD_WORDS.put("הייחיב","הַיְחִיבּ"); NIKUD_WORDS.put("הייכון","הַיְכּוּן");
        NIKUD_WORDS.put("הייע׳ני","הַיְעַ׳נִּי"); NIKUD_WORDS.put("התחיב","הַתְחִיבּ");
        NIKUD_WORDS.put("הנחיב","הַנְחִיבּ"); NIKUD_WORDS.put("שופת","שֻׁפְת");
        NIKUD_WORDS.put("קולת","קֻלְת"); NIKUD_WORDS.put("כונת","כֻּנְת");
        NIKUD_WORDS.put("רוחת","רֻחְת"); NIKUD_WORDS.put("עריפת","עִרִפְת");
        NIKUD_WORDS.put("סמיעת","סִמִעְת"); NIKUD_WORDS.put("כתבת","כַּתַבְת");
        NIKUD_WORDS.put("צירת","צִרְת"); NIKUD_WORDS.put("כונא","כֻּנָּא");
        NIKUD_WORDS.put("נסינא","נִסִינָא"); NIKUD_WORDS.put("ביכתיב","בִּיכְתֵב");
        NIKUD_WORDS.put("ביסמע","בִּיסְמַע"); NIKUD_WORDS.put("בינסא","בִּינְסָא");
        NIKUD_WORDS.put("ביתכלם","בִּיתְכַלֵּם"); NIKUD_WORDS.put("בידחק","בִּידְחַך");
        NIKUD_WORDS.put("ביבכי","בִּיבְכִי"); NIKUD_WORDS.put("בתע׳ני","בְּתַעַ׳נִּי");
        NIKUD_WORDS.put("ארבעה","אַרְבַּעָה"); NIKUD_WORDS.put("אתנין","אִתְנֵין");
        NIKUD_WORDS.put("תלאתה","תַלַאתָה"); NIKUD_WORDS.put("סיתה","סִתַּה");
        NIKUD_WORDS.put("עשרה","עַשַׁרָה"); NIKUD_WORDS.put("מיה","מִיָּה");
        NIKUD_WORDS.put("ואחד","וַאחֵד"); NIKUD_WORDS.put("אלאחד","אַלְאַחַד");
        NIKUD_WORDS.put("אלח׳מיס","אַלְחַ׳מִיס"); NIKUD_WORDS.put("אלג׳ומעה","אַלְגֻּמְעָה");
        NIKUD_WORDS.put("אינהארדה","אִנַּהַארְדָה"); NIKUD_WORDS.put("אימתא","אִמְתָא");
        NIKUD_WORDS.put("בדהון","בִּדְּהוּן"); NIKUD_WORDS.put("בידון","בִּדוּן");
        NIKUD_WORDS.put("איליה","אִלֵיה"); NIKUD_WORDS.put("איליהא","אִלֵיהָא");
        NIKUD_WORDS.put("פיכי","פִיכִי"); NIKUD_WORDS.put("פיכום","פִיכוּם");
        NIKUD_WORDS.put("מינא","מִנָּא"); NIKUD_WORDS.put("מעאנא","מַעָאנָא");
        NIKUD_WORDS.put("שינו","שִׁנוּ"); NIKUD_WORDS.put("שווקת","שְׁוַקְת");
        NIKUD_WORDS.put("הסה","הַסַה"); NIKUD_WORDS.put("בד׳הב","בִּדַּ׳הַב"); NIKUD_WORDS.put("אילחין","אִלְחִין");
        NIKUD_WORDS.put("חלוה","חִלְוָה"); NIKUD_WORDS.put("בינת","בִּנְת");
        NIKUD_WORDS.put("ולאד","וִלָאד"); NIKUD_WORDS.put("חוזן","חֻזְן");
        NIKUD_WORDS.put("טוויל","טַוִיל"); NIKUD_WORDS.put("זאלם","זַאלֵם");
        NIKUD_WORDS.put("חאדר","חַאדֵר"); NIKUD_WORDS.put("מרד","מַרַד");
        NIKUD_WORDS.put("קאדר","קַאדֵר"); NIKUD_WORDS.put("עאיז","עַאיֵז");
        NIKUD_WORDS.put("תחיה","תַחִיָּה"); NIKUD_WORDS.put("כריוכא","כַּרְיוֹכָא");
        NIKUD_WORDS.put("מסאבני","מַסַאבְנִי");
        NIKUD_WORDS.put("מרסיל","מַרְסִיל"); NIKUD_WORDS.put("מדחת","מִדְחַת");
        NIKUD_WORDS.put("היירג׳ע","הַיְרְגַ׳ע"); 
        NIKUD_WORDS.put("די", "דִי");
        // 49.5: עבר ـيت ויחס+כינוי ـيا כפי ששרים
        NIKUD_WORDS.put("חבית", "חַבֵּית");
        NIKUD_WORDS.put("ע׳נית", "עַ׳נֵּית");
        NIKUD_WORDS.put("חכית", "חַכֵּית");
        NIKUD_WORDS.put("בכית", "בַּכֵּית");
        NIKUD_WORDS.put("חבינא", "חַבֵּינָא");
        NIKUD_WORDS.put("ליא", "לַיָּא");
        NIKUD_WORDS.put("פיא", "פַיָּא");
        NIKUD_WORDS.put("מעאיא", "מַעָאיָא");
        NIKUD_WORDS.put("וראיא", "וַרָאיָא");
        NIKUD_WORDS.put("ג׳ואיא", "גֻ׳וָאיָא");
        NIKUD_WORDS.put("ליהא", "לִיהָא");
        NIKUD_WORDS.put("לינא", "לִינָא");
        NIKUD_WORDS.put("זל", "זִל");
        NIKUD_WORDS.put("דחכת", "דַחְכַּת");
        NIKUD_WORDS.put("זלמני", "זַלַמְנִי");
        NIKUD_WORDS.put("מאדבא", "מָאדַבָא");
        NIKUD_WORDS.put("אינתה", "אִינְתָה");
        NIKUD_WORDS.put("אנתה", "אִנְתָה");
        NIKUD_WORDS.put("עומרי", "עוּמְרִי");
        NIKUD_WORDS.put("אשוק", "אַשַּׁוֹק");
        NIKUD_WORDS.put("אלבעד", "אַלְבֻּעְד");
        
        NIKUD_WORDS.put("חביבי", "חַבִּיבִי");
        
        NIKUD_WORDS.put("לילי", "לֵילִי");
        NIKUD_WORDS.put("עיני", "עֵינִי");
        
        NIKUD_WORDS.put("נסם", "נַסַּם");
        NIKUD_WORDS.put("עלינא", "עַלֵינָא");
        NIKUD_WORDS.put("פיירוז", "פַיְרוּז");
        NIKUD_WORDS.put("אום", "אוּם");
        NIKUD_WORDS.put("כולתום", "כֻּלְתּוּם");
        
        NIKUD_WORDS.put("עליכום", "עַלֵיכוּם");
        NIKUD_WORDS.put("אינשאללה", "אִינְשָׁאלְלָה");
        NIKUD_WORDS.put("רג׳עוני", "רַגַּעוּנִי");
        NIKUD_WORDS.put("רגעוני", "רַגַּעוּנִי");
        NIKUD_WORDS.put("גמילה", "גַמִילָה");
        NIKUD_WORDS.put("גמאלו", "גַמָאלוּ");
        NIKUD_WORDS.put("גלסת", "גַלַסְת");
        NIKUD_WORDS.put("פנגאני", "פִנְגָאנִי");
        NIKUD_WORDS.put("חביבתי", "חַבִּיבְתִי");
        NIKUD_WORDS.put("חייאתי", "חַיָּאתִי");
        
        NIKUD_WORDS.put("איחנא", "אִחְנָא");
        NIKUD_WORDS.put("אינתו", "אִנְתוּ");
        
        
        NIKUD_WORDS.put("קל בו".replace(" ", ""), "קַלְבּוּ");
        
        NIKUD_WORDS.put("חובהום", "חוּבֻּהוּם");
        NIKUD_WORDS.put("חובנא", "חוּבְּנָא");
        NIKUD_WORDS.put("זילו", "זִלּוּ");
        NIKUD_WORDS.put("אטלאלו", "אַטְלָאלוּ");
        NIKUD_WORDS.put("וודך", "וּדַּךְ");
        NIKUD_WORDS.put("מדרסתון", "מַדְרַסַתּוּן");
        NIKUD_WORDS.put("זלם", "זַלְם");
        NIKUD_WORDS.put("כתבו", "כַּתַבוּ");
        NIKUD_WORDS.put("אזולם", "אַזּוּלַם");
        NIKUD_WORDS.put("אזיל", "אַזִּיל");
        NIKUD_WORDS.put("אנגום", "אַנֻּגוּם");
        NIKUD_WORDS.put("אנג׳ום", "אַנֻּג׳וּם");
        NIKUD_WORDS.put("ארגל", "אַרַּגֶל");
        NIKUD_WORDS.put("ארג׳ל", "אַרַּגֻ׳ל");
        
        NIKUD_WORDS.put("לשמס", "לִשַּׁמְס");
        NIKUD_WORDS.put("עיניך", "עֵינֵיךְ");
        NIKUD_WORDS.put("לאיאמי", "לְאַיָּאמִי");
        NIKUD_WORDS.put("איללי", "אִלִּי");
        NIKUD_WORDS.put("ראחו", "רָאחוּ");
        NIKUD_WORDS.put("מדרסת", "מַדְרַסַת");
        NIKUD_WORDS.put("אלקמר", "אַלְקַמַר");
        NIKUD_WORDS.put("אלאטרש", "אַלְאַטְרַש");
        NIKUD_WORDS.put("אלחלים", "אַלְחַלִים");
        NIKUD_WORDS.put("חובך", "חוּבַּךְ");
        NIKUD_WORDS.put("זלך", "זִלַּך");
        NIKUD_WORDS.put("אדנא", "אַדְנָא");
        NIKUD_WORDS.put("מנהא", "מִנְהָא");
        
        NIKUD_WORDS.put("אנזלמנא", "אַנְזַלַמְנָא");
        
        NIKUD_WORDS.put("ימשי", "יִמְשִׁי");
        NIKUD_WORDS.put("עליהא", "עַלֵיהָא");
        NIKUD_WORDS.put("כדה", "כִּדָה");
        NIKUD_WORDS.put("ליסה", "לִסָּה");
        NIKUD_WORDS.put("אווִי", "אַוִי");
        NIKUD_WORDS.put("אוו", "אַוִי");
        
        NIKUD_WORDS.put("דילוואקתי", "דִלְוַקְתִי");
        
        NIKUD_WORDS.put("חובו", "חוּבּוּ");
        
        
        
        NIKUD_WORDS.put("וג׳ע", "וַגַ׳ע");
        
        
        NIKUD_WORDS.put("ולקלוב", "וַלְקוּלוּב");
        NIKUD_WORDS.put("בלקלוב", "בַּלְקוּלוּב");
        NIKUD_WORDS.put("ולח׳וף", "וַלְח׳וּף");
        NIKUD_WORDS.put("ולליאלי", "וַלְלַיָאלִי");
        NIKUD_WORDS.put("בלליאלי", "בִּלְלַיָאלִי");
        NIKUD_WORDS.put("ג׳רח", "גַ׳רְח");
        NIKUD_WORDS.put("מטר", "מַטַר");
        NIKUD_WORDS.put("אחלאם", "אַחְלָאם");
        NIKUD_WORDS.put("אשעאר", "אַשְׁעָאר");
        NIKUD_WORDS.put("אפכאר", "אַפְכָאר");
        NIKUD_WORDS.put("אקמאר", "אַקְמָאר");
        
        NIKUD_WORDS.put("אחבאב", "אַחְבָאב");
        NIKUD_WORDS.put("אע׳אני", "אַעַ׳אנִי");
        NIKUD_WORDS.put("כלימאת", "כַּלִמָאת"); NIKUD_WORDS.put("ג׳רוחי", "גְּרוּחִי");
        NIKUD_WORDS.put("ח׳טוואת", "חֻ׳טְוָאת");
        
        NIKUD_WORDS.put("בנסא", "בַּנְסַא");
        NIKUD_WORDS.put("איליא", "אִילַיָּא");
        NIKUD_WORDS.put("ודי", "וִדִּי");
                NIKUD_WORDS.put("קבלו", "קַבְּלוּ");
        NIKUD_WORDS.put("נחוו", "נַחְווּ");
        NIKUD_WORDS.put("יבקא", "יִבְקַא");
        NIKUD_WORDS.put("ינסא", "יִנְסַא");
        NIKUD_WORDS.put("יחכי", "יִחְכִּי");
        NIKUD_WORDS.put("יסתנא", "יִסְתַנַּא");
        NIKUD_WORDS.put("יתכלם", "יִתְכַּלֵּם");
        NIKUD_WORDS.put("איסמע", "אִסְמַע");
        NIKUD_WORDS.put("אימשי", "אִמְשִׁי");
        NIKUD_WORDS.put("איצבור", "אִצְבּוּר");
        NIKUD_WORDS.put("קולתלך", "קוּלְתִלַךְ");
        NIKUD_WORDS.put("עשקתך", "עַשַׁקְתַךְ");
        NIKUD_WORDS.put("יע׳ני", "יִעַ׳נִּי");
        NIKUD_WORDS.put("לטיור", "לִטְּיוּר");
        NIKUD_WORDS.put("לזוהור", "לִזּוּהוּר");
        NIKUD_WORDS.put("ולהוואן", "וַלְהַוָאן");
        NIKUD_WORDS.put("אה", "אָה");
        NIKUD_WORDS.put("חובי", "חוּבִּי");
        NIKUD_WORDS.put("איזאי", "אִזָּאי");
        NIKUD_WORDS.put("אלגמילה", "אַלְגַמִילָה");
        NIKUD_WORDS.put("תנוור", "תִּנַוַּר");
        
        
        NIKUD_WORDS.put("אלמדינה", "אַלְמַדִינָה");
        // ניקוד גנרי לא מנחש רע: צורות ידועות במדויק
        
        NIKUD_WORDS.put("סלאם", "סַלַאם");
        NIKUD_WORDS.put("אוול", "אַוְוַל");
        NIKUD_WORDS.put("אנור", "אַנּוּר");
        NIKUD_WORDS.put("ארחמאן", "אַרַּחְמַאן");
        NIKUD_WORDS.put("מוחמד", "מוּחַמַּד");
        NIKUD_WORDS.put("כתאבן", "כִּתַאבַן");
        NIKUD_WORDS.put("סלאמן", "סַלַאמַן");
        NIKUD_WORDS.put("כתאבון", "כִּתַאבוּן");
        NIKUD_WORDS.put("סלאמון", "סַלַאמוּן");
        NIKUD_WORDS.put("שי", "שִי");
        NIKUD_WORDS.put("דאו", "דָּאו");
        NIKUD_WORDS.put("ימכן", "יִמְכִּן");
        NIKUD_WORDS.put("צרחן", "צַרְחַן");
        NIKUD_WORDS.put("אילתקינא", "אִילְתַקֵינָא");
        NIKUD_WORDS.put("וג׳ראחו", "וַגְ׳רָאחוּ");
        NIKUD_WORDS.put("איני", "אִנִּי");
        NIKUD_WORDS.put("אלע׳ראם", "אַלְעְ׳רָאם");
        NIKUD_WORDS.put("אלע׳צון", "אַלְעְ׳צוּן");
        NIKUD_WORDS.put("רדא", "רִדָא");
        NIKUD_WORDS.put("ח׳וד", "ח׳וּד");
        NIKUD_WORDS.put("קאזם", "קָאזִם");
        NIKUD_WORDS.put("אסאהר", "אַסָּאהִר");
        NIKUD_WORDS.put("אסונבאטי", "אַסּוּנְבָּאטִי");
        NIKUD_WORDS.put("ארומי", "אַרּוּמִי");
        NIKUD_WORDS.put("אצע׳ירה", "אַצַּעִ׳ירָה");
        NIKUD_WORDS.put("כארם", "כָּארִם");
        NIKUD_WORDS.put("אהואך", "אַהְוָאך");
        NIKUD_WORDS.put("אנאס", "אַנַּאס");
        NIKUD_WORDS.put("מעאך", "מַעָאך");
        NIKUD_WORDS.put("אסלטאן", "אַסֻּלְטָאן");
        NIKUD_WORDS.put("שרבא", "שַׁרְבָא");
        NIKUD_WORDS.put("חמראא", "חַמְרָאא");
        NIKUD_WORDS.put("חכאית", "חִכַאיִת");
        
        NIKUD_WORDS.put("סלאמת", "סַלַאמַת");
        NIKUD_WORDS.put("אלקדר", "אַלְקַדַר");
        NIKUD_WORDS.put("מדרסה", "מַדְרַסָה");
        NIKUD_WORDS.put("אנזיפה", "אַנַּזִיפָה");
        // מילים שכיחות: ניקוד מדויק, לא ניחוש שוואים
        NIKUD_WORDS.put("אלכתאב", "אַלְכִּתַאב");
        NIKUD_WORDS.put("מכתבה", "מַכְתַּבָה");
        NIKUD_WORDS.put("מחבה", "מַחַבָּה");
        NIKUD_WORDS.put("כתאבה", "כִּתַאבָה");
        NIKUD_WORDS.put("ליילה", "לַיְלָה");
        NIKUD_WORDS.put("לילה", "לַיְלָה");
        NIKUD_WORDS.put("מן", "מִן");
        NIKUD_WORDS.put("עליך", "עַלֵיךְ");
        NIKUD_WORDS.put("פי", "פִי");
        NIKUD_WORDS.put("חוב", "חוּבּ");
        NIKUD_WORDS.put("קלב", "קַלְבּ");
        NIKUD_WORDS.put("אלהמסה", "אַלְהַמְסָה");
        NIKUD_WORDS.put("לללה", "לִלָּה");
        NIKUD_WORDS.put("ביללה", "בִּלָּה");
        // גזעים להרכבת סמיכות/כינוי/תחילית בלי ניחוש שוואים
        NIKUD_WORDS.put("איאם", "אַיָּאם");
        NIKUD_WORDS.put("צורה", "צוּרָה");
        NIKUD_WORDS.put("כלמה", "כִּלְמָה");
        NIKUD_WORDS.put("קצה", "קִצָּה");
        NIKUD_WORDS.put("כתאב", "כִּתַאב");
        NIKUD_WORDS.put("עיון", "עֻיוּן");
        NIKUD_WORDS.put("שמס", "שַׁמְס");
        NIKUD_WORDS.put("כלאם", "כַּלַאם");
        NIKUD_WORDS.put("אשמס", "אַשַּׁמְס");
        NIKUD_WORDS.put("אסלאם", "אַסַּלַאם");
        NIKUD_WORDS.put("אזרהה", "אַזַּהְרָה");
        NIKUD_WORDS.put("קווי", "קַוִּי");
        NIKUD_WORDS.put("שוויה", "שְׁוַיָּה");
        NIKUD_WORDS.put("אלאן", "אַלְאָן");
        NIKUD_WORDS.put("רוח", "רוּח");
        NIKUD_WORDS.put("חיאת", "חַיָּאת");
        NIKUD_WORDS.put("עין", "עֵין");
        NIKUD_WORDS.put("נג׳ום", "נוּג׳וּם");
        
        NIKUD_WORDS.put("רג׳ל", "רַגֶ׳ל");
        NIKUD_WORDS.put("דוניא", "דוּנְיָא");
        NIKUD_WORDS.put("זמאן", "זַמַאן");
        
        NIKUD_WORDS.put("קלוב", "קוּלוּב");
        
        
        NIKUD_WORDS.put("בדי", "בִּדִּי");
        NIKUD_WORDS.put("בדך", "בִּדַּךְ");
        NIKUD_WORDS.put("היך", "הֵיך");
        NIKUD_WORDS.put("ליה", "לֵיה");
        NIKUD_WORDS.put("אנתום", "אַנְתוּם");
        NIKUD_WORDS.put("איליסה", "אֵלִיסָה");
        NIKUD_WORDS.put("נאנאסי", "נַאנְסִי");
        NIKUD_WORDS.put("סואל", "סוּאָל");
        NIKUD_WORDS.put("מונא", "מוּנָא");
        NIKUD_WORDS.put("הודא", "הוּדָא");
        NIKUD_WORDS.put("אוי", "אַוִי");
        NIKUD_WORDS.put("אדוניא", "אַדֻּנְיָא");
        
        NIKUD_WORDS.put("אלג׳מילה", "אַלְגַ׳מִילָה");
        // גזעים/צורות שניקוד גנרי שובר: חביב+כינוי, שם+כינוי בלי
        // דגש־שמש מדומה, אסמהאן/אצאלה/אנע׳אם, בדאיה/נהאיה/פרחה
        NIKUD_WORDS.put("חביב", "חַבִּיב");
        NIKUD_WORDS.put("אסמך", "אַסַּמַךְ");
        // ניקוד פיוטים לצורות המתוקנות: مالوش מַלוּשׁ, إنَّ אִנָּא,
        // ביתנא/קצתנא שם+نا, بيحبونا בִּיחִיבּוּנָא, وكالليل.
        NIKUD_WORDS.put("מאלוש", "מַלוּשׁ");
        NIKUD_WORDS.put("אינא", "אִנָּא");
        NIKUD_WORDS.put("ביתנא", "בֵּיתְנָא");
        NIKUD_WORDS.put("וקתנא", "וַקְתְּנָא");
        NIKUD_WORDS.put("קצתנא", "קִצַּתְנָא");
        NIKUD_WORDS.put("סאעתנא", "סַאעְתְּנָא");
        NIKUD_WORDS.put("סנתנא", "סַנְתְּנָא");
        NIKUD_WORDS.put("ורדתנא", "וַרְדְתְּנָא");
        NIKUD_WORDS.put("דניתנא", "דַּנִיתְנָא");
        NIKUD_WORDS.put("אע׳ניתנא", "אַעַ׳נִיתְנָא");
        NIKUD_WORDS.put("ביחיבו", "בִּיחִיבּוּ");
        NIKUD_WORDS.put("ביחיבונא", "בִּיחִיבּוּנָא");
        NIKUD_WORDS.put("ביכלימו", "בִּיכַלִּימוּ");
        NIKUD_WORDS.put("ביכלימונא", "בִּיכַלִּימוּנָא");
        NIKUD_WORDS.put("ביפתיכרו", "בִּיפְתִיכְרוּ");
        NIKUD_WORDS.put("וכלליל", "וַכַּלְלֵיל");
        NIKUD_WORDS.put("רחמת", "רַחְמַת");
        NIKUD_WORDS.put("אצאברין", "אַצָּאבִרִין");
        NIKUD_WORDS.put("רסול", "רַסוּל");
        NIKUD_WORDS.put("סלם", "סַלַּם");
        NIKUD_WORDS.put("אסמי", "אִסְמִי");
        NIKUD_WORDS.put("אסמהא", "אִסְמַהָא");
        NIKUD_WORDS.put("איסמך", "אִסְמַךְ");
        NIKUD_WORDS.put("איסמי", "אִסְמִי");
        NIKUD_WORDS.put("איסמהא", "אִסְמַהָא");
        NIKUD_WORDS.put("אשופך", "אַשׁוּפְך");
        NIKUD_WORDS.put("אסתנא", "אִסְתַנָּא");
        NIKUD_WORDS.put("אשתקנא", "אִשְׁתַקְנָא");
        NIKUD_WORDS.put("אנע׳אם", "אַנְעַ׳אם");
        NIKUD_WORDS.put("אסמהאן", "אַסְמַהָאן");
        NIKUD_WORDS.put("אצאלה", "אַצַאלָה");
        NIKUD_WORDS.put("בדאיה", "בִּדַאיָה");
        NIKUD_WORDS.put("נהאיה", "נִהַאיָה");
        NIKUD_WORDS.put("פרחה", "פַרְחָה");
        NIKUD_WORDS.put("חואליה", "חַוָאלֵיה");
        NIKUD_WORDS.put("מוסמנא", "מַוְסַמְנָא");
        NIKUD_WORDS.put("הואיה", "הְוָאיָה");
        NIKUD_WORDS.put("עסלאמה", "עַסְלָאמָה");
        // 48.7: בלי דגש־שמש מדומה, כינוי/סמיכות של פריד, מילים חסרות
        NIKUD_WORDS.put("אצון", "אַצוּן");
        NIKUD_WORDS.put("אנוארו", "אַנְוָארוּ");
        NIKUD_WORDS.put("אנדם", "אַנְדַם");
        NIKUD_WORDS.put("אזהאר", "אַזְהָאר");
        NIKUD_WORDS.put("אשוף", "אַשׁוּף");
        
        NIKUD_WORDS.put("סלאמתך", "סַלַאמְתַךְ");
        NIKUD_WORDS.put("אבתסאמתך", "אִבְּתִסַאמְתַךְ");
        
        NIKUD_WORDS.put("גופון", "גֻּפוּן");
        NIKUD_WORDS.put("אלגופון", "אַלְגֻּפוּן");
        NIKUD_WORDS.put("ע׳וצון", "עֻ׳צוּן");
        NIKUD_WORDS.put("אלע׳וצון", "אַלְעֻ׳צוּן");
        NIKUD_WORDS.put("פן", "פַן");
        NIKUD_WORDS.put("אלפן", "אַלְפַן");
        NIKUD_WORDS.put("בדו", "בִּדּוֹ");
        NIKUD_WORDS.put("בדהום", "בִּדְּהוּם");
        NIKUD_WORDS.put("בדכום", "בִּדְּכּוּם");
        NIKUD_WORDS.put("פאוזי", "פַוְזִי");
        NIKUD_WORDS.put("רושדי", "רוּשְׁדִי");
        NIKUD_WORDS.put("אחמד", "אַחְמַד");
        NIKUD_WORDS.put("חוסני", "חוּסְנִי");
        NIKUD_WORDS.put("וג׳ההא", "וַגְ׳הַהָא");
        NIKUD_WORDS.put("הוואהא", "הַוָאהָא");
        NIKUD_WORDS.put("זמאנא", "זַמָאנָא");
        NIKUD_WORDS.put("חנאנא", "חַנָאנָא");
        NIKUD_WORDS.put("מכאנא", "מַכָאנָא");
        NIKUD_WORDS.put("חרמאנא", "חִרְמָאנָא");
        NIKUD_WORDS.put("וחובהא", "וַחוּבֻּהָא");
        NIKUD_WORDS.put("ועומרהא", "וַעוּמְרַהָא");
        NIKUD_WORDS.put("ועיונהא", "וַעֻיוּנַהָא");
        NIKUD_WORDS.put("ביסמיללה", "בִּסְמִלְלָה");
        NIKUD_WORDS.put("היכא", "הֵיכָא");
        // 48.8: סמיכות/כינוי/דיאלקט/פריד בניקוד כפי ששרים
        NIKUD_WORDS.put("לחזה", "לַחְזָה"); 
        NIKUD_WORDS.put("דולה", "דַוְלָה"); 
        NIKUD_WORDS.put("דחקה", "דַּחְקָה"); 
        NIKUD_WORDS.put("ג׳דידה", "גְ׳דִידָה");
        NIKUD_WORDS.put("קדימה", "קַדִימָה"); 
        NIKUD_WORDS.put("קצירה", "קַצִירָה"); NIKUD_WORDS.put("עזימה", "עַזִימָה");
        NIKUD_WORDS.put("חזינה", "חַזִינָה"); NIKUD_WORDS.put("קריבה", "קַרִיבָה");
        NIKUD_WORDS.put("בעידה", "בַּעִידָה"); NIKUD_WORDS.put("בידא", "בֵּידָא");
        NIKUD_WORDS.put("חמרא", "חַמְרָא"); NIKUD_WORDS.put("לאכן", "לַאכִן");
        NIKUD_WORDS.put("ד׳אלך", "דַאלִךְ"); NIKUD_WORDS.put("קלבן", "קַלְבַּן");
        NIKUD_WORDS.put("מרחבא", "מַרְחַבָא"); NIKUD_WORDS.put("שוכרן", "שֻׁכְרַן");
        NIKUD_WORDS.put("אהלן", "אַהְלַן"); NIKUD_WORDS.put("סת", "סִת");
        NIKUD_WORDS.put("אסת", "אַסִּת"); NIKUD_WORDS.put("אימטא", "אִמְטָא");
        NIKUD_WORDS.put("בוכרה", "בּוּכְּרָה"); NIKUD_WORDS.put("אימבארח", "אִמְבַּארִח");
        NIKUD_WORDS.put("מש", "מִש"); NIKUD_WORDS.put("אווי", "אַוִּי");
        NIKUD_WORDS.put("היידא", "הַיְדָא"); NIKUD_WORDS.put("היידי", "הַיְדִי");
        NIKUD_WORDS.put("לסאתני", "לִסָּאתְנִי"); NIKUD_WORDS.put("ח׳דני", "חֻ׳דְנִי");
        NIKUD_WORDS.put("אדיני", "אִדִּינִי"); NIKUD_WORDS.put("סיבני", "סִיבְנִי");
        NIKUD_WORDS.put("כלמני", "כַּלִּמְנִי"); NIKUD_WORDS.put("עלמני", "עַלִּמְנִי");
        NIKUD_WORDS.put("רג׳עני", "רַגַּ׳עְנִי"); NIKUD_WORDS.put("ודעני", "וַדַּעְנִי");
        NIKUD_WORDS.put("עיניה", "עֵינֵיה"); NIKUD_WORDS.put("אידיה", "אִידֵיה");
        NIKUD_WORDS.put("עליה", "עַלֵיה"); NIKUD_WORDS.put("עליהום", "עַלֵיהוּם");
        NIKUD_WORDS.put("פיה", "פִיה"); 
        NIKUD_WORDS.put("מעאהא", "מַעַאהָא"); NIKUD_WORDS.put("וראהא", "וַרַאהָא");
        NIKUD_WORDS.put("צווטהא", "צַוְטַהָא"); NIKUD_WORDS.put("שערהא", "שַעְרַהָא");
        NIKUD_WORDS.put("אבתסאמי", "אִבְּתִסַאמִי");
        NIKUD_WORDS.put("אבתסאמתהא", "אִבְּתִסַאמְתַהָא");
        NIKUD_WORDS.put("כתבתהא", "כַתַבְתְּהָא"); NIKUD_WORDS.put("שופתהא", "שֻׁפְתַהָא");
        NIKUD_WORDS.put("חביתהא", "חַבֵּיתְהָא"); NIKUD_WORDS.put("יחיבהא", "יְחִיבַּהָא");
        NIKUD_WORDS.put("בינא", "בִּינָא"); NIKUD_WORDS.put("תגרי", "תִגְרִי");
        NIKUD_WORDS.put("נשרב", "נִשְׁרַב"); NIKUD_WORDS.put("בידעילך", "בִּיִדְעִילַךְ");
        NIKUD_WORDS.put("תסלם", "תִסְלַם"); 
        NIKUD_WORDS.put("אחלא", "אַחְלָא"); NIKUD_WORDS.put("פאכרהא", "פַאכִרְהָא");
        NIKUD_WORDS.put("סקיתני", "סַקֵיתְנִי"); NIKUD_WORDS.put("הלת", "הַלִּת");
        NIKUD_WORDS.put("דבל", "דִבִּל"); NIKUD_WORDS.put("פואדי", "פוּאַדִי");
        NIKUD_WORDS.put("אלאיאדי", "אַלְאַיָאדִי"); NIKUD_WORDS.put("סהאדי", "סַהָאדִי");
        NIKUD_WORDS.put("מנאמי", "מַנָאמִי"); NIKUD_WORDS.put("תתמנא", "תִתְמַנַּא");
        NIKUD_WORDS.put("נהאר", "נַהָאר"); NIKUD_WORDS.put("רביע", "רַבִיע");
        NIKUD_WORDS.put("צבאח", "צַבַאח"); NIKUD_WORDS.put("שוק", "שׁוֹק");
        NIKUD_WORDS.put("טריק", "טַרִיק"); NIKUD_WORDS.put("דנא", "דַנָא");
        NIKUD_WORDS.put("זולם", "זוּלְם"); NIKUD_WORDS.put("נור", "נוּר");
        NIKUD_WORDS.put("זהר", "זַהְר"); NIKUD_WORDS.put("טיר", "טֵיר");
        NIKUD_WORDS.put("ח׳ריף", "חַ׳רִיף"); NIKUD_WORDS.put("בדר", "בַּדְר");
        NIKUD_WORDS.put("חנאן", "חַנָאן");
        NIKUD_WORDS.put("ע׳ראם", "עַ׳רָאם");
        // 48.9: מילות שיר שכיחות בניקוד כפי ששרים
        NIKUD_WORDS.put("יום", "יוֹם"); NIKUD_WORDS.put("ליל", "לֵיל");
        NIKUD_WORDS.put("אמל", "אַמַל"); NIKUD_WORDS.put("סהר", "סַהַר");
        NIKUD_WORDS.put("חלם", "חִלְם");
        NIKUD_WORDS.put("מחבוב", "מַחְבּוּב");
        NIKUD_WORDS.put("עארף", "עָארֵף");
        NIKUD_WORDS.put("נסית", "נִסִית");
        NIKUD_WORDS.put("למין", "לַמִין");
        NIKUD_WORDS.put("שבאבך", "שַׁבָּאבַךְ");
        
        NIKUD_WORDS.put("ביחבך", "בִּיחִבַּךְ");
        NIKUD_WORDS.put("חביתך", "חַבֵּיתַךְ");
        NIKUD_WORDS.put("אסאל", "אִסְאַל");
        NIKUD_WORDS.put("אלפג׳ר", "אַלְפַגְ׳ר");
        
        NIKUD_WORDS.put("לקא", "לִקָא");
        NIKUD_WORDS.put("ח׳דרא", "חַ׳דְרָא");
        // 49.0: גזעי שמש/ירח, כינויים, שמות — בלי דגש מדומה
        NIKUD_WORDS.put("זמן", "זַמַן"); NIKUD_WORDS.put("דאבט", "דָאבְט");
        // גזעי שמש חסרים: בלי ערך מדויק התחילית ניחשה שווא
        // (بالظلام בַּזְלָאם, بالثواني בַּת׳וָאנִי). עם הגזע:
        // بالظلام בִּזַּלָאם (ظ=ז), بالثواني בִּתַּ׳וָאנִי,
        // بالثوب בִּתַּ׳וֹב, بالذوق בִּדַּ׳וֹק, بالضل בִּדַּל
        // (ض=ד), بالثمن בִּתַּ׳מַן, بالرغبة בִּרַּעְ׳בָּה,
        // بالسحر בִּסִּחְר, والغربة וַלְע׳וּרְבָּה.
        NIKUD_WORDS.put("זלאם", "זַלָאם");
        NIKUD_WORDS.put("ת׳ואני", "תַ׳וָאנִי");
        NIKUD_WORDS.put("ת׳וב", "תַ׳וֹב");
        NIKUD_WORDS.put("ת׳עלב", "תַ׳עְלַב");
        NIKUD_WORDS.put("דל", "דַל");
        NIKUD_WORDS.put("ת׳מן", "תַ׳מַן");
        NIKUD_WORDS.put("ד׳וק", "דַ׳וֹק");
        NIKUD_WORDS.put("רע׳בה", "רַעְ׳בָּה");
        NIKUD_WORDS.put("סחר", "סִחְר");
        NIKUD_WORDS.put("ע׳ורבה", "ע׳וּרְבָּה");
        NIKUD_WORDS.put("זריף", "זַרִיף"); NIKUD_WORDS.put("צבר", "צַבְר");
        NIKUD_WORDS.put("עומר", "עוּמְר"); NIKUD_WORDS.put("חייאה", "חַיָּאה");
        NIKUD_WORDS.put("חייאת", "חַיָּאת");
        NIKUD_WORDS.put("פדל", "פַדְל"); NIKUD_WORDS.put("פראק", "פִרָאק");
        NIKUD_WORDS.put("ג׳סמי", "גִ׳סְמִי");
        NIKUD_WORDS.put("מהנדס", "מֻהַנְדִס");
        NIKUD_WORDS.put("חנאוי", "חַנָּאוִי");
        NIKUD_WORDS.put("אסמר", "אַסְמַר");
        NIKUD_WORDS.put("ע׳זאלי", "עַ׳זָאלִי");
        NIKUD_WORDS.put("ורדה", "וַרְדָה");
        NIKUD_WORDS.put("אבתסאמה", "אִבְּתִסַאמָה");
        NIKUD_WORDS.put("חאג׳ה", "חַאגָ׳ה");
        NIKUD_WORDS.put("לליל", "לִלֵּיל"); NIKUD_WORDS.put("בליל", "בִּלֵּיל");
        NIKUD_WORDS.put("ואלעומר", "וַלְעוּמְר");
        NIKUD_WORDS.put("ללעומר", "לִלְעוּמְר");
        NIKUD_WORDS.put("ואלחייאה", "וַלְחַיָּאה");
        NIKUD_WORDS.put("איסמו", "אִסְמוּ");
        NIKUD_WORDS.put("וג׳הו", "וַגְ׳הוּ");
        NIKUD_WORDS.put("צותהא", "צוֹטַהָא");
        NIKUD_WORDS.put("מעהא", "מַעַהָא");
        NIKUD_WORDS.put("עיניהא", "עֵינֵיהָא");
        NIKUD_WORDS.put("כלמאתהום", "כַּלִמָאתְהוּם");
        NIKUD_WORDS.put("לוחדהום", "לְוַחְדֻהוּם");
        NIKUD_WORDS.put("לווחדי", "לְוַחְדִי");
        NIKUD_WORDS.put("אנואר", "אַנְוָאר");
        NIKUD_WORDS.put("אנזלם", "אִנְזַלַם");
        NIKUD_WORDS.put("אישתקנא", "אִשְׁתַקְנָא");
        NIKUD_WORDS.put("אלד׳י", "אַלַּדִּ׳י");
        NIKUD_WORDS.put("אלתי", "אַלַּתִי");
        NIKUD_WORDS.put("אלד׳ין", "אַלַּדִּ׳ין");
        NIKUD_WORDS.put("אללהום", "אַלָּהוּם");
        NIKUD_WORDS.put("בכיתאבו", "בִּכְתַאבוּ");
        NIKUD_WORDS.put("לכיתאבו", "לִכְתַאבוּ");
        NIKUD_WORDS.put("בחביבי", "בְּחַבִּיבִי");
        NIKUD_WORDS.put("לחביבי", "לְחַבִּיבִי");
        NIKUD_WORDS.put("בקלבי", "בְּקַלְבִּי");
        NIKUD_WORDS.put("אדייעה", "אַדַּיְעָה");
        NIKUD_WORDS.put("אנזר", "אַנַּזַר");
        NIKUD_WORDS.put("אזביה", "אַזַּבְיָה");
        NIKUD_WORDS.put("אלופא", "אַלְוַפָא");
        NIKUD_WORDS.put("ופא", "וַפָא");
        NIKUD_WORDS.put("מיאדה", "מִיאדָה");
        NIKUD_WORDS.put("מאג׳דה", "מַאגִ׳דָה");
        
        NIKUD_WORDS.put("שאדיה", "שַׁאדְיָה");
        NIKUD_WORDS.put("ווסוף", "וַסוּף");
        NIKUD_WORDS.put("ברכאת", "בַּרַכָאת");
        NIKUD_WORDS.put("וואיל", "וַאִיל");
        NIKUD_WORDS.put("חוסיין", "חוּסֵין");
        NIKUD_WORDS.put("עג׳רם", "עַגְ׳רַם");
        NIKUD_WORDS.put("ריאד", "רִיַאד");
        NIKUD_WORDS.put("סייד", "סַיִּד");
        NIKUD_WORDS.put("דרוויש", "דַרְוִיש");
        NIKUD_WORDS.put("מאדרתש", "מַאְדִרְתִּש");
        NIKUD_WORDS.put("מארג׳עתש", "מַארְגִ׳עְתִּש");
        // אחרי 49.0: גזעי שמש חסרים, בלי דגש מדומה, כינויים/שלילה/
        // דיאלקט/שמות זמרים בניקוד כפי ששרים. ض=ד, ظ=ז.
        NIKUD_WORDS.put("נאס", "נָאס"); NIKUD_WORDS.put("ת׳ורה", "תַ׳וְרָה");
        NIKUD_WORDS.put("זיל", "זִל"); NIKUD_WORDS.put("שעער", "שַׁעַר");
        NIKUD_WORDS.put("צוות", "צַוְט"); NIKUD_WORDS.put("סר", "סִר");
        NIKUD_WORDS.put("רמל", "רַמְל"); NIKUD_WORDS.put("שאם", "שָׁאם");
        NIKUD_WORDS.put("לבנאן", "לִבְנָאן"); 
        NIKUD_WORDS.put("בח׳יר", "בִּחֵ׳יר");
        // 51.0: ביקורת תעתיק — עיראקי/מגרבי/לבנטיני/כינויים
        NIKUD_WORDS.put("באצ׳ר", "בָּאצִ׳ר");
        NIKUD_WORDS.put("וגת", "וַגְת");
        NIKUD_WORDS.put("כנמות", "כַנְמוּת");
        NIKUD_WORDS.put("בפכר", "בְּפַכֵּר");
        NIKUD_WORDS.put("פכרוני", "פַכַּרוּנִי");
        NIKUD_WORDS.put("חירני", "חַיַּרְנִי");
        NIKUD_WORDS.put("סהרני", "סַהַּרְנִי");
        NIKUD_WORDS.put("דובני", "דַוַּבְנִי");
        NIKUD_WORDS.put("קתלני", "קַתַלְנִי");
        NIKUD_WORDS.put("קלבינא", "קַלְבֵינָא");
        NIKUD_WORDS.put("אחיאנן", "אַחְיָאנַן");
        NIKUD_WORDS.put("דאימן", "דָאימַן");
        NIKUD_WORDS.put("סאלני", "סַאַלְנִי");
        NIKUD_WORDS.put("שיא", "שַׁיְא");
        NIKUD_WORDS.put("עידהן", "עִידְהוּן");
        NIKUD_WORDS.put("ביותכן", "בְּיוּתְכוּן");
        NIKUD_WORDS.put("חבאיבהן", "חַבָּאיִבְהוּן");
        // 56.4: אותם כינויי רבות בכתיב הרגיל הון/כון
        NIKUD_WORDS.put("עידהון", "עִידְהוּן");
        NIKUD_WORDS.put("ביותכון", "בְּיוּתְכוּן");
        NIKUD_WORDS.put("חבאיבהון", "חַבָּאיִבְהוּן");
        NIKUD_WORDS.put("בכון", "בַּכוּן");
        NIKUD_WORDS.put("ובכון", "וּבַכוּן");
        NIKUD_WORDS.put("פבכון", "פַבַּכוּן");
        NIKUD_WORDS.put("אלפנג׳אן", "אַלְפִנְגַ׳אן");
        NIKUD_WORDS.put("ענך", "עַנַּךְ");
        NIKUD_WORDS.put("מסהרני", "מְסַהַּרְנִי");
        NIKUD_WORDS.put("אלא", "אִלָּא");
        NIKUD_WORDS.put("ג׳איה", "גַ׳איָה");
        NIKUD_WORDS.put("ואקפה", "וָאקְפָה");
        NIKUD_WORDS.put("נאימה", "נָאיְמָה");
        NIKUD_WORDS.put("צאחיה", "צָאחְיָה");
        NIKUD_WORDS.put("ג׳דיד", "גְ׳דִיד");
        NIKUD_WORDS.put("קאריאת", "קָארִיאַת"); NIKUD_WORDS.put("אח׳באר", "אַחְ׳בָּאר");
        NIKUD_WORDS.put("ח׳לאס", "חַ׳לָאס");
        NIKUD_WORDS.put("ברדו", "בַּרְדוּ"); NIKUD_WORDS.put("כמאן", "כַּמָאן");
        NIKUD_WORDS.put("מאשי", "מַאשִׁי"); NIKUD_WORDS.put("טייב", "טַיִּב");
        NIKUD_WORDS.put("דה", "דָה"); NIKUD_WORDS.put("הללא", "הַלָּא");
        NIKUD_WORDS.put("יעני", "יַעְנִי"); NIKUD_WORDS.put("מא", "מָא");
        NIKUD_WORDS.put("פליל", "פַלֵּיל"); NIKUD_WORDS.put("וליל", "וַלֵּיל");
        NIKUD_WORDS.put("כליל", "כַּלֵּיל");
        NIKUD_WORDS.put("כרמאל", "כַּרְמָאל"); NIKUD_WORDS.put("משאן", "מִשָׁאן");
        NIKUD_WORDS.put("דח׳יל", "דַחִ׳יל"); NIKUD_WORDS.put("תאובורני", "תַּאוּבּוּרְנִי");
        NIKUD_WORDS.put("יסלמו", "יִסְלַמוּ"); NIKUD_WORDS.put("הוניך", "הוֹנִיךְ");
        NIKUD_WORDS.put("הול", "הוֹל"); NIKUD_WORDS.put("הדול", "הַדוֹל");
        NIKUD_WORDS.put("חדא", "חַדָא"); NIKUD_WORDS.put("רח", "רַח");
        NIKUD_WORDS.put("עם", "עַם"); NIKUD_WORDS.put("כיפך", "כִּיפַךְ");
        NIKUD_WORDS.put("איזאיך", "אִזַּיָּךְ"); NIKUD_WORDS.put("וחשאני", "וַחְשָׁאנִי");
        NIKUD_WORDS.put("בחיבך", "בַּחִיבַּךְ");
        NIKUD_WORDS.put("אחיבך", "אַחִיבַּךְ"); NIKUD_WORDS.put("עלשאן", "עַלְשָׁאן");
        NIKUD_WORDS.put("עשאן", "עַשָׁאן"); NIKUD_WORDS.put("לדיה", "לַדֵיה");
        NIKUD_WORDS.put("לדיהא", "לַדֵיהָא"); NIKUD_WORDS.put("לדיהום", "לַדֵיהוּם");
        NIKUD_WORDS.put("חואליהא", "חַוָאלֵיהָא");
        NIKUD_WORDS.put("חואליהום", "חַוַאלֵיהוּם");
        NIKUD_WORDS.put("מכאנש", "מַכַאנְש"); NIKUD_WORDS.put("מכונתש", "מַכּוּנְתִש");
        NIKUD_WORDS.put("מכונאש", "מַכּוּנָאש"); NIKUD_WORDS.put("מעריפתש", "מַעְרִפְתִש");
        NIKUD_WORDS.put("מסמיעתש", "מַסְמִעְתִש"); NIKUD_WORDS.put("מכלימתש", "מַכַּלִּמְתִש");
        NIKUD_WORDS.put("מאשופתוש", "מַאשֻׁפְתּוּש");
        NIKUD_WORDS.put("משופתוש", "מַשֻׁפְתּוּשׁ");
        NIKUD_WORDS.put("מערפתוש", "מַעְרִפְתּוּש");
        NIKUD_WORDS.put("מבחיבהאש", "מַבַחִיבַּהָאש");
        NIKUD_WORDS.put("מסמעתהאש", "מַסְמִעְתַהָאש");
        NIKUD_WORDS.put("מלחם", "מַלְחַם"); NIKUD_WORDS.put("כפורי", "כְּפוּרִי");
        NIKUD_WORDS.put("זיאד", "זִיָאד"); NIKUD_WORDS.put("רחבאני", "רַחְבָּאנִי");
        NIKUD_WORDS.put("האני", "הָאנִי"); NIKUD_WORDS.put("שאכר", "שַׁאכִר");
        NIKUD_WORDS.put("עדויה", "עַדַוִיָּה"); NIKUD_WORDS.put("אברהים", "אִבְרָהִים");
        NIKUD_WORDS.put("טטליסס", "טַטְלִיסֵס"); NIKUD_WORDS.put("ראע׳ב", "רָאעִ׳ב");
        NIKUD_WORDS.put("עלאמה", "עַלָאמָה"); NIKUD_WORDS.put("תאמר", "תַאמִר");
        NIKUD_WORDS.put("מיריאם", "מִירְיָאם"); NIKUD_WORDS.put("פארס", "פָארִס");
        NIKUD_WORDS.put("האיפא", "הַיְפָא"); NIKUD_WORDS.put("והבי", "וַהְבִּי");
        NIKUD_WORDS.put("ג׳וליא", "ג׳וּלְיָא"); NIKUD_WORDS.put("בוטרוס", "בּוּטְרוּס");
        NIKUD_WORDS.put("נוואל", "נַוָאל"); NIKUD_WORDS.put("זע׳בי", "זַעְ׳בִּי");
        NIKUD_WORDS.put("ג׳נאת", "גַּ׳נָאת"); NIKUD_WORDS.put("מוניר", "מוּנִיר");
        NIKUD_WORDS.put("חמזה", "חַמְזָה"); NIKUD_WORDS.put("נמרה", "נִמְרָה");
        NIKUD_WORDS.put("אסתאד׳", "אֻסְתָאד׳"); NIKUD_WORDS.put("אסראר", "אַסְרָאר");
        NIKUD_WORDS.put("אשוואק", "אַשְׁוָאק"); NIKUD_WORDS.put("אצדקא", "אַצְדִקָא");
        NIKUD_WORDS.put("אטפאל", "אַטְפָאל"); NIKUD_WORDS.put("אצחאב", "אַצְחָאב");
        NIKUD_WORDS.put("אצוואת", "אַצְוָאת"); NIKUD_WORDS.put("ארוואח", "אַרְוָאח");
        NIKUD_WORDS.put("אטלאל", "אַטְלָאל"); NIKUD_WORDS.put("ארדי", "אַרְדִי");
        NIKUD_WORDS.put("אנדלוס", "אַנְדַלוּס");
        NIKUD_WORDS.put("אלאנדלוס", "אַלְאַנְדַלוּס");

        // 49.2: גזעי שמש/ירח חסרים, כינויים כון/הון, اء, שמות
        NIKUD_WORDS.put("סאעה", "סַאעָה"); NIKUD_WORDS.put("נזרה", "נַזְרָה");
        NIKUD_WORDS.put("דמוע", "דוּמוּע"); NIKUD_WORDS.put("סנין", "סִנִין");
        NIKUD_WORDS.put("זוהור", "זוּהוּר"); NIKUD_WORDS.put("סירה", "סִירָה");
        NIKUD_WORDS.put("צע׳ירה", "צַעִ׳ירָה"); NIKUD_WORDS.put("סלאמה", "סַלַאמָה");
        NIKUD_WORDS.put("טוילה", "טַוִילָה"); NIKUD_WORDS.put("שיתא", "שִׁתָא");
        NIKUD_WORDS.put("ציף", "צֵיף");
        NIKUD_WORDS.put("אציף", "אַצֵּיף"); NIKUD_WORDS.put("דוחא", "דוּחָא");
        NIKUD_WORDS.put("אדוחא", "אַדּוּחָא"); NIKUD_WORDS.put("נסיאן", "נִסְיָאן");
        NIKUD_WORDS.put("אנסיאן", "אַנִּסְיָאן"); NIKUD_WORDS.put("שבאב", "שַׁבָּאב");
        NIKUD_WORDS.put("רחמה", "רַחְמָה"); NIKUD_WORDS.put("צדק", "צִדְק");
        NIKUD_WORDS.put("דהב", "דַ׳הַב"); NIKUD_WORDS.put("נאר", "נָאר");
        NIKUD_WORDS.put("ריח", "רִיח"); NIKUD_WORDS.put("דמע", "דַמְע");
        NIKUD_WORDS.put("תעב", "תַעַב"); NIKUD_WORDS.put("מדינה", "מַדִינָה");
        NIKUD_WORDS.put("בחר", "בַּחְר"); NIKUD_WORDS.put("פג׳ר", "פַגְ׳ר");
        NIKUD_WORDS.put("ג׳בל", "גַ׳בַל"); NIKUD_WORDS.put("וואדי", "וָאדִי");
        NIKUD_WORDS.put("יאסמין", "יַאסְמִין"); NIKUD_WORDS.put("קמר", "קַמַר");
        NIKUD_WORDS.put("בהא", "בַּהָא"); NIKUD_WORDS.put("צפא", "צַפָא");
        NIKUD_WORDS.put("רג׳א", "רַגָ׳א"); NIKUD_WORDS.put("דעא", "דַעָא");
        NIKUD_WORDS.put("דיא", "דִיָא"); NIKUD_WORDS.put("הנא", "הַנָא");
        NIKUD_WORDS.put("דווא", "דַוָא"); NIKUD_WORDS.put("ע׳נא", "עַ׳נָא");
        NIKUD_WORDS.put("נדא", "נִדָא"); NIKUD_WORDS.put("אנתהא", "אִנְתִהָא");
        NIKUD_WORDS.put("איחתווא", "אִחְתִוָא"); NIKUD_WORDS.put("איסתווא", "אִסְתִוָא");
        NIKUD_WORDS.put("אספאר", "אַסְפָאר");
        NIKUD_WORDS.put("אשג׳אר", "אַשְׁגָ׳אר"); 
        NIKUD_WORDS.put("אשג׳אן", "אַשְׁגָ׳אן"); NIKUD_WORDS.put("איסמאעיל", "אִסְמָאעִיל");
        NIKUD_WORDS.put("איסחאק", "אִסְחָאק"); NIKUD_WORDS.put("אלאלואן", "אַלְאַלְוָאן");
        NIKUD_WORDS.put("אלאחזאן", "אַלְאַחְזָאן"); NIKUD_WORDS.put("אלאלחאן", "אַלְאַלְחָאן");
        NIKUD_WORDS.put("אלאותאר", "אַלְאַוְתָאר"); NIKUD_WORDS.put("אלאזהאר", "אַלְאַזְהָאר");
        NIKUD_WORDS.put("אלאשג׳אר", "אַלְאַשְׁגָ׳אר"); NIKUD_WORDS.put("אלאנהאר", "אַלְאַנְהָאר");
        NIKUD_WORDS.put("אלאנע׳אם", "אַלְאַנְעַ׳אם");
        NIKUD_WORDS.put("אע׳אניה", "אַעַ׳אנִיה"); NIKUD_WORDS.put("ליאליה", "לַיָאלִיה");
        NIKUD_WORDS.put("לילתו", "לֵילְתוּ"); NIKUD_WORDS.put("צורתו", "צוּרְתוּ");
        NIKUD_WORDS.put("כלמתו", "כִּלְמְתוּ"); NIKUD_WORDS.put("קצתו", "קִצְּתוּ");
        NIKUD_WORDS.put("סאעתו", "סַאעְתוּ"); NIKUD_WORDS.put("לילתהא", "לֵילְתַהָא");
        NIKUD_WORDS.put("צורתהא", "צוּרְתַהָא"); NIKUD_WORDS.put("כלמתהא", "כִּלְמִתְהָא");
        NIKUD_WORDS.put("קצתהא", "קִצִּתְהָא"); NIKUD_WORDS.put("סאעתהא", "סַאעִתְהָא");
        NIKUD_WORDS.put("קלבון", "קַלְבּוּן"); NIKUD_WORDS.put("חובון", "חוּבּוּן");
        NIKUD_WORDS.put("חובן", "חוּבַּן");
        NIKUD_WORDS.put("עליכון", "עַלִיכוּן"); NIKUD_WORDS.put("עליהון", "עַלִיהוּן");
        NIKUD_WORDS.put("קלבכון", "קַלְבְּכוּן"); NIKUD_WORDS.put("עיונכון", "עֻיוּנְכוּן");
        NIKUD_WORDS.put("גמאל", "גַמָאל"); NIKUD_WORDS.put("ויגז", "וִיגְז");
        NIKUD_WORDS.put("סלטאן", "סוּלְטָאן"); NIKUD_WORDS.put("מוסטפא", "מוּסְטַפָא");
        NIKUD_WORDS.put("סעד", "סַעְד"); NIKUD_WORDS.put("בורג׳י", "בּוּרְגִ׳י");
        NIKUD_WORDS.put("רמדאן", "רַמַדָאן"); NIKUD_WORDS.put("אדם", "אָדַם");
        NIKUD_WORDS.put("כרם", "כַּרַם"); NIKUD_WORDS.put("מוראד", "מוּרָאד");
        NIKUD_WORDS.put("בדמי", "בִּדַמִּי"); NIKUD_WORDS.put("ובדמוע", "וּבִדְמוּע");
        
        NIKUD_WORDS.put("מרת", "מַרַּת");
        NIKUD_WORDS.put("ותטפי", "וְתִטְפִי");
        NIKUD_WORDS.put("אהאתי", "אָהָאתִי"); NIKUD_WORDS.put("כפאיה", "כִּפָאיָה");
        NIKUD_WORDS.put("בולבול", "בּוּלְבּוּל"); NIKUD_WORDS.put("מוקבל", "מוּקְבִּל");
        NIKUD_WORDS.put("כאלקמר", "כַּאלְקַמַר"); NIKUD_WORDS.put("כאשמס", "כַּאשַּׁמְס");
        NIKUD_WORDS.put("כאלליל", "כַּאלְלֵיל"); 
        
        NIKUD_WORDS.put("כאצורה", "כַּאצוּרָה"); NIKUD_WORDS.put("האשמס", "הָאשַּׁמְס");
        
        NIKUD_WORDS.put("האלחוב", "הָאלְחוּב"); NIKUD_WORDS.put("האלעומר", "הָאלְעוּמְר");
        
        NIKUD_WORDS.put("לילת", "לֵילַת"); NIKUD_WORDS.put("לילתי", "לֵילְתִי");
        // 49.3 ניקוד מושר
        NIKUD_WORDS.put("ורד", "וַרְד"); NIKUD_WORDS.put("ועד", "וַעְד");
        NIKUD_WORDS.put("וג׳ה", "וַגְ׳ה"); NIKUD_WORDS.put("וקת", "וַקְת");
        NIKUD_WORDS.put("ימין", "יָמִין"); NIKUD_WORDS.put("שמעה", "שַׁמְעָה");
        NIKUD_WORDS.put("דמעה", "דַמְעָה"); NIKUD_WORDS.put("נג׳מה", "נַגְ׳מָה");
        NIKUD_WORDS.put("דאר", "דָאר"); NIKUD_WORDS.put("תאריח׳", "תָארִיח׳");
        NIKUD_WORDS.put("נסמה", "נַסְמָה"); NIKUD_WORDS.put("האליל", "הָאלֵּיל");
        NIKUD_WORDS.put("האסלאם", "הָאסַּלָאם");
        NIKUD_WORDS.put("קלב הון".replace(" ", ""), "קַלְבְּהוּן");
        NIKUD_WORDS.put("עיונ הון".replace(" ", ""), "עֻיוּנְהוּן");
        NIKUD_WORDS.put("עינד", "עִנְד");
        NIKUD_WORDS.put("עינדי", "עִנְדִי");
        NIKUD_WORDS.put("ענדיה", "עִנְדִיָה");
        NIKUD_WORDS.put("עינד הא".replace(" ", ""), "עִנְדְהָא");
        NIKUD_WORDS.put("אנסאך", "אַנְסָאךְ"); 
        NIKUD_WORDS.put("תנסאני", "תִנְסָאנִי"); 
        NIKUD_WORDS.put("האעיש", "הָאעִיש"); NIKUD_WORDS.put("האמות", "הָאמוּת");
        NIKUD_WORDS.put("האבכי", "הָאבְּכִי"); 
        NIKUD_WORDS.put("האול", "הָאוּל");
        NIKUD_WORDS.put("פדא", "פִדָא"); NIKUD_WORDS.put("אסמא", "אַסַּמָא");
        NIKUD_WORDS.put("אלמסא", "אַלְמַסָא"); NIKUD_WORDS.put("אדווא", "אַדַּוָא");
        NIKUD_WORDS.put("איבתדא", "אִבְּתִדָא"); NIKUD_WORDS.put("אחיבא", "אַחִבָּא");
        NIKUD_WORDS.put("שוערא", "שׁוּעַרָא"); NIKUD_WORDS.put("אומרא", "אוּמַרָא");
        NIKUD_WORDS.put("סמא", "סַמָא"); NIKUD_WORDS.put("מסא", "מַסָא");
        NIKUD_WORDS.put("לילן", "לַיְלַן"); NIKUD_WORDS.put("יומן", "יַוְמַן");
        NIKUD_WORDS.put("עפון", "עַפְוַן"); NIKUD_WORDS.put("מסאאן", "מַסָאאַן");
        NIKUD_WORDS.put("לילתן", "לַיְלַתַן"); NIKUD_WORDS.put("הון", "הַוַן");
        NIKUD_WORDS.put("כתאבין", "כִּתַאבִין");
        NIKUD_WORDS.put("מוודה", "מַוַדָּה"); NIKUD_WORDS.put("שידה", "שִׁדָּה");
        NIKUD_WORDS.put("קווה", "קוּוָה"); NIKUD_WORDS.put("חנייה", "חִנִּיָּה");
        NIKUD_WORDS.put("אזמאן", "אַזְמָאן"); NIKUD_WORDS.put("אסבאב", "אַסְבָּאב");
        NIKUD_WORDS.put("אסראב", "אַסְרָאב"); NIKUD_WORDS.put("אטיאף", "אַטְיָאף");
        NIKUD_WORDS.put("ביע׳ני", "בִּיעַ׳נִּי");
        NIKUD_WORDS.put("בתיע׳ני", "בְּתִיעַ׳נִּי");
        NIKUD_WORDS.put("מניע׳ני", "מְנִיעַ׳נִּי");
        NIKUD_WORDS.put("ילא", "יַאלְלָה");
        NIKUD_WORDS.put("מערפתהאש", "מַעְרִפְתַהָאש");
        NIKUD_WORDS.put("מחביתהאש", "מַחַבִּיתְהָאש");
        NIKUD_WORDS.put("מקלתלהאש", "מַקֻלְתְלַהָאש");
        NIKUD_WORDS.put("ביננא", "בֵּינְנָא");
        NIKUD_WORDS.put("יאללה", "יַאלְלָה");
        NIKUD_WORDS.put("עינדנא", "עִנְדְנָא");
        NIKUD_WORDS.put("עינדך", "עִנְדַךְ");
        NIKUD_WORDS.put("סמאו", "סַמָאו");
        NIKUD_WORDS.put("לא", "לָא"); NIKUD_WORDS.put("לן", "לַן");
        // 49.4 ניקוד מושר: גזעים מדויקים במקום ניחוש
        NIKUD_WORDS.put("כולו", "כֻּלּוּ");
        NIKUD_WORDS.put("כולנא", "כֻּלְּנָא");
        NIKUD_WORDS.put("כולהא", "כֻּלַּהָא");
        NIKUD_WORDS.put("כולכום", "כֻּלְּכוּם");
        NIKUD_WORDS.put("כולך", "כֻּלַּךְ");
        NIKUD_WORDS.put("כולהום", "כֻּלְּהוּם");
        NIKUD_WORDS.put("הווא", "הוּוָה");
        NIKUD_WORDS.put("היא", "הִיָּה");
        NIKUD_WORDS.put("הומא", "הוּמַּא");
        NIKUD_WORDS.put("אינתי", "אִינְתִי");
        NIKUD_WORDS.put("אח׳וה", "אַח׳וּה");
        NIKUD_WORDS.put("אבוה", "אַבּוּה");
        NIKUD_WORDS.put("אבויא", "אַבּוּיָא");
        NIKUD_WORDS.put("אח׳ויא", "אַח׳וּיָא");
        NIKUD_WORDS.put("אח׳והא", "אַח׳וּהָא");
        NIKUD_WORDS.put("אבוהא", "אַבּוּהָא");
        NIKUD_WORDS.put("איאך", "אִיָּאךְ");
        NIKUD_WORDS.put("איה", "אֵיה");
        NIKUD_WORDS.put("איש", "אֵיש");
        NIKUD_WORDS.put("קלובהום", "קוּלוּבְּהוּם");
        NIKUD_WORDS.put("אידיהום", "אִידֵיהוּם");
        
        NIKUD_WORDS.put("ושך", "וִשַּׁךְ");
        // 50.8: כפילות בחיבהא דרסה בַּחִיבַּהָא; י נשמרת
        NIKUD_WORDS.put("בנחיבהא", "בִּנְחִיבַּהָא");
        NIKUD_WORDS.put("ביחיבהא", "בִּיחִיבַּהָא");
        NIKUD_WORDS.put("בתחיבהא", "בִּתְחִיבַּהָא");
        NIKUD_WORDS.put("בחיבהא", "בַּחִיבַּהָא");
        NIKUD_WORDS.put("אנסא", "אַנִּסָא");
        
        
        
        
        NIKUD_WORDS.put("צותץ׳", "צוֹתְץ׳");
        NIKUD_WORDS.put("סנתץ׳", "סַנַתְץ׳");
        NIKUD_WORDS.put("פאיזה", "פָאיְזָה");
        NIKUD_WORDS.put("שופתך", "שׁוּפְתַךְ");
        NIKUD_WORDS.put("ערפתך", "עִרִפְתַךְ");
        NIKUD_WORDS.put("אנהאר", "אַנְהָאר");
        NIKUD_WORDS.put("ארוח", "אַרוּח");
        NIKUD_WORDS.put("והללא","וַהַלָּא");
        NIKUD_WORDS.put("מכלמתיניש","מַכַּלַמְתִינִישׁ");
        NIKUD_WORDS.put("משופתיניש","מַשׁוּפְתִינִישׁ");
        NIKUD_WORDS.put("מסמעתיניש","מַסְמִעְתִינִישׁ");
        NIKUD_WORDS.put("מחביתיניש","מַחַבֵּיתִינִישׁ");
        NIKUD_WORDS.put("אשיתא", "אַשִּׁיתָא");
        NIKUD_WORDS.put("אשתא", "אַשִּׁיתָא");
        NIKUD_WORDS.put("צ׳נת", "צִ׳נְת");
        NIKUD_WORDS.put("צ׳ד׳י", "צִ׳דִ׳י");
        NIKUD_WORDS.put("פדוה", "פִדְוָה");
        NIKUD_WORDS.put("ימה", "יַמָּה");
        NIKUD_WORDS.put("לבאס", "לַבָּאס");
        NIKUD_WORDS.put("ללה", "לַלָּה");
        NIKUD_WORDS.put("האירג׳ע", "הַיִרְגַ׳ע");
        NIKUD_WORDS.put("האייגי", "הַיִיגִי");
        NIKUD_WORDS.put("מאלש", "מַאלְש");
        NIKUD_WORDS.put("מערפש", "מַעְרַפְשׁ");
        NIKUD_WORDS.put("אלח׳יר", "אַלְחֵ׳יר");
        NIKUD_WORDS.put("ח׳יר", "חֵ׳יר");
        NIKUD_WORDS.put("האדא", "הַדָא");
        NIKUD_WORDS.put("האזא", "הַדָא");
        NIKUD_WORDS.put("לוקא", "לֻקָא");
        NIKUD_WORDS.put("סאעת", "סַאעַת");
        NIKUD_WORDS.put("אלהווא", "אַלְהַוָא");
        NIKUD_WORDS.put("ולהווא", "וַלְהַוָא");
        // 49.6 ניקוד מושר: עאל־, עתיד, שלילה, פועל+כינוי, בלי דגש מדומה
        NIKUD_WORDS.put("עאדייעה", "עָאדַּיְעָה");
        NIKUD_WORDS.put("עאשמס", "עָאשַּׁמְס");
        NIKUD_WORDS.put("עאלקמר", "עָאלְקַמַר");
        NIKUD_WORDS.put("עאלבאב", "עָאלְבָּאב");
        NIKUD_WORDS.put("עאטריק", "עָאטַּרִיק");
        
        NIKUD_WORDS.put("עאדוניא", "עָאדֻּנְיָא");
        NIKUD_WORDS.put("עאסלאמה", "עָאסַּלָאמָה");
        NIKUD_WORDS.put("עאליל", "עָאלֵּיל");
        NIKUD_WORDS.put("עאנהאר", "עָאנַּהָאר");
        NIKUD_WORDS.put("עאלחוב", "עָאלְחוּבּ");
        NIKUD_WORDS.put("עאלקלב", "עָאלְקַלְבּ");
        NIKUD_WORDS.put("עאטוילה", "עָאטַּוִילָה");
        NIKUD_WORDS.put("עאחלוה", "עָאלְחַלוָה");
        NIKUD_WORDS.put("עאלע׳אליה", "עָאלְעָ׳אלִיה");
        NIKUD_WORDS.put("האסיבך", "הָאסִיבְך");
        NIKUD_WORDS.put("האנסאך", "הָאנְסָאךְ");
        NIKUD_WORDS.put("האג׳ילך", "הָאגִ׳ילְך");
        NIKUD_WORDS.put("האנסא", "הָאנְסָא");
        NIKUD_WORDS.put("האמשי", "הָאמַשִׁי");
        NIKUD_WORDS.put("האסתנאך", "הָאסְתַנָּאךְ");
        NIKUD_WORDS.put("חאסתנאך", "חָאסְתַנָּאךְ");
        NIKUD_WORDS.put("האחיבך", "הָאחִיבַּךְ");
        NIKUD_WORDS.put("חאחיבך", "חָאחִיבַּךְ");
        NIKUD_WORDS.put("האחיבהא", "הָאחִיבַּהָא");
        NIKUD_WORDS.put("חאחיבהא", "חָאחִיבַּהָא");
        NIKUD_WORDS.put("מבקדרש", "מַבְקְדְּרְש");
        NIKUD_WORDS.put("מתחבניש", "מַתְחְבְּנִיש");
        NIKUD_WORDS.put("מתקולש", "מַתְקוּלְש");
        NIKUD_WORDS.put("מתבעדניש", "מַתְבַּעְדְּנִיש");
        NIKUD_WORDS.put("מיהואש", "מִיהוָאש");
        NIKUD_WORDS.put("מביערפש", "מַבִּיעַרְפְּש");
        NIKUD_WORDS.put("מביסמעש", "מַבִּיסַמְעְש");
        NIKUD_WORDS.put("מביכתבש", "מַבִּיכַתְבְּש");
        NIKUD_WORDS.put("מבירג׳עש", "מַבִּירַגְ׳עְש");
        NIKUD_WORDS.put("מבימשיש", "מַבִּימַשִׁיש");
        NIKUD_WORDS.put("זלמוה", "זַלַמוּה");
        NIKUD_WORDS.put("זלמוהא", "זַלַמוּהָא");
        NIKUD_WORDS.put("חבוה", "חַבּוּה");
        NIKUD_WORDS.put("חבוהא", "חַבּוּהָא");
        NIKUD_WORDS.put("כתבוה", "כַּתַבוּה");
        NIKUD_WORDS.put("כתבוהא", "כַּתַבוּהָא");
        NIKUD_WORDS.put("שאפוה", "שָׁאפוּה");
        NIKUD_WORDS.put("שאפוהא", "שָׁאפוּהָא");
        NIKUD_WORDS.put("קאלוה", "קָאלוּה");
        NIKUD_WORDS.put("ערפוה", "עַרְפוּה");
        NIKUD_WORDS.put("סמעוה", "סַמְעוּה");
        NIKUD_WORDS.put("תרכוה", "תַּרְכוּה");
        NIKUD_WORDS.put("נסוה", "נַסוּה");
        NIKUD_WORDS.put("זוהר", "זוֹהְר");
        NIKUD_WORDS.put("ח׳וטוה", "חֻ׳טְוָה");
        NIKUD_WORDS.put("אלח׳וטוה", "אַלְחֻ׳טְוָה");
        NIKUD_WORDS.put("ואינתי", "וַאִינְתִי");
        NIKUD_WORDS.put("פאינתי", "פַאִינְתִי");
        NIKUD_WORDS.put("קלבהא", "קַלְבַּהָא");
        NIKUD_WORDS.put("חובהא", "חוּבַּהָא");
        NIKUD_WORDS.put("האד׳הי", "הָאדִ׳הִי");
        NIKUD_WORDS.put("בלעד׳אב", "בִּלְעְדָּ׳אב");
        NIKUD_WORDS.put("עאשט", "עָאשַּׁט");
        NIKUD_WORDS.put("ועאדייעה", "וַעָאדִיעָה");
        NIKUD_WORDS.put("ועאשט", "וַעָאשַּׁט");
        // 49.9: שמש/סמיכות/כינויים/עתיד/דיאלקט/פריד כפי ששרים.
        // ض=ד, ظ=ז. חִכַאיִת גַּרְמִי נשמר.
        NIKUD_WORDS.put("ללנהאיה", "לִלְנִהָאיָה");
        NIKUD_WORDS.put("זלמונא", "זַלַמוּנָא");
        NIKUD_WORDS.put("זלמוני", "זַלַמוּנִי");
        NIKUD_WORDS.put("חבונא", "חַבּוּנָא");
        NIKUD_WORDS.put("חבוני", "חַבּוּנִי");
        NIKUD_WORDS.put("כתבונא", "כַּתַבוּנָא");
        NIKUD_WORDS.put("שאפונא", "שָׁאפוּנָא");
        NIKUD_WORDS.put("נסוני", "נַסוּנִי");
        NIKUD_WORDS.put("סאבוני", "סָאבוּנִי");
        NIKUD_WORDS.put("קאלולנא", "קָאלוּלְנָא");
        NIKUD_WORDS.put("עלמוני", "עַלַּמוּנִי");
        NIKUD_WORDS.put("שוף", "שׁוּף");
        NIKUD_WORDS.put("ע׳ני", "עַ׳נִּי");
        NIKUD_WORDS.put("נסא", "נִסָא");
        NIKUD_WORDS.put("הייג׳י", "הַיְגִ׳י");
        NIKUD_WORDS.put("התיג׳י", "הַתִּיגִ׳י");
        NIKUD_WORDS.put("הנג׳י", "הַנְגִי");
        NIKUD_WORDS.put("אינתיזאר", "אִינְתִיזָאר");
        NIKUD_WORDS.put("אידטיראב", "אִידְטִירָאב");
        NIKUD_WORDS.put("איג׳תימאע", "אִיגְ׳תִימָאע");
        NIKUD_WORDS.put("אטראף", "אַטְרָאף");
        NIKUD_WORDS.put("צדג׳", "צִדִג׳");
        NIKUD_WORDS.put("פואד", "פוּאַד");
        NIKUD_WORDS.put("אין", "אִין");
        NIKUD_WORDS.put("אן", "אַן");
        NIKUD_WORDS.put("נורך", "נוּרַךְ");
        NIKUD_WORDS.put("בנורך", "בִּנוּרַךְ");
        NIKUD_WORDS.put("ונסקיה", "וַנִסְקִיה");
        NIKUD_WORDS.put("וירגע", "וַיִרְגַע");
        NIKUD_WORDS.put("וליאליה", "וַלַיָאלִיה");
        NIKUD_WORDS.put("ויסלם", "וַיִסְלַם");
        NIKUD_WORDS.put("תסמע", "תִסְמַע");
        NIKUD_WORDS.put("ואחן", "וַאחִן");
        NIKUD_WORDS.put("איליך", "אִלֵיךְ");
        NIKUD_WORDS.put("קבלך", "קַבְלַךְ");
        NIKUD_WORDS.put("באידך", "בִּאידַךְ");
        NIKUD_WORDS.put("מאולתש", "מַאוּלְתִש");
        NIKUD_WORDS.put("ריתני", "רִיתְנִי");
        NIKUD_WORDS.put("האתהא", "הָאתְהָא");
        NIKUD_WORDS.put("פאתני", "פָּאתְנִי");
        NIKUD_WORDS.put("ואקול", "וַאְקוּל");
        NIKUD_WORDS.put("אנדה", "אַנְדָה");
        NIKUD_WORDS.put("תפות", "תִפוּת");
        NIKUD_WORDS.put("תשתאק", "תִשְׁתָּאק");
        NIKUD_WORDS.put("חיבני", "חִיבְּנִי");
        NIKUD_WORDS.put("כאנהאר", "כַּאנַּהָאר");
        NIKUD_WORDS.put("כאדוניא", "כַּאדֻּנְיָא");
        NIKUD_WORDS.put("האנהאר", "הָאנַּהָאר");
        NIKUD_WORDS.put("האדוניא", "הָאדֻּנְיָא");
        NIKUD_WORDS.put("כאסאעה", "כַּאסָּאעָה");
        NIKUD_WORDS.put("האסאעה", "הָאסָּאעָה");
        NIKUD_WORDS.put("רג׳ע", "רְגַ׳ע");
        NIKUD_WORDS.put("כון", "כֻּן");
        NIKUD_WORDS.put("לדיי", "לַדַּיִי");
        NIKUD_WORDS.put("ודיי", "וַדַּיִי");
        NIKUD_WORDS.put("בדיי", "בִּדַּיִי");
        NIKUD_WORDS.put("אדיי", "אַדַּיִי");
        // 50.0: שמש ض/ظ, סמיכות ـاية, כינויי إيدي/سيبت/قلت
        NIKUD_WORDS.put("בתדחק", "בִּתִדְחַק");
        NIKUD_WORDS.put("אדחק", "אַדְחַק");
        NIKUD_WORDS.put("אדאחק", "אַדַּאחִק");
        NIKUD_WORDS.put("אדחקה", "אַדַּחְקָה");
        NIKUD_WORDS.put("בדחקה", "בִּדַּחְקָה");
        NIKUD_WORDS.put("בזרוף", "בִּזְּרוּף");
        NIKUD_WORDS.put("וזרוף", "וַזְּרוּף");
        NIKUD_WORDS.put("ודיעה", "וַדַּיְעָה");
        NIKUD_WORDS.put("בדיעה", "בַּדִיעָה");
        NIKUD_WORDS.put("נהאית", "נִהַאיִת");
        NIKUD_WORDS.put("בדאית", "בִּדַאיִת");
        NIKUD_WORDS.put("נהאיתהא", "נִהַאיִתְהָא");
        NIKUD_WORDS.put("בדאיתהא", "בִּדַאיִתְהָא");
        NIKUD_WORDS.put("אידיהא", "אִידֵיהָא");
        NIKUD_WORDS.put("אידיך", "אִידֵיךְ");
        NIKUD_WORDS.put("באידי", "בְּאִידִי");
        NIKUD_WORDS.put("סבתך", "סִבְתַךְ");
        NIKUD_WORDS.put("סבתני", "סִבְתֵינִי");
        NIKUD_WORDS.put("קולתלי", "קוּלְתִלִי");
        NIKUD_WORDS.put("קולתלהא", "קוּלְתִלְהָא");
        NIKUD_WORDS.put("נסיתיני", "נִסִיתִינִי");
        NIKUD_WORDS.put("חביתיני", "חַבֵּיתִינִי");
        NIKUD_WORDS.put("סמעתיני", "סִמִעְתִּינִי");
        NIKUD_WORDS.put("משופתכש", "מַשׁוּפְתַכְּש");
        NIKUD_WORDS.put("מסמיעתכש", "מַסְמִעְתַּכְּש");
        NIKUD_WORDS.put("התפדל", "הַתְפַדַּל");
        NIKUD_WORDS.put("בתפדל", "בִּתְפַדַּל");
        NIKUD_WORDS.put("התבכי", "הַתִבְכִּי");
        NIKUD_WORDS.put("התפכר", "הַתְפַכַּר");
        NIKUD_WORDS.put("אלחדור", "אַלְחֻדוּר");
        NIKUD_WORDS.put("אזאלם", "אַזַּאלִם");
        NIKUD_WORDS.put("זלמוך", "זַלַמוּךְ");
        NIKUD_WORDS.put("בתכתב", "בִּתִכְתִב");
        NIKUD_WORDS.put("בתערף", "בִּתִעְרַף");
        // 50.1: גזעי עבר ـت, إيد/וש, דואל ـين, ציווי נקבה+ني,
        // סמיכות حقيقة/سعادة, שלילה ـتنيش/ـنيش — כפי ששרים
        NIKUD_WORDS.put("כלמת", "כַּלַמְת");
        NIKUD_WORDS.put("קאבלת", "קַאבִלְת");
        NIKUD_WORDS.put("איד", "אִיד");
        NIKUD_WORDS.put("אידי", "אִידִי");
        NIKUD_WORDS.put("אידהא", "אִידַהָא");
        NIKUD_WORDS.put("וש", "וִשּׁ");
        NIKUD_WORDS.put("ושי", "וִשִּׁי");
        NIKUD_WORDS.put("ושהא", "וִשַּׁהָא");
        NIKUD_WORDS.put("עינין", "עֵינֵין");
        NIKUD_WORDS.put("אידין", "אִידֵין");
        NIKUD_WORDS.put("סנתין", "סַנְתֵין");
        NIKUD_WORDS.put("לילתין", "לֵילְתֵין");
        NIKUD_WORDS.put("יומין", "יוֹמֵין");
        NIKUD_WORDS.put("סאעתין", "סַאעְתֵין");
        NIKUD_WORDS.put("מרתין", "מַרְתֵין");
        NIKUD_WORDS.put("אסמעיני", "אִסְמַעִינִי");
        NIKUD_WORDS.put("כלמיני", "כַּלִּמִינִי");
        NIKUD_WORDS.put("סיביני", "סִיבִינִי");
        NIKUD_WORDS.put("שופיני", "שׁוּפִינִי");
        NIKUD_WORDS.put("אסתניני", "אִסְתַנִּינִי");
        NIKUD_WORDS.put("קולילי", "קוּלִילִי");
        NIKUD_WORDS.put("אחכילי", "אִחְכִילִי");
        NIKUD_WORDS.put("חקיקה", "חַקִיקָה");
        NIKUD_WORDS.put("סעאדה", "סַעָאדָה");
        NIKUD_WORDS.put("בישוף", "בִּישׁוּף");
        NIKUD_WORDS.put("ביחיב", "בִּיחִיבּ");
        NIKUD_WORDS.put("היישוף", "הַיְשׁוּף");
        NIKUD_WORDS.put("מכלמתניש", "מַכַּלַמְתִנִישׁ");
        NIKUD_WORDS.put("משופתניש", "מַשׁוּפְתִנִישׁ");
        NIKUD_WORDS.put("מסמעתניש", "מַסְמִעְתִּנִישׁ");
        NIKUD_WORDS.put("מחביתניש", "מַחַבֵּיתִנִישׁ");
        NIKUD_WORDS.put("מביחיבניש", "מַבִּיחִיבְּנִישׁ");
        NIKUD_WORDS.put("מבישופניש", "מַבִּישׁוּפְנִישׁ");
        NIKUD_WORDS.put("מביסמעניש", "מַבִּיסְמַעְנִישׁ");
        // 50.4: أفعل, דואל ـين, בניין שני+ني, ציווי, עבר חלול,
        // וצורות שירה שהניקוד הגנרי טעה בהן — כפי ששרים
        NIKUD_WORDS.put("אכבר", "אַכְבַּר");
        NIKUD_WORDS.put("אכתר", "אַכְתַר");
        NIKUD_WORDS.put("אעזם", "אַעְזַם");
        NIKUD_WORDS.put("אכרם", "אַכְרַם");
        NIKUD_WORDS.put("קלבין", "קַלְבֵין");
        NIKUD_WORDS.put("שהרין", "שַׁהְרֵין");
        NIKUD_WORDS.put("רג׳לין", "רִגְ׳לֵין");
        NIKUD_WORDS.put("ח׳דין", "חַ׳דֵין");
        NIKUD_WORDS.put("סלמני", "סַלִּמְנִי");
        NIKUD_WORDS.put("קרבני", "קַרִּבְנִי");
        NIKUD_WORDS.put("בעדני", "בַּעְדְנִי");
        NIKUD_WORDS.put("מעאני", "מַעָאנִי");
        NIKUD_WORDS.put("עיוננא", "עֻיוּנְנָא");
        NIKUD_WORDS.put("מכאננא", "מַכָאנְנָא");
        NIKUD_WORDS.put("שערי", "שַׁעְרִי");
        NIKUD_WORDS.put("צותי", "צַוְטִי");
        NIKUD_WORDS.put("דחכה", "דִחְכָה");
        NIKUD_WORDS.put("בידחך", "בִּידְחַך");
        NIKUD_WORDS.put("איחסאס", "אִחְסָאס");
        NIKUD_WORDS.put("אייוהא", "אַיּוּהָא");
        NIKUD_WORDS.put("אינה", "אַיְנַא");
        NIKUD_WORDS.put("מיית", "מַיִּת");
        NIKUD_WORDS.put("מייתה", "מַיִּתָה");
        NIKUD_WORDS.put("אביד", "אַבְיַד");
        NIKUD_WORDS.put("סודא", "סוֹדָא");
        NIKUD_WORDS.put("וחדה", "וַחְדָה");
        NIKUD_WORDS.put("בסלאמה", "בִּסַּלַאמָה");
        NIKUD_WORDS.put("קולתו", "קוּלְתוּ");
        // כינוי נדבק לגזע: بال+כינוי ועבר חלול+רבים
        NIKUD_WORDS.put("באלהא", "בָּאלַהָא");
        NIKUD_WORDS.put("באלנא", "בָּאלְנָא");
        NIKUD_WORDS.put("באלהון", "בָּאלְהוּן");
        NIKUD_WORDS.put("באלכון", "בָּאלְכּוּן");
        NIKUD_WORDS.put("כונתום", "כֻּנְתוּם");
        NIKUD_WORDS.put("קולתום", "קֻלְתוּם");
        NIKUD_WORDS.put("ח׳ופתום", "חֻ׳פְתוּם");
        NIKUD_WORDS.put("נימתום", "נִמְתוּם");
        NIKUD_WORDS.put("עישתום", "עִשְׁתוּם");
        NIKUD_WORDS.put("רוחתום", "רֻחְתוּם");
        NIKUD_WORDS.put("שופתום", "שֻׁפְתוּם");
        NIKUD_WORDS.put("עריפתום", "עִרִפְתוּם");
        NIKUD_WORDS.put("סמיעתום", "סִמִעְתוּם");
        NIKUD_WORDS.put("ח׳ופנא", "חֻ׳פְנָא");
        NIKUD_WORDS.put("נימנא", "נִמְנָא");
        NIKUD_WORDS.put("צירנא", "צִירְנָא");
        NIKUD_WORDS.put("עישנא", "עִשְׁנָא");
        NIKUD_WORDS.put("נימת", "נִמְת");
        NIKUD_WORDS.put("עישת", "עִשְׁת");
        NIKUD_WORDS.put("ח׳ופת", "חֻ׳פְת");
        NIKUD_WORDS.put("אכתבי", "אִכְתִבִי");
        NIKUD_WORDS.put("אפרחו", "אִפְרַחוּ");
        NIKUD_WORDS.put("ע׳נו", "עַ׳נּוּ");
        NIKUD_WORDS.put("ג׳בת", "גִּ׳בְת");
        NIKUD_WORDS.put("ג׳בתך", "גִּ׳בְתַךְ");
        NIKUD_WORDS.put("ג׳אבני", "גַ׳אבְנִי");
        NIKUD_WORDS.put("מושתאקה", "מוּשְׁתָאקָה");
        NIKUD_WORDS.put("עתאב", "עִתָאב");
        NIKUD_WORDS.put("איפתכרני", "אִפְתִכִרְנִי");
        NIKUD_WORDS.put("אביע", "אַבִיע");
        NIKUD_WORDS.put("ארביע", "אַרַּבִיע");
        NIKUD_WORDS.put("איבתסאמי", "אִבְתִסַאמִי");
        NIKUD_WORDS.put("כתבהא", "כַּתַבְהָא");
        NIKUD_WORDS.put("רדאה", "רִדָאה");
        NIKUD_WORDS.put("בתדחך", "בִּתִדְחַך");
        NIKUD_WORDS.put("אדחכה", "אַדִּחְכָה");
        // 50.5: ניקוד דיאלקט/מורפולוגיה כפי ששרים, בלי דגש מדומה:
        // לבנטיני بدّ/منـ/بعد+כינוי, מצרי عתיד/שלילה, עיראקי/מגרבי,
        // בנייני VIII/X, דואל/מספרים, ض=ד ظ=ז. פריד חִכַאיִת גַּרְמִי.
        NIKUD_WORDS.put("הני", "הִנִּי"); NIKUD_WORDS.put("הווי", "הוּוִי");
        NIKUD_WORDS.put("היי", "הִיִּי"); NIKUD_WORDS.put("נחנא", "נַחְנָא");
        NIKUD_WORDS.put("בדכון", "בִּדְּכוּן");
        NIKUD_WORDS.put("אהו", "אַהוּ"); NIKUD_WORDS.put("אהי", "אַהִי");
        NIKUD_WORDS.put("דול", "דוֹל");
        NIKUD_WORDS.put("האכתב", "הָאכְתֵב");
        NIKUD_WORDS.put("התכתב", "הַתְכְתֵב");
        NIKUD_WORDS.put("היכתב", "הַיְכְתֵב");
        NIKUD_WORDS.put("הנכתב", "הַנִכְתֵב");
        NIKUD_WORDS.put("האכתבלך", "הָאכְתֵבְלַךְ");
        NIKUD_WORDS.put("האשופך", "הָאשׁוּפְך");
        NIKUD_WORDS.put("הע׳נילך", "הַעַ׳נִּילַךְ");
        NIKUD_WORDS.put("האולך", "הָאוּלַךְ");
        // هرضى הארדא כפי ששרים, בלי דגש מדומה ב־ר.
        NIKUD_WORDS.put("הארדא", "הָארַדָא");
        NIKUD_WORDS.put("העמלך", "הַעְמֵלְלַךְ");
        NIKUD_WORDS.put("רוחנא", "רוּחְנָא");
        NIKUD_WORDS.put("קולנא", "קוּלְנָא");
        NIKUD_WORDS.put("כאנו", "כָּאנוּ");
        NIKUD_WORDS.put("אסבועין", "אִסְבּוּעֵין");
        NIKUD_WORDS.put("תנתין", "תִנְתֵין");
        NIKUD_WORDS.put("תמאניה", "תַמַנְיָה");
        NIKUD_WORDS.put("מליון", "מִלְיוּן");
        NIKUD_WORDS.put("דקיקתין", "דַקִיקְתֵין");
        NIKUD_WORDS.put("אלפין", "אַלְפֵין");
        NIKUD_WORDS.put("מאה", "מִאָה");
        NIKUD_WORDS.put("כוליש", "כּוּלִּיש");
        NIKUD_WORDS.put("יאבה", "יָאבַּה");
        NIKUD_WORDS.put("אוקעודו", "אֻקְעֻדוּ");
        NIKUD_WORDS.put("פכרני", "פַכַּרְנִי");
        NIKUD_WORDS.put("ד׳כרני", "דַ׳כַּרְנִי");
        NIKUD_WORDS.put("עלמנא", "עַלִּמְנָא");
        NIKUD_WORDS.put("סיבנא", "סִיבְנָא");
        NIKUD_WORDS.put("ג׳בנא", "גִ׳בְנָא");
        NIKUD_WORDS.put("האתני", "הָאתְנִי");
        NIKUD_WORDS.put("בתחיבו", "בִּתְחִבּוּ");
        NIKUD_WORDS.put("בניג׳י", "בִּנִיגִ׳י");
        NIKUD_WORDS.put("תיג׳י", "תִיגִ׳י");
        NIKUD_WORDS.put("שווי", "שְׁוַי");
        NIKUD_WORDS.put("קדיש", "קַדֵּיש");
        NIKUD_WORDS.put("ח׳אלץ", "חָ׳אלֵץ");
        NIKUD_WORDS.put("עאיזין", "עַאיְזִין");
        NIKUD_WORDS.put("כתאבנא", "כִּתַאבְנָא");
        NIKUD_WORDS.put("כתאבכום", "כִּתַאבְּכּוּם");
        NIKUD_WORDS.put("כתאבהום", "כִּתַאבְּהוּם");
        NIKUD_WORDS.put("כתאבהא", "כִּתַאבְּהָא");
        NIKUD_WORDS.put("עיניא", "עֵינַיָּא");
        NIKUD_WORDS.put("מבינסאש", "מַבְיִנְסָאש");
        NIKUD_WORDS.put("קאעדין", "קָאעְדִין");
        NIKUD_WORDS.put("עארפין", "עַארְפִין");
        NIKUD_WORDS.put("ראיחין", "רַאיְחִין");
        NIKUD_WORDS.put("חאסס", "חָאסֵס");
        NIKUD_WORDS.put("סאמע", "סָאמֵע");
        NIKUD_WORDS.put("פאכר", "פָאכֵר");
        NIKUD_WORDS.put("שלונך", "שְׁלוֹנַךְ");
        NIKUD_WORDS.put("שח׳בארך", "שַׁחְ׳בָּארַךְ");
        NIKUD_WORDS.put("זין", "זֵין");
        NIKUD_WORDS.put("דאבא", "דָאבָּא");
        NIKUD_WORDS.put("בע׳ית", "בְּעִ׳ית");
        NIKUD_WORDS.put("כידאיר", "כִּידַאיֵר");
        NIKUD_WORDS.put("מזיאן", "מַזְיָאן");
        NIKUD_WORDS.put("עלאש", "עַלָאש");
        NIKUD_WORDS.put("שחאל", "שְׁחָאל");
        NIKUD_WORDS.put("בסמת", "בַּסְמִת");
        NIKUD_WORDS.put("למסת", "לַמְסִת");
        NIKUD_WORDS.put("רקצת", "רַקְצִת");
        NIKUD_WORDS.put("דייעתיני", "דַיַּעְתִינִי");
        NIKUD_WORDS.put("אג׳א", "אִגָ׳א");
        NIKUD_WORDS.put("ג׳א", "גַ׳א");
        NIKUD_WORDS.put("ג׳ינא", "גִ׳ינָא");
        NIKUD_WORDS.put("אג׳ינא", "אִגִ׳ינָא");
        NIKUD_WORDS.put("אסתנית", "אִסְתַנֵּית");
        NIKUD_WORDS.put("אפתכרת", "אִפְתַכַרְת");
        NIKUD_WORDS.put("בתנסא", "בִּתִנְסָא");
        NIKUD_WORDS.put("יבכי", "יִבְכִּי");
        NIKUD_WORDS.put("כתבנא", "כַּתַבְנָא");
        NIKUD_WORDS.put("שופנא", "שׁוּפְנָא");
        NIKUD_WORDS.put("מנכתיב", "מִנִכְתִב");
        NIKUD_WORDS.put("מנרוח", "מִנְרוּח");
        NIKUD_WORDS.put("מנשוף", "מִנְשׁוּף");
        NIKUD_WORDS.put("מנסמע", "מִנִסְמַע");
        NIKUD_WORDS.put("בערף", "בַּעְרִף");
        NIKUD_WORDS.put("ברוח", "בִּרּוּח");
        NIKUD_WORDS.put("ביכתיבלי", "בִּיכְתִיבְלִי");
        NIKUD_WORDS.put("בתכתיבלי", "בִּתִכְתִיבְלִי");
        NIKUD_WORDS.put("אכתבלי", "אִכְתִבְלִי");
        NIKUD_WORDS.put("קוללי", "קוּלִּלִי");
        NIKUD_WORDS.put("קאללי", "קָאלִּלִי");
        NIKUD_WORDS.put("כתבלי", "כַּתַבְּלִי");
        NIKUD_WORDS.put("עמללי", "עַמַלְּלִי");
        NIKUD_WORDS.put("ע׳נאלי", "עַ׳נָּאלִי");
        NIKUD_WORDS.put("חכאלי", "חַכָּאלִי");
        NIKUD_WORDS.put("שופנאה", "שׁוּפְנָאה");
        NIKUD_WORDS.put("שופנאהא", "שׁוּפְנָאהָא");
        NIKUD_WORDS.put("ערפנאה", "עַרַפְנָאה");
        NIKUD_WORDS.put("חבנאה", "חַבְנָאה");
        NIKUD_WORDS.put("בחיבכום", "בַּחִיבְּכוּם");
        NIKUD_WORDS.put("שופתכון", "שֻׁפְתְכוּן");
        NIKUD_WORDS.put("תלאת", "תַלָאת");
        NIKUD_WORDS.put("ארבע", "אַרְבַּע");
        NIKUD_WORDS.put("ח׳מס", "חַ׳מְס");
        NIKUD_WORDS.put("עשר", "עַשְׁר");
        NIKUD_WORDS.put("אלאוול", "אַלְאַוַּל");
        NIKUD_WORDS.put("אתאני", "אַתָּאנִי");
        NIKUD_WORDS.put("אתאלת", "אַתָּאלֵת");
        NIKUD_WORDS.put("אראבע", "אַרָּאבֵע");
        NIKUD_WORDS.put("אלח׳אמס", "אַלְחָ׳אמֵס");
        NIKUD_WORDS.put("אח׳ר", "אַחֵ׳ר");
        NIKUD_WORDS.put("תאני", "תָּאנִי");
        NIKUD_WORDS.put("הלא", "הַלָא");
        NIKUD_WORDS.put("תוא", "תַוָּא");
        NIKUD_WORDS.put("בעדי", "בַעְדִי");
        NIKUD_WORDS.put("בעדך", "בַעְדַךְ");
        NIKUD_WORDS.put("בעדו", "בַעְדוּ");
        NIKUD_WORDS.put("בעדהא", "בַעְדְהָא");
        NIKUD_WORDS.put("בעדנא", "בַעְדְנָא");
        NIKUD_WORDS.put("בעדכום", "בַעְדְכוּם");
        NIKUD_WORDS.put("בעדהום", "בַעְדְהוּם");
        NIKUD_WORDS.put("לסאתך", "לִסָּאתַךְ");
        NIKUD_WORDS.put("לסאתו", "לִסָּאתוּ");
        NIKUD_WORDS.put("לסאתהא", "לִסָּאתְהָא");
        NIKUD_WORDS.put("לסאתנא", "לִסָּאתְנָא");
        NIKUD_WORDS.put("וחשתיני", "וַחַשְׁתִינִי");
        NIKUD_WORDS.put("וחשני", "וַחַשְׁנִי");
        NIKUD_WORDS.put("וחשתינא", "וַחַשְׁתִינָא");
        NIKUD_WORDS.put("פאכרני", "פָאכִרְנִי");
        NIKUD_WORDS.put("שלונהא", "שְׁלוֹנְהָא");
        NIKUD_WORDS.put("שלונהום", "שְׁלוֹנְהוּם");
        NIKUD_WORDS.put("שח׳בארהא", "שְׁחְ׳בָּארְהָא");
        NIKUD_WORDS.put("יאלע׳אלי", "יַאלְעָ׳אלִי");
        NIKUD_WORDS.put("בע׳יתך", "בְּעִ׳יתַךְ");
        NIKUD_WORDS.put("נשופך", "נְשׁוּפַךְ");
        NIKUD_WORDS.put("סאלינא", "סָאלִינָא");
        NIKUD_WORDS.put("האדי", "הָאדִי");
        NIKUD_WORDS.put("נג׳י", "נְגִ׳י");
        NIKUD_WORDS.put("נמשי", "נְמְשִׁי");
        NIKUD_WORDS.put("אסתע׳פרת", "אִסְתַעְ׳פַרְת");
        NIKUD_WORDS.put("אסתעג׳לת", "אִסְתַעְגַ׳לְת");
        NIKUD_WORDS.put("אסתקבלת", "אִסְתַקְבַּלְת");
        NIKUD_WORDS.put("אשתקת", "אִשְׁתַקְת");
        NIKUD_WORDS.put("אשתאקת", "אִשְׁתָאקְת");
        NIKUD_WORDS.put("אחתג׳ת", "אִחְתַגְ׳ת");
        NIKUD_WORDS.put("אחתאג׳ך", "אִחְתָאגַ׳ךְ");
        NIKUD_WORDS.put("אח׳תרת", "אִחְ׳תַרְת");
        NIKUD_WORDS.put("אח׳תרתך", "אִחְ׳תַרְתַךְ");
        NIKUD_WORDS.put("אנתזרת", "אִנְתַזַרְת");
        NIKUD_WORDS.put("אינתזרני", "אִנְתַזִרְנִי");
        NIKUD_WORDS.put("אעתרפת", "אִעְתַרַפְת");
        NIKUD_WORDS.put("אנכסרת", "אִנְכַסַרְת");
        NIKUD_WORDS.put("אנג׳רחת", "אִנְגַ׳רַחְת");
        NIKUD_WORDS.put("אנזלמת", "אִנְזַלַמְת");
        NIKUD_WORDS.put("דחיכנא", "דִחִכְנָא");
        NIKUD_WORDS.put("ידחך", "יִדְחַך");
        NIKUD_WORDS.put("זהרת", "זַהְרַת");
        NIKUD_WORDS.put("יזהר", "יִזְהַר");
        NIKUD_WORDS.put("זלמת", "זַלַמְת");
        NIKUD_WORDS.put("זנית", "זַנֵּית");
        NIKUD_WORDS.put("נזרת", "נַזַרְת");
        NIKUD_WORDS.put("ינזור", "יַנְזוּר");
        NIKUD_WORDS.put("נזרתך", "נַזְרִתַךְ");
        NIKUD_WORDS.put("מחביתוש", "מַחַבֵּיתּוּש");
        NIKUD_WORDS.put("מסמעתוש", "מַסְמִעְתּוּש");
        NIKUD_WORDS.put("מנסיתוש", "מַנְסִיתּוּשׁ");
        NIKUD_WORDS.put("מכתבתוש", "מַכְתַבְתּוּש");
        NIKUD_WORDS.put("מקולתוש", "מַקוּלְתּוּשׁ");
        NIKUD_WORDS.put("מעמלתוש", "מַעְמַלְתּוּש");
        NIKUD_WORDS.put("מע׳ניתוש", "מַעַ׳נִּיתּוּש");
        NIKUD_WORDS.put("מהוש", "מַהוּש");
        NIKUD_WORDS.put("מהיש", "מַהִישׁ");
        NIKUD_WORDS.put("מפיש", "מַפִישׁ");
        // 55.8: כינוי ـه כפי ששרים, בניקוד פיוטים
        NIKUD_WORDS.put("ע׳ירו", "עֵ׳ירוּ");
        NIKUD_WORDS.put("זיו", "זַיּוּ");
        NIKUD_WORDS.put("פרחו", "פַרְחוּ");
        NIKUD_WORDS.put("וחזנו", "וְחֻזְנוּ");
        NIKUD_WORDS.put("דמעו", "דַמְעוּ");
        NIKUD_WORDS.put("אבנו", "אִבְנוּ");
        NIKUD_WORDS.put("צדיקו", "צַדִיקוּ");
        NIKUD_WORDS.put("רפיקו", "רַפִיקוּ");
        NIKUD_WORDS.put("קמרו", "קַמַרוּ");
        NIKUD_WORDS.put("ושמסו", "וְשַמְסוּ");
        NIKUD_WORDS.put("סלאמו", "סַלַאמוּ");
        NIKUD_WORDS.put("נזרו", "נַזַרוּ");
        NIKUD_WORDS.put("ספרו", "סַפַרוּ");
        NIKUD_WORDS.put("הג׳רו", "הַגְ׳רוּ");
        NIKUD_WORDS.put("לילו", "לֵילוּ");
        NIKUD_WORDS.put("נג׳מו", "נַגְ׳מוּ");
        NIKUD_WORDS.put("עדוו", "עַדוּוּ");
        NIKUD_WORDS.put("ביחיבני", "בִּיחִיבְּנִי");
        NIKUD_WORDS.put("בתחיבני", "בִּתְחִיבְּנִי");
        NIKUD_WORDS.put("בנחיבך", "בַּנְחִיבְּךְ");
        NIKUD_WORDS.put("ביע׳נילי", "בִּיעַ׳נִּילִי");
        NIKUD_WORDS.put("סרך", "סִרַּךְ");
        NIKUD_WORDS.put("קלבך", "קַלְבַּךְ");
        NIKUD_WORDS.put("עינך", "עֵינַךְ");
        NIKUD_WORDS.put("מבארח", "מְבָּארִח");
        NIKUD_WORDS.put("משופתש", "מַשׁוּפְתִש");
        NIKUD_WORDS.put("מע׳ניתש", "מַעַ׳נִּיתִש");
        // 50.6: ניקוד פיוטים לצורות 50.6, בלי דגש מדומה;
        // חִכַאיִת גַּרְמִי נשמר, ض=ד ظ=ז.
        NIKUD_WORDS.put("האולו", "הָאוּלוּ"); NIKUD_WORDS.put("האולהא", "הָאוּלְהָא");
        NIKUD_WORDS.put("האכלימך", "הָאכַלִּימַךְ"); NIKUD_WORDS.put("האכלימהא", "הָאכַלִּימְהָא");
        NIKUD_WORDS.put("האשופהא", "הָאשׁוּפְהָא"); NIKUD_WORDS.put("האסתנאהא", "הָאסְתַנָּאהָא");
        NIKUD_WORDS.put("האנסאהא", "הָאנְסָאהָא"); NIKUD_WORDS.put("האסיבהא", "הָאסִיבְהָא");
        NIKUD_WORDS.put("בסתנאך", "בַּסְתַנָּאךְ"); NIKUD_WORDS.put("בסתנאהא", "בַּסְתַנָּאהָא");
        NIKUD_WORDS.put("בכלימך", "בַּכַלִּימַךְ"); NIKUD_WORDS.put("בכלימהא", "בַּכַלִּימְהָא");
        NIKUD_WORDS.put("באולך", "בָּאוּלַךְ"); NIKUD_WORDS.put("באולו", "בָּאוּלוּ");
        NIKUD_WORDS.put("בשופך", "בַּשׁוּפַךְ"); NIKUD_WORDS.put("בשופהא", "בַּשׁוּפְהָא");
        NIKUD_WORDS.put("בעארפך", "בַּעַארְפַךְ"); NIKUD_WORDS.put("בעארפהא", "בַּעַארְפְהָא");
        NIKUD_WORDS.put("בתכלמיני", "בִּתְכַלְּמִינִי"); NIKUD_WORDS.put("בתחיביני", "בִּתְחִיבִּינִי");
        NIKUD_WORDS.put("כלמתיני", "כַּלַמְתִינִי"); NIKUD_WORDS.put("סבתיני", "סִבְתִינִי");
        NIKUD_WORDS.put("וחשתך", "וַחַשְׁתַךְ"); NIKUD_WORDS.put("וחשתהא", "וַחַשְׁתְהָא");
        NIKUD_WORDS.put("פאכראך", "פַאכְרָאךְ"); NIKUD_WORDS.put("פאכראה", "פַאכְרָאה");
        NIKUD_WORDS.put("נסיאך", "נַסְיָאךְ"); NIKUD_WORDS.put("עארפאך", "עַארְפָאךְ");
        NIKUD_WORDS.put("שאיפאך", "שַׁאיְפָאךְ"); NIKUD_WORDS.put("סאמעאך", "סַאמְעָאךְ");
        NIKUD_WORDS.put("עארפך", "עַארְפַךְ"); NIKUD_WORDS.put("עארפהא", "עַארְפְהָא");
        NIKUD_WORDS.put("שאיפך", "שַׁאיְפַךְ"); NIKUD_WORDS.put("שאיפהא", "שַׁאיְפְהָא");
        NIKUD_WORDS.put("סאמעך", "סַאמְעַךְ"); NIKUD_WORDS.put("סאמעהא", "סַאמְעְהָא");
        NIKUD_WORDS.put("מסתניך", "מִסְתַנִּיךְ"); NIKUD_WORDS.put("מסתניהא", "מִסְתַנִּיהָא");
        NIKUD_WORDS.put("מסתניאך", "מִסְתַנְּיָאךְ"); NIKUD_WORDS.put("מסתניאהא", "מִסְתַנְּיָאהָא");
        NIKUD_WORDS.put("ראג׳עלך", "רַאגְ׳עַלַךְ"); NIKUD_WORDS.put("ראג׳עלו", "רַאגְ׳עַלוּ");
        NIKUD_WORDS.put("ג׳אילך", "גַ׳איְלַךְ"); NIKUD_WORDS.put("ג׳אילו", "גַ׳איְלוּ");
        NIKUD_WORDS.put("ג׳אילהא", "גַ׳איְלְהָא"); NIKUD_WORDS.put("ראיחלך", "רַאיִחְלַךְ");
        NIKUD_WORDS.put("מנשופך", "מִנְשׁוּפַךְ"); NIKUD_WORDS.put("מנסמעך", "מִנִסְמַעַךְ");
        NIKUD_WORDS.put("מנכתיבלך", "מִנִכְתִיבְלַךְ"); NIKUD_WORDS.put("וינהא", "וֵינְהָא");
        NIKUD_WORDS.put("וינהום", "וֵינְהוּם"); NIKUD_WORDS.put("כרמאלך", "כַּרְמָאלַךְ");
        NIKUD_WORDS.put("כרמאלהא", "כַּרְמָאלְהָא"); NIKUD_WORDS.put("כרמאלי", "כַּרְמָאלִי");
        NIKUD_WORDS.put("משאנך", "מִשָׁאנַךְ"); NIKUD_WORDS.put("משאנהא", "מִשָׁאנְהָא");
        NIKUD_WORDS.put("לעיונך", "לַעְיוּנַךְ"); NIKUD_WORDS.put("לעיונהא", "לַעְיוּנְהָא");
        NIKUD_WORDS.put("דח׳ילך", "דַחִ׳ילַךְ"); NIKUD_WORDS.put("אחיבץ׳", "אַחִיבְּץ׳");
        NIKUD_WORDS.put("שלונץ׳", "שְׁלוֹנְץ׳"); NIKUD_WORDS.put("אח׳בארץ׳", "אַחְ׳בָּארְץ׳");
        NIKUD_WORDS.put("וינץ׳", "וֵינְץ׳"); NIKUD_WORDS.put("קלבץ׳", "קַלְבְּץ׳");
        NIKUD_WORDS.put("עיונץ׳", "עְיוּנְץ׳"); NIKUD_WORDS.put("תדרי", "תִדְרִי");
        NIKUD_WORDS.put("תדרין", "תִדְרִין"); NIKUD_WORDS.put("אדרי", "אַדְרִי");
        NIKUD_WORDS.put("שביך", "שְׁבִּיךְ"); NIKUD_WORDS.put("שביץ׳", "שְׁבִּיץ׳");
        NIKUD_WORDS.put("כנבע׳יהא", "כַּנְבַּעְ׳יהָא"); NIKUD_WORDS.put("תוחשתך", "תְוַחַּשְׁתַךְ");
        NIKUD_WORDS.put("מולאתי", "מוּלָאתִי"); NIKUD_WORDS.put("עינינא", "עֵינֵינָא");
        NIKUD_WORDS.put("עיניכום", "עֵינֵיכוּם"); NIKUD_WORDS.put("עיניהום", "עֵינֵיהוּם");
        NIKUD_WORDS.put("אידינא", "אִידֵינָא"); NIKUD_WORDS.put("אידיכום", "אִידֵיכוּם");
        NIKUD_WORDS.put("חכאיתין", "חִכַאיִתֵין"); NIKUD_WORDS.put("כלמתין", "כִּלְמִתֵין");
        NIKUD_WORDS.put("ח׳טוותין", "חַ׳טְוִתֵין"); NIKUD_WORDS.put("ארג׳עלי", "אִרְגַ׳עְלִי");
        NIKUD_WORDS.put("ארג׳עילי", "אִרְגַ׳עִילִי"); NIKUD_WORDS.put("קולולי", "קוּלוּלִי");
        NIKUD_WORDS.put("אסמעוני", "אִסְמַעוּנִי"); NIKUD_WORDS.put("כלמוני", "כַּלִּמוּנִי");
        NIKUD_WORDS.put("שופוני", "שׁוּפוּנִי"); NIKUD_WORDS.put("סיבוני", "סִיבוּנִי");
        NIKUD_WORDS.put("אסתנוני", "אִסְתַנּוּנִי"); NIKUD_WORDS.put("ארג׳עולי", "אִרְגַ׳עוּלִי");
        NIKUD_WORDS.put("תעאלאלי", "תַעַאלָאלִי"); NIKUD_WORDS.put("ג׳נבי", "גַ׳נְבִּי");
        NIKUD_WORDS.put("ח׳ליך", "חַ׳לִּיךְ"); NIKUD_WORDS.put("ח׳ליכי", "חַ׳לִּיכִי");
        NIKUD_WORDS.put("מבחיבכיש", "מַבְחִיבְּכִּישׁ"); NIKUD_WORDS.put("מבערפש", "מַבַּעְרִפְשׁ");
        NIKUD_WORDS.put("התשופיני", "הַתְשׁוּפִינִי"); NIKUD_WORDS.put("התסמעיני", "הַתִסְמַעִינִי");
        NIKUD_WORDS.put("התכלמיני", "הַתְכַלְּמִינִי"); NIKUD_WORDS.put("הנשופך", "הַנְשׁוּפַךְ");
        NIKUD_WORDS.put("הנסמעך", "הַנִסְמַעַךְ"); NIKUD_WORDS.put("הנכלימך", "הַנְכַלִּימַךְ");
        NIKUD_WORDS.put("היישופך", "הַיִּישׁוּפַךְ"); NIKUD_WORDS.put("היישופהא", "הַיִּישׁוּפְהָא");
        NIKUD_WORDS.put("הייסמעך", "הַיִיסְמַעַךְ"); NIKUD_WORDS.put("הייכלימך", "הַיִּיכַלִּימַךְ");
        NIKUD_WORDS.put("היירג׳עלי", "הַיִּירְגַ׳עְלִי"); NIKUD_WORDS.put("התרג׳עלי", "הַתִרְגַ׳עְלִי");
        NIKUD_WORDS.put("הנרג׳עלך", "הַנִרְגַ׳עְלַךְ"); NIKUD_WORDS.put("ביחיבוני", "בִּיחִיבּוּנִי");
        NIKUD_WORDS.put("בישופוני", "בִּישׁוּפוּנִי"); NIKUD_WORDS.put("ביסמעוני", "בִּיסְמַעוּנִי");
        NIKUD_WORDS.put("ביכלמוני", "בִּיכַלְּמוּנִי"); NIKUD_WORDS.put("בנשופך", "בַּנְשׁוּפַךְ");
        NIKUD_WORDS.put("בנסמעך", "בַּנִסְמַעַךְ"); NIKUD_WORDS.put("בנכלימך", "בַּנְכַלִּימַךְ");
        NIKUD_WORDS.put("בתחיבוני", "בִּתְחִיבּוּנִי"); NIKUD_WORDS.put("בתשופוני", "בִּתְשׁוּפוּנִי");
        NIKUD_WORDS.put("האקדר", "הָאקְדַר"); NIKUD_WORDS.put("האערף", "הָאעְרִף");
        NIKUD_WORDS.put("יאך", "יָּאךְ"); NIKUD_WORDS.put("יאהא", "יָּאהָא");
        NIKUD_WORDS.put("שו", "שׁוּ"); NIKUD_WORDS.put("בכתיבלך", "בַּכְתִיבְלַךְ");
        NIKUD_WORDS.put("חיבך", "חִיבַּךְ"); NIKUD_WORDS.put("שופך", "שׁוּפַךְ");
        NIKUD_WORDS.put("ארג׳עלך", "אִרְגַ׳עְלַךְ");
        NIKUD_WORDS.put("לקלבך", "לְקַלְבַּךְ"); NIKUD_WORDS.put("אגדר", "אַגְדַר");
        NIKUD_WORDS.put("אבד", "אַבַּד"); NIKUD_WORDS.put("בעד", "בַּעְד");
        NIKUD_WORDS.put("רוחי", "רוּחִי"); NIKUD_WORDS.put("ביך", "בִּיךְ");
        NIKUD_WORDS.put("ביץ׳", "בִּיץ׳"); NIKUD_WORDS.put("תריד", "תְרִיד");
        NIKUD_WORDS.put("ליש", "לֵישׁ"); NIKUD_WORDS.put("תבכי", "תִבְכִּי");
        NIKUD_WORDS.put("פדאך", "פִדָאךְ"); NIKUD_WORDS.put("כנבע׳יך", "כַּנְבַּעְ׳יךְ");
        NIKUD_WORDS.put("בזאף", "בְּזָאף"); NIKUD_WORDS.put("בע׳יתש", "בְּעִ׳יתְשׁ");
        NIKUD_WORDS.put("כנבע׳יש", "כַּנְבַּעְ׳ישׁ"); NIKUD_WORDS.put("בע׳יתי", "בְּעִ׳יתִי");
        NIKUD_WORDS.put("פין", "פֵין"); NIKUD_WORDS.put("כונתי", "כּוּנְתִי");
        NIKUD_WORDS.put("משיתי", "מְשִׁיתִי"); NIKUD_WORDS.put("ע׳אדי", "עַ׳אדִי");
        NIKUD_WORDS.put("נרג׳ע", "נִרְגַ׳ע"); NIKUD_WORDS.put("נקדרש", "נִקְדַרְשׁ");
        NIKUD_WORDS.put("חקיקת", "חַקִיקַת"); NIKUD_WORDS.put("סעאדת", "סַעָאדַת");
        NIKUD_WORDS.put("אלחכאיה", "אַלְחִכַאיָה"); NIKUD_WORDS.put("אלעומר", "אַלְעוּמְר");
        NIKUD_WORDS.put("תעאלי", "תַעָאלִי"); NIKUD_WORDS.put("קרב", "קַרֵּב");
        NIKUD_WORDS.put("מיני", "מִינִּי"); NIKUD_WORDS.put("קרבי", "קַרְבִּי");
        // 53.4: طمني בניקוד כפי ששרים; ليّا/بيّا/فيّا נשארות
        // בניקוד הנעול לַיָּא/בַּיָּא/פַיָּא, גם עם ו תחילית.
        NIKUD_WORDS.put("טמני", "טַמִּנִּי");
        NIKUD_WORDS.put("וביא", "וַבַּיָּא"); NIKUD_WORDS.put("ופיא", "וַפַיָּא");
        NIKUD_WORDS.put("וליא", "וַלַיָּא");
        NIKUD_WORDS.put("עני", "עַנִּי"); NIKUD_WORDS.put("בועד", "בֻּוּעְד");
        NIKUD_WORDS.put("בועדי", "בֻּוּעְדִי"); NIKUD_WORDS.put("מנסיתכש", "מַנְסִיתְכַּשׁ");
        NIKUD_WORDS.put("מסבתכש", "מַסִבְתְכַּשׁ"); NIKUD_WORDS.put("מכלמתכש", "מַכַלַּמְתְכַּשׁ");
        NIKUD_WORDS.put("מחביתכש", "מַחַבֵּיתְכַּשׁ"); NIKUD_WORDS.put("מחביתכיש", "מַחַבֵּיתְכִּישׁ");
        NIKUD_WORDS.put("נאסיך", "נָאסִיךְ"); NIKUD_WORDS.put("נסיתך", "נְסִיתַךְ");
        NIKUD_WORDS.put("אבדן", "אַבַדַן"); NIKUD_WORDS.put("שתריד", "שְׁתְרִיד");
        // 50.7: ניקוד פיוטים לצורות 50.7, בלי דגש מדומה;
        // חִכַאיִת גַּרְמִי נשמר, ض=ד ظ=ז.
        NIKUD_WORDS.put("האחיבהום", "הָאחִיבְּהוּם"); NIKUD_WORDS.put("האחיבכום", "הָאחִיבְּכוּם");
        NIKUD_WORDS.put("האחיבכו", "הָאחִיבְּכוּ"); NIKUD_WORDS.put("חאולך", "חָאוּלַךְ");
        NIKUD_WORDS.put("חאולהא", "חָאוּלְהָא"); NIKUD_WORDS.put("האוללי", "הָאוּלִּלִי");
        NIKUD_WORDS.put("חאוללי", "חָאוּלִּלִי"); NIKUD_WORDS.put("חאכלימך", "חָאכַלִּימַךְ");
        NIKUD_WORDS.put("האכלימהום", "הָאכַלִּימְהוּם"); NIKUD_WORDS.put("האכלימכו", "הָאכַלִּימְכוּ");
        NIKUD_WORDS.put("האכלימכום", "הָאכַלִּימְכוּם"); NIKUD_WORDS.put("האולכו", "הָאוּלְכוּ");
        NIKUD_WORDS.put("האשופכו", "הָאשׁוּפְכוּ"); NIKUD_WORDS.put("האסמעכו", "הָאסְמַעְכוּ");
        NIKUD_WORDS.put("האסתנאכו", "הָאסְתַנָּאכוּ"); NIKUD_WORDS.put("האכתבלו", "הָאכְתֵבְלוּ");
        NIKUD_WORDS.put("בחיבכו", "בַּחִיבְּכוּ"); NIKUD_WORDS.put("ביחיבכו", "בִּיחִיבְּכוּ");
        NIKUD_WORDS.put("בתחיבכו", "בִּתְחִיבְּכוּ"); NIKUD_WORDS.put("בנחיבכו", "בַּנְחִיבְּכוּ");
        NIKUD_WORDS.put("עיונכו", "עְיוּנְכוּ"); NIKUD_WORDS.put("קלבכו", "קַלְבְּכוּ");
        NIKUD_WORDS.put("מעאכו", "מַעָאכוּ"); NIKUD_WORDS.put("ליכו", "לִיכוּ");
        NIKUD_WORDS.put("פיכו", "פִיכוּ"); NIKUD_WORDS.put("עליכו", "עַלֵיכוּ");
        NIKUD_WORDS.put("עינדכו", "עִנְדְכּוּ"); NIKUD_WORDS.put("שופתכו", "שׁוּפְתְכוּ");
        NIKUD_WORDS.put("חביתכו", "חַבֵּיתְכוּ"); NIKUD_WORDS.put("כתבתכו", "כַּתַבְתְכוּ");
        NIKUD_WORDS.put("סמיעתכו", "סְמִיעְתְכוּ"); NIKUD_WORDS.put("מבנסאכש", "מַבְנְסָאכְּשׁ");
        NIKUD_WORDS.put("מערפתכש", "מַעְרַפְתַכְּשׁ"); NIKUD_WORDS.put("מחביתהומש", "מַחַבֵּיתְהוּמְשׁ");
        NIKUD_WORDS.put("משופתכוש", "מַשׁוּפְתְכוּשׁ"); NIKUD_WORDS.put("סבתהא", "סַבְּתַהָא");
        NIKUD_WORDS.put("סבתו", "סַבְּתוּ"); NIKUD_WORDS.put("סבתהום", "סַבְּתְהוּם");
        NIKUD_WORDS.put("סבתכו", "סַבְּתְכוּ"); NIKUD_WORDS.put("שפתיהא", "שְׁפָתֵיהָא");
        NIKUD_WORDS.put("שפתיה", "שְׁפָתֵיה"); NIKUD_WORDS.put("סמיעתך", "סְמִיעְתַךְ");
        NIKUD_WORDS.put("סמיעתהא", "סְמִיעְתְהָא"); NIKUD_WORDS.put("עריפתהא", "עִרִיפְתְהָא");
        NIKUD_WORDS.put("כלמתך", "כַּלַמְתַךְ"); NIKUD_WORDS.put("נסיתהא", "נְסִיתְהָא");
        NIKUD_WORDS.put("קאבלתך", "קָאבִלְתַךְ"); NIKUD_WORDS.put("קאבלתהא", "קָאבִלְתְהָא");
        NIKUD_WORDS.put("שופני", "שׁוּפְנִי"); NIKUD_WORDS.put("ארג׳עיני", "אִרְגַ׳עִינִי");
        NIKUD_WORDS.put("פאכראכי", "פַאכְרָאכִי"); NIKUD_WORDS.put("נסיאכי", "נַסְיָאכִי");
        NIKUD_WORDS.put("מסתניאכי", "מִסְתַנְּיָאכִי"); NIKUD_WORDS.put("שאיפאכי", "שַׁאיְפָאכִי");
        NIKUD_WORDS.put("עארפאכי", "עַארְפָאכִי"); NIKUD_WORDS.put("סאמעאכי", "סַאמְעָאכִי");
        NIKUD_WORDS.put("מסתניכי", "מִסְתַנִּיכִי"); NIKUD_WORDS.put("מנבכי", "מְנִבְכִּי");
        NIKUD_WORDS.put("מנדחך", "מְנִדְחַך"); NIKUD_WORDS.put("מנסתנא", "מְנִסְתַנָּא");
        NIKUD_WORDS.put("מנשופהא", "מִנְשׁוּפְהָא"); NIKUD_WORDS.put("מנסמעהא", "מְנִסְמַעְהָא");
        NIKUD_WORDS.put("מנכתיבהא", "מְנִכְתִיבְהָא"); NIKUD_WORDS.put("מנרג׳ע", "מְנִרְגַ׳ע");
        NIKUD_WORDS.put("מנסאפר", "מְנִסָאפֵר"); NIKUD_WORDS.put("מננאם", "מְנִנָאם");
        NIKUD_WORDS.put("מנלעב", "מְנִלְעַב"); NIKUD_WORDS.put("מנצחא", "מְנִצְחָא");
        NIKUD_WORDS.put("מנחיב", "מְנִחִיבּ"); NIKUD_WORDS.put("מנחיבך", "מְנִחִיבַּךְ");
        NIKUD_WORDS.put("מנחיבהא", "מְנִחִיבַּהָא"); NIKUD_WORDS.put("יאכי", "יָּאכִי");
        NIKUD_WORDS.put("יאכון", "יָּאכוּן"); NIKUD_WORDS.put("יאהון", "יָּאהוּן");
        NIKUD_WORDS.put("יח׳לילי", "יְחַ׳לִּילִי"); NIKUD_WORDS.put("יח׳ליך", "יְחַ׳לִּיךְ");
        NIKUD_WORDS.put("יח׳ליכי", "יְחַ׳לִּיכִי"); NIKUD_WORDS.put("יח׳ליהא", "יְחַ׳לִּיהָא");
        NIKUD_WORDS.put("יח׳לינא", "יְחַ׳לִּינָא"); NIKUD_WORDS.put("לסאתכום", "לִסָּאתְכוּם");
        NIKUD_WORDS.put("לסאתהום", "לִסָּאתְהוּם"); NIKUD_WORDS.put("ח׳ליכון", "חַ׳לִּיכוּן");
        NIKUD_WORDS.put("ח׳ליהום", "חַ׳לִּיהוּם"); NIKUD_WORDS.put("ח׳ליהא", "חַ׳לִּיהָא");
        NIKUD_WORDS.put("ח׳לינא", "חַ׳לִּינָא"); NIKUD_WORDS.put("רוחצ׳", "רוּחְץ׳");
        NIKUD_WORDS.put("עומרצ׳", "עוּמְרִצ׳"); NIKUD_WORDS.put("אידצ׳", "אִידְץ׳");
        NIKUD_WORDS.put("וג׳הצ׳", "וַגְ׳הְץ׳"); NIKUD_WORDS.put("קלבצ׳", "קַלְבְּץ׳");
        NIKUD_WORDS.put("חביבצ׳", "חַבִּיבְּץ׳"); NIKUD_WORDS.put("עינצ׳", "עֵינְץ׳");
        NIKUD_WORDS.put("שעערצ׳", "שַׁעְעַרְץ׳"); NIKUD_WORDS.put("ח׳דצ׳", "חַ׳דְּץ׳");
        NIKUD_WORDS.put("רג׳לצ׳", "רִגְ׳לְץ׳"); NIKUD_WORDS.put("דחקתצ׳", "דַחְקַתְץ׳");
        NIKUD_WORDS.put("קלבי", "קַלְבִּי"); NIKUD_WORDS.put("ארידך", "אַרִידַךְ");
        NIKUD_WORDS.put("ארידהא", "אַרִידְהָא"); NIKUD_WORDS.put("ארידו", "אַרִידוּ");
        NIKUD_WORDS.put("תרידני", "תְרִידְנִי"); NIKUD_WORDS.put("ירידני", "יְרִידְנִי");
        NIKUD_WORDS.put("נרידך", "נְרִידַךְ"); NIKUD_WORDS.put("וינך", "וֵינַךְ");
        NIKUD_WORDS.put("שקו", "שְׁקוּ"); NIKUD_WORDS.put("מאכו", "מָאכוּ");
        NIKUD_WORDS.put("דיאלי", "דְיָאלִי");
        NIKUD_WORDS.put("דיאלך", "דְיָאלַךְ"); NIKUD_WORDS.put("דיאלהא", "דְיָאלְהָא");
        NIKUD_WORDS.put("דיאלנא", "דְיָאלְנָא"); NIKUD_WORDS.put("דיאלכום", "דְיָאלְכוּם");
        NIKUD_WORDS.put("דיאלהום", "דְיָאלְהוּם"); NIKUD_WORDS.put("כנבע׳י", "כַּנְבַּעְ׳י");
        NIKUD_WORDS.put("כתבע׳י", "כַּתְבַּעְ׳י"); NIKUD_WORDS.put("כיבע׳י", "כִּיבַּעְ׳י");
        NIKUD_WORDS.put("כנבע׳יו", "כַּנְבַּעְ׳יוּ"); NIKUD_WORDS.put("כתבע׳יו", "כַּתְבַּעְ׳יוּ");
        NIKUD_WORDS.put("כיבע׳יו", "כִּיבַּעְ׳יוּ"); NIKUD_WORDS.put("בע׳ינא", "בְּעִ׳ינָא");
        NIKUD_WORDS.put("בע׳יתו", "בְּעִ׳יתוּ"); NIKUD_WORDS.put("תוחשת", "תְוַחַּשְׁת");
        NIKUD_WORDS.put("תוחשתי", "תְוַחַּשְׁתִי"); NIKUD_WORDS.put("תוחשנא", "תְוַחַּשְׁנָא");
        NIKUD_WORDS.put("נתוחש", "נְתְוַחַּשׁ"); NIKUD_WORDS.put("נתוחשך", "נְתְוַחַּשְׁך");
        NIKUD_WORDS.put("כתוחש", "כַּתְוַחַּשׁ"); NIKUD_WORDS.put("צאפי", "צָאפִי");
        NIKUD_WORDS.put("מנין", "מְנִין"); NIKUD_WORDS.put("לאש", "לָאשׁ");
        NIKUD_WORDS.put("באש", "בָּאשׁ"); NIKUD_WORDS.put("חית", "חִית");
        NIKUD_WORDS.put("מלי", "מְלִי"); NIKUD_WORDS.put("דימא", "דִּימָא");
        NIKUD_WORDS.put("באקי", "בָּאקִי"); NIKUD_WORDS.put("מאזאל", "מָאזָאל");
        NIKUD_WORDS.put("כיפאש", "כִּיפָאשׁ"); NIKUD_WORDS.put("ע׳אדיש", "עַ׳אדִישׁ");
        NIKUD_WORDS.put("שג׳רה", "שַׁגַ׳רָה"); NIKUD_WORDS.put("נח׳לה", "נַחְ׳לָה");
        NIKUD_WORDS.put("זיתונה", "זֵיתוּנָה"); NIKUD_WORDS.put("זעתר", "זַעְתַר");
        NIKUD_WORDS.put("שאי", "שַׁאי"); NIKUD_WORDS.put("סוכר", "סוּכַּר");
        NIKUD_WORDS.put("זית", "זֵית"); NIKUD_WORDS.put("רומאן", "רוּמָּאן");
        NIKUD_WORDS.put("תין", "תִּין"); NIKUD_WORDS.put("תמר", "תַּמְר");
        NIKUD_WORDS.put("שווארע", "שַׁוָּארֵע"); NIKUD_WORDS.put("טורוק", "טוּרוּק");
        NIKUD_WORDS.put("דרוב", "דֻּרוּב"); NIKUD_WORDS.put("זלאל", "זִלָאל");
        NIKUD_WORDS.put("נזראת", "נַזְרָאת"); NIKUD_WORDS.put("רקצה", "רַקְצָה");
        NIKUD_WORDS.put("נע׳מה", "נַעְ׳מָה"); NIKUD_WORDS.put("רנה", "רַנָּה");
        NIKUD_WORDS.put("שפאיף", "שַׁפָאיֵף");
        NIKUD_WORDS.put("סהרה", "סַהְרָה"); NIKUD_WORDS.put("ריחאן", "רֵיחָאן");
        NIKUD_WORDS.put("ד׳כריאת", "דִ׳כְרַיָאת"); NIKUD_WORDS.put("הדייה", "הַדִּיָּה");
        NIKUD_WORDS.put("אומנייה", "אֻמְנִיָּה"); NIKUD_WORDS.put("קדייה", "קַדִּיָּה");
        NIKUD_WORDS.put("הווייה", "הַוִיָּה"); NIKUD_WORDS.put("אלהדייה", "אַלְהַדִּיָּה");
        NIKUD_WORDS.put("אלאומנייה", "אַלְאֻמְנִיָּה"); NIKUD_WORDS.put("אלקדייה", "אַלְקַדִּיָּה");
        NIKUD_WORDS.put("אלהווייה", "אַלְהַוִיָּה"); NIKUD_WORDS.put("אח׳ירה", "אַחִ׳ירָה");
        NIKUD_WORDS.put("אלאח׳ירה", "אַלְאַחִ׳ירָה"); NIKUD_WORDS.put("אולא", "אוּלָא");
        NIKUD_WORDS.put("אלאולא", "אַלְאוּלָא"); NIKUD_WORDS.put("את׳אניה", "אַתָּאנִיָה");
        NIKUD_WORDS.put("חיבהא", "חִיבַּהָא"); NIKUD_WORDS.put("חיבהום", "חִיבְּהוּם");
        NIKUD_WORDS.put("חיבכו", "חִיבְּכוּ"); NIKUD_WORDS.put("כלימך", "כַּלִּימַךְ");
        NIKUD_WORDS.put("כלימהא", "כַּלִּימְהָא"); NIKUD_WORDS.put("כלימהום", "כַּלִּימְהוּם");
        NIKUD_WORDS.put("התחיבך", "הַתְחִיבַּךְ"); NIKUD_WORDS.put("הייחיבך", "הַיִיחִיבַּךְ");
        NIKUD_WORDS.put("התחיבהא", "הַתְחִיבַּהָא"); NIKUD_WORDS.put("הנחיבך", "הַנְחִיבַּךְ");
        NIKUD_WORDS.put("ליהום", "לִיהוּם"); NIKUD_WORDS.put("פיהא", "פִיהָא");
        NIKUD_WORDS.put("פיהום", "פִיהוּם"); NIKUD_WORDS.put("עינדהא", "עִנְדְהָא");
        NIKUD_WORDS.put("עינדכום", "עִנְדְכּוּם"); NIKUD_WORDS.put("עינדהום", "עִנְדְהוּם");
        NIKUD_WORDS.put("מנהום", "מִנְהוּם"); NIKUD_WORDS.put("ענהא", "עַנְהָא");
        NIKUD_WORDS.put("ענהום", "עַנְהוּם"); NIKUD_WORDS.put("ביהא", "בִּיהָא");
        NIKUD_WORDS.put("ביהום", "בִּיהוּם"); NIKUD_WORDS.put("ג׳נבך", "גַ׳נְבַּךְ");
        NIKUD_WORDS.put("ג׳נבהא", "גַ׳נְבְּהָא"); NIKUD_WORDS.put("ג׳נבנא", "גַ׳נְבְּנָא");
        NIKUD_WORDS.put("קודאמך", "קוּדָּאמַךְ"); NIKUD_WORDS.put("קודאמהא", "קוּדָּאמְהָא");
        NIKUD_WORDS.put("וראך", "וַרָאךְ"); NIKUD_WORDS.put("רג׳ליך", "רִגְ׳לֵיךְ");
        NIKUD_WORDS.put("ח׳דיך", "חַ׳דֵּיךְ"); NIKUD_WORDS.put("רג׳ליהא", "רִגְ׳לֵיהָא");
        NIKUD_WORDS.put("אתין", "אַתִּין"); NIKUD_WORDS.put("ותין", "וַתִּין");
        NIKUD_WORDS.put("בתין", "בִּתִּין"); NIKUD_WORDS.put("אתמר", "אַתַּמְר");
        NIKUD_WORDS.put("ותמר", "וַתַּמְר"); NIKUD_WORDS.put("אדרוב", "אַדְּרוּב");
        NIKUD_WORDS.put("ודרוב", "וַדְּרוּב"); NIKUD_WORDS.put("אדאו", "אַדַּאו");
        NIKUD_WORDS.put("ודאו", "וַדַּאו"); NIKUD_WORDS.put("בדאו", "בִּדַּאו");
        NIKUD_WORDS.put("את׳אלת׳ה", "אַתָּאלְתָ׳ה"); NIKUD_WORDS.put("ת׳אלת׳ה", "תָּאלְתָ׳ה");
        NIKUD_WORDS.put("חאסתנאכו", "חָאסְתַנָּאכוּ"); NIKUD_WORDS.put("האנסאכו", "הָאנְסָאכוּ");
        NIKUD_WORDS.put("חאנסאכו", "חָאנְסָאכוּ"); NIKUD_WORDS.put("משופתהומש", "מַשׁוּפְתְהוּמְשׁ");
        NIKUD_WORDS.put("מסמיעתהומש", "מַסְמִיעְתְהוּמְשׁ"); NIKUD_WORDS.put("מעאכון", "מַעָאכוּן");
        NIKUD_WORDS.put("מבחיבכש", "מַבְחִיבְּכַּשׁ"); NIKUD_WORDS.put("מבשופכש", "מַבְשׁוּפְכַּשׁ");
        NIKUD_WORDS.put("מבעארפכש", "מַבַּעַארְפְכַּשׁ");
        // 50.8: גזעי שמש, עתיד ת/נ, שלילת עבר, צ׳ עיראקית,
        // אפעאל, דואל, שמות זמרים ושירי קלאסיקה. ض=ד ظ=ז.
        NIKUD_WORDS.put("סנה", "סַנָה"); NIKUD_WORDS.put("שהר", "שַׁהְר");
        NIKUD_WORDS.put("סבת", "סַבְת"); NIKUD_WORDS.put("דהר", "דַהְר");
        NIKUD_WORDS.put("זיתון", "זַיְתוּן"); NIKUD_WORDS.put("רחיל", "רַחִיל");
        NIKUD_WORDS.put("דייף", "דַיְף"); NIKUD_WORDS.put("צדיק", "צַדִיק");
        NIKUD_WORDS.put("צחבה", "צַחְבָּה"); NIKUD_WORDS.put("נהר", "נַהְר");
        NIKUD_WORDS.put("שתויה", "שִׁתְוִיָּה"); NIKUD_WORDS.put("דיעה", "דַיְעָה");
        NIKUD_WORDS.put("התאול", "הַתְאוּל"); NIKUD_WORDS.put("הנאול", "הַנְאוּל");
        NIKUD_WORDS.put("התכלים", "הַתְכַלִּים"); NIKUD_WORDS.put("הנכלים", "הַנְכַלִּים");
        NIKUD_WORDS.put("התערף", "הַתְעַרַף"); NIKUD_WORDS.put("הנערף", "הַנְעַרַף");
        NIKUD_WORDS.put("התסמע", "הַתְסְמַע"); NIKUD_WORDS.put("הנסמע", "הַנְסְמַע");
        NIKUD_WORDS.put("התע׳ני", "הַתְעַ׳נִּי"); NIKUD_WORDS.put("הנע׳ני", "הַנְעַ׳נִּי");
        NIKUD_WORDS.put("הנבכי", "הַנְבְכִי"); NIKUD_WORDS.put("התמשי", "הַתְמְשִׁי");
        NIKUD_WORDS.put("הנמשי", "הַנְמְשִׁי"); NIKUD_WORDS.put("התרג׳ע", "הַתְרְגַ׳ע");
        NIKUD_WORDS.put("הנרג׳ע", "הַנְרְגַ׳ע"); NIKUD_WORDS.put("התנאם", "הַתְנָאם");
        NIKUD_WORDS.put("הננאם", "הַנְנָאם"); NIKUD_WORDS.put("התלעב", "הַתְלְעַב");
        NIKUD_WORDS.put("הנלעב", "הַנְלְעַב"); NIKUD_WORDS.put("התדחק", "הַתְדְחַך");
        NIKUD_WORDS.put("הנדחק", "הַנְדְחַך"); NIKUD_WORDS.put("התאבל", "הַתְאַבֵּל");
        NIKUD_WORDS.put("הנאבל", "הַנְאַבֵּל"); NIKUD_WORDS.put("התסיב", "הַתְסִיב");
        NIKUD_WORDS.put("הנסיב", "הַנְסִיב"); NIKUD_WORDS.put("התנסא", "הַתְנְסָא");
        NIKUD_WORDS.put("הננסא", "הַנְנְסָא"); NIKUD_WORDS.put("התסאפר", "הַתְסָאפֵר");
        NIKUD_WORDS.put("הנסאפר", "הַנְסָאפֵר"); NIKUD_WORDS.put("הנפדל", "הַנְפְדַל");
        NIKUD_WORDS.put("התסהר", "הַתְסְהַר"); NIKUD_WORDS.put("הנסהר", "הַנְסְהַר");
        NIKUD_WORDS.put("הנפכר", "הַנְפְכַר"); NIKUD_WORDS.put("התחלם", "הַתְחְלַם");
        NIKUD_WORDS.put("הנחלם", "הַנְחְלַם"); NIKUD_WORDS.put("התאדר", "הַתְאְדַר");
        NIKUD_WORDS.put("הנאדר", "הַנְאְדַר"); NIKUD_WORDS.put("התסתנא", "הַתְסְתַנָּא");
        NIKUD_WORDS.put("הנסתנא", "הַנְסְתַנָּא"); NIKUD_WORDS.put("התג׳י", "הַתְגִ׳י");
        NIKUD_WORDS.put("התצחא", "הַתְצְחָא"); NIKUD_WORDS.put("הנצחא", "הַנְצְחָא");
        NIKUD_WORDS.put("התרוח", "הַתְרוּח"); NIKUD_WORDS.put("הנרוח", "הַנְרוּח");
        NIKUD_WORDS.put("התשוף", "הַתְשׁוּף"); NIKUD_WORDS.put("הנשוף", "הַנְשׁוּף");
        NIKUD_WORDS.put("פהימתש", "פְהִמְתִּשׁ"); NIKUD_WORDS.put("מפהימתש", "מַפְהִמְתִּשׁ");
        NIKUD_WORDS.put("מעריפתיש", "מַעְרִפְתִישׁ"); NIKUD_WORDS.put("משופתיש", "מַשׁוּפְתִישׁ");
        NIKUD_WORDS.put("מחביתיש", "מַחַבֵּיתִישׁ"); NIKUD_WORDS.put("מנסיתיש", "מַנְסִיתִישׁ");
        NIKUD_WORDS.put("מקולתיש", "מַקוּלְתִישׁ"); NIKUD_WORDS.put("מסמיעתיש", "מַסְמִעְתִישׁ");
        NIKUD_WORDS.put("מכתבתיש", "מַכְתַבְתִּישׁ"); NIKUD_WORDS.put("מע׳ניתיש", "מַעַ׳נֵּיתִישׁ");
        NIKUD_WORDS.put("מבכיתיש", "מַבְּכֵיתִישׁ"); NIKUD_WORDS.put("ממשיתיש", "מַמְשִׁיתִישׁ");
        NIKUD_WORDS.put("מג׳יתיש", "מַגִ׳יתִישׁ"); NIKUD_WORDS.put("מרוחתיש", "מַרוּחְתִישׁ");
        NIKUD_WORDS.put("מאדרתיש", "מַאְדִרְתִּישׁ");
        NIKUD_WORDS.put("קולתוש", "קוּלְתּוּשׁ"); NIKUD_WORDS.put("נסיתוש", "נִסִיתּוּשׁ");
        NIKUD_WORDS.put("ע׳ניתוש", "עַ׳נֵּיתּוּשׁ"); NIKUD_WORDS.put("בכיתוש", "בַּכֵּיתּוּשׁ");
        NIKUD_WORDS.put("מבכיתוש", "מַבְּכֵיתּוּשׁ"); NIKUD_WORDS.put("משיתוש", "מַשִׁיתּוּשׁ");
        NIKUD_WORDS.put("ממשיתוש", "מַמְשִׁיתּוּשׁ"); NIKUD_WORDS.put("ג׳יתוש", "גִ׳יתּוּשׁ");
        NIKUD_WORDS.put("מג׳יתוש", "מַגִ׳יתּוּשׁ"); NIKUD_WORDS.put("רג׳עתוש", "רַגַ׳עְתּוּשׁ");
        NIKUD_WORDS.put("מרג׳עתוש", "מַרְגַ׳עְתּוּשׁ"); NIKUD_WORDS.put("כלמתוש", "כַּלַמְתּוּשׁ");
        NIKUD_WORDS.put("מכלמתוש", "מַכַלַמְתּוּשׁ"); NIKUD_WORDS.put("פהימתוש", "פְהִמְתּוּשׁ");
        NIKUD_WORDS.put("מפהימתוש", "מַפְהִמְתּוּשׁ");
        NIKUD_WORDS.put("נסיתש", "נִסִיתִשׁ"); NIKUD_WORDS.put("מנסיתש", "מַנְסִיתִשׁ");
        NIKUD_WORDS.put("בכיתש", "בַּכֵּיתִשׁ"); NIKUD_WORDS.put("מבכיתש", "מַבְּכֵיתִשׁ");
        NIKUD_WORDS.put("משיתש", "מַשִׁיתִשׁ"); NIKUD_WORDS.put("ממשיתש", "מַמְשִׁיתִשׁ");
        NIKUD_WORDS.put("רוחתש", "רוּחְתִּשׁ"); NIKUD_WORDS.put("מרוחתש", "מַרוּחְתִּשׁ");
        NIKUD_WORDS.put("איסמצ׳", "אִיסְמְץ׳"); NIKUD_WORDS.put("צותצ׳", "צוֹתְץ׳");
        NIKUD_WORDS.put("חובצ׳", "חוּבְּץ׳"); NIKUD_WORDS.put("עשקצ׳", "עַשְׁקְץ׳");
        NIKUD_WORDS.put("עליצ׳", "עַלֵיץ׳"); NIKUD_WORDS.put("אביצ׳", "אַבִּיץ׳");
        NIKUD_WORDS.put("פדיתצ׳", "פִדֵיתְץ׳"); NIKUD_WORDS.put("עסאצ׳", "עַסָאץ׳");
        NIKUD_WORDS.put("יח׳ליצ׳", "יְחַ׳לִיץ׳"); NIKUD_WORDS.put("אבע׳אצ׳", "אַבְּעָ׳אץ׳");
        NIKUD_WORDS.put("דמעתצ׳", "דַמְעַתְץ׳"); NIKUD_WORDS.put("חכאיתצ׳", "חִכַאיִתְץ׳");
        NIKUD_WORDS.put("לילתצ׳", "לֵילְתְץ׳"); NIKUD_WORDS.put("צורתצ׳", "צוּרַתְץ׳");
        NIKUD_WORDS.put("זהרתצ׳", "זַהְרַתְץ׳"); NIKUD_WORDS.put("ורדתצ׳", "וַרְדַתְץ׳");
        NIKUD_WORDS.put("נג׳מתצ׳", "נִגְ׳מַתְץ׳"); NIKUD_WORDS.put("סאעתצ׳", "סָאעַתְץ׳");
        NIKUD_WORDS.put("כלמתצ׳", "כִּלְמַתְץ׳"); NIKUD_WORDS.put("סנתצ׳", "סַנַתְץ׳");
        NIKUD_WORDS.put("פרחתצ׳", "פַרְחַתְץ׳"); NIKUD_WORDS.put("מדינתצ׳", "מַדִינַתְץ׳");
        NIKUD_WORDS.put("סלאמתצ׳", "סַלָאמַתְץ׳");
        NIKUD_WORDS.put("תחיבין", "תְחִיבִּין"); NIKUD_WORDS.put("תשופין", "תְשׁוּפִין");
        NIKUD_WORDS.put("תערפין", "תִעְרִפִין"); NIKUD_WORDS.put("תחצ׳ין", "תְחַצִּ׳ין");
        NIKUD_WORDS.put("תחיביני", "תְחִיבִּינִי"); NIKUD_WORDS.put("תשופיני", "תְשׁוּפִינִי");
        NIKUD_WORDS.put("תערפיני", "תִעְרִפִינִי"); NIKUD_WORDS.put("תחצ׳יני", "תְחַצִּ׳ינִי");
        NIKUD_WORDS.put("אסע׳ר", "אַסְעַ׳ר"); NIKUD_WORDS.put("אסרע", "אַסְרַע");
        NIKUD_WORDS.put("אבטא", "אַבְטַא"); NIKUD_WORDS.put("אקווא", "אַקְוָא");
        NIKUD_WORDS.put("אדעף", "אַדְעַף"); NIKUD_WORDS.put("ארק", "אַרַק");
        NIKUD_WORDS.put("אנעם", "אַנְעַם"); NIKUD_WORDS.put("אלטף", "אַלְטַף");
        NIKUD_WORDS.put("אעז", "אַעַז"); NIKUD_WORDS.put("את׳מן", "אַתְ׳מַן");
        NIKUD_WORDS.put("ארוע", "אַרְוַע"); NIKUD_WORDS.put("אבדע", "אַבְדַע");
        NIKUD_WORDS.put("אסעד", "אַסְעַד"); NIKUD_WORDS.put("אתעס", "אַתְעַס");
        NIKUD_WORDS.put("אזלם", "אַזְלַם"); NIKUD_WORDS.put("אעדל", "אַעְדַל");
        NIKUD_WORDS.put("אסדק", "אַסְדַק"); NIKUD_WORDS.put("אכד׳ב", "אַכְדַ׳ב");
        NIKUD_WORDS.put("אחן", "אַחַן"); NIKUD_WORDS.put("אלהף", "אַלְהַף");
        NIKUD_WORDS.put("קמרין", "קַמַרֵין"); NIKUD_WORDS.put("נג׳מתין", "נִגְ׳מַתֵין");
        NIKUD_WORDS.put("ורדתין", "וַרְדַתֵין"); NIKUD_WORDS.put("דמעתין", "דַמְעַתֵין");
        NIKUD_WORDS.put("דחקתין", "דִחְכַּתֵין");
        NIKUD_WORDS.put("שפתין", "שְׁפָתֵין");
        NIKUD_WORDS.put("פלה", "פַלָּה"); NIKUD_WORDS.put("עביר", "עַבִּיר");
        NIKUD_WORDS.put("נעמה", "נַעְמָה"); NIKUD_WORDS.put("כארמן", "כַּארְמַן");
        NIKUD_WORDS.put("סלימאן", "סְלֵימָאן"); NIKUD_WORDS.put("ראמי", "רָאמִי");
        NIKUD_WORDS.put("צברי", "צַבְרִי"); NIKUD_WORDS.put("מחמוד", "מַחְמוּד");
        NIKUD_WORDS.put("אלעסילי", "אַלְעֻסֵילִי"); NIKUD_WORDS.put("חמאקי", "חַמָאקִי");
        NIKUD_WORDS.put("עאשור", "עָאשׁוּר"); NIKUD_WORDS.put("איהאב", "אִיהָאב");
        NIKUD_WORDS.put("תופיק", "תַוְפִיק"); NIKUD_WORDS.put("הלאל", "הִלָאל");
        NIKUD_WORDS.put("ריהאם", "רִיהָאם"); NIKUD_WORDS.put("אלחקים", "אַלְחַכִּים");
        NIKUD_WORDS.put("צאלח", "צָאלֵח"); NIKUD_WORDS.put("אלחנאוי", "אַלְחַנָּאוִי");
        NIKUD_WORDS.put("אסאלה", "אַסָאלָה"); NIKUD_WORDS.put("נסרי", "נַסְרִי");
        NIKUD_WORDS.put("לטיפה", "לַטִיפָה"); NIKUD_WORDS.put("אתונסיה", "אַתּוּנְסִיָּה");
        NIKUD_WORDS.put("כארול", "כַּארוּל"); NIKUD_WORDS.put("סמאחה", "סַמָאחָה");
        NIKUD_WORDS.put("יארא", "יָארָא"); NIKUD_WORDS.put("אמאל", "אָמָאל");
        NIKUD_WORDS.put("מאהר", "מָאהֵר"); NIKUD_WORDS.put("בלמליח", "בִּלְמְלִיח");
        NIKUD_WORDS.put("אלמג׳יד", "אַלְמַגִ׳יד"); NIKUD_WORDS.put("עבדו", "עַבְּדוּ");
        NIKUD_WORDS.put("טלאל", "טַלָאל"); NIKUD_WORDS.put("מדאח", "מַדָּאח");
        NIKUD_WORDS.put("אלמהנדס", "אַלְמֻהַנְדֵס"); NIKUD_WORDS.put("ארבאעי", "אַרְבָּאעִי");
        NIKUD_WORDS.put("נאציף", "נָאצִיף"); NIKUD_WORDS.put("למג׳רד", "לַמְגַ׳רַּד");
        NIKUD_WORDS.put("אשאב", "אַשַּׁאב"); NIKUD_WORDS.put("ח׳אלד", "חַ׳אלֵד");
        NIKUD_WORDS.put("רשיד", "רַשִׁיד"); NIKUD_WORDS.put("טה", "טָה");
        NIKUD_WORDS.put("בלקיס", "בַּלְקִיס"); NIKUD_WORDS.put("פתחי", "פַתְחִי");
        NIKUD_WORDS.put("אשאמסי", "אַשַּׁאמְסִי"); NIKUD_WORDS.put("סירין", "סִירִין");
        NIKUD_WORDS.put("דאניאלה", "דָאנְיֵלָא"); NIKUD_WORDS.put("מאע׳י", "מָאעְ׳י");
        NIKUD_WORDS.put("ע׳סן", "עֻ׳סְן"); NIKUD_WORDS.put("חאתם", "חָאתֵם");
        NIKUD_WORDS.put("עמור", "עַמּוּר"); NIKUD_WORDS.put("דוזי", "דּוּזִי");
        NIKUD_WORDS.put("סאלם", "סָאלֵם"); NIKUD_WORDS.put("אבו", "אַבּוּ");
        NIKUD_WORDS.put("בכר", "בַּכְּר"); NIKUD_WORDS.put("אלמאג׳ד", "אַלְמָאגִ׳ד");
        NIKUD_WORDS.put("וליד", "וַלִיד");
        NIKUD_WORDS.put("אע׳דן", "אַעְ׳דַן"); NIKUD_WORDS.put("אלקאך", "אַלְקָאךְ");
        NIKUD_WORDS.put("חיירת", "חַיֵּרְת"); NIKUD_WORDS.put("עוודת", "עַוֵּדְת");
        NIKUD_WORDS.put("איסאל", "אִסְאַל"); NIKUD_WORDS.put("איחתאר", "אִחְתָאר");
        NIKUD_WORDS.put("וח׳דן", "וַחְ׳דַן"); NIKUD_WORDS.put("באא", "בַּאָא");
        // 52.8: وحدن של פיירוז וַחְדוּן (وحدهم בלבנטינית),
        // לא וח׳דן — ח׳ היא خ, כאן ח של وحد.
        NIKUD_WORDS.put("וחדון", "וַחְדוּן");
        NIKUD_WORDS.put("אאול", "אָאוּל"); NIKUD_WORDS.put("אייזון", "אַיְזוּן");
        NIKUD_WORDS.put("איחליף", "אִחְלִיף"); NIKUD_WORDS.put("אי", "אַי");
        NIKUD_WORDS.put("אסאלך", "אַסְאַלַךְ"); NIKUD_WORDS.put("עשקן", "עִשְׁקַן");
        NIKUD_WORDS.put("אחיביני", "אַחִיבִּינִי"); NIKUD_WORDS.put("וייאה", "וַיָּאה");
        NIKUD_WORDS.put("עוודוני", "עַוֵּדוּנִי"); NIKUD_WORDS.put("מאליכא", "מָאלִיכָא");
        NIKUD_WORDS.put("תנאקודאת", "תַנָאקֻדָאת"); NIKUD_WORDS.put("חיביני", "חִיבִּינִי");
        NIKUD_WORDS.put("עריפיני", "עַרִּפִינִי"); NIKUD_WORDS.put("סאמחיני", "סָאמְחִינִי");
        NIKUD_WORDS.put("אנסאני", "אִנְסָאנִי"); NIKUD_WORDS.put("ח׳ליכו", "חַ׳לִּיכוּ");
        NIKUD_WORDS.put("כלימו", "כַּלִּימוּ"); NIKUD_WORDS.put("קולו", "קוּלוּ");
        NIKUD_WORDS.put("חיבו", "חִיבּוּ"); NIKUD_WORDS.put("שופו", "שׁוּפוּ");
        NIKUD_WORDS.put("סאמחני", "סָאמְחְנִי"); NIKUD_WORDS.put("אע׳פרלי", "אִעְ׳פִרְלִי");
        NIKUD_WORDS.put("ארג׳עו", "אִרְגַ׳עוּ"); NIKUD_WORDS.put("תעאלו", "תַעָאלוּ");
        NIKUD_WORDS.put("רוחו", "רוּחוּ"); NIKUD_WORDS.put("נאמו", "נָאמוּ");
        NIKUD_WORDS.put("אילעבו", "אִלְעַבוּ"); NIKUD_WORDS.put("אידחקו", "אִדְחַקוּ");
        NIKUD_WORDS.put("קאבלוני", "קָאבְּלוּנִי"); NIKUD_WORDS.put("אנסוני", "אִנְסוּנִי");
        NIKUD_WORDS.put("איפתכרוני", "אִפְתִכְרוּנִי"); NIKUD_WORDS.put("ח׳ליוני", "חַ׳לִּיוּנִי");
        // 50.9: كان/مات ודגש מדומה תוקנו; חִכַאיִת גַּרְמִי נשמר
        NIKUD_WORDS.put("כאן", "כָּאן"); NIKUD_WORDS.put("כאנת", "כָּאנַת");
        NIKUD_WORDS.put("מאת", "מָאת"); NIKUD_WORDS.put("מאתו", "מָאתוּ");
        NIKUD_WORDS.put("אשתרית", "אִשְׁתַרֵית");
        NIKUD_WORDS.put("האדול", "הָאדוֹל");
        NIKUD_WORDS.put("חלפת", "חַלַפְת");
        NIKUD_WORDS.put("רמאני", "רַמָאנִי");
        NIKUD_WORDS.put("תקריבן", "תַקְרִיבַן");
        NIKUD_WORDS.put("וחידן", "וַחִידַן");
        NIKUD_WORDS.put("איסטנית", "אִסְתַנֵּית");
        NIKUD_WORDS.put("איתכלם", "אִתְכַלַּם");
        NIKUD_WORDS.put("אלאמי", "אָלָאמִי");
        NIKUD_WORDS.put("אמראה", "אִמְרָאָה");
        NIKUD_WORDS.put("מראה", "מִרְאָה");
        // 51.1: ניקוד פיוטים כפי ששרים — תנווין, אליף שקטה,
        // עתיד מצרי, عم לבנטיני, צ׳ עיראקית, מגרבי, פריד/חלבי,
        // שלילה+כינוי, ـات+כינוי, מילות־יחס+כינוי. ض=ד ظ=ז;
        // חִכַאיִת גַּרְמִי נשמר. רק מפתחות חדשים, בלי דריסה.
        NIKUD_WORDS.put("שוקן", "שׁוֹקַן");
        NIKUD_WORDS.put("פדלן", "פַדְלַן");
        NIKUD_WORDS.put("לטפן", "לֻטְפַן");
        NIKUD_WORDS.put("עמדן", "עַמְדַן");
        NIKUD_WORDS.put("קצדן", "קַצְדַן");
        NIKUD_WORDS.put("צדקן", "צִדְקַן");
        NIKUD_WORDS.put("קטען", "קַטְעַן");
        NIKUD_WORDS.put("חתמן", "חַתְמַן");
        NIKUD_WORDS.put("יקינן", "יַקִינַן");
        NIKUD_WORDS.put("עלמן", "עִלְמַן");
        NIKUD_WORDS.put("עמלן", "עַמַלַן");
        NIKUD_WORDS.put("קולן", "קַוְלַן");
        NIKUD_WORDS.put("סרן", "סִרַּן");
        NIKUD_WORDS.put("ג׳הרן", "גַ׳הְרַן");
        NIKUD_WORDS.put("ג׳מילן", "גַ׳מִילַן");
        NIKUD_WORDS.put("חזינן", "חַזִינַן");
        NIKUD_WORDS.put("סעידן", "סַעִידַן");
        NIKUD_WORDS.put("ע׳ריבן", "עַ׳רִיבַן");
        NIKUD_WORDS.put("עג׳יבן", "עַגִ׳יבַן");
        NIKUD_WORDS.put("לטיפן", "לַטִיפַן");
        NIKUD_WORDS.put("שריפן", "שַׁרִיפַן");
        NIKUD_WORDS.put("זריפן", "זַרִיפַן");
        NIKUD_WORDS.put("ח׳פיפן", "חַ׳פִיפַן");
        NIKUD_WORDS.put("ת׳קילן", "תַ׳קִילַן");
        NIKUD_WORDS.put("האדיאן", "הָאדִיאַן");
        NIKUD_WORDS.put("דאפיאן", "דָאפִיאַן");
        NIKUD_WORDS.put("בארדן", "בָּארִדַן");
        NIKUD_WORDS.put("סאח׳נן", "סָאחִ׳נַן");
        NIKUD_WORDS.put("חארן", "חָארַּן");
        NIKUD_WORDS.put("נאעמן", "נָאעִמַן");
        NIKUD_WORDS.put("רקיקן", "רַקִיקַן");
        NIKUD_WORDS.put("וואסען", "וָאסִעַן");
        NIKUD_WORDS.put("דייקן", "דַיִּקַן");
        NIKUD_WORDS.put("עאליאן", "עָאלִיאַן");
        NIKUD_WORDS.put("עמיקן", "עַמִיקַן");
        NIKUD_WORDS.put("האולא", "הָאוּלָא");
        NIKUD_WORDS.put("אולאיך", "אוּלָאִיךְ");
        NIKUD_WORDS.put("ד׳אלכום", "דַ׳אלִכּוּם");
        NIKUD_WORDS.put("לאכני", "לָאכִנִּי");
        NIKUD_WORDS.put("לאכנך", "לָאכִנַּךְ");
        NIKUD_WORDS.put("לאכנו", "לָאכִנּוּ");
        NIKUD_WORDS.put("לאכנהא", "לָאכִנַּהָא");
        NIKUD_WORDS.put("לאכננא", "לָאכִנַּנָא");
        NIKUD_WORDS.put("לאכנכום", "לָאכִנַּכּוּם");
        NIKUD_WORDS.put("לאכנהום", "לָאכִנַּהוּם");
        NIKUD_WORDS.put("אליהה", "אָלִיהָה");
        NIKUD_WORDS.put("האכלים", "הָאכַלִּים");
        NIKUD_WORDS.put("האדר", "הַאַדֵר");
        NIKUD_WORDS.put("האאבל", "הַאַאבֵל");
        NIKUD_WORDS.put("האדרהא", "הַאַדְרְהָא");
        NIKUD_WORDS.put("האאבלהא", "הַאַאבְּלְהָא");
        NIKUD_WORDS.put("ידצ׳", "יַדְץ׳");
        NIKUD_WORDS.put("אחיבצ׳", "אַחִיבְּץ׳");
        NIKUD_WORDS.put("ארידצ׳", "אַרִידְץ׳");
        NIKUD_WORDS.put("אשופצ׳", "אַשׁוּפְץ׳");
        NIKUD_WORDS.put("שביצ׳", "שְׁבִּיץ׳");
        NIKUD_WORDS.put("עמבחיבך", "עַמְבְּחִיבַּךְ");
        NIKUD_WORDS.put("עמבפכר", "עַמְבְּפַכֵּר");
        NIKUD_WORDS.put("עמבתע׳ני", "עַמְבְּתְעַ׳נִּי");
        NIKUD_WORDS.put("עמבשופך", "עַמְבְּשׁוּפַךְ");
        NIKUD_WORDS.put("עמבכתב", "עַמְבְּכְתֵב");
        NIKUD_WORDS.put("עמבסמע", "עַמְבְּסְמַע");
        NIKUD_WORDS.put("עמבערף", "עַמְבְּעְרֵף");
        NIKUD_WORDS.put("עמבנאם", "עַמְבְּנָאם");
        NIKUD_WORDS.put("עמבמשי", "עַמְבְּמְשִׁי");
        NIKUD_WORDS.put("עמברג׳ע", "עַמְבְּרְגַ׳ע");
        NIKUD_WORDS.put("עמבחלם", "עַמְבְּחְלַם");
        NIKUD_WORDS.put("עמבדחק", "עַמְבְּדְחַק");
        NIKUD_WORDS.put("עמבבכי", "עַמְבְּבְּכִי");
        NIKUD_WORDS.put("עמבע׳ני", "עַמְבְּעַ׳נִּי");
        NIKUD_WORDS.put("עמבלעב", "עַמְבְּלְעַב");
        NIKUD_WORDS.put("עמבסהר", "עַמְבְּסְהַר");
        NIKUD_WORDS.put("עמבתעב", "עַמְבְּתְעַב");
        NIKUD_WORDS.put("עמבפרח", "עַמְבְּפְרַח");
        NIKUD_WORDS.put("עמבזעל", "עַמְבְּזְעַל");
        NIKUD_WORDS.put("עמברקץ", "עַמְבְּרְקֹץ");
        NIKUD_WORDS.put("עמבסאפר", "עַמְבְּסָאפֵר");
        NIKUD_WORDS.put("כנחמאק", "כַּנְחְמָאק");
        NIKUD_WORDS.put("בע׳או", "בַּעְ׳או");
        NIKUD_WORDS.put("תוחשתיני", "תְוַחַשְׁתִּינִי");
        NIKUD_WORDS.put("זווין", "זְוִין");
        NIKUD_WORDS.put("זווינה", "זְוִינָה");
        NIKUD_WORDS.put("שכון", "שְׁכּוּן");
        NIKUD_WORDS.put("וואש", "וָאשׁ");
        NIKUD_WORDS.put("אצחה", "אַצַּחָה");
        NIKUD_WORDS.put("אלח׳אוה", "אַלְחַ׳אוָה");
        NIKUD_WORDS.put("אזין", "אַזֵּין");
        NIKUD_WORDS.put("אשאבה", "אַשַּׁאבָּה");
        NIKUD_WORDS.put("אראיח", "אַרָּאִיח");
        NIKUD_WORDS.put("אלקאדר", "אַלְקָאדֵר");
        NIKUD_WORDS.put("בועלאם", "בּוּעַלָאם");
        NIKUD_WORDS.put("דידי", "דִידִי");
        NIKUD_WORDS.put("עאישה", "עָאִישָׁה");
        NIKUD_WORDS.put("מבע׳יתש", "מַבְּעִ׳יתְשׁ");
        NIKUD_WORDS.put("מכנבע׳יש", "מַכְנַבְּעִ׳ישׁ");
        NIKUD_WORDS.put("עוואד׳ל", "עַוָאדִ׳ל");
        NIKUD_WORDS.put("בסאט", "בִּסָאט");
        NIKUD_WORDS.put("אוראק", "אַוְרָאק");
        NIKUD_WORDS.put("אשג׳ר", "אַשַּׁגַ׳ר");
        NIKUD_WORDS.put("וחדאני", "וַחְדָאנִי");
        NIKUD_WORDS.put("ע׳איבין", "עַ׳אִיבִּין");
        NIKUD_WORDS.put("דלע", "דַלַע");
        NIKUD_WORDS.put("טירי", "טִירִי");
        NIKUD_WORDS.put("אלמיאס", "אַלְמַיָּאס");
        NIKUD_WORDS.put("אלבאן", "אַלְבָּאן");
        NIKUD_WORDS.put("אלחאדי", "אַלְחָאדִי");
        NIKUD_WORDS.put("אלעיס", "אַלְעִיס");
        NIKUD_WORDS.put("אשהבא", "אַשַּׁהְבָּא");
        NIKUD_WORDS.put("אנדים", "אַנַּדִים");
        NIKUD_WORDS.put("אסאקי", "אַסָּאקִי");
        NIKUD_WORDS.put("קדוד", "קֻדוּד");
        NIKUD_WORDS.put("חלביה", "חַלַבִּיָּה");
        NIKUD_WORDS.put("מערפתהומש", "מַעַרִפְתְהוּמְשׁ");
        NIKUD_WORDS.put("מנסיתהומש", "מַנְסִיתְהוּמְשׁ");
        NIKUD_WORDS.put("ידינא", "יָדֵינָא");
        NIKUD_WORDS.put("ידיך", "יָדֵיךְ");
        NIKUD_WORDS.put("ידיה", "יָדֵיה");
        NIKUD_WORDS.put("ידיהא", "יָדֵיהָא");
        NIKUD_WORDS.put("ידיכום", "יָדֵיכּוּם");
        NIKUD_WORDS.put("ידיהון", "יָדֵיהוּן");
        NIKUD_WORDS.put("חכאיאתהום", "חִכַאיַאתְהוּם");
        NIKUD_WORDS.put("ד׳כריאתהום", "דִ׳כְרַיָאתְהוּם");
        NIKUD_WORDS.put("כלימאתכום", "כַּלִימַאתְכּוּם");
        NIKUD_WORDS.put("חכאיאתכום", "חִכַאיַאתְכּוּם");
        NIKUD_WORDS.put("פיך", "פִיךְ");
        NIKUD_WORDS.put("פינא", "פִינָא");
        NIKUD_WORDS.put("מני", "מִנִּי");
        NIKUD_WORDS.put("מנך", "מִנַּךְ");
        NIKUD_WORDS.put("מנו", "מִנּוּ");
        NIKUD_WORDS.put("מנכום", "מִנְכּוּם");
        NIKUD_WORDS.put("מעו", "מַעוּ");
        NIKUD_WORDS.put("מעכום", "מַעַכּוּם");
        NIKUD_WORDS.put("מעהום", "מַעַהוּם");
        NIKUD_WORDS.put("לדינא", "לַדֵינָא");
        NIKUD_WORDS.put("ביה", "בִּיה");
        NIKUD_WORDS.put("ביא", "בַּיָּא");
        NIKUD_WORDS.put("קודאמי", "קֻדָּאמִי");
        NIKUD_WORDS.put("ג׳מבי", "גַ׳מְבִּי");
        NIKUD_WORDS.put("פוקי", "פוֹקִי");
        NIKUD_WORDS.put("תחתי", "תַחְתִי");
        NIKUD_WORDS.put("סבחאן", "סֻבְחָאן");
        NIKUD_WORDS.put("אלחמד", "אַלְחַמְד");
        NIKUD_WORDS.put("ביסם", "בִּיסְם");
        NIKUD_WORDS.put("רבי", "רַבִּי");
        NIKUD_WORDS.put("רבך", "רַבַּךְ");
        NIKUD_WORDS.put("רבו", "רַבּוּ");
        NIKUD_WORDS.put("רבהא", "רַבַּהָא");
        NIKUD_WORDS.put("רבהום", "רַבְּהוּם");
        NIKUD_WORDS.put("רבכום", "רַבְּכּוּם");
        NIKUD_WORDS.put("אסאילה", "אַסְאִילָה");
        NIKUD_WORDS.put("מואכד", "מוּאַכַּד");
        NIKUD_WORDS.put("איאכום", "אִיָּאכּוּם");
        NIKUD_WORDS.put("איאהום", "אִיָּאהוּם");
        NIKUD_WORDS.put("איאיא", "אִיָּאיָא");
        NIKUD_WORDS.put("אייתהא", "אַיְּתֻהָא");
        NIKUD_WORDS.put("מליש", "מַלִישׁ");
        NIKUD_WORDS.put("תללה", "תַלְלָה");
        // 51.2: ניקוד פיוטים לצורות עיראקי/מגרבי/חלבי/פריד/ـات
        NIKUD_WORDS.put("צ׳ינית", "צִ׳ינִית");
        NIKUD_WORDS.put("צ׳ינא", "צִ׳ינָּא");
        NIKUD_WORDS.put("צ׳ינתי", "צִ׳ינִתִי");
        NIKUD_WORDS.put("צ׳ינתו", "צִ׳ינִתוּ");
        NIKUD_WORDS.put("גומר", "גוּמַר");
        NIKUD_WORDS.put("יגדר", "יִגְדַר");
        NIKUD_WORDS.put("תגדר", "תִגְדַר");
        NIKUD_WORDS.put("נגדר", "נִגְדַר");
        NIKUD_WORDS.put("גדרת", "גִדַרְת");
        NIKUD_WORDS.put("גדרנא", "גִדַרְנָא");
        NIKUD_WORDS.put("מאגדר", "מַאגְדַר");
        NIKUD_WORDS.put("שלון", "שְׁלוֹן");
        NIKUD_WORDS.put("שלונצ׳", "שְׁלוֹנְצ׳");
        NIKUD_WORDS.put("שח׳באר", "שַׁחְ׳בָּאר");
        NIKUD_WORDS.put("שח׳בארצ׳", "שַׁחְ׳בָּארְצ׳");
        NIKUD_WORDS.put("אח׳בארצ׳", "אַחְ׳בָּארְצ׳");
        NIKUD_WORDS.put("עיונצ׳", "עֻיוּנְצ׳");
        NIKUD_WORDS.put("חיל", "חֵיל");
        NIKUD_WORDS.put("כאין", "כַּאיִן");
        NIKUD_WORDS.put("כאינה", "כַּאיִנָה");
        NIKUD_WORDS.put("יאסר", "יָאסִר");
        NIKUD_WORDS.put("ואש", "וָאש");
        NIKUD_WORDS.put("עבחיב", "עַבְחִיבּ");
        NIKUD_WORDS.put("עבחיבך", "עַבְחִיבַּךְ");
        NIKUD_WORDS.put("עבחיבהא", "עַבְחִיבַּהָא");
        NIKUD_WORDS.put("יתמנא", "יִתְמַנַּא");
        NIKUD_WORDS.put("ביתמנא", "בִּיתְמַנַּא");
        NIKUD_WORDS.put("נתמנא", "נִתְמַנַּא");
        NIKUD_WORDS.put("ביג׳י", "בִּיגִ׳י");
        NIKUD_WORDS.put("ביכלימניש", "בִּיכַלִּמְנִישׁ");
        NIKUD_WORDS.put("בדכו", "בִּדְּכוּ");
        NIKUD_WORDS.put("פלפילו", "פַלְפִילוּ");
        NIKUD_WORDS.put("עוואזל", "עַוָאזִל");
        NIKUD_WORDS.put("עיראקי", "עִירָאקִי");
        NIKUD_WORDS.put("אח׳וואת", "אַחְ׳וָאת");
        NIKUD_WORDS.put("בנאת", "בַּנָאת");
        NIKUD_WORDS.put("סאעאת", "סַאעָאת");
        NIKUD_WORDS.put("חכאיאת", "חִכַאיָאת");
        NIKUD_WORDS.put("דחקאת", "דַּחְקָאת");
        NIKUD_WORDS.put("דמעאת", "דַמְעָאת");
        // ניקוד פיוטים לצורות החדשות, בלי דגש־שמש מדומה
        // (אנא/ארדני/ארחמני/אשהד/אשו/אשיא/אנתצרת/ארקצו).
        NIKUD_WORDS.put("אנא", "אַנָא");
        NIKUD_WORDS.put("ארדני", "אַרְדֻנִי");
        NIKUD_WORDS.put("ארחמני", "אִרְחַמְנִי");
        NIKUD_WORDS.put("אשהד", "אַשְׁהַד");
        NIKUD_WORDS.put("אשו", "אַשׁוּ");
        NIKUD_WORDS.put("אשיא", "אַשְׁיָא");
        NIKUD_WORDS.put("אנתצרת", "אִנְתַצַרְת");
        NIKUD_WORDS.put("ע׳נוה", "עַ׳נְוָה");
        NIKUD_WORDS.put("זינב", "זַיְנַב");
        NIKUD_WORDS.put("מרים", "מַרְיַם");
        NIKUD_WORDS.put("ארקצו", "אַרְקְצוּ");
        NIKUD_WORDS.put("ארקצי", "אַרְקְצִי");
        NIKUD_WORDS.put("היץ׳", "הֵיץ׳");
        NIKUD_WORDS.put("אשגד", "אַשְׁגַד");
        NIKUD_WORDS.put("הדולא", "הַדוֹלָא");
        NIKUD_WORDS.put("דולא", "דוֹלָא");
        NIKUD_WORDS.put("דיץ׳", "דֵיץ׳");
        NIKUD_WORDS.put("האד", "הָאד");
        NIKUD_WORDS.put("ימתא", "יִמְתָא");
        NIKUD_WORDS.put("אידייא", "אִידַיָּא");
        NIKUD_WORDS.put("אשיתה", "אַשִּׁיתָה");
        NIKUD_WORDS.put("עוודני", "עַוֵּדְנִי");
        NIKUD_WORDS.put("יאכמא", "יָאכְמָא");
        NIKUD_WORDS.put("ראכום", "רָאכוּם");
        NIKUD_WORDS.put("ראהום", "רָאהוּם");
        NIKUD_WORDS.put("ראהון", "רָאהוּן");
        NIKUD_WORDS.put("ראכון", "רָאכוּן");
        NIKUD_WORDS.put("ראכי", "רָאכִי");
        NIKUD_WORDS.put("סמץ׳", "סִמַץ׳");
        NIKUD_WORDS.put("אסמץ׳", "אַסַּמַץ׳");
        NIKUD_WORDS.put("אסמעי", "אִסְמַעִי");
        NIKUD_WORDS.put("אסתני", "אִסְתַנִּי");
        NIKUD_WORDS.put("חייחיבך", "חַיְחִיבַּךְ");
        NIKUD_WORDS.put("חייחיבני", "חַיְחִיבְּנִי");
        NIKUD_WORDS.put("חייכלימך", "חַיְכַלִּימַךְ");
        NIKUD_WORDS.put("חיישופך", "חַיְשׁוּפַךְ");
        NIKUD_WORDS.put("חייסמעך", "חַיְסְמַעַךְ");
        NIKUD_WORDS.put("חייפתיכרני", "חַיְפְתִכִרְנִי");
        // 51.4: ניקוד פיוטים לצ׳ עיראקית נקבה, בלי דגש מדומה.
        NIKUD_WORDS.put("אד׳כרצ׳", "אַדַּ׳כְרְץ׳");
        NIKUD_WORDS.put("אנסאצ׳", "אַנְסָאץ׳");
        NIKUD_WORDS.put("אינתזרצ׳", "אִינְתַזְרְץ׳");
        NIKUD_WORDS.put("אכרהצ׳", "אַכְרַהְץ׳");
        NIKUD_WORDS.put("אעשקצ׳", "אַעְשַׁקְץ׳");
        NIKUD_WORDS.put("אחתרמצ׳", "אַחַתְרְמְץ׳");
        NIKUD_WORDS.put("אסאעדצ׳", "אַסָאעַדְץ׳");
        NIKUD_WORDS.put("אח׳דמצ׳", "אַחַ׳דְמְץ׳");
        NIKUD_WORDS.put("אטיעצ׳", "אַטִיעְץ׳");
        NIKUD_WORDS.put("חביתצ׳", "חַבִיתְץ׳");
        NIKUD_WORDS.put("שופתצ׳", "שֻׁפְתְץ׳");
        NIKUD_WORDS.put("סמיעתצ׳", "סַמִיעְתְץ׳");
        NIKUD_WORDS.put("עריפתצ׳", "עְרִיפְתְץ׳");
        NIKUD_WORDS.put("נסיתצ׳", "נַסִיתְץ׳");
        NIKUD_WORDS.put("ד׳כרתצ׳", "דִ׳כְרְתְץ׳");
        NIKUD_WORDS.put("כתבתצ׳", "כַּתַבְתְץ׳");
        NIKUD_WORDS.put("קריתצ׳", "קַרִיתְץ׳");
        NIKUD_WORDS.put("ע׳ניתצ׳", "עַ׳נִיתְץ׳");
        NIKUD_WORDS.put("אישתאקלצ׳", "אִישְׁתָאקְלְץ׳");
        NIKUD_WORDS.put("אשופלצ׳", "אַשׁוּפְלְץ׳");
        NIKUD_WORDS.put("ארוחלצ׳", "אַרוּחְלְץ׳");
        NIKUD_WORDS.put("אג׳ילצ׳", "אַגִ׳ילְץ׳");
        NIKUD_WORDS.put("אכתבלצ׳", "אַכְתִבְלְץ׳");
        NIKUD_WORDS.put("אע׳נילצ׳", "אַעַ׳נִילְץ׳");
        NIKUD_WORDS.put("אבג׳ילצ׳", "אַבַגִ׳ילְץ׳");
        NIKUD_WORDS.put("אדחכלצ׳", "אַדְחַכְלְץ׳");
        NIKUD_WORDS.put("עינדצ׳", "עִנְדִצ׳");
        NIKUD_WORDS.put("אליצ׳", "אַלַיְץ׳");
        NIKUD_WORDS.put("מנצ׳", "מִנְץ׳");
        NIKUD_WORDS.put("ויאצ׳", "וִיאַץ׳");
        NIKUD_WORDS.put("מעאצ׳", "מַעָאץ׳");
        NIKUD_WORDS.put("חייאתצ׳", "חַיָּאתְץ׳");
        NIKUD_WORDS.put("אח׳וצ׳", "אַח׳וּץ׳");
        NIKUD_WORDS.put("אבוצ׳", "אַבּוּץ׳");
        NIKUD_WORDS.put("אומצ׳", "אוּמְץ׳");
        NIKUD_WORDS.put("אוח׳תצ׳", "אוּחַ׳תְץ׳");
        NIKUD_WORDS.put("בינתצ׳", "בִּינְתְץ׳");
        NIKUD_WORDS.put("ולדצ׳", "וַלַדְץ׳");
        NIKUD_WORDS.put("ביתצ׳", "בִּיתְץ׳");
        NIKUD_WORDS.put("סיארתצ׳", "סִיארַתְץ׳");
        NIKUD_WORDS.put("כתאבצ׳", "כִּתָאבְץ׳");
        NIKUD_WORDS.put("קלמצ׳", "קַלַמְץ׳");
        NIKUD_WORDS.put("באבצ׳", "בָּאבְץ׳");
        NIKUD_WORDS.put("טריקצ׳", "טַרִיקְץ׳");
        NIKUD_WORDS.put("בלדצ׳", "בַּלַדְץ׳");
        NIKUD_WORDS.put("ארדצ׳", "אַרְדְץ׳");
        NIKUD_WORDS.put("סמאצ׳", "סַמָאץ׳");
        NIKUD_WORDS.put("נג׳ומצ׳", "נוּג׳וּמְץ׳");
        NIKUD_WORDS.put("שמסצ׳", "שַׁמְסְץ׳");
        NIKUD_WORDS.put("שוקצ׳", "שׁוֹקְץ׳");
        NIKUD_WORDS.put("חנינצ׳", "חַנִינְץ׳");
        NIKUD_WORDS.put("ופאצ׳", "וַפָאץ׳");
        NIKUD_WORDS.put("אח׳לאצצ׳", "אַחַ׳לָאצְץ׳");
        NIKUD_WORDS.put("צדקצ׳", "צִדְקְץ׳");
        NIKUD_WORDS.put("כד׳בצ׳", "כַּדְ׳בְּץ׳");
        NIKUD_WORDS.put("זעלצ׳", "זַעַלְץ׳");
        NIKUD_WORDS.put("פרחצ׳", "פַרַחְץ׳");
        NIKUD_WORDS.put("חוזנצ׳", "חֻזְנְץ׳");
        NIKUD_WORDS.put("אלמצ׳", "אַלַמְץ׳");
        NIKUD_WORDS.put("וג׳עצ׳", "וַגַ׳עְץ׳");
        NIKUD_WORDS.put("תעבצ׳", "תַעַבְץ׳");
        NIKUD_WORDS.put("סהרצ׳", "סַהַרְץ׳");
        NIKUD_WORDS.put("נומצ׳", "נוּמְץ׳");
        NIKUD_WORDS.put("חלמצ׳", "חִלְמְץ׳");
        NIKUD_WORDS.put("אמניתצ׳", "אַמַנִיתְץ׳");
        NIKUD_WORDS.put("רע׳בתצ׳", "רַעְ׳בַתְץ׳");
        NIKUD_WORDS.put("אראדתצ׳", "אַרָּאדַתְץ׳");
        NIKUD_WORDS.put("קוותצ׳", "קוּוַתְץ׳");
        NIKUD_WORDS.put("דעפצ׳", "דַּעְפְּץ׳");
        NIKUD_WORDS.put("ג׳מאלצ׳", "גַּ׳מָאלְץ׳");
        NIKUD_WORDS.put("חסנצ׳", "חַסַנְץ׳");
        NIKUD_WORDS.put("רקתצ׳", "רַקַּתְץ׳");
        NIKUD_WORDS.put("נעומתצ׳", "נַעוּמַתְץ׳");
        NIKUD_WORDS.put("טיבתצ׳", "טִיבַתְץ׳");
        NIKUD_WORDS.put("ע׳ירתצ׳", "עִ׳ירַתְץ׳");
        NIKUD_WORDS.put("שכצ׳", "שַׁכְּץ׳");
        NIKUD_WORDS.put("זנצ׳", "זַנְּץ׳");
        NIKUD_WORDS.put("יקינצ׳", "יַקִינְץ׳");
        NIKUD_WORDS.put("אימאנצ׳", "אִימָאנְץ׳");
        NIKUD_WORDS.put("דינצ׳", "דִּינְץ׳");
        NIKUD_WORDS.put("רבצ׳", "רַבְּץ׳");
        NIKUD_WORDS.put("אילהצ׳", "אִילָהְץ׳");
        NIKUD_WORDS.put("נביצ׳", "נַבִיץ׳");
        NIKUD_WORDS.put("אמאמצ׳", "אִמָאמְץ׳");
        NIKUD_WORDS.put("שיח׳צ׳", "שִׁיחַ׳ץ׳");
        NIKUD_WORDS.put("אסתאד׳צ׳", "אֻסְתָאדַ׳ץ׳");
        NIKUD_WORDS.put("מעלמצ׳", "מַעַלְּמְץ׳");
        NIKUD_WORDS.put("טאלבצ׳", "טָאלְבְץ׳");
        NIKUD_WORDS.put("צדיקתצ׳", "צַדִיקַתְץ׳");
        NIKUD_WORDS.put("זוג׳תצ׳", "זוּגַ׳תְץ׳");
        NIKUD_WORDS.put("מרתצ׳", "מַרַתְץ׳");
        NIKUD_WORDS.put("ח׳טיבתצ׳", "חַ׳טִיבַתְץ׳");
        NIKUD_WORDS.put("ערוסתצ׳", "עַרוּסַתְץ׳");
        NIKUD_WORDS.put("מלכתצ׳", "מַלְכַּתְץ׳");
        NIKUD_WORDS.put("אמירתצ׳", "אַמִירַתְץ׳");
        NIKUD_WORDS.put("סלטאנתצ׳", "סוּלְטָאנַתְץ׳");
        NIKUD_WORDS.put("חדיקתצ׳", "חַדִיקַתְץ׳");
        NIKUD_WORDS.put("ע׳אבתצ׳", "עָ׳אבַתְץ׳");
        NIKUD_WORDS.put("קמרתצ׳", "קַמַרַתְץ׳");
        NIKUD_WORDS.put("שמסתצ׳", "שַׁמְסַתְץ׳");
        NIKUD_WORDS.put("חדנתצ׳", "חַדְנִתְץ׳");
        NIKUD_WORDS.put("ודצ׳", "וַדְּץ׳");
        NIKUD_WORDS.put("אגולצ׳", "אַגוּלְץ׳");
        NIKUD_WORDS.put("לץ׳", "לַץ׳");
        NIKUD_WORDS.put("צדיקצ׳", "צַדִיקְץ׳");
        NIKUD_WORDS.put("בחרצ׳", "בַּחַרְץ׳");
        NIKUD_WORDS.put("נהרצ׳", "נַהַרְץ׳");
        NIKUD_WORDS.put("ג׳בלצ׳", "גַּ׳בַלְץ׳");
        NIKUD_WORDS.put("ואדיצ׳", "וָאדִיץ׳");
        NIKUD_WORDS.put("אסמעצ׳", "אַסְמַעְץ׳");
        NIKUD_WORDS.put("אערפצ׳", "אַעְרַפְּץ׳");
        NIKUD_WORDS.put("אכתבצ׳", "אַכְתַבְּץ׳");
        // 51.5: ניקוד פיוטים לצורות חדשות.
NIKUD_WORDS.put("ולבולבול", "וַלְבֻּלְבֻּל");
        NIKUD_WORDS.put("חמאם", "חַמַאם"); NIKUD_WORDS.put("ולחמאם", "וַלְחַמַאם");
        NIKUD_WORDS.put("ע׳זאל", "עַ׳זַאל"); NIKUD_WORDS.put("ולע׳זאל", "וַלְעַ׳זַאל");
        NIKUD_WORDS.put("כאמל", "כַּאמֵל"); NIKUD_WORDS.put("אוצאף", "אַוְצַאף");
        NIKUD_WORDS.put("אלאוצאף", "אִלְאַוְצַאף");
        NIKUD_WORDS.put("בלהווא", "בִּלְהַוָא"); NIKUD_WORDS.put("ללהווא", "לִלְהַוָא");
NIKUD_WORDS.put("ע׳ירך", "עֵ׳ירַךְ");
        NIKUD_WORDS.put("חמאמה", "חַמַאמֶה"); NIKUD_WORDS.put("ואנזלי", "וְאִנְזִלִי");
        NIKUD_WORDS.put("סט", "סִת"); NIKUD_WORDS.put("אלחבאייב", "אִלְחַבַאיִבּ");
        NIKUD_WORDS.put("אדניתני", "אַדְנֵיתַנִי");
        NIKUD_WORDS.put("בוסתה", "בּוּסְטָה"); NIKUD_WORDS.put("אלבוסתה", "אִלְבּוּסְטָה");
        NIKUD_WORDS.put("הדיר", "הַדִיר");
        // סבב הבא: ניקוד פיוטים לגזעים/כינויים חדשים,
        // בלי דגש מדומה (אנין/אסאמינא/משתאקלך).
        NIKUD_WORDS.put("אלם", "אַלַם"); NIKUD_WORDS.put("אנין", "אַנִין");
        NIKUD_WORDS.put("אהאת", "אָהָאת");
        NIKUD_WORDS.put("ג׳ראח", "גִ׳רָאח");
        NIKUD_WORDS.put("ג׳ואב", "גַ׳וָאב");
        NIKUD_WORDS.put("ג׳רוח", "גֻ׳רוּח");
        NIKUD_WORDS.put("ג׳נה", "גַ׳נָּה");
        NIKUD_WORDS.put("ג׳יראן", "גִ׳ירָאן");
        NIKUD_WORDS.put("אמאני", "אַמָאנִי");
        NIKUD_WORDS.put("אשואק", "אַשְׁוָאק");
        NIKUD_WORDS.put("אהל", "אַהְל"); NIKUD_WORDS.put("ארד", "אַרְד");
        NIKUD_WORDS.put("אמס", "אַמְס");
        NIKUD_WORDS.put("אוקאת", "אַוְקָאת");
        NIKUD_WORDS.put("אול", "אַוַּל"); NIKUD_WORDS.put("אמר", "אַמְר");
        NIKUD_WORDS.put("אסא", "אַסָא");
        NIKUD_WORDS.put("אימאן", "אִימָאן");
        NIKUD_WORDS.put("אינסאן", "אִנְסָאן");
        NIKUD_WORDS.put("אב", "אַבּ"); NIKUD_WORDS.put("אח׳", "אַח׳");
        NIKUD_WORDS.put("אוח׳ת", "אֻחְ׳ת");
        NIKUD_WORDS.put("הוואך", "הַוָאךְ");
        NIKUD_WORDS.put("הוואנא", "הַוָאנָא");
        NIKUD_WORDS.put("הוואי", "הַוָאי");
        NIKUD_WORDS.put("הוואהום", "הַוָאהוּם");
        NIKUD_WORDS.put("הוואכום", "הַוָאכוּם");
        NIKUD_WORDS.put("הוואכי", "הַוָאכִי");
        NIKUD_WORDS.put("מונאי", "מֻנָאי");
        NIKUD_WORDS.put("מונאך", "מֻנָאךְ");
        NIKUD_WORDS.put("מונאנא", "מֻנָאנָא");
        NIKUD_WORDS.put("מונאה", "מֻנָאה");
        NIKUD_WORDS.put("מונאהא", "מֻנָאהָא");
        NIKUD_WORDS.put("בתלומוני", "בַּתְלוּמוּנִי");
        NIKUD_WORDS.put("תיפתכרני", "תִפְתִכִרְנִי");
        NIKUD_WORDS.put("בתיפתכרני", "בַּתִפְתִכִרְנִי");
        NIKUD_WORDS.put("הפתיקרך", "הַפְתִיקְרַךְ");
        NIKUD_WORDS.put("איפתכרך", "אִפְתִכִרְךְ");
        NIKUD_WORDS.put("תיפתכרך", "תִפְתִכִרְךְ");
        NIKUD_WORDS.put("ניפתכרך", "נִפְתִכִרְךְ");
        NIKUD_WORDS.put("בתיפתכרך", "בַּתִפְתִכִרְךְ");
        NIKUD_WORDS.put("ע׳צן", "עֻ׳צְן");
        NIKUD_WORDS.put("ע׳צנך", "עֻ׳צְנַךְ");
        NIKUD_WORDS.put("קרבך", "קֻרְבַּךְ");
        NIKUD_WORDS.put("וצאלך", "וִצָאלַךְ");
        NIKUD_WORDS.put("ידאך", "יַדָאךְ");
        NIKUD_WORDS.put("רג׳לאך", "רִגְ׳לָאךְ");
        NIKUD_WORDS.put("שפתאך", "שַׁפְתָאךְ");
        NIKUD_WORDS.put("ח׳דאך", "חַ׳דָאךְ");
        NIKUD_WORDS.put("אועא", "אִוְעָא");
        NIKUD_WORDS.put("מתסיבניש", "מַתְסִיבְנִישׁ");
        NIKUD_WORDS.put("אסאמינא", "אַסָאמִינָא");
        NIKUD_WORDS.put("משתאקלך", "מֻשְׁתָאקְלַךְ");
        NIKUD_WORDS.put("אשתקתלך", "אִשְׁתַקְתְלַךְ");
        NIKUD_WORDS.put("מאלכא", "מָאלִכָא");
        NIKUD_WORDS.put("ולד", "וֻלִד");
        NIKUD_WORDS.put("סידי", "סִידִי");
        NIKUD_WORDS.put("אמרך", "אַמְרַךְ");
        // 51.8: ניקוד צורות מושרות שאומתו
        NIKUD_WORDS.put("אצלאה", "אַצַּלָאה");
        NIKUD_WORDS.put("אנוג׳ום", "אַנוּג׳וּם");
        NIKUD_WORDS.put("אדומוע", "אַדּוּמוּע");
        NIKUD_WORDS.put("אדו", "אַדַּו");
        NIKUD_WORDS.put("בויא", "בּוּיָא");
        NIKUD_WORDS.put("אבוי", "אַבּוּי");
        NIKUD_WORDS.put("אח׳וי", "אַח׳וּי");
        NIKUD_WORDS.put("ח׳ויא", "ח׳וּיָא");
        NIKUD_WORDS.put("אלחבאיב", "אַלְחַבָּאיִב");
        NIKUD_WORDS.put("כשמס", "כַּשַּׁמְס");
        NIKUD_WORDS.put("כלליל", "כַּלְלֵיל");
        NIKUD_WORDS.put("כלקמר", "כַּלְקַמַר");
        NIKUD_WORDS.put("כלחוב", "כַּלְחוּבּ");
        NIKUD_WORDS.put("ואללה", "וַלְלָה");
        NIKUD_WORDS.put("חרוח", "חַרוּח");
        NIKUD_WORDS.put("חשופך", "חַשוּפַךְ");
        NIKUD_WORDS.put("חנסאך", "חַנסָאךְ");
        NIKUD_WORDS.put("חסתנאך", "חַסתַנָּאךְ");
        NIKUD_WORDS.put("חירג׳ע", "חַירְגַ׳ע");
        NIKUD_WORDS.put("בתשרין", "בִּתִשְׁרִין");
        NIKUD_WORDS.put("ליללה", "לִילְלָה");
        // 51.9: ניקוד פיוטים בלי דגש מדומה — والدة, גזעי־ירח,
        // שלילת مبيـש, מגרבי كنقول/كنحب, إنـ בלי דגש־שמש,
        // שמות זמרות ב־ة, וצורות שיר (قدك/ابعتلي/دلعونا).
        NIKUD_WORDS.put("ואלד", "וָאלִד");
        NIKUD_WORDS.put("ואלדה", "וָאלִדָה");
        NIKUD_WORDS.put("ואלדין", "וָאלִדֵין");
        NIKUD_WORDS.put("ואלדי", "וָאלִדִי");
        NIKUD_WORDS.put("ואלדך", "וָאלְדַךְ");
        NIKUD_WORDS.put("ואלדו", "וָאלְדוּ");
        NIKUD_WORDS.put("ואלדהא", "וָאלְדְהָא");
        NIKUD_WORDS.put("ואלדתי", "וָאלְדְתִי");
        NIKUD_WORDS.put("ואלדתך", "וָאלְדְתַךְ");
        NIKUD_WORDS.put("ואלדתו", "וָאלְדְתוּ");
        NIKUD_WORDS.put("ואלדתהא", "וָאלְדְתְהָא");
        NIKUD_WORDS.put("ואלדיה", "וָאלִדֵיה");
        NIKUD_WORDS.put("ואלדיהא", "וָאלִדֵיהָא");
        NIKUD_WORDS.put("ואלדיך", "וָאלִדֵיךְ");
        NIKUD_WORDS.put("אלואלד", "אַלְוָאלִד");
        NIKUD_WORDS.put("אלואלדה", "אַלְוָאלִדָה");
        NIKUD_WORDS.put("אלואלדין", "אַלְוָאלִדֵין");
        NIKUD_WORDS.put("ולואלד", "וַלְוָאלִד");
        NIKUD_WORDS.put("ולואלדה", "וַלְוָאלִדָה");
        NIKUD_WORDS.put("ולואלדין", "וַלְוָאלִדֵין");
        NIKUD_WORDS.put("בלואלדה", "בִּלְוָאלִדָה");
        NIKUD_WORDS.put("ללואלדה", "לִלְוָאלִדָה");
        NIKUD_WORDS.put("ואליה", "וָאלִיָה");
        NIKUD_WORDS.put("ע׳ים", "עַ׳ים");
        NIKUD_WORDS.put("ח׳יל", "חַ׳יל");
        NIKUD_WORDS.put("ענב", "עִנַב");
        NIKUD_WORDS.put("פם", "פַם");
        NIKUD_WORDS.put("סמך", "סַמַךְ");
        NIKUD_WORDS.put("אלחאן", "אַלְחָאן");
        NIKUD_WORDS.put("אלע׳ים", "אַלְעַ׳ים");
        NIKUD_WORDS.put("אלח׳יל", "אַלְחַ׳יל");
        NIKUD_WORDS.put("אלענב", "אַלְעִנַב");
        NIKUD_WORDS.put("אלבית", "אַלְבַּית");
        NIKUD_WORDS.put("אלמטר", "אַלְמַטַר");
        NIKUD_WORDS.put("אליאסמין", "אַלְיַאסְמִין");
        NIKUD_WORDS.put("ולע׳ים", "וַלְעַ׳ים");
        NIKUD_WORDS.put("ולח׳יל", "וַלְחַ׳יל");
        NIKUD_WORDS.put("ולענב", "וַלְעִנַב");
        NIKUD_WORDS.put("בלע׳ים", "בִּלְעַ׳ים");
        NIKUD_WORDS.put("פלענב", "פַלְעִנַב");
        NIKUD_WORDS.put("כלע׳ים", "כַּלְעַ׳ים");
        NIKUD_WORDS.put("כנגול", "כַּנְגוּל");
        NIKUD_WORDS.put("כיגול", "כִּיגוּל");
        NIKUD_WORDS.put("כתגול", "כַּתְגוּל");
        NIKUD_WORDS.put("כנגולו", "כַּנְגוּלוּ");
        NIKUD_WORDS.put("כיגולו", "כִּיגוּלוּ");
        NIKUD_WORDS.put("כתגולו", "כַּתְגוּלוּ");
        NIKUD_WORDS.put("כנחיבך", "כַּנְחִיבַךְ");
        NIKUD_WORDS.put("מביחיבש", "מַבִּיחִיבְש");
        NIKUD_WORDS.put("מביקדרש", "מַבִּיקְדַרְש");
        NIKUD_WORDS.put("מבישופש", "מַבִּישׁוּפְש");
        NIKUD_WORDS.put("מבנחיבש", "מַבְנִחִיבְש");
        NIKUD_WORDS.put("מבתחיבש", "מַבְתִּחִיבְש");
        NIKUD_WORDS.put("חכתבלך", "חַכְתַבְלַךְ");
        NIKUD_WORDS.put("אנצאף", "אִנְצָאף");
        NIKUD_WORDS.put("אינכסר", "אִינְכַסַר");
        NIKUD_WORDS.put("אנפתח", "אִנְפַתַח");
        NIKUD_WORDS.put("אנשע׳ל", "אִנְשַׁעַ׳ל");
        NIKUD_WORDS.put("אינתזר", "אִינְתַזַר");
        NIKUD_WORDS.put("אנתצר", "אִנְתַצַר");
        NIKUD_WORDS.put("אנהזם", "אִנְהַזַם");
        NIKUD_WORDS.put("אנבסט", "אִנְבַסַט");
        NIKUD_WORDS.put("אנזעג׳", "אִנְזַעַג׳");
        NIKUD_WORDS.put("אנדהש", "אִנְדַהַשׁ");
        NIKUD_WORDS.put("אנצדם", "אִנְצַדַם");
        NIKUD_WORDS.put("אנח׳דע", "אִנְחַ׳דַע");
        NIKUD_WORDS.put("אנג׳רח", "אִנְגַ׳רַח");
        NIKUD_WORDS.put("אנחרם", "אִנְחַרַם");
        NIKUD_WORDS.put("אנג׳אז", "אִנְגָ׳אז");
        NIKUD_WORDS.put("אנעאם", "אִנְעָאם");
        NIKUD_WORDS.put("אנד׳אר", "אִנְדָ׳אר");
        NIKUD_WORDS.put("אנכאר", "אִנְכָאר");
        NIKUD_WORDS.put("אנקאד׳", "אִנְקָאד׳");
        NIKUD_WORDS.put("אנשאד", "אִנְשָׁאד");
        NIKUD_WORDS.put("אנצאת", "אִנְצָאת");
        NIKUD_WORDS.put("אנפאק", "אִנְפָאק");
        NIKUD_WORDS.put("אנזאל", "אִנְזָאל");
        NIKUD_WORDS.put("אישתאק", "אִשְׁתָאק");
        NIKUD_WORDS.put("קדך", "קַדַּךְ");
        NIKUD_WORDS.put("אבעתלי", "אַבְעַתְלִי");
        NIKUD_WORDS.put("דלעונא", "דַלְעוּנָא");
        NIKUD_WORDS.put("בלאדי", "בְּלַאדִי");
        NIKUD_WORDS.put("בטרף", "בִּטְרַף");
        NIKUD_WORDS.put("אלמנדיל", "אַלְמַנְדִיל");
        NIKUD_WORDS.put("אעמלי", "אַעְמִלִי");
        NIKUD_WORDS.put("מחלא", "מַחְלָא");
        NIKUD_WORDS.put("נורהא", "נוּרְהָא");
        NIKUD_WORDS.put("הבה", "הִבָּה");
        NIKUD_WORDS.put("סלימה", "סַלִימָה");
        NIKUD_WORDS.put("עפיפה", "עַפִיפָה");
        NIKUD_WORDS.put("וחידה", "וַחִידָה");
        NIKUD_WORDS.put("צופיה", "צוּפִיָּה");
        NIKUD_WORDS.put("נעימה", "נַעִימָה");
        NIKUD_WORDS.put("צפיה", "צַפִיָּה");
        NIKUD_WORDS.put("נבילה", "נַבִילָה");
        NIKUD_WORDS.put("אמינה", "אַמִינָה");
        NIKUD_WORDS.put("סאמיה", "סָאמִיָּה");
        NIKUD_WORDS.put("נביהה", "נַבִיהָה");
        NIKUD_WORDS.put("סארה", "סָארָה");
        NIKUD_WORDS.put("רקיה", "רַקִיָּה");
        NIKUD_WORDS.put("סכינה", "סַכִינָה");
        NIKUD_WORDS.put("נפיסה", "נַפִיסָה");
        NIKUD_WORDS.put("זכיה", "זַכִיָּה");
        NIKUD_WORDS.put("בהיה", "בַּהִיָּה");
        NIKUD_WORDS.put("רדיה", "רַדִיָּה");
        NIKUD_WORDS.put("סניה", "סַנִיָּה");
        NIKUD_WORDS.put("פוזיה", "פַוְזִיָּה");
        NIKUD_WORDS.put("חסיבה", "חַסִיבָה");
        NIKUD_WORDS.put("שפיקה", "שַׁפִיקָה");
        NIKUD_WORDS.put("רפיקה", "רַפִיקָה");
        NIKUD_WORDS.put("מליכה", "מַלִיכָה");
        NIKUD_WORDS.put("פדילה", "פַּדִילָה");
        NIKUD_WORDS.put("ג׳לילה", "גַּ׳לִילָה");
        NIKUD_WORDS.put("מאידה", "מָאִידָה");
        NIKUD_WORDS.put("וג׳יהה", "וַגִ׳יהָה");
        NIKUD_WORDS.put("פרידה", "פַרִידָה");
        NIKUD_WORDS.put("איבעתלי", "אִבְעַתְלִי");
        NIKUD_WORDS.put("ולפם", "וַלְפַם");
        NIKUD_WORDS.put("בלפם", "בִּלְפַם");
        NIKUD_WORDS.put("פלפם", "פַלְפַם");
        NIKUD_WORDS.put("כלפם", "כַּלְפַם");
        NIKUD_WORDS.put("ולע׳יום", "וַלְעִ׳יוּם");
        NIKUD_WORDS.put("ולח׳יול", "וַלְחִ׳יוּל");
        NIKUD_WORDS.put("ולענאקיד", "וַלְעַנָאקִיד");
        NIKUD_WORDS.put("ולכרז", "וַלְכַּרַז");
        NIKUD_WORDS.put("ולח׳וח׳", "וַלְחַ׳וּח׳");
        NIKUD_WORDS.put("וללימון", "וַלְלִימוּן");
        NIKUD_WORDS.put("ולברתקאל", "וַלְבֻּרְתֻקָאל");
        NIKUD_WORDS.put("ולבטיח׳", "וַלְבַּטִּיח׳");
        NIKUD_WORDS.put("ולמסך", "וַלְמִסְך");
        NIKUD_WORDS.put("ולכאפור", "וַלְכָאפוּר");
        NIKUD_WORDS.put("ולעוד", "וַלְעוּד");
        NIKUD_WORDS.put("ולבח׳ור", "וַלְבַּחוּר");
        NIKUD_WORDS.put("ולהיל", "וַלְהֵיל");
        NIKUD_WORDS.put("ולקהווה", "וַלְקַהְוָה");
        NIKUD_WORDS.put("ולמלח", "וַלְמִלְח");
        NIKUD_WORDS.put("ולח׳בז", "וַלְחֻ׳בְּז");
        NIKUD_WORDS.put("ולג׳בן", "וַלְגֻּ׳בְּן");
        NIKUD_WORDS.put("וללבן", "וַלְלַבַּן");
        NIKUD_WORDS.put("ולבלח", "וַלְבַּלַח");
        NIKUD_WORDS.put("ולמשמש", "וַלְמִשְׁמִשׁ");
        NIKUD_WORDS.put("ולפראולה", "וַלְפַרָאוּלָה");
        NIKUD_WORDS.put("ולמאנג׳ו", "וַלְמָאנְגוּ");
        NIKUD_WORDS.put("ולג׳ואפה", "וַלְגַּ׳וָאפָה");
        NIKUD_WORDS.put("ולכמת׳רא", "וַלְכֻּמַּתְ׳רָא");
        NIKUD_WORDS.put("ולמוז", "וַלְמוֹז");
        // ניקוד כפי ששרים: דואל ـين הוא ־ֵין, לא ריבוי ־ִין:
        // חביבין/טירין/ג׳נאחין/באבין/ידין/נח׳לתין/דארין/
        // נהרין/בחרין/ג׳בלין/טריקין/נהארין, כמו עינין/קלבין.
        NIKUD_WORDS.put("חביבין", "חַבִיבֵין");
        NIKUD_WORDS.put("טירין", "טֵירֵין");
        NIKUD_WORDS.put("ג׳נאחין", "גַ׳נָאחֵין");
        NIKUD_WORDS.put("באבין", "בָּאבֵין");
        NIKUD_WORDS.put("ידין", "יָדֵין");
        NIKUD_WORDS.put("נח׳לתין", "נַחְ׳לְתֵין");
        NIKUD_WORDS.put("דארין", "דָּארֵין");
        NIKUD_WORDS.put("נהרין", "נַהְרֵין");
        NIKUD_WORDS.put("בחרין", "בַּחְרֵין");
        NIKUD_WORDS.put("ג׳בלין", "גַּ׳בְלֵין");
        NIKUD_WORDS.put("טריקין", "טַרִיקֵין");
        NIKUD_WORDS.put("נהארין", "נַהָארֵין");
        NIKUD_WORDS.put("ג׳נאחיך", "גַ׳נָאחֵיךְ");
        NIKUD_WORDS.put("באביך", "בָּאבֵיךְ");
        // ריבוי שבור أفعال בלי פתח גנובה: אפראח/אחזאן/אנפאס/
        // אקלאם/אעלאם/אפעאל/אעמאל/אבטאל/אמת׳אל/אשכאל/אג׳יאל,
        // כמו אלחאן/אחלאם/אשעאר שכבר במילון.
        NIKUD_WORDS.put("אפראח", "אַפְרָאח");
        NIKUD_WORDS.put("אחזאן", "אַחְזָאן");
        NIKUD_WORDS.put("אנפאס", "אַנְפָאס");
        NIKUD_WORDS.put("אקלאם", "אַקְלָאם");
        NIKUD_WORDS.put("אעלאם", "אַעְלָאם");
        NIKUD_WORDS.put("אפעאל", "אַפְעָאל");
        NIKUD_WORDS.put("אעמאל", "אַעְמָאל");
        NIKUD_WORDS.put("אבטאל", "אַבְטָאל");
        NIKUD_WORDS.put("אמת׳אל", "אַמְתָ׳אל");
        NIKUD_WORDS.put("אשכאל", "אַשְׁכָאל");
        NIKUD_WORDS.put("אג׳יאל", "אַגְ׳יָאל");
        // בלי דגש מדומה בבניין VIII/انـ עם כינוי:
        // אשתאקלך/אשתרוני/אנכתב/אנתהית/אנתבה/אנטיני,
        // ולולו לוּלוּ, דייעה/לדייעה כמו בדיעה. ض=ד.
        NIKUD_WORDS.put("לולו", "לוּלוּ");
        NIKUD_WORDS.put("אשתאקלך", "אַשְׁתָאקְלַךְ");
        NIKUD_WORDS.put("אשתאקלו", "אַשְׁתָאקְלוּ");
        NIKUD_WORDS.put("אשתרוני", "אַשְׁתְרוּנִי");
        NIKUD_WORDS.put("אנכתב", "אַנְכַּתַב");
        NIKUD_WORDS.put("אנכתבת", "אַנְכַּתַבְת");
        NIKUD_WORDS.put("אנתהית", "אַנְתְהִית");
        NIKUD_WORDS.put("אנתבה", "אַנְתַבֵה");
        NIKUD_WORDS.put("אנתבהו", "אַנְתַבְהוּ");
        NIKUD_WORDS.put("אנתבהי", "אַנְתַבְהִי");
        NIKUD_WORDS.put("אנתבהת", "אַנְתַבַהְת");
        NIKUD_WORDS.put("אנטיני", "אַנְטִינִי");
        NIKUD_WORDS.put("אנטיך", "אַנְטִיךְ");
        NIKUD_WORDS.put("אנטיה", "אַנְטִיה");
        NIKUD_WORDS.put("אנטיהא", "אַנְטִיהָא");
        NIKUD_WORDS.put("דייעה", "דַּיְעָה");
        NIKUD_WORDS.put("לדייעה", "לִדַּיְעָה");
        NIKUD_WORDS.put("זלמה", "זַלְמָה");
        NIKUD_WORDS.put("שתי", "שַׁתִי");
        // ניקוד לצורות המילון החדשות כפי ששרים.
        NIKUD_WORDS.put("אינתמא", "אִנְתֻמָא");
        NIKUD_WORDS.put("אינתן", "אִנְתַן");
        NIKUD_WORDS.put("מיחאנה", "מִיחָאנָה");
        NIKUD_WORDS.put("פרחתי", "פַרְחִתִי");
        NIKUD_WORDS.put("פרחתך", "פַרְחִתַךְ");
        NIKUD_WORDS.put("פרחתו", "פַרְחִתוּ");
        NIKUD_WORDS.put("פרחתנא", "פַרְחִתְנָא");
        NIKUD_WORDS.put("חירתי", "חִירְתִי");
        NIKUD_WORDS.put("חירתך", "חִירְתַךְ");
        NIKUD_WORDS.put("חירתו", "חִירְתוּ");
        NIKUD_WORDS.put("פהמני", "פַהִמְנִי");
        NIKUD_WORDS.put("פהמך", "פַהִמְך");
        NIKUD_WORDS.put("פהמו", "פַהִמוּ");
        NIKUD_WORDS.put("פהמהא", "פַהִמְהָא");
        NIKUD_WORDS.put("באולהא", "בָּאוּלְהָא");
        NIKUD_WORDS.put("באולהום", "בָּאוּלְהוּם");
        NIKUD_WORDS.put("באולנא", "בָּאוּלְנָא");
        NIKUD_WORDS.put("באולי", "בָּאוּלִי");
        NIKUD_WORDS.put("הייאול", "הִייָאוּל");
        NIKUD_WORDS.put("הייאולך", "הִייָאוּלְך");
        NIKUD_WORDS.put("הייאולנא", "הִייָאוּלְנָא");
        NIKUD_WORDS.put("הייאולי", "הִייָאוּלִי");
        NIKUD_WORDS.put("האעלם", "הָאעַלְם");
        NIKUD_WORDS.put("האפהם", "הָאפַהְם");
        NIKUD_WORDS.put("האקרב", "הָאקַרְב");
        NIKUD_WORDS.put("האבעד", "הָאבַעְד");
        NIKUD_WORDS.put("האד׳כר", "הָאדַ׳כְר");
        NIKUD_WORDS.put("האטמן", "הָאטַמַן");
        NIKUD_WORDS.put("האעלמך", "הָאעַלְמְך");
        NIKUD_WORDS.put("האפהמך", "הָאפַהְמְך");
        NIKUD_WORDS.put("האקרבך", "הָאקַרְבְּך");
        NIKUD_WORDS.put("האבעדך", "הָאבַעְדְּך");
        NIKUD_WORDS.put("האד׳כרך", "הָאדַ׳כְרְך");
        NIKUD_WORDS.put("האטמנך", "הָאטַמְנְך");
        NIKUD_WORDS.put("האעלמני", "הָאעַלְמְנִי");
        NIKUD_WORDS.put("האפהמני", "הָאפַהְמַנִי");
        NIKUD_WORDS.put("האטמני", "הָאטַמְנִי");
        NIKUD_WORDS.put("האעלמהא", "הָאעַלְמְהָא");
        NIKUD_WORDS.put("האפהמהא", "הָאפַהְמַהָא");
        NIKUD_WORDS.put("האטמנהא", "הָאטַמְנְהָא");
        NIKUD_WORDS.put("ביסתנאך", "בִּיסְתַנָּאךְ");
        NIKUD_WORDS.put("ביסתנאהא", "בִּיסְתַנָּאהָא");
        NIKUD_WORDS.put("ביסתנאני", "בִּיסְתַנָּאנִי");
        NIKUD_WORDS.put("ביסתנאכום", "בִּיסְתַנָּאכוּם");
        NIKUD_WORDS.put("ביסתנאהום", "בִּיסְתַנָּאהוּם");
        NIKUD_WORDS.put("בסתנאני", "בַּסְתַנָּאנִי");
        NIKUD_WORDS.put("בסתנאכום", "בַּסְתַנָּאכוּם");
        NIKUD_WORDS.put("בסתנאהום", "בַּסְתַנָּאהוּם");
        NIKUD_WORDS.put("ע׳נחיב", "עַ׳נְחִיב");
        NIKUD_WORDS.put("ע׳נחיבך", "עַ׳נְחִיבְך");
        NIKUD_WORDS.put("ע׳נחיבהא", "עַ׳נְחִיבַהָא");
        NIKUD_WORDS.put("ע׳נחיבו", "עַ׳נְחִיבוּ");
        NIKUD_WORDS.put("ע׳נחיבכום", "עַ׳נְחִיבְּכוּם");
        // 52.8: ניקוד כפי ששרים, בלי דגש מדומה ובלי חסר:
        // גזעי שמש לבדם בלי דגש (ضبط דַבְט, دقيقة דַקִיקָה),
        // עם תחילית בדגש־הטמעה (بالضبط בִּדַּבְט, للسما
        // לִסַּמָא); בית עם תחילית־ירח (بالبيت בִּלְבַּית,
        // לא בַּלַבִּית); בניין III מדבר (أصالح אֻצָאלֵח,
        // לא אַצָּאלֵח); בניין V (تتحدث תַתַחַדַּת׳, שדה
        // אמיתית על ד׳); انـ/اتـ (انحب אַנְחַבּ); עתיד
        // (هرجع הָארְגַ׳ע בלי דגש בר׳, انسيني אַנְסִינִי);
        // מילות־פונקציה (بينما בֵּינַמָא, عندما עִנְדַמָא,
        // مثلما מִתְלַמָא); המזה על ואו (كؤوس כֻּאוּס).
        NIKUD_WORDS.put("דבט", "דַבְט");
        NIKUD_WORDS.put("זבט", "זַבְט");
        NIKUD_WORDS.put("דקיקה", "דַקִיקָה");
        NIKUD_WORDS.put("שארע", "שָׁארִע");
        NIKUD_WORDS.put("בלבית", "בִּלְבַּית");
        NIKUD_WORDS.put("ללבית", "לִלְבַּית");
        NIKUD_WORDS.put("ולבית", "וַלְבַּית");
        NIKUD_WORDS.put("כלבית", "כַּלְבַּית");
        NIKUD_WORDS.put("פלבית", "פַלְבַּית");
        NIKUD_WORDS.put("אצאלח", "אֻצָאלֵח");
        NIKUD_WORDS.put("אסאמח", "אֻסָאמֵח");
        NIKUD_WORDS.put("אעאנק", "אֻעָאנֵק");
        NIKUD_WORDS.put("אצאפח", "אֻצָאפֵח");
        NIKUD_WORDS.put("אשארך", "אֻשָארֵךְ");
        NIKUD_WORDS.put("אקאבל", "אֻקָאבֵל");
        NIKUD_WORDS.put("אעאתב", "אֻעָאתֵב");
        NIKUD_WORDS.put("אח׳אטב", "אֻחָ׳אטֵב");
        NIKUD_WORDS.put("אנאדי", "אֻנָאדִי");
        NIKUD_WORDS.put("אקאתל", "אֻקָאתֵל");
        NIKUD_WORDS.put("תתחדת׳", "תַתַחַדַּת׳");
        NIKUD_WORDS.put("תתכלם", "תַתַכַלַּם");
        NIKUD_WORDS.put("תתעלם", "תַתַעַלַּם");
        NIKUD_WORDS.put("תתאלם", "תַתַאַלַּם");
        NIKUD_WORDS.put("תתד׳כר", "תַתַדַ׳כַּר");
        NIKUD_WORDS.put("תתפכר", "תַתַפַכַּר");
        NIKUD_WORDS.put("אנחב", "אַנְחַבּ");
        NIKUD_WORDS.put("אתחב", "אַתְחַבּ");
        NIKUD_WORDS.put("יתחב", "יִתְחַבּ");
        NIKUD_WORDS.put("ינחב", "יִנְחַבּ");
        NIKUD_WORDS.put("הארג׳ע", "הָארְגַ׳ע");
        NIKUD_WORDS.put("הארוח", "הָארוּח");
        NIKUD_WORDS.put("האשוף", "הָאשׁוּף");
        NIKUD_WORDS.put("האסהר", "הָאסְהַר");
        NIKUD_WORDS.put("אנסיני", "אַנְסִינִי");
        NIKUD_WORDS.put("האכון", "הָאכוּן");
        NIKUD_WORDS.put("האבקא", "הָאבְּקָא");
        NIKUD_WORDS.put("האעדי", "הָאעַדִי");
        NIKUD_WORDS.put("האטיר", "הָאטִיר");
        NIKUD_WORDS.put("האחיב", "הָאחִיב");
        NIKUD_WORDS.put("בינמא", "בֵּינַמָא");
        NIKUD_WORDS.put("ענדמא", "עִנְדַמָא");
        NIKUD_WORDS.put("כלמא", "כֻּלַּמָא");
        NIKUD_WORDS.put("מהמא", "מַהְמָא");
        NIKUD_WORDS.put("רבמא", "רֻבַּמָא");
        NIKUD_WORDS.put("טאלמא", "טָאלַמָא");
        NIKUD_WORDS.put("קלמא", "קַלַּמָא");
        NIKUD_WORDS.put("חית׳מא", "חַיְתַ׳מָא");
        NIKUD_WORDS.put("רית׳מא", "רַיְתַ׳מָא");
        NIKUD_WORDS.put("דונמא", "דוּנַמָא");
        NIKUD_WORDS.put("מתלמא", "מִתְלַמָא");
        NIKUD_WORDS.put("כמא", "כַּמָא");
        NIKUD_WORDS.put("בלא", "בִּלָא");
        NIKUD_WORDS.put("עסא", "עַסָא");
        NIKUD_WORDS.put("כואוס", "כֻּאוּס");
        NIKUD_WORDS.put("רואוס", "רֻאוּס");
        NIKUD_WORDS.put("רואוף", "רַאוּף");
        NIKUD_WORDS.put("מואמן", "מֻאְמִן");
        NIKUD_WORDS.put("מואמנה", "מֻאְמִנָה");
        NIKUD_WORDS.put("מואמנין", "מֻאְמִנִין");
        NIKUD_WORDS.put("לולואה", "לֻאְלוּאָה");
        NIKUD_WORDS.put("אולהאלי", "אֻוּלְהָאלִי");
        NIKUD_WORDS.put("אולהאלך", "אֻוּלְהָאלְך");
        NIKUD_WORDS.put("האולהאלך", "הָאוּלְהָאלְך");
        NIKUD_WORDS.put("האחיבהאלך", "הָאחִיבְּהָאלְך");
        NIKUD_WORDS.put("האג׳יבהאלך", "הָאגִ׳יבְהָאלְך");
        NIKUD_WORDS.put("הייאולהאלי", "הַיָּאוּלְהָאלִי");
        NIKUD_WORDS.put("מעיש", "מַעִיש");
        NIKUD_WORDS.put("מעאכש", "מַעָאכְש");
        NIKUD_WORDS.put("ליכש", "לִיכְש");
        NIKUD_WORDS.put("מנוש", "מַנוּש");
        // ביקורת ניקוד כפי ששרים, בלי דגש מדומה ובלי חסר:
        // גזעי־שמש לבדם בלי דגש (درب דַרְב, زحمة זַחְמָה,
        // ضلمة דַלְמָה ض=ד, ظن זַן ظ=ז), עם תחילית
        // בדגש־הטמעה (بالدرب בִּדַּרְב, للزحمة לִזַּחְמָה,
        // والضلمة וַדַּלְמָה); שמות זמרות (عايدة עָאידָה,
        // لميعة לַמִיעָה, مديحة מַדִיחָה, خضرة חַ׳דְרָה);
        // חלבי عبـ (عبغني עַבְעַ׳נִי) ומגרבי غنـ (غنرجع
        // עַ׳נְרְגַ׳ע, בלי דגש בג׳); צ׳ עיראקית בהווה
        // (بحبج בַּחִיבְצ׳, بشوفج בַּשׁוּפְצ׳); שלילת
        // מגרבי (ما كنحبكش מַכְנְחִיבַכְש); فرحت פַרַחְת,
        // أكره אַכְרָה.
        NIKUD_WORDS.put("דרב", "דַרְב");
        NIKUD_WORDS.put("זחמה", "זַחְמָה");
        NIKUD_WORDS.put("דלמה", "דַלְמָה");
        NIKUD_WORDS.put("צחרא", "צַחְרָא");
        NIKUD_WORDS.put("תראב", "תֻרָאב");
        NIKUD_WORDS.put("ת׳לוג׳", "תֻ׳לוּג׳");
        NIKUD_WORDS.put("ד׳אכרה", "דָ׳אכִרָה");
        NIKUD_WORDS.put("שג׳ר", "שַׁגַ׳ר");
        NIKUD_WORDS.put("דבאב", "דַבָאב");
        NIKUD_WORDS.put("טיור", "טֻיוּר");
        NIKUD_WORDS.put("זעל", "זַעַל");
        NIKUD_WORDS.put("שך", "שַׁך");
        NIKUD_WORDS.put("זן", "זַן");
        NIKUD_WORDS.put("דחק", "דַחְק");
        NIKUD_WORDS.put("ד׳כר", "דִ׳כְר");
        NIKUD_WORDS.put("שכר", "שֻׁכְר");
        NIKUD_WORDS.put("צלאה", "צַלָאה");
        NIKUD_WORDS.put("תובה", "תַוְבָה");
        NIKUD_WORDS.put("ד׳נב", "דַ׳נְב");
        NIKUD_WORDS.put("נפס", "נַפְס");
        NIKUD_WORDS.put("ד׳את", "דָ׳את");
        NIKUD_WORDS.put("צבח", "צֻבְח");
        NIKUD_WORDS.put("עאידה", "עָאידָה");
        NIKUD_WORDS.put("למיעה", "לַמִיעָה");
        NIKUD_WORDS.put("מדיחה", "מַדִיחָה");
        NIKUD_WORDS.put("ח׳דרה", "חַ׳דְרָה");
        NIKUD_WORDS.put("מרוה", "מַרְוָה");
        NIKUD_WORDS.put("פתחיה", "פַתְחִיָּה");
        NIKUD_WORDS.put("זינה", "זֵינָה");
        NIKUD_WORDS.put("פרחת", "פַרְחַת");
        NIKUD_WORDS.put("אכרה", "אַכְרָה");
        NIKUD_WORDS.put("עבע׳ני", "עַבְעַ׳נִי");
        NIKUD_WORDS.put("עבשופך", "עַבְשׁוּפְך");
        NIKUD_WORDS.put("עבכתב", "עַבְכְתִב");
        NIKUD_WORDS.put("עבסמע", "עַבְסְמַע");
        NIKUD_WORDS.put("עברוח", "עַבְרוּח");
        NIKUD_WORDS.put("עבג׳י", "עַבְגִ׳י");
        NIKUD_WORDS.put("עבנאם", "עַבְנָאם");
        NIKUD_WORDS.put("נפסהא", "נַפְסְהָא");
        NIKUD_WORDS.put("נפסי", "נַפְסִי");
        NIKUD_WORDS.put("נפסך", "נַפְסַךְ");
        NIKUD_WORDS.put("נפסכי", "נַפְסִכִי");
        NIKUD_WORDS.put("נפסו", "נַפְסוּ");
        NIKUD_WORDS.put("נפסנא", "נַפְסְנָא");
        NIKUD_WORDS.put("נפסכום", "נַפְסְכּוּם");
        NIKUD_WORDS.put("נפסהום", "נַפְסְהוּם");
        NIKUD_WORDS.put("נפסכון", "נַפְסְכּוּן");
        NIKUD_WORDS.put("נפסכו", "נַפְסְכּוּ");
        NIKUD_WORDS.put("נפסכומא", "נַפְסְכּוּמָא");
        NIKUD_WORDS.put("נפסהומא", "נַפְסְהוּמָא");
        NIKUD_WORDS.put("בנפסי", "בִּנַפְסִי");
        NIKUD_WORDS.put("לנפסך", "לִנַפְסַךְ");
        NIKUD_WORDS.put("כנפסי", "כַּנַפְסִי");
        // عمر + כינוי בניקוד פיוטים כפי ששרים
        NIKUD_WORDS.put("עומרהא", "עוּמְרַהָא");
        NIKUD_WORDS.put("עומרך", "עוּמְרַךְ");
        NIKUD_WORDS.put("עומריכי", "עוּמְרִיכִי");
        NIKUD_WORDS.put("עומרו", "עוּמְרוּ");
        NIKUD_WORDS.put("עומרנא", "עוּמְרְנָא");
        NIKUD_WORDS.put("עומרכום", "עוּמְרְכּוּם");
        NIKUD_WORDS.put("עומרהום", "עוּמְרְהוּם");
        NIKUD_WORDS.put("עומרכון", "עוּמְרְכּוּן");
        NIKUD_WORDS.put("עומרהון", "עוּמְרְהוּן");
        NIKUD_WORDS.put("עומריכו", "עוּמְרִיכוּ");
        NIKUD_WORDS.put("עומרכומא", "עוּמְרְכּוּמָא");
        NIKUD_WORDS.put("עומרהומא", "עוּמְרְהוּמָא");
        NIKUD_WORDS.put("בעומרי", "בִּעוּמְרִי");
        NIKUD_WORDS.put("לעומרך", "לִעוּמְרַךְ");
        NIKUD_WORDS.put("כעומרי", "כַּעוּמְרִי");
        NIKUD_WORDS.put("ע׳נרג׳ע", "עַ׳נְרְגַ׳ע");
        NIKUD_WORDS.put("ע׳נשופך", "עַ׳נְשׁוּפְך");
        NIKUD_WORDS.put("ע׳נע׳ני", "עַ׳נְעַ׳נִי");
        NIKUD_WORDS.put("ע׳נמשי", "עַ׳נְמְשִׁי");
        NIKUD_WORDS.put("ע׳ננאם", "עַ׳נְנָאם");
        NIKUD_WORDS.put("מכנחיבכש", "מַכְנְחִיבַכְש");
        NIKUD_WORDS.put("מכיחיבכש", "מַכִיחִיבַכְש");
        NIKUD_WORDS.put("מכתחיבכש", "מַכְתְחִיבַכְש");
        NIKUD_WORDS.put("בחיבצ׳", "בַּחִיבְצ׳");
        NIKUD_WORDS.put("בשופצ׳", "בַּשׁוּפְצ׳");
        NIKUD_WORDS.put("בכתבצ׳", "בַּכְתִבְצ׳");
        NIKUD_WORDS.put("בסמעצ׳", "בַּסְמַעְצ׳");
        NIKUD_WORDS.put("בערפצ׳", "בַּעְרִפְצ׳");
        NIKUD_WORDS.put("בנחיבצ׳", "בַּנְחִיבְצ׳");
        NIKUD_WORDS.put("בתחיבצ׳", "בַּתְחִיבְצ׳");
        NIKUD_WORDS.put("יחיבצ׳", "יַחִיבְצ׳");
        NIKUD_WORDS.put("תחיבצ׳", "תַּחִיבְצ׳");
        NIKUD_WORDS.put("נחיבצ׳", "נַחִיבְצ׳");
        NIKUD_WORDS.put("ביע׳ניצ׳", "בִּיעַ׳נִיצ׳");
        NIKUD_WORDS.put("בבכיצ׳", "בַּבְכִּיצ׳");
        NIKUD_WORDS.put("במשיצ׳", "בַּמְשִׁיצ׳");
        NIKUD_WORDS.put("ברג׳עצ׳", "בַּרְגַ׳עְצ׳");
        NIKUD_WORDS.put("בנאמצ׳", "בַּנָאמְצ׳");
        NIKUD_WORDS.put("בלעבצ׳", "בַּלְעַבְצ׳");
        NIKUD_WORDS.put("בדחקצ׳", "בַּדְחַקְצ׳");
        NIKUD_WORDS.put("בקאבלצ׳", "בַּקָאבְלְצ׳");
        NIKUD_WORDS.put("בסיבצ׳", "בַּסִיבְצ׳");
        NIKUD_WORDS.put("בנסאצ׳", "בַּנְסָאצ׳");
        NIKUD_WORDS.put("בסאפרצ׳", "בַּסָאפְרְצ׳");
        NIKUD_WORDS.put("בסהרצ׳", "בַּסְהַרְצ׳");
        NIKUD_WORDS.put("בפכרצ׳", "בַּפַכִּרְצ׳");
        NIKUD_WORDS.put("בחלמצ׳", "בַּחִלְמְצ׳");
        NIKUD_WORDS.put("בקדרצ׳", "בַּקְדִרְצ׳");
        NIKUD_WORDS.put("בסתנאצ׳", "בַּסְתַנָאצ׳");
        NIKUD_WORDS.put("בצחאצ׳", "בַּצְחָאצ׳");
        NIKUD_WORDS.put("בתכלמצ׳", "בַּתְכַלַּמְצ׳");
        NIKUD_WORDS.put("בכונצ׳", "בַּכוּנְצ׳");
        NIKUD_WORDS.put("בג׳יצ׳", "בַּגִ׳יצ׳");
        NIKUD_WORDS.put("ברוחצ׳", "בַּרוּחְצ׳");
        // 53.0: ניקוד כפי ששרים — שם נקבי, שמש, דיאלקט,
        // שמות זמרות, ציווי/עבר־נקבה. ض=ד, ظ=ז.
        // פריד חכאית גרמי חִכַאיִת גַּרְמִי נשמר.
        NIKUD_WORDS.put("מוג׳ה", "מַוְגָ׳ה");
        NIKUD_WORDS.put("מחטה", "מַחַטָּה");
        NIKUD_WORDS.put("רסאלה", "רִסָאלָה");
        NIKUD_WORDS.put("רואיה", "רִוָאיָה");
        NIKUD_WORDS.put("מסרחיה", "מַסְרַחִיָּה");
        NIKUD_WORDS.put("לוחה", "לַוְחָה");
        NIKUD_WORDS.put("ע׳ימה", "עַ׳יְמָה");
        NIKUD_WORDS.put("סיארה", "סַיָּארָה");
        NIKUD_WORDS.put("ספינה", "סַפִינָה");
        NIKUD_WORDS.put("סחאבה", "סַחָאבָה");
        NIKUD_WORDS.put("שרפה", "שֻׁרְפָה");
        NIKUD_WORDS.put("צאלה", "צָאלָה");
        NIKUD_WORDS.put("צח׳רה", "צַחְ׳רָה");
        NIKUD_WORDS.put("טאולה", "טָאוְלָה");
        NIKUD_WORDS.put("טיארה", "טַיָּארָה");
        NIKUD_WORDS.put("זהריה", "זַהְרִיָּה");
        NIKUD_WORDS.put("סהריה", "סַהְרִיָּה");
        NIKUD_WORDS.put("בייוג׳עני", "בִּייוּגַ׳עְנִי");
        NIKUD_WORDS.put("בייוג׳עך", "בִּייוּגַ׳עַךְ");
        NIKUD_WORDS.put("בתוג׳עני", "בִּתוּגַ׳עְנִי");
        NIKUD_WORDS.put("וג׳עני", "וַגַ׳עְנִי");
        NIKUD_WORDS.put("וג׳עך", "וַגַ׳עַךְ");
        NIKUD_WORDS.put("יאריתני", "יָארִיתְנִי");
        NIKUD_WORDS.put("נאטר", "נָאטֵר");
        NIKUD_WORDS.put("נאטראך", "נָאטְרָאךְ");
        NIKUD_WORDS.put("בתיזעל", "בִּתִזְעַל");
        NIKUD_WORDS.put("ביזעל", "בִּיזְעַל");
        NIKUD_WORDS.put("בניזעל", "בִּנִזְעַל");
        NIKUD_WORDS.put("תיזעל", "תִזְעַל");
        NIKUD_WORDS.put("ייזעל", "יִזְעַל");
        NIKUD_WORDS.put("ניזעל", "נִזְעַל");
        NIKUD_WORDS.put("תדלל", "תְּדַלַּל");
        NIKUD_WORDS.put("דלעני", "דַלַּעְנִי");
        NIKUD_WORDS.put("מזאהר", "מַזָאהֵר");
        NIKUD_WORDS.put("ישתריך", "יִשְׁתִרִיךְ");
        NIKUD_WORDS.put("ישתרי", "יִשְׁתִרִי");
        NIKUD_WORDS.put("וחא", "וָחָה");
        NIKUD_WORDS.put("אשנו", "אַשְׁנוּ");
        NIKUD_WORDS.put("דע׳יא", "דַעְ׳יָא");
        NIKUD_WORDS.put("כויס", "כְּוַיִּס");
        NIKUD_WORDS.put("מליח", "מְלִיח");
        NIKUD_WORDS.put("אקף", "אַקַף");
        NIKUD_WORDS.put("כלימני", "כַּלִּימְנִי");
        NIKUD_WORDS.put("ערפני", "עַרַפְנִי");
        NIKUD_WORDS.put("איסתנאני", "אִיסְתַנָּאנִי");
        NIKUD_WORDS.put("ביאוללי", "בִּיאוּלְלִי");
        NIKUD_WORDS.put("ביחכילי", "בִּיחְכִילִי");
        NIKUD_WORDS.put("ביבעתלי", "בִּיבְעַתְלִי");
        NIKUD_WORDS.put("ביג׳יבלי", "בִּיגִ׳יבְלִי");
        NIKUD_WORDS.put("ביע׳פרלי", "בִּיעְ׳פִרְלִי");
        NIKUD_WORDS.put("ח׳לפך", "חַ׳לְפַךְ");
        NIKUD_WORDS.put("אמאמך", "אָמָאמַךְ");
        NIKUD_WORDS.put("נאחיתך", "נָאחִיתַךְ");
        NIKUD_WORDS.put("צובך", "צוֹבַךְ");
        NIKUD_WORDS.put("תג׳אהך", "תִּגָ׳אהַךְ");
        NIKUD_WORDS.put("קבאלך", "קְבָּאלַךְ");
        NIKUD_WORDS.put("חיאלך", "חִיַאלַךְ");
        NIKUD_WORDS.put("משאנא", "מִשָׁאנָּא");
        NIKUD_WORDS.put("מאתת", "מָאתַת");
        NIKUD_WORDS.put("נאמת", "נָאמַת");
        NIKUD_WORDS.put("תעבת", "תַעַבְת");
        NIKUD_WORDS.put("כברת", "כַּבְרַת");
        NIKUD_WORDS.put("צע׳רת", "צַעְ׳רַת");
        NIKUD_WORDS.put("תנסא", "תִנְסָא");
        NIKUD_WORDS.put("פאדיה", "פָּאדִיה");
        NIKUD_WORDS.put("האדיה", "הָאדִיה");
        NIKUD_WORDS.put("ראויה", "רָאוִיה");
        NIKUD_WORDS.put("נאדרה", "נָאדִרָה");
        NIKUD_WORDS.put("סאריה", "סָארִיה");
        NIKUD_WORDS.put("פהימה", "פַּהִימָה");
        NIKUD_WORDS.put("עאפיה", "עָאפִיה");
        NIKUD_WORDS.put("סמיה", "סֻמַיָּה");
        NIKUD_WORDS.put("תקיה", "תַּקִיָּה");
        NIKUD_WORDS.put("ח׳דוג׳ה", "חַ׳דוּגָ׳ה");
        NIKUD_WORDS.put("חמידה", "חַמִידָה");
        NIKUD_WORDS.put("כראמה", "כַּרָאמָה");
        NIKUD_WORDS.put("אמין", "אָמִין");
        NIKUD_WORDS.put("מרסאל", "מִרְסָאל");
        NIKUD_WORDS.put("אסוואס", "אַסַּוָּאס");
        NIKUD_WORDS.put("אטויליה", "אַטַּוִילִיָּה");
        NIKUD_WORDS.put("רסאלתצ׳", "רִסָאלַתְץ׳");
        NIKUD_WORDS.put("רואיתצ׳", "רִוָאיַתְץ׳");
        NIKUD_WORDS.put("מחטתצ׳", "מַחַטָּתְץ׳");
        NIKUD_WORDS.put("לוחתצ׳", "לַוְחַתְץ׳");
        NIKUD_WORDS.put("מוג׳תצ׳", "מַוְגַ׳תְץ׳");
        NIKUD_WORDS.put("קהוותצ׳", "קַהְוַתְצ׳");
        NIKUD_WORDS.put("שמעתצ׳", "שַׁמְעַתְץ׳");
        NIKUD_WORDS.put("ע׳ימתצ׳", "עַ׳יְמַתְץ׳");
        NIKUD_WORDS.put("בסמתצ׳", "בַּסְמַתְץ׳");
        NIKUD_WORDS.put("ח׳וטותצ׳", "חֻ׳טְוַתְץ׳");
        NIKUD_WORDS.put("המסתצ׳", "הַמְסַתְץ׳");
        NIKUD_WORDS.put("למסתצ׳", "לַמְסַתְץ׳");
        NIKUD_WORDS.put("שג׳רתצ׳", "שַׁגַ׳רַתְץ׳");
        NIKUD_WORDS.put("קצידתצ׳", "קַצִידַתְץ׳");
        NIKUD_WORDS.put("מסרחיתצ׳", "מַסְרַחִיָּתְץ׳");
        NIKUD_WORDS.put("נסמתצ׳", "נַסְמַתְץ׳");
        NIKUD_WORDS.put("ימצ׳", "יַמִּץ׳");
        NIKUD_WORDS.put("ואג׳ד", "וָאגִ׳ד");
        NIKUD_WORDS.put("דקו", "דַקּוּ");
        NIKUD_WORDS.put("קהווה", "קַהְוָה");
        NIKUD_WORDS.put("בסמה", "בַּסְמָה");
        NIKUD_WORDS.put("למסה", "לַמְסָה");
        // שמות וסמיכות כפי ששרים, בלי דגש מדומה:
        // فادي פָאדִי (לא פַאַדִּי), علاء עַלָא, سناء סַנָא,
        // هناء הַנָא, نجلاء נַגְ׳לָא, لمياء לַמְיָא,
        // علياء עַלְיָא, باسم בָּאסְם, هيام הֻיָאם,
        // سلافة סַלָאפָה, عقيلة עַקִילָה, منة מִנָּה,
        // درة דֻּרָּה, حلوة الحلوات חִלְוַת, جميلة
        // الجميلات גַ׳מִילַת, نسمة هوا נַסְמַת.
        // פריד חכאית גרמי חִכַאיִת גַּרְמִי נשמר.
        NIKUD_WORDS.put("פאדי", "פָאדִי");
        NIKUD_WORDS.put("סנא", "סַנָא");
        NIKUD_WORDS.put("נג׳לא", "נַגְ׳לָא");
        NIKUD_WORDS.put("למיא", "לַמְיָא");
        NIKUD_WORDS.put("באסם", "בָּאסְם");
        NIKUD_WORDS.put("היאם", "הֻיָאם");
        NIKUD_WORDS.put("סלאפה", "סַלָאפָה");
        NIKUD_WORDS.put("עקילה", "עַקִילָה");
        NIKUD_WORDS.put("מנה", "מִנָּה");
        NIKUD_WORDS.put("דרה", "דֻּרָּה");
        NIKUD_WORDS.put("חילות", "חִלְוַת");
        NIKUD_WORDS.put("ג׳מילת", "גַ׳מִילַת");
        NIKUD_WORDS.put("כבירת", "כַּבִּירַת");
        NIKUD_WORDS.put("כרימת", "כַּרִימַת");
        NIKUD_WORDS.put("נסמת", "נַסְמַת");
        NIKUD_WORDS.put("בכלימו", "בַּכַלִּימוּ");
        NIKUD_WORDS.put("בכלימהום", "בַּכַלִּימְהוּם");
        NIKUD_WORDS.put("בנאדיו", "בַּנָאדִיּוּ");
        NIKUD_WORDS.put("בחכיו", "בַּחְכִיּוּ");
        NIKUD_WORDS.put("בשתריו", "בַּשְׁתְּרִיּוּ");
        NIKUD_WORDS.put("בח׳ליו", "בַּחְ׳לִיּוּ");
        NIKUD_WORDS.put("בנסיו", "בַּנְסִיּוּ");
        NIKUD_WORDS.put("בסתנאו", "בַּסְתַנָּאוּ");
        NIKUD_WORDS.put("האסתנאו", "הָאסְתַנָּאוּ");
        NIKUD_WORDS.put("האסתנאהום", "הָאסְתַנָּאהוּם");
        NIKUD_WORDS.put("האנסאהום", "הָאנְסָאהוּם");
        // 53.3: ניסבה נקבית בדגש יּ כפי ששרים, ופלסטיני בט׳
        // כמו הכתיב: لبنانية לִבְנָאנִּיָה, فلسطيني פַלַסְטִינִי
        // (לא פַלַסְתִינִי), مصرية מַצְרִּיָה, سورية סוּרִּיָה.
        // עיראקי/ארדני נשמרים כנעולים: עִירָאקִי, אַרְדֻנִי.
        NIKUD_WORDS.put("לבנאניה", "לִבְנָאנִּיָה");
        NIKUD_WORDS.put("פלסטיני", "פַלַסְטִינִי");
        NIKUD_WORDS.put("פלסטיניה", "פַלַסְטִינִּיָה");
        NIKUD_WORDS.put("מצריה", "מַצְרִּיָה");
        NIKUD_WORDS.put("סוריה", "סוּרִּיָה");
        NIKUD_WORDS.put("עיראקיה", "עִירָאקִּיָה");
        NIKUD_WORDS.put("מע׳רבי", "מַעְ׳רִבִי");
        NIKUD_WORDS.put("מע׳רביה", "מַעְ׳רִבִּיָה");
        NIKUD_WORDS.put("תונסי", "תּוּנִסִי");
        NIKUD_WORDS.put("תונסיה", "תּוּנִסִּיָה");
        // التونسية אתונסיה נשארת אַתּוּנְסִיָּה כנעול (لطيفة التونسية).
        NIKUD_WORDS.put("ימניה", "יַמַנִּיָה");
        NIKUD_WORDS.put("ליביה", "לִיבִּיָה");
        NIKUD_WORDS.put("סודאני", "סוּדָאנִי");
        NIKUD_WORDS.put("סודאניה", "סוּדָאנִּיָה");
        NIKUD_WORDS.put("ארדניה", "אַרְדֻנִּיָה");
        NIKUD_WORDS.put("חלבי", "חַלַבִי");
        NIKUD_WORDS.put("שאמיה", "שָׁאמִּיָה");
        NIKUD_WORDS.put("ח׳ליג׳יה", "חַ׳לִיגִ׳יָה");
        NIKUD_WORDS.put("ג׳זאיריה", "גַּ׳זָאירִּיָה");
        NIKUD_WORDS.put("כויתי", "כֻּוֵיתִי");
        NIKUD_WORDS.put("כויתיה", "כֻּוֵיתִּיָה");
        NIKUD_WORDS.put("כוויתיה", "כֻּווֵיתִּיָה");
        NIKUD_WORDS.put("קטרי", "קַטַרִי");
        NIKUD_WORDS.put("קטריה", "קַטַרִּיָה");
        NIKUD_WORDS.put("בחריני", "בַּחְרֵינִי");
        NIKUD_WORDS.put("בחריניה", "בַּחְרֵינִּיָה");
        NIKUD_WORDS.put("עמאני", "עֻמָאנִי");
        NIKUD_WORDS.put("עמאניה", "עֻמָאנִּיָה");
        NIKUD_WORDS.put("אמאראתי", "אִמָארָאתִי");
        NIKUD_WORDS.put("אמאראתיה", "אִמָארָאתִּיָה");
        NIKUD_WORDS.put("מוריתאני", "מוּרִיתָאנִי");
        NIKUD_WORDS.put("מוריתאניה", "מוּרִיתָאנִּיָה");
        NIKUD_WORDS.put("צומאלי", "צוּמָאלִי");
        NIKUD_WORDS.put("צומאליה", "צוּמָאלִּיָה");
        NIKUD_WORDS.put("סעודיה", "סַעוּדִּיָה");
        // 53.3: אליף מקסורה בלי דגש מדומה ובתנועה כפי ששרים:
        // كبرى כֻּבְרָא (לא כַּבַּרָּה), بشرى בֻּשְרָא,
        // أخرى אֻחְ׳רָא, صغرى צֻעְ׳רָא, فتوى פַתְוָא,
        // مستشفى מֻסְתַשְפָא, مرتضى מֻרְתַדָא.
        NIKUD_WORDS.put("כברא", "כֻּבְרָא");
        NIKUD_WORDS.put("בושרא", "בֻּשְרָא");
        NIKUD_WORDS.put("אוח׳רא", "אֻחְ׳רָא");
        NIKUD_WORDS.put("צע׳רא", "צֻעְ׳רָא");
        NIKUD_WORDS.put("פדלא", "פֻדְלָא");
        NIKUD_WORDS.put("קצוא", "קֻצְוָא");
        NIKUD_WORDS.put("וסטא", "וֻסְטָא");
        NIKUD_WORDS.put("עזמא", "עֻזְמָא");
        NIKUD_WORDS.put("יסרא", "יֻסְרָא");
        NIKUD_WORDS.put("עסרא", "עֻסְרָא");
        NIKUD_WORDS.put("סעדא", "סֻעְדָא");
        // عليا עליא נשארת עַלַיָּא כפי ששרים (בצ עליא), לא עֻלְיָא.
        NIKUD_WORDS.put("פתוא", "פַתְוָא");
        NIKUD_WORDS.put("שכוא", "שַׁכְוָא");
        NIKUD_WORDS.put("דעוא", "דַּעְוָא");
        NIKUD_WORDS.put("בלוא", "בַּלְוָא");
        NIKUD_WORDS.put("חלוא", "חַלְוָא");
        NIKUD_WORDS.put("סלוא", "סַלְוָא");
        NIKUD_WORDS.put("נג׳ווא", "נַגְ׳וָא");
        NIKUD_WORDS.put("פדוא", "פַדְוָא");
        NIKUD_WORDS.put("מנתדא", "מֻנְתַדָא");
        NIKUD_WORDS.put("מסתשפא", "מֻסְתַשְפָא");
        NIKUD_WORDS.put("מג׳תבא", "מֻגְ׳תַבָא");
        NIKUD_WORDS.put("מנתהא", "מֻנְתַהָא");
        NIKUD_WORDS.put("מבתע׳א", "מֻבְתַעָ׳א");
        NIKUD_WORDS.put("מלתקא", "מֻלְתַקָא");
        NIKUD_WORDS.put("מרתדא", "מֻרְתַדָא");
        NIKUD_WORDS.put("מרעא", "מַרְעָא");
        NIKUD_WORDS.put("מסעא", "מַסְעָא");
        NIKUD_WORDS.put("מענא", "מַעְנָא");
        NIKUD_WORDS.put("מבנא", "מַבְנָא");
        NIKUD_WORDS.put("מע׳נא", "מַעְ׳נָא");
        NIKUD_WORDS.put("מלקא", "מַלְקָא");
        NIKUD_WORDS.put("חוסנא", "חֻסְנָא");
        NIKUD_WORDS.put("מתלא", "מִתְלָא");
        // 53.3: פعول ריבוי/מקור בקובוץ כפי ששרים, לא בפתח:
        // صدور צֻדוּר, شهور שֻׁהוּר, هموم הֻמוּם,
        // دخول דֻּח׳וּל, حضور חֻדוּר, شعور שֻׁעוּר.
        // فعول תואר נשמר בפתח: قبول קַבוּל, رسول רַסוּל,
        // صبور צַבוּר, غيور עַ׳יוּר (לא עִ׳יוּר).
        NIKUD_WORDS.put("צדור", "צֻדוּר");
        NIKUD_WORDS.put("שהור", "שֻׁהוּר");
        NIKUD_WORDS.put("דהור", "דֻּהוּר");
        NIKUD_WORDS.put("עהוד", "עֻהוּד");
        NIKUD_WORDS.put("ועוד", "וֻעוּד");
        NIKUD_WORDS.put("חדוד", "חֻדוּד");
        NIKUD_WORDS.put("ח׳דוד", "חֻ׳דוּד");
        NIKUD_WORDS.put("רמוש", "רֻמוּש");
        NIKUD_WORDS.put("אמור", "אֻמוּר");
        NIKUD_WORDS.put("עטור", "עֻטוּר");
        NIKUD_WORDS.put("ג׳סור", "גֻ׳סוּר");
        NIKUD_WORDS.put("קצור", "קֻצוּר");
        NIKUD_WORDS.put("צח׳ור", "צֻח׳וּר");
        NIKUD_WORDS.put("ג׳ד׳ור", "גֻ׳ד׳וּר");
        NIKUD_WORDS.put("המום", "הֻמוּם");
        NIKUD_WORDS.put("דח׳ול", "דֻּח׳וּל");
        NIKUD_WORDS.put("ח׳רוג׳", "חֻ׳רוּג׳");
        NIKUD_WORDS.put("ג׳לוס", "גֻּ׳לוּס");
        NIKUD_WORDS.put("וקוף", "וֻקוּף");
        NIKUD_WORDS.put("סכות", "סֻכוּת");
        NIKUD_WORDS.put("ודוח", "וֻדוּח");
        NIKUD_WORDS.put("זהור", "זֻהוּר");
        NIKUD_WORDS.put("מרור", "מֻרוּר");
        NIKUD_WORDS.put("חדור", "חֻדוּר");
        NIKUD_WORDS.put("סרור", "סֻרוּר");
        NIKUD_WORDS.put("ע׳רור", "עֻ׳רוּר");
        NIKUD_WORDS.put("שעור", "שֻׁעוּר");
        NIKUD_WORDS.put("הדוא", "הֻדוּא");
        NIKUD_WORDS.put("ע׳יור", "עַ׳יוּר");
        // 53.3: عبد + שם מיודע בתנועת גזע, לא בשווא:
        // عبد العزيز עַבְד אַלְעַזִיז, عبد الوهاب אַלְוַהָּאב,
        // عبد الكريم אַלְכַּרִים, عبد الملك אַלְמַלִךְ.
        // إفعال בחיריק: إلهام אִלְהָאם, إحسان אִחְסָאן,
        // إلياس אִלְיָאס, إشراق אִשְרָאק. إسلام/حورية
        // לפי הערבית למטה, כדי לא לשבור السلام/الحرية.
        NIKUD_WORDS.put("אלכרים", "אַלְכַּרִים");
        NIKUD_WORDS.put("אלחמיד", "אַלְחַמִיד");
        NIKUD_WORDS.put("אלעזיז", "אַלְעַזִיז");
        NIKUD_WORDS.put("אלוהאב", "אַלְוַהָּאב");
        NIKUD_WORDS.put("אלעלים", "אַלְעַלִים");
        NIKUD_WORDS.put("אלמלך", "אַלְמַלִךְ");
        NIKUD_WORDS.put("אלקדוס", "אַלְקֻדּוּס");
        NIKUD_WORDS.put("אלקהאר", "אַלְקַהָּאר");
        NIKUD_WORDS.put("אלע׳פור", "אַלְעַ׳פוּר");
        NIKUD_WORDS.put("אלפתאח", "אַלְפַתָּאח");
        NIKUD_WORDS.put("קדוס", "קֻדּוּס");
        NIKUD_WORDS.put("קהאר", "קַהָּאר");
        NIKUD_WORDS.put("פתאח", "פַתָּאח");
        NIKUD_WORDS.put("מלך", "מַלִךְ");
        NIKUD_WORDS.put("והאב", "וַהָּאב");
        NIKUD_WORDS.put("אלהאם", "אִלְהָאם");
        NIKUD_WORDS.put("אחסאן", "אִחְסָאן");
        NIKUD_WORDS.put("אכראם", "אִכְרָאם");
        NIKUD_WORDS.put("אליאס", "אִלְיָאס");
        // إدريس לפי הערבית למטה: الإدريسي נשאר אַלְאדַרִיסִי כנעול.
        NIKUD_WORDS.put("אח׳לאץ", "אִחְ׳לָאץ");
        NIKUD_WORDS.put("אקבאל", "אִקְבָּאל");
        NIKUD_WORDS.put("אסרא", "אִסְרָא");
        NIKUD_WORDS.put("אשראק", "אִשְרָאק");
        // 53.3: צורות חשופות/כינוי בלי דגש מדומה ב־ו:
        // مستني מִסְתַנִּי, رئيس רַאִיס, برشا בַּרְשָא,
        // أبوهم אַבּוּהוּם (לא אַבּוְּהוּם), ابن אִבְן,
        // هيكي הַיְכִי, صبية צַבִּיָה, النادية אַנָּאדִיָה,
        // فالهوى פַלְהַוָא כמו والهوى, ملاك מַלָאךְ.
        NIKUD_WORDS.put("מסתני", "מִסְתַנִּי");
        NIKUD_WORDS.put("מסתניה", "מִסְתַנִּיָה");
        NIKUD_WORDS.put("מסתניין", "מִסְתַנִּיִּין");
        NIKUD_WORDS.put("ראיס", "רַאִיס");
        NIKUD_WORDS.put("ראיסה", "רַאִיסָה");
        NIKUD_WORDS.put("ראיסי", "רַאִיסִי");
        NIKUD_WORDS.put("אראיס", "אַרַּאִיס");
        NIKUD_WORDS.put("ברשא", "בַּרְשָא");
        NIKUD_WORDS.put("שופתוני", "שׁוּפְתוּנִי");
        NIKUD_WORDS.put("שופתונא", "שׁוּפְתוּנָא");
        NIKUD_WORDS.put("שופתוהא", "שׁוּפְתוּהָא");
        NIKUD_WORDS.put("שופתוה", "שׁוּפְתוּהוּ");
        NIKUD_WORDS.put("אבוהום", "אַבּוּהוּם");
        NIKUD_WORDS.put("אבוכום", "אַבּוּכּוּם");
        NIKUD_WORDS.put("אבונא", "אַבּוּנָא");
        NIKUD_WORDS.put("אח׳והום", "אַח׳וּהוּם");
        NIKUD_WORDS.put("אח׳וכום", "אַח׳וּכּוּם");
        NIKUD_WORDS.put("אח׳ונא", "אַח׳וּנָא");
        NIKUD_WORDS.put("נסיתוני", "נִסִיתוּנִי");
        NIKUD_WORDS.put("חביתוני", "חַבֵּיתוּנִי");
        NIKUD_WORDS.put("כלמתוני", "כַּלַּמְתוּנִי");
        NIKUD_WORDS.put("אבן", "אִבְן");
        NIKUD_WORDS.put("אבנך", "אִבְנַךְ");
        NIKUD_WORDS.put("אבנהא", "אִבְנַהָא");
        NIKUD_WORDS.put("אבנהום", "אִבְנְהוּם");
        NIKUD_WORDS.put("היכי", "הַיְכִי");
        NIKUD_WORDS.put("איזייך", "אִיזַיִּיךְ");
        NIKUD_WORDS.put("צביה", "צַבִּיָה");
        NIKUD_WORDS.put("אנאדיה", "אַנָּאדִיָה");
        NIKUD_WORDS.put("פלהווא", "פַלְהַוָא");
        NIKUD_WORDS.put("מלאך", "מַלָאךְ");
        NIKUD_WORDS.put("מלוך", "מֻלוּךְ");
        NIKUD_WORDS.put("עבלה", "עַבְלָה");
        // 53.3: צ׳ עיראקית כפי ששרים: چان צַ׳אן (לא צִ׳אן),
        // احچي אַחְצִ׳י, چبير צִ׳בִּיר, چلمة צִ׳לְמָה,
        // چثير צִ׳תִ׳יר, هيچي הֵיצִ׳י. מגרבי: بركا בַּרְכָא,
        // باهي בַּאהִי, ارواح אַרְוָאח בלי דגש מדומה.
        NIKUD_WORDS.put("צ׳אן", "צַ׳אן");
        NIKUD_WORDS.put("אחצ׳י", "אַחְצִ׳י");
        NIKUD_WORDS.put("צ׳ביר", "צִ׳בִּיר");
        NIKUD_WORDS.put("צ׳בירה", "צִ׳בִּירָה");
        NIKUD_WORDS.put("צ׳למה", "צִ׳לְמָה");
        // چثير צ׳ת׳יר נשאר צַ׳תִ׳יר כנעול (حكاية چثير).
        NIKUD_WORDS.put("צ׳אנו", "צַ׳אנוּ");
        NIKUD_WORDS.put("צ׳אנת", "צַ׳אנַת");
        NIKUD_WORDS.put("היץ׳י", "הֵיצִ׳י");
        NIKUD_WORDS.put("שצ׳ם", "שַׁצִ׳ם");
        NIKUD_WORDS.put("אשצ׳ם", "אַשַּׁצִ׳ם");
        NIKUD_WORDS.put("בצ׳ית", "בְּצִ׳ית");
        NIKUD_WORDS.put("צ׳ד׳ב", "צִ׳דִ׳ב");
        NIKUD_WORDS.put("צ׳תף", "צִ׳תִף");
        NIKUD_WORDS.put("ברכא", "בַּרְכָא");
        NIKUD_WORDS.put("באהי", "בַּאהִי");
        NIKUD_WORDS.put("ארואח", "אַרְוָאח");
        // אחרי 53.4: ניקוד בלי דגש מדומה: باب בָּאב (לא
        // בַּאַבּ), ماضي מָאדִי (לא מַאַדִּי, ض=ד), فكل
        // פַכוּל/فمين פַמִין/فلازم פַלָאזְם/فممكن פַמוּמַכַן
        // (פ תחילית בלי דגש), مولاي מוֹלַאי, دايما דָאימַן.
        NIKUD_WORDS.put("באב", "בָּאב");
        NIKUD_WORDS.put("מאדי", "מָאדִי");
        NIKUD_WORDS.put("פכול", "פַכוּל");
        NIKUD_WORDS.put("פמין", "פַמִין");
        NIKUD_WORDS.put("פלאזם", "פַלָאזְם");
        NIKUD_WORDS.put("פמומכן", "פַמוּמַכַן");
        NIKUD_WORDS.put("מולאי", "מוֹלַאי");
        NIKUD_WORDS.put("בסמע", "בַּסְמַע");
        NIKUD_WORDS.put("בפתיכר", "בַּפְתִיכְר");
        // 53.7: ניקוד פיוטים לצורות המתוקנות
        NIKUD_WORDS.put("אניני", "אַנִינִי");
        NIKUD_WORDS.put("בעתילך", "בַּעַתִּלַּךְ");
        NIKUD_WORDS.put("חכיתילך", "חַכֵיתִלַּךְ");
        NIKUD_WORDS.put("קולתילך", "קוּלְתִלַּךְ");
        NIKUD_WORDS.put("מבתנאמשי", "מַבִּתְנַאמְשִׁי");
        NIKUD_WORDS.put("מתחמאשי", "מַתִחְמַאשִׁי");
        NIKUD_WORDS.put("בראוה", "בַּרָאוָה");
        NIKUD_WORDS.put("אמא", "אַמָּא");
        NIKUD_WORDS.put("מנון", "מִנּוּן");
        NIKUD_WORDS.put("מדיתון", "מַדֵּיתוּן");
        NIKUD_WORDS.put("מוטני", "מַוְטִנִי");
        NIKUD_WORDS.put("מוטן", "מַוְטַן");
        NIKUD_WORDS.put("ולי", "וִלִּי");
        NIKUD_WORDS.put("בלי", "בִּלִּי");
        NIKUD_WORDS.put("ללי", "לִלִּי");
        NIKUD_WORDS.put("אסתנאני", "אִסְתַנָּאנִי");
        NIKUD_WORDS.put("אמשי", "אַמְשִׁי");
        NIKUD_WORDS.put("בנת", "בִּנְת");
        NIKUD_WORDS.put("בנתך", "בִּנְתַךְ");
        NIKUD_WORDS.put("בנתי", "בִּנְתִי");
        NIKUD_WORDS.put("שבאכ", "שִׁבָּאכּ");
        NIKUD_WORDS.put("עא", "עַא");
        NIKUD_WORDS.put("בדייף", "בִּדַּיְף");
        NIKUD_WORDS.put("ימעוד", "יַמְעַוַּד");
        NIKUD_WORDS.put("ישג׳יך", "יִשְׁגִ׳יכּ");
        // 53.8: כינויי إلـ/لهن בניקוד כפי ששרים, בלי תנועה
        // מדומה: إلها אִילְהָא (לא אילַהַא), إلنا אִילְנָא,
        // إلكم אִילְכוּם, إلهم אִילְהוּם, إلهن אִילְהוּן,
        // إلك אִילַךְ, لهن לַהוּן (לא לַהַוַן).
        // إلي אילִי נעול בניקוד קודם, לא נוגעים בו.
        NIKUD_WORDS.put("אילהא", "אִילְהָא");
        NIKUD_WORDS.put("אילנא", "אִילְנָא");
        NIKUD_WORDS.put("אילכום", "אִילְכוּם");
        NIKUD_WORDS.put("אילהום", "אִילְהוּם");
        NIKUD_WORDS.put("אילהון", "אִילְהוּן");
        NIKUD_WORDS.put("אילך", "אִילַךְ");
        NIKUD_WORDS.put("להון", "לַהוּן");
        // 53.9: مصادر إنـ/افتعال/استفعال/إفعال בניקוד כפי
        // ששרים, בלי דגש מדומה על האות השנייה: انتصار
        // אִנְתִצָאר (לא אַנַּתְצָאר), انكسار אִנְכִסָאר,
        // اشتغال אִשְׁתִעָ׳אל, استقبال אִסְתִקְבָּאל (לא
        // אַסַּתְקְבָּאל), إتقان אִתְקָאן (לא אַתַּקָאן),
        // إبداع אִבְּדָאע. דגש־שמש אמיתי נשמר: الشمس אַשַּׁמְס.
        NIKUD_WORDS.put("אינתצאר", "אִנְתִצָאר");
        NIKUD_WORDS.put("אינכסאר", "אִנְכִסָאר");
        NIKUD_WORDS.put("אישתע׳אל", "אִשְׁתִעָ׳אל");
        NIKUD_WORDS.put("אישתיאק", "אִשְׁתִיָאק");
        NIKUD_WORDS.put("איעתראד", "אִעְתִרָאד");
        NIKUD_WORDS.put("איחתראם", "אִחְתִרָאם");
        NIKUD_WORDS.put("איח׳תיאר", "אִחְ׳תִיָאר");
        NIKUD_WORDS.put("איח׳תבאר", "אִחְ׳תִבָּאר");
        NIKUD_WORDS.put("איעתבאר", "אִעְתִבָּאר");
        NIKUD_WORDS.put("איהתמאם", "אִהְתִמָאם");
        NIKUD_WORDS.put("איסתקבאל", "אִסְתִקְבָּאל");
        NIKUD_WORDS.put("איסתסלאם", "אִסְתִסְלָאם");
        NIKUD_WORDS.put("איסתמאע", "אִסְתִמָאע");
        NIKUD_WORDS.put("איסתעדאד", "אִסְתִעְדָּאד");
        NIKUD_WORDS.put("איסתע׳פאר", "אִסְתִעְ׳פָּאר");
        NIKUD_WORDS.put("איסתרג׳אע", "אִסְתִרְגָּ׳אע");
        NIKUD_WORDS.put("אבדאע", "אִבְּדָאע");
        NIKUD_WORDS.put("אתקאן", "אִתְקָאן");
        NIKUD_WORDS.put("אעלאן", "אִעְלָאן");
        // 53.9: תחילית על צורה שלמה מיודעת בניקוד: بالعكس
        // בִּלְעַקְס, العكس אַלְעַקְס, بالهنا בִּלְהַנָא,
        // كالعادة כַּלְעָאדָה ו־عادة עָאדָה בלי דגש מדומה
        // בד׳ (לא כַּלַעָאדָּה/עָאדָּה), بالراحة בִּרָּאחָה,
        // بالتوفيق בִּתַּוְפִיק, بالروح בִּרּוּח, بالمرة
        // בִּלְמַרָּה, المرة אַלְמַרָּה — דגש־שמש אמיתי
        // אחרי תחילית, כמו بالشمس בִּשַּׁמְס.
        NIKUD_WORDS.put("עקס", "עַקְס");
        NIKUD_WORDS.put("אלעקס", "אַלְעַקְס");
        NIKUD_WORDS.put("בלעקס", "בִּלְעַקְס");
        NIKUD_WORDS.put("בלהנא", "בִּלְהַנָא");
        NIKUD_WORDS.put("עאדה", "עָאדָה");
        NIKUD_WORDS.put("עאדת", "עָאדְת");
        NIKUD_WORDS.put("כלעאדה", "כַּלְעָאדָה");
        NIKUD_WORDS.put("בראחה", "בִּרָּאחָה");
        NIKUD_WORDS.put("בתופיק", "בִּתַּוְפִיק");
        NIKUD_WORDS.put("בלמרה", "בִּלְמַרָּה");
        NIKUD_WORDS.put("אלמרה", "אַלְמַרָּה");
        // 53.9: هيجي הייג׳י בניקוד הַיְגִ׳י (לא הֵיצִ׳י
        // של هيچي), أكدب אַכְדִיב, كلمني כַּלִּמְנִי.
        NIKUD_WORDS.put("אכדיב", "אַכְדִיב");
        // 54.0 ניקוד כפי ששרים, בלי דגש מדומה: انساها
        // אַנְסָאהָא, هشوفه הָאשׁוּפוּ (לא הָאשּׁוּפוּ),
        // زهرة المدائن אַלְמַדָאאִין, ما كلموش מַכַלַמוּשׁ.
        NIKUD_WORDS.put("אנסאהא", "אַנְסָאהָא");
        NIKUD_WORDS.put("האשופו", "הָאשׁוּפוּ");
        NIKUD_WORDS.put("והאשופו", "וַהָאשׁוּפוּ");
        NIKUD_WORDS.put("אלמדאין", "אַלְמַדָאאִין");
        NIKUD_WORDS.put("מדאין", "מַדָאאִין");
        NIKUD_WORDS.put("מכלמוש", "מַכַלַמוּשׁ");
        // ـاوة/ـوة: חלאווה/דעווה/קהווה ובסמיכות חלאוות/
        // דעוות/קהוות, ה־ו נשמרת בכתיב ובניקוד.
        NIKUD_WORDS.put("חלאווה", "חַלָאוָה");
        NIKUD_WORDS.put("חלאוות", "חַלָאוַת");
        NIKUD_WORDS.put("דעווה", "דַעְוָה");
        NIKUD_WORDS.put("דעוות", "דַעְוַת");
        NIKUD_WORDS.put("קהוות", "קַהְוַת");
        // שלילת רבים ושלילה מחוברת כפי ששרים.
        NIKUD_WORDS.put("משופנאש", "מַשׁוּפְנָאשׁ");
        NIKUD_WORDS.put("מסמענאש", "מַסְמַעְנָאשׁ");
        NIKUD_WORDS.put("מסמעוש", "מַסְמְעוּשׁ");
        NIKUD_WORDS.put("מרדוש", "מַרַדּוּשׁ");
        NIKUD_WORDS.put("מג׳אוש", "מַגָ׳אוּשׁ");
        NIKUD_WORDS.put("מפהמוש", "מַפַהְמוּשׁ");
        NIKUD_WORDS.put("מקדרוש", "מַקַדְרוּשׁ");
        NIKUD_WORDS.put("מצדקוש", "מַצַדְקוּשׁ");
        NIKUD_WORDS.put("מאדרי", "מָאדְרִי");
        NIKUD_WORDS.put("מאבע׳יתש", "מַאבְעִ׳יתְשׁ");
        // الليلة دي/الورد جميل/أعطني الناي, مش هحبينا, فهمهم.
        NIKUD_WORDS.put("איללילה", "אִילְלַיְלָה");
        NIKUD_WORDS.put("אלוורד", "אַלְוַרְד");
        NIKUD_WORDS.put("אננאי", "אַנָּאי");
        NIKUD_WORDS.put("האחבינא", "הָאחִבִּינָא");
        NIKUD_WORDS.put("פהמהום", "פַהְמַהוּם");
        // שמות ב־ى/ء ושמות זמרים כפי ששרים.
        NIKUD_WORDS.put("סלמה", "סַלְמָה");
        NIKUD_WORDS.put("ארוה", "אַרְוָה");
        NIKUD_WORDS.put("סנאה", "סַנָאה");
        NIKUD_WORDS.put("עלאה", "עַלָאה");
        NIKUD_WORDS.put("ד׳כרה", "דִ׳כְרָה");
        NIKUD_WORDS.put("הודה", "הוּדָה");
        NIKUD_WORDS.put("עמרו", "עַמְרוּ");
        NIKUD_WORDS.put("עואד", "עַוָאד");
        NIKUD_WORDS.put("דומיניק", "דוּמִינִיק");
        NIKUD_WORDS.put("ניקול", "נִיקוּל");
        // עיראקי/מגרבי כפי ששרים: צ׳ינת, גמר, צ׳די, עוגוב.
        NIKUD_WORDS.put("צ׳ינת", "צִ׳ינְת");
        NIKUD_WORDS.put("גמר", "גַמַר");
        NIKUD_WORDS.put("צ׳די", "צִ׳דִי");
        NIKUD_WORDS.put("עוגוב", "עוּגוּב");
        NIKUD_WORDS.put("פלת", "פַלַת");
        // צ׳ עיראקית סופית בניקוד כמו בכתיב: הואצ׳/עיניצ׳/וינצ׳.
        NIKUD_WORDS.put("הואצ׳", "הוָאצ׳");
        NIKUD_WORDS.put("עיניצ׳", "עִינִיצ׳");
        NIKUD_WORDS.put("וינצ׳", "וֵינְצ׳");
        // 54.2: ניקוד פיוטים בלי דגש/אליף מדומה כפי ששרים:
        // ماني/مانو/مانها/مانك/مانا, لأني/كأني/لأنه/كأنه,
        // فاكرة/واقف, أبدا/فعلا/أصلا, إذن, فاس/دمشق/إسطنبول/
        // وهران, كلي, دعا, رضيت, بروح, بيناتنا, جوايا/برايا/
        // حواليا. פריד חכאית גרמי חִכַאיִת גַּרְמִי נשמר.
        NIKUD_WORDS.put("מאני", "מָאנִי");
        NIKUD_WORDS.put("מאנו", "מָאנוּ");
        NIKUD_WORDS.put("מאנהא", "מָאנְהָא");
        NIKUD_WORDS.put("מאנך", "מָאנַךְ");
        NIKUD_WORDS.put("מאנא", "מָאנָא");
        NIKUD_WORDS.put("ומאני", "וַמָאנִי");
        NIKUD_WORDS.put("פמאני", "פַמָאנִי");
        NIKUD_WORDS.put("לאני", "לַאִנִּי");
        NIKUD_WORDS.put("כאני", "כַּאִנִּי");
        NIKUD_WORDS.put("לאנו", "לַאִנּוּ");
        // לאכני/לאכנו כבר במילון הניקוד
        NIKUD_WORDS.put("פאכרה", "פָאכְרָה");
        NIKUD_WORDS.put("ואקף", "וָאקִף");
        NIKUD_WORDS.put("פעלן", "פַעְלַן");
        NIKUD_WORDS.put("אסלן", "אַסְלַן");
        NIKUD_WORDS.put("אד׳ן", "אַדַ׳ן");
        NIKUD_WORDS.put("פאס", "פָאס");
        NIKUD_WORDS.put("דמשק", "דִמַשְׁק");
        NIKUD_WORDS.put("אסטנבול", "אִסְטַנְבּוּל");
        NIKUD_WORDS.put("והראן", "וַהְרָאן");
        NIKUD_WORDS.put("כולי", "כֻּלִּי");
        NIKUD_WORDS.put("רדית", "רַדִית");
        // ברוח דו־משמעי (بروح/بالروح): הטמעת שמש נשמרת
        NIKUD_WORDS.put("בינאתנא", "בֵּינָאתְנָא");
        NIKUD_WORDS.put("בינאתכום", "בֵּינָאתְכוּם");
        NIKUD_WORDS.put("בינאתהום", "בֵּינָאתְהוּם");
        NIKUD_WORDS.put("בינאתי", "בֵּינָאתִי");
        NIKUD_WORDS.put("בינאתך", "בֵּינָאתְךְ");
        NIKUD_WORDS.put("בינאתו", "בֵּינָאתוּ");
        NIKUD_WORDS.put("בינאתהא", "בֵּינָאתְהָא");
        NIKUD_WORDS.put("בראיא", "בַּרָאיָא");
        NIKUD_WORDS.put("חואליא", "חַוָאלִיָא");
        NIKUD_WORDS.put("חואליך", "חַוָאלִיךְ");
        NIKUD_WORDS.put("חואלינא", "חַוָאלִינָא");
        // 54.2: שמות־ة/ניסבה/תנוין בניקוד כפי ששרים.
        NIKUD_WORDS.put("עידה", "עַיְדָה");
        NIKUD_WORDS.put("חארת׳ה", "חָארִתָ׳ה");
        NIKUD_WORDS.put("חפצה", "חַפְצָה");
        NIKUD_WORDS.put("מימונה", "מַיְמוּנָה");
        NIKUD_WORDS.put("ג׳ויריה", "גֻ׳וַיְרִיָה");
        NIKUD_WORDS.put("רמלה", "רַמְלָה");
        NIKUD_WORDS.put("סודה", "סַוְדָה");
        NIKUD_WORDS.put("מעאויה", "מֻעָאוִיָה");
        NIKUD_WORDS.put("ענתרה", "עַנְתָרָה");
        NIKUD_WORDS.put("עבידה", "עֻבַיְדָה");
        NIKUD_WORDS.put("קתיבה", "קֻתַיְבָה");
        NIKUD_WORDS.put("עכרמה", "עִכְרִמָה");
        NIKUD_WORDS.put("עבאדה", "עֻבָאדָה");
        NIKUD_WORDS.put("קתאדה", "קַתָאדָה");
        NIKUD_WORDS.put("אסיה", "אָסִיָה");
        NIKUD_WORDS.put("האג׳ר", "הָאגַ׳ר");
        NIKUD_WORDS.put("עאתכה", "עָאתִכָה");
        NIKUD_WORDS.put("נוסיבה", "נֻסַיְבָה");
        NIKUD_WORDS.put("אומאמה", "אֻמָאמָה");
        NIKUD_WORDS.put("אמנה", "אָמִנָה");
        NIKUD_WORDS.put("ראבעה", "רָאבִעָה");
        NIKUD_WORDS.put("זהראני", "זַהְרָאנִי");
        NIKUD_WORDS.put("אזהראני", "אַזַּהְרָאנִי");
        NIKUD_WORDS.put("למנוור", "לַמְנַוַּר");
        NIKUD_WORDS.put("אלמנהאלי", "אַלְמַנְהָאלִי");
        NIKUD_WORDS.put("אלאמוי", "אַלְאֻמַוִי");
        NIKUD_WORDS.put("אלעבסי", "אַלְעַבְסִי");
        NIKUD_WORDS.put("אלבאהלי", "אַלְבָּאהִלִי");
        NIKUD_WORDS.put("אלברברי", "אַלְבַּרְבַּרִי");
        NIKUD_WORDS.put("קצרת", "קַצַּרְת");
        NIKUD_WORDS.put("מקאדרש", "מַקָאדִרְשׁ");
        NIKUD_WORDS.put("מזאלש", "מַזָאלְשׁ");
        NIKUD_WORDS.put("דפעתן", "דַפְעַתַן");
        NIKUD_WORDS.put("ג׳ומלתן", "גֻ׳מְלַתַן");
        NIKUD_WORDS.put("ע׳אליבן", "עָ׳אלִבַן");
        NIKUD_WORDS.put("נאדירן", "נָאדִרַן");
        NIKUD_WORDS.put("ג׳מיען", "גַ׳מִיעַן");
        NIKUD_WORDS.put("סויאן", "סַוִיָּן");
        NIKUD_WORDS.put("עלנן", "עַלַנַן");
        NIKUD_WORDS.put("תפצילן", "תַפְצִילַן");
        NIKUD_WORDS.put("איג׳מאלן", "אִיגְ׳מָאלַן");
        NIKUD_WORDS.put("איח׳תיצארן", "אִיחְ׳תִצָארַן");
        NIKUD_WORDS.put("איעתיבארן", "אִיעְתִבָארַן");
        NIKUD_WORDS.put("איבתידאן", "אִיבְתִדָאן");
        NIKUD_WORDS.put("אינתיהאן", "אִינְתִהָאן");
        NIKUD_WORDS.put("איסתית׳נאן", "אִיסְתִתְ׳נָאן");
        NIKUD_WORDS.put("שהרן", "שַׁהְרַן");
        NIKUD_WORDS.put("עאמן", "עָאמַן");
        NIKUD_WORDS.put("אוסבוען", "אֻסְבּוּעַן");
        NIKUD_WORDS.put("מסאן", "מַסָאן");
        NIKUD_WORDS.put("אכידן", "אַכִידַן");
        NIKUD_WORDS.put("זאהירן", "זָאהִרַן");
        NIKUD_WORDS.put("באטינן", "בָּאטִנַן");
        NIKUD_WORDS.put("ת׳אנין", "תָ׳אנִיָן");
        NIKUD_WORDS.put("ת׳אלית׳ן", "תָ׳אלִתָ׳ן");
        NIKUD_WORDS.put("ראביען", "רָאבִיעַן");
        NIKUD_WORDS.put("ח׳אמיסן", "חָ׳אמִסַן");
        NIKUD_WORDS.put("סאדיסן", "סָאדִסַן");
        NIKUD_WORDS.put("סאביען", "סָאבִיעַן");
        NIKUD_WORDS.put("ת׳אמינן", "תָ׳אמִנַן");
        NIKUD_WORDS.put("תאסיען", "תָּאסִיעַן");
        NIKUD_WORDS.put("עאשירן", "עָאשִׁרַן");
        // 54.5 ניקוד מושר בלי דגש מדומה: שם־ة וסמיכותו,
        // תנאי/יחס/זמן, שמות, שלילת ـش, עתיד ס־+כינוי.
        NIKUD_WORDS.put("וחשה", "וַחְשָׁה"); NIKUD_WORDS.put("וחשת", "וַחְשַׁת");
        NIKUD_WORDS.put("היג׳רה", "הִגְ׳רָה"); NIKUD_WORDS.put("היג׳רת", "הִגְ׳רַת");
        NIKUD_WORDS.put("ח׳יבה", "חַ׳יְבָּה"); NIKUD_WORDS.put("ח׳יבת", "חַ׳יְבַּת");
        NIKUD_WORDS.put("אזמה", "אַזְמָה"); NIKUD_WORDS.put("אזמת", "אַזְמַת");
        NIKUD_WORDS.put("מערכה", "מַעְרָכָה"); NIKUD_WORDS.put("מערכת", "מַעְרָכַת");
        NIKUD_WORDS.put("ג׳לסה", "גַ׳לְסָה"); NIKUD_WORDS.put("ג׳לסת", "גַ׳לְסַת");
        NIKUD_WORDS.put("זיארה", "זִיָארָה"); NIKUD_WORDS.put("זיארת", "זִיָארַת");
        NIKUD_WORDS.put("ברכה", "בַּרָכָה"); NIKUD_WORDS.put("ברכת", "בַּרָכַת");
        NIKUD_WORDS.put("ולימה", "וַלִימָה"); NIKUD_WORDS.put("ולימת", "וַלִימַת");
        NIKUD_WORDS.put("תנהידה", "תַנְהִידָה"); NIKUD_WORDS.put("תנהידת", "תַנְהִידַת");
        NIKUD_WORDS.put("חורקה", "חֻרְקָה"); NIKUD_WORDS.put("חורקת", "חֻרְקַת");
        NIKUD_WORDS.put("חסרה", "חַסְרָה"); NIKUD_WORDS.put("חסרת", "חַסְרַת");
        NIKUD_WORDS.put("צדמה", "צַדְמָה"); NIKUD_WORDS.put("צדמת", "צַדְמַת");
        NIKUD_WORDS.put("מחנה", "מִחְנָה"); NIKUD_WORDS.put("מחנת", "מִחְנַת");
        NIKUD_WORDS.put("פתנה", "פִתְנָה"); NIKUD_WORDS.put("פתנת", "פִתְנַת");
        NIKUD_WORDS.put("הזימה", "הַזִימָה"); NIKUD_WORDS.put("הזימת", "הַזִימַת");
        NIKUD_WORDS.put("רג׳עה", "רַגְ׳עָה"); NIKUD_WORDS.put("רג׳עת", "רַגְ׳עַת");
        NIKUD_WORDS.put("ספרה", "סַפְרָה"); NIKUD_WORDS.put("ספרת", "סַפְרַת");
        NIKUD_WORDS.put("קעדה", "קַעְדָה"); NIKUD_WORDS.put("קעדת", "קַעְדַת");
        NIKUD_WORDS.put("עזומה", "עַזוּמָה"); NIKUD_WORDS.put("עזומת", "עַזוּמַת");
        NIKUD_WORDS.put("דיאפה", "דִיאפָה"); NIKUD_WORDS.put("דיאפת", "דִיאפַת");
        NIKUD_WORDS.put("מוקאבלה", "מֻקָאבַּלָה"); NIKUD_WORDS.put("מוקאבלת", "מֻקָאבַּלַת");
        NIKUD_WORDS.put("מלמה", "מַלָמָה"); NIKUD_WORDS.put("מלמת", "מַלָמַת");
        NIKUD_WORDS.put("שפאעה", "שַׁפָאעָה"); NIKUD_WORDS.put("שפאעת", "שַׁפָאעַת");
        NIKUD_WORDS.put("טאעה", "טָאעָה"); NIKUD_WORDS.put("טאעת", "טָאעַת");
        NIKUD_WORDS.put("מע׳פרה", "מַעְ׳פִרָה"); NIKUD_WORDS.put("מע׳פרת", "מַעְ׳פִרַת");
        NIKUD_WORDS.put("חפלה", "חַפְלָה"); NIKUD_WORDS.put("חפלת", "חַפְלַת");
        NIKUD_WORDS.put("ע׳ורבת", "ע׳וּרְבַּת"); NIKUD_WORDS.put("ע׳ורבתהא", "ע׳וּרְבַּתְהָא"); NIKUD_WORDS.put("חפלתהא", "חַפְלַתְהָא"); NIKUD_WORDS.put("ת׳ורת", "תַ׳וְרַת");
        NIKUD_WORDS.put("צלאת", "צַלָאת");
        NIKUD_WORDS.put("תובת", "תַוְבַת"); NIKUD_WORDS.put("לועה", "לַוְעָה");
        NIKUD_WORDS.put("לועת", "לַוְעַת"); NIKUD_WORDS.put("עבאדת", "עֻבָאדַת");
        NIKUD_WORDS.put("לולא", "לַוְלָא"); NIKUD_WORDS.put("לולאך", "לַוְלָאךְ");
        NIKUD_WORDS.put("לולאהא", "לַוְלָאהָא"); NIKUD_WORDS.put("לולאנא", "לַוְלָאנָא");
        NIKUD_WORDS.put("אכיד", "אַכִּיד"); NIKUD_WORDS.put("טבען", "טַבְעַן");
        NIKUD_WORDS.put("בגד", "בִּגַד"); NIKUD_WORDS.put("צחיח", "צַחִיח");
        NIKUD_WORDS.put("ע׳לט", "עַ׳לַט"); NIKUD_WORDS.put("צח", "צַח");
        NIKUD_WORDS.put("ויאך", "וַיָּאךְ"); NIKUD_WORDS.put("ויאהא", "וַיָּאהָא");
        NIKUD_WORDS.put("ויאנא", "וַיָּאנָא"); NIKUD_WORDS.put("ויאהום", "וַיָּאהוּם");
        NIKUD_WORDS.put("ויאכי", "וַיָּאכִי"); NIKUD_WORDS.put("ויאכו", "וַיָּאכוּ");
        NIKUD_WORDS.put("ע׳דווה", "עַ׳דְוָה"); NIKUD_WORDS.put("אלבארח", "אַלְבָּארִח");
        NIKUD_WORDS.put("אלבארחה", "אַלְבָּארְחָה"); NIKUD_WORDS.put("הסע", "הַסַּע");
        NIKUD_WORDS.put("אלחזה", "אַלְחַזָּה"); NIKUD_WORDS.put("דחין", "דַחִין");
        NIKUD_WORDS.put("אח׳בארך", "אַחְ׳בָּארַךְ"); NIKUD_WORDS.put("פינך", "פֵינַךְ");
        NIKUD_WORDS.put("כול", "כֻּל"); NIKUD_WORDS.put("זי", "זַי");
        NIKUD_WORDS.put("קבל", "קַבְל"); NIKUD_WORDS.put("עלא", "עַלָא");
        NIKUD_WORDS.put("לחד", "לַחַד");
        NIKUD_WORDS.put("עאצי", "עָאצִי"); NIKUD_WORDS.put("אלחלאני", "אַלְחַלָּאנִי");
        NIKUD_WORDS.put("ודיע", "וַדִיע"); NIKUD_WORDS.put("אצאפי", "אַצָּאפִי");
        NIKUD_WORDS.put("פח׳רי", "פַחְ׳רִי"); NIKUD_WORDS.put("בטמה", "בַּטְמָה");
        NIKUD_WORDS.put("אלג׳סמי", "אַלְגִ׳סְמִי"); NIKUD_WORDS.put("מאג׳ד", "מָאגִ׳ד");
        NIKUD_WORDS.put("אלמוהנדס", "אַלְמֻהַנְדִס"); NIKUD_WORDS.put("ראשד", "רָאשִׁד");
        NIKUD_WORDS.put("עבאדי", "עַבָּאדִי"); NIKUD_WORDS.put("אלג׳והר", "אַלְגַ׳וְהַר");
        NIKUD_WORDS.put("אלכוויתיה", "אַלְכֻּוֵיתִיָּה");
        // 54.6 ניקוד בלי דגש/תנועה מדומה: אלכווית/אלכוויתי
        // כמו אלכוויתיה, דלאל בלי דגש בראש, שועיל, מלכש/מלכיש.
        NIKUD_WORDS.put("אלכווית", "אַלְכֻּוֵית");
        NIKUD_WORDS.put("אלכוויתי", "אַלְכֻּוֵיתִי");
        NIKUD_WORDS.put("דלאל", "דַלָאל");
        NIKUD_WORDS.put("דלאלך", "דַלָאלְך");
        NIKUD_WORDS.put("שועיל", "שׁוּעֵיל");
        NIKUD_WORDS.put("מלכש", "מַלַכְשׁ");
        NIKUD_WORDS.put("מלכיש", "מַלַכִישׁ");
        NIKUD_WORDS.put("מלנאש", "מַלְנָאשׁ");
        NIKUD_WORDS.put("מלהומש", "מַלְהוּמְשׁ");
        // 54.6 ניקוד עתיד/הווה+כינוי בלי היי מדומה
        // (הִייַ) ובלי דגש מדומה, כפי ששרים.
        NIKUD_WORDS.put("הייכתיבך", "הַיִּכְתִיבְך");
        NIKUD_WORDS.put("הייכתיבני", "הַיִּכְתִיבְנִי");
        NIKUD_WORDS.put("הייכתיבהא", "הַיִּכְתִיבְהָא");
        NIKUD_WORDS.put("הייכתיבהום", "הַיִּכְתִיבְהוּם");
        NIKUD_WORDS.put("הייכתיבנא", "הַיִּכְתִיבְנָא");
        NIKUD_WORDS.put("הייכתיבכו", "הַיִּכְתִיבְכוּ");
        NIKUD_WORDS.put("הייכתיבכי", "הַיִּכְתִיבְכִי");
        NIKUD_WORDS.put("הייכתיבלו", "הַיִּכְתִיבְלוּ");
        NIKUD_WORDS.put("הייכתיבלי", "הַיִּכְתִיבְלִי");
        NIKUD_WORDS.put("הייכתיבלך", "הַיִּכְתִיבְלְך");
        NIKUD_WORDS.put("הייסיבך", "הַיִּסִיבְך");
        NIKUD_WORDS.put("הייסיבני", "הַיִּסִיבְנִי");
        NIKUD_WORDS.put("הייסיבהא", "הַיִּסִיבְהָא");
        NIKUD_WORDS.put("היירוחלך", "הַיִּרוּחְלְך");
        NIKUD_WORDS.put("היירוחלי", "הַיִּרוּחְלִי");
        NIKUD_WORDS.put("הייג׳ילך", "הַיִּגִ׳ילְך");
        NIKUD_WORDS.put("הייג׳ילי", "הַיִּגִ׳ילִי");
        NIKUD_WORDS.put("הייכלימני", "הַיִּכַלִּימְנִי");
        NIKUD_WORDS.put("הייכלימהא", "הַיִּכַלִּימְהָא");
        NIKUD_WORDS.put("היינסאך", "הַיִּנְסָאךְ");
        NIKUD_WORDS.put("היינסאני", "הַיִּנְסָאנִי");
        NIKUD_WORDS.put("הייסתנאך", "הַיִּסְתַנָּאךְ");
        NIKUD_WORDS.put("הייאבלך", "הַיִּאָבְלְך");
        NIKUD_WORDS.put("הייזורך", "הַיִּזוּרְך");
        NIKUD_WORDS.put("הייערפך", "הַיִּעְרַפְך");
        NIKUD_WORDS.put("הייפהמך", "הַיִּפְהַמְך");
        NIKUD_WORDS.put("הייצדקך", "הַיִּצַדְקְך");
        NIKUD_WORDS.put("הייקראלך", "הַיִּקְרָאלְך");
        NIKUD_WORDS.put("הייפתיכרך", "הַיִּפְתִכְרְך");
        NIKUD_WORDS.put("האכתיבך", "הַאכְתִיבְך");
        NIKUD_WORDS.put("האזורך", "הַאזוּרְך");
        NIKUD_WORDS.put("האצדקך", "הַאצַדְקְך");
        NIKUD_WORDS.put("האפתיכרך", "הַאפְתִכְרְך");
        NIKUD_WORDS.put("האפתיכר", "הַאפְתִכְר");
        NIKUD_WORDS.put("הנכתיבך", "הַנִכְתִיבְך");
        NIKUD_WORDS.put("התכתיבך", "הַתַכְתִיבְך");
        NIKUD_WORDS.put("ביפהמך", "בִּיפְהַמְך");
        NIKUD_WORDS.put("ביפהם", "בִּיפְהַם");
        NIKUD_WORDS.put("ביפהמני", "בִּיפְהַמְנִי");
        NIKUD_WORDS.put("ביפהמהא", "בִּיפְהַמְהָא");
        NIKUD_WORDS.put("אלאיסלאם", "אַלְאִסְלָאם");
        NIKUD_WORDS.put("אלאיסמאעיליה", "אַלְאִסְמָאעִילִיָּה");
        NIKUD_WORDS.put("אלאיבדאע", "אַלְאִבְדָאע");
        NIKUD_WORDS.put("אלאיחסאן", "אַלְאִחְסָאן");
        NIKUD_WORDS.put("אלאיח׳לאץ", "אַלְאִחְלָאץ");
        NIKUD_WORDS.put("אלאיקבאל", "אַלְאִקְבָּאל");
        NIKUD_WORDS.put("אלאיכראם", "אַלְאִכְרָאם");
        NIKUD_WORDS.put("אלאילהאם", "אַלְאִלְהָאם");
        NIKUD_WORDS.put("אלאיצראר", "אַלְאִצְרָאר");
        NIKUD_WORDS.put("אלאיתקאן", "אַלְאִתְקָאן");
        NIKUD_WORDS.put("אלאיסכנדריה", "אַלְאִסְכַנְדְּרִיָּה");
        NIKUD_WORDS.put("אלח׳ורטום", "אַלְחֻ׳רְטוּם");
        NIKUD_WORDS.put("אלע׳ורדקה", "אַלְעֻ׳רְדַקָה");
        NIKUD_WORDS.put("שרים", "שַׁרְם"); NIKUD_WORDS.put("אשייח׳", "אַשַּׁיְח׳");
        NIKUD_WORDS.put("מרסא", "מַרְסָא"); NIKUD_WORDS.put("מטרוח", "מַטְרוּח");
        NIKUD_WORDS.put("קלקאן", "קַלְקָאן"); NIKUD_WORDS.put("ג׳עאן", "גַ׳עָאן");
        NIKUD_WORDS.put("מליאן", "מַלְיָאן"); NIKUD_WORDS.put("זעלאן", "זַעְלָאן");
        NIKUD_WORDS.put("פרחאן", "פַרְחָאן"); NIKUD_WORDS.put("תעבאן", "תַעְבָּאן");
        NIKUD_WORDS.put("עטשאן", "עַטְשָׁאן"); NIKUD_WORDS.put("סהראן", "סַהְרָאן");
        NIKUD_WORDS.put("חיראן", "חֵירָאן"); NIKUD_WORDS.put("ע׳יראן", "עַ׳ירָאן");
        NIKUD_WORDS.put("פאכרין", "פַאכְרִין");
        NIKUD_WORDS.put("סאמעין", "סַאמְעִין"); NIKUD_WORDS.put("שאיפין", "שַׁאיְפִין");
        NIKUD_WORDS.put("ראג׳עין", "רַאגְ׳עִין"); NIKUD_WORDS.put("ח׳איפין", "חַ׳איְפִין");
        NIKUD_WORDS.put("זעלאנין", "זַעְלָאנִין"); NIKUD_WORDS.put("פרחאנין", "פַרְחָאנִין");
        NIKUD_WORDS.put("מפאכרש", "מַפַאכִרְשׁ"); NIKUD_WORDS.put("מסאמעש", "מַסַאמִעְשׁ");
        NIKUD_WORDS.put("משאיפש", "מַשַׁאיִפְשׁ"); NIKUD_WORDS.put("מפהמש", "מַפַהִמְשׁ");
        NIKUD_WORDS.put("מזעלאנש", "מַזַעְלָאנְשׁ"); NIKUD_WORDS.put("מפרחאנש", "מַפַרְחָאנְשׁ");
        NIKUD_WORDS.put("מפאכרינש", "מַפַאכְרִינְשׁ"); NIKUD_WORDS.put("מעאיזינש", "מַעַאיְזִינְשׁ");
        NIKUD_WORDS.put("פאכרש", "פַאכִרְשׁ"); NIKUD_WORDS.put("סאמעש", "סַאמִעְשׁ");
        NIKUD_WORDS.put("זעלאנש", "זַעְלָאנְשׁ"); NIKUD_WORDS.put("פאכרינש", "פַאכְרִינְשׁ");
        NIKUD_WORDS.put("סיוחיבך", "סַיֻחִיבְךָ"); NIKUD_WORDS.put("סתוחיבך", "סַתֻחִיבְךָ");
        NIKUD_WORDS.put("סנוחיבך", "סַנֻחִיבְךָ"); NIKUD_WORDS.put("סיוחיבהא", "סַיֻחִיבְהָא");
        NIKUD_WORDS.put("סתוחיבני", "סַתֻחִיבְּנִי"); NIKUD_WORDS.put("סנוחיבהום", "סַנֻחִיבְּהוּם");
        NIKUD_WORDS.put("סאכלימך", "סַאכַלִּימְךָ"); NIKUD_WORDS.put("סיכלימני", "סַיכַלִּימְנִי");
        NIKUD_WORDS.put("סתכלימני", "סַתכַלִּימְנִי"); NIKUD_WORDS.put("סנכלימך", "סַנכַלִּימְךָ");
        NIKUD_WORDS.put("אע׳ני", "אַעְ׳נִי"); NIKUD_WORDS.put("יבדו", "יַבְדוּ");
        // 54.9: ניקוד פיוטים לצורות המתוקנות, בלי דגש־שמש
        // מדומה ובלי דגש אחרי שווא: קצת ח׳יאנה, ליילה
        // אלמוזלימה, חכאיה יתד׳כרהא, מקולתליש, הייואדיני,
        // פרחני/ודיני בניין II, לן אתרוכך, בת׳ינה אריאיסי,
        // דאליא מובארכ, אלפלוג׳ה/ארקה/אסווידא.
        NIKUD_WORDS.put("קצת", "קִצָּת");
        NIKUD_WORDS.put("ח׳יאנה", "חִ׳יָאנָה");
        NIKUD_WORDS.put("ג׳רימה", "גַּ׳רִימָה");
        NIKUD_WORDS.put("צדאקה", "צַדָאקָה");
        NIKUD_WORDS.put("תדחיה", "תַּדְחִיָה");
        NIKUD_WORDS.put("אלמוזלימה", "אַלְמֻזְלִמָה");
        NIKUD_WORDS.put("מוזלימה", "מֻזְלִמָה");
        NIKUD_WORDS.put("אלמואלימה", "אַלְמֻאְלִמָה");
        NIKUD_WORDS.put("אצאמתה", "אַצָּאמִתָה");
        NIKUD_WORDS.put("אלג׳ארחה", "אַלְגָּ׳ארִחָה");
        NIKUD_WORDS.put("יתד׳כרהא", "יִתְדַ׳כַּרְהָא");
        NIKUD_WORDS.put("מקולתליש", "מַקֻלְתְלִישׁ");
        NIKUD_WORDS.put("מעמלתליש", "מַעְמַלְתְלִישׁ");
        NIKUD_WORDS.put("מכתבתליש", "מַכְתַבְתְלִישׁ");
        NIKUD_WORDS.put("מע׳ניתליש", "מַעַ׳נִיתְלִישׁ");
        NIKUD_WORDS.put("הייואדיני", "הַיְוַדִּינִי");
        NIKUD_WORDS.put("הייטמני", "הַיְטַמְּנִי");
        NIKUD_WORDS.put("הייח׳ופני", "הַיְחַ׳וְּפְנִי");
        NIKUD_WORDS.put("הייפרחני", "הַיְפַרַּחְנִי");
        NIKUD_WORDS.put("פרחני", "פַרַּחְנִי");
        NIKUD_WORDS.put("ודיני", "וַדִּינִי");
        NIKUD_WORDS.put("נסיני", "נַסִּינִי");
        NIKUD_WORDS.put("זעלני", "זַעַּלְנִי");
        NIKUD_WORDS.put("תעבני", "תַעַּבְנִי");
        NIKUD_WORDS.put("ג׳רחני", "גַּ׳רַחְנִי");
        NIKUD_WORDS.put("אתרוכך", "אַתְרוּכַךְ");
        NIKUD_WORDS.put("תתרוכני", "תַּתְרוּכְנִי");
        NIKUD_WORDS.put("אינתזרך", "אִינְתַזִרְךָ");
        NIKUD_WORDS.put("בת׳ינה", "בֻּתַ׳יְנָה");
        NIKUD_WORDS.put("אריאיסי", "אַרַּאִיסִי");
        NIKUD_WORDS.put("חצה", "חִצָּה");
        NIKUD_WORDS.put("אנבהאן", "אַנַּבְהָאן");
        NIKUD_WORDS.put("דאליא", "דָאלְיָא");
        NIKUD_WORDS.put("מובארכ", "מֻבָארַךְ");
        NIKUD_WORDS.put("ג׳סאר", "גַּ׳סָּאר");
        NIKUD_WORDS.put("עימאד", "עִמָאד");
        NIKUD_WORDS.put("מודי", "מוּדִי");
        NIKUD_WORDS.put("אשמראני", "אַשַּׁמְרָאנִי");
        NIKUD_WORDS.put("רווידא", "רוּוַיְדָא");
        NIKUD_WORDS.put("אלמחרוקי", "אַלְמַחְרוּקִי");
        NIKUD_WORDS.put("אתורכ", "אַתֻּרְךְ");
        NIKUD_WORDS.put("אסיל", "אַסִיל");
        NIKUD_WORDS.put("לוג׳ין", "לוּגֵ׳ין");
        NIKUD_WORDS.put("עומראן", "עֻמְרָאן");
        NIKUD_WORDS.put("אלפלוג׳ה", "אַלְפַלּוּגָ׳ה");
        NIKUD_WORDS.put("ארקה", "אַרַּקָּה");
        NIKUD_WORDS.put("אסווידא", "אַסֻּוַיְדָא");
        NIKUD_WORDS.put("אנאצריה", "אַנָּאצִרִיָּה");
        NIKUD_WORDS.put("אדיוואניה", "אַדִּיוָאנִיָּה");
        NIKUD_WORDS.put("בעקובה", "בַּעְקוּבָּה");
        NIKUD_WORDS.put("מובארך", "מֻבָארַךְ");
        NIKUD_WORDS.put("אתורך", "אַתֻּרְךְ");
        // 55.1: ניקוד פיוטים אמיתי לשמות/ריבוי שבור/צורות
        // 55.1, בלי שווא־מדומה ובלי דגש אחרי שווא; דורס
        // ערכים ישנים שגויים (שח׳בארך, ולאד).
        NIKUD_WORDS.put("מקאלוליש", "מַקָאלוּלִישׁ");
        NIKUD_WORDS.put("שופתו", "שֻׁפְתוּ");
        NIKUD_WORDS.put("דונייתי", "דֻנְיִתִי");
        NIKUD_WORDS.put("דונייתך", "דֻנְיִתְך");
        NIKUD_WORDS.put("דונייתנא", "דֻנְיִתְנָא");
        NIKUD_WORDS.put("אגאדיר", "אַגָאדִיר");
        NIKUD_WORDS.put("אלאוקצור", "אַלְאוּקְצוּר");
        NIKUD_WORDS.put("ניבי", "נִבִּי");
        NIKUD_WORDS.put("נרוח", "נְרוּח");
        NIKUD_WORDS.put("נשוף", "נְשׁוּף");
        NIKUD_WORDS.put("נחב", "נְחִבּ");
        NIKUD_WORDS.put("מנחבש", "מַנְחִבֵּשׁ");
        NIKUD_WORDS.put("פיצל", "פַיְצַל");
        NIKUD_WORDS.put("אלבלד", "אַלְבַּלַד");
        NIKUD_WORDS.put("בלד", "בַּלַד");
        NIKUD_WORDS.put("אבוך", "אַבּוּךְ");
        NIKUD_WORDS.put("אבוהו", "אַבּוּהוּ");
        NIKUD_WORDS.put("חלב", "חַלַבּ");
        NIKUD_WORDS.put("כתיר", "כְּתִיר");
        NIKUD_WORDS.put("אלפרח", "אַלְפַרַח");
        NIKUD_WORDS.put("פרח", "פַרַח");
        NIKUD_WORDS.put("אלודאע", "אַלְוַדָאע");
        NIKUD_WORDS.put("ודאע", "וַדָאע");
        NIKUD_WORDS.put("אסכנדר", "אִסְכַּנְדַר");
        NIKUD_WORDS.put("אלמדפעי", "אַלְמַדְפַעִי");
        NIKUD_WORDS.put("מדפעי", "מַדְפַעִי");
        NIKUD_WORDS.put("מראת", "מַרָּאת");
        NIKUD_WORDS.put("קצץ", "קִצַץ");
        NIKUD_WORDS.put("אכתבו", "אִכְתִבוּ");
        NIKUD_WORDS.put("אסתנו", "אִסְתַנּוּ");
        NIKUD_WORDS.put("אלמנצורה", "אַלְמַנְצוּרָה");
        NIKUD_WORDS.put("מנצורה", "מַנְצוּרָה");
        NIKUD_WORDS.put("אלמהנדסין", "אַלְמֻהַנְדִסִין");
        NIKUD_WORDS.put("מהנדסין", "מֻהַנְדִסִין");
        NIKUD_WORDS.put("אלהרם", "אַלְהַרַם");
        NIKUD_WORDS.put("הרם", "הַרַם");
        NIKUD_WORDS.put("אלעקבה", "אַלְעַקַבָּה");
        NIKUD_WORDS.put("עקבה", "עַקַבָּה");
        NIKUD_WORDS.put("אלכרך", "אַלְכַּרַךְ");
        NIKUD_WORDS.put("כרך", "כַּרַךְ");
        NIKUD_WORDS.put("ג׳רש", "גַּ׳רַשׁ");
        NIKUD_WORDS.put("אלבתרא", "אַלְבַּתְרָא");
        NIKUD_WORDS.put("בתרא", "בַּתְרָא");
        // 55.2: ניקוד פיוטים אמיתי בלי שווא/דגש מדומה:
        // עתיד اخد/اكل, שמות/מקומות, ראשי־סמיכות מדינה.
        NIKUD_WORDS.put("הייאח׳ודני", "הַיָּאח׳וּדְנִי");
        NIKUD_WORDS.put("הייאח׳ודך", "הַיָּאח׳וּדְך");
        NIKUD_WORDS.put("האח׳ודך", "הָאח׳וּדְך");
        NIKUD_WORDS.put("האח׳וד", "הָאח׳וּד");
        NIKUD_WORDS.put("התאח׳וד", "הַתָּאח׳וּד");
        NIKUD_WORDS.put("הנאח׳וד", "הַנָּאח׳וּד");
        NIKUD_WORDS.put("תאח׳וד", "תָּאח׳וּד");
        NIKUD_WORDS.put("נאח׳וד", "נָאח׳וּד");
        NIKUD_WORDS.put("יאח׳וד", "יָאח׳וּד");
        NIKUD_WORDS.put("הייאכולני", "הַיָּאכוּלְנִי");
        NIKUD_WORDS.put("האכול", "הָאכוּל");
        NIKUD_WORDS.put("ביאכול", "בִּיאכוּל");
        NIKUD_WORDS.put("יאכול", "יָאכוּל");
        NIKUD_WORDS.put("תאכול", "תָּאכוּל");
        NIKUD_WORDS.put("נאכול", "נָאכוּל");
        NIKUD_WORDS.put("הייאח׳ודהא", "הַיָּאח׳וּדְהָא");
        NIKUD_WORDS.put("הייאח׳וד", "הַיָּאח׳וּד");
        NIKUD_WORDS.put("הייאכול", "הַיָּאכוּל");
        NIKUD_WORDS.put("ביאח׳ודני", "בִּיאח׳וּדְנִי");
        NIKUD_WORDS.put("שייח׳", "שַׁיְח׳");
        NIKUD_WORDS.put("אימאם", "אִמָאם");
        NIKUD_WORDS.put("אלאימאם", "אַלְאִמָאם");
        NIKUD_WORDS.put("הישאם", "הִשָׁאם");
        NIKUD_WORDS.put("אלאימאראת", "אַלְאִמָארָאת");
        NIKUD_WORDS.put("אימארה", "אִמָארָה");
        NIKUD_WORDS.put("אימארת", "אִמָארַת");
        NIKUD_WORDS.put("אלאורדוניה", "אַלְאוּרְדֻנִּיָה");
        NIKUD_WORDS.put("אסעודיה", "אַסַּעוּדִּיָה");
        NIKUD_WORDS.put("לנדן", "לַנְדַן");
        NIKUD_WORDS.put("עאצמה", "עָאצִמָה");
        NIKUD_WORDS.put("עאצמת", "עָאצִמַת");
        NIKUD_WORDS.put("ממלכה", "מַמְלָכָה");
        NIKUD_WORDS.put("ממלכת", "מַמְלַכַת");
        NIKUD_WORDS.put("סלטנה", "סַלְטַנָה");
        NIKUD_WORDS.put("סלטנת", "סַלְטַנַת");
        NIKUD_WORDS.put("ולאיה", "וִלָאיָה");
        NIKUD_WORDS.put("ולאית", "וִלָאיַת");
        NIKUD_WORDS.put("מנטקה", "מַנְטִקָה");
        NIKUD_WORDS.put("מנטקת", "מַנְטִקַת");
        NIKUD_WORDS.put("מחאפזה", "מֻחָאפַזָה");
        NIKUD_WORDS.put("מחאפזת", "מֻחָאפַזַת");
        NIKUD_WORDS.put("סורה", "סוּרָה");
        NIKUD_WORDS.put("סורת", "סוּרַת");
        NIKUD_WORDS.put("אלערב", "אַלְעַרַב");
        NIKUD_WORDS.put("ערב", "עַרַב");
        // 55.4: ניקוד תנוין ـاً בלי שווא/דגש מדומה:
        // רק צורות שההרכבה מנחשת לא נכון — אלמן בפתח
        // (לא חיריק), פוזן בשורוק, בוהתאנן כפי ששרים.
        // תמאמן/ודאען/סמאן מורכבים נכון גם עם תחילית
        // (ותמאמן וַתַמָאמַן, בלי דגש מדומה אחרי ו).
        NIKUD_WORDS.put("אלמן", "אַלְמַן");
        NIKUD_WORDS.put("פוזן", "פוּזַן");
        NIKUD_WORDS.put("בוהתאנן", "בּוּהְתָּאנַן");
        NIKUD_WORDS.put("עינאך", "עֵינָאךְ");
        // 55.9: ניקוד ריבוי ـات עם תנועת־גזע u/i כמו
        // היחיד, בלי שווא/דגש מדומה: אומניאת אֻמְנִיאת
        // (לא אוּמַנִיאת), סיתאת/אוע׳ניאת/אומהאת/חוריאת
        // כפי ששרים גם עם תחילית וכינוי.
        NIKUD_WORDS.put("אומניאת", "אֻמְנִיאת");
        NIKUD_WORDS.put("אלאומניאת", "אַלְאֻמְנִיאת");
        NIKUD_WORDS.put("סיתאת", "סִיתָאת");
        NIKUD_WORDS.put("אסיתאת", "אַסִּיתָאת");
        NIKUD_WORDS.put("אוע׳ניאת", "אוּעַ׳נִיאת");
        NIKUD_WORDS.put("אלאוע׳ניאת", "אַלְאוּעַ׳נִיאת");
        NIKUD_WORDS.put("אומהאת", "אוּמַהָאת");
        NIKUD_WORDS.put("אלאומהאת", "אַלְאוּמַהָאת");
        NIKUD_WORDS.put("חוריאת", "חוּרִיאת");
        NIKUD_WORDS.put("אלחוריאת", "אַלְחוּרִיאת");
        NIKUD_WORDS.put("אומנייתצ׳", "אֻמְנִיָּתְץ׳");
        // 56.0: فاعل/مفاعل בסוף נ (ساكن/ثامن/محاسن) בחיריק
        // כפי ששרים, לא פתח־תנוין מדומה (סָאכַן/תַּמָאמַן
        // של تماماً נשמר בפתח). שאר המשפחה במנוע למטה.
        NIKUD_WORDS.put("סאכן", "סָאכִן");
        NIKUD_WORDS.put("ת׳אמן", "תָּ׳אמִן");
        NIKUD_WORDS.put("את׳אמן", "אַתָּ׳אמִן");
        NIKUD_WORDS.put("אתאמן", "אַתָּאמִן");
        NIKUD_WORDS.put("מחאסן", "מַחָאסִן");
        NIKUD_WORDS.put("מפאתן", "מַפָאתִן");
        NIKUD_WORDS.put("מואטן", "מוָאטִן");
        NIKUD_WORDS.put("אמאכן", "אַמָאכִן");
        NIKUD_WORDS.put("אחאסן", "אַחָאסִן");
        NIKUD_WORDS.put("מעאדן", "מַעָאדִן");
        NIKUD_WORDS.put("מח׳אזן", "מַחָ׳אזִן");
        NIKUD_WORDS.put("מעאג׳ן", "מַעָאגִ׳ן");
        NIKUD_WORDS.put("מדאח׳ן", "מַדָאחִ׳ן");
        NIKUD_WORDS.put("יסאכן", "יַסָאכִן");
        NIKUD_WORDS.put("נסאכן", "נַסָאכִן");
        NIKUD_WORDS.put("אסאכן", "אַסָּאכִן");
        NIKUD_WORDS.put("אלמחאסן", "אַלְמַחָאסִן");
        NIKUD_WORDS.put("אלמפאתן", "אַלְמַפָאתִן");
        NIKUD_WORDS.put("אלמואטן", "אַלְמוָאטִן");
        NIKUD_WORDS.put("אלאמאכן", "אַלְאַמָאכִן");
        NIKUD_WORDS.put("אלאחאסן", "אַלְאַחָאסִן");
        NIKUD_WORDS.put("אלמעאדן", "אַלְמַעָאדִן");
        NIKUD_WORDS.put("אלמח׳אזן", "אַלְמַחָ׳אזִן");
        NIKUD_WORDS.put("אלמעאג׳ן", "אַלְמַעָאגִ׳ן");
        NIKUD_WORDS.put("אלמדאח׳ן", "אַלְמַדָאחִ׳ן");
        NIKUD_WORDS.put("אלמסאכן", "אַלְמַסָאכִן");
        // 56.1-translit: إنّ ואחיותיה עם כינוי, ניקוד
        // פיוטים עם נון/למד כפולה כפי ששרים, בלי שווא/
        // דגש/פתח מדומה: אינך אִנַּךְ (לא אִינַךְ), אינו
        // אִנּוּ, כאנך כַּאִנַּךְ, לעלו לַעַלּוּ, ליתהא
        // לֵיתְהָא. כאן/כאנו של كان/كانوا אינם כאן —
        // הם מובחנים לפי הערבית ב־innaSistersNikud.
        NIKUD_WORDS.put("אינך", "אִנַּךְ");
        NIKUD_WORDS.put("איניכי", "אִנִּיכִי");
        NIKUD_WORDS.put("אינו", "אִנּוּ");
        NIKUD_WORDS.put("אינהא", "אִנַּהָא");
        NIKUD_WORDS.put("איננא", "אִנַּנָא");
        NIKUD_WORDS.put("אינכום", "אִנַּכּוּם");
        NIKUD_WORDS.put("אינהום", "אִנַּהוּם");
        NIKUD_WORDS.put("אינכון", "אִנַּכּוּן");
        NIKUD_WORDS.put("אינהון", "אִנַּהוּן");
        NIKUD_WORDS.put("אינני", "אִנַּנִי");
        NIKUD_WORDS.put("אינמא", "אִנַּמָא");
        NIKUD_WORDS.put("אנך", "אַנַּךְ");
        NIKUD_WORDS.put("אניכי", "אַנִּיכִי");
        NIKUD_WORDS.put("אנהא", "אַנַּהָא");
        NIKUD_WORDS.put("אננא", "אַנַּנָא");
        NIKUD_WORDS.put("אנכום", "אַנַּכּוּם");
        NIKUD_WORDS.put("אנהום", "אַנַּהוּם");
        NIKUD_WORDS.put("אנכון", "אַנַּכּוּן");
        NIKUD_WORDS.put("אנהון", "אַנַּהוּן");
        NIKUD_WORDS.put("אנני", "אַנַּנִי");
        NIKUD_WORDS.put("אנמא", "אַנַּמָא");
        NIKUD_WORDS.put("לאנך", "לַאִנַּךְ");
        NIKUD_WORDS.put("לאניכי", "לַאִנִּיכִי");
        NIKUD_WORDS.put("לאנהא", "לַאִנַּהָא");
        NIKUD_WORDS.put("לאננא", "לַאִנַּנָא");
        NIKUD_WORDS.put("לאנכום", "לַאִנַּכּוּם");
        NIKUD_WORDS.put("לאנהום", "לַאִנַּהוּם");
        NIKUD_WORDS.put("לאנכון", "לַאִנַּכּוּן");
        NIKUD_WORDS.put("לאנהון", "לַאִנַּהוּן");
        NIKUD_WORDS.put("לאנני", "לַאִנַּנִי");
        NIKUD_WORDS.put("לאנמא", "לַאִנַּמָא");
        NIKUD_WORDS.put("לאכניכי", "לָאכִנִּיכִי");
        NIKUD_WORDS.put("לאכנכון", "לָאכִנַּכּוּן");
        NIKUD_WORDS.put("לאכנהון", "לָאכִנַּהוּן");
        NIKUD_WORDS.put("לאכנמא", "לָאכִנַּמָא");
        NIKUD_WORDS.put("ולייתני", "וַלַיְתַנִּי");
        NIKUD_WORDS.put("פלייתני", "פַלַיְתַנִּי");
        NIKUD_WORDS.put("ליתך", "לֵיתַךְ");
        NIKUD_WORDS.put("ליתיכי", "לֵיתִיכִי");
        NIKUD_WORDS.put("ליתו", "לֵיתוּ");
        NIKUD_WORDS.put("ליתהא", "לֵיתְהָא");
        NIKUD_WORDS.put("ליתנא", "לֵיתְנָא");
        NIKUD_WORDS.put("ליתכום", "לֵיתְכּוּם");
        NIKUD_WORDS.put("ליתהום", "לֵיתְהוּם");
        NIKUD_WORDS.put("ליתכון", "לֵיתְכּוּן");
        NIKUD_WORDS.put("ליתהון", "לֵיתְהוּן");
        NIKUD_WORDS.put("ליתמא", "לֵיתַמָא");
        NIKUD_WORDS.put("לעלך", "לַעַלַּךְ");
        NIKUD_WORDS.put("לעליכי", "לַעַלִּיכִי");
        NIKUD_WORDS.put("לעלו", "לַעַלּוּ");
        NIKUD_WORDS.put("לעלהא", "לַעַלַּהָא");
        NIKUD_WORDS.put("לעלנא", "לַעַלַּנָא");
        NIKUD_WORDS.put("לעלכום", "לַעַלַּכּוּם");
        NIKUD_WORDS.put("לעלהום", "לַעַלַּהוּם");
        NIKUD_WORDS.put("לעלכון", "לַעַלַּכּוּן");
        NIKUD_WORDS.put("לעלהון", "לַעַלַּהוּן");
        NIKUD_WORDS.put("לעלני", "לַעַלַּנִי");
        NIKUD_WORDS.put("לעלמא", "לַעַלַּמָא");
        NIKUD_WORDS.put("איינמא", "אַיְנַמָא");
    }

    static String stripNikud(String s) {
        return s == null ? "" : s.replaceAll("[\u05B0-\u05BD\u05BF-\u05C7]", "");
    }

    private static boolean hebrewLetter(char c) {
        return c >= '\u05D0' && c <= '\u05EA';
    }
    private static boolean nikudMater(char c) {
        return c == 'א' || c == 'ו' || c == 'י' || c == 'ה';
    }
    private static String dageshIfNeeded(char c, boolean needed) {
        return needed && "בגדכפת".indexOf(c) >= 0 ? "\u05BC" : "";
    }

    /** ג מצרית בלי גרש מוצאת את ערך ג׳ במילון הניקוד. */
    private static String nikudLookup(String core) {
        if (core == null) return null;
        String hit = NIKUD_WORDS.get(core);
        if (hit != null || core.indexOf('ג') < 0) return hit;
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < core.length(); i++) {
            char c = core.charAt(i);
            b.append(c);
            if (c == 'ג' && (i + 1 >= core.length()
                    || core.charAt(i + 1) != '׳')) b.append('׳');
        }
        return NIKUD_WORDS.get(b.toString());
    }
    /** דגש־שמש על האות הראשונה של גזע מנוקד: שַׁמְס -> שַּׁמְס. */
    private static String sunDageshStem(String stem) {
        // 51.5: אין דגש בא/ה/ע/ח/ר.
        if (stem != null && !stem.isEmpty()
                && "אהעח".indexOf(stem.charAt(0)) >= 0) return stem;
        if (stem == null || stem.isEmpty()) return stem;
        if (stem.startsWith("שַׁ")) return "שַּׁ" + stem.substring(3);
        if (stem.startsWith("שׁ")) return "שּׁ" + stem.substring(2);
        if (stem.length() > 1 && stem.charAt(1) >= '\u05B0'
                && stem.charAt(1) <= '\u05C7') {
            if (stem.charAt(1) == '\u05BC') return stem;
            // 53.3: דגש כבר בגזע (דֻּח׳וּל/דֻּהוּר):
            // לא מוסיפים דגש־שמש שני. שורוק (רוּח) אינו
            // דגש גזע: והרוח וַרּוּח נשמר.
            if (stem.length() > 2 && stem.charAt(2) == '\u05BC'
                    && stem.charAt(1) >= '\u05B0'
                    && stem.charAt(1) <= '\u05C7') {
                return stem;
            }
            // גרש אחרי האות (ד׳כרא): הדגש לפני הגרש
            return stem.substring(0, 2) + "\u05BC" + stem.substring(2);
        }
        if (stem.length() > 1 && stem.charAt(1) == '׳') {
            return stem.substring(0, 1) + "\u05BC" + stem.substring(1);
        }
        return stem.substring(0, 1) + "\u05BC" + stem.substring(1);
    }
    /** ניקוד מורכב מגזע מדויק + תחילית/סמיכות/כינוי, בלי ניחוש. */
    private static String composeNikud(String core) {
        return composeNikud(core, true);
    }
    private static String composeNikud(String core,
                                       boolean allowSun) {
        // תחילית אל־ + גזע
        if (core.startsWith("אל") && core.length() > 3) {
            String stem = nikudLookup(core.substring(2));
            if (stem != null) return "אַלְ" + stem;
        }
        // ה״א שמש מוטמעת מגזע מדויק: אזוהר/אנהאיה/אנזרה/אסהר/
        // אד׳כרא/את׳ורה — לא ניחוש גנרי ולא דגש מדומה באפעאל
        // (אצאלה/אסמהאן: אין גזע במילון, לא נכנסים לכאן).
        if (allowSun && core.length() > 2 && core.charAt(0) == 'א'
                && "תדרזסשצטנ".indexOf(core.charAt(1)) >= 0) {
            String stem = nikudLookup(core.substring(1));
            if (stem != null) return "אַ" + sunDageshStem(stem);
        }
        // האל־/כאל־/עאל־ + גזע ירח: האלקמר/כאלקמר/עאלקמר,
        // וכא/הא/עא + גזע שמש: כאנהאר/כאזולם/כאדוניא.
        if (core.length() > 4 && (core.startsWith("האל")
                || core.startsWith("כאל") || core.startsWith("עאל"))) {
            String stem = nikudLookup(core.substring(3));
            if (stem != null) {
                String pre = core.startsWith("האל") ? "הָאלְ"
                        : core.startsWith("כאל") ? "כַּאלְ" : "עָאלְ";
                return pre + stem;
            }
        }
        if (allowSun && core.length() > 3 && (core.startsWith("כא")
                || core.startsWith("הא") || core.startsWith("עא"))
                && "תדרזסשצטנ".indexOf(core.charAt(2)) >= 0) {
            String stem = nikudLookup(core.substring(2));
            if (stem != null) {
                String pre = core.startsWith("כא") ? "כַּא"
                        : core.startsWith("הא") ? "הָא" : "עָא";
                return pre + sunDageshStem(stem);
            }
        }
        // לל־ + גזע שמש: ללנהאיה לִלְנִהָאיָה (הל׳ נשמרת בכתיב)
        if (core.length() > 4 && core.startsWith("לל")
                && "תדרזסשצטנ".indexOf(core.charAt(2)) >= 0) {
            String stem = nikudLookup(core.substring(2));
            if (stem != null) return "לִלְ" + stem;
        }
        // עתיד מצרי הַתְ/הַנְ + גזע: התרוח/הנרוח/התשוף/הנשוף
        if (core.length() > 3 && core.charAt(0) == 'ה'
                && (core.charAt(1) == 'ת' || core.charAt(1) == 'נ')) {
            String stem = nikudLookup(core.substring(2));
            if (stem == null) stem = composeNikud(core.substring(2),
                    allowSun);
            if (stem != null) {
                return (core.charAt(1) == 'ת' ? "הַתְ" : "הַנְ") + stem;
            }
        }
        // תחילית + ה״א ירח: בלחוב=בִּלְחוּבּ, ולקמר=וַלְקַמַר,
        // ללחוב=לִלְחוּבּ, פלחוב=פַלְחוּבּ (לא בַּלַחוּבּ/פַּלַחוּבּ).
        // גזע קצר כמו די בבלדי אינו ה״א הידיעה, לכן נדרש גזע 3+.
        if (core.length() > 4 && "ובלכפ".indexOf(core.charAt(0)) >= 0
                && core.charAt(1) == 'ל') {
            String stem = nikudLookup(core.substring(2));
            // גזע שמש: הל׳ היא מילת־יחס + הטמעה (ולזמאן/ולשוק),
            // לא ה״א ירח — נופל לרקורסיית התחילית הכפולה.
            if (stem != null && core.length() - 2 >= 3
                    && "תדרסשצטלנז".indexOf(core.charAt(2)) < 0) {
                String pre = core.charAt(0) == 'ו' ? "וַ"
                        : core.charAt(0) == 'ב' ? "בִּ"
                        : core.charAt(0) == 'ל' ? "לִ"
                        : core.charAt(0) == 'פ' ? "פַ" : "כַּ";
                return pre + "לְ" + stem;
            }
        }
        // תחילית אחת ו/ב/ל/כ/מ + גזע (ושמס, בשמס, וחוב)
        if (core.length() > 2 && "ובלכמפ".indexOf(core.charAt(0)) >= 0) {
            String stem = nikudLookup(core.substring(1));
            if (stem == null && core.length() > 3) {
                // תחילית כפולה: ולזמאן/ובזמאן/ולשוק — רקורסיה
                // על הגזע עם התחילית הפנימית, לא ניחוש גנרי.
                String inner = composeNikud(core.substring(1), allowSun);
                if (inner != null) {
                    String pre2 = core.charAt(0) == 'ו'
                            ? (core.charAt(1) == 'ב' ? "וּ" : "וַ")
                            : core.charAt(0) == 'ב' ? "בַּ"
                            : core.charAt(0) == 'ל' ? "לַ"
                            : core.charAt(0) == 'כ' ? "כַּ"
                            : core.charAt(0) == 'פ' ? "פַ" : "מַ";
                    if (pre2.equals("וּ") && inner.length() > 2
                            && inner.charAt(0) == 'ב'
                            && inner.charAt(2) == '\u05BC') {
                        inner = inner.substring(0, 2)
                                + inner.substring(3);
                    }
                    return pre2 + inner;
                }
            }
            if (stem != null) {
                String pre = core.charAt(0) == 'ו' ? "וַ"
                        : core.charAt(0) == 'ב' ? "בַּ"
                        : core.charAt(0) == 'ל' ? "לַ"
                        : core.charAt(0) == 'כ' ? "כַּ"
                        : core.charAt(0) == 'פ' ? "פַ" : "מַ";
                // הטמעת שמש אחרי תחילית: ושמס/וסלאם/ונהאר בדגש,
                // ובשמס/לזמאן התחילית בחיריק. רק גזע שמש מוכר,
                // לא ושופתך.
                String sunStems = " סלאם נהאר רביע זמאן זמן דוניא נג׳ום זלאם נהר דם שתא "
                        + "צבאח שוק רג׳ל דולה צורה טריק דנא זולם רוח "
                        + "נור זהר טיר שמס דאבט זריף צבר נהאיה "
                        + "ד׳כרא זהרה נאס ת׳ורה זיל שעער צוות סר רמל שאם "
                        + "סהר סאעה נזרה דמוע סנין זוהור סירה צע׳ירה "
                        + "סלאמה טוילה שיתא ציף דוחא נסיאן שבאב רחמה "
                        + "צדק דהב נאר ריח דמע תעב שמעה דמעה נג׳מה "
                        + "דאר תאריח׳ נסמה סלאם "
                        // 50.7: גזעי שמש חדשים, דגש רק בהטמעה אמיתית
                        + "שג׳רה נח׳לה זיתונה זעתר שאי סוכר זית "
                        + "רומאן שווארע טורוק זלאל "
                        + "נזראת רקצה נע׳מה רנה שפאיף סהרה ריחאן "
                        + "ד׳כריאת "
                        // 50.8: שנה/שהר/סבת/דהר/זיתון/רחיל/דייף/
                        // צדיק/צחבה/דחכה/נסא/סלטאן/תין/שתויה
                        + "סנה שהר סבת דהר זיתון רחיל דייף צדיק "
                        + "צחבה דחכה נסא סלטאן תין שתויה דיעה "
                        // ظلمة/شتي אחרי תחילית בדגש־שמש אמיתי:
                        // بالظلمة בִּזַּלְמָה, بالشتي בִּשַּׁתִי,
                        // والظلمة וַזַּלְמָה, للشتي לִשַּׁתִי.
                        + "זלמה שתי "
                        // 52.8: גזעי שמש נוספים אחרי תחילית:
                        // بالضبط בִּדַּבְט (ض=ד), بالظبط בִּזַּבְט
                        // (ظ=ז), للسما לִסַּמָא, بالدقيقة
                        // בִּדַּקִיקָה, بالشارع בִּשַּׁארְע,
                        // بالظهر בִּזּוֹהְר — כמו ה״א לבדה.
                        + "דבט זבט סמא דקיקה שארע זוהר "
                        // גזעי־שמש נוספים אחרי תחילית:
                        // بالدرب בִּדַּרְב, بالزحمة בִּזַּחְמָה,
                        // بالضلمة בִּדַּלְמָה (ض=ד), بالظن
                        // בִּזַּן (ظ=ז), للصحراء לִצַּחְרָא,
                        // والتراب וַתֻּרָאב, بالشجر בִּשַּׁגַ׳ר,
                        // بالطيور בִּטֻּיוּר, بالنفس בִּנַּפְס,
                        // بالصبح בִּצֻּבְח — כמו ה״א לבדה.
                        + "דרב זחמה דלמה צחרא תראב ת׳לוג׳ "
                        + "ד׳אכרה שג׳ר דבאב טיור זעל שך זן "
                        + "דחק ד׳כר שכר צלאה דעא תובה ד׳נב "
                        + "נפס ד׳את צבח "
                        // 53.0: גזעי־שמש נוספים אחרי תחילית:
                        // باللحظة בִּלַּחְזָה, بالسيارة
                        // בִּסַּיָּארָה, بالسفينة/بالسحابة/
                        // بالشرفة/بالصالة/بالصخرة/بالطاولة/
                        // بالطيارة/بالزهرية/بالسهرية בדגש־שמש.
                        + "לחזה סיארה ספינה סחאבה שרפה צאלה "
                        + "צח׳רה טאולה טיארה זהריה סהריה "
                        // אחרי 53.0: بالضياع בִּדִּיאע (ض=ד),
                        // بالرجا בִּרַּגָ׳א בדגש־שמש כמו الضياع/الرجا.
                        + "דיאע רג׳א "
                        // 53.3: פعول שמש אחרי תחילית בדגש:
                        // بالصدور בִּצֻּדוּר, والشهور וַשֻּׁהוּר,
                        // بالدخول בִּדֻּח׳וּל, والسرور וַסֻּרוּר,
                        // بالشعور בִּשֻׁעוּר (ض=ד, ظ=ז).
                        + "צדור שהור דהור רמוש צח׳ור דח׳ול "
                        + "סכות זהור סרור שעור "
                        // גזעי שמש נוספים אחרי תחילית בדגש־שמש:
                        // بالثواني בִּתַּ׳וָאנִי, بالثوب/بالثعلب/
                        // بالثمن, بالذوق בִּדַּ׳וֹק, بالضل בִּדַּל
                        // (ض=ד), بالرغبة, بالسحر בִּסִּחְר.
                        + "ת׳ואני ת׳וב ת׳עלב ת׳מן ד׳וק דל "
                        + "רע׳בה סחר ";
                if (allowSun && sunStems.contains(" " + core.substring(1) + " ")) {
                    if (core.charAt(0) == 'ב') pre = "בִּ";
                    if (core.charAt(0) == 'ל') pre = "לִ";
                    if (stem.startsWith("שַׁ")) {
                        stem = "שַּׁ" + stem.substring(3);
                    } else if (stem.startsWith("שׁ")) {
                        stem = "שּׁ" + stem.substring(2);
                    } else if (stem.length() > 2
                            && stem.charAt(2) == '\u05BC'
                            && stem.charAt(1) >= '\u05B0'
                            && stem.charAt(1) <= '\u05C7') {
                        // דגש כבר בגזע (דֻּח׳וּל/דֻּהוּר):
                        // לא מוסיפים דגש־שמש שני. שורוק
                        // (רוּח) אינו דגש גזע.
                    } else if (stem.length() > 1
                            && stem.charAt(1) >= '\u05B0'
                            && stem.charAt(1) <= '\u05C7') {
                        stem = stem.substring(0, 2) + "\u05BC"
                                + stem.substring(2);
                    } else {
                        stem = stem.substring(0, 1) + "\u05BC"
                                + stem.substring(1);
                    }
                }
                return pre + stem;
            }
        }
        // סמיכות ة: לילת/צורת/כלמת/קצת מגזע בה״א
        if (core.endsWith("ת") && core.length() > 2) {
            String stem = nikudLookup(
                    core.substring(0, core.length() - 1) + "ה");
            if (stem != null && stem.endsWith("ָה")) {
                return stem.substring(0, stem.length() - 2) + "ַת";
            }
            if (stem != null && stem.endsWith("ה")) {
                return stem.substring(0, stem.length() - 1) + "ת";
            }
        }
        // 50.1: עבר ـتيني מגזע ـت מדויק: כלמתיני/עריפתיני/כתבתיני
        if (core.endsWith("תיני") && core.length() > 5) {
            String stem = nikudLookup(core.substring(0,
                    core.length() - 4) + "ת");
            if (stem != null && stem.endsWith("ְת")) {
                return stem + "ִינִי";
            }
        }
        // כינוי שייכות: חובי, כתאבו, קלבהא, עיונך, חכאיתי, לילתי
        // 50.1: גם ـني (הייחיבני/בישופני), לפני ـי כדי שלא יתפרק
        String[][] suffixes = {
            {"כון", "כוּן"}, {"הון", "הוּן"},
            {"כום", "כּוּם"}, {"כם", "כֶם"}, {"הום", "הוּם"},
            {"הם", "הֶם"}, {"נא", "נָא"}, {"ני", "נִי"},
            // 50.7: כו מצרי, לפני ו/ה כדי שלא יתפרק
            {"כו", "כוּ"},
            {"הא", "הָא"}, {"י", "ִי"}, {"ך", "ַךְ"},
            {"ו", "וּ"}, {"ה", "ָה"}};
        for (String[] suf : suffixes) {
            if (!core.endsWith(suf[0])
                    || core.length() <= suf[0].length() + 1) continue;
            String stemCore = core.substring(0,
                    core.length() - suf[0].length());
            String stem = nikudLookup(stemCore);
            if (stem == null && stemCore.endsWith("נ")) {
                stem = nikudLookup(stemCore.substring(0,
                        stemCore.length() - 1) + "ן");
            }
            if (stem == null && stemCore.endsWith("מ")) {
                stem = nikudLookup(stemCore.substring(0,
                        stemCore.length() - 1) + "ם");
            }
            // גזע בף/ץ סופית: בישופני/שופך מגזע בישוף/שוף
            if (stem == null && stemCore.endsWith("פ")) {
                stem = nikudLookup(stemCore.substring(0,
                        stemCore.length() - 1) + "ף");
            }
            if (stem == null && stemCore.endsWith("צ")) {
                stem = nikudLookup(stemCore.substring(0,
                        stemCore.length() - 1) + "ץ");
            }
            // כינוי שייכות שולל ה״א הידיעה: ורוחי/ונהארי בלי
            // דגש־שמש מומצא; والروح/والسلام שומרים דגש.
            if (stem == null) stem = composeNikud(stemCore, false);
            if (stem == null) continue;
            // סמיכות + י: חכאיתי/לילתי — ת בשווא לפני י
            if ("י".equals(suf[0]) && stem.endsWith("ַת")) {
                return stem.substring(0, stem.length() - 2) + "ְתִי";
            }
            if ("י".equals(suf[0]) && stem.endsWith("ִת")) {
                return stem.substring(0, stem.length() - 2) + "ְתִי";
            }
            // עיונך: ן סופית חוזרת לנ׳ לפני כינוי
            if (stem.endsWith("ן")) {
                stem = stem.substring(0, stem.length() - 1) + "נ";
            } else if (stem.endsWith("ם")) {
                stem = stem.substring(0, stem.length() - 1) + "מ";
            } else if (stem.endsWith("ף")) {
                stem = stem.substring(0, stem.length() - 1) + "פ";
            } else if (stem.endsWith("ץ")) {
                stem = stem.substring(0, stem.length() - 1) + "צ";
            }
            // קלבהא/קל בו: לא פתח מומצא על ב׳. כינוי ו = שורוק,
            // הא/הם = קובוץ על אות הגזע, נא = שווא.
            if (stem.endsWith("ּ")) {
                String base = stem.substring(0, stem.length() - 1);
                if ("ו".equals(suf[0])) return base + "ּוּ";
                // קלבהא/חובהא בפתח כפי ששרים, לא קובוץ מדומה
                if ("הא".equals(suf[0])) return base + "ַּהָא";
                if ("הם".equals(suf[0]) || "הום".equals(suf[0]))
                    return base + "ְּהוּם";
                if ("כום".equals(suf[0])) return base + "ֻּכּוּם";
                if ("כון".equals(suf[0])) return base + "ְּכוּן";
                if ("הון".equals(suf[0])) return base + "ְּהוּן";
                if ("כם".equals(suf[0])) return base + "ְּכֶם";
                if ("נא".equals(suf[0])) return base + "ְּנָא";
                if ("ני".equals(suf[0])) return base + "ְּנִי";
                if ("י".equals(suf[0])) return base + "ִּי";
                if ("ך".equals(suf[0])) return base + "ַּךְ";
                // 50.7: בחיבכו בְּחִיבְּכוּ, לא פתח מדומה
                if ("כו".equals(suf[0])) return base + "ְּכוּ";
                return base + "ַּ" + suf[1];
            }
            // ת סמיכות (חייאת/חכאית/נהאית) + כינוי בלי דגש מדומה:
            // חַיָּאתְהָא/חִכַאיִתְהָא/חַיָּאתַךְ, כמו לֵילְתַהָא.
            if (stem.endsWith("ַת") || stem.endsWith("ִת")
                    || stem.endsWith("ָת")
                    || stem.endsWith("את")) {
                if ("הא".equals(suf[0])) return stem + "ְהָא";
                if ("הום".equals(suf[0]) || "הם".equals(suf[0]))
                    return stem + "ְהוּם";
                if ("כום".equals(suf[0])) return stem + "ְכּוּם";
                if ("כון".equals(suf[0])) return stem + "ְכוּן";
                if ("הון".equals(suf[0])) return stem + "ְהוּן";
                if ("כם".equals(suf[0])) return stem + "ְכֶם";
                if ("נא".equals(suf[0])) return stem.endsWith("את")
                        ? stem + "ְּנָא" : stem + "ְנָא";
                if ("ני".equals(suf[0])) return stem + "ְנִי";
                if ("ך".equals(suf[0])) return stem + "ַךְ";
                if ("כו".equals(suf[0])) return stem + "ְכוּ";
                if ("ו".equals(suf[0])) return stem + "וּ";
            }
            // גזע בבג״ד כפ״ת בלי דגש כתוב: כִּתַאב + הום
            char lastCh = stem.charAt(stem.length() - 1);
            if ("בגדכפת".indexOf(lastCh) >= 0
                    && ("הום".equals(suf[0]) || "הם".equals(suf[0]))) {
                return stem + "\u05B0\u05BCהוּם";
            }
            if ("בגדכפת".indexOf(lastCh) >= 0 && "כון".equals(suf[0])) {
                return stem + "\u05B0\u05BCכוּן";
            }
            if ("בגדכפת".indexOf(lastCh) >= 0 && "הון".equals(suf[0])) {
                return stem + "\u05B0\u05BCהוּן";
            }
            // כתאבהא/כתאבנא/כתאבכם: שווא ודגש לפני הכינוי
            if ("בגדכפת".indexOf(lastCh) >= 0 && "הא".equals(suf[0])) {
                return stem + "\u05B0\u05BCהָא";
            }
            if ("בגדכפת".indexOf(lastCh) >= 0 && "נא".equals(suf[0])) {
                // חכאיתנא/לילתנא: ת סמיכות בלי דגש מדומה
                if (stem.endsWith("ִת") || stem.endsWith("ַת")) {
                    return stem + "\u05B0נָא";
                }
                return stem + "\u05B0\u05BCנָא";
            }
            if ("בגדכפת".indexOf(lastCh) >= 0 && "כם".equals(suf[0])) {
                return stem + "\u05B0\u05BCכֶם";
            }
            if ("בגדכפת".indexOf(lastCh) >= 0 && "כום".equals(suf[0])) {
                return stem + "\u05B0\u05BCכּוּם";
            }
            if ("בגדכפת".indexOf(lastCh) >= 0 && "כו".equals(suf[0])) {
                return stem + "\u05B0\u05BCכוּ";
            }
            // 50.1: ـني אחרי בג״ד כפ״ת בשווא בלי דגש מדומה:
            // בישופני/ביכתיבני (פ/ב רפות אחרי תנועה)
            if ("בגדכפת".indexOf(lastCh) >= 0 && "ני".equals(suf[0])) {
                return stem + "\u05B0נִי";
            }
            // 50.1: ך אחרי בג״ד כפ״ת בפתח בלי דגש מדומה:
            // שופך/כתאבך/אידך/חביבך, לא שופַּך (חובך בדגש־שדה בערך מדויק)
            if ("בגדכפת".indexOf(lastCh) >= 0 && "ך".equals(suf[0])) {
                return stem + "\u05B7ךְ";
            }
            // גזע בעיצור + כינוי: תנועה על אות הגזע האחרונה,
            // לא כינוי עירום (ג׳רוחהא=גֻ׳רוּחַהָא, חייאתנא=חַיָּאתְנָא,
            // עיונהום=עֻיוּנְהוּם, עיונכום=עֻיוּנְכּוּם, רוחך=רוּחַךְ).
            // גזע באם־קריאה (א/ו/י/ה) לא מקבל תנועה נוספת.
            if ("אוהי".indexOf(lastCh) < 0) {
                if ("הא".equals(suf[0])) return stem + "ַהָא";
                if ("ני".equals(suf[0])) return stem + "ְנִי";
                if ("נא".equals(suf[0])) return stem + "ְנָא";
                if ("הום".equals(suf[0]) || "הם".equals(suf[0]))
                    return stem + "ְהוּם";
                if ("כום".equals(suf[0])) return stem + "ְכּוּם";
                if ("כם".equals(suf[0])) return stem + "ְכֶם";
                if ("כו".equals(suf[0])) return stem + "ְכוּ";
                if ("ך".equals(suf[0])) return stem + "ַךְ";
            } else if ("ך".equals(suf[0])) {
                return stem + "ךְ";
            }
            return stem + suf[1];
        }
        return null;
    }

    /** אותיות עבריות בלבד, סופיות פתוחות, בלי גרש. */
    private static String faailLetters(String core) {
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < core.length(); i++) {
            char c = core.charAt(i);
            if (!hebrewLetter(c)) continue;
            if (c == 'ם') c = 'מ';
            else if (c == 'ן') c = 'נ';
            else if (c == 'ף') c = 'פ';
            else if (c == 'ץ') c = 'צ';
            else if (c == 'ך') c = 'כ';
            b.append(c);
        }
        return b.toString();
    }

    /**
     * 56.0: חיריק לא־כתוב לפני העיצור האחרון ב־فاعل/مفاعل/
     * فواعل/يفاعل/نفاعل/أفاعل וסדר: עאשק עָאשִׁק (לא
     * עָאשְׁק), כאתב כָּאתִב, נאזר נָאזִר (ظ=ז), ואדח
     * וָאדִח (ض=ד), מדארס מַדָארִס, משאער מַשָׁאעִר,
     * מנאזר מַנָאזִר, ג׳ואמע ג׳וָאמִע, יכאתב יַכָאתִב,
     * ת׳אלת׳ תָּ׳אלִת׳, ראבע רָאבִע, ח׳אמס חָ׳אמִס,
     * סאדס סָאדִס, עאשר עָאשִׁר. הכתיב הרגיל נשמר
     * (זאהר/קאזם אסאהר), רק הניקוד בלי שווא מדומה.
     * לא נכנסים: אם־קריאה לפני הסוף (קאיל/עאיד/קאמוס/
     * כלאם/באב), נקבה/רבים/כינוי (עאשקה/עאשקין/עאשקי/
     * מדארסנא), ـات (סיתאת/בנאת), תفاعل (תואצל/תכאתב:
     * שם־פעולה ב־u או עבר ב־a), וסוף ן של תנוין
     * (תמאמן/ודאען בפתח; סאכן/מחאסן במילון למעלה).
     * מחזיר אינדקס ב־core של העיצור שמקבל חיריק, או -1.
     */
    private static int faailHiriqIndex(String core) {
        int[] pos = new int[core.length()];
        StringBuilder letters = new StringBuilder();
        int n = 0;
        for (int i = 0; i < core.length(); i++) {
            char c = core.charAt(i);
            if (!hebrewLetter(c)) continue;
            if (c == 'ם') c = 'מ';
            else if (c == 'ן') c = 'נ';
            else if (c == 'ף') c = 'פ';
            else if (c == 'ץ') c = 'צ';
            else if (c == 'ך') c = 'כ';
            pos[n++] = i;
            letters.append(c);
        }
        // 56.0: צורות שנראות فاعل אבל אינן: כינוי/שלילה
        // אחרי א ארוכה (עלשאנך/כתאבך/מעאכש/שאפש),
        // وال+שם (ולאמל/ולארד), עבר־נקבה ـت (טאלת/
        // אינתאהת), ועתיד מצרי הא־+פועל קצר (הארד/האקע).
        if ((" עלשאנכ עשאנכ כתאבכ מעאכש שאפש ממעאכש משאפש ולאמל ולארד"
                + " טאלת אינתאהת הארד האקע ")
                .contains(" " + letters + " ")) return -1;
        if (n < 4 || letters.charAt(n - 3) != 'א') return -1;
        char pen = letters.charAt(n - 2);
        char fin = letters.charAt(n - 1);
        // ה לפני הסוף היא עיצור (סאהר סָאהִר, זאהד
        // זָאהִד, ג׳ואהר ג׳וָאהִר), לא אם־קריאה.
        if ("אוי".indexOf(pen) >= 0 || "אוהי".indexOf(fin) >= 0
                || fin == 'נ') return -1;
        int pre = n - 3;
        // תفاعل: תואצל/תכאתב ועם תחילית ותואצל/אתואצל/
        // ולתואצל. תאג׳ר/תאסע (תחילית ת לבדה) כן נכנסים,
        // וגם מתאעב/יתאבע/אתאבע (ת שנייה בגזע).
        if (pre >= 2 && letters.charAt(0) == 'ת') return -1;
        if (pre >= 3 && letters.charAt(1) == 'ת'
                && "ופא".indexOf(letters.charAt(0)) >= 0) return -1;
        if (pre >= 4 && letters.charAt(2) == 'ת'
                && letters.charAt(1) == 'ל') return -1;
        for (int i = 1; i < pre; i++) {
            if (letters.charAt(i) == 'א') return -1;
        }
        return pos[n - 2];
    }

    /**
     * 56.0: מ של מفاعل אחרי תחילית/יידוע בפתח כפי ששרים,
     * לא שווא ודגש מדומה בעיצור הבא: אלמדארס
     * אַלְמַדָארִס (לא אַלְמְדָּארְס), בלמדארס
     * בַּלְמַדָארִס, במדארס בַּמַדָארִס, אלמשאער
     * אַלְמַשָׁאעִר, אלמחאדר אַלְמַחָאדִר.
     */
    private static int faailStemPatahIndex(String core) {
        if (faailHiriqIndex(core) < 0) return -1;
        String letters = faailLetters(core);
        int n = letters.length();
        // גזע מ + עיצור + א + עיצור + עיצור בסוף המילה
        int stem = n - 5;
        if (stem < 1 || letters.charAt(stem) != 'מ'
                || letters.charAt(stem + 1) == 'ו') return -1;
        String pre = letters.substring(0, stem);
        if (!("א אל ב ל פ כ ו בל לל ול פל כל "
                .contains(" " + pre + " "))) return -1;
        int seen = -1;
        for (int i = 0; i < core.length(); i++) {
            if (!hebrewLetter(core.charAt(i))) continue;
            seen++;
            if (seen == stem) return i;
        }
        return -1;
    }

    /** יידוע אמיתי לפני גזע فاعل/مفاعل: אל־/שמש/תחילית+אל. */
    private static boolean definiteFaail(String letters) {
        if (letters.startsWith("אל")) return true;
        String sun = "תדרזסשצטנ";
        // גם גזע فواعل אחרי שמש: אשווארע/בשווארע
        // בִּשַּׁוָּארֵע נשמר, לא בַּשווָארִע.
        if (letters.length() >= 5 && letters.charAt(0) == 'א'
                && sun.indexOf(letters.charAt(1)) >= 0) return true;
        if (letters.length() >= 6
                && "ובלכפ".indexOf(letters.charAt(0)) >= 0
                && letters.charAt(1) == 'ל') return true;
        return letters.length() >= 5
                && "ובלכפ".indexOf(letters.charAt(0)) >= 0
                && sun.indexOf(letters.charAt(1)) >= 0;
    }

    /** צירה/חיריק על העיצור שלפני האחרון בהרכבה קיימת. */
    private static boolean composedPenultEI(String composed,
                                             int lettersLen) {
        // שווארע מנוקדת בו״ו אחת בדגש (שַׁוָּארֵע),
        // לכן סופרים אותיות בהרכבה עצמה, לא בכתיב הרגיל.
        int total = 0;
        for (int i = 0; i < composed.length(); i++) {
            if (hebrewLetter(composed.charAt(i))) total++;
        }
        int count = 0;
        for (int i = 0; i < composed.length(); i++) {
            if (!hebrewLetter(composed.charAt(i))) continue;
            count++;
            if (count != total - 1) continue;
            for (int j = i + 1; j < composed.length()
                    && !hebrewLetter(composed.charAt(j)); j++) {
                char m = composed.charAt(j);
                if (m == '\u05B4' || m == '\u05B5') return true;
            }
            return false;
        }
        return false;
    }

    /**
     * 56.0: הרכבה כוזבת של فاعل/مفاعل לא גוברת על
     * החיריק: עאדל עָאדִל (לא עָאדַּל מעא+דל), פאדל
     * פָאדִל, ועאדל וַעָאדִל, בלעאדל בַּלְעָאדִל,
     * מחאדר מַחָאדִר (לא מַחַאדֵר ממ+חאדר), מזאלם
     * מַזָאלִם, מכארם מַכָארִם, מואסם מוָאסִם,
     * בואח׳ר בוָאחִ׳ר, מהאג׳ר מַהָאגִ׳ר. יידוע אמיתי
     * עם צירה/חיריק בגזע נשמר: אלחאדר אַלְחַאדֵר,
     * אסאמע אַסָּאמֵע, אסאלם אַסָּאלֵם, אראשד
     * אַרָּאשִׁד, בלחאדר בִּלְחַאדֵר, בסאמע בַּסָאמֵע.
     */
    private static boolean faailComposedOk(String core,
                                           String composed) {
        if (composed == null) return false;
        if (faailHiriqIndex(core) < 0) return true;
        String letters = faailLetters(core);
        return definiteFaail(letters)
                && composedPenultEI(composed, letters.length());
    }

    private static String nikudWord(String raw) {
        String w = stripNikud(raw == null ? "" : raw);
        if (w.isEmpty()) return w;
        int start = 0, end = w.length();
        while (start < end && !hebrewLetter(w.charAt(start))) start++;
        while (end > start && !hebrewLetter(w.charAt(end - 1))) end--;
        if (start >= end) return w;
        String core = w.substring(start, end);
        String exact = nikudLookup(core);
        if (exact != null) return w.substring(0, start) + exact + w.substring(end);
        int hiriqIndex = faailHiriqIndex(core);
        int stemPatahIndex = faailStemPatahIndex(core);
        String composed = composeNikud(core);
        if (faailComposedOk(core, composed)) {
            return w.substring(0, start) + composed + w.substring(end);
        }
        StringBuilder b = new StringBuilder(w.substring(0, start));
        boolean prevShva = false;
        for (int i = 0; i < core.length(); i++) {
            char c = core.charAt(i);
            if (c == '׳') { b.append(c); continue; }
            char prev = i > 0 ? core.charAt(i - 1) : 0;
            char next = i + 1 < core.length() ? core.charAt(i + 1) : 0;
            if (next == '׳' && i + 2 < core.length()) next = core.charAt(i + 2);
            b.append(c);
            String mark = "";
            boolean dagesh = i == 0 || prevShva;
            if (c == 'ו' && i > 0 && prev != 'ו'
                    && (next == 0 || !nikudMater(next))) {
                mark = "\u05BC"; // שורוק: עוּ, חוּ
                dagesh = false;
            } else if (c == 'י' && i > 0 && prev != 'י') {
                mark = "";
                dagesh = false;
            } else if (c == 'א' && i == 0 && next != 0 && !nikudMater(next)) {
                mark = "\u05B7";
                dagesh = false;
            } else if (c == 'א' || (c == 'ה' && i == core.length() - 1)) {
                mark = "";
                dagesh = false;
            } else if (c == 'ל' && i == 1 && prev == 'א') {
                mark = "\u05B0";
            } else if (next == 'א') {
                mark = i + 1 == core.length() - 1 ? "\u05B7" : "\u05B8";
            } else if (next == 'ו') {
                mark = ""; // השורוק יסומן על הו״ו עצמה
            } else if (next == 'י') {
                mark = "\u05B4";
            } else if (next == 'ן' && i + 1 == core.length() - 1) {
                mark = "\u05B7"; // תנוין: ג׳דידן, לא שווא לפני ן
            } else if (next == 'ה' && i + 1 == core.length() - 1) {
                mark = "\u05B8";
            } else if (next != 0 && hebrewLetter(next)) {
                if (i == 0) mark = "\u05B7";
                else if (nikudMater(prev)) {
                    mark = i + 1 == core.length() - 1 ? "\u05B0" : "\u05B7";
                } else mark = "\u05B0";
            } else {
                mark = "";
            }
            // 56.0: חיריק فاعل/مفاعل ופתח־מ של מفاعل
            // גוברים על שווא/פתח מדומים, בלי דגש מדומה.
            if (i == hiriqIndex) {
                mark = "\u05B4";
                dagesh = false;
            } else if (i == stemPatahIndex) {
                mark = "\u05B7";
                dagesh = false;
            } else if (hiriqIndex >= 0 && i == 1 && c == 'ל'
                    && prev == 'ו') {
                // ולעאשק וַלְעָאשִׁק, ולמדארס
                // וַלְמַדָארִס: ל היידוע בשווא, לא פתח.
                mark = "\u05B0";
                dagesh = false;
            }
            b.append(mark);
            // אות שמש מוטמעת אחרי א: דגש תמיד (אשַּׁמס, אדַּרב)
            // דגש שמש רק בה״א הידיעה אמיתית, לא כל א+אות שמש
            // (אסמהאן/אצאלה בלי דגש מדומה; אלח׳ריף ירח בלי דגש)
            boolean sunDagesh = i == 1 && (prev == 'א'
                    // 56.0: ודאבט וַדָּאבִט — שמש מוטמעת
                    // אחרי תחילית שומרת דגש גם בנפילה לחיריק
                    || (hiriqIndex >= 0 && prev == 'ו'))
                    && core.length() >= 3
                    && "תדרזסשצטנ".indexOf(c) >= 0
                    && !(" אסמהאן אצאלה אנזלם אנג׳רח אפתכר אתע׳יר אליסה "
                            .contains(" " + core + " "))
                    && !(" ארוח אראך אריד אנאם ארג׳ע אזעל אדור אתעב אסאפר אסיב ארוחו ארידו "
                            .contains(" " + core + " "))
                    && !core.startsWith("אסמ") && !core.startsWith("אשופ")
                    && !core.startsWith("אסתנ") && !core.startsWith("אשתק")
                    && !core.startsWith("אשג") && !core.startsWith("אנה")
                    && !core.startsWith("אזו") && !core.startsWith("אלוא")
                    && !core.startsWith("אלח")
                    && !core.startsWith("אנע׳אם");
            if (sunDagesh) b.append("\u05BC");
            else b.append(dageshIfNeeded(c, dagesh && !mark.isEmpty()));
            if (c == 'ש' && (!mark.isEmpty() || sunDagesh)) b.append("\u05C1");
            prevShva = "\u05B0".equals(mark);
        }
        b.append(w.substring(end));
        return b.toString();
    }

    /* ניקוד ישירות מהחראכאת הערביות כשיש אותן במקור (כתוביות/מאגר
       מנוקד): פתחה=פתח/קמץ לפני א, דמה=קובוץ/שורוק לפני ו,
       כסרה=חיריק, שדה=דגש, סוכון=שווא, תנוין=תנועה+ן.
       ض=ד ו־ظ=ז תמיד. אם הצורה המנוקדת לא תואמת את התעתיק
       המושר מהמילון, נופלים לניקוד המילון — לא שוברים הגייה. */
    /** כיסוי חראכאת: ניקוד חלקי (سلامٌ) לא מתקבל כניקוד מלא. */
    static double harakatCoverage(String word) {
        if (word == null) return 0;
        int bases = 0, marked = 0;
        boolean prevMarked = false;
        for (int i = 0; i < word.length(); i++) {
            char c = word.charAt(i);
            if (c >= '\u064B' && c <= '\u0652') {
                if (!prevMarked && bases > 0) { marked++; prevMarked = true; }
            } else if (c >= '\u0600' && c <= '\u06FF') {
                bases++; prevMarked = false;
            }
        }
        return bases == 0 ? 0 : (double) marked / bases;
    }
    static boolean hasHarakat(String s) {
        if (s == null) return false;
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c >= '\u064B' && c <= '\u0652') return true;
        }
        return false;
    }
    private static String skeleton(String he) {
        return stripNikud(he == null ? "" : he)
                .replace('ם','מ').replace('ן','נ').replace('ף','פ')
                .replace('ץ','צ').replace('ך','כ').replace("׳","")
                .replaceAll("[^\u05D0-\u05EA]","");
    }
    private static double skeletonSimilarity(String a, String b) {
        a = skeleton(a); b = skeleton(b);
        if (a.isEmpty() || b.isEmpty()) return 0;
        int[][] d = new int[a.length()+1][b.length()+1];
        for (int i=0;i<=a.length();i++) d[i][0]=i;
        for (int j=0;j<=b.length();j++) d[0][j]=j;
        for (int i=1;i<=a.length();i++) for (int j=1;j<=b.length();j++) {
            int cost = a.charAt(i-1)==b.charAt(j-1) ? 0 : 1;
            d[i][j] = Math.min(Math.min(d[i-1][j]+1, d[i][j-1]+1),
                    d[i-1][j-1]+cost);
        }
        return 1.0 - (double)d[a.length()][b.length()]
                / Math.max(a.length(), b.length());
    }
    static String vocalizedArabicWordToNikud(String raw) {
        if (raw == null || !hasHarakat(raw)) return null;
        String clean = stripMarks(raw);
        raw = assimilateArticle(raw, clean);
        clean = stripMarks(raw);
        // רשימת אותיות בסיס וסימניהן
        java.util.List<Character> bases = new java.util.ArrayList<>();
        java.util.List<String> marks = new java.util.ArrayList<>();
        for (int i=0;i<raw.length();i++) {
            char c = raw.charAt(i);
            if (isMark(c)) {
                if (!marks.isEmpty()) marks.set(marks.size()-1,
                        marks.get(marks.size()-1)+c);
            } else { bases.add(c); marks.add(""); }
        }
        if (bases.isEmpty()) return null;
        StringBuilder out = new StringBuilder();
        for (int i=0;i<bases.size();i++) {
            char c = bases.get(i);
            // אליף פארקה מנוקדת לא נשמעת: كَتَبُوا -> כַּתַבוּ
            if (c == 'ا' && i == bases.size() - 1 && i > 0
                    && bases.get(i - 1) == 'و') continue;
            if (c == 'ا' && i > 0
                    && marks.get(i - 1).indexOf('\u064B') >= 0) continue;
            String m = marks.get(i);
            char next = i+1<bases.size() ? bases.get(i+1) : 0;
            boolean last = i==bases.size()-1;
            // ه כינוי בסוף עם דמה: كِتَابُهُ -> כִּתַאבוּ
            if (c=='ه' && last && clean.length()>3
                    && m.indexOf('\u064F')>=0
                    && "يوا".indexOf(clean.charAt(clean.length()-2))<0) {
                out.append("ו\u05BC"); continue;
            }
            String he;
            if (c=='ة' && last) {
                boolean vocalized = m.indexOf('\u064B')>=0
                        || m.indexOf('\u064C')>=0 || m.indexOf('\u064D')>=0
                        || m.indexOf('\u064E')>=0 || m.indexOf('\u064F')>=0
                        || m.indexOf('\u0650')>=0;
                he = vocalized ? "ת" : "ה";
            } else {
                he = AR2HE.get(c);
                if (he == null) continue;
            }
            String base = he.substring(0,1);
            String geresh = he.length()>1 ? he.substring(1) : "";
            StringBuilder mk = new StringBuilder();
            boolean tanwin = false;
            for (int k=0;k<m.length();k++) {
                char v = m.charAt(k);
                if (v=='\u064E') { // פתחה (גם לפני אליף: כִּתַאב)
                    if (!last) mk.append("\u05B7");
                } else if (v=='\u064F') { // דמה -> שורוק, עם שדה קובוץ
                    if (!last && next!='و') {
                        if (m.indexOf('\u0651')>=0) mk.append("\u05BB");
                        else mk.append("ו\u05BC");
                    }
                } else if (v=='\u0650') { // כסרה
                    if (!last) mk.append("\u05B4");
                } else if (v=='\u0652') { // סוכון
                    if (!last) mk.append("\u05B0");
                } else if (v=='\u064B') { mk.append("\u05B7"); tanwin=true; }
                else if (v=='\u064C') { mk.append("ו\u05BC"); tanwin=true; }
                else if (v=='\u064D') { mk.append("\u05B4י"); tanwin=true; }
                else if (v=='\u0670') { mk.append("\u05B8"); }
            }
            // אליף־וסל בתחילת ה״א הידיעה־שמש: الشَّمْس -> אַשַׁמְס
            if (i==0 && c=='ا' && m.isEmpty() && bases.size()>2)
                mk.append("\u05B7");
            // ו אחרי דמה = שורוק; י אחרי כסרה נשארת אם־קריאה
            if (c=='و' && i>0 && marks.get(i-1).indexOf('\u064F')>=0
                    && m.isEmpty()) mk.append("\u05BC");
            // שדה = דגש בכל אות שמקבלת אותו: זִלַּך, חוּבֻּך, מוּחַמַּד
            if (m.indexOf('\u0651')>=0
                    && "אבגדהוזטיכלמנספצקרשת".indexOf(base)>=0
                    && mk.indexOf("\u05BC")<0)
                mk.append("\u05BC");
            if (i==0 && "בגדכפת".indexOf(base)>=0
                    && mk.length()>0 && mk.indexOf("\u05BC")<0)
                mk.append("\u05BC");
            if (base.equals("ש") && mk.length()>0) mk.append("\u05C1");
            out.append(base).append(mk).append(geresh);
            if (tanwin) out.append('ן');
        }
        String s = applyFinals(out.toString()
                .replace("ו\u05BCו\u05BC", "ו\u05BC")
                .replaceAll("אא+","א"));
        return s.isEmpty() ? null : s;
    }

    /** 56.3-translit: ضي (מצרי) / ضو (לבנטיני), אור,
     *  כפי ששרים עם כינוי ותחילית, ض=ד בכל מקום.
     *  הגזע מוכפל בשירה (ḍayy/ḍaww) והכינוי נדבק
     *  אליו בלי לאבד אות: ضيي דייי דַיְּיִי, ضيك
     *  דייך דַיְּיַךְ (לא דיך דִיךְ), ضيها דייהא,
     *  ضينا דיינא דַיְּנָא, ضوي דווי דַוְּוִי, ضوك
     *  דווך דַוְּוַךְ (לא דוך דוּך), ضوها דווהא,
     *  ضونا דוונא דַוְּנָא. תחילית ו/פ/ב/ל/כ נדבקת
     *  (وضيك ודייך וַדַיְּיַךְ, بضوك בדווך
     *  בִּדַוְּוַךְ), ויידוע־שמש כמקודם בכתיב אבל
     *  בניקוד בלי י/ו מדומה בסוף: الضي אדיי
     *  אַדַּיּ (לא אַדַּיִי), بالضو בדו בִּדַּו
     *  (לא בִּדּוֹ), للضي לדיי לַדַּיּ, عالضو עאדו
     *  עָאדַו (לא עאלדו), كالضي כדי כַּדַיּ, וגם
     *  ו/פ חיצונית (وبالضي ובדי וּבִדַּיּ, وللضو
     *  ולדו וַלַדַּו לא וללדו). רק גזע מדויק +
     *  כינוי מדויק: ضيف/ضيوف/ضيق/ضياع/ضيعة/ضوء/
     *  أضواء/فضيلة אינם נכנסים. מחזיר {רגיל, מנוקד}. */
    private static String[] dayyForms(String clean) {
        if (clean == null || clean.isEmpty()) return null;
        String[][] article = {
            {"الضي", "אדיי", "אַדַּיּ"},
            {"الضو", "אדו", "אַדַּו"},
            {"بالضي", "בדיי", "בִּדַּיּ"},
            {"بالضو", "בדו", "בִּדַּו"},
            {"والضي", "ודיי", "וַדַּיּ"},
            {"والضو", "ודו", "וַדַּו"},
            {"فالضي", "פדי", "פַדַּיּ"},
            {"فالضو", "פדו", "פַדַּו"},
            {"للضي", "לדיי", "לַדַּיּ"},
            {"للضو", "לדו", "לַדַּו"},
            {"عالضي", "עאדי", "עָאדַיּ"},
            {"عالضو", "עאדו", "עָאדַו"},
            {"كالضي", "כדי", "כַּדַיּ"},
            {"كالضو", "כדו", "כַּדַו"}};
        for (String[] a : article) {
            if (clean.equals(a[0]))
                return new String[]{a[1], a[2]};
        }
        if (clean.length() > 4
                && (clean.charAt(0) == 'و'
                    || clean.charAt(0) == 'ف')) {
            String rest = clean.substring(1);
            if (rest.startsWith("بال") || rest.startsWith("لل")
                    || rest.startsWith("عال")
                    || rest.startsWith("كال")) {
                String[] inner = dayyForms(rest);
                if (inner != null) {
                    boolean waw = clean.charAt(0) == 'و';
                    String nik = inner[1];
                    if (rest.startsWith("بال"))
                        nik = nik.replace("בִּ", "בִ");
                    return new String[]{
                        (waw ? "ו" : "פ") + inner[0],
                        (waw ? (rest.startsWith("بال")
                                ? "וּ" : "וַ") : "פַ") + nik};
                }
            }
        }
        String preP = "", preN = "", body = clean;
        if (clean.length() > 2
                && "وفبلك".indexOf(clean.charAt(0)) >= 0
                && (clean.substring(1).startsWith("ضي")
                    || clean.substring(1).startsWith("ضو"))) {
            char p = clean.charAt(0);
            preP = p == 'و' ? "ו" : p == 'ف' ? "פ"
                    : p == 'ب' ? "ב" : p == 'ل' ? "ל" : "כ";
            preN = p == 'و' ? "וַ" : p == 'ف' ? "פַ"
                    : p == 'ب' ? "בִּ" : p == 'ل' ? "לִ" : "כַּ";
            body = clean.substring(1);
        }
        boolean yay;
        if (body.startsWith("ضي")) yay = true;
        else if (body.startsWith("ضو")) yay = false;
        else return null;
        String suf = body.substring(2);
        if (suf.isEmpty()) {
            return new String[]{preP + (yay ? "די" : "דו"),
                    preN + (yay ? "דַיּ" : "דַו")};
        }
        String[][] pron = {
            {"هما", "הומא", "יַהוּמָא", "וַהוּמָא"},
            {"ها", "הא", "יַהָא", "וַהָא"},
            {"هم", "הום", "יַהוּם", "וַהוּם"},
            {"هن", "הון", "יַהוּן", "וַהוּן"},
            {"نا", "נא", "נָא", "נָא"},
            {"كم", "כום", "יִכוּם", "וִכוּם"},
            {"كن", "כון", "יִכוּן", "וִכוּן"},
            {"كو", "כו", "יִכוּ", "וִכוּ"},
            {"كي", "כי", "יִכִי", "וִכִי"},
            {"ك", "ך", "יַךְ", "וַךְ"},
            {"ه", "הו", "יַהוּ", "וַהוּ"},
            {"ي", "י", "יִי", "וִי"}};
        for (String[] pr : pron) {
            if (!suf.equals(pr[0])) continue;
            return new String[]{
                preP + (yay ? "דיי" : "דוו") + pr[1],
                preN + (yay ? "דַיְּ" : "דַוְּ")
                        + (yay ? pr[2] : pr[3])};
        }
        return null;
    }

    private static String dayyNikud(String arClean) {
        String[] f = dayyForms(arClean);
        return f == null ? null : f[1];
    }

    /** 56.5-translit: כינוי־שייכות דיאלקטי כפי ששרים,
     *  עם כל הכינויים והתחיליות ו/פ/ב/ל/כ: מצרי
     *  بتاع/بتاعة־بتاعت/بتوع (בִּתָאעִי, בִּתָאעַךְ
     *  לא בַּתָאעִך, בִּתָאעְהָא, בִּתָאעִתְנָא
     *  בתאעתנא לא בתאעתינא, בִּתוּעִי), לבנטיני
     *  تبع/تبعيت (תַּבַעִי לא תַּבְעִי, תַּבַעַךְ לא
     *  תַּבְעְך, תַּבַעִיתְהָא), מגרבי ديال/ديالت
     *  (דְיָאלוּ לא דִּיאלוּ, דְיָאלְתִי, לַדְיָאלַךְ
     *  לא לַדִיאלִך), עיראקי مالت (מָאלְתִי לא
     *  מַאַלַּתִי, מָאלִתְנָא מאלתנא). בלי שווא/דגש
     *  מדומה: שווא רק בצביר אמיתי לפני הא/נא/כום.
     *  רק גזע מדויק + כינוי מדויק: تبع פועל (תבע),
     *  يتبع/اتبع/تابع/تبعية/التبع/يتبعها, مالي/مالك
     *  כסף, حقي, مالطا אינם נכנסים; تبع/مالت בלי
     *  כינוי נשמרים כפועל. מחזיר {רגיל, מנוקד}. */
    private static String[] possessiveForms(String clean) {
        return possessiveForms(clean, true);
    }

    private static String[] possessiveForms(String clean,
            boolean allowPrefix) {
        if (clean == null || clean.isEmpty()) return null;
        String preP = "", preN = "", body = clean;
        if (allowPrefix && clean.length() > 3
                && "وفبلك".indexOf(clean.charAt(0)) >= 0) {
            char p = clean.charAt(0);
            preP = p == 'و' ? "ו" : p == 'ف' ? "פ"
                    : p == 'ب' ? "ב" : p == 'ل' ? "ל" : "כ";
            preN = p == 'و' ? "וַ" : p == 'ف' ? "פַ"
                    : p == 'ب' ? "בַּ" : p == 'ل' ? "לַ" : "כַּ";
            body = clean.substring(1);
        }
        // גזע, רגיל, מנוקד, סוג: c=עיצור+כינוי/יחיד,
        // cN=עיצור+כינוי בלבד, t=־ת+כינוי,
        // tE=־ת+כינוי עם תנועת־גישור i לפני צביר,
        // bare=צורה יחידה בלבד (بتاعة)
        String[][] stems = {
            {"بتاعت", "בתאעת", "בִּתָאעְת", "tE"},
            {"تبعيت", "תבעית", "תַּבַעִית", "t"},
            {"ديالت", "דיאלת", "דְיָאלְת", "t"},
            {"مالت", "מאלת", "מָאלְת", "tE"},
            {"بتاعة", "בתאעה", "בִּתָאעָה", "bare"},
            {"بتاع", "בתאע", "בִּתָאע", "c"},
            {"بتوع", "בתוע", "בִּתוּע", "c"},
            {"تبع", "תבע", "תַּבַע", "cN"},
            {"ديال", "דיאל", "דְיָאל", "c"}};
        String[][] pron = {
            {"هما", "הומא", "ְהוּמָא"},
            {"كما", "כומא", "ְכוּמָא"},
            {"ها", "הא", "ְהָא"}, {"هم", "הום", "ְהוּם"},
            {"هن", "הון", "ְהוּן"}, {"نا", "נא", "ְנָא"},
            {"كم", "כום", "ְכוּם"}, {"كن", "כון", "ְכוּן"},
            {"كو", "כו", "ְכוּ"}, {"كي", "כי", "ִכִי"},
            {"ك", "ך", "ַךְ"}, {"ه", "ו", "וּ"},
            {"و", "ו", "וּ"}, {"ي", "י", "ִי"}};
        for (String[] st : stems) {
            if (!body.startsWith(st[0])) continue;
            String suf = body.substring(st[0].length());
            String plain = null, nik = null;
            if (suf.isEmpty()) {
                if (st[3].equals("c") || st[3].equals("bare")) {
                    plain = st[1];
                    nik = st[2];
                }
            } else if (!st[3].equals("bare")) {
                for (String[] pr : pron) {
                    if (!suf.equals(pr[0])) continue;
                    plain = st[1] + pr[1];
                    String stemN = st[2];
                    // بتاعتها/مالتنا: תנועת־גישור i
                    // לפני צביר, בלי י מדומה בכתיב
                    if (st[3].equals("tE")
                            && pr[2].startsWith("ְ")) {
                        stemN = stemN.substring(0,
                                stemN.length() - 2) + "ִת";
                    }
                    nik = stemN + pr[2];
                    break;
                }
            }
            if (plain == null) {
                if (!preP.isEmpty()) {
                    // תחילית לא הוכיחה גזע: נסה בלי
                    // תחילית (כמו وتبع פועל, נשמר)
                    return possessiveForms(clean, false);
                }
                return null;
            }
            if (!preP.isEmpty()) {
                // דגש־תחילה נופל אחרי תנועת התחילית:
                // וַבִתָאעִי, פַתַבַעַךְ, לַדְיָאלַךְ
                int dg = nik.indexOf('ּ');
                if (dg >= 0 && dg < 3) {
                    nik = nik.substring(0, dg)
                            + nik.substring(dg + 1);
                }
                return new String[]{preP + plain, preN + nik};
            }
            return new String[]{plain, nik};
        }
        if (!preP.isEmpty()) return possessiveForms(clean, false);
        return null;
    }

    private static String possessiveNikud(String arClean) {
        String[] f = possessiveForms(arClean);
        return f == null ? null : f[1];
    }

    /** 56.6-translit: "לבד + כינוי" בכל הדיאלקטים כפי
     *  ששרים, עם כל הכינויים ותחילית ו/פ: מצרי לוحدي
     *  לוחדי לְוַחְדִי (לא לוּחַדִי), لوحدك לְוַחְדַךְ,
     *  لوحدها לְוַחְדְהָא, لوحدهم לְוַחְדְהוּם; מגרבי
     *  بوحدي בוחדי בְּוַחְדִי, بوحدها בְּוַחְדְהָא;
     *  לבנטיני وحدي וחדי וַחְדִי (לא וַחַדִי), وحدها
     *  וַחְדְהָא, وحدهما וחדהומא וַחְדְהוּמָא; لحالي
     *  לחאלי לַחָאלִי, لحالك לַחָאלַךְ (לא לַחָאלִך),
     *  لحالها לַחָאלְהָא (לא לַחָאלַהַא); מפרצי بروحي
     *  ברוחי בִּרוּחִי (לא בַּרוּחִי), بروحها בִּרוּחְהָא.
     *  אותו גזע حال בלי ל: حالك חָאלַךְ (לא חָאלִך),
     *  حالها חָאלְהָא. גזע روح בלי ב אינו נכנס
     *  כאן: روحها רוּחְהָא ו־وروحي וַרוּחִי
     *  במשפחת روح (61.3).
     *  שווא רק בצביר אמיתי (לְוַחְדְהָא), בלי פתח/דגש
     *  מדומה לפני הא/נא/הום/כום. רק גזע מדויק +
     *  כינוי מדויק: وحدة/الوحدة/وحدات/وحيد/وحيدة/
     *  الوحيد/وحيدي/وحداني/توحيد/موحد/الحال/الروح/
     *  حال/روح/بروح בלי כינוי ולروحي אינם נכנסים.
     *  הכתיב הרגיל נשמר (לוחדי/בוחדי/וחדי/לחאלי).
     *  מחזיר {רגיל, מנוקד}. */
    private static String[] aloneForms(String clean) {
        if (clean == null || clean.isEmpty()) return null;
        if (clean.length() > 3
                && (clean.charAt(0) == 'و'
                    || clean.charAt(0) == 'ف')) {
            String[] inner = aloneForms(clean.substring(1));
            if (inner != null) {
                boolean waw = clean.charAt(0) == 'و';
                String nik = inner[1];
                // דגש־תחילה נופל אחרי תנועת התחילית:
                // וַבְוַחְדִי, וַבִרוּחִי; שורוק של
                // רוּחִי אינו דגש־תחילה (ורوحي וַרוּחִי)
                int dg = nik.indexOf('ּ');
                if (dg >= 0 && dg <= 2
                        && nik.charAt(0) == 'ב') {
                    nik = nik.substring(0, dg)
                            + nik.substring(dg + 1);
                }
                return new String[]{(waw ? "ו" : "פ") + inner[0],
                    (waw ? "וַ" : "פַ") + nik};
            }
        }
        String[][] stems = {
            {"لوحد", "לוחד", "לְוַחְד"},
            {"بوحد", "בוחד", "בְּוַחְד"},
            {"وحد", "וחד", "וַחְד"},
            {"لحال", "לחאל", "לַחָאל"},
            {"بروح", "ברוח", "בִּרוּח"},
            {"حال", "חאל", "חָאל"}};
        String[][] pron = {
            {"هما", "הומא", "ְהוּמָא"},
            {"كما", "כומא", "ְכוּמָא"},
            {"ها", "הא", "ְהָא"}, {"هم", "הום", "ְהוּם"},
            {"هن", "הון", "ְהוּן"}, {"نا", "נא", "ְנָא"},
            {"كم", "כום", "ְכוּם"}, {"كن", "כון", "ְכוּן"},
            {"كو", "כו", "ְכוּ"}, {"كي", "כי", "ִכִי"},
            {"ك", "ך", "ַךְ"}, {"ه", "ו", "וּ"},
            {"و", "ו", "וּ"}, {"ي", "י", "ִי"}};
        for (String[] st : stems) {
            if (!clean.startsWith(st[0])) continue;
            String suf = clean.substring(st[0].length());
            for (String[] pr : pron) {
                if (!suf.equals(pr[0])) continue;
                return new String[]{st[1] + pr[1],
                    st[2] + pr[2]};
            }
            return null;
        }
        return null;
    }

    private static String aloneNikud(String arClean) {
        String[] f = aloneForms(arClean);
        return f == null ? null : f[1];
    }

    /** ضلّ/ظلّ לבנטיני (נשאר/המשיך) כפי ששרים, בכל
     *  האנשים ותחילית ו/פ: עבר ضليت דלית דַלֵּית (לא
     *  דַּלִית בדגש־פתיחה וחיריק מדומים), ضليتي
     *  דַלֵּיתִי, ضلينا דַלֵּינָא (לא דַלִינָא), ضليتو
     *  דַלֵּיתוּ, ضلت דלת דַלִּית (לא דַּלְת), ضلوا דלו
     *  דַלּוּ, ضل דל דַלּ; ציווי ضلك דלך דַלַּךְ, ضلي
     *  דלי דַלִּי; הווה ב־ב بضل בדל בַדַלּ (לא
     *  בִּדַּל), بتضل בתדל בִּתְדַלּ (לא בַּתְדְּל),
     *  بيضل בידל בִּידַלּ (לא בִּידְל), بتضلي
     *  בִּתְדַלִּי, بنضل בִּנְדַלּ, بتضلوا בִּתְדַלּוּ,
     *  بيضلوا בִּידַלּוּ; הווה בלי ב أضل אַדַלּ, تضل
     *  תְּדַלּ, يضل יִדַלּ, نضل נְדַלּ, تضلي תְּדַלִּי,
     *  يضلوا יִדַלּוּ. אותה משפחה בכתיב ظ (ظ=ז):
     *  ظليت זלית זַלֵּית, ظلينا זַלֵּינָא, ظلت זַלִּית,
     *  ظلوا זַלּוּ, بظل בזל בַזַלּ (לא בזיל), بيظل
     *  ביזל בִּיזַלּ. דגש רק על הלמ״ד המוכפלת באמת
     *  (דַלֵּית/בִּידַלּ), שווא רק בצביר אמיתי
     *  (בִּתְדַלּ/תְּדַלּ), בלי פתח מדומה. רק צורה
     *  מדויקת: ظل זיל (צל) ו־ظلي/ظلك/ظلها/ظله (צלי/
     *  צלך/צלה/צלו) אינם נכנסים ונשמרים כמקודם, וכן
     *  ضلال/ضلالة/ضلع/ضلوع/ضليع/ظلال/ظليل/مظلة/
     *  مضلة/ضال/يضلل/تضليل. הכתיב הרגיל נשמר
     *  (דלית/בידל/זלית). מחזיר {רגיל, מנוקד}. */
    private static String[] stayForms(String clean) {
        if (clean == null || clean.isEmpty()) return null;
        if (clean.length() > 2
                && (clean.charAt(0) == 'و'
                    || clean.charAt(0) == 'ف')
                // فاضل פָּאדִל אינו פ+اضל; רק فأضل
                // בהמזה מפורשת הוא פ+אדל
                && clean.charAt(1) != 'ا') {
            String[] inner = stayForms(clean.substring(1));
            if (inner != null) {
                boolean waw = clean.charAt(0) == 'و';
                String nik = inner[1];
                // דגש־תחילה נופל אחרי תנועת התחילית:
                // וַבִידַלּ, וַתְדַלּ (לא וַבִּידַלּ)
                if (nik.length() > 2 && nik.charAt(2) == 'ּ'
                        && (nik.charAt(0) == 'ב'
                            || nik.charAt(0) == 'ת')) {
                    nik = nik.substring(0, 2)
                            + nik.substring(3);
                }
                return new String[]{(waw ? "ו" : "פ") + inner[0],
                    (waw ? "וַ" : "פַ") + nik};
            }
        }
        // עבר וציווי: גזע ضل/ظل + סיומת אדם מדויקת.
        // ظל/ظلي/ظلك הם צל/צלי/צלך, לכן רק ض מקבל
        // את הסיומות הקצרות ل/لك/لي.
        String[][] past = {
            {"ليت", "לית", "לֵּית"},
            {"ليتي", "ליתי", "לֵּיתִי"},
            {"لينا", "לינא", "לֵּינָא"},
            {"ليتو", "ליתו", "לֵּיתוּ"},
            {"ليتوا", "ליתו", "לֵּיתוּ"},
            {"لت", "לת", "לִּית"},
            {"لوا", "לו", "לּוּ"}, {"لو", "לו", "לּוּ"},
            {"لن", "לין", "לִּין"}};
        String[][] pastDad = {
            {"ل", "ל", "לּ"}, {"لك", "לך", "לַּךְ"},
            {"لي", "לי", "לִּי"}};
        for (String[] base : new String[][]{
                {"ض", "ד"}, {"ظ", "ז"}}) {
            if (!clean.startsWith(base[0])) continue;
            String suf = clean.substring(1);
            for (String[] s : past) {
                if (suf.equals(s[0])) {
                    return new String[]{base[1] + s[1],
                        base[1] + "ַ" + s[2]};
                }
            }
            if (base[0].equals("ض")) {
                for (String[] s : pastDad) {
                    if (suf.equals(s[0])) {
                        return new String[]{base[1] + s[1],
                            base[1] + "ַ" + s[2]};
                    }
                }
            }
            return null;
        }
        // הווה: תחילית אדם (עם/בלי ב) + ضل/ظل + סיומת.
        // لي רק לנקבה יחידה (بتضلي/تضلي), לוא/לן רק
        // לרבים (بتضلوا/بيضلوا/يضلوا), כמו ששרים.
        String[][] pres = {
            {"ب", "ב", "בַ", ""},
            {"بت", "בת", "בִּתְ", "fpl"},
            {"بي", "בי", "בִּי", "pl"},
            {"بن", "בנ", "בִּנְ", ""},
            {"أ", "א", "אַ", ""}, {"ا", "א", "אַ", ""},
            {"ت", "ת", "תְּ", "fpl"},
            {"ي", "י", "יִ", "pl"},
            {"ن", "נ", "נְ", ""}};
        for (String[] pr : pres) {
            if (!clean.startsWith(pr[0])) continue;
            String rest = clean.substring(pr[0].length());
            if (rest.length() < 2
                    || (rest.charAt(0) != 'ض'
                        && rest.charAt(0) != 'ظ')
                    || rest.charAt(1) != 'ل') continue;
            String baseHe = rest.charAt(0) == 'ض' ? "ד" : "ז";
            String suf = rest.substring(2);
            String[][] ends = {
                {"", "ל", "לּ", ""},
                {"ي", "לי", "לִּי", "f"},
                {"وا", "לו", "לּוּ", "p"},
                {"و", "לו", "לּוּ", "p"},
                {"ن", "לין", "לִּין", "p"}};
            for (String[] e : ends) {
                if (!suf.equals(e[0])) continue;
                if (e[3].equals("f")
                        && !pr[3].contains("f")) return null;
                if (e[3].equals("p")
                        && !pr[3].contains("p")) return null;
                return new String[]{pr[1] + baseHe + e[1],
                    pr[2] + baseHe + "ַ" + e[2]};
            }
            return null;
        }
        return null;
    }

    private static String stayNikud(String arClean) {
        String[] f = stayForms(arClean);
        return f == null ? null : f[1];
    }

    /** 56.8-translit: زي (כמו) ואחותה إزي (איך אתה)
     *  עם כינוי נדבק כפי ששרים, ותחילית ו/פ: הגזע
     *  מוכפל בשירה (zayy) והכינוי נדבק אליו בלי
     *  לאבד י ובלי חיריק/דגש־שמש מדומה — زيي זיי
     *  זַיִּי, زيك זייך זַיָּךְ, زيكي זייכי
     *  זַיִּיכִי (לא זִייַכִי), زيه/زيو זיו זַיּוּ
     *  (לא זייה זַיִּיָה ולא זִיּוּ, כמו מפיש זיו),
     *  زيها זייהא זַיָּהָא, زينا זיינא זַיָּנָא,
     *  زيكم זייכום זַיָּכוּם (לא זיכום), زيكو זייכו,
     *  زيكن זייכון זַיָּכוּן, زيهم זייהום
     *  זַיּוּהוּם (לא זַיִּיהוּם), زيهن זייהון
     *  זַיּוּהוּן (לא זיהון), زي القمر זי אלקמר.
     *  إزي באותו גזע: ازيك איזייך אִיזַיִּיךְ
     *  כמקודם, ازيكي איזייכי אִיזַיִּיכִי, ازيه
     *  איזיו אִיזַיּוּ (לא אזיה אַזִּיה), ازيها
     *  איזייהא אִיזַיָּהָא (לא אזיהא אַזִּיהַא),
     *  ازينا איזיינא, ازيكم איזייכום, ازيهم
     *  איזייהום אִיזַיּוּהוּם. תחילית ו/פ נדבקת
     *  (وزيك וזייך וַזַיָּךְ לא וזיך, فزيه פזיו
     *  פַזַיּוּ לא פזיה, וزيهم וזייהום, וازيك
     *  ואיזייך). כתיב زى וכתיב שדה (زيّك/زيّه)
     *  כמו زي. בלי שווא כלל — אין כאן צביר אמיתי,
     *  ודגש רק על ה־י המוכפלת באמת. רק גזע מדויק
     *  + כינוי מדויק: زيت/زين/زيد/زينة/زينب/زيتون/
     *  زيارة/زياد/زيادة/زيان/زير/زيف/أزياء/يزيد/
     *  بزيد/مزيان אינם נכנסים ונשמרים כמקודם.
     *  מחזיר {רגיל, מנוקד}. */
    private static String[] zayyForms(String clean) {
        if (clean == null || clean.isEmpty()) return null;
        if (clean.length() > 2
                && (clean.charAt(0) == 'و'
                    || clean.charAt(0) == 'ف')) {
            String[] inner = zayyForms(clean.substring(1));
            if (inner != null) {
                boolean waw = clean.charAt(0) == 'و';
                return new String[]{(waw ? "ו" : "פ") + inner[0],
                    (waw ? "וַ" : "פַ") + inner[1]};
            }
        }
        if (clean.equals("زي") || clean.equals("زى")) {
            return new String[]{"זי", "זַי"};
        }
        boolean greeting;
        String stemP, stemN, suf;
        if (clean.startsWith("ازي") || clean.startsWith("إزي")) {
            greeting = true;
            stemP = "איזיי";
            stemN = "אִיזַי";
            suf = clean.substring(3);
        } else if (clean.startsWith("زي")
                || clean.startsWith("زى")) {
            greeting = false;
            stemP = "זיי";
            stemN = "זַי";
            suf = clean.substring(2);
        } else {
            return null;
        }
        // כינוי, סיומת רגילה, סיומת מנוקדת על ה־י
        // המוכפלת (הדגש בסיומת הוא דגש ה־י השנייה)
        String[][] pron = {
            {"هما", "הומא", "ִּיהוּמָא"},
            {"كما", "כומא", "ִּיכוּמָא"},
            {"ها", "הא", "ָּהָא"}, {"هم", "הום", "ּוּהוּם"},
            {"هن", "הון", "ּוּהוּן"}, {"نا", "נא", "ָּנָא"},
            {"كم", "כום", "ָּכוּם"}, {"كن", "כון", "ָּכוּן"},
            {"كو", "כו", "ָּכוּ"}, {"كي", "כי", "ִּיכִי"},
            {"ك", "ך", "ָּךְ"}, {"ه", "ו", "ּוּ"},
            {"و", "ו", "ּוּ"}, {"ي", "י", "ִּי"}};
        for (String[] pr : pron) {
            if (!suf.equals(pr[0])) continue;
            // إزي בלי כינוי־מדבר: ازيي אינו צורה
            if (greeting && pr[0].equals("ي")) return null;
            // ازيك איזייך אִיזַיִּיךְ נשמר כמקודם
            if (greeting && pr[0].equals("ك")) {
                return new String[]{"איזייך", "אִיזַיִּיךְ"};
            }
            // زيه/زيو זיו, לא זייו: כמו מפיש זיו
            String plain = (pr[0].equals("ه")
                    || pr[0].equals("و"))
                    ? (greeting ? "איזיו" : "זיו")
                    : stemP + pr[1];
            return new String[]{plain, stemN + pr[2]};
        }
        return null;
    }

    private static String zayyNikud(String arClean) {
        String[] f = zayyForms(arClean);
        return f == null ? null : f[1];
    }

    /** 56.9-translit: سوى (siwā, מלבד/חוץ מ־) עם
     *  כינוי נדבק כפי ששרים בפיוט, ותחילית ו/פ/ל/ב:
     *  سوى סיוא סִיוָא (לא סוא סוַא), سواي סיואי
     *  סִיוָאי, سوايا סיואיא סִיוָאיָא (לא סואיא
     *  סוָאיא), سواك סיואך סִיוָאךְ (לא סוואך
     *  סווָאך בלי תנועה על הסמ״ך ובלי שווא סופי),
     *  سواكي סיואכי סִיוָאכִי, سواه סיואה סִיוָאה,
     *  سواها סיואהא סִיוָאהָא (לא סווָאהַא בפתח
     *  מדומה), سوانا סיואנא, سواكم סיואכום,
     *  سواكو סיואכו, سواهم סיואהום, سواهن סיואהון,
     *  سواكما סיואכומא, سواهما סיואהומא, وسواك
     *  וסיואך וַסִיוָאךְ, فسواها פסיואהא, لسواك
     *  לסיואך לַסִיוָאךְ, بسواك בסיואך בַּסִיוָאךְ,
     *  ما لي سواك מא לי סיואך. כתיב سوى + כינוי
     *  (سوىك/سوىها) כמו סوا + כינוי. ואחותה בכתיב
     *  ا היא سوا (sawā, יחד): סווא סַוָא (לא סווַא),
     *  وسوا וסווא וַסַוָא, سوا ربينا סווא רבינא.
     *  בלי שווא/דגש/פתח מדומה כלל. רק גזע מדויק +
     *  כינוי מדויק: سوية/يسوي/سويت/سوينا/أسواق/
     *  سواق/سوالف/سؤال/سواد/سوار/مساواة/استوى/
     *  سوسن/سواح/السواس/أسوان/ليسوا אינם נכנסים
     *  ונשמרים כמקודם; سواكن (דיירים) ו־سواو (עשו)
     *  אינם כינוי כאן ונשמרים כמקודם, ו־سوّى בשדה
     *  על ה־ו הוא פועל (סווא סַוָּא) בשמירה נפרדת.
     *  מחזיר {רגיל, מנוקד}. */
    private static String[] siwaForms(String clean) {
        if (clean == null || clean.isEmpty()) return null;
        if (clean.length() > 3
                && "وفلب".indexOf(clean.charAt(0)) >= 0) {
            String rest = clean.substring(1);
            // ل/ב לפני سوا־יחד אינן צורה (لسوا/بسواـ
            // רק לפני גזע־כינוי: لسواك/بسواها)
            if (!((clean.charAt(0) == 'ل'
                    || clean.charAt(0) == 'ب')
                    && rest.equals("سوا"))) {
                String[] inner = siwaForms(rest);
                if (inner != null) {
                    char p = clean.charAt(0);
                    String plainP = p == 'و' ? "ו"
                            : p == 'ف' ? "פ"
                            : p == 'ل' ? "ל" : "ב";
                    String nikudP = p == 'و' ? "וַ"
                            : p == 'ف' ? "פַ"
                            : p == 'ل' ? "לַ" : "בַּ";
                    return new String[]{plainP + inner[0],
                        nikudP + inner[1]};
                }
            }
        }
        if (clean.equals("سوى")) {
            return new String[]{"סיוא", "סִיוָא"};
        }
        if (clean.equals("سوا")) {
            return new String[]{"סווא", "סַוָא"};
        }
        String suf;
        if (clean.startsWith("سوا") || clean.startsWith("سوى")) {
            suf = clean.substring(3);
        } else {
            return null;
        }
        // כינוי, סיומת רגילה, סיומת מנוקדת; הגזע
        // סיוא/סִיוָא קבוע, הכינוי נדבק אחרי ה־ָא
        String[][] pron = {
            {"هما", "הומא", "הוּמָא"},
            {"كما", "כומא", "כוּמָא"},
            {"يا", "יא", "יָא"}, {"ها", "הא", "הָא"},
            {"هم", "הום", "הוּם"}, {"هن", "הון", "הוּן"},
            {"نا", "נא", "נָא"}, {"كم", "כום", "כוּם"},
            {"كو", "כו", "כוּ"}, {"كي", "כי", "כִי"},
            {"ك", "ך", "ךְ"}, {"ه", "ה", "ה"},
            {"ي", "י", "י"}};
        for (String[] pr : pron) {
            if (!suf.equals(pr[0])) continue;
            return new String[]{"סיוא" + pr[1],
                "סִיוָא" + pr[2]};
        }
        return null;
    }

    private static String siwaNikud(String arClean) {
        String[] f = siwaForms(arClean);
        return f == null ? null : f[1];
    }

    /** يا ريت/ياريت (yā rēt, הלוואי) עם כינוי נדבק
     *  כפי ששרים, ותחילית ו/פ: יארית יָארֵית (לא
     *  יָארִית בחיריק מדומה), יאריתני יָארֵיתְנִי,
     *  יאריתך יָארֵיתַךְ, יאריתיכי יָארֵיתִיכִי,
     *  יאריתו יָארֵיתוּ, יאריתהא יָארֵיתְהָא,
     *  יאריתנא יָארֵיתְנָא (לא יאריתינא), יאריתכום
     *  יָארֵיתְכּוּם, יאריתכו, יאריתכון, יאריתהום,
     *  יאריתהון, יאריתכומא, יאריתהומא, ויארית
     *  וַיָארֵית, פיארית פַיָארֵית. וגם רית + כינוי
     *  בלי يا, כי يا ريتني שתי מילים: רית רֵית,
     *  ריתני רֵיתְנִי (לא רִיתְנִי), ריתך רֵיתַךְ,
     *  ריתיכי, ריתו, ריתהא רֵיתְהָא (בלי דגש מדומה
     *  על התי״ו), ריתנא רֵיתְנָא (לא ריתינא),
     *  ריתכום רֵיתְכּוּם, ריתהומא, וריתני וַרֵיתְנִי,
     *  פריתנא פַרֵיתְנָא. שווא רק בצביר אמיתי לפני
     *  ני/נא/הא/הום/כום, פתח לפני ך, חיריק־גישור
     *  לפני כי; דגש רק בכ״ף אחרי שווא נח, כמו
     *  לֵיתְכּוּם של אחותה ليت. רק גזע מדויק +
     *  כינוי מדויק: ريتان/ريتا/ياريتان (אן/א אינם
     *  כינוי) ו־ليتك/ليتني אינם נכנסים ונשמרים
     *  כמקודם. מחזיר {רגיל, מנוקד}. */
    private static String[] reetForms(String clean) {
        if (clean == null || clean.isEmpty()) return null;
        if (clean.length() > 3
                && (clean.charAt(0) == 'و'
                    || clean.charAt(0) == 'ف')) {
            String[] inner = reetForms(clean.substring(1));
            if (inner != null) {
                boolean waw = clean.charAt(0) == 'و';
                return new String[]{(waw ? "ו" : "פ") + inner[0],
                    (waw ? "וַ" : "פַ") + inner[1]};
            }
        }
        String stemP, stemN, suf;
        if (clean.startsWith("ياريت")) {
            stemP = "יארית";
            stemN = "יָארֵית";
            suf = clean.substring(5);
        } else if (clean.startsWith("ريت")) {
            stemP = "רית";
            stemN = "רֵית";
            suf = clean.substring(3);
        } else {
            return null;
        }
        // כינוי, סיומת רגילה, סיומת מנוקדת על התי״ו
        // הסופית של הגזע (רֵית/יָארֵית בלי תנועה עליה)
        String[][] pron = {
            {"هما", "הומא", "ְהוּמָא"},
            {"كما", "כומא", "ְכּוּמָא"},
            {"ها", "הא", "ְהָא"}, {"هم", "הום", "ְהוּם"},
            {"هن", "הון", "ְהוּן"}, {"نا", "נא", "ְנָא"},
            {"ني", "ני", "ְנִי"}, {"كم", "כום", "ְכּוּם"},
            {"كن", "כון", "ְכּוּן"}, {"كو", "כו", "ְכּוּ"},
            {"كي", "יכי", "ִיכִי"}, {"ك", "ך", "ַךְ"},
            {"ه", "ו", "וּ"}, {"و", "ו", "וּ"},
            {"ي", "י", "ִי"}, {"", "", ""}};
        for (String[] pr : pron) {
            if (!suf.equals(pr[0])) continue;
            return new String[]{stemP + pr[1], stemN + pr[2]};
        }
        return null;
    }

    private static String reetNikud(String arClean) {
        String[] f = reetForms(arClean);
        return f == null ? null : f[1];
    }

    /** علشان/عشان (ʿalašān/ʿašān, בשביל) ואחותה
     *  הלבנטינית مشان (mišān) עם כינוי נדבק כפי
     *  ששרים, ותחילית ו/פ: علشاني עלשאני
     *  עַלְשָׁאנִי, علشانك עלשאנך עַלְשָׁאנַךְ,
     *  علشانكي עלשאנכי עַלְשָׁאנְכִּי (לא פתח מדומה
     *  על הנו״ן), علشانه עלשאנו עַלְשָׁאנוּ,
     *  علشانها עלשאנהא עַלְשָׁאנְהָא (לא עַלְשָׁאנַהָא,
     *  כמו مشانها מִשָׁאנְהָא), علشاننا עלשאננא
     *  עַלְשָׁאנְנָא, علشانكم עלשאנכום עַלְשָׁאנְכּוּם,
     *  علشانهم עלשאנהום עַלְשָׁאנְהוּם, علشانكن
     *  עלשאנכון עַלְשָׁאנְכּוּן (לא בלי שווא/דגש),
     *  علشانهن עלשאנהון עַלְשָׁאנְהוּן, علشانكما
     *  עלשאנכומא עַלְשָׁאנְכּוּמָא, וعلشانك ועלשאנך
     *  וַעַלְשָׁאנַךְ (לא וַעַלְשָׁאנִך בחיריק מדומה),
     *  فعلشانك פעלשאנך פַעַלְשָׁאנַךְ (לא
     *  פַּעְלְשָׁאנִך), فعلشانها פעלשאנהא
     *  פַעַלְשָׁאנְהָא. שווא נח רק בצביר אמיתי של
     *  הנו״ן לפני הא/כי/נא/הום/כום/הון/כון, פתח
     *  רק לפני ך, חיריק רק בכינוי כי/י, דגש רק
     *  בכ״ף אחרי שווא נח. רק גזע מדויק + כינוי
     *  מדויק: علشانا/عشانان/العشا אינם נכנסים
     *  ונשמרים כמקודם. מחזיר {רגיל, מנוקד}. */
    private static String[] ashanForms(String clean) {
        if (clean == null || clean.isEmpty()) return null;
        if (clean.length() > 4
                && (clean.charAt(0) == 'و'
                    || clean.charAt(0) == 'ف')) {
            String[] inner = ashanForms(clean.substring(1));
            if (inner != null) {
                boolean waw = clean.charAt(0) == 'و';
                return new String[]{(waw ? "ו" : "פ") + inner[0],
                    (waw ? "וַ" : "פַ") + inner[1]};
            }
        }
        String stemP, stemN, suf;
        if (clean.startsWith("علشان")) {
            stemP = "עלשאן";
            stemN = "עַלְשָׁאן";
            suf = clean.substring(5);
        } else if (clean.startsWith("عشان")) {
            stemP = "עשאן";
            stemN = "עַשָׁאן";
            suf = clean.substring(4);
        } else if (clean.startsWith("مشان")) {
            stemP = "משאן";
            stemN = "מִשָׁאן";
            suf = clean.substring(4);
        } else {
            return null;
        }
        // כינוי, סיומת רגילה, סיומת מנוקדת על הנו״ן
        // הסופית של הגזע (עַלְשָׁאן בלי תנועה עליה)
        String[][] pron = {
            {"هما", "הומא", "ְהוּמָא"},
            {"كما", "כומא", "ְכּוּמָא"},
            {"كوا", "כו", "ְכוּ"}, {"ها", "הא", "ְהָא"},
            {"هم", "הום", "ְהוּם"}, {"هن", "הון", "ְהוּן"},
            {"نا", "נא", "ְנָא"}, {"ني", "ני", "ְנִי"},
            {"كم", "כום", "ְכּוּם"}, {"كن", "כון", "ְכּוּן"},
            {"كو", "כו", "ְכוּ"}, {"كي", "כי", "ְכִּי"},
            {"ك", "ך", "ַךְ"}, {"ه", "ו", "וּ"},
            {"و", "ו", "וּ"}, {"ي", "י", "ִי"},
            {"ى", "י", "ִי"}, {"", "", ""}};
        for (String[] pr : pron) {
            if (!suf.equals(pr[0])) continue;
            if (suf.isEmpty()) {
                return new String[]{stemP, stemN};
            }
            // לפני כינוי הנו״ן אינה סופית: עלשאני/
            // עַלְשָׁאנִי, לא עלשאןי/עַלְשָׁאןִי
            return new String[]{
                stemP.substring(0, stemP.length() - 1)
                    + "נ" + pr[1],
                stemN.substring(0, stemN.length() - 1)
                    + "נ" + pr[2]};
        }
        return null;
    }

    private static String ashanNikud(String arClean) {
        String[] f = ashanForms(arClean);
        return f == null ? null : f[1];
    }

    /** نفس (nafs, נפש/עצמו) עם כינוי נדבק כפי ששרים,
     *  ותחילית ו/פ/ב/ל/כ: نفسي נפסי נַפְסִי, نفسك
     *  נפסך נַפְסַךְ, نفسكي נפסכי נַפְסִכִי (לא
     *  נַפְסְכִּי בשווא ודגש מדומים), نفسه/نفسو נפסו
     *  נַפְסוּ, نفسها נפסהא נַפְסְהָא (לא נַפְסְהַא
     *  בפתח מדומה על הה״א ולא נַפְסַהָא), نفسنا
     *  נפסנא נַפְסְנָא, نفسكم נפסכום נַפְסְכּוּם,
     *  نفسهم נפסהום נַפְסְהוּם, نفسكن נפסכון
     *  נַפְסְכּוּן (לא נַפְסכוּן בלי שווא בצביר
     *  האמיתי), نفسهن נפסהון נַפְסְהוּן, نفسكو
     *  נפסכו נַפְסְכּוּ, نفسكما נפסכומא
     *  נַפְסְכּוּמָא (לא נַפְסְכּוּמַא), نفسهما
     *  נפסהומא נַפְסְהוּמָא, نفسچ נפסצ׳ נַפְסִצ׳.
     *  כתיב מצרי نفسى כמו نفسي. תחילית כפי ששרים:
     *  ونفسي ונפסי וַנַפְסִי, فنفسها פנפסהא
     *  פַנַפְסְהָא, بنفسي בנפסי בִּנַפְסִי (לא
     *  בַּנַפְסִי), بنفسها בנפסהא בִּנַפְסְהָא,
     *  لنفسك לנפסך לִנַפְסַךְ (לא לַנַפְסַךְ),
     *  كنفسي כנפסי כַּנַפְסִי, وبنفسي ובנפסי
     *  וּבִנַפְסִי, ولنفسك ולנפסך וַלִנַפְסַךְ,
     *  وكنفسي וכנפסי וַכַנַפְסִי. שווא נח רק בצביר
     *  האמיתי של הסמ״ך לפני הא/נא/הום/כום/הון/כון,
     *  פתח רק לפני ך, חיריק רק בכינוי כי/י/צ׳, דגש
     *  רק בכ״ף אחרי שווא נח ובתחילית ב/כ בראש מילה.
     *  רק גזע מדויק + כינוי מדויק: النفس/بالنفس
     *  (הטמעת שמש), بنفسج, نفسية/نفسيات, تنفس,
     *  أنفاس, نفسان, نفسين אינם נכנסים ונשמרים
     *  כמקודם. מחזיר {רגיל, מנוקד}. */
    private static String[] nafsForms(String clean) {
        if (clean == null || clean.isEmpty()) return null;
        if (clean.length() > 4
                && (clean.charAt(0) == 'و'
                    || clean.charAt(0) == 'ف')) {
            String[] inner = nafsForms(clean.substring(1));
            if (inner != null) {
                boolean waw = clean.charAt(0) == 'و';
                String nik = inner[1];
                // דגש־תחילה נופל אחרי תנועת התחילית:
                // וּבִנַפְסִי, וַכַנַפְסִי
                if (nik.length() > 2 && nik.charAt(2) == 'ּ'
                        && (nik.charAt(0) == 'ב'
                            || nik.charAt(0) == 'כ')) {
                    nik = nik.substring(0, 2)
                            + nik.substring(3);
                }
                return new String[]{(waw ? "ו" : "פ") + inner[0],
                    (waw ? (nik.startsWith("ב") ? "וּ" : "וַ")
                            : "פַ") + nik};
            }
        }
        String preP = "", preN = "", body = clean;
        if (clean.length() > 3
                && "بلك".indexOf(clean.charAt(0)) >= 0
                && clean.substring(1).startsWith("نفس")) {
            char p = clean.charAt(0);
            preP = p == 'ب' ? "ב" : p == 'ل' ? "ל" : "כ";
            preN = p == 'ب' ? "בִּ" : p == 'ل' ? "לִ" : "כַּ";
            body = clean.substring(1);
        }
        if (!body.startsWith("نفس")) return null;
        String suf = body.substring(3);
        // כינוי, סיומת רגילה, סיומת מנוקדת על הסמ״ך
        // הסופית של הגזע (נַפְס בלי תנועה עליה)
        String[][] pron = {
            {"هما", "הומא", "ְהוּמָא"},
            {"كما", "כומא", "ְכּוּמָא"},
            {"ها", "הא", "ְהָא"}, {"هم", "הום", "ְהוּם"},
            {"هن", "הון", "ְהוּן"}, {"نا", "נא", "ְנָא"},
            {"كم", "כום", "ְכּוּם"}, {"كن", "כון", "ְכּוּן"},
            {"كوا", "כו", "ְכּוּ"}, {"كو", "כו", "ְכּוּ"},
            {"كي", "כי", "ִכִי"}, {"ك", "ך", "ַךְ"},
            {"ه", "ו", "וּ"}, {"و", "ו", "וּ"},
            {"ي", "י", "ִי"}, {"ى", "י", "ִי"},
            {"چ", "צ׳", "ִצ׳"}, {"", "", ""}};
        for (String[] pr : pron) {
            if (!suf.equals(pr[0])) continue;
            return new String[]{preP + "נפס" + pr[1],
                preN + "נַפְס" + pr[2]};
        }
        return null;
    }

    private static String nafsNikud(String arClean) {
        String[] f = nafsForms(arClean);
        return f == null ? null : f[1];
    }

    /** عمر (ʿumr, חיים/גיל) עם כינוי נדבק כפי ששרים,
     *  ותחילית ו/פ/ב/ל/כ: عمري עומרי עוּמְרִי, عمرك
     *  עומרך עוּמְרַךְ, عمركي עומריכי עוּמְרִיכִי
     *  (לא עמרכי/עַמְרְכִּי בלי ה־וּ של הגזע),
     *  عمره/عمرهو עומרו עוּמְרוּ, عمرها עומרהא
     *  עוּמְרַהָא (פתח אמיתי לפני הא, כמו ששרים
     *  וכמו הבדיקה הקיימת), عمرنا עומרנא
     *  עוּמְרְנָא, عمركم עומרכום עוּמְרְכּוּם,
     *  عمرهم עומרהום עוּמְרְהוּם, عمركن עומרכון
     *  עוּמְרְכּוּן (לא עוּמְרכוּן בלי שווא/דגש
     *  בצביר האמיתי), عمرهن עומרהון עוּמְרְהוּן,
     *  عمركو/عمركوا עומריכו עוּמְרִיכוּ (לא עמרכו,
     *  כמו عمركو ما עומריכו מא במילון), عمركما
     *  עומרכומא עוּמְרְכּוּמָא (לא עוּמַרְכוּמַא
     *  בפתח מדומה), عمرهما עומרהומא
     *  עוּמְרְהוּמָא, عمرچ/عمرج עומרצ׳ עוּמְרִצ׳
     *  (לא עוּמְרְץ׳). כתיב מצרי عمرى כמו عمري.
     *  תחילית כפי ששרים: وعمري ועומרי וַעוּמְרִי,
     *  فعمرك פעומרך פַעוּמְרַךְ, بعمري בעומרי
     *  בִּעוּמְרִי (לא בַּעוּמְרִי), لعمرك לעומרך
     *  לִעוּמְרַךְ (לא לַעוּמְרַךְ, כמו لنفسك),
     *  كعمري כעומרי כַּעוּמְרִי, وبعمري ובעומרי
     *  וּבִעוּמְרִי, ولعمرك ולעומרך וַלִעוּמְרַךְ,
     *  وكعمري וכעומרי וַכַעוּמְרִי. שווא נח רק
     *  בצביר האמיתי של הרי״ש לפני נא/הום/כום/
     *  הון/כון/כומא/הומא, פתח רק לפני ך ולפני הא,
     *  חיריק רק בכינוי כי/כו/י/צ׳, דגש רק בכ״ף
     *  אחרי שווא נח ובתחילית ב/כ בראש מילה.
     *  רק גזע מדויק + כינוי מדויק: العمر/بالعمر
     *  (ה״א הידיעה), عمرو (שם, עמרו), عمرة/العمرة,
     *  عمرات, أعمار, عمران/عمار/عمارة, معمر,
     *  يعمر/تعمر/عمرت, عمرين, عمرا אינם נכנסים
     *  ונשמרים כמקודם. מחזיר {רגיל, מנוקד}. */
    private static String[] umrForms(String clean) {
        if (clean == null || clean.isEmpty()) return null;
        if (clean.length() > 4
                && (clean.charAt(0) == 'و'
                    || clean.charAt(0) == 'ف')) {
            String[] inner = umrForms(clean.substring(1));
            if (inner != null) {
                boolean waw = clean.charAt(0) == 'و';
                String nik = inner[1];
                // דגש־תחילה נופל אחרי תנועת התחילית:
                // וּבִעוּמְרִי, וַכַעוּמְרִי
                if (nik.length() > 2 && nik.charAt(2) == 'ּ'
                        && (nik.charAt(0) == 'ב'
                            || nik.charAt(0) == 'כ')) {
                    nik = nik.substring(0, 2)
                            + nik.substring(3);
                }
                return new String[]{(waw ? "ו" : "פ") + inner[0],
                    (waw ? (nik.startsWith("ב") ? "וּ" : "וַ")
                            : "פַ") + nik};
            }
        }
        String preP = "", preN = "", body = clean;
        if (clean.length() > 3
                && "بلك".indexOf(clean.charAt(0)) >= 0
                && clean.substring(1).startsWith("عمر")) {
            char p = clean.charAt(0);
            preP = p == 'ب' ? "ב" : p == 'ل' ? "ל" : "כ";
            preN = p == 'ب' ? "בִּ" : p == 'ل' ? "לִ" : "כַּ";
            body = clean.substring(1);
        }
        if (!body.startsWith("عمر")) return null;
        String suf = body.substring(3);
        // כינוי, סיומת רגילה, סיומת מנוקדת על הרי״ש
        // הסופית של הגזע (עוּמְר בלי תנועה עליה)
        String[][] pron = {
            {"هما", "הומא", "ְהוּמָא"},
            {"كما", "כומא", "ְכּוּמָא"},
            {"ها", "הא", "ַהָא"}, {"هم", "הום", "ְהוּם"},
            {"هن", "הון", "ְהוּן"}, {"نا", "נא", "ְנָא"},
            {"كم", "כום", "ְכּוּם"}, {"كن", "כון", "ְכּוּן"},
            {"كوا", "יכו", "ִיכוּ"}, {"كو", "יכו", "ִיכוּ"},
            {"كي", "יכי", "ִיכִי"}, {"ك", "ך", "ַךְ"},
            {"هو", "ו", "וּ"}, {"ه", "ו", "וּ"},
            {"ي", "י", "ִי"}, {"ى", "י", "ִי"},
            {"چ", "צ׳", "ִצ׳"}, {"ج", "צ׳", "ִצ׳"},
            {"", "", ""}};
        for (String[] pr : pron) {
            if (!suf.equals(pr[0])) continue;
            return new String[]{preP + "עומר" + pr[1],
                preN + "עוּמְר" + pr[2]};
        }
        return null;
    }

    private static String umrNikud(String arClean) {
        String[] f = umrForms(arClean);
        return f == null ? null : f[1];
    }

    /** 57.4-translit: مع (עם) עם כינוי נדבק כפי ששרים,
     *  ותחילית ו/פ/ב/ל/כ. גזע קצר מַעַ־: מעי מַעִי,
     *  מעך מַעַךְ (לא מַעְך בצביר מדומה), מעכי מַעַכִי
     *  (לא מַעְכִּי בדגש מדומה), מעכו מַעַכוּ, מעו
     *  מַעוּ, מעהא מַעַהָא, מענא מַעַנָא (לא מעאנא —
     *  זה معانا המצרי), מעכום מַעַכוּם (לא מַעַכּוּם
     *  בדגש מדומה אחרי פתח), מעכון מַעַכוּן, מעהום
     *  מַעַהוּם, מעהון מַעַהוּן, מעכומא/מעהומא
     *  מַעַכוּמָא/מַעַהוּמָא, מעצ׳ מַעִצ׳. גזע מצרי
     *  ארוך מַעָא־: מעאי מַעָאי (לא מַעַאִי), מעאיא
     *  מַעָאיָא, מעאך מַעָאךְ (בשווא סופי), מעאכי
     *  מַעָאכִי, מעאכו מַעָאכוּ, מעאה מַעָאה (לא
     *  מַעַאָה), מעאהא מַעָאהָא, מעאנא מַעָאנָא,
     *  מעאכום מַעָאכוּם, מעאכון, מעאהום מַעָאהוּם,
     *  מעאהון, מעאכומא/מעאהומא, מעאצ׳ מַעָאצ׳.
     *  معا לבדה היא תנוין מען מַעַן, ועם תחילית
     *  פמען פַמַעַן (לא פַּמְעַן). תחיליות: ומעך
     *  וַמַעַךְ, פמעי פַמַעִי (לא פַּמְעִי), במעך
     *  בַּמַעַךְ, למענא לַמַעַנָא, כמעהום כַּמַעַהוּם.
     *  בלי שווא כלל — אין כאן צביר אמיתי, ובלי
     *  דגש/פתח מדומה. רק גזע מדויק + כינוי מדויק:
     *  معنى/בمعنى (מענא מַעְנָא), معاني, معاكس,
     *  معاش, معاد, معاصر, معالم, معلش, معين, معلم,
     *  معهد, معرض, معركة, معاملة, معتدل, معج ו־مع
     *  السلامة אינם נכנסים ונשמרים כמקודם.
     *  מחזיר {רגיל, מנוקד}. */
    private static String[] maaForms(String clean) {
        return maaForms(clean, false);
    }

    private static String[] maaForms(String clean,
                                     boolean prefixed) {
        if (clean == null || clean.isEmpty()) return null;
        if (clean.length() > 2
                && (clean.charAt(0) == 'و'
                    || clean.charAt(0) == 'ف')) {
            String[] inner = maaForms(clean.substring(1), true);
            if (inner != null) {
                boolean waw = clean.charAt(0) == 'و';
                String nik = inner[1];
                // דגש־תחילה נופל אחרי תנועת התחילית:
                // וּבַמַעַךְ, וַכַמַעַךְ
                if (nik.length() > 2 && nik.charAt(2) == 'ּ'
                        && (nik.charAt(0) == 'ב'
                            || nik.charAt(0) == 'כ')) {
                    nik = nik.substring(0, 2)
                            + nik.substring(3);
                }
                return new String[]{(waw ? "ו" : "פ") + inner[0],
                    (waw ? (nik.startsWith("ב") ? "וּ" : "וַ")
                            : "פַ") + nik};
            }
        }
        String preP = "", preN = "", body = clean;
        if (clean.length() > 2
                && "بلك".indexOf(clean.charAt(0)) >= 0
                && clean.substring(1).startsWith("مع")) {
            char p = clean.charAt(0);
            preP = p == 'ب' ? "ב" : p == 'ل' ? "ל" : "כ";
            preN = p == 'ب' ? "בַּ" : p == 'ل' ? "לַ" : "כַּ";
            body = clean.substring(1);
        }
        // مع/معا חשופות אינן נתפסות: מע/מען מהמילון,
        // ו־مع السلامة מעאסלאמה נשמר כביטוי אחד;
        // רק עם תחילית (פמען פַמַעַן, במע בַּמַע)
        if (body.equals("مع")
                && (prefixed || !preP.isEmpty())) {
            return new String[]{preP + "מע", preN + "מַע"};
        }
        if (body.equals("معا")
                && (prefixed || !preP.isEmpty())) {
            return new String[]{preP + "מען", preN + "מַעַן"};
        }
        // גזע מצרי ארוך معا + כינוי: מַעָא־ קבוע
        if (body.startsWith("معا")) {
            String sufA = body.substring(3);
            String[][] pronA = {
                {"هما", "הומא", "הוּמָא"},
                {"كما", "כומא", "כוּמָא"},
                {"يا", "יא", "יָא"}, {"ها", "הא", "הָא"},
                {"هم", "הום", "הוּם"}, {"هن", "הון", "הוּן"},
                {"نا", "נא", "נָא"}, {"كم", "כום", "כוּם"},
                {"كن", "כון", "כוּן"},
                {"كوا", "כו", "כוּ"}, {"كو", "כו", "כוּ"},
                {"كي", "כי", "כִי"}, {"ك", "ך", "ךְ"},
                {"ه", "ה", "ה"}, {"ي", "י", "י"},
                {"چ", "צ׳", "צ׳"}, {"ج", "צ׳", "צ׳"}};
            for (String[] pr : pronA) {
                if (!sufA.equals(pr[0])) continue;
                return new String[]{preP + "מעא" + pr[1],
                    preN + "מַעָא" + pr[2]};
            }
            return null;
        }
        if (!body.startsWith("مع")) return null;
        String suf = body.substring(2);
        // כינוי, סיומת רגילה, סיומת מנוקדת על העי״ן
        // של הגזע (מַע בלי תנועה עליה)
        String[][] pron = {
            {"هما", "הומא", "ַהוּמָא"},
            {"كما", "כומא", "ַכוּמָא"},
            {"ها", "הא", "ַהָא"}, {"هم", "הום", "ַהוּם"},
            {"هن", "הון", "ַהוּן"}, {"نا", "נא", "ַנָא"},
            {"كم", "כום", "ַכוּם"}, {"كن", "כון", "ַכוּן"},
            {"كوا", "כו", "ַכוּ"}, {"كو", "כו", "ַכוּ"},
            {"كي", "כי", "ַכִי"}, {"ك", "ך", "ַךְ"},
            {"ه", "ו", "וּ"}, {"و", "ו", "וּ"},
            {"ي", "י", "ִי"}, {"چ", "צ׳", "ִצ׳"}};
        for (String[] pr : pron) {
            if (!suf.equals(pr[0])) continue;
            return new String[]{preP + "מע" + pr[1],
                preN + "מַע" + pr[2]};
        }
        return null;
    }

    private static String maaNikud(String arClean) {
        String[] f = maaForms(arClean);
        return f == null ? null : f[1];
    }

    /** 57.5-translit: غير (ghayr, מלבד/אחר) עם כינוי
     *  נדבק כפי ששרים, ותחילית ו/פ/ב/ל/כ. הגזע
     *  עֵ׳יר־ בצירה (ay כפי ששרים, כמו غيرك
     *  עֵ׳ירַךְ ו־مفيش غيره עֵ׳ירוּ שכבר נכונים):
     *  غيري ע׳ירי עֵ׳ירִי (לא עִ׳ירִי בחיריק מדומה),
     *  غيرى ע׳ירי (לא ע׳ירא), غيركي ע׳ירכי
     *  עֵ׳ירִכִי (לא עִ׳ירַכִי בפתח מדומה), غيركو
     *  ע׳ירכו עֵ׳ירְכּוּ, غيره/غيرو/غيرهو ע׳ירו
     *  עֵ׳ירוּ (לא ע׳ירה/עִ׳ירָה של غيرة קנאה,
     *  ולא ע׳ירהו), غيرها ע׳ירהא עֵ׳ירְהָא (לא
     *  עִ׳ירַהַא), غيرنا ע׳ירנא עֵ׳ירְנָא, غيركم
     *  ע׳ירכום עֵ׳ירְכּוּם, غيركن עֵ׳ירְכּוּן,
     *  غيرهم ע׳ירהום עֵ׳ירְהוּם, غيرهن
     *  עֵ׳ירְהוּן, غيركما/غيرهما עֵ׳ירְכּוּמָא/
     *  עֵ׳ירְהוּמָא (לא ־מַא בפתח מדומה), غيرچ/
     *  غيرج ע׳ירצ׳ עֵ׳ירִצ׳ (לא ע׳ירג׳). غير חשופה
     *  ע׳יר עֵ׳יר, ותחיליות: وغيرك וע׳ירך
     *  וַעֵ׳ירַךְ, فغيرها פע׳ירהא פַעֵ׳ירְהָא (לא
     *  פַּעִ׳ירַהַא בדגש־פתיחה מדומה), بغيرك
     *  בַּעֵ׳ירַךְ, لغيرها לע׳ירהא לַעֵ׳ירְהָא,
     *  كغيرك כַּעֵ׳ירַךְ, وبغيرك וּבַעֵ׳ירַךְ,
     *  ולغيرها וַלַעֵ׳ירְהָא, وكغيرك וַכַעֵ׳ירַךְ,
     *  فبغيرك פַבַעֵ׳ירַךְ, فلغيرها פַלַעֵ׳ירְהָא
     *  (לא פַּלְעִ׳ירַהַא). שווא נח רק בצביר האמיתי
     *  של הרי״ש לפני הא/נא/כום/הום/כון/הון/כו/
     *  כומא/הומא, פתח רק לפני ך, חיריק רק בכינוי
     *  כי/י/צ׳, דגש רק בכ״ף אחרי שווא נח ובתחילית
     *  ב/כ בראש מילה. רק גזע מדויק + כינוי מדויק:
     *  غيرة/غيرة الحبيب (קנאה, ע׳ירה/ע׳ירת),
     *  غيران, الغير/بالغير (ה״א הידיעה), تغير/
     *  يتغير/تغيرت/غيرت (פועל), مغيرة, صغير/صغيره/
     *  صغيرة אינם נכנסים ונשמרים כמקודם.
     *  מחזיר {רגיל, מנוקד}. */
    private static String[] ghayrForms(String clean) {
        if (clean == null || clean.isEmpty()) return null;
        if (clean.length() > 3
                && (clean.charAt(0) == 'و'
                    || clean.charAt(0) == 'ف')) {
            String[] inner = ghayrForms(clean.substring(1));
            if (inner != null) {
                boolean waw = clean.charAt(0) == 'و';
                String nik = inner[1];
                // דגש־תחילה נופל אחרי תנועת התחילית:
                // וּבַעֵ׳ירַךְ, וַכַעֵ׳ירַךְ
                if (nik.length() > 2 && nik.charAt(2) == 'ּ'
                        && (nik.charAt(0) == 'ב'
                            || nik.charAt(0) == 'כ')) {
                    nik = nik.substring(0, 2)
                            + nik.substring(3);
                }
                return new String[]{(waw ? "ו" : "פ") + inner[0],
                    (waw ? (nik.startsWith("ב") ? "וּ" : "וַ")
                            : "פַ") + nik};
            }
        }
        String preP = "", preN = "", body = clean;
        if (clean.length() > 3
                && "بلك".indexOf(clean.charAt(0)) >= 0
                && clean.substring(1).startsWith("غير")) {
            char p = clean.charAt(0);
            preP = p == 'ب' ? "ב" : p == 'ل' ? "ל" : "כ";
            preN = p == 'ب' ? "בַּ" : p == 'ل' ? "לַ" : "כַּ";
            body = clean.substring(1);
        }
        if (!body.startsWith("غير")) return null;
        String suf = body.substring(3);
        // כינוי, סיומת רגילה, סיומת מנוקדת על הרי״ש
        // הסופית של הגזע (עֵ׳יר בלי תנועה עליה)
        String[][] pron = {
            {"هما", "הומא", "ְהוּמָא"},
            {"كما", "כומא", "ְכּוּמָא"},
            {"ها", "הא", "ְהָא"}, {"هم", "הום", "ְהוּם"},
            {"هن", "הון", "ְהוּן"}, {"نا", "נא", "ְנָא"},
            {"كم", "כום", "ְכּוּם"}, {"كن", "כון", "ְכּוּן"},
            {"كوا", "כו", "ְכּוּ"}, {"كو", "כו", "ְכּוּ"},
            {"كي", "כי", "ִכִי"}, {"ك", "ך", "ַךְ"},
            {"هو", "ו", "וּ"}, {"ه", "ו", "וּ"},
            {"و", "ו", "וּ"},
            {"ي", "י", "ִי"}, {"ى", "י", "ִי"},
            {"چ", "צ׳", "ִצ׳"}, {"ج", "צ׳", "ִצ׳"},
            {"", "", ""}};
        for (String[] pr : pron) {
            if (!suf.equals(pr[0])) continue;
            return new String[]{preP + "ע׳יר" + pr[1],
                preN + "עֵ׳יר" + pr[2]};
        }
        return null;
    }

    private static String ghayrNikud(String arClean) {
        String[] f = ghayrForms(arClean);
        return f == null ? null : f[1];
    }

    /** בין/בינאת (bayn/bēn, לבנטיני baynāt־, בין)
     *  עם כינוי נדבק כפי ששרים, ותחילית ו/פ/ב/ל/כ.
     *  הגזע בֵּין־ בצירה (ay כפי ששרים, כמו بيننا
     *  בֵּינְנָא, بيناتنا בֵּינָאתְנָא, بينما
     *  בֵּינַמָא שכבר נכונים): بين בֵּין (לא בִּין
     *  בחיריק מדומה), بيني ביני בֵּינִי, بينك בינך
     *  בֵּינַךְ (לא בִּינְך בשווא מדומה), بينكي
     *  בינכי בֵּינְכִּי, بينه/بينو/بينهو בינו
     *  בֵּינוּ (לא בִּינוּ, ולא בינהו), بينها
     *  בינהא בֵּינְהָא (לא בִּינַהַא בפתח מדומה),
     *  بينكم בֵּינְכּוּם, بينكن בֵּינְכּוּן, بينكو/
     *  بينكوا בֵּינְכּוּ, بينهم בֵּינְהוּם, بينهن
     *  בֵּינְהוּן, بينكما/بينهما בֵּינְכּוּמָא/
     *  בֵּינְהוּמָא (לא ־מַא בפתח מדומה), بينى
     *  ביני (לא בינא), بينچ/بينج בינצ׳ בֵּינִצ׳
     *  (לא בינג׳). אחותה הלבנטינית بينات־:
     *  بينات בינאת בֵּינָאת, بيناتي בֵּינָאתִי,
     *  بيناتك בֵּינָאתַךְ (לא בֵּינָאתְךְ),
     *  بيناتكي בֵּינָאתִכִי, بيناته/بيناتو/بيناتهو
     *  בינאתו בֵּינָאתוּ, بيناتها בֵּינָאתְהָא,
     *  بيناتكم בֵּינָאתְכּוּם (דגש בכ״ף אחרי שווא
     *  נח), بيناتكو בֵּינָאתְכּוּ (לא בִּינָאתַכוּ),
     *  بيناتچ בֵּינָאתִצ׳. ה״א הידיעה על בין חשופה
     *  (פרידה): البين אלבין אַלְבֵּין, بالبين
     *  בלבין בִּלְבֵּין, للبين ללבין לִלְבֵּין,
     *  والبين ולבין וַלְבֵּין. תחיליות: ובينك
     *  ובינך וַבֵּינַךְ, فبينها פבינהא פַבֵּינְהָא
     *  (לא פַּבִינַהַא בדגש־פתיחה מדומה), ببيننا
     *  בביננא בַּבֵּינְנָא, לבينك לַבֵּינַךְ,
     *  كبينك כַּבֵּינַךְ, وببيننا וּבַבֵּינְנָא,
     *  فلبينها פלבינהא פַלַבֵּינְהָא, ובيناتنا
     *  וַבֵּינָאתְנָא, فبيناتك פַבֵּינָאתַךְ
     *  (לא פַּבִינָאתִך). שווא נח רק בצביר האמיתי
     *  לפני הא/נא/כום/הום/כון/הון/כו/כומא/הומא
     *  (ובينكي בֵּינְכִּי), פתח רק לפני ך, חיריק
     *  רק בכינוי י/צ׳ ובגישור بيناتكي, דגש רק
     *  בב״ת הגזע, בכ״ף אחרי שווא נח ובתחילית
     *  ב/כ בראש מילה. רק גזע מדויק + כינוי מדויק:
     *  بينا (يلا بينا בִּינָא), بينما בֵּינַמָא,
     *  بيان, بينة, البينات (ראיות), يبين/تبين/مبين
     *  (פועל), بينوا, بينت, بينان/بينون/بينين
     *  אינם נכנסים ונשמרים כמקודם. מחזיר
     *  {רגיל, מנוקד}. */
    private static String[] baynForms(String clean) {
        if (clean == null || clean.isEmpty()) return null;
        // ה״א הידיעה על בין חשופה בלבד (פרידה)
        String[][] article = {
            {"البين", "אלבין", "אַלְבֵּין"},
            {"والبين", "ולבין", "וַלְבֵּין"},
            {"فالبين", "פלבין", "פַלְבֵּין"},
            {"بالبين", "בלבין", "בִּלְבֵּין"},
            {"للبين", "ללבין", "לִלְבֵּין"},
            {"كالبين", "כלבין", "כַּלְבֵּין"},
            {"وبالبين", "ובלבין", "וּבִלְבֵּין"},
            {"فبالبين", "פבלבין", "פַבִלְבֵּין"},
            {"وللبين", "וללבין", "וַלִלְבֵּין"},
            {"فللبين", "פללבין", "פַלִלְבֵּין"}};
        for (String[] a : article) {
            if (clean.equals(a[0]))
                return new String[]{a[1], a[2]};
        }
        if (clean.length() > 3
                && (clean.charAt(0) == 'و'
                    || clean.charAt(0) == 'ف')) {
            String[] inner = baynForms(clean.substring(1));
            if (inner != null) {
                boolean waw = clean.charAt(0) == 'و';
                String nik = inner[1];
                // תחילית ב/כ פנימית (وببيننا) מול גזע
                // שמתחיל בב״ת (ובينك/وبيناتنا): רק
                // בפנימית ו״ו בשורוק ודגש־תחילה נופל
                // (וּבַבֵּינְנָא, וַכַבֵּינַךְ); דגש
                // ב״ת הגזע נשמר (וַבֵּינַךְ, כמו וביננא)
                boolean innerPrefix = clean.length() > 4
                        && "بك".indexOf(clean.charAt(1)) >= 0
                        && clean.substring(2).startsWith("بين");
                if (innerPrefix && nik.length() > 3
                        && nik.charAt(2) == 'ּ') {
                    nik = nik.substring(0, 2)
                            + nik.substring(3);
                }
                return new String[]{(waw ? "ו" : "פ") + inner[0],
                    (waw ? (innerPrefix
                            && clean.charAt(1) == 'ب'
                            ? "וּ" : "וַ")
                            : "פַ") + nik};
            }
        }
        String preP = "", preN = "", body = clean;
        if (clean.length() > 3
                && "بلك".indexOf(clean.charAt(0)) >= 0
                && (clean.substring(1).startsWith("بينات")
                    || clean.substring(1).startsWith("بين"))) {
            char p = clean.charAt(0);
            preP = p == 'ب' ? "ב" : p == 'ل' ? "ל" : "כ";
            preN = p == 'ب' ? "בַּ" : p == 'ل' ? "לַ" : "כַּ";
            body = clean.substring(1);
        }
        // גזע, רגיל, מנוקד; ביןات לפני בין (ארוך קודם)
        String[][] stems = {
            {"بينات", "בינאת", "בֵּינָאת"},
            {"بين", "בינ", "בֵּינ"}};
        for (String[] st : stems) {
            if (!body.startsWith(st[0])) continue;
            String suf = body.substring(st[0].length());
            boolean at = st[0].equals("بينات");
            // כינוי, סיומת רגילה, סיומת מנוקדת על
            // האות האחרונה של הגזע (בֵּין/בֵּינָאת
            // בלי תנועה עליה)
            String[][] pron = {
                {"هما", "הומא", "ְהוּמָא"},
                {"كما", "כומא", "ְכּוּמָא"},
                {"ها", "הא", "ְהָא"}, {"هم", "הום", "ְהוּם"},
                {"هن", "הון", "ְהוּן"}, {"نا", "נא", "ְנָא"},
                {"كم", "כום", "ְכּוּם"}, {"كن", "כון", "ְכּוּן"},
                {"كوا", "כו", "ְכּוּ"}, {"كو", "כו", "ְכּוּ"},
                {"كي", "כי", at ? "ִכִי" : "ְכִּי"},
                {"ك", "ך", "ַךְ"},
                {"هو", "ו", "וּ"}, {"ه", "ו", "וּ"},
                {"و", "ו", "וּ"},
                {"ي", "י", "ִי"}, {"ى", "י", "ִי"},
                {"چ", "צ׳", "ִצ׳"}, {"ج", "צ׳", "ִצ׳"},
                {"", "", ""}};
            for (String[] pr : pron) {
                if (!suf.equals(pr[0])) continue;
                if (suf.isEmpty()) {
                    return new String[]{preP
                            + (at ? "בינאת" : "בין"),
                        preN + (at ? st[2] : "בֵּין")};
                }
                return new String[]{preP + st[1] + pr[1],
                    preN + st[2] + pr[2]};
            }
        }
        return null;
    }

    private static String baynNikud(String arClean) {
        String[] f = baynForms(arClean);
        return f == null ? null : f[1];
    }

    /** دون/بدون (dūn/bi-dūn, בלי/מלבד) עם כינוי נדבק
     *  כפי ששרים, ותחילית ו/פ/ל/כ. הגזע דוּן־ בשורוק
     *  (כמו بدونك בִּדוּנַךְ שכבר נכון): دون דון דוּן,
     *  دوني דוני דוּנִי, دونى דוני (לא דונא), دونك
     *  דונך דוּנַךְ (לא דוּנְך בשווא מדומה), دونكي
     *  דונכי דוּנִכִי (לא דוּנַכִי בפתח מדומה),
     *  دونه/دونو/دونهو דונו דוּנוּ (לא דונהו),
     *  دونها דונהא דוּנְהָא (לא דוּנַהַא בפתח מדומה),
     *  دوننا דוּנְנָא, دونكم דוּנְכּוּם (דגש בכ״ף
     *  אחרי שווא נח), دونكن דוּנְכּוּן, دونكو/دونكوا
     *  דוּנְכּוּ, دونهم דוּנְהוּם, دونهن דוּנְהוּן,
     *  دونكما/دونهما דוּנְכּוּמָא/דוּנְהוּמָא (לא
     *  ־מַא בפתח מדומה), دونچ/دونج דונצ׳ דוּנִצ׳
     *  (לא דונג׳), دونما דונמא דוּנַמָא. אחותה
     *  بدون־ בחיריק: بدون בידון בִּדוּן, بدوني
     *  בידוני בִּדוּנִי (לא בדוני/בִּדּוְֹנִי),
     *  بدونكي בִּדוּנִכִי (לא בִּידוּנַכִי), بدونها
     *  בִּדוּנְהָא, بدونكن בִּדוּנְכּוּן (לא
     *  בִּדוּנכוּן בלי שווא/דגש בצביר האמיתי),
     *  بدونهما בִּדוּנְהוּמָא, بدونچ בידונצ׳
     *  בִּדוּנִצ׳ (לא בדונצ׳), بدونما בידונמא
     *  בִּדוּנַמָא (לא בדונמא). תחיליות: ودونك
     *  ודונך וַדוּנַךְ, فدونها פדונהא פַדוּנְהָא
     *  (לא פַּדוּנַהַא בדגש־פתיחה מדומה), فدون
     *  פַדוּן (לא פַּדוּן), لدونك לַדוּנַךְ, كدونك
     *  כַּדוּנַךְ, وبدونك ובידונך וּבִדוּנַךְ,
     *  فبدونها פבידונהא פַבִדוּנְהָא, وبدون
     *  וּבִדוּן, لبدونك לבידונך לַבִדוּנַךְ (דגש
     *  הבי״ת נופל אחרי תנועת התחילית), كبدونك
     *  כַּבִדוּנַךְ, ولدونك וַלַדוּנַךְ, وكدونك
     *  וַכַדוּנַךְ, فلدونها פַלַדוּנְהָא (לא
     *  פַּלְדוּנַהַא), فكدونها פַכַדוּנְהָא,
     *  ولبدونك וַלַבִדוּנַךְ, وكبدونك וַכַבִדוּנַךְ,
     *  فلبدونها פַלַבִדוּנְהָא, فكبدونها
     *  פַכַבִדוּנְהָא, וبدوني ובידוני וּבִדוּנִי.
     *  שווא נח רק בצביר האמיתי של הנו״ן לפני הא/נא/
     *  כום/הום/כון/הון/כו/כומא/הומא, פתח רק לפני ך
     *  וב־ما, חיריק רק בכינוי כי/י/צ׳ ובבי״ת של
     *  بدون, דגש רק בכ״ף אחרי שווא נח, בבי״ת של
     *  بدون בראש מילה ובתחילית כ בראש מילה. רק גזע
     *  מדויק + כינוי מדויק: الدون/بالدون (ה״א
     *  הידיעה, אדון/בדון), مدون/مدونة, دونية, دونات/
     *  دوناتس, بدوي/بدوية/بدو (בדואי), بدور, دونكش/
     *  بدونكش (שלילת ـش) אינם נכנסים ונשמרים כמקודם.
     *  מחזיר {רגיל, מנוקד}. */
    private static String[] dunForms(String clean) {
        if (clean == null || clean.isEmpty()) return null;
        if (clean.length() > 3
                && (clean.charAt(0) == 'و'
                    || clean.charAt(0) == 'ف')) {
            String[] inner = dunForms(clean.substring(1));
            if (inner != null) {
                boolean waw = clean.charAt(0) == 'و';
                String nik = inner[1];
                // דגש־תחילה נופל אחרי תנועת התחילית:
                // וּבִדוּנַךְ, וַכַדוּנַךְ, פַבִדוּנְהָא
                if (nik.length() > 2 && nik.charAt(2) == 'ּ'
                        && (nik.charAt(0) == 'ב'
                            || nik.charAt(0) == 'כ')) {
                    nik = nik.substring(0, 2)
                            + nik.substring(3);
                }
                return new String[]{(waw ? "ו" : "פ") + inner[0],
                    (waw ? (nik.startsWith("ב") ? "וּ" : "וַ")
                            : "פַ") + nik};
            }
        }
        String preP = "", preN = "", body = clean;
        if (clean.length() > 3
                && "لك".indexOf(clean.charAt(0)) >= 0
                && (clean.substring(1).startsWith("بدون")
                    || clean.substring(1).startsWith("دون"))) {
            char p = clean.charAt(0);
            preP = p == 'ل' ? "ל" : "כ";
            preN = p == 'ل' ? "לַ" : "כַּ";
            body = clean.substring(1);
        }
        // גזע, רגיל, מנוקד; بدون לפני دون (ארוך קודם).
        // דגש בי״ת של بدون רק בראש מילה, לא אחרי ל/כ
        String[][] stems = {
            {"بدون", "בידונ",
                preP.isEmpty() ? "בִּדוּנ" : "בִדוּנ"},
            {"دون", "דונ", "דוּנ"}};
        for (String[] st : stems) {
            if (!body.startsWith(st[0])) continue;
            String suf = body.substring(st[0].length());
            boolean bi = st[0].equals("بدون");
            // כינוי, סיומת רגילה, סיומת מנוקדת על
            // הנו״ן של הגזע (דוּנ/בִּדוּנ בלי תנועה)
            String[][] pron = {
                {"هما", "הומא", "ְהוּמָא"},
                {"كما", "כומא", "ְכּוּמָא"},
                {"ها", "הא", "ְהָא"}, {"هم", "הום", "ְהוּם"},
                {"هن", "הון", "ְהוּן"}, {"نا", "נא", "ְנָא"},
                {"كم", "כום", "ְכּוּם"}, {"كن", "כון", "ְכּוּן"},
                {"كوا", "כו", "ְכּוּ"}, {"كو", "כו", "ְכּוּ"},
                {"كي", "כי", "ִכִי"}, {"ك", "ך", "ַךְ"},
                {"هو", "ו", "וּ"}, {"ه", "ו", "וּ"},
                {"و", "ו", "וּ"},
                {"ي", "י", "ִי"}, {"ى", "י", "ִי"},
                {"چ", "צ׳", "ִצ׳"}, {"ج", "צ׳", "ִצ׳"},
                {"ما", "מא", "ַמָא"}, {"", "", ""}};
            for (String[] pr : pron) {
                if (!suf.equals(pr[0])) continue;
                if (suf.isEmpty()) {
                    return new String[]{preP
                            + (bi ? "בידון" : "דון"),
                        preN + st[2].substring(0,
                                st[2].length() - 1) + "ן"};
                }
                return new String[]{preP + st[1] + pr[1],
                    preN + st[2] + pr[2]};
            }
        }
        return null;
    }

    private static String dunNikud(String arClean) {
        String[] f = dunForms(arClean);
        return f == null ? null : f[1];
    }

    /** 57.8-translit: قدام (quddām, לפני/מול) עם
     *  כינוי נדבק כפי ששרים, ותחילית ו/פ/ב/ל/כ.
     *  הגזע קוּדָּאמ־ בשורוק ודגש דל״ת אמיתי
     *  (כמו قدامك קוּדָּאמַךְ ו־قدامها
     *  קוּדָּאמְהָא שכבר נכונים): قدام קודאם
     *  קוּדָּאם (לא קוּדָאם בלי דגש), قدامي
     *  קודאמי קוּדָּאמִי (לא קֻדָּאמִי בקובוץ),
     *  قدامكي קודאמכי קוּדָּאמִכִי (לא קדאמכי/
     *  קַדָאמַכִי), قدامه/قدامو/قدامهو קודאמו
     *  קוּדָּאמוּ (לא קדאמו/קדאמהו), قدامنا
     *  קוּדָּאמְנָא (לא קוּדָאמַנַא בפתח מדומה),
     *  قدامكم קוּדָּאמְכּוּם (דגש בכ״ף אחרי שווא
     *  נח), قدامكن/قدامكو/قدامكوا קוּדָּאמְכּוּן/
     *  קוּדָּאמְכּוּ (לא קדאמכו), قدامهم/قدامهن
     *  קוּדָּאמְהוּם/קוּדָּאמְהוּן, قدامكما/
     *  قدامهما קוּדָּאמְכּוּמָא/קוּדָּאמְהוּמָא
     *  (לא ־מַא בפתח מדומה), قدامچ/قدامج
     *  קודאמצ׳ קוּדָּאמִצ׳ (לא קודאמג׳). תחיליות:
     *  وقدامك וקודאמך וַקוּדָּאמַךְ (לא
     *  וַקוּדָאמִך בחיריק וכ״ף לא סופית), فقدام
     *  פַקוּדָּאם (לא פַּקוּדָאם בדגש־פתיחה
     *  מדומה), بقدامك בַּקוּדָּאמַךְ, لقدامك
     *  לַקוּדָּאמַךְ, كقدامك כַּקוּדָּאמַךְ,
     *  وبقدامك ובקודאמך וּבַקוּדָּאמַךְ (דגש
     *  הבי״ת נופל אחרי תנועת התחילית), فبقدامها
     *  פבקודאמהא פַבַקוּדָּאמְהָא, ولقدامك
     *  וַלַקוּדָּאמַךְ (לא וַלְקוּדָאמִך בשווא
     *  מדומה), وكقدامك וַכַקוּדָּאמַךְ, فكقدامها
     *  פַכַקוּדָּאמְהָא. שווא נח רק בצביר האמיתי
     *  של המ״ם לפני הא/נא/כום/הום/כון/הון/כו/
     *  כומא/הומא, פתח רק לפני ך, חיריק רק בכינוי
     *  י/כי/צ׳, דגש רק בדל״ת הגזע, בכ״ף אחרי
     *  שווא נח ובתחילית ב/כ בראש מילה. רק גזע
     *  מדויק + כינוי מדויק: قدامى (קדומים,
     *  קדאמא), القدام/بالقدام (ה״א הידיעה), مقدام/
     *  مقدامك, أقدام/أقدامي/أقدامك/وأقدامك
     *  (רגליים), قدامات, تقدام, قدامية, قدامكش
     *  (שלילת ـش) אינם נכנסים ונשמרים כמקודם.
     *  מחזיר {רגיל, מנוקד}. */
    private static String[] quddamForms(String clean) {
        if (clean == null || clean.isEmpty()) return null;
        if (clean.length() > 4
                && (clean.charAt(0) == 'و'
                    || clean.charAt(0) == 'ف')) {
            String[] inner = quddamForms(clean.substring(1));
            if (inner != null) {
                boolean waw = clean.charAt(0) == 'و';
                String nik = inner[1];
                // דגש־תחילה נופל אחרי תנועת התחילית:
                // וּבַקוּדָּאמַךְ, וַכַקוּדָּאמַךְ,
                // פַבַקוּדָּאמְהָא; דגש דל״ת הגזע
                // נשמר (וַקוּדָּאמַךְ)
                if (nik.length() > 2 && nik.charAt(2) == 'ּ'
                        && (nik.charAt(0) == 'ב'
                            || nik.charAt(0) == 'כ')) {
                    nik = nik.substring(0, 2)
                            + nik.substring(3);
                }
                return new String[]{(waw ? "ו" : "פ") + inner[0],
                    (waw ? (nik.startsWith("ב") ? "וּ" : "וַ")
                            : "פַ") + nik};
            }
        }
        String preP = "", preN = "", body = clean;
        if (clean.length() > 4
                && "بلك".indexOf(clean.charAt(0)) >= 0
                && clean.substring(1).startsWith("قدام")) {
            char p = clean.charAt(0);
            preP = p == 'ب' ? "ב" : p == 'ل' ? "ל" : "כ";
            preN = p == 'ب' ? "בַּ" : p == 'ل' ? "לַ" : "כַּ";
            body = clean.substring(1);
        }
        if (!body.startsWith("قدام")) return null;
        String suf = body.substring(4);
        // כינוי, סיומת רגילה, סיומת מנוקדת על
        // המ״ם של הגזע (קוּדָּאמ בלי תנועה);
        // قدامى אינו כינוי (קדומים) ולכן אין ى
        String[][] pron = {
            {"هما", "הומא", "ְהוּמָא"},
            {"كما", "כומא", "ְכּוּמָא"},
            {"ها", "הא", "ְהָא"}, {"هم", "הום", "ְהוּם"},
            {"هن", "הון", "ְהוּן"}, {"نا", "נא", "ְנָא"},
            {"كم", "כום", "ְכּוּם"}, {"كن", "כון", "ְכּוּן"},
            {"كوا", "כו", "ְכּוּ"}, {"كو", "כו", "ְכּוּ"},
            {"كي", "כי", "ִכִי"}, {"ك", "ך", "ַךְ"},
            {"هو", "ו", "וּ"}, {"ه", "ו", "וּ"},
            {"و", "ו", "וּ"},
            {"ي", "י", "ִי"},
            {"چ", "צ׳", "ִצ׳"}, {"ج", "צ׳", "ִצ׳"},
            {"", "", ""}};
        for (String[] pr : pron) {
            if (!suf.equals(pr[0])) continue;
            if (suf.isEmpty()) {
                return new String[]{preP + "קודאם",
                    preN + "קוּדָּאם"};
            }
            return new String[]{preP + "קודאמ" + pr[1],
                preN + "קוּדָּאמ" + pr[2]};
        }
        return null;
    }

    private static String quddamNikud(String arClean) {
        String[] f = quddamForms(arClean);
        return f == null ? null : f[1];
    }

    /** 57.9-translit: عند (ʿind, אצל/יש ל־) עם
     *  כינוי נדבק כפי ששרים, ותחילית ו/פ/ב/ל/כ.
     *  הגזע עינד־/עִנְד־ בחיריק תחילי אמיתי
     *  (כמו عندي עִנְדִי ו־عندما עִנְדַמָא שכבר
     *  נכונים, וכמו אינך/בידוני בכתיב הרגיל):
     *  عند עינד עִנְד (לא ענד/עַנְד בפתח מדומה),
     *  عندي/عندى עינדי עִנְדִי, عندك עינדך
     *  עִנְדַךְ (לא עַנְדַךְ), عندكي/عندكי עינדכי
     *  עִנְדִכִי (לא עַנְדְּכִּי בשווא ודגש
     *  מדומים), عنده/عندو/عندهو עינדו עִנְדוּ
     *  (לא ענדהו), عندها עינדהא עִנְדְהָא,
     *  عندنا עינדנא עִנְדְנָא, عندكم עינדכום
     *  עִנְדְכּוּם (דגש בכ״ף אחרי שווא נח),
     *  عندكن/عندكو/عندكوا עִנְדְכּוּן/עִנְדְכּוּ,
     *  عندهم/عندهن עִנְדְהוּם/עִנְדְהוּן,
     *  عندكما/عندهما עִנְדְכּוּמָא/עִנְדְהוּמָא
     *  (לא ־מַא בפתח מדומה), عندچ/عندج עינדצ׳
     *  עִנְדִצ׳ (לא עַנְדְּץ׳). תחיליות: وعندك
     *  ועינדך וַעִנְדַךְ, فعندكي פַעִנְדִכִי (לא
     *  פַּעְנְדְּכִּי בדגש־פתיחה ושווא מדומים),
     *  بعندك בַּעִנְדַךְ, لعندك לַעִנְדַךְ, كعندك
     *  כַּעִנְדַךְ, وبعندك ובעינדך וּבַעִנְדַךְ
     *  (דגש הבי״ת נופל אחרי תנועת התחילית),
     *  فبعندها פַבַעִנְדְהָא, ولعندك וַלַעִנְדַךְ
     *  (לא וַלְעַנְדַךְ בשווא מדומה), وكعندك
     *  וַכַעִנְדַךְ, وبعندكي וּבַעִנְדִכִי. שווא
     *  נח רק בצביר האמיתי של הדל״ת לפני הא/נא/
     *  כום/הום/כון/הון/כו/כומא/הומא, פתח רק
     *  לפני ך, חיריק רק בגזע ובכינוי י/כי/צ׳,
     *  דגש רק בכ״ף אחרי שווא נח ובתחילית ב/כ
     *  בראש מילה. רק גזע מדויק + כינוי מדויק:
     *  عندليب (זמיר), عندئذ, عناد/عنيد, معاند,
     *  عندما/وعندما (כאשר, ענדמא עִנְדַמָא),
     *  عندكش/عنديش/عندوش (שלילת ـش), معند,
     *  عندات אינם נכנסים ונשמרים
     *  כמקודם. מחזיר {רגיל, מנוקד}. */
    private static String[] indForms(String clean) {
        if (clean == null || clean.isEmpty()) return null;
        if (clean.length() > 3
                && (clean.charAt(0) == 'و'
                    || clean.charAt(0) == 'ف')) {
            String[] inner = indForms(clean.substring(1));
            if (inner != null) {
                boolean waw = clean.charAt(0) == 'و';
                String nik = inner[1];
                // דגש־תחילה נופל אחרי תנועת התחילית:
                // וּבַעִנְדַךְ, וַכַעִנְדַךְ,
                // פַבַעִנְדְהָא
                if (nik.length() > 2 && nik.charAt(2) == 'ּ'
                        && (nik.charAt(0) == 'ב'
                            || nik.charAt(0) == 'כ')) {
                    nik = nik.substring(0, 2)
                            + nik.substring(3);
                }
                return new String[]{(waw ? "ו" : "פ") + inner[0],
                    (waw ? (nik.startsWith("ב") ? "וּ" : "וַ")
                            : "פַ") + nik};
            }
        }
        String preP = "", preN = "", body = clean;
        if (clean.length() > 3
                && "بلك".indexOf(clean.charAt(0)) >= 0
                && clean.substring(1).startsWith("عند")) {
            char p = clean.charAt(0);
            preP = p == 'ب' ? "ב" : p == 'ل' ? "ל" : "כ";
            preN = p == 'ب' ? "בַּ" : p == 'ل' ? "לַ" : "כַּ";
            body = clean.substring(1);
        }
        if (!body.startsWith("عند")) return null;
        String suf = body.substring(3);
        // כינוי, סיומת רגילה, סיומת מנוקדת על
        // הדל״ת של הגזע (עִנְד בלי תנועה);
        // ما אינו כינוי (عندما כאשר) ולכן אין ما
        String[][] pron = {
            {"هما", "הומא", "ְהוּמָא"},
            {"كما", "כומא", "ְכּוּמָא"},
            {"ها", "הא", "ְהָא"}, {"هم", "הום", "ְהוּם"},
            {"هن", "הון", "ְהוּן"}, {"نا", "נא", "ְנָא"},
            {"كم", "כום", "ְכּוּם"}, {"كن", "כון", "ְכּוּן"},
            {"كوا", "כו", "ְכּוּ"}, {"كو", "כו", "ְכּוּ"},
            {"كي", "כי", "ִכִי"}, {"كי", "כי", "ִכִי"},
            {"ك", "ך", "ַךְ"},
            {"هو", "ו", "וּ"}, {"ه", "ו", "וּ"},
            {"و", "ו", "וּ"},
            {"ي", "י", "ִי"}, {"ى", "י", "ִי"},
            {"چ", "צ׳", "ִצ׳"}, {"ج", "צ׳", "ִצ׳"},
            {"", "", ""}};
        for (String[] pr : pron) {
            if (!suf.equals(pr[0])) continue;
            if (suf.isEmpty()) {
                return new String[]{preP + "עינד",
                    preN + "עִנְד"};
            }
            return new String[]{preP + "עינד" + pr[1],
                preN + "עִנְד" + pr[2]};
        }
        return null;
    }

    private static String indNikud(String arClean) {
        String[] f = indForms(arClean);
        return f == null ? null : f[1];
    }

    /** تحت (taḥt, מתחת) עם כינוי נדבק כפי ששרים,
     *  ותחילית ו/ב/ל/כ וכפולות ו/פ+ב/ל/כ.
     *  הגזע תַּחְתְּ־: שווא נח אמיתי בחי״ת,
     *  תנועת הכינוי על התי״ו האחרונה (כמו
     *  عندك עִנְדַךְ ו־جنبك גַ׳נְבַּךְ שכבר
     *  נכונים): تحت תחת תַּחְת, تحتي/تحتى תחתי
     *  תַּחְתִּי (לא תַחְתִי בלי דגש־פתיחה),
     *  تحتك תחתך תַּחְתַּךְ (לא תַּחְתְּך בשווא
     *  מדומה ובלי פתח), تحتكي/تحتكי תחתכי
     *  תַּחְתִּכִי (לא תַּחְתְּכִּי בשווא ודגש־כ״ף
     *  מדומים), تحته/تحتو/تحتهو תחתו תַּחְתּוּ
     *  (לא תחתהו), تحتها תחתהא תַּחְתְּהָא (לא
     *  ־הַא בפתח מדומה), تحتنا תחתנא תַּחְתְּנָא
     *  (לא תחתינא תַחְתִינָא בי״וד וחיריק
     *  מדומים), تحتكم תַּחְתְּכּוּם (דגש בכ״ף
     *  אחרי שווא נח), تحتكن/تحتكو/تحتكوا
     *  תַּחְתְּכּוּן/תַּחְתְּכּוּ, تحتهم/تحتهن
     *  תַּחְתְּהוּם/תַּחְתְּהוּן, تحتكما/تحتهما
     *  תַּחְתְּכּוּמָא/תַּחְתְּהוּמָא (לא ־מַא
     *  בפתח מדומה), تحتچ/تحتج תחתצ׳ תַּחְתִּצ׳
     *  (לא תחתג׳). תחיליות: وتحتك ותחתך
     *  וַתַחְתַּךְ (דגש־פתיחה נופל אחרי תנועת
     *  התחילית), بتحتك בַּתַחְתַּךְ (לא
     *  בַּתְחְתְּך בשווא מדומה), لتحتك
     *  לַתַחְתַּךְ, كتحتك כַּתַחְתַּךְ,
     *  وبتحتك וּבַתַחְתַּךְ, فبتحتها
     *  פַבַתַחְתְּהָא, ولتحتك וַלַתַחְתַּךְ
     *  (לא וַלַתְחְתְּך), وكتحتك וַכַתַחְתַּךְ,
     *  وبتحتكي וּבַתַחְתִּכִי. פ בודדת אינה
     *  נכנסת: فتحت/فتحتي/فتحتك הם פועל فتح
     *  (פתחתי/פתחתי אותך) ונשמרים כמקודם, ורק
     *  פב/פל/פק+تحت נכנסים. שווא נח רק בצביר
     *  האמיתי של החי״ת ושל התי״ו לפני הא/נא/
     *  כום/הום/כון/הון/כו/כומא/הומא, פתח רק
     *  לפני ך, חיריק רק בכינוי י/כי/צ׳, דגש
     *  רק בתי״ו הגזע אחרי שווא נח, בכ״ף אחרי
     *  שווא נח ובתחילית ב/כ בראש מילה. רק גזע
     *  מדויק + כינוי מדויק: تحتاني/تحتانية
     *  (תחתון), تحتية, التحت, تحتاج/تحتاجي
     *  (צריך), تحتار, تحتفل, تحتوي, تحتضن,
     *  تحتكش/تحتيش (שלילת ـش), تحتات, تحتما,
     *  متحت אינם נכנסים ונשמרים כמקודם.
     *  מחזיר {רגיל, מנוקד}. */
    private static String[] tahtForms(String clean) {
        if (clean == null || clean.isEmpty()) return null;
        if (clean.length() > 4
                && (clean.charAt(0) == 'و'
                    || (clean.charAt(0) == 'ف'
                        && clean.length() > 5
                        && "بلك".indexOf(clean.charAt(1)) >= 0
                        && clean.substring(2)
                            .startsWith("تحت")))) {
            String[] inner = tahtForms(clean.substring(1));
            if (inner != null) {
                boolean waw = clean.charAt(0) == 'و';
                String nik = inner[1];
                // דגש־תחילה נופל אחרי תנועת התחילית:
                // וַתַחְתַּךְ, וּבַתַחְתַּךְ,
                // וַכַתַחְתַּךְ, פַבַתַחְתְּהָא
                if (nik.length() > 2 && nik.charAt(2) == 'ּ'
                        && (nik.charAt(0) == 'ב'
                            || nik.charAt(0) == 'כ'
                            || nik.charAt(0) == 'ת')) {
                    nik = nik.substring(0, 2)
                            + nik.substring(3);
                }
                return new String[]{(waw ? "ו" : "פ") + inner[0],
                    (waw ? (nik.startsWith("ב") ? "וּ" : "וַ")
                            : "פַ") + nik};
            }
        }
        String preP = "", preN = "", body = clean;
        if (clean.length() > 3
                && "بلك".indexOf(clean.charAt(0)) >= 0
                && clean.substring(1).startsWith("تحت")) {
            char p = clean.charAt(0);
            preP = p == 'ب' ? "ב" : p == 'ل' ? "ל" : "כ";
            preN = p == 'ب' ? "בַּ" : p == 'ل' ? "לַ" : "כַּ";
            body = clean.substring(1);
        }
        if (!body.startsWith("تحت")) return null;
        String suf = body.substring(3);
        // כינוי, סיומת רגילה, סיומת מנוקדת על
        // התי״ו האחרונה של הגזע (תַּחְת בלי
        // תנועה); ما אינו כינוי ולכן אין ما
        String[][] pron = {
            {"هما", "הומא", "ְּהוּמָא"},
            {"كما", "כומא", "ְּכּוּמָא"},
            {"ها", "הא", "ְּהָא"}, {"هم", "הום", "ְּהוּם"},
            {"هن", "הון", "ְּהוּן"}, {"نا", "נא", "ְּנָא"},
            {"كم", "כום", "ְּכּוּם"}, {"كن", "כון", "ְּכּוּן"},
            {"كوا", "כו", "ְּכּוּ"}, {"كو", "כו", "ְּכּוּ"},
            {"كي", "כי", "ִּכִי"}, {"كי", "כי", "ִּכִי"},
            {"ك", "ך", "ַּךְ"},
            {"هو", "ו", "ּוּ"}, {"ه", "ו", "ּוּ"},
            {"و", "ו", "ּוּ"},
            {"ي", "י", "ִּי"}, {"ى", "י", "ִּי"},
            {"چ", "צ׳", "ִּצ׳"}, {"ج", "צ׳", "ִּצ׳"},
            {"", "", ""}};
        for (String[] pr : pron) {
            if (!suf.equals(pr[0])) continue;
            if (suf.isEmpty()) {
                return new String[]{preP + "תחת",
                    preN + (preP.isEmpty()
                        ? "תַּחְת" : "תַחְת")};
            }
            return new String[]{preP + "תחת" + pr[1],
                preN + (preP.isEmpty()
                    ? "תַּחְת" : "תַחְת") + pr[2]};
        }
        return null;
    }

    private static String tahtNikud(String arClean) {
        String[] f = tahtForms(arClean);
        return f == null ? null : f[1];
    }

    /** فوق (fawq/fōq, מעל) עם כינוי נדבק כפי
     *  ששרים, ותחילית ו/פ/ב/ל/כ וכפולות
     *  ו/פ+ב/ל/כ. הגזע פוּק־ בשורוק (כמו
     *  فوق النخل פוּק אנח׳ל שכבר נכון):
     *  فوق פוק פוּק, فوقي/فوقى פוקי פוּקִי
     *  (לא פוֹקִי בחולם מדומה ולא פוקא),
     *  فوقك פוקך פוּקַךְ (לא פוּקְך בשווא
     *  מדומה ובלי פתח), فوقكي/فوقكי פוקכי
     *  פוּקִכִי (לא פוּקַכִי בפתח מדומה),
     *  فوقه/فوقو/فوقهو פוקו פוּקוּ (לא
     *  פוקהו), فوقها פוקהא פוּקְהָא (לא
     *  ־ַהַא בפתח מדומה), فوقنا פוּקְנָא,
     *  فوقكم פוּקְכּוּם (דגש בכ״ף אחרי שווא
     *  נח), فوقكن/فوقكو/فوقكوا פוּקְכּוּן/
     *  פוּקְכּוּ, فوقهم/فوقهن פוּקְהוּם/
     *  פוּקְהוּן, فوقكما/فوقهما פוּקְכּוּמָא/
     *  פוּקְהוּמָא (לא ־מַא בפתח מדומה),
     *  فوقچ/فوقج פוקצ׳ פוּקִצ׳ (לא פוּקְצ׳
     *  בשווא מדומה ולא פוקג׳). תחיליות:
     *  وفوقك ופוקך וַפוּקַךְ, ففوقك
     *  פַפוּקַךְ (לא פַּפוּקְך בדגש מדומה),
     *  بفوقك בַּפוּקַךְ, لفوقك לַפוּקַךְ,
     *  كفوقك כַּפוּקַךְ, وبفوقك וּבַפוּקַךְ
     *  (לא וַבַפוּקְך), فبفوقها פַבַפוּקְהָא
     *  (לא פַּבְפוּקַהַא בשווא ודגש מדומים),
     *  ولفوقك וַלַפוּקַךְ, وكفوقك וַכַפוּקַךְ,
     *  وبفوقكي וּבַפוּקִכִי, فكفوقها
     *  פַכַפוּקְהָא. שווא נח רק בצביר האמיתי
     *  של הקו״ף לפני הא/נא/כום/הום/כון/
     *  הון/כו/כומא/הומא, פתח רק לפני ך,
     *  חיריק רק בכינוי י/כי/צ׳, דגש רק בכ״ף
     *  אחרי שווא נח ובתחילית ב/כ בראש מילה,
     *  בלי דגש מדומה בפ״א. רק גזע מדויק
     *  + כינוי מדויק: فوقا, فوقاني/فوقانية
     *  (עליון), فوقية, الفوق, فوقكش/فوقيش
     *  (שלילת ـش), فوقات, فوقما, مفوق,
     *  تفوق/تفوقي (עליונות), يفوق/يفوقك
     *  (עולה על), أفوق, فوقان אינם נכנסים
     *  ונשמרים כמקודם. מחזיר {רגיל, מנוקד}. */
    private static String[] fawqForms(String clean) {
        if (clean == null || clean.isEmpty()) return null;
        if (clean.length() > 3
                && (clean.charAt(0) == 'و'
                    || clean.charAt(0) == 'ف')) {
            String[] inner = fawqForms(clean.substring(1));
            if (inner != null) {
                boolean waw = clean.charAt(0) == 'و';
                String nik = inner[1];
                // דגש־תחילה נופל אחרי תנועת התחילית:
                // וּבַפוּקַךְ, וַכַפוּקַךְ,
                // פַבַפוּקְהָא (דגש בתחילית ב/כ)
                if (nik.length() > 2
                        && nik.charAt(2) == 'ּ'
                        && (nik.charAt(0) == 'ב'
                            || nik.charAt(0) == 'כ')) {
                    nik = nik.substring(0, 2)
                            + nik.substring(3);
                }
                return new String[]{(waw ? "ו" : "פ") + inner[0],
                    (waw ? (nik.startsWith("ב") ? "וּ" : "וַ")
                            : "פַ") + nik};
            }
        }
        String preP = "", preN = "", body = clean;
        if (clean.length() > 3
                && "بلك".indexOf(clean.charAt(0)) >= 0
                && clean.substring(1).startsWith("فوق")) {
            char p = clean.charAt(0);
            preP = p == 'ب' ? "ב" : p == 'ل' ? "ל" : "כ";
            preN = p == 'ب' ? "בַּ" : p == 'ل' ? "לַ" : "כַּ";
            body = clean.substring(1);
        }
        if (!body.startsWith("فوق")) return null;
        String suf = body.substring(3);
        // כינוי, סיומת רגילה, סיומת מנוקדת על
        // הקו״ף של הגזע (פוּק בלי תנועה);
        // ما אינו כינוי ולכן אין ما
        String[][] pron = {
            {"هما", "הומא", "ְהוּמָא"},
            {"كما", "כומא", "ְכּוּמָא"},
            {"ها", "הא", "ְהָא"}, {"هم", "הום", "ְהוּם"},
            {"هن", "הון", "ְהוּן"}, {"نا", "נא", "ְנָא"},
            {"كم", "כום", "ְכּוּם"}, {"كن", "כון", "ְכּוּן"},
            {"كوا", "כו", "ְכּוּ"}, {"كو", "כו", "ְכּוּ"},
            {"كي", "כי", "ִכִי"}, {"كי", "כי", "ִכִי"},
            {"ك", "ך", "ַךְ"},
            {"هو", "ו", "וּ"}, {"ه", "ו", "וּ"},
            {"و", "ו", "וּ"},
            {"ي", "י", "ִי"}, {"ى", "י", "ִי"},
            {"چ", "צ׳", "ִצ׳"}, {"ج", "צ׳", "ִצ׳"},
            {"", "", ""}};
        for (String[] pr : pron) {
            if (!suf.equals(pr[0])) continue;
            if (suf.isEmpty()) {
                return new String[]{preP + "פוק",
                    preN + "פוּק"};
            }
            return new String[]{preP + "פוק" + pr[1],
                preN + "פוּק" + pr[2]};
        }
        return null;
    }

    private static String fawqNikud(String arClean) {
        String[] f = fawqForms(arClean);
        return f == null ? null : f[1];
    }

    /** 58.2-translit: جنب (janb, ליד/בצד) עם כינוי
     *  נדבק כפי ששרים, ותחילית ו/פ/ב/ל/כ וכפולות
     *  ו/פ+ב/ל/כ. הגזע ג׳נב־/גַ׳נְב־ כמו جنبي
     *  גַ׳נְבִּי ו־جنبك גַ׳נְבַּךְ שכבר נכונים:
     *  جنب ג׳נב גַ׳נְב (לא גַּ׳נְב בדגש־גימ״ל
     *  מדומה), جنبي/جنبى ג׳נבי גַ׳נְבִּי,
     *  جنبك ג׳נבך גַ׳נְבַּךְ, جنبكي/جنبكי ג׳נבכי
     *  גַ׳נְבִּכִי (לא גַּ׳נְבְּכִּי בשווא ודגש־כ״ף
     *  מדומים), جنبه/جنبو/جنبهו ג׳נבו גַ׳נְבּוּ
     *  (לא ג׳נבהו ולא גַּ׳נְבוּ), جنبها ג׳נבהא
     *  גַ׳נְבְּהָא, جنبنا גַ׳נְבְּנָא, جنبكم
     *  גַ׳נְבְּכּוּם (דגש בכ״ף אחרי שווא נח),
     *  جنبكن/جنبكو/جنبكوا גַ׳נְבְּכּוּן/גַ׳נְבְּכּוּ,
     *  جنبهم/جنبهن גַ׳נְבְּהוּם/גַ׳נְבְּהוּן,
     *  جنبكما/جنبهما גַ׳נְבְּכּוּמָא/גַ׳נְבְּהוּמָא
     *  (לא ־מַא בפתח מדומה), جنبچ/جنبج ג׳נבצ׳
     *  גַ׳נְבִּצ׳ (לא ג׳נבג׳ ולא גַּ׳נְבְּצ׳).
     *  תחיליות: וג׳נבך וַגַ׳נְבַּךְ, פג׳נבך
     *  פַגַ׳נְבַּךְ, בג׳נב בַּגַ׳נְב (לא בַּגְ׳נְב
     *  בשווא מדומה), לג׳נבהא לַגַ׳נְבְּהָא,
     *  כג׳נבך כַּגַ׳נְבַּךְ, ובג׳נבך וּבַגַ׳נְבַּךְ,
     *  פבג׳נבהא פַבַגַ׳נְבְּהָא (לא פַבַּגַ׳ בדגש
     *  מדומה), ולג׳נבך וַלַגַ׳נְבַּךְ (לא וַלְגַ׳
     *  בשווא מדומה), וכג׳נבך וַכַגַ׳נְבַּךְ,
     *  ובג׳נבכי וּבַגַ׳נְבִּכִי, פכג׳נבהא
     *  פַכַגַ׳נְבְּהָא. שווא נח רק בצביר האמיתי
     *  של הנו״ן ובבי״ת לפני הא/נא/כום/הום/כון/
     *  הון/כו/כומא/הומא, פתח רק בגזע ולפני ך,
     *  חיריק רק בכינוי י/כי/צ׳, דגש אמיתי בבי״ת
     *  אחרי שווא נח (כמו גַ׳נְבִּי ופוּקְכּוּם),
     *  בכ״ף אחרי שווא נח ובתחילית ב/כ בראש מילה,
     *  בלי דגש מדומה בגימ״ל. רק גזע מדויק
     *  + כינוי מדויק: الجنوب/جنوبي/جنوب (דרום),
     *  جنبات, أجنبي/أجنبية (זר), الجنب, جنبا,
     *  جنبان, جنبية, جنبكش/جنبيش (שלילת ـش),
     *  تجنب/يجتنب/اجتنب/مجتنب (פועל), جنبما,
     *  جنبوه אינם נכנסים ונשמרים כמקודם.
     *  מחזיר {רגיל, מנוקד}. */
    private static String[] janbForms(String clean) {
        if (clean == null || clean.isEmpty()) return null;
        if (clean.length() > 3
                && (clean.charAt(0) == 'و'
                    || clean.charAt(0) == 'ف')) {
            String[] inner = janbForms(clean.substring(1));
            if (inner != null) {
                boolean waw = clean.charAt(0) == 'و';
                String nik = inner[1];
                // דגש־תחילה נופל אחרי תנועת התחילית:
                // וּבַגַ׳נְבַּךְ, וַכַגַ׳נְבַּךְ,
                // פַבַגַ׳נְבְּהָא (דגש בתחילית ב/כ)
                if (nik.length() > 2
                        && nik.charAt(2) == 'ּ'
                        && (nik.charAt(0) == 'ב'
                            || nik.charAt(0) == 'כ')) {
                    nik = nik.substring(0, 2)
                            + nik.substring(3);
                }
                return new String[]{(waw ? "ו" : "פ") + inner[0],
                    (waw ? (nik.startsWith("ב") ? "וּ" : "וַ")
                            : "פַ") + nik};
            }
        }
        String preP = "", preN = "", body = clean;
        if (clean.length() > 3
                && "بلك".indexOf(clean.charAt(0)) >= 0
                && clean.substring(1).startsWith("جنب")) {
            char p = clean.charAt(0);
            preP = p == 'ب' ? "ב" : p == 'ل' ? "ל" : "כ";
            preN = p == 'ب' ? "בַּ" : p == 'ل' ? "לַ" : "כַּ";
            body = clean.substring(1);
        }
        if (!body.startsWith("جنب")) return null;
        String suf = body.substring(3);
        // כינוי, סיומת רגילה, סיומת מנוקדת על
        // הבי״ת של הגזע (גַ׳נְב בלי תנועה, הדגש
        // האמיתי אחרי תנועת הכינוי: גַ׳נְבִּי,
        // גַ׳נְבַּךְ, גַ׳נְבְּהָא); ما אינו כינוי
        // ולכן אין ما
        String[][] pron = {
            {"هما", "הומא", "ְּהוּמָא"},
            {"كما", "כומא", "ְּכּוּמָא"},
            {"ها", "הא", "ְּהָא"}, {"هم", "הום", "ְּהוּם"},
            {"هن", "הון", "ְּהוּן"}, {"نا", "נא", "ְּנָא"},
            {"كم", "כום", "ְּכּוּם"}, {"كن", "כון", "ְּכּוּן"},
            {"كوا", "כו", "ְּכּוּ"}, {"كو", "כו", "ְּכּוּ"},
            {"كي", "כי", "ִּכִי"}, {"كי", "כי", "ִּכִי"},
            {"ك", "ך", "ַּךְ"},
            {"هو", "ו", "ּוּ"}, {"ه", "ו", "ּוּ"},
            {"و", "ו", "ּוּ"},
            {"ي", "י", "ִּי"}, {"ى", "י", "ִּי"},
            {"چ", "צ׳", "ִּצ׳"}, {"ج", "צ׳", "ִּצ׳"},
            {"", "", ""}};
        for (String[] pr : pron) {
            if (!suf.equals(pr[0])) continue;
            if (suf.isEmpty()) {
                return new String[]{preP + "ג׳נב",
                    preN + "גַ׳נְב"};
            }
            return new String[]{preP + "ג׳נב" + pr[1],
                preN + "גַ׳נְב" + pr[2]};
        }
        return null;
    }

    private static String janbNikud(String arClean) {
        String[] f = janbForms(arClean);
        return f == null ? null : f[1];
    }

    /** 58.3-translit: ضد (ḍidd, נגד) עם כינוי נדבק
     *  כפי ששרים, ותחילית ו/פ/ב/ל/כ וכפולות
     *  ו/פ+ב/ל/כ. ض=ד. הגזע דיד־/דִדּ־ בחיריק
     *  ודגש־כפל אמיתי בדל״ת השנייה (כמו حبك
     *  חוּבַּךְ, حبها חוּבַּהָא, كلها כֻּלַּהָא
     *  וכמו عندك עִנְדַךְ בכתיב הרגיל):
     *  ضدي/ضدى דידי דִדִּי (לא דדי דַּדִי בפתח
     *  מדומה ולא דדא), ضدك דידך דִדַּךְ (לא דדך
     *  דַּדְך בשווא מדומה ובלי פתח), ضدكي/ضدكי
     *  דידכי דִדִּכִי (לא דַּדְכִּי בשווא ודגש־כ״ף
     *  מדומים), ضده/ضدو/ضدهو דידו דִדּוּ (לא
     *  דדהו), ضدها דידהא דִדַּהָא (פתח אמיתי
     *  לפני הא כמו חוּבַּהָא, לא דַּדְהַא),
     *  ضدنا דידנא דִדְּנָא, ضدكم דידכום
     *  דִדְּכּוּם (דגש בכ״ף אחרי שווא נח),
     *  ضدكن/ضدكو/ضدكوا דִדְּכּוּן/דִדְּכּוּ,
     *  ضدهم/ضدهن דִדְּהוּם/דִדְּהוּן,
     *  ضدكما/ضدهما דִדְּכּוּמָא/דִדְּהוּמָא (לא
     *  ־מַא בפתח מדומה), ضدچ/ضدج דידצ׳ דִדִּצ׳
     *  (לא דדג׳). תחיליות: وضدك ודידך
     *  וַדִדַּךְ, فضدك פַדִדַּךְ (לא פַּדְדְּך
     *  בדגש־פתיחה ושווא מדומים), بضدك בַּדִדַּךְ,
     *  لضدها לַדִדַּהָא, كضدك כַּדִדַּךְ,
     *  وبضدك וּבַדִדַּךְ (דגש הבי״ת נופל אחרי
     *  תנועת התחילית), فبضدها פַבַדִדַּהָא,
     *  ولضدك וַלַדִדַּךְ, وكضدك וַכַדִדַּךְ,
     *  وبضدكي וּבַדִדִּכִי, فكضدها פַכַדִדַּהָא.
     *  שווא נח רק בצביר האמיתי של הדל״ת לפני
     *  נא/כום/הום/כון/הון/כו/כומא/הומא, פתח
     *  רק לפני ך ולפני הא, חיריק רק בגזע
     *  ובכינוי י/כי/צ׳, דגש רק בדל״ת הכפולה,
     *  בכ״ף אחרי שווא נח ובתחילית ב/כ בראש
     *  מילה. רק גזע מדויק + כינוי מדויק:
     *  ضد חשופה (דד דַּד), الضد, بالضد, أضداد/
     *  اضداد, مضاد/مضادة, يضد/يضدك/تضد (פועל),
     *  ضدكش/ضديش (שלילת ـش), ضدية, ضدات,
     *  ضدما, ضدوه, ضدا, ضدان אינם נכנסים
     *  ונשמרים כמקודם. מחזיר {רגיל, מנוקד}. */
    private static String[] diddForms(String clean) {
        if (clean == null || clean.isEmpty()) return null;
        if (clean.length() > 3
                && (clean.charAt(0) == 'و'
                    || clean.charAt(0) == 'ف')) {
            String[] inner = diddForms(clean.substring(1));
            if (inner != null) {
                boolean waw = clean.charAt(0) == 'و';
                String nik = inner[1];
                // דגש־תחילה נופל אחרי תנועת התחילית:
                // וּבַדִדַּךְ, וַכַדִדַּךְ,
                // פַבַדִדַּהָא (דגש בתחילית ב/כ)
                if (nik.length() > 2
                        && nik.charAt(2) == 'ּ'
                        && (nik.charAt(0) == 'ב'
                            || nik.charAt(0) == 'כ')) {
                    nik = nik.substring(0, 2)
                            + nik.substring(3);
                }
                return new String[]{(waw ? "ו" : "פ") + inner[0],
                    (waw ? (nik.startsWith("ב") ? "וּ" : "וַ")
                            : "פַ") + nik};
            }
        }
        String preP = "", preN = "", body = clean;
        if (clean.length() > 2
                && "بلك".indexOf(clean.charAt(0)) >= 0
                && clean.substring(1).startsWith("ضد")) {
            char p = clean.charAt(0);
            preP = p == 'ب' ? "ב" : p == 'ل' ? "ל" : "כ";
            preN = p == 'ب' ? "בַּ" : p == 'ل' ? "לַ" : "כַּ";
            body = clean.substring(1);
        }
        if (!body.startsWith("ضد")) return null;
        String suf = body.substring(2);
        // כינוי, סיומת רגילה, סיומת מנוקדת על
        // הדל״ת השנייה של הגזע (דִד בלי תנועה,
        // הדגש האמיתי אחרי תנועת הכינוי: דִדִּי,
        // דִדַּךְ, דִדְּנָא); ما אינו כינוי ולכן
        // אין ما, ואין סיומת ריקה: ضد חשופה
        // נשמרת כמקודם
        String[][] pron = {
            {"هما", "הומא", "ְּהוּמָא"},
            {"كما", "כומא", "ְּכּוּמָא"},
            {"ها", "הא", "ַּהָא"}, {"هم", "הום", "ְּהוּם"},
            {"هن", "הון", "ְּהוּן"}, {"نا", "נא", "ְּנָא"},
            {"كم", "כום", "ְּכּוּם"}, {"كن", "כון", "ְּכּוּן"},
            {"كوا", "כו", "ְּכּוּ"}, {"كو", "כו", "ְּכּוּ"},
            {"كي", "כי", "ִּכִי"}, {"كי", "כי", "ִּכִי"},
            {"ك", "ך", "ַּךְ"},
            {"هو", "ו", "ּוּ"}, {"ه", "ו", "ּוּ"},
            {"و", "ו", "ּוּ"},
            {"ي", "י", "ִּי"}, {"ى", "י", "ִּי"},
            {"چ", "צ׳", "ִּצ׳"}, {"ج", "צ׳", "ִּצ׳"}};
        for (String[] pr : pron) {
            if (!suf.equals(pr[0])) continue;
            return new String[]{preP + "דיד" + pr[1],
                preN + "דִד" + pr[2]};
        }
        return null;
    }

    private static String diddNikud(String arClean) {
        String[] f = diddForms(arClean);
        return f == null ? null : f[1];
    }

    /** 58.4-translit: ورا (warā, מאחורי/אחרי) עם
     *  כינוי נדבק כפי ששרים, ותחילית ו/פ/ב/ל/כ
     *  וכפולות ו/פ+ב/ל/כ. הגזע ורא־/וַרָא־ כמו
     *  معاك מַעָאךְ ו־معاها מַעָאהָא שכבר נכונים,
     *  וכמו ورايا וַרָאיָא ו־وراك וַרָאךְ שכבר
     *  נכונים: ورا ורא וַרָא (לא וַרַא בפתח מדומה
     *  ברי״ש), ورايا וראיא וַרָאיָא, وراي וראי
     *  וַרָאי, وراك וראך וַרָאךְ, وراكي/وراكי
     *  וראכי וַרָאכִי, وراه וראה וַרָאה (כמו
     *  أبوه אבוה), وراهو וראהו וַרָאהוּ, وراو
     *  וראו וַרָאוּ, وراها וראהא וַרָאהָא (לא
     *  וַרַאהָא בפתח מדומה), וرانا וראנא
     *  וַרָאנָא (לא וַרָאנַא), وراكم וראכום
     *  וַרָאכוּם, وراكن וראכון וַרָאכוּן, وراكو/
     *  وراكوا וראכו וַרָאכוּ, وراهم וראהום
     *  וַרָאהוּם, وراهن וראהון וַרָאהוּן, وراكما
     *  וראכומא וַרָאכוּמָא ו־وراهما וראהומא
     *  וַרָאהוּמָא (לא ־מַא בפתח מדומה), وراچ/
     *  وراج וראצ׳ וַרָאצ׳ (לא וראג׳). תחיליות:
     *  ווראך וַוַרָאךְ, וורא וורא וַוַרָא (לא
     *  ווַרַא בלי פתח בוי״ו הראשונה), فوراك
     *  פוראך פַוַרָאךְ, فوراها פוראהא
     *  פַוַרָאהָא (לא פוּרָאהָא), بوراك בוראך
     *  בַּוַרָאךְ, لوراك לוראך לַוַרָאךְ, كوراك
     *  כוראך כַּוַרָאךְ, وبوراك וּבַוַרָאךְ
     *  (דגש הבי״ת נופל אחרי תנועת התחילית),
     *  فبوراها פַבַוַרָאהָא (לא פַבַּוַ־ בדגש
     *  מדומה), ولوراك וַלַוַרָאךְ (לא וַלְוַ־
     *  בשווא מדומה), وكوراك וַכַוַרָאךְ,
     *  وبوراكي וּבַוַרָאכִי, فكوراها
     *  פַכַוַרָאהָא, وفوراك וַפַוַרָאךְ, ففوراها
     *  פַפַוַרָאהָא (לא פַפוּרָאהָא). בלי שווא
     *  כלל — אין כאן צביר אמיתי, הגזע מסתיים
     *  בתנועה ארוכה — ובלי דגש בכ״ף הכינוי אחרי
     *  הקמץ (וַרָאכוּם כמו מַעָאכוּם, לא
     *  וַרָאכּוּם), פתח רק בוי״ו הגזע ובתחילית,
     *  קמץ ברי״ש ובסיומת יא/הא/נא/מא, חיריק רק
     *  בכי, דגש רק בתחילית ב/כ בראש מילה. רק
     *  גזע מדויק + כינוי מדויק: وراء (מאחורי
     *  פורמלי/מה שמעבר, ורא וַרַא) ו־وراءه/
     *  وراءها, أوراق/اوراق/ورق/الورق (נייר),
     *  ورد/ورود/الورد, ورث, ورشة, وراكش/وراياش/
     *  وراهاش/وراش (שלילת ـش), وراما, وراى
     *  אינם נכנסים ונשמרים כמקודם. ورا חשופה
     *  עם תחילית פ/ב/ל/כ אינה נכנסת: فورا פורן
     *  פוּרַן (מיד, فوراً), بورا בורא, لورا
     *  לורא, كورا כורא נשמרים כמקודם — בכתיב
     *  חסר־ניקוד הם דו־משמעיים. מחזיר
     *  {רגיל, מנוקד}. */
    private static String[] waraForms(String clean) {
        if (clean == null || clean.isEmpty()) return null;
        if (clean.length() > 3
                && (clean.charAt(0) == 'و'
                    || clean.charAt(0) == 'ف')) {
            // فورا חשופה היא פורן (מיד), לא פ+ורא
            if (!(clean.charAt(0) == 'ف'
                    && clean.substring(1).equals("ورا"))) {
                String[] inner = waraForms(clean.substring(1));
                if (inner != null) {
                    boolean waw = clean.charAt(0) == 'و';
                    String nik = inner[1];
                    // דגש־תחילה נופל אחרי תנועת התחילית:
                    // וּבַוַרָאךְ, וַכַוַרָאךְ,
                    // פַבַוַרָאהָא (דגש בתחילית ב/כ)
                    if (nik.length() > 2
                            && nik.charAt(2) == 'ּ'
                            && (nik.charAt(0) == 'ב'
                                || nik.charAt(0) == 'כ')) {
                        nik = nik.substring(0, 2)
                                + nik.substring(3);
                    }
                    return new String[]{
                        (waw ? "ו" : "פ") + inner[0],
                        (waw ? (nik.startsWith("ב")
                                ? "וּ" : "וַ")
                                : "פַ") + nik};
                }
            }
        }
        String preP = "", preN = "", body = clean;
        if (clean.length() > 3
                && "بلك".indexOf(clean.charAt(0)) >= 0
                && clean.substring(1).startsWith("ورا")) {
            char p = clean.charAt(0);
            preP = p == 'ب' ? "ב" : p == 'ل' ? "ל" : "כ";
            preN = p == 'ب' ? "בַּ" : p == 'ل' ? "לַ" : "כַּ";
            body = clean.substring(1);
        }
        if (!body.startsWith("ورا")) return null;
        String suf = body.substring(3);
        // ورا חשופה רק בלי תחילית ב/ל/כ (בורא/לורא/
        // כורא נשמרים); ו+ורا חשופה נכנסת ברקורסיה
        if (suf.isEmpty()) {
            if (!preP.isEmpty()) return null;
            return new String[]{"ורא", "וַרָא"};
        }
        // כינוי, סיומת רגילה, סיומת מנוקדת אחרי
        // הגזע וַרָא (כמו معا־ מַעָא־); ما אינו
        // כינוי ולכן אין ما
        String[][] pron = {
            {"هما", "הומא", "הוּמָא"},
            {"كما", "כומא", "כוּמָא"},
            {"يا", "יא", "יָא"}, {"ها", "הא", "הָא"},
            {"هم", "הום", "הוּם"}, {"هن", "הון", "הוּן"},
            {"نا", "נא", "נָא"}, {"كم", "כום", "כוּם"},
            {"كن", "כון", "כוּן"},
            {"كوا", "כו", "כוּ"}, {"كو", "כו", "כוּ"},
            {"كي", "כי", "כִי"}, {"كי", "כי", "כִי"},
            {"ك", "ך", "ךְ"},
            {"هو", "הו", "הוּ"}, {"ه", "ה", "ה"},
            {"و", "ו", "וּ"},
            {"ي", "י", "י"},
            {"چ", "צ׳", "צ׳"}, {"ج", "צ׳", "צ׳"}};
        for (String[] pr : pron) {
            if (!suf.equals(pr[0])) continue;
            return new String[]{preP + "ורא" + pr[1],
                preN + "וַרָא" + pr[2]};
        }
        return null;
    }

    private static String waraNikud(String arClean) {
        String[] f = waraForms(arClean);
        return f == null ? null : f[1];
    }

    /** 58.5-translit: قبل (qabl, לפני) עם כינוי
     *  נדבק כפי ששרים, ותחילית ו/פ/ב/ל/כ וכפולות
     *  ו/פ+ב/ל/כ. הגזע קבל־/קַבְל־ כמו قبلك
     *  קַבְלַךְ ו־قبلي קַבְלִי שכבר נכונים: قبل
     *  קבל קַבְל, قبلي/قبلى קבלי קַבְלִי (לא קבלא
     *  קַבְלַא), قبلك קבלך קַבְלַךְ, قبلكي/قبلكי
     *  קבלכי קַבְלִכִי (לא קבלךי ולא קַבְלְכִּי
     *  בשווא ודגש־כ״ף מדומים), قبله/قبلو/قبلهו
     *  קבלו קַבְלוּ (לא קבלהו קַבְלָהוּ ולא
     *  קַבְּלוּ בדגש־בי״ת מדומה), قبلها קבלהא
     *  קַבְלְהָא (לא קַבְלַהָא בפתח מדומה), قبلنا
     *  קבלנא קַבְלְנָא, قبلكم קבלכום קַבְלְכּוּם
     *  (דגש בכ״ף אחרי שווא נח), قبلكن קבלכון
     *  קַבְלְכּוּן (לא קַבְלכוּן בלי שווא), قبلكو/
     *  قبلكوا קבלכו קַבְלְכּוּ, قبلهم קבלהום
     *  קַבְלְהוּם, قبلهن קבלהון קַבְלְהוּן (לא
     *  קַבְלהוּן), قبلكما קבלכומא קַבְלְכּוּמָא
     *  ו־قبلهما קבלהומא קַבְלְהוּמָא (לא ־מַא
     *  בפתח מדומה), قبلچ/قبلج קבלצ׳ קַבְלִצ׳ (לא
     *  קבלג׳ ולא קַבְלְצ׳). תחיליות: וקבלך
     *  וַקַבְלַךְ, פקבלכי פַקַבְלִכִי (לא
     *  פַּקְבְּלְכִּי בדגש־פתיחה ושווא מדומים),
     *  בקבל בַּקַבְל, בקבלכי בַּקַבְלִכִי (לא
     *  בַּקְבְּלְכִּי), לקבלהא לַקַבְלְהָא, כקבלך
     *  כַּקַבְלַךְ, ובקבלך וּבַקַבְלַךְ (דגש
     *  הבי״ת נופל אחרי תנועת התחילית), פבקבלהא
     *  פַבַקַבְלְהָא (לא פַבַּקַ־ בדגש מדומה),
     *  ולקבלך וַלַקַבְלַךְ (לא וַלְקַ־ בשווא
     *  מדומה), וכקבלך וַכַקַבְלַךְ, ובקבלכי
     *  וּבַקַבְלִכִי, פכקבלהא פַכַקַבְלְהָא,
     *  ופקבלך וַפַקַבְלַךְ, פפקבלהא פַפַקַבְלְהָא.
     *  שווא נח רק בצביר האמיתי של הבי״ת וב-
     *  למ״ד לפני הא/נא/כום/הום/כון/הון/כו/
     *  כומא/הומא, פתח רק בגזע ולפני ך, חיריק רק
     *  בכינוי י/כי/צ׳, דגש רק בכ״ף אחרי שווא נח
     *  ובתחילית ב/כ בראש מילה. רק גזע מדויק +
     *  כינוי מדויק: قبلة/قبلتها/قبلتي/قبلات/
     *  القبلة (נשיקה/כיוון תפילה), قبلية/القبلي,
     *  قبلان, قبلا, قبلما, قبلكش/قبليش/قبلهاش/
     *  قبلش (שלילת ـش), قبلوه, قبلت/قبلوا (פועל),
     *  قبلين, مستقبل/المستقبل/استقبل/يستقبل,
     *  قابل/قابلك אינם נכנסים ונשמרים כמקודם.
     *  מחזיר {רגיל, מנוקד}. */
    private static String[] qablForms(String clean) {
        if (clean == null || clean.isEmpty()) return null;
        if (clean.length() > 3
                && (clean.charAt(0) == 'و'
                    || clean.charAt(0) == 'ف')) {
            String[] inner = qablForms(clean.substring(1));
            if (inner != null) {
                boolean waw = clean.charAt(0) == 'و';
                String nik = inner[1];
                // דגש־תחילה נופל אחרי תנועת התחילית:
                // וּבַקַבְלַךְ, וַכַקַבְלַךְ,
                // פַבַקַבְלְהָא (דגש בתחילית ב/כ)
                if (nik.length() > 2
                        && nik.charAt(2) == 'ּ'
                        && (nik.charAt(0) == 'ב'
                            || nik.charAt(0) == 'כ')) {
                    nik = nik.substring(0, 2)
                            + nik.substring(3);
                }
                return new String[]{(waw ? "ו" : "פ") + inner[0],
                    (waw ? (nik.startsWith("ב") ? "וּ" : "וַ")
                            : "פַ") + nik};
            }
        }
        String preP = "", preN = "", body = clean;
        if (clean.length() > 3
                && "بلك".indexOf(clean.charAt(0)) >= 0
                && clean.substring(1).startsWith("قبل")) {
            char p = clean.charAt(0);
            preP = p == 'ب' ? "ב" : p == 'ل' ? "ל" : "כ";
            preN = p == 'ب' ? "בַּ" : p == 'ل' ? "לַ" : "כַּ";
            body = clean.substring(1);
        }
        if (!body.startsWith("قبل")) return null;
        String suf = body.substring(3);
        // כינוי, סיומת רגילה, סיומת מנוקדת על
        // הלמ״ד של הגזע (קַבְל בלי תנועה:
        // קַבְלִי, קַבְלַךְ, קַבְלְהָא); ما אינו
        // כינוי ולכן אין ما, ו־ني פועל ולכן אין ني
        String[][] pron = {
            {"هما", "הומא", "ְהוּמָא"},
            {"كما", "כומא", "ְכּוּמָא"},
            {"ها", "הא", "ְהָא"}, {"هم", "הום", "ְהוּם"},
            {"هن", "הון", "ְהוּן"}, {"نا", "נא", "ְנָא"},
            {"كم", "כום", "ְכּוּם"}, {"كن", "כון", "ְכּוּן"},
            {"كوا", "כו", "ְכּוּ"}, {"كو", "כו", "ְכּוּ"},
            {"كي", "כי", "ִכִי"}, {"كי", "כי", "ִכִי"},
            {"ك", "ך", "ַךְ"},
            {"هو", "ו", "וּ"}, {"ه", "ו", "וּ"},
            {"و", "ו", "וּ"},
            {"ي", "י", "ִי"}, {"ى", "י", "ִי"},
            {"چ", "צ׳", "ִצ׳"}, {"ج", "צ׳", "ִצ׳"},
            {"", "", ""}};
        for (String[] pr : pron) {
            if (!suf.equals(pr[0])) continue;
            if (suf.isEmpty()) {
                return new String[]{preP + "קבל",
                    preN + "קַבְל"};
            }
            return new String[]{preP + "קבל" + pr[1],
                preN + "קַבְל" + pr[2]};
        }
        return null;
    }

    private static String qablNikud(String arClean) {
        String[] f = qablForms(arClean);
        return f == null ? null : f[1];
    }

    /** 58.6-translit: بعد (baʿd, אחרי) עם כינוי
     *  נדבק כפי ששרים, ותחילית ו/פ/ב/ל/כ וכפולות
     *  ו/פ+ב/ל/כ. הגזע בעד־/בַּעְד־ כמו بعد
     *  בעד בַּעְד שכבר נכון: بعدي/بعدى בעדי
     *  בַּעְדִי (לא בַעְדִי בלי דגש־בי״ת),
     *  بعدك בעדך בַּעְדַךְ (לא בַעְדַךְ),
     *  بعدكي/بعدكی בעדכי בַּעְדִכִי (לא בעדך
     *  ולא בַּעְדְּכִּי בשווא ודגש־דל״ת/כ״ף
     *  מדומים), بعده/بعدو/بعدهו בעדו בַּעְדוּ
     *  (לא בעדהו בַּעְדָהוּ), بعدها בעדהא
     *  בַּעְדְהָא, بعدنا בעדנא בַּעְדְנָא,
     *  بعدكم בעדכום בַּעְדְכּוּם (דגש בכ״ף אחרי
     *  שווא נח), بعدكن בעדכון בַּעְדְכּוּן (לא
     *  בַּעְדְּכוּן בדגש־דל״ת מדומה), بعدكو/
     *  بعدكوا בעדכו בַּעְדְכּוּ, بعدهم בעדהום
     *  בַּעְדְהוּם, بعدهن בעדהון בַּעְדְהוּן,
     *  بعدكما בעדכומא בַּעְדְכּוּמָא ו־بعدهما
     *  בעדהומא בַּעְדְהוּמָא (לא ־מַא בפתח
     *  מדומה), بعدچ/بعدج בעדצ׳ בַּעְדִצ׳ (לא
     *  בעדג׳ ולא בַּעְדְּצ׳). תחיליות: ובעד
     *  וַבַעְד (לא וַבַּעְד, דגש הגזע נופל אחרי
     *  תנועת התחילית), ובעדך וַבַעְדַךְ,
     *  ובעדכי וַבַעְדִכִי, פבעדכי פַבַעְדִכִי
     *  (לא פַּבְעְדְּכִּי בדגש־פתיחה ושווא
     *  מדומים), בבעד בַּבַעְד (לא בַּבַּעְד),
     *  בבעדכי בַּבַעְדִכִי (לא בַּבְעְדְּכִּי),
     *  לבעד לַבַעְד, לבעדהא לַבַעְדְהָא, כבעד
     *  כַּבַעְד, כבעדך כַּבַעְדַךְ, ובבעדך
     *  וּבַבַעְדַךְ (דגש הבי״ת נופל אחרי תנועת
     *  התחילית), פבבעדהא פַבַבַעְדְהָא (לא
     *  פַבַּבַ־ בדגש מדומה), ולבעדך וַלַבַעְדַךְ
     *  (לא וַלְבַ־ בשווא מדומה), וכבעדך
     *  וַכַבַעְדַךְ (לא וַכַּבַ־), ובבעדכי
     *  וּבַבַעְדִכִי, פכבעדהא פַכַבַעְדְהָא,
     *  ופבעדך וַפַבַעְדַךְ, פפבעדהא פַפַבַעְדְהָא.
     *  שווא נח רק בצביר האמיתי של העי״ן וב-
     *  דל״ת לפני הא/נא/כום/הום/כון/הון/כו/
     *  כומא/הומא, פתח רק בגזע ולפני ך, חיריק רק
     *  בכינוי י/כי/צ׳, דגש רק בבי״ת הגזע בראש
     *  מילה, בכ״ף אחרי שווא נח ובתחילית ב/כ.
     *  רק גזע מדויק + כינוי מדויק: بعدين
     *  (אחר־כך) בעדין בַּעְדִּין, بعدما בעדמא,
     *  أبعاد אבעאד, بعيد/بعيدة בעיד/בעידה,
     *  بعدا בעדה, بعداً בעדהן, ابتعد/يبتعد
     *  פועל, بعدكش/بعديش/بعدهاش/بعدش (שלילת
     *  ـش), بعدني בעדני, بعدت/بعدوا/بعدوه
     *  פועל, البعد אלבעד, أبعد/يبعد אינם נכנסים
     *  ונשמרים כמקודם. מחזיר {רגיל, מנוקד}. */
    private static String[] baadForms(String clean) {
        if (clean == null || clean.isEmpty()) return null;
        if (clean.length() > 3
                && (clean.charAt(0) == 'و'
                    || clean.charAt(0) == 'ف')) {
            String[] inner = baadForms(clean.substring(1));
            if (inner != null) {
                boolean waw = clean.charAt(0) == 'و';
                String nik = inner[1];
                // דגש־תחילה נופל אחרי תנועת התחילית:
                // וַבַעְדַךְ (דגש בי״ת הגזע),
                // וּבַבַעְדַךְ, וַכַבַעְדַךְ,
                // פַבַבַעְדְהָא (דגש בתחילית ב/כ)
                if (nik.length() > 2
                        && nik.charAt(2) == 'ּ'
                        && (nik.charAt(0) == 'ב'
                            || nik.charAt(0) == 'כ')) {
                    nik = nik.substring(0, 2)
                            + nik.substring(3);
                }
                // וּ רק לפני תחילית ב (ובבעדך), לא
                // לפני בי״ת הגזע עצמה (ובעדך וַ־)
                return new String[]{(waw ? "ו" : "פ") + inner[0],
                    (waw ? (inner[0].startsWith("בב")
                            ? "וּ" : "וַ")
                            : "פַ") + nik};
            }
        }
        String preP = "", preN = "", body = clean;
        if (clean.length() > 3
                && "بلك".indexOf(clean.charAt(0)) >= 0
                && clean.substring(1).startsWith("بعد")) {
            char p = clean.charAt(0);
            preP = p == 'ب' ? "ב" : p == 'ل' ? "ל" : "כ";
            preN = p == 'ب' ? "בַּ" : p == 'ل' ? "לַ" : "כַּ";
            body = clean.substring(1);
        }
        if (!body.startsWith("بعد")) return null;
        String suf = body.substring(3);
        // כינוי, סיומת רגילה, סיומת מנוקדת על
        // הדל״ת של הגזע (בַּעְד בלי תנועה:
        // בַּעְדִי, בַּעְדַךְ, בַּעְדְהָא); ما אינו
        // כינוי ולכן אין ما, ו־ني/ين אינם כינוי
        // כאן ולכן אין ني/ين
        String[][] pron = {
            {"هما", "הומא", "ְהוּמָא"},
            {"كما", "כומא", "ְכּוּמָא"},
            {"ها", "הא", "ְהָא"}, {"هم", "הום", "ְהוּם"},
            {"هن", "הון", "ְהוּן"}, {"نا", "נא", "ְנָא"},
            {"كم", "כום", "ְכּוּם"}, {"كن", "כון", "ְכּוּן"},
            {"كوا", "כו", "ְכּוּ"}, {"كو", "כו", "ְכּוּ"},
            {"كي", "כי", "ִכִי"}, {"كی", "כי", "ִכִי"},
            {"كי", "כי", "ִכִי"},
            {"ك", "ך", "ַךְ"},
            {"هو", "ו", "וּ"}, {"ه", "ו", "וּ"},
            {"و", "ו", "וּ"},
            {"ي", "י", "ִי"}, {"ى", "י", "ִי"},
            {"چ", "צ׳", "ִצ׳"}, {"ج", "צ׳", "ִצ׳"},
            {"", "", ""}};
        for (String[] pr : pron) {
            if (!suf.equals(pr[0])) continue;
            if (suf.isEmpty()) {
                // אחרי תחילית דגש בי״ת הגזע נופל:
                // בַּבַעְד, לַבַעְד, כַּבַעְד
                return new String[]{preP + "בעד",
                    preN + (preP.isEmpty()
                            ? "בַּעְד" : "בַעְד")};
            }
            return new String[]{preP + "בעד" + pr[1],
                preN + (preP.isEmpty()
                        ? "בַּעְד" : "בַעְד") + pr[2]};
        }
        return null;
    }

    private static String baadNikud(String arClean) {
        String[] f = baadForms(arClean);
        return f == null ? null : f[1];
    }

    /** 58.7-translit: حول/حوالي (ḥawl/ḥawālī, סביב)
     *  עם כינוי נדבק כפי ששרים, ותחילית ו/פ/ב/ל/כ
     *  וכפולות ו/פ+ב/ל/כ. הגזע חול־/חַוְל־ (לא
     *  חוּל של חול־שנה): حول חול חַוְל, حولي/
     *  حولى חולי חַוְלִי (לא חולא חוּלַא), حولك
     *  חולך חַוְלַךְ (לא חוּלְך בשווא מדומה),
     *  حولكي/حولكی חולכי חַוְלִכִי (לא חולך ולא
     *  חוּלַכִי בפתח מדומה), حوله/حولهו/حولو חולו
     *  חַוְלוּ (לא חולהו חוּלַהוּ), حولها חולהא
     *  חַוְלְהָא (לא חוּלַהַא), حولنا חולנא
     *  חַוְלְנָא, حولكم חולכום חַוְלְכּוּם (דגש
     *  בכ״ף אחרי שווא נח), حولكن חולכון
     *  חַוְלְכּוּן, حولكو/حولكوا חולכו חַוְלְכּוּ,
     *  حولهم חולהום חַוְלְהוּם, حولهن חולהון
     *  חַוְלְהוּן, حولكما חולכומא חַוְלְכּוּמָא
     *  ו־حولهما חולהומא חַוְלְהוּמָא (לא ־מַא
     *  בפתח מדומה), حولچ/حولج חולצ׳ חַוְלִצ׳
     *  (לא חולג׳ ולא חוּלְצ׳). גזע حوالي־/
     *  חַוָאלֵי־ כפי ששרים בדיאלקט: حوالي חואלי
     *  חַוָאלִי, حواليا/حواليّا חואליא
     *  חַוָאלַיָּא (דגש בי״וד אמיתי, לא
     *  חַוָאלִיָא), حواليك חואליך חַוָאלֵיךְ
     *  (לא חַוָאלִיךְ בחיריק מדומה), حواليكي
     *  חואליכי חַוָאלֵיכִי, حواليه חואליה
     *  חַוָאלֵיה (לא חַוָאלֵיה בלי צירה),
     *  حواليهو חואליהו חַוָאלֵיהוּ, حواليها
     *  חואליהא חַוָאלֵיהָא, حوالينا חואלינא
     *  חַוָאלֵינָא, حواليكم חואליכום
     *  חַוָאלֵיכוּם (בלי דגש־כ״ף אחרי צירה),
     *  حواليكن/حواليكو/حواليهم/حواليهن/
     *  حواليكما/حواليهما/حواليچ/حواليج באותו
     *  דפוס. גם כתיב דיאלקטי בלי אליף حولي־:
     *  حوليا חואליא, حوليك חואליך, حوليها
     *  חואליהא, حولينا חואלינא. תחיליות:
     *  וחולך וַחַוְלַךְ, וحواليكي וַחַוָאלֵיכִי,
     *  פחולהא פַחַוְלְהָא (לא פַּחוּלַהַא בדגש־
     *  פתיחה מדומה), בחולך בַּחַוְלַךְ, לחולך
     *  לַחַוְלַךְ, כחולך כַּחַוְלַךְ, וبحולך
     *  וּבַחַוְלַךְ (דגש הבי״ת נופל אחרי תנועת
     *  התחילית), פבחולהא פַבַחַוְלְהָא, ולחולך
     *  וַלַחַוְלַךְ (לא וַלְחַ־ בשווא מדומה),
     *  וכחולך וַכַחַוְלַךְ (לא וַכַּחַ־),
     *  וبحواليكي וּבַחַוָאלֵיכִי, פכחולהא
     *  פַכַחַוְלְהָא, ופחולך וַפַחַוְלַךְ.
     *  שווא נח רק בצביר האמיתי של הווא״ו
     *  (חַוְל) ובלמ״ד לפני הא/נא/כום/הום/כון/
     *  הון/כו/כומא/הומא, פתח רק בגזע ולפני ך,
     *  חיריק רק בכינוי י/כי/צ׳ של حول, צירה רק
     *  לפני כינוי של حوالي, דגש רק בכ״ף אחרי
     *  שווא נח, בי״וד של حواليا ובתחילית ב/כ.
     *  רק גזע מדויק + כינוי מדויק: حولين חולין,
     *  أحوال/احوال אחואל, الحول אלחול, تحول/
     *  يتحول/تحولت פועל, حولت/حولوا/حولني,
     *  حولهاش/حولكش/حواليكش (שלילת ـش), حوالى
     *  חואלא, حولية/حوليات, محول/تحويل/أحول/
     *  حولان אינם נכנסים ונשמרים כמקודם.
     *  מחזיר {רגיל, מנוקד}. */
    private static String[] hawlForms(String clean) {
        if (clean == null || clean.isEmpty()) return null;
        if (clean.length() > 3
                && (clean.charAt(0) == 'و'
                    || clean.charAt(0) == 'ف')) {
            String[] inner = hawlForms(clean.substring(1));
            if (inner != null) {
                boolean waw = clean.charAt(0) == 'و';
                String nik = inner[1];
                // דגש־תחילה נופל אחרי תנועת התחילית:
                // וּבַחַוְלַךְ, וַכַחַוְלַךְ,
                // פַבַחַוְלְהָא (דגש בתחילית ב/כ)
                if (nik.length() > 2
                        && nik.charAt(2) == 'ּ'
                        && (nik.charAt(0) == 'ב'
                            || nik.charAt(0) == 'כ')) {
                    nik = nik.substring(0, 2)
                            + nik.substring(3);
                }
                // וּ רק לפני תחילית ב (ובחולך), לא
                // לפני חי״ת הגזע עצמה (וחולך וַ־)
                return new String[]{(waw ? "ו" : "פ") + inner[0],
                    (waw ? (inner[0].startsWith("בח")
                            ? "וּ" : "וַ")
                            : "פַ") + nik};
            }
        }
        String preP = "", preN = "", body = clean;
        if (clean.length() > 3
                && "بلك".indexOf(clean.charAt(0)) >= 0
                && (clean.substring(1).startsWith("حول")
                    || clean.substring(1)
                        .startsWith("حوالي"))) {
            char p = clean.charAt(0);
            preP = p == 'ب' ? "ב" : p == 'ل' ? "ל" : "כ";
            preN = p == 'ب' ? "בַּ" : p == 'ل' ? "לַ" : "כַּ";
            body = clean.substring(1);
        }
        // גזע حوالي, וגם حولي־ דיאלקטי בלי אליף
        // (حوليا/حوليك/حوليها) עם כינוי מדויק;
        // حولي לבדה היא حول+י שלמטה, לא כאן
        String hawaliSuf = null;
        if (body.startsWith("حوالي")) {
            hawaliSuf = body.substring(5);
        } else if (body.startsWith("حولي")
                && body.length() > 4) {
            hawaliSuf = body.substring(4);
        }
        if (hawaliSuf != null) {
            // כינוי, סיומת רגילה, סיומת מנוקדת על
            // הגזע חואלי/חַוָאלֵי (חַוָאלֵיךְ,
            // חַוָאלֵיהָא); حواليا היא ־ַיָּא
            // מוכפלת באמת ו־حوالي חשופה ־ָאלִי
            String[][] pronA = {
                {"هما", "הומא", "הוּמָא"},
                {"كما", "כומא", "כוּמָא"},
                {"ها", "הא", "הָא"}, {"هم", "הום", "הוּם"},
                {"هن", "הון", "הוּן"}, {"نا", "נא", "נָא"},
                {"كم", "כום", "כוּם"}, {"كن", "כון", "כוּן"},
                {"كوا", "כו", "כוּ"}, {"كو", "כו", "כוּ"},
                {"كي", "כי", "כִי"}, {"كی", "כי", "כִי"},
                {"كי", "כי", "כִי"},
                {"ك", "ך", "ךְ"},
                {"هو", "הו", "הוּ"}, {"ه", "ה", "ה"},
                {"چ", "צ׳", "צ׳"}, {"ج", "צ׳", "צ׳"}};
            if (hawaliSuf.equals("ا")) {
                return new String[]{preP + "חואליא",
                    preN + "חַוָאלַיָּא"};
            }
            if (hawaliSuf.isEmpty()
                    && body.startsWith("حوالي")) {
                return new String[]{preP + "חואלי",
                    preN + "חַוָאלִי"};
            }
            for (String[] pr : pronA) {
                if (!hawaliSuf.equals(pr[0])) continue;
                return new String[]{
                    preP + "חואלי" + pr[1],
                    preN + "חַוָאלֵי" + pr[2]};
            }
            return null;
        }
        if (!body.startsWith("حول")) return null;
        String suf = body.substring(3);
        // כינוי, סיומת רגילה, סיומת מנוקדת על
        // הלמ״ד של הגזע (חַוְל בלי תנועה:
        // חַוְלִי, חַוְלַךְ, חַוְלְהָא); ني/ين
        // אינם כינוי כאן ולכן אין ني/ين
        String[][] pron = {
            {"هما", "הומא", "ְהוּמָא"},
            {"كما", "כומא", "ְכּוּמָא"},
            {"ها", "הא", "ְהָא"}, {"هم", "הום", "ְהוּם"},
            {"هن", "הון", "ְהוּן"}, {"نا", "נא", "ְנָא"},
            {"كم", "כום", "ְכּוּם"}, {"كن", "כון", "ְכּוּן"},
            {"كوا", "כו", "ְכּוּ"}, {"كو", "כו", "ְכּוּ"},
            {"كي", "כי", "ִכִי"}, {"كی", "כי", "ִכִי"},
            {"كי", "כי", "ִכִי"},
            {"ك", "ך", "ַךְ"},
            {"هو", "ו", "וּ"}, {"ه", "ו", "וּ"},
            {"و", "ו", "וּ"},
            {"ي", "י", "ִי"}, {"ى", "י", "ִי"},
            {"چ", "צ׳", "ִצ׳"}, {"ج", "צ׳", "ִצ׳"},
            {"", "", ""}};
        for (String[] pr : pron) {
            if (!suf.equals(pr[0])) continue;
            return new String[]{preP + "חול" + pr[1],
                preN + "חַוְל" + pr[2]};
        }
        return null;
    }

    private static String hawlNikud(String arClean) {
        String[] f = hawlForms(arClean);
        return f == null ? null : f[1];
    }

    /** 58.8-translit: خلف (khalf, מאחורי) עם כינוי
     *  נדבק כפי ששרים, ותחילית ו/פ/ב/ל/כ וכפולות
     *  ו/פ+ב/ל/כ. הגזע ח׳לפ־/חַ׳לְפ־ כמו خلف
     *  ח׳לף חַ׳לְף ו־خلفك ח׳לפך חַ׳לְפַךְ שכבר
     *  נכונים: خلفي/خلفى ח׳לפי חַ׳לְפִי (לא
     *  ח׳לפא חַ׳לְפַּא ולא חַ׳לְפִּי בדגש־פ״א
     *  מדומה), خلفكي/خلفكی/خلفكי ח׳לפכי
     *  חַ׳לְפִכִי (לא ח׳לפך ולא חַ׳לְפְּכִּי
     *  בשווא ודגש מדומים), خلفه/خلفو/خلفهو ח׳לפו
     *  חַ׳לְפוּ (לא ח׳לפהו חַ׳לְפְּהוּ), خلفها
     *  ח׳לפהא חַ׳לְפְהָא (לא חַ׳לְפְּהַא בפתח
     *  מדומה), خلفنا ח׳לפנא חַ׳לְפְנָא, خلفكم
     *  ח׳לפכום חַ׳לְפְכּוּם (דגש בכ״ף אחרי שווא
     *  נח), خلفكن ח׳לפכון חַ׳לְפְכּוּן, خلفكو/
     *  خلفكوا ח׳לפכו חַ׳לְפְכּוּ, خلفهم ח׳לפהום
     *  חַ׳לְפְהוּם, خلفهن ח׳לפהון חַ׳לְפְהוּן,
     *  خلفكما ח׳לפכומא חַ׳לְפְכּוּמָא ו־خلفهما
     *  ח׳לפהומא חַ׳לְפְהוּמָא (לא ־מַא בפתח
     *  מדומה), خلفچ/خلفج ח׳לפצ׳ חַ׳לְפִצ׳ (לא
     *  ח׳לפג׳ ולא חַ׳לְפְּצ׳). תחיליות: וח׳לפך
     *  וַחַ׳לְפַךְ, פח׳לפכי פַחַ׳לְפִכִי (לא
     *  פַּחְ׳לְפְּכִּי בדגש־פתיחה ושווא מדומים),
     *  בח׳לף בַּחַ׳לְף (לא בַּחְ׳לְף), בח׳לפכי
     *  בַּחַ׳לְפִכִי, לח׳לפהא לַחַ׳לְפְהָא (לא
     *  לַחְ׳לְפְּהַא), כח׳לפך כַּחַ׳לְפַךְ,
     *  ובח׳לפך וּבַחַ׳לְפַךְ (דגש הבי״ת נופל אחרי
     *  תנועת התחילית), פבח׳לפהא פַבַחַ׳לְפְהָא
     *  (לא פַּבְחְ׳לְפְּהַא), ולח׳לפך
     *  וַלַחַ׳לְפַךְ (לא וַלְחַ׳ בשווא מדומה),
     *  וכח׳לפך וַכַחַ׳לְפַךְ (לא וַכַּחַ׳),
     *  ובח׳לפכי וּבַחַ׳לְפִכִי (לא וַבַחְ׳לְפְּכִּי),
     *  פכח׳לפהא פַכַחַ׳לְפְהָא, ופח׳לפך
     *  וַפַחַ׳לְפַךְ, פפח׳לפהא פַפַחַ׳לְפְהָא.
     *  שווא נח רק בצביר האמיתי של הלמ״ד ובפ״א
     *  לפני הא/נא/כום/הום/כון/הון/כו/כומא/
     *  הומא, פתח רק בגזע ולפני ך, חיריק רק
     *  בכינוי י/כי/צ׳, דגש רק בכ״ף אחרי שווא נח
     *  ובתחילית ב/כ בראש מילה. רק גזע מדויק +
     *  כינוי מדויק: خلفية/خلفيات (רקע), الخلف/
     *  بالخلف, خلفاء (יורשים), خليفة/الخليفة/
     *  خليف, خلفكش/خلفهاش/خلفيش/خلفش/خلفكوش
     *  (שלילת ـش), تخلف/يخلف/استخلف/يستخلف/
     *  خلفت/خلفوا/خلفوه/مخلف פועל, خلفني,
     *  خلفا/خلفاً/خلفٌ, خلفات/خلفان/خلفين,
     *  خلاف/اختلاف/مختلف אינם נכנסים ונשמרים
     *  כמקודם. מחזיר {רגיל, מנוקד}. */
    private static String[] khalfForms(String clean) {
        if (clean == null || clean.isEmpty()) return null;
        if (clean.length() > 3
                && (clean.charAt(0) == 'و'
                    || clean.charAt(0) == 'ف')) {
            String[] inner = khalfForms(clean.substring(1));
            if (inner != null) {
                boolean waw = clean.charAt(0) == 'و';
                String nik = inner[1];
                // דגש־תחילה נופל אחרי תנועת התחילית:
                // וּבַחַ׳לְפַךְ, וַכַחַ׳לְפַךְ,
                // פַבַחַ׳לְפְהָא (דגש בתחילית ב/כ)
                if (nik.length() > 2
                        && nik.charAt(2) == 'ּ'
                        && (nik.charAt(0) == 'ב'
                            || nik.charAt(0) == 'כ')) {
                    nik = nik.substring(0, 2)
                            + nik.substring(3);
                }
                // וּ רק לפני תחילית ב (ובח׳לפך), לא
                // לפני חי״ת הגזע עצמה (וח׳לפך וַ־)
                return new String[]{(waw ? "ו" : "פ") + inner[0],
                    (waw ? (inner[0].startsWith("בח")
                            ? "וּ" : "וַ")
                            : "פַ") + nik};
            }
        }
        String preP = "", preN = "", body = clean;
        if (clean.length() > 3
                && "بلك".indexOf(clean.charAt(0)) >= 0
                && clean.substring(1).startsWith("خلف")) {
            char p = clean.charAt(0);
            preP = p == 'ب' ? "ב" : p == 'ل' ? "ל" : "כ";
            preN = p == 'ب' ? "בַּ" : p == 'ل' ? "לַ" : "כַּ";
            body = clean.substring(1);
        }
        if (!body.startsWith("خلف")) return null;
        String suf = body.substring(3);
        // כינוי, סיומת רגילה, סיומת מנוקדת על
        // הפ״א של הגזע (חַ׳לְפ בלי תנועה:
        // חַ׳לְפִי, חַ׳לְפַךְ, חַ׳לְפְהָא); ما אינו
        // כינוי ולכן אין ما, ו־ني/ين אינם כינוי
        // כאן ולכן אין ني/ين
        String[][] pron = {
            {"هما", "הומא", "ְהוּמָא"},
            {"كما", "כומא", "ְכּוּמָא"},
            {"ها", "הא", "ְהָא"}, {"هم", "הום", "ְהוּם"},
            {"هن", "הון", "ְהוּן"}, {"نا", "נא", "ְנָא"},
            {"كم", "כום", "ְכּוּם"}, {"كن", "כון", "ְכּוּן"},
            {"كوا", "כו", "ְכּוּ"}, {"كو", "כו", "ְכּוּ"},
            {"كي", "כי", "ִכִי"}, {"كی", "כי", "ִכִי"},
            {"كי", "כי", "ִכִי"},
            {"ك", "ך", "ַךְ"},
            {"هو", "ו", "וּ"}, {"ه", "ו", "וּ"},
            {"و", "ו", "וּ"},
            {"ي", "י", "ִי"}, {"ى", "י", "ִי"},
            {"چ", "צ׳", "ִצ׳"}, {"ج", "צ׳", "ִצ׳"},
            {"", "", ""}};
        for (String[] pr : pron) {
            if (!suf.equals(pr[0])) continue;
            if (suf.isEmpty()) {
                return new String[]{preP + "ח׳לף",
                    preN + "חַ׳לְף"};
            }
            return new String[]{preP + "ח׳לפ" + pr[1],
                preN + "חַ׳לְפ" + pr[2]};
        }
        return null;
    }

    private static String khalfNikud(String arClean) {
        String[] f = khalfForms(arClean);
        return f == null ? null : f[1];
    }

    /** 58.9-translit: أمام (ʾamām, לפני/מול) עם
     *  כינוי נדבק כפי ששרים, ותחילית ו/פ/ב/ל/כ
     *  וכפולות ו/פ+ב/ל/כ. הגזע אמאמ־/אַמָאמ־ כמו
     *  أمام אמאם אַמָאם ו־أمامك אמאמך שכבר נכון
     *  ברגיל: أمامي/أمامى/امامي אמאמי אַמָאמִי
     *  (לא אמאמא אַמָאמַא), أمامك אמאמך
     *  אַמָאמַךְ (לא אָמָאמַךְ בקמץ מדומה),
     *  أمامكي/أمامكی/أمامكי אמאמכי אַמָאמִכִי
     *  (לא אמאמך/אמאמךי ולא אַמָאמַכִי בפתח
     *  מדומה), أمامه/أمامو/أمامهו אמאמו
     *  אַמָאמוּ (לא אמאמהו אַמָאמַהוּ), أمامها
     *  אמאמהא אַמָאמְהָא (לא אַמָאמַהַא בפתח
     *  מדומה), أمامنا אמאמנא אַמָאמְנָא, أمامكم
     *  אמאמכום אַמָאמְכּוּם (דגש בכ״ף אחרי שווא
     *  נח), أمامكن אמאמכון אַמָאמְכּוּן, أمامكو/
     *  أمامكوا אמאמכו אַמָאמְכּוּ, أمامهم
     *  אמאמהום אַמָאמְהוּם, أمامهن אמאמהון
     *  אַמָאמְהוּן, أمامكما אמאמכומא
     *  אַמָאמְכּוּמָא ו־أمامهما אמאמהומא
     *  אַמָאמְהוּמָא (לא ־מַא בפתח מדומה),
     *  أمامچ/أمامج אמאמצ׳ אַמָאמִצ׳ (לא אמאמג׳
     *  ולא אִמָאמְץ׳ של מנהיג). גם גזע בלי همزة
     *  امام־ כפי שכותבים בשיר (امامك אמאמך,
     *  وامامك ואמאמך) — אבל إمام ב־إ מפורשת
     *  הוא מנהיג אימאם אִמָאם ואינו נכנס, וגם
     *  إمامي/إمامك/إمامها/إمامنا/الإمام/بإمام/
     *  وإمام, أمامة אומאמה (שם), إمامة אימאמה,
     *  الإمامة/إمامية/الإمامية, الأمام/بالأمام/
     *  والأمام, أمامية/أماميات, أئمة/مأموم/يؤم/
     *  أمة, أمامكش/أمامهاش/أماميش/أمامش/
     *  أمامكوش (שלילת ـش), أمامني, أماماً/أمامٌ/
     *  أماما/أمامات/أمامان/أمامين אינם נכנסים
     *  ונשמרים כמקודם. תחיליות: ואמאמך
     *  וַאַמָאמַךְ (לא וַאָמָאמַךְ), פאמאמכי
     *  פַאַמָאמִכִי (לא פָּאמָאמַכִי בדגש־פתיחה
     *  ופתח מדומים), באמאם בַּאַמָאם (לא
     *  בָּאמָאם), באמאמכי בַּאַמָאמִכִי,
     *  לאמאמהא לַאַמָאמְהָא (לא לָאמָאמַהַא),
     *  כאמאמך כַּאַמָאמַךְ, ובאמאמך
     *  וּבַאַמָאמַךְ (דגש הבי״ת נופל אחרי תנועת
     *  התחילית), פבאמאמהא פַבַאַמָאמְהָא (לא
     *  פַּבָאמָאמַהַא), ולאמאמך וַלַאַמָאמַךְ
     *  (לא וַלְאָמָא בשווא מדומה), וכאמאמך
     *  וַכַאַמָאמַךְ (לא וַכַּאָמָא), ובאמאמכי
     *  וּבַאַמָאמִכִי, פכאמאמהא פַכַאַמָאמְהָא,
     *  ופאמאמך וַפַאַמָאמַךְ, פפאמאמהא
     *  פַפַאַמָאמְהָא. שווא נח רק בצביר האמיתי
     *  של המ״ם לפני הא/נא/כום/הום/כון/הון/כו/
     *  כומא/הומא, פתח רק בגזע ובתחילית ולפני ך,
     *  חיריק רק בכינוי י/כי/צ׳, דגש רק בכ״ף אחרי
     *  שווא נח ובתחילית ב/כ בראש מילה. רק גזע
     *  מדויק + כינוי מדויק. מנוקד־יחס
     *  أَمَامَكَ/أَمَامَهَا נשמר ומתיישר לגזע
     *  ב־amamNikud, ומנוקד־אחר (أُمَامَكَ/
     *  أِمَامَكَ, מ״ם ראשונה שלא בפתח/בשדה,
     *  מ״ם שנייה בשדה) ותנוין חסומים שם.
     *  מחזיר {רגיל, מנוקד}. */
    private static String[] amamForms(String clean) {
        if (clean == null || clean.isEmpty()) return null;
        if (clean.length() > 4
                && (clean.charAt(0) == 'و'
                    || clean.charAt(0) == 'ف')) {
            String[] inner = amamForms(clean.substring(1));
            if (inner != null) {
                boolean waw = clean.charAt(0) == 'و';
                String nik = inner[1];
                // דגש־תחילה נופל אחרי תנועת התחילית:
                // וּבַאַמָאמַךְ, וַכַאַמָאמַךְ,
                // פַבַאַמָאמְהָא (דגש בתחילית ב/כ)
                if (nik.length() > 2
                        && nik.charAt(2) == 'ּ'
                        && (nik.charAt(0) == 'ב'
                            || nik.charAt(0) == 'כ')) {
                    nik = nik.substring(0, 2)
                            + nik.substring(3);
                }
                // וּ רק לפני תחילית ב (ובאמאמך), לא
                // לפני אל״ף הגזע עצמה (ואמאמך וַ־)
                return new String[]{(waw ? "ו" : "פ") + inner[0],
                    (waw ? (inner[0].startsWith("בא")
                            ? "וּ" : "וַ")
                            : "פַ") + nik};
            }
        }
        String preP = "", preN = "", body = clean;
        if (clean.length() > 4
                && "بلك".indexOf(clean.charAt(0)) >= 0
                && (clean.substring(1).startsWith("أمام")
                    || clean.substring(1)
                        .startsWith("امام"))) {
            char p = clean.charAt(0);
            preP = p == 'ب' ? "ב" : p == 'ل' ? "ל" : "כ";
            preN = p == 'ب' ? "בַּ" : p == 'ل' ? "לַ" : "כַּ";
            body = clean.substring(1);
        }
        // إمام (מנהיג) אינו הגזע: רק أمام/امام
        if (!body.startsWith("أمام")
                && !body.startsWith("امام")) return null;
        String suf = body.substring(4);
        // כינוי, סיומת רגילה, סיומת מנוקדת על
        // המ״ם של הגזע (אַמָאמ בלי תנועה:
        // אַמָאמִי, אַמָאמַךְ, אַמָאמְהָא);
        // ني/ين אינם כינוי כאן ולכן אין ني/ين
        String[][] pron = {
            {"هما", "הומא", "ְהוּמָא"},
            {"كما", "כומא", "ְכּוּמָא"},
            {"ها", "הא", "ְהָא"}, {"هم", "הום", "ְהוּם"},
            {"هن", "הון", "ְהוּן"}, {"نا", "נא", "ְנָא"},
            {"كم", "כום", "ְכּוּם"}, {"كن", "כון", "ְכּוּן"},
            {"كوا", "כו", "ְכּוּ"}, {"كو", "כו", "ְכּוּ"},
            {"كي", "כי", "ִכִי"}, {"كی", "כי", "ִכִי"},
            {"كי", "כי", "ִכִי"},
            {"ك", "ך", "ַךְ"},
            {"هو", "ו", "וּ"}, {"ه", "ו", "וּ"},
            {"و", "ו", "וּ"},
            {"ي", "י", "ִי"}, {"ى", "י", "ִי"},
            {"چ", "צ׳", "ִצ׳"}, {"ج", "צ׳", "ִצ׳"},
            {"", "", ""}};
        for (String[] pr : pron) {
            if (!suf.equals(pr[0])) continue;
            if (suf.isEmpty()) {
                return new String[]{preP + "אמאם",
                    preN + "אַמָאם"};
            }
            return new String[]{preP + "אמאמ" + pr[1],
                preN + "אַמָאמ" + pr[2]};
        }
        return null;
    }

    private static String amamNikud(String arClean,
            String arRaw) {
        // תנוין אינו נכנס: أمامٌ אמאמון נשמר בשלד,
        // לא אַמָאם בלי ה־ון; ומנוקד שאינו
        // أَمَام (המזה בקובוץ/חיריק أُمَامَكَ/
        // أِمَامَكَ, או מ״ם ראשונה שלא בפתח/
        // בשדה: أَمُامَكَ/أَمِامَكَ/أَمْامَكَ/
        // أَمَّامَكَ, או מ״ם שנייה בשדה
        // أَمَامَّكَ) אינו נדרס ללפני/מול, נשמר
        // כמקודם; מנוקד־יחס (أَمَامَكَ/
        // أَمَامَهَا, פתח בהמזה ובמ״ם הראשונה)
        // נשמר ומתיישר לגזע. הבדיקה על אותיות
        // הגזע בלבד, לא על תחילית ב/ל/כ ולא על
        // תנועת־היחס במ״ם השנייה: بِأَمَامِكَ
        // מתיישר בַּאַמָאמַךְ.
        if (arRaw != null && (arRaw.contains("\u064b")
                || arRaw.contains("\u064c")
                || arRaw.contains("\u064d"))) return null;
        String[] f = amamForms(arClean);
        if (f == null) return null;
        if (arRaw != null) {
            int stem = arClean.indexOf("أمام");
            if (stem < 0) stem = arClean.indexOf("امام");
            java.util.List<String> marks =
                    new java.util.ArrayList<>();
            for (int i = 0; i < arRaw.length(); i++) {
                char c = arRaw.charAt(i);
                if (isMark(c)) {
                    if (!marks.isEmpty()) {
                        int last = marks.size() - 1;
                        marks.set(last, marks.get(last) + c);
                    }
                } else {
                    marks.add("");
                }
            }
            if (stem >= 0 && marks.size() > stem + 3) {
                String hamza = marks.get(stem);
                String mim1 = marks.get(stem + 1);
                String mim2 = marks.get(stem + 3);
                if (hamza.contains("\u0650")
                        || hamza.contains("\u064f")
                        || hamza.contains("\u0651")
                        || mim1.contains("\u0650")
                        || mim1.contains("\u064f")
                        || mim1.contains("\u0652")
                        || mim1.contains("\u0651")
                        || mim2.contains("\u0651"))
                    return null;
            }
        }
        return f[1];
    }

    /** 59.0-translit: وسط (wast, באמצע/בתוך)
     *  עם כינוי נדבק כפי ששרים, ותחילית ו/פ/ב/ל/כ
     *  וכפולות ו/פ+ב/ל/כ. הגזע וסט־/וַסְט־: פתח
     *  בווא״ו וצביר סמ״ך־טי״ת אמיתי, בלי תנועת־
     *  עזר — וסיט־/וַסִיט־ הוא وسيط (מתווך), לא
     *  وسط, כמו قبلها קַבְלְהָא ו־خلفها
     *  חַ׳לְפְהָא בלי תנועת־עזר בצביר. وسط וסט
     *  וַסְט (לא וַסִת בתי״ו וחיריק מדומים),
     *  وسطي/وسطى וסטי וַסְטִי (לא וסטא וֻסְטָא
     *  של الوسطى), وسطك וסטך וַסְטַךְ,
     *  وسطكي/وسطكی/وسطكי וסטכי וַסְטִכִי (לא
     *  וַסַטְכִּי בפתח־טי״ת ודגש־כ״ף מדומים),
     *  وسطه/وسطو/وسطهو וסטו וַסְטוּ (לא וסטהו
     *  וַסִתָהוּ), وسطها וסטהא וַסְטְהָא,
     *  وسطنا וסטנא וַסְטְנָא, وسطكم וסטכום
     *  וַסְטְכּוּם (דגש בכ״ף אחרי שווא נח),
     *  وسطكن וסטכון וַסְטְכּוּן, وسطكو/وسطكوا
     *  וסטכו וַסְטְכּוּ, وسطهم וסטהום
     *  וַסְטְהוּם, وسطهن וסטהון וַסְטְהוּן,
     *  وسطكما וסטכומא וַסְטְכּוּמָא (לא וסטכמא
     *  וַסַטְכְּמַא) ו־وسطهما וסטהומא
     *  וַסְטְהוּמָא, وسطچ/وسطج וסטצ׳ וַסְטִצ׳
     *  (לא וסטג׳). תחיליות: וوسط ווסט וַוַסְט,
     *  וوسطך ווסטך וַוַסְטַךְ, פوسطכי פוסטכי
     *  פַוַסְטִכִי (לא פוּסַטְכִּי), בوسط בוסט
     *  בַּוַסְט, בوسطכי בוסטכי בַּוַסְטִכִי,
     *  לوسطהא לוסטהא לַוַסְטְהָא, כوسطך כוסטך
     *  כַּוַסְטַךְ, ובوسطך ובוסטך וּבַוַסְטַךְ
     *  (דגש הבי״ת נופל אחרי תנועת התחילית),
     *  פבوسطהא פבוסטהא פַבַוַסְטְהָא, ולوسطך
     *  ולוסטך וַלַוַסְטַךְ, וכوسطך וכוסטך
     *  וַכַוַסְטַךְ (לא וַכַּוַ־), ובوسطכי
     *  ובוסטכי וּבַוַסְטִכִי, פכوسطהא פכוסטהא
     *  פַכַוַסְטְהָא, ופوسطך ופוסטך וַפַוַסְטַךְ,
     *  פפوسطהא פפוסטהא פַפַוַסְטְהָא. שווא נח
     *  רק בצביר האמיתי של הסמ״ך ובטי״ת לפני
     *  הא/נא/כום/הום/כון/הון/כו/כומא/הומא,
     *  פתח רק בגזע ובתחילית ולפני ך, חיריק רק
     *  בכינוי י/כי/צ׳, דגש רק בכ״ף אחרי שווא נח
     *  ובתחילית ב/כ בראש מילה. רק גזע מדויק +
     *  כינוי מדויק: الوسط אלוסט, الوسطى
     *  אלוסטא, بالوسط/والوسط, وسطاء (מתווכים)/
     *  الوسطاء, وسيط וסיט/الوسيط/وسيطة,
     *  توسط/يتوسط/توسطت/متوسط/المتوسط פועל,
     *  وسطكش/وسطهاش/وسطيش/وسطش/وسطكوش
     *  (שלילת ـش), وسطني, وسطاً/وسطٌ/وسطا/
     *  وسطات/وسطان/وسطين, وسطية/وسطيات/
     *  الوسطية, أوسط/الأوسط, وسطانية אינם
     *  נכנסים ונשמרים כמקודם. מחזיר
     *  {רגיל, מנוקד}. */
    private static String[] wastForms(String clean) {
        if (clean == null || clean.isEmpty()) return null;
        if (clean.length() > 3
                && (clean.charAt(0) == 'و'
                    || clean.charAt(0) == 'ف')) {
            String[] inner = wastForms(clean.substring(1));
            if (inner != null) {
                boolean waw = clean.charAt(0) == 'و';
                String nik = inner[1];
                // דגש־תחילה נופל אחרי תנועת התחילית:
                // וּבַוַסְטַךְ, וַכַוַסְטַךְ,
                // פַבַוַסְטְהָא (דגש בתחילית ב/כ)
                if (nik.length() > 2
                        && nik.charAt(2) == 'ּ'
                        && (nik.charAt(0) == 'ב'
                            || nik.charAt(0) == 'כ')) {
                    nik = nik.substring(0, 2)
                            + nik.substring(3);
                }
                // וּ רק לפני תחילית ב (ובוסטך), לא
                // לפני ווא״ו הגזע עצמה (ווסטך וַ־)
                return new String[]{(waw ? "ו" : "פ") + inner[0],
                    (waw ? (inner[0].startsWith("בו")
                            ? "וּ" : "וַ")
                            : "פַ") + nik};
            }
        }
        String preP = "", preN = "", body = clean;
        if (clean.length() > 3
                && "بلك".indexOf(clean.charAt(0)) >= 0
                && clean.substring(1).startsWith("وسط")) {
            char p = clean.charAt(0);
            preP = p == 'ب' ? "ב" : p == 'ل' ? "ל" : "כ";
            preN = p == 'ب' ? "בַּ" : p == 'ل' ? "לַ" : "כַּ";
            body = clean.substring(1);
        }
        if (!body.startsWith("وسط")) return null;
        String suf = body.substring(3);
        // כינוי, סיומת רגילה, סיומת מנוקדת על
        // הטי״ת של הגזע (וַסְט בלי תנועה:
        // וַסְטִי, וַסְטַךְ, וַסְטְהָא);
        // ني/ين אינם כינוי כאן ולכן אין ني/ين
        String[][] pron = {
            {"هما", "הומא", "ְהוּמָא"},
            {"كما", "כומא", "ְכּוּמָא"},
            {"ها", "הא", "ְהָא"}, {"هم", "הום", "ְהוּם"},
            {"هن", "הון", "ְהוּן"}, {"نا", "נא", "ְנָא"},
            {"كم", "כום", "ְכּוּם"}, {"كن", "כון", "ְכּוּן"},
            {"كوا", "כו", "ְכּוּ"}, {"كو", "כו", "ְכּוּ"},
            {"كي", "כי", "ִכִי"}, {"كی", "כי", "ִכִי"},
            {"كי", "כי", "ִכִי"},
            {"ك", "ך", "ַךְ"},
            {"هو", "ו", "וּ"}, {"ه", "ו", "וּ"},
            {"و", "ו", "וּ"},
            {"ي", "י", "ִי"}, {"ى", "י", "ִי"},
            {"چ", "צ׳", "ִצ׳"}, {"ج", "צ׳", "ִצ׳"},
            {"", "", ""}};
        for (String[] pr : pron) {
            if (!suf.equals(pr[0])) continue;
            if (suf.isEmpty()) {
                return new String[]{preP + "וסט",
                    preN + "וַסְט"};
            }
            return new String[]{preP + "וסט" + pr[1],
                preN + "וַסְט" + pr[2]};
        }
        return null;
    }

    private static String wastNikud(String arClean) {
        String[] f = wastForms(arClean);
        return f == null ? null : f[1];
    }

    /** 59.1-translit: لدى (ladā, אצל/יש ל־) עם
     *  כינוי נדבק כפי ששרים, ותחילית ו/פ/ב/ל/כ
     *  וכפולות ו/פ+ב/ל/כ. הגזע לדַי־/לַדַי־:
     *  הי״וד נשמעת כדיפתונג אַי, לא נבלעת
     *  בחיריק/צירה — لديك לדיך לַדַיךְ (לא
     *  לַדִיךְ), لديكي/لديكی/لديكי לדיכי
     *  לַדַיִכִי (לא לדיך/לדיךי), لديه/لديهو/
     *  لديو לדיה לַדַיה (לא לדיו ולא לַדֵיה;
     *  כמו عليه עליה ו־إليه איליה ו־حواليه
     *  חואליה, גזע ב־אַי שומר ה״א, לא וסטו
     *  של وسطه), لديها לדיהא לַדַיהָא (לא
     *  לַדֵיהָא), لدينا לדינא לַדַינָא (לא
     *  לַדֵינָא), لديكم לדיכום לַדַיכוּם,
     *  لديكن לדיכון לַדַיכוּן, لديكو/لديكوا
     *  לדיכו לַדַיכוּ, لديهم לדיהום לַדַיהוּם
     *  (לא לַדֵיהוּם), لديهن לדיהון לַדַיהוּן,
     *  لديكما לדיכומא לַדַיכוּמָא, لديهما
     *  לדיהומא לַדַיהוּמָא (לא ־מַא בפתח
     *  מדומה), لديچ/لديج לדיצ׳ לַדַיִצ׳ (לא
     *  לדיג׳). חשופה: لدي/لديّ/لديي לדַיّ
     *  לַדַיּ (לא לדיא לַדַיָּא של عليّ עליא,
     *  ולא לדי לַדִי) — בכתיב חסר־ניקוד لدي
     *  דו־משמעית (גם لدى לפני שם), וזו קריאת
     *  הכינוי; لدى ב־ى היא היחס לדא לַדָא
     *  (לא לדי לַדִי), ولدى ולדא וַלַדָא,
     *  فلدى פלדא פַלַדָא. תחיליות: ولديك
     *  ולדיך וַלַדַיךְ, فلديكي פלדיכי
     *  פַלַדַיִכִי (לא פַּלְדִּיכִי), بلديك
     *  בלדיך בַּלַדַיךְ, بلديكي בלדיכי
     *  בַּלַדַיִכִי (לא בַּלְדִּיכִי), للديك
     *  ללדיך לַלַדַיךְ (לא לדיך בלי ל׳
     *  התחילית), كلديها כלדיהא כַּלַדַיהָא,
     *  وبلديك ובלדיך וּבַלַדַיךְ (דגש הבי״ת
     *  נופל אחרי תנועת התחילית), فبلديها
     *  פבלדיהא פַבַלַדַיהָא, وللديك וללדיך
     *  וַלַלַדַיךְ, وكلديك וכלדיך וַכַלַדַיךְ
     *  (לא וַכַּלַ־), وبلديكي ובלדיכי
     *  וּבַלַדַיִכִי, فكلديها פכלדיהא
     *  פַכַלַדַיהָא, وفلديك ופלדיך
     *  וַפַלַדַיךְ, ففلديها פפלדיהא
     *  פַפַלַדַיהָא, فلدي פלדַיّ פַלַדַיּ,
     *  للدي ללדַיّ לַלַדַיּ, كلدي כלדַיّ
     *  כַּלַדַיּ. שווא אין כאן כלל (אין צביר),
     *  פתח רק בגזע ובתחילית ולפני ך, חיריק
     *  רק בכינוי כי/צ׳, דגש רק בי״וד החשופה
     *  ובתחילית ב/כ בראש מילה. רק גזע מדויק +
     *  כינוי מדויק: والدي ואלדי/والدين
     *  ואלדין/والدتها ואלדתהא/والديه/والديك/
     *  والدينا/والديهم (אבי/הורי), بلدي בלדי
     *  (ארצי) ו־ولدي ולדי (בני) חשופות,
     *  ובלדי ובלדי, بلدية/بلديات, للضيعة
     *  לדייעה (ض=ד), لديكش לדיכש/لديهاش/
     *  لديش/لديكوش (שלילת ـش), لديني, لدياً/
     *  لديٌ/لديا לדיא/لديات/لديان/لديين/لدية
     *  אינם נכנסים ונשמרים כמקודם. ولديّ/
     *  بلديّ בשדה מפורשת כן נכנסות (shadda):
     *  ולדַיّ וַלַדַיּ, בלדַיّ בַּלַדַיּ.
     *  מחזיר {רגיל, מנוקד}. */
    private static String[] ladaForms(String clean) {
        return ladaForms(clean, false);
    }

    private static String[] ladaForms(String clean,
            boolean shaddaY) {
        if (clean == null || clean.length() < 3) return null;
        String body = clean;
        String preP = "", preN = "", preAr = "";
        // תחילית ראשונה ו/פ, רק אם אחריה הגזע
        // עצמו או תחילית שנייה + גזע: والدي
        // (אבי) אינו ו+لدي ואינו נכנס.
        if (body.length() > 3
                && (body.charAt(0) == 'و'
                    || body.charAt(0) == 'ف')
                && (body.substring(1).startsWith("لدي")
                    || body.substring(1).startsWith("لدى")
                    || (body.length() > 4
                        && "وفبلك".indexOf(body.charAt(1)) >= 0
                        && (body.substring(2)
                                .startsWith("لدي")
                            || body.substring(2)
                                .startsWith("لدى"))))) {
            boolean waw = body.charAt(0) == 'و';
            preAr = body.substring(0, 1);
            preP = waw ? "ו" : "פ";
            // וּ רק לפני תחילית ב (ובלדיך), לא
            // לפני למ״ד הגזע עצמה (ולדיך וַ־)
            preN = waw ? (body.length() > 4
                    && body.charAt(1) == 'ب' ? "וּ" : "וַ")
                    : "פַ";
            body = body.substring(1);
        }
        // תחילית ב/ל/כ (או ו/פ שנייה), רק אם
        // אחריה הגזע: للديك ל+לדיך, לא ל+ديك;
        // لديك עצמה בלי תחילית, הלמ״ד גזע.
        if (body.length() > 3
                && "وفبلك".indexOf(body.charAt(0)) >= 0
                && (body.substring(1).startsWith("لدي")
                    || body.substring(1).startsWith("لدى"))) {
            char p = body.charAt(0);
            boolean initial = preAr.isEmpty();
            preAr += p;
            preP += p == 'و' ? "ו" : p == 'ف' ? "פ"
                    : p == 'ب' ? "ב" : p == 'ل' ? "ל" : "כ";
            // דגש־תחילה ב/כ רק בראש מילה, נופל
            // אחרי תנועת ו/פ: וּבַלַדַיךְ
            preN += p == 'و' ? "וַ" : p == 'ف' ? "פַ"
                    : p == 'ب' ? (initial ? "בַּ" : "בַ")
                    : p == 'ل' ? "לַ"
                    : (initial ? "כַּ" : "כַ");
            body = body.substring(1);
        }
        if (body.startsWith("لدى")) {
            // لدى חשופה היא היחס לדא, רק בלי
            // תחילית או עם ו/פ לבדן: بلدى/للدى
            // נשמרות כמקודם.
            if (!body.equals("لدى")) return null;
            if (!preAr.isEmpty() && !preAr.equals("و")
                    && !preAr.equals("ف")) return null;
            return new String[]{preP + "לדא",
                preN + "לַדָא"};
        }
        if (!body.startsWith("لدي")) return null;
        String suf = body.substring(3);
        // חשופה בלי כינוי: ولدي בני ו־بلدي ארצי
        // (וגם ובלדי/פבלדי) אינן ו/ב+לדַיّ בכתיב
        // חסר־ניקוד; בשדה מפורשת כן.
        if ((suf.isEmpty() || suf.equals("ي"))
                && !shaddaY
                && (preAr.equals("و") || preAr.equals("ب")
                    || preAr.equals("وب")
                    || preAr.equals("فب"))) {
            return null;
        }
        // כינוי, סיומת רגילה, סיומת מנוקדת על
        // גזע לַדַי־ (הי״וד נשמעת: לַדַיךְ,
        // לַדַיִכִי, לַדַיהָא); ني/ين אינם
        // כינוי כאן ולכן אין ني/ين
        String[][] pron = {
            {"هما", "הומא", "הוּמָא"},
            {"كما", "כומא", "כוּמָא"},
            {"ها", "הא", "הָא"}, {"هم", "הום", "הוּם"},
            {"هن", "הון", "הוּן"}, {"نا", "נא", "נָא"},
            {"كم", "כום", "כוּם"}, {"كن", "כון", "כוּן"},
            {"كوا", "כו", "כוּ"}, {"كو", "כו", "כוּ"},
            {"كي", "כי", "ִכִי"}, {"كی", "כי", "ִכִי"},
            {"كי", "כי", "ִכִי"},
            {"ك", "ך", "ךְ"},
            {"هو", "ה", "ה"}, {"ه", "ה", "ה"},
            {"و", "ה", "ה"},
            {"چ", "צ׳", "ִצ׳"}, {"ج", "צ׳", "ִצ׳"}};
        for (String[] pr : pron) {
            if (!suf.equals(pr[0])) continue;
            return new String[]{preP + "לדי" + pr[1],
                preN + "לַדַי" + pr[2]};
        }
        if (suf.isEmpty() || suf.equals("ي")) {
            // لدي/لديّ/لديي לדַיّ: הרגיל שומר
            // פתח+דגש, שלדו לדי כמו המנוקד
            return new String[]{preP + "לדַיّ",
                preN + "לַדַיּ"};
        }
        return null;
    }

    private static String ladaNikud(String arClean,
            boolean shaddaY) {
        String[] f = ladaForms(arClean, shaddaY);
        return f == null ? null : f[1];
    }

    /** 59.2-translit: تجاه (tijāh, מול/כלפי) עם
     *  כינוי נדבק כפי ששרים, ותחילית ו/פ/ב/ל/כ
     *  וכפולות ו/פ+ב/ל/כ. הגזע תג׳אה־/תִּגָ׳אה־
     *  בחיריק בתי״ו, כמו تجاهك תג׳אהך
     *  תִּגָ׳אהַךְ שכבר נכון: تجاه תג׳אה
     *  תִּגָ׳אה (לא תַּגָ׳אה בפתח מדומה),
     *  تجاهي/تجاهى תג׳אהי תִּגָ׳אהִי (לא
     *  תג׳אהא תַּגָ׳אהַא), تجاهك תִּגָ׳אהַךְ,
     *  تجاهكي/تجاهكی/تجاهكי תג׳אהכי
     *  תִּגָ׳אהִכִי (לא תג׳אהך ולא תַּגָ׳אהַכִי
     *  בפתח מדומה), تجاهه/تجاهو/تجاههو תג׳אהו
     *  תִּגָ׳אהוּ (לא תג׳אההו), تجاهها תג׳אההא
     *  תִּגָ׳אהְהָא (לא תַּגָ׳אהַהַא בפתח
     *  מדומה), تجاهنا תִּגָ׳אהְנָא, تجاهكم
     *  תג׳אהכום תִּגָ׳אהְכּוּם (דגש בכ״ף אחרי
     *  שווא נח), تجاهكن תִּגָ׳אהְכּוּן, تجاهكو/
     *  تجاهكوا תִּגָ׳אהְכּוּ, تجاههم
     *  תִּגָ׳אהְהוּם, تجاههن תִּגָ׳אהְהוּן,
     *  تجاهكما תג׳אהכומא תִּגָ׳אהְכּוּמָא (לא
     *  תג׳אהכמא תַּגָ׳אהַכַמַא) ו־تجاههما
     *  תג׳אההומא תִּגָ׳אהְהוּמָא, تجاهچ/تجاهج
     *  תג׳אהצ׳ תִּגָ׳אהִצ׳ (לא תג׳אהג׳ ולא
     *  תַּגָ׳אהְצ׳). תחיליות: ותג׳אהך
     *  וַתִּגָ׳אהַךְ, פתג׳אההא פַתִּגָ׳אהְהָא
     *  (לא פַּתְגָּ׳אהַהַא בדגש־פתיחה ושווא
     *  מדומים), בתג׳אהך בַּתִּגָ׳אהַךְ (לא
     *  בַּתְגָּ׳אהִך בחיריק־כינוי מדומה),
     *  לתג׳אהך לַתִּגָ׳אהַךְ, כתג׳אהך
     *  כַּתִּגָ׳אהַךְ, ובתג׳אהך וּבַתִּגָ׳אהַךְ
     *  (דגש הבי״ת נופל אחרי תנועת התחילית),
     *  פבתג׳אההא פַבַתִּגָ׳אהְהָא, ולתג׳אהך
     *  וַלַתִּגָ׳אהַךְ, וכתג׳אהך וַכַתִּגָ׳אהַךְ
     *  (לא וַכַּתְ־), ובתג׳אהכי וּבַתִּגָ׳אהִכִי,
     *  פכתג׳אההא פַכַתִּגָ׳אהְהָא, ופתג׳אהך
     *  וַפַתִּגָ׳אהַךְ, פפתג׳אההא
     *  פַפַתִּגָ׳אהְהָא. שווא נח רק בצביר האמיתי
     *  של הה״א לפני הא/נא/כום/הום/כון/הון/כו/
     *  כומא/הומא, פתח רק בתחילית ולפני ך, חיריק
     *  בגזע ובכינוי י/כי/צ׳, דגש בתי״ו הגזע,
     *  בכ״ף אחרי שווא נח ובתחילית ב/כ בראש
     *  מילה. רק גזע מדויק + כינוי מדויק: اتجاه
     *  (כיוון) אתג׳אה/اتجاهك/الاتجاه/الاتجاهات,
     *  تجاهل (התעלם) תג׳אהל/تجاهلت/تجاهلوا/
     *  تجاهلي/تجاهلها/متجاهل, تجاهات/تجاهان/
     *  تجاهين, تجاهني, تجاهكش/تجاههاش/تجاهش/
     *  تجاهيش/تجاهكوش (שלילת ـش), تجاهاً/
     *  تجاهٌ/تجاها אינם נכנסים ונשמרים כמקודם.
     *  מחזיר {רגיל, מנוקד}. */
    private static String[] tijahForms(String clean) {
        if (clean == null || clean.isEmpty()) return null;
        if (clean.length() > 4
                && (clean.charAt(0) == 'و'
                    || clean.charAt(0) == 'ف')) {
            String[] inner = tijahForms(clean.substring(1));
            if (inner != null) {
                boolean waw = clean.charAt(0) == 'و';
                String nik = inner[1];
                // דגש־תחילה נופל אחרי תנועת התחילית:
                // וּבַתִּגָ׳אהַךְ, וַכַתִּגָ׳אהַךְ,
                // פַבַתִּגָ׳אהְהָא (דגש בתחילית ב/כ)
                if (nik.length() > 2
                        && nik.charAt(2) == 'ּ'
                        && (nik.charAt(0) == 'ב'
                            || nik.charAt(0) == 'כ')) {
                    nik = nik.substring(0, 2)
                            + nik.substring(3);
                }
                // וּ רק לפני תחילית ב (ובתג׳אהך), לא
                // לפני תי״ו הגזע עצמה (ותג׳אהך וַ־)
                return new String[]{(waw ? "ו" : "פ") + inner[0],
                    (waw ? (inner[0].startsWith("ב")
                            ? "וּ" : "וַ")
                            : "פַ") + nik};
            }
        }
        String preP = "", preN = "", body = clean;
        if (clean.length() > 4
                && "بلك".indexOf(clean.charAt(0)) >= 0
                && clean.substring(1).startsWith("تجاه")) {
            char p = clean.charAt(0);
            preP = p == 'ب' ? "ב" : p == 'ل' ? "ל" : "כ";
            preN = p == 'ب' ? "בַּ" : p == 'ل' ? "לַ" : "כַּ";
            body = clean.substring(1);
        }
        if (!body.startsWith("تجاه")) return null;
        String suf = body.substring(4);
        // כינוי, סיומת רגילה, סיומת מנוקדת על
        // הה״א של הגזע (תִּגָ׳אה בלי תנועה:
        // תִּגָ׳אהִי, תִּגָ׳אהַךְ, תִּגָ׳אהְהָא);
        // ني/ين אינם כינוי כאן ולכן אין ني/ين
        String[][] pron = {
            {"هما", "הומא", "ְהוּמָא"},
            {"كما", "כומא", "ְכּוּמָא"},
            {"ها", "הא", "ְהָא"}, {"هم", "הום", "ְהוּם"},
            {"هن", "הון", "ְהוּן"}, {"نا", "נא", "ְנָא"},
            {"كم", "כום", "ְכּוּם"}, {"كن", "כון", "ְכּוּן"},
            {"كوا", "כו", "ְכּוּ"}, {"كو", "כו", "ְכּוּ"},
            {"كي", "כי", "ִכִי"}, {"كی", "כי", "ִכִי"},
            {"كי", "כי", "ִכִי"},
            {"ك", "ך", "ַךְ"},
            {"هو", "ו", "וּ"}, {"ه", "ו", "וּ"},
            {"و", "ו", "וּ"},
            {"ي", "י", "ִי"}, {"ى", "י", "ִי"},
            {"چ", "צ׳", "ִצ׳"}, {"ج", "צ׳", "ִצ׳"},
            {"", "", ""}};
        for (String[] pr : pron) {
            if (!suf.equals(pr[0])) continue;
            if (suf.isEmpty()) {
                return new String[]{preP + "תג׳אה",
                    preN + "תִּגָ׳אה"};
            }
            return new String[]{preP + "תג׳אה" + pr[1],
                preN + "תִּגָ׳אה" + pr[2]};
        }
        return null;
    }

    private static String tijahNikud(String arClean) {
        String[] f = tijahForms(arClean);
        return f == null ? null : f[1];
    }

    /** نحو (naḥwū, כלפי/לעבר) עם כינוי נדבק
     *  כפי ששרים, ותחילית ו/פ/ב/ל/כ וכפולות
     *  ו/פ+ב/ל/כ, כמו حذو חד׳ו־/חַד׳וּ־.
     *  הגזע נחו־/נַחְוּ־: פתח בנו״ן, שווא
     *  בחי״ת וו״ו ארוכה (שורוק) לפני הכינוי:
     *  نحوك נחוך נַחְוּךְ (לא נַחְוַךְ
     *  בפתח מדומה ולא בלי שווא־סוף),
     *  نحوكي/نحوكی/نحوكי נחוכי נַחְוּכִי
     *  (לא נחוך בלי כי ולא חיריק לפני
     *  הכ״ף), نحوه/نحوهو/نحوو נחוו
     *  נַחְוּוּ (לא נַחְווּ), نحوها נחוהא
     *  נַחְוּהָא (לא נַחְוְהָא בשווא מדומה),
     *  نحونا נַחְוּנָא, نحوكم נחוכום
     *  נַחְוּכוּם (בלי דגש בכ״ף אחרי
     *  שורוק), نحوكن נַחְוּכוּן, نحوكو/
     *  نحوكوا נַחְוּכוּ, نحوهم נחוהום
     *  נַחְוּהוּם, نحوهن נַחְוּהוּן,
     *  نحوكما נחוכומא נַחְוּכוּמָא (לא
     *  נַחְוְכּוּמָא) ו־نحوهما נחוהומא
     *  נַחְוּהוּמָא, نحوچ/نحوج נחוצ׳
     *  נַחְוּצ׳ (לא נחוג׳ ולא חיריק לפני
     *  הצ׳). תחיליות: ونحوك ונחוך
     *  וַנַחְוּךְ, فنحوها פנחוהא
     *  פַנַחְוּהָא, بنحوك בנחוך
     *  בַּנַחְוּךְ, لنحوك לַנַחְוּךְ,
     *  كنحوك כַּנַחְוּךְ, وبنحوكي
     *  ובנחוכי וּבַנַחְוּכִי (דגש הבי״ת
     *  נופל אחרי תנועת התחילית), فبنحوها
     *  פבנחוהא פַבַנַחְוּהָא, ولنحوك
     *  ולנחוך וַלַנַחְוּךְ, وكنحوك
     *  וכנחוך וַכַנַחְוּךְ (לא וַכַּ־),
     *  وفنحوك ופנחוך וַפַנַחְוּךְ,
     *  ففنحوها פפנחוהא פַפַנַחְוּהָא.
     *  שווא רק בחי״ת הגזע ובסוף ךְ, פתח
     *  רק בנו״ן הגזע ובתחילית, חיריק רק
     *  בסוף כִי, דגש רק בתחילית ב/כ בראש
     *  מילה. רק גזע מדויק + כינוי מדויק,
     *  ואין ـي במשפחה: نحو חשופה נחו
     *  נַחְו ותחיליותיה ونحو/فنحو/بنحو/
     *  لنحو/كنحو נשמרות כמקודם (סיומת
     *  ריקה), النحو (דקדוק)/بالنحو/للنحو/
     *  النحوي, نحوي/نحوية/نحوى/نحويا/
     *  ونحوي/بنحوي (דקדוק), منحو/منحوه,
     *  ينحو/تنحو/انحو/ينحوك/تنحوكي/انحوه
     *  (פועל מובהק), انتحى/ينحي, نحوة/
     *  نحوات/نحوان/نحوين, نحوني (ني),
     *  نحوكش/نحوهاش/نحوش/نحويش/نحوكوش
     *  (שלילת ـش), نحواً/نحوٌ/نحوٍ/نحوا
     *  אינם נכנסים ונשמרים כמקודם (תנוין
     *  נחון/נחוון). מנוקד־יחס نَحْوَكَ/
     *  نَحْوَهَا (חי״ת בסוכון) נשמר ומתיישר
     *  לגזע ב־nahwNikud, ומנוקד־אחר
     *  (نُحْوَكَ/نِحْوَكَ, או חי״ת בתנועה/
     *  שדה نَحَوَكَ/نَحَّوَكَ, או ו״ו בשדה)
     *  חסום שם. מחזיר {רגיל, מנוקד}. */
    private static String[] nahwForms(String clean) {
        if (clean == null || clean.isEmpty()) return null;
        if (clean.length() > 3
                && (clean.charAt(0) == 'و'
                    || clean.charAt(0) == 'ف')) {
            String[] inner = nahwForms(clean.substring(1));
            if (inner != null) {
                boolean waw = clean.charAt(0) == 'و';
                String nik = inner[1];
                // דגש־תחילה נופל אחרי תנועת התחילית:
                // וּבַנַחְוּכִי, וַכַנַחְוּךְ,
                // פַבַנַחְוּהָא (דגש בתחילית ב/כ)
                if (nik.length() > 2
                        && nik.charAt(2) == 'ּ'
                        && (nik.charAt(0) == 'ב'
                            || nik.charAt(0) == 'כ')) {
                    nik = nik.substring(0, 2)
                            + nik.substring(3);
                }
                // וּ רק לפני תחילית ב (ובנחוך), לא
                // לפני נו״ן הגזע עצמה (ונחוך וַ־)
                return new String[]{(waw ? "ו" : "פ") + inner[0],
                    (waw ? (inner[0].startsWith("ב")
                            ? "וּ" : "וַ")
                            : "פַ") + nik};
            }
        }
        String preP = "", preN = "", body = clean;
        if (clean.length() > 3
                && "بلك".indexOf(clean.charAt(0)) >= 0
                && clean.substring(1).startsWith("نحو")) {
            char p = clean.charAt(0);
            preP = p == 'ب' ? "ב" : p == 'ل' ? "ל" : "כ";
            preN = p == 'ب' ? "בַּ" : p == 'ل' ? "לַ" : "כַּ";
            body = clean.substring(1);
        }
        if (!body.startsWith("نحو")) return null;
        String suf = body.substring(3);
        // כינוי, סיומת רגילה, סיומת מנוקדת על
        // הגזע נחו/נַחְוּ (נַחְוּכִי,
        // נַחְוּךְ, נַחְוּהָא בלי שווא/פתח/
        // דגש מדומים); ي/ى/ني אינם כינוי
        // כאן (نحوي/נחוני נשמרים), וסיומת
        // ריקה היא نحو חשופה כמקודם
        String[][] pron = {
            {"هما", "הומא", "הוּמָא"},
            {"كما", "כומא", "כוּמָא"},
            {"ها", "הא", "הָא"}, {"هم", "הום", "הוּם"},
            {"هن", "הון", "הוּן"}, {"نا", "נא", "נָא"},
            {"كم", "כום", "כוּם"}, {"كن", "כון", "כוּן"},
            {"كوا", "כו", "כוּ"}, {"كو", "כו", "כוּ"},
            {"كي", "כי", "כִי"}, {"كی", "כי", "כִי"},
            {"كי", "כי", "כִי"},
            {"ك", "ך", "ךְ"},
            {"هو", "ו", "וּ"}, {"ه", "ו", "וּ"},
            {"و", "ו", "וּ"},
            {"چ", "צ׳", "צ׳"}, {"ج", "צ׳", "צ׳"},
            {"", "", ""}};
        for (String[] pr : pron) {
            if (!suf.equals(pr[0])) continue;
            if (suf.isEmpty()) {
                return new String[]{preP + "נחו",
                    preN + "נַחְו"};
            }
            return new String[]{preP + "נחו" + pr[1],
                preN + "נַחְוּ" + pr[2]};
        }
        return null;
    }

    private static String nahwNikud(String arClean,
            String arRaw) {
        // תנוין אינו נכנס: نحوٌ נחוון נשמר בשלד,
        // לא נַחְו בלי ה־ון; ומנוקד שאינו
        // نَحْו (נו״ן בקובוץ/חיריק نُحْوَكَ/
        // نِحْوَكَ, או חי״ת הגזע בפתח/חיריק/
        // קובוץ/שדה: نَحَوَكَ/نَحَّوَكَ, או
        // ו״ו בשדה) אינו נדרס ללעבר, נשמר
        // כמקודם; מנוקד־יחס (نَحْوَكَ/
        // نَحْوَهَا, חי״ת בסוכון) נשמר ומתיישר
        // לגזע. הבדיקה על אותיות הגזע בלבד,
        // לא על תחילית ב/ל/כ: بِنَحْوَكَ
        // מתיישר בַּנַחְוּךְ. نحو חשופה
        // (סיומת ריקה) נשמרת כמקודם.
        if (arRaw != null && (arRaw.contains("\u064b")
                || arRaw.contains("\u064c")
                || arRaw.contains("\u064d"))) return null;
        String[] f = nahwForms(arClean);
        if (f == null) return null;
        if (arRaw != null) {
            int stem = arClean.indexOf("نحو");
            // חשופה: הגזע בסוף המילה, בלי כינוי
            boolean bare = stem >= 0
                    && stem + 3 == arClean.length();
            java.util.List<String> marks =
                    new java.util.ArrayList<>();
            for (int i = 0; i < arRaw.length(); i++) {
                char c = arRaw.charAt(i);
                if (isMark(c)) {
                    if (!marks.isEmpty()) {
                        int last = marks.size() - 1;
                        marks.set(last, marks.get(last) + c);
                    }
                } else {
                    marks.add("");
                }
            }
            if (!bare && stem >= 0
                    && marks.size() > stem + 2) {
                String nun = marks.get(stem);
                String ha = marks.get(stem + 1);
                String waw = marks.get(stem + 2);
                if (nun.contains("\u0650")
                        || nun.contains("\u064f")
                        || nun.contains("\u0651")
                        || ha.contains("\u064e")
                        || ha.contains("\u0650")
                        || ha.contains("\u064f")
                        || ha.contains("\u0651")
                        || waw.contains("\u0651")) return null;
            }
        }
        return f[1];
    }

    /** حيال (ḥiyāl, מול/לעומת) עם כינוי נדבק
     *  כפי ששרים, ותחילית ו/פ/ב/ל/כ וכפולות
     *  ו/פ+ב/ל/כ. הגזע חיאל־/חִיָאל־ בקמץ ארוך
     *  בי״וד (כמו حوالي חַוָאלִי ו־قبالك
     *  קְבָּאלַךְ), לא חִיאל־ בלי תנועה בי״וד
     *  ולא חִיַאל־ בפתח קצר מדומה: حيالي/حيالى
     *  חיאלי חִיָאלִי (לא חיאלא), حيالك חיאלך
     *  חִיָאלַךְ, حيالكي/حيالكی/حيالكי חיאלכי
     *  חִיָאלִכִי (לא חיאלךי ולא חִיאלַכִי בפתח
     *  מדומה), حياله/حيالهو/حيالو חיאלו
     *  חִיָאלוּ (לא חיאלהו), حيالها חיאלהא
     *  חִיָאלְהָא (לא חִיאלַהַא בפתח מדומה),
     *  حيالنا חִיָאלְנָא, حيالكم חיאלכום
     *  חִיָאלְכּוּם (דגש בכ״ף אחרי שווא נח),
     *  حيالكن חִיָאלְכּוּן, حيالكو/حيالكوا
     *  חִיָאלְכּוּ, حيالهم חִיָאלְהוּם, حيالهن
     *  חִיָאלְהוּן, حيالكما חיאלכומא
     *  חִיָאלְכּוּמָא (לא חיאלכמא חִיאלַכְמַא)
     *  ו־حيالهما חיאלהומא חִיָאלְהוּמָא,
     *  حيالچ/حيالج חיאלצ׳ חִיָאלִצ׳ (לא חיאלג׳).
     *  תחיליות: וחיאלך וַחִיָאלַךְ (לא
     *  וַחִיאלִך בחיריק מדומה), פחיאלהא
     *  פַחִיָאלְהָא (לא פַּחִיאלַהַא בדגש־פתיחה
     *  ופתח מדומים), בחיאלך בַּחִיָאלַךְ,
     *  לחיאלך לַחִיָאלַךְ, כחיאלך כַּחִיָאלַךְ,
     *  ובחיאלך וּבַחִיָאלַךְ (דגש הבי״ת נופל
     *  אחרי תנועת התחילית), פבחיאלהא
     *  פַבַחִיָאלְהָא, ולחיאלך וַלַחִיָאלַךְ,
     *  וכחיאלך וַכַחִיָאלַךְ (לא וַכַּ־),
     *  ובחיאלכי וּבַחִיָאלִכִי, פכחיאלהא
     *  פַכַחִיָאלְהָא, ופחיאלך וַפַחִיָאלַךְ,
     *  פפחיאלהא פַפַחִיָאלְהָא. שווא נח רק
     *  בצביר האמיתי של הלמ״ד לפני הא/נא/כום/
     *  הום/כון/הון/כו/כומא/הומא, פתח רק
     *  בתחילית ולפני ך, חיריק בחי״ת הגזע
     *  ובכינוי י/כי/צ׳, דגש רק בכ״ף אחרי שווא
     *  נח ובתחילית ב/כ בראש מילה. רק גזע מדויק
     *  + כינוי מדויק, ואין סיומת ריקה: حيال
     *  חשופה חיאל חִיאל ו־وحيال/بحيال/الحيال,
     *  الحيل (חבלים/תחבולות) אלחיל, حيلة חילה,
     *  حيالة/حيالات/حيالان/حيالين, حيالني,
     *  حيالكش/حيالهاش/حياليش/حيالكوش (שלילת
     *  ـش), حيالاً/حيالٌ אינם נכנסים ונשמרים
     *  כמקודם. מחזיר {רגיל, מנוקד}. */
    private static String[] hiyalForms(String clean) {
        if (clean == null || clean.isEmpty()) return null;
        if (clean.length() > 4
                && (clean.charAt(0) == 'و'
                    || clean.charAt(0) == 'ف')) {
            String[] inner = hiyalForms(clean.substring(1));
            if (inner != null) {
                boolean waw = clean.charAt(0) == 'و';
                String nik = inner[1];
                // דגש־תחילה נופל אחרי תנועת התחילית:
                // וּבַחִיָאלַךְ, וַכַחִיָאלַךְ,
                // פַבַחִיָאלְהָא (דגש בתחילית ב/כ)
                if (nik.length() > 2
                        && nik.charAt(2) == 'ּ'
                        && (nik.charAt(0) == 'ב'
                            || nik.charAt(0) == 'כ')) {
                    nik = nik.substring(0, 2)
                            + nik.substring(3);
                }
                // וּ רק לפני תחילית ב (ובחיאלך), לא
                // לפני חי״ת הגזע עצמה (וחיאלך וַ־)
                return new String[]{(waw ? "ו" : "פ") + inner[0],
                    (waw ? (inner[0].startsWith("ב")
                            ? "וּ" : "וַ")
                            : "פַ") + nik};
            }
        }
        String preP = "", preN = "", body = clean;
        if (clean.length() > 4
                && "بلك".indexOf(clean.charAt(0)) >= 0
                && clean.substring(1).startsWith("حيال")) {
            char p = clean.charAt(0);
            preP = p == 'ب' ? "ב" : p == 'ل' ? "ל" : "כ";
            preN = p == 'ب' ? "בַּ" : p == 'ل' ? "לַ" : "כַּ";
            body = clean.substring(1);
        }
        if (!body.startsWith("حيال")) return null;
        String suf = body.substring(4);
        // כינוי, סיומת רגילה, סיומת מנוקדת על
        // הלמ״ד של הגזע (חִיָאל בלי תנועה:
        // חִיָאלִי, חִיָאלַךְ, חִיָאלְהָא);
        // ني/ين אינם כינוי כאן ולכן אין ني/ين,
        // ואין סיומת ריקה (حيال חשופה נשמרת)
        String[][] pron = {
            {"هما", "הומא", "ְהוּמָא"},
            {"كما", "כומא", "ְכּוּמָא"},
            {"ها", "הא", "ְהָא"}, {"هم", "הום", "ְהוּם"},
            {"هن", "הון", "ְהוּן"}, {"نا", "נא", "ְנָא"},
            {"كم", "כום", "ְכּוּם"}, {"كن", "כון", "ְכּוּן"},
            {"كوا", "כו", "ְכּוּ"}, {"كو", "כו", "ְכּוּ"},
            {"كي", "כי", "ִכִי"}, {"كی", "כי", "ִכִי"},
            {"كי", "כי", "ִכִי"},
            {"ك", "ך", "ַךְ"},
            {"هو", "ו", "וּ"}, {"ه", "ו", "וּ"},
            {"و", "ו", "וּ"},
            {"ي", "י", "ִי"}, {"ى", "י", "ִי"},
            {"چ", "צ׳", "ִצ׳"}, {"ج", "צ׳", "ִצ׳"}};
        for (String[] pr : pron) {
            if (!suf.equals(pr[0])) continue;
            return new String[]{preP + "חיאל" + pr[1],
                preN + "חִיָאל" + pr[2]};
        }
        return null;
    }

    private static String hiyalNikud(String arClean) {
        String[] f = hiyalForms(arClean);
        return f == null ? null : f[1];
    }

    /** 59.5-translit: صوب (ṣawb, לעבר/כלפי) עם
     *  כינוי נדבק כפי ששרים, ותחילית ו/פ/ב/ל/כ
     *  וכפולות ו/פ+ב/ל/כ. הגזע צוב־/צַוְב־: הו״ו
     *  עיצורית בשווא נח בצביר האמיתי ו־ב, לא
     *  צוּב־ בתנועת־ו מדומה: صوب צוב צַוְב (לא
     *  צוּב), صوبي/صوبى צובי צַוְבִי (לא צובא),
     *  صوبك צובך צַוְבַךְ (לא צוֹבַךְ), صوبكي/
     *  صوبكی/صوبكי צובכי צַוְבִכִי (לא צובךי ולא
     *  צוּבַכִי בפתח מדומה), صوبه/صوبهو/صوبو צובו
     *  צַוְבוּ (לא צובוו), صوبها צובהא צַוְבְהָא
     *  (לא צוּבַהַא בפתח מדומה), صوبنا צַוְבְנָא,
     *  صوبكم צובכום צַוְבְכּוּם (דגש בכ״ף אחרי
     *  שווא נח), صوبكن צַוְבְכּוּן, صوبكو/صوبكوا
     *  צַוְבְכּוּ, صوبهم צַוְבְהוּם, صوبهن
     *  צַוְבְהוּן, صوبكما צובכומא צַוְבְכּוּמָא
     *  (לא צובכמא צוּבַכְמַא) ו־صوبهما צובהומא
     *  צַוְבְהוּמָא, صوبچ/صوبج צובצ׳ צַוְבִצ׳ (לא
     *  צובג׳ ולא צוּבְצ׳). תחיליות: וצובך
     *  וַצַוְבַךְ, פצובהא פַצַוְבְהָא (לא
     *  פַּצוּבַהַא בדגש־פתיחה ופתח מדומים),
     *  בצובך בַּצַוְבַךְ, לצובך לַצַוְבַךְ,
     *  כצובך כַּצַוְבַךְ, ובצובך וּבַצַוְבַךְ
     *  (דגש הבי״ת נופל אחרי תנועת התחילית),
     *  פבצובהא פַבַצַוְבְהָא, ולצובך וַלַצַוְבַךְ,
     *  וכצובך וַכַצַוְבַךְ (לא וַכַּ־), ובצובכי
     *  וּבַצַוְבִכִי, פכצובהא פַכַצַוְבְהָא, ופצובך
     *  וַפַצַוְבַךְ, פפצובהא פַפַצַוְבְהָא. שווא נח
     *  רק בצביר האמיתי של הו״ו והבי״ת לפני הא/
     *  נא/כום/הום/כון/הון/כו/כומא/הומא, פתח רק
     *  בצד״י הגזע, בתחילית ולפני ך, חיריק רק
     *  בכינוי י/כי/צ׳, דגש רק בכ״ף אחרי שווא נח
     *  ובתחילית ב/כ בראש מילה. רק גזע מדויק +
     *  כינוי מדויק: الصوب (הכיוון) אצוב, صواب
     *  (נכון) צואב, أصاب/يصوب (פגע/מכוון) אצאב/
     *  יצוב, صوبة/صوبات/صوبان/صوبين, صوبني,
     *  صوبكش/صوبهاش/صوبش/صوبيش/صوبكوش (שלילת
     *  ـش), صوباً/صوبٌ/صوبا אינם נכנסים ונשמרים
     *  כמקודם. מחזיר {רגיל, מנוקד}. */
    private static String[] sawbForms(String clean) {
        if (clean == null || clean.isEmpty()) return null;
        if (clean.length() > 3
                && (clean.charAt(0) == 'و'
                    || clean.charAt(0) == 'ف')) {
            String[] inner = sawbForms(clean.substring(1));
            if (inner != null) {
                boolean waw = clean.charAt(0) == 'و';
                String nik = inner[1];
                // דגש־תחילה נופל אחרי תנועת התחילית:
                // וּבַצַוְבַךְ, וַכַצַוְבַךְ,
                // פַבַצַוְבְהָא (דגש בתחילית ב/כ)
                if (nik.length() > 2
                        && nik.charAt(2) == 'ּ'
                        && (nik.charAt(0) == 'ב'
                            || nik.charAt(0) == 'כ')) {
                    nik = nik.substring(0, 2)
                            + nik.substring(3);
                }
                // וּ רק לפני תחילית ב (ובצובך), לא
                // לפני צד״י הגזע עצמה (וצובך וַ־)
                return new String[]{(waw ? "ו" : "פ") + inner[0],
                    (waw ? (inner[0].startsWith("ב")
                            ? "וּ" : "וַ")
                            : "פַ") + nik};
            }
        }
        String preP = "", preN = "", body = clean;
        if (clean.length() > 3
                && "بلك".indexOf(clean.charAt(0)) >= 0
                && clean.substring(1).startsWith("صوب")) {
            char p = clean.charAt(0);
            preP = p == 'ب' ? "ב" : p == 'ل' ? "ל" : "כ";
            preN = p == 'ب' ? "בַּ" : p == 'ل' ? "לַ" : "כַּ";
            body = clean.substring(1);
        }
        if (!body.startsWith("صوب")) return null;
        String suf = body.substring(3);
        // כינוי, סיומת רגילה, סיומת מנוקדת על
        // הבי״ת של הגזע (צַוְב בלי תנועה:
        // צַוְבִי, צַוְבַךְ, צַוְבְהָא);
        // ني אינו כינוי כאן (صوبني נשמר)
        String[][] pron = {
            {"هما", "הומא", "ְהוּמָא"},
            {"كما", "כומא", "ְכּוּמָא"},
            {"ها", "הא", "ְהָא"}, {"هم", "הום", "ְהוּם"},
            {"هن", "הון", "ְהוּן"}, {"نا", "נא", "ְנָא"},
            {"كم", "כום", "ְכּוּם"}, {"كن", "כון", "ְכּוּן"},
            {"كوا", "כו", "ְכּוּ"}, {"كو", "כו", "ְכּוּ"},
            {"كي", "כי", "ִכִי"}, {"كی", "כי", "ִכִי"},
            {"كי", "כי", "ִכִי"},
            {"ك", "ך", "ַךְ"},
            {"هو", "ו", "וּ"}, {"ه", "ו", "וּ"},
            {"و", "ו", "וּ"},
            {"ي", "י", "ִי"}, {"ى", "י", "ִי"},
            {"چ", "צ׳", "ִצ׳"}, {"ج", "צ׳", "ִצ׳"},
            {"", "", ""}};
        for (String[] pr : pron) {
            if (!suf.equals(pr[0])) continue;
            if (suf.isEmpty()) {
                return new String[]{preP + "צוב",
                    preN + "צַוְב"};
            }
            return new String[]{preP + "צוב" + pr[1],
                preN + "צַוְב" + pr[2]};
        }
        return null;
    }

    private static String sawbNikud(String arClean) {
        String[] f = sawbForms(arClean);
        return f == null ? null : f[1];
    }

    /** 59.6-translit: قبال (qibāl, מול/נגד) עם
     *  כינוי נדבק כפי ששרים, ותחילית ו/פ/ב/ל/כ
     *  וכפולות ו/פ+ב/ל/כ. הגזע קבאל־/קְבָּאל־:
     *  הקו״ף בשווא נח בצביר האמיתי קְבָּ־ כמו
     *  قبالك קבאלך קְבָּאלַךְ שכבר נכון, לא
     *  קַבָאל־ בפתח מדומה: قبال קבאל קְבָּאל
     *  (לא קַבָאל), قبالي/قبالى קבאלי קְבָּאלִי
     *  (לא קבאלא), قبالك קבאלך קְבָּאלַךְ,
     *  قبالكي/قبالكی/قبالكי קבאלכי קְבָּאלִכִי
     *  (לא קבאלךי ולא קַבָאלַכִי בפתח מדומה),
     *  قباله/قبالهو/قبالو קבאלו קְבָּאלוּ (לא
     *  קבאלהו), قبالها קבאלהא קְבָּאלְהָא (לא
     *  קַבָאלַהַא בפתח מדומה), قبالنا
     *  קְבָּאלְנָא, قبالكم קבאלכום קְבָּאלְכּוּם
     *  (דגש בכ״ף אחרי שווא נח), قبالكن
     *  קְבָּאלְכּוּן, قبالكو/قبالكوا קְבָּאלְכּוּ,
     *  قبالهم קְבָּאלְהוּם, قبالهن קְבָּאלְהוּן,
     *  قبالكما קבאלכומא קְבָּאלְכּוּמָא (לא
     *  קבאלכמא קַבָאלַכְמַא) ו־قبالهما קבאלהומא
     *  קְבָּאלְהוּמָא, قبالچ/قبالج קבאלצ׳
     *  קְבָּאלִצ׳ (לא קבאלג׳). תחיליות: וקבאלך
     *  וַקְבָּאלַךְ (לא וַקַבָאלִך בפתח וחיריק
     *  מדומים), פקבאלהא פַקְבָּאלְהָא (לא
     *  פַּקְבָּאלַהַא בדגש־פתיחה ופתח מדומים),
     *  בקבאלך בַּקְבָּאלַךְ, לקבאלך לַקְבָּאלַךְ,
     *  כקבאלך כַּקְבָּאלַךְ, ובקבאלך וּבַקְבָּאלַךְ
     *  (דגש הבי״ת נופל אחרי תנועת התחילית),
     *  פבקבאלהא פַבַקְבָּאלְהָא, ולקבאלך
     *  וַלַקְבָּאלַךְ, וכקבאלך וַכַקְבָּאלַךְ (לא
     *  וַכַּ־), ובקבאלכי וּבַקְבָּאלִכִי,
     *  פכקבאלהא פַכַקְבָּאלְהָא, ופקבאלך
     *  וַפַקְבָּאלַךְ, פפקבאלהא פַפַקְבָּאלְהָא.
     *  שווא נח רק בצביר האמיתי של הקו״ף והלמ״ד
     *  לפני הא/נא/כום/הום/כון/הון/כו/כומא/הומא,
     *  פתח רק בתחילית ולפני ך, חיריק רק בכינוי
     *  י/כי/צ׳, דגש רק בבי״ת הגזע אחרי שווא נח,
     *  בכ״ף אחרי שווא נח ובתחילית ב/כ בראש מילה.
     *  רק גזע מדויק + כינוי מדויק: إقبال/الإقبال/
     *  استقبال (קבלה/התקרבות) אקבאל/אלאיקבאל/
     *  איסתקבאל, القبال אלקבאל, قابل/مقابل
     *  (פגש/מול) קאבל/מקאבל, أقبل/يقبل אקבל/
     *  יקבל, قبل/قبلي/قبله (לפני) קבל/קבלי/קבלו,
     *  قبائل/قبايل (שבטים) קבאיל, قبالة/قبالات/
     *  قبالان/قبالين, قبالني, قبالكش/قبالهاش/
     *  قبالش/قبالیش/قبالكوش (שלילת ـش), قبالاً/
     *  قبالٌ/قبالا אינם נכנסים ונשמרים כמקודם.
     *  מחזיר {רגיל, מנוקד}. */
    private static String[] qibalForms(String clean) {
        if (clean == null || clean.isEmpty()) return null;
        if (clean.length() > 4
                && (clean.charAt(0) == 'و'
                    || clean.charAt(0) == 'ف')) {
            String[] inner = qibalForms(clean.substring(1));
            if (inner != null) {
                boolean waw = clean.charAt(0) == 'و';
                String nik = inner[1];
                // דגש־תחילה נופל אחרי תנועת התחילית:
                // וּבַקְבָּאלַךְ, וַכַקְבָּאלַךְ,
                // פַבַקְבָּאלְהָא (דגש בתחילית ב/כ)
                if (nik.length() > 2
                        && nik.charAt(2) == 'ּ'
                        && (nik.charAt(0) == 'ב'
                            || nik.charAt(0) == 'כ')) {
                    nik = nik.substring(0, 2)
                            + nik.substring(3);
                }
                // וּ רק לפני תחילית ב (ובקבאלך), לא
                // לפני קו״ף הגזע עצמה (וקבאלך וַ־)
                return new String[]{(waw ? "ו" : "פ") + inner[0],
                    (waw ? (inner[0].startsWith("ב")
                            ? "וּ" : "וַ")
                            : "פַ") + nik};
            }
        }
        String preP = "", preN = "", body = clean;
        if (clean.length() > 4
                && "بلك".indexOf(clean.charAt(0)) >= 0
                && clean.substring(1).startsWith("قبال")) {
            char p = clean.charAt(0);
            preP = p == 'ب' ? "ב" : p == 'ل' ? "ל" : "כ";
            preN = p == 'ب' ? "בַּ" : p == 'ل' ? "לַ" : "כַּ";
            body = clean.substring(1);
        }
        if (!body.startsWith("قبال")) return null;
        String suf = body.substring(4);
        // כינוי, סיומת רגילה, סיומת מנוקדת על
        // הלמ״ד של הגזע (קְבָּאל בלי תנועה:
        // קְבָּאלִי, קְבָּאלַךְ, קְבָּאלְהָא);
        // ني אינו כינוי כאן (قبالني נשמר)
        String[][] pron = {
            {"هما", "הומא", "ְהוּמָא"},
            {"كما", "כומא", "ְכּוּמָא"},
            {"ها", "הא", "ְהָא"}, {"هم", "הום", "ְהוּם"},
            {"هن", "הון", "ְהוּן"}, {"نا", "נא", "ְנָא"},
            {"كم", "כום", "ְכּוּם"}, {"كن", "כון", "ְכּוּן"},
            {"كوا", "כו", "ְכּוּ"}, {"كو", "כו", "ְכּוּ"},
            {"كي", "כי", "ִכִי"}, {"كی", "כי", "ִכִי"},
            {"كי", "כי", "ִכִי"},
            {"ك", "ך", "ַךְ"},
            {"هو", "ו", "וּ"}, {"ه", "ו", "וּ"},
            {"و", "ו", "וּ"},
            {"ي", "י", "ִי"}, {"ى", "י", "ִי"},
            {"چ", "צ׳", "ִצ׳"}, {"ج", "צ׳", "ִצ׳"},
            {"", "", ""}};
        for (String[] pr : pron) {
            if (!suf.equals(pr[0])) continue;
            if (suf.isEmpty()) {
                return new String[]{preP + "קבאל",
                    preN + "קְבָּאל"};
            }
            return new String[]{preP + "קבאל" + pr[1],
                preN + "קְבָּאל" + pr[2]};
        }
        return null;
    }

    private static String qibalNikud(String arClean) {
        String[] f = qibalForms(arClean);
        return f == null ? null : f[1];
    }

    /** 59.7-translit: شطر (shaṭr, לעבר/כלפי) עם
     *  כינוי נדבק כפי ששרים, ותחילית ו/פ/ב/ל/כ
     *  וכפולות ו/פ+ב/ל/כ. הגזע שטר־/שַׁטְר־:
     *  הטי״ת בשווא נח בצביר האמיתי שַׁטְ־, לא
     *  שַׁטְרְך בלי פתח ולא שַׁטְרְכִּי בשווא
     *  ודגש מדומים: شطر שטר שַׁטְר, شطري/شطرى
     *  שטרי שַׁטְרִי (לא שטרא), شطرك שטרך
     *  שַׁטְרַךְ, شطركي/شطركی/شطركי שטרכי
     *  שַׁטְרִכִי (לא שטרךי), شطره/شطرهו/شطرو
     *  שטרו שַׁטְרוּ (לא שטרהו), شطرها שטרהא
     *  שַׁטְרְהָא (לא שַׁטְרְהַא בפתח מדומה),
     *  شطرنا שַׁטְרְנָא, شطركم שטרכום
     *  שַׁטְרְכּוּם (דגש בכ״ף אחרי שווא נח),
     *  شطركن שַׁטְרְכּוּן, شطركو/شطركوا
     *  שַׁטְרְכּוּ, شطرهم שַׁטְרְהוּם, شطرهن
     *  שַׁטְרְהוּן, شطركما שטרכומא
     *  שַׁטְרְכּוּמָא (לא שטרכמא שַׁטְרְכְּמַא)
     *  ו־شطرهما שטרהומא שַׁטְרְהוּמָא,
     *  شطرچ/شطرج שטרצ׳ שַׁטְרִצ׳ (לא שטרג׳).
     *  תחיליות: ושטרך וַשַׁטְרַךְ, פשטרהא
     *  פַשַׁטְרְהָא (לא פַּשְׁטְרְהַא בדגש־
     *  פתיחה ופתח מדומים), בשטרך בַּשַׁטְרַךְ,
     *  לשטרך לַשַׁטְרַךְ, כשטרך כַּשַׁטְרַךְ,
     *  ובשטרך וּבַשַׁטְרַךְ (דגש הבי״ת נופל
     *  אחרי תנועת התחילית), פבשטרהא
     *  פַבַשַׁטְרְהָא, ולשטרך וַלַשַׁטְרַךְ,
     *  וכשטרך וַכַשַׁטְרַךְ (לא וַכַּ־),
     *  ובשטרכי וּבַשַׁטְרִכִי, פכשטרהא
     *  פַכַשַׁטְרְהָא, ופשטרך וַפַשַׁטְרַךְ,
     *  פפשטרהא פַפַשַׁטְרְהָא. שווא נח רק
     *  בצביר האמיתי של הטי״ת והרי״ש לפני הא/
     *  נא/כום/הום/כון/הון/כו/כומא/הומא, פתח
     *  רק בשי״ן הגזע, בתחילית ולפני ך, חיריק
     *  רק בכינוי י/כי/צ׳, דגש רק בכ״ף אחרי
     *  שווא נח ובתחילית ב/כ בראש מילה. רק גזע
     *  מדויק + כינוי מדויק: الشطر (החצי) אשטר,
     *  أشطر אשטר, شاطر (פקח) שאטר, شطارة/
     *  شطور/مشطور, انشطر/يشطر פועל, شطرنج/
     *  الشطرنج שחמט, שطرين/שطران/שطرة/שطرات,
     *  שטרני, שטרכש/שטרהאש/שטרש/שטריש/
     *  שטרכוש (שלילת ـش), שטרاً/שטרٌ/שטרا
     *  אינם נכנסים ונשמרים כמקודם.
     *  מחזיר {רגיל, מנוקד}. */
    private static String[] shatrForms(String clean) {
        if (clean == null || clean.isEmpty()) return null;
        if (clean.length() > 3
                && (clean.charAt(0) == 'و'
                    || clean.charAt(0) == 'ف')) {
            String[] inner = shatrForms(clean.substring(1));
            if (inner != null) {
                boolean waw = clean.charAt(0) == 'و';
                String nik = inner[1];
                // דגש־תחילה נופל אחרי תנועת התחילית:
                // וּבַשַׁטְרַךְ, וַכַשַׁטְרַךְ,
                // פַבַשַׁטְרְהָא (דגש בתחילית ב/כ)
                if (nik.length() > 2
                        && nik.charAt(2) == 'ּ'
                        && (nik.charAt(0) == 'ב'
                            || nik.charAt(0) == 'כ')) {
                    nik = nik.substring(0, 2)
                            + nik.substring(3);
                }
                // וּ רק לפני תחילית ב (ובשטרך), לא
                // לפני שי״ן הגזע עצמה (ושטרך וַ־)
                return new String[]{(waw ? "ו" : "פ") + inner[0],
                    (waw ? (inner[0].startsWith("ב")
                            ? "וּ" : "וַ")
                            : "פַ") + nik};
            }
        }
        String preP = "", preN = "", body = clean;
        if (clean.length() > 3
                && "بلك".indexOf(clean.charAt(0)) >= 0
                && clean.substring(1).startsWith("شطر")) {
            char p = clean.charAt(0);
            preP = p == 'ب' ? "ב" : p == 'ل' ? "ל" : "כ";
            preN = p == 'ب' ? "בַּ" : p == 'ل' ? "לַ" : "כַּ";
            body = clean.substring(1);
        }
        if (!body.startsWith("شطر")) return null;
        String suf = body.substring(3);
        // כינוי, סיומת רגילה, סיומת מנוקדת על
        // הרי״ש של הגזע (שַׁטְר בלי תנועה:
        // שַׁטְרִי, שַׁטְרַךְ, שַׁטְרְהָא);
        // ني אינו כינוי כאן (شطرني נשמר)
        String[][] pron = {
            {"هما", "הומא", "ְהוּמָא"},
            {"كما", "כומא", "ְכּוּמָא"},
            {"ها", "הא", "ְהָא"}, {"هم", "הום", "ְהוּם"},
            {"هن", "הון", "ְהוּן"}, {"نا", "נא", "ְנָא"},
            {"كم", "כום", "ְכּוּם"}, {"كن", "כון", "ְכּוּן"},
            {"كوا", "כו", "ְכּוּ"}, {"كو", "כו", "ְכּוּ"},
            {"كي", "כי", "ִכִי"}, {"كی", "כי", "ִכִי"},
            {"كי", "כי", "ִכִי"},
            {"ك", "ך", "ַךְ"},
            {"هو", "ו", "וּ"}, {"ه", "ו", "וּ"},
            {"و", "ו", "וּ"},
            {"ي", "י", "ִי"}, {"ى", "י", "ִי"},
            {"چ", "צ׳", "ִצ׳"}, {"ج", "צ׳", "ִצ׳"},
            {"", "", ""}};
        for (String[] pr : pron) {
            if (!suf.equals(pr[0])) continue;
            if (suf.isEmpty()) {
                return new String[]{preP + "שטר",
                    preN + "שַׁטְר"};
            }
            return new String[]{preP + "שטר" + pr[1],
                preN + "שַׁטְר" + pr[2]};
        }
        return null;
    }

    private static String shatrNikud(String arClean) {
        String[] f = shatrForms(arClean);
        return f == null ? null : f[1];
    }

    /** 59.8-translit: إزاء (ʾizāʾ, מול/לעומת) עם
     *  כינוי נדבק כפי ששרים, ותחילית ו/פ/ב/ל/כ
     *  וכפולות ו/פ+ב/ל/כ. הגזע איזא־/אִזָא־:
     *  חיריק קצר באליף (לא אַזָּא־ בפתח ודגש
     *  מדומים ולא אִיזָא־ בחיריק ארוך מדומה),
     *  קמץ ארוך בזי״ן, וההמזה הסופית נופלת
     *  כפי ששרים לפני כינוי (כמו لقاء לקא,
     *  لقائي לקאי לִקָאִי): إزاء/ازاء איזא
     *  אִזָא (לא אזא אַזַּא), إزائي/إزاءي/
     *  إزاءى איזאי אִזָאִי, إزاءك איזאך
     *  אִזָאךְ (לא אַזָּאך בלי שווא), إزاءكي/
     *  إزاءكی/إزاءكי איזאכי אִזָאכִי (לא
     *  איזאךי ולא חיריק לפני הכ״ף), إزاءه/
     *  إزاءهو/إزاءو איזאו אִזָאוּ (לא איזאהו),
     *  إزاءها איזאהא אִזָאהָא (לא אַזָּאהַא
     *  בפתח מדומה), إزاءنا אִזָאנָא, إزاءكم
     *  איזאכום אִזָאכוּם (בלי דגש בכ״ף אחרי
     *  קמץ), إزاءكن אִזָאכוּן, إزاءكو/إزاءكوا
     *  אִזָאכוּ, إزاءهم אִזָאהוּם, إزاءهن
     *  אִזָאהוּן, إزاءكما איזאכומא אִזָאכוּמָא
     *  (לא איזאכמא אַזָּאכַמַא) ו־إزاءهما
     *  איזאהומא אִזָאהוּמָא, إزاءچ/إزاءج
     *  איזאצ׳ אִזָאצ׳ (לא איזאג׳). תחיליות:
     *  ואיזאך וַאִזָאךְ (לא וָאזָאך), פאיזאהא
     *  פַאִזָאהָא (לא פָּאזָאהַא בדגש־פתיחה
     *  ופתח מדומים), באיזאך בַּאִזָאךְ,
     *  לאיזאך לַאִזָאךְ, כאיזאך כַּאִזָאךְ,
     *  ובאיזאך וּבַאִזָאךְ (דגש הבי״ת נופל
     *  אחרי תנועת התחילית), פבאיזאהא
     *  פַבַאִזָאהָא, ולאיזאך וַלַאִזָאךְ,
     *  וכאיזאך וַכַאִזָאךְ (לא וַכַּ־),
     *  ובאיזאכי וּבַאִזָאכִי, פכאיזאהא
     *  פַכַאִזָאהָא, ופאיזאך וַפַאִזָאךְ,
     *  פפאיזאהא פַפַאִזָאהָא. אין צביר אמיתי
     *  בגזע ולכן אין שווא כלל, פתח רק בתחילית,
     *  חיריק רק באליף הגזע ובסוף אי/כי, דגש
     *  רק בתחילית ב/כ בראש מילה. רק גזע מדויק
     *  (إزاء/ازاء, ו־إزائ/ازائ רק לפני י/ى) +
     *  כינוי מדויק: الإزاء אלאזא, أزياء/ازياء
     *  (בגדים) אזיא, إزار/ازار אזאר, إزالة/
     *  ازالة אזאלה, أزال אזאל, يزيل יזיל,
     *  مئزر מיזר, إزاءة/إزاءات/إزاءان/إزاءين,
     *  إزاءني, إزاءكش/إزاءهاش/إزاءش/إزاءيش/
     *  إزاءكوش (שלילת ـش), إزاءاً/إزاءٌ/إزاءا
     *  אינם נכנסים ונשמרים כמקודם (תנוין
     *  איזאון/איזאן מן המילון). מחזיר
     *  {רגיל, מנוקד}. */
    private static boolean izaStem(String s) {
        return s.startsWith("إزاء") || s.startsWith("ازاء")
                || s.startsWith("إزائ") || s.startsWith("ازائ");
    }

    private static String[] izaForms(String clean) {
        if (clean == null || clean.isEmpty()) return null;
        if (clean.length() > 4
                && (clean.charAt(0) == 'و'
                    || clean.charAt(0) == 'ف')) {
            String[] inner = izaForms(clean.substring(1));
            if (inner != null) {
                boolean waw = clean.charAt(0) == 'و';
                String nik = inner[1];
                // דגש־תחילה נופל אחרי תנועת התחילית:
                // וּבַאִזָאךְ, וַכַאִזָאךְ,
                // פַבַאִזָאהָא (דגש בתחילית ב/כ)
                if (nik.length() > 2
                        && nik.charAt(2) == 'ּ'
                        && (nik.charAt(0) == 'ב'
                            || nik.charAt(0) == 'כ')) {
                    nik = nik.substring(0, 2)
                            + nik.substring(3);
                }
                // וּ רק לפני תחילית ב (ובאיזאך), לא
                // לפני אליף הגזע עצמה (ואיזאך וַ־)
                return new String[]{(waw ? "ו" : "פ") + inner[0],
                    (waw ? (inner[0].startsWith("ב")
                            ? "וּ" : "וַ")
                            : "פַ") + nik};
            }
        }
        String preP = "", preN = "", body = clean;
        if (clean.length() > 4
                && "بلك".indexOf(clean.charAt(0)) >= 0
                && izaStem(clean.substring(1))) {
            char p = clean.charAt(0);
            preP = p == 'ب' ? "ב" : p == 'ل' ? "ל" : "כ";
            preN = p == 'ب' ? "בַּ" : p == 'ل' ? "לַ" : "כַּ";
            body = clean.substring(1);
        }
        if (!izaStem(body)) return null;
        String suf = body.substring(4);
        // ئ רק לפני י/ى (إزائي), לא גזע לפני כינוי
        // אחר; ني אינו כינוי כאן (إزاءني נשמר)
        if (body.charAt(3) == 'ئ'
                && !suf.equals("ي") && !suf.equals("ى")) {
            return null;
        }
        // כינוי, סיומת רגילה, סיומת מנוקדת על
        // הגזע איזא/אִזָא (ההמזה נופלת: אִזָאִי,
        // אִזָאךְ, אִזָאהָא בלי שווא/פתח/דגש)
        String[][] pron = {
            {"هما", "הומא", "הוּמָא"},
            {"كما", "כומא", "כוּמָא"},
            {"ها", "הא", "הָא"}, {"هم", "הום", "הוּם"},
            {"هن", "הון", "הוּן"}, {"نا", "נא", "נָא"},
            {"كم", "כום", "כוּם"}, {"كن", "כון", "כוּן"},
            {"كوا", "כו", "כוּ"}, {"كو", "כו", "כוּ"},
            {"كي", "כי", "כִי"}, {"كی", "כי", "כִי"},
            {"كי", "כי", "כִי"},
            {"ك", "ך", "ךְ"},
            {"هو", "ו", "וּ"}, {"ه", "ו", "וּ"},
            {"و", "ו", "וּ"},
            {"ي", "י", "ִי"}, {"ى", "י", "ִי"},
            {"چ", "צ׳", "צ׳"}, {"ج", "צ׳", "צ׳"},
            {"", "", ""}};
        for (String[] pr : pron) {
            if (!suf.equals(pr[0])) continue;
            return new String[]{preP + "איזא" + pr[1],
                preN + "אִזָא" + pr[2]};
        }
        return null;
    }

    private static String izaNikud(String arClean,
            boolean hasTanwin) {
        // תנוין אינו נכנס: إزاءٌ איזאון נשמר בשלד,
        // לא אִזָא בלי ה־ון
        if (hasTanwin) return null;
        String[] f = izaForms(arClean);
        return f == null ? null : f[1];
    }

    /** تلقاء (tilqāʾ, מול/נגד) עם כינוי נדבק
     *  כפי ששרים, ותחילית ו/פ/ב/ל/כ וכפולות
     *  ו/פ+ב/ל/כ. הגזע תלקא־/תִּלְקָא־: חיריק
     *  קצר בת״ו (לא תַּלְקַא־ בפתח מדומה ולא
     *  תִילְקָא־ בחיריק ארוך מדומה), שווא נח
     *  רק בלמ״ד בצביר האמיתי תִלְקָא, קמץ
     *  ארוך בקו״ף, וההמזה הסופית נופלת כפי
     *  ששרים לפני כינוי (כמו إزاء איזא
     *  אִזָא, لقاء לקא לִקָא): تلقاء תלקא
     *  תִּלְקָא (לא תַּלְקַא), تلقائي/تلقاءي/
     *  تلقاءى תלקאי תִּלְקָאִי (אותה הגייה
     *  גם לתואר تلقائي), تلقاءك תלקאך
     *  תִּלְקָאךְ (לא תַּלְקָאך בלי שווא),
     *  تلقاءكي/تلقاءكی/تلقاءكי תלקאכי
     *  תִּלְקָאכִי (לא תלקאךי ולא חיריק לפני
     *  הכ״ף), تلقاءه/تلقاءهو/تلقاءو תלקאו
     *  תִּלְקָאוּ (לא תלקאהו), تلقاءها
     *  תלקאהא תִּלְקָאהָא (לא תַּלְקָאהַא
     *  בפתח מדומה), تلقاءنا תִּלְקָאנָא,
     *  تلقاءكم תלקאכום תִּלְקָאכוּם (בלי
     *  דגש בכ״ף אחרי קמץ), تلقاءكن
     *  תִּלְקָאכוּן, تلقاءكو/تلقاءكوا
     *  תִּלְקָאכוּ, تلقاءهم תִּלְקָאהוּם,
     *  تلقاءهن תִּלְקָאהוּן, تلقاءكما
     *  תלקאכומא תִּלְקָאכוּמָא (לא תלקאכמא
     *  תַּלְקָאכַמַא) ו־تلقاءهما תלקאהומא
     *  תִּלְקָאהוּמָא, تلقاءچ/تلقاءج תלקאצ׳
     *  תִּלְקָאצ׳ (לא תלקאג׳). תחיליות: דגש
     *  הת״ו נופל אחרי תנועת התחילית כמו
     *  تحت (וַתַחְתַּךְ): וتلقاءك ותלקאך
     *  וַתִלְקָאךְ, فتلقاءها פתלקאהא
     *  פַתִלְקָאהָא (לא פַּתְלְקָאהַא בדגש־
     *  פתיחה ושווא מדומים), بتلقاءك בתלקאך
     *  בַּתִלְקָאךְ, لتلقاءك לתלקאך
     *  לַתִלְקָאךְ, كتلقاءك כתלקאך
     *  כַּתִלְקָאךְ, وبتلقاءكي ובתלקאכי
     *  וּבַתִלְקָאכִי (דגש הבי״ת נופל אחרי
     *  תנועת התחילית), فبتلقاءها פבתלקאהא
     *  פַבַתִלְקָאהָא, ولتلقاءك ולתלקאך
     *  וַלַתִלְקָאךְ, وكتلقاءك וכתלקאך
     *  וַכַתִלְקָאךְ (לא וַכַּ־), وفتلقاءك
     *  ופתלקאך וַפַתִלְקָאךְ, ففتلقاءها
     *  פפתלקאהא פַפַתִלְקָאהָא. שווא רק
     *  בלמ״ד הגזע ובסוף ךְ, פתח רק
     *  בתחילית, חיריק רק בת״ו הגזע ובסוף
     *  אי/כי, דגש רק בת״ו בראש מילה ובתחילית
     *  ב/כ בראש מילה. רק גזע מדויק (تلقاء,
     *  ו־تلقائ רק לפני י/ى) + כינוי מדויק:
     *  التلقاء אתלקא, تلقائية/تلقائيا/
     *  التلقائية/تلقائيات, لقاء/لقائي/لقاءك,
     *  ملتقى/التقاء/التقائي/يلتقي, تلقيني/
     *  تلقين/تلقف/تلقيح, تلقاءني,
     *  تلقاءكش/تلقاءهاش/تلقاءش/تلقاءيش/
     *  تلقاءكوش (שלילת ـش), تلقاءاً/تلقاءٌ/
     *  تلقاءا, تلقاءات/تلقاءان/تلقاءين,
     *  تلقاة/تلقاك/تلقا אינם נכנסים
     *  ונשמרים כמקודם (תנוין תלקאון/תלקאן
     *  מן המילון). מחזיר {רגיל, מנוקד}. */
    private static boolean tilqaStem(String s) {
        return s.startsWith("تلقاء")
                || s.startsWith("تلقائ");
    }

    private static String[] tilqaForms(String clean) {
        if (clean == null || clean.isEmpty()) return null;
        if (clean.length() > 4
                && (clean.charAt(0) == 'و'
                    || clean.charAt(0) == 'ف')) {
            String[] inner = tilqaForms(clean.substring(1));
            if (inner != null) {
                boolean waw = clean.charAt(0) == 'و';
                String nik = inner[1];
                // דגש־תחילה נופל אחרי תנועת התחילית:
                // וַתִלְקָאךְ (דגש הת״ו),
                // וּבַתִלְקָאכִי, וַכַתִלְקָאךְ,
                // פַבַתִלְקָאהָא (דגש בתחילית ב/כ)
                if (nik.length() > 2
                        && nik.charAt(2) == 'ּ'
                        && (nik.charAt(0) == 'ב'
                            || nik.charAt(0) == 'כ'
                            || nik.charAt(0) == 'ת')) {
                    nik = nik.substring(0, 2)
                            + nik.substring(3);
                }
                // וּ רק לפני תחילית ב (ובתלקאכי), לא
                // לפני ת״ו הגזע עצמה (ותלקאך וַ־)
                return new String[]{(waw ? "ו" : "פ") + inner[0],
                    (waw ? (inner[0].startsWith("ב")
                            ? "וּ" : "וַ")
                            : "פַ") + nik};
            }
        }
        String preP = "", preN = "", body = clean;
        if (clean.length() > 4
                && "بلك".indexOf(clean.charAt(0)) >= 0
                && tilqaStem(clean.substring(1))) {
            char p = clean.charAt(0);
            preP = p == 'ب' ? "ב" : p == 'ل' ? "ל" : "כ";
            preN = p == 'ب' ? "בַּ" : p == 'ل' ? "לַ" : "כַּ";
            body = clean.substring(1);
        }
        if (!tilqaStem(body)) return null;
        String suf = body.substring(5);
        // ئ רק לפני י/ى (تلقائي), לא גזע לפני כינוי
        // אחר; ني אינו כינוי כאן (تلقاءني נשמר)
        if (body.charAt(4) == 'ئ'
                && !suf.equals("ي") && !suf.equals("ى")) {
            return null;
        }
        // כינוי, סיומת רגילה, סיומת מנוקדת על
        // הגזע תלקא/תִּלְקָא (ההמזה נופלת:
        // תִּלְקָאִי, תִּלְקָאךְ, תִּלְקָאהָא
        // בלי שווא/פתח/דגש מדומים; אחרי תחילית
        // דגש הת״ו נופל: בַּתִלְקָאךְ)
        String[][] pron = {
            {"هما", "הומא", "הוּמָא"},
            {"كما", "כומא", "כוּמָא"},
            {"ها", "הא", "הָא"}, {"هم", "הום", "הוּם"},
            {"هن", "הון", "הוּן"}, {"نا", "נא", "נָא"},
            {"كم", "כום", "כוּם"}, {"كن", "כון", "כוּן"},
            {"كوا", "כו", "כוּ"}, {"كو", "כו", "כוּ"},
            {"كي", "כי", "כִי"}, {"كی", "כי", "כִי"},
            {"كי", "כי", "כִי"},
            {"ك", "ך", "ךְ"},
            {"هو", "ו", "וּ"}, {"ه", "ו", "וּ"},
            {"و", "ו", "וּ"},
            {"ي", "י", "ִי"}, {"ى", "י", "ִי"},
            {"چ", "צ׳", "צ׳"}, {"ج", "צ׳", "צ׳"},
            {"", "", ""}};
        for (String[] pr : pron) {
            if (!suf.equals(pr[0])) continue;
            return new String[]{preP + "תלקא" + pr[1],
                preN + (preP.isEmpty()
                        ? "תִּלְקָא" : "תִלְקָא") + pr[2]};
        }
        return null;
    }

    private static String tilqaNikud(String arClean,
            boolean hasTanwin) {
        // תנוין אינו נכנס: تلقاءٌ תלקאון נשמר בשלד,
        // לא תִּלְקָא בלי ה־ון
        if (hasTanwin) return null;
        String[] f = tilqaForms(arClean);
        return f == null ? null : f[1];
    }

    /** لدن (ladun, אצל/ליד) עם כינוי נדבק כפי
     *  ששרים, ותחילית ו/פ/ב/ל/כ וכפולות
     *  ו/פ+ב/ל/כ. הגזע לדונ־/לַדוּנ־: פתח
     *  בלמ״ד, שורוק קצר בדל״ת (لَدُنْ לדון
     *  לַדוּן בכתיב מנוקד), ותנועת הכינוי על
     *  הנו״ן כמו دونك דוּנַךְ ו־عندك
     *  עִנְדַךְ: لدني/لدنى לדוני לַדוּנִּי
     *  (דגש נו״ן אמיתי כמו مني מִנִּי
     *  ו־لَدُنِّي, לא לדני לַדְנִי), لدنا
     *  לדונא לַדוּנָּא (נו״ן הכינוי נטמעת
     *  כמו من لدنا, לא לדנא לִדַּנָא),
     *  لدننا לדוננא לַדוּנְנָא (כתיב מפורש
     *  בשתי נו״נין), لدنك לדונך לַדוּנַךְ
     *  (לא לדנך לַדְנְך בשווא מדומה),
     *  لدنكي/لدنكی/لدنكي לדונכי לַדוּנִכִי
     *  (לא לדנכי לַדְנְכִּי), لدنه/لدنهو/لدنو
     *  לדונו לַדוּנוּ (לא לדנהו), لدنها
     *  לדונהא לַדוּנְהָא (לא ־הַא בפתח
     *  מדומה), لدنكم לדונכום לַדוּנְכּוּם
     *  (דגש בכ״ף אחרי שווא נח), لدنكن/لدنكو/
     *  لدنكوا לַדוּנְכּוּן/לַדוּנְכּוּ, لدنهم/
     *  لدنهن לַדוּנְהוּם/לַדוּנְהוּן, لدنكما
     *  לדונכומא לַדוּנְכּוּמָא (לא לדנכמא
     *  לַדְנְכְּמַא) ו־لدنهما לדונהומא
     *  לַדוּנְהוּמָא, لدنچ/لدنج לדונצ׳
     *  לַדוּנִצ׳ (לא לדנג׳). תחיליות:
     *  ولدنك ולדונך וַלַדוּנַךְ, فلدنها
     *  פלדונהא פַלַדוּנְהָא (לא פַּלְדְּנְהַא
     *  בדגש־פתיחה ושווא מדומים), بلدنك
     *  בלדונך בַּלַדוּנַךְ, للدنك ללדונך
     *  לַלַדוּנַךְ, كلدنك כלדונך
     *  כַּלַדוּנַךְ, وبلدنكي ובלדונכי
     *  וּבַלַדוּנִכִי (דגש הבי״ת נופל אחרי
     *  תנועת התחילית), فبلدنها פבלדונהא
     *  פַבַלַדוּנְהָא, وللدنك וללדונך
     *  וַלַלַדוּנַךְ, وكلدنك וכלדונך
     *  וַכַלַדוּנַךְ (לא וַכַּ־), وفلدنك
     *  ופלדונך וַפַלַדוּנַךְ, ففلدنها
     *  פפלדונהא פַפַלַדוּנְהָא. שווא נח רק
     *  בצביר האמיתי של הנו״ן לפני הא/נא/
     *  כום/הום/כון/הון/כו/כומא/הומא, פתח רק
     *  בלמ״ד הגזע, בתחילית ולפני ך, חיריק
     *  רק בכינוי י/כי/צ׳, דגש רק בנו״ן של
     *  י/א (הטמעה אמיתית), בכ״ף אחרי שווא
     *  נח ובתחילית ב/כ בראש מילה. רק גזע
     *  מדויק + כינוי מדויק, ואין סיומת ריקה:
     *  لدن חשופה לדן לַדַן ו־ولدن/بلدن/
     *  للدن/كلدن, لدى/لديك/لدينا (לדא/לדיך/
     *  לדינא), الدنيا/لدنيا (אדוניא/לדוניא),
     *  لدونك (ל+دونك), لدين/لدينك, لندن,
     *  لادن, اللدن, لدنة/لدنات/لدنان/لدنين,
     *  لدنني, لدنكش/لدنهاش/لدنش/لدنيش/
     *  لدنكوش (שלילת ـش), لدناً/لدنٌ/لدنٍ
     *  אינם נכנסים ונשמרים כמקודם (תנוין
     *  לדנן/לדנון/לדנין; لدناً נחסם גם
     *  ב־translitWord כי כתיבו לדنا).
     *  מחזיר {רגיל, מנוקד}. */
    private static String[] ladunForms(String clean) {
        if (clean == null || clean.isEmpty()) return null;
        if (clean.length() > 4
                && (clean.charAt(0) == 'و'
                    || clean.charAt(0) == 'ف')) {
            String[] inner = ladunForms(clean.substring(1));
            if (inner != null) {
                boolean waw = clean.charAt(0) == 'و';
                String nik = inner[1];
                // דגש־תחילה נופל אחרי תנועת התחילית:
                // וּבַלַדוּנִכִי, וַכַלַדוּנַךְ,
                // פַבַלַדוּנְהָא (דגש בתחילית ב/כ)
                if (nik.length() > 2
                        && nik.charAt(2) == 'ּ'
                        && (nik.charAt(0) == 'ב'
                            || nik.charAt(0) == 'כ')) {
                    nik = nik.substring(0, 2)
                            + nik.substring(3);
                }
                // וּ רק לפני תחילית ב (ובלדונכי), לא
                // לפני למ״ד הגזע עצמה (ולדונך וַ־)
                return new String[]{(waw ? "ו" : "פ") + inner[0],
                    (waw ? (inner[0].startsWith("ב")
                            ? "וּ" : "וַ")
                            : "פַ") + nik};
            }
        }
        String preP = "", preN = "", body = clean;
        if (clean.length() > 4
                && "بلك".indexOf(clean.charAt(0)) >= 0
                && clean.substring(1).startsWith("لدن")) {
            char p = clean.charAt(0);
            preP = p == 'ب' ? "ב" : p == 'ل' ? "ל" : "כ";
            preN = p == 'ب' ? "בַּ" : p == 'ل' ? "לַ" : "כַּ";
            body = clean.substring(1);
        }
        if (!body.startsWith("لدن")) return null;
        String suf = body.substring(3);
        // כינוי, סיומת רגילה, סיומת מנוקדת על
        // הנו״ן של הגזע (לדונ/לַדוּנ בלי תנועה:
        // לַדוּנִּי, לַדוּנָּא, לַדוּנַךְ,
        // לַדוּנְהָא); ني/ين אינם כינוי כאן
        // ואין סיומת ריקה (لدن חשופה נשמרת)
        String[][] pron = {
            {"هما", "הומא", "ְהוּמָא"},
            {"كما", "כומא", "ְכּוּמָא"},
            {"ها", "הא", "ְהָא"}, {"هم", "הום", "ְהוּם"},
            {"هن", "הון", "ְהוּן"}, {"نا", "נא", "ְנָא"},
            {"كم", "כום", "ְכּוּם"}, {"كن", "כון", "ְכּוּן"},
            {"كوا", "כו", "ְכּוּ"}, {"كو", "כו", "ְכּוּ"},
            {"كي", "כי", "ִכִי"}, {"كی", "כי", "ִכִי"},
            {"كי", "כי", "ִכִי"},
            {"ك", "ך", "ַךְ"},
            {"هو", "ו", "וּ"}, {"ه", "ו", "וּ"},
            {"و", "ו", "וּ"},
            {"ي", "י", "ִּי"}, {"ى", "י", "ִּי"},
            {"ا", "א", "ָּא"},
            {"چ", "צ׳", "ִצ׳"}, {"ج", "צ׳", "ִצ׳"}};
        for (String[] pr : pron) {
            if (!suf.equals(pr[0])) continue;
            return new String[]{preP + "לדונ" + pr[1],
                preN + "לַדוּנ" + pr[2]};
        }
        return null;
    }

    private static String ladunNikud(String arClean,
            boolean hasTanwin) {
        // תנוין אינו נכנס: لدنٌ לדנון נשמר בשלד,
        // לא לַדוּנ בלי ה־ון; لدناً לדנן כמוהו
        if (hasTanwin) return null;
        String[] f = ladunForms(arClean);
        return f == null ? null : f[1];
    }

    /** قرب (qurb, קרבה/ליד) עם כינוי נדבק כפי
     *  ששרים, ותחילית ו/פ/ב/ל/כ וכפולות
     *  ו/פ+ב/ל/כ. הגזע קרב־/קֻרְב־: קובוץ
     *  קצר בקו״ף בלי ו״ו בכתיב הרגיל (העוגן
     *  הקיים قربك קרבך קֻרְבַּךְ, לא קורבך),
     *  שווא נח רק ברי״ש הצביר האמיתי, ותנועת
     *  הכינוי על הבי״ת כמו جنبך גַ׳נְבַּךְ:
     *  قربي קרבי קֻרְבִּי (לא קַרְבִּי
     *  בפתח מדומה; قربى ב־ى שם qurbā קרבא
     *  נשמר, לא כינוי), قربك קרבך
     *  קֻרְבַּךְ, قربكي/قربكی/قربكי קרבכי
     *  קֻרְבִּכִי (לא קַרְבְּכִּי בשווא ודגש
     *  מדומים בכ״ף), قربه/قربهو/قربو קרבו
     *  קֻרְבּוּ (לא קרבהו קַרֵּבָהוּ בצירה
     *  מדומה), قربها קרבהא קֻרְבְּהָא (לא
     *  קַרֵּבְּהָא), قربنا קרבנא קֻרְבְּנָא,
     *  قربكم קרבכום קֻרְבְּכּוּם (דגש בכ״ף
     *  אחרי שווא נח), قربكن/قربكو/قربكوا
     *  קֻרְבְּכּוּן/קֻרְבְּכּוּ, قربهم/قربهن
     *  קֻרְבְּהוּם/קֻרְבְּהוּן, قربكما קרבכומא
     *  קֻרְבְּכּוּמָא (לא קַרְבְּכוּמַא) ו־قربهما
     *  קרבהומא קֻרְבְּהוּמָא, قربچ/قربج קרבצ׳
     *  קֻרְבִּצ׳ (לא קרבג׳). תחיליות:
     *  وقربك וקרבך וַקֻרְבַּךְ (לא וקורבך
     *  וַקוּרַבְך), فقربها פקרבהא פַקֻרְבְּהָא
     *  (לא פַּ־ בדגש־פתיחה מדומה), بقربك בקרבך
     *  בַּקֻרְבַּךְ, لقربك לקרבך לַקֻרְבַּךְ,
     *  كقربك כקרבך כַּקֻרְבַּךְ, وبقربكي ובקרבכי
     *  וּבַקֻרְבִּכִי (דגש הבי״ת נופל אחרי
     *  תנועת התחילית), فبقربها פבקרבהא
     *  פַבַקֻרְבְּהָא, ولقربك ולקרבך
     *  וַלַקֻרְבַּךְ, وكقربك וכקרבך וַכַקֻרְבַּךְ
     *  (לא וַכַּ־), وفقربك ופקרבך וַפַקֻרְבַּךְ,
     *  ففقربها פפקרבהא פַפַקֻרְבְּהָא. שווא נח
     *  רק ברי״ש הגזע ובבי״ת לפני הא/נא/כום/
     *  הום/כון/הון/כו/כומא/הומא, פתח רק
     *  בתחילית ולפני ך, חיריק רק בכינוי
     *  י/כי/צ׳, קובוץ רק בקו״ף הגזע, דגש רק
     *  בבי״ת הגזע אחרי שווא נח, בכ״ף אחרי
     *  שווא נח ובתחילית ב/כ בראש מילה.
     *  דו־משמעות הפועל: قربَ (qaruba/qariba,
     *  התקרב) עומד בלי מושא ועם من/إلى, וצורות
     *  הפועל המובהקות אינן נכנסות — قربني
     *  קרבני קַרִּבְנִי (מושא ـني של قرّב),
     *  قربت/قربتم/قربوا/قربون, يقرب/تقرب/
     *  اقترب/يتقرب, ומנוקד־פועל בערבית
     *  (قَرَّبَكَ/قَرِّبِي) חסום בניקוד. כינוי
     *  שייכות אחרי قرب נקרא קרבה/ליד כמו
     *  בעוגן قربك וכמו جنبها/بعدها/قبلها,
     *  ובתחילית ב/ל/כ (بقربك) זו הקריאה
     *  היחידה; בלי ניקוד בערבית قرّב+כינוי
     *  (قربي مني) ייקרא קרבי קֻרְבִּי בכתיב
     *  הרגיל בלי שינוי. רק גזע מדויק + כינוי
     *  מדויק, ואין סיומת ריקה: قرب חשופה
     *  קורב קוּרְב ו־وقرب/بقرب/لقرب/كقرب,
     *  قريب/قريبي, أقرب/الأقرب, تقرب, قربان/
     *  قربانك, مقرب/مقربك, القرب/بالقرب/
     *  والقرب, القربى, قربة/قربات/القربة/
     *  قربتين, قرباء, هقرب/هقربك,
     *  قربكش/قربهااش/قربش/قربييش/قربكوش
     *  (שלילת ـش), قرباً/قربٌ/قربٍ/قربا אינם
     *  נכנסים ונשמרים כמקודם (תנוין קרבן/
     *  קורבון/קורבין). מחזיר {רגיל, מנוקד}. */
    private static String[] qurbForms(String clean) {
        if (clean == null || clean.isEmpty()) return null;
        if (clean.length() > 4
                && (clean.charAt(0) == 'و'
                    || clean.charAt(0) == 'ف')) {
            String[] inner = qurbForms(clean.substring(1));
            if (inner != null) {
                boolean waw = clean.charAt(0) == 'و';
                String nik = inner[1];
                // דגש־תחילה נופל אחרי תנועת התחילית:
                // וּבַקֻרְבִּכִי, וַכַקֻרְבַּךְ,
                // פַבַקֻרְבְּהָא (דגש בתחילית ב/כ)
                if (nik.length() > 2
                        && nik.charAt(2) == 'ּ'
                        && (nik.charAt(0) == 'ב'
                            || nik.charAt(0) == 'כ')) {
                    nik = nik.substring(0, 2)
                            + nik.substring(3);
                }
                // וּ רק לפני תחילית ב (ובקרבכי), לא
                // לפני קו״ף הגזע עצמה (וקרבך וַ־)
                return new String[]{(waw ? "ו" : "פ") + inner[0],
                    (waw ? (inner[0].startsWith("ב")
                            ? "וּ" : "וַ")
                            : "פַ") + nik};
            }
        }
        String preP = "", preN = "", body = clean;
        if (clean.length() > 4
                && "بلك".indexOf(clean.charAt(0)) >= 0
                && clean.substring(1).startsWith("قرب")) {
            char p = clean.charAt(0);
            preP = p == 'ب' ? "ב" : p == 'ل' ? "ל" : "כ";
            preN = p == 'ب' ? "בַּ" : p == 'ل' ? "לַ" : "כַּ";
            body = clean.substring(1);
        }
        if (!body.startsWith("قرب")) return null;
        String suf = body.substring(3);
        // כינוי, סיומת רגילה, סיומת מנוקדת על
        // הבי״ת של הגזע (קרב/קֻרְב בלי תנועה:
        // קֻרְבִּי, קֻרְבַּךְ, קֻרְבְּהָא);
        // ني/ت/وا/ى אינם כינוי כאן ואין סיומת
        // ריקה (قرب חשופה ו־قربى נשמרות)
        String[][] pron = {
            {"هما", "הומא", "ְּהוּמָא"},
            {"كما", "כומא", "ְּכּוּמָא"},
            {"ها", "הא", "ְּהָא"}, {"هم", "הום", "ְּהוּם"},
            {"هن", "הון", "ְּהוּן"}, {"نا", "נא", "ְּנָא"},
            {"كم", "כום", "ְּכּוּם"}, {"كن", "כון", "ְּכּוּן"},
            {"كوا", "כו", "ְּכּוּ"}, {"كو", "כו", "ְּכּוּ"},
            {"كي", "כי", "ִּכִי"}, {"كی", "כי", "ִּכִי"},
            {"كי", "כי", "ִּכִי"},
            {"ك", "ך", "ַּךְ"},
            {"هو", "ו", "ּוּ"}, {"ه", "ו", "ּוּ"},
            {"و", "ו", "ּוּ"},
            {"ي", "י", "ִּי"},
            {"چ", "צ׳", "ִּצ׳"}, {"ج", "צ׳", "ִּצ׳"}};
        for (String[] pr : pron) {
            if (!suf.equals(pr[0])) continue;
            return new String[]{preP + "קרב" + pr[1],
                preN + "קֻרְב" + pr[2]};
        }
        return null;
    }

    private static String qurbNikud(String arClean,
            boolean blocked) {
        // תנוין אינו נכנס: قربٌ קורבון נשמר בשלד,
        // לא קֻרְב בלי ה־ון; ומנוקד־פועל בערבית
        // (قَ/قِ/רّ: قَرَّبَكَ/قَرِّبِي) אינו
        // נדרס לקרבה, נשמר כמקודם
        if (blocked) return null;
        String[] f = qurbForms(arClean);
        return f == null ? null : f[1];
    }

    /** حسب (ḥasb, די/מספיק ל־) עם כינוי נדבק
     *  כפי ששרים, ותחילית ו/פ/ב/ל/כ וכפולות
     *  ו/פ+ב/ל/כ. הגזע חסב־/חַסְב־: פתח בחי״ת,
     *  שווא נח רק בסמ״ך הצביר האמיתי, ותנועת
     *  הכינוי על הבי״ת כמו جنبך גַ׳נְבַּךְ
     *  ו־قربك קֻרְבַּךְ: حسبي/حسبى חסבי
     *  חַסְבִּי (העוגן حسبي الله חסבי אללה),
     *  حسبك חסבך חַסְבַּךְ (לא חַסְבְּך בשווא
     *  מדומה, העוגן حسبك كافي), حسبكي/
     *  حسبكی/حسبكי חסבכי חַסְבִּכִי (לא
     *  חַסְבְּכִּי ולא חסבך בלי כי), حسبه/
     *  حسبهو/حسبو חסבו חַסְבּוּ (לא חסבהו),
     *  حسبها חסבהא חַסְבְּהָא (לא ־הַא בפתח
     *  מדומה), حسبنا חסבנא חַסְבְּנָא (העוגן
     *  حسبنا الله), حسبكم חסבכום
     *  חַסְבְּכּוּם (דגש בכ״ף אחרי שווא נח),
     *  حسبكن/حسبكو/حسبكوا חַסְבְּכּוּן/
     *  חַסְבְּכּוּ, حسبهم/حسبهن חסבהום/
     *  חסבהון חַסְבְּהוּם/חַסְבְּהוּן, حسبكما
     *  חסבכומא חַסְבְּכּוּמָא (לא חסבכמא
     *  חַסְבְּכְּמַא) ו־حسبهما חסבהומא
     *  חַסְבְּהוּמָא, حسبچ/حسبج חסבצ׳
     *  חַסְבִּצ׳ (לא חַסְבְּצ׳). תחיליות:
     *  وحسبك וחסבך וַחַסְבַּךְ, فحسبها פחסבהא
     *  פַחַסְבְּהָא (לא פַּחְסְ־ בדגש־פתיחה
     *  ושווא מדומים), بحسبك בחסבך
     *  בַּחַסְבַּךְ (לא בַּחְסְבְּך), لحسبك
     *  לחסבך לַחַסְבַּךְ, كحسبك כחסבך
     *  כַּחַסְבַּךְ, وبحسبكي ובחסבכי
     *  וּבַחַסְבִּכִי (דגש הבי״ת נופל אחרי
     *  תנועת התחילית), فبحسبها פבחסבהא
     *  פַבַחַסְבְּהָא, ولحسبك ולחסבך
     *  וַלַחַסְבַּךְ, وكحسبك וכחסבך
     *  וַכַחַסְבַּךְ (לא וַכַּ־), وفحسبك
     *  ופחסבך וַפַחַסְבַּךְ, ففحسبها פפחסבהא
     *  פַפַחַסְבְּהָא. שווא נח רק בסמ״ך הגזע
     *  ובבי״ת לפני הא/נא/כום/הום/כון/הון/כו/
     *  כומא/הומא, פתח רק בחי״ת הגזע, בתחילית
     *  ולפני ך, חיריק רק בכינוי י/כי/צ׳, דגש
     *  רק בבי״ת הגזע אחרי שווא נח, בכ״ף אחרי
     *  שווא נח ובתחילית ב/כ בראש מילה.
     *  דו־משמעות הפועל: حسبَ/حسبِ (חשב/ספר)
     *  לוקח מושא ـني וצורותיו המובהקות אינן
     *  נכנסות — حسبني חסבני, حسبت/حسبتم/
     *  حسبوا/حسبون, يحسب/تحسب/نحسب, هحسب
     *  (עתיד מצרי), ומנוקד־פועל בערבית
     *  (حَسَبَكَ/حَسِبَكَ/حَسَّبَكَ, סמ״ך
     *  בפתח/חיריק/שדה) חסום בניקוד. כינוי
     *  שייכות אחרי حسب נקרא די/מספיק כמו
     *  בעוגנים حسبي الله/حسبك كافي/حسبنا
     *  الله וכמו جنبها/بعدها, ובתחילית ב/ל/כ
     *  (بحسبك לפי־) זו הקריאה היחידה; בלי
     *  ניקוד בערבית حسب+כינוי כמושא פועל
     *  ייקרא חסב־ בכתיב הרגיל בלי שינוי.
     *  רק גזע מדויק + כינוי מדויק, ואין סיומת
     *  ריקה: حسب חשופה חסב חַסְב ו־وحسب/
     *  فحسب/بحسب/لحسب/كحسب, حساب/حسابي/
     *  حسابك, حسبان, حاسب, محسوب, الحسب,
     *  حسبكش/حسبهااش/حسبش/حسبييش/حسبكوش
     *  (שלילת ـش), حسباً/حسبٌ/حسبٍ/حسبا אינם
     *  נכנסים ונשמרים כמקודם (תנוין חסבן/
     *  חסבון). מחזיר {רגיל, מנוקד}. */
    private static String[] hasbForms(String clean) {
        if (clean == null || clean.isEmpty()) return null;
        if (clean.length() > 4
                && (clean.charAt(0) == 'و'
                    || clean.charAt(0) == 'ف')) {
            String[] inner = hasbForms(clean.substring(1));
            if (inner != null) {
                boolean waw = clean.charAt(0) == 'و';
                String nik = inner[1];
                // דגש־תחילה נופל אחרי תנועת התחילית:
                // וּבַחַסְבִּכִי, וַכַחַסְבַּךְ,
                // פַבַחַסְבְּהָא (דגש בתחילית ב/כ)
                if (nik.length() > 2
                        && nik.charAt(2) == 'ּ'
                        && (nik.charAt(0) == 'ב'
                            || nik.charAt(0) == 'כ')) {
                    nik = nik.substring(0, 2)
                            + nik.substring(3);
                }
                // וּ רק לפני תחילית ב (ובחסבכי), לא
                // לפני חי״ת הגזע עצמה (וחסבך וַ־)
                return new String[]{(waw ? "ו" : "פ") + inner[0],
                    (waw ? (inner[0].startsWith("ב")
                            ? "וּ" : "וַ")
                            : "פַ") + nik};
            }
        }
        String preP = "", preN = "", body = clean;
        if (clean.length() > 4
                && "بلك".indexOf(clean.charAt(0)) >= 0
                && clean.substring(1).startsWith("حسب")) {
            char p = clean.charAt(0);
            preP = p == 'ب' ? "ב" : p == 'ل' ? "ל" : "כ";
            preN = p == 'ب' ? "בַּ" : p == 'ل' ? "לַ" : "כַּ";
            body = clean.substring(1);
        }
        if (!body.startsWith("حسب")) return null;
        String suf = body.substring(3);
        // כינוי, סיומת רגילה, סיומת מנוקדת על
        // הבי״ת של הגזע (חסב/חַסְב בלי תנועה:
        // חַסְבִּי, חַסְבַּךְ, חַסְבְּהָא);
        // ني/ت/وا אינם כינוי כאן ואין סיומת
        // ריקה (حسب חשופה נשמרת)
        String[][] pron = {
            {"هما", "הומא", "ְּהוּמָא"},
            {"كما", "כומא", "ְּכּוּמָא"},
            {"ها", "הא", "ְּהָא"}, {"هم", "הום", "ְּהוּם"},
            {"هن", "הון", "ְּהוּן"}, {"نا", "נא", "ְּנָא"},
            {"كم", "כום", "ְּכּוּם"}, {"كن", "כון", "ְּכּוּן"},
            {"كوا", "כו", "ְּכּוּ"}, {"كو", "כו", "ְּכּוּ"},
            {"كي", "כי", "ִּכִי"}, {"كی", "כי", "ִּכִי"},
            {"كי", "כי", "ִּכִי"},
            {"ك", "ך", "ַּךְ"},
            {"هو", "ו", "ּוּ"}, {"ه", "ו", "ּוּ"},
            {"و", "ו", "ּוּ"},
            {"ي", "י", "ִּי"}, {"ى", "י", "ִּי"},
            {"چ", "צ׳", "ִּצ׳"}, {"ج", "צ׳", "ִּצ׳"}};
        for (String[] pr : pron) {
            if (!suf.equals(pr[0])) continue;
            return new String[]{preP + "חסב" + pr[1],
                preN + "חַסְב" + pr[2]};
        }
        return null;
    }

    private static String hasbNikud(String arClean,
            boolean blocked) {
        // תנוין אינו נכנס: حسبٌ חסבון נשמר בשלד,
        // לא חַסְב בלי ה־ון; ומנוקד־פועל בערבית
        // (سَ/سِ/سّ: حَسَبَكَ/حَسَّبَكَ) אינו
        // נדרס לדי/מספיק, נשמר כמקודם
        if (blocked) return null;
        String[] f = hasbForms(arClean);
        return f == null ? null : f[1];
    }

    /** خلال (khilāl, במהלך/דרך) עם כינוי נדבק
     *  כפי ששרים, ותחילית ו/פ/ב/ל/כ וכפולות
     *  ו/פ+ב/ל/כ. הגזע ח׳לאל־/חִ׳לָאל־: חיריק
     *  בחי״ת־גרש וקמץ ארוך בלמ״ד הראשונה כמו
     *  حيال חִיָאל־, לא חַ׳לאל־ בפתח מדומה ולא
     *  פתח בלמ״ד האחרונה לפני כינוי־רבים:
     *  خلالي/خلالى ח׳לאלי חִ׳לָאלִי (לא ח׳לאלא),
     *  خلالك ח׳לאלך חִ׳לָאלַךְ (לא חַ׳לָאלִך
     *  בפתח־וחיריק מדומים), خلالكي/خلالكی/
     *  خلالكי ח׳לאלכי חִ׳לָאלִכִי (לא חַ׳לָאלַכִי),
     *  خلاله/خلالهو/خلالو ח׳לאלו חִ׳לָאלוּ (לא
     *  ח׳לאלהו), خلالها ח׳לאלהא חִ׳לָאלְהָא (לא
     *  חַ׳לָאלַהַא), خلالنا חִ׳לָאלְנָא, خلالكم
     *  ח׳לאלכום חִ׳לָאלְכּוּם (דגש בכ״ף אחרי
     *  שווא נח), خلالكن חִ׳לָאלְכּוּן, خلالكو/
     *  خلالكوا חִ׳לָאלְכּוּ, خلالهم חִ׳לָאלְהוּם,
     *  خلالهن חִ׳לָאלְהוּן, خلالكما ח׳לאלכומא
     *  חִ׳לָאלְכּוּמָא (לא ח׳לאלכמא חַ׳לָאלַכְמַא)
     *  ו־خلالهما ח׳לאלהומא חִ׳לָאלְהוּמָא,
     *  خلالچ/خلالج ח׳לאלצ׳ חִ׳לָאלִצ׳ (לא
     *  ח׳לאלג׳). תחיליות: וخلالك וח׳לאלך
     *  וַחִ׳לָאלַךְ, فخلالها פח׳לאלהא
     *  פַחִ׳לָאלְהָא (לא פַּחְ׳־ בדגש־פתיחה
     *  ושווא מדומים), بخلالك בח׳לאלך
     *  בַּחִ׳לָאלַךְ, لخلالك לח׳לאלך
     *  לַחִ׳לָאלַךְ, كخلالك כח׳לאלך
     *  כַּחִ׳לָאלַךְ, وبخلالكي ובח׳לאלכי
     *  וּבַחִ׳לָאלִכִי (דגש הבי״ת נופל אחרי
     *  תנועת התחילית), فبخلالها פבח׳לאלהא
     *  פַבַחִ׳לָאלְהָא, ولخلالك ולח׳לאלך
     *  וַלַחִ׳לָאלַךְ, وكخلالك וכח׳לאלך
     *  וַכַחִ׳לָאלַךְ (לא וַכַּ־), و فخلالك
     *  ופח׳לאלך וַפַחִ׳לָאלַךְ, ففخلالها
     *  פפח׳לאלהא פַפַחִ׳לָאלְהָא. שווא נח רק
     *  בצביר האמיתי של הלמ״ד האחרונה לפני
     *  הא/נא/כום/הום/כון/הון/כו/כומא/הומא,
     *  פתח רק בתחילית ולפני ך, חיריק בחי״ת
     *  הגזע ובכינוי י/כי/צ׳, דגש רק בכ״ף אחרי
     *  שווא נח ובתחילית ב/כ בראש מילה. רק גזע
     *  מדויק + כינוי מדויק, ואין סיומת ריקה:
     *  خلال חשופה ח׳לאל חַ׳לָאל ו־وخلال/فخلال/
     *  بخلال/لخلال/كخلال וצירופי־שיר خلال الليل
     *  ח׳לאל אלליל נשמרים, خلل, خليل/خليلة/
     *  خليلي/خليلك, تخلل/يتخلل/يخلل, الخلال/
     *  بالخلال, خلالني/خلالت/خلالتم/خلالوا/
     *  خلالون/هخلالك (צורות פועל מובהקות),
     *  خلالكش/خلالهاش/خلالش/خلاليش/خلالكوش
     *  (שלילת ـش), خلالاً/خلالٌ/خلالٍ/خلالا אינם
     *  נכנסים ונשמרים כמקודם (תנוין ח׳לאלן/
     *  ח׳לאלון). מחזיר {רגיל, מנוקד}. */
    private static String[] khilalForms(String clean) {
        if (clean == null || clean.isEmpty()) return null;
        if (clean.length() > 4
                && (clean.charAt(0) == 'و'
                    || clean.charAt(0) == 'ف')) {
            String[] inner = khilalForms(clean.substring(1));
            if (inner != null) {
                boolean waw = clean.charAt(0) == 'و';
                String nik = inner[1];
                // דגש־תחילה נופל אחרי תנועת התחילית:
                // וּבַחִ׳לָאלִכִי, וַכַחִ׳לָאלַךְ,
                // פַבַחִ׳לָאלְהָא (דגש בתחילית ב/כ)
                if (nik.length() > 2
                        && nik.charAt(2) == 'ּ'
                        && (nik.charAt(0) == 'ב'
                            || nik.charAt(0) == 'כ')) {
                    nik = nik.substring(0, 2)
                            + nik.substring(3);
                }
                // וּ רק לפני תחילית ב (ובח׳לאלכי), לא
                // לפני חי״ת הגזע עצמה (וח׳לאלך וַ־)
                return new String[]{(waw ? "ו" : "פ") + inner[0],
                    (waw ? (inner[0].startsWith("ב")
                            ? "וּ" : "וַ")
                            : "פַ") + nik};
            }
        }
        String preP = "", preN = "", body = clean;
        if (clean.length() > 4
                && "بلك".indexOf(clean.charAt(0)) >= 0
                && clean.substring(1).startsWith("خلال")) {
            char p = clean.charAt(0);
            preP = p == 'ب' ? "ב" : p == 'ل' ? "ל" : "כ";
            preN = p == 'ب' ? "בַּ" : p == 'ل' ? "לַ" : "כַּ";
            body = clean.substring(1);
        }
        if (!body.startsWith("خلال")) return null;
        String suf = body.substring(4);
        // כינוי, סיומת רגילה, סיומת מנוקדת על
        // הלמ״ד האחרונה של הגזע (חִ׳לָאל בלי
        // תנועה: חִ׳לָאלִי, חִ׳לָאלַךְ,
        // חִ׳לָאלְהָא); ني/ت/وا אינם כינוי כאן,
        // ואין סיומת ריקה (خلال חשופה נשמרת)
        String[][] pron = {
            {"هما", "הומא", "ְהוּמָא"},
            {"كما", "כומא", "ְכּוּמָא"},
            {"ها", "הא", "ְהָא"}, {"هم", "הום", "ְהוּם"},
            {"هن", "הון", "ְהוּן"}, {"نا", "נא", "ְנָא"},
            {"كم", "כום", "ְכּוּם"}, {"كن", "כון", "ְכּוּן"},
            {"كوا", "כו", "ְכּוּ"}, {"كو", "כו", "ְכּוּ"},
            {"كي", "כי", "ִכִי"}, {"كی", "כי", "ִכִי"},
            {"كי", "כי", "ִכִי"},
            {"ك", "ך", "ַךְ"},
            {"هو", "ו", "וּ"}, {"ه", "ו", "וּ"},
            {"و", "ו", "וּ"},
            {"ي", "י", "ִי"}, {"ى", "י", "ִי"},
            {"چ", "צ׳", "ִצ׳"}, {"ج", "צ׳", "ִצ׳"}};
        for (String[] pr : pron) {
            if (!suf.equals(pr[0])) continue;
            return new String[]{preP + "ח׳לאל" + pr[1],
                preN + "חִ׳לָאל" + pr[2]};
        }
        return null;
    }

    private static String khilalNikud(String arClean,
            boolean blocked) {
        // תנוין אינו נכנס: خلالٌ ח׳לאלון נשמר
        // בשלד, לא חִ׳לָאל בלי ה־ון; ומנוקד
        // שאינו khilāl (خَ/خُ/לّ: خَلَالَكَ/
        // خَلَّالَكَ) אינו נדרס, נשמר כמקודם;
        // מנוקד־khilāl (خِلَالِكَ) מתיישר לגזע
        if (blocked) return null;
        String[] f = khilalForms(arClean);
        return f == null ? null : f[1];
    }

    /** عبر (ʿabr, דרך/מעבר) עם כינוי נדבק
     *  כפי ששרים, ותחילית ו/פ/ב/ל/כ וכפולות
     *  ו/פ+ב/ל/כ. הגזע עבר־/עַבְר־: פתח
     *  בעי״ן ושווא נח רק בבי״ת הצביר האמיתי,
     *  ותנועת הכינוי על הרי״ש כמו خلالكي
     *  חִ׳לָאלִכִי ו־حسبكي חַסְבִּכִי:
     *  عبري/عبرى עברי עַבְרִי (לא עברא),
     *  عبرك עברך עַבְרַךְ (לא עַבְרְך בשווא
     *  מדומה), عبركي/عبركی/عبركי עברכי
     *  עַבְרִכִי (לא עַבְרְכִּי בשווא־ודגש
     *  מדומים בכ״ף ולא עברך בלי כי),
     *  عبره/عبرهو/عبرو עברו עַבְרוּ (לא
     *  עברהו), عبرها עברהא עַבְרְהָא (לא
     *  ־הַא בפתח מדומה), عبرنا עַבְרְנָא,
     *  عبركم עברכום עַבְרְכּוּם (דגש בכ״ף
     *  אחרי שווא נח), عبركن עַבְרְכּוּן,
     *  عبركو/عبركوا עַבְרְכּוּ, عبرهم
     *  עברהום עַבְרְהוּם, عبرهن עַבְרְהוּן,
     *  عبركما עברכומא עַבְרְכּוּמָא (לא
     *  עברכמא עַבְרְכְּמַא) ו־عبرهما
     *  עברהומא עַבְרְהוּמָא (לא עברהמא),
     *  عبرچ/عبرج עברצ׳ עַבְרִצ׳ (לא עברג׳
     *  ולא עַבְרְצ׳). תחיליות: وعبرك ועברך
     *  וַעַבְרַךְ, فعبرها פעברהא
     *  פַעַבְרְהָא (לא פַּעְבְּרְ־ בדגש־
     *  פתיחה ושווא מדומים), بعبرك בעברך
     *  בַּעַבְרַךְ (לא בַּעְבְּרְך), لعبرك
     *  לעברך לַעַבְרַךְ, كعبرك כעברך
     *  כַּעַבְרַךְ, وبعبركي ובעברכי
     *  וּבַעַבְרִכִי (דגש הבי״ת נופל אחרי
     *  תנועת התחילית), فبعبرها פבעברהא
     *  פַבַעַבְרְהָא, ولعبرك ולעברך
     *  וַלַעַבְרַךְ, وكعبرك וכעברך
     *  וַכַעַבְרַךְ (לא וַכַּ־), وفعبرك
     *  ופעברך וַפַעַבְרַךְ, ففعبرها
     *  פפעברהא פַפַעַבְרְהָא. שווא נח רק
     *  בבי״ת הגזע וברי״ש לפני הא/נא/כום/
     *  הום/כון/הון/כו/כומא/הומא, פתח רק
     *  בעי״ן הגזע, בתחילית ולפני ך, חיריק
     *  רק בכינוי י/כי/צ׳, דגש רק בכ״ף אחרי
     *  שווא נח ובתחילית ב/כ בראש מילה.
     *  דו־משמעות הפועל: عبرَ (ʿabara, חצה)
     *  לוקח מושא ـني וצורותיו המובהקות
     *  אינן נכנסות — عبرني עברני, عبرت/
     *  عبرتم/عبروا/عبرون, يعبر/تعبر/اعبر,
     *  هعبرك (עתיד מצרי), ומנוקד־פועל
     *  בערבית (عَبَرَكَ/عَبَرَهَا/عَبَّرَكَ,
     *  בי״ת בפתח/שדה, וגם עי״ן בקובוץ/
     *  חיריק عُبْرَكَ/عِبْرَكَ שאינו ʿabr)
     *  חסום בניקוד ב־abrNikud; מנוקד־
     *  מילת־יחס عَبْرَكَ/عَبْرَهَا (בי״ת
     *  בסוכון) נשמר ומתיישר לגזע. כינוי
     *  אחרי عبر בלי ניקוד בערבית נקרא
     *  דרך/מעבר כמו جنبها/بعدها/خلالها,
     *  ובתחילית ב/ל/כ (بعبرك) זו הקריאה
     *  היחידה; כמושא פועל ייקרא עבר־
     *  בכתיב הרגיל בלי שינוי. רק גזע מדויק
     *  + כינוי מדויק, ואין סיומת ריקה:
     *  عبر חשופה עבר עַבְר ו־وعبر/فعبر/
     *  بعبر/لعبر/كعبر וצירופי־שיר عبر الليل
     *  עבר אלליל נשמרים, عبرة/عبرات, عابر,
     *  معبر, عبور, العبر/بالعبر,
     *  عبركش/عبرهاش/عبرش/عبريش/عبركوش
     *  (שלילת ـش), عبراً/عبرٌ/عبرٍ/عبرا אינם
     *  נכנסים ונשמרים כמקודם (תנוין עברן/
     *  עברון). מחזיר {רגיל, מנוקד}. */
    private static String[] abrForms(String clean) {
        if (clean == null || clean.isEmpty()) return null;
        if (clean.length() > 4
                && (clean.charAt(0) == 'و'
                    || clean.charAt(0) == 'ف')) {
            String[] inner = abrForms(clean.substring(1));
            if (inner != null) {
                boolean waw = clean.charAt(0) == 'و';
                String nik = inner[1];
                // דגש־תחילה נופל אחרי תנועת התחילית:
                // וּבַעַבְרִכִי, וַכַעַבְרַךְ,
                // פַבַעַבְרְהָא (דגש בתחילית ב/כ)
                if (nik.length() > 2
                        && nik.charAt(2) == 'ּ'
                        && (nik.charAt(0) == 'ב'
                            || nik.charAt(0) == 'כ')) {
                    nik = nik.substring(0, 2)
                            + nik.substring(3);
                }
                // וּ רק לפני תחילית ב (ובעברכי), לא
                // לפני עי״ן הגזע עצמה (ועברך וַ־)
                return new String[]{(waw ? "ו" : "פ") + inner[0],
                    (waw ? (inner[0].startsWith("ב")
                            ? "וּ" : "וַ")
                            : "פַ") + nik};
            }
        }
        String preP = "", preN = "", body = clean;
        if (clean.length() > 4
                && "بلك".indexOf(clean.charAt(0)) >= 0
                && clean.substring(1).startsWith("عبر")) {
            char p = clean.charAt(0);
            preP = p == 'ب' ? "ב" : p == 'ل' ? "ל" : "כ";
            preN = p == 'ب' ? "בַּ" : p == 'ل' ? "לַ" : "כַּ";
            body = clean.substring(1);
        }
        if (!body.startsWith("عبر")) return null;
        String suf = body.substring(3);
        // כינוי, סיומת רגילה, סיומת מנוקדת על
        // הרי״ש של הגזע (עבר/עַבְר בלי תנועה:
        // עַבְרִי, עַבְרַךְ, עַבְרְהָא);
        // ني/ت/وا אינם כינוי כאן, ואין סיומת
        // ריקה (عبر חשופה נשמרת)
        String[][] pron = {
            {"هما", "הומא", "ְהוּמָא"},
            {"كما", "כומא", "ְכּוּמָא"},
            {"ها", "הא", "ְהָא"}, {"هم", "הום", "ְהוּם"},
            {"هن", "הון", "ְהוּן"}, {"نا", "נא", "ְנָא"},
            {"كم", "כום", "ְכּוּם"}, {"كن", "כון", "ְכּוּן"},
            {"كوا", "כו", "ְכּוּ"}, {"كو", "כו", "ְכּוּ"},
            {"كي", "כי", "ִכִי"}, {"كی", "כי", "ִכִי"},
            {"كי", "כי", "ִכִי"},
            {"ك", "ך", "ַךְ"},
            {"هو", "ו", "וּ"}, {"ه", "ו", "וּ"},
            {"و", "ו", "וּ"},
            {"ي", "י", "ִי"}, {"ى", "י", "ִי"},
            {"چ", "צ׳", "ִצ׳"}, {"ج", "צ׳", "ִצ׳"}};
        for (String[] pr : pron) {
            if (!suf.equals(pr[0])) continue;
            return new String[]{preP + "עבר" + pr[1],
                preN + "עַבְר" + pr[2]};
        }
        return null;
    }

    private static String abrNikud(String arClean,
            String arRaw) {
        // תנוין אינו נכנס: عبرٌ עברון נשמר בשלד,
        // לא עַבְר בלי ה־ון; ומנוקד־פועל
        // בערבית (בי״ת הגזע בפתח/חיריק/
        // קובוץ/שדה: عَبَرَكَ/عَبَّرَكَ, או
        // עי״ן בקובוץ/חיריק: عُبْرَكَ/
        // عِبْرَكَ, או רי״ש בשדה) אינו נדרס
        // לדרך/מעבר, נשמר כמקודם; מנוקד־
        // מילת־יחס (عَبْرَكَ, בי״ת בסוכון)
        // מתיישר לגזע. הבדיקה על אותיות
        // הגזע בלבד, לא על תחילית ב/ל/כ:
        // بِعَبْرَكَ מתיישר בַּעַבְרַךְ, הבי״ת
        // הראשונה תחילית והשנייה גזע.
        if (arRaw != null && (arRaw.contains("\u064b")
                || arRaw.contains("\u064c")
                || arRaw.contains("\u064d"))) return null;
        String[] f = abrForms(arClean);
        if (f == null) return null;
        if (arRaw != null) {
            int stem = arClean.indexOf("عبر");
            java.util.List<String> marks =
                    new java.util.ArrayList<>();
            for (int i = 0; i < arRaw.length(); i++) {
                char c = arRaw.charAt(i);
                if (isMark(c)) {
                    if (!marks.isEmpty()) {
                        int last = marks.size() - 1;
                        marks.set(last, marks.get(last) + c);
                    }
                } else {
                    marks.add("");
                }
            }
            if (stem >= 0 && marks.size() > stem + 2) {
                String ayn = marks.get(stem);
                String ba = marks.get(stem + 1);
                String ra = marks.get(stem + 2);
                if (ayn.contains("\u064f")
                        || ayn.contains("\u0650")
                        || ba.contains("\u064e")
                        || ba.contains("\u0650")
                        || ba.contains("\u064f")
                        || ba.contains("\u0651")
                        || ra.contains("\u0651")) return null;
            }
        }
        return f[1];
    }

    /** إثر (ʾithr, בעקבות/אחרי) עם כינוי נדבק
     *  כפי ששרים, ותחילית ו/פ/ב/ל/כ וכפולות
     *  ו/פ+ב/ל/כ. הגזע אית׳ר־/אִתְ׳ר־: חיריק
     *  באליף ושווא נח רק בת״ו הצביר האמיתי,
     *  ותנועת הכינוי על הרי״ש כמו عبركي
     *  עַבְרִכִי ו־خلالكي חִ׳לָאלִכִי:
     *  إثري/إثرى אית׳רי אִתְ׳רִי (לא את׳רא),
     *  إثرك אית׳רך אִתְ׳רַךְ (לא אַתַּ׳רְך
     *  בפתח־ודגש מדומים), إثركي/إثركی/
     *  إثركי אית׳רכי אִתְ׳רִכִי (לא
     *  אַתַּ׳רְכִּי בשווא־ודגש מדומים בכ״ף
     *  ולא אית׳רך בלי כי), إثره/إثرهو/إثرو
     *  אית׳רו אִתְ׳רוּ (לא את׳רהו), إثرها
     *  אית׳רהא אִתְ׳רְהָא (לא ־הַא בפתח
     *  מדומה), إثرنا אִתְ׳רְנָא, إثركم
     *  אית׳רכום אִתְ׳רְכּוּם (דגש בכ״ף אחרי
     *  שווא נח), إثركن אִתְ׳רְכּוּן, إثركو/
     *  إثركوا אִתְ׳רְכּוּ, إثرهم אית׳רהום
     *  אִתְ׳רְהוּם, إثرهن אִתְ׳רְהוּן,
     *  إثركما אית׳רכומא אִתְ׳רְכּוּמָא (לא
     *  את׳רכמא אַתַּ׳רְכְּמַא) ו־إثرهما
     *  אית׳רהומא אִתְ׳רְהוּמָא (לא את׳רהמא),
     *  إثرچ/إثرج אית׳רצ׳ אִתְ׳רִצ׳ (לא
     *  את׳רג׳ ולא אַתַּ׳רְצ׳). תחיליות:
     *  وإثرك ואית׳רך וַאִתְ׳רַךְ (לא
     *  וָאתַ׳רְך), فإثرها פאית׳רהא
     *  פַאִתְ׳רְהָא (לא פָּאתַ׳רְהַא
     *  בדגש־פתיחה ופתח מדומים), بإثرك
     *  באית׳רך בַּאִתְ׳רַךְ, لإثرك לאית׳רך
     *  לַאִתְ׳רַךְ, كإثرك כאית׳רך
     *  כַּאִתְ׳רַךְ, وبإثركي ובאית׳רכי
     *  וּבַאִתְ׳רִכִי (דגש הבי״ת נופל אחרי
     *  תנועת התחילית), فبإثرها פבאית׳רהא
     *  פַבַאִתְ׳רְהָא, ولإثرك ולאית׳רך
     *  וַלַאִתְ׳רַךְ, وكإثرك וכאית׳רך
     *  וַכַאִתְ׳רַךְ (לא וַכַּ־), وفإثرك
     *  ופאית׳רך וַפַאִתְ׳רַךְ, ففإثرها
     *  פפאית׳רהא פַפַאִתְ׳רְהָא. שווא נח רק
     *  בת״ו הגזע וברי״ש לפני הא/נא/כום/
     *  הום/כון/הון/כו/כומא/הומא, חיריק רק
     *  באליף הגזע ובכינוי י/כי/צ׳, פתח רק
     *  בתחילית ולפני ך, דגש רק בכ״ף אחרי
     *  שווא נח ובתחילית ב/כ בראש מילה.
     *  גזע בלי המזה (اثرك) נקרא إثرك כמו
     *  ازاءكي איזאכי, אבל أثر בהמזה עליונה
     *  (ʾathar, עקבה/השפעה) אינו נכנס:
     *  أثرك את׳רך נשמר. רק גזע מדויק +
     *  כינוי מדויק, ואין סיומת ריקה: إثر
     *  חשופה את׳ר אַתַּ׳ר ו־وإثر/فإثر/
     *  بإثر/لإثر/كإثر נשמרים כמקודם, أثر/
     *  آثار/تأثير/مؤثر/الإثر/بالإثر,
     *  إثركش/إثرهاش/إثرش/إثريش/إثركوش
     *  (שלילת ـش), إثراً/إثرٌ/إثرٍ/إثرا
     *  אינם נכנסים ונשמרים כמקודם (תנוין
     *  את׳רן/את׳רון). מנוקד־יחס إِثْرَكَ/
     *  إِثْرَهَا (ת״ו בסוכון) נשמר ומתיישר
     *  לגזע ב־ithrNikud, ומנוקד־אחר
     *  (أَثَرَكَ/أَثَّرَكَ, או ת״ו בתנועה/
     *  שדה إِثَّرَكَ) חסום שם. מחזיר
     *  {רגיל, מנוקד}. */
    private static boolean ithrStem(String s) {
        return s.startsWith("إثر") || s.startsWith("اثر");
    }

    private static String[] ithrForms(String clean) {
        if (clean == null || clean.isEmpty()) return null;
        if (clean.length() > 4
                && (clean.charAt(0) == 'و'
                    || clean.charAt(0) == 'ف')) {
            String[] inner = ithrForms(clean.substring(1));
            if (inner != null) {
                boolean waw = clean.charAt(0) == 'و';
                String nik = inner[1];
                // דגש־תחילה נופל אחרי תנועת התחילית:
                // וּבַאִתְ׳רִכִי, וַכַאִתְ׳רַךְ,
                // פַבַאִתְ׳רְהָא (דגש בתחילית ב/כ)
                if (nik.length() > 2
                        && nik.charAt(2) == 'ּ'
                        && (nik.charAt(0) == 'ב'
                            || nik.charAt(0) == 'כ')) {
                    nik = nik.substring(0, 2)
                            + nik.substring(3);
                }
                // וּ רק לפני תחילית ב (ובאית׳רכי), לא
                // לפני אליף הגזע עצמה (ואית׳רך וַ־)
                return new String[]{(waw ? "ו" : "פ") + inner[0],
                    (waw ? (inner[0].startsWith("ב")
                            ? "וּ" : "וַ")
                            : "פַ") + nik};
            }
        }
        String preP = "", preN = "", body = clean;
        if (clean.length() > 4
                && "بلك".indexOf(clean.charAt(0)) >= 0
                && ithrStem(clean.substring(1))) {
            char p = clean.charAt(0);
            preP = p == 'ب' ? "ב" : p == 'ل' ? "ל" : "כ";
            preN = p == 'ب' ? "בַּ" : p == 'ل' ? "לַ" : "כַּ";
            body = clean.substring(1);
        }
        if (!ithrStem(body)) return null;
        String suf = body.substring(3);
        // כינוי, סיומת רגילה, סיומת מנוקדת על
        // הרי״ש של הגזע (אית׳ר/אִתְ׳ר בלי
        // תנועה: אִתְ׳רִי, אִתְ׳רַךְ,
        // אִתְ׳רְהָא); ني/ت/وا אינם כינוי
        // כאן, ואין סיומת ריקה (إثر חשופה
        // נשמרת)
        String[][] pron = {
            {"هما", "הומא", "ְהוּמָא"},
            {"كما", "כומא", "ְכּוּמָא"},
            {"ها", "הא", "ְהָא"}, {"هم", "הום", "ְהוּם"},
            {"هن", "הון", "ְהוּן"}, {"نا", "נא", "ְנָא"},
            {"كم", "כום", "ְכּוּם"}, {"كن", "כון", "ְכּוּן"},
            {"كوا", "כו", "ְכּוּ"}, {"كو", "כו", "ְכּוּ"},
            {"كي", "כי", "ִכִי"}, {"كی", "כי", "ִכִי"},
            {"كי", "כי", "ִכִי"},
            {"ك", "ך", "ַךְ"},
            {"هو", "ו", "וּ"}, {"ه", "ו", "וּ"},
            {"و", "ו", "וּ"},
            {"ي", "י", "ִי"}, {"ى", "י", "ִי"},
            {"چ", "צ׳", "ִצ׳"}, {"ج", "צ׳", "ִצ׳"}};
        for (String[] pr : pron) {
            if (!suf.equals(pr[0])) continue;
            return new String[]{preP + "אית׳ר" + pr[1],
                preN + "אִתְ׳ר" + pr[2]};
        }
        return null;
    }

    private static String ithrNikud(String arClean,
            String arRaw) {
        // תנוין אינו נכנס: إثرٌ את׳רון נשמר בשלד,
        // לא אִתְ׳ר בלי ה־ון; ומנוקד שאינו
        // إِثْر (אליף בפתח/קובוץ اَثْرَكَ, או
        // ת״ו הגזע בפתח/חיריק/קובוץ/שדה:
        // أَثَرَكَ/أَثَّرَكَ/إِثَّرَكَ, או רי״ש
        // בשדה) אינו נדרס לבעקבות/אחרי, נשמר
        // כמקודם; מנוקד־יחס (إِثْرَكَ/
        // إِثْرَهَا, ת״ו בסוכון) נשמר ומתיישר
        // לגזע. הבדיקה על אותיות הגזע בלבד,
        // לא על תחילית ב/ל/כ: بِإِثْرَكَ
        // מתיישר בַּאִתְ׳רַךְ.
        if (arRaw != null && (arRaw.contains("\u064b")
                || arRaw.contains("\u064c")
                || arRaw.contains("\u064d"))) return null;
        String[] f = ithrForms(arClean);
        if (f == null) return null;
        if (arRaw != null) {
            int stem = arClean.indexOf("إثر");
            if (stem < 0) stem = arClean.indexOf("اثر");
            java.util.List<String> marks =
                    new java.util.ArrayList<>();
            for (int i = 0; i < arRaw.length(); i++) {
                char c = arRaw.charAt(i);
                if (isMark(c)) {
                    if (!marks.isEmpty()) {
                        int last = marks.size() - 1;
                        marks.set(last, marks.get(last) + c);
                    }
                } else {
                    marks.add("");
                }
            }
            if (stem >= 0 && marks.size() > stem + 2) {
                String alif = marks.get(stem);
                String tha = marks.get(stem + 1);
                String ra = marks.get(stem + 2);
                if (alif.contains("\u064e")
                        || alif.contains("\u064f")
                        || tha.contains("\u064e")
                        || tha.contains("\u0650")
                        || tha.contains("\u064f")
                        || tha.contains("\u0651")
                        || ra.contains("\u0651")) return null;
            }
        }
        return f[1];
    }

    /** حذو (ḥadhū, ליד/מול) עם כינוי נדבק
     *  כפי ששרים, ותחילית ו/פ/ב/ל/כ וכפולות
     *  ו/פ+ב/ל/כ. הגזע חד׳ו־/חַד׳וּ־: פתח
     *  בחי״ת וו״ו ארוכה (שורוק) לפני הכינוי,
     *  כמו إزاء איזא אִזָא לפני כינוי:
     *  حذوي/حذوى חד׳וי חַד׳וּיִ (לא חד׳וא
     *  ולא חַד׳וִי בלי שורוק), حذوك חד׳וך
     *  חַד׳וּךְ (לא חַד׳וּך בלי שווא־סוף),
     *  حذوكي/حذوكی/حذوكי חד׳וכי חַד׳וּכִי
     *  (לא חד׳וך בלי כי ולא חיריק לפני
     *  הכ״ף), حذوه/حذوهو/حذوو חד׳וו
     *  חַד׳וּוּ (לא חד׳וה חַד׳וָה ולא
     *  חד׳והו), حذوها חד׳והא חַד׳וּהָא
     *  (לא חַד׳וְהַא בשווא־ופתח מדומים),
     *  حذونا חַד׳וּנָא, حذوكم חד׳וכום
     *  חַד׳וּכוּם (בלי דגש בכ״ף אחרי
     *  שורוק), حذوكن חַד׳וּכוּן, حذوكو/
     *  حذوكوا חַד׳וּכוּ, حذوهم חד׳והום
     *  חַד׳וּהוּם, حذوهن חַד׳וּהוּן,
     *  حذوكما חד׳וכומא חַד׳וּכוּמָא (לא
     *  חד׳וכמא חַד׳וּכַמַא) ו־حذوهما
     *  חד׳והומא חַד׳וּהוּמָא (לא חד׳והמא
     *  חַד׳וְהַמַא), حذوچ/حذوج חד׳וצ׳
     *  חַד׳וּצ׳ (לא חד׳וג׳). תחיליות:
     *  وحذوك וחד׳וך וַחַד׳וּךְ, فحذوها
     *  פחד׳והא פַחַד׳וּהָא (לא פַּחְד׳וְהַא
     *  בדגש־פתיחה ושווא מדומים), بحذوك
     *  בחד׳וך בַּחַד׳וּךְ (לא בַּחְד׳וּך),
     *  لحذوك לחד׳וך לַחַד׳וּךְ, كحذوك
     *  כחד׳וך כַּחַד׳וּךְ, وبحذوكي
     *  ובחד׳וכי וּבַחַד׳וּכִי (דגש הבי״ת
     *  נופל אחרי תנועת התחילית), فبحذوها
     *  פבחד׳והא פַבַחַד׳וּהָא, ولحذوك
     *  ולחד׳וך וַלַחַד׳וּךְ, وكحذوك
     *  וכחד׳וך וַכַחַד׳וּךְ (לא וַכַּ־),
     *  وفحذوك ופחד׳וך וַפַחַד׳וּךְ,
     *  ففحذوها פפחד׳והא פַפַחַד׳וּהָא.
     *  אין צביר אמיתי בגזע ולכן אין שווא
     *  אלא בסוף ךְ, פתח רק בחי״ת הגזע
     *  ובתחילית, חיריק רק בסוף יִ/כִי,
     *  דגש רק בתחילית ב/כ בראש מילה.
     *  רק גזע מדויק + כינוי מדויק, ואין
     *  סיומת ריקה: حذو חשופה חד׳ו חַד׳וּ
     *  ו־وحذو/فحذو/بحذو/لحذو/كحذو נשמרים
     *  כמקודם, الحذو/بالحذو/محذو, حذوة/
     *  حذوات, حاذوك, يحذو/يحذوك/تحذو/احذو
     *  (פועל מובהק), حذوني/حذوت (ني/ت),
     *  حذوكش/حذوهاش/حذوش/حذويش/حذوكوش
     *  (שלילת ـش), حذواً/حذوٌ/حذوٍ/حذوا
     *  אינם נכנסים ונשמרים כמקודם (תנוין
     *  חד׳ון/חד׳וון). מנוקד־יחס حَذْوَكَ/
     *  حَذْوَهَا (דל״ת בסוכון) נשמר ומתיישר
     *  לגזע ב־hadhwNikud, ומנוקד־אחר
     *  (حُذْوَكَ/حِذْوَكَ, או דל״ת בתנועה/
     *  שדה حَذَوَكَ/حَذَّوَكَ, או ו״ו בשדה)
     *  חסום שם. מחזיר {רגיל, מנוקד}. */
    private static String[] hadhwForms(String clean) {
        if (clean == null || clean.isEmpty()) return null;
        if (clean.length() > 4
                && (clean.charAt(0) == 'و'
                    || clean.charAt(0) == 'ف')) {
            String[] inner = hadhwForms(clean.substring(1));
            if (inner != null) {
                boolean waw = clean.charAt(0) == 'و';
                String nik = inner[1];
                // דגש־תחילה נופל אחרי תנועת התחילית:
                // וּבַחַד׳וּכִי, וַכַחַד׳וּךְ,
                // פַבַחַד׳וּהָא (דגש בתחילית ב/כ)
                if (nik.length() > 2
                        && nik.charAt(2) == 'ּ'
                        && (nik.charAt(0) == 'ב'
                            || nik.charAt(0) == 'כ')) {
                    nik = nik.substring(0, 2)
                            + nik.substring(3);
                }
                // וּ רק לפני תחילית ב (ובחד׳וכי), לא
                // לפני חי״ת הגזע עצמה (וחד׳וך וַ־)
                return new String[]{(waw ? "ו" : "פ") + inner[0],
                    (waw ? (inner[0].startsWith("ב")
                            ? "וּ" : "וַ")
                            : "פַ") + nik};
            }
        }
        String preP = "", preN = "", body = clean;
        if (clean.length() > 4
                && "بلك".indexOf(clean.charAt(0)) >= 0
                && clean.substring(1).startsWith("حذو")) {
            char p = clean.charAt(0);
            preP = p == 'ب' ? "ב" : p == 'ل' ? "ל" : "כ";
            preN = p == 'ب' ? "בַּ" : p == 'ل' ? "לַ" : "כַּ";
            body = clean.substring(1);
        }
        if (!body.startsWith("حذو")) return null;
        String suf = body.substring(3);
        // כינוי, סיומת רגילה, סיומת מנוקדת על
        // הגזע חד׳ו/חַד׳וּ (חַד׳וּיִ,
        // חַד׳וּךְ, חַד׳וּהָא בלי שווא/פתח/
        // דגש מדומים); ني/ت/وا אינם כינוי
        // כאן, ואין סיומת ריקה (حذو חשופה
        // נשמרת)
        String[][] pron = {
            {"هما", "הומא", "הוּמָא"},
            {"كما", "כומא", "כוּמָא"},
            {"ها", "הא", "הָא"}, {"هم", "הום", "הוּם"},
            {"هن", "הון", "הוּן"}, {"نا", "נא", "נָא"},
            {"كم", "כום", "כוּם"}, {"كن", "כון", "כוּן"},
            {"كوا", "כו", "כוּ"}, {"كو", "כו", "כוּ"},
            {"كي", "כי", "כִי"}, {"كی", "כי", "כִי"},
            {"كי", "כי", "כִי"},
            {"ك", "ך", "ךְ"},
            {"هو", "ו", "וּ"}, {"ه", "ו", "וּ"},
            {"و", "ו", "וּ"},
            {"ي", "י", "יִ"}, {"ى", "י", "יִ"},
            {"چ", "צ׳", "צ׳"}, {"ج", "צ׳", "צ׳"}};
        for (String[] pr : pron) {
            if (!suf.equals(pr[0])) continue;
            return new String[]{preP + "חד׳ו" + pr[1],
                preN + "חַד׳וּ" + pr[2]};
        }
        return null;
    }

    private static String hadhwNikud(String arClean,
            String arRaw) {
        // תנוין אינו נכנס: حذوٌ חד׳וון נשמר בשלד,
        // לא חַד׳וּ בלי ה־ון; ומנוקד שאינו
        // حَذْو (חי״ת בקובוץ/חיריק חُذْوَكَ/
        // حِذْوَكَ, או דל״ת הגזע בפתח/חיריק/
        // קובוץ/שדה: حَذَوَكَ/حَذَّوَكَ, או
        // ו״ו בשדה) אינו נדרס לליד/מול, נשמר
        // כמקודם; מנוקד־יחס (حَذْوَكَ/
        // حَذْوَهَا, דל״ת בסוכון) נשמר ומתיישר
        // לגזע. הבדיקה על אותיות הגזע בלבד,
        // לא על תחילית ב/ל/כ: بِحَذْوَكَ
        // מתיישר בַּחַד׳וּךְ.
        if (arRaw != null && (arRaw.contains("\u064b")
                || arRaw.contains("\u064c")
                || arRaw.contains("\u064d"))) return null;
        String[] f = hadhwForms(arClean);
        if (f == null) return null;
        if (arRaw != null) {
            int stem = arClean.indexOf("حذو");
            java.util.List<String> marks =
                    new java.util.ArrayList<>();
            for (int i = 0; i < arRaw.length(); i++) {
                char c = arRaw.charAt(i);
                if (isMark(c)) {
                    if (!marks.isEmpty()) {
                        int last = marks.size() - 1;
                        marks.set(last, marks.get(last) + c);
                    }
                } else {
                    marks.add("");
                }
            }
            if (stem >= 0 && marks.size() > stem + 2) {
                String ha = marks.get(stem);
                String dhal = marks.get(stem + 1);
                String waw = marks.get(stem + 2);
                if (ha.contains("\u0650")
                        || ha.contains("\u064f")
                        || dhal.contains("\u064e")
                        || dhal.contains("\u0650")
                        || dhal.contains("\u064f")
                        || dhal.contains("\u0651")
                        || waw.contains("\u0651")) return null;
            }
        }
        return f[1];
    }

    /** 60.9-translit: رغم (raghm, למרות) עם
     *  כינוי נדבק כפי ששרים, ותחילית ו/פ/ב/ל/כ
     *  וכפולות ו/פ+ב/ל/כ. הגזע רע׳מ־/רַעְ׳מ־:
     *  פתח ברי״ש ושווא נח רק בעי״ן־גרש של
     *  הצביר האמיתי (כמו رغبة רַעְ׳בָּה),
     *  ותנועת הכינוי על המ״ם כמו عبركي
     *  עַבְרִכִי ו־قبلها קַבְלְהָא:
     *  رغمي/رغمى רע׳מי רַעְ׳מִי (לא רע׳מא),
     *  رغمك רע׳מך רַעְ׳מַךְ (לא רַעְ׳מְך
     *  בשווא מדומה), رغمكي/رغمكی/رغمكי
     *  רע׳מכי רַעְ׳מִכִי (לא רַעְ׳מְכִּי
     *  בשווא־ודגש מדומים בכ״ף ולא רע׳מך
     *  בלי כי), رغمه/رغمهو/رغمو רע׳מו
     *  רַעְ׳מוּ (לא רע׳מהו), رغمها רע׳מהא
     *  רַעְ׳מְהָא (לא ־הַא בפתח מדומה),
     *  رغمنا רַעְ׳מְנָא, رغمكم רע׳מכום
     *  רַעְ׳מְכּוּם (דגש בכ״ף אחרי שווא
     *  נח), رغمكن רַעְ׳מְכּוּן, رغمكو/
     *  رغمكوا רַעְ׳מְכּוּ, رغمهم רע׳מהום
     *  רַעְ׳מְהוּם, رغمهن רַעְ׳מְהוּן,
     *  رغمكما רע׳מכומא רַעְ׳מְכּוּמָא (לא
     *  רע׳מכמא רַעְ׳מְכְּמַא) ו־رغمهما
     *  רע׳מהומא רַעְ׳מְהוּמָא (לא רע׳מהמא),
     *  رغمچ/رغمج רע׳מצ׳ רַעְ׳מִצ׳ (לא
     *  רע׳מג׳ ולא רַעְ׳מְצ׳). תחיליות:
     *  ورغمها ורע׳מהא וַרַעְ׳מְהָא, فرغمك
     *  פרע׳מך פַרַעְ׳מַךְ (לא פַּרְעְ׳מְך
     *  בדגש־פתיחה ושווא מדומים), برغمك
     *  ברע׳מך בַּרַעְ׳מַךְ (לא בַּרְעְ׳מְך),
     *  لرغمها לרע׳מהא לַרַעְ׳מְהָא, كرغمك
     *  כרע׳מך כַּרַעְ׳מַךְ, وبرغمكي
     *  וברע׳מכי וּבַרַעְ׳מִכִי (דגש הבי״ת
     *  נופל אחרי תנועת התחילית), فبرغمها
     *  פברע׳מהא פַבַרַעְ׳מְהָא, ولرغمك
     *  ולרע׳מך וַלַרַעְ׳מַךְ, وكرغمها
     *  וכרע׳מהא וַכַרַעְ׳מְהָא (לא וַכַּ־),
     *  وفرغمك ופרע׳מך וַפַרַעְ׳מַךְ,
     *  ففرغمها פפרע׳מהא פַפַרַעְ׳מְהָא.
     *  שווא נח רק בעי״ן־גרש הגזע ובמ״ם
     *  לפני הא/נא/כום/הום/כון/הון/כו/
     *  כומא/הומא, פתח רק ברי״ש הגזע,
     *  בתחילית ולפני ך, חיריק רק בכינוי
     *  י/כי/צ׳, דגש רק בכ״ף אחרי שווא נח
     *  ובתחילית ב/כ בראש מילה. רק גזע
     *  מדויק + כינוי מדויק, ואין סיומת
     *  ריקה: رغم חשופה רע׳ם רַעְ׳ם
     *  ו־ورغم/فرغم/برغم/لرغم/كرغم
     *  וצירופי־שיר رغم الليل רע׳ם אלליל
     *  ו־على الرغم עלא ארע׳ם נשמרים,
     *  الرغم/بالرغم/والرغم, رغمة/رغمات/
     *  الرغمة, رغمية/رغميات, يرغم/ترغم/
     *  يرغمك/ترغمكي/أرغمك/مرغمك (פועל/
     *  שם אחר), رغمني/رغمت/رغمتني
     *  (ني/ת), رغب/رغبة/يرغب/مرغوب,
     *  رغمكش/رغمهاش/رغميش/رغمش/رغمكوش
     *  (שלילת ـش), رغماً/رغمٌ/رغمٍ/رغما/
     *  رغمان/رغمين אינם נכנסים ונשמרים
     *  כמקודם (תנוין רע׳מן/רע׳מון).
     *  מנוקד־יחס رَغْمَكَ/رَغْمَهَا (ע׳ין
     *  בסוכון) נשמר ומתיישר לגזע
     *  ב־raghmNikud, ומנוקד־אחר
     *  (رُغْمَكَ/رِغْمَكَ, או ע׳ין בתנועה/
     *  שדה رَغَمَكَ/رَغَّمَكَ, או מ״ם
     *  בשדה رَغْمَّكَ) חסום שם.
     *  מחזיר {רגיל, מנוקד}. */
    private static String[] raghmForms(String clean) {
        if (clean == null || clean.isEmpty()) return null;
        if (clean.length() > 4
                && (clean.charAt(0) == 'و'
                    || clean.charAt(0) == 'ف')) {
            String[] inner = raghmForms(clean.substring(1));
            if (inner != null) {
                boolean waw = clean.charAt(0) == 'و';
                String nik = inner[1];
                // דגש־תחילה נופל אחרי תנועת התחילית:
                // וּבַרַעְ׳מִכִי, וַכַרַעְ׳מְהָא,
                // פַבַרַעְ׳מְהָא (דגש בתחילית ב/כ)
                if (nik.length() > 2
                        && nik.charAt(2) == 'ּ'
                        && (nik.charAt(0) == 'ב'
                            || nik.charAt(0) == 'כ')) {
                    nik = nik.substring(0, 2)
                            + nik.substring(3);
                }
                // וּ רק לפני תחילית ב (ובּרע׳מכי), לא
                // לפני רי״ש הגזע עצמה (ורע׳מהא וַ־)
                return new String[]{(waw ? "ו" : "פ") + inner[0],
                    (waw ? (inner[0].startsWith("ב")
                            ? "וּ" : "וַ")
                            : "פַ") + nik};
            }
        }
        String preP = "", preN = "", body = clean;
        if (clean.length() > 4
                && "بلك".indexOf(clean.charAt(0)) >= 0
                && clean.substring(1).startsWith("رغم")) {
            char p = clean.charAt(0);
            preP = p == 'ب' ? "ב" : p == 'ل' ? "ל" : "כ";
            preN = p == 'ب' ? "בַּ" : p == 'ل' ? "לַ" : "כַּ";
            body = clean.substring(1);
        }
        if (!body.startsWith("رغم")) return null;
        String suf = body.substring(3);
        // כינוי, סיומת רגילה, סיומת מנוקדת על
        // המ״ם של הגזע (רע׳מ/רַעְ׳מ בלי
        // תנועה: רַעְ׳מִי, רַעְ׳מַךְ,
        // רַעְ׳מְהָא); ني/ت/وا אינם כינוי
        // כאן, ואין סיומת ריקה (رغم חשופה
        // נשמרת)
        String[][] pron = {
            {"هما", "הומא", "ְהוּמָא"},
            {"كما", "כומא", "ְכּוּמָא"},
            {"ها", "הא", "ְהָא"}, {"هم", "הום", "ְהוּם"},
            {"هن", "הון", "ְהוּן"}, {"نا", "נא", "ְנָא"},
            {"كم", "כום", "ְכּוּם"}, {"كن", "כון", "ְכּוּן"},
            {"كوا", "כו", "ְכּוּ"}, {"كو", "כו", "ְכּוּ"},
            {"كي", "כי", "ִכִי"}, {"كی", "כי", "ִכִי"},
            {"كי", "כי", "ִכִי"},
            {"ك", "ך", "ַךְ"},
            {"هو", "ו", "וּ"}, {"ه", "ו", "וּ"},
            {"و", "ו", "וּ"},
            {"ي", "י", "ִי"}, {"ى", "י", "ִי"},
            {"چ", "צ׳", "ִצ׳"}, {"ج", "צ׳", "ִצ׳"}};
        for (String[] pr : pron) {
            if (!suf.equals(pr[0])) continue;
            return new String[]{preP + "רע׳מ" + pr[1],
                preN + "רַעְ׳מ" + pr[2]};
        }
        return null;
    }

    private static String raghmNikud(String arClean,
            String arRaw) {
        // תנוין אינו נכנס: رغمٌ רע׳מון נשמר
        // בשלד, לא רַעְ׳ם בלי ה־ון; ומנוקד
        // שאינו raghm (רי״ש בקובוץ/חיריק/
        // שדה: رُغْمَكَ/رِغْمَكَ, או ע׳ין
        // הגזע בפתח/חיריק/קובוץ/שדה:
        // رَغَمَكَ/رَغِمَكَ/رَغَّمَكَ, או
        // מ״ם בשדה رَغْمَّكَ) אינו נדרס
        // ללמרות, נשמר כמקודם; מנוקד־יחס
        // (رَغْمَكَ/رَغْمَهَا, ע׳ין בסוכון)
        // נשמר ומתיישר לגזע. הבדיקה על
        // אותיות הגזע בלבד, לא על תחילית
        // ב/ל/כ: بِرَغْمِكَ מתיישר
        // בַּרַעְ׳מַךְ.
        if (arRaw != null && (arRaw.contains("\u064b")
                || arRaw.contains("\u064c")
                || arRaw.contains("\u064d"))) return null;
        String[] f = raghmForms(arClean);
        if (f == null) return null;
        if (arRaw != null) {
            int stem = arClean.indexOf("رغم");
            java.util.List<String> marks =
                    new java.util.ArrayList<>();
            for (int i = 0; i < arRaw.length(); i++) {
                char c = arRaw.charAt(i);
                if (isMark(c)) {
                    if (!marks.isEmpty()) {
                        int last = marks.size() - 1;
                        marks.set(last, marks.get(last) + c);
                    }
                } else {
                    marks.add("");
                }
            }
            if (stem >= 0 && marks.size() > stem + 2) {
                String ra = marks.get(stem);
                String ghayn = marks.get(stem + 1);
                String mim = marks.get(stem + 2);
                if (ra.contains("\u064f")
                        || ra.contains("\u0650")
                        || ra.contains("\u0651")
                        || ghayn.contains("\u064e")
                        || ghayn.contains("\u0650")
                        || ghayn.contains("\u064f")
                        || ghayn.contains("\u0651")
                        || mim.contains("\u0651")) return null;
            }
        }
        return f[1];
    }

    /** 61.0-translit: بدل (badal, במקום/תמורת)
     *  עם כינוי נדבק כפי ששרים, ותחילית
     *  ו/פ/ב/ל/כ וכפולות ו/פ+ב/ל/כ. הגזע
     *  בדל־/בַּדַל־: פתח בבי״ת ובדל״ת (לא
     *  בַּדְל־ בשווא מדומה של בדלקי/בדלכמא
     *  הישנים), ותנועת הכינוי על הלמ״ד כמו
     *  رغمكي רַעְ׳מִכִי ו־قبلها קַבְלְהָא:
     *  بدلي/بدلى בדלי בַּדַלִי (לא בדלא),
     *  بدلك בדלך בַּדַלַךְ (לא בַּדַלְך
     *  בשווא מדומה), بدلكي/بدلكی/بدلكי
     *  בדלכי בַּדַלִכִי (לא בַּדְלְכִּי
     *  בשווא־ודגש מדומים ולא בדלך בלי כי),
     *  بدله/بدلهو/بدلو בדלו בַּדַלוּ (לא
     *  בדלהו), بدلها בדלהא בַּדַלְהָא (לא
     *  בַּדַלַהָא בפתח מדומה), بدلنا
     *  בַּדַלְנָא, بدلكم בדלכום בַּדַלְכּוּם
     *  (דגש בכ״ף אחרי שווא נח), بدلكن
     *  בַּדַלְכּוּן, بدلكو/بدلكوا בַּדַלְכּוּ,
     *  بدلهم בדלהום בַּדַלְהוּם, بدلهن
     *  בַּדַלְהוּן, بدلكما בדלכומא
     *  בַּדַלְכּוּמָא (לא בדלכמא בַּדְלְכְּמַא)
     *  ו־بدلهما בדלהומא בַּדַלְהוּמָא (לא
     *  בדלהמא), بدلچ/بدلج בדלצ׳ בַּדַלִצ׳
     *  (לא בדלג׳ ולא בַּדְלְצ׳). תחיליות:
     *  وبدلها ובדלהא וַבַדַלְהָא (דגש בי״ת
     *  הגזע נופל אחרי תנועת התחילית, כמו
     *  ובעדך וַבַעְדַךְ), فبدلك פבדלך
     *  פַבַדַלַךְ (לא פַבַּדַלַךְ בדגש מדומה),
     *  ببدلك בבדלך בַּבַדַלַךְ (לא
     *  בַּבַּדַלַךְ), لبدلك לבדלך לַבַדַלַךְ,
     *  كبدلك כבדלך כַּבַדַלַךְ, وببدلكي
     *  ובבדלכי וּבַבַדַלִכִי (דגש הבי״ת
     *  נופל אחרי תנועת התחילית), فببدلها
     *  פבבדלהא פַבַבַדַלְהָא, ولبدلك
     *  ולבדלך וַלַבַדַלַךְ, وكبدلها וכבדלהא
     *  וַכַבַדַלְהָא (לא וַכַּ־), وبدلكي
     *  ובדלכי וַבַדַלִכִי, وبدلك ובדלך
     *  וַבַדַלַךְ (לא וּבַדַלַךְ — ה־וּ רק
     *  לפני תחילית ב, לא לפני בי״ת הגזע),
     *  وفبدلك ופבדלך וַפַבַדַלַךְ, ففبدلها
     *  פפבדלהא פַפַבַדַלְהָא. שווא נח רק
     *  בלמ״ד לפני הא/נא/כום/הום/כון/הון/
     *  כו/כומא/הומא, פתח רק בבי״ת ובדל״ת
     *  הגזע, בתחילית ולפני ך, חיריק רק
     *  בכינוי י/כי/צ׳, דגש רק בכ״ף אחרי
     *  שווא נח, בבי״ת הגזע בראש מילה
     *  ובתחילית ב/כ בראש מילה. רק גזע
     *  מדויק + כינוי מדויק, ואין סיומת
     *  ריקה: بدل חשופה בדל בִּדַּל
     *  ו־وبدل/فبدل/ببدل/لبدل/كبدل
     *  וצירופי־שיר بدل الليل בדל אלליל
     *  נשמרים, البدل/بالبدل/والبدل, بدلة/
     *  بدلات/البدلة/بدلتي/بدلته (חליפה!),
     *  يبدل/تبدل/يبدلك/تبدلكي/أبدلك/مبدلك
     *  (פועל/שם אחר), بدلني/بدلت/بدلتني
     *  (ني/ת), بدلية/بديل/بديلة/بدائل,
     *  استبدل/إبدال/تبديل/اتبدل, بدلكش/
     *  بدلهاش/بدليش/بدلش/بدلكوش (שלילת ـش),
     *  بدلاً/بدلٌ/بدلٍ/بدلا/بدلان/بدلين/
     *  بدلما אינם נכנסים ונשמרים כמקודם
     *  (תנוין בדלן/בדלון). מנוקד־יחס
     *  بَدَلَكَ/بَدَلَهَا/بَدَلْهَا (בי״ת
     *  ודל״ת בפתח) נשמר ומתיישר לגזע
     *  ב־badalNikud, ומנוקד־אחר
     *  (بِدَلَكَ/بُدَلَكَ, או דל״ת בסוכון/
     *  חיריק/שדה بَدْلَكَ/بَدِلَكَ/
     *  بَدَّلَكَ, או למ״ד בשדה بَدَلَّكَ)
     *  חסום שם. מחזיר {רגיל, מנוקד}. */
    private static String[] badalForms(String clean) {
        if (clean == null || clean.isEmpty()) return null;
        if (clean.length() > 4
                && (clean.charAt(0) == 'و'
                    || clean.charAt(0) == 'ف')) {
            String[] inner = badalForms(clean.substring(1));
            if (inner != null) {
                boolean waw = clean.charAt(0) == 'و';
                String nik = inner[1];
                // דגש־תחילה נופל אחרי תנועת התחילית:
                // וַבַדַלְהָא (דגש בי״ת הגזע),
                // וּבַבַדַלִכִי, וַכַבַדַלְהָא,
                // פַבַבַדַלְהָא (דגש בתחילית ב/כ)
                if (nik.length() > 2
                        && nik.charAt(2) == 'ּ'
                        && (nik.charAt(0) == 'ב'
                            || nik.charAt(0) == 'כ')) {
                    nik = nik.substring(0, 2)
                            + nik.substring(3);
                }
                // וּ רק לפני תחילית ב (ובבדלכי), לא
                // לפני בי״ת הגזע עצמה (ובדלך וַ־)
                return new String[]{(waw ? "ו" : "פ") + inner[0],
                    (waw ? (inner[0].startsWith("בב")
                            ? "וּ" : "וַ")
                            : "פַ") + nik};
            }
        }
        String preP = "", preN = "", body = clean;
        if (clean.length() > 4
                && "بلك".indexOf(clean.charAt(0)) >= 0
                && clean.substring(1).startsWith("بدل")) {
            char p = clean.charAt(0);
            preP = p == 'ب' ? "ב" : p == 'ل' ? "ל" : "כ";
            preN = p == 'ب' ? "בַּ" : p == 'ل' ? "לַ" : "כַּ";
            body = clean.substring(1);
        }
        if (!body.startsWith("بدل")) return null;
        String suf = body.substring(3);
        // כינוי, סיומת רגילה, סיומת מנוקדת על
        // הלמ״ד של הגזע (בדל/בַּדַל בלי
        // תנועה: בַּדַלִי, בַּדַלַךְ,
        // בַּדַלְהָא); אחרי תחילית דגש בי״ת
        // הגזע נופל (בַּבַדַלַךְ, לַבַדַלַךְ);
        // ني/ت/وا אינם כינוי כאן, ואין סיומת
        // ריקה (بدل חשופה נשמרת)
        String[][] pron = {
            {"هما", "הומא", "ְהוּמָא"},
            {"كما", "כומא", "ְכּוּמָא"},
            {"ها", "הא", "ְהָא"}, {"هم", "הום", "ְהוּם"},
            {"هن", "הון", "ְהוּן"}, {"نا", "נא", "ְנָא"},
            {"كم", "כום", "ְכּוּם"}, {"كن", "כון", "ְכּוּן"},
            {"كوا", "כו", "ְכּוּ"}, {"كو", "כו", "ְכּוּ"},
            {"كي", "כי", "ִכִי"}, {"كی", "כי", "ִכִי"},
            {"كי", "כי", "ִכִי"},
            {"ك", "ך", "ַךְ"},
            {"هو", "ו", "וּ"}, {"ه", "ו", "וּ"},
            {"و", "ו", "וּ"},
            {"ي", "י", "ִי"}, {"ى", "י", "ִי"},
            {"چ", "צ׳", "ִצ׳"}, {"ج", "צ׳", "ִצ׳"}};
        for (String[] pr : pron) {
            if (!suf.equals(pr[0])) continue;
            return new String[]{preP + "בדל" + pr[1],
                preN + (preP.isEmpty()
                        ? "בַּדַל" : "בַדַל") + pr[2]};
        }
        return null;
    }

    private static String badalNikud(String arClean,
            String arRaw) {
        // תנוין אינו נכנס: بدلٌ בדלון נשמר
        // בשלד, לא בַּדַל בלי ה־ון; ומנוקד
        // שאינו badal (בי״ת בחיריק/קובוץ/
        // שדה: بِدَلَكَ/بُدَلَكَ, או דל״ת
        // הגזע בסוכון/חיריק/קובוץ/שדה:
        // بَدْلَكَ/بَدِلَكَ/بَدَّلَكَ, או
        // למ״ד בשדה بَدَلَّكَ) אינו נדרס
        // לבמקום/תמורת, נשמר כמקודם;
        // מנוקד־יחס (بَدَلَكَ/بَدَلَهَا/
        // بَدَلْهَا, בי״ת ודל״ת בפתח) נשמר
        // ומתיישר לגזע. הבדיקה על אותיות
        // הגזע בלבד, לא על תחילית ב/ל/כ:
        // بِبَدَلِكَ מתיישר בַּבַדַלַךְ,
        // הבי״ת הראשונה תחילית והשנייה גזע.
        if (arRaw != null && (arRaw.contains("\u064b")
                || arRaw.contains("\u064c")
                || arRaw.contains("\u064d"))) return null;
        String[] f = badalForms(arClean);
        if (f == null) return null;
        if (arRaw != null) {
            int stem = arClean.indexOf("بدل");
            java.util.List<String> marks =
                    new java.util.ArrayList<>();
            for (int i = 0; i < arRaw.length(); i++) {
                char c = arRaw.charAt(i);
                if (isMark(c)) {
                    if (!marks.isEmpty()) {
                        int last = marks.size() - 1;
                        marks.set(last, marks.get(last) + c);
                    }
                } else {
                    marks.add("");
                }
            }
            if (stem >= 0 && marks.size() > stem + 2) {
                String ba = marks.get(stem);
                String dal = marks.get(stem + 1);
                String lam = marks.get(stem + 2);
                if (ba.contains("\u0650")
                        || ba.contains("\u064f")
                        || ba.contains("\u0651")
                        || dal.contains("\u0652")
                        || dal.contains("\u0650")
                        || dal.contains("\u064f")
                        || dal.contains("\u0651")
                        || lam.contains("\u0651")) return null;
            }
        }
        return f[1];
    }

    /** 61.0-translit: عيون (ʿuyūn, עיניים) עם
     *  כינוי נדבק כפי ששרים, ותחילית
     *  ו/פ/ב/ל/כ וכפולות ו/פ+ב/ל/כ. הגזע
     *  עיון־/עֻיוּנ־ כמו عيون עיון עֻיוּן
     *  ו־عيوني עיוני עֻיוּנִי שכבר נכונים,
     *  ותנועת הכינוי על הנו״ן כמו رغمكي
     *  רַעְ׳מִכִי ו־بدلها בַּדַלְהָא:
     *  عيوني/عيونى עיוני עֻיוּנִי, عيونك
     *  עיונך עֻיוּנַךְ, عيونكي/عيونكی/
     *  عيونكי עיונכי עֻיוּנִכִי (לא עיוניכי
     *  עִיוּנִיכִי של המילון ולא עיונך בלי
     *  כי), عيونه/عيونهو/عيونو עיונו
     *  עֻיוּנוּ (לא עיונהו עֻיוּנָהוּ),
     *  عيونها עיונהא עֻיוּנְהָא (לא
     *  עֻיוּנַהָא בפתח מדומה), عيوننا
     *  עֻיוּנְנָא, عيونكم עיונכום
     *  עֻיוּנְכּוּם (דגש בכ״ף אחרי שווא
     *  נח), عيونكن עֻיוּנְכּוּן, عيونكو/
     *  عيونكوا עיונכו עֻיוּנְכּוּ (לא
     *  עְיוּנְכוּ), عيونهم עיונהום
     *  עֻיוּנְהוּם, عيونهن עֻיוּנְהוּן,
     *  عيونكما עיונכומא עֻיוּנְכּוּמָא (לא
     *  עִיוּנַכוּמַא) ו־عيونهما עיונהומא
     *  עֻיוּנְהוּמָא, عيونچ/عيونج עיונצ׳
     *  עֻיוּנִצ׳ (לא עֻיוּנְצ׳ בשווא מדומה).
     *  תחיליות: وعيونها ועיונהא
     *  וַעֻיוּנְהָא, فعيونه פעיונו
     *  פַעֻיוּנוּ, بعيونك בעיונך
     *  בַּעֻיוּנַךְ, لعيونها לעיונהא
     *  לַעֻיוּנְהָא (לא לַעְיוּנְהָא),
     *  كعيونك כעיונך כַּעֻיוּנַךְ,
     *  وبعيونكي ובעיונכי וּבַעֻיוּנִכִי
     *  (דגש הבי״ת נופל אחרי תנועת
     *  התחילית), فبعيونها פבעיונהא
     *  פַבַעֻיוּנְהָא (לא פַבַּעֻ־ בדגש
     *  מדומה), ولعيونك ולעיונך
     *  וַלַעֻיוּנַךְ, وكعيونها וכעיונהא
     *  וַכַעֻיוּנְהָא (לא וַכַּ־). שווא נח
     *  רק בנו״ן לפני הא/נא/כום/הום/כון/
     *  הון/כו/כומא/הומא, פתח רק בתחילית
     *  ולפני ך, חיריק רק בכינוי י/כי/צ׳,
     *  דגש רק בכ״ף אחרי שווא נח ובתחילית
     *  ב/כ בראש מילה. רק גזע מדויק + כינוי
     *  מדויק, ואין סיומת ריקה: عيون חשופה
     *  עיון עֻיוּן ו־وعيون/العيون/بالعيون
     *  וצירופי־שיר عيون الليل עיון אלליל
     *  ו־ليلة عيونك לילת עיונך (סמיכות
     *  אמיתית) נשמרים, عيونا/عيونات/
     *  عيونية/عيونين/عيونان, عينيه/عينيا
     *  (אמל חיאתי: עיניה/עיניא, לא עיונה),
     *  عيونش/عيونكش (שלילת ـش), عيوناً/
     *  عيونٌ אינם נכנסים ונשמרים כמקודם.
     *  מנוקד־יחס عُيُونُكَ/عُيُونَهَا (עי״ן
     *  בקובוץ) נשמר ומתיישר לגזע
     *  ב־uyunNikud, ומנוקד־אחר
     *  (عَيُونَكَ/عِيُونَكَ, או נו״ן בשדה)
     *  חסום שם. מחזיר {רגיל, מנוקד}. */
    private static String[] uyunForms(String clean) {
        if (clean == null || clean.isEmpty()) return null;
        if (clean.length() > 5
                && (clean.charAt(0) == 'و'
                    || clean.charAt(0) == 'ف')) {
            String[] inner = uyunForms(clean.substring(1));
            if (inner != null) {
                boolean waw = clean.charAt(0) == 'و';
                String nik = inner[1];
                // דגש־תחילה נופל אחרי תנועת התחילית:
                // וּבַעֻיוּנִכִי, וַכַעֻיוּנְהָא,
                // פַבַעֻיוּנְהָא (דגש בתחילית ב/כ)
                if (nik.length() > 2
                        && nik.charAt(2) == 'ּ'
                        && (nik.charAt(0) == 'ב'
                            || nik.charAt(0) == 'כ')) {
                    nik = nik.substring(0, 2)
                            + nik.substring(3);
                }
                // וּ רק לפני תחילית ב (ובעיונכי), לא
                // לפני עי״ן הגזע עצמה (ועיונהא וַ־)
                return new String[]{(waw ? "ו" : "פ") + inner[0],
                    (waw ? (inner[0].startsWith("ב")
                            ? "וּ" : "וַ")
                            : "פַ") + nik};
            }
        }
        String preP = "", preN = "", body = clean;
        if (clean.length() > 5
                && "بلك".indexOf(clean.charAt(0)) >= 0
                && clean.substring(1).startsWith("عيون")) {
            char p = clean.charAt(0);
            preP = p == 'ب' ? "ב" : p == 'ل' ? "ל" : "כ";
            preN = p == 'ب' ? "בַּ" : p == 'ل' ? "לַ" : "כַּ";
            body = clean.substring(1);
        }
        if (!body.startsWith("عيون")) return null;
        String suf = body.substring(4);
        // כינוי, סיומת רגילה, סיומת מנוקדת על
        // הנו״ן של הגזע (עיון/עֻיוּנ בלי
        // תנועה: עֻיוּנִי, עֻיוּנַךְ,
        // עֻיוּנְהָא); ني/ت/وا אינם כינוי
        // כאן, ואין סיומת ריקה (عيون חשופה
        // נשמרת)
        String[][] pron = {
            {"هما", "הומא", "ְהוּמָא"},
            {"كما", "כומא", "ְכּוּמָא"},
            {"ها", "הא", "ְהָא"}, {"هم", "הום", "ְהוּם"},
            {"هن", "הון", "ְהוּן"}, {"نا", "נא", "ְנָא"},
            {"كم", "כום", "ְכּוּם"}, {"كن", "כון", "ְכּוּן"},
            {"كوا", "כו", "ְכּוּ"}, {"كو", "כו", "ְכּוּ"},
            {"كي", "כי", "ִכִי"}, {"كی", "כי", "ִכִי"},
            {"كי", "כי", "ִכִי"},
            {"ك", "ך", "ַךְ"},
            {"هو", "ו", "וּ"}, {"ه", "ו", "וּ"},
            {"و", "ו", "וּ"},
            {"ي", "י", "ִי"}, {"ى", "י", "ִי"},
            {"چ", "צ׳", "ִצ׳"}, {"ج", "צ׳", "ִצ׳"}};
        for (String[] pr : pron) {
            if (!suf.equals(pr[0])) continue;
            return new String[]{preP + "עיונ" + pr[1],
                preN + "עֻיוּנ" + pr[2]};
        }
        return null;
    }

    private static String uyunNikud(String arClean,
            String arRaw) {
        // תנוין אינו נכנס: عيونٌ עיון נשמר
        // בשלד; ומנוקד שאינו ʿuyūn (עי״ן
        // בפתח/חיריק/שדה: عَيُونَكَ/
        // عِيُونَكَ, או יו״ד/נו״ן בשדה) אינו
        // נדרס לעיניים, נשמר כמקודם;
        // מנוקד־יחס (عُيُونُكَ/عُيُونَهَا,
        // עי״ן בקובוץ) נשמר ומתיישר לגזע.
        // הבדיקה על אותיות הגזע בלבד, לא על
        // תחילית ב/ל/כ: بِعُيُونِكَ מתיישר
        // בַּעֻיוּנַךְ.
        if (arRaw != null && (arRaw.contains("\u064b")
                || arRaw.contains("\u064c")
                || arRaw.contains("\u064d"))) return null;
        String[] f = uyunForms(arClean);
        if (f == null) return null;
        if (arRaw != null) {
            int stem = arClean.indexOf("عيون");
            java.util.List<String> marks =
                    new java.util.ArrayList<>();
            for (int i = 0; i < arRaw.length(); i++) {
                char c = arRaw.charAt(i);
                if (isMark(c)) {
                    if (!marks.isEmpty()) {
                        int last = marks.size() - 1;
                        marks.set(last, marks.get(last) + c);
                    }
                } else {
                    marks.add("");
                }
            }
            if (stem >= 0 && marks.size() > stem + 3) {
                String ayn = marks.get(stem);
                String ya = marks.get(stem + 1);
                String nun = marks.get(stem + 3);
                if (ayn.contains("\u064e")
                        || ayn.contains("\u0650")
                        || ayn.contains("\u0651")
                        || ya.contains("\u0651")
                        || nun.contains("\u0651")) return null;
            }
        }
        return f[1];
    }

    /** 61.1-translit: قلب (לב) עם כינוי נדבק
     *  כפי ששרים, ותחילית ו/פ/ב/ל/כ וכפולות
     *  ו/פ+ב/ל/כ. הגזע קלב־/קַלְב־ כמו
     *  قلب קלב קַלְבּ ו־قلبي קלבי קַלְבִּי
     *  ו־قلبها קלבהא קַלְבַּהָא שכבר נכונים
     *  בכל המערכת (לא אלב־), ותנועת הכינוי
     *  על הבי״ת כמו بدلها בַּדַלְהָא
     *  ו־عيونها עֻיוּנְהָא: قلبي/قلبى קלבי
     *  קַלְבִּי, قلبك קלבך קַלְבַּךְ,
     *  قلبكي/قلبكی/قلبكי קלבכי קַלְבִּכִי
     *  (לא קלביכי קַלְבִּיכִי של המילון ולא
     *  קלבך בלי כי), قلبه/قلبهو/قلبو קלבו
     *  קַלְבּוּ (לא קלבהו קַלְבַָּהוּ),
     *  قلبها קלבהא קַלְבַּהָא, قلبنا קלבנא
     *  קַלְבְּנָא, قلبكم קלבכום
     *  קַלְבֻּכּוּם, قلبكن קַלְבְּכוּן,
     *  قلبكو/قلبكوا קלבכו קַלְבְּכוּ,
     *  قلبهم קלבהום קַלְבְּהוּם, قلبهن
     *  קַלְבְּהוּן, قلبكما קלבכומא
     *  קַלְבְּכוּמָא (לא קַלְבְּכוּמַא בפתח
     *  סופי), قلبهما קלבהומא
     *  קַלְבְּהוּמָא, قلبچ/قلبج קלבצ׳
     *  קַלְבִּצ׳ (לא קַלְבְּץ׳ בשווא מדומה).
     *  תחיליות: وقلبها וקלבהא
     *  וַקַלְבַּהָא, فقلبك פקלבך
     *  פַקַלְבַּךְ, بقلبكي בקלבכי
     *  בַּקַלְבִּכִי (לא בַּקְלְבְּכִּי),
     *  لقلبك לקלבך לַקַלְבַּךְ (לא
     *  לְקַלְבַּךְ), كقلبكي כקלבכי
     *  כַּקַלְבִּכִי, وبقلبكي ובקלבכי
     *  וּבַקַלְבִּכִי (דגש הבי״ת נופל אחרי
     *  תנועת התחילית), فبقلبها פבקלבהא
     *  פַבַקַלְבַּהָא (לא פַבַּ־ בדגש
     *  מדומה), ولقلبك ולקלבך
     *  וַלַקַלְבַּךְ, وكقلبها וכקלבהא
     *  וַכַקַלְבַּהָא (לא וַכַּ־). שווא נח
     *  רק בבי״ת לפני נא/כון/כו/הום/הון/
     *  כומא/הומא, פתח רק בקו״ף הגזע,
     *  בתחילית, לפני ך ולפני הא, חיריק רק
     *  בכינוי י/כי/צ׳, קובוץ רק לפני כום
     *  כמקודם, דגש רק בבי״ת הגזע ובתחילית
     *  ב/כ בראש מילה. רק גזע מדויק + כינוי
     *  מדויק, ואין סיומת ריקה: قلب חשופה
     *  קלב קַלְבּ ו־وقلب/بقلب/القلب/بالقلب
     *  וצירופי־שיר قلب الليل קלב אלליל
     *  ו־ليلة قلبك לילת קלבך (סמיכות
     *  אמיתית) נשמרים, قلبة/قلبات/قلبين/
     *  قلبان/قلبا, يقلب/تقلب/يقلبك (פועל),
     *  قلبني/قلبت/قلبتي (ني/ת), قلوب/قلوبي,
     *  قلبكش/قلبهاش/قلبيش/قلبش/قلبكوش
     *  (שלילת ـش), قلباً/قلبٌ/قلبٍ אינם
     *  נכנסים ונשמרים כמקודם (תנוין
     *  קלבן/קלבון/קלבין). מנוקד־יחס
     *  قَلْبُكَ/قَلْبُهَا/قَلْبُنَا (קו״ף
     *  בפתח, למ״ד בסוכון) נשמר ומתיישר
     *  לגזע ב־qalbNikud, ומנוקד־אחר
     *  (قِلْبُكَ/قُلْبُكَ, או למ״ד בפתח/שדה
     *  قَلَبُكَ/قَلَّبُكَ, או בי״ת בשדה)
     *  חסום שם. מחזיר {רגיל, מנוקד}. */
    private static String[] qalbForms(String clean) {
        if (clean == null || clean.isEmpty()) return null;
        if (clean.length() > 4
                && (clean.charAt(0) == 'و'
                    || clean.charAt(0) == 'ف')) {
            String[] inner = qalbForms(clean.substring(1));
            if (inner != null) {
                boolean waw = clean.charAt(0) == 'و';
                String nik = inner[1];
                // דגש־תחילה נופל אחרי תנועת התחילית:
                // וּבַקַלְבִּכִי, וַכַקַלְבַּהָא,
                // פַבַקַלְבַּהָא (דגש בתחילית ב/כ)
                if (nik.length() > 2
                        && nik.charAt(2) == 'ּ'
                        && (nik.charAt(0) == 'ב'
                            || nik.charAt(0) == 'כ')) {
                    nik = nik.substring(0, 2)
                            + nik.substring(3);
                }
                // וּ רק לפני תחילית ב (ובקלבכי), לא
                // לפני קו״ף הגזע עצמה (וקלבהא וַ־)
                return new String[]{(waw ? "ו" : "פ") + inner[0],
                    (waw ? (inner[0].startsWith("ב")
                            ? "וּ" : "וַ")
                            : "פַ") + nik};
            }
        }
        String preP = "", preN = "", body = clean;
        if (clean.length() > 4
                && "بلك".indexOf(clean.charAt(0)) >= 0
                && clean.substring(1).startsWith("قلب")) {
            char p = clean.charAt(0);
            preP = p == 'ب' ? "ב" : p == 'ل' ? "ל" : "כ";
            preN = p == 'ب' ? "בַּ" : p == 'ل' ? "לַ" : "כַּ";
            body = clean.substring(1);
        }
        if (!body.startsWith("قلب")) return null;
        String suf = body.substring(3);
        // כינוי, סיומת רגילה, סיומת מנוקדת על
        // הבי״ת של הגזע (קלב/קַלְב בלי
        // תנועה: קַלְבִּי, קַלְבַּךְ,
        // קַלְבַּהָא, קַלְבְּנָא); ني/ת/وا
        // אינם כינוי כאן, ואין סיומת ריקה
        // (قلب חשופה נשמרת)
        String[][] pron = {
            {"هما", "הומא", "ְּהוּמָא"},
            {"كما", "כומא", "ְּכוּמָא"},
            {"ها", "הא", "ַּהָא"}, {"هم", "הום", "ְּהוּם"},
            {"هن", "הון", "ְּהוּן"}, {"نا", "נא", "ְּנָא"},
            {"كم", "כום", "ֻּכּוּם"}, {"كن", "כון", "ְּכוּן"},
            {"كوا", "כו", "ְּכוּ"}, {"كو", "כו", "ְּכוּ"},
            {"كي", "כי", "ִּכִי"}, {"كی", "כי", "ִּכִי"},
            {"كי", "כי", "ִּכִי"},
            {"ك", "ך", "ַּךְ"},
            {"هو", "ו", "ּוּ"}, {"ه", "ו", "ּוּ"},
            {"و", "ו", "ּוּ"},
            {"ي", "י", "ִּי"}, {"ى", "י", "ִּי"},
            {"چ", "צ׳", "ִּצ׳"}, {"ج", "צ׳", "ִּצ׳"}};
        for (String[] pr : pron) {
            if (!suf.equals(pr[0])) continue;
            return new String[]{preP + "קלב" + pr[1],
                preN + "קַלְב" + pr[2]};
        }
        return null;
    }

    private static String qalbNikud(String arClean,
            String arRaw) {
        // תנוין אינו נכנס: قلبٌ קלבון נשמר
        // בשלד; ומנוקד שאינו qalb (קו״ף
        // בחיריק/קובוץ/שדה: قِلْبُكَ/
        // قُلْبُكَ, או למ״ד בפתח/חיריק/
        // קובוץ/שדה: قَلَبُكَ/قَلَّبُكَ, או
        // בי״ת בשדה) אינו נדרס ללב, נשמר
        // כמקודם; מנוקד־יחס (قَلْبُكَ/
        // قَلْبُهَا/قَلْبُنَا, קו״ף בפתח ולמ״ד
        // בסוכון) נשמר ומתיישר לגזע.
        // הבדיקה על אותיות הגזע בלבד, לא על
        // תחילית ב/ל/כ: بِقَلْبِكَ מתיישר
        // בַּקַלְבַּךְ.
        if (arRaw != null && (arRaw.contains("\u064b")
                || arRaw.contains("\u064c")
                || arRaw.contains("\u064d"))) return null;
        String[] f = qalbForms(arClean);
        if (f == null) return null;
        if (arRaw != null) {
            int stem = arClean.indexOf("قلب");
            java.util.List<String> marks =
                    new java.util.ArrayList<>();
            for (int i = 0; i < arRaw.length(); i++) {
                char c = arRaw.charAt(i);
                if (isMark(c)) {
                    if (!marks.isEmpty()) {
                        int last = marks.size() - 1;
                        marks.set(last, marks.get(last) + c);
                    }
                } else {
                    marks.add("");
                }
            }
            if (stem >= 0 && marks.size() > stem + 2) {
                String qaf = marks.get(stem);
                String lam = marks.get(stem + 1);
                String ba = marks.get(stem + 2);
                if (qaf.contains("\u0650")
                        || qaf.contains("\u064f")
                        || qaf.contains("\u0651")
                        || lam.contains("\u064e")
                        || lam.contains("\u0650")
                        || lam.contains("\u064f")
                        || lam.contains("\u0651")
                        || ba.contains("\u0651")) return null;
            }
        }
        return f[1];
    }

    /** 61.2-translit: حياة (חיים) עם כינוי
     *  נדבק כפי ששרים, ותחילית ו/פ/ב/ל/כ
     *  וכפולות ו/פ+ב/ל/כ. הגזע חייאת־/
     *  חַיָּאת־ כמו حياتي חייאתי חַיָּאתִי
     *  ו־حياتها חייאתהא חַיָּאתְהָא ו־حياتنا
     *  חַיָּאתְּנָא שכבר נכונים, ותנועת
     *  הכינוי על התי״ו כמו قلبها/عيونها:
     *  حياتك חייאתך חַיָּאתַךְ (לא
     *  חִייָאתִך), حياتكي/حياتكی/حياتكי
     *  חייאתכי חַיָּאתִכִי (לא חייאתיכי
     *  חִייָאתִיכִי של המילון ולא חיאתך
     *  בלי כי), حياته/حياتهو/حياتو חייאתו
     *  חַיָּאתוּ (לא חיאתהו/חיאתו בלי
     *  יו״ד), حياتها חייאתהא חַיָּאתְהָא,
     *  حياتنا חייאתנא חַיָּאתְּנָא, حياتكم
     *  חייאתכום חַיָּאתְכּוּם (לא חיאתכום),
     *  حياتكن חייאתכון חַיָּאתְכוּן,
     *  حياتكو/حياتكوا חייאתכו חַיָּאתְכוּ,
     *  حياتهم חייאתהום חַיָּאתְהוּם (לא
     *  חיאתהום), حياتهن חייאתהון
     *  חַיָּאתְהוּן, حياتكما חייאתכומא
     *  חַיָּאתְכוּמָא (לא חִייָאתַכוּמַא),
     *  حياتهما חייאתהומא חַיָּאתְהוּמָא,
     *  حياتچ/حياتج חייאתצ׳ חַיָּאתִצ׳ (לא
     *  חַיָּאתְץ׳ בשווא מדומה).
     *  תחיליות: وحياتكي וחייאתכי
     *  וַחַיָּאתִכִי (לא וַחִייָאתַכִי),
     *  فحياتك פחייאתך פַחַיָּאתַךְ (לא
     *  פַּחִייָאתִך בדגש מדומה), بحياتكي
     *  בחייאתכי בַּחַיָּאתִכִי, لحياتك
     *  לחייאתך לַחַיָּאתַךְ (לא לחיאתך
     *  לַחִיאתִך), كحياتكي כחייאתכי
     *  כַּחַיָּאתִכִי, وبحياتكي ובחייאתכי
     *  וּבַחַיָּאתִכִי (דגש הבי״ת נופל
     *  אחרי תנועת התחילית), فبحياتها
     *  פבחייאתהא פַבַחַיָּאתְהָא,
     *  ולحياتك ולחייאתך וַלַחַיָּאתַךְ
     *  (לא וַלְחִיאתִך), وكحياتها
     *  וכחייאתהא וַכַחַיָּאתְהָא.
     *  שווא נח רק בתי״ו לפני הא/נא/כום/
     *  כון/כו/הום/הון/כומא/הומא, פתח רק
     *  בחי״ת הגזע, בתחילית ולפני ך, חיריק
     *  רק בכינוי י/כי/צ׳, דגש רק ביו״ד
     *  הגזע ובתחילית ב/כ בראש מילה.
     *  רק גזע מדויק حيات + כינוי מדויק,
     *  ואין סיומת ריקה: حياة חשופה חייאה
     *  חַיָּאה ו־وحياة/الحياة/بالحياة
     *  וצירופי־שיר حياة عينيك חייאת
     *  עיניך (סמיכות אמיתית) ו־ليلة
     *  حياتك לילת חייאתך נשמרים, حيات
     *  חשופה חיאת, حياتان/حياتين/حياتات,
     *  يحيا/تحيا/حيا (פועל), حياتني/
     *  حياتت (ني/ת), حيوات,
     *  حياتكش/حياتهاش/حياتيش/حياتش
     *  (שלילת ـش), حياةً/حياةٌ/حياةٍ אינם
     *  נכנסים ונשמרים כמקודם (תנוין
     *  חייאתן/חייאתון/חייאתין).
     *  מנוקד־יחס حَيَاتُكَ/حَيَاتُهَا/
     *  حَيَاتُنَا (חי״ת ויו״ד בפתח) נשמר
     *  ומתיישר לגזע ב־hayahNikud,
     *  ומנוקד־אחר (حِيَاتُكَ/حُيَاتُكَ, או
     *  יו״ד בשדה/סוכון حَيَّاتُكَ, או תי״ו
     *  בשדה) חסום שם. מחזיר {רגיל, מנוקד}. */
    private static String[] hayahForms(String clean) {
        if (clean == null || clean.isEmpty()) return null;
        if (clean.length() > 5
                && (clean.charAt(0) == 'و'
                    || clean.charAt(0) == 'ف')) {
            String[] inner = hayahForms(clean.substring(1));
            if (inner != null) {
                boolean waw = clean.charAt(0) == 'و';
                String nik = inner[1];
                // דגש־תחילה נופל אחרי תנועת התחילית:
                // וּבַחַיָּאתִכִי, וַכַחַיָּאתְהָא,
                // פַבַחַיָּאתְהָא (דגש בתחילית ב/כ)
                if (nik.length() > 2
                        && nik.charAt(2) == 'ּ'
                        && (nik.charAt(0) == 'ב'
                            || nik.charAt(0) == 'כ')) {
                    nik = nik.substring(0, 2)
                            + nik.substring(3);
                }
                // וּ רק לפני תחילית ב (ובחייאתכי), לא
                // לפני חי״ת הגזע עצמה (וחייאתהא וַ־)
                return new String[]{(waw ? "ו" : "פ") + inner[0],
                    (waw ? (inner[0].startsWith("ב")
                            ? "וּ" : "וַ")
                            : "פַ") + nik};
            }
        }
        String preP = "", preN = "", body = clean;
        if (clean.length() > 5
                && "بلك".indexOf(clean.charAt(0)) >= 0
                && clean.substring(1).startsWith("حيات")) {
            char p = clean.charAt(0);
            preP = p == 'ب' ? "ב" : p == 'ل' ? "ל" : "כ";
            preN = p == 'ب' ? "בַּ" : p == 'ل' ? "לַ" : "כַּ";
            body = clean.substring(1);
        }
        if (!body.startsWith("حيات")) return null;
        String suf = body.substring(4);
        // כינוי, סיומת רגילה, סיומת מנוקדת על
        // התי״ו של הגזע (חייאת/חַיָּאת בלי
        // תנועה: חַיָּאתִי, חַיָּאתַךְ,
        // חַיָּאתְהָא, חַיָּאתְּנָא); ني/ת
        // אינם כינוי כאן, ואין סיומת ריקה
        // (حيات חשופה נשמרת)
        String[][] pron = {
            {"هما", "הומא", "ְהוּמָא"},
            {"كما", "כומא", "ְכוּמָא"},
            {"ها", "הא", "ְהָא"}, {"هم", "הום", "ְהוּם"},
            {"هن", "הון", "ְהוּן"}, {"نا", "נא", "ְּנָא"},
            {"كم", "כום", "ְכּוּם"}, {"كن", "כון", "ְכוּן"},
            {"كوا", "כו", "ְכוּ"}, {"كو", "כו", "ְכוּ"},
            {"كي", "כי", "ִכִי"}, {"كی", "כי", "ִכִי"},
            {"كי", "כי", "ִכִי"},
            {"ك", "ך", "ַךְ"},
            {"هو", "ו", "וּ"}, {"ه", "ו", "וּ"},
            {"و", "ו", "וּ"},
            {"ي", "י", "ִי"}, {"ى", "י", "ִי"},
            {"چ", "צ׳", "ִצ׳"}, {"ج", "צ׳", "ִצ׳"}};
        for (String[] pr : pron) {
            if (!suf.equals(pr[0])) continue;
            return new String[]{preP + "חייאת" + pr[1],
                preN + "חַיָּאת" + pr[2]};
        }
        return null;
    }

    private static String hayahNikud(String arClean,
            String arRaw) {
        // תנוין אינו נכנס: حياةٌ חייאתון נשמר
        // בשלד; ומנוקד שאינו hayah (חי״ת
        // בחיריק/קובוץ/שדה/סוכון: حِيَاتُكَ/
        // حُيَاتُكَ, או יו״ד בחיריק/קובוץ/
        // שדה/סוכון: حَيَّاتُكَ/حَيْاتك, או
        // תי״ו בשדה) אינו נדרס לחיים, נשמר
        // כמקודם; מנוקד־יחס (حَيَاتُكَ/
        // حَيَاتُهَا/حَيَاتُنَا, חי״ת ויו״ד
        // בפתח) נשמר ומתיישר לגזע.
        // הבדיקה על אותיות הגזע בלבד, לא על
        // תחילית ב/ל/כ: بِحَيَاتِكَ מתיישר
        // בַּחַיָּאתַךְ.
        if (arRaw != null && (arRaw.contains("\u064b")
                || arRaw.contains("\u064c")
                || arRaw.contains("\u064d"))) return null;
        String[] f = hayahForms(arClean);
        if (f == null) return null;
        if (arRaw != null) {
            int stem = arClean.indexOf("حيات");
            java.util.List<String> marks =
                    new java.util.ArrayList<>();
            for (int i = 0; i < arRaw.length(); i++) {
                char c = arRaw.charAt(i);
                if (isMark(c)) {
                    if (!marks.isEmpty()) {
                        int last = marks.size() - 1;
                        marks.set(last, marks.get(last) + c);
                    }
                } else {
                    marks.add("");
                }
            }
            if (stem >= 0 && marks.size() > stem + 3) {
                String ha = marks.get(stem);
                String ya = marks.get(stem + 1);
                String ta = marks.get(stem + 3);
                if (ha.contains("\u0650")
                        || ha.contains("\u064f")
                        || ha.contains("\u0651")
                        || ha.contains("\u0652")
                        || ya.contains("\u0650")
                        || ya.contains("\u064f")
                        || ya.contains("\u0651")
                        || ya.contains("\u0652")
                        || ta.contains("\u0651")) return null;
            }
        }
        return f[1];
    }

    /** 61.3-translit: روح (נפש) עם כינוי נדבק
     *  כפי ששרים, ותחילית ו/פ/ב/ל/כ וכפולות
     *  ו/פ+ב/ל/כ. הגזע רוח־/רוּח־ כמו
     *  روح רוח רוּח ו־روحي רוחי רוּחִי
     *  ו־روحك רוחך רוּחַךְ שכבר נכונים,
     *  ותנועת הכינוי על החי״ת כמו
     *  حياتها חַיָּאתְהָא ו־عيونها
     *  עֻיוּנְהָא: روحي/روحى רוחי רוּחִי,
     *  روحك רוחך רוּחַךְ, روحكي/روحكی/
     *  روحكי רוחכי רוּחִכִי (לא רוחיכי
     *  רוּחִיכִי של המילון ולא רוחך בלי
     *  כי), روحه/روحهو/روحو רוחו רוּחוּ
     *  (לא רוחהו רוּחָהוּ), روحها רוחהא
     *  רוּחְהָא (לא רוּחַהָא בפתח מדומה,
     *  כמו بروحها בִּרוּחְהָא שכבר נכון),
     *  روحنا רוחנא רוּחְנָא, روحكم רוחכום
     *  רוּחְכּוּם, روحكن רוחכון רוּחְכוּן
     *  (לא רוּחכוּן בלי שווא), روحكو/
     *  روحكوا רוחכו רוּחְכוּ, روحهم רוחהום
     *  רוּחְהוּם, روحهن רוחהון רוּחְהוּן
     *  (לא רוּחהוּן), روحكما רוחכומא
     *  רוּחְכוּמָא (לא רוּחַכוּמַא),
     *  روحهما רוחהומא רוּחְהוּמָא (לא
     *  רוּחַהוּמַא), روحچ/روحج רוחצ׳
     *  רוּחִצ׳ (לא רוּחְץ׳ בשווא מדומה).
     *  תחיליות: וروحكي ורוחכי וַרוּחִכִי
     *  (לא וַרוּחַכִי), فروحكي פרוחכי
     *  פַרוּחִכִי (לא פַּרוּחַכִי בדגש
     *  מדומה), ברوحي ברוחי בִּרוּחִי
     *  ו־بروحها בִּרוּחְהָא ו־بروحكي
     *  בִּרוּחִכִי נשמרים כמקודם (בִּ־ של
     *  לבד, לא בַּ־), וגם بروحهو ברוחו
     *  בִּרוּחוּ ו־بروحكوا בִּרוּחְכוּ
     *  ו־بروحكی בִּרוּחִכִי ו־بروحچ
     *  בִּרוּחִצ׳ ו־بروحكم בִּרוּחְכּוּם
     *  כדפוס حياتكم, لروحكي לרוחכי
     *  לַרוּחִכִי, كروحكي כרוחכי כַּרוּחִכִי,
     *  وبروحكي וברוחכי וַבִרוּחִכִי ו־
     *  وبروحهو וַבִרוּחוּ (לא וּבַרוּחָהוּ),
     *  فبروحها פַבִרוּחְהָא, ولروحك ולרוחך
     *  וַלַרוּחַךְ, وكروحها וכרוחהא
     *  וַכַרוּחְהָא (לא וַכַּ־), פكروحكي
     *  פכרוחכי פַכַרוּחִכִי, وفروحك
     *  וַפַרוּחַךְ, ففروحها פַפַרוּחְהָא.
     *  שווא נח רק בחי״ת לפני הא/נא/כום/
     *  כון/כו/הום/הון/כומא/הומא, פתח רק
     *  בתחילית ולפני ך, חיריק רק בכינוי
     *  י/כי/צ׳ ובתחילית ב, דגש רק בכ״ף
     *  של כום ובתחילית ב/כ בראש מילה.
     *  רק גזע מדויק روح + כינוי מדויק,
     *  ואין סיומת ריקה: روح חשופה רוח
     *  רוּח ו־الروح ארוח ו־روح الليل רוח
     *  אלליל ו־ليلة روحك לילת רוחך
     *  (סמיכות אמיתית) נשמרים, روحي
     *  כרוחני באותה צורה רוחי רוּחִי
     *  ו־روحية/روحاني אינם המשפחה,
     *  يروح/تروح/نروح/اروح/بيروح פועל
     *  הולך בדיאלקט אינו נהרג, روحوا/
     *  روحني/روحت/روحتي (وا/ني/ת),
     *  ارواح/جروح, روحكش/روحهاش/روحيش/
     *  روحش (שלילת ـش), روحاً/روحٌ/روحٍ
     *  אינם נכנסים ונשמרים כמקודם
     *  (תנוין רוחן/רוחון/רוחין).
     *  מנוקד־יחס رُوحُكَ/رُوحُهَا/
     *  رُوحُنَا (רי״ש בדמה) נשמר ומתיישר
     *  לגזע ב־ruhNikud, ומנוקד־אחר
     *  (رَوَحُكَ/رَوْحك, או ו״ו בשדה
     *  رُوَّحُكَ, או חי״ת בשדה) חסום שם.
     *  מחזיר {רגיל, מנוקד}. */
    private static String[] ruhForms(String clean) {
        if (clean == null || clean.isEmpty()) return null;
        if (clean.length() > 4
                && (clean.charAt(0) == 'و'
                    || clean.charAt(0) == 'ف')) {
            String[] inner = ruhForms(clean.substring(1));
            if (inner != null) {
                boolean waw = clean.charAt(0) == 'و';
                String nik = inner[1];
                // דגש־תחילה נופל אחרי תנועת התחילית:
                // וַבִרוּחִכִי, וַכַרוּחְהָא,
                // פַבִרוּחְהָא (דגש בתחילית ב/כ;
                // וַ־ גם לפני ב, לא וּ־)
                if (nik.length() > 2
                        && nik.charAt(2) == 'ּ'
                        && (nik.charAt(0) == 'ב'
                            || nik.charAt(0) == 'כ')) {
                    nik = nik.substring(0, 2)
                            + nik.substring(3);
                }
                return new String[]{(waw ? "ו" : "פ") + inner[0],
                    (waw ? "וַ" : "פַ") + nik};
            }
        }
        String preP = "", preN = "", body = clean;
        if (clean.length() > 4
                && "بلك".indexOf(clean.charAt(0)) >= 0
                && clean.substring(1).startsWith("روح")) {
            char p = clean.charAt(0);
            preP = p == 'ب' ? "ב" : p == 'ل' ? "ל" : "כ";
            // בִּ־ של ברוחי נשמר, לא בַּ־
            preN = p == 'ب' ? "בִּ" : p == 'ل' ? "לַ" : "כַּ";
            body = clean.substring(1);
        }
        if (!body.startsWith("روح")) return null;
        String suf = body.substring(3);
        // כינוי, סיומת רגילה, סיומת מנוקדת על
        // החי״ת של הגזע (רוח/רוּח בלי
        // תנועה: רוּחִי, רוּחַךְ, רוּחְהָא,
        // רוּחְנָא); ني/ת/وا אינם כינוי
        // כאן, ואין סיומת ריקה (روح חשופה
        // ו־يروح פועל נשמרים)
        String[][] pron = {
            {"هما", "הומא", "ְהוּמָא"},
            {"كما", "כומא", "ְכוּמָא"},
            {"ها", "הא", "ְהָא"}, {"هم", "הום", "ְהוּם"},
            {"هن", "הון", "ְהוּן"}, {"نا", "נא", "ְנָא"},
            {"كم", "כום", "ְכּוּם"}, {"كن", "כון", "ְכוּן"},
            {"كوا", "כו", "ְכוּ"}, {"كو", "כו", "ְכוּ"},
            {"كي", "כי", "ִכִי"}, {"كی", "כי", "ִכִי"},
            {"كי", "כי", "ִכִי"},
            {"ك", "ך", "ַךְ"},
            {"هو", "ו", "וּ"}, {"ه", "ו", "וּ"},
            {"و", "ו", "וּ"},
            {"ي", "י", "ִי"}, {"ى", "י", "ִי"},
            {"چ", "צ׳", "ִצ׳"}, {"ج", "צ׳", "ִצ׳"}};
        for (String[] pr : pron) {
            if (!suf.equals(pr[0])) continue;
            return new String[]{preP + "רוח" + pr[1],
                preN + "רוּח" + pr[2]};
        }
        return null;
    }

    private static String ruhNikud(String arClean,
            String arRaw) {
        // תנוין אינו נכנס: روحٌ רוחון נשמר
        // בשלד; ומנוקד שאינו ruh (רי״ש
        // בפתח/חיריק/שדה/סוכון: رَوَحُكَ/
        // رَوْحك, או ו״ו בפתח/חיריק/דמה/
        // שדה: رُوَّحُكَ, או חי״ת בשדה)
        // אינו נדרס לנפש, נשמר כמקודם;
        // מנוקד־יחס (رُوحُكَ/رُوحُهَا/
        // رُوحُنَا, רי״ש בדמה) נשמר ומתיישר
        // לגזע. הבדיקה על אותיות הגזע
        // בלבד, לא על תחילית ב/ל/כ:
        // بِرُوحِكَ מתיישר בִּרוּחַךְ.
        if (arRaw != null && (arRaw.contains("\u064b")
                || arRaw.contains("\u064c")
                || arRaw.contains("\u064d"))) return null;
        String[] f = ruhForms(arClean);
        if (f == null) return null;
        if (arRaw != null) {
            int stem = arClean.indexOf("روح");
            java.util.List<String> marks =
                    new java.util.ArrayList<>();
            for (int i = 0; i < arRaw.length(); i++) {
                char c = arRaw.charAt(i);
                if (isMark(c)) {
                    if (!marks.isEmpty()) {
                        int last = marks.size() - 1;
                        marks.set(last, marks.get(last) + c);
                    }
                } else {
                    marks.add("");
                }
            }
            if (stem >= 0 && marks.size() > stem + 2) {
                String ra = marks.get(stem);
                String waw = marks.get(stem + 1);
                String ha = marks.get(stem + 2);
                if (ra.contains("\u064e")
                        || ra.contains("\u0650")
                        || ra.contains("\u0651")
                        || ra.contains("\u0652")
                        || waw.contains("\u064e")
                        || waw.contains("\u0650")
                        || waw.contains("\u064f")
                        || waw.contains("\u0651")
                        || ha.contains("\u0651")) return null;
            }
        }
        return f[1];
    }

    /** 56.2-translit: ניקוד גזע־תנוין ـا + כינוי כפי
     *  ששרים, בלי נ מדומה ובלי פתח מדומה בסיומת:
     *  عيناه עִינָאה (לא עִינַנָה), عيناها עִינָאהָא
     *  (לא עִינָאהַא), ليلاي לַיְלָאי (לא לַיַאלְלָהִי
     *  של يا الله), قلباهم קַלְבָּאהוּם, لقاءاه
     *  לַקָאאה, بعيناه בִּעִינָאה. ניקוד הגזע נלקח
     *  מצורת התנוין (עינן עִינַן) וה־ַן הסופית נעשית
     *  ָא ארוכה לפני הכינוי. מעא־ נשמר כמקודם
     *  (מַעָאך), והוואהו/ג׳פאהו/רדאה אינם גזע־תנוין. */
    private static String tanwinPronounNikud(String arClean) {
        if (arClean == null || arClean.length() < 4) return null;
        String[][] pron = {{"هما", "הוּמָא"}, {"كما", "כוּמָא"},
            {"ها", "הָא"}, {"هم", "הוּם"}, {"هن", "הוּן"},
            {"نا", "נָא"}, {"ني", "נִי"}, {"كم", "כוּם"},
            {"كن", "כוּן"}, {"كو", "כוּ"}, {"كي", "כִי"},
            // ك יחיד נשמר כמקודם: עינاك עֵינָאךְ
            {"ي", "י"}, {"ه", "ה"}};
        for (String[] pr : pron) {
            if (!arClean.endsWith(pr[0])) continue;
            String stem = arClean.substring(0,
                    arClean.length() - pr[0].length());
            // 58.4: فوراها היא פ+ורاها פַוַרָאהָא,
            // לא גזע־תנוין فورا (פורן) + ها
            if (stem.length() < 3 || !stem.endsWith("ا")
                    || stem.equals("معا")
                    || stem.equals("فورا")) continue;
            String hit = dictLookup(stem);
            if (hit == null || !hit.endsWith("ן")) continue;
            String stemNikud = nikudLookup(hit);
            if (stemNikud == null) stemNikud = nikudWord(hit);
            if (stemNikud == null) stemNikud = composeNikud(hit);
            if (stemNikud == null || !stemNikud.endsWith("ן")) {
                continue;
            }
            // ַן וגם ַּן (פתח+דגש: קַלְבַּן/חוּבַּן/
            // סִרַּן) נעשים ָא/ָּא ארוכה לפני הכינוי
            String base = stemNikud.endsWith("\u05B7\u05BCן")
                    ? stemNikud.substring(0,
                            stemNikud.length() - 3)
                            + "\u05B8\u05BCא"
                    : stemNikud.endsWith("\u05B7ן")
                    ? stemNikud.substring(0,
                            stemNikud.length() - 2) + "\u05B8א"
                    : stemNikud.substring(0,
                            stemNikud.length() - 1) + "א";
            // אם־קריאה כפולה בשדה מול כתיב כפול:
            // أولاه אַוַּלָאה -> אַוְוַלָאה כמו אוולאה
            return (base + pr[1]).replaceAll(
                    "([וי])([\\u05B0-\\u05BD])\\u05BC",
                    "$1\u05B0$1$2");
        }
        if (arClean.length() > 4
                && "وفبلك".indexOf(arClean.charAt(0)) >= 0) {
            String inner = tanwinPronounNikud(
                    arClean.substring(1));
            if (inner != null) {
                String pre = arClean.charAt(0) == 'و' ? "וַ"
                        : arClean.charAt(0) == 'ف' ? "פַ"
                        : arClean.charAt(0) == 'ب' ? "בִּ"
                        : arClean.charAt(0) == 'ل' ? "לִ" : "כַּ";
                return pre + inner;
            }
        }
        return null;
    }

    /** 56.1-translit: إنّ ואחיותיה עם כינוי, ניקוד לפי
     *  הערבית כי אותו שלד עברי הוא גם מילה אחרת:
     *  كأنه/كانه כאנו כַּאִנּוּ, לא كانوا כָּאנוּ;
     *  كأن כאן כַּאן, לא كان כָּאן; إنما אינמא אִנַּמָא,
     *  לא أينما איינמא אַיְנַמָא; أنه/انه אנו אַנּוּ,
     *  לא أنو אַנוּ. תחילית ו/פ נדבקת: וכאנך וַכַּאִנַּךְ,
     *  פלעלך פַלַעַלַּךְ. בלי שווא/דגש/פתח מדומה. */
    private static String innaSistersNikud(String arClean) {
        if (arClean == null || arClean.isEmpty()) return null;
        if (arClean.length() > 2
                && (arClean.charAt(0) == 'و'
                    || arClean.charAt(0) == 'ف')) {
            String inner = innaSistersNikud(arClean.substring(1));
            if (inner != null) {
                return (arClean.charAt(0) == 'و' ? "וַ" : "פַ")
                        + inner;
            }
        }
        switch (arClean) {
            case "إني": case "أني": case "اني":
                return "אִנִּי";
            case "إنك": return "אִנַּךְ";
            case "إنكي": return "אִנִּיכִי";
            case "إنه": return "אִנּוּ";
            case "إنها": return "אִנַּהָא";
            case "إننا": return "אִנַּנָא";
            case "إنكم": return "אִנַּכּוּם";
            case "إنهم": return "אִנַּהוּם";
            case "إنكن": return "אִנַּכּוּן";
            case "إنهن": return "אִנַּהוּן";
            case "إنني": return "אִנַּנִי";
            case "إنما": return "אִנַּמָא";
            case "أنك": case "انك": return "אַנַּךְ";
            case "أنكي": case "انكي": return "אַנִּיכִי";
            case "أنه": case "انه": return "אַנּוּ";
            case "أنها": case "انها": return "אַנַּהָא";
            case "أننا": case "اننا": return "אַנַּנָא";
            case "أنكم": case "انكم": return "אַנַּכּוּם";
            case "أنهم": case "انهم": return "אַנַּהוּם";
            case "أنكن": case "انكن": return "אַנַּכּוּן";
            case "أنهن": case "انهن": return "אַנַּהוּן";
            case "أنني": case "انني": return "אַנַּנִי";
            case "أنما": case "انما": return "אַנַּמָא";
            case "كأن": return "כַּאן";
            case "كأني": case "كاني": return "כַּאִנִּי";
            case "كأنك": case "كانك": return "כַּאִנַּךְ";
            case "كأنكي": case "كانكي": return "כַּאִנִּיכִי";
            case "كأنه": case "كانه": return "כַּאִנּוּ";
            case "كأنها": case "كانها": return "כַּאִנַּהָא";
            case "كأننا": case "كاننا": return "כַּאִנַּנָא";
            case "كأنكم": case "كانكم": return "כַּאִנַּכּוּם";
            case "كأنهم": case "كانهم": return "כַּאִנַּהוּם";
            case "كأنكن": case "كانكن": return "כַּאִנַּכּוּן";
            case "كأنهن": case "كانهن": return "כַּאִנַּהוּן";
            case "كأنني": case "كانني": return "כַּאִנַּנִי";
            case "كأنما": case "كانما": return "כַּאִנַּמָא";
            case "لأني": case "لاني": return "לַאִנִּי";
            case "لأنك": case "لانك": return "לַאִנַּךְ";
            case "لأنكي": case "لانكي": return "לַאִנִּיכִי";
            case "لأنه": case "لانه": return "לַאִנּוּ";
            case "لأنها": case "لانها": return "לַאִנַּהָא";
            case "لأننا": case "لاننا": return "לַאִנַּנָא";
            case "لأنكم": case "لانكم": return "לַאִנַּכּוּם";
            case "لأنهم": case "لانهم": return "לַאִנַּהוּם";
            case "لأنكن": case "لانكن": return "לַאִנַּכּוּן";
            case "لأنهن": case "لانهن": return "לַאִנַּהוּן";
            case "لأنني": case "لانني": return "לַאִנַּנִי";
            case "لأنما": case "لانما": return "לַאִנַּמָא";
            case "لكني": case "لكنني": return "לָאכִנִּי";
            case "لكنك": return "לָאכִנַּךְ";
            case "لكنكي": return "לָאכִנִּיכִי";
            case "لكنه": return "לָאכִנּוּ";
            case "لكنها": return "לָאכִנַּהָא";
            case "لكننا": return "לָאכִנַּנָא";
            case "لكنكم": return "לָאכִנַּכּוּם";
            case "لكنهم": return "לָאכִנַּהוּם";
            case "لكنكن": return "לָאכִנַּכּוּן";
            case "لكنهن": return "לָאכִנַּהוּן";
            case "لكنما": return "לָאכִנַּמָא";
            case "ليتك": return "לֵיתַךְ";
            case "ليتكي": return "לֵיתִיכִי";
            case "ليته": return "לֵיתוּ";
            case "ليتها": return "לֵיתְהָא";
            case "ليتنا": return "לֵיתְנָא";
            case "ليتكم": return "לֵיתְכּוּם";
            case "ليتهم": return "לֵיתְהוּם";
            case "ليتكن": return "לֵיתְכּוּן";
            case "ليتهن": return "לֵיתְהוּן";
            case "ليتما": return "לֵיתַמָא";
            case "لعل": return "לַעַל";
            case "لعلي": return "לַעַלִּי";
            case "لعلك": return "לַעַלַּךְ";
            case "لعلكي": return "לַעַלִּיכִי";
            case "لعله": return "לַעַלּוּ";
            case "لعلها": return "לַעַלַּהָא";
            case "لعلنا": return "לַעַלַּנָא";
            case "لعلكم": return "לַעַלַּכּוּם";
            case "لعلهم": return "לַעַלַּהוּם";
            case "لعلكن": return "לַעַלַּכּוּן";
            case "لعلهن": return "לַעַלַּהוּן";
            case "لعلني": return "לַעַלַּנִי";
            case "لعلما": return "לַעַלַּמָא";
            case "أينما": case "اينما": return "אַיְנַמָא";
            default: return null;
        }
    }

    /** תעתיק עברי מנוקד כפי ששרים; שומר ض=ד ו־ظ=ז מהתעתיק הרגיל. */
    static String hebrewWithNikud(String hebrew, String arabic,
                                   boolean egyptianJeem) {
        // מנקדים עם ג׳ (ערכי המילון) וממירים לג מצרי רק בסוף
        String out = hebrewWithNikud(hebrew, arabic);
        return egyptianJeem ? egyptianJeem(out) : out;
    }
    static String hebrewWithNikud(String hebrew, String arabic) {
        String plain = hebrew == null || hebrew.trim().isEmpty()
                ? arabicToHebrew(arabic == null ? "" : arabic)
                : stripNikud(hebrew);
        if (plain.trim().isEmpty()) return plain;
        String[] parts = plain.split("(?<=\\s)|(?=\\s)");
        String[] arWords = arabic == null ? new String[0]
                : arabic.trim().split("\\s+");
        String[] heWords = plain.trim().split("\\s+");
        boolean align = arWords.length == heWords.length
                && hasHarakat(arabic);
        StringBuilder b = new StringBuilder();
        int wi = 0;
        for (String part : parts) {
            if (part.trim().isEmpty()) { b.append(part); continue; }
            String exact = nikudLookup(stripNikud(part.trim()));
            String done = null;
            String composed = composeNikud(stripNikud(part.trim()));
            if (align && wi < arWords.length
                    && harakatCoverage(arWords[wi]) >= 0.75) {
                String voc = vocalizedArabicWordToNikud(arWords[wi]);
                String plainCore = stripNikud(part.trim());
                boolean taMismatch = (plainCore.endsWith("ה")
                        && skeleton(voc == null ? "" : voc).endsWith("ת"))
                        || (plainCore.endsWith("ת")
                        && skeleton(voc == null ? "" : voc).endsWith("ה"));
                if (voc != null && !taMismatch
                        && skeletonSimilarity(voc, part) >= 0.7
                        && skeleton(voc).startsWith(skeleton(part).substring(0,1)))
                    done = voc;
            }
            // ניקוד אצור כפי ששרים גובר על חראכאת ספרותיות:
            // חוּבַּך (לא חוּבֻּך), חִכַאיִת גרמי (לא חִכַאיַת).
            boolean vocDiffSkeleton = done != null
                    && !skeleton(done).equals(skeleton(part));
            if (!vocDiffSkeleton) {
                // 56.0: אותה הרכבה כוזבת של فاعل/مفاعל
                // לא עוקפת את החיריק גם מכאן (עאדל/מחאדר).
                if (faailComposedOk(stripNikud(part.trim()),
                        composed)) done = composed;
                if (exact != null) done = exact;
            }
            // אותו שלד עברי, הגייה שונה לפי הערבית: أسماء/السماء
            if (wi < arWords.length) {
                String arClean = stripMarks(arWords[wi]);
                if (arClean.equals("كلمة") || arClean.equals("كلمه")) {
                    // כלמת סמיכות־שם, לא כַּלַמְת עבר
                    done = stripNikud(part.trim()).endsWith("ה")
                            ? "כִּלְמָה" : "כִּלְמַת";
                } else if (arClean.equals("فرحت")
                        || arClean.equals("وفرحت")) {
                    // פועל עבר, לא فرحة שם בסמיכות
                    done = arClean.startsWith("و")
                            ? "וַפַרַחְת" : "פַרַחְת";
                } else if (arClean.equals("فرحة")
                        || arClean.equals("فرحه")) {
                    done = "פַרְחַת";
                } else if (arClean.equals("اسمك")) {
                    done = "אִסְמַךְ"; // שמך, לא السمك הדגים
                } else if (arClean.equals("أسماء") || arClean.equals("اسماء")) {
                    done = "אַסְמָא";
                } else if (arClean.equals("هون")
                        || arClean.equals("وهون")) {
                    done = arClean.startsWith("و") ? "וַהוֹן" : "הוֹן";
                } else if (arClean.equals("السماء")) {
                    done = "אַסַּמָא";
                } else if (arClean.equals("الدم")) {
                    // אותו שלד כמו آدم אָדַם, הגייה אחרת
                    done = "אַדַּם";
                } else if (arClean.equals("الزمان")) {
                    // אותו שלד כמו أزمان אַזְמָאן, הגייה אחרת
                    done = "אַזַּמָאן";
                } else if (arClean.equals("النهار")) {
                    done = "אַנַּהָאר";
                } else if (arClean.equals("والنهار")) {
                    done = "וַנַּהָאר";
                } else if (arClean.equals("بالنهار")) {
                    done = "בִּנַּהָאר";
                } else if (arClean.equals("هو") || arClean.equals("وهو")
                        || arClean.equals("فهو")) {
                    // הוא כינוי, לא הווא של هوى/هواء
                    done = arClean.equals("هو") ? "הוּוָה"
                            : (arClean.charAt(0) == 'و'
                                    ? "וַהוּוָה" : "פַהוּוָה");
                } else if (!arWords[wi].contains("\u064b")
                        && !arWords[wi].contains("\u064c")
                        && !arWords[wi].contains("\u064d")
                        && (arClean.equals("هوى") || arClean.equals("هواء")
                        || arClean.equals("وهوى") || arClean.equals("وهواء")
                        || arClean.equals("فهوى")
                        || arClean.equals("فهواء"))) {
                    done = arClean.startsWith("و") ? "וַהַוָא"
                            : arClean.startsWith("ف") ? "פַהַוָא"
                            : "הַוָא";
                } else if (arClean.equals("بها") || arClean.equals("وبها")
                        || arClean.equals("فبها")) {
                    // 50.8: بها בִּהָא, לא בהא של بهاء בַּהָא
                    done = arClean.equals("بها") ? "בִּהָא"
                            : (arClean.charAt(0) == 'و'
                                    ? "וּבִהָא" : "פַבִּהָא");
                } else if (arClean.equals("بهاء") || arClean.equals("وبهاء")
                        || arClean.equals("فبهاء")) {
                    done = arClean.equals("بهاء") ? "בַּהָא"
                            : (arClean.charAt(0) == 'و'
                                    ? "וַבַּהָא" : "פַבַּהָא");
                } else if (arClean.equals("بديعة")
                        || arClean.equals("وبديعة")
                        || arClean.equals("فبديعة")) {
                    // 50.8: بديعة שם בַּדִיעָה, לא بالضيعة בִּדַּיְעָה
                    done = arClean.equals("بديعة") ? "בַּדִיעָה"
                            : (arClean.charAt(0) == 'و'
                                    ? "וּבַדִיעָה" : "פַבַּדִיעָה");
                } else if (arClean.equals("بالضيعة")
                        || arClean.equals("وبالضيعة")
                        || arClean.equals("فبالضيعة")) {
                    done = arClean.equals("بالضيعة") ? "בִּדַּיְעָה"
                            : (arClean.charAt(0) == 'و'
                                    ? "וּבִדַּיְעָה" : "פַבִּדַּיְעָה");
                } else if ((" بلاك بلاها بلانا بلاهم بلاكو بلاكي ")
                        .contains(" " + arClean + " ")
                        || (arClean.length() > 4
                            && (arClean.charAt(0) == 'و'
                                || arClean.charAt(0) == 'ف')
                            && (" بلاك بلاها بلانا بلاهم بلاكو بلاكي ")
                                .contains(" " + arClean.substring(1)
                                        + " "))) {
                    // 53.0: بلاك בַּלָאךְ (בלעדיך), לא בִּלָא של بلا
                    String balakBase = arClean.startsWith("بلا")
                            ? arClean : arClean.substring(1);
                    String balak = balakBase.equals("بلاها")
                            ? "בַּלָאהָא"
                            : balakBase.equals("بلانا") ? "בַּלָאנָא"
                            : balakBase.equals("بلاهم") ? "בַּלָאהוּם"
                            : balakBase.equals("بلاكو") ? "בַּלָאכוּ"
                            : balakBase.equals("بلاكي") ? "בַּלָאכִי"
                            : "בַּלָאךְ";
                    done = arClean.startsWith("و") ? "וַ" + balak
                            : arClean.startsWith("ف") ? "פַ" + balak
                            : balak;
                } else if (arClean.equals("آية")
                        || arClean.equals("وآية")
                        || arClean.equals("فآية")) {
                    // 53.0: آية אָיָה (שם/אות), לא אֵיה של ايه
                    boolean ayaConstruct = stripNikud(
                            part.trim()).endsWith("ת");
                    done = arClean.equals("آية")
                            ? (ayaConstruct ? "אָיַת" : "אָיָה")
                            : arClean.charAt(0) == 'ו'
                                    ? (ayaConstruct
                                            ? "וַאָיַת" : "וַאָיָה")
                                    : (ayaConstruct
                                            ? "פַאָיַת" : "פַאָיָה");
                } else if (arWords[wi].contains("و\u0651")
                        && siwaNikud(arClean) != null) {
                    // 56.9: سوّى (עשה, sawwā) בדגש אמיתי
                    // על ה־ו, לא סִיוָא של سوى (מלבד):
                    // سوّى סַוָּא, سوّاك סַוָּאךְ
                    done = siwaNikud(arClean)
                            .replace("סִיוָא", "סַוָּא")
                            .replace("סַוָא", "סַוָּא");
                } else {
                    // אותו שלד, הגייה שונה לפי הערבית, בלי
                    // דגש־שמש מדומה על מדבר־א/ריבוי שבור:
                    // أنور אַנַוִּר (לא النور אַנּוּר),
                    // أطير אַטִיר (לא الطير אַטֵּיר),
                    // أضحك אַדְחַק (לא الضحك אַדַּחְק),
                    // أصبح אַצְבַּח (לא الصبح אַצַּבְח),
                    // أطيار אַטְיָאר, أدوار אַדְוָאר,
                    // أسامة אַסָאמָה (לא אַסָּאמָה).
                    // 56.1-translit: إنّ ואחיותיה עם כינוי
                    String arNikud = innaSistersNikud(arClean);
                    // 56.2-translit: גזע־תנוין ـا + כינוי,
                    // בלי נ/פתח מדומה (עִינָאהָא, לַיְלָאי)
                    if (arNikud == null) {
                        arNikud = tanwinPronounNikud(arClean);
                    }
                    // 56.3-translit: ضي/ضو עם כינוי/תחילית,
                    // דַיְּיַךְ/דַוְּוַךְ/אַדַּיּ בלי י/ו
                    // מדומה; הכתיב הרגיל מכפיל (אדיי/דיינא)
                    // והניקוד לא, כמו שווי שְׁוַי, ולכן
                    // כאן הערבית המדויקת גוברת על השלד.
                    boolean dayyNik = false;
                    if (arNikud == null) {
                        arNikud = dayyNikud(arClean);
                        dayyNik = arNikud != null;
                    }
                    // 56.5-translit: כינוי־שייכות דיאלקטי
                    // بتاع/تبع/ديال/مالت + כינוי/תחילית,
                    // בִּתָאעַךְ/תַּבַעִי/דְיָאלוּ/מָאלְתִי
                    // בלי שווא/דגש/פתח מדומה
                    if (arNikud == null) {
                        arNikud = possessiveNikud(arClean);
                    }
                    // 61.3: روح + כינוי כפי ששרים,
                    // רוּחִכִי/רוּחְהָא/בִּרוּחוּ
                    // בלי שווא/פתח/דגש מדומה;
                    // הערבית המדויקת גוברת על
                    // השלד (روحهו רוחו, روح חשופה
                    // ו־الروح ו־يروح פועל נשמרים;
                    // תנוין ומנוקד־אחר رَوَحُكَ
                    // חסומים, ומנוקד־יחס
                    // رُوحُكَ מתיישר). לפני alone
                    // כדי ש־بروحهو/بروحكوا/
                    // بروحكی/بروحچ ו־بروحكم
                    // בִּרוּחְכּוּם יתוקנו, ומנוקד־
                    // אחר של بروح לא יידרס שם.
                    boolean ruhBlocked = false;
                    if (arNikud == null) {
                        arNikud = ruhNikud(arClean,
                                arWords[wi]);
                        ruhBlocked = arNikud == null
                                && ruhForms(arClean) != null;
                    }
                    // 56.6-translit: "לבד + כינוי" בכל
                    // הדיאלקטים, לְוַחְדִי/בְּוַחְדִי/
                    // וַחְדִי/לַחָאלַךְ/בִּרוּחִי בלי
                    // פתח/דגש מדומה
                    if (arNikud == null && !ruhBlocked) {
                        arNikud = aloneNikud(arClean);
                    }
                    // ضلّ/ظلّ לבנטיני כפי ששרים:
                    // דַלֵּית/דַלִּית/בִּידַלּ/בַזַלּ,
                    // דגש אמיתי רק על הלמ״ד המוכפלת;
                    // כתיב דלת נשמר והניקוד דַלִּית,
                    // לכן הערבית המדויקת גוברת על השלד
                    boolean stayNik = false;
                    if (arNikud == null) {
                        arNikud = stayNikud(arClean);
                        stayNik = arNikud != null;
                    }
                    // 56.8-translit: زي/إزي + כינוי כפי
                    // ששרים, זַיּוּ/זַיּוּהוּם/אִיזַיָּהָא
                    // בלי חיריק/דגש־שמש מדומה; הכתיב
                    // הרגיל מכפיל י (זייהום) והניקוד לא,
                    // ולכן הערבית המדויקת גוברת על השלד
                    boolean zayyNik = false;
                    if (arNikud == null) {
                        arNikud = zayyNikud(arClean);
                        zayyNik = arNikud != null;
                    }
                    // 56.9-translit: سوى + כינוי כפי ששרים,
                    // סִיוָאךְ/סִיוָאיָא/סִיוָאהָא, ו־sوا
                    // יחד סַוָא; הכתיב הרגיל של יחד מכפיל
                    // ו (סווא) והניקוד לא, ולכן הערבית
                    // המדויקת גוברת על השלד
                    boolean siwaNik = false;
                    if (arNikud == null) {
                        arNikud = siwaNikud(arClean);
                        siwaNik = arNikud != null;
                    }
                    // يا ريت/ياريت + כינוי כפי ששרים,
                    // יָארֵיתְנָא/רֵיתְנִי/וַיָארֵית בלי
                    // חיריק/דגש מדומה; הכתיב הרגיל הישן
                    // (יאריתינא/ריתינא) שלדו שונה, ולכן
                    // הערבית המדויקת גוברת על השלד
                    boolean reetNik = false;
                    if (arNikud == null) {
                        arNikud = reetNikud(arClean);
                        reetNik = arNikud != null;
                    }
                    // علشان/عشان/مشان + כינוי כפי ששרים,
                    // עַלְשָׁאנְהָא/וַעַלְשָׁאנַךְ בלי פתח/
                    // חיריק מדומה; הערבית המדויקת גוברת
                    // על השלד (علشانى עלשאני, לא עלשאנא)
                    boolean ashanNik = false;
                    if (arNikud == null) {
                        arNikud = ashanNikud(arClean);
                        ashanNik = arNikud != null;
                    }
                    // نفس + כינוי כפי ששרים,
                    // נַפְסְהָא/נַפְסִכִי/בִּנַפְסִי בלי
                    // פתח/שווא/דגש מדומה; הערבית המדויקת
                    // גוברת על השלד (نفسى נפסי, نفسچ נפסצ׳)
                    boolean nafsNik = false;
                    if (arNikud == null) {
                        arNikud = nafsNikud(arClean);
                        nafsNik = arNikud != null;
                    }
                    // عمر + כינוי כפי ששרים,
                    // עוּמְרִיכִי/עוּמְרְכּוּן/בִּעוּמְרִי
                    // בלי פתח/שווא/דגש מדומה; הערבית
                    // המדויקת גוברת על השלד (عمرى עומרי,
                    // عمرچ עומרצ׳, عمركي ما עומריכי מא)
                    boolean umrNik = false;
                    if (arNikud == null) {
                        arNikud = umrNikud(arClean);
                        umrNik = arNikud != null;
                    }
                    // 57.4: مع + כינוי כפי ששרים,
                    // מַעַךְ/מַעַנָא/מַעָאךְ/פַמַעִי בלי
                    // שווא/דגש/פתח מדומה; הערבית המדויקת
                    // גוברת על השלד (معنا מענא מול معنى
                    // מענא מַעְנָא, معانا מעאנא מַעָאנָא)
                    boolean maaNik = false;
                    if (arNikud == null) {
                        arNikud = maaNikud(arClean);
                        maaNik = arNikud != null;
                    }
                    // 57.5: غير + כינוי כפי ששרים,
                    // עֵ׳ירִי/עֵ׳ירוּ/עֵ׳ירְהָא בלי חיריק/
                    // פתח מדומה; הערבית המדויקת גוברת
                    // על השלד (غيره ע׳ירו מול غيرة ע׳ירה)
                    boolean ghayrNik = false;
                    if (arNikud == null) {
                        arNikud = ghayrNikud(arClean);
                        ghayrNik = arNikud != null;
                    }
                    // בין/בינאת + כינוי כפי ששרים,
                    // בֵּינִי/בֵּינַךְ/בֵּינָאתְנָא בלי
                    // חיריק/פתח מדומה; הערבית המדויקת
                    // גוברת על השלד (بينهو בינו מול
                    // بينا בִּינָא, بينى ביני)
                    boolean baynNik = false;
                    if (arNikud == null) {
                        arNikud = baynNikud(arClean);
                        baynNik = arNikud != null;
                    }
                    // دون/بدون + כינוי כפי ששרים,
                    // דוּנַךְ/דוּנְהָא/בִּדוּנִי בלי פתח/
                    // שווא מדומה; הערבית המדויקת גוברת
                    // על השלד (بدوني בידוני, دونى דוני)
                    boolean dunNik = false;
                    if (arNikud == null) {
                        arNikud = dunNikud(arClean);
                        dunNik = arNikud != null;
                    }
                    // 57.8: قدام + כינוי כפי ששרים,
                    // קוּדָּאמִכִי/קוּדָּאמְנָא/
                    // וַקוּדָּאמַךְ בלי פתח/חיריק
                    // מדומה; הערבית המדויקת גוברת על
                    // השלד (قدامكي קודאמכי, قدامو
                    // קודאמו, قدامى קדאמא נשמר)
                    boolean quddamNik = false;
                    if (arNikud == null) {
                        arNikud = quddamNikud(arClean);
                        quddamNik = arNikud != null;
                    }
                    // 57.9: عند + כינוי כפי ששרים,
                    // עִנְדִכִי/עִנְדְנָא/וַעִנְדַךְ
                    // בלי פתח/שווא/דגש מדומה; הערבית
                    // המדויקת גוברת על השלד (عندي
                    // עינדי, عندهو עינדו, عندما ענדמא
                    // נשמר)
                    boolean indNik = false;
                    if (arNikud == null) {
                        arNikud = indNikud(arClean);
                        indNik = arNikud != null;
                    }
                    // تحت + כינוי כפי ששרים,
                    // תַּחְתִּכִי/תַּחְתְּנָא/
                    // וַתַחְתַּךְ בלי שווא/פתח/דגש
                    // מדומה; הערבית המדויקת גוברת
                    // על השלד (تحتنا תחתנא, تحتهו
                    // תחתו, فتحت פועל נשמר)
                    boolean tahtNik = false;
                    if (arNikud == null) {
                        arNikud = tahtNikud(arClean);
                        tahtNik = arNikud != null;
                    }
                    // فوق + כינוי כפי ששרים,
                    // פוּקִכִי/פוּקְנָא/וַפוּקַךְ
                    // בלי שווא/פתח/חולם מדומה;
                    // הערבית המדויקת גוברת על השלד
                    // (فوقى פוקי, فوقهو פוקו,
                    // تفوق תפוק נשמר)
                    boolean fawqNik = false;
                    if (arNikud == null) {
                        arNikud = fawqNikud(arClean);
                        fawqNik = arNikud != null;
                    }
                    // 58.2: جنب + כינוי כפי ששרים,
                    // גַ׳נְבִּכִי/גַ׳נְבְּהָא/וַגַ׳נְבַּךְ
                    // בלי שווא/פתח/דגש־גימ״ל מדומה;
                    // הערבית המדויקת גוברת על השלד
                    // (جنبهו ג׳נבו, الجنوب אלג׳נוב
                    // נשמר)
                    boolean janbNik = false;
                    if (arNikud == null) {
                        arNikud = janbNikud(arClean);
                        janbNik = arNikud != null;
                    }
                    // 58.3: ضد + כינוי כפי ששרים,
                    // דִדִּכִי/דִדַּהָא/וַדִדַּךְ בלי
                    // שווא/פתח/דגש מדומה; הערבית
                    // המדויקת גוברת על השלד (ضدهו
                    // דידו, الضد אדד נשמר)
                    boolean diddNik = false;
                    if (arNikud == null) {
                        arNikud = diddNikud(arClean);
                        diddNik = arNikud != null;
                    }
                    // 58.4: ورا + כינוי כפי ששרים,
                    // וַרָאהָא/וַרָאנָא/וַלַוַרָאךְ
                    // בלי פתח/שווא/דגש מדומה; הערבית
                    // המדויקת גוברת על השלד (وراها
                    // וראהא, فورا פורן נשמר)
                    boolean waraNik = false;
                    if (arNikud == null) {
                        arNikud = waraNikud(arClean);
                        waraNik = arNikud != null;
                    }
                    // 58.5: قبل + כינוי כפי ששרים,
                    // קַבְלִכִי/קַבְלְהָא/וַלַקַבְלַךְ
                    // בלי שווא/פתח/חיריק/דגש מדומה;
                    // הערבית המדויקת גוברת על השלד
                    // (قبلى קבלי, قبلهו קבלו, قبلة
                    // קובלה נשמר)
                    boolean qablNik = false;
                    if (arNikud == null) {
                        arNikud = qablNikud(arClean);
                        qablNik = arNikud != null;
                    }
                    // 58.6: بعد + כינוי כפי ששרים,
                    // בַּעְדִכִי/בַּעְדְהָא/וַלַבַעְדַךְ
                    // בלי שווא/פתח/חיריק/דגש מדומה;
                    // הערבית המדויקת גוברת על השלד
                    // (بعدى בעדי, بعدهו בעדו, بعدين
                    // בעדין נשמר)
                    boolean baadNik = false;
                    if (arNikud == null) {
                        arNikud = baadNikud(arClean);
                        baadNik = arNikud != null;
                    }
                    // 58.7: حول/حوالي + כינוי כפי ששרים,
                    // חַוְלִכִי/חַוָאלֵיהָא/וַלַחַוְלַךְ
                    // בלי שווא/פתח/חיריק/דגש מדומה;
                    // הערבית המדויקת גוברת על השלד
                    // (حولى חולי, حولهو חולו, حولين
                    // חולין נשמר)
                    boolean hawlNik = false;
                    if (arNikud == null) {
                        arNikud = hawlNikud(arClean);
                        hawlNik = arNikud != null;
                    }
                    // 58.8: خلف + כינוי כפי ששרים,
                    // חַ׳לְפִכִי/חַ׳לְפְהָא/וַלַחַ׳לְפַךְ
                    // בלי שווא/פתח/חיריק/דגש מדומה;
                    // הערבית המדויקת גוברת על השלד
                    // (خلفى ח׳לפי, خلفهו ח׳לפו, خلفية
                    // ח׳לפיה נשמר)
                    boolean khalfNik = false;
                    if (arNikud == null) {
                        arNikud = khalfNikud(arClean);
                        khalfNik = arNikud != null;
                    }
                    // 58.9: أمام + כינוי כפי ששרים,
                    // אַמָאמִכִי/אַמָאמְהָא/וַלַאַמָאמַךְ
                    // בלי שווא/פתח/חיריק/דגש מדומה;
                    // הערבית המדויקת גוברת על השלד
                    // (أمامى אמאמי, أمامهו אמאמו, إمام
                    // אימאם נשמר; תנוין ומנוקד־אחר
                    // أُمَامَكَ חסומים ב־amamNikud —
                    // أمامٌ אמאמון נשמר, ומנוקד־יחס
                    // أَمَامَكَ מתיישר)
                    boolean amamNik = false;
                    if (arNikud == null) {
                        arNikud = amamNikud(arClean,
                                arWords[wi]);
                        amamNik = arNikud != null;
                    }
                    // 59.0: وسط + כינוי כפי ששרים,
                    // וַסְטִכִי/וַסְטְהָא/וַלַוַסְטַךְ
                    // בלי שווא/פתח/חיריק/דגש מדומה;
                    // הערבית המדויקת גוברת על השלד
                    // (وسطى וסטי, وسطهو וסטו, وسيط
                    // וסיט נשמר)
                    boolean wastNik = false;
                    if (arNikud == null) {
                        arNikud = wastNikud(arClean);
                        wastNik = arNikud != null;
                    }
                    // 59.1: لدى + כינוי כפי ששרים,
                    // לַדַיִכִי/לַדַיהָא/וַלַלַדַיךְ
                    // בלי חיריק/צירה/שווא/דגש מדומה;
                    // הערבית המדויקת גוברת על השלד
                    // (لديّ לדַיّ, ولديّ ולדַיّ בשדה
                    // מפורשת, لديكش לדיכש נשמר)
                    boolean ladaNik = false;
                    if (arNikud == null) {
                        arNikud = ladaNikud(arClean,
                                arWords[wi]
                                    .contains("ي\u0651"));
                        ladaNik = arNikud != null;
                    }
                    // 59.2: تجاه + כינוי כפי ששרים,
                    // תִּגָ׳אהִכִי/תִּגָ׳אהְהָא/
                    // וַלַתִּגָ׳אהַךְ בלי פתח/שווא/
                    // דגש מדומה; הערבית המדויקת
                    // גוברת על השלד (تجاهى תג׳אהי,
                    // تجاههو תג׳אהו, اتجاه אתג׳אה
                    // נשמר)
                    boolean tijahNik = false;
                    if (arNikud == null) {
                        arNikud = tijahNikud(arClean);
                        tijahNik = arNikud != null;
                    }
                    // نحو + כינוי כפי ששרים,
                    // נַחְוּכִי/נַחְוּהָא/וַלַנַחְוּךְ
                    // בלי שווא/פתח/דגש מדומים;
                    // הערבית המדויקת גוברת על השלד
                    // (نحوهו נחוו, نحو חשופה/النحو
                    // ונחוי נשמרים; תנוין ומנוקד־אחר
                    // נُחْوَكَ חסומים — نحوٌ נחוון
                    // נשמר, ומנוקד־יחס نَحْوَكَ
                    // מתיישר)
                    boolean nahwNik = false;
                    if (arNikud == null) {
                        arNikud = nahwNikud(arClean,
                                arWords[wi]);
                        nahwNik = arNikud != null;
                    }
                    // حيال + כינוי כפי ששרים,
                    // חִיָאלִכִי/חִיָאלְהָא/
                    // וַלַחִיָאלַךְ בלי פתח/שווא/
                    // דגש מדומה; הערבית המדויקת
                    // גוברת על השלד (حيالى חיאלי,
                    // حيالهו חיאלו, حيال חשופה
                    // ו־الحيل/حيلة נשמרים)
                    boolean hiyalNik = false;
                    if (arNikud == null) {
                        arNikud = hiyalNikud(arClean);
                        hiyalNik = arNikud != null;
                    }
                    // 59.5: صوب + כינוי כפי ששרים,
                    // צַוְבִכִי/צַוְבְהָא/וַלַצַוְבַךְ
                    // בלי תנועת־ו/פתח/שווא/דגש
                    // מדומים; הערבית המדויקת גוברת
                    // על השלד (صوبهو צובו, الصوب
                    // אצוב ו־صواب/يصوب נשמרים)
                    boolean sawbNik = false;
                    if (arNikud == null) {
                        arNikud = sawbNikud(arClean);
                        sawbNik = arNikud != null;
                    }
                    // 59.6: قبال + כינוי כפי ששרים,
                    // קְבָּאלִכִי/קְבָּאלְהָא/
                    // וַלַקְבָּאלַךְ בלי פתח/שווא/
                    // דגש מדומה; הערבית המדויקת
                    // גוברת על השלד (قبالهو קבאלו,
                    // القبال אלקבאל ו־قابل/إقبال
                    // נשמרים)
                    boolean qibalNik = false;
                    if (arNikud == null) {
                        arNikud = qibalNikud(arClean);
                        qibalNik = arNikud != null;
                    }
                    // 59.7: شطر + כינוי כפי ששרים,
                    // שַׁטְרִכִי/שַׁטְרְהָא/
                    // וַלַשַׁטְרַךְ בלי פתח/שווא/
                    // דגש מדומה; הערבית המדויקת
                    // גוברת על השלד (شطرهו שטרו,
                    // الشطر אשטר ו־شاطر/شطرنج
                    // נשמרים)
                    boolean shatrNik = false;
                    if (arNikud == null) {
                        arNikud = shatrNikud(arClean);
                        shatrNik = arNikud != null;
                    }
                    // 59.8: إزاء + כינוי כפי ששרים,
                    // אִזָאכִי/אִזָאהָא/וַלַאִזָאךְ
                    // בלי פתח/שווא/דגש מדומה;
                    // הערבית המדויקת גוברת על השלד
                    // (إزائي איזאי, إزاءهو איזאו,
                    // أزياء אזיא נשמר; תנוין אינו
                    // נכנס — إزاءٌ איזאון נשמר)
                    boolean izaNik = false;
                    if (arNikud == null) {
                        arNikud = izaNikud(arClean,
                                arWords[wi].contains("\u064b")
                                || arWords[wi].contains("\u064c")
                                || arWords[wi].contains("\u064d"));
                        izaNik = arNikud != null;
                    }
                    // تلقاء + כינוי כפי ששרים,
                    // תִּלְקָאכִי/תִּלְקָאהָא/
                    // וַלַתִלְקָאךְ בלי פתח/שווא/
                    // דגש מדומה; הערבית המדויקת
                    // גוברת על השלד (تلقائي תלקאי,
                    // تلقاءهو תלקאו, تلقائية
                    // תלקאיה נשמר; תנוין אינו
                    // נכנס — تلقاءٌ תלקאון נשמר)
                    boolean tilqaNik = false;
                    if (arNikud == null) {
                        arNikud = tilqaNikud(arClean,
                                arWords[wi].contains("\u064b")
                                || arWords[wi].contains("\u064c")
                                || arWords[wi].contains("\u064d"));
                        tilqaNik = arNikud != null;
                    }
                    // لدن + כינוי כפי ששרים,
                    // לַדוּנִכִי/לַדוּנְהָא/
                    // וַלַלַדוּנַךְ בלי פתח/שווא/
                    // דגש מדומה; הערבית המדויקת
                    // גוברת על השלד (لدني לדוני,
                    // لدنهו לדונו, لدن חשופה
                    // ו־لديك נשמרים; תנוין אינו
                    // נכנס — لدنٌ לדנון נשמר)
                    boolean ladunNik = false;
                    if (arNikud == null) {
                        arNikud = ladunNikud(arClean,
                                arWords[wi].contains("\u064b")
                                || arWords[wi].contains("\u064c")
                                || arWords[wi].contains("\u064d"));
                        ladunNik = arNikud != null;
                    }
                    // قرب + כינוי כפי ששרים,
                    // קֻרְבִּכִי/קֻרְבְּהָא/
                    // וַלַקֻרְבַּךְ בלי פתח/צירה/
                    // שווא/דגש מדומה; הערבית המדויקת
                    // גוברת על השלד (قربهو קרבו,
                    // قرب חשופה ו־قريب נשמרים;
                    // תנוין ומנוקד־פועל قَرَّبَكَ
                    // חסומים — قربٌ קורבון נשמר)
                    boolean qurbNik = false;
                    if (arNikud == null) {
                        arNikud = qurbNikud(arClean,
                                arWords[wi].contains("\u064b")
                                || arWords[wi].contains("\u064c")
                                || arWords[wi].contains("\u064d")
                                || arWords[wi].contains("ق\u064e")
                                || arWords[wi].contains("ق\u0650")
                                || arWords[wi].contains("ر\u0651"));
                        qurbNik = arNikud != null;
                    }
                    // حسب + כינוי כפי ששרים,
                    // חַסְבִּכִי/חַסְבְּהָא/
                    // וַלַחַסְבַּךְ בלי שווא/פתח/
                    // דגש מדומה; הערבית המדויקת
                    // גוברת על השלד (حسبهو חסבו,
                    // حسب חשופה ו־حساب נשמרים;
                    // תנוין ומנוקד־פועל حَسَبَكَ
                    // חסומים — حسبٌ חסבון נשמר)
                    boolean hasbNik = false;
                    if (arNikud == null) {
                        arNikud = hasbNikud(arClean,
                                arWords[wi].contains("\u064b")
                                || arWords[wi].contains("\u064c")
                                || arWords[wi].contains("\u064d")
                                || arWords[wi].contains("س\u064e")
                                || arWords[wi].contains("س\u0650")
                                || arWords[wi].contains("س\u0651"));
                        hasbNik = arNikud != null;
                    }
                    // خلال + כינוי כפי ששרים,
                    // חִ׳לָאלִכִי/חִ׳לָאלְהָא/
                    // וַלַחִ׳לָאלַךְ בלי פתח/שווא/
                    // דגש מדומה; הערבית המדויקת
                    // גוברת על השלד (خلالهו ח׳לאלו,
                    // خلال חשופה ו־خليل נשמרים;
                    // תנוין ומנוקד خَلَالَكَ חסומים
                    // — خلالٌ ח׳לאלון נשמר)
                    boolean khilalNik = false;
                    if (arNikud == null) {
                        arNikud = khilalNikud(arClean,
                                arWords[wi].contains("\u064b")
                                || arWords[wi].contains("\u064c")
                                || arWords[wi].contains("\u064d")
                                || arWords[wi].contains("خ\u064e")
                                || arWords[wi].contains("خ\u064f")
                                || arWords[wi].contains("ل\u0651"));
                        khilalNik = arNikud != null;
                    }
                    // عبر + כינוי כפי ששרים,
                    // עַבְרִכִי/עַבְרְהָא/
                    // וַלַעַבְרַךְ בלי שווא/פתח/
                    // דגש מדומה; הערבית המדויקת
                    // גוברת על השלד (عبرهو עברו,
                    // عبر חשופה ו־عبرة נשמרים;
                    // תנוין ומנוקד־פועל عَبَرَكَ
                    // חסומים — عبرٌ עברון נשמר,
                    // ומנוקד־יחס عَبْرَكَ מתיישר)
                    boolean abrNik = false;
                    if (arNikud == null) {
                        arNikud = abrNikud(arClean,
                                arWords[wi]);
                        abrNik = arNikud != null;
                    }
                    // إثر + כינוי כפי ששרים,
                    // אִתְ׳רִכִי/אִתְ׳רְהָא/
                    // וַלַאִתְ׳רַךְ בלי שווא/פתח/
                    // דגש מדומה; הערבית המדויקת
                    // גוברת על השלד (إثرهو אית׳רו,
                    // إثر חשופה ו־أثر נשמרים;
                    // תנוין ומנוקד־אחר أَثَرَكَ
                    // חסומים — إثرٌ את׳רון נשמר,
                    // ומנוקד־יחס إِثْرَكَ מתיישר)
                    boolean ithrNik = false;
                    if (arNikud == null) {
                        arNikud = ithrNikud(arClean,
                                arWords[wi]);
                        ithrNik = arNikud != null;
                    }
                    // حذو + כינוי כפי ששרים,
                    // חַד׳וּכִי/חַד׳וּהָא/
                    // וַלַחַד׳וּךְ בלי שווא/פתח/
                    // דגש מדומה; הערבית המדויקת
                    // גוברת על השלד (حذوهו חד׳וו,
                    // حذو חשופה ו־الحذو נשמרים;
                    // תנוין ומנוקד־אחר حُذْوَكَ
                    // חסומים — حذوٌ חד׳וון נשמר,
                    // ומנוקד־יחס حَذْوَكَ מתיישר)
                    boolean hadhwNik = false;
                    if (arNikud == null) {
                        arNikud = hadhwNikud(arClean,
                                arWords[wi]);
                        hadhwNik = arNikud != null;
                    }
                    // 60.9: رغم + כינוי כפי ששרים,
                    // רַעְ׳מִכִי/רַעְ׳מְהָא/
                    // וַלַרַעְ׳מַךְ בלי שווא/פתח/
                    // דגש מדומה; הערבית המדויקת
                    // גוברת על השלד (رغمهו רע׳מו,
                    // رغم חשופה ו־الرغم נשמרים;
                    // תנוין ומנוקד־אחר רُغْمَكَ
                    // חסומים — رغمٌ רע׳מון נשמר,
                    // ומנוקד־יחס رَغْمَكَ מתיישר)
                    boolean raghmNik = false;
                    if (arNikud == null) {
                        arNikud = raghmNikud(arClean,
                                arWords[wi]);
                        raghmNik = arNikud != null;
                    }
                    // 61.0: بدل + כינוי כפי ששרים,
                    // בַּדַלִכִי/בַּדַלְהָא/
                    // וַלַבַדַלַךְ בלי שווא/פתח/
                    // דגש מדומה; הערבית המדויקת
                    // גוברת על השלד (بدلهו בדלו,
                    // بدل חשופה ו־بدلة חליפה
                    // נשמרים; תנוין ומנוקד־אחר
                    // بُدَلَكَ חסומים — بدلٌ
                    // בדלון נשמר, ומנוקד־יחס
                    // بَدَلَكَ מתיישר)
                    boolean badalNik = false;
                    if (arNikud == null) {
                        arNikud = badalNikud(arClean,
                                arWords[wi]);
                        badalNik = arNikud != null;
                    }
                    // 61.0: عيون + כינוי כפי ששרים,
                    // עֻיוּנִכִי/עֻיוּנְהָא/
                    // וַלַעֻיוּנַךְ בלי שווא/פתח/
                    // דגש מדומה; הערבית המדויקת
                    // גוברת על השלד (عيونهו עיונו,
                    // عيون חשופה ו־عينيه נשמרים;
                    // תנוין ומנוקד־אחר عَيُونَكَ
                    // חסומים, ומנוקד־יחס
                    // عُيُونُكَ מתיישר)
                    boolean uyunNik = false;
                    if (arNikud == null) {
                        arNikud = uyunNikud(arClean,
                                arWords[wi]);
                        uyunNik = arNikud != null;
                    }
                    // 61.1: قلب + כינוי כפי ששרים,
                    // קַלְבִּכִי/קַלְבַּהָא/
                    // וַלַקַלְבַּךְ בלי שווא/פתח/
                    // דגש מדומה; הערבית המדויקת
                    // גוברת על השלד (قلبهו קלבו,
                    // قلب חשופה ו־القلب נשמרים;
                    // תנוין ומנוקד־אחר قِلْبُكَ
                    // חסומים, ומנוקד־יחס
                    // قَلْبُكَ מתיישר)
                    boolean qalbNik = false;
                    if (arNikud == null) {
                        arNikud = qalbNikud(arClean,
                                arWords[wi]);
                        qalbNik = arNikud != null;
                    }
                    // 61.2: حياة + כינוי כפי ששרים,
                    // חַיָּאתִכִי/חַיָּאתְהָא/
                    // וַלַחַיָּאתַךְ בלי שווא/פתח/
                    // דגש מדומה; הערבית המדויקת
                    // גוברת על השלד (حياتهو חייאתו,
                    // حياة חשופה ו־الحياة נשמרים;
                    // תנוין ומנוקד־אחר حِيَاتُكَ
                    // חסומים, ומנוקד־יחס
                    // حَيَاتُكَ מתיישר)
                    boolean hayahNik = false;
                    if (arNikud == null) {
                        arNikud = hayahNikud(arClean,
                                arWords[wi]);
                        // כופה רק כשהכתיב הרגיל הוא
                        // צורת המשפחה עצמה, כדי
                        // שתיקון אישי לא יידרס בניקוד
                        String[] hayahF = hayahForms(arClean);
                        hayahNik = arNikud != null
                                && hayahF != null
                                && skeleton(part).equals(
                                    skeleton(hayahF[0]));
                    }
                    switch (arClean) {
                        case "أنور": case "انور":
                            arNikud = "אַנַוִּר"; break;
                        case "أطير": case "اطير":
                            arNikud = "אַטִיר"; break;
                        case "أدق": case "ادق":
                            arNikud = "אַדֻק"; break;
                        case "أضحك": case "اضحك":
                            arNikud = "אַדְחַק"; break;
                        case "الضحك":
                            arNikud = "אַדַּחְק"; break;
                        case "أصبح": case "اصبح":
                            arNikud = "אַצְבַּח"; break;
                        case "الصبح":
                            arNikud = "אַצַּבְח"; break;
                        case "أسهر": case "اسهر":
                            arNikud = "אַסְהַר"; break;
                        case "أذكر": case "اذكر":
                            arNikud = "אַדַ׳כֻר"; break;
                        case "أطلب": case "اطلب":
                            arNikud = "אַטְלֻב"; break;
                        case "أشرب": case "اشرب":
                            arNikud = "אַשְׁרַב"; break;
                        case "أرقص": case "ارقص":
                            arNikud = "אַרְקֻץ"; break;
                        case "أنزل": case "انزل":
                            arNikud = "אַנְזִל"; break;
                        case "أطلع": case "اطلع":
                            arNikud = "אַטְלַע"; break;
                        case "أشعر": case "اشعر":
                            arNikud = "אַשְׁעֻר"; break;
                        case "أطفي": case "اطفي":
                            arNikud = "אַטְפִי"; break;
                        case "أدعي": case "ادعي":
                            arNikud = "אַדְעִי"; break;
                        case "أصحى": case "اصحى":
                            arNikud = "אַצְחָא"; break;
                        case "أتمنى": case "اتمنى":
                            arNikud = "אַתְמַנָּא"; break;
                        case "أتحمل": case "اتحمل":
                            arNikud = "אַתְחַמַּל"; break;
                        case "أتألم": case "اتالم":
                            arNikud = "אַתְאַלַּם"; break;
                        case "أتعذب": case "اتعذب":
                            arNikud = "אַתְעַדַּ׳ב"; break;
                        case "أنسا": case "انسا":
                            arNikud = "אַנְסָא"; break;
                        case "أسامة": case "اسامة":
                            arNikud = "אַסָאמָה"; break;
                        case "أطيار": case "اطيار":
                            arNikud = "אַטְיָאר"; break;
                        case "أدوار": case "ادوار":
                            arNikud = "אַדְוָאר"; break;
                        case "أثقال": case "اثقال":
                            arNikud = "אַתַ׳קָאל"; break;
                        case "أزمنة": case "ازمنة":
                            arNikud = "אַזְמִנָה"; break;
                        case "أسلحة": case "اسلحة":
                            arNikud = "אַסְלִחָה"; break;
                        case "أصلان": case "اصلان":
                            arNikud = "אַצְלָאן"; break;
                        case "أزياء": case "ازياء":
                            arNikud = "אַזְיָא"; break;
                        case "أشراف": case "اشراف":
                            arNikud = "אַשְרָאף"; break;
                        case "أصداف": case "اصداف":
                            arNikud = "אַצְדָאף"; break;
                        case "أطياف": case "اطياف":
                            arNikud = "אַטְיָאף"; break;
                        case "أثواب": case "اثواب":
                            arNikud = "אַתַ׳וָאב"; break;
                        case "أذواق": case "اذواق":
                            arNikud = "אַדַ׳וָאק"; break;
                        // 53.3: אותו שלד, הגייה שונה לפי הערבית:
                        // إسلام אִסְלָאם (לא السلام אַסַּלַאם),
                        // الإسلام אַלְאִסְלָאם, حورية חוּרִּיָה
                        // (לא الحرية אַלְחוּרִיה).
                        case "إسلام": case "اسلام":
                            arNikud = "אִסְלָאם"; break;
                        case "الإسلام": case "الاسلام":
                            arNikud = "אַלְאִסְלָאם"; break;
                        case "حورية":
                            arNikud = "חוּרִּיָה"; break;
                        case "إدريس": case "ادريس":
                            arNikud = "אִדְרִיס"; break;
                        // 54.7: أسمى אַסְמָא, לא אַסַּמָא של السماء
                        case "أسمى": case "اسمى":
                            arNikud = "אַסְמָא"; break;
                        // 54.8: אותו שלד, הגייה לפי הערבית:
                        // كون כּוּן (לא כֻּן של كن صديقي),
                        // الأسمى אַלְאַסְמָא (לא אַלְאַסַּמָא),
                        // الأبهى אַלְאַבְהָא, الأقصر אַלְאוּקְצוּר.
                        case "كون":
                            arNikud = "כּוּן"; break;
                        case "الأسمى": case "الاسمى":
                            arNikud = "אַלְאַסְמָא"; break;
                        case "الأبهى": case "الابهى":
                            arNikud = "אַלְאַבְהָא"; break;
                        case "الأقصر": case "الاقصر":
                            arNikud = "אַלְאוּקְצוּר"; break;
                        // 55.1: الصفر אַצִּפְר, לא אַצְפַר
                        // של أصفر צהוב באותו שלד אצפר
                        case "الصفر":
                            arNikud = "אַצִּפְר"; break;
                        default: break;
                    }
                    if (arNikud != null
                            && (dayyNik || stayNik || zayyNik
                                || siwaNik || reetNik || ashanNik
                                || nafsNik || umrNik || maaNik
                                || ghayrNik || baynNik || dunNik
                                || quddamNik || indNik
                                || tahtNik || fawqNik || janbNik
                                || diddNik || waraNik || qablNik
                                || baadNik
                                // 59.8: izaNik כופה — השלד
                                // שונה (איזאך מול אִזָאךְ,
                                // הי״וד רק בכתיב הרגיל);
                                // תנוין נחסם ב־izaNikud
                                // ו־إزاءٌ איזאון נשמר בשלד
                                || izaNik
                                // tilqaNik כופה כמו izaNik;
                                // תנוין נחסם ב־tilqaNikud
                                // ו־تلقاءٌ תלקאון נשמר בשלד
                                || tilqaNik
                                // 58.7: hawlNik לא כופה —
                                // حولٌ חולון נשמר בשלד;
                                // 58.8: khalfNik כמוהו —
                                // خلفٌ ח׳לפון נשמר בשלד;
                                // 58.9: amamNik כמוהו —
                                // أمامٌ אמאמון נשמר בשלד;
                                // 59.0: wastNik כמוהו —
                                // وسطٌ וסטון נשמר בשלד;
                                // 59.2: tijahNik כמוהו —
                                // تجاهٌ תג׳אהון נשמר בשלד;
                                // nahwNik כמוהו לא כופה —
                                // השלד זהה (נחוהא מול
                                // נַחְוּהָא), תנוין ומנוקד־
                                // אחר נחסמים ב־nahwNikud
                                // ו־نحوٌ נחוון נשמר בשלד;
                                // hiyalNik כמוהו — حيالٌ
                                // חיאלון נשמר בשלד;
                                // 59.5: sawbNik כמוהו —
                                // صوبٌ צובון נשמר בשלד;
                                // 59.6: qibalNik כמוהו —
                                // قبالٌ קבאלון נשמר בשלד;
                                // 59.7: shatrNik כמוהו —
                                // شطرٌ שטרון נשמר בשלד;
                                // ladunNik כמוהו — لدنٌ
                                // לדנון ו־لدناً לדנן נשמרים
                                // בשלד (תנוין נחסם
                                // ב־ladunNikud);
                                // qurbNik כמוהו — قربٌ
                                // קורבון ומנוקד־פועל נשמרים
                                // בשלד (נחסמים ב־qurbNikud);
                                // hasbNik כמוהו — حسبٌ
                                // חסבון ומנוקד־פועל נשמרים
                                // בשלד (נחסמים ב־hasbNikud);
                                // khilalNik כמוהו — خلالٌ
                                // ח׳לאלון ומנוקד خَلَالَكَ
                                // נשמרים בשלד (נחסמים
                                // ב־khilalNikud);
                                // abrNik כמוהו — عبرٌ
                                // עברון ומנוקד־פועל
                                // عَبَرَكَ נשמרים בשלד
                                // (נחסמים ב־abrNikud);
                                // ithrNik כופה כמו izaNik —
                                // השלד שונה (אית׳רך מול
                                // אִתְ׳רַךְ, הי״וד רק בכתיב
                                // הרגיל); תנוין ומנוקד־אחר
                                // נחסמים ב־ithrNikud
                                // ו־إثرٌ את׳רון נשמר בשלד;
                                // hadhwNik כמוהו לא כופה —
                                // השלד זהה (חד׳והא מול
                                // חַד׳וּהָא), תנוין ומנוקד־
                                // אחר נחסמים ב־hadhwNikud
                                // ו־حذوٌ חד׳וון נשמר בשלד;
                                // 60.9: raghmNik כמוהו —
                                // השלד זהה (רע׳מהא מול
                                // רַעְ׳מְהָא), תנוין ומנוקד־
                                // אחר נחסמים ב־raghmNikud
                                // ו־رغمٌ רע׳מון נשמר בשלד;
                                // 61.0: badalNik כמוהו —
                                // השלד זהה (בדלהא מול
                                // בַּדַלְהָא), תנוין ומנוקד־
                                // אחר נחסמים ב־badalNikud
                                // ו־بدلٌ בדלון נשמר בשלד;
                                // 61.0: uyunNik כמוהו —
                                // השלד זהה (עיונהא מול
                                // עֻיוּנְהָא), תנוין ומנוקד־
                                // אחר נחסמים ב־uyunNikud
                                // ו־عيونٌ עיון נשמר בשלד;
                                // 61.1: qalbNik כמוהו —
                                // השלד זהה (קלבהא מול
                                // קַלְבַּהָא), תנוין ומנוקד־
                                // אחר נחסמים ב־qalbNikud
                                // ו־قلبٌ קלבון נשמר בשלד;
                                // 61.2: hayahNik כופה כמו
                                // ithrNik — השלד שונה
                                // (חייאתך מול חַיָּאתַךְ,
                                // היו״ד הכפולה רק בכתיב
                                // הרגיל); תנוין ומנוקד־
                                // אחר נחסמים ב־hayahNikud
                                // ו־حياةٌ חייאתון נשמר
                                // בשלד, ותיקון אישי אינו
                                // נדרס (hayahNik דורש
                                // שלד־משפחה בכתיב הרגיל)
                                || hayahNik
                                || ithrNik
                                || skeleton(arNikud).equals(
                                    skeleton(part)))) {
                        done = arNikud;
                    }
                }
            }
            wi++;
            b.append(done != null ? done : nikudWord(part));
        }
        return b.toString();
    }

    static String arabicToHebrewNikud(String text) {
        return hebrewWithNikud(arabicToHebrew(text), text);
    }
    static String arabicToHebrewNikud(String text, boolean egyptianJeem) {
        return hebrewWithNikud(arabicToHebrew(text), text,
                egyptianJeem);
    }

    // פועל עבר זכר יחיד אחרי ة אינו שם בסמיכות:
    // علامة غنى עלאמה ע׳נא (לא עלאמת), ليلة غنى المغني
    // ליילה, حكاية عاش/مات/سافر/نسي/مشى/بكى חכאיה.
    // שם דו־משמעי נשאר סמיכות: ليلة سهر/تعب/ضحك/حب/عشق,
    // حكاية وصل/وقف/كتب/سمع/عرف/فتح, ليلة ظهر/مال/هوى,
    // وحكاية غنا (שירה בכתיב ا) נשארת חכאית ע׳נא.
    private static final String CONSTRUCT_BLOCK =
        " في من إلى الى على عن مع عند بعد قبل بين تحت فوق لدى نحو دون خلف أمام امام وراء ضد حول وسط عبر إثر اثر حذو رغم بدل قدام منذ حتى يا ما لا لم لن إن ان أن لو إذا اذا لما حين هو هي أنا انا إنت انت إنتي انتي نحن هم هن كان كانت صار راح جاء قال قالت تمضي يمضي شفت شاف رأيت رايت كنت يكون تكون راحت جات عدت خلصت مشيت وقفت نمت قعدت راحوا جاوا أوي اوي جدا كتير قوي كمان بس كده دابا بزاف برشا ياسر كلش هواية هسة هسا وايد حيل خوش ماكو أكو اكو صدك شكو "
        + "غنى عاش مات سافر جلس نسي طلع نزل دخل خرج جرى حكى روى شدا طار غاب انتهى بدأ خلص كمل قام مشى بكى حضر زاد ";
    private static final String ADJECTIVES =
        " أخرى آخر أخيرة أولى ثالثة رابعة خامسة كبيرة صغيرة جميلة جديدة قديمة طويلة قصيرة حلوة عظيمة رائعة مهمة نظيفة غالية عزيزة كريمة سعيدة حزينة بعيدة قريبة صعبة سهلة قوية ضعيفة سريعة بطيئة غريبة عجيبة وحيدة لطيفة شريفة حبيبة ظريفة خفيفة ثقيلة هادئة دافئة باردة ساخنة حارة ناعمة رقيقة واسعة ضيقة عالية عميقة مليانة فاضية تعبانة عطشانة جعانة زعلانة فرحانة خايفة قلقانة محتارة مستعدة جاهزة مشغولة كبير صغير جميل جديد قديم طويل قصير حلو نظيف عظيم رائع مهم أجمل احلى أحلى חمراء بيضاء سوداء خضراء زرقاء صفراء حسناء عذراء زهراء كبرى صغرى بيضا سودا صفرا حمرا خضرا زرقا "
        // 54.9: בינוני נקבי מיודע הוא תואר, לא סמיכות:
        // ليلة المظلمة ליילה אלמוזלימה (לא לילת),
        // حكاية المؤلمة חכאיה, ساعة الصامتة סאעה,
        // ليلة الجارحة/الموحشة/المخيفة/المرعبة ליילה.
        + "مظلمة مؤلمة صامتة جارحة موحشة مخيفة مرعبة متعبة "
        // 55.3: כינוי־כבוד מיודע אינו סמיכות: مكة
        // المكرمة מכה אלמכרמה, غزة العزة עזה,
        // جدة العروس ג׳דה (לא מכת/עזת/ג׳דת)
        + "مكرمة عزة عروس "
        + "ساخرة عارمة ناقصة يتيمة كاملة فارغة ";
    // 51.9: שמות זמרות ב־ة, כולל חלבי/עיראקי/מגרבי:
    // سليمة مراد, عفيفة إسكندر, وحيدة خليل, صوفية صادق,
    // نعيمة سميح, هبة طوجي, صفية العمري, نبيلة عبيد,
    // أمينة رزق, سامية جمال, علية التونسية, نبيهة كراولي,
    // سارة الهاني, فريدة/فوزية/فضيلة/وجيهة.
    // حياة الإدريسي/حياة عينيك סמיכות אמיתית: חייאת.
    // שם משפחה ב־ة של זמר/ת אינו סמיכות כוזבת ואינו תואר:
    // راغب علامة غنى ראע׳ב עלאמה ע׳נא, كارول سماحة غنت,
    // طلال سلامة غنى, هيفاء وهبة, رويدا عطية, فلة عبابسة;
    // וסמיכות אמיתית לפניהם נשמרת: أغنية سماحة אוע׳נית
    // סמאחה, حكاية علامة חכאית עלאמה, ليلة وهبة לילת והבה.
    private static final String SINGER_NAMES =
        " وردة عزيزة سميرة ماجدة نجاة فايزة شادية ليلى أسمهان اسمهان فيروز صباح ميادة أصالة لطيفة شريفة نادية حمادة أسامة غادة حليمة سعاد منيرة زينب فاطمة خديجة مريم هالة رباب دلال أمل منى هدى سحر رنا دينا لينا تحية بديعة رتيبة هيام شهرزاد حمزة رحمة فلة سليمة عفيفة وحيدة صوفية نعيمة هبة صفية نبيلة أمينة سامية علية نبيهة سارة رقية سكينة نفيسة عائشة زكية بهية رضية سنية فوزية حسيبة شفيقة رفيقة مليكة فضيلة جليلة مائدة وجيهة فريدة حورية زبيدة حودة نسمة عايدة لميعة مديحة خضرة مروة فتحية زينة فادية هادية راوية آية نادرة سارية فهيمة عافية سمية تقية خدوجة حميدة أميمة اميمة كندة ديمة سلافة عقيلة منة درة روعة رشيدة نزيهة وديعة سميحة مليحة صبيحة ربيعة نجيبة ظريفة لبيبة أديبة حسيبة عبلة خولة اصالة زهرة "
        // 53.9: שם פרטי ב־ة נוסף אינו נחתך לפני ניסבה:
        // دانة العتيبي דאנה, نورة القحطاني נורה, خليفة المعمري
        // ח׳ליפה, عبيدة الشامي, ربيعة البصري, أسامة الرحباني.
        + "دانة نورة خليفة عبيدة قتيبة عروة طلحة عنترة معاوية "
        // 54.2: שמות אישיים ב־ة נוספים אינם נחתכים לפני
        // ניסבה/בנת/כינוי: عيضة المنهالي עידה, حارثة الزهراني,
        // حفصة/ميمونة/جويرية/رملة/سودة بنت, سلمة الأكوع,
        // عكرمة البربري, عبادة/قتادة, آسية/هاجر/بلقيس.
        + "عيضة حارثة حفصة ميمونة جويرية رملة سودة سلمة "
        + "عكرمة عبادة قتادة آسية هاجر بلقيس عاتكة نسيبة "
        + "أمامة آمنة رابعة "
        + "علامة سماحة سلامة وهبة عطية عبابسة ";
    /** ו/פ תחילית רק כשאינה שורשית: وحكاية/وسميرة נחתכות,
     *  אבל وحيدة/فاطمة/وردة/فريدة אינן נחתכות ל־حيدة/اطمة. */
    private static String constructBase(String w) {
        if (w == null || w.length() <= 2
                || (w.charAt(0) != 'و' && w.charAt(0) != 'ف')) {
            return w;
        }
        if (SINGER_NAMES.contains(" " + w + " ")
                || ADJECTIVES.contains(" " + w + " ")) return w;
        String stripped = w.substring(1);
        if (stripped.startsWith("ال")) return stripped;
        if (dictLookup(w) == null
                && (dictLookup(stripped) != null
                    || SINGER_NAMES.contains(" " + stripped + " ")
                    || ADJECTIVES.contains(" " + stripped + " "))) {
            return stripped;
        }
        return w;
    }
    private static boolean isDefiniteAdjective(String nt) {
        String stem = nt.startsWith("ال") ? nt.substring(2) : nt;
        if (ADJECTIVES.contains(" " + stem + " ")) return true;
        // ניסבה מיודעת בשם: ماجدة الرومي -> מאג׳דה ארומי, לא מאג׳דת
        // אחרי 53.0: أميمة الخليل אמימה אלח׳ליל, לא אמימת.
        if ((" الرومي المصري الشامي اللبناني السوري العراقي المغربي الجزائري التونسي الفلسطيني الأردني الاردني السعودي الكويتي اليمني السوداني الليبي الحناوي العمري الهاني الحفني النجار الحجار الشريف العربي القاهري البغدادي الدمشقي الحلبي البيروتي المنير الحكيم السيد الأمير الحداد الخياط الصباغ العطار البنا القاضي الصافي الأيوبي المنور الوعر الزغبي الداودية القرطبي السواس الخوجة الخليل الجندي الخشاب الشربيني الزاهد المقدم الصايغ البحيري العاصي الفقي الجداوي القلعاوي الشناوي الحلفاوي الكدواني الفخراني السعدني البحراوي الدخلاوي الليثي الحسيني الأسمر الملا الناطور العظمة الحجار الشيخ الصفي "
                // 53.9: ניסבת שם־משפחה נוספת אינה סמיכות:
                // أسامة الرحباني אסאמה ארחבאני (לא אסאמת),
                // حمزة العيلي חמזה, خليفة المعمري, ربيعة البصري,
                // هالة الشمري, سارة الهاجري, نورة القحطاني,
                // دانة العتيبي. סמיכות אמיתית נשמרת:
                // هالة القمر האלת, بهية المساكن בהיית.
                + "الرحباني العيلي المعمري الشامي البصري الشمري "
                + "الهاجري القحطاني العتيبي الزهراني الغامدي "
                // 54.9: שם־משפחה מיודע נוסף אינו סמיכות:
                // بثينة الرئيسي בת׳ינה אריאיסי (לא בת׳ינת),
                // حصة النبهان חצה אנבהאן, موضي الشمراني,
                // رويدا المحروقي, حلا الترك חלא אתורכ.
                + "الرئيسي النبهان الشمراني المحروقي الترك "
                + "الدوسري المطيري الحربي العنزي الشهري السعيدي "
                + "البدوي "
                + "الرهونجي ")
                .contains(" " + nt + " ")) return true;
        // ניסבה נקבית מיודעת: وردة الجزائرية -> ורדה, לא ורדת.
        // אבל לא כל ـية: بداية الحكاية/حكاية الأغنية סמיכות אמיתית.
        if ((" الجزائرية المصرية السورية اللبنانية الفلسطينية المغربية التونسية العراقية السعودية الأردنية الاردنية اليمنية الليبية السودانية الكويتية الحلبية الشامية "
                .contains(" " + nt + " "))) return true;
        // 49.2: שם תואר מיודע ـية: ليلة الشتوية ליילה אשתויה,
        // אבל حكاية الأغنية/بداية الحكاية נשארים סמיכות.
        // 49.3: שמות ـية מיודעים הם סמיכות, לא תואר
        // 50.7: גם الأمنية/الهدية/القضية/الهوية שמות, לא תואר:
        // ليلة الأمنية לילת אלאומנייה, حكاية الهدية חכאית אלהדייה.
        if ((" الإنسانية الجمهورية المسؤولية الحرية العدالة "
                + "الكرامة الحقيقة الذكرى الأمنية الهدية القضية "
                + "الهوية ").contains(" " + nt + " ")) {
            return false;
        }
        // אחרי 53.4: שם־מקצוע נקבי מיודע הוא שם בסמיכות,
        // לא תואר: أغنية المغنية אוע׳נית אלמע׳ניה,
        // حكاية المطربة/الفنانة/الشاعرة חכאית.
        if ((" مغنية مطربة فنانة شاعرة ملحنة عازفة ممثلة "
                + "كاتبة رسامة مدرسة ").contains(" " + stem + " ")) {
            return false;
        }
        return nt.startsWith("ال") && stem.endsWith("ية")
                && stem.length() >= 5
                && !stem.equals("حكاية") && !stem.equals("أغنية")
                && !stem.equals("اغنية") && !stem.equals("بداية")
                && !stem.equals("نهاية") && !stem.equals("سهرية")
                && !stem.equals("أمنية") && !stem.equals("هدية")
                && !stem.equals("قضية") && !stem.equals("هوية");
    }
    /**
     * סמיכות ة -> ת רק לפני שם/כינוי־שייכות. חסום לפני פועל
     * (مرة شفتك -> מרה שופתך), מילת יחס (مدرسة في المدينة),
     * תואר כולל מיודע (المدرسة النظيفة, زهرة حمراء).
     */
    private static boolean isConstructNext(String cur, String nt) {
        if (nt == null || nt.length() < 2) return false;
        // 58.4: ورا+כינוי, גם עם תחילית, הוא יחס
        // אחרי ة ולא סמיכות: ليلة وراكي ליילה
        // וראכי, ليلة بوراك ליילה בוראך (לא לילת)
        if (waraForms(nt) != null) return false;
        // 58.5: قبل+כינוי, גם עם תחילית, הוא יחס
        // אחרי ة ולא סמיכות: ليلة قبلكي ליילה
        // קבלכי, ليلة بقبلك ליילה בקבלך (לא לילת)
        if (qablForms(nt) != null) return false;
        // 58.6: بعد+כינוי, גם עם תחילית, הוא יחס
        // אחרי ة ולא סמיכות: ليلة بعدكي ליילה
        // בעדכי, ليلة ببعدك ליילה בבעדך (לא לילת)
        if (baadForms(nt) != null) return false;
        // 58.7: حول/حوالي+כינוי, גם עם תחילית, הוא
        // יחס אחרי ة ולא סמיכות: ليلة حولكي ליילה
        // חולכי, ليلة بحولك ליילה בחולך (לא לילת)
        if (hawlForms(nt) != null) return false;
        // 58.8: خلف+כינוי, גם עם תחילית, הוא יחס
        // אחרי ة ולא סמיכות: ليلة خلفكي ליילה
        // ח׳לפכי, ساعة خلفي סאעה ח׳לפי (לא לילת/
        // סאעת)
        if (khalfForms(nt) != null) return false;
        // 58.9: أمام+כינוי, גם עם תחילית, הוא יחס
        // אחרי ة ולא סמיכות: ليلة أمامكي ליילה
        // אמאמכי, ساعة أمامي סאעה אמאמי (לא לילת/
        // סאעת); ليلة إمام לילת אימאם נשמרת
        if (amamForms(nt) != null) return false;
        // 59.0: وسط+כינוי, גם עם תחילית, הוא יחס
        // אחרי ة ולא סמיכות: ليلة وسطكي ליילה
        // וסטכי, ساعة وسطي סאעה וסטי (לא לילת/
        // סאעת); ليلة الوسط לילת אלוסט נשמרת
        if (wastForms(nt) != null) return false;
        // 59.1: لدى+כינוי, גם עם תחילית, הוא יחס
        // אחרי ة ולא סמיכות: ليلة لديكي ליילה
        // לדיכי, ساعة لديهما סאעה לדיהומא,
        // לילה لدي ליילה לדַיّ (לא לילת/סאעת);
        // ليلة بلدي לילת בלדי ו־ليلة والدي
        // ליילה ואלדי נשמרות
        if (ladaForms(nt) != null) return false;
        // 59.2: تجاه+כינוי, גם עם תחילית, הוא יחס
        // אחרי ة ולא סמיכות: ليلة تجاهكي ליילה
        // תג׳אהכי, ساعة تجاهچ סאעה תג׳אהצ׳ (לא
        // לילת/סאעת); ليلة اتجاهك לילת אתג׳אהך
        // נשמרת
        if (tijahForms(nt) != null) return false;
        // نحو+כינוי, גם עם תחילית, הוא יחס
        // אחרי ة ולא סמיכות: ليلة نحوكي ליילה
        // נחוכי, ليلة بنحوك ליילה בנחוך,
        // ساعة نحوچ סאעה נחוצ׳ (לא לילת/
        // סאעת); ليلة نحو חשופה ליילה נחו,
        // ليلة النحو לילת אנחו ו־ليلة نحوي
        // לילת נחוי נשמרות
        if (nahwForms(nt) != null) return false;
        // حيال+כינוי, גם עם תחילית, הוא יחס
        // אחרי ة ולא סמיכות: ليلة حيالكي ליילה
        // חיאלכי, ساعة حيالچ סאעה חיאלצ׳ (לא
        // לילת/סאעת); ليلة حيال חשופה ו־ليلة
        // الحيال נשמרות
        if (hiyalForms(nt) != null) return false;
        // 59.5: صوب+כינוי, גם עם תחילית, הוא יחס
        // אחרי ة ולא סמיכות: ليلة صوبكي ליילה
        // צובכי, ساعة صوبچ סאעה צובצ׳ (לא לילת/
        // סאעת); ليلة الصوب לילת אצוב ו־ليلة صواب
        // נשמרות
        if (sawbForms(nt) != null) return false;
        // 59.6: قبال+כינוי, גם עם תחילית, הוא יחס
        // אחרי ة ולא סמיכות: ليلة قبالكي ליילה
        // קבאלכי, ساعة قبالچ סאעה קבאלצ׳ (לא לילת/
        // סאעת); ليلة القبال לילת אלקבאל ו־ليلة
        // إقبال נשמרות
        if (qibalForms(nt) != null) return false;
        // 59.7: شطر+כינוי, גם עם תחילית, הוא יחס
        // אחרי ة ולא סמיכות: ليلة شطركي ליילה
        // שטרכי, ساعة شطرچ סאעה שטרצ׳ (לא לילת/
        // סאעת); ليلة الشطر לילת אשטר ו־ليلة
        // شاطر נשמרות
        if (shatrForms(nt) != null) return false;
        // 59.8: إزاء+כינוי, גם עם תחילית, הוא יחס
        // אחרי ة ולא סמיכות: ليلة إزاءكي ליילה
        // איזאכי, ساعة إزاءچ סאעה איזאצ׳ (לא
        // לילת/סאעת); ليلة الإزاء לילת אלאזא
        // ו־ليلة أزياء נשמרות
        if (izaForms(nt) != null) return false;
        // تلقاء+כינוי, גם עם תחילית, הוא יחס
        // אחרי ة ולא סמיכות: ليلة تلقاءكي ליילה
        // תלקאכי, ليلة بتلقاءك ליילה בתלקאך,
        // ساعة تلقاءچ סאעה תלקאצ׳ (לא
        // לילת/סאעת); ليلة التلقاء לילת אתלקא
        // ו־ليلة تلقائية נשמרות
        if (tilqaForms(nt) != null) return false;
        // لدن+כינוי, גם עם תחילית, הוא יחס
        // אחרי ة ולא סמיכות: ليلة لدنكي ליילה
        // לדונכי, ليلة بلدنك ליילה בלדונך,
        // ساعة لدنچ סאעה לדונצ׳ (לא
        // לילת/סאעת); ليلة لدن חשופה ו־ليلة
        // لديك נשמרות
        if (ladunForms(nt) != null) return false;
        // قرب+כינוי, גם עם תחילית, הוא יחס
        // אחרי ة ולא סמיכות: ليلة قربكي ליילה
        // קרבכי, ليلة بقربك ליילה בקרבך,
        // ساعة قربچ סאעה קרבצ׳ (לא לילת/סאעת);
        // ليلة قرب חשופה ו־ليلة القرب נשמרות
        if (qurbForms(nt) != null) return false;
        // حسب+כינוי, גם עם תחילית, הוא יחס
        // אחרי ة ולא סמיכות: ليلة حسبكي ליילה
        // חסבכי, ليلة بحسبك ליילה בחסבך,
        // ساعة حسبچ סאעה חסבצ׳ (לא לילת/סאעת);
        // ليلة حسب חשופה ו־ليلة الحساب נשמרות
        if (hasbForms(nt) != null) return false;
        // خلال+כינוי, גם עם תחילית, הוא יחס
        // אחרי ة ולא סמיכות: ليلة خلالكي ליילה
        // ח׳לאלכי, ليلة بخلالك ליילה בח׳לאלך,
        // ساعة خلالچ סאעה ח׳לאלצ׳ (לא
        // לילת/סאעת); ليلة خلال חשופה ו־ليلة
        // الخلال נשמרות
        if (khilalForms(nt) != null) return false;
        // عبر+כינוי, גם עם תחילית, הוא יחס
        // אחרי ة ולא סמיכות: ليلة عبركي ליילה
        // עברכי, ليلة بعبرك ליילה בעברך,
        // ساعة عبرچ סאעה עברצ׳ (לא לילת/
        // סאעת); ليلة عبر חשופה ו־ليلة
        // العبر נשמרות
        if (abrForms(nt) != null) return false;
        // إثر+כינוי, גם עם תחילית, הוא יחס
        // אחרי ة ולא סמיכות: ليلة إثركي ליילה
        // אית׳רכי, ليلة بإثرك ליילה באית׳רך,
        // ساعة إثرچ סאעה אית׳רצ׳ (לא לילת/
        // סאעת); ليلة إثر חשופה ו־ليلة
        // الإثر נשמרות
        if (ithrForms(nt) != null) return false;
        // حذو+כינוי, גם עם תחילית, הוא יחס
        // אחרי ة ולא סמיכות: ليلة حذوكي ליילה
        // חד׳וכי, ليلة بحذوك ליילה בחד׳וך,
        // ساعة حذوچ סאעה חד׳וצ׳ (לא לילת/
        // סאעת); ليلة حذو חשופה ליילה חד׳ו
        // ו־ليلة الحذو לילת אלחד׳ו נשמרות
        if (hadhwForms(nt) != null) return false;
        // 60.9: رغم+כינוי, גם עם תחילית, הוא
        // יחס אחרי ة ולא סמיכות: ليلة رغمكي
        // ליילה רע׳מכי, ليلة برغمك ליילה
        // ברע׳מך, ساعة رغمچ סאעה רע׳מצ׳
        // (לא לילת/סאעת); ليلة رغم חשופה
        // ליילה רע׳ם ו־ليلة الرغم לילת
        // ארע׳ם נשמרות
        if (raghmForms(nt) != null) return false;
        // 61.0: بدل+כינוי, גם עם תחילית, הוא
        // יחס אחרי ة ולא סמיכות: ليلة بدلكي
        // ליילה בדלכי, ليلة ببدلك ליילה
        // בבדלך, ساعة بدلچ סאעה בדלצ׳ (לא
        // לילת/סאעת); ليلة بدل חשופה ליילה
        // בדל ו־ليلة البدل לילת אלבדל נשמרות
        if (badalForms(nt) != null) return false;
        // 55.3: ביטוי קבוע בסמיכות: آية الكرسي אית
        // אלכרסי (לא איה), سورة يس סורת יאסין.
        {
            String curB55 = constructBase(cur);
            if ((" آية اية ").contains(" " + curB55 + " ")
                    && nt.equals("الكرسي")) return true;
            if ("سورة".equals(curB55) && nt.equals("يس")) {
                return true;
            }
        }
        // 54.4: נושא־נשוא אחרי ة אינו סמיכות:
        // أغنية اسمها حب אוע׳ניה אסמהא, ليلة أولها لقا ליילה
        if ((" اسمها اسمه أولها أوله آخرها آخره عنوانها عنوانه "
                + "بدايتها نهايتها قصتها حكايتها ")
                .contains(" " + nt + " ")
                && (" أغنية اغنية ليلة قصة حكاية كلمة ساعة ")
                        .contains(" " + constructBase(cur) + " ")) {
            return false;
        }
        // 54.5: תנאי/נשוא/יחס+כינוי/שאלה/זמן דיאלקטי אחרי
        // ة אינם סמיכות: ليلة لولاك ליילה לולאך (לא לילת),
        // حكاية أكيد/أبدا/أصلا/فعلا/طبعا/بجد/صحيح/غلط/صح
        // חכאיה, ساعة وياك/وياها/ويانا סאעה ויאך,
        // ليلة ايش/غدوة/البارح/هسع/دحين/اخبارك/وينك/فينك/
        // ازيك/ماشي ליילה. סמיכות אמיתית נשמרת:
        // حكاية غرامي חכאית, ليلة عمر לילת, قصة حب קצת.
        if ((" لولا لولاك لولاها لولاه لولانا لولاهم لوما "
                + "أكيد اكيد أبدا أبداً ابدا أصلا أصلاً اصلا "
                + "فعلا فعلاً طبعا طبعاً بجد صحيح غلط صح ماشي ماش "
                + "وياك وياكي وياكو وياكم وياكن وياها ويانا "
                + "وياهم وياهن ويايا وياي وياه "
                + "ايش إيش غدوة البارح البارحة هسع الحزة "
                + "دحين ذحين اخبارك أخبارك اخبارها وينك فينك "
                + "ازيك إزيك شخبارك اشلونك ")
                .contains(" " + nt + " ")) return false;
        // 54.6: פועל עבר דיאלקטי אחרי ة אינו סמיכות:
        // ليلة بقى ליילה באא (לא לילת), حكاية بقينا חכאיה
        // בקינא, ساعة بقى סאעה באא, ليلة طالت ליילה טאלת,
        // حكاية قصرت חכאיה קצרת. כמו ليلة بقت/راحت/جات
        // שכבר נשמרות. סמיכות אמיתית נשמרת: حكاية غرامي.
        if ((" بقى بقينا بقيت بقوا طالت قصرت ")
                .contains(" " + nt + " ")) return false;
        // 54.4: וردة/زهرة כשם־עצם לפני חبيبتي הן סמיכות
        // כפי ששרים: ורדת/זהרת חביבתי, לא שם זמרת כאן
        if ((" وردة زهرة ").contains(" " + constructBase(cur) + " ")
                && (" حبيبتي حبيبي قلبي عمري روحي عيني ")
                        .contains(" " + nt + " ")) {
            return true;
        }
        // 51.5: غير+כינוי ו־ו+ציווי אינם סמיכות.
        if (nt.startsWith("غير") && nt.length() > 3) return false;
        // 53.4: יחס+כינוי/כינוי־גוף אינם ראש סמיכות:
        // منه النور מנו אנור (לא מנת), إنته عمري אינתה עומרי.
        {
            String curB0 = constructBase(cur);
            String curBlock = " منه عنه فيه عليه إليه اليه بيه ليه معاه إنته انته "
                    // 54.1: لله/بالله/تالله לפני מיודע אינם
                    // סמיכות: لله الحمد ליללה (לא ליללת)
                    + "لله بالله تالله والله فالله هواية هوايه ";
            if (curBlock.contains(" " + cur + " ")
                    || (curB0 != null
                        && curBlock.contains(" " + curB0 + " "))) {
                return false;
            }
        }
        // 54.1: وما/ولو/وسوف אחרי ة הם חיבור, לא שם
        // בסמיכות: ليلة وما ליילה ומא (לא לילת), حكاية
        // وما زالت, ليلة ولو كان, حكاية فلو. גם وس+עתיד:
        // ليلة وسيعود ליילה וסיעוד, حكاية وسأعود.
        if ((" وما فما ولو فلو وسوف فسوف ")
                .contains(" " + nt + " ")) return false;
        if (nt.length() >= 5 && (nt.charAt(0) == 'و'
                || nt.charAt(0) == 'ف') && nt.charAt(1) == 'س'
                && "اأإيتن".indexOf(nt.charAt(2)) >= 0) {
            String restWs = nt.substring(3);
            for (String bs : new String[]{"عود", "رجع", "حب",
                    "غني", "قول", "شوف", "سمع", "كتب", "عرف",
                    "مشي", "نام", "سافر", "سهر", "قدر", "كون",
                    "روح", "بكي", "نسي", "انسا", "كلم", "جيب",
                    "عيش", "موت", "احب", "اشوف", "اقول"}) {
                if (restWs.equals(bs)
                        || restWs.startsWith(bs)) return false;
            }
        }
        // 54.1: ראש־ة מיודע בהال/بهال/كال אינו סמיכות:
        // كبر بهالغربة בהאלע׳ורבה (לא בהאלע׳ורבת),
        // هالليلة وما, كالغربة كل. הגזע חייב שם־ة מוכר.
        {
            String curHal = cur;
            if (curHal.length() > 4 && (curHal.charAt(0) == 'و'
                    || curHal.charAt(0) == 'ف')) {
                curHal = curHal.substring(1);
            }
            String halStem = null;
            if (curHal.startsWith("بهال") && curHal.length() >= 7) {
                halStem = curHal.substring(4);
            } else if ((curHal.startsWith("هال")
                    || curHal.startsWith("كال"))
                    && curHal.length() >= 6) {
                halStem = curHal.substring(3);
            }
            if (halStem != null && (halStem.endsWith("ة")
                    || halStem.endsWith("ه"))) {
                String halTa = halStem.endsWith("ه")
                        ? halStem.substring(0,
                                halStem.length() - 1) + "ة"
                        : halStem;
                if (dictLookup(halTa) != null
                        || dictLookup("ال" + halTa) != null
                        || decompose(halTa) != null) {
                    return false;
                }
            }
        }
        // 52.8: מילות־פונקציה אחרי ة אינן שם בסמיכות:
        // ليلة سوف تعود ליילה (לא לילת), حكاية قد عادت,
        // ساعة بينما/عندما/كلما/مهما/ربما/طالما/حيثما,
        // ليلة مثلما/كما/دونما/بلا/عسى, حكاية غير ما كان.
        // גם יחס+כינוי (دونك/مثلك), כמות+כינוי (كلها/نفسها/
        // بعضها/جميعهم) וכאן+כינוי (كأنها) אינם סמיכות:
        // ساعة دونك סאעה דונך, حكاية مثل الحلم חכאיה מתל,
        // حكاية كلها חכאיה כולהא, ليلة نفسها ליילה נפסהא,
        // قصة بعض الناس קצה בעד אנאס. סמיכות אמיתית נשמרת:
        // حكاية غرامي, ليلة عمر, قصة حب, كلية الطب.
        if ((" سوف قد بينما عندما كلما مهما إذما حيثما ريثما "
                + "طالما قلما ربما عسى مثلما كما دونما بلا أي اي "
                + "بعض جميع غير مثل دون "
                + "دونك دونه دونها دوننا دونهم دوني دونكم "
                + "دونكي دونكن دونكو دونهن دونكما دونهما "
                + "دونچ دونج دونى دونهو دونو "
                + "مثلك مثله مثلها مثلنا مثلهم مثلي مثلكم "
                + "كلها كله كلهم كلنا كلكم كلك كلهن "
                + "نفسها نفسه نفسك نفسنا نفسهم نفسكم "
                + "بعضها بعضه بعضهم بعضنا بعضكم "
                + "جميعها جميعه جميعهم جميعنا "
                + "كأنها كأنه كأنك كأني كأننا كأنهم كأنكم "
                + "كانها كانه كانك كاني كاننا كانهم "
                // מילות־פונקציה נוספות אחרי ة אינן סמיכות:
                // حكاية فقد انتهت חכאיה פקד, ساعة وقد مرت
                // סאעה וקד, حكاية سوى الحب חכאיה סוא,
                // ساعة عدا الحب סאעה עדא, ليلة خلا الحب
                // ליילה ח׳לא, حكاية إذن عاد חכאיה אד׳ן,
                // حكاية سوا חכאיה סווא. יחס+כינוי נוסף:
                // ليلة بعدك ליילה בעדך, حكاية قبلك חכאיה
                // קבלך, حكاية بدونك חכאיה בידונך, ساعة
                // بدون حب סאעה בידון, ساعة جنبك סאעה
                // ג׳נבך, حكاية فوقك חכאיה פוקך, ليلة تحتك
                // ליילה תחתך, حكاية حولك חכאיה חולך,
                // ساعة ضدك סאעה דידך, ساعة وراك סאעה
                // וראך, ليلة قدامك ליילה קודאמך.
                // סמיכות אמיתית נשמרת: حكاية غرامي,
                // ليلة عمر, قصة حب, كلية الطب.
                + "فقد وقد سوى عدا خلا إذن سوا "
                + "بعدك بعدها بعده بعدنا بعدكم بعدهم بعدي "
                + "قبلك قبلها قبله قبلنا قبلكم قبلهم قبلي "
                // 58.5: כל כינויי قبل אחרי ة אינם
                // סמיכות: ليلة قبلكي ליילה קבלכי
                // (לא לילת קבלכי), ليلة قبلكו ליילה
                // קבלכו, حكاية قبلها חכאיה קבלהא,
                // ساعة قبلچ סאעה קבלצ׳
                + "قبلكي قبلكن قبلكو قبلكوا قبلهن "
                + "قبلكما قبلهما قبلچ قبلج قبلو قبلهو "
                + "قبلى قبلكי "
                // 58.6: כל כינויי بعد אחרי ة אינם
                // סמיכות: ليلة بعدكي ליילה בעדכי
                // (לא לילת בעדכי), ليلة بعدכו ליילה
                // בעדכו, حكاية بعدها חכאיה בעדהא,
                // ساعة بعدچ סאעה בעדצ׳
                + "بعدكي بعدكن بعدكو بعدكوا بعدهن "
                + "بعدكما بعدهما بعدچ بعدج بعدو بعدهو "
                + "بعدى بعدكی "
                // 58.7: כל כינויי حول/حوالي אחרי ة
                // אינם סמיכות: ليلة حولكي ליילה חולכי
                // (לא לילת חולכי), ليلة حواليكي ליילה
                // חואליכי, ساعة حولچ סאעה חולצ׳
                + "حولك حولها حوله حولنا حولكم حولهم "
                + "حولي حولكي حولكن حولكو حولكوا حولهن "
                + "حولكما حولهما حولچ حولج حولو حولهو "
                + "حولى حولكی حوالي حواليا حواليك "
                + "حواليكي حواليها حواليه حوالينا "
                + "حواليكم حواليهم حواليكن حواليكو "
                + "حواليهن حواليكما حواليهما حواليچ "
                + "حواليج حواليهو حوليا حوليك حوليها "
                + "حولينا "
                + "بدون بدونك بدونها بدونه بدوننا بدونكم "
                + "بدونهم بدوني بدونكي بدونكن بدونكو "
                + "بدونهن بدونكما بدونهما بدونچ بدونج "
                + "بدونى بدونهو بدونو بدونما "
                + "جنبك جنبها جنبه جنبنا "
                + "جنبكم جنبهم فوقك فوقها فوقه فوقنا "
                + "فوقكم فوقهم تحتك تحتها تحته تحتنا "
                + "تحتكم تحتهم حولك حولها حوله حولنا "
                + "حولكم حولهم ضدك ضدها ضده ضدنا ضدكم "
                + "ضدهم وراك وراها وراه ورانا وراكم وراهم "
                // 57.8: כל כינויי قدام אחרי ة אינם
                // סמיכות: ليلة قدامكي ליילה קודאמכי
                // (לא לילת קדאמכי), ساعة قدامي סאעה
                + "قدامك قدامها قدامه قدامنا قدامكم قدامهم "
                + "قدامي قدامكي قدامكن قدامكو قدامكوا "
                + "قدامهن قدامكما قدامهما قدامچ قدامج "
                + "قدامو قدامهو "
                // 57.9: כל כינויי عند אחרי ة אינם
                // סמיכות: ليلة عندكي ליילה עינדכי
                // (לא לילת ענדכי), ساعة عندي סאעה
                + "عندك عندها عنده عندنا عندكم عندهم "
                + "عندي عندكي عندكن عندكو عندكوا "
                + "عندهن عندكما عندهما عندچ عندج "
                + "عندو عندهو عندى عندكי "
                // כל כינויי تحت אחרי ة אינם סמיכות:
                // ليلة تحتكي ליילה תחתכי (לא לילת
                // תחתכי), حكاية تحتنا חכאיה תחתנא
                + "تحتك تحتها تحته تحتنا تحتكم تحتهم "
                + "تحتي تحتكي تحتكن تحتكو تحتكوا "
                + "تحتهن تحتكما تحتهما تحتچ تحتج "
                + "تحتو تحتهو تحتى تحتكי "
                // כל כינויי فوق אחרי ة אינם סמיכות:
                // ليلة فوقكي ליילה פוקכי (לא לילת
                // פוקכי), ساعة فوقكي סאעה פוקכי,
                // حكاية فوقي חכאיה פוקי
                + "فوقك فوقها فوقه فوقنا فوقكم فوقهم "
                + "فوقي فوقكي فوقكن فوقكو فوقكوا "
                + "فوقهن فوقكما فوقهما فوقچ فوقج "
                + "فوقو فوقهو فوقى فوقكי "
                // 58.2: כל כינויי جنب אחרי ة אינם
                // סמיכות: ليلة جنبكي ליילה ג׳נבכי
                // (לא לילת ג׳נבכי), ساعة جنبكي סאעה
                // ג׳נבכי, حكاية جنبي חכאיה ג׳נבי
                + "جنبك جنبها جنبه جنبنا جنبكم جنبهم "
                + "جنبي جنبكي جنبكن جنبكو جنبكوا "
                + "جنبهن جنبكما جنبهما جنبچ جنبج "
                + "جنبو جنبهو جنبى جنبكי "
                // 58.3: כל כינויי ضد אחרי ة אינם
                // סמיכות: ليلة ضدكي ליילה דידכי
                // (לא לילת דדכי), حكاية ضدي חכאיה
                // דידי, ساعة ضدها סאעה דידהא
                + "ضدك ضدها ضده ضدنا ضدكم ضدهم "
                + "ضدي ضدكي ضدكن ضدكو ضدكوا "
                + "ضدهن ضدكما ضدهما ضدچ ضدج "
                + "ضدو ضدهو ضدى ضدكי "
                // 58.4: כל כינויי ورا אחרי ة אינם
                // סמיכות: ليلة وراكي ליילה וראכי
                // (לא לילת וראכי), ليلة وراكו ליילה
                // וראכו, حكاية وراها חכאיה וראהא,
                // ساعة وراچ סאעה וראצ׳
                + "وراك وراها وراه ورانا وراكم وراهم "
                + "ورايا وراي وراكي وراكن وراكو وراكوا "
                + "وراهن وراكما وراهما وراچ وراج "
                + "وراو وراهو وراكי "
                // 53.0: תואר־פועל דיאלקטי ויחס+כינוי אחרי ة
                // אינם סמיכות: ليلة خالص/تمام/منيح/كويس/
                // مليح/واجد/هواي/چثير/دغيا/وخا, حكاية اشنو,
                // ساعة كرمالك/مشانك/خلفك/أمامك/ناحيتك/صوبك/
                // تجاهك/قبالك/حيالك (לא לילת/חכאית/סאעת).
                // סמיכות אמיתית נשמרת: حكاية غرامي.
                + "خالص تمام منيح كويس مليح واجد هواي چثير دغيا وخا اشنو "
                // אחרי 53.0: طيب/حاضر/كيفك/شوي אחרי ة אינם סמיכות:
                // كلمة طيب כלמה טייב, ليلة حاضر ליילה חאדר,
                // ساعة كيفك סאעה כיפך, حكاية شوي חכאיה שווי.
                + "طيب حاضر كيفك كيفها كيفه كيفنا كيفكم كيفهم شوي "
                + "كرمال مشان كرمالك كرمالها كرماله كرمالنا كرمالهم كرمالي "
                + "مشانك مشانها مشانه مشانا مشانهم مشاني "
                + "خلفك خلفها خلفه خلفنا خلفهم أمامك أمامها أمامه أمامنا أمامهم "
                + "ناحيتك ناحيتها ناحيته صوبك صوبها صوبه تجاهك تجاهها تجاهه "
                + "قبالك قبالها قباله حيالك حيالها حياله ")
                .contains(" " + nt + " ")) return false;
        // 52.8: עתיד ס־ אחרי ة אינו סמיכות: ليلة سأعود
        // ליילה סאעוד, حكاية سيعود, ساعة ستعود, ليلة سنحبك.
        // שם ב־ס נשאר סמיכות: ليلة سلام לילת סלאם,
        // ساعة سنة, ليلة سيارة (תואר). רק גזע־פועל מוכר
        // אחרי סא/סי/סת/סנ, עם כינוי/דטיב או בלעדיו.
        if (nt.length() >= 4 && nt.charAt(0) == 'س'
                && "اأإيتن".indexOf(nt.charAt(1)) >= 0) {
            String restS = nt.substring(2);
            String[] sStems = {"عود", "رجع", "حب", "غني", "قول",
                "شوف", "سمع", "كتب", "عرف", "مشي", "نام", "لعب",
                "ضحك", "سافر", "فضل", "سهر", "فكر", "حلم", "قدر",
                "صحى", "تكلم", "كون", "جي", "روح", "عدي", "طير",
                "بكي", "نسي", "انسا", "قابل", "سيب", "كلم",
                "استنى", "جيب", "بعت", "ادي", "وري", "عيش",
                "موت", "افتكر", "احب", "اشوف", "اقول", "اسمع",
                "اعرف", "اكتب", "اغني", "ابكي", "امشي", "ارجع",
                "انام", "العب", "اضحك", "اقابل", "اسيب", "انسى",
                "اسافر", "افضل", "اسهر", "افكر", "احلم", "اقدر",
                "استنى", "اصحى", "اتكلم", "اكون", "اجي", "اروح"};
            for (String bs : sStems) {
                if (restS.equals(bs)) return false;
                if (restS.startsWith(bs)
                        && restS.length() > bs.length()) {
                    String sufS = restS.substring(bs.length());
                    if ((" ها هم هن نا ني كم كن كو كي ك ه ي "
                            + "لك لي لها له لنا لهم لكم هالك هالي "
                            + "هالها هوله هولها ").contains(
                            " " + sufS + " ")) return false;
                }
            }
        }
        if (nt.length() > 2 && nt.charAt(0) == 'و'
                && (" انزلي اسمعي قولي تعالي ارجعي امشي نامي اقعدي "
                    + "اصبري طيري غني انزل اسمع تعال ارجع امش اقعد اصبر ")
                    .contains(" " + nt.substring(1) + " ")) return false;
        // 48.9: תיאום ו/ف + מיודע אינו סמיכות:
        // والساعة والسلام, ليلة والحب (לא סאעת/לילת)
        if (nt.length() > 3 && (nt.charAt(0) == 'و' || nt.charAt(0) == 'ف')
                && nt.substring(1).startsWith("ال")) return false;
        // תיאום ו/ف + שם מוכר אינו סמיכות: ساعة وساعتين סאעה
        // וסאעתין, ليلة وحبيبي ליילה וחביבי, حكاية وقلبي חכאיה
        // וקלבי (לא סאעת/לילת/חכאית). ו/ف שורשית נשמרת:
        // لحظة وداع לחזת ודאע, صورة وجهها, حكاية وقتها,
        // ليلة وحدة/وردة, كلمة وصال, صورة فؤادها.
        if (nt.length() >= 3 && (nt.charAt(0) == 'و'
                || nt.charAt(0) == 'ف')
                && dictLookup(nt) == null
                // שם זמרת ב־و שורשית אינו תיאום: ليلة وهبة
                // לילת והבה (לא ליילה והבה מ־و+هبة), כמו ليلة وردة.
                && !SINGER_NAMES.contains(" " + nt + " ")
                && !nt.startsWith("وجه") && !nt.startsWith("وعد")
                && !nt.startsWith("وقت") && !nt.startsWith("ورد")
                && !nt.startsWith("ولد") && !nt.startsWith("وطن")
                && !nt.startsWith("وفا") && !nt.startsWith("ودا")
                && !nt.startsWith("وحد") && !nt.startsWith("وصا")
                && !nt.startsWith("وجو") && !nt.startsWith("ورق")
                && !nt.startsWith("ولاد") && !nt.startsWith("فؤاد")
                && !nt.startsWith("فجر") && !nt.startsWith("فرح")
                && !nt.startsWith("فكر") && !nt.startsWith("فقد")
                // 53.8: فرقة פ שורשית היא שם כנסמך, לא פ+رقة:
                // ليلة فرقة לילת פרקה, قصة فرقة קצת, حكاية
                // فرقتها חכאית פרקתהא (לא ליילה/קצה/חכאיה).
                && !nt.startsWith("فرقة") && !nt.startsWith("فرقته")
                && !nt.startsWith("فنا")) {
            String restW = nt.substring(1);
            // דואל ـتين: وصورتين/وقصتين/وساعتين תיאום, לא סמיכות
            boolean dualW = restW.endsWith("تين")
                    && restW.length() >= 5
                    && dictLookup(restW.substring(0,
                            restW.length() - 3) + "ة") != null;
            // 53.4: תיאום קצר ساعة وحب/ليلة وكل, וגם וطول/ورام:
            // ليلة وطول العمر ליילה וטול, غزة ورام الله עזה וראם.
            if (dualW || dictLookup(restW) != null
                    || decompose(restW) != null
                    || restW.equals("طول") || restW.equals("رام")
                    // אחרי 53.4: תיאום שבר אינו סמיכות:
                    // ساعة ونص סאעה ונץ, ليلة ونص, كلمة وربع,
                    // حكاية وتلت (לא סאעת/לילת/כלמת/חכאית).
                    || (" نص ربع تلت ثلث خمس سدس سبع تمن تسع عشر "
                        .contains(" " + restW + " "))) {
                return false;
            }
        }
        // ראש עם תחילית: וسميرة/وعزيزة כמו سميرة/عزيزة,
        // والساعة כמו الساعة מיודע. ו/פ שורשית אינה נחתכת:
        // وحيدة/فاطمة/وردة/فريدة אינן حيدة/اطمة/ردة/ريدة.
        String curBase = constructBase(cur);
        String ntBase = constructBase(nt);
        // 54.0: שם ב־ة + שם־משפחה מיודע אינו סמיכות:
        // عائشة المرطة עאישה אלמרטה, سلامة العبد الله
        // סלאמה אלעבד אללה, محمد جمعة خان ג׳מעה ח׳אן.
        // צר: רק ראשי־שם מוכרים לפני משפחה מוכרת; סמיכות
        // אמיתית נשמרת: بهية المساكن בהיית, هالة القمر
        // האלת, عزيزة الحب עזיזת.
        if (curBase != null
                && (" عائشة سلامة جمعة ").contains(" " + curBase + " ")
                && (" المرطة العبد خان ").contains(" " + nt + " ")) {
            return false;
        }
        // 54.0: كاينة קיום, לא ראש סמיכות: كاينة حب כאינה חוב.
        if (curBase != null && (curBase.equals("كاينة")
                || curBase.equals("كاينه"))) return false;
        // 54.0: قهوة الصبح קהוות אצבח סמיכות אמיתית;
        // بكره الصبح בוכרה אצבח נשאר בלי סמיכות למטה.
        if (curBase != null && curBase.equals("قهوة")
                && nt.equals("الصبح")) return true;
        // 53.8: חזרה על אותה מילה אינה סמיכות כפי ששרים:
        // سنة سنة סנה סנה, لحظة لحظة לחזה לחזה, نجمة نجمة,
        // شمعة شمعة, أغنية أغنية, مدينة مدينة (לא סנת/לחזת/
        // נג׳מת/שמעת/אוע׳נית/מדינת). גם בכתיב ה״א: سنة سنه.
        // סמיכות אמיתית נשמרת: ليلة الليالي לילת, سنة السنين
        // סנת, حكاية حكايتها חכאית, ليلة ليلتها לילת.
        if (curBase != null && ntBase != null) {
            String curEq = curBase.endsWith("ه")
                    ? curBase.substring(0, curBase.length() - 1)
                            + "ة" : curBase;
            String ntEq = ntBase.endsWith("ه")
                    ? ntBase.substring(0, ntBase.length() - 1)
                            + "ة" : ntBase;
            if (curEq.equals(ntEq)) return false;
            // גם עם תחילית ו/פ על החזרה: وليلة ليلة ולילה
            // ליילה, وكلمة كلمة וכלמה כלמה, فحكاية حكاية
            // פחכאיה חכאיה (לא ולילת/וכלמת/פחכאית). סמיכות
            // אמיתית נשמרת: وليلة حب ולילת חוב, وكلمة سر וכלמת.
            if (curEq.length() > 2
                    && (curEq.charAt(0) == 'و'
                        || curEq.charAt(0) == 'ف')
                    && curEq.substring(1).equals(ntEq)) {
                return false;
            }
        }
        // 52.3: פועל־עבר+ها אחרי ة אינו כינוי־שייכות:
        // حيلة كتبها חילה כתבהא (פריד, חכאית גרמי), صورة
        // كتبها צורה, حكاية شافها חכאיה, قصة حبها קצה,
        // ساعة عرفها סאעה, كلمة سمعها כלמה, غنوة سمعها
        // ע׳נוה. שם ـة+ها נשאר סמיכות: حكاية صورتها/بيتها.
        if (nt.endsWith("ها") && nt.length() > 3) {
            String pastStem = nt.substring(0, nt.length() - 2);
            if ((" كتب شاف حب عرف سمع حس قابل نسي غنى رسم "
                    + "عمل قضى ذكر ظلم جرح سامح ودع عذب عشق "
                    + "كلم حكى نادى نده تمنى اشتاق احتاج افتكر "
                    + "شعر تألم تعذب تحمل صبر عذر غفر رحم كره "
                    + "هوى سافر فضل فكر حلم قدر استنى صحى تكلم "
                    + "كان لعب ضحك سأل رأى بدأ انتهى قال شفت "
                    + "حبيت غنيت بكيت عشت قلت جيت رحت شربت "
                    + "رقصت سهرت نطرت عذبت تعبت نمت قعدت وقفت "
                    + "مشيت رجعت طلعت نزلت فات ضاع غاب خلص "
                    + "أكل لبس ودع أخذ أكلها ")
                    .contains(" " + pastStem + " ")) {
                return false;
            }
        }
        // 52.3: דואל ـتين מאותו גזע אינו סמיכות:
        // سنة سنتين סנה סנתין, ليلة ليلتين ליילה לילתין,
        // كلمة كلمتين כלמה כלמתין, ساعة ساعتين סאעה
        // סאעתין, مرة مرتين מרה מרתין.
        if (curBase != null && curBase.length() >= 3
                && (curBase.endsWith("ة") || curBase.endsWith("ه"))
                && nt.endsWith("تين") && nt.length() >= 5) {
            String curStem = curBase.substring(0,
                    curBase.length() - 1);
            String dualStem = nt.substring(0, nt.length() - 3);
            if (curStem.equals(dualStem)) return false;
        }
        // 52.3: מספר + عشرين/تلاتين אינו סמיכות:
        // تلاتة عشرين תלאתה ועשרין, خمسة عشرين ח׳מסה ועשרין.
        if (curBase != null
                && (" تلاتة ثلاثة أربعة اربعة خمسة ستة سبعة "
                        + "تمانية ثمانية تسعة عشرة ")
                        .contains(" " + curBase + " ")
                && (" عشرين تلاتين ثلاثين أربعين اربعين "
                        + "خمسين ستين سبعين تمانين ثمانين تسعين ")
                        .contains(" " + nt + " ")) {
            return false;
        }
        // ראש עאל־ (على+ال) אינו סמיכות: عالضيعة حبيبي,
        // عالغربة وبلادك — לא עאדייעת/עאלע׳רבת.
        if (curBase != null && curBase.startsWith("عال")
                && curBase.length() >= 5
                && dictLookup(curBase) == null) return false;
        // بـ + שם אינו סמיכות: زهرة بتشرين זהרה בתשרין.
        // אבל بيت+כינוי שם בסמיכות: حكاية بيتها חכאית ביתהא.
        if (nt.length() >= 4 && nt.charAt(0) == 'ب'
                && !nt.startsWith("بال")
                && !(" بيتي بيتها بيتنا بيتكم بيتكو بيته بيتك "
                    + "بيتكن بيتهن بيتهم ").contains(" " + nt + " ")
                && dictLookup(nt) == null
                && dictLookup(nt.substring(1)) != null) return false;
        // ראש־מספר אינו סמיכות ة: مائة سنة מאה סנה
        // (לא מאת), مية سنة מית סנה נשמר בביטוי.
        if (curBase != null && (" مائة مية ميت ألف الف مليون مليار "
                .contains(" " + curBase + " "))) return false;
        // مرة תואר־פועל "פעם": شي مرة ارجعيلي, آخر مرة سوا
        if (curBase != null && curBase.equals("مرة")
                && (" سوا ارجعيلي تعاليلي ارجعلي تعاللي "
                        .contains(" " + nt + " "))) return false;
        // 50.5: תואר־זמן בה״א/ة אינו ראש סמיכות:
        // بكره الصبح בוכרה אצבח (לא בוכרת), لسه النهارده ליסה.
        if (curBase != null && (" بكره بكرا بكرة لسه لسا النهارده دلوقتي "
                // 51.1: كفاية תואר־פועל כפי ששרים: يا قلبي كفاية دق
                // כפאיה דק, كفاية الحب כפאיה אלחוב (לא כפאית).
                + "كفاية كفايه "
                // שאלה/תואר־פועל בה״א אינם ראש סמיכות לפני ال:
                // ايه الحكاية איה אלחכאיה (לא אית), ليه الحكاية,
                // فيه الحب פיה, كده الليلة כדה (לא כדת).
                + "ايه إيه ليه فيه كده كدا ايوه أيوه ")
                .contains(" " + curBase + " ")
                // فيه: ה־ف שורשית, curBase חותך אותה ל־يه.
                || (cur != null && (" ايه إيه ليه فيه كده كدا ايوه أيوه "
                        .contains(" " + cur + " ")))) return false;
        // شوية לפני מיודע אינה סמיכות (شوية الحب שוויה אלחוב),
        // אבל לפני שם לא־מיודע כן (شوية حب שווית חוב).
        if (curBase != null && curBase.equals("شوية")
                && nt.startsWith("ال")) return false;
        // עַאל־ (على+ال) אחרי ة אינו שם בסמיכות:
        // يا واردة عالعين וארדה עלעין (לא וארדת),
        // ليلة عالبال ליילה עלבאל. عالم (עולם) במילון נשאר.
        if (nt.startsWith("عال") && nt.length() >= 5
                && dictLookup(nt) == null) {
            String rest = nt.substring(3);
            if (rest.length() >= 2 && (dictLookup(rest) != null
                    || decompose(rest) != null
                    // عالبال: بال אינו במילון, אבל אורך 6+ אינו
                    // שם־נקבה ב־عال (عالمة בת 5 נשארת סמיכות).
                    || nt.length() >= 6)) return false;
        }
        // 49.5: ראש סמיכות לא מקבל ה״א הידיעה: الحياة حب =
        // אלחייאת חוב (נשוא), לא אלחייאת־חוב.
        if (curBase != null && curBase.startsWith("ال")) return false;
        // 52.4: גם بال/لل + שם־ة מיודע אינו ראש סמיכות:
        // بالثانية غيابك בת׳אניה ע׳יאבך (אום כולתום, לא
        // בת׳אנית), بالحكاية غرامي בלחכאיה, للكلمة معنى
        // ללכלמה, للزهرة عطر לזהרה. بالغة שורשית נשמרת:
        // הגזע אחרי بال/لل חייב להיות שם־ة מוכר.
        if (curBase != null) {
            String curDef = curBase;
            if (curDef.length() > 4 && (curDef.charAt(0) == 'و'
                    || curDef.charAt(0) == 'ف')
                    && (curDef.substring(1).startsWith("بال")
                        || curDef.substring(1).startsWith("لل"))) {
                curDef = curDef.substring(1);
            }
            if ((curDef.startsWith("بال") || curDef.startsWith("لل"))
                    && curDef.length() >= 6) {
                String defStem = curDef.substring(
                        curDef.startsWith("بال") ? 3 : 2);
                if (defStem.endsWith("ة") || defStem.endsWith("ه")) {
                    String defTa = defStem.endsWith("ه")
                            ? defStem.substring(0,
                                    defStem.length() - 1) + "ة"
                            : defStem;
                    if (dictLookup(defTa) != null
                            || dictLookup("ال" + defTa) != null
                            || decompose(defTa) != null) {
                        return false;
                    }
                }
            }
        }
        // 50.2: מבני, לא רשימה: פועל־עבר+ها/تني/تنا אינו
        // כינוי־שייכות (صورة رسمتها, حاجة عملتها, ليلة قضيتها),
        // וביטוי־יחס بال/لل אינו שם בסמיכות (ليلة بالحب).
        // 51.9: שם ـة+ها/بيت+כינוי כן סמיכות: حكاية بيتها,
        // حكاية صورتها/ليلتها/حكايتها/ساعتها/زهرتها/قصتها.
        String nounTaHaList = " بيتها صورتها كلمتها ليلتها حكايتها وقتها "
                + "ساعتها زهرتها وردتها نجمتها مدينتها قصتها فرحتها "
                + "بدايتها نهايتها ضحكتها نظرتها سيرتها سهرتها "
                + "رقصتها غنوتها لحظتها سلامتها حقيقتها سعادتها "
                + "كرامتها دولتها لعبتها أغنيتها اغنيتها حاجتها "
                + "سنتها مرتها قمرتها شمستها مدرستها حديقتها "
                + "غابتها ملكتها أميرتها سلطانتها عروستها "
                // 53.8: שם ـة+הא נוסף כנסמך הוא סמיכות, לא
                // פועל עבר+ها: حكاية شمعتها/جزيرتها/فكرتها/
                // نغمتها/رحلتها/عودتها/طبيعتها חכאית, قصة
                // ساحتها/قلعتها/مملكتها/فرقتها/مطربتها קצת,
                // ليلة مغنيتها/شاعرتها/فنانتها/كاتبتها לילת.
                + "شمعتها جزيرتها فكرتها نغمتها رحلتها عودتها "
                + "طبيعتها ساحتها قلعتها مملكتها فرقتها مطربتها "
                + "مغنيتها شاعرتها فنانتها كاتبتها عازفتها "
                + "ملحنتها ممثلتها رسامتها "
                // 54.5: שם ـة+הא נוסף כנסמך הוא סמיכות, לא
                // פועל עבר+ها: حكاية غربتها/وحشتها/هجرتها/
                // حفلتها/جلستها/زيارتها/بركتها/وليمتها/
                // تنهيدتها חכאית, قصة أزمتها/معركتها/ثورتها
                // קצת, كلمة دعوتها/صلاتها/توبتها כלמת.
                + "غربتها وحشتها هجرتها خيبتها أزمتها معركتها "
                + "جلستها زيارتها بركتها وليمتها تنهيدتها "
                + "حرقتها حسرتها صدمتها محنتها فتنتها هزيمتها "
                + "رجعتها سفرتها قعدتها عزومتها ضيافتها "
                + "مقابلتها ملامتها شفاعتها طاعتها مغفرتها "
                + "حفلتها ثورتها دعوتها صلاتها توبتها لوعتها "
                + "عبادتها "
                // 54.8: שם+כינוי כנסמך הוא סמיכות:
                // حكاية بنتها חכאית בנתהא (לא חכאיה),
                // قصة بنتنا קצת בנתנא, حكاية بيوتها
                // חכאית ביותהא, ساعة بناتها סאעת בנאתהא.
                + "بنتها بنتنا بيوتها بناتها ";
        boolean nounTaHa = nounTaHaList.contains(" " + nt + " ");
        // שם ـة+כינוי כנסמך הוא סמיכות אמיתית, לא פועל עבר+ها:
        // قصة حياتها/حياتنا קצת חייאתהא/חייאתנא (לא קצה),
        // قصة محبتها/حريتها/أمنيتها/هديتها/هويتها/وفاتها/
        // صلاتها/نجاتها/قضيتها קצת. ריבוי ـات+כינוי תמיד שם:
        // قصة كلماتها/ذكرياتها/حكاياتها/بناتها/أخواتها קצת.
        // גם צורת ـنا/ـني/ـلك של שם ברשימה: قصة صورتنا/ليلتنا/
        // ساعتنا קצת. פועל עבר נשאר חסום: قصة رسمتها/عملتها/
        // غنيتها קצה (לא קצת).
        if (!nounTaHa && (nt.endsWith("تها") || nt.endsWith("تنا")
                || nt.endsWith("تني") || nt.endsWith("تلك"))) {
            String taStem = nt.substring(0, nt.length() - 3);
            nounTaHa = (" حيا محب حري أمني هدي هوي وفا صلا نجا قضي ")
                    .contains(" " + taStem + " ")
                    || (nt.length() >= 6
                        && (nt.endsWith("اتها") || nt.endsWith("اتنا")
                            || nt.endsWith("اتني")
                            || nt.endsWith("اتلك")))
                    || nounTaHaList.contains(" "
                            + nt.substring(0, nt.length() - 2)
                            + "ها ");
        }
        if (!nounTaHa && (nt.endsWith("تها") || nt.endsWith("تني")
                || nt.endsWith("تنا") || nt.endsWith("تلك")
                || nt.startsWith("بال") || nt.startsWith("لل")
                || (curBase != null && curBase.equals("هواية")))) {
            // هواية לפני פועל = "מאוד", לא ראש סמיכות;
            // אבל هواية العمر (תחביב) כן סמיכות לפני ال.
            if (!(curBase != null && curBase.equals("هواية")
                    && nt.startsWith("ال"))) return false;
        }
        // תואר נקבי בראש אינו סמיכות לפני שם רגיל:
        // دنيا غريبة دنيا ע׳ריבה, كبيرة بنت כבירה.
        // לפני כינוי־שייכות כן: عزيزة قلبي עזיזת קלבי.
        boolean possNext = false;
        for (String suf : new String[]{"ها", "هم", "نا",
                "كم", "ك", "ي", "ه"}) {
            if (nt.endsWith(suf)
                    && nt.length() > suf.length() + 1) {
                String stem = nt.substring(0,
                        nt.length() - suf.length());
                // دنيا אינה כינוי־שייכות: גזע קצר מדי
                if (stem.length() >= 3
                        && (dictLookup(stem) != null
                            || (" حبيبت أولاد اولاد ")
                                    .contains(" " + stem + " "))) {
                    possNext = true;
                }
            }
        }
        if (curBase != null && !possNext) {
            String curTa = curBase.endsWith("ه")
                    ? curBase.substring(0, curBase.length() - 1) + "ة"
                    : curBase;
            // حارة الزيتون היא שכונה בסמיכות, לא "חמה"
            // תואר־נקבה + שם מיודע רגיל הוא סמיכות כפי ששרים:
            // حلوة الحلوات חילות אלחלואת, جميلة الجميلات
            // ג׳מילת אלג׳מילאת, كبيرة البنات כבירת אלבנאת,
            // كريمة القوم כרימת אלקום, عزيزة الحب עזיזת אלחוב,
            // طويلة الشعر טוילת אשער. תואר מיודע אחריו אינו
            // סמיכות: كبيرة الجميلة כבירה אלג׳מילה, וגם לא
            // לפני שם לא־מיודע: كبيرة بنت כבירה בינת.
            if (ADJECTIVES.contains(" " + curTa + " ")
                    && !(nt.startsWith("ال")
                        && !isDefiniteAdjective(nt))) return false;
        }
        // 52.1: פועל ـون ושלילת־ציווי מת...ש אחרי ة אינם
        // סמיכות: ليلة بيروحون ליילה בירוחון, ساعة متقولش
        // סאעה מתאולש. שם ב־ون (قانون/مجنون) לא נכנס.
        if (nt.length() >= 5 && nt.endsWith("ون")
                && (nt.startsWith("بي") || nt.startsWith("بت")
                    || nt.startsWith("بن") || nt.startsWith("ي")
                    || nt.startsWith("ت") || nt.startsWith("ن"))) {
            return false;
        }
        if (nt.length() >= 5 && nt.startsWith("مت")
                && nt.endsWith("ش")) return false;
        // כינוי־רמז/זיקה, שלילה, שאלה ותואר־פועל אינם שם בסמיכות:
        // ليلة اللي, حكاية هذا, صورة ذلك, كلمة مش, ليلة ليه,
        // حكاية خلاص, صورة ده, ساعة هلق, كلمة يعني, ليلة هيك.
        // תואר־פועל وحدا/وحدي/مبارح/دايما אחרי ة אינו סמיכות:
        // عايشة وحدا עאישה וחדא, ليلة مبارح ליילה מבארח,
        // حكاية دايما חכאיה דאימן (לא עאישת/לילת/חכאית).
        // وحدة שם־עצם אינו נכנס: سמיכות אמיתית נשמרת.
        // כינוי־רמז נקבי/רחוק ושלילת קיום אחרי ة אינם סמיכות:
        // ليلة هذي/هادي ליילה (לא לילת), حكاية أولئك חכאיה,
        // ليلة مافي/مافيش/مفيهاش ליילה, حكاية مفي/مفيهوش חכאיה.
        // مفيش/ماكو כבר היו; مافي בכתיב מחובר חסר היה.
        String notConstruct = " أما إما طول هذا هذه ذلك تلك هؤلاء هادا هيدا هيدي هاي هاد ده دول هدول هول هيدول هكذا مين كيفاش علاش الحين إلا الا منين اللي يللي يلي الذي التي الذين اللواتي اللاتي مش مو مفيش ماكو ليه ليش فين وين امتى إمتى متى ازاي إزاي ايه إيه شو كيف قديش منو شنو شلون هلق هلأ دلوقتي دابا هسه هسة توا خلاص يعني ماشي يلا هيك هون هونيك هناك هنا برا جوا قدام ورا بدري كمان برضه احنا إحنا انتو إنتو هما ولا نفسي وحدا وحدي وحدك وحده وحدها وحدنا وحدكم وحدكن وحدكو وحدهم لوحدي لوحدك لوحده لوحدها لوحدنا مبارح دايما دايماً دائما دائماً "
                + "هذي هادي أولئك مافي مافيش مفي مافيه مفيهوش مفيهاش مافيهاش ";
        if (notConstruct.contains(" " + nt + " ")
                || notConstruct.contains(" " + ntBase + " ")) return false;
        // نسمة الصبح/الضهر/العشا סמיכות אמיתית, לא זמן:
        // نسמת אצבח (כמו نسمة الصباح נסמת אצבאח).
        // ساعة الصبح/ليلة الصبح נשארות בלי סמיכות.
        // 53.8: גם שם־תמונה/بداية/نهاية לפני זמן מיודע הוא
        // סמיכות: نجمة الصبح נג׳מת אצבח, وردة الصبح ורדת,
        // زهرة الليلة זהרת, بسمة اليوم בסמת, شمعة الضهر שמעת,
        // دمعة العشا דמעת, ضحكة الصبح, نظرة الليلة, همسة اليوم,
        // لمسة الضهر, غنوة العشا, قمرة الصبح, بداية اليوم בדאית,
        // نهاية الليلة נהאית. זמן+זמן נשאר בלי סמיכות:
        // ساعة الصبح סאעה אצבח, ليلة اليوم ליילה אליום,
        // حكاية الليلة חכאיה אללילה, قصة اليوم, كلمة الصبح.
        if (curBase != null
                && (" نسمة نجمة وردة زهرة بسمة شمعة دمعة ضحكة "
                        + "نظرة همسة لمسة غنوة قمرة بداية نهاية ")
                    .contains(" " + curBase + " ")
                && (" الصبح الضهر الظهر العشا العشاء اليوم الليلة ")
                    .contains(" " + nt + " ")) return true;
        // 51.9: זמן מיודע/מודאלי/סיבה אחרי ة אינם סמיכות:
        // ليلة اليوم ליילה אליום, حكاية الليلة חכאיה אללילה,
        // ساعة الصبح סאעה אצבח, ليلة الضهر, حكاية العشا,
        // حكاية يمكن חכאיה ימכן, ليلة بدها/بدو, ساعة بدكن,
        // حكاية عشانك/علشانك, ليلة بعدين/قبلين, هييجي/حييجي.
        // ليلة الجمعة נשארת סמיכות (לילת אלג׳ומעה).
        if ((" اليوم الليلة الصبح الضهر الظهر العشا العشاء "
                + "يمكن بدها بدو بدكن بدهن بدكم بدكو بدكي "
                + "عشان علشان عشانك عشانها عشانهم عشاننا عشانكم "
                + "علشانك علشانها علشانهم علشاننا علشانكم "
                + "بعدين قبلين هييجي حييجي هتيجي حتيجي ييجي "
                + "لازم ضروري يمكنش ممكن ").contains(" " + nt + " ")) {
            return false;
        }
        // 51.9: פועל רבים ـوا אחרי ة אינו סמיכות, בהווה بـ
        // ובעבר: ليلة بيغنوا/بيرجعوا/بيحبوا/بيشوفوا,
        // ليلة رجعوا, حكاية سافروا/قالوا, ليلة شافوا/عرفوا,
        // حكاية كتبوا/مشيوا, ليلة جابوا. שם ב־وا קצר
        // (هوا/دوا/سوا) אינו נכנס: גזע 3+ אותיות.
        if (nt.endsWith("وا") && nt.length() >= 5) {
            String stemWa = nt.substring(0, nt.length() - 2);
            if (stemWa.length() >= 3
                    && (nt.startsWith("بي") || nt.startsWith("بت")
                        || nt.startsWith("بن")
                        || dictLookup(stemWa) != null
                        || decompose(stemWa) != null
                        || (" رجع سافر قال شاف كتب عرف مشي جاب غني "
                            + "نام لعب ضحك سمع قابل حب سيب استنى "
                            + "صبر راح جا فات ضاع غاب خلص وقف قعد "
                            + "طلع نزل سهر بكى رقص شرب أكل لبس "
                            + "ودع جرح ظلم سامح عذر غفر رحم كره "
                            + "عشق هوى حكى نادى نده تمنى اشتاق "
                            + "احتاج افتكر حس شعر تألم تعذب تحمل "
                            + "يغني يرجع يحب يشوف يقول يسمع يكتب "
                            + "يلعب يضحك ينام يروح يجي يسافر يفضل "
                            + "يسهر يفكر يحلم يقدر يستنى يصحى "
                            + "يتكلم يكون يبكي يمشي يقابل يسيب "
                            + "ينسى يودع يجرح يظلم يكلم يحكي ينادي "
                            + "ينده يتمنى يشتاق يحتاج يفتكر يحس "
                            + "يشعر يتألم يتعذب يتحمل يصبر يسامح "
                            + "يعذر يغفر يرحم يكره يعشق يهوى ")
                            .contains(" " + stemWa + " "))) {
                return false;
            }
        }
        // 51.9: עבר ـت+כינוי אחרי ة אינו כינוי־שייכות:
        // حكاية عرفتك/سمعتك/كتبتك/نسيتك/عشقتك/جرحتك/سامحتك,
        // ليلة حبيتك/قابلتك/غنيتك/ذكرتك/ظلمتك/ودعتك/عذبتك.
        // שם ـة+כינוי נשאר סמיכות: حكاية حكايتك, صورة صورتك,
        // ساعة ساعتك — רק גזעי־פועל חסומים, לא כל ـتك.
        {
            String[] pastPron = {"تك", "ته", "تها", "تهم", "تهن",
                "تكم", "تكن", "تكو", "تكي"};
            String pastStems = " عرفت حبيت سمعت قابلت كتبت غنيت "
                + "نسيت ذكرت عشقت ظلمت جرحت ودعت سامحت عذبت "
                + "تعبت شفت قلت جيت رحت عشت نمت قعدت وقفت "
                + "مشيت رجعت طلعت نزلت سهرت بكيت ضحكت لعبت "
                + "رقصت شربت أكلت لبست كلمت حكيت ناديت ندهت "
                + "تمنيت اشتقت احتجت افتكرت حسيت شعرت تألمت "
                + "تعذبت تحملت صبرت عذرت غفرت رحمت كرهت هويت "
                + "سافرت فضلت فكرت حلمت قدرت استنيت صحيت "
                + "تكلمت كنت لعبت ضحكت سألت رأيت بدأت انتهيت ";
            for (String pp : pastPron) {
                if (nt.endsWith(pp) && nt.length() > pp.length()) {
                    String stemPast = nt.substring(0,
                            nt.length() - pp.length() + 1);
                    if (pastStems.contains(" " + stemPast + " ")) {
                        return false;
                    }
                }
            }
        }
        // 51.1: ציווי/הווה/דיאלקט/זמן/מספר אחרי ة אינם סמיכות:
        // يا طيرة طيري טירה טירי, ليلة تعالي ליילה תעאלי,
        // ساعة اسمعيني סאעה אסמעיני, ليلة يكتب ליילה יכתב,
        // حكاية شكون חכאיה שכון, ساعة ستة סאעה סתה,
        // ليلة عم/رح/بدي, حكاية النهارده/امبارح/بكره.
        if ((" اسمع شوف قول تعال ارجع امش نام اقعد اصبر خليك غن "
                + "خد سيب افتكر انسى سامح كلم اسمعي شوفي قولي تعالي "
                + "ارجعي امشي نامي اقعدي اصبري خليكي غني طيري "
                + "اسمعيني شوفيني قوليني كلميني حبيني عرفيني "
                + "سامحيني انساني افتكريني خديني سيبيني غنيلي "
                + "احكيلي اكتبلي ابعتلي جيبلي هاتلي قوليلي "
                // ציווי נוסף אחרי ة אינו סמיכות:
                // ليلة ابعت ליילה אבעת, حكاية جيب חכאיה
                // ג׳יב, ساعة هات סאעה האת, ابعتي/جيبي/
                // هاتي/ابعتوا/هاتوا. جيب כיס נשאר שם
                // כשהוא נסמך במילון בהקשר אחר.
                + "ابعت جيب هات ابعتي جيبي هاتي ابعتوا "
                + "جيبوا هاتوا "
                // 53.0: ציווי+כינוי אחרי ة אינו סמיכות:
                // ليلة اقف/استناني/حبني/سامحني/اغفرلي,
                // حكاية كلمني/شوفني/عرفني/خدني/سيبني.
                + "اقف اقفي اقفوا استناني استنوني حبني سامحني اغفرلي "
                + "كلمني شوفني عرفني خدني سيبني حبوني سامحوني كلموني "
                + "اسمعوني شوفوني عرفوني خدوني سيبوني اغفرولي "
                + "تدلل تدللي يتدلل تتدلل دلعني دلعك دلعها دلعهم دلعنا "
                // אחרי 53.0: ציווי+ני/דטיב אחרי ة אינו סמיכות:
                // ليلة رجعني/علمني/قربني/فكرني/طمني/فرحني,
                // حكاية قوليلها/غنيلها/ابعتلها/جيبلها/هاتلها.
                + "رجعني علمني قربني بعدني فكرني صحيني غطيني طمني "
                + "فرحني زعلني تعبني جرحني ظلمني قابلني استقبلني "
                + "جيبني ارسمني غنيني قوليلها غنيلها ابعتلها جيبلها هاتلها "
                // 51.2: ציווי רבים אחרי ة אינו סמיכות:
                // حكاية اسمعوا/ليلة غنوا/ساعة اصبروا
                + "اسمعوا شوفوا قولوا غنوا تعالوا ارجعوا ناموا "
                + "العبوا اضحكوا كلموا حبوا سيبوا استنوا اصبروا "
                + "عدت بدت صارت ظلت "
                // אחרי 53.0: בינוני רבים ـين אחרי ة אינו סמיכות:
                // ليلة عايزين/راجعين/فاكرين/مشتاقين/زعلانين/
                // فرحانين/خايفين/مسافرين/عايشين (לא לילת).
                + "عايزين عاوزين راجعين فاكرين مشتاقين زعلانين فرحانين "
                + "خايفين قلقانين محتارين مستعدين جاهزين مشغولين قاعدين "
                + "واقفين صاحيين غايبين حاضرين مسافرين رايحين جايين "
                + "عايشين ميتين سهرانين "
                + "يكتب تكتب يمشي تمشي يرجع ترجع يسمع تسمع يعرف "
                + "تعرف يروح تروح يجي تجي يبكي تبكي يغني تغني "
                + "يضحك تضحك يلعب تلعب ينام تنام يسافر تسافر يفضل "
                + "تيجي ييجي ارجعيلي تعاليلي "
                + "تفضل يسهر تسهر يفكر تفكر يحلم تحلم يقدر تقدر "
                + "يستنى تستنى يصحى تصحى يتكلم تتكلم يكون تكون يحب "
                + "تحب يشوف تشوف يقول تقول نكتب نمشي نرجع نسمع "
                + "نعرف نروح نجي نبكي نغني نضحك نلعب ننام نسافر "
                + "نفضل نسهر نفكر نحلم نقدر نستنى نصحى نتكلم نكون "
                + "نحب نشوف نقول "
                + "شكون واش غادي بزاف برشا ياسر كلش خوش صدك هسه "
                + "باجر عم رح بدي بدك بدنا بدهم النهارده النهاردة "
                + "امبارح إمبارح بكره بكرا بكرة ستة سبعة تمانية "
                + "تسعة عشرة حداشر اتناشر واحدة واحد ست سبع تمان "
                + "تسع عشر ")
                .contains(" " + nt + " ")) return false;
        // פועל/תיאום אחרי ة: ليلة سهرت, حكاية يقول, ساعة تمر,
        // كلمة انقالت, حاجة وعايز — לא סמיכות.
        if ((" سهرت يقول تقول تمر انقالت عايز عاوز راح جاي يمر تدق يحن يروح يجي يبكي يغني تستنى تحلم تفكر تستناك تحلمك "
                .contains(" " + nt + " "))
                || (" سهرت يقول تقول تمر انقالت عايز عاوز "
                .contains(" " + ntBase + " "))) return false;
        // כתיב מצרי בה״א: طويله/جميله הם תארים כמו طويلة/جميلة
        String ntTa = nt.endsWith("ه")
                ? nt.substring(0, nt.length() - 1) + "ة" : nt;
        if (ADJECTIVES.contains(" " + ntTa + " ")) return false;
        // שם פרטי של זמרת + שם משפחה אינו סמיכות: عزيزة جلال,
        // سليمة مراد, وحيدة خليل, فاطمة رشدي, هبة طوجي.
        // هبة الله סמיכות אמיתית, حياة عينيك כינוי־שייכות.
        if (curBase != null && (SINGER_NAMES.contains(" " + curBase + " ")
                || curBase.equals("كرامة"))
                && (" مرسال صبري بسيوني السواس الخوجة "
                    .contains(" " + nt + " "))) return false;
        // שם־משפחה ב־ي אינו כינוי־שייכות: هالة صدقي האלה
        // צדקי (לא האלת), منة شلبي מנה שלבי, مديحة يسري
        // מדיחה יסרי, هبة مجدي הבה מג׳די, سلافة معمار
        // סלאפה מעמאר, عقيلة راتب עקילה ראתב, درة زروق
        // דרה זרוק. כינוי אמיתי נשמר: عزيزة قلبي עזיזת.
        if (curBase != null && SINGER_NAMES.contains(" " + curBase + " ")
                && (" صدقي شلبي يسري مجدي صبري حسني رشدي فوزي "
                    + "حمدي زكي علوي مرسي هنيدي رمزي حلمي سعد "
                    + "معمار راتب زروق طوجي جلال سعيد توفيق "
                    + "سميح عاكف فاخر نور قمر شمس بحر ليل "
                    // 53.3: שם־משפחה נוסף אינו כינוי/סמיכות:
                    // عبلة كامل, زهرة عرفات, خولة مجاهد,
                    // عزيزة ملاك, اصالة نصري (לא עבלת/זהרת/
                    // ח׳ולת/עזיזת/אצאלת).
                    + "كامل عرفات مجاهد ملاك نصري ")
                    .contains(" " + nt + " ")
                && !curBase.equals("نسمة")
                // 54.0: فلة שם־עצם לפני מופשט היא סמיכות
                // כמו نسمة: فلة عمر/نور פלת (לא פלה).
                && !(curBase.equals("فلة")
                    && (" حب عشق قلب عمر روح نور غرام فرح "
                        + "سلام أمل حلم ذكرى ")
                        .contains(" " + nt + " "))) return false;
        // 54.2: שם אישי ב־ة לפני בנת/אבן, ניסבה מיודעת
        // (الـ...ي/ـية) או כינוי מיודע אינו סמיכות:
        // معاوية الأموي מעאויה אלאמוי, عنترة العبسي ענתרה,
        // عبيدة السلماني, قتيبة الباهلي, عكرمة البربري,
        // عيضة المنهالي עידה אלמנהאלי, حفصة/ميمونة/جويرية/
        // رملة/سودة بنت חפצה בנת, عائشة الصديقة עאישה אצדיקה,
        // فاطمة البتول פאטמה אלבתול, سلمة الأكوع סלמה אלאכוע.
        // סמיכות אמיתית נשמרת: زهرة المدائن זהרת אלמדאין,
        // هالة القمر האלת, بهية المساكن בהיית, عزيزة الحب
        // עזיזת, رحمة النبي רחמת אנבי, هالة الحكاية האלת,
        // وردة الأغنية ורדת, حكاية البنت חכאית אלבנת.
        if (curBase != null
                && SINGER_NAMES.contains(" " + curBase + " ")) {
            boolean nounName = curBase.equals("نسمة")
                    || curBase.equals("فلة")
                    || curBase.equals("زهرة")
                    || curBase.equals("وردة");
            if (!nounName && (" بنت ابن ").contains(" " + nt + " ")) {
                return false;
            }
            if ((" البتول الصديقة الأكوع الطاهرة العفيفة الحرة "
                    + "الأبية الصابرة الراضية المرضية الزكية "
                    + "النقية التقية الحبيبة ").contains(" " + nt + " ")) {
                return false;
            }
            if (nt.startsWith("ال") && nt.length() >= 5
                    && (nt.endsWith("ي") || nt.endsWith("ية"))
                    && !(" النبي الحكاية الأغنية الاغنية البداية "
                            + "النهاية الأمنية الهدية القضية الهوية "
                            + "الحرية العدالة الكرامة الحقيقة "
                            + "الإنسانية الجمهورية المسؤولية "
                            + "المغنية المطربة الفنانة الشاعرة "
                            + "الملحنة العازفة الممثلة الكاتبة "
                            + "الرسامة المدرسة ")
                        .contains(" " + nt + " ")) {
                return false;
            }
        }
        if (curBase != null && SINGER_NAMES.contains(" " + curBase + " ")
                && !(curBase.equals("هبة") && nt.equals("الله"))
                && !(curBase.equals("منة") && nt.equals("الله"))
                // نسمة שם־עצם לפני שם־טבע/זמן היא סמיכות:
                // نسمة هوا נסמת הוא, نسمة صيف נסמת ציף,
                // نسمة بحر/ليل/شتا/ربيع/مطر/برد נסמת.
                // نسمة محجوب שם זמרת נשמר (מחג׳וב אינו ברשימה).
                && !(curBase.equals("نسمة")
                    && (" هوا هواء صيف بحر ليل شتا ربيع خريف "
                        + "مطر برد صبح مسا نهار فجر عصر مغرب "
                        + "عشا الصبح الضهر الظهر العشا العشاء "
                        // 54.0: نسمة حب/عشق/قلب נסמת חוב/עשק/קלב,
                        // וגם عمر/روح/نور/غرام/فرح/سلام/أمل/حلم/
                        // ذكرى כמו וردة; نسمة محجوب שם זמרת נשמר.
                        + "حب عشق قلب عمر روح نور غرام فرح "
                        + "سلام أمل حلم ذكرى ")
                        .contains(" " + nt + " "))
                // 54.0: فلة שם־עצם לפני טבע/מופשט היא סמיכות:
                // فلّة حب פלת חוב; فلة عبابسة שם זמרת נשמר
                // (عبابسة אינה ברשימה).
                && !(curBase.equals("فلة")
                    && (" هوا هواء صيف بحر ليل شتا ربيع خريف "
                        + "مطر برد صبح مسا نهار فجر عصر مغرب "
                        + "عشا الصبح الضهر الظهر العشا العشاء "
                        + "حب عشق قلب عمر روح نور غرام فرح "
                        + "سلام أمل حلم ذكرى ")
                        .contains(" " + nt + " "))
                // 53.3: زهرة שם־עצם לפני שם־טבע/מופשט היא
                // סמיכות: زهرة عطر/حب/ياسمين/فل/ربيع זהרת,
                // زهرة الربيع/قلبي זהרת. زهرة عرفات שם זמרת
                // נשמר (ערפאת ברשימת שמות־המשפחה למעלה).
                && !(curBase.equals("زهرة")
                    && (" عطر حب عمر قلب روح نور ليل ربيع صيف "
                        + "شتا خريف مطر برد صبح مسا نهار فجر "
                        + "عصر مغرب عشا هوا هواء بحر ياسمين فل "
                        + "نرجس بنفسج قرنفل رمان ليمون برتقال "
                        + "تفاح عنب زيتون نخيل حديقة بستان غابة "
                        + "صحرا جبل وادي نهر شاطئ ساحل جزيرة "
                        + "مدينة قرية بلد وطن دار بيت قصر ورد "
                        + "غرام فرح سعادة سلام أمل حلم ذكرى ")
                        .contains(" " + nt + " "))
                // 53.9: וردة שם־עצם לפני שם־טבע/מופשט היא
                // סמיכות כמו زهرة/نسمة: وردة ربيع/صيف/شتا/حب/
                // عطر/ياسمين ורדת (לא ורדה). וردة الجزائرية
                // שם זמרת נשמר (ניסבה מיודעת אינה ברשימה).
                && !(curBase.equals("وردة")
                    && (" عطر حب عمر قلب روح نور ليل ربيع صيف "
                        + "شتا خريف مطر برد صبح مسا نهار فجر "
                        + "عصر مغرب عشا هوا هواء بحر ياسمين فل "
                        + "نرجس بنفسج قرنفل رمان ليمون برتقال "
                        + "تفاح عنب زيتون نخيل حديقة بستان غابة "
                        + "صحرا جبل وادي نهر شاطئ ساحل جزيرة "
                        + "مدينة قرية بلد وطن دار بيت قصر ورد "
                        + "غرام فرح سعادة سلام أمل حلم ذكرى ")
                        .contains(" " + nt + " "))
                // رحمة الله/رحمة ربنا סמיכות, رحمة رياض שם זמרת
                && !(curBase.equals("رحمة")
                    && (" الله ربنا ربك ربه ربها ربهم الرحمن "
                        .contains(" " + nt + " ")))
                // 53.6: שם־משפחה שהוא גם שם־עצם רגיל הוא
                // סמיכות לפני שם־ة+כינוי/אללה: سلامة ابتسامتك
                // סלאמת אבתסאמתך, سماحة قلبك, وهبة الله.
                // לפני פועל נשאר שם: طلال سلامة غنى סלאמה.
                && !((" علامة سماحة سلامة وهبة عطية عبابسة ")
                        .contains(" " + curBase + " ")
                    && (nt.equals("الله") || nt.endsWith("تك")
                        || nt.endsWith("تها") || nt.endsWith("تنا")
                        || nt.endsWith("تهم") || nt.endsWith("تكم")))
                && !possNext
                // 52.4: שם־זמרת/תואר־נקבה + שם מיודע רגיל הוא
                // סמיכות כפי ששרים: بهية المساكن בהיית אלמסאכן
                // (פיירוז), عزيزة الحب עזיזת, هالة القمر האלת.
                // שם־משפחה/ניסבה/תואר מיודע אינם סמיכות:
                // سارة الهاني, ماجدة الرومي, وردة الجزائرية,
                // نجاة الصغيرة, فاطمة الزهراء.
                && !(nt.startsWith("ال")
                        && !isDefiniteAdjective(nt))) return false;
        // שם־מקום/ניסבה נקבית אינו ראש סמיכות: إسكندرية, جزائرية
        if (curBase != null && (" إسكندرية اسكندرية الجزائرية جزائرية المصرية مصرية السورية سورية اللبنانية لبنانية الفلسطينية فلسطينية المغربية مغربية التونسية تونسية العراقية عراقية السعودية سعودية "
                .contains(" " + curBase + " "))) return false;
        // מילת־יחס + כינוי אינה שם בסמיכות: حكاية عليه, ليلة إليه,
        // صورة فيه, كلمة منه, ساعة معه (לא חכאית/לילת/צורת)
        if ((" عليه عليها عليهم علينا عليك عليكي إليه إليها إليهم إلينا إليك اليه اليها فيه فيها فيهم فينا فيك فيكي منه منها منهم منا منك منكي مني منكم منهن عنه عنها عنهم عنا عنك عنكي معه معها معهم معنا معك عني معي لديك بيها بيك بيكي بينا بيهم بيكن بيكو بيكم ليك عليك له لها لهم لنا لك لي به بها بهم بنا بك بي لديه لديها حواليه حواليها عندنا عندك عندها عنده عندهم معانا معاك معاكي قدامنا قدامك بيننا بينك بينهم وراها وراه وراك وراكي وراكن وراكو وراكوا وراهن وراكما وراهما وراچ وراج وراو وراهو ورانا وراكم وراهم وراي قدامها عندي قدامي بيني معايا ورايا ليّا ليا فيا بيا عليا جوايا برايا جنبي جمبي فوقي تحتي امبارح إمبارح اتنين إتنين تلاتة أربعة خمسة "
                .contains(" " + nt + " "))) return false;
        // פועל انـ/اتـ אחרי ة אינו סמיכות:
        // حريمة انباكت חרימה, ليلة انكسرت ליילה, حكاية اتقالت חכאיה
        if (nt.length() >= 5
                && (nt.startsWith("ان") || nt.startsWith("ات"))
                && (nt.endsWith("ت") || nt.endsWith("نا"))
                && !(" انسان إنسان انتحار انتظار انكسار انتصار اتحاد اتفاق "
                        .contains(" " + nt + " "))) return false;
        // ו/פ + פועל אינו סמיכות: مرة وجافيني, ليلة وسهرنا,
        // حكاية وقالها, ساعة ومرت, ليلة ويغني (לא מרת/לילת/חכאית).
        // אבל שם עצם ב־و/ف + כינוי הוא סמיכות: صورة وجهها צורת,
        // حكاية وقتها, ليلة وردتها, صورة فؤادها.
        boolean wNounPoss = nt.equals("فتاة") || nt.startsWith("فتيات")
                // אחרי 53.4: ف/ו שורשית בשם זמרת אינה תחילית־
                // פועל: قصيدة فيروز קצידת (לא קצידה), حكاية
                // فايزة/فاطمة/فريدة, ليلة وحيدة/وديعة.
                || (" فيروز فايزة فاطمة فريدة فوزية فضيلة فهيمة "
                    + "فادية فلة فريال فدوى فاتن فاروق وحيدة "
                    + "وديعة وفاء وصال وداد وسام وليد وائل وجيهة "
                    + "ورد وردة وهبة ").contains(" " + nt + " ")
                || nt.startsWith("وجه")
                || nt.startsWith("وعد") || nt.startsWith("وقت")
                || nt.startsWith("ورد") || nt.startsWith("ولد")
                || nt.startsWith("وطن") || nt.startsWith("وفا")
                || nt.startsWith("فؤاد") || nt.startsWith("فجر")
                || nt.startsWith("فرح") || nt.startsWith("فكر");
        if (!wNounPoss && nt.length() >= 4 && (nt.charAt(0) == 'و'
                || nt.charAt(0) == 'ف')) {
            String rest = nt.substring(1);
            if (rest.endsWith("ني") || rest.endsWith("ها")
                    || rest.endsWith("نا") || rest.endsWith("هم")
                    || rest.charAt(0) == 'ي' || rest.charAt(0) == 'ت'
                    || (" مرت ضحكت كتبت سمعت عرفت رجعت وقفت مشيت نمت قعدت راحت جات فاتت ضاعت غابت خلصت "
                            .contains(" " + rest + " "))) return false;
        }
        // פועל עבר נקבה/פועל+نا אינו סמיכות, גם אם במילון:
        // ضحكة ضحكت, ليلة كتبت, حكاية انظلمنا (לא דחקת/לילת/חכאית)
        if (((" ضحكت كتبت سمعت عرفت قابلت رجعت طلعت نزلت قعدت بدأت انتهت فاتت ضاعت غابت دبلت راحت جات مرت خلصت وقفت مشيت نمت شفت حبيت غنيت بكيت نسيت عشت قلت جيت رحت شربت لعبت رقصت سهرت ندهت نطرت سألت رأيت حسيت احترت اعترفت ابتسمت اخترت انتقيت التقيت اشتهيت احتجت سهرنا مشينا غنينا رقصنا ضحكنا بكينا تعبنا رجعنا رحنا جينا انظلمنا انحرمنا اتظلمنا اتحرمنا انجرحنا افترقنا "
                // עבר נקבה נוסף אחרי ة אינו סמיכות:
                // ليلة اشتاقت ליילה אשתאקת, ليلة عادت
                // ליילה עאדת, حكاية صالحت חכאיה צאלחת,
                // ليلة سامحت/شاركت/قاتلت/قامت/طارت/فرحت/
                // حزنت/زعلت/رضيت/قبلت/رفضت/قررت/تمنيت/
                // عشقت/خفت/قلقت/ارتحت/طلبت/عملت/قريت/
                // ذكرت/احتاجت/باتت, حكاية عانقت/عاتبت/
                // اشتغلت, ساعة صافحت/خاطبت/هربت/وصلت.
                // שם ـة+כינוי נשאר סמיכות: حكاية حكايتك.
                + "باتت عادت اشتاقت احتاجت صالحت سامحت "
                + "عانقت صافحت شاركت عاتبت خاطبت قاتلت "
                + "اشتغلت قامت طارت هربت وصلت فرحت حزنت "
                + "زعلت رضيت قبلت رفضت قررت تمنيت عشقت "
                + "خفت قلقت ارتحت طلبت عملت قريت ذكرت "
                + "تحدثت تذكرت تفكرت اتجوزت لبست "
                // 53.0: עבר נקבה נוסף אחרי ة אינו סמיכות:
                // ليلة جت/ماتت/نامت/تعبت/كبرت/صغرت,
                // حكاية بكت/غنت/حكت/مشت (לא לילת/חכאית).
                + "بكت غنت حكت جت مشت ماتت نامت تعبت كبرت صغرت "
                // אחרי 53.0: עבר נקבה נוסף אחרי ة אינו סמיכות:
                // ليلة صحيت/حبت/جابت/خدت/عاشت/سابت/جريت/
                // وقعت/دخلت/خرجت/بدات/فضلت/بقت/ضلت (לא לילת).
                + "صحيت حبت جابت خدت عاشت سابت جريت وقعت "
                + "دخلت خرجت بدات فضلت بقت ضلت ")
                .contains(" " + nt + " "))
                || nt.endsWith("ناها") || nt.endsWith("ناه")) return false;
        // פועל בהווה بـ بعد ة: ليلة بيغني, حكاية بيقول
        // 51.1: כל גזעי ההווה, גם בנ־: ليلة بنغني/بيكتب/بتسافر.
        if (nt.startsWith("بي") || nt.startsWith("بت")
                || nt.startsWith("بن")) {
            String[] bVerbs = {"بيغني", "بيقول", "بيلعب", "بيضحك",
                "بينام", "بيروح", "بيشوف", "بيسمع", "بيعرف", "بيكتب",
                "بيرجع", "بيمشي", "بيحب", "بتغني", "بتقول", "بتلعب",
                "بتضحك", "بتنام", "بتروح", "بتشوف", "بتسمع", "بتعرف",
                "بيبكي", "بيجي", "بيسافر", "بيفضل", "بيسهر", "بيفكر",
                "بيحلم", "بيقدر", "بيستنى", "بيصحى", "بيتكلم", "بيكون",
                "بتبكي", "بتجي", "بتسافر", "بتفضل", "بتسهر", "بتفكر",
                "بتحلم", "بتقدر", "بتستنى", "بتصحى", "بتتكلم", "بتكون",
                "بتكتب", "بتمشي", "بترجع", "بتحب",
                "بنغني", "بنقول", "بنلعب", "بنضحك", "بننام", "بنروح",
                "بنشوف", "بنسمع", "بنعرف", "بنكتب", "بنرجع", "بنمشي",
                "بنحب", "بنبكي", "بنجي", "بنسافر", "بنفضل", "بنسهر",
                "بنفكر", "بنحلم", "بنقدر", "بنستنى", "بنصحى",
                "بنتكلم", "بنكون",
                // 54.8: הווה بتـ/بيـ/بنـ נוסף אחרי ة
                "بتنزل", "بتطلع", "بتزيد", "بتقع", "بتظهر",
                "بتجري", "بتلمع", "بتحرق", "بترسم", "بتخطف",
                "بتخنق", "بتسرق", "بتسيل", "بتضوي", "بتغسل",
                "بتفتح", "بتملى", "بتتحكي", "بتتكرر", "بتتقال",
                "بتطول", "بتكرر", "بتزود", "بينزل", "بيطلع",
                "بيزيد", "بيقع", "بيظهر", "بيجري", "بيلمع",
                "بيحرق", "بيرسم", "بيخطف", "بيخنق", "بيسرق",
                "بيسيل", "بيضوي", "بيغسل", "بيفتح", "بيملى",
                "بيتحكي", "بيتكرر", "بيتقال", "بيطول", "بيكرر",
                "بيزود", "بننزل", "بنطلع", "بنزيد", "بنقع",
                "بنظهر", "بنجري", "بنلمع", "بنحرق", "بنرسم",
                "بنخطف", "بنخنق", "بنسرق", "بنسيل", "بنضوي",
                "بنغسل", "بنفتح", "بنملى", "بنتحكي", "بنتكرر",
                "بنتقال", "بنطول", "بنكرر", "بنزود"};
            for (String bv : bVerbs) if (nt.equals(bv)) return false;
        }
        // אחרי 53.4: הווה מדבר بـ+גזע חשוף אחרי ة אינו
        // סמיכות: ليلة بحب ליילה בחיב, حكاية بحكيها חכאיה
        // בחכיהא, غنوة بغنيها ע׳נוה, كلمة بقولها כלמה,
        // ساعة بستنى סאעה, كل ساعة بشوفك כול סאעה בשופך
        // (לא לילת/חכאית/ע׳נות/כלמת/סאעת). שם ב־ב נשאר
        // סמיכות: حكاية بحر חכאית בחר, ليلة باب לילת באב.
        if (nt.length() >= 3 && nt.charAt(0) == 'ب'
                && !nt.startsWith("بال")) {
            String bRest = nt.substring(1);
            String bStems = " حب حكي غني قول شوف سمع عرف كتب كلم "
                + "بكي مشي رجع نام لعب ضحك قابل سيب نسى انسا "
                + "سافر فضل سهر فكر حلم قدر صحى تكلم كون جي "
                + "روح عدي طير دق حن ودع جرح ظلم نادي نده "
                + "تمنى اشتاق احتاج افتكر حس شعر صبر سامح عذر "
                + "غفر رحم كره عشق هوى فرح حزن كبر موت عيش "
                + "حصل خاف اخد ادي وري وصل جيب بعت وجع زعل "
                + "عيد قضي طفي نور دعي بقى عوض استنى ستنى ستنا ";
            if (bStems.contains(" " + bRest + " ")) return false;
            String[] bPron = {"ها", "هم", "هن", "نا", "ني",
                "كم", "كن", "كو", "كي", "لي", "لو", "لها",
                "لهم", "لنا", "لك", "لكم", "لكو", "ك", "ه"};
            for (String bp : bPron) {
                if (bRest.endsWith(bp)
                        && bRest.length() > bp.length() + 1
                        && bStems.contains(" " + bRest.substring(0,
                                bRest.length() - bp.length())
                                + " ")) {
                    return false;
                }
            }
        }
        // פועל אחרי ة אינו סמיכות: ليلة يغني, حكاية قالها, ساعة مرت
        if ((" يغني تغني قالها قالته مرت عشناها سهرناها غناها يرقص ترقص يمشي تمشي "
                .contains(" " + nt + " "))) return false;
        // 51.2: פועל הווה+כינוי אחרי ة אינו כינוי־שייכות:
        // ليلة بيحبها ליילה ביחיבהא (לא לילת), حكاية يقولها,
        // ساعة بتمر/بتعدي, ليلة تحبي. שם+כינוי נשאר סמיכות:
        // حكاية عينيها/كلمة كلامها/ليلة بنتي.
        {
            String[] pron = {"ها", "هم", "هن", "نا", "ني", "كم",
                "كن", "كو", "كي", "لي", "لو", "لها", "لهم",
                "لنا", "لك", "لكم", "لكو", "ك", "ه", "ي"};
            String verbs = " يحب تحب نحب يشوف تشوف نشوف يقول تقول "
                + "نقول يسمع تسمع نسمع يعرف تعرف نعرف يكتب تكتب "
                + "نكتب يكلم تكلم نكلم يغني تغني نغني يبكي تبكي "
                + "نبكي يمشي تمشي نمشي يرجع ترجع نرجع ينام تنام "
                + "ننام يلعب تلعب نلعب يضحك تضحك نضحك يقابل تقابل "
                + "نقابل يسيب تسيب نسيب ينسى تنسى ننسى يسافر تسافر "
                + "نسافر يفضل تفضل نفضل يسهر تسهر نسهر يفكر تفكر "
                + "نفكر يحلم تحلم نحلم يقدر تقدر نقدر يستنى تستنى "
                + "نستنى يصحى تصحى نصحى يتكلم تتكلم نتكلم يكون "
                + "تكون نكون يجي تجي نجي يروح تروح نروح يمر تمر "
                + "نمر يعدي تعدي يدق تدق يحن تحن يطير تطير بيحب "
                + "بتحب بنحب بيشوف بتشوف بنشوف بيقول بتقول بنقول "
                + "بيسمع بتسمع بنسمع بيعرف بتعرف بنعرف بيكتب "
                + "بتكتب بنكتب بيكلم بتكلم بنكلم بيغني بتغني "
                + "بنغني بيبكي بتبكي بنبكي بيمشي بتمشي بنمشي "
                + "بيرجع بترجع بنرجع بينام بتنام بننام بيلعب "
                + "بتلعب بنلعب بيضحك بتضحك بنضحك بيقابل بتقابل "
                + "بنقابل بيسيب بتسيب بنسيب بينسى بتنسى بننسى "
                + "بيسافر بتسافر بنسافر بيفضل بتفضل بنفضل بيسهر "
                + "بتسهر بنسهر بيفكر بتفكر بنفكر بيحلم بتحلم "
                + "بنحلم بيقدر بتقدر بنقدر بيستنى بتستنى بنستنى "
                + "بيصحى بتصحى بنصحى بيتكلم بتتكلم بنتكلم بيكون "
                + "بتكون بنكون بيجي بتجي بنجي بيروح بتروح بنروح "
                + "بيمر بتمر بيعدي بتعدي بيدق بتدق بيحن بتحن "
                + "بيطير بتطير "
                // 52.4: עתיד/הווה נוספים אחרי ة:
                // كلمة هتعيد כלמה התעיד (אום כולתום),
                // ساعة هنقضيها סאעה, ليلة هتطفي/هتنور.
                + "يعيد تعيد نعيد يقضي تقضي نقضي يطفي تطفي "
                + "نطفي ينور تنور ننور يدعي تدعي ندعي يبقى "
                + "تبقى نبقى يعوض تعوض نعوض يتنسي تتنسي "
                // 51.9: גזעי־שיר נוספים בהווה+כינוי:
                // ليلة بيودعني/بيظلمني, حكاية بيجرحني/يودعني,
                // ساعة بيحكيني/بيناديني/بيندهلي/بيتمناني.
                + "يودع تودع نودع يجرح تجرح نجرح يظلم تظلم نظلم "
                + "يحكي تحكي نحكي ينادي تنادي ننادي ينده تنده ننده "
                + "يتمنى تتمنى نتمنى يشتاق تشتاق نشتاق يحتاج تحتاج "
                + "نحتاج يفتكر تفتكر نفتكر يحس تحس نحس يشعر تشعر "
                + "نشعر يتألم تتألم نتألم يتعذب تتعذب نتعذب يتحمل "
                + "تتحمل نتحمل يصبر تصبر نصبر يسامح تسامح نسامح "
                + "يعذر تعذر نعذر يغفر تغفر نغفر يرحم ترحم نرحم "
                + "يكره تكره نكره يعشق تعشق نعشق يهوى تهوى نهوى "
                + "بيودع بتودع بنودع بيجرح بتجرح بنجرح بيظلم بتظلم "
                + "بنظلم بيحكي بتحكي بنحكي بينادي بتنادي بننادي "
                + "بينده بتنده بننده بيتمنى بتتمنى بنتمنى بيشتاق "
                + "بتشتاق بنشتاق بيحتاج بتحتاج بنحتاج بيفتكر بتفتكر "
                + "بنفتكر بيحس بتحس بنحس بيشعر بتشعر بنشعر بيتألم "
                + "بتتألم بنتألم بيتعذب بتتعذب بنتعذب بيتحمل بتتحمل "
                + "بنتحمل بيصبر بتصبر بنصبر بيسامح بتسامح بنسامح "
                + "بيعذر بتعذر بنعذر بيغفر بتغفر بنغفر بيرحم بترحم "
                + "بنرحم بيكره بتكره بنكره بيعشق بتعشق بنعشق بيهوى "
                + "بتهوى بنهوى "
                // מדבר א־: قادرة انساك/حكاية احبك/ليلة اشوفك
                // אינם סמיכות (לא קאדרת/חכאית/לילת).
                + "احب اشوف اقول اسمع اعرف اكتب اكلم اغني ابكي "
                + "امشي ارجع انام العب اضحك اقابل اسيب انسا انسى "
                + "اسافر افضل اسهر افكر احلم اقدر استنى اصحى "
                + "اتكلم اكون اجي اروح اعدي اطير ادق احن "
                // 52.6: מדבר א־ נוספים כפי ששרים, גם בכתיב
                // עם המזה (أحب/أرجع/أقول מנורמלים למטה):
                // خايف مرة أحب ח׳איף מרה אחיב (לא מרת),
                // ليلة أغني ליילה, حكاية أقول חכאיה,
                // مرة أفتكرك/أتمنى/أشتاق/أحتاجك/أظلمك/أنده/
                // أصبر/أحس/أريدك/أبغاك/آكل/أبدأ/أسألك מרה.
                // שם ב־أ נשאר סמיכות: ليلة أحلام לילת,
                // ساعة أهل סאעת, كلمة أمي כלמת, صورة أرض צורת.
                + "افتكر اتمنى اشتاق احتاج انادي اودع اجرح اظلم "
                + "اسامح اعذر اغفر ارحم اكره اعشق اهوى احكي انده "
                + "اصبر اتحمل اتالم اتعذب اشعر احس اطفي انور ادعي "
                + "ابقى اعوض اعيد اقضي اطلع انزل اقعد اوقف ارقص "
                + "اشرب اتعب اطلب اريد ابغى ابغا اعمل اخد اكل البس "
                + "افوت اضيع اغيب اخلص ابدا انتهي اسال ارى "
                + "اقرا احلم اسهر "
                // 52.6: הווה מגרבי كن־/كت־/كي־ אחרי ة אינו
                // סמיכות: ليلة كنحبك ליילה כנחיבך (לא לילת),
                // مرة كنبغيك/كنموت/كتحبني/كيحبني/كنشوفك מרה.
                // שם ב־כ נשאר סמיכות: حكاية كنز חכאית,
                // ليلة كلام לילת, ساعة كتاب סאעת.
                + "كنحب كتحب كيحب كنحبو كتحبو كيحبو كنبغي "
                + "كتبغي كيبغي كنبغيو كتبغيو كيبغيو كنموت "
                + "كتموت كيموت كنقول كتقول كيقول كنشوف كتشوف "
                + "كيشوف كنسمع كتسمع كيسمع كنعرف كتعرف كيعرف "
                + "كنكتب كتكتب كيكتب كنكلم كتكلم كيكلم كنغني "
                + "كتغني كيغني كنبكي كتبكي كيبكي كنمشي كتمشي "
                + "كيمشي كنرجع كترجع كيرجع كننام كتنام كينام "
                + "كنلعب كتلعب كيلعب كنضحك كتضحك كيضحك كنقابل "
                + "كتقابل كيقابل كنسيب كتسيب كيسيب كننسى كتنسى "
                + "كينسى كنسافر كتسافر كيسافر كنفضل كتفضل كيفضل "
                + "كنسهر كتسهر كيسهر كنفكر كتفكر كيفكر كنحلم "
                + "كتحلم كيحلم كنقدر كتقدر كيقدر كنستنى كتستنى "
                + "كيستنى كنصحى كتصحى كيصحى كنتكلم كتتكلم "
                + "كيتكلم كنكون كتكون كيكون كنجي كتجي كيجي "
                + "كنروح كتروح كيروح كنودع كتودع كيودع كنجرح "
                + "كتجرح كيجرح كنظلم كتظلم كيظلم كنحكي كتحكي "
                + "كيحكي كننادي كتنادي كينادي كننده كتنده كينده "
                + "كنتمنى كتتمنى كيتمنى كنشتاق كتشتاق كيشتاق "
                + "كنحتاج كتحتاج كيحتاج كنفتكر كتفتكر كيفتكر "
                // עתיד מגרבי غنـ אחרי ة אינו סמיכות:
                // ساعة غنرجع סאעה ע׳נרג׳ע, ساعة غنحبك
                // סאעה ע׳נחיבך, ليلة غنشوفك ליילה
                // ע׳נשופך, حكاية غنغني חכאיה ע׳נע׳ני.
                // הווה חלבי عبـ אחרי ة אינו סמיכות:
                // حكاية عبغني חכאיה עבע׳ני, حكاية عبشوفك
                // חכאיה עבשופך, ساعة عبسمع סאעה עבסמע,
                // ليلة عبروح ליילה עברוח, حكاية عبجي.
                // שם ב־ע/ע׳ נשאר סמיכות: حكاية عمر,
                // ليلة غرام.
                + "غنحب غنشوف غنغني غنمشي غننام غنرجع "
                + "غنكتب غنسمع غنعرف غنكلم غنبكي غنلعب "
                + "غنضحك غنقابل غنسيب غننسى غنسافر غنفضل "
                + "غنسهر غنفكر غنحلم غنقدر غنستنى غنصحى "
                + "غنتكلم غنكون غنجي غنروح غنودع غنجرح "
                + "غنظلم غنحكي غننادي غننده غنتمنى غنشتاق "
                + "غنحتاج غنفتكر غنحس غنشعر غنتألم غنتعذب "
                + "غنتحمل غنصبر غنسامح غنعذر غنغفر غنرحم "
                + "غنكره غنعشق غنهوى غنبغي غنموت غنقول "
                + "غنمر غنعدي غندق غنحن غنطير غنعيد غنقضي "
                + "غنطفي غننور غندعي غنبقى غنعوض غنتنسي "
                + "عبغني عبشوف عبكتب عبسمع عبروح عبجي "
                + "عبنام عبحب عبمشي عببكي عبلعب عبضحك "
                + "عبقابل عبسيب عبنسى عبسافر عبفضل عبسهر "
                + "عبفكر عبحلم عبقدر عبستنى عبصحى عبتكلم "
                + "عبكون عبمر عبعدي عبطير عبدق عبحن "
                + "عبعيد عبقضي عبطفي عبنور عبدعي عببقى "
                + "عبعوض عبتنسي عبودع عبجرح عبظلم عبحكي "
                + "عبنادي عبنده عبتمنى عبشتاق عبحتاج "
                + "عبفتكر عبحس عبشعر عبتألم عبتعذب "
                + "عبتحمل عبصبر عبسامح عبعذر عبغفر "
                + "عبرحم عبكره عبعشق عبهوى عبعرف "
                + "عبكلم عبرجع "
                // 53.0: הווה+כינוי/דטיב אחרי ة אינו סמיכות:
                // ليلة بيوجعني/بيبعتلي/بيجيبلي, حكاية بتزعل.
                + "بيوجع بتوجع نوجع يوجع توجع بيزعل بتزعل بنزعل "
                + "يزعل تزعل نزعل بيبعت بتبعت بنبعت يبعت تبعت نبعت "
                + "بيجيب بتجيب بنجيب يجيب تجيب نجيب "
                // אחרי 53.0: גזעי הווה/עתיד נוספים אחרי ة אינם
                // סמיכות: ليلة هتحصل/هنعيش/هتخاف/هتفرح/هتحزن/
                // هنتعب/هتكبر/هتموت/هتحيا/هتاخد/هتدي/هتوري/
                // هنعدي/هنطير, ובהווה بيفرح/بيحزن/بيتعب/بيكبر/
                // بيموت/بيعيش/بيحصل/بيخاف/بياخد/بيدي/بيوري.
                + "يحصل تحصل نحصل يعيش تعيش نعيش يخاف تخاف نخاف "
                + "يفرح تفرح نفرح يحزن تحزن نحزن يتعب تتعب نتعب "
                + "يكبر تكبر نكبر يموت تموت نموت يحيا تحيا نحيا "
                + "ياخد تاخد ناخد يدي تدي ندي يوري توري نوري نعدي نطير "
                + "بيفرح بتفرح بنفرح بيحزن بتحزن بنحزن بيتعب بتتعب "
                + "بنتعب بيكبر بتكبر بنكبر بيموت بتموت بنموت بيعيش "
                + "بتعيش بنعيش بيحصل بتحصل بنحصل بيخاف بتخاف بنخاف "
                + "بياخد بتاخد بناخد بيدي بتدي بندي بيوري بتوري بنوري "
                // 54.8: פועל הווה/עתיד נוסף אחרי ة אינו
                // סמיכות: دمعة بتنزل דמעה בתנזל (לא דמעת),
                // بسمة بتطلع בסמה, لهفة بتزيد להפה, ليلة
                // هتنزل/حتنزل ליילה, حكاية بتتحكي/هتتحكي
                // חכאיה, مرة بتتكرر מרה, كلمة بتتقال כלמה,
                // نظرة بتخطف נזרה, ضحكة بتطلع דחכה, ساعة
                // بنعديها סאעה, مرة بيكررها מרה. שם ב־ב
                // נשאר סמיכות: ليلة بيروت לילת, حكاية بيتها.
                // يزيد שם אדם אינו נכנס, רק תزيد/بتزيد.
                + "ينزل تنزل ننزل يطلع تطلع نطلع تزيد نزيد "
                + "يقع تقع نقع يظهر تظهر نظهر يجري تجري نجري "
                + "يلمع تلمع نلمع يحرق تحرق نحرق يرسم ترسم نرسم "
                + "يخطف تخطف نخطف يخنق تخنق نخنق يسرق تسرق نسرق "
                + "يسيل تسيل نسيل يضوي تضوي نضوي يغسل تغسل نغسل "
                + "يفتح تفتح نفتح يملى تملى نملى يتحكي تتحكي نتحكي "
                + "يتكرر تتكرر نتكرر يتقال تتقال نتقال يطول تطول نطول "
                + "يكرر تكرر نكرر يزود تزود نزود "
                + "بينزل بتنزل بننزل بيطلع بتطلع بنطلع بيزيد بتزيد "
                + "بنزيد بيقع بتقع بنقع بيظهر بتظهر بنظهر بيجري "
                + "بتجري بنجري بيلمع بتلمع بنلمع بيحرق بتحرق بنحرق "
                + "بيرسم بترسم بنرسم بيخطف بتخطف بنخطف بيخنق بتخنق "
                + "بنخنق بيسرق بتسرق بنسرق بيسيل بتسيل بنسيل بيضوي "
                + "بتضوي بنضوي بيغسل بتغسل بنغسل بيفتح بتفتح بنفتح "
                + "بيملى بتملى بنملى بيتحكي بتتحكي بنتحكي بيتكرر "
                + "بتتكرر بنتكرر بيتقال بتتقال بنتقال بيطول بتطول "
                + "بنطول بيكرر بتكرر بنكرر بيزود بتزود بنزود "
                + "بنعدي بنطير بندق بنحن "
                // 54.9: הווה+הא נוסף אחרי ة אינו סמיכות:
                // حكاية يتذكرها חכאיה יתד׳כרהא (לא חכאית),
                // قصة يرويها קצה, ليلة يهجرها/يتركها ליילה,
                // حكاية يعذبها/يقتلها/يزورها/يعاتبها חכאיה.
                + "يتذكر تتذكر نتذكر يروي تروي نروي يهجر تهجر "
                + "نهجر يترك تترك نترك يعذب تعذب نعذب يقتل تقتل "
                + "نقتل يزور تزور نزور يعاتب تعاتب نعاتب يصالح "
                + "تصالح نصالح يفارق تفارق نفارق بيتذكر بيروي "
                + "بيهجر بيترك بيعذب بيقتل بيزور بيعاتب ";
            // 52.6: המזה בראש פועל מדבר אינה משנה את ההגייה:
            // أحب/إرجع/آكل נבדקים כמו احب/ارجع/اكل.
            String ntV = nt.replace('أ', 'ا').replace('إ', 'ا')
                    .replace('آ', 'ا');
            if (verbs.contains(" " + ntV + " ")) return false;
            for (String pr : pron) {
                if (ntV.endsWith(pr) && ntV.length() > pr.length() + 2) {
                    String stem = ntV.substring(0,
                            ntV.length() - pr.length());
                    if (verbs.contains(" " + stem + " ")) {
                        return false;
                    }
                }
            }
            // עתיד הַ־ מצרי / חַ־ לבנטיני אחרי ة אינו סמיכות:
            // ليلة هحبك/هنساك/هروح, حكاية ححبك/حشوفك/حانساك
            // (לא לילת/חכאית). שם ב־ה/ח (هوانا/حياتي) לא נכנס:
            // רק גזע פועל מוכר אחרי התחילית.
            if (nt.length() > 3 && (nt.charAt(0) == 'ه'
                    || nt.charAt(0) == 'ح')) {
                String rest = nt.substring(1);
                if (verbs.contains(" " + rest + " ")) return false;
                for (String pr : pron) {
                    if (rest.endsWith(pr)
                            && rest.length() > pr.length() + 2
                            && verbs.contains(" " + rest.substring(0,
                                    rest.length() - pr.length())
                                    + " ")) {
                        return false;
                    }
                }
                // גזע חשוף אחרי הַ־/חַ־: هحبك/ححبك, هروح/حروح,
                // هنساك/حانساك — לא שם (حكاية حب נשאר סמיכות).
                // 52.4: גזע עתיד חשוף + כינוי: كلمة هقولها
                // כלמה האולהא (לא כלמת), حكاية هحكيها,
                // غنوة هغنيها. שם ב־ח/ה (حياتي/هوانا) לא נכנס.
                {
                    String[] bareStems = {"قول", "سمع", "حكي",
                        "غني", "قضي", "عيد", "رجع", "شوف", "حب",
                        "كتب", "عرف", "كلم", "سيب", "قابل",
                        "استنى", "سهر", "فكر", "حلم", "قدر",
                        "صحى", "تكلم", "عدي", "طير", "بكي",
                        "مشي", "نسى", "انسا", "نام", "لعب",
                        "ضحك", "سافر", "فضل", "كون", "جي",
                        "روح", "طفي", "نور", "دعي", "عوض"};
                    for (String bs : bareStems) {
                        if (rest.startsWith(bs)
                                && rest.length() > bs.length()) {
                            String suf = rest.substring(
                                    bs.length());
                            if ((" ها هم هن نا ني كم كن كو كي ك ه ي "
                                    ).contains(" " + suf + " ")) {
                                return false;
                            }
                        }
                    }
                }
                if ((" حبك شوفك قولك سمعك عرفك كتبك كلمك "
                                + "غنيك بكيك مشيك رجعلك سيبك نساك "
                                + "قابلك استناك حب شوف قول سمع عرف "
                                + "كتب كلم غني بكي مشي رجع سيب نسى "
                                + "انسا نام لعب ضحك سافر فضل سهر "
                                + "فكر حلم قدر صحى تكلم كون جي روح "
                                + "عدي طير ")
                                .contains(" " + rest + " ")) {
                    return false;
                }
            }
        }
        // פועל עבר + כינוי אינו כינוי שייכות: كلمة قلتها -> כלמה
        if (" قلتها سمعتها قابلتها شفتها عرفتها حبيتها كتبتها غنيتها عشتها نسيتها سهروا دقت سمعته قلته قابلته شفته عرفته حبيته "
                .contains(" " + nt + " ")) return false;
        if (CONSTRUCT_BLOCK.contains(" " + nt + " ")) return false;
        // לא סמיכות לפני ל־/די/זי/פועל: همسة لأحلى, اللمة دي, لسة زي
        // 49.4: שם עצם בל׳ אינו ל־+כינוי: ساعة لقى, ليلة ليل.
        // 49.9: שם עצם בל׳ + כינוי־שייכות הוא סמיכות: ليلة لقاك
        // לילת, كلمة لسانك, صورة لونها, حكاية ليلتي — אבל ليه/ليها/
        // ليك/لينا/لهم (מילת יחס) נשארים חסומים למעלה/בגזע קצר.
        // 55.2: שם־מקום ב־ל/ניסבת־מדינה כנסמך הוא סמיכות,
        // לא דטיב ל־ ולא תואר: عاصمة لبنان עאצמת לבנאן
        // (לא עאצמה), مدينة لندن מדינת לנדן, أغنية ليبيا
        // אוע׳נית ליביא, حكاية السعودية חכאית אסעודיה,
        // مملكة الأردنية ממלכת אלאורדוניה. שם זמרת/תואר
        // בראש כבר נחסמו למעלה: وردة لبنان ורדה לבנאן,
        // ماجدة الرومي/وردة الجزائرية נשמרות.
        if ((" لبنان ليبيا لندن السعودية الأردنية "
                    + "الإسكندرية الاسكندرية ")
                .contains(" " + nt + " ")) return true;
        boolean lNounPoss = (possNext || dictLookup(nt) != null
                || nt.startsWith("ليلت") || nt.startsWith("ليلة"))
                && (nt.startsWith("لقا")
                || nt.startsWith("لقاء") || nt.startsWith("لسان")
                || nt.startsWith("لون") || nt.startsWith("لحن")
                || nt.startsWith("ليل") || nt.startsWith("ليلة"));
        if (!lNounPoss && nt.startsWith("ل") && !nt.startsWith("ال")
                && !(" لقى لقا ليل ليالي ليلة لون لحن لسان قلب لحظة لعبة لوحة لمحة لفتة لمسة لمعة لغة لذة "
                        .contains(" " + nt + " "))) return false;
        if (" دي زي لسة لسه قلتا قلته فاكرها فاكره ".contains(" " + nt + " "))
            return false;
        // פועל+نا אינו כינוי שייכות: ليلة سهرنا/مشينا/غنينا
        if (" سهرنا مشينا غنينا رقصنا ضحكنا بكينا تعبنا رجعنا رحنا جينا "
                .contains(" " + nt + " ")) return false;
        // שפתייך שם עצם בסמיכות; רק צורות פועל של شفت חסומות
        if (nt.equals("شفتك") || nt.equals("شفتها") || nt.equals("شفته")
                || nt.equals("شفتني") || nt.equals("شفتوا")
                || nt.startsWith("تشوف")) return false;
        if (ADJECTIVES.contains(" " + nt + " ")) return false;
        if (nt.startsWith("ال") && nt.length() > 2) {
            // ראש סמיכות לא מקבל ה״א הידיעה: מיודע+מיודע = תואר
            if (curBase != null && curBase.startsWith("ال")) return false;
            return !isDefiniteAdjective(nt);
        }
        // כינוי שייכות על שם מוכר: غرامي, بنتي, عيونك
        String[] poss = {"ها", "هم", "نا", "كم", "ك", "ي", "ه"};
        for (String suf : poss) {
            if (nt.endsWith(suf) && nt.length() > suf.length() + 1) {
                String stem = nt.substring(0, nt.length() - suf.length());
                if (dictLookup(stem) != null || dictLookup(nt) != null
                        || decompose(nt) != null) return true;
            }
        }
        // פועל עבר נקבה/פועל+ها/نا אינו סמיכות: ليلة فاتت/ضاعت/شفناها
        if (nt.endsWith("ت") && nt.length() >= 4
                && dictLookup(nt) == null
                && (" فاتت ضاعت غابت طلعت بدأت انتهت اتقالت دبلت راحت جات مرت خلصت وقفت مشيت نمت قعدت "
                        .contains(" " + nt + " ")
                    || nt.endsWith("ناها") || nt.endsWith("ناه"))) {
            return false;
        }
        // שם ـة ב־ו שורשית הוא שם בסמיכות: ليلة وحدة לילת וחדה,
        // حكاية وفاة חכאית ופאה, ليلة وردة, ورقة/ولادة.
        if (ntTa.endsWith("ة")
                && ((" وحدة وفاة وردة ولادة ورقة وجيعة "
                    // שם נקבי כנסמך הוא סמיכות אמיתית:
                    // ساعة سنة סאעת סנה, ليلة جمعة לילת
                    // ג׳מעה, حكاية مدينة חכאית מדינה,
                    // قصة قرية קצת קריה, كلمة محبة כלמת
                    // מחבה, ليلة فرحة/بهجة/زهرة/حكمة/نعمة/
                    // رحمة/كرامة/سلامة/نظرة/ضحكة/لحظة/
                    // رقصة/غنوة/نجمة/قمرة/حقيقة/بداية/
                    // نهاية/أغنية/هدية/أمنية/حرية, حكاية
                    // سيرة/قضية/هوية/عدالة, غنوة سهرة,
                    // كلمة إنسانية/مسؤولية, قصة جمهورية.
                    // תואר נקבי נשאר לא־סמיכות: ليلة جميلة
                    // ליילה ג׳מילה, مدرسة كبيرة, صورة حلوة.
                    + "سنة جمعة مدينة قرية محبة سعادة فرحة "
                    + "بهجة زهرة حكمة نعمة رحمة كرامة سلامة "
                    + "نظرة ضحكة لحظة سيرة سهرة رقصة غنوة "
                    + "نجمة قمرة حقيقة بداية نهاية أغنية "
                    + "هدية أمنية قضية هوية حرية عدالة "
                    + "إنسانية جمهورية مسؤولية لعبة لوحة "
                    + "لمحة لفتة "
                    // 53.0: שם נקבי נוסף כנסמך הוא סמיכות:
                    // ساعة قهوة/نسمة/لمسة/رسالة/مسرحية,
                    // ليلة شمعة/غيمة/خطوة/محطة/قصيدة,
                    // حكاية دمعة/موجة/همسة/شجرة/رواية,
                    // قصة صورة, كلمة بسمة. תואר נשאר לא־סמיכות.
                    + "قهوة شمعة دمعة صورة غيمة موجة نسمة بسمة خطوة "
                    + "همسة لمسة محطة شجرة رسالة قصيدة رواية مسرحية "
                    + "سفينة سحابة شرفة صالة صخرة طاولة طيارة "
                    + "زهرية سهرية سيارة "
                    // אחרי 53.0: שם נקבי של אדם כנסמך הוא סמיכות:
                    // حكاية أميرة חכאית אמירה, قصة ملكة קצת מלכה,
                    // ليلة عروسة לילת ערוסה, حكاية طفلة/صبية/فتاة.
                    + "أميرة ملكة عروسة سلطانة طفلة صبية فتاة امرأة "
                    + "خالة عمة جارة غجرية بدوية "
                    // 53.8: שם נקבי נוסף כנסמך סתמי הוא סמיכות:
                    // قصة حياة קצת חייא, حكاية ليلة חכאית ליילה,
                    // قصة جزيرة/فكرة/نغمة/رحلة/عودة/طبيعة קצת,
                    // حكاية مدرسة/حديقة/ساحة/قلعة/مملكة/دولة חכאית,
                    // ليلة فرقة/مطربة/مغنية/شاعرة/فنانة לילת,
                    // كلمة حكاية כלמת, ساعة ليلة סאעת, قصة كاتبة/
                    // عازفة/ملحنة/ممثلة/رسامة קצת. תואר נשאר
                    // לא־סמיכות: ليلة جميلة/هادية, قصة حلوة/دقيقة.
                    + "حياة ليلة حكاية قصة كلمة ساعة جزيرة فكرة "
                    + "نغمة رحلة عودة طبيعة مدرسة حديقة ساحة قلعة "
                    + "مملكة دولة فرقة مطربة مغنية شاعرة فنانة "
                    + "كاتبة عازفة ملحنة ممثلة رسامة "
                    // 54.5: שם נקבי נוסף כנסמך סתמי הוא
                    // סמיכות: ليلة غربة לילת ע׳ורבה, حكاية
                    // وحشة/هجرة/حفلة/جلسة/زيارة/بركة/وليمة/
                    // تنهيدة חכאית, قصة أزمة/معركة/ثورة קצת,
                    // كلمة دعوة/صلاة/توبة/لوعة/عبادة כלמת.
                    // תואר נשאר לא־סמיכות: ليلة جميلة/هادية.
                    + "غربة وحشة هجرة خيبة أزمة معركة جلسة زيارة "
                    + "بركة وليمة تنهيدة حرقة حسرة صدمة محنة فتنة "
                    + "هزيمة رجعة سفرة قعدة عزومة ضيافة مقابلة "
                    + "ملامة شفاعة طاعة مغفرة حفلة ثورة دعوة صلاة "
                    + "توبة لوعة عبادة "
                    // 54.8: שם נקבי נוסף כנסמך סתמי הוא
                    // סמיכות: كلمة بيضة כלמת בידה (לא כלמה),
                    // ليلة بتاعة לילת בתאעה, حكاية بناية
                    // חכאית בנאיה. תואר נשאר לא־סמיכות.
                    + "بيضة بتاعة بناية "
                    // 54.9: שם נקבי מופשט כנסמך סתמי הוא
                    // סמיכות: قصة خيانة קצת ח׳יאנה (לא קצה),
                    // حكاية جريمة חכאית, ليلة صداقة לילת,
                    // قصة تضحية/معاناة/مأساة קצת, ليلة
                    // شهادة/بطولة/شجاعة לילת. תואר נשאר לא.
                    + "خيانة جريمة صداقة تضحية نشوة قسوة معاناة "
                    + "مأساة شهادة إرادة عزيمة بطولة شجاعة لغة ")
                    // כתיב מצרי בה״א כנסמך: ليلة غربه לילת
                    .contains(" " + ntTa + " "))) return true;
        // 53.4: שם מקום ב־ة כנסמך הוא סמיכות: مدينة غزة
        // מדינת עזה, حكاية مكة חכאית מכה, ليلة جدة לילת ג׳דה.
        // שם זמרת + מקום נשאר רשימה: وردة غزة ורדה עזה.
        if ((" غزة مكة جدة الدوحة المنامة البصرة الكوفة ")
                .contains(" " + nt + " ")) {
            return curBase == null
                    || !SINGER_NAMES.contains(" " + curBase + " ");
        }
        // 53.8: هادية אחרי שם רגיל היא תואר "שקטה", לא שם
        // זמרת כנסמך: ليلة هادية ליילה האדיה, ساعة هادية סאעה,
        // كلمة هادية כלמה, نجمة هادية נג׳מה, سهرة هادية סהרה,
        // مدينة هادية מדינה (לא לילת/סאעת/כלמת/נג׳מת/סהרת/
        // מדינת). אחרי שם־יצירה נשארת סמיכות שם: حكاية هادية
        // חכאית האדיה, قصة هادية קצת, أغنية هادية אוע׳נית,
        // قصيدة هادية קצידת, رسالة هادية רסאלת, صورة هادية צורת.
        // هادية حسن האדיה חסן ו־ليلة نادية/شادية/سامية נשמרים.
        if ((nt.equals("هادية") || nt.equals("هاديه"))
                && (curBase == null
                    || !(" حكاية قصة أغنية قصيدة رسالة صورة سيرة "
                            + "غنوة رواية مسرحية ")
                        .contains(" " + curBase + " "))) {
            return false;
        }
        // אחרי 53.4: שם זמרת כנסמך הוא סמיכות אמיתית, גם
        // ב־ة/ف שורשית: قصيدة فيروز קצידת פיירוז,
        // أغنية نجاة אוע׳נית נג׳את, حكاية شادية חכאית
        // שאדיה, رسالة فايزة רסאלת פאיזה. שם זמרת בראש
        // + שם זמרת נשאר רשימה: وردة عزيزة ורדה עזיזה.
        if ((curBase == null
                || !SINGER_NAMES.contains(" " + curBase + " "))
                && (" فيروز نجاة شادية فايزة ماجدة سميرة عزيزة "
                    + "أصالة اصالة لطيفة ميادة نادية غادة حليمة "
                    + "منيرة هالة تحية بديعة هيام شهرزاد سليمة "
                    + "عفيفة وحيدة صوفية نعيمة هبة صفية نبيلة "
                    + "أمينة سامية علية نبيهة سارة رقية سكينة "
                    + "نفيسة عائشة زكية بهية رضية سنية فوزية "
                    + "حسيبة شفيقة رفيقة مليكة فضيلة جليلة مائدة "
                    + "وجيهة فريدة حورية زبيدة عايدة لميعة مديحة "
                    + "خضرة مروة فتحية زينة فادية هادية راوية "
                    + "نادرة سارية فهيمة عافية سمية تقية خدوجة "
                    + "حميدة أميمة كندة ديمة سلافة عقيلة منة درة "
                    + "روعة رشيدة نزيهة وديعة سميحة مليحة صبيحة "
                    + "ربيعة نجيبة ظريفة لبيبة أديبة عبلة خولة "
                    + "ليلى أسمهان اسمهان فاطمة خديجة مريم زينب "
                    + "سعاد رباب منى هدى دينا لينا "
                    // שם משפחה ב־ة כנסמך: أغنية سماحة אוע׳נית,
                    // حكاية علامة חכאית, ليلة وهبة/عطية/سلامة לילת.
                    + "علامة سماحة سلامة وهبة عطية عبابسة ")
                    .contains(" " + nt + " ")) return true;
        if (ntTa.endsWith("ة")) return false; // תואר נקבי לא מיודע
        // שם מוכר מהמילון/פירוק: حب, عمر; שם לא מוכר שאינו דמוי־פועל
        // (رجال) עדיין שם בסמיכות, פועל הווה תחילי חסום.
        if (dictLookup(nt) != null || decompose(nt) != null) return true;
        if (nt.length() >= 4 && "يتنأ".indexOf(nt.charAt(0)) >= 0)
            return false;
        // שם קצר בן 2 אותיות בסמיכות: كلمة سر -> כלמת סר,
        // وقفة عز וקפת עז, كلمة حق, وردة خد, ليلة ظل.
        if (nt.length() == 2 && (" سر حب عمر قلب روح نور ليل "
                + "عز حق دم يد فم خد أب أم أخ جد عم رب شر شك "
                + "فل ظل حظ ضو ")
                .contains(" " + nt + " ")) return true;
        return nt.length() >= 3;
    }
    /** חיפוש ביטוי גם מנוקד: إِنْ شَاءَ الله מזוהה כמו إن شاء الله. */
    private static int phraseIndex(String line, String phrase) {
        return phraseIndex(line, phrase, 0);
    }
    private static int phraseIndex(String line, String phrase, int from) {
        int direct = line.indexOf(phrase, from);
        if (direct >= 0) return direct;
        if (!hasHarakat(line)) return -1;
        // מפה מאינדקס בלי־סימנים לאינדקס מקורי
        StringBuilder stripped = new StringBuilder();
        java.util.List<Integer> map = new java.util.ArrayList<>();
        for (int i = 0; i < line.length(); i++) {
            char c = line.charAt(i);
            if (isMark(c)) continue;
            stripped.append(c); map.add(i);
        }
        String key = stripMarks(phrase);
        int at = stripped.indexOf(key);
        while (at >= 0) {
            int orig = map.get(at);
            if (orig >= from) return orig;
            at = stripped.indexOf(key, at + 1);
        }
        return -1;
    }
    private static int phraseEnd(String line, int at, String phrase) {
        int direct = at + phrase.length();
        if (direct <= line.length()
                && line.substring(at, Math.min(direct, line.length()))
                        .equals(phrase)) return direct;
        String key = stripMarks(phrase);
        int need = key.length(), i = at;
        while (i < line.length() && need > 0) {
            if (!isMark(line.charAt(i))) need--;
            i++;
        }
        while (i < line.length() && isMark(line.charAt(i))) i++;
        return i;
    }
    /** הקשר מצרי: ج נהגית ג קשה, לא ג׳. פריד/ורדה/פאיזה שרו
     *  ברפרטואר מצרי, לכן גם הם כאן. בלי הקשר נשאר ג׳ לבנטיני. */
    static boolean isEgyptianJeemContext(String... values) {
        StringBuilder b = new StringBuilder();
        if (values != null) for (String v : values) {
            if (v != null) b.append(' ').append(v.toLowerCase());
        }
        String hay = b.toString();
        String[] names = {
            "أم كلثوم", "ام كلثوم", "אום כולתום", "umm kulthum", "om kalthoum",
            "عبد الحليم", "עבד אלחלים", "abdel halim", "abd el halim",
            "فريد الأطرش", "فريد الاطرش", "פריד אלאטרש", "farid",
            "عبد الوهاب", "עבד אלווהאב", "abdel wahab", "abdul wahab",
            "ليلى مراد", "לילה מוראד", "leila mourad", "layla murad",
            "نجاة", "נג׳את", "nagat", "naj at".replace(" ", ""),
            "وردة الجزائرية", "ורדה אלג׳זאיריה", "warda al jazairia", "شادية", "שאדיה", "shadia",
            "فايزة", "פאיזה", "fayza", "عزيزة جلال", "עזיזה גלאל", "aziza galal",
            "سميرة سعيد", "סמירה סעיד", "samira said", "محرم فؤاد", "מוחרם פואד",
            "عمرو دياب", "עמר דיאב", "עמרו דיאב", "amr diab", "شيرين", "שירין", "sherine",
            "تامر حسني", "תאמר חוסני", "tamer hosny",
            "هاني شاكر", "האני שאכר", "hany shaker",
            "أحمد عدوية", "احمد عدويه", "אחמד עדויה", "adaweyah",
            "محمد فوزي", "מוחמד פאוזי", "mohamed fawzi",
            "محمد رشدي", "מוחמד רושדי", "mohamed rushdy",
            "السنباطي", "אסונבאטי", "sunbati", "بليغ حمدي", "בליע׳ חמדי",
            "baligh", "سيد درويش", "סייד דרוויש", "sayed darwish",
            "كارم محمود", "כארם מחמוד", "karem mahmoud",
            "أسمهان", "אסמהאן", "asmahan", "حسن الأسمر", "חסן אלאסמר",
            "أنغام", "אנע׳אם", "angham", "جنات مهيد", "ג׳נאת מהיד",
            "jannat mahid", "محمد منير", "מוחמד מוניר", "mohamed mounir",
            "ميادة الحناوي", "מיאדה אלחנאוי", "حمزة نمرة", "חמזה נמרה",
            "أحمد جمال", "احمد جمال", "אחמד גמאל",
            "ويجز", "ויגז", "بهاء سلطان", "בהא סלטאן",
            "مصطفى قمر", "מוסטפא קמר", "أحمد سعد", "احمد سعد",
            "محمد حماقي", "تامر عاشور", "إيهاب توفيق",
            "ايهاب توفيق", "حمادة هلال", "رامي صبري",
            "كارمن سليمان", "محمود العسيلي", "مروان بابلو",
            "علي الحجار", "עלי אלחגאר", "ali el haggar",
            "شفيق جلال", "שפיק גלאל", "خالد عجاج",
            "ח׳אלד עגאג", "حكيم", "חכים", "محمد فؤاد",
            "מוחמד פואד", "سيد مكاوي", "סייד מכאוי",
            "عبد المطلب", "עבד אלמוטלב", "محمد قنديل",
            "מוחמד קנדיל", "هشام عباس", "הישאם עבאס",
            "עזיזה ג׳לאל"
        };
        // גבול מילה: Farida/tamerlane/وردة حمراء לא מדליקים מצרי
        String padded = " " + hay.replaceAll(
                "[^a-z0-9\u0600-\u06FF\u0590-\u05FF]+", " ") + " ";
        for (String n : names) {
            String nn = n.toLowerCase().replaceAll(
                    "[^a-z0-9\u0600-\u06FF\u0590-\u05FF]+", " ").trim();
            if (!nn.isEmpty() && padded.contains(" " + nn + " ")) {
                return true;
            }
        }
        return false;
    }
    static String egyptianJeem(String hebrew) {
        if (hebrew == null) return "";
        StringBuilder b = new StringBuilder();
        char base = 0;
        for (int i = 0; i < hebrew.length(); i++) {
            char c = hebrew.charAt(i);
            if (c == '׳' && base == 'ג') continue;
            b.append(c);
            if (c < '\u0591' || c > '\u05c7') base = c;
        }
        return b.toString();
    }
    static String arabicToHebrew(String text, boolean egyptianJeem) {
        String out = arabicToHebrew(text);
        return egyptianJeem ? egyptianJeem(out) : out;
    }
    /** 55.8: ـه היא כינוי "שלו" בהקשר ברור, לא ة
        נקבית: דמה מנוקדת על ה־ه, مفيش غيره/زيه,
        مع/عند + שם, ותיאום עם כינוי ـه/ـته בצד השני
        של و. סמיכות נקבית (صديقه العمر) נשמרת. */
    private static String pronounHeOverride(String rawTok,
            String cur, String prev, String next) {
        if (cur == null || cur.length() < 3
                || !cur.endsWith("ه")) return null;
        // 61.2: حَيَاتُهُ מנוקד־יחס הוא משפחת
        // حياة (חייאתו), לא חיאתו של הגזע
        // החשוף; מנוקד־אחר נשמר כמקודם
        if (hayahNikud(cur, rawTok) != null) return null;
        // 61.3: رُوحُهُ מנוקד־יחס הוא משפחת
        // روح (רוחו), לא רוחה של הגזע
        // החשוף; מנוקד־אחר נשמר כמקודם
        if (ruhNikud(cur, rawTok) != null) return null;
        if ((" الله لله بالله والله فالله فيه عليه إليه اليه أبوه اخوه أخوه وراه قلبه "
                + "حبيبه كتابه وجهه شبهه صوته اسمه عمره بيته ")
                .contains(" " + cur + " ")) return null;
        boolean vocalizedDamma = rawTok != null
                && (rawTok.contains("هُ")
                    || rawTok.contains("هُّ"));
        boolean prevPronounContext = prev != null
                && (prev.equals("مفيش") || prev.equals("مع")
                    || prev.equals("عند"));
        boolean nextCoordPronoun = next != null
                && next.length() >= 4 && next.charAt(0) == 'و'
                && (next.endsWith("ه") || next.endsWith("ته"));
        boolean prevCoordPronoun = cur.charAt(0) == 'و'
                && prev != null && prev.endsWith("ه");
        if (!vocalizedDamma && !prevPronounContext
                && !nextCoordPronoun && !prevCoordPronoun) {
            return null;
        }
        if (!vocalizedDamma && !prevPronounContext
                && next != null && !nextCoordPronoun
                && isConstructNext(cur, next)) return null;
        String prefix = "";
        String body = cur;
        if (body.length() > 3
                && (body.charAt(0) == 'و' || body.charAt(0) == 'ف')
                && (dictLookup(body.substring(1,
                        body.length() - 1) + "ة") != null
                    || dictLookup(body.substring(1,
                        body.length() - 1)) != null
                    || (" حزن ليل هجر ").contains(" "
                        + body.substring(1,
                            body.length() - 1) + " "))) {
            prefix = body.charAt(0) == 'و' ? "ו" : "פ";
            body = body.substring(1);
        }
        String stem = body.substring(0, body.length() - 1);
        String ta = dictLookup(stem + "ة");
        String he;
        if (ta != null && ta.endsWith("ה")) {
            he = ta.substring(0, ta.length() - 1) + "ו";
        } else {
            String stemHe = dictLookup(stem);
            if (stemHe == null) stemHe = translitWord(stem);
            he = unfinal(stemHe) + "ו";
        }
        if (stem.equals("هجر")) he = "הג׳רו";
        if (stem.equals("زي")) he = "זיו";
        if (stem.equals("غير")) he = "ע׳ירו";
        if (stem.equals("حزن")) he = "חזנו";
        if (stem.equals("ليل")) he = "לילו";
        return prefix + applyFinals(he);
    }
    static String arabicToHebrew(String text) {
        if (text == null || text.isEmpty()) return "";
        StringBuilder result = new StringBuilder();
        String[] lines = text.split("\n", -1);
        for (int li = 0; li < lines.length; li++) {
            if (li > 0) result.append('\n');
            // ביטויים שלמים קודם למילים: إن شاء الله -> אינשאללה
            String lineText = lines[li];
            java.util.List<String> held = new java.util.ArrayList<>();
            for (Map.Entry<String, String> ph : PHRASE_LIST) {
                int at = phraseIndex(lineText, ph.getKey());
                while (at >= 0) {
                    int end = phraseEnd(lineText, at, ph.getKey());
                    boolean leftOk = at == 0
                            || Character.isWhitespace(lineText.charAt(at - 1))
                            || ((lineText.charAt(at - 1) == 'و'
                                    || lineText.charAt(at - 1) == 'ف')
                                && (at - 1 == 0 || Character.isWhitespace(
                                        lineText.charAt(at - 2))));
                    boolean rightOk = end >= lineText.length()
                            || Character.isWhitespace(lineText.charAt(end))
                            || "،.!؟?؛:".indexOf(lineText.charAt(end)) >= 0;
                    if (!leftOk || !rightOk) {
                        at = phraseIndex(lineText, ph.getKey(), at + 1);
                        continue;
                    }
                    String mark = "\uE000" + held.size() + "\uE001";
                    int from = at;
                    String value = ph.getValue();
                    if (at > 0 && (lineText.charAt(at - 1) == 'و'
                            || lineText.charAt(at - 1) == 'ف')
                            && (at - 1 == 0 || Character.isWhitespace(
                                    lineText.charAt(at - 2)))) {
                        from = at - 1;
                        value = (lineText.charAt(at - 1) == 'و'
                                ? "ו" : "פ") + value;
                    }
                    held.add(value);
                    lineText = lineText.substring(0, from) + mark
                            + lineText.substring(end);
                    at = phraseIndex(lineText, ph.getKey());
                }
            }
            String[] toks = lineText.split("(?<=\\s)|(?=\\s)");
            boolean skipSpace = false;
            boolean skipNextWord = false;
            for (int ti = 0; ti < toks.length; ti++) {
                String tok = toks[ti];
                if (tok.trim().isEmpty()) {
                    if (skipSpace) { skipSpace = false; continue; }
                    result.append(tok); continue;
                }
                if (skipNextWord) { skipNextWord = false; continue; }
                // שלילה מצרית מופרדת: ما بقدرش מבקדרש, ما حبيتوش מחביתוש,
                // אחרי 53.0: גם שלילת עתיד ما هروحش מהרוחש,
                // ما هنساش מהנסאש, ما هقدرش מהקדרש נדבקת,
                // ما تحبنيش מתחבניש, ما يهواش מיהואש —
                // ما + פועל הווה ـش נדבקים כפי ששרים.
                // 53.4: גם وما/فما + שלילת ـش נדבקות:
                // وما بشوفهاش ומבשופהאש, وما عنديش ומענדיש,
                // فما بشوفهاش פמבשופהאש (לא ומא בשופהאש).
                String maTok = stripMarks(tok.trim());
                if (maTok.equals("ما") || maTok.equals("وما")
                        || maTok.equals("فما")) {
                    for (int j = ti + 1; j < toks.length; j++) {
                        String nt = stripMarks(toks[j].trim())
                                .replaceAll("[،؟؛٪.,!?;:()\\[\\]]", "");
                        if (nt.isEmpty()) continue;
                        // 54.8: שלילת اتـ/استـ/انـ ـناش/ـوش
                        // מופרדת כפי ששרים בלי אליף מדומה:
                        // ما اتقابلناش מתקאבלנאש (לא מאתקאבלנאש),
                        // ما اتصالحناش מתצאלחנאש, وما اتعلمش
                        // ומתעלמש (ה־ו נשמרת). ما استناش
                        // מאסתנאש נשמרת כמקודם.
                        if (nt.length() >= 6 && nt.endsWith("ش")
                                && (nt.startsWith("ات")
                                    || nt.startsWith("است")
                                    || nt.startsWith("ان"))
                                && !nt.startsWith("استنا")
                                && !nt.startsWith("استني")
                                && !nt.startsWith("انسا")
                                && !nt.startsWith("انسي")) {
                            result.append(maTok.equals("ما") ? ""
                                    : maTok.equals("وما") ? "ו" : "פ");
                            result.append(translitWord("م" + nt));
                            skipSpace = true;
                            skipNextWord = true;
                        } else if (nt.equals("لوش") || nt.equals("لكش")
                                // אחרי 53.4: ما لوش מלוש נדבקת
                                // כמו ما هوش/ما هيش/ما فيش,
                                // לא מא לוש בשתי מילים.
                                || (nt.length() >= 4
                                    && nt.endsWith("ش")
                                && ("بتينكعه".indexOf(nt.charAt(0)) >= 0
                                    || nt.contains("تني")
                                    || (nt.endsWith("نيش")
                                        && "اأإآ".indexOf(
                                                nt.charAt(0)) < 0)
                                    || nt.endsWith("هاش")
                                    // 50.5: עבר+ش/כינוי+ش בכל גזע:
                                    // ما حبيتش/ما سمعتوش/ما شفتوش נדבקים,
                                    // וגם ما هوش/ما هيش/ما فيش.
                                    || nt.endsWith("تش")
                                    || nt.endsWith("توش")
                                    // 50.8: נקבה ما عرفتيش מעריפתיש
                                    || nt.endsWith("تيش")
                                    || nt.equals("هوش")
                                    || nt.equals("هيش")
                                    || nt.equals("فيش")
                                    || nt.equals("حدش")
                                    || nt.equals("فضلش")
                                    // 50.7: עבר+כינוי+ش מופרד נדבק:
                                    // ما عرفتكش מערפתכש,
                                    // ما حبيتهمش מחביתהומש
                                    // 54.9: שלילת־דטיב מופרדת
                                    // נדבקת: ما قلتليش מקולתליש
                                    // (לא מא קלתליש), ما غنيتليش
                                    // מע׳ניתליש, ما كتبتلوش.
                                    || nt.contains("تليش")
                                    || nt.contains("تلوش")
                                    || nt.contains("تلهاش")
                                    || nt.contains("تلكش")
                                    || nt.contains("تكش")
                                    || nt.contains("تهاش")
                                    || nt.contains("تهمش")
                                    || nt.contains("تكيش")
                                    || nt.contains("تكوش")
                                    // 51.1: ما حبيتهش/حبيتهنش/
                                    // حبيتكمش/حبيتكنش/حبيتناش נדבקים
                                    || nt.endsWith("تهش")
                                    || nt.contains("تهنش")
                                    || nt.contains("تكمش")
                                    || nt.contains("تكنش")
                                    || nt.endsWith("تناش")
                                    || nt.equals("بقاش")
                                    // 52.8: שלילת יחס+כינוי מופרדת
                                    // נדבקת: ما معيش מעיש (לא מא
                                    // מעיש), ما معاكش מעאכש,
                                    // ما ليكش מליכש, ما منوش ממנוש,
                                    // כמו ما عنديش מענדיש.
                                    || nt.equals("معيش")
                                    || nt.equals("معييش")
                                    || nt.equals("معاكش")
                                    || nt.equals("معاهوش")
                                    || nt.equals("ليكش")
                                    // 54.6: ما لكش/لكيش/لناش/
                                    // لهمش/لهومش/لهنش נדבקות
                                    // כמו ما ليش/لهاش/لوش:
                                    // מלכש/מלכיש/מלנאש/מלהומש
                                    // (לא מא לכש בשתי מילים).
                                    || nt.equals("لكش")
                                    || nt.equals("لكيش")
                                    || nt.equals("لناش")
                                    || nt.equals("لهمش")
                                    || nt.equals("لهومش")
                                    || nt.equals("لهنش")
                                    || nt.equals("ليهوش")
                                    || nt.equals("منوش")
                                    || nt.equals("عندوش")
                                    || nt.equals("فيهوش")))
                                // 53.9: שלילת עבר מצרית בגזע שאינו
                                // מתחיל ב־بتينكعه נדבקת כמו השאר:
                                // ما حبش מחבש, ما حبوش מחבוש,
                                // ما قالوش מאלוש, ما راحوش מראחוש,
                                // ما جوش מג׳וש, ما سهرش מסהרש,
                                // ما شافش משאפש, ما شافوش משאפוש,
                                // ما غنوش מע׳נוש, וגם وما חבש/فما
                                // שافש (לא מא חבש/מא קאלוש בשתיים).
                                // שם ב־ש נשאר מופרד: ما وحش מא וחש.
                                || (" حبش حبوش قالوش راحوش جوش سهرش "
                                        + "سهروش شافش شافوش غنوش خانش "
                                        + "باعش سابش جابش خدش ماتش فاتش "
                                        + "ضاعش غابش رجعش طلعش نزلش "
                                        + "قعدش وقفش خلصش سافرش حكاش "
                                        + "بكاش مشيش ")
                                        .contains(" " + nt + " ")
                                // 54.0: שלילת רבים ـناش/ـوش נדבקת:
                                // ما شفناش משופנאש, ما سمعناش
                                // מסמענאש, ما سمعوش מסמעוש,
                                // ما ردوش/جاوش/فهموش/قدروش/صدقوش
                                // מרדוש/מג׳אוש/מפהמוש/מקדרוש/מצדקוש.
                                // שם ב־وش נשאר מופרד: ما وحوش/جيوش,
                                // וכמו קודם ما وحش מא וחש.
                                || (nt.length() >= 5
                                    && nt.endsWith("ناش"))
                                || (nt.length() >= 4
                                    && nt.endsWith("وش")
                                    && !(" وحوش جيوش عروش نقوش رموش ")
                                        .contains(" " + nt + " "))
                                // 54.5: שלילת בינוני/עבר ـش מופרדת
                                // נדבקת בכל גזע: ما فاكرش מפאכרש,
                                // ما سامعش/شايفش/رايحش/جايش/قاعدش/
                                // واقفش/صاحيش/ماشيش/فاضيش, ما فهمش/
                                // قراش/رضاش/خافش/قامش/طارش/زارش/
                                // رقصش/شربش/أكلش/لبسش/تعبش/زعلش/
                                // فرحش/حزنش/كبرش/عاشش (לא מא פאכרש).
                                // שם ב־ש נשאר מופרד: ما وحش מא וחש.
                                || (" فاكرش سامعش شايفش رايحش جايش "
                                        + "قاعدش واقفش صاحيش ماشيش "
                                        + "فاضيش راضيش فهمش قراش رضاش "
                                        + "خافش قامش طارش زارش رقصش "
                                        + "شربش أكلش اكلش لبسش تعبش "
                                        + "زعلش فرحش حزنش كبرش صغرش "
                                        + "عاشش فاكرهش سامعهش شايفهش "
                                        + "عارفهش عايزهش فاكرهمش "
                                        + "سامعهمش شايفهمش عارفهمش "
                                        + "عايزهمش ")
                                        .contains(" " + nt + " ")
                                // 54.5: שלילת ـانش/ـينش/כינוי+ש
                                // נדבקת: ما زعلانش מזעלאנש, ما
                                // فاكرينش מפאכרינש, ما فاكركيش/
                                // سامعكوش/شايفهمش. רק גזע ـان/ـين
                                // מוכר או כינוי־ש מפורש, לא שם ב־ש.
                                || (nt.length() >= 5
                                    && (nt.endsWith("انش")
                                        || nt.endsWith("ينش"))
                                    && dictLookup(nt.substring(0,
                                            nt.length() - 1)) != null)
                                || (nt.length() >= 6
                                    && (nt.endsWith("كيش")
                                        || nt.endsWith("كوش")
                                        || nt.endsWith("همش")
                                        || nt.endsWith("هنش")
                                        || nt.endsWith("كمش")
                                        || nt.endsWith("كنش")))) {
                            result.append(maTok.equals("ما") ? "מ"
                                    : maTok.equals("وما") ? "ומ" : "פמ");
                            skipSpace = true;
                        } else if (nt.length() >= 4
                                && nt.endsWith("ش")
                                && "اأإآ".indexOf(nt.charAt(0)) >= 0) {
                            // שלילת מדבר־א מופרדת כפי ששרים:
                            // ما اعرفش מערפש, ما اشوفش משופש,
                            // ما احبش מחבש, ما اقولش מאקולש,
                            // ما اسمعش מסמעש, ما ارجعش מרג׳עש —
                            // כמו הצורה המחוברת ماعرفش, לא
                            // מא אערפש בשתי מילים. ما بغيتش/
                            // ما نقدرش מגרבי אינם מדבר־א ב־א
                            // ונשארים מופרדים כמקודם.
                            String verbTok = toks[j].trim();
                            int lastAr = -1;
                            for (int i = 0; i < verbTok.length(); i++) {
                                char c = verbTok.charAt(i);
                                if (c >= '\u0600' && c <= '\u06FF'
                                        && "،؟؛٪".indexOf(c) < 0) {
                                    lastAr = i;
                                }
                            }
                            // 54.8: وما/فما + מדבר־א שומרות
                            // ו/פ: وما اعرفش ומערפש, فما اشوفش
                            // פמשופש (לא מערפש/משופש בלי חיבור).
                            result.append(maTok.equals("ما") ? ""
                                    : maTok.equals("وما") ? "ו" : "פ");
                            result.append(translitWord("م" + nt));
                            if (lastAr >= 0
                                    && lastAr + 1 < verbTok.length()) {
                                result.append(verbTok
                                        .substring(lastAr + 1)
                                        .replace('،', ',')
                                        .replace('؟', '?')
                                        .replace('؛', ';'));
                            }
                            skipSpace = true;
                            skipNextWord = true;
                        }
                        break;
                    }
                    if (skipSpace) continue;
                }
                int start = -1, end = -1;
                for (int i = 0; i < tok.length(); i++) {
                    char c = tok.charAt(i);
                    // פיסוק ערבי לא חלק מהמילה: חכאית גרמי, נשאר נכון
                    if (c >= '\u0600' && c <= '\u06FF'
                            && "،؟؛٪".indexOf(c) < 0) {
                        if (start < 0) start = i; end = i;
                    }
                }
                if (start < 0) { result.append(tok); continue; }
                // 57.9: כתיב מעורב عندكי (כינוי נקבה
                // בי״ת עברית) הוא מילה אחת עינדכי,
                // לא עינדך + י; רק צורת عند מדויקת.
                // כך גם تحتكי תחתכי, לא תחתך + י,
                // ו־فوقكי פוקכי, לא פוקך + י,
                // ו־جنبكי ג׳נבכי, לא ג׳נבך + י,
                // ו־ضدكי דידכי, לא דידך + י,
                // ו־وراكי וראכי, לא וראך + י,
                // ו־قبلكי קבלכי, לא קבלך + י,
                // ו־بعدكי בעדכי, לא בעדך + י,
                // ו־حولكי חולכי, לא חולך + י,
                // ו־خلفكי ח׳לפכי, לא ח׳לפך + י,
                // ו־أمامكי אמאמכי, לא אמאמך + י,
                // ו־وسطكי וסטכי, לא וסטך + י,
                // ו־لديكי לדיכי, לא לדיך + י,
                // ו־تجاهكי תג׳אהכי, לא תג׳אהך + י,
                // ו־نحوكי נחוכי, לא נחוך + י,
                // ו־حيالكי חיאלכי, לא חיאלך + י,
                // ו־صوبكי צובכי, לא צובך + י,
                // ו־قبالكי קבאלכי, לא קבאלך + י,
                // ו־شطركי שטרכי, לא שטרך + י,
                // ו־إزاءكי איזאכי, לא איזאך + י,
                // ו־تلقاءكי תלקאכי, לא תלקאך + י,
                // ו־لدنكי לדונכי, לא לדונך + י,
                // ו־قربكי קרבכי, לא קרבך + י,
                // ו־حسبكי חסבכי, לא חסבך + י,
                // ו־خلالكי ח׳לאלכי, לא ח׳לאלך + י,
                // ו־عبركי עברכי, לא עברך + י,
                // ו־إثركי אית׳רכי, לא אית׳רך + י,
                // ו־حذوكי חד׳וכי, לא חד׳וך + י,
                // ו־رغمكי רע׳מכי, לא רע׳מך + י,
                // ו־بدلكי בדלכי, לא בדלך + י,
                // ו־عيونكי עיונכי, לא עיונך + י,
                // ו־قلبكי קלבכי, לא קלבך + י,
                // ו־روحكי רוחכי, לא רוחך + י
                if (end + 1 < tok.length()
                        && tok.charAt(end + 1) == 'י'
                        && (indForms(stripMarks(
                            tok.substring(start, end + 2)))
                            != null
                            || tahtForms(stripMarks(
                            tok.substring(start, end + 2)))
                            != null
                            || fawqForms(stripMarks(
                            tok.substring(start, end + 2)))
                            != null
                            || janbForms(stripMarks(
                            tok.substring(start, end + 2)))
                            != null
                            || diddForms(stripMarks(
                            tok.substring(start, end + 2)))
                            != null
                            || waraForms(stripMarks(
                            tok.substring(start, end + 2)))
                            != null
                            || qablForms(stripMarks(
                            tok.substring(start, end + 2)))
                            != null
                            || baadForms(stripMarks(
                            tok.substring(start, end + 2)))
                            != null
                            || hawlForms(stripMarks(
                            tok.substring(start, end + 2)))
                            != null
                            || khalfForms(stripMarks(
                            tok.substring(start, end + 2)))
                            != null
                            || amamForms(stripMarks(
                            tok.substring(start, end + 2)))
                            != null
                            || wastForms(stripMarks(
                            tok.substring(start, end + 2)))
                            != null
                            || ladaForms(stripMarks(
                            tok.substring(start, end + 2)))
                            != null
                            || tijahForms(stripMarks(
                            tok.substring(start, end + 2)))
                            != null
                            || nahwForms(stripMarks(
                            tok.substring(start, end + 2)))
                            != null
                            || hiyalForms(stripMarks(
                            tok.substring(start, end + 2)))
                            != null
                            || sawbForms(stripMarks(
                            tok.substring(start, end + 2)))
                            != null
                            || qibalForms(stripMarks(
                            tok.substring(start, end + 2)))
                            != null
                            || shatrForms(stripMarks(
                            tok.substring(start, end + 2)))
                            != null
                            || izaForms(stripMarks(
                            tok.substring(start, end + 2)))
                            != null
                            || tilqaForms(stripMarks(
                            tok.substring(start, end + 2)))
                            != null
                            || ladunForms(stripMarks(
                            tok.substring(start, end + 2)))
                            != null
                            || qurbForms(stripMarks(
                            tok.substring(start, end + 2)))
                            != null
                            || hasbForms(stripMarks(
                            tok.substring(start, end + 2)))
                            != null
                            || khilalForms(stripMarks(
                            tok.substring(start, end + 2)))
                            != null
                            || abrForms(stripMarks(
                            tok.substring(start, end + 2)))
                            != null
                            || ithrForms(stripMarks(
                            tok.substring(start, end + 2)))
                            != null
                            || hadhwForms(stripMarks(
                            tok.substring(start, end + 2)))
                            != null
                            || raghmForms(stripMarks(
                            tok.substring(start, end + 2)))
                            != null
                            || badalForms(stripMarks(
                            tok.substring(start, end + 2)))
                            != null
                            || uyunForms(stripMarks(
                            tok.substring(start, end + 2)))
                            != null
                            || qalbForms(stripMarks(
                            tok.substring(start, end + 2)))
                            != null
                            || hayahForms(stripMarks(
                            tok.substring(start, end + 2)))
                            != null
                            || ruhForms(stripMarks(
                            tok.substring(start, end + 2)))
                            != null)) {
                    end++;
                }
                // סמיכות: ة נהגית ת לפני ال, וגם לפני כינוי־שייכות
                // (حكاية غرامي -> חכאית גרמי, ليلة حبي -> לילת חובי)
                boolean construct = false;
                String curWord = stripMarks(tok.substring(start, end + 1));
                for (int j = ti + 1; j < toks.length; j++) {
                    String nt = stripMarks(toks[j].trim())
                            .replaceAll("[،؟؛٪.,!?;:()\\[\\]]", "");
                    if (nt.isEmpty()) continue;
                    // סמיכות: ة נהגית ת לפני שם/כינוי (حكاية حب, مدرسة بنتي,
                    // ليلة عمر) — אבל לא לפני פועל (ليلة تمضي) ולא לפני
                    // תואר נקבי (مدرسة كبيرة).
                    // ביטוי מוחזק אחרי ة (حكاية على طول) אינו סמיכות
                    if (nt.indexOf('\uE000') >= 0) break;
                    // ة בכתיב מצרי בה״א (صوره القمر, حكايه غرامي) רק
                    // לפני ال או בצורת־ة מוכרת; כינוי ه (حبيبه قلبه,
                    // عليه عليها, كتابه على) אינו ة ולא הופך ת.
                    // 50.1: ראש סמיכות בה״א גם עם תחילית ו/פ
                    // (وحكايه غرامي/ونهايه حياتي), וראשים חסרים
                    // نهايه/بدايه/حقيقه/سعاده לפני כינוי־שייכות.
                    // ו שורשית (ورده) אינה תחילית: בודקים גם
                    // את המילה המלאה וגם בלי ו/פ (وحكايه).
                    String curTaBase = curWord;
                    if (curWord.length() > 3
                            && (curWord.charAt(0) == 'و'
                                || curWord.charAt(0) == 'ف')) {
                        String stripped = curWord.substring(1);
                        if (stripped.endsWith("ه")
                                && dictLookup(stripped.substring(0,
                                        stripped.length() - 1)
                                        + "ة") != null) {
                            curTaBase = stripped;
                        }
                    }
                    boolean taHead = curWord.endsWith("ة")
                            || curWord.equals("حياة")
                            || curWord.equals("وحياة")
                            || curWord.equals("فحياة")
                            || (curTaBase.length() >= 3
                                && curTaBase.endsWith("ه")
                                && !curTaBase.endsWith("اه")
                                && (nt.startsWith("ال")
                                    || (" حكايه مدرسه ليله صوره كلمه ساعه زهره قصه بدايه نهايه فرحه مره سنه حاجه لعبه اغنيه دوله سلامه نظره ضحكه لحظه سيره سهره ورده مدينه رقصه غنوه نجمه قمره شمسه حقيقه سعاده كرامه "
                                            .contains(" " + curTaBase + " ")))
                                && !(" عليه إليه اليه لديه حواليه منه إنته انته حبيبه قلبه صوته كتابه وجهه اسمه عمره بيته وجه كره شبه يشبه فقه وله نبيه فقيه سفيه كريه "
                                            .contains(" " + curWord + " "))
                                && !(" عليه إليه اليه لديه حواليه منه إنته انته حبيبه قلبه صوته كتابه وجهه اسمه عمره بيته وجه كره شبه فقه وله نبيه فقيه سفيه كريه "
                                            .contains(" " + curTaBase + " "))
                                && dictLookup(curTaBase.substring(0,
                                        curTaBase.length() - 1)
                                        + "ة") != null);
                    // פסיק/סוף־משפט אחרי ة הוא הפסקה, לא סמיכות:
                    // خسارة، خسارة، فراقك — ח׳סארה, לא ח׳סארת
                    boolean pauseAfter = tok.substring(end + 1)
                            .matches(".*[،.!؟?؛:].*");
                    construct = taHead && !pauseAfter
                            && isConstructNext(curWord, nt);
                    break;
                }
                result.append(tok, 0, start);
                // 54.3: إن/أن לפני שם מיודע נהגות אינא/אנא
                // (إن الحب אינא אלחוב), לא אין/אן של תנאי.
                String curClean = stripMarks(
                        tok.substring(start, end + 1));
                String override = null;
                {
                    String prevWord = null, nextWord = null;
                    for (int j = ti - 1; j >= 0; j--) {
                        String pw = stripMarks(toks[j].trim())
                                .replaceAll("[،؟؛٪.,!?;:()\\[\\]]", "");
                        if (!pw.isEmpty()) { prevWord = pw; break; }
                    }
                    for (int j = ti + 1; j < toks.length; j++) {
                        String nw = stripMarks(toks[j].trim())
                                .replaceAll("[،؟؛٪.,!?;:()\\[\\]]", "");
                        if (!nw.isEmpty()) { nextWord = nw; break; }
                    }
                    override = pronounHeOverride(
                            tok.substring(start, end + 1),
                            curClean, prevWord, nextWord);
                }
                if (override == null
                        && (curClean.equals("إن")
                            || curClean.equals("أن"))) {
                    for (int j = ti + 1; j < toks.length; j++) {
                        String nx = stripMarks(toks[j].trim())
                                .replaceAll("[،؟؛٪.,!?;:()\\[\\]]", "");
                        if (nx.isEmpty()) continue;
                        if (nx.startsWith("ال")) {
                            override = curClean.equals("إن")
                                    ? "אינא" : "אנא";
                        }
                        break;
                    }
                }
                result.append(override != null ? override
                        : translitWord(tok.substring(start, end + 1),
                                construct));
                result.append(tok.substring(end + 1)
                        .replace('،', ',').replace('؟', '?')
                        .replace('؛', ';'));
            }
            for (int h = 0; h < held.size(); h++) {
                String mark = "\uE000" + h + "\uE001";
                int at = result.indexOf(mark);
                if (at >= 0) {
                    result.replace(at, at + mark.length(), held.get(h));
                }
            }
        }
        return result.toString().replace('،', ',').replace('؟', '?')
                .replace('؛', ';').replace('٪', '%');
    }

    /* ---------- עברית -> ערבית לחיפוש ---------- */
    private static final Map<Character, String> HE2AR = new HashMap<>();
    private static final Map<String, String> HE_DIGRAPHS = new HashMap<>();
    static {
        String[][] m = {{"א","ا"},{"ב","ب"},{"ג","ج"},{"ד","د"},{"ה","ه"},{"ו","و"},{"ז","ز"},
            {"ח","ح"},{"ט","ط"},{"י","ي"},{"כ","ك"},{"ך","ك"},{"ל","ل"},{"מ","م"},{"ם","م"},
            {"נ","ن"},{"ן","ن"},{"ס","س"},{"ע","ع"},{"פ","ف"},{"ף","ف"},{"צ","ص"},{"ץ","ص"},
            {"ק","ق"},{"ר","ر"},{"ש","ش"},{"ת","ت"}};
        for (String[] p : m) HE2AR.put(p[0].charAt(0), p[1]);
        HE_DIGRAPHS.put("ג׳","ج"); HE_DIGRAPHS.put("ח׳","خ"); HE_DIGRAPHS.put("ת׳","ث");
        HE_DIGRAPHS.put("ד׳","ذ"); HE_DIGRAPHS.put("ץ׳","ض"); HE_DIGRAPHS.put("ט׳","ظ");
        HE_DIGRAPHS.put("ע׳","غ"); HE_DIGRAPHS.put("כ׳","خ"); HE_DIGRAPHS.put("ז׳","ژ");
    }

    private static String hebrewWordToArabic(String w) {
        String clean = w.replaceAll("['’`]", "׳");
        String hit = Dicts.HE2AR_WORDS.get(clean);
        if (hit != null) return hit;
        for (int i = 0; i < clean.length(); i++) {
            char c = clean.charAt(i);
            if (c >= '\u0600' && c <= '\u06FF') return clean; // כבר ערבית
        }
        StringBuilder out = new StringBuilder();
        int i = 0;
        while (i < clean.length()) {
            if (i + 1 < clean.length()) {
                String two = clean.substring(i, i + 2);
                String d = HE_DIGRAPHS.get(two);
                if (d != null) { out.append(d); i += 2; continue; }
            }
            char ch = clean.charAt(i);
            // ה סופית במילה ארוכה היא לרוב ة: מדרסה -> مدرسة, ג׳מילה -> جميلة
            if (ch == 'ה' && i == clean.length() - 1 && clean.length() >= 4
                    && "וי".indexOf(clean.charAt(i - 1)) < 0) {
                out.append('ة');
                i++;
                continue;
            }
            String ar = HE2AR.get(ch);
            if (ar != null) out.append(ar);
            else if ((ch >= 'a' && ch <= 'z') || (ch >= 'A' && ch <= 'Z')
                    || (ch >= '0' && ch <= '9')) out.append(ch);
            i++;
        }
        String s = out.toString();
        if (s.startsWith("اي")) s = "إي" + s.substring(2);
        else if (s.startsWith("او")) s = "أو" + s.substring(2);
        return s;
    }

    static String hebrewToArabic(String text) {
        if (text == null || text.trim().isEmpty()) return "";
        if (text.trim().equals("לילה מוראד")) return "ليلى مراد";
        String[] words = text.trim().split("\\s+");
        StringBuilder b = new StringBuilder();
        for (int i = 0; i < words.length; i++) {
            if (i > 0) b.append(' ');
            b.append(hebrewWordToArabic(words[i]));
        }
        return b.toString();
    }
}
