package marketlist

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonPrimitive
import marketlist.datos.*
import kotlin.random.Random
import kotlin.test.*

class CompartirTest {
    private var contador = 0
    private val id = { "id${contador++}" }
    private val base = Datos(perfil = Perfil("Ana", presupuestoCentimos = 300))
        .anadirTienda("t1", "Lidl", "#0050aa").anadirTienda("t2", "Aldi", "#111111")
        .crearLista("l1", "t1", 10).anadirProducto("l1", "Leche", id, 2).anadirProducto("l1", "Pan", id)
        .crearLista("l2", "t2", 20).anadirProducto("l2", "Pan", id).finalizarLista("l2", 450, 30)

    private fun Datos.ordenados() = copy(
        tiendas = tiendas.sortedBy { it.id }, productos = productos.sortedBy { it.id }, listas = listas.sortedBy { it.id },
    )
    private fun Datos.item(nombre: String) = listas.first { it.id == "l1" }.items.first { producto(it.productoId)?.nombre == nombre }

    @Test
    fun losDatosSonIgualesTrasIrYVolverDelServidor() {
        val vacio = Datos(perfil = base.perfil)
        assertEquals(base.ordenados(), vacio.conHojas(base.aHojas()))
    }

    @Test
    fun soloSeEnviaLoQueCambia() {
        val pan = base.item("Pan")
        assertEquals(
            mapOf("listas/l1/items/${pan.id}/comprado" to JsonPrimitive(true), "listas/l1/items/${pan.id}/compradoEn" to JsonPrimitive(7)),
            base.cambiosHasta(base.alternarComprado("l1", pan.id, 7)),
        )
        assertEquals(emptyMap(), base.cambiosHasta(base.copy(perfil = Perfil("Otro"))))
    }

    @Test
    fun loBorradoSeEnviaEntero() {
        val pan = base.item("Pan")
        assertEquals(mapOf<String, JsonPrimitive>("listas/l1/items/${pan.id}" to JsonNull), base.cambiosHasta(base.quitarItem("l1", pan.id)))
        assertEquals(mapOf<String, JsonPrimitive>("listas/l1" to JsonNull), base.cambiosHasta(base.borrarListaAbierta("l1")))
    }

    @Test
    fun aplicarLosCambiosDaLosDatosNuevos() {
        val cambios: List<Datos.() -> Datos> = listOf(
            { anadirProducto("l1", "Queso", id) }, { alternarComprado("l1", item("Leche").id, 7) }, { borrarTienda("t1") },
            { reabrirLista("l2") }, { finalizarLista("l1", 900, 40) }, { borrarProductos(setOf(productos.first().id)) },
            { quitarItem("l1", item("Pan").id) }, { editarTienda("t2", "Dia", "#222222", TipoTienda.ROPA) },
            { cambiarZona(productos.first().id, TipoTienda.ROPA, "Abrigo") }, { cambiarZona(productos.first().id, TipoTienda.SUPER, "Congelados") },
            { finalizarPasandoPendientes("l1", "l9", 900, 40, id) },
        )
        cambios.forEachIndexed { i, cambio ->
            val nuevos = base.cambio()
            assertEquals(nuevos.aHojas(), base.aHojas().aplicar(base.cambiosHasta(nuevos)), "cambio $i")
        }
    }

    @Test
    fun losCambiosPendientesNuncaSePisanEntreSi() {
        var datos = base
        var pendientes: Hojas = emptyMap()
        fun cambiar(cambio: Datos.() -> Datos) {
            val nuevos = datos.cambio()
            pendientes = pendientes.masCambios(datos.cambiosHasta(nuevos))
            datos = nuevos
        }
        cambiar { anadirProducto("l1", "Queso", id) }
        cambiar { cambiarCantidad("l1", item("Queso").id, 3) }
        cambiar { quitarItem("l1", item("Queso").id) }
        cambiar { alternarComprado("l1", item("Pan").id, 7) }
        cambiar { borrarListaAbierta("l1") }
        assertEquals(datos.aHojas(), base.aHojas().aplicar(pendientes))
        pendientes.keys.forEach { a -> assertTrue(pendientes.keys.none { it.startsWith("$a/") }, a) }
    }

    @Test
    fun dosPersonasCambianLaMismaListaSinPisarse() {
        val uno = base.cambiosHasta(base.alternarComprado("l1", base.item("Leche").id, 7))
        val otro = base.cambiosHasta(base.cambiarCantidad("l1", base.item("Pan").id, 4))
        val final = base.conHojas(base.aHojas().aplicar(uno).aplicar(otro))
        assertTrue(final.item("Leche").comprado)
        assertEquals(5, final.item("Pan").cantidad)
        assertEquals(base.aHojas().aplicar(uno).aplicar(otro), base.aHojas().aplicar(otro).aplicar(uno))
    }

