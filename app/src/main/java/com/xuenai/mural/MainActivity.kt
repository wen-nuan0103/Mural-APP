package com.xuenai.mural

import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.xuenai.mural.ui.components.AuthModalBottomSheet
import com.xuenai.mural.ui.components.FloatingFeedbackPill
import com.xuenai.mural.ui.screens.AdjustContourScreen
import com.xuenai.mural.ui.screens.ArchiveDetailScreen
import com.xuenai.mural.ui.screens.ArchiveScreen
import com.xuenai.mural.ui.screens.ColorCardsScreen
import com.xuenai.mural.ui.screens.ColorNoteScreen
import com.xuenai.mural.ui.screens.ColorPickerScreen
import com.xuenai.mural.ui.screens.EditProfileScreen
import com.xuenai.mural.ui.screens.ImportMuralScreen
import com.xuenai.mural.ui.screens.InitialReviewScreen
import com.xuenai.mural.ui.screens.LocalReworkScreen
import com.xuenai.mural.ui.screens.MarkDamageScreen
import com.xuenai.mural.ui.screens.OneTapLoginScreen
import com.xuenai.mural.ui.screens.ProfileScreen
import com.xuenai.mural.ui.screens.RateExportScreen
import com.xuenai.mural.ui.screens.RegionSensitivityScreen
import com.xuenai.mural.ui.screens.RepairProgressScreen
import com.xuenai.mural.ui.screens.SelectVersionScreen
import com.xuenai.mural.ui.screens.SmsLoginScreen
import com.xuenai.mural.ui.screens.SplashScreen
import com.xuenai.mural.ui.screens.StageCompareScreen
import com.xuenai.mural.ui.screens.WorkbenchScreen
import com.xuenai.mural.ui.state.AuthController
import com.xuenai.mural.ui.state.AuthScreen
import com.xuenai.mural.ui.state.DefaultMuralData
import com.xuenai.mural.ui.state.LegalDocType
import com.xuenai.mural.ui.state.MainAppController
import com.xuenai.mural.ui.state.MainRoute
import com.xuenai.mural.ui.state.MuralSampleKind
import com.xuenai.mural.ui.state.SocialProvider
import com.xuenai.mural.ui.theme.MuralTheme
import com.xuenai.mural.ui.util.ColorPaletteStorage
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT
            ),
            navigationBarStyle = SystemBarStyle.light(
                AndroidColor.TRANSPARENT,
                AndroidColor.TRANSPARENT
            )
        )
        setContent {
            MuralTheme {
                MuralApp(
                    onSystemBarsAppearance = { statusDark, navDark ->
                        enableEdgeToEdge(
                            statusBarStyle = if (statusDark) {
                                SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                            } else {
                                SystemBarStyle.light(
                                    AndroidColor.TRANSPARENT,
                                    AndroidColor.TRANSPARENT
                                )
                            },
                            navigationBarStyle = if (navDark) {
                                SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                            } else {
                                SystemBarStyle.light(
                                    AndroidColor.TRANSPARENT,
                                    AndroidColor.TRANSPARENT
                                )
                            }
                        )
                    }
                )
            }
        }
    }
}

