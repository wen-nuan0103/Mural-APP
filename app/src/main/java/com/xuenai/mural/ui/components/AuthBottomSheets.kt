package com.xuenai.mural.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.xuenai.mural.R
import com.xuenai.mural.ui.state.AuthSheetState
import com.xuenai.mural.ui.state.LegalDocType
import com.xuenai.mural.ui.state.PendingAuthAction
import com.xuenai.mural.ui.state.SocialProvider
import com.xuenai.mural.ui.theme.MuralColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthModalBottomSheet(
    sheetState: AuthSheetState?,
    onDismiss: () -> Unit,
    onConfirmAgreement: (PendingAuthAction) -> Unit,
    onOpenLegalDoc: (LegalDocType, PendingAuthAction?) -> Unit,
    onReturnToAgreementPrompt: (PendingAuthAction) -> Unit,
    onConfirmThirdPartyAuth: (SocialProvider) -> Unit
) {
    if (sheetState == null) return

    val modalSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = modalSheetState,
        shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
        containerColor = MuralColors.PaperSheet,
        contentColor = MuralColors.InkTeal,
        scrimColor = MuralColors.ScrimDark,
        dragHandle = null
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 22.dp)
        ) {
            IconButton(
                onClick = onDismiss,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(38.dp)
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_close),
                    contentDescription = "关闭",
                    tint = MuralColors.InkTeal,
                    modifier = Modifier.size(18.dp)
                )
            }

            when (sheetState) {
                is AuthSheetState.AgreementPrompt -> {
                    AgreementPromptContent(
                        pendingAction = sheetState.pendingAction,
                        onOpenLegalDoc = { docType ->
                            onOpenLegalDoc(docType, sheetState.pendingAction)
                        },
                        onAgreeAndContinue = { onConfirmAgreement(sheetState.pendingAction) },
                        onDismiss = onDismiss
                    )
                }

                is AuthSheetState.LegalDocument -> {
                    LegalDocumentContent(
                        docType = sheetState.docType,
                        returnToPromptFor = sheetState.returnToPromptFor,
                        onConfirm = {
                            val pending = sheetState.returnToPromptFor
                            if (pending != null) {
                                onReturnToAgreementPrompt(pending)
                            } else {
                                onDismiss()
                            }
                        }
                    )
                }

                is AuthSheetState.ThirdPartyConfirm -> {
                    ThirdPartyConfirmContent(
                        provider = sheetState.provider,
                        onConfirm = { onConfirmThirdPartyAuth(sheetState.provider) },
                        onDismiss = onDismiss
                    )
                }
            }
        }
    }
}

@Composable
private fun AgreementPromptContent(
    pendingAction: PendingAuthAction,
    onOpenLegalDoc: (LegalDocType) -> Unit,
    onAgreeAndContinue: () -> Unit,
    onDismiss: () -> Unit
) {
    val linkStyle = TextLinkStyles(
        style = SpanStyle(
            color = MuralColors.LinkTeal,
            fontWeight = FontWeight.SemiBold
        )
    )
    val bodyText = buildAnnotatedString {
        withStyle(SpanStyle(color = MuralColors.SubInk)) {
            append("继续前，请阅读并同意 ")
        }
        withLink(
            LinkAnnotation.Clickable(
                tag = "user",
                styles = linkStyle,
                linkInteractionListener = { onOpenLegalDoc(LegalDocType.USER_AGREEMENT) }
            )
        ) {
            append("《用户协议》")
        }
        withStyle(SpanStyle(color = MuralColors.SubInk)) {
            append(" 和 ")
        }
        withLink(
            LinkAnnotation.Clickable(
                tag = "policy",
                styles = linkStyle,
                linkInteractionListener = { onOpenLegalDoc(LegalDocType.PRIVACY_POLICY) }
            )
        ) {
            append("《隐私政策》")
        }
        withStyle(SpanStyle(color = MuralColors.SubInk)) {
            append("。点击下方按钮即表示同意并继续")
            append(
                when (pendingAction) {
                    PendingAuthAction.ONE_TAP -> "本机号码一键登录。"
                    PendingAuthAction.SMS -> "验证码登录。"
                    PendingAuthAction.WECHAT -> "微信授权登录。"
                    PendingAuthAction.QQ -> "QQ 授权登录。"
                }
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
    ) {
        Text(
            text = "请先阅读并同意",
            style = MaterialTheme.typography.headlineSmall.copy(fontSize = 20.sp),
            color = MuralColors.InkTeal
        )
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = bodyText,
            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 24.sp)
        )
        Spacer(modifier = Modifier.height(22.dp))
        SheetPrimaryButton(text = "同意并继续", onClick = onAgreeAndContinue)
        Spacer(modifier = Modifier.height(6.dp))
        SheetCancelButton(text = "暂不同意", onClick = onDismiss)
    }
}

@Composable
private fun LegalDocumentContent(
    docType: LegalDocType,
    returnToPromptFor: PendingAuthAction?,
    onConfirm: () -> Unit
) {
    val title = when (docType) {
        LegalDocType.USER_AGREEMENT -> "续绘用户协议"
        LegalDocType.PRIVACY_POLICY -> "续绘隐私政策"
    }
    val content = when (docType) {
        LegalDocType.USER_AGREEMENT ->
            "欢迎使用中文壁画数字修复应用「续绘」。本协议阐述账号注册与登录、壁画数字修补成果保存、本地作品管理及服务使用规范。当前版本展示认证流程，实际业务数据与云端账号服务将在后续版本接入。"

        LegalDocType.PRIVACY_POLICY ->
            "「续绘」尊重并保护您的个人信息。在您明确同意后，登录过程仅用于验证手机号或授权身份凭证；您上传的壁画图像及修复笔触记录均会严格遵循最小必要原则处理，不会在未经授权的情况下向第三方共享。"
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall.copy(fontSize = 20.sp),
            color = MuralColors.InkTeal
        )
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = content,
            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 24.sp),
            color = MuralColors.SubInk
        )
        Spacer(modifier = Modifier.height(22.dp))
        SheetPrimaryButton(
            text = if (returnToPromptFor != null) "返回" else "知道了",
            onClick = onConfirm
        )
    }
}

@Composable
private fun ThirdPartyConfirmContent(
    provider: SocialProvider,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val (title, iconRes, desc) = when (provider) {
        SocialProvider.WECHAT -> Triple(
            "微信授权登录",
            R.drawable.ic_wechat,
            "即将使用微信账号授权登录「续绘」，用于同步个人壁画修复项目与采色收藏。"
        )
        SocialProvider.QQ -> Triple(
            "QQ 授权登录",
            R.drawable.ic_qq,
            "即将使用 QQ 账号授权登录「续绘」，用于同步个人壁画修复项目与采色收藏。"
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(iconRes),
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall.copy(fontSize = 20.sp),
                color = MuralColors.InkTeal
            )
        }
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = desc,
            style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 24.sp),
            color = MuralColors.SubInk
        )
        Spacer(modifier = Modifier.height(22.dp))
        SheetPrimaryButton(text = "确认授权登录", onClick = onConfirm)
        Spacer(modifier = Modifier.height(6.dp))
        SheetCancelButton(text = "取消", onClick = onDismiss)
    }
}

@Composable
private fun SheetPrimaryButton(
    text: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(11.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = MuralColors.CinnabarPrimary,
            contentColor = MuralColors.OnCinnabarPrimary
        ),
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp)
        )
    }
}

@Composable
private fun SheetCancelButton(
    text: String,
    onClick: () -> Unit
) {
    TextButton(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium,
            color = MuralColors.SubInk
        )
    }
}
