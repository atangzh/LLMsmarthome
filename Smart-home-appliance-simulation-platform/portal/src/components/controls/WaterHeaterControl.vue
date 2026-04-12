<template>
  <div class="water-heater-control">
    <h4>🚿 智能热水器控制</h4>
    
    <!-- 开关控制 -->
    <div class="control-item">
      <el-button 
        :type="isOn ? 'danger' : 'success'" 
        @click="togglePower"
        size="large"
        style="width: 100%"
      >
        {{ isOn ? '关闭' : '开启' }}
      </el-button>
    </div>

    <!-- 当前水温 -->
    <div class="control-item">
      <span class="control-label">当前水温</span>
      <div class="temp-display">
        <el-progress 
          type="dashboard" 
          :percentage="(currentTemp / 75) * 100"
          :color="getTempColor()"
        >
          <template #default>
            <span class="temp-value">{{ currentTemp }}℃</span>
          </template>
        </el-progress>
      </div>
    </div>

    <!-- 目标温度 -->
    <div class="control-item">
      <span class="control-label">目标温度: {{ targetTemp }}℃</span>
      <el-slider 
        v-model="targetTemp" 
        :min="30" 
        :max="75" 
        :disabled="!isOn"
        :marks="{ 30: '30℃', 45: '45℃', 60: '60℃', 75: '75℃' }"
        @change="setTargetTemp"
      />
    </div>

    <!-- 工作模式 -->
    <div class="control-item">
      <span class="control-label">工作模式</span>
      <el-radio-group v-model="mode" @change="setMode" :disabled="!isOn">
        <el-radio-button value="instant">即热</el-radio-button>
        <el-radio-button value="storage">储热</el-radio-button>
        <el-radio-button value="eco">节能</el-radio-button>
      </el-radio-group>
    </div>

    <!-- 可洗浴人数 -->
    <div class="control-item">
      <span class="control-label">预估可洗浴人数</span>
      <div class="people-display">
        <el-icon v-for="n in availablePeople" :key="n" :size="30" color="#409eff">
          <User />
        </el-icon>
        <span style="margin-left: 10px; font-size: 18px; font-weight: bold;">
          {{ availablePeople }} 人
        </span>
      </div>
    </div>

    <!-- 预约功能 -->
    <div class="control-item">
      <span class="control-label">预约加热</span>
      <el-time-picker
        v-model="reserveTime"
        placeholder="选择预约时间"
        format="HH:mm"
        style="width: 100%; margin-bottom: 10px"
      />
      <el-button @click="setReserve" type="primary" size="small" :disabled="!isOn">
        设置预约
      </el-button>
    </div>

    <!-- 安全提示 -->
    <el-alert
      v-if="currentTemp > 60"
      title="水温较高，请注意安全"
      type="warning"
      :closable="false"
    />
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { User } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import type { Device } from '@/types/device'

const props = defineProps<{ device: Device }>()
const emit = defineEmits(['command'])

const isOn = ref(props.device.status === 'on')
const currentTemp = ref(props.device.properties?.currentTemp || 45)
const targetTemp = ref(props.device.properties?.targetTemp || 50)
const mode = ref(props.device.properties?.mode || 'storage')
const availablePeople = ref(props.device.properties?.availablePeople || 3)
const reserveTime = ref(null)

const togglePower = () => {
  isOn.value = !isOn.value
  emit('command', 'toggle')
}

const setTargetTemp = (value: number) => {
  emit('command', 'set_target_temp', { temp: value })
}

const setMode = (value: string) => {
  emit('command', 'set_mode', { mode: value })
}

const setReserve = () => {
  if (!reserveTime.value) {
    ElMessage.warning('请选择预约时间')
    return
  }
  emit('command', 'set_reserve', { time: reserveTime.value })
  ElMessage.success('预约设置成功')
}

const getTempColor = () => {
  if (currentTemp.value < 40) return '#909399'
  if (currentTemp.value < 50) return '#67c23a'
  if (currentTemp.value < 60) return '#e6a23c'
  return '#f56c6c'
}
</script>

<style scoped>
.water-heater-control h4 {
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

.temp-display {
  display: flex;
  justify-content: center;
  padding: 20px;
}

.temp-value {
  font-size: 24px;
  font-weight: bold;
  color: #409eff;
}

.people-display {
  display: flex;
  align-items: center;
  padding: 15px;
  background: #f5f5f5;
  border-radius: 8px;
}
</style>
