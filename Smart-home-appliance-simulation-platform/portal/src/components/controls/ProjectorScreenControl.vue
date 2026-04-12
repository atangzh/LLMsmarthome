<template>
  <div class="projector-screen-control">
    <h4>📽️ 智能电动幕布控制</h4>
    
    <!-- 开关 -->
    <div class="control-item">
      <span class="control-label">电源开关</span>
      <el-switch v-model="isOn" @change="togglePower" size="large" />
    </div>

    <!-- 幕布状态显示 -->
    <div class="screen-display">
      <div class="screen-visual">
        <div class="screen-bar" :style="{ height: dropLevel + '%' }"></div>
      </div>
      <div class="screen-value">{{ dropLevel }}%</div>
      <div class="screen-label">幕布展开程度</div>
    </div>

    <!-- 展开程度调节 -->
    <div class="control-item">
      <span class="control-label">展开程度: {{ dropLevel }}%</span>
      <el-slider
        v-model="dropLevel"
        @change="setDropLevel"
        :disabled="!isOn"
        :min="0"
        :max="100"
        :marks="{ 0: '收起', 50: '50%', 100: '完全展开' }"
      />
    </div>

    <!-- 快捷按钮 -->
    <div class="control-item">
      <div class="quick-buttons">
        <el-button 
          type="primary" 
          @click="drop"
          :disabled="!isOn || dropLevel === 100"
        >
          完全展开
        </el-button>
        <el-button 
          type="warning" 
          @click="retract"
          :disabled="!isOn || dropLevel === 0"
        >
          完全收起
        </el-button>
      </div>
    </div>

    <!-- 自动模式 -->
    <div class="control-item">
      <span class="control-label">自动模式</span>
      <el-switch 
        v-model="autoMode" 
        @change="setAutoMode"
        :disabled="!isOn"
        active-text="开启"
        inactive-text="关闭"
      />
    </div>

    <el-alert
      v-if="autoMode"
      title="自动模式：幕布将根据投影仪状态自动展开/收起"
      type="info"
      :closable="false"
      style="margin-top: 10px"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import type { Device } from '@/types/device'

const props = defineProps<{ device: Device }>()
const emit = defineEmits(['command'])

const isOn = ref(props.device.status === 'on')
const dropLevel = ref(props.device.properties?.dropLevel || 0)
const autoMode = ref(props.device.properties?.autoMode || false)

// 监听设备状态变化
watch(() => props.device.properties, (newProps) => {
  if (newProps) {
    dropLevel.value = newProps.dropLevel || 0
    autoMode.value = newProps.autoMode || false
  }
}, { deep: true })

const togglePower = () => {
  emit('command', 'toggle')
}

const setDropLevel = (value: number) => {
  emit('command', 'setDropLevel', { dropLevel: value })
}

const drop = () => {
  emit('command', 'drop', {})
}

const retract = () => {
  emit('command', 'retract', {})
}

const setAutoMode = (value: boolean) => {
  emit('command', 'setAutoMode', { autoMode: value })
}
</script>

<style scoped>
.projector-screen-control h4 {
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

.screen-display {
  text-align: center;
  margin: 30px 0;
  padding: 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 8px;
  color: white;
}

.screen-visual {
  width: 100%;
  height: 150px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 4px;
  margin-bottom: 15px;
  position: relative;
  overflow: hidden;
}

.screen-bar {
  width: 100%;
  background: rgba(255, 255, 255, 0.8);
  position: absolute;
  top: 0;
  left: 0;
  transition: height 0.3s;
}

.screen-value {
  font-size: 36px;
  font-weight: bold;
}

.screen-label {
  font-size: 14px;
  margin-top: 5px;
}

.quick-buttons {
  display: flex;
  gap: 10px;
}

.quick-buttons .el-button {
  flex: 1;
}
</style>
