package com.example.weatherbasic.data.source.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.weatherbasic.data.source.local.entity.CityEntity
import com.example.weatherbasic.data.source.local.entity.DailyEntity
import com.example.weatherbasic.data.source.local.entity.HourlyEntity
import com.example.weatherbasic.data.source.local.dao.CityDao
import com.example.weatherbasic.data.source.local.dao.CurrentConditionDao
import com.example.weatherbasic.data.source.local.dao.WeatherDao
import com.example.weatherbasic.data.source.local.entity.CurrentConditionEntity

@Database(entities = [CityEntity::class, DailyEntity::class, HourlyEntity::class,CurrentConditionEntity::class], version = 7, exportSchema = false)
abstract class WeatherDatabase: RoomDatabase() {
    abstract fun getWeatherDao(): WeatherDao
    abstract fun getCityDao(): CityDao
    abstract fun getCurrentConditionDao(): CurrentConditionDao
}