package com.example.weatherbasic.ui.widgets.chart

import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import com.example.weatherbasic.R
import com.example.weatherbasic.data.source.local.entity.HourlyEntity
import com.example.weatherbasic.ui.widgets.chart.converter.mapResIdsToDrawables
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.formatter.ValueFormatter
import com.github.mikephil.charting.utils.MPPointF
import kotlin.math.roundToInt

object ChartHelper {
    // helper: chuyển dp -> px
    private fun dpToPx(dp: Float, resources: Resources) = (dp * resources.displayMetrics.density)

    // helper: lấy drawable và scale về size dp
    private fun scaledDrawable(@DrawableRes resId: Int, widthDp: Int, heightDp: Int, res: Resources): Drawable {
        val bmp = BitmapFactory.decodeResource(res, resId)
        val w = (widthDp * res.displayMetrics.density).toInt()
        val h = (heightDp * res.displayMetrics.density).toInt()
        val scaled = Bitmap.createScaledBitmap(bmp, w, h, true)
        return BitmapDrawable(res, scaled)
    }

    // nếu muốn làm tròn (27.6 -> 28)
    private val roundFormatter = object : ValueFormatter() {
        override fun getFormattedValue(value: Float): String {
            return "${value.roundToInt()}°"
        }
    }

    fun setupHourlyChart(chart: LineChart, data: List<HourlyEntity>) {
        val context = chart.context
        val resources = chart.context.resources
        val hourLabels = data.map { it.timeLabel }
        // 2. Tạo danh sách Entry, gán icon
        val entries = data.mapIndexed { idx, item ->
            Entry(idx.toFloat(), item.temp).apply {
                // scale icon xuống (ví dụ 28x28 dp)
                icon = scaledDrawable(item.iconTemp, 28, 28, resources)
            }
        }

// 3. Tạo LineDataSet
        val dataSet = LineDataSet(entries, "°C").apply {
            mode = LineDataSet.Mode.CUBIC_BEZIER   // hoặc Mode.HORIZONTAL_BEZIER
            cubicIntensity = 0.15f                  // 0..1 (mặc định 0.2). Tăng -> mượt hơn nhưng dễ vượt điểm
            setDrawIcons(false)          // bật vẽ icon
            setDrawCircles(false) // tắt vòng tròn mặc định
            valueTextSize = 14f
            valueTextColor = ContextCompat.getColor(context, R.color.white_text_chart)
            valueFormatter = roundFormatter
            lineWidth = 2f
            setDrawValues(true)
            setDrawFilled(true)// tắt giá trị chữ ngay điểm
            fillDrawable = ContextCompat.getDrawable(context, R.drawable.graph_fill_temp)
        }

        // Đẩy icon xuống dưới: offset Y dương = dịch xuống (px)
        val offsetDp = 8f // thử tăng/giảm để icon nằm ngay dưới đường
        dataSet.setIconsOffset(MPPointF(0f, dpToPx(offsetDp, resources)))


// 4. Gắn data vào chart
        chart.data = LineData(dataSet)

// 5. Tùy chỉnh trục X để hiện label giờ
        chart.xAxis.apply {
            position = XAxis.XAxisPosition.BOTTOM
            granularity = 1f            // mỗi bước là 1 entry
            setDrawGridLines(false)
            valueFormatter = IndexAxisValueFormatter(hourLabels)
            textSize = 14f          // kích thước chữ nhãn trục X (tăng chữ)
            textColor = ContextCompat.getColor(context, R.color.white_text_chart)
            yOffset = 8f            // dịch label X xuống thêm (đơn vị: px??? thử điều chỉnh)
        }

        //6. Ẩn các thành phần không cần thiết
        chart.axisRight.isEnabled = false
        chart.axisLeft.setDrawGridLines(false)
        chart.description.isEnabled = false
        chart.legend.isEnabled = false
        chart.axisLeft.isEnabled = false

// 7. Kích hoạt scroll/drag ngang
        chart.apply {
            setDragEnabled(true)
            setScaleEnabled(false)               // tắt zoom pinch
            setVisibleXRangeMaximum(4f)          // chỉ hiển thị 5 điểm cùng lúc
            //moveViewToX(entries.size.toFloat())  // (tuỳ chọn) di chuyển tới cuối
        }

        // Nếu bạn muốn hiển thị giá trị số (ví dụ 27°C) to hơn: bật setDrawValues(true) và set valueTextSize
        dataSet.setDrawValues(true)
        dataSet.valueTextSize = 14f   // chỉnh lớn nhỏ chữ giá trị


        // --- đảm bảo bạn đã có hourlyData: List<HourlyItem>
        val temps = data.map { it.temp }

        if (temps.isNotEmpty()) {
            val rawMin = temps.minOrNull() ?: 0f
            val rawMax = temps.maxOrNull() ?: 0f

            // mở rộng 2 độ mỗi bên
            val axisMin = rawMin - 3f
            val axisMax = rawMax + 3f

            // Áp dụng cho axisLeft (dù bạn có ẩn nhãn cũng vẫn dùng scale)
            chart.axisLeft.apply {
                // đặt min/max
                axisMinimum = axisMin
                axisMaximum = axisMax

                // bước nhỏ nhất giữa hai nhãn (ví dụ 1°C)
                granularity = 1f
                isGranularityEnabled = true

                // tính số label mong muốn (không quá nhiều)
                val rawLabelCount = ((axisMax - axisMin) / granularity).roundToInt() + 1
                // giới hạn label count để tránh vẽ quá nhiều (tùy chỉnh min/max)
                val labelCount = rawLabelCount.coerceIn(2, 6)
                // false = không ép buộc chính xác nhưng sẽ cố gắng; true = force exact (thường không cần)
                setLabelCount(labelCount, false)

                // tuỳ chỉnh hiển thị (nếu muốn hiện nhãn)
                setDrawGridLines(true)
                textSize = 12f
                textColor = ContextCompat.getColor(context, R.color.white)
            }

            // Nếu bạn muốn ẩn nhãn số (vẫn dùng min/max để scale), thay setDrawLabels(false) thay vì isEnabled=false:
            // chart.axisLeft.setDrawLabels(false)

            // Nếu trước đó bạn đã tắt axisLeft hoàn toàn, bật lại nếu muốn hiển thị:
            // chart.axisLeft.isEnabled = true
        }


        // thêm padding/offset để nhãn/ikon/giá trị không bị cắt
        val leftOffsetDp = 12f
        val rightOffsetDp = 12f
        val bottomOffsetDp = 12f   // tăng để nhãn giờ + icon không bị cắt

        chart.extraLeftOffset = dpToPx(leftOffsetDp, resources)
        chart.extraRightOffset = dpToPx(rightOffsetDp, resources)
        chart.extraBottomOffset = dpToPx(bottomOffsetDp, resources)

        val icons = data.map { it.iconTemp}
        val iconDrawables: List<Drawable> = mapResIdsToDrawables(context, icons, desiredDpSize = 28)
        chart.renderer = IconLineChartRenderer(chart, chart.animator, chart.viewPortHandler, iconDrawables)

// cập nhật lại chart
        chart.notifyDataSetChanged()

// 8. Vẽ lại
        chart.invalidate()
    }
}