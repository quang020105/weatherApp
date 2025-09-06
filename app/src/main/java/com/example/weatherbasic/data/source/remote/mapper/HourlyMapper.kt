package com.example.weatherbasic.data.source.remote.mapper

import android.annotation.SuppressLint
import android.content.Context
import com.example.weatherbasic.R
import com.example.weatherbasic.data.source.local.entity.HourlyEntity
import com.example.weatherbasic.data.source.remote.dto.HourlyDto
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter
import kotlin.math.roundToInt

@SuppressLint("NewApi", "DiscouragedApi")
fun HourlyDto.toHourlyItem(context: Context,locationKey: String): HourlyEntity {
    //convert dữ liệu date sang giờ
    val odt = try {
        OffsetDateTime.parse(this.dateTime)
    } catch(e: Exception){
        null
    }
    val timeLabel = odt?.format(DateTimeFormatter.ofPattern("HH:mm")) ?: run {
        val instant = java.time.Instant.ofEpochSecond(this.epochDateTime)
        java.time.ZoneId.systemDefault().let { z ->
            java.time.ZonedDateTime.ofInstant(instant, z).format(DateTimeFormatter.ofPattern("HH:mm"))
        }
    }
    //convert độ F -> độ C
    val f = this.temperature.value
    val c = (f - 32) * 5f / 9f
    val tempC = c.roundToInt()

    //convert iconName sang drawable
    val code = this.weatherIcon
    val resourceName = "ic_weather_$code"
    val resId = context.resources.getIdentifier(resourceName, "drawable", context.packageName)
        .takeIf{it != 0} ?: R.drawable.ic_sunny

    return HourlyEntity(
        locationKey = locationKey,
        timeLabel = timeLabel,
        temp = tempC.toFloat(),
        probRain = this.precipitationProbability,
        iconTemp = resId,
        iconPhrase = this.iconPhrase
    )
}