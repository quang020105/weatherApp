package com.example.weatherbasic.utils

import androidx.core.graphics.ColorUtils
import android.animation.ArgbEvaluator
import android.animation.ValueAnimator
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.graphics.drawable.GradientDrawable.Orientation
import android.graphics.drawable.TransitionDrawable
import android.widget.ImageView
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import com.airbnb.lottie.LottieAnimationView
import com.airbnb.lottie.LottieDrawable
import com.example.weatherbasic.R
import java.util.Locale

object WeatherBgUtils {
    fun tempToGradientColors(tempC: Float, min: Float = -20f, max: Float = 50f): Pair<Int, Int> {
        val t = ((tempC - min) / (max - min)).coerceIn(0f, 1f)
        val hueStart = 220f + (10f - 220f) * t   // 220 blue -> 10 red
        val hueEnd = (hueStart + 15f) % 360f
        val sat = 0.55f + 0.35f * t
        val light = 0.36f - 0.16f * t

        val hsl1 = floatArrayOf(hueStart, sat, light)
        val hsl2 = floatArrayOf(hueEnd, sat * 0.9f, (light + 0.06f).coerceIn(0f, 1f))

        val c1 = ColorUtils.HSLToColor(hsl1)
        val c2 = ColorUtils.HSLToColor(hsl2)
        return Pair(c1, c2)
    }

    fun animateGradientBackground(view: View, startColors: IntArray, targetColors: IntArray, durationMs: Long = 600L, onFrame: ((Int,Int)->Unit)? = null) {
        val start1 = startColors.getOrElse(0) { targetColors[0] }
        val start2 = startColors.getOrElse(1) { targetColors[1] }

        val evaluator = ArgbEvaluator()
        val anim = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = durationMs
            addUpdateListener { v ->
                val frac = v.animatedValue as Float
                val c1 = evaluator.evaluate(frac, start1, targetColors[0]) as Int
                val c2 = evaluator.evaluate(frac, start2, targetColors[1]) as Int
                val gd = GradientDrawable(Orientation.TOP_BOTTOM, intArrayOf(c1, c2))
                gd.cornerRadius = 0f
                view.background = gd
                onFrame?.invoke(c1, c2)
            }
        }
        anim.start()
    }

    //chuyển weatherText sang ảnh trong drawable
    @DrawableRes
    fun pickBackGroundForWeather(weatherText: String, isDayTime: Boolean = true): Int {
        val text = weatherText.lowercase(Locale.getDefault())
        return when {
            text.contains("quang") || text.contains("quang mây") -> if(isDayTime) R.drawable.bg_clear_day else R.drawable.bg_clear_night
            text.contains("mưa") -> if(isDayTime) R.drawable.bg_rain_day else R.drawable.bg_rain_night
            text.contains("tuyết") -> R.drawable.bg_snow_day
            text.contains("giông") -> R.drawable.bg_thunder_day
            text.contains("mây") -> if(isDayTime) R.drawable.bg_clouds_day else R.drawable.bg_clouds_night
            text.contains("nắng") -> R.drawable.bg_sunny_day
            else -> R.drawable.bg_cloud
        }
    }

    //helper để set ảnh mới với cross-fade (tạo hiệu ứng chuyển ảnh mượt mà)
    fun ImageView.crossfadeToDrawable(@DrawableRes resId: Int, duration: Int = 480) {
        val context = this.context
        val newDrawable: Drawable? = ContextCompat.getDrawable(context, resId)
        val current = this.drawable ?: ContextCompat.getDrawable(context, android.R.color.transparent)
        val layers = arrayOf(current, newDrawable)
        val td = TransitionDrawable(layers)
        this.setImageDrawable(td)
        //mờ dần ảnh cũ, hiện dần ảnh mới
        td.isCrossFadeEnabled = true
        //bắt đầu thực hiện
        td.startTransition(duration)
    }

    // Helper: phát hoặc tắt Lottie theo res id
    fun playLottie(lottie: LottieAnimationView, @androidx.annotation.RawRes res: Int?) {
        if (res == null) {
            lottie.cancelAnimation()
            lottie.visibility = View.GONE
            lottie.tag = null
        } else {
            // tránh setAnimation lại cùng 1 file gây giật
            if (lottie.tag != res) {
                lottie.setAnimation(res)
                lottie.tag = res
            }
            lottie.repeatCount = LottieDrawable.INFINITE
            lottie.visibility = View.VISIBLE
            lottie.playAnimation()
        }
    }
}