@Composable
fun MuralApp(
    modifier: Modifier = Modifier,
    onSystemBarsAppearance: (statusDark: Boolean, navDark: Boolean) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val authController = remember(scope) { AuthController(scope = scope) }
    val authState by authController.uiState.collectAsState()

    val initialPalettes = remember { ColorPaletteStorage.loadSavedPalettes(context) }
    val initialNickname = remember { ColorPaletteStorage.loadUserNickname(context) }

    val mainController = remember(scope, authState.currentScreen == AuthScreen.AUTH_HOME) {
        MainAppController(
            scope = scope,
            initialSavedPalettes = initialPalettes,
            initialNickname = initialNickname
        )
    }
    val mainState by mainController.uiState.collectAsState()

    val isNight = authState.currentScreen == AuthScreen.AUTH_HOME && mainState.currentRoute.isNightScreen
    val isStatusDark = authState.currentScreen == AuthScreen.AUTH_HOME &&
        (mainState.currentRoute.isNightScreen || mainState.currentRoute == MainRoute.PROFILE)
    SideEffect {
        onSystemBarsAppearance(isStatusDark, isNight)
    }

    LaunchedEffect(authState.feedbackMessage) {
        if (authState.feedbackMessage != null) {
            delay(2800L)
            authController.clearFeedback()
        }
    }

    LaunchedEffect(mainState.toastMessage) {
        if (mainState.toastMessage != null) {
            delay(2600L)
            mainController.clearToast()
        }
    }

    BackHandler(enabled = authState.currentScreen == AuthScreen.SMS_LOGIN) {
        authController.navigateBackToOneTap()
    }

    BackHandler(
        enabled = authState.currentScreen == AuthScreen.AUTH_HOME &&
            (mainState.backStack.isNotEmpty() || mainState.currentRoute != MainRoute.WORKBENCH)
    ) {
        mainController.navigateBack()
    }

    AnimatedContent(
        targetState = authState.currentScreen,
        transitionSpec = {
            when {
                initialState == AuthScreen.ONE_TAP_LOGIN && targetState == AuthScreen.SMS_LOGIN -> {
                    (slideInHorizontally(tween(280)) { it / 5 } + fadeIn(tween(240))) togetherWith
                        (slideOutHorizontally(tween(260)) { -it / 6 } + fadeOut(tween(200)))
                }

                initialState == AuthScreen.SMS_LOGIN && targetState == AuthScreen.ONE_TAP_LOGIN -> {
                    (slideInHorizontally(tween(280)) { -it / 6 } + fadeIn(tween(240))) togetherWith
                        (slideOutHorizontally(tween(260)) { it / 5 } + fadeOut(tween(200)))
                }

                else -> {
                    fadeIn(tween(300)) togetherWith fadeOut(tween(240))
                }
            }
        },
        modifier = modifier.fillMaxSize(),
        label = "authScreenTransition"
    ) { screen ->
        when (screen) {
            AuthScreen.SPLASH -> {
                SplashScreen(onFinished = authController::onSplashFinished)
            }

            AuthScreen.ONE_TAP_LOGIN -> {
                OneTapLoginScreen(
                    uiState = authState,
                    onOneTapLoginClick = authController::onOneTapLoginClicked,
                    onSwitchToSmsClick = authController::navigateToSmsLogin,
                    onAgreementToggle = authController::onAgreementToggled,
                    onOpenUserAgreement = { authController.openLegalDocument(LegalDocType.USER_AGREEMENT) },
                    onOpenPrivacyPolicy = { authController.openLegalDocument(LegalDocType.PRIVACY_POLICY) },
                    onWeChatClick = { authController.onSocialLoginClicked(SocialProvider.WECHAT) },
                    onQqClick = { authController.onSocialLoginClicked(SocialProvider.QQ) }
                )
            }

            AuthScreen.SMS_LOGIN -> {
                SmsLoginScreen(
                    uiState = authState,
                    onBackClick = authController::navigateBackToOneTap,
                    onPhoneChange = authController::onSmsPhoneChanged,
                    onCodeChange = authController::onSmsCodeChanged,
                    onGetCodeClick = authController::onGetSmsCodeClicked,
                    onLoginSubmitClick = authController::onSmsLoginSubmitClicked,
                    onAgreementToggle = authController::onAgreementToggled,
                    onOpenUserAgreement = { authController.openLegalDocument(LegalDocType.USER_AGREEMENT) },
                    onOpenPrivacyPolicy = { authController.openLegalDocument(LegalDocType.PRIVACY_POLICY) },
                    onWeChatClick = { authController.onSocialLoginClicked(SocialProvider.WECHAT) },
                    onQqClick = { authController.onSocialLoginClicked(SocialProvider.QQ) }
                )
            }

            AuthScreen.AUTH_HOME -> {
                Box(modifier = Modifier.fillMaxSize()) {
                    MuralMainNavHost(
                        mainController = mainController,
                        accountSummary = authState.authenticatedSummary ?: "已登录",
                        onSignOut = authController::signOutToLogin
                    )

                    FloatingFeedbackPill(
                        message = mainState.toastMessage,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(horizontal = 24.dp, vertical = 84.dp)
                    )
                }
            }
        }
    }

    AuthModalBottomSheet(
        sheetState = authState.activeSheet,
        onDismiss = authController::dismissSheet,
        onConfirmAgreement = authController::confirmAgreementAndProceed,
        onOpenLegalDoc = authController::openLegalDocument,
        onReturnToAgreementPrompt = authController::returnToAgreementPrompt,
        onConfirmThirdPartyAuth = authController::confirmThirdPartyAuth
    )
}

