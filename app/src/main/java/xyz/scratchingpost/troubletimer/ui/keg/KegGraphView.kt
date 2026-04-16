package xyz.scratchingpost.troubletimer.ui.keg

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View

class KegGraphView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var despawnTimes: List<Long> = emptyList()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.RED
        strokeWidth = 2f
    }
    private val safePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.GREEN
        alpha = 50
    }

    fun setDespawns(times: List<Long>) {
        despawnTimes = times
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val now = System.currentTimeMillis()
        val windowStart = now
        val windowEnd = now + 5 * 60 * 1000 // Show next 5 minutes

        val width = width.toFloat()
        val height = height.toFloat()

        // Draw time markers
        paint.color = Color.GRAY
        paint.textSize = 24f
        for (i in 0..5) {
            val x = (i * 60 * 1000f) / (windowEnd - windowStart) * width
            canvas.drawLine(x, 0f, x, height, paint)
            canvas.drawText("${i}m", x + 5, height - 5, paint)
        }

        // Draw despawn lines
        despawnTimes.forEach { time ->
            if (time in windowStart..windowEnd) {
                val x = (time - windowStart).toFloat() / (windowEnd - windowStart) * width
                canvas.drawLine(x, 0f, x, height, linePaint)
            }
        }
        
        // Logic to identify 45s blocks with < 5 despawns could be added here
        // as highlighted green rectangles.
        highlightSafeZones(canvas, windowStart, windowEnd, width, height)
    }

    private fun highlightSafeZones(canvas: Canvas, start: Long, end: Long, w: Float, h: Float) {
        val duration = end - start
        val step = 1000L // 1 second steps
        var currentTime = start
        
        while (currentTime + 45000 <= end) {
            val count = despawnTimes.count { it in currentTime..(currentTime + 45000) }
            if (count < 5) {
                val x1 = (currentTime - start).toFloat() / duration * w
                val x2 = (currentTime + 45000 - start).toFloat() / duration * w
                canvas.drawRect(x1, 0f, x2, h, safePaint)
            }
            currentTime += step
        }
    }
}