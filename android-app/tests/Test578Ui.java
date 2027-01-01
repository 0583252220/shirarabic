package com.shirarabic.app;
import java.util.*;
// 57.8 UI tests split out like Test577:
// "מידע על השיר" היה מתורגם EN/AR בלי שום מסך.
final class Test578Ui {
    static void eq(Object g,Object w,String n){TestMain.eq(g,w,n);}
    static void ok(boolean c,String n){TestMain.ok(c,n);}

    static int run(){
        int before578=TestMain.passed;
        // שורות מלאות: סדר קריאה קבוע, שם מקורי
        // וזמר כפי שהם, מקור שורות, תור ואישי
        String personal578=I18n.songInfoPersonal(
         3,1,4,true,true,2,1,5);
        eq(personal578,"3 האזנות · 1 דילוגים · ★4"
         +" · ♥ במועדפים · ⬇ שמור באפליקציה"
         +" · ⚑ סימניות בשיר (2)"
         +" · ♥ שורות אהובות (1)"
         +" · ✎ הערות בשיר (5)","578ui personal full");
        eq(I18n.songInfoPersonal(0,0,0,false,false,0,0,0),
         "","578ui personal empty");
        eq(I18n.songInfoPersonal(-2,-1,9,false,false,-3,0,0),
         "★5","578ui personal clamp");
        eq(I18n.songInfoPersonal(0,0,-4,false,true,0,0,0),
         "⬇ שמור באפליקציה","578ui personal saved only");
        java.util.List<String[]> rows578=I18n.songInfoRows(
         "אינתה עומרי","انت عمري","אום כולתום","58:20",
         "גרסה ארוכה · 58:20 · הופעה חיה",42,
         "כתוביות",2,5,personal578);
        eq(rows578.size(),8,"578ui rows full size");
        eq(rows578.get(0)[0],"שם השיר","578ui row title label");
        eq(rows578.get(0)[1],"אינתה עומרי","578ui row title");
        eq(rows578.get(1)[0],"שם מקורי","578ui row orig label");
        eq(rows578.get(1)[1],"انت عمري","578ui row orig");
        eq(rows578.get(2)[0],"זמר","578ui row singer label");
        eq(rows578.get(2)[1],"אום כולתום","578ui row singer");
        eq(rows578.get(3)[1],"58:20","578ui row duration");
        eq(rows578.get(4)[0],"גרסה","578ui row version label");
        ok(rows578.get(4)[1].contains("הופעה חיה"),
         "578ui row live");
        eq(rows578.get(5)[1],"42 שורות · כתוביות",
         "578ui row lines source");
        eq(rows578.get(6)[1],"2/5","578ui row queue");
        eq(rows578.get(7)[0],"אצלך","578ui row personal label");
        eq(rows578.get(7)[1],personal578,"578ui row personal");
        // מינימלי כן: בלי שם מקורי כפול/זמר/גרסה/
        // תור/אישי, משך לא ידוע ועוד אין שורות
        java.util.List<String[]> min578=I18n.songInfoRows(
         "שיר","שיר","  ","",null,0,"",0,1,"");
        eq(min578.size(),3,"578ui rows min size");
        eq(min578.get(1)[1],"משך לא ידוע",
         "578ui duration unknown honest");
        eq(min578.get(2)[1],"עוד אין שורות",
         "578ui no lines honest");
        // שם רק מקורי, מקור בלי ספירה, תור מחוץ לטווח
        java.util.List<String[]> edge578=I18n.songInfoRows(
         null,"يا قلبي",null,null," ",-3,
         "מחפש מילים אמינות…",6,5,null);
        eq(edge578.size(),3,"578ui rows edge size");
        eq(edge578.get(0)[1],"يا قلبي","578ui orig as title");
        eq(edge578.get(2)[1],"מחפש מילים אמינות…",
         "578ui source only");
        java.util.List<String[]> saved578=I18n.songInfoRows(
         "שיר","","זמר","3:45","",12,
         "שורות שמורות באפליקציה",1,1,"");
        eq(saved578.get(3)[1],
         "12 שורות · שורות שמורות באפליקציה",
         "578ui saved lines");
        ok(saved578.size()==4,"578ui one queue omitted");
        // תרגומי תוויות/ערכים EN/AR, חלק־חלק כמו במסך
        String[] tr578={"ⓘ מידע על השיר","ⓘ מידע",
         "שם השיר","שם מקורי","זמר","משך","גרסה",
         "שורות ומקור","בתור","אצלך","עוד אין שורות",
         "שורות שמורות באפליקציה","♥ במועדפים",
         "⬇ שמור באפליקציה","עוד מאותו זמר",
         "משך לא ידוע","הופעה חיה"};
        for(String s578:tr578){
         ok(!I18n.tr(s578,"en").equals(s578),
          "578ui en "+s578);
         ok(!I18n.tr(s578,"ar").equals(s578),
          "578ui ar "+s578);
        }
        eq(I18n.tr("3 האזנות","en"),"3 plays",
         "578ui plays en");
        ok(!I18n.tr("3 האזנות","ar").contains("האזנות"),
         "578ui plays ar");
        eq(I18n.tr("1 דילוגים","en"),"1 skips",
         "578ui skips en");
        ok(!I18n.tr("⚑ סימניות בשיר (2)","en")
          .contains("סימניות"),"578ui bookmarks en");
        ok(!I18n.tr("♥ שורות אהובות (1)","ar")
          .contains("שורות"),"578ui fav lines ar");
        ok(!I18n.tr("✎ הערות בשיר (5)","en")
          .contains("הערות"),"578ui notes en");
        ok(!I18n.tr("42 שורות","en").contains("שורות"),
         "578ui lines en");
        // אריח בקבוצת שיר והגדרות, לא נשאר פתוח,
        // בלי מצב מדומה על האריח
        eq(Logic.playerMenuGroup("ⓘ מידע על השיר: 4:32"),5,
         "578ui tile group settings");
        ok(Logic.playerMenuStaysOpen("ⓘ מידע על השיר: 4:32"),
         "578ui tile closes menu");
        eq(Logic.menuTileState("ⓘ מידע על השיר: 4:32 · 42 שורות"),"",
         "578ui tile no fake state");
        // המסך באמת מחובר: אריח נגן + פריט שורת־שיר
        // + דיאלוג 48dp בלי תמונות, אורח בלי אישי
        try{
            String main578=new String(
             java.nio.file.Files.readAllBytes(
              java.nio.file.Paths.get(
               "src/com/shirarabic/app/MainActivity.java")),
              java.nio.charset.StandardCharsets.UTF_8);
            String[] uses578={
             "private void showSongInfo(Song song)",
             "labels.add(songInfoMenuLabel());",
             "actions.add(() -> showSongInfo(currentSong));",
             "I18n.ROW_INFO};",
             "else showSongInfo(song);",
             "I18n.songInfoRows(",
             "I18n.songInfoPersonal(",
             "store.guestMode() ? \"\"",
             "I18n.songInfoOptionLabel(",
             "label.contains(\"מידע על השיר:\")",
             "I18n.songInfoTileDisplay("};
            for(String u578:uses578)
                ok(main578.contains(u578),"578ui use "+u578);
            int from578=main578.indexOf(
             "private void showSongInfo");
            int to578=main578.indexOf(
             "private static String ratingStars",from578);
            String body578=from578>=0&&to578>from578
             ?main578.substring(from578,to578):"";
            ok(!body578.isEmpty()
             &&body578.contains("dp(48)")
             &&body578.contains("setContentDescription")
             &&body578.contains("effectiveFontPercent()")
             &&!body578.contains("ImageView")
             &&!body578.contains("videoUnlocked")
             &&!body578.contains("רומנטי"),
             "578ui dialog 48dp clean no images");
        }catch(Exception e578){
            ok(false,"578ui read main "+e578);
        }
        return TestMain.passed-before578;
    }
}
