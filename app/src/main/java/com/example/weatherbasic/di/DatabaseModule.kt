package com.example.weatherbasic.di

import android.content.Context
import androidx.room.Room
import com.example.weatherbasic.data.source.DataSource
import com.example.weatherbasic.data.source.local.DefaultLocalDataSource
import com.example.weatherbasic.data.source.local.WeatherDatabase
import com.example.weatherbasic.data.source.local.dao.CityDao
import com.example.weatherbasic.data.source.local.dao.CurrentConditionDao
import com.example.weatherbasic.data.source.local.dao.WeatherDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Suppress("DEPRECATION")
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext appContext: Context): WeatherDatabase {
        return Room.databaseBuilder(
            appContext,
            WeatherDatabase::class.java,
            "weather_database"
        ).fallbackToDestructiveMigration()
            .build()
    }

    @Provides
    fun provideWeatherDao(database: WeatherDatabase): WeatherDao = database.getWeatherDao()
    @Provides
    fun provideCityDao(database: WeatherDatabase): CityDao = database.getCityDao()
    @Provides
    fun provideCurrentConditionDao(database: WeatherDatabase): CurrentConditionDao = database.getCurrentConditionDao()

    @Provides
    @Singleton
    fun provideLocalDataSource(weatherDao: WeatherDao, cityDao: CityDao, currentConDao: CurrentConditionDao): DataSource.LocalDataSource {
        return DefaultLocalDataSource(weatherDao, cityDao, currentConDao)
    }
}