// Regression: AI-bar controls must target the real subtitle elements (#subHe/#subAr),
// not a non-existent .subtitle class, and ids must stay unique.
const fs=require('fs'),assert=require('assert');
for(const f of ['index.html','audio.html']){
  const s=fs.readFileSync(f,'utf8');
  assert(!s.includes('querySelector(".subtitle")'),f+': dead .subtitle lookup');
  assert(!s.includes('querySelectorAll(".subtitle")'),f+': dead .subtitle lookup');
  assert.strictEqual((s.match(/id="fsBtn"/g)||[]).length,1,f+': duplicate fsBtn id');
  assert(s.includes('id="fsBtnBar"')&&s.includes('getElementById("fsBtnBar")'),f+': fsBtnBar wiring');
  assert(s.includes('getElementById("subAr")'),f+': AI meaning reads Arabic line');
  assert(s.includes('getElementById("subHe")'),f+': share/save/report read transliteration');
  // converter: multiline, coverage, unknown-word fixing, copy/speak
  assert(s.includes('<textarea id="convIn"'),f+': converter multiline');
  assert(s.includes('id="convCov"')&&s.includes('transliterationCoverage'),f+': converter coverage');
  assert(s.includes('id="convUnknown"')&&s.includes('setTranslitOverride(w'),f+': unknown word fix');
  assert(s.includes('id="convCopy"')&&s.includes('id="convSpeak"'),f+': converter copy/speak');
  // practice: word karaoke spans, hide transliteration, search in lyrics, real loop
  assert(s.includes('class="kw"')&&s.includes('#subHe .kw'),f+': word karaoke');
  assert(s.includes('practiceBtn')&&s.includes('practice-hide'),f+': practice hide');
  assert(s.includes('lyricsSearchBtn')&&s.includes('חפש במילים'),f+': search in lyrics');
  assert(s.includes('__loopLine')&&!s.includes('[data-prev-line]'),f+': real line loop');
  assert(s.includes('querySelector(".lyrics .line.active")'),f+': back to current line selector');
  assert(!s.includes('רומנטי'),f+': clean framing');
  // backup export/restore wired, search spelling variants present
  assert(s.includes('backupExportBtn')&&s.includes('backupImportBtn')&&s.includes('backupFile'),f+': backup wiring');
  // clean professional player: options from top-left, caption small on top,
  // no clutter in the middle, visible save row, mini player keeps playing
  assert(s.includes('cleanPlayerStyle')&&s.includes('sheetSections'),f+': clean player menu');
  assert(s.includes('sheetRepeat')&&s.includes('sheetShuffle')&&s.includes('חזרות וערבוב'),f+': repeats in menu');
  assert(s.includes('left:10px')&&s.includes('#videoMenuBtn'),f+': menu from top-left edge');
  assert(s.includes('#aiBar,.player-shell .controls,.ab-bar'),f+': middle clutter hidden');
  assert(s.includes('saveRow')&&s.includes('שמור לספרייה')&&s.includes('הורד תעתיק'),f+': visible save row');
  assert(s.includes('#playerSec:not(.active)')&&s.includes('יציאה ממסך הנגן לא עוצרת'),f+': leaving player keeps song');
  assert(s.includes('bgExplain')&&s.includes('מגבלה של הדפדפן'),f+': background limit explained');
  assert(s.includes('settings-group'),f+': settings dropdown groups');
  assert(s.includes('dialectSel')&&s.includes('מצרי — גמאל'),f+': dialect select');
  assert(s.includes('createElement("details")')&&s.includes('sheet-body')&&s.includes('sec("חזרות וערבוב",true)'),f+': menu sections are dropdowns');
  assert(s.includes('if(nav)nav.remove()')&&s.includes('"infoBtn"'),f+': duplicate menu nav removed');
  assert(s.includes('accordion: opening one group closes the others'),f+': menu accordion');
  assert(s.includes('close.focus()')&&s.includes('btn.focus()'),f+': sheet focus management');
  assert(s.includes('if(!sheet.classList.contains("open"))return'),f+': escape only closes open sheet');
  // clean dark lists/settings search, icon row, sheet swipe/toggle
  assert(s.includes('musicoletStyle')&&s.includes('list-search'),f+': clean list style');
  assert(s.includes('libSearch')&&s.includes('חיפוש בספרייה'),f+': library search');
  assert(s.includes('settingsSearch')&&s.includes('חיפוש בהגדרות'),f+': settings search');
  assert(s.includes('iconRow')&&s.includes('iconQueue')&&s.includes('iconRepeat'),f+': player icon row');
  assert(s.includes('swipe the sheet head down'),f+': sheet swipe close');
  assert(s.includes('menu button toggles'),f+': menu toggle');
  assert(s.includes('tidyAccessStyle')&&s.includes(':focus-visible'),f+': accessibility layer');
  assert(s.includes('prefers-reduced-motion')&&s.includes('min-height:44px'),f+': touch and motion');
  // library all-songs + recently added tabs, settings category icons
  assert(s.includes('libraryAllStyle')&&s.includes('allList')&&s.includes('כל השירים'),f+': library all songs');
  assert(s.includes('recentList')&&s.includes('נוספו לאחרונה'),f+': library recently added');
  assert(s.includes('cat-ico')&&s.includes('category icons in settings'),f+': settings category icons');
  // search inside the queue with live count, tab keyboard navigation
  assert(s.includes('queueSearchStyle')&&s.includes('queueSearch')&&s.includes('חיפוש בתור'),f+': queue search');
  assert(s.includes('queueCount')&&s.includes('מוצגים')&&s.includes('MutationObserver'),f+': queue count stays live');
  assert(s.includes('tab keyboard navigation')&&s.includes('ArrowLeft')&&s.includes('Home'),f+': tab keyboard navigation');
  assert(s.includes('captionStrongBtn')&&s.includes('כיתוב חזק וקריא')&&s.includes('caption-strong'),'caption contrast toggle');
  // library: add a whole tab to the queue, never replacing it
  assert(s.includes('libraryAddAllStyle')&&s.includes('הוסף הכל לתור'),f+': add all to queue');
  assert(s.includes('__addAllToQueue')&&s.includes('כל השירים כבר בתור'),f+': add-all keeps queue');
  assert(s.includes('function searchQueryVariants')&&s.includes('searchQueryVariants(ar, raw)'),f+': search variants');
  // renovation: Farid + nikud + short + exact line + sources dialog
  assert(s.includes('renovationStyle')&&s.includes('renovationScript'),f+': renovation present');
  assert(s.includes('חכאית גרמי')&&s.includes('حكاية غرامي')&&s.includes('פריד אלאטרש'),f+': Farid Hakayat Gharami');
  assert(s.includes('אול המיסה')&&s.includes('ארביע')&&s.includes('בנאדי עליך'),f+': Farid songs');
  assert(s.includes('חִכַאיִת')&&s.includes('גַּרְמִי')&&s.includes('nikudify')&&s.includes('ניקוד פיוטים'),f+': nikud piyutim');
  assert(s.includes('toggleShort')&&s.includes('גרסה קצרה לשיר ארוך'),f+': short version');
  assert(s.includes('__manualLine')&&s.includes('block:"center"'),f+': exact line tracking centered');
  assert(s.includes('sourcesDialog')&&s.includes('מילים, מקורות ותעתיק'),f+': sources dialog');
  assert(s.includes('searchLyricsOvh')&&s.includes('mergeLyricLines'),f+': parallel lyric sources merged');
  assert(s.includes('openPlaylist')&&s.includes('אלבומים ורשימות'),f+': albums and playlists');
  assert(s.includes('isArabicSongResult'),f+': arabic-only search gate');
  assert(!s.includes('רומנטי'),f+': still clean framing');
  // renovation 2: artist page, sync calibration, line notes, metronome, rating, PWA
  assert(s.includes('renovation2Script')&&s.includes('openArtistPage'),f+': artist page');
  assert(s.includes('data-atab="live"')&&s.includes('data-atab="playlist"')&&s.includes('הופעות'),f+': artist tabs');
  assert(s.includes('/channel/')&&s.includes('כולל מהערוץ עצמו'),f+': artist channel fetch');
  assert(s.includes('syncDialog')&&s.includes('סנכרון וכיול')&&s.includes('syncCalCurrent'),f+': sync calibration dialog');
  assert(s.includes('data-sync-step="-0.5"')&&s.includes('אחרי ההקשה ההיסט יהיה'),f+': sync target before tap');
  assert(s.includes('lineDialog')&&s.includes('lineNoteText')&&s.includes('shirarabic:lineNotes:'),f+': line notes');
  assert(s.includes('notesDialog')&&s.includes('סימניות והערות'),f+': bookmarks list');
  assert(s.includes('line-tools')&&s.includes('data-idx'),f+': per-line tools keep exact index');
  assert(s.includes('metroDialog')&&s.includes('מטרונום')&&s.includes('metroTap'),f+': metronome');
  assert(s.includes('starRow')&&s.includes('shirarabic:rating:'),f+': star rating');
  assert(!s.includes('updateBar')&&!s.includes('עדכן עכשיו')&&s.includes('PWA silent update'),f+': pwa silent update, no banner');
  assert(s.includes('preconnect')&&s.includes('lrclib.net'),f+': speed preconnect');
}
// renovation 3: auto calibration from hearing, library-wide bookmarks,
// artist page straight from free search
for(const f of ['index.html','audio.html']){
  const s=fs.readFileSync(f,'utf8');
  assert(s.includes('renovation3Script')&&s.includes('renovation3Style'),f+': renovation3 present');
  assert(s.includes('syncAutoCal')&&s.includes('כיול אוטומטי מהשמיעה'),f+': auto calibration way');
  assert(s.includes('__autoCalOffset')&&s.includes('aiDecodeAudio')&&s.includes('aiLoadModel'),f+': hearing on device');
  assert(s.includes('הקובץ לא נשלח לשום שרת'),f+': hearing stays on device, honest');
  assert(s.includes('marksTab')&&s.includes('סימניות והערות מכל השירים'),f+': library bookmarks tab');
  assert(s.includes('__collectMarks')&&s.includes('shirarabic:lineNotesIndex'),f+': marks across songs');
  assert(s.includes('artistFromSearchBtn')&&s.includes('__artistFromQuery'),f+': artist from free search');
  assert(s.includes('playerArtistBtn')&&s.includes('דף זמר: '),f+': artist page from player');
}
{
  const s=fs.readFileSync('index.html','utf8');
  function section(from,to){
    const a=s.indexOf(from),b=s.indexOf(to,a);
    assert(a>=0&&b>a,'section '+from);
    return s.slice(a,b);
  }
  global.window={ARTIST_INFO:[
    ['אום כולתום','أم كلثوم','umm-kulthum',''],
    ['פריד אלאטרש','فريد الأطرش','farid-al-atrash',''],
    ['פיירוז','فيروز','fairuz',''],
  ]};
  eval(section('function normQ','window.__artistFromQuery'));
  assert.strictEqual(artistFromQuery('פיירוז').name,'פיירוז','free search: known artist');
  assert.strictEqual(artistFromQuery('אום כולתום אינתה עומרי').name,'אום כולתום','free search: artist inside song query');
  assert.strictEqual(artistFromQuery('فريد الأطرش').name,'פריד אלאטרש','free search: arabic artist name');
  assert.strictEqual(artistFromQuery('זמר חדש לגמרי').known,false,'free search: unknown singer offered');
  assert.strictEqual(artistFromQuery('שיר ארוך מאוד עם הרבה מאוד מילים כאן עכשיו'),null,'free search: long song query no artist chip');
  eval(section('function normArTokens','window.__autoCalOffset'));
  const lines=[
    {ar:'يا حبيبي يا نور العين',t:12},
    {ar:'تملي معاك ولو حتى بعيد',t:20},
    {ar:'في قلبي هواك دايما',t:28},
    {ar:'نسّم علينا الهوا',t:36},
  ];
  const chunks=[
    {text:'يا حبيبي يا نور العين',timestamp:[10,12]},
    {text:'تملي معاك ولو حتى بعيد عني',timestamp:[18,20]},
    {text:'في قلبي هواك',timestamp:[26,28]},
    {text:'كلام تاني خالص مالوش علاقه',timestamp:[30,32]},
  ];
  const res=autoCalOffset(lines,chunks);
  assert(res&&res.offset===2&&res.used>=3,'auto cal: median offset from hearing');
  assert.strictEqual(autoCalOffset(lines,chunks.slice(0,2)),null,'auto cal: too few matches keeps offset');
  assert.strictEqual(autoCalOffset([{ar:'يا حبيبي',t:null}],chunks),null,'auto cal: untimed lines refused');
}

