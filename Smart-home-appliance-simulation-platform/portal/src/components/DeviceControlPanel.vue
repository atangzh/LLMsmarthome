<template>
  <div class="control-panel">
    <!-- 设备基本信息 -->
    <div class="device-info">
      <div class="info-row">
        <span class="label">设备ID:</span>
        <span class="value">{{ device.id }}</span>
      </div>
      <div class="info-row">
        <span class="label">设备类型:</span>
        <span class="value">{{ getDeviceTypeName(device.type) }}</span>
      </div>
      <div class="info-row">
        <span class="label">运行状态:</span>
        <el-tag :type="device.isRunning ? 'success' : 'info'" size="small">
          {{ device.isRunning ? '运行中' : '已停止' }}
        </el-tag>
      </div>
    </div>

    <el-divider />

    <!-- 根据设备类型显示不同的控制面板 -->
    <component 
      :is="getControlComponent(device.type)" 
      :device="device"
      @command="sendCommand"
    />

    <el-divider />

    <!-- 操作按钮 -->
    <div class="actions">
      <el-button type="danger" @click="$emit('delete')" plain>
        删除设备
      </el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { defineAsyncComponent } from 'vue'
import type { Device } from '@/types/device'
import { useMqttStore } from '@/stores/mqtt'

const props = defineProps<{
  device: Device
}>()

const emit = defineEmits(['update', 'delete'])
const mqttStore = useMqttStore()

// 动态加载控制组件
const getControlComponent = (type: string) => {
  const componentMap: Record<string, any> = {
    // 照明系统
    ceiling_light: defineAsyncComponent(() => import('./controls/CeilingLightControl.vue')),
    light_strip: defineAsyncComponent(() => import('./controls/LightStripControl.vue')),
    desk_lamp: defineAsyncComponent(() => import('./controls/DeskLampControl.vue')),
    curtain: defineAsyncComponent(() => import('./controls/CurtainControl.vue')),
    window_tint: defineAsyncComponent(() => import('./controls/WindowTintControl.vue')),
    sleep_aid_lamp: defineAsyncComponent(() => import('./controls/SleepAidLampControl.vue')),
    floor_strip: defineAsyncComponent(() => import('./controls/FloorStripControl.vue')),
    // 环境系统
    window_actuator: defineAsyncComponent(() => import('./controls/WindowActuatorControl.vue')),
    air_monitor: defineAsyncComponent(() => import('./controls/AirMonitorControl.vue')),
    towel_heater: defineAsyncComponent(() => import('./controls/TowelHeaterControl.vue')),
    air_conditioner: defineAsyncComponent(() => import('./controls/AirConditionerControl.vue')),
    air_purifier: defineAsyncComponent(() => import('./controls/AirPurifierControl.vue')),
    humidifier: defineAsyncComponent(() => import('./controls/HumidifierControl.vue')),
    heater: defineAsyncComponent(() => import('./controls/HeaterControl.vue')),
    // 安全系统
    smart_lock: defineAsyncComponent(() => import('./controls/SmartLockControl.vue')),
    camera: defineAsyncComponent(() => import('./controls/CameraControl.vue')),
    smoke_detector: defineAsyncComponent(() => import('./controls/SmokeDetectorControl.vue')),
    motion_sensor: defineAsyncComponent(() => import('./controls/MotionSensorControl.vue')),
    water_leak_sensor: defineAsyncComponent(() => import('./controls/WaterLeakSensorControl.vue')),
    door_sensor: defineAsyncComponent(() => import('./controls/DoorSensorControl.vue')),
    smart_doorbell: defineAsyncComponent(() => import('./controls/SmartDoorbellControl.vue')),
    smart_safe: defineAsyncComponent(() => import('./controls/SmartSafeControl.vue')),
    vibration_sensor: defineAsyncComponent(() => import('./controls/VibrationSensorControl.vue')),
    // 厨电与卫浴系统
    laundry_center: defineAsyncComponent(() => import('./controls/LaundryCenterControl.vue')),
    smart_oven: defineAsyncComponent(() => import('./controls/SmartOvenControl.vue')),
    smart_bathtub: defineAsyncComponent(() => import('./controls/SmartBathtubControl.vue')),
    refrigerator: defineAsyncComponent(() => import('./controls/RefrigeratorControl.vue')),
    water_heater: defineAsyncComponent(() => import('./controls/WaterHeaterControl.vue')),
    washing_machine: defineAsyncComponent(() => import('./controls/WashingMachineControl.vue')),
    coffee_maker: defineAsyncComponent(() => import('./controls/CoffeeMakerControl.vue')),
    smart_toilet: defineAsyncComponent(() => import('./controls/SmartToiletControl.vue')),
    // 影音与娱乐系统
    tv: defineAsyncComponent(() => import('./controls/SmartTVControl.vue')),
    speaker: defineAsyncComponent(() => import('./controls/SmartSpeakerControl.vue')),
    smart_mirror: defineAsyncComponent(() => import('./controls/SmartMirrorControl.vue')),
    projector_screen: defineAsyncComponent(() => import('./controls/ProjectorScreenControl.vue')),
    ambilight: defineAsyncComponent(() => import('./controls/AmbilightControl.vue')),
    smart_bike: defineAsyncComponent(() => import('./controls/SmartBikeControl.vue')),
  }
  return componentMap[type] || null
}

