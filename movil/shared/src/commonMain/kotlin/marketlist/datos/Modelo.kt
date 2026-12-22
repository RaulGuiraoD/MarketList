package marketlist.datos

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonPrimitive

/** Todo lo que guarda la app. [version] permite cambiar el formato sin perder datos. */
@Serializable
data class Datos(
    val version: Int = VERSION_ACTUAL,
    val perfil: Perfil = Perfil(),
    val tiendas: List<Tienda> = emptyList(),
    val productos: List<Producto> = emptyList(),
    val listas: List<ListaCompra> = emptyList(),
    /** Familia con la que se comparte todo menos el perfil. null si este móvil va por libre. */
    val familia: Familia? = null,
) {
    fun tienda(id: String): Tienda? = tiendas.find { it.id == id }
    fun producto(id: String): Producto? = productos.find { it.id == id }
    fun lista(id: String): ListaCompra? = listas.find { it.id == id }

    companion object {
        /**
         * 2: el perfil guarda también el sexo y la foto.
         * 3: el catálogo no tiene el mismo producto escrito de varias formas.
         * 4: listas compartidas; los productos de una lista guardan su orden.
         * 5: tipos de tienda, secciones corregidas a mano y hora de tachado. La zona deja de guardarse: se calcula.
         */
        const val VERSION_ACTUAL = 5
    }
}

@Serializable
data class Perfil(
    val nombre: String = "",
    val apellidos: String = "",
    val presupuestoCentimos: Long = 0,
    val sexo: Sexo = Sexo.NO_INDICADO,
    /** Foto en JPEG pequeño (256 x 256), codificada en base64. */
    val foto: String? = null,
)

@Serializable
enum class Sexo { NO_INDICADO, MASCULINO, FEMENINO, OTRO }

@Serializable
data class Tienda(
    val id: String,
    val nombre: String,
    /** Color en formato #rrggbb. */
    val color: String,
    val tipo: TipoTienda = TipoTienda.SUPER,
)

/** Producto del catálogo. Se crea solo la primera vez que se añade a una lista. */
@Serializable
data class Producto(
    val id: String,
    val nombre: String,
    val vecesUsado: Int = 0,
    /** Solo las zonas corregidas a mano, para cada tipo de tienda. El resto se calcula: ver [zonaEn]. */
    val zonas: Map<TipoTienda, String> = emptyMap(),
)

@Serializable
data class ListaCompra(
    val id: String,
    val tiendaId: String,
    /** Fechas en milisegundos desde 1970 (UTC). */
    val creadaEn: Long,
    val finalizada: Boolean = false,
    val finalizadaEn: Long? = null,
    val totalCentimos: Long = 0,
    val items: List<ItemLista> = emptyList(),
)

@Serializable
data class ItemLista(
    val id: String,
    val productoId: String,
    val cantidad: Int = 1,
    val comprado: Boolean = false,
    /** Cuándo se tachó. null si no está tachado o si la lista se cerró sin tacharlo. */
    val compradoEn: Long? = null,
    /** Posición en la que se añadió a la lista. */
    val orden: Int = 0,
)

@Serializable
data class Familia(
    val codigo: String,
    /** Cambios hechos aquí que el servidor aún no tiene: ruta y valor nuevo (null es borrar). Ver Compartir.kt. */
    val pendientes: Map<String, JsonPrimitive> = emptyMap(),
)
