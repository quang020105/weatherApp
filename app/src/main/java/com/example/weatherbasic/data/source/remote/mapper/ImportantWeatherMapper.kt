package com.example.weatherbasic.data.source.remote.mapper

import com.example.weatherbasic.data.model.ImportantWeather
import com.example.weatherbasic.data.source.local.entity.ImportantWeatherEntity
import com.example.weatherbasic.data.source.remote.dto.Headline

fun Headline.toImportantWeather(locationKey: String): ImportantWeatherEntity {
    return ImportantWeatherEntity(
        locationKey = locationKey,
        severity = this.severity,
        text = this.text,
        category = this.category
    )
}