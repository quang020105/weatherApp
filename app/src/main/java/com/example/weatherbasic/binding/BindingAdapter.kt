package com.example.weatherbasic.binding

import android.annotation.SuppressLint
import android.os.Build
import android.util.Log
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.TextView
import androidx.annotation.RequiresApi
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.coordinatorlayout.widget.CoordinatorLayout
import androidx.core.content.ContextCompat
import androidx.databinding.BindingAdapter
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.airbnb.lottie.LottieAnimationView
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.drawable.DrawableTransitionOptions
import com.example.weatherbasic.R
import com.example.weatherbasic.data.model.CityWeather
import com.example.weatherbasic.data.source.local.entity.CityEntity
import com.example.weatherbasic.data.source.local.entity.DailyEntity
import com.example.weatherbasic.data.source.local.entity.HourlyEntity
import com.example.weatherbasic.data.source.remote.Resource
import com.example.weatherbasic.data.source.remote.api.ExplainByLocationResponse
import com.example.weatherbasic.data.source.remote.api.Recommendation
import com.example.weatherbasic.data.source.remote.api.RecommendationsByLocationResponse
import com.example.weatherbasic.ui.assistant.RecommendationsAdapter
import com.example.weatherbasic.ui.widgets.chart.HourlyForecastChart
import com.example.weatherbasic.ui.widgets.chart.PercentChart
import com.example.weatherbasic.ui.home.DailyAdapter
import com.example.weatherbasic.ui.home.HomeUiState
import com.example.weatherbasic.ui.home.HourlyAdapter
import com.example.weatherbasic.ui.manage.LocationManageAdapter
import com.example.weatherbasic.ui.manage.LocationManageFragment
import com.example.weatherbasic.ui.manage.LocationManageViewModel
import com.example.weatherbasic.ui.search.ItemSearchCityAdapter
import com.example.weatherbasic.ui.search.SearchCitiesViewModel
import com.example.weatherbasic.ui.widgets.tempstrip.TempStripView
import com.example.weatherbasic.ui.widgets.windcompass.WindCompassView
import com.example.weatherbasic.utils.Utils
import com.example.weatherbasic.utils.WeatherBgUtils
import com.facebook.shimmer.ShimmerFrameLayout
import com.github.mikephil.charting.charts.LineChart
import com.google.android.material.card.MaterialCardView
import com.google.android.material.chip.Chip
import com.google.android.material.progressindicator.CircularProgressIndicator
import org.w3c.dom.Text

@BindingAdapter("hourlyTemp")
fun bindHourlyDataTemp(chart: HourlyForecastChart, resource:List<HourlyEntity>) {
     chart.setHourlyData(resource)
}

@BindingAdapter("hourlyProbRain")
fun bindHourlyDataProbRain(chart: LineChart, resource: List<HourlyEntity>) {
    PercentChart.setupPercentChart(chart, resource)
}

//gán icon cho thời tiết trong home
@BindingAdapter("resId")
fun bindIconWeather(img: ImageView, resId: Int) {
    img.setImageResource(resId)
}

@BindingAdapter("resource", "onItemClick", requireAll = false)
fun RecyclerView.bindRcvHourlyHome(
    resource: List<HourlyEntity>?,
    onItemClick: OnItemHourlyClickListener? = null
) {
    adapter = HourlyAdapter {
        onItemClick?.onClick(it)
    }
    (adapter as HourlyAdapter).submitList(resource)

}

@BindingAdapter("citiesSearchData", "viewModel", requireAll = false)
fun RecyclerView.bindRcvCitiesSearch(
    cities: List<CityEntity>,
    viewModel: SearchCitiesViewModel
) {
    adapter = ItemSearchCityAdapter {
        viewModel.addNewCity(it)
    }
    (adapter as ItemSearchCityAdapter).submitList(cities)
}

@BindingAdapter("loading", "result")
fun bindText(
    txt: TextView,
    loading: Boolean,
    result: List<CityEntity>?
) {
    val context = txt.context
    txt.text = when {
        loading -> context.getString(R.string.title_loading)
        result.isNullOrEmpty() -> context.getString(R.string.title_not_found)
        else -> ""
    }
}

@BindingAdapter("loading", "result")
fun bindImgNotFound(
    img: ImageView,
    loading: Boolean,
    result: List<CityEntity>?
) {
    img.visibility = when {
        loading -> ImageView.GONE
        result.isNullOrEmpty() -> ImageView.VISIBLE
        else -> ImageView.GONE
    }
}

@BindingAdapter("minTemp", "maxTemp", "weatherText")
fun TextView.bindTemp(minTemp: Int?, maxTemp: Int?, weatherText: String?) {
    text = context.getString(R.string.format_temp, weatherText, minTemp, maxTemp)
}

