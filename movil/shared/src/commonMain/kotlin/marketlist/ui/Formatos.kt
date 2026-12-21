package marketlist.ui

import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.atStartOfDayIn
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.number
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.Instant
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

private val meses = listOf("ene", "feb", "mar", "abr", "may", "jun", "jul", "ago", "sep", "oct", "nov", "dic")

fun ahora(): Long = Clock.System.now().toEpochMilliseconds()

@OptIn(ExperimentalUuidApi::class)
fun nuevoId(): String = Uuid.random().toString()

/** 1250 -> "12,50 €" */
fun euros(centimos: Long): String = "${centimos / 100},${(centimos % 100).toString().padStart(2, '0')} €"

/** "16 dic, 10:44" en la hora del dispositivo. */
fun fechaYHora(momento: Long, zona: TimeZone = TimeZone.currentSystemDefault()): String {
    val f = Instant.fromEpochMilliseconds(momento).toLocalDateTime(zona)
    val minutos = f.minute.toString().padStart(2, '0')
    return "${f.day} ${meses[f.month.number - 1]}, ${f.hour.toString().padStart(2, '0')}:$minutos"
}

/** Inicio del mes actual e inicio del siguiente. */
fun mesActual(momento: Long, zona: TimeZone = TimeZone.currentSystemDefault()): Pair<Long, Long> {
    val hoy = Instant.fromEpochMilliseconds(momento).toLocalDateTime(zona)
    val primero = LocalDate(hoy.year, hoy.month, 1)
    val siguiente = primero.plus(1, DateTimeUnit.MONTH)
    return primero.atStartOfDayIn(zona).toEpochMilliseconds() to siguiente.atStartOfDayIn(zona).toEpochMilliseconds()
}

private val mesesLargos = listOf(
    "Enero", "Febrero", "Marzo", "Abril", "Mayo", "Junio",
    "Julio", "Agosto", "Septiembre", "Octubre", "Noviembre", "Diciembre",
)

/** "16 dic 2026" */
fun fecha(momento: Long, zona: TimeZone = TimeZone.currentSystemDefault()): String {
    val f = Instant.fromEpochMilliseconds(momento).toLocalDateTime(zona)
    return "${f.day} ${meses[f.month.number - 1]} ${f.year}"
}

/** Meses numerados de forma seguida, para poder ordenarlos y agruparlos. */
fun numeroDeMes(momento: Long, zona: TimeZone = TimeZone.currentSystemDefault()): Int {
    val f = Instant.fromEpochMilliseconds(momento).toLocalDateTime(zona)
    return f.year * 12 + f.month.number - 1
}

fun nombreDeMes(numero: Int): String = mesesLargos[numero % 12]
fun mesYAno(numero: Int): String = "${nombreDeMes(numero)} ${numero / 12}"

/** "Leche, Pan y Huevos". Si hay muchos, "Leche, Pan, Huevos y 4 más". */
fun enumerar(nombres: List<String>, maximo: Int = 5): String {
    val partes = if (nombres.size <= maximo) nombres else nombres.take(maximo - 1) + "${nombres.size - maximo + 1} más"
    return if (partes.size < 2) partes.joinToString() else "${partes.dropLast(1).joinToString()} y ${partes.last()}"
}

fun veces(cantidad: Int, singular: String, plural: String): String = "$cantidad ${if (cantidad == 1) singular else plural}"
