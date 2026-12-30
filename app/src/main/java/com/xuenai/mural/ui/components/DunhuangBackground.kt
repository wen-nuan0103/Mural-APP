package com.xuenai.mural.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.xuenai.mural.R
import com.xuenai.mural.ui.theme.MuralColors
import kotlin.math.roundToInt

private const val PAPER_SLICE_END_RATIO = 0.65f
private const val RIBBON_SLICE_START_RATIO = 0.665f

/**
 * Full-bleed Xuan-paper and Dunhuang ribbon background for the splash screen.
 * Anchors the ribbon illustration at the bottom without horizontally cropping its edges.
 */
@Composable
fun SplashXuanBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val muralBitmap = ImageBitmap.imageResource(R.drawable.bg_dunhuang_mural)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MuralColors.XuanPaper)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val canvasW = size.width
            val canvasH = size.height
            if (canvasW <= 0f || canvasH <= 0f) return@Canvas

            val imgW = muralBitmap.width
            val imgH = muralBitmap.height
            val paperCropH = (imgH * PAPER_SLICE_END_RATIO).roundToInt()

            drawImageCroppedToFill(
                bitmap = muralBitmap,
                srcOffset = IntOffset.Zero,
                srcSize = IntSize(imgW, paperCropH),
                dstOffset = IntOffset.Zero,
                dstSize = IntSize(canvasW.roundToInt(), canvasH.roundToInt())
            )

            val scaledMuralH = canvasW * imgH.toFloat() / imgW.toFloat()
            val muralTop = (canvasH - scaledMuralH).roundToInt()
            val drawHeight = scaledMuralH.roundToInt()

            drawWithAlphaFeather(
                left = 0f,
                top = muralTop.toFloat(),
                width = canvasW,
                height = drawHeight.toFloat(),
                featherStops = arrayOf(
                    0.00f to Color.Transparent,
                    0.08f to Color.Black,
                    1.00f to Color.Black
                )
            ) {
                drawImage(
                    image = muralBitmap,
                    srcOffset = IntOffset.Zero,
                    srcSize = IntSize(imgW, imgH),
                    dstOffset = IntOffset(0, muralTop),
                    dstSize = IntSize(canvasW.roundToInt(), drawHeight)
                )
            }
        }
        content()
    }
}

/**
 * Xuan-paper background with a softly feathered Dunhuang ribbon band for login screens.
 */
@Composable
fun LoginXuanBackground(
    ribbonTop: Dp,
    ribbonHeight: Dp = 228.dp,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val muralBitmap = ImageBitmap.imageResource(R.drawable.bg_dunhuang_mural)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MuralColors.XuanPaper)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val canvasW = size.width
            val canvasH = size.height
            if (canvasW <= 0f || canvasH <= 0f) return@Canvas

            val imgW = muralBitmap.width
            val imgH = muralBitmap.height
            val paperCropH = (imgH * PAPER_SLICE_END_RATIO).roundToInt()
            val upperRegionH = (canvasH * 0.78f).roundToInt()

            drawWithAlphaFeather(
                left = 0f,
                top = 0f,
                width = canvasW,
                height = upperRegionH.toFloat(),
                featherStops = arrayOf(
                    0.00f to Color.Black,
                    0.72f to Color.Black,
                    1.00f to Color.Transparent
                )
            ) {
                drawImageCroppedToFill(
                    bitmap = muralBitmap,
                    srcOffset = IntOffset.Zero,
                    srcSize = IntSize(imgW, paperCropH),
                    dstOffset = IntOffset.Zero,
                    dstSize = IntSize(canvasW.roundToInt(), upperRegionH)
                )
            }

            val ribbonSrcTop = (imgH * RIBBON_SLICE_START_RATIO).roundToInt()
            val ribbonSrcH = imgH - ribbonSrcTop
            val bandTopPx = ribbonTop.toPx()
            val bandHeightPx = ribbonHeight.toPx()

            drawWithAlphaFeather(
                left = 0f,
                top = bandTopPx,
                width = canvasW,
                height = bandHeightPx,
                featherStops = arrayOf(
                    0.00f to Color.Transparent,
                    0.10f to Color.Black,
                    0.70f to Color.Black,
                    1.00f to Color.Transparent
                )
            ) {
                drawImage(
                    image = muralBitmap,
                    srcOffset = IntOffset(0, ribbonSrcTop),
                    srcSize = IntSize(imgW, ribbonSrcH),
                    dstOffset = IntOffset(0, bandTopPx.roundToInt()),
                    dstSize = IntSize(canvasW.roundToInt(), bandHeightPx.roundToInt())
                )
            }
        }
        content()
    }
}

/**
 * Warm Xuan-paper canvas with subtle paper grain and top-right faded lotus caisson watermark
 * used across Workbench, Archive, Color Picker, and Review screens.
 */
