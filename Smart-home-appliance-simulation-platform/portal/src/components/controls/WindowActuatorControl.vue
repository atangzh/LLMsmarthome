<template>
  <div class="window-actuator-control">
    <h4>🪟 智能开窗器控制</h4>
    
    <!-- 开关 -->
    <div class="control-item">
      <span class="control-label">电源开关</span>
      <el-switch v-model="isOn" @change="togglePower" size="large" />
    </div>

    <!-- 窗户角度显示 -->
    <div class="angle-display">
      <div class="angle-value">{{ angle }}°</div>
      <div class="angle-label">窗户开启角度</div>
    </div>

    <!-- 角度调节 -->
    <div class="control-item">
      <span class="control-label">开启角度: {{ angle }}°</span>
      <el-slider
        v-model="angle"
        @change="setAngle"
        :disabled="!isOn || rainSensor"
        :min="0"
        :max="90"
        :marks="{ 0: '关闭', 30: '30°', 60: '60°', 90: '完全打开' }"
      />
    </div>

    <!-- 传感器状态 -->
    <div class="sensor-status">
      <div class="sensor-item">
        <span class="sensor-label">🌧️ 雨水传感器</span>
        <el-tag :type="rainSensor ? 'danger' : 'success'">
          {{ rainSensor ? '检测到雨水' : '无雨水' }}
        </el-tag>
      </div>
      <div class="sensor-item">
        <span class="sensor-label">💨 风速</span>
        <el-tag type="info">{{ windSpeed }} km/h</el-tag>
      </div>
    </div>

    <el-alert
      v-if="rainSensor"
      title="检测到下雨，窗户已自动关闭并锁定"
      type="warning"
      :closable="false"
      style="margin-top: 10px"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import type { Device } from '@/types/device'

const props = defineProps<{ device: Device }>()
const emit = defineEmits(['command'])

const isOn = ref(props.device.status === 'on')
const angle = ref(props.device.properties?.angle || 0)
const rainSensor = ref(props.device.properties?.rainSensor || false)
const windSpeed = ref(props.device.properties?.windSpeed || 0)

// 监听设备状态变化
watch(() => props.device, (newDevice) => {
  if (newDevice) {
    isOn.value = newDevice.status === 'on'
    if (newDevice.properties) {
      angle.value = newDevice.properties.angle || 0
      rainSensor.value = newDevice.properties.rainSensor || false
      windSpeed.value = newDevice.properties.windSpeed || 0
    }
  }
}, { deep: true })

const togglePower = () => {
  emit('command', 'toggle')
}

const setAngle = (value: number) => {
  if (!rainSensor.value) {
    emit('command', 'setAngle', { angle: value })
  }
}
</script>

<style scoped>
.window-actuator-control h4 {
  margin: 0 0 20px 0;
}

.control-item {
  margin-bottom: 20px;
}

.control-label {
  display: block;
  margin-bottom: 10px;
  color: #666;
}

.angle-display {
  text-align: center;
  margin: 30px 0;
  padding: 20px;
  background: linear-gradient(135deg, #89f7fe 0%, #66a6ff 100%);
  border-radius: 8px;
  color: white;
}

.angle-value {
  font-size: 48px;
  font-weight: bold;
}

.angle-label {
  font-size: 14px;
  margin-top: 5px;
}

.sensor-status {
  background: #f5f5f5;
  padding: 15px;
  border-radius: 8px;
  margin-bottom: 20px;
}

.sensor-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.sensor-item:last-child {
  margin-bottom: 0;
}

.sensor-label {
  color: #666;
  font-size: 14px;
}
</style>
