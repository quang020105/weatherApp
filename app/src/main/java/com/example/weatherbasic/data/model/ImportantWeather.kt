package com.example.weatherbasic.data.model

data class ImportantWeather(
    val locationKey: String = "",
    val severity: Int = 0,
    val text: String? = null,
    val category: String? = null
)
