package com.company.smarthome.core.di

import com.company.smarthome.core.data.preferences.LumoraPreferences
import com.company.smarthome.core.network.LumoraApiService
import com.company.smarthome.core.network.LumoraAuthInterceptor
import com.company.smarthome.core.network.LumoraDynamicBaseUrlInterceptor
import com.company.smarthome.core.network.LumoraErrorInterceptor
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import timber.log.Timber
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object LumoraNetworkModule {

    @Provides
    @Singleton
    fun provideLumoraGson(): Gson {
        return GsonBuilder()
            .setLenient()
            .serializeNulls()
            .create()
    }

    @Provides
    @Singleton
    fun provideLumoraLoggingInterceptor(): HttpLoggingInterceptor {
        return HttpLoggingInterceptor { message ->
            Timber.tag("OkHttp").d(message)
        }.apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
    }

    @Provides
    @Singleton
    fun provideLumoraDynamicBaseUrlInterceptor(
        preferences: LumoraPreferences
    ): LumoraDynamicBaseUrlInterceptor {
        return LumoraDynamicBaseUrlInterceptor(preferences)
    }

    @Provides
    @Singleton
    fun provideLumoraOkHttpClient(
        loggingInterceptor: HttpLoggingInterceptor,
        authInterceptor: LumoraAuthInterceptor,
        errorInterceptor: LumoraErrorInterceptor,
        dynamicBaseUrlInterceptor: LumoraDynamicBaseUrlInterceptor
    ): OkHttpClient {
        return OkHttpClient.Builder()
            // Add interceptors in order: dynamic URL -> auth -> error -> logging
            .addInterceptor(dynamicBaseUrlInterceptor)
            .addInterceptor(authInterceptor)
            .addInterceptor(errorInterceptor)
            .addInterceptor(loggingInterceptor)
            // Configure timeouts
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            // Enable retry on connection failure
            .retryOnConnectionFailure(true)
            .build()
    }

    @Provides
    @Singleton
    fun provideLumoraRetrofit(
        okHttpClient: OkHttpClient,
        gson: Gson
    ): Retrofit {
        return Retrofit.Builder()
            // Default base URL - will be overridden by DynamicBaseUrlInterceptor
            // Use 10.0.2.2 by default for Android emulator to host localhost connection
            .baseUrl("http://10.0.2.2:8080/")
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
    }

    @Provides
    @Singleton
    fun provideLumoraApiService(retrofit: Retrofit): LumoraApiService {
        return retrofit.create(LumoraApiService::class.java)
    }
}
