package es.uam.esalud.dermascan

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

private val DermaColors = lightColorScheme(
    primary = Color(0xFF2E9E7E),
    secondary = Color(0xFF5B8DEF),
    background = Color.White,
    surface = Color.White,
    primaryContainer = Color(0xFFD9F4EA),
)

enum class Pantalla(val titulo: String) {
    INICIO("Inicio"),
    REGISTRAR("Registrar"),
    HISTORIAL("Historial"),
    PERFIL("Perfil"),
}

@Composable
fun App() {
    MaterialTheme(colorScheme = DermaColors) {
        var actual by remember { mutableStateOf(Pantalla.INICIO) }

        Scaffold(
            bottomBar = {
                NavigationBar {
                    Pantalla.entries.forEach { pantalla ->
                        NavigationBarItem(
                            selected = actual == pantalla,
                            onClick = { actual = pantalla },
                            icon = {},
                            label = { Text(pantalla.titulo) },
                        )
                    }
                }
            },
        ) { padding ->
            Box(
                modifier = Modifier.padding(padding).fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "Pantalla: ${actual.titulo}",
                    style = MaterialTheme.typography.headlineMedium,
                )
            }
        }
    }
}