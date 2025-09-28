package com.example.weatherbasic.ui.search

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asFlow
import androidx.lifecycle.viewModelScope
import com.example.weatherbasic.data.source.local.entity.CityEntity
import com.example.weatherbasic.data.source.remote.Resource
import com.example.weatherbasic.data.source.repository.LocalRepository
import com.example.weatherbasic.data.source.repository.WeatherRepository
import com.example.weatherbasic.di.AppScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
@HiltViewModel
class SearchCitiesViewModel @Inject constructor(
    private val weatherRepo: WeatherRepository,
    private val localRepo: LocalRepository,
    @AppScope private val appScope: CoroutineScope
) : ViewModel() {
    // two-way data binding target (LiveData hỗ trợ two-way)
    val query = MutableLiveData<String>("")

    private val _result = MutableLiveData<List<CityEntity>>(emptyList())
    val result: MutableLiveData<List<CityEntity>> = _result

    private val _loading = MutableLiveData(false)
    val loading: MutableLiveData<Boolean> = _loading

    private val _error = MutableLiveData<String?>(null)
    val error: MutableLiveData<String?> = _error

    init {
        //lấy locationKey các thành phố lưu trong room
        val saveKeyFlow = localRepo.getAllCitiesFlow()
            .map { it.map { city -> city.locationKey }.toSet() }
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptySet()) //chuyển thành stateFlow

        //lấy kết quả tìm kiếm từ remoteRepo
        val searchFlow = query.asFlow()
            .debounce(1500) // chờ 300ms nếu user không nhập tiếp thì mới gọi api
            .map { it.trim() } //xóa khoảng trắng đầu và cuối
            .distinctUntilChanged() //nếu map xong vẫn giống giá trị cũ thì loại bỏ,tránh gọi lại api
            .flatMapLatest { q ->
                if (q.isBlank()) {
                    flowOf(Resource.Success(emptyList()))
                } else {
                    weatherRepo.searchCities(q, "en-us")
                }
            }
            .flowOn(Dispatchers.IO)

        // Khi savedKeysFlow,search thay đổi, combine(searchFlow, savedKeysFlow) sẽ chạy lại
        // gán iSaved = true cho những thành phố đã lưu trước đó để cập nhật lên UI
        combine(searchFlow, saveKeyFlow) { res, savedKeys ->
            when (res) {
                is Resource.Loading -> Resource.Loading
                is Resource.Success ->
                    Resource.Success(
                        res.data.map { city -> city.copy(isSaved = savedKeys.contains(city.locationKey)) })

                is Resource.Error -> Resource.Error(res.message)
            }
        }.flowOn(Dispatchers.IO)
            .onEach { resource ->
                //xứ lý cập nhật cho livedata từ resource tra về từ combine
                when (resource) {
                    is Resource.Loading -> {
                        _loading.postValue(true)
                        _error.postValue(null)
                        _result.postValue(emptyList())
                        Log.d("result", "Loading")
                    }

                    is Resource.Success -> {
                        _result.postValue(resource.data)
                        _error.postValue(null)
                        _loading.postValue(false)
                        Log.d("result", "${resource.data}")
                    }

                    is Resource.Error -> {
                        _error.postValue(resource.message)
                        _loading.postValue(false)
                        _result.postValue(emptyList())
                        Log.d("result", resource.message)
                    }
                }
            }
            .launchIn(viewModelScope)
    }

    fun addNewCity(cityEntity: CityEntity){
//        viewModelScope.launch {
//            //localRepo.insertCity(cityEntity)
//            //fetch weather in background
//            viewModelScope.launch(Dispatchers.IO) {
//                weatherRepo.fetchAndSaveWeatherForCity(locationKey = cityEntity.locationKey, force = true)
//            }
//        }

        //chạy trong appScope để khi viewModel bị huỷ vẫn chạy tiếp đến khi hoàn thành
        appScope.launch {
            try{
                weatherRepo.fetchAndSaveWeatherForCity(locationKey = cityEntity.locationKey, force = true)
            } catch (e: Exception){
                Log.e("SearchCitiesViewModel", "Error fetching weather for city ${cityEntity.locationKey}: ${e.message}")
            }
        }
    }
}