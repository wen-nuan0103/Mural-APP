package com.xuenai.mural.ui.state

import androidx.compose.ui.geometry.Offset
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MainAppController(
    private val scope: CoroutineScope,
    initialSavedPalettes: List<ColorPaletteSet> = emptyList(),
    initialNickname: String = "修复者",
    private val progressStepIntervalMillis: Long = 850L
) {
    private val _uiState = MutableStateFlow(
        MainAppUiState(
            savedPalettes = initialSavedPalettes,
            userNickname = initialNickname
        )
    )
    val uiState: StateFlow<MainAppUiState> = _uiState.asStateFlow()

    private var progressJob: Job? = null

    fun navigateTo(route: MainRoute, clearBackStack: Boolean = false) {
        progressJob?.cancel()
        _uiState.update { state ->
            val nextStack = if (clearBackStack) {
                emptyList()
            } else if (state.currentRoute != route) {
                state.backStack + state.currentRoute
            } else {
                state.backStack
            }
            state.copy(
                currentRoute = route,
                backStack = nextStack,
                showNewRepairSheet = false,
                showInterruptedDialog = false
            )
        }
        if (route == MainRoute.REPAIR_PROGRESS) {
            startRepairProgressSequence()
        }
    }

    fun selectMainTab(tab: MainTab) {
        navigateTo(tab.route, clearBackStack = true)
    }

    fun navigateBack(): Boolean {
        progressJob?.cancel()
        val stack = _uiState.value.backStack
        if (stack.isEmpty()) {
            if (_uiState.value.currentRoute != MainRoute.WORKBENCH) {
                _uiState.update { it.copy(currentRoute = MainRoute.WORKBENCH) }
                return true
            }
            return false
        }
        val prev = stack.last()
        _uiState.update {
            it.copy(
                currentRoute = prev,
                backStack = stack.dropLast(1)
            )
        }
        return true
    }

    fun openProjectForImport(project: MuralArchiveItem) {
        _uiState.update {
            it.copy(
                activeProject = project,
                markStrokes = emptyList(),
                markRedoStack = emptyList(),
                contourKnots = DefaultMuralData.defaultContourKnots,
                showNewRepairSheet = false
            )
        }
        navigateTo(MainRoute.IMPORT_MURAL)
    }

    fun importCustomImageForRepair(uriString: String, displayName: String) {
        val customProject = MuralArchiveItem(
            id = "custom_${System.currentTimeMillis()}",
            title = displayName.ifBlank { "自选壁画" }.take(12),
            subtitle = "本机导入 · 待标注缺损",
            stageSummary = "待标注 · 新建修复",
            status = ArchiveStatus.IN_PROGRESS,
            sampleKind = MuralSampleKind.CUSTOM,
            customUriString = uriString
        )
        openProjectForImport(customProject)
    }

    fun toggleNewRepairSheet(show: Boolean) {
        _uiState.update { it.copy(showNewRepairSheet = show) }
    }

    fun toggleInterruptedDialog(show: Boolean) {
        _uiState.update { it.copy(showInterruptedDialog = show) }
    }

    // --- 05 Mark Damage ---
    fun setMarkTool(tool: MarkTool) {
        _uiState.update { it.copy(markTool = tool) }
    }

    fun setBrushFraction(fraction: Float) {
        _uiState.update { it.copy(brushFraction = fraction.coerceIn(0.08f, 1f)) }
    }

    fun addMarkStroke(stroke: NormalizedStroke) {
        if (stroke.points.isEmpty()) return
        _uiState.update {
            it.copy(
                markStrokes = it.markStrokes + stroke,
                markRedoStack = emptyList()
            )
        }
    }

    fun eraseMarkNear(normPoint: Offset, radius: Float = 0.06f) {
        _uiState.update { state ->
            val removed = state.markStrokes.lastOrNull { stroke ->
                stroke.points.any { p -> (p - normPoint).getDistance() <= radius }
            }
            if (removed != null) {
                state.copy(
                    markStrokes = state.markStrokes - removed,
                    markRedoStack = state.markRedoStack + removed
                )
            } else state
        }
    }

    fun undoMarkStroke() {
        _uiState.update { state ->
            val last = state.markStrokes.lastOrNull() ?: return@update state
            state.copy(
                markStrokes = state.markStrokes.dropLast(1),
                markRedoStack = state.markRedoStack + last
            )
        }
    }

    fun redoMarkStroke() {
        _uiState.update { state ->
            val last = state.markRedoStack.lastOrNull() ?: return@update state
            state.copy(
                markStrokes = state.markStrokes + last,
                markRedoStack = state.markRedoStack.dropLast(1)
            )
        }
    }

    // --- 06 Progress ---
    private fun startRepairProgressSequence() {
        progressJob?.cancel()
        _uiState.update { it.copy(progressStepIndex = 0) }
        progressJob = scope.launch {
            delay(progressStepIntervalMillis)
            _uiState.update { it.copy(progressStepIndex = 1) }
            delay(progressStepIntervalMillis)
            _uiState.update { it.copy(progressStepIndex = 2) }
            delay(progressStepIntervalMillis)
            if (_uiState.value.currentRoute == MainRoute.REPAIR_PROGRESS) {
                navigateTo(MainRoute.INITIAL_REVIEW)
            }
        }
    }

    fun finishProgressImmediately() {
        progressJob?.cancel()
        navigateTo(MainRoute.INITIAL_REVIEW)
    }

    // --- 08 Adjust Contour ---
    fun toggleGuideLine(show: Boolean) {
        _uiState.update { it.copy(showGuideLine = show) }
    }

    fun updateContourKnot(index: Int, newImagePos: Offset) {
        val base = DefaultMuralData.defaultContourKnots.getOrNull(index) ?: return
        val clamped = Offset(
            x = newImagePos.x.coerceIn(base.x - 45f, base.x + 45f),
            y = newImagePos.y.coerceIn(335f, 620f)
        )
        _uiState.update { state ->
            val updated = state.contourKnots.toMutableList()
            if (index in updated.indices) updated[index] = clamped
            state.copy(contourKnots = updated)
        }
    }

    fun resetContourKnots() {
        _uiState.update {
            it.copy(
                contourKnots = DefaultMuralData.defaultContourKnots,
                showGuideLine = true
            )
        }
    }

    // --- 09 Stage Compare ---
    fun selectCompareStage(stage: CompareStage) {
        _uiState.update { it.copy(compareStage = stage) }
    }

    fun updateCompareSplitRatio(ratio: Float) {
        _uiState.update { it.copy(compareSplitRatio = ratio.coerceIn(0.06f, 0.94f)) }
    }

    // --- 10 Region Sensitivity ---
    fun toggleSensitivityOverlay(show: Boolean) {
        _uiState.update { it.copy(showSensitivityOverlay = show) }
    }

    fun selectSensitivityCell(index: Int) {
        if (index in DefaultMuralData.sensitivityGrid.indices) {
            _uiState.update { it.copy(selectedSensitivityCellIndex = index) }
        }
    }

    // --- 11 Local Rework ---
    fun setReworkTool(tool: ReworkTool) {
        _uiState.update { it.copy(reworkTool = tool) }
    }

    fun moveReworkOval(newImageCenter: Offset) {
        _uiState.update { state ->
            state.copy(
                reworkOvalUndoStack = state.reworkOvalUndoStack + state.reworkOvalCenter,
                reworkOvalRedoStack = emptyList(),
                reworkOvalCenter = Offset(
                    x = newImageCenter.x.coerceIn(140f, 480f),
                    y = newImageCenter.y.coerceIn(420f, 680f)
                )
            )
        }
    }

    fun undoReworkOval() {
        _uiState.update { state ->
            val prev = state.reworkOvalUndoStack.lastOrNull() ?: return@update state
            state.copy(
                reworkOvalCenter = prev,
                reworkOvalUndoStack = state.reworkOvalUndoStack.dropLast(1),
                reworkOvalRedoStack = state.reworkOvalRedoStack + state.reworkOvalCenter
            )
        }
    }

    fun redoReworkOval() {
        _uiState.update { state ->
            val next = state.reworkOvalRedoStack.lastOrNull() ?: return@update state
            state.copy(
                reworkOvalCenter = next,
                reworkOvalRedoStack = state.reworkOvalRedoStack.dropLast(1),
                reworkOvalUndoStack = state.reworkOvalUndoStack + state.reworkOvalCenter
            )
        }
    }

    // --- 12 Select Version ---
    fun selectReworkVersion(version: ReworkVersion) {
        _uiState.update { it.copy(selectedReworkVersion = version) }
    }

    // --- 13 Rate & Export ---
    fun setRating(stars: Int) {
        _uiState.update { it.copy(selectedRating = stars.coerceIn(0, 5)) }
    }

    fun toggleRestorationNoteDialog(show: Boolean) {
        _uiState.update { it.copy(showRestorationNoteDialog = show) }
    }

    fun recordExportSuccess(fileName: String) {
        val proj = _uiState.value.activeProject
        _uiState.update { state ->
            val updatedArchive = state.archiveItems.map {
                if (it.id == proj.id) {
                    it.copy(stageSummary = "已完成 · 已导出", status = ArchiveStatus.COMPLETED)
                } else it
            }
            state.copy(
                archiveItems = updatedArchive,
                toastMessage = "已保存至相册：$fileName"
            )
        }
    }

    // --- 14 Archive & D Detail ---
    fun toggleArchiveSearch(visible: Boolean) {
        _uiState.update {
            it.copy(
                isArchiveSearchVisible = visible,
                archiveSearchQuery = if (visible) it.archiveSearchQuery else ""
            )
        }
    }

    fun updateArchiveSearchQuery(query: String) {
        _uiState.update { it.copy(archiveSearchQuery = query) }
    }

    fun selectArchiveFilter(filter: ArchiveStatus) {
        _uiState.update { it.copy(archiveFilter = filter) }
    }

    fun openArchiveDetail(item: MuralArchiveItem) {
        _uiState.update {
            it.copy(
                detailItem = item,
                activeProject = item
            )
        }
        navigateTo(MainRoute.ARCHIVE_DETAIL)
    }

    // --- 15 Profile & E Edit Profile ---
    fun toggleAboutDialog(show: Boolean) {
        _uiState.update { it.copy(showAboutDialog = show) }
    }

    fun toggleAccountInfoDialog(show: Boolean) {
        _uiState.update { it.copy(showAccountInfoDialog = show) }
    }

    fun updateProfile(nickname: String, avatar: AvatarOption) {
        val trimmed = nickname.trim().ifBlank { "修复者" }.take(12)
        _uiState.update {
            it.copy(
                userNickname = trimmed,
                avatarOption = avatar,
                toastMessage = "个人资料已更新"
            )
        }
    }

    // --- 16-18 Color Picker ---
    fun selectColorSourceTab(tab: ColorSourceTab) {
        when (tab) {
            ColorSourceTab.FLYING_APSARA -> _uiState.update {
                it.copy(
                    colorSourceTab = tab,
                    activePalette = DefaultMuralData.defaultFlyingPalette,
                    selectedColorSlot = 4
                )
            }
            ColorSourceTab.LOTUS_CAISSON -> _uiState.update {
                it.copy(
                    colorSourceTab = tab,
                    activePalette = DefaultMuralData.defaultLotusPalette,
                    selectedColorSlot = 4
                )
            }
            ColorSourceTab.IMPORT_IMAGE -> _uiState.update {
                it.copy(colorSourceTab = tab)
            }
        }
    }

    fun loadCustomColorPalette(palette: ColorPaletteSet) {
        _uiState.update {
            it.copy(
                colorSourceTab = ColorSourceTab.IMPORT_IMAGE,
                activePalette = palette,
                selectedColorSlot = 0,
                toastMessage = "已加载图片：${palette.title}"
            )
        }
    }

    fun selectColorSlot(index: Int) {
        if (index in 0..4) {
            _uiState.update { it.copy(selectedColorSlot = index) }
        }
    }

    fun updateActiveColorPin(pin: ColorPin) {
        _uiState.update { state ->
            val updatedPins = state.activePalette.pins.toMutableList()
            if (state.selectedColorSlot in updatedPins.indices) {
                updatedPins[state.selectedColorSlot] = pin
            }
            state.copy(activePalette = state.activePalette.copy(pins = updatedPins))
        }
    }

    fun renameSelectedColorPin(newName: String) {
        val trimmed = newName.trim().take(6)
        if (trimmed.isEmpty()) return
        _uiState.update { state ->
            val updatedPins = state.activePalette.pins.toMutableList()
            val idx = state.selectedColorSlot
            if (idx in updatedPins.indices) {
                updatedPins[idx] = updatedPins[idx].copy(label = trimmed)
            }
            state.copy(
                activePalette = state.activePalette.copy(pins = updatedPins),
                showRenameColorDialog = false
            )
        }
    }

    fun toggleFullImagePicker(show: Boolean) {
        _uiState.update { it.copy(showFullImagePickerDialog = show) }
    }

    fun toggleRenameColorDialog(show: Boolean) {
        _uiState.update { it.copy(showRenameColorDialog = show) }
    }

    fun saveActivePaletteToCards(): List<ColorPaletteSet> {
        var nextSaved: List<ColorPaletteSet> = emptyList()
        _uiState.update { state ->
            val active = state.activePalette.copy(id = "saved_${System.currentTimeMillis()}")
            val deduplicated = state.savedPalettes.filterNot {
                it.title == active.title && it.pins == active.pins
            }
            nextSaved = listOf(active) + deduplicated
            state.copy(
                savedPalettes = nextSaved,
                toastMessage = "已收藏配色「${active.title}」"
            )
        }
        return nextSaved
    }

    fun openPaletteInPicker(palette: ColorPaletteSet) {
        val tab = when (palette.sampleKind) {
            MuralSampleKind.LOTUS_CAISSON -> ColorSourceTab.LOTUS_CAISSON
            MuralSampleKind.CUSTOM -> ColorSourceTab.IMPORT_IMAGE
            MuralSampleKind.FLYING_APSARA,
            MuralSampleKind.MOUNTAIN_PAGODA -> ColorSourceTab.FLYING_APSARA
        }
        _uiState.update {
            it.copy(
                colorSourceTab = tab,
                activePalette = palette,
                selectedColorSlot = 4
            )
        }
        navigateTo(MainRoute.COLOR_PICKER)
    }

    fun showToast(message: String) {
        _uiState.update { it.copy(toastMessage = message) }
    }

    fun clearToast() {
        _uiState.update { it.copy(toastMessage = null) }
    }
}
