<template>
  <div class="smart-doorbell-control">
    <h4>🔔 智能猫眼/门铃控制</h4>
    
    <!-- 开关 -->
    <div class="control-item">
      <span class="control-label">电源开关</span>
      <el-switch v-model="isOn" @change="togglePower" size="large" />
    </div>

    <!-- 访客检测状态 -->
    <div class="visitor-display" :class="{ active: visitorDetected }">
      <div class="visitor-icon">{{ visitorDetected ? '👤' : '🚪' }}</div>
      <div class="visitor-label">{{ visitorDetected ? '检测到访客' : '无访客' }}</div>
      <div class="recording-status" v-if="recording">
        <el-tag type="danger" effect="dark">● 录制中</el-tag>
      </div>
    </div>

    <!-- 最后访客时间 -->
    <div class="control-item" v-if="lastVisitTime">
      <span class="control-label">最后访客时间</span>
      <el-input :value="lastVisitTime" readonly />
    </div>

    <!-- 存储空间 -->
    <div class="control-item">
      <span class="control-label">存储空间: {{ storageStatus }}%</span>
      <el-progress 
        :percentage="storageStatus" 
        :color="storageStatus < 20 ? '#f56c6c' : '#409eff'"
        :format="() => `${storageStatus}%`"
      />
    </div>

    <!-- 清理存储按钮 -->
    <div class="control-item">
      <el-button 
        type="primary" 
        @click="clearStorage"
        :disabled="!isOn || storageStatus > 90"
        style="width: 100%"
      >
        清理存储空间
      </el-button>
    </div>

    <el-alert
      v-if="storageStatus < 20"
      title="存储空间不足，请及时清理"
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
const visitorDetected = ref(props.device.properties?.visitorDetected || false)
const storageStatus = ref(props.device.properties?.storageStatus || 75)
const lastVisitTime = ref(props.device.properties?.lastVisitTime || '')
const recording = ref(props.device.properties?.recording || false)

// 监听设备状态变化
watch(() => props.device.properties, (newProps) => {
  if (newProps) {
    visitorDetected.value = newProps.visitorDetected || false
    storageStatus.value = newProps.storageStatus || 75
    lastVisitTime.value = newProps.lastVisitTime || ''
    recording.value = newProps.recording || false
  }
}, { deep: true })

const togglePower = () => {
  emit('command', 'toggle')
}

const clearStorage = () => {
  emit('command', 'clearStorage', {})
}
</script>

<style scoped>
.smart-doorbell-control h4 {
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

.visitor-display {
  text-align: center;
  margin: 30px 0;
  padding: 20px;
  background: #f5f5f5;
  border-radius: 8px;
  transition: all 0.3s;
}

.visitor-display.active {
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  color: white;
  animation: pulse 1s infinite;
}

@keyframes pulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.02); }
}

.visitor-icon {
  font-size: 48px;
  margin-bottom: 10px;
}

.visitor-label {
  font-size: 16px;
  font-weight: 600;
}

.recording-status {
  margin-top: 10px;
}
</style>
