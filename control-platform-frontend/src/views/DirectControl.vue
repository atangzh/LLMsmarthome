<template>
  <div class="direct-control-container">
    <el-card class="main-card">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <el-icon><Monitor /></el-icon>
            <span>设备直接控制</span>
          </div>
          <div class="header-right">
            <el-button type="primary" size="small" @click="goToDashboard">
              <el-icon><Monitor /></el-icon>
              仪表板
            </el-button>
            <el-button type="success" size="small" @click="goToVoiceControl">
              <el-icon><Microphone /></el-icon>
              语音控制
            </el-button>
            <span class="user-info">{{ user?.fullName || user?.username }}</span>
            <el-button type="danger" size="small" @click="handleLogout">
              <el-icon><SwitchButton /></el-icon>
              退出
            </el-button>
          </div>
        </div>
      </template>

      <div class="control-content">
        <el-row :gutter="20">
          <el-col :span="24">
            <el-alert
              title="直接控制模式"
              type="info"
              description="在此页面，您可以直接点击设备进行控制，无需通过语音识别。适合快速操作和精确控制。"
              :closable="false"
              style="margin-bottom: 20px"
            />
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="6" v-for="device in devices" :key="device.deviceId">
            <el-card class="device-card" shadow="hover" @click="selectDevice(device)">
              <div class="device-icon">
                <el-icon :size="40" :color="device.status === 'on' ? '#67C23A' : '#909399'">
                  <component :is="getDeviceIcon(device.type)" />
                </el-icon>
              </div>
              <div class="device-info">
                <div class="device-name">{{ device.deviceName }}</div>
                <div class="device-type">{{ getDeviceTypeName(device.type) }}</div>
                <el-tag :type="device.status === 'on' ? 'success' : 'info'" size="small">
                  {{ device.status === 'on' ? '开启' : '关闭' }}
                </el-tag>
              </div>
            </el-card>
          </el-col>
        </el-row>

        <el-dialog v-model="controlDialogVisible" :title="selectedDevice?.deviceName" width="500px">
          <el-form :model="controlForm" label-width="100px">
            <el-form-item label="设备状态">
              <el-switch
                v-model="controlForm.power"
                active-text="开启"
                inactive-text="关闭"
                @change="handlePowerChange"
              />
            </el-form-item>

            <el-form-item v-if="deviceProperties.temperature !== undefined" label="温度">
              <el-slider
                v-model="controlForm.temperature"
                :min="16"
                :max="30"
                :step="1"
                show-input
                @change="handlePropertyChange('temperature', $event)"
              />
            </el-form-item>

            <el-form-item v-if="deviceProperties.brightness !== undefined" label="亮度">
              <el-slider
                v-model="controlForm.brightness"
                :min="0"
                :max="100"
                :step="5"
                show-input
                @change="handlePropertyChange('brightness', $event)"
              />
            </el-form-item>

            <el-form-item v-if="deviceProperties.volume !== undefined" label="音量">
              <el-slider
                v-model="controlForm.volume"
                :min="0"
                :max="100"
                :step="5"
                show-input
                @change="handlePropertyChange('volume', $event)"
              />
            </el-form-item>

            <el-form-item v-if="deviceProperties.openPercent !== undefined" label="开合度">
              <el-slider
                v-model="controlForm.openPercent"
                :min="0"
                :max="100"
                :step="10"
                show-input
                @change="handlePropertyChange('openPercent', $event)"
              />
            </el-form-item>
          </el-form>

          <template #footer>
            <el-button @click="controlDialogVisible = false">关闭</el-button>
            <el-button type="primary" @click="applyControl">应用</el-button>
          </template>
        </el-dialog>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import { voiceControlApi } from '@/api/voice'
import { logout } from '@/api/auth'
import api from '@/api/auth'

const router = useRouter()
const user = ref<any>(null)

