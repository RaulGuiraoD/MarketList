package marketlist.datos

import kotlinx.serialization.Serializable

const val ZONA_GENERAL = "General"

/** Tipo de tienda. Decide en qué zonas se reparten sus productos. El nombre del valor se guarda: no se cambia. */
@Serializable
enum class TipoTienda(val nombre: String) {
    SUPER("Súper"),
    MASCOTAS("Mascotas"),
    ROPA("Ropa y calzado"),
    HOGAR("Hogar y muebles"),
    FARMACIA("Farmacia"),
    BRICOLAJE("Bricolaje"),
    OTROS("Otros");

    /** Todas las zonas que se pueden elegir en esta tienda, con General al final. */
    val zonas: List<String> by lazy {
        val tipos = if (this == OTROS) entries - OTROS else listOf(this)
        (tipos.flatMap { palabrasPorZona.getValue(it).keys } + ZONA_GENERAL).distinct()
    }
}

/** Zona del producto en ese tipo de tienda: la corregida a mano o, si no hay, la que le toca por su nombre. */
fun Producto.zonaEn(tipo: TipoTienda): String =
    zonas[tipo]?.takeIf { it in tipo.zonas } ?: zonaDe(nombre, tipo)

/**
 * En un súper también hay ropa, bombillas o tiritas: si no es del súper, se busca en estos tipos, por orden.
 * Mascotas no está porque comparte palabras con todos ("abrigo", "toalla"). Las suyas ya están en el súper.
 */
private val zonaDelSuper = mapOf(
    TipoTienda.ROPA to "Ropa",
    TipoTienda.HOGAR to "Hogar",
    TipoTienda.FARMACIA to "Higiene y Cuidado",
    TipoTienda.BRICOLAJE to "Hogar",
)

private val yaCalculadas = mutableMapOf<Pair<String, TipoTienda>, String>()

/** Zona que corresponde a un producto según su nombre. Las pantallas la piden a menudo: se calcula una vez. */
fun zonaDe(nombre: String, tipo: TipoTienda = TipoTienda.SUPER): String = yaCalculadas.getOrPut(nombre to tipo) {
    val buscadas = palabrasUtiles(nombre)
    when (tipo) {
        TipoTienda.SUPER -> buscar(buscadas, tipo)
            ?: zonaDelSuper.entries.firstOrNull { (otro, _) -> buscar(buscadas, otro) != null }?.value
        TipoTienda.OTROS -> (listOf(TipoTienda.SUPER) + zonaDelSuper.keys + TipoTienda.MASCOTAS).firstNotNullOfOrNull { buscar(buscadas, it) }
        else -> buscar(buscadas, tipo)
    } ?: ZONA_GENERAL
}

// --- Búsqueda en el diccionario ---

/**
 * Una entrada del diccionario: una palabra o varias, que deben estar todas en el nombre.
 * [fuerza] 1 manda sobre las demás ("congelado") y -1 solo vale si no hay otra ("lata").
 */
private class Entrada(val palabras: List<String>, val zona: String, val fuerza: Int)

private val entradas: Map<TipoTienda, Map<String, List<Entrada>>> by lazy {
    palabrasPorZona.mapValues { (_, zonas) ->
        zonas.flatMap { (zona, texto) ->
            texto.split(',', '\n').map { it.trim() }.filter { it.isNotEmpty() }.map {
                Entrada(palabrasUtiles(it), zona, if (it.startsWith('!')) 1 else if (it.startsWith('?')) -1 else 0)
            }
        }.groupBy { it.palabras.first().take(2) } // Para no recorrer el diccionario entero con cada producto.
    }
}

private fun palabrasUtiles(texto: String): List<String> {
    val todas = palabras(texto)
    return todas.filterNot { it in palabrasVacias || it == "para" }.ifEmpty { todas }
}

/**
 * Gana la entrada con más fuerza, después la que tiene más palabras ("tomate frito" antes que "tomate") y después
 * la que aparece antes: en español lo principal va delante, y "zumo de naranja" es un zumo.
 */
private fun buscar(nombre: List<String>, tipo: TipoTienda): String? {
    val porInicio = entradas.getValue(tipo)
    return nombre.map { it.take(2) }.distinct().flatMap { porInicio[it].orEmpty() }
        .mapNotNull { entrada ->
            val posiciones = entrada.palabras.map { palabra -> nombre.indexOfFirst { coincide(it, palabra) } }
            if (posiciones.any { it < 0 }) null else entrada to posiciones.min()
        }
        .maxWithOrNull(
            compareBy({ it.first.fuerza }, { it.first.palabras.size }, { -it.second }, { it.first.palabras.sumOf(String::length) }),
        )?.first?.zona
}

/** La misma palabra en singular o plural. Las largas admiten dos letras más: "yogur" y "yogures". */
private fun coincide(escrita: String, palabra: String): Boolean =
    raiz(escrita) == raiz(palabra) ||
        palabra.length >= 5 && escrita.length - palabra.length in 1..2 && escrita.startsWith(palabra)
