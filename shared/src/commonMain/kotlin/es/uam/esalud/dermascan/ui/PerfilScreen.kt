package es.uam.esalud.dermascan.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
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
