package es.uam.esalud.dermascan.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import es.uam.esalud.dermascan.FotoRegistro
import es.uam.esalud.dermascan.datos.Registro

/**
 * Pantalla "Mis registros": lista cronológica del historial con accesos a
 * comparar y exportar. Al pulsar un registro se abre su detalle.
 */
@Composable
fun HistorialScreen(
    registros: List<Registro>,
    onAbrirRegistro: (Registro) -> Unit,
    onComparar: () -> Unit,
    onExportar: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text(
            text = "Mis registros",
            style = MaterialTheme.typography.headlineMedium,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = onComparar,
                modifier = Modifier.weight(1f),
            ) {
                Text("Comparar")
            }
            OutlinedButton(
                onClick = onExportar,
                modifier = Modifier.weight(1f),
            ) {
                Text("Exportar resumen")
            }
        }

        if (registros.isEmpty()) {
            Text(
                text = "Todavía no tienes registros. Añade uno desde Registrar.",
                modifier = Modifier.padding(top = 16.dp),
            )
        } else {
            registros.forEach { registro ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onAbrirRegistro(registro) }
                        .padding(vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (registro.fotoBase64.isNotEmpty()) {
                        FotoRegistro(
                            fotoBase64 = registro.fotoBase64,
                            modifier = Modifier.size(64.dp),
                            recortar = true,
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${registro.fecha} · ${registro.zonaCorporal}",
                            style = MaterialTheme.typography.titleMedium,
                        )

                        Text(
                            text = registro.categoriaRelacionada,
                            color = MaterialTheme.colorScheme.secondary,
                            style = MaterialTheme.typography.labelMedium,
                        )

                        Text(
                            text = registro.sintomas,
                            maxLines = 2,
                            modifier = Modifier.padding(top = 4.dp),
                        )

                        Text(
                            text = "Ver detalle →",
                            color = MaterialTheme.colorScheme.primary,
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(top = 4.dp),
                        )
                    }
                }
                HorizontalDivider()
            }
        }
    }
}
