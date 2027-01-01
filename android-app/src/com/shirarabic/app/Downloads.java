package com.shirarabic.app;

import android.content.Context;
import android.media.MediaPlayer;
import android.net.Uri;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * אופליין חוקי בלבד: קבצים שהמשתמש ייבא מהמכשיר או תוכן שמותר להוריד.
 * אין כאן הורדת שמע מיוטיוב — זה חסום בתנאי יוטיוב ולא עוקפים.
 * התשתית מלאה: ייבוא, אחסון פרטי, רשימה, גודל, מחיקה, ניגון אופליין.
 */
final class Downloads {
    private Downloads() {}
    private static final Object IMPORT_LOCK = new Object();
    private static int reservedFiles = 0;
    private static long reservedBytes = 0;
    // .part של ייבוא פעיל לא נמחק בניקוי שאריות/מחיקה מלאה
    private static final java.util.Set<String> activeParts =
            java.util.Collections.synchronizedSet(
                    new java.util.HashSet<>());

    static File dir(Context ctx) {
        File d = new File(ctx.getFilesDir(), "offline");
        if (!d.exists()) d.mkdirs();
        return d;
    }

    static List<File> list(Context ctx) {
        List<File> out = new ArrayList<>();
        File[] files = dir(ctx).listFiles();
        if (files != null) {
            java.util.Arrays.sort(files,
                    (a, b) -> Long.compare(b.lastModified(), a.lastModified()));
            long now = System.currentTimeMillis();
            for (File f : files) {
                if (!f.isFile()) continue;
                if (f.getName().endsWith(".part")) {
                    // ניקוי שאריות ייבוא שנקטע, לא ייבוא פעיל איטי
                    if (now - f.lastModified() > 3600000
                            && !activeParts.contains(f.getName())) {
                        f.delete();
                    }
                    continue;
                }
                out.add(f);
            }
        }
        return out;
    }

    static final long MAX_TOTAL_BYTES = 2L * 1024 * 1024 * 1024;
    static final int MAX_FILES = 300;
    static long totalBytes(Context ctx) {
        long sum = 0;
        File[] files = dir(ctx).listFiles();
        if (files != null) for (File f : files) {
            if (f.isFile()) sum += f.length(); // כולל .part
        }
        return sum;
    }
    static int fileCount(Context ctx) { return list(ctx).size(); }
    /** רק קבצים סופיים: .part פעיל נספר דרך ההזמנה, לא פעמיים. */
    static long totalFinalBytes(Context ctx) {
        long sum = 0;
        File[] files = dir(ctx).listFiles();
        if (files != null) for (File f : files) {
            if (f.isFile() && !f.getName().endsWith(".part")) {
                sum += f.length();
            }
        }
        return sum;
    }
    private static final java.util.Map<String, long[]> activeImports =
            new java.util.HashMap<>();
    // ייבוא מקביל שהסתיים מעלה מונה: בודקי מכסה מרעננים
    // ספירת קבצים סופיים מיד, לא רק כל 4MB.
    private static long completedImports = 0;
    // 52.1: דור מחיקה — "מחק הכול" בזמן ייבוא מבטל את
    // הייבוא לפני שינוי־השם הסופי, הקובץ לא קם לתחייה
    private static long clearGeneration = 0;

    /** התקדמות שמירה במכשיר, בבתים שנכתבו עד כה. */
    interface Progress { void onProgress(long doneBytes); }

    static File importFile(Context ctx, Uri uri, String displayName)
            throws Exception {
        return importFile(ctx, uri, displayName, null);
    }

