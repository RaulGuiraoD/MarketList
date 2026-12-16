import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport
import androidx.navigation.ExperimentalBrowserHistoryApi
import androidx.navigation.bindToBrowserNavigation
import marketlist.AlmacenWeb
import marketlist.datos.Repositorio
import marketlist.ui.App

@OptIn(ExperimentalWasmJsInterop::class)
private fun quitarPantallaDeCarga(): Unit = js("{ document.getElementById('carga')?.remove(); }")

@OptIn(ExperimentalComposeUiApi::class, ExperimentalBrowserHistoryApi::class)
fun main() {
    val repositorio = Repositorio(AlmacenWeb())
    ComposeViewport("app") {
        LaunchedEffect(Unit) { quitarPantallaDeCarga() }
        App(repositorio, alCrearNavegacion = { it.bindToBrowserNavigation() })
    }
}
