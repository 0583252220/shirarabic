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
if (failures) { console.error(failures + ' failures'); process.exit(1); }
console.log('all lyrics/search cases passed');
