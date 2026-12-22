// Keeps the whole app on the device, so it starts at once and works offline.
// VERSION and FILES are written by `npm run stamp`. Run it after every change, or people keep the old version.
const VERSION = '32a8eeb908bc';
const FILES = ["./","style.css","manifest.webmanifest","js/app.js","js/art.js","js/message.js","js/motion.js","js/pan.js","js/plan.js","js/table.js","js/text.js","fonts/bricolage_700.ttf","fonts/bricolage_800.ttf","icons/apple-touch-icon.png","icons/icon-192.png","icons/icon-512.png","icons/icon-maskable-512.png","icons/icon.svg"];
// caches belong to the whole address, so a second copy in another folder needs names of its own
const PREFIX = `raclucator ${self.registration.scope} `;

self.addEventListener('install', (event) => {
  event.waitUntil((async () => {
    const cache = await caches.open(PREFIX + VERSION);
    await cache.addAll(FILES.map((file) => new Request(file, { cache: 'reload' })));
    await self.skipWaiting();
  })());
});

self.addEventListener('activate', (event) => {
  event.waitUntil((async () => {
    const names = await caches.keys();
    await Promise.all(names.filter((name) => name.startsWith(PREFIX) && name !== PREFIX + VERSION).map((name) => caches.delete(name)));
    await self.clients.claim();
  })());
});

self.addEventListener('fetch', (event) => {
  const { request } = event;
  if (request.method !== 'GET' || !request.url.startsWith(self.registration.scope)) return;
  event.respondWith((async () => {
    const cache = await caches.open(PREFIX + VERSION);
    const hit = await cache.match(request.mode === 'navigate' ? './' : request, { ignoreSearch: true });
    return hit ?? fetch(request);
  })());
});
