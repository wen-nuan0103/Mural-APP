package com.xuenai.mural.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xuenai.mural.R
import com.xuenai.mural.ui.components.MuralAppTopBar
import com.xuenai.mural.ui.components.MuralBottomNavBar
import com.xuenai.mural.ui.components.MuralPillButton
import com.xuenai.mural.ui.components.WorkbenchXuanBackground
import com.xuenai.mural.ui.state.AvatarOption
import com.xuenai.mural.ui.state.MainAppUiState
import com.xuenai.mural.ui.state.MainTab
import com.xuenai.mural.ui.state.MuralSampleKind
import com.xuenai.mural.ui.theme.MuralColors

@Composable
fun ProfileScreen(
    uiState: MainAppUiState,
    accountSummary: String,
    onEditProfileClick: () -> Unit,
    onOpenArchiveClick: () -> Unit,
    onOpenAccountInfoClick: () -> Unit,
    onDismissAccountInfo: () -> Unit,
    onOpenColorCardsClick: () -> Unit,
    onOpenAboutClick: () -> Unit,
    onDismissAbout: () -> Unit,
    onSignOutClick: () -> Unit,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    WorkbenchXuanBackground(modifier = modifier, showLotusWatermark = false) {
        Column(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                // Full-bleed mural hero banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(276.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.mural_flying_apsara),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        alignment = Alignment.TopCenter,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    0.0f to Color(0xB8103839),
                                    0.85f to Color.Transparent
                                )
                            )
                            .background(
                                Brush.verticalGradient(
                                    0.0f to Color(0x8A102C2E),
                                    0.28f to Color.Transparent,
                                    0.45f to Color.Transparent,
                                    1.0f to Color(0xCC102C2E)
                                )
                            )
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .statusBarsPadding()
                            .padding(horizontal = 24.dp, vertical = 20.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "我的",
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = FontFamily.Serif,
                                fontSize = 28.sp
                            ),
                            color = Color(0xFFFCF5E5)
                        )

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            AvatarImage(
                                option = uiState.avatarOption,
                                modifier = Modifier
                                    .size(68.dp)
                                    .clip(CircleShape)
                                    .border(2.dp, MuralColors.XuanPaperWarm, CircleShape)
                            )
                            Spacer(modifier = Modifier.width(15.dp))
                            Column {
                                Text(
                                    text = uiState.userNickname,
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontFamily = FontFamily.Serif,
                                        fontSize = 22.sp
                                    ),
                                    color = Color(0xFFFCF5E5)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .clickable(onClick = onEditProfileClick)
                                        .padding(vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "编辑资料",
                                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.5.sp),
                                        color = Color(0xFFEEE0C7)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        painter = painterResource(R.drawable.ic_chevron_right),
                                        contentDescription = null,
                                        tint = Color(0xFFEEE0C7),
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Column(modifier = Modifier.padding(horizontal = 22.dp)) {
                    Spacer(modifier = Modifier.height(18.dp))

                    // Deep-teal archive shortcut card
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(MuralColors.DeepTeal)
                            .clickable(onClick = onOpenArchiveClick)
                    ) {
                        Image(
                            painter = painterResource(R.drawable.mural_lotus_caisson),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .offset(x = 34.dp, y = (-50).dp)
                                .size(190.dp)
                                .clip(CircleShape)
                                .alpha(0.18f)
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_nav_archive),
                                contentDescription = null,
                                tint = Color(0xFFFCF4DE),
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(15.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "修复档案",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = FontFamily.Serif,
                                        fontSize = 19.sp
                                    ),
                                    color = Color(0xFFFCF4DE)
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = "查看壁画与历史版本",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                                    color = Color(0xFFE7D7B1)
                                )
                            }
                            Icon(
                                painter = painterResource(R.drawable.ic_chevron_right),
                                contentDescription = null,
                                tint = Color(0xFFFCF4DE),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    ProfileMenuRow(
                        iconRes = R.drawable.ic_nav_profile,
                        title = "账户信息",
                        onClick = onOpenAccountInfoClick
                    )
                    HorizontalDivider(color = MuralColors.WarmRule)
                    ProfileMenuRow(
                        iconRes = R.drawable.ic_nav_palette,
                        title = "我的色卡",
                        onClick = onOpenColorCardsClick
                    )
                    HorizontalDivider(color = MuralColors.WarmRule)
                    ProfileMenuRow(
                        iconRes = R.drawable.ic_info,
                        title = "关于续绘",
                        onClick = onOpenAboutClick
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    OutlinedButton(
                        onClick = onSignOutClick,
                        shape = RoundedCornerShape(25.dp),
                        border = BorderStroke(1.dp, Color(0x49785134)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Text(
                            text = "退出登录",
                            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp),
                            color = MuralColors.CinnabarPill
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }

            MuralBottomNavBar(
                selectedTab = MainTab.PROFILE,
                onSelectTab = onSelectTab
            )
        }
    }

    if (uiState.showAccountInfoDialog) {
        AlertDialog(
            onDismissRequest = onDismissAccountInfo,
            containerColor = MuralColors.PaperSheet,
            title = {
                Text(
                    text = "账户信息",
                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = FontFamily.Serif),
                    color = MuralColors.InkPrimary
                )
            },
            text = {
                Text(
                    text = "当前昵称：${uiState.userNickname}\n登录方式：$accountSummary\n已收藏色卡：${uiState.savedPalettes.size} 组",
                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 24.sp),
                    color = MuralColors.MutedBrown
                )
            },
            confirmButton = {
                TextButton(onClick = onDismissAccountInfo) {
                    Text("知道了", color = MuralColors.TealAccent)
                }
            }
        )
    }

    if (uiState.showAboutDialog) {
        AlertDialog(
            onDismissRequest = onDismissAbout,
            containerColor = MuralColors.PaperSheet,
            title = {
                Text(
                    text = "关于续绘",
                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = FontFamily.Serif),
                    color = MuralColors.InkPrimary
                )
            },
            text = {
                Text(
                    text = "「续绘」专注于壁画数字修复流程中的缺损标注、轮廓引导、阶段对比、区域敏感性分析及壁画矿物取色记录。修复结果为数字推演示意，原图单独保存。",
                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 24.sp),
                    color = MuralColors.MutedBrown
                )
            },
            confirmButton = {
                TextButton(onClick = onDismissAbout) {
                    Text("关闭", color = MuralColors.TealAccent)
                }
            }
        )
    }
}

