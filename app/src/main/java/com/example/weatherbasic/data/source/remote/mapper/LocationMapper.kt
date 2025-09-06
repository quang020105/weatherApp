package com.example.weatherbasic.data.source.remote.mapper

import com.example.weatherbasic.data.source.local.entity.CityEntity
import com.example.weatherbasic.data.source.remote.dto.LocationDto

fun LocationDto.toCityItem(): CityEntity {
    val useKey = if(isAlias == true && parentCity?.key != null) parentCity.key else key
    val locationName = localizedName ?: englishName ?: parentCity?.localizedName ?: parentCity?.englishName ?: "Unknown"
    val countryName = country?.localizedName ?: country?.englishName ?: "Unknown"
    return CityEntity(
        locationKey = useKey,
        name = locationName,
        country = countryName,
        isFavorite = false,
        updateAt = System.currentTimeMillis()
    )
}