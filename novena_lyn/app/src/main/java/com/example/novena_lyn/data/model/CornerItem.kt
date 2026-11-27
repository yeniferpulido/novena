package com.example.novena_lyn.data.model

enum class CornerCategory(val title: String) {
    ARBOL("Árbol de Navidad"),
    PESEBRE("Pesebre Tradicional")
}

data class DecorationItem(
    val id: String,
    val name: String,
    val category: CornerCategory,
    val icon: String,
    val pointsCost: Int,
    val isUnlocked: Boolean = false,
    val isPlaced: Boolean = false
)

data class FeastFoodItem(
    val id: String,
    val name: String,
    val description: String,
    val emoji: String,
    val pointsCost: Int,
    val quantityShared: Int = 0
)

object HolidayCatalog {
    val DECORATIONS = listOf(
        // ÁRBOL DE NAVIDAD
        DecorationItem("estrella", "Estrella en la Cúspide", CornerCategory.ARBOL, "⭐", 0, isUnlocked = true, isPlaced = true),
        DecorationItem("esferas_rojas", "Esferas Rojas", CornerCategory.ARBOL, "🔴", 0, isUnlocked = true, isPlaced = true),
        DecorationItem("esferas_doradas", "Esferas Doradas", CornerCategory.ARBOL, "🟡", 30, isUnlocked = true, isPlaced = true),
        DecorationItem("campanitas", "Campanitas de Oro", CornerCategory.ARBOL, "🔔", 40, isUnlocked = true, isPlaced = true),
        DecorationItem("bastones", "Bastones de Caramelo", CornerCategory.ARBOL, "🦯", 50, isUnlocked = true, isPlaced = false),
        DecorationItem("lazos", "Moños Festivos", CornerCategory.ARBOL, "🎀", 50, isUnlocked = false, isPlaced = false),
        DecorationItem("luces", "Guirnalda de Luces", CornerCategory.ARBOL, "✨", 60, isUnlocked = true, isPlaced = true),
        DecorationItem("nieve", "Copos de Nieve", CornerCategory.ARBOL, "❄️", 40, isUnlocked = false, isPlaced = false),
        DecorationItem("regalos", "Regalos al Pie del Árbol", CornerCategory.ARBOL, "🎁", 50, isUnlocked = true, isPlaced = true),
        DecorationItem("osito", "Juguete Navideño", CornerCategory.ARBOL, "🧸", 70, isUnlocked = false, isPlaced = false),

        // PESEBRE TRADICIONAL COLOMBIANO
        DecorationItem("nino_jesus", "El Niño Jesús en la Cuna", CornerCategory.PESEBRE, "👶", 0, isUnlocked = true, isPlaced = true),
        DecorationItem("virgen_maria", "La Virgen María", CornerCategory.PESEBRE, "👩", 0, isUnlocked = true, isPlaced = true),
        DecorationItem("san_jose", "San José", CornerCategory.PESEBRE, "👨", 0, isUnlocked = true, isPlaced = true),
        DecorationItem("el_buey", "El Buey", CornerCategory.PESEBRE, "🐂", 40, isUnlocked = true, isPlaced = true),
        DecorationItem("la_mula", "La Mula", CornerCategory.PESEBRE, "🐴", 40, isUnlocked = true, isPlaced = true),
        DecorationItem("estrella_guia", "Estrella de Belén", CornerCategory.PESEBRE, "⭐", 50, isUnlocked = true, isPlaced = true),
        DecorationItem("angel", "El Ángel de la Gloria", CornerCategory.PESEBRE, "👼", 60, isUnlocked = false, isPlaced = false),
        DecorationItem("pastores", "Los Pastores", CornerCategory.PESEBRE, "🧑‍🌾", 50, isUnlocked = true, isPlaced = false),
        DecorationItem("ovejitas", "Ovejitas del Monte", CornerCategory.PESEBRE, "🐑", 40, isUnlocked = true, isPlaced = true),
        DecorationItem("reyes_magos", "Los Tres Reyes Magos", CornerCategory.PESEBRE, "👑", 80, isUnlocked = false, isPlaced = false),
        DecorationItem("camellos", "Camellos de Oriente", CornerCategory.PESEBRE, "🐪", 90, isUnlocked = false, isPlaced = false),
        DecorationItem("choza_paja", "Cabaña de Paja y Madera", CornerCategory.PESEBRE, "🛖", 70, isUnlocked = true, isPlaced = true)
    )

    val FEAST_ITEMS = listOf(
        FeastFoodItem("bunuelos", "Buñuelos Calientes", "Crocantes por fuera y esponjosos por dentro", "🟡", 20, 4),
        FeastFoodItem("natilla", "Natilla Tradicional", "Con canela y suave toque de panela", "🍮", 25, 3),
        FeastFoodItem("hojuelas", "Hojuelas Crujientes", "Con azúcar espolvoreada", "🥐", 30, 2),
        FeastFoodItem("manjar_blanco", "Manjar Blanco", "Dulce típico con sabor a hogar", "🍯", 35, 1),
        FeastFoodItem("chocolate", "Chocolate con Queso", "Espumoso y servido bien caliente", "☕", 40, 2)
    )
}
