<template>
  <div class="device-manage">
    <h2>设备管理</h2>
    <el-button type="primary" @click="showAddDialog = true">添加设备</el-button>
    
    <!-- 添加设备对话框 -->
    <el-dialog v-model="showAddDialog" title="添加设备" width="500px">
      <el-form :model="newDevice" label-width="100px">
        <el-form-item label="设备ID">
          <el-input v-model="newDevice.id" placeholder="例如: ac_001" />
        </el-form-item>
        <el-form-item label="设备名称">
          <el-input v-model="newDevice.name" placeholder="例如: 客厅空调" />
        </el-form-item>
        <el-form-item label="设备类型">
          <el-select v-model="newDevice.type" placeholder="请选择">
            <el-option-group label="照明系统">
              <el-option label="智能顶灯" value="ceiling_light" />
              <el-option label="灯带" value="light_strip" />
              <el-option label="台灯" value="desk_lamp" />
              <el-option label="窗帘" value="curtain" />
              <el-option label="调光玻璃" value="window_tint" />
              <el-option label="助眠灯" value="sleep_aid_lamp" />
              <el-option label="地脚灯带" value="floor_strip" />
            </el-option-group>
            <el-option-group label="环境系统">
              <el-option label="空调" value="air_conditioner" />
              <el-option label="空气净化器" value="air_purifier" />
              <el-option label="加湿器" value="humidifier" />
              <el-option label="电暖器" value="heater" />
              <el-option label="智能窗户" value="window_actuator" />
              <el-option label="空气监测" value="air_monitor" />
              <el-option label="毛巾加热架" value="towel_heater" />
            </el-option-group>
            <el-option-group label="安全系统">
              <el-option label="智能门锁" value="smart_lock" />
              <el-option label="摄像头" value="camera" />
              <el-option label="烟雾探测器" value="smoke_detector" />
              <el-option label="人体感应器" value="motion_sensor" />
              <el-option label="水浸传感器" value="water_leak_sensor" />
              <el-option label="门磁传感器" value="door_sensor" />
              <el-option label="智能门铃" value="smart_doorbell" />
              <el-option label="保险箱" value="smart_safe" />
              <el-option label="震动传感器" value="vibration_sensor" />
            </el-option-group>
            <el-option-group label="厨电与卫浴">
              <el-option label="冰箱" value="refrigerator" />
              <el-option label="热水器" value="water_heater" />
              <el-option label="洗衣机" value="washing_machine" />
              <el-option label="咖啡机" value="coffee_maker" />
              <el-option label="智能马桶" value="smart_toilet" />
              <el-option label="洗烘中心" value="laundry_center" />
              <el-option label="智能烤箱" value="smart_oven" />
              <el-option label="智能浴缸" value="smart_bathtub" />
            </el-option-group>
            <el-option-group label="影音与娱乐">
              <el-option label="智能电视" value="smart_tv" />
              <el-option label="智能音箱" value="smart_speaker" />
              <el-option label="智能魔镜" value="smart_mirror" />
              <el-option label="投影幕布" value="projector_screen" />
              <el-option label="氛围灯" value="ambilight" />
              <el-option label="智能单车" value="smart_bike" />
            </el-option-group>
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAddDialog = false">取消</el-button>
        <el-button type="primary" @click="handleAddDevice">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { useDeviceStore } from '@/stores/device'
import { useMqttStore } from '@/stores/mqtt'
import { ElMessage } from 'element-plus'
import type { Device } from '@/types/device'

const deviceStore = useDeviceStore()
const mqttStore = useMqttStore()
const showAddDialog = ref(false)
const newDevice = ref({
  id: '',
  name: '',
  type: 'air_conditioner'
})

// 计算新设备的自动排列位置
const calculateAutoPosition = (): { x: number, y: number } => {
  const existingDevices = deviceStore.devices
  const canvasWidth = 800 // 画布宽度
  const canvasHeight = 600 // 画布高度
  const deviceWidth = 80 // 设备图标宽度
  const deviceHeight = 80 // 设备图标高度
  const gap = 20 // 设备间距
  
  // 如果没有现有设备，从左上角开始
  if (existingDevices.length === 0) {
    return { x: 50, y: 50 }
  }
  
  // 尝试找到一个不重叠的位置
  const cols = Math.floor((canvasWidth - 100) / (deviceWidth + gap))
  
  for (let row = 0; row < 10; row++) {
    for (let col = 0; col < cols; col++) {
      const x = 50 + col * (deviceWidth + gap)
      const y = 50 + row * (deviceHeight + gap)
      
      // 检查这个位置是否与现有设备重叠
      const isOverlapping = existingDevices.some(d => {
        const dx = Math.abs(d.position.x - x)
        const dy = Math.abs(d.position.y - y)
        return dx < deviceWidth && dy < deviceHeight
      })
      
      if (!isOverlapping) {
        return { x, y }
      }
    }
  }
  
  // 如果找不到不重叠的位置，使用随机位置
  return {
    x: 50 + Math.random() * (canvasWidth - 150),
    y: 50 + Math.random() * (canvasHeight - 150)
  }
}

const handleAddDevice = async () => {
  try {
    // 计算自动排列位置
    const position = calculateAutoPosition()
    
    const device: Device = {
      ...newDevice.value,
      status: 'off',
      position: position,
      properties: {},
      isRunning: false,
      createdAt: new Date().toISOString(),
      userId: 1
    } as Device

    // 通过MQTT发送设备创建请求（包含位置信息）
    const createRequest = {
      deviceId: device.id,
      deviceType: device.type,
      deviceName: device.name,
      position: position
    }
    mqttStore.publish('smart/home/device/create', JSON.stringify(createRequest))
    
    // 等待一段时间，让后端创建设备仿真器
    await new Promise(resolve => setTimeout(resolve, 1000))
    
    // 将设备添加到本地存储
    deviceStore.addDevice(device)
    ElMessage.success('设备添加成功')
    showAddDialog.value = false
    
    // 重置表单
    newDevice.value = {
      id: '',
      name: '',
      type: 'air_conditioner'
    }
  } catch (error) {
    console.error('添加设备失败:', error)
    ElMessage.error('添加设备失败')
  }
}
</script>

<style scoped>
.device-manage {
  padding: 20px;
}
</style>
