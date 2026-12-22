package marketlist.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.KeyboardActionHandler
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import marketlist.recursos.Res
import marketlist.recursos.ic_aviso
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource

@Composable
fun Icono(icono: DrawableResource, descripcion: String?, color: Color = Colores.texto, tamano: Dp = 20.dp) {
    Icon(painterResource(icono), descripcion, Modifier.size(tamano), tint = color)
}

@Composable
fun Tarjeta(modifier: Modifier = Modifier, radio: Dp = 16.dp, contenido: @Composable () -> Unit) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(radio),
        color = Color.White,
        shadowElevation = 2.dp,
        content = contenido,
    )
}

/** Icono pulsable. La zona táctil es siempre de 44 dp aunque el dibujo sea menor. */
@Composable
fun BotonIcono(
    icono: DrawableResource,
    descripcion: String,
    alPulsar: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = Colores.texto,
    tamano: Dp = 20.dp,
    conFondo: Boolean = false,
) {
    Box(
        modifier
            .size(44.dp)
            .then(if (conFondo) Modifier.shadow(2.dp, CircleShape).background(Color.White) else Modifier.clip(CircleShape))
            .clickable(role = Role.Button, onClick = alPulsar),
        contentAlignment = Alignment.Center,
    ) { Icono(icono, descripcion, color, tamano) }
}

@Composable
fun BotonPrincipal(
    texto: String,
    alPulsar: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color = Colores.verde,
    activo: Boolean = true,
) {
    Button(
        onClick = alPulsar,
        enabled = activo,
        modifier = modifier.fillMaxWidth().heightIn(min = 52.dp),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color),
    ) { Text(texto.uppercase(), fontWeight = FontWeight.Bold, fontSize = 14.sp, letterSpacing = 0.5.sp) }
}

@Composable
fun BotonSuave(texto: String, alPulsar: () -> Unit) {
    Box(
        Modifier.fillMaxWidth().heightIn(min = 48.dp).clip(RoundedCornerShape(12.dp)).background(Colores.campo)
            .clickable(role = Role.Button, onClick = alPulsar),
        contentAlignment = Alignment.Center,
    ) { Text(texto.uppercase(), color = Colores.textoSuave, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
}

@Composable
fun Etiqueta(texto: String, modifier: Modifier = Modifier) {
    Text(
        texto.uppercase(), modifier, color = Colores.textoSuave,
        fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp,
    )
}

@Composable
fun CampoTexto(
    estado: TextFieldState,
    ejemplo: String,
    modifier: Modifier = Modifier,
    fondo: Color = Colores.campo,
    centrado: Boolean = false,
    teclado: KeyboardOptions = KeyboardOptions.Default,
    alAceptar: KeyboardActionHandler? = null,
) {
    // 16 sp o más: con letra menor, Safari amplía la página al escribir.
    val estilo = LocalTextStyle.current.copy(
        fontSize = 16.sp, color = Colores.texto, textAlign = if (centrado) TextAlign.Center else TextAlign.Start,
    )
    BasicTextField(
        state = estado,
        modifier = modifier,
        lineLimits = TextFieldLineLimits.SingleLine,
        textStyle = estilo,
        cursorBrush = SolidColor(Colores.verde),
        keyboardOptions = teclado,
        onKeyboardAction = alAceptar,
        decorator = { campo ->
            Box(
                Modifier.background(fondo, RoundedCornerShape(12.dp)).padding(horizontal = 16.dp).heightIn(min = 48.dp),
                contentAlignment = if (centrado) Alignment.Center else Alignment.CenterStart,
            ) {
                if (estado.text.isEmpty()) Text(ejemplo, style = estilo, color = Colores.textoSuave)
                campo()
            }
        },
    )
}

@Composable
fun Dialogo(titulo: String, alCerrar: () -> Unit, contenido: @Composable ColumnScope.() -> Unit) {
    Dialog(onDismissRequest = alCerrar) {
        Surface(shape = RoundedCornerShape(20.dp), color = Color.White, shadowElevation = 12.dp) {
            // Se desliza si no cabe, por ejemplo con el teclado abierto en un móvil pequeño.
            Column(
                Modifier.widthIn(max = 400.dp).verticalScroll(rememberScrollState()).padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    titulo, Modifier.fillMaxWidth(), textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold, fontSize = 18.sp,
                )
                contenido()
            }
        }
    }
}

@Composable
fun DialogoBorrar(mensaje: String, alConfirmar: () -> Unit, alCerrar: () -> Unit) {
    Dialogo("¿Confirmar borrado?", alCerrar) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Icono(Res.drawable.ic_aviso, null, Colores.rojo, 48.dp)
            Spacer(Modifier.height(12.dp))
            Text(mensaje, color = Colores.textoSuave, textAlign = TextAlign.Center)
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            BotonPrincipal("Eliminar ahora", { alConfirmar(); alCerrar() }, color = Colores.rojo)
            BotonSuave("Cancelar", alCerrar)
        }
    }
}

@Composable
fun AvisoVacio(icono: DrawableResource, texto: String) {
    Column(Modifier.fillMaxWidth().padding(vertical = 48.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Icono(icono, null, Colores.textoSuave.copy(alpha = 0.4f), 52.dp)
        Spacer(Modifier.height(12.dp))
        Text(texto, color = Colores.textoSuave, textAlign = TextAlign.Center)
    }
}
