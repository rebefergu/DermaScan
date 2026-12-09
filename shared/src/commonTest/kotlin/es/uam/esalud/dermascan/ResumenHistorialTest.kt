package es.uam.esalud.dermascan

import es.uam.esalud.dermascan.datos.registrosDemo
import es.uam.esalud.dermascan.logica.LONGITUD_MAXIMA_ENLACE_EMAIL
import es.uam.esalud.dermascan.logica.codificarParaUrl
import es.uam.esalud.dermascan.logica.construirEnlaceEmail
import es.uam.esalud.dermascan.logica.construirResumen
import es.uam.esalud.dermascan.logica.esEmailValido
import es.uam.esalud.dermascan.logica.prepararEmail
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ResumenHistorialTest {
    @Test
    fun codificaEspaciosTildesYSaltos() {
        assertEquals("piel%20seca", codificarParaUrl("piel seca"))
        assertEquals("cami%C3%B3n", codificarParaUrl("camión"))
        assertEquals("a%0D%0Ab", codificarParaUrl("a\r\nb"))
    }

    @Test
    fun compruebaEmails() {
        assertTrue(esEmailValido("medico@hospital.es"))
        assertTrue(esEmailValido("  medico@hospital.es "))
        assertFalse(esEmailValido("medico"))
        assertFalse(esEmailValido("medico@hospital"))
        assertFalse(esEmailValido("medico@hospital.es?subject=x"))
        assertFalse(esEmailValido("me dico@hospital.es"))
    }

    @Test
    fun enlaceEmail() {
        assertEquals(
            "mailto:a@b.es?subject=Hola&body=l%C3%ADnea1%0D%0Al%C3%ADnea2",
            construirEnlaceEmail(" a@b.es ", "Hola", "línea1\nlínea2"),
        )
    }

    @Test
    fun resumenIncluyeRegistros() {
        val texto = construirResumen(registrosDemo, "Ana")
        assertTrue(texto.contains("Usuario: Ana"))
        assertTrue(texto.contains("Total de registros: ${registrosDemo.size}"))
        assertTrue(texto.contains(registrosDemo.first().zonaCorporal))
    }

    @Test
    fun historialCortoVaEnteroEnElEmail() {
        val email = prepararEmail("a@b.es", "Asunto", registrosDemo.take(1), "Ana")
        assertEquals(0, email.registrosOmitidos)
        assertTrue(email.enlace.startsWith("mailto:a@b.es?subject=Asunto&body="))
    }

    @Test
    fun historialLargoNoPasaDelLimiteYAvisaDeLosQueFaltan() {
        val muchos = (1..30).map { registrosDemo.first().copy(id = it) }
        val email = prepararEmail("a@b.es", "Asunto", muchos, "Ana")
        assertTrue(email.enlace.length <= LONGITUD_MAXIMA_ENLACE_EMAIL)
        assertTrue(email.registrosOmitidos in 1..29)
        assertTrue(email.enlace.contains(codificarParaUrl("registros anteriores más")))
    }

    @Test
    fun resumenConOmitidosCuentaElTotal() {
        val texto = construirResumen(registrosDemo.take(1), "Ana", registrosOmitidos = 2)
        assertTrue(texto.contains("Total de registros: 3"))
        assertTrue(texto.contains("Hay 2 registros anteriores más"))
    }
}
