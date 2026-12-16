package marketlist.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import marketlist.datos.Pagina
import marketlist.datos.paginasVisibles
import marketlist.recursos.*

/** Botones de página. No ocupa nada si todo cabe en una. */
@Composable
fun Paginador(pagina: Pagina<*>, alCambiar: (Int) -> Unit) {
    if (pagina.total <= 1) return
    Row(
        Modifier.fillMaxWidth().padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val hayAnterior = pagina.numero > 0
        val haySiguiente = pagina.numero < pagina.total - 1
        Box(Modifier.alpha(if (hayAnterior) 1f else 0.3f)) {
            BotonIcono(Res.drawable.ic_atras, "Página anterior", { if (hayAnterior) alCambiar(pagina.numero - 1) }, color = Colores.verde, tamano = 16.dp)
        }
        paginasVisibles(pagina.numero, pagina.total).forEach { numero ->
            if (numero == null) {
                Text("…", Modifier.padding(horizontal = 2.dp), color = Colores.textoSuave)
            } else {
                val actual = numero == pagina.numero
                Box(
                    Modifier.padding(1.dp).widthIn(min = 38.dp).height(44.dp).clip(RoundedCornerShape(12.dp))
                        .background(if (actual) Colores.verde else Color.Transparent)
                        .selectable(actual, role = Role.Button) { alCambiar(numero) }
                        .semantics { contentDescription = "Página ${numero + 1}" },
                    contentAlignment = Alignment.Center,
                ) {
                    Text("${numero + 1}", color = if (actual) Color.White else Colores.texto, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                }
            }
        }
        Box(Modifier.alpha(if (haySiguiente) 1f else 0.3f)) {
            BotonIcono(Res.drawable.ic_siguiente, "Página siguiente", { if (haySiguiente) alCambiar(pagina.numero + 1) }, color = Colores.verde, tamano = 16.dp)
        }
    }
}

/** Botón "Seleccionar…" y, en modo selección, la casilla de marcar todo con el recuento. */
@Composable
fun BarraSeleccion(
    texto: String,
    seleccionando: Boolean,
    marcados: Int,
    total: Int,
    alAlternarModo: () -> Unit,
    alMarcarTodo: (Boolean) -> Unit,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
        Surface(shape = CircleShape, color = Color.White, shadowElevation = 2.dp) {
            Row(
                Modifier.clickable(role = Role.Button, onClick = alAlternarModo).heightIn(min = 44.dp).padding(horizontal = 20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (seleccionando) Icono(Res.drawable.ic_cerrar, null, Colores.rojo, 14.dp)
                else Icono(Res.drawable.ic_seleccionar, null, Colores.verde, 14.dp)
                Text(
                    (if (seleccionando) "Cancelar" else texto).uppercase(), Modifier.padding(start = 8.dp),
                    fontWeight = FontWeight.Bold, fontSize = 13.sp, letterSpacing = 0.5.sp,
                )
            }
        }
        if (seleccionando) {
            val todo = marcados == total && total > 0
            Row(
                Modifier.fillMaxWidth().padding(top = 8.dp).clickable(role = Role.Checkbox) { alMarcarTodo(!todo) },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(todo, { alMarcarTodo(it) })
                Etiqueta("Marcar todo ($total)", Modifier.weight(1f))
                Text(
                    "$marcados", Modifier.padding(end = 8.dp).background(Colores.verde, CircleShape).padding(horizontal = 12.dp, vertical = 4.dp),
                    color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp,
                )
            }
        }
    }
}
