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

    /** Cambio hecho por la persona. Si comparte con una familia, apunta lo que habrá que enviar. */
    fun cambiar(operacion: Datos.() -> Datos) {
        val antes = estado.value
        val despues = antes.operacion()
        if (despues == antes) return
        val familia = antes.familia
        guardar(
            if (familia == null) despues
            else despues.copy(familia = familia.copy(pendientes = familia.pendientes.masCambios(antes.cambiosHasta(despues)))),
        )
    }

    /** Empieza a compartir con una familia, o deja de hacerlo si [familia] es null, partiendo de [datos]. */
    fun cambiarFamilia(familia: Familia?, datos: Datos = estado.value) = guardar(datos.copy(familia = familia))

    /** Pone lo que hay en el servidor más lo que aún no se le ha enviado. */
    fun recibir(codigo: String, servidor: Hojas) {
        val familia = estado.value.familia?.takeIf { it.codigo == codigo } ?: return
        guardar(estado.value.conHojas(servidor.aplicar(familia.pendientes)))
        // Si dos móviles añaden a la vez el mismo producto, llega repetido. Todos lo arreglan igual.
        cambiar { unirDuplicados() }
    }

    /** El servidor ya tiene estos cambios. Los que se hayan vuelto a tocar mientras tanto siguen pendientes. */
    fun enviados(codigo: String, cambios: Hojas) {
        val familia = estado.value.familia?.takeIf { it.codigo == codigo } ?: return
        val quedan = familia.pendientes.filterNot { (ruta, valor) -> cambios[ruta] == valor }
        guardar(estado.value.copy(familia = familia.copy(pendientes = quedan)))
    }

    /** Guarda aparte los datos actuales antes de sustituirlos por otros. */
    fun apartarActuales() = almacen.apartar(json.encodeToString(Datos.serializer(), estado.value))

    private fun guardar(nuevos: Datos) {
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

    /** Convierte los datos de versiones anteriores. De la 1 a la 2 y de la 4 a la 5 solo hay campos nuevos con valor por defecto. */
    private fun actualizar(leidos: Datos): Datos {
        val sinRepetidos = if (leidos.version < 3) leidos.unirDuplicados() else leidos
        val conOrden = if (leidos.version >= 4) sinRepetidos else sinRepetidos.copy(
            listas = sinRepetidos.listas.map { lista -> lista.copy(items = lista.items.mapIndexed { i, item -> item.copy(orden = i) }) },
        )
        return conOrden.copy(version = Datos.VERSION_ACTUAL)
    }

    private companion object {
        val json = Json {
            ignoreUnknownKeys = true
            encodeDefaults = true
        }
    }
}
