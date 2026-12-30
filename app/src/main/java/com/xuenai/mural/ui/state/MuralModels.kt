package com.xuenai.mural.ui.state

import androidx.compose.ui.geometry.Offset
import com.xuenai.mural.R

enum class MainRoute(val isNightScreen: Boolean = false) {
    WORKBENCH(false),
    IMPORT_MURAL(false),
    MARK_DAMAGE(true),
    REPAIR_PROGRESS(true),
    INITIAL_REVIEW(false),
    ADJUST_CONTOUR(true),
    STAGE_COMPARE(false),
    REGION_SENSITIVITY(false),
    LOCAL_REWORK(false),
    SELECT_VERSION(false),
    RATE_EXPORT(false),
    ARCHIVE(false),
    PROFILE(false),
    COLOR_PICKER(false),
    COLOR_NOTE(false),
    COLOR_CARDS(false),
    ARCHIVE_DETAIL(false),
    EDIT_PROFILE(false)
}

enum class MainTab(
    val label: String,
    val activeIconRes: Int,
    val inactiveIconRes: Int,
    val route: MainRoute
) {
    WORKBENCH(
        label = "修绘",
        activeIconRes = R.drawable.ic_tab_workbench_active,
        inactiveIconRes = R.drawable.ic_tab_workbench_inactive,
        route = MainRoute.WORKBENCH
    ),
    COLOR(
        label = "拾色",
        activeIconRes = R.drawable.ic_tab_palette_active,
        inactiveIconRes = R.drawable.ic_tab_palette_inactive,
        route = MainRoute.COLOR_PICKER
    ),
    ARCHIVE(
        label = "画卷",
        activeIconRes = R.drawable.ic_tab_archive_active,
        inactiveIconRes = R.drawable.ic_tab_archive_inactive,
        route = MainRoute.ARCHIVE
    ),
    PROFILE(
        label = "我的",
        activeIconRes = R.drawable.ic_tab_profile_active,
        inactiveIconRes = R.drawable.ic_tab_profile_inactive,
        route = MainRoute.PROFILE
    )
}

enum class MuralSampleKind {
    FLYING_APSARA,
    LOTUS_CAISSON,
    MOUNTAIN_PAGODA,
    CUSTOM
}

enum class ArchiveStatus(val filterLabel: String) {
    ALL("全部"),
    PENDING_REVIEW("待复核"),
    IN_PROGRESS("修复中"),
    COMPLETED("已完成")
}

data class MuralArchiveItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val stageSummary: String,
    val status: ArchiveStatus,
    val sampleKind: MuralSampleKind,
    val customUriString: String? = null
)

enum class MarkTool(val label: String, val iconRes: Int) {
    BRUSH("画笔", R.drawable.ic_brush),
    ERASER("橡皮", R.drawable.ic_eraser),
    MOVE("移动", R.drawable.ic_hand)
}

enum class ReworkTool(val label: String, val iconRes: Int) {
    LASSO("圈选", R.drawable.ic_circle_dashed),
    ERASER("擦除", R.drawable.ic_eraser),
    MOVE("移动", R.drawable.ic_hand)
}

data class NormalizedStroke(
    val points: List<Offset>,
    val radiusFraction: Float
)

enum class CompareStage(val label: String, val resultLabel: String) {
    INITIAL("初修", "初修结果"),
    GUIDED("结构引导", "引导结果"),
    REFINED("局部细化", "细化结果")
}

enum class ReworkVersion(val label: String, val ctaLabel: String) {
    PREVIOUS("上一版", "使用上一版"),
    REWORKED("重修版", "使用重修版")
}

data class SensitivityCell(
    val row: Int,
    val col: Int,
    val delta: Float?
)

data class ColorPin(
    val x: Int,
    val y: Int,
    val hex: String,
    val label: String
)

data class ColorPaletteSet(
    val id: String,
    val title: String,
    val sampleKind: MuralSampleKind,
    val width: Int,
    val height: Int,
    val pins: List<ColorPin>,
    val customUriString: String? = null
)

enum class ColorSourceTab(val label: String) {
    FLYING_APSARA("飞天捧莲"),
    LOTUS_CAISSON("莲花藻井"),
    IMPORT_IMAGE("导入图片")
}

