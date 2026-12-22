package marketlist.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import marketlist.datos.*

/** Corrige a mano la zona de un producto. Sin [tipo], deja elegir también el tipo de tienda. */
@Composable
fun DialogoZona(producto: Producto, tipo: TipoTienda?, alElegir: (TipoTienda, String) -> Unit, alCerrar: () -> Unit) {
    var tipoElegido by rememberSaveable { mutableStateOf(tipo ?: TipoTienda.SUPER) }
    val actual = producto.zonaEn(tipoElegido)
    Dialogo("Zona de ${producto.nombre}", alCerrar) {
        if (tipo == null) SelectorTipo(tipoElegido) { tipoElegido = it }
        Text(
            "Se recordará en tus tiendas de tipo ${tipoElegido.nombre}.",
            Modifier.fillMaxWidth(), color = Colores.textoSuave, fontSize = 13.sp, textAlign = TextAlign.Center,
        )
        key(tipoElegido) {
            // La altura deja una opción a medias, para que se vea que hay más debajo.
            Column(Modifier.heightIn(max = 332.dp).verticalScroll(rememberScrollState())) {
                tipoElegido.zonas.forEach { zona ->
                    Row(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                            .selectable(zona == actual, role = Role.RadioButton) { alElegir(tipoElegido, zona); alCerrar() }
                            .heightIn(min = 44.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(zona == actual, onClick = null, Modifier.padding(horizontal = 12.dp))
                        Text(zona, fontWeight = if (zona == actual) FontWeight.Bold else FontWeight.Normal)
                    }
                }
            }
        }
        BotonSuave("Cancelar", alCerrar)
    }
}

@Composable
fun SelectorTipo(tipo: TipoTienda, alElegir: (TipoTienda) -> Unit) =
    Selector(tipo.nombre, "Tipo de tienda") { cerrar ->
        TipoTienda.entries.forEach { opcion -> OpcionSelector(opcion.nombre) { alElegir(opcion); cerrar() } }
    }
