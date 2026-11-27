package com.example.novena_lyn.ui.screens.corner

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Park
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.novena_lyn.data.model.CornerCategory
import com.example.novena_lyn.data.model.OrnamentMaterial
import com.example.novena_lyn.data.model.PesebreFigureType
import com.example.novena_lyn.data.model.PlacedPesebreFigure3D
import com.example.novena_lyn.data.model.PlacedTreeItem3D
import com.example.novena_lyn.data.model.TreeItemType
import com.example.novena_lyn.ui.components.FestiveButton
import com.example.novena_lyn.ui.components.FestiveButtonStyle
import com.example.novena_lyn.ui.components.PesebreViewport3D
import com.example.novena_lyn.ui.components.TreeViewport3D
import com.example.novena_lyn.ui.theme.BlancoPuro
import com.example.novena_lyn.ui.theme.NavidadRojo
import com.example.novena_lyn.ui.theme.NavidadRojoOscuro
import com.example.novena_lyn.ui.theme.OroFestivo
import com.example.novena_lyn.ui.theme.PinoVerde
import com.example.novena_lyn.ui.theme.PinoVerdeOscuro
import com.example.novena_lyn.ui.theme.TextoOscuro
import com.example.novena_lyn.ui.theme.TextoSecundario
import com.example.novena_lyn.ui.viewmodel.Workshop3DViewModel

val COLOR_PALETTE = listOf(
    0xFFC8102EL to "Rojo Navidad",
    0xFFFFD700L to "Oro Brillante",
    0xFF165B33L to "Verde Pino",
    0xFF29B6F6L to "Azul Hielo",
    0xFFFFFFFFL to "Blanco Nieve",
    0xFFFF4081L to "Rosa Festivo",
    0xFFE0E0E0L to "Plata",
    0xFFAB47BCL to "Púrpura Real",
    0xFFFFA726L to "Naranja Festivo",
    0xFF3E2723L to "Café Nogal"
)

