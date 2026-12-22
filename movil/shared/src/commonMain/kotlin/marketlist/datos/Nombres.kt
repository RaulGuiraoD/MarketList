package marketlist.datos

/*
 * Comparación de nombres de productos: "Jamón de York", "jamon york" y "Jamones york" son el mismo.
 */

/** Palabras que no cambian el producto. "Con" y "sin" sí lo cambian: "leche sin lactosa". */
internal val palabrasVacias = setOf("de", "del", "la", "el", "los", "las", "al", "un", "una")

/** Dos nombres con la misma clave son el mismo producto. */
fun claveProducto(nombre: String): String {
    val palabras = palabras(nombre)
    return palabras.filterNot { it in palabrasVacias }.ifEmpty { palabras }.joinToString(" ") { raiz(it) }
}

/** Palabras en minúscula y sin tildes ni signos. */
internal fun palabras(texto: String): List<String> =
    sinTildes(texto).split(Regex("[^\\p{L}\\p{N}~]+")).filter { it.isNotEmpty() }

/** Iguala singular y plural: "tomate" y "tomates", "limón" y "limones". Las palabras cortas no se tocan. */
internal fun raiz(palabra: String): String =
    if (palabra.length <= 3 || palabra.any { it.isDigit() }) palabra else palabra.removeSuffix("s").removeSuffix("e")

/** Quita las tildes. La eñe se conserva como letra propia, ordenada justo después de la n. */
internal fun sinTildes(texto: String): String = buildString {
    texto.lowercase().forEach {
        when (it) {
            'á', 'à' -> append('a')
            'é', 'è' -> append('e')
            'í', 'ï' -> append('i')
            'ó', 'ò' -> append('o')
            'ú', 'ü' -> append('u')
            'ñ' -> append("n~")
            else -> append(it)
        }
    }
}
