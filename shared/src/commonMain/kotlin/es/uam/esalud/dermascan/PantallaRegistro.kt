package es.uam.esalud.dermascan

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PantallaRegistro(
    onGuardar: (String, String, String, String) -> Unit,
) {
    var fecha by remember { mutableStateOf("") }
    var zona by remember { mutableStateOf("") }
    var sintomas by remember { mutableStateOf("") }
    var notas by remember { mutableStateOf("") }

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

        Text("Anota los cambios que observas en tu piel.")

        OutlinedTextField(
            value = fecha,
            onValueChange = { fecha = it },
            label = { Text("Fecha") },
            placeholder = { Text("Ejemplo: 12/11/2026") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
            value = zona,
            onValueChange = { zona = it },
            label = { Text("Zona corporal") },
            placeholder = { Text("Ejemplo: brazo izquierdo") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        OutlinedTextField(
            value = sintomas,
            onValueChange = { sintomas = it },
            label = { Text("Síntomas u observaciones") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2,
        )

        OutlinedTextField(
            value = notas,
            onValueChange = { notas = it },
            label = { Text("Notas adicionales (opcional)") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3,
        )

        Button(
            onClick = {
                onGuardar(
                    fecha.trim(),
                    zona.trim(),
                    sintomas.trim(),
                    notas.trim(),
                )
                fecha = ""
                zona = ""
                sintomas = ""
                notas = ""
            },
            enabled = fecha.isNotBlank()
                    && zona.isNotBlank()
                    && sintomas.isNotBlank(),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Guardar registro")
        }

        Text(
            text = "DermaScan no realiza diagnósticos ni sustituye una consulta médica.",
            style = MaterialTheme.typography.bodySmall,
        )
    }
}