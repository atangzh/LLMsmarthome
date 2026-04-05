<template>
  <div class="device-control">
    <h2>设备控制</h2>
    <div v-if="deviceStore.selectedDevice">
      <el-card>
        <template #header>
          <div class="device-header">
            <span>{{ deviceStore.selectedDevice.name }}</span>
            <el-tag>{{ deviceStore.selectedDevice.type }}</el-tag>
          </div>
        </template>
        
        <!-- 空调控制面板 -->
        <div v-if="deviceStore.selectedDevice.type === 'air_conditioner'" class="ac-control">
          <div class="temp-display">
            <span class="temp-value">{{ temperature }}℃</span>
          </div>
          <div class="control-buttons">
            <el-button @click="adjustTemp(-1)">-</el-button>
            <el-button @click="adjustTemp(1)">+</el-button>
          </div>
          <el-button type="primary" @click="toggleDevice">
            {{ deviceStore.selectedDevice.status === 'on' ? '关闭' : '开启' }}
          </el-button>
        </div>
        
        <!-- 其他设备类型的控制面板 -->
      </el-card>
    </div>
    <el-empty v-else description="请选择一个设备" />
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import { useDeviceStore } from '@/stores/device'
import { useMqttStore } from '@/stores/mqtt'

const deviceStore = useDeviceStore()
const mqttStore = useMqttStore()
const temperature = ref(25)

watch(() => deviceStore.selectedDevice, (device) => {
  if (device && device.properties.temp) {
    temperature.value = device.properties.temp
  }
})

const toggleDevice = () => {
  if (!deviceStore.selectedDevice) return
  
  const topic = `smart/home/control/${deviceStore.selectedDevice.id}`
  const message = JSON.stringify({ cmd: 'toggle' })
  mqttStore.publish(topic, message)
}

const adjustTemp = (delta: number) => {
  if (!deviceStore.selectedDevice) return
  
  const topic = `smart/home/control/${deviceStore.selectedDevice.id}`
  const message = JSON.stringify({
    cmd: 'adjust_temp',
    params: { delta }
  })
  mqttStore.publish(topic, message)
}
</script>

<style scoped>
.device-control {
  padding: 20px;
}

.device-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.ac-control {
  text-align: center;
}

.temp-display {
  margin: 30px 0;
}

.temp-value {
  font-size: 48px;
  font-weight: bold;
  color: #409eff;
}

.control-buttons {
  margin: 20px 0;
}

.control-buttons .el-button {
  width: 60px;
  height: 60px;
  font-size: 24px;
  margin: 0 10px;
}
</style>
