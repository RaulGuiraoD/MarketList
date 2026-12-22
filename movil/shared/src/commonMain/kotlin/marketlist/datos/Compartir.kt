package marketlist.datos

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.longOrNull
import kotlin.random.Random

/*
 * Reglas para compartir los datos con una familia.
 *
 * En el servidor cada dato es una hoja con su ruta: "listas/abc/items/xyz/comprado" = true. Se envían solo
 * las hojas que cambian, así que si uno tacha la leche mientras otro sube la cantidad de pan, valen los dos
 * cambios. Si dos tocan a la vez la misma hoja, queda el último en llegar.
 *
 * Aquí no hay red ni pantallas: son funciones puras, con pruebas en CompartirTest.
 */

typealias Hojas = Map<String, JsonPrimitive>

/** Esta hoja existe en toda familia. Si falta, la familia se ha borrado. */
const val HOJA_INFO = "info/creadaEn"

// --- Código de familia ---

/** Sin letras ni números que se confundan al leerlos o dictarlos (0 y O, 1, I y L). */
private const val LETRAS_CODIGO = "ABCDEFGHJKMNPQRSTUVWXYZ23456789"
private const val LARGO_CODIGO = 12

/** El código es lo único que protege los datos: [azar] tiene que ser imprevisible. */
fun nuevoCodigo(azar: Random): String = buildString { repeat(LARGO_CODIGO) { append(LETRAS_CODIGO[azar.nextInt(LETRAS_CODIGO.length)]) } }

/** Acepta el código en minúsculas, con guiones o con espacios. null si no puede ser un código. */
fun leerCodigo(texto: String): String? =
    texto.uppercase().filterNot { it == '-' || it.isWhitespace() }
        .takeIf { codigo -> codigo.length == LARGO_CODIGO && codigo.all { it in LETRAS_CODIGO } }

/** "ABCDEFGHJKMN" se enseña como "ABCD-EFGH-JKMN". */
fun mostrarCodigo(codigo: String): String = codigo.chunked(4).joinToString("-")

// --- De datos a hojas y al revés ---

/** Todo lo que se comparte. El perfil no: el nombre, la foto y el presupuesto son de cada uno. */
fun Datos.aHojas(): Hojas = buildMap {
    tiendas.forEach {
        put("tiendas/${it.id}/nombre", JsonPrimitive(it.nombre))
        put("tiendas/${it.id}/color", JsonPrimitive(it.color))
        put("tiendas/${it.id}/tipo", JsonPrimitive(it.tipo.name))
    }
    productos.forEach {
        put("productos/${it.id}/nombre", JsonPrimitive(it.nombre))
        // Las versiones anteriores a la 1.4 leen esta zona. Las demás la calculan.
        put("productos/${it.id}/zona", JsonPrimitive(it.zonaEn(TipoTienda.SUPER)))
        it.zonas.forEach { (tipo, zona) -> put("productos/${it.id}/$CAMPO_ZONA${tipo.name}", JsonPrimitive(zona)) }
        put("productos/${it.id}/vecesUsado", JsonPrimitive(it.vecesUsado))
    }
    listas.forEach { lista ->
        val ruta = "listas/${lista.id}"
        put("$ruta/tiendaId", JsonPrimitive(lista.tiendaId))
        put("$ruta/creadaEn", JsonPrimitive(lista.creadaEn))
        put("$ruta/finalizada", JsonPrimitive(lista.finalizada))
        lista.finalizadaEn?.let { put("$ruta/finalizadaEn", JsonPrimitive(it)) }
        put("$ruta/totalCentimos", JsonPrimitive(lista.totalCentimos))
        lista.items.forEach {
            put("$ruta/items/${it.id}/productoId", JsonPrimitive(it.productoId))
            put("$ruta/items/${it.id}/cantidad", JsonPrimitive(it.cantidad))
            put("$ruta/items/${it.id}/comprado", JsonPrimitive(it.comprado))
            it.compradoEn?.let { momento -> put("$ruta/items/${it.id}/compradoEn", JsonPrimitive(momento)) }
            put("$ruta/items/${it.id}/orden", JsonPrimitive(it.orden))
        }
    }
}

/**
 * Cambia lo compartido por lo que dicen las [hojas] y deja igual el perfil y la familia.
 * Ignora lo incompleto: pasa si uno borra un producto mientras otro, sin cobertura, lo tacha.
 */
