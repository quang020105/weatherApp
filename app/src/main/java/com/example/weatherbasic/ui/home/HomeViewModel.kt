package com.example.weatherbasic.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor() : ViewModel() {
    private val _notificationStatus = MutableLiveData(false)
    val notificationStatus: LiveData<Boolean> = _notificationStatus

    fun setNotificationStatus(status: Boolean) {
        _notificationStatus.value = status
    }
}