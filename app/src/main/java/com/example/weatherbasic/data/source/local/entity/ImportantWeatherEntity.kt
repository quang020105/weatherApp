package com.example.weatherbasic.data.source.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "important_weather")
data class ImportantWeatherEntity(
    @PrimaryKey
    val locationKey: String = "",
    val severity: Int = 0,
    val text: String? = null,
    val category: String? = null
)