<template>
  <div class="sleep-aid-lamp-control">
    <h4>🌙 智能床头呼吸灯控制</h4>
    
    <!-- 开关 -->
    <div class="control-item">
      <span class="control-label">电源开关</span>
      <el-switch v-model="isOn" @change="togglePower" size="large" />
    </div>

    <!-- 亮度显示 -->
    <div class="brightness-display">
      <div class="brightness-value">{{ brightness }}%</div>
      <div class="brightness-label">当前亮度</div>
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

    <!-- 呼吸节奏 -->
    <div class="control-item">
      <span class="control-label">呼吸节奏</span>
      <el-radio-group v-model="rhythm" @change="setRhythm" :disabled="!isOn">
        <el-radio-button value="Slow">慢速</el-radio-button>
        <el-radio-button value="Normal">正常</el-radio-button>
        <el-radio-button value="Fast">快速</el-radio-button>
      </el-radio-group>
    </div>

    <!-- 定时器 -->
    <div class="control-item">
      <span class="control-label">定时关闭: {{ timer }}分钟</span>
      <el-slider
        v-model="timer"
        @change="setTimer"
        :disabled="!isOn"
        :min="0"
        :max="120"
        :step="15"
        :marks="{ 0: '关闭', 30: '30分', 60: '60分', 120: '120分' }"
      />
    </div>

    <el-alert
      v-if="timer > 0"
      :title="`定时器已设置，将在 ${timer} 分钟后自动关闭`"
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
const brightness = ref(props.device.properties?.brightness || 50)
const rhythm = ref(props.device.properties?.rhythm || 'Normal')
const timer = ref(props.device.properties?.timer || 0)

// 监听设备状态变化
watch(() => props.device.properties, (newProps) => {
  if (newProps) {
    brightness.value = newProps.brightness || 50
    rhythm.value = newProps.rhythm || 'Normal'
    timer.value = newProps.timer || 0
  }
}, { deep: true })

const togglePower = () => {
  emit('command', 'toggle')
}

const setBrightness = (value: number) => {
  emit('command', 'setBrightness', { brightness: value })
}

const setRhythm = (value: string) => {
  emit('command', 'setRhythm', { rhythm: value })
}

const setTimer = (value: number) => {
  emit('command', 'setTimer', { timer: value })
}
</script>

<style scoped>
.sleep-aid-lamp-control h4 {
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

.brightness-display {
  text-align: center;
  margin: 30px 0;
  padding: 20px;
  background: linear-gradient(135deg, #ffecd2 0%, #fcb69f 100%);
  border-radius: 8px;
  color: #333;
}

.brightness-value {
  font-size: 48px;
  font-weight: bold;
}

.brightness-label {
  font-size: 14px;
  margin-top: 5px;
}
</style>
