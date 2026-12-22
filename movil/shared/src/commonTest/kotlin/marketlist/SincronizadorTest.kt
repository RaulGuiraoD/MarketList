@file:OptIn(ExperimentalCoroutinesApi::class)

package marketlist

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.*
import marketlist.datos.*
import marketlist.red.*
import kotlin.random.Random
import kotlin.test.*

/** Imita a Firebase en memoria, con cortes de red por móvil. */
private class FirebaseFalso {
    val familias = mutableMapOf<String, Hojas>()
    private val oyentes = mutableListOf<Triple<Movil, String, Channel<Aviso>>>()

    private fun arbol(codigo: String): JsonElement {
        val hojas = familias[codigo]?.takeIf { it.isNotEmpty() } ?: return JsonNull
        fun nodo(h: Map<List<String>, JsonPrimitive>): JsonElement =
            h[emptyList()] ?: JsonObject(h.entries.groupBy({ it.key.first() }, { it.key.drop(1) to it.value }).mapValues { nodo(it.value.toMap()) })
        return nodo(hojas.mapKeys { it.key.split('/') })
    }

    inner class Movil : Transporte {
        var conectado = true
            set(valor) {
                field = valor
                if (!valor) oyentes.filter { it.first === this }.forEach { it.third.close(ErrorDeRed("sin red")); oyentes -= it }
            }

        override suspend fun pedir(metodo: String, url: String, cuerpo: String?): String {
            if (!conectado) throw ErrorDeRed("sin red")
            val codigo = url.substringAfter("/familias/").substringBefore(".json")
            when (metodo) {
                "GET" -> return arbol(codigo).toString()
                "DELETE" -> { familias -= codigo; avisar(codigo, "put", JsonNull) }
                "PATCH" -> {
                    val cambios = Json.parseToJsonElement(cuerpo!!).jsonObject.mapValues { it.value.jsonPrimitive }
                    cambios.keys.forEach { a -> check(cambios.keys.none { it.startsWith("$a/") }) { "rutas incompatibles: $a" } }
                    val nuevas = familias[codigo].orEmpty().aplicar(cambios)
                    if (HOJA_INFO !in nuevas) throw ErrorDeRed("no existe", rechazado = true)
                    familias[codigo] = nuevas
                    avisar(codigo, "patch", JsonObject(cambios))
                }
            }
            return ""
        }

        private fun avisar(codigo: String, tipo: String, datos: JsonElement) =
            oyentes.filter { it.second == codigo }.forEach { it.third.trySend(Aviso(tipo, """{"path":"/","data":$datos}""")) }

        override fun escuchar(url: String): Flow<Aviso> = flow {
            if (!conectado) throw ErrorDeRed("sin red")
            val codigo = url.substringAfter("/familias/").substringBefore(".json")
            val canal = Channel<Aviso>(Channel.UNLIMITED)
            val oyente = Triple(this@Movil, codigo, canal)
            oyentes += oyente
            try {
                emit(Aviso("put", """{"path":"/","data":${arbol(codigo)}}"""))
                for (aviso in canal) emit(aviso)
            } finally {
                oyentes -= oyente
            }
        }
    }
}

private class Casa(firebase: FirebaseFalso, semilla: Int) {
    val almacen = AlmacenEnMemoria()
    val repositorio = Repositorio(almacen)
    val red = firebase.Movil()
    val sincronizador = Sincronizador(repositorio, Servidor("https://x", red), Random(semilla))
    private var contador = 0
    private val id = { "m$semilla-${contador++}" }
    val datos get() = repositorio.datos.value
    val codigo get() = datos.familia!!.codigo
    val estado get() = sincronizador.estado.value
    fun anadir(nombre: String) = repositorio.cambiar { anadirProducto("l1", nombre, id) }
    fun tachar(nombre: String) = repositorio.cambiar { alternarComprado("l1", item(nombre).id, 7) }
    fun item(nombre: String) = datos.lista("l1")!!.items.first { datos.producto(it.productoId)?.nombre == nombre }
    fun productos() = datos.lista("l1")?.let { l -> datos.filas(l, Orden.RECIENTES).map { it.producto.nombre } }
}

