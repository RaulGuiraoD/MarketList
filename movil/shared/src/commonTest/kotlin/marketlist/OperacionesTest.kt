package marketlist

import marketlist.datos.*
import kotlin.test.*

class OperacionesTest {
    private var contador = 0
    private val id = { "id${contador++}" }

    private val base = Datos()
        .anadirTienda("t1", "mercadona", "#2d5a27")
        .anadirTienda("t2", "Lidl", "#0050aa")
        .crearLista("l1", "t1", ahora = 1_000)

    private fun Datos.nombres(orden: Orden) = filas(lista("l1")!!, orden).map { it.producto.nombre }
    private fun Datos.itemDe(nombre: String) = filas(lista("l1")!!, Orden.RECIENTES).first { it.producto.nombre == nombre }.item

    @Test
    fun noSeRepitenTiendas() {
        assertEquals(listOf("Mercadona", "Lidl"), base.anadirTienda("t3", " MERCADONA ", "#000000").tiendas.map { it.nombre })
        assertEquals(base, base.anadirTienda("t3", "   ", "#000000"))
    }

    @Test
    fun anadirUnProductoRepetidoSumaLaCantidad() {
        val datos = base.anadirProducto("l1", "leche", id).anadirProducto("l1", " LECHE ", id)
        assertEquals(1, datos.productos.size)
        assertEquals(2, datos.itemDe("Leche").cantidad)
        assertEquals("Lácteos y Frío", datos.productos.single().zonaEn(TipoTienda.SUPER))
    }

    @Test
    fun losCompradosBajanAlFinal() {
        val datos = base.anadirProducto("l1", "Leche", id).anadirProducto("l1", "Pan", id).anadirProducto("l1", "Pollo", id)
        assertEquals(listOf("Pollo", "Pan", "Leche"), datos.nombres(Orden.RECIENTES))
        val tachado = datos.alternarComprado("l1", datos.itemDe("Pollo").id, 7)
        assertEquals(listOf("Pan", "Leche", "Pollo"), tachado.nombres(Orden.RECIENTES))
        assertEquals(listOf("Leche", "Pan", "Pollo"), tachado.nombres(Orden.ZONAS))
    }

    @Test
    fun alTacharSeGuardaLaHora() {
        val datos = base.anadirProducto("l1", "Pan", id).anadirProducto("l1", "Leche", id)
        val tachado = datos.alternarComprado("l1", datos.itemDe("Pan").id, ahora = 500)
        assertEquals(500, tachado.itemDe("Pan").compradoEn)
        assertEquals(datos, tachado.alternarComprado("l1", datos.itemDe("Pan").id, ahora = 600))
        // Lo que se cierra sin tachar cuenta como comprado, pero no se sabe cuándo se cogió.
        val cerrada = tachado.finalizarLista("l1", 0, 700)
        assertEquals(listOf(500L, null), listOf("Pan", "Leche").map { cerrada.itemDe(it).compradoEn })
    }

    @Test
    fun ordenarPorCantidadPoneAntesLoQueMasHay() {
        val datos = base.anadirProducto("l1", "Leche", id, 2).anadirProducto("l1", "Pan", id, 6).anadirProducto("l1", "Agua", id, 2)
        assertEquals(listOf("Pan", "Agua", "Leche"), datos.nombres(Orden.CANTIDAD))
    }

    @Test
    fun laCantidadNoBajaDeUno() {
        val datos = base.anadirProducto("l1", "Pan", id)
        assertEquals(1, datos.cambiarCantidad("l1", datos.itemDe("Pan").id, -1).itemDe("Pan").cantidad)
        assertEquals(2, datos.cambiarCantidad("l1", datos.itemDe("Pan").id, 1).itemDe("Pan").cantidad)
    }