const getDeviceTypeName = (type: string) => {
  const names: Record<string, string> = {
    // 照明系统
    ceiling_light: '智能顶灯',
    light_strip: '智能灯带',
    desk_lamp: '智能台灯',
    curtain: '智能窗帘',
    window_tint: '智能变色玻璃',
    sleep_aid_lamp: '智能床头呼吸灯',
    floor_strip: '智能感应踢脚灯',
    // 环境系统
    window_actuator: '智能窗户开合器',
    air_monitor: '空气质量监测仪',
    towel_heater: '智能毛巾加热架',
    air_conditioner: '智能空调',
    air_purifier: '空气净化器',
    humidifier: '加湿器',
    heater: '电暖器',
    // 安全系统
    smart_lock: '智能门锁',
    camera: '智能摄像头',
    smoke_detector: '烟雾探测器',
    motion_sensor: '人体感应器',
    water_leak_sensor: '水浸传感器',
    door_sensor: '门窗磁感器',
    smart_doorbell: '智能可视门铃',
    smart_safe: '智能保险箱',
    vibration_sensor: '震动传感器',
    // 厨电与卫浴系统
    laundry_center: '智能洗烘一体机',
    smart_oven: '智能烤箱',
    smart_bathtub: '智能浴缸',
    refrigerator: '智能冰箱',
    water_heater: '智能热水器',
    washing_machine: '智能洗衣机',
    coffee_maker: '智能咖啡机',
    smart_toilet: '智能马桶',
    // 影音与娱乐系统
    tv: '智能电视',
    speaker: '智能音箱',
    smart_mirror: '智能魔镜',
    projector_screen: '智能投影幕布',
    ambilight: '智能屏幕氛围灯带',
    smart_bike: '智能健身单车',
  }
  return names[type] || '未知设备'
}

const sendCommand = (cmd: string, params: any = {}) => {
  console.log('🎯 DeviceControlPanel.sendCommand called:', cmd, params)
  const topic = `smart/home/control/${props.device.id}`
  const message = JSON.stringify({ cmd, params })
  console.log('📤 Publishing to topic:', topic, 'message:', message)
  mqttStore.publish(topic, message)
}
</script>

<style scoped>
.control-panel {
  padding: 20px;
}

.device-info {
  background: #f5f5f5;
  padding: 15px;
  border-radius: 8px;
}

.info-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
}

.info-row:last-child {
  margin-bottom: 0;
}

.label {
  color: #666;
  font-size: 14px;
}

.value {
  color: #333;
  font-size: 14px;
  font-weight: 500;
}

.actions {
  display: flex;
  justify-content: center;
}
</style>