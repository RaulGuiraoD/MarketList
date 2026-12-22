package marketlist.datos

/*
 * Reglas de la app. Cada función recibe los datos y devuelve unos nuevos,
 * sin guardar nada: así se pueden probar sin pantallas ni dispositivo.
 */

enum class Orden { RECIENTES, ZONAS, CANTIDAD }

const val MAX_FRECUENTES = 12

/** Primera letra en mayúscula y el resto en minúscula, como hacía la web. */
fun normalizarNombre(texto: String): String =
    texto.trim().lowercase().replaceFirstChar { it.uppercase() }

/** Convierte "12,5" o "12.50" en céntimos. Devuelve null si no es un importe válido. */
fun leerImporte(texto: String): Long? {
    val limpio = texto.trim().replace(',', '.')
    if (!Regex("""\d{1,7}(\.\d{0,2})?""").matches(limpio)) return null
    val euros = limpio.substringBefore('.').toLong()
    val centimos = limpio.substringAfter('.', "").padEnd(2, '0').toLong()
    return euros * 100 + centimos
}

// --- Tiendas ---

/** Si ya hay una tienda con ese nombre, no crea otra. */
fun Datos.anadirTienda(id: String, nombre: String, color: String, tipo: TipoTienda = TipoTienda.SUPER): Datos {
    val limpio = normalizarNombre(nombre)
    if (limpio.isEmpty() || tiendas.any { it.nombre == limpio }) return this
    return copy(tiendas = tiendas + Tienda(id, limpio, color, tipo))
}

/** No hace nada si el nombre queda vacío o ya lo tiene otra tienda. */
fun Datos.editarTienda(id: String, nombre: String, color: String, tipo: TipoTienda): Datos {
    val limpio = normalizarNombre(nombre)
    if (limpio.isEmpty() || tiendas.any { it.nombre == limpio && it.id != id }) return this
    return copy(tiendas = tiendas.map { if (it.id == id) it.copy(nombre = limpio, color = color, tipo = tipo) else it })
}

/** Borra también todas sus listas, abiertas y finalizadas. */
fun Datos.borrarTienda(id: String): Datos =
    copy(tiendas = tiendas.filterNot { it.id == id }, listas = listas.filterNot { it.tiendaId == id })

// --- Catálogo ---

/** El producto del catálogo que corresponde a ese nombre, aunque esté escrito de otra forma. */
fun Datos.productoLlamado(nombre: String): Producto? {
    val limpio = normalizarNombre(nombre)
    if (limpio.isEmpty()) return null
    val clave = claveProducto(limpio)
    return productos.find { it.nombre == limpio } ?: productos.find { claveProducto(it.nombre) == clave }
}

/**
 * Junta los productos que son el mismo escrito de varias formas. Se queda el más usado, suma los usos
 * y lo sustituye en todas las listas.
 */
fun Datos.unirDuplicados(): Datos {
    val grupos = productos.groupBy { claveProducto(it.nombre) }.values
    if (grupos.all { it.size == 1 }) return this
    val unidos = grupos.map { grupo ->
        val elegido = grupo.maxBy { it.vecesUsado }
        elegido.copy(
            vecesUsado = grupo.sumOf { it.vecesUsado },
            zonas = grupo.fold(emptyMap<TipoTienda, String>()) { zonas, producto -> zonas + producto.zonas } + elegido.zonas,
        )
    }
    val nuevoId = grupos.flatMap { grupo -> grupo.map { it.id to grupo.maxBy { p -> p.vecesUsado }.id } }.toMap()
    return copy(
        productos = unidos,
        listas = listas.map { lista ->
            val items = lista.items.map { it.copy(productoId = nuevoId[it.productoId] ?: it.productoId) }
            lista.copy(
                items = items.groupBy { it.productoId }.values.map { mismos ->
                    val comprado = mismos.all { it.comprado }
                    mismos.first().copy(
                        cantidad = mismos.sumOf { it.cantidad },
                        comprado = comprado,
                        compradoEn = if (comprado) mismos.mapNotNull { it.compradoEn }.maxOrNull() else null,
                    )
                },
            )
        },
    )
}

