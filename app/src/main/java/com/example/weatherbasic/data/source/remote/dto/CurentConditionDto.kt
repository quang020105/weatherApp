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

    //nhiệt độ cảm nhận
    @Json(name = "RealFeelTemperature") val realFeelTemperature: TemperatureWithPhraseDto?,
    //nhiệt độ cảm nhận(công thức khác)
    @Json(name = "ApparentTemperature") val apparentTemperature: TemperatureCurrentDto?,
    //độ ẩm
    @Json(name = "RelativeHumidity") val relativeHumidity: Int?,
    //gió
    @Json(name = "Wind") val wind: WindDto?,
    //uv
    @Json(name = "UVIndex") val uvIndex: Int?,
    @Json(name = "UVIndexFloat") val uvIndexFloat: Double?,
    @Json(name = "UVIndexText") val uvIndexText: String?,
    //tầm nhìn
    @Json(name = "Visibility") val visibility: VisibilityDto?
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

@JsonClass(generateAdapter = true)
data class TemperatureWithPhraseDto(
    @Json(name = "Metric") val metric: UnitTemperatureWithPhraseDto,
    @Json(name = "Imperial") val imperial: UnitTemperatureWithPhraseDto
)

@JsonClass(generateAdapter = true)
data class UnitTemperatureWithPhraseDto(
    @Json(name = "Value") val value: Double,
    @Json(name = "Unit") val unit: String,
    @Json(name = "UnitType") val unitType: Int,
    @Json(name = "Phrase") val phrase: String?
)

@JsonClass(generateAdapter = true)
data class WindDto(
    @Json(name = "Direction") val direction: WindDirectionDto?,
    @Json(name = "Speed") val speed: WindSpeedDto?
)

@JsonClass(generateAdapter = true)
data class WindDirectionDto(
    @Json(name = "Degrees") val degrees: Int?,
    @Json(name = "Localized") val localized: String?,
    @Json(name = "English") val english: String?
)

@JsonClass(generateAdapter = true)
data class WindSpeedDto(
    @Json(name = "Metric") val metric: UnitSpeedDto?,
    @Json(name = "Imperial") val imperial: UnitSpeedDto?
)

@JsonClass(generateAdapter = true)
data class UnitSpeedDto(
    @Json(name = "Value") val value: Double,
    @Json(name = "Unit") val unit: String,
    @Json(name = "UnitType") val unitType: Int
)

data class VisibilityDto(
    @Json(name = "Metric") val metric: UnitVisibilityDto?,
    @Json(name = "Imperial") val imperial: UnitVisibilityDto?
)

@JsonClass(generateAdapter = true)
data class UnitVisibilityDto(
    @Json(name = "Value") val value: Double,
    @Json(name = "Unit") val unit: String,
    @Json(name = "UnitType") val unitType: Int
)
