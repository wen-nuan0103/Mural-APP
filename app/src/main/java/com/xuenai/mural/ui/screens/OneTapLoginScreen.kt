package com.xuenai.mural.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xuenai.mural.R
import com.xuenai.mural.ui.components.AgreementCheckboxRow
import com.xuenai.mural.ui.components.BrandLockup
import com.xuenai.mural.ui.components.BrandLockupStyle
import com.xuenai.mural.ui.components.CinnabarPrimaryButton
import com.xuenai.mural.ui.components.FloatingFeedbackPill
import com.xuenai.mural.ui.components.LoginXuanBackground
import com.xuenai.mural.ui.components.ThirdPartyLoginFooter
import com.xuenai.mural.ui.state.AuthUiState
import com.xuenai.mural.ui.theme.MuralColors
import com.xuenai.mural.ui.theme.MuralTheme

@Composable
fun OneTapLoginScreen(
    uiState: AuthUiState,
    onOneTapLoginClick: () -> Unit,
    onSwitchToSmsClick: () -> Unit,
    onAgreementToggle: (Boolean) -> Unit,
    onOpenUserAgreement: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onWeChatClick: () -> Unit,
    onQqClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    LoginXuanBackground(
        ribbonTop = statusBarTop + 56.dp,
        ribbonHeight = 204.dp,
        modifier = modifier
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            val minContentHeight = maxHeight

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = minContentHeight)
                    .padding(horizontal = 30.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(22.dp))

                BrandLockup(style = BrandLockupStyle.LoginRegular)

                // Breathing space for the Dunhuang flying-apsara ribbon band
                Spacer(modifier = Modifier.height(206.dp))

                MaskedPhoneDisplay(
                    phoneText = uiState.oneTapPhoneDisplay,
                    carrierLabel = uiState.carrierLabel
                )

                Spacer(modifier = Modifier.height(34.dp))

                CinnabarPrimaryButton(
                    text = "本机号码一键登录",
                    onClick = onOneTapLoginClick,
                    isLoading = uiState.isSubmitting
                )

                Spacer(modifier = Modifier.height(10.dp))

                SwitchPhoneButton(onClick = onSwitchToSmsClick)

                Spacer(modifier = Modifier.height(10.dp))

                AgreementCheckboxRow(
                    checked = uiState.isAgreementAccepted,
                    onCheckedChange = onAgreementToggle,
                    onOpenUserAgreement = onOpenUserAgreement,
                    onOpenPrivacyPolicy = onOpenPrivacyPolicy
                )

                Spacer(modifier = Modifier.weight(1f, fill = true))
                Spacer(modifier = Modifier.height(24.dp))

                ThirdPartyLoginFooter(
                    onWeChatClick = onWeChatClick,
                    onQqClick = onQqClick
                )

                Spacer(modifier = Modifier.height(26.dp))
            }

            FloatingFeedbackPill(
                message = uiState.feedbackMessage,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 24.dp, vertical = 32.dp)
            )
        }
    }
}

@Composable
private fun MaskedPhoneDisplay(
    phoneText: String,
    carrierLabel: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        val parts = phoneText.split(" ")
        if (parts.size == 3 && parts[1].all { it == '*' }) {
            Row(
                modifier = Modifier.semantics(mergeDescendants = true) {
                    contentDescription = phoneText
                },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = parts[0],
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontSize = 28.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.65.sp
                    ),
                    color = MuralColors.InkNumber
                )
                Text(
                    text = parts[1],
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 2.sp
                    ),
                    color = MuralColors.InkNumber,
                    modifier = Modifier.padding(top = 6.dp)
                )
                Text(
                    text = parts[2],
                    style = MaterialTheme.typography.displaySmall.copy(
                        fontSize = 28.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.65.sp
                    ),
                    color = MuralColors.InkNumber
                )
            }
        } else {
            Text(
                text = phoneText,
                style = MaterialTheme.typography.displaySmall.copy(
                    fontSize = 28.sp,
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.65.sp
                ),
                color = MuralColors.InkNumber
            )
        }

        Spacer(modifier = Modifier.height(6.dp))

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_shield_check),
                contentDescription = null,
                tint = MuralColors.SubInk,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = carrierLabel,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                color = MuralColors.SubInk
            )
        }
    }
}

@Composable
private fun SwitchPhoneButton(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .defaultMinSize(minHeight = 44.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = onClick
            )
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_swap_horiz),
            contentDescription = null,
            tint = MuralColors.LinkTeal,
            modifier = Modifier.size(15.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "使用其他手机号",
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            ),
            color = MuralColors.LinkTeal
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun OneTapLoginScreenPreview() {
    MuralTheme {
        OneTapLoginScreen(
            uiState = AuthUiState(),
            onOneTapLoginClick = {},
            onSwitchToSmsClick = {},
            onAgreementToggle = {},
            onOpenUserAgreement = {},
            onOpenPrivacyPolicy = {},
            onWeChatClick = {},
            onQqClick = {}
        )
    }
}
