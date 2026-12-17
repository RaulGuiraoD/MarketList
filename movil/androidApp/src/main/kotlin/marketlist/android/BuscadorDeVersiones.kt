package marketlist.android

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import marketlist.datos.Actualizacion
import marketlist.datos.esMasNueva
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

private const val ULTIMA_VERSION = "https://api.github.com/repos/RaulGuiraoD/MarketList/releases/latest"
private const val DESCARGA = "https://github.com/RaulGuiraoD/MarketList/releases/latest/download/MarketList.apk"

/** Pregunta a GitHub por la última versión. Sin conexión, o si algo falla, devuelve null y la app sigue igual. */
suspend fun buscarActualizacion(instalada: String): Actualizacion? = withContext(Dispatchers.IO) {
    runCatching {
        val conexion = URL(ULTIMA_VERSION).openConnection() as HttpURLConnection
        conexion.connectTimeout = 5_000
        conexion.readTimeout = 5_000
        try {
            val publicada = JSONObject(conexion.inputStream.bufferedReader().readText()).getString("tag_name")
            if (esMasNueva(publicada, instalada)) Actualizacion(publicada.removePrefix("v"), DESCARGA) else null
        } finally {
            conexion.disconnect()
        }
    }.getOrNull()
}
