package com.example.weatherbasic.background

import android.content.Context
import android.util.Log
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

object WorkScheduler {
    private const val UNIQUE_NAME = "weather_sync_periodic"

    //hàm đăng kí lịch làm việc của workManager(mặc định 15 phút/lần)
    fun schedulePeriodicWork(context: Context, intervalMinutes: Long = 15) {
        Log.d("WeatherWorkScheduler", "schedulePeriodicWork() called. intervalMinutes=$intervalMinutes")
        //ràng buộc làm việc khi có kết nối mạng và đủ pin
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .setRequiresBatteryNotLow(true)
            .build()

        //làm việc định kỳ
        val work = PeriodicWorkRequestBuilder<WeatherSyncWorker>(intervalMinutes, TimeUnit.MINUTES)
            .setConstraints(constraints)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15, TimeUnit.SECONDS)
            .build()

        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(
                UNIQUE_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                work
            )
        Log.d("WeatherWorkScheduler", "enqueueUniquePeriodicWork requested: ${work.id}")
    }

    fun cancel(context: Context){
        WorkManager.getInstance(context).cancelUniqueWork(UNIQUE_NAME)
        Log.d("WeatherWorkScheduler", "cancelUniquePeriodicWork requested")
    }
}