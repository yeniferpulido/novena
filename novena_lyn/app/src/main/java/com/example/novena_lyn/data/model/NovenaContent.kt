package com.example.novena_lyn.data.model

data class NovenaSection(
    val id: String,
    val title: String,
    val subtitle: String,
    val text: String,
    val readerRole: String = "Lector Principal"
)

data class Villancico(
    val title: String,
    val rhythm: String,
    val lyrics: String
)

object NovenaData {
    fun getSectionsForDay(day: Int): List<NovenaSection> {
        val dayTitle = getDayTitle(day)
        val dayReflection = getDayReflection(day)

        return listOf(
            NovenaSection(
                id = "oracion_todos_dias",
                title = "Oración para todos los días",
                subtitle = "Invocación inicial de paz y unión",
                text = "Benignísimo Dios de infinita caridad, que tanto amaste a los hombres que les diste en tu Hijo la mejor prenda de tu amor, para que hecho hombre en las entrañas de una Virgen, naciese en un pesebre para nuestra salud y remedio.\n\nTe damos gracias por tan inmenso beneficio y te ofrecemos todos nuestros corazones con sincera devoción, deseando celebrar con alegría la fiesta de la paz y la concordia en nuestros hogares."
            ),
            NovenaSection(
                id = "consideracion_dia",
                title = "Consideración del Día $day",
                subtitle = dayTitle,
                text = dayReflection
            ),
            NovenaSection(
                id = "oracion_virgen",
                title = "Oración a la Santísima Virgen",
                subtitle = "Madre de bondad y esperanza",
                text = "Soberana María, que por tus grandes virtudes fuiste elegida para ser la Madre de Jesús, te suplicamos que prepares nuestros espíritus para recibir con dicha el mensaje de amor de esta Navidad.\n\nBendice nuestras familias y que nunca falte la fraternidad, la salud y la dicha en nuestra mesa."
            ),
            NovenaSection(
                id = "oracion_san_jose",
                title = "Oración a San José",
                subtitle = "Custodio del hogar y del trabajo",
                text = "¡Oh bondadoso San José! Esposo ejemplar y fiel protector de la Sagrada Familia, alcánzanos la gracia de vivir en armonía, paciencia y generosidad.\n\nInspíranos a cuidar de los nuestros y a tender la mano con alegría a quienes más lo necesitan en estas fiestas."
            ),
            NovenaSection(
                id = "gozos",
                title = "Gozos de la Novena",
                subtitle = "Coro tradicional con panderetas y campanas",
                text = "Coro:\n¡Dulce Jesús mío, mi niño adorado!\n¡Ven a nuestras almas, ven no tardes tanto!\n\n1. ¡Oh Sabiduría del Dios soberano,\nque al nivel de un niño te has rebajado!\n¡Oh Divino Niño, ven para enseñarnos\nla prudencia que hace verdaderos sabios!\n\n2. ¡Rey de las naciones, Emmanuel preclaro,\nde Israel anhelo, Pastor del rebaño!\n¡Niño que apacientas con suave cayado,\nya la oveja arisca, ya el cordero manso!\n\n3. ¡Ven que ya María previene sus brazos,\ndo su niño vean, en tiempo cercano!\n¡Ven que ya José, con anhelo sacro,\nse dispone a hacerse de tu amor sagrario!"
            ),
            NovenaSection(
                id = "oracion_nino_jesus",
                title = "Oración al Niño Jesús",
                subtitle = "Plegaria de gratitud y bendición",
                text = "Señor, acuérdate de nosotros en este tiempo de celebración. Te pedimos que llenes de luz nuestros caminos, que bendigas a nuestros niños y abuelos, y que en cada hogar reine la paz, la abundancia y la alegría compartida.\n\nAmén."
            ),
            NovenaSection(
                id = "villancicos",
                title = "Villancicos Navideños",
                subtitle = "Canto festivo con maracas y panderetas",
                text = "¡Es hora de cantar los villancicos con alegría!\nToca las maracas y panderetas virtuales para acompañar la música tradicional de nuestra tierra."
            )
        )
    }

