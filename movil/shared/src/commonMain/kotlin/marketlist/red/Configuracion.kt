package marketlist.red

import kotlin.random.Random
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

/** Base de datos de Firebase. No es secreta: lo que protege cada familia es su código. Ver servidor/README.md. */
const val DIRECCION_SERVIDOR = "https://marketlist-a60b4-default-rtdb.europe-west1.firebasedatabase.app"

/** Azar imprevisible en Android y en el navegador: los identificadores UUID salen del generador seguro del sistema. */
object AzarSeguro : Random() {
    @OptIn(ExperimentalUuidApi::class)
    override fun nextBits(bitCount: Int): Int =
        if (bitCount == 0) 0 else Uuid.random().toLongs { _, bajos -> bajos.toInt() } ushr (32 - bitCount)
}
