# MarketList móvil

App de listas de la compra en Kotlin con Compose Multiplatform. Un solo código para Android (APK) y para iPhone (web instalable). Los datos se guardan en el propio móvil.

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

`androidApp:assembleDebug` genera "MarketList prueba", que se instala junto a la definitiva sin tocar sus datos.

## Publicar una versión

1. Sube `versionCode` (siempre) y `versionName` en `androidApp/build.gradle.kts`.
2. Copia en esta carpeta el archivo `firma.properties`, que no está en el repositorio, y ejecuta `./gradlew :androidApp:assembleRelease`.
3. Crea una versión en GitHub (Releases) y adjunta el APK con el nombre exacto `MarketList.apk`: los enlaces de descarga apuntan a él.

La versión web se publica sola con cada cambio en `main`.

## Créditos

Letra [Outfit](https://github.com/Outfitio/Outfit-Fonts) (SIL OFL 1.1), iconos de [Bootstrap Icons](https://icons.getbootstrap.com) (MIT) y [Font Awesome Free](https://fontawesome.com) (CC BY 4.0).
