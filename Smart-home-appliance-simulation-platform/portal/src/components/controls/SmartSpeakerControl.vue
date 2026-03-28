<template>
  <div class="smart-speaker-control">
    <h4>🔊 智能音箱控制</h4>
    
    <!-- 播放状态 -->
    <div class="control-item">
      <div class="player-display">
        <el-icon :size="80" :color="isPlaying ? '#409eff' : '#909399'">
          <VideoPlay v-if="!isPlaying" />
          <VideoPause v-else />
        </el-icon>
        <div class="status-text">{{ isPlaying ? '播放中' : '已暂停' }}</div>
      </div>
    </div>

    <!-- 播放控制 -->
    <div class="control-item">
      <el-space wrap style="justify-content: center; width: 100%">
        <el-button @click="previous" circle>
          <el-icon><DArrowLeft /></el-icon>
        </el-button>
        <el-button @click="togglePlay" type="primary" circle size="large">
          <el-icon :size="24">
            <VideoPlay v-if="!isPlaying" />
            <VideoPause v-else />
          </el-icon>
        </el-button>
        <el-button @click="next" circle>
          <el-icon><DArrowRight /></el-icon>
        </el-button>
      </el-space>
    </div>

    <!-- 当前曲目信息 -->
    <div class="control-item">
      <el-card shadow="hover">
        <template #header>
          <span>正在播放</span>
        </template>
        <div class="track-info">
          <div class="track-title">{{ currentTrack.title }}</div>
          <div class="track-artist">{{ currentTrack.artist }}</div>
          <div class="track-album">专辑: {{ currentTrack.album }}</div>
        </div>
      </el-card>
    </div>

    <!-- 音量控制 -->
    <div class="control-item">
      <span class="control-label">音量: {{ volume }}</span>
      <el-slider 
        v-model="volume" 
        :min="0" 
        :max="100" 
        @change="setVolume"
      />
    </div>

    <!-- 播放模式 -->
    <div class="control-item">
      <span class="control-label">播放模式</span>
      <el-radio-group v-model="playMode" @change="setPlayMode">
        <el-radio-button value="sequence">顺序</el-radio-button>
        <el-radio-button value="loop">循环</el-radio-button>
        <el-radio-button value="random">随机</el-radio-button>
        <el-radio-button value="single">单曲</el-radio-button>
      </el-radio-group>
    </div>

    <!-- 音效设置 -->
    <div class="control-item">
      <span class="control-label">音效模式</span>
      <el-select v-model="soundEffect" placeholder="选择音效" style="width: 100%" @change="setSoundEffect">
        <el-option label="标准" value="standard" />
        <el-option label="流行" value="pop" />
        <el-option label="摇滚" value="rock" />
        <el-option label="古典" value="classical" />
        <el-option label="爵士" value="jazz" />
      </el-select>
    </div>

    <!-- 语音交互 -->
    <div class="control-item">
      <span class="control-label">语音助手</span>
      <el-space wrap>
        <el-button @click="voiceCommand('天气')" type="primary">
          查询天气
        </el-button>
        <el-button @click="voiceCommand('新闻')" type="success">
          播报新闻
        </el-button>
        <el-button @click="voiceCommand('闹钟')" type="warning">
          设置闹钟
        </el-button>
      </el-space>
    </div>

    <!-- 语音反馈 -->
    <div class="control-item" v-if="voiceResponse">
      <el-alert
        :title="voiceResponse"
        type="info"
        :closable="false"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { VideoPlay, VideoPause, DArrowLeft, DArrowRight } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import type { Device } from '@/types/device'

const props = defineProps<{ device: Device }>()
const emit = defineEmits(['command'])

const isPlaying = ref(props.device.properties?.isPlaying || false)
const volume = ref(props.device.properties?.volume || 50)
const playMode = ref(props.device.properties?.playMode || 'sequence')
const soundEffect = ref(props.device.properties?.soundEffect || 'standard')
const voiceResponse = ref('')
const currentTrack = ref(props.device.properties?.currentTrack || {
  title: '晴天',
  artist: '周杰伦',
  album: '叶惠美'
})

const togglePlay = () => {
  isPlaying.value = !isPlaying.value
  emit('command', 'toggle_play')
}

const previous = () => {
  emit('command', 'previous')
  ElMessage.info('上一曲')
}

const next = () => {
  emit('command', 'next')
  ElMessage.info('下一曲')
}

const setVolume = (value: number) => {
  emit('command', 'set_volume', { volume: value })
}

const setPlayMode = (value: string) => {
  emit('command', 'set_play_mode', { mode: value })
}

const setSoundEffect = (value: string) => {
  emit('command', 'set_sound_effect', { effect: value })
}

const voiceCommand = (cmd: string) => {
  emit('command', 'voice_command', { command: cmd })
  
  const responses: Record<string, string> = {
    '天气': '今天晴天，温度15-25℃',
    '新闻': '正在为您播报今日新闻...',
    '闹钟': '闹钟已设置为明天早上7点'
  }
  voiceResponse.value = responses[cmd] || '收到指令'
  
  setTimeout(() => {
    voiceResponse.value = ''
  }, 3000)
}
</script>

<style scoped>
.smart-speaker-control h4 {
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

.player-display {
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

.track-info {
  text-align: center;
}

.track-title {
  font-size: 18px;
  font-weight: bold;
  margin-bottom: 8px;
  color: #333;
}

.track-artist {
  font-size: 14px;
  color: #666;
  margin-bottom: 5px;
}

.track-album {
  font-size: 12px;
  color: #999;
}
</style>
