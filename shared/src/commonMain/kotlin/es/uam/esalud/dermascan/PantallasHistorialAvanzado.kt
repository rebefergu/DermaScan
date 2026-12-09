package es.uam.esalud.dermascan

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp

@Composable
fun CompararRegistrosScreen(
    registros: List<Registro>,
    onVolver: () -> Unit,
) {
    // Zonas distintas (sin importar mayúsculas), primero las que tienen más registros
    val zonas = registros
        .groupBy { claveZona(it.zonaCorporal) }
        .values
        .sortedByDescending { it.size }
        .map { it.first().zonaCorporal.trim() }

    var zonaElegida by remember { mutableStateOf<String?>(null) }
    // Si aún no se ha tocado ninguna, se usa la zona con más registros
    val zona = zonaElegida ?: zonas.firstOrNull()

    // Registros de la zona elegida, del más antiguo al más reciente
    val deLaZona = registros
        .filter { zona != null && claveZona(it.zonaCorporal) == claveZona(zona) }
        .sortedBy { claveFecha(it.fecha) }

    // Al cambiar de zona se proponen el primero (antes) y el último (después)
    var registroA by remember(zona) { mutableStateOf(deLaZona.firstOrNull()) }
    var registroB by remember(zona) { mutableStateOf(deLaZona.lastOrNull()) }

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
            text = "Comparar evolución",
            style = MaterialTheme.typography.headlineMedium,
        )

        Text(
            text = "Elige una zona del cuerpo y compara sus fotos en fechas distintas para ver cómo cambia.",
            style = MaterialTheme.typography.bodyMedium,
        )

        if (registros.isEmpty()) {
            Text("Todavía no tienes registros para comparar.")
        } else {
            Text("1. Zona corporal:", style = MaterialTheme.typography.titleSmall)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                zonas.forEach { opcion ->
                    val cantidad = registros.count { claveZona(it.zonaCorporal) == claveZona(opcion) }
                    FilterChip(
                        selected = zona?.let { claveZona(it) } == claveZona(opcion),
                        onClick = { zonaElegida = opcion },
                        label = { Text("$opcion ($cantidad)") },
                    )
                }
            }

            // Línea de tiempo con todas las fotos de la zona
            Text("Evolución de la zona (de más antigua a más reciente):", style = MaterialTheme.typography.titleSmall)
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                deLaZona.forEach { reg ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        FotoRegistro(
                            fotoBase64 = reg.fotoBase64,
                            modifier = Modifier.size(90.dp),
                            recortar = true,
                        )
                        Text(reg.fecha, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            if (deLaZona.size < 2) {
                Text(
                    "Solo hay un registro de esta zona. Añade otro más adelante para poder comparar.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            } else {
                Text("2. Registro anterior (Antes):", style = MaterialTheme.typography.titleSmall)
                SelectorFechas(deLaZona, registroA) { registroA = it }

                Text("3. Registro posterior (Después):", style = MaterialTheme.typography.titleSmall)
                SelectorFechas(deLaZona, registroB) { registroB = it }

                Spacer(Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    TarjetaComparacion(
                        titulo = "Antes",
                        registro = registroA,
                        modifier = Modifier.weight(1f),
                    )
                    TarjetaComparacion(
                        titulo = "Después",
                        registro = registroB,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        Text(
            text = "Aviso sanitario: la comparación es solo orientativa. Si notas cambios de tamaño, forma o color, consulta con un profesional.",
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
private fun SelectorFechas(
    registros: List<Registro>,
    seleccionado: Registro?,
    onSeleccionar: (Registro) -> Unit,
) {
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        registros.forEach { reg ->
            FilterChip(
                selected = seleccionado?.id == reg.id,
                onClick = { onSeleccionar(reg) },
                label = { Text(if (reg.fotoBase64.isNotEmpty()) "📷 ${reg.fecha}" else reg.fecha) },
            )
        }
    }
}

@Composable
private fun TarjetaComparacion(
    titulo: String,
    registro: Registro?,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
        ),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(titulo, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            if (registro != null) {
                FotoRegistro(
                    fotoBase64 = registro.fotoBase64,
                    modifier = Modifier.fillMaxWidth().aspectRatio(1f),
                    textoSinFoto = "Sin foto",
                )
                Text("Fecha: ${registro.fecha}", style = MaterialTheme.typography.labelLarge)
                Text("Zona: ${registro.zonaCorporal}", style = MaterialTheme.typography.bodySmall)
                Text("Síntomas: ${registro.sintomas}", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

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