<template>
  <div class="ceiling-light-control">
    <h4>💡 智能顶灯控制</h4>
    
    <!-- 开关 -->
    <div class="control-item">
      <span class="control-label">电源开关</span>
      <el-switch
        v-model="isOn"
        @change="togglePower"
        size="large"
        active-text="开启"
        inactive-text="关闭"
      />
    </div>

    <!-- 亮度调节 -->
    <div class="control-item">
      <span class="control-label">亮度: {{ brightness }}%</span>
      <el-slider
        v-model="brightness"
        :disabled="!isOn"
        @change="setBrightness"
        :marks="{ 0: '0%', 50: '50%', 100: '100%' }"
      />
    </div>

    <!-- 色温调节 -->
    <div class="control-item">
      <span class="control-label">色温</span>
      <el-radio-group v-model="colorTemp" @change="setColorTemp" :disabled="!isOn">
        <el-radio-button value="cold">冷光</el-radio-button>
        <el-radio-button value="neutral">自然光</el-radio-button>
        <el-radio-button value="warm">暖光</el-radio-button>
      </el-radio-group>
    </div>

    <!-- 快捷场景 -->
    <div class="control-item">
      <span class="control-label">快捷场景</span>
      <el-space wrap>
        <el-button size="small" @click="setScene('reading')">阅读模式</el-button>
        <el-button size="small" @click="setScene('relax')">休闲模式</el-button>
        <el-button size="small" @click="setScene('sleep')">睡眠模式</el-button>
      </el-space>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import type { Device } from '@/types/device'

const props = defineProps<{
  device: Device
}>()

const emit = defineEmits(['command'])

const isOn = ref(props.device.status === 'on')
const brightness = ref(props.device.properties?.brightness || 100)
const colorTemp = ref(props.device.properties?.colorTemp || 'neutral')

// 监听设备状态变化
watch(() => props.device.status, (newStatus) => {
  isOn.value = newStatus === 'on'
})

// 监听设备属性变化
watch(() => props.device.properties, (newProps) => {
  if (newProps) {
    if (newProps.brightness !== undefined) {
      brightness.value = newProps.brightness
    }
    if (newProps.colorTemp !== undefined) {
      colorTemp.value = newProps.colorTemp
    }
  }
}, { deep: true })

const togglePower = () => {
  emit('command', 'toggle')
}

const setBrightness = (value: number) => {
  emit('command', 'set_brightness', { brightness: value })
}

const setColorTemp = (value: string) => {
  emit('command', 'set_color_temp', { colorTemp: value })
}

const setScene = (scene: string) => {
  const scenes: Record<string, any> = {
    reading: { brightness: 100, colorTemp: 'neutral' },
    relax: { brightness: 60, colorTemp: 'warm' },
    sleep: { brightness: 20, colorTemp: 'warm' }
  }
  
  const sceneConfig = scenes[scene]
  if (sceneConfig) {
    brightness.value = sceneConfig.brightness
    colorTemp.value = sceneConfig.colorTemp
    emit('command', 'set_scene', sceneConfig)
  }
}
</script>

<style scoped>
.ceiling-light-control h4 {
  margin: 0 0 20px 0;
  color: #333;
  font-size: 16px;
}

.control-item {
  margin-bottom: 25px;
}

.control-label {
  display: block;
  margin-bottom: 10px;
  color: #666;
  font-size: 14px;
}
</style>