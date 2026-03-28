<template>
  <div class="smart-mirror-control">
    <h4>🪞 智能魔镜控制</h4>
    
    <!-- 电源控制 -->
    <div class="control-item">
      <el-button 
        :type="isOn ? 'danger' : 'success'" 
        @click="togglePower"
        size="large"
        style="width: 100%"
      >
        {{ isOn ? '关闭显示' : '开启显示' }}
      </el-button>
    </div>

    <!-- 界面切换 -->
    <div class="control-item">
      <span class="control-label">界面模式</span>
      <el-radio-group v-model="displayMode" :disabled="!isOn" @change="setDisplayMode">
        <el-radio-button value="home">主页</el-radio-button>
        <el-radio-button value="health">健康</el-radio-button>
        <el-radio-button value="weather">天气</el-radio-button>
        <el-radio-button value="calendar">日历</el-radio-button>
      </el-radio-group>
    </div>

    <!-- 健康数据展示 -->
    <div class="control-item" v-if="displayMode === 'health' && isOn">
      <span class="control-label">健康数据</span>
      <el-row :gutter="20">
        <el-col :span="12">
          <el-card shadow="hover">
            <el-statistic title="体重" :value="healthData.weight" suffix="kg" />
          </el-card>
        </el-col>
        <el-col :span="12">
          <el-card shadow="hover">
            <el-statistic title="BMI" :value="healthData.bmi" />
          </el-card>
        </el-col>
      </el-row>
      <el-row :gutter="20" style="margin-top: 15px">
        <el-col :span="12">
          <el-card shadow="hover">
            <el-statistic title="心率" :value="healthData.heartRate" suffix="bpm" />
          </el-card>
        </el-col>
        <el-col :span="12">
          <el-card shadow="hover">
            <el-statistic title="体脂率" :value="healthData.bodyFat" suffix="%" />
          </el-card>
        </el-col>
      </el-row>
    </div>

    <!-- 天气信息 -->
    <div class="control-item" v-if="displayMode === 'weather' && isOn">
      <span class="control-label">天气信息</span>
      <el-card shadow="hover">
        <div class="weather-info">
          <div class="weather-temp">{{ weatherData.temp }}℃</div>
          <div class="weather-desc">{{ weatherData.description }}</div>
          <div class="weather-detail">
            湿度: {{ weatherData.humidity }}% | 风速: {{ weatherData.windSpeed }}m/s
          </div>
        </div>
      </el-card>
    </div>

    <!-- 亮度控制 -->
    <div class="control-item">
      <span class="control-label">屏幕亮度: {{ brightness }}</span>
      <el-slider 
        v-model="brightness" 
        :min="0" 
        :max="100" 
        :disabled="!isOn"
        @change="setBrightness"
      />
    </div>

    <!-- 语音助手 -->
    <div class="control-item">
      <el-space>
        <span class="control-label">语音助手:</span>
        <el-switch v-model="voiceAssistant" :disabled="!isOn" @change="setVoiceAssistant" />
      </el-space>
    </div>

    <!-- 自动唤醒 -->
    <div class="control-item">
      <el-space>
        <span class="control-label">人脸识别唤醒:</span>
        <el-switch v-model="faceWake" :disabled="!isOn" @change="setFaceWake" />
      </el-space>
    </div>

    <!-- 显示内容设置 -->
    <div class="control-item">
      <span class="control-label">显示内容</span>
      <el-checkbox-group v-model="displayItems" :disabled="!isOn" @change="setDisplayItems">
        <el-checkbox label="time">时间</el-checkbox>
        <el-checkbox label="date">日期</el-checkbox>
        <el-checkbox label="weather">天气</el-checkbox>
        <el-checkbox label="news">新闻</el-checkbox>
        <el-checkbox label="schedule">日程</el-checkbox>
      </el-checkbox-group>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import type { Device } from '@/types/device'

const props = defineProps<{ device: Device }>()
const emit = defineEmits(['command'])

const isOn = ref(props.device.properties?.status !== 'off')
const displayMode = ref(props.device.properties?.displayMode || 'home')
const brightness = ref(props.device.properties?.brightness || 70)
const voiceAssistant = ref(props.device.properties?.voiceAssistant !== false)
const faceWake = ref(props.device.properties?.faceWake !== false)
const displayItems = ref(props.device.properties?.displayItems || ['time', 'date', 'weather'])

const healthData = ref(props.device.properties?.healthData || {
  weight: 65.5,
  bmi: 22.3,
  heartRate: 72,
  bodyFat: 18.5
})

const weatherData = ref(props.device.properties?.weatherData || {
  temp: 22,
  description: '晴天',
  humidity: 55,
  windSpeed: 2.5
})

const togglePower = () => {
  isOn.value = !isOn.value
  emit('command', 'toggle')
}

const setDisplayMode = (value: string) => {
  emit('command', 'set_display_mode', { mode: value })
}

const setBrightness = (value: number) => {
  emit('command', 'set_brightness', { brightness: value })
}

const setVoiceAssistant = (value: boolean) => {
  emit('command', 'set_voice_assistant', { enabled: value })
}

const setFaceWake = (value: boolean) => {
  emit('command', 'set_face_wake', { enabled: value })
}

const setDisplayItems = (value: string[]) => {
  emit('command', 'set_display_items', { items: value })
}
</script>

<style scoped>
.smart-mirror-control h4 {
  margin: 0 0 20px 0;
}

.control-item {
  margin-bottom: 25px;
}

.control-label {
  color: #666;
  font-weight: 500;
}

.weather-info {
  text-align: center;
  padding: 20px;
}

.weather-temp {
  font-size: 48px;
  font-weight: bold;
  color: #409eff;
  margin-bottom: 10px;
}

.weather-desc {
  font-size: 18px;
  color: #666;
  margin-bottom: 10px;
}

.weather-detail {
  font-size: 14px;
  color: #999;
}
</style>