/** Los quita también de todas las listas en las que estén. */
fun Datos.borrarProductos(ids: Set<String>): Datos = copy(
    productos = productos.filterNot { it.id in ids },
    listas = listas.map { lista -> lista.copy(items = lista.items.filterNot { it.productoId in ids }) },
)

/** Corrige la zona de un producto en un tipo de tienda. Si es la que ya le toca por su nombre, quita la corrección. */
fun Datos.cambiarZona(productoId: String, tipo: TipoTienda, zona: String): Datos {
    if (zona !in tipo.zonas) return this
    return copy(
        productos = productos.map {
            when {
                it.id != productoId -> it
                zona == zonaDe(it.nombre, tipo) -> it.copy(zonas = it.zonas - tipo)
                else -> it.copy(zonas = it.zonas + (tipo to zona))
            }
        },
    )
}

// --- Listas ---

fun Datos.crearLista(id: String, tiendaId: String, ahora: Long): Datos {
    if (tienda(tiendaId) == null) return this
    return copy(listas = listas + ListaCompra(id = id, tiendaId = tiendaId, creadaEn = ahora))
}

/** Solo borra listas abiertas: las finalizadas se borran desde el historial. */
fun Datos.borrarListaAbierta(listaId: String): Datos =
    copy(listas = listas.filterNot { it.id == listaId && !it.finalizada })

fun Datos.cambiarTienda(listaId: String, tiendaId: String): Datos {
    if (tienda(tiendaId) == null) return this
    return conLista(listaId) { it.copy(tiendaId = tiendaId) }
}

fun Datos.finalizarLista(listaId: String, totalCentimos: Long, ahora: Long): Datos {
    val lista = lista(listaId) ?: return this
    val cerrada = conLista(listaId) {
        it.copy(
            finalizada = true,
            finalizadaEn = it.finalizadaEn ?: ahora,
            totalCentimos = totalCentimos,
            items = it.items.map { item -> item.copy(comprado = true) },
        )
    }
    return if (lista.finalizada) cerrada else cerrada.sumarUsos(lista, signo = 1)
}

/**
 * Finaliza la compra y pasa lo que quedó sin tachar a una lista nueva de la misma tienda, con sus cantidades.
 * Lo que pasa sale de la compra cerrada: no se ha comprado y no debe contar en las estadísticas.
 */
fun Datos.finalizarPasandoPendientes(
    listaId: String,
    nuevaListaId: String,
    totalCentimos: Long,
    ahora: Long,
    nuevoId: () -> String,
): Datos {
    val lista = lista(listaId) ?: return this
    val pendientes = pendientes(lista).map { it.item }
    if (lista.finalizada || pendientes.isEmpty()) return finalizarLista(listaId, totalCentimos, ahora)
    return crearLista(nuevaListaId, lista.tiendaId, ahora)
        .conLista(nuevaListaId) {
            it.copy(items = pendientes.mapIndexed { i, item -> ItemLista(nuevoId(), item.productoId, item.cantidad, orden = i) })
        }
        .conLista(listaId) { it.copy(items = it.items - pendientes.toSet()) }
        .finalizarLista(listaId, totalCentimos, ahora)
}

/** Vuelve a abrir una compra: quita el importe y resta los usos que sumó al finalizarla. */
fun Datos.reabrirLista(listaId: String): Datos {
    val lista = lista(listaId) ?: return this
    if (!lista.finalizada) return this
    return conLista(listaId) { it.copy(finalizada = false, totalCentimos = 0) }.sumarUsos(lista, signo = -1)
}

fun Datos.borrarListasFinalizadas(ids: Set<String>): Datos =
    copy(listas = listas.filterNot { it.finalizada && it.id in ids })

private fun Datos.sumarUsos(lista: ListaCompra, signo: Int): Datos {
    val usos = lista.items.associate { it.productoId to it.cantidad }
    return copy(
        productos = productos.map { producto ->
            val cantidad = usos[producto.id] ?: return@map producto
            producto.copy(vecesUsado = (producto.vecesUsado + signo * cantidad).coerceAtLeast(0))
        },
    )
}

// --- Productos dentro de una lista ---

