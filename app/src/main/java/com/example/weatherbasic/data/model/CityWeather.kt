package com.example.weatherbasic.data.model

data class CityWeather(
    val locationKey: String = "",
    val cityName: String = "",
    val country: String = "",
    val currentTempC: Int = 0,
    val minTempC: Int = 0,
    val maxTemp: Int = 0,
    val isFavorite: Boolean = false,
    val weatherText:String = "",
    val isDayTime: Boolean = true
)