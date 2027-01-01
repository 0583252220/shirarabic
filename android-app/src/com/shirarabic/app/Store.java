package com.shirarabic.app;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.List;

/** אחסון מקומי: מועדפים, היסטוריה, הגדרות וסיסמת מצב וידאו (גיבוב בלבד). */
final class Store {
    private final SharedPreferences p;
    // קריאה־שינוי־כתיבה חייבת מנעול משותף: synchronized על מופע
    // לא מגן כששני מופעי Store כותבים במקביל (רקע + מסך).
    private static final Object LOCK = new Object();

    Store(Context ctx) {
        p = ctx.getSharedPreferences("shirarabic", Context.MODE_PRIVATE);
    }

    /** הגנה מערכי הגדרות פגומים (למשל גיבוי שנערך ידנית). */
    private static int clamp(int v, int min, int max) {
        return Math.max(min, Math.min(max, v));
    }

    /* --- הגדרות --- */
    boolean kosherDefault() { return p.getBoolean("kosher", true); }
    boolean hideVideoButton() { return p.getBoolean("hideVideo", false); }
    void setHideVideoButton(boolean v) { p.edit().putBoolean("hideVideo", v).apply(); }
    boolean dataSaver() { return p.getBoolean("dataSaver", false); }
    void setDataSaver(boolean v) { p.edit().putBoolean("dataSaver", v).apply(); }
    boolean darkTheme() { return p.getBoolean("dark", true); }
    void setDarkTheme(boolean v) { p.edit().putBoolean("dark", v).apply(); }
    int quality() { return clamp(p.getInt("quality", 1), 0, 2); } // 0 חיסכון, 1 בינונית, 2 גבוהה
    void setQuality(int v) { p.edit().putInt("quality", v).apply(); }
    int translitSizeSp() { return clamp(p.getInt("translitSize", 22), 14, 34); }
    void setTranslitSizeSp(int v) { p.edit().putInt("translitSize", v).apply(); }
    int sleepMinutes() { return p.getInt("sleepMin", 0); }
    void setSleepMinutes(int v) { p.edit().putInt("sleepMin", v).apply(); }
    int autoLockMinutes() { return p.getInt("autoLockMin", 0); }
    void setAutoLockMinutes(int v) { p.edit().putInt("autoLockMin", v).apply(); }

    /* --- סיסמה --- */
    boolean hasPassword() {
        return !p.getString("pwHash", "").isEmpty();
    }