/** Añade el producto, o suma la cantidad si ya estaba en la lista, aunque se haya escrito de otra forma. */
fun Datos.anadirProducto(
    listaId: String,
    nombre: String,
    nuevoId: () -> String,
    cantidad: Int = 1,
): Datos {
    val limpio = normalizarNombre(nombre)
    val lista = lista(listaId)
    if (limpio.isEmpty() || lista == null || lista.finalizada) return this

    val existente = productoLlamado(limpio)
    val producto = existente ?: Producto(nuevoId(), limpio)
    val catalogo = if (existente == null) productos + producto else productos

    return copy(productos = catalogo).conLista(listaId) {
        if (it.items.any { item -> item.productoId == producto.id }) {
            it.copy(
                items = it.items.map { item ->
                    if (item.productoId == producto.id) item.copy(cantidad = item.cantidad + cantidad) else item
                },
            )
        } else {
            val orden = (it.items.maxOfOrNull { item -> item.orden } ?: -1) + 1
            it.copy(items = it.items + ItemLista(nuevoId(), producto.id, cantidad, orden = orden))
        }
    }
}

/** La cantidad nunca baja de 1: para quitar un producto está [quitarItem]. */
fun Datos.cambiarCantidad(listaId: String, itemId: String, diferencia: Int): Datos =
    conItem(listaId, itemId) { it.copy(cantidad = (it.cantidad + diferencia).coerceAtLeast(1)) }

fun Datos.alternarComprado(listaId: String, itemId: String, ahora: Long): Datos =
    conItem(listaId, itemId) { it.copy(comprado = !it.comprado, compradoEn = if (it.comprado) null else ahora) }

fun Datos.quitarItem(listaId: String, itemId: String): Datos =
    conLista(listaId) { it.copy(items = it.items.filterNot { item -> item.id == itemId }) }

// --- Consultas para las pantallas ---

/** [zona] es la que tiene el producto en la tienda de la lista. */
data class Fila(val item: ItemLista, val producto: Producto, val zona: String)

fun Datos.tipoDe(lista: ListaCompra): TipoTienda = tienda(lista.tiendaId)?.tipo ?: TipoTienda.SUPER

/** Filas de una lista ya ordenadas. Los comprados van siempre al final. */
fun Datos.filas(lista: ListaCompra, orden: Orden): List<Fila> {
    val porId = productos.associateBy { it.id }
    val tipo = tipoDe(lista)
    // Los items se guardan en el orden en que se añaden: al revés, los recientes van primero.
    val filas = lista.items.asReversed().mapNotNull { item -> porId[item.productoId]?.let { Fila(item, it, it.zonaEn(tipo)) } }
    val comparador = when (orden) {
        Orden.RECIENTES -> compareBy<Fila> { it.item.comprado }
        Orden.ZONAS -> compareBy<Fila>({ it.item.comprado }, { it.zona }, { it.producto.nombre })
        Orden.CANTIDAD -> compareBy<Fila>({ it.item.comprado }, { -it.item.cantidad }, { it.producto.nombre })
    }
    return filas.sortedWith(comparador)
}

/** Lo que queda sin tachar, en el orden en que se añadió. */
fun Datos.pendientes(lista: ListaCompra): List<Fila> =
    filas(lista, Orden.RECIENTES).filterNot { it.item.comprado }.asReversed()

fun Datos.frecuentes(): List<Producto> =
    productos.sortedByDescending { it.vecesUsado }.take(MAX_FRECUENTES)

/**
 * Productos que se ofrecen mientras se escribe, los más usados primero. Sin texto, los que aún no están
 * pendientes en la lista. Con texto, los que empiezan así y después los que tienen otra palabra que empieza así.
 */
fun Datos.sugerencias(lista: ListaCompra, texto: String, cantidad: Int = 8): List<Producto> {
    val porUso = productos.sortedByDescending { it.vecesUsado }
    val buscado = sinTildes(texto.trim())
    if (buscado.isEmpty()) {
        val pendientes = lista.items.filterNot { it.comprado }.map { it.productoId }.toSet()
        return porUso.filterNot { it.id in pendientes }.take(cantidad)
    }
    val (empiezan, resto) = porUso.partition { sinTildes(it.nombre).startsWith(buscado) }
    val otraPalabra = resto.filter { producto -> palabras(producto.nombre).any { it.startsWith(buscado) } }
    return (empiezan + otraPalabra).filterNot { sinTildes(it.nombre) == buscado }.take(cantidad)
}

