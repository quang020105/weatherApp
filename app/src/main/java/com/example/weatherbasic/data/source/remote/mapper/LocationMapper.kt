package com.example.weatherbasic.data.source.remote.mapper

import com.example.weatherbasic.data.model.City
import com.example.weatherbasic.data.source.remote.dto.LocationDto

fun LocationDto.toCityItem(): City{
    val useKey = if(isAlias == true && parentCity?.key != null) parentCity.key else key
    val locationName = localizedName ?: englishName ?: parentCity?.localizedName ?: parentCity?.englishName ?: "Unknown"
    val countryName = country?.localizedName ?: country?.englishName ?: "Unknown"
    return City(
        locationKey = useKey,
        name = locationName,
        country = countryName,
        isFavorite = false,
        updateAt = System.currentTimeMillis()
    )
}