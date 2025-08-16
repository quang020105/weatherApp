package com.example.weatherbasic.data.source.repository

import android.content.Context
import com.example.weatherbasic.data.model.City
import com.example.weatherbasic.data.model.HourlyItem
import com.example.weatherbasic.data.source.remote.Resource
import com.example.weatherbasic.data.source.remote.api.LocationApi
import com.example.weatherbasic.data.source.remote.api.WeatherHourApi
import com.example.weatherbasic.data.source.remote.mapper.toCityItem
import com.example.weatherbasic.data.source.remote.mapper.toHourlyItem
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.withContext
import javax.inject.Inject

class WeatherHourRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val hourlyApi: WeatherHourApi,
    private val locationApi: LocationApi
) : Repository.RemoteRepository {
    override fun searchCities(query: String, language: String): Flow<Resource<List<City>>> = flow {
        emit(Resource.Loading)
        try {
            val res = locationApi.searchCities(query, language)
            if(res.isSuccessful){
                val data = res.body() ?: emptyList()
                val cities = data.map { it.toCityItem() }
                emit(Resource.Success(cities))
            } else {
                emit(Resource.Error(res.message()))
            }
        } catch (e: Exception){
            emit(Resource.Error(e.message ?: "Unknown error"))
        }
    }.flowOn(Dispatchers.IO)

    override fun hourlyWeatherFlow(): Flow<Resource<List<HourlyItem>>> = flow {
        emit(Resource.Loading)
        try {
            val res = hourlyApi.getHourly()
            if (res.isSuccessful) {
                val data = res.body() ?: emptyList()
                val hourlyItems = data.map { it.toHourlyItem(context) }
                emit(Resource.Success(hourlyItems))
            } else {
                emit(Resource.Error(res.message()))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Unknown error"))
        }
    }.flowOn(Dispatchers.IO)
}