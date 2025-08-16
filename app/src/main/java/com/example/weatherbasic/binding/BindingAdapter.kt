package com.example.weatherbasic.binding

import android.util.Log
import android.widget.ImageView
import android.widget.TextView
import androidx.databinding.BindingAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.weatherbasic.R
import com.example.weatherbasic.data.model.City
import com.example.weatherbasic.data.model.HourlyItem
import com.example.weatherbasic.data.source.remote.Resource
import com.example.weatherbasic.ui.chart.HourlyForecastChart
import com.example.weatherbasic.ui.chart.PercentChart
import com.example.weatherbasic.ui.home.HourlyAdapter
import com.example.weatherbasic.ui.search.ItemSearchCityAdapter
import com.example.weatherbasic.ui.search.SearchCitiesViewModel
import com.github.mikephil.charting.charts.LineChart

@BindingAdapter("hourlyTemp")
fun bindHourlyDataTemp(chart: HourlyForecastChart, resource: Resource<List<HourlyItem>>?) {
    if (resource == null) return
    when (resource) {
        is Resource.Success -> chart.setHourlyData(resource.data)
        is Resource.Error -> {/* show error */
        }

        is Resource.Loading -> {/* show loading */
        }
    }
}

@BindingAdapter("hourlyProbRain")
fun bindHourlyDataProbRain(chart: LineChart, resource: Resource<List<HourlyItem>>?) {
    if (resource == null) return
    when (resource) {
        is Resource.Success -> PercentChart.setupPercentChart(chart, resource.data)
        is Resource.Error -> {/* show error */
        }

        is Resource.Loading -> {/* show loading */
        }
    }
}

//gán icon cho thời tiết trong home
@BindingAdapter("resId")
fun bindIconWeather(img: ImageView, resId: Int) {
    img.setImageResource(resId)
}

@BindingAdapter("resource", "onItemClick", requireAll = false)
fun RecyclerView.bindRcvHourlyHome(
    resource: Resource<List<HourlyItem>>?,
    onItemClick: OnHourlyItemClickListener? = null
) {
    if (resource == null) return
    when (resource) {
        is Resource.Success -> {
            adapter = HourlyAdapter{
                onItemClick?.onClick(it)
            }
            (adapter as HourlyAdapter).submitList(resource.data)
        }

        is Resource.Error -> {/* show error */
        }

        is Resource.Loading -> {/* show loading */
        }
    }
}

@BindingAdapter("citiesSearchData")
fun bindRcvCitiesSearch(
    rcv: RecyclerView,
    cities: List<City>
){
    val adapter = ItemSearchCityAdapter()
    adapter.submitList(cities)
    rcv.adapter = adapter
}

@BindingAdapter("loading", "result")
fun bindText(
    txt: TextView,
    loading: Boolean,
    result: List<City>?
){
    val context = txt.context
    txt.text = when{
        loading -> context.getString(R.string.title_loading)
        result.isNullOrEmpty() -> context.getString(R.string.title_not_found)
        else -> ""
    }
}

@BindingAdapter("loading", "result")
fun bindImgNotFound(
    img: ImageView,
    loading: Boolean,
    result: List<City>?
){
    img.visibility = when{
        loading -> ImageView.GONE
        result.isNullOrEmpty() -> ImageView.VISIBLE
        else -> ImageView.GONE
    }
}