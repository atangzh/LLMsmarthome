<template>
  <div class="smart-lock-control">
    <h4>🔐 智能门锁控制</h4>
    
    <!-- 锁定状态 -->
    <div class="lock-status">
      <div class="status-icon" :class="{ locked: isLocked }">
        <el-icon :size="60">
          <Lock v-if="isLocked" />
          <Unlock v-else />
        </el-icon>
      </div>
      <div class="status-text">{{ isLocked ? '已锁定' : '已解锁' }}</div>
    </div>

    <!-- 控制按钮 -->
    <div class="control-item">
      <el-button 
        :type="isLocked ? 'success' : 'danger'" 
        @click="toggleLock"
        size="large"
        style="width: 100%"
      >
        {{ isLocked ? '解锁' : '上锁' }}
      </el-button>
    </div>

    <!-- 电量显示 -->
    <div class="control-item">
      <span class="control-label">剩余电量: {{ battery }}%</span>
      <el-progress 
        :percentage="battery" 
        :color="getBatteryColor()"
        :status="battery < 20 ? 'exception' : undefined"
      />
      <el-alert
        v-if="battery < 20"
        title="电量过低，请及时更换电池"
        type="error"
        :closable="false"
        style="margin-top: 10px"
      />
    </div>

    <!-- 临时密码 -->
    <div class="control-item">
      <span class="control-label">临时密码管理</span>
      <el-input
        v-model="tempPassword"
        placeholder="输入6位临时密码"
        maxlength="6"
        style="margin-bottom: 10px"
      />
      <el-button @click="addTempPassword" type="primary" size="small">
        生成临时密码
      </el-button>
    </div>

    <!-- 开锁日志 -->
    <div class="control-item">
      <span class="control-label">开锁日志</span>
      <el-timeline style="margin-top: 10px">
        <el-timeline-item
          v-for="(log, index) in unlockLogs"
          :key="index"
          :timestamp="log.time"
          placement="top"
        >
          {{ log.method }} - {{ log.user }}
        </el-timeline-item>
      </el-timeline>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { Lock, Unlock } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import type { Device } from '@/types/device'

const props = defineProps<{ device: Device }>()
const emit = defineEmits(['command'])

const isLocked = ref(props.device.status !== 'on')
const battery = ref(props.device.properties?.battery || 85)
const tempPassword = ref('')
const unlockLogs = ref(props.device.properties?.logs || [
  { time: '2026-02-15 14:30', method: '指纹解锁', user: '主人' },
  { time: '2026-02-15 12:15', method: '密码解锁', user: '家人' }
])

const toggleLock = () => {
  isLocked.value = !isLocked.value
  emit('command', 'toggle_lock')
}

const addTempPassword = () => {
  if (tempPassword.value.length !== 6) {
    ElMessage.warning('请输入6位数字密码')
    return
  }
  emit('command', 'add_temp_password', { password: tempPassword.value })
  ElMessage.success('临时密码已生成')
  tempPassword.value = ''
}

const getBatteryColor = () => {
  if (battery.value > 50) return '#67c23a'
  if (battery.value > 20) return '#e6a23c'
  return '#f56c6c'
}
</script>

<style scoped>
.smart-lock-control h4 {
  margin: 0 0 20px 0;
}

.lock-status {
  text-align: center;
  margin: 30px 0;
  padding: 30px;
  background: #f5f5f5;
  border-radius: 12px;
}

.status-icon {
  color: #52c41a;
  transition: all 0.3s;
}

.status-icon.locked {
  color: #f5222d;
}

.status-text {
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
</style>