const {
  Monitor, Microphone, SwitchButton, CircleCheck, VideoPlay, Lightbulb, WindPower,
  WaterCup, Sunny, DataLine, Lock, VideoCamera, Warning, View, Doorbell, Bell,
  Box, CoffeeCup, ToiletPaper, Bicycle, Mirror, Management
} = ElementPlusIconsVue

interface Device {
  deviceId: string
  deviceName: string
  status: string
  type: string
  properties?: any
}

const devices = ref<Device[]>([])
const selectedDevice = ref<Device | null>(null)
const controlDialogVisible = ref(false)

const controlForm = ref({
  power: false,
  temperature: 24,
  brightness: 50,
  volume: 50,
  openPercent: 0
})

const deviceProperties = computed(() => {
  if (!selectedDevice.value?.properties) {
    return {}
  }
  return selectedDevice.value.properties
})

onMounted(async () => {
  await loadUserInfo()
  await loadDevices()
})

const loadUserInfo = () => {
  const userStr = localStorage.getItem('user')
  if (userStr) {
    user.value = JSON.parse(userStr)
  } else {
    ElMessage.error('未登录，请先登录')
    router.push('/login')
  }
}

const loadDevices = async () => {
  try {
    const userId = user.value?.id
    if (!userId) {
      console.error('用户ID不存在')
      return
    }
    const response = await api.get(`/devices/user/${userId}`)
    const data = response.data || []
    devices.value = data.map((d: any) => ({
      deviceId: d.id,
      deviceName: d.name,
      status: d.status,
      type: d.type || 'unknown',
      properties: d.properties
    }))
  } catch (error) {
    console.error('加载设备列表失败:', error)
    ElMessage.error('加载设备列表失败')
  }
}

const selectDevice = (device: Device) => {
  selectedDevice.value = device
  controlForm.value.power = device.status === 'on'
  
  if (device.properties) {
    controlForm.value.temperature = device.properties.temperature || 24
    controlForm.value.brightness = device.properties.brightness || 50
    controlForm.value.volume = device.properties.volume || 50
    controlForm.value.openPercent = device.properties.openPercent || 0
  }
  
  controlDialogVisible.value = true
}

