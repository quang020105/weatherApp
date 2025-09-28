package com.example.weatherbasic.ui.assistant

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.switchMap
import com.example.weatherbasic.data.source.remote.Resource
import com.example.weatherbasic.data.source.remote.api.ExplainByLocationRequest
import com.example.weatherbasic.data.source.remote.api.ExplainByLocationResponse
import com.example.weatherbasic.data.source.remote.api.RecommendationsByLocationRequest
import com.example.weatherbasic.data.source.remote.api.RecommendationsByLocationResponse
import com.example.weatherbasic.data.source.repository.WeatherRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class AssistantViewModel @Inject constructor(
    private val remoteRepo: WeatherRepository
): ViewModel() {
    private var _selectedKey: MutableLiveData<String?> = MutableLiveData()
    val selectedKey: LiveData<String?> = _selectedKey

    private var _assUiState: MutableLiveData<AssistantUiState> = MutableLiveData(AssistantUiState.Idle)
    val assUiState: LiveData<AssistantUiState> = _assUiState

    fun setSelectedKey(key: String?){
        _selectedKey.value = key
    }

    val explainWeatherFlow: LiveData<Resource<ExplainByLocationResponse>> = _selectedKey.switchMap { key ->
        if(key.isNullOrEmpty()){
            MutableLiveData(Resource.Error("Không có key"))
        } else {
            Log.d("testCallAiAssistant", "locationKey: ${ExplainByLocationRequest(key)}")
            remoteRepo.getExplainByLocation(ExplainByLocationRequest(key)).asLiveData()
        }
    }

    val recommendationsWeatherFlow: LiveData<Resource<RecommendationsByLocationResponse>> = _selectedKey.switchMap { key ->
        if(key.isNullOrEmpty()){
            MutableLiveData(Resource.Error("Không có key"))
        } else {
            remoteRepo.getRecommendationsByLocation(RecommendationsByLocationRequest(key)).asLiveData()
        }
    }
}