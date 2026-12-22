# MarketList: diseño de la app móvil

Diseño de la 1.0, del 16 de diciembre de 2026. Los cambios de cada versión posterior están al final.

## Qué se quiere y por qué

MarketList nació para la pareja de Raúl y la acabó usando su familia. La 1.0 deja de ser una web con servidor y pasa a ser una app de móvil que cualquiera puede instalar y usar sin registrarse.
También es un proyecto de portfolio.

**Se busca**

- Mismas pantallas, mismo estilo y mismo funcionamiento que la web.
- Instalable en Android y en iPhone, sin pagar cuotas de tiendas.
- Que funcione sin cobertura, dentro del supermercado.

**Queda fuera de la 1.0**

- Cuentas, inicio de sesión y recuperación de contraseña.
- Listas compartidas entre móviles (añadidas en la 1.2).
- Importar datos de la web: se considera la versión de prueba.
- Google Play y App Store.

**Sería un fracaso si** alguien perdiera sus listas al actualizar, o si usarla en el súper fuera más lento que ahora.

## Opciones valoradas

| Opción | A favor | En contra |
|---|---|---|
| Kotlin para las dos tiendas | Nativa en ambos | Apple cobra 99 USD al año |
| Web instalable con el HTML actual | Lo más rápido | No hay app nativa en Android |
| **Kotlin con APK para Android y web instalable para iPhone (elegida)** | Nativa en Android, un solo código, sin coste | La versión web de Compose está en beta |

Si la versión web no va bien en el iPhone, se adapta el HTML y CSS actual solo para iPhone. La app de Android no cambia.

## Cómo se construye

- Todo lo nuevo vive en `movil/`. La web en Django pasó a la rama `web-django` al publicar la 1.0.
- `movil/shared`: lógica y pantallas, comunes a Android y web.
- `movil/androidApp`: lo mínimo para arrancar en Android.
- `movil/webApp`: lo mínimo para arrancar en el navegador e instalarse en el iPhone.
- Kotlin, Compose Multiplatform y navegación oficial de Compose.

### Datos

- Todo se guarda en un único documento JSON en el propio dispositivo: un archivo privado en Android y `localStorage` en la web. Son datos pequeños y de texto, así que no hace falta una base de datos.
- Cada cambio se guarda al momento.
- El documento lleva número de versión, para poder cambiar el formato sin perder datos.
- Los identificadores son únicos entre dispositivos, para poder añadir sincronización más adelante.
- Si el documento no se puede leer, se aparta una copia antes de empezar de cero. Nunca se machaca.
- El dinero se guarda en céntimos enteros.

### Reglas que se conservan de la web

- Los nombres se guardan con la primera letra en mayúscula y el resto en minúscula.
- Añadir un producto que ya está en la lista suma la cantidad.
- La zona del súper se asigna sola según el nombre, con las mismas palabras y el mismo orden.
- Los productos tachados bajan al final.
- Finalizar marca todo como comprado y suma las cantidades al contador de uso. Reabrir lo resta y pone el importe a cero.
- Borrar una tienda borra sus listas. Borrar un producto lo quita de todas las listas.
- "Frecuentes" muestra los 12 productos más usados.

### Pantallas

Inicio, Lista, Historial, Tiendas, Productos, Estadísticas y Perfil, con la misma barra inferior, colores, letra Outfit y logo. El botón de cerrar sesión desaparece.

### Paginación

Historial (10 compras por página), Productos (20) y la evolución mensual de Estadísticas (6). Los botones solo aparecen si hay más de una página. La lista de la compra abierta no se pagina: en el súper hace falta verla entera. "Marcar todo" selecciona todas las páginas y muestra cuántos elementos son.

## Pasos

1. **Base:** proyecto que compila para Android y web, lógica con pruebas, Inicio y Lista. Hecho.
2. **Tiendas y Productos.** Hecho.
3. **Historial, Estadísticas y Perfil.** Hecho, junto con la paginación.
4. **Copia de seguridad:** descartada para la 1.0.
5. **Publicación:** firma estable del APK, página de instalación, descarga desde GitHub y README nuevo. Hecho.
6. **Fusión con `main`.** Hecho. Las mejoras siguientes están en las versiones 1.1 y 1.2.

## Para el paso de mejoras

Fallos de la web detectados al leer el código. La migración conserva el comportamiento de los tres primeros:

- Al reabrir y volver a finalizar una compra se mantiene la fecha antigua, así que el gasto puede contar en otro mes.
- La zona se busca por trozos de palabra y sin tener en cuenta las tildes: "Salchichas" acaba en Despensa porque contiene "sal", y "Champú" se queda en General.
- Los nombres pierden las mayúsculas internas: "Coca Cola" pasa a "Coca cola".
- El gasto del mes no llegaba al saludo de Inicio. En la app ya funciona.
- Dos hojas de estilo estaban mal enlazadas. En la app no aplica.

## Versión 1.1

- **Sugerencias al escribir.** Salen bajo el campo, no en la barra del teclado: esa barra es del sistema y una app no puede escribir en ella. Al tocar el campo se ofrece lo más usado que no esté pendiente; al escribir, lo que tenga una palabra que empiece así.
- **Productos repetidos.** Dos nombres son el mismo producto si coinciden sin tildes, sin mayúsculas, sin palabras como "de" o "la" y sin distinguir singular y plural. "Con" y "sin" sí cuentan. Se conserva el nombre más usado.
- **Aviso de versión nueva** en Android, consultando la última publicada en GitHub. Por eso la app pide permiso de Internet.
- **Publicación automática** del APK firmado al fusionar con `main`.

