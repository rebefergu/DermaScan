package es.uam.esalud.dermascan

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import java.awt.Desktop
import java.net.URI

@Composable
actual fun rememberAbrirEmail(): (String) -> Boolean =
    remember { { enlace: String -> abrirEmailEscritorio(enlace) } }

/**
 * Pide al sistema operativo que abra el programa de correo por defecto.
 *
 * Se lanza como un proceso aparte (rundll32 en Windows, open en Mac, xdg-open en Linux)
 * en vez de hacerlo dentro de la app: así, si el programa de correo falla o no hay
 * ninguno configurado, DermaScan no se cierra.
 */
internal fun abrirEmailEscritorio(enlace: String): Boolean {
    val sistema = System.getProperty("os.name").orEmpty().lowercase()
    return try {
        when {
            sistema.contains("win") ->
                ProcessBuilder("rundll32", "url.dll,FileProtocolHandler", enlace).start()
            sistema.contains("mac") ->
                ProcessBuilder("open", enlace).start()
            sistema.contains("nux") || sistema.contains("nix") ->
                ProcessBuilder("xdg-open", enlace).start()
            Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.MAIL) ->
                Desktop.getDesktop().mail(URI(enlace))
            else -> return false
        }
        true
    } catch (t: Throwable) {
        println("DermaScan: no se pudo abrir el correo: $t")
        false
    }
}
