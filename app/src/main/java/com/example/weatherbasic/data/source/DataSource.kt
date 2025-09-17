package com.example.weatherbasic.data.source

import com.example.weatherbasic.data.model.CityWithWeather
import com.example.weatherbasic.data.source.local.entity.CityEntity
import com.example.weatherbasic.data.source.local.entity.CurrentConditionEntity
import com.example.weatherbasic.data.source.local.entity.DailyEntity
import com.example.weatherbasic.data.source.local.entity.HourlyEntity
import com.example.weatherbasic.data.source.local.entity.ImportantWeatherEntity
import kotlinx.coroutines.flow.Flow

interface DataSource {
    interface LocalDataSource{
        suspend fun insertCity(cityEntity: CityEntity)
        fun getAllCitiesFlow(): Flow<List<CityEntity>>
        fun getCityLastUpdateAtFlow(locationKey: String): Flow<Long>
        suspend fun insertCurrentCondition(currentConditionEntity: CurrentConditionEntity)
        fun getCurrentConditionByKey(locationKey: String): Flow<CurrentConditionEntity?>
        suspend fun replaceHourlies(locationKey: String, hourlyEntities: List<HourlyEntity>)
        suspend fun replaceDailies(locationKey: String, dailyEntities: List<DailyEntity>)
        fun getHourlyByKey(locationKey: String): Flow<List<HourlyEntity>>
        fun getDailyByKey(locationKey: String): Flow<List<DailyEntity>>
        suspend fun insertImportantWeather(iptWeather: ImportantWeatherEntity)
        fun getImportantWeatherByKey(locationKey: String): Flow<ImportantWeatherEntity?>
        suspend fun updateCityUpdateAt(locationKey: String, updateAt: Long)
        fun getAllCityWithWeatherFlow(): Flow<List<CityWithWeather?>>
        fun getCityWithWeatherByKey(locationKey: String): Flow<CityWithWeather?>
        suspend fun deleteCityForecastByKey(locationKey: String)

    }
    interface RemoteDataSource{

    }
}