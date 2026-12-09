package es.uam.esalud.dermascan.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import es.uam.esalud.dermascan.datos.Registro
import es.uam.esalud.dermascan.logica.construirResumen
import es.uam.esalud.dermascan.logica.esEmailValido
import es.uam.esalud.dermascan.logica.prepararEmail
import es.uam.esalud.dermascan.rememberAbrirEmail

@Composable
fun ExportarHistorialScreen(
    registros: List<Registro>,
    usuarioActual: String,
    onVolver: () -> Unit,
) {
    val clipboardManager = LocalClipboardManager.current
    var copiado by remember { mutableStateOf(false) }

    val textoResumen = remember(registros, usuarioActual) {
        construirResumen(registros, usuarioActual)
    }

    val abrirEmail = rememberAbrirEmail()
    var emailMedico by remember { mutableStateOf("") }
    var avisoEmail by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        TextButton(onClick = onVolver) {
            Text("← Volver al historial")
        }

        Text(
            text = "Exportar resumen para consulta",
            style = MaterialTheme.typography.headlineMedium,
        )

        Text(
            text = "Este resumen reúne tus registros ordenados por fecha para que puedas copiarlo o mostrarlo en una consulta sanitaria.",
            style = MaterialTheme.typography.bodyMedium,
        )

        Button(
            onClick = {
                clipboardManager.setText(AnnotatedString(textoResumen))
                copiado = true
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(if (copiado) "✓ Resumen copiado al portapapeles" else "Copiar resumen al portapapeles")
        }

        HorizontalDivider()

        Text(
            text = "Enviar a tu médico",
            style = MaterialTheme.typography.titleMedium,
        )

        Text(
            text = "Se abrirá tu app de correo con el resumen ya escrito. Revísalo y pulsa Enviar.",
            style = MaterialTheme.typography.bodySmall,
        )

        OutlinedTextField(
            value = emailMedico,
            onValueChange = {
                emailMedico = it
                avisoEmail = null
            },
            label = { Text("Email del médico o centro de salud") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        Button(
            onClick = {
                if (!esEmailValido(emailMedico)) {
                    avisoEmail = "Escribe un email válido, por ejemplo medico@hospital.es"
                } else {
                    val email = prepararEmail(
                        destinatario = emailMedico,
                        asunto = "Resumen de seguimiento DermaScan",
                        registros = registros,
                        usuario = usuarioActual,
                    )
                    // Copiamos siempre el resumen completo: así, si el correo no se abre
                    // o el historial no cabe entero en el email, se puede pegar a mano.
                    clipboardManager.setText(AnnotatedString(textoResumen))
                    copiado = true
                    avisoEmail = if (!abrirEmail(email.enlace)) {
                        "No se ha podido abrir ninguna app de correo. El resumen está copiado: pégalo en un email a ${'$'}emailMedico."
                    } else if (email.registrosOmitidos == 0) {
                        "Se ha abierto tu app de correo con el resumen. Revísalo y pulsa Enviar."
                    } else {
                        "Se ha abierto tu app de correo con tus registros más recientes. Tu historial es largo y no cabe entero: pega el resumen completo al final del mensaje (ya está copiado) y pulsa Enviar."
                    }
                }
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("✉ Enviar por email")
        }

        avisoEmail?.let { aviso ->
            Text(aviso, style = MaterialTheme.typography.bodySmall)
        }

        HorizontalDivider()

        OutlinedTextField(
            value = textoResumen,
            onValueChange = {},
            readOnly = true,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Vista previa del informe") },
        )
    }
}
