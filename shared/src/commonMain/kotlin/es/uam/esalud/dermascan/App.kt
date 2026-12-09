package es.uam.esalud.dermascan

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.auth.auth
import kotlinx.coroutines.launch

private val DermaColors = lightColorScheme(
    primary = Color(0xFF2E9E7E),
    secondary = Color(0xFF5B8DEF),
    background = Color.White,
    surface = Color.White,
    primaryContainer = Color(0xFFD9F4EA),
)

enum class Pantalla(val titulo: String, val icono: String) {
    INICIO("Inicio", "🏠"),
    REGISTRAR("Registrar", "➕"),
    HISTORIAL("Historial", "📋"),
    PERFIL("Perfil", "👤"),
}

@Composable
fun App() {
    MaterialTheme(colorScheme = DermaColors) {
        val auth = remember { Firebase.auth }
        val scope = rememberCoroutineScope()
        var usuarioActual by remember { mutableStateOf(auth.currentUser?.email) }
        var actual by remember { mutableStateOf(Pantalla.INICIO) }
        var viendoCategorias by remember { mutableStateOf(false) }
        var viendoRecordatorios by remember { mutableStateOf(false) }
        var categoriaSeleccionada by remember { mutableStateOf<Categoria?>(null) }
        val registros = remember { mutableStateListOf<Registro>() }
        var siguienteId by remember { mutableStateOf(1) }
        var errorNube by remember { mutableStateOf<String?>(null) }
        var registroSeleccionado by remember { mutableStateOf<Registro?>(null) }
        var comparandoHistorial by remember { mutableStateOf(false) }
        var exportandoHistorial by remember { mutableStateOf(false) }

        var recordatorioActivo by remember { mutableStateOf(false) }
        var frecuenciaRecordatorio by remember { mutableStateOf("Mensual (30 días)") }
        var zonaRecordatorio by remember { mutableStateOf("Lunares y manchas") }

        // Al iniciar sesión (o reabrir la app con sesión guardada) se cargan los registros
        LaunchedEffect(usuarioActual) {
            registros.clear()
            if (usuarioActual == null) return@LaunchedEffect
            val uid = auth.currentUser?.uid
            if (uid == null) {
                // Modo demostración: sin nube
                registros.addAll(registrosDemo)
            } else {
                try {
                    registros.addAll(RepositorioRegistros.cargar(uid).sortedByDescending { it.id })
                    errorNube = null
                } catch (e: Exception) {
                    errorNube = "No se pudieron cargar los registros: ${e.message}"
                }
            }
            siguienteId = (registros.maxOfOrNull { it.id } ?: 0) + 1
        }

        if (usuarioActual == null) {
            PantallaBienvenida(
                onEntrarDemo = { nombreUsuario ->
                    usuarioActual = nombreUsuario
                    actual = Pantalla.INICIO
                },
            )
        } else {
            Scaffold(
                bottomBar = {
                    NavigationBar {
                        Pantalla.entries.forEach { pantalla ->
                            NavigationBarItem(
                                selected = actual == pantalla,
                                onClick = {
                                    actual = pantalla
                                    viendoCategorias = false
                                    viendoRecordatorios = false
                                    categoriaSeleccionada = null
                                    registroSeleccionado = null
                                    comparandoHistorial = false
                                    exportandoHistorial = false
                                },
                                icon = { Text(pantalla.icono) },
                                label = { Text(pantalla.titulo) },
                            )
                        }
                    }
                },
            ) { padding ->
                Box(Modifier.padding(padding).fillMaxSize()) {
                    when (actual) {
                        Pantalla.INICIO -> {
                            val categoria = categoriaSeleccionada
                            when {
                                categoria != null -> {
                                    FichaScreen(
                                        categoria = categoria,
                                        onVolver = { categoriaSeleccionada = null },
                                    )
                                }
                                viendoCategorias -> {
                                    Column(Modifier.fillMaxSize()) {
                                        TextButton(
                                            onClick = { viendoCategorias = false },
                                            modifier = Modifier.padding(start = 8.dp, top = 8.dp),
                                        ) {
                                            Text("← Volver a Inicio")
                                        }
                                        CategoriasScreen(
                                            onSeleccionar = { categoriaSeleccionada = it },
                                        )
                                    }
                                }
                                viendoRecordatorios -> {
                                    RecordatoriosScreen(
                                        activo = recordatorioActivo,
                                        frecuencia = frecuenciaRecordatorio,
                                        zonaRecordatorio = zonaRecordatorio,
                                        onCambiarActivo = { recordatorioActivo = it },
                                        onCambiarFrecuencia = { frecuenciaRecordatorio = it },
                                        onCambiarZona = { zonaRecordatorio = it },
                                        onVolver = { viendoRecordatorios = false },
                                    )
                                }
                                else -> {
                                    InicioScreen(
                                        totalRegistros = registros.size,
                                        recordatorioActivo = recordatorioActivo,
                                        frecuenciaRecordatorio = frecuenciaRecordatorio,
                                        onIrRegistrar = { actual = Pantalla.REGISTRAR },
                                        onIrCategorias = { viendoCategorias = true },
                                        onIrHistorial = { actual = Pantalla.HISTORIAL },
                                        onIrRecordatorios = { viendoRecordatorios = true },
                                    )
                                }
                            }
                        }

                        Pantalla.REGISTRAR -> {
                            PantallaRegistro(
                                siguienteId = siguienteId,
                                onGuardar = { nuevoRegistro ->
                                    registros.add(0, nuevoRegistro)
                                    siguienteId++
                                    actual = Pantalla.HISTORIAL
                                    val uid = auth.currentUser?.uid
                                    if (uid != null) {
                                        scope.launch {
                                            try {
                                                RepositorioRegistros.guardar(uid, nuevoRegistro)
                                                errorNube = null
                                            } catch (e: Exception) {
                                                errorNube = "No se pudo guardar en la nube: ${e.message}"
                                            }
                                        }
                                    }
                                },
                            )
                        }

                        Pantalla.HISTORIAL -> {
                            val seleccionado = registroSeleccionado
                            when {
                                seleccionado != null -> {
                                    DetalleRegistro(
                                        registro = seleccionado,
                                        onVolver = { registroSeleccionado = null },
                                        onVerFicha = { categoria ->
                                            registroSeleccionado = null
                                            viendoCategorias = true
                                            categoriaSeleccionada = categoria
                                            actual = Pantalla.INICIO
                                        },
                                        onEliminar = {
                                            registros.removeAll { it.id == seleccionado.id }
                                            registroSeleccionado = null
                                            val uid = auth.currentUser?.uid
                                            if (uid != null) {
                                                scope.launch {
                                                    try {
                                                        RepositorioRegistros.eliminar(uid, seleccionado.id)
                                                        errorNube = null
                                                    } catch (e: Exception) {
                                                        errorNube = "No se pudo borrar en la nube: ${e.message}"
                                                    }
                                                }
                                            }
                                        },
                                    )
                                }
                                comparandoHistorial -> {
                                    CompararRegistrosScreen(
                                        registros = registros,
                                        onVolver = { comparandoHistorial = false },
                                    )
                                }
                                exportandoHistorial -> {
                                    ExportarHistorialScreen(
                                        registros = registros,
                                        usuarioActual = usuarioActual ?: "Invitado",
                                        onVolver = { exportandoHistorial = false },
                                    )
                                }
                                else -> {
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
                                                onClick = { comparandoHistorial = true },
                                                modifier = Modifier.weight(1f),
                                            ) {
                                                Text("Comparar")
                                            }
                                            OutlinedButton(
                                                onClick = { exportandoHistorial = true },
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
                                                        .clickable {
                                                            registroSeleccionado = registro
                                                        }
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
                            }
                        }

                        Pantalla.PERFIL -> {
                            PerfilScreen(
                                usuarioActual = usuarioActual ?: "Invitado",
                                onCerrarSesion = {
                                    scope.launch {
                                        try {
                                            auth.signOut()
                                        } catch (_: Exception) {
                                            // En modo demo no hay sesión de Firebase que cerrar
                                        }
                                        usuarioActual = null
                                        actual = Pantalla.INICIO
                                        viendoCategorias = false
                                        viendoRecordatorios = false
                                        categoriaSeleccionada = null
                                        registroSeleccionado = null
                                        comparandoHistorial = false
                                        exportandoHistorial = false
                                    }
                                },
                            )
                        }
                    }

                    errorNube?.let { mensaje ->
                        Text(
                            text = mensaje,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(8.dp),
                        )
                    }
                }
            }
        }
    }
}