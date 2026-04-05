<template>
  <div class="smart-toilet-control">
    <h4>🚽 智能马桶控制</h4>
    
    <!-- 座圈温度 -->
    <div class="control-item">
      <span class="control-label">座圈温度: {{ seatTemp }}℃</span>
      <el-slider 
        v-model="seatTemp" 
        :min="0" 
        :max="40" 
        :marks="{ 0: '关闭', 20: '20℃', 30: '30℃', 40: '40℃' }"
        @change="setSeatTemp"
      />
    </div>

    <!-- 水温控制 -->
    <div class="control-item">
      <span class="control-label">冲洗水温: {{ waterTemp }}℃</span>
      <el-slider 
        v-model="waterTemp" 
        :min="0" 
        :max="40" 
        :marks="{ 0: '关闭', 20: '20℃', 30: '30℃', 40: '40℃' }"
        @change="setWaterTemp"
      />
    </div>

    <!-- 水压控制 -->
    <div class="control-item">
      <span class="control-label">水压强度</span>
      <el-radio-group v-model="waterPressure" @change="setWaterPressure">
        <el-radio-button value="low">轻柔</el-radio-button>
        <el-radio-button value="medium">标准</el-radio-button>
        <el-radio-button value="high">强力</el-radio-button>
      </el-radio-group>
    </div>

    <!-- 自动翻盖 -->
    <div class="control-item">
      <el-space>
        <span class="control-label">自动翻盖:</span>
        <el-switch v-model="autoLid" @change="setAutoLid" />
      </el-space>
    </div>

    <!-- 烘干功能 -->
    <div class="control-item">
      <span class="control-label">烘干温度</span>
      <el-radio-group v-model="dryTemp" @change="setDryTemp">
        <el-radio-button value="off">关闭</el-radio-button>
        <el-radio-button value="low">低温</el-radio-button>
        <el-radio-button value="medium">中温</el-radio-button>
        <el-radio-button value="high">高温</el-radio-button>
      </el-radio-group>
    </div>

    <!-- 除臭功能 -->
    <div class="control-item">
      <el-space>
        <span class="control-label">除臭功能:</span>
        <el-switch v-model="deodorize" @change="setDeodorize" />
      </el-space>
    </div>

    <!-- 夜灯 -->
    <div class="control-item">
      <el-space>
        <span class="control-label">夜灯:</span>
        <el-switch v-model="nightLight" @change="setNightLight" />
      </el-space>
    </div>

    <!-- 快捷操作 -->
    <div class="control-item">
      <span class="control-label">快捷操作</span>
      <el-space wrap>
        <el-button @click="flush" type="primary">冲水</el-button>
        <el-button @click="wash">冲洗</el-button>
        <el-button @click="dry">烘干</el-button>
      </el-space>
    </div>

    <!-- 使用统计 -->
    <div class="control-item">
      <span class="control-label">今日使用次数</span>
      <el-statistic :value="usageCount" suffix="次" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import type { Device } from '@/types/device'

const props = defineProps<{ device: Device }>()
const emit = defineEmits(['command'])

const seatTemp = ref(props.device.properties?.seatTemp || 25)
const waterTemp = ref(props.device.properties?.waterTemp || 30)
const waterPressure = ref(props.device.properties?.waterPressure || 'medium')
const autoLid = ref(props.device.properties?.autoLid !== false)
const dryTemp = ref(props.device.properties?.dryTemp || 'medium')
const deodorize = ref(props.device.properties?.deodorize !== false)
const nightLight = ref(props.device.properties?.nightLight !== false)
const usageCount = ref(props.device.properties?.usageCount || 8)

const setSeatTemp = (value: number) => {
  emit('command', 'set_seat_temp', { temp: value })
}

const setWaterTemp = (value: number) => {
  emit('command', 'set_water_temp', { temp: value })
}

const setWaterPressure = (value: string) => {
  emit('command', 'set_water_pressure', { pressure: value })
}

const setAutoLid = (value: boolean) => {
  emit('command', 'set_auto_lid', { enabled: value })
}

const setDryTemp = (value: string) => {
  emit('command', 'set_dry_temp', { temp: value })
}

const setDeodorize = (value: boolean) => {
  emit('command', 'set_deodorize', { enabled: value })
}

const setNightLight = (value: boolean) => {
  emit('command', 'set_night_light', { enabled: value })
}

const flush = () => {
  emit('command', 'flush')
  ElMessage.success('冲水中...')
}

const wash = () => {
  emit('command', 'wash')
  ElMessage.success('冲洗中...')
}

const dry = () => {
  emit('command', 'dry')
  ElMessage.success('烘干中...')
}
</script>

<style scoped>
.smart-toilet-control h4 {
  margin: 0 0 20px 0;
}

.control-item {
  margin-bottom: 25px;
}

.control-label {
  color: #666;
  font-weight: 500;
}
</style>
