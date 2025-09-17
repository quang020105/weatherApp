package com.example.weatherbasic.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.weatherbasic.R
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class NotificationHelper @Inject constructor(
    @ApplicationContext private val context: Context,
){
    companion object {
        const val CHANNEL_ID = "weather_alert_channel"
        const val CHANNEL_NAME = "Weather Alerts"
        const val NOTIFICATION_ID_SEVERE = 1001
    }

    init {
        createNotificationChannelIfNeeded()
    }

    private fun createNotificationChannelIfNeeded() {
        if(Build.VERSION.SDK_INT >= Build.VERSION_CODES.O){
            val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Thông báo thời tiết quan trọng"
            }
            nm.createNotificationChannel(channel)
        }
    }


    fun showSevereWeatherNotification(
        messageLocation: String,
        messageTemp: String,
        messageDesc: String,
        pendingIntent: PendingIntent? = null
    ){
        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_weather_alert)
            .setContentTitle("Weather Basic")
            .setContentText(messageLocation)
            .setSubText("$messageTemp · $messageDesc")
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)


        //xử lý khi click thông báo
        pendingIntent?.let {
            builder.setContentIntent(it)
        }

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(NOTIFICATION_ID_SEVERE + (System.currentTimeMillis() % 1000).toInt(), builder.build())
    }
}