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
    fun lasZonasCoincidenConLasDeLaWeb() {
        zonasDeLaWeb.forEach { (nombre, zona) -> assertEquals(zona, zonaDe(nombre), nombre) }
    }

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
        assertEquals("Lácteos y Frío", datos.productos.single().zona)
    }

    @Test
    fun losCompradosBajanAlFinal() {
        val datos = base.anadirProducto("l1", "Leche", id).anadirProducto("l1", "Pan", id).anadirProducto("l1", "Pollo", id)
        assertEquals(listOf("Pollo", "Pan", "Leche"), datos.nombres(Orden.RECIENTES))
        val tachado = datos.alternarComprado("l1", datos.itemDe("Pollo").id)
        assertEquals(listOf("Pan", "Leche", "Pollo"), tachado.nombres(Orden.RECIENTES))
        assertEquals(listOf("Leche", "Pan", "Pollo"), tachado.nombres(Orden.ZONAS))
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
}
