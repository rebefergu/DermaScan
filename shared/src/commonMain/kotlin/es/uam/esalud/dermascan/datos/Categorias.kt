package es.uam.esalud.dermascan.datos

data class Categoria(
    val nombre: String,
    val descripcion: String,
    val cuidados: List<String>,
    val alarmas: List<String>,
    val guiaAbcde: List<String> = emptyList(),
)

val categorias = listOf(
    Categoria(
        nombre = "Acné y lesiones inflamatorias",
        descripcion = "Granos, puntos negros y lesiones inflamadas, frecuentes en cara, espalda y pecho.",
        cuidados = listOf(
            "Lavar la piel con suavidad, con productos suaves.",
            "No reventar ni manipular los granos.",
            "Usar cosméticos no comedogénicos y protector solar.",
        ),
        alarmas = listOf(
            "Lesiones muy dolorosas, profundas o con quistes.",
            "Empeoramiento a pesar de los cuidados generales.",
            "Enrojecimiento que se extiende, con fiebre.",
        ),
    ),
    Categoria(
        nombre = "Heridas y lesiones traumáticas",
        descripcion = "Cortes, rozaduras, quemaduras leves y golpes que afectan a la superficie de la piel.",
        cuidados = listOf(
            "Limpiar con agua y jabón suave.",
            "Cubrir con un apósito limpio.",
            "Lavarse las manos antes de tocar la herida.",
        ),
        alarmas = listOf(
            "Sangrado que no para tras presionar unos minutos.",
            "Herida profunda, sucia o por mordedura.",
            "Pus, calor, enrojecimiento creciente o fiebre.",
        ),
    ),
    Categoria(
        nombre = "Lunares y lesiones pigmentadas",
        descripcion = "Manchas o bultos con color. Conviene vigilar si cambian con el tiempo.",
        cuidados = listOf(
            "Fotografiarlos con la misma luz y anotar la fecha.",
            "Protegerlos del sol.",
            "Revisarlos de forma periódica.",
        ),
        alarmas = listOf(
            "Cambios de tamaño, forma o color.",
            "Sangrado, costra o picor persistente sin causa.",
            "Un lunar que se ve distinto a todos los demás.",
        ),
        guiaAbcde = listOf(
            "A - Asimetría: una mitad del lunar o mancha no es igual a la otra.",
            "B - Bordes: bordes irregulares, desiguales, dentados o poco definidos.",
            "C - Color: varios tonos en la misma lesión (marrón claro, oscuro, negro, rojizo o blanquecino).",
            "D - Diámetro: tamaño superior a 6 milímetros (aproximadamente el ancho de un lápiz), aunque pueden ser menores.",
            "E - Evolución: cualquier cambio reciente en tamaño, forma, color, relieve o aparición de picor/sangrado.",
        ),
    ),
    Categoria(
        nombre = "Eccemas y dermatitis",
        descripcion = "Piel seca, enrojecida y con picor, a veces con descamación o pequeñas ampollas.",
        cuidados = listOf(
            "Hidratar la piel con frecuencia.",
            "Evitar jabones fuertes y tejidos que irriten.",
            "Ducharse con agua templada y poco tiempo.",
        ),
        alarmas = listOf(
            "Costras amarillentas, pus o dolor (posible infección).",
            "Extensión rápida de las lesiones.",
            "Picor que impide dormir.",
        ),
    ),
    Categoria(
        nombre = "Psoriasis y enfermedades descamativas",
        descripcion = "Placas enrojecidas con escamas, habituales en codos, rodillas y cuero cabelludo.",
        cuidados = listOf(
            "Hidratar la piel a diario.",
            "Evitar rascar o arrancar las escamas.",
            "Consultar antes de usar cualquier tratamiento.",
        ),
        alarmas = listOf(
            "Dolor o hinchazón en las articulaciones.",
            "Placas que se extienden por gran parte del cuerpo.",
            "Empeoramiento brusco acompañado de fiebre.",
        ),
    ),
    Categoria(
        nombre = "Reacciones alérgicas",
        descripcion = "Ronchas, picor o enrojecimiento tras tocar o tomar algo: alimentos, medicinas, plantas o productos.",
        cuidados = listOf(
            "Alejarse de lo que podría haberla causado.",
            "Lavar la zona con agua.",
            "Anotar qué se tomó o tocó antes de la reacción.",
        ),
        alarmas = listOf(
            "Dificultad para respirar o hinchazón de labios, lengua o garganta: llama al 112.",
            "Mareo o desmayo.",
            "Ronchas que aparecen muy rápido por todo el cuerpo.",
        ),
    ),
    Categoria(
        nombre = "Lesiones relacionadas con el sol",
        descripcion = "Quemaduras solares, manchas y lesiones causadas por la exposición acumulada al sol.",
        cuidados = listOf(
            "Usar protector solar y renovarlo cada pocas horas.",
            "Evitar el sol en las horas centrales del día.",
            "Usar sombra, gorra y ropa protectora.",
        ),
        alarmas = listOf(
            "Ampollas extensas, fiebre o escalofríos tras una quemadura.",
            "Lesión escamosa o con costra que no se cura.",
            "Mancha o bulto que crece o sangra.",
        ),
    ),
    Categoria(
        nombre = "Cicatrices",
        descripcion = "Marcas que quedan tras curarse una herida, un acné o una operación.",
        cuidados = listOf(
            "Proteger la cicatriz del sol.",
            "Mantener la piel hidratada.",
            "No arrancar las costras.",
        ),
        alarmas = listOf(
            "Cicatriz que crece más allá de la herida, duele o pica mucho.",
            "Se abre o supura.",
            "Cambios de color o aspecto en una cicatriz antigua.",
        ),
    ),
)
