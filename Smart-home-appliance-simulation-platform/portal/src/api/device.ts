import axios from 'axios'
import type { Device, Command } from '@/types/device'

const api = axios.create({
  baseURL: '/api',
  timeout: 30000
})

export const deviceApi = {
  // 获取所有设备
  getDevices: () => api.get<Device[]>('/devices'),
  
  // 根据用户ID获取设备
  getDevicesByUserId: (userId: number) => api.get<Device[]>(`/devices/user/${userId}`),
  
  // 获取设备详情
  getDevice: (id: string) => api.get<Device>(`/devices/${id}`),
  
  // 创建设备
  createDevice: (device: Partial<Device>) => api.post<Device>('/devices', device),
  
  // 更新设备
  updateDevice: (id: string, device: Partial<Device>) => 
    api.put<Device>(`/devices/${id}`, device),
  
  // 删除设备
  deleteDevice: (id: string) => api.delete(`/devices/${id}`),
  
  // 启动设备仿真
  startDevice: (id: string) => api.post(`/devices/${id}/start`),
  
  // 停止设备仿真
  stopDevice: (id: string) => api.post(`/devices/${id}/stop`),
  
  // 发送控制指令
  sendCommand: (command: Command) => 
    api.post(`/devices/${command.deviceId}/command`, command),
  
  // 获取设备状态
  getDeviceStatus: (id: string) => api.get(`/devices/${id}/status`)
}
