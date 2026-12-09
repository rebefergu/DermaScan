package es.uam.esalud.dermascan.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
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
import androidx.compose.ui.unit.dp
import es.uam.esalud.dermascan.BotonesFoto
import es.uam.esalud.dermascan.FotoRegistro
import es.uam.esalud.dermascan.datos.Registro
import es.uam.esalud.dermascan.datos.categorias

@Composable
fun PantallaRegistro(
    siguienteId: Int,
    onGuardar: (Registro) -> Unit,
) {
    var fecha by remember { mutableStateOf("12/11/2026") }
    var zonaCorporal by remember { mutableStateOf("") }
    var categoriaSeleccionada by remember { mutableStateOf(categorias.first().nombre) }
    var sintomas by remember { mutableStateOf("") }
    var notas by remember { mutableStateOf("") }
    var fotoBase64 by remember { mutableStateOf("") }
    var errorMensaje by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "Nuevo registro",
            style = MaterialTheme.typography.headlineMedium,
        )

        Text(
            text = "Consejo para la foto: usa buena luz natural, evita el flash directo y enfoca a unos 15-20 cm.",
            style = MaterialTheme.typography.bodySmall,
        )

        OutlinedTextField(
            value = fecha,
            onValueChange = { fecha = it },
            label = { Text("Fecha (DD/MM/AAAA)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )

        OutlinedTextField(
            value = zonaCorporal,
            onValueChange = { zonaCorporal = it },
            label = { Text("Zona corporal (ej. brazo, mejilla...)") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )

        Text(
            text = "Categoría orientativa relacionada",
            style = MaterialTheme.typography.titleSmall,
        )

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            categorias.forEach { cat ->
                FilterChip(
                    selected = categoriaSeleccionada == cat.nombre,
                    onClick = { categoriaSeleccionada = cat.nombre },
                    label = { Text(cat.nombre) },
                )
            }
        }

        OutlinedTextField(
            value = sintomas,
            onValueChange = { sintomas = it },
            label = { Text("Síntomas u observaciones *") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2,
        )

        OutlinedTextField(
            value = notas,
            onValueChange = { notas = it },
            label = { Text("Notas adicionales (opcional)") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2,
        )

        Text(
            text = if (fotoBase64.isEmpty()) "Foto de la zona (opcional)" else "Foto de la zona (puedes cambiarla)",
            style = MaterialTheme.typography.titleSmall,
        )

        // Cámara/galería en Android, archivo en escritorio y web (ver Fotos.kt)
        BotonesFoto(onFotoElegida = { fotoBase64 = it })

        if (fotoBase64.isNotEmpty()) {
            FotoRegistro(
                fotoBase64 = fotoBase64,
                modifier = Modifier.fillMaxWidth().heightIn(max = 260.dp),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = { fotoBase64 = "" }) {
                    Text("Quitar foto", color = MaterialTheme.colorScheme.error)
                }
            }
        }

        if (errorMensaje != null) {
            Text(
                text = errorMensaje!!,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
            )
        }

        Spacer(Modifier.height(4.dp))

        Button(
            onClick = {
                if (zonaCorporal.isBlank() || sintomas.isBlank()) {
                    errorMensaje = "Por favor, rellena al menos la zona corporal y los síntomas."
                } else {
                    errorMensaje = null
                    onGuardar(
                        Registro(
                            id = siguienteId,
                            fecha = fecha.ifBlank { "Sin fecha" },
                            zonaCorporal = zonaCorporal.trim(),
                            categoriaRelacionada = categoriaSeleccionada,
                            sintomas = sintomas.trim(),
                            notas = notas.trim(),
                            nombreImagen = if (fotoBase64.isEmpty()) "" else "foto_registro_$siguienteId.jpg",
                            fotoBase64 = fotoBase64,
                        )
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Guardar en historial")
        }
    }
}
