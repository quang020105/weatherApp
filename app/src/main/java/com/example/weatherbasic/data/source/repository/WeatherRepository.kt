package com.example.weatherbasic.data.source.repository

import com.example.weatherbasic.data.source.local.entity.CityEntity
import com.example.weatherbasic.data.source.local.entity.CurrentConditionEntity
import com.example.weatherbasic.data.source.local.entity.HourlyEntity
import com.example.weatherbasic.data.source.remote.Resource
import kotlinx.coroutines.flow.Flow

interface WeatherRepository {
    fun searchCities(query: String, language: String): Flow<Resource<List<CityEntity>>>
    fun getLocationKeyByLatLon(lat: Double, lon: Double): Flow<Resource<String?>>
    fun getLocationByKey(locationKey: String): Flow<CityEntity>
    fun hourlyWeatherFlow(locationKey: String): Flow<Resource<List<HourlyEntity>>>
    fun dailyWeatherFlow(day: String, locationKey: String): Flow<Resource<List<HourlyEntity>>>
    fun getCurrentCondition(locationKey: String): Flow<Resource<CurrentConditionEntity>>
    suspend fun fetchAndSaveWeatherForCity(locationKey: String, force: Boolean)
}