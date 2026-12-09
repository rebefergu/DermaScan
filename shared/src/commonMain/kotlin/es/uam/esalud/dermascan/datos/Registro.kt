package es.uam.esalud.dermascan.datos

import kotlinx.serialization.Serializable

@Serializable
data class Registro(
    val id: Int,
    val fecha: String,
    val zonaCorporal: String,
    val categoriaRelacionada: String,
    val sintomas: String,
    val notas: String,
    val nombreImagen: String = "",
    // Foto comprimida en JPEG y codificada en Base64 (ver Fotos.kt). Vacía = sin foto.
    val fotoBase64: String = "",
)
