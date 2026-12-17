# MarketList

App móvil de listas de la compra, migrada desde una web en Django. Diseño y pasos: `docs/diseno-app-movil.md`.

- Todo lo nuevo va en `movil/` (ver `movil/README.md`). La web en Django está en la rama `web-django` y no se toca.
- Se trabaja en una rama, con commits pequeños o medianos y mensajes en español.
- No se hace push ni fusión con `main` sin que Raúl lo apruebe.
- Tras cada bloque: resumen de lo hecho, qué se ha comprobado y qué no.
- Código, textos y nombres en español. Las reglas van en `datos/Operaciones.kt`, con prueba; las pantallas no contienen reglas.
- Nunca cambiar el formato de `Datos` sin subir `VERSION_ACTUAL` y convertir los datos antiguos.
- `main` publica la web que usa la familia: nada llega ahí sin probar.
- La firma (`firma.properties`, `*.jks`) no se sube nunca.
- Lo que se comparte con la familia va en `datos/Compartir.kt` y `red/`. El perfil no se comparte nunca. Si cambian las hojas, revisar `servidor/reglas.json`.

- `instalar.html` y `guia.html` (en `movil/webApp/src/wasmJsMain/resources`) son para la gente: si cambia una pantalla o una función, se actualizan también sus textos y capturas. No forman parte de la app que se guarda en el móvil.

Estado: 1.3 publicada. Siguiente: zonas sin distinguir tildes.
