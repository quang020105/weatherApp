package com.example.weatherbasic.data.source.remote.mapper

import com.example.weatherbasic.data.model.CurrentCondition
import com.example.weatherbasic.data.source.local.entity.CurrentConditionEntity
import com.example.weatherbasic.data.source.remote.dto.CurrentConditionDto

fun CurrentConditionDto.toCurrentCondition(locationKey: String): CurrentConditionEntity {
    return CurrentConditionEntity(
        locationKey = locationKey,
        tempC = this.temperature.metric.value,
        weatherLabel = this.weatherText,
        observationTime = this.epochTime,
        isDayTime = this.isDayTime
    )
}