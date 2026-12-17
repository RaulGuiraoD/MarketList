package marketlist.datos

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json

/** Dónde se guarda el documento en cada dispositivo. */
interface Almacen {
    fun leer(): String?
    fun guardar(texto: String)
    /** Guarda aparte un documento que no se ha podido leer, para no perderlo. */
    fun apartar(texto: String)
}

/** Única puerta a los datos: los mantiene en memoria y guarda cada cambio al momento. */
class Repositorio(private val almacen: Almacen) {
    private val estado = MutableStateFlow(cargar())
    val datos: StateFlow<Datos> = estado.asStateFlow()

    fun cambiar(operacion: Datos.() -> Datos) {
        val nuevos = estado.value.operacion()
        if (nuevos == estado.value) return
        almacen.guardar(json.encodeToString(Datos.serializer(), nuevos))
        estado.value = nuevos
    }

    private fun cargar(): Datos {
        val texto = almacen.leer() ?: return Datos()
        val leidos = try {
            json.decodeFromString(Datos.serializer(), texto)
        } catch (_: SerializationException) {
            null
        } catch (_: IllegalArgumentException) {
            null
        }
        // Un documento de una versión más nueva tampoco se toca: se aparta igual que uno dañado.
        if (leidos != null && leidos.version <= Datos.VERSION_ACTUAL) return actualizar(leidos)
        almacen.apartar(texto)
        return Datos()
    }

    /** Convierte los datos de versiones anteriores. De la 1 a la 2 solo había campos nuevos con valor por defecto. */
    private fun actualizar(leidos: Datos): Datos {
        val sinRepetidos = if (leidos.version < 3) leidos.unirDuplicados() else leidos
        return sinRepetidos.copy(version = Datos.VERSION_ACTUAL)
    }

    private companion object {
        val json = Json {
            ignoreUnknownKeys = true
            encodeDefaults = true
        }
    }
}
