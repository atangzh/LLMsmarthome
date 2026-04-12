<template>
  <div class="smart-oven-control">
    <h4>🍳 智能蒸烤箱控制</h4>
    
    <!-- 开关 -->
    <div class="control-item">
      <span class="control-label">电源开关</span>
      <el-switch v-model="isOn" @change="togglePower" size="large" />
    </div>

    <!-- 温度显示 -->
    <div class="temp-display" :class="{ heating: isHeating }">
      <div class="temp-current">
        <div class="temp-value">{{ innerTemp }}°C</div>
        <div class="temp-label">当前温度</div>
      </div>
      <div class="temp-arrow">→</div>
      <div class="temp-target">
        <div class="temp-value">{{ targetTemp }}°C</div>
        <div class="temp-label">目标温度</div>
      </div>
    </div>

    <!-- 加热状态 -->
    <div class="control-item">
      <el-progress 
        :percentage="getHeatingProgress()" 
        :color="isHeating ? '#f56c6c' : '#67c23a'"
        :format="() => isHeating ? '加热中...' : '已达温度'"
      />
    </div>

    <!-- 工作模式 -->
    <div class="control-item">
      <span class="control-label">工作模式</span>
      <el-radio-group v-model="mode" @change="setMode" :disabled="!isOn">
        <el-radio-button value="Steam">蒸</el-radio-button>
        <el-radio-button value="Bake">烤</el-radio-button>
        <el-radio-button value="Grill">烧烤</el-radio-button>
      </el-radio-group>
    </div>

    <!-- 目标温度 -->
    <div class="control-item">
      <span class="control-label">目标温度: {{ targetTemp }}°C</span>
      <el-slider
        v-model="targetTemp"
        @change="setTargetTemp"
        :disabled="!isOn"
        :min="50"
        :max="250"
        :marks="{ 50: '50°C', 150: '150°C', 250: '250°C' }"
      />
    </div>

    <!-- 菜谱名称 -->
    <div class="control-item" v-if="recipeName">
      <span class="control-label">当前菜谱</span>
      <el-input :value="recipeName" readonly />
    </div>

    <!-- 加热控制 -->
    <div class="control-item">
      <el-button 
        v-if="!isHeating"
        type="primary" 
        @click="startHeating"
        :disabled="!isOn"
        style="width: 100%"
      >
        开始加热
      </el-button>
      <el-button 
        v-else
        type="danger" 
        @click="stopHeating"
        style="width: 100%"
      >
        停止加热
      </el-button>
    </div>

    <el-alert
      v-if="isHeating"
      title="加热中，请勿打开烤箱门"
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
const innerTemp = ref(props.device.properties?.innerTemp || 25)
const targetTemp = ref(props.device.properties?.targetTemp || 180)
const recipeName = ref(props.device.properties?.recipeName || '')
const isHeating = ref(props.device.properties?.isHeating || false)
const mode = ref(props.device.properties?.mode || 'Bake')

// 监听设备状态变化
watch(() => props.device.properties, (newProps) => {
  if (newProps) {
    innerTemp.value = newProps.innerTemp || 25
    targetTemp.value = newProps.targetTemp || 180
    recipeName.value = newProps.recipeName || ''
    isHeating.value = newProps.isHeating || false
    mode.value = newProps.mode || 'Bake'
  }
}, { deep: true })

const togglePower = () => {
  emit('command', 'toggle')
}

const setMode = (value: string) => {
  emit('command', 'setMode', { mode: value })
}

const setTargetTemp = (value: number) => {
  emit('command', 'setTargetTemp', { targetTemp: value })
}

const startHeating = () => {
  emit('command', 'startHeating', { recipeName: '自定义' })
}

const stopHeating = () => {
  emit('command', 'stopHeating', {})
}

const getHeatingProgress = () => {
  if (innerTemp.value >= targetTemp.value) return 100
  return Math.round((innerTemp.value / targetTemp.value) * 100)
}
</script>

<style scoped>
.smart-oven-control h4 {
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
  background: linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%);
  border-radius: 8px;
  color: #333;
  transition: all 0.3s;
}

.temp-display.heating {
  background: linear-gradient(135deg, #ff9a56 0%, #ff6a00 100%);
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
