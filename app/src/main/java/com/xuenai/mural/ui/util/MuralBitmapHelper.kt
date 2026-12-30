package com.xuenai.mural.ui.util

import android.content.ClipData
import android.content.ClipboardManager
import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Rect
import android.net.Uri
import android.os.Environment
import android.provider.MediaStore
import com.xuenai.mural.R
import com.xuenai.mural.ui.state.ColorPaletteSet
import com.xuenai.mural.ui.state.ColorPin
import com.xuenai.mural.ui.state.MuralSampleKind
import org.json.JSONArray
import org.json.JSONObject
import java.io.OutputStreamWriter
import kotlin.math.roundToInt

object MuralBitmapHelper {

    private data class MineralColorRef(val name: String, val r: Int, val g: Int, val b: Int)

    private val mineralDictionary = listOf(
        MineralColorRef("朱砂", 0xA6, 0x4D, 0x35),
        MineralColorRef("赭石", 0x95, 0x59, 0x32),
        MineralColorRef("绛红", 0x82, 0x1E, 0x22),
        MineralColorRef("沙金", 0xC9, 0x9A, 0x60),
        MineralColorRef("浅绢", 0xE9, 0xC7, 0xAB),
        MineralColorRef("月白", 0xEE, 0xE6, 0xD8),
        MineralColorRef("墨色", 0x30, 0x2D, 0x28),
        MineralColorRef("黛蓝", 0x55, 0x5C, 0x73),
        MineralColorRef("靛青", 0x32, 0x44, 0x55),
        MineralColorRef("石青", 0x32, 0x6B, 0x65),
        MineralColorRef("青灰", 0x75, 0x81, 0x73),
        MineralColorRef("石绿", 0x49, 0x75, 0x49),
        MineralColorRef("藤黄", 0xED, 0xBC, 0x45),
        MineralColorRef("青莲", 0x74, 0x55, 0x88),
        MineralColorRef("胭脂", 0xD7, 0x72, 0x75),
        MineralColorRef("玄青", 0x25, 0x33, 0x46),
        MineralColorRef("芥绿", 0x92, 0x92, 0x45),
        MineralColorRef("天青", 0x75, 0x9D, 0xB5),
        MineralColorRef("灰褐", 0x95, 0x7E, 0x6A),
        MineralColorRef("浅灰", 0xB3, 0xAF, 0xB2),
        MineralColorRef("苍蓝", 0x51, 0x83, 0xAB),
        MineralColorRef("琥珀", 0xB3, 0x78, 0x41),
        MineralColorRef("海蓝", 0x20, 0x54, 0xAA)
    )

    fun loadSampleBitmap(context: Context, kind: MuralSampleKind, customUri: String?): Bitmap? {
        val options = BitmapFactory.Options().apply { inScaled = false }
        return when (kind) {
            MuralSampleKind.LOTUS_CAISSON ->
                BitmapFactory.decodeResource(context.resources, R.drawable.mural_lotus_caisson, options)
            MuralSampleKind.CUSTOM ->
                customUri?.let { loadBitmapFromUri(context, it) }
            MuralSampleKind.FLYING_APSARA,
            MuralSampleKind.MOUNTAIN_PAGODA ->
                BitmapFactory.decodeResource(context.resources, R.drawable.mural_flying_apsara, options)
        }
    }

