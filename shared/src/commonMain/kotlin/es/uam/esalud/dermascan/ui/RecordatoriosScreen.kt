package es.uam.esalud.dermascan.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun RecordatoriosScreen(
    activo: Boolean,
    frecuencia: String,
    zonaRecordatorio: String,
    onCambiarActivo: (Boolean) -> Unit,
    onCambiarFrecuencia: (String) -> Unit,
    onCambiarZona: (String) -> Unit,
    onVolver: () -> Unit,
) {
    val opcionesFrecuencia = listOf("Cada 7 días", "Cada 15 días", "Mensual (30 días)")
    val opcionesZona = listOf("Lunares y manchas", "Antebrazo izquierdo", "Todas las zonas registradas")
    var guardadoAviso by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        TextButton(onClick = onVolver) {
            Text("← Volver a Inicio")
        }

        Text(
            text = "Recordatorios de revisión",
            style = MaterialTheme.typography.headlineMedium,
        )

        Text(
            text = "Programa avisos periódicos para fotografiar y revisar tus zonas con las mismas condiciones de luz.",
            style = MaterialTheme.typography.bodyMedium,
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
            ),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (activo) "Recordatorios activados" else "Recordatorios desactivados",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(
                        text = "Recibir aviso visual de seguimiento",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                Switch(
                    checked = activo,
                    onCheckedChange = {
                        onCambiarActivo(it)
                        guardadoAviso = true
                    },
                )
            }
        }

        Text("Frecuencia de revisión", style = MaterialTheme.typography.titleMedium)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            opcionesFrecuencia.forEach { opcion ->
                FilterChip(
                    selected = frecuencia == opcion,
                    onClick = {
                        onCambiarFrecuencia(opcion)
                        guardadoAviso = true
                    },
                    label = { Text(opcion) },
                )
            }
        }

        Text("Zona o seguimiento prioritario", style = MaterialTheme.typography.titleMedium)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            opcionesZona.forEach { zona ->
                FilterChip(
                    selected = zonaRecordatorio == zona,
                    onClick = {
                        onCambiarZona(zona)
                        guardadoAviso = true
                    },
                    label = { Text(zona) },
                )
            }
        }

        if (guardadoAviso) {
            Text(
                text = "✓ Preferencias de recordatorio actualizadas.",
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}
