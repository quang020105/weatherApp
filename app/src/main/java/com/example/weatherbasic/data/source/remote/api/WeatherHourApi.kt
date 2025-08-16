package com.example.weatherbasic.data.source.remote.api

import com.example.weatherbasic.data.source.remote.dto.HourlyDto
import retrofit2.Response
import retrofit2.http.GET

interface WeatherHourApi {
    @GET("forecasts/v1/hourly/12hour/353412")
    suspend fun getHourly(): Response<List<HourlyDto>>
    //forecasts/v1/daily/5day/353412?apikey=Z8TT0v1Ykj8iGYYgMpIhS4mVBmcmtGiO&language=vi
}