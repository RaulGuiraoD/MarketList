package marketlist.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import marketlist.datos.*
import marketlist.red.AlUnirse
import marketlist.red.ErrorDeRed
import marketlist.red.EstadoFamilia
import marketlist.red.Sincronizador
import marketlist.recursos.*

private enum class PasoFamilia { UNIRSE, CAMBIAR_CODIGO, SALIR }

/** [alcance] es el de la app: crear o unirse termina aunque se salga de esta pantalla. */
@Composable
fun PantallaFamilia(
    datos: Datos,
    sincronizador: Sincronizador,
    alcance: CoroutineScope,
    compartir: (String) -> Unit,
    avisar: (String) -> Unit,
) {
    val estado by sincronizador.estado.collectAsState()
    var paso by remember { mutableStateOf<PasoFamilia?>(null) }
    var ocupado by remember { mutableStateOf(false) }
    var errorAlUnirse by remember { mutableStateOf<String?>(null) }

    fun hacer(hecho: String, accion: suspend () -> Unit) {
        if (ocupado) return
        ocupado = true
        alcance.launch {
            try {
                accion()
                avisar(hecho)
            } catch (_: ErrorDeRed) {
                avisar("No hay conexión. Inténtalo otra vez.")
            } finally {
                ocupado = false
            }
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        val familia = datos.familia
        if (familia == null) {
            Tarjeta(radio = 20.dp) {
                Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("Las mismas listas en todos vuestros móviles", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text(
                        "Uno crea la familia y pasa el código a los demás. Lo que anote cualquiera lo veréis todos, sin registraros.",
                        color = Colores.textoSuave,
                    )
                    BotonPrincipal(if (ocupado) "Un momento..." else "Crear familia", { hacer("Familia creada") { sincronizador.crear(ahora()) } }, activo = !ocupado)
                    BotonSuave("Tengo un código") { if (!ocupado) paso = PasoFamilia.UNIRSE }
                }
            }
        } else {
            Tarjeta(radio = 20.dp) {
                Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Etiqueta("Código de vuestra familia")
                    Text(mostrarCodigo(familia.codigo), fontWeight = FontWeight.Bold, fontSize = 24.sp, textAlign = TextAlign.Center, letterSpacing = 1.sp)
                    EstadoDeFamilia(estado, familia.pendientes.size)
                    if (estado == EstadoFamilia.YA_NO_EXISTE) {
                        Text(
                            "Alguien ha cambiado el código. Pídele el nuevo. Tus listas siguen en este móvil.",
                            color = Colores.textoSuave, textAlign = TextAlign.Center,
                        )
                        BotonPrincipal("Escribir el código nuevo", { paso = PasoFamilia.UNIRSE }, activo = !ocupado)
                    } else {
                        BotonPrincipal("Enviar el código", {
                            compartir(
                                "Vamos a compartir la lista de la compra en MarketList.\n" +
                                    "1. Instálala: https://raulguiraod.github.io/MarketList/instalar.html\n" +
                                    "2. Entra en tu perfil (arriba a la izquierda) > Familia > Tengo un código.\n" +
                                    "Código: ${mostrarCodigo(familia.codigo)}",
                            )
                        })
                    }
                    Text(
                        "Quien tenga el código puede ver y cambiar vuestras listas. Tu perfil y tu presupuesto no se comparten.",
                        color = Colores.textoSuave, fontSize = 14.sp, textAlign = TextAlign.Center,
                    )
                }
            }
            if (estado != EstadoFamilia.YA_NO_EXISTE) BotonSuave("Cambiar el código") { if (!ocupado) paso = PasoFamilia.CAMBIAR_CODIGO }
            BotonSuave("Dejar de compartir") { if (!ocupado) paso = PasoFamilia.SALIR }
        }
        Spacer(Modifier.height(8.dp))
    }

    when (paso) {
        PasoFamilia.UNIRSE -> DialogoUnirse(
            tieneDatos = datos.listas.isNotEmpty() || datos.productos.isNotEmpty() || datos.tiendas.isNotEmpty(),
            ocupado = ocupado,
            error = errorAlUnirse,
            alUnirse = { codigo, modo ->
                ocupado = true
                errorAlUnirse = null
                alcance.launch {
                    try {
                        if (sincronizador.unirse(codigo, modo)) {
                            paso = null
                            avisar("Ya compartís las listas")
                        } else {
                            errorAlUnirse = "No hay ninguna familia con ese código."
                        }
                    } catch (_: ErrorDeRed) {
                        errorAlUnirse = "No hay conexión. Inténtalo otra vez."
                    } finally {
                        ocupado = false
                    }
                }
            },
            alCerrar = { paso = null; errorAlUnirse = null },
        )
        PasoFamilia.CAMBIAR_CODIGO -> DialogoConfirmar(
            "¿Cambiar el código?",
            "El código actual dejará de valer. Los demás tendrán que escribir el nuevo para seguir compartiendo.",
            "Cambiar código", { hacer("Código cambiado") { sincronizador.cambiarCodigo(ahora()) } }, { paso = null },
        )
        PasoFamilia.SALIR -> DialogoConfirmar(
            "¿Dejar de compartir?",
            "Conservarás una copia de las listas en este móvil, pero ya no verás lo que anoten los demás, ni ellos lo tuyo.",
            "Dejar de compartir", { sincronizador.salir() }, { paso = null },
        )
        null -> Unit
    }
}

