package marketlist

import marketlist.datos.*
import kotlin.test.*

internal class AlmacenEnMemoria(var texto: String? = null) : Almacen {
    var apartado: String? = null
    override fun leer() = texto
    override fun guardar(texto: String) { this.texto = texto }
    override fun apartar(texto: String) { apartado = texto }
}

class RepositorioTest {
    @Test
    fun losDatosSiguenAlVolverAAbrir() {
        val almacen = AlmacenEnMemoria()
        Repositorio(almacen).cambiar { anadirTienda("t1", "Lidl", "#0050aa").crearLista("l1", "t1", 5) }
        val datos = Repositorio(almacen).datos.value
        assertEquals("Lidl", datos.tienda("t1")?.nombre)
        assertEquals("l1", datos.listas.single().id)
    }

    @Test
    fun losDatosDeLaVersion1SeConservan() {
        val v1 = """{"version":1,"perfil":{"nombre":"Ana","apellidos":"","presupuestoCentimos":30000},""" +
            """"tiendas":[{"id":"t1","nombre":"Lidl","color":"#0050aa"}],"productos":[],"listas":[]}"""
        val almacen = AlmacenEnMemoria(v1)
        val datos = Repositorio(almacen).datos.value
        assertNull(almacen.apartado)
        assertEquals(Perfil("Ana", "", 30000), datos.perfil)
        assertEquals("Lidl", datos.tiendas.single().nombre)
        assertEquals(Datos.VERSION_ACTUAL, datos.version)
    }

    @Test
    fun alActualizarSeJuntanLosProductosRepetidos() {
        val v2 = """{"version":2,"tiendas":[{"id":"t1","nombre":"Lidl","color":"#0050aa"}],"productos":[""" +
            """{"id":"a","nombre":"Jamon york","vecesUsado":1},{"id":"b","nombre":"Jamón de york","vecesUsado":4}],""" +
            """"listas":[{"id":"l1","tiendaId":"t1","creadaEn":1,"items":[{"id":"i","productoId":"a","cantidad":2}]}]}"""
        val datos = Repositorio(AlmacenEnMemoria(v2)).datos.value
        assertEquals(listOf(Producto("b", "Jamón de york", vecesUsado = 5)), datos.productos)
        assertEquals("b", datos.listas.single().items.single().productoId)
    }

    @Test
    fun losDatosDeLaVersion4SeConservan() {
        val v4 = """{"version":4,"tiendas":[{"id":"t1","nombre":"Lidl","color":"#0050aa"}],"productos":[""" +
            """{"id":"a","nombre":"Champú","zona":"General","vecesUsado":3}],"listas":[{"id":"l1","tiendaId":"t1","creadaEn":1,""" +
            """"items":[{"id":"i","productoId":"a","cantidad":2,"comprado":true,"orden":0}]}]}"""
        val almacen = AlmacenEnMemoria(v4)
        val datos = Repositorio(almacen).datos.value
        assertNull(almacen.apartado)
        assertEquals(TipoTienda.SUPER, datos.tiendas.single().tipo)
        assertEquals(listOf(Producto("a", "Champú", 3)), datos.productos)
        assertEquals("Higiene y Cuidado", datos.productos.single().zonaEn(TipoTienda.SUPER))
        assertEquals(listOf(ItemLista("i", "a", 2, comprado = true)), datos.listas.single().items)
    }

    @Test
    fun losTiposYLasCorreccionesSiguenAlVolverAAbrir() {
        val almacen = AlmacenEnMemoria()
        Repositorio(almacen).cambiar {
            anadirTienda("t1", "Zara", "#0050aa", TipoTienda.ROPA).crearLista("l1", "t1", 5)
                .anadirProducto("l1", "Pañuelo", { "p" }).cambiarZona("p", TipoTienda.ROPA, "Abrigo").alternarComprado("l1", "p", 9)
        }
        val datos = Repositorio(almacen).datos.value
        assertEquals(TipoTienda.ROPA, datos.tiendas.single().tipo)
        assertEquals("Abrigo", datos.productos.single().zonaEn(TipoTienda.ROPA))
        assertEquals(9, datos.listas.single().items.single().compradoEn)
    }

    @Test
    fun unDocumentoDanadoSeApartaSinMachacarlo() {
        val almacen = AlmacenEnMemoria("{esto no es json")
        assertEquals(Datos(), Repositorio(almacen).datos.value)
        assertEquals("{esto no es json", almacen.apartado)
    }

    @Test
    fun unDocumentoDeUnaVersionMasNuevaSeAparta() {
        val almacen = AlmacenEnMemoria("""{"version":99}""")
        assertEquals(Datos(), Repositorio(almacen).datos.value)
        assertEquals("""{"version":99}""", almacen.apartado)
    }
}
