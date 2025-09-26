package com.example.weatherbasic.data.source.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.weatherbasic.data.source.local.converters.CurrentConditionConverter
import com.example.weatherbasic.data.source.local.entity.CityEntity
import com.example.weatherbasic.data.source.local.entity.DailyEntity
import com.example.weatherbasic.data.source.local.entity.HourlyEntity
import com.example.weatherbasic.data.source.local.dao.CityDao
import com.example.weatherbasic.data.source.local.dao.CurrentConditionDao
import com.example.weatherbasic.data.source.local.dao.WeatherDao
import com.example.weatherbasic.data.source.local.entity.CurrentConditionEntity
import com.example.weatherbasic.data.source.local.entity.ImportantWeatherEntity

@Database(entities = [CityEntity::class, DailyEntity::class, HourlyEntity::class,CurrentConditionEntity::class, ImportantWeatherEntity::class], version = 10, exportSchema = false)
@TypeConverters(CurrentConditionConverter::class)
abstract class WeatherDatabase: RoomDatabase() {
    abstract fun getWeatherDao(): WeatherDao
    abstract fun getCityDao(): CityDao
    abstract fun getCurrentConditionDao(): CurrentConditionDao
}