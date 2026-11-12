package es.uam.esalud.dermascan

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun DetalleRegistro(
    registro: Registro,
    onVolver: () -> Unit,
    onVerFicha: (Categoria) -> Unit,
    onEliminar: () -> Unit,
) {
    val categoriaObj = categorias.find { it.nombre == registro.categoriaRelacionada }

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

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
            ),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text("Fecha: ${registro.fecha}", style = MaterialTheme.typography.titleMedium)
                Text("Zona corporal: ${registro.zonaCorporal}", style = MaterialTheme.typography.bodyLarge)
                Text(
                    text = if (registro.nombreImagen.isNotEmpty()) {
                        "Imagen adjunta: ${registro.nombreImagen}"
                    } else {
                        "Sin imagen adjunta"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
        }

        Text("Categoría relacionada", style = MaterialTheme.typography.titleMedium)
        Text(registro.categoriaRelacionada)

        if (categoriaObj != null) {
            OutlinedButton(
                onClick = { onVerFicha(categoriaObj) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Consultar ficha de ${categoriaObj.nombre}")
            }
        }

        Text("Síntomas u observaciones", style = MaterialTheme.typography.titleMedium)
        Text(registro.sintomas)

        Text("Notas adicionales", style = MaterialTheme.typography.titleMedium)
        Text(registro.notas.ifBlank { "Sin notas adicionales." })

        OutlinedButton(
            onClick = onEliminar,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Eliminar este registro", color = MaterialTheme.colorScheme.error)
        }

        Text(
            text = "Aviso sanitario: DermaScan no realiza diagnósticos ni sustituye una consulta médica. Ante síntomas urgentes, acude a urgencias.",
            style = MaterialTheme.typography.bodySmall,
        )
    }
}