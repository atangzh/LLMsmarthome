package com.company.smarthome.core.network

import okhttp3.Interceptor
import okhttp3.Response
import timber.log.Timber
import java.io.IOException
import java.net.SocketTimeoutException
import javax.inject.Inject

/**
 * Error handling interceptor that processes network errors
 */
class LumoraErrorInterceptor @Inject constructor() : Interceptor {
    
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        
        return try {
            val response = chain.proceed(request)
            
            // Handle HTTP error codes
            when (response.code) {
                in 200..299 -> {
                    // Success - no action needed
                    response
                }
                401 -> {
                    Timber.w("Authentication failed for ${request.url}")
                    response
                }
                403 -> {
                    Timber.w("Access forbidden for ${request.url}")
                    response
                }
                404 -> {
                    Timber.w("Resource not found: ${request.url}")
                    response
                }
                in 500..599 -> {
                    Timber.e("Server error ${response.code} for ${request.url}")
                    response
                }
                else -> {
                    Timber.w("Unexpected response code ${response.code} for ${request.url}")
                    response
                }
            }
        } catch (e: SocketTimeoutException) {
            Timber.e(e, "Request timeout for ${request.url}")
            throw IOException("Network timeout", e)
        } catch (e: IOException) {
            Timber.e(e, "Network error for ${request.url}")
            throw e
        } catch (e: Exception) {
            Timber.e(e, "Unexpected error for ${request.url}")
            throw IOException("Unexpected error", e)
        }
    }
}
