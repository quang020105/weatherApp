package com.example.weatherbasic.data.source.remote.mapper

import com.example.weatherbasic.data.model.CurrentCondition
import com.example.weatherbasic.data.source.local.entity.CurrentConditionEntity
import com.example.weatherbasic.data.source.local.entity.UvUnit
import com.example.weatherbasic.data.source.local.entity.Wind
import com.example.weatherbasic.data.source.remote.dto.CurrentConditionDto

fun CurrentConditionDto.toCurrentCondition(locationKey: String): CurrentConditionEntity {
    return CurrentConditionEntity(
        locationKey = locationKey,
        tempC = this.temperature.metric.value,
        weatherLabel = this.weatherText,
        observationTime = this.epochTime,
        isDayTime = this.isDayTime,
        uv = UvUnit(
            value = this.uvIndex ?: 0,
            text = this.uvIndexText ?: ""
        ),
        humidity = this.relativeHumidity ?: 0,
        wind = Wind(
            speed = this.wind?.speed?.metric?.value ?: 0.0,
            direction = this.wind?.direction?.localized ?: "",
            directionDegree = this.wind?.direction?.degrees ?: 0
        ),
        visibility = this.visibility?.metric?.value ?: 0.0,
        realFeelTempC = this.realFeelTemperature?.metric?.value ?: 0.0,
    )
}