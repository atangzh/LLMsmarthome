<template>
  <div class="smoke-detector-control">
    <h4>🚨 烟雾探测器</h4>
    
    <!-- 报警状态 -->
    <div class="alarm-status" :class="{ alarming: isAlarming }">
      <el-icon :size="80" class="alarm-icon">
        <Warning />
      </el-icon>
      <div class="alarm-text">
        {{ isAlarming ? '⚠️ 检测到烟雾！' : '✓ 正常监控中' }}
      </div>
    </div>

    <!-- 烟雾浓度 -->
    <div class="control-item">
      <span class="control-label">烟雾浓度</span>
      <el-progress
        :percentage="smokeLevel"
        :color="getSmokeColor()"
        :status="smokeLevel > 50 ? 'exception' : undefined"
      />
      <div class="smoke-value">{{ smokeLevel }}%</div>
    </div>

    <!-- 电池状态 -->
    <div class="control-item">
      <span class="control-label">电池电量: {{ battery }}%</span>
      <el-progress :percentage="battery" :color="getBatteryColor()" />
    </div>

    <!-- 测试按钮 -->
    <div class="control-item">
      <el-button @click="testAlarm" type="warning" style="width: 100%">
        测试报警
      </el-button>
    </div>

    <!-- 静音按钮 -->
    <div class="control-item" v-if="isAlarming">
      <el-button @click="muteAlarm" type="danger" style="width: 100%">
        静音报警
      </el-button>
    </div>

    <!-- 自检记录 -->
    <div class="control-item">
      <span class="control-label">最后自检时间</span>
      <div class="last-check">{{ lastCheckTime }}</div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { Warning } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import type { Device } from '@/types/device'

const props = defineProps<{ device: Device }>()
const emit = defineEmits(['command'])

const isAlarming = ref(props.device.properties?.alarming || false)
const smokeLevel = ref(props.device.properties?.smokeLevel || 5)
const battery = ref(props.device.properties?.battery || 90)
const lastCheckTime = ref(props.device.properties?.lastCheckTime || '2026-02-15 10:00')

const testAlarm = () => {
  emit('command', 'test_alarm')
  ElMessage.info('正在测试报警...')
}

const muteAlarm = () => {
  emit('command', 'mute_alarm')
  isAlarming.value = false
  ElMessage.success('报警已静音')
}

const getSmokeColor = () => {
  if (smokeLevel.value < 30) return '#67c23a'
  if (smokeLevel.value < 50) return '#e6a23c'
  return '#f56c6c'
}

const getBatteryColor = () => {
  if (battery.value > 50) return '#67c23a'
  if (battery.value > 20) return '#e6a23c'
  return '#f56c6c'
}
</script>

<style scoped>
.smoke-detector-control h4 {
  margin: 0 0 20px 0;
}

.alarm-status {
  text-align: center;
  padding: 30px;
  background: #f0f9ff;
  border-radius: 12px;
  margin-bottom: 20px;
  transition: all 0.3s;
}

.alarm-status.alarming {
  background: #fff1f0;
  animation: pulse 1s infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.7; }
}

.alarm-icon {
  color: #52c41a;
}

.alarm-status.alarming .alarm-icon {
  color: #f5222d;
}

.alarm-text {
  margin-top: 15px;
  font-size: 18px;
  font-weight: bold;
  color: #333;
}

.control-item {
  margin-bottom: 20px;
}

.control-label {
  display: block;
  margin-bottom: 10px;
  color: #666;
  font-weight: 500;
}

.smoke-value {
  text-align: center;
  margin-top: 5px;
  font-size: 24px;
  font-weight: bold;
  color: #333;
}

.last-check {
  padding: 10px;
  background: #f5f5f5;
  border-radius: 4px;
  text-align: center;
  color: #666;
}
</style>