package com.example.weatherbasic.data.source.remote.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface WeatherAiApi {
    @POST("/api/v1/explain-by-location")
    suspend fun explainByLocation(@Body request: ExplainByLocationRequest): Response<ExplainByLocationResponse>

    @POST("/api/v1/recommend")
    suspend fun recommendationsByLocation(@Body request: RecommendationsByLocationRequest): Response<RecommendationsByLocationResponse>
}

data class ExplainByLocationRequest(
    val locationKey: String,
    val language: String = "vi-vn",
)

data class RecommendationsByLocationRequest(
    val locationKey: String,
    val language: String = "vi-vn",
)

data class ExplainByLocationResponse(
    val explanation: Explanation? = null,
    val snapShot: Snapshot? = null
)

data class RecommendationsByLocationResponse(
    val recommendations: List<Recommendation>? = null,
    val snapShot: Snapshot? = null
)

data class Recommendation(
    val label: String,
    val why: String,
    val priority: Int,
    val icon: String
)

data class Explanation(
    val headline: String,
    val explanation: String,
    val confidence: String // mức độ tin cậy AI, ví dụ "high"
)

data class Snapshot(
    val locationKey: String,
    val current: CurrentWeather,
    val hourly: List<HourlyWeather>
)

data class CurrentWeather(
    val tempC: Double?,
    val weatherLabel: String?,
    val obsTime: String?,
    val humidity: Int?,
    val realFeelTempC: Double?,
    val windSpeed: Double?,
    val visibility: Double?
)

data class HourlyWeather(
    val dateTime: String?,
    val tempC: Double?,
    val probRain: Int?
)