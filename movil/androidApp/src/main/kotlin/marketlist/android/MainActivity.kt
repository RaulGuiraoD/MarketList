package marketlist.android

import android.app.Application
import android.content.ActivityNotFoundException
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.withStarted
import kotlinx.coroutines.launch
import marketlist.AlmacenAndroid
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
    val actualizador by lazy { Actualizador(this) }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val claro = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = claro, navigationBarStyle = claro)
        super.onCreate(savedInstanceState)
        val app = application as MarketListApp
        // Solo con la app a la vista: al volver se conecta de nuevo y recibe lo que haya cambiado.
        lifecycleScope.launch { repeatOnLifecycle(Lifecycle.State.STARTED) { app.sincronizador.sincronizar() } }
        lifecycleScope.launch { repeatOnLifecycle(Lifecycle.State.STARTED) { app.actualizador.buscar() } }
        setContent {
            val actualizacion by app.actualizador.aviso.collectAsState()
            App(app.repositorio, app.sincronizador, ::compartir, app.actualizador.instalada, actualizacion, { actualizar(app.actualizador) })
        }
    }

    private fun actualizar(actualizador: Actualizador) {
        lifecycleScope.launch {
            val apk = actualizador.descargar() ?: return@launch
            // Si la descarga termina con la app en segundo plano, el instalador se abre al volver.
            withStarted {
                try {
                    startActivity(actualizador.instalar(apk))
                } catch (_: ActivityNotFoundException) {
                    Toast.makeText(this@MainActivity, "Este móvil no permite instalar la actualización", Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun compartir(texto: String) {
        val envio = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, texto)
        startActivity(Intent.createChooser(envio, null))
    }
}
