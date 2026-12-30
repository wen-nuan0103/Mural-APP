package com.xuenai.mural.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.xuenai.mural.R
import com.xuenai.mural.ui.components.CinnabarSeal
import com.xuenai.mural.ui.components.MuralAppTopBar
import com.xuenai.mural.ui.components.MuralBottomNavBar
import com.xuenai.mural.ui.components.MuralPillButton
import com.xuenai.mural.ui.components.WorkbenchXuanBackground
import com.xuenai.mural.ui.state.ColorPaletteSet
import com.xuenai.mural.ui.state.ColorPin
import com.xuenai.mural.ui.state.ColorSourceTab
import com.xuenai.mural.ui.state.DefaultMuralData
import com.xuenai.mural.ui.state.MainAppUiState
import com.xuenai.mural.ui.state.MainTab
import com.xuenai.mural.ui.state.MuralSampleKind
import com.xuenai.mural.ui.theme.MuralColors
import com.xuenai.mural.ui.util.MuralBitmapHelper
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun ColorPickerScreen(
    uiState: MainAppUiState,
    onSelectSourceTab: (ColorSourceTab) -> Unit,
    onImportCustomPalette: (ColorPaletteSet) -> Unit,
    onSelectSlot: (Int) -> Unit,
    onSamplePinUpdate: (ColorPin) -> Unit,
    onOpenFullImagePicker: () -> Unit,
    onDismissFullImagePicker: () -> Unit,
    onOpenColorCards: () -> Unit,
    onOpenColorNote: () -> Unit,
    onShowToast: (String) -> Unit,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activePalette = uiState.activePalette
    val activePin = activePalette.pins.getOrElse(uiState.selectedColorSlot) { activePalette.pins.first() }

    val samplingBitmap: Bitmap? = remember(activePalette.sampleKind, activePalette.customUriString) {
        MuralBitmapHelper.loadSampleBitmap(context, activePalette.sampleKind, activePalette.customUriString)
    }

    val pickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            val loaded = MuralBitmapHelper.loadBitmapFromUri(context, uri.toString())
            if (loaded != null) {
                val sampleCoords = listOf(
                    0.34f to 0.31f,
                    0.63f to 0.65f,
                    0.45f to 0.25f,
                    0.68f to 0.40f,
                    0.40f to 0.53f
                )
                val pins = sampleCoords.map { (nx, ny) ->
                    MuralBitmapHelper.sampleColorPin(loaded, nx, ny)
                }
                val title = uri.lastPathSegment?.substringAfterLast('/')?.substringBeforeLast('.')
                    ?.take(10)?.ifBlank { "导入图片" } ?: "导入图片"
                onImportCustomPalette(
                    ColorPaletteSet(
                        id = "custom_${System.currentTimeMillis()}",
                        title = title,
                        sampleKind = MuralSampleKind.CUSTOM,
                        width = loaded.width,
                        height = loaded.height,
                        pins = pins,
                        customUriString = uri.toString()
                    )
                )
            } else {
                onShowToast("无法读取所选图片，请尝试 PNG 或 JPG")
            }
        }
    }

    WorkbenchXuanBackground(modifier = modifier) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 22.dp)
                    .height(54.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "壁画采色",
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = FontFamily.Serif,
                        fontSize = 25.sp
                    ),
                    color = MuralColors.InkPrimary
                )
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onOpenColorCards)
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_nav_archive),
                        contentDescription = null,
                        tint = MuralColors.TealAccent,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = "我的色卡",
                        style = MaterialTheme.typography.labelMedium,
                        color = MuralColors.TealAccent
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 22.dp)
            ) {
                // Source switcher row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ColorSourceTab.entries.forEachIndexed { idx, tab ->
                        val selected = tab == uiState.colorSourceTab
                        if (idx == 2) {
                            Spacer(modifier = Modifier.weight(1f))
                        } else if (idx == 1) {
                            Spacer(modifier = Modifier.width(22.dp))
                        }
                        Column(
                            modifier = Modifier
                                .clickable {
                                    if (tab == ColorSourceTab.IMPORT_IMAGE) {
                                        pickerLauncher.launch("image/*")
                                    } else {
                                        onSelectSourceTab(tab)
                                    }
                                }
                                .padding(top = 8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier.padding(bottom = 8.dp)
                            ) {
                                if (tab == ColorSourceTab.IMPORT_IMAGE) {
                                    Icon(
                                        painter = painterResource(R.drawable.ic_image_plus),
                                        contentDescription = null,
                                        tint = if (selected) MuralColors.TealAccent else MuralColors.MutedBrown,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
                                    ),
                                    color = if (selected) MuralColors.TealAccent else MuralColors.MutedBrown
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .width(if (idx == 2) 72.dp else 56.dp)
                                    .height(2.dp)
                                    .background(if (selected) MuralColors.TealAccent else Color.Transparent)
                            )
                        }
                    }
                }
                HorizontalDivider(color = MuralColors.WarmRule)

                Spacer(modifier = Modifier.height(6.dp))

                // Orbital 5-dot sampler
                OrbitalColorSampler(
                    palette = activePalette,
                    selectedSlot = uiState.selectedColorSlot,
                    bitmap = samplingBitmap,
                    onSelectSlot = onSelectSlot,
                    onSamplePin = onSamplePinUpdate
                )

                // Tip + Full-Image button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "点按画面，替换选中的颜色",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                        color = MuralColors.MutedBrown
                    )
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = onOpenFullImagePicker)
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_expand),
                            contentDescription = null,
                            tint = MuralColors.TealAccent,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "全图",
                            style = MaterialTheme.typography.labelMedium.copy(fontSize = 13.5.sp),
                            color = MuralColors.TealAccent
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Active pigment info card
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MuralColors.CardSurfaceWarm,
                    border = BorderStroke(1.dp, Color(0x30754D27)),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(parseHexColor(activePin.hex))
                                .border(2.dp, MuralColors.PaperGradientMid, CircleShape)
                                .border(1.dp, Color(0x4490734C), CircleShape)
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = activePin.label,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = FontFamily.Serif,
                                    fontSize = 19.sp
                                ),
                                color = MuralColors.InkPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = activePin.hex,
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 13.sp,
                                    letterSpacing = 0.8.sp,
                                    fontFeatureSettings = "tnum"
                                ),
                                color = MuralColors.MutedBrown
                            )
                        }
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    MuralBitmapHelper.copyTextToClipboard(context, "色值", activePin.hex)
                                    onShowToast("已复制 ${activePin.hex}")
                                }
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_copy),
                                contentDescription = "复制色值",
                                tint = MuralColors.TealAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "复制",
                                style = MaterialTheme.typography.labelMedium,
                                color = MuralColors.TealAccent
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                MuralPillButton(
                    text = "制作配色手札",
                    trailingIconRes = R.drawable.ic_arrow_right,
                    onClick = onOpenColorNote,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))
            }

            MuralBottomNavBar(
                selectedTab = MainTab.COLOR,
                onSelectTab = onSelectTab
            )
        }
    }

    if (uiState.showFullImagePickerDialog && samplingBitmap != null) {
        FullImageSamplerDialog(
            bitmap = samplingBitmap,
            activePin = activePin,
            palette = activePalette,
            onSamplePin = onSamplePinUpdate,
            onDismiss = onDismissFullImagePicker
        )
    }
}