enum class AvatarOption(val label: String, val sampleKind: MuralSampleKind) {
    LOTUS("莲花藻井", MuralSampleKind.LOTUS_CAISSON),
    APSARA("飞天捧莲", MuralSampleKind.FLYING_APSARA),
    PAGODA("山间古塔", MuralSampleKind.MOUNTAIN_PAGODA)
}

data class MainAppUiState(
    val currentRoute: MainRoute = MainRoute.WORKBENCH,
    val backStack: List<MainRoute> = emptyList(),
    val activeProject: MuralArchiveItem = DefaultMuralData.flyingApsaraProject,
    val isFirstTimeWorkbench: Boolean = false,
    val showNewRepairSheet: Boolean = false,
    val showInterruptedDialog: Boolean = false,

    // 05 Mark Damage
    val markTool: MarkTool = MarkTool.BRUSH,
    val brushFraction: Float = 0.36f,
    val markStrokes: List<NormalizedStroke> = emptyList(),
    val markRedoStack: List<NormalizedStroke> = emptyList(),
    val markCanvasScale: Float = 1f,
    val markCanvasOffset: Offset = Offset.Zero,

    // 06 Repair Progress
    val progressStepIndex: Int = 0,

    // 08 Adjust Contour (normalized to 1122x1402 image coords)
    val showGuideLine: Boolean = true,
    val contourKnots: List<Offset> = DefaultMuralData.defaultContourKnots,

    // 09 Stage Compare
    val compareStage: CompareStage = CompareStage.REFINED,
    val compareSplitRatio: Float = 0.28f,

    // 10 Region Sensitivity
    val showSensitivityOverlay: Boolean = true,
    val selectedSensitivityCellIndex: Int = 14,

    // 11 Local Rework
    val reworkTool: ReworkTool = ReworkTool.LASSO,
    val reworkOvalCenter: Offset = Offset(311f, 574f),
    val reworkOvalRadius: Offset = Offset(52f, 30f),
    val reworkOvalUndoStack: List<Offset> = emptyList(),
    val reworkOvalRedoStack: List<Offset> = emptyList(),

    // 12 Select Version
    val selectedReworkVersion: ReworkVersion = ReworkVersion.REWORKED,

    // 13 Rate & Export + P Note
    val selectedRating: Int = 0,
    val showRestorationNoteDialog: Boolean = false,

    // 14 Archive
    val archiveSearchQuery: String = "",
    val isArchiveSearchVisible: Boolean = false,
    val archiveFilter: ArchiveStatus = ArchiveStatus.ALL,
    val archiveItems: List<MuralArchiveItem> = DefaultMuralData.initialArchiveItems,
    val detailItem: MuralArchiveItem = DefaultMuralData.flyingApsaraProject,

    // 15 Profile & E Edit Profile
    val userNickname: String = "修复者",
    val avatarOption: AvatarOption = AvatarOption.LOTUS,
    val showAboutDialog: Boolean = false,
    val showAccountInfoDialog: Boolean = false,

    // 16-18 Color Picker & Palettes
    val colorSourceTab: ColorSourceTab = ColorSourceTab.FLYING_APSARA,
    val activePalette: ColorPaletteSet = DefaultMuralData.defaultFlyingPalette,
    val selectedColorSlot: Int = 4,
    val savedPalettes: List<ColorPaletteSet> = emptyList(),
    val showFullImagePickerDialog: Boolean = false,
    val showRenameColorDialog: Boolean = false,

    // Transient feedback pill
    val toastMessage: String? = null
)

object DefaultMuralData {
    val flyingApsaraProject = MuralArchiveItem(
        id = "fly_01",
        title = "飞天捧莲",
        subtitle = "人物画 · 飞天衣带局部",
        stageSummary = "初步修复 · 待复核",
        status = ArchiveStatus.PENDING_REVIEW,
        sampleKind = MuralSampleKind.FLYING_APSARA
    )

    val lotusCaissonProject = MuralArchiveItem(
        id = "lotus_01",
        title = "莲花藻井",
        subtitle = "纹样画 · 八瓣莲花团花",
        stageSummary = "局部细化 · 已完成",
        status = ArchiveStatus.COMPLETED,
        sampleKind = MuralSampleKind.LOTUS_CAISSON
    )

    val pagodaProject = MuralArchiveItem(
        id = "pagoda_01",
        title = "山间古塔",
        subtitle = "山水画 · 远山古寺局部",
        stageSummary = "修复中 · 局部细化",
        status = ArchiveStatus.IN_PROGRESS,
        sampleKind = MuralSampleKind.MOUNTAIN_PAGODA
    )

