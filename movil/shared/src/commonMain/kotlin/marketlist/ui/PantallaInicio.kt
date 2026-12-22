package marketlist.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import marketlist.datos.*
import marketlist.recursos.*
import marketlist.red.EstadoFamilia
import org.jetbrains.compose.resources.painterResource

@Composable
fun PantallaInicio(
    datos: Datos,
    estadoFamilia: EstadoFamilia,
    actualizacion: Actualizacion?,
    cambiar: (Datos.() -> Datos) -> Unit,
    actualizar: () -> Unit,
    abrirFamilia: () -> Unit,
    abrirLista: (String) -> Unit,
) {
    var creandoTienda by rememberSaveable { mutableStateOf(false) }
    var borrando by remember { mutableStateOf<ListaCompra?>(null) }
    val abiertas = datos.listasAbiertas()

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (actualizacion != null) item { AvisoActualizacion(actualizacion, actualizar) }
        item {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Saludo(datos)
                datos.familia?.let { familia ->
                    Box(
                        Modifier.clip(CircleShape).clickable(role = Role.Button, onClick = abrirFamilia)
                            .heightIn(min = 44.dp).padding(horizontal = 16.dp),
                        contentAlignment = Alignment.Center,
                    ) { EstadoDeFamilia(estadoFamilia, familia.pendientes.size) }
                }
            }
        }
        item {
            NuevaLista(
                tiendas = datos.tiendas.sortedBy { it.nombre },
                alAnadirTienda = { creandoTienda = true },
                alEmpezar = { tiendaId ->
                    val id = nuevoId()
                    cambiar { crearLista(id, tiendaId, ahora()) }
                    abrirLista(id)
                },
            )
        }
        item {
            Row(
                Modifier.fillMaxWidth().padding(start = 8.dp, end = 8.dp, top = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("LISTAS ABIERTAS", fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp)
                Text(
                    "${abiertas.size}",
                    Modifier.background(Colores.verdeClaro, CircleShape).padding(horizontal = 14.dp, vertical = 4.dp),
                    color = Colores.verde, fontWeight = FontWeight.Bold, fontSize = 13.sp,
                )
            }
        }
        if (abiertas.isEmpty()) {
            item { Tarjeta { AvisoVacio(Res.drawable.ic_sonrisa, "No tienes compras pendientes.") } }
        }
        items(abiertas, key = { it.id }) { lista ->
            datos.tienda(lista.tiendaId)?.let { tienda ->
                FilaListaAbierta(lista, tienda, { abrirLista(lista.id) }, { borrando = lista })
            }
        }
    }

    if (creandoTienda) {
        DialogoTienda(
            existentes = datos.tiendas,
            alGuardar = { nombre, color, tipo -> cambiar { anadirTienda(nuevoId(), nombre, color, tipo) } },
            alCerrar = { creandoTienda = false },
        )
    }
    borrando?.let { lista ->
        DialogoBorrar(
            mensaje = "¿Borrar lista de ${datos.tienda(lista.tiendaId)?.nombre.orEmpty()}?",
            alConfirmar = { cambiar { borrarListaAbierta(lista.id) } },
            alCerrar = { borrando = null },
        )
    }
}

@Composable
private fun AvisoActualizacion(actualizacion: Actualizacion, actualizar: () -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Colores.verdeClaro).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column {
            val numero = actualizacion.version?.let { " ($it)" }.orEmpty()
            Text("Hay una versión nueva$numero", color = Colores.verde, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            Text("No pierdes tus listas. ${actualizacion.nota}".trim(), fontSize = 14.sp)
        }
        if (actualizacion.fase == FaseActualizacion.FALLO) {
            Text("No se ha podido actualizar. Comprueba la conexión e inténtalo otra vez.", color = Colores.rojo, fontSize = 14.sp)
        }
        val enMarcha = actualizacion.fase == FaseActualizacion.EN_MARCHA
        BotonPrincipal(
            when {
                !enMarcha -> "Actualizar"
                actualizacion.porcentaje > 0 -> "Descargando ${actualizacion.porcentaje} %"
                else -> "Un momento..."
            },
            actualizar,
            activo = !enMarcha,
        )
    }
}

