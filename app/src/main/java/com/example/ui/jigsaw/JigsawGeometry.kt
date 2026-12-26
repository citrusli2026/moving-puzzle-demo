package com.example.ui.jigsaw

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.createBitmap
import com.example.model.PuzzleDifficulty
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.abs

/**
 * Edge type for one side of a jigsaw piece:
 *  0 = flat outer frame edge
 * +1 = outward rounded tab
 * -1 = inward rounded socket
 */
data class PieceEdges(
    val top: Int,
    val right: Int,
    val bottom: Int,
    val left: Int,
)

data class SlicedPieceBitmap(
    val row: Int,
    val col: Int,
    val edges: PieceEdges,
    val pieceBitmap: ImageBitmap,
    val socketPath: androidx.compose.ui.graphics.Path,
)

data class PreparedPuzzleSet(
    val animalId: String,
    val difficulty: PuzzleDifficulty,
    val cellSizePx: Float,
    val padPx: Float,
    val woodDepthPx: Float,
    val fullImage: ImageBitmap,
    val pieces: List<SlicedPieceBitmap>,
)

object JigsawGeometry {
    const val TAB_PAD_RATIO = 0.28f
    const val WOOD_DEPTH_RATIO = 0.06f

    /**
     * Generates a deterministic, mathematically complementary edge layout for [cols] x [rows].
     */
    fun generateEdgeGrid(cols: Int, rows: Int, seed: Int): List<List<PieceEdges>> {
        val horizontal = Array(rows - 1) { r ->
            IntArray(cols) { c ->
                val hash = abs(seed * 31 + r * 17 + c * 13)
                if (hash % 2 == 0) 1 else -1
            }
        }
        val vertical = Array(rows) { r ->
            IntArray(cols - 1) { c ->
                val hash = abs(seed * 43 + r * 19 + c * 23 + 7)
                if (hash % 2 == 0) 1 else -1
            }
        }

        return List(rows) { r ->
            List(cols) { c ->
                PieceEdges(
                    top = if (r == 0) 0 else -horizontal[r - 1][c],
                    right = if (c == cols - 1) 0 else vertical[r][c],
                    bottom = if (r == rows - 1) 0 else horizontal[r][c],
                    left = if (c == 0) 0 else -vertical[r][c - 1],
                )
            }
        }
    }

    /**
     * Builds an Android [Path] for one interlocking jigsaw piece whose base square
     * spans [originX, originX + cellSize] x [originY, originY + cellSize].
     */
    fun buildAndroidPiecePath(
        originX: Float,
        originY: Float,
        cellSize: Float,
        edges: PieceEdges,
    ): Path {
        val path = Path()
        val x0 = originX
        val y0 = originY
        val x1 = originX + cellSize
        val y1 = originY + cellSize

        path.moveTo(x0, y0)
        appendSymmetricEdge(path, x0, y0, x1, y0, edges.top)
        appendSymmetricEdge(path, x1, y0, x1, y1, edges.right)
        appendSymmetricEdge(path, x1, y1, x0, y1, edges.bottom)
        appendSymmetricEdge(path, x0, y1, x0, y0, edges.left)
        path.close()
        return path
    }

    fun buildComposePiecePath(
        originX: Float,
        originY: Float,
        cellSize: Float,
        edges: PieceEdges,
    ): androidx.compose.ui.graphics.Path {
        val path = androidx.compose.ui.graphics.Path()
        val x0 = originX
        val y0 = originY
        val x1 = originX + cellSize
        val y1 = originY + cellSize

        path.moveTo(x0, y0)
        appendSymmetricEdgeCompose(path, x0, y0, x1, y0, edges.top)
        appendSymmetricEdgeCompose(path, x1, y0, x1, y1, edges.right)
        appendSymmetricEdgeCompose(path, x1, y1, x0, y1, edges.bottom)
        appendSymmetricEdgeCompose(path, x0, y1, x0, y0, edges.left)
        path.close()
        return path
    }

