package PolarBear.Panel.Mobile.Workplace

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat

/**
 * 轻量面积折线图，用于还原 web 前端的 ServerDetailChart（面积填充 + 网格 + Y 轴）。
 */
class AreaChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    data class Series(val color: Int, val values: List<Float>)

    private val density = resources.displayMetrics.density

    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1f * density
        color = ContextCompat.getColor(context, R.color.border)
    }
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = 10f * density
        color = ContextCompat.getColor(context, R.color.muted_fg)
    }
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f * density
        strokeJoin = Paint.Join.ROUND
        strokeCap = Paint.Cap.ROUND
    }

    var series: List<Series> = emptyList()
        set(value) {
            field = value
            invalidate()
        }

    var yMin: Float = 0f
    var yMax: Float = 100f
    var autoDomain: Boolean = false

    var labelFormatter: (Float) -> String = { v -> if (v == v.toLong().toFloat()) v.toLong().toString() else "%.1f".format(v) }

    private fun dp(v: Float): Float = v * density

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        val topPad = dp(6f)
        val bottomPad = dp(4f)
        val rightPad = dp(6f)

        val (min, max) = computeDomain()
        val range = if (max - min <= 0f) 1f else (max - min)

        val gridCount = 3
        val labels = (0..gridCount).map { i ->
            val t = i.toFloat() / gridCount
            min + range * t
        }
        val leftPad = labels.maxOfOrNull { labelPaint.measureText(labelFormatter(it)) }?.plus(dp(8f)) ?: dp(36f)

        val chartW = w - leftPad - rightPad
        val chartH = h - topPad - bottomPad
        if (chartW <= 0f || chartH <= 0f) return

        // 网格 + Y 轴标签
        for (i in 0..gridCount) {
            val t = i.toFloat() / gridCount
            val y = topPad + chartH * (1f - t)
            canvas.drawLine(leftPad, y, w - rightPad, y, gridPaint)
            val label = labelFormatter(labels[i])
            val textY = y - labelPaint.ascent() / 2f
            canvas.drawText(label, 0f, textY, labelPaint)
        }

        // 面积
        for (s in series) {
            val values = s.values
            if (values.size < 2) continue
            val dx = chartW / (values.size - 1).toFloat()
            val line = Path()
            for (i in values.indices) {
                val x = leftPad + i * dx
                val clamped = values[i].coerceIn(min, max)
                val y = topPad + chartH * (1f - (clamped - min) / range)
                if (i == 0) line.moveTo(x, y) else line.lineTo(x, y)
            }
            val fill = Path(line)
            val baseY = topPad + chartH
            fill.lineTo(leftPad + chartW, baseY)
            fill.lineTo(leftPad, baseY)
            fill.close()
            fillPaint.color = (s.color and 0x00FFFFFF) or (0x26 shl 24) // 15% alpha
            canvas.drawPath(fill, fillPaint)
            linePaint.color = s.color
            canvas.drawPath(line, linePaint)
        }
    }

    private fun computeDomain(): Pair<Float, Float> {
        if (!autoDomain) return yMin to yMax
        var lo = Float.MAX_VALUE
        var hi = -Float.MAX_VALUE
        for (s in series) for (v in s.values) {
            if (v < lo) lo = v
            if (v > hi) hi = v
        }
        if (lo == Float.MAX_VALUE || hi == -Float.MAX_VALUE) return 0f to 1f
        return lo to hi
    }
}
