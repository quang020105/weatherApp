package com.example.weatherbasic.ui.manage

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.weatherbasic.data.source.remote.mapper.toCityWeather
import com.example.weatherbasic.data.source.repository.LocalRepository
import com.example.weatherbasic.data.source.repository.WeatherRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@HiltViewModel
class LocationManageViewModel @Inject constructor(
    private val weatherRepo: WeatherRepository,
    private val localRepo: LocalRepository
) : ViewModel() {
    val weatherCityLiveData = localRepo.getAllCityWithWeatherFlow().map { list ->
        list.map { it?.toCityWeather() }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        .asLiveData()

//    fun updateCityUpdateAt(locationKey: String, updateAt: Long) {
//        viewModelScope.launch {
//            localRepo.
//        }
//    }

    private var _isSelectionMode: MutableLiveData<Boolean> = MutableLiveData(false)
    val isSelectionMode: LiveData<Boolean> = _isSelectionMode

    private var _selectedIds: MutableLiveData<MutableSet<String>> = MutableLiveData(mutableSetOf())
    val selectedIds: LiveData<MutableSet<String>> = _selectedIds


    //xử lý giữ lâu
    fun enterSelection(id: String) {
        _isSelectionMode.value = true
        toggleSelection(id)
    }

    //giữ lâu 1 item
    fun toggleSelection(id: String) {
        val set = _selectedIds.value ?: mutableSetOf()
        if (set.contains(id)) set.remove(id) else set.add(id)
        _isSelectionMode.value = set.isNotEmpty()
    }

    //chọn tất cả
    fun selectAll(isSelectAllChecked: Boolean) {
        val allIds = weatherCityLiveData.value?.map { it?.locationKey ?: "" }?.toMutableSet()
            ?: mutableSetOf()
        if(isSelectAllChecked)
            _selectedIds.value = allIds
        else
            _selectedIds.value = mutableSetOf()
    }

    //xóa các thành phố đã chọn
    suspend fun deleteSelectedCities(): List<String?> {
        val selectedIds = _selectedIds.value
        if(selectedIds.isNullOrEmpty()) return emptyList()
        withContext(Dispatchers.IO){
            selectedIds.map { key ->
                localRepo.deleteCityForecastByKey(key)
            }
        }
        clearSelection()
        return selectedIds.toList()
    }

    //clear dữ liệu livedata
    private fun clearSelection(){
        _selectedIds.value = mutableSetOf()
        _isSelectionMode.value = false
    }
}