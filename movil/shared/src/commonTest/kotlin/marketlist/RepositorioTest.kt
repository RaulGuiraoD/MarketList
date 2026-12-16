package marketlist

import marketlist.datos.*
import kotlin.test.*

private class AlmacenEnMemoria(var texto: String? = null) : Almacen {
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
        assertEquals(2, datos.version)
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
