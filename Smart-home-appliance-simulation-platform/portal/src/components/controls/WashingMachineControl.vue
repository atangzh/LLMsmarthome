<template>
  <div class="washing-machine-control">
    <h4>👕 智能洗衣机控制</h4>
    
    <!-- 工作状态 -->
    <div class="control-item">
      <div class="status-display">
        <el-tag :type="getStatusType()" size="large">
          {{ getStatusText() }}
        </el-tag>
      </div>
    </div>

    <!-- 工作阶段进度 -->
    <div class="control-item" v-if="isRunning">
      <span class="control-label">当前阶段: {{ getStageText() }}</span>
      <el-progress 
        :percentage="progress" 
        :status="progress === 100 ? 'success' : undefined"
      />
      <div style="margin-top: 10px; text-align: center; color: #666;">
        剩余时间: {{ remainingTime }} 分钟
      </div>
    </div>

    <!-- 洗涤程序 -->
    <div class="control-item">
      <span class="control-label">洗涤程序</span>
      <el-select 
        v-model="program" 
        placeholder="选择程序" 
        style="width: 100%"
        :disabled="isRunning"
        @change="setProgram"
      >
        <el-option label="标准洗" value="standard" />
        <el-option label="快速洗" value="quick" />
        <el-option label="强力洗" value="heavy" />
        <el-option label="羊毛洗" value="wool" />
        <el-option label="单脱水" value="spin_only" />
      </el-select>
    </div>

    <!-- 水温选择 -->
    <div class="control-item">
      <span class="control-label">水温</span>
      <el-radio-group v-model="waterTemp" :disabled="isRunning" @change="setWaterTemp">
        <el-radio-button value="cold">冷水</el-radio-button>
        <el-radio-button value="30">30℃</el-radio-button>
        <el-radio-button value="40">40℃</el-radio-button>
        <el-radio-button value="60">60℃</el-radio-button>
      </el-radio-group>
    </div>

    <!-- 控制按钮 -->
    <div class="control-item">
      <el-button 
        v-if="!isRunning" 
        type="primary" 
        @click="start"
        size="large"
        style="width: 100%"
      >
        启动洗涤
      </el-button>
      <div v-else class="button-group">
        <el-button type="warning" @click="pause" class="flex-button">
          {{ isPaused ? '继续' : '暂停' }}
        </el-button>
        <el-button type="danger" @click="stop" class="flex-button">
          停止
        </el-button>
      </div>
    </div>

    <!-- 故障码显示 -->
    <el-alert
      v-if="errorCode"
      :title="'故障码: ' + errorCode"
      type="error"
      :closable="false"
      style="margin-top: 10px"
    >
      <template #default>
        {{ getErrorMessage() }}
      </template>
    </el-alert>

    <!-- 完成提示 -->
    <el-alert
      v-if="completed"
      title="洗涤完成，请及时取出衣物"
      type="success"
      :closable="false"
      style="margin-top: 10px"
    />
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import type { Device } from '@/types/device'

const props = defineProps<{ device: Device }>()
const emit = defineEmits(['command'])

const isRunning = ref(props.device.properties?.isRunning || false)
const isPaused = ref(false)
const completed = ref(false)
const stage = ref(props.device.properties?.stage || 'idle')  // idle, wash, rinse, spin, done
const progress = ref(0)
const remainingTime = ref(45)
const program = ref('standard')
const waterTemp = ref('cold')
const errorCode = ref('')

const start = () => {
  emit('command', 'start', { program: program.value, waterTemp: waterTemp.value })
  isRunning.value = true
  completed.value = false
  ElMessage.success('洗衣机已启动')
}

const pause = () => {
  isPaused.value = !isPaused.value
  emit('command', 'pause')
  ElMessage.info(isPaused.value ? '已暂停' : '已继续')
}

const stop = () => {
  emit('command', 'stop')
  isRunning.value = false
  isPaused.value = false
  progress.value = 0
  stage.value = 'idle'
  ElMessage.warning('洗涤已停止')
}

const setProgram = (value: string) => {
  emit('command', 'set_program', { program: value })
}

const setWaterTemp = (value: string) => {
  emit('command', 'set_water_temp', { temp: value })
}

const getStatusType = () => {
  if (completed.value) return 'success'
  if (errorCode.value) return 'danger'
  if (isRunning.value) return 'primary'
  return 'info'
}

const getStatusText = () => {
  if (completed.value) return '洗涤完成'
  if (errorCode.value) return '故障'
  if (isPaused.value) return '已暂停'
  if (isRunning.value) return '运行中'
  return '待机'
}

const getStageText = () => {
  const stages: Record<string, string> = {
    idle: '待机',
    wash: '洗涤中',
    rinse: '漂洗中',
    spin: '脱水中',
    done: '完成'
  }
  return stages[stage.value] || '未知'
}

const getErrorMessage = () => {
  const errors: Record<string, string> = {
    E01: '进水超时，请检查水龙头',
    E02: '排水故障，请检查排水管',
    E03: '门未关闭，请关闭舱门',
    E04: '电机故障，请联系维修'
  }
  return errors[errorCode.value] || '未知故障'
}
</script>

<style scoped>
.washing-machine-control h4 {
  margin: 0 0 20px 0;
}

.control-item {
  margin-bottom: 25px;
}

.control-label {
  display: block;
  margin-bottom: 10px;
  color: #666;
  font-weight: 500;
}

.status-display {
  text-align: center;
  padding: 20px;
  background: #f5f5f5;
  border-radius: 8px;
}

.button-group {
  display: flex;
  gap: 10px;
  width: 100%;
}

.flex-button {
  flex: 1;
}
</style>
