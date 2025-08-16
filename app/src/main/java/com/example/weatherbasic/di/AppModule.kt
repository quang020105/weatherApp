package com.example.weatherbasic.di

import com.example.weatherbasic.data.source.repository.Repository
import com.example.weatherbasic.data.source.repository.WeatherHourRepository
import com.example.weatherbasic.data.source.repository.WeatherHourRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun provideWeatherHourRepository(whrI: WeatherHourRepositoryImpl): Repository.RemoteRepository = whrI
}