package com.example.weatherbasic.data.source.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class TemperatureDto(
    @Json(name = "Value") val value: Float,
    @Json(name = "Unit") val unit: String,
    @Json(name = "UnitType") val unitType: Int
)

@JsonClass(generateAdapter = true)
data class HourlyDto(
    @Json(name = "DateTime") val dateTime: String,
    @Json(name = "EpochDateTime") val epochDateTime: Long,
    @Json(name = "WeatherIcon") val weatherIcon: Int,
    @Json(name = "IconPhrase") val iconPhrase: String,
    @Json(name = "HasPrecipitation") val hasPrecipitation: Boolean,
    @Json(name = "IsDaylight") val isDaylight: Boolean,
    @Json(name = "Temperature") val temperature: TemperatureDto,
    @Json(name = "PrecipitationProbability") val precipitationProbability: Int,
    @Json(name = "MobileLink") val mobileLink: String?,
    @Json(name = "Link") val link: String?
)
