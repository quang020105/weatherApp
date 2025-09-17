package com.example.weatherbasic.data.source.local

import com.example.weatherbasic.data.model.CityWithWeather
import com.example.weatherbasic.data.source.local.entity.CityEntity
import com.example.weatherbasic.data.source.DataSource
import com.example.weatherbasic.data.source.local.dao.CityDao
import com.example.weatherbasic.data.source.local.dao.CurrentConditionDao
import com.example.weatherbasic.data.source.local.dao.WeatherDao
import com.example.weatherbasic.data.source.local.entity.CurrentConditionEntity
import com.example.weatherbasic.data.source.local.entity.DailyEntity
import com.example.weatherbasic.data.source.local.entity.HourlyEntity
import com.example.weatherbasic.data.source.local.entity.ImportantWeatherEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class DefaultLocalDataSource @Inject constructor(
    private val weatherDao: WeatherDao,
    private val cityDao: CityDao,
    private val currentConDao: CurrentConditionDao
): DataSource.LocalDataSource, DataSource.RemoteDataSource {
    override suspend fun insertCity(cityEntity: CityEntity) {
        cityDao.insertCity(cityEntity)
    }

    override fun getAllCitiesFlow(): Flow<List<CityEntity>> {
        return cityDao.getAllCitiesFlow()
    }

    override fun getCityLastUpdateAtFlow(locationKey: String): Flow<Long> {
        return cityDao.getCityLastUpdateAtFlow(locationKey)
    }

    override suspend fun insertCurrentCondition(currentConditionEntity: CurrentConditionEntity) {
        currentConDao.insertCurrentCondition(currentConditionEntity)
    }

    override fun getCurrentConditionByKey(locationKey: String): Flow<CurrentConditionEntity?> {
        return currentConDao.getCurrentConditionByKey(locationKey)
    }

    override suspend fun replaceHourlies(locationKey: String, hourlyEntities: List<HourlyEntity>) {
        weatherDao.deleteHourlyByKey(locationKey)
        weatherDao.insertHourlies(hourlyEntities)
    }

    override suspend fun replaceDailies(locationKey: String, dailyEntities: List<DailyEntity>) {
        weatherDao.deleteDailyByKey(locationKey)
        weatherDao.insertDailies(dailyEntities)
    }

    override fun getHourlyByKey(locationKey: String): Flow<List<HourlyEntity>> {
        return weatherDao.getHourlyByKey(locationKey)
    }

    override fun getDailyByKey(locationKey: String): Flow<List<DailyEntity>> {
        return weatherDao.getDailyByKey(locationKey)
    }

    override suspend fun insertImportantWeather(iptWeather: ImportantWeatherEntity) {
        weatherDao.insertImportantWeather(iptWeather)
    }

    override fun getImportantWeatherByKey(locationKey: String): Flow<ImportantWeatherEntity?> {
        return weatherDao.getImportantWeatherByKey(locationKey)
    }

    override suspend fun updateCityUpdateAt(locationKey: String, updateAt: Long) {
        cityDao.updateCityUpdateAt(locationKey, updateAt)
    }

    override fun getAllCityWithWeatherFlow(): Flow<List<CityWithWeather?>> {
        return weatherDao.getAllCityWithWeatherFlow()
    }

    override fun getCityWithWeatherByKey(locationKey: String): Flow<CityWithWeather?> {
        return weatherDao.getCityWithWeatherByKey(locationKey)
    }

    override suspend fun deleteCityForecastByKey(locationKey: String) {
        cityDao.deleteCityByKey(locationKey)
        currentConDao.deleteCurrentConditionByKey(locationKey)
        weatherDao.deleteDailyByKey(locationKey)
        weatherDao.deleteHourlyByKey(locationKey)
    }
}