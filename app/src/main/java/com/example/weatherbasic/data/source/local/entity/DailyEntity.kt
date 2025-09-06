package com.example.weatherbasic.data.source.local.entity

import androidx.annotation.DrawableRes
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_forecast")
data class DailyEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    var locationKey: String = "", // ngày
    val weekdayLabel: String = "", //thứ
    val fullDate: String, //real date
    val maxTemp: Float,
    val minTemp: Float,
    @DrawableRes val iconTemp: Int,
    val iconPhrase: String?
)
