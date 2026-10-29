package es.uam.esalud.dermascan

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform