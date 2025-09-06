package com.example.weatherbasic.data.source.remote.mapper

import com.example.weatherbasic.data.model.CityWeather
import com.example.weatherbasic.data.model.CityWithWeather
import kotlin.math.roundToInt

fun CityWithWeather.toCityWeather(): CityWeather {
    val current = this.currentConditionEntity
    val dailies = this.dailyEntities
    return CityWeather(
        locationKey = this.cityEntity.locationKey,
        cityName = this.cityEntity.name,
        country = this.cityEntity.country,
        current?.tempC?.roundToInt() ?: 0,
        minTempC = dailies.firstOrNull()?.minTemp?.roundToInt() ?: 0,
        maxTemp = dailies.firstOrNull()?.maxTemp?.roundToInt() ?: 0,
        isFavorite = this.cityEntity.isFavorite,
        weatherText = current?.weatherLabel ?: "",
        isDayTime = current?.isDayTime ?: true
    )
}