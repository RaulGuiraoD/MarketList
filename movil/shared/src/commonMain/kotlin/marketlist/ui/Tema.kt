package marketlist.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import marketlist.recursos.Res
import marketlist.recursos.outfit_negrita
import marketlist.recursos.outfit_normal
import marketlist.recursos.outfit_semi
import org.jetbrains.compose.resources.Font

/** Colores de la web (static/css/layouts/base.css). */
object Colores {
    val fondo = Color(0xFFFCFBF6)
    val verde = Color(0xFF2D5A27)
    val verdeClaro = Color(0xFFE8F5E9)
    val texto = Color(0xFF2C2C2C)
    val textoSuave = Color(0xFF6C6C6C)
    val borde = Color(0xFFF0EEE4)
    val campo = Color(0xFFF8F9FA)
    val rojo = Color(0xFFDE1818)
    val oscuro = Color(0xFF212529)
}

@Composable
fun TemaMarketList(contenido: @Composable () -> Unit) {
    val outfit = FontFamily(
        Font(Res.font.outfit_normal, FontWeight.Normal),
        Font(Res.font.outfit_semi, FontWeight.SemiBold),
        Font(Res.font.outfit_negrita, FontWeight.Bold),
    )
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Colores.verde,
            onPrimary = Color.White,
            background = Colores.fondo,
            onBackground = Colores.texto,
            surface = Color.White,
            onSurface = Colores.texto,
            surfaceContainer = Color.White,
            error = Colores.rojo,
        ),
        typography = Typography().conLetra(outfit),
        content = contenido,
    )
}

private fun Typography.conLetra(familia: FontFamily): Typography {
    fun TextStyle.f() = copy(fontFamily = familia)
    return Typography(
        displayLarge.f(), displayMedium.f(), displaySmall.f(),
        headlineLarge.f(), headlineMedium.f(), headlineSmall.f(),
        titleLarge.f(), titleMedium.f(), titleSmall.f(),
        bodyLarge.f(), bodyMedium.f(), bodySmall.f(),
        labelLarge.f(), labelMedium.f(), labelSmall.f(),
    )
}

/** "#2d5a27" a color. Si el texto no es válido, usa el verde de la app. */
fun colorDe(hex: String): Color =
    hex.removePrefix("#").takeIf { it.length == 6 }?.toLongOrNull(16)?.let { Color(0xFF000000 or it) } ?: Colores.verde