class SincronizadorTest {
    private val firebase = FirebaseFalso()
    private val ana = Casa(firebase, 1)
    private val luis = Casa(firebase, 2)

    private suspend fun TestScope.enFamilia() {
        ana.repositorio.cambiar { anadirTienda("t1", "Lidl", "#0050aa").crearLista("l1", "t1", 1) }
        ana.anadir("Leche")
        ana.sincronizador.crear(ahora = 5)
        assertTrue(luis.sincronizador.unirse(ana.codigo, AlUnirse.JUNTAR))
        listOf(ana, luis).forEach { casa -> backgroundScope.launch { casa.sincronizador.sincronizar() } }
        runCurrent()
    }

    private fun iguales() {
        assertEquals(ana.datos.aHojas(), luis.datos.aHojas())
        assertEquals(firebase.familias.getValue(ana.codigo) - HOJA_INFO, ana.datos.aHojas())
        listOf(ana, luis).forEach { assertEquals(emptyMap(), it.datos.familia?.pendientes) }
    }

    @Test
    fun loQueAnotaUnoLoVeElOtro() = runTest {
        enFamilia()
        assertEquals(listOf("Leche"), luis.productos())
        ana.anadir("Pan"); runCurrent()
        luis.anadir("Huevos"); runCurrent()
        luis.tachar("Leche"); runCurrent()
        assertEquals(listOf("Huevos", "Pan", "Leche"), ana.productos())
        assertTrue(ana.item("Leche").comprado)
        assertEquals(EstadoFamilia.AL_DIA, ana.estado)
        iguales()
    }

    @Test
    fun sinCoberturaSeSigueUsandoYLuegoSeJuntaTodo() = runTest {
        enFamilia()
        luis.red.conectado = false; runCurrent()
        assertEquals(EstadoFamilia.SIN_CONEXION, luis.estado)
        luis.anadir("Pan"); luis.tachar("Leche")
        ana.anadir("Queso"); runCurrent()
        assertEquals(listOf("Queso", "Leche"), ana.productos())
        assertEquals(listOf("Pan", "Leche"), luis.productos())
        luis.red.conectado = true; advanceTimeBy(40_000); runCurrent()
        assertEquals(setOf("Pan", "Queso", "Leche"), ana.productos()!!.toSet())
        assertTrue(ana.item("Leche").comprado)
        iguales()
    }

    @Test
    fun losCambiosSinEnviarSobrevivenACerrarLaApp() = runTest {
        enFamilia()
        luis.red.conectado = false; runCurrent()
        luis.anadir("Pan")
        val reabierto = Repositorio(AlmacenEnMemoria(luis.almacen.texto))
        assertEquals(luis.datos, reabierto.datos.value)
        luis.red.conectado = true
        backgroundScope.launch { Sincronizador(reabierto, Servidor("https://x", luis.red), Random(9)).sincronizar() }
        runCurrent()
        assertEquals(listOf("Pan", "Leche"), ana.productos())
    }

    @Test
    fun elMismoProductoAnadidoALaVezNoQuedaRepetido() = runTest {
        enFamilia()
        listOf(ana, luis).forEach { it.red.conectado = false }; runCurrent()
        ana.anadir("Jamón de york"); luis.anadir("jamon york")
        listOf(ana, luis).forEach { it.red.conectado = true }; advanceTimeBy(80_000); runCurrent()
        assertEquals(2, ana.datos.productos.size)
        assertEquals(2, ana.datos.lista("l1")!!.items.size)
        iguales()
    }

    @Test
    fun sinCoberturaBorrarYTacharLoMismoNoRompeNada() = runTest {
        enFamilia()
        luis.red.conectado = false; runCurrent()
        luis.tachar("Leche")
        ana.repositorio.cambiar { quitarItem("l1", ana.item("Leche").id) }; runCurrent()
        luis.red.conectado = true; advanceTimeBy(40_000); runCurrent()
        assertEquals(emptyList(), ana.productos())
        assertEquals(emptyList(), luis.productos())
    }

