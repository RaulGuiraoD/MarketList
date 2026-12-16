package marketlist.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import marketlist.datos.*
import marketlist.recursos.*

private const val COMPRAS_POR_PAGINA = 10

@Composable
fun PantallaHistorial(datos: Datos, cambiar: (Datos.() -> Datos) -> Unit, abrirLista: (String) -> Unit) {
    var numero by rememberSaveable { mutableStateOf(0) }
    var seleccionando by remember { mutableStateOf(false) }
    var marcados by remember { mutableStateOf(emptySet<String>()) }
    var confirmando by remember { mutableStateOf(false) }
    val desplazamiento = rememberLazyListState()
    val compras = remember(datos.listas) { datos.historial() }
    val pagina = compras.pagina(numero, COMPRAS_POR_PAGINA)

    // Al volver de ver una compra se conserva la posición; solo se sube al cambiar de página.
    var paginaAnterior by rememberSaveable { mutableStateOf(pagina.numero) }
    LaunchedEffect(pagina.numero) {
        if (pagina.numero != paginaAnterior) {
            paginaAnterior = pagina.numero
            desplazamiento.scrollToItem(0)
        }
    }

    Column(Modifier.fillMaxSize()) {
        if (compras.isNotEmpty()) {
            Box(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                BarraSeleccion(
                    "Seleccionar listas", seleccionando, marcados.size, compras.size,
                    alAlternarModo = { seleccionando = !seleccionando; marcados = emptySet() },
                    alMarcarTodo = { todo -> marcados = if (todo) compras.map { it.id }.toSet() else emptySet() },
                )
            }
        }
        LazyColumn(
            Modifier.weight(1f).fillMaxWidth(), desplazamiento,
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (compras.isEmpty()) item { AvisoVacio(Res.drawable.ic_archivo, "No tienes compras en tu historial") }
            items(pagina.elementos, key = { it.id }) { compra ->
                val tienda = datos.tienda(compra.tiendaId) ?: return@items
                val marcado = compra.id in marcados
                TarjetaCompra(
                    compra, tienda, seleccionando, marcado,
                    alAlternar = { marcados = if (marcado) marcados - compra.id else marcados + compra.id },
                    alVer = { abrirLista(compra.id) },
                    alReabrir = { cambiar { reabrirLista(compra.id) }; abrirLista(compra.id) },
                )
            }
            item { Paginador(pagina) { numero = it } }
        }
        if (seleccionando && marcados.isNotEmpty()) {
            BotonPrincipal(
                "Eliminar seleccionadas (${marcados.size})", { confirmando = true },
                Modifier.padding(horizontal = 16.dp, vertical = 10.dp), Colores.rojo,
            )
        }
    }

    if (confirmando) {
        DialogoBorrar(
            mensaje = "Vas a eliminar ${veces(marcados.size, "lista", "listas")} de forma permanente.",
            alConfirmar = {
                cambiar { borrarListasFinalizadas(marcados) }
                marcados = emptySet()
                seleccionando = false
            },
            alCerrar = { confirmando = false },
        )
    }
}

@Composable
private fun TarjetaCompra(
    compra: ListaCompra,
    tienda: Tienda,
    seleccionando: Boolean,
    marcada: Boolean,
    alAlternar: () -> Unit,
    alVer: () -> Unit,
    alReabrir: () -> Unit,
) {
    Tarjeta {
        Row(
            Modifier.height(IntrinsicSize.Min)
                .then(if (seleccionando) Modifier.clickable(role = Role.Checkbox, onClick = alAlternar) else Modifier),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.width(6.dp).fillMaxHeight().background(colorDe(tienda.color)))
            if (seleccionando) Checkbox(marcada, { alAlternar() })
            Column(Modifier.weight(1f).padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(tienda.nombre, fontWeight = FontWeight.Bold, fontSize = 17.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Etiqueta("${fecha(compra.finalizadaEn ?: compra.creadaEn)} • ${productos(compra.items.size)}")
                val conImporte = compra.totalCentimos > 0
                Text(
                    if (conImporte) euros(compra.totalCentimos) else "Sin importe",
                    Modifier.background(if (conImporte) Colores.verdeClaro else Colores.campo, CircleShape).padding(horizontal = 12.dp, vertical = 5.dp),
                    color = if (conImporte) Colores.verde else Colores.textoSuave, fontWeight = FontWeight.Bold, fontSize = 13.sp,
                )
            }
            if (!seleccionando) {
                Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    BotonPequeno("Ver", alVer)
                    BotonPequeno("Reabrir", alReabrir)
                }
            }
        }
    }
}

@Composable
private fun BotonPequeno(texto: String, alPulsar: () -> Unit) {
    Box(
        Modifier.width(92.dp).height(44.dp).clip(RoundedCornerShape(10.dp)).background(Colores.verdeClaro)
            .clickable(role = Role.Button, onClick = alPulsar),
        contentAlignment = Alignment.Center,
    ) { Text(texto.uppercase(), color = Colores.verde, fontWeight = FontWeight.Bold, fontSize = 12.sp) }
}
