package com.xuenai.mural.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xuenai.mural.R
import com.xuenai.mural.ui.components.DiamondBandDivider
import com.xuenai.mural.ui.components.MuralAppTopBar
import com.xuenai.mural.ui.components.MuralArtworkView
import com.xuenai.mural.ui.components.MuralOverlayStage
import com.xuenai.mural.ui.components.WorkbenchXuanBackground
import com.xuenai.mural.ui.state.DefaultMuralData
import com.xuenai.mural.ui.state.MainAppUiState
import com.xuenai.mural.ui.theme.MuralColors

@Composable
fun RegionSensitivityScreen(
    uiState: MainAppUiState,
    onBackClick: () -> Unit,
    onToggleOverlay: (Boolean) -> Unit,
    onSelectCell: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val cells = DefaultMuralData.sensitivityGrid
    val selectedCell = cells.getOrNull(uiState.selectedSensitivityCellIndex)

    WorkbenchXuanBackground(modifier = modifier) {
        Column(modifier = Modifier.fillMaxSize()) {
            MuralAppTopBar(
                title = "区域敏感性",
                onBack = onBackClick
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "初步修复 · 示意",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MuralColors.TealAccent
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "叠层",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MuralColors.InkPrimary
                        )
                        Switch(
                            checked = uiState.showSensitivityOverlay,
                            onCheckedChange = onToggleOverlay,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color(0xFFFDF7EA),
                                checkedTrackColor = MuralColors.TealAccent,
                                uncheckedThumbColor = Color(0xFFFDF7EA),
                                uncheckedTrackColor = Color(0xFF817663)
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Square mural view with 6x6 interactive sensitivity grid
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                ) {
                    MuralArtworkView(
                        sampleKind = uiState.activeProject.sampleKind,
                        overlayStage = MuralOverlayStage.ORIGINAL_DAMAGED,
                        customUriString = uiState.activeProject.customUriString,
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.TopCenter,
                        modifier = Modifier.fillMaxSize()
                    )

                    if (uiState.showSensitivityOverlay) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0x31F7F2E8))
                        ) {
                            for (r in 0 until 6) {
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                ) {
                                    for (c in 0 until 6) {
                                        val index = r * 6 + c
                                        val cell = cells[index]
                                        val isSelected = index == uiState.selectedSensitivityCellIndex
                                        val cellModifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                            .border(0.6.dp, Color(0x98F7F2E8))
                                            .then(
                                                if (isSelected) {
                                                    Modifier
                                                        .border(2.dp, MuralColors.XuanPaperWarm)
                                                        .padding(2.dp)
                                                        .border(1.dp, MuralColors.InkPrimary)
                                                } else Modifier
                                            )
                                            .clickable { onSelectCell(index) }

                                        Box(modifier = cellModifier) {
                                            if (cell.delta == null) {
                                                HatchedUntestedCell(modifier = Modifier.fillMaxSize())
                                            } else {
                                                val alpha = (cell.delta / 12f).coerceIn(0.06f, 0.85f)
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .background(Color(0xFF0D5E5C).copy(alpha = alpha))
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp)
                ) {
                    Spacer(modifier = Modifier.height(14.dp))

                    // Legend bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "低",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                            color = MuralColors.InkPrimary
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(9.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(Color(0xFFD2E0DB), MuralColors.TealAccent)
                                    )
                                )
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "高",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                            color = MuralColors.InkPrimary
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        HatchedUntestedCell(
                            modifier = Modifier
                                .size(16.dp)
                                .border(0.8.dp, Color(0x6E78756E))
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "未测试",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                            color = MuralColors.InkPrimary
                        )
                    }

                    if (selectedCell != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MuralColors.PaperContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = if (selectedCell.delta != null) {
                                    "样本 08 读数：第 ${selectedCell.row + 1} 行第 ${selectedCell.col + 1} 列 · 遮挡平均像素变化 ${String.format("%.2f", selectedCell.delta)}"
                                } else {
                                    "第 ${selectedCell.row + 1} 行第 ${selectedCell.col + 1} 列与待修缺损区相交（未测试）"
                                },
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                                color = MuralColors.TealAccent,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    DiamondBandDivider()
                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "哪里会影响补绘？",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = FontFamily.Serif,
                            fontSize = 23.sp
                        ),
                        color = MuralColors.InkPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "颜色越深，遮挡该处时，衣带缺损区的补绘变化越大。",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = 15.5.sp,
                            lineHeight = 24.sp
                        ),
                        color = MuralColors.MutedBrown
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_info),
                            contentDescription = null,
                            tint = MuralColors.CinnabarPill,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "敏感性不代表修复准确率。",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.5.sp),
                            color = Color(0xFF69583E)
                        )
                    }
                    Spacer(modifier = Modifier.height(22.dp))
                }
            }
        }
    }
}

@Composable
private fun HatchedUntestedCell(modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier
            .clipToBounds()
            .background(Color(0xA6F7F2E8))
    ) {
        val step = 7.dp.toPx()
        var d = -size.height
        while (d < size.width + size.height) {
            drawLine(
                color = Color(0xAB625B51),
                start = Offset(d, 0f),
                end = Offset(d + size.height, size.height),
                strokeWidth = 1.dp.toPx()
            )
            d += step
        }
    }
}
