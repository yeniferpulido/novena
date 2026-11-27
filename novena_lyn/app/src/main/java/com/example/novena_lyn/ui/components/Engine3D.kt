package com.example.novena_lyn.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import com.example.novena_lyn.data.model.OrnamentMaterial
import com.example.novena_lyn.data.model.Pesebre3DConfig
import com.example.novena_lyn.data.model.PesebreFigureType
import com.example.novena_lyn.data.model.PlacedPesebreFigure3D
import com.example.novena_lyn.data.model.PlacedTreeItem3D
import com.example.novena_lyn.data.model.Tree3DConfig
import com.example.novena_lyn.data.model.TreeItemType
import com.example.novena_lyn.data.model.Vector3D
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

data class Projected2D(
    val screenX: Float,
    val screenY: Float,
    val depthZ: Float,
    val scaleFactor: Float
)

class Camera3D(
    var yaw: Float = 0f,
    var pitch: Float = 0.2f,
    var distance: Float = 600f,
    var fov: Float = 500f
) {
    fun project(point: Vector3D, centerX: Float, centerY: Float): Projected2D? {
        val p1 = point.rotateY(yaw)
        val p2 = p1.rotateX(pitch)

        val camZ = p2.z + distance
        if (camZ <= 10f) return null

        val factor = fov / camZ
        val sx = centerX + p2.x * factor
        val sy = centerY - p2.y * factor

        return Projected2D(screenX = sx, screenY = sy, depthZ = camZ, scaleFactor = factor)
    }
}

abstract class Renderable3D(val depth: Float) : Comparable<Renderable3D> {
    override fun compareTo(other: Renderable3D): Int = other.depth.compareTo(this.depth) // Farthest first
    abstract fun render(drawScope: DrawScope)
}

private fun offsetDistance(a: Offset, b: Offset): Float = hypot(a.x - b.x, a.y - b.y)

@Composable
fun TreeViewport3D(
    modifier: Modifier = Modifier,
    treeConfig: Tree3DConfig,
    items: List<PlacedTreeItem3D>,
    selectedItemId: String?,
    onSelectItem: (String?) -> Unit,
    yawAngle: Float,
    pitchAngle: Float,
    zoomFactor: Float,
    onOrbitChange: (Float, Float) -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "tree_anim")
    val twinklePulse by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = if (treeConfig.lightsAnimationMode == "INTERMITENTE") 400 else 900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "twinkle"
    )

    val camera = remember { Camera3D() }
    camera.yaw = yawAngle
    camera.pitch = pitchAngle
    camera.distance = 620f / zoomFactor.coerceIn(0.5f, 2.0f)

    var lastProjectedItems by remember { mutableStateOf<List<Pair<String, Offset>>>(emptyList()) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures { tapOffset ->
                    val hitRadius = 45f
                    val hit = lastProjectedItems.minByOrNull { pair ->
                        offsetDistance(pair.second, tapOffset)
                    }
                    if (hit != null && offsetDistance(hit.second, tapOffset) < hitRadius) {
                        onSelectItem(hit.first)
                    } else {
                        onSelectItem(null)
                    }
                }
            }
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    val newYaw = (camera.yaw + dragAmount.x * 0.009f) % (2f * PI.toFloat())
                    val newPitch = (camera.pitch - dragAmount.y * 0.007f).coerceIn(-0.4f, 0.7f)
                    onOrbitChange(newYaw, newPitch)
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val centerX = size.width / 2f
            val centerY = size.height / 2f + 50f

            val renderList = mutableListOf<Renderable3D>()
            val projectedHitMap = mutableListOf<Pair<String, Offset>>()

            // 1. Tronco del Árbol (Base cilíndrica)
            val trunkTop = camera.project(Vector3D(0f, -140f, 0f), centerX, centerY)
            val trunkBottom = camera.project(Vector3D(0f, -220f, 0f), centerX, centerY)
            if (trunkTop != null && trunkBottom != null) {
                renderList.add(object : Renderable3D(trunkTop.depthZ + 5f) {
                    override fun render(drawScope: DrawScope) {
                        val trunkWidth = 28f * trunkTop.scaleFactor
                        drawScope.drawRect(
                            brush = Brush.horizontalGradient(
                                listOf(Color(0xFF3E2211), Color(0xFF6B3E1E), Color(0xFF2C1609))
                            ),
                            topLeft = Offset(trunkTop.screenX - trunkWidth / 2f, trunkTop.screenY),
                            size = androidx.compose.ui.geometry.Size(trunkWidth, trunkBottom.screenY - trunkTop.screenY)
                        )
                    }
                })
            }

            // 2. Capas de Follaje de Pino en 3D
            val layers = treeConfig.branchLayers
            val totalHeight = 320f * treeConfig.heightScale
            val baseRadius = 150f * treeConfig.widthScale

            for (i in 0 until layers) {
                val layerProgress = i.toFloat() / layers.toFloat()
                val yBottom = -140f + layerProgress * (totalHeight * 0.9f)
                val yTop = yBottom + (totalHeight / layers) * 1.25f

                val radius = baseRadius * (1f - layerProgress * 0.75f)

                val projCenter = camera.project(Vector3D(0f, (yBottom + yTop) / 2f, 0f), centerX, centerY)
                if (projCenter != null) {
                    renderList.add(object : Renderable3D(projCenter.depthZ) {
                        override fun render(drawScope: DrawScope) {
                            drawTreeTier(
                                drawScope = drawScope,
                                camera = camera,
                                centerX = centerX,
                                centerY = centerY,
                                yTop = yTop,
                                yBottom = yBottom,
                                radius = radius,
                                foliageColor = Color(treeConfig.foliageColor),
                                snowAmount = treeConfig.snowCoverage
                            )
                        }
                    })
                }
            }

            // 3. Guirnalda de Luces en Espiral 3D
            if (treeConfig.lightsEnabled) {
                val numBulbs = 28
                for (b in 0 until numBulbs) {
                    val t = b.toFloat() / numBulbs.toFloat()
                    val angle = t * 6f * PI.toFloat()
                    val bulbY = -130f + t * (totalHeight * 0.95f)
                    val r = (baseRadius * (1f - t * 0.78f) + 6f)
                    val pos = Vector3D(r * cos(angle), bulbY, r * sin(angle))

                    val projBulb = camera.project(pos, centerX, centerY)
                    if (projBulb != null) {
                        renderList.add(object : Renderable3D(projBulb.depthZ - 1f) {
                            override fun render(drawScope: DrawScope) {
                                val bulbColor = getBulbColor(treeConfig.lightsColorMode, b)
                                val intensity = treeConfig.lightsIntensity * (if (treeConfig.lightsAnimationMode == "FIJAS") 1f else twinklePulse)
                                drawScope.drawCircle(
                                    color = bulbColor.copy(alpha = 0.35f * intensity),
                                    radius = 12f * projBulb.scaleFactor,
                                    center = Offset(projBulb.screenX, projBulb.screenY)
                                )
                                drawScope.drawCircle(
                                    color = bulbColor.copy(alpha = intensity.coerceIn(0.5f, 1f)),
                                    radius = 5.5f * projBulb.scaleFactor,
                                    center = Offset(projBulb.screenX, projBulb.screenY)
                                )
                            }
                        })
                    }
                }
            }

            // 4. Objetos y Adornos 3D Decorados
            for (item in items) {
                val proj = camera.project(item.position, centerX, centerY)
                if (proj != null) {
                    projectedHitMap.add(item.id to Offset(proj.screenX, proj.screenY))
                    val isSelected = (item.id == selectedItemId)

                    renderList.add(object : Renderable3D(proj.depthZ - 2f) {
                        override fun render(drawScope: DrawScope) {
                            renderTreeOrnament3D(
                                drawScope = drawScope,
                                item = item,
                                proj = proj,
                                isSelected = isSelected,
                                twinkle = twinklePulse
                            )
                        }
                    })
                }
            }

            renderList.sort()
            for (renderable in renderList) {
                renderable.render(this)
            }

            lastProjectedItems = projectedHitMap
        }
    }
}

