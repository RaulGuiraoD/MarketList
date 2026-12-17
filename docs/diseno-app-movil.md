# MarketList 1.0: diseño de la app móvil

Fecha: 16 de diciembre de 2026. Rama: `app-movil`.

## Qué se quiere y por qué

MarketList nació para la pareja de Raúl y la acabó usando su familia. La 1.0 deja de ser una web con servidor y pasa a ser una app de móvil que cualquiera puede instalar y usar sin registrarse.
También es un proyecto de portfolio.

**Se busca**

- Mismas pantallas, mismo estilo y mismo funcionamiento que la web.
- Instalable en Android y en iPhone, sin pagar cuotas de tiendas.
- Que funcione sin cobertura, dentro del supermercado.

**Queda fuera de la 1.0**

- Cuentas, inicio de sesión y recuperación de contraseña.
- Listas compartidas entre móviles.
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
3. **Historial, Estadísticas y Perfil.** Hecho, junto con la paginación. Falta probarlo en el iPhone.
4. **Copia de seguridad:** descartada para la 1.0.
5. **Publicación:** firma estable del APK, página de instalación, descarga desde GitHub y README nuevo. Hecho.
6. **Mejoras y correcciones,** y después fusión con `main`.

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
