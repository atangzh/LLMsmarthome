package com.company.smarthome

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.company.smarthome.navigation.LumoraScreen
import com.company.smarthome.ui.devicecontrol.LumoraDeviceControlScreen
import com.company.smarthome.ui.devicediscovery.LumoraDeviceDiscoveryScreen
import com.company.smarthome.ui.devicelist.LumoraDeviceListScreen
import com.company.smarthome.ui.settings.LumoraSettingsScreen
import com.company.smarthome.ui.theme.LumoraTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class LumoraMainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            LumoraTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    LumoraApp()
                }
            }
        }
    }
}

@Composable
fun LumoraApp() {
    val navController = rememberNavController()
    
    NavHost(
        navController = navController,
        startDestination = LumoraScreen.Settings.route
    ) {
        composable(LumoraScreen.Settings.route) {
            LumoraSettingsScreen(
                onNavigateToDeviceList = {
                    navController.navigate(LumoraScreen.DeviceList.route)
                }
            )
        }
        
        composable(LumoraScreen.DeviceList.route) {
            LumoraDeviceListScreen(
                onDeviceClick = { deviceId ->
                    navController.navigate(LumoraScreen.DeviceControl.createRoute(deviceId))
                },
                onNavigateToDiscovery = {
                    navController.navigate(LumoraScreen.DeviceDiscovery.route)
                }
            )
        }
        
        composable(LumoraScreen.DeviceDiscovery.route) {
            LumoraDeviceDiscoveryScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
        
        composable(
            route = LumoraScreen.DeviceControl.route,
            arguments = listOf(navArgument("deviceId") { type = NavType.StringType })
        ) { backStackEntry ->
            val deviceId = backStackEntry.arguments?.getString("deviceId") ?: ""
            LumoraDeviceControlScreen(
                deviceId = deviceId,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
