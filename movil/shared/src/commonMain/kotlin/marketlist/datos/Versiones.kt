package marketlist.datos

/** Versión publicada que se puede instalar, y dónde descargarla. */
data class Actualizacion(val version: String, val enlace: String)

/** Compara números como "1.10.0" y "1.9.2". Ignora la "v" inicial y lo que siga a un guion. */
fun esMasNueva(publicada: String, instalada: String): Boolean {
    val a = numeros(publicada) ?: return false
    val b = numeros(instalada) ?: return false
    for (i in 0 until maxOf(a.size, b.size)) {
        val diferencia = a.getOrElse(i) { 0 } - b.getOrElse(i) { 0 }
        if (diferencia != 0) return diferencia > 0
    }
    return false
}

private fun numeros(version: String): List<Int>? =
    version.trim().removePrefix("v").substringBefore('-').split('.').map { it.toIntOrNull() ?: return null }
