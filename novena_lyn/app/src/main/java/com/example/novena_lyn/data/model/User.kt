package com.example.novena_lyn.data.model

data class User(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val avatarId: String = "gorro_santa",
    val points: Int = 100,
    val novenaDayProgress: Int = 1,
    val unlockedItems: List<String> = listOf("campana", "estrella", "luces_amarillas", "bunuelo"),
    val isAnonymous: Boolean = false
) {
    companion object {
        val AVATARS = listOf(
            Avatar("gorro_santa", "Gorro Navideño", "🎅"),
            Avatar("pesebre_estrella", "Estrella de Belén", "⭐"),
            Avatar("muneco_nieve", "Muñeco de Nieve", "⛄"),
            Avatar("maracas", "Maracas Parranderas", "🪇"),
            Avatar("reno", "Reno Festivo", "🦌"),
            Avatar("angelito", "Angelito", "👼"),
            Avatar("campanita", "Campanita", "🔔")
        )
    }
}

data class Avatar(
    val id: String,
    val name: String,
    val emoji: String
)
