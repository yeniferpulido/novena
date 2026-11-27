package com.example.novena_lyn.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.example.novena_lyn.data.model.CornerCategory
import com.example.novena_lyn.data.model.OrnamentMaterial
import com.example.novena_lyn.data.model.Pesebre3DConfig
import com.example.novena_lyn.data.model.PesebreFigureType
import com.example.novena_lyn.data.model.PlacedPesebreFigure3D
import com.example.novena_lyn.data.model.PlacedTreeItem3D
import com.example.novena_lyn.data.model.Tree3DConfig
import com.example.novena_lyn.data.model.TreeItemType
import com.example.novena_lyn.data.model.Vector3D
import com.example.novena_lyn.data.model.WorkshopSnapshot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.random.Random

data class Workshop3DUiState(
    val activeSection: CornerCategory = CornerCategory.ARBOL,
    val selectedTreeItemId: String? = null,
    val selectedPesebreFigureId: String? = null,
    val activeInspectorTab: Int = 0, // 0 = Catalogo/Agregar, 1 = Editar Seleccion, 2 = Ajustes Escenario
    val treeConfig: Tree3DConfig = Tree3DConfig(),
    val treeItems: List<PlacedTreeItem3D> = defaultTreeItems(),
    val pesebreConfig: Pesebre3DConfig = Pesebre3DConfig(),
    val pesebreFigures: List<PlacedPesebreFigure3D> = defaultPesebreFigures(),
    val cameraYaw: Float = 0f,
    val cameraPitch: Float = 0.2f,
    val cameraZoom: Float = 1.0f,
    val canUndo: Boolean = false,
    val canRedo: Boolean = false,
    val feedbackMessage: String? = null
)

private fun defaultTreeItems(): List<PlacedTreeItem3D> {
    return listOf(
        PlacedTreeItem3D(
            id = "star_top",
            type = TreeItemType.ESTRELLA_PUNTA,
            name = "Estrella de Belén",
            position = Vector3D(0f, 185f, 0f),
            scale = 1.4f,
            color = 0xFFFFD700L
        ),
        PlacedTreeItem3D("ball_1", TreeItemType.ESFERA, "Esfera Roja", Vector3D(45f, 80f, 35f), 1.0f, color = 0xFFC8102EL, material = OrnamentMaterial.BRILLANTE),
        PlacedTreeItem3D("ball_2", TreeItemType.ESFERA, "Esfera Dorada", Vector3D(-40f, 75f, 40f), 1.05f, color = 0xFFFFD700L, material = OrnamentMaterial.METALICO),
        PlacedTreeItem3D("bell_1", TreeItemType.CAMPANA, "Campana", Vector3D(0f, 50f, 65f), 1.0f, color = 0xFFFFC107L),
        PlacedTreeItem3D("cane_1", TreeItemType.BASTON, "Bastón de Menta", Vector3D(70f, 20f, 50f), 1.0f),
        PlacedTreeItem3D("ball_3", TreeItemType.ESFERA, "Esfera Azul Purpurina", Vector3D(-75f, 15f, 55f), 1.1f, color = 0xFF29B6F6L, material = OrnamentMaterial.PURPURINA),
        PlacedTreeItem3D("bow_1", TreeItemType.MONO, "Moño Rojo", Vector3D(0f, -20f, 105f), 1.15f, color = 0xFFC8102EL),
        PlacedTreeItem3D("ball_4", TreeItemType.ESFERA, "Esfera Verde Esmeralda", Vector3D(100f, -40f, 65f), 1.0f, color = 0xFF00E676L, material = OrnamentMaterial.BRILLANTE),
        PlacedTreeItem3D("gift_1", TreeItemType.REGALO, "Regalo Rojo", Vector3D(-65f, -165f, 45f), 1.3f, color = 0xFFC8102EL),
        PlacedTreeItem3D("gift_2", TreeItemType.REGALO, "Regalo Dorado", Vector3D(55f, -168f, 55f), 1.2f, color = 0xFFFFD700L)
    )
}

