package com.xuenai.mural.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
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
fun SmsLoginScreen(
    uiState: AuthUiState,
    onBackClick: () -> Unit,
    onPhoneChange: (String) -> Unit,
    onCodeChange: (String) -> Unit,
    onGetCodeClick: () -> Unit,
    onLoginSubmitClick: () -> Unit,
    onAgreementToggle: (Boolean) -> Unit,
    onOpenUserAgreement: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    onWeChatClick: () -> Unit,
    onQqClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val statusBarTop = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()

    LoginXuanBackground(
        ribbonTop = statusBarTop + 34.dp,
        ribbonHeight = 186.dp,
        modifier = modifier
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            val minContentHeight = maxHeight

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = minContentHeight)
            ) {
                SmsTopBar(onBackClick = onBackClick)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 30.dp)
                ) {
                    // Breathing space for the compact ribbon band
                    Spacer(modifier = Modifier.height(176.dp))

                    Text(
                        text = "验证码登录",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontSize = 23.sp,
                            fontWeight = FontWeight.SemiBold
                        ),
                        color = MuralColors.InkTeal
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    PhoneUnderlineField(
                        value = uiState.smsPhoneInput,
                        onValueChange = onPhoneChange
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    VerificationCodeUnderlineField(
                        value = uiState.smsCodeInput,
                        onValueChange = onCodeChange,
                        countdownSeconds = uiState.countdownSeconds,
                        onGetCodeClick = onGetCodeClick,
                        onDone = onLoginSubmitClick
                    )

                    Spacer(modifier = Modifier.height(26.dp))

                    CinnabarPrimaryButton(
                        text = "登录",
                        onClick = onLoginSubmitClick,
                        isLoading = uiState.isSubmitting
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    AgreementCheckboxRow(
                        checked = uiState.isAgreementAccepted,
                        onCheckedChange = onAgreementToggle,
                        onOpenUserAgreement = onOpenUserAgreement,
                        onOpenPrivacyPolicy = onOpenPrivacyPolicy,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Spacer(modifier = Modifier.weight(1f, fill = true))
                Spacer(modifier = Modifier.height(24.dp))

                ThirdPartyLoginFooter(
                    onWeChatClick = onWeChatClick,
                    onQqClick = onQqClick,
                    modifier = Modifier.padding(horizontal = 30.dp)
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
private fun SmsTopBar(onBackClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 10.dp, end = 10.dp, top = 4.dp)
            .height(44.dp)
    ) {
        IconButton(
            onClick = onBackClick,
            modifier = Modifier
                .align(Alignment.CenterStart)
                .size(46.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_chevron_left),
                contentDescription = "返回本机号码登录",
                tint = MuralColors.InkTeal,
                modifier = Modifier.size(24.dp)
            )
        }

        BrandLockup(
            style = BrandLockupStyle.LoginCompact,
            modifier = Modifier.align(Alignment.Center)
        )
    }
}

@Composable
private fun PhoneUnderlineField(
    value: String,
    onValueChange: (String) -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "+86",
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontSize = 16.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = MuralColors.InputPrefix
            )

            Spacer(modifier = Modifier.width(13.dp))

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(17.dp)
                    .background(MuralColors.InlinePipe)
            )

            Spacer(modifier = Modifier.width(14.dp))

            UnderlineTextInput(
                value = value,
                onValueChange = onValueChange,
                placeholder = "请输入手机号",
                keyboardType = KeyboardType.Phone,
                imeAction = ImeAction.Next,
                onFocusChanged = { isFocused = it },
                modifier = Modifier.weight(1f)
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (isFocused) 1.5.dp else 1.dp)
                .background(if (isFocused) MuralColors.LinkTeal else MuralColors.InputDivider)
        )
    }
}

@Composable
private fun VerificationCodeUnderlineField(
    value: String,
    onValueChange: (String) -> Unit,
    countdownSeconds: Int,
    onGetCodeClick: () -> Unit,
    onDone: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val isCountingDown = countdownSeconds > 0

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            UnderlineTextInput(
                value = value,
                onValueChange = onValueChange,
                placeholder = "请输入验证码",
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done,
                onDone = onDone,
                onFocusChanged = { isFocused = it },
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.width(12.dp))

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(16.dp)
                    .background(MuralColors.InlinePipe)
            )

            Box(
                modifier = Modifier
                    .defaultMinSize(minHeight = 44.dp)
                    .clickable(
                        enabled = !isCountingDown,
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        role = Role.Button,
                        onClick = onGetCodeClick
                    )
                    .padding(start = 14.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                Text(
                    text = if (isCountingDown) "${countdownSeconds} 秒后重试" else "获取验证码",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFeatureSettings = "tnum"
                    ),
                    color = if (isCountingDown) {
                        MuralColors.LinkTeal.copy(alpha = 0.7f)
                    } else {
                        MuralColors.LinkTeal
                    }
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (isFocused) 1.5.dp else 1.dp)
                .background(if (isFocused) MuralColors.LinkTeal else MuralColors.InputDivider)
        )
    }
}

@Composable
private fun UnderlineTextInput(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType,
    imeAction: ImeAction,
    onFocusChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    onDone: (() -> Unit)? = null
) {
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyLarge.copy(
            fontSize = 16.sp,
            color = MuralColors.InkTeal,
            fontFeatureSettings = "tnum"
        ),
        cursorBrush = SolidColor(MuralColors.CinnabarPrimary),
        keyboardOptions = KeyboardOptions(
            keyboardType = keyboardType,
            imeAction = imeAction
        ),
        keyboardActions = KeyboardActions(
            onDone = { onDone?.invoke() }
        ),
        modifier = modifier
            .onFocusChanged { onFocusChanged(it.isFocused) }
            .semantics { contentDescription = placeholder },
        decorationBox = { innerTextField ->
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.CenterStart
            ) {
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.5.sp),
                        color = MuralColors.PlaceholderInk
                    )
                }
                innerTextField()
            }
        }
    )
}

@Preview(showBackground = true, widthDp = 360, heightDp = 800)
@Composable
private fun SmsLoginScreenPreview() {
    MuralTheme {
        SmsLoginScreen(
            uiState = AuthUiState(),
            onBackClick = {},
            onPhoneChange = {},
            onCodeChange = {},
            onGetCodeClick = {},
            onLoginSubmitClick = {},
            onAgreementToggle = {},
            onOpenUserAgreement = {},
            onOpenPrivacyPolicy = {},
            onWeChatClick = {},
            onQqClick = {}
        )
    }
}
