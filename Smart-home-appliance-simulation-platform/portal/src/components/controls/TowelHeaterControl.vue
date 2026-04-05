<template>
  <div class="towel-heater-control">
    <h4>🔥 智能电毛巾架控制</h4>
    
    <!-- 开关 -->
    <div class="control-item">
      <span class="control-label">电源开关</span>
      <el-switch v-model="isOn" @change="togglePower" size="large" />
    </div>

    <!-- 温度显示 -->
    <div class="temp-display">
      <div class="temp-current">
        <div class="temp-value">{{ currentTemp }}°C</div>
        <div class="temp-label">当前温度</div>
      </div>
      <div class="temp-arrow">→</div>
      <div class="temp-target">
        <div class="temp-value">{{ targetTemp }}°C</div>
        <div class="temp-label">目标温度</div>
      </div>
    </div>

    <!-- 温度进度 -->
    <div class="control-item">
      <el-progress 
        :percentage="getHeatingProgress()" 
        :color="getProgressColor()"
        :format="() => `${getHeatingProgress()}%`"
      />
    </div>

    <!-- 目标温度调节 -->
    <div class="control-item">
      <span class="control-label">目标温度: {{ targetTemp }}°C</span>
      <el-slider
        v-model="targetTemp"
        @change="setTargetTemp"
        :disabled="!isOn"
        :min="30"
        :max="70"
        :marks="{ 30: '30°C', 50: '50°C', 70: '70°C' }"
      />
    </div>

    <!-- 烘干模式 -->
    <div class="control-item">
      <span class="control-label">烘干模式</span>
      <el-switch 
        v-model="dryMode" 
        @change="setDryMode"
        :disabled="!isOn"
        active-text="开启"
        inactive-text="关闭"
      />
    </div>

    <el-alert
      v-if="dryMode"
      title="烘干模式已开启，温度将自动设置为60°C"
      type="success"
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
const currentTemp = ref(props.device.properties?.currentTemp || 25)
const targetTemp = ref(props.device.properties?.targetTemp || 50)
const dryMode = ref(props.device.properties?.dryMode || false)

// 监听设备状态变化
watch(() => props.device.properties, (newProps) => {
  if (newProps) {
    currentTemp.value = newProps.currentTemp || 25
    targetTemp.value = newProps.targetTemp || 50
    dryMode.value = newProps.dryMode || false
  }
}, { deep: true })

const togglePower = () => {
  emit('command', 'toggle')
}

const setTargetTemp = (value: number) => {
  emit('command', 'setTargetTemp', { targetTemp: value })
}

const setDryMode = (value: boolean) => {
  emit('command', 'setDryMode', { dryMode: value })
}

const getHeatingProgress = () => {
  if (currentTemp.value >= targetTemp.value) return 100
  return Math.round((currentTemp.value / targetTemp.value) * 100)
}

const getProgressColor = () => {
  const progress = getHeatingProgress()
  if (progress < 30) return '#f56c6c'
  if (progress < 70) return '#e6a23c'
  return '#67c23a'
}
</script>

<style scoped>
.towel-heater-control h4 {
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

.temp-display {
  display: flex;
  justify-content: space-around;
  align-items: center;
  margin: 30px 0;
  padding: 20px;
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  border-radius: 8px;
  color: white;
}

.temp-current, .temp-target {
  text-align: center;
}

.temp-value {
  font-size: 36px;
  font-weight: bold;
}

.temp-label {
  font-size: 12px;
  margin-top: 5px;
}

.temp-arrow {
  font-size: 32px;
  font-weight: bold;
}
</style>