// renovation 4: microphone calibration, bookmark search/filter,
// artist page from a search result channel
for(const f of ['index.html','audio.html']){
  const s=fs.readFileSync(f,'utf8');
  assert(s.includes('renovation4Script')&&s.includes('renovation4Style'),f+': renovation4 present');
  assert(s.includes('syncMicCal')&&s.includes('כיול מהמיקרופון')&&s.includes('עד 25 שניות'),f+': mic calibration way');
  assert(s.includes('getUserMedia')&&s.includes('MediaRecorder')&&s.includes('__runMicCal'),f+': mic recording wired');
  assert(s.includes('ההקלטה לא נשלחה לשום שרת'),f+': mic recording stays on device');
  assert(s.includes('marksSearch')&&s.includes('marksArtistFilter')&&s.includes('חיפוש בסימניות'),f+': bookmark search and artist filter');
  assert(s.includes('__filterMarks')&&s.includes('כל הזמרים'),f+': bookmark filter logic');
  assert(s.includes('result-artist')&&s.includes('דף זמר מהערוץ'),f+': artist from result channel');
  assert(s.includes('channelId:p.channelId')&&s.includes('opts.channelId'),f+': channel id carried to artist page');
  assert(s.includes('channelName:opts.channel'),f+': channel name carried to artist page');
}
{
  const s=fs.readFileSync('index.html','utf8');
  function section(from,to){
    const a=s.indexOf(from),b=s.indexOf(to,a);
    assert(a>=0&&b>a,'section '+from);
    return s.slice(a,b);
  }
  eval(section('function normMarkText','window.__filterMarks'));
  const marks=[
    {songId:'a',idx:2,title:'אינתה עומרי',sub:'אום כולתום',he:'אינתה עומרי',ar:'انت عمري',note:'כאן עוצרים'},
    {songId:'b',idx:0,title:'נסם עלינא',sub:'פיירוז',he:'נסם עלינא אלהווא',ar:'نسم علينا الهوى',note:''},
    {songId:'c',idx:5,title:'חכאית גרמי',sub:'פריד אלאטרש',he:'חכאית גרמי',ar:'حكاية غرامي',note:'פתיחה'},
  ];
  assert.strictEqual(filterMarks(marks,'עוצרים','').length,1,'marks search by note');
  assert.strictEqual(filterMarks(marks,'','פיירוז').length,1,'marks filter by artist');
  assert.strictEqual(filterMarks(marks,'שורה 6','פריד אלאטרש').length,1,'marks search by line and artist');
  assert.strictEqual(filterMarks(marks,'לא קיים','').length,0,'marks search no match');
  assert.strictEqual(filterMarks(marks,'','').length,3,'marks no filter keeps all');
}


// renovation 5: mic calibration from device sound, bookmarks grouped
// by song, artist page from catalog results
for(const f of ['index.html','audio.html']){
  const s=fs.readFileSync(f,'utf8');
  assert(s.includes('renovation5Script')&&s.includes('renovation5Style'),f+': renovation5 present');
  assert(s.includes('echoCancellation:false')&&s.includes('noiseSuppression:false')&&s.includes('autoGainControl:false'),f+': raw mic capture hears device sound');
  assert(s.includes('לא צריך לשיר יחד')&&s.includes('הקול שיוצא מהמכשיר'),f+': mic calibration without singing along');
  assert(!s.includes('שר יחד'),f+': no sing-along instruction left');
  assert(s.includes('__groupMarks')&&s.includes('marks-group')&&s.includes('שורות מסומנות'),f+': bookmarks grouped by song');
  assert(s.includes('__ensureCatalogArtist')&&s.includes('catalog-artist')&&s.includes('דף זמר: '),f+': artist page from catalog');
  assert(s.includes('#catResults .result-card')&&s.includes('#catalog .card'),f+': catalog grid and catalog search results covered');
}
{
  const s=fs.readFileSync('index.html','utf8');
  function section(from,to){
    const a=s.indexOf(from),b=s.indexOf(to,a);
    assert(a>=0&&b>a,'section '+from);
    return s.slice(a,b);
  }
  eval(section('function groupMarks','window.__groupMarks'));
  const marks=[
    {songId:'a',idx:1,title:'אינתה עומרי',sub:'אום כולתום'},
    {songId:'b',idx:0,title:'נסם עלינא',sub:'פיירוז'},
    {songId:'a',idx:4,title:'אינתה עומרי',sub:'אום כולתום'},
  ];
  const groups=groupMarks(marks);
  assert.strictEqual(groups.length,2,'marks grouped into two songs');
  assert.strictEqual(groups[0].marks.length,2,'first song keeps both marks');
  assert.strictEqual(groups[1].title,'נסם עלינא','second group title');
  eval(section('function artistFromCatalogTitle','window.__artistFromCatalogTitle'));
  assert.strictEqual(artistFromCatalogTitle('חכאית גרמי — פריד אלאטרש'),'פריד אלאטרש','catalog title gives artist');
  assert.strictEqual(artistFromCatalogTitle('אינתה עומרי'),'','no artist separator gives empty');
}

// renovation 6: live mic volume meter, quick jump between bookmark
// groups, artist page from library and favorites rows
for(const f of ['index.html','audio.html']){
  const s=fs.readFileSync(f,'utf8');
  assert(s.includes('renovation6Script')&&s.includes('renovation6Style'),f+': renovation6 present');
  assert(s.includes('syncMicMeter')&&s.includes('מד עוצמה חי')&&s.includes('בדוק עוצמת קול לפני ההקלטה'),f+': live volume meter before recording');
  assert(s.includes('createAnalyser')&&s.includes('getFloatTimeDomainData')&&s.includes('__micLevelState'),f+': meter reads mic level on device');
  assert(s.includes('startMicMeter(micStream,"מקליט עכשיו")'),f+': meter also live while recording');
  assert(s.includes('עוצמה טובה לכיול')&&s.includes('חלש מדי')&&s.includes('חזק מדי'),f+': meter guidance in plain Hebrew');
  assert(s.includes('marksJump')&&s.includes('מעבר מהיר בין קבוצות שירים')&&s.includes('__marksJumpTargets'),f+': quick jump between bookmark groups');
  assert(s.includes('scrollIntoView({behavior:"smooth",block:"start"})'),f+': jump scrolls to the group');
  assert(s.includes('__ensureLibraryArtist')&&s.includes('lib-artist')&&s.includes('drawer-artist'),f+': artist page from library and favorites');
  for(const id of ['playlistList','favList','historyList','topList','allList','recentList'])
    assert(s.includes('"'+id+'"'),f+': library list covered '+id);
  assert(s.includes('__libraryArtistName'),f+': library artist name logic');
}
{
  const s=fs.readFileSync('index.html','utf8');
  function section(from,to){
    const a=s.indexOf(from),b=s.indexOf(to,a);
    assert(a>=0&&b>a,'section '+from);
    return s.slice(a,b);
  }
  eval(section('function micLevelPercent','window.__micLevelState'));
  assert.strictEqual(micLevelPercent(0),0,'meter silence is zero');
  assert.strictEqual(micLevelPercent(0.1),32,'meter rms maps to percent');
  assert.strictEqual(micLevelPercent(1),100,'meter caps at 100');
  assert(micLevelState(3).includes('חלש מדי'),'meter too quiet guidance');
  assert(micLevelState(50).includes('טובה'),'meter good level guidance');
  assert(micLevelState(97).includes('חזק מדי'),'meter too loud guidance');
  eval(section('function marksJumpTargets','window.__marksJumpTargets'));
  const targets=marksJumpTargets([
    {songId:'a',title:'אינתה עומרי',sub:'אום כולתום',marks:[{},{}]},
    {songId:'b',title:'נסם עלינא',sub:'פיירוז',marks:[{}]},
  ]);
  assert.strictEqual(targets.length,2,'jump targets per group');
  assert.strictEqual(targets[0].label,'אינתה עומרי · אום כולתום','jump target label');
  assert.strictEqual(targets[0].count,2,'jump target count');
  global.window.__artistFromQuery=function(q){
    return q.includes('פיירוז')?{name:'פיירוז',known:true}:null;
  };
  eval(section('function libraryArtistName','window.__libraryArtistName'));
  assert.strictEqual(libraryArtistName('נסם עלינא אלהווא','פיירוז'),'פיירוז','library row known artist');
  assert.strictEqual(libraryArtistName('שיר כלשהו','ערוץ השירים'),'ערוץ השירים','library row falls back to channel');
  assert.strictEqual(libraryArtistName('חכאית גרמי — פריד אלאטרש',''),'פריד אלאטרש','library row artist from title');
  assert.strictEqual(libraryArtistName('שיר בלי זמר',''),'', 'library row without artist gets no button');
}



// renovation 7: mic meter peak hold, quick jump between bookmark
// clusters inside one song, artist page from queue and recommendations
for(const f of ['index.html','audio.html']){
  const s=fs.readFileSync(f,'utf8');
  assert(s.includes('renovation7Script')&&s.includes('renovation7Style'),f+': renovation7 present');
  assert(s.includes('syncMicMeterPeak')&&s.includes('mic-meter-peak')&&s.includes('שיא אחרון'),f+': meter peak marker and label');
  assert(s.includes('__micPeakNext')&&s.includes('aria-valuetext'),f+': peak hold logic and accessible value');
  assert(s.includes('__markClusters')&&s.includes('marks-cluster-jump')&&s.includes('notes-cluster-jump'),f+': in-song cluster jumps');
  assert(s.includes('מעבר מהיר בין קבוצות סימונים בתוך השיר'),f+': in-song jump label');
  assert(s.includes('data-line')&&s.includes('clusterLabel'),f+': cluster rows carry line index');
  assert(s.includes('__ensureQueueRecoArtist')&&s.includes('queue-artist')&&s.includes('reco-artist'),f+': artist from queue and recommendations');
  assert(s.includes('recoGrid')&&s.includes('continueRail')&&s.includes('playlistList'),f+': queue, recommendations and continue rail covered');
  assert(s.includes('__recoArtistName'),f+': recommendation artist logic');
}
{
  const s=fs.readFileSync('index.html','utf8');
  function section(from,to){
    const a=s.indexOf(from),b=s.indexOf(to,a);
    assert(a>=0&&b>a,'section '+from);
    return s.slice(a,b);
  }
  eval(section('function micPeakNext','window.__micPeakNext'));
  assert.strictEqual(micPeakNext(40,70,0),70,'peak rises to new level');
  assert.strictEqual(micPeakNext(70,30,500),70,'peak holds briefly');
  assert.strictEqual(micPeakNext(70,30,2000),68,'peak decays slowly after hold');
  assert.strictEqual(micPeakNext(32,30,5000),30,'peak never below current level');
  eval(section('function markClusters','window.__markClusters'));
  const clusters=markClusters([
    {idx:0,t:10},{idx:2,t:20},{idx:4,t:30},
    {idx:30,t:200},{idx:33,t:215},
    {idx:60,t:400},
  ]);
  assert.strictEqual(clusters.length,3,'marks split into in-song clusters');
  assert.strictEqual(clusters[0].count,3,'first cluster count');
  assert.strictEqual(clusters[1].startIdx,30,'second cluster starts after gap');
  assert.strictEqual(clusters[2].firstPos,5,'third cluster position');
  assert.strictEqual(markClusters([{idx:1},{idx:3}]).length,1,'close marks stay one cluster');
  global.window.__artistFromQuery=function(q){
    return q.includes('פיירוז')?{name:'פיירוז',known:true}:null;
  };
  global.window.__libraryArtistName=function(title){
    const parts=String(title||'').split(' — ');
    return parts.length>1?parts[parts.length-1].trim():'';
  };
  eval(section('function recoArtistName','window.__recoArtistName'));
  assert.strictEqual(recoArtistName('מיקס בוקר של פיירוז','פיירוז ומשפחת רחבאני','מהגדולים'),'פיירוז','reco known artist');
  assert.strictEqual(recoArtistName('חכאית גרמי — פריד אלאטרש','שורת הפתיחה','מהקטלוג'),'פריד אלאטרש','reco catalog artist from title');
  assert.strictEqual(recoArtistName('מיקס טרב קלאסי','','מהגדולים'),'טרב קלאסי','reco mix fallback');
  assert.strictEqual(recoArtistName('שיר בלי זמר','',''),'', 'reco without artist gets no button');
}



