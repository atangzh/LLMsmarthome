package com.company.smarthome.iot.device

/**
 * Represents the connection status of a Lumora device.
 * 
 * This enum defines the possible connection states that a device can be in,
 * allowing the UI to display appropriate indicators and handle device interactions accordingly.
 */
enum class LumoraConnectionStatus {
    /** Device is connected and ready for communication */
    CONNECTED,
    
    /** Device is disconnected and not reachable */
    DISCONNECTED,
    
    /** Device is in the process of establishing connection */
    CONNECTING,
    
    /** Device encountered an error during connection or communication */
    ERROR
}
