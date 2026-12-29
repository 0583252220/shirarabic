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
  // Iraqi / Gulf / Maghrebi / Egyptian / Levantine as sung + music terms
  ['شلونك يا عيني هسه وينك', 'שלונך יא עיני הסה וינך'],
  ['وايد مشتاق لك يا هلا', 'וואיד משתאק לך יא הלא'],
  ['بزاف كنبغي نسمعك دابا', 'בזאף כנבע׳י נסמעך דאבא'],
  ['ازيك عامل ايه اخبارك', 'איזייך עאמל איה אח׳בארך'],
  ['عنجد منيح كتير يلا', 'ענג׳ד מניח כתיר יאללה'],
  ['السلام عليكم صباح النور', 'אסלאם עליכום צבאח אנור'],
  ['يا مطرب غني تقسيم عود', 'יא מוטרב ע׳ני תקסים עוד'],
  ['شوكت تجي باجر', 'שוקת תיג׳י באצ׳ר'],
  ['على مهلك شوي شوي', 'עלא מהלך שווי שווי'],
  ['رمضان كريم عيد مبارك', 'רמדאן כרים עיד מובארכ'],
  ['ما قصرت تسلم يا غالي', 'מא קסרת תיסלם יא ע׳אלי'],
  ['هلا والله حياك الله', 'הלא ואללה חייאך אללה'],
  ['شنو هذا كلش زين', 'שנו האדא כליש זין'],
  ['ماكو احد هسه', 'מאכו אחאד הסה'],
  ['صافي واخا مزيان', 'צאפי וואח׳א מזיאן'],
  ['نفسي اشوفك بكره', 'נפسي אשופך בוכרה'],
  ['اعطني الناي وغني فالغنا سر الوجود', 'אעטיני אנאי וע׳ני פאלע׳ינא סיר אלווג׳וד'],
  ['يا ليل الصب متى غده', 'יא ליל אסב מאתא ע׳אדוהו'],
  ['الدنيا ربيع والجو بديع', 'אדוניא ראביע ואלג׳או באדיע'],
  ['انا اللي استاهل كل اللي يجرالي', 'אנא איללי אסתאהיל כול איללי יגראלי'],
  // maqamat, Iraqi da-, Egyptian past negation, Maghrebi/Gulf/Levantine
  ['مقام حجاز على العود', 'מקאם חג׳אז עלא אלעוד'],
  ['مقام نهاوند ومقام راست', 'מקאם נהאוונד ומקאם ראסת'],
  ['مقام صبا وكمان وايقاع', 'מקאם צבא וכמאן ואיקאע'],
  ['دا يغني على مهله', 'דא יע׳ני עלא מהלו'],
  ['ما عرفتش اقول ايه', 'מא עריפתש אקול איה'],
  ['ما كنبغيش ننساك', 'מא כנבע׳יש ננסאך'],
  ['ابي اشوفك يا غالي', 'אבי אשופך יא ע׳אלי'],
  ['بدي اياك جنبي', 'בדי איאך ג׳נבי'],
  ['عم بغني وانت سامعني', 'עאם בע׳ני ואינתה סאמעני'],
  ['عايز اشوفك دلوقتي', 'עאיז אשופך דילוקתי'],
  ['الله يعطيك العافية', 'אללה יעטיך אלעאפיה'],
  ['يا ليت الزمان يرجع', 'יא לית אזמאן ירג׳ע'],
  ['تكفى لا تروح', 'תכפא לא תרוח'],
  ['ضفة النهر وجزيرة بعيدة', 'דפת אנהר וג׳זירה בעידה'],
  // Palestinian/Jordanian, Sudanese, Yemeni, Maghrebi, classical
  ['هسا جاي بدنا نشوفك', 'הסא ג׳אי בדנא נשופך'],
  ['داير اشوفك يا زول', 'דאיר אשופך יא זול'],
  ['اشتي اشوفك في صنعاء', 'אשתי אשופך פי צנעא'],
  ['برشا نحبك يعيشك', 'ברשה נחיבך יעישך'],
  ['هلبا نحبك باهي', 'הלבא נחיבך באהי'],
  ['كيف حالك شو اسمك من وين', 'כיף חאלך שו אסמך מן וין'],
  ['سامحني لا تزعل ابقى معي', 'סאמחני לא תזעל אבקא מעי'],
  ['يلا بينا مش هيك عشان هيك', 'יאללה בינא מש היך עאשאן היך'],
  // more sung lines: Egyptian, Levantine, Gulf, Maghrebi, dad/za as sung
  ['ألف ليلة وليلة', 'אלף ליילה וליילה'],
  ['على بالي', 'עלא באלי'],
  ['أنا في انتظارك', 'אנא פי אינתזארכ'],
  ['يا حبيبي تعالى الحقني', 'יא חביבי תעאל אילחקני'],
  ['لسه فاكر', 'ליסה פאכר'],
  ['يا ريتك معايا', 'יא ריתך מעאיא'],
  ['مش قادر انسى', 'מש קאדר אנסא'],
  ['خليك معايا', 'ח׳ליך מעאיא'],
  ['يا غايب عني', 'יא ע׳איב עני'],
  ['نامت عيوني', 'נאמת עיוני'],
  ['ضاع عمري', 'דאע עומרי'],
  ['ظلموني الناس', 'זלמוני אנאס'],
  ['يا بعد عمري', 'יא בעד עומרי'],
  ['يا هلا بالغالي', 'יא הלא באלע׳אלי'],
  ['يا الزين نبغيك', 'יא אזין נבע׳יך'],
  ['دخيلك يا قمرنا', 'דח׳ילך יא קמרנא'],
  ['وحيد في الدنيا', 'וחיד פי אדוניא'],
  ['نسيت النوم', 'נסית אנום'],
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
// dialect profile: Egyptian jeem is sung as gimel, default keeps geresh
if (arabicToHebrew('جمال يا جميل') !== 'ג׳מאל יא ג׳מיל') { failed++; console.error('FAIL dialect default'); }
if (arabicToHebrew('جمال يا جميل', 'egyptian') !== 'גמאל יא גמיל') { failed++; console.error('FAIL dialect egyptian'); }
if (arabicToHebrew('جايلك بكره', 'egyptian') !== 'גאילך בוכרה') { failed++; console.error('FAIL dialect egyptian line'); }
setTranslitDialect('egyptian');
if (arabicToHebrew('جمال') !== 'גמאל') { failed++; console.error('FAIL dialect global'); }
setTranslitDialect('');
if (arabicToHebrew('جمال') !== 'ג׳מאל') { failed++; console.error('FAIL dialect reset'); }
// personal correction wins everywhere, clearing restores the engine
setTranslitOverride('بحبش', 'בחיבשש');
if (arabicToHebrew('بحبش') !== 'בחיבשש') { failed++; console.error('FAIL override'); }
setTranslitOverride('بحبش', '');
if (arabicToHebrew('بحبش') !== 'בחיבש') { failed++; console.error('FAIL override clear'); }
// coverage: dictionary/phrase words known, letter-rule words listed for fixing
const covFull = transliterationCoverage('السلام عليكم صباح النور');
if (covFull.percent !== 100 || covFull.unknown.length) { failed++; console.error('FAIL coverage full', covFull); }
const covPart = transliterationCoverage('حبيبي بلبلة');
if (covPart.total !== 2 || covPart.known !== 1 || covPart.unknown[0] !== 'بلبلة') { failed++; console.error('FAIL coverage partial', covPart); }
setTranslitOverride('بلبلة', 'בולבולה');
if (transliterationCoverage('حبيبي بلبلة').percent !== 100) { failed++; console.error('FAIL coverage after fix'); }
setTranslitOverride('بلبلة', '');
if (failed) { console.error(`${failed} failed`); process.exit(1); }
console.log(`all ${cases.length} transliteration cases passed on both sites`);
