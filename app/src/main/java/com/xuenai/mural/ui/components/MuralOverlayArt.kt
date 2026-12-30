package com.xuenai.mural.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.imageResource
import com.xuenai.mural.R
import com.xuenai.mural.ui.state.MuralSampleKind
import com.xuenai.mural.ui.state.NormalizedStroke
import com.xuenai.mural.ui.util.MuralBitmapHelper

enum class MuralOverlayStage {
    CLEAN,
    ORIGINAL_DAMAGED,
    MARK_DAMAGE,
    ROUGH_REPAIR,
    GUIDED_REPAIR,
    REFINED_V1
}

private const val REF_W = 1122f
private const val REF_H = 1402f

/**
 * Renders a mural image (built-in sample or imported URI) alongside exact vector overlays
 * aligned to the 1122x1402 reference coordinate system of "飞天捧莲".
 */
@Composable
fun MuralArtworkView(
    sampleKind: MuralSampleKind,
    overlayStage: MuralOverlayStage,
    modifier: Modifier = Modifier,
    customUriString: String? = null,
    userStrokes: List<NormalizedStroke> = emptyList(),
    contentScale: ContentScale = ContentScale.Crop,
    alignment: Alignment = Alignment.Center,
    extraOverlay: DrawScope.(sx: Float, sy: Float) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val flyingBitmap = ImageBitmap.imageResource(R.drawable.mural_flying_apsara)
    val lotusBitmap = ImageBitmap.imageResource(R.drawable.mural_lotus_caisson)

    val customBitmap = if (sampleKind == MuralSampleKind.CUSTOM && customUriString != null) {
        androidx.compose.runtime.remember(customUriString) {
            MuralBitmapHelper.loadBitmapFromUri(context, customUriString)?.asImageBitmap()
        }
    } else null

    val bitmap = when (sampleKind) {
        MuralSampleKind.LOTUS_CAISSON -> lotusBitmap
        MuralSampleKind.CUSTOM -> customBitmap ?: flyingBitmap
        MuralSampleKind.FLYING_APSARA,
        MuralSampleKind.MOUNTAIN_PAGODA -> flyingBitmap
    }

    Box(modifier = modifier) {
        Image(
            bitmap = bitmap,
            contentDescription = null,
            contentScale = contentScale,
            alignment = alignment,
            modifier = Modifier.fillMaxSize()
        )

        Canvas(modifier = Modifier.fillMaxSize()) {
            val srcW = bitmap.width.toFloat().coerceAtLeast(1f)
            val srcH = bitmap.height.toFloat().coerceAtLeast(1f)
            val cropScale = maxOf(size.width / srcW, size.height / srcH)
            val drawnW = srcW * cropScale
            val drawnH = srcH * cropScale
            val alignOffsetX = when (alignment) {
                Alignment.TopStart, Alignment.CenterStart, Alignment.BottomStart -> 0f
                Alignment.TopEnd, Alignment.CenterEnd, Alignment.BottomEnd -> size.width - drawnW
                else -> (size.width - drawnW) / 2f
            }
            val alignOffsetY = when (alignment) {
                Alignment.TopStart, Alignment.TopCenter, Alignment.TopEnd -> 0f
                Alignment.BottomStart, Alignment.BottomCenter, Alignment.BottomEnd -> size.height - drawnH
                else -> (size.height - drawnH) / 2f
            }

            val sx = drawnW / REF_W
            val sy = drawnH / REF_H

            // Apply restoration/damage overlay aligned directly to the cropped mural image
            if (sampleKind == MuralSampleKind.FLYING_APSARA || sampleKind == MuralSampleKind.CUSTOM) {
                withTransform({
                    translate(left = alignOffsetX, top = alignOffsetY)
                }) {
                    drawStageOverlay(overlayStage, sx, sy)
                }
            }

            // User-drawn damage brush strokes (stored in normalized 0..1 canvas coordinates)
            userStrokes.forEach { stroke ->
                if (stroke.points.size == 1) {
                    val p = stroke.points.first()
                    drawCircle(
                        color = Color(0x88BD482C),
                        radius = stroke.radiusFraction * size.minDimension,
                        center = Offset(p.x * size.width, p.y * size.height)
                    )
                } else if (stroke.points.size > 1) {
                    val path = Path().apply {
                        val first = stroke.points.first()
                        moveTo(first.x * size.width, first.y * size.height)
                        for (i in 1 until stroke.points.size) {
                            val pt = stroke.points[i]
                            lineTo(pt.x * size.width, pt.y * size.height)
                        }
                    }
                    drawPath(
                        path = path,
                        color = Color(0x88BD482C),
                        style = Stroke(
                            width = stroke.radiusFraction * size.minDimension * 2f,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                }
            }

            extraOverlay(sx, sy)
        }
    }
}

fun DrawScope.drawStageOverlay(
    stage: MuralOverlayStage,
    sx: Float,
    sy: Float
) {
    when (stage) {
        MuralOverlayStage.CLEAN -> Unit

        MuralOverlayStage.ORIGINAL_DAMAGED -> {
            drawPlasterPatch(sx, sy, withMarkSelection = false)
        }

        MuralOverlayStage.MARK_DAMAGE -> {
            drawPlasterPatch(sx, sy, withMarkSelection = true)
        }

        MuralOverlayStage.ROUGH_REPAIR -> {
            val patchPath = buildPlasterOuterPath(sx, sy)
            drawPath(patchPath, color = Color(0x63B99470))

            val roughFill = Path().apply {
                moveTo(178f * sx, 482f * sy)
                quadraticTo(221f * sx, 502f * sy, 249f * sx, 499f * sy)
                quadraticTo(285f * sx, 496f * sy, 318f * sx, 482f * sy)
                lineTo(347f * sx, 487f * sy)
                lineTo(354f * sx, 501f * sy)
                quadraticTo(342f * sx, 530f * sy, 334f * sx, 576f * sy)
                quadraticTo(295f * sx, 578f * sy, 260f * sx, 573f * sy)
                lineTo(253f * sx, 564f * sy)
                quadraticTo(218f * sx, 568f * sy, 182f * sx, 546f * sy)
                close()
            }
            drawPath(roughFill, color = Color(0x9C4F5368))

            val seamLine = Path().apply {
                moveTo(178f * sx, 482f * sy)
                quadraticTo(224f * sx, 508f * sy, 260f * sx, 499f * sy)
                quadraticTo(304f * sx, 490f * sy, 348f * sx, 487f * sy)
            }
            drawPath(
                path = seamLine,
                color = Color(0xFF68503F),
                style = Stroke(width = 3.5f * ((sx + sy) / 2f), cap = StrokeCap.Round)
            )
        }

        MuralOverlayStage.GUIDED_REPAIR -> {
            val guidedFill = Path().apply {
                moveTo(179f * sx, 486f * sy)
                quadraticTo(264f * sx, 512f * sy, 351f * sx, 491f * sy)
                lineTo(343f * sx, 582f * sy)
                quadraticTo(267f * sx, 595f * sy, 184f * sx, 545f * sy)
                close()
            }
            drawPath(guidedFill, color = Color(0xCC46516C))
        }

        MuralOverlayStage.REFINED_V1 -> {
            val mend = Path().apply {
                moveTo(270f * sx, 578f * sy)
                quadraticTo(294f * sx, 568f * sy, 347f * sx, 573f * sy)
                lineTo(341f * sx, 581f * sy)
                lineTo(308f * sx, 585f * sy)
                lineTo(280f * sx, 580f * sy)
                close()
            }
            drawPath(mend, color = Color(0xFF454965))
            drawPath(
                path = mend,
                color = Color(0xFF463F37),
                style = Stroke(width = 2f * ((sx + sy) / 2f))
            )
        }
    }
}

private fun DrawScope.drawPlasterPatch(
    sx: Float,
    sy: Float,
    withMarkSelection: Boolean
) {
    val scaleAvg = (sx + sy) / 2f
    val outer = buildPlasterOuterPath(sx, sy)
    drawPath(outer, color = Color(0xFFE3CCAB))
    drawPath(
        path = outer,
        color = Color(0xB8896748),
        style = Stroke(width = 4.5f * scaleAvg, join = StrokeJoin.Round)
    )

    val innerTexture = Path().apply {
        moveTo(201f * sx, 471f * sy)
        lineTo(228f * sx, 465f * sy)
        lineTo(268f * sx, 483f * sy)
        lineTo(288f * sx, 458f * sy)
        lineTo(328f * sx, 476f * sy)
        lineTo(316f * sx, 531f * sy)
        lineTo(300f * sx, 571f * sy)
        lineTo(271f * sx, 584f * sy)
        lineTo(211f * sx, 572f * sy)
        lineTo(202f * sx, 547f * sy)
        lineTo(218f * sx, 502f * sy)
        close()
    }
    drawPath(innerTexture, color = Color(0x80D7B993))

    val cracks = Path().apply {
        moveTo(236f * sx, 462f * sy)
        lineTo(255f * sx, 489f * sy)
        lineTo(244f * sx, 510f * sy)
        lineTo(272f * sx, 525f * sy)
        lineTo(278f * sx, 553f * sy)
        lineTo(294f * sx, 563f * sy)
        moveTo(255f * sx, 488f * sy)
        lineTo(286f * sx, 478f * sy)
        moveTo(273f * sx, 532f * sy)
        lineTo(243f * sx, 542f * sy)
    }
    drawPath(
        path = cracks,
        color = Color(0xA69F815F),
        style = Stroke(width = 2.2f * scaleAvg, cap = StrokeCap.Round)
    )

    if (withMarkSelection) {
        drawPath(outer, color = Color(0x87BD482C))
        drawPath(
            path = outer,
            color = Color(0xFF962D1D),
            style = Stroke(width = 7f * scaleAvg, join = StrokeJoin.Round)
        )
        drawPath(
            path = outer,
            color = Color(0xFFFFF9E7),
            style = Stroke(
                width = 3f * scaleAvg,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f * scaleAvg, 6f * scaleAvg))
            )
        )
    }
}

