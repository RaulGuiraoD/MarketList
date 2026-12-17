import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import androidx.navigation.ExperimentalBrowserHistoryApi
import androidx.navigation.bindToBrowserNavigation
import marketlist.AlmacenWeb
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

@OptIn(ExperimentalComposeUiApi::class, ExperimentalBrowserHistoryApi::class)
fun main() {
    val repositorio = Repositorio(AlmacenWeb())
    val sincronizador = Sincronizador(repositorio, Servidor(DIRECCION_SERVIDOR, TransporteWeb()), AzarSeguro)
    ComposeViewport("app") {
        LaunchedEffect(Unit) { quitarPantallaDeCarga() }
        LaunchedEffect(Unit) { sincronizador.sincronizar() }
        App(repositorio, sincronizador, ::compartir, alCrearNavegacion = { it.bindToBrowserNavigation() })
    }
}
