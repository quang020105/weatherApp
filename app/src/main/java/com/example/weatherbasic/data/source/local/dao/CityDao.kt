package com.example.weatherbasic.data.source.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.weatherbasic.data.source.local.entity.CityEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CityDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCity(cityEntity: CityEntity)
    @Query("SELECT * FROM city")
    fun getAllCitiesFlow(): Flow<List<CityEntity>>
    @Query("SELECT updateAt FROM city WHERE locationKey = :locationKey ")
    fun getCityLastUpdateAtFlow(locationKey: String): Flow<Long>
    @Query("UPDATE city SET updateAt = :updateAt WHERE locationKey = :locationKey")
    suspend fun updateCityUpdateAt(locationKey: String, updateAt: Long)
    @Query("DELETE FROM city WHERE locationKey = :locationKey")
    suspend fun deleteCityByKey(locationKey: String)
}