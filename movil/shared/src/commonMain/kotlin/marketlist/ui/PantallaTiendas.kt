package marketlist.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import marketlist.datos.*
import marketlist.recursos.*

@Composable
fun PantallaTiendas(datos: Datos, cambiar: (Datos.() -> Datos) -> Unit) {
    var editando by remember { mutableStateOf<Tienda?>(null) }
    var borrando by remember { mutableStateOf<Tienda?>(null) }
    val tiendas = datos.tiendas.sortedBy { it.nombre }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (tiendas.isEmpty()) item { AvisoVacio(Res.drawable.ic_tienda, "Aún no has creado tiendas.") }
        items(tiendas, key = { it.id }) { tienda ->
            Tarjeta(radio = 18.dp) {
                Row(Modifier.height(IntrinsicSize.Min), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.width(6.dp).fillMaxHeight().background(colorDe(tienda.color)))
                    Column(Modifier.weight(1f).padding(horizontal = 16.dp, vertical = 14.dp)) {
                        Text(tienda.nombre, fontWeight = FontWeight.Bold, fontSize = 17.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Etiqueta("${tienda.tipo.nombre} • ${veces(datos.listas.count { it.tiendaId == tienda.id }, "lista", "listas")}")
                    }
                    BotonIcono(Res.drawable.ic_editar, "Editar ${tienda.nombre}", { editando = tienda }, color = Colores.verde, tamano = 18.dp)
                    BotonIcono(Res.drawable.ic_papelera, "Borrar ${tienda.nombre}", { borrando = tienda }, Modifier.padding(end = 8.dp), Colores.rojo, 18.dp)
                }
            }
        }
    }

    editando?.let { tienda ->
        DialogoTienda(
            existentes = datos.tiendas,
            alGuardar = { nombre, color, tipo -> cambiar { editarTienda(tienda.id, nombre, color, tipo) } },
            alCerrar = { editando = null },
            editada = tienda,
        )
    }
    borrando?.let { tienda ->
        DialogoBorrar(
            mensaje = "Se borrará la tienda ${tienda.nombre} y TODO su historial.",
            alConfirmar = { cambiar { borrarTienda(tienda.id) } },
            alCerrar = { borrando = null },
        )
    }
}
