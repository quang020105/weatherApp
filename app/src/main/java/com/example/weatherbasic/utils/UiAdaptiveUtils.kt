package com.example.weatherbasic.utils


import android.animation.ArgbEvaluator
import android.animation.ValueAnimator
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.annotation.DrawableRes
import androidx.core.graphics.ColorUtils
import androidx.core.widget.ImageViewCompat
import androidx.palette.graphics.Palette
import com.google.android.material.card.MaterialCardView
import kotlin.math.roundToInt

object UiAdaptiveUtils {

    // ---------- Contrast helpers ----------
    private fun contrastRatio(fg: Int, bg: Int): Double {
        val l1 = ColorUtils.calculateLuminance(fg)
        val l2 = ColorUtils.calculateLuminance(bg)
        val lighter = maxOf(l1, l2)
        val darker = minOf(l1, l2)
        return (lighter + 0.05) / (darker + 0.05)
    }

    private fun pickBlackOrWhiteForBg(bgColor: Int): Int {
        val white = Color.WHITE
        val black = Color.BLACK
        val whiteContrast = contrastRatio(white, bgColor)
        val blackContrast = contrastRatio(black, bgColor)
        return if (whiteContrast >= blackContrast) white else black
    }

    private fun meetsContrast(fg: Int, bg: Int, threshold: Double = 4.5): Boolean {
        return contrastRatio(fg, bg) >= threshold
    }

    // ---------- Bitmap load (scaled) to avoid OOM ----------
    private fun decodeSampledBitmapFromResource(
        res: Resources,
        resId: Int,
        reqWidth: Int = 200,
        reqHeight: Int = 200
    ): Bitmap {
        val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeResource(res, resId, options)
        options.inSampleSize = calculateInSampleSize(options, reqWidth, reqHeight)
        options.inJustDecodeBounds = false
        return BitmapFactory.decodeResource(res, resId, options)
    }

    private fun calculateInSampleSize(
        options: BitmapFactory.Options,
        reqWidth: Int,
        reqHeight: Int
    ): Int {
        val (height: Int, width: Int) = options.outHeight to options.outWidth
        var inSampleSize = 1
        if (height > reqHeight || width > reqWidth) {
            val halfHeight: Int = height / 2
            val halfWidth: Int = width / 2
            while ((halfHeight / inSampleSize) >= reqHeight && (halfWidth / inSampleSize) >= reqWidth) {
                inSampleSize *= 2
            }
        }
        return inSampleSize
    }

