package com.company.smarthome.core.network

import com.company.smarthome.core.data.preferences.LumoraPreferences
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.Response
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Interceptor that dynamically changes the base URL based on user preferences
 * 
 * This allows users to configure the API server address in settings
 * without needing to rebuild the app when their PC's IP address changes.
 */
@Singleton
class LumoraDynamicBaseUrlInterceptor @Inject constructor(
    private val preferences: LumoraPreferences
) : Interceptor {
    
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()
        
        // Get the configured base URL from preferences
        val configuredBaseUrl = runBlocking {
            preferences.apiBaseUrl.first()
        }
        
        // If no custom URL is configured, use the original request
        if (configuredBaseUrl.isNullOrBlank()) {
            Timber.d("No custom base URL configured, using default")
            return chain.proceed(originalRequest)
        }
        
        // Smart parse the configured URL (auto-append http:// if missing)
        val processedUrl = if (!configuredBaseUrl.startsWith("http://") && !configuredBaseUrl.startsWith("https://")) {
            "http://$configuredBaseUrl"
        } else {
            configuredBaseUrl
        }
        
        val newBaseUrl = processedUrl.toHttpUrlOrNull()
        if (newBaseUrl == null) {
            Timber.w("Invalid base URL configured: $processedUrl, using default")
            return chain.proceed(originalRequest)
        }
        
        // Build new URL with the configured base
        val newUrl = originalRequest.url.newBuilder()
            .scheme(newBaseUrl.scheme)
            .host(newBaseUrl.host)
            .port(newBaseUrl.port)
            .build()
        
        // Build new request with the new URL
        val newRequest = originalRequest.newBuilder()
            .url(newUrl)
            .build()
        
        Timber.d("Using dynamic base URL: ${newUrl.scheme}://${newUrl.host}:${newUrl.port}")
        
        return chain.proceed(newRequest)
    }
}