private fun drawTreeTier(
    drawScope: DrawScope,
    camera: Camera3D,
    centerX: Float,
    centerY: Float,
    yTop: Float,
    yBottom: Float,
    radius: Float,
    foliageColor: Color,
    snowAmount: Float
) {
    val segments = 12
    val bottomPoints = mutableListOf<Projected2D>()
    val topPoint = camera.project(Vector3D(0f, yTop, 0f), centerX, centerY) ?: return

    for (s in 0..segments) {
        val angle = (s.toFloat() / segments.toFloat()) * 2f * PI.toFloat()
        val x = radius * cos(angle)
        val z = radius * sin(angle)
        val p = camera.project(Vector3D(x, yBottom, z), centerX, centerY)
        if (p != null) bottomPoints.add(p)
    }

    if (bottomPoints.size < 3) return

    val path = Path()
    path.moveTo(topPoint.screenX, topPoint.screenY)
    for (bp in bottomPoints) {
        path.lineTo(bp.screenX, bp.screenY)
    }
    path.close()

    val shadeBrush = Brush.verticalGradient(
        colors = listOf(
            foliageColor.copy(red = (foliageColor.red * 1.3f).coerceAtMost(1f), green = (foliageColor.green * 1.3f).coerceAtMost(1f)),
            foliageColor,
            foliageColor.copy(red = foliageColor.red * 0.65f, green = foliageColor.green * 0.65f, blue = foliageColor.blue * 0.65f)
        ),
        startY = topPoint.screenY,
        endY = bottomPoints.maxOf { it.screenY }
    )
    drawScope.drawPath(path, brush = shadeBrush, style = Fill)

    if (snowAmount > 0.05f) {
        for (i in 0 until bottomPoints.size - 1) {
            val p1 = bottomPoints[i]
            val p2 = bottomPoints[i + 1]
            drawScope.drawLine(
                color = Color.White.copy(alpha = snowAmount.coerceIn(0.4f, 0.95f)),
                start = Offset(p1.screenX, p1.screenY),
                end = Offset(p2.screenX, p2.screenY),
                strokeWidth = 5f * topPoint.scaleFactor * snowAmount
            )
        }
    }
}

private fun renderTreeOrnament3D(
    drawScope: DrawScope,
    item: PlacedTreeItem3D,
    proj: Projected2D,
    isSelected: Boolean,
    twinkle: Float
) {
    val sizePx = 18f * item.scale * proj.scaleFactor
    val baseColor = Color(item.color)

    if (isSelected) {
        drawScope.drawCircle(
            color = Color(0xFF00E5FF).copy(alpha = 0.5f),
            radius = sizePx * 1.55f,
            center = Offset(proj.screenX, proj.screenY),
            style = Stroke(width = 3.5f)
        )
    }

    when (item.type) {
        TreeItemType.ESFERA -> {
            drawSphereWithMaterial(drawScope, proj, sizePx, baseColor, item.material, twinkle)
        }
        TreeItemType.ESTRELLA_PUNTA -> {
            drawStarTopper(drawScope, proj, sizePx * 1.4f, baseColor, twinkle)
        }
        TreeItemType.CAMPANA -> {
            drawBell(drawScope, proj, sizePx, baseColor)
        }
        TreeItemType.BASTON -> {
            drawCandyCane(drawScope, proj, sizePx)
        }
        TreeItemType.MONO -> {
            drawFestiveBow(drawScope, proj, sizePx, baseColor)
        }
        TreeItemType.COPO_NIEVE -> {
            drawSnowflake(drawScope, proj, sizePx, twinkle)
        }
        TreeItemType.REGALO -> {
            drawGiftBox(drawScope, proj, sizePx * 1.3f, baseColor)
        }
        TreeItemType.OSITO -> {
            drawTeddyBear(drawScope, proj, sizePx * 1.2f)
        }
        else -> {
            drawSphereWithMaterial(drawScope, proj, sizePx, baseColor, item.material, twinkle)
        }
    }
}

private fun drawSphereWithMaterial(
    drawScope: DrawScope,
    proj: Projected2D,
    radius: Float,
    baseColor: Color,
    material: OrnamentMaterial,
    twinkle: Float
) {
    val center = Offset(proj.screenX, proj.screenY)
    val highlightOffset = Offset(center.x - radius * 0.35f, center.y - radius * 0.35f)

    val bodyBrush = Brush.radialGradient(
        colors = when (material) {
            OrnamentMaterial.METALICO -> listOf(
                Color.White.copy(alpha = 0.9f),
                baseColor,
                baseColor.copy(red = baseColor.red * 0.5f, green = baseColor.green * 0.5f, blue = baseColor.blue * 0.5f),
                Color(0xFF1A1A1A)
            )
            OrnamentMaterial.TRANSPARENTE -> listOf(
                baseColor.copy(alpha = 0.3f),
                baseColor.copy(alpha = 0.65f),
                Color.White.copy(alpha = 0.8f)
            )
            OrnamentMaterial.MATE -> listOf(
                baseColor.copy(red = (baseColor.red * 1.1f).coerceAtMost(1f)),
                baseColor,
                baseColor.copy(red = baseColor.red * 0.7f, green = baseColor.green * 0.7f, blue = baseColor.blue * 0.7f)
            )
            else -> listOf(
                Color.White.copy(alpha = 0.85f),
                baseColor,
                baseColor.copy(red = baseColor.red * 0.6f, green = baseColor.green * 0.6f, blue = baseColor.blue * 0.6f)
            )
        },
        center = highlightOffset,
        radius = radius * 1.1f
    )

    drawScope.drawCircle(brush = bodyBrush, radius = radius, center = center)

    if (material != OrnamentMaterial.MATE) {
        val spotRadius = radius * (if (material == OrnamentMaterial.METALICO) 0.22f else 0.3f)
        drawScope.drawCircle(
            color = Color.White.copy(alpha = material.specular),
            radius = spotRadius,
            center = highlightOffset
        )
    }

    if (material.isGlitter) {
        for (i in 0..4) {
            val angle = i * 1.25f
            val gx = center.x + radius * 0.5f * cos(angle)
            val gy = center.y + radius * 0.5f * sin(angle)
            drawScope.drawCircle(
                color = Color.White.copy(alpha = twinkle * 0.9f),
                radius = 2.2f,
                center = Offset(gx, gy)
            )
        }
    }
}

private fun drawStarTopper(drawScope: DrawScope, proj: Projected2D, size: Float, color: Color, glow: Float) {
    val center = Offset(proj.screenX, proj.screenY)
    drawScope.drawCircle(
        color = Color(0xFFFFD700).copy(alpha = 0.45f * glow),
        radius = size * 1.4f,
        center = center
    )

    val path = Path()
    val points = 5
    val outerR = size
    val innerR = size * 0.42f
    for (i in 0 until points * 2) {
        val r = if (i % 2 == 0) outerR else innerR
        val angle = i * (PI.toFloat() / points.toFloat()) - PI.toFloat() / 2f
        val x = center.x + r * cos(angle)
        val y = center.y + r * sin(angle)
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawScope.drawPath(path, brush = Brush.radialGradient(listOf(Color(0xFFFFF7C2), color, Color(0xFFD48B00)), center = center, radius = size))
}

private fun drawBell(drawScope: DrawScope, proj: Projected2D, size: Float, color: Color) {
    val cx = proj.screenX
    val cy = proj.screenY
    val path = Path().apply {
        moveTo(cx - size * 0.2f, cy - size * 0.6f)
        lineTo(cx + size * 0.2f, cy - size * 0.6f)
        lineTo(cx + size * 0.5f, cy + size * 0.4f)
        lineTo(cx - size * 0.5f, cy + size * 0.4f)
        close()
    }
    drawScope.drawPath(path, color = color)
    drawScope.drawCircle(color = Color(0xFFFFD700), radius = size * 0.2f, center = Offset(cx, cy + size * 0.45f))
}

private fun drawCandyCane(drawScope: DrawScope, proj: Projected2D, size: Float) {
    val cx = proj.screenX
    val cy = proj.screenY
    val strokeW = size * 0.32f
    val path = Path().apply {
        moveTo(cx, cy + size * 0.6f)
        lineTo(cx, cy - size * 0.2f)
        arcTo(
            rect = androidx.compose.ui.geometry.Rect(cx - size * 0.5f, cy - size * 0.6f, cx + size * 0.2f, cy + size * 0.1f),
            startAngleDegrees = 0f,
            sweepAngleDegrees = -180f,
            forceMoveTo = false
        )
    }
    drawScope.drawPath(path, color = Color.White, style = Stroke(width = strokeW))
    drawScope.drawPath(path, color = Color(0xFFC8102E), style = Stroke(width = strokeW, pathEffect = androidx.compose.ui.graphics.PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)))
}

private fun drawFestiveBow(drawScope: DrawScope, proj: Projected2D, size: Float, color: Color) {
    val cx = proj.screenX
    val cy = proj.screenY
    val leftLoop = Path().apply {
        moveTo(cx, cy)
        lineTo(cx - size * 0.7f, cy - size * 0.4f)
        lineTo(cx - size * 0.7f, cy + size * 0.4f)
        close()
    }
    val rightLoop = Path().apply {
        moveTo(cx, cy)
        lineTo(cx + size * 0.7f, cy - size * 0.4f)
        lineTo(cx + size * 0.7f, cy + size * 0.4f)
        close()
    }
    drawScope.drawPath(leftLoop, color = color)
    drawScope.drawPath(rightLoop, color = color)
    drawScope.drawCircle(color = Color(0xFFFFD700), radius = size * 0.25f, center = Offset(cx, cy))
}

private fun drawSnowflake(drawScope: DrawScope, proj: Projected2D, size: Float, glow: Float) {
    val cx = proj.screenX
    val cy = proj.screenY
    for (i in 0 until 6) {
        val angle = i * (PI.toFloat() / 3f)
        val ex = cx + size * cos(angle)
        val ey = cy + size * sin(angle)
        drawScope.drawLine(
            color = Color.White.copy(alpha = glow),
            start = Offset(cx, cy),
            end = Offset(ex, ey),
            strokeWidth = 2.5f
        )
    }
}

