package com.example.weatherbasic.data.source.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "city")
data class CityEntity(
    @PrimaryKey
    val locationKey: String,
    val name: String,
    val country: String,
    val administrativeArea: String,
    var isFavorite: Boolean = true,
    var updateAt: Long? = null,
    val isSaved: Boolean = false
)
