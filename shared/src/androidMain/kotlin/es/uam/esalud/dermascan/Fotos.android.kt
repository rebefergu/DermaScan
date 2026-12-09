package es.uam.esalud.dermascan

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import kotlin.math.max

/**
 * Android: botón para hacer la foto con la cámara y botón para elegirla de la galería.
 * La cámara guarda la foto en un archivo temporal (compartido con FileProvider, declarado
 * en androidApp/src/main/AndroidManifest.xml) y después la comprimimos.
 */
@Composable
actual fun BotonesFoto(
    onFotoElegida: (String) -> Unit,
    modifier: Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var error by remember { mutableStateOf<String?>(null) }
    var procesando by remember { mutableStateOf(false) }
    // Guardamos la ruta de la foto de la cámara como texto para no perderla si Android
    // recrea la pantalla mientras está abierta la app de la cámara.
    var uriCamara by rememberSaveable { mutableStateOf<String?>(null) }

    fun procesar(uri: Uri) {
        procesando = true
        scope.launch {
            val bytes = withContext(Dispatchers.IO) {
                try {
                    comprimirFoto(context, uri)
                } catch (e: Exception) {
                    null
                }
            }
            procesando = false
            if (bytes != null) {
                error = null
                onFotoElegida(bytesABase64(bytes))
            } else {
                error = "No se pudo leer la foto. Prueba con otra."
            }
        }
    }

    val lanzadorCamara = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { hecha ->
        val uri = uriCamara?.let(Uri::parse)
        if (hecha && uri != null) procesar(uri)
    }

    val lanzadorGaleria = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) procesar(uri)
    }

    Column(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = {
                    try {
                        val uri = crearArchivoCamara(context)
                        uriCamara = uri.toString()
                        lanzadorCamara.launch(uri)
                    } catch (e: Exception) {
                        error = "No se pudo abrir la cámara: ${e.message}"
                    }
                },
                enabled = !procesando,
                modifier = Modifier.weight(1f),
            ) {
                Text("📷 Hacer foto")
            }
            OutlinedButton(
                onClick = {
                    lanzadorGaleria.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                enabled = !procesando,
                modifier = Modifier.weight(1f),
            ) {
                Text("🖼️ Galería")
            }
        }
        if (procesando) {
            Text("Preparando la foto...", style = MaterialTheme.typography.bodySmall)
        }
        error?.let {
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
    }
}

/** Crea (o reutiliza) el archivo temporal donde la app de la cámara guardará la foto. */
private fun crearArchivoCamara(context: Context): Uri {
    val carpeta = File(context.cacheDir, "fotos").apply { mkdirs() }
    val archivo = File(carpeta, "foto_camara.jpg")
    return FileProvider.getUriForFile(context, "${context.packageName}.fotos", archivo)
}

/** Lee la foto, la gira si hace falta, la reduce a LADO_MAXIMO_FOTO y la pasa a JPEG. */
private fun comprimirFoto(context: Context, uri: Uri): ByteArray? {
    val resolver = context.contentResolver

    // 1. Mirar el tamaño sin cargar la foto entera (las de la cámara son enormes)
    val tamanio = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, tamanio) }
    if (tamanio.outWidth <= 0 || tamanio.outHeight <= 0) return null

    var muestreo = 1
    while (max(tamanio.outWidth, tamanio.outHeight) / (muestreo * 2) >= LADO_MAXIMO_FOTO) {
        muestreo *= 2
    }

    // 2. Cargarla ya reducida
    val opciones = BitmapFactory.Options().apply { inSampleSize = muestreo }
    val original = resolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, opciones)
    } ?: return null

    // 3. Girarla según la orientación con la que se hizo (dato EXIF)
    val giro = try {
        resolver.openInputStream(uri)?.use {
            when (ExifInterface(it).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL,
            )) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
        } ?: 0f
    } catch (e: Exception) {
        0f
    }

    // 4. Ajustar al tamaño máximo y comprimir
    val escala = minOf(1f, LADO_MAXIMO_FOTO.toFloat() / max(original.width, original.height))
    val matriz = Matrix().apply {
        postScale(escala, escala)
        postRotate(giro)
    }
    val finalBitmap = Bitmap.createBitmap(original, 0, 0, original.width, original.height, matriz, true)

    val salida = ByteArrayOutputStream()
    finalBitmap.compress(Bitmap.CompressFormat.JPEG, 75, salida)
    return salida.toByteArray()
}
