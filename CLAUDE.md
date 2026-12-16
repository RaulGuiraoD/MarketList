# MarketList

Migración de la web en Django a una app móvil. Diseño y pasos: `docs/diseno-app-movil.md`.

- Todo lo nuevo va en `movil/` (ver `movil/README.md`). La web en Django no se toca hasta la 1.0.
- Se trabaja en la rama `app-movil`, con commits pequeños o medianos y mensajes en español.
- Los push y la fusión con `main` los hace Raúl, no Claude.
- Tras cada bloque: resumen de lo hecho, qué se ha comprobado y qué no.
- Código, textos y nombres en español. Las reglas van en `datos/Operaciones.kt`, con prueba; las pantallas no contienen reglas.
- Nunca cambiar el formato de `Datos` sin subir `VERSION_ACTUAL` y convertir los datos antiguos.
- Primero se migra igual que la web; las mejoras y correcciones van después.

Estado: hecho el paso 1 (base, lógica, Inicio y Lista). Siguiente: prueba en el iPhone y paso 2 (Tiendas y Productos).
