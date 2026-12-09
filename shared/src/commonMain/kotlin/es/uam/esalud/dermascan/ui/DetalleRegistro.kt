package es.uam.esalud.dermascan.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import es.uam.esalud.dermascan.FotoRegistro
import es.uam.esalud.dermascan.datos.Categoria
import es.uam.esalud.dermascan.datos.Registro
import es.uam.esalud.dermascan.datos.categorias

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
            }
        }

        Text("Foto", style = MaterialTheme.typography.titleMedium)
        if (registro.fotoBase64.isNotEmpty()) {
            FotoRegistro(
                fotoBase64 = registro.fotoBase64,
                modifier = Modifier.fillMaxWidth().heightIn(max = 400.dp),
            )
        } else {
            FotoRegistro(
                fotoBase64 = "",
                modifier = Modifier.fillMaxWidth().height(80.dp),
                textoSinFoto = if (registro.nombreImagen.isNotEmpty()) {
                    "Foto de ejemplo (${registro.nombreImagen}), sin imagen real"
                } else {
                    "Este registro no tiene foto"
                },
            )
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
