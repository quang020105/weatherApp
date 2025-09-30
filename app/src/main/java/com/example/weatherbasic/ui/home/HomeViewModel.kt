package com.example.weatherbasic.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.weatherbasic.data.DataStoreManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val dataStore: DataStoreManager
) : ViewModel() {
    //private val _notificationStatus = MutableLiveData(false)
    //val notificationStatus: LiveData<Boolean> = _notificationStatus

//    fun setNotificationStatus(status: Boolean) {
//        _notificationStatus.value = status
//    }

    val notificationStatus = dataStore.getNotificationStatusFlow().asLiveData()

    fun toggleNotification(){
        viewModelScope.launch {
            val currentStatus = dataStore.getNotificationStatusFlow().first()
            dataStore.saveNotificationStatus(!currentStatus)
        }
    }

    suspend fun getNotificationEnabledOnce(): Boolean {
        return dataStore.getNotificationStatusFlow().first()
    }

    fun setNotificationStatus(status: Boolean) {
        viewModelScope.launch {
            dataStore.saveNotificationStatus(status)
        }
    }
}