@Composable
private fun OrbitalColorSampler(
    palette: ColorPaletteSet,
    selectedSlot: Int,
    bitmap: Bitmap?,
    onSelectSlot: (Int) -> Unit,
    onSamplePin: (ColorPin) -> Unit
) {
    val density = LocalDensity.current
    val imageBitmap = remember(bitmap) { bitmap?.asImageBitmap() }
    var loupeSize by remember { mutableStateOf(IntSize.Zero) }
    val activePin = palette.pins.getOrElse(selectedSlot) { palette.pins.first() }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(338.dp),
        contentAlignment = Alignment.Center
    ) {
        val boxW = with(density) { maxWidth.toPx() }
        val boxH = with(density) { 338.dp.toPx() }
        val orbitRadius = with(density) { 139.dp.toPx() }

        // Outer hairline orbital ring
        Box(
            modifier = Modifier
                .size(278.dp)
                .border(1.dp, Color(0x7D9A7C4F), CircleShape)
        )

        // Central circular loupe
        Box(
            modifier = Modifier
                .size(204.dp)
                .border(1.dp, Color(0xFFAB804F), CircleShape)
                .padding(4.dp)
                .shadow(4.dp, CircleShape)
                .clip(CircleShape)
                .onSizeChanged { loupeSize = it }
                .pointerInput(palette.sampleKind, palette.customUriString, selectedSlot) {
                    detectTapGestures { offset ->
                        sampleFromLoupe(offset, loupeSize, palette, bitmap, onSamplePin)
                    }
                }
                .pointerInput(palette.sampleKind, palette.customUriString, selectedSlot) {
                    detectDragGestures { change, _ ->
                        change.consume()
                        sampleFromLoupe(change.position, loupeSize, palette, bitmap, onSamplePin)
                    }
                }
        ) {
            if (imageBitmap != null) {
                Image(
                    bitmap = imageBitmap,
                    contentDescription = "点按壁画取色",
                    contentScale = ContentScale.Crop,
                    alignment = if (palette.sampleKind == MuralSampleKind.FLYING_APSARA) {
                        Alignment.TopCenter
                    } else Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Sampling reticle pin inside circular loupe
            val side = min(palette.width, palette.height).toFloat().coerceAtLeast(1f)
            val vx = (activePin.x - (palette.width - side) / 2f) / side
            val vy = (activePin.y - (if (palette.sampleKind == MuralSampleKind.FLYING_APSARA) 0f else (palette.height - side) / 2f)) / side
            if (hypot(vx - 0.5f, vy - 0.5f) <= 0.495f && loupeSize.width > 0) {
                Box(
                    modifier = Modifier
                        .offset {
                            val half = 9.dp.toPx()
                            IntOffset(
                                (vx * loupeSize.width - half).roundToInt(),
                                (vy * loupeSize.height - half).roundToInt()
                            )
                        }
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(parseHexColor(activePin.hex))
                        .border(2.dp, Color(0xFFFFFAF0), CircleShape)
                        .border(1.dp, Color(0x8C27241D), CircleShape)
                )
            }
        }

        // 5 orbital swatch dots around the ring
        val anglesDeg = listOf(-90.0, -18.0, 54.0, 126.0, 198.0)
        palette.pins.forEachIndexed { idx, pin ->
            val rad = anglesDeg[idx] * PI / 180.0
            val cx = boxW / 2f + (orbitRadius * cos(rad)).toFloat()
            val cy = boxH / 2f + (orbitRadius * sin(rad)).toFloat()
            val isSelected = idx == selectedSlot

            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset {
                        val halfW = 28.dp.toPx()
                        val halfH = if (idx == 0) 32.dp.toPx() else 17.dp.toPx()
                        IntOffset((cx - halfW).roundToInt(), (cy - halfH).roundToInt())
                    }
                    .width(56.dp)
                    .clickable { onSelectSlot(idx) },
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (idx == 0) {
                        SwatchLabel(label = pin.label, selected = isSelected)
                        SwatchCircle(hex = pin.hex, selected = isSelected)
                    } else {
                        SwatchCircle(hex = pin.hex, selected = isSelected)
                        SwatchLabel(label = pin.label, selected = isSelected)
                    }
                }
            }
        }
    }
}