//@BindingAdapter("fragment", "cityWeather")
//fun RecyclerView.bindRcvCityWeather(
//    fragment: LocationManageFragment,
//    cityWeather: List<CityWeather>
//) {
//    adapter = LocationManageAdapter {
//        fragment.onItemLocationClick(it.locationKey)
//    }
//    (adapter as LocationManageAdapter).submitList(cityWeather)
//}

@BindingAdapter("dailyData")
fun RecyclerView.bindRcvDailyWeather(
    daily: List<DailyEntity>?
) {
    Log.d("daily", "$daily")
    adapter = DailyAdapter {}
    (adapter as DailyAdapter).submitList(daily ?: emptyList())
}

@BindingAdapter("selectionMode")
fun bindSelectionMode(
    rdb: View,
    isSelectMode: Boolean
){
    rdb.visibility = if(isSelectMode) View.VISIBLE else View.GONE
}


@BindingAdapter("countSelectedCity", "isSelectMode")
fun TextView.bindTitleLocationManager(
    count: Int,
    isSelectMode: Boolean
){
    text = if(isSelectMode){
        context.getString(R.string.title_location_manager_selected, count)
    } else {
        context.getString(R.string.title_location_manager)
    }
}

@RequiresApi(Build.VERSION_CODES.O)
@BindingAdapter("firstDailyFullDate")
fun setFirstDailyFullDate(tv: TextView, list: List<DailyEntity>?) {
    val dateString = list?.firstOrNull()?.fullDate ?: "2025-09-03T07:00:00-07:00"
    tv.text = Utils.formatVietnameseDate(dateString)
}

//vẽ la bàn hướng gió
@BindingAdapter("speed","direction")
fun bindWindDirection(
    windCompassView: WindCompassView,
    speed: Double,
    direction: Int
) {
    windCompassView.setSpeed(speed)
    windCompassView.setDirection(direction.toFloat())
}

//vẽ dải nhiệt độ
@BindingAdapter("minTemp, maxTemp")
fun bindTempStrip(
    tempStripView: TempStripView,
    minTemp: Float,
    maxTemp: Float
) {
    tempStripView.minTemp = minTemp
    tempStripView.maxTemp = maxTemp
    tempStripView.setTemperature((minTemp+maxTemp)/2)
}

//set icon cho cảnh báo thời tiết
@BindingAdapter("categoryWeather")
fun bindIconImportantWeather(
    img: ImageView,
    category: String?
){
    img.setImageResource(Utils.mapCategoryWeatherToIcon(category))
}

//set UI load GPS
@BindingAdapter("uiState")
fun bindUIProcessGps(
    view: LinearLayout,
    uiState: HomeUiState
){
    view.visibility = if(uiState == HomeUiState.LoadingLocation) View.VISIBLE else View.GONE
}

//set UI loading thời tiết khi có cache
@BindingAdapter("uiState")
fun bindUILoadingWeatherHasCache(
    view: ShimmerFrameLayout,
    uiState: HomeUiState
){
    view.visibility = if(uiState == HomeUiState.LoadingWeather(true)) View.VISIBLE else View.GONE
}


//set UI loading thời tiết khi k có cache
@BindingAdapter("uiState")
fun bindUILoadingWeatherNoCache(
    view: FrameLayout,
    uiState: HomeUiState
){
    view.visibility = if(uiState == HomeUiState.LoadingWeather(false)) View.VISIBLE else View.GONE
}

//ẩn các view không cần thiết khi loading gps
@BindingAdapter("uiState")
fun bindHideContainerWhileLoadingGps(
    cdtView: CoordinatorLayout,
    uiState: HomeUiState
) {
    val header = cdtView.findViewById<ConstraintLayout>(R.id.weather_header)
    val content = cdtView.findViewById<FrameLayout>(R.id.contentFrame)
    val noCityContainer = cdtView.findViewById<FrameLayout>(R.id.no_city_container)
    val txtLocation = header.findViewById<TextView>(R.id.txt_location)
    val txtTempFluctuation = header.findViewById<TextView>(R.id.txt_temp_fluctuation)
    val txtTemperature = header.findViewById<TextView>(R.id.txt_temperature)
    val txtDesc = noCityContainer.findViewById<TextView>(R.id.txt_desc)
    if (uiState == HomeUiState.LoadingLocation) {
        txtLocation.visibility = View.GONE
        txtTempFluctuation.visibility = View.GONE
        txtTemperature.visibility = View.GONE
        content.visibility = View.GONE
    } else {
        txtLocation.visibility = View.VISIBLE
        txtTempFluctuation.visibility = View.VISIBLE
        txtTemperature.visibility = View.VISIBLE
        content.visibility = View.VISIBLE
    }

    when (uiState) {
        HomeUiState.NoCurrentCity -> {
            header.visibility = View.GONE
            content.visibility = View.GONE
            noCityContainer.visibility = View.VISIBLE
        }
        HomeUiState.Error("Không thể xác định vị trí. Vui lòng kết nối internet và thử lại") -> {
            header.visibility = View.GONE
            content.visibility = View.GONE
            txtDesc.text = HomeUiState.Error("Không thể xác định vị trí. Vui lòng kết nối internet và thử lại").message
            noCityContainer.visibility = View.VISIBLE
        }
        else -> {
            header.visibility = View.VISIBLE
            content.visibility = View.VISIBLE
            noCityContainer.visibility = View.GONE
        }
    }
}

