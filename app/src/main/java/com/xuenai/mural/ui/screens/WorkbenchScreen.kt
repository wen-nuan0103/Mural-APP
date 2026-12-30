package com.xuenai.mural.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xuenai.mural.R
import com.xuenai.mural.ui.components.MuralBottomNavBar
import com.xuenai.mural.ui.components.MuralPillButton
import com.xuenai.mural.ui.components.WorkbenchXuanBackground
import com.xuenai.mural.ui.state.DefaultMuralData
import com.xuenai.mural.ui.state.MainAppUiState
import com.xuenai.mural.ui.state.MainTab
import com.xuenai.mural.ui.state.MuralArchiveItem
import com.xuenai.mural.ui.state.MuralSampleKind
import com.xuenai.mural.ui.theme.MuralColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkbenchScreen(
    uiState: MainAppUiState,
    onTryHeroClick: () -> Unit,
    onNewRepairClick: () -> Unit,
    onDismissNewRepairSheet: () -> Unit,
    onPickSampleForRepair: (MuralArchiveItem) -> Unit,
    onImportCustomUri: (String, String) -> Unit,
    onOpenAllArchives: () -> Unit,
    onOpenRecentItem: (MuralArchiveItem) -> Unit,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            val fileName = uri.lastPathSegment?.substringAfterLast('/')?.substringBeforeLast('.') ?: "自选壁画"
            onImportCustomUri(uri.toString(), fileName)
        }
    }

    WorkbenchXuanBackground(modifier = modifier) {
        Column(modifier = Modifier.fillMaxSize()) {
            WorkbenchTopHeader()

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 22.dp)
            ) {
                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "从一幅壁画开始",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = FontFamily.Serif,
                        fontSize = 27.sp,
                        letterSpacing = 1.sp
                    ),
                    color = MuralColors.InkPrimary
                )

                Spacer(modifier = Modifier.height(16.dp))

                HeroMuralShowcase(onTryClick = onTryHeroClick)

                Spacer(modifier = Modifier.height(16.dp))

                MuralPillButton(
                    text = "新建修复",
                    iconRes = R.drawable.ic_plus,
                    onClick = onNewRepairClick,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(22.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "最近修复",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = FontFamily.Serif,
                            fontSize = 21.sp
                        ),
                        color = MuralColors.InkPrimary
                    )
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onOpenAllArchives)
                            .padding(horizontal = 4.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "全部档案",
                            style = MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp),
                            color = MuralColors.TealAccent
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Icon(
                            painter = painterResource(R.drawable.ic_chevron_right),
                            contentDescription = null,
                            tint = MuralColors.TealAccent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                RecentRepairRow(
                    title = "飞天捧莲",
                    subtitle = "初步修复 · 待复核",
                    imageRes = R.drawable.mural_flying_apsara,
                    onClick = { onOpenRecentItem(DefaultMuralData.flyingApsaraProject) }
                )

                HorizontalDivider(color = MuralColors.WarmRule)

                RecentRepairRow(
                    title = "莲花藻井",
                    subtitle = "局部细化 · 已完成",
                    imageRes = R.drawable.mural_lotus_caisson,
                    onClick = { onOpenRecentItem(DefaultMuralData.lotusCaissonProject) }
                )

                Spacer(modifier = Modifier.height(12.dp))
            }

            MuralBottomNavBar(
                selectedTab = MainTab.WORKBENCH,
                onSelectTab = onSelectTab
            )
        }
    }

    if (uiState.showNewRepairSheet) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = onDismissNewRepairSheet,
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
            containerColor = MuralColors.PaperSheet,
            contentColor = MuralColors.InkPrimary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(start = 24.dp, end = 24.dp, bottom = 26.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "选择待修复壁画",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = FontFamily.Serif,
                        fontSize = 20.sp
                    ),
                    color = MuralColors.InkPrimary
                )
                Text(
                    text = "支持从手机相册导入图片，或直接使用内置示例体验完整修复流程。",
                    style = MaterialTheme.typography.bodySmall,
                    color = MuralColors.MutedBrown
                )

                MuralPillButton(
                    text = "从相册导入壁画",
                    iconRes = R.drawable.ic_image_plus,
                    onClick = {
                        onDismissNewRepairSheet()
                        imagePickerLauncher.launch("image/*")
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    SamplePickCard(
                        title = "飞天捧莲",
                        imageRes = R.drawable.mural_flying_apsara,
                        onClick = { onPickSampleForRepair(DefaultMuralData.flyingApsaraProject) },
                        modifier = Modifier.weight(1f)
                    )
                    SamplePickCard(
                        title = "莲花藻井",
                        imageRes = R.drawable.mural_lotus_caisson,
                        onClick = { onPickSampleForRepair(DefaultMuralData.lotusCaissonProject) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun WorkbenchTopHeader() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 22.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(R.drawable.ic_brand_wordmark),
                    contentDescription = "续绘",
                    modifier = Modifier.size(width = 64.dp, height = 30.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Image(
                    painter = painterResource(R.drawable.ic_brand_seal),
                    contentDescription = "修复",
                    modifier = Modifier
                        .size(width = 14.dp, height = 25.dp)
                        .rotate(2f)
                )
            }
            Text(
                text = "修复工作台",
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontFamily = FontFamily.Serif,
                    fontSize = 15.sp,
                    letterSpacing = 1.4.sp
                ),
                color = MuralColors.TealAccent
            )
        }
        HorizontalDivider(color = MuralColors.WarmRule)
    }
}