@Composable
private fun SwatchCircle(hex: String, selected: Boolean) {
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .background(parseHexColor(hex))
            .border(
                width = 2.dp,
                color = MuralColors.PaperGradientMid,
                shape = CircleShape
            )
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) MuralColors.CinnabarPill else Color(0x4490734C),
                shape = CircleShape
            )
    )
}

@Composable
private fun SwatchLabel(label: String, selected: Boolean) {
    Text(
        text = label.take(4),
        style = MaterialTheme.typography.bodySmall.copy(
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        ),
        color = if (selected) MuralColors.CinnabarPill else MuralColors.MutedBrown,
        maxLines = 1,
        modifier = Modifier
            .background(MuralColors.PaperGradientMid.copy(alpha = 0.9f), RoundedCornerShape(4.dp))
            .padding(horizontal = 4.dp)
    )
}

private fun sampleFromLoupe(
    offset: Offset,
    loupeSize: IntSize,
    palette: ColorPaletteSet,
    bitmap: Bitmap?,
    onSamplePin: (ColorPin) -> Unit
) {
    if (bitmap == null || loupeSize.width <= 0 || loupeSize.height <= 0) return
    val u = (offset.x / loupeSize.width.toFloat()).coerceIn(0f, 0.9999f)
    val v = (offset.y / loupeSize.height.toFloat()).coerceIn(0f, 0.9999f)
    val w = bitmap.width.toFloat()
    val h = bitmap.height.toFloat()
    val side = min(w, h)
    val imgX = (u * side + (w - side) / 2f) / w
    val imgY = (v * side + (if (palette.sampleKind == MuralSampleKind.FLYING_APSARA) 0f else (h - side) / 2f)) / h
    onSamplePin(MuralBitmapHelper.sampleColorPin(bitmap, imgX, imgY))
}

