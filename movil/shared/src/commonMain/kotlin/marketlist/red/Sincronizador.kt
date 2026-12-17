package marketlist.red

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.produceIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.JsonPrimitive
import marketlist.datos.*
import kotlin.random.Random

enum class EstadoFamilia { CONECTANDO, AL_DIA, SIN_CONEXION, YA_NO_EXISTE }

enum class AlUnirse { JUNTAR, SOLO_FAMILIA }

/**
 * Mantiene iguales los datos de este móvil y los de la familia mientras [sincronizar] está en marcha.
 * Todo se usa desde el hilo principal. Las funciones suspendidas lanzan [ErrorDeRed] si no hay conexión.
 */
class Sincronizador(private val repositorio: Repositorio, private val servidor: Servidor, private val azar: Random) {
    private val estadoInterno = MutableStateFlow(EstadoFamilia.CONECTANDO)
    val estado: StateFlow<EstadoFamilia> = estadoInterno.asStateFlow()

    /** Se queda funcionando hasta que se cancela. Sin familia no hace nada. */
    suspend fun sincronizar() {
        repositorio.datos.map { it.familia?.codigo }.distinctUntilChanged().collectLatest { codigo ->
            if (codigo != null) mantener(codigo)
        }
    }

    private suspend fun mantener(codigo: String) {
        estadoInterno.value = EstadoFamilia.CONECTANDO
        var espera = ESPERA_MINIMA
        while (true) {
            try {
                conectar(codigo) { espera = ESPERA_MINIMA }
                return // La familia ya no existe.
            } catch (_: TimeoutCancellationException) {
                // Lleva demasiado sin dar señales: la conexión está muerta aunque nadie haya avisado.
            } catch (cancelado: CancellationException) {
                throw cancelado
            } catch (_: ErrorDeRed) {
                // Se reintenta abajo.
            }
            estadoInterno.value = EstadoFamilia.SIN_CONEXION
            delay(espera)
            espera = (espera * 2).coerceAtMost(ESPERA_MAXIMA)
        }
    }

    /** Vuelve con normalidad solo si la familia se ha borrado. */
    private suspend fun conectar(codigo: String, alConectar: () -> Unit) = coroutineScope {
        var copia: Hojas = emptyMap() // Lo que hay en el servidor, sin los cambios pendientes de aquí.
        val hayCambios = Channel<Unit>(Channel.CONFLATED)
        val novedades = servidor.escuchar(codigo).produceIn(this)
        var enviando = false

        while (true) {
            for (novedad in withTimeout(MAXIMO_SILENCIO) { novedades.receive() }) {
                if (novedad is Novedad.Sustituir) copia = copia.sustituir(novedad.ruta, novedad.valor)
            }
            if (HOJA_INFO !in copia) {
                estadoInterno.value = EstadoFamilia.YA_NO_EXISTE
                novedades.cancel()
                hayCambios.close()
                break
            }
            repositorio.recibir(codigo, copia)
            if (!enviando) {
                enviando = true
                alConectar()
                launch { repositorio.datos.map { it.familia?.pendientes }.distinctUntilChanged().collect { hayCambios.trySend(Unit) } }
                    .also { vigilante ->
                        launch {
                            for (aviso in hayCambios) {
                                val pendientes = repositorio.datos.value.familia?.takeIf { it.codigo == codigo }?.pendientes.orEmpty()
                                if (pendientes.isNotEmpty()) {
                                    servidor.enviar(codigo, pendientes)
                                    copia = copia.aplicar(pendientes)
                                    repositorio.enviados(codigo, pendientes)
                                }
                                estadoInterno.value = EstadoFamilia.AL_DIA
                            }
                            vigilante.cancel()
                        }
                    }
            }
        }
    }

    /** Crea una familia con lo que hay en este móvil. */
    suspend fun crear(ahora: Long) {
        val codigo = nuevoCodigo(azar)
        val datos = repositorio.datos.value
        servidor.enviar(codigo, datos.aHojas() + (HOJA_INFO to JsonPrimitive(ahora)))
        // Lo que se haya tocado mientras se enviaba queda pendiente.
        val actuales = repositorio.datos.value
        repositorio.cambiarFamilia(Familia(codigo, datos.cambiosHasta(actuales)))
    }

    /** Devuelve false si no hay ninguna familia con ese código. */
    suspend fun unirse(codigo: String, modo: AlUnirse): Boolean {
        val copia = servidor.leer(codigo)?.let { emptyMap<String, JsonPrimitive>().sustituir("", it) }.orEmpty()
        if (HOJA_INFO !in copia) return false
        val mios = repositorio.datos.value
        val suyos = mios.conHojas(copia)
        // Por si alguien se arrepiente: lo que había en este móvil queda guardado aparte.
        repositorio.apartarActuales()
        val juntos = if (modo == AlUnirse.JUNTAR) suyos.masDatos(mios) else suyos
        repositorio.cambiarFamilia(Familia(codigo, suyos.cambiosHasta(juntos)), juntos)
        return true
    }

    /** Pasa la familia a un código nuevo y borra la anterior, para echar a quien tenga el antiguo. */
    suspend fun cambiarCodigo(ahora: Long) {
        val anterior = repositorio.datos.value.familia?.codigo ?: return
        crear(ahora)
        servidor.borrar(anterior)
    }

    /** Deja de compartir. Este móvil conserva una copia de todo; la familia sigue igual. */
    fun salir() = repositorio.cambiarFamilia(null)

    private companion object {
        const val ESPERA_MINIMA = 1_000L
        const val ESPERA_MAXIMA = 30_000L
        /** Firebase da señales cada 30 segundos. */
        const val MAXIMO_SILENCIO = 75_000L
    }
}
