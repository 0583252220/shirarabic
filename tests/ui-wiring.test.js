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
  assert(s.includes('function searchQueryVariants')&&s.includes('searchQueryVariants(ar, raw)'),f+': search variants');
}
const audio=fs.readFileSync('audio.html','utf8');
for(const w of ['תמונה','תמונות','וידאו','סרטון']) assert(!audio.includes(w),'audio mentions '+w);
const sw=fs.readFileSync('sw.js','utf8');
assert(sw.includes('shirarabic-v3')&&sw.includes('./audio.html'),'sw caches audio separately');
console.log('all ui-wiring cases passed');
