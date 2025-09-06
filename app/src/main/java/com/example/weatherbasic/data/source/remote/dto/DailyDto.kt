package com.example.weatherbasic.data.source.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class WeatherResponse(
    @Json(name = "Headline") val headline: Headline,
    @Json(name = "DailyForecasts") val dailyForecasts: List<DailyForecast>
)

@JsonClass(generateAdapter = true)
data class Headline(
    @Json(name = "EffectiveDate") val effectiveDate: String,
    @Json(name = "EffectiveEpochDate") val effectiveEpochDate: Long,
    @Json(name = "Severity") val severity: Int,
    @Json(name = "Text") val text: String,
    @Json(name = "Category") val category: String,
    @Json(name = "EndDate") val endDate: String?,
    @Json(name = "EndEpochDate") val endEpochDate: Long?
)

@JsonClass(generateAdapter = true)
data class DailyForecast(
    @Json(name = "Date") val date: String,
    @Json(name = "EpochDate") val epochDate: Long,
    @Json(name = "Temperature") val temperature: Temperature,
    @Json(name = "Day") val day: DayNight,
    @Json(name = "Night") val night: DayNight,
    @Json(name = "Sources") val sources: List<String>?,
)

@JsonClass(generateAdapter = true)
data class Temperature(
    @Json(name = "Minimum") val minimum: TempDetail,
    @Json(name = "Maximum") val maximum: TempDetail
)

@JsonClass(generateAdapter = true)
data class TempDetail(
    @Json(name = "Value") val value: Double,
    @Json(name = "Unit") val unit: String,
    @Json(name = "UnitType") val unitType: Int
)

@JsonClass(generateAdapter = true)
data class DayNight(
    @Json(name = "Icon") val icon: Int,
    @Json(name = "IconPhrase") val iconPhrase: String,
    @Json(name = "HasPrecipitation") val hasPrecipitation: Boolean,
    // Những trường có thể không tồn tại -> null
    @Json(name = "PrecipitationType") val precipitationType: String? = null,
    @Json(name = "PrecipitationIntensity") val precipitationIntensity: String? = null
)