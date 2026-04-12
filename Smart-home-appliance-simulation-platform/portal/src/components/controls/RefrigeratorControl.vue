<template>
  <div class="refrigerator-control">
    <h4>🧊 智能冰箱控制</h4>
    
    <!-- 温度控制 -->
    <div class="control-item">
      <span class="control-label">冷藏室温度: {{ fridgeTemp }}℃</span>
      <el-slider 
        v-model="fridgeTemp" 
        :min="2" 
        :max="8" 
        :marks="{ 2: '2℃', 5: '5℃', 8: '8℃' }"
        @change="setFridgeTemp"
      />
    </div>

    <div class="control-item">
      <span class="control-label">冷冻室温度: {{ freezerTemp }}℃</span>
      <el-slider 
        v-model="freezerTemp" 
        :min="-24" 
        :max="-16" 
        :marks="{ '-24': '-24℃', '-20': '-20℃', '-16': '-16℃' }"
        @change="setFreezerTemp"
      />
    </div>

    <!-- 工作模式 -->
    <div class="control-item">
      <span class="control-label">工作模式</span>
      <el-radio-group v-model="mode" @change="setMode">
        <el-radio-button value="normal">标准</el-radio-button>
        <el-radio-button value="eco">节能</el-radio-button>
        <el-radio-button value="quick_freeze">速冻</el-radio-button>
      </el-radio-group>
    </div>

    <!-- 能耗统计 -->
    <div class="control-item">
      <span class="control-label">今日能耗</span>
      <div class="energy-display">
        <el-statistic :value="energyConsumption" suffix="kWh">
          <template #prefix>
            <el-icon><Lightning /></el-icon>
          </template>
        </el-statistic>
      </div>
    </div>

    <!-- 食材过期提醒 -->
    <div class="control-item">
      <span class="control-label">食材提醒</span>
      <el-alert
        v-for="(item, index) in expiringItems"
        :key="index"
        :title="item.name + ' 将在 ' + item.daysLeft + ' 天后过期'"
        :type="item.daysLeft <= 1 ? 'error' : 'warning'"
        :closable="false"
        style="margin-bottom: 8px"
      />
      <el-empty v-if="expiringItems.length === 0" description="暂无即将过期食材" :image-size="60" />
    </div>

    <!-- 门状态 -->
    <div class="control-item">
      <el-tag :type="doorOpen ? 'danger' : 'success'">
        {{ doorOpen ? '门已打开' : '门已关闭' }}
      </el-tag>
      <el-button @click="simulateDoor" size="small" style="margin-left: 10px">
        模拟开关门
      </el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { Lightning } from '@element-plus/icons-vue'
import type { Device } from '@/types/device'

const props = defineProps<{ device: Device }>()
const emit = defineEmits(['command'])

const fridgeTemp = ref(props.device.properties?.fridgeTemp || 5)
const freezerTemp = ref(props.device.properties?.freezerTemp || -18)
const mode = ref(props.device.properties?.mode || 'normal')
const energyConsumption = ref(props.device.properties?.energyConsumption || 1.2)
const doorOpen = ref(props.device.properties?.doorOpen || false)
const expiringItems = ref(props.device.properties?.expiringItems || [
  { name: '牛奶', daysLeft: 2 },
  { name: '鸡蛋', daysLeft: 5 }
])

const setFridgeTemp = (value: number) => {
  emit('command', 'set_fridge_temp', { temp: value })
}

const setFreezerTemp = (value: number) => {
  emit('command', 'set_freezer_temp', { temp: value })
}

const setMode = (value: string) => {
  emit('command', 'set_mode', { mode: value })
}

const simulateDoor = () => {
  doorOpen.value = !doorOpen.value
  emit('command', 'simulate_door', { open: doorOpen.value })
}
</script>

<style scoped>
.refrigerator-control h4 {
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

.energy-display {
  background: #f5f5f5;
  padding: 15px;
  border-radius: 8px;
  text-align: center;
}
</style>
