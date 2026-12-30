package com.xuenai.mural.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xuenai.mural.R
import com.xuenai.mural.ui.components.CinnabarSeal
import com.xuenai.mural.ui.components.MuralAppTopBar
import com.xuenai.mural.ui.components.MuralArtworkView
import com.xuenai.mural.ui.components.MuralBottomNavBar
import com.xuenai.mural.ui.components.MuralOverlayStage
import com.xuenai.mural.ui.components.MuralPillButton
import com.xuenai.mural.ui.components.WorkbenchXuanBackground
import com.xuenai.mural.ui.state.ArchiveStatus
import com.xuenai.mural.ui.state.DefaultMuralData
import com.xuenai.mural.ui.state.MainAppUiState
import com.xuenai.mural.ui.state.MainTab
import com.xuenai.mural.ui.state.MuralArchiveItem
import com.xuenai.mural.ui.state.MuralSampleKind
import com.xuenai.mural.ui.theme.MuralColors

@Composable
fun ArchiveScreen(
    uiState: MainAppUiState,
    onToggleSearch: (Boolean) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSelectFilter: (ArchiveStatus) -> Unit,
    onOpenArchiveDetail: (MuralArchiveItem) -> Unit,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val filteredItems = uiState.archiveItems.filter { item ->
        val matchesTab = uiState.archiveFilter == ArchiveStatus.ALL || item.status == uiState.archiveFilter
        val q = uiState.archiveSearchQuery.trim()
        val matchesQuery = q.isEmpty() || item.title.contains(q) || item.stageSummary.contains(q)
        matchesTab && matchesQuery
    }

    WorkbenchXuanBackground(modifier = modifier) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 22.dp)
                    .height(58.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "修复档案",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = FontFamily.Serif,
                        fontSize = 27.sp
                    ),
                    color = MuralColors.InkPrimary
                )
                IconButton(
                    onClick = { onToggleSearch(!uiState.isArchiveSearchVisible) },
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        painter = painterResource(
                            if (uiState.isArchiveSearchVisible) R.drawable.ic_close else R.drawable.ic_search
                        ),
                        contentDescription = "搜索档案",
                        tint = MuralColors.InkPrimary,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 22.dp)
            ) {
                if (uiState.isArchiveSearchVisible) {
                    OutlinedTextField(
                        value = uiState.archiveSearchQuery,
                        onValueChange = onSearchQueryChange,
                        singleLine = true,
                        placeholder = { Text("搜索壁画名称或修复阶段") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                    )
                }

                // Hero Album Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(206.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onOpenArchiveDetail(DefaultMuralData.flyingApsaraProject) }
                ) {
                    Image(
                        painter = painterResource(R.drawable.mural_flying_apsara),
                        contentDescription = "飞天捧莲档案",
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.TopCenter,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    0.48f to Color.Transparent,
                                    1.0f to Color(0xD10E2525)
                                )
                            )
                    )
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "飞天捧莲",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = FontFamily.Serif,
                                fontSize = 22.sp
                            ),
                            color = Color(0xFFF8EFDB)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = "查看档案",
                                style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.5.sp),
                                color = Color(0xFFFFF5E3)
                            )
                            Icon(
                                painter = painterResource(R.drawable.ic_arrow_right),
                                contentDescription = null,
                                tint = Color(0xFFFFF5E3),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Filter Tabs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ArchiveStatus.entries.forEach { status ->
                        val selected = status == uiState.archiveFilter
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onSelectFilter(status) }
                                .padding(top = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = status.filterLabel,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontSize = 14.sp,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                ),
                                color = if (selected) MuralColors.TealAccent else Color(0xFF68543E),
                                modifier = Modifier.padding(bottom = 10.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .width(28.dp)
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

                if (filteredItems.isEmpty()) {
                    Text(
                        text = "暂无匹配的修复档案",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MuralColors.MutedBrown,
                        modifier = Modifier.padding(vertical = 32.dp)
                    )
                } else {
                    filteredItems.forEachIndexed { idx, item ->
                        ArchiveRecordRow(
                            item = item,
                            onClick = { onOpenArchiveDetail(item) }
                        )
                        if (idx < filteredItems.lastIndex) {
                            HorizontalDivider(color = MuralColors.WarmRule)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            MuralBottomNavBar(
                selectedTab = MainTab.ARCHIVE,
                onSelectTab = onSelectTab
            )
        }
    }
}

@Composable
private fun ArchiveRecordRow(
    item: MuralArchiveItem,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(6.dp))
        ) {
            Image(
                painter = painterResource(
                    if (item.sampleKind == MuralSampleKind.LOTUS_CAISSON) {
                        R.drawable.mural_lotus_caisson
                    } else R.drawable.mural_flying_apsara
                ),
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                alignment = when (item.sampleKind) {
                    MuralSampleKind.MOUNTAIN_PAGODA -> Alignment.BottomEnd
                    MuralSampleKind.FLYING_APSARA -> Alignment.TopCenter
                    else -> Alignment.Center
                },
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        if (item.sampleKind == MuralSampleKind.MOUNTAIN_PAGODA) {
                            scaleX = 2.1f
                            scaleY = 2.1f
                            transformOrigin = TransformOrigin(0.90f, 0.94f)
                        }
                    }
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = FontFamily.Serif,
                    fontSize = 18.5.sp,
                    fontWeight = FontWeight.Normal
                ),
                color = MuralColors.InkPrimary
            )
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = item.stageSummary,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.5.sp),
                color = MuralColors.MutedBrown
            )
        }
        Icon(
            painter = painterResource(R.drawable.ic_chevron_right),
            contentDescription = null,
            tint = Color(0xFF80623D),
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
fun ArchiveDetailScreen(
    uiState: MainAppUiState,
    onBackClick: () -> Unit,
    onOpenMarkStage: () -> Unit,
    onOpenInitialReviewStage: () -> Unit,
    onOpenContourStage: () -> Unit,
    onOpenVersionStage: () -> Unit,
    onOpenCompareClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val item = uiState.detailItem

    WorkbenchXuanBackground(modifier = modifier) {
        Column(modifier = Modifier.fillMaxSize()) {
            MuralAppTopBar(
                title = "档案详情",
                onBack = onBackClick
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 22.dp)
            ) {
                Spacer(modifier = Modifier.height(6.dp))

                MuralArtworkView(
                    sampleKind = item.sampleKind,
                    overlayStage = MuralOverlayStage.CLEAN,
                    customUriString = item.customUriString,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1122f / 1402f)
                        .clip(RoundedCornerShape(8.dp))
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = FontFamily.Serif,
                            fontSize = 24.sp
                        ),
                        color = MuralColors.InkPrimary
                    )
                    CinnabarSeal(topChar = '示', bottomChar = '例')
                }

                Spacer(modifier = Modifier.height(10.dp))

                DetailStageRow(title = "原图与标注", trailing = "一处缺损", onClick = onOpenMarkStage)
                HorizontalDivider(color = MuralColors.WarmRule)
                DetailStageRow(title = "初步修复", trailing = "", onClick = onOpenInitialReviewStage)
                HorizontalDivider(color = MuralColors.WarmRule)
                DetailStageRow(title = "结构引导", trailing = "", onClick = onOpenContourStage)
                HorizontalDivider(color = MuralColors.WarmRule)
                DetailStageRow(title = "局部细化", trailing = "两个版本", onClick = onOpenVersionStage)

                Spacer(modifier = Modifier.height(16.dp))
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 22.dp, vertical = 14.dp)
            ) {
                MuralPillButton(
                    text = "查看对比",
                    iconRes = R.drawable.ic_swap_horizontal,
                    onClick = onOpenCompareClick,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun DetailStageRow(
    title: String,
    trailing: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.5.sp),
            color = MuralColors.InkPrimary
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (trailing.isNotEmpty()) {
                Text(
                    text = trailing,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.5.sp),
                    color = MuralColors.MutedBrown
                )
            }
            Icon(
                painter = painterResource(R.drawable.ic_chevron_right),
                contentDescription = null,
                tint = MuralColors.TealAccent,
                modifier = Modifier.size(17.dp)
            )
        }
    }
}
