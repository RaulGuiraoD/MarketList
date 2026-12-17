# MarketList móvil

App de listas de la compra en Kotlin con Compose Multiplatform. Un solo código para Android (APK) y para iPhone (web instalable). Los datos se guardan en el propio móvil y, si se crea una familia, se comparten a través de Firebase (ver [`servidor/`](../servidor)).

| Carpeta | Contenido |
|---|---|
| `shared` | Datos, reglas y pantallas, comunes a todo |
| `androidApp` | Arranque en Android |
| `webApp` | Arranque en el navegador, icono y uso sin conexión |

## Probarla

Hace falta Android Studio actualizado. Se abre la carpeta `movil`, no la raíz del repositorio, y se ejecuta `androidApp`.

Desde la terminal, dentro de `movil` (en Windows, `.\gradlew.bat` en lugar de `./gradlew`):

```
./gradlew :shared:testAndroidHostTest          # pruebas
./gradlew :androidApp:assembleDebug            # APK
./gradlew :webApp:wasmJsBrowserDevelopmentRun  # versión web en el navegador
```

Las versiones de prueba usan la misma base de datos que la app publicada: para probar, crea una familia nueva y no uses el código de la tuya.

`androidApp:assembleDebug` genera "MarketList prueba", que se instala junto a la definitiva sin tocar sus datos.

## Publicar una versión

1. En una rama, sube `versionCode` y `versionName` en `androidApp/build.gradle.kts` y cuenta los cambios en `NOVEDADES.md`.
2. Abre un pull request hacia `main`. GitHub pasa las pruebas y compila.
3. Al fusionarlo se publican solos la web y el APK firmado, en Releases. Todos los móviles ven un aviso en Inicio con el botón "Actualizar": en Android cuando el APK está en Releases, unos minutos después de fusionar.

El APK tiene que llamarse `MarketList.apk` y llevar la firma definitiva, o los móviles no podrán instalarlo.

Hacen falta dos secretos en Settings > Secrets and variables > Actions: `FIRMA_BASE64`, el archivo `marketlist.jks` en base64, y `FIRMA_CLAVE`, su clave.

## Créditos

Letra [Outfit](https://github.com/Outfitio/Outfit-Fonts) (SIL OFL 1.1), iconos de [Bootstrap Icons](https://icons.getbootstrap.com) (MIT) y [Font Awesome Free](https://fontawesome.com) (CC BY 4.0).
