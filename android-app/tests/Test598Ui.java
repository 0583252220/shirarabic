package com.shirarabic.app;
import java.util.*;
// UI צליל ואקולייזר + כותרות מילון/לבדיקה:
// קודם אריח „אקולייזר“ עיוור פתח מיד פאנל
// של המכשיר בלי לדעת אם יש פאנל, בלי עוצמה
// אמיתית ובלי השתקה מהנגן, ותת־דיאלוגי
// מילון/לבדיקה נשאו כותרת לפי מצב הנגן.
// עכשיו אריח חי אחד ודיאלוג דק אחד עם מצב,
// תצוגת שיר ועוצמה ויעד כן לפני כל הקשה,
// וכותרת נקייה אחת לכשר ולרגיל.
final class Test598Ui {
    static void eq(Object g,Object w,String n){TestMain.eq(g,w,n);}
    static void ok(boolean c,String n){TestMain.ok(c,n);}
    static boolean noHebrew(String s){
        // אייקון האות א נשאר גם ב־EN/AR כמו
        // בשאר אריחי התעתיק; השאר חייב להיות נקי
        String t=s.replace("א ","");
        for(int i=0;i<t.length();i++){
            char c=t.charAt(i);
            if(c>='א'&&c<='ת')return false;
        }
        return true;
    }
    static String joined(String he,String lang){
        StringBuilder out=new StringBuilder();
        for(String part:he.split(" · ")){
            if(out.length()>0)out.append(" · ");
            out.append(I18n.tr(part,lang));
        }
        return out.toString();
    }
    static void clean(String he,String n){
        ok(!he.contains("תמונות")&&!he.contains("וידאו")
         &&!he.contains("רומנטי"),n+" kosher clean");
        ok(noHebrew(joined(he,"en")),n+" en no hebrew: "
         +joined(he,"en"));
        ok(noHebrew(joined(he,"ar")),n+" ar no hebrew: "
         +joined(he,"ar"));
    }

