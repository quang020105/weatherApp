package com.example.weatherbasic.data.source.repository

import com.example.weatherbasic.data.model.CityWithWeather
import com.example.weatherbasic.data.source.local.entity.CityEntity
import com.example.weatherbasic.data.source.local.entity.CurrentConditionEntity
import com.example.weatherbasic.data.source.local.entity.DailyEntity
import com.example.weatherbasic.data.source.local.entity.HourlyEntity
import com.example.weatherbasic.data.source.local.entity.ImportantWeatherEntity
import kotlinx.coroutines.flow.Flow

interface LocalRepository {
    suspend fun insertCity(cityEntity: CityEntity)
    fun getAllCitiesFlow(): Flow<List<CityEntity>>
    fun getAllCityWithWeatherFlow(): Flow<List<CityWithWeather?>>
    fun getCityWithWeatherByKey(locationKey: String): Flow<CityWithWeather?>
    fun getDailyByKey(locationKey: String): Flow<List<DailyEntity>>
    fun getHourlyByKey(locationKey: String): Flow<List<HourlyEntity>>
    suspend fun insertImportantWeather(iptWeather: ImportantWeatherEntity)
    fun getImportantWeatherByKey(locationKey: String): Flow<ImportantWeatherEntity?>
    suspend fun deleteCityForecastByKey(locationKey: String)
    fun getCurrentConditionByKey(locationKey: String): Flow<CurrentConditionEntity?>
}