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
import com.example.weatherbasic.data.source.remote.api.ExplainByLocationRequest
import com.example.weatherbasic.data.source.remote.api.ExplainByLocationResponse
import com.example.weatherbasic.data.source.remote.mapper.toCityWeather
import com.example.weatherbasic.data.source.repository.LocalRepository
import com.example.weatherbasic.data.source.repository.WeatherRepository
import com.example.weatherbasic.ui.home.HomeUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject

@HiltViewModel
class WeatherSharedViewModel @Inject constructor(
    private val remoteRepo: WeatherRepository,
    private val localRepo: LocalRepository,
    private val dataStoreManager: DataStoreManager
) : ViewModel() {
    //giữ trạng thái ui trong home
    private var _homeUiState: MutableLiveData<HomeUiState> = MutableLiveData(HomeUiState.Idle)
    val homeUiState: LiveData<HomeUiState> = _homeUiState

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

    val explainWeatherFlow: LiveData<Resource<ExplainByLocationResponse>> = _selectedKey.switchMap { key ->
        if(key.isNullOrEmpty()){
            MutableLiveData(Resource.Error("Không có key"))
        } else {
            Log.d("testCallAi", "locationKey: ${ExplainByLocationRequest(key)}")
            remoteRepo.getExplainByLocation(ExplainByLocationRequest(key)).asLiveData()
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

    fun setNoCurrentCity(isNoCurrentCity: Boolean){
        if(isNoCurrentCity){
            _homeUiState.value = HomeUiState.NoCurrentCity
        } else {
            _homeUiState.value = HomeUiState.Idle
        }
    }

    fun setSelectedByKey(key: String, fetchIfNeed: Boolean = false, hasCache: Boolean) {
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
                //chuyển sang trạng thái load thời tiết
                _homeUiState.postValue(HomeUiState.LoadingWeather(hasCache))
                //nếu fetch quá 5s thì thông báo lỗi
                val res = withTimeoutOrNull(5_000) {
                    remoteRepo.fetchAndSaveWeatherForCity(locationKey = key, force = false)
                    true
                } ?: false
                if(res){
                    _homeUiState.postValue(HomeUiState.Loaded)
                } else {
                    _homeUiState.postValue(HomeUiState.Error("Cập nhật thời tiết thất bại"))
                }
            }
        }
    }

    fun loadLastSelectedKeyIfEmpty() {
        viewModelScope.launch {
            val lastSelectedKey = dataStoreManager.getLastSelectedKeyFlow().firstOrNull()
            Log.d("lastKey", "keyStore:  ${lastSelectedKey.toString()}")
            if (!lastSelectedKey.isNullOrEmpty()) {
                setSelectedByKey(key = lastSelectedKey, hasCache = true)
            } else {
                _selectedKey.value = null
            }
        }
    }

    //set key vị trí theo gps
    fun setSelectedKeyByLocation(lat: Double, lon: Double, fetchIfNeed: Boolean = true) {
        viewModelScope.launch(Dispatchers.IO) {
            _homeUiState.postValue(HomeUiState.LoadingLocation)
            //cố gắng lấy key trong 5s nếu timeout thì báo lỗi
            val success = withTimeoutOrNull(5_000){
                remoteRepo.getLocationKeyByLatLon(lat, lon).collect { res ->
                    when (res) {
                        is Resource.Loading -> {
                            Log.d("loadKeyByLatLon", "loading")
                        }

                        is Resource.Success -> {
                            val locationKey = res.data
                            if (!locationKey.isNullOrBlank()) {
                                setSelectedByKey(key = locationKey, fetchIfNeed = fetchIfNeed, hasCache = false)
                            }
                            Log.d("loadKeyByLatLon", "success: $locationKey")
                            //lưu key vào dataStore sau khi có vị trí
                            locationKey?.let {
                                dataStoreManager.saveLastSelectedKey(locationKey)
                            }
                            return@collect
                        }

                        is Resource.Error -> {
                            Log.d("loadKeyByLatLon", "error: ${res.message}")
                            _homeUiState.postValue(HomeUiState.Error("Không thể xác định vị trí. Vui lòng kết nối internet và thử lại"))
                            return@collect
                        }
                    }
                }
                true
            } ?: false
            Log.d("loadKeyByLatLon", "success: $success")
            if(!success){
                _homeUiState.postValue(HomeUiState.Error("Không thể lấy vị trí. Vui lòng thử lại"))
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
            ////
            dataStoreManager.clearLastSelectedKey()
        }
    }
}