<template>
  <div class="purifier-control">
    <h4>🌬️ 空气净化器控制</h4>
    
    <!-- 开关 -->
    <div class="control-item">
      <span class="control-label">电源开关</span>
      <el-switch v-model="isOn" @change="togglePower" size="large" />
    </div>

    <!-- PM2.5 显示 -->
    <div class="pm25-display">
      <div class="pm25-value" :class="getPM25Level()">
        <span class="value">{{ pm25 }}</span>
        <span class="unit">μg/m³</span>
      </div>
      <div class="pm25-label">PM2.5 实时数值</div>
    </div>

    <!-- 档位选择 -->
    <div class="control-item">
      <span class="control-label">运行档位</span>
      <el-radio-group v-model="level" @change="setLevel" :disabled="!isOn">
        <el-radio-button value="sleep">睡眠</el-radio-button>
        <el-radio-button value="low">低速</el-radio-button>
        <el-radio-button value="medium">中速</el-radio-button>
        <el-radio-button value="high">高速</el-radio-button>
        <el-radio-button value="auto">自动</el-radio-button>
      </el-radio-group>
    </div>

    <!-- 滤芯寿命 -->
    <div class="control-item">
      <span class="control-label">滤芯寿命: {{ filterLife }}%</span>
      <el-progress :percentage="filterLife" :color="getFilterColor()" />
      <el-button 
        v-if="filterLife < 20" 
        type="warning" 
        size="small" 
        style="margin-top: 10px"
        @click="resetFilter"
      >
        更换滤芯
      </el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import type { Device } from '@/types/device'

const props = defineProps<{ device: Device }>()
const emit = defineEmits(['command'])

const isOn = ref(props.device.status === 'on')
const pm25 = ref(props.device.properties?.pm25 || 35)
const level = ref(props.device.properties?.level || 'auto')
const filterLife = ref(props.device.properties?.filterLife || 85)

const togglePower = () => emit('command', 'toggle')
const setLevel = (value: string) => emit('command', 'set_level', { level: value })
const resetFilter = () => emit('command', 'reset_filter')

const getPM25Level = () => {
  if (pm25.value <= 35) return 'good'
  if (pm25.value <= 75) return 'moderate'
  return 'unhealthy'
}

const getFilterColor = () => {
  if (filterLife.value > 50) return '#67c23a'
  if (filterLife.value > 20) return '#e6a23c'
  return '#f56c6c'
}
</script>

<style scoped>
.purifier-control h4 {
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

.pm25-display {
  text-align: center;
  margin: 30px 0;
  padding: 20px;
  background: #f5f5f5;
  border-radius: 8px;
}

.pm25-value {
  font-size: 48px;
  font-weight: bold;
  margin-bottom: 10px;
}

.pm25-value.good { color: #52c41a; }
.pm25-value.moderate { color: #faad14; }
.pm25-value.unhealthy { color: #f5222d; }

.pm25-value .unit {
  font-size: 16px;
  margin-left: 5px;
}

.pm25-label {
  color: #666;
  font-size: 14px;
}
</style>