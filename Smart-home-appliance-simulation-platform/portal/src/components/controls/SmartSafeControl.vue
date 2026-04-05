<template>
  <div class="smart-safe-control">
    <h4>🔐 智能保险箱控制</h4>
    
    <!-- 锁定状态显示 -->
    <div class="lock-display" :class="{ locked: locked }">
      <div class="lock-icon">{{ locked ? '🔒' : '🔓' }}</div>
      <div class="lock-label">{{ locked ? '已锁定' : '已解锁' }}</div>
    </div>

    <!-- 密码输入 -->
    <div class="control-item" v-if="locked">
      <span class="control-label">输入密码解锁</span>
      <el-input 
        v-model="password" 
        type="password"
        placeholder="请输入密码"
        show-password
        @keyup.enter="unlock"
      />
      <el-button 
        type="primary" 
        @click="unlock"
        style="width: 100%; margin-top: 10px"
      >
        解锁
      </el-button>
    </div>

    <!-- 锁定按钮 -->
    <div class="control-item" v-else>
      <el-button 
        type="danger" 
        @click="lock"
        style="width: 100%"
      >
        锁定保险箱
      </el-button>
    </div>

    <!-- 错误尝试次数 -->
    <div class="control-item" v-if="attemptCount > 0">
      <el-alert
        :title="`密码错误次数: ${attemptCount}`"
        type="error"
        :closable="false"
      />
      <el-button 
        type="warning" 
        @click="resetAttempts"
        size="small"
        style="width: 100%; margin-top: 10px"
      >
        重置错误次数
      </el-button>
    </div>

    <!-- 最后访问时间 -->
    <div class="control-item" v-if="lastAccessTime">
      <span class="control-label">最后访问时间</span>
      <el-input :value="lastAccessTime" readonly />
    </div>

    <el-alert
      title="默认密码: 123456"
      type="info"
      :closable="false"
      style="margin-top: 10px"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import type { Device } from '@/types/device'

const props = defineProps<{ device: Device }>()
const emit = defineEmits(['command'])

const locked = ref(props.device.properties?.locked !== false)
const attemptCount = ref(props.device.properties?.attemptCount || 0)
const lastAccessTime = ref(props.device.properties?.lastAccessTime || '')
const password = ref('')

// 监听设备状态变化
watch(() => props.device.properties, (newProps) => {
  if (newProps) {
    locked.value = newProps.locked !== false
    attemptCount.value = newProps.attemptCount || 0
    lastAccessTime.value = newProps.lastAccessTime || ''
  }
}, { deep: true })

const unlock = () => {
  if (!password.value) {
    ElMessage.warning('请输入密码')
    return
  }
  emit('command', 'unlock', { password: password.value })
  password.value = ''
}

const lock = () => {
  emit('command', 'lock', {})
}

const resetAttempts = () => {
  emit('command', 'resetAttempts', {})
}
</script>

<style scoped>
.smart-safe-control h4 {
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

.lock-display {
  text-align: center;
  margin: 30px 0;
  padding: 30px;
  border-radius: 8px;
  transition: all 0.3s;
}

.lock-display.locked {
  background: linear-gradient(135deg, #f56c6c 0%, #c0392b 100%);
  color: white;
}

.lock-display:not(.locked) {
  background: linear-gradient(135deg, #67c23a 0%, #27ae60 100%);
  color: white;
}

.lock-icon {
  font-size: 64px;
  margin-bottom: 10px;
}

.lock-label {
  font-size: 20px;
  font-weight: 600;
}
</style>
