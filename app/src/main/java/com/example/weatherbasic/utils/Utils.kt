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
}