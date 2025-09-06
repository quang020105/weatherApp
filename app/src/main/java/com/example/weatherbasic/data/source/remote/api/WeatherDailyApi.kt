package com.example.weatherbasic.data.source.remote.api

import com.example.weatherbasic.data.source.remote.dto.WeatherResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface WeatherDailyApi {
    @GET("forecasts/v1/daily/{day}day/{locationKey}")
    suspend fun getAllDailyForecast(
        @Path("day") day: String,
        @Path("locationKey") locationKey: String,
        @Query("metric") metric: Boolean = true,
        @Query("language") language: String = "vi"
    ): Response<WeatherResponse>
}