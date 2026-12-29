/* Transliteration tests. Run: node tests/transliteration.test.js
   Extracts the Arabic->Hebrew section from index.html (the site is a
   single file) and checks sung-pronunciation cases. */
const fs = require('fs');
const path = require('path');
const html = fs.readFileSync(path.join(__dirname, '..', 'index.html'), 'utf8');
const start = html.indexOf('var AR2HE');
const end = html.indexOf('/* ============ Hebrew');
if (start < 0 || end < 0) { console.error('transliteration section not found'); process.exit(1); }
eval(html.slice(start, end));

const cases = [
  // sun-letter assimilation (ال is sung without the ل)
  ['الشمس', 'אשמס'],
  ['السلام عليكم', 'אסלאם עליכום'],
  ['الشجرة الكبيرة', 'אשג׳רה אלכבירה'],
  ['والشمس', 'ואשמס'],
  ['بالشمس', 'באשמס'],
  ['للشمس', 'לאשמס'],
  ['للناس', 'לאנאס'],
  ['والله', 'ואללה'],
  ['بالليل', 'באלליל'],
  ['الليل', 'אלליל'],
  ['النيل', 'אניל'],
  ['الدنيا', 'אדוניא'],
  // moon letters keep the ل
  ['القمر', 'אלקמר'],
  ['القلب', 'אלקלב'],
  ['البحر', 'אלבחר'],
  // not the article
  ['التي', 'אילתי'],
  ['الآن', 'אלאן'],
  ['التقى', 'אלתקא'],
  // tanwin, written and vocalised
  ['كثيرا', 'כת׳ירן'],
  ['دائما', 'דאאמן'],
  ['كتابٌ', 'כתאבון'],
  ['أهلا وسهلا', 'אהלן וסהלן'],
  // dad and za as sung: dalet and zayin, not traditional geresh forms
  ['الماضي', 'אלמאדי'],
  ['ظاهر', 'זאהר'],
  ['ضوء', 'דוא'],
  ['حافظ', 'חאפז'],
  // dialect / sung vocabulary
  ['بحبك', 'בחיבך'],
  ['أحبك', 'אוחיבך'],
  ['عايز أقولك', 'עאיז אקולך'],
  ['بدي شوفك', 'בדי שופך'],
  ['هلق رايح', 'הלק ראיח'],
  ['كتير بحبك', 'כתיר בחיבך'],
  ['عندك', '\u05e2\u05e0\u05d3\u05da'],
  // dictionary classics stay put
  ['أم كلثوم', 'אום כולת׳ום'],
  ['إنت عمري', 'אינתה עומרי'],
  ['فيروز', 'פיירוז'],
  ['يا حبيبي', 'יא חביבי'],
  // vocalised input: shadda doubles, short vowels are not written
  ['الشَّمْس', 'אשמס'],
  ['نَجَّار', 'נג׳ג׳אר'],
];

let failed = 0;
for (const [ar, expected] of cases) {
  const got = arabicToHebrew(ar);
  if (got !== expected) {
    failed++;
    console.error(`FAIL ${ar}: got "${got}", expected "${expected}"`);
  }
}
if (failed) { console.error(`${failed}/${cases.length} failed`); process.exit(1); }
console.log(`all ${cases.length} transliteration cases passed`);
