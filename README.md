# MarketList

**La lista de la compra que se ordena como el supermercado.** App gratuita para Android e iPhone, sin registro y sin anuncios, que funciona aunque dentro del súper no haya cobertura.

[![App móvil](https://github.com/RaulGuiraoD/MarketList/actions/workflows/movil.yml/badge.svg?branch=main)](https://github.com/RaulGuiraoD/MarketList/actions/workflows/movil.yml)

<p>
  <img src="docs/capturas/inicio.png" width="180" alt="Inicio, con el gasto del mes y las listas abiertas">
  <img src="docs/capturas/lista.png" width="180" alt="Lista de la compra agrupada por zonas del súper">
  <img src="docs/capturas/historial.png" width="180" alt="Historial de compras con paginación">
  <img src="docs/capturas/estadisticas.png" width="180" alt="Estadísticas de gasto mensual y presupuesto">
</p>

## Pruébala

| | |
|---|---|
| **Sin instalar nada** | [Ábrela en el navegador](https://raulguiraod.github.io/MarketList/) |
| **Android** (8 o posterior) | [Descarga el APK](https://github.com/RaulGuiraoD/MarketList/releases/latest/download/MarketList.apk) |
| **iPhone** (iOS 18.2 o posterior) | [Ábrela en Safari](https://raulguiraod.github.io/MarketList/) y elige Compartir > Añadir a pantalla de inicio |

Para compartirla, envía la [página de instalación](https://raulguiraod.github.io/MarketList/instalar.html), que explica los pasos según el móvil.

Los datos se guardan solo en el dispositivo. No hay cuentas ni servidor.

## Qué hace

- **Orden por zonas del súper.** Asigna cada producto a su zona (Carnicería, Lácteos, Limpieza...) según el nombre, para no volver atrás por los pasillos.
- **Catálogo que aprende.** Recuerda lo que compras y propone los productos más frecuentes.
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
| Integración continua | GitHub Actions: pruebas, compilación y publicación |

Algunas decisiones:

- **Las reglas están separadas de las pantallas.** Son funciones puras que reciben los datos y devuelven unos nuevos, así que se prueban sin dispositivo.
- **La migración está comprobada.** Una prueba compara las zonas asignadas a 288 productos con el resultado del código original en Python.
- **Web instalable en el iPhone.** Evita la cuota anual de Apple en un proyecto sin ánimo de lucro.

El razonamiento completo está en el [documento de diseño](docs/diseno-app-movil.md).

## Estructura

| Carpeta | Contenido |
|---|---|
| [`movil/`](movil) | **La app actual.** Cómo compilarla, en su [README](movil/README.md) |
| [`docs/`](docs) | Diseño y capturas |
| `core/`, `shopping/`, `catalog/`, `analytics/`, `config/`, `templates/`, `static/` | Primera versión, en Django. Se conserva como referencia y ya no se desarrolla |

<details>
<summary>Ejecutar la primera versión (Django)</summary>

1. Instala las dependencias: `pip install -r requirements.txt`
2. Crea un archivo `.env` en la raíz con `DJANGO_SECRET_KEY`, `EMAIL_HOST_PASSWORD` y `DEBUG=True`.
3. Prepara la base de datos y arranca: `python manage.py migrate` y `python manage.py runserver`

</details>

## Autor

Raúl Guirao Díaz, [@RaulGuiraoD](https://github.com/RaulGuiraoD)

Letra [Outfit](https://github.com/Outfitio/Outfit-Fonts) (SIL OFL 1.1), iconos de [Bootstrap Icons](https://icons.getbootstrap.com) (MIT) y [Font Awesome Free](https://fontawesome.com) (CC BY 4.0).
