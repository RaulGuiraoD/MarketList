# MarketList

App de listas de la compra de Raúl Guirao, para su familia y su portfolio. Gratis, sin anuncios ni cuentas. Un solo código en Kotlin con Compose Multiplatform:

- **Android:** APK firmado, publicado en GitHub Releases. No está en Google Play.
- **iPhone:** web instalable (PWA) en GitHub Pages: https://raulguiraod.github.io/MarketList/

La usa su familia a diario: un fallo en `main` les llega en minutos.

## Cómo trabajar con Raúl

- Habla en español, claro y sin jerga innecesaria. Raúl estudia 2º de DAM.
- **Antes de un cambio mediano o grande,** explica el plan en pocas líneas y espera su visto bueno. Lo pequeño y claro, hazlo directamente.
- **Al terminar cada bloque,** resume en corto: qué cambia, qué se ha comprobado, qué no, y qué tiene que hacer él (por ejemplo, aceptar el pull request o probar en su móvil).
- Si algo solo se puede comprobar en un móvil real (iPhone, Android moderno), dilo y explica qué tiene que mirar.

## Git y publicación

- Trabaja siempre en una rama nueva desde `main` actualizado. Commits pequeños o medianos, en español.
- Puedes subir la rama y abrir el pull request. **Nunca fusiones con `main` ni hagas push a `main`:** lo acepta Raúl.
- Al fusionar, GitHub Actions (`.github/workflows/movil.yml`) publica la web en `gh-pages` y, si `versionName` es nueva, el APK en Releases.
- Ramas que no se tocan ni se borran: `gh-pages` (la web publicada) y `web-django` (la versión antigua en Django). Las ramas viejas de actualizaciones se conservan.
- La firma (`firma.properties`, `*.jks`) no se sube nunca, ni se pide ni se pega en el chat. En GitHub está en los secretos `FIRMA_BASE64` y `FIRMA_CLAVE`.

### Sacar una versión de la app

1. Sube `versionCode` y `versionName` en `movil/androidApp/build.gradle.kts`. Es el único sitio del número de versión: la web lo lee de ahí.
2. Escribe las novedades en `movil/NOVEDADES.md`, para la familia: frases cortas, sin tecnicismos, y cómo actualizar.
3. Añade la versión a la tabla de `README.md` y una sección corta en `docs/diseno-app-movil.md` con las decisiones tomadas.
4. Si cambia una pantalla o una función, actualiza también `guia.html` y sus capturas (ver abajo).

Un cambio solo de documentación o de las páginas web no sube la versión.

## Estructura

| Ruta | Qué hay |
|---|---|
| `movil/shared/.../datos/` | Modelo, reglas (`Operaciones.kt`), zonas, nombres, versiones, almacén y repositorio |
| `movil/shared/.../red/` | Sincronización de la familia con Firebase |
| `movil/shared/.../ui/` | Pantallas en Compose |
| `movil/androidApp/` | Arranque en Android y `Actualizador.kt` (descarga e instala versiones nuevas) |
| `movil/webApp/` | Arranque web, `index.html`, `sw.js` (uso sin conexión) e `instalar.html`, `guia.html` y `guia/` |
| `servidor/` | Reglas de seguridad de Firebase y cómo crear la base de datos |
| `docs/` | Diseño y decisiones de cada versión, capturas del README |

## Comandos

Desde `movil/`. En Windows, `.\gradlew.bat` en lugar de `./gradlew`.

```
./gradlew :shared:testAndroidHostTest                  # pruebas: pásalas siempre antes de un commit
./gradlew :androidApp:assembleDebug                    # APK de prueba ("MarketList prueba", se instala aparte)
./gradlew :webApp:wasmJsBrowserDevelopmentRun          # web en el navegador
./gradlew :webApp:wasmJsBrowserDistribution            # web de producción (la que se publica)
```

La compilación web tarda varios minutos y pide bastante memoria.

## Reglas del código

- Código, textos y nombres en español.
- Las reglas de negocio van en `datos/Operaciones.kt` y llevan prueba. Las pantallas no contienen reglas.
- `Datos` es un único documento JSON. **Nunca cambies su formato sin subir `VERSION_ACTUAL` en `Modelo.kt` y convertir los datos antiguos en `Repositorio.kt`, con prueba.** Si no, la familia pierde sus listas.
- La zona de un producto no se guarda: se calcula con `datos/Diccionario.kt` según el tipo de tienda. Solo se guardan las correcciones a mano. Si añades palabras, añade también productos a `ProductosDePrueba.kt`.
- Lo compartido con la familia va en `datos/Compartir.kt` y `red/`. Se comparten tiendas, productos y listas; el perfil (nombre, foto, presupuesto) nunca. Si cambia qué se comparte, revisa `servidor/reglas.json` y avisa a Raúl: las reglas se publican a mano en la consola de Firebase.
- No añadas librerías sin necesidad, y comprueba antes que funcionan en Android y en Kotlin/Wasm.

## Cuidado con

- **Base de datos real.** Las versiones de prueba usan el mismo Firebase que la app publicada. Para probar, crea una familia nueva y bórrala al terminar; nunca uses el código de la familia de Raúl.
- **Pantalla en blanco en iPhone (iOS 27.2).** `webApp/build.gradle.kts` reescribe las llamadas de Skiko para esquivar un fallo de Safari (WebKit 329421, Compose CMP-10986). Si al actualizar Compose la compilación falla con "Skiko ha cambiado", no quites la comprobación: adapta la expresión. Se podrá quitar cuando los iPhone tengan el arreglo de Apple.
- **`sw.js`** guarda la app en el móvil. Su versión se calcula sola con el contenido; las páginas `instalar.html`, `guia.html` y `guia/` quedan fuera a propósito para que cambiarlas no avise de una versión nueva.
- **Actualizaciones en Android.** El botón "Actualizar" descarga `MarketList.apk` de la última Release y comprueba paquete y versión. El APK debe llamarse así y llevar la firma definitiva.
- **Selección de texto en la web.** `index.html` corrige `setBaseAndExtent` porque Compose podía congelar la app al escribir sobre texto seleccionado. No lo quites.

## Páginas para la gente

`instalar.html` (cómo instalar) y `guia.html` (todas las funciones con capturas) están en `movil/webApp/src/wasmJsMain/resources`. Si cambia una pantalla o una función, actualiza sus textos y capturas. Las capturas se hacen con datos inventados, en tamaño de móvil (390 px de ancho, escala 1,5) y se guardan en `.webp`.

## Estado

Versión 1.4: listas por zonas según el tipo de tienda, con correcciones a mano, sugerencias, lista nueva con lo que quedó sin tachar, familia compartida con código, historial, estadísticas y presupuesto, actualización desde la app.

Ideas pendientes, sin orden ni compromiso (pregunta a Raúl antes de empezar una):
- **La 2.0, que la app aprenda de cada persona,** con cálculos sobre el historial y sin IA externa: avisar de lo que toca comprar, preparar la lista de cada tienda y ordenar según el recorrido. La hora a la que se tacha cada producto (`compradoEn`) se guarda desde la 1.4 para esto.
- Copia de seguridad para quien no está en una familia.
- Google exigirá registrar al desarrollador también para APK fuera de Play (desde 2027): mirar la cuenta gratuita para estudiantes y aficionados antes de que llegue a España.