    val initialArchiveItems = listOf(
        flyingApsaraProject.copy(stageSummary = "已完成 · 两个版本", status = ArchiveStatus.COMPLETED),
        lotusCaissonProject.copy(stageSummary = "待复核 · 初步修复", status = ArchiveStatus.PENDING_REVIEW),
        pagodaProject
    )

    val defaultContourKnots = listOf(
        Offset(158f, 479f),
        Offset(269f, 500f),
        Offset(374f, 488f)
    )

    // Exact 6x6 pre-study sensitivity readings from sample 08 (null = untested intersecting damage)
    val sensitivityGrid: List<SensitivityCell> = listOf(
        SensitivityCell(0, 0, 1.64f), SensitivityCell(0, 1, 1.50f), SensitivityCell(0, 2, 6.44f),
        SensitivityCell(0, 3, 7.64f), SensitivityCell(0, 4, 7.80f), SensitivityCell(0, 5, 2.22f),
        SensitivityCell(1, 0, 1.22f), SensitivityCell(1, 1, 1.45f), SensitivityCell(1, 2, 7.32f),
        SensitivityCell(1, 3, 8.95f), SensitivityCell(1, 4, 10.76f), SensitivityCell(1, 5, 2.62f),
        SensitivityCell(2, 0, null), SensitivityCell(2, 1, null), SensitivityCell(2, 2, 10.12f),
        SensitivityCell(2, 3, 4.92f), SensitivityCell(2, 4, 2.15f), SensitivityCell(2, 5, 3.53f),
        SensitivityCell(3, 0, null), SensitivityCell(3, 1, null), SensitivityCell(3, 2, 4.35f),
        SensitivityCell(3, 3, 2.95f), SensitivityCell(3, 4, 6.84f), SensitivityCell(3, 5, 3.65f),
        SensitivityCell(4, 0, 1.68f), SensitivityCell(4, 1, 3.42f), SensitivityCell(4, 2, 1.25f),
        SensitivityCell(4, 3, 1.48f), SensitivityCell(4, 4, 4.41f), SensitivityCell(4, 5, 2.28f),
        SensitivityCell(5, 0, 2.23f), SensitivityCell(5, 1, 3.14f), SensitivityCell(5, 2, 5.02f),
        SensitivityCell(5, 3, 5.30f), SensitivityCell(5, 4, 3.25f), SensitivityCell(5, 5, 2.87f)
    )

    val defaultFlyingPalette = ColorPaletteSet(
        id = "fly_default",
        title = "飞天捧莲",
        sampleKind = MuralSampleKind.FLYING_APSARA,
        width = 1122,
        height = 1402,
        pins = listOf(
            ColorPin(421, 421, "#A34D2D", "朱砂"),
            ColorPin(533, 645, "#CA9A62", "沙金"),
            ColorPin(757, 309, "#D5A989", "浅绢"),
            ColorPin(645, 140, "#1F1915", "墨色"),
            ColorPin(365, 533, "#595B6D", "黛蓝")
        )
    )

    val defaultLotusPalette = ColorPaletteSet(
        id = "lotus_default",
        title = "莲花藻井",
        sampleKind = MuralSampleKind.LOTUS_CAISSON,
        width = 1254,
        height = 1254,
        pins = listOf(
            ColorPin(470, 596, "#AD5139", "朱砂"),
            ColorPin(596, 658, "#CC9A69", "沙金"),
            ColorPin(1035, 470, "#E0C8AD", "浅绢"),
            ColorPin(282, 470, "#314453", "靛青"),
            ColorPin(282, 721, "#3C6962", "石青")
        )
    )

    val defaultPagodaPalette = ColorPaletteSet(
        id = "pagoda_default",
        title = "山间古塔",
        sampleKind = MuralSampleKind.MOUNTAIN_PAGODA,
        width = 1122,
        height = 1402,
        pins = listOf(
            ColorPin(111, 1159, "#944A34", "绛红"),
            ColorPin(891, 1117, "#D09465", "淡赭"),
            ColorPin(867, 1136, "#D0AC8D", "浅绢"),
            ColorPin(887, 1107, "#4D3325", "墨褐"),
            ColorPin(970, 1170, "#605644", "青褐")
        )
    )

    val examplePalettes = listOf(
        defaultFlyingPalette,
        defaultLotusPalette,
        defaultPagodaPalette
    )
}