    /** ייבוא קובץ שמע מהמכשיר לאחסון הפרטי, עם התקדמות גלויה. */
    static File importFile(Context ctx, Uri uri, String displayName,
                           Progress progress) throws Exception {
        String mime = null;
        try { mime = ctx.getContentResolver().getType(uri); }
        catch (Exception ignored) {}
        if (!Logic.audioImportOk(displayName, mime)) {
            throw new Exception("זה לא קובץ שמע מוכר");
        }
        // 53.7: פורמט מוכר שהמכשיר לא מנגן נדחה לפני העתקה
        String unplayable =
                Logic.importUnplayableExt(displayName, mime);
        if (!unplayable.isEmpty()) {
            throw new Exception("פורמט שמע מוכר (" + unplayable
                    + "), אבל המכשיר לא מנגן אותו — המר ל־MP3/FLAC");
        }
        // שם בטוח עם סיומת שמע תמיד, חסום בתים בלי לחתוך
        // אימוג'י באמצע (Logic.safeImportName).
        String name = Logic.safeImportName(displayName, mime);
        File out = new File(dir(ctx), name);
        // כפילות: אותו שם וגודל כבר שמור — לא מעתיקים שוב
        long srcSize = -1;
        try (android.database.Cursor c = ctx.getContentResolver().query(
                uri, new String[]{
                        android.provider.OpenableColumns.SIZE},
                null, null, null)) {
            if (c != null && c.moveToFirst() && !c.isNull(0))
                srcSize = c.getLong(0);
        } catch (Exception ignored) {}
        // 49.3: הזמנת מכסה אטומית — ייבואים מקביליים לא
        // עוברים יחד מעל 300 קבצים/2GB.
        long reserveBytes = srcSize > 0 ? srcSize : 0;
        synchronized (IMPORT_LOCK) {
            if (list(ctx).size() + reservedFiles >= MAX_FILES) {
                throw new Exception("הגעת למספר הקבצים המרבי במכשיר");
            }
            if (srcSize > 500L * 1024 * 1024) {
                throw new Exception("הקובץ גדול מדי (מעל 500MB)");
            }
            if (srcSize > 0) {
                long free = dir(ctx).getUsableSpace();
                if (free > 0 && srcSize > free - 16L * 1024 * 1024) {
                    throw new Exception("אין מספיק מקום פנוי במכשיר");
                }
                if (totalFinalBytes(ctx) + reservedBytes + srcSize
                        > MAX_TOTAL_BYTES) {
                    throw new Exception("הגעת למכסת האחסון באפליקציה");
                }
            }
            reservedFiles++;
            reservedBytes += reserveBytes;
        }
        final long gen;
        synchronized (IMPORT_LOCK) { gen = clearGeneration; }
        try {
            return importReserved(ctx, uri, name, progress,
                    reserveBytes, gen);
        } finally {
            synchronized (IMPORT_LOCK) {
                reservedFiles = Math.max(0, reservedFiles - 1);
                reservedBytes = Math.max(0, reservedBytes - reserveBytes);
            }
        }
    }
    private static File importReserved(Context ctx, Uri uri, String name,
            Progress progress, long reserveBytes, long gen)
            throws Exception {
        File out = new File(dir(ctx), name);
        // אותו שם+גודל אינו הוכחת זהות: לא מחזירים קובץ אחר בשקט.
        // הקובץ החדש יקבל שם ממוספר למטה.
        int n = 1;
        while (out.exists()) {
            int dot = name.lastIndexOf('.');
            String base = dot > 0 ? name.substring(0, dot) : name;
            String ext = dot > 0 ? name.substring(dot) : "";
            out = new File(dir(ctx), base + " (" + (++n) + ")" + ext);
        }
        // .part ייחודי: שני ייבואים באותו שם לא כותבים לאותו קובץ
        File part = new File(dir(ctx), out.getName() + "."
                + System.nanoTime() + ".part");
        activeParts.add(part.getName());
        synchronized (IMPORT_LOCK) {
            activeImports.put(part.getName(),
                    new long[]{reserveBytes, 0});
        }
        try {
        return importPart(ctx, uri, name, out, part, progress,
                reserveBytes, gen);
        } finally {
            activeParts.remove(part.getName());
            synchronized (IMPORT_LOCK) {
                activeImports.remove(part.getName());
            }
        }
    }
    private static File importPart(Context ctx, Uri uri, String name,
            File out, File part, Progress progress,
            long reserveBytes, long gen) throws Exception {
        try (InputStream in = ctx.getContentResolver().openInputStream(uri);
             FileOutputStream fos = new FileOutputStream(part)) {
            if (in == null) throw new Exception("לא ניתן לפתוח את הקובץ");
            byte[] buf = new byte[65536];
            int r;
            long done = 0;
            // 49.0: ספירת אחסון פעם אחת, לא סריקת תיקייה בכל 64KB
            // 50.5: מונה ההשלמות נקרא לפני צילום האחסון — ייבוא
            // מקביל שמסתיים באמצע ייראה בשינוי המונה וירענן,
            // לא ייפול בין הצילום למונה ויפרוץ מכסה בשקט.
            long seenCompleted;
            synchronized (IMPORT_LOCK) {
                seenCompleted = completedImports;
            }
            long existingBytes = totalFinalBytes(ctx);
            long sinceRefresh = 0;
            while ((r = in.read(buf)) != -1) {
                if (r == 0) continue; // לא EOF: לא חותכים קובץ
                done += r;
                sinceRefresh += r;
                if (sinceRefresh >= 4L * 1024 * 1024) {
                    sinceRefresh = 0;
                    existingBytes = totalFinalBytes(ctx);
                }
                if (done > 500L * 1024 * 1024) {
                    throw new Exception("הקובץ גדול מדי (מעל 500MB)");
                }
                // 49.4: מכסה אחת תחת מנעול — גם גודל לא ידוע
                // וגם הזמנת ייבוא מקביל שטרם נכתב נספרים.
                synchronized (IMPORT_LOCK) {
                    // קובץ מקביל שהפך סופי כבר לא נספר ב־others
                    // וגם לא ב־existingBytes הישן: בלי רענון
                    // המכסה נפרצת בגודל הקובץ שהסתיים.
                    if (completedImports != seenCompleted) {
                        seenCompleted = completedImports;
                        existingBytes = totalFinalBytes(ctx);
                        sinceRefresh = 0;
                    }
                    long[] mine = activeImports.get(part.getName());
                    if (mine != null) mine[1] = done;
                    long others = 0;
                    for (java.util.Map.Entry<String, long[]> e
                            : activeImports.entrySet()) {
                        if (!e.getKey().equals(part.getName())) {
                            others += Math.max(e.getValue()[0],
                                    e.getValue()[1]);
                        }
                    }
                    if (existingBytes + others + done > MAX_TOTAL_BYTES) {
                        throw new Exception("הגעת למכסת האחסון באפליקציה");
                    }
                }
                fos.write(buf, 0, r);
                if (progress != null) progress.onProgress(done);
            }
            fos.flush();
            try { fos.getFD().sync(); } catch (Exception ignored) {}
        } catch (Exception e) {
            part.delete();
            throw e;
        }
        // בדיקת מטא: קובץ שמע אמיתי עם משך
        android.media.MediaMetadataRetriever mmr =
                new android.media.MediaMetadataRetriever();
        try {
            mmr.setDataSource(part.getAbsolutePath());
            String dur = mmr.extractMetadata(
                    android.media.MediaMetadataRetriever
                            .METADATA_KEY_DURATION);
            long durMs = 0;
            try {
                if (dur != null) durMs = Long.parseLong(dur);
            } catch (Exception ignored) {}
            // חלק מהפורמטים לא מדווחים משך אבל יש בהם שמע
            // תקין ומתנגן: לא דוחים ייבוא לגיטימי בגלל מטא חסר.
            boolean hasAudio = "yes".equals(mmr.extractMetadata(
                    android.media.MediaMetadataRetriever
                            .METADATA_KEY_HAS_AUDIO));
            boolean hasVideo = "yes".equals(mmr.extractMetadata(
                    android.media.MediaMetadataRetriever
                            .METADATA_KEY_HAS_VIDEO));
            // 54.4: קודק המסלולים האמיתי קובע, לא המכולה:
            // AC3/ALAC/ADPCM לא נשמרים כמתנגנים, ועטיפה
            // מוטמעת אינה וידאו שפוסל שמע תקין.
            java.util.List<String> trackMimes =
                    new java.util.ArrayList<>();
            android.media.MediaExtractor extractor =
                    new android.media.MediaExtractor();
            try {
                extractor.setDataSource(part.getAbsolutePath());
                for (int ti = 0; ti < extractor.getTrackCount(); ti++) {
                    android.media.MediaFormat fmt =
                            extractor.getTrackFormat(ti);
                    String mime = fmt == null ? null
                            : fmt.getString(
                                    android.media.MediaFormat.KEY_MIME);
                    if (mime != null) trackMimes.add(mime);
                }
            } catch (Exception ignored) {
            } finally {
                try { extractor.release(); } catch (Exception ignored) {}
            }
            boolean coverOnly = hasVideo && !trackMimes.isEmpty()
                    && Logic.importMetadataOk(hasAudio, hasVideo,
                            durMs, trackMimes);
            if (hasVideo && !coverOnly) {
                part.delete();
                throw new Exception(
                        "זה קובץ וידאו, לא שמע — לא נשמר כשיר");
            }
            if (!Logic.importMetadataOk(hasAudio, hasVideo, durMs,
                    trackMimes)) {
                part.delete();
                throw new Exception("לא זוהה שמע תקין בקובץ");
            }
            // 54.5: קודק מסלול לא־מתנגן בתוך מכולה תקינה
            // (WMA/APE/Speex/ATRAC) נדחה בכנות, לא נשמר
            if (!Logic.importTrackMimesOk(trackMimes)) {
                part.delete();
                throw new Exception(
                        "פורמט השמע בקובץ לא מתנגן במכשיר"
                                + " — המר ל־MP3/FLAC");
            }
        } catch (Exception e) {
            part.delete();
            if (e.getMessage() != null
                    && (e.getMessage().contains("שמע")
                        || e.getMessage().contains("וידאו"))) throw e;
            throw new Exception("לא זוהה שמע תקין בקובץ");
        } finally {
            try { mmr.release(); } catch (Exception ignored) {}
        }
        // ייבוא מקבילי באותו שם: בחירת שם סופי ושינוי שם
        // באותו מנעול, כדי ששני ייבואים לא ידרסו זה את זה.
        synchronized (IMPORT_LOCK) {
            if (gen != clearGeneration) {
                part.delete();
                throw new Exception("הייבוא בוטל כי נמחקו הקבצים השמורים");
            }
            int m = 1;
            while (out.exists()) {
                int dot = name.lastIndexOf('.');
                String base = dot > 0 ? name.substring(0, dot) : name;
                String ext = dot > 0 ? name.substring(dot) : "";
                out = new File(dir(ctx), base + " (" + (++m) + ")" + ext);
            }
            if (!part.renameTo(out)) {
                part.delete();
                throw new Exception("שמירת הקובץ נכשלה");
            }
            completedImports++;
            return out;
        }
    }

