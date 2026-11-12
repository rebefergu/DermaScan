package es.uam.esalud.dermascan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun DetalleRegistro(
    registro: Registro,
    onVolver: () -> Unit,
) {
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
            text = "Detalle del registro",
            style = MaterialTheme.typography.headlineMedium,
        )

        Text(
            text = "Fecha",
            style = MaterialTheme.typography.titleMedium,
        )
        Text(registro.fecha)

        Text(
            text = "Zona corporal",
            style = MaterialTheme.typography.titleMedium,
        )
        Text(registro.zonaCorporal)

        Text(
            text = "Síntomas u observaciones",
            style = MaterialTheme.typography.titleMedium,
        )
        Text(registro.sintomas)

        Text(
            text = "Notas adicionales",
            style = MaterialTheme.typography.titleMedium,
        )
        Text(registro.notas.ifBlank { "Sin notas adicionales." })

        Text(
            text = "DermaScan no realiza diagnósticos ni sustituye una consulta médica.",
            style = MaterialTheme.typography.bodySmall,
        )
    }
}