@Composable
private fun MuralMainNavHost(
    mainController: MainAppController,
    accountSummary: String,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val uiState by mainController.uiState.collectAsState()

    AnimatedContent(
        targetState = uiState.currentRoute,
        transitionSpec = {
            fadeIn(tween(220)) togetherWith fadeOut(tween(180))
        },
        modifier = Modifier.fillMaxSize(),
        label = "mainRouteTransition"
    ) { route ->
        when (route) {
            MainRoute.WORKBENCH -> {
                WorkbenchScreen(
                    uiState = uiState,
                    onTryHeroClick = {
                        mainController.openProjectForImport(DefaultMuralData.flyingApsaraProject)
                    },
                    onNewRepairClick = { mainController.toggleNewRepairSheet(true) },
                    onDismissNewRepairSheet = { mainController.toggleNewRepairSheet(false) },
                    onPickSampleForRepair = mainController::openProjectForImport,
                    onImportCustomUri = mainController::importCustomImageForRepair,
                    onOpenAllArchives = { mainController.navigateTo(MainRoute.ARCHIVE) },
                    onOpenRecentItem = { item ->
                        if (item.sampleKind == MuralSampleKind.LOTUS_CAISSON) {
                            mainController.openPaletteInPicker(DefaultMuralData.defaultLotusPalette)
                        } else {
                            mainController.openProjectForImport(item)
                            mainController.navigateTo(MainRoute.INITIAL_REVIEW)
                        }
                    },
                    onSelectTab = mainController::selectMainTab
                )
            }

            MainRoute.IMPORT_MURAL -> {
                ImportMuralScreen(
                    uiState = uiState,
                    onBackClick = { mainController.navigateBack() },
                    onReselectClick = {
                        mainController.navigateTo(MainRoute.WORKBENCH, clearBackStack = true)
                        mainController.toggleNewRepairSheet(true)
                    },
                    onStartMarkDamageClick = { mainController.navigateTo(MainRoute.MARK_DAMAGE) }
                )
            }

            MainRoute.MARK_DAMAGE -> {
                MarkDamageScreen(
                    uiState = uiState,
                    onBackClick = { mainController.navigateBack() },
                    onUndoClick = mainController::undoMarkStroke,
                    onRedoClick = mainController::redoMarkStroke,
                    onSelectTool = mainController::setMarkTool,
                    onBrushFractionChange = mainController::setBrushFraction,
                    onCommitStroke = mainController::addMarkStroke,
                    onEraseAt = mainController::eraseMarkNear,
                    onStartInitialRepair = { mainController.navigateTo(MainRoute.REPAIR_PROGRESS) }
                )
            }

            MainRoute.REPAIR_PROGRESS -> {
                RepairProgressScreen(
                    uiState = uiState,
                    onBackToWorkbenchClick = {
                        mainController.navigateTo(MainRoute.WORKBENCH, clearBackStack = true)
                    },
                    onInspectResultClick = mainController::finishProgressImmediately
                )
            }

            MainRoute.INITIAL_REVIEW -> {
                InitialReviewScreen(
                    uiState = uiState,
                    onBackClick = { mainController.navigateBack() },
                    onSensitivityClick = { mainController.navigateTo(MainRoute.REGION_SENSITIVITY) },
                    onAdjustContourClick = { mainController.navigateTo(MainRoute.ADJUST_CONTOUR) },
                    onContinueRefineClick = { mainController.navigateTo(MainRoute.STAGE_COMPARE) }
                )
            }

            MainRoute.ADJUST_CONTOUR -> {
                AdjustContourScreen(
                    uiState = uiState,
                    onBackClick = { mainController.navigateBack() },
                    onResetClick = mainController::resetContourKnots,
                    onUpdateKnot = mainController::updateContourKnot,
                    onToggleGuideLine = mainController::toggleGuideLine,
                    onApplyAndRefineClick = { mainController.navigateTo(MainRoute.STAGE_COMPARE) }
                )
            }

            MainRoute.STAGE_COMPARE -> {
                StageCompareScreen(
                    uiState = uiState,
                    onBackClick = { mainController.navigateBack() },
                    onColorPickerClick = { mainController.navigateTo(MainRoute.COLOR_PICKER) },
                    onSensitivityClick = { mainController.navigateTo(MainRoute.REGION_SENSITIVITY) },
                    onSelectStage = mainController::selectCompareStage,
                    onSplitRatioChange = mainController::updateCompareSplitRatio,
                    onLocalReworkClick = { mainController.navigateTo(MainRoute.LOCAL_REWORK) },
                    onRateAndExportClick = { mainController.navigateTo(MainRoute.RATE_EXPORT) }
                )
            }

            MainRoute.REGION_SENSITIVITY -> {
                RegionSensitivityScreen(
                    uiState = uiState,
                    onBackClick = { mainController.navigateBack() },
                    onToggleOverlay = mainController::toggleSensitivityOverlay,
                    onSelectCell = mainController::selectSensitivityCell
                )
            }

            MainRoute.LOCAL_REWORK -> {
                LocalReworkScreen(
                    uiState = uiState,
                    onBackClick = { mainController.navigateBack() },
                    onUndoClick = mainController::undoReworkOval,
                    onRedoClick = mainController::redoReworkOval,
                    onSelectTool = mainController::setReworkTool,
                    onMoveOval = mainController::moveReworkOval,
                    onReworkClick = { mainController.navigateTo(MainRoute.SELECT_VERSION) }
                )
            }

            MainRoute.SELECT_VERSION -> {
                SelectVersionScreen(
                    uiState = uiState,
                    onBackClick = { mainController.navigateBack() },
                    onSelectVersion = mainController::selectReworkVersion,
                    onUseVersionClick = { mainController.navigateTo(MainRoute.RATE_EXPORT) }
                )
            }

            MainRoute.RATE_EXPORT -> {
                RateExportScreen(
                    uiState = uiState,
                    onBackClick = { mainController.navigateBack() },
                    onSelectStar = mainController::setRating,
                    onSaveToAlbum = { fileName ->
                        mainController.recordExportSuccess(fileName)
                    },
                    onExportError = mainController::showToast,
                    onOpenRestorationNote = { mainController.toggleRestorationNoteDialog(true) },
                    onDismissRestorationNote = { mainController.toggleRestorationNoteDialog(false) }
                )
            }

            MainRoute.ARCHIVE -> {
                ArchiveScreen(
                    uiState = uiState,
                    onToggleSearch = mainController::toggleArchiveSearch,
                    onSearchQueryChange = mainController::updateArchiveSearchQuery,
                    onSelectFilter = mainController::selectArchiveFilter,
                    onOpenArchiveDetail = mainController::openArchiveDetail,
                    onSelectTab = mainController::selectMainTab
                )
            }

            MainRoute.ARCHIVE_DETAIL -> {
                ArchiveDetailScreen(
                    uiState = uiState,
                    onBackClick = { mainController.navigateBack() },
                    onOpenMarkStage = { mainController.navigateTo(MainRoute.MARK_DAMAGE) },
                    onOpenInitialReviewStage = { mainController.navigateTo(MainRoute.INITIAL_REVIEW) },
                    onOpenContourStage = { mainController.navigateTo(MainRoute.ADJUST_CONTOUR) },
                    onOpenVersionStage = { mainController.navigateTo(MainRoute.SELECT_VERSION) },
                    onOpenCompareClick = { mainController.navigateTo(MainRoute.STAGE_COMPARE) }
                )
            }

            MainRoute.PROFILE -> {
                ProfileScreen(
                    uiState = uiState,
                    accountSummary = accountSummary,
                    onEditProfileClick = { mainController.navigateTo(MainRoute.EDIT_PROFILE) },
                    onOpenArchiveClick = { mainController.navigateTo(MainRoute.ARCHIVE) },
                    onOpenAccountInfoClick = { mainController.toggleAccountInfoDialog(true) },
                    onDismissAccountInfo = { mainController.toggleAccountInfoDialog(false) },
                    onOpenColorCardsClick = { mainController.navigateTo(MainRoute.COLOR_CARDS) },
                    onOpenAboutClick = { mainController.toggleAboutDialog(true) },
                    onDismissAbout = { mainController.toggleAboutDialog(false) },
                    onSignOutClick = onSignOut,
                    onSelectTab = mainController::selectMainTab
                )
            }

            MainRoute.EDIT_PROFILE -> {
                EditProfileScreen(
                    uiState = uiState,
                    onBackClick = { mainController.navigateBack() },
                    onSaveProfile = { name, avatar ->
                        mainController.updateProfile(name, avatar)
                        ColorPaletteStorage.saveUserNickname(context, name.trim().ifBlank { "修复者" })
                        mainController.navigateBack()
                    }
                )
            }

            MainRoute.COLOR_PICKER -> {
                ColorPickerScreen(
                    uiState = uiState,
                    onSelectSourceTab = mainController::selectColorSourceTab,
                    onImportCustomPalette = mainController::loadCustomColorPalette,
                    onSelectSlot = mainController::selectColorSlot,
                    onSamplePinUpdate = mainController::updateActiveColorPin,
                    onOpenFullImagePicker = { mainController.toggleFullImagePicker(true) },
                    onDismissFullImagePicker = { mainController.toggleFullImagePicker(false) },
                    onOpenColorCards = { mainController.navigateTo(MainRoute.COLOR_CARDS) },
                    onOpenColorNote = { mainController.navigateTo(MainRoute.COLOR_NOTE) },
                    onShowToast = mainController::showToast,
                    onSelectTab = mainController::selectMainTab
                )
            }

            MainRoute.COLOR_NOTE -> {
                ColorNoteScreen(
                    uiState = uiState,
                    onBackClick = { mainController.navigateBack() },
                    onSelectSlot = mainController::selectColorSlot,
                    onOpenRenameDialog = { mainController.toggleRenameColorDialog(true) },
                    onDismissRenameDialog = { mainController.toggleRenameColorDialog(false) },
                    onConfirmRename = mainController::renameSelectedColorPin,
                    onSavePaletteClick = {
                        val updated = mainController.saveActivePaletteToCards()
                        ColorPaletteStorage.savePalettes(context, updated)
                        mainController.navigateTo(MainRoute.COLOR_CARDS)
                    },
                    onShowToast = mainController::showToast
                )
            }

            MainRoute.COLOR_CARDS -> {
                ColorCardsScreen(
                    uiState = uiState,
                    onBackClick = { mainController.navigateBack() },
                    onOpenPaletteCard = mainController::openPaletteInPicker,
                    onContinuePickClick = { mainController.navigateTo(MainRoute.COLOR_PICKER) },
                    onShowToast = mainController::showToast,
                    onSelectTab = mainController::selectMainTab
                )
            }
        }
    }
}
