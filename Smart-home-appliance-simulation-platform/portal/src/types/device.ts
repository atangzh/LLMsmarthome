export interface Device {
  id: string
  userId: number
  name: string
  type: 'air_conditioner' | 'light' | 'curtain' | 'tv' | 'ceiling_light' | 'light_strip' | 'desk_lamp' | 
        'air_purifier' | 'humidifier' | 'heater' | 'smart_lock' | 'camera' | 'speaker' | 'smoke_detector' | 
        'motion_sensor' | 'refrigerator' | 'water_heater' | 'washing_machine' | 'door_sensor' | 
        'water_leak_sensor' | 'coffee_maker' | 'smart_toilet' | 'smart_mirror' |
        'window_tint' | 'sleep_aid_lamp' | 'floor_strip' | 'window_actuator' | 'air_monitor' | 
        'towel_heater' | 'smart_doorbell' | 'smart_safe' | 'vibration_sensor' | 'laundry_center' | 
        'smart_oven' | 'smart_bathtub' | 'projector_screen' | 'ambilight' | 'smart_bike'
  status: 'on' | 'off'
  position: {
    x: number
    y: number
  }
  properties: Record<string, any>
  isRunning: boolean
  createdAt: string
}

export interface Command {
  deviceId: string
  cmd: string
  params: Record<string, any>
}

export interface DeviceStatus {
  deviceId: string
  type: string
  status: string
  timestamp: number
  [key: string]: any
}
