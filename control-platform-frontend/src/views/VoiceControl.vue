<template>
  <div class="voice-control-container">
    <el-card class="main-card">
      <template #header>
        <div class="card-header">
          <div class="header-left">
            <el-icon><Microphone /></el-icon>
            <span>智能家居语音控制系统</span>
          </div>
          <div class="header-right">
            <el-button type="primary" size="small" @click="goToDashboard">
              <el-icon><Monitor /></el-icon>
              仪表板
            </el-button>
            <span class="user-info">{{ user?.fullName || user?.username }}</span>
            <el-button type="danger" size="small" @click="handleLogout">
              <el-icon><SwitchButton /></el-icon>
              退出
            </el-button>
          </div>
        </div>
      </template>

      <div class="content-wrapper">
        <div class="chat-section">
          <div class="chat-messages" ref="chatMessagesRef">
            <div
              v-for="(message, index) in messages"
              :key="index"
              :class="['message', message.role]"
            >
              <div class="message-content">
                <div class="message-text" v-html="formatMessage(message.content)"></div>
                <div class="message-time">{{ formatTime(message.time) }}</div>
              </div>
            </div>
            <div v-if="isTyping" class="message assistant typing">
              <div class="typing-indicator">
                <span></span>
                <span></span>
                <span></span>
              </div>
            </div>
          </div>

          <div class="input-section">
            <el-input
              v-model="inputText"
              placeholder="输入自然语言指令，例如：今天好热啊、有点冷、太暗了、空调温度多少、再低一点"
              @keyup.enter="sendText"
              :disabled="isSending"
            >
              <template #append>
              </template>
            </el-input>
            <div class="button-group">
              <el-button
                type="primary"
                :loading="isSending"
                @click="sendText"
              >
                <el-icon><Promotion /></el-icon>
                发送
              </el-button>
              <el-button
                :type="isRecording ? 'danger' : 'success'"
                @click="toggleVoiceRecording"
              >
                <el-icon><Microphone /></el-icon>
                {{ isRecording ? '停止录音' : '语音输入' }}
              </el-button>
              <el-button @click="clearConversation">
                <el-icon><Delete /></el-icon>
                清空对话
              </el-button>
            </div>
          </div>
        </div>

        <div class="device-section">
          <div class="section-header">
            <el-icon><Monitor /></el-icon>
            <span>设备状态</span>
            <el-button
              text
              type="primary"
              @click="loadDeviceStatus"
            >
              <el-icon><Refresh /></el-icon>
              刷新
            </el-button>
          </div>
          <div class="device-list">
            <el-empty v-if="!devices || devices.length === 0" description="暂无设备" />
            <el-card
              v-for="device in devices"
              :key="device.deviceId"
              class="device-card"
              shadow="hover"
            >
              <div class="device-info">
                <div class="device-name">{{ device.deviceName || device.deviceId }}</div>
                <div class="device-type">{{ getDeviceTypeName(device.type) }}</div>
                <el-tag
                  :type="device.status === 'on' ? 'success' : 'info'"
                  size="small"
                >
                  {{ device.status === 'on' ? '在线' : '离线' }}
                </el-tag>
              </div>
            </el-card>
          </div>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import * as ElementPlusIconsVue from '@element-plus/icons-vue'
import { voiceControlApi } from '@/api/voice'
import { logout } from '@/api/auth'
import type { DeviceStatus } from '@/types/api'

const router = useRouter()
const user = ref<any>(null)

const { Microphone, Monitor, Promotion, Delete, Refresh, SwitchButton } = ElementPlusIconsVue

interface Message {
  role: 'user' | 'assistant'
  content: string
  time: Date
}

const messages = ref<Message[]>([
  {
    role: 'assistant',
    content: '你好！我是你的智能家居助手。你可以通过语音或文字来控制家里的设备。<br><br><strong>自然语言示例：</strong><br>• "今天好热啊"<br>• "有点冷"<br>• "太暗了"<br>• "要睡觉了"<br>• "空调温度多少"<br>• "调到25度"<br>• "再低一点"<br><br><strong>模糊指令示例：</strong><br>• "再亮一点"（根据上下文判断）<br>• "声音大一点"（根据上下文判断）<br>• "关了"（根据上下文判断）',
    time: new Date()
  }
])

