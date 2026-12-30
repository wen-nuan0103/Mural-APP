package com.xuenai.mural.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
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
import com.xuenai.mural.ui.state.ReworkVersion
import com.xuenai.mural.ui.theme.MuralColors
import com.xuenai.mural.ui.util.MuralBitmapHelper
import kotlin.math.roundToInt

private const val VER_SRC_X = 65
private const val VER_SRC_Y = 335
private const val VER_SRC_W = 490
private const val VER_SRC_H = 400

@Composable
fun SelectVersionScreen(
    uiState: MainAppUiState,
    onBackClick: () -> Unit,
    onSelectVersion: (ReworkVersion) -> Unit,
    onUseVersionClick: () -> Unit,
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

    WorkbenchXuanBackground(modifier = modifier) {
        Column(modifier = Modifier.fillMaxSize()) {
            MuralAppTopBar(
                title = "选择版本",
                onBack = onBackClick
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val srcW = VER_SRC_W.coerceAtMost(bitmap.width)
                    val srcH = VER_SRC_H.coerceAtMost(bitmap.height)
                    val srcX = VER_SRC_X.coerceIn(0, (bitmap.width - srcW).coerceAtLeast(0))
                    val srcY = VER_SRC_Y.coerceIn(0, (bitmap.height - srcH).coerceAtLeast(0))

                    drawImage(
                        image = bitmap,
                        srcOffset = IntOffset(srcX, srcY),
                        srcSize = IntSize(srcW, srcH),
                        dstOffset = IntOffset.Zero,
                        dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt())
                    )

                    if (uiState.selectedReworkVersion == ReworkVersion.PREVIOUS) {
                        fun mapX(ix: Float) = (ix - VER_SRC_X) / VER_SRC_W * size.width
                        fun mapY(iy: Float) = (iy - VER_SRC_Y) / VER_SRC_H * size.height

                        val v1Mend = Path().apply {
                            moveTo(mapX(270f), mapY(578f))
                            quadraticTo(mapX(294f), mapY(568f), mapX(347f), mapY(573f))
                            lineTo(mapX(341f), mapY(581f))
                            lineTo(mapX(308f), mapY(585f))
                            lineTo(mapX(280f), mapY(580f))
                            close()
                        }
                        drawPath(v1Mend, color = Color(0xCC454965))
                        drawPath(v1Mend, color = Color(0xFF463F37), style = Stroke(width = 1.5.dp.toPx()))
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
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ReworkVersion.entries.forEach { version ->
                        val selected = version == uiState.selectedReworkVersion
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onSelectVersion(version) }
                                .padding(top = 6.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = version.label,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontSize = 15.sp,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                ),
                                color = if (selected) MuralColors.TealAccent else Color(0xFF68543E),
                                modifier = Modifier.padding(bottom = 10.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .width(34.dp)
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
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.mural_flying_apsara),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(6.dp))
                    )
                    Column {
                        Text(
                            text = uiState.activeProject.title,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = FontFamily.Serif,
                                fontSize = 19.sp
                            ),
                            color = MuralColors.InkPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "两个版本都会保留在档案中。",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                            color = MuralColors.MutedBrown
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                MuralPillButton(
                    text = uiState.selectedReworkVersion.ctaLabel,
                    iconRes = R.drawable.ic_check,
                    onClick = onUseVersionClick,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
