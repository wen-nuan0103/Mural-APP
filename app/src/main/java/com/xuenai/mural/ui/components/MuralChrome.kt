package com.xuenai.mural.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xuenai.mural.R
import com.xuenai.mural.ui.state.MainTab
import com.xuenai.mural.ui.theme.MuralColors

@Composable
fun MuralAppTopBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    isNight: Boolean = false,
    backContentDescription: String = "返回",
    trailing: @Composable RowScope.() -> Unit = {}
) {
    val tintColor = if (isNight) MuralColors.NightOnSurface else MuralColors.InkPrimary

    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(start = 10.dp, end = 16.dp, top = 4.dp, bottom = 6.dp)
            .height(48.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.size(44.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_back),
                contentDescription = backContentDescription,
                tint = tintColor,
                modifier = Modifier.size(21.dp)
            )
        }
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(
                fontFamily = FontFamily.Serif,
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.4.sp
            ),
            color = tintColor
        )
        Spacer(modifier = Modifier.weight(1f))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            content = trailing
        )
    }
}

@Composable
fun MuralPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconRes: Int? = null,
    trailingIconRes: Int? = null,
    outlined: Boolean = false,
    isNight: Boolean = false,
    enabled: Boolean = true
) {
    val shape = RoundedCornerShape(25.dp)

    if (outlined) {
        OutlinedButton(
            onClick = onClick,
            enabled = enabled,
            shape = shape,
            border = BorderStroke(
                width = 1.dp,
                color = if (isNight) MuralColors.NightGold else Color(0x8632625E)
            ),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = if (isNight) Color.Transparent else Color(0x9CFFF9E8),
                contentColor = if (isNight) MuralColors.NightOnSurface else MuralColors.TealAccent
            ),
            contentPadding = PaddingValues(horizontal = 16.dp),
            modifier = modifier.height(50.dp)
        ) {
            PillButtonInnerContent(
                text = text,
                iconRes = iconRes,
                trailingIconRes = trailingIconRes,
                tint = if (isNight) MuralColors.NightOnSurface else MuralColors.TealAccent
            )
        }
    } else {
        Button(
            onClick = onClick,
            enabled = enabled,
            shape = shape,
            border = BorderStroke(
                width = 1.dp,
                color = if (isNight) MuralColors.NightGold else MuralColors.CinnabarPillBorder
            ),
            colors = ButtonDefaults.buttonColors(
                containerColor = MuralColors.CinnabarPill,
                contentColor = Color(0xFFFFF9EA),
                disabledContainerColor = MuralColors.CinnabarPill.copy(alpha = 0.55f),
                disabledContentColor = Color(0xAAFFF9EA)
            ),
            contentPadding = PaddingValues(horizontal = 18.dp),
            modifier = modifier.height(50.dp)
        ) {
            PillButtonInnerContent(
                text = text,
                iconRes = iconRes,
                trailingIconRes = trailingIconRes,
                tint = Color(0xFFFFF9EA)
            )
        }
    }
}

@Composable
private fun PillButtonInnerContent(
    text: String,
    iconRes: Int?,
    trailingIconRes: Int?,
    tint: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (iconRes != null) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 15.5.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.5.sp
            ),
            color = tint,
            maxLines = 1
        )
        if (trailingIconRes != null) {
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                painter = painterResource(trailingIconRes),
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun CinnabarSeal(
    topChar: Char,
    bottomChar: Char,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .rotate(2.5f)
            .background(MuralColors.CinnabarPill, RoundedCornerShape(2.dp))
            .border(0.8.dp, MuralColors.CinnabarPill, RoundedCornerShape(2.dp))
            .padding(1.5.dp)
            .border(0.7.dp, MuralColors.SealCreamBorder, RoundedCornerShape(1.dp))
            .padding(horizontal = 3.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = topChar.toString(),
                fontFamily = FontFamily.Serif,
                fontSize = 10.sp,
                lineHeight = 11.sp,
                color = MuralColors.SealCreamText
            )
            Text(
                text = bottomChar.toString(),
                fontFamily = FontFamily.Serif,
                fontSize = 10.sp,
                lineHeight = 11.sp,
                color = MuralColors.SealCreamText
            )
        }
    }
}

@Composable
fun DiamondBandDivider(
    modifier: Modifier = Modifier,
    isNight: Boolean = false
) {
    val color = if (isNight) MuralColors.NightGold.copy(alpha = 0.72f) else MuralColors.DiamondBronze.copy(alpha = 0.72f)

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(6.dp)
                .rotate(45f)
                .border(1.dp, color)
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp)
                .height(0.8.dp)
                .background(color.copy(alpha = 0.55f))
        )
        Text(
            text = "✦",
            color = color,
            fontSize = 12.sp
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp)
                .height(0.8.dp)
                .background(color.copy(alpha = 0.55f))
        )
        Box(
            modifier = Modifier
                .size(6.dp)
                .rotate(45f)
                .border(1.dp, color)
        )
    }
}

@Composable
fun MuralBottomNavBar(
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(15.dp),
            color = MuralColors.NavBarBg,
            border = BorderStroke(1.dp, MuralColors.NavBarBorder),
            shadowElevation = 3.dp,
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                MainTab.entries.forEach { tab ->
                    val selected = tab == selectedTab
                    val activeTeal = Color(0xFF104247)
                    val inactiveMuted = Color(0xFF7D7265)
                    val labelColor = if (selected) activeTeal else inactiveMuted

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                role = Role.Tab,
                                onClick = { onSelectTab(tab) }
                            )
                            .padding(vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            painter = painterResource(
                                if (selected) tab.activeIconRes else tab.inactiveIconRes
                            ),
                            contentDescription = tab.label,
                            tint = if (selected) Color.Unspecified else inactiveMuted,
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 12.sp,
                                lineHeight = 14.sp,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                            ),
                            color = labelColor
                        )
                        if (selected) {
                            Box(
                                modifier = Modifier
                                    .width(14.dp)
                                    .height(2.dp)
                                    .background(Color(0xFFAD492F), RoundedCornerShape(1.dp))
                            )
                        } else {
                            Spacer(modifier = Modifier.height(2.dp))
                        }
                    }
                }
            }
        }
    }
}
