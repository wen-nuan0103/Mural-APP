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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.xuenai.mural.R
import com.xuenai.mural.ui.components.CinnabarSeal
import com.xuenai.mural.ui.components.MuralAppTopBar
import com.xuenai.mural.ui.components.MuralArtworkView
import com.xuenai.mural.ui.components.MuralOverlayStage
import com.xuenai.mural.ui.components.MuralPillButton
import com.xuenai.mural.ui.components.RestorationNoteVignette
import com.xuenai.mural.ui.components.WorkbenchXuanBackground
import com.xuenai.mural.ui.state.MainAppUiState
import com.xuenai.mural.ui.theme.MuralColors
import com.xuenai.mural.ui.util.MuralBitmapHelper

@Composable
fun RateExportScreen(
    uiState: MainAppUiState,
    onBackClick: () -> Unit,
    onSelectStar: (Int) -> Unit,
    onSaveToAlbum: (String) -> Unit,
    onExportError: (String) -> Unit,
    onOpenRestorationNote: () -> Unit,
    onDismissRestorationNote: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val project = uiState.activeProject

    WorkbenchXuanBackground(modifier = modifier) {
        Column(modifier = Modifier.fillMaxSize()) {
            MuralAppTopBar(
                title = "评价与导出",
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
                    sampleKind = project.sampleKind,
                    overlayStage = MuralOverlayStage.CLEAN,
                    customUriString = project.customUriString,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1122f / 1402f)
                        .shadow(4.dp, RoundedCornerShape(8.dp))
                        .clip(RoundedCornerShape(8.dp))
                )

                Spacer(modifier = Modifier.height(14.dp))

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
                                fontSize = 23.sp
                            ),
                            color = MuralColors.InkPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "数字修复推演，仅供参考。",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                            color = MuralColors.MutedBrown
                        )
                    }
                    CinnabarSeal(topChar = '示', bottomChar = '例')
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "本次效果如何？",
                        style = MaterialTheme.typography.titleMedium.copy(fontSize = 15.5.sp),
                        color = MuralColors.InkPrimary
                    )
                    Text(
                        text = "选填",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                        color = MuralColors.MutedBrown
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    for (star in 1..5) {
                        val filled = star <= uiState.selectedRating
                        IconButton(
                            onClick = { onSelectStar(star) },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                painter = painterResource(
                                    if (filled) R.drawable.ic_star_filled else R.drawable.ic_star
                                ),
                                contentDescription = "$star 星",
                                tint = if (filled) Color(0xFFCB9C55) else Color(0xFF93652D),
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = MuralColors.WarmRule)
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "保存内容",
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.5.sp),
                        color = MuralColors.InkPrimary
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_image),
                            contentDescription = null,
                            tint = MuralColors.TealAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "修复图 PNG",
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 14.sp),
                            color = MuralColors.TealAccent
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 22.dp, vertical = 14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                MuralPillButton(
                    text = "保存到相册",
                    iconRes = R.drawable.ic_download,
                    onClick = {
                        MuralBitmapHelper.saveMuralPngToGallery(
                            context = context,
                            title = project.title,
                            sampleKind = project.sampleKind,
                            customUri = project.customUriString,
                            asRestorationNote = false
                        ).onSuccess { fileName ->
                            onSaveToAlbum(fileName)
                        }.onFailure { err ->
                            onExportError(err.message ?: "保存失败")
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "制作修复手记",
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 14.5.sp),
                    color = MuralColors.TealAccent,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onOpenRestorationNote)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }
    }

    if (uiState.showRestorationNoteDialog) {
        Dialog(onDismissRequest = onDismissRestorationNote) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MuralColors.XuanPaperWarm,
                shadowElevation = 12.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(R.drawable.mural_flying_apsara),
                            contentDescription = project.title,
                            contentScale = ContentScale.Crop,
                            alignment = Alignment.TopCenter,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                        )
                        IconButton(
                            onClick = onDismissRestorationNote,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp)
                                .size(34.dp)
                                .clip(RoundedCornerShape(17.dp))
                                .background(Color(0x99183F3B))
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_close),
                                contentDescription = "关闭",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = project.title,
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontFamily = FontFamily.Serif,
                                fontSize = 23.sp,
                                letterSpacing = 3.sp
                            ),
                            color = MuralColors.InkPrimary
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        RestorationNoteVignette(
                            modifier = Modifier.size(width = 172.dp, height = 76.dp)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = "续绘 · 修复手记",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 13.sp,
                                    letterSpacing = 1.4.sp
                                ),
                                color = MuralColors.TealAccent
                            )
                            CinnabarSeal(topChar = '摹', bottomChar = '绘')
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        MuralPillButton(
                            text = "保存手记到相册",
                            iconRes = R.drawable.ic_download,
                            onClick = {
                                MuralBitmapHelper.saveMuralPngToGallery(
                                    context = context,
                                    title = project.title,
                                    sampleKind = project.sampleKind,
                                    customUri = project.customUriString,
                                    asRestorationNote = true
                                ).onSuccess { fileName ->
                                    onDismissRestorationNote()
                                    onSaveToAlbum(fileName)
                                }.onFailure { err ->
                                    onExportError(err.message ?: "手记保存失败")
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}
