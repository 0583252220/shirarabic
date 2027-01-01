/* Search + automatic-lyrics tests. Run: node tests/lyrics-search.test.js
   Extracts the relevant sections from index.html (single-file site). */
const fs = require('fs');
const path = require('path');
const html = fs.readFileSync(path.join(__dirname, '..', 'index.html'), 'utf8');
function section(from, to) {
  const a = html.indexOf(from), b = html.indexOf(to, a);
  if (a < 0 || b < 0) { console.error('section not found:', from); process.exit(1); }
  return html.slice(a, b);
}
global.ARTIST_INFO = [
  ['פיירוז', 'فيروز', 'fairuz', ''],
  ['עמרו דיאב', 'عمرو دياب', 'amr-diab', ''],
];
eval(section('var AR2HE', '/* ============ Hebrew'));
eval(section('/* ============ Automatic lyrics', '/* singer photo data'));
eval(section('/* ============ Live search', '/* ============ Automatic lyrics'));

let failures = 0;
function check(name, cond) {
  if (!cond) { failures++; console.error('FAIL:', name); }
  else console.log('ok:', name);
}

/* --- YouTube captions: rolling auto-captions collapse, timing kept --- */
const vtt = [
  'WEBVTT', '',
  '00:00:05.000 --> 00:00:07.000', '[موسيقى]', '',
  '00:00:10.000 --> 00:00:12.000', 'تملي معاك', '',
  '00:00:11.000 --> 00:00:14.000', 'تملي معاك ولو حتى بعيد عني', '',
  '00:00:15.000 --> 00:00:18.000', 'في قلبي هواك', '',
  '00:00:15.500 --> 00:00:18.000', 'في قلبي هواك', '',
  '00:00:20.000 --> 00:00:23.000', '♪ يا حبيبي يا نور العين ♪', '',
].join('\n');
const caps = parseCaptions(vtt);
check('captions: annotations dropped', caps.every(c => c.ar.indexOf('موسيقى') < 0));
check('captions: rolling duplicate collapsed to longest line',
  caps.length === 3 && caps[0].ar === 'تملي معاك ولو حتى بعيد عني' && caps[0].t === 10);
check('captions: exact start times kept', caps[1].t === 15 && caps[2].t === 20);
check('captions: transliteration attached', caps[0].he.indexOf('תמלי') === 0);
check('captions: LRC round-trip', captionsToLrc(caps).indexOf('[00:10]') === 0);

/* --- any artist, listed or not --- */
const unlisted = parseSongTitle('محمد منير - شبابيك');
check('unlisted artist parsed from title',
  unlisted.track === 'شبابيك' && unlisted.artist && unlisted.artist.ar === 'محمد منير');
const qs = lyricsQueries(unlisted);
check('unlisted artist gets Arabic + latinised queries',
  qs.some(q => q.indexOf('محمد منير') >= 0) && qs.some(q => /[a-z]/.test(q)));
const listed = parseSongTitle('عمرو دياب - تملي معاك (Official Video)');
check('known Latin track name queried',
  lyricsQueries(listed).some(q => q.indexOf('Tamally Maak') >= 0));

/* --- wrong song by the right artist is rejected --- */
const arabicLines = Array.from({length: 20}, (_, i) => 'سطر عربي رقم ' + i + ' من الأغنية').join('\n');
check('wrong-song hit rejected',
  scoreLyricsHit({trackName: 'El alem alla', artistName: 'Amr Diab', plainLyrics: arabicLines}, listed) < 0);
check('right-song hit accepted',
  scoreLyricsHit({trackName: 'Tamally Maak', artistName: 'Amr Diab', syncedLyrics: arabicLines}, listed) > 34);

/* --- search: every source merged, duplicates counted once --- */
const state = {ar: 'فيروز', raw: 'פיירוז', results: [], byId: {}};
mergeResults(state, parseSearchItems({items: [
  {url: '/watch?v=aaaaaaaaaaa', title: 'فيروز - كيفك إنت', uploaderName: 'x', duration: 214, views: 100},
  {url: '/watch?v=bbbbbbbbbbb', title: 'فيروز - نسم علينا الهوى', uploaderName: 'y', duration: 180},
]}));
mergeResults(state, parseSearchItems({items: [
  {id: {videoId: 'aaaaaaaaaaa'}, snippet: {title: 'فيروز - كيفك إنت', channelTitle: 'x'}},
  {videoId: 'ccccccccccc', title: 'فيروز - حبيتك بالصيف', author: 'z', lengthSeconds: 200},
]}));
check('search merge de-duplicates across sources',
  state.results.length === 3 && state.byId['aaaaaaaaaaa'].hits === 2);
