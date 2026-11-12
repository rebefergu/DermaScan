package es.uam.esalud.dermascan

import androidx.compose.foundation.layout.Arrangement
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

@Composable
fun CompararRegistrosScreen(
    registros: List<Registro>,
    onVolver: () -> Unit,
) {
    var registroA by remember { mutableStateOf(registros.getOrNull(2) ?: registros.firstOrNull()) }
    var registroB by remember { mutableStateOf(registros.firstOrNull()) }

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
            text = "Selecciona dos registros (por ejemplo, de una misma zona en fechas distintas) para observar cambios visuales.",
            style = MaterialTheme.typography.bodyMedium,
        )

        if (registros.size < 2) {
            Text("Necesitas al menos 2 registros guardados para poder compararlos.")
        } else {
            Text("1. Registro anterior (Antes):", style = MaterialTheme.typography.titleSmall)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                registros.forEach { reg ->
                    FilterChip(
                        selected = registroA?.id == reg.id,
                        onClick = { registroA = reg },
                        label = { Text("${reg.fecha} · ${reg.zonaCorporal}") },
                    )
                }
            }

            Text("2. Registro posterior (Después):", style = MaterialTheme.typography.titleSmall)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                registros.forEach { reg ->
                    FilterChip(
                        selected = registroB?.id == reg.id,
                        onClick = { registroB = reg },
                        label = { Text("${reg.fecha} · ${reg.zonaCorporal}") },
                    )
                }
            }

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
                Text("Fecha: ${registro.fecha}", style = MaterialTheme.typography.labelLarge)
                Text("Zona: ${registro.zonaCorporal}", style = MaterialTheme.typography.bodySmall)
                Text(
                    text = if (registro.nombreImagen.isNotEmpty()) "Foto: ${registro.nombreImagen}" else "Sin foto",
                    style = MaterialTheme.typography.bodySmall,
                )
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
        buildString {
            appendLine("=== RESUMEN DE SEGUIMIENTO DERMASCAN ===")
            appendLine("Usuario: $usuarioActual")
            appendLine("Total de registros: ${registros.size}")
            appendLine("Aviso: Documento informativo de seguimiento visual. No constituye diagnóstico médico.")
            appendLine("----------------------------------------")
            registros.forEach { reg ->
                appendLine("Fecha: ${reg.fecha} | Zona: ${reg.zonaCorporal}")
                appendLine("Categoría orientativa: ${reg.categoriaRelacionada}")
                appendLine("Observaciones: ${reg.sintomas}")
                if (reg.notas.isNotBlank()) appendLine("Notas: ${reg.notas}")
                if (reg.nombreImagen.isNotBlank()) appendLine("Imagen asociada: ${reg.nombreImagen}")
                appendLine("----------------------------------------")
            }
        }
    }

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

        OutlinedTextField(
            value = textoResumen,
            onValueChange = {},
            readOnly = true,
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Vista previa del informe") },
        )
    }
}