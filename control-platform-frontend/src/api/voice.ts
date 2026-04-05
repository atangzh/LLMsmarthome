import axios, { AxiosError, InternalAxiosRequestConfig, AxiosResponse } from 'axios'
import type { TextRequest, TextResponse, VoiceRequest, VoiceResponse } from '@/types/api'

const api = axios.create({
  baseURL: '/api',
  timeout: 90000
})

api.interceptors.request.use(
  (config: InternalAxiosRequestConfig) => {
    console.log('📤 API Request:', config.method?.toUpperCase(), config.url, config.data)
    return config
  },
  (error: AxiosError) => {
    console.error('❌ API Request Error:', error)
    return Promise.reject(error)
  }
)

api.interceptors.response.use(
  (response: AxiosResponse) => {
    console.log('📥 API Response:', response.config.url, response.data)
    return response
  },
  (error: AxiosError) => {
    console.error('❌ API Response Error:', error)
    return Promise.reject(error)
  }
)

export const voiceControlApi = {
  createSession: async (): Promise<string> => {
    const response = await api.post<string>('/session/new')
    return response.data
  },

  sendText: async (request: TextRequest): Promise<TextResponse> => {
    const response = await api.post<TextResponse>('/text', request)
    return response.data
  },

  sendVoice: async (request: VoiceRequest): Promise<VoiceResponse> => {
    const response = await api.post<VoiceResponse>('/voice', request)
    return response.data
  },

  sendCommand: async (deviceId: string, action: string, params: any): Promise<any> => {
    const response = await api.post('/command', { deviceId, action, params })
    return response.data
  },

  queryStatus: async (): Promise<TextResponse> => {
    const response = await api.post<TextResponse>('/text', { text: '查询设备状态', sessionId: '' })
    return response.data
  },

  clearConversation: async (sessionId: string): Promise<void> => {
    await api.delete(`/conversation/${sessionId}`)
  }
}

export default api
