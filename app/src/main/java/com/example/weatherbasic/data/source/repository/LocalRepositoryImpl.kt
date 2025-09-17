package com.example.weatherbasic.data.source.repository

import com.example.weatherbasic.data.model.CityWithWeather
import com.example.weatherbasic.data.source.DataSource
import com.example.weatherbasic.data.source.local.entity.CityEntity
import com.example.weatherbasic.data.source.local.entity.CurrentConditionEntity
import com.example.weatherbasic.data.source.local.entity.DailyEntity
import com.example.weatherbasic.data.source.local.entity.HourlyEntity
import com.example.weatherbasic.data.source.local.entity.ImportantWeatherEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class LocalRepositoryImpl @Inject constructor(
    private val localDS: DataSource.LocalDataSource
): LocalRepository {
    override suspend fun insertCity(cityEntity: CityEntity) {
        localDS.insertCity(cityEntity)
    }

    override fun getAllCitiesFlow(): Flow<List<CityEntity>> {
        return localDS.getAllCitiesFlow()
    }

    override fun getAllCityWithWeatherFlow(): Flow<List<CityWithWeather?>> {
        return localDS.getAllCityWithWeatherFlow()
    }

    override fun getCityWithWeatherByKey(locationKey: String): Flow<CityWithWeather?> {
        return localDS.getCityWithWeatherByKey(locationKey)
    }

    override fun getDailyByKey(locationKey: String): Flow<List<DailyEntity>> {
        return localDS.getDailyByKey(locationKey)
    }

    override fun getHourlyByKey(locationKey: String): Flow<List<HourlyEntity>> {
        return localDS.getHourlyByKey(locationKey)
    }

    override suspend fun insertImportantWeather(iptWeather: ImportantWeatherEntity) {
        localDS.insertImportantWeather(iptWeather)
    }

    override fun getImportantWeatherByKey(locationKey: String): Flow<ImportantWeatherEntity?> {
        return localDS.getImportantWeatherByKey(locationKey)
    }

    override suspend fun deleteCityForecastByKey(locationKey: String) {
        localDS.deleteCityForecastByKey(locationKey)
    }

    override fun getCurrentConditionByKey(locationKey: String): Flow<CurrentConditionEntity?> {
        return localDS.getCurrentConditionByKey(locationKey)
    }
}