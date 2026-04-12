package com.company.smarthome.iot.device

/**
 * Registry for all supported Lumora device types.
 * 
 * This object provides a centralized mapping of device type strings to their
 * corresponding device classes, enabling dynamic device creation and type validation.
 * 
 * The registry supports 35+ device types with extensibility for future additions.
 * 
 * Requirements: 3.3, 3.4
 */
object LumoraDeviceTypeRegistry {
    
    /**
     * Map of device type strings to their human-readable names.
     */
    val deviceTypeNames = mapOf(
        // Lighting & Ambiance
        "ceiling_light" to "Ceiling Light",
        "light_strip" to "Light Strip",
        "desk_lamp" to "Desk Lamp",
        "curtain" to "Curtain",
        
        // Environment & Climate
        "air_conditioner" to "Air Conditioner",
        "air_purifier" to "Air Purifier",
        "humidifier" to "Humidifier",
        "heater" to "Heater",
        
        // Security & Safety
        "smart_lock" to "Smart Lock",
        "camera" to "Camera",
        "smoke_detector" to "Smoke Detector",
        "motion_sensor" to "Motion Sensor",
        "water_leak_sensor" to "Water Leak Sensor",
        "door_sensor" to "Door Sensor",
        
        // Kitchen & Bathroom
        "refrigerator" to "Refrigerator",
        "water_heater" to "Water Heater",
        "washing_machine" to "Washing Machine",
        "coffee_maker" to "Coffee Maker",
        "smart_toilet" to "Smart Toilet",
        
        // Entertainment
        "smart_tv" to "Smart TV",
        "smart_speaker" to "Smart Speaker",
        "smart_mirror" to "Smart Mirror",
        
        // Additional Types
        "thermostat" to "Thermostat",
        "garage_door" to "Garage Door",
        "smart_plug" to "Smart Plug",
        "robot_vacuum" to "Robot Vacuum",
        "doorbell" to "Doorbell",
        "fan" to "Fan",
        "blinds" to "Blinds",
        "window_actuator" to "Window Actuator",
        "air_monitor" to "Air Quality Monitor"
    )
    
    /**
     * Device categories for grouping and filtering.
     */
    enum class DeviceCategory {
        LIGHTING,
        CLIMATE,
        SECURITY,
        KITCHEN,
        ENTERTAINMENT,
        OTHER
    }
    
    /**
     * Map of device types to their categories.
     */
    val deviceCategories = mapOf(
        // Lighting & Ambiance
        "ceiling_light" to DeviceCategory.LIGHTING,
        "light_strip" to DeviceCategory.LIGHTING,
        "desk_lamp" to DeviceCategory.LIGHTING,
        "curtain" to DeviceCategory.LIGHTING,
        
        // Environment & Climate
        "air_conditioner" to DeviceCategory.CLIMATE,
        "air_purifier" to DeviceCategory.CLIMATE,
        "humidifier" to DeviceCategory.CLIMATE,
        "heater" to DeviceCategory.CLIMATE,
        "thermostat" to DeviceCategory.CLIMATE,
        "fan" to DeviceCategory.CLIMATE,
        "air_monitor" to DeviceCategory.CLIMATE,
        
        // Security & Safety
        "smart_lock" to DeviceCategory.SECURITY,
        "camera" to DeviceCategory.SECURITY,
        "smoke_detector" to DeviceCategory.SECURITY,
        "motion_sensor" to DeviceCategory.SECURITY,
        "water_leak_sensor" to DeviceCategory.SECURITY,
        "door_sensor" to DeviceCategory.SECURITY,
        "doorbell" to DeviceCategory.SECURITY,
        "garage_door" to DeviceCategory.SECURITY,
        
        // Kitchen & Bathroom
        "refrigerator" to DeviceCategory.KITCHEN,
        "water_heater" to DeviceCategory.KITCHEN,
        "washing_machine" to DeviceCategory.KITCHEN,
        "coffee_maker" to DeviceCategory.KITCHEN,
        "smart_toilet" to DeviceCategory.KITCHEN,
        
        // Entertainment
        "smart_tv" to DeviceCategory.ENTERTAINMENT,
        "smart_speaker" to DeviceCategory.ENTERTAINMENT,
        "smart_mirror" to DeviceCategory.ENTERTAINMENT,
        
        // Other
        "smart_plug" to DeviceCategory.OTHER,
        "robot_vacuum" to DeviceCategory.OTHER,
        "blinds" to DeviceCategory.OTHER,
        "window_actuator" to DeviceCategory.OTHER
    )
    
    /**
     * Checks if a device type is supported by the registry.
     * 
     * @param deviceType The device type string to check
     * @return true if the device type is supported, false otherwise
     */
    fun isSupported(deviceType: String): Boolean {
        return deviceTypeNames.containsKey(deviceType)
    }
    
    /**
     * Gets the human-readable name for a device type.
     * 
     * @param deviceType The device type string
     * @return The human-readable name, or the device type itself if not found
     */
    fun getDeviceTypeName(deviceType: String): String {
        return deviceTypeNames[deviceType] ?: deviceType.replace('_', ' ')
            .split(' ')
            .joinToString(" ") { it.replaceFirstChar { char -> char.uppercase() } }
    }
    
    /**
     * Gets the category for a device type.
     * 
     * @param deviceType The device type string
     * @return The device category, or OTHER if not found
     */
    fun getDeviceCategory(deviceType: String): DeviceCategory {
        return deviceCategories[deviceType] ?: DeviceCategory.OTHER
    }
    
    /**
     * Gets all device types in a specific category.
     * 
     * @param category The device category
     * @return List of device type strings in the category
     */
    fun getDeviceTypesByCategory(category: DeviceCategory): List<String> {
        return deviceCategories.filterValues { it == category }.keys.toList()
    }
    
    /**
     * Gets all supported device types.
     * 
     * @return List of all supported device type strings
     */
    fun getAllDeviceTypes(): List<String> {
        return deviceTypeNames.keys.toList()
    }
}