    @Test
    fun finalizarSumaLosUsosUnaSolaVez() {
        val cerrada = base.anadirProducto("l1", "Pan", id, 3).finalizarLista("l1", 1250, ahora = 2_000)
        assertEquals(3, cerrada.productos.single().vecesUsado)
        assertTrue(cerrada.itemDe("Pan").comprado)
        assertEquals(1250, cerrada.gastoEntre(2_000, 3_000))
        assertEquals(0, cerrada.gastoEntre(0, 2_000))
        assertTrue(cerrada.listasAbiertas().isEmpty())
        assertEquals(3, cerrada.finalizarLista("l1", 1300, ahora = 5_000).productos.single().vecesUsado)
    }

    @Test
    fun unaListaFinalizadaNoSeBorraDesdeInicioNiAdmiteProductos() {
        val cerrada = base.finalizarLista("l1", 0, ahora = 2_000)
        assertEquals(cerrada, cerrada.borrarListaAbierta("l1"))
        assertEquals(cerrada, cerrada.anadirProducto("l1", "Pan", id))
        assertTrue(base.borrarListaAbierta("l1").listas.isEmpty())
    }

    @Test
    fun seLeenImportesConComaYConPunto() {
        assertEquals(1250, leerImporte("12,5"))
        assertEquals(1299, leerImporte(" 12.99 "))
        assertEquals(4000, leerImporte("40"))
        listOf("", "abc", "-3", "1.999", "12,5,0").forEach { assertNull(leerImporte(it), it) }
    }

    @Test
    fun editarUnaTiendaNoPermiteRepetirNombre() {
        assertEquals("Aldi", base.editarTienda("t2", " aldi ", "#111111", TipoTienda.SUPER).tienda("t2")?.nombre)
        assertEquals("#111111", base.editarTienda("t2", "lidl", "#111111", TipoTienda.SUPER).tienda("t2")?.color)
        assertEquals(base, base.editarTienda("t2", "Mercadona", "#111111", TipoTienda.SUPER))
    }

    @Test
    fun borrarUnaTiendaBorraSoloSusListas() {
        val datos = base.crearLista("l2", "t2", 5).finalizarLista("l1", 100, 10).borrarTienda("t1")
        assertEquals(listOf("l2"), datos.listas.map { it.id })
        assertEquals(listOf("Lidl"), datos.tiendas.map { it.nombre })
    }

    @Test
    fun borrarUnProductoLoQuitaDeLasListas() {
        val datos = base.anadirProducto("l1", "Pan", id).anadirProducto("l1", "Leche", id)
        val pan = datos.productos.first { it.nombre == "Pan" }.id
        val queda = datos.borrarProductos(setOf(pan))
        assertEquals(listOf("Leche"), queda.productos.map { it.nombre })
        assertEquals(listOf("Leche"), queda.nombres(Orden.RECIENTES))
    }

    private val aMedias = base.anadirProducto("l1", "Leche", id, 2).anadirProducto("l1", "Pan", id).anadirProducto("l1", "Huevos", id, 3)
        .let { it.alternarComprado("l1", it.itemDe("Pan").id, 7) }

    @Test
    fun losPendientesSonLosQueNoEstanTachados() {
        assertEquals(listOf("Leche", "Huevos"), aMedias.pendientes(aMedias.lista("l1")!!).map { it.producto.nombre })
    }

    @Test
    fun loQueFaltaPasaAUnaListaNuevaDeLaMismaTienda() {
        val datos = aMedias.finalizarPasandoPendientes("l1", "l9", 1250, ahora = 2_000, nuevoId = id)
        val nueva = datos.listasAbiertas().single()
        assertEquals(listOf("l9", "t1"), listOf(nueva.id, nueva.tiendaId))
        assertEquals(2_000, nueva.creadaEn)
        assertEquals(
            listOf(Triple("Leche", 2, false), Triple("Huevos", 3, false)),
            nueva.items.sortedBy { it.orden }.map { Triple(datos.producto(it.productoId)!!.nombre, it.cantidad, it.comprado) },
        )
        // La compra cerrada se queda solo con lo comprado, y solo eso cuenta en las estadísticas.
        val cerrada = datos.historial().single()
        assertEquals(1250, cerrada.totalCentimos)
        assertEquals(listOf("Pan"), datos.nombres(Orden.RECIENTES))
        assertEquals(mapOf("Leche" to 0, "Pan" to 1, "Huevos" to 0), datos.productos.associate { it.nombre to it.vecesUsado })
    }

