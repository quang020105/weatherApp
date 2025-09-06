package com.example.weatherbasic.binding

import com.example.weatherbasic.data.source.local.entity.HourlyEntity

interface OnItemHourlyClickListener {
    fun onClick(hourlyEntity: HourlyEntity)
}