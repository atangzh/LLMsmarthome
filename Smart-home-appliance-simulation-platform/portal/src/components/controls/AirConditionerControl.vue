<template>
  <div class="ac-control">
    <h4>❄️ 智能空调控制</h4>
    
    <!-- 开关 -->
    <div class="control-item">
      <span class="control-label">电源开关</span>
      <el-switch v-model="isOn" @change="togglePower" size="large" />
    </div>

    <!-- 温度显示 -->
    <div class="temp-display">
      <div class="temp-value">{{ temperature }}℃</div>
      <div class="temp-controls">
        <el-button :icon="Minus" circle @click="adjustTemp(-1)" :disabled="!isOn" />
        <el-button :icon="Plus" circle @click="adjustTemp(1)" :disabled="!isOn" />
      </div>
    </div>

    <!-- 模式选择 -->
    <div class="control-item">
      <span class="control-label">运行模式</span>
      <el-radio-group v-model="mode" @change="setMode" :disabled="!isOn">
        <el-radio-button value="cool">制冷</el-radio-button>
        <el-radio-button value="heat">制热</el-radio-button>
        <el-radio-button value="fan">送风</el-radio-button>
        <el-radio-button value="dry">除湿</el-radio-button>
      </el-radio-group>
    </div>

    <div class="control-item">
      <span class="control-label">风速</span>
      <el-radio-group v-model="fanSpeed" @change="setFanSpeed" :disabled="!isOn">
        <el-radio-button value="low">低速</el-radio-button>
        <el-radio-button value="medium">中速</el-radio-button>
        <el-radio-button value="high">高速</el-radio-button>
        <el-radio-button value="auto">自动</el-radio-button>
      </el-radio-group>
    </div>

    <!-- 扫风 -->
    <div class="control-item">
      <span class="control-label">扫风功能</span>
      <el-switch v-model="swing" @change="setSwing" :disabled="!isOn" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { Plus, Minus } from '@element-plus/icons-vue'
import type { Device } from '@/types/device'

const props = defineProps<{ device: Device }>()
const emit = defineEmits(['command'])

const isOn = ref(props.device.status === 'on')
const temperature = ref(props.device.properties?.temp || 25)
const mode = ref(props.device.properties?.mode || 'cool')
const fanSpeed = ref(props.device.properties?.fanSpeed || 'auto')
const swing = ref(props.device.properties?.swing || false)

const togglePower = () => emit('command', 'toggle')

const adjustTemp = (delta: number) => {
  const newTemp = temperature.value + delta
  if (newTemp >= 16 && newTemp <= 30) {
    temperature.value = newTemp
    emit('command', 'adjust_temp', { delta })
  }
}

const setMode = (value: string) => emit('command', 'set_mode', { mode: value })
const setFanSpeed = (value: string) => emit('command', 'set_fan_speed', { fanSpeed: value })
const setSwing = (value: boolean) => emit('command', 'set_swing', { swing: value })
</script>

<style scoped>
.ac-control h4 {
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
  text-align: center;
  margin: 30px 0;
}

.temp-value {
  font-size: 48px;
  font-weight: bold;
  color: #1890ff;
  margin-bottom: 15px;
}

.temp-controls {
  display: flex;
  justify-content: center;
  gap: 20px;
}
</style>