fun Datos.conHojas(hojas: Hojas): Datos {
    val porTipo = hojas.entries.groupBy({ it.key.substringBefore('/') }, { it.key.substringAfter('/') to it.value })
    fun elementos(tipo: String): List<Pair<String, Hojas>> = agrupar(porTipo[tipo].orEmpty())

    val tiendas = elementos("tiendas").mapNotNull { (id, h) ->
        Tienda(
            id, h.texto("nombre") ?: return@mapNotNull null, h.texto("color") ?: return@mapNotNull null,
            tipoLlamado(h.texto("tipo")) ?: TipoTienda.SUPER,
        )
    }
    val productos = elementos("productos").mapNotNull { (id, h) ->
        val zonas = h.keys.mapNotNull { campo ->
            val tipo = tipoLlamado(campo.removePrefix(CAMPO_ZONA)) ?: return@mapNotNull null
            h.texto(campo)?.let { tipo to it }
        }.toMap()
        Producto(id, h.texto("nombre") ?: return@mapNotNull null, h["vecesUsado"]?.intOrNull ?: 0, zonas)
    }
    val idsTiendas = tiendas.map { it.id }.toSet()
    val idsProductos = productos.map { it.id }.toSet()
    val listas = elementos("listas").mapNotNull { (id, h) ->
        val tiendaId = h.texto("tiendaId")?.takeIf { it in idsTiendas } ?: return@mapNotNull null
        val items = agrupar(h.filterKeys { it.startsWith("items/") }.map { it.key.removePrefix("items/") to it.value })
        ListaCompra(
            id = id,
            tiendaId = tiendaId,
            creadaEn = h["creadaEn"]?.longOrNull ?: return@mapNotNull null,
            finalizada = h["finalizada"]?.booleanOrNull ?: false,
            finalizadaEn = h["finalizadaEn"]?.longOrNull,
            totalCentimos = h["totalCentimos"]?.longOrNull ?: 0,
            items = items.mapNotNull { (itemId, i) ->
                val comprado = i["comprado"]?.booleanOrNull ?: false
                ItemLista(
                    id = itemId,
                    productoId = i.texto("productoId")?.takeIf { it in idsProductos } ?: return@mapNotNull null,
                    cantidad = (i["cantidad"]?.intOrNull ?: 1).coerceAtLeast(1),
                    comprado = comprado,
                    // Una versión anterior a la 1.4 puede destachar sin borrar la hora.
                    compradoEn = i["compradoEn"]?.longOrNull?.takeIf { comprado },
                    orden = i["orden"]?.intOrNull ?: 0,
                )
            }.sortedWith(compareBy({ it.orden }, { it.id })),
        )
    }
    return copy(tiendas = tiendas, productos = productos, listas = listas)
}

/** Agrupa "id/campo" por id. El orden es siempre el mismo en todos los móviles. */
private fun agrupar(hojas: List<Pair<String, JsonPrimitive>>): List<Pair<String, Hojas>> =
    hojas.groupBy({ it.first.substringBefore('/') }, { it.first.substringAfter('/') to it.second })
        .map { (id, campos) -> id to campos.toMap() }.sortedBy { it.first }

/** Las zonas corregidas a mano se guardan una por campo: "zona_ROPA". */
private const val CAMPO_ZONA = "zona_"

/** null si no existe: puede venir de una versión más nueva de la app. */
private fun tipoLlamado(nombre: String?): TipoTienda? = TipoTienda.entries.find { it.name == nombre }

private fun Hojas.texto(campo: String): String? = get(campo)?.takeIf { it.isString }?.contentOrNull

// --- Cambios ---

/** Lo que hay que mandar al servidor para pasar de estos datos a [nuevos]. Lo borrado va como null. */
fun Datos.cambiosHasta(nuevos: Datos): Hojas {
    val antes = aHojas()
    val despues = nuevos.aHojas()
    val quedan = buildSet { despues.keys.forEach { addAll(contenedores(it)) } }
    return buildMap {
        despues.forEach { (ruta, valor) -> if (antes[ruta] != valor) put(ruta, valor) }
        // Se borra el elemento entero, no campo a campo.
        (antes.keys - despues.keys).forEach { ruta ->
            put(contenedores(ruta).firstOrNull { it !in quedan } ?: ruta, JsonNull)
        }
    }
}

