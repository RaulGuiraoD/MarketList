package marketlist.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import marketlist.datos.*
import marketlist.recursos.*
import marketlist.red.Sincronizador
import org.jetbrains.compose.resources.DrawableResource

@Serializable object RutaInicio
@Serializable data class RutaLista(val id: String)
@Serializable object RutaHistorial
@Serializable object RutaTiendas
@Serializable object RutaProductos
@Serializable object RutaEstadisticas
@Serializable object RutaPerfil
@Serializable object RutaFamilia

private class Pestana(val ruta: Any, val nombre: String, val titulo: String, val icono: DrawableResource)

private val pestanas = listOf(
    Pestana(RutaInicio, "Inicio", "MarketList", Res.drawable.ic_inicio),
    Pestana(RutaHistorial, "Historial", "Compras pasadas", Res.drawable.ic_historial),
    Pestana(RutaTiendas, "Tiendas", "Mis tiendas", Res.drawable.ic_tiendas),
    Pestana(RutaProductos, "Productos", "Catálogo", Res.drawable.ic_productos),
    Pestana(RutaEstadisticas, "Stats", "Estadísticas", Res.drawable.ic_estadisticas),
)

/**
 * [alCrearNavegacion] permite a la web enlazar el botón "atrás" del navegador.
 * [compartir] abre el menú de compartir del móvil con un texto.
 * [version] es la instalada. [actualizacion] es la nueva, si la hay, y [actualizar] la instala.
 */
@Composable
fun App(
    repositorio: Repositorio,
    sincronizador: Sincronizador,
    compartir: (String) -> Unit,
    version: String,
    actualizacion: Actualizacion?,
    actualizar: () -> Unit,
    alCrearNavegacion: suspend (NavHostController) -> Unit = {},
) {
    val datos by repositorio.datos.collectAsState()
    val estadoFamilia by sincronizador.estado.collectAsState()
    val navegacion = rememberNavController()
    val entrada by navegacion.currentBackStackEntryAsState()
    val avisos = remember { SnackbarHostState() }
    val alcance = rememberCoroutineScope()
    var cambiandoTienda by remember { mutableStateOf(false) }

    LaunchedEffect(navegacion) { alCrearNavegacion(navegacion) }

    val destino = entrada?.destination
    val enInicio = destino == null || destino.hasRoute(RutaInicio::class)
    val lista = if (destino?.hasRoute(RutaLista::class) == true) datos.lista(entrada!!.toRoute<RutaLista>().id) else null
    val pestana = pestanas.find { destino?.hasRoute(it.ruta::class) == true }

    fun avisar(texto: String) {
        alcance.launch {
            avisos.currentSnackbarData?.dismiss()
            avisos.showSnackbar(texto, duration = SnackbarDuration.Short)
        }
    }

    fun volver() {
        if (!navegacion.popBackStack()) navegacion.navigate(RutaInicio)
    }

    TemaMarketList {
        Scaffold(
            containerColor = Colores.fondo,
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                Cabecera(
                    titulo = when {
                        lista != null -> datos.tienda(lista.tiendaId)?.nombre.orEmpty()
                        destino?.hasRoute(RutaPerfil::class) == true -> "Mi perfil"
                        destino?.hasRoute(RutaFamilia::class) == true -> "Familia"
                        else -> pestana?.titulo ?: "MarketList"
                    },
                    izquierda = {
                        if (enInicio) {
                            BotonPerfil(datos.perfil.foto) { navegacion.navigate(RutaPerfil) }
                        } else {
                            BotonIcono(Res.drawable.ic_atras, "Volver", ::volver, conFondo = true, tamano = 16.dp)
                        }
                    },
                    derecha = {
                        if (lista != null) {
                            BotonIcono(Res.drawable.ic_cambiar, "Cambiar de tienda", { cambiandoTienda = true }, conFondo = true, tamano = 16.dp)
                        }
                    },
                )
            },
            bottomBar = {
                BarraInferior(pestana) {
                    navegacion.navigate(it.ruta) {
                        popUpTo(RutaInicio)
                        launchSingleTop = true
                    }
                }
            },
            snackbarHost = {
                SnackbarHost(avisos) { Snackbar(it, shape = CircleShape, containerColor = Colores.verde, contentColor = Color.White) }
            },
        ) { margen ->
            Box(Modifier.fillMaxSize().padding(margen).consumeWindowInsets(margen), contentAlignment = Alignment.TopCenter) {
                NavHost(navegacion, RutaInicio, Modifier.widthIn(max = 600.dp).fillMaxSize()) {
                    composable<RutaInicio> {
                        PantallaInicio(
                            datos, estadoFamilia, actualizacion, repositorio::cambiar,
                            actualizar = actualizar,
                            abrirFamilia = { navegacion.navigate(RutaFamilia) },
                            abrirLista = { navegacion.navigate(RutaLista(it)) },
                        )
                    }
                    composable<RutaLista> { pantalla ->
                        val abierta = datos.lista(pantalla.toRoute<RutaLista>().id)
                        if (abierta == null) {
                            AvisoVacio(Res.drawable.ic_vacio, "Esta lista ya no existe")
                        } else {
                            PantallaLista(
                                datos, abierta, repositorio::cambiar,
                                alFinalizar = { navegacion.popBackStack(RutaInicio, inclusive = false); avisar("Compra finalizada") },
                                avisar = ::avisar,
                            )
                        }
                    }
                    composable<RutaHistorial> {
                        PantallaHistorial(datos, repositorio::cambiar) { navegacion.navigate(RutaLista(it)) }
                    }
                    composable<RutaTiendas> { PantallaTiendas(datos, repositorio::cambiar) }
                    composable<RutaProductos> { PantallaProductos(datos, repositorio::cambiar) }
                    composable<RutaEstadisticas> { PantallaEstadisticas(datos) }
                    composable<RutaPerfil> {
                        PantallaPerfil(
                            datos.perfil, version,
                            alGuardar = { nuevo ->
                                repositorio.cambiar { copy(perfil = nuevo) }
                                navegacion.popBackStack(RutaInicio, inclusive = false)
                                avisar("Perfil actualizado con éxito")
                            },
                            avisar = ::avisar,
                            abrirFamilia = { navegacion.navigate(RutaFamilia) },
                        )
                    }
                    composable<RutaFamilia> { PantallaFamilia(datos, sincronizador, alcance, compartir, ::avisar) }
                }
            }
        }
        if (cambiandoTienda && lista != null) {
            DialogoCambiarTienda(
                datos, lista,
                alElegir = { repositorio.cambiar { cambiarTienda(lista.id, it) } },
                alCerrar = { cambiandoTienda = false },
            )
        }
    }
}

