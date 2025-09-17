package com.example.weatherbasic.ui.widgets.windcompass

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View
import androidx.core.animation.doOnEnd
import kotlin.math.*

class WindCompassView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    // Public properties
    var direction: Float = 0f
        private set
    var speedKmh: Double = 0.0
        private set

    // Paints (we will set sizes in onSizeChanged)
    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = Color.argb(160, 255, 255, 255)
    }

    private val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = Color.argb(140, 255, 255, 255)
    }

    private val cardinalPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }


    private val needlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL_AND_STROKE
        color = Color.WHITE
    }

    private val secondaryTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(190, 230, 230, 230)
        textAlign = Paint.Align.CENTER
    }

    // Geometry
    private var cx = 0f
    private var cy = 0f
    private var radius = 0f

    // scale-based dimensions (computed in onSizeChanged)
    private var ringStroke = 0f
    private var tickStroke = 0f
    private var cardinalTextSize = 0f
    private var centerTextSize = 0f
    private var secondaryTextSize = 0f
    private var smallTickLen = 0f
    private var mediumTickLen = 0f
    private var majorTickLen = 0f
    private var needleHeadSize = 0f
    private var centerCircleRadius = 0f

    // animation
    private var directionAnimator: ValueAnimator? = null

    // Direction labels (Vietnamese)
    private val cardinalLabels = mapOf(
        0 to "B",   // Bắc
        90 to "D",  // Đông
        180 to "N", // Nam
        270 to "T"  // Tây
    )

    // Helpers
    private val density = resources.displayMetrics.density
    private val scaledDensity = resources.displayMetrics.scaledDensity
    private fun dp(v: Float) = v * density
    private fun sp(v: Float) = v * scaledDensity
    private fun defaultMinSizePx(): Int = (100 * density).toInt() // default min 100dp

    // Ensure view is at least 100dp square by default
    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val minSize = defaultMinSizePx()
        val w = resolveSize(minSize, widthMeasureSpec)
        val h = resolveSize(minSize, heightMeasureSpec)
        val size = min(w, h) // keep square
        setMeasuredDimension(size, size)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        cx = w * 0.5f
        cy = h * 0.5f
        radius = min(cx, cy) * 0.95f

        // scale strokes and text relative to radius
        ringStroke = radius * 0.035f         // e.g. 0.035 * radius
        tickStroke = radius * 0.0125f
        cardinalTextSize = radius * 0.16f   // WAIT: remove stray space - fix below
    }


    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        // Defensive: ensure sizes are computed (in case onSizeChanged hasn't run)
        if (radius <= 0f) return

        // Update paint attributes (in case changed)
        ringPaint.strokeWidth = ringStroke
        tickPaint.strokeWidth = tickStroke
        cardinalPaint.textSize = cardinalTextSize
