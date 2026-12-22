package marketlist

import marketlist.datos.*
import kotlin.test.*

class ZonasTest {
    @Test
    fun cadaProductoCaeEnSuZona() {
        val fallos = productosDePrueba.flatMap { (tipo, productos) ->
            productos.filter { (nombre, zona) -> zonaDe(nombre, tipo) != zona }
                .map { (nombre, zona) -> "$tipo: $nombre -> ${zonaDe(nombre, tipo)}, se esperaba $zona" }
        }
        assertTrue(fallos.isEmpty(), fallos.joinToString("\n", prefix = "\n"))
    }

    @Test
    fun ningunaPalabraEstaEnDosZonasDelMismoTipo() {
        palabrasPorZona.forEach { (tipo, zonas) ->
            val donde = zonas.flatMap { (zona, texto) ->
                texto.split(',', '\n').map { it.trim(' ', '!', '?') }.filter { it.isNotEmpty() }.map { claveProducto(it) to zona }
            }.distinct()
            val repetidas = donde.groupBy({ it.first }, { it.second }).filterValues { it.size > 1 }
            assertTrue(repetidas.isEmpty(), "$tipo: $repetidas")
        }
    }

    @Test
    fun daIgualEscribirConTildesMayusculasOPlural() {
        listOf("atún", "ATUN", "Atunes", " atún ").forEach { assertEquals("Despensa y Latas", zonaDe(it), it) }
    }

    @Test
    fun laZonaDependeDelTipoDeTienda() {
        val base = Datos().anadirTienda("s", "Lidl", "#1").anadirTienda("m", "Kiwoko", "#2", TipoTienda.MASCOTAS)
        val zonas = listOf("s", "m").map { tienda ->
            val datos = base.crearLista("l", tienda, 1).anadirProducto("l", "Pienso", { "id" })
            datos.filas(datos.lista("l")!!, Orden.ZONAS).single().zona
        }
        assertEquals(listOf("Mascotas", "Comida"), zonas)
    }

    @Test
    fun laZonaCorregidaValeSoloParaEseTipoDeTienda() {
        val datos = Datos(productos = listOf(Producto("p", "Pan")))
        val corregido = datos.cambiarZona("p", TipoTienda.SUPER, "Congelados")
        assertEquals("Congelados", corregido.producto("p")!!.zonaEn(TipoTienda.SUPER))
        assertEquals(ZONA_GENERAL, corregido.producto("p")!!.zonaEn(TipoTienda.ROPA))
        // Volver a la que le toca por su nombre quita la corrección, y una zona de otro tipo de tienda no vale.
        assertEquals(datos, corregido.cambiarZona("p", TipoTienda.SUPER, "Panadería y Dulces"))
        assertEquals(datos, datos.cambiarZona("p", TipoTienda.SUPER, "Calzado"))
    }

    @Test
    fun todosLosTiposTienenGeneralAlFinal() {
        TipoTienda.entries.forEach {
            assertEquals(ZONA_GENERAL, it.zonas.last())
            assertEquals(it.zonas.distinct(), it.zonas)
        }
    }
}
