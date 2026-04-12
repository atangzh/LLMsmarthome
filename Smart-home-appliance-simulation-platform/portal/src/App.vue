<template>
  <div id="app">
    <el-container class="layout-container">
      <el-header class="header">
        <h1>🏠 智能家居可视化仿真器</h1>
        <div class="header-right">
          <el-tag v-if="authStore.isLoggedIn" type="info" class="user-tag">
            👤 {{ authStore.username }}
          </el-tag>
          <el-button v-if="authStore.isLoggedIn" size="small" type="primary" @click="addAllDevicesTestMode" style="margin-right: 5px;">
            添加所有设备
          </el-button>
          <el-tag :type="mqttStore.isConnected ? 'success' : 'danger'" class="mqtt-tag">
            {{ mqttStore.isConnected ? '● MQTT 已连接' : '○ MQTT 未连接' }}
          </el-tag>
          <el-button v-if="authStore.isLoggedIn" type="primary" size="small" @click="showSettings = true">
            设置
          </el-button>
          <el-button v-if="authStore.isLoggedIn" type="danger" size="small" @click="handleLogout">
            退出
          </el-button>
        </div>
      </el-header>
      
      <el-container class="main-container">
        <router-view />
      </el-container>
    </el-container>

    <!-- 设置对话框 -->
    <el-dialog v-model="showSettings" title="设置" width="500px">
      <el-form label-width="120px">
        <el-form-item label="MQTT Broker">
          <el-input v-model="mqttStore.brokerUrl" placeholder="ws://localhost:8083/mqtt" />
        </el-form-item>
        <el-form-item label="连接状态">
          <el-tag :type="mqttStore.isConnected ? 'success' : 'danger'">
            {{ mqttStore.isConnected ? '已连接' : '未连接' }}
          </el-tag>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showSettings = false">关闭</el-button>
        <el-button type="primary" @click="reconnectMqtt">重新连接</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useMqttStore } from '@/stores/mqtt'
import { useDeviceStore } from '@/stores/device'
import { useAuthStore } from '@/stores/auth'
import { deviceApi } from '@/api/device'
import { ElMessage } from 'element-plus'
import type { Device } from '@/types/device'

const mqttStore = useMqttStore()
const deviceStore = useDeviceStore()
const authStore = useAuthStore()
const showSettings = ref(false)

const handleLogout = () => {
  authStore.logout()
  window.location.href = '/login'
}

// 设备名称映射
const deviceNames: Record<string, string> = {
  ceiling_light: '智能顶灯',
  light_strip: '智能灯带',
  desk_lamp: '智能台灯',
  curtain: '智能窗帘',
  window_tint: '智能变色玻璃',
  sleep_aid_lamp: '智能床头呼吸灯',
  floor_strip: '智能感应踢脚灯',
  air_conditioner: '智能空调',
  air_purifier: '空气净化器',
  humidifier: '加湿器',
  heater: '电暖器',
  window_actuator: '智能开窗器',
  air_monitor: '空气质量监测仪',
  towel_heater: '智能电毛巾架',
  smart_lock: '智能门锁',
  camera: '智能摄像头',
  smoke_detector: '烟雾探测器',
  motion_sensor: '人体感应器',
  smart_doorbell: '智能猫眼/门铃',
  smart_safe: '智能保险箱',
  vibration_sensor: '智能震动传感器',
  refrigerator: '智能冰箱',
  water_heater: '热水器',
  washing_machine: '洗衣机',
  laundry_center: '智能洗烘一体机',
  smart_oven: '智能蒸烤箱',
  smart_bathtub: '智能浴缸',
  tv: '智能电视',
  speaker: '智能音箱',
  projector_screen: '智能电动幕布',
  ambilight: '智能屏幕氛围灯带',
  smart_bike: '智能健身单车'
}

onMounted(() => {
  mqttStore.connect()
})

const reconnectMqtt = () => {
  mqttStore.disconnect()
  setTimeout(() => {
    mqttStore.connect()
  }, 500)
}

// 全部设备测试模式
const addAllDevicesTestMode = async () => {
  // 所有设备类型列表
  const allDeviceTypes = [
    'ceiling_light', 'light_strip', 'desk_lamp', 'curtain', 'window_tint', 'sleep_aid_lamp', 'floor_strip',
    'air_conditioner', 'air_purifier', 'humidifier', 'heater', 'window_actuator', 'air_monitor', 'towel_heater',
    'smart_lock', 'camera', 'smoke_detector', 'motion_sensor', 'smart_doorbell', 'smart_safe', 'vibration_sensor',
    'refrigerator', 'water_heater', 'washing_machine', 'laundry_center', 'smart_oven', 'smart_bathtub',
    'tv', 'speaker', 'projector_screen', 'ambilight', 'smart_bike'
  ]

  // 计算网格布局参数
  const deviceSpacing = 120 // 设备之间的间距
  const startX = 50 // 起始X坐标
  const startY = 50 // 起始Y坐标
  const cols = 5 // 每行设备数量

  try {
    ElMessage.info('正在添加所有设备...')
    
    for (let i = 0; i < allDeviceTypes.length; i++) {
      const deviceType = allDeviceTypes[i]
      
      // 计算设备位置（网格布局）
      const col = i % cols
      const row = Math.floor(i / cols)
      const x = startX + col * deviceSpacing
      const y = startY + row * deviceSpacing

      // 生成设备ID
      const deviceId = `${deviceType}_test_${Date.now()}_${i}`
      
      // 创建设备
      const newDevice: Device = {
        id: deviceId,
        userId: authStore.userId || 0,
        name: deviceNames[deviceType] || '未知设备',
        type: deviceType as any,
        status: 'off',
        position: { x, y },
        properties: {},
        isRunning: false,
        createdAt: new Date().toISOString()
      }

      // 调用后端API创建设备
      await deviceApi.createDevice(newDevice)
      // 添加到本地store
      deviceStore.addDevice(newDevice)
      // 启动仿真器
      await deviceApi.startDevice(deviceId)
      newDevice.isRunning = true
      
      // 发布设备状态到MQTT，让控制平台同步
      const statusTopic = `smart/home/status/${deviceId}`
      const statusPayload = JSON.stringify({
        deviceId: deviceId,
        name: newDevice.name,
        type: deviceType,
        status: newDevice.status,
        isRunning: newDevice.isRunning,
        properties: newDevice.properties,
        position: { x, y }
      })
      mqttStore.publish(statusTopic, statusPayload)
      
      // 添加小延迟，避免请求过快
      await new Promise(resolve => setTimeout(resolve, 100))
    }
    
    ElMessage.success(`已成功添加 ${allDeviceTypes.length} 个设备到画布`)
  } catch (error) {
    ElMessage.error('添加设备失败')
    console.error(error)
  }
}
</script>

<style scoped>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

.layout-container {
  height: 100vh;
  overflow: hidden;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 0 30px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.1);
}

.header h1 {
  margin: 0;
  font-size: 22px;
  font-weight: 600;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 15px;
}

.mqtt-tag {
  font-size: 13px;
}

.user-tag {
  font-size: 13px;
}

.main-container {
  height: calc(100vh - 60px);
  overflow: hidden;
}
</style>

<style>
body {
  margin: 0;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
}

#app {
  height: 100vh;
}
</style>