private fun defaultPesebreFigures(): List<PlacedPesebreFigure3D> {
    return listOf(
        PlacedPesebreFigure3D("fig_nino", PesebreFigureType.NINO_JESUS, "Niño Jesús", Vector3D(0f, -110f, -40f), 1.0f),
        PlacedPesebreFigure3D("fig_maria", PesebreFigureType.VIRGEN_MARIA, "Virgen María", Vector3D(-45f, -110f, -35f), 1.1f),
        PlacedPesebreFigure3D("fig_jose", PesebreFigureType.SAN_JOSE, "San José", Vector3D(45f, -110f, -35f), 1.15f),
        PlacedPesebreFigure3D("fig_angel", PesebreFigureType.ANGEL, "Ángel de Belén", Vector3D(0f, 60f, -60f), 1.1f),
        PlacedPesebreFigure3D("fig_buey", PesebreFigureType.BUEY, "El Buey", Vector3D(-85f, -110f, -50f), 1.15f),
        PlacedPesebreFigure3D("fig_mula", PesebreFigureType.MULA, "La Mula", Vector3D(85f, -110f, -50f), 1.05f),
        PlacedPesebreFigure3D("fig_melchor", PesebreFigureType.REY_MELCHOR, "Rey Melchor", Vector3D(100f, -110f, 60f), 1.15f),
        PlacedPesebreFigure3D("fig_gaspar", PesebreFigureType.REY_GASPAR, "Rey Gaspar", Vector3D(135f, -110f, 50f), 1.15f),
        PlacedPesebreFigure3D("fig_baltazar", PesebreFigureType.REY_BALTAZAR, "Rey Baltazar", Vector3D(165f, -110f, 35f), 1.15f),
        PlacedPesebreFigure3D("fig_pastor", PesebreFigureType.PASTOR, "Pastor de Belén", Vector3D(-110f, -110f, 50f), 1.05f),
        PlacedPesebreFigure3D("fig_oveja1", PesebreFigureType.OVEJA, "Ovejita de Lana", Vector3D(-75f, -110f, 85f), 0.85f),
        PlacedPesebreFigure3D("fig_oveja2", PesebreFigureType.OVEJA, "Cordero Blanco", Vector3D(-45f, -110f, 95f), 0.75f),
        PlacedPesebreFigure3D("fig_fogata", PesebreFigureType.FOGATA, "Fogata de Pastores", Vector3D(-140f, -110f, 40f), 0.95f),
        PlacedPesebreFigure3D("fig_pozo", PesebreFigureType.POZO_AGUA, "Pozo de Piedra", Vector3D(-180f, -110f, 20f), 1.2f),
        PlacedPesebreFigure3D("fig_camello", PesebreFigureType.CAMELLO, "Camello Real", Vector3D(195f, -110f, 25f), 1.35f),
        PlacedPesebreFigure3D("fig_palmera", PesebreFigureType.PALMERA, "Palmera Datilera", Vector3D(210f, -80f, -70f), 1.6f)
    )
}

