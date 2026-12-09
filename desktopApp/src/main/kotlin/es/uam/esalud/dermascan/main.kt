package es.uam.esalud.dermascan

import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application

fun main() {
    // Firebase no se configura solo en escritorio: hay que iniciarlo antes de abrir la app
    inicializarFirebaseEscritorio()

    application {
        Window(
            onCloseRequest = ::exitApplication,
            title = "DermaScan",
        ) {
            App()
        }
    }
}
