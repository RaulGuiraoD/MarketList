// Guarda la app completa en el móvil para que se abra sin cobertura.
// Al compilar, Gradle sustituye los dos valores siguientes (ver webApp/build.gradle.kts).
const VERSION = 'b273ec3f9c9a';
const ARCHIVOS = ['./', '4e5f963df088dd72167d.wasm', '6c56c39d16176f79727d.wasm', 'apple-touch-icon.png', 'composeResources/marketlist.recursos/drawable/ic_archivo.xml', 'composeResources/marketlist.recursos/drawable/ic_atras.xml', 'composeResources/marketlist.recursos/drawable/ic_aviso.xml', 'composeResources/marketlist.recursos/drawable/ic_borrar.xml', 'composeResources/marketlist.recursos/drawable/ic_buscar.xml', 'composeResources/marketlist.recursos/drawable/ic_caja.xml', 'composeResources/marketlist.recursos/drawable/ic_camara.xml', 'composeResources/marketlist.recursos/drawable/ic_cambiar.xml', 'composeResources/marketlist.recursos/drawable/ic_cantidad.xml', 'composeResources/marketlist.recursos/drawable/ic_cerrar.xml', 'composeResources/marketlist.recursos/drawable/ic_circulo.xml', 'composeResources/marketlist.recursos/drawable/ic_desplegar.xml', 'composeResources/marketlist.recursos/drawable/ic_editar.xml', 'composeResources/marketlist.recursos/drawable/ic_estadisticas.xml', 'composeResources/marketlist.recursos/drawable/ic_estrellas.xml', 'composeResources/marketlist.recursos/drawable/ic_grafica.xml', 'composeResources/marketlist.recursos/drawable/ic_hecho.xml', 'composeResources/marketlist.recursos/drawable/ic_historial.xml', 'composeResources/marketlist.recursos/drawable/ic_inicio.xml', 'composeResources/marketlist.recursos/drawable/ic_magia.xml', 'composeResources/marketlist.recursos/drawable/ic_mas.xml', 'composeResources/marketlist.recursos/drawable/ic_ordenar.xml', 'composeResources/marketlist.recursos/drawable/ic_papelera.xml', 'composeResources/marketlist.recursos/drawable/ic_perfil.xml', 'composeResources/marketlist.recursos/drawable/ic_productos.xml', 'composeResources/marketlist.recursos/drawable/ic_recientes.xml', 'composeResources/marketlist.recursos/drawable/ic_reloj.xml', 'composeResources/marketlist.recursos/drawable/ic_restar.xml', 'composeResources/marketlist.recursos/drawable/ic_seleccionar.xml', 'composeResources/marketlist.recursos/drawable/ic_siguiente.xml', 'composeResources/marketlist.recursos/drawable/ic_sonrisa.xml', 'composeResources/marketlist.recursos/drawable/ic_sumar.xml', 'composeResources/marketlist.recursos/drawable/ic_tienda.xml', 'composeResources/marketlist.recursos/drawable/ic_tiendas.xml', 'composeResources/marketlist.recursos/drawable/ic_vacio.xml', 'composeResources/marketlist.recursos/drawable/ic_zonas.xml', 'composeResources/marketlist.recursos/drawable/logo.png', 'composeResources/marketlist.recursos/font/outfit_negrita.ttf', 'composeResources/marketlist.recursos/font/outfit_normal.ttf', 'composeResources/marketlist.recursos/font/outfit_semi.ttf', 'icono-192.png', 'icono-512.png', 'index.html', 'manifest.webmanifest', 'marketlist.js'];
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
