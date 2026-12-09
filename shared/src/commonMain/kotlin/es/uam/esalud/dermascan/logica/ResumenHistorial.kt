package es.uam.esalud.dermascan.logica

import es.uam.esalud.dermascan.datos.Registro

/**
 * Lógica de exportar el historial (sin interfaz, así se puede probar con tests).
 * La usa ExportarHistorialScreen en PantallasHistorialAvanzado.kt.
 */

/**
 * Construye el texto del resumen que se copia o se manda por email al médico.
 * Si [registrosOmitidos] es mayor que 0, añade al final una nota diciendo que
 * hay más registros que no aparecen (se usa cuando el email no da para todos).
 */
fun construirResumen(
    registros: List<Registro>,
    usuario: String,
    registrosOmitidos: Int = 0,
): String = buildString {
    appendLine("=== RESUMEN DE SEGUIMIENTO DERMASCAN ===")
    appendLine("Usuario: $usuario")
    appendLine("Total de registros: ${registros.size + registrosOmitidos}")
    appendLine("Aviso: Documento informativo de seguimiento visual. No constituye diagnóstico médico.")
    appendLine("----------------------------------------")
    registros.forEach { reg ->
        appendLine("Fecha: ${reg.fecha} | Zona: ${reg.zonaCorporal}")
        appendLine("Categoría orientativa: ${reg.categoriaRelacionada}")
        appendLine("Observaciones: ${reg.sintomas}")
        if (reg.notas.isNotBlank()) appendLine("Notas: ${reg.notas}")
        if (reg.fotoBase64.isNotEmpty()) appendLine("Foto: sí (se puede ver en la app DermaScan)")
        appendLine("----------------------------------------")
    }
    if (registrosOmitidos > 0) {
        appendLine("(Hay $registrosOmitidos registros anteriores más. Resumen completo pegado a continuación:)")
    }
}

/**
 * Comprobación sencilla de que parece un email (algo@algo.algo), sin espacios
 * ni caracteres que romperían el enlace mailto: (? & # % , ;).
 */
fun esEmailValido(email: String): Boolean =
    Regex("^[^@\\s?&#%,;]+@[^@\\s?&#%,;]+\\.[^@\\s?&#%,;]+$").matches(email.trim())

/**
 * Longitud máxima del enlace mailto: que usamos. Algunos programas de correo
 * (sobre todo en Windows) cortan o rechazan enlaces de más de ~2000 caracteres,
 * así que nos quedamos un poco por debajo para ir sobre seguro.
 */
const val LONGITUD_MAXIMA_ENLACE_EMAIL = 1800

/**
 * Resultado de preparar el email.
 * - enlace: el mailto: que hay que abrir.
 * - registrosOmitidos: cuántos registros no han cabido en el cuerpo del email
 *   (0 = va el resumen entero). Si es mayor que 0, el usuario tiene que pegar
 *   el resumen completo, que la pantalla copia antes al portapapeles.
 */
data class EmailPreparado(val enlace: String, val registrosOmitidos: Int)

/**
 * Prepara el enlace mailto: con destinatario, asunto y cuerpo, por ejemplo
 * mailto:medico@hospital.es?subject=...&body=...
 * Al abrirlo, el sistema abre la app de correo con todo ya escrito.
 *
 * Si el historial no cabe entero en el enlace, mete los registros más recientes
 * que quepan (la lista viene ordenada del más nuevo al más antiguo) y una nota
 * diciendo cuántos faltan.
 */
fun prepararEmail(
    destinatario: String,
    asunto: String,
    registros: List<Registro>,
    usuario: String,
): EmailPreparado {
    for (cuantos in registros.size downTo 0) {
        val omitidos = registros.size - cuantos
        val cuerpo = construirResumen(registros.take(cuantos), usuario, omitidos)
        val enlace = construirEnlaceEmail(destinatario, asunto, cuerpo)
        if (enlace.length <= LONGITUD_MAXIMA_ENLACE_EMAIL) {
            return EmailPreparado(enlace, omitidos)
        }
    }
    // Ni siquiera cabe la cabecera (no debería pasar): mandamos solo un saludo.
    val cuerpoMinimo = "Resumen de DermaScan: pega aquí el texto copiado desde la app."
    return EmailPreparado(construirEnlaceEmail(destinatario, asunto, cuerpoMinimo), registros.size)
}

/** Construye el enlace mailto: tal cual, sin comprobar la longitud. */
fun construirEnlaceEmail(destinatario: String, asunto: String, cuerpo: String): String =
    "mailto:${destinatario.trim()}" +
        "?subject=${codificarParaUrl(asunto)}" +
        "&body=${codificarParaUrl(cuerpo.replace("\r\n", "\n").replace("\n", "\r\n"))}"

/**
 * Codifica un texto para meterlo en un enlace (espacio → %20, "ó" → %C3%B3...).
 * Se hace a mano porque en código común no existe URLEncoder de Java.
 * No usamos "+" para los espacios porque en mailto: se vería el "+" en el correo.
 */
fun codificarParaUrl(texto: String): String = buildString {
    val hex = "0123456789ABCDEF"
    for (byte in texto.encodeToByteArray()) {
        val c = byte.toInt() and 0xFF
        val esSeguro = c in 'A'.code..'Z'.code || c in 'a'.code..'z'.code ||
            c in '0'.code..'9'.code || c == '-'.code || c == '_'.code ||
            c == '.'.code || c == '~'.code
        if (esSeguro) {
            append(c.toChar())
        } else {
            append('%')
            append(hex[c shr 4])
            append(hex[c and 0x0F])
        }
    }
}