@Composable
private fun HeroMuralShowcase(onTryClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(248.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Left vertical spine column
        Column(
            modifier = Modifier
                .width(36.dp)
                .fillMaxHeight()
                .padding(vertical = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(35.dp)
                    .border(1.dp, MuralColors.CinnabarPill.copy(alpha = 0.45f), CircleShape)
                    .padding(2.dp)
                    .background(MuralColors.CinnabarPill, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "壹",
                    fontFamily = FontFamily.Serif,
                    fontSize = 15.sp,
                    color = Color(0xFFFFF2D9)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                "飞天捧莲".forEach { ch ->
                    Text(
                        text = ch.toString(),
                        fontFamily = FontFamily.Serif,
                        fontSize = 19.sp,
                        lineHeight = 23.sp,
                        color = MuralColors.TealAccent
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .weight(1f)
                    .background(Color(0x8891744B))
            )
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .rotate(45f)
                    .border(1.dp, Color(0xFF91744B))
                    .background(MuralColors.PaperGradientMid)
            )
        }

        // Right curved hero mural card
        val heroShape = RoundedCornerShape(
            topStart = 4.dp,
            topEnd = 34.dp,
            bottomStart = 4.dp,
            bottomEnd = 4.dp
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(heroShape)
                .clickable(role = Role.Button, onClick = onTryClick)
        ) {
            Image(
                painter = painterResource(R.drawable.mural_flying_apsara),
                contentDescription = "飞天捧莲壁画示例",
                contentScale = ContentScale.Crop,
                alignment = Alignment.TopCenter,
                modifier = Modifier.fillMaxSize()
            )
            Surface(
                onClick = onTryClick,
                shape = RoundedCornerShape(18.dp),
                color = MuralColors.DeepTeal,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(10.dp)
                    .height(35.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 15.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "试用这幅画",
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.5.sp),
                        color = Color(0xFFFCF5E5)
                    )
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_up_right),
                        contentDescription = null,
                        tint = Color(0xFFFCF5E5),
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun RecentRepairRow(
    title: String,
    subtitle: String,
    imageRes: Int,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(imageRes),
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(54.dp)
                .clip(RoundedCornerShape(5.dp))
        )
        Spacer(modifier = Modifier.width(13.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = FontFamily.Serif,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Normal
                ),
                color = MuralColors.InkPrimary
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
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
private fun SamplePickCard(
    title: String,
    imageRes: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = MuralColors.PaperContainerLow,
        border = BorderStroke(1.dp, MuralColors.WarmRule),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(imageRes),
                contentDescription = title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
                    .clip(RoundedCornerShape(6.dp))
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Serif),
                color = MuralColors.InkPrimary
            )
        }
    }
}