    fun loadBitmapFromUri(context: Context, uriString: String): Bitmap? {
        return runCatching {
            val uri = Uri.parse(uriString)
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream)
            }
        }.getOrNull()
    }

    fun sampleColorPin(bitmap: Bitmap, normX: Float, normY: Float): ColorPin {
        val clampedX = (normX.coerceIn(0f, 0.9999f) * bitmap.width).toInt()
            .coerceIn(0, (bitmap.width - 1).coerceAtLeast(0))
        val clampedY = (normY.coerceIn(0f, 0.9999f) * bitmap.height).toInt()
            .coerceIn(0, (bitmap.height - 1).coerceAtLeast(0))
        val pixel = bitmap.getPixel(clampedX, clampedY)
        val r = android.graphics.Color.red(pixel)
        val g = android.graphics.Color.green(pixel)
        val b = android.graphics.Color.blue(pixel)
        val hex = String.format("#%02X%02X%02X", r, g, b)
        val name = nearestMineralColorName(r, g, b)
        return ColorPin(x = clampedX, y = clampedY, hex = hex, label = name)
    }

    fun nearestMineralColorName(r: Int, g: Int, b: Int): String {
        var best = "采样色"
        var minDist = Int.MAX_VALUE
        for (ref in mineralDictionary) {
            val dr = r - ref.r
            val dg = g - ref.g
            val db = b - ref.b
            val d = dr * dr + dg * dg + db * db
            if (d < minDist) {
                minDist = d
                best = ref.name
            }
        }
        return best
    }

    fun copyTextToClipboard(context: Context, label: String, text: String) {
        val clipboard = context.getSystemService(ClipboardManager::class.java)
        clipboard?.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    fun buildPaletteExportText(palettes: List<ColorPaletteSet>): String {
        return palettes.joinToString("\n\n") { item ->
            buildString {
                appendLine("${item.title}　${item.width} × ${item.height} px")
                item.pins.forEachIndexed { idx, p ->
                    append("${p.label}　${p.hex}　X ${p.x}　Y ${p.y}")
                    if (idx < item.pins.lastIndex) appendLine()
                }
            }
        }
    }

    fun saveMuralPngToGallery(
        context: Context,
        title: String,
        sampleKind: MuralSampleKind,
        customUri: String?,
        asRestorationNote: Boolean
    ): Result<String> {
        return runCatching {
            val source = loadSampleBitmap(context, sampleKind, customUri)
                ?: error("无法加载图像")
            val outputBitmap = if (asRestorationNote) {
                composeRestorationNoteBitmap(title, source)
            } else {
                source
            }
            val safeName = title.replace(Regex("[^\\u4e00-\\u9fa5A-Za-z0-9_-]"), "_")
            val fileName = if (asRestorationNote) {
                "续绘-${safeName}-修复手记.png"
            } else {
                "续绘-${safeName}-修复图.png"
            }
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                put(
                    MediaStore.Images.Media.RELATIVE_PATH,
                    "${Environment.DIRECTORY_PICTURES}/续绘"
                )
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: error("无法创建相册文件")
            resolver.openOutputStream(uri)?.use { out ->
                outputBitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            } ?: error("写入图像失败")
            if (asRestorationNote && outputBitmap !== source) {
                outputBitmap.recycle()
            }
            fileName
        }
    }

    fun savePaletteTextToDownloads(
        context: Context,
        fileName: String,
        content: String
    ): Result<String> {
        return runCatching {
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, "text/plain")
                put(
                    MediaStore.Downloads.RELATIVE_PATH,
                    "${Environment.DIRECTORY_DOWNLOADS}/续绘"
                )
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                ?: error("无法创建导出文件")
            resolver.openOutputStream(uri)?.use { out ->
                OutputStreamWriter(out, Charsets.UTF_8).use { writer ->
                    writer.write("\uFEFF")
                    writer.write(content)
                }
            } ?: error("写入文件失败")
            fileName
        }
    }

    private fun composeRestorationNoteBitmap(title: String, mural: Bitmap): Bitmap {
        val w = 1080
        val h = 1440
        val out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        // Top half mural
        val cropH = (mural.width * 720f / w).roundToInt().coerceAtMost(mural.height)
        val srcRect = Rect(0, 0, mural.width, cropH)
        val dstRect = Rect(0, 0, w, 720)
        canvas.drawBitmap(mural, srcRect, dstRect, null)

        // Bottom half warm Xuan paper
        val paperPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFF5EDDC.toInt() }
        canvas.drawRect(0f, 720f, w.toFloat(), h.toFloat(), paperPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF302D28.toInt()
            textSize = 68f
            textAlign = Paint.Align.CENTER
            typeface = android.graphics.Typeface.SERIF
        }
        canvas.drawText(title, w / 2f, 870f, titlePaint)

        // Small lotus ornament in center
        val stemPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF296062.toInt()
            strokeWidth = 5f
            style = Paint.Style.STROKE
        }
        canvas.drawLine(310f, 1110f, 770f, 1110f, stemPaint)
        val petalPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFA64D35.toInt() }
        canvas.drawOval(490f, 975f, 590f, 1105f, petalPaint)

        val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFF205C5B.toInt()
            textSize = 38f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("续绘 · 修复手记", w / 2f - 42f, 1320f, footerPaint)

        val sealPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFA64D35.toInt() }
        canvas.drawRoundRect(685f, 1272f, 742f, 1352f, 6f, 6f, sealPaint)
        val sealTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0xFFF9E7BD.toInt()
            textSize = 26f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("摹", 713.5f, 1304f, sealTextPaint)
        canvas.drawText("绘", 713.5f, 1338f, sealTextPaint)

        return out
    }
}

object ColorPaletteStorage {
    private const val PREFS_NAME = "xuhui_palettes_prefs"
    private const val KEY_PALETTES = "saved_palettes_v1"
    private const val KEY_NICKNAME = "user_nickname"
    private const val KEY_AVATAR = "user_avatar"

    fun loadSavedPalettes(context: Context): List<ColorPaletteSet> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_PALETTES, null) ?: return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    val pinsArr = obj.getJSONArray("pins")
                    val pins = buildList {
                        for (j in 0 until pinsArr.length()) {
                            val p = pinsArr.getJSONObject(j)
                            add(
                                ColorPin(
                                    x = p.getInt("x"),
                                    y = p.getInt("y"),
                                    hex = p.getString("hex"),
                                    label = p.getString("label")
                                )
                            )
                        }
                    }
                    if (pins.size == 5) {
                        add(
                            ColorPaletteSet(
                                id = obj.getString("id"),
                                title = obj.getString("title"),
                                sampleKind = MuralSampleKind.valueOf(obj.getString("sampleKind")),
                                width = obj.getInt("width"),
                                height = obj.getInt("height"),
                                pins = pins,
                                customUriString = obj.optString("customUriString").takeIf { it.isNotEmpty() }
                            )
                        )
                    }
                }
            }
        }.getOrDefault(emptyList())
    }

    fun savePalettes(context: Context, list: List<ColorPaletteSet>) {
        val arr = JSONArray()
        list.forEach { set ->
            val obj = JSONObject().apply {
                put("id", set.id)
                put("title", set.title)
                put("sampleKind", set.sampleKind.name)
                put("width", set.width)
                put("height", set.height)
                put("customUriString", set.customUriString ?: "")
                val pinsArr = JSONArray()
                set.pins.forEach { p ->
                    pinsArr.put(
                        JSONObject().apply {
                            put("x", p.x)
                            put("y", p.y)
                            put("hex", p.hex)
                            put("label", p.label)
                        }
                    )
                }
                put("pins", pinsArr)
            }
            arr.put(obj)
        }
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_PALETTES, arr.toString())
            .apply()
    }

    fun loadUserNickname(context: Context): String =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_NICKNAME, "修复者") ?: "修复者"

    fun saveUserNickname(context: Context, nickname: String) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_NICKNAME, nickname)
            .apply()
    }
}
