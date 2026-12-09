package es.uam.esalud.dermascan

import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.window.ComposeViewport

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    // Firebase no se configura solo en la web: hay que iniciarlo antes de pintar la app
    inicializarFirebaseWeb()

    ComposeViewport {
        App()
    }
}
