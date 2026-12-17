import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import androidx.navigation.ExperimentalBrowserHistoryApi
import androidx.navigation.bindToBrowserNavigation
import marketlist.AlmacenWeb
import marketlist.datos.Actualizacion
import marketlist.datos.FaseActualizacion
import marketlist.datos.Repositorio
import marketlist.red.AzarSeguro
import marketlist.red.DIRECCION_SERVIDOR
import marketlist.red.Servidor
import marketlist.red.Sincronizador
import marketlist.red.TransporteWeb
import marketlist.ui.App

@OptIn(ExperimentalWasmJsInterop::class)
private fun quitarPantallaDeCarga(): Unit = js("{ document.getElementById('carga')?.remove(); }")

/** Menú de compartir del móvil. En un ordenador sin él, copia el texto. */
@OptIn(ExperimentalWasmJsInterop::class)
private fun compartir(texto: String): Unit = js(
    """{
        const copiar = () => navigator.clipboard?.writeText(texto).then(() => alert('Copiado. Ya puedes pegarlo en un mensaje.'));
        if (navigator.share) navigator.share({ text: texto }).catch((error) => { if (error.name !== 'AbortError') copiar(); });
        else copiar();
    }""",
)

@OptIn(ExperimentalWasmJsInterop::class)
private fun versionInstalada(): String = js("versiones.instalada")

/** Avisa cuando haya una versión nueva ya descargada. Ver index.html. */
@OptIn(ExperimentalWasmJsInterop::class)
private fun alHaberVersionNueva(avisar: () -> Unit): Unit = js("{ versiones.alHaberNueva = avisar; if (versiones.hayNueva) avisar(); }")

@OptIn(ExperimentalWasmJsInterop::class)
private fun activarVersionNueva(): Unit = js("{ versiones.actualizar(); }")

@OptIn(ExperimentalComposeUiApi::class, ExperimentalBrowserHistoryApi::class)
fun main() {
    val repositorio = Repositorio(AlmacenWeb())
    val sincronizador = Sincronizador(repositorio, Servidor(DIRECCION_SERVIDOR, TransporteWeb()), AzarSeguro)
    ComposeViewport("app") {
        LaunchedEffect(Unit) { quitarPantallaDeCarga() }
        LaunchedEffect(Unit) { sincronizador.sincronizar() }
        var actualizacion by remember { mutableStateOf<Actualizacion?>(null) }
        LaunchedEffect(Unit) { alHaberVersionNueva { actualizacion = Actualizacion(null, "La app se abrirá de nuevo.") } }
        App(
            repositorio, sincronizador, ::compartir, versionInstalada(), actualizacion,
            actualizar = {
                actualizacion = actualizacion?.copy(fase = FaseActualizacion.EN_MARCHA)
                activarVersionNueva()
            },
            alCrearNavegacion = { it.bindToBrowserNavigation() },
        )
    }
}
