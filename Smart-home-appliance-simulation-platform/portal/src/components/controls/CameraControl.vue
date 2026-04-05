<template>
  <div class="camera-control">
    <h4>📹 智能摄像头控制</h4>
    
    <!-- 云台控制 -->
    <div class="control-item">
      <span class="control-label">云台控制 (PTZ)</span>
      <div class="ptz-control">
        <div class="ptz-row">
          <el-button @click="movePTZ('up')" :icon="ArrowUp" circle />
        </div>
        <div class="ptz-row">
          <el-button @click="movePTZ('left')" :icon="ArrowLeft" circle />
          <el-button @click="movePTZ('home')" circle>Home</el-button>
          <el-button @click="movePTZ('right')" :icon="ArrowRight" circle />
        </div>
        <div class="ptz-row">
          <el-button @click="movePTZ('down')" :icon="ArrowDown" circle />
        </div>
      </div>
      <div class="ptz-info">
        水平: {{ ptzAngle.pan }}° | 垂直: {{ ptzAngle.tilt }}°
      </div>
    </div>

    <!-- 隐私屏蔽 -->
    <div class="control-item">
      <span class="control-label">隐私屏蔽</span>
      <el-switch
        v-model="privacyMode"
        @change="setPrivacyMode"
        active-text="开启"
        inactive-text="关闭"
      />
    </div>

    <!-- 移动侦测 -->
    <div class="control-item">
      <span class="control-label">移动侦测</span>
      <el-switch
        v-model="motionDetection"
        @change="setMotionDetection"
        active-text="开启"
        inactive-text="关闭"
      />
      <el-tag 
        v-if="motionDetection && motionDetected" 
        type="danger" 
        style="margin-left: 10px"
      >
        检测到移动
      </el-tag>
    </div>

    <!-- 录像设置 -->
    <div class="control-item">
      <span class="control-label">录像模式</span>
      <el-radio-group v-model="recordMode" @change="setRecordMode">
        <el-radio-button value="off">关闭</el-radio-button>
        <el-radio-button value="continuous">连续录像</el-radio-button>
        <el-radio-button value="motion">移动触发</el-radio-button>
      </el-radio-group>
    </div>

    <!-- 画质设置 -->
    <div class="control-item">
      <span class="control-label">画质</span>
      <el-select v-model="quality" @change="setQuality">
        <el-option label="流畅 (360P)" value="360p" />
        <el-option label="标清 (480P)" value="480p" />
        <el-option label="高清 (720P)" value="720p" />
        <el-option label="超清 (1080P)" value="1080p" />
      </el-select>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import { ArrowUp, ArrowDown, ArrowLeft, ArrowRight } from '@element-plus/icons-vue'
import type { Device } from '@/types/device'

const props = defineProps<{ device: Device }>()
const emit = defineEmits(['command'])

const ptzAngle = ref(props.device.properties?.ptzAngle || { pan: 0, tilt: 0 })
const privacyMode = ref(props.device.properties?.privacyMode || false)
const motionDetection = ref(props.device.properties?.motionDetection || true)
const motionDetected = ref(false)
const recordMode = ref(props.device.properties?.recordMode || 'event')
const quality = ref(props.device.properties?.quality || '720p')

// 监听设备属性变化
watch(() => props.device.properties, (newProps) => {
  if (newProps) {
    if (newProps.panAngle !== undefined && newProps.tiltAngle !== undefined) {
      ptzAngle.value = { pan: newProps.panAngle, tilt: newProps.tiltAngle }
    }
    if (newProps.privacyMode !== undefined) {
      privacyMode.value = newProps.privacyMode
    }
    if (newProps.motionDetection !== undefined) {
      motionDetection.value = newProps.motionDetection
    }
    if (newProps.recordMode !== undefined) {
      recordMode.value = newProps.recordMode
    }
    if (newProps.quality !== undefined) {
      quality.value = newProps.quality
    }
  }
}, { deep: true })

const movePTZ = (direction: string) => {
  const step = 15
  let newPan = ptzAngle.value.pan
  let newTilt = ptzAngle.value.tilt
  
  switch (direction) {
    case 'up':
      newTilt = Math.min(90, ptzAngle.value.tilt + step)
      break
    case 'down':
      newTilt = Math.max(-90, ptzAngle.value.tilt - step)
      break
    case 'left':
      newPan = Math.max(-180, ptzAngle.value.pan - step)
      break
    case 'right':
      newPan = Math.min(180, ptzAngle.value.pan + step)
      break
    case 'home':
      newPan = 0
      newTilt = 0
      break
  }
  
  emit('command', 'set_ptz', { pan: newPan, tilt: newTilt })
}

const setPrivacyMode = () => {
  emit('command', 'toggle_privacy', {})
}

const setMotionDetection = () => {
  emit('command', 'toggle_motion_detection', {})
}

const setRecordMode = (value: string) => {
  emit('command', 'set_record_mode', { mode: value })
}

const setQuality = (value: string) => {
  emit('command', 'set_quality', { quality: value })
}
</script>

<style scoped>
.camera-control h4 {
  margin: 0 0 20px 0;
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

.ptz-control {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
  padding: 20px;
  background: #f5f5f5;
  border-radius: 8px;
}

.ptz-row {
  display: flex;
  gap: 10px;
}

.ptz-info {
  text-align: center;
  margin-top: 10px;
  color: #666;
  font-size: 14px;
}
</style>