package marketlist.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import marketlist.datos.*
import marketlist.recursos.*

private val nombresDeSexo = mapOf(
    Sexo.NO_INDICADO to "Prefiero no decirlo",
    Sexo.MASCULINO to "Masculino",
    Sexo.FEMENINO to "Femenino",
    Sexo.OTRO to "Otro",
)

@Composable
fun PantallaPerfil(
    perfil: Perfil,
    version: String,
    alGuardar: (Perfil) -> Unit,
    avisar: (String) -> Unit,
    abrirFamilia: () -> Unit,
) {
    val nombre = rememberTextFieldState(perfil.nombre)
    val apellidos = rememberTextFieldState(perfil.apellidos)
    val presupuesto = rememberTextFieldState(
        if (perfil.presupuestoCentimos > 0) euros(perfil.presupuestoCentimos).removeSuffix(" €") else "",
    )
    var sexo by rememberSaveable { mutableStateOf(perfil.sexo) }
    var foto by rememberSaveable { mutableStateOf(perfil.foto) }
    val elegirFoto = rememberSelectorDeFoto { elegida ->
        if (elegida == null) avisar("No se ha podido leer la imagen") else foto = elegida
    }
    val importe = if (presupuesto.text.isBlank()) 0L else leerImporte(presupuesto.text.toString())

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Tarjeta(radio = 20.dp) {
            Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    Modifier.size(100.dp).clip(CircleShape).background(Colores.campo).border(1.dp, Colores.borde, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    if (!FotoPerfil(foto, Modifier.fillMaxSize())) Icono(Res.drawable.ic_perfil, null, Colores.textoSuave, 44.dp)
                }
                Row(
                    Modifier.clip(CircleShape).border(2.dp, Colores.verde, CircleShape).clickable(role = Role.Button, onClick = elegirFoto)
                        .heightIn(min = 44.dp).padding(horizontal = 20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icono(Res.drawable.ic_camara, null, Colores.verde, 16.dp)
                    Text("Cambiar imagen", Modifier.padding(start = 8.dp), color = Colores.verde, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                if (foto != null) {
                    Text(
                        "Quitar imagen", Modifier.clip(CircleShape).clickable(role = Role.Button) { foto = null }.padding(12.dp),
                        color = Colores.textoSuave, fontSize = 14.sp,
                    )
                }
            }
        }
        Tarjeta(radio = 20.dp) {
            Row(
                Modifier.clickable(role = Role.Button, onClick = abrirFamilia).padding(horizontal = 24.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Familia", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Text("Comparte las listas con otros móviles", color = Colores.textoSuave, fontSize = 14.sp)
                }
                Icono(Res.drawable.ic_siguiente, null, Colores.verde, 16.dp)
            }
        }
        Tarjeta(radio = 20.dp) {
            Column(Modifier.padding(24.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Etiqueta("Datos personales")
                Campo("Nombre público", nombre, "Tu nombre", KeyboardOptions(capitalization = KeyboardCapitalization.Words))
                Campo("Apellidos", apellidos, "Tus apellidos", KeyboardOptions(capitalization = KeyboardCapitalization.Words))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Etiqueta("Sexo")
                    SelectorSexo(sexo) { sexo = it }
                }
                Campo("Presupuesto mensual (€)", presupuesto, "0,00", KeyboardOptions(keyboardType = KeyboardType.Decimal))
                if (importe == null) Text("Escribe un importe como 300 o 250,50.", color = Colores.rojo, fontSize = 13.sp)
            }
        }
        BotonPrincipal(
            "Guardar cambios",
            {
                if (importe != null) {
                    alGuardar(Perfil(nombre.text.trim().toString(), apellidos.text.trim().toString(), importe, sexo, foto))
                }
            },
            activo = importe != null,
        )
        Text("MarketList $version", Modifier.fillMaxWidth(), color = Colores.textoSuave, fontSize = 13.sp, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun Campo(titulo: String, estado: TextFieldState, ejemplo: String, teclado: KeyboardOptions) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Etiqueta(titulo)
        CampoTexto(estado, ejemplo, Modifier.fillMaxWidth(), teclado = teclado)
    }
}

@Composable
private fun SelectorSexo(elegido: Sexo, alElegir: (Sexo) -> Unit) {
    var abierto by remember { mutableStateOf(false) }
    Box {
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Colores.campo)
                .clickable(role = Role.DropdownList) { abierto = true }.heightIn(min = 48.dp).padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(nombresDeSexo.getValue(elegido), Modifier.weight(1f))
            Icono(Res.drawable.ic_desplegar, null, tamano = 14.dp)
        }
        DropdownMenu(abierto, { abierto = false }) {
            nombresDeSexo.forEach { (valor, texto) -> DropdownMenuItem({ Text(texto) }, { alElegir(valor); abierto = false }) }
        }
    }
}
