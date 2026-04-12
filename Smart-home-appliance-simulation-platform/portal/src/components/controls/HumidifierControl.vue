<template>
  <div class="humidifier-control">
    <h4>💧 加湿器控制</h4>
    
    <!-- 开关 -->
    <div class="control-item">
      <span class="control-label">电源开关</span>
      <el-switch v-model="isOn" @change="togglePower" size="large" />
    </div>

    <!-- 当前湿度 -->
    <div class="humidity-display">
      <div class="humidity-value">{{ currentHumidity }}%</div>
      <div class="humidity-label">当前湿度</div>
    </div>

    <!-- 目标湿度 -->
    <div class="control-item">
      <span class="control-label">目标湿度: {{ targetHumidity }}%</span>
      <el-slider
        v-model="targetHumidity"
        @change="setTargetHumidity"
        :disabled="!isOn"
        :min="40"
        :max="80"
        :marks="{ 40: '40%', 60: '60%', 80: '80%' }"
      />
    </div>

    <!-- 档位 -->
    <div class="control-item">
      <span class="control-label">雾化档位</span>
      <el-radio-group v-model="level" @change="setLevel" :disabled="!isOn">
        <el-radio-button value="low">低档</el-radio-button>
        <el-radio-button value="medium">中档</el-radio-button>
        <el-radio-button value="high">高档</el-radio-button>
      </el-radio-group>
    </div>

    <!-- 水箱水位 -->
    <div class="control-item">
      <span class="control-label">水箱水位</span>
      <el-progress 
        :percentage="waterLevel" 
        :color="waterLevel < 20 ? '#f56c6c' : '#409eff'"
        :format="() => `${waterLevel}%`"
      />
      <el-alert
        v-if="waterLevel < 20"
        title="水位过低，请及时加水"
        type="warning"
        :closable="false"
        style="margin-top: 10px"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import type { Device } from '@/types/device'

const props = defineProps<{ device: Device }>()
const emit = defineEmits(['command'])

const isOn = ref(props.device.status === 'on')
const currentHumidity = ref(props.device.properties?.currentHumidity || 45)
const targetHumidity = ref(props.device.properties?.targetHumidity || 60)
const level = ref(props.device.properties?.level || 'medium')
const waterLevel = ref(props.device.properties?.waterLevel || 75)

const togglePower = () => {
  console.log('💧 HumidifierControl.togglePower called')
  emit('command', 'toggle')
}
const setTargetHumidity = (value: number) => {
  console.log('💧 HumidifierControl.setTargetHumidity called:', value)
  emit('command', 'set_target_humidity', { targetHumidity: value })
}
const setLevel = (value: string) => {
  console.log('💧 HumidifierControl.setLevel called:', value)
  emit('command', 'set_level', { level: value })
}
</script>

<style scoped>
.humidifier-control h4 {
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

.humidity-display {
  text-align: center;
  margin: 30px 0;
  padding: 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 8px;
  color: white;
}

.humidity-value {
  font-size: 48px;
  font-weight: bold;
}

.humidity-label {
  font-size: 14px;
  margin-top: 5px;
}
</style>