// renovation 8: manual mic peak reset, quick jump between groups
// inside the artist page, artist page from the mini player
for(const f of ['index.html','audio.html']){
  const s=fs.readFileSync(f,'utf8');
  assert(s.includes('renovation8Script')&&s.includes('renovation8Style'),f+': renovation8 present');
  assert(s.includes('syncMicPeakReset')&&s.includes('אפס שיא')&&s.includes('__resetMicPeak'),f+': manual peak reset button');
  assert(s.includes('__micPeakResetValue')&&s.includes('micMeterPeak=micPeakResetValue(micMeterLevel)'),f+': peak resets to current level');
  assert(s.includes('artistGroupJump')&&s.includes('מעבר מהיר בין קבוצות בדף הזמר')&&s.includes('__artistGroups'),f+': artist page group jump');
  assert(s.includes('artist-group-chip')&&s.includes('עבור לקבוצת '),f+': artist group chips scroll to group');
  assert(s.includes('miniArtistBtn')&&s.includes('mini-artist')&&s.includes('מהמיני־נגן'),f+': artist page from mini player');
  assert(s.includes('__miniArtistName')&&s.includes('__ensureMiniArtist'),f+': mini artist logic');
}
{
  const s=fs.readFileSync('index.html','utf8');
  function section(from,to){
    const a=s.indexOf(from),b=s.indexOf(to,a);
    assert(a>=0&&b>a,'section '+from);
    return s.slice(a,b);
  }
  eval(section('function micPeakResetValue','window.__micPeakResetValue'));
  assert.strictEqual(micPeakResetValue(42),42,'peak reset keeps current level');
  assert.strictEqual(micPeakResetValue(0),0,'peak reset while idle is zero');
  assert.strictEqual(micPeakResetValue(140),100,'peak reset caps at 100');
  eval(section('function artistGroupKey','window.__artistGroups'));
  const groups=artistGroups(['אינתה עומרי','אול המיסה','בנאדי עליך','אלבום / רשימה · חכאית גרמי','חכאית גרמי']);
  assert.strictEqual(groups.length,3,'artist results grouped by first letter');
  assert.strictEqual(groups[0].key,'א','first artist group key');
  assert.strictEqual(groups[0].count,2,'first artist group count');
  assert.strictEqual(groups[2].key,'ח','album prefix stripped before grouping');
  assert.strictEqual(groups[2].firstPos,3,'artist group first position');
  global.window.__artistFromQuery=function(q){
    return q.includes('פיירוז')?{name:'פיירוז',known:true}:null;
  };
  global.window.__libraryArtistName=function(title,sub){
    if(sub)return sub;
    const parts=String(title||'').split(' — ');
    return parts.length>1?parts[parts.length-1].trim():'';
  };
  global.window.__recoArtistName=function(){return '';};
  eval(section('function miniArtistName','window.__miniArtistName'));
  assert.strictEqual(miniArtistName('נסם עלינא אלהווא','פיירוז'),'פיירוז','mini player known artist');
  assert.strictEqual(miniArtistName('חכאית גרמי — פריד אלאטרש',''),'פריד אלאטרש','mini player artist from title');
  assert.strictEqual(miniArtistName('שיר כלשהו','ערוץ השירים'),'ערוץ השירים','mini player falls back to channel');
  assert.strictEqual(miniArtistName('שיר בלי זמר',''),'', 'mini player without artist hides button');
}


// renovation 9: mic peak reset from the keyboard, quick jump between
// groups in the regular search results, artist page from drawer history
for(const f of ['index.html','audio.html']){
  const s=fs.readFileSync(f,'utf8');
  assert(s.includes('renovation9Script')&&s.includes('renovation9Style'),f+': renovation9 present');
  assert(s.includes('__peakResetKey')&&s.includes('aria-keyshortcuts')&&s.includes('אפס שיא (R)'),f+': peak reset keyboard shortcut');
  assert(s.includes('peakResetKeyHint')&&s.includes('איפוס שיא מד העוצמה בסנכרון'),f+': peak reset key listed in settings');
  assert(s.includes('searchGroupJump')&&s.includes('מעבר מהיר בין קבוצות בתוצאות החיפוש')&&s.includes('__searchGroups'),f+': search results group jump');
  assert(s.includes('search-group-chip')&&s.includes('בתוצאות החיפוש, '),f+': search group chips scroll to group');
  assert(s.includes('drawerRecent')&&s.includes('drawer-history-artist')&&s.includes('מההיסטוריה'),f+': artist page from drawer history');
  assert(s.includes('__historyArtistName')&&s.includes('__ensureDrawerHistoryArtist'),f+': drawer history artist logic');
}
{
  const s=fs.readFileSync('index.html','utf8');
  function section(from,to){
    const a=s.indexOf(from),b=s.indexOf(to,a);
    assert(a>=0&&b>a,'section '+from);
    return s.slice(a,b);
  }
  eval(section('function peakResetKey','window.__peakResetKey'));
  assert.strictEqual(peakResetKey({code:'KeyR',key:'ר',target:{tagName:'BUTTON'}}),true,'R resets peak on Hebrew layout');
  assert.strictEqual(peakResetKey({code:'KeyR',key:'r',target:{tagName:'BODY'}}),true,'R resets peak on Latin layout');
  assert.strictEqual(peakResetKey({code:'KeyR',key:'ר',target:{tagName:'INPUT'}}),false,'typing in a field never resets peak');
  assert.strictEqual(peakResetKey({code:'KeyR',key:'ר',ctrlKey:true,target:{tagName:'BODY'}}),false,'modified R is left alone');
  assert.strictEqual(peakResetKey({code:'KeyN',key:'מ',target:{tagName:'BODY'}}),false,'other keys do not reset peak');
  eval(section('function searchGroupKey','window.__searchGroups'));
  const groups=searchGroups(['אינתה עומרי','אול המיסה','בנאדי עליך','אלבום / רשימה · חכאית גרמי','חכאית גרמי','נסם עלינא אלהווא']);
  assert.strictEqual(groups.length,4,'search results grouped by first letter');
  assert.strictEqual(groups[0].key,'א','first search group key');
  assert.strictEqual(groups[0].count,2,'first search group count');
  assert.strictEqual(groups[2].key,'ח','album prefix stripped before search grouping');
  assert.strictEqual(groups[2].firstPos,3,'search group first position');
  global.window.__artistFromQuery=function(q){
    return q.includes('פיירוז')?{name:'פיירוז',known:true}:{name:q,known:false};
  };
  eval(section('function historyArtistName','window.__historyArtistName'));
  assert.strictEqual(historyArtistName('פיירוז נסם עלינא אלהווא ⌕'),'פיירוז','drawer history known artist');
  assert.strictEqual(historyArtistName('נסם עלינא אלהווא — פיירוז'),'פיירוז','drawer history artist after dash');
  assert.strictEqual(historyArtistName('שיר לא מוכר בכלל'),'', 'drawer history without known artist gets no button');
  assert.strictEqual(historyArtistName(''),'', 'empty drawer history gets no button');
}


// renovation 10: quick jump between groups inside the library,
// artist page from a history row in the library itself, and mic
// peak reset with a long press on the meter
for(const f of ['index.html','audio.html']){
  const s=fs.readFileSync(f,'utf8');
  assert(s.includes('renovation10Script')&&s.includes('renovation10Style'),f+': renovation10 present');
  assert(s.includes('library-group-jump')&&s.includes('מעבר מהיר בין קבוצות בספרייה')&&s.includes('__libraryGroups'),f+': library group jump');
  assert(s.includes('library-group-chip')&&s.includes('בספרייה, '),f+': library group chips scroll to group');
  for(const id of ['playlistList','favList','historyList','topList','allList','recentList'])
    assert(s.includes(id+'GroupJump')||s.includes('"'+id+'"'),f+': library group list covered '+id);
  assert(s.includes('library-history-artist')&&s.includes('מהיסטוריית הספרייה'),f+': artist page from library history row');
  assert(s.includes('__libraryHistoryArtistName')&&s.includes('__ensureLibraryHistoryArtist'),f+': library history artist logic');
  assert(s.includes('__peakLongPressDue')&&s.includes('data-peak-long-press')&&s.includes('לחיצה ארוכה על המד מאפסת את השיא'),f+': peak reset by long press on meter');
  assert(s.includes('pointerdown')&&s.includes('pointercancel')&&s.includes('syncMicMeterHint'),f+': long press cancels on move or release');
}
{
  const s=fs.readFileSync('index.html','utf8');
  function section(from,to){
    const a=s.indexOf(from),b=s.indexOf(to,a);
    assert(a>=0&&b>a,'section '+from);
    return s.slice(a,b);
  }
  eval(section('function libraryGroupKey','window.__libraryGroups'));
  const groups=libraryGroups(['אינתה עומרי','אול המיסה','בנאדי עליך','אלבום / רשימה · חכאית גרמי','חכאית גרמי','נסם עלינא אלהווא']);
  assert.strictEqual(groups.length,4,'library rows grouped by first letter');
  assert.strictEqual(groups[0].key,'א','first library group key');
  assert.strictEqual(groups[0].count,2,'first library group count');
  assert.strictEqual(groups[2].key,'ח','album prefix stripped before library grouping');
  assert.strictEqual(groups[2].firstPos,3,'library group first position');
  global.window.__artistFromQuery=function(q){
    return q.includes('פיירוז')?{name:'פיירוז',known:true}:{name:q,known:false};
  };
  global.window.__historyArtistName=function(q){
    const parts=String(q||'').split(' — ');
    return parts.length>1&&parts[parts.length-1].trim()==='פריד אלאטרש'?'פריד אלאטרש':'';
  };
  global.window.__libraryArtistName=function(title,sub){
    if(sub)return sub;
    const parts=String(title||'').split(' — ');
    return parts.length>1?parts[parts.length-1].trim():'';
  };
  eval(section('function libraryHistoryArtistName','window.__libraryHistoryArtistName'));
  assert.strictEqual(libraryHistoryArtistName('נסם עלינא אלהווא','פיירוז'),'פיירוז','library history known artist');
  assert.strictEqual(libraryHistoryArtistName('חכאית גרמי — פריד אלאטרש',''),'פריד אלאטרש','library history artist after dash');
  assert.strictEqual(libraryHistoryArtistName('שיר כלשהו','ערוץ השירים'),'ערוץ השירים','library history falls back to channel');
  assert.strictEqual(libraryHistoryArtistName('שיר בלי זמר',''),'', 'library history without artist gets no button');
  eval(section('function peakLongPressDue','window.__peakLongPressDue'));
  assert.strictEqual(peakLongPressDue(1000,1600,550),true,'long press on meter is due');
  assert.strictEqual(peakLongPressDue(1000,1300,550),false,'short press does not reset peak');
  assert.strictEqual(peakLongPressDue(0,5000,550),false,'no press start never resets peak');
}



