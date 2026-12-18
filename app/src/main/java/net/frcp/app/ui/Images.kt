package net.frcp.app.ui

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import java.io.InputStream
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.max
import kotlin.math.roundToInt

class Images(private val open: (String) -> InputStream) {
    private val bitmaps = ConcurrentHashMap<String, ImageBitmap>()
    private val slices = HashMap<String, NineSlice>()

    operator fun get(path: String): ImageBitmap = bitmaps.computeIfAbsent(path) {
        open(path).use { BitmapFactory.decodeStream(it) }.apply { setHasMipMap(true) }.asImageBitmap()
    }

    fun nineSlice(path: String, slice: Int): NineSlice =
        slices.getOrPut(path) { NineSlice(get(path).asAndroidBitmap(), slice) }
}

val LocalImages = staticCompositionLocalOf<Images> { error("No images provided") }

enum class Tile { Stretch, Repeat, Round }

class NineSlice(image: Bitmap, slice: Int) {
    private val slice = slice.toFloat()
    private val pieces: List<Bitmap>
    private val shaders: List<BitmapShader>
    private val paint = Paint(Paint.FILTER_BITMAP_FLAG)
    private val matrix = Matrix()
    private val rect = RectF()

    init {
        val xs = intArrayOf(0, slice, image.width - slice, image.width)
        val ys = intArrayOf(0, slice, image.height - slice, image.height)
        pieces = List(9) { i ->
            val c = i % 3
            val r = i / 3
            Bitmap.createBitmap(image, xs[c], ys[r], xs[c + 1] - xs[c], ys[r + 1] - ys[r])
        }
        shaders = pieces.map { BitmapShader(it, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT) }
    }

    fun draw(canvas: Canvas, width: Float, height: Float, border: Float, edges: Tile, fill: Boolean) {
        val xs = floatArrayOf(0f, border, width - border, width)
        val ys = floatArrayOf(0f, border, height - border, height)
        for (i in drawnPieces(fill)) {
            rect.set(xs[i % 3], ys[i / 3], xs[i % 3 + 1], ys[i / 3 + 1])
            drawPiece(canvas, i, border / slice, edges)
        }
    }

    private fun drawPiece(canvas: Canvas, i: Int, scale: Float, edges: Tile) {
        if (!rect.isEmpty) fillPiece(canvas, i, scale, edges)
    }

    private fun fillPiece(canvas: Canvas, i: Int, scale: Float, edges: Tile) {
        if (stretched(i, edges)) canvas.drawBitmap(pieces[i], null, rect, paint) else tilePiece(canvas, i, scale, edges)
    }

    private fun tilePiece(canvas: Canvas, i: Int, scale: Float, edges: Tile) {
        val piece = pieces[i]
        val tileW = tileSide(i % 3 == 1, rect.width(), piece.width * scale, edges)
        val tileH = tileSide(i / 3 == 1, rect.height(), piece.height * scale, edges)
        matrix.setScale(tileW / piece.width, tileH / piece.height)
        matrix.postTranslate(rect.left, rect.top)
        shaders[i].setLocalMatrix(matrix)
        paint.shader = shaders[i]
        canvas.drawRect(rect, paint)
        paint.shader = null
    }

    fun drawInlay(canvas: Canvas, width: Float, height: Float, inset: Float) {
        rect.set(inset, inset, width - inset, height - inset)
        canvas.drawBitmap(pieces[4], null, rect, paint)
    }
}

private val CORNERS = setOf(0, 2, 6, 8)

private fun drawnPieces(fill: Boolean) = (0 until 9).filter { it != 4 || fill }

private fun stretched(piece: Int, edges: Tile) = piece in CORNERS || edges == Tile.Stretch

private fun tileSide(middle: Boolean, length: Float, size: Float, edges: Tile) =
    if (middle) tileLength(length, size, edges) else length

internal fun tileLength(length: Float, size: Float, edges: Tile) =
    if (edges == Tile.Round) length / max(1, (length / size).roundToInt()) else size

fun Modifier.nineSlice(slices: NineSlice, border: Dp, edges: Tile = Tile.Repeat, fill: Boolean = true) = drawBehind {
    val b = max(1, border.toPx().roundToInt()).toFloat()
    drawIntoCanvas { slices.draw(it.nativeCanvas, size.width, size.height, b, edges, fill) }
}

fun DrawScope.drawPart(
    image: ImageBitmap, x: Int, y: Int, w: Int, h: Int,
    dstOffset: IntOffset = IntOffset.Zero,
    dstSize: IntSize = IntSize(size.width.roundToInt(), size.height.roundToInt()),
    alpha: Float = 1f,
    colorFilter: ColorFilter? = null,
) = drawImage(image, IntOffset(x, y), IntSize(w, h), dstOffset, dstSize, alpha = alpha, colorFilter = colorFilter)

fun Boolean.bit() = if (this) 1 else 0

fun DrawScope.drawCell(atlas: ImageBitmap, index: Int, cols: Int, colorFilter: ColorFilter? = null) {
    val cell = atlas.width / cols
    drawPart(atlas, index % cols * cell, index / cols * cell, cell, cell, colorFilter = colorFilter)
}
