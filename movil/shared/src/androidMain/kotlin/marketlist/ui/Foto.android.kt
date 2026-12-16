package marketlist.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.io.encoding.Base64
import kotlin.math.max
import kotlin.math.min

/** Usa el selector del sistema: solo da acceso a la foto elegida y no necesita permisos. */
@Composable
actual fun rememberSelectorDeFoto(alElegir: (String?) -> Unit): () -> Unit {
    val contexto = LocalContext.current
    val alcance = rememberCoroutineScope()
    val selector = rememberLauncherForActivityResult(PickVisualMedia()) { uri ->
        if (uri != null) alcance.launch { alElegir(withContext(Dispatchers.IO) { leerFoto(contexto, uri) }) }
    }
    return { selector.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly)) }
}

private fun leerFoto(contexto: Context, uri: Uri): String? = runCatching {
    val original = decodificar(contexto, uri)
    val lado = min(original.width, original.height)
    val cuadrada = Bitmap.createBitmap(original, (original.width - lado) / 2, (original.height - lado) / 2, lado, lado)
    val pequena = Bitmap.createScaledBitmap(cuadrada, LADO_FOTO, LADO_FOTO, true)
    val salida = ByteArrayOutputStream()
    pequena.compress(Bitmap.CompressFormat.JPEG, 85, salida)
    Base64.encode(salida.toByteArray())
}.getOrNull()

/** Lee la foto ya reducida, para no llenar la memoria con las de muchos megapíxeles. */
private fun decodificar(contexto: Context, uri: Uri): Bitmap {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
        return ImageDecoder.decodeBitmap(ImageDecoder.createSource(contexto.contentResolver, uri)) { decodificador, info, _ ->
            decodificador.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            decodificador.setTargetSampleSize(max(1, min(info.size.width, info.size.height) / (LADO_FOTO * 2)))
        }
    }
    val medidas = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    contexto.contentResolver.openInputStream(uri).use { BitmapFactory.decodeStream(it, null, medidas) }
    val opciones = BitmapFactory.Options().apply {
        inSampleSize = max(1, min(medidas.outWidth, medidas.outHeight) / (LADO_FOTO * 2))
    }
    return contexto.contentResolver.openInputStream(uri).use { requireNotNull(BitmapFactory.decodeStream(it, null, opciones)) }
}