    private fun getDayTitle(day: Int): String {
        return when (day) {
            1 -> "El Anuncio y la Esperanza"
            2 -> "El Camino de la Solidaridad"
            3 -> "La Paciencia y la Fe"
            4 -> "La Hospitalidad en Familia"
            5 -> "El Viaje hacia Belén"
            6 -> "La Humildad del Pesebre"
            7 -> "La Paz de la Nochebuena"
            8 -> "La Alegría de los Pastores"
            9 -> "El Nacimiento y la Gran Fiesta"
            else -> "Reflexión Navideña"
        }
    }

    private fun getDayReflection(day: Int): String {
        return when (day) {
            1 -> "Hoy iniciamos nuestra Novena de Aguinaldos recordando la importancia de mantener vivas nuestras tradiciones y unir a nuestras familias a través del cariño y la cercanía."
            2 -> "La Navidad es tiempo de tender la mano al prójimo. Que cada buñuelo y natilla compartida sea símbolo de amistad sincera y generosidad."
            3 -> "En este tercer día, renovamos el valor de la gratitud por todos los logros y lecciones del año que culmina, apreciando la compañía de quienes amamos."
            4 -> "Abrir las puertas de nuestro corazón y de nuestro hogar es el verdadero espíritu de la posada navideña colombiana."
            5 -> "Caminamos juntos en este quinto día, recordando a los seres queridos que se encuentran lejos pero siempre presentes en nuestras oraciones."
            6 -> "La sencillez del pesebre nos enseña que los mejores regalos no se compran en tiendas, sino que nacen del afecto, un abrazo y un canto compartido."
            7 -> "Las luces de Navidad iluminan nuestras esperanzas. Que en cada rincón brille la armonía y la reconciliación."
            8 -> "Los pastores acudieron con alegría llevando sus cantos y ofrendas. Nosotros llevamos el entusiasmo y las risas de nuestra celebración."
            9 -> "¡Llegó la Nochebuena! Celebramos con emoción el nacimiento del Niño Dios, la dicha de estar juntos y la promesa de un venturoso porvenir."
            else -> "Que el espíritu de la Navidad llene nuestros hogares de bendiciones, paz y felicidad."
        }
    }

    val VILLANCICOS = listOf(
        Villancico(
            title = "Tutaina",
            rhythm = "Parranda Navideña",
            lyrics = "Tutaina tuturuma, tutaina tuturumaina,\ntutaina tuturuma turuma, tutaina tuturumaina.\n\nLos pastores de Belén vienen a adorar al niño;\nla Virgen y San José los reciben con cariño."
        ),
        Villancico(
            title = "Mi Burrito Sabanero",
            rhythm = "Cumbia Navideña",
            lyrics = "Con mi burrito sabanero voy camino de Belén,\nsi me ven, si me ven, voy camino de Belén.\n\nEl lucerito mañanero ilumina mi sendero,\nsi me ven, si me ven, voy camino de Belén.\n\n¡Tuki tuki tuki tuki, tuki tuki tuki ta!\n¡Apúrate mi burrito que ya vamos a llegar!"
        ),
        Villancico(
            title = "Hacia Belén va una burra",
            rhythm = "Festivo Tradicional",
            lyrics = "Hacia Belén va una burra, rin rin,\nyo me remendaba, yo me remendé,\nyo me eché un remiendo, yo me lo quité,\ncargada de chocolate."
        ),
        Villancico(
            title = "Campana sobre Campana",
            rhythm = "Vals Navideño",
            lyrics = "Campana sobre campana, y sobre campana una,\nasómate a la ventana, verás al Niño en la cuna.\n\nBelén, campanas de Belén,\nque los ángeles tocan, ¿qué nueva nos traéis?"
        )
    )
}