@Composable
fun DecorateCornerScreen(
    workshopViewModel: Workshop3DViewModel = viewModel(),
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val uiState by workshopViewModel.uiState.collectAsState()

    val isTree = (uiState.activeSection == CornerCategory.ARBOL)
    val selectedTreeItem = uiState.treeItems.find { it.id == uiState.selectedTreeItemId }
    val selectedPesebreFig = uiState.pesebreFigures.find { it.id == uiState.selectedPesebreFigureId }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0C1410))
    ) {
        // -------------------------------------------------------------
        // BARRA SUPERIOR DE HERRAMIENTAS Y ACCIONES
        // -------------------------------------------------------------
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF14221C))
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Atrás", tint = BlancoPuro)
                }

                Text(
                    text = if (isTree) "🎄 Taller Árbol 3D" else "🛖 Taller Pesebre 3D",
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = OroFestivo
                )
            }

            // Acciones Rápidas: Deshacer, Rehacer, Reiniciar, Guardar, Compartir
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { workshopViewModel.undo() },
                    enabled = uiState.canUndo
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.Undo,
                        contentDescription = "Deshacer",
                        tint = if (uiState.canUndo) BlancoPuro else Color.Gray
                    )
                }

                IconButton(
                    onClick = { workshopViewModel.redo() },
                    enabled = uiState.canRedo
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.Redo,
                        contentDescription = "Rehacer",
                        tint = if (uiState.canRedo) BlancoPuro else Color.Gray
                    )
                }

                IconButton(onClick = { workshopViewModel.resetDecoration() }) {
                    Icon(Icons.Default.Refresh, contentDescription = "Reiniciar", tint = Color(0xFFFF8A80))
                }

                IconButton(onClick = { workshopViewModel.saveDesign() }) {
                    Icon(Icons.Default.Save, contentDescription = "Guardar", tint = OroFestivo)
                }

                IconButton(
                    onClick = {
                        val shareText = if (isTree) {
                            "¡Mira mi Árbol de Navidad 3D que decoré en Novena Fest! 🎄⭐ ¡Ven a celebrar con nosotros!"
                        } else {
                            "¡Construí y decoré este hermoso Pesebre 3D en Novena Fest! 🛖👶 ¡Ven a celebrar la novena!"
                        }
                        val sendIntent = Intent().apply {
                            action = Intent.ACTION_SEND
                            putExtra(Intent.EXTRA_TEXT, shareText)
                            type = "text/plain"
                        }
                        context.startActivity(Intent.createChooser(sendIntent, "Compartir mi creación"))
                    }
                ) {
                    Icon(Icons.Default.Share, contentDescription = "Compartir", tint = PinoVerde)
                }
            }
        }

        // Pestañas Principales: Árbol vs Pesebre
        TabRow(
            selectedTabIndex = if (isTree) 0 else 1,
            containerColor = Color(0xFF162820),
            contentColor = OroFestivo,
            divider = {}
        ) {
            Tab(
                selected = isTree,
                onClick = { workshopViewModel.setSection(CornerCategory.ARBOL) },
                text = { Text("🎄 Árbol de Navidad 3D", fontWeight = FontWeight.Bold, fontSize = 14.sp) }
            )
            Tab(
                selected = !isTree,
                onClick = { workshopViewModel.setSection(CornerCategory.PESEBRE) },
                text = { Text("🛖 Pesebre de Belén 3D", fontWeight = FontWeight.Bold, fontSize = 14.sp) }
            )
        }

        // Feedback / Notificación animada
        AnimatedVisibility(visible = uiState.feedbackMessage != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(OroFestivo)
                    .padding(vertical = 4.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = uiState.feedbackMessage ?: "",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF261C14)
                )
            }
        }

        // -------------------------------------------------------------
        // ESCENARIO 3D INTERACTIVO CON CÁMARA ORBITAL
        // -------------------------------------------------------------
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1.15f)
        ) {
            if (isTree) {
                TreeViewport3D(
                    treeConfig = uiState.treeConfig,
                    items = uiState.treeItems,
                    selectedItemId = uiState.selectedTreeItemId,
                    onSelectItem = { workshopViewModel.selectTreeItem(it) },
                    yawAngle = uiState.cameraYaw,
                    pitchAngle = uiState.cameraPitch,
                    zoomFactor = uiState.cameraZoom,
                    onOrbitChange = { yaw, pitch -> workshopViewModel.setCameraOrbit(yaw, pitch) }
                )
            } else {
                PesebreViewport3D(
                    pesebreConfig = uiState.pesebreConfig,
                    figures = uiState.pesebreFigures,
                    selectedFigureId = uiState.selectedPesebreFigureId,
                    onSelectFigure = { workshopViewModel.selectPesebreFigure(it) },
                    yawAngle = uiState.cameraYaw,
                    pitchAngle = uiState.cameraPitch,
                    zoomFactor = uiState.cameraZoom,
                    onOrbitChange = { yaw, pitch -> workshopViewModel.setCameraOrbit(yaw, pitch) }
                )
            }

            // Controles flotantes sobre el visor 3D
            Column(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Reset Cámara
                FloatingToolButton(icon = Icons.Default.CameraAlt, label = "Centrar") {
                    workshopViewModel.resetCamera()
                }

                // Zoom In
                FloatingToolButton(icon = Icons.Default.ZoomIn, label = "+") {
                    workshopViewModel.setCameraZoom(uiState.cameraZoom + 0.15f)
                }

                // Zoom Out
                FloatingToolButton(icon = Icons.Default.ZoomOut, label = "-") {
                    workshopViewModel.setCameraZoom(uiState.cameraZoom - 0.15f)
                }
            }

            // Indicador de ayuda al usuario
            Text(
                text = "Arrastra para girar 360° • Toca un adorno para editarlo",
                fontSize = 11.sp,
                color = Color.White.copy(alpha = 0.6f),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 6.dp)
            )
        }

        // -------------------------------------------------------------
        // BANDEJA DE HERRAMIENTAS INFERIOR (TALLER DECORATIVO)
        // -------------------------------------------------------------
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFDF8)),
            elevation = CardDefaults.cardElevation(defaultElevation = 12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                TabRow(
                    selectedTabIndex = uiState.activeInspectorTab,
                    containerColor = Color.Transparent,
                    contentColor = NavidadRojo,
                    divider = {}
                ) {
                    Tab(
                        selected = uiState.activeInspectorTab == 0,
                        onClick = { workshopViewModel.setInspectorTab(0) },
                        text = { Text("📦 Catálogo", fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                    )
                    Tab(
                        selected = uiState.activeInspectorTab == 1,
                        onClick = { workshopViewModel.setInspectorTab(1) },
                        text = {
                            Text(
                                text = if (isTree) (selectedTreeItem?.name ?: "🎯 Editar") else (selectedPesebreFig?.name ?: "🎯 Editar"),
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                maxLines = 1
                            )
                        }
                    )
                    Tab(
                        selected = uiState.activeInspectorTab == 2,
                        onClick = { workshopViewModel.setInspectorTab(2) },
                        text = { Text("⚙️ Escenario", fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                // CONTENIDO DE LA PESTAÑA ACTIVA
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    when (uiState.activeInspectorTab) {
                        0 -> {
                            if (isTree) {
                                TreeCatalogueView(onAddItem = { type, name, color ->
                                    workshopViewModel.addTreeItem(type, name, color)
                                })
                            } else {
                                PesebreCatalogueView(onAddFigure = { figType ->
                                    workshopViewModel.addPesebreFigure(figType)
                                })
                            }
                        }

                        1 -> {
                            if (isTree) {
                                if (selectedTreeItem != null) {
                                    TreeItemInspectorView(
                                        item = selectedTreeItem,
                                        onUpdate = { c, m, s, x, y, z ->
                                            workshopViewModel.updateSelectedTreeItem(c, m, s, x, y, z)
                                        },
                                        onDuplicate = { workshopViewModel.duplicateSelectedTreeItem() },
                                        onDelete = { workshopViewModel.deleteSelectedTreeItem() }
                                    )
                                } else {
                                    EmptySelectionPrompt(message = "Toca cualquier esfera, estrella o regalo en el árbol 3D para editar su color, tamaño y posición.")
                                }
                            } else {
                                if (selectedPesebreFig != null) {
                                    PesebreFigureInspectorView(
                                        figure = selectedPesebreFig,
                                        onUpdate = { s, r, x, y, z, tint ->
                                            workshopViewModel.updateSelectedPesebreFigure(s, r, x, y, z, tint)
                                        },
                                        onDuplicate = { workshopViewModel.duplicateSelectedPesebreFigure() },
                                        onDelete = { workshopViewModel.deleteSelectedPesebreFigure() }
                                    )
                                } else {
                                    EmptySelectionPrompt(message = "Toca cualquier personaje o animalito en el pesebre para moverlo, rotarlo o cambiar su tamaño.")
                                }
                            }
                        }

                        2 -> {
                            if (isTree) {
                                TreeStageSettingsView(
                                    config = uiState.treeConfig,
                                    onUpdateConfig = { fol, lay, h, w, snow, lightEn, lightCol, lightInt, lightAnim ->
                                        workshopViewModel.updateTreeConfig(fol, lay, h, w, snow, lightEn, lightCol, lightInt, lightAnim)
                                    }
                                )
                            } else {
                                PesebreStageSettingsView(
                                    config = uiState.pesebreConfig,
                                    onUpdateConfig = { mat, roof, wall, ground, bg, star, lant, river ->
                                        workshopViewModel.updatePesebreConfig(mat, roof, wall, ground, bg, star, lant, river)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// -------------------------------------------------------------
// VISTAS DEL CATÁLOGO
// -------------------------------------------------------------

@Composable
fun TreeCatalogueView(onAddItem: (TreeItemType, String, Long) -> Unit) {
    Text("Esferas Navideñas:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextoOscuro)
    Spacer(modifier = Modifier.height(6.dp))
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(COLOR_PALETTE) { (colorVal, colorName) ->
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(colorVal))
                    .clickable { onAddItem(TreeItemType.ESFERA, "Esfera $colorName", colorVal) }
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "🔴 $colorName",
                    fontSize = 12.sp,
                    color = if (colorVal == 0xFFFFFFFFL || colorVal == 0xFFFFD700L) Color.Black else BlancoPuro,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(14.dp))

    Text("Adornos y Decoraciones Especiales:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextoOscuro)
    Spacer(modifier = Modifier.height(6.dp))

    val specialItems = listOf(
        Triple(TreeItemType.ESTRELLA_PUNTA, "Estrella Dorada", 0xFFFFD700L),
        Triple(TreeItemType.CAMPANA, "Campana de Oro", 0xFFFFC107L),
        Triple(TreeItemType.BASTON, "Bastón de Caramelo", 0xFFFFFFFFL),
        Triple(TreeItemType.MONO, "Moño Festivo", 0xFFC8102EL),
        Triple(TreeItemType.COPO_NIEVE, "Copo de Nieve", 0xFFE0F7FAL),
        Triple(TreeItemType.REGALO, "Regalo Navideño", 0xFFC8102EL),
        Triple(TreeItemType.OSITO, "Osito de Peluche", 0xFF8B5A2BL)
    )

    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(specialItems) { (type, name, colorVal) ->
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFFF3ECE0))
                    .border(1.dp, OroFestivo.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    .clickable { onAddItem(type, name, colorVal) }
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "${type.defaultIcon} $name",
                    fontSize = 12.sp,
                    color = TextoOscuro,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun PesebreCatalogueView(onAddFigure: (PesebreFigureType) -> Unit) {
    Text("Personajes de la Sagrada Familia:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextoOscuro)
    Spacer(modifier = Modifier.height(6.dp))

    val sacredFamily = listOf(
        PesebreFigureType.NINO_JESUS,
        PesebreFigureType.CUNA_HENO,
        PesebreFigureType.VIRGEN_MARIA,
        PesebreFigureType.SAN_JOSE,
        PesebreFigureType.ANGEL
    )
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(sacredFamily) { type ->
            CatalogueFigureButton(type = type, onClick = { onAddFigure(type) })
        }
    }

    Spacer(modifier = Modifier.height(14.dp))

    Text("Reyes Magos y Pastores:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextoOscuro)
    Spacer(modifier = Modifier.height(6.dp))

    val visitors = listOf(
        PesebreFigureType.REY_MELCHOR,
        PesebreFigureType.REY_GASPAR,
        PesebreFigureType.REY_BALTAZAR,
        PesebreFigureType.PASTOR
    )
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(visitors) { type ->
            CatalogueFigureButton(type = type, onClick = { onAddFigure(type) })
        }
    }

    Spacer(modifier = Modifier.height(14.dp))

    Text("Animales del Pesebre:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextoOscuro)
    Spacer(modifier = Modifier.height(6.dp))

    val animals = listOf(
        PesebreFigureType.OVEJA,
        PesebreFigureType.BUEY,
        PesebreFigureType.MULA,
        PesebreFigureType.CAMELLO
    )
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(animals) { type ->
            CatalogueFigureButton(type = type, onClick = { onAddFigure(type) })
        }
    }

    Spacer(modifier = Modifier.height(14.dp))

    Text("Entorno, Casas y Paisaje:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextoOscuro)
    Spacer(modifier = Modifier.height(6.dp))

    val scenery = listOf(
        PesebreFigureType.FOGATA,
        PesebreFigureType.POZO_AGUA,
        PesebreFigureType.PALMERA,
        PesebreFigureType.CASITA_BELEN,
        PesebreFigureType.PUENTE_RIO,
        PesebreFigureType.CHOZA_ESTABLO,
        PesebreFigureType.ESTRELLA_BELEN
    )
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(scenery) { type ->
            CatalogueFigureButton(type = type, onClick = { onAddFigure(type) })
        }
    }
}

@Composable
fun CatalogueFigureButton(type: PesebreFigureType, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFF6F0E6))
            .border(1.dp, PinoVerde.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Text(
            text = "${type.icon} ${type.title}",
            fontSize = 12.sp,
            color = TextoOscuro,
            fontWeight = FontWeight.Bold
        )
    }
}

// -------------------------------------------------------------
// VISTAS DEL INSPECTOR (EDITAR SELECCIÓN)
// -------------------------------------------------------------

@Composable
fun TreeItemInspectorView(
    item: PlacedTreeItem3D,
    onUpdate: (Long?, OrnamentMaterial?, Float?, Float?, Float?, Float?) -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "${item.type.defaultIcon} ${item.name}",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = NavidadRojoOscuro
        )

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            IconButton(onClick = onDuplicate, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Default.ContentCopy, contentDescription = "Duplicar", tint = PinoVerde)
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = NavidadRojo)
            }
        }
    }

    Spacer(modifier = Modifier.height(10.dp))

    // Selector de Acabado / Material
    Text("Acabado del Material:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextoOscuro)
    Spacer(modifier = Modifier.height(4.dp))
    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        items(OrnamentMaterial.entries.toTypedArray()) { mat ->
            val isSelected = (mat == item.material)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isSelected) OroFestivo else Color(0xFFF1EBE1))
                    .clickable { onUpdate(null, mat, null, null, null, null) }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = mat.title,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) Color.Black else TextoOscuro
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(10.dp))

    // Selector de Color
    Text("Color del Adorno:", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = TextoOscuro)
    Spacer(modifier = Modifier.height(4.dp))
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(COLOR_PALETTE) { (colorVal, _) ->
            val isSelected = (colorVal == item.color)
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(Color(colorVal))
                    .border(if (isSelected) 3.dp else 1.dp, if (isSelected) OroFestivo else Color.Gray, CircleShape)
                    .clickable { onUpdate(colorVal, null, null, null, null, null) }
            )
        }
    }

    Spacer(modifier = Modifier.height(10.dp))

    // Deslizador de Tamaño
    Text("Tamaño: ${(item.scale * 100).toInt()}%", fontSize = 12.sp, color = TextoOscuro)
    Slider(
        value = item.scale,
        onValueChange = { onUpdate(null, null, it, null, null, null) },
        valueRange = 0.5f..2.2f,
        colors = SliderDefaults.colors(thumbColor = NavidadRojo, activeTrackColor = NavidadRojo)
    )

    // Deslizador Posición Horizontal (X)
    Text("Posición Horizontal (X): ${item.position.x.toInt()}", fontSize = 12.sp, color = TextoOscuro)
    Slider(
        value = item.position.x,
        onValueChange = { onUpdate(null, null, null, it, null, null) },
        valueRange = -160f..160f,
        colors = SliderDefaults.colors(thumbColor = PinoVerde, activeTrackColor = PinoVerde)
    )

    // Deslizador Altura en el árbol (Y)
    Text("Altura en el Árbol (Y): ${item.position.y.toInt()}", fontSize = 12.sp, color = TextoOscuro)
    Slider(
        value = item.position.y,
        onValueChange = { onUpdate(null, null, null, null, it, null) },
        valueRange = -180f..190f,
        colors = SliderDefaults.colors(thumbColor = OroFestivo, activeTrackColor = OroFestivo)
    )
}

@Composable
fun PesebreFigureInspectorView(
    figure: PlacedPesebreFigure3D,
    onUpdate: (Float?, Float?, Float?, Float?, Float?, Long?) -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "${figure.type.icon} ${figure.name}",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = NavidadRojoOscuro
        )

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            IconButton(onClick = onDuplicate, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Default.ContentCopy, contentDescription = "Duplicar", tint = PinoVerde)
            }
            IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = NavidadRojo)
            }
        }
    }

    Spacer(modifier = Modifier.height(10.dp))

    // Tamaño
    Text("Tamaño de la Figura: ${(figure.scale * 100).toInt()}%", fontSize = 12.sp, color = TextoOscuro)
    Slider(
        value = figure.scale,
        onValueChange = { onUpdate(it, null, null, null, null, null) },
        valueRange = 0.5f..2.5f,
        colors = SliderDefaults.colors(thumbColor = PinoVerde, activeTrackColor = PinoVerde)
    )

    // Posición X (Mover en el pesebre)
    Text("Mover a los lados (X): ${figure.position.x.toInt()}", fontSize = 12.sp, color = TextoOscuro)
    Slider(
        value = figure.position.x,
        onValueChange = { onUpdate(null, null, it, null, null, null) },
        valueRange = -220f..220f,
        colors = SliderDefaults.colors(thumbColor = OroFestivo, activeTrackColor = OroFestivo)
    )

    // Posición Z (Profundidad adelante/atrás)
    Text("Profundidad (Adelante / Atrás): ${figure.position.z.toInt()}", fontSize = 12.sp, color = TextoOscuro)
    Slider(
        value = figure.position.z,
        onValueChange = { onUpdate(null, null, null, null, it, null) },
        valueRange = -180f..180f,
        colors = SliderDefaults.colors(thumbColor = NavidadRojo, activeTrackColor = NavidadRojo)
    )
}

