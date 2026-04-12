# Lumora Logging Module

## Overview

The Lumora logging module provides a unified logging interface for the entire application, built on top of Timber with additional features for enterprise applications.

## Features

- **Log Level Control**: Dynamic log level configuration (VERBOSE, DEBUG, INFO, WARN, ERROR, ASSERT)
- **Sensitive Information Sanitization**: Automatic removal of passwords, tokens, and other sensitive data
- **Crash Reporting**: Integration with Firebase Crashlytics for production crash tracking
- **Build-Specific Behavior**: Different logging strategies for debug and release builds
- **Structured Logging**: Support for key-value pairs in log messages

## Components

### LumoraLogger

Main logging interface that wraps Timber.

**Initialization** (in Application class):
```kotlin
class LumoraApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        
        // Initialize logger
        LumoraLogger.initialize(
            isDebug = BuildConfig.DEBUG,
            minLevel = if (BuildConfig.DEBUG) LumoraLogLevel.DEBUG else LumoraLogLevel.WARN
        )
    }
}
```

**Usage**:
```kotlin
// Simple message
LumoraLogger.d("Device connected")

// Message with tags
LumoraLogger.i("Command sent", "deviceId" to deviceId, "command" to "turn_on")

// Error with exception
LumoraLogger.e(exception, "Failed to connect to MQTT broker")

// Warning
LumoraLogger.w("Connection unstable", "retryCount" to retryCount)
```

### LumoraCrashReporter

Crash reporting integration with Firebase Crashlytics.

**Initialization** (in Application class):
```kotlin
class LumoraApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        
        // Initialize crash reporter
        LumoraCrashReporter.initialize(enabled = !BuildConfig.DEBUG)
    }
}
```

**Usage**:
```kotlin
// Set user identifier (hashed automatically)
LumoraCrashReporter.setUserId(userId)

// Set custom keys for context
LumoraCrashReporter.setCustomKey("mqtt_broker", brokerUrl)
LumoraCrashReporter.setCustomKey("device_count", deviceCount)

// Record non-fatal exception
try {
    // risky operation
} catch (e: Exception) {
    LumoraCrashReporter.recordException(e, "Failed to parse device state")
}

// Log custom message
LumoraCrashReporter.log("User initiated device refresh")
```

### LumoraLogLevel

Enum defining log levels:
- `VERBOSE`: Detailed debugging information
- `DEBUG`: Debugging information
- `INFO`: Informational messages
- `WARN`: Warning messages
- `ERROR`: Error messages
- `ASSERT`: Critical errors

**Dynamic Level Control**:
```kotlin
// Change log level at runtime
LumoraLogger.setMinLogLevel(LumoraLogLevel.INFO)

// Get current level
val currentLevel = LumoraLogger.getMinLogLevel()
```

## Build-Specific Behavior

### Debug Builds (LumoraDebugTree)

- Logs all levels above minimum threshold
- Includes file name and line number in tags
- No sanitization (for easier debugging)
- Example tag: `Lumora(MainActivity.kt:42)`

### Release Builds (LumoraReleaseTree)

- Only logs WARN, ERROR, and ASSERT levels
- Sanitizes sensitive information automatically
- Reports errors to Firebase Crashlytics
- Simplified tag: `Lumora`

## Sensitive Information Sanitization

The logging module automatically sanitizes sensitive information:

**Sensitive Keywords**:
- password
- token
- auth
- secret
- key
- credential
- api_key
- access_token
- refresh_token

**Example**:
```kotlin
// Input
LumoraLogger.d("Login successful", "token" to "abc123xyz")

// Output (in release builds)
// Login successful [token=***]
```

**Pattern Matching**:
```kotlin
// Input
LumoraLogger.d("API call: Bearer abc123xyz")

// Output (in release builds)
// API call: Bearer ***
```

## Firebase Crashlytics Integration

### Setup

1. Add `google-services.json` to the `app` module
2. Enable Crashlytics in Firebase Console
3. Initialize in Application class

### Features

- **Automatic Crash Reporting**: All uncaught exceptions are reported
- **Non-Fatal Exception Tracking**: Manually record exceptions
- **Custom Keys**: Add context to crash reports
- **User Identification**: Track crashes by user (hashed for privacy)
- **Breadcrumb Logging**: Log messages appear in crash reports

### Privacy

- User IDs are hashed before sending
- Sensitive information is sanitized
- Custom keys are filtered for sensitive data

## Testing

The logging module can be tested without Firebase:

```kotlin
@Test
fun testLogging() {
    // Initialize with test configuration
    LumoraLogger.initialize(isDebug = true, minLevel = LumoraLogLevel.DEBUG)
    
    // Log messages
    LumoraLogger.d("Test message")
    
    // Verify (using Timber test tree or logcat inspection)
}
```

## Best Practices

1. **Use Appropriate Log Levels**:
   - `DEBUG`: Development information
   - `INFO`: Important events (user actions, state changes)
   - `WARN`: Recoverable errors, deprecated usage
   - `ERROR`: Errors that need attention
   - `ASSERT`: Critical errors that should never happen

2. **Add Context with Tags**:
   ```kotlin
   LumoraLogger.e(exception, "Device command failed", 
       "deviceId" to deviceId,
       "command" to commandType,
       "retryCount" to retryCount
   )
   ```

3. **Don't Log Sensitive Data Directly**:
   ```kotlin
   // Bad
   LumoraLogger.d("User password: $password")
   
   // Good
   LumoraLogger.d("User authenticated successfully")
   ```

4. **Use Crash Reporter for Production Issues**:
   ```kotlin
   try {
       riskyOperation()
   } catch (e: Exception) {
       LumoraCrashReporter.recordException(e, "Context about the operation")
       // Handle error gracefully
   }
   ```

5. **Set Custom Keys for Context**:
   ```kotlin
   LumoraCrashReporter.setCustomKeys(mapOf(
       "mqtt_connected" to mqttClient.isConnected(),
       "device_count" to deviceManager.getDeviceCount(),
       "app_version" to BuildConfig.VERSION_NAME
   ))
   ```

## Requirements Validation

This implementation validates the following requirements:

- **Requirement 2.6**: Core layer provides logging and analytics capabilities
- **Requirement 18.4**: All errors are logged for debugging purposes
- **Requirement 18.6**: Crash reporting mechanism is implemented

## Dependencies

- Timber 5.0.1
- Firebase Crashlytics (via Firebase BOM 32.7.0)
- Firebase Analytics (via Firebase BOM 32.7.0)

## Notes

- Firebase Crashlytics is optional - the app will work without `google-services.json`
- Crash reporting is automatically disabled in debug builds
- Log sanitization only applies to release builds
- All logging is thread-safe
