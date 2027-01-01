const CACHE="shirarabic-v19";
const CORE=["./","./index.html","./audio.html","./manifest.webmanifest"];
self.addEventListener("install",e=>{
  e.waitUntil(caches.open(CACHE).then(c=>c.addAll(CORE)).then(()=>self.skipWaiting()));
});
self.addEventListener("activate",e=>{
  e.waitUntil(caches.keys()
    .then(ks=>Promise.all(ks.filter(k=>k!==CACHE).map(k=>caches.delete(k))))
    .then(()=>self.clients.claim()));
});
self.addEventListener("message",e=>{
  if(e.data==="skipWaiting")self.skipWaiting();
});
self.addEventListener("fetch",e=>{
  const url=new URL(e.request.url);
  if(e.request.method!=="GET"||url.origin!==location.origin)return;
  if(e.request.mode==="navigate"){
    const page=url.pathname.endsWith("/audio.html")?"./audio.html":"./index.html";
    e.respondWith(fetch(e.request).then(r=>{
      const c=r.clone();
      caches.open(CACHE).then(x=>x.put(page,c));
      return r;
    }).catch(()=>caches.match(page).then(hit=>hit||caches.match("./index.html"))));
    return;
  }
  e.respondWith(caches.match(e.request).then(hit=>{
    const fresh=fetch(e.request).then(r=>{
      if(r.ok){const c=r.clone();caches.open(CACHE).then(x=>x.put(e.request,c));}
      return r;
    }).catch(()=>hit);
    return hit||fresh;
  }));
});