    static boolean delete(File f) {
        // .part של ייבוא פעיל לא נמחק מתחת לכתיבה: הייבוא
        // היה נכשל בשינוי־השם הסופי בלי סיבה גלויה.
        // רק קובץ, לא תיקייה שעברה בטעות מהקורא
        return f != null && f.isFile()
                && !activeParts.contains(f.getName())
                && f.delete();
    }

    static void clearAll(Context ctx) {
        // תחת אותו מנעול כמו שינוי־השם הסופי בייבוא: קובץ
        // שהפך סופי באמצע המחיקה לא נשאר מאחור בשקט.
        synchronized (IMPORT_LOCK) {
            clearGeneration++;
            File[] files = dir(ctx).listFiles();
            if (files != null) for (File f : files) {
                if (f.isFile()
                        && !activeParts.contains(f.getName())) {
                    f.delete();
                }
            }
        }
    }

    /** נגן מקומי לקבצים מותרים/מיובאים — ניגון אופליין אמיתי. */
    static final class LocalPlayer {
        interface ExternalListener {
            void onExternalPause();
            void onExternalResume();
        }
        interface PreparedListener {
            void onPrepared(File f);
            void onError(File f, String message);
        }
        private MediaPlayer mp;
        private Context ctxHolder;
        private Runnable onCompletion;
        private ExternalListener externalListener;
        private PreparedListener preparedListener;
        private int generation = 0;
        private boolean preparing = false;
        private boolean prepared = false;
        private boolean desiredPlaying = false;
        private double pendingSeekSec = -1;
        private long pendingSeekAtMs = 0;
        private float pendingSpeed = 0f;
        private File currentFile;
        private android.media.AudioManager audioManager;
        private android.media.AudioFocusRequest focusRequest;
        private boolean noisyRegistered = false;
        private boolean resumeAfterFocus = false;
        private boolean wasPlayingBeforeFocus = false;
        private boolean userPaused = false;
        private final android.content.BroadcastReceiver noisyReceiver =
                new android.content.BroadcastReceiver() {
            @Override public void onReceive(Context context,
                    android.content.Intent intent) {
                if (android.media.AudioManager.ACTION_AUDIO_BECOMING_NOISY
                        .equals(intent.getAction())
                        && (playing() || (preparing && desiredPlaying))) {
                    // גם בהכנה: אוזניות נותקו לפני start, השיר לא
                    // יתחיל פתאום מהרמקול.
                    resumeAfterFocus = false;
                    userPaused = true;
                    desiredPlaying = false;
                    pauseInternal();
                    if (externalListener != null) {
                        externalListener.onExternalPause();
                    }
                }
            }
        };
        private final android.media.AudioManager
                .OnAudioFocusChangeListener focusListener = change -> {
            int action = Logic.audioFocusAction(change);
            if (action == 3) {
                setVolume(0.2f);
            } else if (action == 1 || action == 2) {
                wasPlayingBeforeFocus = playing()
                        || (preparing && desiredPlaying);
                resumeAfterFocus = action == 1;
                if (wasPlayingBeforeFocus) {
                    if (preparing) desiredPlaying = false;
                    pauseInternal();
                    if (externalListener != null) {
                        externalListener.onExternalPause();
                    }
                }
            } else if (change == android.media.AudioManager.AUDIOFOCUS_GAIN) {
                setVolume(1f);
                if (preparing && wasPlayingBeforeFocus
                        && resumeAfterFocus && !userPaused) {
                    // המיקוד חזר לפני מוכנות: onPrepared יתחיל,
                    // לא מסמנים "מנגן" לפני שיש שמע.
                    desiredPlaying = true;
                    return;
                }
                if (Logic.shouldResumeAfterFocus(wasPlayingBeforeFocus,
                        resumeAfterFocus, userPaused) && mp != null
                        && prepared) {
                    desiredPlaying = true;
                    try { mp.start(); } catch (Exception ignored) {}
                    registerNoisy();
                    if (externalListener != null) {
                        externalListener.onExternalResume();
                    }
                }
                resumeAfterFocus = false;
                wasPlayingBeforeFocus = false;
            }
        };
        void setContext(Context ctx) {
            ctxHolder = ctx == null ? null : ctx.getApplicationContext();
        }
        void setOnCompletion(Runnable r) { onCompletion = r; }
        void setExternalListener(ExternalListener l) { externalListener = l; }
        void setPreparedListener(PreparedListener l) {
            preparedListener = l;
        }
        boolean preparing() { return preparing; }
        private boolean requestFocus() {
            if (ctxHolder == null) return true;
            try {
                audioManager = (android.media.AudioManager)
                        ctxHolder.getSystemService(Context.AUDIO_SERVICE);
                if (audioManager == null) return true;
                int result;
                if (android.os.Build.VERSION.SDK_INT >= 26) {
                    android.media.AudioAttributes attrs =
                            new android.media.AudioAttributes.Builder()
                            .setUsage(android.media.AudioAttributes.USAGE_MEDIA)
                            .setContentType(android.media.AudioAttributes
                                    .CONTENT_TYPE_MUSIC).build();
                    focusRequest = new android.media.AudioFocusRequest
                            .Builder(android.media.AudioManager
                                    .AUDIOFOCUS_GAIN)
                            .setAudioAttributes(attrs)
                            .setOnAudioFocusChangeListener(focusListener)
                            .setWillPauseWhenDucked(false).build();
                    result = audioManager.requestAudioFocus(focusRequest);
                } else {
                    result = audioManager.requestAudioFocus(focusListener,
                            android.media.AudioManager.STREAM_MUSIC,
                            android.media.AudioManager.AUDIOFOCUS_GAIN);
                }
                return result == android.media.AudioManager
                        .AUDIOFOCUS_REQUEST_GRANTED;
            } catch (Exception ignored) { return true; }
        }
        private void abandonFocus() {
            try {
                if (audioManager == null) return;
                if (android.os.Build.VERSION.SDK_INT >= 26
                        && focusRequest != null) {
                    audioManager.abandonAudioFocusRequest(focusRequest);
                } else {
                    audioManager.abandonAudioFocus(focusListener);
                }
            } catch (Exception ignored) {}
        }
        private void registerNoisy() {
            if (ctxHolder == null || noisyRegistered) return;
            try {
                ctxHolder.registerReceiver(noisyReceiver,
                        new android.content.IntentFilter(android.media
                                .AudioManager.ACTION_AUDIO_BECOMING_NOISY));
                noisyRegistered = true;
            } catch (Exception ignored) {}
        }
        private void unregisterNoisy() {
            if (ctxHolder == null || !noisyRegistered) return;
            try { ctxHolder.unregisterReceiver(noisyReceiver); }
            catch (Exception ignored) {}
            noisyRegistered = false;
        }
        void play(File f) throws Exception {
            stop();
            final int gen = ++generation;
            currentFile = f;
            userPaused = false;
            desiredPlaying = true;
            resumeAfterFocus = false;
            preparing = true;
            prepared = false;
            pendingSeekSec = -1;
            mp = new MediaPlayer();
            try {
                try {
                    mp.setWakeMode(ctxHolder,
                            android.os.PowerManager.PARTIAL_WAKE_LOCK);
                } catch (Exception ignored) {}
                mp.setDataSource(f.getAbsolutePath());
                mp.setOnCompletionListener(m -> {
                    if (gen != generation) return;
                    desiredPlaying = false;
                    unregisterNoisy();
                    abandonFocus();
                    if (onCompletion != null) onCompletion.run();
                });
                mp.setOnPreparedListener(m -> {
                    if (gen != generation || mp != m) return;
                    preparing = false;
                    prepared = true;
                    // מהירות לא מוחלת לפני start: setPlaybackParams
                    // חיובי עלול להפעיל שיר מושהה מעצמו.
                    if (pendingSeekSec >= 0 && desiredPlaying
                            && !userPaused) {
                        // start רק אחרי seek-complete: לא שומעים
                        // רגע מההתחלה לפני הקפיצה לשורה.
                        double at = pendingSeekSec;
                        pendingSeekSec = -1;
                        final boolean[] finished = {false};
                        Runnable finish = () -> {
                            if (finished[0] || gen != generation
                                    || mp != m) return;
                            finished[0] = true;
                            finishPrepared(f, gen);
                        };
                        m.setOnSeekCompleteListener(mm -> finish.run());
                        try {
                            m.seekTo((int) (Math.max(0, at) * 1000));
                            new android.os.Handler(
                                    android.os.Looper.getMainLooper())
                                    .postDelayed(finish, 1500);
                        } catch (Exception e) {
                            finish.run();
                        }
                        return;
                    }
                    if (pendingSeekSec >= 0) {
                        double at = pendingSeekSec;
                        pendingSeekSec = -1;
                        seek(at);
                    }
                    finishPrepared(f, gen);
                });
                mp.setOnErrorListener((m, what, extra) -> {
                    if (gen != generation) return true;
                    PreparedListener l = preparedListener;
                    stop();
                    if (l != null) l.onError(f,
                            "לא ניתן לנגן את הקובץ");
                    return true;
                });
                // מיקוד וניתוק אוזניות נרשמים כבר בהכנה, לא רק
                // אחרי start, כדי לא להתחיל לרמקול/לשיחה.
                registerNoisy();
                requestFocus();
                // אסינכרוני: קובץ גדול/איטי לא מקפיא את המסך
                mp.prepareAsync();
            } catch (Exception e) {
                stop();
                throw e;
            }
        }
        private void finishPrepared(File f, int gen) {
            if (gen != generation || mp == null) return;
            if (desiredPlaying && !userPaused) {
                if (!requestFocus()) {
                    PreparedListener l = preparedListener;
                    stop();
                    if (l != null) l.onError(f,
                            "השמע תפוס באפליקציה אחרת");
                    return;
                }
                registerNoisy();
                try { mp.start(); applyPendingSpeed(); }
                catch (Exception e) {
                    PreparedListener l = preparedListener;
                    stop();
                    if (l != null) l.onError(f,
                            "לא ניתן לנגן את הקובץ");
                    return;
                }
            }
            if (preparedListener != null) {
                preparedListener.onPrepared(f);
            }
        }
        private void pauseInternal() {
            try {
                if (mp != null && prepared && mp.isPlaying()) mp.pause();
            } catch (Exception ignored) {}
            unregisterNoisy();
        }
        void pause() {
            userPaused = true;
            desiredPlaying = false;
            resumeAfterFocus = false;
            pauseInternal();
        }
        boolean resume() {
            if (mp == null) return false;
            userPaused = false;
            desiredPlaying = true;
            if (preparing) return true; // יתחיל ב-onPrepared
            if (!prepared) return false;
            if (!requestFocus()) return false;
            registerNoisy();
            try { mp.start(); applyPendingSpeed(); return mp.isPlaying(); }
            catch (Exception e) { stop(); return false; }
        }
        boolean playing() {
            try { return mp != null && prepared && mp.isPlaying(); }
            catch (Exception e) { return false; }
        }
        double positionSec() {
            if (pendingSeekSec >= 0 && Logic.pendingSeekExpired(
                    pendingSeekAtMs, System.currentTimeMillis())) {
                pendingSeekSec = -1;
            }
            if (pendingSeekSec >= 0) return pendingSeekSec;
            if (mp == null || !prepared) return 0;
            try {
                return Math.max(0, mp.getCurrentPosition() / 1000.0);
            } catch (Exception e) { return 0; }
        }
        double durationSec() {
            if (mp == null || !prepared) return 0;
            try {
                // getDuration מחזיר -1 כשלא ידוע: לא משך שלילי
                return Math.max(0, mp.getDuration() / 1000.0);
            } catch (Exception e) { return 0; }
        }
        private void applyPendingSpeed() {
            if (pendingSpeed <= 0 || mp == null || !prepared) return;
            float sp = pendingSpeed;
            pendingSpeed = 0f;
            try {
                mp.setPlaybackParams(
                        mp.getPlaybackParams().setSpeed(sp));
            } catch (Exception ignored) {}
        }
        void setSpeed(float s) {
            float clamped = Float.isFinite(s)
                    ? Math.max(0.25f, Math.min(2f, s)) : 1f;
            if (!Logic.shouldApplyLocalSpeedNow(prepared,
                    desiredPlaying, userPaused) || mp == null) {
                pendingSpeed = clamped;
                return;
            }
            // מהירות ממתינה ישנה לא תוחל שוב ב-resume הבא
            // ותדרוס את הבחירה הנוכחית.
            pendingSpeed = 0f;
            try {
                mp.setPlaybackParams(
                        mp.getPlaybackParams().setSpeed(clamped));
            } catch (Exception ignored) { pendingSpeed = clamped; }
        }
        void setVolume(float v) {
            if (mp != null) {
                try { mp.setVolume(v, v); } catch (Exception ignored) {}
            }
        }
        void seek(double sec) {
            // יעד ענק/לא־סופי לא גולש ב־(int)(at*1000)
            double at = Logic.saneSeekSec(sec, durationSec());
            if (mp == null || !prepared) {
                pendingSeekSec = at;
                pendingSeekAtMs = System.currentTimeMillis();
                return;
            }
            // 49.3: מיקום ממתין עד seek-complete — ההדגשה לא
            // קופצת חזרה למיקום הישן בזמן seek מקומי.
            pendingSeekSec = at;
            pendingSeekAtMs = System.currentTimeMillis();
            final int gen = generation;
            try {
                mp.setOnSeekCompleteListener(m -> {
                    if (gen == generation) pendingSeekSec = -1;
                });
                mp.seekTo((int) (at * 1000));
            } catch (Exception ignored) { pendingSeekSec = -1; }
        }
        void stop() {
            generation++;
            preparing = false;
            prepared = false;
            desiredPlaying = false;
            pendingSeekSec = -1;
            pendingSeekAtMs = 0;
            // pendingSpeed נשמר: מהירות היא הגדרת משתמש, לא של שיר
            currentFile = null;
            unregisterNoisy();
            abandonFocus();
            resumeAfterFocus = false;
            wasPlayingBeforeFocus = false;
            if (mp != null) {
                try { mp.stop(); } catch (Exception ignored) {}
                mp.release(); mp = null;
            }
        }
    }
}
