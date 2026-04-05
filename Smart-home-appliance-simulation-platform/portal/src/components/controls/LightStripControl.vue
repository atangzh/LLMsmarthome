<template>
  <div class="light-strip-control">
    <h4>🌈 智能灯带控制</h4>
    
    <div class="control-item">
      <span class="control-label">电源开关</span>
      <el-switch v-model="isOn" @change="togglePower" size="large" />
    </div>

    <div class="control-item">
      <span class="control-label">颜色选择</span>
      <el-color-picker v-model="color" @change="setColor" :disabled="!isOn" />
    </div>

    <div class="control-item">
      <span class="control-label">动态效果</span>
      <el-select v-model="effect" @change="setEffect" :disabled="!isOn" placeholder="选择效果">
        <el-option label="静态" value="static" />
        <el-option label="呼吸" value="breath" />
        <el-option label="流水" value="flow" />
        <el-option label="闪烁" value="blink" />
        <el-option label="彩虹" value="rainbow" />
      </el-select>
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
const color = ref(props.device.properties?.color || '#ffffff')
const effect = ref(props.device.properties?.effect || 'static')
const brightness = ref(props.device.properties?.brightness || 100)

const togglePower = () => emit('command', 'toggle')
const setColor = (value: string) => emit('command', 'set_color', { color: value })
const setEffect = (value: string) => emit('command', 'set_effect', { effect: value })
const setBrightness = (value: number) => emit('command', 'set_brightness', { brightness: value })
</script>

<style scoped>
.light-strip-control h4 {
  margin: 0 0 20px 0;
  color: #333;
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