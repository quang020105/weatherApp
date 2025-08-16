package com.example.weatherbasic.data.model

import androidx.annotation.DrawableRes
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "hourly_forecast")
data class HourlyItem(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    var locationKey: String = "",
    val timeLabel: String,    // ví dụ "06:00", "07:00", ...
    val temp: Float,
    val probRain: Int,
    @DrawableRes val iconTemp: Int,
    val iconPhrase: String?
)
