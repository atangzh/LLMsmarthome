package com.company.smarthome.core.data.preferences

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class LumoraPreferencesTest {

    private lateinit var dataStore: DataStore<Preferences>
    private lateinit var lumoraPreferences: LumoraPreferences

    @Before
    fun setup() {
        dataStore = mockk(relaxed = true)
        lumoraPreferences = LumoraPreferences(dataStore)
    }

    @Test
    fun `saveAuthToken should save token to DataStore`() = runTest {
        val testToken = "test_auth_token_123"
        
        lumoraPreferences.saveAuthToken(testToken)
        
        coVerify { 
            dataStore.edit(any()) 
        }
    }

    @Test
    fun `clearAuthToken should remove token from DataStore`() = runTest {
        lumoraPreferences.clearAuthToken()
        
        coVerify { 
            dataStore.edit(any()) 
        }
    }

    @Test
    fun `saveMqttBrokerUrl should save URL to DataStore`() = runTest {
        val testUrl = "tcp://localhost:1883"
        
        lumoraPreferences.saveMqttBrokerUrl(testUrl)
        
        coVerify { 
            dataStore.edit(any()) 
        }
    }

    @Test
    fun `saveApiBaseUrl should save URL to DataStore`() = runTest {
        val testUrl = "http://localhost:8080"
        
        lumoraPreferences.saveApiBaseUrl(testUrl)
        
        coVerify { 
            dataStore.edit(any()) 
        }
    }

    @Test
    fun `saveUserId should save user ID to DataStore`() = runTest {
        val testUserId = "user_123"
        
        lumoraPreferences.saveUserId(testUserId)
        
        coVerify { 
            dataStore.edit(any()) 
        }
    }

    @Test
    fun `clearAll should clear all preferences`() = runTest {
        lumoraPreferences.clearAll()
        
        coVerify { 
            dataStore.edit(any()) 
        }
    }
}
