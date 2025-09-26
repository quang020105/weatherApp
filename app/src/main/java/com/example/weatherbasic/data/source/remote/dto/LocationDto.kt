package com.example.weatherbasic.data.source.remote.dto

import com.squareup.moshi.Json

data class LocationDto(
    @Json(name = "Key") val key: String,
    @Json(name = "LocalizedName") val localizedName: String?,
    @Json(name = "EnglishName") val englishName: String?,
    @Json(name = "Country") val country: CountryDto?,
    @Json(name = "AdministrativeArea") val administrativeArea: AdministrativeAreaDto?,
    @Json(name = "GeoPosition") val geoPosition: GeoPositionDto?,
    @Json(name = "TimeZone") val timeZone: TimeZoneDto?,
    @Json(name = "IsAlias") val isAlias: Boolean? = false,
    @Json(name = "ParentCity") val parentCity: ParentCityDto?
)

data class CountryDto(
    @Json(name = "ID") val id: String?,
    @Json(name = "LocalizedName") val localizedName: String?,
    @Json(name = "EnglishName") val englishName: String?
)

data class AdministrativeAreaDto(
    @Json(name = "ID") val id: String?,
    @Json(name = "LocalizedName") val localizedName: String?,
    @Json(name = "EnglishName") val englishName: String?,
    @Json(name = "Level") val level: Int
)

data class GeoPositionDto(
    @Json(name = "Latitude") val latitude: Double?,
    @Json(name = "Longitude") val longitude: Double?
)

data class TimeZoneDto(
    @Json(name = "Name") val name: String? // "America/New_York"
)

data class ParentCityDto(
    @Json(name = "Key") val key: String?,
    @Json(name = "LocalizedName") val localizedName: String?,
    @Json(name = "EnglishName") val englishName: String?
)