//        centerTextPaint.textSize = centerTextSize
//        centerTextPaint.color = Color.WHITE
        needlePaint.strokeWidth = max(1f, tickStroke)
        secondaryTextPaint.textSize = secondaryTextSize

        // 1) Draw outer ring
        canvas.drawCircle(cx, cy, radius, ringPaint)

        // 2) Draw ticks (every 10 degrees)
        val totalTicks = 360 / 10
        for (i in 0 until totalTicks) {
            val deg = i * 10f
            val rad = Math.toRadians(deg.toDouble())
            val s = sin(rad).toFloat()
            val c = cos(rad).toFloat()
            val outerX = cx + radius * s
            val outerY = cy - radius * c

            val tickLen = when {
                deg % 90f == 0f -> majorTickLen
                deg % 30f == 0f -> mediumTickLen
                else -> smallTickLen
            }
            val innerX = cx + (radius - tickLen) * s
            val innerY = cy - (radius - tickLen) * c
            canvas.drawLine(innerX, innerY, outerX, outerY, tickPaint)
        }

        // 3) Draw cardinal labels
        val labelRadius = radius - majorTickLen - (cardinalTextSize * 0.6f)
        cardinalLabels.forEach { (deg, label) ->
            val rad = Math.toRadians(deg.toDouble())
            val x = cx + labelRadius * sin(rad).toFloat()
            val y = cy - labelRadius * cos(rad).toFloat() + (cardinalPaint.textSize / 3f)
            canvas.drawText(label, x, y, cardinalPaint)
        }

        // 4) Center text
        //canvas.drawText("TB", cx, cy - centerTextSize * 0.15f, centerTextPaint)

        // 5) Speed text under center
        canvas.drawText("${speedKmh.toInt()} km/h", cx, cy + centerTextSize * 0.9f, secondaryTextPaint)

        // 6) Needle
        drawNeedle(canvas, direction)
    }

    private fun drawNeedle(canvas: Canvas, deg: Float) {
        val needleLength = radius - centerCircleRadius - (needleHeadSize * 1.2f)
        val rad = Math.toRadians(deg.toDouble())
        val endX = cx + needleLength * sin(rad).toFloat()
        val endY = cy - needleLength * cos(rad).toFloat()

        // Shaft
        canvas.drawLine(cx, cy, endX, endY, needlePaint)

        // Arrow head triangle
        val head = needleHeadSize
        val perp = rad + Math.PI / 2.0
        val bx1 = endX + head * cos(perp).toFloat()
        val by1 = endY + head * sin(perp).toFloat()
        val bx2 = endX - head * cos(perp).toFloat()
        val by2 = endY - head * sin(perp).toFloat()

        val path = Path().apply {
            moveTo(endX, endY)
            lineTo(bx1, by1)
            lineTo(bx2, by2)
            close()
        }
        canvas.drawPath(path, needlePaint)

        // center circle
        canvas.drawCircle(cx, cy, centerCircleRadius, needlePaint)
    }


    fun setDirection(degrees: Float, animate: Boolean = true, durationMs: Long = 450) {
        val normalized = ((degrees % 360) + 360) % 360
        if (!animate) {
            this.direction = normalized
            invalidate()
            return
        }

        directionAnimator?.cancel()

        val start = direction
        var end = normalized
        val delta = (end - start + 540) % 360 - 180
        val target = start + delta

        directionAnimator = ValueAnimator.ofFloat(start, target).apply {
            duration = durationMs
            addUpdateListener {
                direction = it.animatedValue as Float
                invalidate()
            }
            doOnEnd {
                direction = ((direction % 360) + 360) % 360
                invalidate()
            }
            start()
        }
    }

    fun setSpeed(kmh: Double) {
        speedKmh = kmh
        invalidate()
    }

    // After code is loaded, compute scaled sizes
    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        computeScaledSizesIfNeeded()
    }

    private fun computeScaledSizesIfNeeded() {
        // Compute sizes safely if radius already known
        if (radius <= 0f) return

        // ring stroke depends on radius
        ringStroke = max(1f, radius * 0.04f)
        tickStroke = max(0.8f, radius * 0.012f)

        // text sizes relative to radius
        cardinalTextSize = radius * 0.18f
        centerTextSize = radius * 0.26f
        secondaryTextSize = radius * 0.12f

        // tick lengths
        majorTickLen = radius * 0.12f
        mediumTickLen = radius * 0.08f
        smallTickLen = radius * 0.04f

        // needle sizes
        needleHeadSize = radius * 0.07f
        centerCircleRadius = radius * 0.09f

        // apply to paints
        ringPaint.strokeWidth = ringStroke
        tickPaint.strokeWidth = tickStroke
        cardinalPaint.textSize = cardinalTextSize
        //centerTextPaint.textSize = centerTextSize
        secondaryTextPaint.textSize = secondaryTextSize
        needlePaint.strokeWidth = max(1f, tickStroke)
    }

    // Ensure compute after layout pass
    override fun onLayout(changed: Boolean, left: Int, top: Int, right: Int, bottom: Int) {
        super.onLayout(changed, left, top, right, bottom)
        computeScaledSizesIfNeeded()
    }
}