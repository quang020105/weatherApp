package com.example.weatherbasic.background

import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.weatherbasic.data.DataStoreManager
import com.example.weatherbasic.data.source.remote.mapper.toCityWeather
import com.example.weatherbasic.data.source.repository.LocalRepository
import com.example.weatherbasic.data.source.repository.WeatherRepository
import com.example.weatherbasic.notification.NotificationHelper
import com.example.weatherbasic.ui.MainActivity
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext

@HiltWorker
class WeatherSyncWorker @AssistedInject constructor(
    @Assisted appContext: Context,
    @Assisted params: WorkerParameters,
    private val repo: WeatherRepository,
    private val localRepo: LocalRepository,
    private val notificationHelper: NotificationHelper,
    private val dataStoreManager: DataStoreManager
): CoroutineWorker(appContext, params) {
    @SuppressLint("RestrictedApi")
//    override suspend fun doWork(): Result {
//        return try{
//            Log.d("WeatherApplication", "doWork START")
//            withContext(Dispatchers.IO){
//                val currentKey = dataStoreManager.getLastSelectedKeyFlow().firstOrNull()
//                //nếu không có key lưu thì dừng
//                if(currentKey.isNullOrEmpty()){
//                    Log.d("WeatherApplication", "No selected key, nothing to do")
//                    Result.success()
//                } else{
//                    try {
//                        Log.d("WeatherApplication", "fetch")
//                        repo.fetchAndSaveWeatherForCity(currentKey, false)
//                        //lấy dữ liệu thời tiết hiện tại mới cập nhật của thành phố hiện tại
//                        //hiển thị thông báo thời tiết cho thành phố đó
//                        val cityWeather = localRepo.getCityWithWeatherByKey(currentKey).first()?.toCityWeather()
//                        cityWeather?.let {
//                            val messageLocation = it.cityName
//                            val messageTemp = "${it.currentTempC}°C"
//                            val messageDesc = it.weatherText
//                            //khởi tạo pending intent
//                            val pendingIntent = createPendingIntentForCity(applicationContext, cityWeather.locationKey)
//                            //show thông báo
//                            notificationHelper.showSevereWeatherNotification(
//                                messageLocation,
//                                messageTemp,
//                                messageDesc,
//                                pendingIntent
//                            )
//                        }
//                    } catch(_: Exception){
//                    }
//                    Result.success()
//                }
//            }
//        } catch (_:Exception){
//            Log.d("WeatherApplication", "doWork : exception")
//            Result.retry()
//        }
//    }
//
//    private fun createPendingIntentForCity(context: Context, cityId: String) : PendingIntent {
//        val intent = Intent(context, MainActivity::class.java).apply {
//            action = Intent.ACTION_VIEW
//            putExtra("cityId", cityId)
//        }
//        return PendingIntent.getActivity(
//            context,
//            cityId.hashCode(),
//            intent,
//            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
//        )
//    }

    override suspend fun doWork(): Result {
        Log.d("WeatherApplication", "doWork START")
        return Result.success()
    }
}