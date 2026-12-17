package marketlist.android

import android.app.Application
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.launch
import marketlist.AlmacenAndroid
import marketlist.datos.Actualizacion
import marketlist.datos.Repositorio
import marketlist.red.AzarSeguro
import marketlist.red.DIRECCION_SERVIDOR
import marketlist.red.Servidor
import marketlist.red.Sincronizador
import marketlist.red.TransporteAndroid
import marketlist.ui.App

/** El repositorio es único mientras la app vive, aunque la pantalla se gire o se recree. */
class MarketListApp : Application() {
    val repositorio by lazy { Repositorio(AlmacenAndroid(this)) }
    val sincronizador by lazy { Sincronizador(repositorio, Servidor(DIRECCION_SERVIDOR, TransporteAndroid()), AzarSeguro) }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val claro = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = claro, navigationBarStyle = claro)
        super.onCreate(savedInstanceState)
        val app = application as MarketListApp
        // Solo con la app a la vista: al volver se conecta de nuevo y recibe lo que haya cambiado.
        lifecycleScope.launch { repeatOnLifecycle(Lifecycle.State.STARTED) { app.sincronizador.sincronizar() } }
        val instalada = packageManager.getPackageInfo(packageName, 0).versionName.orEmpty()
        setContent {
            val actualizacion by produceState<Actualizacion?>(null) { value = buscarActualizacion(instalada) }
            App(app.repositorio, app.sincronizador, ::compartir, actualizacion)
        }
    }

    private fun compartir(texto: String) {
        val envio = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, texto)
        startActivity(Intent.createChooser(envio, null))
    }
}
