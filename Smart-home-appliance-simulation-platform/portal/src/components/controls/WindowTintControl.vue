<template>
  <div class="window-tint-control">
    <h4>🪟 智能变色玻璃控制</h4>
    
    <!-- 开关 -->
    <div class="control-item">
      <span class="control-label">电源开关</span>
      <el-switch v-model="isOn" @change="togglePower" size="large" />
    </div>

    <!-- 透明度显示 -->
    <div class="opacity-display">
      <div class="opacity-value">{{ opacity }}%</div>
      <div class="opacity-label">当前透明度</div>
    </div>

    <!-- 透明度调节 -->
    <div class="control-item">
      <span class="control-label">透明度: {{ opacity }}%</span>
      <el-slider
        v-model="opacity"
        @change="setOpacity"
        :disabled="!isOn"
        :min="0"
        :max="100"
        :marks="{ 0: '完全透明', 50: '半透明', 100: '完全遮蔽' }"
      />
    </div>

    <!-- 模式选择 -->
    <div class="control-item">
      <span class="control-label">控制模式</span>
      <el-radio-group v-model="mode" @change="setMode" :disabled="!isOn">
        <el-radio-button value="Manual">手动</el-radio-button>
        <el-radio-button value="Auto">自动</el-radio-button>
      </el-radio-group>
    </div>

    <el-alert
      v-if="mode === 'Auto'"
      title="自动模式：系统将根据光照强度自动调节透明度"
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
const opacity = ref(props.device.properties?.opacity || 0)
const mode = ref(props.device.properties?.mode || 'Manual')

// 监听设备状态变化
watch(() => props.device, (newDevice) => {
  if (newDevice) {
    isOn.value = newDevice.status === 'on'
    if (newDevice.properties) {
      opacity.value = newDevice.properties.opacity ?? opacity.value
      mode.value = newDevice.properties.mode || 'Manual'
    }
  }
}, { deep: true })

const togglePower = () => {
  emit('command', 'toggle')
}

const setOpacity = (value: number) => {
  emit('command', 'setOpacity', { opacity: value })
}

const setMode = (value: string) => {
  emit('command', 'setMode', { mode: value })
}
</script>

<style scoped>
.window-tint-control h4 {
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

.opacity-display {
  text-align: center;
  margin: 30px 0;
  padding: 20px;
  background: linear-gradient(135deg, #a8edea 0%, #fed6e3 100%);
  border-radius: 8px;
  color: #333;
}

.opacity-value {
  font-size: 48px;
  font-weight: bold;
}

.opacity-label {
  font-size: 14px;
  margin-top: 5px;
}
</style>
