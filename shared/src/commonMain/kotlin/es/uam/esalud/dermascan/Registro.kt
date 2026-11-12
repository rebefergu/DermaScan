package es.uam.esalud.dermascan


// Datos de una anotación sobre la piel.
data class Registro(
    val id: Int,
    val fecha: String,
    val zonaCorporal: String,
    val sintomas: String,
    val notas: String,
)