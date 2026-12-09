package es.uam.esalud.dermascan

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.jetbrains.compose.resources.ExperimentalResourceApi
import org.jetbrains.compose.resources.decodeToImageBitmap
import kotlin.io.encoding.Base64

/*
 * FOTOS DE LOS REGISTROS
 *
 * Cómo se guardan: cada foto se reduce (lado máximo 1024 px) y se comprime a JPEG.
 * Ocupa unos 100-300 KB, así que cabe dentro del propio documento del registro en
 * Firestore (límite 1 MB por documento) como texto Base64 (campo fotoBase64).
 * Así no hace falta Firebase Storage, que hoy exige el plan de pago Blaze.
 *
 * Cómo se eligen: cada plataforma tiene su propia versión de BotonesFoto (expect/actual):
 *  - Android  (androidMain): hacer foto con la cámara o elegirla de la galería.
 *  - Escritorio (jvmMain):   elegir un archivo de imagen del ordenador.
 *  - Web (jsMain y wasmJsMain): elegir un archivo desde el navegador.
 */

/** Tamaño máximo (en píxeles) del lado más largo de la foto guardada. */
const val LADO_MAXIMO_FOTO = 1024

/**
 * Botones para añadir una foto. Cuando el usuario elige o hace una foto, se llama a
 * [onFotoElegida] con la foto ya comprimida en JPEG y codificada en Base64.
 */
@Composable
expect fun BotonesFoto(
    onFotoElegida: (String) -> Unit,
    modifier: Modifier = Modifier,
)

/** Convierte los bytes de un JPEG en el texto Base64 que guardamos en Firestore. */
fun bytesABase64(bytes: ByteArray): String = Base64.encode(bytes)

@OptIn(ExperimentalResourceApi::class)
private fun base64AImagen(fotoBase64: String): ImageBitmap? {
    if (fotoBase64.isBlank()) return null
    return try {
        Base64.decode(fotoBase64).decodeToImageBitmap()
    } catch (e: Exception) {
        null
    }
}

/**
 * Muestra la foto de un registro. Si no tiene foto, enseña un recuadro con [textoSinFoto].
 * Pon el tamaño con [modifier] (por ejemplo Modifier.fillMaxWidth().height(250.dp)).
 */
@Composable
fun FotoRegistro(
    fotoBase64: String,
    modifier: Modifier = Modifier,
    recortar: Boolean = false,
    textoSinFoto: String = "Sin foto",
) {
    val imagen = remember(fotoBase64) { base64AImagen(fotoBase64) }
    val forma = RoundedCornerShape(12.dp)

    if (imagen != null) {
        Image(
            bitmap = imagen,
            contentDescription = "Foto de la piel",
            contentScale = if (recortar) ContentScale.Crop else ContentScale.Fit,
            modifier = modifier.clip(forma),
        )
    } else {
        Box(
            modifier = modifier
                .clip(forma)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = textoSinFoto,
                style = MaterialTheme.typography.bodySmall,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(8.dp),
            )
        }
    }
}

/**
 * Convierte "DD/MM/AAAA" en un número AAAAMMDD para poder ordenar por fecha.
 * Si la fecha no tiene ese formato devuelve 0 (va al principio).
 */
fun claveFecha(fecha: String): Int {
    val partes = fecha.trim().split("/")
    if (partes.size != 3) return 0
    val dia = partes[0].toIntOrNull() ?: return 0
    val mes = partes[1].toIntOrNull() ?: return 0
    val anio = partes[2].toIntOrNull() ?: return 0
    return anio * 10000 + mes * 100 + dia
}

/** Normaliza el nombre de la zona para agrupar "Antebrazo izquierdo" y "antebrazo izquierdo ". */
fun claveZona(zona: String): String = zona.trim().lowercase()
