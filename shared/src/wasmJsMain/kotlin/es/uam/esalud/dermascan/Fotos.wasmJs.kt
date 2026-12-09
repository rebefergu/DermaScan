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

/** Web: botón que abre el selector de archivos del navegador (en el móvil también deja usar la cámara). */
@Composable
actual fun BotonesFoto(
    onFotoElegida: (String) -> Unit,
    modifier: Modifier,
) {
    var error by remember { mutableStateOf<String?>(null) }

    Column(modifier = modifier) {
        OutlinedButton(
            onClick = {
                abrirSelectorFoto(LADO_MAXIMO_FOTO) { fotoBase64 ->
                    if (fotoBase64 != null) {
                        error = null
                        onFotoElegida(fotoBase64)
                    } else {
                        error = "No se pudo leer esa imagen. Usa un archivo JPG o PNG."
                    }
                }
            },
        ) {
            Text("🖼️ Elegir foto")
        }
        error?.let {
            Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }
    }
}

/**
 * Abre el selector de archivos del navegador. La foto se reduce y se pasa a JPEG con un
 * <canvas> (código JavaScript) y se devuelve en Base64 a [alTerminar] (null si falla).
 */
// En Kotlin/Wasm el código JavaScript tiene que ser el cuerpo entero de la función.
private fun abrirSelectorFoto(ladoMaximo: Int, alTerminar: (String?) -> Unit): Unit = js("""{
    var entrada = document.createElement("input");
    entrada.type = "file";
    entrada.accept = "image/*";
    entrada.onchange = function () {
        var archivo = entrada.files && entrada.files[0];
        if (!archivo) { alTerminar(null); return; }
        var lector = new FileReader();
        lector.onload = function () {
            var img = new Image();
            img.onload = function () {
                var escala = Math.min(1, ladoMaximo / Math.max(img.width, img.height));
                var lienzo = document.createElement("canvas");
                lienzo.width = Math.max(1, Math.round(img.width * escala));
                lienzo.height = Math.max(1, Math.round(img.height * escala));
                var ctx = lienzo.getContext("2d");
                ctx.fillStyle = "#ffffff";
                ctx.fillRect(0, 0, lienzo.width, lienzo.height);
                ctx.drawImage(img, 0, 0, lienzo.width, lienzo.height);
                var url = lienzo.toDataURL("image/jpeg", 0.75);
                alTerminar(url.substring(url.indexOf(",") + 1));
            };
            img.onerror = function () { alTerminar(null); };
            img.src = lector.result;
        };
        lector.onerror = function () { alTerminar(null); };
        lector.readAsDataURL(archivo);
    };
    entrada.click();
}""")