    /**
     * Walks clockwise edge from (sx, sy) to (ex, ey) with a chunky Montessori-style
     * symmetric knob protruding along outward normal when edgeSign != 0.
     */
    private fun appendSymmetricEdge(
        path: Path,
        sx: Float,
        sy: Float,
        ex: Float,
        ey: Float,
        edgeSign: Int,
    ) {
        if (edgeSign == 0) {
            path.lineTo(ex, ey)
            return
        }
        val dx = ex - sx
        val dy = ey - sy
        val len = kotlin.math.hypot(dx, dy)
        val nx = (dy / len) * edgeSign
        val ny = (-dx / len) * edgeSign

        fun px(t: Float, n: Float): Float = sx + dx * t + nx * len * n
        fun py(t: Float, n: Float): Float = sy + dy * t + ny * len * n

        // Chunky rounded wooden peg knob — symmetric about t = 0.5
        val neckBase = 0.34f
        val neckEnd = 0.66f
        val knobHeight = 0.22f
        val neckPinch = 0.39f
        val knobShoulder = 0.28f

        path.lineTo(px(neckBase, 0f), py(neckBase, 0f))
        path.cubicTo(
            px(neckBase + 0.05f, 0.01f), py(neckBase + 0.05f, 0.01f),
            px(neckPinch, 0.075f), py(neckPinch, 0.075f),
            px(knobShoulder + 0.05f, 0.145f), py(knobShoulder + 0.05f, 0.145f),
        )
        path.cubicTo(
            px(knobShoulder + 0.02f, knobHeight + 0.01f), py(knobShoulder + 0.02f, knobHeight + 0.01f),
            px(1f - (knobShoulder + 0.02f), knobHeight + 0.01f), py(1f - (knobShoulder + 0.02f), knobHeight + 0.01f),
            px(1f - (knobShoulder + 0.05f), 0.145f), py(1f - (knobShoulder + 0.05f), 0.145f),
        )
        path.cubicTo(
            px(1f - neckPinch, 0.075f), py(1f - neckPinch, 0.075f),
            px(neckEnd - 0.05f, 0.01f), py(neckEnd - 0.05f, 0.01f),
            px(neckEnd, 0f), py(neckEnd, 0f),
        )
        path.lineTo(ex, ey)
    }

    private fun appendSymmetricEdgeCompose(
        path: androidx.compose.ui.graphics.Path,
        sx: Float,
        sy: Float,
        ex: Float,
        ey: Float,
        edgeSign: Int,
    ) {
        if (edgeSign == 0) {
            path.lineTo(ex, ey)
            return
        }
        val dx = ex - sx
        val dy = ey - sy
        val len = kotlin.math.hypot(dx, dy)
        val nx = (dy / len) * edgeSign
        val ny = (-dx / len) * edgeSign

        fun px(t: Float, n: Float): Float = sx + dx * t + nx * len * n
        fun py(t: Float, n: Float): Float = sy + dy * t + ny * len * n

        val neckBase = 0.34f
        val neckEnd = 0.66f
        val knobHeight = 0.22f
        val neckPinch = 0.39f
        val knobShoulder = 0.28f

        path.lineTo(px(neckBase, 0f), py(neckBase, 0f))
        path.cubicTo(
            px(neckBase + 0.05f, 0.01f), py(neckBase + 0.05f, 0.01f),
            px(neckPinch, 0.075f), py(neckPinch, 0.075f),
            px(knobShoulder + 0.05f, 0.145f), py(knobShoulder + 0.05f, 0.145f),
        )
        path.cubicTo(
            px(knobShoulder + 0.02f, knobHeight + 0.01f), py(knobShoulder + 0.02f, knobHeight + 0.01f),
            px(1f - (knobShoulder + 0.02f), knobHeight + 0.01f), py(1f - (knobShoulder + 0.02f), knobHeight + 0.01f),
            px(1f - (knobShoulder + 0.05f), 0.145f), py(1f - (knobShoulder + 0.05f), 0.145f),
        )
        path.cubicTo(
            px(1f - neckPinch, 0.075f), py(1f - neckPinch, 0.075f),
            px(neckEnd - 0.05f, 0.01f), py(neckEnd - 0.05f, 0.01f),
            px(neckEnd, 0f), py(neckEnd, 0f),
        )
        path.lineTo(ex, ey)
    }

