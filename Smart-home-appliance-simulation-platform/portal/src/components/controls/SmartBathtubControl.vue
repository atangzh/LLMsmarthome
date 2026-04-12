<template>
  <div class="smart-bathtub-control">
    <h4>🛁 智能浴缸控制</h4>
    
    <!-- 开关 -->
    <div class="control-item">
      <span class="control-label">电源开关</span>
      <el-switch v-model="isOn" @change="togglePower" size="large" />
    </div>

    <!-- 水位和温度显示 -->
    <div class="status-display">
      <div class="status-item">
        <div class="status-icon">💧</div>
        <div class="status-info">
          <div class="status-label">水位</div>
          <div class="status-value">{{ waterLevel }}%</div>
        </div>
      </div>
      <div class="status-item">
        <div class="status-icon">🌡️</div>
        <div class="status-info">
          <div class="status-label">水温</div>
          <div class="status-value">{{ waterTemp }}°C</div>
        </div>
      </div>
    </div>

    <!-- 水位进度 -->
    <div class="control-item">
      <span class="control-label">水位: {{ waterLevel }}%</span>
      <el-progress 
        :percentage="waterLevel" 
        :color="getWaterLevelColor()"
        :format="() => `${waterLevel}%`"
      />
    </div>

    <!-- 目标温度 -->
    <div class="control-item">
      <span class="control-label">目标水温: {{ targetTemp }}°C</span>
      <el-slider
        v-model="targetTemp"
        @change="setTargetTemp"
        :disabled="!isOn"
        :min="30"
        :max="45"
        :marks="{ 30: '30°C', 37: '37°C', 45: '45°C' }"
      />
    </div>

    <!-- 注水控制 -->
    <div class="control-item">
      <el-button 
        v-if="!filling"
        type="primary" 
        @click="startFilling"
        :disabled="!isOn || waterLevel >= 100"
        style="width: 100%"
      >
        开始注水
      </el-button>
      <el-button 
        v-else
        type="warning" 
        @click="stopFilling"
        style="width: 100%"
      >
        停止注水
      </el-button>
    </div>

    <!-- 排水按钮 -->
    <div class="control-item">
      <el-button 
        type="danger" 
        @click="drain"
        :disabled="!isOn || waterLevel === 0"
        style="width: 100%"
      >
        排水
      </el-button>
    </div>

    <el-alert
      v-if="filling"
      title="正在注水中，请稍候..."
      type="info"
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
const waterLevel = ref(props.device.properties?.waterLevel || 0)
const waterTemp = ref(props.device.properties?.waterTemp || 25)
const targetTemp = ref(props.device.properties?.targetTemp || 40)
const filling = ref(props.device.properties?.filling || false)

// 监听设备状态变化
watch(() => props.device.properties, (newProps) => {
  if (newProps) {
    waterLevel.value = newProps.waterLevel || 0
    waterTemp.value = newProps.waterTemp || 25
    targetTemp.value = newProps.targetTemp || 40
    filling.value = newProps.filling || false
  }
}, { deep: true })

const togglePower = () => {
  emit('command', 'toggle')
}

const setTargetTemp = (value: number) => {
  emit('command', 'setTargetTemp', { targetTemp: value })
}

const startFilling = () => {
  emit('command', 'startFilling', {})
}

const stopFilling = () => {
  emit('command', 'stopFilling', {})
}

const drain = () => {
  emit('command', 'drain', {})
}

const getWaterLevelColor = () => {
  if (waterLevel.value < 30) return '#e6a23c'
  if (waterLevel.value < 70) return '#409eff'
  return '#67c23a'
}
</script>

<style scoped>
.smart-bathtub-control h4 {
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

.status-display {
  display: flex;
  gap: 10px;
  margin: 30px 0;
}

.status-item {
  flex: 1;
  display: flex;
  align-items: center;
  background: linear-gradient(135deg, #a8edea 0%, #fed6e3 100%);
  padding: 20px;
  border-radius: 8px;
}

.status-icon {
  font-size: 36px;
  margin-right: 15px;
}

.status-info {
  flex: 1;
}

.status-label {
  font-size: 12px;
  color: #666;
}

.status-value {
  font-size: 24px;
  font-weight: 600;
  color: #333;
  margin-top: 5px;
}
</style>
