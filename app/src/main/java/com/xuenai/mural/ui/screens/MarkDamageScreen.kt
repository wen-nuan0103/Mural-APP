package com.xuenai.mural.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import com.xuenai.mural.R
import com.xuenai.mural.ui.components.MuralAppTopBar
import com.xuenai.mural.ui.components.MuralArtworkView
import com.xuenai.mural.ui.components.MuralOverlayStage
import com.xuenai.mural.ui.components.MuralPillButton
import com.xuenai.mural.ui.components.NightApsaraBackground
import com.xuenai.mural.ui.state.MainAppUiState
import com.xuenai.mural.ui.state.MarkTool
import com.xuenai.mural.ui.state.NormalizedStroke
import com.xuenai.mural.ui.theme.MuralColors

@Composable
fun MarkDamageScreen(
    uiState: MainAppUiState,
    onBackClick: () -> Unit,
    onUndoClick: () -> Unit,
    onRedoClick: () -> Unit,
    onSelectTool: (MarkTool) -> Unit,
    onBrushFractionChange: (Float) -> Unit,
    onCommitStroke: (NormalizedStroke) -> Unit,
    onEraseAt: (Offset) -> Unit,
    onStartInitialRepair: () -> Unit,
    modifier: Modifier = Modifier
) {
    val project = uiState.activeProject
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    val activeStrokePoints = remember { mutableStateListOf<Offset>() }
    var canvasZoom by remember { mutableFloatStateOf(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }

    NightApsaraBackground(modifier = modifier) {
        Column(modifier = Modifier.fillMaxSize()) {
            MuralAppTopBar(
                title = "标注缺损",
                onBack = onBackClick,
                isNight = true,
                trailing = {
                    IconButton(
                        onClick = onUndoClick,
                        enabled = uiState.markStrokes.isNotEmpty(),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_undo),
                            contentDescription = "撤销",
                            tint = MuralColors.NightOnSurface.copy(
                                alpha = if (uiState.markStrokes.isNotEmpty()) 1f else 0.4f
                            ),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onRedoClick,
                        enabled = uiState.markRedoStack.isNotEmpty(),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_redo),
                            contentDescription = "重做",
                            tint = MuralColors.NightOnSurface.copy(
                                alpha = if (uiState.markRedoStack.isNotEmpty()) 1f else 0.4f
                            ),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            )

            // Interactive mural canvas
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(Color(0xFF142D2E))
                    .clip(RoundedCornerShape(0.dp))
                    .onSizeChanged { canvasSize = it }
                    .pointerInput(uiState.markTool, uiState.brushFraction, canvasZoom) {
                        detectDragGestures(
                            onDragStart = { start ->
                                val w = canvasSize.width.toFloat().coerceAtLeast(1f)
                                val h = canvasSize.height.toFloat().coerceAtLeast(1f)
                                val norm = Offset((start.x / w).coerceIn(0f, 1f), (start.y / h).coerceIn(0f, 1f))
                                when (uiState.markTool) {
                                    MarkTool.BRUSH -> {
                                        activeStrokePoints.clear()
                                        activeStrokePoints.add(norm)
                                    }
                                    MarkTool.ERASER -> onEraseAt(norm)
                                    MarkTool.MOVE -> Unit
                                }
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                val w = canvasSize.width.toFloat().coerceAtLeast(1f)
                                val h = canvasSize.height.toFloat().coerceAtLeast(1f)
                                val norm = Offset(
                                    (change.position.x / w).coerceIn(0f, 1f),
                                    (change.position.y / h).coerceIn(0f, 1f)
                                )
                                when (uiState.markTool) {
                                    MarkTool.BRUSH -> activeStrokePoints.add(norm)
                                    MarkTool.ERASER -> onEraseAt(norm)
                                    MarkTool.MOVE -> {
                                        val maxPan = if (canvasZoom > 1f) 180f else 40f
                                        panOffset = Offset(
                                            (panOffset.x + dragAmount.x).coerceIn(-maxPan, maxPan),
                                            (panOffset.y + dragAmount.y).coerceIn(-maxPan, maxPan)
                                        )
                                    }
                                }
                            },
                            onDragEnd = {
                                if (uiState.markTool == MarkTool.BRUSH && activeStrokePoints.isNotEmpty()) {
                                    onCommitStroke(
                                        NormalizedStroke(
                                            points = activeStrokePoints.toList(),
                                            radiusFraction = 0.015f + uiState.brushFraction * 0.032f
                                        )
                                    )
                                    activeStrokePoints.clear()
                                }
                            },
                            onDragCancel = {
                                activeStrokePoints.clear()
                            }
                        )
                    }
            ) {
                MuralArtworkView(
                    sampleKind = project.sampleKind,
                    overlayStage = MuralOverlayStage.MARK_DAMAGE,
                    customUriString = project.customUriString,
                    userStrokes = uiState.markStrokes,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = canvasZoom
                            scaleY = canvasZoom
                            translationX = panOffset.x
                            translationY = panOffset.y
                        }
                ) { _, _ ->
                    if (activeStrokePoints.isNotEmpty()) {
                        val radiusPx = (0.015f + uiState.brushFraction * 0.032f) * size.minDimension
                        if (activeStrokePoints.size == 1) {
                            val pt = activeStrokePoints.first()
                            drawCircle(
                                color = Color(0x88BD482C),
                                radius = radiusPx,
                                center = Offset(pt.x * size.width, pt.y * size.height)
                            )
                        } else {
                            val p = Path().apply {
                                val first = activeStrokePoints.first()
                                moveTo(first.x * size.width, first.y * size.height)
                                for (i in 1 until activeStrokePoints.size) {
                                    val pt = activeStrokePoints[i]
                                    lineTo(pt.x * size.width, pt.y * size.height)
                                }
                            }
                            drawPath(
                                path = p,
                                color = Color(0x88BD482C),
                                style = Stroke(
                                    width = radiusPx * 2f,
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round
                                )
                            )
                        }
                    }
                }
            }

            // Bottom dark-teal control panel with subtle protective scrim
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color(0x88102E31),
                            0.45f to Color(0xCC102E31),
                            1.0f to Color(0xDD102E31)
                        )
                    )
                    .navigationBarsPadding()
                    .padding(horizontal = 22.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "已标注 ${1 + uiState.markStrokes.size} 处",
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp),
                        color = MuralColors.NightGold
                    )
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable {
                                if (canvasZoom > 1.1f) {
                                    canvasZoom = 1f
                                    panOffset = Offset.Zero
                                } else {
                                    canvasZoom = 1.65f
                                }
                            }
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_scan),
                            contentDescription = null,
                            tint = MuralColors.NightOnSurfaceMuted,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = if (canvasZoom > 1.1f) "恢复比例" else "双指缩放",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                            color = MuralColors.NightOnSurfaceMuted
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Segmented tool strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .background(MuralColors.NightToolStrip, RoundedCornerShape(10.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    MarkTool.entries.forEach { tool ->
                        val selected = tool == uiState.markTool
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (selected) Color(0xFF205956) else Color.Transparent
                                )
                                .clickable { onSelectTool(tool) },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                painter = painterResource(tool.iconRes),
                                contentDescription = null,
                                tint = if (selected) Color(0xFFFFF7E6) else Color(0xFF5A4C3D),
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = tool.label,
                                style = MaterialTheme.typography.labelMedium.copy(fontSize = 14.sp),
                                color = if (selected) Color(0xFFFFF7E6) else Color(0xFF5A4C3D)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Sleek brush size slider matching Dunhuang design
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "笔刷大小",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.5.sp),
                        color = MuralColors.NightOnSurfaceMuted
                    )
                    SlimGoldSlider(
                        value = uiState.brushFraction,
                        onValueChange = onBrushFractionChange,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier.size(22.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size((8f + uiState.brushFraction * 12f).dp)
                                .clip(CircleShape)
                                .background(Color(0xFFF4D292))
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                MuralPillButton(
                    text = "开始初修",
                    isNight = true,
                    onClick = onStartInitialRepair,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun SlimGoldSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val norm = ((value - 0.08f) / 0.92f).coerceIn(0f, 1f)
    val density = LocalDensity.current

    BoxWithConstraints(
        modifier = modifier
            .height(34.dp)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    val fraction = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                    onValueChange(0.08f + fraction * 0.92f)
                }
            }
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    change.consume()
                    val fraction = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                    onValueChange(0.08f + fraction * 0.92f)
                }
            },
        contentAlignment = Alignment.CenterStart
    ) {
        val trackW = with(density) { maxWidth.toPx() }
        val thumbRadiusPx = with(density) { 8.dp.toPx() }
        val thumbX = (norm * (trackW - thumbRadiusPx * 2f) + thumbRadiusPx).roundToInt()

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Color(0x59B3D5CA))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(norm.coerceAtLeast(0.02f))
                    .fillMaxHeight()
                    .background(MuralColors.NightGold)
            )
        }

        Box(
            modifier = Modifier
                .offset { IntOffset(thumbX - thumbRadiusPx.roundToInt(), 0) }
                .size(16.dp)
                .clip(CircleShape)
                .background(MuralColors.NightGold)
        )
    }
}