@Composable
private fun BotonPerfil(foto: String?, alPulsar: () -> Unit) {
    Box(
        Modifier.size(44.dp).shadow(2.dp, CircleShape).background(Color.White)
            .clickable(role = Role.Button, onClickLabel = "Mi perfil", onClick = alPulsar),
        contentAlignment = Alignment.Center,
    ) {
        if (!FotoPerfil(foto, Modifier.fillMaxSize())) Icono(Res.drawable.ic_perfil, "Mi perfil", tamano = 16.dp)
    }
}

@Composable
private fun Cabecera(titulo: String, izquierda: @Composable () -> Unit, derecha: @Composable () -> Unit) {
    Row(
        Modifier.fillMaxWidth().background(Colores.fondo)
            .windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(44.dp)) { izquierda() }
        Text(
            titulo.uppercase(), Modifier.weight(1f).padding(horizontal = 8.dp), textAlign = TextAlign.Center,
            fontWeight = FontWeight.Bold, fontSize = 20.sp, letterSpacing = 0.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis,
        )
        Box(Modifier.size(44.dp)) { derecha() }
    }
}

@Composable
private fun BarraInferior(actual: Pestana?, alElegir: (Pestana) -> Unit) {
    Surface(color = Color.White, shadowElevation = 12.dp) {
        Row(
            Modifier.fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))
                .height(62.dp),
        ) {
            pestanas.forEach { pestana ->
                val marcada = pestana === actual
                val color = if (marcada) Colores.verde else Colores.textoSuave
                Column(
                    Modifier.weight(1f).fillMaxHeight().selectable(marcada, role = Role.Tab) { alElegir(pestana) },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Icono(pestana.icono, null, color, 22.dp)
                    Text(pestana.nombre, color = color, fontSize = 12.sp, fontWeight = if (marcada) FontWeight.Bold else FontWeight.Normal)
                }
            }
        }
    }
}
