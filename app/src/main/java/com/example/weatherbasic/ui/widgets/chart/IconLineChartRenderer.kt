package com.example.weatherbasic.ui.widgets.chart

import android.graphics.Canvas
import android.graphics.drawable.Drawable
import com.github.mikephil.charting.animation.ChartAnimator
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.renderer.LineChartRenderer
import com.github.mikephil.charting.utils.ViewPortHandler

// 1) Tạo custom renderer
class IconLineChartRenderer(
    private val chart: LineChart,
    animator: ChartAnimator,
    viewPortHandler: ViewPortHandler,
    private val iconDrawables: List<Drawable>
) : LineChartRenderer(chart, animator, viewPortHandler) {

    override fun drawExtras(c: Canvas) {
        super.drawExtras(c)

        val chart = this.chart
        val data = chart.data ?: return

        // Lấy dataset đầu tiên (hoặc dataset bạn cần)
        val set = data.getDataSetByIndex(0) as? LineDataSet ?: return
        if (set.entryCount == 0) return

        val transformer = chart.getTransformer(set.axisDependency)
        val pts = FloatArray(2)

        // distanceFromChart: khoảng dịch icon ra khỏi vùng plot (px)
        val yBaselinePx = chart.viewPortHandler.contentBottom() - 100f

        for (i in 0 until set.entryCount) {
            val e = set.getEntryForIndex(i)
            // lấy toạ độ x (dùng e.x, e.y nếu cần map theo giá trị)
            pts[0] = e.x
            pts[1] = e.y // sau đó transformer chuyển thành pixel

            transformer.pointValuesToPixel(pts) // pts -> pixel

            // lấy drawable cho index i (bảo đảm cùng kích thước / scale)
            val icon = iconDrawables.getOrNull(i) ?: continue

            // vị trí muốn vẽ: dùng pts[0] (x pixel) và yBaselinePx (cố định dưới chart)
            val iconHalfW = icon.intrinsicWidth / 2f
            val left = pts[0] - iconHalfW
            val right = left + icon.intrinsicWidth
            val bottom = yBaselinePx + icon.intrinsicHeight

            // set bounds và vẽ
            icon.setBounds(left.toInt(), yBaselinePx.toInt(), right.toInt(), bottom.toInt())
            icon.draw(c)
        }
    }
}