@Composable
fun EmptySelectionPrompt(message: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("✨", fontSize = 32.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = message,
                fontSize = 13.sp,
                color = TextoSecundario,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
        }
    }
}

// -------------------------------------------------------------
// VISTAS DE AJUSTES DEL ESCENARIO
// -------------------------------------------------------------

@Composable
fun TreeStageSettingsView(
    config: com.example.novena_lyn.data.model.Tree3DConfig,
    onUpdateConfig: (Long?, Int?, Float?, Float?, Float?, Boolean?, String?, Float?, String?) -> Unit
) {
    Text("Color del Follaje del Árbol:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextoOscuro)
    Spacer(modifier = Modifier.height(6.dp))

    val treeColors = listOf(
        0xFF165B33L to "Verde Tradicional",
        0xFF0D3B22L to "Verde Pino Oscuro",
        0xFFFFFFFFL to "Blanco Nevado",
        0xFFFFD700L to "Dorado Mágico",
        0xFFB0BEC5L to "Plateado",
        0xFFFF80ABL to "Rosa Festivo"
    )

    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(treeColors) { (colorVal, name) ->
            val isSelected = (colorVal == config.foliageColor)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(colorVal))
                    .border(if (isSelected) 2.5.dp else 1.dp, if (isSelected) OroFestivo else Color.Gray, RoundedCornerShape(12.dp))
                    .clickable { onUpdateConfig(colorVal, null, null, null, null, null, null, null, null) }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = name,
                    fontSize = 11.sp,
                    color = if (colorVal == 0xFFFFFFFFL || colorVal == 0xFFFFD700L) Color.Black else BlancoPuro,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    Spacer(modifier = Modifier.height(14.dp))

    // Nivel de Nieve
    Text("Nivel de Nieve en las Ramas: ${(config.snowCoverage * 100).toInt()}%", fontSize = 12.sp, color = TextoOscuro)
    Slider(
        value = config.snowCoverage,
        onValueChange = { onUpdateConfig(null, null, null, null, it, null, null, null, null) },
        valueRange = 0.0f..1.0f,
        colors = SliderDefaults.colors(thumbColor = Color(0xFF00B0FF), activeTrackColor = Color(0xFF00B0FF))
    )

    Spacer(modifier = Modifier.height(8.dp))

    // Altura y Anchura del Árbol
    Text("Altura del Árbol: ${(config.heightScale * 100).toInt()}%", fontSize = 12.sp, color = TextoOscuro)
    Slider(
        value = config.heightScale,
        onValueChange = { onUpdateConfig(null, null, it, null, null, null, null, null, null) },
        valueRange = 0.75f..1.4f,
        colors = SliderDefaults.colors(thumbColor = PinoVerde, activeTrackColor = PinoVerde)
    )

    Spacer(modifier = Modifier.height(10.dp))

    // Configuración de Luces
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Luces Navideñas Encendidas", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextoOscuro)
        Switch(
            checked = config.lightsEnabled,
            onCheckedChange = { onUpdateConfig(null, null, null, null, null, it, null, null, null) },
            colors = SwitchDefaults.colors(checkedThumbColor = OroFestivo, checkedTrackColor = PinoVerde)
        )
    }

    if (config.lightsEnabled) {
        Spacer(modifier = Modifier.height(6.dp))
        Text("Modo de Luces:", fontSize = 12.sp, color = TextoOscuro)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("PARPADEO" to "Parpadeo", "FIJAS" to "Fijas", "INTERMITENTE" to "Rápido").forEach { (mode, label) ->
                val isSel = (config.lightsAnimationMode == mode)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isSel) OroFestivo else Color(0xFFEBE5DC))
                        .clickable { onUpdateConfig(null, null, null, null, null, null, null, null, mode) }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun PesebreStageSettingsView(
    config: com.example.novena_lyn.data.model.Pesebre3DConfig,
    onUpdateConfig: (String?, Long?, Long?, String?, String?, Boolean?, Boolean?, Boolean?) -> Unit
) {
    Text("Textura del Suelo:", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextoOscuro)
    Spacer(modifier = Modifier.height(6.dp))

    val textures = listOf(
        "PAJA_TIERRA" to "🌾 Paja y Tierra",
        "MUSGO_VERDE" to "🌱 Musgo Verde",
        "ARENA" to "🏜️ Arena del Desierto",
        "PIEDRAS" to "🪨 Piedras"
    )
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(textures) { (id, label) ->
            val isSel = (config.groundTexture == id)
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isSel) PinoVerde else Color(0xFFEBE5DC))
                    .clickable { onUpdateConfig(null, null, null, id, null, null, null, null) }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(label, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = if (isSel) BlancoPuro else TextoOscuro)
            }
        }
    }

    Spacer(modifier = Modifier.height(14.dp))

    // Río de agua
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Río de Agua Cristalina 💧", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextoOscuro)
        Switch(
            checked = config.hasRiver,
            onCheckedChange = { onUpdateConfig(null, null, null, null, null, null, null, it) },
            colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF00B4D8), checkedTrackColor = PinoVerde)
        )
    }

    // Estrella de Belén en el Cielo
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Estrella de Belén en el Cielo ⭐", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextoOscuro)
        Switch(
            checked = config.starOfBethlehemEnabled,
            onCheckedChange = { onUpdateConfig(null, null, null, null, null, it, null, null) },
            colors = SwitchDefaults.colors(checkedThumbColor = OroFestivo, checkedTrackColor = PinoVerde)
        )
    }

    // Luz cálida del establo
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text("Farol con Luz Cálida en el Establo 🏮", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextoOscuro)
        Switch(
            checked = config.lanternLightEnabled,
            onCheckedChange = { onUpdateConfig(null, null, null, null, null, null, it, null) },
            colors = SwitchDefaults.colors(checkedThumbColor = OroFestivo, checkedTrackColor = PinoVerde)
        )
    }
}

@Composable
fun FloatingToolButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(Color(0xFF162820).copy(alpha = 0.85f))
            .border(1.dp, OroFestivo.copy(alpha = 0.6f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = label, tint = BlancoPuro, modifier = Modifier.size(20.dp))
    }
}
