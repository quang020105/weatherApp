package com.example.weatherbasic.data.source.remote.mapper

import android.annotation.SuppressLint
import android.content.Context
import com.example.weatherbasic.R
import com.example.weatherbasic.data.source.local.entity.DailyEntity
import com.example.weatherbasic.data.source.remote.dto.DailyForecast
import kotlin.math.roundToInt

@SuppressLint("DiscouragedApi")
fun DailyForecast.toDailyItem(context: Context,locationKey: String): DailyEntity {
    //convert iconName sang drawable
    val code = this.day.icon
    val resourceName = "ic_weather_$code"
    val resId = context.resources.getIdentifier(resourceName, "drawable", context.packageName)
        .takeIf{it != 0} ?: R.drawable.ic_sunny
    //chỉ lấy icon ban ngày
    return DailyEntity(
        locationKey = locationKey,
        fullDate = this.date,
        maxTemp = this.temperature.maximum.value.roundToInt().toFloat(),
        minTemp = this.temperature.minimum.value.toFloat().roundToInt().toFloat(),
        iconTemp = resId,
        iconPhrase = this.day.iconPhrase
    )
}