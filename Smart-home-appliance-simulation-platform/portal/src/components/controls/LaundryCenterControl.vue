<template>
  <div class="laundry-center-control">
    <h4>🧺 智能洗烘一体机控制</h4>
    
    <!-- 开关 -->
    <div class="control-item">
      <span class="control-label">电源开关</span>
      <el-switch v-model="isOn" @change="togglePower" size="large" />
    </div>

    <!-- 当前阶段显示 -->
    <div class="stage-display" :class="`stage-${stage.toLowerCase()}`">
      <div class="stage-icon">{{ getStageIcon(stage) }}</div>
      <div class="stage-label">{{ getStageText(stage) }}</div>
      <div class="stage-time" v-if="remainingTime > 0">剩余 {{ remainingTime }} 分钟</div>
    </div>

    <!-- 启动/停止按钮 -->
    <div class="control-item">
      <el-button 
        type="primary" 
        @click="startCycle"
        :disabled="!isOn || stage !== 'Idle'"
        style="width: 100%"
      >
        启动洗烘程序
      </el-button>
    </div>

    <!-- 运行参数 -->
    <div class="params-display">
      <div class="param-item">
        <span class="param-label">水温</span>
        <span class="param-value">{{ temperature }}°C</span>
      </div>
      <div class="param-item">
        <span class="param-label">转速</span>
        <span class="param-value">{{ spinSpeed }} rpm</span>
      </div>
    </div>

    <!-- 温度设置 -->
    <div class="control-item">
      <span class="control-label">水温设置: {{ temperature }}°C</span>
      <el-slider
        v-model="temperature"
        @change="setTemperature"
        :disabled="!isOn || stage !== 'Idle'"
        :min="20"
        :max="90"
        :marks="{ 20: '冷水', 40: '温水', 60: '热水', 90: '高温' }"
      />
    </div>

    <el-alert
      v-if="stage !== 'Idle'"
      title="洗烘程序运行中，请勿打开舱门"
      type="warning"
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
const stage = ref(props.device.properties?.stage || 'Idle')
const remainingTime = ref(props.device.properties?.remainingTime || 0)
const temperature = ref(props.device.properties?.temperature || 30)
const spinSpeed = ref(props.device.properties?.spinSpeed || 0)

// 监听设备状态变化
watch(() => props.device.properties, (newProps) => {
  if (newProps) {
    stage.value = newProps.stage || 'Idle'
    remainingTime.value = newProps.remainingTime || 0
    temperature.value = newProps.temperature || 30
    spinSpeed.value = newProps.spinSpeed || 0
  }
}, { deep: true })

const togglePower = () => {
  emit('command', 'toggle')
}

const startCycle = () => {
  emit('command', 'start', {})
}

const setTemperature = (value: number) => {
  emit('command', 'setTemperature', { temperature: value })
}

const getStageIcon = (s: string) => {
  const icons: Record<string, string> = {
    'Idle': '⏸️',
    'Wash': '🌊',
    'Rinse': '💧',
    'Spin': '🌀',
    'Dry': '🔥'
  }
  return icons[s] || '⏸️'
}

const getStageText = (s: string) => {
  const texts: Record<string, string> = {
    'Idle': '待机中',
    'Wash': '洗涤中',
    'Rinse': '漂洗中',
    'Spin': '脱水中',
    'Dry': '烘干中'
  }
  return texts[s] || '待机中'
}
</script>

<style scoped>
.laundry-center-control h4 {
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

.stage-display {
  text-align: center;
  margin: 30px 0;
  padding: 20px;
  border-radius: 8px;
  color: white;
  transition: all 0.3s;
}

.stage-idle { background: linear-gradient(135deg, #a8edea 0%, #fed6e3 100%); color: #333; }
.stage-wash { background: linear-gradient(135deg, #4facfe 0%, #00f2fe 100%); }
.stage-rinse { background: linear-gradient(135deg, #43e97b 0%, #38f9d7 100%); }
.stage-spin { background: linear-gradient(135deg, #fa709a 0%, #fee140 100%); }
.stage-dry { background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%); }

.stage-icon {
  font-size: 48px;
  margin-bottom: 10px;
}

.stage-label {
  font-size: 20px;
  font-weight: 600;
}

.stage-time {
  font-size: 16px;
  margin-top: 10px;
}

.params-display {
  display: flex;
  gap: 10px;
  margin-bottom: 20px;
}

.param-item {
  flex: 1;
  background: #f5f5f5;
  padding: 15px;
  border-radius: 8px;
  text-align: center;
}

.param-label {
  display: block;
  font-size: 12px;
  color: #999;
  margin-bottom: 5px;
}

.param-value {
  font-size: 18px;
  font-weight: 600;
  color: #333;
}
</style>