private fun buildPlasterOuterPath(sx: Float, sy: Float): Path {
    val pts = floatArrayOf(
        185f, 467f, 199f, 454f, 210f, 460f, 233f, 446f, 249f, 455f,
        266f, 443f, 281f, 448f, 292f, 436f, 312f, 439f, 324f, 456f,
        338f, 452f, 351f, 469f, 346f, 483f, 360f, 502f, 346f, 515f,
        352f, 537f, 335f, 552f, 343f, 565f, 334f, 588f, 305f, 583f,
        298f, 596f, 278f, 590f, 262f, 601f, 249f, 589f, 223f, 594f,
        201f, 585f, 207f, 571f, 189f, 567f, 190f, 549f, 175f, 538f,
        184f, 521f, 170f, 503f, 184f, 490f
    )
    return Path().apply {
        moveTo(pts[0] * sx, pts[1] * sy)
        var i = 2
        while (i < pts.size) {
            lineTo(pts[i] * sx, pts[i + 1] * sy)
            i += 2
        }
        close()
    }
}

/**
 * Hand-drawn lotus-and-ribbon vignette vector for the P 修复手记 poster.
 */
@Composable
fun RestorationNoteVignette(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val sx = size.width / 185f
        val sy = size.height / 82f
        val scaleAvg = (sx + sy) / 2f

        val wave1 = Path().apply {
            moveTo(5f * sx, 51f * sy)
            quadraticTo(23f * sx, 61f * sy, 39f * sx, 49f * sy)
            quadraticTo(52f * sx, 38f * sy, 68f * sx, 51f * sy)
            quadraticTo(89f * sx, 62f * sy, 110f * sx, 55f * sy)
            quadraticTo(120f * sx, 52f * sy, 135f * sx, 49f * sy)
            quadraticTo(155f * sx, 45f * sy, 176f * sx, 56f * sy)
            moveTo(19f * sx, 66f * sy)
            quadraticTo(35f * sx, 66f * sy, 46f * sx, 55f * sy)
            quadraticTo(64f * sx, 49f * sy, 82f * sx, 61f * sy)
            quadraticTo(107f * sx, 72f * sy, 132f * sx, 60f * sy)
            quadraticTo(151f * sx, 53f * sy, 170f * sx, 63f * sy)
        }
        drawPath(
            path = wave1,
            color = Color(0xFF375E5B),
            style = Stroke(width = 1.6f * scaleAvg, cap = StrokeCap.Round)
        )

        val leafFill = Path().apply {
            moveTo(52f * sx, 68f * sy)
            quadraticTo(93f * sx, 79f * sy, 120f * sx, 61f * sy)
            quadraticTo(140f * sx, 54f * sy, 161f * sx, 60f * sy)
            quadraticTo(151f * sx, 48f * sy, 119f * sx, 67f * sy)
            quadraticTo(84f * sx, 76f * sy, 52f * sx, 68f * sy)
            close()
            moveTo(15f * sx, 43f * sy)
            quadraticTo(24f * sx, 32f * sy, 44f * sx, 38f * sy)
            quadraticTo(28f * sx, 30f * sy, 15f * sx, 43f * sy)
            close()
        }
        drawPath(leafFill, color = Color(0xFF296062))

        val rotations = floatArrayOf(0f, -27f, 27f, -56f, 56f)
        rotations.forEachIndexed { idx, deg ->
            val sc = 1f - idx * 0.069f
            withTransform({
                translate(92f * sx, 57f * sy)
                rotate(deg, Offset.Zero)
                scale(sc * sx, sc * sy, Offset.Zero)
            }) {
                val petal = Path().apply {
                    moveTo(0f, 0f)
                    quadraticTo(-21f, -26f, 0f, -47f)
                    quadraticTo(21f, -26f, 0f, 0f)
                    close()
                }
                drawPath(
                    petal,
                    color = if (idx % 2 == 1) Color(0xFFC97650) else Color(0xFFA64D35)
                )
                drawPath(
                    petal,
                    color = Color(0xFF733C2C),
                    style = Stroke(width = 1.2f)
                )
                drawLine(
                    color = Color(0xFFF6D8A1),
                    start = Offset(0f, -7f),
                    end = Offset(0f, -34f),
                    strokeWidth = 1.2f,
                    cap = StrokeCap.Round
                )
            }
        }
        drawOval(
            color = Color(0xFFCE964D),
            topLeft = Offset((92f - 11f) * sx, (56f - 4f) * sy),
            size = Size(22f * sx, 8f * sy)
        )
    }
}
