package com.example.coloredballsk

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.view.MotionEvent
import android.view.View
import kotlin.random.Random

class GameView(context: Context, private val onGameFinished: () -> Unit) : View(context) {
    private data class Circle(var x: Float, var y: Float, val color: Int) {
        fun contains(touchX: Float, touchY: Float, radius: Float): Boolean {
            val dx = touchX - x
            val dy = touchY - y
            return dx * dx + dy * dy <= radius * radius
        }
    }

    private data class Drag(val circle: Circle, val pointerId: Int, val offsetX: Float, val offsetY: Float)

    private val colors = listOf(
        0xFFFF8578.toInt(), 0xFFF9C96B.toInt(), 0xFF9FE292.toInt(),
        0xFF72E1D2.toInt(), 0xFF82B7FF.toInt(), 0xFFD8A3FC.toInt()
    )
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val board = RectF()
    private val pocket = RectF()
    private val circles = mutableListOf<Circle>()
    private val columns get() = if (board.width() >= board.height()) 3 else 2
    private val cellWidth get() = board.width() / columns
    private val cellHeight get() = board.height() / (colors.size / columns)
    private var radius = 0f
    private var drag: Drag? = null
    private var initialized = false
    private val density = resources.displayMetrics.density
    private val scaledDensity = resources.displayMetrics.scaledDensity
    private val title = context.getString(R.string.app_name)
    private val finished = context.getString(R.string.game_finished)
    private val pocketLabel = context.getString(R.string.pocket)

    init {
        accessibilityLiveRegion = ACCESSIBILITY_LIVE_REGION_POLITE
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        val left = paddingLeft.toFloat()
        val top = paddingTop.toFloat()
        val right = (w - paddingRight).toFloat()
        val bottom = (h - paddingBottom).toFloat()
        val margin = 20 * density
        val pocketWidth = minOf(148 * density, (right - left) * 0.6f)
        val centerX = (left + right) / 2
        pocket.set(
            centerX - pocketWidth / 2, bottom - 86 * density,
            centerX + pocketWidth / 2, bottom - 20 * density
        )

        val previousBoard = RectF(board)
        board.set(left + margin, top + 76 * density, right - margin, pocket.top - 20 * density)
        if (board.width() <= 0f || board.height() <= 0f) {
            board.set(previousBoard)
            return
        }

        radius = minOf(26 * density, cellWidth * 0.27f, cellHeight * 0.27f)
        drag = null

        if (initialized) {
            circles.forEach { circle ->
                val x = (circle.x - previousBoard.left) / previousBoard.width()
                val y = (circle.y - previousBoard.top) / previousBoard.height()
                circle.x = (board.left + x * board.width()).coerceIn(board.left + radius, board.right - radius)
                circle.y = (board.top + y * board.height()).coerceIn(board.top + radius, board.bottom - radius)
            }
        } else {
            startRound()
        }
    }

    fun startRound() {
        circles.clear()
        drag = null
        colors.shuffled().forEachIndexed { index, color ->
            val x = board.left + (index % columns + 0.5f + Random.nextFloat() * 0.36f - 0.18f) * cellWidth
            val y = board.top + (index / columns + 0.5f + Random.nextFloat() * 0.36f - 0.18f) * cellHeight
            circles.add(Circle(x, y, color))
        }
        circles.shuffle()
        initialized = true
        updateDescription()
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(0xFF111827.toInt())
        if (!initialized) return

        val left = paddingLeft + 20 * density
        val baseline = paddingTop + 40 * density
        drawText(canvas, title, left, baseline, 24f, 0xFFF5F7FB.toInt())
        drawText(canvas, progress(), width - paddingRight - 20 * density, baseline,
            15f, 0xFFA9B8CD.toInt(), Paint.Align.RIGHT)

        paint.color = 0xFF1A2537.toInt()
        canvas.drawRoundRect(board, 18 * density, 18 * density, paint)

        val target = circles.firstOrNull()
        if (target == null) {
            drawText(canvas, finished, board.centerX(), board.centerY() + 8 * density,
                22f, 0xFFF5F7FB.toInt(), Paint.Align.CENTER)
            return
        }

        paint.color = target.color
        canvas.drawRect(pocket, paint)
        drawText(canvas, pocketLabel, pocket.centerX(), pocket.centerY() + 5 * density,
            15f, 0xFF111827.toInt(), Paint.Align.CENTER)

        val currentDrag = drag
        for (circle in circles) {
            if (circle !== currentDrag?.circle) drawCircle(canvas, circle, circle.x, circle.y)
        }
        if (currentDrag != null) {
            drawCircle(canvas, currentDrag.circle, dragX, dragY)
        }
    }

    private var dragX = 0f
    private var dragY = 0f

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                val circle = circles.lastOrNull { it.contains(event.x, event.y, radius) } ?: return false
                drag = Drag(circle, event.getPointerId(0), circle.x - event.x, circle.y - event.y)
                dragX = circle.x
                dragY = circle.y
            }

            MotionEvent.ACTION_MOVE -> {
                val current = drag ?: return false
                val index = event.findPointerIndex(current.pointerId)
                if (index >= 0) {
                    dragX = event.getX(index) + current.offsetX
                    dragY = event.getY(index) + current.offsetY
                }
            }

            MotionEvent.ACTION_UP, MotionEvent.ACTION_POINTER_UP -> {
                val current = drag ?: return true
                val index = event.actionIndex
                if (event.getPointerId(index) == current.pointerId) {
                    val x = event.getX(index) + current.offsetX
                    val y = event.getY(index) + current.offsetY
                    if (current.circle === circles.first() && fitsInPocket(x, y)) {
                        circles.removeAt(0)
                        updateDescription()
                        if (circles.isEmpty()) onGameFinished()
                    }
                    drag = null
                    performClick()
                }
            }

            MotionEvent.ACTION_CANCEL -> drag = null
        }
        invalidate()
        return true
    }

    override fun performClick(): Boolean {
        super.performClick()
        return true
    }

    private fun fitsInPocket(x: Float, y: Float) =
        x - radius >= pocket.left && x + radius <= pocket.right &&
            y - radius >= pocket.top && y + radius <= pocket.bottom

    private fun progress() = context.getString(R.string.progress, colors.size - circles.size, colors.size)

    private fun updateDescription() {
        contentDescription = if (circles.isEmpty()) finished else progress()
    }

    private fun drawCircle(canvas: Canvas, circle: Circle, x: Float, y: Float) {
        paint.color = circle.color
        canvas.drawCircle(x, y, radius, paint)
    }

    private fun drawText(
        canvas: Canvas, text: String, x: Float, y: Float, size: Float, color: Int,
        alignment: Paint.Align = Paint.Align.LEFT
    ) {
        paint.color = color
        paint.textSize = size * scaledDensity
        paint.textAlign = alignment
        canvas.drawText(text, x, y, paint)
    }
}
