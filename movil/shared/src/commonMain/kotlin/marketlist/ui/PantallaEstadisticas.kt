package marketlist.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import marketlist.datos.*
import marketlist.recursos.*

private const val MESES_POR_PAGINA = 6

@Composable
fun PantallaEstadisticas(datos: Datos) {
    val ahora = ahora()
    val (inicioMes, finMes) = mesActual(ahora)
    var numero by rememberSaveable { mutableStateOf(0) }
    val meses = remember(datos.listas) { datos.gastoPorMes { numeroDeMes(it) } }.pagina(numero, MESES_POR_PAGINA)

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item { GastoDelMes(nombreDeMes(numeroDeMes(ahora)), datos.gastoEntre(inicioMes, finMes), datos.perfil.presupuestoCentimos) }

        item { Titulo("Evolución histórica") }
        item {
            Tarjeta {
                Column {
                    if (meses.elementos.isEmpty()) {
                        Text("No hay meses finalizados todavía", Modifier.fillMaxWidth().padding(24.dp), color = Colores.textoSuave, textAlign = TextAlign.Center)
                    }
                    meses.elementos.forEachIndexed { i, (mes, total) ->
                        if (i > 0) HorizontalDivider(color = Colores.borde)
                        FilaDato(mesYAno(mes), null, euros(total))
                    }
                    Paginador(meses) { numero = it }
                }
            }
        }

        item { Titulo("Productos más comprados") }
        item {
            Tarjeta {
                Column {
                    val productos = datos.masComprados()
                    if (productos.isEmpty()) AvisoVacio(Res.drawable.ic_grafica, "No hay datos de productos")
                    productos.forEachIndexed { i, producto ->
                        if (i > 0) HorizontalDivider(color = Colores.borde)
                        FilaDato(producto.nombre, producto.zonaEn(TipoTienda.SUPER), veces(producto.vecesUsado, "uso", "usos"))
                    }
                }
            }
        }

        val tiendas = datos.gastoPorTienda()
        if (tiendas.isNotEmpty()) {
            item { Titulo("Gasto por establecimiento") }
            tiendas.chunked(2).forEach { pareja ->
                item {
                    Row(Modifier.height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        pareja.forEach { TarjetaTienda(it, Modifier.weight(1f).fillMaxHeight()) }
                        if (pareja.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun Titulo(texto: String) = Text(
    texto.uppercase(), Modifier.fillMaxWidth().padding(top = 12.dp), textAlign = TextAlign.Center,
    fontWeight = FontWeight.Bold, fontSize = 14.sp, letterSpacing = 1.sp,
)

@Composable
private fun GastoDelMes(mes: String, gasto: Long, presupuesto: Long) {
    val proporcion = if (presupuesto > 0) gasto.toFloat() / presupuesto else 0f
    // Los mismos colores que la web: morado y, a partir del 90 % del presupuesto, rojo.
    val colores = if (proporcion > 0.9f) listOf(Color(0xFFBE123C), Color(0xFFE11D48)) else listOf(Color(0xFF4F46E5), Color(0xFF7C3AED))
    Column(
        Modifier.fillMaxWidth().background(Brush.linearGradient(colores), RoundedCornerShape(24.dp)).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text("$mes / Gasto actual".uppercase(), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp, letterSpacing = 1.5.sp)
        Text(euros(gasto), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 44.sp)
        if (presupuesto > 0) {
            val ancho by animateFloatAsState(proporcion.coerceAtMost(1f), tween(800))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Ppto: ${euros(presupuesto)}", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text("${gasto * 100 / presupuesto} %", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
            Box(Modifier.fillMaxWidth().height(8.dp).background(Color.White.copy(alpha = 0.25f), CircleShape)) {
                Box(Modifier.fillMaxWidth(ancho).fillMaxHeight().background(Color.White, CircleShape))
            }
        }
        Text(
            when {
                presupuesto <= 0 -> "Configura tu presupuesto en el perfil para mayor control."
                gasto < presupuesto -> "Te quedan ${euros(presupuesto - gasto)} libres."
                gasto > presupuesto -> "Has superado el presupuesto por ${euros(gasto - presupuesto)}."
                else -> "Has alcanzado exactamente tu presupuesto."
            },
            color = Color.White, fontSize = 14.sp, textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun FilaDato(nombre: String, detalle: String?, valor: String) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(nombre, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (detalle != null) Etiqueta(detalle)
        }
        Text(
            valor, Modifier.background(Colores.verdeClaro, CircleShape).padding(horizontal = 14.dp, vertical = 6.dp),
            color = Colores.verde, fontWeight = FontWeight.Bold, fontSize = 14.sp,
        )
    }
}

@Composable
private fun TarjetaTienda(gasto: GastoTienda, modifier: Modifier) {
    Tarjeta(modifier) {
        Column {
            Box(Modifier.fillMaxWidth().height(4.dp).background(colorDe(gasto.tienda.color)))
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(gasto.tienda.nombre, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(euros(gasto.totalCentimos), color = Colores.verde, fontWeight = FontWeight.Bold, fontSize = 20.sp)
                Etiqueta(veces(gasto.visitas, "visita", "visitas"))
            }
        }
    }
}
