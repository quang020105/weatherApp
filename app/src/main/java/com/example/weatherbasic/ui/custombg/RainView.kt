package com.example.weatherbasic.ui.custombg

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import kotlin.math.max
import kotlin.random.Random

class RainView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : View(context, attrs) {

    private val drops = mutableListOf<Drop>()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        strokeCap = Paint.Cap.ROUND
        strokeWidth = 3f * resources.displayMetrics.density
        color = 0x88FFFFFF.toInt()
    }

    private var lastTimeNanos = System.nanoTime()
    private var running = true
    private var densityFactor = 1f

    init {
        // will spawn on size changed
    }

    private fun spawn(initial: Boolean = false) {
        val target = ((width.coerceAtLeast(400) / 12f) * densityFactor).toInt().coerceIn(20, 600)
        while (drops.size < target) {
            drops.add(
                Drop(
                    x = Random.nextFloat(),
                    y = if (initial) Random.nextFloat() else -Random.nextFloat(),
                    len = 0.02f + Random.nextFloat() * 0.06f,
                    speed = 0.6f + Random.nextFloat() * 1.6f,
                    wind = -0.2f + Random.nextFloat() * 0.4f
                )
            )
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        drops.clear()
        spawn(initial = true)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val now = System.nanoTime()
        val dt = max((now - lastTimeNanos) / 1_000_000_000f, 0.001f)
        lastTimeNanos = now

        val w = width.toFloat()
        val h = height.toFloat()

        for (d in drops) {
            val sx = d.x * w
            val sy = d.y * h
            val ex = sx + d.wind * d.len * w * 0.5f
            val ey = sy + d.len * h
            paint.alpha = ((0.4f + (d.len * 5f)) * 255).toInt().coerceIn(30, 255)
            canvas.drawLine(sx, sy, ex, ey, paint)

            // update
            d.y += d.speed * dt * 0.9f
            d.x += d.wind * dt * 0.4f
            if (d.y > 1.2f) {
                d.y = -0.1f - Random.nextFloat() * 0.6f
                d.x = Random.nextFloat()
                d.len = 0.02f + Random.nextFloat() * 0.06f
                d.speed = 0.6f + Random.nextFloat() * 1.6f
                d.wind = -0.2f + Random.nextFloat() * 0.4f
            }
        }

        if (running) postInvalidateOnAnimation()
    }

    fun setDensityFactor(f: Float) {
        densityFactor = f.coerceIn(0.1f, 1f)
        spawn()
    }

    fun setRunning(r: Boolean) {
        running = r
        if (r) postInvalidateOnAnimation()
    }

    private data class Drop(var x: Float, var y: Float, var len: Float, var speed: Float, var wind: Float)
}