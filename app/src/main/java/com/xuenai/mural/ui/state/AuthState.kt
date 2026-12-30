package com.xuenai.mural.ui.state

enum class AuthScreen {
    SPLASH,
    ONE_TAP_LOGIN,
    SMS_LOGIN,
    AUTH_HOME
}

enum class LegalDocType {
    USER_AGREEMENT,
    PRIVACY_POLICY
}

enum class SocialProvider {
    WECHAT,
    QQ
}

enum class PendingAuthAction {
    ONE_TAP,
    SMS,
    WECHAT,
    QQ
}

sealed interface AuthSheetState {
    data class AgreementPrompt(val pendingAction: PendingAuthAction) : AuthSheetState
    data class LegalDocument(
        val docType: LegalDocType,
        val returnToPromptFor: PendingAuthAction? = null
    ) : AuthSheetState
    data class ThirdPartyConfirm(val provider: SocialProvider) : AuthSheetState
}

data class AuthUiState(
    val currentScreen: AuthScreen = AuthScreen.SPLASH,
    val isAgreementAccepted: Boolean = false,
    val oneTapPhoneDisplay: String = "138 **** 2068",
    val carrierLabel: String = "中国移动提供认证服务",
    val smsPhoneInput: String = "",
    val smsCodeInput: String = "",
    val countdownSeconds: Int = 0,
    val isSubmitting: Boolean = false,
    val feedbackMessage: String? = null,
    val activeSheet: AuthSheetState? = null,
    val authenticatedSummary: String? = null
)

object AuthValidator {
    fun sanitizePhoneInput(raw: String): String =
        raw.filter(Char::isDigit).take(11)

    fun sanitizeCodeInput(raw: String): String =
        raw.filter(Char::isDigit).take(6)

    fun isValidChineseMobile(phone: String): Boolean =
        phone.length == 11 && phone.startsWith("1") && phone.all(Char::isDigit)

    fun isValidSmsCode(code: String): Boolean =
        code.length in 4..6 && code.all(Char::isDigit)

    fun maskPhone(phone: String): String {
        val clean = sanitizePhoneInput(phone)
        return if (clean.length == 11) {
            "${clean.substring(0, 3)} **** ${clean.substring(7, 11)}"
        } else {
            clean
        }
    }
}