    // ---------- scrim overlay helper ----------
    private fun buildScrimDrawable(topColor: Int, bottomColor: Int): GradientDrawable {
        val gd = GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            intArrayOf(topColor, bottomColor)
        )
        gd.cornerRadius = 0f
        return gd
    }

    // ---------- animate color (text/icon) ----------
    private fun animateColorChange(
        viewSetter: (Int) -> Unit,
        from: Int,
        to: Int,
        duration: Long = 360L
    ) {
        val animator = ValueAnimator.ofObject(ArgbEvaluator(), from, to)
        animator.duration = duration
        animator.addUpdateListener { a -> viewSetter(a.animatedValue as Int) }
        animator.start()
    }

    // ---------- Public: adapt UI by background resource ----------
    /**
     * Adapt UI elements based on background drawable resource.
     * - bgRes: drawable resource id for current background
     * - imageView: the ImageView that holds bg (if you want to update instantly)
     * - tintView: overlay view (bgTint in your layout)
     * - textViews: list of TextView to set color
     * - icons: list of ImageView to tint
     * - cards: list of MaterialCardView to set card background color (surface)
     *
     * This function uses Palette async to compute dominant color and then:
     *  - picks white/black foreground
     *  - if contrast insufficient, applies a scrim (increasing alpha) until contrast pass (or cap)
     *  - animates color changes for smoothness
     */
    fun adaptUiColorsForBackground(
        res: Resources,
        @DrawableRes bgRes: Int,
        bgImageView: ImageView?,
        tintView: View,
        textViews: List<TextView> = emptyList(),
        icons: List<ImageView> = emptyList(),
        cards: List<MaterialCardView> = emptyList(),
        preferredThreshold: Double = 4.5
    ) {
        // optional: set image directly to ImageView immediately
        bgImageView?.setImageResource(bgRes)

        // load small sampled bitmap for Palette
        val bitmap = try {
            decodeSampledBitmapFromResource(res, bgRes, reqWidth = 200, reqHeight = 200)
        } catch (e: Exception) {
            null
        }

        if (bitmap == null) {
            // fallback: if can't create bitmap, just apply default colors (white text)
            val defaultFg = Color.WHITE
            textViews.forEach {
                animateColorChange(
                    { c -> it.setTextColor(c) },
                    it.currentTextColor,
                    defaultFg
                )
            }
            icons.forEach {
                ImageViewCompat.setImageTintList(
                    it,
                    android.content.res.ColorStateList.valueOf(defaultFg)
                )
            }
            cards.forEach {
                it.setCardBackgroundColor(
                    ColorUtils.setAlphaComponent(
                        Color.WHITE,
                        230
                    )
                )
            }
            tintView.background = null
            return
        }

        Palette.from(bitmap).generate { palette ->
            val dominant = palette?.dominantSwatch?.rgb ?: palette?.vibrantSwatch?.rgb
            ?: palette?.mutedSwatch?.rgb ?: Color.DKGRAY

            // initial pick for foreground
            var fg = pickBlackOrWhiteForBg(dominant)

            // If contrast not enough, attempt scrim overlay (darken or lighten)
            if (!meetsContrast(fg, dominant, preferredThreshold)) {
                // choose scrim color: black scrim if bg too bright; else white scrim
                val bgLum = ColorUtils.calculateLuminance(dominant)
                val scrimBase = if (bgLum > 0.5) Color.BLACK else Color.WHITE

                // try incremental alphas to reach contrast
                var alphaPerc = 0.28f
                var pass = false
                var usedScrimTop = 0
                var usedScrimBottom = 0
                while (alphaPerc <= 0.72f && !pass) {
                    val a = (alphaPerc * 255).roundToInt().coerceIn(0, 255)
                    val top = (scrimBase and 0x00FFFFFF) or (a shl 24)
                    // bottom same for simplicity (could use gradient overlay)
                    val bottom = top
                    // combine approximated blended bg color -> here we'll approximate by blending scrim over dominant
                    val blended = ColorUtils.blendARGB(dominant, scrimBase, alphaPerc)
                    fg = pickBlackOrWhiteForBg(blended)
                    if (meetsContrast(fg, blended, preferredThreshold)) {
                        pass = true
                        usedScrimTop = top
                        usedScrimBottom = bottom
                        break
                    }
                    alphaPerc += 0.08f
                }

                if (pass) {
                    // apply scrim drawable
                    val gd = buildScrimDrawable(usedScrimTop, usedScrimBottom)
                    tintView.background = gd
                } else {
                    // fail safe: apply dark scrim with moderate alpha
                    val a = (0.44f * 255).roundToInt()
                    val fallback = (Color.BLACK and 0x00FFFFFF) or (a shl 24)
                    tintView.background = buildScrimDrawable(fallback, fallback)
                    fg = Color.WHITE
                }
            } else {
                // sufficient contrast without scrim -> remove overlay
                tintView.background = null
            }

            // Apply foreground color (animate)
            textViews.forEach { tv ->
                val from = tv.currentTextColor
                val to = fg
                animateColorChange({ c -> tv.setTextColor(c) }, from, to)
            }
            icons.forEach { iv ->
                // animate tint by directly setting after animation to avoid heavy code; simple immediate set is OK
                ImageViewCompat.setImageTintList(iv, android.content.res.ColorStateList.valueOf(fg))
            }

            // Cards: make card slightly translucent so background shows through but card still stands out.
// We choose a small alpha (mờ nhẹ). Adjust values to taste.
            val bgLum = ColorUtils.calculateLuminance(dominant)

// alphaPerc: fraction of opacity for white card (0.0..1.0). Tune here:
// - dark background -> more opaque (so text still readable) e.g. 0.20..0.30
// - light background -> less opaque e.g. 0.08..0.16
            val alphaPerc = if (bgLum < 0.40) 0.22f else 0.12f
            val alphaInt = (alphaPerc * 255).roundToInt().coerceIn(0, 255)

// Use white translucent card. If you prefer dark translucent card on very bright images, you can invert.
            val baseCardColor = Color.WHITE
            val cardColor = ColorUtils.setAlphaComponent(baseCardColor, alphaInt)

// Apply a very subtle stroke and small elevation to separate from background
            cards.forEach { card ->
                card.setCardBackgroundColor(cardColor)
                // subtle border: use slightly transparent black or white depending on bgLum
                val strokeAlpha = (if (bgLum < 0.4) 0.06f else 0.06f) // ~6% stroke
                val strokeColor =
                    ColorUtils.setAlphaComponent(Color.BLACK, (strokeAlpha * 255).roundToInt())
                try {
                    // MaterialCardView API
                    card.strokeColor = strokeColor
                    card.strokeWidth =
                        (1 * Resources.getSystem().displayMetrics.density).toInt() // 1dp
                } catch (ex: Exception) {
                    // fallback if older API: ignore
                }
                // slight elevation to create shadow (adjust to taste)
            }

            // recycle bitmap if desired
            if (!bitmap.isRecycled) bitmap.recycle()
        }
    }
}
