package com.example.weatherbasic.ui.chart

import android.graphics.Color
import androidx.core.content.ContextCompat
import com.example.weatherbasic.R
import com.example.weatherbasic.data.model.HourlyItem
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.components.YAxis
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.formatter.PercentFormatter
import com.github.mikephil.charting.formatter.ValueFormatter
import kotlin.math.roundToInt

object PercentChart {

    // nếu muốn làm tròn (27.6 -> 28)
    private val roundFormatter = object : ValueFormatter() {
        override fun getFormattedValue(value: Float): String {
            return "${value.roundToInt()} %"
        }
    }

    fun setupPercentChart(chart: LineChart, hourlyData: List<HourlyItem>) {
        val ctx = chart.context
        val res = ctx.resources

        // 1) entries
        val entries = hourlyData.mapIndexed { idx, item ->
            Entry(idx.toFloat(), item.probRain.toFloat()) // assume temp is percent 0..100
        }

        // 2) dataset
        val ds = LineDataSet(entries, "").apply {
            mode = LineDataSet.Mode.CUBIC_BEZIER
            cubicIntensity = 0.2f
            setDrawCircles(false)
            setDrawValues(false)
            lineWidth = 2.5f
            color = ContextCompat.getColor(ctx, R.color.colorAccent) // line color
            highLightColor = ContextCompat.getColor(ctx, R.color.white)
            isHighlightEnabled = true
            setDrawHorizontalHighlightIndicator(true)
            setDrawVerticalHighlightIndicator(false)
            // fill
            setDrawFilled(true)
            fillDrawable = ContextCompat.getDrawable(ctx, R.drawable.graph_fill)
            //chỉ định dùng trục Y phải
            axisDependency = YAxis.AxisDependency.RIGHT
        }
        chart.data = LineData(ds)

        // 3) axes
        chart.axisRight.isEnabled = true
        chart.axisRight.apply {
            axisMinimum = 0f
            axisMaximum = 100f
            granularity = 20f
            setDrawGridLines(true)
            gridColor = Color.parseColor("#22FFFFFF") // faint white grid
            gridLineWidth = 0.8f
            textColor = ContextCompat.getColor(ctx, R.color.white_text_chart)
            valueFormatter = roundFormatter
        }

        chart.axisLeft.isEnabled = false

        chart.xAxis.apply {
            position = XAxis.XAxisPosition.BOTTOM
            setDrawGridLines(false)
            granularity = 1f
            valueFormatter = IndexAxisValueFormatter(hourlyData.map { it.timeLabel })
            textColor = ContextCompat.getColor(ctx, R.color.white_text_chart)
            textSize = 12f
            yOffset = 8f
        }

        // 4) chart general style
        //chart.setBackgroundColor(Color.parseColor("#0D0D0D")) // dark bg
        chart.setNoDataText("Không có dữ liệu")
        chart.description.isEnabled = false
        chart.legend.isEnabled = false
        chart.setTouchEnabled(true)
        chart.isDragEnabled = true
        chart.setScaleEnabled(false)
        chart.setDrawGridBackground(false)
        chart.setExtraOffsets(12f, 12f, 12f, 24f)

        //Kích hoạt scroll/drag ngang
        chart.apply {
            setDragEnabled(true)
            setScaleEnabled(false)               // tắt zoom pinch
            setVisibleXRangeMaximum(4f)          // chỉ hiển thị 5 điểm cùng lúc
        }

        // 6) animate and refresh
        chart.invalidate()
        chart.animateX(600)
    }
}