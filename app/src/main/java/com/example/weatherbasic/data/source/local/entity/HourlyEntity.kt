package com.example.weatherbasic.data.source.local.entity

import androidx.annotation.DrawableRes
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "hourly_forecast")
data class HourlyEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    var locationKey: String = "",
    val timeLabel: String,    // ví dụ "06:00", "07:00", ...
    val temp: Float,
    val probRain: Int,
    @DrawableRes val iconTemp: Int,
    val iconPhrase: String?
)
