package es.uam.esalud.dermascan.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import es.uam.esalud.dermascan.datos.Categoria
import es.uam.esalud.dermascan.datos.categorias

@Composable
fun CategoriasScreen(onSeleccionar: (Categoria) -> Unit) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("Explorar categorías", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(4.dp))
        Text(
            "Información general y educativa. DermaScan no diagnostica.",
            style = MaterialTheme.typography.bodyMedium,
        )
        Spacer(Modifier.height(16.dp))
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(categorias) { categoria ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onSeleccionar(categoria) },
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                    ),
                ) {
                    Column(Modifier.padding(16.dp)) {
                        Text(categoria.nombre, style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(4.dp))
                        Text(categoria.descripcion, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }
    }
}

@Composable
fun FichaScreen(categoria: Categoria, onVolver: () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
    ) {
        TextButton(onClick = onVolver) { Text("← Volver") }
        Text(categoria.nombre, style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(8.dp))
        Text(categoria.descripcion, style = MaterialTheme.typography.bodyLarge)

        Spacer(Modifier.height(20.dp))
        Text("Cuidados generales", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(4.dp))
        categoria.cuidados.forEach {
            Text("• $it", style = MaterialTheme.typography.bodyMedium)
        }

        if (categoria.guiaAbcde.isNotEmpty()) {
            Spacer(Modifier.height(20.dp))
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
                        text = "Guía visual ABCDE de autoobservación",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    categoria.guiaAbcde.forEach { punto ->
                        Text("• $punto", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        Text("⚠ Señales de alarma", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(4.dp))
        categoria.alarmas.forEach {
            Text("• $it", style = MaterialTheme.typography.bodyMedium)
        }

        Spacer(Modifier.height(24.dp))
        Text(
            "Esta información es educativa y no sustituye a una consulta médica. " +
                    "Ante síntomas urgentes, acude a un servicio de urgencias.",
            style = MaterialTheme.typography.bodySmall,
        )
    }
}
