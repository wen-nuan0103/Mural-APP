package com.xuenai.mural

import androidx.compose.ui.geometry.Offset
import com.xuenai.mural.ui.state.ArchiveStatus
import com.xuenai.mural.ui.state.AvatarOption
import com.xuenai.mural.ui.state.ColorPin
import com.xuenai.mural.ui.state.ColorSourceTab
import com.xuenai.mural.ui.state.CompareStage
import com.xuenai.mural.ui.state.DefaultMuralData
import com.xuenai.mural.ui.state.MainAppController
import com.xuenai.mural.ui.state.MainRoute
import com.xuenai.mural.ui.state.MainTab
import com.xuenai.mural.ui.state.MarkTool
import com.xuenai.mural.ui.state.NormalizedStroke
import com.xuenai.mural.ui.state.ReworkVersion
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MainAppFlowTest {

    @Test
    fun restorationPipelineNavigatesAndSupportsUndoAndContourReset() {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        try {
            val controller = MainAppController(scope = scope, progressStepIntervalMillis = 0L)
            assertEquals(MainRoute.WORKBENCH, controller.uiState.value.currentRoute)

            controller.openProjectForImport(DefaultMuralData.flyingApsaraProject)
            assertEquals(MainRoute.IMPORT_MURAL, controller.uiState.value.currentRoute)

            controller.navigateTo(MainRoute.MARK_DAMAGE)
            controller.setMarkTool(MarkTool.BRUSH)
            controller.addMarkStroke(
                NormalizedStroke(listOf(Offset(0.2f, 0.3f), Offset(0.25f, 0.35f)), 0.03f)
            )
            assertEquals(1, controller.uiState.value.markStrokes.size)

            controller.undoMarkStroke()
            assertTrue(controller.uiState.value.markStrokes.isEmpty())
            controller.redoMarkStroke()
            assertEquals(1, controller.uiState.value.markStrokes.size)

            controller.navigateTo(MainRoute.ADJUST_CONTOUR)
            controller.updateContourKnot(1, Offset(280f, 520f))
            assertEquals(Offset(280f, 520f), controller.uiState.value.contourKnots[1])
            controller.resetContourKnots()
            assertEquals(DefaultMuralData.defaultContourKnots, controller.uiState.value.contourKnots)

            controller.navigateTo(MainRoute.STAGE_COMPARE)
            controller.selectCompareStage(CompareStage.INITIAL)
            assertEquals(CompareStage.INITIAL, controller.uiState.value.compareStage)
            controller.updateCompareSplitRatio(0.65f)
            assertEquals(0.65f, controller.uiState.value.compareSplitRatio, 0.001f)

            controller.navigateTo(MainRoute.SELECT_VERSION)
            controller.selectReworkVersion(ReworkVersion.PREVIOUS)
            assertEquals("使用上一版", controller.uiState.value.selectedReworkVersion.ctaLabel)
        } finally {
            scope.cancel()
        }
    }

    @Test
    fun colorPickerSamplesRenamesAndSavesToCards() {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        try {
            val controller = MainAppController(scope = scope)
            controller.selectMainTab(MainTab.COLOR)
            assertEquals(MainRoute.COLOR_PICKER, controller.uiState.value.currentRoute)

            controller.selectColorSourceTab(ColorSourceTab.LOTUS_CAISSON)
            assertEquals("莲花藻井", controller.uiState.value.activePalette.title)

            controller.selectColorSlot(2)
            controller.updateActiveColorPin(ColorPin(120, 240, "#A64D35", "朱砂"))
            assertEquals("#A64D35", controller.uiState.value.activePalette.pins[2].hex)

            controller.renameSelectedColorPin("丹砂")
            assertEquals("丹砂", controller.uiState.value.activePalette.pins[2].label)

            val saved = controller.saveActivePaletteToCards()
            assertEquals(1, saved.size)
            assertEquals("丹砂", saved.first().pins[2].label)
        } finally {
            scope.cancel()
        }
    }

    @Test
    fun archiveAndProfileFlowsUpdateState() {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Unconfined)
        try {
            val controller = MainAppController(scope = scope)
            controller.selectMainTab(MainTab.ARCHIVE)
            controller.selectArchiveFilter(ArchiveStatus.COMPLETED)
            assertEquals(ArchiveStatus.COMPLETED, controller.uiState.value.archiveFilter)

            controller.openArchiveDetail(DefaultMuralData.flyingApsaraProject)
            assertEquals(MainRoute.ARCHIVE_DETAIL, controller.uiState.value.currentRoute)
            assertTrue(controller.navigateBack())
            assertEquals(MainRoute.ARCHIVE, controller.uiState.value.currentRoute)

            controller.selectMainTab(MainTab.PROFILE)
            controller.navigateTo(MainRoute.EDIT_PROFILE)
            controller.updateProfile("莫高画师", AvatarOption.APSARA)
            assertEquals("莫高画师", controller.uiState.value.userNickname)
            assertEquals(AvatarOption.APSARA, controller.uiState.value.avatarOption)
            assertFalse(controller.uiState.value.isFirstTimeWorkbench)
        } finally {
            scope.cancel()
        }
    }
}
