package marketlist.android

import android.app.Application
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import marketlist.AlmacenAndroid
import marketlist.datos.Actualizacion
import marketlist.datos.Repositorio
import marketlist.ui.App

/** El repositorio es único mientras la app vive, aunque la pantalla se gire o se recree. */
class MarketListApp : Application() {
    val repositorio by lazy { Repositorio(AlmacenAndroid(this)) }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val claro = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        enableEdgeToEdge(statusBarStyle = claro, navigationBarStyle = claro)
        super.onCreate(savedInstanceState)
        val repositorio = (application as MarketListApp).repositorio
        val instalada = packageManager.getPackageInfo(packageName, 0).versionName.orEmpty()
        setContent {
            val actualizacion by produceState<Actualizacion?>(null) { value = buscarActualizacion(instalada) }
            App(repositorio, actualizacion)
        }
    }
}