private fun drawGiftBox(drawScope: DrawScope, proj: Projected2D, size: Float, color: Color) {
    val cx = proj.screenX
    val cy = proj.screenY
    val rect = androidx.compose.ui.geometry.Rect(cx - size * 0.5f, cy - size * 0.5f, cx + size * 0.5f, cy + size * 0.5f)
    drawScope.drawRect(color = color, topLeft = rect.topLeft, size = rect.size)
    drawScope.drawLine(color = Color(0xFFFFD700), start = Offset(rect.left, cy), end = Offset(rect.right, cy), strokeWidth = size * 0.2f)
    drawScope.drawLine(color = Color(0xFFFFD700), start = Offset(cx, rect.top), end = Offset(cx, rect.bottom), strokeWidth = size * 0.2f)
}

private fun drawTeddyBear(drawScope: DrawScope, proj: Projected2D, size: Float) {
    val cx = proj.screenX
    val cy = proj.screenY
    val fur = Color(0xFF8B5A2B)
    drawScope.drawCircle(color = fur, radius = size * 0.45f, center = Offset(cx, cy + size * 0.2f))
    drawScope.drawCircle(color = fur, radius = size * 0.35f, center = Offset(cx, cy - size * 0.35f))
    drawScope.drawCircle(color = fur, radius = size * 0.15f, center = Offset(cx - size * 0.3f, cy - size * 0.6f))
    drawScope.drawCircle(color = fur, radius = size * 0.15f, center = Offset(cx + size * 0.3f, cy - size * 0.6f))
}

private fun getBulbColor(mode: String, index: Int): Color {
    return when (mode) {
        "CALIDAS" -> Color(0xFFFFD275)
        "BLANCAS" -> Color(0xFFF0F8FF)
        "ROJAS" -> Color(0xFFFF2E2E)
        "AZULES" -> Color(0xFF3399FF)
        "VERDES" -> Color(0xFF00E676)
        else -> { // MULTICOLOR
            when (index % 5) {
                0 -> Color(0xFFFF2E2E)
                1 -> Color(0xFFFFD700)
                2 -> Color(0xFF3399FF)
                3 -> Color(0xFF00E676)
                else -> Color(0xFFFF69B4)
            }
        }
    }
}

// -------------------------------------------------------------
// PESEBRE 3D VIEWPORT
// -------------------------------------------------------------

@Composable
fun PesebreViewport3D(
    modifier: Modifier = Modifier,
    pesebreConfig: Pesebre3DConfig,
    figures: List<PlacedPesebreFigure3D>,
    selectedFigureId: String?,
    onSelectFigure: (String?) -> Unit,
    yawAngle: Float,
    pitchAngle: Float,
    zoomFactor: Float,
    onOrbitChange: (Float, Float) -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "star_pulse")
    val starGlow by infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.3f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "star_glow"
    )

    val camera = remember { Camera3D() }
    camera.yaw = yawAngle
    camera.pitch = pitchAngle
    camera.distance = 640f / zoomFactor.coerceIn(0.5f, 2.0f)

    var lastProjectedFigures by remember { mutableStateOf<List<Pair<String, Offset>>>(emptyList()) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures { tapOffset ->
                    val hitRadius = 50f
                    val hit = lastProjectedFigures.minByOrNull { pair ->
                        offsetDistance(pair.second, tapOffset)
                    }
                    if (hit != null && offsetDistance(hit.second, tapOffset) < hitRadius) {
                        onSelectFigure(hit.first)
                    } else {
                        onSelectFigure(null)
                    }
                }
            }
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    val newYaw = (camera.yaw + dragAmount.x * 0.009f) % (2f * PI.toFloat())
                    val newPitch = (camera.pitch - dragAmount.y * 0.007f).coerceIn(-0.3f, 0.65f)
                    onOrbitChange(newYaw, newPitch)
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val centerX = size.width / 2f
            val centerY = size.height / 2f + 40f

            val renderList = mutableListOf<Renderable3D>()
            val projectedHitMap = mutableListOf<Pair<String, Offset>>()

            // 1. Suelo del Pesebre 3D
            val groundCorners = listOf(
                Vector3D(-260f, -120f, -220f),
                Vector3D(260f, -120f, -220f),
                Vector3D(300f, -120f, 240f),
                Vector3D(-300f, -120f, 240f)
            )
            val projGround = groundCorners.mapNotNull { camera.project(it, centerX, centerY) }
            if (projGround.size == 4) {
                renderList.add(object : Renderable3D(2000f) {
                    override fun render(drawScope: DrawScope) {
                        val path = Path().apply {
                            moveTo(projGround[0].screenX, projGround[0].screenY)
                            lineTo(projGround[1].screenX, projGround[1].screenY)
                            lineTo(projGround[2].screenX, projGround[2].screenY)
                            lineTo(projGround[3].screenX, projGround[3].screenY)
                            close()
                        }
                        val groundColor = when (pesebreConfig.groundTexture) {
                            "MUSGO_VERDE" -> Color(0xFF2E6334)
                            "ARENA" -> Color(0xFFD4A373)
                            "PIEDRAS" -> Color(0xFF6C757D)
                            else -> Color(0xFF8B6B46)
                        }
                        drawScope.drawPath(path, color = groundColor)
                    }
                })
            }

            // 2. Río / Fuente de Agua 3D
            if (pesebreConfig.hasRiver) {
                val riverP1 = camera.project(Vector3D(-240f, -118f, -200f), centerX, centerY)
                val riverP2 = camera.project(Vector3D(240f, -118f, 200f), centerX, centerY)
                if (riverP1 != null && riverP2 != null) {
                    renderList.add(object : Renderable3D(1800f) {
                        override fun render(drawScope: DrawScope) {
                            drawScope.drawLine(
                                color = Color(0xFF00B4D8).copy(alpha = 0.85f),
                                start = Offset(riverP1.screenX, riverP1.screenY),
                                end = Offset(riverP2.screenX, riverP2.screenY),
                                strokeWidth = 18f * riverP1.scaleFactor
                            )
                        }
                    })
                }
            }

            // 3. Choza / Establo 3D
            renderStableStructure(renderList, camera, centerX, centerY, pesebreConfig)

            // 4. Estrella de Belén
            if (pesebreConfig.starOfBethlehemEnabled) {
                val starPos = Vector3D(0f, 260f, -80f)
                val starProj = camera.project(starPos, centerX, centerY)
                if (starProj != null) {
                    renderList.add(object : Renderable3D(starProj.depthZ - 10f) {
                        override fun render(drawScope: DrawScope) {
                            drawStarTopper(drawScope, starProj, 38f * starGlow, Color(0xFFFFD700), starGlow)
                            drawScope.drawLine(
                                brush = Brush.verticalGradient(listOf(Color(0xFFFFD700).copy(alpha = 0.6f * starGlow), Color.Transparent)),
                                start = Offset(starProj.screenX, starProj.screenY),
                                end = Offset(starProj.screenX, starProj.screenY + 120f),
                                strokeWidth = 5f
                            )
                        }
                    })
                }
            }

            // 5. Figuras del Pesebre en 3D
            for (figure in figures) {
                val proj = camera.project(figure.position, centerX, centerY)
                if (proj != null) {
                    projectedHitMap.add(figure.id to Offset(proj.screenX, proj.screenY))
                    val isSelected = (figure.id == selectedFigureId)

                    renderList.add(object : Renderable3D(proj.depthZ - 1f) {
                        override fun render(drawScope: DrawScope) {
                            renderPesebreFigure3D(
                                drawScope = drawScope,
                                figure = figure,
                                proj = proj,
                                isSelected = isSelected
                            )
                        }
                    })
                }
            }

            renderList.sort()
            for (item in renderList) {
                item.render(this)
            }

            lastProjectedFigures = projectedHitMap
        }
    }
}

