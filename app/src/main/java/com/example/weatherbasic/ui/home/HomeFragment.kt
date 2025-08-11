package com.example.weatherbasic.ui.home

import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import com.example.weatherbasic.R
import com.example.weatherbasic.data.model.HourlyItem
import com.example.weatherbasic.ui.chart.IconLineChartRenderer
import com.example.weatherbasic.ui.chart.converter.mapResIdsToDrawables
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.formatter.ValueFormatter
import com.github.mikephil.charting.utils.MPPointF
import kotlin.math.roundToInt


class HomeFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setUpForecastChart(view)
    }

    private fun setUpForecastChart(view: View) {

        // helper: chuyển dp -> px
        fun dpToPx(dp: Float, resources: Resources) = (dp * resources.displayMetrics.density)

        // helper: lấy drawable và scale về size dp
        fun scaledDrawable(@DrawableRes resId: Int, widthDp: Int, heightDp: Int, res: Resources): Drawable {
            val bmp = BitmapFactory.decodeResource(res, resId)
            val w = (widthDp * res.displayMetrics.density).toInt()
            val h = (heightDp * res.displayMetrics.density).toInt()
            val scaled = Bitmap.createScaledBitmap(bmp, w, h, true)
            return BitmapDrawable(res, scaled)
        }
        val hourlyData = listOf(
            HourlyItem("06:00", 27f, R.drawable.ic_sunny),
            HourlyItem("07:00", 29f, R.drawable.ic_rain),
            HourlyItem("08:00", 30f, R.drawable.ic_sunny),
            HourlyItem("09:00", 28f, R.drawable.ic_rain),
            HourlyItem("08:00", 30f, R.drawable.ic_sunny),
            HourlyItem("09:00", 28f, R.drawable.ic_rain),
            HourlyItem("08:00", 30f, R.drawable.ic_sunny),
            HourlyItem("09:00", 28f, R.drawable.ic_rain),
            HourlyItem("08:00", 30f, R.drawable.ic_sunny),
            HourlyItem("09:00", 28f, R.drawable.ic_rain)
            // ...
        )
        val hourLabels = hourlyData.map { it.timeLabel }

        // 1. Lấy view
        val chart = view.findViewById<LineChart>(R.id.lc_hourly)

// 2. Tạo danh sách Entry, gán icon
        val entries = hourlyData.mapIndexed { idx, item ->
            Entry(idx.toFloat(), item.temp).apply {
                // scale icon xuống (ví dụ 28x28 dp)
                icon = scaledDrawable(item.iconTemp, 28, 28, resources)
            }
        }

        // nếu muốn làm tròn (27.6 -> 28)
        val roundFormatter = object : ValueFormatter() {
            override fun getFormattedValue(value: Float): String {
                return "${value.roundToInt()}°"
            }
        }

// 3. Tạo LineDataSet
        val dataSet = LineDataSet(entries, "°C").apply {
            mode = LineDataSet.Mode.CUBIC_BEZIER   // hoặc Mode.HORIZONTAL_BEZIER
            cubicIntensity = 0.15f                  // 0..1 (mặc định 0.2). Tăng -> mượt hơn nhưng dễ vượt điểm
            setDrawIcons(false)          // bật vẽ icon
            setDrawCircles(false) // tắt vòng tròn mặc định
            valueTextSize = 14f
            valueTextColor = ContextCompat.getColor(requireContext(), R.color.white)
            valueFormatter = roundFormatter
            lineWidth = 2f
            setDrawValues(true)        // tắt giá trị chữ ngay điểm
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
            textColor = ContextCompat.getColor(requireContext(), R.color.white)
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
        val temps = hourlyData.map { it.temp }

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
                textColor = ContextCompat.getColor(requireContext(), R.color.white)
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

        val icons = hourlyData.map { it.iconTemp}
        val iconDrawables: List<Drawable> = mapResIdsToDrawables(chart.context, icons, desiredDpSize = 28)
        chart.renderer = IconLineChartRenderer(chart, chart.animator, chart.viewPortHandler, iconDrawables)

// cập nhật lại chart
        chart.notifyDataSetChanged()

// 8. Vẽ lại
        chart.invalidate()
    }
}