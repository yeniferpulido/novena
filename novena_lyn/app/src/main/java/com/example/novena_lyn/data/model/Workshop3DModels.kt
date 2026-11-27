package com.example.novena_lyn.data.model

import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

data class Vector3D(
    val x: Float = 0f,
    val y: Float = 0f,
    val z: Float = 0f
) {
    fun rotateY(angleRad: Float): Vector3D {
        val cosA = cos(angleRad)
        val sinA = sin(angleRad)
        return Vector3D(
            x = x * cosA - z * sinA,
            y = y,
            z = x * sinA + z * cosA
        )
    }

    fun rotateX(angleRad: Float): Vector3D {
        val cosA = cos(angleRad)
        val sinA = sin(angleRad)
        return Vector3D(
            x = x,
            y = y * cosA - z * sinA,
            z = y * sinA + z * cosA
        )
    }

    fun distanceTo(other: Vector3D): Float {
        val dx = x - other.x
        val dy = y - other.y
        val dz = z - other.z
        return sqrt(dx * dx + dy * dy + dz * dz)
    }

    operator fun plus(other: Vector3D) = Vector3D(x + other.x, y + other.y, z + other.z)
    operator fun minus(other: Vector3D) = Vector3D(x - other.x, y - other.y, z - other.z)
    operator fun times(scalar: Float) = Vector3D(x * scalar, y * scalar, z * scalar)
}

enum class OrnamentMaterial(
    val title: String,
    val specular: Float,
    val roughness: Float,
    val isGlitter: Boolean = false,
    val isTransparent: Boolean = false
) {
    BRILLANTE("Brillante", specular = 0.85f, roughness = 0.2f),
    MATE("Mate", specular = 0.15f, roughness = 0.8f),
    METALICO("Metálico", specular = 1.0f, roughness = 0.1f),
    TRANSPARENTE("Transparente", specular = 0.9f, roughness = 0.1f, isTransparent = true),
    PURPURINA("Purpurina", specular = 0.95f, roughness = 0.4f, isGlitter = true)
}

enum class TreeItemType(val title: String, val defaultIcon: String) {
    ESFERA("Esfera", "🔴"),
    ESTRELLA_PUNTA("Estrella de Cima", "⭐"),
    CAMPANA("Campana", "🔔"),
    BASTON("Bastón de Caramelo", "🦯"),
    MONO("Moño Festivo", "🎀"),
    COPO_NIEVE("Copo de Nieve", "❄️"),
    GUIRNALDA("Guirnalda", "✨"),
    REGALO("Regalo", "🎁"),
    OSITO("Juguete / Osito", "🧸"),
    LUCES_SERIE("Luces", "💡")
}

data class PlacedTreeItem3D(
    val id: String,
    val type: TreeItemType,
    val name: String,
    val position: Vector3D,
    val scale: Float = 1.0f,
    val rotationY: Float = 0f,
    val color: Long = 0xFFC8102EL, // Rojo por defecto
    val material: OrnamentMaterial = OrnamentMaterial.BRILLANTE
)

data class Tree3DConfig(
    val foliageColor: Long = 0xFF165B33L, // Verde pino clásico
    val branchLayers: Int = 4,
    val heightScale: Float = 1.0f,
    val widthScale: Float = 1.0f,
    val snowCoverage: Float = 0.35f,
    val lightsEnabled: Boolean = true,
    val lightsColorMode: String = "MULTICOLOR", // CALIDAS, BLANCAS, MULTICOLOR, ROJAS, AZULES, VERDES
    val lightsIntensity: Float = 0.9f,
    val lightsAnimationMode: String = "PARPADEO" // FIJAS, PARPADEO, INTERMITENTE
)

enum class PesebreFigureType(val title: String, val icon: String, val defaultScale: Float = 1f) {
    NINO_JESUS("Niño Jesús", "👶", 1.0f),
    VIRGEN_MARIA("Virgen María", "👩", 1.1f),
    SAN_JOSE("San José", "👨", 1.15f),
    REY_MELCHOR("Rey Melchor", "👑", 1.15f),
    REY_GASPAR("Rey Gaspar", "👑", 1.15f),
    REY_BALTAZAR("Rey Baltazar", "👑", 1.15f),
    PASTOR("Pastor", "🧑‍🌾", 1.05f),
    ANGEL("Ángel", "👼", 1.05f),
    OVEJA("Oveja", "🐑", 0.85f),
    MULA("Mula", "🐴", 1.05f),
    BUEY("Buey", "🐂", 1.15f),
    CAMELLO("Camello", "🐪", 1.35f),
    PALMERA("Palmera", "🌴", 1.6f),
    FOGATA("Fogata de Pastores", "🔥", 0.95f),
    POZO_AGUA("Pozo de Piedra", "🧱", 1.2f),
    CASITA_BELEN("Casita de Belén", "🏘️", 1.4f),
    PUENTE_RIO("Puente de Madera", "🪵", 1.25f),
    CUNA_HENO("Cuna con Heno", "🧺", 1.0f),
    ESTRELLA_BELEN("Estrella de Belén", "⭐", 1.3f),
    CHOZA_ESTABLO("Establo / Choza", "🛖", 2.2f)
}

data class PlacedPesebreFigure3D(
    val id: String,
    val type: PesebreFigureType,
    val name: String,
    val position: Vector3D,
    val scale: Float = 1.0f,
    val rotationY: Float = 0f,
    val tintColor: Long? = null
)

data class Pesebre3DConfig(
    val stableMaterial: String = "MADERA_RUSTICA", // MADERA_RUSTICA, PIEDRA_COLONIAL, ADOBE, PAJA_ORO
    val roofColor: Long = 0xFF8B4513L,
    val wallColor: Long = 0xFFD2B48CL,
    val groundTexture: String = "PAJA_TIERRA", // PAJA_TIERRA, MUSGO_VERDE, ARENA, PIEDRAS
    val backgroundLandscape: String = "NOCHE_BELEN", // NOCHE_BELEN, COLINAS_PALMERAS, MONTANAS_NEVADAS
    val starOfBethlehemEnabled: Boolean = true,
    val lanternLightEnabled: Boolean = true,
    val hasRiver: Boolean = true
)

data class WorkshopSnapshot(
    val treeConfig: Tree3DConfig,
    val treeItems: List<PlacedTreeItem3D>,
    val pesebreConfig: Pesebre3DConfig,
    val pesebreFigures: List<PlacedPesebreFigure3D>
)
