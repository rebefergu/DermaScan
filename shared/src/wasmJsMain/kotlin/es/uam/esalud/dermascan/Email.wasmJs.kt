package es.uam.esalud.dermascan

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalUriHandler

@Composable
actual fun rememberAbrirEmail(): (String) -> Boolean {
    val uriHandler = LocalUriHandler.current
    return remember(uriHandler) {
        { enlace: String ->
            try {
                uriHandler.openUri(enlace)
                true
            } catch (t: Throwable) {
                false
            }
        }
    }
}
