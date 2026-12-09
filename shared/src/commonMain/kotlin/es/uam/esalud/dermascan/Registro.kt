
package es.uam.esalud.dermascan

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

val registrosDemo = listOf(
    Registro(
        id = 1,
        fecha = "10/11/2026",
        zonaCorporal = "Antebrazo izquierdo",
        categoriaRelacionada = "Eccemas y dermatitis",
        sintomas = "Zona mucho menos enrojecida, sin picor y con la piel más hidratada.",
        notas = "Foto tomada con luz natural junto a la ventana tras una semana de hidratación.",
        nombreImagen = "demo_antebrazo_02.jpg",
    ),
    Registro(
        id = 2,
        fecha = "02/11/2026",
        zonaCorporal = "Espalda (zona superior)",
        categoriaRelacionada = "Lunares y lesiones pigmentadas",
        sintomas = "Lunar marrón uniforme de unos 4 mm, sin cambios ni molestias.",
        notas = "Registro de control mensual para vigilar evolución.",
        nombreImagen = "demo_lunar_espalda.jpg",
    ),
    Registro(
        id = 3,
        fecha = "25/10/2026",
        zonaCorporal = "Antebrazo izquierdo",
        categoriaRelacionada = "Eccemas y dermatitis",
        sintomas = "Zona seca, enrojecida y con picor leve tras usar un jabón nuevo.",
        notas = "Primer registro de seguimiento en esta zona.",
        nombreImagen = "demo_antebrazo_01.jpg",
    ),
)