@SuppressLint("SetTextI18n")
@BindingAdapter("resourceExplain")
fun bindExplainForText(
    view: ConstraintLayout,
    resource: Resource<ExplainByLocationResponse?>
){
    val txtTitle = view.findViewById<TextView>(R.id.txt_headline)
    val txtContent = view.findViewById<TextView>(R.id.txt_explanation_content)
    val txtChip = view.findViewById<Chip>(R.id.chip_confidence)
    when(resource){
        is Resource.Loading ->{
            txtTitle.text = "Trợ lý đang phân tích..."
            txtContent.text = "Trợ lý đang phân tích..."
            txtChip.text = "Chờ"
        }
        is Resource.Success -> {
            txtTitle.text = resource.data?.explanation?.headline ?: "Trợ lý đang cố gắng phân tích..."
            txtContent.text = resource.data?.explanation?.explanation ?: "Trợ lý đang cố gắng phân tích..."
            txtChip.text = resource.data?.explanation?.confidence ?: "Non"
        }
        is Resource.Error -> {
            txtTitle.text = "Không thể phân tích dữ liệu!"
            txtContent.text = "Không thể phân tích dữ liệu!"
            txtChip.text = "Non"
        }
    }
}

@BindingAdapter("resourceRec")
fun RecyclerView.bindRcvRecommendation(
    resource: Resource<RecommendationsByLocationResponse?>
) {
    adapter = RecommendationsAdapter()
    when(resource){
        is Resource.Loading ->{
            //todo
        }
        is Resource.Success -> {
            val data = resource.data?.recommendations ?: emptyList()
            (adapter as RecommendationsAdapter).submitList(data)
        }
        is Resource.Error -> {
            //todo
        }
    }
}

//hiển thị progress khi loading recommendation
@BindingAdapter("resourceRec")
fun bindLoadingRec(
    progress: CircularProgressIndicator,
    resource: Resource<RecommendationsByLocationResponse?>
){
    if(resource is Resource.Loading){
        progress.isIndeterminate = true
        progress.visibility = View.VISIBLE
    } else {
        progress.visibility = View.GONE
    }
}

@BindingAdapter("iconName")
fun setIcon(
    img: ImageView,
    iconName: String?
){
    img.setImageResource(Utils.mapIconNameToDrawable(iconName ?: ""))
}

@BindingAdapter("priority")
fun setPriorityChipBackGround(
    chip: Chip,
    priority: Int
){
    val colorRes = when(priority){
        1 -> R.color.priority_1
        2 -> R.color.priority_2
        3 -> R.color.priority_3
        4 -> R.color.priority_4
        5 -> R.color.priority_5
        else -> R.color.white
    }
    chip.chipBackgroundColor = ContextCompat.getColorStateList(chip.context, colorRes)
}

//set BackGround cho home theo thời tiết
@BindingAdapter("fragment", "cityWeather")
fun setHomeBackground(
    imgBg: ImageView,
    fragment: Fragment,
    cityWeather: CityWeather?
) {
    val conditionText = cityWeather?.weatherText ?: "quang đãng"
    val isDayTime = cityWeather?.isDayTime ?: true
    //chuyển weatherText thành ảnh
    val bgRes =
        WeatherBgUtils.pickBackGroundForWeather(conditionText, isDayTime = isDayTime)
    //set background image
    //binding.bgImgHome.crossfadeToDrawable(bgRes)
    Glide.with(fragment).load(bgRes).transition(DrawableTransitionOptions.withCrossFade(400))
        .into(imgBg)
}

//set lottie animation cho thời tiết nếu có mưa hoặc tuyết
@BindingAdapter("cityWeather")
fun setLottieWeatherAnimation(
    lottie: LottieAnimationView,
    cityWeather: CityWeather?
){
    val conditionText = cityWeather?.weatherText ?: "quang đãng"
    val isRain = conditionText.contains("Mưa", ignoreCase = true) || conditionText.contains(
        "mưa",
        ignoreCase = true
    )
    val isSnow = conditionText.contains(
        "Tuyết",
        ignoreCase = true
    ) || conditionText.contains("tuyết", ignoreCase = true)

    val lottieRes = when {
        isRain -> R.raw.rain_loop
        isSnow -> R.raw.snow_loop
        else -> null
    }
    WeatherBgUtils.playLottie(lottie, lottieRes)
}