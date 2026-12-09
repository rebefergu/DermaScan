package es.uam.esalud.dermascan.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun InicioScreen(
    totalRegistros: Int,
    recordatorioActivo: Boolean,
    frecuenciaRecordatorio: String,
    onIrRegistrar: () -> Unit,
    onIrCategorias: () -> Unit,
    onIrHistorial: () -> Unit,
    onIrRecordatorios: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = "DermaScan",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
        )

        Text(
            text = "Documenta cambios visibles en tu piel y consulta información dermatológica general.",
            style = MaterialTheme.typography.bodyLarge,
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
            ),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "⚠ Aviso sanitario importante",
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    text = "DermaScan tiene fines exclusivamente educativos y de seguimiento visual. No realiza diagnósticos médicos ni sustituye la valoración de un profesional. Ante síntomas urgentes (dificultad para respirar, hinchazón de lengua/garganta o sangrado abundante), acude a urgencias.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }

        Text(
            text = "Resumen actual: tienes $totalRegistros registros guardados en el historial.",
            style = MaterialTheme.typography.titleSmall,
        )

        Button(
            onClick = onIrRegistrar,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("+ Nuevo registro")
        }

        OutlinedButton(
            onClick = onIrCategorias,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Explorar 8 categorías dermatológicas")
        }

        OutlinedButton(
            onClick = onIrHistorial,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Ver historial cronológico")
        }

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onIrRecordatorios() },
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "🔔 Recordatorios de revisión",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.secondary,
                )
                Text(
                    text = if (recordatorioActivo) {
                        "Activados · Frecuencia: $frecuenciaRecordatorio (Pulsa para configurar)"
                    } else {
                        "Desactivados · Pulsa aquí para programar avisos periódicos de revisión"
                    },
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}