rankResults(state);
check('search ranking keeps all results', state.results.length === 3);


/* --- lyrics written in the YouTube description --- */
const desc = [
  'اشترك في القناة https://youtube.com/@x', 'كلمات الأغنية:', '',
  'تملي معاك ولو حتى بعيد عني', 'في قلبي هواك تملي معاك',
  'تملي في بالي وفي قلبي ولا بنساك', 'تملي واحشني لو حتى بكون وياك',
  'تملي حبيبي بشتاقلك تملي عينيا تندهلك', 'ولو حواليا كل الكون بكون يا حبيبي محتاجلك',
  '#عمرو_دياب #تملي_معاك', 'Produced by Someone',
].join('\n');
const fromDesc = lyricsFromDescription(desc);
check('description lyrics extracted without links/headings',
  fromDesc.split('\n').length === 6 && fromDesc.indexOf('http') < 0 &&
  fromDesc.indexOf('اشترك') < 0);
check('description without lyrics rejected',
  lyricsFromDescription('اشترك في القناة\nhttps://example.com') === '');

/* --- duration mismatch: a different recording is rejected --- */
check('lyrics from a wholly different length rejected',
  scoreLyricsHit({trackName:'Tamally Maak', artistName:'Amr Diab', duration:1200, syncedLyrics:arabicLines}, listed, 240) < 0);
check('lyrics from a close length accepted',
  scoreLyricsHit({trackName:'Tamally Maak', artistName:'Amr Diab', duration:250, syncedLyrics:arabicLines}, listed, 240) > 34);

/* --- search pagination: each query form keeps its own token --- */
const variantSrc = {kind:'piped', base:'https://x.example', token:'tok123', page:0, query:'فيروز كيفك'};
check('next page uses the source own query form',
  nextPageUrl(variantSrc, variantSrc.query).indexOf(encodeURIComponent('فيروز كيفك')) >= 0 &&
  nextPageUrl(variantSrc, variantSrc.query).indexOf('tok123') >= 0);

/* --- pasted lyrics: LRC fractions, multi-stamp, SRT, metadata --- */
eval(section('function parseLyrics(text){', '$("makeTranslit")'));
const lrc = parseLyrics('[ti:Song]\n[00:10.50]تملي معاك\n[00:20][01:20]في قلبي هواك\nسطر بلا وقت');
check('LRC metadata dropped, fraction kept',
  lrc.length === 4 && lrc[0].t === 11 && lrc[0].ar === 'تملي معاك');
check('LRC multi-stamp expands and sorts',
  lrc[1].t === 20 && lrc[2].t === 80 && lrc[3].t === null);
const srt = parseLyrics('1\n00:00:10,000 --> 00:00:12,000\nتملي معاك\n\n2\n00:00:15,000 --> 00:00:18,000\nفي قلبي هواك');
check('SRT paste keeps timing', srt.length === 2 && srt[0].t === 10 && srt[1].t === 15);

/* --- partly timed lyrics: gaps filled between anchors --- */
global.lines = [
  {ar:'أول سطر', he:'', t:10},
  {ar:'سطر وسط طويل شوية', he:'', t:null},
  {ar:'سطر آخر', he:'', t:null},
  {ar:'آخر سطر', he:'', t:40},
  {ar:'بعد الأخير', he:'', t:null},
];
estimateLineTimes(120);
check('untimed lines interpolated between anchors',
  global.lines[1].t > 10 && global.lines[1].t < global.lines[2].t && global.lines[2].t < 40);
check('trailing untimed line estimated after last anchor',
  global.lines[4].t > 40 && global.lines[4].t <= 120);

/* --- Latin search becomes an Arabic query form --- */
eval(section('var LATIN_KNOWN', '/* ============ Catalog'));
check('latin artist + song to Arabic',
  latinToArabicQuery('fairuz nassam alayna') === 'فيروز نسم علينا');
check('latin known song to Arabic',
  latinToArabicQuery('anta omri') === 'إنت عمري');
check('latin skeleton keeps long vowels',
  latinToArabicQuery('shams') === 'شمس');

/* --- chorus detection: returning block, not adjacent emphasis --- */
const chorusLines = ['مقدمة طويلة هنا','سطر اول من الاغنية','تملي معاك ولو حتى بعيد',
  'في قلبي هواك يا حبيبي','كلام تاني خالص هنا','سطر مختلف تماما الان',
  'تملي معاك ولو حتى بعيد','في قلبي هواك يا حبيبي','نهاية الاغنية هنا'].map(ar => ({ar}));
