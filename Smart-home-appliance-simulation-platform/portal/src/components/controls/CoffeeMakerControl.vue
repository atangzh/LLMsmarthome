<template>
  <div class="coffee-maker-control">
    <h4>☕ 智能咖啡机控制</h4>
    
    <!-- 工作状态 -->
    <div class="control-item">
      <div class="status-display">
        <el-icon :size="60" :color="isWorking ? '#409eff' : '#909399'">
          <CoffeeCup />
        </el-icon>
        <div class="status-text">{{ getStatusText() }}</div>
      </div>
    </div>

    <!-- 咖啡类型 -->
    <div class="control-item">
      <span class="control-label">咖啡类型</span>
      <el-radio-group v-model="coffeeType" :disabled="isWorking" @change="setCoffeeType">
        <el-radio-button value="espresso">浓缩</el-radio-button>
        <el-radio-button value="americano">美式</el-radio-button>
        <el-radio-button value="latte">拿铁</el-radio-button>
        <el-radio-button value="cappuccino">卡布奇诺</el-radio-button>
      </el-radio-group>
    </div>

    <div class="control-item">
      <span class="control-label">咖啡浓度</span>
      <el-radio-group v-model="strength" :disabled="isWorking" @change="setStrength">
        <el-radio-button value="light">淡</el-radio-button>
        <el-radio-button value="medium">中</el-radio-button>
        <el-radio-button value="strong">浓</el-radio-button>
      </el-radio-group>
    </div>

    <!-- 水温控制 -->
    <div class="control-item">
      <span class="control-label">水温: {{ waterTemp }}℃</span>
      <el-slider 
        v-model="waterTemp" 
        :min="85" 
        :max="95" 
        :disabled="isWorking"
        :marks="{ 85: '85℃', 90: '90℃', 95: '95℃' }"
        @change="setWaterTemp"
      />
    </div>

    <!-- 杯量选择 -->
    <div class="control-item">
      <span class="control-label">杯量: {{ cupSize }}ml</span>
      <el-slider 
        v-model="cupSize" 
        :min="30" 
        :max="240" 
        :step="30"
        :disabled="isWorking"
        :marks="{ 30: '小', 120: '中', 240: '大' }"
        @change="setCupSize"
      />
    </div>

    <!-- 制作按钮 -->
    <div class="control-item">
      <el-button 
        type="primary" 
        @click="makeCoffee"
        size="large"
        style="width: 100%"
        :disabled="isWorking || waterLevel < 20"
        :loading="isWorking"
      >
        {{ isWorking ? '制作中...' : '开始制作' }}
      </el-button>
    </div>

    <!-- 预约功能 -->
    <div class="control-item">
      <span class="control-label">预约制作</span>
      <el-time-picker
        v-model="reserveTime"
        placeholder="选择预约时间"
        format="HH:mm"
        style="width: 100%; margin-bottom: 10px"
        :disabled="isWorking"
      />
      <el-button @click="setReserve" type="primary" size="small" :disabled="isWorking">
        设置预约
      </el-button>
    </div>

    <!-- 水位和豆量 -->
    <div class="control-item">
      <span class="control-label">水位: {{ waterLevel }}%</span>
      <el-progress :percentage="waterLevel" :color="waterLevel < 20 ? '#f56c6c' : '#67c23a'" />
      <el-alert
        v-if="waterLevel < 20"
        title="水位过低，请加水"
        type="warning"
        :closable="false"
        style="margin-top: 10px"
      />
    </div>

    <div class="control-item">
      <span class="control-label">咖啡豆: {{ beanLevel }}%</span>
      <el-progress :percentage="beanLevel" :color="beanLevel < 20 ? '#f56c6c' : '#67c23a'" />
      <el-alert
        v-if="beanLevel < 20"
        title="咖啡豆不足，请添加"
        type="warning"
        :closable="false"
        style="margin-top: 10px"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { CoffeeCup } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import type { Device } from '@/types/device'

const props = defineProps<{ device: Device }>()
const emit = defineEmits(['command'])

const isWorking = ref(false)
const coffeeType = ref('americano')
const strength = ref('medium')
const waterTemp = ref(90)
const cupSize = ref(120)
const waterLevel = ref(75)
const beanLevel = ref(60)
const reserveTime = ref(null)

const makeCoffee = () => {
  if (waterLevel.value < 20) {
    ElMessage.error('水位不足，无法制作')
    return
  }
  if (beanLevel.value < 20) {
    ElMessage.error('咖啡豆不足，无法制作')
    return
  }
  
  isWorking.value = true
  emit('command', 'make_coffee', {
    type: coffeeType.value,
    strength: strength.value,
    waterTemp: waterTemp.value,
    cupSize: cupSize.value
  })
  
  // 模拟制作过程
  setTimeout(() => {
    isWorking.value = false
    waterLevel.value = Math.max(0, waterLevel.value - 10)
    beanLevel.value = Math.max(0, beanLevel.value - 5)
    ElMessage.success('咖啡制作完成，请享用！')
  }, 3000)
}

const setCoffeeType = (value: string) => {
  emit('command', 'set_coffee_type', { type: value })
}

const setStrength = (value: string) => {
  emit('command', 'set_strength', { strength: value })
}

const setWaterTemp = (value: number) => {
  emit('command', 'set_water_temp', { temp: value })
}

const setCupSize = (value: number) => {
  emit('command', 'set_cup_size', { size: value })
}

const setReserve = () => {
  if (!reserveTime.value) {
    ElMessage.warning('请选择预约时间')
    return
  }
  emit('command', 'set_reserve', { time: reserveTime.value })
  ElMessage.success('预约设置成功')
}

const getStatusText = () => {
  if (isWorking.value) return '制作中'
  return '待机'
}
</script>

<style scoped>
.coffee-maker-control h4 {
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
  padding: 30px;
  background: #f5f5f5;
  border-radius: 12px;
}

.status-text {
  margin-top: 15px;
  font-size: 18px;
  font-weight: bold;
  color: #333;
}
</style>
