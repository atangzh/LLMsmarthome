<template>
  <div class="heater-control">
    <h4>🔥 电暖器控制</h4>
    
    <!-- 开关 -->
    <div class="control-item">
      <span class="control-label">电源开关</span>
      <el-switch v-model="isOn" @change="togglePower" size="large" />
    </div>

    <!-- 当前温度 -->
    <div class="temp-display">
      <div class="temp-value">{{ currentTemp }}℃</div>
      <div class="temp-label">当前温度</div>
    </div>

    <!-- 目标温度 -->
    <div class="control-item">
      <span class="control-label">目标温度: {{ targetTemp }}℃</span>
      <el-slider
        v-model="targetTemp"
        @change="setTargetTemp"
        :disabled="!isOn"
        :min="15"
        :max="35"
        :marks="{ 15: '15℃', 25: '25℃', 35: '35℃' }"
      />
    </div>

    <!-- 加热档位 -->
    <div class="control-item">
      <span class="control-label">加热档位</span>
      <el-radio-group v-model="level" @change="setLevel" :disabled="!isOn">
        <el-radio-button value="low">低档 (600W)</el-radio-button>
        <el-radio-button value="medium">中档 (1200W)</el-radio-button>
        <el-radio-button value="high">高档 (2000W)</el-radio-button>
      </el-radio-group>
    </div>

    <!-- 定时关机 -->
    <div class="control-item">
      <span class="control-label">定时关机</span>
      <el-select v-model="timer" @change="setTimer" :disabled="!isOn" placeholder="选择时间">
        <el-option label="不定时" :value="0" />
        <el-option label="1小时后" :value="1" />
        <el-option label="2小时后" :value="2" />
        <el-option label="4小时后" :value="4" />
        <el-option label="8小时后" :value="8" />
      </el-select>
    </div>

    <!-- 安全提示 -->
    <el-alert
      v-if="isOn && currentTemp > 30"
      title="温度较高，请注意安全"
      type="warning"
      :closable="false"
    />
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import type { Device } from '@/types/device'

const props = defineProps<{ device: Device }>()
const emit = defineEmits(['command'])

const isOn = ref(props.device.status === 'on')
const currentTemp = ref(props.device.properties?.currentTemp || 20)
const targetTemp = ref(props.device.properties?.targetTemp || 25)
const level = ref(props.device.properties?.level || 'medium')
const timer = ref(props.device.properties?.timer || 0)

const togglePower = () => emit('command', 'toggle')
const setTargetTemp = (value: number) => emit('command', 'set_target_temp', { targetTemp: value })
const setLevel = (value: string) => emit('command', 'set_level', { level: value })
const setTimer = (value: number) => emit('command', 'set_timer', { timer: value })
</script>

<style scoped>
.heater-control h4 {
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
  padding: 20px;
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  border-radius: 8px;
  color: white;
}

.temp-value {
  font-size: 48px;
  font-weight: bold;
}

.temp-label {
  font-size: 14px;
  margin-top: 5px;
}
</style>