package com.example.weatherbasic.ui

import android.os.Looper
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.switchMap
import androidx.lifecycle.viewModelScope
import com.example.weatherbasic.data.DataStoreManager
import com.example.weatherbasic.data.model.CityWeather
import com.example.weatherbasic.data.source.local.entity.CurrentConditionEntity
import com.example.weatherbasic.data.source.local.entity.DailyEntity
import com.example.weatherbasic.data.source.local.entity.HourlyEntity
import com.example.weatherbasic.data.source.local.entity.ImportantWeatherEntity
import com.example.weatherbasic.data.source.remote.Resource
import com.example.weatherbasic.data.source.remote.mapper.toCityWeather
import com.example.weatherbasic.data.source.repository.LocalRepository
import com.example.weatherbasic.data.source.repository.WeatherRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class WeatherSharedViewModel @Inject constructor(
    private val remoteRepo: WeatherRepository,
    private val localRepo: LocalRepository,
    private val dataStoreManager: DataStoreManager
) : ViewModel() {
    //val hourlyWeatherFlow = remoteRepo.hourlyWeatherFlow("349727").asLiveData()
    private var _selectedKey: MutableLiveData<String?> = MutableLiveData()
    val selectedKey: LiveData<String?> = _selectedKey

//    init {
//        viewModelScope.launch(Dispatchers.IO) {
//            dataStoreManager.clearAll()
//        }
//    }

    var dailyWeatherFlow: LiveData<List<DailyEntity>> = _selectedKey.switchMap { key ->
        if (key.isNullOrEmpty()) {
            MutableLiveData(emptyList())
        } else {
            localRepo.getDailyByKey(key).asLiveData()
        }
    }

    var hourlyWeatherFlow: LiveData<List<HourlyEntity>> = _selectedKey.switchMap { key ->
        if (key.isNullOrEmpty()) {
            MutableLiveData(emptyList())
        } else {
            localRepo.getHourlyByKey(key).asLiveData()
        }
    }

    var cityWeatherFlow: LiveData<CityWeather?> = _selectedKey.switchMap { key ->
        if (key.isNullOrEmpty()) {
            MutableLiveData(CityWeather())
        } else {
            localRepo.getCityWithWeatherByKey(key)
                .map { cityWithWeather -> cityWithWeather?.toCityWeather() }.asLiveData()
        }
    }

    val currentConditionFlow: LiveData<CurrentConditionEntity?> = _selectedKey.switchMap { key ->
        if (key.isNullOrEmpty()) {
            MutableLiveData(CurrentConditionEntity())
        } else {
            localRepo.getCurrentConditionByKey(key).asLiveData()
        }
    }

    val importantWeatherFlow: LiveData<ImportantWeatherEntity?> = _selectedKey.switchMap { key ->
        if(key.isNullOrEmpty()){
            MutableLiveData(ImportantWeatherEntity())
        } else {
            localRepo.getImportantWeatherByKey(key).asLiveData()
        }
    }

//    init {
//        viewModelScope.launch {
//            val lastSelectedKey = dataStoreManager.getLastSelectedKeyFlow().firstOrNull()
//            Log.d("lastKey", lastSelectedKey.toString())
//            if (!lastSelectedKey.isNullOrEmpty()) {
//                setSelectedByKey(lastSelectedKey)
//            } else {
//                //xử lý lấy key theo định vị
//            }
//        }
//    }

    fun setSelectedByKey(key: String, fetchIfNeed: Boolean = false) {
        Log.d("lastKey", "key: $key")
        //nếu gọi từ main thread thì setValue, ngược lại postValue
        if (Looper.myLooper() == Looper.getMainLooper()) {
            _selectedKey.value = key
        } else {
            _selectedKey.postValue(key)
        }
        Log.d("lastKey", "observer: ${_selectedKey.value}")
        viewModelScope.launch(Dispatchers.IO) {
            if (fetchIfNeed) {
                //force = false không bắt buộc cập nhật nếu dữ liệu còn mới
                remoteRepo.fetchAndSaveWeatherForCity(locationKey = key, force = false)
            }
        }
    }

    fun loadLastSelectedKeyIfEmpty() {
        viewModelScope.launch {
            val lastSelectedKey = dataStoreManager.getLastSelectedKeyFlow().firstOrNull()
            Log.d("lastKey", "keyStore:  ${lastSelectedKey.toString()}")
            if (!lastSelectedKey.isNullOrEmpty()) {
                setSelectedByKey(lastSelectedKey)
            } else {
                _selectedKey.value = null
            }
        }
    }

    //set key vị trí theo gps
    fun setSelectedKeyByLocation(lat: Double, lon: Double, fetchIfNeed: Boolean = true) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                remoteRepo.getLocationKeyByLatLon(lat, lon).collect { res ->
                    when (res) {
                        is Resource.Loading -> {

                            Log.d("loadKeyByLatLon", "loading")
                        }

                        is Resource.Success -> {
                            val locationKey = res.data
                            if (!locationKey.isNullOrBlank()) {
                                setSelectedByKey(key = locationKey, fetchIfNeed = fetchIfNeed)
                            }
                            Log.d("loadKeyByLatLon", "success: $locationKey")
                            return@collect
                        }

                        is Resource.Error -> {
                            Log.d("loadKeyByLatLon", "error: ${res.message}")
                            return@collect
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("loadKeyByLatLon", "Exception when fetching location key", e)
            }
        }
    }

    //xóa key hiện tại trong dataStore và _selectedKey để khi vào lại home sẽ lấy key của thành phố mặc định
    fun clearSelectedKeyAndPersist() {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            _selectedKey.value = null
        } else {
            _selectedKey.postValue(null)
        }

        viewModelScope.launch(Dispatchers.IO) {
            dataStoreManager.clearAll()
        }
    }
}