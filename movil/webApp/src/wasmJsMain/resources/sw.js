// Guarda la app completa en el móvil para que se abra sin cobertura.
// Al compilar, Gradle sustituye los dos valores siguientes (ver webApp/build.gradle.kts).
const VERSION = '__VERSION__';
const ARCHIVOS = ['__ARCHIVOS__'];
const CACHE = 'marketlist-' + VERSION;

// Versión publicada que se ve en blanco en iOS 27.2. Allí no se puede pulsar "Actualizar", así que se sustituye sola.
const EN_BLANCO = 'marketlist-026b5c402128';

self.addEventListener('install', (evento) => {
    evento.waitUntil((async () => {
        const cache = await caches.open(CACHE);
        await cache.addAll(ARCHIVOS.map((archivo) => new Request(archivo, { cache: 'reload' })));
        if (/iPhone|iPad|Macintosh/.test(navigator.userAgent) && await caches.has(EN_BLANCO)) self.skipWaiting();
    })());
});

// La versión nueva espera a que se cierre la app o a que se pulse "Actualizar".
self.addEventListener('message', (evento) => {
    if (evento.data === 'actualizar') self.skipWaiting();
});

self.addEventListener('activate', (evento) => {
    evento.waitUntil((async () => {
        // Solo las versiones antiguas de esta app: el dominio puede tener otras webs.
        for (const clave of await caches.keys()) {
            if (clave.startsWith('marketlist-') && clave !== CACHE) await caches.delete(clave);
        }
        await self.clients.claim();
    })());
});

self.addEventListener('fetch', (evento) => {
    if (evento.request.method !== 'GET' || !evento.request.url.startsWith(self.registration.scope)) return;
    // Al abrir la app se ignora lo que lleve la dirección detrás; las demás páginas (instalar.html) se sirven tal cual.
    const esLaApp = evento.request.mode === 'navigate' && new URL(evento.request.url).pathname === new URL(self.registration.scope).pathname;
    const buscado = esLaApp ? './' : evento.request;
    evento.respondWith(caches.open(CACHE)
        .then((cache) => cache.match(buscado, { ignoreVary: true }))
        .then((guardado) => guardado || fetch(evento.request)));
});
