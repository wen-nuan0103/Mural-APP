package com.xuenai.mural.ui.state

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Pure state machine + coroutine driver for the Splash, One-Tap Login, and SMS Login flow.
 */
class AuthController(
    private val scope: CoroutineScope,
    private val authDelayMillis: Long = 420L
) {
    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private var countdownJob: Job? = null
    private var submitJob: Job? = null

    fun onSplashFinished() {
        _uiState.update { state ->
            if (state.currentScreen == AuthScreen.SPLASH) {
                state.copy(currentScreen = AuthScreen.ONE_TAP_LOGIN)
            } else {
                state
            }
        }
    }

    fun navigateToSmsLogin() {
        _uiState.update {
            it.copy(
                currentScreen = AuthScreen.SMS_LOGIN,
                feedbackMessage = null,
                activeSheet = null
            )
        }
    }

    fun navigateBackToOneTap() {
        _uiState.update {
            it.copy(
                currentScreen = AuthScreen.ONE_TAP_LOGIN,
                feedbackMessage = null,
                activeSheet = null
            )
        }
    }

    fun onSmsPhoneChanged(raw: String) {
        val sanitized = AuthValidator.sanitizePhoneInput(raw)
        _uiState.update { it.copy(smsPhoneInput = sanitized) }
    }

    fun onSmsCodeChanged(raw: String) {
        val sanitized = AuthValidator.sanitizeCodeInput(raw)
        _uiState.update { it.copy(smsCodeInput = sanitized) }
    }

    fun onAgreementToggled(accepted: Boolean) {
        _uiState.update { it.copy(isAgreementAccepted = accepted) }
    }

    fun onGetSmsCodeClicked() {
        val current = _uiState.value
        if (current.countdownSeconds > 0) return

        if (!AuthValidator.isValidChineseMobile(current.smsPhoneInput)) {
            showFeedback("请输入正确的 11 位手机号码")
            return
        }

        val masked = AuthValidator.maskPhone(current.smsPhoneInput)
        showFeedback("验证码已发送至 $masked（演示验证码：123456）")
        startCountdown()
    }

    fun onOneTapLoginClicked() {
        val current = _uiState.value
        if (current.isSubmitting) return
        if (!current.isAgreementAccepted) {
            _uiState.update {
                it.copy(
                    feedbackMessage = null,
                    activeSheet = AuthSheetState.AgreementPrompt(PendingAuthAction.ONE_TAP)
                )
            }
            return
        }
        completeLogin("已通过本机号码 ${current.oneTapPhoneDisplay} 一键登录")
    }

    fun onSmsLoginSubmitClicked() {
        val current = _uiState.value
        if (current.isSubmitting) return

        if (!AuthValidator.isValidChineseMobile(current.smsPhoneInput)) {
            showFeedback("请输入正确的 11 位手机号码")
            return
        }
        if (!AuthValidator.isValidSmsCode(current.smsCodeInput)) {
            showFeedback("请输入 4-6 位短信验证码")
            return
        }
        if (!current.isAgreementAccepted) {
            _uiState.update {
                it.copy(
                    feedbackMessage = null,
                    activeSheet = AuthSheetState.AgreementPrompt(PendingAuthAction.SMS)
                )
            }
            return
        }
        val masked = AuthValidator.maskPhone(current.smsPhoneInput)
        completeLogin("已通过手机验证码 $masked 登录")
    }

    fun onSocialLoginClicked(provider: SocialProvider) {
        val current = _uiState.value
        if (current.isSubmitting) return
        if (!current.isAgreementAccepted) {
            val action = when (provider) {
                SocialProvider.WECHAT -> PendingAuthAction.WECHAT
                SocialProvider.QQ -> PendingAuthAction.QQ
            }
            _uiState.update {
                it.copy(
                    feedbackMessage = null,
                    activeSheet = AuthSheetState.AgreementPrompt(action)
                )
            }
            return
        }
        _uiState.update {
            it.copy(
                feedbackMessage = null,
                activeSheet = AuthSheetState.ThirdPartyConfirm(provider)
            )
        }
    }

    fun openLegalDocument(docType: LegalDocType, returnToPromptFor: PendingAuthAction? = null) {
        _uiState.update {
            it.copy(
                feedbackMessage = null,
                activeSheet = AuthSheetState.LegalDocument(
                    docType = docType,
                    returnToPromptFor = returnToPromptFor
                )
            )
        }
    }

    fun returnToAgreementPrompt(pendingAction: PendingAuthAction) {
        _uiState.update {
            it.copy(activeSheet = AuthSheetState.AgreementPrompt(pendingAction))
        }
    }

    fun confirmAgreementAndProceed(pendingAction: PendingAuthAction) {
        _uiState.update {
            it.copy(
                isAgreementAccepted = true,
                activeSheet = null
            )
        }
        when (pendingAction) {
            PendingAuthAction.ONE_TAP -> onOneTapLoginClicked()
            PendingAuthAction.SMS -> onSmsLoginSubmitClicked()
            PendingAuthAction.WECHAT -> onSocialLoginClicked(SocialProvider.WECHAT)
            PendingAuthAction.QQ -> onSocialLoginClicked(SocialProvider.QQ)
        }
    }

    fun confirmThirdPartyAuth(provider: SocialProvider) {
        _uiState.update { it.copy(activeSheet = null) }
        val label = when (provider) {
            SocialProvider.WECHAT -> "已通过微信授权登录"
            SocialProvider.QQ -> "已通过 QQ 授权登录"
        }
        completeLogin(label)
    }

    fun dismissSheet() {
        _uiState.update { it.copy(activeSheet = null) }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(feedbackMessage = null) }
    }

    fun signOutToLogin() {
        countdownJob?.cancel()
        submitJob?.cancel()
        _uiState.update {
            AuthUiState(currentScreen = AuthScreen.ONE_TAP_LOGIN)
        }
    }

    fun replaySplash() {
        countdownJob?.cancel()
        submitJob?.cancel()
        _uiState.update {
            AuthUiState(currentScreen = AuthScreen.SPLASH)
        }
    }

    private fun showFeedback(message: String) {
        _uiState.update { it.copy(feedbackMessage = message) }
    }

    private fun startCountdown() {
        countdownJob?.cancel()
        countdownJob = scope.launch {
            for (remaining in 60 downTo 1) {
                _uiState.update { it.copy(countdownSeconds = remaining) }
                delay(1000L)
            }
            _uiState.update { it.copy(countdownSeconds = 0) }
        }
    }

    private fun completeLogin(summary: String) {
        submitJob?.cancel()
        submitJob = scope.launch {
            _uiState.update { it.copy(isSubmitting = true, feedbackMessage = null) }
            if (authDelayMillis > 0L) {
                delay(authDelayMillis)
            }
            _uiState.update {
                it.copy(
                    isSubmitting = false,
                    currentScreen = AuthScreen.AUTH_HOME,
                    authenticatedSummary = summary
                )
            }
        }
    }
}