const inputText = ref('')
const isSending = ref(false)
const isTyping = ref(false)
const isRecording = ref(false)
const sessionId = ref<string>('')
const devices = ref<DeviceStatus[]>([])
const chatMessagesRef = ref<HTMLElement>()
let recognition: any = null

onMounted(async () => {
  await loadUserInfo()
  await initSession()
  initVoiceRecognition()
})

const loadUserInfo = () => {
  const userStr = localStorage.getItem('user')
  if (userStr) {
    user.value = JSON.parse(userStr)
  } else {
    ElMessage.error('未登录，请先登录')
    router.push('/login')
  }
}

const handleLogout = () => {
  logout()
}

const goToDashboard = () => {
  router.push('/dashboard')
}

const initSession = async () => {
  try {
    sessionId.value = await voiceControlApi.createSession()
    console.log('✅ Session created:', sessionId.value)
  } catch (error) {
    console.error('❌ Failed to create session:', error)
    ElMessage.error('创建会话失败')
  }
}

const initVoiceRecognition = () => {
  if (!('webkitSpeechRecognition' in window) && !('SpeechRecognition' in window)) {
    ElMessage.warning('您的浏览器不支持语音识别功能')
    return
  }

  const SpeechRecognition = (window as any).SpeechRecognition || (window as any).webkitSpeechRecognition
  recognition = new SpeechRecognition()
  recognition.lang = 'zh-CN'
  recognition.continuous = false
  recognition.interimResults = false

  recognition.onresult = (event: any) => {
    const transcript = event.results[0][0].transcript
    console.log('🎤 Voice recognized:', transcript)
    inputText.value = transcript
    sendText()
  }

  recognition.onerror = (event: any) => {
    console.error('❌ Voice recognition error:', event.error)
    ElMessage.error('语音识别失败: ' + event.error)
    stopRecording()
  }

  recognition.onend = () => {
    stopRecording()
  }

  console.log('✅ Voice recognition initialized')
}

const toggleVoiceRecording = () => {
  if (!recognition) {
    ElMessage.warning('语音识别未初始化')
    return
  }

  if (isRecording.value) {
    stopRecording()
  } else {
    startRecording()
  }
}

const startRecording = () => {
  isRecording.value = true
  try {
    recognition.start()
    ElMessage.info('开始录音...')
  } catch (error) {
    console.error('❌ Failed to start recording:', error)
    isRecording.value = false
  }
}

const stopRecording = () => {
  isRecording.value = false
  if (recognition) {
    try {
      recognition.stop()
    } catch (error) {
      console.error('❌ Failed to stop recording:', error)
    }
  }
}

const sendText = async () => {
  const text = inputText.value.trim()
  if (!text) {
    ElMessage.warning('请输入指令')
    return
  }

  if (!sessionId.value) {
    ElMessage.error('会话未初始化')
    return
  }

  messages.value.push({
    role: 'user',
    content: text,
    time: new Date()
  })

  inputText.value = ''
  isSending.value = true
  isTyping.value = true

  scrollToBottom()

  try {
    const response = await voiceControlApi.sendText({
      text,
      sessionId: sessionId.value
    })

    isTyping.value = false

    if (response.response) {
      messages.value.push({
        role: 'assistant',
        content: response.response,
        time: new Date()
      })
    } else if (response.message) {
      messages.value.push({
        role: 'assistant',
        content: response.message,
        time: new Date()
      })
    }

    if (response.deviceStatuses && response.deviceStatuses.length > 0) {
      devices.value = response.deviceStatuses
    }

    scrollToBottom()
  } catch (error) {
    console.error('❌ Failed to send text:', error)
    isTyping.value = false
    ElMessage.error('发送失败，请重试')
  } finally {
    isSending.value = false
  }
}