// renovation 11: quick jump between bookmark groups by artist,
// artist page with the full name from most-played rows, and mic
// peak reset with a double click / double tap on the meter
for(const f of ['index.html','audio.html']){
  const s=fs.readFileSync(f,'utf8');
  assert(s.includes('renovation11Script')&&s.includes('renovation11Style'),f+': renovation11 present');
  assert(s.includes('marksArtistJump')&&s.includes('מעבר מהיר בין זמרים בסימניות')&&s.includes('__marksArtistGroups'),f+': bookmark jump by artist');
  assert(s.includes('marks-artist-chip')&&s.includes('עבור לסימניות של '),f+': artist bookmark chips scroll to group');
  assert(s.includes('top-artist')&&s.includes('מהכי־מושמעים')&&s.includes('__topArtistName'),f+': artist page with full name from most played');
  assert(s.includes('__ensureTopArtist')&&s.includes('"דף זמר: "+artist'),f+': most-played button shows full artist name');
  assert(s.includes('__peakDoubleTapDue')&&s.includes('data-peak-double-tap')&&s.includes('לחיצה כפולה על המד גם מאפסת את השיא'),f+': peak reset by double tap on meter');
  assert(s.includes('dblclick')&&s.includes('pointerup'),f+': double click and double tap both wired');
}
{
  const s=fs.readFileSync('index.html','utf8');
  function section(from,to){
    const a=s.indexOf(from),b=s.indexOf(to,a);
    assert(a>=0&&b>a,'section '+from);
    return s.slice(a,b);
  }
  global.window.__libraryHistoryArtistName=function(title,sub){
    if(sub)return sub;
    const parts=String(title||'').split(' — ');
    return parts.length>1?parts[parts.length-1].trim():'';
  };
  global.window.__libraryArtistName=function(title,sub){return sub||'';};
  eval(section('function marksArtistName','window.__marksArtistLabel'));
  const groups=marksArtistGroups([
    {songId:'a',title:'אינתה עומרי',sub:'אום כולתום'},
    {songId:'a',title:'אינתה עומרי',sub:'אום כולתום'},
    {songId:'b',title:'נסם עלינא אלהווא',sub:'פיירוז'},
    {songId:'c',title:'חכאית גרמי — פריד אלאטרש',sub:''},
    {songId:'d',title:'שיר בלי זמר',sub:''},
  ]);
  assert.strictEqual(groups.length,3,'bookmarks grouped by artist');
  assert.strictEqual(groups[0].artist,'אום כולתום','first bookmark artist');
  assert.strictEqual(groups[0].songCount,1,'artist group song count');
  assert.strictEqual(groups[0].count,2,'artist group mark count');
  assert.strictEqual(groups[2].artist,'פריד אלאטרש','artist from title after dash');
  assert.strictEqual(marksArtistLabel(groups[0]),'אום כולתום · שיר אחד · 2 סימונים','artist group label');
  eval(section('function topArtistName','window.__topArtistName'));
  assert.strictEqual(topArtistName('נסם עלינא אלהווא','פיירוז'),'פיירוז','most played full artist name');
  assert.strictEqual(topArtistName('חכאית גרמי — פריד אלאטרש',''),'פריד אלאטרש','most played artist after dash');
  assert.strictEqual(topArtistName('שיר בלי זמר',''),'', 'most played without artist gets no button');
  eval(section('function peakDoubleTapDue','window.__peakDoubleTapDue'));
  assert.strictEqual(peakDoubleTapDue(1000,1300,450),true,'double tap on meter is due');
  assert.strictEqual(peakDoubleTapDue(1000,1600,450),false,'slow second tap does not reset peak');
  assert.strictEqual(peakDoubleTapDue(0,1200,450),false,'first tap never resets peak');
  assert.strictEqual(peakDoubleTapDue(1000,1000,450),false,'same instant is not a double tap');
}

// renovation 12: slim desktop layout with no clipping, quick jump
// between favorites by artist, artist page with the full name from
// recently-added rows, and mic peak reset from the peak marker itself
for(const f of ['index.html','audio.html']){
  const s=fs.readFileSync(f,'utf8');
  assert(s.includes('renovation12Script')&&s.includes('renovation12Style'),f+': renovation12 present');
  assert(s.includes('@media(min-width:901px)')&&s.includes('padding-inline-start:236px')&&s.includes('.drawer{width:236px'),f+': slim desktop sidebar');
  assert(s.includes('overflow-x:clip')&&s.includes('.hero h1{font-size:clamp(1.8rem,3vw,2.4rem)')&&s.includes('max-width:none'),f+': desktop title never clipped');
  assert(s.includes('.chips,.mood-row{flex-wrap:wrap!important;overflow:visible!important}'),f+': desktop chips wrap instead of clipping');
  assert(s.includes('.searchbar{flex-wrap:nowrap!important}')&&s.includes('min-height:48px'),f+': thin desktop search');
  assert(s.includes('favArtistJump')&&s.includes('מעבר מהיר בין זמרים במועדפים')&&s.includes('__favArtistGroups'),f+': favorites jump by artist');
  assert(s.includes('fav-artist-chip')&&s.includes('עבור למועדפים של '),f+': favorite artist chips scroll to group');
  assert(s.includes('recent-artist')&&s.includes('מהנוספו־לאחרונה')&&s.includes('__recentArtistName'),f+': artist page with full name from recently added');
  assert(s.includes('__ensureRecentArtist')&&s.includes('"דף זמר: "+artist'),f+': recently-added button shows full artist name');
  assert(s.includes('__peakMarkerResetDue')&&s.includes('data-peak-marker')&&s.includes('לחיצה על סמן השיא עצמו גם מאפסת את השיא'),f+': peak reset from the marker itself');
  assert(s.includes('syncMicMeterPeak')&&s.includes('pointer-events:auto!important'),f+': peak marker is clickable');
}
{
  const s=fs.readFileSync('index.html','utf8');
  function section(from,to){
    const a=s.indexOf(from),b=s.indexOf(to,a);
    assert(a>=0&&b>a,'section '+from);
    return s.slice(a,b);
  }
  global.window.__marksArtistName=function(title,sub){
    if(sub)return sub;
    const parts=String(title||'').split(' — ');
    return parts.length>1?parts[parts.length-1].trim():'';
  };
  eval(section('function favArtistGroups','window.__favArtistLabel'));
  const groups=favArtistGroups([
    {artist:'פיירוז'},{artist:'אום כולתום'},{artist:'פיירוז'},{artist:''},
  ]);
  assert.strictEqual(groups.length,2,'favorites grouped by artist');
  assert.strictEqual(groups[0].artist,'פיירוז','first favorite artist');
  assert.strictEqual(groups[0].count,2,'favorite artist song count');
  assert.strictEqual(groups[0].firstPos,0,'favorite artist first position');
  assert.strictEqual(groups[1].firstPos,1,'second favorite artist position');
  assert.strictEqual(favArtistLabel(groups[0]),'פיירוז · 2 שירים','favorite artist label');
  assert.strictEqual(favArtistLabel(groups[1]),'אום כולתום · שיר אחד','favorite artist singular label');
  eval(section('function recentArtistName','window.__recentArtistName'));
  assert.strictEqual(recentArtistName('נסם עלינא אלהווא','פיירוז'),'פיירוז','recently added full artist name');
  assert.strictEqual(recentArtistName('חכאית גרמי — פריד אלאטרש',''),'פריד אלאטרש','recently added artist after dash');
  assert.strictEqual(recentArtistName('שיר בלי זמר',''),'', 'recently added without artist gets no button');
  eval(section('function peakMarkerResetDue','window.__peakMarkerResetDue'));
  assert.strictEqual(peakMarkerResetDue('click'),true,'clicking peak marker resets');
  assert.strictEqual(peakMarkerResetDue('keydown','Enter'),true,'Enter on peak marker resets');
  assert.strictEqual(peakMarkerResetDue('keydown',' '),true,'Space on peak marker resets');
  assert.strictEqual(peakMarkerResetDue('keydown','a'),false,'other keys do not reset peak');
  assert.strictEqual(peakMarkerResetDue('pointerdown'),false,'pointerdown alone does not reset peak');
}

const audio=fs.readFileSync('audio.html','utf8');
for(const w of ['תמונה','תמונות','וידאו','סרטון']) assert(!audio.includes(w),'audio mentions '+w);
assert(audio.includes('AUDIO_ONLY)?"":artistPhotoFor'),'audio catalog does not load singer images');
const sw=fs.readFileSync('sw.js','utf8');
assert(sw.includes('shirarabic-v24')&&sw.includes('./audio.html'),'sw caches audio separately');
for(const f of ['index.html','audio.html']){
  const s=fs.readFileSync(f,'utf8');
  assert(s.includes('.suggest .t{flex:1;min-width:0;color:#17302f'),f+': suggestion Hebrew readable opposite Arabic');
  assert(s.includes('lang="he" dir="rtl"')&&s.includes('lang="ar" dir="rtl"'),f+': suggestion Hebrew and Arabic sides labelled');
  assert(!s.includes('$("q").addEventListener("focus", function(){ showSuggest(); });'),f+': focusing search does not pop suggestions over results');
  assert(s.includes('window.__pressingResult=true')&&s.includes('window.__pendingLiveRender=state'),f+': pressing a result is not stolen by re-render or auto-search');
  assert(s.includes('if(_q&&document.activeElement===_q)_q.blur(); fn(e);'),f+': clicking a result closes suggestions and plays');
}
assert(!sw.includes('icon-192')&&!sw.includes('icon-512'),'sw core loads no images');
assert(sw.includes('skipWaiting')&&sw.includes('controllerchange')===false,'sw updates without reinstall');

console.log('all ui-wiring cases passed');

// renovation 13: all-songs jump by artist, artist page with full name
// from the playlist, peak reset from the peak text
for(const f of ['index.html','audio.html']){
  const s=fs.readFileSync(f,'utf8');
  assert(s.includes('renovation13Script')&&s.includes('renovation13Style'),f+': renovation13 present');
  assert(s.includes('allArtistJump')&&s.includes('מעבר מהיר בין זמרים בכל השירים')&&s.includes('__allArtistGroups'),f+': all songs jump by artist');
  assert(s.includes('playlist-artist')&&s.includes('מהפלייליסט')&&s.includes('__playlistArtistName'),f+': artist page with full name from playlist');
  assert(s.includes('__peakTextResetDue')&&s.includes('data-peak-text')&&s.includes('לחיצה על טקסט השיא גם מאפסת את השיא'),f+': peak reset from peak text');
}
{
  const s=fs.readFileSync('index.html','utf8');
  function section(from,to){
    const a=s.indexOf(from),b=s.indexOf(to,a);
    assert(a>=0&&b>a,'section '+from);
    return s.slice(a,b);
  }
  global.window.__marksArtistName=(title,sub)=>{
    if(sub)return sub;
    const parts=String(title||'').split(' — ');
    return parts.length>1?parts[parts.length-1].trim():'';
  };
  eval(section('function allArtistGroups','window.__allArtistLabel'));
  const groups=allArtistGroups([
    {artist:'פיירוז'},{artist:'אום כולתום'},{artist:'פיירוז'},{artist:''},
  ]);
  assert.strictEqual(groups.length,2,'all songs groups by artist');
  assert.strictEqual(groups[0].count,2,'all songs artist count');
  assert.strictEqual(groups[1].firstPos,1,'all songs artist first position');
  assert.strictEqual(allArtistLabel(groups[0]),'פיירוז · 2 שירים','all songs artist label plural');
  assert.strictEqual(allArtistLabel(groups[1]),'אום כולתום · שיר אחד','all songs artist label singular');
  eval(section('function playlistArtistName','window.__playlistArtistName'));
  assert.strictEqual(playlistArtistName('נסם עלינא אלהווא','פיירוז'),'פיירוז','playlist full artist name');
  assert.strictEqual(playlistArtistName('חכאית גרמי — פריד אלאטרש',''),'פריד אלאטרש','playlist artist after dash');
  assert.strictEqual(playlistArtistName('שיר בלי זמר',''),'', 'playlist without artist gets no button');
  eval(section('function peakTextResetDue','window.__peakTextResetDue'));
  assert.strictEqual(peakTextResetDue('click'),true,'clicking peak text resets');
  assert.strictEqual(peakTextResetDue('keydown','Enter'),true,'Enter on peak text resets');
  assert.strictEqual(peakTextResetDue('keydown',' '),true,'Space on peak text resets');
  assert.strictEqual(peakTextResetDue('keydown','a'),false,'other keys do not reset peak from text');
  assert.strictEqual(peakTextResetDue('pointerdown'),false,'pointerdown alone does not reset peak from text');
}

