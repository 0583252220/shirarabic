package com.shirarabic.app;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

/**
 * חיפוש ומילים מהמקורות הציבוריים שהאתר משתמש בהם:
 * חיפוש מטא־דאטה בלבד (Piped / Lemnos), מילים מ־LRCLIB.
 * אין כאן הורדת שמע/וידאו מיוטיוב ואין עקיפת הגנות.
 */
final class Net {
    private Net() {}

    private static final String[] PIPED = {
        "https://pipedapi.ducks.party", "https://pipedapi.kavin.rocks",
        "https://pipedapi-libre.kavin.rocks", "https://api.piped.projectsegfau.lt",
        "https://piped-api.garudalinux.org", "https://pipedapi.reallyaweso.me",
        "https://pipedapi.privacy.com.de", "https://pipedapi.osphost.fi",
        "https://api.piped.yt", "https://pipedapi.adminforge.de",
        "https://api.piped.private.coffee", "https://pipedapi.leptons.xyz"
    };

    /** ביטול אמיתי של חיפוש ישן: מנתק חיבורים פעילים, לא רק מסתיר תוצאה. */
    static final class SearchControl {
        private SearchControl parent;
        SearchControl child() {
            SearchControl c = new SearchControl();
            c.parent = this;
            return c;
        }
        private final java.util.concurrent.atomic.AtomicBoolean cancelled =
                new java.util.concurrent.atomic.AtomicBoolean(false);
        private final java.util.Set<HttpURLConnection> active =
                java.util.Collections.synchronizedSet(
                        new java.util.HashSet<>());
        boolean cancelled() {
            return cancelled.get()
                    || (parent != null && parent.cancelled());
        }
        void cancel() {
            cancelled.set(true);
            synchronized (active) {
                for (HttpURLConnection c : new ArrayList<>(active)) {
                    try { c.disconnect(); } catch (Exception ignored) {}
                    // לא משאירים חיבור מת אצל האב: ביטול מאוחר שלו
                    // לא ינתק שוב ולא יצבור חיבורים ישנים.
                    for (SearchControl a = parent; a != null;
                            a = a.parent) {
                        synchronized (a.active) { a.active.remove(c); }
                    }
                }
                active.clear();
            }
        }
        boolean register(HttpURLConnection c) {
            // רישום וביטול באותו מנעול: חיבור שנרשם בדיוק בזמן
            // ביטול לא יוצא לרשת ולא נשאר תקוע בסט אחרי ניתוק.
            synchronized (active) {
                if (cancelled()) { c.disconnect(); return false; }
                active.add(c);
                if (parent != null && !parent.register(c)) {
                    active.remove(c);
                    c.disconnect();
                    return false;
                }
                if (cancelled()) {
                    active.remove(c);
                    // גם מהאבות: חיבור מת לא נשאר בסט שלהם לנצח
                    for (SearchControl a = parent; a != null;
                            a = a.parent) {
                        synchronized (a.active) { a.active.remove(c); }
                    }
                    c.disconnect();
                    return false;
                }
                return true;
            }
        }
        void unregister(HttpURLConnection c) {
            synchronized (active) {
                active.remove(c);
                if (parent != null) parent.unregister(c);
            }
        }
    }

    static String get(String url, int timeoutMs) throws Exception {
        return get(url, timeoutMs, null);
    }

    static String get(String url, int timeoutMs,
                      SearchControl control) throws Exception {
        return get(url, timeoutMs, control, 2_000_000);
    }

    static String get(String url, int timeoutMs,
                      SearchControl control, int maxChars)
            throws Exception {
        // timeout=0 ב־HttpURLConnection הוא אינסופי: תקציב
        // שנגמר אצל הקורא לא הופך לבקשה שתלויה לנצח.
        final int timeout = Math.max(500,
                Math.min(15000, timeoutMs));
        final int cap = Math.max(10_000, maxChars);
        // 50.3: הפניות ידניות עד 3 קפיצות, כל קפיצה רק למארח
        // צפוי — הפניה אוטומטית עקפה את שער מארח־הכתוביות.
        String current = url;
        long getStartMs = System.currentTimeMillis();
        for (int hop = 0; hop <= 3; hop++) {
            if (control != null && control.cancelled()) {
                throw new java.io.InterruptedIOException(
                        "search cancelled");
            }
            // הפניה לא מאפסת תקציב: כל הקפיצות יחד בתוך
            // חלון הקריאה של הבקשה המקורית.
            int hopTimeout = Logic.hopTimeoutMs(timeout,
                    System.currentTimeMillis() - getStartMs);
            if (hopTimeout <= 0) {
                throw new java.io.IOException("response too slow");
            }
            HttpURLConnection c = (HttpURLConnection)
                    new URL(current).openConnection();
            if (control != null && !control.register(c)) {
                c.disconnect();
                throw new java.io.InterruptedIOException(
                        "search cancelled");
            }
            try {
                c.setInstanceFollowRedirects(false);
                c.setConnectTimeout(hopTimeout);
                c.setReadTimeout(hopTimeout);
                c.setRequestProperty("User-Agent", "shirarabic-android");
                c.setRequestProperty("Accept", "application/json");
                c.setRequestProperty("Accept-Encoding", "gzip");
                int code = c.getResponseCode();
                if (code == 301 || code == 302 || code == 303
                        || code == 307 || code == 308) {
                    String loc = c.getHeaderField("Location");
                    if (loc == null || loc.trim().isEmpty()
                            || hop == 3) {
                        throw new java.io.IOException("HTTP " + code);
                    }
                    String next = new URL(new URL(current), loc.trim())
                            .toString();
                    if (!Logic.redirectAllowed(current, next)) {
                        throw new java.io.IOException(
                                "redirect host blocked");
                    }
                    current = next;
                    continue;
                }
                if (code < 200 || code >= 300) {
                    throw new java.io.IOException("HTTP " + code);
                }
                InputStream raw = c.getInputStream();
                String enc = c.getContentEncoding();
                if (enc != null && enc.toLowerCase()
                        .contains("gzip")) {
                    raw = new java.util.zip.GZIPInputStream(raw);
                }
                try (InputStream in = raw;
                     BufferedReader r = new BufferedReader(
                             new InputStreamReader(in,
                                     StandardCharsets.UTF_8))) {
                    StringBuilder b = new StringBuilder();
                    char[] buf = new char[8192];
                    int n;
                    while (b.length() < cap
                            && (n = r.read(buf)) != -1) {
                        if (Logic.responseReadExpired(getStartMs,
                                System.currentTimeMillis(), timeout)) {
                            throw new java.io.IOException(
                                    "response too slow");
                        }
                        if (n > 0) {
                            b.append(buf, 0, Math.min(n,
                                    cap - b.length()));
                        }
                    }
                    if (Logic.responseTruncated(b.length(), cap)
                            && r.read() != -1) {
                        throw new java.io.IOException(
                                "response too large");
                    }
                    return b.toString();
                }
            } finally {
                if (control != null) control.unregister(c);
                c.disconnect();
            }
        }
        throw new java.io.IOException("too many redirects");
    }

    /** כותרות ממקור אחד מגיעות עם ישויות HTML: בלי פענוח הן
     *  מוצגות כ־&amp; וגם שער הרלוונטיות מפספס התאמה. */
    static String decodeEntities(String s) {
        if (s == null || s.indexOf('&') < 0) return s;
        String out = s.replace("&quot;", "\"").replace("&QUOT;", "\"")
                .replace("&#39;", "'")
                .replace("&apos;", "'").replace("&APOS;", "'")
                .replace("&lt;", "<").replace("&LT;", "<")
                .replace("&gt;", ">").replace("&GT;", ">")
                .replace("&nbsp;", " ").replace("&NBSP;", " ")
                .replace("&rsquo;", "’").replace("&lsquo;", "‘")
                .replace("&rdquo;", "”").replace("&ldquo;", "“")
                .replace("&hellip;", "…").replace("&mdash;", "—")
                .replace("&ndash;", "–").replace("&middot;", "·")
                .replace("&bull;", "•").replace("&Tab;", " ")
                .replace("&NewLine;", " ")
                .replace("&laquo;", "«").replace("&raquo;", "»")
                .replace("&copy;", "©").replace("&reg;", "®")
                .replace("&trade;", "™").replace("&deg;", "°")
                .replace("&plusmn;", "±").replace("&times;", "×")
                .replace("&divide;", "÷").replace("&micro;", "µ")
                .replace("&para;", "¶").replace("&sect;", "§")
                .replace("&euro;", "€").replace("&pound;", "£")
                .replace("&yen;", "¥").replace("&cent;", "¢")
                .replace("&iexcl;", "¡").replace("&iquest;", "¿")
                .replace("&szlig;", "ß").replace("&eacute;", "é")
                .replace("&egrave;", "è").replace("&agrave;", "à")
                .replace("&ccedil;", "ç").replace("&ntilde;", "ñ")
                .replace("&ouml;", "ö").replace("&uuml;", "ü")
                .replace("&auml;", "ä").replace("&aring;", "å")
                .replace("&oslash;", "ø").replace("&aeLig;", "æ")
                .replace("&aelig;", "æ").replace("&ocirc;", "ô")
                .replace("&icirc;", "î").replace("&ecirc;", "ê")
                .replace("&acirc;", "â").replace("&ucirc;", "û")
                // סימני כיוון/רוחב־אפס כישויות לא מוצגים בכותרת
                .replace("&rlm;", "").replace("&lrm;", "")
                .replace("&zwnj;", "").replace("&zwj;", "")
                .replace("&shy;", "")
                .replace("&comma;", ",").replace("&period;", ".")
                .replace("&colon;", ":").replace("&semi;", ";")
                .replace("&quest;", "?").replace("&excl;", "!")
                .replace("&num;", "#").replace("&sol;", "/")
                .replace("&bsol;", "\\").replace("&verbar;", "|")
                .replace("&lsqb;", "[").replace("&rsqb;", "]")
                .replace("&lcub;", "{").replace("&rcub;", "}");
        // ישות מספרית בלי נקודה־פסיק (&#39 בכותרת) היא
        // אותה ישות, לא טקסט גולמי בכותרת/במילים
        java.util.regex.Matcher hm = java.util.regex.Pattern
                .compile("&#[xX]([0-9a-fA-F]{1,6});?").matcher(out);
        StringBuffer hsb = new StringBuffer();
        while (hm.find()) {
            int cp = Integer.parseInt(hm.group(1), 16);
            hm.appendReplacement(hsb, java.util.regex.Matcher
                    .quoteReplacement(cp >= 32 && cp < 0x110000
                            && !(cp >= 0xD800 && cp <= 0xDFFF)
                            ? new String(Character.toChars(cp)) : " "));
        }
        hm.appendTail(hsb);
        out = hsb.toString();
        java.util.regex.Matcher m = java.util.regex.Pattern
                .compile("&#(\\d{1,6});?").matcher(out);
        StringBuffer sb = new StringBuffer();
        while (m.find()) {
            int cp = Integer.parseInt(m.group(1));
            m.appendReplacement(sb, java.util.regex.Matcher
                    .quoteReplacement(cp >= 32 && cp < 0x110000
                            && !(cp >= 0xD800 && cp <= 0xDFFF)
                            ? new String(Character.toChars(cp)) : " "));
        }
        m.appendTail(sb);
        return sb.toString().replace("&amp;", "&")
                .replace("&AMP;", "&");
    }

    // 58.1: נעליים על שם הזמר (نכס מסחרי, אח של משקפי
    // שמש/בושם/אופנה/תכשיטים) אינן ביצוע שיר, בכל כתב
    // ובכל משטח שעובר ב־Net: שער תוצאות (כולל חלקיות
    // ו"הצג עוד"), הצעות, אלבומים ודף־זמר (רשימות ושירי
    // רשימה). בקשה מפורשת בכל כתב נשמרת בין־כתבית, בלי
    // להציל רעש אחר (מדבקות/טפט/תמונות־בלבד/עיצוב־בלבד/
    // ראיון) ולהפך; קרדיט־עיצוב בשיר אמיתי עובר, ומילה
    // בשיר (قدم/خطوة/רגליים/צעדים) אינה נעליים.
    private static final String[][] SHOES_CREDIT = {
        {"تصميم الأحذية الرياضية", "أحذية رياضية"},
        {"تصميم أحذية رياضية", "أحذية رياضية"},
        {"تصميم الحذاء الرياضي", "حذاء رياضي"},
        {"تصميم حذاء رياضي", "حذاء رياضي"},
        {"تصميم الأحذية", "أحذية"},
        {"تصميم أحذية", "أحذية"},
        {"تصميم الحذاء", "حذاء"},
        {"تصميم حذاء", "حذاء"},
        {"تصميم الكوتشي", "كوتشي"},
        {"تصميم كوتشي", "كوتشي"},
        {"تصميم الجزمة", "جزمة"},
        {"تصميم جزمة", "جزمة"},
        {"sneakers design", "sneakers"},
        {"sneaker design", "sneakers"},
        {"shoes design", "shoes"},
        {"shoe design", "shoe"},
        {"footwear design", "footwear"},
        {"עיצוב נעלי ספורט", "נעלי ספורט"},
        {"עיצוב הנעליים", "הנעליים"},
        {"עיצוב נעליים", "נעליים"},
        {"עיצוב סניקרס", "סניקרס"},
        {"עיצוב נעל", "נעל"}};
    private static final String[][] SHOES_PHOTO = {
        {"صورة أحذية رياضية", "أحذية رياضية"},
        {"صور أحذية رياضية", "أحذية رياضية"},
        {"صورة الأحذية الرياضية", "الأحذية الرياضية"},
        {"صور الأحذية الرياضية", "الأحذية الرياضية"},
        {"صورة حذاء رياضي", "حذاء رياضي"},
        {"صور حذاء رياضي", "حذاء رياضي"},
        {"صورة الأحذية", "الأحذية"},
        {"صور الأحذية", "الأحذية"},
        {"صورة أحذية", "أحذية"},
        {"صور أحذية", "أحذية"},
        {"صورة الحذاء", "الحذاء"},
        {"صور الحذاء", "الحذاء"},
        {"صورة حذاء", "حذاء"},
        {"صور حذاء", "حذاء"},
        {"صورة الكوتشي", "الكوتشي"},
        {"صور الكوتشي", "الكوتشي"},
        {"صورة كوتشي", "كوتشي"},
        {"صور كوتشي", "كوتشي"},
        {"صورة الجزمة", "الجزمة"},
        {"صور الجزمة", "الجزمة"},
        {"صورة جزمة", "جزمة"},
        {"صور جزمة", "جزمة"},
        {"sneakers photos", "sneakers"},
        {"sneakers photo", "sneakers"},
        {"sneakers pictures", "sneakers"},
        {"sneakers picture", "sneakers"},
        {"sneaker photos", "sneakers"},
        {"sneaker photo", "sneakers"},
        {"shoes photos", "shoes"},
        {"shoes photo", "shoes"},
        {"shoes pictures", "shoes"},
        {"shoes picture", "shoes"},
        {"shoe photos", "shoe"},
        {"shoe photo", "shoe"},
        {"footwear photos", "footwear"},
        {"footwear photo", "footwear"},
        {"תמונות נעלי ספורט", "נעלי ספורט"},
        {"תמונת נעלי ספורט", "נעלי ספורט"},
        {"תמונות נעליים", "נעליים"},
        {"תמונת נעליים", "נעליים"},
        {"תמונות סניקרס", "סניקרס"},
        {"תמונת סניקרס", "סניקרס"},
        {"תמונות נעל", "נעל"},
        {"תמונת נעל", "נעל"}};

    private static String shoesReplacePhrase(String text,
            String phrase, String replacement) {
        // כתיב أ/ا ו־ة/ه הוא אותה צורה; לטינית בלי רגישות
        // לאותיות גדולות. החלפה כמחרוזת־משנה שומרת תחילית
        // מחוברת (وتصميم الأحذية / בעיצוב נעליים).
        String out = text;
        java.util.Set<String> variants =
                new java.util.LinkedHashSet<>();
        variants.add(phrase);
        variants.add(phrase.replace('أ', 'ا'));
        variants.add(phrase.replace('ة', 'ه'));
        variants.add(phrase.replace('أ', 'ا').replace('ة', 'ه'));
        for (String v : variants) {
            out = out.replaceAll("(?i)"
                    + java.util.regex.Pattern.quote(v),
                    java.util.regex.Matcher
                            .quoteReplacement(replacement));
        }
        return out;
    }

    /** כותרת בלי קרדיט־עיצוב־נעליים: הקרדיט אינו רעש,
        אבל רעש אחר באותה כותרת נשאר ונבדק כרגיל. */
    static String shoesStripCredit(String title) {
        String out = title == null ? "" : title;
        for (String[] p : SHOES_CREDIT) {
            out = shoesReplacePhrase(out, p[0], " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** صورة أحذية/shoes photo/תמונת נעליים כצירוף אחד:
        מילה־תמונה צמודה לנעליים אינה בקשת תמונות־בלבד. */
    static String shoesStripPhoto(String title) {
        String out = title == null ? "" : title;
        for (String[] p : SHOES_PHOTO) {
            out = shoesReplacePhrase(out, p[0], p[1]);
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    private static boolean shoesBaseHit(String text) {
        if (text == null || text.trim().isEmpty()) return false;
        for (String form : new String[]{"حذاء", "أحذية",
                "كوتشي", "جزمة", "shoes", "shoe", "sneakers",
                "sneaker", "footwear"}) {
            if (Logic.noiseWordHit(text, form)) return true;
        }
        // עברית כולל תחיליות מחוברות (בנעליים/לנעליים/
        // הנעליים/ובנעליים); נעלי־ספורט נתפס גם ב"נעלי".
        String he = " " + Logic.normalizeHebrewKey(text) + " ";
        for (String base : new String[]{"נעליימ", "נעל",
                "נעלי", "סניקרס"}) {
            for (String pre : new String[]{"", "ב", "ל", "ה",
                    "ו", "וב", "ול", "וה", "מ", "מה", "ש"}) {
                if (he.contains(" " + pre + base + " ")) {
                    return true;
                }
            }
        }
        return false;
    }

    /** כותרת נעליים (קרדיט־עיצוב לבדו אינו כותרת כזו). */
    static boolean shoesTitleHit(String title) {
        return shoesBaseHit(shoesStripCredit(title));
    }

    /** בקשת נעליים מפורשת בכל כתב, כולל צורת صورة X
        וקרדיט־עיצוב, וכולל הצורה שהמרת־השאילתה הישנה
        יצרה (שويس/نعلييم) כש־Net מקבל רק שאילתה מומרת
        (הצעות): היא מזוהה כבקשה, לא מוצגת כערבית. */
    static boolean shoesExplicitQuery(String query) {
        if (shoesBaseHit(query)) return true;
        if (query == null) return false;
        for (String fake : new String[]{"شويس", "سنياكيرس",
                "فوتويار", "نعلييم", "سنيقرس",
                "نعلي سفورط"}) {
            if (Logic.noiseWordHit(query, fake)) return true;
        }
        return false;
    }

    static boolean shoesNoiseHit(String title, String query) {
        return shoesTitleHit(title)
                && !shoesExplicitQuery(query);
    }

    /** שאילתה לבדיקות Logic: צירוף תמונת־/עיצוב־נעליים
        הופך לבקשת נעליים בלבד, כדי שלא יציל כותרת
        תמונות־בלבד/עיצוב־בלבד; צורה מזויפת הופכת לערבית
        אמיתית כדי שהרלוונטיות תתאים לכותרת ערבית. */
    static String shoesSanitizeQuery(String query) {
        String out = query == null ? "" : query;
        out = shoesStripPhoto(out);
        for (String[] p : SHOES_CREDIT) {
            out = shoesReplacePhrase(out, p[0], p[1]);
        }
        // צורת נעליים בכל כתב הופכת לערבית אחת, כדי
        // שכותרת בכתב אחר תתאים לבקשה מפורשת בין־כתבית
        out = out.replaceAll("(?i)\\bsneakers\\b",
                    "أحذية رياضية")
                .replaceAll("(?i)\\bsneaker\\b",
                    "أحذية رياضية")
                .replaceAll("(?i)\\bshoes\\b", "أحذية")
                .replaceAll("(?i)\\bshoe\\b", "حذاء")
                .replaceAll("(?i)\\bfootwear\\b", "أحذية")
                .replace("נעלי ספורט", "أحذية رياضية")
                .replace("נעלי־ספורט", "أحذية رياضية")
                .replace("בנעליים", "أحذية")
                .replace("לנעליים", "أحذية")
                .replace("הנעליים", "أحذية")
                .replace("נעליים", "أحذية")
                .replace("סניקרס", "أحذية رياضية")
                .replace("بنعلييم", "بالأحذية")
                .replace("لنعلييم", "للأحذية")
                .replace("النعلييم", "الأحذية")
                .replace("نعلي سفورط", "أحذية رياضية")
                .replace("شويس", "أحذية")
                .replace("سنياكيرس", "أحذية رياضية")
                .replace("سنيقرس", "أحذية رياضية")
                .replace("فوتويار", "أحذية")
                .replace("نعلييم", "أحذية");
        return out.replaceAll("\\s+", " ").trim();
    }

    /** כוונת חיפוש בערבית אמיתית, בלי תעתיק מזויף:
        shoes→أحذية, sneakers/נעלי ספורט→أحذية رياضية,
        shoes photo/תמונת נעליים→صورة أحذية,
        shoes design/עיצוב נעליים→تصميم الأحذية. שם הזמר
        מההמרה הקיימת נשמר; רק צורת הנעליים מוחלפת. */
    static String shoesQueryToArabic(String rawQuery,
                                     String arabicQuery) {
        String ar = arabicQuery == null ? "" : arabicQuery;
        String raw = rawQuery == null ? "" : rawQuery;
        if (!shoesExplicitQuery(raw)
                && !shoesExplicitQuery(ar)) {
            return ar;
        }
        String all = raw + " " + ar;
        boolean sneakers = Logic.noiseWordHit(all, "sneakers")
                || Logic.noiseWordHit(all, "sneaker")
                || Logic.noiseWordHit(all, "رياضية")
                || Logic.noiseWordHit(all, "رياضي")
                || Logic.noiseWordHit(all, "سنياكيرس")
                || Logic.noiseWordHit(all, "سنيقرس")
                || all.contains("נעלי ספורט")
                || all.contains("נעלי־ספורט")
                || all.contains("סניקרס")
                || all.contains("نعلي سفورط");
        boolean design = false;
        for (String[] p : SHOES_CREDIT) {
            if (all.toLowerCase().contains(p[0].toLowerCase())
                    || all.contains(p[0].replace('أ', 'ا'))
                    || all.contains(p[0].replace('ة', 'ه'))) {
                design = true; break;
            }
        }
        boolean photo = !design && (Logic.noiseWordHit(all,
                    "صورة") || Logic.noiseWordHit(all, "صور")
                || Logic.noiseWordHit(all, "photo")
                || Logic.noiseWordHit(all, "photos")
                || Logic.noiseWordHit(all, "picture")
                || Logic.noiseWordHit(all, "pictures")
                || all.contains("תמונת")
                || all.contains("תמונות"));
        boolean singular = !sneakers
                && (Logic.noiseWordHit(all, "حذاء")
                    || all.toLowerCase().matches(
                        "(?s).*\\bshoe\\b.*")
                    || (" " + Logic.normalizeHebrewKey(all) + " ")
                        .contains(" נעל "));
        String base = sneakers ? "أحذية رياضية"
                : singular ? "حذاء" : "أحذية";
        String phrase = design
                ? (sneakers ? "تصميم الأحذية الرياضية"
                        : "تصميم الأحذية")
                : photo ? "صورة " + base : base;
        // ליבת השאילתה בלי כל צורות הנעליים/תמונה/עיצוב,
        // ואז הצירוף האמיתי אחד — בלי כפילות ובלי מזויף.
        String core = " " + shoesSanitizeQuery(ar) + " ";
        for (String tok : new String[]{"أحذية رياضية",
                "حذاء رياضي", "الأحذية", "بالأحذية",
                "للأحذية", "أحذية", "الحذاء", "حذاء",
                "الكوتشي", "كوتشي", "الجزمة", "جزمة",
                "رياضية", "رياضي", "shoes", "shoe",
                "sneakers", "sneaker", "footwear",
                "נעליים", "הנעליים", "בנעליים", "לנעליים",
                "נעלי", "נעל", "ספורט", "סניקרס",
                "صورة", "صور", "تصميم", "photo", "photos",
                "picture", "pictures", "design",
                "תמונת", "תמונות", "עיצוב", "شوي"}) {
            core = shoesReplacePhrase(core, " " + tok + " ",
                    " ");
        }
        return (core.trim() + " " + phrase).trim()
                .replaceAll("\\s+", " ");
    }

    private static String shoesCleanTitle(String title) {
        return shoesStripPhoto(shoesStripCredit(title));
    }

    /** שער תוצאות אחיד לנעליים/תיקים/שעונים/כובעים (58.4). */
    static java.util.List<Song> shoesArabicOnly(
            java.util.List<Song> in, String arabicQuery,
            String rawQuery) {
        return familyArabicOnly(in, arabicQuery, rawQuery);
    }

    static int shoesAwareScore(Song s, String arabicQuery,
                               String rawQuery) {
        return familyAwareScore(s, arabicQuery, rawQuery);
    }

    /** הצעות אחידות לנעליים/תיקים/שעונים/כובעים (58.4). */
    static java.util.List<String> shoesCleanSuggestions(
            java.util.List<String> raw, String query) {
        return familyCleanSuggestions(raw, query);
    }

    /** אלבום/רשימה: אותה משפחה כמו בשער; קרדיט־עיצוב
        באלבום אמיתי עובר, רעש אחר עדיין נדחה ב־Logic. */
    static boolean shoesPlaylistNoise(String title,
                                      String query) {
        return familyPlaylistNoise(title, query);
    }

    static boolean shoesPlaylistBelongs(String title,
            String uploader, String artistAr, String artistHe,
            boolean explicitShoes) {
        return familyPlaylistBelongs(title, uploader,
                artistAr, artistHe, explicitShoes, false,
                false, false, false, false, false, false,
                false, false, false, false, false, false, false, false);
    }

    // 58.2: תיקים/תיק יד על שם הזמר (نכס מסחרי, אח של
    // נעליים/אופנה/תכשיטים/בושם) אינם ביצוע שיר, בכל כתב
    // ובכל משטח שעובר ב־Net: שער תוצאות (כולל חלקיות
    // ו"הצג עוד"), הצעות, אלבומים ודף־זמר (רשימות ושירי
    // רשימה) — אחיד עם נעליים דרך פונקציות family למטה,
    // כדי שבקשה מפורשת למשפחה אחת לא תציל את השנייה.
    // בקשה מפורשת בכל כתב נשמרת בין־כתבית, בלי להציל רעש
    // אחר (מדבקות/טפט/תמונות־בלבד/עיצוב־בלבד/ראיון/בושם/
    // אופנה/נעליים) ולהפך; קרדיט־עיצוב בשיר אמיתי עובר,
    // ומילה בשיר (حقيبة السفر/סفر/طريق/מסע/דרך, Baghdad,
    // حقيقة, תעתיקים) אינה תיקים. bag/bags כטוקן עצמאי הם
    // רעש מסחרי, אבל travel bag הוא צירוף־שיר כמו
    // حقيبة السفر ועובר.
    private static final String[][] BAGS_CREDIT = {
        {"تصميم حقائب اليد", "حقائب يد"},
        {"تصميم حقيبة اليد", "حقيبة يد"},
        {"تصميم حقيبة يد", "حقيبة يد"},
        {"تصميم الحقائب", "حقائب"},
        {"تصميم حقائب", "حقائب"},
        {"تصميم الحقيبة", "حقيبة"},
        {"تصميم حقيبة", "حقيبة"},
        {"تصميم الشنطة", "شنطة"},
        {"تصميم شنطة", "شنطة"},
        {"تصميم الشنط", "شنط"},
        {"تصميم شنط", "شنط"},
        {"handbags design", "handbags"},
        {"handbag design", "handbag"},
        {"bags design", "bags"},
        {"bag design", "bag"},
        {"purse design", "purse"},
        {"עיצוב תיקי יד", "תיקי יד"},
        {"עיצוב תיק יד", "תיק יד"},
        {"עיצוב התיקים", "התיקים"},
        {"עיצוב תיקים", "תיקים"},
        {"עיצוב התיק", "התיק"},
        {"עיצוב תיק", "תיק"}};
    private static final String[][] BAGS_PHOTO = {
        {"صورة حقائب اليد", "حقائب اليد"},
        {"صور حقائب اليد", "حقائب اليد"},
        {"صورة حقيبة يد", "حقيبة يد"},
        {"صور حقيبة يد", "حقيبة يد"},
        {"صورة الحقائب", "الحقائب"},
        {"صور الحقائب", "الحقائب"},
        {"صورة حقائب", "حقائب"},
        {"صور حقائب", "حقائب"},
        {"صورة الحقيبة", "الحقيبة"},
        {"صور الحقيبة", "الحقيبة"},
        {"صورة حقيبة", "حقيبة"},
        {"صور حقيبة", "حقيبة"},
        {"صورة الشنطة", "الشنطة"},
        {"صور الشنطة", "الشنطة"},
        {"صورة شنطة", "شنطة"},
        {"صور شنطة", "شنطة"},
        {"صورة الشنط", "الشنط"},
        {"صور الشنط", "الشنط"},
        {"صورة شنط", "شنط"},
        {"صور شنط", "شنط"},
        {"handbags photos", "handbags"},
        {"handbags photo", "handbags"},
        {"handbags pictures", "handbags"},
        {"handbags picture", "handbags"},
        {"handbag photos", "handbag"},
        {"handbag photo", "handbag"},
        {"handbag pictures", "handbag"},
        {"handbag picture", "handbag"},
        {"bags photos", "bags"},
        {"bags photo", "bags"},
        {"bag photos", "bag"},
        {"bag photo", "bag"},
        {"purse photos", "purse"},
        {"purse photo", "purse"},
        {"תמונות תיקי יד", "תיקי יד"},
        {"תמונת תיקי יד", "תיקי יד"},
        {"תמונות תיק יד", "תיק יד"},
        {"תמונת תיק יד", "תיק יד"},
        {"תמונות תיקים", "תיקים"},
        {"תמונת תיקים", "תיקים"},
        {"תמונות תיק", "תיק"},
        {"תמונת תיק", "תיק"}};
    // צירוף־שיר, לא נכס מסחרי: חقيبة السفر / travel bag
    private static final String[] BAGS_TRAVEL = {
        "حقائب السفر", "حقيبة السفر", "حقائب سفر",
        "حقيبة سفر", "travel bags", "travel bag"};

    private static String bagsReplacePhrase(String text,
            String phrase, String replacement) {
        // כמו shoesReplacePhrase, ובנוסף גבול־אות בסוף:
        // עיצוב תיק אינו תחילית של עיצוב תיקון, ותחילית
        // מחוברת לפני הצירוף (وتصميم الحقائب) נשמרת.
        String out = text;
        java.util.Set<String> variants =
                new java.util.LinkedHashSet<>();
        variants.add(phrase);
        variants.add(phrase.replace('أ', 'ا'));
        variants.add(phrase.replace('ة', 'ه'));
        variants.add(phrase.replace('أ', 'ا').replace('ة', 'ه'));
        for (String v : variants) {
            out = out.replaceAll("(?i)"
                    + java.util.regex.Pattern.quote(v)
                    + "(?![\\p{L}])",
                    java.util.regex.Matcher
                            .quoteReplacement(replacement));
        }
        return out;
    }

    private static String bagsReplaceToken(String text,
            String token, String replacement) {
        // טוקן שלם בלבד: تيق אינו בתוך عتيق, תיק אינו
        // בתוך תיקון/תעתיקים, bag אינו בתוך Baghdad.
        return text.replaceAll("(?i)(?<![\\p{L}])"
                + java.util.regex.Pattern.quote(token)
                + "(?![\\p{L}])",
                java.util.regex.Matcher
                        .quoteReplacement(replacement));
    }

    /** כותרת בלי קרדיט־עיצוב־תיקים: הקרדיט אינו רעש,
        אבל רעש אחר באותה כותרת נשאר ונבדק כרגיל. */
    static String bagsStripCredit(String title) {
        String out = title == null ? "" : title;
        for (String[] p : BAGS_CREDIT) {
            out = bagsReplacePhrase(out, p[0], " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** صورة حقيبة/handbag photo/תמונת תיק כצירוף אחד:
        מילה־תמונה צמודה לתיקים אינה בקשת תמונות־בלבד. */
    static String bagsStripPhoto(String title) {
        String out = title == null ? "" : title;
        for (String[] p : BAGS_PHOTO) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    private static String bagsStripTravel(String title) {
        String out = title == null ? "" : title;
        for (String p : BAGS_TRAVEL) {
            out = bagsReplacePhrase(out, p, " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    private static boolean bagsBaseHit(String text) {
        if (text == null || text.trim().isEmpty()) return false;
        // 59.4: محفظة مدرسية/محافظ المدرسة הם ילקוט
        // (תיק בית־ספר בדיאלקטים), ולכן תיקים ולא
        // ארנקים; محفظة/محافظ חשופות הן ארנק (wallets).
        for (String form : new String[]{
                "محفظة مدرسية", "محافظ مدرسية",
                "محفظة المدرسة", "محافظ المدرسة",
                "محفظة مدرسة", "محافظ مدرسة",
                "محفظة المدرسية", "محافظ المدرسية"}) {
            if (Logic.noiseWordHit(text, form)) return true;
        }
        // ערבית כולל תחיליות מחוברות דרך noiseWordHit
        // (بحقيبة/والحقيبة/للحقائب/والشنطة); לטינית בגבול
        // טוקן (bag לא בתוך Baghdad).
        for (String form : new String[]{"حقيبة", "حقائب",
                "شنطة", "شنط", "handbag", "handbags", "bag",
                "bags", "purse", "purses"}) {
            if (Logic.noiseWordHit(text, form)) return true;
        }
        // עברית כולל תחיליות מחוברות (בתיקים/התיקים/
        // לתיק/התיק/תיקי יד); תיקון/תעתיקים אינם תיק.
        String he = " " + Logic.normalizeHebrewKey(text) + " ";
        for (String base : new String[]{"תיקימ"}) {
            for (String pre : new String[]{"", "ב", "ל", "ה",
                    "ו", "וב", "ול", "וה", "מ", "מה", "ש"}) {
                if (he.contains(" " + pre + base + " ")) {
                    return true;
                }
            }
        }
        for (String base : new String[]{"תיק", "תיקי"}) {
            for (String pre : new String[]{"", "ב", "ל", "ה",
                    "ו", "וב", "ול", "וה"}) {
                if (he.contains(" " + pre + base + " ")) {
                    return true;
                }
            }
        }
        return false;
    }

    /** כותרת תיקים (קרדיט־עיצוב או חقيبة السفر לבדם
        אינם כותרת כזו). */
    static boolean bagsTitleHit(String title) {
        return bagsBaseHit(bagsStripTravel(
                bagsStripCredit(title)));
    }

    /** בקשת תיקים מפורשת בכל כתב, כולל צורת صورة X
        וקרדיט־עיצוב, וכולל הצורה שהמרת־השאילתה הישנה
        יצרה (هاندباج/تيقيم) כש־Net מקבל רק שאילתה מומרת
        (הצעות): היא מזוהה כבקשה, לא מוצגת כערבית. */
    static boolean bagsExplicitQuery(String query) {
        if (bagsBaseHit(query)) return true;
        if (query == null) return false;
        for (String fake : new String[]{"هاندباجس",
                "هاندباج", "باجس", "باج", "بورسي", "تيقيم",
                "هتيقيم", "تيق", "هتيق"}) {
            if (Logic.noiseWordHit(query, fake)) return true;
        }
        return false;
    }

    static boolean bagsNoiseHit(String title, String query) {
        return bagsTitleHit(title)
                && !bagsExplicitQuery(query);
    }

    /** שאילתה לבדיקות Logic: צירוף תמונת־/עיצוב־תיקים
        הופך לבקשת תיקים בלבד, כדי שלא יציל כותרת
        תמונות־בלבד/עיצוב־בלבד; כל צורת תיקים בכל כתב
        הופכת לצורה קנונית אחת (حقائب) כדי שכותרת בכתב
        אחר תתאים לבקשה מפורשת בין־כתבית, וצורה מזויפת
        הופכת לערבית אמיתית. */
    static String bagsSanitizeQuery(String query) {
        String out = query == null ? "" : query;
        // 59.4: ילקוט לצורת־התיקים הקנונית, לא לארנקים
        for (String form : new String[]{
                "محافظ المدرسية", "محفظة المدرسية",
                "محافظ مدرسية", "محفظة مدرسية",
                "محافظ المدرسة", "محفظة المدرسة",
                "محافظ مدرسة", "محفظة مدرسة"}) {
            out = bagsReplacePhrase(out, form, "حقائب");
        }
        out = bagsStripPhoto(out);
        for (String[] p : BAGS_CREDIT) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        for (String form : new String[]{"handbags",
                "handbag", "bags", "bag", "purses", "purse"}) {
            out = bagsReplaceToken(out, form, "حقائب");
        }
        // עברית: צירוף ותחיליות מחוברות קודם, ואז טוקן
        // שלם — תיקון/תעתיקים לא נפגעים.
        out = bagsReplacePhrase(out, "תיקי יד", "حقائب");
        out = bagsReplacePhrase(out, "תיק יד", "حقائب");
        for (String form : new String[]{"בתיקים", "לתיקים",
                "התיקים", "ותיקים", "מתיקים", "תיקים",
                "בתיק", "לתיק", "התיק", "ותיק", "תיקי",
                "תיק"}) {
            out = bagsReplaceToken(out, form, "حقائب");
        }
        // ערבית אמיתית, תחיליות מחוברות קודם
        out = bagsReplacePhrase(out, "حقائب اليد", "حقائب");
        out = bagsReplacePhrase(out, "حقيبة اليد", "حقائب");
        out = bagsReplacePhrase(out, "حقيبة يد", "حقائب");
        for (String form : new String[]{"والحقائب",
                "بالحقائب", "للحقائب", "بحقائب", "والحقيبة",
                "بالحقيبة", "للحقيبة", "بحقيبة", "لحقيبة",
                "وحقيبة", "والشنطة", "بالشنطة", "للشنطة",
                "بشنطة", "والشنط", "بالشنط", "للشنط",
                "بشنط", "الحقائب", "الحقيبة", "الشنطة",
                "الشنط", "حقائب", "حقيبة", "شنطة", "شنط"}) {
            out = bagsReplacePhrase(out, form, "حقائب");
        }
        // צורה מזויפת מהמרה ישנה, טוקן שלם בלבד
        for (String fake : new String[]{"هاندباجس",
                "هاندباج", "باجس", "باج", "بورسي", "بتيقيم",
                "هتيقيم", "لتيقيم", "وتيقيم", "تيقيم",
                "بتيق", "هتيق", "لتيق", "وتيق", "تيق"}) {
            out = bagsReplaceToken(out, fake, "حقائب");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** כוונת חיפוש בערבית אמיתית, בלי תעתיק מזויף:
        handbag→حقيبة يد, handbags→حقائب יד, bag→حقيبة,
        bags/תיקים→حقائب, תיק→حقيبة, תיק יד→حقيبة يد,
        תמונת תיק→صورة حقيبة, handbag photo→صورة حقيبة يد,
        handbag design/עיצוב תיקים→تصميم الحقائب,
        travel bag→حقيبة السفر. שם הזמר מההמרה הקיימת
        נשמר; רק צורת התיקים מוחלפת. */
    static String bagsQueryToArabic(String rawQuery,
                                    String arabicQuery) {
        String ar = arabicQuery == null ? "" : arabicQuery;
        String raw = rawQuery == null ? "" : rawQuery;
        if (!bagsExplicitQuery(raw)
                && !bagsExplicitQuery(ar)) {
            return ar;
        }
        String all = raw + " " + ar;
        boolean handbag = Logic.noiseWordHit(all, "handbag")
                || Logic.noiseWordHit(all, "handbags")
                || Logic.noiseWordHit(all, "purse")
                || Logic.noiseWordHit(all, "purses")
                || Logic.noiseWordHit(all, "حقيبة يد")
                || Logic.noiseWordHit(all, "هاندباج")
                || Logic.noiseWordHit(all, "هاندباجس")
                || Logic.noiseWordHit(all, "بورسي")
                || all.contains("תיק יד")
                || all.contains("תיקי יד");
        boolean plural = Logic.noiseWordHit(all, "handbags")
                || Logic.noiseWordHit(all, "bags")
                || Logic.noiseWordHit(all, "حقائب")
                || Logic.noiseWordHit(all, "شنط")
                || Logic.noiseWordHit(all, "هاندباجس")
                || Logic.noiseWordHit(all, "باجس")
                || Logic.noiseWordHit(all, "تيقيم")
                || all.contains("محافظ مدرس")
                || all.contains("محافظ المدرس")
                || all.contains("תיקים");
        boolean design = false;
        for (String[] p : BAGS_CREDIT) {
            if (all.toLowerCase().contains(p[0].toLowerCase())
                    || all.contains(p[0].replace('أ', 'ا'))
                    || all.contains(p[0].replace('ة', 'ه'))) {
                design = true; break;
            }
        }
        boolean photo = !design && (Logic.noiseWordHit(all,
                    "صورة") || Logic.noiseWordHit(all, "صور")
                || Logic.noiseWordHit(all, "photo")
                || Logic.noiseWordHit(all, "photos")
                || Logic.noiseWordHit(all, "picture")
                || Logic.noiseWordHit(all, "pictures")
                || all.contains("תמונת")
                || all.contains("תמונות"));
        boolean travel = !design && !photo
                && (Logic.noiseWordHit(all, "travel")
                    || Logic.noiseWordHit(all, "سفر")
                    || Logic.noiseWordHit(all, "السفر"));
        String base = handbag
                ? (plural ? "حقائب يد" : "حقيبة يد")
                : plural ? "حقائب" : "حقيبة";
        String phrase = design ? "تصميم الحقائب"
                : photo ? "صورة " + base
                : travel ? "حقيبة السفر" : base;
        // ליבת השאילתה בלי כל צורות התיקים/תמונה/עיצוב,
        // ואז הצירוף האמיתי אחד — בלי כפילות ובלי מזויף.
        String core = " " + bagsSanitizeQuery(ar) + " ";
        for (String tok : new String[]{"حقائب", "حقيبة",
                "يد", "اليد", "شنطة", "شنط", "handbag",
                "handbags", "bag", "bags", "purse",
                "תיקים", "התיקים", "בתיקים", "תיק",
                "محفظة", "محافظ", "مدرسية", "المدرسة",
                "مدرسة",
                "صورة", "صور", "تصميم", "photo", "photos",
                "picture", "pictures", "design", "travel",
                "سفر", "السفر", "תמונת", "תמונות",
                "עיצוב"}) {
            core = bagsReplacePhrase(core, " " + tok + " ",
                    " ");
        }
        return (core.trim() + " " + phrase).trim()
                .replaceAll("\\s+", " ");
    }

    private static String bagsCleanTitle(String title) {
        return bagsStripPhoto(bagsStripCredit(title));
    }

    // 58.3: שעון/שעונים על שם הזמר (نכס מסחרי, אח של
    // תיקים/נעליים/משקפי שמש/בושם/אופנה/תכשיטים) אינם
    // ביצוע שיר, בכל כתב ובכל משטח שעובר ב־Net: שער
    // תוצאות (כולל חלקיות ו"הצג עוד"), הצעות, אלבומים
    // ודף־זמר (רשימות ושירי רשימה) — אחיד עם נעליים
    // ותיקים דרך פונקציות family למטה, כדי שבקשה מפורשת
    // למשפחה אחת לא תציל את האחרות. בקשה מפורשת בכל
    // כתב נשמרת בין־כתבית, בלי להציל רעש אחר (מדבקות/
    // טפט/תמונות־בלבד/עיצוב־בלבד/ראיון/בושם/אופנה/
    // נעליים/תיקים) ולהפך; קרדיט־עיצוב בשיר אמיתי
    // עובר, ומילה־בשיר אינה שעון מסחרי: ساعة כ"שעה"
    // בצירוף־זמן (كل ساعة/ساعة الفراق/نصف ساعة), שעון
    // חול, watch כפועל (watch online/watching) ו־hour/
    // שעה אינם מצילים כותרת שעון־יד ולהפך. ساعة לבדה
    // היא הצורה המסחרית (כמו حقيبة לבדה בתיקים); בקשה
    // מפורשת מחזירה אותה.
    private static final String[][] WATCH_CREDIT = {
        {"تصميم ساعات اليد", "ساعات يد"},
        {"تصميم ساعة اليد", "ساعة يد"},
        {"تصميم ساعات يد", "ساعات يد"},
        {"تصميم ساعة يد", "ساعة يد"},
        {"تصميم الساعات الذكية", "ساعات ذكية"},
        {"تصميم ساعة ذكية", "ساعة ذكية"},
        {"تصميم الساعات", "ساعات"},
        {"تصميم ساعات", "ساعات"},
        {"تصميم الساعة", "ساعة"},
        {"تصميم ساعة", "ساعة"},
        {"smartwatches design", "smartwatches"},
        {"smartwatch design", "smartwatch"},
        {"smart watches design", "smart watches"},
        {"smart watch design", "smart watch"},
        {"wristwatches design", "wristwatches"},
        {"wristwatch design", "wristwatch"},
        {"watches design", "watches"},
        {"watch design", "watch"},
        {"clocks design", "clocks"},
        {"clock design", "clock"},
        {"עיצוב שעוני יד", "שעוני יד"},
        {"עיצוב שעון יד", "שעון יד"},
        {"עיצוב שעונים חכמים", "שעונים חכמים"},
        {"עיצוב שעון חכם", "שעון חכם"},
        {"עיצוב השעונים", "השעונים"},
        {"עיצוב שעונים", "שעונים"},
        {"עיצוב השעון", "השעון"},
        {"עיצוב שעון", "שעון"}};
    private static final String[][] WATCH_PHOTO = {
        {"صورة ساعات اليد", "ساعات اليد"},
        {"صور ساعات اليد", "ساعات اليد"},
        {"صورة ساعة يد", "ساعة يد"},
        {"صور ساعة يد", "ساعة يد"},
        {"صورة الساعات الذكية", "الساعات الذكية"},
        {"صور الساعات الذكية", "الساعات الذكية"},
        {"صورة ساعة ذكية", "ساعة ذكية"},
        {"صور ساعة ذكية", "ساعة ذكية"},
        {"صورة الساعات", "الساعات"},
        {"صور الساعات", "الساعات"},
        {"صورة ساعات", "ساعات"},
        {"صور ساعات", "ساعات"},
        {"صورة الساعة", "الساعة"},
        {"صور الساعة", "الساعة"},
        {"صورة ساعة", "ساعة"},
        {"صور ساعة", "ساعة"},
        {"smartwatches photos", "smartwatches"},
        {"smartwatches photo", "smartwatches"},
        {"smartwatch photos", "smartwatch"},
        {"smartwatch photo", "smartwatch"},
        {"smart watch photos", "smart watch"},
        {"smart watch photo", "smart watch"},
        {"wristwatches photos", "wristwatches"},
        {"wristwatches photo", "wristwatches"},
        {"wristwatch photos", "wristwatch"},
        {"wristwatch photo", "wristwatch"},
        {"watches photos", "watches"},
        {"watches photo", "watches"},
        {"watches pictures", "watches"},
        {"watches picture", "watches"},
        {"watch photos", "watch"},
        {"watch photo", "watch"},
        {"watch pictures", "watch"},
        {"watch picture", "watch"},
        {"clocks photos", "clocks"},
        {"clocks photo", "clocks"},
        {"clock photos", "clock"},
        {"clock photo", "clock"},
        {"תמונות שעוני יד", "שעוני יד"},
        {"תמונת שעוני יד", "שעוני יד"},
        {"תמונות שעון יד", "שעון יד"},
        {"תמונת שעון יד", "שעון יד"},
        {"תמונות שעונים חכמים", "שעונים חכמים"},
        {"תמונת שעונים חכמים", "שעונים חכמים"},
        {"תמונות שעון חכם", "שעון חכם"},
        {"תמונת שעון חכם", "שעון חכם"},
        {"תמונות שעונים", "שעונים"},
        {"תמונת שעונים", "שעונים"},
        {"תמונות שעון", "שעון"},
        {"תמונת שעון", "שעון"}};
    // צירוף־שיר/זמן, לא נכס מסחרי: ساعة=שעה, שעון חול,
    // watch כפועל צפייה
    private static final String[] WATCH_SONG = {
        "ساعة من الزمن", "ساعة الفراق", "ساعة الوداع",
        "ساعة اللقاء", "ساعة الحنين", "ساعة الصفر",
        "ساعة واحدة", "نصف ساعة", "نص ساعة", "كل ساعة",
        "آخر ساعة", "أول ساعة", "ساعة زمن",
        "שעון החול", "שעון חול",
        "watch online", "watch live", "watch video",
        "watch now", "watching", "around the clock"};

    /** כותרת בלי קרדיט־עיצוב־שעונים: הקרדיט אינו רעש,
        אבל רעש אחר באותה כותרת נשאר ונבדק כרגיל. */
    static String watchStripCredit(String title) {
        String out = title == null ? "" : title;
        for (String[] p : WATCH_CREDIT) {
            out = bagsReplacePhrase(out, p[0], " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** صورة ساعة/watch photo/תמונת שעון כצירוף אחד:
        מילה־תמונה צמודה לשעונים אינה בקשת תמונות־בלבד. */
    static String watchStripPhoto(String title) {
        String out = title == null ? "" : title;
        for (String[] p : WATCH_PHOTO) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    private static String watchStripSong(String title) {
        String out = title == null ? "" : title;
        for (String p : WATCH_SONG) {
            out = bagsReplacePhrase(out, p, " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    private static boolean watchBaseHit(String text) {
        if (text == null || text.trim().isEmpty()) return false;
        // ערבית כולל תחיליות מחוברות דרך noiseWordHit
        // (بساعة/والساعة/للساعات); לטינית בגבול טוקן
        // (watch לא בתוך watchlist).
        for (String form : new String[]{"ساعة", "ساعات",
                "watch", "watches", "wristwatch",
                "wristwatches", "smartwatch", "smartwatches",
                "clock", "clocks"}) {
            if (Logic.noiseWordHit(text, form)) return true;
        }
        // עברית כולל תחיליות מחוברות (בשעונים/השעונים/
        // לשעון/השעון/שעוני יד); שעון חול נחתך קודם.
        String he = " " + Logic.normalizeHebrewKey(text) + " ";
        for (String base : new String[]{"שעונימ", "שעונ",
                "שעוני"}) {
            for (String pre : new String[]{"", "ב", "ל", "ה",
                    "ו", "וב", "ול", "וה", "מ", "מה", "ש"}) {
                if (he.contains(" " + pre + base + " ")) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean watchFakeHit(String query) {
        if (query == null) return false;
        // הצורה שהמרת־השאילתה הישנה יצרה (واتتش/شعونيم)
        // כש־Net מקבל רק שאילתה מומרת (הצעות): מזוהה
        // כבקשה, לא מוצגת כערבית.
        for (String fake : new String[]{"واتتشيس",
                "واتتش", "وريستواتتش", "سمارتواتتش",
                "كلوككس", "كلوكك", "شعونيم", "هشعونيم",
                "شعوني", "شعون", "هشعون"}) {
            if (Logic.noiseWordHit(query, fake)) return true;
        }
        return false;
    }

    /** כותרת שעונים (קרדיט־עיצוב או צירוף־זמן/שיר לבדם
        אינם כותרת כזו). */
    static boolean watchTitleHit(String title) {
        return watchBaseHit(watchStripSong(
                watchStripCredit(title)));
    }

    /** בקשת שעונים מפורשת בכל כתב, כולל צורת صورة X
        וקרדיט־עיצוב וצורה מזויפת מהמרה ישנה; צירוף־זמן
        (كل ساعة/שעון חול/watch online) לבדו אינו בקשה. */
    static boolean watchExplicitQuery(String query) {
        if (query == null) return false;
        return watchBaseHit(watchStripSong(query))
                || watchFakeHit(query);
    }

    /** שאילתה גולמית שהיא רק זמן/שיר (hour/שעה/كل ساعة/
        שעון חול/watch online): ההמרה שלה ל־ساعة/واتتش
        אינה בקשת שעון מסחרי ולא מצילה כותרת שעון־יד. */
    private static boolean watchSongOnlyQuery(String raw) {
        if (raw == null || raw.trim().isEmpty()) return false;
        if (watchExplicitQuery(watchStripSong(raw))) {
            return false;
        }
        if (watchBaseHit(raw) || watchFakeHit(raw)) return true;
        if (Logic.noiseWordHit(raw, "hour")
                || Logic.noiseWordHit(raw, "hours")) {
            return true;
        }
        String he = " " + Logic.normalizeHebrewKey(raw) + " ";
        for (String w : new String[]{"שעה", "שעות", "השעה",
                "בשעה", "לשעה", "מהשעה"}) {
            if (he.contains(" " + w + " ")) return true;
        }
        return false;
    }

    static boolean watchNoiseHit(String title, String query) {
        return watchTitleHit(title)
                && !watchExplicitQuery(query);
    }

    /** שאילתה לבדיקות Logic: צירוף תמונת־/עיצוב־שעונים
        הופך לבקשת שעונים בלבד, כדי שלא יציל כותרת
        תמונות־בלבד/עיצוב־בלבד; כל צורת שעונים בכל כתב
        הופכת לצורה קנונית אחת (ساعة, כך שצירוף־זמן כמו
        كل ساعة נשאר כמו שהוא) כדי שכותרת בכתב אחר
        תתאים לבקשה מפורשת בין־כתבית, וצורה מזויפת
        הופכת לערבית אמיתית. */
    static String watchSanitizeQuery(String query) {
        String out = query == null ? "" : query;
        out = watchStripPhoto(out);
        for (String[] p : WATCH_CREDIT) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        for (String form : new String[]{"smart watches",
                "smart watch", "wall clocks", "wall clock"}) {
            out = bagsReplacePhrase(out, form, "ساعة");
        }
        for (String form : new String[]{"smartwatches",
                "smartwatch", "wristwatches", "wristwatch",
                "watches", "watch", "clocks", "clock"}) {
            out = bagsReplaceToken(out, form, "ساعة");
        }
        // עברית: צירוף ותחיליות מחוברות קודם, ואז טוקן
        // שלם — שעון חול אינו הופך לשעון מסחרי כאן כי
        // הצירוף עצמו לא מוחלף, רק טוקן שעון שבו.
        for (String form : new String[]{"שעוני יד",
                "שעון יד", "שעונים חכמים", "שעון חכם",
                "שעון קיר"}) {
            out = bagsReplacePhrase(out, form, "ساعة");
        }
        for (String form : new String[]{"בשעונים",
                "לשעונים", "השעונים", "ושעונים", "משעונים",
                "שעונים", "בשעון", "לשעון", "השעון", "ושעון",
                "שעוני", "שעון"}) {
            out = bagsReplaceToken(out, form, "ساعة");
        }
        // ערבית אמיתית, צירוף ותחיליות מחוברות קודם
        for (String form : new String[]{"ساعات اليد",
                "ساعة اليد", "ساعات يد", "ساعة يد",
                "الساعات الذكية", "ساعات ذكية",
                "الساعة الذكية", "ساعة ذكية", "ساعة حائط",
                "والساعات", "بالساعات", "للساعات", "بساعات",
                "والساعة", "بالساعة", "للساعة", "بساعة",
                "لساعة", "وساعة", "الساعات", "الساعة",
                "ساعات", "ساعة"}) {
            out = bagsReplacePhrase(out, form, "ساعة");
        }
        // צורה מזויפת מהמרה ישנה, צירוף וטוקן שלם בלבד
        out = bagsReplacePhrase(out, "سمارت واتتش", "ساعة");
        out = bagsReplacePhrase(out, "شعون حكم", "ساعة");
        out = bagsReplacePhrase(out, "شعون قير", "ساعة");
        for (String fake : new String[]{"واتتشيس",
                "وريستواتتش", "سمارتواتتش", "واتتش",
                "كلوككس", "كلوكك", "بشعونيم", "هشعونيم",
                "لشعونيم", "شعونيم", "شعوني", "بشعون",
                "هشعون", "لشعون", "شعون"}) {
            out = bagsReplaceToken(out, fake, "ساعة");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** כוונת חיפוש בערבית אמיתית, בלי תעתיק מזויף:
        watch→ساعة, watches/שעונים→ساعات,
        wristwatch/שעון יד→ساعة يد,
        smartwatch/שעון חכם→ساعة ذكية,
        wall clock/שעון קיר→ساعة حائط,
        watch photo/תמונת שעון→صورة ساعة,
        watch design/עיצוב שעונים→تصميم الساعات.
        hour/שעה נשארים ساعة כזמן. שם הזמר מההמרה
        הקיימת נשמר; רק צורת השעונים מוחלפת. */
    static String watchQueryToArabic(String rawQuery,
                                     String arabicQuery) {
        String ar = arabicQuery == null ? "" : arabicQuery;
        String raw = rawQuery == null ? "" : rawQuery;
        if (watchSongOnlyQuery(raw)) return ar;
        if (!watchExplicitQuery(raw)
                && !watchExplicitQuery(ar)) {
            return ar;
        }
        String all = raw + " " + ar;
        String low = all.toLowerCase();
        boolean smart = Logic.noiseWordHit(all, "smartwatch")
                || Logic.noiseWordHit(all, "smartwatches")
                || low.contains("smart watch")
                || Logic.noiseWordHit(all, "ذكية")
                || Logic.noiseWordHit(all, "سمارتواتتش")
                || all.contains("שעון חכם")
                || all.contains("שעונים חכמים")
                || all.contains("شعون حكم");
        boolean wrist = Logic.noiseWordHit(all, "wristwatch")
                || Logic.noiseWordHit(all, "wristwatches")
                || Logic.noiseWordHit(all, "ساعة يد")
                || Logic.noiseWordHit(all, "ساعات يد")
                || all.contains("שעון יד")
                || all.contains("שעוני יד")
                || all.contains("شعون يد")
                || all.contains("شعوني يد");
        boolean wall = low.contains("wall clock")
                || Logic.noiseWordHit(all, "حائط")
                || all.contains("שעון קיר")
                || all.contains("شعون قير");
        boolean plural = Logic.noiseWordHit(all, "watches")
                || Logic.noiseWordHit(all, "wristwatches")
                || Logic.noiseWordHit(all, "smartwatches")
                || Logic.noiseWordHit(all, "clocks")
                || Logic.noiseWordHit(all, "ساعات")
                || Logic.noiseWordHit(all, "واتتشيس")
                || Logic.noiseWordHit(all, "شعونيم")
                || all.contains("שעונים")
                || all.contains("שעוני יד");
        boolean design = false;
        for (String[] p : WATCH_CREDIT) {
            if (low.contains(p[0].toLowerCase())
                    || all.contains(p[0].replace('ة', 'ه'))) {
                design = true; break;
            }
        }
        boolean photo = !design && (Logic.noiseWordHit(all,
                    "صورة") || Logic.noiseWordHit(all, "صور")
                || Logic.noiseWordHit(all, "photo")
                || Logic.noiseWordHit(all, "photos")
                || Logic.noiseWordHit(all, "picture")
                || Logic.noiseWordHit(all, "pictures")
                || all.contains("תמונת")
                || all.contains("תמונות"));
        String base = smart
                ? (plural ? "ساعات ذكية" : "ساعة ذكية")
                : wrist ? (plural ? "ساعات يد" : "ساعة يد")
                : wall ? "ساعة حائط"
                : plural ? "ساعات" : "ساعة";
        String phrase = design ? "تصميم الساعات"
                : photo ? "صورة " + base : base;
        // ליבת השאילתה בלי כל צורות השעונים/תמונה/עיצוב,
        // ואז הצירוף האמיתי אחד — בלי כפילות ובלי מזויף.
        String core = " " + watchSanitizeQuery(ar) + " ";
        for (String tok : new String[]{"ساعات", "ساعة",
                "يد", "اليد", "ذكية", "ذكي", "حائط",
                "watch", "watches", "wristwatch",
                "wristwatches", "smartwatch", "smartwatches",
                "smart", "clock", "clocks", "wall",
                "שעונים", "השעונים", "בשעונים", "שעון",
                "השעון", "חכם", "חכמים", "קיר",
                "صورة", "صور", "تصميم", "photo", "photos",
                "picture", "pictures", "design",
                "תמונת", "תמונות", "עיצוב",
                "واتتش", "شعون", "حكم", "قير"}) {
            core = bagsReplacePhrase(core, " " + tok + " ",
                    " ");
        }
        return (core.trim() + " " + phrase).trim()
                .replaceAll("\\s+", " ");
    }

    private static String watchCleanTitle(String title) {
        return watchStripPhoto(watchStripCredit(title));
    }

    /** שער תוצאות אחיד לנעליים/תיקים/שעונים/כובעים (58.4). */
    static java.util.List<Song> watchArabicOnly(
            java.util.List<Song> in, String arabicQuery,
            String rawQuery) {
        return familyArabicOnly(in, arabicQuery, rawQuery);
    }

    static int watchAwareScore(Song s, String arabicQuery,
                               String rawQuery) {
        return familyAwareScore(s, arabicQuery, rawQuery);
    }

    /** הצעות אחידות לנעליים/תיקים/שעונים/כובעים (58.4). */
    static java.util.List<String> watchCleanSuggestions(
            java.util.List<String> raw, String query) {
        return familyCleanSuggestions(raw, query);
    }

    static boolean watchPlaylistNoise(String title,
                                      String query) {
        return familyPlaylistNoise(title, query);
    }

    static boolean watchPlaylistBelongs(String title,
            String uploader, String artistAr, String artistHe,
            boolean explicitWatch) {
        return familyPlaylistBelongs(title, uploader,
                artistAr, artistHe, false, false,
                explicitWatch, false, false, false, false,
                false, false, false, false, false, false,
                false, false, false);
    }


    // 58.4: כובע/כובעים/כובע מצחייה על שם הזמר (נכס
    // מסחרי, אח של שעונים/תיקים/נעליים/משקפי שמש/בושם/
    // אופנה/תכשיטים) אינם ביצוע שיר, בכל כתב ובכל משטח
    // שעובר ב־Net: שער תוצאות (כולל חלקיות ו"הצג עוד"),
    // הצעות, אלבומים ודף־זמר (רשימות ושירי רשימה) —
    // אחיד עם נעליים/תיקים/שעונים דרך פונקציות family
    // למטה, כדי שבקשה מפורשת למשפחה אחת לא תציל את
    // האחרות. בקשה מפורשת בכל כתב נשמרת בין־כתבית, בלי
    // להציל רעש אחר (מדבקות/טפט/תמונות־בלבד/עיצוב־בלבד/
    // ראיון/בושם/אופנה/נעליים/תיקים/שעונים) ולהפך;
    // קרדיט־עיצוב בשיר אמיתי עובר, ומילה־בשיר אינה
    // כובע מסחרי: رأس/شعر/ראש/שיער, אקפלה/cappella,
    // caption/captions, caps lock, hating/capping
    // ו־كآبة (צער, לא كاب) עוברים ואינם מצילים כותרת
    // כובעים ולהפך. كاب היא ערבית אמיתית לכובע מצחייה;
    // هات מזויפת מ־hat מזוהה כבקשה רק בסוף שאילתה או
    // לפני صورة/تصميم, כי هات בערבית היא גם "תן/הבא"
    // במילות שיר.
    private static final String[][] HAT_CREDIT = {
        {"تصميم القبعات الرياضية", "قبعات رياضية"},
        {"تصميم قبعات رياضية", "قبعات رياضية"},
        {"تصميم القبعة الرياضية", "قبعة رياضية"},
        {"تصميم قبعة رياضية", "قبعة رياضية"},
        {"تصميم القبعات", "قبعات"},
        {"تصميم قبعات", "قبعات"},
        {"تصميم القبعة", "قبعة"},
        {"تصميم قبعة", "قبعة"},
        {"تصميم الكابات", "كابات"},
        {"تصميم كابات", "كابات"},
        {"تصميم الكاب", "كاب"},
        {"تصميم كاب", "كاب"},
        {"تصميم الطاقيات", "طاقيات"},
        {"تصميم طاقيات", "طاقيات"},
        {"تصميم الطاقية", "طاقية"},
        {"تصميم طاقية", "طاقية"},
        {"baseball caps design", "baseball caps"},
        {"baseball cap design", "baseball cap"},
        {"hats design", "hats"},
        {"hat design", "hat"},
        {"caps design", "caps"},
        {"cap design", "cap"},
        {"עיצוב כובעי מצחייה", "כובעי מצחייה"},
        {"עיצוב כובע מצחייה", "כובע מצחייה"},
        {"עיצוב הכובעים", "הכובעים"},
        {"עיצוב כובעים", "כובעים"},
        {"עיצוב הכובע", "הכובע"},
        {"עיצוב כובע", "כובע"},
        {"עיצוב מצחיות", "מצחיות"},
        {"עיצוב מצחייה", "מצחייה"}};
    private static final String[][] HAT_PHOTO = {
        {"صورة القبعات الرياضية", "القبعات الرياضية"},
        {"صور القبعات الرياضية", "القبعات الرياضية"},
        {"صورة قبعات رياضية", "قبعات رياضية"},
        {"صور قبعات رياضية", "قبعات رياضية"},
        {"صورة القبعة الرياضية", "القبعة الرياضية"},
        {"صور القبعة الرياضية", "القبعة الرياضية"},
        {"صورة قبعة رياضية", "قبعة رياضية"},
        {"صور قبعة رياضية", "قبعة رياضية"},
        {"صورة القبعات", "القبعات"},
        {"صور القبعات", "القبعات"},
        {"صورة قبعات", "قبعات"},
        {"صور قبعات", "قبعات"},
        {"صورة القبعة", "القبعة"},
        {"صور القبعة", "القبعة"},
        {"صورة قبعة", "قبعة"},
        {"صور قبعة", "قبعة"},
        {"صورة الكابات", "الكابات"},
        {"صور الكابات", "الكابات"},
        {"صورة كابات", "كابات"},
        {"صور كابات", "كابات"},
        {"صورة الكاب", "الكاب"},
        {"صور الكاب", "الكاب"},
        {"صورة كاب", "كاب"},
        {"صور كاب", "كاب"},
        {"صورة الطاقيات", "الطاقيات"},
        {"صور الطاقيات", "الطاقيات"},
        {"صورة طاقيات", "طاقيات"},
        {"صور طاقيات", "طاقيات"},
        {"صورة الطاقية", "الطاقية"},
        {"صور الطاقية", "الطاقية"},
        {"صورة طاقية", "طاقية"},
        {"صور طاقية", "طاقية"},
        {"baseball caps photos", "baseball caps"},
        {"baseball caps photo", "baseball caps"},
        {"baseball cap photos", "baseball cap"},
        {"baseball cap photo", "baseball cap"},
        {"baseball caps pictures", "baseball caps"},
        {"baseball caps picture", "baseball caps"},
        {"baseball cap pictures", "baseball cap"},
        {"baseball cap picture", "baseball cap"},
        {"hats photos", "hats"},
        {"hats photo", "hats"},
        {"hats pictures", "hats"},
        {"hats picture", "hats"},
        {"hat photos", "hat"},
        {"hat photo", "hat"},
        {"hat pictures", "hat"},
        {"hat picture", "hat"},
        {"caps photos", "caps"},
        {"caps photo", "caps"},
        {"caps pictures", "caps"},
        {"caps picture", "caps"},
        {"cap photos", "cap"},
        {"cap photo", "cap"},
        {"cap pictures", "cap"},
        {"cap picture", "cap"},
        {"תמונות כובעי מצחייה", "כובעי מצחייה"},
        {"תמונת כובעי מצחייה", "כובעי מצחייה"},
        {"תמונות כובע מצחייה", "כובע מצחייה"},
        {"תמונת כובע מצחייה", "כובע מצחייה"},
        {"תמונות כובעים", "כובעים"},
        {"תמונת כובעים", "כובעים"},
        {"תמונות כובע", "כובע"},
        {"תמונת כובע", "כובע"},
        {"תמונות מצחיות", "מצחיות"},
        {"תמונת מצחייה", "מצחייה"}};
    // cap כמילה אחרת, לא נכס מסחרי: caps lock
    private static final String[] HAT_SONG = {
        "caps lock", "cap lock", "كابس لوكك", "كاب لوكك"};

    /** כותרת בלי קרדיט־עיצוב־כובעים: הקרדיט אינו רעש,
        אבל רעש אחר באותה כותרת נשאר ונבדק כרגיל. */
    static String hatStripCredit(String title) {
        String out = title == null ? "" : title;
        for (String[] p : HAT_CREDIT) {
            out = bagsReplacePhrase(out, p[0], " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** صورة قبعة/hat photo/תמונת כובע כצירוף אחד:
        מילה־תמונה צמודה לכובעים אינה בקשת תמונות־בלבד. */
    static String hatStripPhoto(String title) {
        String out = title == null ? "" : title;
        for (String[] p : HAT_PHOTO) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    private static String hatStripSong(String title) {
        String out = title == null ? "" : title;
        for (String p : HAT_SONG) {
            out = bagsReplacePhrase(out, p, " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** טוקן לטיני שלם בלבד: hat לא בתוך hating/that,
        cap לא בתוך cappella/caption/capping. */
    private static boolean hatLatinHit(String text,
                                       String... forms) {
        if (text == null) return false;
        for (String tok : text.toLowerCase()
                .split("[^a-z]+")) {
            for (String f : forms) {
                if (tok.equals(f)) return true;
            }
        }
        return false;
    }

    /** كاب כטוקן שלם עם תחיליות מחוברות בלבד
        (بكاب/والكاب/للكاب): noiseWordHit היה תופס גם
        كآبة (צער) כ־كاب+ه, וזו מילה בשיר. */
    private static boolean hatCapArabicHit(String text) {
        if (text == null) return false;
        for (String tok : Logic.normalizeArabicKey(text)
                .split("\\s+")) {
            for (String pre : new String[]{"وال", "بال",
                    "لل", "ول", "وب", "ال", "و", "ب", "ل",
                    ""}) {
                if (!tok.startsWith(pre)) continue;
                String rest = tok.substring(pre.length());
                for (String suf : new String[]{"", "ها",
                        "هم", "هن", "نا", "كم"}) {
                    if (rest.equals("كاب" + suf)) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static boolean hatBaseHit(String text) {
        if (text == null || text.trim().isEmpty()) return false;
        // ערבית כולל תחיליות מחוברות דרך noiseWordHit
        // (بقبعة/والقبعة/للقبعات/والطاقية); كاب בנפרד
        // למעלה, כדי ש־كآبة לא תיתפס.
        for (String form : new String[]{"قبعة", "قبعات",
                "كابات", "طاقية", "طاقيات", "طواقي"}) {
            if (Logic.noiseWordHit(text, form)) return true;
        }
        if (hatCapArabicHit(text)) return true;
        if (hatLatinHit(text, "hat", "hats", "cap", "caps")) {
            return true;
        }
        // עברית כולל תחיליות מחוברות (בכובעים/הכובעים/
        // לכובע/הכובע/כובעי מצחייה); ראש/שיער אינם כאן.
        String he = " " + Logic.normalizeHebrewKey(text) + " ";
        for (String base : new String[]{"כובעימ", "כובע",
                "כובעי", "מצחייה", "מצחיות", "מצחיה"}) {
            for (String pre : new String[]{"", "ב", "ל", "ה",
                    "ו", "וב", "ול", "וה", "מ", "מה", "ש"}) {
                if (he.contains(" " + pre + base + " ")) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean hatFakeHit(String query) {
        if (query == null) return false;
        // הצורה שהמרת־השאילתה הישנה יצרה (هات/كوبعيم/
        // مصحييه/باسيبالل) כש־Net מקבל רק שאילתה מומרת
        // (הצעות): מזוהה כבקשה, לא מוצגת כערבית. كاب
        // אינה כאן כי היא ערבית אמיתית.
        for (String fake : new String[]{"هاتس", "كابس",
                "باسيبالل", "هكوبعيم", "بكوبعيم", "لكوبعيم",
                "وكوبعيم", "كوبعيم", "كوبعي", "هكوبع",
                "بكوبع", "لكوبع", "وكوبع", "كوبع",
                "مصحييه", "مصحيوت", "مصحيه"}) {
            if (Logic.noiseWordHit(query, fake)) return true;
        }
        // هات לבדה: רק כצורת hat מומרת — בסוף השאילתה
        // או לפני صورة/تصميم (hat photo/design). هات
        // قبل מילה אחרת היא "תן/הבא" במילות שיר.
        String[] toks = Logic.normalizeArabicKey(query)
                .split("\\s+");
        for (int i = 0; i < toks.length; i++) {
            if (!toks[i].equals("هات")) continue;
            if (i == toks.length - 1) return true;
            String next = toks[i + 1];
            if (next.equals("صوره") || next.equals("صور")
                    || next.equals("تصميم")) {
                return true;
            }
        }
        return false;
    }

    /** כותרת כובעים (קרדיט־עיצוב או caps lock לבדם
        אינם כותרת כזו). */
    static boolean hatTitleHit(String title) {
        return hatBaseHit(hatStripSong(
                hatStripCredit(title)));
    }

    /** בקשת כובעים מפורשת בכל כתב, כולל צורת صورة X
        וקרדיט־עיצוב וצורה מזויפת מהמרה ישנה; caps lock
        וראש/שיער לבדם אינם בקשה. */
    static boolean hatExplicitQuery(String query) {
        if (query == null) return false;
        return hatBaseHit(hatStripSong(query))
                || hatFakeHit(hatStripSong(query));
    }

    /** שאילתה גולמית שהיא רק מילה אחרת (caps lock):
        ההמרה שלה ל־كابس אינה בקשת כובע מסחרי ולא
        מצילה כותרת כובעים. */
    private static boolean hatSongOnlyQuery(String raw) {
        if (raw == null || raw.trim().isEmpty()) return false;
        if (hatExplicitQuery(hatStripSong(raw))) return false;
        return hatBaseHit(raw) || hatFakeHit(raw);
    }

    static boolean hatNoiseHit(String title, String query) {
        return hatTitleHit(title)
                && !(hatExplicitQuery(query)
                    && !hatSongOnlyQuery(query));
    }

    /** שאילתה לבדיקות Logic: צירוף תמונת־/עיצוב־כובעים
        הופך לבקשת כובעים בלבד, כדי שלא יציל כותרת
        תמונות־בלבד/עיצוב־בלבד; כל צורת כובעים בכל כתב
        הופכת לצורה קנונית אחת (قبعة) כדי שכותרת בכתב
        אחר תתאים לבקשה מפורשת בין־כתבית, וצורה מזויפת
        הופכת לערבית אמיתית. هات של מילות שיר לא נוגעים. */
    static String hatSanitizeQuery(String query) {
        String out = query == null ? "" : query;
        out = hatStripSong(out);
        out = hatStripPhoto(out);
        for (String[] p : HAT_CREDIT) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        for (String form : new String[]{"baseball caps",
                "baseball cap", "כובעי מצחייה",
                "כובע מצחייה", "قبعات رياضية",
                "قبعة رياضية", "القبعات الرياضية",
                "القبعة الرياضية", "كاب رياضي",
                "باسيبالل كابس", "باسيبالل كاب",
                "كوبعي مصحييه", "كوبع مصحييه"}) {
            out = bagsReplacePhrase(out, form, "قبعة");
        }
        for (String form : new String[]{"hats", "hat",
                "caps", "cap"}) {
            out = bagsReplaceToken(out, form, "قبعة");
        }
        // עברית: תחיליות מחוברות קודם, ואז טוקן שלם —
        // ראש/שיער לא נפגעים.
        for (String form : new String[]{"בכובעים",
                "לכובעים", "הכובעים", "וכובעים", "מכובעים",
                "מהכובעים", "כובעים", "בכובע", "לכובע",
                "הכובע", "וכובע", "כובעי", "כובע",
                "מצחיות", "מצחייה", "מצחיה"}) {
            out = bagsReplaceToken(out, form, "قبعة");
        }
        // ערבית אמיתית, תחיליות מחוברות קודם; גבול־אות
        // שומר על كآبة/كابوس/كاتب.
        for (String form : new String[]{"والقبعات",
                "بالقبعات", "للقبعات", "بقبعات", "والقبعة",
                "بالقبعة", "للقبعة", "بقبعة", "لقبعة",
                "وقبعة", "والطاقيات", "بالطاقيات",
                "للطاقيات", "بطاقيات", "والطاقية",
                "بالطاقية", "للطاقية", "بطاقية",
                "والطواقي", "بالطواقي", "للطواقي",
                "بطواقي", "والكابات", "بالكابات",
                "للكابات", "بكابات", "والكاب", "بالكاب",
                "للكاب", "بكاب", "لكاب", "وكاب",
                "القبعات", "القبعة", "الطاقيات", "الطاقية",
                "الطواقي", "الكابات", "الكاب", "قبعات",
                "قبعة", "طاقيات", "طاقية", "طواقي",
                "كابات", "كاب"}) {
            out = bagsReplacePhrase(out, form, "قبعة");
        }
        // צורה מזויפת מהמרה ישנה, טוקן שלם בלבד
        for (String fake : new String[]{"هاتس", "كابس",
                "باسيبالل", "هكوبعيم", "بكوبعيم", "لكوبعيم",
                "وكوبعيم", "كوبعيم", "كوبعي", "هكوبع",
                "بكوبع", "لكوبع", "وكوبع", "كوبع",
                "مصحييه", "مصحيوت", "مصحيه"}) {
            out = bagsReplaceToken(out, fake, "قبعة");
        }
        if (hatFakeHit(out)) {
            out = bagsReplaceToken(out, "هات", "قبعة");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** כוונת חיפוש בערבית אמיתית, בלי תעתיק מזויף:
        hat/כובע→قبعة, hats/כובעים→قبعات, cap→كاب,
        caps→كابات, baseball cap/כובע מצחייה→قبعة
        رياضية, hat photo/תמונת כובע→صورة قبعة,
        hat design/עיצוב כובעים→تصميم القبعات,
        طاقية נשארת طاقية. שם הזמר מההמרה הקיימת
        נשמר; רק צורת הכובעים מוחלפת. */
    static String hatQueryToArabic(String rawQuery,
                                     String arabicQuery) {
        String ar = arabicQuery == null ? "" : arabicQuery;
        String raw = rawQuery == null ? "" : rawQuery;
        if (hatSongOnlyQuery(raw)) return ar;
        if (!hatExplicitQuery(raw)
                && !hatExplicitQuery(ar)) {
            return ar;
        }
        String all = raw + " " + ar;
        String low = all.toLowerCase();
        boolean baseball = low.contains("baseball")
                || all.contains("מצחיי")
                || all.contains("מצחיה")
                || Logic.noiseWordHit(all, "باسيبالل")
                || Logic.noiseWordHit(all, "مصحييه")
                || all.contains("قبعة رياضية")
                || all.contains("قبعات رياضية")
                || all.contains("كاب رياضي");
        boolean taqiya = Logic.noiseWordHit(all, "طاقية")
                || Logic.noiseWordHit(all, "طاقيات")
                || Logic.noiseWordHit(all, "طواقي");
        boolean capForm = hatLatinHit(all, "cap", "caps")
                || hatCapArabicHit(all)
                || Logic.noiseWordHit(all, "كابات")
                || Logic.noiseWordHit(all, "كابس");
        boolean hatForm = hatLatinHit(all, "hat", "hats")
                || Logic.noiseWordHit(all, "قبعة")
                || Logic.noiseWordHit(all, "قبعات")
                || all.contains("כובע")
                // كابس מזויפת היא caps, לא hat
                || (hatFakeHit(all) && !capForm);
        boolean plural = hatLatinHit(all, "hats", "caps")
                || Logic.noiseWordHit(all, "قبعات")
                || Logic.noiseWordHit(all, "طاقيات")
                || Logic.noiseWordHit(all, "طواقي")
                || Logic.noiseWordHit(all, "كابات")
                || Logic.noiseWordHit(all, "هاتس")
                || Logic.noiseWordHit(all, "كابس")
                || Logic.noiseWordHit(all, "كوبعيم")
                || all.contains("כובעים")
                || all.contains("כובעי מצחייה")
                || all.contains("מצחיות");
        boolean design = false;
        for (String[] p : HAT_CREDIT) {
            if (low.contains(p[0].toLowerCase())
                    || all.contains(p[0].replace('ة', 'ه'))) {
                design = true; break;
            }
        }
        boolean photo = !design && (Logic.noiseWordHit(all,
                    "صورة") || Logic.noiseWordHit(all, "صور")
                || Logic.noiseWordHit(all, "photo")
                || Logic.noiseWordHit(all, "photos")
                || Logic.noiseWordHit(all, "picture")
                || Logic.noiseWordHit(all, "pictures")
                || all.contains("תמונת")
                || all.contains("תמונות"));
        String base = baseball
                ? (plural ? "قبعات رياضية" : "قبعة رياضية")
                : taqiya ? (plural ? "طاقيات" : "طاقية")
                : capForm && !hatForm
                    ? (plural ? "كابات" : "كاب")
                : plural ? "قبعات" : "قبعة";
        String phrase = design
                ? (baseball ? "تصميم القبعات الرياضية"
                    : taqiya ? "تصميم الطاقية"
                    : capForm && !hatForm ? "تصميم الكاب"
                    : "تصميم القبعات")
                : photo ? "صورة " + base : base;
        // ליבת השאילתה בלי כל צורות הכובעים/תמונה/עיצוב,
        // ואז הצירוף האמיתי אחד — בלי כפילות ובלי מזויף.
        String core = " " + hatSanitizeQuery(ar) + " ";
        for (String tok : new String[]{"قبعات", "قبعة",
                "رياضية", "رياضي", "كابات", "كاب",
                "طاقيات", "طاقية", "طواقي",
                "hat", "hats", "cap", "caps", "baseball",
                "כובעים", "הכובעים", "בכובעים", "כובע",
                "הכובע", "מצחייה", "מצחיות",
                "صورة", "صور", "تصميم", "photo", "photos",
                "picture", "pictures", "design",
                "תמונת", "תמונות", "עיצוב",
                "هات", "هاتس", "كابس", "كوبع", "كوبعيم",
                "مصحييه", "باسيبالل"}) {
            core = bagsReplacePhrase(core, " " + tok + " ",
                    " ");
        }
        return (core.trim() + " " + phrase).trim()
                .replaceAll("\\s+", " ");
    }

    private static String hatCleanTitle(String title) {
        return hatStripPhoto(hatStripCredit(title));
    }

    /** שער תוצאות אחיד לנעליים/תיקים/שעונים/כובעים
        (58.4). */
    static java.util.List<Song> hatArabicOnly(
            java.util.List<Song> in, String arabicQuery,
            String rawQuery) {
        return familyArabicOnly(in, arabicQuery, rawQuery);
    }

    static int hatAwareScore(Song s, String arabicQuery,
                               String rawQuery) {
        return familyAwareScore(s, arabicQuery, rawQuery);
    }

    /** הצעות אחידות לנעליים/תיקים/שעונים/כובעים
        (58.4). */
    static java.util.List<String> hatCleanSuggestions(
            java.util.List<String> raw, String query) {
        return familyCleanSuggestions(raw, query);
    }

    static boolean hatPlaylistNoise(String title,
                                      String query) {
        return familyPlaylistNoise(title, query);
    }

    static boolean hatPlaylistBelongs(String title,
            String uploader, String artistAr, String artistHe,
            boolean explicitHat) {
        return familyPlaylistBelongs(title, uploader,
                artistAr, artistHe, false, false, false,
                explicitHat, false, false, false, false,
                false, false, false, false, false, false, false, false);
    }


    // 58.5: חולצה/חולצות/טי־שירט/קפוצ׳ון על שם הזמר
    // (נכס מסחרי, אח של כובעים/שעונים/תיקים/נעליים/
    // משקפי שמש/בושם/אופנה/תכשיטים) אינם ביצוע שיר,
    // בכל כתב ובכל משטח שעובר ב־Net: שער תוצאות (כולל
    // חלקיות ו"הצג עוד"), הצעות, אלבומים ודף־זמר
    // (רשימות ושירי רשימה) — אחיד עם המשפחות הקודמות
    // דרך פונקציות family למטה, כדי שבקשה מפורשת
    // למשפחה אחת לא תציל את האחרות. בקשה מפורשת בכל
    // כתב נשמרת בין־כתבית, בלי להציל רעש אחר (מדבקות/
    // טפט/תמונות־בלבד/עיצוב־בלבד/ראיון/בושם/אופנה/
    // נעליים/תיקים/שעונים/כובעים) ולהפך; קרדיט־עיצוב
    // בשיר אמיתי עובר, ומילה־בשיר אינה חולצה מסחרית:
    // قميص يوسف/قميص النوم/חולצת לילה ו־shirtless
    // עוברים ואינם מצילים כותרת חולצות ולהפך; שמלה/
    // فستان/dress הן משפחת 58.6 למטה. تيشيرت/هودي
    // הן ערבית אמיתית;
    // شيرت/تشيرت בכותרת הם אותו נכס בתעתיק.
    private static final String[][] SHIRT_CREDIT = {
        {"تصميم التيشيرتات", "تيشيرتات"},
        {"تصميم تيشيرتات", "تيشيرتات"},
        {"تصميم التيشيرت", "تيشيرت"},
        {"تصميم تيشيرت", "تيشيرت"},
        {"تصميم السويتشيرت", "سويتشيرت"},
        {"تصميم سويتشيرت", "سويتشيرت"},
        {"تصميم القمصان", "قمصان"},
        {"تصميم قمصان", "قمصان"},
        {"تصميم القميص", "قميص"},
        {"تصميم قميص", "قميص"},
        {"تصميم الهوديز", "هوديز"},
        {"تصميم هوديز", "هوديز"},
        {"تصميم الهودي", "هودي"},
        {"تصميم هودي", "هودي"},
        {"sweatshirts design", "sweatshirts"},
        {"sweatshirt design", "sweatshirt"},
        {"t-shirts design", "t-shirts"},
        {"t-shirt design", "t-shirt"},
        {"tshirts design", "tshirts"},
        {"tshirt design", "tshirt"},
        {"hoodies design", "hoodies"},
        {"hoodie design", "hoodie"},
        {"shirts design", "shirts"},
        {"shirt design", "shirt"},
        {"tees design", "tees"},
        {"tee design", "tee"},
        {"עיצוב החולצות", "החולצות"},
        {"עיצוב חולצות", "חולצות"},
        {"עיצוב החולצה", "החולצה"},
        {"עיצוב חולצה", "חולצה"},
        {"עיצוב טישירטים", "טישירטים"},
        {"עיצוב טישירט", "טישירט"},
        {"עיצוב קפוצונים", "קפוצונים"},
        {"עיצוב קפוצון", "קפוצון"},
        {"עיצוב סווטשירטים", "סווטשירטים"},
        {"עיצוב סווטשירט", "סווטשירט"}};
    private static final String[][] SHIRT_PHOTO = {
        {"صورة التيشيرتات", "التيشيرتات"},
        {"صور التيشيرتات", "التيشيرتات"},
        {"صورة تيشيرتات", "تيشيرتات"},
        {"صور تيشيرتات", "تيشيرتات"},
        {"صورة التيشيرت", "التيشيرت"},
        {"صور التيشيرت", "التيشيرت"},
        {"صورة تيشيرت", "تيشيرت"},
        {"صور تيشيرت", "تيشيرت"},
        {"صورة السويتشيرت", "السويتشيرت"},
        {"صور السويتشيرت", "السويتشيرت"},
        {"صورة سويتشيرت", "سويتشيرت"},
        {"صور سويتشيرت", "سويتشيرت"},
        {"صورة القمصان", "القمصان"},
        {"صور القمصان", "القمصان"},
        {"صورة قمصان", "قمصان"},
        {"صور قمصان", "قمصان"},
        {"صورة القميص", "القميص"},
        {"صور القميص", "القميص"},
        {"صورة قميص", "قميص"},
        {"صور قميص", "قميص"},
        {"صورة الهوديز", "الهوديز"},
        {"صور الهوديز", "الهوديز"},
        {"صورة هوديز", "هوديز"},
        {"صور هوديز", "هوديز"},
        {"صورة الهودي", "الهودي"},
        {"صور الهودي", "الهودي"},
        {"صورة هودي", "هودي"},
        {"صور هودي", "هودي"},
        {"sweatshirts photos", "sweatshirts"},
        {"sweatshirts photo", "sweatshirts"},
        {"sweatshirt photos", "sweatshirt"},
        {"sweatshirt photo", "sweatshirt"},
        {"t-shirts photos", "t-shirts"},
        {"t-shirts photo", "t-shirts"},
        {"t-shirt photos", "t-shirt"},
        {"t-shirt photo", "t-shirt"},
        {"tshirts photos", "tshirts"},
        {"tshirts photo", "tshirts"},
        {"tshirt photos", "tshirt"},
        {"tshirt photo", "tshirt"},
        {"hoodies photos", "hoodies"},
        {"hoodies photo", "hoodies"},
        {"hoodie photos", "hoodie"},
        {"hoodie photo", "hoodie"},
        {"shirts photos", "shirts"},
        {"shirts photo", "shirts"},
        {"shirt photos", "shirt"},
        {"shirt photo", "shirt"},
        {"shirts pictures", "shirts"},
        {"shirts picture", "shirts"},
        {"shirt pictures", "shirt"},
        {"shirt picture", "shirt"},
        {"tees photos", "tees"},
        {"tees photo", "tees"},
        {"tee photos", "tee"},
        {"tee photo", "tee"},
        {"תמונות החולצות", "החולצות"},
        {"תמונת החולצות", "החולצות"},
        {"תמונות חולצות", "חולצות"},
        {"תמונת חולצות", "חולצות"},
        {"תמונות החולצה", "החולצה"},
        {"תמונת החולצה", "החולצה"},
        {"תמונות חולצה", "חולצה"},
        {"תמונת חולצה", "חולצה"},
        {"תמונות טישירטים", "טישירטים"},
        {"תמונת טישירטים", "טישירטים"},
        {"תמונות טישירט", "טישירט"},
        {"תמונת טישירט", "טישירט"},
        {"תמונות קפוצונים", "קפוצונים"},
        {"תמונת קפוצונים", "קפוצונים"},
        {"תמונות קפוצון", "קפוצון"},
        {"תמונת קפוצון", "קפוצון"},
        {"תמונות סווטשירטים", "סווטשירטים"},
        {"תמונת סווטשירטים", "סווטשירטים"},
        {"תמונות סווטשירט", "סווטשירט"},
        {"תמונת סווטשירט", "סווטשירט"}};
    // צירוף־שיר, לא נכס מסחרי: قميص יוסף/כותונת לילה
    private static final String[] SHIRT_SONG = {
        "قميص يوسف", "قميص النوم", "قميص نوم",
        "חולצת לילה"};

    /** כותרת בלי קרדיט־עיצוב־חולצות: הקרדיט אינו רעש,
        אבל רעש אחר באותה כותרת נשאר ונבדק כרגיל. */
    static String shirtStripCredit(String title) {
        String out = title == null ? "" : title;
        for (String[] p : SHIRT_CREDIT) {
            out = bagsReplacePhrase(out, p[0], " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** صورة قميص/shirt photo/תמונת חולצה כצירוף אחד:
        מילה־תמונה צמודה לחולצות אינה בקשת
        תמונות־בלבד. */
    static String shirtStripPhoto(String title) {
        String out = title == null ? "" : title;
        for (String[] p : SHIRT_PHOTO) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    private static String shirtStripSong(String title) {
        String out = title == null ? "" : title;
        for (String p : SHIRT_SONG) {
            out = bagsReplacePhrase(out, p, " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    private static boolean shirtBaseHit(String text) {
        if (text == null || text.trim().isEmpty()) {
            return false;
        }
        // ערבית כולל תחיליות מחוברות דרך noiseWordHit
        // (بقميص/والقميص/للقمصان/والتيشيرت/بالهودي);
        // هود (שם) אינו هودي, ו־shirtless אינו shirt.
        for (String form : new String[]{"قميص", "قمصان",
                "تيشيرت", "هودي", "هوديز", "سويتشيرت",
                "سوياتشيرت", "تشيرت", "شيرت",
                "تي شيرت", "سويت شيرت"}) {
            if (Logic.noiseWordHit(text, form)) return true;
        }
        if (hatLatinHit(text, "shirt", "shirts",
                "tshirt", "tshirts", "tee", "tees",
                "hoodie", "hoodies", "sweatshirt",
                "sweatshirts")) {
            return true;
        }
        // עברית כולל תחיליות מחוברות (בחולצות/החולצות/
        // לחולצה/החולצה/טישירט/קפוצון); שמלה אינה כאן.
        String he = " " + Logic.normalizeHebrewKey(text)
                + " ";
        for (String base : new String[]{"חולצות",
                "חולצה", "חולצת", "טישירטימ", "טישירט",
                "שירטימ", "שירט", "קפוצונימ", "קפוצונ",
                "קפוצ", "סווטשירטימ", "סווטשירט"}) {
            for (String pre : new String[]{"", "ב", "ל",
                    "ה", "ו", "וב", "ול", "וה", "מ", "מה",
                    "ש"}) {
                if (he.contains(" " + pre + base + " ")) {
                    return true;
                }
            }
        }
        return false;
    }

    /** تي מזויפת מ־tee: רק בסוף שאילתה או לפני
        صورة/تصميم (tee photo/design), כמו هات של hat. */
    private static boolean shirtTeeFakeHit(String query) {
        if (query == null) return false;
        String[] toks = Logic.normalizeArabicKey(query)
                .split("\\s+");
        for (int i = 0; i < toks.length; i++) {
            if (!toks[i].equals("تي")) continue;
            if (i == toks.length - 1) return true;
            String next = toks[i + 1];
            if (next.equals("صوره") || next.equals("صور")
                    || next.equals("تصميم")) {
                return true;
            }
        }
        return false;
    }

    private static boolean shirtFakeHit(String query) {
        if (query == null) return false;
        // הצורה שהמרת־השאילתה הישנה יצרה (حولصوت/
        // طيشيرط/قفوصون/هوديي/سووطشيرط) כש־Net מקבל
        // רק שאילתה מומרת (הצעות): מזוהה כבקשה, לא
        // מוצגת כערבית. قميص/تيشيرت/هودي אינן כאן כי
        // הן ערבית אמיתית.
        for (String fake : new String[]{"هحولصوت",
                "بحولصوت", "لحولصوت", "وحولصوت",
                "حولصوت", "حولصت", "طيشيرط", "شيرط",
                "قفوصون", "هودييس", "هوديي",
                "سووطشيرطيم", "سووطشيرط", "تيس"}) {
            if (Logic.noiseWordHit(query, fake)) {
                return true;
            }
        }
        return shirtTeeFakeHit(query);
    }

    /** כותרת חולצות (קרדיט־עיצוב או قميص يوسف לבדם
        אינם כותרת כזו). */
    static boolean shirtTitleHit(String title) {
        return shirtBaseHit(shirtStripSong(
                shirtStripCredit(title)));
    }

    /** בקשת חולצות מפורשת בכל כתב, כולל צורת صورة X
        וקרדיט־עיצוב וצורה מזויפת מהמרה ישנה; قميص
        يوسف ושמלה לבדם אינם בקשה. */
    static boolean shirtExplicitQuery(String query) {
        if (query == null) return false;
        return shirtBaseHit(shirtStripSong(query))
                || shirtFakeHit(shirtStripSong(query));
    }

    /** שאילתה גולמית שהיא רק צירוף־שיר (قميص يوسف/
        חולצת לילה): ההמרה שלה אינה בקשת חולצה מסחרית
        ולא מצילה כותרת חולצות. */
    private static boolean shirtSongOnlyQuery(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return false;
        }
        if (shirtExplicitQuery(shirtStripSong(raw))) {
            return false;
        }
        return shirtBaseHit(raw) || shirtFakeHit(raw);
    }

    static boolean shirtNoiseHit(String title,
                                 String query) {
        return shirtTitleHit(title)
                && !(shirtExplicitQuery(query)
                    && !shirtSongOnlyQuery(query));
    }

    /** שאילתה לבדיקות Logic: צירוף תמונת־/עיצוב־
        חולצות הופך לבקשת חולצות בלבד, כדי שלא יציל
        כותרת תמונות־בלבד/עיצוב־בלבד; כל צורת חולצות
        בכל כתב הופכת לצורה קנונית אחת (قميص) כדי
        שכותרת בכתב אחר תתאים לבקשה מפורשת
        בין־כתבית, וצורה מזויפת הופכת לערבית אמיתית.
        قميص يوسف של מילות שיר לא נוגעים כחולצה. */
    static String shirtSanitizeQuery(String query) {
        String out = query == null ? "" : query;
        boolean teeFake = shirtTeeFakeHit(out);
        out = shirtStripSong(out);
        out = shirtStripPhoto(out);
        for (String[] p : SHIRT_CREDIT) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        for (String form : new String[]{"t-shirts",
                "t-shirt", "تي شيرت", "سويت شيرت",
                "طي شيرط", "קפוצ'ון", "קפוצ׳ון"}) {
            out = bagsReplacePhrase(out, form, "قميص");
        }
        for (String form : new String[]{"sweatshirts",
                "sweatshirt", "tshirts", "tshirt",
                "shirts", "shirt", "hoodies", "hoodie",
                "tees", "tee"}) {
            out = bagsReplaceToken(out, form, "قميص");
        }
        // עברית: תחיליות מחוברות קודם, ואז טוקן שלם —
        // שמלה לא נפגעת.
        for (String form : new String[]{"בחולצות",
                "לחולצות", "החולצות", "וחולצות",
                "מחולצות", "חולצות", "בחולצה", "לחולצה",
                "החולצה", "וחולצה", "חולצה", "חולצת",
                "טישירטים", "טישירט", "שירטים", "שירט",
                "קפוצונים", "קפוצון", "סווטשירטים",
                "סווטשירט"}) {
            out = bagsReplaceToken(out, form, "قميص");
        }
        // ערבית אמיתית ותעתיק־כותרת, תחיליות מחוברות
        // קודם; סדר ארוך־קודם כדי ש־شيرت לא יחתוך
        // את تيشيرت/تشيرت/سويتشيرت מבפנים.
        for (String base : new String[]{"تيشيرتات",
                "تيشيرت", "سويتشيرت", "سوياتشيرتس",
                "سوياتشيرت", "قمصان", "قميص", "هوديز",
                "هودي", "تشيرتس", "تشيرت", "شيرتس",
                "شيرت"}) {
            for (String pre : new String[]{"وال", "بال",
                    "لل", "ال", "و", "ب", "ل", ""}) {
                out = bagsReplacePhrase(out, pre + base,
                        "قميص");
            }
        }
        // צורה מזויפת מהמרה ישנה, טוקן שלם בלבד
        for (String fake : new String[]{"هحولصوت",
                "بحولصوت", "لحولصوت", "وحولصوت",
                "حولصوت", "حولصت", "طيشيرط", "شيرط",
                "قفوصون", "هودييس", "هوديي",
                "سووطشيرطيم", "سووطشيرط", "تيس"}) {
            out = bagsReplaceToken(out, fake, "قميص");
        }
        if (teeFake) {
            out = bagsReplaceToken(out, "تي", "قميص");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** כוונת חיפוש בערבית אמיתית, בלי תעתיק מזויף:
        shirt/חולצה→قميص, shirts/חולצות→قمصان,
        t-shirt/טישירט→تيشيرت, t-shirts→تيشيرتات,
        hoodie/קפוצון→هودي, hoodies→هوديز,
        sweatshirt/סווטשירט→سويتشيرت,
        shirt photo/תמונת חולצה→صورة قميص,
        shirt design/עיצוב חולצות→تصميم القمصان.
        שם הזמר מההמרה הקיימת נשמר; רק צורת החולצות
        מוחלפת. */
    static String shirtQueryToArabic(String rawQuery,
                                     String arabicQuery) {
        String ar = arabicQuery == null ? "" : arabicQuery;
        String raw = rawQuery == null ? "" : rawQuery;
        if (shirtSongOnlyQuery(raw)) return ar;
        if (!shirtExplicitQuery(raw)
                && !shirtExplicitQuery(ar)) {
            return ar;
        }
        String all = raw + " " + ar;
        String low = all.toLowerCase();
        boolean sweat = hatLatinHit(all, "sweatshirt",
                    "sweatshirts")
                || Logic.noiseWordHit(all, "سويتشيرت")
                || Logic.noiseWordHit(all, "سوياتشيرت")
                || Logic.noiseWordHit(all, "سووطشيرط")
                || all.contains("סווטשירט");
        boolean hoodie = hatLatinHit(all, "hoodie",
                    "hoodies")
                || Logic.noiseWordHit(all, "هودي")
                || Logic.noiseWordHit(all, "هوديز")
                || Logic.noiseWordHit(all, "هوديي")
                || Logic.noiseWordHit(all, "قفوصون")
                || all.contains("קפוצ");
        boolean tshirt = hatLatinHit(all, "tshirt",
                    "tshirts", "tee", "tees")
                || low.contains("t-shirt")
                || Logic.noiseWordHit(all, "تيشيرت")
                || Logic.noiseWordHit(all, "تشيرت")
                || Logic.noiseWordHit(all, "طيشيرط")
                || Logic.noiseWordHit(all, "شيرط")
                || all.contains("טישירט")
                || all.contains("שירט")
                || shirtTeeFakeHit(all);
        boolean plural = hatLatinHit(all, "shirts",
                    "tshirts", "tees", "hoodies",
                    "sweatshirts")
                || low.contains("t-shirts")
                || Logic.noiseWordHit(all, "قمصان")
                || Logic.noiseWordHit(all, "تيشيرتات")
                || Logic.noiseWordHit(all, "هوديز")
                || Logic.noiseWordHit(all, "شيرتس")
                || Logic.noiseWordHit(all, "تشيرتس")
                || Logic.noiseWordHit(all, "حولصوت")
                || Logic.noiseWordHit(all, "هودييس")
                || all.contains("חולצות")
                || all.contains("טישירטים")
                || all.contains("קפוצונים")
                || all.contains("סווטשירטים");
        boolean design = false;
        for (String[] p : SHIRT_CREDIT) {
            if (low.contains(p[0].toLowerCase())
                    || all.contains(p[0])) {
                design = true; break;
            }
        }
        boolean photo = !design
                && (Logic.noiseWordHit(all, "صورة")
                    || Logic.noiseWordHit(all, "صور")
                    || Logic.noiseWordHit(all, "photo")
                    || Logic.noiseWordHit(all, "photos")
                    || Logic.noiseWordHit(all, "picture")
                    || Logic.noiseWordHit(all, "pictures")
                    || all.contains("תמונת")
                    || all.contains("תמונות"));
        String base = sweat
                ? (plural ? "سويتشيرتات" : "سويتشيرت")
                : hoodie ? (plural ? "هوديز" : "هودي")
                : tshirt
                    ? (plural ? "تيشيرتات" : "تيشيرت")
                : plural ? "قمصان" : "قميص";
        String phrase = design
                ? (sweat ? "تصميم السويتشيرت"
                    : hoodie ? "تصميم الهودي"
                    : tshirt ? "تصميم التيشيرت"
                    : "تصميم القمصان")
                : photo ? "صورة " + base : base;
        // ליבת השאילתה בלי כל צורות החולצות/תמונה/
        // עיצוב, ואז הצירוף האמיתי אחד — בלי כפילות
        // ובלי מזויף.
        String core = " " + shirtSanitizeQuery(ar) + " ";
        for (String tok : new String[]{"قمصان", "قميص",
                "تيشيرتات", "تيشيرت", "هوديز", "هودي",
                "سويتشيرت", "شيرت", "تشيرت",
                "shirt", "shirts", "tshirt", "tshirts",
                "tee", "tees", "hoodie", "hoodies",
                "sweatshirt", "sweatshirts",
                "חולצות", "החולצות", "בחולצות", "חולצה",
                "החולצה", "טישירט", "קפוצון",
                "סווטשירט", "صورة", "صور", "تصميم",
                "photo", "photos", "picture", "pictures",
                "design", "תמונת", "תמונות", "עיצוב",
                "حولصوت", "حولصت", "طيشيرط", "شيرط",
                "قفوصون", "هوديي", "تي", "تيس",
                "طي", "ت"}) {
            core = bagsReplacePhrase(core, " " + tok + " ",
                    " ");
        }
        return (core.trim() + " " + phrase).trim()
                .replaceAll("\\s+", " ");
    }

    private static String shirtCleanTitle(String title) {
        return shirtStripPhoto(shirtStripCredit(title));
    }

    /** שער תוצאות אחיד לנעליים/תיקים/שעונים/כובעים/
        חולצות (58.5). */
    static java.util.List<Song> shirtArabicOnly(
            java.util.List<Song> in, String arabicQuery,
            String rawQuery) {
        return familyArabicOnly(in, arabicQuery, rawQuery);
    }

    static int shirtAwareScore(Song s, String arabicQuery,
                               String rawQuery) {
        return familyAwareScore(s, arabicQuery, rawQuery);
    }

    /** הצעות אחידות לנעליים/תיקים/שעונים/כובעים/
        חולצות (58.5). */
    static java.util.List<String> shirtCleanSuggestions(
            java.util.List<String> raw, String query) {
        return familyCleanSuggestions(raw, query);
    }

    static boolean shirtPlaylistNoise(String title,
                                      String query) {
        return familyPlaylistNoise(title, query);
    }

    static boolean shirtPlaylistBelongs(String title,
            String uploader, String artistAr,
            String artistHe, boolean explicitShirt) {
        return familyPlaylistBelongs(title, uploader,
                artistAr, artistHe, false, false, false,
                false, explicitShirt, false, false, false,
                false, false, false, false, false, false, false, false);
    }

    // 58.6: שמלה/שמלות/חצאית/חצאיות על שם הזמר (נכס
    // מסחרי, אח של חולצות/כובעים/שעונים/תיקים/נעליים/
    // משקפי שמש/בושם/אופנה/תכשיטים) אינם ביצוע שיר,
    // בכל כתב ובכל משטח שעובר ב־Net: שער תוצאות (כולל
    // חלקיות ו"הצג עוד"), הצעות, אלבומים ודף־זמר
    // (רשימות ושירי רשימה) — אחיד עם המשפחות הקודמות
    // דרך פונקציות family למטה, כדי שבקשה מפורשת
    // למשפחה אחת לא תציל את האחרות. בקשה מפורשת בכל
    // כתב נשמרת בין־כתבית, בלי להציל רעש אחר (מדבקות/
    // טפט/תמונות־בלבד/עיצוב־בלבד/ראיון/בושם/אופנה/
    // נעליים/תיקים/שעונים/כובעים/חולצות) ולהפך;
    // קרדיט־עיצוב בשיר אמיתי עובר, ומילה־בשיר אינה
    // שמלה מסחרית: כמו قميص النوم/חולצת לילה בחולצות,
    // فستان النوم/שמלת לילה/night dress הוא צירוף־שיר
    // ועובר ואינו מציל כותרת שמלות ולהפך, וגם ثوب/בגד
    // ו־addressed/dressed (פועל, לא שם־עצם) עוברים.
    // שמלה/فستان חשופות הן הצורה המסחרית (כמו قميص
    // לבדו); בקשה מפורשת מחזירה אותן.
    private static final String[][] DRESS_CREDIT = {
        {"تصميم الفساتين", "فساتين"},
        {"تصميم فساتين", "فساتين"},
        {"تصميم الفستان", "فستان"},
        {"تصميم فستان", "فستان"},
        {"تصميم التنانير", "تنانير"},
        {"تصميم تنانير", "تنانير"},
        {"تصميم التنورة", "تنورة"},
        {"تصميم تنورة", "تنورة"},
        {"dresses design", "dresses"},
        {"dress design", "dress"},
        {"skirts design", "skirts"},
        {"skirt design", "skirt"},
        {"עיצוב השמלות", "השמלות"},
        {"עיצוב שמלות", "שמלות"},
        {"עיצוב השמלה", "השמלה"},
        {"עיצוב שמלה", "שמלה"},
        {"עיצוב שמלת", "שמלת"},
        {"עיצוב החצאיות", "החצאיות"},
        {"עיצוב חצאיות", "חצאיות"},
        {"עיצוב החצאית", "החצאית"},
        {"עיצוב חצאית", "חצאית"}};
    private static final String[][] DRESS_PHOTO = {
        {"صورة الفساتين", "الفساتين"},
        {"صور الفساتين", "الفساتين"},
        {"صورة فساتين", "فساتين"},
        {"صور فساتين", "فساتين"},
        {"صورة الفستان", "الفستان"},
        {"صور الفستان", "الفستان"},
        {"صورة فستان", "فستان"},
        {"صور فستان", "فستان"},
        {"صورة التنانير", "التنانير"},
        {"صور التنانير", "التنانير"},
        {"صورة تنانير", "تنانير"},
        {"صور تنانير", "تنانير"},
        {"صورة التنورة", "التنورة"},
        {"صور التنورة", "التنورة"},
        {"صورة تنورة", "تنورة"},
        {"صور تنورة", "تنورة"},
        {"dresses photos", "dresses"},
        {"dresses photo", "dresses"},
        {"dress photos", "dress"},
        {"dress photo", "dress"},
        {"dresses pictures", "dresses"},
        {"dresses picture", "dresses"},
        {"dress pictures", "dress"},
        {"dress picture", "dress"},
        {"skirts photos", "skirts"},
        {"skirts photo", "skirts"},
        {"skirt photos", "skirt"},
        {"skirt photo", "skirt"},
        {"skirts pictures", "skirts"},
        {"skirts picture", "skirts"},
        {"skirt pictures", "skirt"},
        {"skirt picture", "skirt"},
        {"תמונות השמלות", "השמלות"},
        {"תמונת השמלות", "השמלות"},
        {"תמונות שמלות", "שמלות"},
        {"תמונת שמלות", "שמלות"},
        {"תמונות השמלה", "השמלה"},
        {"תמונת השמלה", "השמלה"},
        {"תמונות שמלה", "שמלה"},
        {"תמונת שמלה", "שמלה"},
        {"תמונת שמלת", "שמלת"},
        {"תמונות החצאיות", "החצאיות"},
        {"תמונת החצאיות", "החצאיות"},
        {"תמונות חצאיות", "חצאיות"},
        {"תמונת חצאיות", "חצאיות"},
        {"תמונות החצאית", "החצאית"},
        {"תמונת החצאית", "החצאית"},
        {"תמונות חצאית", "חצאית"},
        {"תמונת חצאית", "חצאית"}};
    // צירוף־שיר, לא נכס מסחרי: שמלת לילה כמו חולצת לילה
    private static final String[] DRESS_SONG = {
        "فستان النوم", "فستان نوم", "שמלת לילה",
        "night dress"};

    /** כותרת בלי קרדיט־עיצוב־שמלות: הקרדיט אינו רעש,
        אבל רעש אחר באותה כותרת נשאר ונבדק כרגיל. */
    static String dressStripCredit(String title) {
        String out = title == null ? "" : title;
        for (String[] p : DRESS_CREDIT) {
            out = bagsReplacePhrase(out, p[0], " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** صورة فستان/dress photo/תמונת שמלה כצירוף אחד:
        מילה־תמונה צמודה לשמלות אינה בקשת
        תמונות־בלבד. */
    static String dressStripPhoto(String title) {
        String out = title == null ? "" : title;
        for (String[] p : DRESS_PHOTO) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    private static String dressStripSong(String title) {
        String out = title == null ? "" : title;
        for (String p : DRESS_SONG) {
            out = bagsReplacePhrase(out, p, " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    private static boolean dressBaseHit(String text) {
        if (text == null || text.trim().isEmpty()) {
            return false;
        }
        // ערבית כולל תחיליות מחוברות וסמיכות דרך
        // noiseWordHit (بفستان/والفستان/للفساتين/
        // بالفساتين/بتنورة/والتنورة/للتنانير, فستان
        // فيروز/تنورة فيروز); ثوب אינו כאן.
        for (String form : new String[]{"فستان",
                "فساتين", "تنورة", "تنانير"}) {
            if (Logic.noiseWordHit(text, form)) return true;
        }
        // לטינית בטוקן שלם בלבד: addressed/dressed
        // אינם dress.
        if (hatLatinHit(text, "dress", "dresses",
                "skirt", "skirts")) {
            return true;
        }
        // עברית כולל תחיליות מחוברות וסמיכות (בשמלות/
        // השמלות/לשמלות/השמלה/שמלת ערב/בחצאיות/
        // החצאיות); בגד אינו כאן.
        String he = " " + Logic.normalizeHebrewKey(text)
                + " ";
        for (String base : new String[]{"שמלות", "שמלה",
                "שמלת", "חצאיות", "חצאית"}) {
            for (String pre : new String[]{"", "ב", "ל",
                    "ה", "ו", "וב", "ול", "וה", "מ", "מה",
                    "ש"}) {
                if (he.contains(" " + pre + base + " ")) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean dressFakeHit(String query) {
        if (query == null) return false;
        // הצורה שהמרת־השאילתה הישנה יצרה (دريسسيس/
        // سكيرت/شملوت/حصايت/حصايوت/شملت) כש־Net מקבל
        // רק שאילתה מומרת (הצעות): מזוהה כבקשה, לא
        // מוצגת כערבית. فستان/تنورة אינן כאן כי הן
        // ערבית אמיתית.
        for (String fake : new String[]{"دريسسيس",
                "سكيرتس", "سكيرت",
                "بشملوت", "هشملوت", "لشملوت", "وشملوت",
                "شملوت", "بشملت", "هشملت", "لشملت",
                "وشملت", "شملت",
                "بحصايوت", "هحصايوت", "لحصايوت",
                "وحصايوت", "حصايوت",
                "بحصايت", "هحصايت", "لحصايت", "وحصايت",
                "حصايت"}) {
            if (Logic.noiseWordHit(query, fake)) {
                return true;
            }
        }
        return false;
    }

    /** כותרת שמלות/חצאיות (קרדיט־עיצוב או שמלת לילה
        לבדם אינם כותרת כזו). */
    static boolean dressTitleHit(String title) {
        return dressBaseHit(dressStripSong(
                dressStripCredit(title)));
    }

    /** בקשת שמלות/חצאיות מפורשת בכל כתב, כולל צורת
        صورة X וקרדיט־עיצוב וצורה מזויפת מהמרה ישנה;
        שמלת לילה ובגד לבדם אינם בקשה. */
    static boolean dressExplicitQuery(String query) {
        if (query == null) return false;
        return dressBaseHit(dressStripSong(query))
                || dressFakeHit(dressStripSong(query));
    }

    /** שאילתה גולמית שהיא רק צירוף־שיר (فستان النوم/
        שמלת לילה/night dress): ההמרה שלה אינה בקשת
        שמלה מסחרית ולא מצילה כותרת שמלות. */
    private static boolean dressSongOnlyQuery(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return false;
        }
        if (dressExplicitQuery(dressStripSong(raw))) {
            return false;
        }
        return dressBaseHit(raw) || dressFakeHit(raw);
    }

    static boolean dressNoiseHit(String title,
                                 String query) {
        return dressTitleHit(title)
                && !(dressExplicitQuery(query)
                    && !dressSongOnlyQuery(query));
    }

    /** שאילתה לבדיקות Logic: צירוף תמונת־/עיצוב־
        שמלות הופך לבקשת שמלות בלבד, כדי שלא יציל
        כותרת תמונות־בלבד/עיצוב־בלבד; כל צורת שמלות/
        חצאיות בכל כתב הופכת לצורה קנונית אחת (فستان)
        כדי שכותרת בכתב אחר תתאים לבקשה מפורשת
        בין־כתבית, וצורה מזויפת הופכת לערבית אמיתית.
        שמלת לילה של מילות שיר לא נוגעים כשמלה. */
    static String dressSanitizeQuery(String query) {
        String out = query == null ? "" : query;
        out = dressStripSong(out);
        out = dressStripPhoto(out);
        for (String[] p : DRESS_CREDIT) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        for (String form : new String[]{"dresses",
                "dress", "skirts", "skirt"}) {
            out = bagsReplaceToken(out, form, "فستان");
        }
        // עברית: תחיליות מחוברות קודם, ואז טוקן שלם —
        // בגד לא נפגע.
        for (String form : new String[]{"בשמלות",
                "לשמלות", "השמלות", "ושמלות", "משמלות",
                "שמלות", "בשמלה", "לשמלה", "השמלה",
                "ושמלה", "שמלה", "שמלת", "בחצאיות",
                "לחצאיות", "החצאיות", "וחצאיות",
                "מחצאיות", "חצאיות", "בחצאית", "לחצאית",
                "החצאית", "וחצאית", "חצאית"}) {
            out = bagsReplaceToken(out, form, "فستان");
        }
        // ערבית אמיתית, תחיליות מחוברות קודם
        for (String base : new String[]{"فساتين",
                "فستان", "تنانير", "تنورة"}) {
            for (String pre : new String[]{"وال", "بال",
                    "لل", "ال", "و", "ب", "ل", ""}) {
                out = bagsReplacePhrase(out, pre + base,
                        "فستان");
            }
        }
        // צורה מזויפת מהמרה ישנה, טוקן שלם בלבד
        for (String fake : new String[]{"دريسسيس",
                "سكيرتس", "سكيرت",
                "بشملوت", "هشملوت", "لشملوت", "وشملوت",
                "شملوت", "بشملت", "هشملت", "لشملت",
                "وشملت", "شملت",
                "بحصايوت", "هحصايوت", "لحصايوت",
                "وحصايوت", "حصايوت",
                "بحصايت", "هحصايت", "لحصايت", "وحصايت",
                "حصايت"}) {
            out = bagsReplaceToken(out, fake, "فستان");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** כוונת חיפוש בערבית אמיתית, בלי תעתיק מזויף:
        dress/שמלה→فستان, dresses/שמלות→فساتين,
        skirt/חצאית→تنورة, skirts/חצאיות→تنانير,
        dress photo/תמונת שמלה→صورة فستان,
        skirt photo/תמונת חצאית→صورة تنورة,
        dress design/עיצוב שמלה→تصميم الفستان,
        dresses design/עיצוב שמלות→تصميم الفساتين.
        שם הזמר מההמרה הקיימת נשמר; רק צורת השמלות
        מוחלפת. */
    static String dressQueryToArabic(String rawQuery,
                                     String arabicQuery) {
        String ar = arabicQuery == null ? "" : arabicQuery;
        String raw = rawQuery == null ? "" : rawQuery;
        if (dressSongOnlyQuery(raw)) return ar;
        if (!dressExplicitQuery(raw)
                && !dressExplicitQuery(ar)) {
            return ar;
        }
        String all = raw + " " + ar;
        String low = all.toLowerCase();
        boolean skirt = hatLatinHit(all, "skirt",
                    "skirts")
                || Logic.noiseWordHit(all, "تنورة")
                || Logic.noiseWordHit(all, "تنانير")
                || Logic.noiseWordHit(all, "سكيرت")
                || Logic.noiseWordHit(all, "سكيرتس")
                || Logic.noiseWordHit(all, "حصايت")
                || Logic.noiseWordHit(all, "حصايوت")
                || all.contains("חצאית")
                || all.contains("חצאיות");
        boolean dressForm = hatLatinHit(all, "dress",
                    "dresses")
                || Logic.noiseWordHit(all, "فستان")
                || Logic.noiseWordHit(all, "فساتين")
                || Logic.noiseWordHit(all, "دريسسيس")
                || Logic.noiseWordHit(all, "شملوت")
                || Logic.noiseWordHit(all, "شملت")
                || all.contains("שמלה")
                || all.contains("שמלות")
                || all.contains("שמלת");
        boolean plural = hatLatinHit(all, "dresses",
                    "skirts")
                || Logic.noiseWordHit(all, "فساتين")
                || Logic.noiseWordHit(all, "تنانير")
                || Logic.noiseWordHit(all, "دريسسيس")
                || Logic.noiseWordHit(all, "سكيرتس")
                || Logic.noiseWordHit(all, "شملوت")
                || Logic.noiseWordHit(all, "حصايوت")
                || all.contains("שמלות")
                || all.contains("חצאיות");
        boolean design = false;
        for (String[] p : DRESS_CREDIT) {
            if (low.contains(p[0].toLowerCase())
                    || all.contains(p[0])) {
                design = true; break;
            }
        }
        boolean photo = !design
                && (Logic.noiseWordHit(all, "صورة")
                    || Logic.noiseWordHit(all, "صور")
                    || Logic.noiseWordHit(all, "photo")
                    || Logic.noiseWordHit(all, "photos")
                    || Logic.noiseWordHit(all, "picture")
                    || Logic.noiseWordHit(all, "pictures")
                    || all.contains("תמונת")
                    || all.contains("תמונות"));
        String base = skirt && !dressForm
                ? (plural ? "تنانير" : "تنورة")
                : plural ? "فساتين" : "فستان";
        String phrase = design
                ? (skirt && !dressForm
                    ? (plural ? "تصميم التنانير"
                        : "تصميم التنورة")
                    : plural ? "تصميم الفساتين"
                        : "تصميم الفستان")
                : photo ? "صورة " + base : base;
        // ליבת השאילתה בלי כל צורות השמלות/תמונה/
        // עיצוב, ואז הצירוף האמיתי אחד — בלי כפילות
        // ובלי מזויף.
        String core = " " + dressSanitizeQuery(ar) + " ";
        for (String tok : new String[]{"فساتين", "فستان",
                "تنانير", "تنورة",
                "dress", "dresses", "skirt", "skirts",
                "שמלות", "השמלות", "בשמלות", "שמלה",
                "השמלה", "שמלת", "חצאיות", "החצאיות",
                "בחצאיות", "חצאית", "החצאית",
                "صورة", "صور", "تصميم",
                "photo", "photos", "picture", "pictures",
                "design", "תמונת", "תמונות", "עיצוב",
                "دريسسيس", "سكيرت", "سكيرتس", "شملوت",
                "شملت", "حصايت", "حصايوت"}) {
            core = bagsReplacePhrase(core, " " + tok + " ",
                    " ");
        }
        return (core.trim() + " " + phrase).trim()
                .replaceAll("\\s+", " ");
    }

    private static String dressCleanTitle(String title) {
        return dressStripPhoto(dressStripCredit(title));
    }

    /** שער תוצאות אחיד לנעליים/תיקים/שעונים/כובעים/
        חולצות/שמלות (58.6). */
    static java.util.List<Song> dressArabicOnly(
            java.util.List<Song> in, String arabicQuery,
            String rawQuery) {
        return familyArabicOnly(in, arabicQuery, rawQuery);
    }

    static int dressAwareScore(Song s, String arabicQuery,
                               String rawQuery) {
        return familyAwareScore(s, arabicQuery, rawQuery);
    }

    /** הצעות אחידות לנעליים/תיקים/שעונים/כובעים/
        חולצות/שמלות (58.6). */
    static java.util.List<String> dressCleanSuggestions(
            java.util.List<String> raw, String query) {
        return familyCleanSuggestions(raw, query);
    }

    static boolean dressPlaylistNoise(String title,
                                      String query) {
        return familyPlaylistNoise(title, query);
    }

    static boolean dressPlaylistBelongs(String title,
            String uploader, String artistAr,
            String artistHe, boolean explicitDress) {
        return familyPlaylistBelongs(title, uploader,
                artistAr, artistHe, false, false, false,
                false, false, explicitDress, false, false,
                false, false, false, false, false, false, false, false);
    }

    // 58.7: מכנסיים/ג'ינס על שם הזמר (נכס מסחרי, אח של
    // שמלות/חולצות/כובעים/שעונים/תיקים/נעליים/משקפי
    // שמש/בושם/אופנה/תכשיטים) אינם ביצוע שיר, בכל כתב
    // ובכל משטח שעובר ב־Net: שער תוצאות (כולל חלקיות
    // ו"הצג עוד"), הצעות, אלבומים ודף־זמר (רשימות ושירי
    // רשימה) — אחיד עם המשפחות הקודמות דרך פונקציות
    // family למטה, כדי שבקשה מפורשת למשפחה אחת לא תציל
    // את האחרות. בקשה מפורשת בכל כתב נשמרת בין־כתבית,
    // בלי להציל רעש אחר (מדבקות/טפט/תמונות־בלבד/
    // עיצוב־בלבד/ראיון/בושם/אופנה/נעליים/תיקים/שעונים/
    // כובעים/חולצות/שמלות) ולהפך; קרדיט־עיצוב בשיר
    // אמיתי עובר, ומילה־בשיר אינה מכנסיים מסחריים:
    // pantsuit (חליפה, משפחה אחרת) ו־panting/jean
    // (פועל/שם, לא שם־עצם) וגם ثوب/בגד עוברים, וצירופי
    // השיר של המשפחות הקודמות (فستان النوم/שמלת לילה)
    // נשמרים. בנطلون/מכנס חשופים הם הצורה המסחרית (כמו
    // فستان לבדו); בקשה מפורשת מחזירה אותם. מכנסיים
    // אינם גרסה קצרה.
    private static final String[][] PANTS_CREDIT = {
        {"تصميم البناطيل", "بناطيل"},
        {"تصميم بناطيل", "بناطيل"},
        {"تصميم البنطلون", "بنطلون"},
        {"تصميم بنطلون", "بنطلون"},
        {"تصميم السراويل", "سراويل"},
        {"تصميم سراويل", "سراويل"},
        {"تصميم السروال", "سروال"},
        {"تصميم سروال", "سروال"},
        {"تصميم الجينز", "جينز"},
        {"تصميم جينز", "جينز"},
        {"pants design", "pants"},
        {"trousers design", "trousers"},
        {"jeans design", "jeans"},
        {"עיצוב המכנסיים", "המכנסיים"},
        {"עיצוב מכנסיים", "מכנסיים"},
        {"עיצוב המכנסים", "המכנסים"},
        {"עיצוב מכנסים", "מכנסים"},
        {"עיצוב המכנס", "המכנס"},
        {"עיצוב מכנס", "מכנס"},
        {"עיצוב הג'ינס", "הג'ינס"},
        {"עיצוב ג'ינס", "ג'ינס"},
        {"עיצוב הגינס", "הגינס"},
        {"עיצוב גינס", "גינס"}};
    private static final String[][] PANTS_PHOTO = {
        {"صورة البناطيل", "البناطيل"},
        {"صور البناطيل", "البناطيل"},
        {"صورة بناطيل", "بناطيل"},
        {"صور بناطيل", "بناطيل"},
        {"صورة البنطلون", "البنطلون"},
        {"صور البنطلون", "البنطلون"},
        {"صورة بنطلون", "بنطلون"},
        {"صور بنطلون", "بنطلون"},
        {"صورة السراويل", "السراويل"},
        {"صور السراويل", "السراويل"},
        {"صورة سراويل", "سراويل"},
        {"صور سراويل", "سراويل"},
        {"صورة السروال", "السروال"},
        {"صور السروال", "السروال"},
        {"صورة سروال", "سروال"},
        {"صور سروال", "سروال"},
        {"صورة الجينز", "الجينز"},
        {"صور الجينز", "الجينز"},
        {"صورة جينز", "جينز"},
        {"صور جينز", "جينز"},
        {"pants photos", "pants"},
        {"pants photo", "pants"},
        {"pants pictures", "pants"},
        {"pants picture", "pants"},
        {"trousers photos", "trousers"},
        {"trousers photo", "trousers"},
        {"trousers pictures", "trousers"},
        {"trousers picture", "trousers"},
        {"jeans photos", "jeans"},
        {"jeans photo", "jeans"},
        {"jeans pictures", "jeans"},
        {"jeans picture", "jeans"},
        {"תמונות המכנסיים", "המכנסיים"},
        {"תמונת המכנסיים", "המכנסיים"},
        {"תמונות מכנסיים", "מכנסיים"},
        {"תמונת מכנסיים", "מכנסיים"},
        {"תמונות המכנסים", "המכנסים"},
        {"תמונת המכנסים", "המכנסים"},
        {"תמונות מכנסים", "מכנסים"},
        {"תמונת מכנסים", "מכנסים"},
        {"תמונות המכנס", "המכנס"},
        {"תמונת המכנס", "המכנס"},
        {"תמונות מכנס", "מכנס"},
        {"תמונת מכנס", "מכנס"},
        {"תמונות הג'ינס", "הג'ינס"},
        {"תמונת הג'ינס", "הג'ינס"},
        {"תמונות ג'ינס", "ג'ינס"},
        {"תמונת ג'ינס", "ג'ינס"},
        {"תמונות הגינס", "הגינס"},
        {"תמונת הגינס", "הגינס"},
        {"תמונות גינס", "גינס"},
        {"תמונת גינס", "גינס"}};

    /** כותרת בלי קרדיט־עיצוב־מכנסיים: הקרדיט אינו רעש,
        אבל רעש אחר באותה כותרת נשאר ונבדק כרגיל. */
    static String pantsStripCredit(String title) {
        String out = title == null ? "" : title;
        for (String[] p : PANTS_CREDIT) {
            out = bagsReplacePhrase(out, p[0], " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** صورة بنطلون/pants photo/תמונת מכנסיים כצירוף
        אחד: מילה־תמונה צמודה למכנסיים אינה בקשת
        תמונות־בלבד. */
    static String pantsStripPhoto(String title) {
        String out = title == null ? "" : title;
        for (String[] p : PANTS_PHOTO) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    private static boolean pantsBaseHit(String text) {
        if (text == null || text.trim().isEmpty()) {
            return false;
        }
        // ערבית כולל תחיליות מחוברות וסמיכות דרך
        // noiseWordHit (ببنطلون/والبنطلون/للبناطيل/
        // بالبناطيل/بجينز/والجينز, بنطلون فيروز/جينز
        // فيروز); ثوب אינו כאן.
        for (String form : new String[]{"بنطلون",
                "بناطيل", "سروال", "سراويل", "جينز"}) {
            if (Logic.noiseWordHit(text, form)) return true;
        }
        // לטינית בטוקן שלם בלבד: pantsuit/panting/jean
        // אינם pants/jeans.
        if (hatLatinHit(text, "pants", "trousers",
                "jeans")) {
            return true;
        }
        // עברית כולל תחיליות מחוברות וסמיכות (במכנסיים/
        // המכנסיים/למכנסיים/המכנס/מכנסי ג'ינס/בג'ינס/
        // הג'ינס); בגד אינו כאן. ג'ינס מתנרמל ל־"ג ינס"
        // ולכן נבדק גם כצירוף עם תחילית על הגימ"ל.
        String he = " " + Logic.normalizeHebrewKey(text)
                + " ";
        for (String base : new String[]{"מכנסיימ",
                "מכנסימ", "מכנסי", "מכנס", "גינס"}) {
            for (String pre : new String[]{"", "ב", "ל",
                    "ה", "ו", "וב", "ול", "וה", "מ", "מה",
                    "ש"}) {
                if (he.contains(" " + pre + base + " ")) {
                    return true;
                }
            }
        }
        for (String pre : new String[]{"", "ב", "ל", "ה",
                "ו", "וב", "ול", "וה", "מ", "מה", "ש"}) {
            if (he.contains(" " + pre + "ג ינס ")) {
                return true;
            }
        }
        return false;
    }

    private static boolean pantsFakeHit(String query) {
        if (query == null) return false;
        // הצורה שהמרת־השאילתה הישנה יצרה (بانتس/
        // تروسيرس/جيانس/مكنسييم/مكنسيم/مكنس/جينس) כש־Net
        // מקבל רק שאילתה מומרת (הצעות): מזוהה כבקשה, לא
        // מוצגת כערבית. بنطلون/جينز אינן כאן כי הן
        // ערבית אמיתית.
        for (String fake : new String[]{"بانتس",
                "تروسيرس", "جيانس",
                "بمكنسييم", "همكنسييم", "لمكنسييم",
                "ومكنسييم", "مكنسييم",
                "بمكنسيم", "همكنسيم", "لمكنسيم",
                "ومكنسيم", "مكنسيم",
                "بمكنس", "همكنس", "لمكنس", "ومكنس",
                "مكنس",
                "بجينس", "هجينس", "لجينس", "وجينس",
                "جينس"}) {
            if (Logic.noiseWordHit(query, fake)) {
                return true;
            }
        }
        return false;
    }

    /** כותרת מכנסיים/ג'ינס (קרדיט־עיצוב לבדו אינו
        כותרת כזו). */
    static boolean pantsTitleHit(String title) {
        return pantsBaseHit(pantsStripCredit(title));
    }

    /** בקשת מכנסיים/ג'ינס מפורשת בכל כתב, כולל צורת
        صورة X וקרדיט־עיצוב וצורה מזויפת מהמרה ישנה;
        בגד ו־pantsuit לבדם אינם בקשה. */
    static boolean pantsExplicitQuery(String query) {
        if (query == null) return false;
        return pantsBaseHit(query) || pantsFakeHit(query);
    }

    static boolean pantsNoiseHit(String title,
                                 String query) {
        return pantsTitleHit(title)
                && !pantsExplicitQuery(query);
    }

    /** שאילתה לבדיקות Logic: צירוף תמונת־/עיצוב־
        מכנסיים הופך לבקשת מכנסיים בלבד, כדי שלא יציל
        כותרת תמונות־בלבד/עיצוב־בלבד; כל צורת מכנסיים/
        ג'ינס בכל כתב הופכת לצורה קנונית אחת (بنطلون)
        כדי שכותרת בכתב אחר תתאים לבקשה מפורשת
        בין־כתבית, וצורה מזויפת הופכת לערבית אמיתית. */
    static String pantsSanitizeQuery(String query) {
        String out = query == null ? "" : query;
        out = pantsStripPhoto(out);
        for (String[] p : PANTS_CREDIT) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        for (String form : new String[]{"trousers",
                "pants", "jeans"}) {
            out = bagsReplaceToken(out, form, "بنطلون");
        }
        // עברית: תחיליות מחוברות קודם, ואז טוקן שלם —
        // בגד לא נפגע.
        for (String form : new String[]{"במכנסיים",
                "למכנסיים", "המכנסיים", "ומכנסיים",
                "ממכנסיים", "מכנסיים", "במכנסים",
                "למכנסים", "המכנסים", "ומכנסים",
                "מכנסים", "במכנסי", "למכנסי", "המכנסי",
                "ומכנסי", "מכנסי", "במכנס", "למכנס",
                "המכנס", "ומכנס", "מכנס",
                "בג'ינס", "לג'ינס", "הג'ינס", "וג'ינס",
                "ג'ינס", "בגינס", "לגינס", "הגינס",
                "וגינס", "גינס"}) {
            out = bagsReplaceToken(out, form, "بنطلون");
        }
        // ערבית אמיתית, תחיליות מחוברות קודם
        for (String base : new String[]{"بناطيل",
                "بنطلون", "سراويل", "سروال", "جينز"}) {
            for (String pre : new String[]{"وال", "بال",
                    "لل", "ال", "و", "ب", "ل", ""}) {
                out = bagsReplacePhrase(out, pre + base,
                        "بنطلون");
            }
        }
        // צורה מזויפת מהמרה ישנה, טוקן שלם בלבד
        for (String fake : new String[]{"بانتس",
                "تروسيرس", "جيانس",
                "بمكنسييم", "همكنسييم", "لمكنسييم",
                "ومكنسييم", "مكنسييم",
                "بمكنسيم", "همكنسيم", "لمكنسيم",
                "ومكنسيم", "مكنسيم",
                "بمكنس", "همكنس", "لمكنس", "ومكنس",
                "مكنس",
                "بجينس", "هجينس", "لجينس", "وجينس",
                "جينس"}) {
            out = bagsReplaceToken(out, fake, "بنطلون");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** כוונת חיפוש בערבית אמיתית, בלי תעתיק מזויף:
        pants/trousers/מכנסיים→بناطيل, מכנס→بنطلون,
        jeans/ג'ינס→جينز, سروال/سراويل נשמרות,
        pants photo/תמונת מכנסיים→صورة بناطيل,
        jeans photo/תמונת ג'ינס→صورة جينز,
        pants design/עיצוב מכנסיים→تصميم البناطيل,
        jeans design/עיצוב ג'ינס→تصميم الجينز.
        שם הזמר מההמרה הקיימת נשמר; רק צורת המכנסיים
        מוחלפת. */
    static String pantsQueryToArabic(String rawQuery,
                                     String arabicQuery) {
        String ar = arabicQuery == null ? "" : arabicQuery;
        String raw = rawQuery == null ? "" : rawQuery;
        if (!pantsExplicitQuery(raw)
                && !pantsExplicitQuery(ar)) {
            return ar;
        }
        String all = raw + " " + ar;
        String low = all.toLowerCase();
        boolean jeans = hatLatinHit(all, "jeans")
                || Logic.noiseWordHit(all, "جينز")
                || Logic.noiseWordHit(all, "جيانس")
                || Logic.noiseWordHit(all, "جينس")
                || all.contains("ג'ינס")
                || all.contains("גינס");
        boolean sirwal = Logic.noiseWordHit(all, "سروال")
                || Logic.noiseWordHit(all, "سراويل");
        boolean pantsForm = hatLatinHit(all, "pants",
                    "trousers")
                || Logic.noiseWordHit(all, "بنطلون")
                || Logic.noiseWordHit(all, "بناطيل")
                || Logic.noiseWordHit(all, "بانتس")
                || Logic.noiseWordHit(all, "تروسيرس")
                || Logic.noiseWordHit(all, "مكنسييم")
                || Logic.noiseWordHit(all, "مكنسيم")
                || Logic.noiseWordHit(all, "مكنس")
                || all.contains("מכנס");
        boolean plural = hatLatinHit(all, "pants",
                    "trousers")
                || Logic.noiseWordHit(all, "بناطيل")
                || Logic.noiseWordHit(all, "سراويل")
                || Logic.noiseWordHit(all, "بانتس")
                || Logic.noiseWordHit(all, "تروسيرس")
                || Logic.noiseWordHit(all, "مكنسييم")
                || Logic.noiseWordHit(all, "مكنسيم")
                || all.contains("מכנסיים")
                || all.contains("מכנסים");
        boolean design = false;
        for (String[] p : PANTS_CREDIT) {
            if (low.contains(p[0].toLowerCase())
                    || all.contains(p[0])) {
                design = true; break;
            }
        }
        boolean photo = !design
                && (Logic.noiseWordHit(all, "صورة")
                    || Logic.noiseWordHit(all, "صور")
                    || Logic.noiseWordHit(all, "photo")
                    || Logic.noiseWordHit(all, "photos")
                    || Logic.noiseWordHit(all, "picture")
                    || Logic.noiseWordHit(all, "pictures")
                    || all.contains("תמונת")
                    || all.contains("תמונות"));
        String base = jeans && !pantsForm && !sirwal
                ? "جينز"
                : sirwal && !pantsForm && !jeans
                    ? (plural ? "سراويل" : "سروال")
                    : plural ? "بناطيل" : "بنطلون";
        String definite = jeans && !pantsForm && !sirwal
                ? "الجينز"
                : sirwal && !pantsForm && !jeans
                    ? (plural ? "السراويل" : "السروال")
                    : plural ? "البناطيل" : "البنطلون";
        String phrase = design
                ? "تصميم " + definite
                : photo ? "صورة " + base : base;
        // ליבת השאילתה בלי כל צורות המכנסיים/תמונה/
        // עיצוב, ואז הצירוף האמיתי אחד — בלי כפילות
        // ובלי מזויף.
        String core = " " + pantsSanitizeQuery(ar) + " ";
        for (String tok : new String[]{"بناطيل", "بنطلون",
                "سراويل", "سروال", "جينز",
                "pants", "trousers", "jeans",
                "מכנסיים", "המכנסיים", "במכנסיים",
                "מכנסים", "המכנסים", "מכנס", "המכנס",
                "ג'ינס", "הג'ינס", "גינס", "הגינס",
                "صورة", "صور", "تصميم",
                "photo", "photos", "picture", "pictures",
                "design", "תמונת", "תמונות", "עיצוב",
                "بانتس", "تروسيرس", "جيانس", "مكنسييم",
                "مكنسيم", "مكنس", "جينس"}) {
            core = bagsReplacePhrase(core, " " + tok + " ",
                    " ");
        }
        return (core.trim() + " " + phrase).trim()
                .replaceAll("\\s+", " ");
    }

    private static String pantsCleanTitle(String title) {
        return pantsStripPhoto(pantsStripCredit(title));
    }

    /** שער תוצאות אחיד לנעליים/תיקים/שעונים/כובעים/
        חולצות/שמלות/מכנסיים (58.7). */
    static java.util.List<Song> pantsArabicOnly(
            java.util.List<Song> in, String arabicQuery,
            String rawQuery) {
        return familyArabicOnly(in, arabicQuery, rawQuery);
    }

    static int pantsAwareScore(Song s, String arabicQuery,
                               String rawQuery) {
        return familyAwareScore(s, arabicQuery, rawQuery);
    }

    /** הצעות אחידות לנעליים/תיקים/שעונים/כובעים/
        חולצות/שמלות/מכנסיים (58.7). */
    static java.util.List<String> pantsCleanSuggestions(
            java.util.List<String> raw, String query) {
        return familyCleanSuggestions(raw, query);
    }

    static boolean pantsPlaylistNoise(String title,
                                      String query) {
        return familyPlaylistNoise(title, query);
    }

    static boolean pantsPlaylistBelongs(String title,
            String uploader, String artistAr,
            String artistHe, boolean explicitPants) {
        return familyPlaylistBelongs(title, uploader,
                artistAr, artistHe, false, false, false,
                false, false, false, explicitPants, false,
                false, false, false, false, false, false, false, false);
    }


    // 58.8: מעיל/מעילים/ז'קט/ג'קט על שם הזמר (נכס
    // מסחרי, אח של מכנסיים/שמלות/חולצות/כובעים/שעונים/
    // תיקים/נעליים/משקפי שמש/בושם/אופנה/תכשיטים) אינם
    // ביצוע שיר, בכל כתב ובכל משטח שעובר ב־Net: שער
    // תוצאות (כולל חלקיות ו"הצג עוד"), הצעות, אלבומים
    // ודף־זמר (רשימות ושירי רשימה) — אחיד עם המשפחות
    // הקודמות דרך פונקציות family למטה, כדי שבקשה
    // מפורשת למשפחה אחת לא תציל את האחרות. בקשה
    // מפורשת בכל כתב נשמרת בין־כתבית, בלי להציל רעש
    // אחר (מדבקות/טפט/תמונות־בלבד/עיצוב־בלבד/ראיון/
    // בושם/אופנה/נעליים/תיקים/שעונים/כובעים/חולצות/
    // שמלות/מכנסיים) ולהפך; קרדיט־עיצוב בשיר אמיתי
    // עובר, ומילה־בשיר אינה מעיל מסחרי: coat of arms
    // (סמל) ו־برد/شتاء/חורף/קור/winter עוברים. معطف/
    // מעיל חשופים הם הצורה המסחרית (כמו بنطلون לבדו);
    // בקשה מפורשת מחזירה אותם. מעילים אינם גרסה קצרה.
    private static final String[][] COAT_CREDIT = {
        {"تصميم المعاطف", "معاطف"},
        {"تصميم معاطف", "معاطف"},
        {"تصميم المعطف", "معطف"},
        {"تصميم معطف", "معطف"},
        {"تصميم الجاكيتات", "جاكيتات"},
        {"تصميم جاكيتات", "جاكيتات"},
        {"تصميم الجاكيت", "جاكيت"},
        {"تصميم جاكيت", "جاكيت"},
        {"تصميم السترات", "سترات"},
        {"تصميم سترات", "سترات"},
        {"تصميم السترة", "سترة"},
        {"تصميم سترة", "سترة"},
        {"coats design", "coats"},
        {"coat design", "coat"},
        {"jackets design", "jackets"},
        {"jacket design", "jacket"},
        {"עיצוב המעילים", "המעילים"},
        {"עיצוב מעילים", "מעילים"},
        {"עיצוב המעיל", "המעיל"},
        {"עיצוב מעיל", "מעיל"},
        {"עיצוב הז׳קטים", "הז׳קטים"},
        {"עיצוב ז׳קטים", "ז׳קטים"},
        {"עיצוב הז׳קט", "הז׳קט"},
        {"עיצוב ז׳קט", "ז׳קט"},
        {"עיצוב הג׳קטים", "הג׳קטים"},
        {"עיצוב ג׳קטים", "ג׳קטים"},
        {"עיצוב הג׳קט", "הג׳קט"},
        {"עיצוב ג׳קט", "ג׳קט"},
        {"עיצוב הזקטים", "הזקטים"},
        {"עיצוב זקטים", "זקטים"},
        {"עיצוב הזקט", "הזקט"},
        {"עיצוב זקט", "זקט"},
        {"עיצוב הגקטים", "הגקטים"},
        {"עיצוב גקטים", "גקטים"},
        {"עיצוב הגקט", "הגקט"},
        {"עיצוב גקט", "גקט"}};
    private static final String[][] COAT_PHOTO = {
        {"صورة المعاطف", "المعاطف"},
        {"صور المعاطف", "المعاطف"},
        {"صورة معاطف", "معاطف"},
        {"صور معاطف", "معاطف"},
        {"صورة المعطف", "المعطف"},
        {"صور المعطف", "المعطف"},
        {"صورة معطف", "معطف"},
        {"صور معطف", "معطف"},
        {"صورة الجاكيتات", "الجاكيتات"},
        {"صور الجاكيتات", "الجاكيتات"},
        {"صورة جاكيتات", "جاكيتات"},
        {"صور جاكيتات", "جاكيتات"},
        {"صورة الجاكيت", "الجاكيت"},
        {"صور الجاكيت", "الجاكيت"},
        {"صورة جاكيت", "جاكيت"},
        {"صور جاكيت", "جاكيت"},
        {"صورة السترات", "السترات"},
        {"صور السترات", "السترات"},
        {"صورة سترات", "سترات"},
        {"صور سترات", "سترات"},
        {"صورة السترة", "السترة"},
        {"صور السترة", "السترة"},
        {"صورة سترة", "سترة"},
        {"صور سترة", "سترة"},
        {"coats photos", "coats"},
        {"coats photo", "coats"},
        {"coats pictures", "coats"},
        {"coats picture", "coats"},
        {"coat photos", "coat"},
        {"coat photo", "coat"},
        {"coat pictures", "coat"},
        {"coat picture", "coat"},
        {"jackets photos", "jackets"},
        {"jackets photo", "jackets"},
        {"jackets pictures", "jackets"},
        {"jackets picture", "jackets"},
        {"jacket photos", "jacket"},
        {"jacket photo", "jacket"},
        {"jacket pictures", "jacket"},
        {"jacket picture", "jacket"},
        {"תמונות המעילים", "המעילים"},
        {"תמונת המעילים", "המעילים"},
        {"תמונות מעילים", "מעילים"},
        {"תמונת מעילים", "מעילים"},
        {"תמונות המעיל", "המעיל"},
        {"תמונת המעיל", "המעיל"},
        {"תמונות מעיל", "מעיל"},
        {"תמונת מעיל", "מעיל"},
        {"תמונות הז׳קטים", "הז׳קטים"},
        {"תמונת הז׳קטים", "הז׳קטים"},
        {"תמונות ז׳קטים", "ז׳קטים"},
        {"תמונת ז׳קטים", "ז׳קטים"},
        {"תמונות הז׳קט", "הז׳קט"},
        {"תמונת הז׳קט", "הז׳קט"},
        {"תמונות ז׳קט", "ז׳קט"},
        {"תמונת ז׳קט", "ז׳קט"},
        {"תמונות הג׳קטים", "הג׳קטים"},
        {"תמונת הג׳קטים", "הג׳קטים"},
        {"תמונות ג׳קטים", "ג׳קטים"},
        {"תמונת ג׳קטים", "ג׳קטים"},
        {"תמונות הג׳קט", "הג׳קט"},
        {"תמונת הג׳קט", "הג׳קט"},
        {"תמונות ג׳קט", "ג׳קט"},
        {"תמונת ג׳קט", "ג׳קט"},
        {"תמונות זקטים", "זקטים"},
        {"תמונת זקטים", "זקטים"},
        {"תמונות זקט", "זקט"},
        {"תמונת זקט", "זקט"},
        {"תמונות גקטים", "גקטים"},
        {"תמונת גקטים", "גקטים"},
        {"תמונות גקט", "גקט"},
        {"תמונת גקט", "גקט"}};
    // צירוף־שיר, לא נכס מסחרי: coat of arms (סמל)
    private static final String[] COAT_SONG = {
        "coats of arms", "coat of arms"};

    private static String coatStripSong(String title) {
        String out = title == null ? "" : title;
        for (String p : COAT_SONG) {
            out = bagsReplacePhrase(out, p, " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** כותרת בלי קרדיט־עיצוב־מעילים: הקרדיט אינו רעש,
        אבל רעש אחר באותה כותרת נשאר ונבדק כרגיל. */
    static String coatStripCredit(String title) {
        String out = title == null ? "" : title;
        for (String[] p : COAT_CREDIT) {
            out = bagsReplacePhrase(out, p[0], " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** صورة معطف/coat photo/תמונת מעיל כצירוף אחד:
        מילה־תמונה צמודה למעילים אינה בקשת
        תמונות־בלבד. */
    static String coatStripPhoto(String title) {
        String out = title == null ? "" : title;
        for (String[] p : COAT_PHOTO) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    private static boolean coatBaseHit(String text) {
        if (text == null || text.trim().isEmpty()) {
            return false;
        }
        // ערבית כולל תחיליות מחוברות וסמיכות דרך
        // noiseWordHit (بمعطف/والمعطف/للمعاطف/بالمعاطف/
        // بجاكيت/والجاكيتات/بالسترة, معطف فيروز/جاكيت
        // فيروز); برد/شتاء אינם כאן.
        for (String form : new String[]{"معطف",
                "معاطف", "جاكيت", "جاكيتات", "سترة",
                "سترات"}) {
            if (Logic.noiseWordHit(text, form)) return true;
        }
        // לטינית בטוקן שלם בלבד.
        if (hatLatinHit(text, "coat", "coats",
                "jacket", "jackets")) {
            return true;
        }
        // עברית כולל תחיליות מחוברות וסמיכות (במעילים/
        // המעילים/למעילים/המעיל/מעילי חורף/בז'קט/
        // הז'קטים/בג'קט); חורף/קור אינם כאן. ז'קט/ג'קט
        // מתנרמלים ל־"ז קט"/"ג קט" ולכן נבדקים גם
        // כצירוף עם תחילית על האות הראשונה, וגם בלי
        // גרש (זקט/גקט).
        String he = " " + Logic.normalizeHebrewKey(text)
                + " ";
        for (String base : new String[]{"מעילימ",
                "מעילי", "מעיל", "זקטימ", "זקט",
                "גקטימ", "גקט"}) {
            for (String pre : new String[]{"", "ב", "ל",
                    "ה", "ו", "וב", "ול", "וה", "מ", "מה",
                    "ש"}) {
                if (he.contains(" " + pre + base + " ")) {
                    return true;
                }
            }
        }
        for (String first : new String[]{"ז", "ג"}) {
            for (String rest : new String[]{"קטימ",
                    "קט"}) {
                for (String pre : new String[]{"", "ב",
                        "ל", "ה", "ו", "וב", "ול", "וה",
                        "מ", "מה", "ש"}) {
                    if (he.contains(" " + pre + first
                            + " " + rest + " ")) {
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private static boolean coatFakeHit(String query) {
        if (query == null) return false;
        // הצורה שהמרת־השאילתה הישנה יצרה (كوات/
        // كواتس/جاكيتس/معيل/معيليم/جقط/زقط) כש־Net
        // מקבל רק שאילתה מומרת (הצעות): מזוהה כבקשה, לא
        // מוצגת כערבית. جاكيت אינה כאן כי היא ערבית
        // אמיתית.
        for (String fake : new String[]{"كواتس",
                "كوات", "جاكيتس",
                "بمعيليم", "همعيليم", "لمعيليم",
                "ومعيليم", "معيليم",
                "بمعييل", "همعييل", "لمعييل",
                "ومعييل", "معييل",
                "بمعيل", "همعيل", "لمعيل", "ومعيل",
                "معيل",
                "بجقطيم", "هجقطيم", "لجقطيم",
                "وجقطيم", "جقطيم",
                "بجقط", "هجقط", "لجقط", "وجقط",
                "جقط",
                "بزقطيم", "هزقطيم", "لزقطيم",
                "وزقطيم", "زقطيم",
                "بزقط", "هزقط", "لزقط", "وزقط",
                "زقط"}) {
            if (Logic.noiseWordHit(query, fake)) {
                return true;
            }
        }
        return false;
    }

    /** כותרת מעילים/ז'קטים (קרדיט־עיצוב או coat of
        arms לבדם אינם כותרת כזו). */
    static boolean coatTitleHit(String title) {
        return coatBaseHit(coatStripSong(
                coatStripCredit(title)));
    }

    /** בקשת מעילים/ז'קטים מפורשת בכל כתב, כולל צורת
        صورة X וקרדיט־עיצוב וצורה מזויפת מהמרה ישנה;
        coat of arms ו־חורף לבדם אינם בקשה. */
    static boolean coatExplicitQuery(String query) {
        if (query == null) return false;
        return coatBaseHit(coatStripSong(query))
                || coatFakeHit(coatStripSong(query));
    }

    /** שאילתה גולמית שהיא רק מילה אחרת (coat of
        arms): ההמרה שלה אינה בקשת מעיל מסחרי ולא
        מצילה כותרת מעילים. */
    private static boolean coatSongOnlyQuery(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return false;
        }
        if (coatExplicitQuery(coatStripSong(raw))) {
            return false;
        }
        return coatBaseHit(raw) || coatFakeHit(raw);
    }

    static boolean coatNoiseHit(String title,
                                String query) {
        return coatTitleHit(title)
                && !(coatExplicitQuery(query)
                    && !coatSongOnlyQuery(query));
    }

    /** שאילתה לבדיקות Logic: צירוף תמונת־/עיצוב־
        מעילים הופך לבקשת מעילים בלבד, כדי שלא יציל
        כותרת תמונות־בלבד/עיצוב־בלבד; כל צורת מעילים/
        ז'קטים בכל כתב הופכת לצורה קנונית אחת (معطف)
        כדי שכותרת בכתב אחר תתאים לבקשה מפורשת
        בין־כתבית, וצורה מזויפת הופכת לערבית אמיתית. */
    static String coatSanitizeQuery(String query) {
        String out = query == null ? "" : query;
        out = coatStripPhoto(out);
        for (String[] p : COAT_CREDIT) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        for (String form : new String[]{"jackets",
                "jacket", "coats", "coat"}) {
            out = bagsReplaceToken(out, form, "معطف");
        }
        // עברית: תחיליות מחוברות קודם, ואז טוקן שלם —
        // חורף/קור לא נפגעים.
        for (String form : new String[]{"במעילים",
                "למעילים", "המעילים", "ומעילים",
                "ממעילים", "מעילים", "במעילי",
                "למעילי", "המעילי", "ומעילי", "מעילי",
                "במעיל", "למעיל", "המעיל", "ומעיל",
                "מעיל",
                "בז׳קטים", "לז׳קטים", "הז׳קטים",
                "וז׳קטים", "ז׳קטים", "בז׳קט",
                "לז׳קט", "הז׳קט", "וז׳קט", "ז׳קט",
                "בג׳קטים", "לג׳קטים", "הג׳קטים",
                "וג׳קטים", "ג׳קטים", "בג׳קט",
                "לג׳קט", "הג׳קט", "וג׳קט", "ג׳קט",
                "בזקטים", "לזקטים", "הזקטים",
                "וזקטים", "זקטים", "בזקט", "לזקט",
                "הזקט", "וזקט", "זקט",
                "בגקטים", "לגקטים", "הגקטים",
                "וגקטים", "גקטים", "בגקט", "לגקט",
                "הגקט", "וגקט", "גקט"}) {
            out = bagsReplaceToken(out, form, "معطف");
        }
        // ערבית אמיתית, תחיליות מחוברות קודם
        for (String base : new String[]{"معاطف",
                "معطف", "جاكيتات", "جاكيت", "سترات",
                "سترة"}) {
            for (String pre : new String[]{"وال", "بال",
                    "لل", "ال", "و", "ب", "ل", ""}) {
                out = bagsReplacePhrase(out, pre + base,
                        "معطف");
            }
        }
        // צורה מזויפת מהמרה ישנה, טוקן שלם בלבד
        for (String fake : new String[]{"كواتس",
                "كوات", "جاكيتس",
                "بمعيليم", "همعيليم", "لمعيليم",
                "ومعيليم", "معيليم",
                "بمعييل", "همعييل", "لمعييل",
                "ومعييل", "معييل",
                "بمعيل", "همعيل", "لمعيل", "ومعيل",
                "معيل",
                "بجقطيم", "هجقطيم", "لجقطيم",
                "وجقطيم", "جقطيم",
                "بجقط", "هجقط", "لجقط", "وجقط",
                "جقط",
                "بزقطيم", "هزقطيم", "لزقطيم",
                "وزقطيم", "زقطيم",
                "بزقط", "هزقط", "لزقط", "وزقط",
                "زقط"}) {
            out = bagsReplaceToken(out, fake, "معطف");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** כוונת חיפוש בערבית אמיתית, בלי תעתיק מזויף:
        coat/מעיל→معطف, coats/מעילים→معاطف,
        jacket/ז'קט/ג'קט→جاكيت, jackets/ז'קטים→
        جاكيتات, سترة/سترات נשמרות,
        coat photo/תמונת מעיל→صورة معطف,
        jacket photo/תמונת ז'קט→صورة جاكيت,
        coat design/עיצוב מעיל→تصميم المعطف,
        jacket design/עיצוב ז'קט→تصميم الجاكيت.
        שם הזמר מההמרה הקיימת נשמר; רק צורת המעילים
        מוחלפת. */
    static String coatQueryToArabic(String rawQuery,
                                    String arabicQuery) {
        String ar = arabicQuery == null ? "" : arabicQuery;
        String raw = rawQuery == null ? "" : rawQuery;
        if (coatSongOnlyQuery(raw)) return ar;
        if (!coatExplicitQuery(raw)
                && !coatExplicitQuery(ar)) {
            return ar;
        }
        String all = raw + " " + ar;
        String low = all.toLowerCase();
        boolean jacket = hatLatinHit(all, "jacket",
                    "jackets")
                || Logic.noiseWordHit(all, "جاكيت")
                || Logic.noiseWordHit(all, "جاكيتات")
                || Logic.noiseWordHit(all, "جاكيتس")
                || Logic.noiseWordHit(all, "جقط")
                || Logic.noiseWordHit(all, "زقط")
                || all.contains("ז׳קט")
                || all.contains("ג׳קט")
                || all.contains("זקט")
                || all.contains("גקט");
        boolean sitra = Logic.noiseWordHit(all, "سترة")
                || Logic.noiseWordHit(all, "سترات");
        boolean coatForm = hatLatinHit(all, "coat",
                    "coats")
                || Logic.noiseWordHit(all, "معطف")
                || Logic.noiseWordHit(all, "معاطف")
                || Logic.noiseWordHit(all, "كوات")
                || Logic.noiseWordHit(all, "كواتس")
                || Logic.noiseWordHit(all, "معيل")
                || Logic.noiseWordHit(all, "معيليم")
                || all.contains("מעיל");
        boolean plural = hatLatinHit(all, "coats",
                    "jackets")
                || Logic.noiseWordHit(all, "معاطف")
                || Logic.noiseWordHit(all, "جاكيتات")
                || Logic.noiseWordHit(all, "سترات")
                || Logic.noiseWordHit(all, "كواتس")
                || Logic.noiseWordHit(all, "جاكيتس")
                || Logic.noiseWordHit(all, "معيليم")
                || all.contains("מעילים")
                || all.contains("ז׳קטים")
                || all.contains("ג׳קטים")
                || all.contains("זקטים")
                || all.contains("גקטים");
        boolean design = false;
        for (String[] p : COAT_CREDIT) {
            if (low.contains(p[0].toLowerCase())
                    || all.contains(p[0])) {
                design = true; break;
            }
        }
        boolean photo = !design
                && (Logic.noiseWordHit(all, "صورة")
                    || Logic.noiseWordHit(all, "صور")
                    || Logic.noiseWordHit(all, "photo")
                    || Logic.noiseWordHit(all, "photos")
                    || Logic.noiseWordHit(all, "picture")
                    || Logic.noiseWordHit(all, "pictures")
                    || all.contains("תמונת")
                    || all.contains("תמונות"));
        String base = jacket && !coatForm && !sitra
                ? (plural ? "جاكيتات" : "جاكيت")
                : sitra && !coatForm && !jacket
                    ? (plural ? "سترات" : "سترة")
                    : plural ? "معاطف" : "معطف";
        String definite = jacket && !coatForm && !sitra
                ? (plural ? "الجاكيتات" : "الجاكيت")
                : sitra && !coatForm && !jacket
                    ? (plural ? "السترات" : "السترة")
                    : plural ? "المعاطف" : "المعطف";
        String phrase = design
                ? "تصميم " + definite
                : photo ? "صورة " + base : base;
        // ליבת השאילתה בלי כל צורות המעילים/תמונה/
        // עיצוב, ואז הצירוף האמיתי אחד — בלי כפילות
        // ובלי מזויף.
        String core = " " + coatSanitizeQuery(ar) + " ";
        for (String tok : new String[]{"معاطف", "معطف",
                "جاكيتات", "جاكيت", "سترات", "سترة",
                "coat", "coats", "jacket", "jackets",
                "מעילים", "המעילים", "במעילים",
                "מעיל", "המעיל", "במעיל",
                "ז׳קטים", "הז׳קטים", "ז׳קט", "הז׳קט",
                "ג׳קטים", "הג׳קטים", "ג׳קט", "הג׳קט",
                "זקטים", "זקט", "גקטים", "גקט",
                "صورة", "صور", "تصميم",
                "photo", "photos", "picture", "pictures",
                "design", "תמונת", "תמונות", "עיצוב",
                "كواتس", "كوات", "جاكيتس", "معيليم",
                "معيل", "جقط", "زقط"}) {
            core = bagsReplacePhrase(core, " " + tok + " ",
                    " ");
        }
        return (core.trim() + " " + phrase).trim()
                .replaceAll("\\s+", " ");
    }

    private static String coatCleanTitle(String title) {
        return coatStripPhoto(coatStripCredit(
                coatStripSong(title)));
    }

    /** שער תוצאות אחיד לנעליים/תיקים/שעונים/כובעים/
        חולצות/שמלות/מכנסיים/מעילים (58.8). */
    static java.util.List<Song> coatArabicOnly(
            java.util.List<Song> in, String arabicQuery,
            String rawQuery) {
        return familyArabicOnly(in, arabicQuery, rawQuery);
    }

    static int coatAwareScore(Song s, String arabicQuery,
                              String rawQuery) {
        return familyAwareScore(s, arabicQuery, rawQuery);
    }

    /** הצעות אחידות לנעליים/תיקים/שעונים/כובעים/
        חולצות/שמלות/מכנסיים/מעילים (58.8). */
    static java.util.List<String> coatCleanSuggestions(
            java.util.List<String> raw, String query) {
        return familyCleanSuggestions(raw, query);
    }

    static boolean coatPlaylistNoise(String title,
                                     String query) {
        return familyPlaylistNoise(title, query);
    }

    static boolean coatPlaylistBelongs(String title,
            String uploader, String artistAr,
            String artistHe, boolean explicitCoat) {
        return familyPlaylistBelongs(title, uploader,
                artistAr, artistHe, false, false, false,
                false, false, false, false, explicitCoat,
                false, false, false, false, false, false, false, false);
    }


    // 58.9: צעיף/צעיפים/מטפחת/מטפחות על שם הזמר (נכס
    // מסחרי, אח של מעילים/מכנסיים/שמלות/חולצות/כובעים/
    // שעונים/תיקים/נעליים/משקפי שמש/בושם/אופנה/תכשיטים)
    // אינם ביצוע שיר, בכל כתב ובכל משטח שעובר ב־Net: שער
    // תוצאות (כולל חלקיות ו"הצג עוד"), הצעות, אלבומים
    // ודף־זמר (רשימות ושירי רשימה) — אחיד עם המשפחות
    // הקודמות דרך פונקציות family למטה, כדי שבקשה מפורשת
    // למשפחה אחת לא תציל את האחרות. בקשה מפורשת בכל כתב
    // נשמרת בין־כתבית, בלי להציל רעש אחר (מדבקות/טפט/
    // תמונות־בלבד/עיצוב־בלבד/ראיון/בושם/אופנה/נעליים/
    // תיקים/שעונים/כובעים/חולצות/שמלות/מכנסיים/מעילים)
    // ולהפך; קרדיט־עיצוב בשיר אמיתי עובר, ומילה־בשיר
    // אינה צעיף מסחרי: طرف المنديل/לוحי بطرف المنديل
    // וקצה המטפחת עוברים ואינם מצילים כותרת צעיפים
    // ולהפך, וגם ثوب/בגד וצירופי השיר של המשפחות
    // הקודמות (فستان النوم/قميص يوسف/coat of arms)
    // נשמרים. وشاح/צעיף חשופים הם הצורה המסחרית (כמו
    // معطف לבדו); בקשה מפורשת מחזירה אותם. שאל בעברית
    // הוא פועל בשיר, לא צעיף, ואינו בקשה (המרתו ל־شال
    // אינה מצילה צעיפים); شال בערבית היא צורת השאל
    // המסחרית. צעיפים אינם גרסה קצרה, גם צעיף קצר כבגד.
    private static final String[][] SCARF_CREDIT = {
        {"تصميم الأوشحة", "أوشحة"},
        {"تصميم أوشحة", "أوشحة"},
        {"تصميم الوشاح", "وشاح"},
        {"تصميم وشاح", "وشاح"},
        {"تصميم الشالات", "شالات"},
        {"تصميم شالات", "شالات"},
        {"تصميم الشال", "شال"},
        {"تصميم شال", "شال"},
        {"تصميم المناديل", "مناديل"},
        {"تصميم مناديل", "مناديل"},
        {"تصميم المنديل", "منديل"},
        {"تصميم منديل", "منديل"},
        {"تصميم الطرحات", "طرحات"},
        {"تصميم طرحات", "طرحات"},
        {"تصميم الطرحة", "طرحة"},
        {"تصميم طرحة", "طرحة"},
        {"scarves design", "scarves"},
        {"scarf design", "scarf"},
        {"shawls design", "shawls"},
        {"shawl design", "shawl"},
        {"headscarves design", "headscarves"},
        {"headscarf design", "headscarf"},
        {"kerchiefs design", "kerchiefs"},
        {"kerchief design", "kerchief"},
        {"עיצוב הצעיפים", "הצעיפים"},
        {"עיצוב צעיפים", "צעיפים"},
        {"עיצוב הצעיף", "הצעיף"},
        {"עיצוב צעיף", "צעיף"},
        {"עיצוב המטפחות", "המטפחות"},
        {"עיצוב מטפחות", "מטפחות"},
        {"עיצוב המטפחת", "המטפחת"},
        {"עיצוב מטפחת", "מטפחת"}};
    private static final String[][] SCARF_PHOTO = {
        {"صورة الأوشحة", "الأوشحة"},
        {"صورة أوشحة", "أوشحة"},
        {"صور الأوشحة", "الأوشحة"},
        {"صور أوشحة", "أوشحة"},
        {"صورة الوشاح", "الوشاح"},
        {"صورة وشاح", "وشاح"},
        {"صور الوشاح", "الوشاح"},
        {"صور وشاح", "وشاح"},
        {"صورة الشالات", "الشالات"},
        {"صورة شالات", "شالات"},
        {"صور الشالات", "الشالات"},
        {"صور شالات", "شالات"},
        {"صورة الشال", "الشال"},
        {"صورة شال", "شال"},
        {"صور الشال", "الشال"},
        {"صور شال", "شال"},
        {"صورة المناديل", "المناديل"},
        {"صورة مناديل", "مناديل"},
        {"صور المناديل", "المناديل"},
        {"صور مناديل", "مناديل"},
        {"صورة المنديل", "المنديل"},
        {"صورة منديل", "منديل"},
        {"صور المنديل", "المنديل"},
        {"صور منديل", "منديل"},
        {"صورة الطرحات", "الطرحات"},
        {"صورة طرحات", "طرحات"},
        {"صور الطرحات", "الطرحات"},
        {"صور طرحات", "طرحات"},
        {"صورة الطرحة", "الطرحة"},
        {"صورة طرحة", "طرحة"},
        {"صور الطرحة", "الطرحة"},
        {"صور طرحة", "طرحة"},
        {"scarves photos", "scarves"},
        {"scarves photo", "scarves"},
        {"scarves pictures", "scarves"},
        {"scarves picture", "scarves"},
        {"scarf photos", "scarf"},
        {"scarf photo", "scarf"},
        {"scarf pictures", "scarf"},
        {"scarf picture", "scarf"},
        {"shawls photos", "shawls"},
        {"shawls photo", "shawls"},
        {"shawls pictures", "shawls"},
        {"shawls picture", "shawls"},
        {"shawl photos", "shawl"},
        {"shawl photo", "shawl"},
        {"shawl pictures", "shawl"},
        {"shawl picture", "shawl"},
        {"headscarves photos", "headscarves"},
        {"headscarves photo", "headscarves"},
        {"headscarves pictures", "headscarves"},
        {"headscarves picture", "headscarves"},
        {"headscarf photos", "headscarf"},
        {"headscarf photo", "headscarf"},
        {"headscarf pictures", "headscarf"},
        {"headscarf picture", "headscarf"},
        {"kerchiefs photos", "kerchiefs"},
        {"kerchiefs photo", "kerchiefs"},
        {"kerchiefs pictures", "kerchiefs"},
        {"kerchiefs picture", "kerchiefs"},
        {"kerchief photos", "kerchief"},
        {"kerchief photo", "kerchief"},
        {"kerchief pictures", "kerchief"},
        {"kerchief picture", "kerchief"},
        {"תמונות הצעיפים", "הצעיפים"},
        {"תמונת הצעיפים", "הצעיפים"},
        {"תמונות צעיפים", "צעיפים"},
        {"תמונת צעיפים", "צעיפים"},
        {"תמונות הצעיף", "הצעיף"},
        {"תמונת הצעיף", "הצעיף"},
        {"תמונות צעיף", "צעיף"},
        {"תמונת צעיף", "צעיף"},
        {"תמונות המטפחות", "המטפחות"},
        {"תמונת המטפחות", "המטפחות"},
        {"תמונות מטפחות", "מטפחות"},
        {"תמונת מטפחות", "מטפחות"},
        {"תמונות המטפחת", "המטפחת"},
        {"תמונת המטפחת", "המטפחת"},
        {"תמונות מטפחת", "מטפחת"},
        {"תמונת מטפחת", "מטפחת"}};
    // צירוף־שיר, לא נכס מסחרי: طرف المنديل/קצה המטפחת
    private static final String[] SCARF_SONG = {
        "بطرف المنديل", "طرف المنديل",
        "بطرف منديل", "طرف منديل",
        "בקצה המטפחת", "קצה המטפחת",
        "בקצה מטפחת", "קצה מטפחת",
        "edge of the handkerchief",
        "edge of handkerchief"};

    private static String scarfStripSong(String title) {
        String out = title == null ? "" : title;
        for (String p : SCARF_SONG) {
            out = bagsReplacePhrase(out, p, " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** כותרת בלי קרדיט־עיצוב־צעיפים: הקרדיט אינו רעש,
        אבל רעש אחר באותה כותרת נשאר ונבדק כרגיל. */
    static String scarfStripCredit(String title) {
        String out = title == null ? "" : title;
        for (String[] p : SCARF_CREDIT) {
            out = bagsReplacePhrase(out, p[0], " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** صورة وشاح/scarf photo/תמונת צעיף כצירוף אחד:
        מילה־תמונה צמודה לצעיפים אינה בקשת
        תמונות־בלבד. */
    static String scarfStripPhoto(String title) {
        String out = title == null ? "" : title;
        for (String[] p : SCARF_PHOTO) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    private static boolean scarfBaseHit(String text) {
        if (text == null || text.trim().isEmpty()) {
            return false;
        }
        // ערבית כולל תחיליות מחוברות וסמיכות דרך
        // noiseWordHit (بوشاح/والوشاح/للأوشحة/بالأوشحة/
        // بالشال/والشالات/بمنديل/بالطرحة, وشاح فيروز/
        // منديل فيروز); ثوب אינו כאן.
        for (String form : new String[]{"وشاح",
                "أوشحة", "شال", "شالات", "منديل",
                "مناديل", "طرحة", "طرحات"}) {
            if (Logic.noiseWordHit(text, form)) return true;
        }
        // לטינית בטוקן שלם בלבד: handkerchief אינו
        // kerchief, ו־scarf בתוך מילה אחרת אינו צעיף.
        if (hatLatinHit(text, "scarf", "scarves",
                "shawl", "shawls", "headscarf",
                "headscarves", "kerchief", "kerchiefs",
                "kerchieves")) {
            return true;
        }
        // עברית כולל תחיליות מחוברות וסמיכות (בצעיפים/
        // הצעיפים/לצעיפים/הצעיף/צעיפי חורף/במטפחות/
        // המטפחת); בגד ושאל (פועל) אינם כאן.
        String he = " " + Logic.normalizeHebrewKey(text)
                + " ";
        for (String base : new String[]{"צעיפימ",
                "צעיפי", "צעיפ", "מטפחות", "מטפחת"}) {
            for (String pre : new String[]{"", "ב", "ל",
                    "ה", "ו", "וב", "ול", "וה", "מ", "מה",
                    "ש"}) {
                if (he.contains(" " + pre + base + " ")) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean scarfFakeHit(String query) {
        if (query == null) return false;
        // הצורה שהמרת־השאילתה הישנה יצרה (سكارف/
        // سكارفيس/شاول/شاولس/هيادسكارف/كيرتشييف/
        // صعيف/صعيفيم/صعيفي/مطفحت/مطفحوت) כש־Net
        // מקבל רק שאילתה מומרת (הצעות): מזוהה כבקשה, לא
        // מוצגת כערבית. وشاح/شال אינן כאן כי הן ערבית
        // אמיתית.
        for (String fake : new String[]{"سكارفيس",
                "سكارف", "شاولس", "شاول",
                "هيادسكارفيس", "هيادسكارف",
                "كيرتشييفس", "كيرتشييف",
                "بصعيفيم", "هصعيفيم", "لصعيفيم",
                "وصعيفيم", "صعيفيم",
                "بصعيفي", "هصعيفي", "لصعيفي",
                "وصعيفي", "صعيفي",
                "بصعيف", "هصعيف", "لصعيف", "وصعيف",
                "صعيف",
                "بمطفحوت", "همطفحوت", "لمطفحوت",
                "ومطفحوت", "مطفحوت",
                "بمطفحت", "همطفحت", "لمطفحت",
                "ومطفحت", "مطفحت"}) {
            if (Logic.noiseWordHit(query, fake)) {
                return true;
            }
        }
        return false;
    }

    /** כותרת צעיפים/מטפחות (קרדיט־עיצוב או طرف
        المنديل/קצה המטפחת לבדם אינם כותרת כזו). */
    static boolean scarfTitleHit(String title) {
        return scarfBaseHit(scarfStripSong(
                scarfStripCredit(title)));
    }

    /** בקשת צעיפים/מטפחות מפורשת בכל כתב, כולל צורת
        صورة X וקרדיט־עיצוב וצורה מזויפת מהמרה ישנה;
        طرف المنديل/קצה המטפחת ושאל העברי לבדם אינם
        בקשה. */
    static boolean scarfExplicitQuery(String query) {
        if (query == null) return false;
        return scarfBaseHit(scarfStripSong(query))
                || scarfFakeHit(scarfStripSong(query));
    }

    /** שאילתה גולמית שהיא רק מילה־בשיר (طرف المنديل/
        קצה המטפחת) או הפועל שאל: ההמרה שלה (شال/
        مطفحت) אינה בקשת צעיף מסחרי ולא מצילה כותרת
        צעיפים. */
    private static boolean scarfSongOnlyQuery(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return false;
        }
        if (scarfExplicitQuery(scarfStripSong(raw))) {
            return false;
        }
        if (scarfBaseHit(raw) || scarfFakeHit(raw)) {
            return true;
        }
        for (String w : Logic.normalizeHebrewKey(raw)
                .split("\\s+")) {
            if (w.equals("שאל") || w.equals("ושאל")) {
                return true;
            }
        }
        return false;
    }

    static boolean scarfNoiseHit(String title,
                                String query) {
        return scarfTitleHit(title)
                && !(scarfExplicitQuery(query)
                    && !scarfSongOnlyQuery(query));
    }

    /** שאילתה לבדיקות Logic: צירוף־שיר (طرف المنديل)
        יורד, צירוף תמונת־/עיצוב־צעיפים הופך לבקשת
        צעיפים בלבד, כדי שלא יציל כותרת תמונות־בלבד/
        עיצוב־בלבד; כל צורת צעיפים/מטפחות בכל כתב
        הופכת לצורה קנונית אחת (وشاح) כדי שכותרת בכתב
        אחר תתאים לבקשה מפורשת בין־כתבית, וצורה מזויפת
        הופכת לערבית אמיתית. */
    static String scarfSanitizeQuery(String query) {
        String out = scarfStripSong(
                query == null ? "" : query);
        out = scarfStripPhoto(out);
        for (String[] p : SCARF_CREDIT) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        for (String form : new String[]{"headscarves",
                "headscarf", "scarves", "scarf",
                "shawls", "shawl", "kerchieves",
                "kerchiefs", "kerchief"}) {
            out = bagsReplaceToken(out, form, "وشاح");
        }
        // עברית: תחיליות מחוברות קודם, ואז טוקן שלם —
        // בגד ושאל לא נפגעים.
        for (String form : new String[]{"בצעיפים",
                "לצעיפים", "הצעיפים", "וצעיפים",
                "מצעיפים", "צעיפים", "בצעיפי",
                "לצעיפי", "הצעיפי", "וצעיפי", "צעיפי",
                "בצעיף", "לצעיף", "הצעיף", "וצעיף",
                "צעיף",
                "במטפחות", "למטפחות", "המטפחות",
                "ומטפחות", "מטפחות", "במטפחת",
                "למטפחת", "המטפחת", "ומטפחת",
                "מטפחת"}) {
            out = bagsReplaceToken(out, form, "وشاح");
        }
        // ערבית אמיתית, תחיליות מחוברות קודם
        for (String base : new String[]{"أوشحة",
                "وشاح", "شالات", "شال", "مناديل",
                "منديل", "طرحات", "طرحة"}) {
            for (String pre : new String[]{"وال", "بال",
                    "لل", "ال", "و", "ب", "ل", ""}) {
                out = bagsReplacePhrase(out, pre + base,
                        "وشاح");
            }
        }
        // צורה מזויפת מהמרה ישנה, טוקן שלם בלבד
        for (String fake : new String[]{"سكارفيس",
                "سكارف", "شاولس", "شاول",
                "هيادسكارفيس", "هيادسكارف",
                "كيرتشييفس", "كيرتشييف",
                "بصعيفيم", "هصعيفيم", "لصعيفيم",
                "وصعيفيم", "صعيفيم",
                "بصعيفي", "هصعيفي", "لصعيفي",
                "وصعيفي", "صعيفي",
                "بصعيف", "هصعيف", "لصعيف", "وصعيف",
                "صعيف",
                "بمطفحوت", "همطفحوت", "لمطفحوت",
                "ومطفحوت", "مطفحوت",
                "بمطفحت", "همطفحت", "لمطفحت",
                "ومطفحت", "مطفحت"}) {
            out = bagsReplaceToken(out, fake, "وشاح");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** כוונת חיפוש בערבית אמיתית, בלי תעתיק מזויף:
        scarf/צעיף→وشاح, scarves/צעיפים→أوشحة,
        shawl→شال, shawls→شالات,
        headscarf/מטפחת→طرحة, headscarves/מטפחות→
        طرحات, kerchief→منديل, kerchiefs→مناديل,
        scarf photo/תמונת צעיף→صورة وشاح,
        scarf design/עיצוב צעיף→تصميم الوشاح,
        קצה המטפחת→طرف المنديل. שם הזמר מההמרה הקיימת
        נשמר; רק צורת הצעיפים מוחלפת. */
    static String scarfQueryToArabic(String rawQuery,
                                    String arabicQuery) {
        String ar = arabicQuery == null ? "" : arabicQuery;
        String raw = rawQuery == null ? "" : rawQuery;
        if (scarfSongOnlyQuery(raw)) {
            String out = bagsReplacePhrase(ar,
                    "قصه همطفحت", "طرف المنديل");
            out = bagsReplacePhrase(out,
                    "قصه مطفحت", "طرف المنديل");
            return out;
        }
        if (!scarfExplicitQuery(raw)
                && !scarfExplicitQuery(ar)) {
            return ar;
        }
        String all = raw + " " + ar;
        String low = all.toLowerCase();
        boolean shawl = hatLatinHit(all, "shawl",
                    "shawls")
                || Logic.noiseWordHit(all, "شال")
                || Logic.noiseWordHit(all, "شالات")
                || Logic.noiseWordHit(all, "شاول")
                || Logic.noiseWordHit(all, "شاولس");
        boolean tarha = hatLatinHit(all, "headscarf",
                    "headscarves")
                || Logic.noiseWordHit(all, "طرحة")
                || Logic.noiseWordHit(all, "طرحات")
                || Logic.noiseWordHit(all, "هيادسكارف")
                || Logic.noiseWordHit(all, "هيادسكارفيس")
                || Logic.noiseWordHit(all, "مطفحت")
                || Logic.noiseWordHit(all, "مطفحوت")
                || all.contains("מטפחת")
                || all.contains("מטפחות");
        boolean mandil = hatLatinHit(all, "kerchief",
                    "kerchiefs", "kerchieves")
                || Logic.noiseWordHit(all, "منديل")
                || Logic.noiseWordHit(all, "مناديل")
                || Logic.noiseWordHit(all, "كيرتشييف")
                || Logic.noiseWordHit(all, "كيرتشييفس");
        boolean scarfForm = hatLatinHit(all, "scarf",
                    "scarves")
                || Logic.noiseWordHit(all, "وشاح")
                || Logic.noiseWordHit(all, "أوشحة")
                || Logic.noiseWordHit(all, "سكارف")
                || Logic.noiseWordHit(all, "سكارفيس")
                || Logic.noiseWordHit(all, "صعيف")
                || Logic.noiseWordHit(all, "صعيفيم")
                || all.contains("צעיף")
                || all.contains("צעיפים")
                || all.contains("צעיפי");
        boolean plural = hatLatinHit(all, "scarves",
                    "shawls", "headscarves", "kerchiefs",
                    "kerchieves")
                || Logic.noiseWordHit(all, "أوشحة")
                || Logic.noiseWordHit(all, "شالات")
                || Logic.noiseWordHit(all, "مناديل")
                || Logic.noiseWordHit(all, "طرحات")
                || Logic.noiseWordHit(all, "سكارفيس")
                || Logic.noiseWordHit(all, "شاولس")
                || Logic.noiseWordHit(all, "هيادسكارفيس")
                || Logic.noiseWordHit(all, "كيرتشييفس")
                || Logic.noiseWordHit(all, "صعيفيم")
                || Logic.noiseWordHit(all, "مطفحوت")
                || all.contains("צעיפים")
                || all.contains("מטפחות");
        boolean design = false;
        for (String[] p : SCARF_CREDIT) {
            if (low.contains(p[0].toLowerCase())
                    || all.contains(p[0])) {
                design = true; break;
            }
        }
        boolean photo = !design
                && (Logic.noiseWordHit(all, "صورة")
                    || Logic.noiseWordHit(all, "صور")
                    || Logic.noiseWordHit(all, "photo")
                    || Logic.noiseWordHit(all, "photos")
                    || Logic.noiseWordHit(all, "picture")
                    || Logic.noiseWordHit(all, "pictures")
                    || all.contains("תמונת")
                    || all.contains("תמונות"));
        String base = shawl && !scarfForm && !tarha
                    && !mandil
                ? (plural ? "شالات" : "شال")
                : tarha && !scarfForm && !shawl
                        && !mandil
                    ? (plural ? "طرحات" : "طرحة")
                    : mandil && !scarfForm && !shawl
                            && !tarha
                        ? (plural ? "مناديل" : "منديل")
                        : plural ? "أوشحة" : "وشاح";
        String definite = shawl && !scarfForm && !tarha
                    && !mandil
                ? (plural ? "الشالات" : "الشال")
                : tarha && !scarfForm && !shawl
                        && !mandil
                    ? (plural ? "الطرحات" : "الطرحة")
                    : mandil && !scarfForm && !shawl
                            && !tarha
                        ? (plural ? "المناديل" : "المنديل")
                        : plural ? "الأوشحة" : "الوشاح";
        String phrase = design
                ? "تصميم " + definite
                : photo ? "صورة " + base : base;
        // ליבת השאילתה בלי כל צורות הצעיפים/תמונה/
        // עיצוב, ואז הצירוף האמיתי אחד — בלי כפילות
        // ובלי מזויף.
        String core = " " + scarfSanitizeQuery(ar) + " ";
        for (String tok : new String[]{"أوشحة", "وشاح",
                "شالات", "شال", "مناديل", "منديل",
                "طرحات", "طرحة",
                "scarf", "scarves", "shawl", "shawls",
                "headscarf", "headscarves",
                "kerchief", "kerchiefs",
                "צעיפים", "הצעיפים", "בצעיפים",
                "צעיף", "הצעיף", "בצעיף",
                "מטפחות", "המטפחות", "מטפחת",
                "המטפחת",
                "صورة", "صور", "تصميم",
                "photo", "photos", "picture", "pictures",
                "design", "תמונת", "תמונות", "עיצוב",
                "سكارفيس", "سكارف", "شاولس", "شاول",
                "هيادسكارفيس", "هيادسكارف",
                "كيرتشييفس", "كيرتشييف",
                "صعيفيم", "صعيفي", "صعيف",
                "مطفحوت", "مطفحت"}) {
            core = bagsReplacePhrase(core, " " + tok + " ",
                    " ");
        }
        return (core.trim() + " " + phrase).trim()
                .replaceAll("\\s+", " ");
    }

    private static String scarfCleanTitle(String title) {
        return scarfStripPhoto(scarfStripCredit(
                scarfStripSong(title)));
    }

    /** שער תוצאות אחיד לנעליים/תיקים/שעונים/כובעים/
        חולצות/שמלות/מכנסיים/מעילים/צעיפים (58.9). */
    static java.util.List<Song> scarfArabicOnly(
            java.util.List<Song> in, String arabicQuery,
            String rawQuery) {
        return familyArabicOnly(in, arabicQuery, rawQuery);
    }

    static int scarfAwareScore(Song s, String arabicQuery,
                              String rawQuery) {
        return familyAwareScore(s, arabicQuery, rawQuery);
    }

    /** הצעות אחידות לנעליים/תיקים/שעונים/כובעים/
        חולצות/שמלות/מכנסיים/מעילים/צעיפים (58.9). */
    static java.util.List<String> scarfCleanSuggestions(
            java.util.List<String> raw, String query) {
        return familyCleanSuggestions(raw, query);
    }

    static boolean scarfPlaylistNoise(String title,
                                     String query) {
        return familyPlaylistNoise(title, query);
    }

    static boolean scarfPlaylistBelongs(String title,
            String uploader, String artistAr,
            String artistHe, boolean explicitScarf) {
        return familyPlaylistBelongs(title, uploader,
                artistAr, artistHe, false, false, false,
                false, false, false, false, false,
                explicitScarf, false, false, false, false,
                false, false, false);
    }


    // 58.10: כפפה/כפפות על שם הזמר (נכס מסחרי, אח של
    // צעיפים/מעילים/מכנסיים/שמלות/חולצות/כובעים/שעונים/
    // תיקים/נעליים/משקפי שמש/בושם/אופנה/תכשיטים) אינן
    // ביצוע שיר, בכל כתב ובכל משטח שעובר ב־Net: שער
    // תוצאות (כולל חלקיות ו"הצג עוד"), הצעות, אלבומים
    // ודף־זמר (רשימות ושירי רשימה) — אחיד עם המשפחות
    // הקודמות דרך פונקציות family למטה, כדי שבקשה מפורשת
    // למשפחה אחת לא תציל את האחרות, ובקשה לשתי משפחות
    // שומרת את שתיהן. בקשה מפורשת בכל כתב נשמרת
    // בין־כתבית, בלי להציל רעש אחר (מדבקות/טפט/
    // תמונות־בלבד/עיצוב־בלבד/ראיון/בושם/אופנה/נעליים/
    // תיקים/שעונים/כובעים/חולצות/שמלות/מכנסיים/מעילים/
    // צעיפים) ולהפך; קרדיט־עיצוב בשיר אמיתי עובר,
    // ומילה־בשיר אינה כפפות מסחריות: כף יד/كف ו־gloved
    // (טוקן שלם אחר) עוברים, וגם צירופי השיר של המשפחות
    // הקודמות (طرف المنديل/קצה המטפחת/فستان النوم/
    // قميص يوسف/coat of arms) נשמרים. قفازات/כפפות
    // חשופות הן הצורה המסחרית (כמו وشاح לבדו); בקשה
    // מפורשת מחזירה אותן. כפפות אינן גרסה קצרה, גם
    // כפפות קצרות/قفازات قصيرة/short gloves כבגד.
    private static final String[][] GLOVES_CREDIT = {
        {"تصميم القفازات", "قفازات"},
        {"تصميم قفازات", "قفازات"},
        {"تصميم القفاز", "قفاز"},
        {"تصميم قفاز", "قفاز"},
        {"gloves design", "gloves"},
        {"glove design", "glove"},
        {"עיצוב הכפפות", "הכפפות"},
        {"עיצוב כפפות", "כפפות"},
        {"עיצוב הכפפה", "הכפפה"},
        {"עיצוב כפפה", "כפפה"},
        {"עיצוב כפפת", "כפפת"}};
    private static final String[][] GLOVES_PHOTO = {
        {"صورة القفازات", "القفازات"},
        {"صورة قفازات", "قفازات"},
        {"صور القفازات", "القفازات"},
        {"صور قفازات", "قفازات"},
        {"صورة القفاز", "القفاز"},
        {"صورة قفاز", "قفاز"},
        {"صور القفاز", "القفاز"},
        {"صور قفاز", "قفاز"},
        {"gloves photos", "gloves"},
        {"gloves photo", "gloves"},
        {"gloves pictures", "gloves"},
        {"gloves picture", "gloves"},
        {"glove photos", "glove"},
        {"glove photo", "glove"},
        {"glove pictures", "glove"},
        {"glove picture", "glove"},
        {"תמונות הכפפות", "הכפפות"},
        {"תמונת הכפפות", "הכפפות"},
        {"תמונות כפפות", "כפפות"},
        {"תמונת כפפות", "כפפות"},
        {"תמונות הכפפה", "הכפפה"},
        {"תמונת הכפפה", "הכפפה"},
        {"תמונות כפפה", "כפפה"},
        {"תמונת כפפה", "כפפה"},
        {"תמונת כפפת", "כפפת"}};

    /** כותרת בלי קרדיט־עיצוב־כפפות: הקרדיט אינו רעש,
        אבל רעש אחר באותה כותרת נשאר ונבדק כרגיל. */
    static String glovesStripCredit(String title) {
        String out = title == null ? "" : title;
        for (String[] p : GLOVES_CREDIT) {
            out = bagsReplacePhrase(out, p[0], " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** صورة قفازات/gloves photo/תמונת כפפות כצירוף
        אחד: מילה־תמונה צמודה לכפפות אינה בקשת
        תמונות־בלבד. */
    static String glovesStripPhoto(String title) {
        String out = title == null ? "" : title;
        for (String[] p : GLOVES_PHOTO) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    private static boolean glovesBaseHit(String text) {
        if (text == null || text.trim().isEmpty()) {
            return false;
        }
        // ערבית כולל תחיליות מחוברות וסמיכות דרך
        // noiseWordHit (بقفازات/والقفازات/للقفازات/
        // بالقفازات/بقفاز, قفازات فيروز/قفاز فيروز);
        // كف (כף יד) אינה כאן.
        for (String form : new String[]{"قفازات",
                "قفاز"}) {
            if (Logic.noiseWordHit(text, form)) return true;
        }
        // לטינית בטוקן שלם בלבד: gloved אינו glove.
        if (hatLatinHit(text, "glove", "gloves")) {
            return true;
        }
        // עברית כולל תחיליות מחוברות וסמיכות (בכפפות/
        // הכפפות/לכפפות/הכפפה/כפפות חורף/כפפת חורף);
        // כף יד אינה כאן.
        String he = " " + Logic.normalizeHebrewKey(text)
                + " ";
        for (String base : new String[]{"כפפות",
                "כפפת", "כפפה"}) {
            for (String pre : new String[]{"", "ב", "ל",
                    "ה", "ו", "וב", "ול", "וה", "מ", "מה",
                    "ש"}) {
                if (he.contains(" " + pre + base + " ")) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean glovesFakeHit(String query) {
        if (query == null) return false;
        // הצורה שהמרת־השאילתה הישנה יצרה (جلوفيس/
        // جلوفي/كففوت/كففة/كففت ותחיליותיהן) כש־Net
        // מקבל רק שאילתה מומרת (הצעות): מזוהה כבקשה, לא
        // מוצגת כערבית. قفازات/قفاز אינן כאן כי הן
        // ערבית אמיתית.
        for (String fake : new String[]{"جلوفيس",
                "جلوفي",
                "وبكففوت", "ولكففوت", "وهكففوت",
                "بكففوت", "هكففوت", "لكففوت",
                "وكففوت", "مكففوت", "مهكففوت",
                "شكففوت", "كففوت",
                "وبكففة", "ولكففة", "وهكففة",
                "بكففة", "هكففة", "لكففة", "وكففة",
                "مكففة", "مهكففة", "شكففة", "كففة",
                "وبكففت", "ولكففت", "وهكففت",
                "بكففت", "هكففت", "لكففت", "وكففت",
                "مكففت", "مهكففت", "شكففت", "كففت"}) {
            if (Logic.noiseWordHit(query, fake)) {
                return true;
            }
        }
        return false;
    }

    /** כותרת כפפות (קרדיט־עיצוב לבדו אינו כותרת כזו). */
    static boolean glovesTitleHit(String title) {
        return glovesBaseHit(glovesStripCredit(title));
    }

    /** בקשת כפפות מפורשת בכל כתב, כולל צורת صورة X
        וקרדיט־עיצוב וצורה מזויפת מהמרה ישנה; כף יד/كف
        לבדם אינם בקשה. */
    static boolean glovesExplicitQuery(String query) {
        if (query == null) return false;
        return glovesBaseHit(query)
                || glovesFakeHit(query);
    }

    static boolean glovesNoiseHit(String title,
                                  String query) {
        return glovesTitleHit(title)
                && !glovesExplicitQuery(query);
    }

    /** שאילתה לבדיקות Logic: צירוף תמונת־/עיצוב־
        כפפות הופך לבקשת כפפות בלבד, כדי שלא יציל כותרת
        תמונות־בלבד/עיצוב־בלבד; כל צורת כפפות בכל כתב
        הופכת לצורה קנונית אחת (قفاز) כדי שכותרת בכתב
        אחר תתאים לבקשה מפורשת בין־כתבית, וצורה מזויפת
        הופכת לערבית אמיתית. */
    static String glovesSanitizeQuery(String query) {
        String out = query == null ? "" : query;
        out = glovesStripPhoto(out);
        for (String[] p : GLOVES_CREDIT) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        for (String form : new String[]{"gloves",
                "glove"}) {
            out = bagsReplaceToken(out, form, "قفاز");
        }
        // עברית: תחיליות מחוברות קודם, ואז טוקן שלם —
        // כף יד לא נפגעת.
        for (String form : new String[]{"ובכפפות",
                "ולכפפות", "והכפפות", "בכפפות",
                "לכפפות", "הכפפות", "וכפפות",
                "מכפפות", "מהכפפות", "שכפפות",
                "כפפות",
                "ובכפפה", "ולכפפה", "והכפפה",
                "בכפפה", "לכפפה", "הכפפה", "וכפפה",
                "מכפפה", "מהכפפה", "שכפפה", "כפפה",
                "ובכפפת", "ולכפפת", "והכפפת",
                "בכפפת", "לכפפת", "הכפפת", "וכפפת",
                "מכפפת", "מהכפפת", "שכפפת", "כפפת"}) {
            out = bagsReplaceToken(out, form, "قفاز");
        }
        // ערבית אמיתית, תחיליות מחוברות קודם
        for (String base : new String[]{"قفازات",
                "قفاز"}) {
            for (String pre : new String[]{"وال", "بال",
                    "لل", "ال", "و", "ب", "ل", ""}) {
                out = bagsReplacePhrase(out, pre + base,
                        "قفاز");
            }
        }
        // צורה מזויפת מהמרה ישנה, טוקן שלם בלבד
        for (String fake : new String[]{"جلوفيس",
                "جلوفي",
                "وبكففوت", "ولكففوت", "وهكففوت",
                "بكففوت", "هكففوت", "لكففوت",
                "وكففوت", "مكففوت", "مهكففوت",
                "شكففوت", "كففوت",
                "وبكففة", "ولكففة", "وهكففة",
                "بكففة", "هكففة", "لكففة", "وكففة",
                "مكففة", "مهكففة", "شكففة", "كففة",
                "وبكففت", "ولكففت", "وهكففت",
                "بكففت", "هكففت", "لكففت", "وكففت",
                "مكففت", "مهكففت", "شكففت", "كففت"}) {
            out = bagsReplaceToken(out, fake, "قفاز");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** כוונת חיפוש בערבית אמיתית, בלי תעתיק מזויף:
        gloves/כפפות→قفازات, glove/כפפה→قفاز,
        gloves photo/תמונת כפפות→صورة قفازات,
        glove photo/תמונת כפפה→صورة قفاز,
        gloves design/עיצוב כפפות→تصميم القفازات,
        glove design/עיצוב כפפה→تصميم القفاز. שם הזמר
        מההמרה הקיימת נשמר; רק צורת הכפפות מוחלפת. */
    static String glovesQueryToArabic(String rawQuery,
                                      String arabicQuery) {
        String ar = arabicQuery == null ? "" : arabicQuery;
        String raw = rawQuery == null ? "" : rawQuery;
        if (!glovesExplicitQuery(raw)
                && !glovesExplicitQuery(ar)) {
            return ar;
        }
        String all = raw + " " + ar;
        String low = all.toLowerCase();
        boolean plural = hatLatinHit(all, "gloves")
                || Logic.noiseWordHit(all, "قفازات")
                || all.contains("جلوفيس")
                || all.contains("كففوت")
                || all.contains("כפפות");
        boolean design = false;
        for (String[] p : GLOVES_CREDIT) {
            if (low.contains(p[0].toLowerCase())
                    || all.contains(p[0])) {
                design = true; break;
            }
        }
        boolean photo = !design
                && (Logic.noiseWordHit(all, "صورة")
                    || Logic.noiseWordHit(all, "صور")
                    || Logic.noiseWordHit(all, "photo")
                    || Logic.noiseWordHit(all, "photos")
                    || Logic.noiseWordHit(all, "picture")
                    || Logic.noiseWordHit(all, "pictures")
                    || all.contains("תמונת")
                    || all.contains("תמונות"));
        String base = plural ? "قفازات" : "قفاز";
        String definite = plural ? "القفازات" : "القفاز";
        String phrase = design
                ? "تصميم " + definite
                : photo ? "صورة " + base : base;
        // ליבת השאילתה בלי כל צורות הכפפות/תמונה/
        // עיצוב, ואז הצירוף האמיתי אחד — בלי כפילות
        // ובלי מזויף.
        String core = " " + glovesSanitizeQuery(ar) + " ";
        for (String tok : new String[]{"قفازات", "قفاز",
                "gloves", "glove",
                "כפפות", "הכפפות", "בכפפות",
                "כפפה", "הכפפה", "בכפפה", "כפפת",
                "صورة", "صور", "تصميم",
                "photo", "photos", "picture", "pictures",
                "design", "תמונת", "תמונות", "עיצוב",
                "جلوفيس", "جلوفي",
                "كففوت", "كففة", "كففت"}) {
            core = bagsReplacePhrase(core, " " + tok + " ",
                    " ");
        }
        return (core.trim() + " " + phrase).trim()
                .replaceAll("\\s+", " ");
    }

    private static String glovesCleanTitle(String title) {
        return glovesStripPhoto(glovesStripCredit(title));
    }

    /** שער תוצאות אחיד לנעליים/תיקים/שעונים/כובעים/
        חולצות/שמלות/מכנסיים/מעילים/צעיפים/כפפות
        (58.10). */
    static java.util.List<Song> glovesArabicOnly(
            java.util.List<Song> in, String arabicQuery,
            String rawQuery) {
        return familyArabicOnly(in, arabicQuery, rawQuery);
    }

    static int glovesAwareScore(Song s, String arabicQuery,
                                String rawQuery) {
        return familyAwareScore(s, arabicQuery, rawQuery);
    }

    /** הצעות אחידות לנעליים/תיקים/שעונים/כובעים/
        חולצות/שמלות/מכנסיים/מעילים/צעיפים/כפפות
        (58.10). */
    static java.util.List<String> glovesCleanSuggestions(
            java.util.List<String> raw, String query) {
        return familyCleanSuggestions(raw, query);
    }

    static boolean glovesPlaylistNoise(String title,
                                       String query) {
        return familyPlaylistNoise(title, query);
    }

    static boolean glovesPlaylistBelongs(String title,
            String uploader, String artistAr,
            String artistHe, boolean explicitGloves) {
        return familyPlaylistBelongs(title, uploader,
                artistAr, artistHe, false, false, false,
                false, false, false, false, false, false,
                explicitGloves, false, false, false,
                false, false, false);
    }


    // 59.1: גרב/גרביים על שם הזמר (נכס מסחרי, אח של
    // כפפות/צעיפים/מעילים/מכנסיים/שמלות/חולצות/כובעים/
    // שעונים/תיקים/נעליים/משקפי שמש/בושם/אופנה/תכשיטים)
    // אינם ביצוע שיר, בכל כתב ובכל משטח שעובר ב־Net: שער
    // תוצאות (כולל חלקיות ו"הצג עוד"), הצעות, אלבומים
    // ודף־זמר (רשימות ושירי רשימה) — אחיד עם המשפחות
    // הקודמות דרך פונקציות family למטה, כדי שבקשה מפורשת
    // למשפחה אחת לא תציל את האחרות, ובקשה לשתי משפחות
    // שומרת את שתיהן. בקשה מפורשת בכל כתב נשמרת
    // בין־כתבית, בלי להציל רעש אחר (מדבקות/טפט/
    // תמונות־בלבד/עיצוב־בלבד/ראיון/בושם/אופנה/נעליים/
    // תיקים/שעונים/כובעים/חולצות/שמלות/מכנסיים/מעילים/
    // צעיפים/כפפות) ולהפך; קרדיט־עיצוב בשיר אמיתי עובר,
    // ומילה־בשיר אינה גרביים מסחריים: جرب (ניסה/גרב
    // כמחלה, לא جورب), מגרב/מגרבי (מקום/סגנון, לא
    // מ+גרב/גרבי) ו־socked (טוקן שלם אחר) עוברים, וגם
    // צירופי השיר של המשפחות הקודמות (כף יד/كف/
    // طرف المنديل/קצה המטפחת/فستان النوم/قميص يوسف/
    // coat of arms) נשמרים. شراب אינו כאן: הוא גם משקה
    // ומילה בשיר, לא רק גרב במצרית. جوارب/גרביים חשופות
    // הן הצורה המסחרית (כמו قفازات לבדן); בקשה מפורשת
    // מחזירה אותן. גרביים אינם גרסה קצרה, גם גרביים
    // קצרים/جوارب قصيرة/short socks כבגד.
    private static final String[][] SOCKS_CREDIT = {
        {"تصميم الجوارب", "جوارب"},
        {"تصميم جوارب", "جوارب"},
        {"تصميم الجورب", "جورب"},
        {"تصميم جورب", "جورب"},
        {"socks design", "socks"},
        {"sock design", "sock"},
        {"עיצוב הגרביים", "הגרביים"},
        {"עיצוב גרביים", "גרביים"},
        {"עיצוב הגרב", "הגרב"},
        {"עיצוב גרב", "גרב"},
        {"עיצוב גרביי", "גרביי"},
        {"עיצוב גרבי", "גרבי"}};
    private static final String[][] SOCKS_PHOTO = {
        {"صورة الجوارب", "الجوارب"},
        {"صورة جوارب", "جوارب"},
        {"صور الجوارب", "الجوارب"},
        {"صور جوارب", "جوارب"},
        {"صورة الجورب", "الجورب"},
        {"صورة جورب", "جورب"},
        {"صور الجورب", "الجورب"},
        {"صور جورب", "جورب"},
        {"socks photos", "socks"},
        {"socks photo", "socks"},
        {"socks pictures", "socks"},
        {"socks picture", "socks"},
        {"sock photos", "sock"},
        {"sock photo", "sock"},
        {"sock pictures", "sock"},
        {"sock picture", "sock"},
        {"תמונות הגרביים", "הגרביים"},
        {"תמונת הגרביים", "הגרביים"},
        {"תמונות גרביים", "גרביים"},
        {"תמונת גרביים", "גרביים"},
        {"תמונות הגרב", "הגרב"},
        {"תמונת הגרב", "הגרב"},
        {"תמונות גרב", "גרב"},
        {"תמונת גרב", "גרב"},
        {"תמונת גרביי", "גרביי"},
        {"תמונת גרבי", "גרבי"}};

    /** כותרת בלי קרדיט־עיצוב־גרביים: הקרדיט אינו רעש,
        אבל רעש אחר באותה כותרת נשאר ונבדק כרגיל. */
    static String socksStripCredit(String title) {
        String out = title == null ? "" : title;
        for (String[] p : SOCKS_CREDIT) {
            out = bagsReplacePhrase(out, p[0], " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** صورة جوارب/socks photo/תמונת גרביים כצירוף
        אחד: מילה־תמונה צמודה לגרביים אינה בקשת
        תמונות־בלבד. */
    static String socksStripPhoto(String title) {
        String out = title == null ? "" : title;
        for (String[] p : SOCKS_PHOTO) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    private static boolean socksBaseHit(String text) {
        if (text == null || text.trim().isEmpty()) {
            return false;
        }
        // ערבית כולל תחיליות מחוברות וסמיכות דרך
        // noiseWordHit (بجوارب/والجوارب/للجوارب/
        // بالجوارب/بجورب, جوارب فيروز/جورب فيروز);
        // جرب וشراب אינם כאן.
        for (String form : new String[]{"جوارب",
                "جورب"}) {
            if (Logic.noiseWordHit(text, form)) return true;
        }
        // לטינית בטוקן שלם בלבד: socked אינו sock.
        if (hatLatinHit(text, "sock", "socks")) {
            return true;
        }
        // עברית כולל תחיליות מחוברות וסמיכות (בגרביים/
        // הגרביים/לגרביים/הגרב/גרבי חורף/גרביי חורף);
        // מגרב/מגרבי אינם מ+גרב/גרבי, לכן תחילית מ/מה
        // רק לגרביים המלאים (מגרביים/מהגרביים).
        String he = " " + Logic.normalizeHebrewKey(text)
                + " ";
        for (String base : new String[]{"גרביימ",
                "גרביי", "גרבי", "גרב"}) {
            for (String pre : new String[]{"", "ב", "ל",
                    "ה", "ו", "וב", "ול", "וה", "ש"}) {
                if (he.contains(" " + pre + base + " ")) {
                    return true;
                }
            }
        }
        for (String pre : new String[]{"מ", "מה"}) {
            if (he.contains(" " + pre + "גרביימ ")) {
                return true;
            }
        }
        return false;
    }

    private static boolean socksFakeHit(String query) {
        if (query == null) return false;
        // הצורה שהמרת־השאילתה הישנה יצרה (سوككس/سوكك/
        // جربييم/جربيي ותחיליותיהן) כש־Net מקבל רק
        // שאילתה מומרת (הצעות): מזוהה כבקשה, לא מוצגת
        // כערבית. جرب/جربي אינן כאן: הן מילה אמיתית
        // בשיר (نיסה/נסי), והמרת גרב/גרבי אליהן אינה
        // מצילה כותרת גרביים; جوارب/جورب אינן כאן כי
        // הן ערבית אמיתית.
        for (String fake : new String[]{"سوككس",
                "سوكك",
                "وبجربييم", "ولجربييم", "وهجربييم",
                "بجربييم", "هجربييم", "لجربييم",
                "وجربييم", "مجربييم", "مهجربييم",
                "شجربييم", "جربييم",
                "وبجربيي", "ولجربيي", "وهجربيي",
                "بجربيي", "هجربيي", "لجربيي",
                "وجربيي", "شجربيي", "جربيي"}) {
            if (Logic.noiseWordHit(query, fake)) {
                return true;
            }
        }
        return false;
    }

    /** כותרת גרביים (קרדיט־עיצוב לבדו אינו כותרת כזו). */
    static boolean socksTitleHit(String title) {
        return socksBaseHit(socksStripCredit(title));
    }

    /** בקשת גרביים מפורשת בכל כתב, כולל צורת صورة X
        וקרדיט־עיצוב וצורה מזויפת מהמרה ישנה; جرب/
        מגרב/מגרבי לבדם אינם בקשה. */
    static boolean socksExplicitQuery(String query) {
        if (query == null) return false;
        return socksBaseHit(query)
                || socksFakeHit(query);
    }

    static boolean socksNoiseHit(String title,
                                  String query) {
        return socksTitleHit(title)
                && !socksExplicitQuery(query);
    }

    /** שאילתה לבדיקות Logic: צירוף תמונת־/עיצוב־
        גרביים הופך לבקשת גרביים בלבד, כדי שלא יציל
        כותרת תמונות־בלבד/עיצוב־בלבד; כל צורת גרביים
        בכל כתב הופכת לצורה קנונית אחת (جورب) כדי
        שכותרת בכתב אחר תתאים לבקשה מפורשת בין־כתבית,
        וצורה מזויפת הופכת לערבית אמיתית. מגרב/מגרבי
        לא נפגעים. */
    static String socksSanitizeQuery(String query) {
        String out = query == null ? "" : query;
        out = socksStripPhoto(out);
        for (String[] p : SOCKS_CREDIT) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        for (String form : new String[]{"socks",
                "sock"}) {
            out = bagsReplaceToken(out, form, "جورب");
        }
        // עברית: תחיליות מחוברות קודם, ואז טוקן שלם —
        // מגרב/מגרבי לא נפגעים.
        for (String form : new String[]{"ובגרביים",
                "ולגרביים", "והגרביים", "בגרביים",
                "לגרביים", "הגרביים", "וגרביים",
                "מגרביים", "מהגרביים", "שגרביים",
                "גרביים",
                "ובגרביי", "ולגרביי", "והגרביי",
                "בגרביי", "לגרביי", "הגרביי",
                "וגרביי", "שגרביי", "גרביי",
                "ובגרבי", "ולגרבי", "והגרבי",
                "בגרבי", "לגרבי", "הגרבי", "וגרבי",
                "שגרבי", "גרבי",
                "ובגרב", "ולגרב", "והגרב", "בגרב",
                "לגרב", "הגרב", "וגרב", "שגרב",
                "גרב"}) {
            out = bagsReplaceToken(out, form, "جورب");
        }
        // ערבית אמיתית, תחיליות מחוברות קודם
        for (String base : new String[]{"جوارب",
                "جورب"}) {
            for (String pre : new String[]{"وال", "بال",
                    "لل", "ال", "و", "ب", "ل", ""}) {
                out = bagsReplacePhrase(out, pre + base,
                        "جورب");
            }
        }
        // צורה מזויפת מהמרה ישנה, טוקן שלם בלבד
        for (String fake : new String[]{"سوككس",
                "سوكك",
                "وبجربييم", "ولجربييم", "وهجربييم",
                "بجربييم", "هجربييم", "لجربييم",
                "وجربييم", "مجربييم", "مهجربييم",
                "شجربييم", "جربييم",
                "وبجربيي", "ولجربيي", "وهجربيي",
                "بجربيي", "هجربيي", "لجربيي",
                "وجربيي", "شجربيي", "جربيي"}) {
            out = bagsReplaceToken(out, fake, "جورب");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** כוונת חיפוש בערבית אמיתית, בלי תעתיק מזויף:
        socks/גרביים→جوارب, sock/גרב→جورب,
        socks photo/תמונת גרביים→صورة جوارب,
        sock photo/תמונת גרב→صورة جورب,
        socks design/עיצוב גרביים→تصميم الجوارب,
        sock design/עיצוב גרב→تصميم الجورب. שם הזמר
        מההמרה הקיימת נשמר; רק צורת הגרביים מוחלפת. */
    static String socksQueryToArabic(String rawQuery,
                                      String arabicQuery) {
        String ar = arabicQuery == null ? "" : arabicQuery;
        String raw = rawQuery == null ? "" : rawQuery;
        if (!socksExplicitQuery(raw)
                && !socksExplicitQuery(ar)) {
            return ar;
        }
        String all = raw + " " + ar;
        String low = all.toLowerCase();
        boolean plural = hatLatinHit(all, "socks")
                || Logic.noiseWordHit(all, "جوارب")
                || all.contains("سوككس")
                || all.contains("جربييم")
                || all.contains("גרביים")
                || all.contains("גרבי");
        boolean design = false;
        for (String[] p : SOCKS_CREDIT) {
            if (low.contains(p[0].toLowerCase())
                    || all.contains(p[0])) {
                design = true; break;
            }
        }
        boolean photo = !design
                && (Logic.noiseWordHit(all, "صورة")
                    || Logic.noiseWordHit(all, "صور")
                    || Logic.noiseWordHit(all, "photo")
                    || Logic.noiseWordHit(all, "photos")
                    || Logic.noiseWordHit(all, "picture")
                    || Logic.noiseWordHit(all, "pictures")
                    || all.contains("תמונת")
                    || all.contains("תמונות"));
        String base = plural ? "جوارب" : "جورب";
        String definite = plural ? "الجوارب" : "الجورب";
        String phrase = design
                ? "تصميم " + definite
                : photo ? "صورة " + base : base;
        // ליבת השאילתה בלי כל צורות הגרביים/תמונה/
        // עיצוב, ואז הצירוף האמיתי אחד — בלי כפילות
        // ובלי מזויף. جرب/جربي כאן רק כשארית־המרה של
        // גרב/גרבי בבקשה מפורשת; לבדם אינם בקשה.
        String core = " " + socksSanitizeQuery(ar) + " ";
        for (String tok : new String[]{"جوارب", "جورب",
                "socks", "sock",
                "גרביים", "הגרביים", "בגרביים",
                "גרב", "הגרב", "בגרב", "גרבי", "גרביי",
                "صورة", "صور", "تصميم",
                "photo", "photos", "picture", "pictures",
                "design", "תמונת", "תמונות", "עיצוב",
                "سوككس", "سوكك",
                "جربييم", "جربيي", "جربي", "جرب",
                "بجربي", "هجربي", "لجربي", "وجربي",
                "بجرب", "هجرب", "لجرب", "وجرب"}) {
            core = bagsReplacePhrase(core, " " + tok + " ",
                    " ");
        }
        return (core.trim() + " " + phrase).trim()
                .replaceAll("\\s+", " ");
    }

    private static String socksCleanTitle(String title) {
        return socksStripPhoto(socksStripCredit(title));
    }

    /** שער תוצאות אחיד לנעליים/תיקים/שעונים/כובעים/
        חולצות/שמלות/מכנסיים/מעילים/צעיפים/כפפות/
        גרביים (59.1). */
    static java.util.List<Song> socksArabicOnly(
            java.util.List<Song> in, String arabicQuery,
            String rawQuery) {
        return familyArabicOnly(in, arabicQuery, rawQuery);
    }

    static int socksAwareScore(Song s, String arabicQuery,
                                String rawQuery) {
        return familyAwareScore(s, arabicQuery, rawQuery);
    }

    /** הצעות אחידות לנעליים/תיקים/שעונים/כובעים/
        חולצות/שמלות/מכנסיים/מעילים/צעיפים/כפפות/
        גרביים (59.1). */
    static java.util.List<String> socksCleanSuggestions(
            java.util.List<String> raw, String query) {
        return familyCleanSuggestions(raw, query);
    }

    static boolean socksPlaylistNoise(String title,
                                       String query) {
        return familyPlaylistNoise(title, query);
    }

    static boolean socksPlaylistBelongs(String title,
            String uploader, String artistAr,
            String artistHe, boolean explicitSocks) {
        return familyPlaylistBelongs(title, uploader,
                artistAr, artistHe, false, false, false,
                false, false, false, false, false, false,
                false, explicitSocks, false, false,
                false, false, false);
    }


    // 59.2: חגורה/חגורות על שם הזמר (נכס מסחרי, אח של
    // גרביים/כפפות/צעיפים/מעילים/מכנסיים/שמלות/חולצות/
    // כובעים/שעונים/תיקים/נעליים/משקפי שמש/בושם/אופנה/
    // תכשיטים) אינן ביצוע שיר, בכל כתב ובכל משטח שעובר
    // ב־Net: שער תוצאות (כולל חלקיות ו"הצג עוד"), הצעות,
    // אלבומים ודף־זמר (רשימות ושירי רשימה) — אחיד עם
    // המשפחות הקודמות דרך פונקציות family למטה, כדי
    // שבקשה מפורשת למשפחה אחת לא תציל את האחרות, ובקשה
    // לשתי משפחות שומרת את שתיהן. בקשה מפורשת בכל כתב
    // נשמרת בין־כתבית, בלי להציל רעש אחר (מדבקות/טפט/
    // תמונות־בלבד/עיצוב־בלבד/ראיון/בושם/אופנה/נעליים/
    // תיקים/שעונים/כובעים/חולצות/שמלות/מכנסיים/מעילים/
    // צעיפים/כפפות/גרביים) ולהפך; קרדיט־עיצוב בשיר
    // אמיתי עובר, ומילה־בשיר אינה חגורות מסחריות:
    // חגור (חגור־חרב, לא חגורה), belted (טוקן שלם אחר)
    // וצירוף־הבטיחות حزام الأمان/seat belt/חגורת בטיחות
    // עוברים ואינם בקשת חגורות, וגם צירופי השיר של
    // המשפחות הקודמות (جرب/מגרב/כף יד/كف/طرف المنديل/
    // קצה המטפחת/فستان النوم/قميص يوسف/coat of arms)
    // נשמרים. أحزمة/חגורות חשופות הן הצורה המסחרית
    // (כמו جوارب לבדן); בקשה מפורשת מחזירה אותן.
    // חגורות אינן גרסה קצרה; חגורות קצרות כבגד אינן
    // סמן קצר. גבול כן: חגורה קצרה/حزام قصير/short belt
    // עדיין מסומנים ב־Logic.hasShortVersionMarker —
    // חריג־הבגד שם (כמו جوارب قصيرة ב־59.1) שייך ל־Logic
    // ולא נגעתי בו בסבב זה; בשער כאן הם נדחים כרעש־
    // חגורות בלי בקשה מפורשת בכל מקרה.
    private static final String[][] BELTS_CREDIT = {
        {"تصميم الأحزمة", "أحزمة"},
        {"تصميم أحزمة", "أحزمة"},
        {"تصميم الحزام", "حزام"},
        {"تصميم حزام", "حزام"},
        {"belts design", "belts"},
        {"belt design", "belt"},
        {"עיצוב החגורות", "החגורות"},
        {"עיצוב חגורות", "חגורות"},
        {"עיצוב החגורה", "החגורה"},
        {"עיצוב חגורה", "חגורה"},
        {"עיצוב חגורת", "חגורת"}};
    private static final String[][] BELTS_PHOTO = {
        {"صورة الأحزمة", "الأحزمة"},
        {"صورة أحزمة", "أحزمة"},
        {"صور الأحزمة", "الأحزمة"},
        {"صور أحزمة", "أحزمة"},
        {"صورة الحزام", "الحزام"},
        {"صورة حزام", "حزام"},
        {"صور الحزام", "الحزام"},
        {"صور حزام", "حزام"},
        {"belts photos", "belts"},
        {"belts photo", "belts"},
        {"belts pictures", "belts"},
        {"belts picture", "belts"},
        {"belt photos", "belt"},
        {"belt photo", "belt"},
        {"belt pictures", "belt"},
        {"belt picture", "belt"},
        {"תמונות החגורות", "החגורות"},
        {"תמונת החגורות", "החגורות"},
        {"תמונות חגורות", "חגורות"},
        {"תמונת חגורות", "חגורות"},
        {"תמונות החגורה", "החגורה"},
        {"תמונת החגורה", "החגורה"},
        {"תמונות חגורה", "חגורה"},
        {"תמונת חגורה", "חגורה"},
        {"תמונת חגורת", "חגורת"}};
    // צירוף־בטיחות, לא נכס מסחרי: حزام الأمان /
    // seat belt / חגורת בטיחות, וגם צורתו המומרת
    // (سيات بيلت/حجورت بطيحوت) בשאילתה מומרת בלבד.
    private static final String[] BELTS_SEAT = {
        "أحزمة الأمان", "حزام الأمان",
        "seat belts", "seat belt",
        "seatbelts", "seatbelt",
        "חגורות בטיחות", "חגורת בטיחות",
        "سيات بيلتس", "سيات بيلت",
        "حجوروت بطيحوت", "حجورت بطيحوت"};

    /** כותרת בלי קרדיט־עיצוב־חגורות: הקרדיט אינו רעש,
        אבל רעש אחר באותה כותרת נשאר ונבדק כרגיל. */
    static String beltsStripCredit(String title) {
        String out = title == null ? "" : title;
        for (String[] p : BELTS_CREDIT) {
            out = bagsReplacePhrase(out, p[0], " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** صورة أحزمة/belts photo/תמונת חגורות כצירוף
        אחד: מילה־תמונה צמודה לחגורות אינה בקשת
        תמונות־בלבד. */
    static String beltsStripPhoto(String title) {
        String out = title == null ? "" : title;
        for (String[] p : BELTS_PHOTO) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** בלי צירוף־הבטיחות: חגורת בטיחות לבדה אינה
        חגורות מסחריות ואינה בקשת חגורות. */
    static String beltsStripSeat(String title) {
        String out = title == null ? "" : title;
        for (String p : BELTS_SEAT) {
            out = bagsReplacePhrase(out, p, " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    private static boolean beltsBaseHit(String text) {
        if (text == null || text.trim().isEmpty()) {
            return false;
        }
        // ערבית כולל תחיליות מחוברות וסמיכות דרך
        // noiseWordHit (بحزام/والحزام/للأحزمة/بالأحزمة,
        // أحزمة فيروز/حزام جلد); חגור העברי אינו כאן.
        for (String form : new String[]{"أحزمة",
                "حزام"}) {
            if (Logic.noiseWordHit(text, form)) return true;
        }
        // לטינית בטוקן שלם בלבד: belted/seatbelt אינם
        // belt.
        if (hatLatinHit(text, "belt", "belts")) {
            return true;
        }
        // עברית כולל תחיליות מחוברות וסמיכות (בחגורה/
        // החגורות/לחגורות/חגורת עור/חגורות עור);
        // חגור לבדו אינו כאן.
        String he = " " + Logic.normalizeHebrewKey(text)
                + " ";
        for (String base : new String[]{"חגורות",
                "חגורה", "חגורת"}) {
            for (String pre : new String[]{"", "ב", "ל",
                    "ה", "ו", "וב", "ול", "וה", "מ", "מה",
                    "ש"}) {
                if (he.contains(" " + pre + base + " ")) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean beltsFakeHit(String query) {
        if (query == null) return false;
        // הצורה שהמרת־השאילתה הישנה יצרה (بيلتس/بيلت/
        // حجوروت/حجورة/حجورت ותחיליותיהן) כש־Net מקבל
        // רק שאילתה מומרת (הצעות): מזוהה כבקשה, לא
        // מוצגת כערבית. حجور (חגור) אינו כאן: הוא מילה
        // אמיתית בשיר, והמרתו אינה מצילה כותרת חגורות;
        // أحزمة/حزام אינן כאן כי הן ערבית אמיתית.
        for (String fake : new String[]{"بيلتس",
                "بيلت",
                "وبحجوروت", "ولحجوروت", "وهحجوروت",
                "بحجوروت", "هحجوروت", "لحجوروت",
                "وحجوروت", "محجوروت", "مهحجوروت",
                "شحجوروت", "حجوروت",
                "وبحجورة", "ولحجورة", "وهحجورة",
                "بحجورة", "هحجورة", "لحجورة",
                "وحجورة", "محجورة", "مهحجورة",
                "شحجورة", "حجورة",
                "وبحجورت", "ولحجورت", "وهحجورت",
                "بحجورت", "هحجورت", "لحجورت",
                "وحجورت", "محجورت", "مهحجورت",
                "شحجورت", "حجورت"}) {
            if (Logic.noiseWordHit(query, fake)) {
                return true;
            }
        }
        return false;
    }

    /** כותרת חגורות (קרדיט־עיצוב או חגורת בטיחות
        לבדם אינם כותרת כזו). */
    static boolean beltsTitleHit(String title) {
        return beltsBaseHit(beltsStripSeat(
                beltsStripCredit(title)));
    }

    /** בקשת חגורות מפורשת בכל כתב, כולל צורת صورة X
        וקרדיט־עיצוב וצורה מזויפת מהמרה ישנה; חגור/
        belted/חגורת בטיחות לבדם אינם בקשה. */
    static boolean beltsExplicitQuery(String query) {
        if (query == null) return false;
        String noSeat = beltsStripSeat(query);
        return beltsBaseHit(noSeat)
                || beltsFakeHit(noSeat);
    }

    static boolean beltsNoiseHit(String title,
                                  String query) {
        return beltsTitleHit(title)
                && !beltsExplicitQuery(query);
    }

    /** שאילתה לבדיקות Logic: צירוף תמונת־/עיצוב־
        חגורות הופך לבקשת חגורות בלבד, כדי שלא יציל
        כותרת תמונות־בלבד/עיצוב־בלבד; כל צורת חגורות
        בכל כתב הופכת לצורה קנונית אחת (حزام) כדי
        שכותרת בכתב אחר תתאים לבקשה מפורשת בין־כתבית,
        וצורה מזויפת הופכת לערבית אמיתית. חגור/belted/
        חגורת בטיחות לא נפגעים כבקשה. */
    static String beltsSanitizeQuery(String query) {
        String out = query == null ? "" : query;
        out = beltsStripSeat(out);
        out = beltsStripPhoto(out);
        for (String[] p : BELTS_CREDIT) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        for (String form : new String[]{"belts",
                "belt"}) {
            out = bagsReplaceToken(out, form, "حزام");
        }
        // עברית: תחיליות מחוברות קודם, ואז טוקן שלם —
        // חגור לא נפגע.
        for (String form : new String[]{"ובחגורות",
                "ולחגורות", "והחגורות", "בחגורות",
                "לחגורות", "החגורות", "וחגורות",
                "מחגורות", "מהחגורות", "שחגורות",
                "חגורות",
                "ובחגורה", "ולחגורה", "והחגורה",
                "בחגורה", "לחגורה", "החגורה",
                "וחגורה", "מחגורה", "מהחגורה",
                "שחגורה", "חגורה",
                "ובחגורת", "ולחגורת", "והחגורת",
                "בחגורת", "לחגורת", "החגורת",
                "וחגורת", "מחגורת", "מהחגורת",
                "שחגורת", "חגורת"}) {
            out = bagsReplaceToken(out, form, "حزام");
        }
        // ערבית אמיתית, תחיליות מחוברות קודם
        for (String base : new String[]{"أحزمة",
                "حزام"}) {
            for (String pre : new String[]{"وال", "بال",
                    "لل", "ال", "و", "ب", "ل", ""}) {
                out = bagsReplacePhrase(out, pre + base,
                        "حزام");
            }
        }
        // צורה מזויפת מהמרה ישנה, טוקן שלם בלבד
        for (String fake : new String[]{"بيلتس",
                "بيلت",
                "وبحجوروت", "ولحجوروت", "وهحجوروت",
                "بحجوروت", "هحجوروت", "لحجوروت",
                "وحجوروت", "محجوروت", "مهحجوروت",
                "شحجوروت", "حجوروت",
                "وبحجورة", "ولحجورة", "وهحجورة",
                "بحجورة", "هحجورة", "لحجورة",
                "وحجورة", "محجورة", "مهحجورة",
                "شحجورة", "حجورة",
                "وبحجورت", "ولحجورت", "وهحجورت",
                "بحجورت", "هحجورت", "لحجورت",
                "وحجورت", "محجورت", "مهحجورت",
                "شحجورت", "حجورت"}) {
            out = bagsReplaceToken(out, fake, "حزام");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** כוונת חיפוש בערבית אמיתית, בלי תעתיק מזויף:
        belts/חגורות→أحزمة, belt/חגורה→حزام,
        belts photo/תמונות חגורות→صورة أحزمة,
        belt photo/תמונת חגורה→صورة حزام,
        belts design/עיצוב חגורות→تصميم الأحزمة,
        belt design/עיצוב חגורה→تصميم الحزام. שם הזמר
        מההמרה הקיימת נשמר; רק צורת החגורות מוחלפת. */
    static String beltsQueryToArabic(String rawQuery,
                                      String arabicQuery) {
        String ar = arabicQuery == null ? "" : arabicQuery;
        String raw = rawQuery == null ? "" : rawQuery;
        if (!beltsExplicitQuery(raw)
                && !beltsExplicitQuery(ar)) {
            return ar;
        }
        String all = raw + " " + ar;
        String low = all.toLowerCase();
        boolean plural = hatLatinHit(all, "belts")
                || Logic.noiseWordHit(all, "أحزمة")
                || all.contains("بيلتس")
                || all.contains("حجوروت")
                || all.contains("חגורות");
        boolean design = false;
        for (String[] p : BELTS_CREDIT) {
            if (low.contains(p[0].toLowerCase())
                    || all.contains(p[0])) {
                design = true; break;
            }
        }
        boolean photo = !design
                && (Logic.noiseWordHit(all, "صورة")
                    || Logic.noiseWordHit(all, "صور")
                    || Logic.noiseWordHit(all, "photo")
                    || Logic.noiseWordHit(all, "photos")
                    || Logic.noiseWordHit(all, "picture")
                    || Logic.noiseWordHit(all, "pictures")
                    || all.contains("תמונת")
                    || all.contains("תמונות"));
        String base = plural ? "أحزمة" : "حزام";
        String definite = plural ? "الأحزمة" : "الحزام";
        String phrase = design
                ? "تصميم " + definite
                : photo ? "صورة " + base : base;
        // ליבת השאילתה בלי כל צורות החגורות/תמונה/
        // עיצוב, ואז הצירוף האמיתי אחד — בלי כפילות
        // ובלי מזויף. حجور כאן רק כשארית־המרה של חגורה
        // בבקשה מפורשת; לבדו אינו בקשה.
        String core = " " + beltsSanitizeQuery(ar) + " ";
        for (String tok : new String[]{"أحزمة", "حزام",
                "belts", "belt",
                "חגורות", "החגורות", "בחגורות",
                "חגורה", "החגורה", "בחגורה", "חגורת",
                "صورة", "صور", "تصميم",
                "photo", "photos", "picture", "pictures",
                "design", "תמונת", "תמונות", "עיצוב",
                "بيلتس", "بيلت",
                "حجوروت", "حجورة", "حجورت", "حجور"}) {
            core = bagsReplacePhrase(core, " " + tok + " ",
                    " ");
        }
        return (core.trim() + " " + phrase).trim()
                .replaceAll("\\s+", " ");
    }

    private static String beltsCleanTitle(String title) {
        return beltsStripSeat(beltsStripPhoto(
                beltsStripCredit(title)));
    }

    /** שער תוצאות אחיד לנעליים/תיקים/שעונים/כובעים/
        חולצות/שמלות/מכנסיים/מעילים/צעיפים/כפפות/
        גרביים/חגורות (59.2). */
    static java.util.List<Song> beltsArabicOnly(
            java.util.List<Song> in, String arabicQuery,
            String rawQuery) {
        return familyArabicOnly(in, arabicQuery, rawQuery);
    }

    static int beltsAwareScore(Song s, String arabicQuery,
                                String rawQuery) {
        return familyAwareScore(s, arabicQuery, rawQuery);
    }

    /** הצעות אחידות לנעליים/תיקים/שעונים/כובעים/
        חולצות/שמלות/מכנסיים/מעילים/צעיפים/כפפות/
        גרביים/חגורות (59.2). */
    static java.util.List<String> beltsCleanSuggestions(
            java.util.List<String> raw, String query) {
        return familyCleanSuggestions(raw, query);
    }

    static boolean beltsPlaylistNoise(String title,
                                       String query) {
        return familyPlaylistNoise(title, query);
    }

    static boolean beltsPlaylistBelongs(String title,
            String uploader, String artistAr,
            String artistHe, boolean explicitBelts) {
        return familyPlaylistBelongs(title, uploader,
                artistAr, artistHe, false, false, false,
                false, false, false, false, false, false,
                false, false, explicitBelts, false,
                false, false, false);
    }


    // 59.3: עניבה/עניבות על שם הזמר (נכס מסחרי, אח של
    // חגורות/גרביים/כפפות/צעיפים/מעילים/מכנסיים/שמלות/
    // חולצות/כובעים/שעונים/תיקים/נעליים) אינן ביצוע שיר,
    // בכל כתב ובכל משטח שעובר ב־Net: שער תוצאות (כולל
    // חלקיות ו"הצג עוד"), הצעות, אלבומים ודף־זמר —
    // אחיד עם המשפחות הקודמות דרך פונקציות family למטה,
    // כדי שבקשה מפורשת למשפחה אחת לא תציל את האחרות,
    // ובקשה לשתי משפחות שומרת את שתיהן. בקשה מפורשת בכל
    // כתב נשמרת בין־כתבית, בלי להציל רעש אחר ולהפך;
    // קרדיט־עיצוב בשיר אמיתי (تصميم ربطة العنق/tie
    // design/עיצוב עניבה) עובר. זהירות מילה־בשיר: عنق
    // לבדו (צוואר) וربطة לבדה אינם עניבה, ו־tie כפועל/
    // תיקו (tie me/ties that bind/tie game) אינו בגד
    // ואינו בקשת עניבות. עניבות אינן גרסה קצרה; עניבה
    // קצרה/short tie כבגד אינן סמן קצר (Logic).
    private static final String[][] TIES_CREDIT = {
        {"تصميم ربطات العنق", "ربطات عنق"},
        {"تصميم ربطة العنق", "ربطة عنق"},
        {"تصميم ربطات عنق", "ربطات عنق"},
        {"تصميم ربطة عنق", "ربطة عنق"},
        {"تصميم الكرافات", "كرافات"},
        {"تصميم كرافات", "كرافات"},
        {"neckties design", "neckties"},
        {"necktie design", "necktie"},
        {"bow ties design", "bow ties"},
        {"bow tie design", "bow tie"},
        {"ties design", "ties"},
        {"tie design", "tie"},
        {"cravats design", "cravats"},
        {"cravat design", "cravat"},
        {"עיצוב העניבות", "העניבות"},
        {"עיצוב עניבות", "עניבות"},
        {"עיצוב העניבה", "העניבה"},
        {"עיצוב עניבה", "עניבה"},
        {"עיצוב עניבת", "עניבת"}};
    private static final String[][] TIES_PHOTO = {
        {"صورة ربطات العنق", "ربطات عنق"},
        {"صورة ربطة العنق", "ربطة عنق"},
        {"صور ربطات العنق", "ربطات عنق"},
        {"صور ربطة العنق", "ربطة عنق"},
        {"صورة ربطات عنق", "ربطات عنق"},
        {"صورة ربطة عنق", "ربطة عنق"},
        {"صور ربطات عنق", "ربطات عنق"},
        {"صور ربطة عنق", "ربطة عنق"},
        {"صورة كرافات", "كرافات"},
        {"صور كرافات", "كرافات"},
        {"neckties photos", "neckties"},
        {"neckties photo", "neckties"},
        {"necktie photos", "necktie"},
        {"necktie photo", "necktie"},
        {"bow ties photos", "bow ties"},
        {"bow ties photo", "bow ties"},
        {"bow tie photos", "bow tie"},
        {"bow tie photo", "bow tie"},
        {"ties photos", "ties"},
        {"ties photo", "ties"},
        {"ties pictures", "ties"},
        {"ties picture", "ties"},
        {"tie photos", "tie"},
        {"tie photo", "tie"},
        {"tie pictures", "tie"},
        {"tie picture", "tie"},
        {"תמונות העניבות", "העניבות"},
        {"תמונת העניבות", "העניבות"},
        {"תמונות עניבות", "עניבות"},
        {"תמונת עניבות", "עניבות"},
        {"תמונות העניבה", "העניבה"},
        {"תמונת העניבה", "העניבה"},
        {"תמונות עניבה", "עניבה"},
        {"תמונת עניבה", "עניבה"},
        {"תמונת עניבת", "עניבת"}};
    // צירוף־שיר, לא בגד: tie כפועל/תיקו, וצורתו
    // המומרת (تيي مي/تيي جامي) בשאילתה מומרת בלבד.
    private static final String[] TIES_SONG = {
        "ties that bind", "tie that binds",
        "tie breaker", "tie-breaker", "tiebreak",
        "tie game", "tie match", "tie score",
        "tie me", "tie you", "tie him", "tie her",
        "tie us", "tie them", "tie it", "tie up",
        "تييس ثات بيند", "تيي جامي", "تيي مي"};

    /** כותרת בלי קרדיט־עיצוב־עניבות: הקרדיט אינו רעש,
        אבל רעש אחר באותה כותרת נשאר ונבדק כרגיל. */
    static String tiesStripCredit(String title) {
        String out = title == null ? "" : title;
        for (String[] p : TIES_CREDIT) {
            out = bagsReplacePhrase(out, p[0], " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** صورة ربطة عنق/tie photo/תמונת עניבה כצירוף
        אחד: מילה־תמונה צמודה לעניבה אינה בקשת
        תמונות־בלבד. */
    static String tiesStripPhoto(String title) {
        String out = title == null ? "" : title;
        for (String[] p : TIES_PHOTO) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** בלי צירוף־השיר tie me/tie game: לבדו אינו
        עניבות מסחריות ואינו בקשת עניבות. */
    static String tiesStripSong(String title) {
        String out = title == null ? "" : title;
        for (String p : TIES_SONG) {
            out = bagsReplacePhrase(out, p, " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    private static boolean tiesBaseHit(String text) {
        if (text == null || text.trim().isEmpty()) {
            return false;
        }
        String clean = tiesStripSong(text);
        // ערבית: רק צירוף־העניבה המלא כולל תחיליות
        // מחוברות וסמיכות דרך noiseWordHit (بربطة عنق/
        // والربطة العنق/لربطات عنق/ربطة عنق فيروز);
        // عنق/ربطة לבדם מילה בשיר ואינם כאן.
        for (String form : new String[]{"ربطة عنق",
                "ربطات عنق", "رباط عنق", "أربطة عنق",
                "كرافات", "كرافاتة"}) {
            if (Logic.noiseWordHit(clean, form)) {
                return true;
            }
        }
        // לטינית בטוקן שלם בלבד, אחרי הסרת tie
        // כפועל/תיקו למעלה.
        if (hatLatinHit(clean, "tie", "ties",
                "necktie", "neckties", "bowtie",
                "bowties", "cravat", "cravats")) {
            return true;
        }
        // עברית כולל תחיליות מחוברות וסמיכות
        // (בעניבות/העניבה/לעניבות/עניבת משי).
        String he = " " + Logic.normalizeHebrewKey(clean)
                + " ";
        for (String base : new String[]{"עניבות",
                "עניבה", "עניבת"}) {
            for (String pre : new String[]{"", "ב", "ל",
                    "ה", "ו", "וב", "ול", "וה", "מ", "מה",
                    "ש"}) {
                if (he.contains(" " + pre + base + " ")) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean tiesFakeHit(String query) {
        if (query == null) return false;
        // הצורה שהמרת־השאילתה הישנה יצרה (تيي/تييس/
        // نيككتيي/بووتيي/عنيبة/عنيبوت ותחיליותיהן)
        // כש־Net מקבל רק שאילתה מומרת (הצעות): מזוהה
        // כבקשה, לא מוצגת כערבית. تيي مي/جامي של שיר
        // הוסרו למעלה ואינם בקשה.
        String clean = tiesStripSong(query);
        for (String fake : new String[]{"نيككتييس",
                "نيككتيي", "بووتييس", "بووتيي",
                "تييس", "تيي"}) {
            if (Logic.noiseWordHit(clean, fake)) {
                return true;
            }
        }
        for (String base : new String[]{"عنيبوت",
                "عنيبة", "عنيبت"}) {
            for (String pre : new String[]{"وب", "ول",
                    "وه", "ب", "ه", "ل", "و", "م", "مه",
                    "ش", ""}) {
                if (Logic.noiseWordHit(clean, pre + base)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** כותרת עניבות (קרדיט־עיצוב, عنق לבדו או tie
        כפועל/תיקו לבדם אינם כותרת כזו). */
    static boolean tiesTitleHit(String title) {
        return tiesBaseHit(tiesStripCredit(title));
    }

    /** בקשת עניבות מפורשת בכל כתב, כולל צורת صورة X
        וקרדיט־עיצוב וצורה מזויפת מהמרה ישנה; عنق
        לבדו ו־tie me/tie game לבדם אינם בקשה. */
    static boolean tiesExplicitQuery(String query) {
        if (query == null) return false;
        String clean = tiesStripSong(query);
        return tiesBaseHit(clean) || tiesFakeHit(clean);
    }

    /** שאילתה גולמית שהיא רק tie כפועל/תיקו: ההמרה
        שלה ל־تيي אינה בקשת עניבה מסחרית ולא מצילה
        כותרת עניבות. */
    private static boolean tiesSongOnlyQuery(String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return false;
        }
        if (tiesExplicitQuery(tiesStripSong(raw))) {
            return false;
        }
        return tiesBaseHit(raw) || tiesFakeHit(raw);
    }

    static boolean tiesNoiseHit(String title,
                                  String query) {
        return tiesTitleHit(title)
                && !(tiesExplicitQuery(query)
                    && !tiesSongOnlyQuery(query));
    }

    /** שאילתה לבדיקות Logic: צירוף תמונת־/עיצוב־
        עניבות הופך לבקשת עניבות בלבד, כדי שלא יציל
        כותרת תמונות־בלבד/עיצוב־בלבד; כל צורת עניבות
        בכל כתב הופכת לצורה קנונית אחת (كرافات) כדי
        שכותרת בכתב אחר תתאים לבקשה מפורשת
        בין־כתבית, וצורה מזויפת הופכת לערבית אמיתית.
        عنق לבדו ו־tie me לא נפגעים כבקשה. */
    static String tiesSanitizeQuery(String query) {
        String out = query == null ? "" : query;
        out = tiesStripSong(out);
        out = tiesStripPhoto(out);
        for (String[] p : TIES_CREDIT) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        for (String form : new String[]{"bow ties",
                "bow tie", "neck ties", "neck tie"}) {
            out = bagsReplacePhrase(out, form, "كرافات");
        }
        for (String form : new String[]{"neckties",
                "necktie", "bowties", "bowtie", "ties",
                "tie", "cravats", "cravat"}) {
            out = bagsReplaceToken(out, form, "كرافات");
        }
        // עברית: תחיליות מחוברות קודם, ואז טוקן שלם
        for (String base : new String[]{"עניבות",
                "עניבה", "עניבת"}) {
            for (String pre : new String[]{"וב", "ול",
                    "וה", "ב", "ל", "ה", "ו", "מ", "מה",
                    "ש", ""}) {
                out = bagsReplaceToken(out, pre + base,
                        "كرافات");
            }
        }
        // ערבית אמיתית, תחיליות מחוברות קודם; عنق
        // לבדו לא נפגע כי רק הצירוף המלא מוחלף.
        for (String form : new String[]{
                "ربطات العنق", "ربطة العنق",
                "ربطات عنق", "ربطة عنق",
                "أربطة العنق", "أربطة عنق",
                "رباط العنق", "رباط عنق"}) {
            for (String pre : new String[]{"وال", "بال",
                    "لل", "ول", "وب", "ال", "و", "ب",
                    "ل", ""}) {
                out = bagsReplacePhrase(out, pre + form,
                        "كرافات");
            }
        }
        for (String form : new String[]{"كرافاتة",
                "كرافات"}) {
            for (String pre : new String[]{"وال", "بال",
                    "لل", "ول", "وب", "ال", "و", "ب",
                    "ل", ""}) {
                out = bagsReplacePhrase(out, pre + form,
                        "كرافات");
            }
        }
        // צורה מזויפת מהמרה ישנה, טוקן שלם בלבד
        for (String fake : new String[]{"نيككتييس",
                "نيككتيي", "بووتييس", "بووتيي",
                "تييس", "تيي"}) {
            out = bagsReplaceToken(out, fake, "كرافات");
        }
        for (String base : new String[]{"عنيبوت",
                "عنيبة", "عنيبت"}) {
            for (String pre : new String[]{"وب", "ول",
                    "وه", "ب", "ه", "ل", "و", "م", "مه",
                    "ش", ""}) {
                out = bagsReplaceToken(out, pre + base,
                        "كرافات");
            }
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** כוונת חיפוש בערבית אמיתית, בלי תעתיק מזויף:
        tie/עניבה→ربطة عنق, ties/עניבות→ربطات عنق,
        tie photo/תמונת עניבה→صورة ربطة عنق,
        ties photo/תמונות עניבות→صورة ربطات عنق,
        tie design/עיצוב עניבה→تصميم ربطة العنق,
        ties design/עיצוב עניבות→تصميم ربطات العنق.
        שם הזמר מההמרה הקיימת נשמר; רק צורת העניבות
        מוחלפת. tie me/عنق לבדם אינם כוונת עניבות. */
    static String tiesQueryToArabic(String rawQuery,
                                      String arabicQuery) {
        String ar = arabicQuery == null ? "" : arabicQuery;
        String raw = rawQuery == null ? "" : rawQuery;
        if (tiesSongOnlyQuery(raw)) return ar;
        if (!tiesExplicitQuery(raw)
                && !tiesExplicitQuery(ar)) {
            return ar;
        }
        String all = raw + " " + ar;
        String low = all.toLowerCase();
        boolean plural = hatLatinHit(all, "ties",
                    "neckties", "bowties", "cravats")
                || Logic.noiseWordHit(all, "ربطات عنق")
                || Logic.noiseWordHit(all, "أربطة عنق")
                || Logic.noiseWordHit(all, "كرافات")
                || all.contains("تييس")
                || all.contains("عنيبوت")
                || all.contains("עניבות");
        boolean design = low.contains("design")
                || all.contains("تصميم")
                || all.contains("עיצוב");
        boolean photo = !design
                && (Logic.noiseWordHit(all, "صورة")
                    || Logic.noiseWordHit(all, "صور")
                    || Logic.noiseWordHit(all, "photo")
                    || Logic.noiseWordHit(all, "photos")
                    || Logic.noiseWordHit(all, "picture")
                    || Logic.noiseWordHit(all, "pictures")
                    || all.contains("תמונת")
                    || all.contains("תמונות"));
        String base = plural ? "ربطات عنق" : "ربطة عنق";
        String definite = plural ? "ربطات العنق"
                : "ربطة العنق";
        String phrase = design
                ? "تصميم " + definite
                : photo ? "صورة " + base : base;
        // ליבת השאילתה בלי כל צורות העניבות/תמונה/
        // עיצוב, ואז הצירוף האמיתי אחד — בלי כפילות
        // ובלי מזויף.
        String core = " " + tiesSanitizeQuery(ar) + " ";
        for (String tok : new String[]{"كرافات",
                "ربطة", "ربطات", "رباط", "أربطة",
                "عنق", "العنق",
                "ties", "tie", "neckties", "necktie",
                "bowties", "bowtie", "cravats", "cravat",
                "עניבות", "העניבות", "בעניבות",
                "עניבה", "העניבה", "בעניבה", "עניבת",
                "صورة", "صور", "تصميم",
                "photo", "photos", "picture", "pictures",
                "design", "תמונת", "תמונות", "עיצוב",
                "نيككتييس", "نيككتيي", "بووتييس",
                "بووتيي", "تييس", "تيي",
                "عنيبوت", "عنيبة", "عنيبت"}) {
            core = bagsReplacePhrase(core, " " + tok + " ",
                    " ");
        }
        return (core.trim() + " " + phrase).trim()
                .replaceAll("\\s+", " ");
    }

    private static String tiesCleanTitle(String title) {
        return tiesStripSong(tiesStripPhoto(
                tiesStripCredit(title)));
    }

    /** שער תוצאות אחיד לכל המשפחות כולל עניבות
        (59.3). */
    static java.util.List<Song> tiesArabicOnly(
            java.util.List<Song> in, String arabicQuery,
            String rawQuery) {
        return familyArabicOnly(in, arabicQuery, rawQuery);
    }

    static int tiesAwareScore(Song s, String arabicQuery,
                                String rawQuery) {
        return familyAwareScore(s, arabicQuery, rawQuery);
    }

    /** הצעות אחידות לכל המשפחות כולל עניבות
        (59.3). */
    static java.util.List<String> tiesCleanSuggestions(
            java.util.List<String> raw, String query) {
        return familyCleanSuggestions(raw, query);
    }

    static boolean tiesPlaylistNoise(String title,
                                       String query) {
        return familyPlaylistNoise(title, query);
    }

    static boolean tiesPlaylistBelongs(String title,
            String uploader, String artistAr,
            String artistHe, boolean explicitTies) {
        return familyPlaylistBelongs(title, uploader,
                artistAr, artistHe, false, false, false,
                false, false, false, false, false, false,
                false, false, false, explicitTies,
                false, false, false);
    }


    // 59.4: ארנק/ארנקים על שם הזמר (נכס מסחרי, אח של
    // עניבות/חגורות/גרביים/כפפות/צעיפים/מעילים/מכנסיים/
    // שמלות/חולצות/כובעים/שעונים/תיקים/נעליים) אינם
    // ביצוע שיר, בכל כתב ובכל משטח שעובר ב־Net: שער
    // תוצאות (כולל חלקיות ו"הצג עוד"), הצעות, אלבומים
    // ודף־זמר — אחיד עם המשפחות הקודמות דרך פונקציות
    // family למטה, כדי שבקשה מפורשת למשפחה אחת לא תציל
    // את האחרות, ובקשה לשתי משפחות שומרת את שתיהן.
    // בקשה מפורשת בכל כתב נשמרת בין־כתבית, בלי להציל
    // רעש אחר ולהפך; קרדיט־עיצוב בשיר אמיתי (تصميم
    // المحافظ/wallets design/עיצוב ארנקים) עובר.
    // זהירות חפיפת תיקים: محفظة مدرسية/محافظ المدرسة
    // הם ילקוט/תיק בית־ספר בדיאלקטים, ולכן שייכים
    // למשפחת התיקים (bagsBaseHit) ולא לארנקים — בקשת
    // תיקים מפורשת שומרת אותם, בקשת ארנקים לא, ולהפך
    // محفظة/محافظ חשופות הן ארנק ואינן ניצלות מבקשת
    // תיקים; purse נשאר בתיקים כמקודם. מילה־בשיר:
    // محافظة/محافظات (מחוז), محافظون/محافظين (מושלים)
    // וחافظ/حفظ אינם ארנקים ואינם בקשת ארנקים. ארנקים
    // אינם גרסה קצרה. גבול כן: short wallet/محفظة
    // قصيرة כמוצר עדיין מסומנים כסמן־קצר ב־Logic —
    // חריג־המוצר שם שייך ל־Logic ולא נגעתי בו בסבב
    // זה; בשער כאן הם נדחים כרעש־ארנקים בלי בקשה
    // מפורשת בכל מקרה. וגם بوك (ארנק במצרית) לא נסגר
    // — הוא גם תעתיק book ומילה בשיר.
    private static final String[][] WALLETS_CREDIT = {
        {"تصميم المحافظ", "محافظ"},
        {"تصميم محافظ", "محافظ"},
        {"تصميم المحفظة", "محفظة"},
        {"تصميم محفظة", "محفظة"},
        {"تصميم الجزادين", "جزادين"},
        {"تصميم جزادين", "جزادين"},
        {"تصميم الجزدان", "جزدان"},
        {"تصميم جزدان", "جزدان"},
        {"wallets design", "wallets"},
        {"wallet design", "wallet"},
        {"עיצוב הארנקים", "הארנקים"},
        {"עיצוב ארנקים", "ארנקים"},
        {"עיצוב הארנק", "הארנק"},
        {"עיצוב ארנק", "ארנק"},
        {"עיצוב ארנקי", "ארנקי"}};
    private static final String[][] WALLETS_PHOTO = {
        {"صورة المحافظ", "المحافظ"},
        {"صور المحافظ", "المحافظ"},
        {"صورة محافظ", "محافظ"},
        {"صور محافظ", "محافظ"},
        {"صورة المحفظة", "المحفظة"},
        {"صور المحفظة", "المحفظة"},
        {"صورة محفظة", "محفظة"},
        {"صور محفظة", "محفظة"},
        {"صورة جزادين", "جزادين"},
        {"صور جزادين", "جزادين"},
        {"صورة جزدان", "جزدان"},
        {"صور جزدان", "جزدان"},
        {"wallets photos", "wallets"},
        {"wallets photo", "wallets"},
        {"wallets pictures", "wallets"},
        {"wallets picture", "wallets"},
        {"wallet photos", "wallet"},
        {"wallet photo", "wallet"},
        {"wallet pictures", "wallet"},
        {"wallet picture", "wallet"},
        {"תמונות הארנקים", "הארנקים"},
        {"תמונת הארנקים", "הארנקים"},
        {"תמונות ארנקים", "ארנקים"},
        {"תמונת ארנקים", "ארנקים"},
        {"תמונות הארנק", "הארנק"},
        {"תמונת הארנק", "הארנק"},
        {"תמונות ארנק", "ארנק"},
        {"תמונת ארנק", "ארנק"},
        {"תמונת ארנקי", "ארנקי"}};
    // ילקוט, לא ארנק: שייך למשפחת התיקים (ראה למעלה)
    private static final String[] WALLETS_SCHOOL = {
        "محافظ المدرسية", "محفظة المدرسية",
        "محافظ مدرسية", "محفظة مدرسية",
        "محافظ المدرسة", "محفظة المدرسة",
        "محافظ مدرسة", "محفظة مدرسة"};
    // מילה־בשיר, לא ארנק: מחוז/מושלים (محافظ לבדו,
    // בלי ة/ات/ون/ين, הוא הצורה המסחרית של ארנקים)
    private static final String[] WALLETS_PROVINCE = {
        "محافظات", "محافظة", "محافظون", "محافظين"};

    /** כותרת בלי קרדיט־עיצוב־ארנקים: הקרדיט אינו רעש,
        אבל רעש אחר באותה כותרת נשאר ונבדק כרגיל. */
    static String walletsStripCredit(String title) {
        String out = title == null ? "" : title;
        for (String[] p : WALLETS_CREDIT) {
            out = bagsReplacePhrase(out, p[0], " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** صورة محفظة/wallet photo/תמונת ארנק כצירוף
        אחד: מילה־תמונה צמודה לארנק אינה בקשת
        תמונות־בלבד. */
    static String walletsStripPhoto(String title) {
        String out = title == null ? "" : title;
        for (String[] p : WALLETS_PHOTO) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** בלי צירוף־הילקוט: محفظة مدرسية לבדה אינה
        ארנקים ואינה בקשת ארנקים (היא תיקים). */
    static String walletsStripSchool(String title) {
        String out = title == null ? "" : title;
        for (String p : WALLETS_SCHOOL) {
            out = bagsReplacePhrase(out, p, " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** בלי محافظة/محافظات/محافظون: מחוז/מושלים לבדם
        אינם ארנקים מסחריים ואינם בקשת ארנקים. */
    static String walletsStripProvince(String title) {
        String out = title == null ? "" : title;
        for (String p : WALLETS_PROVINCE) {
            out = bagsReplacePhrase(out, p, " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    private static boolean walletsBaseHit(String text) {
        if (text == null || text.trim().isEmpty()) {
            return false;
        }
        String clean = walletsStripProvince(
                walletsStripSchool(text));
        // ערבית כולל תחיליות מחוברות וסמיכות דרך
        // noiseWordHit (بمحفظة/والمحفظة/للمحافظ/محفظة
        // فيروز/محفظة جلد); جزدان/جزادين לבנטיני.
        // محفظة مدرسية ו־محافظة הוסרו למעלה.
        for (String form : new String[]{"محفظة",
                "محافظ", "جزدان", "جزادين"}) {
            if (Logic.noiseWordHit(clean, form)) {
                return true;
            }
        }
        // לטינית בטוקן שלם בלבד: walletless אינו
        // wallet, ו־purse נשאר בתיקים.
        if (hatLatinHit(clean, "wallet", "wallets")) {
            return true;
        }
        // עברית כולל תחיליות מחוברות וסמיכות
        // (בארנקים/הארנקים/ובהארנקים/ארנקי עור);
        // ם מנורמלת ל־מ במפתח העברי.
        String he = " " + Logic.normalizeHebrewKey(clean)
                + " ";
        for (String base : new String[]{"ארנקימ",
                "ארנקי", "ארנק"}) {
            for (String pre : new String[]{"", "ב", "ל",
                    "ה", "ו", "וב", "ול", "וה", "מ", "מה",
                    "ש", "בה", "לה", "שה", "ובה", "ולה"}) {
                if (he.contains(" " + pre + base + " ")) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean walletsFakeHit(String query) {
        if (query == null) return false;
        // הצורה שהמרת־השאילתה הישנה יצרה (والليتس/
        // والليت/ارنقيم/ارنقي/ارنق ותחיליותיהן) כש־Net
        // מקבל רק שאילתה מומרת (הצעות): מזוהה כבקשה,
        // לא מוצגת כערבית. محافظة/محفظة مدرسية אינן
        // כאן כי הן ערבית אמיתית של מחוז/ילקוט.
        String clean = walletsStripProvince(
                walletsStripSchool(query));
        for (String fake : new String[]{"والليتس",
                "والليت"}) {
            if (Logic.noiseWordHit(clean, fake)) {
                return true;
            }
        }
        for (String base : new String[]{"ارنقيم",
                "ارنقي", "ارنق"}) {
            for (String pre : new String[]{"وب", "ول",
                    "وه", "وبه", "وله", "ب", "ه", "ل",
                    "و", "م", "مه", "ش", "به", "له",
                    "شه", ""}) {
                if (Logic.noiseWordHit(clean, pre + base)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** כותרת ארנקים (קרדיט־עיצוב, ילקוט או מחוז
        לבדם אינם כותרת כזו). */
    static boolean walletsTitleHit(String title) {
        return walletsBaseHit(walletsStripCredit(title));
    }

    /** בקשת ארנקים מפורשת בכל כתב, כולל צורת صورة X
        וקרדיט־עיצוב וצורה מזויפת מהמרה ישנה; ילקוט
        (محفظة مدرسية) ומחוז (محافظة) לבדם אינם בקשה. */
    static boolean walletsExplicitQuery(String query) {
        if (query == null) return false;
        return walletsBaseHit(query)
                || walletsFakeHit(query);
    }

    static boolean walletsNoiseHit(String title,
                                   String query) {
        return walletsTitleHit(title)
                && !walletsExplicitQuery(query);
    }

    /** שאילתה לבדיקות Logic: צירוף תמונת־/עיצוב־
        ארנקים הופך לבקשת ארנקים בלבד, כדי שלא יציל
        כותרת תמונות־בלבד/עיצוב־בלבד; כל צורת ארנקים
        בכל כתב הופכת לצורה קנונית אחת (محافظ) כדי
        שכותרת בכתב אחר תתאים לבקשה מפורשת
        בין־כתבית, וצורה מזויפת הופכת לערבית אמיתית.
        ילקוט הופך לצורת־התיקים הקנונית (حقائب) ולא
        לארנקים, ומחוז לא נפגע כבקשה. */
    static String walletsSanitizeQuery(String query) {
        String out = query == null ? "" : query;
        for (String p : WALLETS_SCHOOL) {
            out = bagsReplacePhrase(out, p, "حقائب");
        }
        out = walletsStripPhoto(out);
        for (String[] p : WALLETS_CREDIT) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        for (String form : new String[]{"wallets",
                "wallet"}) {
            out = bagsReplaceToken(out, form, "محافظ");
        }
        // עברית: תחיליות מחוברות קודם, ואז טוקן שלם
        for (String base : new String[]{"ארנקים",
                "ארנקי", "ארנק"}) {
            for (String pre : new String[]{"ובה", "ולה",
                    "וב", "ול", "וה", "בה", "לה", "שה",
                    "ב", "ל", "ה", "ו", "מ", "מה", "ש",
                    ""}) {
                out = bagsReplaceToken(out, pre + base,
                        "محافظ");
            }
        }
        // ערבית אמיתית, תחיליות מחוברות קודם; محافظة
        // לא נפגעת כי גבול־האות אחרי محافظ חוסם אותה.
        for (String base : new String[]{"محافظ",
                "محفظة", "جزادين", "جزدان"}) {
            for (String pre : new String[]{"وال", "بال",
                    "لل", "ول", "وب", "وبال", "ولل",
                    "ال", "و", "ب", "ل", ""}) {
                out = bagsReplacePhrase(out, pre + base,
                        "محافظ");
            }
        }
        // צורה מזויפת מהמרה ישנה, טוקן שלם בלבד
        for (String fake : new String[]{"والليتس",
                "والليت"}) {
            out = bagsReplaceToken(out, fake, "محافظ");
        }
        for (String base : new String[]{"ارنقيم",
                "ارنقي", "ارنق"}) {
            for (String pre : new String[]{"وبه", "وله",
                    "وب", "ول", "وه", "به", "له", "شه",
                    "ب", "ه", "ل", "و", "م", "مه", "ش",
                    ""}) {
                out = bagsReplaceToken(out, pre + base,
                        "محافظ");
            }
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** כוונת חיפוש בערבית אמיתית, בלי תעתיק מזויף:
        wallet/ארנק→محفظة, wallets/ארנקים→محافظ,
        wallet photo/תמונת ארנק→صورة محفظة,
        wallets photo/תמונות ארנקים→صورة محافظ,
        wallet design/עיצוב ארנק→تصميم المحفظة,
        wallets design/עיצוב ארנקים→تصميم المحافظ.
        שם הזמר מההמרה הקיימת נשמר; רק צורת הארנקים
        מוחלפת. ילקוט/מחוז לבדם אינם כוונת ארנקים. */
    static String walletsQueryToArabic(String rawQuery,
                                       String arabicQuery) {
        String ar = arabicQuery == null ? "" : arabicQuery;
        String raw = rawQuery == null ? "" : rawQuery;
        if (!walletsExplicitQuery(raw)
                && !walletsExplicitQuery(ar)) {
            return ar;
        }
        String all = raw + " " + ar;
        String low = all.toLowerCase();
        boolean plural = hatLatinHit(all, "wallets")
                || Logic.noiseWordHit(
                        walletsStripProvince(
                                walletsStripSchool(all)),
                        "محافظ")
                || Logic.noiseWordHit(all, "جزادين")
                || all.contains("والليتس")
                || all.contains("ارنقيم")
                || all.contains("ארנקים")
                || all.contains("ארנקי");
        boolean design = low.contains("design")
                || all.contains("تصميم")
                || all.contains("עיצוב");
        boolean photo = !design
                && (Logic.noiseWordHit(all, "صورة")
                    || Logic.noiseWordHit(all, "صور")
                    || Logic.noiseWordHit(all, "photo")
                    || Logic.noiseWordHit(all, "photos")
                    || Logic.noiseWordHit(all, "picture")
                    || Logic.noiseWordHit(all, "pictures")
                    || all.contains("תמונת")
                    || all.contains("תמונות"));
        String base = plural ? "محافظ" : "محفظة";
        String definite = plural ? "المحافظ"
                : "المحفظة";
        String phrase = design
                ? "تصميم " + definite
                : photo ? "صورة " + base : base;
        // ליבת השאילתה בלי כל צורות הארנקים/תמונה/
        // עיצוב, ואז הצירוף האמיתי אחד — בלי כפילות
        // ובלי מזויף. حقائب של ילקוט/תיקים נשארת בליבה.
        String core = " " + walletsSanitizeQuery(ar)
                + " ";
        for (String tok : new String[]{"محافظ",
                "محفظة", "جزادين", "جزدان",
                "wallets", "wallet",
                "ארנקים", "הארנקים", "בארנקים",
                "ארנקי", "ארנק", "הארנק", "בארנק",
                "صورة", "صور", "تصميم",
                "photo", "photos", "picture", "pictures",
                "design", "תמונת", "תמונות", "עיצוב",
                "والليتس", "والليت",
                "ارنقيم", "ارنقي", "ارنق"}) {
            // טוקן שלם, לא צירוף מרופד: צירוף מרופד
            // נחסם בגבול־האות של הטוקן הבא ומשאיר
            // محافظ כפולה לפני صورة/تصميم/משפחה אחרת.
            core = bagsReplaceToken(core, tok, " ");
        }
        return (core.trim() + " " + phrase).trim()
                .replaceAll("\\s+", " ");
    }

    private static String walletsCleanTitle(String title) {
        return walletsStripPhoto(
                walletsStripCredit(title));
    }

    /** שער תוצאות אחיד לכל המשפחות כולל ארנקים
        (59.4). */
    static java.util.List<Song> walletsArabicOnly(
            java.util.List<Song> in, String arabicQuery,
            String rawQuery) {
        return familyArabicOnly(in, arabicQuery, rawQuery);
    }

    static int walletsAwareScore(Song s,
            String arabicQuery, String rawQuery) {
        return familyAwareScore(s, arabicQuery, rawQuery);
    }

    /** הצעות אחידות לכל המשפחות כולל ארנקים
        (59.4). */
    static java.util.List<String> walletsCleanSuggestions(
            java.util.List<String> raw, String query) {
        return familyCleanSuggestions(raw, query);
    }

    static boolean walletsPlaylistNoise(String title,
                                        String query) {
        return familyPlaylistNoise(title, query);
    }

    static boolean walletsPlaylistBelongs(String title,
            String uploader, String artistAr,
            String artistHe, boolean explicitWallets) {
        return familyPlaylistBelongs(title, uploader,
                artistAr, artistHe, false, false, false,
                false, false, false, false, false, false,
                false, false, false, false,
                explicitWallets, false, false);
    }


    // 59.5: עגילים/שרשראות/צמידים/טבעות על שם הזמר
    // (תכשיטים־חלקים, נכס מסחרי, אח של ארנקים/עניבות/
    // חגורות/גרביים/כפפות/צעיפים/מעילים/מכנסיים/שמלות/
    // חולצות/כובעים/שעונים/תיקים/נעליים) אינם ביצוע
    // שיר, בכל כתב ובכל משטח שעובר ב־Net: שער תוצאות
    // (כולל חלקיות ו"הצג עוד"), הצעות, אלבומים ודף־זמר
    // — אחיד עם המשפחות הקודמות דרך פונקציות family
    // למטה, כדי שבקשה מפורשת למשפחה אחת לא תציל את
    // האחרות, ובקשה לשתי משפחות שומרת את שתיהן. בקשה
    // מפורשת בכל כתב נשמרת בין־כתבית, בלי להציל רעש אחר
    // ולהפך; קרדיט־עיצוב בשיר אמיתי (تصميم الأقراط/
    // earrings design/עיצוב עגילים) עובר. זהירות
    // מילה־בשיר: خاتم الأنبياء/خاتمة (סיום), ring
    // כפעמון/צלצול (ring the bell/ring of fire/lord of
    // the rings) ושרשרת־אירועים/מזון אינם תכשיט ואינם
    // בקשת תכשיטים; قرط/سوار/قلادة חשופים הם הצורה
    // המסחרית, וגם خاتم/טבעת/ring חשופים מחוץ לצירופי־
    // השיר המוכרים. תכשיטים־חלקים אינם גרסה קצרה.
    // גבולות כנים: short necklace/שרשרת קצרה/قلادة
    // قصيرة כמוצר עדיין מסומנים כסמן־קצר ב־Logic (כמו
    // short wallet ב־59.4) — בשער כאן הם נדחים כרעש־
    // תכשיטים בלי בקשה מפורשת בכל מקרה; طبعت המזויפת
    // (טבעת בהמרה ישנה) היא גם מילה ערבית אמיתית
    // ("הדפסתי"), ולכן שאילתת طبعت בערבית תקרא כבקשת
    // טבעת במסלול ההצעות־המומרות בלבד; קרדיט־עיצוב
    // לא־צמוד (design earrings) לא נסגר בסבב זה.
    // חולייה/سلسلة/chain ו־مجوهرات/תכשיטים נסגרו
    // ב־59.6 כמשפחה נפרדת למטה, בלי הצלה הדדית עם
    // חלקי־התכשיטים כאן.
    private static final String[][] JEWELRY_CREDIT = {
        {"تصميم الأقراط", "أقراط"}, {"تصميم أقراط", "أقراط"},
        {"تصميم القرط", "قرط"}, {"تصميم قرط", "قرط"},
        {"earrings design", "earrings"}, {"earring design", "earring"},
        {"עיצוב העגילים", "העגילים"}, {"עיצוב עגילים", "עגילים"},
        {"עיצוב העגיל", "העגיל"}, {"עיצוב עגיל", "עגיל"},
        {"עיצוב עגילי", "עגילי"}, {"تصميم القلائد", "قلائد"},
        {"تصميم قلائد", "قلائد"}, {"تصميم القلادة", "قلادة"},
        {"تصميم قلادة", "قلادة"}, {"necklaces design", "necklaces"},
        {"necklace design", "necklace"}, {"עיצוב השרשראות", "השרשראות"},
        {"עיצוב שרשראות", "שרשראות"}, {"עיצוב השרשרת", "השרשרת"},
        {"עיצוב שרשרת", "שרשרת"}, {"تصميم الأساور", "أساور"},
        {"تصميم أساور", "أساور"}, {"تصميم السوار", "سوار"},
        {"تصميم سوار", "سوار"}, {"bracelets design", "bracelets"},
        {"bracelet design", "bracelet"}, {"עיצוב הצמידים", "הצמידים"},
        {"עיצוב צמידים", "צמידים"}, {"עיצוב הצמיד", "הצמיד"},
        {"עיצוב צמיד", "צמיד"}, {"עיצוב צמידי", "צמידי"},
        {"تصميم الخواتم", "خواتم"}, {"تصميم خواتم", "خواتم"},
        {"تصميم الخاتم", "خاتم"}, {"تصميم خاتم", "خاتم"},
        {"rings design", "rings"}, {"ring design", "ring"},
        {"עיצוב הטבעות", "הטבעות"}, {"עיצוב טבעות", "טבעות"},
        {"עיצוב הטבעת", "הטבעת"}, {"עיצוב טבעת", "טבעת"}};
    private static final String[][] JEWELRY_PHOTO = {
        {"صورة الأقراط", "الأقراط"}, {"صور الأقراط", "الأقراط"},
        {"صورة أقراط", "أقراط"}, {"صور أقراط", "أقراط"},
        {"صورة القرط", "القرط"}, {"صور القرط", "القرط"},
        {"صورة قرط", "قرط"}, {"صور قرط", "قرط"},
        {"earrings photos", "earrings"}, {"earrings photo", "earrings"},
        {"earrings pictures", "earrings"}, {"earrings picture", "earrings"},
        {"earring photos", "earring"}, {"earring photo", "earring"},
        {"earring pictures", "earring"}, {"earring picture", "earring"},
        {"תמונות העגילים", "העגילים"}, {"תמונת העגילים", "העגילים"},
        {"תמונות עגילים", "עגילים"}, {"תמונת עגילים", "עגילים"},
        {"תמונות העגיל", "העגיל"}, {"תמונת העגיל", "העגיל"},
        {"תמונות עגיל", "עגיל"}, {"תמונת עגיל", "עגיל"},
        {"תמונת עגילי", "עגילי"}, {"صورة القلائد", "القلائد"},
        {"صور القلائد", "القلائد"}, {"صورة قلائد", "قلائد"},
        {"صور قلائد", "قلائد"}, {"صورة القلادة", "القلادة"},
        {"صور القلادة", "القلادة"}, {"صورة قلادة", "قلادة"},
        {"صور قلادة", "قلادة"}, {"necklaces photos", "necklaces"},
        {"necklaces photo", "necklaces"}, {"necklaces pictures", "necklaces"},
        {"necklaces picture", "necklaces"}, {"necklace photos", "necklace"},
        {"necklace photo", "necklace"}, {"necklace pictures", "necklace"},
        {"necklace picture", "necklace"}, {"תמונות השרשראות", "השרשראות"},
        {"תמונת השרשראות", "השרשראות"}, {"תמונות שרשראות", "שרשראות"},
        {"תמונת שרשראות", "שרשראות"}, {"תמונות השרשרת", "השרשרת"},
        {"תמונת השרשרת", "השרשרת"}, {"תמונות שרשרת", "שרשרת"},
        {"תמונת שרשרת", "שרשרת"}, {"صورة الأساور", "الأساور"},
        {"صور الأساور", "الأساور"}, {"صورة أساور", "أساور"},
        {"صور أساور", "أساور"}, {"صورة السوار", "السوار"},
        {"صور السوار", "السوار"}, {"صورة سوار", "سوار"},
        {"صور سوار", "سوار"}, {"bracelets photos", "bracelets"},
        {"bracelets photo", "bracelets"}, {"bracelets pictures", "bracelets"},
        {"bracelets picture", "bracelets"}, {"bracelet photos", "bracelet"},
        {"bracelet photo", "bracelet"}, {"bracelet pictures", "bracelet"},
        {"bracelet picture", "bracelet"}, {"תמונות הצמידים", "הצמידים"},
        {"תמונת הצמידים", "הצמידים"}, {"תמונות צמידים", "צמידים"},
        {"תמונת צמידים", "צמידים"}, {"תמונות הצמיד", "הצמיד"},
        {"תמונת הצמיד", "הצמיד"}, {"תמונות צמיד", "צמיד"},
        {"תמונת צמיד", "צמיד"}, {"תמונת צמידי", "צמידי"},
        {"صورة الخواتم", "الخواتم"}, {"صور الخواتم", "الخواتم"},
        {"صورة خواتم", "خواتم"}, {"صور خواتم", "خواتم"},
        {"صورة الخاتم", "الخاتم"}, {"صور الخاتم", "الخاتم"},
        {"صورة خاتم", "خاتم"}, {"صور خاتم", "خاتم"},
        {"rings photos", "rings"}, {"rings photo", "rings"},
        {"rings pictures", "rings"}, {"rings picture", "rings"},
        {"ring photos", "ring"}, {"ring photo", "ring"},
        {"ring pictures", "ring"}, {"ring picture", "ring"},
        {"תמונות הטבעות", "הטבעות"}, {"תמונת הטבעות", "הטבעות"},
        {"תמונות טבעות", "טבעות"}, {"תמונת טבעות", "טבעות"},
        {"תמונות הטבעת", "הטבעת"}, {"תמונת הטבעת", "הטבעת"},
        {"תמונות טבעת", "טבעת"}, {"תמונת טבעת", "טבעת"}};
    // צירוף־שיר, לא תכשיט: خاتم الأنبياء/خاتمة, ring
    // כפעמון/צלצול, שרשרת־אירועים/מזון, וצורותיהם
    // המומרות (رينج جرس/شرشرت إيروعيم) בשאילתה מומרת
    // בלבד. ring tone לא כאן: הוא רעש־טלפון, לא שיר.
    private static final String[] JEWELRY_SONG = {
        "خاتم الأنبياء", "خاتم الانبياء",
        "خاتم النبيين", "خاتم الرسل",
        "خاتمات", "خاتمة", "خاتمه",
        "lord of the rings", "ring of fire",
        "rings a bell", "ring a bell", "ring the bell",
        "ring my bell", "ring the alarm",
        "ring the phone", "let it ring", "ring out",
        "ring in the", "ring me", "ring you", "ring him",
        "ring her", "ring us", "ring them", "ring up",
        "ring ring",
        "שרשרת האירועים", "שרשרת אירועים",
        "שרשרת המזון", "שרשרת מזון",
        "שרשרת הדורות", "שרשרת דורות",
        "שרשרת ההרים", "שרשרת הרים",
        "שרשרת התגובות", "שרשרת תגובות",
        "שרשרת התגובה", "שרשרת תגובה",
        // 59.6: חוליה בשרשרת היא צירוף־שיר של
        // سلسلة, לא שרשרת־תכשיט
        "חוליות בשרשרת", "חולייה בשרשרת",
        "חוליה בשרשרת",
        "رينجس جرس", "رينج جرس", "رينج مي جرس",
        "رينج مي", "ليت يت رينج", "رينج من فيري",
        "لورد من رينجس",
        "شرشرت إيروعيم", "شرشرت ايروعيم",
        "شرشرت مزون", "حوليه بشرشرت"};

    /** כותרת בלי קרדיט־עיצוב־תכשיטים: הקרדיט אינו רעש,
        אבל רעש אחר באותה כותרת נשאר ונבדק כרגיל. */
    static String jewelryStripCredit(String title) {
        String out = title == null ? "" : title;
        for (String[] p : JEWELRY_CREDIT) {
            out = bagsReplacePhrase(out, p[0], " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** صورة أقراط/earrings photo/תמונת עגילים כצירוף
        אחד: מילה־תמונה צמודה לתכשיט אינה בקשת
        תמונות־בלבד. */
    static String jewelryStripPhoto(String title) {
        String out = title == null ? "" : title;
        for (String[] p : JEWELRY_PHOTO) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** בלי צירוף־השיר: خاتم الأنبياء/ring the bell/
        שרשרת אירועים לבדם אינם תכשיטים מסחריים ואינם
        בקשת תכשיטים. */
    static String jewelryStripSong(String title) {
        String out = title == null ? "" : title;
        for (String p : JEWELRY_SONG) {
            out = bagsReplacePhrase(out, p, " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    private static boolean jewelryBaseHit(String text) {
        if (text == null || text.trim().isEmpty()) {
            return false;
        }
        // key ring הוא מחזיק מפתחות, לא טבעת:
        // הצירוף מוסר כאן כדי שבקשת מפתח לא
        // תהיה בקשת טבעת ולהפך
        String clean = keysStripHolder(
                jewelryStripSong(text));
        // ערבית כולל תחיליות מחוברות וסמיכות דרך
        // noiseWordHit (بأقراط/والأقراط/للقلائد/أقراط
        // فيروز/قلادة ذهب/بسوار/والخاتم); خاتم الأنبياء
        // ו־خاتمة הוסרו למעלה, قرطبة/قرطاس אינם قرط.
        for (String form : new String[]{"أقراط",
                "قرط", "قلائد", "قلادة", "أساور", "سوار",
                "خواتم", "خاتم"}) {
            if (Logic.noiseWordHit(clean, form)) {
                return true;
            }
        }
        // לטינית בטוקן שלם בלבד: earrings/ringing/
        // string אינם ring, אחרי הסרת ring כפעמון.
        if (hatLatinHit(clean, "earrings", "earring",
                "necklaces", "necklace", "bracelets",
                "bracelet", "rings", "ring")) {
            return true;
        }
        // עברית כולל תחיליות מחוברות וסמיכות
        // (בעגילים/העגילים/ובהעגילים/עגילי זהב/בשרשרת/
        // השרשראות/בצמידים/צמידי זהב/בטבעת/הטבעות);
        // ם מנורמלת ל־מ במפתח העברי, ושרשרת אירועים
        // הוסרה למעלה.
        String he = " " + Logic.normalizeHebrewKey(clean)
                + " ";
        for (String base : new String[]{"עגילימ",
                "עגילי", "עגיל", "שרשראות", "שרשרת",
                "צמידימ", "צמידי", "צמיד", "טבעות",
                "טבעת"}) {
            for (String pre : new String[]{"", "ב", "ל",
                    "ה", "ו", "וב", "ול", "וה", "מ", "מה",
                    "ש", "בה", "לה", "שה", "ובה", "ולה"}) {
                if (he.contains(" " + pre + base + " ")) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean jewelryFakeHit(String query) {
        if (query == null) return false;
        // הצורה שהמרת־השאילתה הישנה יצרה (ياررينجس/
        // نيككلاكي/براكيليت/رينج/عجيليم/شرشرت/صميد/
        // طبعت ותחיליותיהן) כש־Net מקבל רק שאילתה
        // מומרת (הצעות): מזוהה כבקשה, לא מוצגת כערבית.
        // رينج جرس/شرشرت إيروعيم של שיר הוסרו למעלה
        // ואינם בקשה.
        String clean = keysStripHolder(
                jewelryStripSong(query));
        for (String fake : new String[]{"ياررينجس",
                "ياررينج", "نيككلاكيس", "نيككلاكي",
                "براكيليتس", "براكيليت", "رينجس",
                "رينج"}) {
            if (Logic.noiseWordHit(clean, fake)) {
                return true;
            }
        }
        for (String base : new String[]{"عجيليم",
                "عجيلي", "عجيل", "شرشراوت", "شرشرت",
                "صميديم", "صميدي", "صميد", "طبعوت",
                "طبعت"}) {
            for (String pre : new String[]{"وب", "ول",
                    "وه", "وبه", "وله", "ب", "ه", "ل",
                    "و", "م", "مه", "ش", "به", "له",
                    "شه", ""}) {
                if (Logic.noiseWordHit(clean, pre + base)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** כותרת תכשיטים־חלקים (קרדיט־עיצוב או צירוף־שיר
        לבדם אינם כותרת כזו). */
    static boolean jewelryTitleHit(String title) {
        return jewelryBaseHit(jewelryStripCredit(title));
    }

    /** בקשת תכשיטים־חלקים מפורשת בכל כתב, כולל צורת
        صورة X וקרדיט־עיצוב וצורה מזויפת מהמרה ישנה;
        خاتم الأنبياء/ring the bell/שרשרת אירועים לבדם
        אינם בקשה. */
    static boolean jewelryExplicitQuery(String query) {
        if (query == null) return false;
        return jewelryBaseHit(query)
                || jewelryFakeHit(query);
    }

    /** שאילתה גולמית שהיא רק צירוף־שיר (خاتم
        الأنبياء/ring the bell/שרשרת אירועים): ההמרה
        שלה אינה בקשת תכשיט מסחרי ולא מצילה כותרת
        תכשיטים. */
    private static boolean jewelrySongOnlyQuery(
            String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return false;
        }
        if (jewelryExplicitQuery(
                jewelryStripSong(raw))) {
            return false;
        }
        return jewelryBaseHit(raw)
                || jewelryFakeHit(raw);
    }

    static boolean jewelryNoiseHit(String title,
                                     String query) {
        return jewelryTitleHit(title)
                && !(jewelryExplicitQuery(query)
                    && !jewelrySongOnlyQuery(query));
    }

    /** שאילתה לבדיקות Logic: צירוף תמונת־/עיצוב־
        תכשיטים הופך לבקשת תכשיטים בלבד, כדי שלא יציל
        כותרת תמונות־בלבד/עיצוב־בלבד; כל צורת תכשיטים־
        חלקים בכל כתב הופכת לצורה קנונית אחת (أقراط)
        כדי שכותרת בכתב אחר ובחלק אחר תתאים לבקשה
        מפורשת בין־כתבית, וצורה מזויפת הופכת לערבית
        אמיתית. צירוף־שיר לא נפגע כבקשה. */
    static String jewelrySanitizeQuery(String query) {
        String out = query == null ? "" : query;
        out = keysHolderToCanonical(out);
        out = jewelryStripSong(out);
        out = jewelryStripPhoto(out);
        for (String[] p : JEWELRY_CREDIT) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        for (String form : new String[]{"earrings",
                "earring", "necklaces", "necklace",
                "bracelets", "bracelet", "rings",
                "ring"}) {
            out = bagsReplaceToken(out, form, "أقراط");
        }
        // עברית: תחיליות מחוברות קודם, ואז טוקן שלם
        for (String base : new String[]{"עגילים",
                "עגילי", "עגיל", "שרשראות", "שרשרת",
                "צמידים", "צמידי", "צמיד", "טבעות",
                "טבעת"}) {
            for (String pre : new String[]{"ובה",
                    "ולה", "וב", "ול", "וה", "בה", "לה",
                    "שה", "ב", "ל", "ה", "ו", "מ", "מה",
                    "ש", ""}) {
                out = bagsReplaceToken(out, pre + base,
                        "أقراط");
            }
        }
        // ערבית אמיתית, תחיליות מחוברות קודם; خاتم
        // الأنبياء כבר הוסר כצירוף־שיר למעלה.
        for (String base : new String[]{"أقراط",
                "قرط", "قلائد", "قلادة", "أساور",
                "سوار", "خواتم", "خاتم"}) {
            for (String pre : new String[]{"وال",
                    "بال", "لل", "ول", "وب", "وبال",
                    "ولل", "ال", "و", "ب", "ل", ""}) {
                out = bagsReplacePhrase(out, pre + base,
                        "أقراط");
            }
        }
        // צורה מזויפת מהמרה ישנה, טוקן שלם בלבד
        for (String fake : new String[]{"ياررينجس",
                "ياررينج", "نيككلاكيس", "نيككلاكي",
                "براكيليتس", "براكيليت", "رينجس",
                "رينج"}) {
            out = bagsReplaceToken(out, fake, "أقراط");
        }
        for (String base : new String[]{"عجيليم",
                "عجيلي", "عجيل", "شرشراوت", "شرشرت",
                "صميديم", "صميدي", "صميد", "طبعوت",
                "طبعت"}) {
            for (String pre : new String[]{"وبه",
                    "وله", "وب", "ول", "وه", "به", "له",
                    "شه", "ب", "ه", "ل", "و", "م", "مه",
                    "ש", ""}) {
                out = bagsReplaceToken(out, pre + base,
                        "أقراط");
            }
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** כוונת חיפוש בערבית אמיתית, בלי תעתיק מזויף,
        לכל חלק בנפרד: earrings/עגילים→أقراط,
        earring/עגיל→قرط, necklace/שרשרת→قلادة,
        necklaces/שרשראות→قلائد, bracelet/צמיד→سوار,
        bracelets/צמידים→أساور, ring/טבעת→خاتم,
        rings/טבעות→خواتم, earrings photo/תמונת
        עגילים→صورة أقراط, earrings design/עיצוב
        עגילים→تصميم الأقراط. שם הזמר מההמרה הקיימת
        נשמר; רק צורות התכשיטים מוחלפות, ובקשה לשני
        חלקים שומרת את שניהם. צירוף־שיר לבדו אינו
        כוונת תכשיטים. */
    static String jewelryQueryToArabic(String rawQuery,
                                         String arabicQuery) {
        String ar = arabicQuery == null ? "" : arabicQuery;
        String raw = rawQuery == null ? "" : rawQuery;
        if (jewelrySongOnlyQuery(raw)) return ar;
        if (!jewelryExplicitQuery(raw)
                && !jewelryExplicitQuery(ar)) {
            return ar;
        }
        String all = keysHolderToCanonical(
                jewelryStripSong(raw + " " + ar));
        String low = all.toLowerCase();
        boolean design = false;
        for (String[] p : JEWELRY_CREDIT) {
            if (low.contains(p[0].toLowerCase())
                    || all.contains(p[0])) {
                design = true; break;
            }
        }
        boolean photo = false;
        if (!design) {
            for (String[] p : JEWELRY_PHOTO) {
                if (low.contains(p[0].toLowerCase())
                        || all.contains(p[0])) {
                    photo = true; break;
                }
            }
        }
        // [רבים, יחיד] לכל חלק, בסדר קבוע
        boolean[][] item = {
            {hatLatinHit(all, "earrings")
                || Logic.noiseWordHit(all, "أقراط")
                || Logic.noiseWordHit(all, "ياررينجس")
                || all.contains("עגילים")
                || all.contains("עגילי")
                || all.contains("عجيليم")
                || all.contains("عجيلي"),
             hatLatinHit(all, "earring")
                || Logic.noiseWordHit(all, "قرط")
                || Logic.noiseWordHit(all, "ياررينج")
                || all.contains("עגיל")
                || all.contains("عجيل")},
            {hatLatinHit(all, "necklaces")
                || Logic.noiseWordHit(all, "قلائد")
                || Logic.noiseWordHit(all, "نيككلاكيس")
                || all.contains("שרשראות")
                || all.contains("شرشراوت"),
             hatLatinHit(all, "necklace")
                || Logic.noiseWordHit(all, "قلادة")
                || Logic.noiseWordHit(all, "نيككلاكي")
                || all.contains("שרשרת")
                || all.contains("شرشرت")},
            {hatLatinHit(all, "bracelets")
                || Logic.noiseWordHit(all, "أساور")
                || Logic.noiseWordHit(all, "براكيليتس")
                || all.contains("צמידים")
                || all.contains("צמידי")
                || all.contains("صميديم")
                || all.contains("صميدي"),
             hatLatinHit(all, "bracelet")
                || Logic.noiseWordHit(all, "سوار")
                || Logic.noiseWordHit(all, "براكيليت")
                || all.contains("צמיד")
                || all.contains("صميد")},
            {hatLatinHit(all, "rings")
                || Logic.noiseWordHit(all, "خواتم")
                || Logic.noiseWordHit(all, "رينجس")
                || all.contains("טבעות")
                || all.contains("طبعوت"),
             hatLatinHit(all, "ring")
                || Logic.noiseWordHit(all, "خاتم")
                || Logic.noiseWordHit(all, "رينج")
                || all.contains("טבעת")
                || all.contains("طبعت")}};
        String[][] form = {
            {"أقراط", "قرط"}, {"قلائد", "قلادة"},
            {"أساور", "سوار"}, {"خواتم", "خاتم"}};
        String[][] definite = {
            {"الأقراط", "القرط"}, {"القلائد", "القلادة"},
            {"الأساور", "السوار"}, {"الخواتم", "الخاتم"}};
        StringBuilder phrase = new StringBuilder();
        for (int i = 0; i < item.length; i++) {
            if (!item[i][0] && !item[i][1]) continue;
            int n = item[i][0] ? 0 : 1;
            if (phrase.length() > 0) phrase.append(' ');
            phrase.append(design
                    ? "تصميم " + definite[i][n]
                    : photo ? "صورة " + form[i][n]
                    : form[i][n]);
        }
        if (phrase.length() == 0) return ar;
        // ליבת השאילתה בלי כל צורות התכשיטים, ואז
        // הצירופים האמיתיים — בלי כפילות ובלי מזויף.
        // صورة/تصميم מוסרות מהליבה רק כשצירוף־התמונה/
        // עיצוב שייך לתכשיטים, כדי לא למחוק صورة
        // محافظ של משפחה אחרת באותה שאילתה.
        String core = " " + jewelrySanitizeQuery(ar)
                + " ";
        for (String tok : new String[]{"أقراط", "قرط",
                "قلائد", "قلادة", "أساور", "سوار",
                "خواتم", "خاتم",
                "earrings", "earring", "necklaces",
                "necklace", "bracelets", "bracelet",
                "rings", "ring",
                "עגילים", "העגילים", "בעגילים", "עגילי",
                "עגיל", "העגיל", "שרשראות", "השרשראות",
                "שרשרת", "השרשרת", "צמידים", "הצמידים",
                "צמידי", "צמיד", "הצמיד", "טבעות",
                "הטבעות", "טבעת", "הטבעת",
                "ياررينجس", "ياررينج", "نيككلاكيس",
                "نيككلاكي", "براكيليتس", "براكيليت",
                "رينجس", "رينج",
                "عجيليم", "عجيلي", "عجيل", "شرشراوت",
                "شرشرت", "صميديم", "صميدي", "صميد",
                "طبعوت", "طبعت"}) {
            core = bagsReplaceToken(core, tok, " ");
        }
        if (photo || design) {
            for (String tok : new String[]{"صورة",
                    "صور", "تصميم", "photo", "photos",
                    "picture", "pictures", "design",
                    "תמונת", "תמונות", "עיצוב"}) {
                core = bagsReplaceToken(core, tok, " ");
            }
        }
        return (core.trim() + " " + phrase).trim()
                .replaceAll("\\s+", " ");
    }

    private static String jewelryCleanTitle(String title) {
        return jewelryStripSong(jewelryStripPhoto(
                jewelryStripCredit(title)));
    }

    /** שער תוצאות אחיד לכל המשפחות כולל תכשיטים־
        חלקים (59.5). */
    static java.util.List<Song> jewelryArabicOnly(
            java.util.List<Song> in, String arabicQuery,
            String rawQuery) {
        return familyArabicOnly(in, arabicQuery, rawQuery);
    }

    static int jewelryAwareScore(Song s,
            String arabicQuery, String rawQuery) {
        return familyAwareScore(s, arabicQuery, rawQuery);
    }

    /** הצעות אחידות לכל המשפחות כולל תכשיטים־חלקים
        (59.5). */
    static java.util.List<String> jewelryCleanSuggestions(
            java.util.List<String> raw, String query) {
        return familyCleanSuggestions(raw, query);
    }

    static boolean jewelryPlaylistNoise(String title,
                                          String query) {
        return familyPlaylistNoise(title, query);
    }

    static boolean jewelryPlaylistBelongs(String title,
            String uploader, String artistAr,
            String artistHe, boolean explicitJewelry) {
        return familyPlaylistBelongs(title, uploader,
                artistAr, artistHe, false, false, false,
                false, false, false, false, false, false,
                false, false, false, false, false,
                explicitJewelry, false);
    }

    // 59.6: חולייה/שרשרת־צוואר سلسلة/سلاسل/جنزير/
    // chain/chains וחולייה/חוליות, ותכשיטים בכלל
    // مجوهرات/jewelry/jewellery/תכשיטים/תכשיט, על שם
    // הזמר — משפחה אחת נפרדת (chainJewelry) מאח של
    // חלקי־התכשיטים של 59.5 (jewelry: עגילים/שרשראות/
    // צמידים/טבעות): בקשה לעגילים לא מצילה سلسلة/
    // مجوهرات ולהפך, ובקשה לשתי המשפחות שומרת את
    // שתיהן. שרשרת/قلادة עצמן נשארות ב־59.5 בלבד.
    // אחיד בשער/הצעות/אלבומים/דף־זמר בכל כתב דרך
    // פונקציות family למטה, בקשה מפורשת בכל כתב
    // נשמרת בין־כתבית וגם בין שני החלקים כאן
    // (chain↔jewelry), כוונות בלי ערבית מזויפת לכל
    // חלק בנפרד, קרדיט־עיצוב בשיר אמיתי עובר.
    // זהירות מילה־בשיר/צירוף לגיטימי: سلسلة غذائية/
    // جبال/أحداث/مطاعم/توريد/إسناد/الظهر, جنزير
    // الدراجة, food chain/chain reaction/chain of
    // events/supply chain/chain gang/break the
    // chain/chains of love, חוליה בשרשרת/החוליה
    // החלשה/חוליה חסרה/חוליות הגב אינם תכשיט ואינם
    // בקשת תכשיטים; سلسلة/chain/חולייה/مجوهرات/
    // jewelry/תכשיטים חשופים מחוץ לצירופים המוכרים
    // הם הצורה המסחרית. אינם גרסה קצרה.
    // גבולות כנים: short chain/חולייה קצרה/سلسلة
    // قصيرة כמוצר עדיין מסומנים כסמן־קצר ב־Logic
    // (כמו short necklace ב־59.5) — בשער כאן הם
    // נדחים כרעש בלי בקשה מפורשת בכל מקרה; حوليه
    // המזויפת (חוליה בהמרה ישנה) היא גם ערבית
    // אמיתית ("סביבו"), ולכן שאילתת حوليه בערבית
    // תקרא כבקשת חולייה במסלול ההצעות־המומרות בלבד;
    // حلي/مصوغات/جواهر ו־jewel/jewels (אבן־חן/מילה
    // בשיר) וקרדיט־עיצוב לא־צמוד (design chain)
    // לא נסגרו בסבב זה.
    private static final String[][] CHAINJEWELRY_CREDIT = {
        {"تصميم السلاسل", "سلاسل"}, {"تصميم سلاسل", "سلاسل"},
        {"تصميم السلسلة", "سلسلة"}, {"تصميم سلسلة", "سلسلة"},
        {"تصميم الجنازير", "جنازير"},
        {"تصميم جنازير", "جنازير"},
        {"تصميم الجنزير", "جنزير"}, {"تصميم جنزير", "جنزير"},
        {"chains design", "chains"}, {"chain design", "chain"},
        {"עיצוב החוליות", "החוליות"},
        {"עיצוב חוליות", "חוליות"},
        {"עיצוב החולייה", "החולייה"},
        {"עיצוב חולייה", "חולייה"},
        {"עיצוב החוליה", "החוליה"}, {"עיצוב חוליה", "חוליה"},
        {"تصميم المجوهرات", "المجوهرات"},
        {"تصميم مجوهرات", "مجوهرات"},
        {"jewelry design", "jewelry"},
        {"jewellery design", "jewellery"},
        {"jewelery design", "jewelery"},
        {"עיצוב התכשיטים", "התכשיטים"},
        {"עיצוב תכשיטים", "תכשיטים"},
        {"עיצוב התכשיט", "התכשיט"}, {"עיצוב תכשיט", "תכשיט"},
        {"עיצוב תכשיטי", "תכשיטי"}};
    private static final String[][] CHAINJEWELRY_PHOTO = {
        {"صورة السلاسل", "سلاسل"}, {"صور السلاسل", "سلاسل"},
        {"صورة سلاسل", "سلاسل"}, {"صور سلاسل", "سلاسل"},
        {"صورة السلسلة", "سلسلة"}, {"صور السلسلة", "سلسلة"},
        {"صورة سلسلة", "سلسلة"}, {"صور سلسلة", "سلسلة"},
        {"صورة الجنازير", "جنازير"}, {"صور الجنازير", "جنازير"},
        {"صورة جنازير", "جنازير"}, {"صور جنازير", "جنازير"},
        {"صورة الجنزير", "جنزير"}, {"صور الجنزير", "جنزير"},
        {"صورة جنزير", "جنزير"}, {"صور جنزير", "جنزير"},
        {"chains photos", "chains"}, {"chains photo", "chains"},
        {"chains pictures", "chains"},
        {"chains picture", "chains"},
        {"chain photos", "chain"}, {"chain photo", "chain"},
        {"chain pictures", "chain"}, {"chain picture", "chain"},
        {"תמונות החוליות", "החוליות"},
        {"תמונת החוליות", "החוליות"},
        {"תמונות חוליות", "חוליות"}, {"תמונת חוליות", "חוליות"},
        {"תמונות החולייה", "החולייה"},
        {"תמונת החולייה", "החולייה"},
        {"תמונות חולייה", "חולייה"}, {"תמונת חולייה", "חולייה"},
        {"תמונות החוליה", "החוליה"}, {"תמונת החוליה", "החוליה"},
        {"תמונות חוליה", "חוליה"}, {"תמונת חוליה", "חוליה"},
        {"صورة المجوهرات", "المجوهرات"},
        {"صور المجوهرات", "المجوهرات"},
        {"صورة مجوهرات", "مجوهرات"}, {"صور مجوهرات", "مجوهرات"},
        {"jewelry photos", "jewelry"},
        {"jewelry photo", "jewelry"},
        {"jewelry pictures", "jewelry"},
        {"jewelry picture", "jewelry"},
        {"jewellery photos", "jewellery"},
        {"jewellery photo", "jewellery"},
        {"jewellery pictures", "jewellery"},
        {"jewellery picture", "jewellery"},
        {"תמונות התכשיטים", "התכשיטים"},
        {"תמונת התכשיטים", "התכשיטים"},
        {"תמונות תכשיטים", "תכשיטים"},
        {"תמונת תכשיטים", "תכשיטים"},
        {"תמונות התכשיט", "התכשיט"}, {"תמונת התכשיט", "התכשיט"},
        {"תמונות תכשיט", "תכשיט"}, {"תמונת תכשיט", "תכשיט"}};
    // צירוף־שיר/לגיטימי, לא תכשיט: سلسلة غذائية/جبال/
    // أحداث/مطاعم/توريد/إسناد, food chain/chain
    // reaction, חוליה בשרשרת, וצורותיהם המומרות
    // (فود تشاين/حوليه بشرشرت) בשאילתה מומרת בלבד.
    private static final String[] CHAINJEWELRY_SONG = {
        "سلسلة غذائية", "السلسلة الغذائية", "سلسلة الغذاء",
        "سلسلة جبال", "سلسلة الجبال", "سلسلة أحداث",
        "سلسلة الأحداث", "سلسلة مطاعم", "سلسلة المطاعم",
        "سلسلة محلات", "سلسلة المحلات", "سلسلة متاجر",
        "سلسلة فنادق", "سلسلة الفنادق", "سلسلة توريد",
        "سلسلة التوريد", "سلسلة الإسناد", "سلسلة إسناد",
        "سلسلة النسب", "سلسلة نسب", "سلسلة الظهر",
        "سلسلة حلقات", "سلسلة تفاعلات", "سلاسل جبال",
        "سلاسل الجبال", "جنزير الدراجة", "جنزير دراجة",
        "food chains", "food chain", "chain reactions",
        "chain reaction", "chain of events",
        "chains of events", "chain of thought",
        "supply chains", "supply chain", "block chain",
        "mountain chains", "mountain chain",
        "chain stores", "chain store", "restaurant chain",
        "hotel chain", "daisy chain", "chain letter",
        "chain gang", "chain smoker", "chain smoking",
        "break the chains", "break the chain",
        "chains of love", "chain of love", "value chain",
        "cold chain", "timing chain", "bicycle chain",
        "bike chain",
        "חוליות בשרשרת", "חולייה בשרשרת", "חוליה בשרשרת",
        "החולייה החלשה", "החוליה החלשה", "חולייה חלשה",
        "חוליה חלשה", "החולייה החסרה", "החוליה החסרה",
        "חולייה חסרה", "חוליה חסרה", "חולייה מקשרת",
        "חוליה מקשרת", "חוליות הגב", "חוליית גב",
        "فود تشاين", "تشاين رد فعل", "تشاين من يفينتس",
        "سوببلي تشاين", "برياك تشاين", "تشاينس من حب",
        "تشاين جانج", "حوليه بشرشرت", "هحوليه هحلشة",
        "حوليه حسرة"};

    /** כותרת בלי קרדיט־עיצוב־סلسلة/مجوهرات: הקרדיט
        אינו רעש, אבל רעש אחר באותה כותרת נשאר. */
    static String chainJewelryStripCredit(String title) {
        String out = title == null ? "" : title;
        for (String[] p : CHAINJEWELRY_CREDIT) {
            out = bagsReplacePhrase(out, p[0], " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** صورة سلسلة/chain photo/תמונת תכשיטים כצירוף
        אחד: מילה־תמונה צמודה אינה בקשת תמונות־בלבד. */
    static String chainJewelryStripPhoto(String title) {
        String out = title == null ? "" : title;
        for (String[] p : CHAINJEWELRY_PHOTO) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** בלי צירוף־השיר: سلسلة غذائية/food chain/
        חוליה בשרשרת לבדם אינם תכשיט מסחרי ואינם
        בקשת תכשיטים. */
    static String chainJewelryStripSong(String title) {
        String out = title == null ? "" : title;
        for (String p : CHAINJEWELRY_SONG) {
            out = bagsReplacePhrase(out, p, " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    private static boolean chainJewelryBaseHit(String text) {
        if (text == null || text.trim().isEmpty()) {
            return false;
        }
        // سلسلة مفاتيح הוא מחזיק מפתחות, לא
        // חולייה: הצירוף מוסר כאן כדי שבקשת
        // מפתח לא תהיה בקשת חולייה ולהפך
        String clean = keysStripHolder(
                chainJewelryStripSong(text));
        // ערבית כולל תחיליות מחוברות וסמיכות דרך
        // noiseWordHit (بالسلسلة/والسلاسل/للمجوهرات/
        // سلسلة ذهب/مجوهرات فيروز/بجنزير); سلسلة غذائية
        // הוסרה למעלה, مسلسل אינו سلسلة.
        for (String form : new String[]{"سلسلة",
                "سلاسل", "جنزير", "جنازير", "مجوهرات"}) {
            if (Logic.noiseWordHit(clean, form)) {
                return true;
            }
        }
        // לטינית בטוקן שלם בלבד: unchained/blockchain/
        // jewel אינם chain/jewelry, אחרי הסרת
        // food chain/chain reaction.
        if (hatLatinHit(clean, "chains", "chain",
                "jewelry", "jewellery", "jewelery")) {
            return true;
        }
        // עברית כולל תחיליות מחוברות וסמיכות
        // (בחולייה/החוליות/חוליית זהב/בתכשיטים/
        // התכשיטים/תכשיטי זהב); ם מנורמלת ל־מ במפתח
        // העברי, וחוליה בשרשרת הוסרה למעלה.
        String he = " " + Logic.normalizeHebrewKey(clean)
                + " ";
        for (String base : new String[]{"חולייה",
                "חוליה", "חוליות", "חוליית", "תכשיטימ",
                "תכשיטי", "תכשיט"}) {
            for (String pre : new String[]{"", "ב", "ל",
                    "ה", "ו", "וב", "ול", "וה", "מ", "מה",
                    "ש", "בה", "לה", "שה", "ובה", "ולה"}) {
                if (he.contains(" " + pre + base + " ")) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean chainJewelryFakeHit(
            String query) {
        if (query == null) return false;
        // הצורה שהמרת־השאילתה הישנה יצרה (تشاين/
        // حولييه/חולייה→حوليه/حوليوت/تكشيط/جيويليري
        // ותחיליותיהן) כש־Net מקבל רק שאילתה מומרת
        // (הצעות): מזוהה כבקשה, לא מוצגת כערבית.
        // فود تشاين/حوليه بشرشرت של שיר הוסרו למעלה
        // ואינם בקשה.
        String clean = keysStripHolder(
                chainJewelryStripSong(query));
        for (String fake : new String[]{"تشاينس",
                "تشاين", "جيويليري"}) {
            if (Logic.noiseWordHit(clean, fake)) {
                return true;
            }
        }
        for (String base : new String[]{"حولييه",
                "حوليه", "حوليوت", "حولييت", "تكشيطي",
                "تكشيط"}) {
            for (String pre : new String[]{"وبه",
                    "وله", "وب", "ول", "وه", "به", "له",
                    "شه", "ب", "ه", "ل", "و", "م", "مه",
                    "ش", ""}) {
                if (Logic.noiseWordHit(clean, pre + base)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** כותרת سلسلة/مجوهرات (קרדיט־עיצוב או
        צירוף־שיר לבדם אינם כותרת כזו). */
    static boolean chainJewelryTitleHit(String title) {
        return chainJewelryBaseHit(
                chainJewelryStripCredit(title));
    }

    /** בקשת سلسلة/مجوهرات מפורשת בכל כתב, כולל
        צורת صورة X וקרדיט־עיצוב וצורה מזויפת מהמרה
        ישנה; سلسلة غذائية/food chain/חוליה בשרשרת
        לבדם אינם בקשה. */
    static boolean chainJewelryExplicitQuery(
            String query) {
        if (query == null) return false;
        return chainJewelryBaseHit(query)
                || chainJewelryFakeHit(query);
    }

    /** שאילתה גולמית שהיא רק צירוף־שיר (سلسلة
        غذائية/food chain/חוליה בשרשרת): ההמרה שלה
        אינה בקשת תכשיט מסחרי ולא מצילה כותרת. */
    private static boolean chainJewelrySongOnlyQuery(
            String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return false;
        }
        if (chainJewelryExplicitQuery(
                chainJewelryStripSong(raw))) {
            return false;
        }
        return chainJewelryBaseHit(raw)
                || chainJewelryFakeHit(raw);
    }

    static boolean chainJewelryNoiseHit(String title,
                                        String query) {
        return chainJewelryTitleHit(title)
                && !(chainJewelryExplicitQuery(query)
                    && !chainJewelrySongOnlyQuery(query));
    }

    /** שאילתה לבדיקות Logic: צירוף תמונת־/עיצוב־
        سلسلة/مجوهرات הופך לבקשת המשפחה בלבד, כדי
        שלא יציל כותרת תמונות־בלבד/עיצוב־בלבד; כל
        צורת המשפחה בכל כתב הופכת לצורה קנונית אחת
        (مجوهرات) כדי שכותרת בכתב אחר ובחלק אחר
        תתאים לבקשה מפורשת בין־כתבית, וצורה מזויפת
        הופכת לערבית אמיתית. צירוף־שיר לא נפגע. */
    static String chainJewelrySanitizeQuery(
            String query) {
        String out = query == null ? "" : query;
        out = keysHolderToCanonical(out);
        out = chainJewelryStripSong(out);
        out = chainJewelryStripPhoto(out);
        for (String[] p : CHAINJEWELRY_CREDIT) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        for (String form : new String[]{"chains",
                "chain", "jewelry", "jewellery",
                "jewelery"}) {
            out = bagsReplaceToken(out, form, "مجوهرات");
        }
        // עברית: תחיליות מחוברות קודם, ואז טוקן שלם
        for (String base : new String[]{"חולייה",
                "חוליה", "חוליות", "חוליית", "תכשיטים",
                "תכשיטי", "תכשיט"}) {
            for (String pre : new String[]{"ובה",
                    "ולה", "וב", "ול", "וה", "בה", "לה",
                    "שה", "ב", "ל", "ה", "ו", "מ", "מה",
                    "ש", ""}) {
                out = bagsReplaceToken(out, pre + base,
                        "مجوهرات");
            }
        }
        // ערבית אמיתית, תחיליות מחוברות קודם; سلسلة
        // غذائية כבר הוסרה כצירוף־שיר למעלה.
        for (String base : new String[]{"سلسلة",
                "سلاسل", "جنزير", "جنازير", "مجوهرات"}) {
            for (String pre : new String[]{"وال",
                    "بال", "لل", "ول", "وب", "وبال",
                    "ولل", "ال", "و", "ب", "ل", ""}) {
                out = bagsReplacePhrase(out, pre + base,
                        "مجوهرات");
            }
        }
        // צורה מזויפת מהמרה ישנה, טוקן שלם בלבד
        for (String fake : new String[]{"تشاينس",
                "تشاين", "جيويليري"}) {
            out = bagsReplaceToken(out, fake, "مجوهرات");
        }
        for (String base : new String[]{"حولييه",
                "حوليه", "حوليوت", "حولييت", "تكشيطي",
                "تكشيط"}) {
            for (String pre : new String[]{"وبه",
                    "وله", "وب", "ول", "وه", "به", "له",
                    "شه", "ب", "ه", "ل", "و", "م", "مه",
                    "ش", ""}) {
                out = bagsReplaceToken(out, pre + base,
                        "مجوهرات");
            }
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** כוונת חיפוש בערבית אמיתית, בלי תעתיק מזויף,
        לכל חלק בנפרד: chain/חולייה→سلسلة,
        chains/חוליות→سلاسل, jewelry/תכשיטים→مجوهرات,
        תכשיט→مجوهرات, chain photo/תמונת חולייה→
        صورة سلسلة, jewelry photo/תמונת תכשיטים→
        صورة مجوهرات, chain design/עיצוב חולייה→
        تصميم السلسلة, jewelry design/עיצוב
        תכשיטים→تصميم المجوهرات. שם הזמר מההמרה
        הקיימת נשמר; רק צורות המשפחה מוחלפות, ובקשה
        לשני החלקים שומרת את שניהם. צירוף־שיר לבדו
        אינו כוונת תכשיטים. */
    static String chainJewelryQueryToArabic(
            String rawQuery, String arabicQuery) {
        String ar = arabicQuery == null ? "" : arabicQuery;
        String raw = rawQuery == null ? "" : rawQuery;
        if (chainJewelrySongOnlyQuery(raw)) return ar;
        if (!chainJewelryExplicitQuery(raw)
                && !chainJewelryExplicitQuery(ar)) {
            return ar;
        }
        String all = keysHolderToCanonical(
                chainJewelryStripSong(raw + " " + ar));
        String low = all.toLowerCase();
        // עיצוב/תמונה לכל חלק בנפרד, כדי ש־chain
        // photo לא יהפוך גם את jewelry לתמונה ולהפך
        boolean chainDesign = false, jewDesign = false;
        boolean chainPhoto = false, jewPhoto = false;
        for (int i = 0; i < CHAINJEWELRY_CREDIT.length;
                i++) {
            String p = CHAINJEWELRY_CREDIT[i][0];
            if (low.contains(p.toLowerCase())
                    || all.contains(p)) {
                // 16 הראשונים חולייה, השאר תכשיטים
                if (i < 16) chainDesign = true;
                else jewDesign = true;
            }
        }
        for (int i = 0; i < CHAINJEWELRY_PHOTO.length;
                i++) {
            String p = CHAINJEWELRY_PHOTO[i][0];
            if (low.contains(p.toLowerCase())
                    || all.contains(p)) {
                // 36 הראשונים חולייה, השאר תכשיטים
                if (i < 36) chainPhoto = true;
                else jewPhoto = true;
            }
        }
        boolean chainsPlural =
                hatLatinHit(all, "chains")
                || Logic.noiseWordHit(all, "سلاسل")
                || Logic.noiseWordHit(all, "جنازير")
                || Logic.noiseWordHit(all, "تشاينس")
                || all.contains("חוליות")
                || all.contains("حوليوت");
        boolean chainSingular =
                hatLatinHit(all, "chain")
                || Logic.noiseWordHit(all, "سلسلة")
                || Logic.noiseWordHit(all, "جنزير")
                || Logic.noiseWordHit(all, "تشاين")
                || all.contains("חולייה")
                || all.contains("חוליה")
                || all.contains("חוליית")
                || all.contains("حولييه")
                || all.contains("حوليه")
                || all.contains("حولييت");
        boolean jewGeneral =
                hatLatinHit(all, "jewelry", "jewellery",
                        "jewelery")
                || Logic.noiseWordHit(all, "مجوهرات")
                || Logic.noiseWordHit(all, "جيويليري")
                || all.contains("תכשיטים")
                || all.contains("תכשיטי")
                || all.contains("תכשיט")
                || all.contains("تكشيط");
        StringBuilder phrase = new StringBuilder();
        if (chainsPlural || chainSingular) {
            phrase.append(chainDesign
                    ? (chainsPlural && !chainSingular
                        ? "تصميم السلاسل" : "تصميم السلسلة")
                    : chainPhoto
                        ? (chainsPlural && !chainSingular
                            ? "صورة سلاسل" : "صورة سلسلة")
                        : chainsPlural && !chainSingular
                            ? "سلاسل" : "سلسلة");
        }
        if (jewGeneral) {
            if (phrase.length() > 0) phrase.append(' ');
            phrase.append(jewDesign ? "تصميم المجوهرات"
                    : jewPhoto ? "صورة مجوهرات"
                    : "مجوهرات");
        }
        if (phrase.length() == 0) return ar;
        // ליבת השאילתה בלי כל צורות המשפחה (הקנונית
        // مجوهرات אחרי sanitize), ואז הצירופים
        // האמיתיים — בלי כפילות ובלי מזויף. סמן
        // תמונה/עיצוב הפוך (مجوهرات صورة מהמרת Logic)
        // נמחק רק כשהוא צמוד לצורה שלנו, כדי לא
        // למחוק صورة أقراط של משפחה אחרת.
        String core = chainJewelrySanitizeQuery(ar);
        StringBuilder kept = new StringBuilder();
        String[] toks = core.split("\\s+");
        for (int i = 0; i < toks.length; i++) {
            String tok = toks[i];
            if (tok.isEmpty() || tok.equals("مجوهرات")) {
                continue;
            }
            boolean marker = tok.equals("صورة")
                    || tok.equals("صور")
                    || tok.equals("تصميم")
                    || tok.equalsIgnoreCase("photo")
                    || tok.equalsIgnoreCase("photos")
                    || tok.equalsIgnoreCase("picture")
                    || tok.equalsIgnoreCase("pictures")
                    || tok.equalsIgnoreCase("design")
                    || tok.equals("תמונת")
                    || tok.equals("תמונות")
                    || tok.equals("עיצוב");
            if (marker && (chainPhoto || jewPhoto
                    || chainDesign || jewDesign)) {
                boolean prevOurs = i > 0
                        && toks[i - 1].equals("مجوهرات");
                boolean nextOurs = i + 1 < toks.length
                        && toks[i + 1].equals("مجوهرات");
                if (prevOurs || nextOurs) continue;
            }
            if (kept.length() > 0) kept.append(' ');
            kept.append(tok);
        }
        return (kept + " " + phrase).trim()
                .replaceAll("\\s+", " ");
    }

    private static String chainJewelryCleanTitle(
            String title) {
        return chainJewelryStripSong(
                chainJewelryStripPhoto(
                        chainJewelryStripCredit(title)));
    }

    /** שער תוצאות אחיד לכל המשפחות כולל سلسلة/
        مجوهرات (59.6). */
    static java.util.List<Song> chainJewelryArabicOnly(
            java.util.List<Song> in, String arabicQuery,
            String rawQuery) {
        return familyArabicOnly(in, arabicQuery, rawQuery);
    }

    static int chainJewelryAwareScore(Song s,
            String arabicQuery, String rawQuery) {
        return familyAwareScore(s, arabicQuery, rawQuery);
    }

    /** הצעות אחידות לכל המשפחות כולל سلسلة/
        مجوهرات (59.6). */
    static java.util.List<String>
            chainJewelryCleanSuggestions(
            java.util.List<String> raw, String query) {
        return familyCleanSuggestions(raw, query);
    }

    static boolean chainJewelryPlaylistNoise(
            String title, String query) {
        return familyPlaylistNoise(title, query);
    }

    static boolean chainJewelryPlaylistBelongs(
            String title, String uploader,
            String artistAr, String artistHe,
            boolean explicitChainJewelry) {
        return familyPlaylistBelongs(title, uploader,
                artistAr, artistHe, false, false, false,
                false, false, false, false, false, false,
                false, false, false, false, false, false,
                explicitChainJewelry);
    }


    // 59.7 (חיפוש בלבד, בלי פרסום/APK): מטריות/
    // שמשיות על שם הזמר — مظلة/مظلات/شمسية/شماسي,
    // umbrella/umbrellas/parasol/parasols, מטרייה/
    // מטריות/שמשייה/שמשיות (כולל סמיכות מטריית גשם/
    // שמשיית חוף/مظلة مطر) — משפחה נפרדת (umbrella)
    // מכל 16 המשפחות הקודמות, כולל משקפי־שמש:
    // نظارات شمسية/طاقة شمسية אינן שמשייה, ובקשה
    // למשקפי־שמש לא מצילה מטרייה ולהפך. אחיד בשער/
    // הצעות/אלבומים/דף־זמר בכל כתב דרך פונקציות
    // family למטה, בקשה מפורשת בכל כתב נשמרת בין־
    // כתבית וגם בין שני החלקים (umbrella↔parasol),
    // כוונות בלי ערבית מזויפת לכל חלק בנפרד, קרדיט־
    // עיצוב בשיר אמיתי עובר. מילה־בשיר/צירוף לגיטימי:
    // تحت المظلة/under my umbrella/מתחת למטרייה,
    // مظلة سياسية/حماية/هبوط, طاقة/نظارات شمسية,
    // umbrella term/organization אינם מטרייה מסחרית
    // ואינם בקשת מטרייה; مظلة/umbrella/מטרייה חשופים
    // מחוץ לצירופים המוכרים הם הצורה המסחרית. אינם
    // גרסה קצרה. גבולות כנים: short umbrella/מטרייה
    // קצרה כמוצר עדיין מסומנים כסמן־קצר ב־Logic (כמו
    // short chain) — בשער כאן הם נדחים כרעש בלי בקשה
    // מפורשת בכל מקרה; مظلة شمس/مظلة مطر מסחריים
    // ונדחים, و־brolly נסגר, אבל parasol כמילת־שיר
    // חשופה בלי under תידחה כרעש.
    private static final String[][] UMBRELLA_CREDIT = {
        {"تصميم المظلات", "مظلات"}, {"تصميم مظلات", "مظلات"},
        {"تصميم المظلة", "مظلة"}, {"تصميم مظلة", "مظلة"},
        {"umbrellas design", "umbrellas"},
        {"umbrella design", "umbrella"}, {"עיצוב המטריות", "המטריות"},
        {"עיצוב מטריות", "מטריות"}, {"עיצוב המטרייה", "המטרייה"},
        {"עיצוב מטרייה", "מטרייה"}, {"עיצוב המטריה", "המטריה"},
        {"עיצוב מטריה", "מטריה"}, {"עיצוב מטריית", "מטריית"},
        {"تصميم الشماسي", "شماسي"}, {"تصميم شماسي", "شماسي"},
        {"تصميم الشمسية", "شمسية"}, {"تصميم شمسية", "شمسية"},
        {"parasols design", "parasols"}, {"parasol design", "parasol"},
        {"עיצוב השמשיות", "השמשיות"}, {"עיצוב שמשיות", "שמשיות"},
        {"עיצוב השמשייה", "השמשייה"}, {"עיצוב שמשייה", "שמשייה"},
        {"עיצוב השמשיה", "השמשיה"}, {"עיצוב שמשיה", "שמשיה"},
        {"עיצוב שמשיית", "שמשיית"}};
    private static final String[][] UMBRELLA_PHOTO = {
        {"صورة المظلات", "مظلات"}, {"صور المظلات", "مظلات"},
        {"صورة مظلات", "مظلات"}, {"صور مظلات", "مظلات"},
        {"صورة المظلة", "مظلة"}, {"صور المظلة", "مظلة"},
        {"صورة مظلة", "مظلة"}, {"صور مظلة", "مظلة"},
        {"umbrellas photos", "umbrellas"},
        {"umbrellas photo", "umbrellas"},
        {"umbrellas pictures", "umbrellas"},
        {"umbrellas picture", "umbrellas"},
        {"umbrella photos", "umbrella"},
        {"umbrella photo", "umbrella"},
        {"umbrella pictures", "umbrella"},
        {"umbrella picture", "umbrella"},
        {"תמונות המטריות", "המטריות"}, {"תמונת המטריות", "המטריות"},
        {"תמונות מטריות", "מטריות"}, {"תמונת מטריות", "מטריות"},
        {"תמונות המטרייה", "המטרייה"}, {"תמונת המטרייה", "המטרייה"},
        {"תמונות מטרייה", "מטרייה"}, {"תמונת מטרייה", "מטרייה"},
        {"תמונות המטריה", "המטריה"}, {"תמונת המטריה", "המטריה"},
        {"תמונות מטריה", "מטריה"}, {"תמונת מטריה", "מטריה"},
        {"صورة الشماسي", "شماسي"}, {"صور الشماسي", "شماسي"},
        {"صورة شماسي", "شماسي"}, {"صور شماسي", "شماسي"},
        {"صورة الشمسية", "شمسية"}, {"صور الشمسية", "شمسية"},
        {"صورة شمسية", "شمسية"}, {"صور شمسية", "شمسية"},
        {"parasols photos", "parasols"},
        {"parasols photo", "parasols"},
        {"parasols pictures", "parasols"},
        {"parasols picture", "parasols"},
        {"parasol photos", "parasol"}, {"parasol photo", "parasol"},
        {"parasol pictures", "parasol"},
        {"parasol picture", "parasol"}, {"תמונות השמשיות", "השמשיות"},
        {"תמונת השמשיות", "השמשיות"}, {"תמונות שמשיות", "שמשיות"},
        {"תמונת שמשיות", "שמשיות"}, {"תמונות השמשייה", "השמשייה"},
        {"תמונת השמשייה", "השמשייה"}, {"תמונות שמשייה", "שמשייה"},
        {"תמונת שמשייה", "שמשייה"}, {"תמונות השמשיה", "השמשיה"},
        {"תמונת השמשיה", "השמשיה"}, {"תמונות שמשיה", "שמשיה"},
        {"תמונת שמשיה", "שמשיה"}};
    // צירוף־שיר/לגיטימי, לא מטרייה: تحت المظلة/
    // under my umbrella/מתחת למטרייה, مظلة سياسية/
    // هبوط, طاقة/نظارات شمسية, umbrella term,
    // וצורותיהם המומרות (وندير مي ومبريللا/متحت
    // لمطرييه) בשאילתה מומרת בלבד.
    private static final String[] UMBRELLA_SONG = {
        "تحت المظلة", "تحت مظلة", "تحت الشمسية", "تحت شمسية",
        "تحت المظلات", "تحت مظلات", "under my umbrella",
        "under the umbrella", "under an umbrella",
        "under your umbrella", "under my parasol", "under the parasol",
        "מתחת למטרייה", "מתחת למטריה", "מתחת לשמשייה", "מתחת לשמשיה",
        "תחת המטרייה", "תחת המטריה", "תחת השמשייה", "תחת השמשיה",
        "בצל המטרייה", "בצל השמשייה", "وندير مي ومبريللا",
        "وندير ذي ومبريللا", "متحت لمطرييه", "متحت لمطريه",
        "متحت لشمشييه", "متحت لشمشيه", "مظلة السلام", "مظلة الأمان",
        "مظلة سياسية", "المظلة السياسية", "مظلة اجتماعية",
        "المظلة الاجتماعية", "مظلة الحماية", "مظلة حماية", "مظلة هبوط",
        "مظلة الهبوط", "مظلة القفز", "مظلة النجاة", "طاقة شمسية",
        "الطاقة الشمسية", "ألواح شمسية", "الألواح الشمسية",
        "خلايا شمسية", "سخانات شمسية", "منظومة شمسية", "محطة شمسية",
        "أشعة شمسية", "حروق شمسية", "سنة شمسية", "ساعة شمسية",
        "نظارات شمسية", "النظارات الشمسية", "نظارة شمسية",
        "النظارة الشمسية", "umbrella term", "umbrella organization",
        "umbrella organisation", "umbrella group"};
    private static final String[] UMBRELLA_UNDER = {
        "تحت المظلة", "تحت مظلة", "تحت الشمسية", "تحت شمسية",
        "تحت المظلات", "تحت مظلات", "under my umbrella",
        "under the umbrella", "under an umbrella",
        "under your umbrella", "under my parasol", "under the parasol",
        "מתחת למטרייה", "מתחת למטריה", "מתחת לשמשייה", "מתחת לשמשיה",
        "תחת המטרייה", "תחת המטריה", "תחת השמשייה", "תחת השמשיה",
        "בצל המטרייה", "בצל השמשייה", "وندير مي ومبريللا",
        "وندير ذي ومبريللا", "متحت لمطرييه", "متحت لمطريه",
        "متحت لشمشييه", "متحت لشمشيه"};

    /** כותרת בלי קרדיט־עיצוב־מטרייה: הקרדיט אינו
        רעש, אבל רעש אחר באותה כותרת נשאר. */
    static String umbrellaStripCredit(String title) {
        String out = title == null ? "" : title;
        for (String[] p : UMBRELLA_CREDIT) {
            out = bagsReplacePhrase(out, p[0], " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** صورة مظلة/umbrella photo/תמונת מטרייה כצירוף
        אחד: מילה־תמונה צמודה אינה בקשת תמונות־בלבד. */
    static String umbrellaStripPhoto(String title) {
        String out = title == null ? "" : title;
        for (String[] p : UMBRELLA_PHOTO) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** בלי צירוף־השיר: تحت المظلة/under my
        umbrella/מתחת למטרייה/طاقة شمسية לבדם אינם
        מטרייה מסחרית ואינם בקשת מטרייה. */
    static String umbrellaStripSong(String title) {
        String out = title == null ? "" : title;
        for (String p : UMBRELLA_SONG) {
            out = bagsReplacePhrase(out, p, " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** רק צירוף־תחת־המטרייה, לניקוי כותרת/שאילתה:
        نظارات/طاقة شمسية לא נמחקות כאן, כדי שרעש
        משקפי־שמש/שמשי אחר בכותרת יישאר ל־Logic. */
    static String umbrellaStripUnder(String title) {
        String out = title == null ? "" : title;
        for (String p : UMBRELLA_UNDER) {
            out = bagsReplacePhrase(out, p, " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    private static boolean umbrellaBaseHit(String text) {
        if (text == null || text.trim().isEmpty()) {
            return false;
        }
        String clean = umbrellaStripSong(text);
        // ערבית כולל תחיליות מחוברות וסמיכות דרך
        // noiseWordHit (بالمظلة/والمظلات/للشمسية/
        // مظلة مطر/مظلة فيروز/بشماسي); تحت المظلة
        // ו־نظارات/طاقة شمسية הוסרו למעלה.
        for (String form : new String[]{"مظلة",
                "مظلات", "شمسية", "شماسي"}) {
            if (Logic.noiseWordHit(clean, form)) {
                return true;
            }
        }
        // לטינית בטוקן שלם בלבד, אחרי הסרת
        // under my umbrella/umbrella term.
        if (hatLatinHit(clean, "umbrellas", "umbrella",
                "parasols", "parasol", "brollies",
                "brolly")) {
            return true;
        }
        // עברית כולל תחיליות מחוברות וסמיכות
        // (במטרייה/המטריות/מטריית גשם/בשמשייה/
        // השמשיות/שמשיית חוף); מתחת למטרייה הוסרה
        // למעלה, ומשקפי שמש אינם שמשייה.
        String he = " " + Logic.normalizeHebrewKey(clean)
                + " ";
        for (String base : new String[]{"מטרייה",
                "מטריה", "מטריות", "מטריית", "שמשייה",
                "שמשיה", "שמשיות", "שמשיית"}) {
            for (String pre : new String[]{"", "ב", "ל",
                    "ה", "ו", "וב", "ול", "וה", "מ", "מה",
                    "ש", "בה", "לה", "שה", "ובה", "ולה"}) {
                if (he.contains(" " + pre + base + " ")) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean umbrellaFakeHit(String query) {
        if (query == null) return false;
        // הצורה שהמרת־השאילתה הישנה יצרה (ومبريللا/
        // باراسول/مطرييه/مطريوت/شمشييه/شمشيوت
        // ותחיליותיהן) כש־Net מקבל רק שאילתה מומרת
        // (הצעות): מזוהה כבקשה, לא מוצגת כערבית.
        // وندير مي ومبريللا/متحت لمطرييه של שיר הוסרו
        // למעלה ואינם בקשה.
        String clean = umbrellaStripSong(query);
        for (String fake : new String[]{"ومبريللاس",
                "ومبريللا", "باراسولس", "باراسول"}) {
            if (Logic.noiseWordHit(clean, fake)) {
                return true;
            }
        }
        for (String base : new String[]{"مطرييوت",
                "مطرييه", "مطريوت", "مطرييت", "شمشييوت",
                "شمشييه", "شمشيوت", "شمشييت"}) {
            for (String pre : new String[]{"وبه",
                    "وله", "وب", "ول", "وه", "به", "له",
                    "شه", "ب", "ه", "ل", "و", "م", "مه",
                    "ش", ""}) {
                if (Logic.noiseWordHit(clean, pre + base)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** כותרת מטרייה/שמשייה (קרדיט־עיצוב או
        צירוף־שיר לבדם אינם כותרת כזו). */
    static boolean umbrellaTitleHit(String title) {
        return umbrellaBaseHit(
                umbrellaStripCredit(title));
    }

    /** בקשת מטרייה/שמשייה מפורשת בכל כתב, כולל
        צורת صورة X וקרדיט־עיצוב וצורה מזויפת מהמרה
        ישנה; تحت المظلة/under my umbrella/מתחת
        למטרייה/نظارات שمسية לבדם אינם בקשה. */
    static boolean umbrellaExplicitQuery(String query) {
        if (query == null) return false;
        return umbrellaBaseHit(query)
                || umbrellaFakeHit(query);
    }

    /** שאילתה גולמית שהיא רק צירוף־שיר (تحت
        المظلة/under my umbrella/מתחת למטרייה):
        ההמרה שלה אינה בקשת מטרייה מסחרית ולא
        מצילה כותרת. */
    private static boolean umbrellaSongOnlyQuery(
            String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return false;
        }
        String stripped = umbrellaStripSong(raw);
        if (umbrellaExplicitQuery(stripped)) {
            return false;
        }
        // צירוף־שיר הוסר מהשאילתה ואין בקשה מחוצה
        // לו: גם כשהמרת Logic הפכה umbrella בתוך
        // under my umbrella ל־مظلة חשופה, זו אינה
        // בקשת מטרייה מסחרית.
        return !stripped.equalsIgnoreCase(
                raw.trim().replaceAll("\\s+", " "));
    }

    static boolean umbrellaNoiseHit(String title,
                                    String query) {
        return umbrellaTitleHit(title)
                && !(umbrellaExplicitQuery(query)
                    && !umbrellaSongOnlyQuery(query));
    }

    /** שאילתה לבדיקות Logic: צירוף תמונת־/עיצוב־
        מטרייה הופך לבקשת המשפחה בלבד, כדי שלא יציל
        כותרת תמונות־בלבד/עיצוב־בלבד; כל צורת המשפחה
        בכל כתב הופכת לצורה קנונית אחת (مظلة) כדי
        שכותרת בכתב אחר ובחלק אחר תתאים לבקשה מפורשת
        בין־כתבית, וצורה מזויפת הופכת לערבית אמיתית.
        צירוף־תחת־המטרייה לא נפגע, ו־نظارات שمسية
        נשארת ל־Logic כרעש משקפי־שמש. */
    static String umbrellaSanitizeQuery(String query) {
        String out = query == null ? "" : query;
        out = umbrellaStripUnder(out);
        out = umbrellaStripPhoto(out);
        for (String[] p : UMBRELLA_CREDIT) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        for (String form : new String[]{"umbrellas",
                "umbrella", "parasols", "parasol",
                "brollies", "brolly"}) {
            out = bagsReplaceToken(out, form, "مظلة");
        }
        for (String base : new String[]{"מטרייה",
                "מטריה", "מטריות", "מטריית", "שמשייה",
                "שמשיה", "שמשיות", "שמשיית"}) {
            for (String pre : new String[]{"ובה",
                    "ולה", "וב", "ול", "וה", "בה", "לה",
                    "שה", "ב", "ל", "ה", "ו", "מ", "מה",
                    "ש", ""}) {
                out = bagsReplaceToken(out, pre + base,
                        "مظلة");
            }
        }
        // ערבית אמיתית, תחיליות מחוברות קודם; شمسية
        // בתוך نظارات/طاقة شمسية אינה מוחלפת, כדי
        // לא למחוק רעש/בקשת משקפי־שמש מהשאילתה.
        String solar = "\u0001";
        for (String phrase : new String[]{"نظارات شمسية",
                "النظارات الشمسية", "نظارة شمسية",
                "النظارة الشمسية", "طاقة شمسية",
                "الطاقة الشمسية", "ألواح شمسية",
                "الألواح الشمسية", "خلايا شمسية",
                "سخانات شمسية", "منظومة شمسية",
                "محطة شمسية", "أشعة شمسية",
                "حروق شمسية", "سنة شمسية",
                "ساعة شمسية"}) {
            out = bagsReplacePhrase(out, phrase,
                    phrase.replace("شمسية", solar));
        }
        for (String base : new String[]{"مظلة",
                "مظلات", "شمسية", "شماسي"}) {
            for (String pre : new String[]{"وال",
                    "بال", "لل", "ول", "وب", "وبال",
                    "ولل", "ال", "و", "ب", "ل", ""}) {
                out = bagsReplacePhrase(out, pre + base,
                        "مظلة");
            }
        }
        out = out.replace(solar, "شمسية");
        for (String fake : new String[]{"ومبريللاس",
                "ومبريللا", "باراسولس", "باراسول"}) {
            out = bagsReplaceToken(out, fake, "مظلة");
        }
        for (String base : new String[]{"مطرييوت",
                "مطرييه", "مطريوت", "مطرييت", "شمشييوت",
                "شمشييه", "شمشيوت", "شمشييت"}) {
            for (String pre : new String[]{"وبه",
                    "وله", "وب", "ول", "وه", "به", "له",
                    "شه", "ب", "ه", "ل", "و", "م", "مه",
                    "ش", ""}) {
                out = bagsReplaceToken(out, pre + base,
                        "مظلة");
            }
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** כוונת חיפוש בערבית אמיתית, בלי תעתיק מזויף,
        לכל חלק בנפרד: umbrella/מטרייה→مظلة,
        umbrellas/מטריות→مظلات, parasol/שמשייה→
        شمسية, parasols/שמשיות→شماسي, umbrella
        photo/תמונת מטרייה→صورة مظلة, parasol
        photo/תמונת שמשייה→صورة شمسية, umbrella
        design/עיצוב מטרייה→تصميم المظلة, parasol
        design/עיצוב שמשייה→تصميم الشمسية. שם הזמר
        מההמרה הקיימת נשמר; רק צורות המשפחה
        מוחלפות, ובקשה לשני החלקים שומרת את שניהם.
        צירוף־שיר לבדו אינו כוונת מטרייה. */
    static String umbrellaQueryToArabic(String rawQuery,
                                        String arabicQuery) {
        String ar = arabicQuery == null ? "" : arabicQuery;
        String raw = rawQuery == null ? "" : rawQuery;
        if (umbrellaSongOnlyQuery(raw)) {
            // צירוף־שיר בערבית (تحت المظلة) נשאר כפי
            // שהוא; צירוף לטיני/עברי שהמרת Logic
            // הפכה ל־مظلة חשופה (under my umbrella
            // -> وندير مي مظلة) לא יהפוך לבקשת
            // מטרייה מסחרית.
            if (raw.contains("مظلة")
                    || raw.contains("مظلات")
                    || raw.contains("شمسية")
                    || raw.contains("شماسي")) {
                return ar;
            }
            String out = ar;
            for (String form : new String[]{"مظلات",
                    "مظلة", "شماسي", "شمسية",
                    "ومبريللاس", "ومبريللا",
                    "باراسولس", "باراسول"}) {
                out = bagsReplaceToken(out, form, " ");
            }
            return out.replaceAll("\\s+", " ").trim();
        }
        if (!umbrellaExplicitQuery(raw)
                && !umbrellaExplicitQuery(ar)) {
            return ar;
        }
        String all = umbrellaStripSong(raw + " " + ar);
        String low = all.toLowerCase();
        boolean umbDesign = false, parDesign = false;
        boolean umbPhoto = false, parPhoto = false;
        for (int i = 0; i < UMBRELLA_CREDIT.length; i++) {
            String p = UMBRELLA_CREDIT[i][0];
            if (low.contains(p.toLowerCase())
                    || all.contains(p)) {
                if (i < 13) umbDesign = true;
                else parDesign = true;
            }
        }
        for (int i = 0; i < UMBRELLA_PHOTO.length; i++) {
            String p = UMBRELLA_PHOTO[i][0];
            if (low.contains(p.toLowerCase())
                    || all.contains(p)) {
                if (i < 28) umbPhoto = true;
                else parPhoto = true;
            }
        }
        boolean umbPlural =
                hatLatinHit(all, "umbrellas", "brollies")
                || Logic.noiseWordHit(all, "مظلات")
                || Logic.noiseWordHit(all, "ومبريللاس")
                || all.contains("מטריות")
                || all.contains("مطريوت");
        boolean umbSingular =
                hatLatinHit(all, "umbrella", "brolly")
                || Logic.noiseWordHit(all, "مظلة")
                || Logic.noiseWordHit(all, "ومبريللا")
                || all.contains("מטרייה")
                || all.contains("מטריה")
                || all.contains("מטריית")
                || all.contains("مطرييه");
        boolean parPlural =
                hatLatinHit(all, "parasols")
                || Logic.noiseWordHit(all, "شماسي")
                || Logic.noiseWordHit(all, "باراسولس")
                || all.contains("שמשיות")
                || all.contains("شمشيوت");
        boolean parSingular =
                hatLatinHit(all, "parasol")
                || Logic.noiseWordHit(
                        umbrellaStripSong(all), "شمسية")
                || Logic.noiseWordHit(all, "باراسول")
                || all.contains("שמשייה")
                || all.contains("שמשיה")
                || all.contains("שמשיית")
                || all.contains("شمشييه");
        StringBuilder phrase = new StringBuilder();
        if (umbPlural || umbSingular) {
            phrase.append(umbDesign
                    ? (umbPlural && !umbSingular
                        ? "تصميم المظلات" : "تصميم المظلة")
                    : umbPhoto
                        ? (umbPlural && !umbSingular
                            ? "صورة مظلات" : "صورة مظلة")
                        : umbPlural && !umbSingular
                            ? "مظلات" : "مظلة");
        }
        if (parPlural || parSingular) {
            if (phrase.length() > 0) phrase.append(' ');
            phrase.append(parDesign
                    ? (parPlural && !parSingular
                        ? "تصميم الشماسي" : "تصميم الشمسية")
                    : parPhoto
                        ? (parPlural && !parSingular
                            ? "صورة شماسي" : "صورة شمسية")
                        : parPlural && !parSingular
                            ? "شماسي" : "شمسية");
        }
        if (phrase.length() == 0) return ar;
        String core = umbrellaSanitizeQuery(ar);
        StringBuilder kept = new StringBuilder();
        String[] toks = core.split("\\s+");
        for (int i = 0; i < toks.length; i++) {
            String tok = toks[i];
            if (tok.isEmpty() || tok.equals("مظلة")) {
                continue;
            }
            boolean marker = tok.equals("صورة")
                    || tok.equals("صور")
                    || tok.equals("تصميم")
                    || tok.equalsIgnoreCase("photo")
                    || tok.equalsIgnoreCase("photos")
                    || tok.equalsIgnoreCase("picture")
                    || tok.equalsIgnoreCase("pictures")
                    || tok.equalsIgnoreCase("design")
                    || tok.equals("תמונת")
                    || tok.equals("תמונות")
                    || tok.equals("עיצוב");
            if (marker && (umbPhoto || parPhoto
                    || umbDesign || parDesign)) {
                boolean prevOurs = i > 0
                        && toks[i - 1].equals("مظلة");
                boolean nextOurs = i + 1 < toks.length
                        && toks[i + 1].equals("مظلة");
                if (prevOurs || nextOurs) continue;
            }
            if (kept.length() > 0) kept.append(' ');
            kept.append(tok);
        }
        return (kept + " " + phrase).trim()
                .replaceAll("\\s+", " ");
    }

    private static String umbrellaCleanTitle(String title) {
        return umbrellaStripUnder(umbrellaStripPhoto(
                umbrellaStripCredit(title)));
    }

    /** שער תוצאות אחיד לכל המשפחות כולל מטריות/
        שמשיות (59.7 חיפוש). */
    static java.util.List<Song> umbrellaArabicOnly(
            java.util.List<Song> in, String arabicQuery,
            String rawQuery) {
        return familyArabicOnly(in, arabicQuery, rawQuery);
    }

    static int umbrellaAwareScore(Song s,
            String arabicQuery, String rawQuery) {
        return familyAwareScore(s, arabicQuery, rawQuery);
    }

    /** הצעות אחידות לכל המשפחות כולל מטריות/
        שמשיות (59.7 חיפוש). */
    static java.util.List<String>
            umbrellaCleanSuggestions(
            java.util.List<String> raw, String query) {
        return familyCleanSuggestions(raw, query);
    }

    static boolean umbrellaPlaylistNoise(String title,
                                         String query) {
        return familyPlaylistNoise(title, query);
    }

    static boolean umbrellaPlaylistBelongs(String title,
            String uploader, String artistAr,
            String artistHe, boolean explicitUmbrella) {
        return familyPlaylistBelongs(title, uploader,
                artistAr, artistHe, false, false, false,
                false, false, false, false, false, false,
                false, false, false, false, false, false,
                false, explicitUmbrella);
    }

    // 59.8 (חיפוש בלבד, בלי פרסום/APK): איפור על
    // שם הזמר — مكياج/المكياج/أحمر شفاه/روج/صورة
    // مكياج, makeup/make-up/lipstick/makeup photo,
    // איפור/באיפור/האיפור/אודם/תמונת איפור כולל
    // תחיליות מחוברות וסמיכות — משפחה נפרדת
    // (makeup) מכל 17 המשפחות הקודמות: בקשה
    // לאיפור לא מצילה בושם/אופנה/תכשיטים/מטרייה
    // וכו' ולהפך, ובקשה לשתי משפחות שומרת את
    // שתיהן. אחיד בשער/הצעות/אלבומים/דף־זמר בכל
    // כתב דרך פונקציות family למטה, בקשה מפורשת
    // בכל כתב נשמרת בין־כתבית וגם בין שני החלקים
    // (makeup↔lipstick), כוונות בלי ערבית מזויפת
    // לכל חלק בנפרד, קרדיט־עיצוב בשיר אמיתי עובר.
    // מילה־בשיר/צירוף לגיטימי: بدون مكياج/without
    // makeup/בלי איפור ואבן אודם אינם איפור מסחרי
    // ואינם בקשת איפור; أحمر/شفاه לבדם מילה בשיר,
    // ורק أحمر شفاه הוא אודם. مكياج/makeup/איפור
    // חשופים מחוץ לצירופים המוכרים הם הצורה
    // המסחרית. אינו גרסה קצרה. הצורה הקנונית
    // בשאילתה/כותרת נקייה היא روج, כי مكياج עצמו
    // רעש ב־Logic וגם אלבום מפורש היה נדחה שם;
    // روج אינו רעש ב־Logic והשער כאן סוגר אותו.
    // גבולות כנים: makeup artist/خبير مكياج כקרדיט
    // בלי تصميم עדיין נדחה כרעש, ו־make up כשתי
    // מילים (פועל) אינו נסגר כאן.
    private static final String[][] MAKEUP_CREDIT = {
        {"تصميم المكياج", "المكياج"},
        {"تصميم مكياج", "مكياج"},
        {"makeup design", "makeup"},
        {"make-up design", "make-up"},
        {"עיצוב האיפור", "האיפור"},
        {"עיצוב איפור", "איפור"},
        {"تصميم أحمر الشفاه", "أحمر الشفاه"},
        {"تصميم أحمر شفاه", "أحمر شفاه"},
        {"تصميم الروج", "الروج"}, {"تصميم روج", "روج"},
        {"lipsticks design", "lipsticks"},
        {"lipstick design", "lipstick"},
        {"עיצוב האודם", "האודם"},
        {"עיצוב אודם", "אודם"}};
    private static final String[][] MAKEUP_PHOTO = {
        {"صورة المكياج", "المكياج"},
        {"صور المكياج", "المكياج"},
        {"صورة مكياج", "مكياج"}, {"صور مكياج", "مكياج"},
        {"makeup photos", "makeup"},
        {"makeup photo", "makeup"},
        {"makeup pictures", "makeup"},
        {"makeup picture", "makeup"},
        {"make-up photos", "make-up"},
        {"make-up photo", "make-up"},
        {"תמונות האיפור", "האיפור"},
        {"תמונת האיפור", "האיפור"},
        {"תמונות איפור", "איפור"},
        {"תמונת איפור", "איפור"},
        {"صورة أحمر الشفاه", "أحمر الشفاه"},
        {"صور أحمر الشفاه", "أحمر الشفاه"},
        {"صورة أحمر شفاه", "أحمر شفاه"},
        {"صور أحمر شفاه", "أحمر شفاه"},
        {"صورة الروج", "الروج"}, {"صور الروج", "الروج"},
        {"صورة روج", "روج"}, {"صور روج", "روج"},
        {"lipsticks photos", "lipsticks"},
        {"lipsticks photo", "lipsticks"},
        {"lipstick photos", "lipstick"},
        {"lipstick photo", "lipstick"},
        {"תמונות האודם", "האודם"},
        {"תמונת האודם", "האודם"},
        {"תמונות אודם", "אודם"}, {"תמונת אודם", "אודם"}};
    // צירוף־שיר/לגיטימי, לא איפור: بدون مكياج/
    // without makeup/בלי איפור, אבן אודם, וצורותיהם
    // המומרות (بدون ليبستيكك/بدون أودم) בשאילתה
    // מומרת בלבד.
    private static final String[] MAKEUP_SONG = {
        "من دون المكياج", "من دون مكياج",
        "بدون المكياج", "بدون مكياج", "بلا المكياج",
        "بلا مكياج", "دون المكياج", "دون مكياج",
        "بدون أحمر الشفاه", "بدون أحمر شفاه",
        "بدون الروج", "بدون روج", "بلا روج",
        "بدون ليبستيكك", "بدون أودم", "بدون اودم",
        "without makeup", "without make-up",
        "without lipstick", "no makeup", "no make-up",
        "no lipstick", "makeup-free", "makeup free",
        "make-up free", "בלי האיפור", "בלי איפור",
        "ללא האיפור", "ללא איפור", "בלי האודם",
        "בלי אודם", "ללא האודם", "ללא אודם",
        "אבן האודם", "אבן אודם"};

    /** כותרת בלי קרדיט־עיצוב־איפור: הקרדיט אינו
        רעש, אבל רעש אחר באותה כותרת נשאר. */
    static String makeupStripCredit(String title) {
        String out = title == null ? "" : title;
        for (String[] p : MAKEUP_CREDIT) {
            out = bagsReplacePhrase(out, p[0], " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** صورة مكياج/makeup photo/תמונת איפור כצירוף
        אחד: מילה־תמונה צמודה אינה בקשת תמונות־בלבד. */
    static String makeupStripPhoto(String title) {
        String out = title == null ? "" : title;
        for (String[] p : MAKEUP_PHOTO) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** בלי צירוף־השיר: بدون مكياج/without makeup/
        בלי איפור/אבן אודם לבדם אינם איפור מסחרי
        ואינם בקשת איפור. */
    static String makeupStripSong(String title) {
        String out = title == null ? "" : title;
        for (String p : MAKEUP_SONG) {
            out = bagsReplacePhrase(out, p, " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    static boolean makeupSongPhraseHit(String title) {
        if (title == null) return false;
        return !makeupStripSong(title).equals(
                title.replaceAll("\\s+", " ").trim());
    }

    private static boolean makeupBaseHit(String text) {
        if (text == null || text.trim().isEmpty()) {
            return false;
        }
        String clean = makeupStripSong(text);
        // ערבית כולל תחיליות מחוברות וסמיכות דרך
        // noiseWordHit (بالمكياج/والمكياج/للمكياج/
        // بالروج/بأحمر شفاه/مكياج فيروز); بدون مكياج
        // הוסר למעלה, وأحمر/شفاه לבדם אינם אודם.
        for (String form : new String[]{"مكياج", "روج",
                "أحمر شفاه", "أحمر الشفاه"}) {
            if (Logic.noiseWordHit(clean, form)) {
                return true;
            }
        }
        // לטינית בטוקן שלם בלבד, ו־make-up כצירוף;
        // without makeup הוסר למעלה.
        if (hatLatinHit(clean, "makeup", "lipsticks",
                "lipstick")
                || clean.toLowerCase().contains("make-up")) {
            return true;
        }
        // עברית כולל תחיליות מחוברות (באיפור/האיפור/
        // לאיפור/והאודם); בלי איפור ואבן אודם הוסרו
        // למעלה. ם מנורמלת ל־מ במפתח העברי.
        String he = " " + Logic.normalizeHebrewKey(clean)
                + " ";
        for (String base : new String[]{"איפור",
                "אודמ", "אודם"}) {
            for (String pre : new String[]{"", "ב", "ל",
                    "ה", "ו", "וב", "ול", "וה", "מ", "מה",
                    "ש", "בה", "לה", "שה", "ובה", "ולה"}) {
                if (he.contains(" " + pre + base + " ")) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean makeupFakeHit(String query) {
        if (query == null) return false;
        // הצורה שהמרת־השאילתה יצרה (ليبستيكك/
        // ليبستيككس/ماكي وب/אודם→أودم/האודם→هاودم
        // ותחיליותיהן) כש־Net מקבל רק שאילתה מומרת
        // (הצעות): מזוהה כבקשה, לא מוצגת כערבית.
        // بدون ليبستيكك/بدون أودم של שיר הוסרו
        // למעלה ואינם בקשה. makeup/איפור ותחיליותיהם
        // כבר מומרים ב־Logic ל־مكياج אמיתי.
        String clean = makeupStripSong(query);
        for (String fake : new String[]{"ليبستيككس",
                "ليبستيكك"}) {
            if (Logic.noiseWordHit(clean, fake)) {
                return true;
            }
        }
        if (clean.contains("ماكي وب")) return true;
        for (String base : new String[]{"أودم", "اودم",
                "أيفور", "ايفور"}) {
            for (String pre : new String[]{"وبه",
                    "وله", "وب", "ول", "وه", "به", "له",
                    "شه", "ب", "ه", "ل", "و", "م", "مه",
                    "ش", ""}) {
                if (Logic.noiseWordHit(clean, pre + base)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** כותרת איפור (קרדיט־עיצוב או צירוף־שיר לבדם
        אינם כותרת כזו). */
    static boolean makeupTitleHit(String title) {
        return makeupBaseHit(makeupStripCredit(title));
    }

    /** בקשת איפור מפורשת בכל כתב, כולל צורת صورة X
        וקרדיט־עיצוב וצורה מזויפת מהמרה; بدون مكياج/
        without makeup/בלי איפור לבדם אינם בקשה. */
    static boolean makeupExplicitQuery(String query) {
        if (query == null) return false;
        return makeupBaseHit(query)
                || makeupFakeHit(query);
    }

    /** שאילתה גולמית שהיא רק צירוף־שיר (بدون
        مكياج/without makeup/בלי איפור): ההמרה שלה
        אינה בקשת איפור מסחרי ולא מצילה כותרת. */
    private static boolean makeupSongOnlyQuery(
            String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return false;
        }
        String stripped = makeupStripSong(raw);
        if (makeupExplicitQuery(stripped)) {
            return false;
        }
        return !stripped.equalsIgnoreCase(
                raw.trim().replaceAll("\\s+", " "));
    }

    static boolean makeupNoiseHit(String title,
                                  String query) {
        return makeupTitleHit(title)
                && !(makeupExplicitQuery(query)
                    && !makeupSongOnlyQuery(query));
    }

    /** כל צורות המשפחה בכל כתב לצורה קנונית אחת
        (روج), כדי שכותרת בכתב אחר ובחלק אחר תתאים
        לבקשה מפורשת בין־כתבית, וצורה מזויפת הופכת
        לערבית אמיתית. روج ולא مكياج: مكياج רעש
        ב־Logic וגם בקשה מפורשת/אלבום מפורש היו
        נדחים שם. */
    private static String makeupCanonicalForms(
            String text) {
        String out = text == null ? "" : text;
        for (String form : new String[]{"lipsticks",
                "lipstick", "makeup", "make-up"}) {
            out = bagsReplaceToken(out, form, "روج");
        }
        for (String base : new String[]{"איפור",
                "אודם", "אודמ"}) {
            for (String pre : new String[]{"ובה",
                    "ולה", "וב", "ול", "וה", "בה", "לה",
                    "שה", "ב", "ל", "ה", "ו", "מ", "מה",
                    "ש", ""}) {
                out = bagsReplaceToken(out, pre + base,
                        "روج");
            }
        }
        // ערבית אמיתית, תחיליות מחוברות קודם; أحمر
        // לבדו וشفاه לבדה אינם מוחלפים.
        for (String phrase : new String[]{
                "أحمر الشفاه", "أحمر شفاه"}) {
            for (String pre : new String[]{"وال",
                    "بال", "لل", "ول", "وب", "وبال",
                    "ولل", "ال", "و", "ب", "ل", ""}) {
                out = bagsReplacePhrase(out,
                        pre + phrase, "روج");
            }
        }
        for (String base : new String[]{"مكياج",
                "روج"}) {
            for (String pre : new String[]{"وال",
                    "بال", "لل", "ول", "وب", "وبال",
                    "ولل", "ال", "و", "ب", "ل", ""}) {
                out = bagsReplacePhrase(out, pre + base,
                        "روج");
            }
        }
        for (String fake : new String[]{"ليبستيككس",
                "ليبستيكك"}) {
            out = bagsReplaceToken(out, fake, "روج");
        }
        out = bagsReplacePhrase(out, "ماكي وب", "روج");
        for (String base : new String[]{"أودم", "اودم",
                "أيفور", "ايفور"}) {
            for (String pre : new String[]{"وبه",
                    "وله", "وب", "ول", "وه", "به", "له",
                    "شه", "ب", "ه", "ل", "و", "م", "مه",
                    "ش", ""}) {
                out = bagsReplaceToken(out, pre + base,
                        "روج");
            }
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** שאילתה לבדיקות Logic: צירוף תמונת־/עיצוב־
        איפור הופך לבקשת המשפחה בלבד, כדי שלא יציל
        כותרת תמונות־בלבד/עיצוב־בלבד; צירוף־שיר
        (بدون مكياج) לא הופך לבקשה. */
    static String makeupSanitizeQuery(String query) {
        String out = query == null ? "" : query;
        out = makeupStripSong(out);
        out = makeupStripPhoto(out);
        for (String[] p : MAKEUP_CREDIT) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        return makeupCanonicalForms(out);
    }

    /** כוונת חיפוש בערבית אמיתית, בלי תעתיק מזויף,
        לכל חלק בנפרד: makeup/איפור→مكياج,
        lipstick/אודם→أحمر شفاه, makeup photo/תמונת
        איפור→صورة مكياج, makeup design/עיצוב
        איפור→تصميم المكياج, lipstick design/עיצוב
        אודם→تصميم أحمر الشفاه. שם הזמר מההמרה
        הקיימת נשמר; רק צורות המשפחה מוחלפות,
        ובקשה לשני החלקים שומרת את שניהם.
        צירוף־שיר לבדו אינו כוונת איפור. */
    static String makeupQueryToArabic(String rawQuery,
                                      String arabicQuery) {
        String ar = arabicQuery == null ? "" : arabicQuery;
        String raw = rawQuery == null ? "" : rawQuery;
        if (makeupSongOnlyQuery(raw)) {
            // צירוף־שיר בערבית (بدون مكياج) נשאר כפי
            // שהוא; צירוף לטיני/עברי שהמרת Logic
            // הפכה ל־بدون مكياج לא יהפוך לבקשת
            // איפור מסחרי.
            if (raw.contains("مكياج")
                    || raw.contains("روج")
                    || raw.contains("أحمر")) {
                return ar;
            }
            String out = ar;
            for (String form : new String[]{"مكياج",
                    "روج", "ليبستيككس", "ليبستيكك",
                    "أودم", "اودم"}) {
                out = bagsReplaceToken(out, form, " ");
            }
            out = bagsReplacePhrase(out, "ماكي وب", " ");
            return out.replaceAll("\\s+", " ").trim();
        }
        if (!makeupExplicitQuery(raw)
                && !makeupExplicitQuery(ar)) {
            return ar;
        }
        String all = makeupStripSong(raw + " " + ar);
        String low = all.toLowerCase();
        boolean makeupDesign = false;
        boolean lipstickDesign = false;
        boolean makeupPhoto = false;
        boolean lipstickPhoto = false;
        for (int i = 0; i < MAKEUP_CREDIT.length; i++) {
            String p = MAKEUP_CREDIT[i][0];
            if (low.contains(p.toLowerCase())
                    || all.contains(p)) {
                if (i < 6) makeupDesign = true;
                else lipstickDesign = true;
            }
        }
        for (int i = 0; i < MAKEUP_PHOTO.length; i++) {
            String p = MAKEUP_PHOTO[i][0];
            if (low.contains(p.toLowerCase())
                    || all.contains(p)) {
                if (i < 14) makeupPhoto = true;
                else lipstickPhoto = true;
            }
        }
        boolean makeupPart =
                hatLatinHit(all, "makeup")
                || low.contains("make-up")
                || Logic.noiseWordHit(all, "مكياج")
                || all.contains("איפור")
                || all.contains("ماكي وب")
                || all.contains("أيفور")
                || all.contains("ايفور");
        boolean lipstickPart =
                hatLatinHit(all, "lipsticks", "lipstick")
                || Logic.noiseWordHit(all, "أحمر شفاه")
                || Logic.noiseWordHit(all, "أحمر الشفاه")
                || Logic.noiseWordHit(all, "روج")
                || all.contains("אודם")
                || all.contains("ليبستيك")
                || all.contains("أودم")
                || all.contains("اودم");
        StringBuilder phrase = new StringBuilder();
        if (makeupPart) {
            phrase.append(makeupDesign
                    ? "تصميم المكياج"
                    : makeupPhoto ? "صورة مكياج"
                    : "مكياج");
        }
        if (lipstickPart) {
            if (phrase.length() > 0) phrase.append(' ');
            phrase.append(lipstickDesign
                    ? "تصميم أحمر الشفاه"
                    : lipstickPhoto ? "صورة أحمر شفاه"
                    : "أحمر شفاه");
        }
        if (phrase.length() == 0) return ar;
        String core = makeupSanitizeQuery(ar);
        StringBuilder kept = new StringBuilder();
        String[] toks = core.split("\\s+");
        for (int i = 0; i < toks.length; i++) {
            String tok = toks[i];
            if (tok.isEmpty() || tok.equals("روج")) {
                continue;
            }
            boolean marker = tok.equals("صورة")
                    || tok.equals("صور")
                    || tok.equals("تصميم")
                    || tok.equalsIgnoreCase("photo")
                    || tok.equalsIgnoreCase("photos")
                    || tok.equalsIgnoreCase("picture")
                    || tok.equalsIgnoreCase("pictures")
                    || tok.equalsIgnoreCase("design")
                    || tok.equals("תמונת")
                    || tok.equals("תמונות")
                    || tok.equals("עיצוב");
            if (marker && (makeupPhoto || lipstickPhoto
                    || makeupDesign || lipstickDesign)) {
                boolean prevOurs = i > 0
                        && toks[i - 1].equals("روج");
                boolean nextOurs = i + 1 < toks.length
                        && toks[i + 1].equals("روج");
                if (prevOurs || nextOurs) continue;
            }
            if (kept.length() > 0) kept.append(' ');
            kept.append(tok);
        }
        return (kept + " " + phrase).trim()
                .replaceAll("\\s+", " ");
    }

    private static String makeupCleanTitle(String title) {
        return makeupCanonicalForms(makeupStripSong(
                makeupStripPhoto(
                        makeupStripCredit(title))));
    }

    /** שער תוצאות אחיד לכל המשפחות כולל איפור
        (59.8 חיפוש). */
    static java.util.List<Song> makeupArabicOnly(
            java.util.List<Song> in, String arabicQuery,
            String rawQuery) {
        return familyArabicOnly(in, arabicQuery, rawQuery);
    }

    static int makeupAwareScore(Song s,
            String arabicQuery, String rawQuery) {
        return familyAwareScore(s, arabicQuery, rawQuery);
    }

    /** הצעות אחידות לכל המשפחות כולל איפור
        (59.8 חיפוש). */
    static java.util.List<String>
            makeupCleanSuggestions(
            java.util.List<String> raw, String query) {
        return familyCleanSuggestions(raw, query);
    }

    static boolean makeupPlaylistNoise(String title,
                                       String query) {
        return familyPlaylistNoise(title, query);
    }

    static boolean makeupPlaylistBelongs(String title,
            String uploader, String artistAr,
            String artistHe, boolean explicitMakeup) {
        return familyPlaylistBelongs(title, uploader,
                artistAr, artistHe, false, false, false,
                false, false, false, false, false, false,
                false, false, false, false, false, false,
                false, false, explicitMakeup);
    }

    // חיפוש בלבד (בלי פרסום/APK/שינוי גרסה): מגנטים
    // על שם הזמר — مغناطيس/مغناطيسات/المغناطيس/صورة
    // مغناطيس, magnet/magnets/magnet photo, מגנט/
    // מגנטים/במגנטים/המגנטים/תמונת מגנט כולל תחיליות
    // מחוברות וסמיכות (مغناطيس فيروز/מגנט מקרר) —
    // משפחה נפרדת (magnet) מכל 18 המשפחות הקודמות:
    // בקשה למגנטים לא מצילה איפור/מטרייה/תכשיטים/
    // בושם/אופנה וכו' ולהפך, ובקשה לשתי משפחות
    // שומרת את שתיהן. אחיד בשער/הצעות/אלבומים/
    // דף־זמר בכל כתב דרך פונקציות family למטה, בקשה
    // מפורשת בכל כתב נשמרת בין־כתבית ובין יחיד
    // לרבים, כוונות בלי ערבית מזויפת לכל צורה בנפרד,
    // קרדיט־עיצוב בשיר אמיתי עובר. מילה־בשיר:
    // مغناطيسي/مغناطيسية (תואר, جاذبية مغناطيسية),
    // magnetic/magnetism ו־מגנטי/מגנטית אינם מגנט
    // מסחרי ואינם בקשת מגנטים — לכן הבדיקה הערבית
    // מדויקת לטוקן, כי noiseWordHit תופס مغناطيسي
    // כ־مغناطيس. مغناطيس/magnet/מגנט חשופים הם
    // הצורה המסחרית. אינם גרסה קצרה, גם מגנט קצר/
    // مغناطيس قصير/short magnet כחפץ. גבולות כנים:
    // מגנטי כסמיכות (מגנטי מקרר) לא נסגר כי הוא גם
    // תואר־שיר, ו־مغانيط (רבים נדיר) לא נסגר.
    private static final String[][] MAGNET_CREDIT = {
        {"تصميم المغناطيسات", "المغناطيسات"},
        {"تصميم مغناطيسات", "مغناطيسات"},
        {"تصميم المغناطيس", "المغناطيس"},
        {"تصميم مغناطيس", "مغناطيس"},
        {"magnets design", "magnets"},
        {"magnet design", "magnet"},
        {"עיצוב המגנטים", "המגנטים"},
        {"עיצוב מגנטים", "מגנטים"},
        {"עיצוב המגנט", "המגנט"},
        {"עיצוב מגנט", "מגנט"}};
    private static final String[][] MAGNET_PHOTO = {
        {"صورة المغناطيسات", "المغناطيسات"},
        {"صور المغناطيسات", "المغناطيسات"},
        {"صورة مغناطيسات", "مغناطيسات"},
        {"صور مغناطيسات", "مغناطيسات"},
        {"صورة المغناطيس", "المغناطيس"},
        {"صور المغناطيس", "المغناطيس"},
        {"صورة مغناطيس", "مغناطيس"},
        {"صور مغناطيس", "مغناطيس"},
        {"magnets photos", "magnets"},
        {"magnets photo", "magnets"},
        {"magnets pictures", "magnets"},
        {"magnets picture", "magnets"},
        {"magnet photos", "magnet"},
        {"magnet photo", "magnet"},
        {"magnet pictures", "magnet"},
        {"magnet picture", "magnet"},
        {"תמונות המגנטים", "המגנטים"},
        {"תמונת המגנטים", "המגנטים"},
        {"תמונות מגנטים", "מגנטים"},
        {"תמונת מגנטים", "מגנטים"},
        {"תמונות המגנט", "המגנט"},
        {"תמונת המגנט", "המגנט"},
        {"תמונות מגנט", "מגנט"},
        {"תמונת מגנט", "מגנט"}};

    /** כותרת בלי קרדיט־עיצוב־מגנטים: הקרדיט אינו
        רעש, אבל רעש אחר באותה כותרת נשאר. */
    static String magnetStripCredit(String title) {
        String out = title == null ? "" : title;
        for (String[] p : MAGNET_CREDIT) {
            out = bagsReplacePhrase(out, p[0], " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** صورة مغناطيس/magnet photo/תמונת מגנט כצירוף
        אחד: מילה־תמונה צמודה אינה בקשת תמונות־בלבד. */
    static String magnetStripPhoto(String title) {
        String out = title == null ? "" : title;
        for (String[] p : MAGNET_PHOTO) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** مغناطيس/مغناطيسات כטוקן שלם עם תחיליות
        מחוברות בלבד (بالمغناطيس/والمغناطيسات/
        للمغناطيس): noiseWordHit היה תופס גם
        مغناطيسي/مغناطيسية, וזה תואר בשיר. */
    private static boolean magnetArabicHit(String text) {
        if (text == null) return false;
        for (String tok : Logic.normalizeArabicKey(text)
                .split("\\s+")) {
            for (String pre : new String[]{"وال", "بال",
                    "لل", "ول", "وب", "وبال", "ولل", "فال",
                    "ال", "و", "ب", "ل", "ف", ""}) {
                if (!tok.startsWith(pre)) continue;
                String rest = tok.substring(pre.length());
                for (String base : new String[]{
                        "مغناطيسات", "مغناطيس"}) {
                    if (!rest.startsWith(base)) continue;
                    String suf = rest.substring(
                            base.length());
                    for (String s : new String[]{"", "ها",
                            "هم", "هن", "نا", "كم", "كن",
                            "كما", "هما"}) {
                        if (suf.equals(s)) return true;
                    }
                }
            }
        }
        return false;
    }

    private static boolean magnetBaseHit(String text) {
        if (text == null || text.trim().isEmpty()) {
            return false;
        }
        // ערבית מדויקת למעלה (بالمغناطيس/مغناطيس
        // فيروز); مغناطيسي/مغناطيسية אינם כאן.
        if (magnetArabicHit(text)) return true;
        // לטינית בטוקן שלם בלבד: magnetic/magnetism
        // אינם magnet.
        if (hatLatinHit(text, "magnets", "magnet")) {
            return true;
        }
        // עברית כולל תחיליות מחוברות (במגנטים/
        // המגנטים/למגנט/והמגנט); מגנטי/מגנטית תואר
        // ואינם כאן. ם מנורמלת ל־מ במפתח העברי.
        String he = " " + Logic.normalizeHebrewKey(text)
                + " ";
        for (String base : new String[]{"מגנטימ",
                "מגנט"}) {
            for (String pre : new String[]{"", "ב", "ל",
                    "ה", "ו", "וב", "ול", "וה", "מ", "מה",
                    "ש", "בה", "לה", "שה", "ובה", "ולה"}) {
                if (he.contains(" " + pre + base + " ")) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean magnetFakeHit(String query) {
        if (query == null) return false;
        // הצורה שהמרת־השאילתה הישנה יצרה (magnet
        // חיפש ماجنيت, מגנטים חיפשו مجنطيم, במגנטים
        // بمجنطيم) כש־Net מקבל רק שאילתה מומרת
        // (הצעות): מזוהה כבקשה, לא מוצגת כערבית.
        // magnetic/מגנטי המומרות (ماجنيتيك/مجنطي)
        // אינן כאן: תואר בשיר אינו בקשת מגנטים.
        // טוקן שלם בלבד: noiseWordHit היה תופס גם
        // مجنطي (מגנטי, תואר) כ־مجنط.
        java.util.Set<String> toks =
                new java.util.HashSet<>(java.util.Arrays
                        .asList(Logic.normalizeArabicKey(
                                query).split("\\s+")));
        for (String fake : new String[]{"ماجنيتس",
                "ماجنيت"}) {
            if (toks.contains(fake)) return true;
        }
        for (String base : new String[]{"مجنطيم",
                "مجنط"}) {
            for (String pre : new String[]{"وبه",
                    "وله", "وب", "ول", "وه", "به", "له",
                    "شه", "ب", "ه", "ل", "و", "م", "مه",
                    "ش", ""}) {
                if (toks.contains(pre + base)) {
                    return true;
                }
            }
        }
        return false;
    }

    /** כותרת מגנטים (קרדיט־עיצוב לבדו אינו כותרת
        כזו; مغناطيسي/magnetic/מגנטי אינם כותרת כזו). */
    static boolean magnetTitleHit(String title) {
        return magnetBaseHit(magnetStripCredit(title));
    }

    /** בקשת מגנטים מפורשת בכל כתב, כולל צורת صورة X
        וקרדיט־עיצוב וצורה מזויפת מהמרה ישנה;
        magnetic/מגנטי לבדם אינם בקשה. */
    static boolean magnetExplicitQuery(String query) {
        if (query == null) return false;
        return magnetBaseHit(query)
                || magnetFakeHit(query);
    }

    static boolean magnetNoiseHit(String title,
                                  String query) {
        return magnetTitleHit(title)
                && !magnetExplicitQuery(query);
    }

    /** כל צורות המשפחה בכל כתב לצורה קנונית אחת
        (مغناطيس), כדי שכותרת בכתב אחר תתאים לבקשה
        מפורשת בין־כתבית, וצורה מזויפת הופכת לערבית
        אמיתית. טוקן שלם בלבד, כדי ש־مغناطيسي/
        magnetic/מגנטי לא ייפגעו. */
    private static String magnetCanonicalForms(
            String text) {
        String out = text == null ? "" : text;
        for (String form : new String[]{"magnets",
                "magnet"}) {
            out = bagsReplaceToken(out, form, "مغناطيس");
        }
        for (String base : new String[]{"מגנטים",
                "מגנט"}) {
            for (String pre : new String[]{"ובה",
                    "ולה", "וב", "ול", "וה", "בה", "לה",
                    "שה", "ב", "ל", "ה", "ו", "מה", "מ",
                    "ש", ""}) {
                out = bagsReplaceToken(out, pre + base,
                        "مغناطيس");
            }
        }
        // ערבית אמיתית, תחיליות מחוברות קודם; טוקן
        // שלם כדי ש־مغناطيسي לא יהפוך ל־مغناطيسي
        // שבור.
        for (String base : new String[]{"مغناطيسات",
                "مغناطيس"}) {
            for (String pre : new String[]{"وال",
                    "بال", "لل", "ول", "وب", "وبال",
                    "ولل", "فال", "ال", "و", "ب", "ل",
                    "ف", ""}) {
                out = bagsReplaceToken(out, pre + base,
                        "مغناطيس");
            }
        }
        for (String fake : new String[]{"ماجنيتس",
                "ماجنيت"}) {
            out = bagsReplaceToken(out, fake, "مغناطيس");
        }
        for (String base : new String[]{"مجنطيم",
                "مجنط"}) {
            for (String pre : new String[]{"وبه",
                    "وله", "وب", "ول", "وه", "به", "له",
                    "شه", "ب", "ه", "ل", "و", "مه", "م",
                    "ش", ""}) {
                out = bagsReplaceToken(out, pre + base,
                        "مغناطيس");
            }
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** שאילתה לבדיקות Logic: צירוף תמונת־/עיצוב־
        מגנטים הופך לבקשת המשפחה בלבד, כדי שלא יציל
        כותרת תמונות־בלבד/עיצוב־בלבד. */
    static String magnetSanitizeQuery(String query) {
        String out = query == null ? "" : query;
        out = magnetStripPhoto(out);
        for (String[] p : MAGNET_CREDIT) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        return magnetCanonicalForms(out);
    }

    /** כוונת חיפוש בערבית אמיתית, בלי תעתיק מזויף,
        לכל צורה בנפרד: magnet/מגנט→مغناطيس,
        magnets/מגנטים→مغناطيسات, magnet photo/תמונת
        מגנט→صورة مغناطيس, magnets photo/תמונת
        מגנטים→صورة مغناطيسات, magnet design/עיצוב
        מגנט→تصميم المغناطيس, magnets design/עיצוב
        מגנטים→تصميم المغناطيسات. שם הזמר מההמרה
        הקיימת נשמר; רק צורת המגנטים מוחלפת, וצורת
        صورة/تصميم של משפחה אחרת לא נמחקת. */
    static String magnetQueryToArabic(String rawQuery,
                                      String arabicQuery) {
        String ar = arabicQuery == null ? "" : arabicQuery;
        String raw = rawQuery == null ? "" : rawQuery;
        if (!magnetExplicitQuery(raw)
                && !magnetExplicitQuery(ar)) {
            return ar;
        }
        String all = raw + " " + ar;
        String low = all.toLowerCase();
        boolean plural = hatLatinHit(all, "magnets")
                || magnetArabicHit(all)
                    && all.contains("مغناطيسات")
                || all.contains("ماجنيتس")
                || all.contains("مجنطيم")
                || all.contains("מגנטים");
        boolean design = false;
        for (String[] p : MAGNET_CREDIT) {
            if (low.contains(p[0].toLowerCase())
                    || all.contains(p[0])) {
                design = true; break;
            }
        }
        boolean photo = false;
        if (!design) {
            for (String[] p : MAGNET_PHOTO) {
                if (low.contains(p[0].toLowerCase())
                        || all.contains(p[0])) {
                    photo = true; break;
                }
            }
        }
        String base = plural ? "مغناطيسات" : "مغناطيس";
        String definite = plural ? "المغناطيسات"
                : "المغناطيس";
        String phrase = design
                ? "تصميم " + definite
                : photo ? "صورة " + base : base;
        String core = magnetSanitizeQuery(ar);
        StringBuilder kept = new StringBuilder();
        String[] toks = core.split("\\s+");
        for (int i = 0; i < toks.length; i++) {
            String tok = toks[i];
            if (tok.isEmpty() || tok.equals("مغناطيس")) {
                continue;
            }
            boolean marker = tok.equals("صورة")
                    || tok.equals("صور")
                    || tok.equals("تصميم")
                    || tok.equalsIgnoreCase("photo")
                    || tok.equalsIgnoreCase("photos")
                    || tok.equalsIgnoreCase("picture")
                    || tok.equalsIgnoreCase("pictures")
                    || tok.equalsIgnoreCase("design")
                    || tok.equals("תמונת")
                    || tok.equals("תמונות")
                    || tok.equals("עיצוב");
            if (marker && (photo || design)) {
                boolean prevOurs = i > 0
                        && toks[i - 1].equals("مغناطيس");
                boolean nextOurs = i + 1 < toks.length
                        && toks[i + 1].equals("مغناطيس");
                if (prevOurs || nextOurs) continue;
            }
            if (kept.length() > 0) kept.append(' ');
            kept.append(tok);
        }
        return (kept + " " + phrase).trim()
                .replaceAll("\\s+", " ");
    }

    private static String magnetCleanTitle(String title) {
        return magnetStripPhoto(magnetStripCredit(title));
    }

    /** שער תוצאות אחיד לכל המשפחות כולל מגנטים
        (חיפוש בלבד). */
    static java.util.List<Song> magnetArabicOnly(
            java.util.List<Song> in, String arabicQuery,
            String rawQuery) {
        return familyArabicOnly(in, arabicQuery, rawQuery);
    }

    static int magnetAwareScore(Song s,
            String arabicQuery, String rawQuery) {
        return familyAwareScore(s, arabicQuery, rawQuery);
    }

    /** הצעות אחידות לכל המשפחות כולל מגנטים
        (חיפוש בלבד). */
    static java.util.List<String>
            magnetCleanSuggestions(
            java.util.List<String> raw, String query) {
        return familyCleanSuggestions(raw, query);
    }

    static boolean magnetPlaylistNoise(String title,
                                       String query) {
        return familyPlaylistNoise(title, query);
    }

    static boolean magnetPlaylistBelongs(String title,
            String uploader, String artistAr,
            String artistHe, boolean explicitMagnet) {
        return familyPlaylistBelongs(title, uploader,
                artistAr, artistHe, false, false, false,
                false, false, false, false, false, false,
                false, false, false, false, false, false,
                false, false, false, explicitMagnet);
    }


    // חיפוש בלבד (60.0, בלי פרסום/APK/שינוי גרסה):
    // נרות על שם הזמר — שمعة/شموع/الشمعة/الشموع/صورة
    // شمعة/شموع معطرة, candle/candles/candle photo/
    // scented candles, נר/נרות/בנרות/הנרות/תמונת נר
    // כולל תחיליות מחוברות וסמיכות (شمعة فيروز/
    // شموع فيروز/נרות שבת) — משפחה נפרדת (candle)
    // מכל 19 המשפחות הקודמות עד מגנטים: בקשה לנרות
    // לא מצילה מגנטים/איפור/מטרייה/תכשיטים/בושם/
    // אופנה וכו' ולהפך, ובקשה לשתי משפחות שומרת את
    // שתיהן. אחיד בשער/הצעות/אלבומים/דף־זמר בכל כתב
    // דרך פונקציות family למטה, בקשה מפורשת בכל כתב
    // נשמרת בין־כתבית ובין יחיד לרבים, כוונות בלי
    // ערבית מזויפת לכל צורה בנפרד, קרדיט־עיצוב בשיר
    // אמיתי עובר. מילה־בשיר/צירוף לגיטימי: ضوء
    // الشمعة/على ضوء الشموع/نور الشموع/لهب الشمعة/
    // شمعة العمر, candlelight/candle in the wind/
    // light a candle, אור הנרות/לאור הנרות/נר דולק,
    // וגם شمع/شمع العسل (שעווה), שمعتي/שموعها
    // (כינוי שייכות), كالشمعة (דימוי), נרי/נרותי
    // אינם נרות מסחריים ואינם בקשת נרות — לכן
    // הבדיקה הערבית מדויקת לטוקן בלי סיומת שייכות
    // ובלי תחילית כ־. شمعدان/candlestick/
    // candleholder/פמוטים הם משפחה נפרדת למטה
    // (60.1), ובקשת נרות לא מצילה אותם ולהפך.
    // שمعة/candle/נר חשופים מחוץ לצירופים המוכרים
    // הם הצורה המסחרית. אינם גרסה קצרה, גם נר קצר/
    // شمعة قصيرة/شموع قصيرة/short candle כמוצר.
    // גבול כן: شمعة חשופה כשם־שיר בלי צירוף מוכר
    // תידחה כרעש בלי בקשה מפורשת.
    private static final String[][] CANDLE_CREDIT = {
        {"تصميم الشموع", "الشموع"},
        {"تصميم شموع", "شموع"},
        {"تصميم الشمعة", "الشمعة"},
        {"تصميم شمعة", "شمعة"},
        {"candles design", "candles"},
        {"candle design", "candle"},
        {"עיצוב הנרות", "הנרות"},
        {"עיצוב נרות", "נרות"},
        {"עיצוב הנר", "הנר"},
        {"עיצוב נר", "נר"}};
    private static final String[][] CANDLE_PHOTO = {
        {"صورة الشموع", "الشموع"},
        {"صور الشموع", "الشموع"},
        {"صورة شموع", "شموع"},
        {"صور شموع", "شموع"},
        {"صورة الشمعة", "الشمعة"},
        {"صور الشمعة", "الشمعة"},
        {"صورة شمعة", "شمعة"},
        {"صور شمعة", "شمعة"},
        {"candles photos", "candles"},
        {"candles photo", "candles"},
        {"candles pictures", "candles"},
        {"candles picture", "candles"},
        {"candle photos", "candle"},
        {"candle photo", "candle"},
        {"candle pictures", "candle"},
        {"candle picture", "candle"},
        {"תמונות הנרות", "הנרות"},
        {"תמונת הנרות", "הנרות"},
        {"תמונות נרות", "נרות"},
        {"תמונת נרות", "נרות"},
        {"תמונות הנר", "הנר"},
        {"תמונת הנר", "הנר"},
        {"תמונות נר", "נר"},
        {"תמונת נר", "נר"}};
    // צירוף־שיר/לגיטימי, לא נרות מסחריים, וצורותיו
    // המומרות (كاندليت/لاور شموع/اور هنروت) בשאילתה
    // מומרת בלבד.
    private static final String[] CANDLE_SONG = {
        "على ضوء الشموع", "على ضوء الشمعة",
        "ضوء الشموع", "ضوء الشمعة", "ضوء شموع",
        "ضوء شمعة", "نور الشموع", "نور الشمعة",
        "لهب الشموع", "لهب الشمعة", "شمعة العمر",
        "شموع العمر", "أطفئ الشمعة", "اطفئ الشمعة",
        "أطفأت الشمعة", "اطفات الشمعة",
        "by candlelight", "candlelight",
        "candle in the wind", "light a candle",
        "light the candle", "blow out the candles",
        "blow out the candle", "לאור הנרות",
        "לאור נרות", "לאור הנר", "לאור נר",
        "אור הנרות", "אור נרות", "אור הנר", "אור נר",
        "נרות דולקים", "נר דולק", "بي كاندليت",
        "كاندليت", "لاور شموع", "لاور الشموع",
        "لاور شمعة", "اور شموع", "اور شمعة",
        "لاور هنروت", "اور هنروت", "لاور نروت",
        "اور نروت", "لاور هنر", "اور هنر",
        "لاور نر", "اور نر", "شمعة دولك",
        "شموع دولكيم"};

    /** כותרת בלי קרדיט־עיצוב־נרות: הקרדיט אינו
        רעש, אבל רעש אחר באותה כותרת נשאר. */
    static String candleStripCredit(String title) {
        String out = title == null ? "" : title;
        for (String[] p : CANDLE_CREDIT) {
            out = bagsReplacePhrase(out, p[0], " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** صورة شمعة/candle photo/תמונת נר כצירוף אחד:
        מילה־תמונה צמודה אינה בקשת תמונות־בלבד. */
    static String candleStripPhoto(String title) {
        String out = title == null ? "" : title;
        for (String[] p : CANDLE_PHOTO) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** בלי צירוף־השיר: ضوء الشمعة/candlelight/
        לאור הנרות לבדם אינם נרות מסחריים ואינם
        בקשת נרות. */
    static String candleStripSong(String title) {
        String out = title == null ? "" : title;
        for (String p : CANDLE_SONG) {
            out = bagsReplacePhrase(out, p, " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    static boolean candleSongPhraseHit(String title) {
        if (title == null) return false;
        return !candleStripSong(title).equalsIgnoreCase(
                title.trim().replaceAll("\\s+", " "));
    }

    /** شمعة/شموع כטוקן שלם עם תחיליות מחוברות בלבד
        (بالشمعة/والشموع/للشمعة), בלי סיומת שייכות
        (شمعتي/شموعها מילה בשיר) ובלי ك־ דימוי
        (كالشمعة). בסיסים מנורמלים: شمعة=شمعه. */
    private static boolean candleArabicBaseHit(
            String text, String... bases) {
        if (text == null) return false;
        for (String tok : Logic.normalizeArabicKey(text)
                .split("\\s+")) {
            for (String pre : new String[]{"وال", "بال",
                    "لل", "ول", "وب", "وبال", "ولل", "فال",
                    "ال", "و", "ب", "ل", "ف", ""}) {
                if (!tok.startsWith(pre)) continue;
                String rest = tok.substring(pre.length());
                for (String base : bases) {
                    if (rest.equals(base)) return true;
                }
            }
        }
        return false;
    }

    private static boolean candleArabicHit(String text) {
        return candleArabicBaseHit(text, "شموعات",
                "شموع", "شمعات", "شمعتين", "شمعتان",
                "شمعه");
    }

    private static boolean candleHebrewFormHit(
            String text, String base) {
        if (text == null) return false;
        java.util.Set<String> toks =
                new java.util.HashSet<>(java.util.Arrays
                        .asList(Logic.normalizeHebrewKey(
                                text).split("\\s+")));
        for (String pre : new String[]{"ובה", "ולה",
                "וב", "ול", "וה", "בה", "לה", "שה", "ב",
                "ל", "ה", "ו", "מה", "מ", "ש", ""}) {
            if (toks.contains(pre + base)) return true;
        }
        return false;
    }

    private static boolean candleBaseHit(String text) {
        if (text == null || text.trim().isEmpty()) {
            return false;
        }
        String clean = candleStripSong(text);
        // candle holder/stick ו־حامل الشموع הם
        // פמוטים (משפחה נפרדת למטה), לא נרות:
        // הצירוף מוסר כאן כדי שבקשת פמוטים לא
        // תהיה בקשת נרות ולהפך, כולל צורתו
        // המומרת הישנה (شمعة هولدير/ستيكك).
        for (String p : new String[]{
                // מעמד־נרות (60.2) הוא משפחת מנורה,
                // לא נרות: candle stand/מעמד נרות/
                // قاعدة الشموع מוסרים כאן כדי שבקשת
                // מעמד לא תהיה בקשת נרות ולהפך
                "candle holder stands",
                "candle holder stand",
                "candle stands", "candle stand",
                "قواعد الشموع", "قاعدة الشموع",
                "قواعد شموع", "قاعدة شموع",
                "מעמדי נרות", "מעמדי לנרות",
                "מעמד נרות", "מעמד לנרות",
                "מעמד הנרות", "מעמד נר", "מעמד לנר",
                "شمعة ستاندس", "شمعة ستاند",
                "معمد شموع",
                "candle holders", "candle holder",
                "candle sticks", "candle stick",
                "حاملات الشموع", "حاملة الشموع",
                "حامل الشموع", "حامل شموع",
                "شمعة هولديرس", "شمعة هولدير",
                "شمعة ستيككس", "شمعة ستيكك"}) {
            clean = bagsReplacePhrase(clean, p, " ");
        }
        // ערבית מדויקת למעלה (بالشمعة/شمعة فيروز/
        // شموع معطرة); שمع/شمعدان/شمعتي אינם כאן.
        if (candleArabicHit(clean)) return true;
        // לטינית בטוקן שלם בלבד: candlelight/
        // candlestick/candleholder אינם candle.
        if (hatLatinHit(clean, "candles", "candle")) {
            return true;
        }
        // עברית כולל תחיליות מחוברות (בנרות/הנרות/
        // לנר/והנרות); נרי/נרותי אינם כאן.
        return candleHebrewFormHit(clean, "נרות")
                || candleHebrewFormHit(clean, "נר");
    }

    private static boolean candleFakeFormHit(
            String query, String base) {
        if (query == null) return false;
        java.util.Set<String> toks =
                new java.util.HashSet<>(java.util.Arrays
                        .asList(Logic.normalizeArabicKey(
                                query).split("\\s+")));
        for (String pre : new String[]{"وبه", "وله",
                "وب", "ول", "وه", "به", "له", "شه", "ب",
                "ه", "ل", "و", "م", "مه", "ش", ""}) {
            if (toks.contains(pre + base)) return true;
        }
        return false;
    }

    private static boolean candleFakeHit(String query) {
        if (query == null) return false;
        // הצורה שהמרת־השאילתה הישנה יצרה (candle
        // חיפש كاندل, נרות חיפשו نروت, בנרות بنروت)
        // כש־Net מקבל רק שאילתה מומרת (הצעות):
        // מזוהה כבקשה, לא מוצגת כערבית. candlelight
        // המומרת (كاندليت) וצירוף־שיר מומר הוסרו
        // למעלה ואינם בקשה. טוקן שלם בלבד.
        String clean = candleStripSong(query);
        java.util.Set<String> toks =
                new java.util.HashSet<>(java.util.Arrays
                        .asList(Logic.normalizeArabicKey(
                                clean).split("\\s+")));
        if (toks.contains("كاندلس")
                || toks.contains("كاندل")) {
            return true;
        }
        return candleFakeFormHit(clean, "نروت")
                || candleFakeFormHit(clean, "نر");
    }

    /** כותרת נרות (קרדיט־עיצוב או צירוף־שיר לבדם
        אינם כותרת כזו). */
    static boolean candleTitleHit(String title) {
        return candleBaseHit(candleStripCredit(title));
    }

    /** בקשת נרות מפורשת בכל כתב, כולל צורת صورة X
        וקרדיט־עיצוב וצורה מזויפת מהמרה ישנה;
        ضوء الشمعة/candlelight/לאור הנרות לבדם אינם
        בקשה. */
    static boolean candleExplicitQuery(String query) {
        if (query == null) return false;
        return candleBaseHit(query)
                || candleFakeHit(query);
    }

    /** שאילתה גולמית שהיא רק צירוף־שיר (ضوء
        الشمعة/candlelight/לאור הנרות): ההמרה שלה
        אינה בקשת נרות מסחריים ולא מצילה כותרת. */
    private static boolean candleSongOnlyQuery(
            String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return false;
        }
        String stripped = candleStripSong(raw);
        if (candleExplicitQuery(stripped)) return false;
        return !stripped.equalsIgnoreCase(
                raw.trim().replaceAll("\\s+", " "));
    }

    static boolean candleNoiseHit(String title,
                                  String query) {
        return candleTitleHit(title)
                && !(candleExplicitQuery(query)
                    && !candleSongOnlyQuery(query));
    }

    /** כל צורות המשפחה בכל כתב לצורה קנונית אחת
        (شمعة), כדי שכותרת בכתב אחר תתאים לבקשה
        מפורשת בין־כתבית ובין יחיד לרבים, וצורה
        מזויפת הופכת לערבית אמיתית. טוקן שלם בלבד,
        כדי ש־candlelight/شمعتي/נרי לא ייפגעו. */
    private static String candleCanonicalForms(
            String text) {
        String out = text == null ? "" : text;
        for (String form : new String[]{"candles",
                "candle"}) {
            out = bagsReplaceToken(out, form, "شمعة");
        }
        for (String base : new String[]{"נרות", "נר"}) {
            for (String pre : new String[]{"ובה",
                    "ולה", "וב", "ול", "וה", "בה", "לה",
                    "שה", "ב", "ל", "ה", "ו", "מה", "מ",
                    "ש", ""}) {
                out = bagsReplaceToken(out, pre + base,
                        "شمعة");
            }
        }
        for (String base : new String[]{"شموعات",
                "شموع", "شمعات", "شمعتين", "شمعتان",
                "شمعة"}) {
            for (String pre : new String[]{"وال",
                    "بال", "لل", "ول", "وب", "وبال",
                    "ولل", "فال", "ال", "و", "ب", "ل",
                    "ف", ""}) {
                out = bagsReplaceToken(out, pre + base,
                        "شمعة");
            }
        }
        for (String fake : new String[]{"كاندلس",
                "كاندل"}) {
            out = bagsReplaceToken(out, fake, "شمعة");
        }
        for (String base : new String[]{"نروت", "نر"}) {
            for (String pre : new String[]{"وبه",
                    "وله", "وب", "ول", "وه", "به", "له",
                    "شه", "ب", "ه", "ل", "و", "مه", "م",
                    "ش", ""}) {
                out = bagsReplaceToken(out, pre + base,
                        "شمعة");
            }
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** שאילתה לבדיקות Logic: צירוף תמונת־/עיצוב־
        נרות הופך לבקשת המשפחה בלבד, כדי שלא יציל
        כותרת תמונות־בלבד/עיצוב־בלבד; צירוף־שיר
        מוסר כדי שלא יהפוך לבקשה מסחרית. */
    static String candleSanitizeQuery(String query) {
        String out = query == null ? "" : query;
        out = candleStripSong(out);
        // מעמד־נרות אינו נרות גם בסניטציה, כדי
        // שבקשת מעמד+נרות תשמור את שתיהן
        for (String p : new String[]{
                "candle holder stands",
                "candle holder stand",
                "candle stands", "candle stand",
                "قواعد الشموع", "قاعدة الشموع",
                "قواعد شموع", "قاعدة شموع",
                "מעמדי נרות", "מעמד נרות",
                "מעמד לנרות", "מעמד הנרות",
                "מעמד נר", "מעמד לנר",
                "معمد شموع"}) {
            out = bagsReplacePhrase(out, p, " ");
        }
        out = candleStripPhoto(out);
        for (String[] p : CANDLE_CREDIT) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        return candleCanonicalForms(out);
    }

    /** כוונת חיפוש בערבית אמיתית, בלי תעתיק מזויף,
        לכל צורה בנפרד: candle/נר→شمعة,
        candles/נרות→شموع, candle photo/תמונת
        נר→صورة شمعة, candles photo/תמונת
        נרות→صورة شموع, candle design/עיצוב
        נר→تصميم الشمعة, candles design/עיצוב
        נרות→تصميم الشموع; יחיד ורבים יחד שומרים את
        שניהם. שם הזמר מההמרה הקיימת נשמר; רק צורת
        הנרות מוחלפת, וצורת صورة/تصميم של משפחה
        אחרת לא נמחקת. צירוף־שיר לבדו אינו כוונת
        נרות. */
    static String candleQueryToArabic(String rawQuery,
                                      String arabicQuery) {
        String ar = arabicQuery == null ? "" : arabicQuery;
        String raw = rawQuery == null ? "" : rawQuery;
        if (candleSongOnlyQuery(raw)) {
            // צירוף־שיר בערבית (ضوء الشمعة) נשאר כפי
            // שהוא; צירוף לטיני/עברי שהמרת Logic
            // הפכה ל־شمعة/شموع חשופות (candle in
            // the wind/לאור הנרות) לא יהפוך לבקשת
            // נרות מסחריים.
            if (raw.contains("شمعة")
                    || raw.contains("شموع")
                    || raw.contains("شمعات")
                    || candleSongPhraseHit(ar)) {
                return ar;
            }
            String out = ar;
            for (String form : new String[]{"شموعات",
                    "شموع", "شمعات", "شمعة", "كاندلس",
                    "كاندل", "نروت", "نر"}) {
                out = bagsReplaceToken(out, form, " ");
            }
            return out.replaceAll("\\s+", " ").trim();
        }
        if (!candleExplicitQuery(raw)
                && !candleExplicitQuery(ar)) {
            return ar;
        }
        String all = candleStripSong(raw + " " + ar);
        // candle stand/מעמד נרות אינם candle
        // בכוונת נרות (משפחת מנורה, 60.2)
        for (String p : new String[]{
                "candle holder stands",
                "candle holder stand",
                "candle stands", "candle stand",
                "قواعد الشموع", "قاعدة الشموع",
                "מעמדי נרות", "מעמד נרות",
                "מעמד לנרות", "معمد شموع"}) {
            all = bagsReplacePhrase(all, p, " ");
        }
        String low = all.toLowerCase();
        boolean design = false;
        for (String[] p : CANDLE_CREDIT) {
            if (low.contains(p[0].toLowerCase())
                    || all.contains(p[0])) {
                design = true; break;
            }
        }
        boolean photo = false;
        if (!design) {
            for (String[] p : CANDLE_PHOTO) {
                if (low.contains(p[0].toLowerCase())
                        || all.contains(p[0])) {
                    photo = true; break;
                }
            }
        }
        boolean singular = hatLatinHit(all, "candle")
                || candleArabicBaseHit(all, "شمعه")
                || candleHebrewFormHit(all, "נר")
                || candleFakeFormHit(all, "كاندل")
                || candleFakeFormHit(all, "نر");
        boolean plural = hatLatinHit(all, "candles")
                || candleArabicBaseHit(all, "شموعات",
                    "شموع", "شمعات", "شمعتين", "شمعتان")
                || candleHebrewFormHit(all, "נרות")
                || candleFakeFormHit(all, "كاندلس")
                || candleFakeFormHit(all, "نروت");
        if (!singular && !plural) plural = true;
        StringBuilder phrase = new StringBuilder();
        if (singular) {
            phrase.append(design ? "تصميم الشمعة"
                    : photo ? "صورة شمعة" : "شمعة");
        }
        if (plural) {
            if (phrase.length() > 0) phrase.append(' ');
            phrase.append(design ? "تصميم الشموع"
                    : photo ? "صورة شموع" : "شموع");
        }
        String core = candleSanitizeQuery(ar);
        StringBuilder kept = new StringBuilder();
        String[] toks = core.split("\\s+");
        for (int i = 0; i < toks.length; i++) {
            String tok = toks[i];
            if (tok.isEmpty() || tok.equals("شمعة")) {
                continue;
            }
            boolean marker = tok.equals("صورة")
                    || tok.equals("صور")
                    || tok.equals("تصميم")
                    || tok.equalsIgnoreCase("photo")
                    || tok.equalsIgnoreCase("photos")
                    || tok.equalsIgnoreCase("picture")
                    || tok.equalsIgnoreCase("pictures")
                    || tok.equalsIgnoreCase("design")
                    || tok.equals("תמונת")
                    || tok.equals("תמונות")
                    || tok.equals("עיצוב");
            if (marker && (photo || design)) {
                boolean prevOurs = i > 0
                        && toks[i - 1].equals("شمعة");
                boolean nextOurs = i + 1 < toks.length
                        && toks[i + 1].equals("شمعة");
                if (prevOurs || nextOurs) continue;
            }
            if (kept.length() > 0) kept.append(' ');
            kept.append(tok);
        }
        return (kept + " " + phrase).trim()
                .replaceAll("\\s+", " ");
    }

    private static String candleCleanTitle(String title) {
        return candleStripSong(candleStripPhoto(
                candleStripCredit(title)));
    }

    /** שער תוצאות אחיד לכל המשפחות כולל נרות
        (חיפוש בלבד). */
    static java.util.List<Song> candleArabicOnly(
            java.util.List<Song> in, String arabicQuery,
            String rawQuery) {
        return familyArabicOnly(in, arabicQuery, rawQuery);
    }

    static int candleAwareScore(Song s,
            String arabicQuery, String rawQuery) {
        return familyAwareScore(s, arabicQuery, rawQuery);
    }

    /** הצעות אחידות לכל המשפחות כולל נרות
        (חיפוש בלבד). */
    static java.util.List<String>
            candleCleanSuggestions(
            java.util.List<String> raw, String query) {
        return familyCleanSuggestions(raw, query);
    }

    static boolean candlePlaylistNoise(String title,
                                       String query) {
        return familyPlaylistNoise(title, query);
    }

    static boolean candlePlaylistBelongs(String title,
            String uploader, String artistAr,
            String artistHe, boolean explicitCandle) {
        return familyPlaylistBelongs(title, uploader,
                artistAr, artistHe, false, false, false,
                false, false, false, false, false, false,
                false, false, false, false, false, false,
                false, false, false, false, explicitCandle);
    }

    // חיפוש בלבד (60.1, בלי פרסום/APK/שינוי גרסה):
    // פמוטים על שם הזמר — شمعدان/شمعدانات/الشمعدان/
    // الشمعدانات/صورة شمعدان/حامل الشموع,
    // candlestick/candlesticks/candleholder/
    // candleholders/candle holder/candlestick
    // photo, פמוט/פמוטים/בפמוטים/הפמוטים/פמוטי שבת/
    // תמונת פמוט כולל תחיליות מחוברות וסמיכות
    // (شمعدان فيروز/شمعدان فضة/פמוטי כסף) — משפחה
    // נפרדת (candlestick) מכל 20 המשפחות הקודמות
    // עד נרות: בקשה לפמוטים לא מצילה נרות/מגנטים/
    // איפור/מטרייה/תכשיטים/בושם/אופנה וכו' ולהפך,
    // ובקשה לשתי משפחות שומרת את שתיהן. אחיד
    // בשער/הצעות/אלבומים/דף־זמר בכל כתב דרך
    // פונקציות family למטה, בקשה מפורשת בכל כתב
    // נשמרת בין־כתבית ובין יחיד לרבים, כוונות בלי
    // ערבית מזויפת לכל צורה בנפרד, קרדיט־עיצוב
    // בשיר אמיתי עובר. מילה־בשיר/צירוף לגיטימי:
    // صانع الشمعدان/candlestick maker/יצרן פמוטים,
    // شمعداني/شمعدانها (כינוי שייכות), كالشمعدان
    // (דימוי) אינם פמוטים מסחריים ואינם בקשת
    // פמוטים — לכן הבדיקה הערבית מדויקת לטוקן בלי
    // סיומת שייכות ובלי תחילית כ־. شمعدان/
    // candlestick/פמוט חשופים מחוץ לצירופים
    // המוכרים הם הצורה המסחרית. אינם גרסה קצרה,
    // גם פמוט קצר/شمعدان قصير/short candlestick
    // כמוצר. גבולות כנים: פמוטי חשופה יכולה להיות
    // גם כינוי שייכות (הפמוט שלי) ונסגרת כסמיכות
    // מסחרית, ו־شمعدان חשופה כשם־שיר בלי צירוף
    // מוכר תידחה כרעש בלי בקשה מפורשת.
    private static final String[][] CANDLESTICK_CREDIT = {
        {"تصميم الشمعدانات", "الشمعدانات"},
        {"تصميم شمعدانات", "شمعدانات"},
        {"تصميم الشمعدان", "الشمعدان"},
        {"تصميم شمعدان", "شمعدان"},
        {"تصميم حاملات الشموع", "حاملات الشموع"},
        {"تصميم حامل الشموع", "حامل الشموع"},
        {"candlesticks design", "candlesticks"},
        {"candlestick design", "candlestick"},
        {"candleholders design", "candleholders"},
        {"candleholder design", "candleholder"},
        {"candle holders design", "candle holders"},
        {"candle holder design", "candle holder"},
        {"candle sticks design", "candle sticks"},
        {"candle stick design", "candle stick"},
        {"עיצוב הפמוטים", "הפמוטים"},
        {"עיצוב פמוטים", "פמוטים"},
        {"עיצוב הפמוט", "הפמוט"},
        {"עיצוב פמוט", "פמוט"}};
    private static final String[][] CANDLESTICK_PHOTO = {
        {"صورة الشمعدانات", "الشمعدانات"},
        {"صور الشمعدانات", "الشمعدانات"},
        {"صورة شمعدانات", "شمعدانات"},
        {"صور شمعدانات", "شمعدانات"},
        {"صورة الشمعدان", "الشمعدان"},
        {"صور الشمعدان", "الشمعدان"},
        {"صورة شمعدان", "شمعدان"},
        {"صور شمعدان", "شمعدان"},
        {"صورة حاملات الشموع", "حاملات الشموع"},
        {"صور حاملات الشموع", "حاملات الشموع"},
        {"صورة حامل الشموع", "حامل الشموع"},
        {"صور حامل الشموع", "حامل الشموع"},
        {"candlesticks photos", "candlesticks"},
        {"candlesticks photo", "candlesticks"},
        {"candlesticks pictures", "candlesticks"},
        {"candlesticks picture", "candlesticks"},
        {"candlestick photos", "candlestick"},
        {"candlestick photo", "candlestick"},
        {"candlestick pictures", "candlestick"},
        {"candlestick picture", "candlestick"},
        {"candleholders photos", "candleholders"},
        {"candleholders photo", "candleholders"},
        {"candleholders pictures", "candleholders"},
        {"candleholders picture", "candleholders"},
        {"candleholder photos", "candleholder"},
        {"candleholder photo", "candleholder"},
        {"candleholder pictures", "candleholder"},
        {"candleholder picture", "candleholder"},
        {"candle holders photo", "candle holders"},
        {"candle holder photo", "candle holder"},
        {"candle sticks photo", "candle sticks"},
        {"candle stick photo", "candle stick"},
        {"תמונות הפמוטים", "הפמוטים"},
        {"תמונת הפמוטים", "הפמוטים"},
        {"תמונות פמוטים", "פמוטים"},
        {"תמונת פמוטים", "פמוטים"},
        {"תמונות הפמוט", "הפמוט"},
        {"תמונת הפמוט", "הפמוט"},
        {"תמונות פמוט", "פמוט"},
        {"תמונת פמוט", "פמוט"}};
    // צירוף־שיר/לגיטימי, לא פמוטים מסחריים,
    // וצורותיו המומרות (كاندليستيكك ماكير/شمعدان
    // ماكير/يصرن فموطيم) בשאילתה מומרת בלבד.
    private static final String[] CANDLESTICK_SONG = {
        "صانع الشمعدانات", "صانع شمعدانات",
        "صانع الشمعدان", "صانع شمعدان",
        "صانعة الشمعدانات", "صانعة الشمعدان",
        "candlestick maker", "candlesticks maker",
        "candleholder maker", "candleholders maker",
        "יצרנית הפמוטים", "יצרנית פמוטים",
        "יצרן הפמוטים", "יצרן פמוטים",
        "יצרן הפמוט", "יצרן פמוט",
        "كاندليستيكك ماكير", "شمعدان ماكير",
        "الشمعدان ماكير", "يصرنيت فموطيم",
        "يصرن فموطيم"};

    /** כותרת בלי קרדיט־עיצוב־פמוטים: הקרדיט אינו
        רעש, אבל רעש אחר באותה כותרת נשאר. */
    static String candlestickStripCredit(String title) {
        String out = title == null ? "" : title;
        for (String[] p : CANDLESTICK_CREDIT) {
            out = bagsReplacePhrase(out, p[0], " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** صورة شمعدان/candlestick photo/תמונת פמוט
        כצירוף אחד: מילה־תמונה צמודה אינה בקשת
        תמונות־בלבד. */
    static String candlestickStripPhoto(String title) {
        String out = title == null ? "" : title;
        for (String[] p : CANDLESTICK_PHOTO) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** בלי צירוף־השיר: صانع الشمعدان/candlestick
        maker/יצרן פמוטים לבדם אינם פמוטים מסחריים
        ואינם בקשת פמוטים. */
    static String candlestickStripSong(String title) {
        String out = title == null ? "" : title;
        for (String p : CANDLESTICK_SONG) {
            out = bagsReplacePhrase(out, p, " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    static boolean candlestickSongPhraseHit(String title) {
        if (title == null) return false;
        return !candlestickStripSong(title).equalsIgnoreCase(
                title.trim().replaceAll("\\s+", " "));
    }

    /** شمعدان/شمعدانات כטוקן שלם עם תחיליות
        מחוברות בלבד (بالشمعدان/والشمعدانات/
        للشمعدان), בלי סיומת שייכות (شمعداني/
        شمعدانها מילה בשיר) ובלי כ־ דימוי
        (كالشمعدان). */
    private static boolean candlestickArabicBaseHit(
            String text, String... bases) {
        if (text == null) return false;
        for (String tok : Logic.normalizeArabicKey(text)
                .split("\\s+")) {
            for (String pre : new String[]{"وال", "بال",
                    "لل", "ول", "وب", "وبال", "ولل", "فال",
                    "ال", "و", "ب", "ل", "ف", ""}) {
                if (!tok.startsWith(pre)) continue;
                String rest = tok.substring(pre.length());
                for (String base : bases) {
                    if (rest.equals(base)) return true;
                }
            }
        }
        return false;
    }

    private static boolean candlestickArabicHit(
            String text) {
        return candlestickArabicBaseHit(text,
                "شمعدانات", "شمعدان");
    }

    /** حامل الشموع/حاملات الشموع כצירוף אחד:
        شموع כאן חלק מהפמוט, לא בקשת נרות. */
    private static boolean candlestickHolderPhraseHit(
            String text, boolean pluralOnly) {
        if (text == null) return false;
        String[] phrases = pluralOnly
                ? new String[]{"حاملات الشموع",
                    "حاملات شموع"}
                : new String[]{"حاملات الشموع",
                    "حاملات شموع", "حاملة الشموع",
                    "حاملة شموع", "حامل الشموع",
                    "حامل شموع"};
        for (String p : phrases) {
            if (!bagsReplacePhrase(text, p, " ")
                    .equals(text)) {
                return true;
            }
        }
        return false;
    }

    private static boolean candlestickHebrewFormHit(
            String text, String base) {
        if (text == null) return false;
        java.util.Set<String> toks =
                new java.util.HashSet<>(java.util.Arrays
                        .asList(Logic.normalizeHebrewKey(
                                text).split("\\s+")));
        for (String pre : new String[]{"ובה", "ולה",
                "וב", "ול", "וה", "בה", "לה", "שה", "ב",
                "ל", "ה", "ו", "מה", "מ", "ש", ""}) {
            if (toks.contains(pre + base)) return true;
        }
        return false;
    }

    private static boolean candlestickLatinPhraseHit(
            String text, String... phrases) {
        if (text == null) return false;
        for (String p : phrases) {
            if (!bagsReplacePhrase(text, p, " ")
                    .equals(text)) {
                return true;
            }
        }
        return false;
    }

    private static boolean candlestickBaseHit(
            String text) {
        if (text == null || text.trim().isEmpty()) {
            return false;
        }
        String clean = candlestickStripSong(text);
        // candle holder stand הוא מעמד־נרות
        // (משפחת מנורה, 60.2), לא פמוטים:
        // הצירוף מוסר כאן כדי שבקשת מעמד לא
        // תהיה בקשת פמוטים ולהפך
        for (String p : new String[]{
                "candle holder stands",
                "candle holder stand",
                "شمعدان ستاندس", "شمعدان ستاند"}) {
            clean = bagsReplacePhrase(clean, p, " ");
        }
        // ערבית מדויקת למעלה (بالشمعدان/شمعدان
        // فيروز/حامل الشموع); شمعداني/كالشمعدان
        // אינם כאן.
        if (candlestickArabicHit(clean)
                || candlestickHolderPhraseHit(clean,
                    false)) {
            return true;
        }
        // לטינית בטוקן שלם בלבד, ו־candle
        // holder/stick כצירוף אחד.
        if (hatLatinHit(clean, "candlesticks",
                "candlestick", "candleholders",
                "candleholder")
                || candlestickLatinPhraseHit(clean,
                    "candle holders", "candle holder",
                    "candle sticks", "candle stick")) {
            return true;
        }
        // עברית כולל תחיליות מחוברות וסמיכות
        // (בפמוטים/הפמוטים/לפמוט/פמוטי שבת).
        // ם מנורמלת ל־מ במפתח העברי.
        return candlestickHebrewFormHit(clean, "פמוטימ")
                || candlestickHebrewFormHit(clean, "פמוטי")
                || candlestickHebrewFormHit(clean, "פמוט");
    }

    private static boolean candlestickFakeFormHit(
            String query, String base) {
        if (query == null) return false;
        java.util.Set<String> toks =
                new java.util.HashSet<>(java.util.Arrays
                        .asList(Logic.normalizeArabicKey(
                                query).split("\\s+")));
        for (String pre : new String[]{"وبه", "وله",
                "وب", "ول", "وه", "به", "له", "شه", "ب",
                "ه", "ל", "ו", "م", "مه", "ش", ""}) {
            if (toks.contains(pre + base)) return true;
        }
        return false;
    }

    private static boolean candlestickFakeHit(
            String query) {
        if (query == null) return false;
        // הצורה שהמרת־השאילתה הישנה יצרה
        // (candlestick חיפש كاندليستيكك, פמוטים
        // חיפשו فموطيم, בפמוטים بفموطيم, candle
        // holder חיפש شمعة هولدير) כש־Net מקבל
        // רק שאילתה מומרת (הצעות): מזוהה כבקשה,
        // לא מוצגת כערבית. צירוף־שיר מומר
        // (كاندليستيكك ماكير/يصرن فموطيم) הוסר
        // למעלה ואינו בקשה. טוקן שלם בלבד.
        String clean = candlestickStripSong(query);
        java.util.Set<String> toks =
                new java.util.HashSet<>(java.util.Arrays
                        .asList(Logic.normalizeArabicKey(
                                clean).split("\\s+")));
        for (String fake : new String[]{
                "كاندليستيككس", "كاندليستيكك",
                "كاندليهولديرس", "كاندليهولدير",
                "هولديرس", "هولدير",
                "ستيككس", "ستيكك"}) {
            if (toks.contains(fake)) return true;
        }
        return candlestickFakeFormHit(clean, "فموطيم")
                || candlestickFakeFormHit(clean, "فموطي")
                || candlestickFakeFormHit(clean, "فموط");
    }

    /** כותרת פמוטים (קרדיט־עיצוב או צירוף־שיר
        לבדם אינם כותרת כזו). */
    static boolean candlestickTitleHit(String title) {
        return candlestickBaseHit(
                candlestickStripCredit(title));
    }

    /** בקשת פמוטים מפורשת בכל כתב, כולל צורת
        صورة X וקרדיט־עיצוב וצורה מזויפת מהמרה
        ישנה; صانع الشمعدان/candlestick maker/
        יצרן פמוטים לבדם אינם בקשה. */
    static boolean candlestickExplicitQuery(
            String query) {
        if (query == null) return false;
        return candlestickBaseHit(query)
                || candlestickFakeHit(query);
    }

    /** שאילתה גולמית שהיא רק צירוף־שיר (صانع
        الشمعدان/candlestick maker/יצרן פמוטים):
        ההמרה שלה אינה בקשת פמוטים מסחריים ולא
        מצילה כותרת. */
    private static boolean candlestickSongOnlyQuery(
            String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return false;
        }
        String stripped = candlestickStripSong(raw);
        if (candlestickExplicitQuery(stripped)) {
            return false;
        }
        return !stripped.equalsIgnoreCase(
                raw.trim().replaceAll("\\s+", " "));
    }

    static boolean candlestickNoiseHit(String title,
                                       String query) {
        return candlestickTitleHit(title)
                && !(candlestickExplicitQuery(query)
                    && !candlestickSongOnlyQuery(query));
    }

    /** כל צורות המשפחה בכל כתב לצורה קנונית אחת
        (شمعدان), כדי שכותרת בכתב אחר תתאים לבקשה
        מפורשת בין־כתבית ובין יחיד לרבים, וצורה
        מזויפת הופכת לערבית אמיתית. טוקן שלם בלבד,
        כדי ש־شمعداني/candlestick maker לא ייפגעו
        (צירוף־השיר מוסר לפני כן ב־sanitize). */
    private static String candlestickCanonicalForms(
            String text) {
        String out = text == null ? "" : text;
        for (String phrase : new String[]{
                "candle holders", "candle holder",
                "candle sticks", "candle stick",
                "حاملات الشموع", "حاملات شموع",
                "حاملة الشموع", "حاملة شموع",
                "حامل الشموع", "حامل شموع"}) {
            out = bagsReplacePhrase(out, phrase, "شمعدان");
        }
        for (String form : new String[]{"candlesticks",
                "candlestick", "candleholders",
                "candleholder"}) {
            out = bagsReplaceToken(out, form, "شمعدان");
        }
        for (String base : new String[]{"פמוטים",
                "פמוטי", "פמוט"}) {
            for (String pre : new String[]{"ובה",
                    "ולה", "וב", "ול", "וה", "בה", "לה",
                    "שה", "ב", "ל", "ה", "ו", "מה", "מ",
                    "ש", ""}) {
                out = bagsReplaceToken(out, pre + base,
                        "شمعدان");
            }
        }
        for (String base : new String[]{"شمعدانات",
                "شمعدان"}) {
            for (String pre : new String[]{"وال",
                    "بال", "لل", "ول", "وب", "وبال",
                    "ولل", "فال", "ال", "و", "ب", "ل",
                    "ف", ""}) {
                out = bagsReplaceToken(out, pre + base,
                        "شمعدان");
            }
        }
        for (String fake : new String[]{
                "كاندليستيككس", "كاندليستيكك",
                "كاندليهولديرس", "كاندليهولدير",
                "هولديرس", "هولدير",
                "ستيككس", "ستيكك"}) {
            out = bagsReplaceToken(out, fake, "شمعدان");
        }
        for (String base : new String[]{"فموطيم",
                "فموطي", "فموط"}) {
            for (String pre : new String[]{"وبه",
                    "وله", "وب", "ول", "وه", "به", "له",
                    "شه", "ب", "ه", "ل", "و", "مه", "م",
                    "ش", ""}) {
                out = bagsReplaceToken(out, pre + base,
                        "شمعدان");
            }
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** שאילתה לבדיקות Logic: צירוף תמונת־/עיצוב־
        פמוטים הופך לבקשת המשפחה בלבד, כדי שלא
        יציל כותרת תמונות־בלבד/עיצוב־בלבד;
        צירוף־שיר מוסר כדי שלא יהפוך לבקשה
        מסחרית. */
    static String candlestickSanitizeQuery(
            String query) {
        String out = query == null ? "" : query;
        out = candlestickStripSong(out);
        for (String p : new String[]{
                "candle holder stands",
                "candle holder stand"}) {
            out = bagsReplacePhrase(out, p, " ");
        }
        out = candlestickStripPhoto(out);
        for (String[] p : CANDLESTICK_CREDIT) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        return candlestickCanonicalForms(out);
    }

    /** כוונת חיפוש בערבית אמיתית, בלי תעתיק
        מזויף, לכל צורה בנפרד: candlestick/
        candleholder/פמוט→شمعدان, candlesticks/
        פמוטים→شمعدانات, candlestick photo/תמונת
        פמוט→صورة شمعدان, candlesticks photo/
        תמונת פמוטים→صورة شمعدانات, candlestick
        design/עיצוב פמוט→تصميم الشمعدان,
        candlesticks design/עיצוב פמוטים→تصميم
        الشمعدانات; יחיד ורבים יחד שומרים את
        שניהם. שם הזמר מההמרה הקיימת נשמר; רק
        צורת הפמוטים מוחלפת, וצורת صورة/تصميم של
        משפחה אחרת לא נמחקת. צירוף־שיר לבדו אינו
        כוונת פמוטים. */
    static String candlestickQueryToArabic(
            String rawQuery, String arabicQuery) {
        String ar = arabicQuery == null ? "" : arabicQuery;
        String raw = rawQuery == null ? "" : rawQuery;
        if (candlestickSongOnlyQuery(raw)) {
            // צירוף־שיר בערבית (صانع الشمعدان)
            // נשאר כפי שהוא; צירוף לטיני/עברי
            // שהמרת Logic הפכה לצורת פמוטים
            // חשופה לא יהפוך לבקשת פמוטים
            // מסחריים.
            if (raw.contains("شمعدان")
                    || candlestickSongPhraseHit(ar)) {
                return ar;
            }
            String out = ar;
            for (String form : new String[]{
                    "شمعدانات", "شمعدان",
                    "كاندليستيككس", "كاندليستيكك",
                    "كاندليهولديرس", "كاندليهولدير",
                    "فموطيم", "فموطي", "فموط"}) {
                out = bagsReplaceToken(out, form, " ");
            }
            return out.replaceAll("\\s+", " ").trim();
        }
        if (!candlestickExplicitQuery(raw)
                && !candlestickExplicitQuery(ar)) {
            return ar;
        }
        String all = candlestickStripSong(raw + " " + ar);
        for (String p : new String[]{
                "candle holder stands",
                "candle holder stand"}) {
            all = bagsReplacePhrase(all, p, " ");
        }
        String low = all.toLowerCase();
        boolean design = false;
        for (String[] p : CANDLESTICK_CREDIT) {
            if (low.contains(p[0].toLowerCase())
                    || all.contains(p[0])) {
                design = true; break;
            }
        }
        boolean photo = false;
        if (!design) {
            for (String[] p : CANDLESTICK_PHOTO) {
                if (low.contains(p[0].toLowerCase())
                        || all.contains(p[0])) {
                    photo = true; break;
                }
            }
        }
        boolean singular = hatLatinHit(all,
                "candlestick", "candleholder")
                || candlestickLatinPhraseHit(all,
                    "candle holder", "candle stick")
                || candlestickArabicBaseHit(all, "شمعدان")
                || candlestickHolderPhraseHit(all, false)
                    && !candlestickHolderPhraseHit(all,
                        true)
                || candlestickHebrewFormHit(all, "פמוט")
                || candlestickFakeFormHit(all,
                    "كاندليستيكك")
                || candlestickFakeFormHit(all,
                    "كاندليهولدير")
                || candlestickFakeFormHit(all, "هولدير")
                || candlestickFakeFormHit(all, "ستيكك")
                || candlestickFakeFormHit(all, "فموط");
        boolean plural = hatLatinHit(all,
                "candlesticks", "candleholders")
                || candlestickLatinPhraseHit(all,
                    "candle holders", "candle sticks")
                || candlestickArabicBaseHit(all,
                    "شمعدانات")
                || candlestickHolderPhraseHit(all, true)
                || candlestickHebrewFormHit(all, "פמוטימ")
                || candlestickHebrewFormHit(all, "פמוטי")
                || candlestickFakeFormHit(all,
                    "كاندليستيككس")
                || candlestickFakeFormHit(all,
                    "كاندليهولديرس")
                || candlestickFakeFormHit(all, "هولديرس")
                || candlestickFakeFormHit(all, "ستيككس")
                || candlestickFakeFormHit(all, "فموطيم")
                || candlestickFakeFormHit(all, "فموطي");
        if (!singular && !plural) plural = true;
        StringBuilder phrase = new StringBuilder();
        if (singular) {
            phrase.append(design ? "تصميم الشمعدان"
                    : photo ? "صورة شمعدان" : "شمعدان");
        }
        if (plural) {
            if (phrase.length() > 0) phrase.append(' ');
            phrase.append(design ? "تصميم الشمعدانات"
                    : photo ? "صورة شمعدانات"
                    : "شمعدانات");
        }
        String core = candlestickSanitizeQuery(ar);
        StringBuilder kept = new StringBuilder();
        String[] toks = core.split("\\s+");
        for (int i = 0; i < toks.length; i++) {
            String tok = toks[i];
            if (tok.isEmpty() || tok.equals("شمعدان")) {
                continue;
            }
            boolean marker = tok.equals("صورة")
                    || tok.equals("صور")
                    || tok.equals("تصميم")
                    || tok.equalsIgnoreCase("photo")
                    || tok.equalsIgnoreCase("photos")
                    || tok.equalsIgnoreCase("picture")
                    || tok.equalsIgnoreCase("pictures")
                    || tok.equalsIgnoreCase("design")
                    || tok.equals("תמונת")
                    || tok.equals("תמונות")
                    || tok.equals("עיצוב");
            if (marker && (photo || design)) {
                boolean prevOurs = i > 0
                        && toks[i - 1].equals("شمعدان");
                boolean nextOurs = i + 1 < toks.length
                        && toks[i + 1].equals("شمعدان");
                if (prevOurs || nextOurs) continue;
            }
            if (kept.length() > 0) kept.append(' ');
            kept.append(tok);
        }
        return (kept + " " + phrase).trim()
                .replaceAll("\\s+", " ");
    }

    private static String candlestickCleanTitle(
            String title) {
        return candlestickStripSong(
                candlestickStripPhoto(
                    candlestickStripCredit(title)));
    }

    /** שער תוצאות אחיד לכל המשפחות כולל פמוטים
        (חיפוש בלבד). */
    static java.util.List<Song> candlestickArabicOnly(
            java.util.List<Song> in, String arabicQuery,
            String rawQuery) {
        return familyArabicOnly(in, arabicQuery, rawQuery);
    }

    static int candlestickAwareScore(Song s,
            String arabicQuery, String rawQuery) {
        return familyAwareScore(s, arabicQuery, rawQuery);
    }

    /** הצעות אחידות לכל המשפחות כולל פמוטים
        (חיפוש בלבד). */
    static java.util.List<String>
            candlestickCleanSuggestions(
            java.util.List<String> raw, String query) {
        return familyCleanSuggestions(raw, query);
    }

    static boolean candlestickPlaylistNoise(String title,
                                            String query) {
        return familyPlaylistNoise(title, query);
    }

    static boolean candlestickPlaylistBelongs(
            String title, String uploader,
            String artistAr, String artistHe,
            boolean explicitCandlestick) {
        return familyPlaylistBelongs(title, uploader,
                artistAr, artistHe, false, false, false,
                false, false, false, false, false, false,
                false, false, false, false, false, false,
                false, false, false, false, false,
                explicitCandlestick);
    }

    // חיפוש בלבד (60.2, בלי פרסום/APK/שינוי גרסה):
    // מעמד־נרות ומנורה על שם הזמר — مصباح/مصابيح/
    // المصباح/فانوس/فوانيس/صورة مصباح/قاعدة الشموع,
    // lamp/lamps/table lamp/lantern/lamp photo/
    // candle stand/candle holder stand, מנורה/
    // מנורות/במנורה/המנורות/מנורת שולחן/תמונת
    // מנורה/מעמד נרות/מעמד לנרות כולל תחיליות
    // מחוברות וסמיכות (مصباح فيروز/مصباح طاولة/
    // فانوس رمضان/מנורת לילה) — משפחה נפרדת
    // (lamp) מכל 21 המשפחות הקודמות עד פמוטים:
    // בקשה למנורה/מעמד לא מצילה נרות/פמוטים/
    // מגנטים/איפור וכו' ולהפך, ובקשה לשתי
    // משפחות שומרת את שתיהן. אחיד בשער/הצעות/
    // אלבומים/דף־זמר בכל כתב דרך פונקציות
    // family למטה, בקשה מפורשת בכל כתב נשמרת
    // בין־כתבית ובין יחיד לרבים ובין חלקי
    // המשפחה (مصباح/فانوس/מעמד), כוונות בלי
    // ערבית מזויפת לכל צורה בנפרד, קרדיט־עיצוב
    // בשיר אמיתי עובר. מילה־בשיר/צירוף לגיטימי:
    // نور المصباح/ضوء المصباح/مصباح علاء الدين/
    // مصباح الزيت, lamp light/lamplight, אור
    // המנורה/מנורת שמן, וגם مصباحي/فانوسها
    // (כינוי שייכות), كالمصباح (דימוי), מנורתי
    // אינם מנורה מסחרית ואינם בקשת מנורה — לכן
    // הבדיקה הערבית מדויקת לטוקן בלי סיומת
    // שייכות ובלי תחילית כ־. حامل الشموع עצמו
    // נשאר פמוטים (60.1) ככותרת, אבל בקשת מעמד
    // מפורשת שומרת אותו (הצורה הערבית של מעמד
    // נרות) בלי להציל شمعدان/פמוטים אחרים.
    // مصباح/lamp/מנורה חשופים מחוץ לצירופים
    // המוכרים הם הצורה המסחרית. אינם גרסה קצרה,
    // גם מנורה קצרה/مصباح قصير/short lamp
    // כמוצר. גבולות כנים: مصباح/מנורה חשופים
    // כשם־שיר בלי צירוף מוכר יידחו כרעש בלי
    // בקשה מפורשת, ופנס (flashlight) אינו כאן.
    private static final String[][] LAMP_CREDIT = {
        {"تصميم المصابيح", "المصابيح"},
        {"تصميم مصابيح", "مصابيح"},
        {"تصميم المصباح", "المصباح"},
        {"تصميم مصباح", "مصباح"},
        {"تصميم الفوانيس", "الفوانيس"},
        {"تصميم فوانيس", "فوانيس"},
        {"تصميم الفانوس", "الفانوس"},
        {"تصميم فانوس", "فانوس"},
        {"تصميم قواعد الشموع", "قواعد الشموع"},
        {"تصميم قاعدة الشموع", "قاعدة الشموع"},
        {"table lamps design", "table lamps"},
        {"table lamp design", "table lamp"},
        {"lamps design", "lamps"},
        {"lamp design", "lamp"},
        {"lanterns design", "lanterns"},
        {"lantern design", "lantern"},
        {"candle holder stands design",
            "candle holder stands"},
        {"candle holder stand design",
            "candle holder stand"},
        {"candle stands design", "candle stands"},
        {"candle stand design", "candle stand"},
        {"עיצוב המנורות", "המנורות"},
        {"עיצוב מנורות", "מנורות"},
        {"עיצוב המנורה", "המנורה"},
        {"עיצוב מנורה", "מנורה"},
        {"עיצוב מעמדי נרות", "מעמדי נרות"},
        {"עיצוב מעמד נרות", "מעמד נרות"},
        {"עיצוב מעמד לנרות", "מעמד לנרות"}};
    private static final String[][] LAMP_PHOTO = {
        {"صورة المصابيح", "المصابيح"},
        {"صور المصابيح", "المصابيح"},
        {"صورة مصابيح", "مصابيح"},
        {"صور مصابيح", "مصابيح"},
        {"صورة المصباح", "المصباح"},
        {"صور المصباح", "المصباح"},
        {"صورة مصباح", "مصباح"},
        {"صور مصباح", "مصباح"},
        {"صورة الفوانيس", "الفوانيس"},
        {"صور الفوانيس", "الفوانيس"},
        {"صورة فوانيس", "فوانيس"},
        {"صور فوانيس", "فوانيس"},
        {"صورة الفانوس", "الفانوس"},
        {"صور الفانوس", "الفانوس"},
        {"صورة فانوس", "فانوس"},
        {"صور فانوس", "فانوس"},
        {"صورة قواعد الشموع", "قواعد الشموع"},
        {"صور قواعد الشموع", "قواعد الشموع"},
        {"صورة قاعدة الشموع", "قاعدة الشموع"},
        {"صور قاعدة الشموع", "قاعدة الشموع"},
        {"table lamps photos", "table lamps"},
        {"table lamps photo", "table lamps"},
        {"table lamp photos", "table lamp"},
        {"table lamp photo", "table lamp"},
        {"lamps photos", "lamps"},
        {"lamps photo", "lamps"},
        {"lamps pictures", "lamps"},
        {"lamps picture", "lamps"},
        {"lamp photos", "lamp"},
        {"lamp photo", "lamp"},
        {"lamp pictures", "lamp"},
        {"lamp picture", "lamp"},
        {"lanterns photo", "lanterns"},
        {"lantern photo", "lantern"},
        {"candle holder stands photo",
            "candle holder stands"},
        {"candle holder stand photo",
            "candle holder stand"},
        {"candle stands photo", "candle stands"},
        {"candle stand photo", "candle stand"},
        {"תמונות המנורות", "המנורות"},
        {"תמונת המנורות", "המנורות"},
        {"תמונות מנורות", "מנורות"},
        {"תמונת מנורות", "מנורות"},
        {"תמונות המנורה", "המנורה"},
        {"תמונת המנורה", "המנורה"},
        {"תמונות מנורה", "מנורה"},
        {"תמונת מנורה", "מנורה"},
        {"תמונת מעמדי נרות", "מעמדי נרות"},
        {"תמונת מעמד נרות", "מעמד נרות"},
        {"תמונות מעמד נרות", "מעמד נרות"}};
    // צירוף־שיר/לגיטימי, לא מנורה מסחרית,
    // וצורותיו המומרות (لامب ليغت/אור همنورة/
    // منورت شمن) בשאילתה מומרת בלבד.
    private static final String[] LAMP_SONG = {
        "على ضوء المصباح", "على نور المصباح",
        "نور المصباح", "ضوء المصباح",
        "نور مصباح", "ضوء مصباح",
        "نور الفانوس", "ضوء الفانوس",
        "نور فانوس", "ضوء فانوس",
        "مصباح علاء الدين", "فانوس علاء الدين",
        "مصباح الزيت", "مصباح زيت",
        "light of the lamp", "lamp light",
        "lamps light", "lamplight",
        "lantern light", "lanterns light",
        "לאור המנורה", "אור המנורה",
        "לאור מנורה", "אור מנורה",
        "אור המנורות", "מנורת שמן",
        "لامب ليغت", "أور همنورة", "اور همنورة",
        "لاور همنورة", "منورت شمن"};

    /** כותרת בלי קרדיט־עיצוב־מנורה: הקרדיט אינו
        רעש, אבל רעש אחר באותה כותרת נשאר. */
    static String lampStripCredit(String title) {
        String out = title == null ? "" : title;
        for (String[] p : LAMP_CREDIT) {
            out = bagsReplacePhrase(out, p[0], " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** صورة مصباح/lamp photo/תמונת מנורה כצירוף
        אחד: מילה־תמונה צמודה אינה בקשת
        תמונות־בלבד. */
    static String lampStripPhoto(String title) {
        String out = title == null ? "" : title;
        for (String[] p : LAMP_PHOTO) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** בלי צירוף־השיר: نور المصباح/lamp light/
        אור המנורה לבדם אינם מנורה מסחרית ואינם
        בקשת מנורה. */
    static String lampStripSong(String title) {
        String out = title == null ? "" : title;
        for (String p : LAMP_SONG) {
            out = bagsReplacePhrase(out, p, " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    static boolean lampSongPhraseHit(String title) {
        if (title == null) return false;
        return !lampStripSong(title).equalsIgnoreCase(
                title.trim().replaceAll("\\s+", " "));
    }

    /** מעמד־נרות כצירוף אחד בכל כתב; حامل
        الشموع הוא צורתו הערבית אבל ככותרת הוא
        פמוטים (60.1), לכן רק בבקשה הוא כאן. */
    private static boolean lampStandPhraseHit(
            String text, boolean pluralOnly,
            boolean querySide) {
        if (text == null) return false;
        String[] plural = {"candle holder stands",
            "candle stands", "قواعد الشموع",
            "قواعد شموع", "מעמדי נרות",
            "מעמדי לנרות"};
        String[] singular = {"candle holder stand",
            "candle stand", "قاعدة الشموع",
            "قاعدة شموع", "מעמד נרות",
            "מעמד לנרות", "מעמד הנרות",
            "מעמד נר", "מעמד לנר"};
        for (String p : plural) {
            if (!bagsReplacePhrase(text, p, " ")
                    .equals(text)) return true;
        }
        if (querySide
                && candlestickHolderPhraseHit(text,
                    pluralOnly)) {
            return true;
        }
        if (pluralOnly) return false;
        for (String p : singular) {
            if (!bagsReplacePhrase(text, p, " ")
                    .equals(text)) return true;
        }
        return false;
    }

    private static boolean lampStandSingularHit(
            String text) {
        if (text == null) return false;
        for (String p : new String[]{
                "candle holder stand", "candle stand",
                "قاعدة الشموع", "قاعدة شموع",
                "מעמד נרות", "מעמד לנרות",
                "מעמד הנרות", "מעמד נר", "מעמד לנר",
                "حاملة الشموع", "حاملة شموع",
                "حامل الشموع", "حامل شموع"}) {
            if (!bagsReplacePhrase(text, p, " ")
                    .equals(text)) return true;
        }
        return false;
    }

    private static boolean lampBaseHit(String text) {
        if (text == null || text.trim().isEmpty()) {
            return false;
        }
        // مصباح يدوي הוא פנס (flashlight), לא
        // מנורה: הצירוף מוסר כאן כדי שבקשת פנס
        // לא תהיה בקשת מנורה ולהפך
        String clean = flashlightStripHand(
                lampStripSong(text));
        // ערבית מדויקת לטוקן (بالمصباح/مصباح
        // فيروز/فانوس رمضان); مصباحي/كالمصباح
        // אינם כאן.
        if (candlestickArabicBaseHit(clean,
                "مصابيح", "مصباح", "فوانيس", "فانوس")
                || lampStandPhraseHit(clean, false,
                    false)) {
            return true;
        }
        // לטינית בטוקן שלם בלבד: lamplight אינו
        // lamp, ו־table lamp/candle stand צירוף.
        if (hatLatinHit(clean, "lamps", "lamp",
                "lanterns", "lantern")) {
            return true;
        }
        // עברית כולל תחיליות מחוברות וסמיכות
        // (במנורה/המנורות/למנורה/מנורת שולחן).
        return candlestickHebrewFormHit(clean, "מנורות")
                || candlestickHebrewFormHit(clean, "מנורת")
                || candlestickHebrewFormHit(clean, "מנורה");
    }

    private static boolean lampFakeHit(String query) {
        if (query == null) return false;
        // הצורה שהמרת־השאילתה הישנה יצרה (lamp
        // חיפש لامب, מנורה חיפשה منورة, במנורה
        // بمنورة, candle stand חיפש شمعة ستاند,
        // מעמד נרות חיפש معمد شموع) כש־Net מקבל
        // רק שאילתה מומרת (הצעות): מזוהה כבקשה,
        // לא מוצגת כערבית. צירוף־שיר מומר
        // (لامب ليغت/منورت شمن) הוסר למעלה
        // ואינו בקשה. טוקן/צירוף שלם בלבד.
        String clean = lampStripSong(query);
        for (String p : new String[]{
                "شمعة ستاندس", "شمعة ستاند",
                "شمعدان ستاندس", "شمعدان ستاند",
                "معمد شموع"}) {
            if (!bagsReplacePhrase(clean, p, " ")
                    .equals(clean)) return true;
        }
        java.util.Set<String> toks =
                new java.util.HashSet<>(java.util.Arrays
                        .asList(Logic.normalizeArabicKey(
                                clean).split("\\s+")));
        for (String fake : new String[]{"لامبس",
                "لامب", "لانتيرنس", "لانتيرن"}) {
            if (toks.contains(fake)) return true;
        }
        return candlestickFakeFormHit(clean, "منوروت")
                || candlestickFakeFormHit(clean, "منورت")
                || candlestickFakeFormHit(clean, "منوره");
    }

    /** כותרת מנורה/מעמד (קרדיט־עיצוב או
        צירוף־שיר לבדם אינם כותרת כזו; حامل
        الشموع לבדו הוא פמוטים, לא כאן). */
    static boolean lampTitleHit(String title) {
        return lampBaseHit(lampStripCredit(title));
    }

    /** בקשת מנורה/מעמד מפורשת בכל כתב, כולל
        צורת صورة X וקרדיט־עיצוב וצורה מזויפת
        מהמרה ישנה ו־حامل الشموع כצורת־מעמד;
        نور المصباح/lamp light/אור המנורה לבדם
        אינם בקשה. */
    static boolean lampExplicitQuery(String query) {
        if (query == null) return false;
        return lampBaseHit(query)
                || lampFakeHit(query)
                || lampStandPhraseHit(
                    lampStripSong(query), false, true);
    }

    /** בקשת מעמד־נרות מפורשת דווקא (לא מנורה
        בלבד): היא שומרת גם חامل الشموع, בלי
        להציל شمعدان/פמוטים אחרים. */
    static boolean lampStandExplicitQuery(
            String query) {
        if (query == null) return false;
        String clean = lampStripSong(query);
        if (lampStandPhraseHit(clean, false, true)) {
            return true;
        }
        for (String p : new String[]{
                "شمعة ستاندس", "شمعة ستاند",
                "شمعدان ستاندس", "شمعدان ستاند",
                "معمد شموع"}) {
            if (!bagsReplacePhrase(clean, p, " ")
                    .equals(clean)) return true;
        }
        return false;
    }

    /** שאילתה גולמית שהיא רק צירוף־שיר (نور
        المصباح/lamp light/אור המנורה): ההמרה
        שלה אינה בקשת מנורה מסחרית ולא מצילה
        כותרת. */
    private static boolean lampSongOnlyQuery(
            String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return false;
        }
        String stripped = lampStripSong(raw);
        if (lampExplicitQuery(stripped)) return false;
        return !stripped.equalsIgnoreCase(
                raw.trim().replaceAll("\\s+", " "));
    }

    static boolean lampNoiseHit(String title,
                                String query) {
        return lampTitleHit(title)
                && !(lampExplicitQuery(query)
                    && !lampSongOnlyQuery(query));
    }

    /** כותרת שהיא רק חامل الشموع (בלי شمعدان/
        פמוט אחר): בקשת מעמד מפורשת שומרת אותה,
        בקשת מנורה בלבד לא. */
    private static boolean candlestickHolderOnlyHit(
            String title) {
        if (title == null) return false;
        String clean = candlestickStripCredit(title);
        if (!candlestickHolderPhraseHit(clean, false)) {
            return false;
        }
        String rest = clean;
        for (String p : new String[]{
                "حاملات الشموع", "حاملات شموع",
                "حاملة الشموع", "حاملة شموع",
                "حامل الشموع", "حامل شموع",
                "صورة حامل الشموع",
                "صور حامل الشموع"}) {
            rest = bagsReplacePhrase(rest, p, " ");
        }
        return !candlestickBaseHit(rest);
    }

    /** כל צורות המשפחה בכל כתב לצורה קנונית
        אחת (مصباح), כדי שכותרת בכתב אחר תתאים
        לבקשה מפורשת בין־כתבית ובין יחיד לרבים
        ובין חלקים, וצורה מזויפת הופכת לערבית
        אמיתית. טוקן/צירוף שלם בלבד, כדי ש־
        مصباحي/lamp light/מנורתי לא ייפגעו
        (צירוף־השיר מוסר לפני כן ב־sanitize). */
    private static String lampCanonicalForms(
            String text) {
        // مصباح يدوي לקנונית פנס (كشاف), לא מנורה
        String out = flashlightHandToCanonical(
                text == null ? "" : text);
        for (String phrase : new String[]{
                "candle holder stands",
                "candle holder stand",
                "candle stands", "candle stand",
                "table lamps", "table lamp",
                "قواعد الشموع", "قاعدة الشموع",
                "قواعد شموع", "قاعدة شموع",
                "حاملات الشموع", "حاملة الشموع",
                "حامل الشموع", "حامل شموع",
                "مصابيح طاولة", "مصباح طاولة",
                "מעמדי נרות", "מעמדי לנרות",
                "מעמד נרות", "מעמד לנרות",
                "מעמד הנרות", "מעמד נר", "מעמד לנר",
                "מנורת שולחן",
                "شمعة ستاندس", "شمعة ستاند",
                "شمعدان ستاندس", "شمعدان ستاند",
                "معمد شموع"}) {
            out = bagsReplacePhrase(out, phrase,
                    "مصباح");
        }
        for (String form : new String[]{"lamps",
                "lamp", "lanterns", "lantern"}) {
            out = bagsReplaceToken(out, form, "مصباح");
        }
        for (String base : new String[]{"מנורות",
                "מנורת", "מנורה"}) {
            for (String pre : new String[]{"ובה",
                    "ולה", "וב", "ול", "וה", "בה", "לה",
                    "שה", "ב", "ל", "ה", "ו", "מה", "מ",
                    "ש", ""}) {
                out = bagsReplaceToken(out, pre + base,
                        "مصباح");
            }
        }
        for (String base : new String[]{"مصابيح",
                "مصباح", "فوانيس", "فانوس"}) {
            for (String pre : new String[]{"وال",
                    "بال", "لل", "ول", "وب", "وبال",
                    "ولل", "فال", "ال", "و", "ب", "ل",
                    "ف", ""}) {
                out = bagsReplaceToken(out, pre + base,
                        "مصباح");
            }
        }
        for (String fake : new String[]{"لامبس",
                "لامب", "لانتيرنس", "لانتيرن",
                "ستاندس", "ستاند"}) {
            out = bagsReplaceToken(out, fake, "مصباح");
        }
        for (String base : new String[]{"منوروت",
                "منورت", "منورة"}) {
            for (String pre : new String[]{"وبه",
                    "وله", "وب", "ول", "وه", "به", "له",
                    "شه", "ب", "ه", "ل", "و", "مه", "م",
                    "ش", ""}) {
                out = bagsReplaceToken(out, pre + base,
                        "مصباح");
            }
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** שאילתה לבדיקות Logic: צירוף תמונת־/
        עיצוב־מנורה הופך לבקשת המשפחה בלבד, כדי
        שלא יציל כותרת תמונות־בלבד/עיצוב־בלבד;
        צירוף־שיר מוסר כדי שלא יהפוך לבקשה
        מסחרית. */
    static String lampSanitizeQuery(String query) {
        String out = query == null ? "" : query;
        out = lampStripSong(out);
        out = lampStripPhoto(out);
        for (String[] p : LAMP_CREDIT) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        return lampCanonicalForms(out);
    }

    /** כוונת חיפוש בערבית אמיתית, בלי תעתיק
        מזויף, לכל צורה בנפרד: lamp/מנורה→مصباح,
        lamps/מנורות→مصابيح, table lamp→مصباح
        طاولة, lantern→فانوس, lanterns→فوانيس,
        candle stand/מעמד נרות→قاعدة الشموع,
        lamp photo/תמונת מנורה→صورة مصباح,
        lamp design/עיצוב מנורה→تصميم المصباح;
        יחיד ורבים וחלקים יחד שומרים את כולם.
        שם הזמר מההמרה הקיימת נשמר; רק צורת
        המנורה מוחלפת, וצורת صورة/تصميم של
        משפחה אחרת לא נמחקת. צירוף־שיר לבדו
        אינו כוונת מנורה. */
    static String lampQueryToArabic(String rawQuery,
                                    String arabicQuery) {
        String ar = arabicQuery == null ? "" : arabicQuery;
        String raw = rawQuery == null ? "" : rawQuery;
        if (lampSongOnlyQuery(raw)) {
            if (raw.contains("مصباح")
                    || raw.contains("فانوس")
                    || lampSongPhraseHit(ar)) {
                return ar;
            }
            String out = ar;
            for (String form : new String[]{
                    "مصابيح", "مصباح", "فوانيس",
                    "فانوس", "لامبس", "لامب",
                    "لانتيرنس", "لانتيرن",
                    "منوروت", "منورت", "منورة"}) {
                out = bagsReplaceToken(out, form, " ");
            }
            return out.replaceAll("\\s+", " ").trim();
        }
        if (!lampExplicitQuery(raw)
                && !lampExplicitQuery(ar)) {
            return ar;
        }
        // حامل الشموع לבדו הוא כוונת פמוטים
        // (شمعدان, 60.1), לא قاعدة الشموع:
        // רק מעמד בכתב אחר/צורה אחרת כאן
        {
            String noHolder = raw + " " + ar;
            for (String p : new String[]{
                    "حاملات الشموع", "حاملات شموع",
                    "حاملة الشموع", "حاملة شموع",
                    "حامل الشموع", "حامل شموع"}) {
                noHolder = bagsReplacePhrase(
                        noHolder, p, " ");
            }
            if (!lampExplicitQuery(noHolder)) {
                return ar;
            }
        }
        String all = lampStripSong(raw + " " + ar);
        String low = all.toLowerCase();
        boolean design = false;
        for (String[] p : LAMP_CREDIT) {
            if (low.contains(p[0].toLowerCase())
                    || all.contains(p[0])) {
                design = true; break;
            }
        }
        boolean photo = false;
        if (!design) {
            for (String[] p : LAMP_PHOTO) {
                if (low.contains(p[0].toLowerCase())
                        || all.contains(p[0])) {
                    photo = true; break;
                }
            }
        }
        boolean tableSing = candlestickLatinPhraseHit(
                all, "table lamp")
                || all.contains("مصباح طاولة")
                || all.contains("מנורת שולחן");
        boolean tablePlur = candlestickLatinPhraseHit(
                all, "table lamps")
                || all.contains("مصابيح طاولة");
        boolean misSing = hatLatinHit(all, "lamp")
                || candlestickArabicBaseHit(all, "مصباح")
                || candlestickHebrewFormHit(all, "מנורה")
                || candlestickHebrewFormHit(all, "מנורת")
                || candlestickFakeFormHit(all, "لامب")
                || candlestickFakeFormHit(all, "منوره")
                || candlestickFakeFormHit(all, "منورت");
        boolean misPlur = hatLatinHit(all, "lamps")
                || candlestickArabicBaseHit(all, "مصابيح")
                || candlestickHebrewFormHit(all, "מנורות")
                || candlestickFakeFormHit(all, "لامبس")
                || candlestickFakeFormHit(all, "منوروت");
        boolean fanSing = hatLatinHit(all, "lantern")
                || candlestickArabicBaseHit(all, "فانوس")
                || candlestickFakeFormHit(all, "لانتيرن");
        boolean fanPlur = hatLatinHit(all, "lanterns")
                || candlestickArabicBaseHit(all, "فوانيس")
                || candlestickFakeFormHit(all,
                    "لانتيرنس");
        boolean standPlur = lampStandPhraseHit(all,
                true, true)
                || !bagsReplacePhrase(all,
                    "شمعة ستاندس", " ").equals(all)
                || !bagsReplacePhrase(all,
                    "شمعدان ستاندس", " ").equals(all);
        boolean standSing = lampStandSingularHit(all)
                || !bagsReplacePhrase(all,
                    "شمعة ستاند", " ").equals(all)
                || !bagsReplacePhrase(all,
                    "شمعدان ستاند", " ").equals(all)
                || !bagsReplacePhrase(all,
                    "معمد شموع", " ").equals(all);
        StringBuilder phrase = new StringBuilder();
        if (misSing || tableSing) {
            phrase.append(design ? "تصميم المصباح"
                    : photo ? (tableSing
                        ? "صورة مصباح طاولة"
                        : "صورة مصباح")
                    : tableSing ? "مصباح طاولة"
                    : "مصباح");
        }
        if (misPlur || tablePlur) {
            if (phrase.length() > 0) phrase.append(' ');
            phrase.append(design ? "تصميم المصابيح"
                    : photo ? (tablePlur
                        ? "صورة مصابيح طاولة"
                        : "صورة مصابيح")
                    : tablePlur ? "مصابيح طاولة"
                    : "مصابيح");
        }
        if (fanSing) {
            if (phrase.length() > 0) phrase.append(' ');
            phrase.append(design ? "تصميم الفانوس"
                    : photo ? "صورة فانوس" : "فانوس");
        }
        if (fanPlur) {
            if (phrase.length() > 0) phrase.append(' ');
            phrase.append(design ? "تصميم الفوانيس"
                    : photo ? "صورة فوانيس" : "فوانيس");
        }
        if (standSing) {
            if (phrase.length() > 0) phrase.append(' ');
            phrase.append(design
                    ? "تصميم قاعدة الشموع"
                    : photo ? "صورة قاعدة الشموع"
                    : "قاعدة الشموع");
        }
        if (standPlur) {
            if (phrase.length() > 0) phrase.append(' ');
            phrase.append(design
                    ? "تصميم قواعد الشموع"
                    : photo ? "صورة قواعد الشموع"
                    : "قواعد الشموع");
        }
        if (phrase.length() == 0) {
            phrase.append("مصباح");
        }
        String core = lampSanitizeQuery(ar);
        StringBuilder kept = new StringBuilder();
        String[] toks = core.split("\\s+");
        for (int i = 0; i < toks.length; i++) {
            String tok = toks[i];
            if (tok.isEmpty() || tok.equals("مصباح")) {
                continue;
            }
            boolean marker = tok.equals("صورة")
                    || tok.equals("صور")
                    || tok.equals("تصميم")
                    || tok.equalsIgnoreCase("photo")
                    || tok.equalsIgnoreCase("photos")
                    || tok.equalsIgnoreCase("picture")
                    || tok.equalsIgnoreCase("pictures")
                    || tok.equalsIgnoreCase("design")
                    || tok.equals("תמונת")
                    || tok.equals("תמונות")
                    || tok.equals("עיצוב");
            if (marker && (photo || design)) {
                boolean prevOurs = i > 0
                        && toks[i - 1].equals("مصباح");
                boolean nextOurs = i + 1 < toks.length
                        && toks[i + 1].equals("مصباح");
                if (prevOurs || nextOurs) continue;
            }
            if (kept.length() > 0) kept.append(' ');
            kept.append(tok);
        }
        return (kept + " " + phrase).trim()
                .replaceAll("\\s+", " ");
    }

    private static String lampCleanTitle(
            String title) {
        return lampStripSong(lampStripPhoto(
                lampStripCredit(title)));
    }

    /** שער תוצאות אחיד לכל המשפחות כולל מנורה/
        מעמד־נרות (חיפוש בלבד). */
    static java.util.List<Song> lampArabicOnly(
            java.util.List<Song> in, String arabicQuery,
            String rawQuery) {
        return familyArabicOnly(in, arabicQuery, rawQuery);
    }

    static int lampAwareScore(Song s,
            String arabicQuery, String rawQuery) {
        return familyAwareScore(s, arabicQuery, rawQuery);
    }

    /** הצעות אחידות לכל המשפחות כולל מנורה/
        מעמד־נרות (חיפוש בלבד). */
    static java.util.List<String>
            lampCleanSuggestions(
            java.util.List<String> raw, String query) {
        return familyCleanSuggestions(raw, query);
    }

    static boolean lampPlaylistNoise(String title,
                                     String query) {
        return familyPlaylistNoise(title, query);
    }

    static boolean lampPlaylistBelongs(String title,
            String uploader, String artistAr,
            String artistHe, boolean explicitLamp) {
        return familyPlaylistBelongs(title, uploader,
                artistAr, artistHe, false, false, false,
                false, false, false, false, false, false,
                false, false, false, false, false, false,
                false, false, false, false, false, false,
                explicitLamp, explicitLamp, false,
                false, false);
    }

    // פנסים על שם הזמר — كشاف/الكشاف/كشافات/
    // مصباح يدوي/صورة كشاف, flashlight/flashlights/
    // flashlight photo/torch, פיירוז פנס/פנסים/
    // בפנסים/הפנסים/לפנס/פנס יד/תמונת פנס כולל
    // תחיליות מחוברות וסמיכות (كشاف فيروز/كشاف
    // يدوي/פנסי רחוב) — משפחה נפרדת (flashlight)
    // מכל 22 המשפחות הקודמות עד מנורה/מעמד:
    // בקשה לפנס לא מצילה מנורה/נרות/פמוטים וכו'
    // ולהפך, ובקשה לשתי משפחות שומרת את שתיהן.
    // בפרט مصباح يدوي הוא פנס, לא בקשת מנורה,
    // ו־lamp אינו flashlight. אחיד בשער/הצעות/
    // אלבומים/דף־זמר בכל כתב דרך פונקציות family
    // למטה, בקשה מפורשת בכל כתב נשמרת בין־כתבית
    // ובין יחיד לרבים, כוונות בלי ערבית מזויפת
    // לכל צורה בנפרד, קרדיט־עיצוב בשיר אמיתי
    // עובר. מילה־בשיר/צירוף לגיטימי: ضوء الكشاف/
    // نور الكشاف, flashlight song, אור הפנס,
    // ו־torch כשיר מוכר (torch song/singer, carry/
    // passing the torch, Olympic torch, torch
    // light) ו־לפיד בעברית אינם פנס מסחרי ואינם
    // בקשת פנס; torch חשוף הוא פנס בריטי. גם
    // كشافي/كشافها (שייכות) ו־كالكشاف (דימוי)
    // אינם כאן — הבדיקה הערבית מדויקת לטוקן.
    // كشاف/flashlight/פנס חשופים מחוץ לצירופים
    // המוכרים הם הצורה המסחרית. אינם גרסה קצרה,
    // גם פנס קצר/كشاف قصير/short flashlight
    // כמוצר. גבולות כנים: פנסי חשופה נסגרת
    // כסמיכות מסחרית גם ככינוי שייכות, كشاف
    // כשם־שיר/צופה בלי צירוף מוכר ו־torchlight
    // חשוף אינם מוכרעים כאן (torchlight לא נסגר).
    private static final String[][] FLASHLIGHT_CREDIT = {
        {"تصميم الكشافات", "الكشافات"},
        {"تصميم كشافات", "كشافات"},
        {"تصميم الكشاف", "الكشاف"},
        {"تصميم كشاف", "كشاف"},
        {"تصميم المصابيح اليدوية",
            "المصابيح اليدوية"},
        {"تصميم مصابيح يدوية", "مصابيح يدوية"},
        {"تصميم المصباح اليدوي", "المصباح اليدوي"},
        {"تصميم مصباح يدوي", "مصباح يدوي"},
        {"flashlights design", "flashlights"},
        {"flashlight design", "flashlight"},
        {"torches design", "torches"},
        {"torch design", "torch"},
        {"עיצוב הפנסים", "הפנסים"},
        {"עיצוב פנסים", "פנסים"},
        {"עיצוב הפנס", "הפנס"},
        {"עיצוב פנסי יד", "פנסי יד"},
        {"עיצוב פנס יד", "פנס יד"},
        {"עיצוב פנס", "פנס"}};
    private static final String[][] FLASHLIGHT_PHOTO = {
        {"صورة الكشافات", "الكشافات"},
        {"صور الكشافات", "الكشافات"},
        {"صورة كشافات", "كشافات"},
        {"صور كشافات", "كشافات"},
        {"صورة الكشاف", "الكشاف"},
        {"صور الكشاف", "الكشاف"},
        {"صورة كشاف", "كشاف"},
        {"صور كشاف", "كشاف"},
        {"صورة المصابيح اليدوية",
            "المصابيح اليدوية"},
        {"صور المصابيح اليدوية",
            "المصابيح اليدوية"},
        {"صورة مصابيح يدوية", "مصابيح يدوية"},
        {"صور مصابيح يدوية", "مصابيح يدوية"},
        {"صورة المصباح اليدوي", "المصباح اليدوي"},
        {"صور المصباح اليدوي", "المصباح اليدوي"},
        {"صورة مصباح يدوي", "مصباح يدوي"},
        {"صور مصباح يدوي", "مصباح يدوي"},
        {"flashlights photos", "flashlights"},
        {"flashlights photo", "flashlights"},
        {"flashlights pictures", "flashlights"},
        {"flashlights picture", "flashlights"},
        {"flashlight photos", "flashlight"},
        {"flashlight photo", "flashlight"},
        {"flashlight pictures", "flashlight"},
        {"flashlight picture", "flashlight"},
        {"torches photos", "torches"},
        {"torches photo", "torches"},
        {"torch photos", "torch"},
        {"torch photo", "torch"},
        {"torch pictures", "torch"},
        {"torch picture", "torch"},
        {"תמונות הפנסים", "הפנסים"},
        {"תמונת הפנסים", "הפנסים"},
        {"תמונות פנסים", "פנסים"},
        {"תמונת פנסים", "פנסים"},
        {"תמונות הפנס", "הפנס"},
        {"תמונת הפנס", "הפנס"},
        {"תמונות פנס", "פנס"},
        {"תמונת פנסי יד", "פנסי יד"},
        {"תמונת פנס יד", "פנס יד"},
        {"תמונת פנס", "פנס"}};
    // צירוף־שיר/לגיטימי, לא פנס מסחרי, וצורותיו
    // המומרות (פלاشליغت אغنية/אור هفنس) בשאילתה
    // מומרת בלבד.
    private static final String[] FLASHLIGHT_SONG = {
        "على ضوء الكشاف", "على نور الكشاف",
        "ضوء الكشاف", "نور الكشاف",
        "ضوء كشاف", "نور كشاف",
        "أغنية الكشاف", "أغنية كشاف",
        "أغنية الشعلة", "ضوء الشعلة",
        "flashlight song", "flashlights song",
        "flashlight singer", "flashlight light",
        "torch song", "torches song",
        "torch singer", "torch light",
        "carry the torch", "carrying the torch",
        "passing the torch", "pass the torch",
        "olympic torch",
        "לאור הפנסים", "אור הפנסים",
        "לאור הפנס", "אור הפנס",
        "לאור פנסים", "אור פנסים",
        "לאור פנס", "אור פנס",
        "לאור הלפיד", "אור הלפיד",
        "לאור לפיד", "אור לפיד",
        "فلاشليغت أغنية", "تورتش أغنية",
        "أور هفنس", "اور هفنس", "لاور هفنس",
        "أور هفنسيم", "اور هفنسيم"};
    // مصباح يدوي/פנס יד כצירוף פנס אחד בכל כתב,
    // כולל תחיליות מחוברות לערבית; مصباح/מנורה
    // לבדם הם משפחת מנורה, לא כאן.
    private static final String[] FLASHLIGHT_HAND = {
        "وبالمصابيح اليدوية", "بالمصابيح اليدوية",
        "والمصابيح اليدوية", "للمصابيح اليدوية",
        "المصابيح اليدوية", "مصابيح يدوية",
        "وبالمصباح اليدوي", "بالمصباح اليدوي",
        "والمصباح اليدوي", "للمصباح اليدوي",
        "المصباح اليدوي", "مصباح يدوي",
        "بمصابيح يدوية", "ومصابيح يدوية",
        "بمصباح يدوي", "ومصباح يدوي",
        "لمصباح يدوي", "مصباح يد",
        "פנסים ידניים", "פנסי יד",
        "פנס ידני", "פנס יד",
        "hand flashlights", "hand flashlight",
        "hand torches", "hand torch"};

    /** כותרת בלי קרדיט־עיצוב־פנס: הקרדיט אינו
        רעש, אבל רעש אחר באותה כותרת נשאר. */
    static String flashlightStripCredit(String title) {
        String out = title == null ? "" : title;
        for (String[] p : FLASHLIGHT_CREDIT) {
            out = bagsReplacePhrase(out, p[0], " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** صورة كشاف/flashlight photo/תמונת פנס
        כצירוף אחד: מילה־תמונה צמודה אינה בקשת
        תמונות־בלבד. */
    static String flashlightStripPhoto(String title) {
        String out = title == null ? "" : title;
        for (String[] p : FLASHLIGHT_PHOTO) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** בלי צירוף־השיר: ضوء الكشاف/flashlight
        song/אור הפנס לבדם אינם פנס מסחרי ואינם
        בקשת פנס. */
    static String flashlightStripSong(String title) {
        String out = title == null ? "" : title;
        for (String p : FLASHLIGHT_SONG) {
            out = bagsReplacePhrase(out, p, " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    static boolean flashlightSongPhraseHit(
            String title) {
        if (title == null) return false;
        return !flashlightStripSong(title)
                .equalsIgnoreCase(title.trim()
                    .replaceAll("\\s+", " "));
    }

    /** בלי צירוף مصباح يدوي/פנס יד: הוא פנס,
        לא מנורה — משפחת מנורה משתמשת בזה כדי
        שלא תציל/תידחה עליו. */
    private static String flashlightStripHand(
            String text) {
        String out = text == null ? "" : text;
        for (String p : FLASHLIGHT_HAND) {
            out = bagsReplacePhrase(out, p, " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    private static String flashlightHandToCanonical(
            String text) {
        String out = text == null ? "" : text;
        for (String p : FLASHLIGHT_HAND) {
            out = bagsReplacePhrase(out, p, "كشاف");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    private static boolean flashlightHandHit(
            String text, boolean pluralOnly) {
        if (text == null) return false;
        String[] plural = {"المصابيح اليدوية",
            "مصابيح يدوية", "بالمصابيح اليدوية",
            "פנסים ידניים", "פנסי יד",
            "hand flashlights", "hand torches"};
        String[] singular = {"المصباح اليدوي",
            "مصباح يدوي", "بالمصباح اليدوي",
            "والمصباح اليدوي", "للمصباح اليدوي",
            "بمصباح يدوي", "مصباح يد",
            "פנס ידני", "פנס יד",
            "hand flashlight", "hand torch"};
        for (String p : plural) {
            if (!bagsReplacePhrase(text, p, " ")
                    .equals(text)) return true;
        }
        if (pluralOnly) return false;
        for (String p : singular) {
            if (!bagsReplacePhrase(text, p, " ")
                    .equals(text)) return true;
        }
        return false;
    }

    private static boolean flashlightBaseHit(
            String text) {
        if (text == null || text.trim().isEmpty()) {
            return false;
        }
        String clean = flashlightStripSong(text);
        // ערבית מדויקת לטוקן (بالكشاف/كشاف فيروز/
        // كشافات الشارع) וצירוף مصباح يدوي;
        // كشافي/كالكشاف אינם כאן.
        if (candlestickArabicBaseHit(clean,
                "كشافات", "كشاف")
                || flashlightHandHit(clean, false)) {
            return true;
        }
        // לטינית בטוקן שלם בלבד: torchlight אינו
        // torch, ו־torch song הוסר למעלה.
        if (hatLatinHit(clean, "flashlights",
                "flashlight", "torches", "torch")) {
            return true;
        }
        // עברית כולל תחיליות מחוברות וסמיכות
        // (בפנסים/הפנסים/לפנס/פנסי רחוב).
        // ם מנורמלת ל־מ במפתח העברי.
        return candlestickHebrewFormHit(clean, "פנסימ")
                || candlestickHebrewFormHit(clean, "פנסי")
                || candlestickHebrewFormHit(clean, "פנס");
    }

    private static boolean flashlightFakeHit(
            String query) {
        if (query == null) return false;
        // הצורה שהמרת־השאילתה הישנה יצרה
        // (flashlight חיפש فلاشليغت, torch חיפש
        // تورتش, פנס חיפש فنس, פנסים חיפשו فنسيم,
        // בפנסים بفنسيم) כש־Net מקבל רק שאילתה
        // מומרת (הצעות): מזוהה כבקשה, לא מוצגת
        // כערבית. צירוף־שיר מומר הוסר למעלה
        // ואינו בקשה. טוקן שלם בלבד.
        String clean = flashlightStripSong(query);
        java.util.Set<String> toks =
                new java.util.HashSet<>(java.util.Arrays
                        .asList(Logic.normalizeArabicKey(
                                clean).split("\\s+")));
        for (String fake : new String[]{
                "فلاشليغتس", "فلاشليغت",
                "تورتشيس", "تورتش"}) {
            if (toks.contains(fake)) return true;
        }
        return candlestickFakeFormHit(clean, "فنسيم")
                || candlestickFakeFormHit(clean, "فنسي")
                || candlestickFakeFormHit(clean, "فنس");
    }

    /** כותרת פנסים (קרדיט־עיצוב או צירוף־שיר
        לבדם אינם כותרת כזו). */
    static boolean flashlightTitleHit(String title) {
        return flashlightBaseHit(
                flashlightStripCredit(title));
    }

    /** בקשת פנסים מפורשת בכל כתב, כולל צורת
        صورة X וקרדיט־עיצוב וצורה מזויפת מהמרה
        ישנה; ضوء الكشاف/flashlight song/אור
        הפנס/torch song לבדם אינם בקשה. */
    static boolean flashlightExplicitQuery(
            String query) {
        if (query == null) return false;
        return flashlightBaseHit(query)
                || flashlightFakeHit(query);
    }

    /** שאילתה גולמית שהיא רק צירוף־שיר (ضوء
        الكشاف/flashlight song/אור הפנס): ההמרה
        שלה אינה בקשת פנס מסחרי ולא מצילה כותרת. */
    private static boolean flashlightSongOnlyQuery(
            String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return false;
        }
        String stripped = flashlightStripSong(raw);
        if (flashlightExplicitQuery(stripped)) {
            return false;
        }
        return !stripped.equalsIgnoreCase(
                raw.trim().replaceAll("\\s+", " "));
    }

    static boolean flashlightNoiseHit(String title,
                                      String query) {
        return flashlightTitleHit(title)
                && !(flashlightExplicitQuery(query)
                    && !flashlightSongOnlyQuery(query));
    }

    /** כל צורות המשפחה בכל כתב לצורה קנונית
        אחת (كشاف), כדי שכותרת בכתב אחר תתאים
        לבקשה מפורשת בין־כתבית ובין יחיד לרבים,
        וצורה מזויפת הופכת לערבית אמיתית. טוקן/
        צירוף שלם בלבד, כדי ש־كشافي/torch song
        לא ייפגעו (צירוף־השיר מוסר לפני כן
        ב־sanitize). */
    private static String flashlightCanonicalForms(
            String text) {
        String out = flashlightHandToCanonical(
                text == null ? "" : text);
        for (String form : new String[]{
                "flashlights", "flashlight",
                "torches", "torch"}) {
            out = bagsReplaceToken(out, form, "كشاف");
        }
        for (String base : new String[]{"פנסים",
                "פנסי", "פנס"}) {
            for (String pre : new String[]{"ובה",
                    "ולה", "וב", "ול", "וה", "בה", "לה",
                    "שה", "ב", "ל", "ה", "ו", "מה", "מ",
                    "ש", ""}) {
                out = bagsReplaceToken(out, pre + base,
                        "كشاف");
            }
        }
        for (String base : new String[]{"كشافات",
                "كشاف"}) {
            for (String pre : new String[]{"وال",
                    "بال", "لل", "ول", "وب", "وبال",
                    "ولل", "فال", "ال", "و", "ب", "ل",
                    "ف", ""}) {
                out = bagsReplaceToken(out, pre + base,
                        "كشاف");
            }
        }
        for (String fake : new String[]{
                "فلاشليغتس", "فلاشليغت",
                "تورتشيس", "تورتش"}) {
            out = bagsReplaceToken(out, fake, "كشاف");
        }
        for (String base : new String[]{"فنسيم",
                "فنسي", "فنس"}) {
            for (String pre : new String[]{"وبه",
                    "وله", "وب", "ول", "وه", "به", "له",
                    "شه", "ب", "ه", "ل", "و", "مه", "م",
                    "ش", ""}) {
                out = bagsReplaceToken(out, pre + base,
                        "كشاف");
            }
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** שאילתה לבדיקות Logic: צירוף תמונת־/
        עיצוב־פנס הופך לבקשת המשפחה בלבד, כדי
        שלא יציל כותרת תמונות־בלבד/עיצוב־בלבד;
        צירוף־שיר מוסר כדי שלא יהפוך לבקשה
        מסחרית. */
    static String flashlightSanitizeQuery(
            String query) {
        String out = query == null ? "" : query;
        out = flashlightStripSong(out);
        out = flashlightStripPhoto(out);
        for (String[] p : FLASHLIGHT_CREDIT) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        return flashlightCanonicalForms(out);
    }

    /** כוונת חיפוש בערבית אמיתית, בלי תעתיק
        מזויף, לכל צורה בנפרד: flashlight/פנס/
        torch→كشاف, flashlights/פנסים→كشافات,
        مصباح يدوي/פנס יד→مصباح يدوي, flashlight
        photo/תמונת פנס→صورة كشاف, flashlight
        design/עיצוב פנס→تصميم الكشاف; יחיד
        ורבים יחד שומרים את כולם. שם הזמר מההמרה
        הקיימת נשמר; רק צורת הפנס מוחלפת, וצורת
        صورة/تصميم של משפחה אחרת לא נמחקת.
        צירוף־שיר לבדו אינו כוונת פנס. */
    static String flashlightQueryToArabic(
            String rawQuery, String arabicQuery) {
        String ar = arabicQuery == null ? "" : arabicQuery;
        String raw = rawQuery == null ? "" : rawQuery;
        if (flashlightSongOnlyQuery(raw)) {
            if (raw.contains("كشاف")
                    || raw.contains("شعلة")
                    || flashlightSongPhraseHit(ar)) {
                return ar;
            }
            String out = ar;
            for (String form : new String[]{
                    "كشافات", "كشاف",
                    "فلاشليغتس", "فلاشليغت",
                    "تورتشيس", "تورتش",
                    "فنسيم", "فنسي", "فنس"}) {
                out = bagsReplaceToken(out, form, " ");
            }
            return out.replaceAll("\\s+", " ").trim();
        }
        if (!flashlightExplicitQuery(raw)
                && !flashlightExplicitQuery(ar)) {
            return ar;
        }
        String all = flashlightStripSong(raw + " " + ar);
        String low = all.toLowerCase();
        boolean design = false;
        for (String[] p : FLASHLIGHT_CREDIT) {
            if (low.contains(p[0].toLowerCase())
                    || all.contains(p[0])) {
                design = true; break;
            }
        }
        boolean photo = false;
        if (!design) {
            for (String[] p : FLASHLIGHT_PHOTO) {
                if (low.contains(p[0].toLowerCase())
                        || all.contains(p[0])) {
                    photo = true; break;
                }
            }
        }
        boolean handPlur = flashlightHandHit(all, true);
        boolean handSing = flashlightHandHit(all, false)
                && !handPlur;
        // יחיד/רבים בלי צירוף היד, כדי ש־פנס יד
        // לא יוסיף גם كشاف וגם مصباح يدوي
        String noHand = flashlightStripHand(all);
        boolean sing = hatLatinHit(noHand,
                    "flashlight", "torch")
                || candlestickArabicBaseHit(noHand,
                    "كشاف")
                || candlestickHebrewFormHit(noHand, "פנס")
                || candlestickHebrewFormHit(noHand, "פנסי")
                || candlestickFakeFormHit(noHand,
                    "فلاشليغت")
                || candlestickFakeFormHit(noHand, "تورتش")
                || candlestickFakeFormHit(noHand, "فنس")
                || candlestickFakeFormHit(noHand, "فنسي");
        boolean plur = hatLatinHit(noHand,
                    "flashlights", "torches")
                || candlestickArabicBaseHit(noHand,
                    "كشافات")
                || candlestickHebrewFormHit(noHand,
                    "פנסימ")
                || candlestickFakeFormHit(noHand,
                    "فلاشليغتس")
                || candlestickFakeFormHit(noHand,
                    "تورتشيس")
                || candlestickFakeFormHit(noHand,
                    "فنسيم");
        StringBuilder phrase = new StringBuilder();
        if (sing) {
            phrase.append(design ? "تصميم الكشاف"
                    : photo ? "صورة كشاف" : "كشاف");
        }
        if (plur) {
            if (phrase.length() > 0) phrase.append(' ');
            phrase.append(design ? "تصميم الكشافات"
                    : photo ? "صورة كشافات"
                    : "كشافات");
        }
        if (handSing) {
            if (phrase.length() > 0) phrase.append(' ');
            phrase.append(design
                    ? "تصميم المصباح اليدوي"
                    : photo ? "صورة مصباح يدوي"
                    : "مصباح يدوي");
        }
        if (handPlur) {
            if (phrase.length() > 0) phrase.append(' ');
            phrase.append(design
                    ? "تصميم المصابيح اليدوية"
                    : photo ? "صورة مصابيح يدوية"
                    : "مصابيح يدوية");
        }
        if (phrase.length() == 0) {
            phrase.append("كشاف");
        }
        String core = flashlightSanitizeQuery(ar);
        StringBuilder kept = new StringBuilder();
        String[] toks = core.split("\\s+");
        for (int i = 0; i < toks.length; i++) {
            String tok = toks[i];
            if (tok.isEmpty() || tok.equals("كشاف")) {
                continue;
            }
            boolean marker = tok.equals("صورة")
                    || tok.equals("صور")
                    || tok.equals("تصميم")
                    || tok.equalsIgnoreCase("photo")
                    || tok.equalsIgnoreCase("photos")
                    || tok.equalsIgnoreCase("picture")
                    || tok.equalsIgnoreCase("pictures")
                    || tok.equalsIgnoreCase("design")
                    || tok.equals("תמונת")
                    || tok.equals("תמונות")
                    || tok.equals("עיצוב");
            if (marker && (photo || design)) {
                boolean prevOurs = i > 0
                        && toks[i - 1].equals("كشاف");
                boolean nextOurs = i + 1 < toks.length
                        && toks[i + 1].equals("كشاف");
                if (prevOurs || nextOurs) continue;
            }
            if (kept.length() > 0) kept.append(' ');
            kept.append(tok);
        }
        return (kept + " " + phrase).trim()
                .replaceAll("\\s+", " ");
    }

    private static String flashlightCleanTitle(
            String title) {
        return flashlightStripSong(
                flashlightStripPhoto(
                    flashlightStripCredit(title)));
    }

    /** שער תוצאות אחיד לכל המשפחות כולל פנסים
        (חיפוש בלבד). */
    static java.util.List<Song> flashlightArabicOnly(
            java.util.List<Song> in, String arabicQuery,
            String rawQuery) {
        return familyArabicOnly(in, arabicQuery, rawQuery);
    }

    static int flashlightAwareScore(Song s,
            String arabicQuery, String rawQuery) {
        return familyAwareScore(s, arabicQuery, rawQuery);
    }

    /** הצעות אחידות לכל המשפחות כולל פנסים
        (חיפוש בלבד). */
    static java.util.List<String>
            flashlightCleanSuggestions(
            java.util.List<String> raw, String query) {
        return familyCleanSuggestions(raw, query);
    }

    static boolean flashlightPlaylistNoise(
            String title, String query) {
        return familyPlaylistNoise(title, query);
    }

    static boolean flashlightPlaylistBelongs(
            String title, String uploader,
            String artistAr, String artistHe,
            boolean explicitFlashlight) {
        return familyPlaylistBelongs(title, uploader,
                artistAr, artistHe, false, false, false,
                false, false, false, false, false, false,
                false, false, false, false, false, false,
                false, false, false, false, false, false,
                false, false, explicitFlashlight,
                false, false);
    }

    // מפתחות ומחזיקי מפתחות על שם הזמר —
    // مفتاح/المفتاح/مفاتيح/سلسلة مفاتيح/حلقة
    // مفاتيح/صورة مفتاح, key/keys/keychain/
    // keychains/key ring/key photo, פיירוז
    // מפתח/מפתחות/מחזיק מפתחות/מחזיקי
    // מפתחות/תמונת מפתח כולל תחיליות מחוברות
    // וסמיכות (مفتاح فيروز/مفاتيح فيروز/במפתחות/
    // המפתחות/למפתח) — משפחה נפרדת (keys) מכל
    // 23 המשפחות הקודמות עד פנסים: בקשה למפתח
    // לא מצילה سلسلة/חולייה/טבעת וכו' ולהפך,
    // ובקשה לשתי משפחות שומרת את שתיהן. בפרט
    // سلسلة مفاتيح אינה בקשת חולייה/שרשרת ולהפך
    // (سلسلة לבדה היא חולייה), حلقة مفاتيح אינה
    // حلقة לבדה, ו־key ring אינו טבעת ולהפך.
    // אחיד בשער/הצעות/אלבומים/דף־זמר בכל כתב
    // דרך פונקציות family למטה, בקשה מפורשת בכל
    // כתב נשמרת בין־כתבית ובין יחיד לרבים,
    // כוונות בלי ערבית מזויפת לכל צורה בנפרד
    // (key/מפתח→مفتاح, keys/מפתחות→مفاتيح,
    // keychain/מחזיק מפתחות→سلسلة مفاتيح,
    // key photo/תמונת מפתח→صورة مفتاح,
    // key design/עיצוב מפתח→تصميم المفتاح),
    // קרדיט־עיצוב בשיר אמיתי עובר. מילה־בשיר/
    // צירוף לגיטימי: مفتاح القلب/مفتاح قلبي,
    // key to my heart, מפתח הלב/מפתח ללב,
    // مفتاح موسيقي/מפתח מוזיקלי/מפתח סול,
    // musical key/key signature/piano keys,
    // chroma key, low/high key אינם מפתח מסחרי
    // ואינם בקשת מפתח; مقام לבדו אינו כאן.
    // مفتاح/key/מפתח חשופים מחוץ לצירופים
    // המוכרים הם הצורה המסחרית. אינם גרסה
    // קצרה, גם מפתח קצר/مفتاح قصير/short key
    // כמוצר. גבולות כנים: מفتاحي/مفاتيحها
    // (שייכות) ו־كالمفتاح (דימוי) אינם כאן —
    // הבדיקה הערבית מדויקת לטוקן; مفتح המזויפת
    // (מפתח בהמרה ישנה) היא גם מילה ערבית,
    // ולכן שאילתת مفتح בערבית תקרא כבקשת מפתח
    // במסלול ההצעות־המומרות בלבד; key כטון
    // מוזיקלי חשוף בלי musical/signature
    // ו־מפתחי כשיייכות אינם מוכרעים כאן.
    private static final String[][] KEYS_CREDIT = {
        {"تصميم مفتاح وقفل", "مفتاح وقفل"},
        {"key and lock design", "key and lock"},
        {"עיצוב מפתח ומנעול", "מפתח ומנעול"},
        {"تصميم سلاسل المفاتيح", "سلاسل المفاتيح"},
        {"تصميم سلاسل مفاتيح", "سلاسل مفاتيح"},
        {"تصميم سلسلة المفاتيح", "سلسلة المفاتيح"},
        {"تصميم سلسلة مفاتيح", "سلسلة مفاتيح"},
        {"تصميم حلقات المفاتيح", "حلقات المفاتيح"},
        {"تصميم حلقات مفاتيح", "حلقات مفاتيح"},
        {"تصميم حلقة المفاتيح", "حلقة المفاتيح"},
        {"تصميم حلقة مفاتيح", "حلقة مفاتيح"},
        {"تصميم المفاتيح", "المفاتيح"},
        {"تصميم مفاتيح", "مفاتيح"},
        {"تصميم المفتاح", "المفتاح"},
        {"تصميم مفتاح", "مفتاح"},
        {"keychains design", "keychains"},
        {"keychain design", "keychain"},
        {"keyrings design", "keyrings"},
        {"keyring design", "keyring"},
        {"key rings design", "key rings"},
        {"key ring design", "key ring"},
        {"key chains design", "key chains"},
        {"key chain design", "key chain"},
        {"keys design", "keys"},
        {"key design", "key"},
        {"עיצוב מחזיקי המפתחות", "מחזיקי המפתחות"},
        {"עיצוב מחזיקי מפתחות", "מחזיקי מפתחות"},
        {"עיצוב מחזיק המפתחות", "מחזיק המפתחות"},
        {"עיצוב מחזיק מפתחות", "מחזיק מפתחות"},
        {"עיצוב המפתחות", "המפתחות"},
        {"עיצוב מפתחות", "מפתחות"},
        {"עיצוב המפתח", "המפתח"},
        {"עיצוב מפתח", "מפתח"}};
    private static final String[][] KEYS_PHOTO = {
        {"صورة مفتاح وقفل", "مفتاح وقفل"},
        {"صور مفتاح وقفل", "مفتاح وقفل"},
        {"key and lock photos", "key and lock"},
        {"key and lock photo", "key and lock"},
        {"תמונות מפתח ומנעול", "מפתח ומנעול"},
        {"תמונת מפתח ומנעול", "מפתח ומנעול"},
        {"صورة سلاسل المفاتيح", "سلاسل المفاتيح"},
        {"صور سلاسل المفاتيح", "سلاسل المفاتيح"},
        {"صورة سلاسل مفاتيح", "سلاسل مفاتيح"},
        {"صور سلاسل مفاتيح", "سلاسل مفاتيح"},
        {"صورة سلسلة المفاتيح", "سلسلة المفاتيح"},
        {"صور سلسلة المفاتيح", "سلسلة المفاتيح"},
        {"صورة سلسلة مفاتيح", "سلسلة مفاتيح"},
        {"صور سلسلة مفاتيح", "سلسلة مفاتيح"},
        {"صورة حلقات المفاتيح", "حلقات المفاتيح"},
        {"صور حلقات المفاتيح", "حلقات المفاتيح"},
        {"صورة حلقات مفاتيح", "حلقات مفاتيح"},
        {"صور حلقات مفاتيح", "حلقات مفاتيح"},
        {"صورة حلقة المفاتيح", "حلقة المفاتيح"},
        {"صور حلقة المفاتيح", "حلقة المفاتيح"},
        {"صورة حلقة مفاتيح", "حلقة مفاتيح"},
        {"صور حلقة مفاتيح", "حلقة مفاتيح"},
        {"صورة المفاتيح", "المفاتيح"},
        {"صور المفاتيح", "المفاتيح"},
        {"صورة مفاتيح", "مفاتيح"},
        {"صور مفاتيح", "مفاتيح"},
        {"صورة المفتاح", "المفتاح"},
        {"صور المفتاح", "المفتاح"},
        {"صورة مفتاح", "مفتاح"},
        {"صور مفتاح", "مفتاح"},
        {"keychains photos", "keychains"},
        {"keychains photo", "keychains"},
        {"keychains pictures", "keychains"},
        {"keychains picture", "keychains"},
        {"keychain photos", "keychain"},
        {"keychain photo", "keychain"},
        {"keychain pictures", "keychain"},
        {"keychain picture", "keychain"},
        {"keyrings photos", "keyrings"},
        {"keyrings photo", "keyrings"},
        {"keyring photos", "keyring"},
        {"keyring photo", "keyring"},
        {"key rings photos", "key rings"},
        {"key rings photo", "key rings"},
        {"key ring photos", "key ring"},
        {"key ring photo", "key ring"},
        {"key ring pictures", "key ring"},
        {"key ring picture", "key ring"},
        {"key chains photos", "key chains"},
        {"key chains photo", "key chains"},
        {"key chain photos", "key chain"},
        {"key chain photo", "key chain"},
        {"keys photos", "keys"},
        {"keys photo", "keys"},
        {"keys pictures", "keys"},
        {"keys picture", "keys"},
        {"key photos", "key"},
        {"key photo", "key"},
        {"key pictures", "key"},
        {"key picture", "key"},
        {"תמונות מחזיקי המפתחות", "מחזיקי המפתחות"},
        {"תמונת מחזיקי המפתחות", "מחזיקי המפתחות"},
        {"תמונות מחזיקי מפתחות", "מחזיקי מפתחות"},
        {"תמונת מחזיקי מפתחות", "מחזיקי מפתחות"},
        {"תמונות מחזיק המפתחות", "מחזיק המפתחות"},
        {"תמונת מחזיק המפתחות", "מחזיק המפתחות"},
        {"תמונות מחזיק מפתחות", "מחזיק מפתחות"},
        {"תמונת מחזיק מפתחות", "מחזיק מפתחות"},
        {"תמונות המפתחות", "המפתחות"},
        {"תמונת המפתחות", "המפתחות"},
        {"תמונות מפתחות", "מפתחות"},
        {"תמונת מפתחות", "מפתחות"},
        {"תמונות המפתח", "המפתח"},
        {"תמונת המפתח", "המפתח"},
        {"תמונות מפתח", "מפתח"},
        {"תמונת מפתח", "מפתח"}};
    // צירוף־שיר/לגיטימי, לא מפתח מסחרי, וצורותיו
    // המומרות (مفتح هلب/كيي مي هيارت) בשאילתה
    // מומרת בלבד.
    private static final String[] KEYS_SONG = {
        "مفاتيح القلب", "مفتاح القلب", "مفتاح قلبي",
        "مفتاح قلبها", "مفتاح قلبه", "مفتاح قلبك",
        "مفتاح النجاح", "مفتاح السعادة",
        "مفتاح الفرج", "مفتاح الحياة",
        "مفتاح المدينة", "المفتاح الموسيقي",
        "مفتاح موسيقي", "مفتاح صول", "مفتاح فا",
        "مفتاح المقام", "مفاتيح البيانو",
        "أغنية المفتاح", "أغنية مفتاح",
        "key to my heart", "keys to my heart",
        "key to the heart", "key to her heart",
        "key to his heart", "key to your heart",
        "key of my heart", "key to success",
        "key to happiness", "key to life",
        "key to the city", "musical keys",
        "musical key", "key signatures",
        "key signature", "piano keys", "piano key",
        "chroma key", "low key", "high key",
        "off key", "keys song", "key song",
        "מפתחות הלב", "מפתח הלב", "מפתח ללב",
        "מפתח ללבי", "מפתח לבי", "מפתח ההצלחה",
        "מפתח האושר", "מפתח החיים", "מפתח העיר",
        "המפתח המוזיקלי", "מפתח מוזיקלי",
        "מפתח סול", "מפתח פה",
        "مفتح هلب", "مفتح للب", "مفتحوت هلب",
        "مفتح موسيقي", "كيي مي هيارت",
        "كييس مي هيارت", "كيي هيارت",
        "كيي أغنية", "مفتح أغنية"};
    // מחזיק מפתחות כצירוף אחד בכל כתב: سلسلة
    // مفاتيح אינו חולייה, حلقة مفاتيح אינה حلقة
    // לבדה, key ring אינו טבעת, key chain אינו
    // חולייה. משפחות חולייה/טבעת מסירות את
    // הצירוף לפני הבדיקה שלהן.
    private static final String[] KEYS_HOLDER_CHAIN_SING = {
        "سلسلة المفاتيح", "سلسلة مفاتيح",
        "keychain", "key chain",
        "מחזיק המפתחות", "מחזיק מפתחות",
        "מחזיק המפתח", "מחזיק מפתח"};
    private static final String[] KEYS_HOLDER_CHAIN_PLUR = {
        "سلاسل المفاتيح", "سلاسل مفاتيح",
        "keychains", "key chains",
        "מחזיקי המפתחות", "מחזיקי מפתחות"};
    private static final String[] KEYS_HOLDER_RING_SING = {
        "حلقة المفاتيح", "حلقة مفاتيح",
        "keyring", "key ring"};
    private static final String[] KEYS_HOLDER_RING_PLUR = {
        "حلقات المفاتيح", "حلقات مفاتيح",
        "keyrings", "key rings"};
    // צורת מחזיק מזויפת מהמרה ישנה (key ring
    // חיפש كيي رينج, key chain חיפש كيي تشاين,
    // מחזיק מפתחות חיפש محزيق مفتحوت)
    private static final String[] KEYS_HOLDER_FAKE = {
        "كيي رينجس", "كيي رينج", "كيي تشاينس",
        "كيي تشاين", "محزيقي همفتحوت",
        "محزيق همفتحوت", "محزيقي مفتحوت",
        "محزيق مفتحوت", "محزيقي مفتح",
        "محزيق مفتح", "كييتشاينس", "كييتشاين"};

    /** כותרת בלי קרדיט־עיצוב־מפתח: הקרדיט אינו
        רעש, אבל רעש אחר באותה כותרת נשאר. */
    static String keysStripCredit(String title) {
        String out = title == null ? "" : title;
        for (String[] p : KEYS_CREDIT) {
            out = bagsReplacePhrase(out, p[0], " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** صورة مفتاح/key photo/תמונת מפתח כצירוף
        אחד: מילה־תמונה צמודה אינה בקשת
        תמונות־בלבד. */
    static String keysStripPhoto(String title) {
        String out = title == null ? "" : title;
        for (String[] p : KEYS_PHOTO) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** בלי צירוף־השיר: مفتاح القلب/key to my
        heart/מפתח הלב לבדם אינם מפתח מסחרי
        ואינם בקשת מפתח. */
    static String keysStripSong(String title) {
        String out = title == null ? "" : title;
        for (String p : KEYS_SONG) {
            out = bagsReplacePhrase(out, p, " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    static boolean keysSongPhraseHit(String title) {
        if (title == null) return false;
        return !keysStripSong(title)
                .equalsIgnoreCase(title.trim()
                    .replaceAll("\\s+", " "));
    }

    private static String[] keysHolderPhrases() {
        java.util.List<String> all =
                new java.util.ArrayList<>();
        for (String[] g : new String[][]{
                KEYS_HOLDER_CHAIN_PLUR,
                KEYS_HOLDER_CHAIN_SING,
                KEYS_HOLDER_RING_PLUR,
                KEYS_HOLDER_RING_SING,
                KEYS_HOLDER_FAKE}) {
            all.addAll(java.util.Arrays.asList(g));
        }
        return all.toArray(new String[0]);
    }

    /** בלי צירוף מחזיק־מפתחות: הוא מפתח, לא
        חולייה/טבעת — משפחות سلسلة/خاتم משתמשות
        בזה כדי שלא תציל/תידחה עליו. */
    static String keysStripHolder(String text) {
        String out = text == null ? "" : text;
        for (String p : keysHolderPhrases()) {
            out = bagsReplacePhrase(out, p, " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    static String keysHolderToCanonical(String text) {
        String out = text == null ? "" : text;
        // תחיליות מחוברות קודם (بسلسلة مفاتيح/
        // במחזיק מפתחות/وبحلقة مفاتيح), ואז הצירוף
        for (String p : keysHolderPhrases()) {
            for (String pre : new String[]{"ובה",
                    "ולה", "وبال", "وال", "بال", "لل",
                    "وب", "ول", "וה", "בה", "לה",
                    "ب", "ل", "ה", "ו", "מה", "מ",
                    "ש", ""}) {
                out = bagsReplacePhrase(out, pre + p,
                        "مفتاح");
            }
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    private static boolean keysHolderHit(String text,
            String[] phrases, String... fakes) {
        if (text == null) return false;
        for (String p : phrases) {
            if (!bagsReplacePhrase(text, p, " ")
                    .equals(text)) return true;
        }
        for (String p : fakes) {
            if (!bagsReplacePhrase(text, p, " ")
                    .equals(text)) return true;
        }
        return false;
    }

    private static boolean keysBaseHit(String text) {
        if (text == null || text.trim().isEmpty()) {
            return false;
        }
        // قفل ومفتاح/lock and key/מנעול ומפתח
        // הוא צירוף־מנעולים, לא בקשת מפתח
        String clean = locksStripLockKey(
                keysStripSong(text));
        // צירוף מחזיק בכל כתב, כולל תחיליות
        // מחוברות (بسلسلة مفاتيح/במחזיק מפתחות)
        if (keysHolderHit(clean, keysHolderPhrases())) {
            return true;
        }
        // ערבית מדויקת לטוקן (بالمفتاح/مفتاح
        // فيروز/مفاتيح فيروز); مفتاحي/كالمفتاح
        // אינם כאן.
        if (candlestickArabicBaseHit(clean,
                "مفاتيح", "مفتاح")) {
            return true;
        }
        // לטינית בטוקן שלם בלבד: keyboard/monkey
        // אינם key, ו־chroma key/piano keys הוסרו
        // למעלה כצירוף־שיר.
        if (hatLatinHit(clean, "keys", "key")) {
            return true;
        }
        // עברית כולל תחיליות מחוברות וסמיכות
        // (במפתחות/המפתחות/למפתח/מפתחות פיירוז).
        return candlestickHebrewFormHit(clean,
                "מפתחות")
                || candlestickHebrewFormHit(clean,
                    "מפתח");
    }

    private static boolean keysFakeHit(String query) {
        if (query == null) return false;
        // הצורה שהמרת־השאילתה הישנה יצרה (key
        // חיפש كيي, keys חיפשו كييس, keychain
        // חיפש كييتشاين, מפתח חיפש مفتح, מפתחות
        // חיפשו مفتحوت, במפתחות بمفتحوت) כש־Net
        // מקבל רק שאילתה מומרת (הצעות): מזוהה
        // כבקשה, לא מוצגת כערבית. צירוף־שיר מומר
        // הוסר למעלה ואינו בקשה. טוקן שלם בלבד.
        String clean = locksStripLockKey(
                keysStripSong(query));
        java.util.Set<String> toks =
                new java.util.HashSet<>(java.util.Arrays
                        .asList(Logic.normalizeArabicKey(
                                clean).split("\\s+")));
        for (String fake : new String[]{
                "كييتشاينس", "كييتشاين",
                "كييس", "كيي"}) {
            if (toks.contains(fake)) return true;
        }
        if (keysHolderHit(clean, KEYS_HOLDER_FAKE)) {
            return true;
        }
        return candlestickFakeFormHit(clean, "مفتحوت")
                || candlestickFakeFormHit(clean, "مفتح");
    }

    /** כותרת מפתחות (קרדיט־עיצוב או צירוף־שיר
        לבדם אינם כותרת כזו). */
    static boolean keysTitleHit(String title) {
        return keysBaseHit(keysStripCredit(title));
    }

    /** בקשת מפתחות מפורשת בכל כתב, כולל צורת
        صورة X וקרדיט־עיצוב וצורה מזויפת מהמרה
        ישנה; مفتاح القلب/key to my heart/מפתח
        הלב לבדם אינם בקשה. */
    static boolean keysExplicitQuery(String query) {
        if (query == null) return false;
        return keysBaseHit(query)
                || keysFakeHit(query);
    }

    /** שאילתה גולמית שהיא רק צירוף־שיר (مفتاح
        القلب/key to my heart/מפתח הלב): ההמרה
        שלה אינה בקשת מפתח מסחרי ולא מצילה כותרת. */
    private static boolean keysSongOnlyQuery(
            String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return false;
        }
        String stripped = keysStripSong(raw);
        if (keysExplicitQuery(stripped)) {
            return false;
        }
        return !stripped.equalsIgnoreCase(
                raw.trim().replaceAll("\\s+", " "));
    }

    static boolean keysNoiseHit(String title,
                                String query) {
        return keysTitleHit(title)
                && !(keysExplicitQuery(query)
                    && !keysSongOnlyQuery(query));
    }

    /** כל צורות המשפחה בכל כתב לצורה קנונית
        אחת (مفتاح), כדי שכותרת בכתב אחר תתאים
        לבקשה מפורשת בין־כתבית ובין יחיד לרבים,
        וצורה מזויפת הופכת לערבית אמיתית. טוקן/
        צירוף שלם בלבד, כדי ש־مفتاحي/keyboard/
        chroma key לא ייפגעו (צירוף־השיר מוסר
        לפני כן ב־sanitize). */
    private static String keysCanonicalForms(
            String text) {
        String out = keysHolderToCanonical(
                text == null ? "" : text);
        for (String form : new String[]{
                "keychains", "keychain", "keyrings",
                "keyring", "keys", "key"}) {
            out = bagsReplaceToken(out, form, "مفتاح");
        }
        for (String base : new String[]{"מפתחות",
                "מפתח"}) {
            for (String pre : new String[]{"ובה",
                    "ולה", "וב", "ול", "וה", "בה", "לה",
                    "שה", "ב", "ל", "ה", "ו", "מה", "מ",
                    "ש", ""}) {
                out = bagsReplaceToken(out, pre + base,
                        "مفتاح");
            }
        }
        for (String base : new String[]{"مفاتيح",
                "مفتاح"}) {
            for (String pre : new String[]{"وال",
                    "بال", "لل", "ول", "وب", "وبال",
                    "ولل", "فال", "ال", "و", "ب", "ل",
                    "ف", ""}) {
                out = bagsReplaceToken(out, pre + base,
                        "مفتاح");
            }
        }
        for (String fake : new String[]{
                "كييتشاينس", "كييتشاين",
                "كييس", "كيي"}) {
            out = bagsReplaceToken(out, fake, "مفتاح");
        }
        for (String base : new String[]{"مفتحوت",
                "مفتح"}) {
            for (String pre : new String[]{"وبه",
                    "وله", "وب", "ول", "وه", "به", "له",
                    "شه", "ب", "ه", "ل", "و", "مه", "م",
                    "ش", ""}) {
                out = bagsReplaceToken(out, pre + base,
                        "مفتاح");
            }
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** שאילתה לבדיקות Logic: צירוף תמונת־/
        עיצוב־מפתח הופך לבקשת המשפחה בלבד, כדי
        שלא יציל כותרת תמונות־בלבד/עיצוב־בלבד;
        צירוף־שיר מוסר כדי שלא יהפוך לבקשה
        מסחרית. */
    static String keysSanitizeQuery(String query) {
        String out = query == null ? "" : query;
        out = keysStripSong(out);
        out = keysStripPhoto(out);
        for (String[] p : KEYS_CREDIT) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        // مفتاح وقفل הופך לקנונית مفتاح בלבד,
        // כדי שלא ייראה כבקשת מנעול
        out = locksKeyLockToCanonical(out);
        return keysCanonicalForms(out);
    }

    /** כוונת חיפוש בערבית אמיתית, בלי תעתיק
        מזויף, לכל צורה בנפרד: key/מפתח→مفتاح,
        keys/מפתחות→مفاتيح, keychain/מחזיק
        מפתחות→سلسلة مفاتيح, key ring→حلقة
        مفاتيح, key photo/תמונת מפתח→صورة مفتاح,
        key design/עיצוב מפתח→تصميم المفتاح;
        יחיד ורבים יחד שומרים את כולם. שם הזמר
        מההמרה הקיימת נשמר; רק צורת המפתח
        מוחלפת, וצורת صورة/تصميم של משפחה אחרת
        לא נמחקת. צירוף־שיר לבדו אינו כוונת
        מפתח. */
    static String keysQueryToArabic(String rawQuery,
                                    String arabicQuery) {
        String ar = arabicQuery == null ? "" : arabicQuery;
        String raw = rawQuery == null ? "" : rawQuery;
        if (keysSongOnlyQuery(raw)) {
            if (raw.contains("مفتاح")
                    || raw.contains("مفاتيح")
                    || keysSongPhraseHit(ar)) {
                return ar;
            }
            String out = ar;
            for (String form : new String[]{
                    "كييتشاينس", "كييتشاين",
                    "كييس", "كيي",
                    "مفتحوت", "مفتح"}) {
                out = bagsReplaceToken(out, form, " ");
            }
            return out.replaceAll("\\s+", " ").trim();
        }
        if (!keysExplicitQuery(raw)
                && !keysExplicitQuery(ar)) {
            return ar;
        }
        String all = keysStripSong(raw + " " + ar);
        boolean keyLock = locksKeyLockHit(all);
        boolean keyLockPlur = locksKeyLockPluralHit(all);
        String low = all.toLowerCase();
        boolean design = false;
        for (String[] p : KEYS_CREDIT) {
            if (low.contains(p[0].toLowerCase())
                    || all.contains(p[0])) {
                design = true; break;
            }
        }
        boolean photo = false;
        if (!design) {
            for (String[] p : KEYS_PHOTO) {
                if (low.contains(p[0].toLowerCase())
                        || all.contains(p[0])) {
                    photo = true; break;
                }
            }
        }
        String allDet = locksStripLockKey(
                locksStripKeyLock(all));
        boolean chainSing = keysHolderHit(allDet,
                KEYS_HOLDER_CHAIN_SING,
                "كييتشاين", "كيي تشاين",
                "محزيق مفتحوت", "محزيق همفتحوت",
                "محزيق مفتح");
        boolean chainPlur = keysHolderHit(allDet,
                KEYS_HOLDER_CHAIN_PLUR,
                "كييتشاينس", "كيي تشاينس",
                "محزيقي مفتحوت", "محزيقي همفتحوت",
                "محزيقي مفتح");
        boolean ringSing = keysHolderHit(allDet,
                KEYS_HOLDER_RING_SING, "كيي رينج");
        boolean ringPlur = keysHolderHit(allDet,
                KEYS_HOLDER_RING_PLUR, "كيي رينجس");
        // יחיד/רבים בלי צירוף המחזיק, כדי ש־
        // سلسلة مفاتيح לא יוסיף גם مفاتيح וגם
        // سلسلة مفاتيح, ו־key ring לא יוסיף key
        String noHolder = keysStripHolder(allDet);
        boolean sing = hatLatinHit(noHolder, "key")
                || candlestickArabicBaseHit(noHolder,
                    "مفتاح")
                || candlestickHebrewFormHit(noHolder,
                    "מפתח")
                || candlestickFakeFormHit(noHolder,
                    "كيي")
                || candlestickFakeFormHit(noHolder,
                    "مفتح");
        boolean plur = hatLatinHit(noHolder, "keys")
                || candlestickArabicBaseHit(noHolder,
                    "مفاتيح")
                || candlestickHebrewFormHit(noHolder,
                    "מפתחות")
                || candlestickFakeFormHit(noHolder,
                    "كييس")
                || candlestickFakeFormHit(noHolder,
                    "مفتحوت");
        StringBuilder phrase = new StringBuilder();
        if (keyLock) {
            phrase.append(design
                    ? "تصميم المفتاح والقفل"
                    : photo ? "صورة مفتاح وقفل"
                    : keyLockPlur
                        ? "مفاتيح وأقفال"
                        : "مفتاح وقفل");
        }
        if (sing) {
            if (phrase.length() > 0) phrase.append(' ');
            phrase.append(design ? "تصميم المفتاح"
                    : photo ? "صورة مفتاح" : "مفتاح");
        }
        if (plur) {
            if (phrase.length() > 0) phrase.append(' ');
            phrase.append(design ? "تصميم المفاتيح"
                    : photo ? "صورة مفاتيح"
                    : "مفاتيح");
        }
        if (chainSing) {
            if (phrase.length() > 0) phrase.append(' ');
            phrase.append(design
                    ? "تصميم سلسلة المفاتيح"
                    : photo ? "صورة سلسلة مفاتيح"
                    : "سلسلة مفاتيح");
        }
        if (chainPlur) {
            if (phrase.length() > 0) phrase.append(' ');
            phrase.append(design
                    ? "تصميم سلاسل المفاتيح"
                    : photo ? "صورة سلاسل مفاتيح"
                    : "سلاسل مفاتيح");
        }
        if (ringSing) {
            if (phrase.length() > 0) phrase.append(' ');
            phrase.append(design
                    ? "تصميم حلقة المفاتيح"
                    : photo ? "صورة حلقة مفاتيح"
                    : "حلقة مفاتيح");
        }
        if (ringPlur) {
            if (phrase.length() > 0) phrase.append(' ');
            phrase.append(design
                    ? "تصميم حلقات المفاتيح"
                    : photo ? "صورة حلقات مفاتيح"
                    : "حلقات مفاتيح");
        }
        if (phrase.length() == 0) {
            phrase.append("مفتاح");
        }
        String core = keysSanitizeQuery(ar);
        StringBuilder kept = new StringBuilder();
        String[] toks = core.split("\\s+");
        for (int i = 0; i < toks.length; i++) {
            String tok = toks[i];
            if (tok.isEmpty() || tok.equals("مفتاح")) {
                continue;
            }
            boolean marker = tok.equals("صورة")
                    || tok.equals("صور")
                    || tok.equals("تصميم")
                    || tok.equalsIgnoreCase("photo")
                    || tok.equalsIgnoreCase("photos")
                    || tok.equalsIgnoreCase("picture")
                    || tok.equalsIgnoreCase("pictures")
                    || tok.equalsIgnoreCase("design")
                    || tok.equals("תמונת")
                    || tok.equals("תמונות")
                    || tok.equals("עיצוב");
            if (marker && (photo || design)) {
                boolean prevOurs = i > 0
                        && toks[i - 1].equals("مفتاح");
                boolean nextOurs = i + 1 < toks.length
                        && toks[i + 1].equals("مفتاح");
                if (prevOurs || nextOurs) continue;
            }
            if (kept.length() > 0) kept.append(' ');
            kept.append(tok);
        }
        return (kept + " " + phrase).trim()
                .replaceAll("\\s+", " ");
    }

    private static String keysCleanTitle(String title) {
        // צירוף המחזיק הופך לקנונית مفتاح, כדי
        // ש־سلسلة/ring שבתוכו לא יידחו כחולייה/
        // טבעת ב־Logic על כותרת נקייה
        return locksKeyLockToCanonical(
                keysHolderToCanonical(
                keysStripSong(
                    keysStripPhoto(
                        keysStripCredit(title)))));
    }

    /** שער תוצאות אחיד לכל המשפחות כולל מפתחות
        (חיפוש בלבד). */
    static java.util.List<Song> keysArabicOnly(
            java.util.List<Song> in, String arabicQuery,
            String rawQuery) {
        return familyArabicOnly(in, arabicQuery, rawQuery);
    }

    static int keysAwareScore(Song s,
            String arabicQuery, String rawQuery) {
        return familyAwareScore(s, arabicQuery, rawQuery);
    }

    /** הצעות אחידות לכל המשפחות כולל מפתחות
        (חיפוש בלבד). */
    static java.util.List<String> keysCleanSuggestions(
            java.util.List<String> raw, String query) {
        return familyCleanSuggestions(raw, query);
    }

    static boolean keysPlaylistNoise(String title,
                                     String query) {
        return familyPlaylistNoise(title, query);
    }

    static boolean keysPlaylistBelongs(String title,
            String uploader, String artistAr,
            String artistHe, boolean explicitKeys) {
        return familyPlaylistBelongs(title, uploader,
                artistAr, artistHe, false, false, false,
                false, false, false, false, false, false,
                false, false, false, false, false, false,
                false, false, false, false, false, false,
                false, false, false, explicitKeys, false);
    }

    // מנעולים על שם הזמר — قفل/القفل/أقفال/
    // قفل باب/قفل معلق/صورة قفل, lock/locks/
    // padlock/padlocks/door lock/lock photo,
    // פיירוז מנעול/מנעולים/מנעול דלת/מנעול
    // תלייה/תמונת מנעול כולל תחיליות מחוברות
    // וסמיכות (قفل فيروز/أقفال فيروز/במנעולים/
    // המנעולים/למנעול/מנעולי דלת) — משפחה
    // נפרדת (locks) מכל 24 המשפחות הקודמות עד
    // מפתחות: בקשה למנעול לא מצילה מפתח/פנס/
    // מנורה/נרות/פמוטים/מגנטים/איפור/מטרייה/
    // תכשיטים/חולייה/טבעת וכו' ולהפך, ובקשה
    // לשתי משפחות שומרת את שתיהן. בפרט
    // قفل ومفتاح/lock and key/מנעול ומפתח הוא
    // צירוף־מנעולים אחד ואינו בקשת מפתח, ולהפך
    // مفتاح وقفل/key and lock/מפתח ומנעול הוא
    // צירוף־מפתחות ואינו בקשת מנעול; מנעול
    // ומפתח בשתי מילים נפרדות בלי צירוף־ה"ו"
    // (lock key/قفل مفتاح/מנעול מפתח) הם בקשה
    // לשתי המשפחות. אחיד בשער/הצעות/אלבומים/
    // דף־זמר בכל כתב דרך פונקציות family למטה,
    // בקשה מפורשת בכל כתב נשמרת בין־כתבית ובין
    // יחיד לרבים, כוונות בלי ערבית מזויפת לכל
    // צורה בנפרד (lock/מנעול→قفل, locks/
    // מנעולים→أقفال, padlock/מנעול תלייה→
    // قفل معلق, padlocks→أقفال معلقة, door
    // lock/מנעול דלת→قفل باب, door locks→
    // أقفال أبواب, lock photo/תמונת מנעול→
    // صورة قفل, lock design/עיצוב מנעול→
    // تصميم القفل), קרדיט־עיצוב בשיר אמיתי
    // עובר. מילה־בשיר/צירוף לגיטימי: قفل
    // القلب/قفل قلبي, lock my heart/heart
    // lock, מנעול הלב/מנעול ללב, مقفول/مقفل,
    // locked/נעול אינם מנעול מסחרי ואינם בקשת
    // מנעול. قفل/lock/מנעול חשופים מחוץ
    // לצירופים המוכרים הם הצורה המסחרית. אינם
    // גרסה קצרה, גם מנעול קצר/قفل قصير/short
    // lock כמוצר. גבולות כנים: قفلي/أقفالها
    // (שייכות) ו־كالقفل (דימוי) אינם כאן —
    // הבדיקה הערבית מדויקת לטוקן; מנעולי
    // נסגרת כסמיכות מסחרית גם ככינוי שייכות;
    // منعول/منعوليم/لوكك/بادلوكك המזויפות
    // מהמרה ישנה מזוהות כבקשה במסלול
    // ההצעות־המומרות בלבד ולא מוצגות כערבית.
    private static final String[][] LOCKS_CREDIT = {
        {"تصميم قفل ومفتاح", "قفل ومفتاح"},
        {"تصميم الأقفال المعلقة", "الأقفال المعلقة"},
        {"تصميم أقفال معلقة", "أقفال معلقة"},
        {"تصميم القفل المعلق", "القفل المعلق"},
        {"تصميم قفل معلق", "قفل معلق"},
        {"تصميم أقفال الأبواب", "أقفال الأبواب"},
        {"تصميم أقفال أبواب", "أقفال أبواب"},
        {"تصميم أقفال الباب", "أقفال الباب"},
        {"تصميم قفل الباب", "قفل الباب"},
        {"تصميم قفل باب", "قفل باب"},
        {"تصميم الأقفال", "الأقفال"},
        {"تصميم أقفال", "أقفال"},
        {"تصميم القفل", "القفل"},
        {"تصميم قفل", "قفل"},
        {"lock and key design", "lock and key"},
        {"padlocks design", "padlocks"},
        {"padlock design", "padlock"},
        {"door locks design", "door locks"},
        {"door lock design", "door lock"},
        {"locks design", "locks"},
        {"lock design", "lock"},
        {"עיצוב מנעול ומפתח", "מנעול ומפתח"},
        {"עיצוב מנעולי תלייה", "מנעולי תלייה"},
        {"עיצוב מנעול תלייה", "מנעול תלייה"},
        {"עיצוב מנעולי דלת", "מנעולי דלת"},
        {"עיצוב מנעול דלת", "מנעול דלת"},
        {"עיצוב המנעולים", "המנעולים"},
        {"עיצוב מנעולים", "מנעולים"},
        {"עיצוב המנעול", "המנעול"},
        {"עיצוב מנעול", "מנעול"}};
    private static final String[][] LOCKS_PHOTO = {
        {"صورة قفل ومفتاح", "قفل ومفتاح"},
        {"صور قفل ومفتاح", "قفل ومفتاح"},
        {"صورة الأقفال المعلقة", "الأقفال المعلقة"},
        {"صور الأقفال المعلقة", "الأقفال المعلقة"},
        {"صورة أقفال معلقة", "أقفال معلقة"},
        {"صور أقفال معلقة", "أقفال معلقة"},
        {"صورة القفل المعلق", "القفل المعلق"},
        {"صور القفل المعلق", "القفل المعلق"},
        {"صورة قفل معلق", "قفل معلق"},
        {"صور قفل معلق", "قفل معلق"},
        {"صورة أقفال الأبواب", "أقفال الأبواب"},
        {"صور أقفال الأبواب", "أقفال الأبواب"},
        {"صورة أقفال أبواب", "أقفال أبواب"},
        {"صور أقفال أبواب", "أقفال أبواب"},
        {"صورة أقفال الباب", "أقفال الباب"},
        {"صور أقفال الباب", "أقفال الباب"},
        {"صورة قفل الباب", "قفل الباب"},
        {"صور قفل الباب", "قفل الباب"},
        {"صورة قفل باب", "قفل باب"},
        {"صور قفل باب", "قفل باب"},
        {"صورة الأقفال", "الأقفال"},
        {"صور الأقفال", "الأقفال"},
        {"صورة أقفال", "أقفال"},
        {"صور أقفال", "أقفال"},
        {"صورة القفل", "القفل"},
        {"صور القفل", "القفل"},
        {"صورة قفل", "قفل"},
        {"صور قفل", "قفل"},
        {"lock and key photos", "lock and key"},
        {"lock and key photo", "lock and key"},
        {"padlocks photos", "padlocks"},
        {"padlocks photo", "padlocks"},
        {"padlocks pictures", "padlocks"},
        {"padlocks picture", "padlocks"},
        {"padlock photos", "padlock"},
        {"padlock photo", "padlock"},
        {"padlock pictures", "padlock"},
        {"padlock picture", "padlock"},
        {"door locks photos", "door locks"},
        {"door locks photo", "door locks"},
        {"door lock photos", "door lock"},
        {"door lock photo", "door lock"},
        {"door lock pictures", "door lock"},
        {"door lock picture", "door lock"},
        {"locks photos", "locks"},
        {"locks photo", "locks"},
        {"locks pictures", "locks"},
        {"locks picture", "locks"},
        {"lock photos", "lock"},
        {"lock photo", "lock"},
        {"lock pictures", "lock"},
        {"lock picture", "lock"},
        {"תמונות מנעול ומפתח", "מנעול ומפתח"},
        {"תמונת מנעול ומפתח", "מנעול ומפתח"},
        {"תמונות מנעולי תלייה", "מנעולי תלייה"},
        {"תמונת מנעולי תלייה", "מנעולי תלייה"},
        {"תמונות מנעול תלייה", "מנעול תלייה"},
        {"תמונת מנעול תלייה", "מנעול תלייה"},
        {"תמונות מנעולי דלת", "מנעולי דלת"},
        {"תמונת מנעולי דלת", "מנעולי דלת"},
        {"תמונות מנעול דלת", "מנעול דלת"},
        {"תמונת מנעול דלת", "מנעול דלת"},
        {"תמונות המנעולים", "המנעולים"},
        {"תמונת המנעולים", "המנעולים"},
        {"תמונות מנעולים", "מנעולים"},
        {"תמונת מנעולים", "מנעולים"},
        {"תמונות המנעול", "המנעול"},
        {"תמונת המנעול", "המנעול"},
        {"תמונות מנעול", "מנעול"},
        {"תמונת מנעול", "מנעול"}};
    // צירוף־שיר/לגיטימי, לא מנעול מסחרי,
    // וצורותיו המומרות (منعول هلب/هيارت لوكك/
    // لوكك مي هيارت/لوككيد) בשאילתה מומרת בלבד.
    private static final String[] LOCKS_SONG = {
        "أقفال القلب", "قفل باب القلب",
        "قفل القلب", "قفل قلبي", "قفل قلبها",
        "قفل قلبه", "قفل قلبك", "قلب مقفول",
        "أغنية القفل", "أغنية قفل",
        "مقفول", "مقفل", "مقفولة", "مقفلة",
        "lock my heart", "locks my heart",
        "lock the heart", "lock her heart",
        "lock his heart", "lock your heart",
        "lock of my heart", "heart locks",
        "heart lock", "locked heart", "locked",
        "locks song", "lock song",
        // caps lock הוא מקש מקלדת, לא מנעול
        // מסחרי ולא בקשת מנעול (כמו בכובעים)
        "caps lock", "cap lock",
        "كابس لوكك", "كاب لوكك",
        "מנעולי הלב", "מנעול הלב", "מנעול ללב",
        "מנעול ללבי", "מנעול לבי",
        "נעולים", "נעולה", "נעול",
        "لوكك مي هيارت", "هيارت لوكك",
        "منعول هلب", "لوككيد", "نعول"};
    // תת־צורות כצירוף אחד בכל כתב, כולל צורה
    // מזויפת מהמרה ישנה (padlock חיפש بادلوكك,
    // door lock חיפש دور لوكك, מנעול תלייה
    // חיפש منعول تلييه, מנעול דלת חיפש منعول
    // دلت): padlock/מנעול תלייה הוא قفل معلق
    // ו־door lock/מנעול דלת הוא قفل باب, לא
    // מנעול חשוף נוסף בכוונה.
    private static final String[] LOCKS_PADLOCK_SING = {
        "القفل المعلق", "قفل معلق", "padlock",
        "מנעול תלייה", "מנעול תליה", "بادلوكك",
        "منعول تلييه"};
    private static final String[] LOCKS_PADLOCK_PLUR = {
        "الأقفال المعلقة", "أقفال معلقة",
        "اقفال معلقة", "padlocks",
        "מנעולי תלייה", "מנעולי תליה",
        "מנעולים לתלייה", "بادلوككس",
        "منعولي تلييه"};
    private static final String[] LOCKS_DOOR_SING = {
        "قفل الباب", "قفل باب", "door lock",
        "מנעול דלת", "دور لوكك", "منعول دلت"};
    private static final String[] LOCKS_DOOR_PLUR = {
        "أقفال الأبواب", "أقفال أبواب",
        "أقفال الباب", "اقفال ابواب",
        "door locks", "מנעולי דלתות",
        "מנעולי דלת", "מנעולים לדלת",
        "دور لوككس", "منعولي دلت"};
    // צירוף מנעול־ומפתח הוא מנעולים, לא מפתח;
    // צירוף מפתח־ומנעול הוא מפתחות, לא מנעול.
    // כולל צורה מזויפת מהמרה ישנה (lock and
    // key חיפש لوكك مفتاح, מנעול ומפתח חיפש
    // منعول مفتاح, key and lock חיפש مفتاح
    // لوكك, מפתח ומנעול חיפש مفتاح ومنعول).
    private static final String[] LOCKS_LOCK_KEY_PLUR = {
        "الأقفال والمفاتيح", "أقفال ومفاتيح",
        "locks and keys", "מנעולים ומפתחות",
        "המנעולים והמפתחות", "لوككس مفاتيح",
        "منعوليم مفاتيح"};
    private static final String[] LOCKS_LOCK_KEY = {
        "الأقفال والمفاتيح", "أقفال ومفاتيح",
        "القفل والمفتاح", "قفل ومفاتيح",
        "أقفال ومفتاح", "قفل ومفتاح",
        "locks and keys", "locks and key",
        "lock and keys", "lock and key",
        "מנעולים ומפתחות", "המנעולים והמפתחות",
        "המנעול והמפתח", "מנעול ומפתח",
        "لوككس مفاتيح", "لوكك مفتاح",
        "منعوليم مفاتيح", "منعول مفتاح"};
    private static final String[] LOCKS_KEY_LOCK_PLUR = {
        "المفاتيح والأقفال", "مفاتيح وأقفال",
        "keys and locks", "מפתחות ומנעולים",
        "המפתחות והמנעולים", "مفاتيح لوككس",
        "مفاتيح ومنعوليم"};
    private static final String[] LOCKS_KEY_LOCK = {
        "المفاتيح والأقفال", "مفاتيح وأقفال",
        "المفتاح والقفل", "مفاتيح وقفل",
        "مفتاح وأقفال", "مفتاح وقفل",
        "keys and locks", "keys and lock",
        "key and locks", "key and lock",
        "מפתחות ומנעולים", "המפתחות והמנעולים",
        "המפתח והמנעול", "מפתח ומנעול",
        "مفاتيح لوككس", "مفتاح لوكك",
        "مفاتيح ومنعوليم", "مفتاح ومنعول"};

    /** כותרת בלי קרדיט־עיצוב־מנעול: הקרדיט
        אינו רעש, אבל רעש אחר באותה כותרת
        נשאר. */
    static String locksStripCredit(String title) {
        String out = title == null ? "" : title;
        for (String[] p : LOCKS_CREDIT) {
            out = bagsReplacePhrase(out, p[0], " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** صورة قفل/lock photo/תמונת מנעול כצירוף
        אחד: מילה־תמונה צמודה אינה בקשת
        תמונות־בלבד. */
    static String locksStripPhoto(String title) {
        String out = title == null ? "" : title;
        for (String[] p : LOCKS_PHOTO) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** בלי צירוף־השיר: قفل القلب/lock my
        heart/heart lock/מנעול הלב/مقفول/locked
        לבדם אינם מנעול מסחרי ואינם בקשת מנעול. */
    static String locksStripSong(String title) {
        String out = title == null ? "" : title;
        for (String p : LOCKS_SONG) {
            // מילה יחידה בטוקן שלם בלבד: נעול
            // אינו בתוך מנעול/מנעולים, ו־locked
            // אינו בתוך padlocked
            out = p.contains(" ")
                    ? bagsReplacePhrase(out, p, " ")
                    : bagsReplaceToken(out, p, " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    static boolean locksSongPhraseHit(String title) {
        if (title == null) return false;
        return !locksStripSong(title)
                .equalsIgnoreCase(title.trim()
                    .replaceAll("\\s+", " "));
    }

    private static boolean locksPhraseHit(String text,
            String[] phrases) {
        if (text == null) return false;
        for (String p : phrases) {
            if (!bagsReplacePhrase(text, p, " ")
                    .equals(text)) return true;
        }
        return false;
    }

    private static String locksStripPhrases(
            String text, String[] phrases) {
        String out = text == null ? "" : text;
        for (String p : phrases) {
            out = bagsReplacePhrase(out, p, " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** בלי צירוף מנעול־ומפתח: הוא מנעולים, לא
        מפתח — משפחת מפתחות משתמשת בזה כדי שלא
        תציל/תידחה עליו. */
    static String locksStripLockKey(String text) {
        return locksStripPhrases(text, LOCKS_LOCK_KEY);
    }

    /** בלי צירוף מפתח־ומנעול: הוא מפתחות, לא
        מנעול. */
    static String locksStripKeyLock(String text) {
        return locksStripPhrases(text, LOCKS_KEY_LOCK);
    }

    static boolean locksLockKeyHit(String text) {
        return locksPhraseHit(text, LOCKS_LOCK_KEY);
    }

    static boolean locksKeyLockHit(String text) {
        return locksPhraseHit(text, LOCKS_KEY_LOCK);
    }

    private static boolean locksLockKeyPluralHit(
            String text) {
        return locksPhraseHit(text, LOCKS_LOCK_KEY_PLUR);
    }

    private static boolean locksKeyLockPluralHit(
            String text) {
        return locksPhraseHit(text, LOCKS_KEY_LOCK_PLUR);
    }

    private static String locksPhrasesToCanonical(
            String text, String[] phrases,
            String canonical) {
        String out = text == null ? "" : text;
        // תחיליות מחוברות קודם (وقفل ومفتاح/
        // במנעול תלייה/وبقفل باب), ואז הצירוף
        for (String p : phrases) {
            for (String pre : new String[]{"ובה",
                    "ולה", "وبال", "وال", "بال", "لل",
                    "وب", "ول", "فال", "ال", "וה",
                    "בה", "לה", "ب", "ل", "ה", "ו",
                    "מה", "מ", "ש", ""}) {
                out = bagsReplacePhrase(out, pre + p,
                        canonical);
            }
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    static String locksLockKeyToCanonical(
            String text) {
        return locksPhrasesToCanonical(text,
                LOCKS_LOCK_KEY, "قفل");
    }

    static String locksKeyLockToCanonical(
            String text) {
        return locksPhrasesToCanonical(text,
                LOCKS_KEY_LOCK, "مفتاح");
    }

    private static boolean locksBaseHit(String text) {
        if (text == null || text.trim().isEmpty()) {
            return false;
        }
        String clean = locksStripKeyLock(
                locksStripSong(text));
        // ערבית מדויקת לטוקן (بالقفل/قفل فيروز/
        // أقفال فيروز); قفلي/كالقفل אינם כאן.
        // أقفال מנורמלת ל־اقفال במפתח הערבי.
        if (candlestickArabicBaseHit(clean,
                "اقفال", "قفل")) {
            return true;
        }
        // לטינית בטוקן שלם בלבד: locked/clock
        // אינם lock, ו־heart lock הוסר למעלה
        // כצירוף־שיר.
        if (hatLatinHit(clean, "padlocks",
                "padlock", "locks", "lock")) {
            return true;
        }
        // עברית כולל תחיליות מחוברות וסמיכות
        // (במנעולים/המנעולים/למנעול/מנעולי דלת).
        // ם מנורמלת ל־מ במפתח העברי.
        return candlestickHebrewFormHit(clean,
                "מנעולימ")
                || candlestickHebrewFormHit(clean,
                    "מנעולי")
                || candlestickHebrewFormHit(clean,
                    "מנעול");
    }

    private static boolean locksFakeHit(String query) {
        if (query == null) return false;
        // הצורה שהמרת־השאילתה הישנה יצרה (lock
        // חיפש لوكك, locks חיפשו لوككس, padlock
        // חיפש بادلوكك, מנעול חיפש منعول,
        // מנעולים חיפשו منعوليم, במנעולים
        // بمنعوليم) כש־Net מקבל רק שאילתה
        // מומרת (הצעות): מזוהה כבקשה, לא מוצגת
        // כערבית. צירוף־שיר מומר הוסר למעלה
        // ואינו בקשה. טוקן שלם בלבד.
        String clean = locksStripKeyLock(
                locksStripSong(query));
        java.util.Set<String> toks =
                new java.util.HashSet<>(java.util.Arrays
                        .asList(Logic.normalizeArabicKey(
                                clean).split("\\s+")));
        for (String fake : new String[]{
                "بادلوككس", "بادلوكك",
                "لوككس", "لوكك"}) {
            if (toks.contains(fake)) return true;
        }
        return candlestickFakeFormHit(clean, "منعوليم")
                || candlestickFakeFormHit(clean,
                    "منعول");
    }

    /** כותרת מנעולים (קרדיט־עיצוב או
        צירוף־שיר לבדם אינם כותרת כזו). */
    static boolean locksTitleHit(String title) {
        return locksBaseHit(locksStripCredit(title));
    }

    /** בקשת מנעולים מפורשת בכל כתב, כולל
        צורת صورة X וקרדיט־עיצוב וצורה מזויפת
        מהמרה ישנה; قفل القلب/lock my heart/
        מנעול הלב/مقفول/locked לבדם אינם בקשה,
        ו־مفتاح وقفل אינו בקשת מנעול. */
    static boolean locksExplicitQuery(String query) {
        if (query == null) return false;
        return locksBaseHit(query)
                || locksFakeHit(query);
    }

    /** שאילתה גולמית שהיא רק צירוף־שיר (قفل
        القلب/lock my heart/מנעול הלב/locked):
        ההמרה שלה אינה בקשת מנעול מסחרי ולא
        מצילה כותרת. */
    private static boolean locksSongOnlyQuery(
            String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return false;
        }
        String stripped = locksStripSong(raw);
        if (locksExplicitQuery(stripped)) {
            return false;
        }
        return !stripped.equalsIgnoreCase(
                raw.trim().replaceAll("\\s+", " "));
    }

    static boolean locksNoiseHit(String title,
                                String query) {
        return locksTitleHit(title)
                && !(locksExplicitQuery(query)
                    && !locksSongOnlyQuery(query));
    }

    /** כל צורות המשפחה בכל כתב לצורה קנונית
        אחת (قفل), כדי שכותרת בכתב אחר תתאים
        לבקשה מפורשת בין־כתבית ובין יחיד לרבים,
        וצורה מזויפת הופכת לערבית אמיתית. טוקן/
        צירוף שלם בלבד, כדי ש־قفلي/locked/
        heart lock לא ייפגעו (צירוף־השיר מוסר
        לפני כן ב־sanitize). צירוף מנעול־ומפתח
        הופך לקנונית قفل בלבד, כדי שלא ייראה
        כבקשת מפתח. */
    private static String locksCanonicalForms(
            String text) {
        String out = locksLockKeyToCanonical(
                text == null ? "" : text);
        out = locksPhrasesToCanonical(out,
                LOCKS_PADLOCK_PLUR, "قفل");
        out = locksPhrasesToCanonical(out,
                LOCKS_PADLOCK_SING, "قفل");
        out = locksPhrasesToCanonical(out,
                LOCKS_DOOR_PLUR, "قفل");
        out = locksPhrasesToCanonical(out,
                LOCKS_DOOR_SING, "قفل");
        for (String form : new String[]{
                "padlocks", "padlock",
                "locks", "lock"}) {
            out = bagsReplaceToken(out, form, "قفل");
        }
        for (String base : new String[]{"מנעולים",
                "מנעולי", "מנעול"}) {
            for (String pre : new String[]{"ובה",
                    "ולה", "וב", "ול", "וה", "בה", "לה",
                    "שה", "ב", "ל", "ה", "ו", "מה", "מ",
                    "ש", ""}) {
                out = bagsReplaceToken(out, pre + base,
                        "قفل");
            }
        }
        for (String base : new String[]{"أقفال",
                "اقفال", "قفل"}) {
            for (String pre : new String[]{"وال",
                    "بال", "لل", "ول", "وب", "وبال",
                    "ولل", "فال", "ال", "و", "ب", "ل",
                    "ف", ""}) {
                out = bagsReplaceToken(out, pre + base,
                        "قفل");
            }
        }
        for (String fake : new String[]{
                "بادلوككس", "بادلوكك",
                "لوككس", "لوكك"}) {
            out = bagsReplaceToken(out, fake, "قفل");
        }
        for (String base : new String[]{"منعوليم",
                "منعول"}) {
            for (String pre : new String[]{"وبه",
                    "وله", "وب", "ول", "وه", "به", "له",
                    "شه", "ب", "ه", "ل", "و", "مه", "م",
                    "ش", ""}) {
                out = bagsReplaceToken(out, pre + base,
                        "قفل");
            }
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** שאילתה לבדיקות Logic: צירוף תמונת־/
        עיצוב־מנעול הופך לבקשת המשפחה בלבד, כדי
        שלא יציל כותרת תמונות־בלבד/עיצוב־בלבד;
        צירוף־שיר מוסר כדי שלא יהפוך לבקשה
        מסחרית. */
    static String locksSanitizeQuery(String query) {
        String out = query == null ? "" : query;
        out = locksStripSong(out);
        out = locksStripPhoto(out);
        for (String[] p : LOCKS_CREDIT) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        return locksCanonicalForms(out);
    }

    /** כוונת חיפוש בערבית אמיתית, בלי תעתיק
        מזויף, לכל צורה בנפרד: lock/מנעול→قفل,
        locks/מנעולים→أقفال, padlock/מנעול
        תלייה→قفل معلق, padlocks→أقفال معلقة,
        door lock/מנעול דלת→قفل باب, door
        locks→أقفال أبواب, lock photo/תמונת
        מנעול→صورة قفل, lock design/עיצוב
        מנעול→تصميم القفل; יחיד ורבים יחד
        שומרים את כולם, וצירוף מנעול־ומפתח נשמר
        כ־قفل ومفتاح. שם הזמר מההמרה הקיימת
        נשמר; רק צורת המנעול מוחלפת, וצורת
        صورة/تصميم של משפחה אחרת לא נמחקת.
        צירוף־שיר לבדו אינו כוונת מנעול. */
    static String locksQueryToArabic(String rawQuery,
                                    String arabicQuery) {
        String ar = arabicQuery == null ? "" : arabicQuery;
        String raw = rawQuery == null ? "" : rawQuery;
        if (locksSongOnlyQuery(raw)) {
            if (raw.contains("قفل")
                    || raw.contains("أقفال")
                    || locksSongPhraseHit(ar)) {
                return ar;
            }
            String out = ar;
            for (String form : new String[]{
                    "بادلوككس", "بادلوكك",
                    "لوككس", "لوكك",
                    "منعوليم", "منعول"}) {
                out = bagsReplaceToken(out, form, " ");
            }
            return out.replaceAll("\\s+", " ").trim();
        }
        if (!locksExplicitQuery(raw)
                && !locksExplicitQuery(ar)) {
            return ar;
        }
        String all = locksStripSong(raw + " " + ar);
        String low = all.toLowerCase();
        boolean design = false;
        for (String[] p : LOCKS_CREDIT) {
            if (low.contains(p[0].toLowerCase())
                    || all.contains(p[0])) {
                design = true; break;
            }
        }
        boolean photo = false;
        if (!design) {
            for (String[] p : LOCKS_PHOTO) {
                if (low.contains(p[0].toLowerCase())
                        || all.contains(p[0])) {
                    photo = true; break;
                }
            }
        }
        boolean lockKey = locksLockKeyHit(all);
        boolean lockKeyPlur = locksLockKeyPluralHit(all);
        // בלי שני הצירופים ובלי תת־הצורות, כדי
        // ש־قفل معلق לא יוסיף גם قفل וגם قفل
        // معلق, ו־مفتاح وقفل לא יוסיף מנעול
        String det = locksStripLockKey(
                locksStripKeyLock(all));
        boolean padSing = locksPhraseHit(det,
                LOCKS_PADLOCK_SING);
        boolean padPlur = locksPhraseHit(det,
                LOCKS_PADLOCK_PLUR);
        boolean doorSing = locksPhraseHit(det,
                LOCKS_DOOR_SING);
        boolean doorPlur = locksPhraseHit(det,
                LOCKS_DOOR_PLUR);
        String noSub = locksStripPhrases(
                locksStripPhrases(
                locksStripPhrases(
                locksStripPhrases(det,
                    LOCKS_PADLOCK_PLUR),
                    LOCKS_PADLOCK_SING),
                    LOCKS_DOOR_PLUR),
                    LOCKS_DOOR_SING);
        boolean sing = hatLatinHit(noSub, "lock")
                || candlestickArabicBaseHit(noSub,
                    "قفل")
                || candlestickHebrewFormHit(noSub,
                    "מנעול")
                || candlestickFakeFormHit(noSub,
                    "لوكك")
                || candlestickFakeFormHit(noSub,
                    "منعول");
        boolean plur = hatLatinHit(noSub, "locks")
                || candlestickArabicBaseHit(noSub,
                    "اقفال")
                || candlestickHebrewFormHit(noSub,
                    "מנעולימ")
                || candlestickHebrewFormHit(noSub,
                    "מנעולי")
                || candlestickFakeFormHit(noSub,
                    "لوككس")
                || candlestickFakeFormHit(noSub,
                    "منعوليم");
        StringBuilder phrase = new StringBuilder();
        if (lockKey) {
            phrase.append(design
                    ? "تصميم القفل والمفتاح"
                    : photo ? "صورة قفل ومفتاح"
                    : lockKeyPlur
                        ? "أقفال ومفاتيح"
                        : "قفل ومفتاح");
        }
        if (sing) {
            if (phrase.length() > 0) phrase.append(' ');
            phrase.append(design ? "تصميم القفل"
                    : photo ? "صورة قفل" : "قفل");
        }
        if (plur) {
            if (phrase.length() > 0) phrase.append(' ');
            phrase.append(design ? "تصميم الأقفال"
                    : photo ? "صورة أقفال"
                    : "أقفال");
        }
        if (padSing) {
            if (phrase.length() > 0) phrase.append(' ');
            phrase.append(design
                    ? "تصميم القفل المعلق"
                    : photo ? "صورة قفل معلق"
                    : "قفل معلق");
        }
        if (padPlur) {
            if (phrase.length() > 0) phrase.append(' ');
            phrase.append(design
                    ? "تصميم الأقفال المعلقة"
                    : photo ? "صورة أقفال معلقة"
                    : "أقفال معلقة");
        }
        if (doorSing) {
            if (phrase.length() > 0) phrase.append(' ');
            phrase.append(design
                    ? "تصميم قفل الباب"
                    : photo ? "صورة قفل باب"
                    : "قفل باب");
        }
        if (doorPlur) {
            if (phrase.length() > 0) phrase.append(' ');
            phrase.append(design
                    ? "تصميم أقفال الأبواب"
                    : photo ? "صورة أقفال أبواب"
                    : "أقفال أبواب");
        }
        if (phrase.length() == 0) {
            phrase.append("قفل");
        }
        String core = locksSanitizeQuery(ar);
        StringBuilder kept = new StringBuilder();
        String[] toks = core.split("\\s+");
        for (int i = 0; i < toks.length; i++) {
            String tok = toks[i];
            if (tok.isEmpty() || tok.equals("قفل")) {
                continue;
            }
            boolean marker = tok.equals("صورة")
                    || tok.equals("صور")
                    || tok.equals("تصميم")
                    || tok.equalsIgnoreCase("photo")
                    || tok.equalsIgnoreCase("photos")
                    || tok.equalsIgnoreCase("picture")
                    || tok.equalsIgnoreCase("pictures")
                    || tok.equalsIgnoreCase("design")
                    || tok.equals("תמונת")
                    || tok.equals("תמונות")
                    || tok.equals("עיצוב");
            if (marker && (photo || design)) {
                boolean prevOurs = i > 0
                        && toks[i - 1].equals("قفل");
                boolean nextOurs = i + 1 < toks.length
                        && toks[i + 1].equals("قفل");
                if (prevOurs || nextOurs) continue;
            }
            if (kept.length() > 0) kept.append(' ');
            kept.append(tok);
        }
        return (kept + " " + phrase).trim()
                .replaceAll("\\s+", " ");
    }

    private static String locksCleanTitle(String title) {
        // צירוף מנעול־ומפתח הופך לקנונית قفل,
        // כדי ש־مفتاح שבתוכו לא יידחה כמפתח
        // ב־Logic על כותרת נקייה
        return locksLockKeyToCanonical(
                locksStripSong(
                    locksStripPhoto(
                        locksStripCredit(title))));
    }

    /** שער תוצאות אחיד לכל המשפחות כולל
        מנעולים (חיפוש בלבד). */
    static java.util.List<Song> locksArabicOnly(
            java.util.List<Song> in, String arabicQuery,
            String rawQuery) {
        return familyArabicOnly(in, arabicQuery, rawQuery);
    }

    static int locksAwareScore(Song s,
            String arabicQuery, String rawQuery) {
        return familyAwareScore(s, arabicQuery, rawQuery);
    }

    /** הצעות אחידות לכל המשפחות כולל מנעולים
        (חיפוש בלבד). */
    static java.util.List<String> locksCleanSuggestions(
            java.util.List<String> raw, String query) {
        return familyCleanSuggestions(raw, query);
    }

    static boolean locksPlaylistNoise(String title,
                                     String query) {
        return familyPlaylistNoise(title, query);
    }

    static boolean locksPlaylistBelongs(String title,
            String uploader, String artistAr,
            String artistHe, boolean explicitLocks) {
        return familyPlaylistBelongs(title, uploader,
                artistAr, artistHe, false, false, false,
                false, false, false, false, false, false,
                false, false, false, false, false, false,
                false, false, false, false, false, false,
                false, false, false, false, explicitLocks);
    }

    // דלתות על שם הזמר — باب/الباب/أبواب/
    // الأبواب/باب خشبي/صورة باب, door/doors/
    // wooden door/door photo, פיירוז דלת/דלתות/
    // בדלתות/הדלתות/לדלת/דלת עץ/דלתות עץ/
    // תמונת דלת כולל תחיליות מחוברות וסמיכות
    // (باب فيروز/أبواب فيروز/בדלתות/הדלתות/
    // לדלת) — משפחה נפרדת (doors) מכל 25
    // המשפחות הקודמות עד מנעולים: בקשה לדלת
    // לא מצילה מנעול/מפתח/פנס/מנורה/נרות/
    // פמוטים/מגנטים/איפור/מטרייה/תכשיטים וכו'
    // ולהפך, ובקשה לשתי משפחות שומרת את
    // שתיהן. בפרט מנעול דלת/قفل باب/door lock
    // נשארים משפחת מנעולים ואינם בקשת דלתות,
    // ובקשת דלתות לא מצילה מנעולים ולהפך;
    // דלת ומנעול בשתי מילים נפרדות בלי צירוף
    // מנעול־דלת (lock door/doors lock/דלתות
    // מנעולים/أبواب أقفال) הן בקשה לשתי
    // המשפחות. אחיד בשער/הצעות/אלבומים/
    // דף־זמר בכל כתב דרך פונקציות family למטה,
    // בקשה מפורשת בכל כתב נשמרת בין־כתבית ובין
    // יחיד לרבים, כוונות בלי ערבית מזויפת לכל
    // צורה בנפרד (door/דלת→باب, doors/דלתות→
    // أبواب, wooden door/דלת עץ→باب خشبي,
    // wooden doors/דלתות עץ→أبواب خشبية, door
    // photo/תמונת דלת→صورة باب, door design/
    // עיצוב דלת→تصميم الباب), קרדיט־עיצוב בשיר
    // אמיתי עובר. מילה־בשיר/צירוף לגיטימי: باب
    // القلب/باب الحارة/على الباب, door of my
    // heart/open door, דלת הלב/על הדלת/דלת
    // פתוחה אינם דלת מסחרית ואינם בקשת דלתות.
    // פעמון דלת/جرس الباب/doorbell הוא רעש־צליל
    // קיים ב־Logic, לא דלת מסחרית ולא בקשת
    // דלתות, ונשאר בכותרת הנקייה כדי ש־Logic
    // עדיין ידחה אותו. باب/door/דלת חשופים
    // מחוץ לצירופים המוכרים הם הצורה המסחרית.
    // אינן גרסה קצרה, גם דלת קצרה/باب قصير/
    // short door כמוצר. גבולות כנים: بابي/بابها
    // (שייכות) ו־كالباب (דימוי) אינם כאן —
    // הבדיקה הערבית מדויקת לטוקן; doorway/
    // outdoor אינם door; دور/دورس/دلت/دلتوت
    // המזויפות מהמרה ישנה מזוהות כבקשה במסלול
    // ההצעות־המומרות בלבד ולא מוצגות כערבית.
    private static final String[][] DOORS_CREDIT = {
        {"تصميم الأبواب الخشبية", "الأبواب الخشبية"},
        {"تصميم أبواب خشبية", "أبواب خشبية"},
        {"تصميم الباب الخشبي", "الباب الخشبي"},
        {"تصميم باب خشبي", "باب خشبي"},
        {"تصميم الأبواب", "الأبواب"},
        {"تصميم أبواب", "أبواب"},
        {"تصميم الباب", "الباب"},
        {"تصميم باب", "باب"},
        {"wooden doors design", "wooden doors"},
        {"wooden door design", "wooden door"},
        {"doors design", "doors"},
        {"door design", "door"},
        {"עיצוב דלתות עץ", "דלתות עץ"},
        {"עיצוב דלת עץ", "דלת עץ"},
        {"עיצוב הדלתות", "הדלתות"},
        {"עיצוב דלתות", "דלתות"},
        {"עיצוב הדלת", "הדלת"},
        {"עיצוב דלת", "דלת"}};
    private static final String[][] DOORS_PHOTO = {
        {"صورة الأبواب الخشبية", "الأبواب الخشبية"},
        {"صور الأبواب الخشبية", "الأبواب الخشبية"},
        {"صورة أبواب خشبية", "أبواب خشبية"},
        {"صور أبواب خشبية", "أبواب خشبية"},
        {"صورة الباب الخشبي", "الباب الخشبي"},
        {"صور الباب الخشبي", "الباب الخشبي"},
        {"صورة باب خشبي", "باب خشبي"},
        {"صور باب خشبي", "باب خشبي"},
        {"صورة الأبواب", "الأبواب"},
        {"صور الأبواب", "الأبواب"},
        {"صورة أبواب", "أبواب"},
        {"صور أبواب", "أبواب"},
        {"صورة الباب", "الباب"},
        {"صور الباب", "الباب"},
        {"صورة باب", "باب"},
        {"صور باب", "باب"},
        {"wooden doors photos", "wooden doors"},
        {"wooden doors photo", "wooden doors"},
        {"wooden doors pictures", "wooden doors"},
        {"wooden doors picture", "wooden doors"},
        {"wooden door photos", "wooden door"},
        {"wooden door photo", "wooden door"},
        {"wooden door pictures", "wooden door"},
        {"wooden door picture", "wooden door"},
        {"doors photos", "doors"},
        {"doors photo", "doors"},
        {"doors pictures", "doors"},
        {"doors picture", "doors"},
        {"door photos", "door"},
        {"door photo", "door"},
        {"door pictures", "door"},
        {"door picture", "door"},
        {"תמונות דלתות עץ", "דלתות עץ"},
        {"תמונת דלתות עץ", "דלתות עץ"},
        {"תמונות דלת עץ", "דלת עץ"},
        {"תמונת דלת עץ", "דלת עץ"},
        {"תמונות הדלתות", "הדלתות"},
        {"תמונת הדלתות", "הדלתות"},
        {"תמונות דלתות", "דלתות"},
        {"תמונת דלתות", "דלתות"},
        {"תמונות הדלת", "הדלת"},
        {"תמונת הדלת", "הדלת"},
        {"תמונות דלת", "דלת"},
        {"תמונת דלת", "דלת"}};
    // צירוף־שיר/לגיטימי, לא דלת מסחרית, וצורותיו
    // המומרות (دور من مي هيارت/وبين دور/دلت
    // هلب/على هدلت) בשאילתה מומרת בלבד.
    private static final String[] DOORS_SONG = {
        "أبواب القلب", "باب القلب", "باب قلبي",
        "باب قلبها", "باب قلبه", "باب قلبك",
        "باب الحارة", "على الباب", "عند الباب",
        "أبواب مفتوحة", "باب مفتوح",
        "أغنية الباب", "أغنية باب",
        "doors of my heart", "door of my heart",
        "doors to my heart", "door to my heart",
        "doors of the heart", "door of the heart",
        "heart doors", "heart door",
        "open doors", "open door",
        "doors song", "door song",
        "at the door", "on the door",
        "דלתות הלב", "דלת הלב", "דלת ללב",
        "דלת ללבי", "דלת לבי", "על הדלת",
        "דלתות פתוחות", "דלת פתוחה",
        "دورس من مي هيارت", "دور من مي هيارت",
        "وبين دورس", "وبين دور",
        "دلت هلب", "على هدلت"};
    // פעמון־דלת הוא רעש־צליל קיים, לא דלתות:
    // מוסר רק מבדיקת־הדלתות, לא מהכותרת הנקייה.
    private static final String[] DOORS_BELL = {
        "جرس الأبواب", "جرس الباب", "جرس باب",
        "doorbell", "door bell", "פעמון דלת"};
    // צירוף מנעול־דלת הוא מנעולים, לא דלתות,
    // כולל צורה מזויפת מהמרה ישנה (door lock
    // חיפש دور لوكك, מנעול דלת חיפש منعول دلت).
    private static final String[] DOORS_LOCK_DOOR = {
        "أقفال الأبواب", "أقفال أبواب",
        "أقفال الباب", "اقفال ابواب",
        "أقفال باب", "قفل الباب", "قفل باب",
        "قفل أبواب",
        "door locks", "door lock",
        "מנעולי דלתות", "מנעולי דלת",
        "מנעולים לדלת", "מנעול דלת",
        "دور لوككس", "دور لوكك",
        "منعولي دلت", "منعول دلت",
        "منعوليم لدلت"};
    // תת־צורת עץ כצירוף אחד בכל כתב, כולל צורה
    // מזויפת מהמרה ישנה (wooden door חיפש וودين
    // دور, דלת עץ חיפשה دلت عص): wooden door/
    // דלת עץ הוא باب خشبي, לא דלת חשופה נוספת
    // בכוונה.
    private static final String[] DOORS_WOODEN_SING = {
        "الباب الخشبي", "باب خشبي", "باب خشب",
        "wooden door", "דלת עץ", "דלת מעץ",
        "وودين دور", "دلت عص"};
    private static final String[] DOORS_WOODEN_PLUR = {
        "الأبواب الخشبية", "أبواب خشبية",
        "ابواب خشبيه", "أبواب خشب",
        "wooden doors", "דלתות עץ", "דלתות מעץ",
        "وودين دورس", "دلتوت عص"};

    /** כותרת בלי קרדיט־עיצוב־דלתות: הקרדיט
        אינו רעש, אבל רעש אחר באותה כותרת
        נשאר. */
    static String doorsStripCredit(String title) {
        String out = title == null ? "" : title;
        for (String[] p : DOORS_CREDIT) {
            out = bagsReplacePhrase(out, p[0], " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** صورة باب/door photo/תמונת דלת כצירוף
        אחד: מילה־תמונה צמודה אינה בקשת
        תמונות־בלבד. */
    static String doorsStripPhoto(String title) {
        String out = title == null ? "" : title;
        for (String[] p : DOORS_PHOTO) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** בלי צירוף־השיר: باب القلب/باب الحارة/
        على الباب/door of my heart/open door/דלת
        הלב/על הדלת לבדם אינם דלת מסחרית ואינם
        בקשת דלתות. */
    static String doorsStripSong(String title) {
        String out = title == null ? "" : title;
        for (String p : DOORS_SONG) {
            out = bagsReplacePhrase(out, p, " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    static boolean doorsSongPhraseHit(String title) {
        if (title == null) return false;
        return !doorsStripSong(title)
                .equalsIgnoreCase(title.trim()
                    .replaceAll("\\s+", " "));
    }

    /** בלי פעמון־דלת: הוא רעש־צליל קיים ב־Logic,
        לא דלתות ולא בקשת דלתות. */
    static String doorsStripBell(String text) {
        return locksStripPhrases(text, DOORS_BELL);
    }

    /** בלי צירוף מנעול־דלת: הוא מנעולים, לא
        דלתות — בקשת דלתות לא מצילה אותו ולהפך. */
    static String doorsStripLockDoor(String text) {
        return locksStripPhrases(text,
                DOORS_LOCK_DOOR);
    }

    static boolean doorsLockDoorHit(String text) {
        return locksPhraseHit(text, DOORS_LOCK_DOOR);
    }

    /** צירוף מנעול־דלת לקנונית قفل בכותרת נקייה,
        כדי ש־باب שבתוכו לא יידחה כדלתות ו־قفل
        יישאר להתאמת בקשת־המנעולים. */
    static String doorsLockDoorToCanonical(
            String text) {
        return locksPhrasesToCanonical(text,
                DOORS_LOCK_DOOR, "قفل");
    }

    private static boolean doorsBaseHit(String text) {
        if (text == null || text.trim().isEmpty()) {
            return false;
        }
        String clean = doorsStripLockDoor(
                doorsStripBell(doorsStripSong(text)));
        // ערבית מדויקת לטוקן (بالباب/باب فيروز/
        // أبواب فيروز); بابي/كالباب אינם כאן.
        // أبواب מנורמלת ל־ابواب במפתח הערבי.
        if (candlestickArabicBaseHit(clean,
                "ابواب", "باب")) {
            return true;
        }
        // לטינית בטוקן שלם בלבד: doorway/outdoor
        // אינם door, ו־open door הוסר למעלה
        // כצירוף־שיר.
        if (hatLatinHit(clean, "doors", "door")) {
            return true;
        }
        // עברית כולל תחיליות מחוברות וסמיכות
        // (בדלתות/הדלתות/לדלת/דלתות עץ).
        return candlestickHebrewFormHit(clean,
                "דלתות")
                || candlestickHebrewFormHit(clean,
                    "דלת");
    }

    private static boolean doorsFakeFormHit(
            String query, String base) {
        if (query == null) return false;
        java.util.Set<String> toks =
                new java.util.HashSet<>(java.util.Arrays
                        .asList(Logic.normalizeArabicKey(
                                query).split("\\s+")));
        for (String pre : new String[]{"وبه",
                "وله", "وب", "ول", "وه", "به", "له",
                "شه", "ب", "ه", "ل", "و", "مه", "م",
                "ش", ""}) {
            if (toks.contains(pre + base)) return true;
        }
        return false;
    }

    private static boolean doorsFakeHit(String query) {
        if (query == null) return false;
        // הצורה שהמרת־השאילתה הישנה יצרה (door
        // חיפש دور, doors חיפשו دورس, דלת חיפשה
        // دلت, דלתות חיפשו دلتوت, בדלתות بدلتوت,
        // הדלתות هدلتوت, לדלת لدلت) כש־Net מקבל
        // רק שאילתה מומרת (הצעות): מזוהה כבקשה,
        // לא מוצגת כערבית. צירוף־שיר/מנעול־דלת/
        // פעמון מומר הוסר למעלה ואינו בקשה.
        // טוקן שלם בלבד.
        String clean = doorsStripLockDoor(
                doorsStripBell(doorsStripSong(query)));
        java.util.Set<String> toks =
                new java.util.HashSet<>(java.util.Arrays
                        .asList(Logic.normalizeArabicKey(
                                clean).split("\\s+")));
        for (String fake : new String[]{
                "دورس", "دور"}) {
            if (toks.contains(fake)) return true;
        }
        return doorsFakeFormHit(clean, "دلتوت")
                || doorsFakeFormHit(clean, "دلت");
    }

    /** כותרת דלתות (קרדיט־עיצוב או צירוף־שיר
        או מנעול־דלת או פעמון־דלת לבדם אינם
        כותרת כזו). */
    static boolean doorsTitleHit(String title) {
        return doorsBaseHit(doorsStripCredit(title));
    }

    /** בקשת דלתות מפורשת בכל כתב, כולל צורת
        صورة X וקרדיט־עיצוב וצורה מזויפת מהמרה
        ישנה; باب القلب/door of my heart/דלת
        הלב לבדם אינם בקשה, ו־قفل باب/door lock/
        מנעול דלת אינם בקשת דלתות. */
    static boolean doorsExplicitQuery(String query) {
        if (query == null) return false;
        return doorsBaseHit(query)
                || doorsFakeHit(query);
    }

    /** שאילתה גולמית שהיא רק צירוף־שיר (باب
        القلب/door of my heart/דלת הלב): ההמרה
        שלה אינה בקשת דלת מסחרית ולא מצילה
        כותרת. */
    private static boolean doorsSongOnlyQuery(
            String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return false;
        }
        String stripped = doorsStripSong(raw);
        if (doorsExplicitQuery(stripped)) {
            return false;
        }
        return !stripped.equalsIgnoreCase(
                raw.trim().replaceAll("\\s+", " "));
    }

    static boolean doorsNoiseHit(String title,
                                String query) {
        return doorsTitleHit(title)
                && !(doorsExplicitQuery(query)
                    && !doorsSongOnlyQuery(query));
    }

    /** כל צורות המשפחה בכל כתב לצורה קנונית
        אחת (باب), כדי שכותרת בכתב אחר תתאים
        לבקשה מפורשת בין־כתבית ובין יחיד לרבים,
        וצורה מזויפת הופכת לערבית אמיתית. טוקן/
        צירוף שלם בלבד, כדי ש־بابي/doorway/
        open door לא ייפגעו (צירוף־השיר מוסר
        לפני כן ב־sanitize). צירוף מנעול־דלת
        הופך לקנונית قفل בלבד, כדי שלא ייראה
        כבקשת דלתות. */
    private static String doorsCanonicalForms(
            String text) {
        String out = doorsLockDoorToCanonical(
                text == null ? "" : text);
        out = locksPhrasesToCanonical(out,
                DOORS_WOODEN_PLUR, "باب");
        out = locksPhrasesToCanonical(out,
                DOORS_WOODEN_SING, "باب");
        for (String form : new String[]{
                "doors", "door"}) {
            out = bagsReplaceToken(out, form, "باب");
        }
        for (String base : new String[]{"דלתות",
                "דלת"}) {
            for (String pre : new String[]{"ובה",
                    "ולה", "וב", "ול", "וה", "בה", "לה",
                    "שה", "ב", "ל", "ה", "ו", "מה", "מ",
                    "ש", ""}) {
                out = bagsReplaceToken(out, pre + base,
                        "باب");
            }
        }
        for (String base : new String[]{"أبواب",
                "ابواب", "باب"}) {
            for (String pre : new String[]{"وال",
                    "بال", "لل", "ول", "وب", "وبال",
                    "ولل", "فال", "ال", "و", "ب", "ل",
                    "ف", ""}) {
                out = bagsReplaceToken(out, pre + base,
                        "باب");
            }
        }
        for (String fake : new String[]{
                "دورس", "دور"}) {
            out = bagsReplaceToken(out, fake, "باب");
        }
        for (String base : new String[]{"دلتوت",
                "دلت"}) {
            for (String pre : new String[]{"وبه",
                    "وله", "وب", "ول", "وه", "به", "له",
                    "شه", "ب", "ه", "ل", "و", "مه", "م",
                    "ش", ""}) {
                out = bagsReplaceToken(out, pre + base,
                        "باب");
            }
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** שאילתה לבדיקות Logic: צירוף תמונת־/
        עיצוב־דלתות הופך לבקשת המשפחה בלבד, כדי
        שלא יציל כותרת תמונות־בלבד/עיצוב־בלבד;
        צירוף־שיר מוסר כדי שלא יהפוך לבקשה
        מסחרית. */
    static String doorsSanitizeQuery(String query) {
        String out = query == null ? "" : query;
        out = doorsStripSong(out);
        out = doorsStripPhoto(out);
        for (String[] p : DOORS_CREDIT) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        return doorsCanonicalForms(out);
    }

    /** כוונת חיפוש בערבית אמיתית, בלי תעתיק
        מזויף, לכל צורה בנפרד: door/דלת→باب,
        doors/דלתות→أبواب, wooden door/דלת עץ→
        باب خشبي, wooden doors/דלתות עץ→أبواب
        خشبية, door photo/תמונת דלת→صورة باب,
        door design/עיצוב דלת→تصميم الباب; יחיד
        ורבים יחד שומרים את כולם. שם הזמר מההמרה
        הקיימת נשמר; רק צורת הדלת מוחלפת, וצורת
        صورة/تصميم של משפחה אחרת לא נמחקת.
        צירוף־שיר לבדו אינו כוונת דלתות, וצירוף
        מנעול־דלת אינו כוונת דלתות. */
    static String doorsQueryToArabic(String rawQuery,
                                    String arabicQuery) {
        String ar = arabicQuery == null ? "" : arabicQuery;
        String raw = rawQuery == null ? "" : rawQuery;
        if (doorsSongOnlyQuery(raw)) {
            if (raw.contains("باب")
                    || raw.contains("أبواب")
                    || doorsSongPhraseHit(ar)) {
                return ar;
            }
            String out = ar;
            for (String form : new String[]{
                    "دورس", "دور",
                    "دلتوت", "دلت"}) {
                out = bagsReplaceToken(out, form, " ");
            }
            return out.replaceAll("\\s+", " ").trim();
        }
        if (!doorsExplicitQuery(raw)
                && !doorsExplicitQuery(ar)) {
            return ar;
        }
        String all = doorsStripSong(raw + " " + ar);
        String low = all.toLowerCase();
        boolean design = false;
        for (String[] p : DOORS_CREDIT) {
            if (low.contains(p[0].toLowerCase())
                    || all.contains(p[0])) {
                design = true; break;
            }
        }
        boolean photo = false;
        if (!design) {
            for (String[] p : DOORS_PHOTO) {
                if (low.contains(p[0].toLowerCase())
                        || all.contains(p[0])) {
                    photo = true; break;
                }
            }
        }
        // בלי מנעול־דלת/פעמון ובלי תת־צורת העץ,
        // כדי ש־باب خشبي לא יוסיף גם باب וגם باب
        // خشبي, ו־قفل باب לא יוסיף דלת
        String det = doorsStripLockDoor(
                doorsStripBell(all));
        boolean woodSing = locksPhraseHit(det,
                DOORS_WOODEN_SING);
        boolean woodPlur = locksPhraseHit(det,
                DOORS_WOODEN_PLUR);
        String noSub = locksStripPhrases(
                locksStripPhrases(det,
                    DOORS_WOODEN_PLUR),
                    DOORS_WOODEN_SING);
        boolean sing = hatLatinHit(noSub, "door")
                || candlestickArabicBaseHit(noSub,
                    "باب")
                || candlestickHebrewFormHit(noSub,
                    "דלת")
                || doorsFakeFormHit(noSub, "دور")
                || doorsFakeFormHit(noSub, "دلت");
        boolean plur = hatLatinHit(noSub, "doors")
                || candlestickArabicBaseHit(noSub,
                    "ابواب")
                || candlestickHebrewFormHit(noSub,
                    "דלתות")
                || doorsFakeFormHit(noSub, "دورس")
                || doorsFakeFormHit(noSub, "دلتوت");
        StringBuilder phrase = new StringBuilder();
        if (sing) {
            if (phrase.length() > 0) phrase.append(' ');
            phrase.append(design ? "تصميم الباب"
                    : photo ? "صورة باب" : "باب");
        }
        if (plur) {
            if (phrase.length() > 0) phrase.append(' ');
            phrase.append(design ? "تصميم الأبواب"
                    : photo ? "صورة أبواب"
                    : "أبواب");
        }
        if (woodSing) {
            if (phrase.length() > 0) phrase.append(' ');
            phrase.append(design
                    ? "تصميم الباب الخشبي"
                    : photo ? "صورة باب خشبي"
                    : "باب خشبي");
        }
        if (woodPlur) {
            if (phrase.length() > 0) phrase.append(' ');
            phrase.append(design
                    ? "تصميم الأبواب الخشبية"
                    : photo ? "صورة أبواب خشبية"
                    : "أبواب خشبية");
        }
        if (phrase.length() == 0) {
            phrase.append("باب");
        }
        String core = doorsSanitizeQuery(ar);
        StringBuilder kept = new StringBuilder();
        String[] toks = core.split("\\s+");
        for (int i = 0; i < toks.length; i++) {
            String tok = toks[i];
            if (tok.isEmpty() || tok.equals("باب")) {
                continue;
            }
            boolean marker = tok.equals("صورة")
                    || tok.equals("صور")
                    || tok.equals("تصميم")
                    || tok.equalsIgnoreCase("photo")
                    || tok.equalsIgnoreCase("photos")
                    || tok.equalsIgnoreCase("picture")
                    || tok.equalsIgnoreCase("pictures")
                    || tok.equalsIgnoreCase("design")
                    || tok.equals("תמונת")
                    || tok.equals("תמונות")
                    || tok.equals("עיצוב");
            if (marker && (photo || design)) {
                boolean prevOurs = i > 0
                        && toks[i - 1].equals("باب");
                boolean nextOurs = i + 1 < toks.length
                        && toks[i + 1].equals("باب");
                if (prevOurs || nextOurs) continue;
            }
            // lock door: كוונת המנעולים כבר הוסיפה
            // قفل, ואין לכפול אותו בכוונת הדלתות
            if (kept.toString().endsWith(" " + tok)
                    || kept.toString().equals(tok)) {
                continue;
            }
            if (kept.length() > 0) kept.append(' ');
            kept.append(tok);
        }
        return (kept + " " + phrase).trim()
                .replaceAll("\\s+", " ");
    }

    private static String doorsCleanTitle(String title) {
        // צירוף מנעול־דלת הופך לקנונית قفل, כדי
        // ש־باب שבתוכו לא יידחה כדלתות ב־Logic
        // על כותרת נקייה; פעמון־דלת נשאר כמות
        // שהוא כדי ש־Logic עדיין ידחה אותו
        return doorsLockDoorToCanonical(
                doorsStripSong(
                    doorsStripPhoto(
                        doorsStripCredit(title))));
    }

    /** שער תוצאות אחיד לכל המשפחות כולל
        דלתות (חיפוש בלבד). */
    static java.util.List<Song> doorsArabicOnly(
            java.util.List<Song> in, String arabicQuery,
            String rawQuery) {
        return familyArabicOnly(in, arabicQuery, rawQuery);
    }

    static int doorsAwareScore(Song s,
            String arabicQuery, String rawQuery) {
        return familyAwareScore(s, arabicQuery, rawQuery);
    }

    /** הצעות אחידות לכל המשפחות כולל דלתות
        (חיפוש בלבד). */
    static java.util.List<String> doorsCleanSuggestions(
            java.util.List<String> raw, String query) {
        return familyCleanSuggestions(raw, query);
    }

    static boolean doorsPlaylistNoise(String title,
                                     String query) {
        return familyPlaylistNoise(title, query);
    }

    static boolean doorsPlaylistBelongs(String title,
            String uploader, String artistAr,
            String artistHe, boolean explicitDoors) {
        return familyPlaylistBelongs(title, uploader,
                artistAr, artistHe, false, false, false,
                false, false, false, false, false, false,
                false, false, false, false, false, false,
                false, false, false, false, false, false,
                false, false, false, false, false,
                explicitDoors);
    }

    // חלונות על שם הזמר — شباك/الشباك/شبابيك/
    // الشبابيك/نافذة/النافذة/نوافذ/النوافذ/
    // شباك زجاجي/صورة شباك, window/windows/
    // glass window/window photo, פיירוז חלון/
    // חלונות/החלון/החלונות/בחלון/לחלון/
    // חלון זכוכית/תמונת חלון כולל תחיליות
    // מחוברות וסמיכות (شباك فيروز/نافذة فيروز/
    // בחלון/החלונות/לחלון) — משפחה נפרדת
    // (windows) מכל 26 המשפחות הקודמות עד
    // דלתות: בקשה לחלון לא מצילה דלת/מנעול/
    // מפתח/פנס/מנורה/נרות/פמוטים/מגנטים/
    // איפור/מטרייה/תכשיטים וכו' ולהפך, ובקשה
    // לשתי משפחות שומרת את שתיהן; דלת וחלון
    // בשתי מילים נפרדות (door window/דלת חלון/
    // باب شباك) הן בקשה לשתי המשפחות. אחיד
    // בשער/הצעות/אלבומים/דף־זמר בכל כתב דרך
    // פונקציות family למטה, בקשה מפורשת בכל
    // כתב נשמרת בין־כתבית ובין יחיד לרבים,
    // כוונות בלי ערבית מזויפת לכל צורה בנפרד
    // (window/חלון→شباك, windows/חלונות→
    // شبابيك, نافذة/نوافذ נשמרות כמות שהן,
    // glass window/חלון זכוכית→شباك زجاجي,
    // glass windows/חלונות זכוכית→شبابيك
    // زجاجية, window photo/תמונת חלון→صورة
    // شباك, window design/עיצוב חלון→تصميم
    // الشباك), קרדיט־עיצוב בשיר אמיתי עובר.
    // מילה־בשיר/צירוף לגיטימי: على الشباك/
    // شباك الحبيب/شباك حبيبي/شباك مفتوح, by
    // the window/at the window/open window,
    // על החלון/ליד החלון/חלון פתוח אינם חלון
    // מסחרי ואינם בקשת חלונות. شباك/window/
    // חלון חשופים מחוץ לצירופים המוכרים הם
    // הצורה המסחרית. אינן גרסה קצרה, גם חלון
    // קצר/شباك قصير/short window כמוצר.
    // גבולות כנים: شباكي/شباكها (שייכות)
    // ו־كشباك (דימוי) אינם כאן — הבדיקה
    // הערבית מדויקת לטוקן; windowsill/
    // windowpane אינם window; ويندوو/ويندووس/
    // حلون/حلونوت המזויפות מהמרה ישנה מזוהות
    // כבקשה במסלול ההצעות־המומרות בלבד ולא
    // מוצגות כערבית, ו־by the window המומר
    // (ويندوو לבדו) אינו ניתן להבחנה מ־window
    // מומר באותו מסלול.
    private static final String[][] WINDOWS_CREDIT = {
        {"تصميم الشبابيك الزجاجية",
         "الشبابيك الزجاجية"},
        {"تصميم شبابيك زجاجية", "شبابيك زجاجية"},
        {"تصميم الشباك الزجاجي", "الشباك الزجاجي"},
        {"تصميم شباك زجاجي", "شباك زجاجي"},
        {"تصميم النوافذ الزجاجية",
         "النوافذ الزجاجية"},
        {"تصميم نوافذ زجاجية", "نوافذ زجاجية"},
        {"تصميم النافذة الزجاجية",
         "النافذة الزجاجية"},
        {"تصميم نافذة زجاجية", "نافذة زجاجية"},
        {"تصميم الشبابيك", "الشبابيك"},
        {"تصميم شبابيك", "شبابيك"},
        {"تصميم الشباك", "الشباك"},
        {"تصميم شباك", "شباك"},
        {"تصميم النوافذ", "النوافذ"},
        {"تصميم نوافذ", "نوافذ"},
        {"تصميم النافذة", "النافذة"},
        {"تصميم نافذة", "نافذة"},
        {"glass windows design", "glass windows"},
        {"glass window design", "glass window"},
        {"windows design", "windows"},
        {"window design", "window"},
        {"עיצוב חלונות זכוכית", "חלונות זכוכית"},
        {"עיצוב חלון זכוכית", "חלון זכוכית"},
        {"עיצוב החלונות", "החלונות"},
        {"עיצוב חלונות", "חלונות"},
        {"עיצוב החלון", "החלון"},
        {"עיצוב חלון", "חלון"}};
    private static final String[][] WINDOWS_PHOTO = {
        {"صورة الشبابيك الزجاجية",
         "الشبابيك الزجاجية"},
        {"صور الشبابيك الزجاجية",
         "الشبابيك الزجاجية"},
        {"صورة شبابيك زجاجية", "شبابيك زجاجية"},
        {"صور شبابيك زجاجية", "شبابيك زجاجية"},
        {"صورة الشباك الزجاجي", "الشباك الزجاجي"},
        {"صور الشباك الزجاجي", "الشباك الزجاجي"},
        {"صورة شباك زجاجي", "شباك زجاجي"},
        {"صور شباك زجاجي", "شباك زجاجي"},
        {"صورة النوافذ الزجاجية",
         "النوافذ الزجاجية"},
        {"صور النوافذ الزجاجية",
         "النوافذ الزجاجية"},
        {"صورة نوافذ زجاجية", "نوافذ زجاجية"},
        {"صور نوافذ زجاجية", "نوافذ زجاجية"},
        {"صورة النافذة الزجاجية",
         "النافذة الزجاجية"},
        {"صور النافذة الزجاجية",
         "النافذة الزجاجية"},
        {"صورة نافذة زجاجية", "نافذة زجاجية"},
        {"صور نافذة زجاجية", "نافذة زجاجية"},
        {"صورة الشبابيك", "الشبابيك"},
        {"صور الشبابيك", "الشبابيك"},
        {"صورة شبابيك", "شبابيك"},
        {"صور شبابيك", "شبابيك"},
        {"صورة الشباك", "الشباك"},
        {"صور الشباك", "الشباك"},
        {"صورة شباك", "شباك"},
        {"صور شباك", "شباك"},
        {"صورة النوافذ", "النوافذ"},
        {"صور النوافذ", "النوافذ"},
        {"صورة نوافذ", "نوافذ"},
        {"صور نوافذ", "نوافذ"},
        {"صورة النافذة", "النافذة"},
        {"صور النافذة", "النافذة"},
        {"صورة نافذة", "نافذة"},
        {"صور نافذة", "نافذة"},
        {"glass windows photos", "glass windows"},
        {"glass windows photo", "glass windows"},
        {"glass windows pictures", "glass windows"},
        {"glass windows picture", "glass windows"},
        {"glass window photos", "glass window"},
        {"glass window photo", "glass window"},
        {"glass window pictures", "glass window"},
        {"glass window picture", "glass window"},
        {"windows photos", "windows"},
        {"windows photo", "windows"},
        {"windows pictures", "windows"},
        {"windows picture", "windows"},
        {"window photos", "window"},
        {"window photo", "window"},
        {"window pictures", "window"},
        {"window picture", "window"},
        {"תמונות חלונות זכוכית", "חלונות זכוכית"},
        {"תמונת חלונות זכוכית", "חלונות זכוכית"},
        {"תמונות חלון זכוכית", "חלון זכוכית"},
        {"תמונת חלון זכוכית", "חלון זכוכית"},
        {"תמונות החלונות", "החלונות"},
        {"תמונת החלונות", "החלונות"},
        {"תמונות חלונות", "חלונות"},
        {"תמונת חלונות", "חלונות"},
        {"תמונות החלון", "החלון"},
        {"תמונת החלון", "החלון"},
        {"תמונות חלון", "חלון"},
        {"תמונת חלון", "חלון"}};
    // צירוף־שיר/לגיטימי, לא חלון מסחרי, וצורותיו
    // המומרות (ات ويندوو/وبين ويندوو/على
    // هحلون/حلون فتوح) בשאילתה מומרת בלבד.
    private static final String[] WINDOWS_SONG = {
        "شبابيك الحبيب", "شباك الحبيب",
        "شباك حبيبي", "نوافذ الحبيب",
        "نافذة الحبيب", "على الشبابيك",
        "على الشباك", "عند الشباك",
        "على النوافذ", "على النافذة",
        "عند النافذة", "شبابيك مفتوحة",
        "شباك مفتوح", "نوافذ مفتوحة",
        "نافذة مفتوحة", "أغنية الشباك",
        "أغنية شباك",
        "windows song", "window song",
        "open windows", "open window",
        "by the windows", "by the window",
        "at the windows", "at the window",
        "on the window",
        "חלונות פתוחים", "חלון פתוח",
        "החלון הפתוח", "על החלונות",
        "על החלון", "ליד החלון",
        "ات ويندووس", "ات ويندوو",
        "وبين ويندووس", "وبين ويندوو",
        "على هحلونوت", "على هحلون",
        "حلونوت فتوحيم", "حلون فتوح"};
    // תת־צורת זכוכית כצירוף אחד בכל כתב, כולל
    // צורה מזויפת מהמרה ישנה (glass window
    // חיפש جلاسس ويندوو, חלון זכוכית חיפש حلون
    // زكوكيت): glass window/חלון זכוכית הוא
    // شباك زجاجي, לא חלון חשוף נוסף בכוונה.
    private static final String[]
            WINDOWS_GLASS_SING = {
        "الشباك الزجاجي", "شباك زجاجي",
        "شباك زجاج", "glass window",
        "חלון זכוכית", "חלון מזכוכית",
        "جلاسس ويندوو", "حلون زكوكيت"};
    private static final String[]
            WINDOWS_GLASS_SING_NAF = {
        "النافذة الزجاجية", "نافذة زجاجية",
        "نافذة زجاج"};
    private static final String[]
            WINDOWS_GLASS_PLUR = {
        "الشبابيك الزجاجية", "شبابيك زجاجية",
        "شبابيك زجاج", "glass windows",
        "חלונות זכוכית", "חלונות מזכוכית",
        "جلاسس ويندووس", "حلونوت زكوكيت"};
    private static final String[]
            WINDOWS_GLASS_PLUR_NAF = {
        "النوافذ الزجاجية", "نوافذ زجاجية",
        "نوافذ زجاج"};

    /** כותרת בלי קרדיט־עיצוב־חלונות: הקרדיט
        אינו רעש, אבל רעש אחר באותה כותרת
        נשאר. */
    static String windowsStripCredit(String title) {
        String out = title == null ? "" : title;
        for (String[] p : WINDOWS_CREDIT) {
            out = bagsReplacePhrase(out, p[0], " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** صورة شباك/window photo/תמונת חלון
        כצירוף אחד: מילה־תמונה צמודה אינה בקשת
        תמונות־בלבד. */
    static String windowsStripPhoto(String title) {
        String out = title == null ? "" : title;
        for (String[] p : WINDOWS_PHOTO) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** בלי צירוף־השיר: على الشباك/شباك
        الحبيب/by the window/open window/על
        החלון/חלון פתוח לבדם אינם חלון מסחרי
        ואינם בקשת חלונות. */
    static String windowsStripSong(String title) {
        String out = title == null ? "" : title;
        for (String p : WINDOWS_SONG) {
            out = bagsReplacePhrase(out, p, " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    static boolean windowsSongPhraseHit(String title) {
        if (title == null) return false;
        return !windowsStripSong(title)
                .equalsIgnoreCase(title.trim()
                    .replaceAll("\\s+", " "));
    }

    private static boolean windowsBaseHit(String text) {
        if (text == null || text.trim().isEmpty()) {
            return false;
        }
        // תת־צורת החלון של וילונות (window
        // curtain/וילון חלון/ستارة نافذة) היא
        // וילונות, לא חלון: מוסרת כאן כדי
        // שבקשת וילון לא תהיה בקשת חלונות
        // ולהפך; curtain window בסדר ההפוך
        // נשאר שתי משפחות.
        String clean = curtainsStripWindowSubform(
                windowsStripSong(text));
        // ערבית מדויקת לטוקן (بالشباك/شباك
        // فيروز/نافذة فيروز); شباكي/كشباك אינם
        // כאן. نافذة מנורמלת ל־نافذه במפתח הערבי.
        if (candlestickArabicBaseHit(clean,
                "شبابيك", "شباك", "نوافذ",
                "نافذه")) {
            return true;
        }
        // לטינית בטוקן שלם בלבד: windowsill/
        // windowpane אינם window, ו־open
        // window הוסר למעלה כצירוף־שיר.
        if (hatLatinHit(clean, "windows",
                "window")) {
            return true;
        }
        // עברית כולל תחיליות מחוברות וסמיכות
        // (בחלון/החלונות/לחלון/חלון זכוכית);
        // חלון מנורמל ל־חלונ במפתח העברי.
        return candlestickHebrewFormHit(clean,
                "חלונות")
                || candlestickHebrewFormHit(clean,
                    "חלונ");
    }

    private static boolean windowsFakeFormHit(
            String query, String base) {
        if (query == null) return false;
        java.util.Set<String> toks =
                new java.util.HashSet<>(java.util.Arrays
                        .asList(Logic.normalizeArabicKey(
                                query).split("\\s+")));
        for (String pre : new String[]{"وبه",
                "وله", "وب", "ول", "وه", "به", "له",
                "شه", "ب", "ه", "ل", "و", "مه", "م",
                "ش", ""}) {
            if (toks.contains(pre + base)) return true;
        }
        return false;
    }

    private static boolean windowsFakeHit(String query) {
        if (query == null) return false;
        // הצורה שהמרת־השאילתה הישנה יצרה
        // (window חיפש ويندوو, windows חיפשו
        // ويندووس, glass window חיפש جلاسس
        // ويندوو, חלון חיפש حلون, חלונות חיפשו
        // حلونوت, החלון هحلون, בחלון بحلون,
        // לחלון لحلون, חלון זכוכית حلون زكوكيت)
        // כש־Net מקבל רק שאילתה מומרת (הצעות):
        // מזוהה כבקשה, לא מוצגת כערבית.
        // צירוף־שיר מומר הוסר למעלה ואינו בקשה.
        // טוקן שלם בלבד.
        String clean = curtainsStripWindowSubform(
                windowsStripSong(query));
        java.util.Set<String> toks =
                new java.util.HashSet<>(java.util.Arrays
                        .asList(Logic.normalizeArabicKey(
                                clean).split("\\s+")));
        for (String fake : new String[]{
                "ويندووس", "ويندوو"}) {
            if (toks.contains(fake)) return true;
        }
        return windowsFakeFormHit(clean, "حلونوت")
                || windowsFakeFormHit(clean, "حلون");
    }

    /** כותרת חלונות (קרדיט־עיצוב או
        צירוף־שיר לבדם אינם כותרת כזו). */
    static boolean windowsTitleHit(String title) {
        return windowsBaseHit(
                windowsStripCredit(title));
    }

    /** בקשת חלונות מפורשת בכל כתב, כולל
        צורת صورة X וקרדיט־עיצוב וצורה מזויפת
        מהמרה ישנה; على الشباك/by the
        window/על החלון לבדם אינם בקשה. */
    static boolean windowsExplicitQuery(String query) {
        if (query == null) return false;
        return windowsBaseHit(query)
                || windowsFakeHit(query);
    }

    /** שאילתה גולמית שהיא רק צירוף־שיר (على
        الشباك/by the window/על החלון): ההמרה
        שלה אינה בקשת חלון מסחרי ולא מצילה
        כותרת. */
    private static boolean windowsSongOnlyQuery(
            String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return false;
        }
        String stripped = windowsStripSong(raw);
        if (windowsExplicitQuery(stripped)) {
            return false;
        }
        return !stripped.equalsIgnoreCase(
                raw.trim().replaceAll("\\s+", " "));
    }

    static boolean windowsNoiseHit(String title,
                                   String query) {
        return windowsTitleHit(title)
                && !(windowsExplicitQuery(query)
                    && !windowsSongOnlyQuery(query));
    }

    /** כל צורות המשפחה בכל כתב לצורה קנונית
        אחת (شباك), כדי שכותרת בכתב אחר תתאים
        לבקשה מפורשת בין־כתבית ובין יחיד לרבים,
        וצורה מזויפת הופכת לערבית אמיתית. טוקן/
        צירוף שלם בלבד, כדי ש־شباكي/windowsill/
        open window לא ייפגעו (צירוף־השיר מוסר
        לפני כן ב־sanitize). */
    private static String windowsCanonicalForms(
            String text) {
        String out = text == null ? "" : text;
        out = locksPhrasesToCanonical(out,
                WINDOWS_GLASS_PLUR, "شباك");
        out = locksPhrasesToCanonical(out,
                WINDOWS_GLASS_PLUR_NAF, "شباك");
        out = locksPhrasesToCanonical(out,
                WINDOWS_GLASS_SING, "شباك");
        out = locksPhrasesToCanonical(out,
                WINDOWS_GLASS_SING_NAF, "شباك");
        for (String form : new String[]{
                "windows", "window"}) {
            out = bagsReplaceToken(out, form, "شباك");
        }
        for (String base : new String[]{"חלונות",
                "חלון"}) {
            for (String pre : new String[]{"ובה",
                    "ולה", "וב", "ול", "וה", "בה", "לה",
                    "שה", "ב", "ל", "ה", "ו", "מה", "מ",
                    "ש", ""}) {
                out = bagsReplaceToken(out, pre + base,
                        "شباك");
            }
        }
        for (String base : new String[]{"شبابيك",
                "شباك", "نوافذ", "نافذة", "نافذه"}) {
            for (String pre : new String[]{"وال",
                    "بال", "لل", "ول", "وب", "وبال",
                    "ولل", "فال", "ال", "و", "ب", "ل",
                    "ف", ""}) {
                out = bagsReplaceToken(out, pre + base,
                        "شباك");
            }
        }
        for (String fake : new String[]{
                "ويندووس", "ويندوو"}) {
            out = bagsReplaceToken(out, fake, "شباك");
        }
        for (String base : new String[]{"حلونوت",
                "حلون"}) {
            for (String pre : new String[]{"وبه",
                    "وله", "وب", "ول", "وه", "به", "له",
                    "شه", "ب", "ه", "ل", "و", "مه", "م",
                    "ش", ""}) {
                out = bagsReplaceToken(out, pre + base,
                        "شباك");
            }
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** שאילתה לבדיקות Logic: צירוף תמונת־/
        עיצוב־חלונות הופך לבקשת המשפחה בלבד,
        כדי שלא יציל כותרת תמונות־בלבד/עיצוב־
        בלבד; צירוף־שיר מוסר כדי שלא יהפוך
        לבקשה מסחרית. */
    static String windowsSanitizeQuery(String query) {
        String out = query == null ? "" : query;
        out = windowsStripSong(out);
        out = windowsStripPhoto(out);
        for (String[] p : WINDOWS_CREDIT) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        return windowsCanonicalForms(out);
    }

    /** כוונת חיפוש בערבית אמיתית, בלי תעתיק
        מזויף, לכל צורה בנפרד: window/חלון→
        شباك, windows/חלונות→شبابيك, نافذة/
        نوافذ נשמרות, glass window/חלון
        זכוכית→شباك زجاجي, glass windows/
        חלונות זכוכית→شبابيك زجاجية, window
        photo/תמונת חלון→صورة شباك, window
        design/עיצוב חלון→تصميم الشباك; יחיד
        ורבים יחד שומרים את כולם. שם הזמר
        מההמרה הקיימת נשמר; רק צורת החלון
        מוחלפת, וצורת صورة/تصميم של משפחה
        אחרת לא נמחקת. צירוף־שיר לבדו אינו
        כוונת חלונות. */
    static String windowsQueryToArabic(String rawQuery,
                                       String arabicQuery) {
        String ar = arabicQuery == null ? "" : arabicQuery;
        String raw = rawQuery == null ? "" : rawQuery;
        if (windowsSongOnlyQuery(raw)) {
            if (raw.contains("شباك")
                    || raw.contains("شبابيك")
                    || raw.contains("نافذة")
                    || raw.contains("نوافذ")
                    || windowsSongPhraseHit(ar)) {
                return ar;
            }
            String out = ar;
            for (String form : new String[]{
                    "ويندووس", "ويندوو",
                    "حلونوت", "حلون"}) {
                out = bagsReplaceToken(out, form, " ");
            }
            return out.replaceAll("\\s+", " ").trim();
        }
        if (!windowsExplicitQuery(raw)
                && !windowsExplicitQuery(ar)) {
            return ar;
        }
        String all = windowsStripSong(raw + " " + ar);
        String low = all.toLowerCase();
        boolean design = false;
        for (String[] p : WINDOWS_CREDIT) {
            if (low.contains(p[0].toLowerCase())
                    || all.contains(p[0])) {
                design = true; break;
            }
        }
        boolean photo = false;
        if (!design) {
            for (String[] p : WINDOWS_PHOTO) {
                if (low.contains(p[0].toLowerCase())
                        || all.contains(p[0])) {
                    photo = true; break;
                }
            }
        }
        // בלי תת־צורת הזכוכית, כדי ש־شباك
        // زجاجي לא יוסיף גם شباك וגם شباك زجاجي
        String det = all;
        boolean glassSing = locksPhraseHit(det,
                WINDOWS_GLASS_SING);
        boolean glassSingNaf = locksPhraseHit(det,
                WINDOWS_GLASS_SING_NAF);
        boolean glassPlur = locksPhraseHit(det,
                WINDOWS_GLASS_PLUR);
        boolean glassPlurNaf = locksPhraseHit(det,
                WINDOWS_GLASS_PLUR_NAF);
        String noSub = locksStripPhrases(
                locksStripPhrases(
                locksStripPhrases(
                locksStripPhrases(det,
                    WINDOWS_GLASS_PLUR),
                    WINDOWS_GLASS_PLUR_NAF),
                    WINDOWS_GLASS_SING),
                    WINDOWS_GLASS_SING_NAF);
        boolean sing = hatLatinHit(noSub, "window")
                || candlestickArabicBaseHit(noSub,
                    "شباك")
                || candlestickHebrewFormHit(noSub,
                    "חלונ")
                || windowsFakeFormHit(noSub, "ويندوو")
                || windowsFakeFormHit(noSub, "حلون");
        boolean plur = hatLatinHit(noSub, "windows")
                || candlestickArabicBaseHit(noSub,
                    "شبابيك")
                || candlestickHebrewFormHit(noSub,
                    "חלונות")
                || windowsFakeFormHit(noSub,
                    "ويندووس")
                || windowsFakeFormHit(noSub,
                    "حلونوت");
        boolean singNaf = candlestickArabicBaseHit(
                noSub, "نافذه");
        boolean plurNaf = candlestickArabicBaseHit(
                noSub, "نوافذ");
        StringBuilder phrase = new StringBuilder();
        if (sing) {
            if (phrase.length() > 0) phrase.append(' ');
            phrase.append(design ? "تصميم الشباك"
                    : photo ? "صورة شباك" : "شباك");
        }
        if (plur) {
            if (phrase.length() > 0) phrase.append(' ');
            phrase.append(design
                    ? "تصميم الشبابيك"
                    : photo ? "صورة شبابيك"
                    : "شبابيك");
        }
        if (singNaf) {
            if (phrase.length() > 0) phrase.append(' ');
            phrase.append(design ? "تصميم النافذة"
                    : photo ? "صورة نافذة" : "نافذة");
        }
        if (plurNaf) {
            if (phrase.length() > 0) phrase.append(' ');
            phrase.append(design ? "تصميم النوافذ"
                    : photo ? "صورة نوافذ" : "نوافذ");
        }
        if (glassSing) {
            if (phrase.length() > 0) phrase.append(' ');
            phrase.append(design
                    ? "تصميم الشباك الزجاجي"
                    : photo ? "صورة شباك زجاجي"
                    : "شباك زجاجي");
        }
        if (glassPlur) {
            if (phrase.length() > 0) phrase.append(' ');
            phrase.append(design
                    ? "تصميم الشبابيك الزجاجية"
                    : photo ? "صورة شبابيك زجاجية"
                    : "شبابيك زجاجية");
        }
        if (glassSingNaf) {
            if (phrase.length() > 0) phrase.append(' ');
            phrase.append(design
                    ? "تصميم النافذة الزجاجية"
                    : photo ? "صورة نافذة زجاجية"
                    : "نافذة زجاجية");
        }
        if (glassPlurNaf) {
            if (phrase.length() > 0) phrase.append(' ');
            phrase.append(design
                    ? "تصميم النوافذ الزجاجية"
                    : photo ? "صورة نوافذ زجاجية"
                    : "نوافذ زجاجية");
        }
        if (phrase.length() == 0) {
            phrase.append("شباك");
        }
        String core = windowsSanitizeQuery(ar);
        StringBuilder kept = new StringBuilder();
        String[] toks = core.split("\\s+");
        for (int i = 0; i < toks.length; i++) {
            String tok = toks[i];
            if (tok.isEmpty() || tok.equals("شباك")) {
                continue;
            }
            boolean marker = tok.equals("صورة")
                    || tok.equals("صور")
                    || tok.equals("تصميم")
                    || tok.equalsIgnoreCase("photo")
                    || tok.equalsIgnoreCase("photos")
                    || tok.equalsIgnoreCase("picture")
                    || tok.equalsIgnoreCase("pictures")
                    || tok.equalsIgnoreCase("design")
                    || tok.equals("תמונת")
                    || tok.equals("תמונות")
                    || tok.equals("עיצוב");
            if (marker && (photo || design)) {
                boolean prevOurs = i > 0
                        && toks[i - 1].equals("شباك");
                boolean nextOurs = i + 1 < toks.length
                        && toks[i + 1].equals("شباك");
                if (prevOurs || nextOurs) continue;
            }
            if (kept.toString().endsWith(" " + tok)
                    || kept.toString().equals(tok)) {
                continue;
            }
            if (kept.length() > 0) kept.append(' ');
            kept.append(tok);
        }
        return (kept + " " + phrase).trim()
                .replaceAll("\\s+", " ");
    }

    private static String windowsCleanTitle(
            String title) {
        return windowsStripSong(
                windowsStripPhoto(
                    windowsStripCredit(title)));
    }

    /** שער תוצאות אחיד לכל המשפחות כולל
        חלונות (חיפוש בלבד). */
    static java.util.List<Song> windowsArabicOnly(
            java.util.List<Song> in, String arabicQuery,
            String rawQuery) {
        return familyArabicOnly(in, arabicQuery,
                rawQuery);
    }

    static int windowsAwareScore(Song s,
            String arabicQuery, String rawQuery) {
        return familyAwareScore(s, arabicQuery,
                rawQuery);
    }

    /** הצעות אחידות לכל המשפחות כולל חלונות
        (חיפוש בלבד). */
    static java.util.List<String>
            windowsCleanSuggestions(
            java.util.List<String> raw, String query) {
        return familyCleanSuggestions(raw, query);
    }

    static boolean windowsPlaylistNoise(String title,
                                        String query) {
        return familyPlaylistNoise(title, query);
    }

    static boolean windowsPlaylistBelongs(String title,
            String uploader, String artistAr,
            String artistHe, boolean explicitWindows) {
        return familyPlaylistBelongs(title, uploader,
                artistAr, artistHe, false, false, false,
                false, false, false, false, false, false,
                false, false, false, false, false, false,
                false, false, false, false, false, false,
                false, false, false, false, false, false,
                explicitWindows);
    }


    // מראות על שם הזמר — مرآة/المرآة/مرايا/
    // المرايا/مرآة حائط/صورة مرآة, mirror/
    // mirrors/wall mirror/mirror photo, פיירוז
    // מראה/מראות/המראה/המראות/מראת קיר/תמונת
    // מראה כולל תחיליות מחוברות וסמיכות (مرآة
    // فيروز/מראות פיירוז/המראות/במראות) —
    // משפחה נפרדת (mirrors) מכל 27 המשפחות
    // הקודמות עד חלונות: בקשה למראה לא מצילה
    // חלון/דלת/מנעול/מפתח/פנס/מנורה/נרות/
    // פמוטים/מגנטים/איפור/מטרייה/תכשיטים וכו'
    // ולהפך, ובקשה לשתי משפחות שומרת את שתיהן;
    // חלון ומראה בשתי מילים נפרדות (window
    // mirror/חלון מראה/شباك مرآة) הן בקשה לשתי
    // המשפחות. אחיד בשער/הצעות/אלבומים/דף־זמר
    // בכל כתב דרך פונקציות family למטה, בקשה
    // מפורשת בכל כתב נשמרת בין־כתבית ובין יחיד
    // לרבים, כוונות בלי ערבית מזויפת לכל צורה
    // בנפרד (mirror/מראה→مرآة, mirrors/מראות→
    // مرايا, wall mirror/מראת קיר→مرآة حائط,
    // wall mirrors/מראות קיר→مرايا حائط, mirror
    // photo/תמונת מראה→صورة مرآة, mirror
    // design/עיצוב מראה→تصميم المرآة), קרדיט־
    // עיצוב בשיר אמיתי עובר. מילה־בשיר/צירוף
    // לגיטימי: مرآة القلب/في المرآة, in the
    // mirror, מראת הלב/במראה אינם מראה מסחרית
    // ואינם בקשת מראות; במראה לבדו הוא "בתוך
    // המראה" של שיר, לא צורת־קנייה, ובמראות
    // (רבים) כן צורה מסחרית. مرآة/mirror/מראה
    // חשופים מחוץ לצירופים המוכרים הם הצורה
    // המסחרית. אינן גרסה קצרה, גם מראה קצרה/
    // مرآة قصيرة/short mirror כמוצר. גבולות
    // כנים: مرآتي/مرآتها (שייכות) ו־كمرآة
    // (דימוי) אינם כאן — הבדיקה הערבית מדויקת
    // לטוקן ושומרת על آ מול أ, כדי ש־مرأة/
    // المرأة (אישה) לא תיתפס כמראה, אבל כתיב
    // مراه/المراه בלי همزة כן מראה; مراية/
    // مرايات בדיאלקט אינן כאן. mirrored/
    // mirrorless אינם mirror; ميررور/ميررورس/
    // مراوت/همراوت המזויפות מהמרה ישנה מזוהות
    // כבקשה במסלול ההצעות־המומרות בלבד ולא
    // מוצגות כערבית, ו־in the mirror המומר
    // (ين ثي ميررور) אינו מציל מראה מסחרית.
    private static final String[][] MIRRORS_CREDIT = {
        {"تصميم مرايا الحائط", "مرايا الحائط"},
        {"تصميم مرايا حائط", "مرايا حائط"},
        {"تصميم المرايا", "المرايا"},
        {"تصميم مرايا", "مرايا"},
        {"تصميم مرآة الحائط", "مرآة الحائط"},
        {"تصميم مرآة حائط", "مرآة حائط"},
        {"تصميم مراه الحائط", "مراه الحائط"},
        {"تصميم مراه حائط", "مراه حائط"},
        {"تصميم المرآة", "المرآة"},
        {"تصميم مرآة", "مرآة"},
        {"تصميم المراه", "المراه"},
        {"تصميم مراه", "مراه"},
        {"wall mirrors design", "wall mirrors"},
        {"wall mirror design", "wall mirror"},
        {"mirrors design", "mirrors"},
        {"mirror design", "mirror"},
        {"עיצוב מראות קיר", "מראות קיר"},
        {"עיצוב המראות", "המראות"},
        {"עיצוב מראות", "מראות"},
        {"עיצוב מראת קיר", "מראת קיר"},
        {"עיצוב המראה", "המראה"},
        {"עיצוב מראה", "מראה"}};
    private static final String[][] MIRRORS_PHOTO = {
        {"صورة مرايا الحائط", "مرايا الحائط"},
        {"صور مرايا الحائط", "مرايا الحائط"},
        {"صورة مرايا حائط", "مرايا حائط"},
        {"صور مرايا حائط", "مرايا حائط"},
        {"صورة المرايا", "المرايا"},
        {"صور المرايا", "المرايا"},
        {"صورة مرايا", "مرايا"},
        {"صور مرايا", "مرايا"},
        {"صورة مرآة الحائط", "مرآة الحائط"},
        {"صور مرآة الحائط", "مرآة الحائط"},
        {"صورة مرآة حائط", "مرآة حائط"},
        {"صور مرآة حائط", "مرآة حائط"},
        {"صورة مراه الحائط", "مراه الحائط"},
        {"صور مراه الحائط", "مراه الحائط"},
        {"صورة مراه حائط", "مراه حائط"},
        {"صور مراه حائط", "مراه حائط"},
        {"صورة المرآة", "المرآة"},
        {"صور المرآة", "المرآة"},
        {"صورة مرآة", "مرآة"},
        {"صور مرآة", "مرآة"},
        {"صورة المراه", "المراه"},
        {"صور المراه", "المراه"},
        {"صورة مراه", "مراه"},
        {"صور مراه", "مراه"},
        {"wall mirrors photos", "wall mirrors"},
        {"wall mirrors photo", "wall mirrors"},
        {"wall mirrors pictures", "wall mirrors"},
        {"wall mirrors picture", "wall mirrors"},
        {"wall mirror photos", "wall mirror"},
        {"wall mirror photo", "wall mirror"},
        {"wall mirror pictures", "wall mirror"},
        {"wall mirror picture", "wall mirror"},
        {"mirrors photos", "mirrors"},
        {"mirrors photo", "mirrors"},
        {"mirrors pictures", "mirrors"},
        {"mirrors picture", "mirrors"},
        {"mirror photos", "mirror"},
        {"mirror photo", "mirror"},
        {"mirror pictures", "mirror"},
        {"mirror picture", "mirror"},
        {"תמונות מראות קיר", "מראות קיר"},
        {"תמונת מראות קיר", "מראות קיר"},
        {"תמונות המראות", "המראות"},
        {"תמונת המראות", "המראות"},
        {"תמונות מראות", "מראות"},
        {"תמונת מראות", "מראות"},
        {"תמונות מראת קיר", "מראת קיר"},
        {"תמונת מראת קיר", "מראת קיר"},
        {"תמונות המראה", "המראה"},
        {"תמונת המראה", "המראה"},
        {"תמונות מראה", "מראה"},
        {"תמונת מראה", "מראה"}};
    // צירוף־שיר/לגיטימי, לא מראה מסחרית, וצורותיו
    // המומרות (ين ثي ميررور/مرات هلب/بمراه)
    // בשאילתה מומרת בלבד.
    private static final String[] MIRRORS_SONG = {
        "مرايا القلب", "مرآة القلب",
        "مراه القلب", "مرآة قلبي",
        "في المرايا", "في المرآة", "في المراه",
        "أمام المرآة", "امام المرآة",
        "أغنية المرآة", "أغنية مرآة",
        "mirrors song", "mirror song",
        "in the mirrors", "in the mirror",
        "mirror of my heart",
        "mirror of the heart",
        "מראות הלב", "מראת הלב", "מראת לבי",
        "במראה",
        "ين ثي ميررورس", "ين ثي ميررور",
        "مرات هلب", "بمراه"};
    // תת־צורת קיר כצירוף אחד בכל כתב, כולל צורה
    // מזויפת מהמרה ישנה (wall mirror חיפש والل
    // ميررور, מראת קיר חיפש مرات قير): wall
    // mirror/מראת קיר הוא مرآة حائط, לא מראה
    // חשופה נוספת בכוונה.
    private static final String[]
            MIRRORS_WALL_SING = {
        "مرآة الحائط", "مرآة حائط",
        "مراه الحائط", "مراه حائط",
        "wall mirror", "מראת קיר", "מראה קיר",
        "والل ميررور", "مرات قير"};
    private static final String[]
            MIRRORS_WALL_PLUR = {
        "مرايا الحائط", "مرايا حائط",
        "wall mirrors", "מראות קיר",
        "מראות הקיר",
        "والل ميررورس", "مراوت قير"};

    /** כותרת בלי קרדיט־עיצוב־מראות: הקרדיט
        אינו רעש, אבל רעש אחר באותה כותרת
        נשאר. */
    static String mirrorsStripCredit(String title) {
        String out = title == null ? "" : title;
        for (String[] p : MIRRORS_CREDIT) {
            out = bagsReplacePhrase(out, p[0], " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** صورة مرآة/mirror photo/תמונת מראה
        כצירוף אחד: מילה־תמונה צמודה אינה בקשת
        תמונות־בלבד. */
    static String mirrorsStripPhoto(String title) {
        String out = title == null ? "" : title;
        for (String[] p : MIRRORS_PHOTO) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** בלי צירוף־השיר: مرآة القلب/في المرآة/
        in the mirror/מראת הלב/במראה לבדם אינם
        מראה מסחרית ואינם בקשת מראות. */
    static String mirrorsStripSong(String title) {
        String out = title == null ? "" : title;
        for (String p : MIRRORS_SONG) {
            out = bagsReplacePhrase(out, p, " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    static boolean mirrorsSongPhraseHit(String title) {
        if (title == null) return false;
        return !mirrorsStripSong(title)
                .equalsIgnoreCase(title.trim()
                    .replaceAll("\\s+", " "));
    }

    /** مرآة/مرايا כטוקן שלם עם תחיליות מחוברות
        בלבד (بالمرآة/والمرايا/للمرآة), בלי סיומת
        שייכות (مرآتي/مرآتها מילה בשיר) ובלי כ־
        דימוי (كمرآة). בלי נרמול همزة: مرأة/
        المرأة (אישה) אינן مرآة, אבל مراه/المراه
        בלי همزة הן כתיב־מראה. */
    private static boolean mirrorsArabicHit(
            String text, boolean plural) {
        if (text == null) return false;
        String clean = Translit.stripMarks(text)
                .replace("\u0640", "");
        for (String tok : clean.split("[^\\p{L}]+")) {
            for (String pre : new String[]{"وال",
                    "بال", "لل", "ول", "وب", "وبال",
                    "ولل", "فال", "ال", "و", "ب", "ل",
                    "ف", ""}) {
                if (!tok.startsWith(pre)) continue;
                String rest = tok.substring(
                        pre.length());
                if (plural) {
                    if (rest.equals("مرايا")) {
                        return true;
                    }
                } else if (rest.equals("مرآة")
                        || rest.equals("مرآه")
                        || rest.equals("مراه")
                        || rest.equals("مراة")) {
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean mirrorsBaseHit(String text) {
        if (text == null || text.trim().isEmpty()) {
            return false;
        }
        String clean = mirrorsStripSong(text);
        // ערבית מדויקת לטוקן (بالمرآة/مرآة
        // فيروز/مرايا فيروز); مرآتي/كمرآة/مرأة
        // אינם כאן.
        if (mirrorsArabicHit(clean, true)
                || mirrorsArabicHit(clean, false)) {
            return true;
        }
        // לטינית בטוקן שלם בלבד: mirrored/
        // mirrorless אינם mirror, ו־in the
        // mirror הוסר למעלה כצירוף־שיר.
        if (hatLatinHit(clean, "mirrors",
                "mirror")) {
            return true;
        }
        // עברית כולל תחיליות מחוברות וסמיכות
        // (במראות/המראות/מראת קיר); במראה לבדו
        // הוסר למעלה כצירוף־שיר.
        return candlestickHebrewFormHit(clean,
                "מראות")
                || candlestickHebrewFormHit(clean,
                    "מראה")
                || candlestickHebrewFormHit(clean,
                    "מראת");
    }

    private static boolean mirrorsFakeFormHit(
            String query, String base) {
        if (query == null) return false;
        java.util.Set<String> toks =
                new java.util.HashSet<>(java.util.Arrays
                        .asList(Logic.normalizeArabicKey(
                                query).split("\\s+")));
        for (String pre : new String[]{"وبه",
                "وله", "وب", "ول", "وه", "به", "له",
                "شه", "ب", "ه", "ل", "و", "مه", "م",
                "ش", ""}) {
            if (toks.contains(pre + base)) return true;
        }
        return false;
    }

    private static boolean mirrorsFakeHit(String query) {
        if (query == null) return false;
        // הצורה שהמרת־השאילתה הישנה יצרה
        // (mirror חיפש ميررور, mirrors חיפשו
        // ميررورس, wall mirror חיפש والل
        // ميررور, מראות חיפשו مراوت, המראות
        // همراوت, במראות بمراوت, המראה همراه,
        // מראת קיר مرات قير) כש־Net מקבל רק
        // שאילתה מומרת (הצעות): מזוהה כבקשה, לא
        // מוצגת כערבית. צירוף־שיר מומר הוסר
        // למעלה ואינו בקשה. טוקן שלם בלבד.
        String clean = mirrorsStripSong(query);
        java.util.Set<String> toks =
                new java.util.HashSet<>(java.util.Arrays
                        .asList(Logic.normalizeArabicKey(
                                clean).split("\\s+")));
        for (String fake : new String[]{
                "ميررورس", "ميررور"}) {
            if (toks.contains(fake)) return true;
        }
        if (locksPhraseHit(clean,
                new String[]{"مرات قير"})) {
            return true;
        }
        // مراه חשופה היא כתיב־מראה אמיתי (בבסיס
        // למעלה), לא מזויפת: مرأة מנורמלת לאותה
        // צורה ואסור שתיתפס כאן. רק תחילית עברית
        // מומרת (המראה همراه/למראה لمراه) מזויפת.
        return mirrorsFakeFormHit(clean, "مراوت")
                || toks.contains("همراه")
                || toks.contains("لمراه")
                || toks.contains("شمراه");
    }

    /** כותרת מראות (קרדיט־עיצוב או
        צירוף־שיר לבדם אינם כותרת כזו). */
    static boolean mirrorsTitleHit(String title) {
        return mirrorsBaseHit(
                mirrorsStripCredit(title));
    }

    /** בקשת מראות מפורשת בכל כתב, כולל
        צורת صورة X וקרדיט־עיצוב וצורה מזויפת
        מהמרה ישנה; مرآة القلب/في المرآة/in the
        mirror/מראת הלב/במראה לבדם אינם בקשה. */
    static boolean mirrorsExplicitQuery(String query) {
        if (query == null) return false;
        return mirrorsBaseHit(query)
                || mirrorsFakeHit(query);
    }

    /** שאילתה גולמית שהיא רק צירוף־שיר (مرآة
        القلب/in the mirror/מראת הלב/במראה):
        ההמרה שלה אינה בקשת מראה מסחרית ולא
        מצילה כותרת. */
    private static boolean mirrorsSongOnlyQuery(
            String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return false;
        }
        String stripped = mirrorsStripSong(raw);
        if (mirrorsExplicitQuery(stripped)) {
            return false;
        }
        return !stripped.equalsIgnoreCase(
                raw.trim().replaceAll("\\s+", " "));
    }

    static boolean mirrorsNoiseHit(String title,
                                   String query) {
        return mirrorsTitleHit(title)
                && !(mirrorsExplicitQuery(query)
                    && !mirrorsSongOnlyQuery(query));
    }

    /** כל צורות המשפחה בכל כתב לצורה קנונית
        אחת (مرآة), כדי שכותרת בכתב אחר תתאים
        לבקשה מפורשת בין־כתבית ובין יחיד לרבים,
        וצורה מזויפת הופכת לערבית אמיתית. טוקן/
        צירוף שלם בלבד, כדי ש־مرآتي/mirrored/
        in the mirror לא ייפגעו (צירוף־השיר מוסר
        לפני כן ב־sanitize), ו־مرأة לא הופכת
        למראה. */
    private static String mirrorsCanonicalForms(
            String text) {
        String out = text == null ? "" : text;
        out = locksPhrasesToCanonical(out,
                MIRRORS_WALL_PLUR, "مرآة");
        out = locksPhrasesToCanonical(out,
                MIRRORS_WALL_SING, "مرآة");
        for (String form : new String[]{
                "mirrors", "mirror"}) {
            out = bagsReplaceToken(out, form, "مرآة");
        }
        for (String base : new String[]{"מראות",
                "מראה", "מראת"}) {
            for (String pre : new String[]{"ובה",
                    "ולה", "וב", "ול", "וה", "בה", "לה",
                    "שה", "ב", "ל", "ה", "ו", "מה", "מ",
                    "ש", ""}) {
                out = bagsReplaceToken(out, pre + base,
                        "مرآة");
            }
        }
        for (String base : new String[]{"مرايا",
                "مرآة", "مرآه", "مراه", "مراة"}) {
            for (String pre : new String[]{"وال",
                    "بال", "لل", "ول", "وب", "وبال",
                    "ولل", "فال", "ال", "و", "ب", "ل",
                    "ف", ""}) {
                out = bagsReplaceToken(out, pre + base,
                        "مرآة");
            }
        }
        for (String fake : new String[]{
                "ميررورس", "ميررور"}) {
            out = bagsReplaceToken(out, fake, "مرآة");
        }
        for (String base : new String[]{"مراوت",
                "مراه"}) {
            for (String pre : new String[]{"وبه",
                    "وله", "وب", "ول", "وه", "به", "له",
                    "شه", "ب", "ه", "ل", "و", "مه", "م",
                    "ش", ""}) {
                out = bagsReplaceToken(out, pre + base,
                        "مرآة");
            }
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** שאילתה לבדיקות Logic: צירוף תמונת־/
        עיצוב־מראות הופך לבקשת המשפחה בלבד,
        כדי שלא יציל כותרת תמונות־בלבד/עיצוב־
        בלבד; צירוף־שיר מוסר כדי שלא יהפוך
        לבקשה מסחרית. */
    static String mirrorsSanitizeQuery(String query) {
        String out = query == null ? "" : query;
        out = mirrorsStripSong(out);
        out = mirrorsStripPhoto(out);
        for (String[] p : MIRRORS_CREDIT) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        return mirrorsCanonicalForms(out);
    }

    /** כוונת חיפוש בערבית אמיתית, בלי תעתיק
        מזויף, לכל צורה בנפרד: mirror/מראה→
        مرآة, mirrors/מראות→مرايا, wall
        mirror/מראת קיר→مرآة حائط, wall
        mirrors/מראות קיר→مرايا حائط, mirror
        photo/תמונת מראה→صورة مرآة, mirror
        design/עיצוב מראה→تصميم المرآة; יחיד
        ורבים יחד שומרים את כולם. שם הזמר
        מההמרה הקיימת נשמר; רק צורת המראה
        מוחלפת, וצורת صورة/تصميم של משפחה
        אחרת לא נמחקת. צירוף־שיר לבדו אינו
        כוונת מראות. */
    static String mirrorsQueryToArabic(String rawQuery,
                                       String arabicQuery) {
        String ar = arabicQuery == null ? "" : arabicQuery;
        String raw = rawQuery == null ? "" : rawQuery;
        if (mirrorsSongOnlyQuery(raw)) {
            if (raw.contains("مرآة")
                    || raw.contains("مرايا")
                    || raw.contains("مراه")
                    || mirrorsSongPhraseHit(ar)) {
                return ar;
            }
            String out = ar;
            for (String form : new String[]{
                    "ميررورس", "ميررور",
                    "مراوت", "مراه"}) {
                out = bagsReplaceToken(out, form, " ");
            }
            return out.replaceAll("\\s+", " ").trim();
        }
        if (!mirrorsExplicitQuery(raw)
                && !mirrorsExplicitQuery(ar)) {
            return ar;
        }
        String all = mirrorsStripSong(raw + " " + ar);
        String low = all.toLowerCase();
        boolean design = false;
        for (String[] p : MIRRORS_CREDIT) {
            if (low.contains(p[0].toLowerCase())
                    || all.contains(p[0])) {
                design = true; break;
            }
        }
        boolean photo = false;
        if (!design) {
            for (String[] p : MIRRORS_PHOTO) {
                if (low.contains(p[0].toLowerCase())
                        || all.contains(p[0])) {
                    photo = true; break;
                }
            }
        }
        // בלי תת־צורת הקיר, כדי ש־مرآة حائط לא
        // יוסיף גם مرآة וגם مرآة حائط
        String det = all;
        boolean wallSing = locksPhraseHit(det,
                MIRRORS_WALL_SING);
        boolean wallPlur = locksPhraseHit(det,
                MIRRORS_WALL_PLUR);
        String noSub = locksStripPhrases(
                locksStripPhrases(det,
                    MIRRORS_WALL_PLUR),
                    MIRRORS_WALL_SING);
        boolean sing = hatLatinHit(noSub, "mirror")
                || mirrorsArabicHit(noSub, false)
                || candlestickHebrewFormHit(noSub,
                    "מראה")
                || candlestickHebrewFormHit(noSub,
                    "מראת")
                || mirrorsFakeFormHit(noSub, "ميررور")
                || noSub.contains("همراه")
                || noSub.contains("لمراه");
        boolean plur = hatLatinHit(noSub, "mirrors")
                || mirrorsArabicHit(noSub, true)
                || candlestickHebrewFormHit(noSub,
                    "מראות")
                || mirrorsFakeFormHit(noSub,
                    "ميررورس")
                || mirrorsFakeFormHit(noSub,
                    "مراوت");
        StringBuilder phrase = new StringBuilder();
        if (sing) {
            if (phrase.length() > 0) phrase.append(' ');
            phrase.append(design ? "تصميم المرآة"
                    : photo ? "صورة مرآة" : "مرآة");
        }
        if (plur) {
            if (phrase.length() > 0) phrase.append(' ');
            phrase.append(design
                    ? "تصميم المرايا"
                    : photo ? "صورة مرايا"
                    : "مرايا");
        }
        if (wallSing) {
            if (phrase.length() > 0) phrase.append(' ');
            phrase.append(design
                    ? "تصميم مرآة الحائط"
                    : photo ? "صورة مرآة حائط"
                    : "مرآة حائط");
        }
        if (wallPlur) {
            if (phrase.length() > 0) phrase.append(' ');
            phrase.append(design
                    ? "تصميم مرايا الحائط"
                    : photo ? "صورة مرايا حائط"
                    : "مرايا حائط");
        }
        if (phrase.length() == 0) {
            phrase.append("مرآة");
        }
        String core = mirrorsSanitizeQuery(ar);
        StringBuilder kept = new StringBuilder();
        String[] toks = core.split("\\s+");
        for (int i = 0; i < toks.length; i++) {
            String tok = toks[i];
            if (tok.isEmpty() || tok.equals("مرآة")) {
                continue;
            }
            boolean marker = tok.equals("صورة")
                    || tok.equals("صور")
                    || tok.equals("تصميم")
                    || tok.equalsIgnoreCase("photo")
                    || tok.equalsIgnoreCase("photos")
                    || tok.equalsIgnoreCase("picture")
                    || tok.equalsIgnoreCase("pictures")
                    || tok.equalsIgnoreCase("design")
                    || tok.equals("תמונת")
                    || tok.equals("תמונות")
                    || tok.equals("עיצוב");
            if (marker && (photo || design)) {
                boolean prevOurs = i > 0
                        && toks[i - 1].equals("مرآة");
                boolean nextOurs = i + 1 < toks.length
                        && toks[i + 1].equals("مرآة");
                if (prevOurs || nextOurs) continue;
            }
            if (kept.toString().endsWith(" " + tok)
                    || kept.toString().equals(tok)) {
                continue;
            }
            if (kept.length() > 0) kept.append(' ');
            kept.append(tok);
        }
        return (kept + " " + phrase).trim()
                .replaceAll("\\s+", " ");
    }

    private static String mirrorsCleanTitle(
            String title) {
        return mirrorsStripSong(
                mirrorsStripPhoto(
                    mirrorsStripCredit(title)));
    }

    /** שער תוצאות אחיד לכל המשפחות כולל
        מראות (חיפוש בלבד). */
    static java.util.List<Song> mirrorsArabicOnly(
            java.util.List<Song> in, String arabicQuery,
            String rawQuery) {
        return familyArabicOnly(in, arabicQuery,
                rawQuery);
    }

    static int mirrorsAwareScore(Song s,
            String arabicQuery, String rawQuery) {
        return familyAwareScore(s, arabicQuery,
                rawQuery);
    }

    /** הצעות אחידות לכל המשפחות כולל מראות
        (חיפוש בלבד). */
    static java.util.List<String>
            mirrorsCleanSuggestions(
            java.util.List<String> raw, String query) {
        return familyCleanSuggestions(raw, query);
    }

    static boolean mirrorsPlaylistNoise(String title,
                                        String query) {
        return familyPlaylistNoise(title, query);
    }

    static boolean mirrorsPlaylistBelongs(String title,
            String uploader, String artistAr,
            String artistHe, boolean explicitMirrors) {
        return familyPlaylistBelongs(title, uploader,
                artistAr, artistHe, false, false, false,
                false, false, false, false, false, false,
                false, false, false, false, false, false,
                false, false, false, false, false, false,
                false, false, false, false, false, false,
                false,
                explicitMirrors, false, false, false);
    }


    // וילונות על שם הזמר — ستارة/الستارة/ستائر/
    // الستائر/ستارة نافذة/صورة ستارة, curtain/
    // curtains/window curtain/curtain photo,
    // פיירוז וילון/וילונות/הוילון/הוילונות/
    // בוילונות/וילון חלון/תמונת וילון כולל
    // תחיליות מחוברות וסמיכות (ستارة فيروز/
    // וילונות פיירוז/הוילונות/בוילונות) —
    // משפחה נפרדת (curtains) מכל 28 המשפחות
    // הקודמות עד מראות: בקשה לוילון לא מצילה
    // מראה/חלון/דלת/מנעול/מפתח/פנס/מנורה/
    // נרות/פמוטים/מגנטים/איפור/מטרייה/תכשיטים
    // וכו' ולהפך, ובקשה לשתי משפחות שומרת את
    // שתיהן. תת־צורת החלון היא צירוף אחד של
    // וילונות (window curtain/וילון חלון/ستارة
    // نافذة), לא בקשת חלונות ולא מצילה חלון
    // חשוף; וילון וחלון במילים נפרדות בסדר
    // ההפוך (curtain window/חלון וילון/شباك
    // ستارة) הן בקשה לשתי המשפחות. אחיד
    // בשער/הצעות/אלבומים/דף־זמר בכל כתב דרך
    // פונקציות family למטה, בקשה מפורשת בכל
    // כתב נשמרת בין־כתבית ובין יחיד לרבים,
    // כוונות בלי ערבית מזויפת לכל צורה בנפרד
    // (curtain/וילון→ستارة, curtains/וילונות→
    // ستائر, window curtain/וילון חלון→ستارة
    // نافذة, window curtains/וילונות חלון→
    // ستائر نافذة, curtain photo/תמונת וילון→
    // صورة ستارة, curtain design/עיצוב וילון→
    // تصميم الستارة), קרדיט־עיצוב בשיר אמיתי
    // עובר. מילה־בשיר/צירוף לגיטימי: ستارة
    // الليل/خلف الستارة, behind the curtain,
    // וילון הלילה/מאחורי הוילון אינם וילון
    // מסחרי ואינם בקשת וילונות. ستارة/curtain/
    // וילון חשופים מחוץ לצירופים המוכרים הם
    // הצורה המסחרית. אינן גרסה קצרה, גם וילון
    // קצר/ستارة قصيرة/short curtain כמוצר.
    // גבולות כנים: ستارتي/ستارتها (שייכות)
    // ו־كستارة (דימוי) אינם כאן — הבדיקה
    // הערבית מדויקת לטוקן (ستائر מנורמלת
    // ستاير); برادي בדיאלקט אינה כאן.
    // curtained/curtainless אינם curtain;
    // كورتاين/كورتاينس/ويلون/ويلونوت המזויפות
    // מהמרה ישנה מזוהות כבקשה במסלול
    // ההצעות־המומרות בלבד ולא מוצגות כערבית,
    // ו־behind the curtain המומר (كواليس
    // كورتاين) ומאחורי הוילון המומר (ماحوري
    // هويلون) אינם מצילים וילון מסחרי.
    private static final String[][] CURTAINS_CREDIT = {
        {"تصميم ستائر النافذة", "ستائر النافذة"},
        {"تصميم ستائر النوافذ", "ستائر النوافذ"},
        {"تصميم ستائر نافذة", "ستائر نافذة"},
        {"تصميم الستائر", "الستائر"},
        {"تصميم ستائر", "ستائر"},
        {"تصميم ستارة النافذة", "ستارة النافذة"},
        {"تصميم ستارة النوافذ", "ستارة النوافذ"},
        {"تصميم ستارة نافذة", "ستارة نافذة"},
        {"تصميم الستارة", "الستارة"},
        {"تصميم ستارة", "ستارة"},
        {"window curtains design", "window curtains"},
        {"window curtain design", "window curtain"},
        {"curtains design", "curtains"},
        {"curtain design", "curtain"},
        {"עיצוב וילונות החלון", "וילונות החלון"},
        {"עיצוב וילונות חלון", "וילונות חלון"},
        {"עיצוב הוילונות", "הוילונות"},
        {"עיצוב וילונות", "וילונות"},
        {"עיצוב וילון החלון", "וילון החלון"},
        {"עיצוב וילון חלון", "וילון חלון"},
        {"עיצוב הוילון", "הוילון"},
        {"עיצוב וילון", "וילון"}};
    private static final String[][] CURTAINS_PHOTO = {
        {"صورة ستائر النافذة", "ستائر النافذة"},
        {"صور ستائر النافذة", "ستائر النافذة"},
        {"صورة ستائر النوافذ", "ستائر النوافذ"},
        {"صور ستائر النوافذ", "ستائر النوافذ"},
        {"صورة ستائر نافذة", "ستائر نافذة"},
        {"صور ستائر نافذة", "ستائر نافذة"},
        {"صورة الستائر", "الستائر"},
        {"صور الستائر", "الستائر"},
        {"صورة ستائر", "ستائر"},
        {"صور ستائر", "ستائر"},
        {"صورة ستارة النافذة", "ستارة النافذة"},
        {"صور ستارة النافذة", "ستارة النافذة"},
        {"صورة ستارة النوافذ", "ستارة النوافذ"},
        {"صور ستارة النوافذ", "ستارة النوافذ"},
        {"صورة ستارة نافذة", "ستارة نافذة"},
        {"صور ستارة نافذة", "ستارة نافذة"},
        {"صورة الستارة", "الستارة"},
        {"صور الستارة", "الستارة"},
        {"صورة ستارة", "ستارة"},
        {"صور ستارة", "ستارة"},
        {"window curtains photos", "window curtains"},
        {"window curtains photo", "window curtains"},
        {"window curtains pictures", "window curtains"},
        {"window curtains picture", "window curtains"},
        {"window curtain photos", "window curtain"},
        {"window curtain photo", "window curtain"},
        {"window curtain pictures", "window curtain"},
        {"window curtain picture", "window curtain"},
        {"curtains photos", "curtains"},
        {"curtains photo", "curtains"},
        {"curtains pictures", "curtains"},
        {"curtains picture", "curtains"},
        {"curtain photos", "curtain"},
        {"curtain photo", "curtain"},
        {"curtain pictures", "curtain"},
        {"curtain picture", "curtain"},
        {"תמונות וילונות החלון", "וילונות החלון"},
        {"תמונת וילונות החלון", "וילונות החלון"},
        {"תמונות וילונות חלון", "וילונות חלון"},
        {"תמונת וילונות חלון", "וילונות חלון"},
        {"תמונות הוילונות", "הוילונות"},
        {"תמונת הוילונות", "הוילונות"},
        {"תמונות וילונות", "וילונות"},
        {"תמונת וילונות", "וילונות"},
        {"תמונות וילון החלון", "וילון החלון"},
        {"תמונת וילון החלון", "וילון החלון"},
        {"תמונות וילון חלון", "וילון חלון"},
        {"תמונת וילון חלון", "וילון חלון"},
        {"תמונות הוילון", "הוילון"},
        {"תמונת הוילון", "הוילון"},
        {"תמונות וילון", "וילון"},
        {"תמונת וילון", "וילון"}};
    // צירוף־שיר/לגיטימי, לא וילון מסחרי, וצורותיו
    // המומרות (كواليس كورتاين/ماحوري هويلون/
    // ويلون ليلة) בשאילתה מומרת בלבד.
    private static final String[] CURTAINS_SONG = {
        "ستائر الليل", "ستارة الليل",
        "خلف الستائر", "خلف الستارة",
        "وراء الستائر", "وراء الستارة",
        "أغنية الستارة", "أغنية ستارة",
        "curtains song", "curtain song",
        "behind the curtains", "behind the curtain",
        "behind curtains", "behind curtain",
        "curtain of the night", "curtain of night",
        "וילונות הלילה", "וילון הלילה",
        "מאחורי הוילונות", "מאחורי הוילון",
        "מאחורי וילונות", "מאחורי וילון",
        "كواليس كورتاينس", "كواليس كورتاين",
        "ماحوري هويلونوت", "ماحوري هويلون",
        "ويلونوت ليلة", "ويلون ليلة"};
    // תת־צורת חלון כצירוף אחד בכל כתב, כולל צורה
    // מזויפת מהמרה ישנה (window curtain חיפש
    // شباك كورتاين, וילון חלון חיפש ويلون شباك):
    // window curtain/וילון חלון הוא ستارة
    // نافذة, לא חלון חשוף נוסף בכוונה ולא
    // בקשת חלונות.
    private static final String[]
            CURTAINS_WINDOW_SING = {
        "ستارة النافذة", "ستارة نافذة",
        "ستارة النوافذ",
        "window curtain",
        "וילון החלון", "וילון חלון",
        "וילון חלונות",
        "شباك كورتاين", "ويلون شباك"};
    private static final String[]
            CURTAINS_WINDOW_PLUR = {
        "ستائر النافذة", "ستائر نافذة",
        "ستائر النوافذ",
        "window curtains",
        "וילונות החלון", "וילונות חלון",
        "וילונות חלונות",
        "شباك كورتاينس", "ويلونوت شباك"};

    /** בלי תת־צורת החלון של וילונות, כדי
        שמשפחת חלונות לא תיתפס על window
        curtain/וילון חלון/ستارة نافذة ולא
        תציל/תידחה עליהם; curtain window
        בסדר ההפוך נשאר שתי משפחות. */
    static String curtainsStripWindowSubform(
            String text) {
        String out = text == null ? "" : text;
        for (String p : CURTAINS_WINDOW_PLUR) {
            out = bagsReplacePhrase(out, p, " ستائر ");
        }
        for (String p : CURTAINS_WINDOW_SING) {
            out = bagsReplacePhrase(out, p, " ستارة ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** כותרת בלי קרדיט־עיצוב־וילונות: הקרדיט
        אינו רעש, אבל רעש אחר באותה כותרת
        נשאר. */
    static String curtainsStripCredit(String title) {
        String out = title == null ? "" : title;
        for (String[] p : CURTAINS_CREDIT) {
            out = bagsReplacePhrase(out, p[0], " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** صورة ستارة/curtain photo/תמונת וילון
        כצירוף אחד: מילה־תמונה צמודה אינה בקשת
        תמונות־בלבד. */
    static String curtainsStripPhoto(String title) {
        String out = title == null ? "" : title;
        for (String[] p : CURTAINS_PHOTO) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** בלי צירוף־השיר: ستارة الليل/خلف
        الستارة/behind the curtain/וילון
        הלילה/מאחורי הוילון לבדם אינם וילון
        מסחרי ואינם בקשת וילונות. */
    static String curtainsStripSong(String title) {
        String out = title == null ? "" : title;
        for (String p : CURTAINS_SONG) {
            out = bagsReplacePhrase(out, p, " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    static boolean curtainsSongPhraseHit(String title) {
        if (title == null) return false;
        return !curtainsStripSong(title)
                .equalsIgnoreCase(title.trim()
                    .replaceAll("\\s+", " "));
    }

    private static boolean curtainsBaseHit(String text) {
        if (text == null || text.trim().isEmpty()) {
            return false;
        }
        String clean = curtainsStripSong(text);
        // ערבית מדויקת לטוקן (بالستارة/ستارة
        // فيروز/ستائر فيروز); ستارتي/كستارة
        // אינם כאן. ستائر מנורמלת ל־ستاير
        // במפתח הערבי, ستارة ל־ستاره.
        if (candlestickArabicBaseHit(clean,
                "ستاير", "ستاره")) {
            return true;
        }
        // לטינית בטוקן שלם בלבד: curtained/
        // curtainless אינם curtain, ו־behind
        // the curtain הוסר למעלה כצירוף־שיר.
        if (hatLatinHit(clean, "curtains",
                "curtain")) {
            return true;
        }
        // עברית כולל תחיליות מחוברות וסמיכות
        // (בוילונות/הוילונות/וילון חלון); וילון
        // מנורמל ל־וילונ במפתח העברי.
        return candlestickHebrewFormHit(clean,
                "וילונות")
                || candlestickHebrewFormHit(clean,
                    "וילונ");
    }

    private static boolean curtainsFakeFormHit(
            String query, String base) {
        if (query == null) return false;
        java.util.Set<String> toks =
                new java.util.HashSet<>(java.util.Arrays
                        .asList(Logic.normalizeArabicKey(
                                query).split("\\s+")));
        for (String pre : new String[]{"وبه",
                "وله", "وب", "ول", "وه", "به", "له",
                "شه", "ب", "ه", "ل", "و", "مه", "م",
                "ش", ""}) {
            if (toks.contains(pre + base)) return true;
        }
        return false;
    }

    private static boolean curtainsFakeHit(String query) {
        if (query == null) return false;
        // הצורה שהמרת־השאילתה הישנה יצרה
        // (curtain חיפש كورتاين, curtains חיפשו
        // كورتاينس, window curtain חיפש شباك
        // كورتاين, וילון חיפש ويلون, וילונות
        // חיפשו ويلونوت, הוילון هويلون,
        // בוילונות بويلونوت, וילון חלון חיפש
        // ويلون شباك) כש־Net מקבל רק שאילתה
        // מומרת (הצעות): מזוהה כבקשה, לא מוצגת
        // כערבית. צירוף־שיר מומר הוסר למעלה
        // ואינו בקשה. טוקן שלם בלבד.
        String clean = curtainsStripSong(query);
        java.util.Set<String> toks =
                new java.util.HashSet<>(java.util.Arrays
                        .asList(Logic.normalizeArabicKey(
                                clean).split("\\s+")));
        for (String fake : new String[]{
                "كورتاينس", "كورتاين"}) {
            if (toks.contains(fake)) return true;
        }
        return curtainsFakeFormHit(clean, "ويلونوت")
                || curtainsFakeFormHit(clean, "ويلون");
    }

    /** כותרת וילונות (קרדיט־עיצוב או
        צירוף־שיר לבדם אינם כותרת כזו). */
    static boolean curtainsTitleHit(String title) {
        return curtainsBaseHit(
                curtainsStripCredit(title));
    }

    /** בקשת וילונות מפורשת בכל כתב, כולל
        צורת صورة X וקרדיט־עיצוב וצורה מזויפת
        מהמרה ישנה; ستارة الليل/خلف الستارة/
        behind the curtain/וילון הלילה/מאחורי
        הוילון לבדם אינם בקשה. */
    static boolean curtainsExplicitQuery(String query) {
        if (query == null) return false;
        return curtainsBaseHit(query)
                || curtainsFakeHit(query);
    }

    /** שאילתה גולמית שהיא רק צירוף־שיר
        (ستارة الليل/behind the curtain/וילון
        הלילה/מאחורי הוילון): ההמרה שלה אינה
        בקשת וילון מסחרי ולא מצילה כותרת. */
    private static boolean curtainsSongOnlyQuery(
            String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return false;
        }
        String stripped = curtainsStripSong(raw);
        if (curtainsExplicitQuery(stripped)) {
            return false;
        }
        return !stripped.equalsIgnoreCase(
                raw.trim().replaceAll("\\s+", " "));
    }

    static boolean curtainsNoiseHit(String title,
                                   String query) {
        return curtainsTitleHit(title)
                && !(curtainsExplicitQuery(query)
                    && !curtainsSongOnlyQuery(query));
    }

    /** כל צורות המשפחה בכל כתב לצורה קנונית
        אחת (ستارة), כדי שכותרת בכתב אחר תתאים
        לבקשה מפורשת בין־כתבית ובין יחיד לרבים,
        וצורה מזויפת הופכת לערבית אמיתית. טוקן/
        צירוף שלם בלבד, כדי ש־ستارتي/curtained/
        behind the curtain לא ייפגעו (צירוף־
        השיר מוסר לפני כן ב־sanitize). תת־צורת
        החלון הופכת ל־ستارة אחת, כדי ש־window
        curtain לא יישאר גם חלון. */
    private static String curtainsCanonicalForms(
            String text) {
        String out = text == null ? "" : text;
        out = locksPhrasesToCanonical(out,
                CURTAINS_WINDOW_PLUR, "ستارة");
        out = locksPhrasesToCanonical(out,
                CURTAINS_WINDOW_SING, "ستارة");
        for (String form : new String[]{
                "curtains", "curtain"}) {
            out = bagsReplaceToken(out, form, "ستارة");
        }
        for (String base : new String[]{"וילונות",
                "וילון"}) {
            for (String pre : new String[]{"ובה",
                    "ולה", "וב", "ול", "וה", "בה", "לה",
                    "שה", "ב", "ל", "ה", "ו", "מה", "מ",
                    "ש", ""}) {
                out = bagsReplaceToken(out, pre + base,
                        "ستارة");
            }
        }
        for (String base : new String[]{"ستائر",
                "ستارة", "ستاره"}) {
            for (String pre : new String[]{"وال",
                    "بال", "لل", "ول", "وب", "وبال",
                    "ولل", "فال", "ال", "و", "ب", "ل",
                    "ف", ""}) {
                out = bagsReplaceToken(out, pre + base,
                        "ستارة");
            }
        }
        for (String fake : new String[]{
                "كورتاينس", "كورتاين"}) {
            out = bagsReplaceToken(out, fake, "ستارة");
        }
        for (String base : new String[]{"ويلونوت",
                "ويلون"}) {
            for (String pre : new String[]{"وبه",
                    "وله", "وب", "ول", "وه", "به", "له",
                    "شه", "ب", "ه", "ل", "و", "مه", "م",
                    "ش", ""}) {
                out = bagsReplaceToken(out, pre + base,
                        "ستارة");
            }
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** שאילתה לבדיקות Logic: צירוף תמונת־/
        עיצוב־וילונות הופך לבקשת המשפחה בלבד,
        כדי שלא יציל כותרת תמונות־בלבד/עיצוב־
        בלבד; צירוף־שיר מוסר כדי שלא יהפוך
        לבקשה מסחרית. */
    static String curtainsSanitizeQuery(String query) {
        String out = query == null ? "" : query;
        out = curtainsStripSong(out);
        out = curtainsStripPhoto(out);
        for (String[] p : CURTAINS_CREDIT) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        return curtainsCanonicalForms(out);
    }

    /** כוונת חיפוש בערבית אמיתית, בלי תעתיק
        מזויף, לכל צורה בנפרד: curtain/וילון→
        ستارة, curtains/וילונות→ستائر, window
        curtain/וילון חלון→ستارة نافذة, window
        curtains/וילונות חלון→ستائر نافذة,
        curtain photo/תמונת וילון→صورة ستارة,
        curtain design/עיצוב וילון→تصميم
        الستارة; יחיד ורבים יחד שומרים את
        כולם. שם הזמר מההמרה הקיימת נשמר; רק
        צורת הוילון מוחלפת, וצורת صورة/تصميم
        של משפחה אחרת לא נמחקת. צירוף־שיר
        לבדו אינו כוונת וילונות. */
    static String curtainsQueryToArabic(String rawQuery,
                                       String arabicQuery) {
        String ar = arabicQuery == null ? "" : arabicQuery;
        String raw = rawQuery == null ? "" : rawQuery;
        if (curtainsSongOnlyQuery(raw)) {
            if (raw.contains("ستارة")
                    || raw.contains("ستائر")
                    || curtainsSongPhraseHit(ar)) {
                return ar;
            }
            String out = ar;
            for (String form : new String[]{
                    "كورتاينس", "كورتاين"}) {
                out = bagsReplaceToken(out, form, " ");
            }
            for (String base : new String[]{"ويلونوت",
                    "ويلون"}) {
                for (String pre : new String[]{"وبه",
                        "وله", "وب", "ول", "وه", "به",
                        "له", "شه", "ب", "ه", "ل", "و",
                        "مه", "م", "ش", ""}) {
                    out = bagsReplaceToken(out,
                            pre + base, " ");
                }
            }
            return out.replaceAll("\\s+", " ").trim();
        }
        if (!curtainsExplicitQuery(raw)
                && !curtainsExplicitQuery(ar)) {
            return ar;
        }
        String all = curtainsStripSong(raw + " " + ar);
        String low = all.toLowerCase();
        boolean design = false;
        for (String[] p : CURTAINS_CREDIT) {
            if (low.contains(p[0].toLowerCase())
                    || all.contains(p[0])) {
                design = true; break;
            }
        }
        boolean photo = false;
        if (!design) {
            for (String[] p : CURTAINS_PHOTO) {
                if (low.contains(p[0].toLowerCase())
                        || all.contains(p[0])) {
                    photo = true; break;
                }
            }
        }
        // בלי תת־צורת החלון, כדי ש־ستارة نافذة
        // לא יוסיף גם ستارة וגם ستارة نافذة
        String det = all;
        boolean winSing = locksPhraseHit(det,
                CURTAINS_WINDOW_SING);
        boolean winPlur = locksPhraseHit(det,
                CURTAINS_WINDOW_PLUR);
        String noSub = locksStripPhrases(
                locksStripPhrases(det,
                    CURTAINS_WINDOW_PLUR),
                    CURTAINS_WINDOW_SING);
        boolean sing = hatLatinHit(noSub, "curtain")
                || candlestickArabicBaseHit(noSub,
                    "ستاره")
                || candlestickHebrewFormHit(noSub,
                    "וילונ")
                || curtainsFakeFormHit(noSub, "كورتاين")
                || curtainsFakeFormHit(noSub, "ويلون");
        boolean plur = hatLatinHit(noSub, "curtains")
                || candlestickArabicBaseHit(noSub,
                    "ستاير")
                || candlestickHebrewFormHit(noSub,
                    "וילונות")
                || curtainsFakeFormHit(noSub,
                    "كورتاينس")
                || curtainsFakeFormHit(noSub,
                    "ويلونوت");
        StringBuilder phrase = new StringBuilder();
        if (sing) {
            if (phrase.length() > 0) phrase.append(' ');
            phrase.append(design ? "تصميم الستارة"
                    : photo ? "صورة ستارة" : "ستارة");
        }
        if (plur) {
            if (phrase.length() > 0) phrase.append(' ');
            phrase.append(design
                    ? "تصميم الستائر"
                    : photo ? "صورة ستائر"
                    : "ستائر");
        }
        if (winSing) {
            if (phrase.length() > 0) phrase.append(' ');
            phrase.append(design
                    ? "تصميم ستارة النافذة"
                    : photo ? "صورة ستارة نافذة"
                    : "ستارة نافذة");
        }
        if (winPlur) {
            if (phrase.length() > 0) phrase.append(' ');
            phrase.append(design
                    ? "تصميم ستائر النافذة"
                    : photo ? "صورة ستائر نافذة"
                    : "ستائر نافذة");
        }
        if (phrase.length() == 0) {
            phrase.append("ستارة");
        }
        String core = curtainsSanitizeQuery(ar);
        StringBuilder kept = new StringBuilder();
        String[] toks = core.split("\\s+");
        for (int i = 0; i < toks.length; i++) {
            String tok = toks[i];
            if (tok.isEmpty() || tok.equals("ستارة")) {
                continue;
            }
            boolean marker = tok.equals("صورة")
                    || tok.equals("صور")
                    || tok.equals("تصميم")
                    || tok.equalsIgnoreCase("photo")
                    || tok.equalsIgnoreCase("photos")
                    || tok.equalsIgnoreCase("picture")
                    || tok.equalsIgnoreCase("pictures")
                    || tok.equalsIgnoreCase("design")
                    || tok.equals("תמונת")
                    || tok.equals("תמונות")
                    || tok.equals("עיצוב");
            if (marker && (photo || design)) {
                boolean prevOurs = i > 0
                        && toks[i - 1].equals("ستارة");
                boolean nextOurs = i + 1 < toks.length
                        && toks[i + 1].equals("ستارة");
                if (prevOurs || nextOurs) continue;
            }
            if (kept.toString().endsWith(" " + tok)
                    || kept.toString().equals(tok)) {
                continue;
            }
            if (kept.length() > 0) kept.append(' ');
            kept.append(tok);
        }
        return (kept + " " + phrase).trim()
                .replaceAll("\\s+", " ");
    }

    private static String curtainsCleanTitle(
            String title) {
        return curtainsStripSong(
                curtainsStripPhoto(
                    curtainsStripCredit(title)));
    }

    /** שער תוצאות אחיד לכל המשפחות כולל
        וילונות (חיפוש בלבד). */
    static java.util.List<Song> curtainsArabicOnly(
            java.util.List<Song> in, String arabicQuery,
            String rawQuery) {
        return familyArabicOnly(in, arabicQuery,
                rawQuery);
    }

    static int curtainsAwareScore(Song s,
            String arabicQuery, String rawQuery) {
        return familyAwareScore(s, arabicQuery,
                rawQuery);
    }

    /** הצעות אחידות לכל המשפחות כולל וילונות
        (חיפוש בלבד). */
    static java.util.List<String>
            curtainsCleanSuggestions(
            java.util.List<String> raw, String query) {
        return familyCleanSuggestions(raw, query);
    }

    static boolean curtainsPlaylistNoise(String title,
                                        String query) {
        return familyPlaylistNoise(title, query);
    }

    static boolean curtainsPlaylistBelongs(String title,
            String uploader, String artistAr,
            String artistHe, boolean explicitCurtains) {
        return familyPlaylistBelongs(title, uploader,
                artistAr, artistHe, false, false, false,
                false, false, false, false, false, false,
                false, false, false, false, false, false,
                false, false, false, false, false, false,
                false, false, false, false, false, false,
                false, false,
                explicitCurtains, false, false);
    }

    // ספות על שם הזמר — كنبة/الكنبة/كنب/الكنب/
    // كنبات/الكنبات/صورة كنبة, sofa/sofas/couch/
    // couches/sofa photo, פיירוז ספה/ספות/הספה/
    // הספות/בספות/תמונת ספה כולל תחיליות
    // מחוברות וסמיכות (كنبة فيروز/ספות פיירוז/
    // הספות/בספות) — משפחה נפרדת (sofas) מכל
    // 29 המשפחות הקודמות עד וילונות: בקשה לספה
    // לא מצילה וילון/מראה/חלון/דלת/מנעול/מפתח/
    // פנס/מנורה/נרות/פמוטים/מגנטים/איפור/
    // מטרייה/תכשיטים וכו' ולהפך, ובקשה לשתי
    // משפחות שומרת את שתיהן. couch/couches הם
    // אותה משפחה כמו sofa/sofas בכל כתב. אחיד
    // בשער/הצעות/אלבומים/דף־זמר בכל כתב דרך
    // פונקציות family למטה, בקשה מפורשת בכל
    // כתב נשמרת בין־כתבית ובין יחיד לרבים,
    // כוונות בלי ערבית מזויפת לכל צורה בנפרד
    // (sofa/couch/ספה→كنبة, sofas/couches/
    // ספות→كنبات, كنب נשאר كنب, sofa photo/
    // תמונת ספה→صورة كنبة, sofa design/עיצוב
    // ספה→تصميم الكنبة), קרדיט־עיצוב בשיר
    // אמיתי עובר. מילה־בשיר/צירוף לגיטימי:
    // على الكنبة, on the sofa/couch, על הספה
    // אינם ספה מסחרית ואינם בקשת ספות.
    // كنبة/sofa/couch/ספה חשופים מחוץ
    // לצירופים המוכרים הם הצורה המסחרית.
    // אינן גרסה קצרה, גם ספה קצרה/كنبة
    // قصيرة/short sofa כמוצר. זהירות מגרבית:
    // كنبغي/كنبغيك (אני אוהב) אינם كنب
    // ועוברים — הבדיקה הערבית מדויקת לטוקן
    // (كنبة מנורמלת كنبه); كنبتي/ككنبة אינם
    // כאן. couching/couched אינם couch;
    // سوفا/سوفاس/كوتش/كوتشيس/سفه/سفوت
    // המזויפות מהמרה ישנה מזוהות כבקשה
    // במסלול ההצעות־המומרות בלבד ולא מוצגות
    // כערבית, ו־on the sofa המומר (على سوفا)
    // ועל הספה המומר (على هسفة) אינם מצילים
    // ספה מסחרית.
    private static final String[][] SOFAS_CREDIT = {
        {"تصميم الكنبات", "الكنبات"},
        {"تصميم كنبات", "كنبات"},
        {"تصميم الكنب", "الكنب"},
        {"تصميم كنب", "كنب"},
        {"تصميم الكنبة", "الكنبة"},
        {"تصميم كنبة", "كنبة"},
        {"sofas design", "sofas"},
        {"sofa design", "sofa"},
        {"couches design", "couches"},
        {"couch design", "couch"},
        {"עיצוב הספות", "הספות"},
        {"עיצוב ספות", "ספות"},
        {"עיצוב הספה", "הספה"},
        {"עיצוב ספה", "ספה"}};
    private static final String[][] SOFAS_PHOTO = {
        {"صورة الكنبات", "الكنبات"},
        {"صور الكنبات", "الكنبات"},
        {"صورة كنبات", "كنبات"},
        {"صور كنبات", "كنبات"},
        {"صورة الكنب", "الكنب"},
        {"صور الكنب", "الكنب"},
        {"صورة كنب", "كنب"},
        {"صور كنب", "كنب"},
        {"صورة الكنبة", "الكنبة"},
        {"صور الكنبة", "الكنبة"},
        {"صورة كنبة", "كنبة"},
        {"صور كنبة", "كنبة"},
        {"sofas photos", "sofas"},
        {"sofas photo", "sofas"},
        {"sofas pictures", "sofas"},
        {"sofas picture", "sofas"},
        {"sofa photos", "sofa"},
        {"sofa photo", "sofa"},
        {"sofa pictures", "sofa"},
        {"sofa picture", "sofa"},
        {"couches photos", "couches"},
        {"couches photo", "couches"},
        {"couches pictures", "couches"},
        {"couches picture", "couches"},
        {"couch photos", "couch"},
        {"couch photo", "couch"},
        {"couch pictures", "couch"},
        {"couch picture", "couch"},
        {"תמונות הספות", "הספות"},
        {"תמונת הספות", "הספות"},
        {"תמונות ספות", "ספות"},
        {"תמונת ספות", "ספות"},
        {"תמונות הספה", "הספה"},
        {"תמונת הספה", "הספה"},
        {"תמונות ספה", "ספה"},
        {"תמונת ספה", "ספה"}};
    // צירוף־שיר/לגיטימי, לא ספה מסחרית, וצורותיו
    // המומרות (على سوفا/على كوتش/على هسفة)
    // בשאילתה מומרת בלבד. كنبغي/كنبغيك אינם
    // כאן כי אינם ספה כלל ועוברים כמילה בשיר.
    private static final String[] SOFAS_SONG = {
        "على الكنبات", "على كنبات",
        "على الكنب", "على كنب",
        "على الكنبة", "على كنبة",
        "أغنية الكنبات", "أغنية كنبات",
        "أغنية الكنب", "أغنية كنب",
        "أغنية الكنبة", "أغنية كنبة",
        "on the sofas", "on the sofa",
        "on the couches", "on the couch",
        "on a sofas", "on a sofa",
        "on a couches", "on a couch",
        "sofas song", "sofa song",
        "couches song", "couch song",
        "על הספות", "על ספות",
        "על הספה", "על ספה",
        "שיר הספות", "שיר ספות",
        "שיר הספה", "שיר ספה",
        "على سوفاس", "على سوفا",
        "على كوتشيس", "على كوتش",
        "على هسفوت", "على هسفة",
        "على سفوت", "على سفه"};

    /** כותרת בלי קרדיט־עיצוב־ספות: הקרדיט
        אינו רעש, אבל רעש אחר באותה כותרת
        נשאר. */
    static String sofasStripCredit(String title) {
        String out = title == null ? "" : title;
        for (String[] p : SOFAS_CREDIT) {
            out = bagsReplacePhrase(out, p[0], " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** صورة كنبة/sofa photo/תמונת ספה
        כצירוף אחד: מילה־תמונה צמודה אינה בקשת
        תמונות־בלבד. */
    static String sofasStripPhoto(String title) {
        String out = title == null ? "" : title;
        for (String[] p : SOFAS_PHOTO) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** בלי צירוף־השיר: على الكنبة/on the
        sofa/על הספה לבדם אינם ספה מסחרית
        ואינם בקשת ספות. */
    static String sofasStripSong(String title) {
        String out = title == null ? "" : title;
        for (String p : SOFAS_SONG) {
            out = bagsReplacePhrase(out, p, " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    static boolean sofasSongPhraseHit(String title) {
        if (title == null) return false;
        return !sofasStripSong(title)
                .equalsIgnoreCase(title.trim()
                    .replaceAll("\\s+", " "));
    }

    private static boolean sofasBaseHit(String text) {
        if (text == null || text.trim().isEmpty()) {
            return false;
        }
        String clean = sofasStripSong(text);
        // ערבית מדויקת לטוקן (بالكنبة/كنبة
        // فيروز/كنبات فيروز); كنبغي/كنبغيك
        // מגרבית (אני אוהב) ו־كنبتي/ككنبة
        // אינם כאן. كنبة מנורמלת ל־كنبه
        // במפתח הערבי.
        if (candlestickArabicBaseHit(clean,
                "كنبات", "كنبه", "كنب")) {
            return true;
        }
        // לטינית בטוקן שלם בלבד: couching/
        // couched אינם couch, ו־on the sofa
        // הוסר למעלה כצירוף־שיר.
        if (hatLatinHit(clean, "sofas", "sofa",
                "couches", "couch")) {
            return true;
        }
        // עברית כולל תחיליות מחוברות וסמיכות
        // (בספות/הספות/תמונת ספה).
        return candlestickHebrewFormHit(clean,
                "ספות")
                || candlestickHebrewFormHit(clean,
                    "ספה");
    }

    private static boolean sofasFakeFormHit(
            String query, String base) {
        if (query == null) return false;
        java.util.Set<String> toks =
                new java.util.HashSet<>(java.util.Arrays
                        .asList(Logic.normalizeArabicKey(
                                query).split("\\s+")));
        for (String pre : new String[]{"وبه",
                "وله", "وب", "ول", "وه", "به", "له",
                "شه", "ب", "ه", "ل", "و", "مه", "م",
                "ش", ""}) {
            if (toks.contains(pre + base)) return true;
        }
        return false;
    }

    private static boolean sofasFakeHit(String query) {
        if (query == null) return false;
        // הצורה שהמרת־השאילתה הישנה יצרה
        // (sofa חיפש سوفا, sofas חיפשו سوفاس,
        // couch חיפש كوتش, couches חיפשו
        // كوتشيس, ספה חיפשה سفه, ספות חיפשו
        // سفوت, הספה هسفة, בספות بسفوت)
        // כש־Net מקבל רק שאילתה מומרת
        // (הצעות): מזוהה כבקשה, לא מוצגת
        // כערבית. צירוף־שיר מומר הוסר למעלה
        // ואינו בקשה. טוקן שלם בלבד, כדי
        // ש־كنبغيك לא ייתפס.
        String clean = sofasStripSong(query);
        java.util.Set<String> toks =
                new java.util.HashSet<>(java.util.Arrays
                        .asList(Logic.normalizeArabicKey(
                                clean).split("\\s+")));
        for (String fake : new String[]{
                "سوفاس", "سوفا", "كوتشيس", "كوتش"}) {
            if (toks.contains(fake)) return true;
        }
        return sofasFakeFormHit(clean, "سفوت")
                || sofasFakeFormHit(clean, "سفه");
    }

    /** כותרת ספות (קרדיט־עיצוב או
        צירוף־שיר לבדם אינם כותרת כזו). */
    static boolean sofasTitleHit(String title) {
        return sofasBaseHit(
                sofasStripCredit(title));
    }

    /** בקשת ספות מפורשת בכל כתב, כולל
        צורת صورة X וקרדיט־עיצוב וצורה מזויפת
        מהמרה ישנה; على الكنبة/on the sofa/
        על הספה לבדם אינם בקשה, וגם לא
        كنبغي/كنبغيك. */
    static boolean sofasExplicitQuery(String query) {
        if (query == null) return false;
        return sofasBaseHit(query)
                || sofasFakeHit(query);
    }

    /** שאילתה גולמית שהיא רק צירוף־שיר
        (على الكنبة/on the sofa/על הספה):
        ההמרה שלה אינה בקשת ספה מסחרית ולא
        מצילה כותרת. */
    private static boolean sofasSongOnlyQuery(
            String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return false;
        }
        String stripped = sofasStripSong(raw);
        if (sofasExplicitQuery(stripped)) {
            return false;
        }
        return !stripped.equalsIgnoreCase(
                raw.trim().replaceAll("\\s+", " "));
    }

    static boolean sofasNoiseHit(String title,
                                   String query) {
        return sofasTitleHit(title)
                && !(sofasExplicitQuery(query)
                    && !sofasSongOnlyQuery(query));
    }

    /** כל צורות המשפחה בכל כתב לצורה קנונית
        אחת (كنبة), כדי שכותרת בכתב אחר תתאים
        לבקשה מפורשת בין־כתבית ובין יחיד לרבים,
        וצורה מזויפת הופכת לערבית אמיתית. טוקן
        שלם בלבד, כדי ש־كنبغيك/couching/on
        the sofa לא ייפגעו (צירוף־השיר מוסר
        לפני כן ב־sanitize). */
    private static String sofasCanonicalForms(
            String text) {
        String out = text == null ? "" : text;
        for (String form : new String[]{
                "sofas", "sofa", "couches", "couch"}) {
            out = bagsReplaceToken(out, form, "كنبة");
        }
        for (String base : new String[]{"ספות",
                "ספה"}) {
            for (String pre : new String[]{"ובה",
                    "ולה", "וב", "ול", "וה", "בה", "לה",
                    "שה", "ב", "ל", "ה", "ו", "מה", "מ",
                    "ש", ""}) {
                out = bagsReplaceToken(out, pre + base,
                        "كنبة");
            }
        }
        for (String base : new String[]{"كنبات",
                "كنبة", "كنبه", "كنب"}) {
            for (String pre : new String[]{"وال",
                    "بال", "لل", "ول", "وب", "وبال",
                    "ولل", "فال", "ال", "و", "ب", "ل",
                    "ف", ""}) {
                out = bagsReplaceToken(out, pre + base,
                        "كنبة");
            }
        }
        for (String fake : new String[]{
                "سوفاس", "سوفا", "كوتشيس", "كوتش"}) {
            out = bagsReplaceToken(out, fake, "كنبة");
        }
        for (String base : new String[]{"سفوت",
                "سفه"}) {
            for (String pre : new String[]{"وبه",
                    "وله", "وب", "ول", "وه", "به", "له",
                    "شه", "ب", "ه", "ل", "و", "مه", "م",
                    "ش", ""}) {
                out = bagsReplaceToken(out, pre + base,
                        "كنبة");
            }
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** שאילתה לבדיקות Logic: צירוף תמונת־/
        עיצוב־ספות הופך לבקשת המשפחה בלבד,
        כדי שלא יציל כותרת תמונות־בלבד/עיצוב־
        בלבד; צירוף־שיר מוסר כדי שלא יהפוך
        לבקשה מסחרית. */
    static String sofasSanitizeQuery(String query) {
        String out = query == null ? "" : query;
        out = sofasStripSong(out);
        out = sofasStripPhoto(out);
        for (String[] p : SOFAS_CREDIT) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        return sofasCanonicalForms(out);
    }

    /** כוונת חיפוש בערבית אמיתית, בלי תעתיק
        מזויף, לכל צורה בנפרד: sofa/couch/ספה→
        كنبة, sofas/couches/ספות→كنبات, كنب
        נשאר كنب, sofa photo/תמונת ספה→صورة
        كنبة, sofa design/עיצוב ספה→تصميم
        الكنبة; יחיד ורבים יחד שומרים את
        כולם. שם הזמר מההמרה הקיימת נשמר; רק
        צורת הספה מוחלפת, וצורת صورة/تصميم
        של משפחה אחרת לא נמחקת. צירוף־שיר
        לבדו אינו כוונת ספות. */
    static String sofasQueryToArabic(String rawQuery,
                                       String arabicQuery) {
        String ar = arabicQuery == null ? "" : arabicQuery;
        String raw = rawQuery == null ? "" : rawQuery;
        if (sofasSongOnlyQuery(raw)) {
            if (raw.contains("كنبة")
                    || raw.contains("كنبات")
                    || sofasSongPhraseHit(ar)) {
                return ar;
            }
            String out = ar;
            for (String form : new String[]{
                    "سوفاس", "سوفا", "كوتشيس",
                    "كوتش"}) {
                out = bagsReplaceToken(out, form, " ");
            }
            for (String base : new String[]{"سفوت",
                    "سفه"}) {
                for (String pre : new String[]{"وبه",
                        "وله", "وب", "ول", "وه", "به",
                        "له", "شه", "ب", "ه", "ل", "و",
                        "مه", "م", "ش", ""}) {
                    out = bagsReplaceToken(out,
                            pre + base, " ");
                }
            }
            return out.replaceAll("\\s+", " ").trim();
        }
        if (!sofasExplicitQuery(raw)
                && !sofasExplicitQuery(ar)) {
            return ar;
        }
        String all = sofasStripSong(raw + " " + ar);
        String low = all.toLowerCase();
        boolean design = false;
        for (String[] p : SOFAS_CREDIT) {
            if (low.contains(p[0].toLowerCase())
                    || all.contains(p[0])) {
                design = true; break;
            }
        }
        boolean photo = false;
        if (!design) {
            for (String[] p : SOFAS_PHOTO) {
                if (low.contains(p[0].toLowerCase())
                        || all.contains(p[0])) {
                    photo = true; break;
                }
            }
        }
        boolean sing = hatLatinHit(all, "sofa", "couch")
                || candlestickArabicBaseHit(all,
                    "كنبه")
                || candlestickHebrewFormHit(all,
                    "ספה")
                || sofasFakeFormHit(all, "سوفا")
                || sofasFakeFormHit(all, "كوتش")
                || sofasFakeFormHit(all, "سفه");
        boolean plur = hatLatinHit(all, "sofas",
                    "couches")
                || candlestickArabicBaseHit(all,
                    "كنبات")
                || candlestickHebrewFormHit(all,
                    "ספות")
                || sofasFakeFormHit(all, "سوفاس")
                || sofasFakeFormHit(all, "كوتشيس")
                || sofasFakeFormHit(all, "سفوت");
        boolean kanab = candlestickArabicBaseHit(all,
                "كنب");
        StringBuilder phrase = new StringBuilder();
        if (sing) {
            if (phrase.length() > 0) phrase.append(' ');
            phrase.append(design ? "تصميم الكنبة"
                    : photo ? "صورة كنبة" : "كنبة");
        }
        if (plur) {
            if (phrase.length() > 0) phrase.append(' ');
            phrase.append(design
                    ? "تصميم الكنبات"
                    : photo ? "صورة كنبات"
                    : "كنبات");
        }
        if (kanab) {
            if (phrase.length() > 0) phrase.append(' ');
            phrase.append(design
                    ? "تصميم الكنب"
                    : photo ? "صورة كنب"
                    : "كنب");
        }
        if (phrase.length() == 0) {
            phrase.append("كنبة");
        }
        String core = sofasSanitizeQuery(ar);
        StringBuilder kept = new StringBuilder();
        String[] toks = core.split("\\s+");
        for (int i = 0; i < toks.length; i++) {
            String tok = toks[i];
            if (tok.isEmpty() || tok.equals("كنبة")) {
                continue;
            }
            boolean marker = tok.equals("صورة")
                    || tok.equals("صور")
                    || tok.equals("تصميم")
                    || tok.equalsIgnoreCase("photo")
                    || tok.equalsIgnoreCase("photos")
                    || tok.equalsIgnoreCase("picture")
                    || tok.equalsIgnoreCase("pictures")
                    || tok.equalsIgnoreCase("design")
                    || tok.equals("תמונת")
                    || tok.equals("תמונות")
                    || tok.equals("עיצוב");
            if (marker && (photo || design)) {
                boolean prevOurs = i > 0
                        && toks[i - 1].equals("كنبة");
                boolean nextOurs = i + 1 < toks.length
                        && toks[i + 1].equals("كنبة");
                if (prevOurs || nextOurs) continue;
            }
            if (kept.toString().endsWith(" " + tok)
                    || kept.toString().equals(tok)) {
                continue;
            }
            if (kept.length() > 0) kept.append(' ');
            kept.append(tok);
        }
        return (kept + " " + phrase).trim()
                .replaceAll("\\s+", " ");
    }

    private static String sofasCleanTitle(
            String title) {
        return sofasStripSong(
                sofasStripPhoto(
                    sofasStripCredit(title)));
    }

    /** שער תוצאות אחיד לכל המשפחות כולל
        ספות (חיפוש בלבד). */
    static java.util.List<Song> sofasArabicOnly(
            java.util.List<Song> in, String arabicQuery,
            String rawQuery) {
        return familyArabicOnly(in, arabicQuery,
                rawQuery);
    }

    static int sofasAwareScore(Song s,
            String arabicQuery, String rawQuery) {
        return familyAwareScore(s, arabicQuery,
                rawQuery);
    }

    /** הצעות אחידות לכל המשפחות כולל ספות
        (חיפוש בלבד). */
    static java.util.List<String>
            sofasCleanSuggestions(
            java.util.List<String> raw, String query) {
        return familyCleanSuggestions(raw, query);
    }

    static boolean sofasPlaylistNoise(String title,
                                        String query) {
        return familyPlaylistNoise(title, query);
    }

    static boolean sofasPlaylistBelongs(String title,
            String uploader, String artistAr,
            String artistHe, boolean explicitSofas) {
        return familyPlaylistBelongs(title, uploader,
                artistAr, artistHe, false, false, false,
                false, false, false, false, false, false,
                false, false, false, false, false, false,
                false, false, false, false, false, false,
                false, false, false, false, false, false,
                false, false, false,
                explicitSofas, false);
    }

    // כיסאות על שם הזמר — كرسي/الكرسي/كراسي/
    // الكراسي/صورة كرسي, chair/chairs/chair
    // photo, פיירוז כיסא/כיסאות/הכיסא/הכיסאות/
    // בכיסאות/תמונת כיסא כולל תחיליות מחוברות
    // וסמיכות (كرسي فيروز/כיסאות פיירוז) —
    // משפחה נפרדת (chairs) מכל 30 המשפחות
    // הקודמות עד ספות: בקשה לכיסא לא מצילה
    // ספה/וילון/מראה/חלון/דלת/מנעול/מפתח/פנס/
    // מנורה/נרות/פמוטים/מגנטים/איפור/מטרייה/
    // תכשיטים וכו' ולהפך, ובקשה לשתי משפחות
    // שומרת את שתיהן. אחיד בשער/הצעות/
    // אלבומים/דף־זמר בכל כתב דרך פונקציות
    // family למטה, בקשה מפורשת בכל כתב נשמרת
    // בין־כתבית ובין יחיד לרבים, כוונות בלי
    // ערבית מזויפת לכל צורה בנפרד (chair/כיסא→
    // كرسي, chairs/כיסאות→كراسي, chair photo/
    // תמונת כיסא→صورة كرسي, chair design/עיצוב
    // כיסא→تصميم الكرسي), קרדיט־עיצוב בשיר
    // אמיתי עובר. מילה־בשיר/צירוף לגיטימי:
    // على الكرسي, on the chair, על הכיסא,
    // آية الكرسي וכיסא הכבוד אינם כיסא מסחרי
    // ואינם בקשת כיסאות. كرسي/chair/כיסא
    // חשופים מחוץ לצירופים המוכרים הם הצורה
    // המסחרית. אינם גרסה קצרה, גם כיסא קצר/
    // كرسي قصير/short chair כמוצר. זהירות
    // מכינויי שייכות: كرسيّ (הכיסא שלי, השדה
    // נמחק בנרמול ולכן מוסר במפורש לפני
    // הבדיקה), كرسيه/كرسيها/كرسيكم/كراسينا
    // וכד' אינם כיסא מסחרי ועוברים כשיר אמיתי
    // — הבדיקה הערבית מדויקת לטוקן.
    // chairman/chairing אינם chair;
    // כתיב חסר כסא/כסאות אותה משפחה, אבל
    // המזויפות שלהן كسا/كساوت אינן מזוהות
    // כבקשה (كسا פועל ערבי אמיתי).
    // تشاير/تشايرس/كيسا/كيساوت המזויפות
    // מהמרה ישנה מזוהות כבקשה במסלול
    // ההצעות־המומרות בלבד ולא מוצגות כערבית,
    // ו־on the chair המומר (على تشاير) ועל
    // הכיסא המומר (على هكيسا) אינם מצילים
    // כיסא מסחרי.
    private static final String[][] CHAIRS_CREDIT = {
        {"تصميم الكراسي", "الكراسي"},
        {"تصميم كراسي", "كراسي"},
        {"تصميم الكرسي", "الكرسي"},
        {"تصميم كرسي", "كرسي"},
        {"chairs design", "chairs"},
        {"chair design", "chair"},
        {"עיצוב הכיסאות", "הכיסאות"},
        {"עיצוב כיסאות", "כיסאות"},
        {"עיצוב הכיסא", "הכיסא"},
        {"עיצוב כיסא", "כיסא"},
        {"עיצוב הכסאות", "הכסאות"},
        {"עיצוב כסאות", "כסאות"},
        {"עיצוב הכסא", "הכסא"},
        {"עיצוב כסא", "כסא"}};
    private static final String[][] CHAIRS_PHOTO = {
        {"صورة الكراسي", "الكراسي"},
        {"صور الكراسي", "الكراسي"},
        {"صورة كراسي", "كراسي"},
        {"صور كراسي", "كراسي"},
        {"صورة الكرسي", "الكرسي"},
        {"صور الكرسي", "الكرسي"},
        {"صورة كرسي", "كرسي"},
        {"صور كرسي", "كرسي"},
        {"chairs photos", "chairs"},
        {"chairs photo", "chairs"},
        {"chairs pictures", "chairs"},
        {"chairs picture", "chairs"},
        {"chair photos", "chair"},
        {"chair photo", "chair"},
        {"chair pictures", "chair"},
        {"chair picture", "chair"},
        {"תמונות הכיסאות", "הכיסאות"},
        {"תמונת הכיסאות", "הכיסאות"},
        {"תמונות כיסאות", "כיסאות"},
        {"תמונת כיסאות", "כיסאות"},
        {"תמונות הכיסא", "הכיסא"},
        {"תמונת הכיסא", "הכיסא"},
        {"תמונות כיסא", "כיסא"},
        {"תמונת כיסא", "כיסא"},
        {"תמונות הכסאות", "הכסאות"},
        {"תמונת הכסאות", "הכסאות"},
        {"תמונות כסאות", "כסאות"},
        {"תמונת כסאות", "כסאות"},
        {"תמונות הכסא", "הכסא"},
        {"תמונת הכסא", "הכסא"},
        {"תמונות כסא", "כסא"},
        {"תמונת כסא", "כסא"}};
    // צירוף־שיר/לגיטימי, לא כיסא מסחרי, וצורותיו
    // המומרות (على تشاير/على هكيسا) בשאילתה
    // מומרת בלבד. כינויי שייכות (كرسيّ/كرسيه/
    // كراسيكم וכד') כאן כדי שלא יישבר שיר אמיתי.
    private static final String[] CHAIRS_SONG = {
        "كراسيّا", "كرسيّا", "كراسيّ", "كرسيّ",
        "كراسيها", "كراسيهم", "كراسيهن",
        "كراسيكم", "كراسيكن", "كراسينا",
        "كراسيه", "كراسيك", "كراسيي",
        "كرسيها", "كرسيهم", "كرسيهن",
        "كرسيكم", "كرسيكن", "كرسينا",
        "كرسيه", "كرسيك", "كرسيي",
        "آية الكرسي", "اية الكرسي",
        "كرسي العرش",
        "على الكراسي", "على كراسي",
        "على الكرسي", "على كرسي",
        "أغنية الكراسي", "أغنية كراسي",
        "أغنية الكرسي", "أغنية كرسي",
        "on the chairs", "on the chair",
        "on a chairs", "on a chair",
        "chairs song", "chair song",
        "על הכיסאות", "על כיסאות",
        "על הכיסא", "על כיסא",
        "שיר הכיסאות", "שיר כיסאות",
        "שיר הכיסא", "שיר כיסא",
        "כיסאות הכבוד", "כיסא הכבוד",
        "על הכסאות", "על כסאות",
        "על הכסא", "על כסא",
        "שיר הכסאות", "שיר כסאות",
        "שיר הכסא", "שיר כסא",
        "כסאות הכבוד", "כסא הכבוד",
        "على تشايرس", "على تشاير",
        "على هكيساوت", "على هكيسا",
        "على كيساوت", "على كيسا"};

    /** כותרת בלי קרדיט־עיצוב־כיסאות: הקרדיט
        אינו רעש, אבל רעש אחר באותה כותרת
        נשאר. */
    static String chairsStripCredit(String title) {
        String out = title == null ? "" : title;
        for (String[] p : CHAIRS_CREDIT) {
            out = bagsReplacePhrase(out, p[0], " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** صورة كرسي/chair photo/תמונת כיסא
        כצירוף אחד: מילה־תמונה צמודה אינה בקשת
        תמונות־בלבד. */
    static String chairsStripPhoto(String title) {
        String out = title == null ? "" : title;
        for (String[] p : CHAIRS_PHOTO) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** בלי צירוף־השיר: على الكرسي/on the
        chair/על הכיסא/آية الكرسي/כינויי
        שייכות לבדם אינם כיסא מסחרי ואינם
        בקשת כיסאות. */
    static String chairsStripSong(String title) {
        String out = title == null ? "" : title;
        for (String p : CHAIRS_SONG) {
            out = bagsReplacePhrase(out, p, " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    static boolean chairsSongPhraseHit(String title) {
        if (title == null) return false;
        return !chairsStripSong(title)
                .equalsIgnoreCase(title.trim()
                    .replaceAll("\\s+", " "));
    }

    private static boolean chairsBaseHit(String text) {
        if (text == null || text.trim().isEmpty()) {
            return false;
        }
        String clean = chairsStripSong(text);
        // ערבית מדויקת לטוקן (بالكرسي/كرسي
        // فيروز/كراسي فيروز); كرسيّ/كرسيه/
        // كراسيكم וכינויי שייכות ו־آية الكرسي
        // הוסרו למעלה כצירוף־שיר.
        if (candlestickArabicBaseHit(clean,
                "كراسي", "كرسي")) {
            return true;
        }
        // לטינית בטוקן שלם בלבד: chairman/
        // chairing אינם chair, ו־on the chair
        // הוסר למעלה כצירוף־שיר.
        if (hatLatinHit(clean, "chairs", "chair")) {
            return true;
        }
        // עברית כולל תחיליות מחוברות וסמיכות
        // (בכיסאות/הכיסאות/תמונת כיסא), וגם
        // כתיב חסר כסא/כסאות אותה משפחה.
        return candlestickHebrewFormHit(clean,
                "כיסאות")
                || candlestickHebrewFormHit(clean,
                    "כיסא")
                || candlestickHebrewFormHit(clean,
                    "כסאות")
                || candlestickHebrewFormHit(clean,
                    "כסא");
    }

    private static boolean chairsFakeFormHit(
            String query, String base) {
        if (query == null) return false;
        java.util.Set<String> toks =
                new java.util.HashSet<>(java.util.Arrays
                        .asList(Logic.normalizeArabicKey(
                                query).split("\\s+")));
        for (String pre : new String[]{"وبه",
                "وله", "وب", "ول", "وه", "به", "له",
                "شه", "ب", "ه", "ل", "و", "مه", "م",
                "ش", ""}) {
            if (toks.contains(pre + base)) return true;
        }
        return false;
    }

    private static boolean chairsFakeHit(String query) {
        if (query == null) return false;
        // הצורה שהמרת־השאילתה הישנה יצרה
        // (chair חיפש تشاير, chairs חיפשו
        // تشايرس, כיסא חיפש كيسا, כיסאות חיפשו
        // كيساوت, הכיסא هكيسا, בכיסאות
        // بكيساوت) כש־Net מקבל רק שאילתה
        // מומרת (הצעות): מזוהה כבקשה, לא
        // מוצגת כערבית. צירוף־שיר מומר הוסר
        // למעלה ואינו בקשה. טוקן שלם בלבד,
        // כדי ש־كرسيه/كراسيكم לא ייתפסו.
        String clean = chairsStripSong(query);
        java.util.Set<String> toks =
                new java.util.HashSet<>(java.util.Arrays
                        .asList(Logic.normalizeArabicKey(
                                clean).split("\\s+")));
        for (String fake : new String[]{
                "تشايرس", "تشاير"}) {
            if (toks.contains(fake)) return true;
        }
        return chairsFakeFormHit(clean, "كيساوت")
                || chairsFakeFormHit(clean, "كيسا");
    }

    /** כותרת כיסאות (קרדיט־עיצוב או
        צירוף־שיר לבדם אינם כותרת כזו). */
    static boolean chairsTitleHit(String title) {
        return chairsBaseHit(
                chairsStripCredit(title));
    }

    /** בקשת כיסאות מפורשת בכל כתב, כולל
        צורת صورة X וקרדיט־עיצוב וצורה מזויפת
        מהמרה ישנה; على الكرسي/on the chair/
        על הכיסא/آية الكرسي/كرسيه לבדם אינם
        בקשה. */
    static boolean chairsExplicitQuery(String query) {
        if (query == null) return false;
        return chairsBaseHit(query)
                || chairsFakeHit(query);
    }

    /** שאילתה גולמית שהיא רק צירוף־שיר
        (على الكرسي/on the chair/על הכיסא):
        ההמרה שלה אינה בקשת כיסא מסחרי ולא
        מצילה כותרת. */
    private static boolean chairsSongOnlyQuery(
            String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return false;
        }
        String stripped = chairsStripSong(raw);
        if (chairsExplicitQuery(stripped)) {
            return false;
        }
        return !stripped.equalsIgnoreCase(
                raw.trim().replaceAll("\\s+", " "));
    }

    static boolean chairsNoiseHit(String title,
                                   String query) {
        return chairsTitleHit(title)
                && !(chairsExplicitQuery(query)
                    && !chairsSongOnlyQuery(query));
    }

    /** כל צורות המשפחה בכל כתב לצורה קנונית
        אחת (كرسي), כדי שכותרת בכתב אחר תתאים
        לבקשה מפורשת בין־כתבית ובין יחיד לרבים,
        וצורה מזויפת הופכת לערבית אמיתית. טוקן
        שלם בלבד, כדי ש־كرسيه/chairman/on
        the chair לא ייפגעו (צירוף־השיר מוסר
        לפני כן ב־sanitize). */
    private static String chairsCanonicalForms(
            String text) {
        String out = text == null ? "" : text;
        for (String form : new String[]{
                "chairs", "chair"}) {
            out = bagsReplaceToken(out, form, "كرسي");
        }
        for (String base : new String[]{"כיסאות",
                "כיסא", "כסאות", "כסא"}) {
            for (String pre : new String[]{"ובה",
                    "ולה", "וב", "ול", "וה", "בה", "לה",
                    "שה", "ב", "ל", "ה", "ו", "מה", "מ",
                    "ש", ""}) {
                out = bagsReplaceToken(out, pre + base,
                        "كرسي");
            }
        }
        for (String base : new String[]{"كراسي",
                "كرسي"}) {
            for (String pre : new String[]{"وال",
                    "بال", "لل", "ول", "وب", "وبال",
                    "ولل", "فال", "ال", "و", "ب", "ل",
                    "ف", ""}) {
                out = bagsReplaceToken(out, pre + base,
                        "كرسي");
            }
        }
        for (String fake : new String[]{
                "تشايرس", "تشاير"}) {
            out = bagsReplaceToken(out, fake, "كرسي");
        }
        for (String base : new String[]{"كيساوت",
                "كيسا"}) {
            for (String pre : new String[]{"وبه",
                    "وله", "وب", "ول", "وه", "به", "له",
                    "شه", "ب", "ه", "ل", "و", "مه", "م",
                    "ش", ""}) {
                out = bagsReplaceToken(out, pre + base,
                        "كرسي");
            }
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** שאילתה לבדיקות Logic: צירוף תמונת־/
        עיצוב־כיסאות הופך לבקשת המשפחה בלבד,
        כדי שלא יציל כותרת תמונות־בלבד/עיצוב־
        בלבד; צירוף־שיר מוסר כדי שלא יהפוך
        לבקשה מסחרית. */
    static String chairsSanitizeQuery(String query) {
        String out = query == null ? "" : query;
        out = chairsStripSong(out);
        out = chairsStripPhoto(out);
        for (String[] p : CHAIRS_CREDIT) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        return chairsCanonicalForms(out);
    }

    /** כוונת חיפוש בערבית אמיתית, בלי תעתיק
        מזויף, לכל צורה בנפרד: chair/כיסא→كرسي,
        chairs/כיסאות→كراسي, chair photo/תמונת
        כיסא→صورة كرسي, chair design/עיצוב
        כיסא→تصميم الكرسي; יחיד ורבים יחד
        שומרים את כולם. שם הזמר מההמרה הקיימת
        נשמר; רק צורת הכיסא מוחלפת, וצורת
        صورة/تصميم של משפחה אחרת לא נמחקת.
        צירוף־שיר לבדו אינו כוונת כיסאות. */
    static String chairsQueryToArabic(String rawQuery,
                                       String arabicQuery) {
        String ar = arabicQuery == null ? "" : arabicQuery;
        String raw = rawQuery == null ? "" : rawQuery;
        if (chairsSongOnlyQuery(raw)) {
            if (raw.contains("كرسي")
                    || raw.contains("كراسي")
                    || chairsSongPhraseHit(ar)) {
                return ar;
            }
            String out = ar;
            for (String form : new String[]{
                    "تشايرس", "تشاير"}) {
                out = bagsReplaceToken(out, form, " ");
            }
            for (String base : new String[]{"كيساوت",
                    "كيسا"}) {
                for (String pre : new String[]{"وبه",
                        "وله", "وب", "ول", "وه", "به",
                        "له", "شه", "ب", "ه", "ل", "و",
                        "مه", "م", "ش", ""}) {
                    out = bagsReplaceToken(out,
                            pre + base, " ");
                }
            }
            return out.replaceAll("\\s+", " ").trim();
        }
        if (!chairsExplicitQuery(raw)
                && !chairsExplicitQuery(ar)) {
            return ar;
        }
        String all = chairsStripSong(raw + " " + ar);
        String low = all.toLowerCase();
        boolean design = false;
        for (String[] p : CHAIRS_CREDIT) {
            if (low.contains(p[0].toLowerCase())
                    || all.contains(p[0])) {
                design = true; break;
            }
        }
        boolean photo = false;
        if (!design) {
            for (String[] p : CHAIRS_PHOTO) {
                if (low.contains(p[0].toLowerCase())
                        || all.contains(p[0])) {
                    photo = true; break;
                }
            }
        }
        boolean sing = hatLatinHit(all, "chair")
                || candlestickArabicBaseHit(all,
                    "كرسي")
                || candlestickHebrewFormHit(all,
                    "כיסא")
                || candlestickHebrewFormHit(all,
                    "כסא")
                || chairsFakeFormHit(all, "تشاير")
                || chairsFakeFormHit(all, "كيسا");
        boolean plur = hatLatinHit(all, "chairs")
                || candlestickArabicBaseHit(all,
                    "كراسي")
                || candlestickHebrewFormHit(all,
                    "כיסאות")
                || candlestickHebrewFormHit(all,
                    "כסאות")
                || chairsFakeFormHit(all, "تشايرس")
                || chairsFakeFormHit(all, "كيساوت");
        StringBuilder phrase = new StringBuilder();
        if (sing) {
            if (phrase.length() > 0) phrase.append(' ');
            phrase.append(design ? "تصميم الكرسي"
                    : photo ? "صورة كرسي" : "كرسي");
        }
        if (plur) {
            if (phrase.length() > 0) phrase.append(' ');
            phrase.append(design
                    ? "تصميم الكراسي"
                    : photo ? "صورة كراسي"
                    : "كراسي");
        }
        if (phrase.length() == 0) {
            phrase.append("كرسي");
        }
        String core = chairsSanitizeQuery(ar);
        StringBuilder kept = new StringBuilder();
        String[] toks = core.split("\\s+");
        for (int i = 0; i < toks.length; i++) {
            String tok = toks[i];
            if (tok.isEmpty() || tok.equals("كرسي")) {
                continue;
            }
            boolean marker = tok.equals("صورة")
                    || tok.equals("صور")
                    || tok.equals("تصميم")
                    || tok.equalsIgnoreCase("photo")
                    || tok.equalsIgnoreCase("photos")
                    || tok.equalsIgnoreCase("picture")
                    || tok.equalsIgnoreCase("pictures")
                    || tok.equalsIgnoreCase("design")
                    || tok.equals("תמונת")
                    || tok.equals("תמונות")
                    || tok.equals("עיצוב");
            if (marker && (photo || design)) {
                boolean prevOurs = i > 0
                        && toks[i - 1].equals("كرسي");
                boolean nextOurs = i + 1 < toks.length
                        && toks[i + 1].equals("كرسي");
                if (prevOurs || nextOurs) continue;
            }
            if (kept.toString().endsWith(" " + tok)
                    || kept.toString().equals(tok)) {
                continue;
            }
            if (kept.length() > 0) kept.append(' ');
            kept.append(tok);
        }
        return (kept + " " + phrase).trim()
                .replaceAll("\\s+", " ");
    }

    private static String chairsCleanTitle(
            String title) {
        return chairsStripSong(
                chairsStripPhoto(
                    chairsStripCredit(title)));
    }

    /** שער תוצאות אחיד לכל המשפחות כולל
        כיסאות (חיפוש בלבד). */
    static java.util.List<Song> chairsArabicOnly(
            java.util.List<Song> in, String arabicQuery,
            String rawQuery) {
        return familyArabicOnly(in, arabicQuery,
                rawQuery);
    }

    static int chairsAwareScore(Song s,
            String arabicQuery, String rawQuery) {
        return familyAwareScore(s, arabicQuery,
                rawQuery);
    }

    /** הצעות אחידות לכל המשפחות כולל כיסאות
        (חיפוש בלבד). */
    static java.util.List<String>
            chairsCleanSuggestions(
            java.util.List<String> raw, String query) {
        return familyCleanSuggestions(raw, query);
    }

    static boolean chairsPlaylistNoise(String title,
                                        String query) {
        return familyPlaylistNoise(title, query);
    }

    static boolean chairsPlaylistBelongs(String title,
            String uploader, String artistAr,
            String artistHe, boolean explicitChairs) {
        return familyPlaylistBelongs(title, uploader,
                artistAr, artistHe, false, false, false,
                false, false, false, false, false, false,
                false, false, false, false, false, false,
                false, false, false, false, false, false,
                false, false, false, false, false, false,
                false, false, false, false,
                explicitChairs);
    }


    // מיטות על שם הזמר — سرير/السرير/أسرة/
    // الأسرة/صورة سرير, bed/beds/bed photo,
    // פיירוז מיטה/מיטות/המיטה/המיטות/במיטות/
    // תמונת מיטה כולל תחיליות מחוברות וסמיכות
    // (سرير فيروز/מיטות פיירוז) — משפחה נפרדת
    // (beds) מכל 31 המשפחות הקודמות עד כיסאות:
    // בקשה למיטה לא מצילה כיסא/ספה/וילון/מראה/
    // חלון/דלת/מנעול/מפתח/פנס/מנורה/נרות/
    // פמוטים/מגנטים/איפור/מטרייה/תכשיטים וכו'
    // ולהפך, ובקשה לשתי משפחות שומרת את שתיהן.
    // אחיד בשער/הצעות/אלבומים/דף־זמר בכל כתב
    // דרך פונקציות family למטה, בקשה מפורשת בכל
    // כתב נשמרת בין־כתבית ובין יחיד לרבים,
    // כוונות בלי ערבית מזויפת לכל צורה בנפרד
    // (bed/מיטה→سرير, beds/מיטות→أسرة, bed
    // photo/תמונת מיטה→صورة سرير, bed design/
    // עיצוב מיטה→تصميم السرير), קרדיט־עיצוב
    // בשיר אמיתי עובר. מילה־בשיר/צירוף לגיטימי:
    // على السرير, on the bed, על המיטה, במיטה
    // אינם מיטה מסחרית ואינם בקשת מיטות.
    // سرير/bed/מיטה חשופים מחוץ לצירופים
    // המוכרים הם הצורה המסחרית. אינם גרסה
    // קצרה, גם מיטה קצרה/سرير قصير/short bed
    // כמוצר (תואם מינימלית ב־Logic.
    // hasShortVersionMarker: سرير/اسره,
    // short bed/beds, מיטה/מיטות קצרות —
    // כמו כל המשפחות הקודמות; שאר המשפחה
    // כאן ב־Net בלבד). זהירות מכינויי שייכות: سريره/
    // سريرها/سريري/سريرنا וכד' (המיטה שלו/שלי)
    // אינם מיטה מסחרית ועוברים כשיר אמיתי —
    // הבדיקה הערבית מדויקת לטוקן. bedroom/
    // bedtime אינם bed.
    // זהירות أسرة: בכתיב בלי ניקוד أسرة היא גם
    // أُسرة (משפחה) וגם أَسِرّة (מיטות, רבים של
    // سرير). לכן אסימטריה מתועדת: כותרת חשופה
    // فيروز أسرة/فيروز الأسرة אינה רעש מיטות
    // (שיר משפחה אמיתי לא נהרג, וגם أغنية
    // الأسرة/عن الأسرة/الأسرة العربية/حب
    // الأسرة וכינויי أسرتي/أسرته/أسرتها עוברים
    // כצירוף־שיר); أسرة בכותרת היא מיטות רק
    // בצירוף מסחרי (صورة أسرة/أسرة نوم/أسرة
    // خشبية/معدنية/طبية/مزدوجة/أطفال/للبيع
    // וכד'). אבל בשאילתה أسرة/الأسرة היא בקשת
    // מיטות מפורשת (כוונת המשתמש, שומרת
    // bed/beds/מיטה/מיטות בין־כתבית), וכוונת
    // beds/מיטות מחפשת أسرة אמיתית.
    // بيد/بيدس/ميطة/ميطوت המזויפות מהמרה ישנה
    // (bed חיפש بيد, מיטה חיפשה ميطة, המיטה
    // هميطة, במיטות بميطوت) מזוהות כבקשה
    // במסלול ההצעות־המומרות בלבד ולא מוצגות
    // כערבית; بيد היא גם מילה ערבית אמיתית
    // (ביד־) ולכן לעולם אינה רעש כותרת, רק
    // בקשה מפורשת בטוקן שלם (בيدي/בيدك אינם
    // כאן). ו־on the bed המומר (على بيد) ועל
    // המיטה המומר (على هميطة) אינם מצילים מיטה
    // מסחרית, וכוונתם מתוקנת ל־على السرير.
    private static final String[][] BEDS_CREDIT = {
        {"تصميم الأسرة", "الأسرة"},
        {"تصميم أسرة", "أسرة"},
        {"تصميم السرير", "السرير"},
        {"تصميم سرير", "سرير"},
        {"beds design", "beds"},
        {"bed design", "bed"},
        {"עיצוב המיטות", "המיטות"},
        {"עיצוב מיטות", "מיטות"},
        {"עיצוב המיטה", "המיטה"},
        {"עיצוב מיטה", "מיטה"}};
    private static final String[][] BEDS_PHOTO = {
        {"صورة الأسرة", "الأسرة"},
        {"صور الأسرة", "الأسرة"},
        {"صورة أسرة", "أسرة"},
        {"صور أسرة", "أسرة"},
        {"صورة السرير", "السرير"},
        {"صور السرير", "السرير"},
        {"صورة سرير", "سرير"},
        {"صور سرير", "سرير"},
        {"beds photos", "beds"},
        {"beds photo", "beds"},
        {"beds pictures", "beds"},
        {"beds picture", "beds"},
        {"bed photos", "bed"},
        {"bed photo", "bed"},
        {"bed pictures", "bed"},
        {"bed picture", "bed"},
        {"תמונות המיטות", "המיטות"},
        {"תמונת המיטות", "המיטות"},
        {"תמונות מיטות", "מיטות"},
        {"תמונת מיטות", "מיטות"},
        {"תמונות המיטה", "המיטה"},
        {"תמונת המיטה", "המיטה"},
        {"תמונות מיטה", "מיטה"},
        {"תמונת מיטה", "מיטה"}};
    // צירוף־שיר/לגיטימי, לא מיטה מסחרית,
    // וצורותיו המומרות (على بيد/على هميطة)
    // בשאילתה מומרת בלבד. כינויי שייכות
    // (سريره/سريري/أسرتي/أسرته וכד') וצירופי
    // أسرة־משפחה כאן כדי שלא יישבר שיר אמיתי.
    private static final String[] BEDS_SONG = {
        "سريرها", "سريرهم", "سريرهن",
        "سريركم", "سريركن", "سريرنا",
        "سريره", "سريرك", "سريريّ", "سريري",
        "أسرتها", "أسرتهم", "أسرتهن",
        "أسرتكم", "أسرتكن", "أسرتنا",
        "أسرته", "أسرتك", "أسرتي",
        "أغنية الأسرة", "أغنية أسرة",
        "عن الأسرة", "الأسرة العربية",
        "أسرة عربية", "الأسرة السعيدة",
        "حب الأسرة", "كل الأسرة",
        "الأسرة كلها", "أفراد الأسرة",
        "رب الأسرة", "الأسرة الكبيرة",
        "أسرة واحدة", "يوم الأسرة",
        "عيد الأسرة",
        "على الأسرة", "على أسرة",
        "على السرير", "على سرير",
        "في السرير", "في سرير",
        "فوق السرير",
        "أغنية السرير", "أغنية سرير",
        "on the beds", "on the bed",
        "on a bed", "in bed",
        "beds song", "bed song",
        "על המיטות", "על מיטות",
        "על המיטה", "על מיטה",
        "שיר המיטות", "שיר מיטות",
        "שיר המיטה", "שיר מיטה",
        "במיטה",
        "على بيدس", "على بيد", "في بيد",
        "على هميطوت", "على هميطة",
        "على ميطوت", "على ميطة",
        "في ميطة", "بميطة"};
    // أسرة בכותרת היא מיטות רק בצירוף מסחרי;
    // חשופה היא משפחה (ראה למעלה).
    private static final String[] BEDS_ASRA_COMMERCIAL = {
        "صورة الأسرة", "صور الأسرة",
        "صورة أسرة", "صور أسرة",
        "أسرة النوم", "أسرة نوم",
        "الأسرة الخشبية", "أسرة خشبية",
        "أسرة معدنية", "أسرة طبية",
        "أسرة مزدوجة", "أسرة فردية",
        "أسرة الأطفال", "أسرة أطفال",
        "أسرة للبيع", "أسرة مستعملة"};

    /** כותרת בלי קרדיט־עיצוב־מיטות: הקרדיט
        אינו רעש, אבל רעש אחר באותה כותרת
        נשאר. */
    static String bedsStripCredit(String title) {
        String out = title == null ? "" : title;
        for (String[] p : BEDS_CREDIT) {
            out = bagsReplacePhrase(out, p[0], " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** صورة سرير/bed photo/תמונת מיטה
        כצירוף אחד: מילה־תמונה צמודה אינה בקשת
        תמונות־בלבד. */
    static String bedsStripPhoto(String title) {
        String out = title == null ? "" : title;
        for (String[] p : BEDS_PHOTO) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** בלי צירוף־השיר: على السرير/on the
        bed/על המיטה/כינויי שייכות/צירופי
        أسرة־משפחה לבדם אינם מיטה מסחרית
        ואינם בקשת מיטות. */
    static String bedsStripSong(String title) {
        String out = title == null ? "" : title;
        for (String p : BEDS_SONG) {
            out = bagsReplacePhrase(out, p, " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    static boolean bedsSongPhraseHit(String title) {
        if (title == null) return false;
        return !bedsStripSong(title)
                .equalsIgnoreCase(title.trim()
                    .replaceAll("\\s+", " "));
    }

    private static boolean bedsBaseHit(String text) {
        if (text == null || text.trim().isEmpty()) {
            return false;
        }
        String clean = bedsStripSong(text);
        // ערבית מדויקת לטוקן (بالسرير/سرير
        // فيروز); سريره/أسرتي וצירופי משפחה
        // הוסרו למעלה כצירוף־שיר. أسرة מנורמלת
        // ל־اسره במפתח הערבי; כאן היא צורת
        // המשפחה לבקשה/קנונית, לא לרעש כותרת
        // חשופה (bedsTitleHit למטה).
        if (candlestickArabicBaseHit(clean,
                "اسره", "سرير")) {
            return true;
        }
        // לטינית בטוקן שלם בלבד: bedroom/
        // bedtime אינם bed, ו־on the bed
        // הוסר למעלה כצירוף־שיר.
        if (hatLatinHit(clean, "beds", "bed")) {
            return true;
        }
        // עברית כולל תחיליות מחוברות וסמיכות
        // (במיטות/המיטות/תמונת מיטה); במיטה
        // הוסרה למעלה כצירוף־שיר.
        return candlestickHebrewFormHit(clean,
                "מיטות")
                || candlestickHebrewFormHit(clean,
                    "מיטה");
    }

    private static boolean bedsFakeFormHit(
            String query, String base) {
        if (query == null) return false;
        java.util.Set<String> toks =
                new java.util.HashSet<>(java.util.Arrays
                        .asList(Logic.normalizeArabicKey(
                                query).split("\\s+")));
        for (String pre : new String[]{"وبه",
                "وله", "وب", "ول", "وه", "به", "له",
                "شه", "ب", "ه", "ل", "و", "مه", "م",
                "ش", ""}) {
            if (toks.contains(pre + base)) return true;
        }
        return false;
    }

    private static boolean bedsFakeHit(String query) {
        if (query == null) return false;
        // הצורה שהמרת־השאילתה הישנה יצרה
        // (bed חיפש بيد, beds חיפשו بيدس, מיטה
        // חיפשה ميطة, מיטות חיפשו ميطوت, המיטה
        // هميطة, במיטות بميطوت) כש־Net מקבל רק
        // שאילתה מומרת (הצעות): מזוהה כבקשה, לא
        // מוצגת כערבית. צירוף־שיר מומר הוסר
        // למעלה ואינו בקשה. טוקן שלם בלבד,
        // כדי ש־سريره/أسرتي/בيدي לא ייתפסו.
        String clean = bedsStripSong(query);
        java.util.Set<String> toks =
                new java.util.HashSet<>(java.util.Arrays
                        .asList(Logic.normalizeArabicKey(
                                clean).split("\\s+")));
        for (String fake : new String[]{
                "بيدس", "بيد"}) {
            if (toks.contains(fake)) return true;
        }
        return bedsFakeFormHit(clean, "ميطوت")
                || bedsFakeFormHit(clean, "ميطه");
    }

    /** כותרת מיטות (קרדיט־עיצוב או
        צירוף־שיר לבדם אינם כותרת כזו, וגם לא
        أسرة/الأسرة חשופה — משפחה; أسرة
        בצירוף מסחרי כן). */
    static boolean bedsTitleHit(String title) {
        String clean = bedsStripSong(
                bedsStripCredit(title));
        if (candlestickArabicBaseHit(clean,
                "سرير")) {
            return true;
        }
        if (hatLatinHit(clean, "beds", "bed")) {
            return true;
        }
        if (candlestickHebrewFormHit(clean,
                    "מיטות")
                || candlestickHebrewFormHit(clean,
                    "מיטה")) {
            return true;
        }
        for (String p : BEDS_ASRA_COMMERCIAL) {
            if (!bagsReplacePhrase(clean, p, " ")
                    .equals(clean)) {
                return true;
            }
        }
        return false;
    }

    /** בקשת מיטות מפורשת בכל כתב, כולל
        צורת صورة X וקרדיט־עיצוב וצורה מזויפת
        מהמרה ישנה וגם أسرة/الأسرة חשופה;
        على السرير/on the bed/על המיטה/سريره/
        أسرتي/أغنية الأسرة לבדם אינם בקשה. */
    static boolean bedsExplicitQuery(String query) {
        if (query == null) return false;
        return bedsBaseHit(query)
                || bedsFakeHit(query);
    }

    /** שאילתה גולמית שהיא רק צירוף־שיר
        (على السرير/on the bed/על המיטה):
        ההמרה שלה אינה בקשת מיטה מסחרית ולא
        מצילה כותרת. */
    private static boolean bedsSongOnlyQuery(
            String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return false;
        }
        String stripped = bedsStripSong(raw);
        if (bedsExplicitQuery(stripped)) {
            return false;
        }
        return !stripped.equalsIgnoreCase(
                raw.trim().replaceAll("\\s+", " "));
    }

    static boolean bedsNoiseHit(String title,
                                   String query) {
        return bedsTitleHit(title)
                && !(bedsExplicitQuery(query)
                    && !bedsSongOnlyQuery(query));
    }

    /** כל צורות המשפחה בכל כתב לצורה קנונית
        אחת (سرير), כדי שכותרת בכתב אחר תתאים
        לבקשה מפורשת בין־כתבית ובין יחיד לרבים,
        וצורה מזויפת הופכת לערבית אמיתית. טוקן
        שלם בלבד, כדי ש־سريره/أسرتي/bedroom/on
        the bed לא ייפגעו (צירוף־השיר מוסר
        לפני כן ב־sanitize). أسرة חשופה כאן
        קנונית ל־سرير רק להשוואת בקשה מפורשת;
        כותרת משפחה אינה נדחית בגלל זה
        (bedsTitleHit). */
    private static String bedsCanonicalForms(
            String text) {
        String out = text == null ? "" : text;
        for (String form : new String[]{
                "beds", "bed"}) {
            out = bagsReplaceToken(out, form, "سرير");
        }
        for (String base : new String[]{"מיטות",
                "מיטה"}) {
            for (String pre : new String[]{"ובה",
                    "ולה", "וב", "ול", "וה", "בה", "לה",
                    "שה", "ב", "ל", "ה", "ו", "מה", "מ",
                    "ש", ""}) {
                out = bagsReplaceToken(out, pre + base,
                        "سرير");
            }
        }
        for (String base : new String[]{"أسرة",
                "اسرة", "اسره", "سرير"}) {
            for (String pre : new String[]{"وال",
                    "بال", "لل", "ول", "وب", "وبال",
                    "ولل", "فال", "ال", "و", "ب", "ل",
                    "ف", ""}) {
                out = bagsReplaceToken(out, pre + base,
                        "سرير");
            }
        }
        for (String fake : new String[]{
                "بيدس", "بيد"}) {
            out = bagsReplaceToken(out, fake, "سرير");
        }
        for (String base : new String[]{"ميطوت",
                "ميطة", "ميطه"}) {
            for (String pre : new String[]{"وبه",
                    "وله", "وب", "ول", "وه", "به", "له",
                    "شه", "ب", "ه", "ل", "و", "مه", "م",
                    "ش", ""}) {
                out = bagsReplaceToken(out, pre + base,
                        "سرير");
            }
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** שאילתה לבדיקות Logic: צירוף תמונת־/
        עיצוב־מיטות הופך לבקשת המשפחה בלבד,
        כדי שלא יציל כותרת תמונות־בלבד/עיצוב־
        בלבד; צירוף־שיר מוסר כדי שלא יהפוך
        לבקשה מסחרית. */
    static String bedsSanitizeQuery(String query) {
        String out = query == null ? "" : query;
        out = bedsStripSong(out);
        out = bedsStripPhoto(out);
        for (String[] p : BEDS_CREDIT) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        return bedsCanonicalForms(out);
    }

    /** כוונת חיפוש בערבית אמיתית, בלי תעתיק
        מזויף, לכל צורה בנפרד: bed/מיטה→سرير,
        beds/מיטות→أسرة, bed photo/תמונת
        מיטה→صورة سرير, bed design/עיצוב
        מיטה→تصميم السرير; יחיד ורבים יחד
        שומרים את כולם. שם הזמר מההמרה הקיימת
        נשמר; רק צורת המיטה מוחלפת, וצורת
        صورة/تصميم של משפחה אחרת לא נמחקת.
        צירוף־שיר לבדו אינו כוונת מיטות, אבל
        צורתו המומרת מתוקנת ל־على السرير
        (המרת Logic הישנה נתנה على بيد/على
        هميطة, כי bed/מיטה אינם במילון שלה —
        מתואם כאן ב־Net בלבד, בלי לגעת ב־
        Logic). */
    static String bedsQueryToArabic(String rawQuery,
                                       String arabicQuery) {
        String ar = arabicQuery == null ? "" : arabicQuery;
        String raw = rawQuery == null ? "" : rawQuery;
        if (bedsSongOnlyQuery(raw)) {
            if (raw.contains("سرير")
                    || raw.contains("أسر")
                    || raw.contains("اسر")
                    || ar.contains("سرير")
                    || ar.contains("أسر")) {
                return ar;
            }
            String out = ar;
            for (String fake : new String[]{
                    "بيدس", "بيد"}) {
                out = bagsReplaceToken(out, fake,
                        "السرير");
            }
            for (String base : new String[]{"ميطوت",
                    "ميطة", "ميطه"}) {
                for (String pre : new String[]{"وبه",
                        "وله", "وب", "ول", "وه", "به",
                        "له", "شه", "ب", "ه", "ل", "و",
                        "مه", "م", "ش", ""}) {
                    out = bagsReplaceToken(out,
                            pre + base, "السرير");
                }
            }
            return out.replaceAll("\\s+", " ").trim();
        }
        if (!bedsExplicitQuery(raw)
                && !bedsExplicitQuery(ar)) {
            return ar;
        }
        String all = bedsStripSong(raw + " " + ar);
        String low = all.toLowerCase();
        boolean design = false;
        for (String[] p : BEDS_CREDIT) {
            if (low.contains(p[0].toLowerCase())
                    || all.contains(p[0])) {
                design = true; break;
            }
        }
        boolean photo = false;
        if (!design) {
            for (String[] p : BEDS_PHOTO) {
                if (low.contains(p[0].toLowerCase())
                        || all.contains(p[0])) {
                    photo = true; break;
                }
            }
        }
        boolean sing = hatLatinHit(all, "bed")
                || candlestickArabicBaseHit(all,
                    "سرير")
                || candlestickHebrewFormHit(all,
                    "מיטה")
                || bedsFakeFormHit(all, "بيد")
                || bedsFakeFormHit(all, "ميطه");
        boolean plur = hatLatinHit(all, "beds")
                || candlestickArabicBaseHit(all,
                    "اسره")
                || candlestickHebrewFormHit(all,
                    "מיטות")
                || bedsFakeFormHit(all, "بيدس")
                || bedsFakeFormHit(all, "ميطوت");
        StringBuilder phrase = new StringBuilder();
        if (sing) {
            if (phrase.length() > 0) phrase.append(' ');
            phrase.append(design ? "تصميم السرير"
                    : photo ? "صورة سرير" : "سرير");
        }
        if (plur) {
            if (phrase.length() > 0) phrase.append(' ');
            phrase.append(design
                    ? "تصميم الأسرة"
                    : photo ? "صورة أسرة"
                    : "أسرة");
        }
        if (phrase.length() == 0) {
            phrase.append("سرير");
        }
        String core = bedsSanitizeQuery(ar);
        StringBuilder kept = new StringBuilder();
        String[] toks = core.split("\\s+");
        for (int i = 0; i < toks.length; i++) {
            String tok = toks[i];
            if (tok.isEmpty() || tok.equals("سرير")) {
                continue;
            }
            boolean marker = tok.equals("صورة")
                    || tok.equals("صور")
                    || tok.equals("تصميم")
                    || tok.equalsIgnoreCase("photo")
                    || tok.equalsIgnoreCase("photos")
                    || tok.equalsIgnoreCase("picture")
                    || tok.equalsIgnoreCase("pictures")
                    || tok.equalsIgnoreCase("design")
                    || tok.equals("תמונת")
                    || tok.equals("תמונות")
                    || tok.equals("עיצוב");
            if (marker && (photo || design)) {
                boolean prevOurs = i > 0
                        && toks[i - 1].equals("سرير");
                boolean nextOurs = i + 1 < toks.length
                        && toks[i + 1].equals("سرير");
                if (prevOurs || nextOurs) continue;
            }
            if (kept.toString().endsWith(" " + tok)
                    || kept.toString().equals(tok)) {
                continue;
            }
            if (kept.length() > 0) kept.append(' ');
            kept.append(tok);
        }
        return (kept + " " + phrase).trim()
                .replaceAll("\\s+", " ");
    }

    private static String bedsCleanTitle(
            String title) {
        return bedsStripSong(
                bedsStripPhoto(
                    bedsStripCredit(title)));
    }

    /** שער תוצאות אחיד לכל המשפחות כולל
        מיטות (חיפוש בלבד). */
    static java.util.List<Song> bedsArabicOnly(
            java.util.List<Song> in, String arabicQuery,
            String rawQuery) {
        return familyArabicOnly(in, arabicQuery,
                rawQuery);
    }

    static int bedsAwareScore(Song s,
            String arabicQuery, String rawQuery) {
        return familyAwareScore(s, arabicQuery,
                rawQuery);
    }

    /** הצעות אחידות לכל המשפחות כולל מיטות
        (חיפוש בלבד). */
    static java.util.List<String>
            bedsCleanSuggestions(
            java.util.List<String> raw, String query) {
        return familyCleanSuggestions(raw, query);
    }

    static boolean bedsPlaylistNoise(String title,
                                        String query) {
        return familyPlaylistNoise(title, query);
    }

    static boolean bedsPlaylistBelongs(String title,
            String uploader, String artistAr,
            String artistHe, boolean explicitBeds) {
        return familyPlaylistBelongs(title, uploader,
                artistAr, artistHe, false, false, false,
                false, false, false, false, false, false,
                false, false, false, false, false, false,
                false, false, false, false, false, false,
                false, false, false, false, false, false,
                false, false, false, false, false,
                explicitBeds);
    }

    // שולחנות על שם הזמר — طاولة/الطاولة/
    // طاولات/الطاولات/صورة طاولة, table/tables/
    // table photo, פיירוז שולחן/שולחנות/השולחן/
    // השולחנות/בשולחנות/תמונת שולחן כולל
    // תחיליות מחוברות וסמיכות (طاولة فيروز/
    // שולחנות פיירוז) — משפחה נפרדת (tables)
    // מכל 32 המשפחות הקודמות עד מיטות: בקשה
    // לשולחן לא מצילה כיסא/מיטה/ספה/וילון/
    // מראה/חלון/דלת/מנעול/מפתח/פנס/מנורה/
    // נרות/פמוטים/מגנטים/איפור/מטרייה/
    // תכשיטים וכו' ולהפך, ובקשה לשתי משפחות
    // במילים נפרדות (שולחן כיסא) שומרת את
    // שתיהן. אחיד בשער/הצעות/אלבומים/דף־זמר
    // בכל כתב דרך פונקציות family למטה, בקשה
    // מפורשת בכל כתב נשמרת בין־כתבית ובין יחיד
    // לרבים, כוונות בלי ערבית מזויפת לכל צורה
    // בנפרד (table/שולחן→طاولة, tables/שולחנות→
    // طاولات, table photo/תמונת שולחן→صورة
    // طاولة, table design/עיצוב שולחן→تصميم
    // الطاولة), קרדיט־עיצוב בשיר אמיתי עובר.
    // מילה־בשיר/צירוף לגיטימי: على الطاولة,
    // طاولة القلب, on the table, על השולחן,
    // שולחן הלב אינם שולחן מסחרי ואינם בקשת
    // שולחנות. طاولة/table/שולחן חשופים מחוץ
    // לצירופים המוכרים הם הצורה המסחרית. אינם
    // גרסה קצרה, גם שולחן קצר/طاولة قصيرة/short
    // table כמוצר. זהירות מכינויי שייכות:
    // طاولتي/طاولتها/طاولاتنا וכד' (השולחן
    // שלי/שלה) ודימוי كالطاولة/مثل الطاولة
    // אינם שולחן מסחרי ועוברים כשיר אמיתי —
    // הבדיקה הערבית מדויקת לטוקן. timetable/
    // turntable אינם table, ו־turn the tables
    // ניב בשיר ועובר. זהירות table כּלוח/טבלה:
    // table of contents ו־periodic table הם
    // מושג אחר (فهرس المحتويات/الجدول الدوري),
    // אינם שולחנות ואינם בקשת שולחנות, ושולחן
    // ערוך הוא שם ספר ועובר; אבל table חשוף
    // ליד שם זמר הוא שולחן מסחרי — לא נמצא
    // במערכת שיר אמיתי עם table חשוף במובן
    // אחר. זהירות מנורת־שולחן: table lamp/
    // مصباح طاولة/מנורת שולחן הוא מנורות
    // (משפחה קודמת), לא שולחנות — בקשת שולחן
    // לא מצילה אותו ובקשת מנורת־שולחן אינה
    // בקשת שולחנות; שולחן ומנורה במילים
    // נפרדות הן שתי משפחות. تابلي/تابليس/
    // شولحن/شولحنوت המזויפות מהמרה ישנה
    // מזוהות כבקשה במסלול ההצעות־המומרות
    // בלבד ולא מוצגות כערבית, ו־on the table
    // המומר (على تابلي) ועל השולחן המומר (على
    // هشولحن) אינם מצילים שולחן מסחרי.
    private static final String[][] TABLES_CREDIT = {
        {"تصميم الطاولات", "الطاولات"},
        {"تصميم طاولات", "طاولات"},
        {"تصميم الطاولة", "الطاولة"},
        {"تصميم طاولة", "طاولة"},
        {"tables design", "tables"},
        {"table design", "table"},
        {"עיצוב השולחנות", "השולחנות"},
        {"עיצוב שולחנות", "שולחנות"},
        {"עיצוב השולחן", "השולחן"},
        {"עיצוב שולחן", "שולחן"}};
    private static final String[][] TABLES_PHOTO = {
        {"صورة الطاولات", "الطاولات"},
        {"صور الطاولات", "الطاولات"},
        {"صورة طاولات", "طاولات"},
        {"صور طاولات", "طاولات"},
        {"صورة الطاولة", "الطاولة"},
        {"صور الطاولة", "الطاولة"},
        {"صورة طاولة", "طاولة"},
        {"صور طاولة", "طاولة"},
        {"tables photos", "tables"},
        {"tables photo", "tables"},
        {"tables pictures", "tables"},
        {"tables picture", "tables"},
        {"table photos", "table"},
        {"table photo", "table"},
        {"table pictures", "table"},
        {"table picture", "table"},
        {"תמונות השולחנות", "השולחנות"},
        {"תמונת השולחנות", "השולחנות"},
        {"תמונות שולחנות", "שולחנות"},
        {"תמונת שולחנות", "שולחנות"},
        {"תמונות השולחן", "השולחן"},
        {"תמונת השולחן", "השולחן"},
        {"תמונות שולחן", "שולחן"},
        {"תמונת שולחן", "שולחן"}};
    // צירוף־שיר/לגיטימי, לא שולחן מסחרי,
    // וצורותיו המומרות (على تابلي/على هشولحن)
    // בשאילתה מומרת בלבד. כינויי שייכות
    // (طاولتي/طاولتها וכד') ודימוי (كالطاولة)
    // כאן כדי שלא יישבר שיר אמיתי.
    private static final String[] TABLES_SONG = {
        "طاولاتها", "طاولاتهم", "طاولاتهن",
        "طاولاتكم", "طاولاتكن", "طاولاتنا",
        "طاولاته", "طاولاتك", "طاولاتي",
        "طاولتها", "طاولتهم", "طاولتهن",
        "طاولتكم", "طاولتكن", "طاولتنا",
        "طاولته", "طاولتك", "طاولتي",
        "كالطاولات", "كالطاولة",
        "كطاولات", "كطاولة",
        "مثل الطاولات", "مثل الطاولة",
        "مثل طاولات", "مثل طاولة",
        "طاولات القلب", "طاولة القلب",
        "على الطاولات", "على طاولات",
        "على الطاولة", "على طاولة",
        "حول الطاولة", "حول طاولة",
        "أغنية الطاولات", "أغنية طاولات",
        "أغنية الطاولة", "أغنية طاولة",
        "on the tables", "on the table",
        "on a table",
        "tables song", "table song",
        "table of my heart",
        "turn the tables", "turn the table",
        "table for two",
        "table of contents", "periodic table",
        "על השולחנות", "על שולחנות",
        "על השולחן", "על שולחן",
        "שיר השולחנות", "שיר שולחנות",
        "שיר השולחן", "שיר שולחן",
        "שולחנות הלב", "שולחן הלב",
        "סביב השולחן", "שולחן ערוך",
        "على تابليس", "على تابلي",
        "أغنية تابلي",
        "على هشولحنوت", "على هشولحن",
        "على شولحنوت", "على شولحن",
        "أغنية هشولحن"};
    // צירוף מנורת־שולחן הוא מנורות, לא
    // שולחנות, כולל צורה מזויפת מהמרה ישנה
    // (table lamp חיפש تابلي لامب, מנורת שולחן
    // חיפשה منورت شولحن).
    private static final String[] TABLES_LAMP = {
        "مصابيح الطاولة", "مصباح الطاولة",
        "مصابيح طاولة", "مصباح طاولة",
        "table lamps", "table lamp",
        "מנורות שולחן", "מנורת שולחן",
        "تابلي لامبس", "تابلي لامب",
        "منورت شولحن"};

    /** כותרת בלי קרדיט־עיצוב־שולחנות: הקרדיט
        אינו רעש, אבל רעש אחר באותה כותרת
        נשאר. */
    static String tablesStripCredit(String title) {
        String out = title == null ? "" : title;
        for (String[] p : TABLES_CREDIT) {
            out = bagsReplacePhrase(out, p[0], " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** صورة طاولة/table photo/תמונת שולחן
        כצירוף אחד: מילה־תמונה צמודה אינה בקשת
        תמונות־בלבד. */
    static String tablesStripPhoto(String title) {
        String out = title == null ? "" : title;
        for (String[] p : TABLES_PHOTO) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** בלי צירוף־השיר: على الطاولة/on the
        table/על השולחן/כינויי שייכות/דימוי
        לבדם אינם שולחן מסחרי ואינם בקשת
        שולחנות. */
    static String tablesStripSong(String title) {
        String out = title == null ? "" : title;
        for (String p : TABLES_SONG) {
            out = bagsReplacePhrase(out, p, " ");
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    static boolean tablesSongPhraseHit(String title) {
        if (title == null) return false;
        return !tablesStripSong(title)
                .equalsIgnoreCase(title.trim()
                    .replaceAll("\\s+", " "));
    }

    /** בלי צירוף מנורת־שולחן: הוא מנורות, לא
        שולחנות — בקשת שולחנות לא מצילה אותו
        ולהפך. */
    static String tablesStripLamp(String text) {
        return locksStripPhrases(text, TABLES_LAMP);
    }

    private static boolean tablesBaseHit(String text) {
        if (text == null || text.trim().isEmpty()) {
            return false;
        }
        String clean = tablesStripLamp(
                tablesStripSong(text));
        // ערבית מדויקת לטוקן (بالطاولة/طاولة
        // فيروز/طاولات فيروز); طاولتي/طاولتها
        // ו־كالطاولة הוסרו למעלה כצירוף־שיר,
        // ו־مصباح طاولة כמנורת־שולחן. طاولة
        // מנורמלת ל־طاوله במפתח הערבי.
        if (candlestickArabicBaseHit(clean,
                "طاولات", "طاوله")) {
            return true;
        }
        // לטינית בטוקן שלם בלבד: timetable/
        // turntable אינם table, ו־on the table
        // ו־table lamp הוסרו למעלה.
        if (hatLatinHit(clean, "tables", "table")) {
            return true;
        }
        // עברית כולל תחיליות מחוברות וסמיכות
        // (בשולחנות/השולחנות/תמונת שולחן); ן
        // מנורמלת ל־נ במפתח העברי, ומנורת שולחן
        // הוסרה למעלה כמנורות.
        return candlestickHebrewFormHit(clean,
                "שולחנות")
                || candlestickHebrewFormHit(clean,
                    "שולחנ");
    }

    private static boolean tablesFakeFormHit(
            String query, String base) {
        if (query == null) return false;
        java.util.Set<String> toks =
                new java.util.HashSet<>(java.util.Arrays
                        .asList(Logic.normalizeArabicKey(
                                query).split("\\s+")));
        for (String pre : new String[]{"وبه",
                "وله", "وب", "ول", "وه", "به", "له",
                "شه", "ب", "ه", "ل", "و", "مه", "م",
                "ش", ""}) {
            if (toks.contains(pre + base)) return true;
        }
        return false;
    }

    private static boolean tablesFakeHit(String query) {
        if (query == null) return false;
        // הצורה שהמרת־השאילתה הישנה יצרה
        // (table חיפש تابلي, tables חיפשו تابليس,
        // שולחן חיפש شولحن, שולחנות חיפשו
        // شولحنوت, השולחן هشولحن, בשולחנות
        // بشولحنوت) כש־Net מקבל רק שאילתה
        // מומרת (הצעות): מזוהה כבקשה, לא
        // מוצגת כערבית. צירוף־שיר/מנורת־שולחן
        // מומר הוסר למעלה ואינו בקשה. טוקן שלם
        // בלבד, כדי ש־طاولتي לא ייתפס.
        String clean = tablesStripLamp(
                tablesStripSong(query));
        java.util.Set<String> toks =
                new java.util.HashSet<>(java.util.Arrays
                        .asList(Logic.normalizeArabicKey(
                                clean).split("\\s+")));
        for (String fake : new String[]{
                "تابليس", "تابلي"}) {
            if (toks.contains(fake)) return true;
        }
        return tablesFakeFormHit(clean, "شولحنوت")
                || tablesFakeFormHit(clean, "شولحن");
    }

    /** כותרת שולחנות (קרדיט־עיצוב או
        צירוף־שיר או מנורת־שולחן לבדם אינם
        כותרת כזו). */
    static boolean tablesTitleHit(String title) {
        return tablesBaseHit(
                tablesStripCredit(title));
    }

    /** בקשת שולחנות מפורשת בכל כתב, כולל
        צורת صورة X וקרדיט־עיצוב וצורה מזויפת
        מהמרה ישנה; على الطاولة/on the table/
        על השולחן/طاولتي/كالطاولة לבדם אינם
        בקשה, ו־table lamp/مصباح طاولة/מנורת
        שולחן אינם בקשת שולחנות. */
    static boolean tablesExplicitQuery(String query) {
        if (query == null) return false;
        return tablesBaseHit(query)
                || tablesFakeHit(query);
    }

    /** שאילתה גולמית שהיא רק צירוף־שיר
        (على الطاولة/on the table/על השולחן):
        ההמרה שלה אינה בקשת שולחן מסחרי ולא
        מצילה כותרת. */
    private static boolean tablesSongOnlyQuery(
            String raw) {
        if (raw == null || raw.trim().isEmpty()) {
            return false;
        }
        String stripped = tablesStripSong(raw);
        if (tablesExplicitQuery(stripped)) {
            return false;
        }
        return !stripped.equalsIgnoreCase(
                raw.trim().replaceAll("\\s+", " "));
    }

    static boolean tablesNoiseHit(String title,
                                   String query) {
        return tablesTitleHit(title)
                && !(tablesExplicitQuery(query)
                    && !tablesSongOnlyQuery(query));
    }

    /** כל צורות המשפחה בכל כתב לצורה קנונית
        אחת (طاولة), כדי שכותרת בכתב אחר תתאים
        לבקשה מפורשת בין־כתבית ובין יחיד לרבים,
        וצורה מזויפת הופכת לערבית אמיתית. טוקן
        שלם בלבד, כדי ש־طاولتي/timetable/on
        the table לא ייפגעו (צירוף־השיר מוסר
        לפני כן ב־sanitize). צירוף מנורת־שולחן
        הופך לקנונית مصباح בלבד, כדי שלא ייראה
        כבקשת שולחנות. */
    private static String tablesCanonicalForms(
            String text) {
        String out = locksPhrasesToCanonical(
                text == null ? "" : text,
                TABLES_LAMP, "مصباح");
        for (String form : new String[]{
                "tables", "table"}) {
            out = bagsReplaceToken(out, form, "طاولة");
        }
        for (String base : new String[]{"שולחנות",
                "שולחן"}) {
            for (String pre : new String[]{"ובה",
                    "ולה", "וב", "ול", "וה", "בה", "לה",
                    "שה", "ב", "ל", "ה", "ו", "מה", "מ",
                    "ש", ""}) {
                out = bagsReplaceToken(out, pre + base,
                        "طاولة");
            }
        }
        for (String base : new String[]{"طاولات",
                "طاولة", "طاوله"}) {
            for (String pre : new String[]{"وال",
                    "بال", "لل", "ول", "وب", "وبال",
                    "ولل", "فال", "ال", "و", "ب", "ل",
                    "ف", ""}) {
                out = bagsReplaceToken(out, pre + base,
                        "طاولة");
            }
        }
        for (String fake : new String[]{
                "تابليس", "تابلي"}) {
            out = bagsReplaceToken(out, fake, "طاولة");
        }
        for (String base : new String[]{"شولحنوت",
                "شولحن"}) {
            for (String pre : new String[]{"وبه",
                    "وله", "وب", "ول", "وه", "به", "له",
                    "شه", "ب", "ه", "ل", "و", "مه", "م",
                    "ش", ""}) {
                out = bagsReplaceToken(out,
                        pre + base, "طاولة");
            }
        }
        return out.replaceAll("\\s+", " ").trim();
    }

    /** שאילתה לבדיקות Logic: צירוף תמונת־/
        עיצוב־שולחנות הופך לבקשת המשפחה בלבד,
        כדי שלא יציל כותרת תמונות־בלבד/עיצוב־
        בלבד; צירוף־שיר מוסר כדי שלא יהפוך
        לבקשה מסחרית. */
    static String tablesSanitizeQuery(String query) {
        String out = query == null ? "" : query;
        out = tablesStripSong(out);
        out = tablesStripPhoto(out);
        for (String[] p : TABLES_CREDIT) {
            out = bagsReplacePhrase(out, p[0], p[1]);
        }
        return tablesCanonicalForms(out);
    }

    /** כוונת חיפוש בערבית אמיתית, בלי תעתיק
        מזויף, לכל צורה בנפרד: table/שולחן→
        طاولة, tables/שולחנות→طاولات, table
        photo/תמונת שולחן→صورة طاولة, table
        design/עיצוב שולחן→تصميم الطاولة; יחיד
        ורבים יחד שומרים את כולם. שם הזמר
        מההמרה הקיימת נשמר; רק צורת השולחן
        מוחלפת, וצורת صورة/تصميم של משפחה אחרת
        לא נמחקת. צירוף־שיר לבדו אינו כוונת
        שולחנות, אבל צורתו המומרת מתוקנת
        ל־على الطاولة, וצירוף מנורת־שולחן אינו
        כוונת שולחנות. */
    static String tablesQueryToArabic(String rawQuery,
                                       String arabicQuery) {
        String ar = arabicQuery == null ? "" : arabicQuery;
        String raw = rawQuery == null ? "" : rawQuery;
        if (tablesSongOnlyQuery(raw)) {
            if (raw.contains("طاول")
                    || tablesSongPhraseHit(ar)) {
                return ar;
            }
            String out = ar;
            for (String fake : new String[]{
                    "تابليس"}) {
                out = bagsReplaceToken(out, fake,
                        "الطاولات");
            }
            for (String fake : new String[]{
                    "تابلي"}) {
                out = bagsReplaceToken(out, fake,
                        "الطاولة");
            }
            for (String base : new String[]{
                    "شولحنوت"}) {
                for (String pre : new String[]{
                        "وبه", "وله", "وب", "ول", "وه",
                        "به", "له", "شه", "ب", "ه", "ل",
                        "و", "مه", "م", "ش", ""}) {
                    out = bagsReplaceToken(out,
                            pre + base, "الطاولات");
                }
            }
            for (String base : new String[]{
                    "شولحن"}) {
                for (String pre : new String[]{
                        "وبه", "وله", "وب", "ول", "وه",
                        "به", "له", "شه", "ب", "ه", "ل",
                        "و", "مه", "م", "ش", ""}) {
                    out = bagsReplaceToken(out,
                            pre + base, "الطاولة");
                }
            }
            return out.replaceAll("\\s+", " ").trim();
        }
        if (!tablesExplicitQuery(raw)
                && !tablesExplicitQuery(ar)) {
            return ar;
        }
        String all = tablesStripLamp(
                tablesStripSong(raw + " " + ar));
        String low = all.toLowerCase();
        boolean design = false;
        for (String[] p : TABLES_CREDIT) {
            if (low.contains(p[0].toLowerCase())
                    || all.contains(p[0])) {
                design = true; break;
            }
        }
        boolean photo = false;
        if (!design) {
            for (String[] p : TABLES_PHOTO) {
                if (low.contains(p[0].toLowerCase())
                        || all.contains(p[0])) {
                    photo = true; break;
                }
            }
        }
        boolean sing = hatLatinHit(all, "table")
                || candlestickArabicBaseHit(all,
                    "طاوله")
                || candlestickHebrewFormHit(all,
                    "שולחנ")
                || tablesFakeFormHit(all, "تابلي")
                || tablesFakeFormHit(all, "شولحن");
        boolean plur = hatLatinHit(all, "tables")
                || candlestickArabicBaseHit(all,
                    "طاولات")
                || candlestickHebrewFormHit(all,
                    "שולחנות")
                || tablesFakeFormHit(all, "تابليس")
                || tablesFakeFormHit(all, "شولحنوت");
        StringBuilder phrase = new StringBuilder();
        if (sing) {
            if (phrase.length() > 0) phrase.append(' ');
            phrase.append(design ? "تصميم الطاولة"
                    : photo ? "صورة طاولة" : "طاولة");
        }
        if (plur) {
            if (phrase.length() > 0) phrase.append(' ');
            phrase.append(design
                    ? "تصميم الطاولات"
                    : photo ? "صورة طاولات"
                    : "طاولات");
        }
        if (phrase.length() == 0) {
            phrase.append("طاولة");
        }
        String core = tablesSanitizeQuery(ar);
        StringBuilder kept = new StringBuilder();
        String[] toks = core.split("\\s+");
        for (int i = 0; i < toks.length; i++) {
            String tok = toks[i];
            if (tok.isEmpty() || tok.equals("طاولة")) {
                continue;
            }
            boolean marker = tok.equals("صورة")
                    || tok.equals("صور")
                    || tok.equals("تصميم")
                    || tok.equalsIgnoreCase("photo")
                    || tok.equalsIgnoreCase("photos")
                    || tok.equalsIgnoreCase("picture")
                    || tok.equalsIgnoreCase("pictures")
                    || tok.equalsIgnoreCase("design")
                    || tok.equals("תמונת")
                    || tok.equals("תמונות")
                    || tok.equals("עיצוב");
            if (marker && (photo || design)) {
                boolean prevOurs = i > 0
                        && toks[i - 1].equals("طاولة");
                boolean nextOurs = i + 1 < toks.length
                        && toks[i + 1].equals("طاولة");
                if (prevOurs || nextOurs) continue;
            }
            if (kept.toString().endsWith(" " + tok)
                    || kept.toString().equals(tok)) {
                continue;
            }
            if (kept.length() > 0) kept.append(' ');
            kept.append(tok);
        }
        return (kept + " " + phrase).trim()
                .replaceAll("\\s+", " ");
    }

    private static String tablesCleanTitle(
            String title) {
        return tablesStripSong(
                tablesStripPhoto(
                    tablesStripCredit(title)));
    }

    /** שער תוצאות אחיד לכל המשפחות כולל
        שולחנות (חיפוש בלבד). */
    static java.util.List<Song> tablesArabicOnly(
            java.util.List<Song> in, String arabicQuery,
            String rawQuery) {
        return familyArabicOnly(in, arabicQuery,
                rawQuery);
    }

    static int tablesAwareScore(Song s,
            String arabicQuery, String rawQuery) {
        return familyAwareScore(s, arabicQuery,
                rawQuery);
    }

    /** הצעות אחידות לכל המשפחות כולל שולחנות
        (חיפוש בלבד). */
    static java.util.List<String>
            tablesCleanSuggestions(
            java.util.List<String> raw, String query) {
        return familyCleanSuggestions(raw, query);
    }

    static boolean tablesPlaylistNoise(String title,
                                        String query) {
        return familyPlaylistNoise(title, query);
    }

    static boolean tablesPlaylistBelongs(String title,
            String uploader, String artistAr,
            String artistHe, boolean explicitTables) {
        return familyPlaylistBelongs(title, uploader,
                artistAr, artistHe, false, false, false,
                false, false, false, false, false, false,
                false, false, false, false, false, false,
                false, false, false, false, false, false,
                false, false, false, false, false, false,
                false, false, false, false, false, false,
                explicitTables);
    }

    // 58.1+...+59.9+מגנטים+נרות+פמוטים+מנורה+פנסים+מפתחות+מנעולים+דלתות+חלונות+מראות+וילונות+ספות+כיסאות+מיטות+שולחנות אחיד:
    // נעליים, תיקים, שעונים, כובעים, חולצות,
    // שמלות/חצאיות, מכנסיים/ג'ינס, מעילים/ז'קטים,
    // צעיפים/מטפחות, כפפות, גרביים, חגורות, עניבות,
    // ארנקים, תכשיטים־חלקים, سلسلة/مجوهرات, מטריות/
    // שמשיות, איפור, מגנטים, נרות, פמוטים, מנורה/מעמד, פנסים, מפתחות, מנעולים, דלתות, חלונות, מראות, וילונות, ספות, כיסאות, מיטות ושולחנות באותו
    // שער/הצעות/אלבומים/דף־זמר. בקשה מפורשת למשפחה אחת
    // שומרת רק אותה; האחרות ורעש אחר עדיין נדחים,
    // ולהפך.
    private static String familyCleanTitle(String title) {
        return tablesCleanTitle(bedsCleanTitle(chairsCleanTitle(sofasCleanTitle(mirrorsCleanTitle(windowsCleanTitle(doorsCleanTitle(candleCleanTitle(candlestickCleanTitle(magnetCleanTitle(makeupCleanTitle(umbrellaCleanTitle(jewelryCleanTitle(walletsCleanTitle(
            tiesCleanTitle(
            beltsCleanTitle(socksCleanTitle(
            glovesCleanTitle(
            scarfCleanTitle(
            coatCleanTitle(
            pantsCleanTitle(dressCleanTitle(
            shirtCleanTitle(
                hatCleanTitle(watchCleanTitle(
                    bagsCleanTitle(
                        shoesCleanTitle(
                            chainJewelryCleanTitle(
                                lampCleanTitle(
                                    flashlightCleanTitle(
                                    locksCleanTitle(
                                    keysCleanTitle(
                                    curtainsCleanTitle(
                                    title)))))))))))))))))))))))))))))))));
    }

    private static String familySanitizeQuery(String query) {
        return tablesSanitizeQuery(bedsSanitizeQuery(chairsSanitizeQuery(sofasSanitizeQuery(mirrorsSanitizeQuery(windowsSanitizeQuery(doorsSanitizeQuery(candleSanitizeQuery(candlestickSanitizeQuery(magnetSanitizeQuery(makeupSanitizeQuery(umbrellaSanitizeQuery(jewelrySanitizeQuery(walletsSanitizeQuery(
            tiesSanitizeQuery(
            beltsSanitizeQuery(socksSanitizeQuery(
            glovesSanitizeQuery(
            scarfSanitizeQuery(
            coatSanitizeQuery(
            pantsSanitizeQuery(
            dressSanitizeQuery(
            shirtSanitizeQuery(
                hatSanitizeQuery(watchSanitizeQuery(
                    bagsSanitizeQuery(
                        shoesSanitizeQuery(
                            chainJewelrySanitizeQuery(
                                lampSanitizeQuery(
                                    flashlightSanitizeQuery(
                                    locksSanitizeQuery(
                                    keysSanitizeQuery(
                                    curtainsSanitizeQuery(
                                    query)))))))))))))))))))))))))))))))));
    }

    static String familyQueryToArabic(String rawQuery,
                                      String arabicQuery) {
        return tablesQueryToArabic(rawQuery,
            bedsQueryToArabic(rawQuery,
            chairsQueryToArabic(rawQuery,
            sofasQueryToArabic(rawQuery,
            curtainsQueryToArabic(rawQuery,
            mirrorsQueryToArabic(rawQuery,
            windowsQueryToArabic(rawQuery,
            doorsQueryToArabic(rawQuery,
            locksQueryToArabic(rawQuery,
            keysQueryToArabic(rawQuery,
            flashlightQueryToArabic(rawQuery,
            lampQueryToArabic(rawQuery,
            candlestickQueryToArabic(rawQuery,
            candleQueryToArabic(rawQuery,
            magnetQueryToArabic(rawQuery,
            makeupQueryToArabic(rawQuery,
            umbrellaQueryToArabic(rawQuery,
            chainJewelryQueryToArabic(rawQuery,
            jewelryQueryToArabic(rawQuery,
            walletsQueryToArabic(rawQuery,
            tiesQueryToArabic(rawQuery,
            beltsQueryToArabic(rawQuery,
            socksQueryToArabic(rawQuery,
            glovesQueryToArabic(rawQuery,
            scarfQueryToArabic(rawQuery,
            coatQueryToArabic(rawQuery,
            pantsQueryToArabic(rawQuery,
            dressQueryToArabic(rawQuery,
                shirtQueryToArabic(rawQuery,
                    hatQueryToArabic(rawQuery,
                        watchQueryToArabic(rawQuery,
                            bagsQueryToArabic(rawQuery,
                                shoesQueryToArabic(rawQuery,
                                        arabicQuery)))))))))))))))))))))))))))))))));
    }

    private static boolean familyTitleHit(String title) {
        return shoesTitleHit(title) || bagsTitleHit(title)
                || watchTitleHit(title) || hatTitleHit(title)
                || shirtTitleHit(title)
                || dressTitleHit(title)
                || pantsTitleHit(title)
                || coatTitleHit(title)
                || scarfTitleHit(title)
                || glovesTitleHit(title)
                || socksTitleHit(title)
                || beltsTitleHit(title)
                || tiesTitleHit(title)
                || walletsTitleHit(title)
                || jewelryTitleHit(title)
                || chainJewelryTitleHit(title)
                || umbrellaTitleHit(title)
                || makeupTitleHit(title)
                || magnetTitleHit(title)
                || candleTitleHit(title)
                || candlestickTitleHit(title)
                || lampTitleHit(title)
                || flashlightTitleHit(title)
                || keysTitleHit(title)
                || locksTitleHit(title)
                || doorsTitleHit(title)
                || windowsTitleHit(title)
                || mirrorsTitleHit(title)
                || curtainsTitleHit(title)
                || sofasTitleHit(title)
                || chairsTitleHit(title)
                || bedsTitleHit(title)
                || tablesTitleHit(title);
    }

    private static boolean familyBaseHit(String title) {
        return shoesBaseHit(title) || bagsBaseHit(title)
                || watchBaseHit(title) || hatBaseHit(title)
                || shirtBaseHit(title)
                || dressBaseHit(title)
                || pantsBaseHit(title)
                || coatBaseHit(title)
                || scarfBaseHit(title)
                || glovesBaseHit(title)
                || socksBaseHit(title)
                || beltsBaseHit(title)
                || tiesBaseHit(title)
                || walletsBaseHit(title)
                || jewelryBaseHit(title)
                || chainJewelryBaseHit(title)
                || umbrellaBaseHit(title)
                || makeupBaseHit(title)
                || magnetBaseHit(title)
                || candleBaseHit(title)
                || candlestickBaseHit(title)
                || lampBaseHit(title)
                || flashlightBaseHit(title)
                || keysBaseHit(title)
                || locksBaseHit(title)
                || doorsBaseHit(title)
                || windowsBaseHit(title)
                || mirrorsBaseHit(title)
                || curtainsBaseHit(title)
                || sofasBaseHit(title)
                || chairsBaseHit(title)
                || bedsBaseHit(title)
                || tablesBaseHit(title);
    }

    /** שער תוצאות אחיד: Logic על כותרת נקייה מקרדיט/
        צירוף־תמונה של המשפחות ושאילתה נקייה, אבל
        השיר המקורי חוזר; רעש אחר בכותרת עדיין נדחה
        ב־Logic, ומשפחה בלי בקשה מפורשת נדחית כאן בכל
        כתב. */
    static java.util.List<Song> familyArabicOnly(
            java.util.List<Song> in, String arabicQuery,
            String rawQuery) {
        java.util.List<Song> out = new ArrayList<>();
        if (in == null) return out;
        String queryAll = (arabicQuery == null ? ""
                : arabicQuery) + " "
                + (rawQuery == null ? "" : rawQuery);
        boolean explicitShoes = shoesExplicitQuery(queryAll);
        boolean explicitBags = bagsExplicitQuery(queryAll);
        boolean explicitWatch = watchExplicitQuery(queryAll)
                && !watchSongOnlyQuery(rawQuery);
        boolean explicitHat = hatExplicitQuery(queryAll)
                && !hatSongOnlyQuery(rawQuery);
        boolean explicitShirt = shirtExplicitQuery(queryAll)
                && !shirtSongOnlyQuery(rawQuery);
        boolean explicitDress = dressExplicitQuery(queryAll)
                && !dressSongOnlyQuery(rawQuery);
        boolean explicitPants = pantsExplicitQuery(queryAll);
        boolean explicitCoat = coatExplicitQuery(queryAll)
                && !coatSongOnlyQuery(rawQuery);
        boolean explicitScarf = scarfExplicitQuery(queryAll)
                && !scarfSongOnlyQuery(rawQuery);
        boolean explicitGloves =
                glovesExplicitQuery(queryAll);
        boolean explicitSocks =
                socksExplicitQuery(queryAll);
        boolean explicitBelts =
                beltsExplicitQuery(queryAll);
        boolean explicitTies = tiesExplicitQuery(queryAll)
                && !tiesSongOnlyQuery(rawQuery);
        boolean explicitWallets =
                walletsExplicitQuery(queryAll);
        boolean explicitJewelry =
                jewelryExplicitQuery(queryAll)
                && !jewelrySongOnlyQuery(rawQuery);
        boolean explicitChainJewelry =
                chainJewelryExplicitQuery(queryAll)
                && !chainJewelrySongOnlyQuery(rawQuery);
        boolean explicitUmbrella =
                umbrellaExplicitQuery(queryAll)
                && !umbrellaSongOnlyQuery(rawQuery);
        boolean explicitMakeup =
                makeupExplicitQuery(queryAll)
                && !makeupSongOnlyQuery(rawQuery);
        boolean explicitMagnet =
                magnetExplicitQuery(queryAll);
        boolean explicitCandle =
                candleExplicitQuery(queryAll)
                && !candleSongOnlyQuery(rawQuery);
        boolean explicitCandlestick =
                candlestickExplicitQuery(queryAll)
                && !candlestickSongOnlyQuery(rawQuery);
        boolean explicitLamp =
                lampExplicitQuery(queryAll)
                && !lampSongOnlyQuery(rawQuery);
        boolean explicitLampStand =
                lampStandExplicitQuery(queryAll)
                && !lampSongOnlyQuery(rawQuery);
        boolean explicitFlashlight =
                flashlightExplicitQuery(queryAll)
                && !flashlightSongOnlyQuery(rawQuery);
        boolean explicitKeys =
                keysExplicitQuery(queryAll)
                && !keysSongOnlyQuery(rawQuery);
        boolean explicitLocks =
                locksExplicitQuery(queryAll)
                && !locksSongOnlyQuery(rawQuery);
        boolean explicitDoors =
                doorsExplicitQuery(queryAll)
                && !doorsSongOnlyQuery(rawQuery);
        boolean explicitWindows =
                windowsExplicitQuery(queryAll)
                && !windowsSongOnlyQuery(rawQuery);
        boolean explicitMirrors =
                mirrorsExplicitQuery(queryAll)
                && !mirrorsSongOnlyQuery(rawQuery);
        boolean explicitCurtains =
                curtainsExplicitQuery(queryAll)
                && !curtainsSongOnlyQuery(rawQuery);
        boolean explicitSofas =
                sofasExplicitQuery(queryAll)
                && !sofasSongOnlyQuery(rawQuery);
        boolean explicitChairs =
                chairsExplicitQuery(queryAll)
                && !chairsSongOnlyQuery(rawQuery);
        boolean explicitBeds =
                bedsExplicitQuery(queryAll)
                && !bedsSongOnlyQuery(rawQuery);
        boolean explicitTables =
                tablesExplicitQuery(queryAll)
                && !tablesSongOnlyQuery(rawQuery);
        String sanAr = familySanitizeQuery(arabicQuery);
        String sanRaw = familySanitizeQuery(rawQuery);
        java.util.List<Song> transformed = new ArrayList<>();
        java.util.Map<Song, Song> original =
                new java.util.IdentityHashMap<>();
        for (Song s : in) {
            if (s == null) continue;
            if (!explicitShoes && shoesTitleHit(s.titleAr)) {
                continue;
            }
            if (!explicitBags && bagsTitleHit(s.titleAr)) {
                continue;
            }
            if (!explicitWatch && watchTitleHit(s.titleAr)) {
                continue;
            }
            if (!explicitHat && hatTitleHit(s.titleAr)) {
                continue;
            }
            if (!explicitShirt && shirtTitleHit(s.titleAr)) {
                continue;
            }
            if (!explicitDress && dressTitleHit(s.titleAr)) {
                continue;
            }
            if (!explicitPants && pantsTitleHit(s.titleAr)) {
                continue;
            }
            if (!explicitCoat && coatTitleHit(s.titleAr)) {
                continue;
            }
            if (!explicitScarf && scarfTitleHit(s.titleAr)) {
                continue;
            }
            if (!explicitGloves
                    && glovesTitleHit(s.titleAr)) {
                continue;
            }
            if (!explicitSocks
                    && socksTitleHit(s.titleAr)) {
                continue;
            }
            if (!explicitBelts
                    && beltsTitleHit(s.titleAr)) {
                continue;
            }
            if (!explicitTies
                    && tiesTitleHit(s.titleAr)) {
                continue;
            }
            if (!explicitWallets
                    && walletsTitleHit(s.titleAr)) {
                continue;
            }
            if (!explicitJewelry
                    && jewelryTitleHit(s.titleAr)) {
                continue;
            }
            if (!explicitChainJewelry
                    && chainJewelryTitleHit(s.titleAr)) {
                continue;
            }
            if (!explicitUmbrella
                    && umbrellaTitleHit(s.titleAr)) {
                continue;
            }
            if (!explicitMakeup
                    && makeupTitleHit(s.titleAr)) {
                continue;
            }
            if (!explicitMagnet
                    && magnetTitleHit(s.titleAr)) {
                continue;
            }
            if (!explicitCandle
                    && candleTitleHit(s.titleAr)) {
                continue;
            }
            if (!explicitCandlestick
                    && candlestickTitleHit(s.titleAr)
                    && !(explicitLampStand
                        && candlestickHolderOnlyHit(
                            s.titleAr))) {
                continue;
            }
            if (!explicitLamp
                    && lampTitleHit(s.titleAr)) {
                continue;
            }
            if (!explicitFlashlight
                    && flashlightTitleHit(s.titleAr)) {
                continue;
            }
            if (!explicitKeys
                    && keysTitleHit(s.titleAr)) {
                continue;
            }
            if (!explicitLocks
                    && locksTitleHit(s.titleAr)) {
                continue;
            }
            if (!explicitDoors
                    && doorsTitleHit(s.titleAr)) {
                continue;
            }
            if (!explicitWindows
                    && windowsTitleHit(s.titleAr)) {
                continue;
            }
            if (!explicitMirrors
                    && mirrorsTitleHit(s.titleAr)) {
                continue;
            }
            if (!explicitCurtains
                    && curtainsTitleHit(s.titleAr)) {
                continue;
            }
            if (!explicitSofas
                    && sofasTitleHit(s.titleAr)) {
                continue;
            }
            if (!explicitChairs
                    && chairsTitleHit(s.titleAr)) {
                continue;
            }
            if (!explicitBeds
                    && bedsTitleHit(s.titleAr)) {
                continue;
            }
            if (!explicitTables
                    && tablesTitleHit(s.titleAr)) {
                continue;
            }
            Song copy = new Song(s.id,
                    familyCleanTitle(s.titleAr), s.channel,
                    s.durationSec);
            copy.hits = s.hits;
            copy.versions = s.versions;
            transformed.add(copy);
            original.put(copy, s);
        }
        for (Song kept : Logic.arabicOnly(transformed,
                sanAr, sanRaw)) {
            Song s = original.get(kept);
            if (s != null && !out.contains(s)) out.add(s);
        }
        // בקשה מפורשת בין־כתבית: כותרת משפחה בעברית
        // לשאילתה לטינית נופלת רק על רלוונטיות־כתב ב־
        // Logic, אף שהצורה הקנונית משותפת. הצלה צרה: רק
        // משפחה מפורשת, בלי שום רעש אחר בכותרת.
        if (explicitShoes || explicitBags || explicitWatch
                || explicitHat || explicitShirt
                || explicitDress || explicitPants
                || explicitCoat || explicitScarf
                || explicitGloves || explicitSocks
                || explicitBelts || explicitTies
                || explicitWallets || explicitJewelry
                || explicitChainJewelry
                || explicitUmbrella
                || explicitMakeup
                || explicitMagnet
                || explicitCandle
                || explicitCandlestick
                || explicitLamp
                || explicitFlashlight
                || explicitKeys
                || explicitLocks
                || explicitDoors
                || explicitWindows
                || explicitMirrors
                || explicitCurtains
                || explicitSofas
                || explicitChairs
                || explicitBeds
                || explicitTables) {
            java.util.Set<String> queryTokens =
                    new java.util.HashSet<>();
            for (String tok : familySanitizeQuery(queryAll)
                    .toLowerCase().split("\\s+")) {
                String key = Logic.normalizeArabicKey(tok);
                queryTokens.add(key.isEmpty() ? tok : key);
            }
            for (Song copy : transformed) {
                Song s = original.get(copy);
                if (s == null || out.contains(s)
                        || !familyTitleHit(s.titleAr)) {
                    continue;
                }
                if (Logic.playlistNoiseTitle(copy.titleAr,
                        sanAr + " " + sanRaw)
                        || Logic.romanticFraming(
                                copy.titleAr)) {
                    continue;
                }
                boolean overlap = false;
                for (String tok : familySanitizeQuery(
                        copy.titleAr).toLowerCase()
                        .split("\\s+")) {
                    String key = Logic.normalizeArabicKey(tok);
                    if (queryTokens.contains(
                            key.isEmpty() ? tok : key)) {
                        overlap = true; break;
                    }
                }
                if (overlap) out.add(s);
            }
        }
        return out;
    }

    static java.util.List<Song> bagsArabicOnly(
            java.util.List<Song> in, String arabicQuery,
            String rawQuery) {
        return familyArabicOnly(in, arabicQuery, rawQuery);
    }

    static int familyAwareScore(Song s, String arabicQuery,
                                String rawQuery) {
        if (s == null) return -100;
        String queryAll = (arabicQuery == null ? ""
                : arabicQuery) + " "
                + (rawQuery == null ? "" : rawQuery);
        if (!shoesExplicitQuery(queryAll)
                && shoesTitleHit(s.titleAr)) {
            return -100;
        }
        if (!bagsExplicitQuery(queryAll)
                && bagsTitleHit(s.titleAr)) {
            return -100;
        }
        if (!(watchExplicitQuery(queryAll)
                    && !watchSongOnlyQuery(rawQuery))
                && watchTitleHit(s.titleAr)) {
            return -100;
        }
        if (!(hatExplicitQuery(queryAll)
                    && !hatSongOnlyQuery(rawQuery))
                && hatTitleHit(s.titleAr)) {
            return -100;
        }
        if (!(shirtExplicitQuery(queryAll)
                    && !shirtSongOnlyQuery(rawQuery))
                && shirtTitleHit(s.titleAr)) {
            return -100;
        }
        if (!(dressExplicitQuery(queryAll)
                    && !dressSongOnlyQuery(rawQuery))
                && dressTitleHit(s.titleAr)) {
            return -100;
        }
        if (!pantsExplicitQuery(queryAll)
                && pantsTitleHit(s.titleAr)) {
            return -100;
        }
        if (!(coatExplicitQuery(queryAll)
                    && !coatSongOnlyQuery(rawQuery))
                && coatTitleHit(s.titleAr)) {
            return -100;
        }
        if (!(scarfExplicitQuery(queryAll)
                    && !scarfSongOnlyQuery(rawQuery))
                && scarfTitleHit(s.titleAr)) {
            return -100;
        }
        if (!glovesExplicitQuery(queryAll)
                && glovesTitleHit(s.titleAr)) {
            return -100;
        }
        if (!socksExplicitQuery(queryAll)
                && socksTitleHit(s.titleAr)) {
            return -100;
        }
        if (!beltsExplicitQuery(queryAll)
                && beltsTitleHit(s.titleAr)) {
            return -100;
        }
        if (!(tiesExplicitQuery(queryAll)
                    && !tiesSongOnlyQuery(rawQuery))
                && tiesTitleHit(s.titleAr)) {
            return -100;
        }
        if (!walletsExplicitQuery(queryAll)
                && walletsTitleHit(s.titleAr)) {
            return -100;
        }
        if (!(jewelryExplicitQuery(queryAll)
                    && !jewelrySongOnlyQuery(rawQuery))
                && jewelryTitleHit(s.titleAr)) {
            return -100;
        }
        if (!(chainJewelryExplicitQuery(queryAll)
                    && !chainJewelrySongOnlyQuery(rawQuery))
                && chainJewelryTitleHit(s.titleAr)) {
            return -100;
        }
        if (!(umbrellaExplicitQuery(queryAll)
                    && !umbrellaSongOnlyQuery(rawQuery))
                && umbrellaTitleHit(s.titleAr)) {
            return -100;
        }
        if (!(makeupExplicitQuery(queryAll)
                    && !makeupSongOnlyQuery(rawQuery))
                && makeupTitleHit(s.titleAr)) {
            return -100;
        }
        if (!magnetExplicitQuery(queryAll)
                && magnetTitleHit(s.titleAr)) {
            return -100;
        }
        if (!(candleExplicitQuery(queryAll)
                    && !candleSongOnlyQuery(rawQuery))
                && candleTitleHit(s.titleAr)) {
            return -100;
        }
        if (!(candlestickExplicitQuery(queryAll)
                    && !candlestickSongOnlyQuery(rawQuery))
                && candlestickTitleHit(s.titleAr)
                && !(lampStandExplicitQuery(queryAll)
                    && !lampSongOnlyQuery(rawQuery)
                    && candlestickHolderOnlyHit(
                        s.titleAr))) {
            return -100;
        }
        if (!(lampExplicitQuery(queryAll)
                    && !lampSongOnlyQuery(rawQuery))
                && lampTitleHit(s.titleAr)) {
            return -100;
        }
        if (!(flashlightExplicitQuery(queryAll)
                    && !flashlightSongOnlyQuery(rawQuery))
                && flashlightTitleHit(s.titleAr)) {
            return -100;
        }
        if (!(keysExplicitQuery(queryAll)
                    && !keysSongOnlyQuery(rawQuery))
                && keysTitleHit(s.titleAr)) {
            return -100;
        }
        if (!(locksExplicitQuery(queryAll)
                    && !locksSongOnlyQuery(rawQuery))
                && locksTitleHit(s.titleAr)) {
            return -100;
        }
        if (!(doorsExplicitQuery(queryAll)
                    && !doorsSongOnlyQuery(rawQuery))
                && doorsTitleHit(s.titleAr)) {
            return -100;
        }
        if (!(windowsExplicitQuery(queryAll)
                    && !windowsSongOnlyQuery(rawQuery))
                && windowsTitleHit(s.titleAr)) {
            return -100;
        }
        if (!(mirrorsExplicitQuery(queryAll)
                    && !mirrorsSongOnlyQuery(rawQuery))
                && mirrorsTitleHit(s.titleAr)) {
            return -100;
        }
        if (!(curtainsExplicitQuery(queryAll)
                    && !curtainsSongOnlyQuery(rawQuery))
                && curtainsTitleHit(s.titleAr)) {
            return -100;
        }
        if (!(sofasExplicitQuery(queryAll)
                    && !sofasSongOnlyQuery(rawQuery))
                && sofasTitleHit(s.titleAr)) {
            return -100;
        }
        if (!(chairsExplicitQuery(queryAll)
                    && !chairsSongOnlyQuery(rawQuery))
                && chairsTitleHit(s.titleAr)) {
            return -100;
        }
        if (!(bedsExplicitQuery(queryAll)
                    && !bedsSongOnlyQuery(rawQuery))
                && bedsTitleHit(s.titleAr)) {
            return -100;
        }
        if (!(tablesExplicitQuery(queryAll)
                    && !tablesSongOnlyQuery(rawQuery))
                && tablesTitleHit(s.titleAr)) {
            return -100;
        }
        Song copy = new Song(s.id,
                familyCleanTitle(s.titleAr), s.channel,
                s.durationSec);
        copy.hits = s.hits;
        copy.versions = s.versions;
        return Logic.arabicSongScore(copy,
                familySanitizeQuery(arabicQuery),
                familySanitizeQuery(rawQuery));
    }

    static int bagsAwareScore(Song s, String arabicQuery,
                              String rawQuery) {
        return familyAwareScore(s, arabicQuery, rawQuery);
    }

    /** הצעות אחידות: משפחה בלי בקשה נחתכת, בקשה
        מפורשת שומרת גם صورة X, קרדיט־עיצוב עובר, ורעש
        אחר (כולל תמונות/עיצוב בלבד והמשפחות האחרות)
        עדיין נחתך. */
    static java.util.List<String> familyCleanSuggestions(
            java.util.List<String> raw, String query) {
        java.util.List<String> out = new ArrayList<>();
        if (raw == null) return out;
        boolean explicitShoes = shoesExplicitQuery(query);
        boolean explicitBags = bagsExplicitQuery(query);
        boolean explicitWatch = watchExplicitQuery(query)
                && !watchSongOnlyQuery(query);
        boolean explicitHat = hatExplicitQuery(query)
                && !hatSongOnlyQuery(query);
        boolean explicitShirt = shirtExplicitQuery(query)
                && !shirtSongOnlyQuery(query);
        boolean explicitDress = dressExplicitQuery(query)
                && !dressSongOnlyQuery(query);
        boolean explicitPants = pantsExplicitQuery(query);
        boolean explicitCoat = coatExplicitQuery(query)
                && !coatSongOnlyQuery(query);
        boolean explicitScarf = scarfExplicitQuery(query)
                && !scarfSongOnlyQuery(query);
        boolean explicitGloves = glovesExplicitQuery(query);
        boolean explicitSocks = socksExplicitQuery(query);
        boolean explicitBelts = beltsExplicitQuery(query);
        boolean explicitTies = tiesExplicitQuery(query)
                && !tiesSongOnlyQuery(query);
        boolean explicitWallets =
                walletsExplicitQuery(query);
        boolean explicitJewelry =
                jewelryExplicitQuery(query)
                && !jewelrySongOnlyQuery(query);
        boolean explicitChainJewelry =
                chainJewelryExplicitQuery(query)
                && !chainJewelrySongOnlyQuery(query);
        boolean explicitUmbrella =
                umbrellaExplicitQuery(query)
                && !umbrellaSongOnlyQuery(query);
        boolean explicitMakeup =
                makeupExplicitQuery(query)
                && !makeupSongOnlyQuery(query);
        boolean explicitMagnet =
                magnetExplicitQuery(query);
        boolean explicitCandle =
                candleExplicitQuery(query)
                && !candleSongOnlyQuery(query);
        boolean explicitCandlestick =
                candlestickExplicitQuery(query)
                && !candlestickSongOnlyQuery(query);
        boolean explicitLamp =
                lampExplicitQuery(query)
                && !lampSongOnlyQuery(query);
        boolean explicitLampStand =
                lampStandExplicitQuery(query)
                && !lampSongOnlyQuery(query);
        boolean explicitFlashlight =
                flashlightExplicitQuery(query)
                && !flashlightSongOnlyQuery(query);
        boolean explicitKeys =
                keysExplicitQuery(query)
                && !keysSongOnlyQuery(query);
        boolean explicitLocks =
                locksExplicitQuery(query)
                && !locksSongOnlyQuery(query);
        boolean explicitDoors =
                doorsExplicitQuery(query)
                && !doorsSongOnlyQuery(query);
        boolean explicitWindows =
                windowsExplicitQuery(query)
                && !windowsSongOnlyQuery(query);
        boolean explicitMirrors =
                mirrorsExplicitQuery(query)
                && !mirrorsSongOnlyQuery(query);
        boolean explicitCurtains =
                curtainsExplicitQuery(query)
                && !curtainsSongOnlyQuery(query);
        boolean explicitSofas =
                sofasExplicitQuery(query)
                && !sofasSongOnlyQuery(query);
        boolean explicitChairs =
                chairsExplicitQuery(query)
                && !chairsSongOnlyQuery(query);
        boolean explicitBeds =
                bedsExplicitQuery(query)
                && !bedsSongOnlyQuery(query);
        boolean explicitTables =
                tablesExplicitQuery(query)
                && !tablesSongOnlyQuery(query);
        String sanQuery = familySanitizeQuery(query);
        java.util.List<String> pool = new ArrayList<>();
        java.util.Set<String> rescue =
                new java.util.HashSet<>();
        for (String t : raw) {
            if (t == null) continue;
            boolean shoes = shoesTitleHit(t);
            boolean bags = bagsTitleHit(t);
            boolean watch = watchTitleHit(t);
            boolean hat = hatTitleHit(t);
            boolean shirt = shirtTitleHit(t);
            boolean dress = dressTitleHit(t);
            boolean pants = pantsTitleHit(t);
            boolean coat = coatTitleHit(t);
            boolean scarf = scarfTitleHit(t);
            boolean gloves = glovesTitleHit(t);
            boolean socks = socksTitleHit(t);
            boolean belts = beltsTitleHit(t);
            boolean ties = tiesTitleHit(t);
            boolean wallets = walletsTitleHit(t);
            boolean jewelry = jewelryTitleHit(t);
            boolean chainJewelry =
                    chainJewelryTitleHit(t);
            boolean umbrella = umbrellaTitleHit(t);
            boolean makeup = makeupTitleHit(t);
            boolean magnet = magnetTitleHit(t);
            boolean candle = candleTitleHit(t);
            boolean candlestick =
                    candlestickTitleHit(t);
            boolean lamp = lampTitleHit(t);
            boolean flashlight =
                    flashlightTitleHit(t);
            boolean keys = keysTitleHit(t);
            boolean locks = locksTitleHit(t);
            boolean doors = doorsTitleHit(t);
            boolean windows = windowsTitleHit(t);
            boolean mirrors = mirrorsTitleHit(t);
            boolean curtains = curtainsTitleHit(t);
            boolean sofas = sofasTitleHit(t);
            boolean chairs = chairsTitleHit(t);
            boolean beds = bedsTitleHit(t);
            boolean tables = tablesTitleHit(t);
            // צירוף־שיר איפור (بدون مكياج/בלי איפור)
            // אינו רעש, אבל مكياج עצמו רעש ב־Logic
            // וההצעה הייתה נחתכת שם בלי הצלה כאן.
            boolean makeupSong = !makeup
                    && makeupSongPhraseHit(t);
            // צירוף־שיר נרות (ضوء الشمعة/candlelight/
            // לאור הנרות) אינו רעש ומוצל כאן כשאין
            // רעש אחר בכותרת.
            boolean candleSong = !candle
                    && candleSongPhraseHit(t);
            // צירוף־שיר פמוטים (صانع الشمعدان/
            // candlestick maker/יצרן פמוטים) אינו
            // רעש ומוצל כאן כשאין רעש אחר בכותרת.
            boolean candlestickSong = !candlestick
                    && candlestickSongPhraseHit(t);
            // צירוף־שיר מנורה (نور المصباح/lamp
            // light/אור המנורה) אינו רעש ומוצל
            // כאן כשאין רעש אחר בכותרת.
            boolean lampSong = !lamp
                    && lampSongPhraseHit(t);
            // צירוף־שיר פנסים (ضوء الكشاف/
            // flashlight song/אור הפנס/torch song)
            // אינו רעש ומוצל כאן כשאין רעש אחר
            boolean flashlightSong = !flashlight
                    && flashlightSongPhraseHit(t);
            // צירוף־שיר מפתחות (مفتاح القلب/key
            // to my heart/מפתח הלב) אינו רעש
            // ומוצל כאן כשאין רעש אחר בכותרת
            boolean keysSong = !keys
                    && keysSongPhraseHit(t);
            // צירוף־שיר מנעולים (قفل القلب/lock
            // my heart/heart lock/מנעול הלב/
            // مقفول/locked) אינו רעש ומוצל כאן
            // כשאין רעש אחר בכותרת
            boolean locksSong = !locks
                    && locksSongPhraseHit(t);
            boolean doorsSong = !doors
                    && doorsSongPhraseHit(t);
            boolean windowsSong = !windows
                    && windowsSongPhraseHit(t);
            boolean mirrorsSong = !mirrors
                    && mirrorsSongPhraseHit(t);
            boolean curtainsSong = !curtains
                    && curtainsSongPhraseHit(t);
            boolean sofasSong = !sofas
                    && sofasSongPhraseHit(t);
            boolean chairsSong = !chairs
                    && chairsSongPhraseHit(t);
            boolean bedsSong = !beds
                    && bedsSongPhraseHit(t);
            boolean tablesSong = !tables
                    && tablesSongPhraseHit(t);
            boolean creditOnly = !shoes && !bags && !watch
                    && !hat && !shirt && !dress && !pants
                    && !coat && !scarf && !gloves && !socks
                    && !belts && !ties && !wallets
                    && !jewelry && !chainJewelry
                    && !umbrella && !makeup && !magnet
                    && !candle && !candlestick && !lamp
                    && !flashlight && !keys && !locks
                    && !doors && !windows && !mirrors
                    && !curtains && !sofas && !chairs
                    && !beds && !tables
                    && familyBaseHit(t);
            if (shoes && !explicitShoes) continue;
            if (bags && !explicitBags) continue;
            if (watch && !explicitWatch) continue;
            if (hat && !explicitHat) continue;
            if (shirt && !explicitShirt) continue;
            if (dress && !explicitDress) continue;
            if (pants && !explicitPants) continue;
            if (coat && !explicitCoat) continue;
            if (scarf && !explicitScarf) continue;
            if (gloves && !explicitGloves) continue;
            if (socks && !explicitSocks) continue;
            if (belts && !explicitBelts) continue;
            if (ties && !explicitTies) continue;
            if (wallets && !explicitWallets) continue;
            if (jewelry && !explicitJewelry) continue;
            if (chainJewelry && !explicitChainJewelry) {
                continue;
            }
            if (umbrella && !explicitUmbrella) continue;
            if (makeup && !explicitMakeup) continue;
            if (magnet && !explicitMagnet) continue;
            if (candle && !explicitCandle) continue;
            if (candlestick && !explicitCandlestick
                    && !(explicitLampStand
                        && candlestickHolderOnlyHit(t))) {
                continue;
            }
            if (lamp && !explicitLamp) continue;
            if (flashlight && !explicitFlashlight) {
                continue;
            }
            if (keys && !explicitKeys) {
                continue;
            }
            if (locks && !explicitLocks) {
                continue;
            }
            if (doors && !explicitDoors) {
                continue;
            }
            if (windows && !explicitWindows) {
                continue;
            }
            if (mirrors && !explicitMirrors) {
                continue;
            }
            if (curtains && !explicitCurtains) {
                continue;
            }
            if (sofas && !explicitSofas) {
                continue;
            }
            if (chairs && !explicitChairs) {
                continue;
            }
            if (beds && !explicitBeds) {
                continue;
            }
            if (tables && !explicitTables) {
                continue;
            }
            if ((shoes && explicitShoes)
                    || (bags && explicitBags)
                    || (watch && explicitWatch)
                    || (hat && explicitHat)
                    || (shirt && explicitShirt)
                    || (dress && explicitDress)
                    || (pants && explicitPants)
                    || (coat && explicitCoat)
                    || (scarf && explicitScarf)
                    || (gloves && explicitGloves)
                    || (socks && explicitSocks)
                    || (belts && explicitBelts)
                    || (ties && explicitTies)
                    || (wallets && explicitWallets)
                    || (jewelry && explicitJewelry)
                    || (chainJewelry
                        && explicitChainJewelry)
                    || (umbrella && explicitUmbrella)
                    || (makeup && explicitMakeup)
                    || (magnet && explicitMagnet)
                    || (candle && explicitCandle)
                    || (candlestick
                        && explicitCandlestick)
                    || (lamp && explicitLamp)
                    || (flashlight
                        && explicitFlashlight)
                    || (keys && explicitKeys)
                    || (locks && explicitLocks)
                    || (doors && explicitDoors)
                    || (windows && explicitWindows)
                    || (mirrors && explicitMirrors)
                    || (curtains && explicitCurtains)
                    || (sofas && explicitSofas)
                    || (chairs && explicitChairs)
                    || (beds && explicitBeds)
                    || (tables && explicitTables)
                    || (candlestick && explicitLampStand
                        && candlestickHolderOnlyHit(t))
                    || makeupSong
                    || candleSong
                    || candlestickSong
                    || lampSong
                    || flashlightSong
                    || keysSong
                    || locksSong
                    || doorsSong
                    || windowsSong
                    || mirrorsSong
                    || curtainsSong
                    || sofasSong
                    || chairsSong
                    || bedsSong
                    || tablesSong
                    || creditOnly) {
                String clean = familyCleanTitle(t);
                if (!Logic.playlistNoiseTitle(clean, sanQuery)
                        && !Logic.romanticFraming(clean)) {
                    rescue.add(t);
                }
            } else {
                pool.add(t);
            }
        }
        java.util.Set<String> cleaned =
                new java.util.HashSet<>(
                        Logic.cleanSuggestions(pool, sanQuery));
        java.util.Set<String> seen =
                new java.util.HashSet<>();
        for (String t : raw) {
            if (t == null) continue;
            String v = t.trim().replaceAll("\\s+", " ");
            if (!rescue.contains(t) && !cleaned.contains(t)
                    && !cleaned.contains(v)) {
                continue;
            }
            if (v.equalsIgnoreCase(
                    query == null ? "" : query.trim())) {
                continue;
            }
            String key = Logic.normalizeArabicKey(v);
            if (key.isEmpty()) key = v.toLowerCase();
            if (!seen.add(key)) continue;
            out.add(v);
            if (out.size() >= 8) break;
        }
        return out;
    }

    static java.util.List<String> bagsCleanSuggestions(
            java.util.List<String> raw, String query) {
        return familyCleanSuggestions(raw, query);
    }

    /** אלבום/רשימה אחידים: קרדיט־עיצוב באלבום אמיתי
        עובר, רעש אחר והמשפחות הלא־מפורשות נדחות. */
    static boolean familyPlaylistNoise(String title,
                                       String query) {
        if (shoesNoiseHit(title, query)) return true;
        if (bagsNoiseHit(title, query)) return true;
        if (watchTitleHit(title)
                && !(watchExplicitQuery(query)
                    && !watchSongOnlyQuery(query))) {
            return true;
        }
        if (hatNoiseHit(title, query)) return true;
        if (shirtNoiseHit(title, query)) return true;
        if (dressNoiseHit(title, query)) return true;
        if (pantsNoiseHit(title, query)) return true;
        if (coatNoiseHit(title, query)) return true;
        if (scarfNoiseHit(title, query)) return true;
        if (glovesNoiseHit(title, query)) return true;
        if (socksNoiseHit(title, query)) return true;
        if (beltsNoiseHit(title, query)) return true;
        if (tiesNoiseHit(title, query)) return true;
        if (walletsNoiseHit(title, query)) return true;
        if (jewelryNoiseHit(title, query)) return true;
        if (chainJewelryNoiseHit(title, query)) {
            return true;
        }
        if (umbrellaNoiseHit(title, query)) return true;
        if (makeupNoiseHit(title, query)) return true;
        if (magnetNoiseHit(title, query)) return true;
        if (candleNoiseHit(title, query)) return true;
        if (candlestickNoiseHit(title, query)
                && !(lampStandExplicitQuery(query)
                    && !lampSongOnlyQuery(query)
                    && candlestickHolderOnlyHit(title))) {
            return true;
        }
        if (lampNoiseHit(title, query)) return true;
        if (flashlightNoiseHit(title, query)) {
            return true;
        }
        if (keysNoiseHit(title, query)) {
            return true;
        }
        if (locksNoiseHit(title, query)) {
            return true;
        }
        if (doorsNoiseHit(title, query)) {
            return true;
        }
        if (windowsNoiseHit(title, query)) {
            return true;
        }
        if (mirrorsNoiseHit(title, query)) {
            return true;
        }
        if (curtainsNoiseHit(title, query)) {
            return true;
        }
        if (sofasNoiseHit(title, query)) {
            return true;
        }
        if (chairsNoiseHit(title, query)) {
            return true;
        }
        if (bedsNoiseHit(title, query)) {
            return true;
        }
        if (tablesNoiseHit(title, query)) {
            return true;
        }
        return Logic.playlistNoiseTitle(
                familyCleanTitle(title),
                familySanitizeQuery(query));
    }

    static boolean bagsPlaylistNoise(String title,
                                     String query) {
        return familyPlaylistNoise(title, query);
    }

    static boolean familyPlaylistBelongs(String title,
            String uploader, String artistAr, String artistHe,
            boolean explicitShoes, boolean explicitBags,
            boolean explicitWatch, boolean explicitHat,
            boolean explicitShirt, boolean explicitDress,
            boolean explicitPants, boolean explicitCoat,
            boolean explicitScarf, boolean explicitGloves,
            boolean explicitSocks, boolean explicitBelts,
            boolean explicitTies,
            boolean explicitWallets,
            boolean explicitJewelry,
            boolean explicitChainJewelry,
            boolean explicitUmbrella,
            boolean explicitMakeup,
            boolean explicitMagnet,
            boolean explicitCandle,
            boolean explicitCandlestick,
            boolean explicitLamp,
            boolean explicitLampStand,
            boolean explicitFlashlight,
            boolean explicitKeys,
            boolean explicitLocks,
            boolean explicitDoors,
            boolean explicitWindows,
            boolean explicitMirrors,
            boolean explicitCurtains,
            boolean explicitSofas,
            boolean explicitChairs,
            boolean explicitBeds,
            boolean explicitTables) {
        if (!explicitShoes && shoesTitleHit(title)) {
            return false;
        }
        if (!explicitBags && bagsTitleHit(title)) {
            return false;
        }
        if (!explicitWatch && watchTitleHit(title)) {
            return false;
        }
        if (!explicitHat && hatTitleHit(title)) {
            return false;
        }
        if (!explicitShirt && shirtTitleHit(title)) {
            return false;
        }
        if (!explicitDress && dressTitleHit(title)) {
            return false;
        }
        if (!explicitPants && pantsTitleHit(title)) {
            return false;
        }
        if (!explicitCoat && coatTitleHit(title)) {
            return false;
        }
        if (!explicitScarf && scarfTitleHit(title)) {
            return false;
        }
        if (!explicitGloves && glovesTitleHit(title)) {
            return false;
        }
        if (!explicitSocks && socksTitleHit(title)) {
            return false;
        }
        if (!explicitBelts && beltsTitleHit(title)) {
            return false;
        }
        if (!explicitTies && tiesTitleHit(title)) {
            return false;
        }
        if (!explicitWallets && walletsTitleHit(title)) {
            return false;
        }
        if (!explicitJewelry && jewelryTitleHit(title)) {
            return false;
        }
        if (!explicitChainJewelry
                && chainJewelryTitleHit(title)) {
            return false;
        }
        if (!explicitUmbrella
                && umbrellaTitleHit(title)) {
            return false;
        }
        if (!explicitMakeup
                && makeupTitleHit(title)) {
            return false;
        }
        if (!explicitMagnet
                && magnetTitleHit(title)) {
            return false;
        }
        if (!explicitCandle
                && candleTitleHit(title)) {
            return false;
        }
        if (!explicitCandlestick
                && candlestickTitleHit(title)
                && !(explicitLampStand
                    && candlestickHolderOnlyHit(title))) {
            return false;
        }
        if (!explicitLamp && lampTitleHit(title)) {
            return false;
        }
        if (!explicitFlashlight
                && flashlightTitleHit(title)) {
            return false;
        }
        if (!explicitKeys && keysTitleHit(title)) {
            return false;
        }
        if (!explicitLocks && locksTitleHit(title)) {
            return false;
        }
        if (!explicitDoors && doorsTitleHit(title)) {
            return false;
        }
        if (!explicitWindows
                && windowsTitleHit(title)) {
            return false;
        }
        if (!explicitMirrors
                && mirrorsTitleHit(title)) {
            return false;
        }
        if (!explicitCurtains
                && curtainsTitleHit(title)) {
            return false;
        }
        if (!explicitSofas
                && sofasTitleHit(title)) {
            return false;
        }
        if (!explicitChairs
                && chairsTitleHit(title)) {
            return false;
        }
        if (!explicitBeds
                && bedsTitleHit(title)) {
            return false;
        }
        if (!explicitTables
                && tablesTitleHit(title)) {
            return false;
        }
        return Logic.playlistBelongsToArtist(
                familyCleanTitle(title), uploader,
                artistAr, artistHe);
    }

    // חתימה קודמת (עד מיטות): שולחנות אינם
    // מפורשים, ולכן כותרת שולחנות נדחית גם כאן.
    static boolean familyPlaylistBelongs(String title,
            String uploader, String artistAr, String artistHe,
            boolean explicitShoes, boolean explicitBags,
            boolean explicitWatch, boolean explicitHat,
            boolean explicitShirt, boolean explicitDress,
            boolean explicitPants, boolean explicitCoat,
            boolean explicitScarf, boolean explicitGloves,
            boolean explicitSocks, boolean explicitBelts,
            boolean explicitTies,
            boolean explicitWallets,
            boolean explicitJewelry,
            boolean explicitChainJewelry,
            boolean explicitUmbrella,
            boolean explicitMakeup,
            boolean explicitMagnet,
            boolean explicitCandle,
            boolean explicitCandlestick,
            boolean explicitLamp,
            boolean explicitLampStand,
            boolean explicitFlashlight,
            boolean explicitKeys,
            boolean explicitLocks,
            boolean explicitDoors,
            boolean explicitWindows,
            boolean explicitMirrors,
            boolean explicitCurtains,
            boolean explicitSofas,
            boolean explicitChairs,
            boolean explicitBeds) {
        return familyPlaylistBelongs(title, uploader,
                artistAr, artistHe, explicitShoes,
                explicitBags, explicitWatch, explicitHat,
                explicitShirt, explicitDress, explicitPants,
                explicitCoat, explicitScarf, explicitGloves,
                explicitSocks, explicitBelts, explicitTies,
                explicitWallets, explicitJewelry,
                explicitChainJewelry, explicitUmbrella,
                explicitMakeup, explicitMagnet,
                explicitCandle, explicitCandlestick,
                explicitLamp, explicitLampStand,
                explicitFlashlight, explicitKeys,
                explicitLocks, explicitDoors,
                explicitWindows, explicitMirrors,
                explicitCurtains, explicitSofas,
                explicitChairs, explicitBeds, false);
    }

    // חתימה קודמת (עד כיסאות): מיטות אינן
    // מפורשות, ולכן כותרת מיטות נדחית גם כאן.
    static boolean familyPlaylistBelongs(String title,
            String uploader, String artistAr, String artistHe,
            boolean explicitShoes, boolean explicitBags,
            boolean explicitWatch, boolean explicitHat,
            boolean explicitShirt, boolean explicitDress,
            boolean explicitPants, boolean explicitCoat,
            boolean explicitScarf, boolean explicitGloves,
            boolean explicitSocks, boolean explicitBelts,
            boolean explicitTies,
            boolean explicitWallets,
            boolean explicitJewelry,
            boolean explicitChainJewelry,
            boolean explicitUmbrella,
            boolean explicitMakeup,
            boolean explicitMagnet,
            boolean explicitCandle,
            boolean explicitCandlestick,
            boolean explicitLamp,
            boolean explicitLampStand,
            boolean explicitFlashlight,
            boolean explicitKeys,
            boolean explicitLocks,
            boolean explicitDoors,
            boolean explicitWindows,
            boolean explicitMirrors,
            boolean explicitCurtains,
            boolean explicitSofas,
            boolean explicitChairs) {
        return familyPlaylistBelongs(title, uploader,
                artistAr, artistHe, explicitShoes,
                explicitBags, explicitWatch, explicitHat,
                explicitShirt, explicitDress, explicitPants,
                explicitCoat, explicitScarf, explicitGloves,
                explicitSocks, explicitBelts, explicitTies,
                explicitWallets, explicitJewelry,
                explicitChainJewelry, explicitUmbrella,
                explicitMakeup, explicitMagnet,
                explicitCandle, explicitCandlestick,
                explicitLamp, explicitLampStand,
                explicitFlashlight, explicitKeys,
                explicitLocks, explicitDoors,
                explicitWindows, explicitMirrors,
                explicitCurtains, explicitSofas,
                explicitChairs, false);
    }

    static boolean familyPlaylistBelongs(String title,
            String uploader, String artistAr, String artistHe,
            boolean explicitShoes, boolean explicitBags,
            boolean explicitWatch, boolean explicitHat,
            boolean explicitShirt, boolean explicitDress,
            boolean explicitPants, boolean explicitCoat,
            boolean explicitScarf, boolean explicitGloves,
            boolean explicitSocks, boolean explicitBelts,
            boolean explicitTies,
            boolean explicitWallets,
            boolean explicitJewelry,
            boolean explicitChainJewelry,
            boolean explicitUmbrella,
            boolean explicitMakeup,
            boolean explicitMagnet,
            boolean explicitCandle,
            boolean explicitCandlestick,
            boolean explicitLamp,
            boolean explicitLampStand,
            boolean explicitFlashlight,
            boolean explicitKeys,
            boolean explicitLocks) {
        return familyPlaylistBelongs(title, uploader,
                artistAr, artistHe, explicitShoes,
                explicitBags, explicitWatch, explicitHat,
                explicitShirt, explicitDress, explicitPants,
                explicitCoat, explicitScarf, explicitGloves,
                explicitSocks, explicitBelts, explicitTies,
                explicitWallets, explicitJewelry,
                explicitChainJewelry, explicitUmbrella,
                explicitMakeup, explicitMagnet,
                explicitCandle, explicitCandlestick,
                explicitLamp, explicitLampStand,
                explicitFlashlight, explicitKeys,
                explicitLocks, false, false, false, false,
                false, false);
    }

    static boolean familyPlaylistBelongs(String title,
            String uploader, String artistAr, String artistHe,
            boolean explicitShoes, boolean explicitBags,
            boolean explicitWatch, boolean explicitHat,
            boolean explicitShirt, boolean explicitDress,
            boolean explicitPants, boolean explicitCoat,
            boolean explicitScarf, boolean explicitGloves,
            boolean explicitSocks, boolean explicitBelts,
            boolean explicitTies,
            boolean explicitWallets,
            boolean explicitJewelry,
            boolean explicitChainJewelry,
            boolean explicitUmbrella,
            boolean explicitMakeup,
            boolean explicitMagnet,
            boolean explicitCandle,
            boolean explicitCandlestick,
            boolean explicitLamp,
            boolean explicitLampStand,
            boolean explicitFlashlight,
            boolean explicitKeys,
            boolean explicitLocks,
            boolean explicitDoors,
            boolean explicitWindows) {
        return familyPlaylistBelongs(title, uploader,
                artistAr, artistHe, explicitShoes,
                explicitBags, explicitWatch, explicitHat,
                explicitShirt, explicitDress, explicitPants,
                explicitCoat, explicitScarf, explicitGloves,
                explicitSocks, explicitBelts, explicitTies,
                explicitWallets, explicitJewelry,
                explicitChainJewelry, explicitUmbrella,
                explicitMakeup, explicitMagnet,
                explicitCandle, explicitCandlestick,
                explicitLamp, explicitLampStand,
                explicitFlashlight, explicitKeys,
                explicitLocks, explicitDoors,
                explicitWindows, false, false, false, false);
    }

    static boolean familyPlaylistBelongs(String title,
            String uploader, String artistAr, String artistHe,
            boolean explicitShoes, boolean explicitBags,
            boolean explicitWatch, boolean explicitHat,
            boolean explicitShirt, boolean explicitDress,
            boolean explicitPants, boolean explicitCoat,
            boolean explicitScarf, boolean explicitGloves,
            boolean explicitSocks, boolean explicitBelts,
            boolean explicitTies,
            boolean explicitWallets,
            boolean explicitJewelry,
            boolean explicitChainJewelry,
            boolean explicitUmbrella,
            boolean explicitMakeup,
            boolean explicitMagnet,
            boolean explicitCandle,
            boolean explicitCandlestick,
            boolean explicitLamp,
            boolean explicitLampStand,
            boolean explicitFlashlight,
            boolean explicitKeys,
            boolean explicitLocks,
            boolean explicitDoors) {
        return familyPlaylistBelongs(title, uploader,
                artistAr, artistHe, explicitShoes,
                explicitBags, explicitWatch, explicitHat,
                explicitShirt, explicitDress, explicitPants,
                explicitCoat, explicitScarf, explicitGloves,
                explicitSocks, explicitBelts, explicitTies,
                explicitWallets, explicitJewelry,
                explicitChainJewelry, explicitUmbrella,
                explicitMakeup, explicitMagnet,
                explicitCandle, explicitCandlestick,
                explicitLamp, explicitLampStand,
                explicitFlashlight, explicitKeys,
                explicitLocks, explicitDoors, false,
                false, false, false, false);
    }

    static boolean familyPlaylistBelongs(String title,
            String uploader, String artistAr, String artistHe,
            boolean explicitShoes, boolean explicitBags,
            boolean explicitWatch, boolean explicitHat,
            boolean explicitShirt, boolean explicitDress,
            boolean explicitPants, boolean explicitCoat,
            boolean explicitScarf, boolean explicitGloves,
            boolean explicitSocks, boolean explicitBelts,
            boolean explicitTies,
            boolean explicitWallets,
            boolean explicitJewelry,
            boolean explicitChainJewelry,
            boolean explicitUmbrella,
            boolean explicitMakeup,
            boolean explicitMagnet,
            boolean explicitCandle,
            boolean explicitCandlestick) {
        return familyPlaylistBelongs(title, uploader,
                artistAr, artistHe, explicitShoes,
                explicitBags, explicitWatch, explicitHat,
                explicitShirt, explicitDress, explicitPants,
                explicitCoat, explicitScarf, explicitGloves,
                explicitSocks, explicitBelts, explicitTies,
                explicitWallets, explicitJewelry,
                explicitChainJewelry, explicitUmbrella,
                explicitMakeup, explicitMagnet,
                explicitCandle, explicitCandlestick,
                false, false, false, false, false);
    }

    static boolean familyPlaylistBelongs(String title,
            String uploader, String artistAr, String artistHe,
            boolean explicitShoes, boolean explicitBags,
            boolean explicitWatch, boolean explicitHat,
            boolean explicitShirt, boolean explicitDress,
            boolean explicitPants, boolean explicitCoat,
            boolean explicitScarf, boolean explicitGloves,
            boolean explicitSocks, boolean explicitBelts,
            boolean explicitTies,
            boolean explicitWallets,
            boolean explicitJewelry,
            boolean explicitChainJewelry,
            boolean explicitUmbrella,
            boolean explicitMakeup,
            boolean explicitMagnet,
            boolean explicitCandle) {
        return familyPlaylistBelongs(title, uploader,
                artistAr, artistHe, explicitShoes,
                explicitBags, explicitWatch, explicitHat,
                explicitShirt, explicitDress, explicitPants,
                explicitCoat, explicitScarf, explicitGloves,
                explicitSocks, explicitBelts, explicitTies,
                explicitWallets, explicitJewelry,
                explicitChainJewelry, explicitUmbrella,
                explicitMakeup, explicitMagnet,
                explicitCandle, false);
    }

    static boolean familyPlaylistBelongs(String title,
            String uploader, String artistAr, String artistHe,
            boolean explicitShoes, boolean explicitBags,
            boolean explicitWatch, boolean explicitHat,
            boolean explicitShirt, boolean explicitDress,
            boolean explicitPants, boolean explicitCoat,
            boolean explicitScarf, boolean explicitGloves,
            boolean explicitSocks, boolean explicitBelts,
            boolean explicitTies,
            boolean explicitWallets,
            boolean explicitJewelry,
            boolean explicitChainJewelry,
            boolean explicitUmbrella,
            boolean explicitMakeup,
            boolean explicitMagnet) {
        return familyPlaylistBelongs(title, uploader,
                artistAr, artistHe, explicitShoes,
                explicitBags, explicitWatch, explicitHat,
                explicitShirt, explicitDress, explicitPants,
                explicitCoat, explicitScarf, explicitGloves,
                explicitSocks, explicitBelts, explicitTies,
                explicitWallets, explicitJewelry,
                explicitChainJewelry, explicitUmbrella,
                explicitMakeup, explicitMagnet, false);
    }

    static boolean bagsPlaylistBelongs(String title,
            String uploader, String artistAr, String artistHe,
            boolean explicitBags) {
        return familyPlaylistBelongs(title, uploader,
                artistAr, artistHe, false, explicitBags,
                false, false, false, false, false, false,
                false, false, false, false, false, false, false, false);
    }

    static boolean familyPlaylistBelongs(String title,
            String uploader, String artistAr, String artistHe,
            boolean explicitShoes, boolean explicitBags,
            boolean explicitWatch, boolean explicitHat,
            boolean explicitShirt, boolean explicitDress,
            boolean explicitPants, boolean explicitCoat,
            boolean explicitScarf, boolean explicitGloves,
            boolean explicitSocks, boolean explicitBelts,
            boolean explicitTies,
            boolean explicitWallets,
            boolean explicitJewelry,
            boolean explicitChainJewelry,
            boolean explicitUmbrella,
            boolean explicitMakeup) {
        return familyPlaylistBelongs(title, uploader,
                artistAr, artistHe, explicitShoes,
                explicitBags, explicitWatch, explicitHat,
                explicitShirt, explicitDress, explicitPants,
                explicitCoat, explicitScarf, explicitGloves,
                explicitSocks, explicitBelts, explicitTies,
                explicitWallets, explicitJewelry,
                explicitChainJewelry, explicitUmbrella,
                explicitMakeup, false);
    }

    static boolean familyPlaylistBelongs(String title,
            String uploader, String artistAr, String artistHe,
            boolean explicitShoes, boolean explicitBags,
            boolean explicitWatch, boolean explicitHat,
            boolean explicitShirt, boolean explicitDress,
            boolean explicitPants, boolean explicitCoat,
            boolean explicitScarf, boolean explicitGloves,
            boolean explicitSocks, boolean explicitBelts,
            boolean explicitTies,
            boolean explicitWallets,
            boolean explicitJewelry,
            boolean explicitChainJewelry,
            boolean explicitUmbrella) {
        return familyPlaylistBelongs(title, uploader,
                artistAr, artistHe, explicitShoes,
                explicitBags, explicitWatch, explicitHat,
                explicitShirt, explicitDress, explicitPants,
                explicitCoat, explicitScarf, explicitGloves,
                explicitSocks, explicitBelts, explicitTies,
                explicitWallets, explicitJewelry,
                explicitChainJewelry, explicitUmbrella,
                false);
    }

    static boolean familyPlaylistBelongs(String title,
            String uploader, String artistAr, String artistHe,
            boolean explicitShoes, boolean explicitBags,
            boolean explicitWatch, boolean explicitHat,
            boolean explicitShirt, boolean explicitDress,
            boolean explicitPants, boolean explicitCoat,
            boolean explicitScarf, boolean explicitGloves,
            boolean explicitSocks, boolean explicitBelts,
            boolean explicitTies,
            boolean explicitWallets,
            boolean explicitJewelry,
            boolean explicitChainJewelry) {
        return familyPlaylistBelongs(title, uploader,
                artistAr, artistHe, explicitShoes,
                explicitBags, explicitWatch, explicitHat,
                explicitShirt, explicitDress, explicitPants,
                explicitCoat, explicitScarf, explicitGloves,
                explicitSocks, explicitBelts, explicitTies,
                explicitWallets, explicitJewelry,
                explicitChainJewelry, false);
    }

    static void parseItems(Object data, Map<String, Song> into) {
        parseItems(data, into, (String) null);
    }
    static void parseItems(Object data, Map<String, Song> into,
                                   boolean countHits) {
        parseItems(data, into, countHits ? "exact" : null);
    }
    /** 49.4: hits רק ממקורות עצמאיים; צורת־ז'אנר לא הופכת
     *  שיר לא־קשור ל"רב־מקורי" בשער הרלוונטיות.
     *  53.7: תג־מקור (exact/lemnos/raw) — hits דטרמיניסטי
     *  בכל סדר הגעה, לא תלוי־תזמון. */
    static void parseItems(Object data, Map<String, Song> into,
                                   String sourceTag) {
        JSONArray items = null;
        if (data instanceof JSONObject) {
            JSONObject obj = (JSONObject) data;
            // מופע שמחזיר את אותן תוצאות תחת מפתח אחר
            // (relatedStreams/results/videos) לא נראה כ"אין
            // תוצאות" ומפעיל ניסיונות־חוזר מיותרים.
            items = obj.optJSONArray("items");
            if (items == null) items = obj.optJSONArray("relatedStreams");
            if (items == null) items = obj.optJSONArray("results");
            if (items == null) items = obj.optJSONArray("videos");
        } else if (data instanceof JSONArray) items = (JSONArray) data;
        if (items == null) return;
        // 51.0: כפילות באותה תגובה אינה מקור עצמאי — hits
        // עולה פעם אחת לכל תגובה/צורת חיפוש, לא לכל הופעה.
        java.util.Set<String> seenThisResponse =
                new java.util.HashSet<>();
        for (int i = 0; i < items.length(); i++) {
            JSONObject it = items.optJSONObject(i);
            if (it == null) continue;
            String type = it.optString("type", "");
            if (type.equalsIgnoreCase("playlist")
                    || type.equalsIgnoreCase("channel")) {
                continue;
            }
            // כל צורת שדה היא גיבוי לשנייה: מופע שמחזיר url
            // בלי מזהה פנימי אבל עם videoId לא מאבד את השיר,
            // וכותרת ב־name/snippet לא נזרקת כי אין title.
            String id = null, title = null, sub = "";
            long dur = 0;
            JSONObject idObj = it.optJSONObject("id");
            JSONObject sn = it.optJSONObject("snippet");
            if (idObj != null) id = idObj.optString("videoId");
            if (id == null || id.isEmpty()) {
                // 50.5: גם /shorts/ /live/ /embed/ youtu.be/
                id = Logic.videoIdFromUrl(it.optString("url"));
            }
            if (id == null || id.isEmpty()) {
                id = it.optString("videoId");
            }
            if (id == null || id.isEmpty()) {
                // מזהה כמחרוזת ישירה או ככתובת בשדה id עצמו
                String idStr = it.optString("id");
                id = Logic.validVideoId(idStr.trim()) ? idStr.trim()
                        : Logic.videoIdFromUrl(idStr);
            }
            // 50.9: כל מועמד מנורמל לפני בחירה: "null"/&nbsp;
            // אינם כותרת ולא חוסמים גיבוי תקין בשדה אחר.
            // הכותרת הטובה מבין השדות מנצחת, לא הראשונה:
            // snippet חתוך/לטיני לא חוסם כותרת ערבית מלאה,
            // וערוץ Topic גנרי לא חוסם שם זמר אמיתי.
            title = "";
            for (String cand : new String[]{
                    sn == null ? null : sn.optString("title"),
                    it.optString("title"), it.optString("name")}) {
                String clean = Logic.cleanSearchField(cand);
                if (!clean.isEmpty()) {
                    title = title.isEmpty() ? clean
                            : Logic.chooseBetterTitle(title, clean);
                }
            }
            sub = "";
            for (String cand : new String[]{
                    sn == null ? null : sn.optString("channelTitle"),
                    it.optString("uploaderName"),
                    it.optString("author"),
                    it.optString("channelTitle"),
                    it.optString("uploader")}) {
                String clean = Logic.cleanSearchField(cand);
                if (!clean.isEmpty()) {
                    sub = sub.isEmpty() ? clean
                            : Logic.chooseBetterChannel(sub, clean);
                }
            }
            // משך: שדה מפורש בשניות קודם, אחר כך duration
            // שיכול להיות mm:ss/ISO/מילישניות ממקור אחר.
            dur = Logic.durationFieldSec(it.optString("durationSec"));
            if (dur <= 0) {
                dur = Logic.durationFieldSec(
                        it.optString("lengthSeconds"));
            }
            if (dur <= 0) {
                dur = Logic.durationFieldSec(it.optString("duration"));
            }
            if (dur <= 0 && sn != null) {
                dur = Logic.durationFieldSec(sn.optString("duration"));
            }
            if (id == null || id.isEmpty() || title.isEmpty()) {
                continue;
            }
            dur = Math.max(0, dur); // משך שלילי = שידור חי, לא ידוע
            if (!id.matches("[A-Za-z0-9_-]{11}")) continue;
            Song old = into.get(id);
            if (old != null) {
                if (seenThisResponse.add(id)) {
                    old.noteHitSource(sourceTag);
                }
                old.enrichFrom(new Song(id, title, sub, dur));
                continue;
            }
            seenThisResponse.add(id);
            Song fresh = new Song(id, title, sub, dur);
            fresh.noteHitSource(sourceTag);
            into.put(id, fresh);
        }
    }

    /** חיפוש מקבילי בכמה מקורות, מיזוג וביטול כפילויות, כמו באתר. */
    static List<Song> search(String arabicQuery, String rawQuery, boolean dataSaver) {
        return searchFirst(arabicQuery, rawQuery, dataSaver).songs;
    }
    static List<Song> search(String arabicQuery, String rawQuery,
                             boolean dataSaver, SearchControl control) {
        return searchFirst(arabicQuery, rawQuery, dataSaver, null,
                control).songs;
    }

    /**
     * דף ראשון מכמה מקורות במקביל, עם אסימון המשך מהמקור העשיר ביותר —
     * בלי בקשות בדיקה כפולות אחר כך.
     */
    interface PartialResults {
        void onPartial(java.util.List<Song> songs);
    }

    static SearchPage searchFirst(String arabicQuery, String rawQuery,
                                  boolean dataSaver) {
        return searchFirst(arabicQuery, rawQuery, dataSaver, null);
    }

    static SearchPage searchFirst(String arabicQuery, String rawQuery,
                                  boolean dataSaver,
                                  PartialResults partial) {
        return searchFirst(arabicQuery, rawQuery, dataSaver, partial, null);
    }

    static SearchPage searchFirst(String arabicQuery, String rawQuery,
                                  boolean dataSaver,
                                  PartialResults partial,
                                  SearchControl callerControl) {
        if ((arabicQuery == null || arabicQuery.trim().isEmpty())
                && (rawQuery == null || rawQuery.trim().isEmpty())) {
            return new SearchPage();
        }
        // המרה לערבית ריקה (ספרות/סימנים) לא מחפשת שאילתה
        // ריקה בכל המופעים ומחזירה שירים לא קשורים: הצורה
        // המקורית שהוקלדה היא שאילתת החיפוש עצמה.
        if (arabicQuery == null || arabicQuery.trim().isEmpty()) {
            arabicQuery = rawQuery.trim();
        }
        // 58.1+...+58.8: בקשת נעליים/תיקים/שעונים/
        // כובעים/חולצות/שמלות/מכנסיים/מעילים מפורשת
        // מחפשת أحذية/حقائب/ساعة/قبعة/قميص/فستان/
        // بنطلون/معطف אמיתית, לא תעתיק מזויף
        // (شويس/هاندباج/واتتش/שעונيم/هات/كوبعيم/شيرت/
        // حولصوت/دريسسيس/شملوت/سكيرت/حصايت/بانتس/
        // مكنسييم/كوات/معيليم) בכל הצורות.
        arabicQuery = familyQueryToArabic(rawQuery, arabicQuery);
        final String searchQuery = arabicQuery;
        // דדליין מבטל רק את הריצה הזו, לא את בקרת הקורא
        // (דף זמר ממשיך לחיפוש גיבוי עם אותה בקרה).
        final SearchControl control = callerControl == null
                ? new SearchControl() : callerControl.child();
        final Map<String, Song> merged = new LinkedHashMap<>();
        final Map<String, String> tokens = new LinkedHashMap<>();
        final Map<String, Integer> counts = new LinkedHashMap<>();
        List<Callable<Void>> jobs = new ArrayList<>();
        // צורה אחת פעם אחת: כפילות לא שורפת חוט/דדליין
        java.util.Set<String> seenForms = new java.util.LinkedHashSet<>();
        if (arabicQuery != null) seenForms.add(arabicQuery.trim());
        if (rawQuery != null) seenForms.add(rawQuery.trim());
        int sources = dataSaver ? 4 : PIPED.length;
        // hits = כמה צורות/מקורות שונים מצאו את השיר, לא כמה
        // מופעי Piped החזירו אותה שאילתה מדויקת: כפילות מופעים
        // לא הופכת תוצאה לא־קשורה ל"רב־מקורית" בשער הרלוונטיות.
        for (int i = 0; i < Math.min(sources, PIPED.length); i++) {
            final String base = PIPED[i];
            jobs.add(() -> {
                String url = base + "/search?q=" + URLEncoder.encode(searchQuery, "UTF-8")
                        + "&filter=videos";
                JSONObject data = new JSONObject(get(url, 6000, control));
                Map<String, Song> into = new LinkedHashMap<>();
                parseItems(data, into);
                String next = data.optString("nextpage", "");
                synchronized (merged) {
                    for (Song s : into.values()) {
                        Song old = merged.get(s.id);
                        if (old != null) {
                            old.noteHitSource("exact");
                            old.enrichFrom(s);
                        } else {
                            s.noteHitSource("exact");
                            merged.put(s.id, s);
                        }
                    }
                    counts.put(base, into.size());
                    if (!next.isEmpty() && !"null".equals(next)) {
                        tokens.put(base + "\n" + searchQuery, next);
                    }
                }
                return null;
            });
        }
        jobs.add(() -> {
            String url = "https://yt.lemnoslife.com/noKey/search?part=snippet&q="
                    + URLEncoder.encode(searchQuery, "UTF-8");
            // מקור עצמאי בלי אסימון המשך: כשל מהיר מנוסה שוב
            // מיד, אחרת תוצאותיו הייחודיות אובדות גם ב"הצג עוד".
            long lemnosStart = System.currentTimeMillis();
            JSONObject data;
            try {
                data = new JSONObject(get(url, 6000, control));
            } catch (Exception first) {
                if (control.cancelled()
                        || System.currentTimeMillis() - lemnosStart
                                > 3000) throw first;
                data = new JSONObject(get(url, 4000, control));
            }
            synchronized (merged) {
                parseItems(data, merged, "lemnos");
            }
            return null;
        });
        // גם בחיסכון נתונים: הצורה המקורית שהוקלדה היא מקור אחד
        // נוסף בלבד, ותוצאה שכותרתה רק בעברית/לטינית לא אובדת.
        if (rawQuery != null && !rawQuery.equals(arabicQuery)) {
            jobs.add(() -> {
                String url = PIPED[0] + "/search?q=" + URLEncoder.encode(rawQuery, "UTF-8")
                        + "&filter=videos";
                JSONObject data = new JSONObject(get(url, 6000, control));
                String nx = data.optString("nextpage", "");
                synchronized (merged) { parseItems(data, merged, "raw"); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[0] + "\n" + rawQuery, nx); }
                return null;
            });
        }
        // כל צורת כתיב היא מקור נוסף: בלי ال, בלי همزة, ة/ه, ى/ي.
        // בחיסכון נתונים שתי הווריאציות הראשונות עדיין רצות:
        // חאלד בלי خالد מאבד את השיר הנכון. וריאציות לא סופרות
        // hits — אותה שאילתה בכתיב אחר אינה מקור עצמאי בשער.
        {
            java.util.List<String> variants = Logic.searchVariants(arabicQuery);
            int variantCap = dataSaver
                    ? Math.min(3, variants.size()) : variants.size();
            for (int vi = 1; vi < variantCap; vi++) {
                final String variant = variants.get(vi);
                if (!seenForms.add(variant.trim())) continue;
                final String base = PIPED[vi % PIPED.length];
                jobs.add(() -> {
                    String url = base + "/search?q="
                            + URLEncoder.encode(variant, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(base + "\n" + variant, nx); }
                    return null;
                });
            }
        }
        // גם צורת התעתיק העברי כמקור נוסף, בלי לאבד תוצאה
        if (!dataSaver) {
            String translitForm = Logic.searchTranslitForm(arabicQuery);
            if (!translitForm.isEmpty()
                    && !translitForm.equals(rawQuery)
                    && !translitForm.equals(arabicQuery)
                    && seenForms.add(translitForm.trim())) {
                jobs.add(() -> {
                    String url = PIPED[1 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(translitForm, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[1 % PIPED.length] + "\n" + translitForm, nx); }
                    return null;
                });
            }
        }
        // גם צורה נקייה בלי ניקוד וסימנים כמקור נוסף
        if (!dataSaver) {
            String cleanForm = Logic.searchCleanForm(arabicQuery);
            if (!cleanForm.isEmpty() && !cleanForm.equals(arabicQuery)
                    && !cleanForm.equals(rawQuery) && seenForms.add(cleanForm.trim())) {
                jobs.add(() -> {
                    String url = PIPED[2 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(cleanForm, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[2 % PIPED.length] + "\n" + cleanForm, nx); }
                    return null;
                });
            }
        }

        // גם צורה רופפת בלי אותיות כפולות כמקור נוסף
        if (!dataSaver) {
            String looseForm = Logic.searchLooseForm(arabicQuery);
            if (!looseForm.isEmpty() && !looseForm.equals(arabicQuery)
                    && !looseForm.equals(rawQuery) && seenForms.add(looseForm.trim())) {
                jobs.add(() -> {
                    String url = PIPED[3 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(looseForm, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[3 % PIPED.length] + "\n" + looseForm, nx); }
                    return null;
                });
            }
        }
        // גם צורת שיר בערבית כמקור נוסף
        if (!dataSaver) {
            String songForm = Logic.searchSongForm(arabicQuery);
            if (!songForm.isEmpty() && !songForm.equals(arabicQuery)
                    && !songForm.equals(rawQuery) && seenForms.add(songForm.trim())) {
                jobs.add(() -> {
                    String url = PIPED[4 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(songForm, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[4 % PIPED.length] + "\n" + songForm, nx); }
                    return null;
                });
            }
        }
        // גם צורת מילים בערבית כמקור נוסף
        if (!dataSaver) {
            String lyricsForm = Logic.searchLyricsForm(arabicQuery);
            if (!lyricsForm.isEmpty() && !lyricsForm.equals(arabicQuery)
                    && !lyricsForm.equals(rawQuery) && seenForms.add(lyricsForm.trim())) {
                jobs.add(() -> {
                    String url = PIPED[5 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(lyricsForm, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[5 % PIPED.length] + "\n" + lyricsForm, nx); }
                    return null;
                });
            }
        }
        // גם צורת הופעה חיה בערבית כמקור נוסף
        if (!dataSaver) {
            String liveForm = Logic.searchLiveForm(arabicQuery);
            if (!liveForm.isEmpty() && !liveForm.equals(arabicQuery)
                    && !liveForm.equals(rawQuery) && seenForms.add(liveForm.trim())) {
                jobs.add(() -> {
                    String url = PIPED[6 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(liveForm, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[6 % PIPED.length] + "\n" + liveForm, nx); }
                    return null;
                });
            }
        }
        // גם צורת אלבום בערבית כמקור נוסף
        if (!dataSaver) {
            String albumForm = Logic.searchAlbumForm(arabicQuery);
            if (!albumForm.isEmpty() && !albumForm.equals(arabicQuery)
                    && !albumForm.equals(rawQuery) && seenForms.add(albumForm.trim())) {
                jobs.add(() -> {
                    String url = PIPED[7 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(albumForm, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[7 % PIPED.length] + "\n" + albumForm, nx); }
                    return null;
                });
            }
        }
        // גם צורת רשימת שירים בערבית כמקור נוסף
        if (!dataSaver) {
            String playlistForm = Logic.searchPlaylistForm(arabicQuery);
            if (!playlistForm.isEmpty() && !playlistForm.equals(arabicQuery)
                    && !playlistForm.equals(rawQuery) && seenForms.add(playlistForm.trim())) {
                jobs.add(() -> {
                    String url = PIPED[8 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(playlistForm, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[8 % PIPED.length] + "\n" + playlistForm, nx); }
                    return null;
                });
            }
        }
        // גם צורת שמע בלבד בערבית כמקור נוסף
        if (!dataSaver) {
            String audioForm = Logic.searchAudioForm(arabicQuery);
            if (!audioForm.isEmpty() && !audioForm.equals(arabicQuery)
                    && !audioForm.equals(rawQuery) && seenForms.add(audioForm.trim())) {
                jobs.add(() -> {
                    String url = PIPED[9 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(audioForm, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[9 % PIPED.length] + "\n" + audioForm, nx); }
                    return null;
                });
            }
        }
        // גם צורת רשמי בערבית כמקור נוסף, מערוץ הזמר
        if (!dataSaver) {
            String officialForm = Logic.searchOfficialForm(arabicQuery);
            if (!officialForm.isEmpty() && !officialForm.equals(arabicQuery)
                    && !officialForm.equals(rawQuery) && seenForms.add(officialForm.trim())) {
                jobs.add(() -> {
                    String url = PIPED[10 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(officialForm, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[10 % PIPED.length] + "\n" + officialForm, nx); }
                    return null;
                });
            }
        }
        // גם צורת חדש בערבית כמקור נוסף, לביצועים חדשים
        if (!dataSaver) {
            String newForm = Logic.searchNewForm(arabicQuery);
            if (!newForm.isEmpty() && !newForm.equals(arabicQuery)
                    && !newForm.equals(rawQuery) && seenForms.add(newForm.trim())) {
                jobs.add(() -> {
                    String url = PIPED[11 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(newForm, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[11 % PIPED.length] + "\n" + newForm, nx); }
                    return null;
                });
            }
        }
        // גם צורת טרב בערבית כמקור נוסף, לביצועי קלאסיקה
        if (!dataSaver) {
            String tarabForm = Logic.searchTarabForm(arabicQuery);
            if (!tarabForm.isEmpty() && !tarabForm.equals(arabicQuery)
                    && !tarabForm.equals(rawQuery) && seenForms.add(tarabForm.trim())) {
                jobs.add(() -> {
                    String url = PIPED[12 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(tarabForm, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[12 % PIPED.length] + "\n" + tarabForm, nx); }
                    return null;
                });
            }
        }
        // גם צורת מואל בערבית כמקור נוסף, לביצועי מואל ומקאם
        if (!dataSaver) {
            String mawalForm = Logic.searchMawalForm(arabicQuery);
            if (!mawalForm.isEmpty() && !mawalForm.equals(arabicQuery)
                    && !mawalForm.equals(rawQuery) && seenForms.add(mawalForm.trim())) {
                jobs.add(() -> {
                    String url = PIPED[13 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(mawalForm, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[13 % PIPED.length] + "\n" + mawalForm, nx); }
                    return null;
                });
            }
        }

        // גם צורת קצידה בערבית כמקור נוסף, לביצועי קצידה ומקאם
        if (!dataSaver) {
            String qasidaForm = Logic.searchQasidaForm(arabicQuery);
            if (!qasidaForm.isEmpty() && !qasidaForm.equals(arabicQuery)
                    && !qasidaForm.equals(rawQuery) && seenForms.add(qasidaForm.trim())) {
                jobs.add(() -> {
                    String url = PIPED[14 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(qasidaForm, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[14 % PIPED.length] + "\n" + qasidaForm, nx); }
                    return null;
                });
            }
        }
        // גם צורת עוד בערבית כמקור נוסף, לביצועי עוד ותקסים
        if (!dataSaver) {
            String oudForm = Logic.searchOudForm(arabicQuery);
            if (!oudForm.isEmpty() && !oudForm.equals(arabicQuery)
                    && !oudForm.equals(rawQuery) && seenForms.add(oudForm.trim())) {
                jobs.add(() -> {
                    String url = PIPED[15 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(oudForm, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[15 % PIPED.length] + "\n" + oudForm, nx); }
                    return null;
                });
            }
        }

        // גם צורת קאנון בערבית כמקור נוסף, לביצועי קאנון ותקסים
        if (!dataSaver) {
            String qanunForm = Logic.searchQanunForm(arabicQuery);
            if (!qanunForm.isEmpty() && !qanunForm.equals(arabicQuery)
                    && !qanunForm.equals(rawQuery) && seenForms.add(qanunForm.trim())) {
                jobs.add(() -> {
                    String url = PIPED[16 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(qanunForm, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[16 % PIPED.length] + "\n" + qanunForm, nx); }
                    return null;
                });
            }
        }

        // גם צורת נאי בערבית כמקור נוסף, לביצועי נאי ותקסים
        if (!dataSaver) {
            String nayForm = Logic.searchNayForm(arabicQuery);
            if (!nayForm.isEmpty() && !nayForm.equals(arabicQuery)
                    && !nayForm.equals(rawQuery) && seenForms.add(nayForm.trim())) {
                jobs.add(() -> {
                    String url = PIPED[17 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(nayForm, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[17 % PIPED.length] + "\n" + nayForm, nx); }
                    return null;
                });
            }
        }
        // גם צורת כינור בערבית כמקור נוסף, לביצועי כינור ותקסים
        if (!dataSaver) {
            String violinForm = Logic.searchViolinForm(arabicQuery);
            if (!violinForm.isEmpty() && !violinForm.equals(arabicQuery)
                    && !violinForm.equals(rawQuery) && seenForms.add(violinForm.trim())) {
                jobs.add(() -> {
                    String url = PIPED[18 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(violinForm, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[18 % PIPED.length] + "\n" + violinForm, nx); }
                    return null;
                });
            }
        }

        // גם צורת איקאע בערבית כמקור נוסף, לביצועי מקצב ותקסים
        if (!dataSaver) {
            String rhythmForm = Logic.searchRhythmForm(arabicQuery);
            if (!rhythmForm.isEmpty() && !rhythmForm.equals(arabicQuery)
                    && !rhythmForm.equals(rawQuery) && seenForms.add(rhythmForm.trim())) {
                jobs.add(() -> {
                    String url = PIPED[19 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(rhythmForm, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[19 % PIPED.length] + "\n" + rhythmForm, nx); }
                    return null;
                });
            }
        }
        // גם צורת מקאם בערבית כמקור נוסף, לביצועי מקאם ותקסים
        if (!dataSaver) {
            String maqamForm = Logic.searchMaqamForm(arabicQuery);
            if (!maqamForm.isEmpty() && !maqamForm.equals(arabicQuery)
                    && !maqamForm.equals(rawQuery) && seenForms.add(maqamForm.trim())) {
                jobs.add(() -> {
                    String url = PIPED[20 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(maqamForm, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[20 % PIPED.length] + "\n" + maqamForm, nx); }
                    return null;
                });
            }
        }
        // גם צורת מושח בערבית כמקור נוסף, לביצועי מושח וקודוד
        if (!dataSaver) {
            String muwashshahForm = Logic.searchMuwashshahForm(arabicQuery);
            if (!muwashshahForm.isEmpty() && !muwashshahForm.equals(arabicQuery)
                    && !muwashshahForm.equals(rawQuery) && seenForms.add(muwashshahForm.trim())) {
                jobs.add(() -> {
                    String url = PIPED[21 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(muwashshahForm, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[21 % PIPED.length] + "\n" + muwashshahForm, nx); }
                    return null;
                });
            }
        }
        // גם צורת קודוד בערבית כמקור נוסף, לביצועי קודוד ומושח
        if (!dataSaver) {
            String qududForm = Logic.searchQududForm(arabicQuery);
            if (!qududForm.isEmpty() && !qududForm.equals(arabicQuery)
                    && !qududForm.equals(rawQuery) && seenForms.add(qududForm.trim())) {
                jobs.add(() -> {
                    String url = PIPED[22 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(qududForm, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[22 % PIPED.length] + "\n" + qududForm, nx); }
                    return null;
                });
            }
        }

        // גם צורת תקסים בערבית כמקור נוסף, לביצועי תקסים ומקאם
        if (!dataSaver) {
            String taqsimForm = Logic.searchTaqsimForm(arabicQuery);
            if (!taqsimForm.isEmpty() && !taqsimForm.equals(arabicQuery)
                    && !taqsimForm.equals(rawQuery) && seenForms.add(taqsimForm.trim())) {
                jobs.add(() -> {
                    String url = PIPED[23 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(taqsimForm, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[23 % PIPED.length] + "\n" + taqsimForm, nx); }
                    return null;
                });
            }
        }
        // גם צורת ארתג׳אל בערבית כמקור נוסף, לביצועי ארתג׳אל ותקסים
        if (!dataSaver) {
            String irtijalForm = Logic.searchIrtijalForm(arabicQuery);
            if (!irtijalForm.isEmpty() && !irtijalForm.equals(arabicQuery)
                    && !irtijalForm.equals(rawQuery) && seenForms.add(irtijalForm.trim())) {
                jobs.add(() -> {
                    String url = PIPED[24 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(irtijalForm, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[24 % PIPED.length] + "\n" + irtijalForm, nx); }
                    return null;
                });
            }
        }

        // גם צורת דבקה בערבית כמקור נוסף, לביצועי דבקה ופולקלור
        if (!dataSaver) {
            String dabkaForm = Logic.searchDabkaForm(arabicQuery);
            if (!dabkaForm.isEmpty() && !dabkaForm.equals(arabicQuery)
                    && !dabkaForm.equals(rawQuery) && seenForms.add(dabkaForm.trim())) {
                jobs.add(() -> {
                    String url = PIPED[25 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(dabkaForm, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[25 % PIPED.length] + "\n" + dabkaForm, nx); }
                    return null;
                });
            }
        }
        // גם צורת זפה בערבית כמקור נוסף, לביצועי זפה ודבקה
        if (!dataSaver) {
            String zaffaForm = Logic.searchZaffaForm(arabicQuery);
            if (!zaffaForm.isEmpty() && !zaffaForm.equals(arabicQuery)
                    && !zaffaForm.equals(rawQuery) && seenForms.add(zaffaForm.trim())) {
                jobs.add(() -> {
                    String url = PIPED[26 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(zaffaForm, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[26 % PIPED.length] + "\n" + zaffaForm, nx); }
                    return null;
                });
            }
        }
        // גם צורת עתאבא בערבית כמקור נוסף, לביצועי עתאבא ומיג׳אנא
        if (!dataSaver) {
            String atabaForm = Logic.searchAtabaForm(arabicQuery);
            if (!atabaForm.isEmpty() && !atabaForm.equals(arabicQuery)
                    && !atabaForm.equals(rawQuery) && seenForms.add(atabaForm.trim())) {
                jobs.add(() -> {
                    String url = PIPED[27 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(atabaForm, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[27 % PIPED.length] + "\n" + atabaForm, nx); }
                    return null;
                });
            }
        }
        // גם צורת מיג׳אנא בערבית כמקור נוסף, לביצועי מיג׳אנא ועתאבא
        if (!dataSaver) {
            String mijanaForm = Logic.searchMijanaForm(arabicQuery);
            if (!mijanaForm.isEmpty() && !mijanaForm.equals(arabicQuery)
                    && !mijanaForm.equals(rawQuery) && seenForms.add(mijanaForm.trim())) {
                jobs.add(() -> {
                    String url = PIPED[28 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(mijanaForm, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[28 % PIPED.length] + "\n" + mijanaForm, nx); }
                    return null;
                });
            }
        }
        // גם צורת דלעונה בערבית כמקור נוסף, לביצועי דלעונה ופולקלור
        if (!dataSaver) {
            String dalunaForm = Logic.searchDalunaForm(arabicQuery);
            if (!dalunaForm.isEmpty() && !dalunaForm.equals(arabicQuery)
                    && !dalunaForm.equals(rawQuery) && seenForms.add(dalunaForm.trim())) {
                jobs.add(() -> {
                    String url = PIPED[29 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(dalunaForm, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[29 % PIPED.length] + "\n" + dalunaForm, nx); }
                    return null;
                });
            }
        }
        // גם צורת ג׳פרא בערבית כמקור נוסף, לביצועי ג׳פרא ופולקלור
        if (!dataSaver) {
            String jafraForm = Logic.searchJafraForm(arabicQuery);
            if (!jafraForm.isEmpty() && !jafraForm.equals(arabicQuery)
                    && !jafraForm.equals(rawQuery) && seenForms.add(jafraForm.trim())) {
                jobs.add(() -> {
                    String url = PIPED[30 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(jafraForm, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[30 % PIPED.length] + "\n" + jafraForm, nx); }
                    return null;
                });
            }
        }
        // גם צורת זג׳ל בערבית כמקור נוסף, לביצועי זג׳ל ופולקלור
        if (!dataSaver) {
            String zajalForm = Logic.searchZajalForm(arabicQuery);
            if (!zajalForm.isEmpty() && !zajalForm.equals(arabicQuery)
                    && !zajalForm.equals(rawQuery) && seenForms.add(zajalForm.trim())) {
                jobs.add(() -> {
                    String url = PIPED[31 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(zajalForm, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[31 % PIPED.length] + "\n" + zajalForm, nx); }
                    return null;
                });
            }
        }
        // גם צורת סחג׳ה בערבית כמקור נוסף, לביצועי סחג׳ה ופולקלור
        if (!dataSaver) {
            String sahjaForm = Logic.searchSahjaForm(arabicQuery);
            if (!sahjaForm.isEmpty() && !sahjaForm.equals(arabicQuery)
                    && !sahjaForm.equals(rawQuery) && seenForms.add(sahjaForm.trim())) {
                jobs.add(() -> {
                    String url = PIPED[32 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(sahjaForm, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[32 % PIPED.length] + "\n" + sahjaForm, nx); }
                    return null;
                });
            }
        }
        // גם צורת חדא בערבית כמקור נוסף, לביצועי חדא ופולקלור
        if (!dataSaver) {
            String hidaForm = Logic.searchHidaForm(arabicQuery);
            if (!hidaForm.isEmpty() && !hidaForm.equals(arabicQuery)
                    && !hidaForm.equals(rawQuery) && seenForms.add(hidaForm.trim())) {
                jobs.add(() -> {
                    String url = PIPED[33 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(hidaForm, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[33 % PIPED.length] + "\n" + hidaForm, nx); }
                    return null;
                });
            }
        }
        // גם צורת שילאת בערבית כמקור נוסף, לביצועי שילאת ופולקלור
        if (!dataSaver) {
            String shilatForm = Logic.searchShilatForm(arabicQuery);
            if (!shilatForm.isEmpty() && !shilatForm.equals(arabicQuery)
                    && !shilatForm.equals(rawQuery) && seenForms.add(shilatForm.trim())) {
                jobs.add(() -> {
                    String url = PIPED[34 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(shilatForm, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[34 % PIPED.length] + "\n" + shilatForm, nx); }
                    return null;
                });
            }
        }
        // גם צורת טקטוקה בערבית כמקור נוסף, לביצועי טקטוקה וקלאסיקה
        if (!dataSaver) {
            String taqtouqaForm = Logic.searchTaqtouqaForm(arabicQuery);
            if (!taqtouqaForm.isEmpty() && !taqtouqaForm.equals(arabicQuery)
                    && !taqtouqaForm.equals(rawQuery) && seenForms.add(taqtouqaForm.trim())) {
                jobs.add(() -> {
                    String url = PIPED[35 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(taqtouqaForm, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[35 % PIPED.length] + "\n" + taqtouqaForm, nx); }
                    return null;
                });
            }
        }
        // גם צורת דור בערבית כמקור נוסף, לביצועי דור וקלאסיקה
        if (!dataSaver) {
            String dourForm = Logic.searchDourForm(arabicQuery);
            if (!dourForm.isEmpty() && !dourForm.equals(arabicQuery)
                    && !dourForm.equals(rawQuery) && seenForms.add(dourForm.trim())) {
                jobs.add(() -> {
                    String url = PIPED[36 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(dourForm, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[36 % PIPED.length] + "\n" + dourForm, nx); }
                    return null;
                });
            }
        }
        // גם צורת סמאעי בערבית כמקור נוסף, לביצועי סמאעי וקלאסיקה
        if (!dataSaver) {
            String samaiForm = Logic.searchSamaiForm(arabicQuery);
            if (!samaiForm.isEmpty() && !samaiForm.equals(arabicQuery)
                    && !samaiForm.equals(rawQuery) && seenForms.add(samaiForm.trim())) {
                jobs.add(() -> {
                    String url = PIPED[37 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(samaiForm, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[37 % PIPED.length] + "\n" + samaiForm, nx); }
                    return null;
                });
            }
        }
        // גם צורת דולאב בערבית כמקור נוסף, לביצועי דולאב וקלאסיקה
        if (!dataSaver) {
            String dulabForm = Logic.searchDulabForm(arabicQuery);
            if (!dulabForm.isEmpty() && !dulabForm.equals(arabicQuery)
                    && !dulabForm.equals(rawQuery) && seenForms.add(dulabForm.trim())) {
                jobs.add(() -> {
                    String url = PIPED[38 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(dulabForm, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[38 % PIPED.length] + "\n" + dulabForm, nx); }
                    return null;
                });
            }
        }
        // גם צורת לונע׳ה בערבית כמקור נוסף, לביצועי לונע׳ה וקלאסיקה
        if (!dataSaver) {
            String longaForm = Logic.searchLongaForm(arabicQuery);
            if (!longaForm.isEmpty() && !longaForm.equals(arabicQuery)
                    && !longaForm.equals(rawQuery) && seenForms.add(longaForm.trim())) {
                jobs.add(() -> {
                    String url = PIPED[39 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(longaForm, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[39 % PIPED.length] + "\n" + longaForm, nx); }
                    return null;
                });
            }
        }
        // גם צורת וסלה בערבית כמקור נוסף, לביצועי וסלה וקלאסיקה
        if (!dataSaver) {
            String waslaForm = Logic.searchWaslaForm(arabicQuery);
            if (!waslaForm.isEmpty() && !waslaForm.equals(arabicQuery)
                    && !waslaForm.equals(rawQuery) && seenForms.add(waslaForm.trim())) {
                jobs.add(() -> {
                    String url = PIPED[40 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(waslaForm, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[40 % PIPED.length] + "\n" + waslaForm, nx); }
                    return null;
                });
            }
        }
        // גם צורת תחמילה בערבית כמקור נוסף, לביצועי תחמילה וקלאסיקה
        if (!dataSaver) {
            String tahmilaForm = Logic.searchTahmilaForm(arabicQuery);
            if (!tahmilaForm.isEmpty() && !tahmilaForm.equals(arabicQuery)
                    && !tahmilaForm.equals(rawQuery) && seenForms.add(tahmilaForm.trim())) {
                jobs.add(() -> {
                    String url = PIPED[41 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(tahmilaForm, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[41 % PIPED.length] + "\n" + tahmilaForm, nx); }
                    return null;
                });
            }
        }
        // גם צורת בשראף בערבית כמקור נוסף, לביצועי בשראף וקלאסיקה
        if (!dataSaver) {
            String bashrafForm = Logic.searchBashrafForm(arabicQuery);
            if (!bashrafForm.isEmpty() && !bashrafForm.equals(arabicQuery)
                    && !bashrafForm.equals(rawQuery) && seenForms.add(bashrafForm.trim())) {
                jobs.add(() -> {
                    String url = PIPED[42 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(bashrafForm, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[42 % PIPED.length] + "\n" + bashrafForm, nx); }
                    return null;
                });
            }
        }

        // גם צורת נובה בערבית כמקור נוסף, לביצועי נובה וקלאסיקה
        if (!dataSaver) {
            String nawbaForm = Logic.searchNawbaForm(arabicQuery);
            if (!nawbaForm.isEmpty() && !nawbaForm.equals(arabicQuery)
                    && !nawbaForm.equals(rawQuery) && seenForms.add(nawbaForm.trim())) {
                jobs.add(() -> {
                    String url = PIPED[43 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(nawbaForm, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[43 % PIPED.length] + "\n" + nawbaForm, nx); }
                    return null;
                });
            }
        }

        // גם צורת ליאלי בערבית כמקור נוסף, לביצועי ליאלי וקלאסיקה
        if (!dataSaver) {
            String layaliForm = Logic.searchLayaliForm(arabicQuery);
            if (!layaliForm.isEmpty() && !layaliForm.equals(arabicQuery)
                    && !layaliForm.equals(rawQuery) && seenForms.add(layaliForm.trim())) {
                jobs.add(() -> {
                    String url = PIPED[44 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(layaliForm, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[44 % PIPED.length] + "\n" + layaliForm, nx); }
                    return null;
                });
            }
        }
        // גם צורת מונולוג בערבית כמקור נוסף, לביצועי מונולוג וקלאסיקה
        if (!dataSaver) {
            String monologueForm = Logic.searchMonologueForm(arabicQuery);
            if (!monologueForm.isEmpty() && !monologueForm.equals(arabicQuery)
                    && !monologueForm.equals(rawQuery) && seenForms.add(monologueForm.trim())) {
                jobs.add(() -> {
                    String url = PIPED[45 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(monologueForm, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[45 % PIPED.length] + "\n" + monologueForm, nx); }
                    return null;
                });
            }
        }
        // גם צורת אופרטה בערבית כמקור נוסף, לביצועי אופרטה וקלאסיקה
        if (!dataSaver) {
            String operettaForm = Logic.searchOperettaForm(arabicQuery);
            if (!operettaForm.isEmpty() && !operettaForm.equals(arabicQuery)
                    && !operettaForm.equals(rawQuery) && seenForms.add(operettaForm.trim())) {
                jobs.add(() -> {
                    String url = PIPED[46 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(operettaForm, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[46 % PIPED.length] + "\n" + operettaForm, nx); }
                    return null;
                });
            }
        }
        // גם צורת דיאלוג בערבית כמקור נוסף, לביצועי דיאלוג וקלאסיקה
        if (!dataSaver) {
            String dialogueForm = Logic.searchDialogueForm(arabicQuery);
            if (!dialogueForm.isEmpty() && !dialogueForm.equals(arabicQuery)
                    && !dialogueForm.equals(rawQuery) && seenForms.add(dialogueForm.trim())) {
                jobs.add(() -> {
                    String url = PIPED[47 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(dialogueForm, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[47 % PIPED.length] + "\n" + dialogueForm, nx); }
                    return null;
                });
            }
        }

        // 52.3: גם צורת מסרחיה בערבית כמקור נוסף, לביצועי מחזמר וקלאסיקה
        if (!dataSaver) {
            String theatreForm = Logic.searchTheatreForm(arabicQuery);
            if (!theatreForm.isEmpty() && !theatreForm.equals(arabicQuery)
                    && !theatreForm.equals(rawQuery) && seenForms.add(theatreForm.trim())) {
                jobs.add(() -> {
                    String url = PIPED[48 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(theatreForm, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[48 % PIPED.length] + "\n" + theatreForm, nx); }
                    return null;
                });
            }
        }
        // 52.3: גם צורת פילם בערבית כמקור נוסף, לביצועי סרטים וקלאסיקה
        if (!dataSaver) {
            String filmForm = Logic.searchFilmForm(arabicQuery);
            if (!filmForm.isEmpty() && !filmForm.equals(arabicQuery)
                    && !filmForm.equals(rawQuery) && seenForms.add(filmForm.trim())) {
                jobs.add(() -> {
                    String url = PIPED[49 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(filmForm, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[49 % PIPED.length] + "\n" + filmForm, nx); }
                    return null;
                });
            }
        }
        // 52.3: גם צורת סינמה בערבית כמקור נוסף, לביצועי סרטים וקלאסיקה
        if (!dataSaver) {
            String cinemaForm = Logic.searchCinemaForm(arabicQuery);
            if (!cinemaForm.isEmpty() && !cinemaForm.equals(arabicQuery)
                    && !cinemaForm.equals(rawQuery) && seenForms.add(cinemaForm.trim())) {
                jobs.add(() -> {
                    String url = PIPED[50 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(cinemaForm, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[50 % PIPED.length] + "\n" + cinemaForm, nx); }
                    return null;
                });
            }
        }
        // גם צורת איד׳אעה בערבית כמקור נוסף, לביצועי שידור וקלאסיקה
        if (!dataSaver) {
            String broadcastForm = Logic.searchBroadcastForm(arabicQuery);
            if (!broadcastForm.isEmpty() && !broadcastForm.equals(arabicQuery)
                    && !broadcastForm.equals(rawQuery) && seenForms.add(broadcastForm.trim())) {
                jobs.add(() -> {
                    String url = PIPED[51 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(broadcastForm, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[51 % PIPED.length] + "\n" + broadcastForm, nx); }
                    return null;
                });
            }
        }
        // 52.3: גם צורת טלוויזיה בערבית כמקור נוסף, לביצועי טלוויזיה וקלאסיקה
        if (!dataSaver) {
            String televisionForm = Logic.searchTelevisionForm(arabicQuery);
            if (!televisionForm.isEmpty() && !televisionForm.equals(arabicQuery)
                    && !televisionForm.equals(rawQuery) && seenForms.add(televisionForm.trim())) {
                jobs.add(() -> {
                    String url = PIPED[52 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(televisionForm, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[52 % PIPED.length] + "\n" + televisionForm, nx); }
                    return null;
                });
            }
        }
        // גם צורת רדיו בערבית כמקור נוסף, לביצועי רדיו וקלאסיקה
        if (!dataSaver) {
            String radioForm = Logic.searchRadioForm(arabicQuery);
            if (!radioForm.isEmpty() && !radioForm.equals(arabicQuery)
                    && !radioForm.equals(rawQuery) && seenForms.add(radioForm.trim())) {
                jobs.add(() -> {
                    String url = PIPED[53 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(radioForm, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[53 % PIPED.length] + "\n" + radioForm, nx); }
                    return null;
                });
            }
        }
        // גם צורת תסג׳ילאת בערבית כמקור נוסף, להקלטות וקלאסיקה
        if (!dataSaver) {
            String recordingsForm = Logic.searchRecordingsForm(arabicQuery);
            if (!recordingsForm.isEmpty() && !recordingsForm.equals(arabicQuery)
                    && !recordingsForm.equals(rawQuery) && seenForms.add(recordingsForm.trim())) {
                jobs.add(() -> {
                    String url = PIPED[54 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(recordingsForm, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[54 % PIPED.length] + "\n" + recordingsForm, nx); }
                    return null;
                });
            }
        }
        // גם צורת ארכיון בערבית כמקור נוסף, להקלטות ארכיון וקלאסיקה
        if (!dataSaver) {
            String archiveForm = Logic.searchArchiveForm(arabicQuery);
            if (!archiveForm.isEmpty() && !archiveForm.equals(arabicQuery)
                    && !archiveForm.equals(rawQuery) && seenForms.add(archiveForm.trim())) {
                jobs.add(() -> {
                    String url = PIPED[55 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(archiveForm, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[55 % PIPED.length] + "\n" + archiveForm, nx); }
                    return null;
                });
            }
        }
        // גרסאות קצרות לשירים ארוכים: نسخة قصيرة + مختصر
        // גם בחיסכון נתונים: צורה קצרה אחת לפחות, לא אפס
        {
            String shortForm = Logic.searchShortVersionForm(arabicQuery);
            if (!shortForm.isEmpty() && !shortForm.equals(arabicQuery)
                    && !shortForm.equals(rawQuery) && seenForms.add(shortForm.trim())) {
                jobs.add(() -> {
                    String url = PIPED[59 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(shortForm, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[59 % PIPED.length] + "\n" + shortForm, nx); }
                    return null;
                });
            }
            // 49.3: שתי צורות קצרות במקביל גם בחיסכון נתונים
            String shortAlt = Logic.searchShortVersionAltForm(arabicQuery);
            if (!shortAlt.isEmpty() && !shortAlt.equals(arabicQuery)
                    && !shortAlt.equals(rawQuery) && seenForms.add(shortAlt.trim())) {
                jobs.add(() -> {
                    String url = PIPED[60 % PIPED.length] + "/search?q="
                            + URLEncoder.encode(shortAlt, "UTF-8")
                            + "&filter=videos";
                    JSONObject data = new JSONObject(get(url, 6000, control));
                    String nx = data.optString("nextpage", "");
                    synchronized (merged) { parseItems(data, merged, false); if (!nx.isEmpty() && !"null".equals(nx)) tokens.put(PIPED[60 % PIPED.length] + "\n" + shortAlt, nx); }
                    return null;
                });
            }
        }
        boolean searchCompleted = false;
        final java.util.Set<Integer> succeededJobs =
                java.util.Collections.synchronizedSet(
                        new java.util.HashSet<>());
        final java.util.concurrent.atomic.AtomicInteger successes =
                new java.util.concurrent.atomic.AtomicInteger(0);
        final java.util.concurrent.atomic.AtomicBoolean mergeClosed =
                new java.util.concurrent.atomic.AtomicBoolean(false);
        ExecutorService pool = Executors.newFixedThreadPool(
                Logic.SEARCH_POOL_THREADS);
        try {
            List<Future<Void>> futs = new ArrayList<>();
            // גל ראשון מתועדף: מדויק + גרסאות קצרות (בסוף הרשימה)
            // מתחילות מיד, לא מחכות בתור אחרי עשרות וריאציות.
            java.util.List<Integer> order = new ArrayList<>();
            // גל ראשון: מדויק (3 מופעים), גרסאות קצרות, וריאציות כתיב
            // וצורות ض/ظ — לפני כפילויות מופעים וצורות־ז'אנר.
            for (int i = 0; i < Math.min(3, jobs.size()); i++) order.add(i);
            for (int i = Math.max(3, jobs.size() - 2); i < jobs.size(); i++) {
                if (!order.contains(i)) order.add(i);
            }
            // 49.7: כל מופעי המדויק לפני צורות־ז'אנר — מופע
            // מדויק מת/איטי לא משאיר את החיפוש רק עם ז'אנר.
            int dupFrom = 3;
            int dupTo = Math.min(sources, PIPED.length);
            for (int i = dupFrom; i < dupTo; i++) {
                if (!order.contains(i)) order.add(i);
            }
            for (int i = dupTo; i < jobs.size(); i++) {
                if (!order.contains(i)) order.add(i);
            }
            for (int i : order) {
                final int jobIndex = i;
                final Callable<Void> job = jobs.get(i);
                futs.add(pool.submit(() -> {
                    job.call();
                    // 49.8: job שסיים אחרי סגירת המיזוג לא מסומן
                    // כהצלחה; הצורה נשארת ממתינה ל"הצג עוד".
                    synchronized (merged) {
                        if (!mergeClosed.get()) {
                            succeededJobs.add(jobIndex);
                            successes.incrementAndGet();
                        }
                    }
                    return null;
                }));
            }
            long started = System.currentTimeMillis();
            long deadline = started + Logic.SEARCH_DEADLINE_MS;
            int lastPartialCount = 0;
            long lastPartialAt = started;
            while (System.currentTimeMillis() < deadline
                    && !control.cancelled()) {
                boolean allDone = true;
                for (Future<Void> f : futs) {
                    if (!f.isDone()) { allDone = false; break; }
                }
                if (allDone) { searchCompleted = true; break; }
                if (partial != null) {
                    int mergedCount;
                    synchronized (merged) { mergedCount = merged.size(); }
                    if (Logic.shouldShowPartialResults(mergedCount,
                            lastPartialCount,
                            System.currentTimeMillis() - started,
                            System.currentTimeMillis() - lastPartialAt)) {
                        lastPartialCount = mergedCount;
                        lastPartialAt = System.currentTimeMillis();
                        java.util.List<Song> snapshot = new ArrayList<>();
                        synchronized (merged) {
                            // עותקים: המיזוג ברקע ממשיך לעדכן hits/ערוץ
                            // ולא משנה שיר שכבר מוצג במסך תוך כדי רינדור
                            for (Song s : merged.values()) {
                                Song copy = new Song(s.id, s.titleAr,
                                        s.channel, s.durationSec);
                                copy.hits = s.hits;
                                copy.versions = s.versions;
                                snapshot.add(copy);
                            }
                        }
                        try {
                            partial.onPartial(familyArabicOnly(
                                    snapshot, arabicQuery, rawQuery));
                        } catch (Exception ignored) {}
                    }
                }
                try { Thread.sleep(60); }
                catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        } finally {
            pool.shutdownNow();
            // דדליין: ניתוק חיבורים פעילים, שלא יתחרו בחיפוש הבא/בנגן
            if (!searchCompleted) control.cancel();
        }
        SearchPage page = new SearchPage();
        java.util.List<Song> mergedSnapshot;
        Map<String, String> tokensSnapshot;
        Map<String, Integer> countsSnapshot;
        synchronized (merged) {
            mergeClosed.set(true);
            // עותקים כמו בתוצאות החלקיות: job שמסיים אחרי הדדליין
            // לא משנה hits/ערוץ של שיר שכבר הוחזר למסך.
            mergedSnapshot = new ArrayList<>();
            for (Song s : merged.values()) {
                Song copy = new Song(s.id, s.titleAr, s.channel,
                        s.durationSec);
                copy.hits = s.hits;
                copy.versions = s.versions;
                mergedSnapshot.add(copy);
            }
            tokensSnapshot = new LinkedHashMap<>(tokens);
            countsSnapshot = new LinkedHashMap<>(counts);
        }
        // רק שירים בערבית: סינון חכם של תוצאות לא קשורות
        page.songs.addAll(familyArabicOnly(
                mergedSnapshot, arabicQuery, rawQuery));
        // מיון סופי לא מוחק רלוונטיות: arabicOnly כבר מיין לפי
        // ציון שאילתה; כאן רק שוויון נשבר לפי מקורות/משך סביר,
        // כדי ששיר מדויק לא ייפול מתחת לפופולרי פחות קשור
        // וכדי שהסדר לא יקפוץ מהתוצאות החלקיות.
        java.util.Map<Song, Integer> relevance =
                new java.util.IdentityHashMap<>();
        for (Song s : page.songs) {
            relevance.put(s, familyAwareScore(
                    s, arabicQuery, rawQuery));
        }
        page.songs.sort((a, b) -> {
            int sa = relevance.getOrDefault(a, 0);
            int sb = relevance.getOrDefault(b, 0);
            if (sa != sb) return sb - sa;
            if (a.hits != b.hits) return b.hits - a.hits;
            boolean da = a.durationSec >= 45
                    && a.durationSec <= 7200;
            boolean db = b.durationSec >= 45
                    && b.durationSec <= 7200;
            return Boolean.compare(db, da);
        });
        // אסימון אחד לכל צורה, מהמופע העשיר ביותר
        java.util.List<String[]> rawTokens = new ArrayList<>();
        for (Map.Entry<String, String> e : tokensSnapshot.entrySet()) {
            String[] parts = e.getKey().split("\n", 2);
            rawTokens.add(new String[]{parts[0],
                    parts.length > 1 ? parts[1] : arabicQuery,
                    e.getValue()});
        }
        // צורות שלא הספיקו/נכשלו לא אובדות: "הצג עוד" מריץ אותן
        // כדף ראשון (אסימון ממתין), אחת בכל לחיצה, עד כל תוצאה.
        java.util.List<String> formList = new ArrayList<>();
        for (String f : seenForms) {
            if (f != null && !f.equals(arabicQuery == null ? ""
                    : arabicQuery.trim())
                    && !f.equals(rawQuery == null ? "" : rawQuery.trim())) {
                formList.add(f);
            }
        }
        boolean rawJob = rawQuery != null && !rawQuery.equals(arabicQuery);
        int formStart = sources + 1 + (rawJob ? 1 : 0);
        // 49.4: מופע מדויק ריק מהר + מופעים תקועים בדדליין:
        // הצלחה ריקה לא חוסמת ניסיון־חוזר ב"הצג עוד".
        boolean exactSucceeded = false;
        boolean exactAllDone = true;
        for (int i = 0; i < Math.min(sources, PIPED.length); i++) {
            if (!succeededJobs.contains(i)) exactAllDone = false;
            Integer c = countsSnapshot.get(PIPED[i]);
            if (succeededJobs.contains(i) && c != null && c > 0) {
                exactSucceeded = true;
            }
        }
        for (String k : tokensSnapshot.keySet()) {
            if (k.endsWith("\n" + arabicQuery)) exactSucceeded = true;
        }
        if (exactAllDone) exactSucceeded = true;
        if (!exactSucceeded && arabicQuery != null
                && !arabicQuery.trim().isEmpty()) {
            rawTokens.add(new String[]{PIPED[0], arabicQuery,
                    Logic.PENDING_FIRST_TOKEN});
        }
        if (rawJob && !succeededJobs.contains(sources + 1)) {
            rawTokens.add(new String[]{PIPED[0], rawQuery,
                    Logic.PENDING_FIRST_TOKEN});
        }
        for (int i = formStart; i < jobs.size(); i++) {
            int fi = i - formStart;
            if (!succeededJobs.contains(i) && fi < formList.size()) {
                rawTokens.add(new String[]{
                        PIPED[i % PIPED.length], formList.get(fi),
                        Logic.PENDING_FIRST_TOKEN});
            }
        }
        page.nextTokens.addAll(Logic.dedupeNextTokens(rawTokens,
                countsSnapshot, arabicQuery, rawQuery));
        if (!page.nextTokens.isEmpty()) {
            page.base = page.nextTokens.get(0)[0];
            page.query = page.nextTokens.get(0)[1];
            page.nextToken = page.nextTokens.get(0)[2];
        }
        page.partial = !searchCompleted
                || Logic.hasPendingFirst(page.nextTokens);
        // שגיאה רק כשאף מקור לא הצליח: חיפוש שהושלם בלי תוצאות
        // ערביות הוא "אין תוצאות", לא תקלה עם ניסיון חוזר אינסופי.
        // job שמיזג תוצאות/אסימון/ספירה בדיוק בדדליין, לפני
        // שסומן כהצלחה, הוא הצלחה — לא שגיאת רשת.
        page.error = page.songs.isEmpty() && successes.get() == 0
                && mergedSnapshot.isEmpty()
                && tokensSnapshot.isEmpty()
                && countsSnapshot.isEmpty()
                && (callerControl == null
                        || !callerControl.cancelled());
        return page;
    }

    /** שורת מילים: ערבית, תעתיק, זמן, מקור והאם התזמון משוער. */
    static final class Line {
        final String ar, he, source;
        final double t;
        final boolean estimated;
        Line(String ar, double t) { this(ar, t, "", false); }
        Line(String ar, String he, double t) {
            this.ar = ar; this.he = he; this.t = t;
            this.source = ""; this.estimated = false;
        }
        Line(String ar, double t, String source, boolean estimated) {
            this.ar = ar; this.t = t;
            this.he = Translit.arabicToHebrew(ar);
            this.source = source == null ? "" : source;
            this.estimated = estimated;
        }
        Line(String ar, String he, double t, String source, boolean estimated) {
            this.ar = ar; this.he = he; this.t = t;
            this.source = source == null ? "" : source;
            this.estimated = estimated;
        }
    }

    /**
     * מילים מ־LRCLIB לשיר המדויק: מועמדים מדורגים לפי כותרת, זמר
     * ומשך יחד. שיר אחר של אותו זמר נדחה גם אם הוא היחיד המתוזמן.
     * שורות בלי תזמון מתפזרות לפי אורך על משך השיר ומסומנות משוערות.
     */
    static List<Line> fetchLrclib(Song song) {
        List<List<Line>> all = fetchLrclibSources(song);
        return all.isEmpty() ? new ArrayList<>() : all.get(0);
    }
    /** מתוזמן + חלק מנוקד כשני מקורות למיזוג: ניקוד לא הולך לאיבוד. */
    static List<List<Line>> fetchLrclibSources(Song song) { return fetchLrclibSources(song, System.currentTimeMillis()+12000); }
    static List<List<Line>> fetchLrclibSources(Song song, long deadlineMs) {
        return fetchLrclibSources(song, deadlineMs, null);
    }
    static List<List<Line>> fetchLrclibSources(Song song, long deadlineMs,
                                              SearchControl control) {
        List<List<Line>> sources = new ArrayList<>();
        List<Line> out = new ArrayList<>();
        if (song == null) return sources;
        try {
            String clean = Logic.cleanTitleForLyrics(song.titleAr);
            if (clean.isEmpty()) {
                clean = song.titleAr == null ? ""
                        : song.titleAr.trim();
            }
            if (clean.isEmpty()
                    && (song.titleHe == null
                        || song.titleHe.trim().isEmpty())) {
                return sources;
            }
            List<String> queries = new ArrayList<>();
            if (!clean.isEmpty()) queries.add(clean);
            // "فيروز - نسم علينا الهوى": גם שם השיר לבדו כשאילתה,
            // כי במאגר הוא רשום בלי שם הזמר בכותרת. גם נקודתיים,
            // קו אנכי ושם שיר בסוגריים הם אותו פירוק.
            for (String part : Logic.titlePartsForLyrics(
                    song.titleAr)) {
                String pp = part.trim();
                if (pp.length() >= 3 && !queries.contains(pp)) {
                    queries.add(pp);
                }
            }
            String channelQ = song.channel == null ? ""
                    : song.channel.trim()
                            .replaceAll("(?i)\\s*-\\s*Topic$", "")
                            .trim();
            if (!clean.isEmpty() && !channelQ.isEmpty()
                    && !clean.contains(channelQ)) {
                queries.add((channelQ + " " + clean).trim());
            }
            // 54.3: שאילתות לטיניות אמיתיות (Fairuz + כותרת
            // מרומנזת) — קודם נשלחה עברית כ"לטינית" ורשומת
            // המאגר הלטינית לא נשאלה מעולם.
            for (String lq : Logic.latinLyricsQueries(song.titleAr,
                    song.channel, song.titleHe)) {
                if (!queries.contains(lq)) queries.add(lq);
            }
            Map<String, JSONObject> candidates = new LinkedHashMap<>();
            // בקרת־בן: שאילתה שחרגה מהדדליין מנותקת באמת,
            // לא ממשיכה להתחרות בנגן/בחיפוש הבא.
            final SearchControl qControl = control == null
                    ? new SearchControl() : control.child();
            // כל השאילתות במקביל, לא אחת אחרי השנייה
            ExecutorService qpool = Executors.newFixedThreadPool(
                    Math.max(1, Math.min(4, queries.size())));
            try {
                List<Future<JSONArray>> qfuts = new ArrayList<>();
                for (String q : queries) {
                    qfuts.add(qpool.submit(() -> {
                        String url = "https://lrclib.net/api/search?q="
                                + URLEncoder.encode(q, "UTF-8");
                        long leftMs = Logic.remainingMs(deadlineMs,
                                System.currentTimeMillis());
                        if (leftMs <= 300) return new JSONArray();
                        return new JSONArray(get(url,
                                (int) Math.min(9000, leftMs), qControl));
                    }));
                }
                for (Future<JSONArray> f : qfuts) {
                    try {
                        long leftMs = Logic.remainingMs(deadlineMs,
                                System.currentTimeMillis());
                        JSONArray arr = f.get(Math.max(1, leftMs),
                                TimeUnit.MILLISECONDS);
                        for (int i = 0; i < arr.length(); i++) {
                            JSONObject o = arr.optJSONObject(i);
                            if (o == null) continue;
                            String key = o.optString("artistName") + "|"
                                    + o.optString("trackName") + "|"
                                    + o.optLong("duration");
                            JSONObject prev = candidates.get(key);
                            if (prev == null) {
                                candidates.put(key, o);
                            } else {
                                // אותה רשומה משתי שאילתות: המנצח לא
                                // מאבד מתוזמן/מנוקד שיש רק אצל השני.
                                JSONObject winner =
                                        lrclibRichness(o)
                                                > lrclibRichness(prev)
                                                ? o : prev;
                                JSONObject loser = winner == o ? prev : o;
                                try {
                                    if (winner.optString("syncedLyrics")
                                            .isEmpty()
                                            && !loser.optString(
                                                    "syncedLyrics")
                                                    .isEmpty()) {
                                        winner.put("syncedLyrics",
                                                loser.optString(
                                                        "syncedLyrics"));
                                    }
                                    if (Logic.arabicQuality(winner
                                            .optString("plainLyrics"))
                                            < Logic.arabicQuality(loser
                                                    .optString(
                                                            "plainLyrics"))) {
                                        winner.put("plainLyrics",
                                                loser.optString(
                                                        "plainLyrics"));
                                    }
                                } catch (Exception ignored) {}
                                candidates.put(key, winner);
                            }
                        }
                    } catch (Exception ignored) {}
                }
            } finally { qpool.shutdownNow(); qControl.cancel(); }
            JSONObject best = null;
            double bestScore = -1;
            boolean bestSyncedFar = false;
            JSONObject second = null;
            double secondScore = -1;
            for (JSONObject o : candidates.values()) {
                boolean synced = !o.optString("syncedLyrics").isEmpty();
                if (!synced && o.optString("plainLyrics").isEmpty()) continue;
                // משך רחוק דוחה רק את התזמון, לא את הטקסט:
                // גרסה קצרה עדיין מקבלת מילים לא־מתוזמנות מהמאגר.
                boolean syncedFar = synced && song.durationSec > 0
                        && o.optLong("duration") > 0
                        && Math.abs(song.durationSec - o.optLong("duration"))
                            > Math.max(60, song.durationSec / 4);
                // רחוק במשך: הטקסט עדיין נכנס כלא־מתוזמן לגרסה קצרה
                boolean effSynced = synced && !syncedFar;
                if (!Logic.lyricsAcceptable(song.titleAr, song.channel,
                        song.durationSec, o.optString("artistName"),
                        o.optString("trackName"), o.optLong("duration"),
                        effSynced)) continue;
                double score = Logic.lyricsMatchScore(song.titleAr,
                        song.channel, song.durationSec,
                        o.optString("artistName"), o.optString("trackName"),
                        o.optLong("duration"), effSynced);
                if (score > bestScore) {
                    second = best; secondScore = bestScore;
                    bestScore = score; best = o; bestSyncedFar = syncedFar;
                } else if (score > secondScore) {
                    second = o; secondScore = score;
                }
            }
            if (best == null) return sources;
            String synced = bestSyncedFar ? "" : best.optString("syncedLyrics");
            if (!synced.isEmpty()) {
                out = Logic.parseLrc(synced);
                if (!out.isEmpty()) sources.add(out);
            }
            if (bestSyncedFar && best.optString("plainLyrics").isEmpty()
                    && !best.optString("syncedLyrics").isEmpty()) {
                java.util.List<String> farPlain = new ArrayList<>();
                for (Line l : Logic.parseLrc(
                        best.optString("syncedLyrics"))) {
                    if (l.ar != null && !l.ar.trim().isEmpty()) {
                        farPlain.add(l.ar.trim());
                    }
                }
                if (!farPlain.isEmpty()) {
                    List<Line> spread = new ArrayList<>();
                    double[] times = Logic.spreadTimes(farPlain,
                            song.durationSec);
                    for (int i = 0; i < farPlain.size(); i++) {
                        spread.add(new Line(farPlain.get(i), times[i],
                                "מאגר", song.durationSec > 0));
                    }
                    sources.add(spread);
                }
            }
            List<String> plain = new ArrayList<>();
            for (String raw : best.optString("plainLyrics").split("\n")) {
                String text = Logic.arabicLineText(raw.trim()
                        .replaceAll("^\\[[^\\]]*\\]\\s*", ""));
                if (!text.isEmpty()
                        && !Logic.isDescriptionNoise(text)) {
                    plain.add(text);
                }
            }
            if (!plain.isEmpty()) {
                List<Line> plainLines = new ArrayList<>();
                double[] times = Logic.spreadTimes(plain, song.durationSec);
                boolean estimated = song.durationSec > 0;
                for (int i = 0; i < plain.size(); i++) {
                    plainLines.add(new Line(plain.get(i), times[i],
                            "מאגר", estimated));
                }
                // כשיש מתוזמן, החלק נכנס רק אם הוא מנוקד יותר —
                // המיזוג יתקן שורות בלי לאבד זמן מדויק.
                int plainQ = 0, syncedQ = 0;
                for (Line l : plainLines) plainQ += Logic.arabicQuality(l.ar);
                for (Line l : out) syncedQ += Logic.arabicQuality(l.ar);
                // 52.4: חלק ארוך מהמתוזמן נכנס גם בלי ניקוד
                // עשיר יותר — שורות אמצע/סוף שלו לא נאבדות
                // רק כי המתוזמן מנוקד יותר.
                if (sources.isEmpty() || plainQ > syncedQ
                        || plainLines.size() > out.size() + 2) {
                    sources.add(plainLines);
                }
            }
            // מועמד שני תקין עם ניקוד עשיר יותר הוא מקור מיזוג
            // נוסף: חראכאת מהמאגר לא אובדות כי נבחר מתוזמן חלק.
            if (second != null && secondScore >= bestScore - 15) {
                java.util.List<String> secondPlain = new ArrayList<>();
                for (String raw : second.optString("plainLyrics")
                        .split("\n")) {
                    String text = Logic.arabicLineText(raw.trim()
                            .replaceAll("^\\[[^\\]]*\\]\\s*", ""));
                    if (!text.isEmpty()
                            && !Logic.isDescriptionNoise(text)) {
                        secondPlain.add(text);
                    }
                }
                int secondQ = 0;
                for (String l : secondPlain) {
                    secondQ += Logic.arabicQuality(l);
                }
                int bestPlainQ = 0;
                for (String l : plain) {
                    bestPlainQ += Logic.arabicQuality(l);
                }
                // 49.3: גם מתוזמן של מועמד שני נכנס למיזוג
                boolean secondFar = song.durationSec > 0
                        && second.optLong("duration") > 0
                        && Math.abs(song.durationSec
                                - second.optLong("duration"))
                            > Math.max(60, song.durationSec / 4);
                if (!secondFar
                        && !second.optString("syncedLyrics").isEmpty()) {
                    List<Line> secondSynced = Logic.parseLrc(
                            second.optString("syncedLyrics"));
                    if (!secondSynced.isEmpty()) sources.add(secondSynced);
                }
                if (!secondPlain.isEmpty()
                        && (secondQ > bestPlainQ
                            || secondPlain.size()
                                    > plain.size() + 2)) {
                    List<Line> secondLines = new ArrayList<>();
                    double[] times = Logic.spreadTimes(secondPlain,
                            song.durationSec);
                    for (int i = 0; i < secondPlain.size(); i++) {
                        secondLines.add(new Line(secondPlain.get(i),
                                times[i], "מאגר",
                                song.durationSec > 0));
                    }
                    sources.add(secondLines);
                }
            }
        } catch (Exception ignored) {
        }
        return sources;
    }

    /** עושר רשומת מאגר: מתוזמן + ניקוד, לבחירת כפילות טובה יותר. */
    private static int lrclibRichness(JSONObject o) {
        return (o.optString("syncedLyrics").isEmpty() ? 0 : 1000)
                + Logic.arabicQuality(o.optString("plainLyrics"))
                + Logic.arabicQuality(o.optString("syncedLyrics"));
    }

    /** כתוביות ערביות + מילים מתיאור הסרטון, מטא־דאטה בלבד. */
    private static List<List<Line>> fetchVideoText(Song song,
            long deadlineMs) {
        return fetchVideoText(song, deadlineMs, null);
    }
    private static List<List<Line>> fetchVideoText(Song song,
            long deadlineMs, SearchControl control) {
        List<List<Line>> out = new ArrayList<>();
        if (song == null || song.id == null
                || !song.id.matches("[A-Za-z0-9_-]{11}")) return out;
        List<String> manualUrls = new ArrayList<>();
        List<String> autoUrls = new ArrayList<>();
        List<String> manualKeys = new ArrayList<>();
        List<String> autoKeys = new ArrayList<>();
        List<String> descLines = new ArrayList<>();
        List<Line> descTimed = new ArrayList<>();
        // רזרבת זמן להורדת הכתוביות עצמן: גילוי המופעים לא שורף
        // את כל הדדליין ומשאיר כתוביות שנמצאו בלי הורדה.
        long discoveryDeadline = System.currentTimeMillis()
                + Math.max(1500, (deadlineMs - System.currentTimeMillis()) * 55 / 100);
        final SearchControl discoveryControl = control == null
                ? new SearchControl() : control.child();
        // גלים של 6 מופעים: לא מורידים /streams מכל המופעים
        // כשכבר יש ידניות+גיבוי מהגל הראשון (נתונים/סוללה),
        // ותשובת streams גדולה לא נחתכת בתקרת החיפוש הרגילה.
        ExecutorService pool = Executors.newFixedThreadPool(6);
        try {
            int done = 0;
            discovery:
            for (int offset = 0; offset < PIPED.length; offset += 6) {
            java.util.concurrent.ExecutorCompletionService<Object[]> ecs =
                    new java.util.concurrent.ExecutorCompletionService<>(pool);
            int wave = Math.min(6, PIPED.length - offset);
            for (int i = 0; i < wave; i++) {
                final String base = PIPED[offset + i];
                ecs.submit(() -> new Object[]{base, new JSONObject(get(
                        base + "/streams/" + song.id, 3500,
                        discoveryControl, 6_000_000))});
            }
            // מופע איטי לא חוסם: לוקחים לפי סדר הגעה, ועוצרים כשיש
            // כתוביות ידניות + תיאור טוב, בלי לשרוף את הדדליין.
            for (int waveDone = 0; waveDone < wave;
                    waveDone++, done++) {
                long left = Math.min(
                        Logic.remainingMs(deadlineMs,
                                System.currentTimeMillis()),
                        Logic.remainingMs(discoveryDeadline,
                                System.currentTimeMillis()));
                if (left <= 0) break discovery;
                // 50.0: ידני אחד עלול להידחות/ליפול — לא עוצרים
                // גילוי בלי גיבוי אוטומטי או תיאור טוב.
                if (!manualUrls.isEmpty()
                        && (descLines.size() >= 12
                            || (!autoUrls.isEmpty() && done >= 4))) break discovery;
                try {
                    // יש כבר ידניות+אוטומטיות: חסד קצר בלבד
                    // למסלול נוסף, לא כל תקציב הגילוי.
                    Future<Object[]> f = ecs.poll(
                            Logic.captionDiscoveryPollMs(left,
                                    manualUrls.size(),
                                    autoUrls.size()),
                            TimeUnit.MILLISECONDS);
                    if (f == null) break discovery;
                    Object[] res = f.get();
                    String resBase = (String) res[0];
                    JSONObject page = (JSONObject) res[1];
                    // מופע אחר קורא לאותם מסלולים captions/
                    // subtitleTracks: בלי זה כל מקור
                    // הכתוביות אובד אף שהמסלול בתשובה
                    JSONArray subs = page.optJSONArray("subtitles");
                    if (subs == null) {
                        subs = page.optJSONArray("captions");
                    }
                    if (subs == null) {
                        subs = page.optJSONArray(
                                "subtitleTracks");
                    }
                    JSONObject snippet = page.optJSONObject(
                            "snippet");
                    JSONObject videoDetails = page
                            .optJSONObject("videoDetails");
                    String pageDesc = page.optString(
                            "description", "");
                    if (pageDesc.trim().isEmpty()
                            || pageDesc.trim().equalsIgnoreCase(
                                    "null")) {
                        pageDesc = page.optString(
                                "shortDescription", "");
                    }
                    if ((pageDesc.trim().isEmpty()
                            || pageDesc.trim().equalsIgnoreCase(
                                    "null")) && snippet != null) {
                        pageDesc = snippet.optString(
                                "description", "");
                    }
                    if ((pageDesc.trim().isEmpty()
                            || pageDesc.trim().equalsIgnoreCase(
                                    "null"))
                            && videoDetails != null) {
                        pageDesc = videoDetails.optString(
                                "shortDescription", "");
                    }
                    if (subs != null) {
                        // ידניות לפני אוטומטיות גם בין מופעים שונים:
                        // אוטומטיות ממופע ראשון לא קודמות לידניות מאוחרות
                        for (int i = 0; i < subs.length(); i++) {
                            JSONObject sub = subs.optJSONObject(i);
                            if (sub == null) continue;
                            String code = Logic.cleanSearchField(
                                    sub.optString("code", ""),
                                    sub.optString("languageCode",
                                            ""),
                                    sub.optString("language", ""),
                                    sub.optString("locale", ""));
                            // 50.5: ערבית גם לפי שם בלי קוד, ואוטומטי
                            // גם בערבית (تلقائي) — ידני לפני אוטומטי.
                            String trackName = Logic
                                    .cleanSearchField(
                                            sub.optString("name",
                                                    ""),
                                            sub.optString(
                                                    "languageName",
                                                    ""),
                                            sub.optString("label",
                                                    ""));
                            int kind = Logic.captionTrackKind(code,
                                    trackName,
                                    sub.optBoolean("autoGenerated")
                                    || sub.optBoolean(
                                            "isAutoGenerated")
                                    || sub.optBoolean("auto")
                                    || "asr".equalsIgnoreCase(
                                            sub.optString("kind",
                                                    "")));
                            boolean auto = kind == 1;
                            String url = Logic.cleanSearchField(
                                    sub.optString("url", ""),
                                    sub.optString("baseUrl", ""));
                            if (kind < 0 || url.isEmpty()) continue;
                            // מופע שמחזיר כתובת יחסית לא מאבד כתוביות
                            if (url.startsWith("//")) url = "https:" + url;
                            else if (url.startsWith("/")) {
                                url = resBase + url;
                            } else if (!url.startsWith("http://")
                                    && !url.startsWith("https://")) {
                                // יחסי בלי לוכסן מוביל הוא אותו
                                // מסלול במופע, לא כתובת פגומה
                                url = resBase + "/" + url;
                            }
                            // מפתח מסלול: אותו מסלול משישה מופעים
                            // הוא מסלול אחד, לא שישה ניסיונות.
                            String trackKey = (auto ? "a:" : "m:")
                                    + code.toLowerCase() + "|"
                                    + trackName.toLowerCase();
                            int autoAt = autoUrls.indexOf(url);
                            if (!auto && autoAt >= 0
                                    && !manualUrls.contains(url)) {
                                // מופע אחר מסמן ידני: הידני מנצח,
                                // לא הסיווג הראשון שהגיע.
                                autoUrls.remove(autoAt);
                                autoKeys.remove(autoAt);
                                manualUrls.add(url);
                                manualKeys.add(trackKey);
                            } else if (!manualUrls.contains(url)
                                    && !autoUrls.contains(url)) {
                                (auto ? autoUrls : manualUrls).add(url);
                                (auto ? autoKeys : manualKeys)
                                        .add(trackKey);
                            }
                        }
                    }
                    // 51.9: כותרת מלאה בראש התיאור אינה שורה
                    java.util.List<String> candDesc =
                            Logic.descriptionWithoutTitle(
                                    Logic.lyricsFromDescription(
                                            pageDesc),
                                    song.titleAr);
                    if (candDesc.size() > descLines.size()) {
                        descLines = candDesc;
                    }
                    java.util.List<Line> candTimed =
                            Logic.descriptionTimedLines(
                                    pageDesc);
                    if (candTimed.size() > descTimed.size()) {
                        descTimed = candTimed;
                    }
                } catch (Exception ignored) {}
            }
            }
        } finally { pool.shutdownNow(); discoveryControl.cancel(); }
        // ידניות ואוטומטיות כשני מקורות למיזוג: ידני חלקי לא חותך,
        // אוטומטי מלא לא מוחק תיקון ידני.
        // ידני ואוטומטי במקביל, כל דלי עם תקציב זמן משלו
        final SearchControl capControl = control == null
                ? new SearchControl() : control.child();
        ExecutorService capPool = Executors.newFixedThreadPool(2);
        try {
            List<Future<List<Line>>> capFuts = new ArrayList<>();
            // מסלולים שונים קודם, עד שני עותקי־מופע למסלול
            List<List<String>> buckets = java.util.Arrays.asList(
                    Logic.captionTryOrder(manualUrls, manualKeys),
                    Logic.captionTryOrder(autoUrls, autoKeys));
            for (int bi = 0; bi < buckets.size(); bi++) {
                final List<String> bucket = buckets.get(bi);
                final String capSource = bi == 0
                        ? "כתוביות ידניות" : "כתוביות אוטומטיות";
                final long bucketDeadline = Math.min(deadlineMs,
                        System.currentTimeMillis() + 6000);
                capFuts.add(capPool.submit(() -> {
                    List<Line> bestCaps = new ArrayList<>();
                    for (int ui = 0, tried = 0; ui < bucket.size() && tried < 6;
                            ui++) {
                        long left = Logic.remainingMs(bucketDeadline,
                                System.currentTimeMillis());
                        if (left <= 0) break;
                        String url = bucket.get(ui);
                        boolean knownBase = false;
                        for (String bse : PIPED) {
                            if (url.startsWith(bse + "/")) knownBase = true;
                        }
                        if (!knownBase
                                && !Logic.allowedCaptionUrl(url)) continue;
                        tried++;
                        try {
                            List<Line> caps = Logic.parseCaptions(
                                    get(url, (int) Math.min(7000, left),
                                            capControl), capSource);
                            // לא רק מספר שורות: קטע צפוף של דקה לא
                            // מנצח כתוביות שמכסות את כל השיר.
                            double capsEnd = caps.isEmpty() ? 0
                                    : caps.get(caps.size() - 1).t;
                            double bestEnd = bestCaps.isEmpty() ? 0
                                    : bestCaps.get(
                                            bestCaps.size() - 1).t;
                            if (Logic.captionSetBetter(caps.size(),
                                    capsEnd, bestCaps.size(), bestEnd,
                                    song.durationSec)) {
                                bestCaps = caps;
                                bestEnd = capsEnd;
                            }
                            // 52.3: 120 שורות בתחילת שיר ארוך
                            // אינן כיסוי; ממשיכים למסלול מלא.
                            if (Logic.shouldStopCaptionTry(
                                    bestCaps.size(), bestEnd,
                                    song.durationSec)) {
                                break;
                            }
                        } catch (Exception ignored) {}
                    }
                    return bestCaps;
                }));
            }
            for (Future<List<Line>> f : capFuts) {
                try {
                    long left = Logic.remainingMs(deadlineMs,
                            System.currentTimeMillis());
                    List<Line> caps = f.get(Math.max(1, left),
                            TimeUnit.MILLISECONDS);
                    // 51.0: גם שורת כתוביות אחת של שיר קצר נכנסת
                    if (caps != null && !caps.isEmpty()) out.add(caps);
                } catch (Exception ignored) {}
            }
        } finally { capPool.shutdownNow(); capControl.cancel(); }
        // 52.4: שיר קצר של 2 שורות תיאור הוא מקור אמיתי;
        // גם כותרת שהוסרה מהתיאור לא מורידה אותו מתחת לסף.
        if (descTimed.size() >= 2) out.add(descTimed);
        if (descLines.size() >= 2) {
            // תיאור מלא לא־מתוזמן נכנס גם כשיש קטע מתוזמן קצר
            List<Line> desc = new ArrayList<>();
            for (String l : descLines) desc.add(new Line(l, -1, "תיאור", true));
            out.add(desc);
        }
        return out;
    }

    /** אתר מילים ציבורי נוסף, רק אם התוצאה ערבית באמת. */
    private static List<Line> fetchPublicLyricsSite(Song song,
            long deadlineMs) {
        return fetchPublicLyricsSite(song, deadlineMs, null);
    }
    private static List<Line> fetchPublicLyricsSite(Song song,
            long deadlineMs, SearchControl control) {
        List<Line> out = new ArrayList<>();
        try {
            String artist = song.channel == null ? "" : song.channel.trim()
                    .replaceAll("(?i)\\s*-\\s*Topic$", "").trim();
            String clean = Logic.cleanTitleForLyrics(song.titleAr);
            String title = (artist.isEmpty() ? clean
                    : clean.replace(artist, ""))
                    .replaceAll("^\\s*[-–—|:]\\s*", "").trim();
            // שם ערוץ אינו תמיד הזמר ("قناة أغاني"): "זמר - שיר"
            // מהכותרת הוא ניסיון נוסף, וגם הסדר ההפוך. כל ניסיון
            // נבדק מול חלק־הכותרת שלו, לא מול הכותרת המלאה.
            List<String[]> attempts = new ArrayList<>();
            java.util.Set<String> seenAttempt = new java.util.HashSet<>();
            String[] dash = Logic.titlePartsForLyrics(song.titleAr);
            if (dash.length >= 2) {
                for (String[] pair : new String[][]{
                        {dash[0].trim(), dash[1].trim()},
                        {dash[1].trim(), dash[0].trim()}}) {
                    if (!pair[0].isEmpty() && !pair[1].isEmpty()
                            && seenAttempt.add(pair[0] + "\n" + pair[1])) {
                        attempts.add(pair);
                    }
                }
            }
            if (!artist.isEmpty() && !title.isEmpty()
                    && seenAttempt.add(artist + "\n" + title)) {
                attempts.add(new String[]{artist, title});
            }
            // 54.3: ניסיון לטיני אמיתי לאתר המילים
            String[] latinAttempt = Logic.latinLyricsAttempt(
                    song.titleAr, song.channel, song.titleHe);
            if (latinAttempt != null
                    && seenAttempt.add(latinAttempt[0] + "\n"
                            + latinAttempt[1])) {
                attempts.add(latinAttempt);
            }
            // 52.6: כל הניסיונות במקביל — ניסיון ראשון
            // תקוע (זמר/שיר בסדר הפוך) לא שורף את הדדליין
            // וחוסם את הניסיון הנכון שאחריו. שער הקבלה
            // (כותרת בתוך המילים) נשאר כמו שהוא.
            final SearchControl siteControl = control == null
                    ? new SearchControl() : control.child();
            ExecutorService sitePool = Executors
                    .newFixedThreadPool(
                            Math.max(1, attempts.size()));
            try {
                java.util.concurrent.ExecutorCompletionService<
                        List<Line>> ecs =
                        new java.util.concurrent
                                .ExecutorCompletionService<>(
                                        sitePool);
                for (String[] attempt : attempts) {
                    ecs.submit(() -> {
                        List<Line> got = new ArrayList<>();
                        long leftMs = Logic.remainingMs(
                                deadlineMs,
                                System.currentTimeMillis());
                        if (leftMs <= 300) return got;
                        String url = "https://api.lyrics.ovh/v1/"
                                + URLEncoder.encode(attempt[0],
                                        "UTF-8")
                                        .replace("+", "%20") + "/"
                                + URLEncoder.encode(attempt[1],
                                        "UTF-8")
                                        .replace("+", "%20");
                        JSONObject data = new JSONObject(get(url,
                                (int) Math.min(4000, leftMs),
                                siteControl));
                        List<String> plain = new ArrayList<>();
                        for (String raw : data
                                .optString("lyrics")
                                .split("\\n")) {
                            String v = Logic.arabicLineText(
                                    raw.trim());
                            if (!v.isEmpty()) plain.add(v);
                        }
                        if (Logic.publicLyricsAcceptable(plain,
                                attempt[1])) {
                            for (String l : plain) {
                                got.add(new Line(l, -1,
                                        "אתר מילים", true));
                            }
                        }
                        return got;
                    });
                }
                for (int done = 0; done < attempts.size();
                        done++) {
                    long leftMs = Logic.remainingMs(deadlineMs,
                            System.currentTimeMillis());
                    if (leftMs <= 0) break;
                    Future<List<Line>> f = ecs.poll(leftMs,
                            TimeUnit.MILLISECONDS);
                    if (f == null) break;
                    try {
                        List<Line> got = f.get();
                        if (got != null && !got.isEmpty()) {
                            return got;
                        }
                    } catch (Exception ignored) {}
                }
            } finally {
                sitePool.shutdownNow();
                siteControl.cancel();
            }
        } catch (Exception ignored) {}
        return out;
    }

    /**
     * כל המקורות במקביל ומסונכרנים: כתוביות, תיאור, מאגר מתוזמן
     * ואתר מילים ציבורי מתמזגים לתעתיק אחד, עם תיקון בין מקורות.
     * בלי הורדת שמע ובלי עקיפת יוטיוב.
     */
    static List<Line> fetchLyrics(Song song) {
        return fetchLyrics(song, null);
    }

    /** קטלוג מוכן הוא מקור נוסף למיזוג, לא תחליף שנמחק מהרשת. */
    static List<Line> fetchLyrics(Song song, List<Line> catalogLines) {
        return fetchLyrics(song, catalogLines, null);
    }
    static List<Line> fetchLyrics(Song song, List<Line> catalogLines,
                                  SearchControl control) {
        return fetchLyrics(song, catalogLines, control, null);
    }
    /** שורות משתמש (הדבקה/שמיעה) הן מקור מיזוג מוגן, לא נדרסות. */
    private static final java.util.concurrent.Semaphore
            LYRICS_GATE = new java.util.concurrent.Semaphore(
                    Logic.LYRICS_FETCH_PARALLEL, true);
    static List<Line> fetchLyrics(Song song, List<Line> catalogLines,
                                  SearchControl control,
                                  List<Line> userLines) {
        if (song == null) return new ArrayList<>();
        boolean gateHeld = false;
        long gateDeadline = System.currentTimeMillis() + 15000;
        try {
            while (!LYRICS_GATE.tryAcquire(250,
                    TimeUnit.MILLISECONDS)) {
                if (control != null && control.cancelled()) {
                    // ביטול בתור לא מוחק קטלוג/שורות משתמש ביד
                    return Logic.localLyricsFallback(catalogLines,
                            userLines, song.durationSec);
                }
                if (System.currentTimeMillis() > gateDeadline) {
                    return Logic.localLyricsFallback(catalogLines,
                            userLines, song.durationSec);
                }
            }
            gateHeld = true;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            // הפרעה בתור לא מוחקת קטלוג/שורות משתמש שכבר יש ביד
            return Logic.localLyricsFallback(catalogLines,
                    userLines, song.durationSec);
        }
        try {
            return fetchLyricsInner(song, catalogLines, control,
                    userLines);
        } finally {
            if (gateHeld) LYRICS_GATE.release();
        }
    }
    private static List<Line> fetchLyricsInner(Song song,
            List<Line> catalogLines, SearchControl control,
            List<Line> userLines) {
        // בקרת־בן לכל מקורות המילים: מה שלא הספיק עד הדדליין
        // מנותק באמת בסוף, בלי לבטל את בקרת הקורא.
        final SearchControl lyricsControl = control == null
                ? new SearchControl() : control.child();
        ExecutorService pool = Executors.newFixedThreadPool(4);
        // תקציב זמן לכל דלי בתוך מועד כולל: וידאו/מאגר/אתר במקביל
        final long startMs = System.currentTimeMillis();
        final long deadline = startMs + 12000;
        try {
            Future<List<List<Line>>> video = pool.submit(
                    () -> fetchVideoText(song, startMs + 9500,
                            lyricsControl));
            Future<List<List<Line>>> db = pool.submit(
                    () -> fetchLrclibSources(song, startMs + 10500,
                            lyricsControl));
            Future<List<Line>> site = pool.submit(
                    () -> fetchPublicLyricsSite(song, startMs + 8500,
                            lyricsControl));
            List<List<Line>> sources = new ArrayList<>();
            try {
                // רזרבה למאגר/אתר: וידאו איטי לא בולע את כל הדדליין
                long left = Logic.remainingMs(deadline - 2500,
                        System.currentTimeMillis());
                if (video.isDone()) sources.addAll(video.get());
                else if (left > 0) sources.addAll(
                        video.get(left, TimeUnit.MILLISECONDS));
            } catch (Exception ignored) { /* לא מבטלים: כתוביות מאוחרות עדיין נאספות למטה */ }
            try {
                long left = Logic.remainingMs(deadline,
                        System.currentTimeMillis());
                List<List<Line>> l = db.isDone() || left > 0
                        ? db.get(Math.max(1, left), TimeUnit.MILLISECONDS)
                        : new ArrayList<>();
                sources.addAll(l);
            } catch (Exception ignored) { db.cancel(true); }
            try {
                long left = Logic.remainingMs(deadline,
                        System.currentTimeMillis());
                List<Line> l = site.isDone() || left > 0
                        ? site.get(Math.max(1, left), TimeUnit.MILLISECONDS)
                        : new ArrayList<>();
                if (!l.isEmpty()) sources.add(l);
            } catch (Exception ignored) { site.cancel(true); }
            // כתוביות שסיימו בזמן ההמתנה למאגר/אתר לא נזרקות;
            // ממתינים להן עד הדדליין המלא אם עוד לא נאספו.
            try {
                if (!video.isDone()) {
                    long left = Logic.remainingMs(deadline,
                            System.currentTimeMillis());
                    if (left > 0) {
                        List<List<Line>> late = video.get(left,
                                TimeUnit.MILLISECONDS);
                        for (List<Line> src : late) {
                            if (!sources.contains(src)) sources.add(src);
                        }
                    }
                }
                if (video.isDone()) {
                    List<List<Line>> late = video.get();
                    for (List<Line> src : late) {
                        if (!sources.contains(src)) sources.add(src);
                    }
                }
            } catch (Exception ignored) {}
            if (catalogLines != null && !catalogLines.isEmpty()) {
                sources.add(new ArrayList<>(catalogLines));
            }
            if (userLines != null && !userLines.isEmpty()) {
                sources.add(new ArrayList<>(userLines));
            }
            List<Line> merged = Logic.mergeLyricSources(sources,
                    song.durationSec);
            if (!merged.isEmpty()
                    && Translit.isEgyptianJeemContext(song.titleAr,
                            song.channel)) {
                List<Line> eg = new ArrayList<>();
                for (Line l : merged) {
                    boolean user = l.source != null
                            && (l.source.contains("תיקון אישי")
                                || l.source.contains("הדבקת")
                                || l.source.contains("שמיעה"));
                    // 50.4: מסמנים מקור מצרי כדי שהמטמון ישמור
                    // את התעתיק עם ג׳ כמו שהוא גם אופליין.
                    eg.add(user ? l : new Line(l.ar,
                            Translit.egyptianJeem(l.he), l.t,
                            l.source == null || l.source.contains("מצרי")
                                    ? l.source : l.source + "·מצרי",
                            l.estimated));
                }
                return eg;
            }
            if (!merged.isEmpty()) return merged;
        } finally { pool.shutdownNow(); lyricsControl.cancel(); }
        // מיזוג ריק לא מוחק קטלוג/שורות משתמש שכבר היו ביד
        return Logic.localLyricsFallback(catalogLines, userLines,
                song.durationSec);
    }

    static List<Line> fetchLyrics(String arabicTitle) {
        return fetchLyrics(new Song("", arabicTitle, "", 0));
    }

    /** דף תוצאות עם אסימון המשך ("הצג עוד" עד מיצוי). */
    static final class SearchPage {
        final List<Song> songs = new ArrayList<>();
        String nextToken;   // אסימון Piped לדף הבא, null אם נגמר
        String base;        // מופע Piped שנתן את האסימון
        String query;       // הצורה שהאסימון שייך לה
        boolean error;      // שגיאה אינה סוף: אפשר לנסות שוב
        boolean partial;    // חלקי: דדליין לפני כל המקורות
        final List<String[]> nextTokens = new ArrayList<>();
        boolean exhausted() {
            return !error && !partial && nextTokens.isEmpty()
                    && (nextToken == null || nextToken.isEmpty());
        }
    }

    /** ניסיון מופעים אחרים לאותו אסימון. סיבוב לפי שאילתה+
        מופע (אסימון ממתין קבוע לא נועל אותם 3 מופעים מתים),
        ריק ממתין אינו הצלחה, ושגיאה שומרת אסימון עם מופע
        אחרון שנוסה כדי שהלחיצה הבאה תסובב הלאה. */
    private static SearchPage pipedFallback(String base, String query,
            String rawQuery, String token, SearchControl control,
            String filterQuery) {
        boolean pending = Logic.isPendingFirstToken(token);
        int maxTries = pending ? 3 : 2;
        int rot = Math.floorMod((query + "|" + base + "|" + token)
                .hashCode(), PIPED.length);
        java.util.List<String> candidates = new ArrayList<>();
        for (int ri = 0; ri < PIPED.length
                && candidates.size() < maxTries; ri++) {
            String other = PIPED[(rot + ri) % PIPED.length];
            if (!other.equals(base)) candidates.add(other);
        }
        if (candidates.isEmpty()
                || (control != null && control.cancelled())) {
            return null;
        }
        // במקביל עם דדליין: מופע תלוי לא מעכב "הצג עוד"
        // בשרשרת של timeout־ים, והמנצח מנתק את השאר.
        final SearchControl child = control == null
                ? new SearchControl() : control.child();
        ExecutorService pool = Executors.newFixedThreadPool(
                candidates.size());
        SearchPage lastEmpty = null;
        String lastErrorBase = null;
        boolean anyError = false;
        long deadline = System.currentTimeMillis() + 12000;
        try {
            java.util.concurrent.ExecutorCompletionService<SearchPage>
                    ecs = new java.util.concurrent
                            .ExecutorCompletionService<>(pool);
            for (String other : candidates) {
                ecs.submit(() -> pipedSearch(other, query, rawQuery,
                        token, child, false, filterQuery));
            }
            long graceDeadline = deadline;
            for (int done = 0; done < candidates.size(); done++) {
                long left = Logic.remainingMs(
                        Math.min(deadline, graceDeadline),
                        System.currentTimeMillis());
                if (left <= 0) {
                    if (lastEmpty == null
                            || lastEmpty.nextToken == null) {
                        anyError = true;
                    }
                    break;
                }
                Future<SearchPage> f;
                try {
                    f = ecs.poll(left, TimeUnit.MILLISECONDS);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    anyError = true;
                    break;
                }
                if (f == null) {
                    if (lastEmpty == null
                            || lastEmpty.nextToken == null) {
                        anyError = true;
                    }
                    break;
                }
                SearchPage alt;
                try { alt = f.get(); }
                catch (Exception e) { anyError = true; continue; }
                if (alt == null) { anyError = true; continue; }
                if (!alt.error && !alt.songs.isEmpty()) return alt;
                // דף ריק עם אסימון המשך הוא דף תקין, אבל לא
                // מנצח מיד מופע מקביל שמחזיק שירים באותו דף:
                // חסד קצר, אחרת שירי הדף הזה אובדים לתמיד.
                if (!alt.error && alt.nextToken != null) {
                    if (lastEmpty == null) {
                        graceDeadline = Math.min(deadline,
                                System.currentTimeMillis() + 1200);
                    }
                    lastEmpty = alt;
                    continue;
                }
                if (alt.error) {
                    anyError = true;
                    lastErrorBase = alt.base;
                } else lastEmpty = alt;
            }
        } finally { pool.shutdownNow(); child.cancel(); }
        if (lastEmpty != null && lastEmpty.nextToken != null) {
            return lastEmpty;
        }
        if (anyError) {
            String errBase = lastErrorBase != null ? lastErrorBase
                    : candidates.get(candidates.size() - 1);
            SearchPage err = new SearchPage();
            err.base = errBase;
            err.query = query;
            err.error = control == null || !control.cancelled();
            err.nextToken = token;
            err.nextTokens.add(new String[]{errBase, query, token});
            return err;
        }
        return lastEmpty;
    }

    private static SearchPage pipedSearch(String base, String query, String token,
                                          SearchControl control) {
        return pipedSearch(base, query, query, token, control);
    }
    private static SearchPage pipedSearch(String base, String query,
                                          String rawQuery, String token,
                                          SearchControl control) {
        return pipedSearch(base, query, rawQuery, token, control, true);
    }

    private static SearchPage pipedSearch(String base, String query,
                                          String rawQuery, String token,
                                          SearchControl control,
                                          boolean allowFallback) {
        return pipedSearch(base, query, rawQuery, token, control,
                allowFallback, null);
    }
    private static SearchPage pipedSearch(String base, String query,
                                          String rawQuery, String token,
                                          SearchControl control,
                                          boolean allowFallback,
                                          String filterQuery) {
        // בסיס מאסימון שמור/גיבוי חייב להיות מופע ידוע:
        // אחרת "הצג עוד" פונה למארח שרירותי מהמצב השמור.
        boolean knownBase = false;
        for (String b : PIPED) if (b.equals(base)) knownBase = true;
        if (!knownBase) base = PIPED[0];
        SearchPage page = new SearchPage();
        page.base = base;
        try {
            String url = base + "/search?q=" + URLEncoder.encode(query, "UTF-8")
                    + "&filter=videos"
                    + (token == null || token.isEmpty()
                            || Logic.isPendingFirstToken(token) ? ""
                       : "&nextpage=" + URLEncoder.encode(token, "UTF-8"));
            JSONObject data = new JSONObject(get(url, 9000, control));
            Map<String, Song> into = new LinkedHashMap<>();
            parseItems(data, into);
            // 49.3: "הצג עוד" מסנן מול השאילתה המקורית, לא מול
            // צורת־ז'אנר (موال/عود) שמחלישה את שער הערבית.
            page.songs.addAll(familyArabicOnly(
                    new ArrayList<>(into.values()),
                    filterQuery == null || filterQuery.isEmpty()
                            ? query : filterQuery, rawQuery));
            String next = data.optString("nextpage", "");
            // אסימון שחוזר על עצמו אינו דף הבא: בלעדיו "הצג עוד"
            // לולא לנצח על אותם דפים כפולים ולא מגיע לסוף.
            page.nextToken = next.isEmpty() || "null".equals(next)
                    || next.equals(token) ? null : next;
            page.query = query;
            if (page.nextToken != null) {
                page.nextTokens.add(new String[]{base, query,
                        page.nextToken});
            }
            // צורה ממתינה שחזרה ריקה ממופע אחד אינה מוצה:
            // מופע אחר יכול להחזיק את התוצאות שלה.
            if (allowFallback && token != null && !token.isEmpty()
                    && page.songs.isEmpty() && page.nextToken == null
                    && (control == null || !control.cancelled())) {
                SearchPage alt = pipedFallback(base, query, rawQuery,
                        token, control, filterQuery);
                if (alt != null && (alt.error
                        || !alt.songs.isEmpty()
                        || alt.nextToken != null)) return alt;
            }
        } catch (Exception ignored) {
            // צורה ממתינה היא דף ראשון: מופע מת אחד לא חוסם אותה
            // לנצח, מופע אחר יכול לתת את אותו דף ראשון.
            // מופע שמת באמצע עימוד לא תוקע את "הצג עוד" לנצח:
            // אותו אסימון המשך מנוסה בעוד מופעים לפני שגיאה.
            if (allowFallback && token != null && !token.isEmpty()
                    && (control == null || !control.cancelled())) {
                SearchPage alt = pipedFallback(base, query, rawQuery,
                        token, control, filterQuery);
                if (alt != null) return alt;
            }
            // שגיאה ≠ סוף: שומרים אסימון לניסיון חוזר
            page.error = control == null || !control.cancelled();
            page.nextToken = token;
            page.query = query;
            if (token != null && !token.isEmpty()) {
                page.nextTokens.add(new String[]{base, query, token});
            }
        }
        return page;
    }

    /**
     * חיפוש מלא עם עימוד: דף ראשון מכמה מקורות במקביל (מיזוג), והמשך
     * מהמקור שנתן הכי הרבה תוצאות, עד שאין עוד דפים.
     */
    static SearchPage searchPaged(String arabicQuery, String rawQuery,
                                  boolean dataSaver, String token, String tokenBase) {
        return searchPaged(arabicQuery, rawQuery, dataSaver, token,
                tokenBase, null);
    }

    static SearchPage searchPaged(String arabicQuery, String rawQuery,
                                  boolean dataSaver, String token,
                                  String tokenBase, SearchControl control) {
        if (token != null && !token.isEmpty() && tokenBase != null) {
            // URL לפי צורת האסימון, סינון לפי השאילתה המקורית
            String original = familyQueryToArabic(rawQuery,
                    Logic.queryToArabic(rawQuery));
            return pipedSearch(tokenBase, arabicQuery, rawQuery, token,
                    control, true,
                    original == null || original.isEmpty()
                            ? arabicQuery : original);
        }
        return searchFirst(arabicQuery, rawQuery, dataSaver, null, control);
    }

    /** אלבום/רשימה אמיתיים מהערוץ, לא חיפוש מילות־מפתח. */
    static final class Playlist {
        final String id, title, uploader, kind;
        final long videos;
        Playlist(String id, String title, String uploader, long videos) {
            this(id, title, uploader, videos, "playlist");
        }
        Playlist(String id, String title, String uploader,
                long videos, String kind) {
            this.id = id; this.title = title;
            this.uploader = uploader; this.videos = videos;
            this.kind = kind == null || kind.trim().isEmpty()
                    ? "playlist" : kind.trim().toLowerCase();
        }
        String titleHe() {
            return Translit.arabicToHebrew(title,
                    Translit.isEgyptianJeemContext(title, uploader));
        }
    }
    static List<Playlist> parsePlaylists(JSONObject data) {
        List<Playlist> out = new ArrayList<>();
        JSONArray items = data == null ? null
                : data.optJSONArray("items");
        if (items == null && data != null) {
            items = data.optJSONArray("relatedStreams");
        }
        if (items == null && data != null) {
            items = data.optJSONArray("results");
        }
        if (items == null && data != null) {
            items = data.optJSONArray("videos");
        }
        if (items == null) return out;
        java.util.Set<String> seen = new java.util.HashSet<>();
        for (int i = 0; i < items.length(); i++) {
            JSONObject it = items.optJSONObject(i);
            if (it == null) continue;
            // סרטון עם list= בכתובת אינו אלבום; ערוץ אינו רשימה.
            // אלבום (type=album) הוא רשימה לכל דבר.
            String type = it.optString("type", "");
            if (!type.isEmpty() && !type.equalsIgnoreCase("playlist")
                    && !type.equalsIgnoreCase("album")) continue;
            String url = it.optString("url", "");
            String id = Logic.playlistUrlId(url,
                    type.equalsIgnoreCase("album") ? "playlist" : type);
            if (!Logic.playlistIdOk(id)) {
                id = it.optString("playlistId", "").trim();
            }
            if (!Logic.playlistIdOk(id)) {
                // צורת Lemnos: id הוא אובייקט {playlistId:...},
                // כמו videoId בתוצאות שיר — לא רק מחרוזת.
                JSONObject idObj = it.optJSONObject("id");
                if (idObj != null) {
                    id = idObj.optString("playlistId", "").trim();
                }
            }
            if (!Logic.playlistIdOk(id)) {
                // מזהה ישיר בשדה id, לא רק בכתובת/playlistId
                String idStr = it.optString("id", "").trim();
                if (Logic.playlistIdOk(idStr)) id = idStr;
            }
            JSONObject sn = it.optJSONObject("snippet");
            // "null" בשדה אחד לא חוסם כותרת/ערוץ תקינים בשדה אחר
            // כותרת מלאה מנצחת שם חתוך, לא הראשונה בשדה
            String title = Logic.chooseBetterTitle(
                    Logic.cleanSearchField(it.optString("name")),
                    Logic.chooseBetterTitle(
                            Logic.cleanSearchField(
                                    it.optString("title")),
                            Logic.cleanSearchField(sn == null ? null
                                    : sn.optString("title"))));
            String uploader = "";
            for (String cand : new String[]{
                    it.optString("uploaderName"),
                    it.optString("uploader"),
                    it.optString("author"),
                    it.optString("channelTitle"),
                    sn == null ? null : sn.optString("channelTitle")}) {
                String clean = Logic.cleanSearchField(cand);
                if (!clean.isEmpty()) {
                    uploader = uploader.isEmpty() ? clean
                            : Logic.chooseBetterChannel(uploader, clean);
                }
            }
            if (!Logic.playlistIdOk(id) || title.isEmpty()
                    || title.equalsIgnoreCase("null")
                    || !seen.add(id)) continue;
            // videos כמערך הוא רשימת הסרטונים עצמה: האורך
            // הוא המונה, לא המספר הראשון בתוך ה־JSON.
            JSONArray vids = it.optJSONArray("videos");
            out.add(new Playlist(id, title, uploader,
                    Logic.playlistVideoCount(
                            vids != null
                                    ? String.valueOf(vids.length())
                                    : it.optString("videos"),
                            it.optString("videoCount"),
                            it.optString("video_count"),
                            it.optString("count"),
                            it.optString("countText"),
                            it.optString("itemCount"),
                            it.optString("totalVideos")),
                    type.equalsIgnoreCase("album")
                            ? "album" : "playlist"));
        }
        return out;
    }
    static List<Playlist> searchPlaylists(String query,
                                          SearchControl control) {
        return searchPlaylists(query, control, "", "");
    }
    /** 51.0: סינון שייכות לזמר לפני תקרת 24 — 24 רשימות
     *  לא־שייכות לא חוסמות את האלבום האמיתי במופע מאוחר. */
    static List<Playlist> searchPlaylists(String query,
                                          SearchControl control,
                                          String artistAr,
                                          String artistHe) {
        // 58.1+...+59.6: בקשת נעליים/תיקים/שעונים/
        // כובעים/חולצות/שמלות/מכנסיים/מעילים/צעיפים/
        // כפפות/גרביים/חגורות/עניבות/ארנקים/תכשיטים־
        // חלקים/סلسلة/مجوهرات מפורשת לאלבומים מחפשת
        // أحذية/حقائب/ساعة/قبعة/قميص/فستان/بنطلون/
        // معطف/وشاح/قفازات/جوارب/أحزمة/ربطة عنق/محافظ/
        // أقراط/قلادة/سوار/خاتم/سلسلة/مجوهرات אמיתית;
        // שאילתת דף־זמר רגילה לא נוגעת, ושאילתה ערבית
        // אמיתית לא מומרת שוב.
        if ((shoesExplicitQuery(query)
                    || bagsExplicitQuery(query)
                    || (watchExplicitQuery(query)
                        && !watchSongOnlyQuery(query))
                    || (hatExplicitQuery(query)
                        && !hatSongOnlyQuery(query))
                    || (shirtExplicitQuery(query)
                        && !shirtSongOnlyQuery(query))
                    || (dressExplicitQuery(query)
                        && !dressSongOnlyQuery(query))
                    || pantsExplicitQuery(query)
                    || (coatExplicitQuery(query)
                        && !coatSongOnlyQuery(query))
                    || (scarfExplicitQuery(query)
                        && !scarfSongOnlyQuery(query))
                    || glovesExplicitQuery(query)
                    || socksExplicitQuery(query)
                    || beltsExplicitQuery(query)
                    || (tiesExplicitQuery(query)
                        && !tiesSongOnlyQuery(query))
                    || walletsExplicitQuery(query)
                    || (jewelryExplicitQuery(query)
                        && !jewelrySongOnlyQuery(query))
                    || (chainJewelryExplicitQuery(query)
                        && !chainJewelrySongOnlyQuery(
                                query))
                    || (umbrellaExplicitQuery(query)
                        && !umbrellaSongOnlyQuery(query))
                    || (makeupExplicitQuery(query)
                        && !makeupSongOnlyQuery(query))
                    || (lampExplicitQuery(query)
                        && !lampSongOnlyQuery(query))
                    || (flashlightExplicitQuery(query)
                        && !flashlightSongOnlyQuery(
                            query))
                    || (keysExplicitQuery(query)
                        && !keysSongOnlyQuery(query))
                    || (locksExplicitQuery(query)
                        && !locksSongOnlyQuery(query))
                    || (doorsExplicitQuery(query)
                        && !doorsSongOnlyQuery(query))
                    || (windowsExplicitQuery(query)
                        && !windowsSongOnlyQuery(
                            query))
                    || (mirrorsExplicitQuery(query)
                        && !mirrorsSongOnlyQuery(
                            query))
                    || (curtainsExplicitQuery(query)
                        && !curtainsSongOnlyQuery(
                            query))
                    || (sofasExplicitQuery(query)
                        && !sofasSongOnlyQuery(
                            query))
                    || (chairsExplicitQuery(query)
                        && !chairsSongOnlyQuery(
                            query))
                    || (bedsExplicitQuery(query)
                        && !bedsSongOnlyQuery(
                            query))
                    || (tablesExplicitQuery(query)
                        && !tablesSongOnlyQuery(
                            query)))
                && !Logic.noiseWordHit(query, "حذاء")
                && !Logic.noiseWordHit(query, "أحذية")
                && !Logic.noiseWordHit(query, "كوتشي")
                && !Logic.noiseWordHit(query, "جزمة")
                && !Logic.noiseWordHit(query, "حقيبة")
                && !Logic.noiseWordHit(query, "حقائب")
                && !Logic.noiseWordHit(query, "شنطة")
                && !Logic.noiseWordHit(query, "شنط")
                && !Logic.noiseWordHit(query, "ساعة")
                && !Logic.noiseWordHit(query, "ساعات")
                && !Logic.noiseWordHit(query, "قبعة")
                && !Logic.noiseWordHit(query, "قبعات")
                && !hatCapArabicHit(query)
                && !Logic.noiseWordHit(query, "طاقية")
                && !Logic.noiseWordHit(query, "طاقيات")
                && !Logic.noiseWordHit(query, "قميص")
                && !Logic.noiseWordHit(query, "قمصان")
                && !Logic.noiseWordHit(query, "تيشيرت")
                && !Logic.noiseWordHit(query, "هودي")
                && !Logic.noiseWordHit(query, "هوديز")
                && !Logic.noiseWordHit(query, "سويتشيرت")
                && !Logic.noiseWordHit(query, "فستان")
                && !Logic.noiseWordHit(query, "فساتين")
                && !Logic.noiseWordHit(query, "تنورة")
                && !Logic.noiseWordHit(query, "تنانير")
                && !Logic.noiseWordHit(query, "بنطلون")
                && !Logic.noiseWordHit(query, "بناطيل")
                && !Logic.noiseWordHit(query, "سروال")
                && !Logic.noiseWordHit(query, "سراويل")
                && !Logic.noiseWordHit(query, "جينز")
                && !Logic.noiseWordHit(query, "معطف")
                && !Logic.noiseWordHit(query, "معاطف")
                && !Logic.noiseWordHit(query, "جاكيت")
                && !Logic.noiseWordHit(query, "جاكيتات")
                && !Logic.noiseWordHit(query, "سترة")
                && !Logic.noiseWordHit(query, "سترات")
                && !Logic.noiseWordHit(query, "وشاح")
                && !Logic.noiseWordHit(query, "أوشحة")
                && !Logic.noiseWordHit(query, "شال")
                && !Logic.noiseWordHit(query, "شالات")
                && !Logic.noiseWordHit(query, "منديل")
                && !Logic.noiseWordHit(query, "مناديل")
                && !Logic.noiseWordHit(query, "طرحة")
                && !Logic.noiseWordHit(query, "طرحات")
                && !Logic.noiseWordHit(query, "قفازات")
                && !Logic.noiseWordHit(query, "قفاز")
                && !Logic.noiseWordHit(query, "جوارب")
                && !Logic.noiseWordHit(query, "جورب")
                && !Logic.noiseWordHit(query, "أحزمة")
                && !Logic.noiseWordHit(query, "حزام")
                && !Logic.noiseWordHit(query, "ربطة عنق")
                && !Logic.noiseWordHit(query, "ربطات عنق")
                && !Logic.noiseWordHit(query, "كرافات")
                && !Logic.noiseWordHit(query, "محفظة")
                && !Logic.noiseWordHit(
                        walletsStripProvince(
                                walletsStripSchool(query)),
                        "محافظ")
                && !Logic.noiseWordHit(query, "جزدان")
                && !Logic.noiseWordHit(query, "جزادين")
                && !Logic.noiseWordHit(query, "أقراط")
                && !Logic.noiseWordHit(query, "قرط")
                && !Logic.noiseWordHit(query, "قلائد")
                && !Logic.noiseWordHit(query, "قلادة")
                && !Logic.noiseWordHit(query, "أساور")
                && !Logic.noiseWordHit(query, "سوار")
                && !Logic.noiseWordHit(
                        jewelryStripSong(query), "خواتم")
                && !Logic.noiseWordHit(
                        jewelryStripSong(query), "خاتم")
                && !Logic.noiseWordHit(
                        chainJewelryStripSong(query),
                        "سلسلة")
                && !Logic.noiseWordHit(query, "سلاسل")
                && !Logic.noiseWordHit(query, "جنزير")
                && !Logic.noiseWordHit(query, "جنازير")
                && !Logic.noiseWordHit(query, "مجوهرات")
                && !Logic.noiseWordHit(
                        umbrellaStripSong(query), "مظلة")
                && !Logic.noiseWordHit(query, "مظلات")
                && !Logic.noiseWordHit(
                        umbrellaStripSong(query), "شمسية")
                && !Logic.noiseWordHit(query, "شماسي")
                && !Logic.noiseWordHit(
                        makeupStripSong(query), "مكياج")
                && !Logic.noiseWordHit(query, "أحمر شفاه")
                && !Logic.noiseWordHit(
                        query, "أحمر الشفاه")
                && !Logic.noiseWordHit(query, "روج")
                && !Logic.noiseWordHit(
                        lampStripSong(query), "مصباح")
                && !Logic.noiseWordHit(query, "مصابيح")
                && !Logic.noiseWordHit(
                        lampStripSong(query), "فانوس")
                && !Logic.noiseWordHit(query, "فوانيس")
                && !Logic.noiseWordHit(query,
                        "قاعدة الشموع")
                && !Logic.noiseWordHit(
                        flashlightStripSong(query),
                        "كشاف")
                && !Logic.noiseWordHit(query,
                        "كشافات")
                && !Logic.noiseWordHit(query,
                        "مصباح يدوي")
                && !Logic.noiseWordHit(
                        keysStripSong(query), "مفتاح")
                && !Logic.noiseWordHit(query,
                        "مفاتيح")
                && !Logic.noiseWordHit(
                        locksStripSong(query), "قفل")
                && !Logic.noiseWordHit(query,
                        "أقفال")
                && !Logic.noiseWordHit(
                        doorsStripSong(query), "باب")
                && !Logic.noiseWordHit(query,
                        "أبواب")
                && !Logic.noiseWordHit(
                        windowsStripSong(query), "شباك")
                && !Logic.noiseWordHit(query,
                        "شبابيك")
                && !Logic.noiseWordHit(query,
                        "نافذة")
                && !Logic.noiseWordHit(query,
                        "نوافذ")
                && !Logic.noiseWordHit(
                        mirrorsStripSong(query), "مرآة")
                && !Logic.noiseWordHit(query,
                        "مرايا")
                && !Logic.noiseWordHit(
                        curtainsStripSong(query), "ستارة")
                && !Logic.noiseWordHit(query,
                        "ستائر")
                && !Logic.noiseWordHit(
                        sofasStripSong(query), "كنبة")
                && !Logic.noiseWordHit(query,
                        "كنبات")
                && !Logic.noiseWordHit(query,
                        "كنب")
                && !Logic.noiseWordHit(
                        chairsStripSong(query), "كرسي")
                && !Logic.noiseWordHit(query,
                        "كراسي")
                && !Logic.noiseWordHit(
                        bedsStripSong(query), "سرير")
                && !Logic.noiseWordHit(query,
                        "أسرة")
                && !Logic.noiseWordHit(
                        tablesStripSong(query), "طاولة")
                && !Logic.noiseWordHit(query,
                        "طاولات")) {
            query = familyQueryToArabic(query,
                    Logic.queryToArabic(query));
        }
        List<Playlist> out = new ArrayList<>();
        // 53.7: מכסה לכל סוג בנפרד (24 אלבומים + 24 רשימות)
        // ושדרוג סוג: אותו מזהה שהגיע קודם כרשימה ואחר כך
        // כאלבום רשמי נשאר אלבום, לא נחסם בסדר ההגעה.
        java.util.Map<String, Integer> indexById =
                new java.util.HashMap<>();
        int[] kindCounts = new int[2]; // [אלבומים, רשימות]
        // במקביל עם דדליין כולל: מופע תלוי לא מעכב דף זמר.
        // 50.5: גלים של 4 מופעים — אם הראשונים מתים/ריקים
        // ממשיכים לשאר המופעים באותו דדליין, במקום "אין
        // אלבומים" כשהמופע החמישי דווקא חי.
        final SearchControl child = control == null
                ? new SearchControl() : control.child();
        // 52.6: גל = 4 מופעים × 3 מסננים = 12 משימות;
        // מאגר של 4 חוטים הריץ אותן ב־3 סבבים, גל תקוע
        // שרף את כל הדדליין ומופעים מאוחרים לא נוסו בכלל.
        ExecutorService pool = Executors.newFixedThreadPool(
                Math.min(4, PIPED.length)
                        * Logic.playlistSearchFilters().length);
        long deadline = System.currentTimeMillis() + 12000;
        try {
            // כל האלבומים: גל ראשון עם אלבום אחד לא עוצר את
            // שאר המופעים, עד 24 או הדדליין הכולל.
            for (int offset = 0; offset < PIPED.length
                    && (kindCounts[0] < 24
                        || kindCounts[1] < 24); offset += 4) {
                if (control != null && control.cancelled()) break;
                long waveLeft = Logic.remainingMs(deadline,
                        System.currentTimeMillis());
                if (waveLeft <= 600) break;
                final int waveTimeout = (int) Math.max(800,
                        Math.min(4500, waveLeft));
                int wave = Math.min(4, PIPED.length - offset);
                java.util.concurrent.ExecutorCompletionService<
                        List<Playlist>> ecs =
                        new java.util.concurrent
                                .ExecutorCompletionService<>(pool);
                int taskCount = 0;
                // 52.3: playlists + music_albums +
                // music_playlists במקביל; אלבום רשמי בלי
                // "אלבום كامل" בכותרת לא נופל בין המסננים.
                for (int i = 0; i < wave; i++) {
                    final String base = PIPED[offset + i];
                    for (String filter
                            : Logic.playlistSearchFilters()) {
                        final String f = filter;
                        final String q = "playlists".equals(f)
                                ? query
                                : Logic.playlistBaseQuery(query);
                        taskCount++;
                        ecs.submit(() -> {
                            JSONObject firstPage = new JSONObject(
                                    get(base + "/search?q="
                                            + URLEncoder.encode(q,
                                                    "UTF-8")
                                            + "&filter=" + f,
                                            waveTimeout, child));
                            List<Playlist> got = new ArrayList<>(
                                    parsePlaylists(firstPage));
                            // 54.3: דף שני באותו מופע/מסנן —
                            // אלבום מעבר לדף ראשון לא נעלם עוד
                            String nextUrl = Logic
                                    .playlistNextPageUrl(base, q, f,
                                            firstPage.optString(
                                                    "nextpage", ""));
                            if (!nextUrl.isEmpty()) {
                                try {
                                    got.addAll(parsePlaylists(
                                            new JSONObject(get(
                                                    nextUrl,
                                                    waveTimeout,
                                                    child))));
                                } catch (Exception ignored) {}
                            }
                            List<Playlist> typed =
                                    new ArrayList<>();
                            for (Playlist pl : got) {
                                String kind = "music_albums"
                                        .equals(f) ? "album"
                                        : pl.kind;
                                typed.add(new Playlist(pl.id,
                                        pl.title, pl.uploader,
                                        pl.videos, kind));
                            }
                            return typed;
                        });
                    }
                }
                // אוספים לפי סדר הגעה — מופע תלוי לא שורף את
                // הדדליין וזורק אלבומים מוכנים מאחרים.
                for (int done = 0; done < taskCount; done++) {
                    try {
                        long left = Logic.remainingMs(deadline,
                                System.currentTimeMillis());
                        if (left <= 0) break;
                        Future<List<Playlist>> f = ecs.poll(left,
                                TimeUnit.MILLISECONDS);
                        if (f == null) break;
                        for (Playlist pl : f.get()) {
                            if (kindCounts[0] >= 24
                                    && kindCounts[1] >= 24) break;
                            // רשימת רעש/מסגור רומנטי אינה
                            // אלבום שירים בדף זמר, אלא אם
                            // השאילתה עצמה ביקשה זאת במפורש
                            if (familyPlaylistNoise(
                                    pl.title, query)) {
                                continue;
                            }
                            boolean owned = artistAr == null
                                    || artistAr.isEmpty()
                                    || familyPlaylistBelongs(
                                            pl.title, pl.uploader,
                                            artistAr, artistHe,
                                            shoesExplicitQuery(
                                                    query),
                                            bagsExplicitQuery(
                                                    query),
                                            watchExplicitQuery(
                                                    query)
                                                && !watchSongOnlyQuery(
                                                    query),
                                            hatExplicitQuery(
                                                    query)
                                                && !hatSongOnlyQuery(
                                                    query),
                                            shirtExplicitQuery(
                                                    query)
                                                && !shirtSongOnlyQuery(
                                                    query),
                                            dressExplicitQuery(
                                                    query)
                                                && !dressSongOnlyQuery(
                                                    query),
                                            pantsExplicitQuery(
                                                    query),
                                            coatExplicitQuery(
                                                    query)
                                                && !coatSongOnlyQuery(
                                                    query),
                                            scarfExplicitQuery(
                                                    query)
                                                && !scarfSongOnlyQuery(
                                                    query),
                                            glovesExplicitQuery(
                                                    query),
                                            socksExplicitQuery(
                                                    query),
                                            beltsExplicitQuery(
                                                    query),
                                            tiesExplicitQuery(
                                                    query)
                                                && !tiesSongOnlyQuery(
                                                    query),
                                            walletsExplicitQuery(
                                                    query),
                                            jewelryExplicitQuery(
                                                    query)
                                                && !jewelrySongOnlyQuery(
                                                    query),
                                            chainJewelryExplicitQuery(
                                                    query)
                                                && !chainJewelrySongOnlyQuery(
                                                    query),
                                            umbrellaExplicitQuery(
                                                    query)
                                                && !umbrellaSongOnlyQuery(
                                                    query),
                                            makeupExplicitQuery(
                                                    query)
                                                && !makeupSongOnlyQuery(
                                                    query),
                                            magnetExplicitQuery(
                                                    query),
                                            candleExplicitQuery(
                                                    query)
                                                && !candleSongOnlyQuery(
                                                    query),
                                            candlestickExplicitQuery(
                                                    query)
                                                && !candlestickSongOnlyQuery(
                                                    query),
                                            lampExplicitQuery(
                                                    query)
                                                && !lampSongOnlyQuery(
                                                    query),
                                            lampStandExplicitQuery(
                                                    query)
                                                && !lampSongOnlyQuery(
                                                    query),
                                            flashlightExplicitQuery(
                                                    query)
                                                && !flashlightSongOnlyQuery(
                                                    query),
                                            keysExplicitQuery(
                                                    query)
                                                && !keysSongOnlyQuery(
                                                    query),
                                            locksExplicitQuery(
                                                    query)
                                                && !locksSongOnlyQuery(
                                                    query),
                                            doorsExplicitQuery(
                                                    query)
                                                && !doorsSongOnlyQuery(
                                                    query),
                                            windowsExplicitQuery(
                                                    query)
                                                && !windowsSongOnlyQuery(
                                                    query),
                                            mirrorsExplicitQuery(
                                                    query)
                                                && !mirrorsSongOnlyQuery(
                                                    query),
                                            curtainsExplicitQuery(
                                                    query)
                                                && !curtainsSongOnlyQuery(
                                                    query),
                                            sofasExplicitQuery(
                                                    query)
                                                && !sofasSongOnlyQuery(
                                                    query),
                                            chairsExplicitQuery(
                                                    query)
                                                && !chairsSongOnlyQuery(
                                                    query),
                                            bedsExplicitQuery(
                                                    query)
                                                && !bedsSongOnlyQuery(
                                                    query),
                                            tablesExplicitQuery(
                                                    query)
                                                && !tablesSongOnlyQuery(
                                                    query));
                            if (!owned) continue;
                            boolean album = Logic
                                    .playlistKindMatches(
                                            pl.kind, pl.title, true);
                            Integer at = indexById.get(pl.id);
                            if (at != null) {
                                Playlist prev = out.get(at);
                                boolean prevAlbum = Logic
                                        .playlistKindMatches(
                                                prev.kind,
                                                prev.title, true);
                                if (album && !prevAlbum) {
                                    out.set(at, new Playlist(
                                            pl.id, pl.title,
                                            pl.uploader, pl.videos,
                                            "album"));
                                    kindCounts[0]++;
                                    kindCounts[1]--;
                                }
                                continue;
                            }
                            int slot = album ? 0 : 1;
                            if (kindCounts[slot] >= 24) continue;
                            indexById.put(pl.id, out.size());
                            out.add(pl);
                            kindCounts[slot]++;
                        }
                        if (kindCounts[0] >= 24
                                && kindCounts[1] >= 24) break;
                    } catch (Exception ignored) {
                        if (control != null && control.cancelled()) {
                            break;
                        }
                    }
                }
            }
        } finally { pool.shutdownNow(); child.cancel(); }
        return out;
    }
    static List<Song> playlistSongs(String playlistId,
                                    SearchControl control) {
        return playlistSongs(playlistId, control, "", "");
    }
    static List<Song> playlistSongs(String playlistId,
                                    SearchControl control,
                                    String artistAr, String artistHe) {
        List<Song> out = new ArrayList<>();
        if (!Logic.playlistIdOk(playlistId)) return out;
        java.util.Set<String> seen = new java.util.HashSet<>();
        // דדליין כולל: 4 מופעים × 10 דפים × 8 שניות לא
        // תוקעים דף זמר דקות; מה שנאסף עד אז חוזר.
        long deadlineMs = System.currentTimeMillis() + 20000;
        // 50.5: אם 4 המופעים הראשונים מתים/ריקים, ממשיכים
        // לשאר המופעים במקום להחזיר רשימה ריקה; כשכבר נאסף
        // משהו לא שורפים את הדדליין על מופעים נוספים.
        for (int i = 0; i < PIPED.length; i++) {
            // אלבום חלקי אחרי 4 מופעים עדיין יכול להתמלא
            // מהחמישי; הדדליין הכולל הוא הגבול, לא מספר קבוע.
            if (i >= 8 && !out.isEmpty()) break;
            // המשך עימוד באותו מופע: אלבום ארוך לא נחתך בדף הראשון
            boolean complete = false;
            String next = "";
            long knownTotal = 0;
            java.util.Set<String> rawSeen = new java.util.HashSet<>();
            java.util.Set<String> seenTokens = new java.util.HashSet<>();
            // 50.4: אלבום ארוך לא נחתך ב־10 דפים; הדדליין
            // הכולל הוא הגבול, ועד 500 שירים.
            for (int pageNo = 0; pageNo < 60 && out.size() < 500;
                    pageNo++) {
                try {
                    String url = PIPED[i] + "/playlists/" + playlistId
                            + (next.isEmpty() ? ""
                               : "?nextpage=" + URLEncoder.encode(
                                       next, "UTF-8"));
                    long leftMs = Logic.remainingMs(deadlineMs,
                            System.currentTimeMillis());
                    if (leftMs <= 300) break;
                    JSONObject data = new JSONObject(get(url,
                            (int) Math.min(8000, leftMs), control));
                    JSONArray streams = data.optJSONArray("relatedStreams");
                    if (streams == null) streams = data.optJSONArray("items");
                    if (streams == null) break;
                    knownTotal = Math.max(knownTotal, Math.max(
                            data.optLong("videoCount", 0),
                            data.optLong("videos", 0)));
                    Map<String, Song> into = new LinkedHashMap<>();
                    JSONObject wrap = new JSONObject();
                    wrap.put("items", streams);
                    parseItems(wrap, into);
                    for (Song raw : into.values()) rawSeen.add(raw.id);
                    int added = 0;
                    for (Song song : into.values()) {
                        // 58.1+...+59.2: שיר־נעליים/תיקים/
                        // שעונים/כובעים/חולצות/שמלות/
                        // מכנסיים/מעילים/צעיפים/כפפות/
                        // גרביים/חגורות
                        // ברשימת
                        // זמר אינו שיר; קרדיט־עיצוב בשיר אמיתי
                        // עובר על כותרת נקייה, המקורי לתור.
                        if (familyTitleHit(song.titleAr)) {
                            continue;
                        }
                        Song cleanSong = new Song(song.id,
                                familyCleanTitle(song.titleAr),
                                song.channel, song.durationSec);
                        cleanSong.hits = song.hits;
                        cleanSong.versions = song.versions;
                        // 50.2: רשימת זמר לא מכניסה לתור קטע לא־ערבי
                        if (Logic.playlistSongOk(cleanSong,
                                artistAr, artistHe)
                                && seen.add(song.id)) {
                            out.add(song); added++;
                        }
                    }
                    next = data.optString("nextpage", "");
                    if (next.isEmpty() || "null".equals(next)) {
                        // 50.4: מופע שעצר מוקדם לא מכריז שלמות
                        // כשידוע שיש עוד סרטונים ברשימה.
                        // סרטונים מחוקים/פרטיים נספרים ב־videoCount
                        // אבל לא חוזרים ב־streams: חוסר קטן אינו
                        // עצירה מוקדמת, ולא שורפים את הדדליין
                        // על מעבר־מחדש בכל המופעים בגללו.
                        long missing = knownTotal - rawSeen.size();
                        complete = knownTotal <= 0 || missing <= 0
                                || (missing <= 3
                                    && rawSeen.size() * 10
                                        >= knownTotal * 9);
                        break;
                    }
                    // 50.3: דף שסונן/כפול כולו לא עוצר את הרשימה
                    if (!Logic.continuePlaylistPaging(added, next,
                            !seenTokens.add(next))) break;
                } catch (Exception ignored) {
                    break;
                }
                if (control != null && control.cancelled()) break;
            }
            // אלבום חלקי ממופע אחד מושלם מהבא (מיזוג בלי כפילויות),
            // לא נעצרים על הדף הראשון שהצליח חלקית.
            if (complete || out.size() >= 500) break;
            if (control != null && control.cancelled()) break;
        }
        return out;
    }

    /** פענוח הצעות מכל צורת תשובה: OpenSearch ‏[query,[...]],
        מערך ישיר, אובייקט {suggestions:[...]}, ופריט שהוא
        אובייקט {text/title} — מופע כזה לא נראה כ"אין הצעות". */
    static List<String> parseSuggestionBody(String body)
            throws Exception {
        List<String> got = new ArrayList<>();
        if (body == null) return got;
        String t = body.trim();
        JSONArray src = null;
        if (t.startsWith("{")) {
            JSONObject obj = new JSONObject(t);
            src = obj.optJSONArray("suggestions");
            if (src == null) src = obj.optJSONArray("results");
            if (src == null) src = obj.optJSONArray("items");
        } else if (t.startsWith("[")) {
            JSONArray arr = new JSONArray(t);
            JSONArray sug = arr.length() > 1
                    ? arr.optJSONArray(1) : null;
            src = sug != null ? sug : arr;
        }
        if (src == null) return got;
        // תקרה לפני סינון רעש: 8 הצעות רעש ראשונות לא
        // חוסמות הצעה טובה תשיעית; cleanSuggestions חותך ל־8.
        for (int j = 0; j < src.length() && got.size() < 24; j++) {
            // 51.5: אובייקט {"text":...} לפני מחרוזת — לא JSON גולמי.
            String v = "";
            JSONObject item = src.optJSONObject(j);
            if (item != null) {
                // 51.9: גם {"suggestion":{"text":...}} מקונן
                JSONObject nested = item.optJSONObject("suggestion");
                if (nested == null) {
                    nested = item.optJSONObject("item");
                }
                v = Logic.cleanSearchField(
                        item.optString("text"),
                        item.optString("title"),
                        item.optString("name"),
                        item.optString("query"),
                        nested == null ? null
                                : nested.optString("text"),
                        nested == null ? null
                                : nested.optString("title"));
            } else if (src.opt(j) instanceof String) {
                v = src.optString(j).trim();
            } else if (src.optJSONArray(j) != null) {
                // צורת Google Suggest: ["הצעה",0,...] בתוך
                // מערך ההצעות — בלי זה כל ההצעות אבדו
                JSONArray pair = src.optJSONArray(j);
                if (pair.length() > 0
                        && pair.opt(0) instanceof String) {
                    v = pair.optString(0).trim();
                } else if (pair.length() > 0
                        && pair.optJSONObject(0) != null) {
                    JSONObject inner = pair.optJSONObject(0);
                    v = Logic.cleanSearchField(
                            inner.optString("text"),
                            inner.optString("title"),
                            inner.optString("name"),
                            inner.optString("query"));
                }
            }
            if (!v.isEmpty() && !"null".equalsIgnoreCase(v)
                    && !got.contains(v)) {
                got.add(v);
            }
        }
        return got;
    }

    /** הצעות חיפוש תוך כדי הקלדה (Piped suggestions, נפילה שקטה). */
    static List<String> suggestions(String query) {
        return suggestions(query, null);
    }
    static List<String> suggestions(String query, SearchControl control) {
        List<String> out = new ArrayList<>();
        if (query == null || query.trim().length() < 2) return out;
        // 58.1+...+58.8: הצעות לבקשת נעליים/תיקים/
        // שעונים/כובעים/חולצות/שמלות/מכנסיים/מעילים
        // מחפשות أحذية/حقائب/ساعة/قبعة/قميص/فستان/
        // بنطلون/معطف אמיתית גם כשהקורא שלח רק
        // שאילתה מומרת (شويس/هاندباج/واتتش/شعونيم/هات/
        // كوبعيم/شيرت/حولصوت/دريسسيس/شملوت/سكيرت/حصايت/
        // بانتس/مكنسييم/جينس/كوات/معيليم/جاكيتس).
        final String sugQuery = familyQueryToArabic(query, query);
        query = sugQuery;
        // מרוץ מקבילי בגלים: הצעות מכל מופעי הגל מתמזגות
        // (חסד קצר אחרי הראשון, לא מחכים למופע תלוי), ואם
        // הראשונים מתים/ריקים ממשיכים לשאר באותו דדליין.
        final SearchControl child = control == null
                ? new SearchControl() : control.child();
        ExecutorService pool = Executors.newFixedThreadPool(3);
        long deadline = System.currentTimeMillis() + 5500;
        try {
            waves:
            for (int offset = 0; offset < PIPED.length
                    && out.isEmpty(); offset += 3) {
                long waveLeft = Logic.remainingMs(deadline,
                        System.currentTimeMillis());
                if (waveLeft <= 400
                        || (control != null && control.cancelled())) {
                    break;
                }
                final int waveTimeout = (int) Math.max(600,
                        Math.min(2500, waveLeft));
                int wave = Math.min(3, PIPED.length - offset);
                java.util.concurrent.ExecutorCompletionService<
                        List<String>> ecs = new java.util.concurrent
                                .ExecutorCompletionService<>(pool);
                for (int i = 0; i < wave; i++) {
                    final String base = PIPED[offset + i];
                    ecs.submit(() -> parseSuggestionBody(get(base
                            + "/opensearch/suggestions?query="
                            + URLEncoder.encode(sugQuery.trim(),
                                    "UTF-8"),
                            waveTimeout, child)));
                }
                long waveDeadline = Math.min(deadline,
                        System.currentTimeMillis() + waveTimeout + 300);
                long collectDeadline = waveDeadline;
                java.util.List<String> mergedRaw = new ArrayList<>();
                for (int done = 0; done < wave; done++) {
                    long left = Logic.remainingMs(collectDeadline,
                            System.currentTimeMillis());
                    if (left <= 0) break;
                    try {
                        Future<List<String>> f = ecs.poll(left,
                                TimeUnit.MILLISECONDS);
                        if (f == null) break;
                        List<String> got = f.get();
                        if (got != null && !got.isEmpty()) {
                            mergedRaw.addAll(got);
                            out.clear();
                            out.addAll(familyCleanSuggestions(
                                    mergedRaw, query));
                            if (out.size() >= 8) break waves;
                            // חסד קצר למופעים שכבר רצים במקביל —
                            // רק כשכבר יש הצעה נקייה; תשובה שכולה
                            // רעש לא מקצרת את ההמתנה למופע טוב.
                            if (!out.isEmpty()) {
                                collectDeadline = Math.min(
                                        collectDeadline,
                                        System.currentTimeMillis()
                                                + 350);
                            }
                        }
                    } catch (Exception ignored) {
                        if (control != null && control.cancelled()) {
                            break waves;
                        }
                    }
                }
                if (!out.isEmpty()) break;
            }
        } finally { pool.shutdownNow(); child.cancel(); }
        return out;
    }

    /** חיפוש לפי שורה מהשיר ב־LRCLIB: מחזיר כותרות שירים תואמות. */
    static List<String> lyricLineTitles(String lineQuery) {
        return lyricLineTitles(lineQuery, null);
    }
    static List<String> lyricLineTitles(String lineQuery,
            SearchControl control) {
        List<String> out = new ArrayList<>();
        if (lineQuery == null || lineQuery.trim().length() < 3) {
            return out;
        }
        try {
            if (control != null && control.cancelled()) return out;
            String url = "https://lrclib.net/api/search?q="
                    + URLEncoder.encode(lineQuery.trim(), "UTF-8");
            JSONArray arr = new JSONArray(get(url, 6000, control));
            // מאומת (השורה באמת במילים) קודם; מועמד בלי מילים
            // בתשובה ממלא רק אם אין שלושה מאומתים, לא דוחק אותם.
            java.util.List<String> verified = new ArrayList<>();
            java.util.List<String> unverified = new ArrayList<>();
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.optJSONObject(i);
                if (o == null) continue;
                String body = o.optString("plainLyrics") + "\n"
                        + o.optString("syncedLyrics");
                boolean hasBody = !body.trim().isEmpty();
                if (hasBody
                        && !Logic.lyricLineInLyrics(lineQuery, body)) {
                    continue;
                }
                String track = o.optString("trackName").trim();
                if (track.isEmpty()
                        || track.equalsIgnoreCase("null")) continue;
                String artist = o.optString("artistName").trim();
                if (artist.equalsIgnoreCase("null")) artist = "";
                String t = (artist + " " + track).trim();
                java.util.List<String> bucket =
                        hasBody ? verified : unverified;
                // אותה כותרת בכתיב ة/ه או ניקוד היא תוצאה אחת
                String key = Logic.normalizeArabicKey(t);
                if (key.isEmpty()) key = t.toLowerCase();
                boolean dup = false;
                for (java.util.List<String> haveList
                        : java.util.Arrays.asList(verified, unverified)) {
                    for (String have : haveList) {
                        String haveKey = Logic.normalizeArabicKey(have);
                        if (haveKey.isEmpty()) {
                            haveKey = have.toLowerCase();
                        }
                        if (haveKey.equals(key)) dup = true;
                    }
                }
                if (!dup) bucket.add(t);
            }
            out.addAll(verified);
            for (String t : unverified) {
                if (out.size() >= 3) break;
                out.add(t);
            }
            if (out.size() > 3) {
                out = new ArrayList<>(out.subList(0, 3));
            }
        } catch (Exception ignored) {}
        return out;
    }
}
