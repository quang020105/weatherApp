package com.example.weatherbasic.ui

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherbasic.data.source.repository.WeatherRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor() : ViewModel() {
    // true = đang loading → giữ splash
    private val _isLoading = MutableLiveData(true)
    val isLoading: LiveData<Boolean> = _isLoading

    // Biến để đảm bảo chỉ chạy init 1 lần
    private var started = false

    fun startInitialLoad(){
        if (started) return
        started = true
        // Chạy công việc khởi tạo (DB, API, cache,...) trên coroutine
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                try {
                    // xử lý tác vụ load dữ liệu
                    //todo: data loading task processing
                    delay(1000) // giả lập
                    true
                } catch (e: Exception) {
                    false
                }
            }
            _isLoading.postValue(false)
        }
    }
}