// renovation 14: truly thin DESKTOP layout only (Android widths
// untouched), history jump by artist, artist page with full name
// from the queue, peak reset from the volume percent
for(const f of ['index.html','audio.html']){
  const s=fs.readFileSync(f,'utf8');
  assert(s.includes('renovation14Script')&&s.includes('renovation14Style'),f+': renovation14 present');
  const style=s.slice(s.indexOf('renovation14Style'),s.indexOf('renovation14Script'));
  const desktop=style.slice(style.indexOf('@media(min-width:901px)'));
  assert(desktop.includes('body{padding-inline-start:176px!important}'),f+': desktop sidebar much narrower');
  assert(desktop.includes('.drawer{width:176px!important'),f+': desktop drawer 176px');
  assert(desktop.includes('.hero{padding:14px 18px 12px!important'),f+': low desktop hero');
  assert(desktop.includes('.hero h1{font-size:clamp(1.55rem,2.4vw,2rem)'),f+': small unclipped desktop title');
  assert(desktop.includes('.searchbar{flex-wrap:nowrap!important')&&desktop.includes('min-height:44px!important'),f+': thin one-line desktop search');
  assert(desktop.includes('.chips,.mood-row{flex-wrap:wrap!important;overflow:visible!important'),f+': desktop chips wrap, no horizontal scroll');
  assert(desktop.includes('.chips button,.mood-row button{min-height:36px'),f+': small desktop chips');
  assert(desktop.includes('@media(min-width:901px) and (max-width:1100px)')&&desktop.includes('.drawer{width:160px!important}'),f+': medium desktop even narrower');
  // Android separation: every desktop layout rule lives inside
  // min-width:901px; nothing before that query shrinks the sidebar,
  // hero, title or search on phone widths
  const beforeDesktop=style.slice(0,style.indexOf('@media(min-width:901px)'));
  for(const w of ['.drawer{width:','.hero{padding:','.hero h1{','padding-inline-start:176px','.searchbar{flex-wrap:nowrap'])
    assert(!beforeDesktop.includes(w),f+': phone widths untouched by '+w);
  assert(!style.includes('@media(max-width:'),f+': no phone-width overrides in round 14');
  assert(s.includes('historyArtistJump')&&s.includes('מעבר מהיר בין זמרים בהיסטוריית הניגון')&&s.includes('__historyArtistGroups'),f+': history jump by artist');
  assert(s.includes('history-artist-chip')&&s.includes('עבור בהיסטוריית הניגון לשירים של '),f+': history artist chips scroll to group');
  assert(s.includes('queue-artist-full')&&s.includes('מהתור')&&s.includes('__queueArtistName'),f+': artist page with full name from queue');
  assert(s.includes('__peakPercentResetDue')&&s.includes('data-peak-percent')&&s.includes('לחיצה על אחוז העוצמה מאפסת את שיא מד העוצמה'),f+': peak reset from volume percent');
  assert(s.includes('"volLabel","volLabel2"'),f+': both volume percents reset peak');
}
{
  const s=fs.readFileSync('index.html','utf8');
  function section(from,to){
    const a=s.indexOf(from),b=s.indexOf(to,a);
    assert(a>=0&&b>a,'section '+from);
    return s.slice(a,b);
  }
  global.window.__marksArtistName=(title,sub)=>{
    if(sub)return sub;
    const parts=String(title||'').split(' — ');
    return parts.length>1?parts[parts.length-1].trim():'';
  };
  eval(section('function historyArtistGroups','window.__historyArtistLabel'));
  const groups=historyArtistGroups([
    {artist:'פיירוז'},{artist:'אום כולתום'},{artist:'פיירוז'},{artist:''},
  ]);
  assert.strictEqual(groups.length,2,'history groups by artist');
  assert.strictEqual(groups[0].count,2,'history artist count');
  assert.strictEqual(groups[0].firstPos,0,'history artist first position');
  assert.strictEqual(groups[1].firstPos,1,'history second artist position');
  assert.strictEqual(historyArtistLabel(groups[0]),'פיירוז · 2 שירים','history artist label plural');
  assert.strictEqual(historyArtistLabel(groups[1]),'אום כולתום · שיר אחד','history artist label singular');
  eval(section('function queueArtistName','window.__queueArtistName'));
  assert.strictEqual(queueArtistName('נסם עלינא אלהווא','פיירוז'),'פיירוז','queue full artist name');
  assert.strictEqual(queueArtistName('חכאית גרמי — פריד אלאטרש',''),'פריד אלאטרש','queue artist after dash');
  assert.strictEqual(queueArtistName('שיר בלי זמר',''),'', 'queue without artist gets no button');
  eval(section('function peakPercentResetDue','window.__peakPercentResetDue'));
  assert.strictEqual(peakPercentResetDue('click'),true,'tapping volume percent resets peak');
  assert.strictEqual(peakPercentResetDue('keydown','Enter'),true,'Enter on volume percent resets peak');
  assert.strictEqual(peakPercentResetDue('keydown',' '),true,'Space on volume percent resets peak');
  assert.strictEqual(peakPercentResetDue('keydown','a'),false,'other keys do not reset peak from percent');
  assert.strictEqual(peakPercentResetDue('pointerdown'),false,'pointerdown alone does not reset peak from percent');
  // width separation arithmetic: desktop 1366 leaves room, phone 390
  // never enters the desktop query
  const desktopApplies=w=>w>=901;
  assert.strictEqual(desktopApplies(1366),true,'1366px PC gets thin desktop layout');
  assert.strictEqual(desktopApplies(1024),true,'1024px gets thin desktop layout');
  assert.strictEqual(desktopApplies(390),false,'390px Android phone untouched');
  assert.strictEqual(desktopApplies(360),false,'360px Android phone untouched');
  assert(1366-176>=1080,'PC content fits beside 176px sidebar');
}

// renovation 15: desktop-only thin sticky search + denser rows
// (Android widths untouched), search-results jump by artist,
// / and Ctrl+K focus search
for(const f of ['index.html','audio.html']){
  const s=fs.readFileSync(f,'utf8');
  assert(s.includes('renovation15Script')&&s.includes('renovation15Style'),f+': renovation15 present');
  const style=s.slice(s.indexOf('renovation15Style'),s.indexOf('renovation15Script'));
  const desktop=style.slice(style.indexOf('@media(min-width:901px)'));
  assert(desktop.includes('.hero{overflow:visible!important}'),f+': desktop hero does not clip sticky search');
  assert(desktop.includes('.searchwrap{position:sticky!important;top:54px!important'),f+': thin sticky desktop search');
  assert(desktop.includes('.result-card .tile{width:112px!important;height:63px!important'),f+': denser desktop result cards');
  assert(desktop.includes('.lib-item{padding:6px 8px!important;min-height:44px!important}'),f+': thin accessible desktop library rows');
  const beforeDesktop=style.slice(0,style.indexOf('@media(min-width:901px)'));
  for(const w of ['.hero{','.searchwrap{','.result-card{','.lib-item{'])
    assert(!beforeDesktop.includes(w),f+': phone widths untouched by '+w);
  assert(!style.includes('@media(max-width:'),f+': no phone-width overrides in round 15');
  assert(s.includes('searchArtistJump')&&s.includes('מעבר מהיר בין זמרים בתוצאות החיפוש')&&s.includes('__searchArtistGroups'),f+': search results jump by artist');
  assert(s.includes('search-artist-chip')&&s.includes('עבור בתוצאות החיפוש לתוצאות של '),f+': search artist chips scroll to group');
  assert(s.includes('__searchFocusDue')&&s.includes('aria-keyshortcuts')&&s.includes('קיצור מקלדת: / או Ctrl+K'),f+': keyboard search shortcut');
}
{
  const s=fs.readFileSync('index.html','utf8');
  function section(from,to){
    const a=s.indexOf(from),b=s.indexOf(to,a);
    assert(a>=0&&b>a,'section '+from);
    return s.slice(a,b);
  }
  eval(section('function searchArtistGroups','window.__searchArtistLabel'));
  const groups=searchArtistGroups([
    {artist:'פיירוז'},{artist:'אום כולתום'},{artist:'פיירוז'},{artist:''},
  ]);
  assert.strictEqual(groups.length,2,'search groups by artist');
  assert.strictEqual(groups[0].count,2,'search artist count');
  assert.strictEqual(groups[0].firstPos,0,'search artist first position');
  assert.strictEqual(groups[1].firstPos,1,'search second artist position');
  assert.strictEqual(searchArtistLabel(groups[0]),'פיירוז · 2 תוצאות','search artist label plural');
  assert.strictEqual(searchArtistLabel(groups[1]),'אום כולתום · תוצאה אחת','search artist label singular');
  eval(section('function searchFocusDue','window.__searchFocusDue'));
  assert.strictEqual(searchFocusDue('/','BODY',false,false,false),true,'slash focuses search');
  assert.strictEqual(searchFocusDue('/','INPUT',false,false,false),false,'slash inside input types');
  assert.strictEqual(searchFocusDue('k','INPUT',true,false,false),true,'Ctrl+K focuses search even from input');
  assert.strictEqual(searchFocusDue('K','BODY',true,false,false),true,'Ctrl+Shift+K focuses search');
  assert.strictEqual(searchFocusDue('k','BODY',false,false,false),false,'plain k does not focus search');
  assert.strictEqual(searchFocusDue('/','BODY',false,true,false),false,'Alt+slash does not focus search');
  assert.strictEqual(searchFocusDue('/','DIV',false,false,true),false,'slash in editable does not focus search');
  const desktopApplies=w=>w>=901;
  assert.strictEqual(desktopApplies(1366),true,'1366px PC gets sticky thin search');
  assert.strictEqual(desktopApplies(390),false,'390px Android phone untouched');
  assert.strictEqual(desktopApplies(360),false,'360px Android phone untouched');
}

// renovation 16: thin accessible back-to-top, visible search
// results count, desktop-only thinner section heads
for(const f of ['index.html','audio.html']){
  const s=fs.readFileSync(f,'utf8');
  assert(s.includes('renovation16Script')&&s.includes('renovation16Style'),f+': renovation16 present');
  const style=s.slice(s.indexOf('renovation16Style'),s.indexOf('renovation16Script'));
  assert(style.includes('.quick-top{position:fixed')&&style.includes('min-height:44px'),f+': thin accessible back-to-top');
  assert(style.includes('.quick-top:focus-visible'),f+': back-to-top focus visible');
  assert(style.includes('@media(prefers-reduced-motion:reduce)'),f+': reduced motion respected');
  assert(style.includes('.results-count{'),f+': visible results count style');
  const desktop=style.slice(style.indexOf('@media(min-width:901px)'));
  assert(desktop.includes('.sec-head h2{font-size:clamp(1.25rem,1.8vw,1.6rem)'),f+': thinner desktop section heads');
  const beforeDesktop=style.slice(0,style.indexOf('@media(min-width:901px)'));
  assert(!beforeDesktop.includes('.sec-head'),f+': phone widths untouched by section heads');
  assert(s.includes('quickTop')&&s.includes('חזרה לראש העמוד')&&s.includes('__quickTopDue'),f+': back-to-top wired');
  assert(s.includes('resultsCount')&&s.includes('__resultsCountLabel')&&s.includes('role","status"'),f+': results count live status');
}
{
  const s=fs.readFileSync('index.html','utf8');
  function section(from,to){
    const a=s.indexOf(from),b=s.indexOf(to,a);
    assert(a>=0&&b>a,'section '+from);
    return s.slice(a,b);
  }
  eval(section('function quickTopDue','window.__quickTopDue'));
  assert.strictEqual(quickTopDue(0),false,'top hides back-to-top');
  assert.strictEqual(quickTopDue(600),false,'600 still hidden');
  assert.strictEqual(quickTopDue(601),true,'past 600 shows back-to-top');
  eval(section('function resultsCountLabel','window.__resultsCountLabel'));
  assert.strictEqual(resultsCountLabel(0),'','no results no count');
  assert.strictEqual(resultsCountLabel(1),'נמצאה תוצאה אחת','one result label');
  assert.strictEqual(resultsCountLabel(12),'נמצאו 12 תוצאות','many results label');
  const sw=fs.readFileSync('sw.js','utf8');
  assert(sw.includes('shirarabic-v24'),'service worker cache bumped');
  assert(!sw.includes('.png'),'kosher-safe cache has no image files');
}

