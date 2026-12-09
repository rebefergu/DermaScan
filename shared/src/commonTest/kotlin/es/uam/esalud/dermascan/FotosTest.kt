package es.uam.esalud.dermascan

import kotlin.io.encoding.Base64
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class FotosTest {

    @Test
    fun ordenaFechasDelMasAntiguoAlMasReciente() {
        val fechas = listOf("10/11/2026", "25/10/2026", "02/11/2026")
        assertEquals(listOf("25/10/2026", "02/11/2026", "10/11/2026"), fechas.sortedBy { claveFecha(it) })
    }

    @Test
    fun fechaMalEscritaVaAlPrincipio() {
        assertEquals(0, claveFecha("Sin fecha"))
        assertTrue(claveFecha("01/01/2020") > claveFecha("ayer"))
    }

    @Test
    fun agrupaZonasSinImportarMayusculasNiEspacios() {
        assertEquals(claveZona("Antebrazo izquierdo"), claveZona(" antebrazo IZQUIERDO "))
    }

    @Test
    fun base64IdaYVuelta() {
        val bytes = byteArrayOf(-1, -40, -1, -32, 0, 16, 74, 70, 73, 70) // cabecera típica de un JPEG
        assertContentEquals(bytes, Base64.decode(bytesABase64(bytes)))
    }
}
