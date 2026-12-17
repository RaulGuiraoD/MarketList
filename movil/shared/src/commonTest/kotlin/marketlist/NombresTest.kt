package marketlist

import marketlist.datos.*
import kotlin.test.*

class NombresTest {
    private var contador = 0
    private val id = { "id${contador++}" }
    private val base = Datos().anadirTienda("t1", "Lidl", "#0050aa").crearLista("l1", "t1", ahora = 1)

    private fun con(vararg nombres: String) = nombres.fold(base) { datos, n -> datos.anadirProducto("l1", n, id) }
    private fun Datos.ofrece(texto: String) = sugerencias(lista("l1")!!, texto).map { it.nombre }

    @Test
    fun elMismoProductoEscritoDeOtraForma() {
        listOf(
            "jamon de york" to "Jamón york",
            "Tomates" to "tomate",
            "limón" to "Limones",
            "pechugas de pollo" to "Pechuga pollo",
            "Coca-cola" to "coca cola",
            "papel de cocina" to "Papel  cocina",
            "champú" to "champu",
        ).forEach { (a, b) -> assertEquals(claveProducto(a), claveProducto(b), "$a / $b") }
    }

    @Test
    fun productosDistintosNoSeJuntan() {
        listOf(
            "leche" to "leche sin lactosa",
            "leche con cacao" to "leche sin cacao",
            "jamón york" to "jamón serrano",
            "pan" to "pan de molde",
            "tomate" to "tomate frito",
            "arroz con leche" to "leche de arroz",
            "pera" to "pero",
            "sal" to "salsa",
            "caña" to "cana",
            "agua 1l" to "agua 5l",
        ).forEach { (a, b) -> assertNotEquals(claveProducto(a), claveProducto(b), "$a / $b") }
    }

    @Test
    fun ningunProductoDeLaWebSeConfundeConOtroDeOtraZona() {
        // "Atún" está en General y "Atun" en Despensa porque las zonas aún distinguen tildes: son el mismo producto.
        zonasDeLaWeb.filter { it.second != ZONA_GENERAL }.groupBy { claveProducto(it.first) }.values.forEach { grupo ->
            assertEquals(1, grupo.map { it.second }.distinct().size, "$grupo")
        }
    }

    @Test
    fun anadirConOtroNombreUsaElQueYaHabia() {
        val datos = con("Jamon de york", "jamón york")
        assertEquals(listOf("Jamon de york"), datos.productos.map { it.nombre })
        assertEquals(2, datos.listas.single().items.single().cantidad)
    }

    @Test
    fun unirDuplicadosConservaCantidadesYUsos() {
        val datos = base.copy(
            productos = listOf(Producto("a", "Tomate", vecesUsado = 2), Producto("b", "Tomates", "Frutas y Verduras", 2), Producto("c", "Pan", vecesUsado = 1)),
            listas = listOf(
                base.listas.single().copy(
                    items = listOf(ItemLista("1", "a", 1, comprado = true), ItemLista("2", "c", 1), ItemLista("3", "b", 3)),
                ),
            ),
        ).unirDuplicados()
        assertEquals(listOf(Producto("a", "Tomate", "Frutas y Verduras", 4), Producto("c", "Pan", vecesUsado = 1)), datos.productos)
        assertEquals(listOf(ItemLista("1", "a", 4, comprado = false), ItemLista("2", "c", 1)), datos.listas.single().items)
        assertEquals(datos, datos.unirDuplicados())
    }

    @Test
    fun sinEscribirSeOfreceLoMasUsadoQueNoEstaPendiente() {
        val datos = con("Pan", "Leche", "Queso").finalizarLista("l1", 0, 2).reabrirLista("l1")
            .let { d -> d.copy(productos = d.productos.map { it.copy(vecesUsado = it.nombre.length) }) }
        val item = datos.listas.single().items
        val soloPan = datos.copy(listas = datos.listas.map { it.copy(items = item.take(1).map { i -> i.copy(comprado = false) }) })
        assertEquals(listOf("Leche", "Queso"), soloPan.ofrece(""))
    }

    @Test
    fun alEscribirSeBuscaPorElPrincipioDeCadaPalabra() {
        val datos = con("Pan de molde", "Empanada", "Queso de untar", "Pañuelos", "Jamón")
        assertEquals(listOf("Pan de molde", "Pañuelos"), datos.ofrece("pan")) // Sin eñe también se encuentra.
        assertEquals(listOf("Pañuelos"), datos.ofrece("pañ"))
        assertEquals(listOf("Pan de molde"), datos.ofrece("mol"))
        assertEquals(listOf("Jamón"), datos.ofrece("JAMO"))
        assertEquals(emptyList(), datos.ofrece("jamon"))
        assertEquals(emptyList(), datos.ofrece("xyz"))
    }

    @Test
    fun seDistinguenLasVersionesNuevas() {
        assertTrue(esMasNueva("v1.1.0", "1.0.0"))
        assertTrue(esMasNueva("v1.10.0", "1.9.2"))
        assertTrue(esMasNueva("2.0", "1.9.9"))
        listOf("v1.1.0" to "1.1.0", "1.0.0" to "1.1.0", "1.1" to "1.1.0", "v1.1.0" to "1.1.0-prueba", "beta" to "1.0.0")
            .forEach { (publicada, instalada) -> assertFalse(esMasNueva(publicada, instalada), publicada) }
    }
}
