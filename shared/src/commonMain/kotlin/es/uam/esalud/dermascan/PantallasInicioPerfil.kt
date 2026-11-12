package es.uam.esalud.dermascan

import androidx.compose.foundation.clickable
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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

@Composable
fun PerfilScreen(
    usuarioActual: String,
    onCerrarSesion: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            text = "Perfil y ajustes",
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
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "Sesión activa",
                    style = MaterialTheme.typography.titleMedium,
                )
                Text("Cuenta: $usuarioActual")
                Text(
                    text = "Modo local de prueba activado.",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }

        OutlinedButton(
            onClick = onCerrarSesion,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Cerrar sesión / Volver a Bienvenida")
        }

        HorizontalDivider()

        Text(
            text = "Privacidad y protección de datos",
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            text = "En este entorno de demostración solo se emplean datos y fotografías ficticias almacenadas localmente en memoria. No introduzcas datos clínicos reales ni fotografías identificables.",
            style = MaterialTheme.typography.bodyMedium,
        )

        HorizontalDivider()

        Text(
            text = "Condiciones de uso y aviso legal",
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            text = "DermaScan es un proyecto académico (UAM - Sistemas y Aplicaciones para eSalud) desarrollado por Violeta Tinoco, Rebeca Fernández e Inés Barrios. Su contenido es meramente orientativo y no constituye consejo médico.",
            style = MaterialTheme.typography.bodyMedium,
        )

        Spacer(Modifier.height(8.dp))
    }
}