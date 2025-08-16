package com.example.weatherbasic.binding

import com.example.weatherbasic.data.model.HourlyItem

interface OnHourlyItemClickListener {
    fun onClick(hourlyItem: HourlyItem)
}