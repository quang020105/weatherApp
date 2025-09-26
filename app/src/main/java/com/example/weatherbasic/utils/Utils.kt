@file:Suppress("WHEN_ENUM_CAN_BE_NULL_IN_JAVA")

package com.example.weatherbasic.utils

import android.os.Build
import androidx.annotation.RequiresApi
import com.example.weatherbasic.R
import java.time.DayOfWeek
import java.time.OffsetDateTime
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter

object Utils {
    @JvmStatic  // thêm để có thể gọi được trong xml
    @RequiresApi(Build.VERSION_CODES.O)
    fun parseIsoToWeekday(iso: String): String {
        val odt = OffsetDateTime.parse(iso)
        val dayOfWeek = when(odt.dayOfWeek){
            DayOfWeek.MONDAY   -> "Thứ Hai"
            DayOfWeek.TUESDAY  -> "Thứ Ba"
            DayOfWeek.WEDNESDAY-> "Thứ Tư"
            DayOfWeek.THURSDAY -> "Thứ Năm"
            DayOfWeek.FRIDAY   -> "Thứ Sáu"
            DayOfWeek.SATURDAY -> "Thứ Bảy"
            DayOfWeek.SUNDAY   -> "Chủ Nhật"
        }
        return dayOfWeek
    }

    @RequiresApi(Build.VERSION_CODES.O)
    @JvmStatic
    fun formatVietnameseDate(iso: String): String {
        val zonedDateTime = ZonedDateTime.parse(iso, DateTimeFormatter.ISO_OFFSET_DATE_TIME)
        val dayOfWeek = parseIsoToWeekday(iso)
        val dayOffMonth = zonedDateTime.dayOfMonth
        val month = zonedDateTime.monthValue
        val year = zonedDateTime.year
        return "$dayOfWeek, ngày $dayOffMonth tháng $month, $year"
    }

    @JvmStatic
    fun mapCategoryWeatherToIcon(category: String?): Int {
        return if(category == null) {
            R.drawable.ic_warning
        } else {
            when(category){
                "rain" -> R.drawable.ic_rain
                "sunny" -> R.drawable.ic_sunny
                "flood" -> R.drawable.ic_flood
                "hail" -> R.drawable.ic_hail
                else -> R.drawable.ic_warning
            }
        }
    }

    @JvmStatic
    fun mapRecommendationFromIntToString(priority: Int): String {
        return when(priority){
            1 -> "Rất thấp"
            2 -> "Thấp"
            3 -> "Trung bình"
            4 -> "Cao"
            5 -> "Rất cao"
            else -> "Không xác định"
        }
    }

    fun mapIconNameToDrawable(iconName: String): Int {
        return when(iconName){
            "umbrella" -> R.drawable.ic_umbrella
            "rain" -> R.drawable.ic_rain_pro
            "shower" -> R.drawable.ic_shower
            "drizzle" -> R.drawable.ic_drizzle
            "flood" -> R.drawable.ic_flood
            "thunder" -> R.drawable.ic_thunder
            "storm" -> R.drawable.ic_storm
            "snow" -> R.drawable.ic_snow
            "hail" -> R.drawable.ic_hail
            "sunny" -> R.drawable.ic_sunny
            "cloud" -> R.drawable.ic_cloud
            "fog" -> R.drawable.ic_fog
            "wind" -> R.drawable.ic_wind
            "thermometer" -> R.drawable.ic_thermometer
            "cold" -> R.drawable.ic_cold
            "warm" -> R.drawable.ic_warm
            "jacket" -> R.drawable.ic_jacket
            "coat" -> R.drawable.ic_coat
            "boots" -> R.drawable.ic_boots
            "hat" -> R.drawable.ic_hat
            "sunglasses" -> R.drawable.ic_sunglasses
            "umbrella_beach" -> R.drawable.ic_umbrella_beach
            "sunscreen" -> R.drawable.ic_sunscreen
            "water" -> R.drawable.ic_water
            "heater" -> R.drawable.ic_heater
            else -> R.drawable.ic_warning
        }
    }
}