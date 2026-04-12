<template>
  <div class="air-monitor-control">
    <h4>🌬️ 空气质量监测仪控制</h4>
    
    <!-- 开关 -->
    <div class="control-item">
      <span class="control-label">电源开关</span>
      <el-switch v-model="isOn" @change="togglePower" size="large" />
    </div>

    <!-- AQI显示 -->
    <div class="aqi-display" :class="getAqiLevel(aqi).class">
      <div class="aqi-value">{{ aqi }}</div>
      <div class="aqi-label">空气质量指数 (AQI)</div>
      <div class="aqi-status">{{ getAqiLevel(aqi).text }}</div>
    </div>

    <!-- 环境数据 -->
    <div class="env-data">
      <div class="data-row">
        <div class="data-item">
          <div class="data-icon">🌡️</div>
          <div class="data-info">
            <div class="data-label">温度</div>
            <div class="data-value">{{ temperature }}°C</div>
          </div>
        </div>
        <div class="data-item">
          <div class="data-icon">💧</div>
          <div class="data-info">
            <div class="data-label">湿度</div>
            <div class="data-value">{{ humidity }}%</div>
          </div>
        </div>
      </div>
      
      <div class="data-row">
        <div class="data-item">
          <div class="data-icon">💨</div>
          <div class="data-info">
            <div class="data-label">CO₂</div>
            <div class="data-value">{{ co2 }} ppm</div>
          </div>
        </div>
        <div class="data-item">
          <div class="data-icon">⚠️</div>
          <div class="data-info">
            <div class="data-label">甲醛</div>
            <div class="data-value">{{ hcho }} mg/m³</div>
          </div>
        </div>
      </div>
    </div>

    <el-alert
      v-if="aqi > 150"
      title="空气质量较差，建议开启空气净化器"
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
const aqi = ref(props.device.properties?.aqi || 50)
const co2 = ref(props.device.properties?.co2 || 400)
const hcho = ref(props.device.properties?.hcho || 0.02)
const temperature = ref(props.device.properties?.temperature || 22.0)
const humidity = ref(props.device.properties?.humidity || 50)

// 监听设备状态变化
watch(() => props.device.properties, (newProps) => {
  if (newProps) {
    aqi.value = newProps.aqi || 50
    co2.value = newProps.co2 || 400
    hcho.value = newProps.hcho || 0.02
    temperature.value = newProps.temperature || 22.0
    humidity.value = newProps.humidity || 50
  }
}, { deep: true })

const togglePower = () => {
  emit('command', 'toggle')
}

const getAqiLevel = (value: number) => {
  if (value <= 50) return { text: '优', class: 'aqi-excellent' }
  if (value <= 100) return { text: '良', class: 'aqi-good' }
  if (value <= 150) return { text: '轻度污染', class: 'aqi-moderate' }
  if (value <= 200) return { text: '中度污染', class: 'aqi-unhealthy' }
  if (value <= 300) return { text: '重度污染', class: 'aqi-very-unhealthy' }
  return { text: '严重污染', class: 'aqi-hazardous' }
}
</script>

<style scoped>
.air-monitor-control h4 {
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

.aqi-display {
  text-align: center;
  margin: 30px 0;
  padding: 20px;
  border-radius: 8px;
  color: white;
  transition: all 0.3s;
}

.aqi-excellent { background: linear-gradient(135deg, #00b09b 0%, #96c93d 100%); }
.aqi-good { background: linear-gradient(135deg, #FFD700 0%, #FFA500 100%); }
.aqi-moderate { background: linear-gradient(135deg, #FF8C00 0%, #FF6347 100%); }
.aqi-unhealthy { background: linear-gradient(135deg, #FF4500 0%, #DC143C 100%); }
.aqi-very-unhealthy { background: linear-gradient(135deg, #8B008B 0%, #4B0082 100%); }
.aqi-hazardous { background: linear-gradient(135deg, #800000 0%, #8B0000 100%); }

.aqi-value {
  font-size: 48px;
  font-weight: bold;
}

.aqi-label {
  font-size: 14px;
  margin-top: 5px;
}

.aqi-status {
  font-size: 18px;
  margin-top: 10px;
  font-weight: 600;
}

.env-data {
  background: #f5f5f5;
  padding: 15px;
  border-radius: 8px;
  margin-bottom: 20px;
}

.data-row {
  display: flex;
  gap: 10px;
  margin-bottom: 10px;
}

.data-row:last-child {
  margin-bottom: 0;
}

.data-item {
  flex: 1;
  display: flex;
  align-items: center;
  background: white;
  padding: 10px;
  border-radius: 6px;
}

.data-icon {
  font-size: 24px;
  margin-right: 10px;
}

.data-info {
  flex: 1;
}

.data-label {
  font-size: 12px;
  color: #999;
}

.data-value {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  margin-top: 2px;
}
</style>
