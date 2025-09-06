package com.example.weatherbasic.data.model

import androidx.room.Embedded
import androidx.room.Relation
import com.example.weatherbasic.data.source.local.entity.CityEntity
import com.example.weatherbasic.data.source.local.entity.CurrentConditionEntity
import com.example.weatherbasic.data.source.local.entity.DailyEntity

//gép các bảng để lấy dữ liệu cho CityWeather
data class CityWithWeather(
    @Embedded val cityEntity: CityEntity,

    @Relation(
        parentColumn = "locationKey",
        entityColumn = "locationKey",
        entity = CurrentConditionEntity::class
    )
    val currentConditionEntity: CurrentConditionEntity? = null,

    @Relation(
        parentColumn = "locationKey",
        entityColumn = "locationKey",
        entity = DailyEntity::class
    )
    val dailyEntities: List<DailyEntity> = emptyList(),
)