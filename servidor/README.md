# Servidor de las listas compartidas

Es una base de datos de Firebase (Realtime Database, plan gratuito Spark). No hay programa propio que mantener: los móviles hablan con ella directamente y `reglas.json` dice qué se permite.

## Crearla

1. Entra en [console.firebase.google.com](https://console.firebase.google.com) y crea un proyecto. Google Analytics no hace falta.
2. Abre **Realtime Database** y pulsa **Crear base de datos**. Elige **Bélgica (europe-west1)** y el **modo bloqueado**.
3. En la pestaña **Reglas**, sustituye todo por el contenido de [`reglas.json`](reglas.json) y pulsa **Publicar**.
4. En la pestaña **Datos**, copia la dirección (`https://….europe-west1.firebasedatabase.app`) y ponla en `DIRECCION_SERVIDOR`, en `movil/shared/src/commonMain/kotlin/marketlist/red/Configuracion.kt`.

La dirección no es un secreto: va dentro de la app.

## Qué protege los datos

Cada familia se guarda en `familias/<código>`. El código tiene 12 caracteres al azar y es la única llave: quien lo tenga puede ver y cambiar esas listas, y quien no lo tenga no puede encontrarlas, porque las reglas impiden ver la lista de familias. Si se escapa, en la app: **Familia > Cambiar el código**.

Solo se suben tiendas, productos y listas. El nombre, la foto y el presupuesto de cada uno no salen del móvil.

No es sitio para datos delicados: el administrador del proyecto puede ver las listas desde la consola.

## Mantenimiento

- Sin tarjeta asociada no puede haber cargos: si se pasa el límite gratuito, deja de responder hasta que se renueva, y la app sigue funcionando en cada móvil.
- Si se cambia `reglas.json`, hay que volver a publicarlo en la consola. GitHub no lo hace.
- Para borrar una familia: pestaña **Datos**, `familias`, y borrar su código.
