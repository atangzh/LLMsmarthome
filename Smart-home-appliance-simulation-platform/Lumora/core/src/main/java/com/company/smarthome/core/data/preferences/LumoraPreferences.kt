package com.company.smarthome.core.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LumoraPreferences @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    private companion object {
        val AUTH_TOKEN_KEY = stringPreferencesKey("auth_token")
        val MQTT_BROKER_KEY = stringPreferencesKey("mqtt_broker_url")
        val API_BASE_URL_KEY = stringPreferencesKey("api_base_url")
        val USER_ID_KEY = stringPreferencesKey("user_id")
    }

    val authToken: Flow<String?> = dataStore.data.map { preferences ->
        preferences[AUTH_TOKEN_KEY]
    }

    val mqttBrokerUrl: Flow<String?> = dataStore.data.map { preferences ->
        preferences[MQTT_BROKER_KEY]
    }

    val apiBaseUrl: Flow<String?> = dataStore.data.map { preferences ->
        preferences[API_BASE_URL_KEY]
    }

    val userId: Flow<String?> = dataStore.data.map { preferences ->
        preferences[USER_ID_KEY]
    }

    suspend fun saveAuthToken(token: String) {
        dataStore.edit { preferences ->
            preferences[AUTH_TOKEN_KEY] = token
        }
    }

    suspend fun clearAuthToken() {
        dataStore.edit { preferences ->
            preferences.remove(AUTH_TOKEN_KEY)
        }
    }

    suspend fun saveMqttBrokerUrl(url: String) {
        dataStore.edit { preferences ->
            preferences[MQTT_BROKER_KEY] = url
        }
    }

    suspend fun saveApiBaseUrl(url: String) {
        dataStore.edit { preferences ->
            preferences[API_BASE_URL_KEY] = url
        }
    }

    suspend fun saveUserId(userId: String) {
        dataStore.edit { preferences ->
            preferences[USER_ID_KEY] = userId
        }
    }

    suspend fun clearAll() {
        dataStore.edit { preferences ->
            preferences.clear()
        }
    }
}