private fun renderStableStructure(
    renderList: MutableList<Renderable3D>,
    camera: Camera3D,
    centerX: Float,
    centerY: Float,
    config: Pesebre3DConfig
) {
    val stablePos = Vector3D(0f, 0f, -60f)
    val projCenter = camera.project(stablePos, centerX, centerY) ?: return

    renderList.add(object : Renderable3D(projCenter.depthZ + 15f) {
        override fun render(drawScope: DrawScope) {
            val scale = projCenter.scaleFactor
            val cx = projCenter.screenX
            val cy = projCenter.screenY

            // 1. Pared de fondo rústica con tablones de madera
            val wallColor = Color(config.wallColor)
            val darkWall = Color(0xFF4A3525)
            drawScope.drawRect(
                brush = Brush.verticalGradient(listOf(wallColor.copy(alpha = 0.85f), darkWall)),
                topLeft = Offset(cx - 120f * scale, cy - 85f * scale),
                size = androidx.compose.ui.geometry.Size(240f * scale, 130f * scale)
            )

            // Líneas de tablones de madera horizontales
            for (i in 0..4) {
                val yLine = (cy - 75f * scale) + i * 24f * scale
                drawScope.drawLine(
                    color = Color(0xFF2E1C0C).copy(alpha = 0.45f),
                    start = Offset(cx - 118f * scale, yLine),
                    end = Offset(cx + 118f * scale, yLine),
                    strokeWidth = 2f * scale
                )
            }

            // 2. Pilares de troncos de madera rústicos con textura
            val woodPillar = Color(0xFF5D4037)
            val woodHighlight = Color(0xFF8D6E63)
            val pilarW = 16f * scale
            val pilarH = 140f * scale
            // Pilar izquierdo
            drawScope.drawRect(color = woodPillar, topLeft = Offset(cx - 110f * scale, cy - 80f * scale), size = androidx.compose.ui.geometry.Size(pilarW, pilarH))
            drawScope.drawLine(color = woodHighlight, start = Offset(cx - 106f * scale, cy - 80f * scale), end = Offset(cx - 106f * scale, cy + 60f * scale), strokeWidth = 3f * scale)
            // Pilar derecho
            drawScope.drawRect(color = woodPillar, topLeft = Offset(cx + 94f * scale, cy - 80f * scale), size = androidx.compose.ui.geometry.Size(pilarW, pilarH))
            drawScope.drawLine(color = woodHighlight, start = Offset(cx + 98f * scale, cy - 80f * scale), end = Offset(cx + 98f * scale, cy + 60f * scale), strokeWidth = 3f * scale)
            // Viga horizontal superior
            drawScope.drawRect(color = woodPillar, topLeft = Offset(cx - 120f * scale, cy - 90f * scale), size = androidx.compose.ui.geometry.Size(240f * scale, 14f * scale))

            // 3. Techo a dos aguas con paja rústica dorada
            val roofColor = Color(config.roofColor)
            val strawColor = Color(0xFFD4A373)
            val brightStraw = Color(0xFFFFD54F)

            val roofPath = Path().apply {
                moveTo(cx, cy - 165f * scale)
                lineTo(cx - 145f * scale, cy - 80f * scale)
                lineTo(cx + 145f * scale, cy - 80f * scale)
                close()
            }
            drawScope.drawPath(roofPath, color = roofColor)

            // Flecos de paja y heno colgando de las vigas del techo
            for (i in -12..12) {
                val fx = cx + i * 11f * scale
                val fy = cy - 80f * scale
                val length = (10f + (kotlin.math.abs(i) % 3) * 6f) * scale
                drawScope.drawLine(
                    color = if (i % 2 == 0) strawColor else brightStraw,
                    start = Offset(fx, fy),
                    end = Offset(fx + (i % 3) * 2f * scale, fy + length),
                    strokeWidth = 2.5f * scale
                )
            }

            // 4. Farol rústico colgante con iluminación cálida de Navidad
            if (config.lanternLightEnabled) {
                val lanternX = cx
                val lanternY = cy - 65f * scale
                drawScope.drawLine(color = Color(0xFF2E1C0C), start = Offset(cx, cy - 90f * scale), end = Offset(lanternX, lanternY), strokeWidth = 2f)
                drawScope.drawRect(color = Color(0xFF1A1A1A), topLeft = Offset(lanternX - 6f * scale, lanternY), size = androidx.compose.ui.geometry.Size(12f * scale, 14f * scale))
                drawScope.drawRect(color = Color(0xFFFFD54F), topLeft = Offset(lanternX - 4f * scale, lanternY + 2f * scale), size = androidx.compose.ui.geometry.Size(8f * scale, 10f * scale))

                drawScope.drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color(0xFFFFAA00).copy(alpha = 0.5f), Color(0xFFFF8800).copy(alpha = 0.2f), Color.Transparent),
                        center = Offset(lanternX, lanternY + 7f * scale),
                        radius = 120f * scale
                    ),
                    radius = 120f * scale,
                    center = Offset(lanternX, lanternY + 7f * scale)
                )
            }
        }
    })
}

private fun renderPesebreFigure3D(
    drawScope: DrawScope,
    figure: PlacedPesebreFigure3D,
    proj: Projected2D,
    isSelected: Boolean
) {
    val sizePx = 28f * figure.scale * proj.scaleFactor
    val cx = proj.screenX
    val cy = proj.screenY

    // Sombra suave en el suelo
    drawScope.drawOval(
        color = Color.Black.copy(alpha = 0.35f),
        topLeft = Offset(cx - sizePx * 0.75f, cy + sizePx * 0.5f),
        size = androidx.compose.ui.geometry.Size(sizePx * 1.5f, sizePx * 0.45f)
    )

    // Aro de selección interactivo
    if (isSelected) {
        drawScope.drawOval(
            color = Color(0xFF00E5FF),
            topLeft = Offset(cx - sizePx * 0.9f, cy + sizePx * 0.45f),
            size = androidx.compose.ui.geometry.Size(sizePx * 1.8f, sizePx * 0.6f),
            style = Stroke(width = 3.5f)
        )
    }

    val tint = figure.tintColor?.let { Color(it) }

    when (figure.type) {
        PesebreFigureType.NINO_JESUS -> drawRealisticNinoJesus(drawScope, cx, cy, sizePx)
        PesebreFigureType.VIRGEN_MARIA -> drawRealisticVirgenMaria(drawScope, cx, cy, sizePx, tint)
        PesebreFigureType.SAN_JOSE -> drawRealisticSanJose(drawScope, cx, cy, sizePx, tint)
        PesebreFigureType.ANGEL -> drawRealisticAngel(drawScope, cx, cy, sizePx)
        PesebreFigureType.REY_MELCHOR -> drawRealisticReyMago(drawScope, cx, cy, sizePx, figure.type, tint)
        PesebreFigureType.REY_GASPAR -> drawRealisticReyMago(drawScope, cx, cy, sizePx, figure.type, tint)
        PesebreFigureType.REY_BALTAZAR -> drawRealisticReyMago(drawScope, cx, cy, sizePx, figure.type, tint)
        PesebreFigureType.PASTOR -> drawRealisticPastor(drawScope, cx, cy, sizePx, tint)
        PesebreFigureType.OVEJA -> drawRealisticOveja(drawScope, cx, cy, sizePx)
        PesebreFigureType.BUEY -> drawRealisticBuey(drawScope, cx, cy, sizePx)
        PesebreFigureType.MULA -> drawRealisticMula(drawScope, cx, cy, sizePx)
        PesebreFigureType.CAMELLO -> drawRealisticCamello(drawScope, cx, cy, sizePx)
        PesebreFigureType.PALMERA -> drawRealisticPalmera(drawScope, cx, cy, sizePx)
        PesebreFigureType.FOGATA -> drawRealisticFogata(drawScope, cx, cy, sizePx)
        PesebreFigureType.POZO_AGUA -> drawRealisticPozo(drawScope, cx, cy, sizePx)
        PesebreFigureType.CASITA_BELEN -> drawRealisticCasitaBelen(drawScope, cx, cy, sizePx)
        PesebreFigureType.PUENTE_RIO -> drawRealisticPuente(drawScope, cx, cy, sizePx)
        PesebreFigureType.CUNA_HENO -> drawRealisticCunaHeno(drawScope, cx, cy, sizePx)
        PesebreFigureType.ESTRELLA_BELEN -> drawStarTopper(drawScope, proj, sizePx * 1.3f, Color(0xFFFFD700), 1.2f)
        PesebreFigureType.CHOZA_ESTABLO -> {
            val w = sizePx * 2.2f
            val h = sizePx * 1.8f
            drawScope.drawRect(color = Color(0xFF8B5A2B), topLeft = Offset(cx - w / 2, cy - h / 2), size = androidx.compose.ui.geometry.Size(w, h))
            val roofP = Path().apply {
                moveTo(cx, cy - h)
                lineTo(cx - w * 0.65f, cy - h * 0.45f)
                lineTo(cx + w * 0.65f, cy - h * 0.45f)
                close()
            }
            drawScope.drawPath(roofP, color = Color(0xFFD4A373))
        }
    }
}

