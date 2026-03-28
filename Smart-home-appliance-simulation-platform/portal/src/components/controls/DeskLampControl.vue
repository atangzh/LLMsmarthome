<template>
  <div class="desk-lamp-control">
    <h4>🔦 智能台灯控制</h4>
    
    <div class="control-item">
      <span class="control-label">电源开关</span>
      <el-switch v-model="isOn" @change="togglePower" size="large" />
    </div>

    <div class="control-item">
      <span class="control-label">预设模式</span>
      <el-radio-group v-model="mode" @change="setMode" :disabled="!isOn">
        <el-radio-button value="reading">阅读模式</el-radio-button>
        <el-radio-button value="computer">电脑模式</el-radio-button>
        <el-radio-button value="night">夜灯模式</el-radio-button>
      </el-radio-group>
    </div>

    <div class="control-item">
      <span class="control-label">亮度: {{ brightness }}%</span>
      <el-slider v-model="brightness" @change="setBrightness" :disabled="!isOn" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import type { Device } from '@/types/device'

const props = defineProps<{ device: Device }>()
const emit = defineEmits(['command'])

const isOn = ref(props.device.status === 'on')
const mode = ref(props.device.properties?.mode || 'reading')
const brightness = ref(props.device.properties?.brightness || 100)

const togglePower = () => emit('command', 'toggle')
const setMode = (value: string) => emit('command', 'set_mode', { mode: value })
const setBrightness = (value: number) => emit('command', 'set_brightness', { brightness: value })
</script>

<style scoped>
.desk-lamp-control h4 {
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
</style>