    @Test
    fun alCambiarElCodigoElAntiguoDejaDeValerPeroNadiePierdeDatos() = runTest {
        enFamilia()
        val antiguo = ana.codigo
        ana.sincronizador.cambiarCodigo(ahora = 9); runCurrent()
        assertNotEquals(antiguo, ana.codigo)
        assertEquals(setOf(ana.codigo), firebase.familias.keys)
        assertEquals(EstadoFamilia.YA_NO_EXISTE, luis.estado)
        assertEquals(listOf("Leche"), luis.productos())
        luis.anadir("Pan"); advanceTimeBy(200_000); runCurrent()
        assertEquals(setOf(ana.codigo), firebase.familias.keys)
        assertTrue(luis.sincronizador.unirse(ana.codigo, AlUnirse.JUNTAR)); runCurrent()
        assertEquals(EstadoFamilia.AL_DIA, luis.estado)
        assertEquals(1, ana.datos.tiendas.size)
        iguales()
    }

    @Test
    fun alUnirseSoloConLoDeLaFamiliaLoMioQuedaGuardadoAparte() = runTest {
        ana.repositorio.cambiar { anadirTienda("t1", "Lidl", "#0050aa") }
        ana.sincronizador.crear(1)
        luis.repositorio.cambiar { anadirTienda("x", "Dia", "#111111").copy(perfil = Perfil("Luis")) }
        assertTrue(luis.sincronizador.unirse(ana.codigo, AlUnirse.SOLO_FAMILIA))
        assertEquals(listOf("Lidl"), luis.datos.tiendas.map { it.nombre })
        assertEquals("Luis", luis.datos.perfil.nombre)
        assertTrue("Dia" in luis.almacen.apartado!!)
    }

    @Test
    fun unCodigoQueNoExisteNoCambiaNada() = runTest {
        luis.repositorio.cambiar { anadirTienda("x", "Dia", "#111111") }
        val antes = luis.datos
        assertFalse(luis.sincronizador.unirse("ABCDEFGHJKMN", AlUnirse.SOLO_FAMILIA))
        assertEquals(antes, luis.datos)
    }

    @Test
    fun alSalirSeConservaUnaCopia() = runTest {
        enFamilia()
        luis.sincronizador.salir(); runCurrent()
        luis.anadir("Pan"); ana.anadir("Queso"); runCurrent()
        assertNull(luis.datos.familia)
        assertEquals(listOf("Pan", "Leche"), luis.productos())
        assertEquals(listOf("Queso", "Leche"), ana.productos())
    }

    @Test
    fun unaRespuestaQueNoSeEntiendeCuentaComoFalloDeRed() = runTest {
        val raro = object : Transporte {
            override suspend fun pedir(metodo: String, url: String, cuerpo: String?) = "<html>Entra en la wifi</html>"
            override fun escuchar(url: String) = flow { emit(Aviso("put", "<html>")) }
        }
        val sincronizador = Sincronizador(luis.repositorio, Servidor("https://x", raro), Random(1))
        assertFailsWith<ErrorDeRed> { sincronizador.unirse("ABCDEFGHJKMN", AlUnirse.JUNTAR) }
        luis.repositorio.cambiarFamilia(Familia("ABCDEFGHJKMN"))
        backgroundScope.launch { sincronizador.sincronizar() }
        runCurrent()
        assertEquals(EstadoFamilia.SIN_CONEXION, sincronizador.estado.value)
    }

    @Test
    fun siLaConexionSeQuedaMudaSeVuelveAAbrir() = runTest {
        enFamilia()
        advanceTimeBy(75_500); runCurrent()
        assertEquals(EstadoFamilia.SIN_CONEXION, ana.estado)
        advanceTimeBy(2_000); runCurrent()
        assertEquals(EstadoFamilia.AL_DIA, ana.estado)
    }
}
