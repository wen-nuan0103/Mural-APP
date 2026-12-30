package com.xuenai.mural.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xuenai.mural.R
import com.xuenai.mural.ui.components.MuralAppTopBar
import com.xuenai.mural.ui.components.MuralArtworkView
import com.xuenai.mural.ui.components.MuralOverlayStage
import com.xuenai.mural.ui.components.MuralPillButton
import com.xuenai.mural.ui.components.WorkbenchXuanBackground
import com.xuenai.mural.ui.state.CompareStage
import com.xuenai.mural.ui.state.MainAppUiState
import com.xuenai.mural.ui.theme.MuralColors
import kotlin.math.roundToInt

@Composable
fun StageCompareScreen(
    uiState: MainAppUiState,
    onBackClick: () -> Unit,
    onColorPickerClick: () -> Unit,
    onSensitivityClick: () -> Unit,
    onSelectStage: (CompareStage) -> Unit,
    onSplitRatioChange: (Float) -> Unit,
    onLocalReworkClick: () -> Unit,
    onRateAndExportClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val project = uiState.activeProject
    val rightOverlay = when (uiState.compareStage) {
        CompareStage.INITIAL -> MuralOverlayStage.ROUGH_REPAIR
        CompareStage.GUIDED -> MuralOverlayStage.GUIDED_REPAIR
        CompareStage.REFINED -> MuralOverlayStage.REFINED_V1
    }

    WorkbenchXuanBackground(modifier = modifier) {
        Column(modifier = Modifier.fillMaxSize()) {
            MuralAppTopBar(
                title = "阶段对比",
                onBack = onBackClick,
                trailing = {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = onColorPickerClick)
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_nav_palette),
                            contentDescription = null,
                            tint = MuralColors.TealAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "采色",
                            style = MaterialTheme.typography.labelMedium,
                            color = MuralColors.TealAccent
                        )
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = onSensitivityClick)
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_grid),
                            contentDescription = null,
                            tint = MuralColors.TealAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "敏感性",
                            style = MaterialTheme.typography.labelMedium,
                            color = MuralColors.TealAccent
                        )
                    }
                }
            )

            // 3-stage tabs
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                CompareStage.entries.forEach { stage ->
                    val selected = stage == uiState.compareStage
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onSelectStage(stage) }
                            .padding(top = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = stage.label,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 14.5.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                            ),
                            color = if (selected) MuralColors.TealAccent else Color(0xFF68543E),
                            modifier = Modifier.padding(bottom = 10.dp)
                        )
                        Box(
                            modifier = Modifier
                                .width(32.dp)
                                .height(3.dp)
                                .background(
                                    color = if (selected) MuralColors.TealAccent else Color.Transparent,
                                    shape = RoundedCornerShape(2.dp)
                                )
                        )
                    }
                }
            }
            HorizontalDivider(color = MuralColors.WarmRule)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                // Split Before/After Comparison Canvas
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1122f / 1402f)
                        .pointerInput(Unit) {
                            detectHorizontalDragGestures { change, _ ->
                                change.consume()
                                val ratio = (change.position.x / size.width.toFloat()).coerceIn(0.06f, 0.94f)
                                onSplitRatioChange(ratio)
                            }
                        }
                        .pointerInput(Unit) {
                            detectTapGestures { offset ->
                                val ratio = (offset.x / size.width.toFloat()).coerceIn(0.06f, 0.94f)
                                onSplitRatioChange(ratio)
                            }
                        }
                ) {
                    val widthPx = with(LocalDensity.current) { maxWidth.toPx() }
                    val splitX = widthPx * uiState.compareSplitRatio

                    // Base layer (Restored stage result on the right)
                    MuralArtworkView(
                        sampleKind = project.sampleKind,
                        overlayStage = rightOverlay,
                        customUriString = project.customUriString,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Left clipped layer (Original damaged state)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .drawWithContent {
                                clipRect(right = size.width * uiState.compareSplitRatio) {
                                    this@drawWithContent.drawContent()
                                }
                            }
                    ) {
                        MuralArtworkView(
                            sampleKind = project.sampleKind,
                            overlayStage = MuralOverlayStage.ORIGINAL_DAMAGED,
                            customUriString = project.customUriString,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    // Crisp divider line & circular handle
                    Box(
                        modifier = Modifier
                            .offset { IntOffset((splitX - 1.dp.toPx()).roundToInt(), 0) }
                            .width(2.dp)
                            .fillMaxHeight()
                            .background(Color(0xFFF5EDDC))
                    )

                    Surface(
                        shape = CircleShape,
                        color = Color(0xFFFFF4D9),
                        border = androidx.compose.foundation.BorderStroke(1.dp, MuralColors.WarmRule),
                        shadowElevation = 4.dp,
                        modifier = Modifier
                            .offset {
                                val half = 18.dp.toPx()
                                IntOffset((splitX - half).roundToInt(), 0)
                            }
                            .align(Alignment.CenterStart)
                            .size(36.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(R.drawable.ic_swap_horizontal),
                                contentDescription = "左右拖动对比",
                                tint = MuralColors.DeepTeal,
                                modifier = Modifier.size(19.dp)
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "原图",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.5.sp),
                            color = MuralColors.InkPrimary
                        )
                        Text(
                            text = uiState.compareStage.resultLabel,
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.5.sp),
                            color = MuralColors.TealAccent
                        )
                    }

                    HorizontalDivider(color = MuralColors.WarmRule)
                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Image(
                            painter = painterResource(R.drawable.mural_flying_apsara),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .border(1.dp, MuralColors.WarmRule, CircleShape)
                        )
                        Column {
                            Text(
                                text = "${project.title} · 衣带局部",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = FontFamily.Serif,
                                    fontSize = 17.sp
                                ),
                                color = MuralColors.InkPrimary
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = "数字修复推演，仅供参考。",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                                color = MuralColors.MutedBrown
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 22.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MuralPillButton(
                    text = "局部重修",
                    iconRes = R.drawable.ic_scan,
                    outlined = true,
                    onClick = onLocalReworkClick,
                    modifier = Modifier.weight(1f)
                )
                MuralPillButton(
                    text = "评价与导出",
                    iconRes = R.drawable.ic_download,
                    onClick = onRateAndExportClick,
                    modifier = Modifier.weight(1.08f)
                )
            }
        }
    }
}
