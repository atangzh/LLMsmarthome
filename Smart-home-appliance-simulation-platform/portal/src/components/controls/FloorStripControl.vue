<template>
  <div class="floor-strip-control">
    <h4>💡 智能感应踢脚灯控制</h4>
    
    <!-- 开关 -->
    <div class="control-item">
      <span class="control-label">电源开关</span>
      <el-switch v-model="isOn" @change="togglePower" size="large" />
    </div>

    <!-- 感应状态 -->
    <div class="motion-display" :class="{ active: motionDetected }">
      <div class="motion-icon">{{ motionDetected ? '👤' : '⭕' }}</div>
      <div class="motion-label">{{ motionDetected ? '检测到移动' : '无移动' }}</div>
    </div>

    <!-- 亮度调节 -->
    <div class="control-item">
      <span class="control-label">亮度: {{ brightness }}%</span>
      <el-slider
        v-model="brightness"
        @change="setBrightness"
        :disabled="!isOn"
        :min="0"
        :max="100"
        :marks="{ 0: '0%', 50: '50%', 100: '100%' }"
      />
    </div>

    <!-- 颜色选择 -->
    <div class="control-item">
      <span class="control-label">灯光颜色</span>
      <el-color-picker 
        v-model="color" 
        @change="setColor"
        :disabled="!isOn"
        show-alpha
        :predefine="predefineColors"
      />
    </div>

    <!-- 延时设置 -->
    <div class="control-item">
      <span class="control-label">自动关闭延时: {{ timeout }}秒</span>
      <el-slider
        v-model="timeout"
        @change="setTimeout"
        :disabled="!isOn"
        :min="10"
        :max="120"
        :step="10"
        :marks="{ 10: '10s', 30: '30s', 60: '60s', 120: '120s' }"
      />
    </div>

    <el-alert
      title="感应模式：检测到移动时自动亮起，延时后自动关闭"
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
const motionDetected = ref(props.device.properties?.motionDetected || false)
const brightness = ref(props.device.properties?.brightness || 80)
const color = ref(props.device.properties?.color || '#FFD700')
const timeout = ref(props.device.properties?.timeout || 30)

const predefineColors = [
  '#FFD700', // 金色
  '#FF6B6B', // 红色
  '#4ECDC4', // 青色
  '#45B7D1', // 蓝色
  '#FFA07A', // 橙色
  '#98D8C8', // 绿色
  '#F7DC6F', // 黄色
  '#FFFFFF', // 白色
]

// 监听设备状态变化
watch(() => props.device.properties, (newProps) => {
  if (newProps) {
    motionDetected.value = newProps.motionDetected || false
    brightness.value = newProps.brightness || 80
    color.value = newProps.color || '#FFD700'
    timeout.value = newProps.timeout || 30
  }
}, { deep: true })

const togglePower = () => {
  emit('command', 'toggle')
}

const setBrightness = (value: number) => {
  emit('command', 'setBrightness', { brightness: value })
}

const setColor = (value: string) => {
  emit('command', 'setColor', { color: value })
}

const setTimeout = (value: number) => {
  emit('command', 'setTimeout', { timeout: value })
}
</script>

<style scoped>
.floor-strip-control h4 {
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

.motion-display {
  text-align: center;
  margin: 30px 0;
  padding: 20px;
  background: #f5f5f5;
  border-radius: 8px;
  transition: all 0.3s;
}

.motion-display.active {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.motion-icon {
  font-size: 48px;
}

.motion-label {
  font-size: 14px;
  margin-top: 10px;
  font-weight: 500;
}
</style>
