package com.example.weatherbasic.di

import android.content.Context
import androidx.hilt.work.HiltWorker
import com.example.weatherbasic.data.DataStoreManager
import com.example.weatherbasic.data.source.repository.LocalRepository
import com.example.weatherbasic.data.source.repository.LocalRepositoryImpl
import com.example.weatherbasic.data.source.repository.WeatherRepository
import com.example.weatherbasic.data.source.repository.WeatherRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {
    @Singleton
    @Provides
    fun provideWeatherRepository(whrI: WeatherRepositoryImpl): WeatherRepository = whrI
    @Singleton
    @Provides
    fun provideWeatherRepositoryImpl(lrI: LocalRepositoryImpl): LocalRepository = lrI

    //dataStore module
//    @Singleton
    @Provides
    fun provideDataStore(@ApplicationContext context: Context) = DataStoreManager(context)
}