@Composable
private fun FullImageSamplerDialog(
    bitmap: Bitmap,
    activePin: ColorPin,
    palette: ColorPaletteSet,
    onSamplePin: (ColorPin) -> Unit,
    onDismiss: () -> Unit
) {
    val imgBitmap = remember(bitmap) { bitmap.asImageBitmap() }
    var boxSize by remember { mutableStateOf(IntSize.Zero) }

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MuralColors.PaperSheet,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "全图采色",
                        style = MaterialTheme.typography.titleLarge.copy(fontFamily = FontFamily.Serif),
                        color = MuralColors.InkPrimary
                    )
                    Text(
                        text = "完成",
                        style = MaterialTheme.typography.labelLarge,
                        color = MuralColors.TealAccent,
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = onDismiss)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(palette.width.toFloat() / palette.height.toFloat().coerceAtLeast(1f))
                        .clip(RoundedCornerShape(8.dp))
                        .onSizeChanged { boxSize = it }
                        .pointerInput(Unit) {
                            detectTapGestures { pos ->
                                if (boxSize.width > 0 && boxSize.height > 0) {
                                    onSamplePin(
                                        MuralBitmapHelper.sampleColorPin(
                                            bitmap,
                                            pos.x / boxSize.width,
                                            pos.y / boxSize.height
                                        )
                                    )
                                }
                            }
                        }
                        .pointerInput(Unit) {
                            detectDragGestures { change, _ ->
                                change.consume()
                                if (boxSize.width > 0 && boxSize.height > 0) {
                                    onSamplePin(
                                        MuralBitmapHelper.sampleColorPin(
                                            bitmap,
                                            change.position.x / boxSize.width,
                                            change.position.y / boxSize.height
                                        )
                                    )
                                }
                            }
                        }
                ) {
                    Image(
                        bitmap = imgBitmap,
                        contentDescription = "全图采色",
                        contentScale = ContentScale.FillBounds,
                        modifier = Modifier.fillMaxSize()
                    )
                    if (boxSize.width > 0) {
                        val px = activePin.x.toFloat() / palette.width.coerceAtLeast(1) * boxSize.width
                        val py = activePin.y.toFloat() / palette.height.coerceAtLeast(1) * boxSize.height
                        Box(
                            modifier = Modifier
                                .offset {
                                    val half = 9.dp.toPx()
                                    IntOffset((px - half).roundToInt(), (py - half).roundToInt())
                                }
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(parseHexColor(activePin.hex))
                                .border(2.dp, Color(0xFFFFFAF0), CircleShape)
                        )
                    }
                }

                Text(
                    text = "${activePin.label}  ${activePin.hex}  X ${activePin.x}  Y ${activePin.y} px",
                    style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                    color = MuralColors.TealAccent
                )
            }
        }
    }
}

