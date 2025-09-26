package com.example.weatherbasic.data.source.remote.api

import com.example.weatherbasic.data.source.remote.dto.LocationDto
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface LocationApi {
    @GET("locations/v1/cities/search")
    suspend fun searchCities(
        @Query("q") query: String,
        @Query("language") language: String?
    ): Response<List<LocationDto>>

    @GET("locations/v1/cities/geoposition/search")
    suspend fun getLocationKeyByLatLon(
        @Query("q") query: String
    ): Response<LocationDto>

    @GET("locations/v1/{key}")
    suspend fun getLocationByKey(
        @Path("key") key: String,
        @Query("language") language: String = "vi-vn"
    ): Response<LocationDto>
}