/** Elementos a los que pertenece una hoja, de fuera adentro: la lista y el producto de la lista. */
private fun contenedores(ruta: String): List<String> {
    val partes = ruta.split('/')
    return listOfNotNull(
        partes.take(2).joinToString("/"),
        if (partes.size > 4 && partes[2] == "items") partes.take(4).joinToString("/") else null,
    )
}

/** Suma cambios nuevos a otros que esperan. El servidor no admite a la vez una ruta y otra que esté dentro de ella. */
fun Hojas.masCambios(nuevos: Hojas): Hojas {
    val borrados = nuevos.filterValues { it is JsonNull }.keys
    val siguen = filterKeys { ruta -> borrados.none { ruta == it || ruta.startsWith("$it/") } }
    val yaBorrados = siguen.filterValues { it is JsonNull }.keys
    return siguen + nuevos.filterKeys { ruta -> yaBorrados.none { ruta.startsWith("$it/") } }
}

/** Aplica cambios a una copia de lo que hay en el servidor. */
fun Hojas.aplicar(cambios: Hojas): Hojas {
    if (cambios.isEmpty()) return this
    val borrados = cambios.filterValues { it is JsonNull }.keys
    val quedan = if (borrados.isEmpty()) this else filterKeys { ruta -> borrados.none { ruta == it || ruta.startsWith("$it/") } }
    return quedan + cambios.filterValues { it !is JsonNull }
}

/** Sustituye todo lo que cuelga de [ruta] ("" es la raíz) por [valor], como avisa el servidor. */
fun Hojas.sustituir(ruta: String, valor: JsonElement): Hojas {
    val limpia = ruta.trim('/')
    val resto = if (limpia.isEmpty()) emptyMap() else filterKeys { it != limpia && !it.startsWith("$limpia/") }
    return resto + buildMap { aplanar(limpia, valor, this) }
}

private fun aplanar(ruta: String, valor: JsonElement, destino: MutableMap<String, JsonPrimitive>) {
    when (valor) {
        is JsonNull -> Unit
        is JsonPrimitive -> destino[ruta] = valor
        is JsonObject -> valor.forEach { (clave, hijo) -> aplanar(if (ruta.isEmpty()) clave else "$ruta/$clave", hijo, destino) }
        is JsonArray -> valor.forEachIndexed { i, hijo -> aplanar(if (ruta.isEmpty()) "$i" else "$ruta/$i", hijo, destino) }
    }
}

// --- Unirse a una familia ---

/**
 * Añade a estos datos, los de la familia, todo lo que hay en [otros], los de este móvil. Las tiendas con el
 * mismo nombre y los productos repetidos se juntan. Los identificadores de la familia no cambian.
 */
fun Datos.masDatos(otros: Datos): Datos {
    val tiendaPorNombre = tiendas.associateBy { it.nombre }
    val tiendaDe = otros.tiendas.associate { it.id to (tiendaPorNombre[it.nombre]?.id ?: it.id) }
    val productoPorClave = productos.associateBy { claveProducto(it.nombre) }
    val suyos = otros.unirDuplicados()
    val productoDe = suyos.productos.associate { it.id to (productoPorClave[claveProducto(it.nombre)]?.id ?: it.id) }
    val usos = suyos.productos.groupBy { productoDe.getValue(it.id) }.mapValues { (_, p) -> p.sumOf { it.vecesUsado } }
    val zonas = suyos.productos.associate { productoDe.getValue(it.id) to it.zonas }
    val misListas = listas.map { it.id }.toSet()
    return copy(
        tiendas = tiendas + otros.tiendas.filter { it.nombre !in tiendaPorNombre },
        productos = productos.map { it.copy(vecesUsado = it.vecesUsado + (usos[it.id] ?: 0), zonas = zonas[it.id].orEmpty() + it.zonas) } +
            suyos.productos.filter { claveProducto(it.nombre) !in productoPorClave },
        listas = listas + suyos.listas.filter { it.id !in misListas }.mapNotNull { lista ->
            lista.copy(
                tiendaId = tiendaDe[lista.tiendaId] ?: return@mapNotNull null,
                items = lista.items.mapNotNull { item -> productoDe[item.productoId]?.let { item.copy(productoId = it) } },
            )
        },
    )
}
