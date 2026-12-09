package es.uam.esalud.dermascan

import android.app.Application
import com.google.firebase.FirebasePlatform
import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.initialize
import java.io.File
import java.util.Properties

private var firebaseEscritorioIniciado = false

/**
 * Inicializa Firebase en la versión de escritorio. Se llama desde desktopApp/main.kt
 * antes de abrir la ventana.
 *
 * En escritorio Firebase usa "firebase-java-sdk", que necesita saber dónde guardar
 * la sesión iniciada. La guardamos en un fichero dentro de la carpeta del usuario
 * (~/.dermascan/sesion.properties) para que no haya que volver a entrar cada vez.
 */
fun inicializarFirebaseEscritorio() {
    if (firebaseEscritorioIniciado) return

    val carpeta = File(System.getProperty("user.home"), ".dermascan").apply { mkdirs() }
    val ficheroSesion = File(carpeta, "sesion.properties")
    val datos = Properties().apply {
        if (ficheroSesion.exists()) ficheroSesion.inputStream().use { load(it) }
    }

    FirebasePlatform.initializeFirebasePlatform(object : FirebasePlatform() {
        private fun guardar() = ficheroSesion.outputStream().use { datos.store(it, "DermaScan") }

        @Synchronized
        override fun store(key: String, value: String) {
            datos.setProperty(key, value)
            guardar()
        }

        @Synchronized
        override fun retrieve(key: String): String? = datos.getProperty(key)

        @Synchronized
        override fun clear(key: String) {
            datos.remove(key)
            guardar()
        }

        override fun log(msg: String) = println(msg)

        override fun getDatabasePath(name: String): File = File(carpeta, name)

        override fun getFilesDir(): File = File(carpeta, "firebase-files").apply { mkdirs() }
    })

    Firebase.initialize(Application(), opcionesFirebase)
    firebaseEscritorioIniciado = true
}
