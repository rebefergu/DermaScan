package es.uam.esalud.dermascan.datos

import dev.gitlive.firebase.Firebase
import dev.gitlive.firebase.firestore.firestore

object RepositorioRegistros {

    private fun coleccionUsuario(uid: String) =
        Firebase.firestore
            .collection("users")
            .document(uid)
            .collection("registros")

    suspend fun guardar(uid: String, registro: Registro) {
        coleccionUsuario(uid)
            .document(registro.id.toString())
            .set(Registro.serializer(), registro)
    }

    suspend fun cargar(uid: String): List<Registro> {
        return coleccionUsuario(uid)
            .get()
            .documents
            .map { it.data(Registro.serializer()) }
    }

    suspend fun eliminar(uid: String, id: Int) {
        coleccionUsuario(uid)
            .document(id.toString())
            .delete()
    }
}