private fun drawRealisticNinoJesus(drawScope: DrawScope, cx: Float, cy: Float, size: Float) {
    val cribW = size * 1.4f
    val cribH = size * 0.75f
    val cribRect = androidx.compose.ui.geometry.Rect(cx - cribW * 0.5f, cy - cribH * 0.2f, cx + cribW * 0.5f, cy + cribH * 0.8f)

    // Cuna de madera rústica
    drawScope.drawRoundRect(
        color = Color(0xFF6D4C41),
        topLeft = cribRect.topLeft,
        size = cribRect.size,
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f)
    )
    drawScope.drawLine(color = Color(0xFF4E342E), start = Offset(cribRect.left + 4f, cribRect.bottom), end = Offset(cribRect.left - 4f, cribRect.bottom + 8f), strokeWidth = 3f)
    drawScope.drawLine(color = Color(0xFF4E342E), start = Offset(cribRect.right - 4f, cribRect.bottom), end = Offset(cribRect.right + 4f, cribRect.bottom + 8f), strokeWidth = 3f)

    // Heno y paja dorada
    val strawColors = listOf(Color(0xFFFFD54F), Color(0xFFFFC107), Color(0xFFFFE082))
    for (i in -4..4) {
        val sx = cx + i * (cribW * 0.11f)
        val sy = cribRect.top + 4f
        drawScope.drawLine(
            color = strawColors[(i + 4) % strawColors.size],
            start = Offset(sx, sy),
            end = Offset(sx + (i % 2) * 5f, sy - (6f + (kotlin.math.abs(i) % 3) * 4f)),
            strokeWidth = 2.2f
        )
    }

    // Manta blanca envuelta
    drawScope.drawOval(
        color = Color(0xFFFFFFFF),
        topLeft = Offset(cx - size * 0.45f, cy - size * 0.15f),
        size = androidx.compose.ui.geometry.Size(size * 0.9f, size * 0.55f)
    )
    drawScope.drawOval(
        color = Color(0xFFE0E0E0),
        topLeft = Offset(cx - size * 0.4f, cy - size * 0.1f),
        size = androidx.compose.ui.geometry.Size(size * 0.8f, size * 0.45f),
        style = Stroke(width = 1.5f)
    )

    // Cabecita del Niño Jesús
    val headRadius = size * 0.28f
    val headCenter = Offset(cx - size * 0.25f, cy - size * 0.1f)
    drawScope.drawCircle(color = Color(0xFFFFCC80), radius = headRadius, center = headCenter)
    drawScope.drawCircle(color = Color(0xFFFF8A80).copy(alpha = 0.6f), radius = headRadius * 0.35f, center = Offset(headCenter.x, headCenter.y + headRadius * 0.2f))

    // Halo Divino Dorado
    drawScope.drawCircle(
        color = Color(0xFFFFD700).copy(alpha = 0.35f),
        radius = headRadius * 1.8f,
        center = headCenter
    )
    drawScope.drawCircle(
        color = Color(0xFFFFD700),
        radius = headRadius * 1.35f,
        center = headCenter,
        style = Stroke(width = 2.5f)
    )
}

private fun drawRealisticVirgenMaria(drawScope: DrawScope, cx: Float, cy: Float, size: Float, tintColor: Color?) {
    val mantleColor = tintColor ?: Color(0xFF1E88E5)
    val tunicColor = Color(0xFFFFFDE7)

    // Manto azul (silueta de rodillas en campana)
    val bodyPath = Path().apply {
        moveTo(cx, cy - size * 0.6f)
        lineTo(cx - size * 0.55f, cy + size * 0.75f)
        lineTo(cx + size * 0.55f, cy + size * 0.75f)
        close()
    }
    drawScope.drawPath(bodyPath, brush = Brush.verticalGradient(listOf(mantleColor, mantleColor.copy(blue = 0.6f))))

    // Túnica blanca visible
    val chestPath = Path().apply {
        moveTo(cx, cy - size * 0.3f)
        lineTo(cx - size * 0.2f, cy + size * 0.6f)
        lineTo(cx + size * 0.2f, cy + size * 0.6f)
        close()
    }
    drawScope.drawPath(chestPath, color = tunicColor)

    // Velo sobre la cabeza
    val headCenter = Offset(cx, cy - size * 0.45f)
    drawScope.drawCircle(color = mantleColor, radius = size * 0.3f, center = headCenter)
    drawScope.drawCircle(color = Color(0xFFFFCC80), radius = size * 0.2f, center = Offset(cx, cy - size * 0.42f))

    // Manos en oración
    drawScope.drawOval(
        color = Color(0xFFFFCC80),
        topLeft = Offset(cx - size * 0.12f, cy - size * 0.05f),
        size = androidx.compose.ui.geometry.Size(size * 0.24f, size * 0.22f)
    )

    // Halo sagrado dorado
    drawScope.drawCircle(
        color = Color(0xFFFFD700).copy(alpha = 0.4f),
        radius = size * 0.38f,
        center = headCenter
    )
    drawScope.drawCircle(
        color = Color(0xFFFFD700),
        radius = size * 0.35f,
        center = headCenter,
        style = Stroke(width = 2f)
    )
}

private fun drawRealisticSanJose(drawScope: DrawScope, cx: Float, cy: Float, size: Float, tintColor: Color?) {
    val tunicColor = tintColor ?: Color(0xFF5D4037)
    val cloakColor = Color(0xFFD4A373)

    // Túnica larga marrón
    drawScope.drawRoundRect(
        color = tunicColor,
        topLeft = Offset(cx - size * 0.35f, cy - size * 0.4f),
        size = androidx.compose.ui.geometry.Size(size * 0.7f, size * 1.25f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f, 10f)
    )
    // Manto cruzado ocre
    val cloakPath = Path().apply {
        moveTo(cx - size * 0.35f, cy - size * 0.35f)
        lineTo(cx + size * 0.35f, cy + size * 0.2f)
        lineTo(cx + size * 0.25f, cy + size * 0.8f)
        lineTo(cx - size * 0.35f, cy + size * 0.4f)
        close()
    }
    drawScope.drawPath(cloakPath, color = cloakColor)

    // Cabeza y barba
    val headCenter = Offset(cx, cy - size * 0.6f)
    drawScope.drawCircle(color = Color(0xFFFFCC80), radius = size * 0.22f, center = headCenter)
    drawScope.drawArc(
        color = Color(0xFF3E2723),
        startAngle = 0f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(headCenter.x - size * 0.2f, headCenter.y - size * 0.05f),
        size = androidx.compose.ui.geometry.Size(size * 0.4f, size * 0.3f)
    )

    // Bastón / cayado largo con curva superior
    val staffX = cx + size * 0.4f
    drawScope.drawLine(
        color = Color(0xFF3E2723),
        start = Offset(staffX, cy - size * 0.85f),
        end = Offset(staffX, cy + size * 0.85f),
        strokeWidth = 3f
    )
    drawScope.drawArc(
        color = Color(0xFF3E2723),
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(staffX - size * 0.15f, cy - size * 0.95f),
        size = androidx.compose.ui.geometry.Size(size * 0.25f, size * 0.25f),
        style = Stroke(width = 3f)
    )

    // Halo dorado
    drawScope.drawCircle(
        color = Color(0xFFFFD700),
        radius = size * 0.35f,
        center = headCenter,
        style = Stroke(width = 2f)
    )
}

private fun drawRealisticAngel(drawScope: DrawScope, cx: Float, cy: Float, size: Float) {
    // Alas extendidas
    val leftWing = Path().apply {
        moveTo(cx, cy - size * 0.2f)
        quadraticBezierTo(cx - size * 0.9f, cy - size * 0.8f, cx - size * 0.85f, cy - size * 0.1f)
        quadraticBezierTo(cx - size * 0.5f, cy + size * 0.2f, cx, cy + size * 0.1f)
        close()
    }
    val rightWing = Path().apply {
        moveTo(cx, cy - size * 0.2f)
        quadraticBezierTo(cx + size * 0.9f, cy - size * 0.8f, cx + size * 0.85f, cy - size * 0.1f)
        quadraticBezierTo(cx + size * 0.5f, cy + size * 0.2f, cx, cy + size * 0.1f)
        close()
    }
    val wingBrush = Brush.radialGradient(listOf(Color(0xFFFFF9C4), Color(0xFFFFE082), Color(0xFFFFD700).copy(alpha = 0.4f)), center = Offset(cx, cy - size * 0.3f), radius = size * 0.9f)
    drawScope.drawPath(leftWing, brush = wingBrush)
    drawScope.drawPath(rightWing, brush = wingBrush)
    drawScope.drawPath(leftWing, color = Color(0xFFFFD700), style = Stroke(width = 1.5f))
    drawScope.drawPath(rightWing, color = Color(0xFFFFD700), style = Stroke(width = 1.5f))

    // Túnica blanca celestial
    val tunicPath = Path().apply {
        moveTo(cx, cy - size * 0.45f)
        lineTo(cx - size * 0.4f, cy + size * 0.75f)
        lineTo(cx + size * 0.4f, cy + size * 0.75f)
        close()
    }
    drawScope.drawPath(tunicPath, color = Color.White)
    drawScope.drawLine(color = Color(0xFFFFD700), start = Offset(cx - size * 0.22f, cy + size * 0.1f), end = Offset(cx + size * 0.22f, cy + size * 0.1f), strokeWidth = 3f)

    // Cabeza y halo
    val headCenter = Offset(cx, cy - size * 0.5f)
    drawScope.drawCircle(color = Color(0xFFFFD54F), radius = size * 0.23f, center = Offset(headCenter.x, headCenter.y - size * 0.05f))
    drawScope.drawCircle(color = Color(0xFFFFCC80), radius = size * 0.18f, center = headCenter)

    drawScope.drawCircle(color = Color(0xFFFFD700).copy(alpha = 0.5f), radius = size * 0.36f, center = headCenter)
    drawScope.drawCircle(color = Color(0xFFFFD700), radius = size * 0.32f, center = headCenter, style = Stroke(width = 2.5f))
}

