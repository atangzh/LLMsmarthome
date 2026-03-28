<template>
  <div class="door-sensor-control">
    <h4>🚪 门窗磁传感器</h4>
    
    <div class="door-status" :class="{ open: isOpen }">
      <el-icon :size="80">
        <component :is="isOpen ? 'FolderOpened' : 'Folder'" />
      </el-icon>
      <div class="status-text">
        {{ isOpen ? '门窗已打开' : '门窗已关闭' }}
      </div>
    </div>

    <div class="control-item">
      <span class="control-label">今日开关次数</span>
      <div class="open-count">{{ openCount }} 次</div>
    </div>

    <div class="control-item">
      <span class="control-label">电池电量: {{ battery }}%</span>
      <el-progress :percentage="battery" />
    </div>

    <div class="control-item">
      <el-checkbox v-model="alertEnabled" @change="setAlert">
        开启异常告警
      </el-checkbox>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import type { Device } from '@/types/device'

const props = defineProps<{ device: Device }>()
const emit = defineEmits(['command'])

const isOpen = ref(props.device.properties?.open || false)
const openCount = ref(props.device.properties?.openCount || 12)
const battery = ref(props.device.properties?.battery || 88)
const alertEnabled = ref(props.device.properties?.alertEnabled || true)

const setAlert = (value: boolean) => {
  emit('command', 'set_alert', { alertEnabled: value })
}
</script>

<style scoped>
.door-sensor-control h4 {
  margin: 0 0 20px 0;
}

.door-status {
  text-align: center;
  padding: 30px;
  background: #f0f9ff;
  border-radius: 12px;
  margin-bottom: 20px;
  color: #52c41a;
}

.door-status.open {
  background: #fff7e6;
  color: #fa8c16;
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

.open-count {
  text-align: center;
  font-size: 32px;
  font-weight: bold;
  color: #1890ff;
  padding: 15px;
  background: #f0f9ff;
  border-radius: 8px;
}
</style>