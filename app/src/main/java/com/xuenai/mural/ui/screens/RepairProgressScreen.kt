package com.xuenai.mural.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xuenai.mural.R
import com.xuenai.mural.ui.components.DiamondBandDivider
import com.xuenai.mural.ui.components.MuralAppTopBar
import com.xuenai.mural.ui.components.MuralPillButton
import com.xuenai.mural.ui.components.NightApsaraBackground
import com.xuenai.mural.ui.state.MainAppUiState
import com.xuenai.mural.ui.theme.MuralColors

@Composable
fun RepairProgressScreen(
    uiState: MainAppUiState,
    onBackToWorkbenchClick: () -> Unit,
    onInspectResultClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "lotusOrbit")
    val orbitAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbitAngle"
    )

    val stepTitle = when (uiState.progressStepIndex) {
        0 -> "正在初步修复"
        1 -> "正在结构引导"
        else -> "正在局部细化"
    }

    NightApsaraBackground(modifier = modifier) {
        Column(modifier = Modifier.fillMaxSize()) {
            MuralAppTopBar(
                title = "修复进度",
                onBack = onBackToWorkbenchClick,
                isNight = true
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Circular lotus caisson with rotating double gold orbital rings
                Box(
                    modifier = Modifier
                        .size(262.dp)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onInspectResultClick
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val outerR = size.minDimension / 2f - 4.dp.toPx()
                        val innerR = outerR - 10.dp.toPx()

                        drawCircle(
                            color = MuralColors.NightGold.copy(alpha = 0.35f),
                            radius = outerR,
                            center = center,
                            style = Stroke(width = 1.dp.toPx())
                        )
                        drawCircle(
                            color = MuralColors.NightGold.copy(alpha = 0.25f),
                            radius = innerR,
                            center = center,
                            style = Stroke(width = 1.5.dp.toPx())
                        )

                        rotate(degrees = orbitAngle, pivot = center) {
                            drawArc(
                                color = MuralColors.NightGold,
                                startAngle = -90f,
                                sweepAngle = 140f,
                                useCenter = false,
                                topLeft = Offset(center.x - innerR, center.y - innerR),
                                size = Size(innerR * 2f, innerR * 2f),
                                style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                            )
                            val dotAngleRad = Math.toRadians(-90.0 + 140.0)
                            val dotPos = Offset(
                                x = center.x + innerR * kotlin.math.cos(dotAngleRad).toFloat(),
                                y = center.y + innerR * kotlin.math.sin(dotAngleRad).toFloat()
                            )
                            drawCircle(
                                color = Color(0xFFEDD29C),
                                radius = 4.5.dp.toPx(),
                                center = dotPos
                            )
                        }
                    }

                    Image(
                        painter = painterResource(R.drawable.mural_lotus_caisson),
                        contentDescription = "修复进度图腾",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(208.dp)
                            .clip(CircleShape)
                            .border(1.dp, MuralColors.NightGold, CircleShape)
                    )
                }

                Spacer(modifier = Modifier.height(26.dp))

                Text(
                    text = stepTitle,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = FontFamily.Serif,
                        fontSize = 26.sp,
                        letterSpacing = 1.6.sp
                    ),
                    color = MuralColors.NightOnSurface
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = "${uiState.activeProject.title} · 衣带局部",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFEAD4AB)
                )

                Spacer(modifier = Modifier.height(18.dp))

                DiamondBandDivider(isNight = true)

                Spacer(modifier = Modifier.height(20.dp))

                RepairStageStepper(activeStep = uiState.progressStepIndex)

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = "离开本页后，可在档案中查看进度。",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                    color = MuralColors.NightOnSurfaceMuted.copy(alpha = 0.88f),
                    textAlign = TextAlign.Center
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 22.dp, vertical = 14.dp)
            ) {
                MuralPillButton(
                    text = "返回工作台",
                    isNight = true,
                    onClick = onBackToWorkbenchClick,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun RepairStageStepper(activeStep: Int) {
    val labels = listOf("初步修复", "结构引导", "局部细化")

    Box(modifier = Modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 52.dp)
                .padding(top = 18.dp)
                .height(1.dp)
                .background(Color(0x5EEED4AC))
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            labels.forEachIndexed { index, label ->
                val isCurrent = index == activeStep
                val isDone = index < activeStep

                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(
                                if (isCurrent) MuralColors.CinnabarPill else MuralColors.DeepTeal
                            )
                            .border(
                                width = 1.dp,
                                color = if (isCurrent) MuralColors.NightGold else Color(0xFFD4B680),
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isDone) {
                            Icon(
                                painter = painterResource(R.drawable.ic_check),
                                contentDescription = null,
                                tint = MuralColors.NightGold,
                                modifier = Modifier.size(15.dp)
                            )
                        } else {
                            Text(
                                text = "0${index + 1}",
                                fontFamily = FontFamily.Serif,
                                fontSize = 13.sp,
                                color = if (isCurrent) Color(0xFFFFF9E6) else MuralColors.NightOnSurface
                            )
                        }
                    }

                    Text(
                        text = label,
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.5.sp),
                        color = if (isCurrent) Color(0xFFF3D49B) else Color(0xFFDFD3BB)
                    )
                }
            }
        }
    }
}