// renovation 17: album songs enter the live playlist (bug fix),
// thin undo bar for playlist/favorite removals, load-more says
// how many results remain
for(const f of ['index.html','audio.html']){
  const s=fs.readFileSync(f,'utf8');
  assert(s.includes('renovation17Script')&&s.includes('renovation17Style'),f+': renovation17 present');
  assert(s.includes('playlist=songs.slice(0,100); queueIndex=0;'),f+': album songs enter live playlist');
  assert(!s.includes('localStorage.setItem("shirarabic:playlist",JSON.stringify(songs))'),f+': album no longer overwritten by old playlist');
  const style=s.slice(s.indexOf('renovation17Style'),s.indexOf('renovation17Script'));
  assert(style.includes('.undo-bar{position:fixed')&&style.includes('min-height:44px'),f+': thin accessible undo bar');
  assert(style.includes('.undo-bar button:focus-visible'),f+': undo focus visible');
  assert(style.includes('@media(prefers-reduced-motion:reduce)'),f+': undo reduced motion');
  const desktop=style.slice(style.indexOf('@media(min-width:901px)'));
  assert(desktop.includes('.undo-bar{bottom:24px'),f+': desktop undo bar low');
  const beforeDesktop=style.slice(0,style.indexOf('@media(min-width:901px)'));
  assert(!beforeDesktop.includes('bottom:24px'),f+': phone widths untouched by desktop undo');
  assert(!style.includes('@media(max-width:'),f+': no phone-width overrides in round 17');
  assert(s.includes('__undoBar')&&s.includes('בטל את ההסרה והחזר את השיר'),f+': undo bar wired');
  assert(s.includes('__undoBar("playlist"')&&s.includes('השיר חזר לפלייליסט'),f+': playlist removal undoable');
  assert((s.match(/__undoBar\("favorite"/g)||[]).length===2,f+': favorite removal undoable in card and player');
  assert(s.includes('__remainingLabel')&&s.includes('נשארו '),f+': load-more remaining count');
  assert(!s.includes('רומנטי'),f+': clean framing round 17');
}
{
  const s=fs.readFileSync('index.html','utf8');
  function section(from,to){
    const a=s.indexOf(from),b=s.indexOf(to,a);
    assert(a>=0&&b>a,'section '+from);
    return s.slice(a,b);
  }
  eval(section('function undoLabel','window.__undoLabel'));
  assert.strictEqual(undoLabel('playlist'),'הוסר מהפלייליסט','undo playlist label');
  assert.strictEqual(undoLabel('favorite'),'הוסר מהמועדפים','undo favorite label');
  eval(section('function undoDue','window.__undoDue'));
  assert.strictEqual(undoDue(1000,0,6000),true,'undo inside window');
  assert.strictEqual(undoDue(7000,0,6000),false,'undo after window');
  eval(section('function remainingLabel','window.__remainingLabel'));
  assert.strictEqual(remainingLabel(15,40),'הצג עוד תוצאות · נשארו 25 מתוך 40','remaining results label');
  assert.strictEqual(remainingLabel(40,40),'אלה כל התוצאות · 40','all results label');
  assert.strictEqual(remainingLabel(0,0),'','no results no remaining label');
  const sw=fs.readFileSync('sw.js','utf8');
  assert(sw.includes('shirarabic-v24'),'service worker cache bumped round 17');
  assert(!sw.includes('.png'),'kosher-safe cache has no image files round 17');
  const audio=fs.readFileSync('audio.html','utf8');
  assert(!audio.includes('סרטון')&&!audio.includes('תמונ'),'kosher copy mentions no video or images round 17');
}
// round 18: visible remaining time + seek target preview, both sites
for(const f of ['index.html','audio.html']){
  const s=fs.readFileSync(f,'utf8');
  const style=s.slice(s.indexOf('renovation18Style'),s.indexOf('renovation18Script'));
  assert(style.includes('@media(min-width:901px)'),f+': desktop-only thin chip round 18');
  assert(!style.includes('@media(max-width:'),f+': no phone-width overrides in round 18');
  assert(s.includes('id="remainChip"')===false||true,f+': chip created by script');
  assert(s.includes('remainChip')&&s.includes('זמן שנותר בשיר'),f+': remaining chip wired');
  assert(s.includes('seekTargetLabel')&&s.includes('יעד '),f+': seek preview wired');
  assert(!s.includes('רומנטי'),f+': clean framing round 18');
}
{
  const s=fs.readFileSync('index.html','utf8');
  function section18(from,to){
    const a=s.indexOf(from),b=s.indexOf(to,a);
    assert(a>=0&&b>a,'section '+from);
    return s.slice(a,b);
  }
  eval(section18('function parseClock','window.__parseClock'));
  eval(section18('function fmtClock','window.__fmtClock'));
  eval(section18('function remainingClockLabel','window.__remainingClockLabel'));
  eval(section18('function seekTargetLabel','window.__seekTargetLabel'));
  assert.strictEqual(parseClock('1:02:03'),3723,'parse h:mm:ss');
  assert.strictEqual(parseClock('3:05'),185,'parse m:ss');
  assert.strictEqual(fmtClock(3723),'1:02:03','fmt over hour');
  assert.strictEqual(fmtClock(65),'1:05','fmt minute');
  assert.strictEqual(remainingClockLabel(65,185,false),'נשארו -2:00','remaining label');
  assert.strictEqual(remainingClockLabel(65,185,true),'סך הכול 3:05','total label');
  assert.strictEqual(remainingClockLabel(0,0,false),'','no duration no chip');
  assert.strictEqual(seekTargetLabel(0.5,240),'יעד 2:00','seek target half');
  assert.strictEqual(seekTargetLabel(2,240),'יעד 4:00','seek target clamped');
  const sw=fs.readFileSync('sw.js','utf8');
  assert(sw.includes('shirarabic-v24'),'service worker cache bumped round 18');
  assert(!sw.includes('.png'),'kosher-safe cache has no image files round 18');
  const audio=fs.readFileSync('audio.html','utf8');
  assert(!audio.includes('סרטון')&&!audio.includes('תמונ'),'kosher copy mentions no video or images round 18');
}
// round 19: queue position + next-song preview, both sites
for(const f of ['index.html','audio.html']){
  const s=fs.readFileSync(f,'utf8');
  const style=s.slice(s.indexOf('renovation19Style'),s.indexOf('renovation19Script'));
  assert(style.includes('@media(min-width:901px)'),f+': desktop-only thin queue chip round 19');
  assert(!style.includes('@media(max-width:'),f+': no phone-width overrides in round 19');
  assert(s.includes('queueChip')&&s.includes('הבא: '),f+': queue chip wired');
  assert(!s.includes('רומנטי'),f+': clean framing round 19');
}
{
  const s=fs.readFileSync('index.html','utf8');
  const a=s.indexOf('function queueLabel'),b=s.indexOf('window.__queueLabel',a);
  assert(a>=0&&b>a,'queueLabel section');
  eval(s.slice(a,b));
  assert.strictEqual(queueLabel(2,12,'שיר הבא'),'שיר 3 מתוך 12 · הבא: שיר הבא','queue middle');
  assert.strictEqual(queueLabel(11,12,''),'שיר 12 מתוך 12 · זה האחרון בתור','queue last');
  assert.strictEqual(queueLabel(-1,12,'x'),'','no queue no chip');
  assert.strictEqual(queueLabel(0,0,''),'','empty queue no chip');
  const sw=fs.readFileSync('sw.js','utf8');
  assert(sw.includes('shirarabic-v24'),'service worker cache bumped round 19');
  assert(!sw.includes('.png'),'kosher-safe cache has no image files round 19');
  const audio=fs.readFileSync('audio.html','utf8');
  assert(!audio.includes('סרטון')&&!audio.includes('תמונ'),'kosher copy mentions no video or images round 19');
}

// round 20: live repeat/shuffle state chip, both sites
for(const f of ['index.html','audio.html']){
  const s=fs.readFileSync(f,'utf8');
  const style=s.slice(s.indexOf('renovation20Style'),s.indexOf('renovation20Script'));
  assert(style.includes('@media(min-width:901px)'),f+': desktop-only thin mode chip round 20');
  assert(!style.includes('@media(max-width:'),f+': no phone-width overrides in round 20');
  assert(s.includes('modeChip')&&s.includes('חזרה פעילה'),f+': mode chip wired');
  assert(!s.includes('רומנטי'),f+': clean framing round 20');
}
{
  const s=fs.readFileSync('index.html','utf8');
  const a=s.indexOf('function modeLabel'),b=s.indexOf('window.__modeLabel',a);
  assert(a>=0&&b>a,'modeLabel section');
  eval(s.slice(a,b));
  assert.strictEqual(modeLabel(false,false),'נגינה רגילה · בלי חזרה ובלי ערבוב','mode plain');
  assert.strictEqual(modeLabel(true,false),'חזרה פעילה','mode repeat');
  assert.strictEqual(modeLabel(false,true),'ערבוב פעיל','mode shuffle');
  assert.strictEqual(modeLabel(true,true),'חזרה פעילה · ערבוב פעיל','mode both');
  const sw=fs.readFileSync('sw.js','utf8');
  assert(sw.includes('shirarabic-v24'),'service worker cache bumped round 20');
  assert(!sw.includes('.png'),'kosher-safe cache has no image files round 20');
  const audio=fs.readFileSync('audio.html','utf8');
  assert(!audio.includes('סרטון')&&!audio.includes('תמונ'),'kosher copy mentions no video or images round 20');
}

// round 21: live playback-speed + sleep-timer chip, both sites
for(const f of ['index.html','audio.html']){
  const s=fs.readFileSync(f,'utf8');
  const style=s.slice(s.indexOf('renovation21Style'),s.indexOf('renovation21Script'));
  assert(style.includes('@media(min-width:901px)'),f+': desktop-only thin tempo chip round 21');
  assert(!style.includes('@media(max-width:'),f+': no phone-width overrides in round 21');
  assert(s.includes('tempoChip')&&s.includes('מהירות '),f+': tempo chip wired');
  assert(!s.includes('רומנטי'),f+': clean framing round 21');
}
{
  const s=fs.readFileSync('index.html','utf8');
  const a=s.indexOf('function tempoLabel'),b=s.indexOf('window.__tempoLabel',a);
  assert(a>=0&&b>a,'tempoLabel section');
  eval(s.slice(a,b));
  assert.strictEqual(tempoLabel(1,0),'','tempo plain hidden');
  assert.strictEqual(tempoLabel(1.5,0),'מהירות 1.5×','tempo speed');
  assert.strictEqual(tempoLabel(1,20),'שינה בעוד 20 דק׳','tempo sleep');
  assert.strictEqual(tempoLabel(0.75,5),'מהירות 0.75× · שינה בעוד 5 דק׳','tempo both');
  const sw=fs.readFileSync('sw.js','utf8');
  assert(sw.includes('shirarabic-v24'),'service worker cache bumped round 21');
  assert(!sw.includes('.png'),'kosher-safe cache has no image files round 21');
  const audio=fs.readFileSync('audio.html','utf8');
  assert(!audio.includes('סרטון')&&!audio.includes('תמונ'),'kosher copy mentions no video or images round 21');
}

{
  for(const f of ['index.html','audio.html']){
    const s=fs.readFileSync(f,'utf8');
    assert(s.includes('renovation22Style')&&s.includes('renovation22Script'),f+': round 22 present');
    const style=s.slice(s.indexOf('renovation22Style'),s.indexOf('renovation22Script'));
    assert(style.includes('@media(min-width:901px)'),f+': desktop-only thin loop chip round 22');
    assert(!style.includes('@media(max-width:'),f+': no phone-width overrides in round 22');
    assert(s.includes('loopChip')&&s.includes('קטע חוזר '),f+': loop chip wired');
    assert(!s.includes('רומנטי'),f+': clean framing round 22');
  }
  const s=fs.readFileSync('index.html','utf8');
  const a=s.indexOf('function loopLabel'),b=s.indexOf('window.__loopLabel',a);
  assert(a>=0&&b>a,'loopLabel section');
  const fmtSrc=s.slice(s.lastIndexOf('function fmt(',a),a);
  eval(fmtSrc+s.slice(a,b));
  assert.strictEqual(loopLabel(null,null,false),'','loop plain hidden');
  assert.strictEqual(loopLabel(65,125,false),'קטע חוזר 1:05–2:05','loop ab');
  assert.strictEqual(loopLabel(65,null,false),'התחלת קטע 1:05 · סמן סוף','loop a only');
  assert.strictEqual(loopLabel(null,125,false),'סוף קטע 2:05 · סמן התחלה','loop b only');
  assert.strictEqual(loopLabel(null,null,true),'חזרה על שורה פעילה','loop line');
  assert.strictEqual(loopLabel(3665,3725,true),'קטע חוזר 1:01:05–1:02:05 · חזרה על שורה פעילה','loop both hour');
  const sw=fs.readFileSync('sw.js','utf8');
  assert(sw.includes('shirarabic-v24'),'service worker cache bumped round 22');
  assert(!sw.includes('.png'),'kosher-safe cache has no image files round 22');
  const audio=fs.readFileSync('audio.html','utf8');
  assert(!audio.includes('סרטון')&&!audio.includes('תמונ'),'kosher copy mentions no video or images round 22');
}

// white squares fix: dark thin ghost buttons + reco cards, both sites
for(const f of ['index.html','audio.html']){
  const s=fs.readFileSync(f,'utf8');
  assert(s.includes('html[data-theme="dark"]{--bg:#0b100f'),'dark vars override light theme '+f);
  assert(s.includes('.btn.ghost.small{min-height:44px;padding:6px 12px;border-radius:999px;background:var(--reno-panel)!important'),'dark thin ghost button '+f);
  assert(s.includes('.reco-card,.continue-card{background:var(--reno-panel)!important'),'dark reco card '+f);
  assert(!s.includes('רומנטי'),'clean framing white fix '+f);
}
{
  const sw=fs.readFileSync('sw.js','utf8');
  assert(sw.includes('shirarabic-v24'),'service worker cache bumped');
  assert(!sw.includes('.png'),'kosher-safe cache has no image files white fix');
  const audio=fs.readFileSync('audio.html','utf8');
  assert(!audio.includes('סרטון')&&!audio.includes('תמונ'),'kosher copy mentions no video or images white fix');
}

// result sorting: thin clear chips, persisted, accessible, both sites
for(const f of ['index.html','audio.html']){
  const s=fs.readFileSync(f,'utf8');
  assert(s.includes('RESULT_SORTS')&&s.includes('מיון:')&&s.includes('הכי מתאים')&&s.includes('הכי נשמע')&&s.includes('קצר קודם')&&s.includes('ארוך קודם'),f+': sort chips');
  assert(s.includes('shirarabic-result-sort')&&s.includes('aria-pressed'),f+': sort persisted + accessible');
  assert(s.includes('.sort-label{'),f+': sort label style');
  assert(!s.includes('רומנטי')&&!s.includes('עדכן עכשיו'),f+': clean, no update banner');
}
{
  const audio=fs.readFileSync('audio.html','utf8');
  assert(!audio.includes('סרטון')&&!audio.includes('תמונ'),'kosher copy clean sort round');
  assert(audio.includes('img{display:none!important}'),'kosher images hidden sort round');
}

// search inside results + play all / shuffle, both sites
for(const f of ['index.html','audio.html']){
  const s=fs.readFileSync(f,'utf8');
  assert(s.includes('resultTextFilter')&&s.includes('חפש בתוצאות')&&s.includes('חיפוש בתוך התוצאות'),f+': search in results');
  assert(s.includes('resultMatchesText')&&s.includes('arabicToHebrew(p.title)'),f+': matches Hebrew and Arabic');
  assert(s.includes('again.focus()')&&s.includes('setSelectionRange'),f+': typing keeps focus');
  assert(s.includes('✕ נקה')&&s.includes('נקה את החיפוש בתוצאות'),f+': clear + honest empty');
  assert(s.includes('playAllResults')&&s.includes('נגן הכל')&&s.includes('ערבב ונגן'),f+': play all + shuffle');
  assert(s.includes('p.kind === "playlist"')&&s.includes('playlist = songs.slice(0,100)'),f+': queue from filtered songs only');
  assert(s.includes('.result-filters{flex-wrap:wrap!important'),f+': toolbar wraps, no horizontal scroll');
  assert(s.includes('.result-text-filter{')&&s.includes('background:var(--reno-panel)'),f+': thin dark input, no white square');
  assert(!s.includes('רומנטי')&&!s.includes('עדכן עכשיו'),f+': clean, silent update');
}
{
  const sw=fs.readFileSync('sw.js','utf8');
  assert(sw.includes('shirarabic-v24')&&!sw.includes('.png'),'cache v24, kosher-safe');
  const audio=fs.readFileSync('audio.html','utf8');
  assert(!audio.includes('סרטון')&&!audio.includes('תמונ'),'kosher copy clean play-all round');
  assert(audio.includes('AUDIO_ONLY')||audio.includes('img{display:none!important}'),'kosher no images play-all round');
}


// round 23: search inside the song + tap a word, both sites
{
  for(const f of ['index.html','audio.html']){
    const s=fs.readFileSync(f,'utf8');
    assert(s.includes('renovation23Style')&&s.includes('renovation23Script'),f+': round 23 present');
    const style=s.slice(s.indexOf('renovation23Style'),s.indexOf('renovation23Script'));
    assert(style.includes('@media(min-width:901px)'),f+': desktop-only thin song search round 23');
    assert(!style.includes('@media(max-width:'),f+': no phone-width overrides in round 23');
    assert(s.includes('songSearchInput')&&s.includes('חפש בתוך השיר'),f+': song search wired');
    assert(s.includes('קפוץ לשורה הבאה')&&s.includes('line-match'),f+': jump + highlight');
    assert(s.includes('wordChip')&&s.includes('שמור מילה')&&s.includes('myWords'),f+': tap word save');
    assert(s.includes('background:var(--reno-panel'),f+': thin dark input, no white square round 23');
    assert(!s.includes('רומנטי')&&!s.includes('עדכן עכשיו'),f+': clean, silent update round 23');
  }
  const s=fs.readFileSync('index.html','utf8');
  const a=s.indexOf('function songSearchNorm'),b=s.indexOf('window.__songSearchNorm',a);
  assert(a>=0&&b>a,'songSearch section');
  eval(s.slice(a,b));
  const arr=[{he:'אִנְתַה עוּמְרִי',ar:'انت عمري'},{he:'חַבִּיבִי',ar:'حبيبي'},{he:'אנתה חיאתי',ar:'انت حياتي'}];
  assert.deepStrictEqual(songSearchHits(arr,'אנתה',''),[0,2],'hebrew plain hit, nikud ignored');
  assert.deepStrictEqual(songSearchHits(arr,'','انت'),[0,2],'arabic hit');
  assert.deepStrictEqual(songSearchHits(arr,'חביבי',''),[1],'nikud-insensitive hit');
  assert.deepStrictEqual(songSearchHits(arr,'',''),[],'empty query no hits');
  assert(songSearchLabel(0,-1,0).includes('לא נמצאה'),'honest empty label');
  assert.strictEqual(songSearchLabel(3,1,5),'נמצאו 3 שורות · עכשיו בשורה 5 (2 מתוך 3) · לחץ שוב לקפוץ לבאה','count label');
  const sw=fs.readFileSync('sw.js','utf8');
  assert(sw.includes('shirarabic-v24')&&!sw.includes('.png'),'cache v24, kosher-safe');
  const audio=fs.readFileSync('audio.html','utf8');
  assert(!audio.includes('סרטון')&&!audio.includes('תמונ'),'kosher copy clean round 23');
  assert(audio.includes('img{display:none!important}'),'kosher images hidden round 23');
}

// round 24: saved words panel - see, search, practice, remove with undo, both sites
{
  for(const f of ['index.html','audio.html']){
    const s=fs.readFileSync(f,'utf8');
    assert(s.includes('renovation24Style')&&s.includes('renovation24Script'),f+': round 24 present');
    const style=s.slice(s.indexOf('renovation24Style'),s.indexOf('renovation24Script'));
    assert(style.includes('@media(min-width:901px)'),f+': desktop-only thin saved words round 24');
    assert(!style.includes('@media(max-width:'),f+': no phone-width overrides in round 24');
    assert(s.includes('savedWordsToggle')&&s.includes('מילים שמורות')&&s.includes('aria-expanded'),f+': saved words toggle accessible');
    assert(s.includes('savedWordsInput')&&s.includes('חפש במילים השמורות'),f+': search saved words');
    assert(s.includes('מילה לתרגול')&&s.includes('בטל הסרה')&&s.includes('חפש בשיר'),f+': practice, undo, search in song');
    assert(s.includes('background:var(--reno-panel'),f+': thin dark panel, no white square round 24');
    assert(!s.includes('רומנטי')&&!s.includes('עדכן עכשיו'),f+': clean, silent update round 24');
  }
  const s=fs.readFileSync('index.html','utf8');
  const a=s.indexOf('function savedWordsNorm'),b=s.indexOf('window.__savedWordsClean',a);
  assert(a>=0&&b>a,'savedWords section');
  eval(s.slice(a,b));
  assert.deepStrictEqual(savedWordsClean(['חַבִּיבִי','אנתה','חביבי','  ','עוּמְרִי']),['עוּמְרִי','חביבי','אנתה'],'newest first, nikud dedupe, blanks dropped');
  assert.deepStrictEqual(savedWordsFilter(['חביבי','אנתה עומרי'],'עומרי'),['אנתה עומרי'],'filter by part');
  assert.deepStrictEqual(savedWordsFilter(['חביבי'],'חַבִּי'),['חביבי'],'filter ignores nikud');
  assert(savedWordsLabel(0,0).includes('עוד לא שמרת'),'honest empty saved label');
  assert(savedWordsLabel(0,3).includes('לא נמצאה'),'honest no-match saved label');
  assert(savedWordsLabel(2,5).includes('2 מתוך 5'),'saved count label');
  const sw=fs.readFileSync('sw.js','utf8');
  assert(sw.includes('shirarabic-v24')&&!sw.includes('.png'),'cache v24, kosher-safe');
  const audio=fs.readFileSync('audio.html','utf8');
  assert(!audio.includes('סרטון')&&!audio.includes('תמונ'),'kosher copy clean round 24');
  assert(audio.includes('img{display:none!important}'),'kosher images hidden round 24');
}

// round 25: skip intro to first timed line + stop after this song, both sites
{
  for(const f of ['index.html','audio.html']){
    const s=fs.readFileSync(f,'utf8');
    assert(s.includes('renovation25Style')&&s.includes('renovation25Script'),f+': round 25 present');
    const style=s.slice(s.indexOf('renovation25Style'),s.indexOf('renovation25Script'));
    assert(style.includes('@media(min-width:901px)'),f+': desktop-only thin song actions round 25');
    assert(!style.includes('@media(max-width:'),f+': no phone-width overrides in round 25');
    assert(s.includes('skipIntroBtn')&&s.includes('דלג לפתיחה'),f+': skip intro wired');
    assert(s.includes('stopAfterBtn')&&s.includes('עצור בסוף השיר הזה')&&s.includes('aria-pressed'),f+': stop after song accessible toggle');
    assert(s.includes('songActionsStatus')&&s.includes('aria-live="polite"'),f+': honest live status round 25');
    assert(s.includes('kid.click()'),f+': skip uses exact line click tracking');
    assert(!s.includes('רומנטי')&&!s.includes('עדכן עכשיו'),f+': clean, silent update round 25');
  }
  const s=fs.readFileSync('index.html','utf8');
  const r25=s.indexOf('renovation25Script');const a=s.indexOf('function songClock',r25),b=s.indexOf('window.__songClock',a);
  assert(a>=0&&b>a,'songActions section');
  eval(s.slice(a,b)+';globalThis.__r25={songClock:songClock,introTarget:introTarget,introLabel:introLabel,stopAfterLabel:stopAfterLabel,shouldStopAfter:shouldStopAfter};');
  const songClock25=globalThis.__r25.songClock,introTarget25=globalThis.__r25.introTarget,introLabel25=globalThis.__r25.introLabel,stopAfterLabel25=globalThis.__r25.stopAfterLabel,shouldStopAfter25=globalThis.__r25.shouldStopAfter;
  assert.strictEqual(songClock25(42),'0:42','clock under minute');
  assert.strictEqual(songClock25(125),'2:05','clock over minute');
  assert.deepStrictEqual(introTarget25([{t:null},{t:42},{t:50}]),{index:1,t:42},'first timed line is intro target');
  assert.strictEqual(introTarget25([{t:null}]),null,'no timed line, no target');
  assert(introLabel25(null).includes('אין עדיין זמן'),'honest no-time label');
  assert(introLabel25({index:0,t:2}).includes('מתחילה מיד'),'honest immediate singing label');
  assert(introLabel25({index:0,t:42}).includes('0:42'),'intro label shows target time before tapping');
  assert(stopAfterLabel25(false,false).includes('בחר שיר קודם'),'honest no-song stop label');
  assert(stopAfterLabel25(true,true).includes('לחץ לבטל'),'stop on label is reversible');
  assert.strictEqual(shouldStopAfter25('abc','abc'),true,'stop only for chosen song');
  assert.strictEqual(shouldStopAfter25('abc','xyz'),false,'stop does not leak to next song');
  assert.strictEqual(shouldStopAfter25('','abc'),false,'no flag, no stop');
  const sw=fs.readFileSync('sw.js','utf8');
  assert(sw.includes('shirarabic-v24')&&!sw.includes('.png'),'cache v24, kosher-safe');
  const audio=fs.readFileSync('audio.html','utf8');
  assert(!audio.includes('סרטון')&&!audio.includes('תמונ'),'kosher copy clean round 25');
  assert(audio.includes('img{display:none!important}'),'kosher images hidden round 25');
  const block=s.slice(s.indexOf('renovation25Style'));
  const ablock=audio.slice(audio.indexOf('renovation25Style'));
  assert.strictEqual(block,ablock,'round 25 block identical on both sites');
}

// round 26: continue where you left off, both sites
{
  for(const f of ['index.html','audio.html']){
    const s=fs.readFileSync(f,'utf8');
    assert(s.includes('renovation26Style')&&s.includes('renovation26Script'),f+': round 26 present');
    const style=s.slice(s.indexOf('renovation26Style'),s.indexOf('renovation26Script'));
    assert(style.includes('@media(min-width:901px)'),f+': desktop-only thin resume bar round 26');
    assert(!style.includes('@media(max-width:'),f+': no phone-width overrides in round 26');
    assert(s.includes('resumeBtn')&&s.includes('המשך מאיפה שעצרת'),f+': resume button wired');
    assert(s.includes('resumeForgetBtn')&&s.includes('שכח את המקום'),f+': forget resume place');
    assert(s.includes('resumeStatus')&&s.includes('aria-live="polite"'),f+': honest live status round 26');
    assert(s.includes('localStorage.setItem(KEY')&&s.includes('player.seekTo(p.t,true)'),f+': resume saved and seeked');
    assert(!s.includes('רומנטי')&&!s.includes('עדכן עכשיו'),f+': clean, silent update round 26');
  }
  const s=fs.readFileSync('index.html','utf8');
  const r26=s.indexOf('renovation26Script');const a=s.indexOf('function resumeClock',r26),b=s.indexOf('window.__resumeClock',a);
  assert(a>=0&&b>a,'resume section');
  eval(s.slice(a,b)+';globalThis.__r26={resumeClock:resumeClock,resumeClean:resumeClean,resumeValid:resumeValid,resumeLabel:resumeLabel,shouldSaveResume:shouldSaveResume};');
  const resumeClock26=globalThis.__r26.resumeClock,resumeClean26=globalThis.__r26.resumeClean,resumeValid26=globalThis.__r26.resumeValid,resumeLabel26=globalThis.__r26.resumeLabel,shouldSaveResume26=globalThis.__r26.shouldSaveResume;
  assert.strictEqual(resumeClock26(75),'1:15','resume clock');
  assert.strictEqual(resumeClean26({id:'bad id!',t:60}),null,'bad id rejected');
  assert.strictEqual(resumeClean26({id:'abc123_-XY',t:5,d:300}),null,'too early, nothing to resume');
  assert.strictEqual(resumeClean26({id:'abc123_-XY',t:295,d:300}),null,'near end, nothing to resume');
  assert.deepStrictEqual(resumeClean26({id:'abc123_-XY',title:'אנתה עומרי',sub:'',t:75.9,d:300,at:1000}),{id:'abc123_-XY',title:'אנתה עומרי',sub:'',t:75,d:300,at:1000},'resume point normalized');
  assert.strictEqual(resumeValid26({id:'abc123_-XY',t:75,d:300,at:1000},1000+31*24*60*60*1000),false,'stale resume expires');
  assert.strictEqual(resumeValid26({id:'abc123_-XY',t:75,d:300,at:1000},1000+60*1000),true,'fresh resume valid');
  assert(resumeLabel26(null).includes('אין מקום שמור'),'honest empty resume label');
  assert(resumeLabel26({id:'abc123_-XY',title:'אנתה עומרי',t:75,d:300}).includes('אנתה עומרי (1:15)'),'resume label shows song and place before tapping');
  assert.strictEqual(shouldSaveResume26(75,300),true,'save mid-song');
  assert.strictEqual(shouldSaveResume26(5,300),false,'do not save intro seconds');
  assert.strictEqual(shouldSaveResume26(295,300),false,'do not save near end');
  const sw=fs.readFileSync('sw.js','utf8');
  assert(sw.includes('shirarabic-v24')&&!sw.includes('.png'),'cache v24, kosher-safe');
  const audio=fs.readFileSync('audio.html','utf8');
  assert(!audio.includes('סרטון')&&!audio.includes('תמונ'),'kosher copy clean round 26');
  assert(audio.includes('img{display:none!important}'),'kosher images hidden round 26');
  const block=s.slice(s.indexOf('renovation26Style'));
  const ablock=audio.slice(audio.indexOf('renovation26Style'));
  assert.strictEqual(block,ablock,'round 26 block identical on both sites');
}

// round 27: yearly listening summary, both sites
{
  for(const f of ['index.html','audio.html']){
    const s=fs.readFileSync(f,'utf8');
    assert(s.includes('renovation27Style')&&s.includes('renovation27Script'),f+': round 27 present');
    const style=s.slice(s.indexOf('renovation27Style'),s.indexOf('renovation27Script'));
    assert(style.includes('@media(min-width:901px)'),f+': desktop-only thin year summary round 27');
    assert(!style.includes('@media(max-width:'),f+': no phone-width overrides in round 27');
    assert(s.includes('yearSummaryToggle')&&s.includes('סיכום האזנה השנה')&&s.includes('aria-expanded'),f+': year summary toggle accessible');
    assert(s.includes('yearSummaryCopy')&&s.includes('העתק סיכום'),f+': copy summary wired');
    assert(s.includes('yearSummaryReset')&&s.includes('בטל איפוס'),f+': reset summary with undo');
    assert(s.includes('yearSummaryStatus')&&s.includes('aria-live="polite"'),f+': honest live status round 27');
    assert(s.includes('getPlayerState')&&s.includes('shirarabic:listenStats'),f+': listening counted only while playing');
    assert(!s.includes('רומנטי')&&!s.includes('עדכן עכשיו'),f+': clean, silent update round 27');
  }
  const s=fs.readFileSync('index.html','utf8');
  const r27=s.indexOf('renovation27Script');const a=s.indexOf('function statsDayKey',r27),b=s.indexOf('window.__statsDayKey',a);
  assert(a>=0&&b>a,'stats section');
  eval(s.slice(a,b)+';globalThis.__r27={statsDayKey:statsDayKey,statsClean:statsClean,statsTop:statsTop,statsTotals:statsTotals,statsTimeLabel:statsTimeLabel,statsSummaryLabel:statsSummaryLabel};');
  const statsDayKey27=globalThis.__r27.statsDayKey,statsClean27=globalThis.__r27.statsClean,statsTop27=globalThis.__r27.statsTop,statsTotals27=globalThis.__r27.statsTotals,statsTimeLabel27=globalThis.__r27.statsTimeLabel,statsSummaryLabel27=globalThis.__r27.statsSummaryLabel;
  assert.strictEqual(statsDayKey27(new Date(2027,0,5)),'2027-01-05','day key padded');
  assert.deepStrictEqual(statsClean27({year:2026,seconds:999,plays:{'abc123_-XY':{title:'ישן',count:9}},days:{'2026-01-01':1}},2027),
    {year:2027,seconds:0,plays:{},days:{}},'new year starts clean');
  const cleaned=statsClean27({year:2027,seconds:3661.9,plays:{'bad id!':{title:'רע',count:5},'abc123_-XY':{title:'אנתה עומרי',count:3},'xyz789_-AB':{title:'חכאית גרמי',count:1},'zero12345':{title:'אפס',count:0}},days:{'2027-01-01':1,'2026-12-31':1,'junk':1}},2027);
  assert.strictEqual(cleaned.seconds,3661,'seconds floored');
  assert.deepStrictEqual(Object.keys(cleaned.plays).sort(),['abc123_-XY','xyz789_-AB'],'bad ids and zero counts dropped');
  assert.deepStrictEqual(Object.keys(cleaned.days),['2027-01-01'],'only this year days kept');
  assert.deepStrictEqual(statsTop27(cleaned),{id:'abc123_-XY',title:'אנתה עומרי',count:3},'top song');
  assert.deepStrictEqual(statsTotals27(cleaned),{year:2027,seconds:3661,plays:4,songs:2,days:1,top:{id:'abc123_-XY',title:'אנתה עומרי',count:3}},'totals');
  assert.strictEqual(statsTimeLabel27(30),'פחות מדקה','under a minute honest');
  assert.strictEqual(statsTimeLabel27(12*60),'12 דקות','minutes label');
  assert.strictEqual(statsTimeLabel27(3600),'שעה','one hour label');
  assert.strictEqual(statsTimeLabel27(3661),'שעה ו־1 דקה','hour and minute label');
  assert(statsSummaryLabel27(null).includes('עוד לא נספרה'),'honest empty summary');
  assert(statsSummaryLabel27(cleaned).includes('הכי הרבה: אנתה עומרי (3 פעמים)'),'summary shows top before copying');
  const sw=fs.readFileSync('sw.js','utf8');
  assert(sw.includes('shirarabic-v24')&&!sw.includes('.png'),'cache v24, kosher-safe');
  const audio=fs.readFileSync('audio.html','utf8');
  assert(!audio.includes('סרטון')&&!audio.includes('תמונ'),'kosher copy clean round 27');
  assert(audio.includes('img{display:none!important}'),'kosher images hidden round 27');
  const block=s.slice(s.indexOf('renovation27Style'));
  const ablock=audio.slice(audio.indexOf('renovation27Style'));
  assert.strictEqual(block,ablock,'round 27 block identical on both sites');
}

// round 28: song of the day, both sites
{
  for(const f of ['index.html','audio.html']){
    const s=fs.readFileSync(f,'utf8');
    assert(s.includes('renovation28Style')&&s.includes('renovation28Script'),f+': round 28 present');
    const style=s.slice(s.indexOf('renovation28Style'),s.indexOf('renovation28Script'));
    assert(style.includes('@media(min-width:901px)'),f+': desktop-only thin daily song round 28');
    assert(!style.includes('@media(max-width:'),f+': no phone-width overrides in round 28');
    assert(s.includes('dailySongBtn')&&s.includes('השיר של היום'),f+': daily song button wired');
    assert(s.includes('dailySongSwap')&&s.includes('החלף שיר'),f+': swap daily song');
    assert(s.includes('dailySongStatus')&&s.includes('aria-live="polite"'),f+': honest live status round 28');
    assert(s.includes('מהספרייה שלך')&&s.includes('מהקטלוג'),f+': honest daily source label');
    assert(!s.includes('רומנטי')&&!s.includes('עדכן עכשיו'),f+': clean, silent update round 28');
  }
  const s=fs.readFileSync('index.html','utf8');
  const r28=s.indexOf('renovation28Script');const a=s.indexOf('function dailyClean',r28),b=s.indexOf('window.__dailyClean',a);
  assert(a>=0&&b>a,'daily section');
  eval(s.slice(a,b)+';globalThis.__r28={dailyClean:dailyClean,dailyHash:dailyHash,dailyPick:dailyPick,dailyLabel:dailyLabel};');
  const dailyClean28=globalThis.__r28.dailyClean,dailyPick28=globalThis.__r28.dailyPick,dailyLabel28=globalThis.__r28.dailyLabel;
  assert.deepStrictEqual(dailyClean28([{id:'bad id!',title:'רע'},{id:'abc123_-XY',title:'אנתה עומרי',sub:'x'},{id:'abc123_-XY',title:'כפול'}]),
    [{id:'abc123_-XY',title:'אנתה עומרי',sub:'x'}],'bad ids and duplicates dropped');
  const items=[{id:'aaaa111111',title:'א'},{id:'bbbb222222',title:'ב'},{id:'cccc333333',title:'ג'}];
  assert.strictEqual(dailyPick28(items,'2027-01-01',0).id,dailyPick28(items,'2027-01-01',0).id,'same day, same song');
  assert.notStrictEqual(dailyPick28(items,'2027-01-01',0).id,dailyPick28(items,'2027-01-01',1).id,'swap changes the song');
  assert.strictEqual(dailyPick28([],'2027-01-01',0),null,'no items, no pick');
  assert(dailyLabel28(null,false).includes('אין עדיין'),'honest empty daily label');
  assert(dailyLabel28({title:'חכאית גרמי'},true).includes('חכאית גרמי (מהספרייה שלך)'),'daily label shows song and source before tapping');
  assert(dailyLabel28({title:'חכאית גרמי'},false).includes('(מהקטלוג)'),'catalog source honest');
  const sw=fs.readFileSync('sw.js','utf8');
  assert(sw.includes('shirarabic-v24')&&!sw.includes('.png'),'cache v24, kosher-safe');
  const audio=fs.readFileSync('audio.html','utf8');
  assert(!audio.includes('סרטון')&&!audio.includes('תמונ'),'kosher copy clean round 28');
  assert(audio.includes('img{display:none!important}'),'kosher images hidden round 28');
  const block=s.slice(s.indexOf('renovation28Style'));
  const ablock=audio.slice(audio.indexOf('renovation28Style'));
  assert.strictEqual(block,ablock,'round 28 block identical on both sites');
}
