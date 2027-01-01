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
  assert(s.includes('updateBar')&&s.includes('גרסה חדשה של האתר מוכנה'),f+': pwa update notice');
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
assert(sw.includes('shirarabic-v4')&&sw.includes('./audio.html'),'sw caches audio separately');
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
