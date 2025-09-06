package com.example.weatherbasic.data.source.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class CurrentConditionDto(
    @Json(name = "LocalObservationDateTime") val localObservationDateTime: String,
    @Json(name = "EpochTime") val epochTime: Long,
    @Json(name = "WeatherText") val weatherText: String,
    @Json(name = "WeatherIcon") val weatherIcon: Int,
    @Json(name = "HasPrecipitation") val hasPrecipitation: Boolean,
    @Json(name = "PrecipitationType") val precipitationType: String?,
    @Json(name = "IsDayTime") val isDayTime: Boolean,
    @Json(name = "Temperature") val temperature: TemperatureCurrentDto,
)

@JsonClass(generateAdapter = true)
data class TemperatureCurrentDto(
    @Json(name = "Metric") val metric: UnitTemperatureDto,
    @Json(name = "Imperial") val imperial: UnitTemperatureDto
)

data class UnitTemperatureDto(
    @Json(name = "Value") val value: Double,
    @Json(name = "Unit") val unit: String,
    @Json(name = "UnitType") val unitType: Int
)