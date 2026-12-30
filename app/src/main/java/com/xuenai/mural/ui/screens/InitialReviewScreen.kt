package com.xuenai.mural.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xuenai.mural.R
import com.xuenai.mural.ui.components.MuralAppTopBar
import com.xuenai.mural.ui.components.MuralArtworkView
import com.xuenai.mural.ui.components.MuralOverlayStage
import com.xuenai.mural.ui.components.MuralPillButton
import com.xuenai.mural.ui.components.WorkbenchXuanBackground
import com.xuenai.mural.ui.state.MainAppUiState
import com.xuenai.mural.ui.theme.MuralColors

@Composable
fun InitialReviewScreen(
    uiState: MainAppUiState,
    onBackClick: () -> Unit,
    onSensitivityClick: () -> Unit,
    onAdjustContourClick: () -> Unit,
    onContinueRefineClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val project = uiState.activeProject
    var isHoldingOriginal by remember { mutableStateOf(false) }

    WorkbenchXuanBackground(modifier = modifier) {
        Column(modifier = Modifier.fillMaxSize()) {
            MuralAppTopBar(
                title = "初修复核",
                onBack = onBackClick,
                trailing = {
                    Text(
                        text = "初修敏感性",
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 14.sp),
                        color = MuralColors.TealAccent,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = onSensitivityClick)
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    )
                }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                MuralArtworkView(
                    sampleKind = project.sampleKind,
                    overlayStage = if (isHoldingOriginal) {
                        MuralOverlayStage.ORIGINAL_DAMAGED
                    } else {
                        MuralOverlayStage.ROUGH_REPAIR
                    },
                    customUriString = project.customUriString,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1122f / 1402f)
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 22.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = project.title,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = FontFamily.Serif,
                                fontSize = 18.sp
                            ),
                            color = MuralColors.InkPrimary
                        )

                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .pointerInput(Unit) {
                                    detectTapGestures(
                                        onPress = {
                                            isHoldingOriginal = true
                                            try {
                                                awaitRelease()
                                            } finally {
                                                isHoldingOriginal = false
                                            }
                                        }
                                    )
                                }
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_eye),
                                contentDescription = null,
                                tint = MuralColors.TealAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isHoldingOriginal) "松开看初修" else "按住看原图",
                                style = MaterialTheme.typography.labelMedium.copy(fontSize = 14.sp),
                                color = MuralColors.TealAccent
                            )
                        }
                    }

                    HorizontalDivider(color = MuralColors.WarmRule)
                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "衣带的弧线接上了吗？",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = FontFamily.Serif,
                            fontSize = 21.sp
                        ),
                        color = MuralColors.InkPrimary
                    )
                    Spacer(modifier = Modifier.height(7.dp))
                    Text(
                        text = "若蓝色披帛边缘错位，可手动调整轮廓。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MuralColors.MutedBrown
                    )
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
                    text = "调整轮廓",
                    iconRes = R.drawable.ic_pen_tool,
                    outlined = true,
                    onClick = onAdjustContourClick,
                    modifier = Modifier.weight(1f)
                )
                MuralPillButton(
                    text = "继续细化",
                    trailingIconRes = R.drawable.ic_arrow_right,
                    onClick = onContinueRefineClick,
                    modifier = Modifier.weight(1.08f)
                )
            }
        }
    }
}
