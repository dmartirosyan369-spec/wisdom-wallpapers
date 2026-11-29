const V='ww-v1';
const CORE=['./','index.html','manifest.webmanifest','icon-192.png','icon-512.png',
  ...Array.from({length:31},(_,i)=>'thumbs/day-'+String(i+1).padStart(2,'0')+'.webp')];
self.addEventListener('install',e=>{e.waitUntil(caches.open(V).then(c=>c.addAll(CORE)).then(()=>self.skipWaiting()))});
self.addEventListener('activate',e=>{e.waitUntil(caches.keys().then(k=>Promise.all(k.filter(x=>x!==V).map(x=>caches.delete(x)))).then(()=>self.clients.claim()))});
self.addEventListener('fetch',e=>{
  const r=e.request; if(r.method!=='GET') return;
  const u=new URL(r.url);
  if(u.origin!==location.origin || u.pathname.endsWith('.zip')) return;
  e.respondWith(caches.match(r).then(hit=>hit||fetch(r).then(res=>{
    if(res.ok){const cp=res.clone();caches.open(V).then(c=>c.put(r,cp));}
    return res;
  }).catch(()=>caches.match('index.html'))));
});
