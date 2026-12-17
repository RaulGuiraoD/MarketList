package marketlist.red

import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import marketlist.datos.Hojas

/** No se ha podido hablar con el servidor. [rechazado] si ha contestado que no, y repetirlo igual no servirá. */
class ErrorDeRed(mensaje: String, val rechazado: Boolean = false) : Exception(mensaje)

/** Aviso que manda el servidor por la conexión abierta, tal como llega. */
data class Aviso(val tipo: String, val contenido: String)

/** Lo que cambia entre Android y el navegador. Las dos funciones lanzan [ErrorDeRed] si fallan. */
interface Transporte {
    /** Hace una petición y devuelve la respuesta. */
    suspend fun pedir(metodo: String, url: String, cuerpo: String? = null): String
    /** Deja abierta una conexión que avisa de cada cambio. Termina con error si se corta. */
    fun escuchar(url: String): Flow<Aviso>
}

/** Cambio que llega del servidor. */
sealed interface Novedad {
    /** [ruta] pasa a valer [valor]; la raíz es "". */
    data class Sustituir(val ruta: String, val valor: JsonElement) : Novedad
    data object SigueAbierta : Novedad
}

/** Acceso a la base de datos de Firebase (Realtime Database) por su interfaz web, igual en todos los móviles. */
class Servidor(private val direccion: String, private val transporte: Transporte) {
    private fun url(codigo: String) = "${direccion.trimEnd('/')}/familias/$codigo.json"

    /** Todo lo de una familia, o null si no existe. */
    suspend fun leer(codigo: String): JsonElement? =
        leerJson(transporte.pedir("GET", url(codigo))).takeIf { it !is JsonNull }

    suspend fun enviar(codigo: String, cambios: Hojas) {
        if (cambios.isNotEmpty()) transporte.pedir("PATCH", "${url(codigo)}?print=silent", JsonObject(cambios).toString())
    }

    suspend fun borrar(codigo: String) {
        transporte.pedir("DELETE", "${url(codigo)}?print=silent")
    }

    fun escuchar(codigo: String): Flow<List<Novedad>> = transporte.escuchar(url(codigo)).mapear()
}