@Composable
fun WorkbenchXuanBackground(
    modifier: Modifier = Modifier,
    showLotusWatermark: Boolean = true,
    content: @Composable BoxScope.() -> Unit
) {
    val muralBitmap = ImageBitmap.imageResource(R.drawable.bg_dunhuang_mural)
    val lotusBitmap = ImageBitmap.imageResource(R.drawable.mural_lotus_caisson)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        MuralColors.PaperGradientStart,
                        MuralColors.PaperGradientMid,
                        MuralColors.PaperGradientEnd
                    ),
                    start = Offset.Zero,
                    end = Offset(900f, 2200f)
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val canvasW = size.width
            val canvasH = size.height
            if (canvasW <= 0f || canvasH <= 0f) return@Canvas

            val paperCropH = (muralBitmap.height * PAPER_SLICE_END_RATIO).roundToInt()
            drawWithAlpha(alpha = 0.28f) {
                drawImageCroppedToFill(
                    bitmap = muralBitmap,
                    srcOffset = IntOffset.Zero,
                    srcSize = IntSize(muralBitmap.width, paperCropH),
                    dstOffset = IntOffset.Zero,
                    dstSize = IntSize(canvasW.roundToInt(), canvasH.roundToInt())
                )
            }

            if (showLotusWatermark) {
                val watermarkSize = 216.dp.toPx()
                val wmLeft = canvasW - watermarkSize * 0.68f
                val wmTop = -watermarkSize * 0.24f
                val wmRect = Rect(
                    offset = Offset(wmLeft, wmTop),
                    size = Size(watermarkSize, watermarkSize)
                )
                drawIntoCanvas { canvas ->
                    canvas.saveLayer(wmRect, Paint().apply { alpha = 0.12f })
                    drawImage(
                        image = lotusBitmap,
                        srcOffset = IntOffset.Zero,
                        srcSize = IntSize(lotusBitmap.width, lotusBitmap.height),
                        dstOffset = IntOffset(wmLeft.roundToInt(), wmTop.roundToInt()),
                        dstSize = IntSize(watermarkSize.roundToInt(), watermarkSize.roundToInt())
                    )
                    drawRect(
                        brush = Brush.radialGradient(
                            0.25f to Color.Black,
                            0.72f to Color.Transparent,
                            center = Offset(wmLeft + watermarkSize / 2f, wmTop + watermarkSize / 2f),
                            radius = watermarkSize * 0.5f
                        ),
                        topLeft = Offset(wmLeft, wmTop),
                        size = Size(watermarkSize, watermarkSize),
                        blendMode = BlendMode.DstIn
                    )
                    canvas.restore()
                }
            }
        }
        content()
    }
}

/**
 * Deep mineral stone-cyan background with gold-line Flying Apsara illustration
 * used for dark workspace screens (05 Mark Damage, 06 Repair Progress, 08 Adjust Contour).
 */
@Composable
fun NightApsaraBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MuralColors.NightSurfaceTop,
                        MuralColors.NightSurfaceMid,
                        MuralColors.NightSurfaceBottom
                    )
                )
            )
    ) {
        Image(
            painter = painterResource(R.drawable.bg_night_apsara),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.BottomCenter,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer { compositingStrategy = CompositingStrategy.Auto }
                .alpha(0.92f)
        )
        content()
    }
}

private fun DrawScope.drawImageCroppedToFill(
    bitmap: ImageBitmap,
    srcOffset: IntOffset,
    srcSize: IntSize,
    dstOffset: IntOffset,
    dstSize: IntSize
) {
    if (dstSize.width <= 0 || dstSize.height <= 0 || srcSize.width <= 0 || srcSize.height <= 0) return

    val srcAspect = srcSize.width.toFloat() / srcSize.height.toFloat()
    val dstAspect = dstSize.width.toFloat() / dstSize.height.toFloat()

    val adjustedSrcOffset: IntOffset
    val adjustedSrcSize: IntSize

    if (srcAspect > dstAspect) {
        val croppedW = (srcSize.height * dstAspect).roundToInt().coerceAtLeast(1)
        val dx = (srcSize.width - croppedW) / 2
        adjustedSrcOffset = IntOffset(srcOffset.x + dx, srcOffset.y)
        adjustedSrcSize = IntSize(croppedW, srcSize.height)
    } else {
        val croppedH = (srcSize.width / dstAspect).roundToInt().coerceAtLeast(1)
        val dy = (srcSize.height - croppedH) / 2
        adjustedSrcOffset = IntOffset(srcOffset.x, srcOffset.y + dy)
        adjustedSrcSize = IntSize(srcSize.width, croppedH)
    }

    drawImage(
        image = bitmap,
        srcOffset = adjustedSrcOffset,
        srcSize = adjustedSrcSize,
        dstOffset = dstOffset,
        dstSize = dstSize
    )
}

private fun DrawScope.drawWithAlpha(
    alpha: Float,
    drawContent: DrawScope.() -> Unit
) {
    val rect = Rect(Offset.Zero, size)
    drawIntoCanvas { canvas ->
        canvas.saveLayer(rect, Paint().apply { this.alpha = alpha })
        drawContent()
        canvas.restore()
    }
}

private fun DrawScope.drawWithAlphaFeather(
    left: Float,
    top: Float,
    width: Float,
    height: Float,
    featherStops: Array<Pair<Float, Color>>,
    drawContent: DrawScope.() -> Unit
) {
    if (width <= 0f || height <= 0f) return
    val layerRect = Rect(
        offset = Offset(left, top),
        size = Size(width, height)
    )
    drawIntoCanvas { canvas ->
        canvas.saveLayer(layerRect, Paint())
        drawContent()
        drawRect(
            brush = Brush.verticalGradient(
                colorStops = featherStops,
                startY = top,
                endY = top + height
            ),
            topLeft = Offset(left, top),
            size = Size(width, height),
            blendMode = BlendMode.DstIn
        )
        canvas.restore()
    }
}