@Composable
private fun ProfileMenuRow(
    iconRes: Int,
    title: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = MuralColors.TealAccent,
            modifier = Modifier.size(18.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.5.sp),
            color = MuralColors.InkPrimary,
            modifier = Modifier.weight(1f)
        )
        Icon(
            painter = painterResource(R.drawable.ic_chevron_right),
            contentDescription = null,
            tint = MuralColors.MutedBrown,
            modifier = Modifier.size(17.dp)
        )
    }
}

@Composable
fun EditProfileScreen(
    uiState: MainAppUiState,
    onBackClick: () -> Unit,
    onSaveProfile: (String, AvatarOption) -> Unit,
    modifier: Modifier = Modifier
) {
    var draftNickname by remember(uiState.userNickname) { mutableStateOf(uiState.userNickname) }
    var draftAvatar by remember(uiState.avatarOption) { mutableStateOf(uiState.avatarOption) }

    WorkbenchXuanBackground(modifier = modifier) {
        Column(modifier = Modifier.fillMaxSize()) {
            MuralAppTopBar(
                title = "编辑资料",
                onBack = onBackClick
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Lower mountain-pagoda strip
                Image(
                    painter = painterResource(R.drawable.mural_flying_apsara),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.BottomCenter,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(226.dp)
                )

                AvatarImage(
                    option = draftAvatar,
                    modifier = Modifier
                        .offset(y = (-48).dp)
                        .size(96.dp)
                        .clip(CircleShape)
                        .border(4.dp, Color(0xFFF8EFDF), CircleShape)
                        .clickable {
                            val entries = AvatarOption.entries
                            val next = entries[(entries.indexOf(draftAvatar) + 1) % entries.size]
                            draftAvatar = next
                        }
                )

                Column(
                    modifier = Modifier
                        .offset(y = (-34).dp)
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "更换头像",
                        style = MaterialTheme.typography.labelMedium,
                        color = MuralColors.TealAccent,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable {
                                val entries = AvatarOption.entries
                                draftAvatar = entries[(entries.indexOf(draftAvatar) + 1) % entries.size]
                            }
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(22.dp))

                    Text(
                        text = "昵称",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.5.sp),
                        color = MuralColors.MutedBrown,
                        modifier = Modifier.align(Alignment.Start)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = draftNickname,
                        onValueChange = { if (it.length <= 12) draftNickname = it },
                        singleLine = true,
                        leadingIcon = {
                            Icon(
                                painter = painterResource(R.drawable.ic_nav_profile),
                                contentDescription = null,
                                tint = MuralColors.TealAccent,
                                modifier = Modifier.size(19.dp)
                            )
                        },
                        shape = RoundedCornerShape(9.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_info),
                            contentDescription = null,
                            tint = MuralColors.CinnabarPill,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "昵称将出现在你的修复档案里。",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                            color = Color(0xFF69583E)
                        )
                    }

                    Spacer(modifier = Modifier.height(34.dp))

                    MuralPillButton(
                        text = "保存修改",
                        iconRes = R.drawable.ic_check,
                        onClick = { onSaveProfile(draftNickname, draftAvatar) },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

@Composable
private fun AvatarImage(
    option: AvatarOption,
    modifier: Modifier = Modifier
) {
    Image(
        painter = painterResource(
            if (option.sampleKind == MuralSampleKind.LOTUS_CAISSON) {
                R.drawable.mural_lotus_caisson
            } else R.drawable.mural_flying_apsara
        ),
        contentDescription = option.label,
        contentScale = ContentScale.Crop,
        alignment = when (option.sampleKind) {
            MuralSampleKind.MOUNTAIN_PAGODA -> Alignment.BottomEnd
            MuralSampleKind.FLYING_APSARA -> Alignment.TopCenter
            else -> Alignment.Center
        },
        modifier = modifier
    )
}
