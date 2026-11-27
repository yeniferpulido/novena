package com.example.novena_lyn.data.model

enum class GameType(val title: String, val description: String, val icon: String) {
    TRES_PIES(
        "Tres Pies",
        "Atrapa a tu contrincante descuidado pasando un pie entre los suyos.",
        "🦶"
    ),
    PAJITA_EN_BOCA(
        "Pajita en Boca",
        "Debes tener siempre la pajita o el objeto navideño al momento de responder.",
        "🌾"
    ),
    DAR_Y_NO_RECIBIR(
        "Dar y No Recibir",
        "¡Cuidado! Quien reciba cualquier objeto de manos del oponente pierde un punto.",
        "🎁"
    ),
    BINGO_NAVIDENO(
        "Bingo Navideño",
        "Juega el tradicional bingo con figuras típicas de la Navidad colombiana.",
        "🎱"
    ),
    TRIVIA_COLOMBIANA(
        "Trivia Navideña",
        "Demuestra cuánto sabes de nuestras costumbres decembrinas.",
        "✨"
    )
}

data class TriviaQuestion(
    val id: Int,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val funFact: String
)

data class BingoCard(
    val numbers: List<String>
)

object GamesCatalog {
    val TRIVIA_QUESTIONS = listOf(
        TriviaQuestion(
            id = 1,
            question = "¿En qué fecha se celebra tradicionalmente el Día de las Velitas en Colombia?",
            options = listOf("1 de diciembre", "7 de diciembre", "16 de diciembre", "24 de diciembre"),
            correctIndex = 1,
            funFact = "El 7 de diciembre las calles colombianas se iluminan con miles de faroles y velas en honor a la Inmaculada Concepción."
        ),
        TriviaQuestion(
            id = 2,
            question = "¿Cuál es el postre tradicional infaltable que suele acompañarse con dulce de mora en Navidad?",
            options = listOf("Natilla", "Arequipe solo", "Arroz con leche", "Flan"),
            correctIndex = 0,
            funFact = "La natilla tradicional se prepara con maíz o fécula, leche y canela, y se acompaña de buñuelos calientes."
        ),
        TriviaQuestion(
            id = 3,
            question = "¿Cuántos días dura tradicionalmente la Novena de Aguinaldos?",
            options = listOf("7 días", "9 días", "12 días", "24 días"),
            correctIndex = 1,
            funFact = "Se reza del 16 al 24 de diciembre, simbolizando los nueve meses de espera antes de la Nochebuena."
        ),
        TriviaQuestion(
            id = 4,
            question = "¿Cómo se llama el villancico que dice 'Con mi burrito sabanero voy camino de...'?",
            options = listOf("Nazaret", "Belén", "Jerusalén", "Galilea"),
            correctIndex = 1,
            funFact = "Fue compuesto por el músico Hugo Blanco en 1972 y es uno de los villancicos más queridos en Latinoamérica."
        ),
        TriviaQuestion(
            id = 5,
            question = "¿En qué juego de aguinaldos se pierde si aceptas lo que otra persona te pasa con la mano?",
            options = listOf("Tres pies", "Al sí y al no", "Dar y no recibir", "Estatua"),
            correctIndex = 2,
            funFact = "En 'Dar y no recibir', la astucia consiste en convencer a tu amigo de sostenerte algo sin que se dé cuenta."
        )
    )

    val BINGO_FIGURES = listOf(
        "Buñuelo", "Natilla", "Pesebre", "Farolito", "Burrito",
        "Maracas", "Pandereta", "Gorro", "Corona", "Velas",
        "Estrella", "Regalo", "Pino", "Campana", "Hojuelas", "Villancico"
    )
}
