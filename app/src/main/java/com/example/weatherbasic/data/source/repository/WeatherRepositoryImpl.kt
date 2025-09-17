package com.example.weatherbasic.data.source.repository

import android.annotation.SuppressLint
import android.content.Context
import android.util.Log
import com.example.weatherbasic.data.source.local.entity.CityEntity
import com.example.weatherbasic.data.source.local.entity.HourlyEntity
import com.example.weatherbasic.data.source.DataSource
import com.example.weatherbasic.data.source.local.entity.CurrentConditionEntity
import com.example.weatherbasic.data.source.remote.Resource
import com.example.weatherbasic.data.source.remote.api.CurrentConditionApi
import com.example.weatherbasic.data.source.remote.api.LocationApi
import com.example.weatherbasic.data.source.remote.api.WeatherDailyApi
import com.example.weatherbasic.data.source.remote.api.WeatherHourApi
import com.example.weatherbasic.data.source.remote.mapper.toCityItem
import com.example.weatherbasic.data.source.remote.mapper.toCurrentCondition
import com.example.weatherbasic.data.source.remote.mapper.toDailyItem
import com.example.weatherbasic.data.source.remote.mapper.toHourlyItem
import com.example.weatherbasic.data.source.remote.mapper.toImportantWeather
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.withContext
import javax.inject.Inject

class WeatherRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val hourlyApi: WeatherHourApi,
    private val dailyApi: WeatherDailyApi,
    private val locationApi: LocationApi,
    private val currentConApi: CurrentConditionApi,
    private val localDS: DataSource.LocalDataSource
) : WeatherRepository {
    override fun searchCities(query: String, language: String): Flow<Resource<List<CityEntity>>> = flow {
        emit(Resource.Loading)
        try {
            val res = locationApi.searchCities(query, language)
            if(res.isSuccessful){
                val data = res.body() ?: emptyList()
                val cities = data.map { it.toCityItem() }
                emit(Resource.Success(cities))
            } else {
                emit(Resource.Error(res.message()))
            }
        } catch (e: Exception){
            emit(Resource.Error(e.message ?: "Unknown error"))
        }
    }.flowOn(Dispatchers.IO)

    override fun getLocationKeyByLatLon(lat: Double, lon: Double): Flow<Resource<String?>> = flow {
        emit(Resource.Loading)
        val query = "$lat,$lon"
        try {
            val res = locationApi.getLocationKeyByLatLon(query)
            if(res.isSuccessful){
                val data = res.body()
                val locationKey = data?.toCityItem()?.locationKey ?: ""
                emit(Resource.Success(locationKey))
            } else {
                emit(Resource.Error(res.message()))
            }
        } catch (e: Exception){
            emit(Resource.Error(e.message ?: "Unknown error"))
        }
    }

    override fun getLocationByKey(locationKey: String): Flow<CityEntity> = flow {
        val fakeCity = CityEntity("", "", "", false, 0)
        try{
            val res = locationApi.getLocationByKey(key = locationKey)
            if(res.isSuccessful){
                val data = res.body()
                val cityEntity = data?.toCityItem() ?: fakeCity
                emit(cityEntity)
            } else {
                emit(fakeCity)
            }
        } catch (e: Exception){
            Log.d("getLocationByKey", e.message ?: "Unknown error")
        }
    }

    override fun hourlyWeatherFlow(locationKey: String): Flow<Resource<List<HourlyEntity>>> = flow {
        emit(Resource.Loading)
        try {
            val res = hourlyApi.getHourly(locationKey)
            if (res.isSuccessful) {
                val data = res.body() ?: emptyList()
                val hourlyItems = data.map { it.toHourlyItem(context, locationKey) }
                emit(Resource.Success(hourlyItems))
            } else {
                emit(Resource.Error(res.message()))
            }
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Unknown error"))
        }
    }.flowOn(Dispatchers.IO)

    override fun dailyWeatherFlow(
        day: String,
        locationKey: String,
    ): Flow<Resource<List<HourlyEntity>>> {
        TODO("Not yet implemented")
    }

    override fun getCurrentCondition(locationKey: String): Flow<Resource<CurrentConditionEntity>> = flow {
        emit(Resource.Loading)
        try{
            val currentConRes = currentConApi.getCurrentCondition(locationKey = locationKey)
            if(currentConRes.isSuccessful){
                val data = currentConRes.body().orEmpty()
                val currentCondition = data.first().toCurrentCondition(locationKey)
                emit(Resource.Success(currentCondition))
            } else {
                emit(Resource.Error(currentConRes.message()))
            }
        } catch (e: Exception){
            emit(Resource.Error(e.message ?: "Unknown error"))
        }
    }

    @SuppressLint("SuspiciousIndentation")
    override suspend fun fetchAndSaveWeatherForCity(locationKey: String, force: Boolean) {
        try {
            withContext(Dispatchers.IO){
                val lastUpdate = localDS.getCityLastUpdateAtFlow(locationKey).firstOrNull()
                    if(!force &&  lastUpdate != null && (System.currentTimeMillis() - lastUpdate) < MIN_REFRESH_MS){
                        return@withContext
                    }
                //lấy thông tin thành phố qua locationKey và cập nhật vào room
                try {
                    val fakeCity = CityEntity("", "", "", false, 0)
                    val cityRes = locationApi.getLocationByKey(locationKey)
                    if(cityRes.isSuccessful){
                        val data = cityRes.body()
                        val cityEntity = data?.toCityItem() ?: fakeCity
                        localDS.insertCity(cityEntity)
                    } else {
                        localDS.insertCity(fakeCity)
                    }
                }catch (_: Exception){}

                //lấy thời tiết hiện tại từ API và cập nhật vào room
                try{
                    val currentConRes = currentConApi.getCurrentCondition(locationKey = locationKey)
                    if(currentConRes.isSuccessful){
                        val data = currentConRes.body().orEmpty()
                        val currentCondition = data.first().toCurrentCondition(locationKey)
                        localDS.insertCurrentCondition(currentCondition)
                    }
                } catch (_: Exception){ }

                //lấy thời tiết 12h tới từ API và cập nhật vào room
                try{
                    val hourlyRes = hourlyApi.getHourly(locationKey)
                    if(hourlyRes.isSuccessful){
                        val data = hourlyRes.body().orEmpty()
                        val hourlyEntity = data.map { hourly -> hourly.toHourlyItem(context, locationKey) }
                        localDS.replaceHourlies(locationKey, hourlyEntity)
                    }
                } catch(_:Exception){}

                //lấy thời tiết 5day tới từ API và cập nhật vào room
                try {
                    val res = dailyApi.getAllDailyForecast("5", locationKey, true)
                    if(res.isSuccessful){
                        val data = res.body()
                        data?.let{
                            val dailyEntity = data.dailyForecasts.map{daily -> daily.toDailyItem(context, locationKey)}
                            localDS.replaceDailies(locationKey, dailyEntity)
                            //thời tiết quan trọng
                            val iptWeather = data.headline.toImportantWeather(locationKey)
                            localDS.insertImportantWeather(iptWeather)
                        }
                    }
                } catch (_:Exception){}
                //cập nhật thời gian cập nhật dữ liệu thời tiết cho city lần cuối
                localDS.updateCityUpdateAt(locationKey, System.currentTimeMillis())
            }
        } catch (_: Exception){}
    }
    companion object{
        private const val MIN_REFRESH_MS = 5 * 60 * 1000L
    }
}

