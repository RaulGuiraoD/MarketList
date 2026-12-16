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
fun Datos.anadirTienda(id: String, nombre: String, color: String): Datos {
    val limpio = normalizarNombre(nombre)
    if (limpio.isEmpty() || tiendas.any { it.nombre == limpio }) return this
    return copy(tiendas = tiendas + Tienda(id, limpio, color))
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

/** Añade el producto, o suma la cantidad si ya estaba en la lista. */
fun Datos.anadirProducto(
    listaId: String,
    nombre: String,
    nuevoId: () -> String,
    cantidad: Int = 1,
): Datos {
    val limpio = normalizarNombre(nombre)
    val lista = lista(listaId)
    if (limpio.isEmpty() || lista == null || lista.finalizada) return this

    val existente = productos.find { it.nombre == limpio }
    val producto = when {
        existente == null -> Producto(nuevoId(), limpio, zonaDe(limpio))
        existente.zona == ZONA_GENERAL -> existente.copy(zona = zonaDe(limpio))
        else -> existente
    }
    val catalogo =
        if (existente == null) productos + producto
        else productos.map { if (it.id == producto.id) producto else it }

    return copy(productos = catalogo).conLista(listaId) {
        if (it.items.any { item -> item.productoId == producto.id }) {
            it.copy(
                items = it.items.map { item ->
                    if (item.productoId == producto.id) item.copy(cantidad = item.cantidad + cantidad) else item
                },
            )
        } else {
            it.copy(items = it.items + ItemLista(nuevoId(), producto.id, cantidad))
        }
    }
}

/** La cantidad nunca baja de 1: para quitar un producto está [quitarItem]. */
fun Datos.cambiarCantidad(listaId: String, itemId: String, diferencia: Int): Datos =
    conItem(listaId, itemId) { it.copy(cantidad = (it.cantidad + diferencia).coerceAtLeast(1)) }

fun Datos.alternarComprado(listaId: String, itemId: String): Datos =
    conItem(listaId, itemId) { it.copy(comprado = !it.comprado) }

fun Datos.quitarItem(listaId: String, itemId: String): Datos =
    conLista(listaId) { it.copy(items = it.items.filterNot { item -> item.id == itemId }) }

// --- Consultas para las pantallas ---

data class Fila(val item: ItemLista, val producto: Producto)

/** Filas de una lista ya ordenadas. Los comprados van siempre al final. */
fun Datos.filas(lista: ListaCompra, orden: Orden): List<Fila> {
    val porId = productos.associateBy { it.id }
    // Los items se guardan en el orden en que se añaden: al revés, los recientes van primero.
    val filas = lista.items.asReversed().mapNotNull { item -> porId[item.productoId]?.let { Fila(item, it) } }
    val comparador = when (orden) {
        Orden.RECIENTES -> compareBy<Fila> { it.item.comprado }
        Orden.ZONAS -> compareBy<Fila>({ it.item.comprado }, { it.producto.zona }, { it.producto.nombre })
        Orden.CANTIDAD -> compareBy<Fila>({ it.item.comprado }, { -it.item.cantidad }, { it.producto.nombre })
    }
    return filas.sortedWith(comparador)
}

fun Datos.frecuentes(): List<Producto> =
    productos.sortedByDescending { it.vecesUsado }.take(MAX_FRECUENTES)

fun Datos.listasAbiertas(): List<ListaCompra> =
    listas.filterNot { it.finalizada }.sortedByDescending { it.creadaEn }

/** Suma de las compras finalizadas entre dos fechas: [desde] incluida, [hasta] no. */
fun Datos.gastoEntre(desde: Long, hasta: Long): Long =
    listas.filter { it.finalizada && (it.finalizadaEn ?: 0) in desde until hasta }.sumOf { it.totalCentimos }

// --- Utilidades internas ---

private fun Datos.conLista(id: String, cambio: (ListaCompra) -> ListaCompra): Datos =
    copy(listas = listas.map { if (it.id == id) cambio(it) else it })

private fun Datos.conItem(listaId: String, itemId: String, cambio: (ItemLista) -> ItemLista): Datos =
    conLista(listaId) { lista -> lista.copy(items = lista.items.map { if (it.id == itemId) cambio(it) else it }) }
