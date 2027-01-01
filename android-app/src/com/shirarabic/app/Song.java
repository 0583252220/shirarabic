package com.shirarabic.app;

import org.json.JSONObject;

/** שיר אחד: מזהה יוטיוב, כותרות, משך וערוץ. */
final class Song {
    final String id;
    String titleAr;
    String titleHe;
    String channel;
    long durationSec;
    int hits = 1;
    // 53.7: מקורות עצמאיים שמצאו את השיר (exact/lemnos/raw).
    // hits נגזר מהקבוצה, לא מסדר ההגעה: צורת־כתיב/ז'אנר
    // שהגיעה ראשונה לא מנפחת hits מעבר למקורות האמיתיים.
    final java.util.Set<String> hitSources =
            new java.util.HashSet<>();
    void noteHitSource(String tag) {
        if (tag == null || tag.isEmpty()) return;
        if (hitSources.add(tag)) hits = hitSources.size() + 1;
    }
    int versions = 1; // גרסאות לאותה כותרת בתוצאות הנוכחיות

    Song(String id, String titleAr, String channel, long durationSec) {
        this.id = id;
        this.titleAr = titleAr == null ? "" : titleAr;
        this.titleHe = Translit.arabicToHebrew(this.titleAr,
                Translit.isEgyptianJeemContext(this.titleAr, channel));
        this.channel = channel == null ? "" : channel;
        this.durationSec = durationSec;
    }

    /** מיזוג מקורות: כותרת מלאה/ערבית וערוץ לא־גנרי מנצחים
     *  עותק ראשון חתוך או לטיני מאותו מזהה. */
    void enrichFrom(Song other) {
        if (other == null) return;
        String better = Logic.chooseBetterTitle(titleAr, other.titleAr);
        boolean titleChanged = !better.equals(titleAr);
        if (titleChanged) titleAr = better;
        // משך קליפ־דמה (מתחת ל־45 שניות) מאותו מזהה מתוקן
        // במשך המלא ממקור אחר, לא נשאר כ"שיר קצר" כוזב.
        if (other.durationSec > 0
                && (durationSec <= 0
                    || (durationSec < 45
                        && other.durationSec >= 45))) {
            durationSec = other.durationSec;
        }
        String betterChannel = Logic.chooseBetterChannel(
                channel, other.channel);
        boolean channelChanged = betterChannel != null
                && !betterChannel.equals(channel);
        if (channelChanged) channel = betterChannel;
        // ערוץ חדש יכול לשנות הגיית ג׳ מצרית גם כשהכותרת
        // לא השתנתה: התעתיק מחושב מחדש אחרי שניהם.
        if (titleChanged || channelChanged) {
            titleHe = Translit.arabicToHebrew(titleAr,
                    Translit.isEgyptianJeemContext(titleAr, channel));
        }
    }

    JSONObject toJson() {
        JSONObject o = new JSONObject();
        try {
            o.put("id", id); o.put("ar", titleAr);
            o.put("ch", channel); o.put("dur", durationSec);
        } catch (Exception ignored) {}
        return o;
    }

    static Song fromJson(JSONObject o) {
        return new Song(o.optString("id"), o.optString("ar"),
                o.optString("ch"), o.optLong("dur"));
    }

    String durationText() {
        // 54.7: משך מעל שעה באותו פורמט כמו המיקום
        // (1:15:00, לא 75:00) — TalkBack ורוחב יציב.
        return durationSec <= 0 ? "" : Logic.formatTime(durationSec);
    }
}
