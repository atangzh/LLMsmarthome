<template>
  <div class="ambilight-control">
    <h4>🌈 智能屏幕氛围灯带控制</h4>
    
    <!-- 开关 -->
    <div class="control-item">
      <span class="control-label">电源开关</span>
      <el-switch v-model="isOn" @change="togglePower" size="large" />
    </div>

    <!-- 状态显示 -->
    <div class="status-display" :style="{ background: statusGradient }">
      <div class="status-info">
        <div class="status-label">当前颜色</div>
        <div class="color-preview" :style="{ background: mainColor }"></div>
      </div>
      <div class="status-info">
        <div class="status-label">亮度</div>
        <div class="status-value">{{ brightness }}%</div>
      </div>
    </div>

    <!-- 同步模式 -->
    <div class="control-item">
      <span class="control-label">同步模式</span>
      <el-radio-group v-model="syncMode" @change="setSyncMode" :disabled="!isOn">
        <el-radio-button value="TV">电视同步</el-radio-button>
        <el-radio-button value="Music">音乐同步</el-radio-button>
        <el-radio-button value="Manual">手动模式</el-radio-button>
      </el-radio-group>
    </div>

    <!-- 亮度控制 -->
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

    <!-- 颜色选择 (仅手动模式) -->
    <div class="control-item" v-if="syncMode === 'Manual'">
      <span class="control-label">选择颜色</span>
      <div class="color-picker">
        <div 
          v-for="color in presetColors" 
          :key="color"
          class="color-option"
          :class="{ active: mainColor === color }"
          :style="{ background: color }"
          @click="setColor(color)"
        ></div>
      </div>
    </div>

    <el-alert
      v-if="syncMode === 'TV'"
      title="电视同步模式：氛围灯将自动匹配电视画面边缘颜色"
      type="info"
      :closable="false"
      style="margin-top: 15px"
    />
    <el-alert
      v-if="syncMode === 'Music'"
      title="音乐同步模式：氛围灯将随音乐节奏律动变化"
      type="info"
      :closable="false"
      style="margin-top: 15px"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import type { Device } from '@/types/device'

const props = defineProps<{ device: Device }>()
const emit = defineEmits(['command'])

const isOn = ref(props.device.status === 'on')
const syncMode = ref(props.device.properties?.syncMode || 'Manual')
const mainColor = ref(props.device.properties?.mainColor || '#FF6B6B')
const brightness = ref(props.device.properties?.brightness || 80)

const presetColors = [
  '#FF6B6B', '#4ECDC4', '#45B7D1', '#FFA07A',
  '#98D8C8', '#F7DC6F', '#BB8FCE', '#85C1E2',
  '#F8B500', '#FF69B4', '#00CED1', '#FF4500'
]

const statusGradient = computed(() => {
  if (!isOn.value) return 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)'
  const color = mainColor.value
  return `linear-gradient(135deg, ${color} 0%, ${color}88 100%)`
})

const togglePower = () => {
  emit('command', 'toggle')
}

const setSyncMode = (mode: string) => {
  emit('command', 'setSyncMode', { syncMode: mode })
}

const setBrightness = (value: number) => {
  emit('command', 'setBrightness', { brightness: value })
}

const setColor = (color: string) => {
  mainColor.value = color
  emit('command', 'setColor', { color })
}

// 监听设备属性变化
watch(() => props.device, (newDevice) => {
  if (newDevice) {
    isOn.value = newDevice.status === 'on'
    if (newDevice.properties) {
      syncMode.value = newDevice.properties.syncMode || syncMode.value
      mainColor.value = newDevice.properties.mainColor || mainColor.value
      brightness.value = newDevice.properties.brightness ?? brightness.value
    }
  }
}, { deep: true })
</script>

<style scoped>
.ambilight-control h4 {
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
  justify-content: space-around;
  align-items: center;
  margin: 30px 0;
  padding: 25px;
  border-radius: 8px;
  color: white;
}

.status-info {
  text-align: center;
}

.status-label {
  font-size: 14px;
  margin-bottom: 10px;
  opacity: 0.9;
}

.status-value {
  font-size: 32px;
  font-weight: bold;
}

.color-preview {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  margin: 0 auto;
  border: 3px solid rgba(255, 255, 255, 0.5);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
}

.color-picker {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 10px;
  margin-top: 10px;
}

.color-option {
  width: 100%;
  aspect-ratio: 1;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  border: 3px solid transparent;
}

.color-option:hover {
  transform: scale(1.1);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.3);
}

.color-option.active {
  border-color: #409eff;
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.3);
}
</style>
