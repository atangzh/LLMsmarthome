package com.company.smarthome.navigation

sealed class LumoraScreen(val route: String) {
    object Settings : LumoraScreen("settings")
    object DeviceList : LumoraScreen("device_list")
    object DeviceDiscovery : LumoraScreen("device_discovery")
    object DeviceControl : LumoraScreen("device_control/{deviceId}") {
        fun createRoute(deviceId: String) = "device_control/$deviceId"
    }
}
