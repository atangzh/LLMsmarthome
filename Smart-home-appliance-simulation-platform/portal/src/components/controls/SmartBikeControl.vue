<template>
  <div class="smart-bike-control">
    <h4>🚴 智能健身单车控制</h4>
    
    <!-- 开关 -->
    <div class="control-item">
      <span class="control-label">电源开关</span>
      <el-switch v-model="isOn" @change="togglePower" size="large" />
    </div>

    <!-- 运动数据显示 -->
    <div class="stats-grid">
      <div class="stat-card">
        <div class="stat-icon">⚡</div>
        <div class="stat-value">{{ rpm }}</div>
        <div class="stat-label">转速 (RPM)</div>
      </div>
      <div class="stat-card">
        <div class="stat-icon">🔥</div>
        <div class="stat-value">{{ calories }}</div>
        <div class="stat-label">卡路里 (kcal)</div>
      </div>
      <div class="stat-card">
        <div class="stat-icon">📏</div>
        <div class="stat-value">{{ distance }}</div>
        <div class="stat-label">距离 (km)</div>
      </div>
      <div class="stat-card">
        <div class="stat-icon">⏱️</div>
        <div class="stat-value">{{ formatDuration(duration) }}</div>
        <div class="stat-label">时长</div>
      </div>
    </div>

    <!-- 阻力控制 -->
    <div class="control-item">
      <span class="control-label">阻力等级: {{ resistance }}</span>
      <el-slider
        v-model="resistance"
        @change="setResistance"
        :disabled="!isOn"
        :min="1"
        :max="32"
        :marks="{ 1: '1', 8: '8', 16: '16', 24: '24', 32: '32' }"
        show-stops
      />
    </div>

    <!-- 阻力等级说明 -->
    <div class="resistance-info">
      <el-tag v-if="resistance <= 8" type="success" size="small">轻松模式</el-tag>
      <el-tag v-else-if="resistance <= 16" type="warning" size="small">标准模式</el-tag>
      <el-tag v-else-if="resistance <= 24" type="danger" size="small">挑战模式</el-tag>
      <el-tag v-else type="danger" effect="dark" size="small">极限模式</el-tag>
    </div>

    <!-- 操作按钮 -->
    <div class="control-item">
      <el-button 
        type="primary" 
        @click="resetData" 
        :disabled="!isOn"
        style="width: 100%"
      >
        重置运动数据
      </el-button>
    </div>

    <el-alert
      v-if="isOn"
      title="运动提示：请根据自身情况调整阻力等级，注意运动安全"
      type="info"
      :closable="false"
      style="margin-top: 15px"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import type { Device } from '@/types/device'

const props = defineProps<{ device: Device }>()
const emit = defineEmits(['command'])

const isOn = ref(props.device.status === 'on')
const rpm = ref(props.device.properties?.rpm || 0)
const resistance = ref(props.device.properties?.resistance || 1)
const calories = ref(props.device.properties?.calories || 0)
const distance = ref(props.device.properties?.distance || 0)
const duration = ref(props.device.properties?.duration || 0)

const togglePower = () => {
  emit('command', 'toggle')
}

const setResistance = (value: number) => {
  emit('command', 'setResistance', { resistance: value })
}

const resetData = () => {
  emit('command', 'reset', {})
}

const formatDuration = (seconds: number) => {
  const mins = Math.floor(seconds / 60)
  const secs = seconds % 60
  return `${mins}:${secs.toString().padStart(2, '0')}`
}

// 监听设备属性变化
watch(() => props.device.properties, (newProps) => {
  if (newProps) {
    isOn.value = props.device.status === 'on'
    rpm.value = newProps.rpm ?? rpm.value
    resistance.value = newProps.resistance ?? resistance.value
    calories.value = newProps.calories ?? calories.value
    distance.value = newProps.distance ?? distance.value
    duration.value = newProps.duration ?? duration.value
  }
}, { deep: true })
</script>

<style scoped>
.smart-bike-control h4 {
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

.stats-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 15px;
  margin: 25px 0;
}

.stat-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding: 20px;
  border-radius: 8px;
  text-align: center;
  color: white;
}

.stat-icon {
  font-size: 28px;
  margin-bottom: 8px;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  margin-bottom: 5px;
}

.stat-label {
  font-size: 12px;
  opacity: 0.9;
}

.resistance-info {
  text-align: center;
  margin-bottom: 20px;
}
</style>
