package com.example.weatherbasic.data.source.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "current_condition")
data class CurrentConditionEntity(
    @PrimaryKey val locationKey: String = "",
    val tempC: Double? = null,
    val weatherLabel: String? = null,
    val observationTime: Long = 0,
    val isDayTime: Boolean = true,
    val uv: UvUnit = UvUnit(),
    val humidity: Int = 0,
    val wind: Wind = Wind(),
    val visibility: Double = 0.0,
    val realFeelTempC: Double = 0.0,
)

data class UvUnit(
    val value: Int = 0,
    val text: String = "",
)

data class Wind(
    val speed: Double = 0.0,
    val direction: String = "",
    val directionDegree: Int = 0,
)

