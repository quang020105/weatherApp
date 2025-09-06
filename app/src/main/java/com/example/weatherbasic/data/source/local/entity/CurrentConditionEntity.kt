package com.example.weatherbasic.data.source.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "current_condition")
data class CurrentConditionEntity(
    @PrimaryKey val locationKey: String,
    val tempC: Double?,
    val weatherLabel: String?,
    val observationTime: Long,
    val isDayTime: Boolean
)
