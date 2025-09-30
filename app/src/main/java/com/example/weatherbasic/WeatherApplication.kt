package com.example.weatherbasic

import android.app.Application
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import androidx.work.WorkManager
import com.example.weatherbasic.background.WorkScheduler
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

@HiltAndroidApp
class WeatherApplication : Application(), Configuration.Provider {
    @Inject lateinit var workerFactory: HiltWorkerFactory

    override fun onCreate() {
        super.onCreate()
        Log.d("WeatherApplication", "onCreate - workerFactoryInjected=${::workerFactory.isInitialized}")

        // Try to get WorkManager instance; if not initialized, initialize with our config
        try {
            WorkManager.getInstance(this)
            Log.d("WeatherApplication", "WorkManager already initialized by system/provider")
        } catch (ise: IllegalStateException) {
            Log.d("WeatherApplication", "Initializing WorkManager with HiltWorkerFactory")
            WorkManager.initialize(this, workManagerConfiguration)
        }
    }
    override val workManagerConfiguration: Configuration by lazy {
        Log.d("WeatherApplication", "Providing WorkManager configuration with workerFactory=$workerFactory")
        Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .setMinimumLoggingLevel(Log.DEBUG)
            .build()
    }
}