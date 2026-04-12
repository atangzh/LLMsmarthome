<template>
  <div class="smart-tv-control">
    <h4>📺 智能电视控制</h4>
    
    <!-- 电源控制 -->
    <div class="control-item">
      <el-button 
        :type="isOn ? 'danger' : 'success'" 
        @click="togglePower"
        size="large"
        style="width: 100%"
      >
        {{ isOn ? '关机' : '开机' }}
      </el-button>
    </div>

    <!-- 输入源选择 -->
    <div class="control-item">
      <span class="control-label">输入源</span>
      <el-select 
        v-model="inputSource" 
        placeholder="选择输入源" 
        style="width: 100%"
        :disabled="!isOn"
        @change="setInputSource"
      >
        <el-option label="HDMI 1" value="hdmi1" />
        <el-option label="HDMI 2" value="hdmi2" />
        <el-option label="HDMI 3" value="hdmi3" />
        <el-option label="系统应用" value="system" />
        <el-option label="USB" value="usb" />
      </el-select>
    </div>

    <!-- 音量控制 -->
    <div class="control-item">
      <span class="control-label">音量: {{ volume }}</span>
      <el-slider 
        v-model="volume" 
        :min="0" 
        :max="100" 
        :disabled="!isOn"
        @change="setVolume"
      />
      <el-space style="margin-top: 10px">
        <el-button @click="mute" :disabled="!isOn" size="small">
          {{ isMuted ? '取消静音' : '静音' }}
        </el-button>
      </el-space>
    </div>

    <!-- 频道控制 -->
    <div class="control-item" v-if="inputSource === 'system'">
      <span class="control-label">当前频道: {{ currentChannel }}</span>
      <el-space wrap>
        <el-button @click="channelUp" :disabled="!isOn">频道+</el-button>
        <el-button @click="channelDown" :disabled="!isOn">频道-</el-button>
      </el-space>
    </div>

    <!-- 应用启动 -->
    <div class="control-item">
      <span class="control-label">应用启动</span>
      <el-space wrap>
        <el-button @click="launchApp('netflix')" :disabled="!isOn" type="primary">
          Netflix
        </el-button>
        <el-button @click="launchApp('youtube')" :disabled="!isOn" type="danger">
          YouTube
        </el-button>
        <el-button @click="launchApp('bilibili')" :disabled="!isOn" type="info">
          哔哩哔哩
        </el-button>
        <el-button @click="launchApp('iqiyi')" :disabled="!isOn" type="success">
          爱奇艺
        </el-button>
      </el-space>
    </div>

    <!-- 画质模式 -->
    <div class="control-item">
      <span class="control-label">画质模式</span>
      <el-radio-group v-model="pictureMode" :disabled="!isOn" @change="setPictureMode">
        <el-radio-button value="standard">标准</el-radio-button>
        <el-radio-button value="vivid">鲜艳</el-radio-button>
        <el-radio-button value="cinema">电影</el-radio-button>
        <el-radio-button value="game">游戏</el-radio-button>
      </el-radio-group>
    </div>

    <!-- 亮度和对比度 -->
    <div class="control-item">
      <span class="control-label">亮度: {{ brightness }}</span>
      <el-slider 
        v-model="brightness" 
        :min="0" 
        :max="100" 
        :disabled="!isOn"
        @change="setBrightness"
      />
    </div>

    <div class="control-item">
      <span class="control-label">对比度: {{ contrast }}</span>
      <el-slider 
        v-model="contrast" 
        :min="0" 
        :max="100" 
        :disabled="!isOn"
        @change="setContrast"
      />
    </div>

    <!-- 当前播放信息 -->
    <div class="control-item" v-if="isOn && currentApp">
      <el-card shadow="hover">
        <template #header>
          <span>正在播放</span>
        </template>
        <div>应用: {{ getAppName(currentApp) }}</div>
      </el-card>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import type { Device } from '@/types/device'

const props = defineProps<{ device: Device }>()
const emit = defineEmits(['command'])

const isOn = ref(props.device.status === 'on')
const inputSource = ref(props.device.properties?.inputSource || 'system')
const volume = ref(props.device.properties?.volume || 30)
const isMuted = ref(false)
const currentChannel = ref(props.device.properties?.currentChannel || 1)
const currentApp = ref(props.device.properties?.currentApp || '')
const pictureMode = ref(props.device.properties?.pictureMode || 'standard')
const brightness = ref(props.device.properties?.brightness || 50)
const contrast = ref(props.device.properties?.contrast || 50)

const togglePower = () => {
  isOn.value = !isOn.value
  emit('command', 'toggle')
}

const setInputSource = (value: string) => {
  emit('command', 'set_input_source', { source: value })
}

const setVolume = (value: number) => {
  emit('command', 'set_volume', { volume: value })
}

const mute = () => {
  isMuted.value = !isMuted.value
  emit('command', 'mute')
  ElMessage.info(isMuted.value ? '已静音' : '已取消静音')
}

const channelUp = () => {
  currentChannel.value++
  emit('command', 'channel_up')
}

const channelDown = () => {
  currentChannel.value = Math.max(1, currentChannel.value - 1)
  emit('command', 'channel_down')
}

const launchApp = (app: string) => {
  currentApp.value = app
  emit('command', 'launch_app', { app })
  ElMessage.success(`正在启动 ${getAppName(app)}`)
}

const setPictureMode = (value: string) => {
  emit('command', 'set_picture_mode', { mode: value })
}

const setBrightness = (value: number) => {
  emit('command', 'set_brightness', { brightness: value })
}

const setContrast = (value: number) => {
  emit('command', 'set_contrast', { contrast: value })
}

const getAppName = (app: string) => {
  const names: Record<string, string> = {
    netflix: 'Netflix',
    youtube: 'YouTube',
    bilibili: '哔哩哔哩',
    iqiyi: '爱奇艺'
  }
  return names[app] || app
}
</script>

<style scoped>
.smart-tv-control h4 {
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
</style>
