<template>
  <div class="vibration-sensor-control">
    <h4>📳 智能震动传感器控制</h4>
    
    <!-- 开关 -->
    <div class="control-item">
      <span class="control-label">电源开关</span>
      <el-switch v-model="isOn" @change="togglePower" size="large" />
    </div>

    <!-- 震动状态显示 -->
    <div class="vibration-display" :class="{ alert: alert }">
      <div class="vibration-icon">{{ alert ? '⚠️' : '✅' }}</div>
      <div class="vibration-value">{{ vibrationLevel }}</div>
      <div class="vibration-label">震动强度</div>
      <div class="vibration-status">{{ alert ? '异常震动！' : '正常' }}</div>
    </div>

    <!-- 震动强度进度条 -->
    <div class="control-item">
      <span class="control-label">震动强度: {{ vibrationLevel }}</span>
      <el-progress 
        :percentage="vibrationLevel" 
        :color="getVibrationColor()"
        :format="() => `${vibrationLevel}`"
      />
    </div>

    <!-- 灵敏度设置 -->
    <div class="control-item">
      <span class="control-label">灵敏度设置</span>
      <el-radio-group v-model="sensitivity" @change="setSensitivity" :disabled="!isOn">
        <el-radio-button value="Low">低</el-radio-button>
        <el-radio-button value="Medium">中</el-radio-button>
        <el-radio-button value="High">高</el-radio-button>
      </el-radio-group>
    </div>

    <!-- 灵敏度说明 -->
    <div class="sensitivity-info">
      <div class="info-item">
        <span class="info-label">低灵敏度:</span>
        <span class="info-value">阈值 > 80</span>
      </div>
      <div class="info-item">
        <span class="info-label">中灵敏度:</span>
        <span class="info-value">阈值 > 50</span>
      </div>
      <div class="info-item">
        <span class="info-label">高灵敏度:</span>
        <span class="info-value">阈值 > 30</span>
      </div>
    </div>

    <el-alert
      v-if="alert"
      title="检测到异常震动，请检查贵重物品！"
      type="error"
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
const vibrationLevel = ref(props.device.properties?.vibrationLevel || 0)
const alert = ref(props.device.properties?.alert || false)
const sensitivity = ref(props.device.properties?.sensitivity || 'Medium')

// 监听设备状态变化
watch(() => props.device.properties, (newProps) => {
  if (newProps) {
    vibrationLevel.value = newProps.vibrationLevel || 0
    alert.value = newProps.alert || false
    sensitivity.value = newProps.sensitivity || 'Medium'
  }
}, { deep: true })

const togglePower = () => {
  emit('command', 'toggle')
}

const setSensitivity = (value: string) => {
  emit('command', 'setSensitivity', { sensitivity: value })
}

const getVibrationColor = () => {
  if (vibrationLevel.value < 30) return '#67c23a'
  if (vibrationLevel.value < 50) return '#e6a23c'
  if (vibrationLevel.value < 80) return '#f56c6c'
  return '#c0392b'
}
</script>

<style scoped>
.vibration-sensor-control h4 {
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

.vibration-display {
  text-align: center;
  margin: 30px 0;
  padding: 20px;
  background: linear-gradient(135deg, #67c23a 0%, #27ae60 100%);
  border-radius: 8px;
  color: white;
  transition: all 0.3s;
}

.vibration-display.alert {
  background: linear-gradient(135deg, #f56c6c 0%, #c0392b 100%);
  animation: shake 0.5s infinite;
}

@keyframes shake {
  0%, 100% { transform: translateX(0); }
  25% { transform: translateX(-5px); }
  75% { transform: translateX(5px); }
}

.vibration-icon {
  font-size: 48px;
  margin-bottom: 10px;
}

.vibration-value {
  font-size: 36px;
  font-weight: bold;
}

.vibration-label {
  font-size: 14px;
  margin-top: 5px;
}

.vibration-status {
  font-size: 18px;
  margin-top: 10px;
  font-weight: 600;
}

.sensitivity-info {
  background: #f5f5f5;
  padding: 15px;
  border-radius: 8px;
  margin-bottom: 20px;
}

.info-item {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
  font-size: 13px;
}

.info-item:last-child {
  margin-bottom: 0;
}

.info-label {
  color: #666;
}

.info-value {
  color: #333;
  font-weight: 500;
}
</style>
