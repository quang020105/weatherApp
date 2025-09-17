package com.example.weatherbasic.ui.widgets.chart.converter

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.DrawableCompat

// gọi này trên main thread, chart.context có sẵn
fun mapResIdsToDrawables(
    context: android.content.Context,
    resIds: List<Int>,
    desiredDpSize: Int = 24 // kích thước mong muốn (dp)
): List<Drawable> {
    val px = dpToPx(context, desiredDpSize).toInt()
    return resIds.mapNotNull { resId ->
        val d = ContextCompat.getDrawable(context, resId)?.mutate() ?: return@mapNotNull null

        // wrap để an toàn với vector drawable, có thể tint nếu cần
        val wrapped = DrawableCompat.wrap(d)

        // convert và scale drawable -> bitmap -> BitmapDrawable có kích thước cố định px x px
        val bitmap = Bitmap.createBitmap(px, px, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        // set bounds trước khi draw
        wrapped.setBounds(0, 0, px, px)
        wrapped.draw(canvas)
        BitmapDrawable(context.resources, bitmap)
    }
}

fun dpToPx(context: android.content.Context, dp: Int): Float {
    return dp * context.resources.displayMetrics.density
}
