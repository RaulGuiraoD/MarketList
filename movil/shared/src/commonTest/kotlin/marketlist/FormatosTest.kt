package marketlist

import marketlist.ui.enumerar
import kotlin.test.*

class FormatosTest {
    @Test
    fun enumerarResumeSiHayMuchos() {
        assertEquals("Pan", enumerar(listOf("Pan")))
        assertEquals("Leche, Pan y Huevos", enumerar(listOf("Leche", "Pan", "Huevos")))
        assertEquals("A, B, C, D y E", enumerar(listOf("A", "B", "C", "D", "E")))
        assertEquals("A, B, C, D y 2 más", enumerar(listOf("A", "B", "C", "D", "E", "F")))
    }
}
