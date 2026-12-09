package es.uam.esalud.dermascan

import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

@Composable
actual fun rememberAbrirEmail(): (String) -> Boolean {
    val contexto = LocalContext.current
    return remember(contexto) {
        { enlace: String ->
            try {
                // ACTION_SENDTO + mailto: es la forma estándar de abrir "redactar correo"
                val intent = Intent(Intent.ACTION_SENDTO, Uri.parse(enlace))
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                contexto.startActivity(intent)
                true
            } catch (t: Throwable) {
                // Por ejemplo, ActivityNotFoundException si no hay ninguna app de correo
                false
            }
        }
    }
}