    @Test
    fun tacharAlgoQueOtroHaBorradoNoLoResucita() {
        val pan = base.item("Pan")
        val servidor = base.aHojas().aplicar(base.cambiosHasta(base.quitarItem("l1", pan.id)))
            .aplicar(base.cambiosHasta(base.alternarComprado("l1", pan.id, 7)))
        assertEquals(listOf("Leche"), base.conHojas(servidor).run { filas(lista("l1")!!, Orden.RECIENTES).map { it.producto.nombre } })
    }

    @Test
    fun seEntiendenLosAvisosDelServidor() {
        val hojas = emptyMap<String, JsonPrimitive>()
            .sustituir("", Json.parseToJsonElement("""{"tiendas":{"a":{"nombre":"X","color":"#1"},"ab":{"nombre":"Y"}}}"""))
        assertEquals(3, hojas.size)
        assertEquals(setOf("tiendas/ab/nombre"), hojas.sustituir("/tiendas/a", JsonNull).keys)
        assertEquals(JsonPrimitive("Z"), hojas.sustituir("tiendas/a/nombre", JsonPrimitive("Z"))["tiendas/a/nombre"])
        assertEquals(emptyMap(), hojas.sustituir("", JsonNull))
    }

    @Test
    fun losTiposLasCorreccionesYLaHoraSeComparten() {
        val leche = base.productos.first().id
        val datos = base.editarTienda("t2", "Zara", "#111111", TipoTienda.ROPA).cambiarZona(leche, TipoTienda.SUPER, "Bebé")
            .alternarComprado("l1", base.item("Pan").id, 7)
        assertEquals(datos.ordenados(), Datos(perfil = base.perfil).conHojas(datos.aHojas()))
        // Quitarlos también llega a los demás.
        val sinNada = datos.cambiarZona(leche, TipoTienda.SUPER, "Lácteos y Frío").alternarComprado("l1", base.item("Pan").id, 8)
        assertEquals(sinNada.aHojas(), datos.aHojas().aplicar(datos.cambiosHasta(sinNada)))
    }

    @Test
    fun seEntiendeConVersionesAnterioresYPosteriores() {
        val pan = base.item("Pan")
        val hojas = base.alternarComprado("l1", pan.id, 7).aHojas()
        // La 1.3 no manda el tipo de tienda y destacha sin borrar la hora.
        val antigua = hojas.filterKeys { !it.endsWith("/tipo") } + ("listas/l1/items/${pan.id}/comprado" to JsonPrimitive(false))
        assertEquals(base.ordenados(), Datos(perfil = base.perfil).conHojas(antigua))
        val futura = hojas + ("tiendas/t1/tipo" to JsonPrimitive("LIBRERIA")) + ("productos/${pan.productoId}/zona_LIBRERIA" to JsonPrimitive("X"))
        assertEquals(TipoTienda.SUPER, base.conHojas(futura).tienda("t1")?.tipo)
    }

    @Test
    fun alUnirseSeJuntanTiendasYProductosRepetidos() {
        val mios = Datos().anadirTienda("m1", "lidl", "#999999").anadirTienda("m2", "Dia", "#333333")
            .crearLista("lm", "m1", 50).anadirProducto("lm", "leches", id).anadirProducto("lm", "Café", id)
            .finalizarLista("lm", 100, 60)
        val juntos = base.masDatos(mios)
        assertEquals(listOf("Lidl", "Aldi", "Dia"), juntos.tiendas.map { it.nombre })
        assertEquals(listOf("Leche", "Pan", "Café"), juntos.productos.map { it.nombre })
        assertEquals(1, juntos.productos.first { it.nombre == "Leche" }.vecesUsado)
        val lista = juntos.lista("lm")!!
        assertEquals("t1", lista.tiendaId)
        assertEquals(listOf("Café", "Leche"), juntos.filas(lista, Orden.RECIENTES).map { it.producto.nombre })
        assertEquals(juntos, juntos.masDatos(Datos()))
    }

    @Test
    fun elCodigoSeEntiendeAunqueSeEscribaDeOtraForma() {
        val codigo = nuevoCodigo(Random(1))
        assertEquals(codigo, leerCodigo(mostrarCodigo(codigo)))
        assertEquals(codigo, leerCodigo(" ${codigo.lowercase().chunked(3).joinToString(" ")} "))
        listOf("", "ABCD", "$codigo$codigo", "ABCD-EFGH-JKM0", "ABCD/EFGH/JK").forEach { assertNull(leerCodigo(it), it) }
        assertEquals(500, (1..500).map { nuevoCodigo(Random(it)) }.toSet().size)
    }
}