const handlePowerChange = async (value: string | number | boolean) => {
  if (!selectedDevice.value) return

  const boolValue = Boolean(value)

  try {
    await voiceControlApi.sendCommand(
      selectedDevice.value.deviceId,
      value ? 'on' : 'off',
      {}
    )
    ElMessage.success(`设备已${value ? '开启' : '关闭'}`)
    await loadDevices()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handlePropertyChange = async (property: string, value: number | number[]) => {
  if (!selectedDevice.value) return

  const numValue = Array.isArray(value) ? value[0] : value

  try {
    await voiceControlApi.sendCommand(
      selectedDevice.value.deviceId,
      'setProperty',
      { [property]: numValue }
    )
    ElMessage.success('属性已更新')
    await loadDevices()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const applyControl = async () => {
  if (!selectedDevice.value) return
  
  try {
    await voiceControlApi.sendCommand(
      selectedDevice.value.deviceId,
      controlForm.value.power ? 'on' : 'off',
      {
        temperature: controlForm.value.temperature,
        brightness: controlForm.value.brightness,
        volume: controlForm.value.volume,
        openPercent: controlForm.value.openPercent
      }
    )
    ElMessage.success('控制已应用')
    controlDialogVisible.value = false
    await loadDevices()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const handleLogout = () => {
  logout()
}

const goToDashboard = () => {
  router.push('/dashboard')
}

const goToVoiceControl = () => {
  router.push('/voice')
}

const getDeviceIcon = (type: string) => {
  const iconMap: Record<string, any> = {
    // 照明系统
    'ceiling_light': Lightbulb,
    'light_strip': Lightbulb,
    'desk_lamp': Lightbulb,
    'curtain': CircleCheck,
    'window_tint': CircleCheck,
    'sleep_aid_lamp': Lightbulb,
    'floor_strip': Lightbulb,
    'light': Lightbulb,
    // 环境系统
    'air_conditioner': WindPower,
    'air_purifier': WindPower,
    'humidifier': WaterCup,
    'heater': Sunny,
    'window_actuator': CircleCheck,
    'air_monitor': DataLine,
    'towel_heater': Sunny,
    // 安全系统
    'smart_lock': Lock,
    'camera': VideoCamera,
    'smoke_detector': Warning,
    'motion_sensor': View,
    'water_leak_sensor': WaterCup,
    'door_sensor': Doorbell,
    'smart_doorbell': Bell,
    'smart_safe': Lock,
    'vibration_sensor': Bell,
    // 厨电与卫浴系统
    'refrigerator': Box,
    'water_heater': WaterCup,
    'washing_machine': Box,
    'coffee_maker': CoffeeCup,
    'smart_toilet': ToiletPaper,
    'laundry_center': Box,
    'smart_oven': Box,
    'smart_bathtub': WaterCup,
    // 影音与娱乐系统
    'smart_tv': VideoPlay,
    'tv': VideoPlay,
    'smart_speaker': Microphone,
    'speaker': Microphone,
    'smart_mirror': Mirror,
    'projector_screen': VideoPlay,
    'ambilight': Lightbulb,
    'smart_bike': Bicycle
  }
  return iconMap[type] || Monitor
}

const getDeviceTypeName = (type: string) => {
  const typeMap: Record<string, string> = {
    // 照明系统
    'ceiling_light': '顶灯',
    'light_strip': '灯带',
    'desk_lamp': '台灯',
    'curtain': '窗帘',
    'window_tint': '调光玻璃',
    'sleep_aid_lamp': '助眠灯',
    'floor_strip': '地脚灯',
    'light': '灯具',
    // 环境系统
    'air_conditioner': '空调',
    'air_purifier': '空气净化器',
    'humidifier': '加湿器',
    'heater': '取暖器',
    'window_actuator': '开窗器',
    'air_monitor': '空气监测仪',
    'towel_heater': '毛巾架',
    // 安全系统
    'smart_lock': '智能门锁',
    'camera': '摄像头',
    'smoke_detector': '烟雾报警器',
    'motion_sensor': '人体感应器',
    'water_leak_sensor': '水浸传感器',
    'door_sensor': '门窗传感器',
    'smart_doorbell': '智能门铃',
    'smart_safe': '智能保险箱',
    'vibration_sensor': '震动传感器',
    // 厨电与卫浴系统
    'refrigerator': '冰箱',
    'water_heater': '热水器',
    'washing_machine': '洗衣机',
    'coffee_maker': '咖啡机',
    'smart_toilet': '智能马桶',
    'laundry_center': '洗护中心',
    'smart_oven': '智能烤箱',
    'smart_bathtub': '智能浴缸',
    // 影音与娱乐系统
    'smart_tv': '智能电视',
    'tv': '电视',
    'smart_speaker': '智能音箱',
    'speaker': '音箱',
    'smart_mirror': '智能魔镜',
    'projector_screen': '投影幕布',
    'ambilight': '氛围灯',
    'smart_bike': '动感单车'
  }
  return typeMap[type] || type
}
</script>

<style scoped>
.direct-control-container {
  padding: 20px;
}

.main-card {
  min-height: calc(100vh - 40px);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 18px;
  font-weight: bold;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 8px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.user-info {
  font-size: 14px;
  color: #666;
}

.control-content {
  padding: 10px 0;
}

.device-card {
  margin-bottom: 20px;
  cursor: pointer;
  transition: transform 0.3s, box-shadow 0.3s;
}

.device-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.device-icon {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 20px 0;
}

.device-info {
  text-align: center;
  padding: 10px 0;
}

.device-name {
  font-size: 16px;
  font-weight: bold;
  margin-bottom: 8px;
}

.device-type {
  font-size: 14px;
  color: #666;
  margin-bottom: 12px;
}
</style>