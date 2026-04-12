# Lumora Network Module

## Overview

The Lumora Network Module provides HTTP networking capabilities for the Lumora Android application using Retrofit and OkHttp. It implements a robust networking layer with authentication, error handling, and logging interceptors.

## Components

### 1. LumoraNetworkModule (Hilt Module)

Provides dependency injection for all network-related components:

- **Gson**: JSON serialization/deserialization with lenient parsing
- **OkHttpClient**: HTTP client with interceptors and timeout configuration
- **Retrofit**: REST API client builder
- **LumoraApiService**: API service interface

### 2. Interceptors

#### LumoraAuthInterceptor
- Automatically adds authentication token to all requests
- Reads token from `LumoraPreferences` DataStore
- Adds `Authorization: Bearer <token>` header
- Skips authentication if no token is available

#### LumoraErrorInterceptor
- Handles HTTP error codes (401, 403, 404, 5xx)
- Logs errors using Timber
- Converts network exceptions to meaningful error messages
- Handles timeout exceptions

#### HttpLoggingInterceptor
- Logs all HTTP requests and responses
- Uses Timber for logging with "OkHttp" tag
- Level: BODY (logs headers and body)

### 3. LumoraApiService

REST API interface defining endpoints:

```kotlin
interface LumoraApiService {
    @GET("/api/devices")
    suspend fun getAllDevices(): List<LumoraDeviceDto>
    
    @GET("/api/devices/{id}")
    suspend fun getDevice(@Path("id") deviceId: String): LumoraDeviceDto
    
    @POST("/api/devices")
    suspend fun createDevice(@Body device: LumoraDeviceDto): LumoraDeviceDto
    
    @POST("/api/devices/{id}/command")
    suspend fun sendCommand(
        @Path("id") deviceId: String,
        @Body command: LumoraCommandDto
    ): Map<String, Any>
}
```

### 4. DTOs (Data Transfer Objects)

#### LumoraDeviceDto
```kotlin
data class LumoraDeviceDto(
    val id: String,
    val name: String,
    val type: String,
    val room: String?,
    val state: JsonObject
)
```

#### LumoraCommandDto
```kotlin
data class LumoraCommandDto(
    val command: String,
    val parameters: Map<String, JsonElement>
)
```

## Configuration

### Base URL
- Default: `http://10.0.2.2:8080/` (Android emulator localhost)
- Can be configured via `LumoraPreferences.saveApiBaseUrl()`

### Timeouts
- Connect timeout: 30 seconds
- Read timeout: 30 seconds
- Write timeout: 30 seconds

### Retry Policy
- Retry on connection failure: Enabled

## Usage

### Injecting the API Service

```kotlin
@HiltViewModel
class MyViewModel @Inject constructor(
    private val apiService: LumoraApiService
) : ViewModel() {
    
    suspend fun loadDevices() {
        try {
            val devices = apiService.getAllDevices()
            // Process devices
        } catch (e: IOException) {
            // Handle network error
        }
    }
}
```

### Setting Authentication Token

```kotlin
class LoginViewModel @Inject constructor(
    private val preferences: LumoraPreferences
) : ViewModel() {
    
    suspend fun login(username: String, password: String) {
        // Login logic...
        val token = "your_auth_token"
        preferences.saveAuthToken(token)
        // All subsequent API calls will include this token
    }
}
```

## Error Handling

The network module handles various error scenarios:

1. **Network Timeout**: Throws `IOException` with "Network timeout" message
2. **No Connection**: Throws `IOException` from OkHttp
3. **401 Unauthorized**: Logged, response returned (handle in repository layer)
4. **403 Forbidden**: Logged, response returned
5. **404 Not Found**: Logged, response returned
6. **5xx Server Error**: Logged, response returned

## Interceptor Chain Order

1. **LumoraAuthInterceptor**: Adds authentication header
2. **LumoraErrorInterceptor**: Handles errors and logs
3. **HttpLoggingInterceptor**: Logs request/response details

This order ensures:
- Authentication is added before error handling
- Errors are caught and logged before detailed logging
- All requests are logged for debugging

## Testing

The network module can be tested using:
- **MockWebServer**: For integration testing
- **Mockk**: For unit testing with mocked dependencies

Example test:
```kotlin
@Test
fun `test getAllDevices returns device list`() = runTest {
    val mockWebServer = MockWebServer()
    mockWebServer.enqueue(
        MockResponse()
            .setBody("""[{"id":"1","name":"Light","type":"light","room":"Living Room","state":{}}]""")
            .setResponseCode(200)
    )
    
    val apiService = // Create API service with mockWebServer.url("/")
    val devices = apiService.getAllDevices()
    
    assertEquals(1, devices.size)
    assertEquals("Light", devices[0].name)
}
```

## Requirements Validation

This implementation satisfies:
- **Requirement 2.1**: Core layer provides network module with Retrofit and OkHttp integration
- Implements authentication interceptor for secure API calls
- Implements error handling interceptor for robust error management
- Implements logging interceptor for debugging
- Defines LumoraApiService interface with all required endpoints

## Future Enhancements

- Dynamic base URL configuration from DataStore
- Request retry logic with exponential backoff
- Response caching for offline support
- Certificate pinning for enhanced security
- Request/response encryption