@Composable
private fun DialogoConfirmar(titulo: String, mensaje: String, accion: String, alConfirmar: () -> Unit, alCerrar: () -> Unit) {
    Dialogo(titulo, alCerrar) {
        Text(mensaje, Modifier.fillMaxWidth(), color = Colores.textoSuave, textAlign = TextAlign.Center)
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            BotonPrincipal(accion, { alConfirmar(); alCerrar() })
            BotonSuave("Cancelar", alCerrar)
        }
    }
}

@Composable
private fun DialogoUnirse(tieneDatos: Boolean, ocupado: Boolean, error: String?, alUnirse: (String, AlUnirse) -> Unit, alCerrar: () -> Unit) {
    val campo = rememberTextFieldState()
    var modo by remember { mutableStateOf(AlUnirse.JUNTAR) }
    val codigo = leerCodigo(campo.text.toString())
    Dialogo("Unirte a una familia", alCerrar) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Etiqueta("Código")
            CampoTexto(
                campo, "ABCD-EFGH-JKMN", Modifier.fillMaxWidth(), centrado = true,
                teclado = KeyboardOptions(capitalization = KeyboardCapitalization.Characters, autoCorrectEnabled = false),
            )
            val aviso = if (codigo == null && campo.text.count { it.isLetterOrDigit() } >= 12) "Ese código no es correcto. Repásalo." else error
            if (aviso != null) Text(aviso, color = Colores.rojo, fontSize = 13.sp)
        }
        if (tieneDatos) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Etiqueta("Lo que ya tienes en este móvil")
                Opcion("Añadirlo a la familia", modo == AlUnirse.JUNTAR) { modo = AlUnirse.JUNTAR }
                Opcion("Empezar solo con lo de la familia", modo == AlUnirse.SOLO_FAMILIA) { modo = AlUnirse.SOLO_FAMILIA }
            }
        }
        BotonPrincipal(
            if (ocupado) "Un momento..." else "Unirme",
            { codigo?.let { alUnirse(it, if (tieneDatos) modo else AlUnirse.SOLO_FAMILIA) } },
            activo = codigo != null && !ocupado,
        )
    }
}

@Composable
private fun Opcion(texto: String, marcada: Boolean, alElegir: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(if (marcada) Colores.verdeClaro else Colores.campo)
            .clickable(role = Role.RadioButton, onClick = alElegir).heightIn(min = 48.dp).padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icono(if (marcada) Res.drawable.ic_hecho else Res.drawable.ic_circulo, if (marcada) "Elegida" else null, if (marcada) Colores.verde else Colores.textoSuave)
        Text(texto, Modifier.padding(start = 10.dp), fontWeight = if (marcada) FontWeight.Bold else FontWeight.Normal)
    }
}

/** Punto de color y texto: "Al día", "Sin conexión"... */
@Composable
fun EstadoDeFamilia(estado: EstadoFamilia, pendientes: Int, modifier: Modifier = Modifier) {
    val (color, texto) = when (estado) {
        EstadoFamilia.AL_DIA -> Colores.verde to if (pendientes == 0) "Familia al día" else "Enviando..."
        EstadoFamilia.CONECTANDO -> Colores.textoSuave to "Conectando con la familia..."
        EstadoFamilia.SIN_CONEXION -> Color(0xFFB45309) to
            if (pendientes == 0) "Sin conexión" else "Sin conexión. Lo tuyo se enviará al volver."
        EstadoFamilia.YA_NO_EXISTE -> Colores.rojo to "El código de la familia ha cambiado"
    }
    Row(modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(8.dp).background(color, CircleShape))
        Text(texto, Modifier.padding(start = 8.dp), color = color, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
    }
}
