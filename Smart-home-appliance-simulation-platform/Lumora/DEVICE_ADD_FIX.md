# Device Add Feature Fix

## Problem
When clicking "添加" button in device discovery screen:
1. Screen flashes but nothing happens
2. Device doesn't appear in device list
3. Connection issues when PC IP address changes

## Root Causes
1. **Database not being used**: Added devices were not saved to local database
2. **Device list reading from wrong source**: Device list was reading from `deviceManager.observeDevices()` instead of database
3. **Hardcoded IP address**: Server URL was hardcoded, causing issues when IP changes

## Changes Made

### 1. Dynamic Server Configuration (NEW!)
Created dynamic server configuration feature so users can change server IP without rebuilding the app:

**New Files:**
- `LumoraDynamicBaseUrlInterceptor.kt`: OkHttp interceptor that reads base URL from preferences
- `DYNAMIC_SERVER_CONFIG.md`: Complete documentation

**Modified Files:**
- `LumoraNetworkModule.kt`: Added dynamic URL interceptor
- `LumoraSettingsScreen.kt`: Added API server address input field
- `LumoraSettingsViewModel.kt`: Added `apiBaseUrl` and `saveApiBaseUrl()` method

**How it works:**
- User enters their PC's IP address in settings screen
- Configuration is saved to DataStore
- Every network request uses the configured IP address
- No need to rebuild app when IP changes!

### 2. Device Discovery ViewModel (`LumoraDeviceDiscoveryViewModel.kt`)
- Added `LumoraDeviceDao` dependency injection
- Updated `addDevice()` method to save device to local database after successful API call
- Device is now persisted with: id, name, type, room (position), timestamps

### 3. Device List ViewModel (`LumoraDeviceListViewModel.kt`)
- Changed to read devices from `deviceDao.getAllDevices()` instead of `deviceManager.observeDevices()`
- Now displays only devices that have been added by the user
- Returns `StateFlow<List<LumoraDeviceEntity>>` instead of `StateFlow<List<LumoraBaseDevice>>`

### 4. Device List Screen (`LumoraDeviceListScreen.kt`)
- Updated to display `LumoraDeviceEntity` properties:
  - `device.id` instead of `device.deviceId`
  - `device.name` instead of `device.deviceName`
  - `device.type` instead of `device.deviceType`
  - `device.room` for location (optional)
- Removed device state display (not available in entity)

## How It Works Now

1. **First Time Setup**:
   - Open app settings screen
   - Enter your PC's IP address (e.g., `http://192.168.0.101:8080/`)
   - Enter MQTT broker address (e.g., `tcp://192.168.0.101:1883`)
   - Click "保存并连接"

2. **Device Discovery**:
   - User opens discovery screen
   - App fetches all 38 devices from simulator platform API using configured IP
   - Displays devices that haven't been added yet

3. **Adding Device**:
   - User clicks "添加" button
   - App calls API to add device to user's list
   - Device is saved to local Room database
   - Device simulator is started on backend
   - Discovery list refreshes

4. **Device List**:
   - Reads devices from local database
   - Shows only devices user has added
   - Persists across app restarts

5. **When IP Changes**:
   - Go to settings screen
   - Update IP address
   - Click "保存并连接"
   - No rebuild needed!

## Next Steps

### Step 1: Find Your PC's IP Address
On your PC, open command prompt and run:
```cmd
ipconfig
```
Look for your local IP address (e.g., `192.168.0.101`)

### Step 2: Configure App
1. Open the app on your phone
2. Go to settings screen (设置)
3. Enter API server address: `http://YOUR_IP:8080/`
   - Example: `http://192.168.0.101:8080/`
4. Enter MQTT broker address: `tcp://YOUR_IP:1883`
   - Example: `tcp://192.168.0.101:1883`
5. Click "保存并连接"

### Step 3: Verify Connection
1. Check connection status shows "CONNECTED"
2. Click "进入设备列表"
3. Click "+" button to discover devices
4. Should see all 38 devices
5. Click "添加" on any device
6. Device should appear in device list

### Step 4: When Your IP Changes
1. Run `ipconfig` on PC to get new IP
2. Open app settings
3. Update the IP addresses
4. Click "保存并连接"
5. Done! No rebuild needed!

## Files Modified
- `Lumora/core/src/main/java/com/company/smarthome/core/network/LumoraDynamicBaseUrlInterceptor.kt` (NEW)
- `Lumora/core/src/main/java/com/company/smarthome/core/di/LumoraNetworkModule.kt`
- `Lumora/app/src/main/java/com/company/smarthome/ui/settings/LumoraSettingsScreen.kt`
- `Lumora/app/src/main/java/com/company/smarthome/ui/settings/LumoraSettingsViewModel.kt`
- `Lumora/app/src/main/java/com/company/smarthome/ui/devicediscovery/LumoraDeviceDiscoveryViewModel.kt`
- `Lumora/app/src/main/java/com/company/smarthome/ui/devicelist/LumoraDeviceListViewModel.kt`
- `Lumora/app/src/main/java/com/company/smarthome/ui/devicelist/LumoraDeviceListScreen.kt`

## Benefits

✅ No need to rebuild app when IP changes  
✅ User-friendly configuration interface  
✅ Settings persist across app restarts  
✅ Works on both real devices and emulators  
✅ Devices are saved to local database  
✅ Device list shows only added devices  

