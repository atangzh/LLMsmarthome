package com.company.smarthome.core.network

import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import com.company.smarthome.core.data.preferences.LumoraPreferences
import javax.inject.Inject

/**
 * Authentication interceptor that adds auth token to requests
 */
class LumoraAuthInterceptor @Inject constructor(
    private val preferences: LumoraPreferences
) : Interceptor {
    
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        
        // Get auth token from preferences
        val token = runBlocking {
            preferences.authToken.first()
        }
        
        // If no token, proceed without authentication
        if (token.isNullOrEmpty()) {
            return chain.proceed(originalRequest)
        }
        
        // Add Authorization header
        val authenticatedRequest = originalRequest.newBuilder()
            .header("Authorization", "Bearer $token")
            .build()
        
        return chain.proceed(authenticatedRequest)
    }
}
