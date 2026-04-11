import { defineStore } from 'pinia'
import { ref } from 'vue'
import type { Device } from '@/types/device'

const STORAGE_KEY = 'smart_home_devices'

// 自动布局配置
const LAYOUT_CONFIG = {
  startX: 100,
  startY: 100,
  itemWidth: 100,
  itemHeight: 100,
  cols: 5,
  gapX: 20,
  gapY: 20
}

export const useDeviceStore = defineStore('device', () => {
  const devices = ref<Device[]>([])
  const selectedDevice = ref<Device | null>(null)

  const loadFromStorage = () => {
    try {
      const saved = localStorage.getItem(STORAGE_KEY)
      if (saved) {
        devices.value = JSON.parse(saved)
        console.log('📦 从localStorage加载设备:', devices.value.length, '个')
      }
    } catch (error) {
      console.error('❌ 从localStorage加载设备失败:', error)
    }
  }

  const saveToStorage = () => {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(devices.value))
    } catch (error) {
      console.error('❌ 保存设备到localStorage失败:', error)
    }
  }

  // 计算自动布局位置
  const calculateAutoPosition = (): { x: number; y: number } => {
    const index = devices.value.length
    const col = index % LAYOUT_CONFIG.cols
    const row = Math.floor(index / LAYOUT_CONFIG.cols)
    
    return {
      x: LAYOUT_CONFIG.startX + col * (LAYOUT_CONFIG.itemWidth + LAYOUT_CONFIG.gapX),
      y: LAYOUT_CONFIG.startY + row * (LAYOUT_CONFIG.itemHeight + LAYOUT_CONFIG.gapY)
    }
  }

  const addDevice = (device: Device) => {
    // 如果没有提供位置或位置是默认值，自动计算位置
    if (!device.position || 
        (device.position.x === 50 && device.position.y === 50) ||
        (device.position.x === 0 && device.position.y === 0)) {
      device.position = calculateAutoPosition()
      console.log('📍 Auto-positioned device:', device.id, 'at', device.position)
    }
    devices.value.push(device)
    saveToStorage()
  }

  const removeDevice = (deviceId: string) => {
    const index = devices.value.findIndex(d => d.id === deviceId)
    if (index !== -1) {
      devices.value.splice(index, 1)
      saveToStorage()
    }
  }

  const updateDevice = (deviceId: string, updates: Partial<Device>) => {
    let device = devices.value.find(d => d.id === deviceId)
    if (device) {
      console.log('📝 Updating device:', deviceId, 'current name:', device.name, 'updates:', updates)
      Object.assign(device, updates)
      saveToStorage()
      console.log('✅ Device updated:', device.id, 'name:', device.name, 'status:', device.status, 'properties:', device.properties)
    } else {
      console.warn('⚠️ Device not found, creating new device:', deviceId)
      
      // 如果没有提供位置或位置是默认值，自动计算位置
      let position = updates.position
      if (!position || 
          (position.x === 50 && position.y === 50) ||
          (position.x === 0 && position.y === 0)) {
        position = calculateAutoPosition()
        console.log('📍 Auto-positioned new device:', deviceId, 'at', position)
      }
      
      const newDevice: Device = {
        id: deviceId,
        userId: updates.userId || 0,
        name: updates.name || '未知设备',
        type: updates.type || 'air_conditioner',
        status: updates.status || 'off',
        position: position,
        properties: updates.properties || {},
        isRunning: updates.isRunning || false,
        createdAt: updates.createdAt || new Date().toISOString()
      }
      devices.value.push(newDevice)
      saveToStorage()
      console.log('✅ New device created:', deviceId, 'name:', newDevice.name, 'type:', newDevice.type, 'position:', position)
    }
  }

  const getDevice = (deviceId: string) => {
    return devices.value.find(d => d.id === deviceId)
  }

  const selectDevice = (device: Device | null) => {
    selectedDevice.value = device
  }

  const clearDevices = () => {
    devices.value = []
    saveToStorage()
  }

  const setDevices = (newDevices: Device[]) => {
    devices.value = newDevices
    saveToStorage()
  }

  return {
    devices,
    selectedDevice,
    addDevice,
    removeDevice,
    updateDevice,
    getDevice,
    selectDevice,
    clearDevices,
    setDevices,
    loadFromStorage,
    saveToStorage
  }
})
