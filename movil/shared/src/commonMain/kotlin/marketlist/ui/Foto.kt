package marketlist.ui

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import org.jetbrains.compose.resources.decodeToImageBitmap
import kotlin.io.encoding.Base64

const val LADO_FOTO = 256

/**
 * Devuelve una función que abre las fotos del dispositivo. La elegida llega recortada en cuadrado
 * y reducida, en JPEG y base64, o null si no se ha podido leer. Si se cancela, no pasa nada.
 */
@Composable
expect fun rememberSelectorDeFoto(alElegir: (String?) -> Unit): () -> Unit

/** Muestra la foto guardada. Devuelve false si no hay o no se puede leer, para pintar el icono en su lugar. */
@Composable
fun FotoPerfil(foto: String?, modifier: Modifier): Boolean {
    val imagen = remember(foto) { foto?.let { runCatching { Base64.decode(it).decodeToImageBitmap() }.getOrNull() } } ?: return false
    Image(imagen, "Tu foto", modifier, contentScale = ContentScale.Crop)
    return true
}