private fun drawRealisticReyMago(drawScope: DrawScope, cx: Float, cy: Float, size: Float, type: PesebreFigureType, tintColor: Color?) {
    val (capeColor, skinColor, giftColor) = when (type) {
        PesebreFigureType.REY_MELCHOR -> Triple(tintColor ?: Color(0xFF6A1B9A), Color(0xFFFFCC80), Color(0xFFFFD700))
        PesebreFigureType.REY_GASPAR -> Triple(tintColor ?: Color(0xFFC62828), Color(0xFFFFCC80), Color(0xFFFFE082))
        else -> Triple(tintColor ?: Color(0xFF1B5E20), Color(0xFF5D4037), Color(0xFFFFCA28))
    }

    // Capa real
    val capePath = Path().apply {
        moveTo(cx, cy - size * 0.5f)
        lineTo(cx - size * 0.5f, cy + size * 0.75f)
        lineTo(cx + size * 0.5f, cy + size * 0.75f)
        close()
    }
    drawScope.drawPath(capePath, color = capeColor)
    drawScope.drawLine(color = Color(0xFFFFD700), start = Offset(cx - size * 0.5f, cy + size * 0.73f), end = Offset(cx + size * 0.5f, cy + size * 0.73f), strokeWidth = 3f)

    // Cuello de armiño
    drawScope.drawOval(
        color = Color(0xFFF5F5F5),
        topLeft = Offset(cx - size * 0.28f, cy - size * 0.42f),
        size = androidx.compose.ui.geometry.Size(size * 0.56f, size * 0.22f)
    )

    // Cabeza y barba
    val headCenter = Offset(cx, cy - size * 0.55f)
    drawScope.drawCircle(color = skinColor, radius = size * 0.2f, center = headCenter)

    if (type == PesebreFigureType.REY_MELCHOR) {
        drawScope.drawArc(color = Color(0xFFECEFF1), startAngle = 0f, sweepAngle = 180f, useCenter = true, topLeft = Offset(headCenter.x - size * 0.18f, headCenter.y - size * 0.02f), size = androidx.compose.ui.geometry.Size(size * 0.36f, size * 0.32f))
    } else if (type == PesebreFigureType.REY_GASPAR) {
        drawScope.drawArc(color = Color(0xFF4E342E), startAngle = 0f, sweepAngle = 180f, useCenter = true, topLeft = Offset(headCenter.x - size * 0.16f, headCenter.y), size = androidx.compose.ui.geometry.Size(size * 0.32f, size * 0.25f))
    }

    // Corona Real Dorada
    val crownW = size * 0.42f
    val crownPath = Path().apply {
        moveTo(cx - crownW * 0.5f, cy - size * 0.7f)
        lineTo(cx - crownW * 0.5f, cy - size * 0.88f)
        lineTo(cx - crownW * 0.25f, cy - size * 0.78f)
        lineTo(cx, cy - size * 0.92f)
        lineTo(cx + crownW * 0.25f, cy - size * 0.78f)
        lineTo(cx + crownW * 0.5f, cy - size * 0.88f)
        lineTo(cx + crownW * 0.5f, cy - size * 0.7f)
        close()
    }
    drawScope.drawPath(crownPath, color = Color(0xFFFFD700))
    drawScope.drawCircle(color = Color(0xFFE53935), radius = 2f, center = Offset(cx, cy - size * 0.78f))
    drawScope.drawCircle(color = Color(0xFF1E88E5), radius = 2f, center = Offset(cx - crownW * 0.3f, cy - size * 0.76f))
    drawScope.drawCircle(color = Color(0xFF43A047), radius = 2f, center = Offset(cx + crownW * 0.3f, cy - size * 0.76f))

    // Regalo ofrecido
    val giftRect = androidx.compose.ui.geometry.Rect(cx - size * 0.18f, cy + size * 0.05f, cx + size * 0.18f, cy + size * 0.32f)
    drawScope.drawRoundRect(color = giftColor, topLeft = giftRect.topLeft, size = giftRect.size, cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f))
    drawScope.drawCircle(color = Color(0xFFFF6F00), radius = 2.5f, center = Offset(cx, cy + size * 0.18f))
}