class Workshop3DViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(Workshop3DUiState())
    val uiState: StateFlow<Workshop3DUiState> = _uiState.asStateFlow()

    private val undoStack = mutableListOf<WorkshopSnapshot>()
    private val redoStack = mutableListOf<WorkshopSnapshot>()

    private fun saveSnapshot() {
        val current = _uiState.value
        undoStack.add(
            WorkshopSnapshot(
                treeConfig = current.treeConfig,
                treeItems = current.treeItems,
                pesebreConfig = current.pesebreConfig,
                pesebreFigures = current.pesebreFigures
            )
        )
        redoStack.clear()
        updateUndoRedoAvailability()
    }

    private fun updateUndoRedoAvailability() {
        _uiState.value = _uiState.value.copy(
            canUndo = undoStack.isNotEmpty(),
            canRedo = redoStack.isNotEmpty()
        )
    }

    fun undo() {
        if (undoStack.isEmpty()) return
        val current = _uiState.value
        redoStack.add(
            WorkshopSnapshot(
                treeConfig = current.treeConfig,
                treeItems = current.treeItems,
                pesebreConfig = current.pesebreConfig,
                pesebreFigures = current.pesebreFigures
            )
        )
        val snapshot = undoStack.removeAt(undoStack.size - 1)
        _uiState.value = current.copy(
            treeConfig = snapshot.treeConfig,
            treeItems = snapshot.treeItems,
            pesebreConfig = snapshot.pesebreConfig,
            pesebreFigures = snapshot.pesebreFigures,
            feedbackMessage = "Cambio deshecho ↩️"
        )
        updateUndoRedoAvailability()
    }

    fun redo() {
        if (redoStack.isEmpty()) return
        val current = _uiState.value
        undoStack.add(
            WorkshopSnapshot(
                treeConfig = current.treeConfig,
                treeItems = current.treeItems,
                pesebreConfig = current.pesebreConfig,
                pesebreFigures = current.pesebreFigures
            )
        )
        val snapshot = redoStack.removeAt(redoStack.size - 1)
        _uiState.value = current.copy(
            treeConfig = snapshot.treeConfig,
            treeItems = snapshot.treeItems,
            pesebreConfig = snapshot.pesebreConfig,
            pesebreFigures = snapshot.pesebreFigures,
            feedbackMessage = "Cambio rehecho ↪️"
        )
        updateUndoRedoAvailability()
    }

    fun resetDecoration() {
        saveSnapshot()
        _uiState.value = _uiState.value.copy(
            treeConfig = Tree3DConfig(),
            treeItems = defaultTreeItems(),
            pesebreConfig = Pesebre3DConfig(),
            pesebreFigures = defaultPesebreFigures(),
            selectedTreeItemId = null,
            selectedPesebreFigureId = null,
            feedbackMessage = "Decoración restablecida 🔄"
        )
    }

    fun setSection(section: CornerCategory) {
        _uiState.value = _uiState.value.copy(
            activeSection = section,
            activeInspectorTab = 0,
            feedbackMessage = null
        )
    }

    fun setInspectorTab(tabIndex: Int) {
        _uiState.value = _uiState.value.copy(activeInspectorTab = tabIndex)
    }

    fun setCameraOrbit(yaw: Float, pitch: Float) {
        _uiState.value = _uiState.value.copy(cameraYaw = yaw, cameraPitch = pitch)
    }

    fun setCameraZoom(zoom: Float) {
        _uiState.value = _uiState.value.copy(cameraZoom = zoom.coerceIn(0.6f, 1.8f))
    }

    fun resetCamera() {
        _uiState.value = _uiState.value.copy(cameraYaw = 0f, cameraPitch = 0.2f, cameraZoom = 1.0f)
    }

    // ---------------------------------------------------------
    // ACCIONES DEL ÁRBOL 3D
    // ---------------------------------------------------------
    fun selectTreeItem(id: String?) {
        _uiState.value = _uiState.value.copy(
            selectedTreeItemId = id,
            activeInspectorTab = if (id != null) 1 else _uiState.value.activeInspectorTab
        )
    }

    fun addTreeItem(type: TreeItemType, name: String, color: Long = 0xFFC8102EL) {
        saveSnapshot()
        val current = _uiState.value
        val newId = "tree_item_${System.currentTimeMillis()}_${Random.nextInt(100)}"
        // Colocación inicial en altura y radio natural
        val y = Random.nextDouble(-120.0, 140.0).toFloat()
        val angle = Random.nextDouble(0.0, 6.28).toFloat()
        val radius = (150f * (1f - ((y + 140f) / 320f) * 0.75f) * 0.85f).coerceAtLeast(20f)
        val pos = Vector3D(radius * kotlin.math.cos(angle), y, radius * kotlin.math.sin(angle))

        val newItem = PlacedTreeItem3D(
            id = newId,
            type = type,
            name = name,
            position = pos,
            scale = 1.0f,
            color = color,
            material = OrnamentMaterial.BRILLANTE
        )

        _uiState.value = current.copy(
            treeItems = current.treeItems + newItem,
            selectedTreeItemId = newId,
            activeInspectorTab = 1,
            feedbackMessage = "¡Se agregó $name al árbol!"
        )
    }

    fun updateSelectedTreeItem(
        color: Long? = null,
        material: OrnamentMaterial? = null,
        scale: Float? = null,
        posX: Float? = null,
        posY: Float? = null,
        posZ: Float? = null
    ) {
        val currentId = _uiState.value.selectedTreeItemId ?: return
        val current = _uiState.value

        val updatedItems = current.treeItems.map { item ->
            if (item.id == currentId) {
                item.copy(
                    color = color ?: item.color,
                    material = material ?: item.material,
                    scale = scale ?: item.scale,
                    position = Vector3D(
                        x = posX ?: item.position.x,
                        y = posY ?: item.position.y,
                        z = posZ ?: item.position.z
                    )
                )
            } else item
        }
        _uiState.value = current.copy(treeItems = updatedItems)
    }

    fun duplicateSelectedTreeItem() {
        val currentId = _uiState.value.selectedTreeItemId ?: return
        saveSnapshot()
        val current = _uiState.value
        val item = current.treeItems.find { it.id == currentId } ?: return

        val duplicated = item.copy(
            id = "tree_dup_${System.currentTimeMillis()}",
            position = item.position + Vector3D(15f, 10f, 15f)
        )
        _uiState.value = current.copy(
            treeItems = current.treeItems + duplicated,
            selectedTreeItemId = duplicated.id,
            feedbackMessage = "¡Elemento duplicado!"
        )
    }

    fun deleteSelectedTreeItem() {
        val currentId = _uiState.value.selectedTreeItemId ?: return
        saveSnapshot()
        val current = _uiState.value
        _uiState.value = current.copy(
            treeItems = current.treeItems.filterNot { it.id == currentId },
            selectedTreeItemId = null,
            feedbackMessage = "Elemento eliminado del árbol"
        )
    }

    fun updateTreeConfig(
        foliageColor: Long? = null,
        branchLayers: Int? = null,
        heightScale: Float? = null,
        widthScale: Float? = null,
        snowCoverage: Float? = null,
        lightsEnabled: Boolean? = null,
        lightsColorMode: String? = null,
        lightsIntensity: Float? = null,
        lightsAnimationMode: String? = null
    ) {
        val current = _uiState.value
        val cfg = current.treeConfig.copy(
            foliageColor = foliageColor ?: current.treeConfig.foliageColor,
            branchLayers = branchLayers ?: current.treeConfig.branchLayers,
            heightScale = heightScale ?: current.treeConfig.heightScale,
            widthScale = widthScale ?: current.treeConfig.widthScale,
            snowCoverage = snowCoverage ?: current.treeConfig.snowCoverage,
            lightsEnabled = lightsEnabled ?: current.treeConfig.lightsEnabled,
            lightsColorMode = lightsColorMode ?: current.treeConfig.lightsColorMode,
            lightsIntensity = lightsIntensity ?: current.treeConfig.lightsIntensity,
            lightsAnimationMode = lightsAnimationMode ?: current.treeConfig.lightsAnimationMode
        )
        _uiState.value = current.copy(treeConfig = cfg)
    }

    // ---------------------------------------------------------
    // ACCIONES DEL PESEBRE 3D
    // ---------------------------------------------------------
    fun selectPesebreFigure(id: String?) {
        _uiState.value = _uiState.value.copy(
            selectedPesebreFigureId = id,
            activeInspectorTab = if (id != null) 1 else _uiState.value.activeInspectorTab
        )
    }

    fun addPesebreFigure(type: PesebreFigureType) {
        saveSnapshot()
        val current = _uiState.value
        val newId = "pesebre_${System.currentTimeMillis()}_${Random.nextInt(100)}"
        val newFigure = PlacedPesebreFigure3D(
            id = newId,
            type = type,
            name = type.title,
            position = Vector3D(Random.nextDouble(-120.0, 120.0).toFloat(), -110f, Random.nextDouble(20.0, 140.0).toFloat()),
            scale = type.defaultScale
        )
        _uiState.value = current.copy(
            pesebreFigures = current.pesebreFigures + newFigure,
            selectedPesebreFigureId = newId,
            activeInspectorTab = 1,
            feedbackMessage = "¡Se agregó ${type.title} al pesebre!"
        )
    }

    fun updateSelectedPesebreFigure(
        scale: Float? = null,
        rotationY: Float? = null,
        posX: Float? = null,
        posY: Float? = null,
        posZ: Float? = null,
        tintColor: Long? = null
    ) {
        val currentId = _uiState.value.selectedPesebreFigureId ?: return
        val current = _uiState.value

        val updated = current.pesebreFigures.map { fig ->
            if (fig.id == currentId) {
                fig.copy(
                    scale = scale ?: fig.scale,
                    rotationY = rotationY ?: fig.rotationY,
                    tintColor = tintColor ?: fig.tintColor,
                    position = Vector3D(
                        x = posX ?: fig.position.x,
                        y = posY ?: fig.position.y,
                        z = posZ ?: fig.position.z
                    )
                )
            } else fig
        }
        _uiState.value = current.copy(pesebreFigures = updated)
    }

    fun deleteSelectedPesebreFigure() {
        val currentId = _uiState.value.selectedPesebreFigureId ?: return
        saveSnapshot()
        val current = _uiState.value
        _uiState.value = current.copy(
            pesebreFigures = current.pesebreFigures.filterNot { it.id == currentId },
            selectedPesebreFigureId = null,
            feedbackMessage = "Figura retirada del pesebre"
        )
    }

    fun duplicateSelectedPesebreFigure() {
        val currentId = _uiState.value.selectedPesebreFigureId ?: return
        saveSnapshot()
        val current = _uiState.value
        val fig = current.pesebreFigures.find { it.id == currentId } ?: return

        val dup = fig.copy(
            id = "fig_dup_${System.currentTimeMillis()}",
            position = fig.position + Vector3D(20f, 0f, 20f)
        )
        _uiState.value = current.copy(
            pesebreFigures = current.pesebreFigures + dup,
            selectedPesebreFigureId = dup.id,
            feedbackMessage = "Figura duplicada"
        )
    }

    fun updatePesebreConfig(
        stableMaterial: String? = null,
        roofColor: Long? = null,
        wallColor: Long? = null,
        groundTexture: String? = null,
        backgroundLandscape: String? = null,
        starOfBethlehemEnabled: Boolean? = null,
        lanternLightEnabled: Boolean? = null,
        hasRiver: Boolean? = null
    ) {
        val current = _uiState.value
        val cfg = current.pesebreConfig.copy(
            stableMaterial = stableMaterial ?: current.pesebreConfig.stableMaterial,
            roofColor = roofColor ?: current.pesebreConfig.roofColor,
            wallColor = wallColor ?: current.pesebreConfig.wallColor,
            groundTexture = groundTexture ?: current.pesebreConfig.groundTexture,
            backgroundLandscape = backgroundLandscape ?: current.pesebreConfig.backgroundLandscape,
            starOfBethlehemEnabled = starOfBethlehemEnabled ?: current.pesebreConfig.starOfBethlehemEnabled,
            lanternLightEnabled = lanternLightEnabled ?: current.pesebreConfig.lanternLightEnabled,
            hasRiver = hasRiver ?: current.pesebreConfig.hasRiver
        )
        _uiState.value = current.copy(pesebreConfig = cfg)
    }

    fun saveDesign() {
        _uiState.value = _uiState.value.copy(feedbackMessage = "¡Diseño navideño 3D guardado con éxito! ⭐💾")
    }

    fun clearFeedback() {
        _uiState.value = _uiState.value.copy(feedbackMessage = null)
    }
}
