package es.uam.esalud.dermascan

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import java.awt.Color
import java.awt.FileDialog
import java.awt.Frame
import java.awt.RenderingHints
import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import java.io.File
import javax.imageio.ImageIO
import kotlin.math.max
import kotlin.math.roundToInt

/** Escritorio: botón que abre el selector de archivos del sistema para elegir una imagen. */
@Composable
actual fun BotonesFoto(
    onFotoElegida: (String) -> Unit,
    modifier: Modifier,
) {
    var error by remember { mutableStateOf<String?>(null) }

    Column(modifier = modifier) {
        OutlinedButton(
            onClick = {
                val dialogo = FileDialog(null as Frame?, "Elige una foto de la piel", FileDialog.LOAD)
                // Filtro de extensiones: en Windows funciona con "file", en Mac/Linux con el filtro
                dialogo.file = "*.jpg;*.jpeg;*.png;*.bmp;*.gif"
                dialogo.setFilenameFilter { _, nombre ->
                    nombre.lowercase().let { n ->
                        listOf(".jpg", ".jpeg", ".png", ".bmp", ".gif").any { n.endsWith(it) }
                    }
                }
                dialogo.isVisible = true // se queda esperando hasta que el usuario elige o cancela

                val nombre = dialogo.file
                val carpeta = dialogo.directory
                if (nombre != null && carpeta != null) {
                    val bytes = try {
                        comprimirFoto(File(carpeta, nombre))
                    } catch (e: Exception) {
                        null
                    }
                    if (bytes != null) {
                        error = null
                        onFotoElegida(bytesABase64(bytes))
                    } else {
                        error = "No se pudo leer esa imagen. Usa un archivo JPG o PNG."
                    }
                }
            },
        ) {
            Text("🖼️ Elegir foto del ordenador")
        }
        error?.let {
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
    }
}

/** Lee la imagen, la reduce a LADO_MAXIMO_FOTO y la guarda como JPEG. */
private fun comprimirFoto(archivo: File): ByteArray? {
    val original = ImageIO.read(archivo) ?: return null
    val escala = minOf(1.0, LADO_MAXIMO_FOTO.toDouble() / max(original.width, original.height))
    val ancho = (original.width * escala).roundToInt().coerceAtLeast(1)
    val alto = (original.height * escala).roundToInt().coerceAtLeast(1)

    // JPEG no admite transparencia: pintamos sobre fondo blanco en una imagen RGB
    val reducida = BufferedImage(ancho, alto, BufferedImage.TYPE_INT_RGB)
    val g = reducida.createGraphics()
    g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR)
    g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY)
    g.color = Color.WHITE
    g.fillRect(0, 0, ancho, alto)
    g.drawImage(original, 0, 0, ancho, alto, null)
    g.dispose()

    val salida = ByteArrayOutputStream()
    if (!ImageIO.write(reducida, "jpg", salida)) return null
    return salida.toByteArray()
}