private fun drawRealisticPastor(drawScope: DrawScope, cx: Float, cy: Float, size: Float, tintColor: Color?) {
    val tunicColor = tintColor ?: Color(0xFF4E7040)

    // Túnica de pastor
    drawScope.drawRoundRect(
        color = tunicColor,
        topLeft = Offset(cx - size * 0.32f, cy - size * 0.35f),
        size = androidx.compose.ui.geometry.Size(size * 0.64f, size * 1.1f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(8f, 8f)
    )

    // Chaleco de piel de oveja
    drawScope.drawRoundRect(
        color = Color(0xFFEFEBE9),
        topLeft = Offset(cx - size * 0.35f, cy - size * 0.3f),
        size = androidx.compose.ui.geometry.Size(size * 0.7f, size * 0.5f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f)
    )

    // Cabeza y boina
    val headCenter = Offset(cx, cy - size * 0.55f)
    drawScope.drawCircle(color = Color(0xFFFFCC80), radius = size * 0.2f, center = headCenter)
    drawScope.drawArc(
        color = Color(0xFF6D4C41),
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(headCenter.x - size * 0.22f, headCenter.y - size * 0.22f),
        size = androidx.compose.ui.geometry.Size(size * 0.44f, size * 0.3f)
    )

    // Cayado de pastor
    val staffX = cx + size * 0.38f
    drawScope.drawLine(color = Color(0xFF4E342E), start = Offset(staffX, cy - size * 0.8f), end = Offset(staffX, cy + size * 0.75f), strokeWidth = 3f)
    drawScope.drawArc(
        color = Color(0xFF4E342E),
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(staffX - size * 0.14f, cy - size * 0.9f),
        size = androidx.compose.ui.geometry.Size(size * 0.22f, size * 0.22f),
        style = Stroke(width = 3f)
    )
}

private fun drawRealisticOveja(drawScope: DrawScope, cx: Float, cy: Float, size: Float) {
    val legColor = Color(0xFF263238)
    val legY1 = cy + size * 0.2f
    val legY2 = cy + size * 0.65f
    drawScope.drawLine(color = legColor, start = Offset(cx - size * 0.35f, legY1), end = Offset(cx - size * 0.35f, legY2), strokeWidth = 3.5f)
    drawScope.drawLine(color = legColor, start = Offset(cx - size * 0.15f, legY1), end = Offset(cx - size * 0.15f, legY2), strokeWidth = 3.5f)
    drawScope.drawLine(color = legColor, start = Offset(cx + size * 0.15f, legY1), end = Offset(cx + size * 0.15f, legY2), strokeWidth = 3.5f)
    drawScope.drawLine(color = legColor, start = Offset(cx + size * 0.35f, legY1), end = Offset(cx + size * 0.35f, legY2), strokeWidth = 3.5f)

    drawScope.drawCircle(color = Color(0xFFFAFAFA), radius = size * 0.12f, center = Offset(cx + size * 0.5f, cy))

    val woolColors = listOf(Color(0xFFFAFAFA), Color(0xFFF5F5F5), Color(0xFFEEEEEE))
    val bodyOffsets = listOf(
        Offset(cx - size * 0.25f, cy),
        Offset(cx, cy - size * 0.1f),
        Offset(cx + size * 0.25f, cy),
        Offset(cx - size * 0.15f, cy + size * 0.15f),
        Offset(cx + size * 0.15f, cy + size * 0.15f),
        Offset(cx, cy + size * 0.05f)
    )
    for (idx in bodyOffsets.indices) {
        drawScope.drawCircle(color = woolColors[idx % woolColors.size], radius = size * 0.32f, center = bodyOffsets[idx])
    }

    val headCenter = Offset(cx - size * 0.45f, cy - size * 0.12f)
    drawScope.drawOval(color = Color(0xFF37474F), topLeft = Offset(headCenter.x - size * 0.22f, headCenter.y - size * 0.22f), size = androidx.compose.ui.geometry.Size(size * 0.44f, size * 0.38f))
    drawScope.drawOval(color = Color(0xFF37474F), topLeft = Offset(headCenter.x - size * 0.25f, headCenter.y - size * 0.25f), size = androidx.compose.ui.geometry.Size(size * 0.14f, size * 0.22f))
    drawScope.drawOval(color = Color(0xFF37474F), topLeft = Offset(headCenter.x + size * 0.12f, headCenter.y - size * 0.25f), size = androidx.compose.ui.geometry.Size(size * 0.14f, size * 0.22f))
    drawScope.drawCircle(color = Color.White, radius = size * 0.14f, center = Offset(headCenter.x, headCenter.y - size * 0.14f))
}

private fun drawRealisticBuey(drawScope: DrawScope, cx: Float, cy: Float, size: Float) {
    val bueyColor = Color(0xFF6D4C41)
    val darkBuey = Color(0xFF4E342E)

    drawScope.drawRoundRect(
        color = bueyColor,
        topLeft = Offset(cx - size * 0.6f, cy - size * 0.25f),
        size = androidx.compose.ui.geometry.Size(size * 1.2f, size * 0.75f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(16f, 16f)
    )
    drawScope.drawLine(color = darkBuey, start = Offset(cx + size * 0.58f, cy), end = Offset(cx + size * 0.75f, cy + size * 0.3f), strokeWidth = 3f)

    val headCenter = Offset(cx - size * 0.45f, cy - size * 0.3f)
    drawScope.drawRoundRect(
        color = darkBuey,
        topLeft = Offset(headCenter.x - size * 0.25f, headCenter.y - size * 0.25f),
        size = androidx.compose.ui.geometry.Size(size * 0.5f, size * 0.6f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(12f, 12f)
    )
    drawScope.drawRoundRect(
        color = Color(0xFF8D6E63),
        topLeft = Offset(headCenter.x - size * 0.2f, headCenter.y + size * 0.1f),
        size = androidx.compose.ui.geometry.Size(size * 0.4f, size * 0.25f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f)
    )
    drawScope.drawCircle(color = Color(0xFF263238), radius = 2.5f, center = Offset(headCenter.x - size * 0.08f, headCenter.y + size * 0.22f))
    drawScope.drawCircle(color = Color(0xFF263238), radius = 2.5f, center = Offset(headCenter.x + size * 0.08f, headCenter.y + size * 0.22f))

    val hornColor = Color(0xFFFFF8E1)
    drawScope.drawLine(color = hornColor, start = Offset(headCenter.x - size * 0.18f, headCenter.y - size * 0.2f), end = Offset(headCenter.x - size * 0.42f, headCenter.y - size * 0.45f), strokeWidth = 3.5f)
    drawScope.drawLine(color = hornColor, start = Offset(headCenter.x + size * 0.18f, headCenter.y - size * 0.2f), end = Offset(headCenter.x + size * 0.42f, headCenter.y - size * 0.45f), strokeWidth = 3.5f)
}

private fun drawRealisticMula(drawScope: DrawScope, cx: Float, cy: Float, size: Float) {
    val muleColor = Color(0xFF78909C)
    val darkMule = Color(0xFF455A64)

    drawScope.drawRoundRect(
        color = muleColor,
        topLeft = Offset(cx - size * 0.55f, cy - size * 0.22f),
        size = androidx.compose.ui.geometry.Size(size * 1.1f, size * 0.7f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(14f, 14f)
    )

    val headCenter = Offset(cx - size * 0.4f, cy - size * 0.3f)
    drawScope.drawRoundRect(
        color = darkMule,
        topLeft = Offset(headCenter.x - size * 0.22f, headCenter.y - size * 0.22f),
        size = androidx.compose.ui.geometry.Size(size * 0.44f, size * 0.55f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f, 10f)
    )
    drawScope.drawRoundRect(
        color = Color(0xFFECEFF1),
        topLeft = Offset(headCenter.x - size * 0.18f, headCenter.y + size * 0.12f),
        size = androidx.compose.ui.geometry.Size(size * 0.36f, size * 0.22f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f)
    )

    drawScope.drawLine(color = muleColor, start = Offset(headCenter.x - size * 0.12f, headCenter.y - size * 0.2f), end = Offset(headCenter.x - size * 0.28f, headCenter.y - size * 0.65f), strokeWidth = 5f)
    drawScope.drawLine(color = muleColor, start = Offset(headCenter.x + size * 0.12f, headCenter.y - size * 0.2f), end = Offset(headCenter.x + size * 0.28f, headCenter.y - size * 0.65f), strokeWidth = 5f)
    drawScope.drawLine(color = Color(0xFF263238), start = Offset(headCenter.x, headCenter.y - size * 0.2f), end = Offset(cx - size * 0.1f, cy - size * 0.2f), strokeWidth = 3f)
}

private fun drawRealisticCamello(drawScope: DrawScope, cx: Float, cy: Float, size: Float) {
    val tanColor = Color(0xFFC79261)
    val darkTan = Color(0xFFA06D3B)

    val legY1 = cy + size * 0.2f
    val legY2 = cy + size * 0.85f
    drawScope.drawLine(color = darkTan, start = Offset(cx - size * 0.35f, legY1), end = Offset(cx - size * 0.35f, legY2), strokeWidth = 4f)
    drawScope.drawLine(color = darkTan, start = Offset(cx - size * 0.15f, legY1), end = Offset(cx - size * 0.15f, legY2), strokeWidth = 4f)
    drawScope.drawLine(color = darkTan, start = Offset(cx + size * 0.15f, legY1), end = Offset(cx + size * 0.15f, legY2), strokeWidth = 4f)
    drawScope.drawLine(color = darkTan, start = Offset(cx + size * 0.35f, legY1), end = Offset(cx + size * 0.35f, legY2), strokeWidth = 4f)

    val bodyPath = Path().apply {
        moveTo(cx - size * 0.45f, cy + size * 0.2f)
        lineTo(cx - size * 0.25f, cy - size * 0.1f)
        quadraticBezierTo(cx, cy - size * 0.55f, cx + size * 0.25f, cy - size * 0.1f)
        lineTo(cx + size * 0.45f, cy + size * 0.2f)
        close()
    }
    drawScope.drawPath(bodyPath, color = tanColor)

    val blanketRect = androidx.compose.ui.geometry.Rect(cx - size * 0.18f, cy - size * 0.35f, cx + size * 0.18f, cy + size * 0.05f)
    drawScope.drawRoundRect(color = Color(0xFFC62828), topLeft = blanketRect.topLeft, size = blanketRect.size, cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f))
    drawScope.drawLine(color = Color(0xFFFFD700), start = Offset(blanketRect.left, blanketRect.bottom), end = Offset(blanketRect.right, blanketRect.bottom), strokeWidth = 2.5f)

    val neckPath = Path().apply {
        moveTo(cx - size * 0.4f, cy + size * 0.1f)
        quadraticBezierTo(cx - size * 0.65f, cy - size * 0.2f, cx - size * 0.5f, cy - size * 0.65f)
        lineTo(cx - size * 0.38f, cy - size * 0.6f)
        quadraticBezierTo(cx - size * 0.5f, cy - size * 0.15f, cx - size * 0.25f, cy + size * 0.1f)
        close()
    }
    drawScope.drawPath(neckPath, color = tanColor)

    val headCenter = Offset(cx - size * 0.5f, cy - size * 0.72f)
    drawScope.drawOval(color = darkTan, topLeft = Offset(headCenter.x - size * 0.2f, headCenter.y - size * 0.12f), size = androidx.compose.ui.geometry.Size(size * 0.4f, size * 0.24f))
    drawScope.drawCircle(color = darkTan, radius = size * 0.06f, center = Offset(headCenter.x + size * 0.1f, headCenter.y - size * 0.12f))
}

private fun drawRealisticPalmera(drawScope: DrawScope, cx: Float, cy: Float, size: Float) {
    val trunkColor = Color(0xFF6D4C41)
    val ringColor = Color(0xFF4E342E)

    val topX = cx + size * 0.15f
    val topY = cy - size * 0.95f
    val botY = cy + size * 0.8f

    val trunkPath = Path().apply {
        moveTo(cx - size * 0.1f, botY)
        quadraticBezierTo(cx - size * 0.05f, cy - size * 0.1f, topX - size * 0.06f, topY)
        lineTo(topX + size * 0.06f, topY)
        quadraticBezierTo(cx + size * 0.08f, cy - size * 0.1f, cx + size * 0.1f, botY)
        close()
    }
    drawScope.drawPath(trunkPath, color = trunkColor)

    for (i in 0..7) {
        val t = i / 7f
        val y = botY - t * (botY - topY)
        val rx = cx + (t * t) * (size * 0.15f)
        drawScope.drawLine(color = ringColor, start = Offset(rx - size * 0.07f, y), end = Offset(rx + size * 0.07f, y), strokeWidth = 2f)
    }

    drawScope.drawCircle(color = Color(0xFF3E2723), radius = size * 0.09f, center = Offset(topX - size * 0.06f, topY + size * 0.08f))
    drawScope.drawCircle(color = Color(0xFF3E2723), radius = size * 0.09f, center = Offset(topX + size * 0.06f, topY + size * 0.08f))

    val frondColors = listOf(Color(0xFF2E7D32), Color(0xFF388E3C), Color(0xFF4CAF50), Color(0xFF1B5E20))
    val angles = listOf(-140f, -100f, -60f, -20f, 20f, 60f, 100f, 140f)
    for (idx in angles.indices) {
        val rad = Math.toRadians(angles[idx].toDouble()).toFloat()
        val endX = topX + size * 0.9f * cos(rad)
        val endY = topY + size * 0.65f * sin(rad)
        val ctrlX = topX + size * 0.6f * cos(rad)
        val ctrlY = topY - size * 0.35f + size * 0.3f * sin(rad)

        val frondPath = Path().apply {
            moveTo(topX, topY)
            quadraticBezierTo(ctrlX, ctrlY, endX, endY)
        }
        drawScope.drawPath(frondPath, color = frondColors[idx % frondColors.size], style = Stroke(width = size * 0.08f))
    }
}

private fun drawRealisticFogata(drawScope: DrawScope, cx: Float, cy: Float, size: Float) {
    drawScope.drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0xFFFF9800).copy(alpha = 0.5f), Color(0xFFE65100).copy(alpha = 0.2f), Color.Transparent),
            center = Offset(cx, cy),
            radius = size * 0.9f
        ),
        radius = size * 0.9f,
        center = Offset(cx, cy)
    )

    val stoneColor = Color(0xFF757575)
    for (i in 0..6) {
        val ang = i * (PI.toFloat() * 2f / 7f)
        val sx = cx + size * 0.45f * cos(ang)
        val sy = cy + size * 0.35f * sin(ang)
        drawScope.drawCircle(color = stoneColor, radius = size * 0.12f, center = Offset(sx, sy))
    }

    val woodColor = Color(0xFF4E342E)
    drawScope.drawLine(color = woodColor, start = Offset(cx - size * 0.35f, cy + size * 0.15f), end = Offset(cx + size * 0.35f, cy - size * 0.1f), strokeWidth = 5f)
    drawScope.drawLine(color = woodColor, start = Offset(cx + size * 0.35f, cy + size * 0.15f), end = Offset(cx - size * 0.35f, cy - size * 0.1f), strokeWidth = 5f)

    val outerFire = Path().apply {
        moveTo(cx - size * 0.28f, cy + size * 0.05f)
        quadraticBezierTo(cx - size * 0.3f, cy - size * 0.4f, cx, cy - size * 0.75f)
        quadraticBezierTo(cx + size * 0.3f, cy - size * 0.4f, cx + size * 0.28f, cy + size * 0.05f)
        close()
    }
    drawScope.drawPath(outerFire, color = Color(0xFFD50000))

    val midFire = Path().apply {
        moveTo(cx - size * 0.18f, cy + size * 0.05f)
        quadraticBezierTo(cx - size * 0.2f, cy - size * 0.25f, cx, cy - size * 0.55f)
        quadraticBezierTo(cx + size * 0.2f, cy - size * 0.25f, cx + size * 0.18f, cy + size * 0.05f)
        close()
    }
    drawScope.drawPath(midFire, color = Color(0xFFFF6D00))

    val coreFire = Path().apply {
        moveTo(cx - size * 0.1f, cy + size * 0.05f)
        lineTo(cx, cy - size * 0.32f)
        lineTo(cx + size * 0.1f, cy + size * 0.05f)
        close()
    }
    drawScope.drawPath(coreFire, color = Color(0xFFFFEB3B))

    drawScope.drawCircle(color = Color(0xFFFFD54F), radius = 2f, center = Offset(cx - size * 0.12f, cy - size * 0.85f))
    drawScope.drawCircle(color = Color(0xFFFFAB00), radius = 1.8f, center = Offset(cx + size * 0.15f, cy - size * 0.7f))
}