const clearConversation = async () => {
  if (!sessionId.value) {
    ElMessage.warning('会话未初始化')
    return
  }

  try {
    await voiceControlApi.clearConversation(sessionId.value)
    messages.value = [
      {
        role: 'assistant',
        content: '对话已清空。你可以继续通过语音或文字来控制家里的设备。',
        time: new Date()
      }
    ]
    ElMessage.success('对话已清空')
  } catch (error) {
    console.error('❌ Failed to clear conversation:', error)
    ElMessage.error('清空对话失败')
  }
}

const loadDeviceStatus = async () => {
  if (!sessionId.value) {
    ElMessage.warning('会话未初始化')
    return
  }

  try {
    const response = await voiceControlApi.sendText({
      text: '查看设备状态',
      sessionId: sessionId.value
    })

    if (response.deviceStatuses && response.deviceStatuses.length > 0) {
      devices.value = response.deviceStatuses
    }
  } catch (error) {
    console.error('❌ Failed to load device status:', error)
    ElMessage.error('加载设备状态失败')
  }
}

const scrollToBottom = () => {
  nextTick(() => {
    if (chatMessagesRef.value) {
      chatMessagesRef.value.scrollTop = chatMessagesRef.value.scrollHeight
    }
  })
}

const formatMessage = (content: string) => {
  return content.replace(/\n/g, '<br>')
}

const formatTime = (time: Date) => {
  return new Date(time).toLocaleTimeString('zh-CN', {
    hour: '2-digit',
    minute: '2-digit'
  })
}

const getDeviceTypeName = (type: string) => {
  const typeMap: Record<string, string> = {
    'air_conditioner': '空调',
    'ceiling_light': '智能顶灯',
    'light_strip': '智能灯带',
    'desk_lamp': '智能台灯',
    'sleep_aid_lamp': '助眠灯',
    'floor_strip': '落地灯带',
    'ambilight': '氛围灯'
  }
  return typeMap[type] || type
}
</script>

<style scoped>
.voice-control-container {
  min-height: 100vh;
  padding: 20px;
  display: flex;
  justify-content: center;
  align-items: center;
}

.main-card {
  width: 100%;
  max-width: 1200px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 20px;
  font-weight: bold;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 8px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.user-info {
  font-size: 14px;
  color: #666;
}

.content-wrapper {
  display: grid;
  grid-template-columns: 1fr 350px;
  gap: 20px;
}

.chat-section {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.chat-messages {
  height: 500px;
  overflow-y: auto;
  padding: 20px;
  background: #f5f7fa;
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.message {
  display: flex;
  animation: slideIn 0.3s ease-out;
}

@keyframes slideIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.message.user {
  justify-content: flex-end;
}

.message.assistant {
  justify-content: flex-start;
}

.message-content {
  max-width: 70%;
  padding: 12px 16px;
  border-radius: 12px;
  word-wrap: break-word;
}

.message.user .message-content {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border-bottom-right-radius: 4px;
}

.message.assistant .message-content {
  background: white;
  color: #333;
  border-bottom-left-radius: 4px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

.message-text {
  line-height: 1.6;
  margin-bottom: 8px;
}

.message-time {
  font-size: 12px;
  opacity: 0.7;
}

.typing {
  align-items: center;
}

.typing-indicator {
  display: flex;
  gap: 4px;
  padding: 12px 16px;
}

.typing-indicator span {
  width: 8px;
  height: 8px;
  background: #999;
  border-radius: 50%;
  animation: typing 1.4s infinite;
}

.typing-indicator span:nth-child(2) {
  animation-delay: 0.2s;
}

.typing-indicator span:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes typing {
  0%, 60%, 100% {
    transform: translateY(0);
  }
  30% {
    transform: translateY(-10px);
  }
}

.input-section {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.button-group {
  display: flex;
  gap: 8px;
}

.device-section {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.section-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 16px;
  font-weight: bold;
  color: #333;
}

.device-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
  max-height: 500px;
  overflow-y: auto;
}

.device-card {
  transition: all 0.3s;
}

.device-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.device-info {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.device-name {
  font-weight: bold;
  color: #333;
}

.device-type {
  font-size: 14px;
  color: #666;
}

@media (max-width: 768px) {
  .content-wrapper {
    grid-template-columns: 1fr;
  }

  .chat-messages {
    height: 400px;
  }

  .device-list {
    max-height: 300px;
  }
}
</style>
