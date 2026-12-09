package es.uam.esalud.dermascan

import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.FirebaseOptions
import dev.gitlive.firebase.initialize

/**
 * Configuración de Firebase para escritorio y web.
 *
 * En Android no hace falta: allí Firebase se configura solo con google-services.json.
 * En escritorio y web hay que darle estos datos a mano antes de usar Auth o Firestore.
 * Los valores salen de androidApp/google-services.json (proyecto dermascan-3b923).
 */
val opcionesFirebase = FirebaseOptions(
    applicationId = "1:491932291910:android:f59652eff594569a810b47",
    apiKey = "AIzaSyAAJpc1LaaYEeeRJs9eSJfctqk46HEoCyg",
    projectId = "dermascan-3b923",
    storageBucket = "dermascan-3b923.firebasestorage.app",
    gcmSenderId = "491932291910",
    authDomain = "dermascan-3b923.firebaseapp.com",
)

private var firebaseWebIniciado = false

/** Inicializa Firebase en la versión web (JS y Wasm). Se llama desde webApp/main.kt. */
fun inicializarFirebaseWeb() {
    if (firebaseWebIniciado) return
    Firebase.initialize(options = opcionesFirebase)
    firebaseWebIniciado = true
}
