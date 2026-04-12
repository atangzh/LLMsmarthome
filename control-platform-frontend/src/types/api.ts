export interface TextRequest {
  text: string
  sessionId?: string
}

export interface TextResponse {
  response: string
  success: boolean
  message: string
  deviceStatuses?: DeviceStatus[]
}

export interface VoiceRequest {
  sessionId?: string
}

export interface VoiceResponse {
  text: string
  success: boolean
  message: string
}

export interface DeviceStatus {
  deviceId: string
  deviceName?: string
  type: string
  status: string
  properties?: Record<string, any>
}
