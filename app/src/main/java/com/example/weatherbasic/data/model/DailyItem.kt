package com.example.weatherbasic.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

@Entity(tableName = "daily_forecast")
data class DailyItem(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    var locationKey: String = "",
    val dayLabel: String, // ngày
    val weekdayLabel: String, //thứ
    val fullDate: LocalDate, //real date
    val maxTemp: Float,
    val minTemp: Float,
    val iconPhrase: String?
)