@Composable
private fun Saludo(datos: Datos) {
    val (inicioMes, finMes) = mesActual(ahora())
    val gasto = datos.gastoEntre(inicioMes, finMes)
    Column(Modifier.fillMaxWidth().padding(bottom = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Image(painterResource(Res.drawable.logo), null, Modifier.height(100.dp))
        Spacer(Modifier.height(12.dp))
        val nombre = datos.perfil.nombre
        Text(if (nombre.isBlank()) "¡Hola!" else "¡Hola, $nombre!", fontWeight = FontWeight.Bold, fontSize = 24.sp)
        Text(
            if (gasto > 0) "Este mes llevas gastados ${euros(gasto)}." else "¿Listo para llenar la despensa hoy?",
            color = Colores.textoSuave, fontSize = 14.sp, textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun NuevaLista(tiendas: List<Tienda>, alAnadirTienda: () -> Unit, alEmpezar: (String) -> Unit) {
    var elegida by rememberSaveable { mutableStateOf<String?>(null) }
    Tarjeta(radio = 20.dp) {
        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Icono(Res.drawable.ic_magia, null, Colores.verde)
                Text("Nueva Lista", Modifier.padding(start = 8.dp).weight(1f), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                OutlinedButton(
                    onClick = alAnadirTienda,
                    border = BorderStroke(1.dp, Colores.verde),
                    contentPadding = PaddingValues(horizontal = 12.dp),
                ) {
                    Icono(Res.drawable.ic_mas, null, Colores.verde, 12.dp)
                    Text("AÑADIR TIENDA", Modifier.padding(start = 6.dp), fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
            SelectorTienda(tiendas, elegida, "¿A qué tienda vas hoy?") { elegida = it }
            BotonPrincipal("Empezar ahora", { elegida?.let(alEmpezar) }, activo = tiendas.any { it.id == elegida })
        }
    }
}

@Composable
fun SelectorTienda(tiendas: List<Tienda>, elegida: String?, ejemplo: String, alElegir: (String) -> Unit) =
    Selector(tiendas.find { it.id == elegida }?.nombre, ejemplo) { cerrar ->
        if (tiendas.isEmpty()) OpcionSelector("Añade antes una tienda", color = Colores.textoSuave, alPulsar = cerrar)
        tiendas.forEach { tienda ->
            OpcionSelector(
                tienda.nombre,
                icono = { Box(Modifier.size(12.dp).background(colorDe(tienda.color), CircleShape)) },
            ) { alElegir(tienda.id); cerrar() }
        }
    }

/** Campo que despliega un menú. Las [opciones] reciben la función que lo cierra. */
@Composable
fun Selector(elegido: String?, ejemplo: String, opciones: @Composable (cerrar: () -> Unit) -> Unit) {
    var abierto by remember { mutableStateOf(false) }
    Box {
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Colores.campo)
                .clickable(role = Role.DropdownList) { abierto = true }
                .heightIn(min = 52.dp).padding(horizontal = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(elegido ?: ejemplo, Modifier.weight(1f), color = if (elegido == null) Colores.textoSuave else Colores.texto)
            Icono(Res.drawable.ic_desplegar, null, tamano = 14.dp)
        }
        DropdownMenu(abierto, { abierto = false }) { opciones { abierto = false } }
    }
}

@Composable
fun OpcionSelector(texto: String, color: Color = Colores.texto, icono: @Composable (() -> Unit)? = null, alPulsar: () -> Unit) =
    DropdownMenuItem(text = { Text(texto, color = color) }, onClick = alPulsar, leadingIcon = icono)

@Composable
private fun FilaListaAbierta(lista: ListaCompra, tienda: Tienda, alAbrir: () -> Unit, alBorrar: () -> Unit) {
    Tarjeta {
        Row(Modifier.height(IntrinsicSize.Min).clickable(onClick = alAbrir), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.width(5.dp).fillMaxHeight().background(colorDe(tienda.color)))
            Column(Modifier.weight(1f).padding(16.dp)) {
                Text(tienda.nombre, fontWeight = FontWeight.Bold, fontSize = 19.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Row(Modifier.padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icono(Res.drawable.ic_reloj, null, Colores.textoSuave, 12.dp)
                    Text(
                        fechaYHora(lista.creadaEn), Modifier.padding(start = 4.dp, end = 12.dp),
                        color = Colores.textoSuave, fontSize = 13.sp,
                    )
                    Text(
                        productos(lista.items.size),
                        Modifier.background(Colores.campo, CircleShape).padding(horizontal = 8.dp, vertical = 3.dp),
                        fontWeight = FontWeight.Bold, fontSize = 11.sp,
                    )
                }
            }
            BotonIcono(
                Res.drawable.ic_borrar, "Borrar lista de ${tienda.nombre}", alBorrar,
                Modifier.padding(end = 8.dp), Colores.rojo.copy(alpha = 0.45f), 22.dp,
            )
        }
    }
}

fun productos(cantidad: Int): String = if (cantidad == 1) "1 PRODUCTO" else "$cantidad PRODUCTOS"

private val coloresDeTienda = listOf(
    "#2d5a27" to "Verde", "#0a8f34" to "Verde vivo", "#0d9488" to "Turquesa", "#0050aa" to "Azul",
    "#4f46e5" to "Añil", "#7c3aed" to "Morado", "#db2777" to "Rosa", "#dc2626" to "Rojo",
    "#ea580c" to "Naranja", "#eab308" to "Amarillo", "#854d0e" to "Marrón", "#475569" to "Gris",
)

/** Crea una tienda nueva o, si se pasa [editada], cambia una que ya existe. */
@Composable
fun DialogoTienda(
    existentes: List<Tienda>,
    alGuardar: (nombre: String, color: String, tipo: TipoTienda) -> Unit,
    alCerrar: () -> Unit,
    editada: Tienda? = null,
) {
    val campo = rememberTextFieldState(editada?.nombre.orEmpty())
    val nombre = campo.text.toString()
    var color by rememberSaveable { mutableStateOf(editada?.color ?: coloresDeTienda.first().first) }
    var tipo by rememberSaveable { mutableStateOf(editada?.tipo ?: TipoTienda.SUPER) }
    val limpio = normalizarNombre(nombre)
    val repetida = existentes.any { it.nombre == limpio && it.id != editada?.id }

    Dialogo(if (editada == null) "Nueva tienda" else "Editar tienda", alCerrar) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Etiqueta("Nombre de la tienda")
            CampoTexto(
                campo, "Ej: Lidl, Zara, Ikea...", Modifier.fillMaxWidth(),
                teclado = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
            )
            if (repetida) Text("Ya tienes una tienda con ese nombre.", color = Colores.rojo, fontSize = 13.sp)
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Etiqueta("Tipo de tienda")
            SelectorTipo(tipo) { tipo = it }
        }
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Etiqueta("Color para identificarla")
            coloresDeTienda.chunked(6).forEach { fila ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    fila.forEach { (hex, descripcion) ->
                        val marcado = hex == color
                        Box(
                            Modifier.size(40.dp)
                                .then(if (marcado) Modifier.border(3.dp, colorDe(hex), CircleShape) else Modifier)
                                .clip(CircleShape)
                                .selectable(marcado, role = Role.RadioButton) { color = hex }
                                .semantics { contentDescription = descripcion }
                                .padding(6.dp).background(colorDe(hex), CircleShape),
                        )
                    }
                }
            }
        }
        BotonPrincipal(
            if (editada == null) "Guardar tienda" else "Guardar cambios", { alGuardar(nombre, color, tipo); alCerrar() },
            activo = limpio.isNotEmpty() && !repetida,
        )
    }
}
