package com.example.weatherbasic.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

//sẽ tạo một file preferences DataStore có tên "app_prefs" (trên disk).
private val Context.dataStore by preferencesDataStore("app_prefs")
private val KEY_LAST_SELECTED = stringPreferencesKey("last_selected_location_key")
private val KEY_NOTIFICATION_ENABLE = booleanPreferencesKey("notification_enable_key")

class DataStoreManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    /* Thành phố hiện tại */

    //lưu key
    suspend fun saveLastSelectedKey(key: String) {
        context.dataStore.edit { prefs ->
            prefs[KEY_LAST_SELECTED] = key
        }
    }

    //xóa key
    suspend fun clearLastSelectedKey() {
        context.dataStore.edit { prefs ->
            prefs.remove(KEY_LAST_SELECTED)
        }
    }

    suspend fun clearAll() {
        context.dataStore.edit { prefs ->
            prefs.clear()
        }
    }

    fun getLastSelectedKeyFlow(): Flow<String?> =
        context.dataStore.data.map{ prefs -> prefs[KEY_LAST_SELECTED]}



    /* Trạng thái thông báo */

    suspend fun saveNotificationStatus(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[KEY_NOTIFICATION_ENABLE] = enabled
        }
    }

    suspend fun clearLastNotificationStatus() {
        context.dataStore.edit { prefs ->
            prefs.remove(KEY_NOTIFICATION_ENABLE)
        }
    }

    fun getNotificationStatusFlow(): Flow<Boolean> =
        context.dataStore.data.map { prefs -> prefs[KEY_NOTIFICATION_ENABLE] ?: false }

}