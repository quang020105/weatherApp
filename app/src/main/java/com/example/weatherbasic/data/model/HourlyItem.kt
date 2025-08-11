package com.example.weatherbasic.data.model

import androidx.annotation.DrawableRes

data class HourlyItem(
    val timeLabel: String,    // ví dụ "06:00", "07:00", ...
    val temp: Float,
    @DrawableRes val iconTemp: Int
)
