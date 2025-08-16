package com.example.weatherbasic.data.source.repository

import com.example.weatherbasic.data.model.City
import com.example.weatherbasic.data.model.HourlyItem
import com.example.weatherbasic.data.source.remote.Resource
import kotlinx.coroutines.flow.Flow

interface Repository {
    interface RemoteRepository: Repository{
        fun searchCities(query: String, language: String): Flow<Resource<List<City>>>
        fun hourlyWeatherFlow(): Flow<Resource<List<HourlyItem>>>
    }
}