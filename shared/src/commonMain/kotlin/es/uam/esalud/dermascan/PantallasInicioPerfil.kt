package es.uam.esalud.dermascan



import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun InicioScreen(
    totalRegistros: Int,
    onIrRegistrar: () -> Unit,
    onIrCategorias: () -> Unit,
    onIrHistorial: () -> Unit,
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
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "Recordatorios de revisión (Próximamente en V2.0)",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.secondary,
                )
                Text(
                    text = "En la próxima versión podrás programar avisos periódicos para revisar tus zonas registradas.",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

@Composable
fun PerfilScreen() {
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
                    text = "Cuenta de demostración (Versión 1.0)",
                    style = MaterialTheme.typography.titleMedium,
                )
                Text("Usuario: Invitado / Modo local de prueba")
                Text(
                    text = "Nota: El inicio de sesión y almacenamiento privado en la nube con Firebase se incorporarán en la V2.0.",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }

        HorizontalDivider()

        Text(
            text = "Privacidad y protección de datos",
            style = MaterialTheme.typography.titleMedium,
        )
        Text(
            text = "En esta versión de prototipo (V1.0) solo se emplean datos y fotografías ficticias almacenadas localmente en memoria. No introduzcas datos clínicos reales ni fotografías identificables.",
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