package marketlist.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import marketlist.datos.*
import marketlist.recursos.*
import org.jetbrains.compose.resources.DrawableResource

/** Pasos para cerrar una lista. El aviso solo sale si queda algo sin tachar. */
private enum class Cierre { AVISO, IMPORTE, IMPORTE_Y_LISTA_NUEVA }

@Composable
fun PantallaLista(
    datos: Datos,
    lista: ListaCompra,
    cambiar: (Datos.() -> Datos) -> Unit,
    alFinalizar: (aviso: String) -> Unit,
    avisar: (String) -> Unit,
) {
    var orden by rememberSaveable { mutableStateOf(Orden.RECIENTES) }
    var cierre by rememberSaveable { mutableStateOf<Cierre?>(null) }
    var corrigiendo by remember { mutableStateOf<Producto?>(null) }
    val filas = datos.filas(lista, orden)
    val abierta = !lista.finalizada
    val pendientes = datos.pendientes(lista)

    Column(Modifier.fillMaxSize()) {
        LazyColumn(
            Modifier.weight(1f).fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item(key = "cabecera") {
                if (abierta) {
                    AnadirProducto(datos, lista) { nombre, desdeSugerencia ->
                        val conocido = datos.productoLlamado(nombre)?.nombre
                        cambiar { anadirProducto(lista.id, nombre, ::nuevoId) }
                        when {
                            desdeSugerencia -> avisar("Producto añadido: $nombre")
                            conocido != null && conocido != normalizarNombre(nombre) -> avisar("Añadido como $conocido, que ya tenías")
                        }
                    }
                } else {
                    CompraFinalizada(lista)
                }
            }
            item(key = "orden") {
                Row(
                    Modifier.fillMaxWidth().padding(start = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Etiqueta(productos(filas.size))
                    SelectorOrden(orden) { orden = it }
                }
            }
            if (filas.isEmpty()) item(key = "vacia") { AvisoVacio(Res.drawable.ic_vacio, "Tu lista está vacía") }
            itemsIndexed(filas, key = { _, fila -> fila.item.id }) { i, fila ->
                Column(Modifier.animateItem()) {
                    val anterior = filas.getOrNull(i - 1)
                    val cambiaZona = anterior == null || anterior.zona != fila.zona
                    if (orden == Orden.ZONAS && cambiaZona) {
                        Text(
                            fila.zona.uppercase(),
                            Modifier.padding(top = 8.dp, bottom = 6.dp).background(Colores.verdeClaro, RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            color = Colores.verde, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                        )
                    }
                    FilaProducto(
                        fila = fila,
                        abierta = abierta,
                        mostrarZona = orden != Orden.ZONAS,
                        alTachar = { cambiar { alternarComprado(lista.id, fila.item.id, ahora()) } },
                        alCorregirZona = { corrigiendo = fila.producto },
                        alCambiarCantidad = { cambiar { cambiarCantidad(lista.id, fila.item.id, it) } },
                        alQuitar = { cambiar { quitarItem(lista.id, fila.item.id) } },
                    )
                }
            }
        }
        if (abierta && filas.isNotEmpty()) {
            BotonPrincipal(
                "Finalizar compra", { cierre = if (pendientes.isEmpty()) Cierre.IMPORTE else Cierre.AVISO },
                Modifier.padding(horizontal = 16.dp, vertical = 10.dp), Colores.oscuro,
            )
        }
    }

    corrigiendo?.let { producto ->
        DialogoZona(
            producto, datos.tipoDe(lista),
            alElegir = { tipo, zona -> cambiar { cambiarZona(producto.id, tipo, zona) } },
            alCerrar = { corrigiendo = null },
        )
    }

    val paso = cierre
    when {
        paso == null -> {}
        // Con el aviso abierto, la familia puede tachar lo que faltaba: entonces se pasa al importe.
        paso == Cierre.AVISO && pendientes.isNotEmpty() -> DialogoPendientes(
            pendientes.map { it.producto.nombre },
            alPasar = { cierre = Cierre.IMPORTE_Y_LISTA_NUEVA },
            alCerrarLista = { cierre = Cierre.IMPORTE },
            alCerrar = { cierre = null },
        )
        else -> DialogoFinalizar(
            alConfirmar = { total ->
                cierre = null
                if (paso == Cierre.IMPORTE_Y_LISTA_NUEVA && pendientes.isNotEmpty()) {
                    cambiar { finalizarPasandoPendientes(lista.id, nuevoId(), total, ahora(), ::nuevoId) }
                    alFinalizar("Compra finalizada. Lo que faltaba está en una lista nueva")
                } else {
                    cambiar { finalizarLista(lista.id, total, ahora()) }
                    alFinalizar("Compra finalizada")
                }
            },
            alCerrar = { cierre = null },
        )
    }
}

@Composable
private fun AnadirProducto(datos: Datos, lista: ListaCompra, alAnadir: (nombre: String, desdeSugerencia: Boolean) -> Unit) {
    val campo = rememberTextFieldState()
    val texto = campo.text.toString()
    var verFrecuentes by rememberSaveable { mutableStateOf(false) }
    // Se activa al tocar el campo y ya no se quita: si las sugerencias se ocultaran al perder el foco,
    // en el navegador desaparecerían antes de registrar el toque sobre ellas.
    var verSugerencias by rememberSaveable { mutableStateOf(false) }
    val foco = remember { FocusRequester() }
    val enviar = {
        if (campo.text.isNotBlank()) {
            alAnadir(campo.text.toString(), false)
            campo.clearText()
        }
    }
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(shape = CircleShape, color = Color.White, shadowElevation = 2.dp) {
            Row(Modifier.fillMaxWidth().padding(6.dp), verticalAlignment = Alignment.CenterVertically) {
                // Al aceptar no se oculta el teclado: se pueden añadir varios productos seguidos.
                CampoTexto(
                    campo, "Añadir producto...", Modifier.weight(1f).focusRequester(foco).onFocusChanged { if (it.isFocused) verSugerencias = true }, fondo = Color.White,
                    teclado = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
                    alAceptar = { enviar() },
                )
                Box(
                    Modifier.size(44.dp).clip(CircleShape).background(Colores.verde)
                        .clickable(role = Role.Button, onClick = enviar),
                    contentAlignment = Alignment.Center,
                ) { Icono(Res.drawable.ic_mas, "Añadir producto", Color.White, 18.dp) }
            }
        }
        val sugerencias = if (verSugerencias) datos.sugerencias(lista, texto) else emptyList()
        if (sugerencias.isNotEmpty()) {
            // En una sola fila que se desliza, para que la lista siga a la vista con el teclado abierto.
            Row(
                Modifier.fillMaxWidth().padding(top = 8.dp).horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                sugerencias.forEach {
                    Sugerencia(it.nombre) {
                        alAnadir(it.nombre, true)
                        campo.clearText()
                        foco.requestFocus() // El teclado sigue abierto para el siguiente producto.
                    }
                }
            }
        }
        if (texto.isBlank()) {
            Row(
                Modifier.heightIn(min = 44.dp).clip(CircleShape)
                    .clickable(role = Role.Button) { verFrecuentes = !verFrecuentes }.padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icono(Res.drawable.ic_estrellas, null, Colores.verde, 14.dp)
                Text(
                    if (verFrecuentes) "OCULTAR FRECUENTES" else "VER FRECUENTES", Modifier.padding(start = 6.dp),
                    color = Colores.verde, fontWeight = FontWeight.Bold, fontSize = 12.sp, letterSpacing = 1.sp,
                )
            }
            val frecuentes = if (verFrecuentes) datos.frecuentes() else emptyList()
            if (frecuentes.isNotEmpty()) {
                FlowRow(
                    Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    frecuentes.forEach { Sugerencia(it.nombre) { alAnadir(it.nombre, true) } }
                }
            } else if (verFrecuentes) {
                Text("Aquí verás los productos que más compras.", color = Colores.textoSuave, fontSize = 14.sp)
            }
        }
    }
}

@Composable
private fun Sugerencia(nombre: String, alPulsar: () -> Unit) {
    Text(
        nombre,
        Modifier.clip(RoundedCornerShape(10.dp)).background(Color.White)
            .border(1.dp, Colores.borde, RoundedCornerShape(10.dp))
            .clickable(role = Role.Button, onClick = alPulsar)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        fontSize = 14.sp, maxLines = 1,
    )
}

@Composable
private fun SelectorOrden(orden: Orden, alElegir: (Orden) -> Unit) {
    var abierto by remember { mutableStateOf(false) }
    Box {
        Row(
            Modifier.clip(CircleShape).clickable(role = Role.DropdownList) { abierto = true }
                .heightIn(min = 44.dp).padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icono(Res.drawable.ic_ordenar, null, Colores.verde, 14.dp)
            Etiqueta(
                when (orden) {
                    Orden.RECIENTES -> "Recientes"
                    Orden.ZONAS -> "Por zonas"
                    Orden.CANTIDAD -> "Por cantidad"
                },
                Modifier.padding(start = 6.dp),
            )
        }
        DropdownMenu(abierto, { abierto = false }) {
            @Composable
            fun opcion(valor: Orden, icono: DrawableResource, texto: String) = DropdownMenuItem(
                text = { Text(texto) },
                leadingIcon = { Icono(icono, null, Colores.textoSuave, 16.dp) },
                onClick = { alElegir(valor); abierto = false },
            )
            opcion(Orden.RECIENTES, Res.drawable.ic_recientes, "Recientes (Modo Casa)")
            opcion(Orden.ZONAS, Res.drawable.ic_zonas, "Por Zonas (Modo Tienda)")
            opcion(Orden.CANTIDAD, Res.drawable.ic_cantidad, "Por Cantidad")
        }
    }
}

@Composable
private fun FilaProducto(
    fila: Fila,
    abierta: Boolean,
    mostrarZona: Boolean,
    alTachar: () -> Unit,
    alCorregirZona: () -> Unit,
    alCambiarCantidad: (Int) -> Unit,
    alQuitar: () -> Unit,
) {
    val (item, producto, zona) = fila
    Tarjeta(Modifier.alpha(if (item.comprado) 0.6f else 1f)) {
        Row(Modifier.padding(horizontal = 4.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            // Se tacha pulsando el círculo o el nombre: más fácil con una sola mano.
            Row(
                Modifier.weight(1f).clip(RoundedCornerShape(12.dp))
                    .clickable(
                        enabled = abierta, role = Role.Checkbox,
                        onClickLabel = if (item.comprado) "Desmarcar" else "Marcar como comprado", onClick = alTachar,
                    ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(44.dp), contentAlignment = Alignment.Center) {
                    if (item.comprado) Icono(Res.drawable.ic_hecho, "Comprado", Colores.verde, 22.dp)
                    else Icono(Res.drawable.ic_circulo, "Sin comprar", Colores.textoSuave.copy(alpha = 0.6f), 22.dp)
                }
                Column {
                    Text(
                        producto.nombre, maxLines = 1, overflow = TextOverflow.Ellipsis,
                        fontWeight = if (item.comprado) FontWeight.Normal else FontWeight.SemiBold,
                        textDecoration = if (item.comprado) TextDecoration.LineThrough else null,
                    )
                    if (mostrarZona) {
                        Row(
                            Modifier.clip(RoundedCornerShape(6.dp))
                                .clickable(enabled = abierta, role = Role.Button, onClickLabel = "Cambiar la zona", onClick = alCorregirZona)
                                .padding(top = 4.dp, bottom = 6.dp, end = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                zona.uppercase(), Modifier.weight(1f, fill = false), color = Colores.textoSuave, fontSize = 11.sp,
                                fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis,
                            )
                            if (abierta) {
                                Spacer(Modifier.width(6.dp))
                                Icono(Res.drawable.ic_editar, null, Colores.textoSuave.copy(alpha = 0.7f), 10.dp)
                            }
                        }
                    }
                }
            }
            if (abierta) BotonCantidad(Res.drawable.ic_restar, "Quitar uno de ${producto.nombre}") { alCambiarCantidad(-1) }
            Text("${item.cantidad}", Modifier.widthIn(min = 22.dp).padding(horizontal = 2.dp), textAlign = TextAlign.Center, fontWeight = FontWeight.Bold)
            if (abierta) {
                BotonCantidad(Res.drawable.ic_sumar, "Añadir uno de ${producto.nombre}") { alCambiarCantidad(1) }
                BotonIcono(Res.drawable.ic_borrar, "Quitar ${producto.nombre}", alQuitar, color = Colores.rojo.copy(alpha = 0.45f))
            } else {
                Spacer(Modifier.width(16.dp))
            }
        }
    }
}

/** Cambia de uno en uno; si se mantiene pulsado, sigue cambiando. */
@Composable
private fun BotonCantidad(icono: DrawableResource, descripcion: String, alCambiar: () -> Unit) {
    val accion by rememberUpdatedState(alCambiar)
    Box(
        Modifier.size(width = 36.dp, height = 44.dp)
            .semantics { role = Role.Button; onClick { accion(); true } }
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        coroutineScope {
                            val repeticion = launch {
                                delay(500)
                                while (true) { accion(); delay(150) }
                            }
                            tryAwaitRelease()
                            repeticion.cancel()
                        }
                    },
                    onLongPress = {}, // Para que al soltar una pulsación larga no cuente también como corta.
                    onTap = { accion() },
                )
            },
        contentAlignment = Alignment.Center,
    ) { Icono(icono, descripcion, Colores.verde, 22.dp) }
}

