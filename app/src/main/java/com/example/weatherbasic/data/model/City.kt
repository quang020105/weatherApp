package com.example.weatherbasic.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "city")
data class City(
    @PrimaryKey
    val locationKey: String,
    val name: String,
    val country: String,
    var isFavorite: Boolean = true,
    val updateAt: Long = System.currentTimeMillis(),
)
