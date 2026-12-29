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
  ['والشمس', 'ושמס'],
  ['بالشمس', 'בשמס'],
  ['للشمس', 'לשמס'],
  ['للناس', 'לנאס'],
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
  // construct state: ة is sung as ת before ال, but not after a definite noun
  ['مدرسة المدينة', 'מדרסת אלמדינה'],
  ['بشرة خير', 'בושרת ח׳יר'],
  ['قارئة الفنجان', 'קאריאת אלפנג׳אן'],
  // pronoun suffixes as sung
  ['كتابه', 'כתאבו'],
  ['قلبه', 'קלבו'],
  ['حياتك', 'חייאתך'],
  ['عينيها', 'עיניהא'],
  ['وحبيبي', 'וחביבי'],
  ['بالحب', 'באלחוב'],
  // silent alif after waw al-jamaa
  ['كتبوا', 'כתבו'],
  ['راحوا', 'ראחו'],
  // vocalised: damma/kasra restored, final fatha sung
  ['كِتَابُهُ', 'כתאבו'],
  ['مَدْرَسَة', 'מדרסה'],
  // real song lines across dialects
  ['نسم علينا الهوى', 'נסם עלינא אלהווא'],
  ['إنت عمري', 'אינתה עומרי'],
  ['رجعوني عينيك لأيامي اللي راحوا', 'רג׳עוני עיניך לאיאמי איללי ראחו'],
  ['كيفك إنت', 'כיפך אינתה'],
  ['عايز أقولك', 'עאיז אקולך'],
  // vowel restoration + dialect lines (Fairuz / Umm Kulthum / Gulf / Levant)
  ['حبيبي يا نور العين يا ساكن خيالي', 'חביבי יא נור אלעין יא סאכן ח׳יאלי'],
  ['زوروني كل سنة مرة', 'זורוני כול סנה מרה'],
  ['بكتب اسمك يا حبيبي عالحور العتيق', 'בכתב אסמך יא חביבי עלחור אלעתיק'],
  ['يا مال الشام يالله يا مالي', 'יא מאל אשאם יאללה יא מאלי'],
  ['زيديني عشقا زيديني', 'זידיני עשקן זידיני'],
  ['نحنا والقمر جيران', 'נחנא ואלקמר ג׳יראן'],
  ['ليالي الشمال الحزينة', 'ליאלי אשמאל אלחזינה'],
  ['يا غايب ليش ما تسأل', 'יא ע׳איב ליש מא תסאל'],
  ['مشتاق لك يا حبيبي', 'משתאק לך יא חביבי'],
  ['القلب يعشق كل جميل', 'אלקלב יעשק כול ג׳מיל'],
  ['فات المعاد', 'פאת אלמעאד'],
  ['أمل حياتي يا حب غالي', 'אמל חייאתי יא חוב ע׳אלי'],
  ['إن شاء الله', 'אינשאללה'],
  ['الحمد لله', 'אלחמד ליללה'],
  // phrases sung as one unit + sung dialect forms from real lines
  ['ما شاء الله', 'מאשאללה'],
  ['بسم الله', 'ביסמיללה'],
  ['يا ليل يا عين', 'יא ליל יא עין'],
  ['تملي معاك ولو حتى بعيد عني', 'תמלי מעאך ולו חתא בעיד עני'],
  ['في قلبي هواك', 'פי קלבי הוואך'],
  ['أنا بحبك قوي', 'אנא בחיבך אווי'],
  ['ما بعرف شو بدك', 'מא בעארף שו בדך'],
  ['ليش هيك عم تعمل', 'ליש היך עאם תעמל'],
  ['قلبي بيوجعني', 'קלבי ביווג׳עני'],
  ['مش قادر أنساك', 'מש קאדר אנסאך'],
  ['الليلة دي ليلة حلوة', 'אללילה די ליילה חילווה'],
  ['صوتك بيصحيني', 'צוותך ביצחיני'],
  ['الشوق قتلني', 'אשוק קתלני'],
  ['من يوم ما غبت عني', 'מן יום מא ע׳יבת עני'],
  ['حبك ساكن في قلبي', 'חובך סאכן פי קלבי'],
  ['لسه فاكرك', 'ליסה פאכרך'],
  ['احنا الليلة سوا', 'איחנא אללילה סווא'],
  ['خليك جنبي', 'ח׳ליך ג׳נבי'],
  ['ما تخافش مني', 'מא תח׳אפש מני'],
  ['تعالى ننسى اللي فات', 'תעאל ננסא איללי פאת'],
  ['يا حبيبي يا نور العين', 'יא חביבי יא נור אלעין'],
  ['صباح الخير', 'צבאח אלח׳יר'],
  ['الله يخليك', 'אללה יח׳ליך'],
  ['مشتاقلك يا حبيبي', 'משתאקלך יא חביבי'],
  ['عيونك بحر وأنا غرقان', 'עיונך בחר ואנא ע׳רקאן'],
  // dialect negation ما...ش, future ها/حا, present-tense sung vowel
  ['ما بحبش حد غيرك', 'מא בחיבש חד ע׳ירך'],
  ['مابحبش', 'מאבחיבש'],
  ['مش قادر انساك', 'מש קאדר אנסאך'],
  ['هروح وارجعلك تاني', 'הארוח וארג׳עלך תאני'],
  ['حشوفك بكره', 'חאשופך בוכרה'],
  ['بتحب وبيقول وبنشوف', 'בתחיב וביקול ובנשוף'],
  ['عشانك انت بس', 'עאשאנך אינתה בס'],
  ['دلوقتي لسه بدري', 'דילוקתי ליסה בדרי'],
  ['وحشتني اوي', 'וחשתני אווי'],
  ['صوتك وهوا الليل', 'צוותך והאווא אלליל'],
];

let failed = 0;
for (const [ar, expected] of cases) {
  const got = arabicToHebrew(ar);
  if (got !== expected) {
    failed++;
    console.error(`FAIL index ${ar}: got "${got}", expected "${expected}"`);
  }
}
// the kosher audio site must run the identical engine
const audio = fs.readFileSync(path.join(__dirname, '..', 'audio.html'), 'utf8');
const aStart = audio.indexOf('var AR2HE');
const aEnd = audio.indexOf('/* ============ Hebrew');
if (aStart < 0 || aEnd < 0) { console.error('audio transliteration section not found'); process.exit(1); }
eval(audio.slice(aStart, aEnd));
for (const [ar, expected] of cases) {
  const got = arabicToHebrew(ar);
  if (got !== expected) {
    failed++;
    console.error(`FAIL audio ${ar}: got "${got}", expected "${expected}"`);
  }
}
// personal correction wins everywhere, clearing restores the engine
setTranslitOverride('بحبش', 'בחיבשש');
if (arabicToHebrew('بحبش') !== 'בחיבשש') { failed++; console.error('FAIL override'); }
setTranslitOverride('بحبش', '');
if (arabicToHebrew('بحبش') !== 'בחיבש') { failed++; console.error('FAIL override clear'); }
if (failed) { console.error(`${failed} failed`); process.exit(1); }
console.log(`all ${cases.length} transliteration cases passed on both sites`);