fun Datos.listasAbiertas(): List<ListaCompra> =
    listas.filterNot { it.finalizada }.sortedByDescending { it.creadaEn }

/** Suma de las compras finalizadas entre dos fechas: [desde] incluida, [hasta] no. */
fun Datos.gastoEntre(desde: Long, hasta: Long): Long =
    listas.filter { it.finalizada && (it.finalizadaEn ?: 0) in desde until hasta }.sumOf { it.totalCentimos }

/** Compras finalizadas, la más reciente primero. */
fun Datos.historial(): List<ListaCompra> =
    listas.filter { it.finalizada }.sortedByDescending { it.finalizadaEn ?: it.creadaEn }

/** Catálogo por orden alfabético. La búsqueda no distingue mayúsculas ni tildes. */
fun Datos.catalogo(busqueda: String = ""): List<Producto> {
    val buscado = sinTildes(busqueda.trim())
    return productos.filter { buscado in sinTildes(it.nombre) }.sortedBy { sinTildes(it.nombre) }
}

// --- Estadísticas ---

/** Gasto de cada mes con compras finalizadas, el más reciente primero. [mesDe] da el mes de una fecha. */
fun <M : Comparable<M>> Datos.gastoPorMes(mesDe: (Long) -> M): List<Pair<M, Long>> =
    historial().groupBy { mesDe(it.finalizadaEn ?: it.creadaEn) }
        .map { (mes, compras) -> mes to compras.sumOf { it.totalCentimos } }
        .sortedByDescending { it.first }

fun Datos.masComprados(cantidad: Int = 5): List<Producto> =
    productos.filter { it.vecesUsado > 0 }.sortedByDescending { it.vecesUsado }.take(cantidad)

data class GastoTienda(val tienda: Tienda, val totalCentimos: Long, val visitas: Int)

fun Datos.gastoPorTienda(): List<GastoTienda> {
    val compras = historial().groupBy { it.tiendaId }
    return tiendas.mapNotNull { tienda ->
        compras[tienda.id]?.let { suyas -> GastoTienda(tienda, suyas.sumOf { it.totalCentimos }, suyas.size) }
    }.sortedByDescending { it.totalCentimos }
}

// --- Paginación ---

/** Trozo visible de una lista larga. Las páginas empiezan en 0. */
data class Pagina<T>(val elementos: List<T>, val numero: Int, val total: Int)

/** Si la página pedida ya no existe (por ejemplo, tras borrar), devuelve la última. */
fun <T> List<T>.pagina(numero: Int, tamano: Int): Pagina<T> {
    val total = ((size + tamano - 1) / tamano).coerceAtLeast(1)
    val actual = numero.coerceIn(0, total - 1)
    return Pagina(drop(actual * tamano).take(tamano), actual, total)
}

/** Números que se muestran en el paginador: primera, última y las cercanas. null es un salto ("…"). */
fun paginasVisibles(actual: Int, total: Int): List<Int?> {
    val cercanas = (0 until total).filter { it == 0 || it == total - 1 || it in actual - 1..actual + 1 }
    return buildList {
        cercanas.forEachIndexed { i, numero ->
            val anterior = cercanas.getOrNull(i - 1)
            if (anterior != null && numero - anterior == 2) add(numero - 1) // Un hueco de una página se enseña entero.
            if (anterior != null && numero - anterior > 2) add(null)
            add(numero)
        }
    }
}

// --- Utilidades internas ---

private fun Datos.conLista(id: String, cambio: (ListaCompra) -> ListaCompra): Datos =
    copy(listas = listas.map { if (it.id == id) cambio(it) else it })

private fun Datos.conItem(listaId: String, itemId: String, cambio: (ItemLista) -> ItemLista): Datos =
    conLista(listaId) { lista -> lista.copy(items = lista.items.map { if (it.id == itemId) cambio(it) else it }) }