## Versión 1.2: listas compartidas

La familia quería anotar en la misma lista desde varios móviles.

**Se eligió** un código de familia sin cuentas, sobre Firebase Realtime Database. Se descartaron las cuentas con contraseña (más pantallas y más datos personales que cuidar), Supabase (pausa los proyectos gratuitos sin actividad) y un servidor propio en Docker (hay que pagarlo y mantenerlo).

- **El móvil sigue mandando.** Cada uno trabaja con su copia. Los cambios se apuntan en una cola dentro de `Datos` y se envían cuando hay conexión.
- **Se comparten campos, no documentos.** Los datos se reparten en "hojas" (`listas/l1/items/i2/comprado`) y solo viajan las que cambian. Si dos personas tocan cosas distintas, se conservan las dos; si tocan el mismo campo, queda el último.
- **Sin la librería de Firebase.** No tiene versión para Kotlin/Wasm. Se usa su API REST y los avisos en directo (SSE), con el mismo código para Android y web salvo el transporte.
- **El código es la llave.** 12 caracteres al azar de un alfabeto sin letras que se confundan (unos 59 bits). Si se escapa, se cambia desde la app y el anterior deja de valer.
- **El perfil no se comparte:** nombre, foto y presupuesto son de cada uno.
- **`VERSION_ACTUAL` pasa a 4:** cada producto de una lista guarda su `orden`, para verse igual en todos los móviles.

## Versión 1.3: actualizar desde la app

Actualizar a mano confundía: era fácil instalar un APK antiguo de la carpeta Descargas o no saber qué versión se tenía.

- **Un aviso en Inicio con el botón "Actualizar"**, no una ventana que interrumpa la compra. Se mira al volver a la app, como mucho cada 10 minutos.
- **Android:** la app descarga el APK de la última versión de GitHub a su carpeta privada y comprueba el tamaño, que sea MarketList y la versión anunciada. Después abre el instalador del sistema, que comprueba la firma y pide confirmación.
- **Se descartó la instalación silenciosa.** Cierra la app sin avisar ni volver a abrirla; el instalador del sistema ofrece "Abrir" al terminar y gestiona él mismo el permiso de la primera vez.
- **Android 11 cierra la app al cambiar ese permiso.** No afecta: el instalador continúa al volver, y si se cancela, la descarga se aprovecha la próxima vez.
- **iPhone y web:** la versión nueva se descarga de fondo y espera. El botón la activa y recarga la app. Sin pulsarlo, se sigue usando al cerrar y abrir, como antes.
- **La versión de prueba no se actualiza sola,** porque tiene otro identificador.
- **El número de versión** sale al final del perfil. Se escribe una sola vez, en `androidApp/build.gradle.kts`.

## Versión 1.3.1: lo que queda sin tachar

Al cerrar una compra, todo contaba como comprado aunque faltara algo, y había que volver a apuntarlo.

- **Un aviso antes de pedir el importe,** solo si queda algo sin tachar: pasarlo a una lista nueva o cerrar como siempre. Hasta confirmar el importe no cambia nada.
- **La lista nueva** es de la misma tienda, con los mismos productos y cantidades, sin tachar.
- **Lo que pasa sale de la compra cerrada.** Se descartó dejarlo en las dos: saldría como comprado en el historial y contaría dos veces en las estadísticas. Si no se había tachado nada, la compra queda con su importe y sin productos.
- **No cambia el formato de los datos** ni las reglas de Firebase: es una lista como las demás.

## Versión 1.4: cualquier tienda y zonas que aciertan

Las zonas venían de la web: buscaban trozos de palabra pensando solo en un súper. "Camiseta" caía en Frutería por "seta" y "Pantalón" en Panadería por "pan".

- **Tipos de tienda.** Cada tipo tiene sus zonas y su diccionario. Las tiendas que ya existían son súper.
- **La zona depende de la tienda,** así que ya no se guarda en el producto: se calcula. Cada mejora del diccionario sirve también para lo que ya estaba en el catálogo.
- **Se comparan palabras enteras,** sin tildes y en singular o plural. Gana la coincidencia con más palabras ("tomate frito") y después la que va delante ("zumo de naranja" es un zumo). Hay palabras que mandan siempre ("congelado", "bebé") y otras que solo cuentan si no hay nada mejor ("lata").
- **En un súper se reconoce también lo de otras tiendas:** ropa, hogar y botiquín.
- **Las correcciones a mano** se guardan por producto y tipo de tienda, y se comparten con la familia.
- **La hora de tachado** se guarda para que una versión futura aprenda el recorrido. Lo que se cierra sin tachar no tiene hora: no se sabe si se compró.
- **`VERSION_ACTUAL` pasa a 5.** Se sigue enviando la zona del súper para los móviles con la 1.3, que la leen. Ellos no ven los tipos ni borran lo que no conocen. Las reglas de Firebase no cambian.
- **Se retiró la prueba contra el código de Django,** porque fijaba también sus errores. La nueva usa productos escritos como los escribe la gente.

## Pantalla en blanco en iOS 27.2

Con iOS 27.2 la web cargaba el logo y se quedaba en blanco, sin ningún error. Es un fallo de Safari (WebKit 329421, Compose CMP-10986) que afecta a las apps web hechas con Compose, también en Chrome, porque en el iPhone todos los navegadores usan el motor de Safari.

Al compilar, `webApp/build.gradle.kts` cambia la forma en que se llama a la librería que dibuja la pantalla. Si una versión nueva de Compose cambia esas llamadas, la compilación falla en vez de publicar una web en blanco.