    /**
     * Decodes and slices the animal artwork into interlocking beveled wooden piece bitmaps
     * on [Dispatchers.Default] for silky smooth 60fps dragging.
     */
    suspend fun preparePuzzleSet(
        context: Context,
        animalId: String,
        @DrawableRes imageRes: Int,
        difficulty: PuzzleDifficulty,
        cellSizePx: Int = 260,
    ): PreparedPuzzleSet = withContext(Dispatchers.Default) {
        val cols = difficulty.cols
        val rows = difficulty.rows
        val boardW = cellSizePx * cols
        val boardH = cellSizePx * rows
        val pad = (cellSizePx * TAB_PAD_RATIO).toInt()
        val woodDepth = (cellSizePx * WOOD_DEPTH_RATIO).toInt().coerceAtLeast(8)

        val options = BitmapFactory.Options().apply {
            inScaled = false
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val raw = BitmapFactory.decodeResource(context.resources, imageRes, options)
        val boardBitmap = centerCropBitmap(raw, boardW, boardH)
        if (raw != boardBitmap) {
            raw.recycle()
        }

        val edgeGrid = generateEdgeGrid(cols, rows, seed = animalId.hashCode() + difficulty.id * 97)
        val bitmapW = cellSizePx + pad * 2
        val bitmapH = cellSizePx + pad * 2 + woodDepth

        val pieces = ArrayList<SlicedPieceBitmap>(rows * cols)
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                val edges = edgeGrid[r][c]
                val pieceBmp = createBitmap(bitmapW, bitmapH, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(pieceBmp)

                val topPath = buildAndroidPiecePath(
                    originX = pad.toFloat(),
                    originY = pad.toFloat(),
                    cellSize = cellSizePx.toFloat(),
                    edges = edges,
                )

                // 1) Draw faux 3D thick birchwood side rim underneath
                canvas.save()
                canvas.translate(0f, woodDepth.toFloat())
                val sidePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    shader = LinearGradient(
                        0f,
                        pad.toFloat(),
                        bitmapW.toFloat(),
                        (pad + cellSizePx).toFloat(),
                        android.graphics.Color.parseColor("#B58F64"),
                        android.graphics.Color.parseColor("#8C6742"),
                        Shader.TileMode.CLAMP,
                    )
                }
                canvas.drawPath(topPath, sidePaint)
                // Darken underside slightly more for tactile depth
                val lipStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = (cellSizePx * 0.018f).coerceAtLeast(2f)
                    color = android.graphics.Color.parseColor("#6B4A31")
                    alpha = 110
                }
                canvas.drawPath(topPath, lipStroke)
                canvas.restore()

                // 2) Draw painted animal artwork clipped to the jigsaw silhouette
                canvas.save()
                canvas.clipPath(topPath)
                val drawLeft = pad - c * cellSizePx
                val drawTop = pad - r * cellSizePx
                val artPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
                canvas.drawBitmap(boardBitmap, drawLeft.toFloat(), drawTop.toFloat(), artPaint)

                // Subtle top-left bevel sheen to make painted wood pop
                val sheenPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = (cellSizePx * 0.045f).coerceAtLeast(5f)
                    color = android.graphics.Color.WHITE
                    alpha = 78
                }
                canvas.save()
                canvas.translate(2f, 2f)
                canvas.drawPath(topPath, sheenPaint)
                canvas.restore()

                // Warm wood edge inner shade
                val innerShade = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = (cellSizePx * 0.03f).coerceAtLeast(3f)
                    color = android.graphics.Color.parseColor("#6B4A31")
                    alpha = 52
                }
                canvas.save()
                canvas.translate(-2f, -2f)
                canvas.drawPath(topPath, innerShade)
                canvas.restore()

                canvas.restore()

                // 3) Crisp warm walnut contour outline around the painted wood piece
                val outlinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = (cellSizePx * 0.016f).coerceAtLeast(2f)
                    color = android.graphics.Color.parseColor("#5C3D28")
                    alpha = 155
                }
                canvas.drawPath(topPath, outlinePaint)

                val socketComposePath = buildComposePiecePath(
                    originX = 0f,
                    originY = 0f,
                    cellSize = 1f,
                    edges = edges,
                )

                pieces.add(
                    SlicedPieceBitmap(
                        row = r,
                        col = c,
                        edges = edges,
                        pieceBitmap = pieceBmp.asImageBitmap(),
                        socketPath = socketComposePath,
                    ),
                )
            }
        }

        PreparedPuzzleSet(
            animalId = animalId,
            difficulty = difficulty,
            cellSizePx = cellSizePx.toFloat(),
            padPx = pad.toFloat(),
            woodDepthPx = woodDepth.toFloat(),
            fullImage = boardBitmap.asImageBitmap(),
            pieces = pieces,
        )
    }

    private fun centerCropBitmap(source: Bitmap, targetW: Int, targetH: Int): Bitmap {
        val srcRatio = source.width.toFloat() / source.height.toFloat()
        val dstRatio = targetW.toFloat() / targetH.toFloat()
        val srcRect = if (srcRatio > dstRatio) {
            val cropW = (source.height * dstRatio).toInt()
            val left = (source.width - cropW) / 2
            Rect(left, 0, left + cropW, source.height)
        } else {
            val cropH = (source.width / dstRatio).toInt()
            val top = (source.height - cropH) / 2
            Rect(0, top, source.width, top + cropH)
        }
        val out = createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(out)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
        canvas.drawBitmap(source, srcRect, RectF(0f, 0f, targetW.toFloat(), targetH.toFloat()), paint)
        return out
    }
}
