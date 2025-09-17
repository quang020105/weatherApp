package com.example.weatherbasic.data.source.remote.api

import com.example.weatherbasic.data.model.CurrentCondition
import com.example.weatherbasic.data.source.remote.dto.CurrentConditionDto
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface CurrentConditionApi {
    @GET("currentconditions/v1/{locationKey}")
    suspend fun getCurrentCondition(
        @Path("locationKey") locationKey: String,
        @Query("language") language: String = "vi",
        @Query("details") details: Boolean = true,
    ): Response<List<CurrentConditionDto>>
}