    @Test
    fun sinPendientesOYaCerradaNoSeCreaOtraLista() {
        val tachada = base.anadirProducto("l1", "Pan", id).let { it.alternarComprado("l1", it.itemDe("Pan").id, 7) }
        val cerrada = tachada.finalizarLista("l1", 500, 2_000)
        assertEquals(cerrada, tachada.finalizarPasandoPendientes("l1", "l9", 500, 2_000, id))
        assertEquals(cerrada, cerrada.finalizarPasandoPendientes("l1", "l9", 500, 3_000, id))
        assertEquals(base, base.finalizarPasandoPendientes("otra", "l9", 500, 2_000, id))
    }

    @Test
    fun reabrirRestaLosUsosYElImporte() {
        val abierta = base.anadirProducto("l1", "Pan", id, 3).finalizarLista("l1", 1250, 2_000).reabrirLista("l1")
        assertEquals(0, abierta.productos.single().vecesUsado)
        assertEquals(0, abierta.lista("l1")?.totalCentimos)
        assertEquals(1, abierta.listasAbiertas().size)
        assertEquals(abierta, abierta.reabrirLista("l1"))
    }

    @Test
    fun elHistorialNoBorraListasAbiertas() {
        val datos = base.crearLista("l2", "t2", 5).finalizarLista("l2", 100, 10)
        assertEquals(listOf("l1"), datos.borrarListasFinalizadas(setOf("l1", "l2")).listas.map { it.id })
    }

    @Test
    fun elCatalogoIgnoraTildesAlOrdenarYBuscar() {
        val datos = listOf("Zumo", "Atún", "Ñoras", "Nata", "Ázucar").fold(base) { d, n -> d.anadirProducto("l1", n, id) }
        assertEquals(listOf("Atún", "Ázucar", "Nata", "Ñoras", "Zumo"), datos.catalogo().map { it.nombre })
        assertEquals(listOf("Atún"), datos.catalogo("ATUN").map { it.nombre })
    }

    @Test
    fun lasEstadisticasAgrupanPorMesYPorTienda() {
        val datos = base.crearLista("l2", "t2", 5).crearLista("l3", "t2", 6)
            .finalizarLista("l1", 1000, 110).finalizarLista("l2", 2500, 120).finalizarLista("l3", 500, 210)
        assertEquals(listOf(2L to 500L, 1L to 3500L), datos.gastoPorMes { it / 100 })
        assertEquals(
            listOf(Triple("Lidl", 3000L, 2), Triple("Mercadona", 1000L, 1)),
            datos.gastoPorTienda().map { Triple(it.tienda.nombre, it.totalCentimos, it.visitas) },
        )
        assertEquals(listOf("l3", "l2", "l1"), datos.historial().map { it.id })
    }

    @Test
    fun laPaginacionNoPierdeNiRepiteElementos() {
        val todos = (1..45).toList()
        assertEquals(todos, (0..2).flatMap { todos.pagina(it, 20).elementos })
        assertEquals(3, todos.pagina(0, 20).total)
        assertEquals((41..45).toList(), todos.pagina(99, 20).elementos)
        assertEquals(1, (1..20).toList().pagina(0, 20).total)
        assertEquals(Pagina(emptyList<Int>(), 0, 1), emptyList<Int>().pagina(3, 20))
    }

    @Test
    fun elPaginadorMuestraLasPaginasCercanas() {
        assertEquals(listOf<Int?>(0, 1, 2), paginasVisibles(1, 3))
        assertEquals(listOf(0, null, 4, 5, 6, null, 9), paginasVisibles(5, 10))
        assertEquals(listOf(0, 1, 2, 3, null, 9), paginasVisibles(2, 10))
        assertEquals(listOf(0, 1, 2, 3, 4, null, 9), paginasVisibles(3, 10))
    }
}
