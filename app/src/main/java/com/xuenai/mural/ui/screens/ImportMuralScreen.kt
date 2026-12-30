package com.xuenai.mural.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xuenai.mural.R
import com.xuenai.mural.ui.components.CinnabarSeal
import com.xuenai.mural.ui.components.MuralAppTopBar
import com.xuenai.mural.ui.components.MuralArtworkView
import com.xuenai.mural.ui.components.MuralOverlayStage
import com.xuenai.mural.ui.components.MuralPillButton
import com.xuenai.mural.ui.components.WorkbenchXuanBackground
import com.xuenai.mural.ui.state.MainAppUiState
import com.xuenai.mural.ui.theme.MuralColors

@Composable
fun ImportMuralScreen(
    uiState: MainAppUiState,
    onBackClick: () -> Unit,
    onReselectClick: () -> Unit,
    onStartMarkDamageClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val project = uiState.activeProject

    WorkbenchXuanBackground(modifier = modifier) {
        Column(modifier = Modifier.fillMaxSize()) {
            MuralAppTopBar(
                title = "导入壁画",
                onBack = onBackClick,
                trailing = {
                    Text(
                        text = "重新选择",
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 14.sp),
                        color = MuralColors.TealAccent,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = onReselectClick)
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 22.dp)
            ) {
                Spacer(modifier = Modifier.height(6.dp))

                MuralArtworkView(
                    sampleKind = project.sampleKind,
                    overlayStage = MuralOverlayStage.ORIGINAL_DAMAGED,
                    customUriString = project.customUriString,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1122f / 1402f)
                        .shadow(6.dp, RoundedCornerShape(8.dp))
                        .clip(RoundedCornerShape(8.dp))
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = project.title,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = FontFamily.Serif,
                                fontSize = 24.sp
                            ),
                            color = MuralColors.InkPrimary
                        )
                        Spacer(modifier = Modifier.height(5.dp))
                        Text(
                            text = project.subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MuralColors.MutedBrown
                        )
                    }
                    CinnabarSeal(topChar = '示', bottomChar = '例')
                }

                Spacer(modifier = Modifier.height(14.dp))
                HorizontalDivider(color = MuralColors.WarmRule)
                Spacer(modifier = Modifier.height(13.dp))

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
                        text = "原图单独保存，后续操作只修改副本。",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                        color = Color(0xFF69583E)
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 22.dp, vertical = 14.dp)
            ) {
                MuralPillButton(
                    text = "标注缺损",
                    iconRes = R.drawable.ic_brush,
                    onClick = onStartMarkDamageClick,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
