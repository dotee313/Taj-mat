package com.tajmat.receiver.data.settings

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "tajmat_settings")

@Singleton
class SettingsStore @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val KEY_PORT = intPreferencesKey("port")
    private val KEY_DEVICE_NAME = stringPreferencesKey("device_name")
    private val KEY_AUTO_START = booleanPreferencesKey("auto_start")
    private val KEY_ALLOW_EXTERNAL = booleanPreferencesKey("allow_external")

    val port: Flow<Int> = context.dataStore.data.map { it[KEY_PORT] ?: 8000 }
    val deviceName: Flow<String> = context.dataStore.data.map { it[KEY_DEVICE_NAME] ?: "Taj-mat" }
    val autoStart: Flow<Boolean> = context.dataStore.data.map { it[KEY_AUTO_START] ?: false }
    val allowExternal: Flow<Boolean> = context.dataStore.data.map { it[KEY_ALLOW_EXTERNAL] ?: false }

    suspend fun setPort(v: Int) = context.dataStore.edit { it[KEY_PORT] = v }
    suspend fun setDeviceName(v: String) = context.dataStore.edit { it[KEY_DEVICE_NAME] = v }
    suspend fun setAutoStart(v: Boolean) = context.dataStore.edit { it[KEY_AUTO_START] = v }
    suspend fun setAllowExternal(v: Boolean) = context.dataStore.edit { it[KEY_ALLOW_EXTERNAL] = v }
}
