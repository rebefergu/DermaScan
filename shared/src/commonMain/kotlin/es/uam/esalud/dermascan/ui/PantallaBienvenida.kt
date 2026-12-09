package es.uam.esalud.dermascan.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.auth.auth
import kotlinx.coroutines.launch

@Composable
fun PantallaBienvenida(
    onEntrarDemo: (String) -> Unit,
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var mensajeAviso by remember { mutableStateOf<String?>(null) }
    var cargando by remember { mutableStateOf(false) }

    val scope = rememberCoroutineScope()
    val auth = Firebase.auth

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Text(
            "Bienvenido/a a DermaScan",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary,
        )

        Text(
            "Tu herramienta de seguimiento visual e información educativa sobre el cuidado de la piel.",
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
            ),
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("⚠ Información y límites de uso")
                Text(
                    "Esta aplicación no emite diagnósticos médicos. Ante dudas clínicas, consulta con un profesional sanitario."
                )
            }
        }

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Correo electrónico") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Contraseña") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
        )

        if (mensajeAviso != null) {
            Text(
                mensajeAviso!!,
                color = MaterialTheme.colorScheme.error,
            )
        }

        Button(
            modifier = Modifier.fillMaxWidth(),
            enabled = !cargando,
            onClick = {
                if (email.isBlank() || password.length < 6) {
                    mensajeAviso = "Introduce un correo válido y una contraseña de al menos 6 caracteres."
                } else {
                    scope.launch {
                        cargando = true
                        mensajeAviso = null
                        try {
                            auth.createUserWithEmailAndPassword(
                                email.trim(),
                                password,
                            )
                            onEntrarDemo(email.trim())
                        } catch (e: Exception) {
                            mensajeAviso = "No se pudo crear la cuenta. Comprueba el correo o si ya existe."
                        } finally {
                            cargando = false
                        }
                    }
                }
            },
        ) {
            Text("Crear cuenta")
        }

        OutlinedButton(
            modifier = Modifier.fillMaxWidth(),
            enabled = !cargando,
            onClick = {
                if (email.isBlank() || password.isBlank()) {
                    mensajeAviso = "Introduce tu correo y contraseña."
                } else {
                    scope.launch {
                        cargando = true
                        mensajeAviso = null
                        try {
                            auth.signInWithEmailAndPassword(
                                email.trim(),
                                password,
                            )
                            onEntrarDemo(email.trim())
                        } catch (e: Exception) {
                            mensajeAviso = "No se pudo iniciar sesión. Comprueba tus datos."
                        } finally {
                            cargando = false
                        }
                    }
                }
            },
        ) {
            Text("Iniciar sesión")
        }

        if (cargando) {
            CircularProgressIndicator()
        }

        HorizontalDivider()

        TextButton(
            onClick = {
                onEntrarDemo("Usuario Invitado (Modo demostración)")
            },
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Entrar en modo demostración")
        }
    }
}
