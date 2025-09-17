package com.example.weatherbasic.ui.widgets.chart

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.widget.FrameLayout
import com.example.weatherbasic.R
import com.example.weatherbasic.data.source.local.entity.HourlyEntity
import com.github.mikephil.charting.charts.LineChart


//custom view cho LineChart
class HourlyForecastChart @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyle: Int = 0
) : FrameLayout(context, attrs, defStyle) {

    private val chart: LineChart

    init {
        val v = LayoutInflater.from(context).inflate(R.layout.view_hourly_forecast_chart, this, true)
        chart = v.findViewById(R.id.lc_hourly)
    }

    fun setHourlyData(data: List<HourlyEntity>) {
        ChartHelper.setupHourlyChart(chart, data)
    }

    fun clear() {
        chart.clear()
        chart.invalidate()
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        // giải phóng tài nguyên nếu renderer giữ reference
        chart.clear()
    }
}