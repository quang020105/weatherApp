package com.example.weatherbasic.ui.widgets.tempstrip

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import androidx.core.graphics.ColorUtils

class TempStripView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    // Public API
    var minTemp: Float = -10f
        set(value) { field = value; rebuildShader(); invalidate() }
    var maxTemp: Float = 50f
        set(value) { field = value; rebuildShader(); invalidate() }

    // current temp fraction (0..1), set via setTemperature()
    private var displayFraction: Float = 0f
    var showIndicator: Boolean = false

    // animation
    private var animator: ValueAnimator? = null

    // Default stops: you can override with setColorStops(...)
    private var _colorStops: List<Pair<Float, Int>> = listOf(
        -50f to Color.parseColor("#0D47A1"), // very cold - deep indigo/blue
        -40f to Color.parseColor("#1976D2"), // cold - blue
        -30f to Color.parseColor("#00B0FF"), // chilly - cyan
        -20f to Color.parseColor("#00E5FF"), // cool - light cyan
        -10f to Color.parseColor("#00C853"), // cool -> green
        0f  to Color.parseColor("#66BB6A"), // neutral green
        10f  to Color.parseColor("#FFEB3B"), // mild - yellow
        20f  to Color.parseColor("#FFC107"), // warm - amber
        30f  to Color.parseColor("#FF8C00"), // hot - orange
        40f  to Color.parseColor("#FF5722"), // very hot - deep orange
        50f  to Color.parseColor("#D32F2F")  // extreme hot - red
    )
    fun setColorStops(stops: List<Pair<Float, Int>>) {
        require(stops.size >= 2) { "Need at least two stops" }
        _colorStops = stops.sortedBy { it.first }
        rebuildShader()
        invalidate()
    }

    // paints & shader
    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(0.8f)
        color = Color.TRANSPARENT
    }
    private val indicatorPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private var shader: LinearGradient? = null

    // helpers
    private fun dp(v: Float) = v * resources.displayMetrics.density

    // build shader from _colorStops and min/max -> produce colors[] and positions[]
    private fun rebuildShader() {
        // will recreate shader in onSizeChanged (need width), but keep colors/positions arrays
        // clamp stops to min/max (but keep relative order)
        // no immediate shader creation here since width may be zero — onSizeChanged will call shader builder.
        colorStopsArray = prepareColorStopsArray(_colorStops, minTemp, maxTemp)
    }

    private var colorStopsArray: Pair<IntArray, FloatArray>? = null

    // prepare arrays: convert stops (temp,color) -> (colors[], positions[] in 0..1)
    private fun prepareColorStopsArray(
        stops: List<Pair<Float, Int>>,
        min: Float, max: Float
    ): Pair<IntArray, FloatArray> {
        val clamped = stops.map { (t, c) ->
            val pos = if (max == min) 0f else ((t - min) / (max - min)).coerceIn(0f, 1f)
            pos to c
        }
        val colors = IntArray(clamped.size)
        val positions = FloatArray(clamped.size)
        for (i in clamped.indices) {
            positions[i] = clamped[i].first
            colors[i] = clamped[i].second
        }
        return colors to positions
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        // ensure shader uses current size and color stops
        val cp = colorStopsArray ?: prepareColorStopsArray(_colorStops, minTemp, maxTemp).also {
            colorStopsArray = it
        }
        shader = LinearGradient(
            0f, 0f, w.toFloat(), 0f,
            cp.first, cp.second, Shader.TileMode.CLAMP
        )
        bgPaint.shader = shader
    }

    @SuppressLint("DrawAllocation")
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val left = paddingLeft.toFloat()
        val top = paddingTop.toFloat()
        val right = (width - paddingRight).toFloat()
        val bottom = (height - paddingBottom).toFloat()
        val rect = RectF(left, top, right, bottom)
        val radius = (rect.height() / 2f)

        // draw the gradient strip
        canvas.drawRoundRect(rect, radius, radius, bgPaint)
        // optional border (transparent by default)
        canvas.drawRoundRect(rect, radius, radius, borderPaint)

        if (showIndicator) {
            val frac = displayFraction.coerceIn(0f, 1f)
            val cx = left + frac * (right - left)
            val cy = rect.centerY()
            val r = dp(5f)
            indicatorPaint.color = colorAtFraction(frac)
            canvas.drawCircle(cx, cy, r, indicatorPaint)
            // white outline
            val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = dp(1f)
                color = Color.WHITE
            }
            canvas.drawCircle(cx, cy, r, stroke)
        }
    }

    /** Public setter for temperature. animate true = smooth transition */
    fun setTemperature(temp: Float, animate: Boolean = false, duration: Long = 300L) {
        val target = tempToFraction(temp)
        animator?.cancel()
        if (!animate) {
            displayFraction = target
            invalidate()
            return
        }
        animator = ValueAnimator.ofFloat(displayFraction, target).apply {
            this.duration = duration
            addUpdateListener {
                displayFraction = it.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    private fun tempToFraction(t: Float): Float {
        if (maxTemp == minTemp) return 0f
        return ((t - minTemp) / (maxTemp - minTemp)).coerceIn(0f, 1f)
    }

    // get color at fraction by finding nearest stops and blending
    private fun colorAtFraction(fraction: Float): Int {
        val f = fraction.coerceIn(0f, 1f)
        val stops = _colorStops
        if (stops.isEmpty()) return Color.WHITE
        // map stops to positions (clamped)
        val mapped = stops.map { (t, c) ->
            val pos = if (maxTemp == minTemp) 0f else ((t - minTemp) / (maxTemp - minTemp)).coerceIn(0f, 1f)
            pos to c
        }
        // if <= first or >= last
        if (f <= mapped.first().first) return mapped.first().second
        if (f >= mapped.last().first) return mapped.last().second
        // find segment
        for (i in 0 until mapped.size - 1) {
            val (p0, c0) = mapped[i]
            val (p1, c1) = mapped[i + 1]
            if (f >= p0 && f <= p1) {
                val local = if (p1 == p0) 0f else (f - p0) / (p1 - p0)
                return ColorUtils.blendARGB(c0, c1, local)
            }
        }
        return mapped.last().second
    }

    override fun onDetachedFromWindow() {
        animator?.cancel()
        super.onDetachedFromWindow()
    }
}