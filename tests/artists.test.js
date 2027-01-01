// All 42 artists have a landing page: photo, both players, sitemap entry.
const fs=require('fs'),assert=require('assert');
const s=fs.readFileSync('index.html','utf8');
const blocks=[...s.matchAll(/var ARTIST_INFO=\[([\s\S]*?)\n\];/g)];
const rows=[...blocks[blocks.length-1][1].matchAll(/\["([^"]+)","([^"]+)","([^"]+)","([^"]+)"\]/g)];
assert.strictEqual(rows.length,42,'42 artists in catalog');
const sm=fs.readFileSync('sitemap.xml','utf8');
for(const [,he,ar,slug] of rows){
  const p='artists/'+slug+'.html';
  assert(fs.existsSync(p),p+' exists');
  assert(fs.existsSync('images/artists/'+slug+'.webp'),slug+' photo exists');
  const h=fs.readFileSync(p,'utf8');
  assert(h.includes(he)&&h.includes(ar),slug+' names');
  assert(h.includes('../?q=')&&h.includes('../audio.html?q='),slug+' links both sites');
  assert(h.includes('rel="canonical"'),slug+' canonical');
  assert(sm.includes('/artists/'+slug+'.html'),slug+' in sitemap');
}
assert.strictEqual((sm.match(/<url>/g)||[]).length,43,'sitemap: home + 42 artists');
console.log('all artist-page cases passed');
