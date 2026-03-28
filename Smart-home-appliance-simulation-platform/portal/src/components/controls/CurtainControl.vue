<template>
  <div class="curtain-control">
    <h4>🪟 智能窗帘控制</h4>
    
    <div class="control-item">
      <span class="control-label">开合状态: {{ openPercent }}%</span>
      <el-slider v-model="openPercent" @change="setOpenPercent" :marks="{ 0: '关闭', 50: '半开', 100: '全开' }" />
    </div>

    <div class="control-item">
      <span class="control-label">快捷操作</span>
      <el-space>
        <el-button @click="setOpenPercent(100)">全开</el-button>
        <el-button @click="setOpenPercent(50)">半开</el-button>
        <el-button @click="setOpenPercent(0)">关闭</el-button>
      </el-space>
    </div>

    <div class="control-item">
      <span class="control-label">电机速度</span>
      <el-radio-group v-model="speed" @change="setSpeed">
        <el-radio-button value="slow">慢速</el-radio-button>
        <el-radio-button value="normal">正常</el-radio-button>
        <el-radio-button value="fast">快速</el-radio-button>
      </el-radio-group>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import type { Device } from '@/types/device'

const props = defineProps<{ device: Device }>()
const emit = defineEmits(['command'])

const openPercent = ref(props.device.properties?.openPercent || 0)
const speed = ref(props.device.properties?.speed || 'normal')

const setOpenPercent = (value: number) => {
  openPercent.value = value
  emit('command', 'set_open_percent', { openPercent: value })
}

const setSpeed = (value: string) => emit('command', 'set_speed', { speed: value })
</script>

<style scoped>
.curtain-control h4 {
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
</style>