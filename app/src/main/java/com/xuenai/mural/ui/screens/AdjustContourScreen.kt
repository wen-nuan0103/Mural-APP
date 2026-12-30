package com.xuenai.mural.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xuenai.mural.R
import com.xuenai.mural.ui.components.MuralAppTopBar
import com.xuenai.mural.ui.components.MuralPillButton
import com.xuenai.mural.ui.components.NightApsaraBackground
import com.xuenai.mural.ui.state.MainAppUiState
import com.xuenai.mural.ui.state.MuralSampleKind
import com.xuenai.mural.ui.theme.MuralColors
import com.xuenai.mural.ui.util.MuralBitmapHelper
import kotlin.math.roundToInt

// Zoom window inside 1122x1402 focusing cleanly on the left blue ribbon & repair area
private const val CONTOUR_SRC_X = 30
private const val CONTOUR_SRC_Y = 285
private const val CONTOUR_SRC_W = 540
private const val CONTOUR_SRC_H = 440

@Composable
fun AdjustContourScreen(
    uiState: MainAppUiState,
    onBackClick: () -> Unit,
    onResetClick: () -> Unit,
    onUpdateKnot: (Int, Offset) -> Unit,
    onToggleGuideLine: (Boolean) -> Unit,
    onApplyAndRefineClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val flyingBitmap = ImageBitmap.imageResource(R.drawable.mural_flying_apsara)
    val customBitmap = if (uiState.activeProject.sampleKind == MuralSampleKind.CUSTOM && uiState.activeProject.customUriString != null) {
        remember(uiState.activeProject.customUriString) {
            MuralBitmapHelper.loadBitmapFromUri(context, uiState.activeProject.customUriString)?.asImageBitmap()
        }
    } else null
    val bitmap = customBitmap ?: flyingBitmap

    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    var activeKnot by remember { mutableIntStateOf(-1) }

    NightApsaraBackground(modifier = modifier) {
        Column(modifier = Modifier.fillMaxSize()) {
            MuralAppTopBar(
                title = "调整轮廓",
                onBack = onBackClick,
                isNight = true,
                trailing = {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onResetClick)
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_refresh),
                            contentDescription = null,
                            tint = MuralColors.NightOnSurface,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "重置",
                            style = MaterialTheme.typography.labelMedium,
                            color = MuralColors.NightOnSurface
                        )
                    }
                }
            )

            // Zoomed blue-ribbon canvas with interactive 3-knot quadratic guide curve
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(0.dp))
                    .onSizeChanged { canvasSize = it }
                    .pointerInput(uiState.showGuideLine, uiState.contourKnots) {
                        detectDragGestures(
                            onDragStart = { start ->
                                if (!uiState.showGuideLine) return@detectDragGestures
                                val w = canvasSize.width.toFloat().coerceAtLeast(1f)
                                val h = canvasSize.height.toFloat().coerceAtLeast(1f)
                                var bestIdx = -1
                                var bestDist = 72f
                                uiState.contourKnots.forEachIndexed { idx, imgPt ->
                                    val sx = (imgPt.x - CONTOUR_SRC_X) / CONTOUR_SRC_W * w
                                    val sy = (imgPt.y - CONTOUR_SRC_Y) / CONTOUR_SRC_H * h
                                    val dist = (Offset(sx, sy) - start).getDistance()
                                    if (dist < bestDist) {
                                        bestDist = dist
                                        bestIdx = idx
                                    }
                                }
                                activeKnot = bestIdx
                            },
                            onDrag = { change, _ ->
                                if (activeKnot >= 0) {
                                    change.consume()
                                    val w = canvasSize.width.toFloat().coerceAtLeast(1f)
                                    val h = canvasSize.height.toFloat().coerceAtLeast(1f)
                                    val imgX = CONTOUR_SRC_X + (change.position.x / w) * CONTOUR_SRC_W
                                    val imgY = CONTOUR_SRC_Y + (change.position.y / h) * CONTOUR_SRC_H
                                    onUpdateKnot(activeKnot, Offset(imgX, imgY))
                                }
                            },
                            onDragEnd = { activeKnot = -1 },
                            onDragCancel = { activeKnot = -1 }
                        )
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val srcW = CONTOUR_SRC_W.coerceAtMost(bitmap.width)
                    val srcH = CONTOUR_SRC_H.coerceAtMost(bitmap.height)
                    val srcX = CONTOUR_SRC_X.coerceIn(0, (bitmap.width - srcW).coerceAtLeast(0))
                    val srcY = CONTOUR_SRC_Y.coerceIn(0, (bitmap.height - srcH).coerceAtLeast(0))

                    drawImage(
                        image = bitmap,
                        srcOffset = IntOffset(srcX, srcY),
                        srcSize = IntSize(srcW, srcH),
                        dstOffset = IntOffset.Zero,
                        dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt())
                    )

                    fun mapX(ix: Float) = (ix - CONTOUR_SRC_X) / CONTOUR_SRC_W * size.width
                    fun mapY(iy: Float) = (iy - CONTOUR_SRC_Y) / CONTOUR_SRC_H * size.height

                    // Translucent initial repair band under the curve
                    val repairPatch = Path().apply {
                        moveTo(mapX(178f), mapY(482f))
                        quadraticTo(mapX(249f), mapY(499f), mapX(347f), mapY(487f))
                        lineTo(mapX(334f), mapY(576f))
                        quadraticTo(mapX(253f), mapY(564f), mapX(182f), mapY(546f))
                        close()
                    }
                    drawPath(repairPatch, color = Color(0x704F5368))

                    if (uiState.showGuideLine && uiState.contourKnots.size == 3) {
                        val k0 = uiState.contourKnots[0]
                        val k1 = uiState.contourKnots[1]
                        val k2 = uiState.contourKnots[2]

                        // Quadratic Bezier passing directly through k1 at t=0.5
                        val ctrlX = k1.x * 2f - (k0.x + k2.x) / 2f
                        val ctrlY = k1.y * 2f - (k0.y + k2.y) / 2f

                        val curvePath = Path().apply {
                            moveTo(mapX(k0.x), mapY(k0.y))
                            quadraticTo(mapX(ctrlX), mapY(ctrlY), mapX(k2.x), mapY(k2.y))
                        }
                        drawPath(
                            path = curvePath,
                            color = Color(0xFFFFF2D2),
                            style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
                        )
                        drawPath(
                            path = curvePath,
                            color = Color(0xFFB44427),
                            style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
                        )

                        uiState.contourKnots.forEachIndexed { idx, pt ->
                            val center = Offset(mapX(pt.x), mapY(pt.y))
                            val isCenter = idx == 1
                            val radius = if (isCenter) 11.dp.toPx() else 8.dp.toPx()
                            drawCircle(
                                color = if (isCenter) Color(0xFFFFF1CE) else Color(0xFFAD4024),
                                radius = radius + 2.5.dp.toPx(),
                                center = center
                            )
                            drawCircle(
                                color = if (isCenter) Color(0xFFAD4024) else Color(0xFFFFF1CE),
                                radius = radius,
                                center = center
                            )
                        }
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 22.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "结构引导",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = FontFamily.Serif,
                            fontSize = 18.sp
                        ),
                        color = MuralColors.NightOnSurface
                    )
                    Text(
                        text = "衣带局部",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.5.sp),
                        color = MuralColors.NightOnSurfaceMuted.copy(alpha = 0.85f)
                    )
                }

                HorizontalDivider(color = MuralColors.NightPanelDivider)
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "显示引导线",
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.5.sp),
                        color = MuralColors.NightOnSurface
                    )
                    Switch(
                        checked = uiState.showGuideLine,
                        onCheckedChange = onToggleGuideLine,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color(0xFF133C3C),
                            checkedTrackColor = MuralColors.NightGold,
                            uncheckedThumbColor = Color(0xFFFDF7EA),
                            uncheckedTrackColor = Color(0xFF817663)
                        )
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "拖动中间的圆点，让衣带两端对齐。",
                    style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp),
                    color = MuralColors.NightOnSurfaceMuted.copy(alpha = 0.85f)
                )

                Spacer(modifier = Modifier.height(16.dp))

                MuralPillButton(
                    text = "应用并细化",
                    iconRes = R.drawable.ic_check,
                    isNight = true,
                    onClick = onApplyAndRefineClick,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