private fun drawRealisticPozo(drawScope: DrawScope, cx: Float, cy: Float, size: Float) {
    val stoneBase = Color(0xFF9E9E9E)
    val darkStone = Color(0xFF616161)
    val woodColor = Color(0xFF5D4037)

    val wellRect = androidx.compose.ui.geometry.Rect(cx - size * 0.55f, cy - size * 0.1f, cx + size * 0.55f, cy + size * 0.55f)
    drawScope.drawRoundRect(color = stoneBase, topLeft = wellRect.topLeft, size = wellRect.size, cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f, 10f))

    for (i in 0..2) {
        val y = wellRect.top + (i + 1) * 16f
        drawScope.drawLine(color = darkStone, start = Offset(wellRect.left, y), end = Offset(wellRect.right, y), strokeWidth = 1.8f)
    }

    drawScope.drawOval(color = Color(0xFF006064), topLeft = Offset(cx - size * 0.48f, cy - size * 0.22f), size = androidx.compose.ui.geometry.Size(size * 0.96f, size * 0.28f))

    drawScope.drawLine(color = woodColor, start = Offset(cx - size * 0.45f, cy), end = Offset(cx - size * 0.45f, cy - size * 0.7f), strokeWidth = 4f)
    drawScope.drawLine(color = woodColor, start = Offset(cx + size * 0.45f, cy), end = Offset(cx + size * 0.45f, cy - size * 0.7f), strokeWidth = 4f)
    drawScope.drawLine(color = woodColor, start = Offset(cx - size * 0.52f, cy - size * 0.7f), end = Offset(cx + size * 0.52f, cy - size * 0.7f), strokeWidth = 5f)

    val roofP = Path().apply {
        moveTo(cx, cy - size * 0.95f)
        lineTo(cx - size * 0.58f, cy - size * 0.68f)
        lineTo(cx + size * 0.58f, cy - size * 0.68f)
        close()
    }
    drawScope.drawPath(roofP, color = Color(0xFF8D6E63))

    drawScope.drawLine(color = Color(0xFFD7CCC8), start = Offset(cx, cy - size * 0.68f), end = Offset(cx, cy - size * 0.2f), strokeWidth = 1.5f)
    drawScope.drawRect(color = Color(0xFF4E342E), topLeft = Offset(cx - size * 0.1f, cy - size * 0.25f), size = androidx.compose.ui.geometry.Size(size * 0.2f, size * 0.18f))
}

private fun drawRealisticCasitaBelen(drawScope: DrawScope, cx: Float, cy: Float, size: Float) {
    val wallColor = Color(0xFFFFF8E1)
    val shadowColor = Color(0xFFD7CCC8)
    val roofColor = Color(0xFFD84315)

    val houseW = size * 1.3f
    val houseH = size * 0.95f
    drawScope.drawRect(color = wallColor, topLeft = Offset(cx - houseW / 2, cy - houseH / 2), size = androidx.compose.ui.geometry.Size(houseW, houseH))
    drawScope.drawRect(color = shadowColor, topLeft = Offset(cx, cy - houseH / 2), size = androidx.compose.ui.geometry.Size(houseW / 2, houseH))

    val roofP = Path().apply {
        moveTo(cx, cy - houseH * 0.85f)
        lineTo(cx - houseW * 0.6f, cy - houseH * 0.48f)
        lineTo(cx + houseW * 0.6f, cy - houseH * 0.48f)
        close()
    }
    drawScope.drawPath(roofP, color = roofColor)

    drawScope.drawRoundRect(
        color = Color(0xFF4E342E),
        topLeft = Offset(cx - size * 0.18f, cy + houseH * 0.1f),
        size = androidx.compose.ui.geometry.Size(size * 0.36f, houseH * 0.4f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f)
    )

    drawScope.drawRect(color = Color(0xFFFFD54F), topLeft = Offset(cx + size * 0.22f, cy - size * 0.15f), size = androidx.compose.ui.geometry.Size(size * 0.22f, size * 0.22f))
    drawScope.drawRect(color = Color(0xFF3E2723), topLeft = Offset(cx + size * 0.22f, cy - size * 0.15f), size = androidx.compose.ui.geometry.Size(size * 0.22f, size * 0.22f), style = Stroke(width = 1.5f))
}

private fun drawRealisticPuente(drawScope: DrawScope, cx: Float, cy: Float, size: Float) {
    val woodColor = Color(0xFF6D4C41)
    val lightWood = Color(0xFF8D6E63)

    val bridgePath = Path().apply {
        moveTo(cx - size * 0.85f, cy + size * 0.35f)
        quadraticBezierTo(cx, cy - size * 0.3f, cx + size * 0.85f, cy + size * 0.35f)
        lineTo(cx + size * 0.85f, cy + size * 0.55f)
        quadraticBezierTo(cx, cy - size * 0.1f, cx - size * 0.85f, cy + size * 0.55f)
        close()
    }
    drawScope.drawPath(bridgePath, color = woodColor)

    drawScope.drawLine(color = lightWood, start = Offset(cx - size * 0.85f, cy + size * 0.15f), end = Offset(cx + size * 0.85f, cy + size * 0.15f), strokeWidth = 3.5f)
    for (i in -3..3) {
        val px = cx + i * (size * 0.25f)
        drawScope.drawLine(color = lightWood, start = Offset(px, cy + size * 0.15f), end = Offset(px, cy + size * 0.45f), strokeWidth = 2.5f)
    }
}

private fun drawRealisticCunaHeno(drawScope: DrawScope, cx: Float, cy: Float, size: Float) {
    val woodColor = Color(0xFF5D4037)
    val strawColor = Color(0xFFFFD54F)

    drawScope.drawLine(color = woodColor, start = Offset(cx - size * 0.4f, cy + size * 0.45f), end = Offset(cx + size * 0.4f, cy - size * 0.1f), strokeWidth = 4f)
    drawScope.drawLine(color = woodColor, start = Offset(cx + size * 0.4f, cy + size * 0.45f), end = Offset(cx - size * 0.4f, cy - size * 0.1f), strokeWidth = 4f)

    drawScope.drawRoundRect(
        color = Color(0xFF795548),
        topLeft = Offset(cx - size * 0.5f, cy - size * 0.35f),
        size = androidx.compose.ui.geometry.Size(size, size * 0.45f),
        cornerRadius = androidx.compose.ui.geometry.CornerRadius(6f, 6f)
    )

    for (i in -5..5) {
        val sx = cx + i * (size * 0.09f)
        drawScope.drawLine(
            color = strawColor,
            start = Offset(sx, cy - size * 0.25f),
            end = Offset(sx + (i % 3) * 3f, cy - size * 0.45f),
            strokeWidth = 2.5f
        )
    }
}
