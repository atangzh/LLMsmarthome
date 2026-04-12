<template>
  <div class="water-leak-sensor-control">
    <h4>💧 水浸传感器</h4>
    
    <div class="leak-status" :class="{ leaking: isLeaking }">
      <el-icon :size="80">
        <component :is="isLeaking ? 'WarningFilled' : 'CircleCheck'" />
      </el-icon>
      <div class="status-text">
        {{ isLeaking ? '⚠️ 检测到漏水！' : '✓ 正常' }}
      </div>
    </div>

    <div class="control-item">
      <span class="control-label">电池电量: {{ battery }}%</span>
      <el-progress :percentage="battery" />
    </div>

    <div class="control-item" v-if="isLeaking">
      <el-button @click="acknowledge" type="danger" style="width: 100%">
        确认警报
      </el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import type { Device } from '@/types/device'

const props = defineProps<{ device: Device }>()
const emit = defineEmits(['command'])

const isLeaking = ref(props.device.properties?.leaking || false)
const battery = ref(props.device.properties?.battery || 95)

const acknowledge = () => {
  emit('command', 'acknowledge')
  isLeaking.value = false
}
</script>

<style scoped>
.water-leak-sensor-control h4 {
  margin: 0 0 20px 0;
}

.leak-status {
  text-align: center;
  padding: 30px;
  background: #f0f9ff;
  border-radius: 12px;
  margin-bottom: 20px;
  color: #52c41a;
}

.leak-status.leaking {
  background: #fff1f0;
  color: #f5222d;
  animation: pulse 1s infinite;
}

.status-text {
  margin-top: 15px;
  font-size: 18px;
  font-weight: bold;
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