package com.example.weatherbasic.data.source.local.converters

import androidx.room.TypeConverter
import com.example.weatherbasic.data.source.local.entity.UvUnit
import com.example.weatherbasic.data.source.local.entity.Wind
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

class CurrentConditionConverter {
    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
    private val uvAdapter = moshi.adapter(UvUnit::class.java)
    private val windAdapter = moshi.adapter(Wind::class.java)

    @TypeConverter
    fun uvToJson(uv: UvUnit?): String? = uv?.let { uvAdapter.toJson(it) }

    @TypeConverter
    fun uvFromJson(uvJson: String?) : UvUnit? = uvJson?.let{ uvAdapter.fromJson(it)}

    @TypeConverter
    fun windToJson(wind: Wind?): String? = wind?.let { windAdapter.toJson(it) }

    @TypeConverter
    fun windFromJson(json: String?): Wind? = json?.let { windAdapter.fromJson(it) }
}