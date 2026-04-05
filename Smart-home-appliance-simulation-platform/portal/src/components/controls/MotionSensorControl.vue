<template>
  <div class="motion-sensor-control">
    <h4>👁️ 人体感应器</h4>
    
    <!-- 检测状态 -->
    <div class="detection-status" :class="{ detected: hasMotion }">
      <el-icon :size="80">
        <User />
      </el-icon>
      <div class="status-text">
        {{ hasMotion ? '检测到人体活动' : '无人活动' }}
      </div>
    </div>

    <!-- 停留时间 -->
    <div class="control-item">
      <span class="control-label">停留时间</span>
      <div class="stay-time">{{ stayTime }} 分钟</div>
    </div>

    <!-- 环境亮度 -->
    <div class="control-item">
      <span class="control-label">环境亮度</span>
      <el-progress
        :percentage="brightness"
        :color="getBrightnessColor()"
      />
      <div class="brightness-value">{{ brightness }}% ({{ getBrightnessLevel() }})</div>
    </div>

    <!-- 灵敏度设置 -->
    <div class="control-item">
      <span class="control-label">灵敏度</span>
      <el-radio-group v-model="sensitivity" @change="setSensitivity">
        <el-radio-button value="low">低</el-radio-button>
        <el-radio-button value="medium">中</el-radio-button>
        <el-radio-button value="high">高</el-radio-button>
      </el-radio-group>
    </div>

    <!-- 延时设置 -->
    <div class="control-item">
      <span class="control-label">延时关闭: {{ delay }}秒</span>
      <el-slider
        v-model="delay"
        @change="setDelay"
        :min="10"
        :max="300"
        :step="10"
        :marks="{ 10: '10s', 60: '1min', 180: '3min', 300: '5min' }"
      />
    </div>

    <!-- 联动设置 -->
    <div class="control-item">
      <span class="control-label">联动控制</span>
      <el-checkbox v-model="autoLight" @change="setAutoLight">
        自动开灯
      </el-checkbox>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { User } from '@element-plus/icons-vue'
import type { Device } from '@/types/device'

const props = defineProps<{ device: Device }>()
const emit = defineEmits(['command'])

const hasMotion = ref(props.device.properties?.hasMotion || false)
const stayTime = ref(props.device.properties?.stayTime || 0)
const brightness = ref(props.device.properties?.brightness || 45)
const sensitivity = ref(props.device.properties?.sensitivity || 'medium')
const delay = ref(props.device.properties?.delay || 60)
const autoLight = ref(props.device.properties?.autoLight || false)

const getBrightnessColor = () => {
  if (brightness.value < 30) return '#1890ff'
  if (brightness.value < 70) return '#52c41a'
  return '#faad14'
}

const getBrightnessLevel = () => {
  if (brightness.value < 30) return '较暗'
  if (brightness.value < 70) return '适中'
  return '明亮'
}

const setSensitivity = (value: string) => {
  emit('command', 'set_sensitivity', { sensitivity: value })
}

const setDelay = (value: number) => {
  emit('command', 'set_delay', { delay: value })
}

const setAutoLight = (value: boolean) => {
  emit('command', 'set_auto_light', { autoLight: value })
}
</script>

<style scoped>
.motion-sensor-control h4 {
  margin: 0 0 20px 0;
}

.detection-status {
  text-align: center;
  padding: 30px;
  background: #f5f5f5;
  border-radius: 12px;
  margin-bottom: 20px;
  transition: all 0.3s;
  color: #999;
}

.detection-status.detected {
  background: #e6f7ff;
  color: #1890ff;
}

.status-text {
  margin-top: 15px;
  font-size: 16px;
  font-weight: bold;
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

.stay-time {
  text-align: center;
  font-size: 32px;
  font-weight: bold;
  color: #1890ff;
  padding: 15px;
  background: #f0f9ff;
  border-radius: 8px;
}

.brightness-value {
  text-align: center;
  margin-top: 5px;
  color: #666;
}
</style>