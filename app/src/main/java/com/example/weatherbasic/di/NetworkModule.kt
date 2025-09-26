package com.example.weatherbasic.di

import android.content.Context
import com.example.weatherbasic.BuildConfig
import com.example.weatherbasic.data.DataStoreManager
import com.example.weatherbasic.data.source.DataSource
import com.example.weatherbasic.data.source.remote.ApiKeyInterceptor
import com.example.weatherbasic.data.source.remote.api.CurrentConditionApi
import com.example.weatherbasic.data.source.remote.api.LocationApi
import com.example.weatherbasic.data.source.remote.api.WeatherAiApi
import com.example.weatherbasic.data.source.remote.api.WeatherDailyApi
import com.example.weatherbasic.data.source.remote.api.WeatherHourApi
import com.example.weatherbasic.data.source.repository.WeatherRepository
import com.example.weatherbasic.data.source.repository.WeatherRepositoryImpl
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import javax.inject.Named
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    @Provides @Singleton
    fun provideLogging(): HttpLoggingInterceptor {
        val l = HttpLoggingInterceptor()
        l.level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY
        else HttpLoggingInterceptor.Level.NONE
        return l
    }

    @Provides @Singleton
    fun provideApiKeyInterceptor(): ApiKeyInterceptor =
        ApiKeyInterceptor(BuildConfig.ACCUWEATHER_API_KEY)

//    @Provides @Singleton
//    fun provideOkHttp(logging: HttpLoggingInterceptor): OkHttpClient =
//        OkHttpClient.Builder()
//            .addInterceptor(logging)
//            .build()

    @Provides @Singleton
    fun provideOkHttp(
        apiKeyInterceptor: ApiKeyInterceptor,
        logging: HttpLoggingInterceptor
    ): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor(apiKeyInterceptor)
            .addInterceptor(logging)
            .connectTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
            .readTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
            .writeTimeout(30, java.util.concurrent.TimeUnit.SECONDS)
            .build()

    @Provides @Singleton
    fun provideMoshi():Moshi =
        Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()


    //@Named() phân biệt dùng retrofit nào
    @Provides @Singleton @Named("weather")
    fun provideRetrofit(ok: OkHttpClient, moshi: Moshi): Retrofit =
        Retrofit.Builder()
            .baseUrl(BuildConfig.WEATHER_12h_URL)
            .client(ok)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()


    @Provides @Singleton
    fun provideWeatherHourApi(@Named("weather") retrofit: Retrofit): WeatherHourApi =
        retrofit.create(WeatherHourApi::class.java)

    @Provides @Singleton
    fun provideLocationApi(@Named("weather") retrofit: Retrofit): LocationApi =
        retrofit.create(LocationApi::class.java)

    @Provides @Singleton
    fun provideWeatherDailyApi(@Named("weather") retrofit: Retrofit): WeatherDailyApi =
        retrofit.create(WeatherDailyApi::class.java)

    @Provides @Singleton
    fun provideCurrentConditionApi(@Named("weather") retrofit: Retrofit): CurrentConditionApi =
        retrofit.create(CurrentConditionApi::class.java)

    //tạo OkHttpClient riêng cho backend gọi AI
    @Provides @Singleton @Named("weatherApi")
    fun provideWeatherAiRetrofit(ok: OkHttpClient, moshi: Moshi): Retrofit =
        Retrofit.Builder()
            .baseUrl(BuildConfig.WEATHER_AI_BASE_URL)
            .client(ok)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()

    @Provides @Singleton
    fun provideWeatherAiApi(@Named("weatherApi") retrofit: Retrofit): WeatherAiApi =
        retrofit.create(WeatherAiApi::class.java)
}