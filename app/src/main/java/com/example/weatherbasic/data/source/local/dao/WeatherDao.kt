package com.example.weatherbasic.data.source.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.weatherbasic.data.model.CityWithWeather
import com.example.weatherbasic.data.source.local.entity.DailyEntity
import com.example.weatherbasic.data.source.local.entity.HourlyEntity
import com.example.weatherbasic.data.source.local.entity.ImportantWeatherEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface WeatherDao {
    @Query("DELETE FROM hourly_forecast WHERE locationKey = :locationKey ")
    suspend fun deleteHourlyByKey(locationKey: String)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHourlies(hourlyEntity: List<HourlyEntity>)
    @Query("SELECT * FROM hourly_forecast WHERE locationKey = :locationKey")
    fun getHourlyByKey(locationKey: String): Flow<List<HourlyEntity>>

    @Query("DELETE FROM daily_forecast WHERE locationKey = :locationKey")
    suspend fun deleteDailyByKey(locationKey: String)
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailies(dailyEntity: List<DailyEntity>)
    @Query("SELECT * FROM daily_forecast WHERE locationKey = :locationKey")
    fun getDailyByKey(locationKey: String): Flow<List<DailyEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertImportantWeather(iptWeather: ImportantWeatherEntity)
    @Query("SELECT * FROM important_weather WHERE locationKey = :locationKey")
    fun getImportantWeatherByKey(locationKey: String): Flow<ImportantWeatherEntity?>

    @Transaction
    @Query("SELECT * FROM city ORDER BY isFavorite DESC")
    fun getAllCityWithWeatherFlow() : Flow<List<CityWithWeather?>>

    @Query("SELECT * FROM city WHERE locationKey = :locationKey")
    fun getCityWithWeatherByKey(locationKey: String): Flow<CityWithWeather?>
}