package com.xuenai.mural

import com.xuenai.mural.ui.state.AuthController
import com.xuenai.mural.ui.state.AuthScreen
import com.xuenai.mural.ui.state.AuthSheetState
import com.xuenai.mural.ui.state.AuthValidator
import com.xuenai.mural.ui.state.LegalDocType
import com.xuenai.mural.ui.state.PendingAuthAction
import com.xuenai.mural.ui.state.SocialProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthFlowTest {

    @Test
    fun validator_sanitizesAndMasksPhone() {
        assertEquals("13812342068", AuthValidator.sanitizePhoneInput("138-1234-2068abc99"))
        assertEquals("138 **** 2068", AuthValidator.maskPhone("13812342068"))
        assertTrue(AuthValidator.isValidChineseMobile("13812342068"))
        assertFalse(AuthValidator.isValidChineseMobile("23812342068"))
        assertFalse(AuthValidator.isValidChineseMobile("1381234"))
    }

    @Test
    fun validator_sanitizesAndValidatesSmsCode() {
        assertEquals("123456", AuthValidator.sanitizeCodeInput("12a34b5678"))
        assertTrue(AuthValidator.isValidSmsCode("1234"))
        assertTrue(AuthValidator.isValidSmsCode("246810"))
        assertFalse(AuthValidator.isValidSmsCode("123"))
    }

    @Test
    fun splashTransitionsToOneTapAndSwitchesToSmsAndBack() {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        try {
            val controller = AuthController(scope = scope, authDelayMillis = 0L)
            assertEquals(AuthScreen.SPLASH, controller.uiState.value.currentScreen)

            controller.onSplashFinished()
            assertEquals(AuthScreen.ONE_TAP_LOGIN, controller.uiState.value.currentScreen)

            controller.navigateToSmsLogin()
            assertEquals(AuthScreen.SMS_LOGIN, controller.uiState.value.currentScreen)

            controller.navigateBackToOneTap()
            assertEquals(AuthScreen.ONE_TAP_LOGIN, controller.uiState.value.currentScreen)
        } finally {
            scope.cancel()
        }
    }

    @Test
    fun oneTapLoginRequiresAgreementAndProceedsOnConfirm() {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        try {
            val controller = AuthController(scope = scope, authDelayMillis = 0L)
            controller.onSplashFinished()

            controller.onOneTapLoginClicked()
            assertEquals(
                AuthSheetState.AgreementPrompt(PendingAuthAction.ONE_TAP),
                controller.uiState.value.activeSheet
            )
            assertEquals(AuthScreen.ONE_TAP_LOGIN, controller.uiState.value.currentScreen)

            controller.openLegalDocument(LegalDocType.PRIVACY_POLICY, PendingAuthAction.ONE_TAP)
            assertEquals(
                AuthSheetState.LegalDocument(LegalDocType.PRIVACY_POLICY, PendingAuthAction.ONE_TAP),
                controller.uiState.value.activeSheet
            )

            controller.returnToAgreementPrompt(PendingAuthAction.ONE_TAP)
            assertEquals(
                AuthSheetState.AgreementPrompt(PendingAuthAction.ONE_TAP),
                controller.uiState.value.activeSheet
            )

            controller.confirmAgreementAndProceed(PendingAuthAction.ONE_TAP)
            assertTrue(controller.uiState.value.isAgreementAccepted)
            assertNull(controller.uiState.value.activeSheet)
            assertEquals(AuthScreen.AUTH_HOME, controller.uiState.value.currentScreen)
        } finally {
            scope.cancel()
        }
    }

    @Test
    fun smsLoginValidatesFieldsAndSubmits() {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        try {
            val controller = AuthController(scope = scope, authDelayMillis = 0L)
            controller.onSplashFinished()
            controller.navigateToSmsLogin()

            controller.onSmsLoginSubmitClicked()
            assertEquals("请输入正确的 11 位手机号码", controller.uiState.value.feedbackMessage)

            controller.onSmsPhoneChanged("13912340421")
            controller.onSmsLoginSubmitClicked()
            assertEquals("请输入 4-6 位短信验证码", controller.uiState.value.feedbackMessage)

            controller.onSmsCodeChanged("246810")
            controller.onAgreementToggled(true)
            controller.onSmsLoginSubmitClicked()
            assertEquals(AuthScreen.AUTH_HOME, controller.uiState.value.currentScreen)
            assertEquals("已通过手机验证码 139 **** 0421 登录", controller.uiState.value.authenticatedSummary)
        } finally {
            scope.cancel()
        }
    }

    @Test
    fun thirdPartyAuthOpensConfirmSheetAndCompletes() {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        try {
            val controller = AuthController(scope = scope, authDelayMillis = 0L)
            controller.onSplashFinished()
            controller.onAgreementToggled(true)

            controller.onSocialLoginClicked(SocialProvider.WECHAT)
            assertEquals(
                AuthSheetState.ThirdPartyConfirm(SocialProvider.WECHAT),
                controller.uiState.value.activeSheet
            )

            controller.confirmThirdPartyAuth(SocialProvider.WECHAT)
            assertEquals(AuthScreen.AUTH_HOME, controller.uiState.value.currentScreen)
            assertEquals("已通过微信授权登录", controller.uiState.value.authenticatedSummary)
        } finally {
            scope.cancel()
        }
    }
}