@Composable
private fun CompraFinalizada(lista: ListaCompra) {
    Column(
        Modifier.fillMaxWidth().background(Colores.verdeClaro, RoundedCornerShape(16.dp)).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icono(Res.drawable.ic_hecho, null, Colores.verde, 26.dp)
        Text("COMPRA FINALIZADA", color = Colores.verde, fontWeight = FontWeight.Bold, fontSize = 13.sp, letterSpacing = 1.sp)
        Text("Total ticket: ${if (lista.totalCentimos > 0) euros(lista.totalCentimos) else "No registrado"}", fontSize = 14.sp)
    }
}

@Composable
private fun DialogoPendientes(nombres: List<String>, alPasar: () -> Unit, alCerrarLista: () -> Unit, alCerrar: () -> Unit) {
    Dialogo("Faltan productos por tachar", alCerrar) {
        Text(
            "${if (nombres.size == 1) "Te queda 1" else "Te quedan ${nombres.size}"}: ${enumerar(nombres)}.",
            Modifier.fillMaxWidth(), color = Colores.textoSuave, textAlign = TextAlign.Center,
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            BotonPrincipal("Pasarlos a una lista nueva", alPasar)
            BotonSuave("Cerrar definitivamente", alCerrarLista)
        }
    }
}

@Composable
private fun DialogoFinalizar(alConfirmar: (Long) -> Unit, alCerrar: () -> Unit) {
    val campo = rememberTextFieldState()
    val texto = campo.text.toString()
    val total = if (texto.isBlank()) 0L else leerImporte(texto)
    Dialogo("Resumen de pago", alCerrar) {
        Text("Introduce el importe total de la compra", Modifier.fillMaxWidth(), color = Colores.textoSuave, textAlign = TextAlign.Center)
        CampoTexto(
            campo, "0,00 €", Modifier.fillMaxWidth(), centrado = true,
            teclado = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        )
        Text(
            if (total == null) "Escribe un importe como 12,50." else "Puedes dejarlo vacío.",
            Modifier.fillMaxWidth(), fontSize = 13.sp, textAlign = TextAlign.Center,
            color = if (total == null) Colores.rojo else Colores.textoSuave,
        )
        BotonPrincipal("Cerrar lista", { total?.let(alConfirmar) }, activo = total != null)
    }
}

@Composable
fun DialogoCambiarTienda(datos: Datos, lista: ListaCompra, alElegir: (String) -> Unit, alCerrar: () -> Unit) {
    var elegida by rememberSaveable { mutableStateOf(lista.tiendaId) }
    Dialogo("Cambiar tienda", alCerrar) {
        SelectorTienda(datos.tiendas.sortedBy { it.nombre }, elegida, "Elige una tienda") { elegida = it }
        BotonPrincipal("Actualizar tienda", { alElegir(elegida); alCerrar() })
    }
}
