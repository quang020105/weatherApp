package com.example.weatherbasic.data.source.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.weatherbasic.data.source.local.entity.CurrentConditionEntity

@Dao
interface CurrentConditionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCurrentCondition(currentConditionEntity: CurrentConditionEntity)

    @Query("DELETE FROM current_condition WHERE locationKey = :locationKey")
    suspend fun deleteCurrentConditionByKey(locationKey: String)
}