    static int run(){
        int before598=TestMain.passed;
        // כותרות תת־דיאלוגים נקיות אחת לכשר ולרגיל
        eq(I18n.songVocabDialogTitle(15,false),
         "א מילון השיר (15) · הקשה שומרת למילים שלי",
         "598ui vocab title");
        eq(I18n.songVocabDialogTitle(15,true),
         "א מילון השיר (15)"
         +" · באורח שמירת מילה לא נשמרת",
         "598ui vocab title guest");
        eq(I18n.songVocabDialogTitle(1,false),
         "א מילון השיר (1) · הקשה שומרת למילים שלי",
         "598ui vocab title one");
        eq(I18n.songVocabDialogTitle(-3,false),
         "א מילון השיר (0) · הקשה שומרת למילים שלי",
         "598ui vocab title clamped");
        eq(I18n.wordsCheckDialogTitle(3,false),
         "✎ מילים לבדיקה (3) · הקש לתיקון",
         "598ui check title");
        eq(I18n.wordsCheckDialogTitle(3,true),
         "✎ מילים לבדיקה (3) · באורח תיקון לא נשמר",
         "598ui check title guest");
        eq(I18n.wordsCheckDialogTitle(0,true),
         "✎ מילים לבדיקה (0) · באורח תיקון לא נשמר",
         "598ui check title zero guest");
        clean(I18n.songVocabDialogTitle(15,false),
         "598ui vocab title clean");
        clean(I18n.songVocabDialogTitle(15,true),
         "598ui vocab title guest clean");
        clean(I18n.wordsCheckDialogTitle(3,false),
         "598ui check title clean");
        clean(I18n.wordsCheckDialogTitle(3,true),
         "598ui check title guest clean");
        ok(noHebrew(I18n.tr(
         I18n.songVocabDialogTitle(15,true),"en")),
         "598ui vocab title whole en");
        ok(noHebrew(I18n.tr(
         I18n.songVocabDialogTitle(15,true),"ar")),
         "598ui vocab title whole ar");
        ok(noHebrew(I18n.tr(
         I18n.wordsCheckDialogTitle(3,true),"en")),
         "598ui check title whole en");
        ok(noHebrew(I18n.tr(
         I18n.wordsCheckDialogTitle(3,true),"ar")),
         "598ui check title whole ar");
        // אחוז עוצמה אמיתי, עיגול וחיתוך קצוות
        eq(I18n.soundVolumePercent(9,15),60,
         "598ui percent plain");
        eq(I18n.soundVolumePercent(8,15),53,
         "598ui percent down step");
        eq(I18n.soundVolumePercent(10,15),67,
         "598ui percent up step");
        eq(I18n.soundVolumePercent(0,15),0,
         "598ui percent zero");
        eq(I18n.soundVolumePercent(15,15),100,
         "598ui percent max");
        eq(I18n.soundVolumePercent(99,15),100,
         "598ui percent clamped high");
        eq(I18n.soundVolumePercent(-2,15),0,
         "598ui percent clamped low");
        eq(I18n.soundVolumePercent(9,0),0,
         "598ui percent no max");
        eq(I18n.soundVolumePart(9,15,false),
         "עוצמת מוזיקה 60% (צעד 9 מתוך 15)",
         "598ui volume part");
        eq(I18n.soundVolumePart(9,15,true),
         "הצליל מושתק","598ui volume part muted");
        eq(I18n.soundVolumePart(0,0,false),
         "לא ניתן לקרוא את עוצמת המכשיר",
         "598ui volume part unknown");
        eq(I18n.soundMetronomePart(90,false),
         "מטרונום כבוי, 90 פעימות לדקה",
         "598ui metronome off");
        eq(I18n.soundMetronomePart(120,true),
         "מטרונום פעיל, 120 פעימות לדקה",
         "598ui metronome on");
        // אריח חי אחד: עוצמה, מטרונום, פאנל
        eq(I18n.soundTileLabel(9,15,false,true,90,false),
         "♪ צליל ואקולייזר: עוצמה 60%"
         +" · מטרונום כבוי, 90 פעימות לדקה",
         "598ui tile plain");
        eq(I18n.soundTileLabel(9,15,true,false,90,true),
         "♪ צליל ואקולייזר: מושתק"
         +" · מטרונום פעיל, 90 פעימות לדקה"
         +" · אין פאנל אקולייזר במכשיר",
         "598ui tile muted no panel");
        eq(I18n.soundTileLabel(0,0,false,true,90,false),
         "♪ צליל ואקולייזר:"
         +" לא ניתן לקרוא את עוצמת המכשיר"
         +" · מטרונום כבוי, 90 פעימות לדקה",
         "598ui tile unknown volume");
        eq(I18n.soundTileDisplay(9,15,false),
         "♪ צליל: 60%","598ui display plain");
        eq(I18n.soundTileDisplay(9,15,true),
         "♪ צליל: מושתק","598ui display muted");
        eq(I18n.soundTileDisplay(0,0,false),
         "♪ צליל: לא ידוע","598ui display unknown");
        // מצב כן בראש הדיאלוג
        eq(I18n.soundStateText(9,15,false,true,90,
            false,true,false),
         "עוצמת מוזיקה 60% (צעד 9 מתוך 15)"
         +" · פאנל אקולייזר של המכשיר זמין"
         +" · מטרונום כבוי, 90 פעימות לדקה"
         +" · השיר מתנגן עכשיו",
         "598ui state plain");
        eq(I18n.soundStateText(9,15,true,false,120,
            true,false,true),
         "הצליל מושתק"
         +" · במכשיר הזה אין פאנל אקולייזר"
         +" זמין לאפליקציה"
         +" · מטרונום פעיל, 120 פעימות לדקה"
         +" · השיר מושהה כרגע"
         +" · באורח צליל ואקולייזר עובדים,"
         +" טמפו מטרונום לא נשמר",
         "598ui state muted guest");
        // כותרות וכפתורים עם יעד אמיתי
        eq(I18n.soundOptionLabel(
            I18n.SOUND_VOL_DOWN,false),
         "הנמך עוצמה — צעד אחד במכשיר",
         "598ui label down");
        eq(I18n.soundOptionLabel(
            I18n.SOUND_VOL_UP,false),
         "הגבר עוצמה — צעד אחד במכשיר",
         "598ui label up");
        eq(I18n.soundOptionLabel(
            I18n.SOUND_MUTE,false),
         "השתק — בלי לעצור את השיר",
         "598ui label mute");
        eq(I18n.soundOptionLabel(
            I18n.SOUND_MUTE,true),
         "החזר צליל — ביטול ההשתקה",
         "598ui label unmute");
        eq(I18n.soundOptionLabel(
            I18n.SOUND_EQUALIZER,false),
         "אקולייזר — פאנל הצליל של המכשיר",
         "598ui label equalizer");
        eq(I18n.soundOptionLabel(
            I18n.SOUND_METRONOME,false),
         "מטרונום — טמפו לתרגול",
         "598ui label metronome");
        eq(I18n.soundButtonLabel(
            I18n.SOUND_VOL_DOWN,9,15,false,90,false),
         "🔉 הנמך עוצמה (ל־53%)",
         "598ui button down");
        eq(I18n.soundButtonLabel(
            I18n.SOUND_VOL_UP,9,15,false,90,false),
         "🔊 הגבר עוצמה (ל־67%)",
         "598ui button up");
        eq(I18n.soundButtonLabel(
            I18n.SOUND_VOL_DOWN,0,15,false,90,false),
         "🔉 הנמך עוצמה (ל־0%)",
         "598ui button down edge");
        eq(I18n.soundButtonLabel(
            I18n.SOUND_VOL_UP,15,15,false,90,false),
         "🔊 הגבר עוצמה (ל־100%)",
         "598ui button up edge");
        eq(I18n.soundButtonLabel(
            I18n.SOUND_MUTE,9,15,false,90,false),
         "🔇 השתק","598ui button mute");
        eq(I18n.soundButtonLabel(
            I18n.SOUND_MUTE,9,15,true,90,false),
         "🔊 החזר צליל","598ui button unmute");
        eq(I18n.soundButtonLabel(
            I18n.SOUND_EQUALIZER,9,15,false,90,false),
         "אקולייזר","598ui button equalizer");
        eq(I18n.soundButtonLabel(
            I18n.SOUND_METRONOME,9,15,false,90,false),
         "♩ מטרונום 90","598ui button metronome");
        eq(I18n.soundButtonLabel(
            I18n.SOUND_METRONOME,9,15,false,120,true),
         "♩ מטרונום 120 ✓",
         "598ui button metronome on");
        // סיבה כנה לפני הקשה
        eq(I18n.soundOptionUnavailable(
            I18n.SOUND_VOL_DOWN,9,15,false,true),
         "","598ui down available");
        eq(I18n.soundOptionUnavailable(
            I18n.SOUND_VOL_DOWN,0,15,false,true),
         "העוצמה כבר ב־0%","598ui down edge");
        eq(I18n.soundOptionUnavailable(
            I18n.SOUND_VOL_UP,15,15,false,true),
         "העוצמה כבר במקסימום","598ui up edge");
        eq(I18n.soundOptionUnavailable(
            I18n.SOUND_VOL_UP,9,15,true,true),
         "הצליל מושתק, החזר צליל קודם",
         "598ui up muted");
        eq(I18n.soundOptionUnavailable(
            I18n.SOUND_VOL_DOWN,9,15,true,true),
         "הצליל מושתק, החזר צליל קודם",
         "598ui down muted");
        eq(I18n.soundOptionUnavailable(
            I18n.SOUND_MUTE,0,15,false,true),
         "העוצמה כבר ב־0%, אין מה להשתיק",
         "598ui mute zero");
        eq(I18n.soundOptionUnavailable(
            I18n.SOUND_MUTE,9,15,true,true),
         "","598ui unmute available");
        eq(I18n.soundOptionUnavailable(
            I18n.SOUND_EQUALIZER,9,15,false,false),
         "במכשיר הזה אין פאנל אקולייזר"
         +" זמין לאפליקציה",
         "598ui equalizer no panel");
        eq(I18n.soundOptionUnavailable(
            I18n.SOUND_EQUALIZER,9,15,false,true),
         "","598ui equalizer available");
        eq(I18n.soundOptionUnavailable(
            I18n.SOUND_METRONOME,0,0,true,false),
         "","598ui metronome always");
        eq(I18n.soundOptionUnavailable(
            I18n.SOUND_VOL_UP,0,0,false,true),
         "לא ניתן לקרוא את עוצמת המכשיר",
         "598ui up unknown volume");
        // יעד כן לפני הקשה לכל דרך
        eq(I18n.soundOptionTarget(
            I18n.SOUND_VOL_DOWN,9,15,false,true,
            90,false,false),
         "עוצמת המוזיקה במכשיר תרד ל־53%"
         +" · השיר ממשיך להתנגן"
         +" · הדיאלוג נשאר פתוח",
         "598ui target down");
        eq(I18n.soundOptionTarget(
            I18n.SOUND_VOL_UP,9,15,false,true,
            90,false,false),
         "עוצמת המוזיקה במכשיר תעלה ל־67%"
         +" · השיר ממשיך להתנגן"
         +" · הדיאלוג נשאר פתוח",
         "598ui target up");
        eq(I18n.soundOptionTarget(
            I18n.SOUND_MUTE,9,15,false,true,
            90,false,false),
         "המוזיקה תושתק במכשיר"
         +" · השיר ממשיך להתנגן בלי צליל"
         +" · אפשר להחזיר צליל כאן מיד"
         +" · הדיאלוג נשאר פתוח",
         "598ui target mute");
        eq(I18n.soundOptionTarget(
            I18n.SOUND_MUTE,9,15,true,true,
            90,false,false),
         "הצליל יחזור לעוצמה שלפני ההשתקה"
         +" · הדיאלוג נשאר פתוח",
         "598ui target unmute");
        eq(I18n.soundOptionTarget(
            I18n.SOUND_EQUALIZER,9,15,false,true,
            90,false,false),
         "ייפתח פאנל האקולייזר של המכשיר"
         +" מעל האפליקציה"
         +" · השינויים שם הם של המכשיר, לא של השיר"
         +" · בחזרה הדיאלוג והתפריט נשארים כאן",
         "598ui target equalizer");
        eq(I18n.soundOptionTarget(
            I18n.SOUND_METRONOME,9,15,false,true,
            90,false,false),
         "ייפתח דיאלוג מטרונום מעל הדיאלוג הזה"
         +" · מטרונום כבוי, 90 פעימות לדקה"
         +" · הדיאלוג נשאר מתחתיו",
         "598ui target metronome");
        eq(I18n.soundOptionTarget(
            I18n.SOUND_METRONOME,9,15,false,true,
            120,true,true),
         "ייפתח דיאלוג מטרונום מעל הדיאלוג הזה"
         +" · מטרונום פעיל, 120 פעימות לדקה"
         +" · באורח הפעלה עובדת, טמפו לא נשמר",
         "598ui target metronome guest");
        eq(I18n.soundOptionTarget(
            I18n.SOUND_EQUALIZER,9,15,false,false,
            90,false,false),
         "במכשיר הזה אין פאנל אקולייזר"
         +" זמין לאפליקציה"
         +" · אפשר לבחור דרך אחרת",
         "598ui target unavailable equalizer");
        eq(I18n.soundOptionTarget(
            I18n.SOUND_VOL_DOWN,0,15,false,true,
            90,false,false),
         "העוצמה כבר ב־0%"
         +" · אפשר לבחור דרך אחרת",
         "598ui target unavailable down");
        // EN/AR מלא וכשר נקי בכל משטח
        String[] surfaces={
         I18n.soundTileLabel(9,15,false,true,90,false),
         I18n.soundTileLabel(9,15,true,false,90,true),
         I18n.soundTileLabel(0,0,false,false,90,false),
         I18n.soundTileDisplay(9,15,false),
         I18n.soundTileDisplay(9,15,true),
         I18n.soundTileDisplay(0,0,false),
         I18n.soundStateText(9,15,false,true,90,
          false,true,false),
         I18n.soundStateText(9,15,true,false,120,
          true,false,true),
         I18n.soundStateText(0,0,false,false,90,
          false,false,true),
         I18n.soundVolumePart(9,15,false),
         I18n.soundVolumePart(9,15,true),
         I18n.soundMetronomePart(90,true),
        };
        for(int i=0;i<surfaces.length;i++)
            clean(surfaces[i],"598ui surface "+i);
        int[] kinds={I18n.SOUND_VOL_DOWN,
         I18n.SOUND_VOL_UP,I18n.SOUND_MUTE,
         I18n.SOUND_EQUALIZER,
         I18n.SOUND_METRONOME};
        for(int kind:kinds){
            clean(I18n.soundOptionLabel(kind,false),
             "598ui label clean "+kind);
            clean(I18n.soundOptionLabel(kind,true),
             "598ui label muted clean "+kind);
            clean(I18n.soundButtonLabel(kind,9,15,
             false,90,true),
             "598ui button clean "+kind);
            clean(I18n.soundButtonLabel(kind,9,15,
             true,90,false),
             "598ui button muted clean "+kind);
            clean(I18n.soundOptionTarget(kind,9,15,
             false,true,90,false,false),
             "598ui target clean "+kind);
            clean(I18n.soundOptionTarget(kind,9,15,
             true,true,120,true,true),
             "598ui target muted guest clean "+kind);
            clean(I18n.soundOptionTarget(kind,0,15,
             false,false,90,false,false),
             "598ui target empty clean "+kind);
            String why=I18n.soundOptionUnavailable(
             kind,0,15,false,false);
            if(!why.isEmpty())
                clean(why,"598ui why clean "+kind);
        }
        clean("♪ צליל ואקולייזר","598ui title");
        clean("דרכי הצליל","598ui ways head");
        clean("הצליל עכשיו","598ui preview head");
        // תווית אריח ומצב שלמים מתורגמים גם בלי פירוק
        ok(noHebrew(I18n.tr(
         I18n.soundTileLabel(9,15,true,false,90,true),
         "en")),"598ui tile whole en: "+I18n.tr(
         I18n.soundTileLabel(9,15,true,false,90,true),
         "en"));
        ok(noHebrew(I18n.tr(
         I18n.soundTileLabel(9,15,true,false,90,true),
         "ar")),"598ui tile whole ar: "+I18n.tr(
         I18n.soundTileLabel(9,15,true,false,90,true),
         "ar"));
        ok(noHebrew(I18n.tr(
         I18n.soundStateText(9,15,true,false,120,
          true,false,true),"en")),
         "598ui state whole en");
        ok(noHebrew(I18n.tr(
         I18n.soundStateText(9,15,true,false,120,
          true,false,true),"ar")),
         "598ui state whole ar");
        return TestMain.passed-before598;
    }
}