@Composable
fun ColorNoteScreen(
    uiState: MainAppUiState,
    onBackClick: () -> Unit,
    onSelectSlot: (Int) -> Unit,
    onOpenRenameDialog: () -> Unit,
    onDismissRenameDialog: () -> Unit,
    onConfirmRename: (String) -> Unit,
    onSavePaletteClick: () -> Unit,
    onShowToast: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val palette = uiState.activePalette
    val pin = palette.pins.getOrElse(uiState.selectedColorSlot) { palette.pins.first() }
    val customBitmap = remember(palette.sampleKind, palette.customUriString) {
        if (palette.sampleKind == MuralSampleKind.CUSTOM && palette.customUriString != null) {
            MuralBitmapHelper.loadBitmapFromUri(context, palette.customUriString)?.asImageBitmap()
        } else null
    }

    WorkbenchXuanBackground(modifier = modifier) {
        Column(modifier = Modifier.fillMaxSize()) {
            MuralAppTopBar(
                title = "配色手札",
                onBack = onBackClick,
                trailing = {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable {
                                val text = MuralBitmapHelper.buildPaletteExportText(listOf(palette))
                                MuralBitmapHelper.savePaletteTextToDownloads(
                                    context,
                                    "续绘-${palette.title}-配色手札.txt",
                                    text
                                ).onSuccess { fileName ->
                                    onShowToast("已导出色值至下载目录：$fileName")
                                }.onFailure {
                                    MuralBitmapHelper.copyTextToClipboard(context, "配色手札", text)
                                    onShowToast("已复制整组配色文本到剪贴板")
                                }
                            }
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_download),
                            contentDescription = null,
                            tint = MuralColors.TealAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "导出色值",
                            style = MaterialTheme.typography.labelMedium,
                            color = MuralColors.TealAccent
                        )
                    }
                }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 22.dp)
            ) {
                Spacer(modifier = Modifier.height(6.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(230.dp)
                        .clip(RoundedCornerShape(8.dp))
                ) {
                    if (customBitmap != null) {
                        Image(
                            bitmap = customBitmap,
                            contentDescription = palette.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Image(
                            painter = painterResource(
                                if (palette.sampleKind == MuralSampleKind.LOTUS_CAISSON) {
                                    R.drawable.mural_lotus_caisson
                                } else R.drawable.mural_flying_apsara
                            ),
                            contentDescription = palette.title,
                            contentScale = ContentScale.Crop,
                            alignment = Alignment.TopCenter,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = palette.title,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = FontFamily.Serif,
                            fontSize = 23.sp
                        ),
                        color = MuralColors.InkPrimary
                    )
                    CinnabarSeal(topChar = '采', bottomChar = '色')
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 5-swatch connected bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(82.dp)
                        .clip(RoundedCornerShape(6.dp))
                ) {
                    palette.pins.forEachIndexed { idx, p ->
                        val selected = idx == uiState.selectedColorSlot
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .background(parseHexColor(p.hex))
                                .clickable { onSelectSlot(idx) }
                        ) {
                            if (selected) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .padding(bottom = 10.dp)
                                        .size(11.dp)
                                        .border(2.dp, Color(0xFFFFF8E7), CircleShape)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Row(modifier = Modifier.fillMaxWidth()) {
                    palette.pins.forEach { p ->
                        Text(
                            text = p.label.take(4),
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
                            color = MuralColors.MutedBrown,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                HorizontalDivider(color = MuralColors.WarmRule)
                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable(onClick = onOpenRenameDialog)
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = pin.label,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = FontFamily.Serif,
                                fontSize = 19.sp
                            ),
                            color = MuralColors.InkPrimary
                        )
                        Icon(
                            painter = painterResource(R.drawable.ic_pencil),
                            contentDescription = "修改色名",
                            tint = MuralColors.TealAccent,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable {
                                MuralBitmapHelper.copyTextToClipboard(context, "色值", pin.hex)
                                onShowToast("已复制 ${pin.hex}")
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = pin.hex,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFeatureSettings = "tnum",
                                letterSpacing = 0.6.sp
                            ),
                            color = MuralColors.TealAccent
                        )
                        Icon(
                            painter = painterResource(R.drawable.ic_copy),
                            contentDescription = "复制",
                            tint = MuralColors.TealAccent,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "取色位置　X ${pin.x}　Y ${pin.y} px",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 13.5.sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = MuralColors.MutedBrown
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "色名可修改，色值取自图片。",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.5.sp),
                    color = MuralColors.MutedBrown
                )

                Spacer(modifier = Modifier.height(16.dp))
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 22.dp, vertical = 14.dp)
            ) {
                MuralPillButton(
                    text = "收藏这组颜色",
                    iconRes = R.drawable.ic_bookmark,
                    onClick = onSavePaletteClick,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    if (uiState.showRenameColorDialog) {
        var draft by remember(pin.label) { mutableStateOf(pin.label) }
        AlertDialog(
            onDismissRequest = onDismissRenameDialog,
            containerColor = MuralColors.PaperSheet,
            title = {
                Text(
                    text = "修改色名",
                    style = MaterialTheme.typography.titleLarge.copy(fontFamily = FontFamily.Serif),
                    color = MuralColors.InkPrimary
                )
            },
            text = {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { if (it.length <= 6) draft = it },
                    singleLine = true,
                    label = { Text("最多六个字") }
                )
            },
            confirmButton = {
                TextButton(onClick = { onConfirmRename(draft) }) {
                    Text("确认", color = MuralColors.CinnabarPill)
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissRenameDialog) {
                    Text("取消", color = MuralColors.MutedBrown)
                }
            }
        )
    }
}

@Composable
fun ColorCardsScreen(
    uiState: MainAppUiState,
    onBackClick: () -> Unit,
    onOpenPaletteCard: (ColorPaletteSet) -> Unit,
    onContinuePickClick: () -> Unit,
    onShowToast: (String) -> Unit,
    onSelectTab: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val displayed = uiState.savedPalettes.ifEmpty { DefaultMuralData.examplePalettes }
    val isShowingExamples = uiState.savedPalettes.isEmpty()

    WorkbenchXuanBackground(modifier = modifier) {
        Column(modifier = Modifier.fillMaxSize()) {
            MuralAppTopBar(
                title = "我的色卡",
                onBack = onBackClick,
                trailing = {
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .clickable {
                                val text = MuralBitmapHelper.buildPaletteExportText(displayed)
                                MuralBitmapHelper.savePaletteTextToDownloads(
                                    context,
                                    "续绘-我的色卡.txt",
                                    text
                                ).onSuccess { fileName ->
                                    onShowToast("已导出至下载目录：$fileName")
                                }.onFailure {
                                    MuralBitmapHelper.copyTextToClipboard(context, "我的色卡", text)
                                    onShowToast("已复制色卡列表至剪贴板")
                                }
                            }
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.ic_download),
                            contentDescription = null,
                            tint = MuralColors.TealAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "导出",
                            style = MaterialTheme.typography.labelMedium,
                            color = MuralColors.TealAccent
                        )
                    }
                }
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 22.dp)
            ) {
                Spacer(modifier = Modifier.height(4.dp))

                // Deep-teal lotus banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(118.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MuralColors.DeepTeal)
                ) {
                    Image(
                        painter = painterResource(R.drawable.mural_lotus_caisson),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .align(Alignment.CenterEnd)
                            .offset(x = 36.dp)
                            .size(162.dp)
                            .clip(CircleShape)
                            .border(2.dp, Color(0xFFBEA275), CircleShape)
                    )

                    Column(
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(start = 18.dp, end = 132.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "壁画里的颜色",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = FontFamily.Serif,
                                fontSize = 21.sp
                            ),
                            color = MuralColors.NightOnSurface
                        )
                        Text(
                            text = if (isShowingExamples) "收藏你的壁画配色。" else "已收藏 ${uiState.savedPalettes.size} 组配色",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                            color = Color(0xFFEAD7B5)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (isShowingExamples) {
                    Text(
                        text = "示例色卡",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.5.sp),
                        color = MuralColors.MutedBrown
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }

                displayed.forEachIndexed { idx, item ->
                    SavedPaletteRow(
                        item = item,
                        onClick = { onOpenPaletteCard(item) }
                    )
                    if (idx < displayed.lastIndex) {
                        HorizontalDivider(color = MuralColors.WarmRule)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "色卡保存在本机，原图不会上传。",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 13.sp),
                    color = MuralColors.MutedBrown
                )

                Spacer(modifier = Modifier.height(18.dp))

                MuralPillButton(
                    text = "继续采色",
                    onClick = onContinuePickClick,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(14.dp))
            }

            MuralBottomNavBar(
                selectedTab = MainTab.COLOR,
                onSelectTab = onSelectTab
            )
        }
    }
}

