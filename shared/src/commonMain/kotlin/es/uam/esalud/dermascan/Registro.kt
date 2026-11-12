package es.uam.esalud.dermascan

data class Registro(
    val id: Int,
    val fecha: String,
    val zonaCorporal: String,
    val categoriaRelacionada: String,
    val sintomas: String,
    val notas: String,
    val nombreImagen: String = "",
)

val registrosDemo = listOf(
    Registro(
        id = 1,
        fecha = "10/11/2026",
        zonaCorporal = "Antebrazo izquierdo",
        categoriaRelacionada = "Eccemas y dermatitis",
        sintomas = "Zona seca, ligeramente enrojecida y con picor leve tras usar un jabón nuevo.",
        notas = "Foto tomada con luz natural junto a la ventana. Hidratada con crema sin perfume.",
        nombreImagen = "demo_antebrazo_01.jpg",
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
)