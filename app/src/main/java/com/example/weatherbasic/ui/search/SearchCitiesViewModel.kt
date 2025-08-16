package com.example.weatherbasic.ui.search

import android.util.Log
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asFlow
import androidx.lifecycle.viewModelScope
import com.example.weatherbasic.data.model.City
import com.example.weatherbasic.data.source.remote.Resource
import com.example.weatherbasic.data.source.repository.Repository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
@HiltViewModel
class SearchCitiesViewModel @Inject constructor(
    private val remoteRepo: Repository.RemoteRepository
) : ViewModel(){
    // two-way data binding target (LiveData hỗ trợ two-way)
    val query = MutableLiveData<String>("")

    private val _result = MutableLiveData<List<City>>(emptyList())
    val result: MutableLiveData<List<City>> = _result

    private val _loading = MutableLiveData(false)
    val loading: MutableLiveData<Boolean> = _loading

    private val _error = MutableLiveData<String?>(null)
    val error: MutableLiveData<String?> = _error

    init {
        // chuyển LiveData -> Flow để debounce và gọi repo (flatMapLatest)
        viewModelScope.launch {
            query.asFlow()
                .debounce(300) // chờ 300ms nếu user không nhập tiếp thì mới gọi api
                .map { it.trim() } //xóa khoảng trắng đầu và cuối
                .distinctUntilChanged() //nếu map xong vẫn giống giá trị cũ thì loại bỏ,tránh gọi lại api
                .onEach { q ->
                    // debug log: mỗi khi một giá trị query đi qua pipeline
                    Log.d("result", "debounced query='$q'")
                }
                .flatMapLatest { q ->
                    if (q.isBlank()){
                        flowOf(Resource.Success(emptyList()))
                    } else {
                        remoteRepo.searchCities(q,"en-us")
                    }
                }
                .flowOn(Dispatchers.IO)
                .collect{ resource ->
                    when(resource){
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
        }
    }
}