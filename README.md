# MarketList

**La lista de la compra que se ordena como el supermercado y se comparte con tu familia.** App gratuita para Android e iPhone, sin registro y sin anuncios, que funciona aunque dentro del súper no haya cobertura.

[![App móvil](https://github.com/RaulGuiraoD/MarketList/actions/workflows/movil.yml/badge.svg?branch=main)](https://github.com/RaulGuiraoD/MarketList/actions/workflows/movil.yml)

<p>
  <img src="docs/capturas/inicio.png" width="230" alt="Inicio, con el gasto del mes, el estado de la familia y las listas abiertas">
  <img src="docs/capturas/lista.png" width="230" alt="Lista de la compra agrupada por zonas del súper">
  <img src="docs/capturas/sugerencias.png" width="230" alt="Sugerencias de productos al escribir">
</p>
<p>
  <img src="docs/capturas/familia.png" width="230" alt="Código para compartir las listas con la familia">
  <img src="docs/capturas/historial.png" width="230" alt="Historial de compras con paginación">
  <img src="docs/capturas/estadisticas.png" width="230" alt="Estadísticas de gasto mensual y presupuesto">
</p>

## Pruébala

| | |
|---|---|
| **Sin instalar nada** | [Ábrela en el navegador](https://raulguiraod.github.io/MarketList/) |
| **Android** (8 o posterior) | [Descarga el APK](https://github.com/RaulGuiraoD/MarketList/releases/latest/download/MarketList.apk) |
| **iPhone** (iOS 18.2 o posterior) | [Ábrela en Safari](https://raulguiraod.github.io/MarketList/) y elige Compartir > Añadir a pantalla de inicio |

Para compartirla, envía la [página de instalación](https://raulguiraod.github.io/MarketList/instalar.html), que explica los pasos según el móvil. Todo lo que hace, con capturas, está en la [guía de uso](https://raulguiraod.github.io/MarketList/guia.html).

### Compartir las listas

1. En tu perfil, entra en **Familia** y pulsa **Crear familia**.
2. Envía el código a los demás.
3. Ellos entran en **Familia > Tengo un código** y lo escriben.

Sin cuentas ni contraseñas: quien tiene el código ve y cambia las listas, y se puede cambiar cuando quieras. El nombre, la foto y el presupuesto no se comparten. Si no creas una familia, nada sale de tu móvil.

## Qué hace

- **Orden por zonas.** Asigna cada producto a su zona (Carnicería, Lácteos, Limpieza...) según el nombre, para no volver atrás por los pasillos. Si no acierta, se corrige a mano y lo recuerda.
- **Para cualquier tienda.** Súper, mascotas, ropa, muebles, farmacia o bricolaje, cada una con sus zonas.
- **Listas compartidas al momento.** Lo que anota o tacha uno aparece en los demás móviles. Sin cobertura se sigue anotando y se envía al volver.
- **Sugerencias al escribir.** Recuerda lo que compras y lo propone, empezando por lo más habitual. "Jamón de york" y "jamon york" cuentan como el mismo producto.
- **Pensada para usarse con una mano.** Lo tachado baja al final de la lista y las cantidades cambian con un toque.
- **Historial.** Consulta compras pasadas o reabre una.
- **Estadísticas.** Gasto por mes y por tienda, productos más comprados y presupuesto mensual.

## Cómo está hecha

MarketList empezó como una web en Django para mi pareja y la acabó usando mi familia. La versión 1.0 es una reescritura completa en Kotlin, con un solo código para los dos sistemas.

| Parte | Tecnología |
|---|---|
| Lenguaje e interfaz | Kotlin y Compose Multiplatform |
| Android | App nativa, distribuida como APK firmado |
| iPhone y navegador | Kotlin/Wasm, como web instalable con uso sin conexión |
| Datos | Documento JSON con versiones, en el propio dispositivo |
| Listas compartidas | Firebase Realtime Database, por su API REST y avisos en directo (SSE) |
| Integración continua | GitHub Actions: pruebas, compilación y publicación |

Algunas decisiones:

- **Las reglas están separadas de las pantallas.** Son funciones puras que reciben los datos y devuelven unos nuevos, así que se prueban sin dispositivo.
- **Compartir no exige conexión ni cuenta.** Cada móvil trabaja con su copia y envía solo los campos que cambian, así que dos personas pueden tocar la misma lista a la vez.
- **Las zonas están comprobadas.** Una prueba revisa la zona de más de 800 productos escritos como los escribiría cualquiera.
- **Web instalable en el iPhone.** Evita la cuota anual de Apple en un proyecto sin ánimo de lucro.

### Versiones

| Versión | Novedades |
|---|---|
| **1.4** | Tipos de tienda con sus propias zonas, muchos más productos reconocidos y zonas que se corrigen a mano |
| **1.3.1** | Al cerrar una compra, lo que quedó sin tachar puede pasar a una lista nueva |
| **1.3** | Actualización desde la propia app, en Android y iPhone |
| **1.2** | Listas compartidas con un código de familia |
| **1.1** | Sugerencias al escribir, productos repetidos unificados, aviso de versión nueva y publicación automática |
| **1.0** | Reescritura en Kotlin para Android e iPhone |

Los detalles de cada una, en [Releases](https://github.com/RaulGuiraoD/MarketList/releases). El razonamiento completo está en el [documento de diseño](docs/diseno-app-movil.md).

## Estructura

| Carpeta | Contenido |
|---|---|
| [`movil/`](movil) | **La app actual.** Cómo compilarla, en su [README](movil/README.md) |
| [`servidor/`](servidor) | Reglas de la base de datos compartida y cómo crearla |
| [`docs/`](docs) | Diseño y capturas |

La primera versión, en Django, se conserva en la rama [`web-django`](https://github.com/RaulGuiraoD/MarketList/tree/web-django) y ya no se desarrolla.

## Autor

Raúl Guirao Díaz, [@RaulGuiraoD](https://github.com/RaulGuiraoD)

Letra [Outfit](https://github.com/Outfitio/Outfit-Fonts) (SIL OFL 1.1), iconos de [Bootstrap Icons](https://icons.getbootstrap.com) (MIT) y [Font Awesome Free](https://fontawesome.com) (CC BY 4.0).
