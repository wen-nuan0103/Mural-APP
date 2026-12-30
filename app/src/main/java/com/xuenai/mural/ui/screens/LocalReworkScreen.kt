package com.xuenai.mural.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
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
import com.xuenai.mural.ui.components.WorkbenchXuanBackground
import com.xuenai.mural.ui.state.MainAppUiState
import com.xuenai.mural.ui.state.MuralSampleKind
import com.xuenai.mural.ui.state.ReworkTool
import com.xuenai.mural.ui.theme.MuralColors
import com.xuenai.mural.ui.util.MuralBitmapHelper
import kotlin.math.roundToInt

private const val REWORK_SRC_X = 65
private const val REWORK_SRC_Y = 335
private const val REWORK_SRC_W = 490
private const val REWORK_SRC_H = 400

@Composable
fun LocalReworkScreen(
    uiState: MainAppUiState,
    onBackClick: () -> Unit,
    onUndoClick: () -> Unit,
    onRedoClick: () -> Unit,
    onSelectTool: (ReworkTool) -> Unit,
    onMoveOval: (Offset) -> Unit,
    onReworkClick: () -> Unit,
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

    WorkbenchXuanBackground(modifier = modifier) {
        Column(modifier = Modifier.fillMaxSize()) {
            MuralAppTopBar(
                title = "局部重修",
                onBack = onBackClick,
                trailing = {
                    IconButton(
                        onClick = onUndoClick,
                        enabled = uiState.reworkOvalUndoStack.isNotEmpty(),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_undo),
                            contentDescription = "撤销",
                            tint = MuralColors.InkPrimary.copy(
                                alpha = if (uiState.reworkOvalUndoStack.isNotEmpty()) 1f else 0.35f
                            ),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    IconButton(
                        onClick = onRedoClick,
                        enabled = uiState.reworkOvalRedoStack.isNotEmpty(),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_redo),
                            contentDescription = "重做",
                            tint = MuralColors.InkPrimary.copy(
                                alpha = if (uiState.reworkOvalRedoStack.isNotEmpty()) 1f else 0.35f
                            ),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .onSizeChanged { canvasSize = it }
                    .pointerInput(uiState.reworkTool) {
                        detectDragGestures { change, _ ->
                            if (uiState.reworkTool == ReworkTool.LASSO) {
                                change.consume()
                                val w = canvasSize.width.toFloat().coerceAtLeast(1f)
                                val h = canvasSize.height.toFloat().coerceAtLeast(1f)
                                val ix = REWORK_SRC_X + (change.position.x / w) * REWORK_SRC_W
                                val iy = REWORK_SRC_Y + (change.position.y / h) * REWORK_SRC_H
                                onMoveOval(Offset(ix, iy))
                            }
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val srcW = REWORK_SRC_W.coerceAtMost(bitmap.width)
                    val srcH = REWORK_SRC_H.coerceAtMost(bitmap.height)
                    val srcX = REWORK_SRC_X.coerceIn(0, (bitmap.width - srcW).coerceAtLeast(0))
                    val srcY = REWORK_SRC_Y.coerceIn(0, (bitmap.height - srcH).coerceAtLeast(0))

                    drawImage(
                        image = bitmap,
                        srcOffset = IntOffset(srcX, srcY),
                        srcSize = IntSize(srcW, srcH),
                        dstOffset = IntOffset.Zero,
                        dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt())
                    )

                    fun mapX(ix: Float) = (ix - REWORK_SRC_X) / REWORK_SRC_W * size.width
                    fun mapY(iy: Float) = (iy - REWORK_SRC_Y) / REWORK_SRC_H * size.height

                    // Subtle v1 seam under the oval
                    val v1Mend = Path().apply {
                        moveTo(mapX(270f), mapY(578f))
                        quadraticTo(mapX(294f), mapY(568f), mapX(347f), mapY(573f))
                        lineTo(mapX(341f), mapY(581f))
                        lineTo(mapX(308f), mapY(585f))
                        lineTo(mapX(280f), mapY(580f))
                        close()
                    }
                    drawPath(v1Mend, color = Color(0xCC454965))

                    // Dashed oval rework selection loop
                    val cx = mapX(uiState.reworkOvalCenter.x)
                    val cy = mapY(uiState.reworkOvalCenter.y)
                    val rx = (uiState.reworkOvalRadius.x / REWORK_SRC_W) * size.width
                    val ry = (uiState.reworkOvalRadius.y / REWORK_SRC_H) * size.height

                    drawOval(
                        color = Color(0x50AF4527),
                        topLeft = Offset(cx - rx, cy - ry),
                        size = Size(rx * 2f, ry * 2f)
                    )
                    drawOval(
                        color = Color(0xFFFFF5D8),
                        topLeft = Offset(cx - rx, cy - ry),
                        size = Size(rx * 2f, ry * 2f),
                        style = Stroke(width = 3.2.dp.toPx())
                    )
                    drawOval(
                        color = Color(0xFFA63821),
                        topLeft = Offset(cx - rx, cy - ry),
                        size = Size(rx * 2f, ry * 2f),
                        style = Stroke(
                            width = 2.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f))
                        )
                    )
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
                        .height(54.dp)
                        .background(Color(0xADE9DBC2), RoundedCornerShape(10.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ReworkTool.entries.forEach { tool ->
                        val selected = tool == uiState.reworkTool
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (selected) Color(0xFF205956) else Color.Transparent
                                )
                                .clickable {
                                    onSelectTool(tool)
                                    if (tool == ReworkTool.ERASER) {
                                        onMoveOval(Offset(311f, 574f))
                                    }
                                },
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

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "只调整这一段衣带",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = FontFamily.Serif,
                        fontSize = 21.sp
                    ),
                    color = MuralColors.InkPrimary
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "局部重修会保留上一版，可随时对比。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MuralColors.MutedBrown
                )

                Spacer(modifier = Modifier.height(18.dp))

                MuralPillButton(
                    text = "重修选区",
                    iconRes = R.drawable.ic_refresh,
                    onClick = onReworkClick,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
