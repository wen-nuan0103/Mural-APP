package com.xuenai.mural.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xuenai.mural.R
import com.xuenai.mural.ui.theme.MuralColors

@Composable
fun CinnabarPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isLoading: Boolean = false,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        shape = RoundedCornerShape(9.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MuralColors.CinnabarPrimary,
            contentColor = MuralColors.OnCinnabarPrimary,
            disabledContainerColor = MuralColors.CinnabarPrimary.copy(alpha = 0.72f),
            disabledContentColor = MuralColors.OnCinnabarPrimary.copy(alpha = 0.85f)
        ),
        contentPadding = PaddingValues(horizontal = 18.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = MuralColors.OnCinnabarPrimary,
                    strokeWidth = 2.dp
                )
            } else {
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 16.5.sp,
                        letterSpacing = 0.6.sp
                    ),
                    color = MuralColors.OnCinnabarPrimary,
                    textAlign = TextAlign.Center
                )
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_right),
                    contentDescription = null,
                    tint = MuralColors.OnCinnabarPrimary,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(20.dp)
                )
            }
        }
    }
}

@Composable
fun AgreementCheckboxRow(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onOpenUserAgreement: () -> Unit,
    onOpenPrivacyPolicy: () -> Unit,
    modifier: Modifier = Modifier
) {
    val circleFill by animateColorAsState(
        targetValue = if (checked) MuralColors.CinnabarPrimary else Color.Transparent,
        animationSpec = tween(durationMillis = 120),
        label = "checkboxFill"
    )
    val circleBorder by animateColorAsState(
        targetValue = if (checked) MuralColors.CinnabarPrimary else MuralColors.CheckboxOutline,
        animationSpec = tween(durationMillis = 120),
        label = "checkboxBorder"
    )

    val linkStyle = TextLinkStyles(
        style = SpanStyle(
            color = MuralColors.LinkTeal,
            fontWeight = FontWeight.Medium
        )
    )

    val agreementText = buildAnnotatedString {
        withStyle(SpanStyle(color = MuralColors.SubInk)) {
            append("已阅读并同意 ")
        }
        withLink(
            LinkAnnotation.Clickable(
                tag = "user_agreement",
                styles = linkStyle,
                linkInteractionListener = { onOpenUserAgreement() }
            )
        ) {
            append("《用户协议》")
        }
        withStyle(SpanStyle(color = MuralColors.SubInk)) {
            append(" 和 ")
        }
        withLink(
            LinkAnnotation.Clickable(
                tag = "privacy_policy",
                styles = linkStyle,
                linkInteractionListener = { onOpenPrivacyPolicy() }
            )
        ) {
            append("《隐私政策》")
        }
    }

    Row(
        modifier = modifier.defaultMinSize(minHeight = 44.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .defaultMinSize(minWidth = 34.dp, minHeight = 44.dp)
                .clip(CircleShape)
                .clickable(
                    role = Role.Checkbox,
                    onClickLabel = if (checked) "取消同意协议" else "同意用户协议和隐私政策",
                    onClick = { onCheckedChange(!checked) }
                )
                .padding(start = 10.dp, end = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(circleFill)
                    .border(width = 1.25.dp, color = circleBorder, shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (checked) {
                    Icon(
                        painter = painterResource(R.drawable.ic_check),
                        contentDescription = null,
                        tint = MuralColors.OnCinnabarPrimary,
                        modifier = Modifier.size(11.dp)
                    )
                }
            }
        }

        Text(
            text = agreementText,
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = 12.5.sp,
                lineHeight = 18.sp
            )
        )
    }
}

@Composable
fun ThirdPartyLoginFooter(
    onWeChatClick: () -> Unit,
    onQqClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(0.8.dp)
                    .background(MuralColors.GoldHairline)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .rotate(45f)
                    .background(MuralColors.GoldHairline)
            )
            Text(
                text = "其他登录方式",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 13.sp),
                color = MuralColors.SubInk,
                modifier = Modifier.padding(horizontal = 14.dp)
            )
            Box(
                modifier = Modifier
                    .size(5.dp)
                    .rotate(45f)
                    .background(MuralColors.GoldHairline)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(0.8.dp)
                    .background(MuralColors.GoldHairline)
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        Row(
            horizontalArrangement = Arrangement.spacedBy(48.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            SocialLoginCircleButton(
                label = "微信",
                iconRes = R.drawable.ic_wechat,
                iconSize = 26.dp,
                contentDescription = "使用微信登录",
                onClick = onWeChatClick
            )
            SocialLoginCircleButton(
                label = "QQ",
                iconRes = R.drawable.ic_qq,
                iconSize = 24.dp,
                contentDescription = "使用 QQ 登录",
                onClick = onQqClick
            )
        }
    }
}

@Composable
private fun SocialLoginCircleButton(
    label: String,
    iconRes: Int,
    iconSize: androidx.compose.ui.unit.Dp,
    contentDescription: String,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .semantics(mergeDescendants = true) {
                this.contentDescription = contentDescription
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = onClick
            )
    ) {
        Surface(
            onClick = onClick,
            shape = CircleShape,
            color = MuralColors.PaperContainer,
            border = BorderStroke(1.dp, MuralColors.SocialBorder),
            modifier = Modifier.size(52.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Image(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    modifier = Modifier.size(iconSize)
                )
            }
        }
        Spacer(modifier = Modifier.height(7.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 13.sp),
            color = MuralColors.SubInk
        )
    }
}

@Composable
fun FloatingFeedbackPill(
    message: String?,
    modifier: Modifier = Modifier
) {
    AnimatedVisibility(
        visible = message != null,
        enter = fadeIn(tween(180)) + slideInVertically(tween(200)) { it / 2 },
        exit = fadeOut(tween(180)) + slideOutVertically(tween(180)) { it / 2 },
        modifier = modifier
    ) {
        if (message != null) {
            Surface(
                shape = RoundedCornerShape(11.dp),
                color = MuralColors.FeedbackContainer,
                border = BorderStroke(1.dp, Color(0x36FFF4DA)),
                shadowElevation = 6.dp
            ) {
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                    color = MuralColors.OnFeedbackContainer,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 11.dp)
                )
            }
        }
    }
}