@Composable
private fun SavedPaletteRow(
    item: ColorPaletteSet,
    onClick: () -> Unit
) {
    val context = LocalContext.current
    val customBitmap = remember(item.sampleKind, item.customUriString) {
        if (item.sampleKind == MuralSampleKind.CUSTOM && item.customUriString != null) {
            MuralBitmapHelper.loadBitmapFromUri(context, item.customUriString)?.asImageBitmap()
        } else null
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (customBitmap != null) {
            Image(
                bitmap = customBitmap,
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(76.dp)
                    .clip(RoundedCornerShape(6.dp))
            )
        } else {
            Image(
                painter = painterResource(
                    if (item.sampleKind == MuralSampleKind.LOTUS_CAISSON) {
                        R.drawable.mural_lotus_caisson
                    } else R.drawable.mural_flying_apsara
                ),
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                alignment = when (item.sampleKind) {
                    MuralSampleKind.MOUNTAIN_PAGODA -> Alignment.BottomEnd
                    MuralSampleKind.FLYING_APSARA -> Alignment.TopCenter
                    else -> Alignment.Center
                },
                modifier = Modifier
                    .size(76.dp)
                    .clip(RoundedCornerShape(6.dp))
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = FontFamily.Serif,
                        fontSize = 18.sp
                    ),
                    color = MuralColors.InkPrimary
                )
                Icon(
                    painter = painterResource(R.drawable.ic_chevron_right),
                    contentDescription = null,
                    tint = MuralColors.TealAccent,
                    modifier = Modifier.size(16.dp)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(22.dp)
                    .clip(RoundedCornerShape(4.dp))
            ) {
                item.pins.forEach { p ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(parseHexColor(p.hex))
                    )
                }
            }
        }
    }
}

private fun parseHexColor(hex: String): Color {
    return runCatching { Color(android.graphics.Color.parseColor(hex)) }
        .getOrDefault(MuralColors.StoneCyan)
}
