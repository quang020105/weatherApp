package com.example.weatherbasic.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "current_condition")
data class CurrentCondition(
    @PrimaryKey val locationKey: String,
    val tempC: Double?,
    val weatherLabel: String?,
    val observationTime: Long
)