const ch = detectChorus(chorusLines);
check('chorus block detected', !!ch && ch.start === 2 && ch.length === 2 && ch.starts.length === 2);
check('no chorus in through-composed lines',
  detectChorus(chorusLines.slice(0,6)) === null);

/* --- search: every spelling form is its own query, none lost --- */
const variants = searchQueryVariants('فيروز نسم علينا', 'fairuz nassam alayna');
check('variants keep Arabic, original and Hebrew transliteration',
  variants.includes('فيروز نسم علينا') && variants.includes('fairuz nassam alayna') &&
  variants.includes('פיירוז נסם עלינא'));
check('variants have no duplicates', new Set(variants).size === variants.length);
check('variants include ة written as ه',
  searchQueryVariants('مدرسة المدينة', 'מדרסת אלמדינה').includes('مدرسه المدينه'));
check('variants include hamza-less spelling',
  searchQueryVariants('إنت عمري', 'אינתה עומרי').includes('انت عمري'));

/* --- backup: only this site keys, restore replaces --- */
eval(section('function backupKeyAllowed', '\n(function(){'));
function fakeStorage(init) {
  const m = Object.assign({}, init);
  return {
    get length() { return Object.keys(m).length; },
    key: i => Object.keys(m)[i],
    getItem: k => (k in m ? m[k] : null),
    setItem: (k, v) => { m[k] = String(v); },
    removeItem: k => { delete m[k]; },
    dump: () => m,
  };
}
const srcStore = fakeStorage({'shirarabic:favorites': '[]', 'myWords': '["x"]', 'other-app': 'secret'});
const backup = backupCollect(srcStore);
check('backup collects only site keys',
  backup.app === 'shirarabic' && backup.data['shirarabic:favorites'] === '[]' &&
  !('other-app' in backup.data));
check('backup with foreign key rejected',
  backupValidate({app: 'shirarabic', version: 1, data: {'evil': 'x'}}) === null);
const dstStore = fakeStorage({'shirarabic:favorites': '["old"]', 'shirarabic:stale': '1', 'other-app': 'keep'});
check('backup restore replaces site keys, keeps foreign',
  backupApply(dstStore, backup) === 2 &&
  dstStore.dump()['myWords'] === '["x"]' &&
  !('shirarabic:stale' in dstStore.dump()) &&
  dstStore.dump()['other-app'] === 'keep');

if (failures) { console.error(failures + ' failures'); process.exit(1); }

/* --- renovation: playlists, arabic-only gate, lyric merge --- */
const pl = parseSearchItems({items:[
  {url:'/playlist?list=PL123456789', title:'فريد الأطرش أجمل الأغاني', uploaderName:'قناة'},
  {id:{playlistId:'PL987654321'}, snippet:{title:'Fairuz album', channelTitle:'Fairuz'}},
  {url:'/watch?v=abcdefghijk', title:'فيروز نسم علينا الهوى', uploaderName:'x'}
]});
check('playlists parsed as albums/lists', pl.filter(x=>x.kind==='playlist').length===2 && pl[0].playlistId==='PL123456789');
check('song still parsed', pl.some(x=>x.kind==='song'&&x.id==='abcdefghijk'));
const gateState={ar:'فيروز',raw:'פיירוז',results:[],byId:{}};
mergeResults(gateState,[
  {id:'aaaaaaaaaaa',title:'Stefan Legar - new song',sub:'someone',kind:'song'},
  {id:'bbbbbbbbbbb',title:'فيروز نسم علينا الهوى',sub:'Fairuz',kind:'song'},
  {id:'ccccccccccc',title:'Fairuz Nassam Alayna',sub:'Fairuz',kind:'song'}
]);
check('unrelated non-arabic result rejected', !gateState.byId['aaaaaaaaaaa']);
check('arabic and known-artist results kept', !!gateState.byId['bbbbbbbbbbb'] && !!gateState.byId['ccccccccccc']);
const merged = mergeLyricLines(
  [{ar:'حكاية غرامي حكاية طويلة',he:'חכאית גרמי חכאיה טוילה',t:10},
   {ar:'يا حبيبي قلبي بيدعي لك',he:'יא חביבי קלבי בידעילך',t:60}],
  'حكاية غرامي حكاية طويلة\nبدايتها ذكرى الليالي الجميلة\nوحرماني منها ما بين يوم وليلة\nيا حبيبي قلبي بيدعي لك');
check('lyric sources merged with timing kept', merged.length===4 && merged[0].t===10 && merged[3].t===60 && merged.every(L=>L.t!=null));

console.log('all lyrics/search cases passed');
