package com.example.weatherbasic.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import com.example.weatherbasic.data.source.repository.Repository
import com.example.weatherbasic.data.source.repository.WeatherHourRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class WeatherSharedViewModel @Inject constructor(
    private val remoteRepo: Repository.RemoteRepository,
): ViewModel(){
    val hourlyWeatherFlow = remoteRepo.hourlyWeatherFlow().asLiveData()
}