    private static String hex(byte[] d) {
        StringBuilder b = new StringBuilder();
        for (byte x : d) b.append(String.format("%02x", x));
        return b.toString();
    }
    private static byte[] unhex(String h) {
        byte[] out = new byte[h.length() / 2];
        for (int i = 0; i < out.length; i++) {
            out[i] = (byte) Integer.parseInt(
                    h.substring(i * 2, i * 2 + 2), 16);
        }
        return out;
    }
    /** PBKDF2 עם salt לכל סוד; פורמט pbkdf2$salt$hash. */
    private static String hash(String pw) {
        try {
            byte[] salt = new byte[16];
            new java.security.SecureRandom().nextBytes(salt);
            // 50.3: ידני, כי SecretKeyFactory לא קיים ב־API 24/25
            String d = Logic.pbkdf2Sha256Hex("shirarabic:" + pw,
                    salt, 120000, 32);
            return d.isEmpty() ? ""
                    : "pbkdf2$" + hex(salt) + "$" + d;
        } catch (Exception e) {
            return "";
        }
    }
    /** אימות כולל פורמט ישן (SHA-256) לשדרוג שקוף בהצלחה. */
    private static boolean verifyHash(String pw, String stored) {
        if (pw == null || stored == null || stored.isEmpty()) {
            return false;
        }
        try {
            if (stored.startsWith("pbkdf2$")) {
                String[] parts = stored.split("\\$");
                if (parts.length != 3) return false;
                String d = Logic.pbkdf2Sha256Hex("shirarabic:" + pw,
                        unhex(parts[1]), 120000, 32);
                return !d.isEmpty() && MessageDigest.isEqual(
                        unhex(d), unhex(parts[2]));
            }
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] d = md.digest(("shirarabic:" + pw)
                    .getBytes(StandardCharsets.UTF_8));
            return MessageDigest.isEqual(d, unhex(stored));
        } catch (Exception e) {
            return false;
        }
    }
    private boolean checkSecret(String key, String pw) {
        String stored = p.getString(key, "");
        boolean ok = verifyHash(pw, stored);
        if (ok && !stored.startsWith("pbkdf2$")) {
            String upgraded = hash(pw);
            if (!upgraded.isEmpty()) {
                p.edit().putString(key, upgraded).apply();
            }
        }
        return ok;
    }

    void setPassword(String pw) {
        String h = hash(pw);
        if (!h.isEmpty()) p.edit().putString("pwHash", h).apply();
    }
    boolean checkPassword(String pw) {
        return pw != null && checkSecret("pwHash", pw);
    }

    /* --- מועדפים והיסטוריה --- */
    private List<Song> readList(String key) {
        return readList(key, true);
    }
    private List<Song> readList(String key, boolean dedupeIds) {
        // תור/היסטוריה שומרים גם מקומי ושיר־חיפוש קטלוג;
        // מועדפים/פלייליסט/אופליין רק מזהה וידאו אמיתי.
        boolean allowSpecial = key.equals("queue")
                || key.equals("history");
        List<Song> out = new ArrayList<>();
        java.util.Set<String> seen = new java.util.HashSet<>();
        try {
            JSONArray a = new JSONArray(p.getString(key, "[]"));
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.optJSONObject(i);
                if (o == null) continue;
                // מזהה עם רווחים/"null" מגיבוי פגום אינו שיר:
                // הוא לא מתנגן ומשכפל שורה בספרייה.
                String id = o.optString("id").trim();
                // 50.9: מזהה פגום מגיבוי לא נכנס לספרייה
                // כשורת שיר שלא מתנגנת.
                if (!Logic.libraryIdOk(id, allowSpecial)) continue;
                // תור שומר חזרות לגיטימיות; ספרייה לא משכפלת
                if (dedupeIds && !seen.add(id)) continue;
                out.add(new Song(id, o.optString("ar"),
                        o.optString("ch"),
                        Math.max(0, o.optLong("dur"))));
            }
        } catch (Exception ignored) {}
        return out;
    }

    private void writeList(String key, List<Song> list) {
        JSONArray a = new JSONArray();
        for (Song s : list) a.put(s.toJson());
        p.edit().putString(key, a.toString()).apply();
    }

    List<Song> favorites() { return readList("favorites"); }
    List<Song> history() { return readList("history"); }

    boolean isFavorite(String id) {
        for (Song s : favorites()) if (s.id.equals(id)) return true;
        return false;
    }

    /** מחזיר true אם נוסף למועדפים, false אם הוסר. */
    boolean toggleFavorite(Song song) {
        // קריאה־שינוי־כתיבה תחת המנעול המשותף: שני מופעי
        // Store (מסך+רקע) לא דורסים זה את עדכון זה.
        synchronized (LOCK) { return toggleFavoriteLocked(song); }
    }
    private boolean toggleFavoriteLocked(Song song) {
        if (guestMode()) return isFavorite(song == null ? "" : song.id);
        if (song == null || !Logic.libraryIdOk(song.id, false)) {
            return false;
        }
        List<Song> list = favorites();
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).id.equals(song.id)) {
                list.remove(i); writeList("favorites", list); return false;
            }
        }
        if (guestMode()) return false; // אורח לא שומר מועדפים
        list.add(0, song); writeList("favorites", list); return true;
    }

    void addHistory(Song song) {
        // קריאה־שינוי־כתיבה תחת המנעול המשותף: שני מופעי
        // Store (מסך+רקע) לא דורסים זה את עדכון זה.
        synchronized (LOCK) { addHistoryLocked(song); }
    }
    private void addHistoryLocked(Song song) {
        if (guestMode() || song == null
                || !Logic.libraryIdOk(song.id, true)) return;
        List<Song> list = history();
        list.removeIf(s -> s.id.equals(song.id));
        list.add(0, song);
        while (list.size() > 50) list.remove(list.size() - 1);
        writeList("history", list);
    }

    /* --- הגדרות נוספות --- */
    boolean wifiOnlyDownloads() { return p.getBoolean("wifiOnly", true); }
    void setWifiOnlyDownloads(boolean v) { p.edit().putBoolean("wifiOnly", v).apply(); }
    boolean autoplay() { return p.getBoolean("autoplay", true); }
    void setAutoplay(boolean v) { p.edit().putBoolean("autoplay", v).apply(); }
    boolean relockOnExit() { return p.getBoolean("relock", false); }
    void setRelockOnExit(boolean v) { p.edit().putBoolean("relock", v).apply(); }
    int downloadQuality() { return clamp(p.getInt("dlQuality", 1), 0, 2); }
    void setDownloadQuality(int v) { p.edit().putInt("dlQuality", v).apply(); }
    String language() { return p.getString("lang", "עברית"); }
    void setLanguage(String v) { p.edit().putString("lang", v).apply(); }
    boolean showArabicLayer() { return p.getBoolean("layerAr", true); }
    void setShowArabicLayer(boolean v) { p.edit().putBoolean("layerAr", v).apply(); }
    boolean showTranslitLayer() { return p.getBoolean("layerHe", true); }
    void setShowTranslitLayer(boolean v) { p.edit().putBoolean("layerHe", v).apply(); }
    boolean showMeaningLayer() { return p.getBoolean("layerMean", false); }
    void setShowMeaningLayer(boolean v) { p.edit().putBoolean("layerMean", v).apply(); }
    int fontScalePercent() { return clamp(p.getInt("fontScale", 100), 90, 130); }
    void setFontScalePercent(int v) { p.edit().putInt("fontScale", v).apply(); }
    boolean highContrast() { return p.getBoolean("contrast", false); }
    void setHighContrast(boolean v) { p.edit().putBoolean("contrast", v).apply(); }
    boolean shuffle() { return p.getBoolean("shuffle", false); }
    void setShuffle(boolean v) { p.edit().putBoolean("shuffle", v).apply(); }
    int repeatMode() { return clamp(p.getInt("repeat", 0), 0, 2); } // 0 כבוי 1 שיר 2 תור
    void setRepeatMode(int v) { p.edit().putInt("repeat", v).apply(); }

    /* שחזור סיסמה: שאלה + גיבוב תשובה */
    boolean hasRecovery() { return p.contains("recHash"); }
    String recoveryQuestion() { return p.getString("recQ", ""); }
    void setRecovery(String question, String answer) {
        String h = hash(answer.trim().toLowerCase());
        if (!h.isEmpty()) {
            p.edit().putString("recQ", question)
                    .putString("recHash", h).apply();
        }
    }
    boolean checkRecovery(String answer) {
        return answer != null && checkSecret("recHash",
                answer.trim().toLowerCase());
    }

    /* היסט סנכרון לכל שיר (שניות) */
    double syncOffset(String songId) {
        double off = Double.longBitsToDouble(p.getLong("off_" + songId, 0L));
        return Double.isFinite(off) ? Logic.clampSyncOffset(off) : 0;
    }
    void setSyncOffset(String songId, double sec) {
        if (guestMode()) return;
        sec = Logic.clampSyncOffset(sec);
        p.edit().putLong("off_" + songId, Double.doubleToLongBits(sec)).apply();
    }

    /* --- פלייליסטים --- */
    List<String> playlistNames() {
        List<String> out = new ArrayList<>();
        try {
            JSONArray a = new JSONArray(p.getString("playlistNames", "[]"));
            for (int i = 0; i < a.length(); i++) {
                String n = a.optString(i).trim();
                if (!n.isEmpty() && !out.contains(n)) out.add(n);
            }
        } catch (Exception ignored) {}
        return out;
    }
    private void savePlaylistNames(List<String> names) {
        JSONArray a = new JSONArray();
        for (String n : names) a.put(n);
        p.edit().putString("playlistNames", a.toString()).apply();
    }
    boolean createPlaylist(String name) {
        // קריאה־שינוי־כתיבה תחת המנעול המשותף: שני מופעי
        // Store (מסך+רקע) לא דורסים זה את עדכון זה.
        synchronized (LOCK) { return createPlaylistLocked(name); }
    }
    private boolean createPlaylistLocked(String name) {
        if (guestMode()) return false;
        name = name == null ? "" : name.trim();
        if (name.isEmpty()) return false;
        List<String> names = playlistNames();
        if (names.contains(name)) return false;
        names.add(name); savePlaylistNames(names);
        // רשימת שירים יתומה (גיבוי/מחיקה חלקית) לא נמחקת
        // כששם הפלייליסט נרשם מחדש.
        if (!p.contains("pl_" + name)) {
            writeList("pl_" + name, new ArrayList<>());
        }
        return true;
    }
    void deletePlaylist(String name) {
        // קריאה־שינוי־כתיבה תחת המנעול המשותף: שני מופעי
        // Store (מסך+רקע) לא דורסים זה את עדכון זה.
        synchronized (LOCK) { deletePlaylistLocked(name); }
    }
    private void deletePlaylistLocked(String name) {
        if (guestMode()) return;
        List<String> names = playlistNames();
        names.remove(name); savePlaylistNames(names);
        p.edit().remove("pl_" + name).apply();
    }
    List<Song> playlist(String name) { return readList("pl_" + name); }
    /** UI59.4: חברות/ספירה ברשימה בלי לבנות
     *  Song ותעתיק לכל שיר — אריח המועדפים/
     *  דירוג/רשימות בתפריט הנגן בודק את כל
     *  הרשימות בכל רינדור, ופירסור מלא היה
     *  מאט את פתיחת התפריט ככל שהספרייה גדלה.
     *  אותם כללי מזהה כמו readList: מזהה פגום
     *  מגיבוי לא נספר ולא נחשב חבר. */
    boolean playlistContains(String name, String id) {
        if (name == null || id == null) return false;
        try {
            JSONArray a = new JSONArray(
                    p.getString("pl_" + name, "[]"));
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.optJSONObject(i);
                if (o == null) continue;
                String sid = o.optString("id").trim();
                if (sid.equals(id)
                        && Logic.libraryIdOk(sid, false)) {
                    return true;
                }
            }
        } catch (Exception ignored) {}
        return false;
    }
    int playlistSize(String name) {
        if (name == null) return 0;
        int n = 0;
        java.util.Set<String> seen =
                new java.util.HashSet<>();
        try {
            JSONArray a = new JSONArray(
                    p.getString("pl_" + name, "[]"));
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.optJSONObject(i);
                if (o == null) continue;
                String sid = o.optString("id").trim();
                if (Logic.libraryIdOk(sid, false)
                        && seen.add(sid)) {
                    n++;
                }
            }
        } catch (Exception ignored) {}
        return n;
    }
    boolean addToPlaylist(String name, Song song) {
        // קריאה־שינוי־כתיבה תחת המנעול המשותף: שני מופעי
        // Store (מסך+רקע) לא דורסים זה את עדכון זה.
        synchronized (LOCK) { return addToPlaylistLocked(name, song); }
    }
    private boolean addToPlaylistLocked(String name, Song song) {
        if (guestMode() || !Logic.savableSong(song)
                || name == null || name.trim().isEmpty()) return false;
        name = name.trim();
        if (!playlistNames().contains(name)) {
            // יתום עם שירים נרשם ונגיש; פלייליסט שלא קיים
            // לא נוצר בשקט כרשימה בלתי־נראית.
            if (!p.contains("pl_" + name)) return false;
            List<String> names = playlistNames();
            names.add(name); savePlaylistNames(names);
        }
        List<Song> list = playlist(name);
        for (Song s : list) if (s.id.equals(song.id)) return false;
        list.add(song); writeList("pl_" + name, list);
        return true;
    }
    void removeFromPlaylist(String name, String songId) {
        // קריאה־שינוי־כתיבה תחת המנעול המשותף: שני מופעי
        // Store (מסך+רקע) לא דורסים זה את עדכון זה.
        synchronized (LOCK) { removeFromPlaylistLocked(name, songId); }
    }
    private void removeFromPlaylistLocked(String name, String songId) {
        if (guestMode() || name == null
                || !playlistNames().contains(name.trim())) return;
        name = name.trim();
        List<Song> list = playlist(name);
        list.removeIf(s -> s.id.equals(songId));
        writeList("pl_" + name, list);
    }

    /** שכפול פלייליסט בשם חדש. מחזיר את השם שנוצר או null. */
    String duplicatePlaylist(String name) {
        // קריאה־שינוי־כתיבה תחת המנעול המשותף: שני מופעי
        // Store (מסך+רקע) לא דורסים זה את עדכון זה.
        synchronized (LOCK) { return duplicatePlaylistLocked(name); }
    }
    private String duplicatePlaylistLocked(String name) {
        String base = name + " (עותק)";
        String candidate = base;
        int n = 2;
        while (playlistNames().contains(candidate)
                || !playlist(candidate).isEmpty()) {
            candidate = base + " " + n++;
        }
        if (!createPlaylist(candidate)) return null;
        writeList("pl_" + candidate, playlist(name));
        return candidate;
    }
    /** מיזוג פלייליסט מקור לתוך יעד בלי כפילויות. מחזיר כמה נוספו. */
    int mergePlaylists(String source, String target) {
        // קריאה־שינוי־כתיבה תחת המנעול המשותף: שני מופעי
        // Store (מסך+רקע) לא דורסים זה את עדכון זה.
        synchronized (LOCK) { return mergePlaylistsLocked(source, target); }
    }
    private int mergePlaylistsLocked(String source, String target) {
        if (guestMode() || source == null || target == null
                || !playlistNames().contains(source.trim())
                || !playlistNames().contains(target.trim())) return 0;
        source = source.trim(); target = target.trim();
        List<Song> before = playlist(target);
        List<Song> merged = Logic.mergeSongLists(before, playlist(source));
        writeList("pl_" + target, merged);
        return Math.max(0, merged.size() - before.size());
    }
    void replacePlaylistSongs(String name, List<Song> songs) {
        // קריאה־שינוי־כתיבה תחת המנעול המשותף: שני מופעי
        // Store (מסך+רקע) לא דורסים זה את עדכון זה.
        synchronized (LOCK) { replacePlaylistSongsLocked(name, songs); }
    }
    private void replacePlaylistSongsLocked(String name, List<Song> songs) {
        if (guestMode() || name == null
                || !playlistNames().contains(name.trim())) return;
        name = name.trim();
        writeList("pl_" + name, Logic.dedupeSongs(songs));
    }
    boolean renamePlaylist(String oldName, String newName) {
        // קריאה־שינוי־כתיבה תחת המנעול המשותף: שני מופעי
        // Store (מסך+רקע) לא דורסים זה את עדכון זה.
        synchronized (LOCK) { return renamePlaylistLocked(oldName, newName); }
    }
    private boolean renamePlaylistLocked(String oldName, String newName) {
        newName = newName == null ? "" : newName.trim();
        if (newName.isEmpty() || oldName == null
                || !playlistNames().contains(oldName.trim())
                || playlistNames().contains(newName)
                || !playlist(newName).isEmpty()) return false;
        oldName = oldName.trim();
        List<Song> songs = playlist(oldName);
        if (!createPlaylist(newName)) return false;
        writeList("pl_" + newName, songs);
        deletePlaylist(oldName);
        return true;
    }

    /* --- שירים שמורים בתוך האפליקציה לאופליין --- */
    java.util.List<Song> offlineSongs() { return readList("offlineSongs"); }
    // 50.3: שורת חיפוש לא מפענחת 300 שמורים בכל רינדור
    private static String offlineIdsRaw;
    private static java.util.Set<String> offlineIdsCache;
    boolean isOfflineSaved(String id) {
        if (id == null || id.isEmpty()) return false;
        String raw = p.getString("offlineSongs", "[]");
        synchronized (LOCK) {
            if (offlineIdsCache == null
                    || !raw.equals(offlineIdsRaw)) {
                offlineIdsRaw = raw;
                offlineIdsCache = new java.util.HashSet<>();
                for (Song s : offlineSongs()) offlineIdsCache.add(s.id);
            }
            return offlineIdsCache.contains(id);
        }
    }
    boolean toggleOfflineSaved(Song song) {
        synchronized (LOCK) {
            if (guestMode())
                return isOfflineSaved(song == null ? "" : song.id);
            java.util.List<Song> next =
                    Logic.toggleOfflineSong(offlineSongs(), song);
            if (next.size() > 300) {
                next = new ArrayList<>(next.subList(0, 300));
            }
            writeList("offlineSongs", next);
            return Logic.containsSongId(next,
                    song == null ? "" : song.id);
        }
    }
    java.util.List<String> pendingOfflineIds() {
        java.util.List<String> out = new ArrayList<>();
        try {
            JSONArray a = new JSONArray(p.getString("pendingOffline", "[]"));
            for (int i = 0; i < a.length(); i++) {
                String id = a.optString(i);
                if (!id.isEmpty()) out.add(id);
            }
        } catch (Exception ignored) {}
        return Logic.dedupeIds(out);
    }
    boolean isPendingOffline(String id) {
        return id != null && pendingOfflineIds().contains(id);
    }
    void setPendingOffline(String id, boolean pending) {
        synchronized (LOCK) {
            if (guestMode() || id == null || id.isEmpty()) return;
            java.util.List<String> ids = pendingOfflineIds();
            ids.removeIf(id::equals);
            if (pending) ids.add(id);
            JSONArray a = new JSONArray();
            for (String x : ids) a.put(x);
            p.edit().putString("pendingOffline", a.toString()).apply();
        }
    }
    void removeOfflineSaved(String id) {
        synchronized (LOCK) {
            if (guestMode()) return;
            setPendingOffline(id, false);
            java.util.List<Song> next = new ArrayList<>();
            for (Song s : offlineSongs()) {
                if (!s.id.equals(id)) next.add(s);
            }
            writeList("offlineSongs", next);
        }
    }

    /* --- תור ניגון שמור --- */
    List<Song> queue() { return readList("queue", false); }
    void saveQueue(List<Song> list) {
        synchronized (LOCK) {
            if (!guestMode()) writeList("queue", list);
        }
    }
    /** שמירת התור כפלייליסט חדש בלי כפילויות. מחזיר שם או null. */
    String saveQueueAsPlaylist(List<Song> list) {
        // קריאה־שינוי־כתיבה תחת המנעול המשותף: שני מופעי
        // Store (מסך+רקע) לא דורסים זה את עדכון זה.
        synchronized (LOCK) { return saveQueueAsPlaylistLocked(list); }
    }
    private String saveQueueAsPlaylistLocked(List<Song> list) {
        if (guestMode() || list == null || list.isEmpty()) return null;
        java.util.List<Song> savable = new ArrayList<>();
        for (Song s : list) if (Logic.savableSong(s)) savable.add(s);
        if (savable.isEmpty()) return null;
        list = savable;
        String name = Logic.uniquePlaylistName(playlistNames(), "התור שלי");
        if (!createPlaylist(name)) return null;
        writeList("pl_" + name, Logic.dedupeSongs(list));
        return name;
    }

    /* --- מילים שמורות לחזרה מרווחת --- */
    static final class SavedWord {
        String ar, he, meaning;
        long dueMs; int box;
    }
    List<SavedWord> savedWords() {
        List<SavedWord> out = new ArrayList<>();
        try {
            JSONArray a = new JSONArray(p.getString("words", "[]"));
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.optJSONObject(i);
                if (o == null) continue;
                SavedWord w = new SavedWord();
                w.ar = o.optString("ar"); w.he = o.optString("he");
                w.meaning = o.optString("m"); w.dueMs = o.optLong("due");
                w.box = clamp(o.optInt("box"), 0, 4);
                if (!w.ar.isEmpty()) out.add(w);
            }
        } catch (Exception ignored) {}
        return out;
    }
    private void saveWords(List<SavedWord> list) {
        JSONArray a = new JSONArray();
        for (SavedWord w : list) {
            JSONObject o = new JSONObject();
            try {
                o.put("ar", w.ar); o.put("he", w.he); o.put("m", w.meaning);
                o.put("due", w.dueMs); o.put("box", w.box);
            } catch (Exception ignored) {}
            a.put(o);
        }
        p.edit().putString("words", a.toString()).apply();
    }
    boolean saveWord(String ar, String he, String meaning) {
        // קריאה־שינוי־כתיבה תחת המנעול המשותף: שני מופעי
        // Store (מסך+רקע) לא דורסים זה את עדכון זה.
        synchronized (LOCK) { return saveWordLocked(ar, he, meaning); }
    }
    private boolean saveWordLocked(String ar, String he, String meaning) {
        if (guestMode()) return false;
        List<SavedWord> list = savedWords();
        for (SavedWord w : list) if (w.ar.equals(ar)) return false;
        SavedWord w = new SavedWord();
        w.ar = ar; w.he = he; w.meaning = meaning == null ? "" : meaning;
        w.dueMs = System.currentTimeMillis(); w.box = 0;
        list.add(0, w); saveWords(list);
        return true;
    }
    /** חזרה: ידעתי -> מרווח גדל (1,3,7,14,30 ימים); לא -> מחר. */
    void reviewWord(String ar, boolean knew) {
        // קריאה־שינוי־כתיבה תחת המנעול המשותף: שני מופעי
        // Store (מסך+רקע) לא דורסים זה את עדכון זה.
        synchronized (LOCK) { reviewWordLocked(ar, knew); }
    }
    private void reviewWordLocked(String ar, boolean knew) {
        if (guestMode()) return;
        List<SavedWord> list = savedWords();
        int[] days = {1, 3, 7, 14, 30};
        for (SavedWord w : list) {
            if (w.ar.equals(ar)) {
                w.box = knew ? Math.min(days.length - 1,
                        Math.max(0, w.box) + 1) : 0;
                w.dueMs = System.currentTimeMillis()
                        + days[w.box] * 86400000L;
            }
        }
        saveWords(list);
    }
    void deleteWord(String ar) {
        // קריאה־שינוי־כתיבה תחת המנעול המשותף: שני מופעי
        // Store (מסך+רקע) לא דורסים זה את עדכון זה.
        synchronized (LOCK) { deleteWordLocked(ar); }
    }
    private void deleteWordLocked(String ar) {
        if (guestMode()) return;
        List<SavedWord> list = savedWords();
        list.removeIf(w -> w.ar.equals(ar));
        saveWords(list);
    }

    /* --- היסטוריית חיפוש וספירת האזנות --- */
    List<String> searchHistory() {
        List<String> out = new ArrayList<>();
        try {
            JSONArray a = new JSONArray(p.getString("searchHist", "[]"));
            for (int i = 0; i < a.length() && out.size() < 20; i++) {
                String q = a.optString(i).trim();
                boolean dup = false;
                for (String have : out) {
                    if (Logic.historyKey(have).equals(
                            Logic.historyKey(q))) dup = true;
                }
                if (!q.isEmpty() && !dup) out.add(q);
            }
        } catch (Exception ignored) {}
        return out;
    }
    void addSearchHistory(String q) {
        // קריאה־שינוי־כתיבה תחת המנעול המשותף: שני מופעי
        // Store (מסך+רקע) לא דורסים זה את עדכון זה.
        synchronized (LOCK) { addSearchHistoryLocked(q); }
    }
    private void addSearchHistoryLocked(String q) {
        if (guestMode()) return;
        if (q == null || q.trim().isEmpty()) return;
        // אותו חיפוש בכתיב אחר (פיירוז/فيروز/fairuz) הוא
        // רשומה אחת בכתיב האחרון, לא שלוש שתופסות מקום.
        List<String> list = Logic.removeSearchHistory(
                searchHistory(), q.trim());
        list.add(0, q.trim());
        while (list.size() > 20) list.remove(list.size() - 1);
        JSONArray a = new JSONArray();
        for (String s : list) a.put(s);
        // ספירת תדירות להיסטוריה חכמה (רק לחיפושים שעדיין בהיסטוריה),
        // עם מיזוג ספירות של אותו חיפוש בכתיבים קודמים.
        java.util.Map<String, Integer> counts = searchCounts();
        String qKey = Logic.historyKey(q.trim());
        int merged = 1;
        for (java.util.Map.Entry<String, Integer> e
                : counts.entrySet()) {
            if (Logic.historyKey(e.getKey()).equals(qKey)
                    && e.getValue() != null) {
                merged += Math.max(0, e.getValue());
            }
        }
        counts.keySet().removeIf(
                k -> Logic.historyKey(k).equals(qKey));
        counts.put(q.trim(), merged);
        counts.keySet().retainAll(list);
        JSONObject co = new JSONObject();
        try {
            for (java.util.Map.Entry<String, Integer> e : counts.entrySet()) {
                co.put(e.getKey(), e.getValue());
            }
        } catch (Exception ignored) {}
        p.edit().putString("searchHist", a.toString())
                .putString("searchCounts", co.toString()).apply();
    }
    java.util.Map<String, Integer> searchCounts() {
        java.util.Map<String, Integer> out = new java.util.HashMap<>();
        try {
            JSONObject o = new JSONObject(p.getString("searchCounts", "{}"));
            java.util.Iterator<String> keys = o.keys();
            while (keys.hasNext()) {
                String k = keys.next();
                out.put(k, o.optInt(k));
            }
        } catch (Exception ignored) {}
        return out;
    }
    void clearSearchHistory() {
        // קריאה־שינוי־כתיבה תחת המנעול המשותף: שני מופעי
        // Store (מסך+רקע) לא דורסים זה את עדכון זה.
        synchronized (LOCK) { clearSearchHistoryLocked(); }
    }
    private void clearSearchHistoryLocked() {
        if (guestMode()) return;
        p.edit().remove("searchHist").remove("searchCounts").apply();
    }
    /** הסרת חיפוש בודד בלבד, עם ספירת התדירות שלו. */
    void removeSearchHistory(String q) {
        // קריאה־שינוי־כתיבה תחת המנעול המשותף: שני מופעי
        // Store (מסך+רקע) לא דורסים זה את עדכון זה.
        synchronized (LOCK) { removeSearchHistoryLocked(q); }
    }
    private void removeSearchHistoryLocked(String q) {
        if (guestMode() || q == null || q.trim().isEmpty()) return;
        List<String> list = Logic.removeSearchHistory(searchHistory(), q);
        JSONArray a = new JSONArray();
        for (String s : list) a.put(s);
        java.util.Map<String, Integer> counts = searchCounts();
        counts.remove(q.trim());
        counts.keySet().retainAll(list);
        JSONObject co = new JSONObject();
        try {
            for (java.util.Map.Entry<String, Integer> e : counts.entrySet()) {
                co.put(e.getKey(), e.getValue());
            }
        } catch (Exception ignored) {}
        p.edit().putString("searchHist", a.toString())
                .putString("searchCounts", co.toString()).apply();
    }
    int playCount(String songId) { return p.getInt("pc_" + songId, 0); }
    void bumpPlayCount(String songId) {
        // קריאה־שינוי־כתיבה תחת המנעול המשותף: שני מופעי
        // Store (מסך+רקע) לא דורסים זה את עדכון זה.
        synchronized (LOCK) { bumpPlayCountLocked(songId); }
    }
    private void bumpPlayCountLocked(String songId) {
        if (guestMode()) return;
        p.edit().putInt("pc_" + songId, playCount(songId) + 1).apply();
    }
    void clearHistory() {
        if (!guestMode()) writeList("history", new ArrayList<>());
    }

    /* דילוגים שלומדים מהם: מעבר ידני מוקדם מוריד ציון טעם */
    int skipCount(String songId) { return p.getInt("skip_" + songId, 0); }
    void recordSkip(String songId) {
        // קריאה־שינוי־כתיבה תחת המנעול המשותף: שני מופעי
        // Store (מסך+רקע) לא דורסים זה את עדכון זה.
        synchronized (LOCK) { recordSkipLocked(songId); }
    }
    private void recordSkipLocked(String songId) {
        if (guestMode() || songId == null || songId.isEmpty()) return;
        p.edit().putInt("skip_" + songId, skipCount(songId) + 1).apply();
    }

    /* --- יומן האזנות לסטטיסטיקות (במכשיר בלבד, עד 500 אירועים) --- */
    void recordListen(Song song) {
        // קריאה־שינוי־כתיבה תחת המנעול המשותף: שני מופעי
        // Store (מסך+רקע) לא דורסים זה את עדכון זה.
        synchronized (LOCK) { recordListenLocked(song); }
    }
    private void recordListenLocked(Song song) {
        if (guestMode()) return;
        if (song == null) return;
        try {
            JSONArray a = new JSONArray(p.getString("listenLog", "[]"));
            JSONObject o = new JSONObject();
            o.put("t", System.currentTimeMillis());
            o.put("id", song.id);
            o.put("ch", song.channel);
            o.put("dur", song.durationSec);
            o.put("he", song.titleHe);
            a.put(o);
            while (a.length() > 500) a.remove(0);
            p.edit().putString("listenLog", a.toString()).apply();
        } catch (Exception ignored) {}
    }
    /** אירועי האזנה: {זמן, מזהה, ערוץ, משך, כותרת עברית}. */
    java.util.List<String[]> listenEvents() {
        java.util.List<String[]> out = new ArrayList<>();
        try {
            JSONArray a = new JSONArray(p.getString("listenLog", "[]"));
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.optJSONObject(i);
                if (o == null) continue;
                out.add(new String[]{
                        String.valueOf(o.optLong("t")), o.optString("id"),
                        o.optString("ch"), String.valueOf(o.optLong("dur")),
                        o.optString("he")});
            }
        } catch (Exception ignored) {}
        return out;
    }


    /* --- מהירות ניגון, סימניות בשיר והערות לשורה --- */
    float speed() {
        return clamp(p.getInt("speedPct", 100), 25, 200) / 100f;
    }
    void setSpeed(float s) {
        float clamped = Float.isFinite(s)
                ? Math.max(0.25f, Math.min(2f, s)) : 1f;
        p.edit().putInt("speedPct", Math.round(clamped * 100)).apply();
    }

    static final class Bookmark {
        double sec; String label;
        Bookmark(double sec, String label) { this.sec = sec; this.label = label; }
    }
    java.util.List<Bookmark> bookmarks(String songId) {
        java.util.List<Bookmark> out = new ArrayList<>();
        try {
            JSONArray a = new JSONArray(p.getString("bm_" + songId, "[]"));
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.optJSONObject(i);
                if (o != null) out.add(new Bookmark(o.optDouble("s"), o.optString("l")));
            }
        } catch (Exception ignored) {}
        out.sort((a, b) -> Double.compare(a.sec, b.sec));
        return out;
    }
    private void saveBookmarks(String songId, java.util.List<Bookmark> list) {
        JSONArray a = new JSONArray();
        for (Bookmark b : list) {
            JSONObject o = new JSONObject();
            try { o.put("s", b.sec); o.put("l", b.label); } catch (Exception ignored) {}
            a.put(o);
        }
        p.edit().putString("bm_" + songId, a.toString()).apply();
    }
    void addBookmark(String songId, double sec, String label) {
        // קריאה־שינוי־כתיבה תחת המנעול המשותף: שני מופעי
        // Store (מסך+רקע) לא דורסים זה את עדכון זה.
        synchronized (LOCK) { addBookmarkLocked(songId, sec, label); }
    }
    private void addBookmarkLocked(String songId, double sec, String label) {
        if (guestMode()) return;
        java.util.List<Bookmark> list = bookmarks(songId);
        list.removeIf(b -> Math.abs(b.sec - sec) < 1);
        list.add(new Bookmark(sec, label == null ? "" : label));
        saveBookmarks(songId, list);
    }
    void deleteBookmark(String songId, double sec) {
        // קריאה־שינוי־כתיבה תחת המנעול המשותף: שני מופעי
        // Store (מסך+רקע) לא דורסים זה את עדכון זה.
        synchronized (LOCK) { deleteBookmarkLocked(songId, sec); }
    }
    private void deleteBookmarkLocked(String songId, double sec) {
        if (guestMode()) return;
        java.util.List<Bookmark> list = bookmarks(songId);
        list.removeIf(b -> Math.abs(b.sec - sec) < 0.01);
        saveBookmarks(songId, list);
    }
    /* שורות אהובות בתוך שיר, נשמרות במכשיר לפי שנייה ותווית */
    java.util.List<Bookmark> favLines(String songId) {
        java.util.List<Bookmark> out = new ArrayList<>();
        try {
            JSONArray a = new JSONArray(p.getString("favline_" + songId, "[]"));
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.optJSONObject(i);
                if (o != null) out.add(new Bookmark(o.optDouble("s"), o.optString("l")));
            }
        } catch (Exception ignored) {}
        out.sort((a, b) -> Double.compare(a.sec, b.sec));
        return out;
    }
    boolean isFavLine(String songId, double sec) {
        for (Bookmark b : favLines(songId)) {
            if (Math.abs(b.sec - sec) < 1) return true;
        }
        return false;
    }
    /** מחזיר true אם השורה אהובה אחרי ההחלפה. */
    boolean toggleFavLine(String songId, double sec, String label) {
        // קריאה־שינוי־כתיבה תחת המנעול המשותף: שני מופעי
        // Store (מסך+רקע) לא דורסים זה את עדכון זה.
        synchronized (LOCK) { return toggleFavLineLocked(songId, sec, label); }
    }
    private boolean toggleFavLineLocked(String songId, double sec, String label) {
        if (guestMode()) return isFavLine(songId, sec);
        java.util.List<Bookmark> list = favLines(songId);
        boolean removed = list.removeIf(b -> Math.abs(b.sec - sec) < 1);
        if (!removed) list.add(new Bookmark(sec, label == null ? "" : label));
        JSONArray a = new JSONArray();
        for (Bookmark b : list) {
            JSONObject o = new JSONObject();
            try { o.put("s", b.sec); o.put("l", b.label); } catch (Exception ignored) {}
            a.put(o);
        }
        p.edit().putString("favline_" + songId, a.toString()).apply();
        return !removed;
    }
    private void saveFavLinesLocked(String songId,
            java.util.List<Bookmark> list) {
        JSONArray a = new JSONArray();
        for (Bookmark b : list) {
            JSONObject o = new JSONObject();
            try { o.put("s", b.sec); o.put("l", b.label); }
            catch (Exception ignored) {}
            a.put(o);
        }
        p.edit().putString("favline_" + songId,
                a.toString()).apply();
    }
    /** UI57.5: מחיקת שורה אהובה רחוקה מהרשימה —
     *  מדויקת (0.01, כמו סימנייה), לא toggle שמסיר
     *  כל שורה בטווח שנייה ומחזיר בביטול רק אחת. */
    void deleteFavLine(String songId, double sec) {
        synchronized (LOCK) {
            if (guestMode()) return;
            java.util.List<Bookmark> list = favLines(songId);
            // גם שורה פגומה (NaN מגיבוי) ניתנת למחיקה
            list.removeIf(b -> (Double.isNaN(sec)
                    && Double.isNaN(b.sec))
                    || Math.abs(b.sec - sec) < 0.01);
            saveFavLinesLocked(songId, list);
        }
    }
    /** UI57.5: החזרת שורה אהובה בביטול מחיקה —
     *  בלי שכפול אם כבר קיימת באותה שנייה. */
    void addFavLine(String songId, double sec, String label) {
        synchronized (LOCK) {
            if (guestMode()) return;
            java.util.List<Bookmark> list = favLines(songId);
            for (Bookmark b : list) {
                if (Math.abs(b.sec - sec) < 0.01) return;
            }
            list.add(new Bookmark(sec,
                    label == null ? "" : label));
            saveFavLinesLocked(songId, list);
        }
    }
    String lineNote(String songId, int lineIdx) {
        return p.getString("note_" + songId + "_" + lineIdx, "");
    }
    void setLineNote(String songId, int lineIdx, String note) {
        if (guestMode()) return;
        if (note == null || note.trim().isEmpty()) {
            p.edit().remove("note_" + songId + "_" + lineIdx).apply();
        } else {
            p.edit().putString("note_" + songId + "_" + lineIdx, note.trim()).apply();
        }
    }
    static final class LineNote {
        int lineIdx; String note;
        LineNote(int lineIdx, String note) {
            this.lineIdx = lineIdx; this.note = note;
        }
    }
    /** כל ההערות האישיות של שיר, ממוינות לפי מספר שורה —
     *  לרשימת „הערות בשיר“ (קפיצה/עריכה/מחיקה גם לשורה
     *  רחוקה, לא רק לנוכחית). המפתח note_<id>_<idx>:
     *  songId יכול להכיל קו תחתון (גם ספרות), לכן מתאימים
     *  את הקידומת המדויקת של השיר הזה ומפרסרים רק את
     *  הסיומת המספרית האחרונה — note_a_1_5 שייך לשיר
     *  a_1 שורה 5, לא לשיר a. סיומת לא־מספרית/שלילית/
     *  ענקית, ערך לא־מחרוזת או ריק (גיבוי שנערך ידנית)
     *  וכתיב לא־קנוני (007, ש־setLineNote לא ימחק) מדולגים,
     *  כדי שכל הערה שמוצגת גם ניתנת לעריכה ולמחיקה.
     *  קריאה גם באורח, כמו סימניות: רק כתיבה חסומה. */
    java.util.List<LineNote> lineNotes(String songId) {
        java.util.List<LineNote> out = new ArrayList<>();
        if (songId == null || songId.isEmpty()) return out;
        String prefix = "note_" + songId + "_";
        for (java.util.Map.Entry<String, ?> e
                : p.getAll().entrySet()) {
            String key = e.getKey();
            if (key == null || !key.startsWith(prefix)) continue;
            String suffix = key.substring(prefix.length());
            if (suffix.isEmpty()) continue;
            boolean digits = true;
            for (int i = 0; i < suffix.length(); i++) {
                char c = suffix.charAt(i);
                if (c < '0' || c > '9') { digits = false; break; }
            }
            if (!digits) continue;
            int idx;
            try {
                idx = Integer.parseInt(suffix);
            } catch (NumberFormatException overflow) {
                continue;
            }
            if (!suffix.equals(Integer.toString(idx))) continue;
            Object v = e.getValue();
            if (!(v instanceof String)) continue;
            String note = ((String) v).trim();
            if (note.isEmpty()) continue;
            out.add(new LineNote(idx, note));
        }
        out.sort((a, b) -> Integer.compare(a.lineIdx, b.lineIdx));
        return out;
    }


    /* מטרונום לתרגול מוזיקאי */
    int metronomeBpm() { return clamp(p.getInt("metroBpm", 90), 40, 208); }
    void setMetronomeBpm(int bpm) {
        if (guestMode()) return;
        p.edit().putInt("metroBpm", clamp(bpm, 40, 208)).apply();
    }

    /* דירוג אישי 0–5 כוכבים, משפר מיקס וגילוי */
    int rating(String songId) { return p.getInt("rate_" + songId, 0); }
    void setRating(String songId, int stars) {
        if (guestMode()) return;
        if (stars <= 0) p.edit().remove("rate_" + songId).apply();
        else p.edit().putInt("rate_" + songId, Math.min(5, stars)).apply();
    }

    /* מצב נגן (0 רגיל, 1 במה, 2 נהיגה) ותזמון שינה חכם */
    boolean regularFirst() { return p.getBoolean("regularFirst", true); }
    void setRegularFirst(boolean v) { p.edit().putBoolean("regularFirst", v).apply(); }
    boolean translitNikud() { return p.getBoolean("translitNikud", true); }
    /** 0 אוטומטי לפי זמר, 1 מצרי ג, 2 לבנטיני ג׳. */
    int jeemMode() { return clamp(p.getInt("jeemMode", 0), 0, 2); }
    void setJeemMode(int v) { p.edit().putInt("jeemMode", clamp(v, 0, 2)).apply(); }
    void setTranslitNikud(boolean v) { p.edit().putBoolean("translitNikud", v).apply(); }
    /* תרגול הסתרת־תעתיק משותף לכל המשטחים (נגן/מיני/PiP/
       ווידג'ט/התראה/צף): דגל בזיכרון ה־Activity בלבד דלף
       למסך הבית ולחלון הצף בכשר. */
    boolean hideTranslitPractice() {
        return p.getBoolean("hideTranslitPractice", false);
    }
    void setHideTranslitPractice(boolean v) {
        p.edit().putBoolean("hideTranslitPractice", v).apply();
    }
    boolean strongCaption() { return p.getBoolean("strongCaption", false); }
    void setStrongCaption(boolean v) { p.edit().putBoolean("strongCaption", v).apply(); }
    int imageQuality() { return clamp(p.getInt("imageQuality", 0), 0, 2); }
    void setImageQuality(int v) { p.edit().putInt("imageQuality", clamp(v, 0, 2)).apply(); }
    int artShift() { return p.getInt("artShift", 0); }
    void setArtShift(int v) { p.edit().putInt("artShift", v).apply(); }
    boolean batterySaver() { return p.getBoolean("batterySaver", false); }
    void setBatterySaver(boolean v) { p.edit().putBoolean("batterySaver", v).apply(); }
    int lineRepeatLimit() { return clamp(p.getInt("lineRepeat", 0), 0, 10); }
    void setLineRepeatLimit(int v) { p.edit().putInt("lineRepeat", clamp(v, 0, 10)).apply(); }
    int playerMode() { return clamp(p.getInt("playerMode", 0), 0, 2); }
    void setPlayerMode(int v) { p.edit().putInt("playerMode", v).apply(); }
    int sleepMode() { return clamp(p.getInt("sleepMode", 0), 0, 2); } // 0 דקות 1 סוף שיר 2 סוף תור
    void setSleepMode(int v) { p.edit().putInt("sleepMode", v).apply(); }

    /* --- לימוד עמוק: נקודות, רצף יומי, שיעורים שהושלמו --- */
    int learnXp() { return p.getInt("learnXp", 0); }
    int learnStreak() { return p.getInt("learnStreak", 0); }
    /** מוסיף נקודות ומעדכן רצף יומי. מחזיר את הרצף החדש. */
    int awardLearnXp(int points) {
        if (guestMode()) return learnStreak();
        long today = System.currentTimeMillis() / 86400000L;
        long[] s = Logic.updateStreak(p.getLong("learnLastDay", 0),
                learnStreak(), today);
        java.util.List<Long> days = Logic.parseDayList(
                p.getString("learnDays", ""));
        if (!days.contains(today)) days.add(today);
        p.edit().putString("learnDays", Logic.joinDayList(days, 60))
                .putInt("learnXp", learnXp() + Math.max(0, points))
                .putInt("learnStreak", (int) s[0])
                .putLong("learnLastDay", s[1]).apply();
        return (int) s[0];
    }
    boolean dailyChallengeDone() {
        long today = System.currentTimeMillis() / 86400000L;
        return p.getLong("challengeDay", -1) == today;
    }
    /** מסמן אתגר יומי כהושלם ומעניק נקודות פעם אחת ביום. */
    boolean completeDailyChallenge() {
        if (guestMode() || dailyChallengeDone()) return false;
        long today = System.currentTimeMillis() / 86400000L;
        p.edit().putLong("challengeDay", today).apply();
        awardLearnXp(15);
        return true;
    }
    int activeLearnDaysThisWeek() {
        long today = System.currentTimeMillis() / 86400000L;
        return Logic.activeLearnDays(
                Logic.parseDayList(p.getString("learnDays", "")), today);
    }
    boolean lessonDone(int idx) { return p.getBoolean("lesson_" + idx, false); }
    int lessonsDoneCount() {
        int n = 0;
        for (int i = 0; i < Logic.LESSONS.length; i++) if (lessonDone(i)) n++;
        return n;
    }
    /** מסמן שיעור כהושלם ומעניק נקודות פעם אחת בלבד. */
    boolean completeLesson(int idx) {
        if (guestMode() || idx < 0 || idx >= Logic.LESSONS.length
                || lessonDone(idx)) return false;
        p.edit().putBoolean("lesson_" + idx, true).apply();
        awardLearnXp(Integer.parseInt(Logic.LESSONS[idx][3]));
        return true;
    }
    int quizRight() { return p.getInt("quizRight", 0); }
    int quizTotal() { return p.getInt("quizTotal", 0); }
    void recordQuiz(boolean right) {
        if (guestMode()) return;
        p.edit().putInt("quizTotal", quizTotal() + 1)
                .putInt("quizRight", quizRight() + (right ? 1 : 0)).apply();
        if (right) awardLearnXp(5);
    }

    /* מבחן שבועי: מתי נערך ומה הציון האחרון */
    long weeklyTestLastMs() { return p.getLong("weeklyTestAt", 0); }
    int weeklyTestRight() { return p.getInt("weeklyRight", 0); }
    int weeklyTestTotal() { return p.getInt("weeklyTotal", 0); }
    void saveWeeklyTest(int right, int total) {
        if (guestMode()) return;
        p.edit().putLong("weeklyTestAt", System.currentTimeMillis())
                .putInt("weeklyRight", Math.max(0, right))
                .putInt("weeklyTotal", Math.max(0, total)).apply();
    }

    /* --- אמינות: יומן תקלות מקומי ושחזור מושב --- */
    void saveCrash(String stack) {
        String trimmed = stack == null ? "" : stack;
        if (trimmed.length() > 6000) trimmed = trimmed.substring(0, 6000);
        p.edit().putString("lastCrash", trimmed)
                .putLong("lastCrashAt", System.currentTimeMillis())
                .putInt("crashCount", p.getInt("crashCount", 0) + 1).apply();
    }
    String lastCrash() { return p.getString("lastCrash", ""); }
    long lastCrashAt() { return p.getLong("lastCrashAt", 0); }
    int crashCount() { return p.getInt("crashCount", 0); }
    void clearCrash() {
        p.edit().remove("lastCrash").remove("lastCrashAt").apply();
    }
    /** שמירת המושב האחרון לשחזור אחרי סגירה/קריסה, בלי ניגון אוטומטי. */
    void saveSession(Song song, double positionSec) {
        if (guestMode()) return;
        if (song == null) return;
        p.edit().putString("sessionSong", song.toJson().toString())
                .putLong("sessionPos", Double.doubleToLongBits(
                        Double.isFinite(positionSec)
                                ? Math.max(0, positionSec) : 0))
                .putLong("sessionAt", System.currentTimeMillis()).apply();
    }
    Song sessionSong() {
        try {
            String json = p.getString("sessionSong", "");
            if (json.isEmpty()) return null;
            Song s = Song.fromJson(new JSONObject(json));
            return s.id == null || s.id.isEmpty() ? null : s;
        } catch (Exception e) { return null; }
    }
    double sessionPosition() {
        double pos = Double.longBitsToDouble(p.getLong("sessionPos", 0L));
        return Double.isFinite(pos) ? Math.max(0, pos) : 0;
    }

    /* התאמה אישית: ערכת צבע, צפיפות, גופן תעתיק, סדר מסך בית */
    int palette() { return clamp(p.getInt("palette", 4), 0, 4); }
    void setPalette(int v) { p.edit().putInt("palette", v).apply(); }
    int density() { return clamp(p.getInt("density", 1), 0, 2); }
    void setDensity(int v) { p.edit().putInt("density", v).apply(); }
    int translitFont() { return clamp(p.getInt("translitFont", 0), 0, 2); }
    void setTranslitFont(int v) { p.edit().putInt("translitFont", v).apply(); }
    int homeOrder() { return clamp(p.getInt("homeOrder", 0), 0, 3); }
    void setHomeOrder(int v) { p.edit().putInt("homeOrder", v).apply(); }

    /* --- פרטיות: נעילת אפליקציה, מצב אורח, מחיקה מלאה --- */
    boolean appLockEnabled() { return p.getBoolean("appLock", false)
            && !p.getString("appLockHash", "").isEmpty(); }
    void setAppLockPin(String pin) {
        String h = hash("lock:" + pin);
        if (!h.isEmpty()) {
            p.edit().putString("appLockHash", h)
                    .putBoolean("appLock", true).apply();
        }
    }
    boolean checkAppLockPin(String pin) {
        return pin != null && checkSecret("appLockHash", "lock:" + pin);
    }
    void disableAppLock() {
        p.edit().remove("appLockHash").putBoolean("appLock", false).apply();
    }
    boolean guestMode() { return p.getBoolean("guestMode", false); }
    void setGuestMode(boolean v) { p.edit().putBoolean("guestMode", v).apply(); }

    /** מחיקת כל הנתונים המקומיים: ספרייה, הגדרות, סיסמאות, מושב. */
    void wipeAllData() {
        p.edit().clear().apply();
    }


    /* --- תיקוני תעתיק אישיים (מילון חריגים של המשתמש) --- */
    java.util.Map<String, String> customTranslit() {
        java.util.Map<String, String> out = new java.util.HashMap<>();
        try {
            JSONObject o = new JSONObject(p.getString("customTranslit", "{}"));
            java.util.Iterator<String> keys = o.keys();
            while (keys.hasNext()) {
                String k = keys.next();
                String v = o.optString(k);
                if (!v.isEmpty()) out.put(k, v);
            }
        } catch (Exception ignored) {}
        return out;
    }
    void setCustomTranslit(String arabic, String hebrew) {
        if (guestMode()) return;
        if (arabic == null || arabic.trim().isEmpty()) return;
        java.util.Map<String, String> map = customTranslit();
        if (hebrew == null || hebrew.trim().isEmpty()) map.remove(arabic.trim());
        else {
            if (!map.containsKey(arabic.trim()) && map.size() >= 500) return;
            map.put(arabic.trim(), hebrew.trim());
        }
        JSONObject o = new JSONObject();
        try {
            for (java.util.Map.Entry<String, String> e : map.entrySet()) {
                o.put(e.getKey(), e.getValue());
            }
        } catch (Exception ignored) {}
        p.edit().putString("customTranslit", o.toString()).apply();
    }

    /* --- מטמון מילים מאומת במכשיר (עד 40 שירים, עם מקור) --- */
    void saveCachedLyrics(String songId,
            java.util.List<Net.Line> lines) {
        saveCachedLyrics(songId, lines, false);
    }
    void saveCachedLyrics(String songId,
            java.util.List<Net.Line> lines, boolean force) {
        synchronized (LOCK) {
            saveCachedLyricsLocked(songId, lines, force);
        }
    }
    private void saveCachedLyricsLocked(String songId,
            java.util.List<Net.Line> lines, boolean force) {
        // רק שורות ראויות: מטמון שכולו ריק לא מפנה שיר אחר
        // ולא נטען אחר כך כ"יש מילים".
        lines = Logic.cacheableLyrics(lines);
        if (guestMode() || songId == null || songId.isEmpty()
                || lines.isEmpty()) return;
        if (!force) {
            // מטמון מתוזמן/מתוקן לא נדרס במילים משוערות גרועות יותר
            java.util.List<Net.Line> existing = loadCachedLyrics(songId);
            if (!existing.isEmpty()
                    && !Logic.lyricsReplacementBetter(existing, lines)) {
                return;
            }
        }
        try {
            JSONArray a = new JSONArray();
            int chars = 0;
            boolean truncated = lines.size() > 800;
            for (Net.Line l : lines) {
                if (a.length() >= 800) {
                    truncated = true;
                    break;
                }
                // שורה בודדת ענקית (פסקת תיאור) לא מנפחת את
                // המטמון מעבר לתקרה רק כי הבדיקה לפני ההוספה.
                String ar = l.ar == null ? "" : l.ar;
                String he = l.he == null ? "" : l.he;
                if (a.length() > 0 && chars
                        + Math.min(4000, ar.length())
                        + Math.min(4000, he.length()) > 120000) {
                    truncated = true;
                    break;
                }
                if (ar.length() > 4000) {
                    ar = ar.substring(0, 4000); truncated = true;
                }
                if (he.length() > 4000) {
                    he = he.substring(0, 4000); truncated = true;
                }
                chars += ar.length() + he.length();
                JSONObject o = new JSONObject();
                o.put("ar", ar); o.put("he", he);
                o.put("t", Logic.saneLineTime(l.t));
                o.put("src", l.source); o.put("est", l.estimated);
                a.put(o);
            }
            JSONArray ids = new JSONArray(p.getString("lyricsCacheIds2", "[]"));
            java.util.List<String> list = new ArrayList<>();
            for (int i = 0; i < ids.length(); i++) {
                String id = ids.optString(i);
                if (!id.equals(songId) && !id.isEmpty()
                        && !list.contains(id)) {
                    list.add(id);
                }
            }
            list.add(0, songId);
            android.content.SharedPreferences.Editor ed = p.edit();
            java.util.Set<String> protectedIds = new java.util.HashSet<>();
            for (Song savedSong : offlineSongs()) {
                protectedIds.add(savedSong.id);
            }
            boolean newProtected = protectedIds.contains(songId);
            while (list.size() > 300) {
                // 50.3: הקורבן לעולם לא השיר החדש עצמו — אחרת
                // נכתבת רשומת מטמון יתומה שלא תפונה לעולם.
                int victim = Logic.lyricsCacheVictim(list,
                        protectedIds, songId, newProtected);
                if (victim < 0) return;
                String victimId = list.remove(victim);
                ed.remove("lyr3_" + victimId).remove("lyr3at_" + victimId)
                        .remove("lyrPartial_" + victimId)
                        .remove("lyrTry_" + victimId);
            }
            JSONArray kept = new JSONArray();
            for (String id : list) kept.put(id);
            ed.putString("lyr3_" + songId, a.toString())
              .putLong("lyr3at_" + songId, System.currentTimeMillis())
              .putBoolean("lyrPartial_" + songId, truncated)
              .putString("lyricsCacheIds2", kept.toString());
            if (newProtected) ed.commit(); else ed.apply();
        } catch (Exception ignored) {}
    }
    boolean cachedLyricsPartial(String songId) {
        return songId != null && !songId.isEmpty()
                && p.getBoolean("lyrPartial_" + songId, false);
    }
    long cachedLyricsSavedAt(String songId) {
        return songId == null ? 0 : p.getLong("lyr3at_" + songId, 0);
    }
    void touchCachedLyricsAttempt(String songId) {
        if (!guestMode() && songId != null && !songId.isEmpty()) {
            // ניסיון רענון אינו שמירה: לא מזייף את זמן המטמון
            p.edit().putLong("lyrTry_" + songId,
                    System.currentTimeMillis()).apply();
        }
    }
    /** 50.3: ספירת שורות בלי לבנות Line ובלי לתעתק על UI. */
    int cachedLyricsCount(String songId) {
        if (songId == null || songId.isEmpty()) return 0;
        try {
            JSONArray a = new JSONArray(
                    p.getString("lyr3_" + songId, "[]"));
            int n = 0;
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.optJSONObject(i);
                if (o != null && !o.optString("ar").isEmpty()) n++;
            }
            return n;
        } catch (Exception e) {
            return 0;
        }
    }
    java.util.List<Net.Line> loadCachedLyrics(String songId) {
        java.util.List<Net.Line> out = new ArrayList<>();
        if (songId == null || songId.isEmpty()) return out;
        try {
            JSONArray a = new JSONArray(p.getString("lyr3_" + songId, "[]"));
            for (int i = 0; i < a.length(); i++) {
                JSONObject o = a.optJSONObject(i);
                if (o == null || o.optString("ar").isEmpty()) continue;
                String he = o.optString("he");
                String src = o.optString("src");
                // 50.4: תעתיק עם ג׳ מצרית נשמר כמו שהוא, אחרת
                // ההגייה משתנה אחרי הפעלה מחדש/אופליין.
                boolean keepHe = src.contains("הדבקת") || src.contains("שמיעה")
                        || src.contains("תיקון אישי")
                        || src.contains("קטלוג")
                        || src.contains("מצרי");
                if (!keepHe) he = "";
                double lt = Logic.saneLineTime(o.optDouble("t", -1));
                out.add(he.isEmpty()
                        ? new Net.Line(o.optString("ar"), lt,
                                o.optString("src"), o.optBoolean("est"))
                        : new Net.Line(o.optString("ar"), he, lt,
                                o.optString("src"), o.optBoolean("est")));
            }
        } catch (Exception ignored) {}
        return out;
    }
    /** ניקוי כפילויות כותרת בפלייליסט; מחזיר כמה הוסרו. */
    int dedupePlaylistByTitle(String name) {
        // קריאה־שינוי־כתיבה תחת המנעול המשותף: שני מופעי
        // Store (מסך+רקע) לא דורסים זה את עדכון זה.
        synchronized (LOCK) { return dedupePlaylistByTitleLocked(name); }
    }
    private int dedupePlaylistByTitleLocked(String name) {
        if (guestMode() || name == null
                || !playlistNames().contains(name.trim())) return 0;
        name = name.trim();
        List<Song> before = playlist(name);
        List<Song> after = Logic.dedupeByTitle(before);
        if (after.size() != before.size()) writeList("pl_" + name, after);
        return before.size() - after.size();
    }
    int dedupeFavoritesByTitle() {
        // קריאה־שינוי־כתיבה תחת המנעול המשותף: שני מופעי
        // Store (מסך+רקע) לא דורסים זה את עדכון זה.
        synchronized (LOCK) { return dedupeFavoritesByTitleLocked(); }
    }
    private int dedupeFavoritesByTitleLocked() {
        if (guestMode()) return 0;
        List<Song> before = favorites();
        List<Song> after = Logic.dedupeByTitle(before);
        if (after.size() != before.size()) writeList("favorites", after);
        return before.size() - after.size();
    }
    void deleteCachedLyrics(String songId) {
        synchronized (LOCK) { deleteCachedLyricsLocked(songId); }
    }
    private void deleteCachedLyricsLocked(String songId) {
        if (songId == null || songId.isEmpty()) return;
        try {
            JSONArray ids = new JSONArray(p.getString("lyricsCacheIds2", "[]"));
            JSONArray kept = new JSONArray();
            for (int i = 0; i < ids.length(); i++) {
                if (!songId.equals(ids.optString(i))) kept.put(ids.optString(i));
            }
            p.edit().remove("lyr3_" + songId).remove("lyr3at_" + songId)
                    .remove("lyrPartial_" + songId)
                    .remove("lyrTry_" + songId)
                    .putString("lyricsCacheIds2", kept.toString()).apply();
        } catch (Exception ignored) {}
    }
    void clearCachedLyricsExcept(java.util.Set<String> keepIds) {
        synchronized (LOCK) { clearCachedLyricsExceptLocked(keepIds); }
    }
    private void clearCachedLyricsExceptLocked(
            java.util.Set<String> keepIds) {
        try {
            JSONArray ids = new JSONArray(p.getString("lyricsCacheIds2", "[]"));
            android.content.SharedPreferences.Editor ed = p.edit();
            JSONArray kept = new JSONArray();
            for (int i = 0; i < ids.length(); i++) {
                String id = ids.optString(i);
                if (keepIds != null && keepIds.contains(id)) kept.put(id);
                else ed.remove("lyr3_" + id).remove("lyr3at_" + id)
                        .remove("lyrPartial_" + id)
                        .remove("lyrTry_" + id);
            }
            ed.putString("lyricsCacheIds2", kept.toString())
              .remove("lyricsCacheIds").apply();
        } catch (Exception ignored) {}
    }
    void clearCachedLyrics() {
        synchronized (LOCK) { clearCachedLyricsLocked(); }
    }
    private void clearCachedLyricsLocked() {
        try {
            JSONArray ids = new JSONArray(p.getString("lyricsCacheIds2", "[]"));
            android.content.SharedPreferences.Editor ed = p.edit();
            for (int i = 0; i < ids.length(); i++) {
                ed.remove("lyr3_" + ids.optString(i))
                  .remove("lyr3at_" + ids.optString(i))
                  .remove("lyrPartial_" + ids.optString(i))
                  .remove("lyrTry_" + ids.optString(i));
            }
            ed.remove("lyricsCacheIds2").remove("lyricsCacheIds").apply();
        } catch (Exception ignored) {}
    }

    /* --- גיבוי: ייצוא/ייבוא ספרייה והגדרות (בלי סיסמה) --- */
    private static boolean backupExcluded(String key) {
        return "pwHash".equals(key) || "recHash".equals(key) || "recQ".equals(key)
                || "appLockHash".equals(key) || "appLock".equals(key)
                || "lastCrash".equals(key) || "lastCrashAt".equals(key)
                || "guestMode".equals(key) || "kosher".equals(key)
                || "regularFirst".equals(key) || "hideVideo".equals(key)
                || "listenLog".equals(key) || "searchHist".equals(key)
                || "searchCounts".equals(key) || "crashCount".equals(key)
                || key.startsWith("note_") || key.startsWith("pc_")
                || key.startsWith("skip_") || key.startsWith("lyrTry_")
                || key.startsWith("learnDays") || key.startsWith("weekly")
                || "challengeDay".equals(key)
                || key.startsWith("session")
                || key.startsWith("lyr3_") || key.startsWith("lyr3at_")
                || key.startsWith("lyrPartial_")
                || "lyricsCacheIds2".equals(key)
                || "lyricsCacheIds".equals(key)
                || key.startsWith("widget_");
    }

    /** מילים של שיר שמור/מתוקן אישית כן נכנסות לגיבוי, עם
        תקרה: שיר "שמור" בלי מילים במכשיר חדש אינו שמור באמת. */
    private boolean backupLyricsKey(String key, Object v) {
        if (!(v instanceof String) || !key.startsWith("lyr3_")) {
            return false;
        }
        String id = key.substring(5);
        boolean protectedSong = false;
        for (Song s : offlineSongs()) {
            if (s.id.equals(id)) { protectedSong = true; break; }
        }
        String text = (String) v;
        return (protectedSong || text.contains("תיקון אישי"))
                && text.length() <= 200000;
    }

    String exportJson() {
        try {
            JSONObject root = new JSONObject();
            root.put("app", "shirarabic");
            root.put("backupVersion", 1);
            root.put("exportedAt", System.currentTimeMillis());
            JSONObject prefs = new JSONObject();
            long lyricsBytes = 0;
            for (java.util.Map.Entry<String, ?> e : p.getAll().entrySet()) {
                if (backupExcluded(e.getKey())) {
                    if (!backupLyricsKey(e.getKey(), e.getValue())) {
                        continue;
                    }
                    lyricsBytes += ((String) e.getValue()).length();
                    if (lyricsBytes > 2000000) continue;
                }
                Object v = e.getValue();
                if (v instanceof String || v instanceof Boolean
                        || v instanceof Integer || v instanceof Long
                        || v instanceof Float) {
                    prefs.put(e.getKey(), v);
                }
            }
            root.put("prefs", prefs);
            return root.toString(2);
        } catch (Exception e) {
            return null;
        }
    }

    /** מחזיר מספר ערכים שיובאו, או -1 אם הקובץ לא תקין. */
    int importJson(String json) {
        // קריאה־שינוי־כתיבה תחת המנעול המשותף: שני מופעי
        // Store (מסך+רקע) לא דורסים זה את עדכון זה.
        synchronized (LOCK) { return importJsonLocked(json); }
    }
    private int importJsonLocked(String json) {
        if (!Logic.looksLikeBackup(json)) return -1;
        try {
            JSONObject root = new JSONObject(json);
            if (!"shirarabic".equals(root.optString("app"))) return -1;
            JSONObject prefs = root.optJSONObject("prefs");
            if (prefs == null || prefs.length() == 0
                    || prefs.length() > 5000
                    || json.length() > 8_000_000) return -1;
            Object version = root.opt("backupVersion");
            if (version != null && (!(version instanceof Number)
                    || ((Number) version).doubleValue() != 1.0)) {
                return -1;
            }
            if (guestMode()) return -1;
            // 50.4: קודם מאמתים ואוספים ערכים תקפים, ורק אז
            // מוחקים — גיבוי פגום לא מוחק ספרייה קיימת.
            java.util.List<Object[]> puts = new ArrayList<>();
            int count = 0;
            java.util.Iterator<String> keys = prefs.keys();
            while (keys.hasNext()) {
                String k = keys.next();
                // מילים שמורות/מתוקנות מהגיבוי חוזרות, אם תקינות
                if (backupExcluded(k)
                        && !(k.startsWith("lyr3_")
                            && prefs.opt(k) instanceof String)) {
                    continue;
                }
                Object v = prefs.get(k);
                // גיבוי ערוך לא שותל טיפוס שגוי שיפיל getBoolean וכו׳
                Object existing = p.getAll().get(k);
                if (existing != null
                        && !existing.getClass().equals(v.getClass())) {
                    // רק הרחבת int→long בטוחה; Double במקום int היה
                    // נשמר כ-Long ומפיל getInt בכל פתיחה.
                    boolean widen = existing instanceof Long
                            && v instanceof Integer;
                    if (!widen) continue;
                }
                if (existing == null && v instanceof Double) continue;
                // מפתח לא מוכר עם טיפוס מספרי/בוליאני עלול לשתול
                // ערך שיפיל getBoolean/getInt של הגדרה עתידית
                // 49.4: מכשיר חדש — הגדרות מספריות/בוליאניות
                // ודירוגים/היסטים חוזרים מהגיבוי לפי מפתחות
                // אמיתיים וטיפוס צפוי, לא לפי קיום קודם במכשיר.
                if (existing == null && !knownBackupKey(k, v)) continue;
                if (k.length() > 256) continue;
                if (v instanceof String) {
                    boolean libraryKey = k.startsWith("pl_")
                            || k.startsWith("bm_")
                            || k.startsWith("favline_")
                            || k.equals("favorites")
                            || k.equals("history")
                            || k.equals("offlineSongs")
                            || k.equals("pendingOffline")
                            || k.equals("playlistNames")
                            || k.equals("queue")
                            || k.equals("words")
                            || k.equals("customTranslit");
                    // ערך ספרייה פגום/ענק פוסל את הייבוא כולו
                    // לפני מחיקה, לא רק מדלג על המפתח ומוחק את
                    // הספרייה הקיימת בלי להחזיר אותה.
                    if (((String) v).length() > 400000
                            || !validBackupString(k, (String) v)) {
                        if (libraryKey) return -1;
                        continue;
                    }
                    puts.add(new Object[]{k, v});
                }
                else if (v instanceof Boolean
                        || v instanceof Integer || v instanceof Long) {
                    puts.add(new Object[]{k, v});
                }
                else if (v instanceof Double) {
                    // מספרים גדולים (חותמות זמן/היסט) נשמרים כ-Long
                    puts.add(new Object[]{k,
                            ((Double) v).longValue()});
                } else continue;
                count++;
            }
            if (count == 0) return -1;
            // 50.5: גיבוי תקין מבנית אבל בלי שום מפתח ספרייה
            // (למשל קובץ הגדרות בלבד) לא מוחק ספרייה קיימת.
            java.util.List<String> putKeys = new ArrayList<>();
            for (Object[] put : puts) putKeys.add((String) put[0]);
            boolean haveLibrary = !favorites().isEmpty()
                    || !offlineSongs().isEmpty()
                    || !playlistNames().isEmpty();
            if (haveLibrary && !Logic.backupHasLibrary(putKeys)) {
                return -1;
            }
            // הייבוא מחליף באמת: מוחקים הכול חוץ מסיסמאות/נעילה,
            // רק אחרי שיש ערכים תקפים להכניס במקומם.
            SharedPreferences.Editor ed = p.edit();
            for (String k : new java.util.ArrayList<>(
                    p.getAll().keySet())) {
                if (!backupExcluded(k) || k.startsWith("lyr3_")
                        || k.startsWith("lyr3at_")
                        || k.startsWith("lyrPartial_")) {
                    ed.remove(k);
                }
            }
            JSONArray restoredLyrics = new JSONArray();
            for (Object[] put : puts) {
                String pk = (String) put[0];
                if (pk.startsWith("lyr3_")) {
                    restoredLyrics.put(pk.substring(5));
                }
            }
            if (restoredLyrics.length() > 0) {
                ed.putString("lyricsCacheIds2",
                        restoredLyrics.toString());
            }
            for (Object[] put : puts) {
                String k = (String) put[0];
                Object v = put[1];
                if (v instanceof String) ed.putString(k, (String) v);
                else if (v instanceof Boolean) ed.putBoolean(k, (Boolean) v);
                else if (v instanceof Integer) ed.putInt(k, (Integer) v);
                else if (v instanceof Long) ed.putLong(k, (Long) v);
            }
            ed.apply();
            return count;
        } catch (Exception e) {
            return -1;
        }
    }

    /** צורת JSON צפויה למפתחות ספרייה/מטמון בגיבוי.
        מערך תקין מבנית אבל עם איברים מהטיפוס הלא נכון
        ("[123]" כמועדפים) הוא גיבוי פגום: הוא לא מחליף
        ספרייה קיימת ברשימה ריקה בשקט. */
    private static boolean validBackupString(String k, String v) {
        try {
            boolean songList = k.startsWith("pl_")
                    || k.equals("favorites") || k.equals("history")
                    || k.equals("offlineSongs") || k.equals("queue");
            boolean markList = k.startsWith("bm_")
                    || k.startsWith("favline_");
            if (songList || markList || k.equals("words")
                    || k.equals("pendingOffline")
                    || k.equals("playlistNames")) {
                JSONArray a = new JSONArray(v);
                for (int i = 0; i < a.length(); i++) {
                    if (songList) {
                        JSONObject o = a.optJSONObject(i);
                        boolean allowSpecial = k.equals("queue")
                                || k.equals("history");
                        if (o == null || !Logic.libraryIdOk(
                                o.optString("id").trim(),
                                allowSpecial)) return false;
                    } else if (markList) {
                        JSONObject o = a.optJSONObject(i);
                        if (o == null || !(o.opt("s")
                                instanceof Number)) return false;
                    } else if (k.equals("words")) {
                        JSONObject o = a.optJSONObject(i);
                        if (o == null || o.optString("ar")
                                .isEmpty()) return false;
                    } else if (!(a.opt(i) instanceof String)) {
                        return false;
                    }
                }
            } else if (k.startsWith("lyr3_")) {
                JSONArray a = new JSONArray(v);
                if (a.length() > 2000) return false;
                for (int i = 0; i < a.length(); i++) {
                    JSONObject o = a.optJSONObject(i);
                    if (o == null || o.optString("ar").isEmpty()) {
                        return false;
                    }
                }
            } else if (k.equals("customTranslit")
                    || k.equals("searchCounts")) {
                new JSONObject(v);
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /** מפתח גיבוי מוכר עם טיפוס צפוי (49.4). */
    private static boolean knownBackupKey(String k, Object v) {
        if (v instanceof String) {
            if (k.startsWith("pl_") || k.startsWith("bm_")
                    || k.startsWith("favline_")
                    || k.startsWith("lyr3_")
                    || k.startsWith("note_")
                    || k.startsWith("corr_")) return true;
            String stringKeys = " customTranslit favorites history "
                    + "language lastQuery lyricsCacheIds2 offlineSongs "
                    + "pendingOffline playlists queue recentSearches "
                    + "savedWords searchHistory sessionSong theme "
                    + "translitFontName userName lang lastCrash "
                    + "learnDays listenLog playlistNames recQ "
                    + "searchCounts searchHist widget_line "
                    + "widget_title words ";
            return stringKeys.contains(" " + k + " ");
        }
        if (k.startsWith("off_") || k.startsWith("lyr3at_")
                || k.startsWith("lyrTry_")) return v instanceof Number;
        if (k.startsWith("rate_") || k.startsWith("pc_")
                || k.startsWith("skip_")) return v instanceof Number;
        if (k.startsWith("lesson_") || k.startsWith("lyrPartial_"))
            return v instanceof Boolean;
        String boolKeys = " appLock autoplay batterySaver contrast dark "
                + "dataSaver guestMode hideTranslitPractice hideVideo "
                + "kosher layerAr layerHe "
                + "layerMean regularFirst relock shuffle strongCaption "
                + "translitNikud wifiOnly ";
        if (boolKeys.contains(" " + k + " ")) return v instanceof Boolean;
        String intKeys = " artShift autoLockMin crashCount density "
                + "dlQuality fontScale homeOrder imageQuality jeemMode "
                + "learnStreak learnXp lineRepeat metroBpm palette "
                + "playerMode quality quizRight quizTotal repeat "
                + "sleepMin sleepMode speedPct translitFont translitSize "
                + "weeklyRight weeklyTotal ";
        if (intKeys.contains(" " + k + " ")) return v instanceof Number;
        String longKeys = " challengeDay lastCrashAt learnLastDay "
                + "sessionAt sessionPos weeklyTestAt ";
        return longKeys.contains(" " + k + " ") && v instanceof Number;
    }
}
