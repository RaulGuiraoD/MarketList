package marketlist.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import marketlist.datos.*
import marketlist.recursos.*

private const val PRODUCTOS_POR_PAGINA = 20

@Composable
fun PantallaProductos(datos: Datos, cambiar: (Datos.() -> Datos) -> Unit) {
    val campo = rememberTextFieldState()
    val busqueda = campo.text.toString()
    var numero by rememberSaveable { mutableStateOf(0) }
    var seleccionando by remember { mutableStateOf(false) }
    var marcados by remember { mutableStateOf(emptySet<String>()) }
    var borrando by remember { mutableStateOf<Set<String>?>(null) }
    var corrigiendo by remember { mutableStateOf<Producto?>(null) }
    val desplazamiento = rememberLazyListState()

    val encontrados = remember(datos.productos, busqueda) { datos.catalogo(busqueda) }
    val pagina = encontrados.pagina(numero, PRODUCTOS_POR_PAGINA)

    // Al buscar se vuelve a la primera página y se desmarca todo: así no se borra nada que no esté a la vista.
    var busquedaAnterior by rememberSaveable { mutableStateOf("") }
    LaunchedEffect(busqueda) {
        if (busqueda != busquedaAnterior) {
            busquedaAnterior = busqueda
            numero = 0
            marcados = emptySet()
        }
    }
    LaunchedEffect(pagina.numero) { desplazamiento.scrollToItem(0) }

    Column(Modifier.fillMaxSize()) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Surface(shape = RoundedCornerShape(14.dp), color = Color.White, shadowElevation = 2.dp) {
                Row(Modifier.fillMaxWidth().padding(end = 16.dp), verticalAlignment = Alignment.CenterVertically) {
                    CampoTexto(campo, "Buscar...", Modifier.weight(1f), fondo = Color.White)
                    Icono(Res.drawable.ic_buscar, null, Colores.textoSuave, 18.dp)
                }
            }
            if (encontrados.isNotEmpty()) {
                BarraSeleccion(
                    "Seleccionar productos", seleccionando, marcados.size, encontrados.size,
                    alAlternarModo = { seleccionando = !seleccionando; marcados = emptySet() },
                    alMarcarTodo = { todo -> marcados = if (todo) encontrados.map { it.id }.toSet() else emptySet() },
                )
            }
        }
        LazyColumn(
            Modifier.weight(1f).fillMaxWidth(), desplazamiento,
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (encontrados.isEmpty()) {
                item {
                    AvisoVacio(
                        Res.drawable.ic_caja,
                        if (busqueda.isBlank()) "No tienes productos en tu catálogo" else "Ningún producto coincide con la búsqueda",
                    )
                }
            }
            items(pagina.elementos, key = { it.id }) { producto ->
                val marcado = producto.id in marcados
                fun alternar() { marcados = if (marcado) marcados - producto.id else marcados + producto.id }
                Tarjeta {
                    Row(
                        Modifier.then(if (seleccionando) Modifier.clickable(role = Role.Checkbox) { alternar() } else Modifier)
                            .padding(start = if (seleccionando) 4.dp else 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (seleccionando) Checkbox(marcado, { alternar() })
                        Column(Modifier.weight(1f).heightIn(min = 44.dp), verticalArrangement = Arrangement.Center) {
                            Text(producto.nombre, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Etiqueta("Usado ${veces(producto.vecesUsado, "vez", "veces")}")
                        }
                        if (!seleccionando) {
                            BotonIcono(Res.drawable.ic_editar, "Cambiar la zona de ${producto.nombre}", { corrigiendo = producto }, color = Colores.verde, tamano = 16.dp)
                            BotonIcono(Res.drawable.ic_papelera, "Borrar ${producto.nombre}", { borrando = setOf(producto.id) }, color = Colores.rojo, tamano = 16.dp)
                        }
                    }
                }
            }
            item { Paginador(pagina) { numero = it } }
        }
        if (seleccionando && marcados.isNotEmpty()) {
            BotonPrincipal(
                "Eliminar seleccionados (${marcados.size})", { borrando = marcados },
                Modifier.padding(horizontal = 16.dp, vertical = 10.dp), Colores.rojo,
            )
        }
    }

    corrigiendo?.let { producto ->
        DialogoZona(
            producto, tipo = null,
            alElegir = { tipo, zona -> cambiar { cambiarZona(producto.id, tipo, zona) } },
            alCerrar = { corrigiendo = null },
        )
    }
    borrando?.let { ids ->
        val unico = ids.singleOrNull()?.let(datos::producto)
        DialogoBorrar(
            mensaje = (if (unico != null) "¿Eliminar ${unico.nombre}?" else "Vas a eliminar ${ids.size} productos de tu catálogo.") +
                " También se quitará de tus listas y del historial.",
            alConfirmar = {
                cambiar { borrarProductos(ids) }
                marcados = emptySet()
                seleccionando = false
            },
            alCerrar = { borrando = null },
        )
    }
}
